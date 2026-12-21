package com.bountyharvest.item;

import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.block.VariantPlantBlock;
import com.bountyharvest.crop.KingCluster;
import com.bountyharvest.crop.VariantKind;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

/**
 * Root Shovel. Right-clicking a mature single variant digs it up whole and yields
 * its placeable plant item instead of fruit. Right-clicking any cell of a Fruit
 * King collects the whole 2x2 stand as one king plant item.
 */
public final class RootShovelItem extends Item {
    public RootShovelItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        if (player == null
                || !(state.getBlock() instanceof VariantPlantBlock || state.getBlock() instanceof KingPlantBlock)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        ItemStack collected;
        if (state.getBlock() instanceof KingPlantBlock king) {
            BlockPos origin = KingCluster.originOf(pos, state);
            if (!KingCluster.isComplete(serverLevel, origin, king.family())) {
                return InteractionResult.PASS;
            }
            collected = king.family().plantStack(VariantKind.KING);
            KingCluster.clear(serverLevel, origin, king.family());
        } else if (state.getBlock() instanceof VariantPlantBlock plant) {
            collected = plant.family().plantStack(plant.kind());
            serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        } else {
            return InteractionResult.PASS;
        }

        if (!player.getInventory().add(collected)) {
            Block.popResource(serverLevel, pos, collected);
        }
        context.getItemInHand().hurtAndBreak(1, player, context.getHand());
        serverLevel.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 0.75F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.accept(Component.translatable("tooltip.bountyharvest.root_shovel.1").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.bountyharvest.root_shovel.2").withStyle(ChatFormatting.GRAY));
    }
}
