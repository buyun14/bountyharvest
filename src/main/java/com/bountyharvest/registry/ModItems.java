package com.bountyharvest.registry;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.BountyHarvest;
import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.block.VariantPlantBlock;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.food.FoodProfile;
import com.bountyharvest.food.FoodProfiles;
import com.bountyharvest.item.BountyFoodItem;
import com.bountyharvest.item.FruitKingCharmItem;
import com.bountyharvest.item.GuideBookItem;
import com.bountyharvest.item.InfoItem;
import com.bountyharvest.item.KingPlantBlockItem;
import com.bountyharvest.item.RootShovelItem;
import com.bountyharvest.item.VariantPlantBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BountyHarvest.MOD_ID);

    public static final DeferredItem<Item> ROOT_SHOVEL = ITEMS.registerItem("root_shovel",
            RootShovelItem::new,
            properties -> properties
                    .shovel(ToolMaterial.IRON, 1.5F, -3.0F)
                    .rarity(Rarity.UNCOMMON));

    // Raw plant produce. Strange emphasizes potency, Bountiful emphasizes duration.
    public static final DeferredItem<Item> STRANGE_CARROT = rawFood("strange_carrot", FoodProfiles.STRANGE_CARROT);
    public static final DeferredItem<Item> BOUNTIFUL_CARROT = rawFood("bountiful_carrot", FoodProfiles.BOUNTIFUL_CARROT);
    public static final DeferredItem<Item> STRANGE_POTATO = rawFood("strange_potato", FoodProfiles.STRANGE_POTATO);
    public static final DeferredItem<Item> BOUNTIFUL_POTATO = rawFood("bountiful_potato", FoodProfiles.BOUNTIFUL_POTATO);
    public static final DeferredItem<Item> STRANGE_BEETROOT = rawFood("strange_beetroot", FoodProfiles.STRANGE_BEETROOT);
    public static final DeferredItem<Item> BOUNTIFUL_BEETROOT = rawFood("bountiful_beetroot", FoodProfiles.BOUNTIFUL_BEETROOT);

    // Wheat sheaves are ingredients, not directly edible.
    public static final DeferredItem<Item> STRANGE_WHEAT = ITEMS.registerItem("strange_wheat",
            properties -> new InfoItem(properties, "tooltip.bountyharvest.wheat.strange"),
            properties -> properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM).rarity(Rarity.UNCOMMON));
    public static final DeferredItem<Item> BOUNTIFUL_WHEAT = ITEMS.registerItem("bountiful_wheat",
            properties -> new InfoItem(properties, "tooltip.bountyharvest.wheat.bountiful"),
            properties -> properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM).rarity(Rarity.RARE));

    // Processed dishes.
    public static final DeferredItem<Item> STRANGE_GOLDEN_CARROT =
            food("strange_golden_carrot", FoodProfiles.STRANGE_GOLDEN_CARROT);
    public static final DeferredItem<Item> BOUNTIFUL_GOLDEN_CARROT =
            food("bountiful_golden_carrot", FoodProfiles.BOUNTIFUL_GOLDEN_CARROT);
    public static final DeferredItem<Item> BAKED_STRANGE_POTATO =
            food("baked_strange_potato", FoodProfiles.BAKED_STRANGE_POTATO);
    public static final DeferredItem<Item> BAKED_BOUNTIFUL_POTATO =
            food("baked_bountiful_potato", FoodProfiles.BAKED_BOUNTIFUL_POTATO);
    public static final DeferredItem<Item> ROASTED_STRANGE_BEETROOT =
            food("roasted_strange_beetroot", FoodProfiles.ROASTED_STRANGE_BEETROOT);
    public static final DeferredItem<Item> ROASTED_BOUNTIFUL_BEETROOT =
            food("roasted_bountiful_beetroot", FoodProfiles.ROASTED_BOUNTIFUL_BEETROOT);
    public static final DeferredItem<Item> STRANGE_BREAD =
            food("strange_bread", FoodProfiles.STRANGE_BREAD);
    public static final DeferredItem<Item> BOUNTIFUL_BREAD =
            food("bountiful_bread", FoodProfiles.BOUNTIFUL_BREAD);

    // Dream Fruit Kings: one extra epic fruit from every harvested Fruit King plant.
    public static final DeferredItem<Item> DREAM_CARROT_KING =
            food("dream_carrot_king", FoodProfiles.DREAM_CARROT_KING);
    public static final DeferredItem<Item> DREAM_POTATO_KING =
            food("dream_potato_king", FoodProfiles.DREAM_POTATO_KING);
    public static final DeferredItem<Item> DREAM_BEETROOT_KING =
            food("dream_beetroot_king", FoodProfiles.DREAM_BEETROOT_KING);
    public static final DeferredItem<Item> DREAM_WHEAT_KING =
            food("dream_wheat_king", FoodProfiles.DREAM_WHEAT_KING);

    // Offhand accessories: drain durability over time, support Unbreaking/Mending.
    public static final DeferredItem<Item> CARROT_CHARM = charmItem("carrot_charm", CropFamily.CARROT);
    public static final DeferredItem<Item> POTATO_CHARM = charmItem("potato_charm", CropFamily.POTATO);
    public static final DeferredItem<Item> BEETROOT_CHARM = charmItem("beetroot_charm", CropFamily.BEETROOT);
    public static final DeferredItem<Item> WHEAT_CHARM = charmItem("wheat_charm", CropFamily.WHEAT);

    public static final DeferredItem<Item> GUIDE_BOOK = ITEMS.registerItem("guide_book",
            GuideBookItem::new,
            properties -> properties.stacksTo(1).rarity(Rarity.UNCOMMON));

    // Whole-plant items: recovered only with the Root Shovel and placed at maturity.
    public static final DeferredItem<BlockItem> STRANGE_CARROT_PLANT =
            plantItem("strange_carrot_plant", ModBlocks.STRANGE_CARROT_PLANT, Rarity.UNCOMMON);
    public static final DeferredItem<BlockItem> BOUNTIFUL_CARROT_PLANT =
            plantItem("bountiful_carrot_plant", ModBlocks.BOUNTIFUL_CARROT_PLANT, Rarity.RARE);
    public static final DeferredItem<BlockItem> KING_CARROT_PLANT =
            kingItem("king_carrot_plant", ModBlocks.KING_CARROT_PLANT);

    public static final DeferredItem<BlockItem> STRANGE_POTATO_PLANT =
            plantItem("strange_potato_plant", ModBlocks.STRANGE_POTATO_PLANT, Rarity.UNCOMMON);
    public static final DeferredItem<BlockItem> BOUNTIFUL_POTATO_PLANT =
            plantItem("bountiful_potato_plant", ModBlocks.BOUNTIFUL_POTATO_PLANT, Rarity.RARE);
    public static final DeferredItem<BlockItem> KING_POTATO_PLANT =
            kingItem("king_potato_plant", ModBlocks.KING_POTATO_PLANT);

    public static final DeferredItem<BlockItem> STRANGE_BEETROOT_PLANT =
            plantItem("strange_beetroot_plant", ModBlocks.STRANGE_BEETROOT_PLANT, Rarity.UNCOMMON);
    public static final DeferredItem<BlockItem> BOUNTIFUL_BEETROOT_PLANT =
            plantItem("bountiful_beetroot_plant", ModBlocks.BOUNTIFUL_BEETROOT_PLANT, Rarity.RARE);
    public static final DeferredItem<BlockItem> KING_BEETROOT_PLANT =
            kingItem("king_beetroot_plant", ModBlocks.KING_BEETROOT_PLANT);

    public static final DeferredItem<BlockItem> STRANGE_WHEAT_PLANT =
            plantItem("strange_wheat_plant", ModBlocks.STRANGE_WHEAT_PLANT, Rarity.UNCOMMON);
    public static final DeferredItem<BlockItem> BOUNTIFUL_WHEAT_PLANT =
            plantItem("bountiful_wheat_plant", ModBlocks.BOUNTIFUL_WHEAT_PLANT, Rarity.RARE);
    public static final DeferredItem<BlockItem> KING_WHEAT_PLANT =
            kingItem("king_wheat_plant", ModBlocks.KING_WHEAT_PLANT);

    public static final DeferredItem<BlockItem> FRUITFUL_LAND =
            ITEMS.registerSimpleBlockItem("fruitful_land", ModBlocks.FRUITFUL_LAND);

    private ModItems() {
    }

    private static DeferredItem<Item> rawFood(String id, FoodProfile profile) {
        return ITEMS.registerItem(id, properties -> new BountyFoodItem(properties, profile),
                properties -> profile.applyTo(properties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    }

    private static DeferredItem<Item> food(String id, FoodProfile profile) {
        return ITEMS.registerItem(id, properties -> new BountyFoodItem(properties, profile), profile::applyTo);
    }

    private static DeferredItem<BlockItem> plantItem(String id, Supplier<VariantPlantBlock> block, Rarity rarity) {
        return ITEMS.registerItem(id,
                properties -> new VariantPlantBlockItem(block.get(), properties),
                properties -> properties.useBlockDescriptionPrefix().rarity(rarity));
    }

    private static DeferredItem<BlockItem> kingItem(String id, Supplier<KingPlantBlock> block) {
        return ITEMS.registerItem(id,
                properties -> new KingPlantBlockItem(block.get(), properties),
                properties -> properties.useBlockDescriptionPrefix().rarity(Rarity.EPIC));
    }

    private static DeferredItem<Item> charmItem(String id, CropFamily crop) {
        return ITEMS.registerItem(id,
                properties -> new FruitKingCharmItem(crop, properties),
                properties -> properties
                        .durability(BALANCE.MAX_DURABILITY.getDefault())
                        .enchantable(15)
                        .rarity(Rarity.EPIC));
    }
}
