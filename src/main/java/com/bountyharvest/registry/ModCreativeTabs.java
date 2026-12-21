package com.bountyharvest.registry;

import com.bountyharvest.BountyHarvest;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.VariantKind;
import com.bountyharvest.enchantment.ModEnchantments;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BountyHarvest.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HARVEST =
            TABS.register("harvest", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.bountyharvest"))
                    .icon(() -> new ItemStack(ModItems.BOUNTIFUL_GOLDEN_CARROT.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.ROOT_SHOVEL.get());

                        output.accept(ModItems.STRANGE_CARROT.get());
                        output.accept(ModItems.BOUNTIFUL_CARROT.get());
                        output.accept(ModItems.STRANGE_GOLDEN_CARROT.get());
                        output.accept(ModItems.BOUNTIFUL_GOLDEN_CARROT.get());

                        output.accept(ModItems.STRANGE_POTATO.get());
                        output.accept(ModItems.BOUNTIFUL_POTATO.get());
                        output.accept(ModItems.BAKED_STRANGE_POTATO.get());
                        output.accept(ModItems.BAKED_BOUNTIFUL_POTATO.get());

                        output.accept(ModItems.STRANGE_BEETROOT.get());
                        output.accept(ModItems.BOUNTIFUL_BEETROOT.get());
                        output.accept(ModItems.ROASTED_STRANGE_BEETROOT.get());
                        output.accept(ModItems.ROASTED_BOUNTIFUL_BEETROOT.get());

                        output.accept(ModItems.STRANGE_WHEAT.get());
                        output.accept(ModItems.BOUNTIFUL_WHEAT.get());
                        output.accept(ModItems.STRANGE_BREAD.get());
                        output.accept(ModItems.BOUNTIFUL_BREAD.get());

                        for (CropFamily family : CropFamily.values()) {
                            output.accept(family.dreamFruit().get());
                        }
                        for (CropFamily family : CropFamily.values()) {
                            output.accept(family.charm().get());
                        }
                        output.accept(ModItems.FRUITFUL_LAND.get());
                        output.accept(ModItems.GUIDE_BOOK.get());

                        for (CropFamily family : CropFamily.values()) {
                            output.accept(family.plantItem(VariantKind.STRANGE).get());
                            output.accept(family.plantItem(VariantKind.BOUNTIFUL).get());
                            output.accept(family.plantItem(VariantKind.KING).get());
                        }

                        var enchantments = parameters.holders().lookupOrThrow(Registries.ENCHANTMENT);
                        for (ResourceKey<Enchantment> key : ModEnchantments.ALL) {
                            var enchantment = enchantments.getOrThrow(key);
                            for (int level = 1; level <= 3; level++) {
                                output.accept(EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, level)));
                            }
                        }
                    })
                    .build());

    private static final List<net.neoforged.neoforge.registries.DeferredItem<net.minecraft.world.item.Item>> ENHANCED_FOODS = List.of(
            ModItems.STRANGE_CARROT, ModItems.BOUNTIFUL_CARROT,
            ModItems.STRANGE_GOLDEN_CARROT, ModItems.BOUNTIFUL_GOLDEN_CARROT,
            ModItems.STRANGE_POTATO, ModItems.BOUNTIFUL_POTATO,
            ModItems.BAKED_STRANGE_POTATO, ModItems.BAKED_BOUNTIFUL_POTATO,
            ModItems.STRANGE_BEETROOT, ModItems.BOUNTIFUL_BEETROOT,
            ModItems.ROASTED_STRANGE_BEETROOT, ModItems.ROASTED_BOUNTIFUL_BEETROOT,
            ModItems.STRANGE_BREAD, ModItems.BOUNTIFUL_BREAD,
            ModItems.DREAM_CARROT_KING, ModItems.DREAM_POTATO_KING,
            ModItems.DREAM_BEETROOT_KING, ModItems.DREAM_WHEAT_KING
    );

    private ModCreativeTabs() {
    }

    public static void addToVanillaTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            ENHANCED_FOODS.forEach(item -> event.accept(item.get()));
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.ROOT_SHOVEL.get());
            event.accept(ModItems.GUIDE_BOOK.get());
        }
    }
}
