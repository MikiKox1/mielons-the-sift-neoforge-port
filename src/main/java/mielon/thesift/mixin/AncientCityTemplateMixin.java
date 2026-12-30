package mielon.thesift.mixin;

import java.io.IOException;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import mielon.thesift.TheSiftMod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.ResourceManagerTemplateSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ResourceManagerTemplateSource.class)
public abstract class AncientCityTemplateMixin {
   @Shadow
   private ResourceManager resourceManager;

   @ModifyVariable(method = "load", at = @At("HEAD"), argsOnly = true)
   private Identifier theSift$selectCityCenter(Identifier id) {
      if (!id.getNamespace().equals("minecraft")) return id;
      String path = id.getPath();
      if (!path.equals("ancient_city/city_center/city_center_1")
            && !path.equals("ancient_city/city_center/city_center_2")
            && !path.equals("ancient_city/city_center/city_center_3")) return id;

      Identifier original = Identifier.fromNamespaceAndPath("minecraft", "structure/" + path + ".nbt");
      if (!theSift$usesVanillaCenter(original)) return id;
      Identifier authored = Identifier.fromNamespaceAndPath("the_sift", "structure/" + path + ".nbt");
      return resourceManager.getResource(authored).isPresent()
         ? Identifier.fromNamespaceAndPath("the_sift", path) : id;
   }

   @Unique
   private boolean theSift$usesVanillaCenter(Identifier asset) {
      Resource selected = resourceManager.getResource(asset).orElse(null);
      if (selected == null || selected.sourcePackId().equals("vanilla")) return true;
      for (Resource candidate : resourceManager.getResourceStack(asset)) {
         if (!candidate.sourcePackId().equals("vanilla")) continue;
         try (var active = new GZIPInputStream(selected.open());
              var vanilla = new GZIPInputStream(candidate.open())) {
            byte[] expected = vanilla.readAllBytes();
            return Arrays.equals(active.readNBytes(expected.length + 1), expected);
         } catch (IOException e) {
            TheSiftMod.LOGGER.warn("Could not compare ancient city template {}", asset, e);
            return false;
         }
      }
      return false;
   }
}
