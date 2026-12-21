package com.bountyharvest.registry;

import com.bountyharvest.BountyHarvest;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item-local state:
 * - charm_active: right-click toggle for each Fruit King charm stack.
 * - guide_recorded: bitmask of crop families recorded by a Harvest Handbook.
 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, BountyHarvest.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> CHARM_ACTIVE =
            COMPONENTS.registerComponentType("charm_active", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> GUIDE_RECORDED =
            COMPONENTS.registerComponentType("guide_recorded", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {
    }
}
