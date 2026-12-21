package mielon.thesift.world;

import com.mojang.serialization.DynamicOps;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import mielon.thesift.TheSiftMod;
import mielon.thesift.advancement.ModAdvancements;
import mielon.thesift.entity.MiniRiftEntity;
import mielon.thesift.entity.ModEntities;
import mielon.thesift.entity.SiftiteReturnEntity;
import mielon.thesift.item.ModItems;
import mielon.thesift.platform.NeoEvents.ServerPlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

public final class SiftiteRecoveryManager {
   private static final String KEY = "the_sift:siftite_recovery";
   private static final Map<UUID, Active> ACTIVE = new HashMap<>();
   private static final Map<UUID, Set<String>> LOADED_RECEIPTS = new HashMap<>();
   private static boolean registered;

   private SiftiteRecoveryManager() {}

   public static void register() {
      if (!registered) {
         registered = true;
         ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, player, alive) -> resume(player));
         ServerPlayerEvents.JOIN.register(player -> {
            CompoundTag previous = data(player, false);
            LOADED_RECEIPTS.put(player.getUUID(), previous == null ? Set.of() : Set.copyOf(previous.getCompoundOrEmpty("ImportedEntities").keySet()));
            resume(player);
         });
      }
   }

   public static boolean canRecover(ItemStack stack) {
      return !stack.isEmpty() && stack.is(ModItems.SIFTITE_ITEMS) && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP);
   }

   public static void captureOnDeath(ServerPlayer player) {
      if (player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) return;
      migrateLegacyPending(player);
      for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         if (canRecover(stack)) {
            CompoundTag entry;
            try {
               entry = encode(player, stack);
            } catch (RuntimeException failure) {
               // Leave the original stack for vanilla death drops if it cannot be saved.
               TheSiftMod.LOGGER.error("Cannot capture Siftite item from slot {}", slot, failure);
               continue;
            }

            // Inventory and recovery queue are serialized in the same player record.
            items(player, true).add(entry);
            player.getInventory().setItem(slot, ItemStack.EMPTY);
         }
      }
   }

   private static CompoundTag data(ServerPlayer player, boolean create) {
      CompoundTag root = player.getPersistentData();
      CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG).orElse(null);
      if (persisted == null) {
         if (!create) return null;
         persisted = new CompoundTag();
         root.put(Player.PERSISTED_NBT_TAG, persisted);
      }
      CompoundTag recovery = persisted.getCompound(KEY).orElse(null);
      if (recovery == null && create) {
         recovery = new CompoundTag();
         recovery.putInt("Format", 1);
         recovery.put("Items", new ListTag());
         persisted.put(KEY, recovery);
      }
      return recovery;
   }

   private static ListTag items(ServerPlayer player, boolean create) {
      CompoundTag recovery = data(player, create);
      if (recovery == null) return new ListTag();
      ListTag items = recovery.getList("Items").orElse(null);
      if (items == null) {
         items = new ListTag();
         if (create) recovery.put("Items", items);
      }
      return items;
   }

   private static DynamicOps<Tag> ops(ServerPlayer player) {
      return RegistryOps.create(NbtOps.INSTANCE, player.level().registryAccess());
   }

   private static CompoundTag encode(ServerPlayer player, ItemStack stack) {
      CompoundTag entry = new CompoundTag();
      entry.putString("Id", UUID.randomUUID().toString());
      entry.put("Stack", ItemStack.CODEC.encodeStart(ops(player), stack).getOrThrow());
      return entry;
   }

   // Old command-storage entries are kept as a migration backup. The marker is
   // saved with the new queue, so an interrupted player save can retry safely.
   private static void migrateLegacyPending(ServerPlayer player) {
      CompoundTag previous = data(player, false);
      if (previous != null && previous.getBooleanOr("ImportedPending", false)) return;
      CompoundTag legacy = player.level().getServer().getCommandStorage()
         .get(Identifier.fromNamespaceAndPath("the_sift", "siftite_recovery/" + player.getUUID()));
      if (!legacy.getBooleanOr("Valid", false)) return;

      ListTag pending = items(player, true);
      for (Tag raw : legacy.getListOrEmpty("Items")) {
         if (raw instanceof CompoundTag saved) {
            CompoundTag entry = saved.copy();
            entry.putString("Id", UUID.randomUUID().toString());
            pending.add(entry);
         }
      }
      data(player, true).putBoolean("ImportedPending", true);
   }

   // The old entities could already contain outstanding items. Import each
   // legacy entity only once; the receipt and items share the player save.
   public static boolean importLegacy(ServerPlayer player, UUID source, Collection<ItemStack> stacks) {
      CompoundTag recovery = data(player, true);
      CompoundTag imported = recovery.getCompoundOrEmpty("ImportedEntities");
      String receipt = source.toString();
      if (imported.getBooleanOr(receipt, false)) {
         // Only remove the old chunk-owned copy after observing the receipt
         // in a loaded player record. A crash before that save can retry.
         return LOADED_RECEIPTS.getOrDefault(player.getUUID(), Set.of()).contains(receipt);
      }
      ListTag encoded = new ListTag();
      try {
         for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) encoded.add(encode(player, stack));
         }
      } catch (RuntimeException failure) {
         TheSiftMod.LOGGER.error("Cannot import legacy Siftite entity {}", source, failure);
         return false;
      }
      items(player, true).addAll(encoded);
      imported.putBoolean(receipt, true);
      recovery.put("ImportedEntities", imported);
      return false;
   }

   private static long now(ServerPlayer player) {
      return player.level().getServer().overworld().getGameTime();
   }

   private static void resume(ServerPlayer player) {
      migrateLegacyPending(player);
      Active old = ACTIVE.remove(player.getUUID());
      if (old != null) old.discard();
      if (!items(player, false).isEmpty()) ACTIVE.put(player.getUUID(), new Active(now(player) + 40));
   }

   public static void tick(MinecraftServer server) {
      LOADED_RECEIPTS.keySet().removeIf(id -> server.getPlayerList().getPlayer(id) == null);
      ACTIVE.entrySet().removeIf(entry -> {
         ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
         if (player != null && player.isAlive() && !items(player, false).isEmpty()) return false;
         entry.getValue().discard();
         return true;
      });

      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         if (!player.isAlive() || items(player, false).isEmpty()) continue;
         Active active = ACTIVE.computeIfAbsent(player.getUUID(), id -> new Active(now(player) + 40));
         if (now(player) < active.due) continue;
         if (active.rift != null && !active.rift.isRemoved() && tooFar(player, active.rift)
             || active.items.values().stream().anyMatch(entity -> !entity.isRemoved() && tooFar(player, entity))) {
            active.discard();
         }
         active.items.values().removeIf(Entity::isRemoved);

         if ((active.rift == null || active.rift.isRemoved() || active.rift.isClosing()) && hasUnshown(player, active)) {
            MiniRiftEntity rift = spawnMiniRift(player);
            if (rift != null) active.rift = rift;
         }
      }
   }

   private static boolean tooFar(ServerPlayer player, Entity visual) {
      return visual.level() != player.level() || visual.distanceToSqr(player) > 1024.0;
   }

   private static MiniRiftEntity spawnMiniRift(ServerPlayer player) {
      ServerLevel level = player.level();
      Vec3 origin = player.position();
      Vec3 position = origin.add(1.55, 0.75, 0.0);
      for (int i = 0; i < 8; i++) {
         double angle = i * Math.PI / 4.0;
         Vec3 candidate = origin.add(Math.cos(angle) * 1.55, 0.75, Math.sin(angle) * 1.55);
         BlockPos blockPos = BlockPos.containing(candidate);
         if (level.getBlockState(blockPos).isAir() && level.getBlockState(blockPos.above()).isAir()) {
            position = candidate;
            break;
         }
      }
      MiniRiftEntity rift = new MiniRiftEntity(ModEntities.MINI_RIFT, level);
      rift.configureManaged(player.getUUID());
      rift.setPos(position);
      return level.addFreshEntity(rift) ? rift : null;
   }

   public static boolean isCurrentRift(ServerPlayer owner, MiniRiftEntity rift) {
      Active active = ACTIVE.get(owner.getUUID());
      return active != null && active.rift == rift;
   }

   public static boolean isCurrentItem(ServerPlayer owner, UUID id, SiftiteReturnEntity visual) {
      Active active = ACTIVE.get(owner.getUUID());
      return active != null && active.items.get(id) == visual;
   }

   private static UUID entryId(CompoundTag entry) {
      try {
         return UUID.fromString(entry.getStringOr("Id", ""));
      } catch (IllegalArgumentException ignored) {
         return null;
      }
   }

   private static boolean hasUnshown(ServerPlayer owner, Active active) {
      for (Tag raw : items(owner, false)) {
         if (raw instanceof CompoundTag entry) {
            UUID id = entryId(entry);
            if (id != null && !active.items.containsKey(id) && !active.unreadable.contains(id)) return true;
         }
      }
      return false;
   }

   // Returns true when every remaining entry has a visual or cannot currently
   // be decoded. Undecodable entries are retained, never silently thrown away.
   public static boolean emitNext(ServerPlayer owner, MiniRiftEntity rift) {
      Active active = ACTIVE.get(owner.getUUID());
      if (active == null || active.rift != rift) return true;
      for (Tag raw : items(owner, false)) {
         if (!(raw instanceof CompoundTag entry)) continue;
         UUID id = entryId(entry);
         if (id == null || active.items.containsKey(id) || active.unreadable.contains(id)) continue;
         ItemStack stack = entry.read("Stack", ItemStack.CODEC, ops(owner)).orElse(ItemStack.EMPTY);
         if (stack.isEmpty()) {
            active.unreadable.add(id);
            TheSiftMod.LOGGER.warn("Retaining unreadable Siftite recovery entry {} for {}", id, owner.getUUID());
            continue;
         }
         SiftiteReturnEntity returning = new SiftiteReturnEntity(ModEntities.SIFTITE_RETURN, owner.level());
         returning.configureManaged(owner.getUUID(), id, stack);
         returning.setPos(rift.position());
         if (owner.level().addFreshEntity(returning)) {
            active.items.put(id, returning);
            return !hasUnshown(owner, active);
         }
         return false;
      }
      return true;
   }

   public static boolean isFirst(ServerPlayer owner, UUID id) {
      Active active = ACTIVE.get(owner.getUUID());
      if (active == null) return false;
      for (Tag raw : items(owner, false)) {
         if (raw instanceof CompoundTag entry) {
            UUID key = entryId(entry);
            if (key != null && !active.unreadable.contains(key)) return key.equals(id);
         }
      }
      return false;
   }

   // Caller is the current visual for this ID. The authoritative queue is
   // changed at the same time as inventory insertion, before any player save.
   public static ItemStack deliver(ServerPlayer owner, UUID id, SiftiteReturnEntity visual) {
      if (!isCurrentItem(owner, id, visual) || !isFirst(owner, id)) return visual.getItem();
      ListTag queue = items(owner, false);
      for (int i = 0; i < queue.size(); i++) {
         if (!(queue.get(i) instanceof CompoundTag entry) || !id.equals(entryId(entry))) continue;
         ItemStack remaining = entry.read("Stack", ItemStack.CODEC, ops(owner)).orElse(ItemStack.EMPTY);
         if (remaining.isEmpty()) {
            ACTIVE.get(owner.getUUID()).unreadable.add(id);
            return ItemStack.EMPTY;
         }
         int count = remaining.getCount();
         // Inventory.add discards an uninsertable remainder for creative players.
         // Offer only real slot capacity and count what actually reached that slot.
         var inventory = owner.getInventory();
         while (!remaining.isEmpty()) {
            int slot = remaining.isDamaged() ? -1 : inventory.getSlotWithRemainingSpace(remaining);
            if (slot < 0) slot = inventory.getFreeSlot();
            if (slot < 0) break;

            int before = inventory.getItem(slot).getCount();
            int amount = Math.min(remaining.getCount(), inventory.getMaxStackSize(remaining) - before);
            if (amount <= 0) break;
            inventory.add(slot, remaining.copyWithCount(amount));
            int inserted = inventory.getItem(slot).getCount() - before;
            if (inserted <= 0) break;
            remaining.shrink(Math.min(amount, inserted));
         }
         if (remaining.getCount() < count) {
            if (remaining.isEmpty()) queue.remove(i);
            else entry.store("Stack", ItemStack.CODEC, ops(owner), remaining);
            ModAdvancements.award(owner, "the_sift/keep_inventory");
         }
         return remaining;
      }
      return ItemStack.EMPTY;
   }

   public static void clearTransientState() {
      ACTIVE.clear();
      LOADED_RECEIPTS.clear();
   }

   private static final class Active {
      final long due;
      MiniRiftEntity rift;
      final Map<UUID, SiftiteReturnEntity> items = new HashMap<>();
      final Set<UUID> unreadable = new HashSet<>();

      Active(long due) { this.due = due; }

      void discard() {
         // Only presentation entities are ever discarded here.
         if (rift != null && !rift.isRemoved() && !rift.isClosing()) rift.discard();
         rift = null;
         items.values().forEach(entity -> {
            if (!entity.isRemoved()) entity.discard();
         });
         items.clear();
      }
   }
}
