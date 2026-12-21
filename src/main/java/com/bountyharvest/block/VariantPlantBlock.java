package com.bountyharvest.block;

import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.HarvestDrops;
import com.bountyharvest.crop.VariantKind;
import com.bountyharvest.item.RootShovelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * A single-cell, always-mature Strange or Bountiful plant. Breaking it or right-
 * clicking it harvests its fruit and removes the plant; only the Root Shovel
 * recovers the whole plant as a placeable item.
 */
public final class VariantPlantBlock extends VegetationBlock {
    private final CropFamily family;
    private final VariantKind kind;

    public VariantPlantBlock(CropFamily family, VariantKind kind, Properties properties) {
        super(properties);
        if (!kind.isSingleVariant()) {
            throw new IllegalArgumentException("VariantPlantBlock only supports STRANGE or BOUNTIFUL");
        }
        this.family = family;
        this.kind = kind;
    }

    public CropFamily family() {
        return family;
    }

    public VariantKind kind() {
        return kind;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.SUPPORTS_CROPS);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        // PASS lets the shovel run before the empty-hand harvest fallback consumes the click.
        if (stack.getItem() instanceof RootShovelItem) return InteractionResult.PASS;
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel serverLevel) {
            harvestAndRemove(serverLevel, pos);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private void harvestAndRemove(ServerLevel level, BlockPos pos) {
        for (ItemStack drop : HarvestDrops.harvestSingle(family, kind)) {
            popResource(level, pos, drop);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return HarvestDrops.harvestSingle(family, kind);
    }
}
