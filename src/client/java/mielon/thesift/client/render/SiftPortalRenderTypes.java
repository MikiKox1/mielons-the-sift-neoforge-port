package mielon.thesift.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import java.util.Optional;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class SiftPortalRenderTypes {
   private static final Identifier WHITE = Identifier.fromNamespaceAndPath("the_sift", "textures/misc/portal_white.png");
   public static final RenderType SURFACE = RenderTypes.beaconBeam(WHITE, true);
   public static final RenderType RIM = SURFACE;
   public static final RenderType CORE = RenderTypes.beaconBeam(WHITE, false);
   private static final RenderType SHADER_SURFACE = RenderTypes.entityTranslucent(WHITE);
   // Shaderpacks reinterpret BEACON_BEAM as an opaque G-buffer program. A
   // regular entity cutout writes a solid backdrop, while animated tiles and
   // frame accents pass through the shaderpack's translucent entity program.
   public static final RenderType SHADER_BACKING = RenderTypes.entityCutout(WHITE);
   private static final RenderType SHADER_RIM = RenderTypes.entityTranslucent(WHITE);
   private static final RenderType SHADER_CORE = RenderTypes.entityTranslucent(WHITE);
   // Iris on MC26.4.1 copies the original beacon mapping through toBuilder().
   private static final RenderPipeline DEPTH_PIPELINE = RenderPipelines.beaconBeam(new RenderPipelines.BeaconBeamParameters(false, null)).toBuilder()
      .withLocation(Identifier.fromNamespaceAndPath("the_sift", "pipeline/portal_depth_mask"))
      .withColorTargetState(new ColorTargetState(Optional.empty(), ColorTargetState.WRITE_NONE))
      .withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), true))
      .withCull(false)
      .build();
   public static final RenderType DEPTH = RenderType.create(
      "the_sift_portal_depth", RenderSetup.nonOitBuilder(DEPTH_PIPELINE).withTexture("Sampler0", WHITE).createRenderSetup()
   );

   public static RenderType surface(boolean shaderPack) {
      return shaderPack ? SHADER_SURFACE : SURFACE;
   }

   public static RenderType rim(boolean shaderPack) {
      return shaderPack ? SHADER_RIM : RIM;
   }

   public static RenderType core(boolean shaderPack) {
      return shaderPack ? SHADER_CORE : CORE;
   }

   public static void registerPipelines(RegisterRenderPipelinesEvent event) {
      event.registerStaticPipeline(DEPTH_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
   }

   private SiftPortalRenderTypes() {
   }
}
