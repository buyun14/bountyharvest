package com.bountyharvest.enchantment;

import com.bountyharvest.registry.ModMobEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

public final class HarvestEvents {
    private static final List<Item> CROPS = List.of(Items.CARROT, Items.POTATO, Items.BEETROOT, Items.WHEAT);
    private static final List<EquipmentSlot> ARMOR = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    /** Crimson Rush lasts 8 seconds and is refreshed by every arrow hit. */
    public static final int CRIMSON_STACK_DURATION_TICKS = 160;
    /** Each stack adds 4 virtual draw ticks to ArrowLooseEvent's held-tick count. */
    public static final int CRIMSON_CHARGE_BONUS_TICKS = 4;
    /** Level I / II / III heal 8 / 12 / 16 percent of the health damage dealt. */
    public static final float STARCH_LIFESTEAL_BASE = 0.04F;
    public static final float STARCH_LIFESTEAL_PER_LEVEL = 0.04F;
    /** Sweetroot Bulwark gives 0.5 heart = 1 absorption point per total level, refreshed every 30s. */
    public static final int SWEETROOT_SHIELD_REFRESH_TICKS = 600;
    public static final int SWEETROOT_SHIELD_DURATION_TICKS = 600;

    private HarvestEvents() {
    }

    public static void onDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player) || player.isCreative()
                || event.getDrops().isEmpty() || !event.getState().is(Tags.BlockItems.ORES.block())) {
            return;
        }
        var registry = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var tool = event.getTool();
        int rank = EnchantmentHelper.getItemEnchantmentLevel(registry.getOrThrow(ModEnchantments.GOLDEN_HARVEST), tool);
        if (rank == 0 || EnchantmentHelper.getItemEnchantmentLevel(registry.getOrThrow(Enchantments.SILK_TOUCH), tool) > 0) {
            return;
        }
        var random = event.getLevel().getRandom();
        if (random.nextInt(20) < rank) {
            var pos = net.minecraft.world.phys.Vec3.atCenterOf(event.getPos());
            var crop = CROPS.get(random.nextInt(CROPS.size()));
            event.getDrops().add(new ItemEntity(event.getLevel(), pos.x, pos.y, pos.z, new ItemStack(crop)));
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.level().getGameTime() % SWEETROOT_SHIELD_REFRESH_TICKS == 0
                && player.isAlive() && !player.isSpectator()) {
            grantShield(player);
        }
    }

    public static void grantShield(ServerPlayer player) {
        var enchantment = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.SWEETROOT_BULWARK);
        int totalLevels = 0;
        for (EquipmentSlot slot : ARMOR) {
            totalLevels += EnchantmentHelper.getItemEnchantmentLevel(enchantment, player.getItemBySlot(slot));
        }
        if (totalLevels <= 0) {
            player.removeEffect(ModMobEffects.SWEETROOT_WARD);
            return;
        }
        // Level I..III per piece add up (four III pieces = 12 levels = 6 hearts).
        // The duration is fixed at 30 seconds and the shield is topped up on every
        // refresh, regardless of how many levels the player has.
        int levels = Math.min(256, totalLevels);
        player.removeEffect(ModMobEffects.SWEETROOT_WARD);
        player.addEffect(new MobEffectInstance(
                ModMobEffects.SWEETROOT_WARD,
                SWEETROOT_SHIELD_DURATION_TICKS,
                levels - 1,
                false,
                true,
                true));
        player.setAbsorptionAmount(player.getMaxAbsorption());
    }

    /**
     * Server-side post-damage hook for the two reworked weapon enchantments.
     * Starch Strike heals from direct player melee health damage. Crimson Draw
     * grants one stacking Crimson Rush level on every arrow hit.
     */
    public static void onLivingDamage(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (event.getHealthDamage() <= 0.0F) {
            return;
        }
        if (source.getDirectEntity() instanceof AbstractArrow) {
            if (source.getEntity() instanceof ServerPlayer player) {
                int level = heldCrimsonDrawLevel(player);
                if (level > 0) {
                    addCrimsonStack(player, level);
                }
            }
            return;
        }
        if (source.getDirectEntity() == source.getEntity()
                && source.getEntity() instanceof ServerPlayer player) {
            applyStarchLifesteal(player, event.getHealthDamage());
        }
    }

    /**
     * Returns the amount actually healed. Kept public so GameTest can exercise
     * the exact lifesteal calculation without fabricating a DamageContainer.
     */
    public static float applyStarchLifesteal(ServerPlayer player, float healthDamage) {
        if (healthDamage <= 0.0F || !player.isAlive()) {
            return 0.0F;
        }
        Holder<Enchantment> enchantment = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.STARCH_STRIKE);
        int level = EnchantmentHelper.getItemEnchantmentLevel(enchantment, player.getMainHandItem());
        if (level <= 0) {
            return 0.0F;
        }
        float amount = healthDamage * (STARCH_LIFESTEAL_BASE + STARCH_LIFESTEAL_PER_LEVEL * level);
        float before = player.getHealth();
        player.heal(amount);
        return player.getHealth() - before;
    }

    /**
     * Adds one Crimson Rush stack, capped at (bow level + 1) stacks and refreshed
     * for eight seconds. Returns the resulting stack count.
     */
    public static int addCrimsonStack(ServerPlayer player, int bowLevel) {
        if (bowLevel <= 0) {
            return 0;
        }
        int maxStacks = bowLevel + 1;
        MobEffectInstance current = player.getEffect(ModMobEffects.CRIMSON_RUSH);
        int existing = current == null ? 0 : current.getAmplifier() + 1;
        int stacks = Math.min(maxStacks, existing + 1);
        // Remove and re-add so both duration and amplifier are refreshed together.
        player.removeEffect(ModMobEffects.CRIMSON_RUSH);
        player.addEffect(new MobEffectInstance(
                ModMobEffects.CRIMSON_RUSH, CRIMSON_STACK_DURATION_TICKS, stacks - 1, false, true, true));
        return stacks;
    }

    private static int heldCrimsonDrawLevel(Player player) {
        Holder<Enchantment> enchantment = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.CRIMSON_DRAW);
        return Math.max(
                EnchantmentHelper.getItemEnchantmentLevel(enchantment, player.getMainHandItem()),
                EnchantmentHelper.getItemEnchantmentLevel(enchantment, player.getItemBySlot(EquipmentSlot.OFFHAND))
        );
    }

    /**
     * Each Crimson Rush stack adds 4 ticks to the bow's held-tick charge, so
     * effective full draw time drops by 4 ticks per stack (never below 0).
     */
    public static void onArrowLoose(ArrowLooseEvent event) {
        MobEffectInstance current = event.getEntity().getEffect(ModMobEffects.CRIMSON_RUSH);
        if (current == null || event.getCharge() >= BowItem.MAX_DRAW_DURATION) {
            return;
        }
        int bonus = (current.getAmplifier() + 1) * CRIMSON_CHARGE_BONUS_TICKS;
        event.setCharge(Math.min(BowItem.MAX_DRAW_DURATION, event.getCharge() + bonus));
    }
}
