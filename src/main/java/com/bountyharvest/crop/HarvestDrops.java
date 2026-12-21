package com.bountyharvest.crop;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Deterministic harvest bundles. No loot tables are needed for the variant plants.
 */
public final class HarvestDrops {
    private HarvestDrops() {
    }

    public static List<ItemStack> harvestSingle(CropFamily family, VariantKind kind) {
        int count = kind == VariantKind.BOUNTIFUL ? 3 : 2;
        return List.of(new ItemStack(family.produce(kind).get(), count));
    }

    public static List<ItemStack> harvestKing(CropFamily family) {
        return List.of(
                new ItemStack(family.produce(VariantKind.STRANGE).get(), 4),
                new ItemStack(family.produce(VariantKind.BOUNTIFUL).get(), 4),
                new ItemStack(family.dreamFruit().get(), 1)
        );
    }
}
