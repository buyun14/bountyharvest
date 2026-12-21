package com.bountyharvest.registry;

import com.bountyharvest.BountyHarvest;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Crimson Rush: the stacking bow-hit buff. Its movement-speed modifier is
 * 3% of base speed per level (MobEffect scales the template amount by
 * amplifier + 1). The same amplifier also feeds the bow's charge bonus.
 */
public final class ModMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, BountyHarvest.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> CRIMSON_RUSH =
            MOB_EFFECTS.register("crimson_rush", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD94A78) {
                    }
                    .addAttributeModifier(
                            Attributes.MOVEMENT_SPEED,
                            Identifier.fromNamespaceAndPath(BountyHarvest.MOD_ID, "crimson_rush"),
                            0.03D,
                            AttributeModifier.Operation.ADD_MULTIPLIED_BASE));

    private ModMobEffects() {
    }
}
