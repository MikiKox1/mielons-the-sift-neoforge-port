package mielon.thesift.worldgen;

import mielon.thesift.block.ModBlocks;
import mielon.thesift.world.TheSiftDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class SiftPlantIntegrity {
   private SiftPlantIntegrity() {}

   static boolean isRooted(BlockState state) {
      return !state.hasProperty(DoublePlantBlock.HALF) || state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER;
   }

   private static boolean needsPartner(BlockState state) {
      return state.hasProperty(DoublePlantBlock.HALF)
         && (!state.is(Blocks.PITCHER_CROP) || !isRooted(state) || state.getValue(PitcherCropBlock.AGE) >= 3);
   }

   private static boolean managed(BlockState state) {
      return state.is(Blocks.PITCHER_CROP) || state.is(Blocks.PITCHER_PLANT) || state.is(ModBlocks.BLUBBY_BERRIES_BUSH);
   }

   private static BlockPos partnerPos(BlockPos pos, BlockState state) {
      return isRooted(state) ? pos.above() : pos.below();
   }

   private static boolean matches(BlockState state, BlockState other) {
      return other.is(state.getBlock()) && needsPartner(other) && isRooted(state) != isRooted(other)
         && (!state.is(Blocks.PITCHER_CROP) || state.getValue(PitcherCropBlock.AGE) >= 3
            && state.getValue(PitcherCropBlock.AGE).equals(other.getValue(PitcherCropBlock.AGE)));
   }

   static void clearPartner(WorldGenLevel level, BlockPos pos, BlockState state) {
      if (managed(state) && needsPartner(state)) {
         BlockPos otherPos = partnerPos(pos, state);
         if (level.ensureCanWrite(otherPos) && matches(state, level.getBlockState(otherPos))) {
            level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
         }
      }
   }

   // Called after chunk postprocessing, including old chunks. Inspect only the known rooted flora; no block updates, drops, neighbour loads or persistent scan index.
   public static void repair(LevelChunk chunk) {
      if (!(chunk.getLevel() instanceof ServerLevel level) || !level.dimension().equals(TheSiftDimension.LEVEL_KEY)) {
         return;
      }

      LevelChunkSection[] sections = chunk.getSections();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int i = 0; i < sections.length; i++) {
         LevelChunkSection section = sections[i];
         if (!section.maybeHas(CoveredGrowthCleanupFeature::isGroundPlant)) {
            continue;
         }
         int minY = chunk.getSectionYFromSectionIndex(i) * 16;
         for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
               for (int x = 0; x < 16; x++) {
                  BlockState state = section.getBlockState(x, y, z);
                  if (CoveredGrowthCleanupFeature.isGroundPlant(state)) {
                     pos.set(chunk.getPos().getMinBlockX() + x, minY + y, chunk.getPos().getMinBlockZ() + z);
                     if (isRooted(state) && !state.canSurvive(level, pos)
                        || needsPartner(state) && !matches(state, chunk.getBlockState(partnerPos(pos, state)))) {
                        chunk.setBlockState(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);
                     }
                  }
               }
            }
         }
      }
   }
}
