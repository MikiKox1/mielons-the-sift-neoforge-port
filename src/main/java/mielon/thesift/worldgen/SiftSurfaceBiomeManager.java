package mielon.thesift.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;

public final class SiftSurfaceBiomeManager implements BiomeResolver {
   private final BiomeResolver original;
   private final long seed;
   private int lastX = Integer.MIN_VALUE;
   private int lastZ = Integer.MIN_VALUE;
   private double offsetX;
   private double offsetZ;
   private int surface;

   public SiftSurfaceBiomeManager(BiomeResolver original, long seed) {
      this.original = original;
      this.seed = seed;
   }

   void surface(int y) {
      this.surface = y;
   }

   @Override
   public Holder<Biome> getBiome(int x, int y, int z) {
      int depth = this.surface - y;
      if (depth >= 8) {
         return this.original.getBiome(x, y, z);
      }

      if (x != this.lastX || z != this.lastZ) {
         this.lastX = x;
         this.lastZ = z;
         this.offsetX = offset(x, z, this.seed);
         this.offsetZ = offset(x, z, this.seed ^ 6620516959819538809L);
      }

      double strength = Math.min(1.0, (8 - depth) / 4.0);
      return this.original.getBiome(x + (int)Math.round(this.offsetX * strength), y, z + (int)Math.round(this.offsetZ * strength));
   }

   private static double offset(int x, int z, long seed) {
      return 5.0 * SiftOrganicNoise.sample(seed, x / 18.0, 0.0, z / 18.0) + 2.0 * SiftOrganicNoise.sample(seed, x / 4.5, 13.0, z / 4.5);
   }
}
