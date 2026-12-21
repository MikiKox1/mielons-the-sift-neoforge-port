package mielon.thesift.client.mixin;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentScreen.class)
public abstract class SiftEnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {
   @Unique
   private static final List<Identifier> THE_SIFT$FUEL_ICONS = List.of(
      Identifier.withDefaultNamespace("container/slot/lapis_lazuli"), Identifier.fromNamespaceAndPath("the_sift", "container/slot/charoite")
   );
   @Unique
   private final CyclingSlotBackground theSift$fuelIcon = new CyclingSlotBackground(1);

   protected SiftEnchantmentScreenMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
      super(menu, inventory, title);
   }

   @Inject(method = "containerTick()V", at = @At("TAIL"))
   private void theSift$tickFuelIcon(CallbackInfo ci) {
      this.theSift$fuelIcon.tick(THE_SIFT$FUEL_ICONS);
   }

   @Inject(method = "extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V", at = @At("TAIL"))
   private void theSift$renderFuelHint(GuiGraphicsExtractor graphics, CallbackInfo ci) {
      this.theSift$fuelIcon.extractRenderState(this.menu, graphics, this.leftPos, this.topPos);

      Slot fuelSlot = this.menu.getSlot(1);
      int mouseX = graphics.mouseX();
      int mouseY = graphics.mouseY();
      if (!fuelSlot.hasItem() && this.isHovering(fuelSlot.x, fuelSlot.y, 16, 16, mouseX, mouseY)) {
         graphics.setTooltipForNextFrame(Component.translatable("container.the_sift.enchanting_fuel"), mouseX, mouseY);
      }
   }
}
