package com.bountyharvest.client;

import com.bountyharvest.BountyHarvest;
import com.bountyharvest.enchantment.EnchantmentInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = BountyHarvest.MOD_ID, dist = Dist.CLIENT)
public final class HarvestTooltipClient {
    public HarvestTooltipClient() {
        NeoForge.EVENT_BUS.addListener(this::onTooltip);
    }

    private void onTooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (!stack.has(DataComponents.STORED_ENCHANTMENTS) && !stack.has(DataComponents.ENCHANTMENTS)) return;
        // Creative search indexing has no player and must not query the window.
        boolean shift = event.getEntity() != null && Minecraft.getInstance().hasShiftDown();
        EnchantmentInfo.append(stack, event.getDisplay(), event.getToolTip(),
                shift, ModList.get().isLoaded("enchdesc"));
    }
}
