package com.bountyharvest.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * World/server level balance knobs. Chances are probabilities in [0, 1].
 */
public final class BountyConfig {
    public static final ModConfigSpec SPEC;
    public static final Balance BALANCE;

    public static final ModConfigSpec.DoubleValue STRANGE_BASE_CHANCE;
    public static final ModConfigSpec.DoubleValue STRANGE_DIVERSITY_BONUS;
    public static final ModConfigSpec.DoubleValue BOUNTIFUL_BASE_CHANCE;
    public static final ModConfigSpec.DoubleValue BOUNTIFUL_NEIGHBOR_BONUS;
    public static final ModConfigSpec.DoubleValue KING_BASE_CHANCE;
    public static final ModConfigSpec.DoubleValue KING_BALANCE_BONUS;
    public static final ModConfigSpec.BooleanValue ANNOUNCE_MUTATIONS;
    public static final ModConfigSpec.DoubleValue FRUITFUL_LAND_STRANGE_BONUS;
    public static final ModConfigSpec.DoubleValue FRUITFUL_LAND_BOUNTIFUL_BONUS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment(
                "Variant chances are rolled once, when a crop reaches its final growth stage.",
                "The eight horizontal neighbours (3x3 without the centre) are inspected."
        ).push("mutation");

        STRANGE_BASE_CHANCE = builder
                .comment("Base chance for a Strange variant with no other crop species nearby.")
                .defineInRange("strangeBaseChance", 0.04D, 0.0D, 1.0D);
        STRANGE_DIVERSITY_BONUS = builder
                .comment("Added to Strange chance for every distinct other crop species in the 8 neighbours.")
                .defineInRange("strangeDiversityBonus", 0.03D, 0.0D, 1.0D);
        BOUNTIFUL_BASE_CHANCE = builder
                .comment("Base chance for a Bountiful variant with no same-species neighbours.")
                .defineInRange("bountifulBaseChance", 0.04D, 0.0D, 1.0D);
        BOUNTIFUL_NEIGHBOR_BONUS = builder
                .comment("Added to Bountiful chance for every same-species plant in the 8 neighbours.")
                .defineInRange("bountifulNeighborBonus", 0.03D, 0.0D, 1.0D);
        KING_BASE_CHANCE = builder
                .comment("Base Fruit King chance for a 2x2 stand containing both Strange and Bountiful plants of one species.")
                .defineInRange("kingBaseChance", 0.10D, 0.0D, 1.0D);
        KING_BALANCE_BONUS = builder
                .comment("Added to Fruit King chance for each additional matched Strange/Bountiful pair beyond the first (a 2x2 can have one extra pair, e.g. two of each).")
                .defineInRange("kingBalanceBonus", 0.05D, 0.0D, 1.0D);
        ANNOUNCE_MUTATIONS = builder
                .comment("Show an action-bar message to nearby players when a variant appears.")
                .define("announceMutations", true);

        builder.pop();

        builder.comment(
                "Flat additive bonuses when the crop is planted directly on Fruitful Land.",
                "They are added after the normal neighbour formula, before the single-variant roll."
        ).push("fruitful_land");

        FRUITFUL_LAND_STRANGE_BONUS = builder
                .comment("Added to Strange chance for a crop on Fruitful Land. Default 0.04 (+4 percentage points).")
                .defineInRange("strangeBonus", 0.04D, 0.0D, 1.0D);
        FRUITFUL_LAND_BOUNTIFUL_BONUS = builder
                .comment("Added to Bountiful chance for a crop on Fruitful Land. Default 0.04 (+4 percentage points).")
                .defineInRange("bountifulBonus", 0.04D, 0.0D, 1.0D);

        builder.pop();
        BALANCE = new Balance(builder);
        SPEC = builder.build();
    }

    /** Attribute templates and item previews can be queried before config binding. */
    public static <T> T read(ModConfigSpec.ConfigValue<T> value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static double lifesteal(int level) {
        return Math.min(read(BALANCE.MAX_LIFESTEAL), read(BALANCE.LIFESTEAL_BASE) + read(BALANCE.LIFESTEAL_PER_LEVEL) * level);
    }

    public static double harvestChance(int level) {
        return Math.min(1, read(BALANCE.HARVEST_CHANCE_PER_LEVEL) * level);
    }

    public static int rushCap(int level) {
        return Math.min(read(BALANCE.RUSH_MAX_STACKS), read(BALANCE.RUSH_BASE_STACKS) + level);
    }

    private BountyConfig() {
    }
}
