package com.bountyharvest.mixin;

import com.bountyharvest.crop.MutationEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge fires CropGrowEvent.Post for randomTick growth, but not for the direct
 * growCrops call used by bone meal. This hook makes bone-meal maturation settle
 * variants at exactly the same moment, without touching the vanilla growth logic.
 */
@Mixin(CropBlock.class)
public abstract class CropBlockMixin {
    @Inject(
            method = "growCrops(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("RETURN")
    )
    private void bountyharvest$afterGrowCrops(
            Level level,
            BlockPos pos,
            BlockState previousState,
            CallbackInfo callbackInfo
    ) {
        if (level instanceof ServerLevel serverLevel) {
            MutationEngine.onCropGrown(serverLevel, pos, previousState);
        }
    }
}
