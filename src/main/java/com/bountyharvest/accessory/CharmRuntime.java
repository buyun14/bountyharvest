package com.bountyharvest.accessory;

import com.bountyharvest.item.FruitKingCharmItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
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
        if (gameTime % FruitKingCharmItem.REFRESH_INTERVAL_TICKS == 0L) {
            refresh(player);
        }
        if (gameTime % FruitKingCharmItem.DRAIN_INTERVAL_TICKS == 0L) {
            drain(player);
        }
    }

    /**
     * Re-applies all active charms' effect sets. Returns how many charms contributed.
     */
    public static int refresh(ServerPlayer player) {
        int count = 0;
        for (ItemStack stack : activeCharms(player)) {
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
        ServerLevel level = player.level();
        int count = 0;
        for (ItemStack stack : activeCharms(player)) {
            stack.hurtAndBreak(1, level, player, ignored -> {
            });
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

    private static List<ItemStack> activeCharms(ServerPlayer player) {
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
