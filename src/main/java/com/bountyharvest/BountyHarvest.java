package com.bountyharvest;

import com.bountyharvest.accessory.CharmRuntime;
import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.config.BalancePack;
import com.bountyharvest.crop.CropMutationEvents;
import com.bountyharvest.enchantment.HarvestEvents;
import com.bountyharvest.guide.GuideKnowledge;
import com.bountyharvest.registry.ModBlocks;
import com.bountyharvest.registry.ModCreativeTabs;
import com.bountyharvest.registry.ModDataComponents;
import com.bountyharvest.registry.ModItems;
import com.bountyharvest.registry.ModMobEffects;
import com.bountyharvest.test.ModGameTests;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(BountyHarvest.MOD_ID)
public final class BountyHarvest {
    public static final String MOD_ID = "bountyharvest";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BountyHarvest(IEventBus modEventBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModMobEffects.MOB_EFFECTS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);

        container.registerConfig(ModConfig.Type.SYNCED, BountyConfig.SPEC);
        modEventBus.addListener(BalancePack::register);
        modEventBus.addListener(ModCreativeTabs::addToVanillaTabs);
        modEventBus.addListener(ModGameTests::registerTests);
        NeoForge.EVENT_BUS.addListener(CropMutationEvents::onCropGrow);
        NeoForge.EVENT_BUS.addListener(CharmRuntime::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(CharmRuntime::onXpChange);
        NeoForge.EVENT_BUS.addListener(HarvestEvents::onDrops);
        NeoForge.EVENT_BUS.addListener(HarvestEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(HarvestEvents::onLivingDamage);
        NeoForge.EVENT_BUS.addListener(HarvestEvents::onArrowLoose);
        NeoForge.EVENT_BUS.addListener(GuideKnowledge::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(HarvestNotice::tick);

        LOGGER.info("丰穗物语正在萌发……");
    }
}
