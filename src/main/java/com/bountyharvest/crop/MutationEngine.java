package com.bountyharvest.crop;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.HarvestNotice;
import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.block.VariantPlantBlock;
import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * Resolves a single plant's entire variant outcome at the moment it matures:
 * <ol>
 *     <li>roll Strange / Bountiful / Normal using the 8-neighbour composition;</li>
 *     <li>treat that roll as the plant's tentative kind and inspect each 2x2 region containing it;</li>
 *     <li>if any region would contain both qualities, roll for a Fruit King and merge all four cells.</li>
 * </ol>
 * Existing plants are never re-rolled. A failed roll is final for that plant.
 */
public final class MutationEngine {
    private static final int[][] NEIGHBOUR_OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},           {1, 0},
            {-1, 1},  {0, 1},  {1, 1}
    };

    private MutationEngine() {
    }

    /**
     * @param previousState the crop state before this growth step; used to reject
     *                      already-mature plants and any repeat evaluation.
     */
    public static void onCropGrown(ServerLevel level, BlockPos pos, BlockState previousState) {
        BlockState currentState = level.getBlockState(pos);
        if (!(currentState.getBlock() instanceof CropBlock crop)
                || !(previousState.getBlock() instanceof CropBlock previousCrop)
                || currentState.getBlock() != previousState.getBlock()) {
            return;
        }

        CropFamily family = CropFamily.fromVanilla(currentState.getBlock());
        if (family == null) {
            return;
        }
        if (previousCrop.getAge(previousState) >= previousCrop.getMaxAge() || !crop.isMaxAge(currentState)) {
            return;
        }

        tryMutate(level, pos, family);
    }

    public record Field(int same, int other, boolean fertile, double strange, double bountiful) {}

    public static Field inspect(ServerLevel level, BlockPos pos, CropFamily family) {
        int sameSpecies = 0;
        Set<Object> otherSpecies = new HashSet<>();

        for (int[] offset : NEIGHBOUR_OFFSETS) {
            BlockPos nearby = pos.offset(offset[0], 0, offset[1]);
            if (!level.hasChunkAt(nearby)) continue;
            BlockState neighbour = level.getBlockState(nearby);
            CropFamily neighbourFamily = CropFamily.fromState(neighbour);
            if (neighbourFamily == family) {
                sameSpecies++;
            }
            Object identity = CropFamily.cropIdentity(neighbour);
            if (identity != null && !identity.equals(family)) {
                otherSpecies.add(identity);
            }
        }

        double pStrange = MutationOdds.strangeChance(
                otherSpecies.size(),
                BountyConfig.STRANGE_BASE_CHANCE.get(),
                BountyConfig.STRANGE_DIVERSITY_BONUS.get()
        );
        double pBountiful = MutationOdds.bountifulChance(
                sameSpecies,
                BountyConfig.BOUNTIFUL_BASE_CHANCE.get(),
                BountyConfig.BOUNTIFUL_NEIGHBOR_BONUS.get()
        );
        boolean fertile = level.getBlockState(pos.below()).is(ModBlocks.FRUITFUL_LAND.get());
        if (fertile) {
            pStrange += BountyConfig.FRUITFUL_LAND_STRANGE_BONUS.get();
            pBountiful += BountyConfig.FRUITFUL_LAND_BOUNTIFUL_BONUS.get();
        }
        return new Field(sameSpecies, otherSpecies.size(), fertile, pStrange, pBountiful);
    }

    public static MutationOdds.Distribution forecast(ServerLevel level, BlockPos pos, CropFamily family, Field field) {
        return MutationOdds.forecast(field.strange(), field.bountiful(),
                bestKing(level, pos, family, VariantKind.NORMAL).chance(),
                bestKing(level, pos, family, VariantKind.STRANGE).chance(),
                bestKing(level, pos, family, VariantKind.BOUNTIFUL).chance());
    }

    private static void tryMutate(ServerLevel level, BlockPos pos, CropFamily family) {
        Field field = inspect(level, pos, family);
        VariantKind tentative = MutationOdds.chooseSingle(level.getRandom().nextDouble(), field.strange(), field.bountiful());
        KingCandidate bestKing = bestKing(level, pos, family, tentative);
        if (bestKing.chance() > 0 && level.getRandom().nextDouble() < bestKing.chance()) {
            placeKing(level, bestKing.origin(), family);
            return;
        }

        if (tentative.isSingleVariant()) {
            BlockState variantState = family.plantBlock(tentative).get().defaultBlockState();
            level.setBlock(pos, variantState, Block.UPDATE_ALL);
            celebrate(level, Vec3.atCenterOf(pos), pos, family, tentative);
        }
    }

    private static KingCandidate bestKing(ServerLevel level, BlockPos pos, CropFamily family, VariantKind tentative) {
        KingCandidate bestKing = new KingCandidate(pos, 0);
        for (int dx = -1; dx <= 0; dx++) {
            for (int dz = -1; dz <= 0; dz++) {
                BlockPos origin = pos.offset(dx, 0, dz);
                double chance = kingChanceForRegion(level, origin, pos, family, tentative);
                if (chance > bestKing.chance()) {
                    bestKing = new KingCandidate(origin, chance);
                }
            }
        }

        return bestKing;
    }

    /**
     * Returns the Fruit King chance for this 2x2, assuming the just-matured plant
     * at {@code changedPos} receives {@code tentative}. Zero means "not a candidate".
     */
    private static double kingChanceForRegion(
            ServerLevel level,
            BlockPos origin,
            BlockPos changedPos,
            CropFamily family,
            VariantKind tentative
    ) {
        int bountiful = 0;
        int strange = 0;

        for (int ox = 0; ox <= 1; ox++) {
            for (int oz = 0; oz <= 1; oz++) {
                BlockPos cell = origin.offset(ox, 0, oz);
                VariantKind kind;

                if (cell.equals(changedPos)) {
                    kind = tentative;
                } else {
                    if (!level.hasChunkAt(cell)) {
                        return 0.0D;
                    }
                    BlockState state = level.getBlockState(cell);
                    if (state.getBlock() instanceof KingPlantBlock) {
                        return 0.0D;
                    }
                    kind = settledKind(state, family);
                    if (kind == null) {
                        return 0.0D;
                    }
                }

                if (kind == VariantKind.STRANGE) {
                    strange++;
                } else if (kind == VariantKind.BOUNTIFUL) {
                    bountiful++;
                }
            }
        }

        return MutationOdds.kingChance(
                bountiful,
                strange,
                BountyConfig.KING_BASE_CHANCE.get(),
                BountyConfig.KING_BALANCE_BONUS.get()
        );
    }

    /**
     * @return NORMAL for a mature same-species vanilla crop; STRANGE or BOUNTIFUL
     * for an existing single variant; null for anything that cannot join the stand.
     */
    private static VariantKind settledKind(BlockState state, CropFamily family) {
        if (state.getBlock() == family.vanillaCrop()) {
            return state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)
                    ? VariantKind.NORMAL
                    : null;
        }
        if (state.getBlock() instanceof VariantPlantBlock plant && plant.family() == family) {
            return plant.kind();
        }
        return null;
    }

    private static void placeKing(ServerLevel level, BlockPos origin, CropFamily family) {
        for (int ox = 0; ox <= 1; ox++) {
            for (int oz = 0; oz <= 1; oz++) {
                BlockPos cell = origin.offset(ox, 0, oz);
                BlockState state = family.kingBlock().get().defaultBlockState()
                        .setValue(KingPlantBlock.PART, KingPart.at(ox, oz));
                level.setBlock(cell, state, Block.UPDATE_ALL);
            }
        }

        Vec3 center = new Vec3(origin.getX() + 1.0D, origin.getY() + 0.65D, origin.getZ() + 1.0D);
        celebrate(level, center, origin, family, VariantKind.KING);
    }

    private static void celebrate(
            ServerLevel level,
            Vec3 center,
            BlockPos soundPos,
            CropFamily family,
            VariantKind kind
    ) {
        switch (kind) {
            case STRANGE -> {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y + 0.25D, center.z,
                        14, 0.35D, 0.35D, 0.35D, 0.02D);
                level.playSound(null, soundPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 1.25F);
            }
            case BOUNTIFUL -> {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y + 0.25D, center.z,
                        18, 0.4D, 0.4D, 0.4D, 0.02D);
                level.playSound(null, soundPos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 0.9F, 0.8F);
            }
            case KING -> {
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, center.x, center.y + 0.3D, center.z,
                        28, 0.75D, 0.55D, 0.75D, 0.08D);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y + 0.2D, center.z,
                        30, 0.9D, 0.45D, 0.9D, 0.03D);
                level.playSound(null, soundPos, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 0.85F, 1.15F);
            }
            default -> {
                return;
            }
        }

        if (!BountyConfig.ANNOUNCE_MUTATIONS.get() || BALANCE.RADIUS.get() == 0) {
            return;
        }

        ChatFormatting color = switch (kind) {
            case STRANGE -> ChatFormatting.AQUA;
            case BOUNTIFUL -> ChatFormatting.GOLD;
            case KING -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.WHITE;
        };
        Component message = Component.translatable("message.bountyharvest." + kind.id(), family.displayName())
                .withStyle(color);
        int radius = BALANCE.RADIUS.get();
        double radiusSqr = radius * radius;
        for (ServerPlayer player : level.getPlayers(player -> player.position().distanceToSqr(center) <= radiusSqr)) {
            HarvestNotice.mutation(player, kind, message);
        }
    }

    private record KingCandidate(BlockPos origin, double chance) {
    }
}
