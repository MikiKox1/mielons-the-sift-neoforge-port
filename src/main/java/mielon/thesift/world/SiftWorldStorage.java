package mielon.thesift.world;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import mielon.thesift.block.SiftPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class SiftWorldStorage extends SavedData {
   private static final String RETURN_POINTS = "return_points";
   private static final String MAIN_PORTAL_ENTRANCES = "main_portal_entrances";
   private static final String PORTAL_GUARDS = "portal_guards";
   private static final String RIFT_ROUTES = "rift_routes";
   private static final SavedDataType<SiftWorldStorage> TYPE = new SavedDataType<>(
      Identifier.fromNamespaceAndPath("the_sift", "world_state"),
      SiftWorldStorage::new,
      CompoundTag.CODEC.xmap(SiftWorldStorage::new, SiftWorldStorage::saveTag),
      null
   );
   private final CompoundTag root;

   private SiftWorldStorage() {
      this(new CompoundTag());
   }

   private SiftWorldStorage(CompoundTag root) {
      this.root = root.copy();
   }

   private CompoundTag saveTag() {
      return this.root.copy();
   }

   private static SiftWorldStorage data(MinecraftServer server) {
      return server.getDataStorage().computeIfAbsent(TYPE);
   }

   public static Optional<BlockPos> getPortalAnchor(MinecraftServer server) {
      SiftWorldStorage data = data(server);
      CompoundTag tag = data.getOrMigrateDimensionState(server);
      return !tag.getBooleanOr("portal_generated", false)
         ? Optional.empty()
         : Optional.of(new BlockPos(tag.getIntOr("portal_x", 0), tag.getIntOr("portal_y", 64), tag.getIntOr("portal_z", 0)));
   }

   public static boolean claimFirstSiftEntry(MinecraftServer server, UUID playerId) {
      SiftWorldStorage data = data(server);
      CompoundTag entries = data.section("first_sift_entries");
      String key = playerId.toString();
      if (entries.contains(key)) {
         return false;
      }

      entries.putBoolean(key, true);
      data.root.put("first_sift_entries", entries);
      data.setDirty();
      return true;
   }

   public static void setPortalAnchor(MinecraftServer server, BlockPos anchor) {
      CompoundTag tag = new CompoundTag();
      tag.putBoolean("portal_generated", true);
      tag.putInt("portal_x", anchor.getX());
      tag.putInt("portal_y", anchor.getY());
      tag.putInt("portal_z", anchor.getZ());
      SiftWorldStorage data = data(server);
      data.root.put("dimension_state", tag);
      data.setDirty();
   }

   public static void saveReturnPoint(Entity entity) {
      MinecraftServer server = entity.level().getServer();
      if (server != null) {
         saveReturnPoint(server, entity.getUUID(), captureReturnPoint(entity));
      }
   }

   public static SiftWorldStorage.ReturnPoint captureReturnPoint(Entity entity) {
      return captureReturnPoint(entity, null);
   }

   public static SiftWorldStorage.ReturnPoint captureReturnPoint(Entity entity, BlockPos crossedPortal) {
      BlockPos portal = crossedPortal;
      if (portal == null) {
         portal = BlockPos.containing(entity.position());
         BlockPos min = BlockPos.containing(entity.getBoundingBox().minX, entity.getBoundingBox().minY, entity.getBoundingBox().minZ);
         BlockPos max = BlockPos.containing(entity.getBoundingBox().maxX, entity.getBoundingBox().maxY, entity.getBoundingBox().maxZ);
         for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (SiftPortalBlock.isActivePortal(entity.level().getBlockState(pos))) {
               portal = pos.immutable();
               break;
            }
         }
      }
      return new SiftWorldStorage.ReturnPoint(
         entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot(), portal
      );
   }

   public static void saveReturnPoint(MinecraftServer server, UUID entityId, SiftWorldStorage.ReturnPoint point) {
      CompoundTag tag = new CompoundTag();
      tag.putBoolean("valid", true);
      tag.putDouble("x", point.x());
      tag.putDouble("y", point.y());
      tag.putDouble("z", point.z());
      tag.putFloat("yaw", point.yaw());
      tag.putFloat("pitch", point.pitch());
      tag.putInt("portal_x", point.portalBlock().getX());
      tag.putInt("portal_y", point.portalBlock().getY());
      tag.putInt("portal_z", point.portalBlock().getZ());
      SiftWorldStorage data = data(server);
      data.putEntry(RETURN_POINTS, entityId, tag);
      // Do not overwrite a valid historic entrance until the new transfer
      // really succeeds, or a Rift could erase the last working main route.
      data.putEntry(MAIN_PORTAL_ENTRANCES, entityId, tag);
   }
   public static Optional<SiftWorldStorage.ReturnPoint> getReturnPoint(MinecraftServer server, UUID entityId) {
      return data(server).getOrMigrateEntry(server, RETURN_POINTS, entityId, "return/" + entityId).flatMap(SiftWorldStorage::parseReturnPoint);
   }

   public static Optional<SiftWorldStorage.ReturnPoint> getMainPortalEntrance(MinecraftServer server, UUID entityId) {
      Optional<CompoundTag> section = data(server).root.getCompound(MAIN_PORTAL_ENTRANCES);
      return section.flatMap(stored -> stored.getCompound(entityId.toString())).flatMap(SiftWorldStorage::parseReturnPoint);
   }

   private static Optional<SiftWorldStorage.ReturnPoint> parseReturnPoint(CompoundTag tag) {
      if (!tag.getBooleanOr("valid", false)) {
         return Optional.empty();
      }

      double x = tag.getDoubleOr("x", 0.5);
      double y = tag.getDoubleOr("y", 80.0);
      double z = tag.getDoubleOr("z", 0.5);
      return Optional.of(
         new SiftWorldStorage.ReturnPoint(
            x,
            y,
            z,
            tag.getFloatOr("yaw", 0.0F),
            tag.getFloatOr("pitch", 0.0F),
            new BlockPos(
               tag.getIntOr("portal_x", (int)Math.floor(x)), tag.getIntOr("portal_y", (int)Math.floor(y)), tag.getIntOr("portal_z", (int)Math.floor(z))
            )
         )
      );
   }

   public static void clearReturnPoint(MinecraftServer server, UUID entityId) {
      SiftWorldStorage data = data(server);
      data.preserveMainPortalEntrance(server, entityId);
      data.consumeEntry(server, RETURN_POINTS, entityId, "return/" + entityId);
   }

   private void preserveMainPortalEntrance(MinecraftServer server, UUID entityId) {
      Optional<CompoundTag> existing = this.root.getCompound(MAIN_PORTAL_ENTRANCES)
         .flatMap(section -> section.getCompound(entityId.toString()))
         .filter(tag -> parseReturnPoint(tag).isPresent());
      if (existing.isPresent()) {
         return;
      }
      this.getOrMigrateEntry(server, RETURN_POINTS, entityId, "return/" + entityId)
         .filter(tag -> parseReturnPoint(tag).isPresent())
         .ifPresent(tag -> this.putEntry(MAIN_PORTAL_ENTRANCES, entityId, tag));
   }

   public static void markPortalExitRequired(Entity entity) {
      MinecraftServer server = entity.level().getServer();
      if (server != null) {
         CompoundTag tag = new CompoundTag();
         tag.putBoolean("waiting_for_exit", true);
         data(server).putEntry("portal_guards", entity.getUUID(), tag);
      }
   }

   public static boolean requiresPortalExit(MinecraftServer server, UUID entityId) {
      return data(server)
         .getOrMigrateEntry(server, "portal_guards", entityId, "portal_guard/" + entityId)
         .map(tag -> tag.getBooleanOr("waiting_for_exit", false))
         .orElse(false);
   }

   public static void clearPortalExitRequired(MinecraftServer server, UUID entityId) {
      data(server).consumeEntry(server, PORTAL_GUARDS, entityId, "portal_guard/" + entityId);
   }

   public static void markRiftEntry(Entity entity) {
      MinecraftServer server = entity.level().getServer();
      if (server != null) {
         clearReturnPoint(server, entity.getUUID());
      }
   }

   public static void saveRiftRoute(MinecraftServer server, UUID entityId, UUID exitId, BlockPos source, long expires) {
      CompoundTag tag = new CompoundTag();
      tag.putString("exit", exitId.toString());
      tag.putInt("x", source.getX());
      tag.putInt("y", source.getY());
      tag.putInt("z", source.getZ());
      tag.putLong("expires", expires);
      data(server).putEntry("rift_routes", entityId, tag);
   }

   public static Optional<BlockPos> getRiftRoute(MinecraftServer server, UUID entityId, UUID exitId, long now) {
      SiftWorldStorage data = data(server);
      Optional<CompoundTag> optional = data.getOrMigrateEntry(server, "rift_routes", entityId, "rift_route/" + entityId);
      if (optional.isEmpty()) {
         return Optional.empty();
      }

      CompoundTag tag = optional.get();
      if (tag.getStringOr("exit", "").equals(exitId.toString()) && tag.getLongOr("expires", 0L) > now) {
         return Optional.of(new BlockPos(tag.getIntOr("x", 0), tag.getIntOr("y", 80), tag.getIntOr("z", 0)));
      }

      data.consumeEntry(server, RIFT_ROUTES, entityId, "rift_route/" + entityId);
      return Optional.empty();
   }

   private CompoundTag getOrMigrateDimensionState(MinecraftServer server) {
      Optional<CompoundTag> current = this.root.getCompound("dimension_state");
      if (current.isPresent()) {
         return current.get();
      } else {
         CompoundTag legacy = server.getCommandStorage().get(legacyId("dimension_state"));
         if (!legacy.isEmpty()) {
            CompoundTag migrated = legacy.copy();
            this.root.put("dimension_state", migrated);
            this.setDirty();
            return migrated;
         } else {
            return new CompoundTag();
         }
      }
   }

   private Optional<CompoundTag> getOrMigrateEntry(MinecraftServer server, String sectionName, UUID entityId, String legacyPath) {
      String key = entityId.toString();
      Optional<CompoundTag> section = this.root.getCompound(sectionName);
      if (section.isPresent()) {
         Optional<CompoundTag> current = section.get().getCompound(key);
         if (current.isPresent()) {
            // An empty entry is a durable consumption marker for a legacy record.
            return current.filter(tag -> !tag.isEmpty());
         }
      }

      CompoundTag legacy = server.getCommandStorage().get(legacyId(legacyPath));
      if (legacy.isEmpty()) {
         return Optional.empty();
      }

      this.putEntry(sectionName, entityId, legacy);
      return Optional.of(legacy);
   }

   private void putEntry(String sectionName, UUID entityId, CompoundTag value) {
      CompoundTag section = this.section(sectionName);
      section.put(entityId.toString(), value.copy());
      this.root.put(sectionName, section);
      this.setDirty();
   }

   private void removeEntry(String sectionName, UUID entityId) {
      Optional<CompoundTag> section = this.root.getCompound(sectionName);
      if (!section.isEmpty()) {
         CompoundTag entries = section.get();
         if (entries.remove(entityId.toString()) != null) {
            if (entries.isEmpty()) {
               this.root.remove(sectionName);
            } else {
               this.root.put(sectionName, entries);
            }

            this.setDirty();
         }
      }
   }

   private CompoundTag section(String name) {
      Optional<CompoundTag> current = this.root.getCompound(name);
      if (current.isPresent()) {
         return current.get();
      }

      CompoundTag created = new CompoundTag();
      this.root.put(name, created);
      return created;
   }

   // CommandStorage is a separate save file. Leave the old record intact;
   // an empty entry in the new file atomically records consumption.
   private void consumeEntry(MinecraftServer server, String sectionName, UUID entityId, String legacyPath) {
      if (!server.getCommandStorage().get(legacyId(legacyPath)).isEmpty()) {
         if (this.root.getCompound(sectionName).flatMap(entries -> entries.getCompound(entityId.toString()))
            .filter(CompoundTag::isEmpty).isEmpty()) {
            this.putEntry(sectionName, entityId, new CompoundTag());
         }
      } else {
         this.removeEntry(sectionName, entityId);
      }
   }

   public static void pruneExpiredRoutes(MinecraftServer server, long now) {
      SiftWorldStorage data = data(server);
      data.root.getCompound(RIFT_ROUTES).ifPresent(routes -> {
         for (String key : List.copyOf(routes.keySet())) {
            CompoundTag route = routes.getCompoundOrEmpty(key);
            if (!route.isEmpty() && route.getLongOr("expires", 0L) <= now) {
               UUID entityId;
               try {
                  entityId = UUID.fromString(key);
               } catch (IllegalArgumentException ignored) {
                  continue;
               }
               data.consumeEntry(server, RIFT_ROUTES, entityId, "rift_route/" + entityId);
            }
         }
      });
   }

   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      Entity entity = event.getEntity();
      // Chunk unload or dimension change is not destruction; retain all player tickets.
      if (!(event.getLevel() instanceof ServerLevel level) || entity instanceof Player
         || entity.getRemovalReason() == null || !entity.getRemovalReason().shouldDestroy()) return;

      MinecraftServer server = level.getServer();
      SiftWorldStorage data = data(server);
      UUID id = entity.getUUID();
      data.consumeEntry(server, RETURN_POINTS, id, "return/" + id);
      data.removeEntry(MAIN_PORTAL_ENTRANCES, id);
      data.consumeEntry(server, PORTAL_GUARDS, id, "portal_guard/" + id);
      data.consumeEntry(server, RIFT_ROUTES, id, "rift_route/" + id);
   }

   private static Identifier legacyId(String path) {
      return Identifier.fromNamespaceAndPath("the_sift", path);
   }

   public record ReturnPoint(double x, double y, double z, float yaw, float pitch, BlockPos portalBlock) {
   }

   static boolean hasBlendedPortalCoral(MinecraftServer server) {
      CompoundTag state = data(server).getOrMigrateDimensionState(server);
      return state.getBooleanOr("portal_coral_blended", false);
   }

   static void markPortalCoralBlended(MinecraftServer server) {
      SiftWorldStorage data = data(server);
      CompoundTag state = data.getOrMigrateDimensionState(server);
      state.putBoolean("portal_coral_blended", true);
      data.root.put("dimension_state", state);
      data.setDirty();
   }
}
