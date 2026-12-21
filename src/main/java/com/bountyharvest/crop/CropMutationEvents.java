package com.bountyharvest.crop;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;

public final class CropMutationEvents {
    private CropMutationEvents() {
    }

    /**
     * Fired by vanilla random growth after the crop advanced one age step.
     * Bone-meal growth is covered by the CropBlock.growCrops mixin.
     */
    public static void onCropGrow(CropGrowEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            MutationEngine.onCropGrown(serverLevel, event.getPos(), event.getOriginalState());
        }
    }
}
