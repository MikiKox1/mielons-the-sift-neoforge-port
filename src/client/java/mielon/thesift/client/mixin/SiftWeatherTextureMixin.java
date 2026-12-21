package mielon.thesift.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mielon.thesift.world.TheSiftDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(WeatherEffectRenderer.class)
public abstract class SiftWeatherTextureMixin {
   private static final Identifier ICHOR_RAIN = Identifier.fromNamespaceAndPath("the_sift", "textures/environment/ichor_rain.png");
   private static final Identifier ICHOR_SNOW = Identifier.fromNamespaceAndPath("the_sift", "textures/environment/ichor_snow.png");
   private static final Identifier VANILLA_RAIN = Identifier.withDefaultNamespace("textures/environment/rain.png");
   private static final Identifier VANILLA_SNOW = Identifier.withDefaultNamespace("textures/environment/snow.png");

   @WrapOperation(
      method = "extractRenderState",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;")
   )
   private Precipitation theSift$restrictSnowColumns(ClientLevel level, BlockPos pos, Operation<Precipitation> original) {
      Precipitation precipitation = original.call(level, pos);
      if (!level.dimension().equals(TheSiftDimension.LEVEL_KEY)) {
         return precipitation;
      }
      if (level.getBiome(pos).is(TheSiftDimension.ICHOR_SNOWY_PEAKS)) {
         return Precipitation.SNOW;
      }
      return precipitation == Precipitation.SNOW ? Precipitation.RAIN : precipitation;
   }

   @ModifyArg(
      method = "prepare",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;getTexture(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/texture/TextureHandle;"),
      index = 0
   )
   private Identifier theSift$useIchorWeatherTexture(Identifier original) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null && level.dimension().equals(TheSiftDimension.LEVEL_KEY)) {
         if (VANILLA_RAIN.equals(original)) return ICHOR_RAIN;
         if (VANILLA_SNOW.equals(original)) return ICHOR_SNOW;
      }
      return original;
   }
}
