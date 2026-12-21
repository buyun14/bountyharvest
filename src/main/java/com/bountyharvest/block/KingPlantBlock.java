package com.bountyharvest.block;

import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.HarvestDrops;
import com.bountyharvest.crop.KingCluster;
import com.bountyharvest.crop.KingPart;
import com.bountyharvest.item.RootShovelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/**
 * One of four cells of a Fruit King. The north-west cell is the origin; all four
 * cells hold the same family of block with a different PART value.
 */
public final class KingPlantBlock extends VegetationBlock {
    public static final EnumProperty<KingPart> PART = EnumProperty.create("part", KingPart.class);

    private final CropFamily family;

    public KingPlantBlock(CropFamily family, Properties properties) {
        super(properties);
        this.family = family;
        this.registerDefaultState(this.stateDefinition.any().setValue(PART, KingPart.NORTH_WEST));
    }

    public CropFamily family() {
        return family;
    }

    /**
     * Client-side royal sparkle dust. Each cell occasionally emits one of three
     * colours, complementing the painted sparkle pixels in the 16x16 textures.
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() >= 0.16F) {
            return;
        }
        double x = pos.getX() + 0.15D + random.nextDouble() * 0.7D;
        double y = pos.getY() + 0.55D + random.nextDouble() * 0.55D;
        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.7D;
        var particle = switch (random.nextInt(3)) {
            case 0 -> ParticleTypes.END_ROD;
            case 1 -> ParticleTypes.HAPPY_VILLAGER;
            default -> ParticleTypes.WITCH;
        };
        level.addParticle(
                particle, x, y, z,
                (random.nextDouble() - 0.5D) * 0.02D,
                0.02D + random.nextDouble() * 0.02D,
                (random.nextDouble() - 0.5D) * 0.02D
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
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
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        BlockPos origin = KingCluster.originOf(pos, state);
        if (!KingCluster.isComplete(serverLevel, origin, family)) {
            return InteractionResult.FAIL;
        }

        harvest(serverLevel, pos, origin);
        return InteractionResult.SUCCESS;
    }

    private void harvest(ServerLevel level, BlockPos dropPos, BlockPos origin) {
        for (ItemStack drop : HarvestDrops.harvestKing(family)) {
            popResource(level, dropPos, drop);
        }
        KingCluster.clear(level, origin, family);
        level.playSound(null, dropPos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.2F, 0.9F);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState result = super.playerWillDestroy(level, pos, state, player);
        if (level instanceof ServerLevel serverLevel) {
            BlockPos origin = KingCluster.originOf(pos, state);
            if (!player.isCreative() && KingCluster.isComplete(serverLevel, origin, family)) {
                for (ItemStack drop : HarvestDrops.harvestKing(family)) {
                    popResource(serverLevel, pos, drop);
                }
            }
            KingCluster.clear(serverLevel, origin, family);
        }
        return result;
    }

    /**
     * Drops are handled explicitly in playerWillDestroy; this also keeps explosions
     * from duplicating one harvest across four cells.
     */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of();
    }

    /**
     * If a cell disappears through a command, piston, explosion or missing soil,
     * quietly remove the orphaned cells. Player and shovel paths already cleared all four.
     */
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        BlockPos origin = KingCluster.originOf(pos, state);
        BlockState replacement = level.getBlockState(pos);
        if (replacement.getBlock() instanceof KingPlantBlock king && king.family() == family) {
            return;
        }
        KingCluster.clearRemaining(level, origin, family, pos);
    }
}
