package com.bountyharvest.item;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.HarvestNotice;
import com.bountyharvest.accessory.CharmRuntime;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Consumer;

/**
 * Crop-specific Fruit King charm. Right-click in hand toggles the active state
 * stored on the stack. While active it works from any slot of the player's
 * inventory, refreshes three potion effects once per second and loses one
 * durability at the configured interval.
 *
 * Durability loss goes through ItemStack.hurtAndBreak, so Unbreaking applies;
 * Mending repairs active inventory charms from gained experience too.
 */
public final class FruitKingCharmItem extends Item {
    @Override
    public int getMaxDamage(ItemStack stack) {
        // Leave custom datapack/command durability components intact.
        int max = stack.getOrDefault(net.minecraft.core.component.DataComponents.MAX_DAMAGE, 0);
        return max == BALANCE.MAX_DURABILITY.getDefault() ? BountyConfig.read(BALANCE.MAX_DURABILITY) : max;
    }

    public static int warningThreshold(ItemStack stack) {
        return stack.getMaxDamage() * BountyConfig.read(BALANCE.LOW_DURABILITY_PERCENT) / 100;
    }

    public record CharmEffect(Holder<MobEffect> effect, int amplifier) {
        // GameRenderer pulses night vision at <= 200 ticks. Allow one extra second for delayed refreshes.
        private static final int NIGHT_VISION_FADE_TICKS = 200;

        public MobEffectInstance instance() {
            int ticks = BALANCE.EFFECT_SECONDS.get() * 20;
            if (effect.equals(MobEffects.NIGHT_VISION)) {
                int refreshTicks = BALANCE.REFRESH_SECONDS.get() * 20;
                ticks = Math.max(ticks, refreshTicks + NIGHT_VISION_FADE_TICKS + 20);
            }
            return new MobEffectInstance(effect, ticks, amplifier, true, true, true);
        }
    }

    private final CropFamily crop;
    private final List<CharmEffect> effects;

    public FruitKingCharmItem(CropFamily crop, Properties properties) {
        super(properties);
        this.crop = crop;
        this.effects = List.copyOf(effectsFor(crop));
    }

    public CropFamily crop() {
        return crop;
    }

    public List<CharmEffect> effects() {
        return effects;
    }

    public static boolean isActive(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CHARM_ACTIVE.get(), false);
    }

    public static void setActive(ItemStack stack, boolean active) {
        stack.set(ModDataComponents.CHARM_ACTIVE.get(), active);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean active = !isActive(stack);
        if (player instanceof ServerPlayer server) {
            if (active && !CharmRuntime.prepareActivation(server, stack)) {
                HarvestNotice.action(player, Component.translatable("message.bountyharvest.charm.limit",
                        BALANCE.MAX_ACTIVE_CHARMS.get()).withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            setActive(stack, active);
            HarvestNotice.action(player, Component.translatable(
                            active ? "message.bountyharvest.charm.activated" : "message.bountyharvest.charm.deactivated",
                            stack.getHoverName())
                    .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }
        return InteractionResult.SUCCESS;
    }

    private static List<CharmEffect> effectsFor(CropFamily crop) {
        return switch (crop) {
            case CARROT -> List.of(
                    new CharmEffect(MobEffects.HASTE, 0),
                    new CharmEffect(MobEffects.NIGHT_VISION, 0),
                    new CharmEffect(MobEffects.JUMP_BOOST, 0));
            case POTATO -> List.of(
                    new CharmEffect(MobEffects.SPEED, 0),
                    new CharmEffect(MobEffects.HASTE, 0),
                    new CharmEffect(MobEffects.ABSORPTION, 0));
            case BEETROOT -> List.of(
                    new CharmEffect(MobEffects.REGENERATION, 0),
                    new CharmEffect(MobEffects.RESISTANCE, 0),
                    new CharmEffect(MobEffects.ABSORPTION, 0));
            case WHEAT -> List.of(
                    new CharmEffect(MobEffects.ABSORPTION, 0),
                    new CharmEffect(MobEffects.REGENERATION, 0),
                    new CharmEffect(MobEffects.SPEED, 0));
        };
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        if (isActive(stack)) {
            tooltip.accept(Component.translatable("tooltip.bountyharvest.charm.active").withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.accept(Component.translatable("tooltip.bountyharvest.charm.inactive").withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable("tooltip.bountyharvest.charm.equip",
                BountyConfig.read(BALANCE.MAX_ACTIVE_CHARMS), BountyConfig.read(BALANCE.DURABILITY_DRAIN_SECONDS)).withStyle(ChatFormatting.GRAY));
        int left = stack.getMaxDamage() - stack.getDamageValue();
        int seconds = left * BountyConfig.read(BALANCE.DURABILITY_DRAIN_SECONDS);
        tooltip.accept(Component.translatable("tooltip.bountyharvest.charm.time", left, stack.getMaxDamage(),
                seconds / 60, seconds % 60).withStyle(left <= warningThreshold(stack)
                ? ChatFormatting.RED : ChatFormatting.GRAY));
        for (CharmEffect effect : effects) {
            tooltip.accept(Component.translatable("tooltip.bountyharvest.charm.effect",
                    PotionContents.getPotionDescription(effect.effect(), effect.amplifier()))
                    .withStyle(ChatFormatting.BLUE));
        }
        tooltip.accept(Component.translatable("tooltip.bountyharvest.charm.enchant").withStyle(ChatFormatting.DARK_GRAY));
    }
}
