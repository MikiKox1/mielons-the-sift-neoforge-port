package mielon.thesift.client.render;

import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import org.jspecify.annotations.Nullable;

public final class RiftRenderTypes {
   private static final RenderPipeline SURFACE_PIPELINE = RenderPipelines.finishDynamicPipeline(
      basePipeline(), id("rift_surface"), false, null,
      builder -> builder.withColorTargetState(ColorTargetState.DEFAULT).withDepthStencilState(DepthStencilState.DEFAULT)
   );
   private static final Identifier[] SIFT_TEXTURES = textures("sift");
   private static final Identifier[] OVERWORLD_TEXTURES = textures("overworld");
   private static final RenderType[] SIFT_SURFACES = surfaces(SIFT_TEXTURES);
   private static final RenderType[] OVERWORLD_SURFACES = surfaces(OVERWORLD_TEXTURES);
   public static final Identifier SIFT_TEXTURE = SIFT_TEXTURES[0];
   public static final RenderType SIFT = SIFT_SURFACES[0];
   public static final RenderType OVERWORLD = OVERWORLD_SURFACES[0];
   public static final RenderType GLOW = createType(SIFT_TEXTURE, true);

   public static Identifier texture(boolean targetSift, int variant) {
      return (targetSift ? SIFT_TEXTURES : OVERWORLD_TEXTURES)[Math.floorMod(variant, 8)];
   }

   public static RenderType surface(boolean targetSift, int variant) {
      return (targetSift ? SIFT_SURFACES : OVERWORLD_SURFACES)[Math.floorMod(variant, 8)];
   }

   private static Identifier[] textures(String destination) {
      Identifier[] textures = new Identifier[8];

      for (int i = 0; i < textures.length; i++) {
         String path = "textures/entity/rift/" + destination + "_" + (i + 1) + ".png";
         textures[i] = id(path);
      }

      return textures;
   }

   private static RenderType[] surfaces(Identifier[] textures) {
      RenderType[] surfaces = new RenderType[textures.length];

      for (int i = 0; i < textures.length; i++) {
         surfaces[i] = createType(textures[i], false);
      }

      return surfaces;
   }

   private RiftRenderTypes() {
   }

   public static void registerPipelines(RegisterRenderPipelinesEvent event) {
      event.registerStaticPipeline(SURFACE_PIPELINE, RenderPassLayouts.COLOR_DEPTH);
      event.registerStaticPipeline(glowPipeline(null), RenderPassLayouts.COLOR_DEPTH);
      event.registerDynamicPipelines((registrar, context) -> registrar.registerOit(RiftRenderTypes::glowPipeline));
   }

   private static RenderPipeline glowPipeline(@Nullable OitStage stage) {
      return RenderPipelines.dynamicPipeline(stage, id("rift_glow"), oitStage ->
         RenderPipelines.finishDynamicPipeline(basePipeline(), id("rift_glow"), true, oitStage,
            builder -> builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
               .withDepthStencilState(new DepthStencilState(DepthStencilState.DEFAULT.depthTest(), false))));
   }

   private static Builder basePipeline() {
      return RenderPipeline.builder()
         .withVertexShader(id("core/rift"))
         .withFragmentShader(id("core/rift"))
         .withBindGroupLayout(BindGroupLayouts.GLOBALS)
         .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
         .withBindGroupLayout(BindGroupLayouts.PROJECTION)
         .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
         .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
         .withPrimitiveTopology(PrimitiveTopology.QUADS)
         .withCull(true);
   }

   private static RenderType createType(Identifier texture, boolean glow) {
      var setup = glow ? RenderSetup.builder(RiftRenderTypes::glowPipeline) : RenderSetup.nonOitBuilder(SURFACE_PIPELINE);
      return RenderType.create("sift_rift_" + texture.getPath() + "_" + glow, setup.withTexture("Sampler0", texture).createRenderSetup());
   }

   private static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath("the_sift", path);
   }
}
