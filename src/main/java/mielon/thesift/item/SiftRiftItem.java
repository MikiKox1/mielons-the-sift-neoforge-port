package mielon.thesift.item;

import java.util.function.Consumer;
import mielon.thesift.world.RiftManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

public final class SiftRiftItem extends Item {
   public SiftRiftItem(Properties properties) {
      super(properties);
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      tooltip.accept(Component.translatable("tooltip.the_sift.sift_rift").withStyle(ChatFormatting.YELLOW));
   }

   @Override
   public InteractionResult useOn(UseOnContext context) {
      Player player = context.getPlayer();
      if (player != null && player.getAbilities().instabuild) {
         if (context.getLevel() instanceof ServerLevel level) {
            if (!RiftManager.isRiftDimension(level)) {
               player.sendOverlayMessage(Component.translatable("message.the_sift.rift_wrong_dimension"));
               return InteractionResult.FAIL;
            }
            BlockPos var6 = context.getClickedPos().relative(context.getClickedFace());
            boolean longAlongX = RiftManager.axisFromFacing(context.getHorizontalDirection());
            if (RiftManager.tryPlaceCreativeRift(level, var6, longAlongX)) {
               return InteractionResult.SUCCESS_SERVER;
            }

            player.sendOverlayMessage(Component.translatable("message.the_sift.rift_no_space"));
            return InteractionResult.FAIL;
         } else {
            return InteractionResult.SUCCESS;
         }
      } else {
         return InteractionResult.FAIL;
      }
   }
}
