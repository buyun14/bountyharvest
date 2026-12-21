package com.bountyharvest.enchantment;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.config.BountyConfig;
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
        if (random.nextDouble() < BountyConfig.harvestChance(rank)) {
            var pos = net.minecraft.world.phys.Vec3.atCenterOf(event.getPos());
            var crop = CROPS.get(random.nextInt(CROPS.size()));
            event.getDrops().add(new ItemEntity(event.getLevel(), pos.x, pos.y, pos.z, new ItemStack(crop)));
        }
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && player.level().getGameTime() % (BALANCE.SHIELD_INTERVAL_SECONDS.get() * 20) == 0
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
        if (totalLevels <= 0 || BALANCE.SHIELD_HEARTS_PER_LEVEL.get() == 0) {
            player.removeEffect(ModMobEffects.SWEETROOT_WARD);
            return;
        }
        int levels = Math.min(256, totalLevels);
        player.removeEffect(ModMobEffects.SWEETROOT_WARD);
        player.addEffect(new MobEffectInstance(
                ModMobEffects.SWEETROOT_WARD,
                BALANCE.SHIELD_DURATION_SECONDS.get() * 20,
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
        float amount = (float) (healthDamage * BountyConfig.lifesteal(level));
        float before = player.getHealth();
        if (amount > 0) player.heal(amount);
        return player.getHealth() - before;
    }

    /**
     * Adds one Crimson Rush stack, with the configured cap and duration. Returns the resulting stack count.
     */
    public static int addCrimsonStack(ServerPlayer player, int bowLevel) {
        if (bowLevel <= 0) {
            return 0;
        }
        int maxStacks = BountyConfig.rushCap(bowLevel);
        if (maxStacks == 0) return 0;
        MobEffectInstance current = player.getEffect(ModMobEffects.CRIMSON_RUSH);
        int existing = current == null ? 0 : current.getAmplifier() + 1;
        int stacks = Math.min(maxStacks, existing + 1);
        // Remove and re-add so both duration and amplifier are refreshed together.
        player.removeEffect(ModMobEffects.CRIMSON_RUSH);
        player.addEffect(new MobEffectInstance(
                ModMobEffects.CRIMSON_RUSH, BALANCE.RUSH_DURATION_SECONDS.get() * 20, stacks - 1, false, true, true));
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
     * Apply the configured charge bonus without exceeding full draw.
     */
    public static void onArrowLoose(ArrowLooseEvent event) {
        MobEffectInstance current = event.getEntity().getEffect(ModMobEffects.CRIMSON_RUSH);
        if (current == null || event.getCharge() >= BowItem.MAX_DRAW_DURATION) {
            return;
        }
        int bonus = (current.getAmplifier() + 1) * BALANCE.RUSH_CHARGE_TICKS.get();
        event.setCharge(Math.min(BowItem.MAX_DRAW_DURATION, event.getCharge() + bonus));
    }
}
