package com.bountyharvest.item;

import com.bountyharvest.HarvestNotice;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.MutationEngine;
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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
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
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isSecondaryUseActive()) return InteractionResult.PASS;
        var pos = context.getClickedPos();
        var state = context.getLevel().getBlockState(pos);
        CropFamily family = CropFamily.fromState(state);
        if (family == null) return InteractionResult.PASS;
        if (context.getLevel() instanceof ServerLevel level && player instanceof ServerPlayer server) {
            if (!HarvestNotice.beginInspection(server, pos)) return InteractionResult.SUCCESS;
            if (!(state.getBlock() instanceof CropBlock crop) || crop.isMaxAge(state)) {
                HarvestNotice.action(player, Component.translatable("message.bountyharvest.settled",
                        state.getBlock().getName()).withStyle(ChatFormatting.GREEN));
            } else {
                var field = MutationEngine.inspect(level, pos, family);
                var odds = MutationEngine.forecast(level, pos, family, field);
                var fmt = new DecimalFormat("0.##%", DecimalFormatSymbols.getInstance(Locale.ROOT));
                var header = Component.translatable("message.bountyharvest.field", family.displayName(),
                        crop.getAge(state), crop.getMaxAge(), field.same(), field.other(),
                        field.fertile() ? Component.translatable("block.bountyharvest.fruitful_land") : Component.empty());
                var details = Component.translatable("message.bountyharvest.forecast", fmt.format(odds.normal()),
                        fmt.format(odds.strange()), fmt.format(odds.bountiful()), fmt.format(odds.king()));
                server.sendSystemMessage(header.withStyle(ChatFormatting.GREEN).append("\n")
                        .append(details.withStyle(ChatFormatting.GOLD)));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel && player instanceof ServerPlayer serverPlayer) {
            GuideKnowledge.discover(serverPlayer, stack);
            WrittenBookContent content = GuidePages.create(
                    GuideKnowledge.recordedMask(stack),
                    serverPlayer.clientInformation().language(), serverPlayer.registryAccess()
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
