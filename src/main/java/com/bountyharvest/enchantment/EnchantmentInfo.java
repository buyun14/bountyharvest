package com.bountyharvest.enchantment;

import static com.bountyharvest.config.BountyConfig.BALANCE;
import static com.bountyharvest.config.BountyConfig.read;

import com.bountyharvest.config.BountyConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.AddValue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

public final class EnchantmentInfo {
    private static final String PREFIX = "tooltip.bountyharvest.enchant.";

    private EnchantmentInfo() {}

    public static String number(double value) {
        return BigDecimal.valueOf(value).setScale(3, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    public static String percent(double value) {
        return number(value * 100) + "%";
    }

    // The active registry already includes the balance pack. Never apply its multiplier twice.
    public static Optional<String> damage(Enchantment enchantment, int level) {
        var effects = enchantment.getEffects(EnchantmentEffectComponents.DAMAGE);
        if (effects.size() != 1 || !(effects.getFirst().effect() instanceof AddValue add)) {
            return Optional.empty();
        }
        float value = add.value().calculate(level);
        return Float.isFinite(value) && value >= 0 ? Optional.of(number(value)) : Optional.empty();
    }

    public static void append(ItemStack stack, TooltipDisplay display, List<Component> lines,
                              boolean shift, boolean externalSummary) {
        boolean book = stack.has(DataComponents.STORED_ENCHANTMENTS);
        if (!book && !shift) return;
        var type = book ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
        var entries = stack.get(type);
        if (entries == null || entries.isEmpty() || !display.shows(type)) return;
        boolean found = false;
        for (var entry : entries.entrySet()) {
            var holder = entry.getKey();
            var key = holder.unwrapKey().orElse(null);
            if (key == null || !ModEnchantments.ALL.contains(key)) continue;
            found = true;
            if ((shift || !externalSummary) && entries.keySet().size() > 1) {
                lines.add(Enchantment.getFullname(holder, entry.getIntValue()).copy().withStyle(ChatFormatting.AQUA));
            }
            if (book && !externalSummary) {
                lines.add(Component.translatable("enchantment.bountyharvest." + key.identifier().getPath() + ".desc")
                        .withStyle(ChatFormatting.GRAY));
            }
            if (shift) details(lines, holder, entry.getIntValue());
        }
        if (found && !shift) lines.add(Component.translatable(PREFIX + "shift").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static void detail(List<Component> lines, String key, Object... values) {
        lines.add(Component.translatable(PREFIX + key, values).withStyle(ChatFormatting.AQUA));
    }

    private static void details(List<Component> lines, Holder<Enchantment> holder, int level) {
        if (holder.is(ModEnchantments.SWEETROOT_BULWARK)) {
            detail(lines, "armor", number(read(BALANCE.SHIELD_HEARTS_PER_LEVEL) * level));
            detail(lines, "refill", read(BALANCE.SHIELD_INTERVAL_SECONDS), read(BALANCE.SHIELD_DURATION_SECONDS));
        } else if (holder.is(ModEnchantments.GOLDEN_HARVEST)) {
            detail(lines, "pickaxe", percent(BountyConfig.harvestChance(level)));
            detail(lines, "silk");
        } else {
            boolean sword = holder.is(ModEnchantments.STARCH_STRIKE);
            String weapon = sword ? "sword" : "bow";
            damage(holder.value(), level).ifPresentOrElse(
                    amount -> detail(lines, weapon, amount), () -> detail(lines, weapon + ".custom"));
            if (sword) {
                detail(lines, "heal", percent(BountyConfig.lifesteal(level)));
            } else {
                detail(lines, "rush", BountyConfig.rushCap(level), read(BALANCE.RUSH_DURATION_SECONDS));
                detail(lines, "stack", read(BALANCE.RUSH_CHARGE_TICKS), percent(read(BALANCE.RUSH_SPEED_PER_STACK)));
            }
        }
    }
}
