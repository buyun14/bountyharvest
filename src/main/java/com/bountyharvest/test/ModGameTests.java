package com.bountyharvest.test;

import static com.bountyharvest.config.BountyConfig.BALANCE;

import com.bountyharvest.BountyHarvest;
import com.bountyharvest.accessory.CharmRuntime;
import com.bountyharvest.block.KingPlantBlock;
import com.bountyharvest.config.BountyConfig;
import com.bountyharvest.crop.CropFamily;
import com.bountyharvest.crop.KingPart;
import com.bountyharvest.crop.MutationEngine;
import com.bountyharvest.crop.VariantKind;
import com.bountyharvest.enchantment.HarvestEvents;
import com.bountyharvest.enchantment.ModEnchantments;
import com.bountyharvest.enchantment.EnchantmentInfo;
import com.bountyharvest.guide.GuideKnowledge;
import com.bountyharvest.guide.GuidePages;
import com.bountyharvest.item.BountyFoodItem;
import com.bountyharvest.item.FruitKingCharmItem;
import com.bountyharvest.registry.ModBlocks;
import com.bountyharvest.registry.ModItems;
import com.bountyharvest.registry.ModMobEffects;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.AddValue;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.ArrayList;
import java.util.List;

/**
 * One comprehensive, synchronous GameTest suite. Everything is driven through the
 * real blocks, items, recipe manager and food components; no production code has
 * test-only branches.
 */
public final class ModGameTests {
    private static final int PLOT_X = 11;
    private static final int PLOT_Y = 6;
    private static final int PLOT_Z = 11;

    private static final List<String> RECIPE_IDS = List.of(
            "root_shovel",
            "strange_golden_carrot", "bountiful_golden_carrot",
            "strange_bread", "bountiful_bread",
            "baked_strange_potato", "baked_strange_potato_from_smoking", "baked_strange_potato_from_campfire_cooking",
            "baked_bountiful_potato", "baked_bountiful_potato_from_smoking", "baked_bountiful_potato_from_campfire_cooking",
            "roasted_strange_beetroot", "roasted_strange_beetroot_from_smoking", "roasted_strange_beetroot_from_campfire_cooking",
            "roasted_bountiful_beetroot", "roasted_bountiful_beetroot_from_smoking", "roasted_bountiful_beetroot_from_campfire_cooking",
            "carrot_charm", "potato_charm", "beetroot_charm", "wheat_charm", "fruitful_land",
            "guide_book",
            "sweetroot_bulwark_book_1", "sweetroot_bulwark_book_2", "sweetroot_bulwark_book_3",
            "starch_strike_book_1", "starch_strike_book_2", "starch_strike_book_3",
            "crimson_draw_book_1", "crimson_draw_book_2", "crimson_draw_book_3",
            "golden_harvest_book_1", "golden_harvest_book_2", "golden_harvest_book_3"
    );

