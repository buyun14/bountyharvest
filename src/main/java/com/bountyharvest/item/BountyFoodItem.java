package com.bountyharvest.item;

import com.bountyharvest.food.FoodProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public final class BountyFoodItem extends Item {
    private final FoodProfile profile;

    public BountyFoodItem(Item.Properties properties, FoodProfile profile) {
        super(properties);
        this.profile = profile;
    }

    public FoodProfile profile() {
        return profile;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        profile.appendTooltip(context, tooltip);
    }
}
