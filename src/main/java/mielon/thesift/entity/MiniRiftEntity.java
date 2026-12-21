package mielon.thesift.entity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import mielon.thesift.world.RiftBackgrounds;
import mielon.thesift.world.SiftiteRecoveryManager;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueOutput.TypedOutputList;
import net.minecraft.world.phys.Vec3;

public final class MiniRiftEntity extends Entity {
   public static final int ANIMATION_TICKS = 12;
   private static final int EMIT_INTERVAL = 5;
   private static final EntityDataAccessor<Boolean> DATA_CLOSING = SynchedEntityData.defineId(MiniRiftEntity.class, EntityDataSerializers.BOOLEAN);
   private final Deque<ItemStack> pending = new ArrayDeque<>();
   private UUID ownerId;
   private boolean managed;
   private long batchOrder;
   private int nextDeliveryIndex;
   private int closingTicks;

   public MiniRiftEntity(EntityType<? extends MiniRiftEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPermanentlyInvulnerable(true);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      builder.define(DATA_CLOSING, false);
   }

   public void configureManaged(UUID ownerId) {
      this.ownerId = ownerId;
      this.managed = true;
   }

   @Override
   public boolean shouldBeSaved() {
      return !this.managed && super.shouldBeSaved();
   }

   public int getBackgroundVariant() {
      return RiftBackgrounds.variant(this.getUUID());
   }

   public boolean isClosing() {
      return this.entityData.get(DATA_CLOSING);
   }

   public float getOpenScale(float partialTick) {
      return this.isClosing() ? Math.max(0.0F, 1.0F - (this.closingTicks + partialTick) / 12.0F) : Math.min(1.0F, (this.tickCount + partialTick) / 12.0F);
   }

   @Override
   public void tick() {
      super.tick();
      this.noPhysics = true;
      this.setDeltaMovement(Vec3.ZERO);
      if (this.level().isClientSide()) {
         if (this.isClosing()) {
            this.closingTicks++;
         }
      } else if (this.isClosing()) {
         if (++this.closingTicks > 12) {
            this.discard();
         }
      } else if (this.level() instanceof ServerLevel level && this.ownerId != null) {
         ServerPlayer owner = level.getServer().getPlayerList().getPlayer(this.ownerId);
         if (!this.managed) {
            if (owner != null && owner.isAlive() && SiftiteRecoveryManager.importLegacy(owner, this.getUUID(), this.pending)) {
               this.pending.clear();
               this.discard();
            }
            return;
         }
         if (owner == null || !owner.isAlive() || owner.level() != level || !SiftiteRecoveryManager.isCurrentRift(owner, this)) {
            this.discard();
            return;
         }
         if (this.tickCount >= ANIMATION_TICKS && this.tickCount % EMIT_INTERVAL == 0 && SiftiteRecoveryManager.emitNext(owner, this)) {
            this.entityData.set(DATA_CLOSING, true);
            this.closingTicks = 0;
         }
      }
   }

   @Override
   protected void readAdditionalSaveData(ValueInput input) {
      this.ownerId = parseUuid(input.getStringOr("Owner", ""));
      this.managed = input.getBooleanOr("Managed", false);
      this.entityData.set(DATA_CLOSING, input.getBooleanOr("Closing", false));
      this.closingTicks = input.getIntOr("ClosingTicks", 0);
      this.batchOrder = input.getLongOr("BatchOrder", Math.max(0L, this.level().getGameTime()));
      this.nextDeliveryIndex = Math.max(0, input.getIntOr("NextDeliveryIndex", 0));
      input.listOrEmpty("Pending", ItemStack.CODEC).forEach(stack -> {
         if (!stack.isEmpty()) {
            this.pending.addLast(stack);
         }
      });
   }

   @Override
   protected void addAdditionalSaveData(ValueOutput output) {
      if (this.ownerId != null) {
         output.putString("Owner", this.ownerId.toString());
      }

      output.putBoolean("Managed", this.managed);
      output.putBoolean("Closing", this.isClosing());
      output.putInt("ClosingTicks", this.closingTicks);
      output.putLong("BatchOrder", this.batchOrder);
      output.putInt("NextDeliveryIndex", this.nextDeliveryIndex);
      TypedOutputList<ItemStack> list = output.list("Pending", ItemStack.CODEC);
      this.pending.forEach(list::add);
   }

   private static UUID parseUuid(String value) {
      try {
         return UUID.fromString(value);
      } catch (IllegalArgumentException ignored) {
         return null;
      }
   }

   @Override
   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      return false;
   }

   @Override
   public boolean hurtClient(DamageSource source) {
      return false;
   }

   @Override
   public boolean isAttackable() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return false;
   }

   @Override
   public boolean canBeHitByProjectile() {
      return false;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public boolean canCollideWith(Entity other) {
      return false;
   }

   @Override
   public boolean canBeCollidedWith(Entity other) {
      return false;
   }

   @Override
   public boolean skipAttackInteraction(Entity attacker) {
      return true;
   }
}
