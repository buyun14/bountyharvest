package com.bountyharvest.food;

import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.VariantKind;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

/**
 * Balance table (1.1.0).
 * Strange foods always carry THREE distinct potion effects: the crop's primary
 * effect plus two additional effects. Bountiful foods keep the single primary
 * effect but last substantially longer. "processed" dishes improve amplifier,
 * duration and/or the strength of the Strange extras over the raw plant.
 */
public final class FoodProfiles {
    // Carrots: primary Haste. Strange also grants Night Vision + Jump Boost.
    public static final FoodProfile STRANGE_CARROT = food(
            CropFamily.CARROT, VariantKind.STRANGE, false, 4, 0.8F,
            fx(MobEffects.HASTE, 12, 0),
            fx(MobEffects.NIGHT_VISION, 30, 0),
            fx(MobEffects.JUMP_BOOST, 12, 0));
    public static final FoodProfile BOUNTIFUL_CARROT = food(
            CropFamily.CARROT, VariantKind.BOUNTIFUL, false, 6, 1.0F,
            fx(MobEffects.HASTE, 90, 0));
    public static final FoodProfile STRANGE_GOLDEN_CARROT = food(
            CropFamily.CARROT, VariantKind.STRANGE, true, 8, 1.4F,
            fx(MobEffects.HASTE, 30, 2),
            fx(MobEffects.NIGHT_VISION, 60, 0),
            fx(MobEffects.JUMP_BOOST, 30, 1));
    public static final FoodProfile BOUNTIFUL_GOLDEN_CARROT = food(
            CropFamily.CARROT, VariantKind.BOUNTIFUL, true, 10, 1.6F,
            fx(MobEffects.HASTE, 240, 1));

    // Potatoes: primary Speed. Strange also grants Haste + Absorption.
    public static final FoodProfile STRANGE_POTATO = food(
            CropFamily.POTATO, VariantKind.STRANGE, false, 4, 0.8F,
            fx(MobEffects.SPEED, 12, 0),
            fx(MobEffects.HASTE, 15, 0),
            fx(MobEffects.ABSORPTION, 10, 0));
    public static final FoodProfile BOUNTIFUL_POTATO = food(
            CropFamily.POTATO, VariantKind.BOUNTIFUL, false, 6, 1.0F,
            fx(MobEffects.SPEED, 90, 0));
    public static final FoodProfile BAKED_STRANGE_POTATO = food(
            CropFamily.POTATO, VariantKind.STRANGE, true, 8, 1.4F,
            fx(MobEffects.SPEED, 30, 2),
            fx(MobEffects.HASTE, 30, 1),
            fx(MobEffects.ABSORPTION, 30, 0));
    public static final FoodProfile BAKED_BOUNTIFUL_POTATO = food(
            CropFamily.POTATO, VariantKind.BOUNTIFUL, true, 10, 1.5F,
            fx(MobEffects.SPEED, 240, 1));

    // Beetroot: primary Regeneration. Strange also grants Resistance + Absorption.
    public static final FoodProfile STRANGE_BEETROOT = food(
            CropFamily.BEETROOT, VariantKind.STRANGE, false, 4, 0.8F,
            fx(MobEffects.REGENERATION, 4, 0),
            fx(MobEffects.RESISTANCE, 12, 0),
            fx(MobEffects.ABSORPTION, 10, 0));
    public static final FoodProfile BOUNTIFUL_BEETROOT = food(
            CropFamily.BEETROOT, VariantKind.BOUNTIFUL, false, 6, 1.0F,
            fx(MobEffects.REGENERATION, 40, 0));
    public static final FoodProfile ROASTED_STRANGE_BEETROOT = food(
            CropFamily.BEETROOT, VariantKind.STRANGE, true, 8, 1.4F,
            fx(MobEffects.REGENERATION, 7, 2),
            fx(MobEffects.RESISTANCE, 20, 1),
            fx(MobEffects.ABSORPTION, 20, 1));
    public static final FoodProfile ROASTED_BOUNTIFUL_BEETROOT = food(
            CropFamily.BEETROOT, VariantKind.BOUNTIFUL, true, 10, 1.5F,
            fx(MobEffects.REGENERATION, 90, 1));

    // Bread: primary Absorption. Strange also grants Regeneration + Speed.
    public static final FoodProfile STRANGE_BREAD = food(
            CropFamily.WHEAT, VariantKind.STRANGE, true, 8, 1.2F,
            fx(MobEffects.ABSORPTION, 20, 1),
            fx(MobEffects.REGENERATION, 10, 0),
            fx(MobEffects.SPEED, 20, 0));
    public static final FoodProfile BOUNTIFUL_BREAD = food(
            CropFamily.WHEAT, VariantKind.BOUNTIFUL, true, 10, 1.4F,
            fx(MobEffects.ABSORPTION, 240, 0));

    // Dream Fruit Kings: direct, epic-tier fruits with four distinct effects.
    // Each combines the crop theme with a comprehensive royal blessing.
    public static final FoodProfile DREAM_CARROT_KING = food(
            CropFamily.CARROT, VariantKind.KING, false, 12, 1.5F,
            fx(MobEffects.HASTE, 90, 2),
            fx(MobEffects.NIGHT_VISION, 120, 0),
            fx(MobEffects.JUMP_BOOST, 90, 1),
            fx(MobEffects.ABSORPTION, 60, 1));
    public static final FoodProfile DREAM_POTATO_KING = food(
            CropFamily.POTATO, VariantKind.KING, false, 12, 1.5F,
            fx(MobEffects.SPEED, 90, 2),
            fx(MobEffects.HASTE, 90, 1),
            fx(MobEffects.ABSORPTION, 60, 1),
            fx(MobEffects.RESISTANCE, 60, 0));
    public static final FoodProfile DREAM_BEETROOT_KING = food(
            CropFamily.BEETROOT, VariantKind.KING, false, 12, 1.5F,
            fx(MobEffects.REGENERATION, 30, 1),
            fx(MobEffects.RESISTANCE, 90, 1),
            fx(MobEffects.ABSORPTION, 60, 1),
            fx(MobEffects.SPEED, 90, 0));
    public static final FoodProfile DREAM_WHEAT_KING = food(
            CropFamily.WHEAT, VariantKind.KING, false, 12, 1.5F,
            fx(MobEffects.ABSORPTION, 60, 2),
            fx(MobEffects.REGENERATION, 30, 1),
            fx(MobEffects.SPEED, 90, 1),
            fx(MobEffects.RESISTANCE, 90, 0));

    private FoodProfiles() {
    }

    private static FoodEffect fx(Holder<MobEffect> effect, int seconds, int amplifier) {
        return new FoodEffect(effect, seconds * 20, amplifier);
    }

    private static FoodProfile food(CropFamily crop, VariantKind kind, boolean processed,
                                    int nutrition, float saturationModifier, FoodEffect... effects) {
        return new FoodProfile(crop, kind, processed, nutrition, saturationModifier, List.of(effects));
    }
}