    private ModGameTests() {
    }

    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                id("test_environment"), new TestEnvironmentDefinition.AllOf());
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
                environment, id("test_plot"), 100, 1, true);
        event.registerTest(id("full_mechanics"), new MechanicTest(data));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(BountyHarvest.MOD_ID, path);
    }

    /**
     * Runtime registration only; this codec is never asked to serialize the test.
     */
    private static final class MechanicTest extends GameTestInstance {
        private MechanicTest(TestData<Holder<TestEnvironmentDefinition<?>>> info) {
            super(info);
        }

        @Override
        public void run(GameTestHelper helper) {
            new Suite(helper).runAll();
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Bounty Harvest full mechanics suite");
        }
    }

    private static final class Suite {
        private final GameTestHelper helper;
        private final ServerLevel level;

        private Suite(GameTestHelper helper) {
            this.helper = helper;
            this.level = helper.getLevel();
        }

        private void runAll() {
            List<Runnable> restore = new ArrayList<>();
            try {
                // Run default assertions independently of the host's runtime settings.
                // Leave registry and recipe settings intact to test the loaded data.
                for (var group : BountyConfig.SPEC.getValues().valueMap().values()) {
                    if (group instanceof com.electronwill.nightconfig.core.UnmodifiableConfig section) {
                        for (var entry : section.valueMap().values()) {
                            if (entry instanceof ModConfigSpec.ConfigValue<?> option
                                    && option.getSpec().restartType() == ModConfigSpec.RestartType.NONE) {
                                useDefault(option, restore);
                            }
                        }
                    }
                }
                setOdds(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);

                testMixedCropStrangeOnMaturation();
                clearPlot();
                testNaturalGrowthEventPath();
                clearPlot();
                testSameSpeciesBountifulOnMaturation();
                clearPlot();
                testKingFormsAndMergesAllFourCells();
                testKingHarvestBundles();
                clearPlot();
                testRootShovelSingleAndKing();
                testKingPlantItemPlacesAllFourCells();
                clearPlot();
                testFruitfulLandGrowthAndBonuses();
                clearPlot();
                testCharmToggleAndInventoryUse();
                testSwordAndBowEffects();
                testEnchantmentTooltips();
                testBulwarkShield();
                testGuideBookUnlocksPages();
                clearPlot();
                testFoodComponentsAndRecipes();
                testCropCompatibility();
                testAnimalFeeding();
                testRuntimeBalance();
            } finally {
                restore.forEach(Runnable::run);
            }
            helper.succeed();
        }

        private void setOdds(double strangeBase, double strangeBonus, double bountifulBase,
                             double bountifulBonus, double kingBase, double kingBonus) {
            BountyConfig.STRANGE_BASE_CHANCE.set(strangeBase);
            BountyConfig.STRANGE_DIVERSITY_BONUS.set(strangeBonus);
            BountyConfig.BOUNTIFUL_BASE_CHANCE.set(bountifulBase);
            BountyConfig.BOUNTIFUL_NEIGHBOR_BONUS.set(bountifulBonus);
            BountyConfig.KING_BASE_CHANCE.set(kingBase);
            BountyConfig.KING_BALANCE_BONUS.set(kingBonus);
            BountyConfig.FRUITFUL_LAND_STRANGE_BONUS.set(0.0D);
            BountyConfig.FRUITFUL_LAND_BOUNTIFUL_BONUS.set(0.0D);
            BountyConfig.ANNOUNCE_MUTATIONS.set(false);
        }

        private static <T> void useDefault(ModConfigSpec.ConfigValue<T> option, List<Runnable> restore) {
            T previous = option.get();
            restore.add(() -> option.set(previous));
            option.set(option.getDefault());
        }

        // ------------------------------------------------------------------
        // Maturation rolls
        // ------------------------------------------------------------------

        private void testMixedCropStrangeOnMaturation() {
            // Base 0 + 100% per distinct other species. One potato neighbour => certain Strange.
            setOdds(0.0D, 1.0D, 0.0D, 0.0D, 0.0D, 0.0D);
            BlockPos wheatPos = plant(4, 4, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 6));
            BlockPos potatoPos = plant(5, 4, Blocks.POTATOES.defaultBlockState());

            grow(wheatPos);

            helper.assertTrue(level.getBlockState(wheatPos).is(ModBlocks.STRANGE_WHEAT_PLANT.get()),
                    "A wheat plant with a different crop neighbour should mature into Strange Wheat via the growCrops hook");
            helper.assertTrue(level.getBlockState(potatoPos).is(Blocks.POTATOES),
                    "The neighbouring crop must not be replaced by the mutation");
        }

        private void testSameSpeciesBountifulOnMaturation() {
            // Base 0 + 50% per same-species neighbour. Two wheat neighbours => certain Bountiful.
            setOdds(0.0D, 0.0D, 0.0D, 0.5D, 0.0D, 0.0D);
            BlockPos center = plant(4, 4, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 6));
            plant(3, 4, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
            plant(4, 3, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));

            grow(center);

            helper.assertTrue(level.getBlockState(center).is(ModBlocks.BOUNTIFUL_WHEAT_PLANT.get()),
                    "Wheat surrounded by two same-species plants should mature into a Bountiful Wheat plant");
        }

        /**
         * Vanilla randomTick advances the age itself and then fires CropGrowEvent.Post.
         * Reproduce that exact post-state event so the game-bus subscription is exercised
         * as well as the bone-meal Mixin path above.
         */
        private void testNaturalGrowthEventPath() {
            setOdds(0.0D, 1.0D, 0.0D, 0.0D, 0.0D, 0.0D);
            BlockPos center = plant(4, 4, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 6));
            plant(5, 4, Blocks.POTATOES.defaultBlockState());

            BlockState before = level.getBlockState(center);
            BlockState matured = before.setValue(CropBlock.AGE, CropBlock.MAX_AGE);
            level.setBlock(center, matured, Block.UPDATE_ALL);
            NeoForge.EVENT_BUS.post(new CropGrowEvent.Post(level, center, before, matured));

            helper.assertTrue(level.getBlockState(center).is(ModBlocks.STRANGE_WHEAT_PLANT.get()),
                    "CropGrowEvent.Post should resolve a Strange variant when the crop matures naturally");
        }

        // ------------------------------------------------------------------
        // Fruit King creation and harvest
        // ------------------------------------------------------------------

        private void testKingFormsAndMergesAllFourCells() {
            setOdds(0.0D, 0.0D, 0.0D, 0.0D, 1.0D, 0.0D);
            BlockPos changed = buildKingStand(4, 4);

            var field = MutationEngine.inspect(level, changed, CropFamily.CARROT);
            var odds = MutationEngine.forecast(level, changed, CropFamily.CARROT, field);
            helper.assertTrue(field.same() == 3 && odds.king() == 1.0 && odds.normal() == 0,
                    "Forecast must include king formation even for tentative normal crops");
            FakePlayer scout = freshPlayer();
            scout.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GUIDE_BOOK.get()));
            var inspect = new UseOnContext(scout, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(changed), Direction.UP, changed, false));
            var before = level.getBlockState(changed);
            helper.assertTrue(ModItems.GUIDE_BOOK.get().useOn(inspect) == InteractionResult.PASS,
                    "Ordinary book use should fall through to reading");
            scout.setShiftKeyDown(true);
            try {
                helper.assertTrue(ModItems.GUIDE_BOOK.get().useOn(inspect).consumesAction()
                                && level.getBlockState(changed).equals(before),
                        "Inspection must leave the crop untouched");
            } finally {
                scout.setShiftKeyDown(false);
            }
            grow(changed);

            assertKingLayout(4, 4);
        }

        /**
         * Builds a 2x2 carrot stand with Bountiful, Strange, Bountiful and one carrot
         * at age 6. Returns the absolute position of that final carrot.
         */
        private BlockPos buildKingStand(int originX, int originZ) {
            placeVariant(originX, originZ, ModBlocks.BOUNTIFUL_CARROT_PLANT.get());
            placeVariant(originX + 1, originZ, ModBlocks.STRANGE_CARROT_PLANT.get());
            placeVariant(originX, originZ + 1, ModBlocks.BOUNTIFUL_CARROT_PLANT.get());
            return plant(originX + 1, originZ + 1, Blocks.CARROTS.defaultBlockState().setValue(CropBlock.AGE, 6));
        }

        private void assertKingLayout(int originX, int originZ) {
            KingPart[] parts = {
                    KingPart.NORTH_WEST, KingPart.NORTH_EAST,
                    KingPart.SOUTH_WEST, KingPart.SOUTH_EAST
            };
            for (int i = 0; i < parts.length; i++) {
                BlockPos pos = helper.absolutePos(new BlockPos(originX + (i & 1), 2, originZ + (i >> 1)));
                BlockState state = level.getBlockState(pos);
                helper.assertTrue(state.is(ModBlocks.KING_CARROT_PLANT.get()),
                        "Expected a Fruit King carrot plant at local cell " + i + ", got " + state);
                helper.assertTrue(state.getValue(KingPlantBlock.PART) == parts[i],
                        "Fruit King cell " + i + " has wrong PART: " + state.getValue(KingPlantBlock.PART));
            }
        }

        private void testKingHarvestBundles() {
            FakePlayer player = freshPlayer();
            BlockPos click = helper.absolutePos(new BlockPos(5, 2, 5));
            discardGroundItems();

            InteractionResult result = rightClick(player, click);
            helper.assertTrue(result.consumesAction(), "Right-clicking a Fruit King should harvest it");
            assertAreaAir(4, 4);
            helper.assertTrue(countGroundItems(ModItems.STRANGE_CARROT.get()) == 4,
                    "A Fruit King should drop four Strange Carrots");
            helper.assertTrue(countGroundItems(ModItems.BOUNTIFUL_CARROT.get()) == 4,
                    "A Fruit King should drop four Bountiful Carrots");
            helper.assertTrue(countGroundItems(ModItems.DREAM_CARROT_KING.get()) == 1,
                    "A Fruit King should also drop one Dream Carrot King");
            discardGroundItems();

            // Rebuild and test the block-breaking path too.
            clearPlot();
            setOdds(0.0D, 0.0D, 0.0D, 0.0D, 1.0D, 0.0D);
            BlockPos changed = buildKingStand(4, 4);
            grow(changed);
            assertKingLayout(4, 4);

            BlockPos nw = helper.absolutePos(new BlockPos(4, 2, 4));
            BlockState nwState = level.getBlockState(nw);
            nwState.getBlock().playerWillDestroy(level, nw, nwState, player);
            assertAreaAir(4, 4);
            helper.assertTrue(countGroundItems(ModItems.STRANGE_CARROT.get()) == 4,
                    "Breaking any cell of a Fruit King should drop four Strange Carrots");
            helper.assertTrue(countGroundItems(ModItems.BOUNTIFUL_CARROT.get()) == 4,
                    "Breaking any cell of a Fruit King should drop four Bountiful Carrots");
            helper.assertTrue(countGroundItems(ModItems.DREAM_CARROT_KING.get()) == 1,
                    "Breaking a Fruit King should also drop one Dream Carrot King");
            discardGroundItems();
        }

        // ------------------------------------------------------------------
        // Root Shovel and whole-plant placement
        // ------------------------------------------------------------------

        // Run block handling and the empty-hand fallback as well as the item itself.
        private InteractionResult rightClick(FakePlayer player, BlockPos pos) {
            return player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit(pos));
        }

        private void testRootShovelSingleAndKing() {
            BlockPos center = helper.absolutePos(new BlockPos(4, 2, 4));
            FakePlayer player = freshPlayer();
            ItemStack shovel = new ItemStack(ModItems.ROOT_SHOVEL.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, shovel);
            discardGroundItems();

            int uses = 0;
            for (var plant : List.of(ModBlocks.STRANGE_CARROT_PLANT.get(), ModBlocks.BOUNTIFUL_CARROT_PLANT.get())) {
                placeVariant(4, 4, plant);
                helper.assertTrue(rightClick(player, center).consumesAction(), "Root Shovel should collect " + plant);
                helper.assertTrue(level.getBlockState(center).isAir(), "Single plant should be removed");
                helper.assertTrue(countGroundItems(plant.family().produce(plant.kind()).get()) == 0, "Uprooting must not drop fruit");
                helper.assertTrue(countPlayerItem(player, plant.asItem()) == 1, "Expected one whole plant for " + plant);
                helper.assertTrue(shovel.getDamageValue() == ++uses, "Each single plant should cost one durability");
            }

            setOdds(0.0D, 0.0D, 0.0D, 0.0D, 1.0D, 0.0D);
            for (int cell = 0; cell < 4; cell++) {
                clearPlot();
                grow(buildKingStand(4, 4));
                assertKingLayout(4, 4);
                discardGroundItems();
                BlockPos click = center.offset(cell % 2, 0, cell / 2);
                helper.assertTrue(rightClick(player, click).consumesAction(), "Should collect king from cell " + cell);
                assertAreaAir(4, 4);
                helper.assertTrue(countPlayerItem(player, ModItems.KING_CARROT_PLANT.get()) == cell + 1,
                        "Each king should yield one whole plant");
                helper.assertTrue(shovel.getDamageValue() == ++uses, "Each king should cost one durability");
                helper.assertTrue(countGroundItems(ModItems.STRANGE_CARROT.get()) == 0
                                && countGroundItems(ModItems.BOUNTIFUL_CARROT.get()) == 0
                                && countGroundItems(ModItems.DREAM_CARROT_KING.get()) == 0,
                        "Uprooting a king must not also drop fruit");
            }
        }

        private void testKingPlantItemPlacesAllFourCells() {
            clearPlot();
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    helper.setBlock(7 + dx, 1, 4 + dz, Blocks.FARMLAND.defaultBlockState());
                }
            }

            FakePlayer player = freshPlayer();
            ItemStack placedStack = new ItemStack(ModItems.KING_CARROT_PLANT.get(), 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, placedStack);
            BlockPos farmland = helper.absolutePos(new BlockPos(7, 1, 4));

            var corner = farmland.offset(1, 1, 1);
            level.setBlock(corner, Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
            var attempt = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                    Vec3.atCenterOf(farmland), Direction.UP, farmland, false));
            helper.assertTrue(ModItems.KING_CARROT_PLANT.get().useOn(attempt) == InteractionResult.FAIL
                            && placedStack.getCount() == 2 && level.getBlockState(farmland.above()).isAir()
                            && level.getBlockState(corner).is(Blocks.STONE),
                    "An obstruction on the last cell must prevent the entire placement");
            level.setBlock(corner, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

            InteractionResult result = ModItems.KING_CARROT_PLANT.get().useOn(
                    new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                            Vec3.atCenterOf(farmland), Direction.UP, farmland, false)));

            helper.assertTrue(result.consumesAction(), "The King plant item should be placeable on a clear 2x2 plot");
            assertKingLayout(7, 4);
            helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getCount() == 1,
                    "Placing one Fruit King should consume exactly one item from a stack of two");
        }

        // ------------------------------------------------------------------
        // Food data, real consumption, and recipe loading
        // ------------------------------------------------------------------

        // ------------------------------------------------------------------
        // Fruitful Land
        // ------------------------------------------------------------------

        private void testFruitfulLandGrowthAndBonuses() {
            // Its own random tick advances a crop directly above by exactly one stage.
            helper.setBlock(4, 1, 4, ModBlocks.FRUITFUL_LAND.get());
            helper.setBlock(4, 2, 4, Blocks.WHEAT.defaultBlockState());
            BlockPos land = helper.absolutePos(new BlockPos(4, 1, 4));
            BlockState landState = level.getBlockState(land);
            helper.assertTrue(landState.is(BlockTags.SUPPORTS_CROPS) && landState.is(BlockTags.GROWS_CROPS),
                    "Fruitful Land must be in both supports_crops and grows_crops vanilla block tags");
            helper.assertTrue(landState.isRandomlyTicking(),
                    "Fruitful Land must be randomly ticking to grant its extra growth tick");
            helper.assertTrue(landState.getBlock().isFertile(landState, level, land),
                    "Fruitful Land should always report itself as fertile for the crop growth-speed scan");
            landState.randomTick(level, land, level.getRandom());
            BlockState advanced = level.getBlockState(land.above());
            helper.assertTrue(advanced.getBlock() == Blocks.WHEAT && advanced.getValue(CropBlock.AGE) == 1,
                    "A Fruitful Land random tick should advance the crop above by one growth stage, got " + advanced);

            // It is a normal full block and its block-drop path returns itself.
            discardGroundItems();
            Block.dropResources(landState, level, land, null, freshPlayer(), ItemStack.EMPTY);
            helper.assertTrue(countGroundItems(ModItems.FRUITFUL_LAND.get()) == 1,
                    "A Fruitful Land block should drop exactly one of itself");
            discardGroundItems();

            // Fruitful Land adds +4 percentage points to the Strange roll.
            clearPlot();
            setOdds(0.96D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
            BountyConfig.FRUITFUL_LAND_STRANGE_BONUS.set(0.04D);
            BountyConfig.FRUITFUL_LAND_BOUNTIFUL_BONUS.set(0.0D);
            helper.setBlock(6, 1, 4, ModBlocks.FRUITFUL_LAND.get());
            BlockPos center = helper.absolutePos(new BlockPos(6, 2, 4));
            helper.setBlock(6, 2, 4, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 6));
            grow(center);
            helper.assertTrue(level.getBlockState(center).is(ModBlocks.STRANGE_WHEAT_PLANT.get()),
                    "A crop on Fruitful Land should receive the configured Strange bonus (+4 points here)");

            // ... and adds +4 percentage points to the Bountiful roll.
            clearPlot();
            setOdds(0.0D, 0.0D, 0.96D, 0.0D, 0.0D, 0.0D);
            BountyConfig.FRUITFUL_LAND_STRANGE_BONUS.set(0.0D);
            BountyConfig.FRUITFUL_LAND_BOUNTIFUL_BONUS.set(0.04D);
            helper.setBlock(6, 1, 4, ModBlocks.FRUITFUL_LAND.get());
            center = helper.absolutePos(new BlockPos(6, 2, 4));
            helper.setBlock(6, 2, 4, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 6));
            grow(center);
            helper.assertTrue(level.getBlockState(center).is(ModBlocks.BOUNTIFUL_WHEAT_PLANT.get()),
                    "A crop on Fruitful Land should receive the configured Bountiful bonus (+4 points here)");
        }

        // ------------------------------------------------------------------
        // Fruit King charms and custom enchantments
        // ------------------------------------------------------------------

        private void testCharmToggleAndInventoryUse() {
            FakePlayer player = freshPlayer();
            ItemStack charm = new ItemStack(ModItems.CARROT_CHARM.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, charm);
            helper.assertTrue(!FruitKingCharmItem.isActive(charm), "A new charm should start inactive");
            InteractionResult onResult = ModItems.CARROT_CHARM.get().use(level, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(onResult.consumesAction() && FruitKingCharmItem.isActive(charm),
                    "Right-clicking should toggle a charm active");
            helper.assertTrue(player.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty(),
                    "Toggling must not auto-equip the charm to the offhand");
            helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(ModItems.CARROT_CHARM.get()),
                    "Toggling should keep the charm in hand");

            // Active charm placed in a regular inventory slot and not held: it still works.
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(5, charm);
            helper.assertTrue(CharmRuntime.refresh(player) == 1,
                    "One active charm in a normal inventory slot should be refreshed");
            helper.assertTrue(hasEffect(player, MobEffects.HASTE, 0), "Carrot charm should grant Haste I");
            helper.assertTrue(player.getEffect(MobEffects.NIGHT_VISION) != null, "Carrot charm should grant Night Vision");
            helper.assertTrue(player.getEffect(MobEffects.NIGHT_VISION).getAmplifier() == 0, "Night Vision should be level I");
            helper.assertTrue(!player.getEffect(MobEffects.NIGHT_VISION).endsWithin(200 + 20),
                    "Night vision must stay above the flashing threshold through the next pulse");
            helper.assertTrue(hasEffect(player, MobEffects.JUMP_BOOST, 0), "Carrot charm should grant Jump Boost I");

            var duplicate = new ItemStack(ModItems.CARROT_CHARM.get());
            FruitKingCharmItem.setActive(duplicate, true);
            player.setItemSlot(EquipmentSlot.OFFHAND, duplicate);
            helper.assertTrue(CharmRuntime.refresh(player) == 1 && !FruitKingCharmItem.isActive(duplicate),
                    "Duplicate carried charms should not both drain");
            duplicate.getItem().use(level, player, InteractionHand.OFF_HAND);
            helper.assertTrue(FruitKingCharmItem.isActive(duplicate) && !FruitKingCharmItem.isActive(charm),
                    "Explicit activation should replace the old charm");
            player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            FruitKingCharmItem.setActive(charm, true);

            int before = charm.getDamageValue();
            helper.assertTrue(CharmRuntime.drain(player) == 1, "drain() should find the active inventory charm");
            helper.assertTrue(charm.getDamageValue() == before + 1,
                    "An unenchanted charm should lose exactly 1 durability per timed drain");
            player.removeAllEffects();

            // A second right-click switches the same charm off.
            player.getInventory().setItem(5, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND, charm);
            InteractionResult offResult = ModItems.CARROT_CHARM.get().use(level, player, InteractionHand.MAIN_HAND);
            helper.assertTrue(offResult.consumesAction() && !FruitKingCharmItem.isActive(charm),
                    "A second right-click should switch the charm off");
            int offDamage = charm.getDamageValue();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setItem(5, charm);
            helper.assertTrue(CharmRuntime.refresh(player) == 0, "An inactive charm should not be refreshed");
            helper.assertTrue(player.getEffect(MobEffects.HASTE) == null, "An inactive charm should not grant effects");
            helper.assertTrue(CharmRuntime.drain(player) == 0 && charm.getDamageValue() == offDamage,
                    "An inactive charm should not lose durability");

            // Unbreaking and Mending are valid and storable on the charm.
            var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var unbreaking = enchantments.getOrThrow(Enchantments.UNBREAKING);
            var mending = enchantments.getOrThrow(Enchantments.MENDING);
            ItemStack charmStack = new ItemStack(ModItems.CARROT_CHARM.get());
            helper.assertTrue(unbreaking.value().canEnchant(charmStack),
                    "Fruit King charms should be in the durability enchantment tag and accept Unbreaking");
            helper.assertTrue(mending.value().canEnchant(charmStack),
                    "Fruit King charms should accept Mending");
            EnchantmentHelper.updateEnchantments(charmStack, mutable -> {
                mutable.set(unbreaking, 3);
                mutable.set(mending, 1);
            });
            helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(unbreaking, charmStack) == 3
                            && EnchantmentHelper.getItemEnchantmentLevel(mending, charmStack) == 1,
                    "Unbreaking III and Mending I should be storable on the charm's item components");

            // The four data-driven enchantments exist, cap at III and target the right equipment.
            var bulwark = enchantments.getOrThrow(ModEnchantments.SWEETROOT_BULWARK);
            var starch = enchantments.getOrThrow(ModEnchantments.STARCH_STRIKE);
            var crimson = enchantments.getOrThrow(ModEnchantments.CRIMSON_DRAW);
            var harvest = enchantments.getOrThrow(ModEnchantments.GOLDEN_HARVEST);
            helper.assertTrue(bulwark.value().getMaxLevel() == 3 && starch.value().getMaxLevel() == 3
                            && crimson.value().getMaxLevel() == 3 && harvest.value().getMaxLevel() == 3,
                    "All four custom enchantments should have max level III");
            helper.assertTrue(bulwark.value().canEnchant(new ItemStack(Items.DIAMOND_CHESTPLATE))
                            && !bulwark.value().canEnchant(new ItemStack(Items.DIAMOND_SWORD)),
                    "Sweetroot Bulwark should target armor only");
            helper.assertTrue(starch.value().canEnchant(new ItemStack(Items.DIAMOND_SWORD))
                            && !starch.value().canEnchant(new ItemStack(Items.DIAMOND_CHESTPLATE)),
                    "Starch Strike should target swords only");
            helper.assertTrue(crimson.value().canEnchant(new ItemStack(Items.BOW))
                            && !crimson.value().canEnchant(new ItemStack(Items.DIAMOND_SWORD)),
                    "Crimson Draw should target bows only");
            helper.assertTrue(harvest.value().canEnchant(new ItemStack(Items.DIAMOND_PICKAXE))
                            && !harvest.value().canEnchant(new ItemStack(Items.DIAMOND_AXE)),
                    "Golden Harvest should target pickaxes only");

            player.removeAllEffects();
            player.getInventory().clearContent();

            // Use an over-levelled test pick to force the random roll to succeed.
            var pick = new ItemStack(Items.DIAMOND_PICKAXE);
            EnchantmentHelper.updateEnchantments(pick, mutable -> mutable.set(harvest, 20));
            var drops = new ArrayList<ItemEntity>();
            drops.add(new ItemEntity(level, 0, 0, 0, new ItemStack(Items.DIAMOND)));
            var mining = new BlockDropsEvent(level, BlockPos.ZERO, Blocks.DIAMOND_ORE.defaultBlockState(),
                    null, drops, player, pick);
            HarvestEvents.onDrops(mining);
            helper.assertTrue(drops.size() == 2 && List.of(Items.CARROT, Items.POTATO, Items.BEETROOT, Items.WHEAT)
                    .contains(drops.get(1).getItem().getItem()), "Mining should add one crop");
            EnchantmentHelper.updateEnchantments(pick, mutable -> mutable.set(enchantments.getOrThrow(Enchantments.SILK_TOUCH), 1));
            HarvestEvents.onDrops(mining);
            helper.assertTrue(drops.size() == 2, "Silk Touch must prevent extra crops");

            // Inventory Mending: spending XP through XpChange repairs an active charm.
            ItemStack mendingCharm = new ItemStack(ModItems.POTATO_CHARM.get());
            FruitKingCharmItem.setActive(mendingCharm, true);
            EnchantmentHelper.updateEnchantments(mendingCharm, mutable -> mutable.set(mending, 1));
            mendingCharm.setDamageValue(30);
            player.getInventory().setItem(6, mendingCharm);
            player.giveExperiencePoints(10);
            helper.assertTrue(mendingCharm.getDamageValue() == 10,
                    "Mending should spend 10 XP to repair 20 durability on an active inventory charm");
        }

        private void testEnchantmentTooltips() {
            var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var lines = new ArrayList<Component>();
            var display = TooltipDisplay.DEFAULT;
            for (var key : ModEnchantments.ALL) {
                var enchantment = registry.getOrThrow(key);
                for (int rank = 1; rank <= 3; rank++) {
                    ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
                    book.enchant(enchantment, rank);
                    lines.clear();
                    EnchantmentInfo.append(book, display, lines, false, false);
                    helper.assertTrue(lines.size() == 2, "Expected description and Shift hint for " + key);
                    var summary = (TranslatableContents) lines.getFirst().getContents();
                    helper.assertTrue(summary.getKey().equals("enchantment.bountyharvest." + key.identifier().getPath() + ".desc"),
                            "Book summary should use the shared description key");
                    lines.clear();
                    EnchantmentInfo.append(book, display, lines, false, true);
                    helper.assertTrue(lines.size() == 1 && ((TranslatableContents) lines.getFirst().getContents())
                            .getKey().endsWith(".shift"), "External summaries should leave only the Shift hint");
                    lines.clear();
                    EnchantmentInfo.append(book, display, lines, true, true);
                    helper.assertTrue(lines.size() == (key == ModEnchantments.CRIMSON_DRAW ? 3 : 2),
                            "External summaries must keep only the level details for " + key);
                    String expected;
                    if (key == ModEnchantments.STARCH_STRIKE || key == ModEnchantments.CRIMSON_DRAW) {
                        var add = (AddValue) enchantment.value().getEffects(EnchantmentEffectComponents.DAMAGE).getFirst().effect();
                        expected = EnchantmentInfo.number(add.value().calculate(rank));
                    } else if (key == ModEnchantments.GOLDEN_HARVEST) {
                        expected = EnchantmentInfo.percent(BountyConfig.harvestChance(rank));
                    } else {
                        expected = EnchantmentInfo.number(BALANCE.SHIELD_HEARTS_PER_LEVEL.get() * rank);
                    }
                    var detail = (TranslatableContents) lines.getFirst().getContents();
                    helper.assertTrue(expected.equals(detail.getArgs()[0]), "Wrong tooltip value for " + key + " " + rank);
                    lines.clear();
                    EnchantmentInfo.append(book, display.withHidden(DataComponents.STORED_ENCHANTMENTS, true),
                            lines, true, false);
                    helper.assertTrue(lines.isEmpty(), "Hidden enchantments must stay hidden");
                }
            }
            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            sword.enchant(registry.getOrThrow(ModEnchantments.STARCH_STRIKE), 3);
            EnchantmentInfo.append(sword, display, lines, false, false);
            helper.assertTrue(lines.isEmpty(), "Equipment details must require Shift");
            EnchantmentInfo.append(sword, display, lines, true, false);
            helper.assertTrue(lines.size() == 2, "Shift must show damage and healing");
            ItemStack mixed = new ItemStack(Items.ENCHANTED_BOOK);
            mixed.enchant(registry.getOrThrow(Enchantments.MENDING), 1);
            lines.clear();
            EnchantmentInfo.append(mixed, display, lines, true, false);
            helper.assertTrue(lines.isEmpty(), "Do not annotate vanilla enchantments");
            mixed.enchant(registry.getOrThrow(ModEnchantments.GOLDEN_HARVEST), 1);
            mixed.enchant(registry.getOrThrow(ModEnchantments.CRIMSON_DRAW), 2);
            EnchantmentInfo.append(mixed, display, lines, false, false);
            helper.assertTrue(lines.size() == 5, "Mixed book needs two labeled summaries and one hint");
        }

        private void testSwordAndBowEffects() {
            FakePlayer player = freshPlayer();
            var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var starch = enchantments.getOrThrow(ModEnchantments.STARCH_STRIKE);

            var swordBonus = (AddValue) starch.value().getEffects(EnchantmentEffectComponents.DAMAGE).getFirst().effect();
            var bowBonus = (AddValue) enchantments.getOrThrow(ModEnchantments.CRIMSON_DRAW).value()
                    .getEffects(EnchantmentEffectComponents.DAMAGE).getFirst().effect();
            helper.assertTrue(Math.abs(swordBonus.value().calculate(3) - 1.75 * BALANCE.SWORD_DAMAGE_MULTIPLIER.get()) < 1e-5
                            && Math.abs(bowBonus.value().calculate(3) - 1.5 * BALANCE.BOW_DAMAGE_MULTIPLIER.get()) < 1e-5,
                    "Configured weapon damage must be loaded in the enchantment registry");

            // Starch Strike III: 16% of the actual health damage is healed back.
            player.setHealth(6.0F);
            ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
            EnchantmentHelper.updateEnchantments(sword, mutable -> mutable.set(starch, 3));
            player.setItemInHand(InteractionHand.MAIN_HAND, sword);
            float healed = HarvestEvents.applyStarchLifesteal(player, 10.0F);
            helper.assertTrue(Math.abs(healed - 1.6F) < 0.001F,
                    "Starch Strike III should heal 16% of 10 health damage: " + healed);
            helper.assertTrue(Math.abs(player.getHealth() - 7.6F) < 0.001F,
                    "Lifesteal should increase player health from 6 to 7.6, got " + player.getHealth());

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
            helper.assertTrue(HarvestEvents.applyStarchLifesteal(player, 10.0F) == 0.0F,
                    "A sword without Starch Strike should not heal");

            // Crimson Draw stacks: each hit adds one stack, capped by bow level + 1.
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
            double baseSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            int stacks = 0;
            for (int i = 0; i < 5; i++) {
                stacks = HarvestEvents.addCrimsonStack(player, 3);
            }
            helper.assertTrue(stacks == 4, "Crimson Draw III should cap Crimson Rush at four stacks");
            MobEffectInstance rush = player.getEffect(ModMobEffects.CRIMSON_RUSH);
            helper.assertTrue(rush != null && rush.getAmplifier() == 3
                            && rush.getDuration() == 160,
                    "Four Crimson Rush stacks should be amplifier III with an eight-second duration");
            double expectedSpeed = baseSpeed * (1.0D + 0.03D * 4);
            helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - expectedSpeed) < 1e-6D,
                    "Four Crimson Rush stacks should add 12% movement speed");

            ArrowLooseEvent loose = new ArrowLooseEvent(player, new ItemStack(Items.BOW), level, 4);
            NeoForge.EVENT_BUS.post(loose);
            helper.assertTrue(loose.getCharge() == 20,
                    "Four Crimson Rush stacks should add 16 virtual charge ticks to a 4-tick draw, got " + loose.getCharge());

            player.removeAllEffects();
            int lowStacks = 0;
            for (int i = 0; i < 5; i++) {
                lowStacks = HarvestEvents.addCrimsonStack(player, 1);
            }
            helper.assertTrue(lowStacks == 2, "Crimson Draw I should cap Crimson Rush at two stacks");
            player.removeAllEffects();
        }

        private void testBulwarkShield() {
            FakePlayer player = freshPlayer();
            List<EquipmentSlot> armorSlots = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET);
            List<Item> armorItems = List.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE,
                    Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
            for (EquipmentSlot slot : armorSlots) {
                player.setItemSlot(slot, ItemStack.EMPTY);
            }
            var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var bulwark = enchantments.getOrThrow(ModEnchantments.SWEETROOT_BULWARK);

            // One armor piece at level I: 0.5 heart (1 absorption point), fixed 30s.
            ItemStack helmet = new ItemStack(Items.DIAMOND_HELMET);
            EnchantmentHelper.updateEnchantments(helmet, mutable -> mutable.set(bulwark, 1));
            player.setItemSlot(EquipmentSlot.HEAD, helmet);
            HarvestEvents.grantShield(player);
            MobEffectInstance ward = player.getEffect(ModMobEffects.SWEETROOT_WARD);
            helper.assertTrue(ward != null && ward.getAmplifier() == 0
                            && ward.getDuration() == 600,
                    "One level of Sweetroot Bulwark should give a 30-second shield");
            helper.assertTrue(Math.abs(player.getAbsorptionAmount() - 1.0F) < 0.001F,
                    "Level I should give 0.5 heart (1 absorption point), got " + player.getAbsorptionAmount());

            player.setAbsorptionAmount(0.25F);
            HarvestEvents.grantShield(player);
            helper.assertTrue(Math.abs(player.getAbsorptionAmount() - 1.0F) < 0.001F,
                    "The 30-second refresh should refill the shield");
            helper.assertTrue(player.getEffect(ModMobEffects.SWEETROOT_WARD).getDuration()
                            == 600,
                    "Refreshing should keep the duration fixed at 30 seconds");

            // Mixed levels add: helmet I + chest III = 4 levels => 2 hearts, still 30s.
            ItemStack chest = new ItemStack(Items.DIAMOND_CHESTPLATE);
            EnchantmentHelper.updateEnchantments(chest, mutable -> mutable.set(bulwark, 3));
            player.setItemSlot(EquipmentSlot.CHEST, chest);
            HarvestEvents.grantShield(player);
            helper.assertTrue(player.getEffect(ModMobEffects.SWEETROOT_WARD).getAmplifier() == 3
                            && Math.abs(player.getAbsorptionAmount() - 4.0F) < 0.001F
                            && player.getEffect(ModMobEffects.SWEETROOT_WARD).getDuration()
                            == 600,
                    "Mixed armor levels should add up to 2 hearts with the same 30-second duration");

            // Four level III pieces = 12 levels => 6 hearts, still a 30-second effect.
            for (int i = 0; i < armorItems.size(); i++) {
                ItemStack armor = new ItemStack(armorItems.get(i));
                EnchantmentHelper.updateEnchantments(armor, mutable -> mutable.set(bulwark, 3));
                player.setItemSlot(armorSlots.get(i), armor);
            }
            HarvestEvents.grantShield(player);
            ward = player.getEffect(ModMobEffects.SWEETROOT_WARD);
            helper.assertTrue(ward != null && ward.getAmplifier() == 11
                            && ward.getDuration() == 600
                            && Math.abs(player.getAbsorptionAmount() - 12.0F) < 0.001F,
                    "Four Bulwark III pieces should give 12 levels = 6 hearts for 30 seconds");

            for (EquipmentSlot slot : armorSlots) {
                player.setItemSlot(slot, ItemStack.EMPTY);
            }
            HarvestEvents.grantShield(player);
            helper.assertTrue(player.getEffect(ModMobEffects.SWEETROOT_WARD) == null
                            && player.getAbsorptionAmount() == 0.0F,
                    "Removing all armor and refreshing should remove the shield and ward");
        }

        private void testGuideBookUnlocksPages() {
            FakePlayer player = freshPlayer();
            ItemStack guide = new ItemStack(ModItems.GUIDE_BOOK.get());
            player.getInventory().setItem(8, guide);
            helper.assertTrue(GuideKnowledge.recordedMask(guide) == 0, "A fresh handbook records no crops");

            WrittenBookContent empty = GuidePages.create(0, "zh_cn", level.registryAccess());
            helper.assertTrue(empty.getPages(true).size() == 3,
                    "An empty handbook contains the intro and two general pages");
            String emptyText = pagesText(empty);
            helper.assertTrue(!emptyText.contains("胡萝卜 · 作用"), "Locked crops should not have crop pages yet");

            player.getInventory().setItem(0, new ItemStack(Items.CARROT));
            player.getInventory().setItem(1, new ItemStack(Items.BEETROOT));
            helper.assertTrue(GuideKnowledge.discover(player, guide),
                    "Obtaining carrot and beetroot should change the handbook record");
            int mask = GuideKnowledge.recordedMask(guide);
            helper.assertTrue((mask & GuideKnowledge.bit(CropFamily.CARROT)) != 0
                            && (mask & GuideKnowledge.bit(CropFamily.BEETROOT)) != 0,
                    "Carrot and beetroot pages should unlock from their harvested produce");
            helper.assertTrue((mask & GuideKnowledge.bit(CropFamily.POTATO)) == 0
                            && (mask & GuideKnowledge.bit(CropFamily.WHEAT)) == 0,
                    "Crops not yet obtained must remain locked");
            helper.assertTrue(!GuideKnowledge.discover(player, guide),
                    "Discovering the same crops again should not change the record");

            WrittenBookContent twoCrops = GuidePages.create(mask, "zh_cn", level.registryAccess());
            helper.assertTrue(twoCrops.getPages(true).size() == 13,
                    "Two recorded crops add ten crop pages to the three general pages");
            String twoCropsText = pagesText(twoCrops);
            helper.assertTrue(twoCropsText.contains("胡萝卜 · 作用")
                            && twoCropsText.contains("甜菜根 · 专属附魔")
                            && twoCropsText.contains("附魔书"),
                    "Unlocked crop pages should contain effects and crafting information");
            helper.assertTrue(!twoCropsText.contains("土豆 · 作用") && !twoCropsText.contains("小麦 · 作用"),
                    "Unrecorded crops must not appear in the generated pages");

            player.getInventory().setItem(2, new ItemStack(Items.POTATO));
            helper.assertTrue(GuideKnowledge.discover(player, guide), "Potato should unlock its five pages");
            WrittenBookContent threeCrops = GuidePages.create(GuideKnowledge.recordedMask(guide), "zh_cn", level.registryAccess());
            helper.assertTrue(threeCrops.getPages(true).size() == 18,
                    "Three recorded crops should generate eighteen pages");
            String englishText = pagesText(GuidePages.create(GuideKnowledge.recordedMask(guide), "en_us", level.registryAccess()));
            helper.assertTrue(englishText.contains("Potato · Effects") && englishText.contains("Carrot · Charm"),
                    "English-language players should receive the English page text");
            helper.assertTrue(!englishText.contains("土豆 · 作用"), "English pages should not mix in Chinese page text");

            player.getInventory().setItem(3, new ItemStack(ModItems.DREAM_WHEAT_KING.get()));
            helper.assertTrue(GuideKnowledge.discover(player, guide),
                    "Obtaining a modded crop product such as a Dream Fruit King should unlock that crop");
            helper.assertTrue((GuideKnowledge.recordedMask(guide) & GuideKnowledge.bit(CropFamily.WHEAT)) != 0,
                    "The wheat page should be recorded from a Dream Wheat King");
            WrittenBookContent allCrops = GuidePages.create(GuideKnowledge.recordedMask(guide), "zh_cn", level.registryAccess());
            helper.assertTrue(allCrops.getPages(true).size() == 23
                            && pagesText(allCrops).contains("小麦 · 专属附魔"),
                    "All four recorded crops should generate 23 pages, including the wheat enchantment page");
        }

        private String pagesText(WrittenBookContent content) {
            StringBuilder builder = new StringBuilder();
            for (Component page : content.getPages(true)) {
                builder.append(page.getString()).append('\n');
            }
            return builder.toString();
        }

        private boolean hasEffect(FakePlayer player, Holder<MobEffect> effect, int amplifier) {
            MobEffectInstance instance = player.getEffect(effect);
            return instance != null && instance.getAmplifier() == amplifier && instance.getDuration() > 0;
        }

        private ItemStack craft(int width, Item... items) {
            var stacks = java.util.Arrays.stream(items).map(ItemStack::new).toList();
            var grid = CraftingInput.of(width, items.length / width, stacks);
            return level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                    .map(holder -> holder.value().assemble(grid)).orElse(ItemStack.EMPTY);
        }

        private void testRuntimeBalance() {
            FakePlayer player = freshPlayer();
            ItemStack meal = new ItemStack(ModItems.STRANGE_CARROT.get(), 2);
            ItemStack charm = new ItemStack(ModItems.CARROT_CHARM.get());
            try {
                BALANCE.MAX_DURABILITY.set(100);
                BALANCE.LOW_DURABILITY_PERCENT.set(15);
                BALANCE.MAX_ACTIVE_CHARMS.set(1);
                BALANCE.EFFECT_SECONDS.set(7);
                BALANCE.REFRESH_SECONDS.set(60);
                FruitKingCharmItem.setActive(charm, true);
                player.getInventory().setItem(5, charm);
                helper.assertTrue(charm.getMaxDamage() == 100 && FruitKingCharmItem.warningThreshold(charm) == 15,
                        "Existing charms should read configured capacity and warning threshold");
                helper.assertTrue(!CharmRuntime.prepareActivation(player, new ItemStack(ModItems.WHEAT_CHARM.get()))
                                && FruitKingCharmItem.isActive(charm), "A full charm limit must preserve the active charm");
                BALANCE.ALLOW_STACK_SAME_CHARM.set(true);
                BALANCE.MAX_ACTIVE_CHARMS.set(2);
                player.getInventory().setItem(6, charm.copy());
                helper.assertTrue(CharmRuntime.refresh(player) == 2 && player.getEffect(MobEffects.HASTE).getDuration() == 140,
                        "Duplicate policy and charm duration should be configurable");
                helper.assertTrue(!player.getEffect(MobEffects.NIGHT_VISION).endsWithin(200 + 60 * 20),
                        "Night vision should remain stable at the longest refresh interval");
                BALANCE.EFFECT_SECONDS.set(90);
                CharmRuntime.refresh(player);
                helper.assertTrue(player.getEffect(MobEffects.NIGHT_VISION).getDuration() == 90 * 20,
                        "A longer configured duration should be preserved");
                player.removeAllEffects();

                BALANCE.NUTRITION_MULTIPLIER.set(0.5);
                BALANCE.SATURATION_MULTIPLIER.set(0.5);
                BALANCE.DURATION_MULTIPLIER.set(2.0);
                BALANCE.EFFECT_LEVEL_OFFSET.set(1);
                player.getFoodData().setFoodLevel(5);
                player.getFoodData().setSaturation(0);
                meal.finishUsingItem(level, player);
                var haste = player.getEffect(MobEffects.HASTE);
                helper.assertTrue(player.getFoodData().getFoodLevel() == 7
                                && Math.abs(player.getFoodData().getSaturationLevel() - 1.6F) < 0.001F
                                && haste != null && haste.getDuration() == 480 && haste.getAmplifier() == 1
                                && meal.getCount() == 1 && meal.isComponentsPatchEmpty(),
                        "Food modifiers must affect consumption without changing leftover components");
                player.removeAllEffects();
                BALANCE.DURATION_MULTIPLIER.set(0.0);
                meal.finishUsingItem(level, player);
                helper.assertTrue(player.getEffect(MobEffects.HASTE) == null, "Zero duration disables food effects");

                BALANCE.SHIELD_HEARTS_PER_LEVEL.set(1.25);
                BALANCE.SHIELD_DURATION_SECONDS.set(12);
                var armor = new ItemStack(Items.IRON_HELMET);
                var ward = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(ModEnchantments.SWEETROOT_BULWARK);
                EnchantmentHelper.updateEnchantments(armor, mutable -> mutable.set(ward, 2));
                player.setItemSlot(EquipmentSlot.HEAD, armor);
                HarvestEvents.grantShield(player);
                helper.assertTrue(player.getAbsorptionAmount() == 5
                                && player.getEffect(ModMobEffects.SWEETROOT_WARD).getDuration() == 240,
                        "Configured shield strength and duration must apply");
                BALANCE.RUSH_MAX_STACKS.set(1);
                BALANCE.RUSH_SPEED_PER_STACK.set(0.1);
                BALANCE.RUSH_CHARGE_TICKS.set(2);
                double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
                HarvestEvents.addCrimsonStack(player, 3);
                HarvestEvents.addCrimsonStack(player, 3);
                var shot = new ArrowLooseEvent(player, new ItemStack(Items.BOW), level, 3);
                HarvestEvents.onArrowLoose(shot);
                helper.assertTrue(shot.getCharge() == 5 && Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED)
                        - speed * 1.1) < 1e-6, "Configured stack cap, speed and charge must apply");
                BALANCE.MAX_LIFESTEAL.set(0.07);
                BALANCE.HARVEST_CHANCE_PER_LEVEL.set(0.5);
                testEnchantmentTooltips();
                String book = pagesText(GuidePages.create(GuideKnowledge.ALL_MASK, "zh_cn", level.registryAccess()));
                helper.assertTrue(book.contains("7%/7%/7%") && book.contains("50%/100%/100%")
                                && book.contains("1.25") && !book.contains("{"),
                        "Guide pages should reflect effective capped values");
            } finally {
                player.removeAllEffects();
                player.getInventory().clearContent();
                player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            }
        }

        private void testAnimalFeeding() {
            for (var crop : CropFamily.values()) {
                Item original = crop == CropFamily.WHEAT ? Items.WHEAT : crop.vanillaSeed();
                if (crop == CropFamily.BEETROOT) original = Items.BEETROOT;
                checkFeedTags(original, crop.produce(VariantKind.STRANGE).get(), crop.produce(VariantKind.BOUNTIFUL).get());
            }
            checkFeedTags(Items.GOLDEN_CARROT, ModItems.STRANGE_GOLDEN_CARROT.get(), ModItems.BOUNTIFUL_GOLDEN_CARROT.get());

            FakePlayer player = freshPlayer();
            var pos = new BlockPos(4, 2, 4);
            for (var type : List.of(EntityTypes.HORSE, EntityTypes.DONKEY, EntityTypes.MULE,
                    EntityTypes.LLAMA, EntityTypes.TRADER_LLAMA)) {
                AbstractHorse animal = helper.spawn(type, pos);
                try {
                    animal.setTamed(true);
                    animal.setAge(0);
                    boolean llama = type == EntityTypes.LLAMA || type == EntityTypes.TRADER_LLAMA;
                    for (Item wheat : List.of(Items.WHEAT, ModItems.STRANGE_WHEAT.get(), ModItems.BOUNTIFUL_WHEAT.get())) {
                        checkFeed(player, animal, wheat, 2, false);
                    }
                    for (Item carrot : List.of(ModItems.STRANGE_CARROT.get(), ModItems.BOUNTIFUL_CARROT.get(),
                            ModItems.STRANGE_GOLDEN_CARROT.get(), ModItems.BOUNTIFUL_GOLDEN_CARROT.get())) {
                        boolean golden = carrot == ModItems.STRANGE_GOLDEN_CARROT.get()
                                || carrot == ModItems.BOUNTIFUL_GOLDEN_CARROT.get();
                        if (llama) {
                            helper.assertTrue(!animal.isFood(new ItemStack(carrot)), "Llamas must reject " + carrot);
                        } else {
                            checkFeed(player, animal, carrot, golden ? 4 : 3, golden);
                        }
                    }
                    animal.resetLove();
                    animal.setHealth(animal.getMaxHealth());
                    ItemStack wheat = new ItemStack(ModItems.BOUNTIFUL_WHEAT.get(), 2);
                    player.setItemInHand(InteractionHand.MAIN_HAND, wheat);
                    player.interactOn(animal, InteractionHand.MAIN_HAND, Vec3.ZERO);
                    helper.assertTrue(wheat.getCount() == 2, "Healthy tame adult should not waste wheat");
                    animal.setAge(-6000);
                    player.interactOn(animal, InteractionHand.MAIN_HAND, Vec3.ZERO);
                    helper.assertTrue(wheat.getCount() == 1 && animal.getAge() == -6000 + (llama ? 200 : 400),
                            "Wheat should accelerate growth for " + type);
                    helper.assertTrue(!animal.isFood(new ItemStack(ModItems.DREAM_CARROT_KING.get()))
                                    && !animal.isFood(new ItemStack(ModItems.STRANGE_CARROT_PLANT.get())),
                            "Whole plants and Dream Kings must not be animal feed");
                } finally {
                    animal.discard();
                }
            }
            var rabbit = helper.spawn(EntityTypes.RABBIT, pos);
            try {
                for (Item carrot : List.of(ModItems.STRANGE_GOLDEN_CARROT.get(), ModItems.BOUNTIFUL_GOLDEN_CARROT.get())) {
                    rabbit.setAge(0);
                    rabbit.resetLove();
                    var stack = new ItemStack(carrot, 2);
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    player.interactOn(rabbit, InteractionHand.MAIN_HAND, Vec3.ZERO);
                    helper.assertTrue(rabbit.isInLove() && stack.getCount() == 1, "Rabbit should accept " + carrot);
                }
            } finally {
                rabbit.discard();
            }
        }

        private void checkFeedTags(Item original, Item... variants) {
            var base = new ItemStack(original);
            for (Item variant : variants) {
                var stack = new ItemStack(variant);
                for (var tag : List.of(ItemTags.PIG_FOOD, ItemTags.RABBIT_FOOD, ItemTags.COW_FOOD, ItemTags.SHEEP_FOOD,
                        ItemTags.GOAT_FOOD, ItemTags.HORSE_FOOD, ItemTags.HORSE_TEMPT_ITEMS, ItemTags.LLAMA_FOOD,
                        ItemTags.LLAMA_TEMPT_ITEMS)) {
                    helper.assertTrue(base.is(tag) == stack.is(tag), "Unexpected " + tag + " membership for " + variant);
                }
            }
        }

        private void checkFeed(FakePlayer player, AbstractHorse animal, Item item, int heal, boolean love) {
            animal.resetLove();
            animal.setHealth(2);
            var food = new ItemStack(item, 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, food);
            String context = animal.getType() + " eating " + item;
            helper.assertTrue(animal.isFood(food), "Food tag missing for " + context);
            var result = player.interactOn(animal, InteractionHand.MAIN_HAND, Vec3.ZERO);
            helper.assertTrue(result.consumesAction() && food.is(item) && food.getCount() == 1,
                    "Expected one item consumed for " + context);
            helper.assertTrue(animal.getHealth() == 2 + heal && animal.isInLove() == love,
                    "Unexpected healing or love state for " + context);
        }

        private void testCropCompatibility() {
            Item s = ModItems.STRANGE_WHEAT.get();
            Item b = ModItems.BOUNTIFUL_WHEAT.get();
            var wheat = List.of(Items.WHEAT, s, b);
            for (Item left : wheat) {
                for (Item center : wheat) {
                    for (Item right : wheat) {
                        Item expected = left == center && center == right && center != Items.WHEAT
                                ? (center == s ? ModItems.STRANGE_BREAD.get() : ModItems.BOUNTIFUL_BREAD.get())
                                : Items.BREAD;
                        helper.assertTrue(craft(3, left, center, right).is(expected), "Incorrect mixed bread");
                    }
                }
            }
            helper.assertTrue(craft(3, Items.WHEAT, Items.COCOA_BEANS, b).getCount() == 8, "Cookie yield");
            helper.assertTrue(craft(3, Items.WHEAT, s, b, s, s, b, s, b, b).is(Items.HAY_BLOCK), "Mixed hay");
            helper.assertTrue(craft(3, Items.MILK_BUCKET, Items.MILK_BUCKET, Items.MILK_BUCKET,
                    Items.SUGAR, Items.EGG, Items.SUGAR, Items.WHEAT, Items.WHEAT, s).is(Items.CAKE), "Mixed cake");
            helper.assertTrue(craft(3, ModItems.STRANGE_CARROT.get(), ModItems.BAKED_BOUNTIFUL_POTATO.get(),
                    Items.BOWL, Items.COOKED_RABBIT, Items.RED_MUSHROOM, Items.AIR).is(Items.RABBIT_STEW), "Mixed stew");
            helper.assertTrue(craft(3, ModItems.DREAM_WHEAT_KING.get(), s, b).isEmpty(), "Do not consume kings");
            helper.assertTrue(new ItemStack(s).has(DataComponents.COMPOSTABLE), "Wheat should compost");
            Item beet = ModItems.STRANGE_BEETROOT.get();
            for (boolean rich : List.of(false, true)) {
                var soup = craft(3, Items.BOWL, beet, beet, beet, beet, beet,
                        rich ? ModItems.BOUNTIFUL_BEETROOT.get() : Items.BEETROOT, Items.AIR, Items.AIR);
                helper.assertTrue(soup.is(Items.BEETROOT_SOUP) && soup.has(DataComponents.USE_REMAINDER),
                        "Soup must preserve vanilla bowl return");
                FakePlayer player = freshPlayer();
                player.setHealth(10);
                player.getFoodData().setFoodLevel(6);
                soup.get(DataComponents.CONSUMABLE).onConsume(level, player, soup);
                var effect = player.getEffect(MobEffects.REGENERATION);
                helper.assertTrue(effect != null && effect.getDuration() == (rich ? 800 : 80), "Soup regeneration");
            }
            boolean unbound = net.neoforged.fml.ModList.get().isLoaded("unbound");
            if (unbound) {
                checkReactorFeed(s, BALANCE.STRANGE_WHEAT_OXYGEN.get(), BALANCE.STRANGE_RATE.get());
                checkReactorFeed(b, BALANCE.BOUNTIFUL_WHEAT_OXYGEN.get(), BALANCE.BOUNTIFUL_RATE.get());
                for (Item root : List.of(ModItems.STRANGE_POTATO.get(), ModItems.STRANGE_CARROT.get(),
                        ModItems.STRANGE_BEETROOT.get())) {
                    checkReactorFeed(root, BALANCE.STRANGE_ROOTS_OXYGEN.get(), BALANCE.STRANGE_RATE.get());
                }
                for (Item root : List.of(ModItems.BOUNTIFUL_POTATO.get(), ModItems.BOUNTIFUL_CARROT.get(),
                        ModItems.BOUNTIFUL_BEETROOT.get())) {
                    checkReactorFeed(root, BALANCE.BOUNTIFUL_ROOTS_OXYGEN.get(), BALANCE.BOUNTIFUL_RATE.get());
                }
            }
            for (String feed : List.of("strange_roots", "bountiful_roots", "strange_wheat", "bountiful_wheat")) {
                var key = ResourceKey.create(Registries.RECIPE, id("compat/unbound/" + feed));
                helper.assertTrue(level.getServer().getRecipeManager().byKey(key).isPresent() == unbound,
                        "Unexpected Unbound recipe state for " + feed);
            }
        }

        // Only the integration test inspects Unbound. Gameplay uses conditional data recipes.
        private void checkReactorFeed(Item item, int oxygen, int rate) {
            try {
                var books = Class.forName("me.moltea.unbound.machine.air.AirBooks");
                var feed = books.getMethod("feed", ItemStack.class).invoke(null, new ItemStack(item));
                helper.assertTrue(feed != null && feed.getClass().getMethod("oxygen").invoke(feed).equals(oxygen)
                                && feed.getClass().getMethod("rate").invoke(feed).equals(rate),
                        "Incorrect reactor feed for " + item + ": " + feed);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot inspect Unbound reactor feed", e);
            }
        }

        private void testFoodComponentsAndRecipes() {
            // 1.1.0: every Strange food has three distinct effects; Bountiful durations are extended.
            assertFood(ModItems.STRANGE_CARROT.get(), 4, 6.4F,
                    effect(MobEffects.HASTE, 12, 0),
                    effect(MobEffects.NIGHT_VISION, 30, 0),
                    effect(MobEffects.JUMP_BOOST, 12, 0));
            assertFood(ModItems.BOUNTIFUL_CARROT.get(), 6, 12.0F,
                    effect(MobEffects.HASTE, 90, 0));
            assertFood(ModItems.STRANGE_GOLDEN_CARROT.get(), 8, 22.4F,
                    effect(MobEffects.HASTE, 30, 2),
                    effect(MobEffects.NIGHT_VISION, 60, 0),
                    effect(MobEffects.JUMP_BOOST, 30, 1));
            assertFood(ModItems.BOUNTIFUL_GOLDEN_CARROT.get(), 10, 32.0F,
                    effect(MobEffects.HASTE, 240, 1));

            assertFood(ModItems.STRANGE_POTATO.get(), 4, 6.4F,
                    effect(MobEffects.SPEED, 12, 0),
                    effect(MobEffects.HASTE, 15, 0),
                    effect(MobEffects.ABSORPTION, 10, 0));
            assertFood(ModItems.BOUNTIFUL_POTATO.get(), 6, 12.0F,
                    effect(MobEffects.SPEED, 90, 0));
            assertFood(ModItems.BAKED_STRANGE_POTATO.get(), 8, 22.4F,
                    effect(MobEffects.SPEED, 30, 2),
                    effect(MobEffects.HASTE, 30, 1),
                    effect(MobEffects.ABSORPTION, 30, 0));
            assertFood(ModItems.BAKED_BOUNTIFUL_POTATO.get(), 10, 30.0F,
                    effect(MobEffects.SPEED, 240, 1));

            assertFood(ModItems.STRANGE_BEETROOT.get(), 4, 6.4F,
                    effect(MobEffects.REGENERATION, 4, 0),
                    effect(MobEffects.RESISTANCE, 12, 0),
                    effect(MobEffects.ABSORPTION, 10, 0));
            assertFood(ModItems.BOUNTIFUL_BEETROOT.get(), 6, 12.0F,
                    effect(MobEffects.REGENERATION, 40, 0));
            assertFood(ModItems.ROASTED_STRANGE_BEETROOT.get(), 8, 22.4F,
                    effect(MobEffects.REGENERATION, 7, 2),
                    effect(MobEffects.RESISTANCE, 20, 1),
                    effect(MobEffects.ABSORPTION, 20, 1));
            assertFood(ModItems.ROASTED_BOUNTIFUL_BEETROOT.get(), 10, 30.0F,
                    effect(MobEffects.REGENERATION, 90, 1));

            assertFood(ModItems.STRANGE_BREAD.get(), 8, 19.2F,
                    effect(MobEffects.ABSORPTION, 20, 1),
                    effect(MobEffects.REGENERATION, 10, 0),
                    effect(MobEffects.SPEED, 20, 0));
            assertFood(ModItems.BOUNTIFUL_BREAD.get(), 10, 28.0F,
                    effect(MobEffects.ABSORPTION, 240, 0));

            // Four epic Dream Fruit Kings: high satiety and four distinct effects each.
            assertFood(ModItems.DREAM_CARROT_KING.get(), 12, 36.0F,
                    effect(MobEffects.HASTE, 90, 2),
                    effect(MobEffects.NIGHT_VISION, 120, 0),
                    effect(MobEffects.JUMP_BOOST, 90, 1),
                    effect(MobEffects.ABSORPTION, 60, 1));
            assertFood(ModItems.DREAM_POTATO_KING.get(), 12, 36.0F,
                    effect(MobEffects.SPEED, 90, 2),
                    effect(MobEffects.HASTE, 90, 1),
                    effect(MobEffects.ABSORPTION, 60, 1),
                    effect(MobEffects.RESISTANCE, 60, 0));
            assertFood(ModItems.DREAM_BEETROOT_KING.get(), 12, 36.0F,
                    effect(MobEffects.REGENERATION, 30, 1),
                    effect(MobEffects.RESISTANCE, 90, 1),
                    effect(MobEffects.ABSORPTION, 60, 1),
                    effect(MobEffects.SPEED, 90, 0));
            assertFood(ModItems.DREAM_WHEAT_KING.get(), 12, 36.0F,
                    effect(MobEffects.ABSORPTION, 60, 2),
                    effect(MobEffects.REGENERATION, 30, 1),
                    effect(MobEffects.SPEED, 90, 1),
                    effect(MobEffects.RESISTANCE, 90, 0));

            helper.assertTrue(new ItemStack(ModItems.STRANGE_WHEAT.get()).get(DataComponents.FOOD) == null,
                    "Strange Wheat sheaves must be an ingredient, not a directly edible plant");
            helper.assertTrue(new ItemStack(ModItems.BOUNTIFUL_WHEAT.get()).get(DataComponents.FOOD) == null,
                    "Bountiful Wheat sheaves must be an ingredient, not a directly edible plant");

            // Apply the real Consumable component to a player and check hunger + effect.
            FakePlayer player = freshPlayer();
            player.getFoodData().setFoodLevel(6);
            player.getFoodData().setSaturation(0.0F);
            ItemStack meal = new ItemStack(ModItems.BAKED_STRANGE_POTATO.get());
            Consumable consumable = meal.get(DataComponents.CONSUMABLE);
            helper.assertTrue(consumable != null, "The baked potato must have a Consumable component");
            if (consumable != null) {
                consumable.onConsume(level, player, meal);
            }
            helper.assertTrue(player.getFoodData().getFoodLevel() == 14,
                    "Eating one Baked Strange Potato from food level 6 should raise hunger by 8 to 14");
            helper.assertTrue(player.getFoodData().getSaturationLevel() > 0.0F,
                    "Eating an enhanced food should restore saturation");
            MobEffectInstance speed = player.getEffect(MobEffects.SPEED);
            helper.assertTrue(speed != null && speed.getAmplifier() == 2,
                    "Baked Strange Potato should apply Speed III");
            helper.assertTrue(speed != null && speed.getDuration() > 560 && speed.getDuration() <= 600,
                    "Baked Strange Potato should apply about 30 seconds of Speed");
            MobEffectInstance haste = player.getEffect(MobEffects.HASTE);
            helper.assertTrue(haste != null && haste.getAmplifier() == 1,
                    "Baked Strange Potato should also apply Haste II");
            helper.assertTrue(haste != null && haste.getDuration() > 560 && haste.getDuration() <= 600,
                    "Baked Strange Potato should apply about 30 seconds of Haste");
            MobEffectInstance absorption = player.getEffect(MobEffects.ABSORPTION);
            helper.assertTrue(absorption != null && absorption.getAmplifier() == 0,
                    "Baked Strange Potato should also apply Absorption I");
            helper.assertTrue(absorption != null && absorption.getDuration() > 560 && absorption.getDuration() <= 600,
                    "Baked Strange Potato should apply about 30 seconds of Absorption");

            // Bountiful keeps one primary effect, now with a much longer duration.
            FakePlayer bountifulPlayer = freshPlayer();
            bountifulPlayer.getFoodData().setFoodLevel(6);
            bountifulPlayer.getFoodData().setSaturation(0.0F);
            ItemStack bountifulMeal = new ItemStack(ModItems.BOUNTIFUL_GOLDEN_CARROT.get());
            Consumable bountifulConsumable = bountifulMeal.get(DataComponents.CONSUMABLE);
            helper.assertTrue(bountifulConsumable != null, "Bountiful Golden Carrot must have a Consumable component");
            if (bountifulConsumable != null) {
                bountifulConsumable.onConsume(level, bountifulPlayer, bountifulMeal);
            }
            helper.assertTrue(bountifulPlayer.getFoodData().getFoodLevel() == 16,
                    "Eating one Bountiful Golden Carrot from food level 6 should raise hunger by 10 to 16");
            MobEffectInstance longHaste = bountifulPlayer.getEffect(MobEffects.HASTE);
            helper.assertTrue(longHaste != null && longHaste.getAmplifier() == 1,
                    "Bountiful Golden Carrot should apply Haste II");
            helper.assertTrue(longHaste != null && longHaste.getDuration() > 4700 && longHaste.getDuration() <= 4800,
                    "Bountiful Golden Carrot should now apply four minutes of Haste II");
            helper.assertTrue(bountifulPlayer.getEffect(MobEffects.NIGHT_VISION) == null
                            && bountifulPlayer.getEffect(MobEffects.JUMP_BOOST) == null,
                    "Bountiful Golden Carrot should keep only its long primary effect, without the Strange extras");

            for (String recipeId : RECIPE_IDS) {
                ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, id(recipeId));
                helper.assertTrue(level.getServer().getRecipeManager().byKey(key).isPresent(),
                        "Recipe should be loaded from the mod datapack: " + recipeId);
            }
        }

        private void assertFood(Item item, int nutrition, float saturation, ExpectedEffect... expectedEffects) {
            ItemStack stack = new ItemStack(item);
            FoodProperties food = stack.get(DataComponents.FOOD);
            helper.assertTrue(food != null, "Expected food component on " + item);
            if (food == null) {
                return;
            }
            helper.assertTrue(food.nutrition() == nutrition,
                    "Wrong nutrition for " + item + ": " + food.nutrition() + ", expected " + nutrition);
            helper.assertTrue(Math.abs(food.saturation() - saturation) < 0.01F,
                    "Wrong saturation for " + item + ": " + food.saturation() + ", expected " + saturation);
            helper.assertTrue(food.canAlwaysEat(), "Enhanced foods should be edible when full: " + item);

            Consumable consumable = stack.get(DataComponents.CONSUMABLE);
            helper.assertTrue(consumable != null, "Expected Consumable component on " + item);
            if (consumable == null) {
                return;
            }
            ApplyStatusEffectsConsumeEffect applied = null;
            for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
                if (consumeEffect instanceof ApplyStatusEffectsConsumeEffect effectConsume) {
                    applied = effectConsume;
                    break;
                }
            }
            helper.assertTrue(applied != null, "Expected an apply-effects consume effect on " + item);
            if (applied == null) {
                return;
            }
            helper.assertTrue(applied.probability() == 1.0F, "Enhanced food effects should be guaranteed: " + item);
            helper.assertTrue(applied.effects().size() == expectedEffects.length,
                    "Wrong number of potion effects on " + item + ": " + applied.effects().size()
                            + ", expected " + expectedEffects.length);
            if (applied.effects().size() != expectedEffects.length) {
                return;
            }
            for (int i = 0; i < expectedEffects.length; i++) {
                ExpectedEffect expected = expectedEffects[i];
                MobEffectInstance instance = applied.effects().get(i);
                helper.assertTrue(instance.is(expected.effect()),
                        "Wrong potion effect #" + (i + 1) + " for " + item + ": " + instance);
                helper.assertTrue(instance.getAmplifier() == expected.amplifier(),
                        "Wrong amplifier for effect #" + (i + 1) + " on " + item + ": "
                                + instance.getAmplifier() + ", expected " + expected.amplifier());
                helper.assertTrue(instance.getDuration() == expected.durationTicks(),
                        "Wrong duration for effect #" + (i + 1) + " on " + item + ": "
                                + instance.getDuration() + ", expected " + expected.durationTicks());
            }
            long distinctEffects = applied.effects().stream().map(MobEffectInstance::getEffect).distinct().count();
            helper.assertTrue(distinctEffects == applied.effects().size(),
                    "All potion effect kinds on one food should be distinct: " + item);
            // Strange foods have three effect kinds, Bountiful one, Dream Kings four.
            if (item instanceof BountyFoodItem bountyFood) {
                if (bountyFood.profile().kind() == VariantKind.STRANGE) {
                    helper.assertTrue(expectedEffects.length == 3, "A Strange food must provide three effect kinds: " + item);
                } else if (bountyFood.profile().kind() == VariantKind.BOUNTIFUL) {
                    helper.assertTrue(expectedEffects.length == 1, "A Bountiful food must provide one long primary effect: " + item);
                } else if (bountyFood.profile().kind() == VariantKind.KING) {
                    helper.assertTrue(expectedEffects.length == 4, "A Dream Fruit King must provide four effect kinds: " + item);
                }
            }
        }

        private static ExpectedEffect effect(Holder<MobEffect> effect, int seconds, int amplifier) {
            return new ExpectedEffect(effect, amplifier, seconds * 20);
        }

        private record ExpectedEffect(Holder<MobEffect> effect, int amplifier, int durationTicks) {
        }

        // ------------------------------------------------------------------
        // World / inventory helpers
        // ------------------------------------------------------------------

        private BlockPos plant(int x, int z, BlockState cropState) {
            helper.setBlock(x, 1, z, Blocks.FARMLAND.defaultBlockState());
            helper.setBlock(x, 2, z, cropState);
            return helper.absolutePos(new BlockPos(x, 2, z));
        }

        private void placeVariant(int x, int z, Block block) {
            helper.setBlock(x, 1, z, Blocks.FARMLAND.defaultBlockState());
            helper.setBlock(x, 2, z, block.defaultBlockState());
        }

        private void grow(BlockPos absoluteCropPos) {
            BlockState state = level.getBlockState(absoluteCropPos);
            helper.assertTrue(state.getBlock() instanceof CropBlock, "Expected a crop before growth, got " + state);
            if (state.getBlock() instanceof CropBlock crop) {
                // This is exactly the method called by bone meal; the mixin resolves variants at RETURN.
                crop.growCrops(level, absoluteCropPos, state);
            }
        }

        private BlockHitResult hit(BlockPos pos) {
            return new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        }

        private FakePlayer freshPlayer() {
            FakePlayer player = FakePlayerFactory.getMinecraft(level);
            player.getInventory().clearContent();
            player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            player.removeAllEffects();
            player.setGameMode(GameType.SURVIVAL);
            return player;
        }

        private int countPlayerItem(FakePlayer player, Item item) {
            int count = 0;
            for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                if (stack.is(item)) {
                    count += stack.getCount();
                }
            }
            return count;
        }

        private AABB plotBounds() {
            BlockPos min = helper.absolutePos(BlockPos.ZERO);
            return new AABB(min).inflate(14.0D, 5.0D, 14.0D);
        }

        private int countGroundItems(Item item) {
            int count = 0;
            for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, plotBounds())) {
                if (entity.getItem().is(item)) {
                    count += entity.getItem().getCount();
                }
            }
            return count;
        }

        private void discardGroundItems() {
            for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, plotBounds())) {
                entity.discard();
            }
        }

        private void assertAreaAir(int originX, int originZ) {
            for (int dx = 0; dx <= 1; dx++) {
                for (int dz = 0; dz <= 1; dz++) {
                    BlockPos pos = helper.absolutePos(new BlockPos(originX + dx, 2, originZ + dz));
                    helper.assertTrue(level.getBlockState(pos).isAir(),
                            "Expected air after harvest/pickup at " + pos + ", got " + level.getBlockState(pos));
                }
            }
        }

        private void clearPlot() {
            for (int x = 0; x < PLOT_X; x++) {
                for (int z = 0; z < PLOT_Z; z++) {
                    for (int y = 0; y < PLOT_Y; y++) {
                        helper.setBlock(x, y, z, Blocks.AIR);
                    }
                }
            }
            discardGroundItems();
        }
    }
}
