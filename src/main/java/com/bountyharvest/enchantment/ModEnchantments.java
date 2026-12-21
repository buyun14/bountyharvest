package com.bountyharvest.enchantment;

import com.bountyharvest.BountyHarvest;
import com.bountyharvest.crop.CropFamily;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

/**
 * Resource keys for the four data-driven custom enchantments.
 * The definitions live in data/bountyharvest/enchantment/*.json.
 */
public final class ModEnchantments {
    public static final ResourceKey<Enchantment> SWEETROOT_BULWARK = key("sweetroot_bulwark");
    public static final ResourceKey<Enchantment> STARCH_STRIKE = key("starch_strike");
    public static final ResourceKey<Enchantment> CRIMSON_DRAW = key("crimson_draw");
    public static final ResourceKey<Enchantment> GOLDEN_HARVEST = key("golden_harvest");
    public static final List<ResourceKey<Enchantment>> ALL = List.of(
            SWEETROOT_BULWARK, STARCH_STRIKE, CRIMSON_DRAW, GOLDEN_HARVEST);

    private ModEnchantments() {
    }

    public static ResourceKey<Enchantment> forCrop(CropFamily crop) {
        return switch (crop) {
            case CARROT -> SWEETROOT_BULWARK;
            case POTATO -> STARCH_STRIKE;
            case BEETROOT -> CRIMSON_DRAW;
            case WHEAT -> GOLDEN_HARVEST;
        };
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(BountyHarvest.MOD_ID, path));
    }
}
