package mielon.thesift.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Set;
import mielon.thesift.world.TheSiftDimension;
import mielon.thesift.worldgen.SiftChunkTerrainBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class SiftSurfaceTransitionMixin {
   @Unique
   private static final ResourceKey<NoiseGeneratorSettings> THE_SIFT_NOISE = ResourceKey.create(Registries.NOISE_SETTINGS, TheSiftDimension.ID);

   @WrapOperation(
      method = "buildTerrain(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/server/level/WorldGenRegion;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/NoiseSettings;)Lnet/minecraft/world/level/chunk/ChunkAccess;",
      at = @At(value = "NEW", target = "net/minecraft/world/level/levelgen/ChunkTerrainBuilder"),
      require = 1
   )
   private ChunkTerrainBuilder theSift$buildTransitionTerrain(
      RandomState random,
      DensitySamplerSet samplers,
      DensityVolume volume,
      MaterialRule materialRule,
      BiomeResolver biomeResolver,
      Set<Holder<Biome>> possibleBiomes,
      Operation<ChunkTerrainBuilder> original,
      @Local(argsOnly = true) ChunkAccess chunk,
      @Local(argsOnly = true) Blender blender,
      @Local(argsOnly = true) @Nullable WorldGenRegion region
   ) {
      NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator)(Object)this;
      if (!generator.stable(THE_SIFT_NOISE)) {
         return original.call(random, samplers, volume, materialRule, biomeResolver, possibleBiomes);
      }
      return new SiftChunkTerrainBuilder(random, samplers, volume, materialRule, chunk, generator, blender, region);
   }
}
