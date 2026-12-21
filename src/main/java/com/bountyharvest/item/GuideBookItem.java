package com.bountyharvest.item;

import com.bountyharvest.guide.GuideKnowledge;
import com.bountyharvest.guide.GuidePages;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Harvest Handbook. It uses the vanilla written-book screen, but rebuilds its
 * pages on every open from the crop-family bitmask recorded on this stack. The
 * server broadcasts the rebuilt stack before asking the client to open the book,
 * so the just-unlocked pages are visible immediately.
 */
public final class GuideBookItem extends WrittenBookItem {
    public GuideBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer) {
            GuideKnowledge.discover(serverPlayer, stack);
            WrittenBookContent content = GuidePages.create(
                    GuideKnowledge.recordedMask(stack),
                    serverPlayer.clientInformation().language()
            );
            stack.set(DataComponents.WRITTEN_BOOK_CONTENT, content);
            // WrittenBookContent is already resolved, so vanilla will not broadcast
            // the changed slot. Send it ourselves before the open-book packet.
            serverPlayer.containerMenu.broadcastChanges();
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.accept(Component.translatable("tooltip.bountyharvest.guide.hint").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.bountyharvest.guide.progress",
                Integer.bitCount(GuideKnowledge.recordedMask(stack))).withStyle(ChatFormatting.GOLD));
    }
}
