package com.bountyharvest.crop;

import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.block.VariantPlantBlock;
import com.bountyharvest.registry.ModBlocks;
import com.bountyharvest.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.function.Supplier;

/**
 * The four vanilla field crops that can mutate. All crop-specific lookups live
 * here so adding another CropBlock family only requires a new constant and
 * the corresponding registrations/assets.
 */
public enum CropFamily {
    CARROT("carrot", "Carrot", () -> Blocks.CARROTS, () -> Items.CARROT),
    POTATO("potato", "Potato", () -> Blocks.POTATOES, () -> Items.POTATO),
    BEETROOT("beetroot", "Beetroot", () -> Blocks.BEETROOTS, () -> Items.BEETROOT),
    WHEAT("wheat", "Wheat", () -> Blocks.WHEAT, () -> Items.WHEAT_SEEDS);

    private final String id;
    private final String englishName;
    private final Supplier<net.minecraft.world.level.block.Block> vanillaCrop;
    private final Supplier<Item> vanillaSeed;

    CropFamily(String id, String englishName, Supplier<net.minecraft.world.level.block.Block> vanillaCrop, Supplier<Item> vanillaSeed) {
        this.id = id;
        this.englishName = englishName;
        this.vanillaCrop = vanillaCrop;
        this.vanillaSeed = vanillaSeed;
    }

    public String id() {
        return id;
    }

    public String englishName() {
        return englishName;
    }

    public String displayKey() {
        return "crop.bountyharvest." + id;
    }

    public MutableComponent displayName() {
        return Component.translatable(displayKey());
    }

    public net.minecraft.world.level.block.Block vanillaCrop() {
        return vanillaCrop.get();
    }

    public Item vanillaSeed() {
        return vanillaSeed.get();
    }

    public String variantId(VariantKind kind, String suffix) {
        return kind.id() + "_" + id + "_" + suffix;
    }

    public String produceId(VariantKind kind) {
        return kind.id() + "_" + id;
    }

    public DeferredBlock<VariantPlantBlock> plantBlock(VariantKind kind) {
        if (!kind.isSingleVariant()) {
            throw new IllegalArgumentException("Only Strange and Bountiful have a single plant block");
        }
        return switch (this) {
            case CARROT -> kind == VariantKind.STRANGE ? ModBlocks.STRANGE_CARROT_PLANT : ModBlocks.BOUNTIFUL_CARROT_PLANT;
            case POTATO -> kind == VariantKind.STRANGE ? ModBlocks.STRANGE_POTATO_PLANT : ModBlocks.BOUNTIFUL_POTATO_PLANT;
            case BEETROOT -> kind == VariantKind.STRANGE ? ModBlocks.STRANGE_BEETROOT_PLANT : ModBlocks.BOUNTIFUL_BEETROOT_PLANT;
            case WHEAT -> kind == VariantKind.STRANGE ? ModBlocks.STRANGE_WHEAT_PLANT : ModBlocks.BOUNTIFUL_WHEAT_PLANT;
        };
    }

    public DeferredBlock<KingPlantBlock> kingBlock() {
        return switch (this) {
            case CARROT -> ModBlocks.KING_CARROT_PLANT;
            case POTATO -> ModBlocks.KING_POTATO_PLANT;
            case BEETROOT -> ModBlocks.KING_BEETROOT_PLANT;
            case WHEAT -> ModBlocks.KING_WHEAT_PLANT;
        };
    }

    public DeferredItem<Item> produce(VariantKind kind) {
        if (!kind.isSingleVariant()) {
            throw new IllegalArgumentException("Fruit King harvests a bundle of Strange and Bountiful produce");
        }
        return switch (this) {
            case CARROT -> kind == VariantKind.STRANGE ? ModItems.STRANGE_CARROT : ModItems.BOUNTIFUL_CARROT;
            case POTATO -> kind == VariantKind.STRANGE ? ModItems.STRANGE_POTATO : ModItems.BOUNTIFUL_POTATO;
            case BEETROOT -> kind == VariantKind.STRANGE ? ModItems.STRANGE_BEETROOT : ModItems.BOUNTIFUL_BEETROOT;
            case WHEAT -> kind == VariantKind.STRANGE ? ModItems.STRANGE_WHEAT : ModItems.BOUNTIFUL_WHEAT;
        };
    }

    public DeferredItem<? extends Item> plantItem(VariantKind kind) {
        boolean strange = kind == VariantKind.STRANGE;
        return switch (this) {
            case CARROT -> kind == VariantKind.KING ? ModItems.KING_CARROT_PLANT
                    : strange ? ModItems.STRANGE_CARROT_PLANT : ModItems.BOUNTIFUL_CARROT_PLANT;
            case POTATO -> kind == VariantKind.KING ? ModItems.KING_POTATO_PLANT
                    : strange ? ModItems.STRANGE_POTATO_PLANT : ModItems.BOUNTIFUL_POTATO_PLANT;
            case BEETROOT -> kind == VariantKind.KING ? ModItems.KING_BEETROOT_PLANT
                    : strange ? ModItems.STRANGE_BEETROOT_PLANT : ModItems.BOUNTIFUL_BEETROOT_PLANT;
            case WHEAT -> kind == VariantKind.KING ? ModItems.KING_WHEAT_PLANT
                    : strange ? ModItems.STRANGE_WHEAT_PLANT : ModItems.BOUNTIFUL_WHEAT_PLANT;
        };
    }

    public ItemStack plantStack(VariantKind kind) {
        return new ItemStack(plantItem(kind).get());
    }

    public DeferredItem<Item> dreamFruit() {
        return switch (this) {
            case CARROT -> ModItems.DREAM_CARROT_KING;
            case POTATO -> ModItems.DREAM_POTATO_KING;
            case BEETROOT -> ModItems.DREAM_BEETROOT_KING;
            case WHEAT -> ModItems.DREAM_WHEAT_KING;
        };
    }

    public DeferredItem<Item> charm() {
        return switch (this) {
            case CARROT -> ModItems.CARROT_CHARM;
            case POTATO -> ModItems.POTATO_CHARM;
            case BEETROOT -> ModItems.BEETROOT_CHARM;
            case WHEAT -> ModItems.WHEAT_CHARM;
        };
    }

    public static CropFamily fromVanilla(net.minecraft.world.level.block.Block block) {
        for (CropFamily family : values()) {
            if (family.vanillaCrop() == block) {
                return family;
            }
        }
        return null;
    }

    public static CropFamily fromState(BlockState state) {
        if (state.getBlock() instanceof VariantPlantBlock plant) {
            return plant.family();
        }
        if (state.getBlock() instanceof KingPlantBlock king) {
            return king.family();
        }
        return fromVanilla(state.getBlock());
    }

    /**
     * A stable identity used only to count crop diversity among neighbours.
     */
    public static Object cropIdentity(BlockState state) {
        CropFamily family = fromState(state);
        if (family != null) {
            return family;
        }
        net.minecraft.world.level.block.Block block = state.getBlock();
        if (block instanceof net.minecraft.world.level.block.CropBlock
                || block instanceof net.minecraft.world.level.block.NetherWartBlock
                || block instanceof net.minecraft.world.level.block.StemBlock
                || block instanceof net.minecraft.world.level.block.AttachedStemBlock
                || block instanceof net.minecraft.world.level.block.CocoaBlock) {
            return BuiltInRegistries.BLOCK.getKey(block);
        }
        return null;
    }
}
