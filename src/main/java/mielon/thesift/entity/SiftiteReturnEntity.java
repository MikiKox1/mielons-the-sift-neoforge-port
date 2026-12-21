package mielon.thesift.entity;

import java.util.UUID;
import java.util.List;
import mielon.thesift.world.SiftiteRecoveryManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class SiftiteReturnEntity extends Entity implements ItemSupplier {
   private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(SiftiteReturnEntity.class, EntityDataSerializers.ITEM_STACK);
   private UUID ownerId;
   private UUID recoveryId;
   private boolean managed;
   private long deliveryOrder;
   @Override
   protected InterpolationHandler createInterpolationHandler() {
      return LinearInterpolationHandler.create(this, 3);
   }

   public SiftiteReturnEntity(EntityType<? extends SiftiteReturnEntity> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
      this.setPermanentlyInvulnerable(true);
   }

   @Override
   protected void defineSynchedData(Builder builder) {
      builder.define(DATA_ITEM, ItemStack.EMPTY);
   }

   public void configureManaged(UUID ownerId, UUID recoveryId, ItemStack stack) {
      this.ownerId = ownerId;
      this.recoveryId = recoveryId;
      this.managed = true;
      this.entityData.set(DATA_ITEM, stack.copy());
   }

   @Override
   public boolean shouldBeSaved() {
      return !this.managed && super.shouldBeSaved();
   }

   @Override
   public ItemStack getItem() {
      return this.entityData.get(DATA_ITEM);
   }

   @Override
   public void tick() {
      super.tick();
      this.noPhysics = true;
      if (this.level() instanceof ServerLevel level) {
         ServerPlayer owner = this.ownerId == null ? null : level.getServer().getPlayerList().getPlayer(this.ownerId);
         if (!this.managed) {
            if (owner != null && owner.isAlive() && SiftiteRecoveryManager.importLegacy(owner, this.getUUID(), List.of(this.getItem()))) {
               this.entityData.set(DATA_ITEM, ItemStack.EMPTY);
               this.discard();
            }
            this.setDeltaMovement(Vec3.ZERO);
            return;
         }
         if (owner == null || !owner.isAlive() || owner.level() != level || !SiftiteRecoveryManager.isCurrentItem(owner, this.recoveryId, this)) {
            this.discard();
            return;
         }
         Vec3 center = owner.position().add(0.0, owner.getBbHeight() * 0.62, 0.0);
         boolean waitingForEarlierItem = !SiftiteRecoveryManager.isFirst(owner, this.recoveryId);
         if (!waitingForEarlierItem && this.distanceToSqr(center) <= 0.42250000000000004) {
            ItemStack remaining = SiftiteRecoveryManager.deliver(owner, this.recoveryId, this);
            if (remaining.isEmpty()) {
               this.discard();
               return;
            }
            if (remaining.getCount() != this.getItem().getCount()) {
               this.entityData.set(DATA_ITEM, remaining);
            }
         }

         boolean inventoryFull = waitingForEarlierItem || !canFitAny(owner, this.getItem());
         Vec3 destination;
         if (inventoryFull) {
            double angle = this.tickCount * 0.17 + (this.getId() & 15) * 0.39;
            destination = center.add(Math.cos(angle) * 1.65, 0.35 + Math.sin(angle * 1.7) * 0.35, Math.sin(angle) * 1.65);
         } else {
            destination = center;
         }

         Vec3 delta = destination.subtract(this.position());
         Vec3 desired = delta.scale(inventoryFull ? 0.3 : 0.38);
         Vec3 velocity = this.getDeltaMovement().scale(0.65).add(desired.scale(0.35));
         double maxSpeed = inventoryFull ? 0.45 : 1.25;
         if (velocity.lengthSqr() > maxSpeed * maxSpeed) {
            velocity = velocity.normalize().scale(maxSpeed);
         }

         this.setDeltaMovement(velocity);
         this.move(MoverType.SELF, velocity);
         if ((this.tickCount & 1) == 0) {
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 1, 0.03, 0.03, 0.03, 0.005);
         }
      } else {
         this.getInterpolation().interpolate();
      }
   }

   private static boolean canFitAny(ServerPlayer player, ItemStack incoming) {
      for (int slot = 0; slot < 36; slot++) {
         ItemStack existing = player.getInventory().getItem(slot);
         if (existing.isEmpty()) {
            return true;
         }

         if (ItemStack.isSameItemSameComponents(existing, incoming) && existing.getCount() < existing.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   @Override
   protected void readAdditionalSaveData(ValueInput input) {
      this.ownerId = parseUuid(input.getStringOr("Owner", ""));
      this.managed = input.getBooleanOr("Managed", false);
      this.recoveryId = parseUuid(input.getStringOr("RecoveryId", ""));
      this.deliveryOrder = input.getLongOr("DeliveryOrder", 0L);
      input.read("Item", ItemStack.CODEC).ifPresent(stack -> this.entityData.set(DATA_ITEM, stack));
   }

   @Override
   protected void addAdditionalSaveData(ValueOutput output) {
      if (this.ownerId != null) {
         output.putString("Owner", this.ownerId.toString());
      }

      output.putBoolean("Managed", this.managed);
      if (this.recoveryId != null) output.putString("RecoveryId", this.recoveryId.toString());
      output.putLong("DeliveryOrder", this.deliveryOrder);
      if (!this.getItem().isEmpty()) {
         output.store("Item", ItemStack.CODEC, this.getItem());
      }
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
