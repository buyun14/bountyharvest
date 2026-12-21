package com.bountyharvest.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.neoforged.neoforge.common.CommonHooks;

import java.util.List;

/**
 * Fruitful Land: soil that never degrades, is always fertile, and gives crops
 * planted directly above it an extra guaranteed growth step on each of its own
 * random ticks. It is also registered into both crop soil tags so the vanilla
 * growth-speed scan treats it as fertile farmland.
 *
 * Crop mutation bonuses are applied in MutationEngine when the crop's support
 * block is this block.
 */
public final class FruitfulLandBlock extends Block {
    public FruitfulLandBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos cropPos = pos.above();
        BlockState cropState = level.getBlockState(cropPos);
        if (!(cropState.getBlock() instanceof CropBlock crop) || crop.isMaxAge(cropState)) {
            return;
        }

        BlockState advanced = crop.getStateForAge(crop.getAge(cropState) + 1);
        level.setBlock(cropPos, advanced, 2);
        // Fires the same NeoForge post-event as vanilla random growth, so
        // maturity mutation and its probabilities are settled exactly once.
        CommonHooks.fireCropGrowPost(level, cropPos, cropState);
    }

    /**
     * The block is marked noLootTable (like the mod's plants), so return itself
     * directly from the block-drop path. This also makes explosions drop it once.
     */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
