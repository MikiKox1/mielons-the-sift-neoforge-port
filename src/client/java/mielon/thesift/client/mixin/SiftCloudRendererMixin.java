package mielon.thesift.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import mielon.thesift.client.compat.SiftShaderCompat;
import mielon.thesift.client.render.SiftCloudRenderPipelines;
import mielon.thesift.world.TheSiftDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CloudRenderer.class)
public abstract class SiftCloudRendererMixin {
   // 26.4 renders clouds into their own texture. Vanilla composites that texture
   // in either its regular translucent pass or its order-independent passes.
   @Redirect(
      method = "render(Lnet/minecraft/client/CloudStatus;Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/pipeline/RenderPipelines;clouds(Lnet/minecraft/client/renderer/pipeline/RenderPipelines$CloudParameters;)Lcom/mojang/blaze3d/pipeline/RenderPipeline;")
   )
   private RenderPipeline theSift$useAnimatedIchorClouds(RenderPipelines.CloudParameters parameters) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null && level.dimension().equals(TheSiftDimension.LEVEL_KEY) && !SiftShaderCompat.isShaderPackInUse()) {
         return SiftCloudRenderPipelines.animatedClouds(parameters);
      }
      return RenderPipelines.clouds(parameters);
   }
}
