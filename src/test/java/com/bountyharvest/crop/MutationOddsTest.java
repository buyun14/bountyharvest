package com.bountyharvest.crop;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MutationOddsTest {
    private static final double EPSILON = 1.0E-9D;

    @Test
    void forecastWeightsTheKingRollByEachTentativeOutcome() {
        var odds = MutationOdds.forecast(0.2, 0.3, 0.1, 0.2, 0.3);
        assertEquals(0.45, odds.normal(), EPSILON);
        assertEquals(0.16, odds.strange(), EPSILON);
        assertEquals(0.21, odds.bountiful(), EPSILON);
        assertEquals(0.18, odds.king(), EPSILON);
    }

    @Test
    void forecastClipsBountifulAfterStrangeAsInTheActualRoll() {
        var odds = MutationOdds.forecast(0.8, 0.9, 0, 0, 1);
        assertEquals(0.8, odds.strange(), EPSILON);
        assertEquals(0.2, odds.king(), EPSILON);
        assertEquals(0, odds.normal(), EPSILON);
        assertEquals(0, odds.bountiful(), EPSILON);
    }

    @Test
    void strangeChanceScalesWithDistinctOtherCropSpecies() {
        assertEquals(0.04D, MutationOdds.strangeChance(0, 0.04D, 0.03D), EPSILON);
        assertEquals(0.10D, MutationOdds.strangeChance(2, 0.04D, 0.03D), EPSILON);
        assertEquals(0.13D, MutationOdds.strangeChance(3, 0.04D, 0.03D), EPSILON);
    }

    @Test
    void bountifulChanceScalesWithSameSpeciesNeighbours() {
        assertEquals(0.04D, MutationOdds.bountifulChance(0, 0.04D, 0.03D), EPSILON);
        assertEquals(0.10D, MutationOdds.bountifulChance(2, 0.04D, 0.03D), EPSILON);
        assertEquals(0.28D, MutationOdds.bountifulChance(8, 0.04D, 0.03D), EPSILON);
    }

    @Test
    void singleOutcomeWeightsAreMutuallyExclusive() {
        assertEquals(VariantKind.STRANGE, MutationOdds.chooseSingle(0.05D, 0.10D, 0.20D));
        assertEquals(VariantKind.BOUNTIFUL, MutationOdds.chooseSingle(0.10D, 0.10D, 0.20D));
        assertEquals(VariantKind.BOUNTIFUL, MutationOdds.chooseSingle(0.29D, 0.10D, 0.20D));
        assertEquals(VariantKind.NORMAL, MutationOdds.chooseSingle(0.35D, 0.10D, 0.20D));
    }

    @Test
    void singleOutcomeNeverExceedsOneWhenConfiguredExtremely() {
        assertEquals(VariantKind.STRANGE, MutationOdds.chooseSingle(0.75D, 0.80D, 0.50D));
        assertEquals(VariantKind.BOUNTIFUL, MutationOdds.chooseSingle(0.85D, 0.80D, 0.50D));
        assertEquals(VariantKind.BOUNTIFUL, MutationOdds.chooseSingle(0.999D, 0.80D, 0.50D));
    }

    @Test
    void kingNeedsBothQualitiesInTheTwoByTwo() {
        assertEquals(0.0D, MutationOdds.kingChance(0, 0, 0.10D, 0.05D), EPSILON);
        assertEquals(0.0D, MutationOdds.kingChance(2, 0, 0.10D, 0.05D), EPSILON);
        assertEquals(0.0D, MutationOdds.kingChance(0, 2, 0.10D, 0.05D), EPSILON);
        assertEquals(0.10D, MutationOdds.kingChance(1, 1, 0.10D, 0.05D), EPSILON);
        assertEquals(0.15D, MutationOdds.kingChance(2, 2, 0.10D, 0.05D), EPSILON);
        assertEquals(0.10D, MutationOdds.kingChance(2, 1, 0.10D, 0.05D), EPSILON);
    }

    @Test
    void defaultsRespectExampleGardenLayouts() {
        // A 3x3 wheat block: eight same-species neighbours, no other species.
        double strange = MutationOdds.strangeChance(0, 0.04D, 0.03D);
        double bountiful = MutationOdds.bountifulChance(8, 0.04D, 0.03D);
        assertEquals(0.04D, strange, EPSILON);
        assertEquals(0.28D, bountiful, EPSILON);

        // Alternating wheat and carrots in a checkerboard gives two of each neighbour type.
        strange = MutationOdds.strangeChance(1, 0.04D, 0.03D);
        bountiful = MutationOdds.bountifulChance(4, 0.04D, 0.03D);
        assertEquals(0.07D, strange, EPSILON);
        assertEquals(0.16D, bountiful, EPSILON);
        assertEquals(1.0D - strange - bountiful, 0.77D, EPSILON);
    }

    @Test
    void clampHandlesNaNAsZero() {
        assertEquals(0.0D, MutationOdds.clamp01(Double.NaN), EPSILON);
        assertEquals(1.0D, MutationOdds.clamp01(4.2D), EPSILON);
        assertEquals(0.0D, MutationOdds.clamp01(-2.0D), EPSILON);
    }
}
