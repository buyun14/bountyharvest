package com.bountyharvest.enchantment;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

public final class HarvestEvents {
    private static final List<Item> CROPS = List.of(Items.CARROT, Items.POTATO, Items.BEETROOT, Items.WHEAT);
    private static final List<EquipmentSlot> ARMOR = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    private HarvestEvents() {}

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
        if (event.getEntity() instanceof ServerPlayer player && player.level().getGameTime() % 600 == 0
                && player.isAlive() && !player.isSpectator()) {
            grantShield(player);
        }
    }

    public static void grantShield(ServerPlayer player) {
        var enchantment = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ModEnchantments.SWEETROOT_BULWARK);
        int pieces = 0;
        int ranks = 0;
        for (EquipmentSlot slot : ARMOR) {
            int rank = EnchantmentHelper.getItemEnchantmentLevel(enchantment, player.getItemBySlot(slot));
            if (rank > 0) {
                pieces++;
                ranks += rank;
            }
        }
        if (pieces > 0) {
            // Average the levels so a mixed set gets a proportional duration.
            int ticks = 60 + 60 * ranks / pieces;
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ticks, pieces - 1, false, false, true));
        }
    }
}
