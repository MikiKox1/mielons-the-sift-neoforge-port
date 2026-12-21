package mielon.thesift.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

final class SiftBiomeSampler {
   private final WorldGenLevel level;
   private final ChunkAccess chunk;
   private final int chunkX;
   private final int chunkZ;

   SiftBiomeSampler(WorldGenLevel level, ChunkAccess chunk) {
      this.level = level;
      this.chunk = chunk;
      this.chunkX = chunk.getPos().x();
      this.chunkZ = chunk.getPos().z();
   }

   Holder<Biome> get(BlockPos pos) {
      int x = pos.getX();
      int z = pos.getZ();
      // Biomes are already upscaled during BIOMES in 26.4. Reuse the current chunk's block palette.
      if ((x >> 4) == this.chunkX && (z >> 4) == this.chunkZ && this.chunk.getPersistedStatus().isOrAfter(ChunkStatus.BIOMES)) {
         return this.chunk.getBiome(x, pos.getY(), z);
      }
      return this.level.getBiome(pos);
   }
}
