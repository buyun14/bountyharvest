package com.bountyharvest.food;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.VariantKind;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * One enhanced food. Everything a food can do is described here: its hunger and
 * saturation values, its deterministic potion effects, and its tooltip.
 * All enhanced foods are always edible so their effects can be used even when full.
 */
public record FoodProfile(
        CropFamily crop,
        VariantKind kind,
        boolean processed,
        int nutrition,
        float saturationModifier,
        List<FoodEffect> effects
) {
    public FoodProfile {
        effects = List.copyOf(effects);
    }

    /** Scale the immutable base exactly once at the point of use, including existing stacks. */
    public FoodProfile configured() {
        if (!BountyConfig.SPEC.isLoaded()) return this;
        double hunger = BALANCE.NUTRITION_MULTIPLIER.get();
        double saturation = BALANCE.SATURATION_MULTIPLIER.get();
        double duration = BALANCE.DURATION_MULTIPLIER.get();
        int offset = BALANCE.EFFECT_LEVEL_OFFSET.get();
        if (hunger == 1 && saturation == 1 && duration == 1 && offset == 0) return this;
        var scaled = duration == 0 ? List.<FoodEffect>of() : effects.stream().map(fx -> new FoodEffect(
                fx.effect(), Math.max(1, (int) Math.round(fx.durationTicks() * duration)),
                Math.clamp(fx.amplifier() + offset, 0, 255))).toList();
        return new FoodProfile(crop, kind, processed, (int) Math.min(20, Math.round(nutrition * hunger)),
                (float) (saturationModifier * saturation), scaled);
    }

    public float saturation() {
        return FoodConstants.saturationByModifier(nutrition, saturationModifier);
    }

    public List<MobEffectInstance> effectInstances() {
        return effects.stream().map(FoodEffect::instance).toList();
    }

    public FoodProperties foodProperties() {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturationModifier)
                .alwaysEdible()
                .build();
    }

    public Consumable consumable() {
        if (effects.isEmpty()) return Consumables.defaultFood().build();
        return Consumables.defaultFood()
                .onConsume(new ApplyStatusEffectsConsumeEffect(effectInstances()))
                .build();
    }

    public Item.Properties itemProperties() {
        return applyTo(new Item.Properties());
    }

    /**
     * Adds the food/consumable/rarity components to an already ID-initialised
     * item Properties object supplied by DeferredRegister.Items.registerItem.
     */
    public Item.Properties applyTo(Item.Properties properties) {
        Rarity rarity = switch (kind) {
            case STRANGE -> Rarity.UNCOMMON;
            case BOUNTIFUL -> Rarity.RARE;
            default -> Rarity.EPIC;
        };
        return properties
                .food(foodProperties(), consumable())
                .rarity(rarity);
    }

    public void appendTooltip(Item.TooltipContext context, Consumer<Component> out) {
        String saturationText = String.format(Locale.ROOT, "%.1f", saturation());
        out.accept(Component.translatable("tooltip.bountyharvest.nutrition", nutrition, saturationText)
                .withStyle(ChatFormatting.GRAY));

        for (FoodEffect foodEffect : effects) {
            MobEffectInstance instance = foodEffect.instance();
            MutableComponent effectName = PotionContents.getPotionDescription(foodEffect.effect(), foodEffect.amplifier());
            Component duration = MobEffectUtil.formatDuration(instance, 1.0F, context.tickRate());
            out.accept(Component.translatable("tooltip.bountyharvest.effect", effectName, duration)
                    .withStyle(ChatFormatting.BLUE));
        }

        String flavorKey = switch (kind) {
            case STRANGE -> "tooltip.bountyharvest.flavor.strange";
            case BOUNTIFUL -> "tooltip.bountyharvest.flavor.bountiful";
            default -> "tooltip.bountyharvest.flavor.king";
        };
        ChatFormatting flavorColor = switch (kind) {
            case STRANGE -> ChatFormatting.AQUA;
            case BOUNTIFUL -> ChatFormatting.GOLD;
            default -> ChatFormatting.LIGHT_PURPLE;
        };
        out.accept(Component.translatable(flavorKey).withStyle(flavorColor));
        if (kind == VariantKind.KING) {
            out.accept(Component.translatable("tooltip.bountyharvest.dream_king.hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (processed) {
            out.accept(Component.translatable("tooltip.bountyharvest.processed").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
