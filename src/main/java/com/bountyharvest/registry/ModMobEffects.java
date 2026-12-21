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
 * Custom visible HUD effects. Attribute-template amounts are scaled by
 * (amplifier + 1) by the vanilla MobEffect implementation.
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

    /**
     * Sweetroot Bulwark's shield: one extra absorption point (0.5 heart) per
     * total enchantment level. HarvestEvents refreshes absorption to the new
     * maximum every 30 seconds.
     */
    public static final DeferredHolder<MobEffect, MobEffect> SWEETROOT_WARD =
            MOB_EFFECTS.register("sweetroot_ward", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD68B3F) {
                    }
                    .addAttributeModifier(
                            Attributes.MAX_ABSORPTION,
                            Identifier.fromNamespaceAndPath(BountyHarvest.MOD_ID, "sweetroot_ward"),
                            1.0D,
                            AttributeModifier.Operation.ADD_VALUE));

    private ModMobEffects() {
    }
}
