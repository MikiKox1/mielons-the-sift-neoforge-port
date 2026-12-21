package mielon.thesift.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import java.util.concurrent.CompletableFuture;
import mielon.thesift.world.TheSiftDimension;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkStatusTasks.class)
public abstract class SiftDecorationNoiseBiomesMixin {
   @WrapOperation(
      method = "generateFeatures",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/status/ChunkStatusTasks;dropNoiseBiomes(Lnet/minecraft/world/level/chunk/ChunkAccess;)V"),
      require = 1
   )
   private static void theSift$retainRawCaveBiomes(
      ChunkAccess chunk, Operation<Void> original, @Local(argsOnly = true) WorldGenContext context, @Share("deferNoiseBiomeDrop") LocalBooleanRef defer
   ) {
      if (chunk instanceof ProtoChunk && context.level().dimension().equals(TheSiftDimension.LEVEL_KEY)) {
         defer.set(true);
      } else {
         original.call(chunk);
      }
   }

   @Inject(method = "generateFeatures", at = @At("RETURN"), require = 1)
   private static void theSift$dropAfterDecoration(
      WorldGenContext context,
      ChunkStep step,
      StaticCache2D<?> chunks,
      ChunkAccess chunk,
      CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir,
      @Share("deferNoiseBiomeDrop") LocalBooleanRef defer
   ) {
      if (defer.get() && chunk instanceof ProtoChunk proto) {
         proto.setNoiseBiomeChunk(null);
      }
   }
}
