package mielon.thesift.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class SiftCloudRenderPipelines {
   private static final Identifier SHADER = Identifier.fromNamespaceAndPath("the_sift", "core/rendertype_ichor_clouds");
   private static final RenderPipeline FANCY = create(true);
   private static final RenderPipeline FLAT = create(false);

   private SiftCloudRenderPipelines() {
   }

   public static RenderPipeline animatedClouds(RenderPipelines.CloudParameters parameters) {
      return parameters.hasBackFaceCulling() ? FANCY : FLAT;
   }

   private static RenderPipeline create(boolean fancy) {
      return RenderPipelines.clouds(new RenderPipelines.CloudParameters(fancy)).toBuilder()
         .withLocation(Identifier.fromNamespaceAndPath("the_sift", fancy ? "pipeline/ichor_clouds" : "pipeline/flat_ichor_clouds"))
         .withVertexShader(SHADER)
         .withFragmentShader(SHADER)
         .build();
   }

   public static void registerPipelines(RegisterRenderPipelinesEvent event) {
      event.registerStaticPipeline(FANCY, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(FLAT, RenderPassLayouts.COLOR_DEPTH);
   }
}
