package mielon.thesift.client;

import java.util.IdentityHashMap;
import java.util.Map;
import mielon.thesift.TheSiftMod;
import java.util.List;
import mielon.thesift.block.ModBlocks;
import mielon.thesift.client.render.WillowFoliageTint;
import net.minecraft.client.color.block.BlockTintSources;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import mielon.thesift.client.armor.SifterCapRenderer;
import mielon.thesift.client.loading.SiftLoadingBackgroundRenderer;
import mielon.thesift.client.render.IchorFluidRendering;
import mielon.thesift.client.render.RiftRenderTypes;
import mielon.thesift.client.render.SiftCloudRenderPipelines;
import mielon.thesift.client.render.SiftPortalRenderTypes;
import mielon.thesift.client.render.SiftProceduralSkyRenderer;
import mielon.thesift.client.render.SonorousBeamRenderTypes;
import mielon.thesift.item.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = TheSiftMod.MOD_ID, value = Dist.CLIENT)
public final class ClientModEvents {
   private ClientModEvents() {
   }

   @SubscribeEvent
   private static void registerWillowFoliage(RegisterColorHandlersEvent.BlockTintSources event) {
      event.register(List.of(BlockTintSources.constant(-1), new WillowFoliageTint()),
         ModBlocks.OVERGROWN_WILLOW_FOLIAGE, ModBlocks.ASH_WILLOW_FOLIAGE);
   }

   // RenderPearl pipelines and their OIT stages must enter the 26.4 registry
   // before any render setup can compile them.
   @SubscribeEvent
   private static void registerCustomPipelines(RegisterRenderPipelinesEvent event) {
      RiftRenderTypes.registerPipelines(event);
      SiftPortalRenderTypes.registerPipelines(event);
      SonorousBeamRenderTypes.registerPipelines(event);
      SiftCloudRenderPipelines.registerPipelines(event);
      SiftProceduralSkyRenderer.registerPipelines(event);
      SiftLoadingBackgroundRenderer.registerPipelines(event);
   }

   @SubscribeEvent
   private static void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(TheSiftClient::initialize);
   }

   @SubscribeEvent
   private static void registerItemExtensions(RegisterClientExtensionsEvent event) {
      event.registerItem(new IClientItemExtensions() {
         private final Map<HumanoidModel<?>, SifterCapRenderer> models = new IdentityHashMap<>();

         @Override
         @SuppressWarnings("rawtypes")
         public Model getGenericArmorModel(ItemStack stack, LayerType layer, Model original) {
            return original instanceof HumanoidModel<?> humanoid
               ? this.models.computeIfAbsent(humanoid, SifterCapRenderer::new)
               : original;
         }
      }, ModItems.SIFTER_CAP);
   }

   @SubscribeEvent
   private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
      TheSiftClient.registerLayerDefinitions(event);
   }

   @SubscribeEvent
   private static void registerClientProviders(RegisterEvent event) {
      var registry = event.getRegistryKey();
      if (registry.equals(ClientRegistries.ENTITY_RENDERER) || registry.equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
         TheSiftClient.registerRenderers(event);
         RiftClientInitializer.registerRenderers(event);
      } else if (registry.equals(ClientRegistries.PARTICLE_PROVIDER)) {
         TheSiftClient.registerParticleProviders(event);
      }
   }

   @SubscribeEvent
   private static void clientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
      RiftClientInitializer.clearMapColors();
   }

   @SubscribeEvent
   private static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
      RiftClientInitializer.registerPayloadHandlers(event);
   }

   @SubscribeEvent
   private static void registerFluidModels(RegisterFluidModelsEvent event) {
      IchorFluidRendering.register(event);
   }
}
