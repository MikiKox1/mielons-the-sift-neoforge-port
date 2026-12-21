package mielon.thesift.fluid;

import mielon.thesift.block.ModBlocks;
import mielon.thesift.platform.ModRegistration;
import mielon.thesift.sound.ModSounds;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidInstance;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.RegisterCauldronFluidContentEvent;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;

public final class ModFluids {
   private static boolean neoForgeInteractionsRegistered;
   public static final ResourceKey<Fluid> ICHOR_KEY = ResourceKey.create(BuiltInRegistries.FLUID.key(), id("ichor"));
   private static final Identifier LEGACY_FLOWING_ICHOR_ID = id("flowing_ichor");
   public static final ResourceKey<Item> ICHOR_BUCKET_KEY = ResourceKey.create(BuiltInRegistries.ITEM.key(), id("ichor_bucket"));
   public static final FlowingFluid ICHOR = ModRegistration.register(
      BuiltInRegistries.FLUID,
      ICHOR_KEY,
      new IchorFluid(Fluid.Properties.of()
         .bucketItem(ICHOR_BUCKET_KEY)
         .soundEvent(ModSounds.ICHOR_BUCKET_FILL)
         .dripParticle(ParticleTypes.DRIPPING_WATER)
         .explosionResistance(100.0F)
         .drag(0.8F)
         .fogType(FogType.WATER)
         .useCameraPositionForFogDetection()
         .fallDistanceMultiplier(0.0F)
         .pathfindable()
         .descriptionId("block.the_sift.ichor")
         .lightEmission(IchorState.LIGHT_LEVEL)
         .canDrown(true)
         .canExtinguish(true)
         .supportsBoating(true)
         .canHydrate(true)
         .sound(SoundActions.BUCKET_EMPTY, ModSounds.ICHOR_BUCKET_EMPTY)
         .dripstoneTransfer(0.17578125, ParticleTypes.DRIPPING_DRIPSTONE_WATER, () -> ModBlocks.ICHOR_CAULDRON, null))
   );
   /** Source and flowing Ichor now share a type. Existing comparisons may use either name. */
   @Deprecated
   public static final FlowingFluid FLOWING_ICHOR = ICHOR;
   public static final ResourceKey<Block> ICHOR_BLOCK_KEY = ResourceKey.create(BuiltInRegistries.BLOCK.key(), id("ichor"));
   public static final LiquidBlock ICHOR_BLOCK = ModRegistration.register(
      BuiltInRegistries.BLOCK,
      ICHOR_BLOCK_KEY,
      new LiquidBlock(
         ICHOR, Properties.ofFullCopy(Blocks.WATER).mapColor(MapColor.DIAMOND).setId(ICHOR_BLOCK_KEY).lightLevel(state -> IchorState.LIGHT_LEVEL).noLootTable()
      )
   );
   public static final Item ICHOR_BUCKET = ModRegistration.register(
      BuiltInRegistries.ITEM,
      ICHOR_BUCKET_KEY,
      new IchorBucketItem(ICHOR, new Item.Properties().setId(ICHOR_BUCKET_KEY).stacksTo(1).craftRemainder(Items.BUCKET).dispensed(DispenseBehaviorIds.FILLED_BUCKET))
   );

   private ModFluids() {
   }

   public static void registerLegacyAlias() {
      // Older chunks store pending flowing-fluid ticks by registry ID. Register before NeoForge freezes the registry.
      BuiltInRegistries.FLUID.addAlias(LEGACY_FLOWING_ICHOR_ID, ICHOR_KEY.identifier());
   }

   public static void initialize() {
      IchorState.source = ICHOR.getSource();
   }

   public static void registerNeoForgeInteractions() {
      if (neoForgeInteractionsRegistered) {
         return;
      }
      neoForgeInteractionsRegistered = true;
      FluidInteractionRegistry.addInteraction(
         Fluids.LAVA,
         new InteractionInformation(
            (level, pos, neighborPos, lava) -> {
               if (!IchorWaterlogging.isIchor(level.getFluidState(neighborPos).getType())) {
                  return false;
               }
               // Ordinary water takes precedence over Ichor when both touch lava.
               for (Direction direction : LiquidBlock.POSSIBLE_FLOW_DIRECTIONS) {
                  FluidState neighbor = level.getFluidState(pos.relative(direction.getOpposite()));
                  if (neighbor.is(FluidTags.WATER) && !IchorWaterlogging.isIchor(neighbor.getType())) {
                     return false;
                  }
               }
               return true;
            },
            lava -> lava.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : ModBlocks.COBBLED_SIFTSLATE.defaultBlockState()
         )
      );
   }

   public static void registerCauldronFluidContent(RegisterCauldronFluidContentEvent event) {
      event.register(ModBlocks.ICHOR_CAULDRON, ICHOR, FluidInstance.BUCKET_VOLUME, LayeredCauldronBlock.LEVEL);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new BucketResourceHandler(access), ICHOR_BUCKET);
   }

   private static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath("the_sift", path);
   }
}
