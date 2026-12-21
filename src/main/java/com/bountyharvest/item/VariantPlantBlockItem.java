package com.bountyharvest.item;

import com.bountyharvest.block.VariantPlantBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * A whole, mature variant plant recovered with the Root Shovel. It places the
 * mature plant again; it is not the same item as the harvested produce.
 */
public final class VariantPlantBlockItem extends BlockItem {
    public VariantPlantBlockItem(VariantPlantBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.accept(Component.translatable("tooltip.bountyharvest.whole_plant").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable(
                getBlock() instanceof VariantPlantBlock plant && plant.kind() == com.bountyharvest.crop.VariantKind.STRANGE
                        ? "tooltip.bountyharvest.flavor.strange"
                        : "tooltip.bountyharvest.flavor.bountiful"
        ).withStyle(ChatFormatting.DARK_GRAY));
    }
}
