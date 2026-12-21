package mielon.thesift.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mielon.thesift.client.render.IchorQuadUv;
import mielon.thesift.fluid.IchorWaterlogging;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidRenderer.Output;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(FluidRenderer.class)
public abstract class IchorFluidUvMixin {
   @Unique
   private static final ThreadLocal<QuadContext> THE_SIFT$QUAD = new ThreadLocal<>();

   @WrapMethod(method = "tesselate")
   private void theSift$mapIchor(
      BlockAndTintGetter level, BlockPos pos, Output output, BlockState block, FluidState fluid, Operation<Void> original
   ) {
      QuadContext previous = THE_SIFT$QUAD.get();
      if (IchorWaterlogging.isIchor(fluid.getType())) {
         THE_SIFT$QUAD.set(new QuadContext(pos));
      } else if (previous != null) {
         THE_SIFT$QUAD.remove();
      }

      try {
         original.call(level, pos, output, block, fluid);
      } finally {
         if (previous == null) {
            THE_SIFT$QUAD.remove();
         } else {
            THE_SIFT$QUAD.set(previous);
         }
      }
   }

   @ModifyExpressionValue(
      method = "tesselate",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/sprite/Material$Baked;sprite()Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;")
   )
   private TextureAtlasSprite theSift$captureSprite(TextureAtlasSprite sprite) {
      QuadContext context = THE_SIFT$QUAD.get();
      if (context != null) {
         context.sprite = sprite;
      }

      return sprite;
   }

   @ModifyArgs(
      method = "tesselate",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/block/FluidRenderer;addFace(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;Lnet/minecraft/client/renderer/block/FluidRenderer$Output;FFFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFLorg/joml/Vector3fc;FFIIILnet/minecraft/core/Direction;Z)V"
      ),
      require = 3
   )
   private void theSift$useWorldUv(Args args) {
      QuadContext context = THE_SIFT$QUAD.get();
      if (context == null || context.sprite == null) {
         return;
      }

      Identifier name = context.sprite.contents().name();
      if (!name.getNamespace().equals("the_sift") || !name.getPath().equals("block/ichor_still") && !name.getPath().equals("block/ichor_flow")) {
         return;
      }

      // 26.4 packs each face from four block-local positions. Rewrite only its UVs
      // before vanilla creates both the front and back faces with the same mapping.
      for (int i = 0; i < 4; i++) {
         Vector3fc vertex = args.get(5 + i * 3);
         context.uv.blockVertex(i, vertex.x(), vertex.y(), vertex.z());
      }

      for (int i = 0; i < 4; i++) {
         args.set(6 + i * 3, context.sprite.getU(context.uv.u(i)));
         args.set(7 + i * 3, context.sprite.getV(context.uv.v(i)));
      }
   }

   @Unique
   private static final class QuadContext {
      private final IchorQuadUv uv;
      private TextureAtlasSprite sprite;

      private QuadContext(BlockPos pos) {
         this.uv = new IchorQuadUv(pos.getX(), pos.getY(), pos.getZ());
      }
   }
}
