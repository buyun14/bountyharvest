package com.bountyharvest.crop;

/**
 * Pure arithmetic for the three-stage maturation roll. Kept free of Minecraft types
 * so the balance rules are easy to inspect and unit test.
 */
public final class MutationOdds {
    private MutationOdds() {
    }

    public static double strangeChance(int distinctOtherCropSpecies, double base, double perSpecies) {
        return clamp01(base + Math.max(0, distinctOtherCropSpecies) * perSpecies);
    }

    public static double bountifulChance(int sameSpeciesNeighbours, double base, double perPlant) {
        return clamp01(base + Math.max(0, sameSpeciesNeighbours) * perPlant);
    }

    public record Distribution(double normal, double strange, double bountiful, double king) {}

    /** Probability of the final result, including each tentative outcome's best 2x2. */
    public static Distribution forecast(double strange, double bountiful,
                                        double kingNormal, double kingStrange, double kingBountiful) {
        double s = clamp01(strange);
        double b = Math.max(0, clamp01(strange + bountiful) - s);
        double n = 1 - (s + b);
        return new Distribution(n * (1 - kingNormal), s * (1 - kingStrange), b * (1 - kingBountiful),
                n * kingNormal + s * kingStrange + b * kingBountiful);
    }

    /**
     * Picks one single-plant outcome from a uniform [0, 1) roll. The two positive
     * outcomes are mutually exclusive; whatever is left is NORMAL.
     */
    public static VariantKind chooseSingle(double roll, double strangeChance, double bountifulChance) {
        double strange = clamp01(strangeChance);
        double totalVariant = clamp01(strangeChance + bountifulChance);
        double bountiful = Math.max(0.0D, totalVariant - strange);
        if (roll < strange) {
            return VariantKind.STRANGE;
        }
        if (roll < strange + bountiful) {
            return VariantKind.BOUNTIFUL;
        }
        return VariantKind.NORMAL;
    }

    /**
     * A king needs at least one Strange and one Bountiful plant in the same 2x2.
     * Every additional matched pair after the first raises the chance by the bonus.
     */
    public static double kingChance(int bountiful, int strange, double base, double perExtraPair) {
        if (bountiful < 1 || strange < 1) {
            return 0.0D;
        }
        return clamp01(base + (Math.min(bountiful, strange) - 1) * perExtraPair);
    }

    public static double clamp01(double value) {
        if (Double.isNaN(value)) {
            return 0.0D;
        }
        return Math.max(0.0D, Math.min(1.0D, value));
    }
}
