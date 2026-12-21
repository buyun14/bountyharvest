package com.bountyharvest.crop;

import com.bountyharvest.block.KingPlantBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Geometry and the no-drop, no-neighbour-update cleanup used for 2x2 Fruit Kings.
 */
public final class KingCluster {
    private static final int SILENT_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private KingCluster() {
    }

    public static BlockPos originOf(BlockPos anyCell, BlockState kingState) {
        KingPart part = kingState.getValue(KingPlantBlock.PART);
        return anyCell.offset(-part.offsetX(), 0, -part.offsetZ());
    }

    public static BlockPos cell(BlockPos origin, KingPart part) {
        return origin.offset(part.offsetX(), 0, part.offsetZ());
    }

    public static boolean isComplete(LevelReader level, BlockPos origin, CropFamily family) {
        for (KingPart part : KingPart.values()) {
            BlockState state = level.getBlockState(cell(origin, part));
            if (state.getBlock() != family.kingBlock().get() || state.getValue(KingPlantBlock.PART) != part) {
                return false;
            }
        }
        return true;
    }

    /**
     * Removes all four cells quietly (no drops, no neighbour updates). Clients are
     * updated so the whole cluster disappears at once rather than collapsing cell by cell.
     */
    public static void clear(ServerLevel level, BlockPos origin, CropFamily family) {
        for (KingPart part : KingPart.values()) {
            BlockPos pos = cell(origin, part);
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof KingPlantBlock king && king.family() == family) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), SILENT_FLAGS);
            }
        }
    }

    /**
     * Called after one cell was removed externally. Removes orphaned cells without drops.
     */
    public static void clearRemaining(ServerLevel level, BlockPos origin, CropFamily family, BlockPos removedCell) {
        for (KingPart part : KingPart.values()) {
            BlockPos pos = cell(origin, part);
            if (pos.equals(removedCell)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof KingPlantBlock king && king.family() == family) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), SILENT_FLAGS);
            }
        }
    }
}
