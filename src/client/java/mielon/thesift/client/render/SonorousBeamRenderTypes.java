package mielon.thesift.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import mielon.thesift.client.compat.SiftShaderCompat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.jspecify.annotations.Nullable;

public final class SonorousBeamRenderTypes {
   private static final Identifier BEAM_TEXTURE = id("textures/block/sonorous_deepslate_beam.png");
   private static final RenderType PHOTON_BEAM = RenderTypes.entityTranslucent(BEAM_TEXTURE);
   private static final Identifier BEAM_PIPELINE_ID = id("sonorous_beam_depth");
   private static final Identifier OVERLAY_PIPELINE_ID = id("sonorous_beam_water_overlay");
   private static final DepthStencilState OVERLAY_DEPTH = new DepthStencilState(CompareOp.ALWAYS_PASS, false);
   public static final RenderType BEAM = RenderType.create(
      "the_sift_sonorous_beam", RenderSetup.builder(stage -> pipeline(false, stage)).withTexture("Sampler0", BEAM_TEXTURE).createRenderSetup()
   );
   public static final RenderType WATER_OVERLAY = RenderType.create(
      "the_sift_sonorous_beam_water_overlay",
      RenderSetup.builder(stage -> pipeline(true, stage)).withTexture("Sampler0", BEAM_TEXTURE).createRenderSetup()
   );

   private static RenderPipeline pipeline(boolean overlay, @Nullable OitStage stage) {
      Identifier pipelineId = overlay ? OVERLAY_PIPELINE_ID : BEAM_PIPELINE_ID;
      return RenderPipelines.dynamicPipeline(stage, pipelineId, oitStage -> {
         var builder = RenderPipeline.builder()
            .withVertexShader(id("core/sonorous_beam"))
            .withFragmentShader(id("core/sonorous_beam"))
            .withBindGroupLayout(BindGroupLayouts.GLOBALS)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.BLOCK)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false);
         if (oitStage == null) {
            builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
               .withDepthStencilState(overlay ? OVERLAY_DEPTH : DepthStencilState.DEFAULT);
         }
         RenderPipeline pipeline = RenderPipelines.finishDynamicPipeline(builder, pipelineId, true, oitStage, null);
         // The water overlay deliberately bypasses depth testing in all three OIT subpasses.
         return overlay && oitStage != null ? pipeline.toBuilder().withDepthStencilState(OVERLAY_DEPTH).build() : pipeline;
      });
   }

   private SonorousBeamRenderTypes() {
   }

   public static void registerPipelines(RegisterRenderPipelinesEvent event) {
      event.registerStaticPipeline(pipeline(false, null), RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(pipeline(true, null), RenderPassLayouts.COLOR_DEPTH);
      event.registerDynamicPipelines((registrar, context) -> {
         registrar.registerOit(stage -> pipeline(false, stage));
         registrar.registerOit(stage -> pipeline(true, stage));
      });
   }

   public static RenderType beam() {
      // Photon applies beacon-specific fog/alpha rules to its BEACON_BEAM program.
      // The standard entity path preserves this mod's colored, scrolling beam.
      return SiftShaderCompat.isShaderPackInUse() && SiftShaderCompat.isPhotonShaderPackSelected()
         ? PHOTON_BEAM : BEAM;
   }

   public static void initialize() {
      SiftShaderCompat.assignPipeline(pipeline(false, null), "BEACON_BEAM");
      SiftShaderCompat.assignPipeline(pipeline(true, null), "BEACON_BEAM");
   }

   private static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath("the_sift", path);
   }
}
