package mielon.thesift.fluid;

import mielon.thesift.block.ModBlocks;
import mielon.thesift.entity.MonarchEntity;
import mielon.thesift.particle.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

public final class IchorFluid extends WaterFluid {
   public IchorFluid(Fluid.Properties properties) {
      super(properties);
   }

   @Override
   protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState fluid) {
      if (IchorWaterlogging.flowBreaksPlant(state)) {
         Block.dropResources(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
         level.setBlock(pos, this.createLegacyBlock(fluid), 3);
      } else if (!IchorWaterlogging.canIchorlog(state)) {
         super.spreadTo(level, pos, state, direction, fluid);
      }
   }

   @Override
   public BlockState createLegacyBlock(FluidState state) {
      return ModFluids.ICHOR_BLOCK.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
   }

   @Override
   public boolean handleCauldronDrip(Fluid fluid, Level level, BlockPos pos) {
      if (fluid != this) {
         return false;
      }

      BlockState state = ModBlocks.ICHOR_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 1);
      level.setBlockAndUpdate(pos, state);
      level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
      level.levelEvent(1047, pos, 0);
      return true;
   }

   @Override
   protected boolean canConvertToSource(ServerLevel level) {
      return false;
   }

   @Override
   public int getSlopeFindDistance(LevelReader level) {
      return 6;
   }

   @Override
   protected FluidState getNewLiquid(ServerLevel level, BlockPos pos, BlockState state) {
      FluidState next = super.getNewLiquid(level, pos, state);
      return next.is(this) && !next.isSource() && !next.isFalling() && next.getAmount() > 6
         ? this.getFlowing(6)
         : next;
   }

   @Override
   public int getDropOff(LevelReader level) {
      return 1;
   }

   @Override
   public int getTickDelay(LevelReader level) {
      return 7;
   }

   @Override
   public void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
      super.animateTick(level, pos, state, random);
      IchorSoulAmbient.animate(level, pos, state, random);
      if (state.isSource() && level.getBlockState(pos.above()).isAir() && random.nextInt(8) == 0) {
         double surfaceY = pos.getY() + state.getHeight(level, pos) + 0.00625;
         level.addParticle(
            ModParticles.ICHOR_SURFACE_MIST,
            pos.getX() + 0.1 + random.nextDouble() * 0.8,
            surfaceY,
            pos.getZ() + 0.1 + random.nextDouble() * 0.8,
            0.0,
            0.0,
            0.0
         );
      }
   }

   @Override
   protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
      super.entityInside(level, pos, entity, effectApplier);
      applyMovementDrag(entity);
   }

   public static void applyMovementDrag(Entity entity) {
      if (!(entity instanceof Projectile) && !(entity instanceof MonarchEntity)) {
         entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.92, 0.94, 0.92));
      }
   }

}
