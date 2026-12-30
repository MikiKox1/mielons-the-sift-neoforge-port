package mielon.thesift.mixin;

import mielon.thesift.block.ModBlocks;
import mielon.thesift.fluid.IchorWaterlogging;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class LavaIchorMixins {
   private LavaIchorMixins() {
   }

   @Mixin(LiquidBlock.class)
   public abstract static class DownwardContact {
      @Inject(method = "onPlace", at = @At("TAIL"))
      private void theSift$solidifyIchorBelow(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston, CallbackInfo ci) {
         if (!level.isClientSide()) {
            BlockPos ichorPos;
            if (state.is(Blocks.LAVA) && level.getBlockState(pos).is(Blocks.LAVA)) {
               ichorPos = pos.below();
            } else {
               if (!IchorWaterlogging.isIchor(state.getFluidState().getType()) || !level.getFluidState(pos.above()).is(FluidTags.LAVA)) {
                  return;
               }

               ichorPos = pos;
            }

            BlockState ichorState = level.getBlockState(ichorPos);
            if (ichorState.getBlock() instanceof LiquidBlock && IchorWaterlogging.isIchor(ichorState.getFluidState().getType())) {
               BlockPos lavaPos = ichorPos.above();
               if (level.getFluidState(lavaPos).isSource()) {
                  level.setBlockAndUpdate(lavaPos, Blocks.OBSIDIAN.defaultBlockState());
                  level.levelEvent(1501, lavaPos, 0);
               } else {
                  level.setBlock(ichorPos, ModBlocks.SOULSHALE.defaultBlockState(), 3);
                  level.levelEvent(1501, ichorPos, 0);
               }
            }
         }
      }
   }

   @Mixin(LavaFluid.class)
   public abstract static class Flow {
      @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
      private void theSift$solidifyOnFlow(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState fluid, CallbackInfo ci) {
         if (direction == Direction.DOWN && state.getBlock() instanceof LiquidBlock && IchorWaterlogging.isIchor(level.getFluidState(pos).getType())) {
            level.setBlock(pos, ModBlocks.SOULSHALE.defaultBlockState(), 3);
            level.levelEvent(1501, pos, 0);
            ci.cancel();
         }
      }
   }
}
