package com.bountyharvest.registry;

import com.bountyharvest.BountyHarvest;
import com.bountyharvest.block.FruitfulLandBlock;
import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.block.VariantPlantBlock;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.VariantKind;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BountyHarvest.MOD_ID);

    public static final DeferredBlock<VariantPlantBlock> STRANGE_CARROT_PLANT =
            registerVariant("strange_carrot_plant", CropFamily.CARROT, VariantKind.STRANGE);
    public static final DeferredBlock<VariantPlantBlock> BOUNTIFUL_CARROT_PLANT =
            registerVariant("bountiful_carrot_plant", CropFamily.CARROT, VariantKind.BOUNTIFUL);
    public static final DeferredBlock<KingPlantBlock> KING_CARROT_PLANT =
            registerKing("king_carrot_plant", CropFamily.CARROT);

    public static final DeferredBlock<VariantPlantBlock> STRANGE_POTATO_PLANT =
            registerVariant("strange_potato_plant", CropFamily.POTATO, VariantKind.STRANGE);
    public static final DeferredBlock<VariantPlantBlock> BOUNTIFUL_POTATO_PLANT =
            registerVariant("bountiful_potato_plant", CropFamily.POTATO, VariantKind.BOUNTIFUL);
    public static final DeferredBlock<KingPlantBlock> KING_POTATO_PLANT =
            registerKing("king_potato_plant", CropFamily.POTATO);

    public static final DeferredBlock<VariantPlantBlock> STRANGE_BEETROOT_PLANT =
            registerVariant("strange_beetroot_plant", CropFamily.BEETROOT, VariantKind.STRANGE);
    public static final DeferredBlock<VariantPlantBlock> BOUNTIFUL_BEETROOT_PLANT =
            registerVariant("bountiful_beetroot_plant", CropFamily.BEETROOT, VariantKind.BOUNTIFUL);
    public static final DeferredBlock<KingPlantBlock> KING_BEETROOT_PLANT =
            registerKing("king_beetroot_plant", CropFamily.BEETROOT);

    public static final DeferredBlock<VariantPlantBlock> STRANGE_WHEAT_PLANT =
            registerVariant("strange_wheat_plant", CropFamily.WHEAT, VariantKind.STRANGE);
    public static final DeferredBlock<VariantPlantBlock> BOUNTIFUL_WHEAT_PLANT =
            registerVariant("bountiful_wheat_plant", CropFamily.WHEAT, VariantKind.BOUNTIFUL);
    public static final DeferredBlock<KingPlantBlock> KING_WHEAT_PLANT =
            registerKing("king_wheat_plant", CropFamily.WHEAT);

    public static final DeferredBlock<FruitfulLandBlock> FRUITFUL_LAND =
            BLOCKS.registerBlock("fruitful_land", FruitfulLandBlock::new, ModBlocks::fruitfulLandProperties);

    private ModBlocks() {
    }

    private static DeferredBlock<VariantPlantBlock> registerVariant(String name, CropFamily family, VariantKind kind) {
        return BLOCKS.registerBlock(name, properties -> new VariantPlantBlock(family, kind, properties), ModBlocks::cropProperties);
    }

    private static DeferredBlock<KingPlantBlock> registerKing(String name, CropFamily family) {
        return BLOCKS.registerBlock(name, properties -> new KingPlantBlock(family, properties), ModBlocks::cropProperties);
    }

    /**
     * Same physical behaviour as a mature crop block: no collision, instantly broken,
     * destroyed by pistons, planted on anything in the supports_crops block tag.
     */
    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollision()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.POPPED)
                .noLootTable();
    }

    private static BlockBehaviour.Properties fruitfulLandProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.DIRT)
                .strength(0.6F)
                .sound(SoundType.GRAVEL)
                .randomTicks()
                .noLootTable();
    }
}
