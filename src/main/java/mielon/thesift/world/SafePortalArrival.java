package mielon.thesift.world;

import net.minecraft.world.level.levelgen.Heightmap.Types;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import mielon.thesift.fluid.ModFluids;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SafePortalArrival {
   private SafePortalArrival() {
   }

   public static Optional<Vec3> find(ServerLevel level, Entity entity, Vec3 preferred) {
      if (safe(level, entity, preferred)) {
         return Optional.of(preferred);
      }
      int centerX = (int)Math.floor(preferred.x) >> 4;
      int centerZ = (int)Math.floor(preferred.z) >> 4;

      for (int x = centerX - 1; x <= centerX + 1; x++) {
         for (int z = centerZ - 1; z <= centerZ + 1; z++) {
            level.getChunk(x, z);
         }
      }

      Optional<Vec3> alignedFloor = dryCandidate(level, entity, preferred);
      if (alignedFloor.isPresent()) {
         return alignedFloor;
      }

      for (int ring = 0; ring <= 8; ring++) {
         for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -ring; dx <= ring; dx++) {
               for (int dz = -ring; dz <= ring; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) == ring) {
                     Vec3 candidate = preferred.add(dx, dy, dz);
                     Optional<Vec3> landing = dryCandidate(level, entity, candidate);
                     if (landing.isPresent()) {
                        return landing;
                     }
                  }
               }
            }
         }
      }

      return Optional.empty();
   }

   /**
    * A remembered Ancient City entrance is underground. Never substitute a
    * surface heightmap for its Y coordinate if the immediate portal is blocked.
    */
   public static Optional<Vec3> findNearRecordedPortal(ServerLevel level, Entity entity, Vec3 preferred) {
      Optional<Vec3> immediate = find(level, entity, preferred);
      if (immediate.isPresent()) {
         return immediate;
      }

      // Saved entry positions can be fractional in every axis. The fallback
      // must use centered blocks and exact floor heights or it can miss all
      // valid underground landings while intersecting neighboring walls.
      Vec3 aligned = new Vec3(Math.floor(preferred.x) + 0.5, Math.ceil(preferred.y), Math.floor(preferred.z) + 0.5);
      final int horizontal = 16;
      final int vertical = 8;
      int minChunkX = (int)Math.floor(preferred.x - horizontal - 1.0) >> 4;
      int maxChunkX = (int)Math.floor(preferred.x + horizontal + 1.0) >> 4;
      int minChunkZ = (int)Math.floor(preferred.z - horizontal - 1.0) >> 4;
      int maxChunkZ = (int)Math.floor(preferred.z + horizontal + 1.0) >> 4;
      for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
         for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
            level.getChunk(chunkX, chunkZ);
         }
      }

      Vec3 water = null;
      for (int ring = 0; ring <= horizontal; ring++) {
         for (int height = 0; height <= vertical; height++) {
            // Prefer standing on the same floor, then search down and up.
            for (int variant = 0; variant < (height == 0 ? 1 : 2); variant++) {
               int dy = variant == 0 ? -height : height;
               for (int dx = -ring; dx <= ring; dx++) {
                  for (int dz = -ring; dz <= ring; dz++) {
                     if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) {
                        continue;
                     }
                     Vec3 candidate = aligned.add(dx, dy, dz);
                     Optional<Vec3> landing = dryCandidate(level, entity, candidate);
                     if (landing.isPresent()) {
                        return landing;
                     }
                     if (water == null && safeWaterSurface(level, entity, candidate)) {
                        water = candidate;
                     }
                  }
               }
            }
         }
      }
      return Optional.ofNullable(water);
   }

   private static Optional<Vec3> dryCandidate(ServerLevel level, Entity entity, Vec3 target) {
      if (safe(level, entity, target)) {
         return Optional.of(target);
      }
      // Heightmaps count a slab/snow layer as a full block; stand on its actual collision top.
      BlockPos floor = BlockPos.containing(target.x, target.y - 0.1, target.z);
      if (!level.hasChunkAt(floor)) {
         return Optional.empty();
      }
      var shape = level.getBlockState(floor).getCollisionShape(level, floor);
      if (!shape.isEmpty()) {
         double y = floor.getY() + shape.max(Axis.Y);
         Vec3 adjusted = new Vec3(target.x, y, target.z);
         if (Math.abs(y - target.y) <= 1.0 && y != target.y && safe(level, entity, adjusted)) {
            return Optional.of(adjusted);
         }
      }
      return Optional.empty();
   }

   public static boolean safe(ServerLevel level, Entity entity, Vec3 target) {
      if (!clear(level, entity, target)) {
         return false;
      }
      Vec3 delta = target.subtract(entity.position());
      AABB feet = entity.getBoundingBox().move(delta);
      AABB support = new AABB(feet.minX, feet.minY - 0.1, feet.minZ, feet.maxX, feet.minY + 0.01, feet.maxZ);
      return level.getBlockCollisions(entity, support).iterator().hasNext();
   }

   private static boolean clear(ServerLevel level, Entity entity, Vec3 target) {
      Vec3 delta = target.subtract(entity.position());

      for (Entity traveler : entity.getSelfAndPassengers().toList()) {
         AABB box = traveler.getBoundingBox().move(delta).deflate(1.0E-6);
         if (box.minY < level.getMinY() || box.maxY >= level.getMaxY() || !level.getWorldBorder().isWithinBounds(box)) {
            return false;
         }

         for (int x = (int)Math.floor(box.minX) >> 4; x <= (int)Math.floor(box.maxX) >> 4; x++) {
            for (int z = (int)Math.floor(box.minZ) >> 4; z <= (int)Math.floor(box.maxZ) >> 4; z++) {
               if (level.getChunkSource().getChunkNow(x, z) == null) {
                  return false;
               }
            }
         }

         if (!level.noCollision(traveler, box)) {
            return false;
         }

         if (level.containsAnyLiquid(box)) {
            return false;
         }

         // Include the supporting surface as well as collision-free hazards inside the body.
         for (BlockPos pos : BlockPos.betweenClosed(
            BlockPos.containing(box.minX, box.minY - 0.1, box.minZ),
            BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (hazardous(level.getBlockState(pos))) return false;
         }
      }

      return true;
   }

   private static boolean safeWaterSurface(ServerLevel level, Entity entity, Vec3 target) {
      // Only ordinary source water, not the WATER tag (which includes damaging Ichor).
      // The entire traveler/passenger group must still fit in breathable air.
      BlockPos below = BlockPos.containing(target.x, target.y - 0.1, target.z);
      BlockState state = level.getBlockState(below);
      if (!state.is(Blocks.WATER) || !state.getFluidState().isSource() || !clear(level, entity, target)) {
         return false;
      }
      AABB feet = entity.getBoundingBox().move(target.subtract(entity.position())).deflate(1.0E-6);
      for (BlockPos pos : BlockPos.betweenClosed(
         BlockPos.containing(feet.minX, feet.minY - 0.1, feet.minZ),
         BlockPos.containing(feet.maxX, feet.minY - 0.1, feet.maxZ))) {
         BlockState support = level.getBlockState(pos);
         if (!support.is(Blocks.WATER) || !support.getFluidState().isSource()) {
            return false;
         }
      }
      return true;
   }

   static boolean hazardous(BlockState state) {
      return state.is(Blocks.LAVA) || state.is(ModFluids.ICHOR_BLOCK) || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)
         || state.is(Blocks.CACTUS) || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE)
         || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.POINTED_DRIPSTONE)
         || ((state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) && state.getValue(CampfireBlock.LIT));
   }

   public static Optional<Vec3> findForEntry(ServerLevel level, Entity entity, Vec3 preferred) {
      Optional<Vec3> nearby = find(level, entity, preferred);
      if (nearby.isPresent()) {
         return nearby;
      }

      Vec3 water = null;
      for (int ring = 0; ring <= 8; ring++) {
         for (int dx = -ring; dx <= ring; dx++) {
            for (int dz = -ring; dz <= ring; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) == ring) {
                  double x = preferred.x + dx;
                  double z = preferred.z + dz;
                  int y = level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(x), (int)Math.floor(z));
                  Vec3 candidate = new Vec3(x, y, z);
                  Optional<Vec3> landing = dryCandidate(level, entity, candidate);
                  if (landing.isPresent()) {
                     return landing;
                  }
                  if (water == null && safeWaterSurface(level, entity, candidate)) {
                     water = candidate;
                  }
               }
            }
         }
      }

      return water != null ? Optional.of(water) : findNearRecordedPortal(level, entity, preferred);
   }
}
