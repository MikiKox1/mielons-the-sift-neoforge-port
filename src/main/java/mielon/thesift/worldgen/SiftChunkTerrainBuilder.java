package mielon.thesift.worldgen;

import mielon.thesift.world.TheSiftDimension;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensitySamplerSet;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.jspecify.annotations.Nullable;

public final class SiftChunkTerrainBuilder extends ChunkTerrainBuilder {
   private final SiftSurfaceBiomeManager surfaceBiomes;
   private final SiftSurfaceTransition.@Nullable Warp warp;

   public SiftChunkTerrainBuilder(
      RandomState random,
      DensitySamplerSet samplers,
      DensityVolume volume,
      MaterialRule materialRule,
      ChunkAccess chunk,
      NoiseBasedChunkGenerator generator,
      Blender blender,
      @Nullable WorldGenRegion region
   ) {
      this(random, samplers, volume, materialRule, chunk, generator, region, softenedBiomes(random, chunk, generator, blender));
   }

   private SiftChunkTerrainBuilder(
      RandomState random,
      DensitySamplerSet samplers,
      DensityVolume volume,
      MaterialRule materialRule,
      ChunkAccess chunk,
      NoiseBasedChunkGenerator generator,
      @Nullable WorldGenRegion region,
      SiftSurfaceBiomeManager surfaceBiomes
   ) {
      // A softened lookup can cross the chunk boundary; the current chunk's own palette is not an exhaustive hint.
      super(random, samplers, volume, materialRule, surfaceBiomes, null);
      this.surfaceBiomes = surfaceBiomes;
      this.warp = region == null ? null : SiftSurfaceTransition.begin(region, chunk, generator);
   }

   private static SiftSurfaceBiomeManager softenedBiomes(RandomState random, ChunkAccess chunk, NoiseBasedChunkGenerator generator, Blender blender) {
      int chunkX = chunk.getPos().x();
      int chunkZ = chunk.getPos().z();
      // TERRAIN doesn't require neighbouring block palettes yet. Use stable climate + blend sampling at their borders.
      BiomeResolver adjacent = new BiomeManager(
         blender.getBiomeResolver(generator.getBiomeSource().createUncachedResolver(random)), BiomeManager.obfuscateSeed(random.seed())
      );
      BiomeResolver source = (x, y, z) -> (x >> 4) == chunkX && (z >> 4) == chunkZ
         ? chunk.getBiome(x, y, z)
         : adjacent.getBiome(x, y, z);
      long seed = random.getOrCreateRandomFactory(TheSiftDimension.ID).at(0, 0, 0).nextLong();
      return new SiftSurfaceBiomeManager(source, seed);
   }

   @Override
   public void fillChunk(ChunkAccess chunk, NoiseChunk source, @Nullable CarvingMask carving) {
      super.fillChunk(chunk, source, carving);
      if (this.warp != null) {
         SiftTerrainUpgrade.data(chunk).theSift$surfaceRevision(SiftSurfaceTransition.REVISION);
      }
   }

   @Override
   public void fillColumn(ChunkAccess chunk, NoiseColumn source, int x, int z, CarvingMask.@Nullable Column carving, Aquifer aquifer) {
      NoiseColumn terrain = this.warp == null ? source : this.warp.column(source, x, z);
      this.surfaceBiomes.surface(terrain.topBlockY());
      super.fillColumn(chunk, terrain, x, z, carving, aquifer);
   }
}
