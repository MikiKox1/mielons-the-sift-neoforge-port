package mielon.thesift.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mielon.thesift.entity.ScavengerEntity;
import mielon.thesift.fluid.IchorFluid;
import mielon.thesift.particle.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidIds;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class IchorEntitySplashMixin {
   @Shadow
   protected abstract void doWaterSplashEffect();

   @Unique
   private boolean theSift$wasInIchor;
   @Unique
   private boolean theSift$wasInWater;
   @Unique
   private boolean theSift$wereEyesInWaterLikeFluid;
   @Unique
   private boolean theSift$ichorSplash;
   @Unique
   private double theSift$splashSurface;

   @Inject(method = "updateFluidInteraction", at = @At("HEAD"))
   private void theSift$rememberWetState(CallbackInfoReturnable<Boolean> cir) {
      Entity entity = (Entity)(Object)this;
      this.theSift$wasInWater = theSift$inVanillaWater(entity);
      this.theSift$wasInIchor = theSift$inIchor(entity);
      this.theSift$wereEyesInWaterLikeFluid = entity.isEyeInFluidMatching((mob, fluid, height) -> fluid.is(FluidIds.WATER) || fluid.value() instanceof IchorFluid);
   }

   @Inject(method = "onEnterFluid", at = @At("HEAD"), cancellable = true)
   private void theSift$enterIchor(Holder<Fluid> fluid, CallbackInfo ci) {
      // Vanilla now dispatches by fluid type. Ichor and water previously shared
      // one entry splash, including where both fluids touch the same entity.
      if (fluid.value() instanceof IchorFluid) {
         Entity entity = (Entity)(Object)this;
         if (!this.theSift$wasInIchor && !this.theSift$wasInWater && !theSift$inVanillaWater(entity)) {
            this.doWaterSplashEffect();
         }
      } else if (fluid.is(FluidIds.WATER) && this.theSift$wasInIchor) {
         ci.cancel();
      }
   }

   @Inject(method = "isInWater", at = @At("RETURN"), cancellable = true)
   private void theSift$treatIchorAsWater(CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ() && theSift$inIchor((Entity)(Object)this)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "isUnderWater", at = @At("RETURN"), cancellable = true)
   private void theSift$treatIchorAsSubmersion(CallbackInfoReturnable<Boolean> cir) {
      // 26.3 sampled water-like fluid at eye level before refreshing the
      // interaction tracker, then required current body contact as well.
      if (!cir.getReturnValueZ() && this.theSift$wereEyesInWaterLikeFluid) {
         Entity entity = (Entity)(Object)this;
         if (theSift$inIchor(entity) || this.theSift$wasInIchor && theSift$inVanillaWater(entity)) {
            cir.setReturnValue(true);
         }
      }
   }

   @Unique
   private static boolean theSift$inIchor(Entity entity) {
      return entity.isInFluidMatching((mob, fluid, height) -> fluid.value() instanceof IchorFluid);
   }

   @Unique
   private static boolean theSift$inVanillaWater(Entity entity) {
      // Do not call the modded isInWater() here: splash dedupe needs exact water.
      return entity.getFluidInteraction().isInFluid(FluidIds.WATER);
   }

   @Inject(method = "doWaterSplashEffect", at = @At("HEAD"), require = 1)
   private void theSift$findSplashFluid(CallbackInfo ci) {
      Entity entity = (Entity)(Object)this;
      Level level = entity.level();
      AABB box = entity.getBoundingBox().deflate(0.001);
      this.theSift$ichorSplash = false;
      this.theSift$splashSurface = entity.getY();

      for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY - 0.05, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
         if (level.hasChunkAt(pos)) {
            FluidState fluid = level.getFluidState(pos);
            double surface = pos.getY() + fluid.getHeight(level, pos);
            if (fluid.getType() instanceof IchorFluid && surface > box.minY - 0.05) {
               this.theSift$ichorSplash = true;
               this.theSift$splashSurface = Math.max(this.theSift$splashSurface, surface);
            }
         }
      }
   }

   @WrapOperation(
      method = "doWaterSplashEffect",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"),
      require = 2
   )
   private void theSift$fluidSplash(
      Level level, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd, Operation<Void> original
   ) {
      Entity entity = (Entity)(Object)this;
      if (this.theSift$ichorSplash) {
         boolean bubble = particle.getType() == ParticleTypes.BUBBLE;
         if (bubble || particle.getType() == ParticleTypes.SPLASH) {
            particle = bubble ? ModParticles.ICHOR_BUBBLE : ModParticles.ICHOR_SPLASH;
            y = this.theSift$splashSurface + (bubble ? -0.04 : 0.03);
         }
      }

      if (entity instanceof ScavengerEntity) {
         x = entity.getX() + (x - entity.getX()) * 0.4;
         z = entity.getZ() + (z - entity.getZ()) * 0.4;
         xd *= 0.35;
         zd *= 0.35;
      }

      original.call(level, particle, x, y, z, xd, yd, zd);
   }
}
