package com.bountyharvest.guide;

import com.bountyharvest.HarvestNotice;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.item.GuideBookItem;
import com.bountyharvest.registry.ModDataComponents;
import com.bountyharvest.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Harvest knowledge is stored on each Harvest Handbook stack as a crop-family
 * bitmask. While a handbook is in the player's inventory, a one-second scan
 * adds every crop family for which the player now carries a product, plant,
 * processed food, Dream Fruit King or charm. This is informational only:
 * nothing in the recipe manager or crafting UI is gated by these bits.
 */
public final class GuideKnowledge {
    public static final int ALL_MASK = (1 << CropFamily.values().length) - 1;

    private GuideKnowledge() {
    }

    public static int bit(CropFamily family) {
        // These persisted bits must survive changes to enum declaration order.
        return 1 << index(family);
    }

    static int index(CropFamily family) {
        return switch (family) {
            case CARROT -> 0;
            case POTATO -> 1;
            case BEETROOT -> 2;
            case WHEAT -> 3;
        };
    }

    public static int recordedMask(ItemStack guideStack) {
        return guideStack.getOrDefault(ModDataComponents.GUIDE_RECORDED.get(), 0) & ALL_MASK;
    }

    /**
     * Adds every crop family currently present in the player's inventory to the
     * guide. Returns true if the guide's recorded bitmask changed.
     */
    public static boolean discover(ServerPlayer player, ItemStack guideStack) {
        int before = recordedMask(guideStack);
        return record(guideStack, before, inventoryMask(player));
    }

    private static int inventoryMask(ServerPlayer player) {
        int found = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            CropFamily family = familyOf(stack);
            if (family != null) {
                found |= bit(family);
            }
        }
        CropFamily offhandFamily = familyOf(player.getItemBySlot(EquipmentSlot.OFFHAND));
        if (offhandFamily != null) {
            found |= bit(offhandFamily);
        }
        return found;
    }

    private static boolean record(ItemStack guideStack, int before, int inventoryMask) {
        int found = before | inventoryMask;
        if (found != before) {
            guideStack.set(ModDataComponents.GUIDE_RECORDED.get(), found);
            return true;
        }
        return false;
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().getGameTime() % 20L != 0L) {
            return;
        }

        int mask = -1;
        boolean changed = false;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof GuideBookItem && recordedMask(stack) != ALL_MASK) {
                if (mask < 0) mask = inventoryMask(player);
                changed |= record(stack, recordedMask(stack), mask);
            }
        }
        ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.getItem() instanceof GuideBookItem && recordedMask(offhand) != ALL_MASK) {
            changed |= record(offhand, recordedMask(offhand), mask < 0 ? inventoryMask(player) : mask);
        }
        if (changed) HarvestNotice.unlocked(player);
    }

    /**
     * Maps every obtainable product, processed food, whole plant, Dream King and
     * charm of a crop family. Seeing any of them counts as knowing that crop.
     */
    public static CropFamily familyOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        Item item = stack.getItem();

        if (item == Items.CARROT || item == Items.GOLDEN_CARROT
                || item == ModItems.STRANGE_CARROT.get() || item == ModItems.BOUNTIFUL_CARROT.get()
                || item == ModItems.STRANGE_GOLDEN_CARROT.get() || item == ModItems.BOUNTIFUL_GOLDEN_CARROT.get()
                || item == ModItems.DREAM_CARROT_KING.get() || item == ModItems.CARROT_CHARM.get()
                || item == ModItems.STRANGE_CARROT_PLANT.get() || item == ModItems.BOUNTIFUL_CARROT_PLANT.get()
                || item == ModItems.KING_CARROT_PLANT.get()) {
            return CropFamily.CARROT;
        }
        if (item == Items.POTATO || item == Items.BAKED_POTATO
                || item == ModItems.STRANGE_POTATO.get() || item == ModItems.BOUNTIFUL_POTATO.get()
                || item == ModItems.BAKED_STRANGE_POTATO.get() || item == ModItems.BAKED_BOUNTIFUL_POTATO.get()
                || item == ModItems.DREAM_POTATO_KING.get() || item == ModItems.POTATO_CHARM.get()
                || item == ModItems.STRANGE_POTATO_PLANT.get() || item == ModItems.BOUNTIFUL_POTATO_PLANT.get()
                || item == ModItems.KING_POTATO_PLANT.get()) {
            return CropFamily.POTATO;
        }
        if (item == Items.BEETROOT || item == Items.BEETROOT_SOUP
                || item == ModItems.STRANGE_BEETROOT.get() || item == ModItems.BOUNTIFUL_BEETROOT.get()
                || item == ModItems.ROASTED_STRANGE_BEETROOT.get() || item == ModItems.ROASTED_BOUNTIFUL_BEETROOT.get()
                || item == ModItems.DREAM_BEETROOT_KING.get() || item == ModItems.BEETROOT_CHARM.get()
                || item == ModItems.STRANGE_BEETROOT_PLANT.get() || item == ModItems.BOUNTIFUL_BEETROOT_PLANT.get()
                || item == ModItems.KING_BEETROOT_PLANT.get()) {
            return CropFamily.BEETROOT;
        }
        if (item == Items.WHEAT || item == Items.BREAD
                || item == ModItems.STRANGE_WHEAT.get() || item == ModItems.BOUNTIFUL_WHEAT.get()
                || item == ModItems.STRANGE_BREAD.get() || item == ModItems.BOUNTIFUL_BREAD.get()
                || item == ModItems.DREAM_WHEAT_KING.get() || item == ModItems.WHEAT_CHARM.get()
                || item == ModItems.STRANGE_WHEAT_PLANT.get() || item == ModItems.BOUNTIFUL_WHEAT_PLANT.get()
                || item == ModItems.KING_WHEAT_PLANT.get()) {
            return CropFamily.WHEAT;
        }
        return null;
    }
}
