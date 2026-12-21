package mielon.thesift.block;

import mielon.thesift.particle.ModParticles;
import mielon.thesift.worldgen.SiftLandmarkTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jspecify.annotations.Nullable;

public final class SoulBlock extends Block {
   public SoulBlock(Properties properties) {
      super(properties);
   }

   @Override
   protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      if (!level.isClientSide() && !oldState.is(this)) {
         SiftLandmarkTracker.record(SiftLandmarkTracker.Kind.SOUL_CANYON_SOUL_BLOCK, pos);
      }
   }

   @Override
   protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
      super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
      SiftLandmarkTracker.forget(SiftLandmarkTracker.Kind.SOUL_CANYON_SOUL_BLOCK, pos);
   }

   @Override
   protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience, @Nullable Entity breaker) {
      super.spawnAfterBreak(state, level, pos, tool, dropExperience, breaker);
      RandomSource random = level.getRandom();
      level.sendParticles(
         ModParticles.CANYON_SOUL,
         pos.getX() - 1.75 + random.nextDouble() * 4.5,
         pos.getY() + 0.95,
         pos.getZ() - 1.75 + random.nextDouble() * 4.5,
         1,
         0.04,
         0.01,
         0.04,
         0.0
      );
   }
}
