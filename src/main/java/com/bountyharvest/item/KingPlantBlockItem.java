package com.bountyharvest.item;

import com.bountyharvest.HarvestNotice;
import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.crop.KingPart;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * Places a complete Fruit King as four blocks anchored at the north-west cell.
 * Placement requires four empty cells, each supported by a crop-growing soil.
 */
public final class KingPlantBlockItem extends BlockItem {
    public KingPlantBlockItem(KingPlantBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        KingPlantBlock king = (KingPlantBlock) getBlock();

        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!context.canPlace()) return reject(player, origin, "blocked");

        // Validate the entire footprint before changing any cell or consuming the plant.
        for (int ox = 0; ox <= 1; ox++) {
            for (int oz = 0; oz <= 1; oz++) {
                BlockPos cell = origin.offset(ox, 0, oz);
                if (!level.isInWorldBounds(cell) || !level.hasChunkAt(cell)
                        || !level.getWorldBorder().isWithinBounds(cell)) {
                    return reject(player, cell, "bounds");
                }
                if (player != null && (!level.mayInteract(player, cell)
                        || !player.mayUseItemAt(cell, context.getClickedFace(), stack))) {
                    return reject(player, cell, "denied");
                }
                if (!level.getBlockState(cell).isAir()) return reject(player, cell, "blocked");
                if (!level.getBlockState(cell.below()).is(BlockTags.SUPPORTS_CROPS)) {
                    return reject(player, cell, "soil");
                }
            }
        }

        for (int ox = 0; ox <= 1; ox++) {
            for (int oz = 0; oz <= 1; oz++) {
                BlockState state = king.defaultBlockState()
                        .setValue(KingPlantBlock.PART, KingPart.at(ox, oz));
                level.setBlock(origin.offset(ox, 0, oz), state, Block.UPDATE_ALL);
            }
        }
        level.playSound(null, origin, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 0.8F);
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult reject(Player player, BlockPos cell, String reason) {
        HarvestNotice.action(player, Component.translatable("message.bountyharvest.place." + reason,
                cell.getX(), cell.getY(), cell.getZ()).withStyle(ChatFormatting.RED));
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.accept(Component.translatable("tooltip.bountyharvest.king_plant.1").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.bountyharvest.king_plant.2").withStyle(ChatFormatting.GRAY));
    }

}
