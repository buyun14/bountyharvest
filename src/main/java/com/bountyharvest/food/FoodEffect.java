package com.bountyharvest.food;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * One potion effect granted by an enhanced food. Duration is stored in ticks
 * (20 ticks = one second) to match Minecraft's MobEffectInstance.
 */
public record FoodEffect(Holder<MobEffect> effect, int durationTicks, int amplifier) {
    public MobEffectInstance instance() {
        return new MobEffectInstance(effect, durationTicks, amplifier);
    }
}
