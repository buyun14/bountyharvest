package com.bountyharvest.item;

import com.bountyharvest.food.FoodProfile;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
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
        return profile.configured();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        FoodProfile current = profile();
        if (current == profile) return super.finishUsingItem(stack, level, entity);
        // Use a temporary meal so remaining items stay stackable after a config reload.
        ItemStack meal = stack.copy();
        var overrides = stack.getComponentsPatch();
        if (!overrides.isPatched(DataComponents.FOOD)) meal.set(DataComponents.FOOD, current.foodProperties());
        if (!overrides.isPatched(DataComponents.CONSUMABLE)) meal.set(DataComponents.CONSUMABLE, current.consumable());
        ItemStack result = super.finishUsingItem(meal, level, entity);
        stack.setCount(result.getCount());
        return stack;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag
    ) {
        profile().appendTooltip(context, tooltip);
    }
}
