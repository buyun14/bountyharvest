package com.bountyharvest.accessory;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.HarvestNotice;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.item.FruitKingCharmItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Runtime for Fruit King charms. A charm only has to be active and present in
 * the player's inventory; it no longer needs to occupy the offhand slot.
 * The small units refresh(), drain() and repairInventoryCharms() are public so
 * the timed behavior can be tested directly without waiting hundreds of ticks.
 */
public final class CharmRuntime {
    private CharmRuntime() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        long gameTime = player.level().getGameTime();
        boolean refresh = gameTime % (BALANCE.REFRESH_SECONDS.get() * 20) == 0;
        boolean drain = gameTime % (BALANCE.DURABILITY_DRAIN_SECONDS.get() * 20) == 0;
        if (!refresh && !drain) return;
        var active = activeCharms(player);
        if (refresh) refresh(player, active);
        if (drain) drain(player, active);
    }

    /**
     * Re-applies all active charms' effect sets. Returns how many charms contributed.
     */
    public static int refresh(ServerPlayer player) {
        return refresh(player, activeCharms(player));
    }

    private static int refresh(ServerPlayer player, List<ItemStack> active) {
        int count = 0;
        for (ItemStack stack : active) {
            FruitKingCharmItem charm = (FruitKingCharmItem) stack.getItem();
            for (FruitKingCharmItem.CharmEffect effect : charm.effects()) {
                player.addEffect(effect.instance());
            }
            count++;
        }
        return count;
    }

    /**
     * Consumes one durability from every active charm. ItemStack.hurtAndBreak
     * applies Unbreaking and handles breaking normally.
     */
    public static int drain(ServerPlayer player) {
        return drain(player, activeCharms(player));
    }

    private static int drain(ServerPlayer player, List<ItemStack> active) {
        ServerLevel level = player.level();
        int count = 0;
        for (ItemStack stack : active) {
            int threshold = FruitKingCharmItem.warningThreshold(stack);
            int before = stack.getMaxDamage() - stack.getDamageValue();
            stack.hurtAndBreak(1, level, player, ignored -> {});
            if (!stack.isEmpty() && before > threshold && stack.getMaxDamage() - stack.getDamageValue() <= threshold) {
                HarvestNotice.warning(player, Component.translatable("message.bountyharvest.charm.low",
                        stack.getHoverName(), BALANCE.LOW_DURABILITY_PERCENT.get()).withStyle(ChatFormatting.RED));
            }
            count++;
        }
        return count;
    }

    /**
     * NeoForge fires XpChange before the amount is added to the player. Use the
     * leftover exp that vanilla did not spend on equipment to repair active
     * inventory charms that have Mending. Setting the event amount to the
     * remainder makes the repair consume the same exp as vanilla Mending.
     */
    public static void onXpChange(PlayerXpEvent.XpChange event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getAmount() > 0) {
            int remaining = repairInventoryCharms(player, event.getAmount());
            if (remaining != event.getAmount()) {
                event.setAmount(remaining);
            }
        }
    }

    /**
     * Mirrors vanilla's Mending arithmetic for active inventory charms (which
     * vanilla's equipment-slot-only Mending scan does not see).
     */
    public static int repairInventoryCharms(ServerPlayer player, int amount) {
        Holder<Enchantment> mending = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.MENDING);
        return repairInventoryCharms(player, amount, mending);
    }

    private static int repairInventoryCharms(ServerPlayer player, int amount, Holder<Enchantment> mending) {
        if (amount <= 0) {
            return amount;
        }
        List<ItemStack> candidates = new ArrayList<>();
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof FruitKingCharmItem
                    && FruitKingCharmItem.isActive(stack)
                    && stack.isDamaged()
                    && EnchantmentHelper.getItemEnchantmentLevel(mending, stack) > 0) {
                candidates.add(stack);
            }
        }
        if (candidates.isEmpty()) {
            return amount;
        }

        ItemStack stack = candidates.get(player.getRandom().nextInt(candidates.size()));
        ServerLevel level = player.level();
        int toRepair = EnchantmentHelper.modifyDurabilityToRepairFromXp(level, stack, amount);
        if (toRepair <= 0) {
            return amount;
        }
        int repaired = Math.min(toRepair, stack.getDamageValue());
        if (repaired <= 0) {
            return amount;
        }
        stack.setDamageValue(stack.getDamageValue() - repaired);
        int remaining = amount - repaired * amount / toRepair;
        if (remaining > 0) {
            return repairInventoryCharms(player, remaining, mending);
        }
        return 0;
    }

    /** Validate before replacing an existing charm, so a denied activation loses nothing. */
    public static boolean prepareActivation(ServerPlayer player, ItemStack chosen) {
        var active = activeCharms(player);
        var replacements = active.stream()
                .filter(stack -> !BALANCE.ALLOW_STACK_SAME_CHARM.get() && stack.is(chosen.getItem())).toList();
        if (active.size() - replacements.size() >= BALANCE.MAX_ACTIVE_CHARMS.get()) return false;
        replacements.forEach(stack -> FruitKingCharmItem.setActive(stack, false));
        return true;
    }

    // Config changes and trades can exceed either limit. Inventory slots precede offhand.
    private static List<ItemStack> activeCharms(ServerPlayer player) {
        var seen = EnumSet.noneOf(CropFamily.class);
        var active = new ArrayList<ItemStack>();
        for (ItemStack stack : equippedCharms(player)) {
            var crop = ((FruitKingCharmItem) stack.getItem()).crop();
            if (active.size() < BALANCE.MAX_ACTIVE_CHARMS.get()
                    && (BALANCE.ALLOW_STACK_SAME_CHARM.get() || seen.add(crop))) {
                active.add(stack);
            } else {
                FruitKingCharmItem.setActive(stack, false);
            }
        }
        return active;
    }

    private static List<ItemStack> equippedCharms(ServerPlayer player) {
        List<ItemStack> stacks = new ArrayList<>();
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof FruitKingCharmItem && FruitKingCharmItem.isActive(stack)) {
                stacks.add(stack);
            }
        }
        ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.getItem() instanceof FruitKingCharmItem && FruitKingCharmItem.isActive(offhand)) {
            stacks.add(offhand);
        }
        return stacks;
    }
}
