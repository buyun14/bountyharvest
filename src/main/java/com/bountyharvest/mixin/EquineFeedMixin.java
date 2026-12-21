package com.bountyharvest.mixin;

import com.bountyharvest.registry.ModItems;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Food tags allow interaction, but both vanilla handlers check exact item IDs.
 * Only the effect calculation sees the equivalent item. fedFood still consumes
 * the player's original stack, and only when vanilla accepts the meal.
 */
@Mixin({AbstractHorse.class, Llama.class})
public abstract class EquineFeedMixin {
    @ModifyVariable(method = "handleEating", at = @At("HEAD"), argsOnly = true)
    private ItemStack bountyharvest$equivalentFeed(ItemStack food) {
        if (food.is(ModItems.STRANGE_WHEAT.get()) || food.is(ModItems.BOUNTIFUL_WHEAT.get())) {
            return food.transmuteCopy(Items.WHEAT);
        }
        if (food.is(ModItems.STRANGE_CARROT.get()) || food.is(ModItems.BOUNTIFUL_CARROT.get())) {
            return food.transmuteCopy(Items.CARROT);
        }
        if (food.is(ModItems.STRANGE_GOLDEN_CARROT.get()) || food.is(ModItems.BOUNTIFUL_GOLDEN_CARROT.get())) {
            return food.transmuteCopy(Items.GOLDEN_CARROT);
        }
        return food;
    }
}
