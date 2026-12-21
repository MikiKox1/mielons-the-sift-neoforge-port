package mielon.thesift.client;

import mielon.thesift.block.ModBlocks;
import mielon.thesift.client.compat.SiftShaderCompat;
import mielon.thesift.client.entity.BlubRenderer;
import mielon.thesift.client.entity.DarkSnifferRenderer;
import mielon.thesift.client.entity.EchoGolemRenderer;
import mielon.thesift.client.entity.MonarchProjectileRenderer;
import mielon.thesift.client.entity.MonarchRenderer;
import mielon.thesift.client.entity.NesterRenderer;
import mielon.thesift.client.entity.NuzzleRenderer;
import mielon.thesift.client.entity.PollinatorProjectileRenderer;
import mielon.thesift.client.entity.PollinatorRenderer;
import mielon.thesift.client.entity.ScavengerProjectileRenderer;
import mielon.thesift.client.entity.ScavengerRenderer;
import mielon.thesift.client.entity.SeedlingRenderer;
import mielon.thesift.client.entity.SingerRenderer;
import mielon.thesift.client.entity.SlabberRenderer;
import mielon.thesift.client.entity.StalkerRenderer;
import mielon.thesift.client.particle.IchorFluidParticle;
import mielon.thesift.client.particle.IchorSoulParticle;
import mielon.thesift.client.particle.IchorSurfaceParticle;
import mielon.thesift.client.particle.PollinatorDroolParticle;
import mielon.thesift.client.particle.SiftNoteParticle;
import mielon.thesift.client.particle.SiftParallaxParticle;
import mielon.thesift.client.particle.SingerSoundWaveParticle;
import mielon.thesift.client.particle.SoulParticle;
import mielon.thesift.client.particle.SoundWaveParticle;
import mielon.thesift.client.render.IchorCauldronRenderer;
import mielon.thesift.client.render.IchorFluidRendering;
import mielon.thesift.client.render.SiftCloudWeatherGate;
import mielon.thesift.client.render.SiftPortalRenderer;
import mielon.thesift.client.render.SiftPortalRenderTypes;
import mielon.thesift.client.render.SiftProceduralSkyRenderer;
import mielon.thesift.client.render.SonorousBeamRenderTypes;
import mielon.thesift.client.render.SonorousBeamRenderer;
import mielon.thesift.entity.ModEntities;
import mielon.thesift.particle.ModParticles;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class TheSiftClient {
   private static final ModelLayerLocation ASH_WILLOW_BOAT_LAYER = new ModelLayerLocation(
      Identifier.fromNamespaceAndPath("the_sift", "boat/ash_willow"), "main"
   );
   private static final ModelLayerLocation ASH_WILLOW_CHEST_BOAT_LAYER = new ModelLayerLocation(
      Identifier.fromNamespaceAndPath("the_sift", "chest_boat/ash_willow"), "main"
   );
   private static final ModelLayerLocation OVERGROWN_WILLOW_BOAT_LAYER = new ModelLayerLocation(
      Identifier.fromNamespaceAndPath("the_sift", "boat/overgrown_willow"), "main"
   );
   private static final ModelLayerLocation OVERGROWN_WILLOW_CHEST_BOAT_LAYER = new ModelLayerLocation(
      Identifier.fromNamespaceAndPath("the_sift", "chest_boat/overgrown_willow"), "main"
   );

   private TheSiftClient() {
   }

   public static void initialize() {
      SiftShaderCompat.initialize();
      SonorousBeamRenderTypes.initialize();
      SiftProceduralSkyRenderer.initialize();
      NeoForge.EVENT_BUS.addListener(SiftCloudWeatherGate::onExtract);
   }

   public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(OVERGROWN_WILLOW_BOAT_LAYER, BoatModel::createBoatModel);
      event.registerLayerDefinition(ASH_WILLOW_BOAT_LAYER, BoatModel::createBoatModel);
      event.registerLayerDefinition(OVERGROWN_WILLOW_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
      event.registerLayerDefinition(ASH_WILLOW_CHEST_BOAT_LAYER, BoatModel::createChestBoatModel);
   }

   public static void registerRenderers(RegisterEvent event) {
      registerEntityRenderer(event, ModEntities.OVERGROWN_WILLOW_BOAT, context -> new BoatRenderer(context, OVERGROWN_WILLOW_BOAT_LAYER));
      registerEntityRenderer(event, ModEntities.ASH_WILLOW_BOAT, context -> new BoatRenderer(context, ASH_WILLOW_BOAT_LAYER));
      registerEntityRenderer(event, ModEntities.OVERGROWN_WILLOW_CHEST_BOAT, context -> new BoatRenderer(context, OVERGROWN_WILLOW_CHEST_BOAT_LAYER));
      registerEntityRenderer(event, ModEntities.ASH_WILLOW_CHEST_BOAT, context -> new BoatRenderer(context, ASH_WILLOW_CHEST_BOAT_LAYER));
      registerBlockEntityRenderer(event, ModBlocks.ICHOR_CAULDRON_BLOCK_ENTITY, context -> new IchorCauldronRenderer());
      registerBlockEntityRenderer(event, ModBlocks.SIFT_PORTAL_BLOCK_ENTITY, context -> new SiftPortalRenderer());
      registerBlockEntityRenderer(event, ModBlocks.SONOROUS_DEEPSLATE_BLOCK_ENTITY, SonorousBeamRenderer::new);
      registerEntityRenderer(event, ModEntities.SINGER, SingerRenderer::new);
      registerEntityRenderer(event, ModEntities.ECHO_GOLEM, EchoGolemRenderer::new);
      registerEntityRenderer(event, ModEntities.DARK_SNIFFER, DarkSnifferRenderer::new);
      registerEntityRenderer(event, ModEntities.BLUB, BlubRenderer::new);
      registerEntityRenderer(event, ModEntities.SEEDLING, SeedlingRenderer::new);
      registerEntityRenderer(event, ModEntities.NESTER, NesterRenderer::new);
      registerEntityRenderer(event, ModEntities.SLABBER, SlabberRenderer::new);
      registerEntityRenderer(event, ModEntities.NUZZLE, NuzzleRenderer::new);
      registerEntityRenderer(event, ModEntities.STALKER, StalkerRenderer::new);
      registerEntityRenderer(event, ModEntities.SCAVENGER, ScavengerRenderer::new);
      registerEntityRenderer(event, ModEntities.SCAVENGER_PROJECTILE, ScavengerProjectileRenderer::new);
      registerEntityRenderer(event, ModEntities.MONARCH, context -> new MonarchRenderer(context, false));
      registerEntityRenderer(event, ModEntities.MONARCH_ECHO, context -> new MonarchRenderer(context, true));
      registerEntityRenderer(event, ModEntities.MONARCH_SUMMON_PROJECTILE, context -> new MonarchProjectileRenderer(context, true));
      registerEntityRenderer(event, ModEntities.MONARCH_EXPLOSION_PROJECTILE, context -> new MonarchProjectileRenderer(context, false));
      registerEntityRenderer(event, ModEntities.POLLINATOR, PollinatorRenderer::new);
      registerEntityRenderer(event, ModEntities.POLLINATOR_PROJECTILE, PollinatorProjectileRenderer::new);
   }

   public static void registerParticleProviders(RegisterEvent event) {
      registerSpriteSet(event, ModParticles.ICHOR_SOUL_SURFACE, IchorSoulParticle.SurfaceProvider::new);
      registerSpriteSet(event, ModParticles.ICHOR_SOUL_RISING, IchorSoulParticle.RisingProvider::new);
      registerSpriteSet(event, ModParticles.ICHOR_SOUL_BODY, IchorSoulParticle.BodyProvider::new);
      registerSpriteSet(event, ModParticles.POLLINATOR_DROOL, PollinatorDroolParticle.Provider::new);
      registerSpriteSet(event, ModParticles.SIFT_PARALLAX, SiftParallaxParticle.Provider::new);
      registerSpriteSet(event, ModParticles.SIFT_NOTE, SiftNoteParticle.Provider::new);
      registerSpriteSet(event, ModParticles.SOUND_WAVE, SoundWaveParticle.Provider::new);
      registerSpriteSet(event, ModParticles.SINGER_SOUND_WAVE, SingerSoundWaveParticle.Provider::new);
      registerSpriteSet(event, ModParticles.CANYON_SOUL, SoulParticle.RiseProvider::new);
      registerSpriteSet(event, ModParticles.SOUL_FRAGMENT, SoulParticle.FragmentProvider::new);
      registerSpriteSet(event, ModParticles.ICHOR_SURFACE_MIST, IchorSurfaceParticle.Provider::new);
      registerSpriteSet(event, ModParticles.ICHOR_BUBBLE, IchorFluidParticle.BubbleProvider::new);
      registerSpriteSet(event, ModParticles.ICHOR_SPLASH, IchorFluidParticle.SplashProvider::new);
      registerSpriteSet(event, ModParticles.ICHOR_RAIN_SPLASH, IchorFluidParticle.RainSplashProvider::new);
   }

   static <T extends Entity> void registerEntityRenderer(RegisterEvent event, EntityType<? extends T> type, EntityRendererProvider<T> provider) {
      event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> provider);
   }

   private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
      RegisterEvent event, BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider
   ) {
      event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> provider);
   }

   private static <T extends ParticleOptions> void registerSpriteSet(
      RegisterEvent event, ParticleType<T> type, ParticleResources.SpriteParticleRegistration<T> provider
   ) {
      event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type),
         () -> ParticleResources.instantiateSpriteParticleRegistration(type, provider));
   }
}
