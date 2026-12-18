package com.greatorator.tolkienmobs.world.components.config;

import com.google.common.collect.ImmutableList;
import com.greatorator.tolkienmobs.TolkienMobsMain;
import com.greatorator.tolkienmobs.block.custom.BramblesBushBlock;
import com.greatorator.tolkienmobs.block.custom.PipeweedCropBlock;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import com.greatorator.tolkienmobs.init.TolkienFeatures;
import com.greatorator.tolkienmobs.world.components.feature.tree.TolkienDecorators;
import com.greatorator.tolkienmobs.world.components.feature.tree.components.SpheroidFoliagePlacer;
import com.greatorator.tolkienmobs.world.components.feature.tree.placers.BranchesConfig;
import com.greatorator.tolkienmobs.world.components.feature.tree.placers.BranchingLargeTrunkPlacer;
import com.greatorator.tolkienmobs.world.components.feature.tree.placers.BranchingTrunkPlacer;
import com.greatorator.tolkienmobs.world.components.feature.tree.placers.LimbsConfig;
import com.greatorator.tolkienmobs.world.components.feature.tree.placers.OpenGrownTrunkPlacer;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.PineFoliagePlacer;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;
import java.util.OptionalInt;

public class TolkienConfiguredFeatures {
    private final static int LEAF_SHAG_FACTOR = 24;
    private static final int canopyDistancing = 5;

    public static final ResourceKey<ConfiguredFeature<?, ?>> MALLORN_KEY = registerKey("tree/mallorn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_MALLORN_KEY = registerKey("tree/hardened_mallorn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRKWOOD_KEY = registerKey("tree/mirkwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_MIRKWOOD_KEY = registerKey("tree/hardened_mirkwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FANGORNOAK_KEY = registerKey("tree/fangornoak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_FANGORNOAK_KEY = registerKey("tree/hardened_fangornoak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OLDFORESTOAK_KEY = registerKey("tree/oldforestoak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CULUMALDA_KEY = registerKey("tree/culumalda");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_CULUMALDA_KEY = registerKey("tree/hardened_culumalda");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEBETHRON_KEY = registerKey("tree/lebethron");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_LEBETHRON_KEY = registerKey("tree/hardened_lebethron");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CULUMALDA_FIRIEN_KEY = registerKey("tree/culumalda_firien");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_CULUMALDA_FIRIEN_KEY = registerKey("tree/hardened_culumalda_firien");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEBETHRON_FIRIEN_KEY = registerKey("tree/lebethron_firien");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_LEBETHRON_FIRIEN_KEY = registerKey("tree/hardened_lebethron_firien");
    // The default trees, grown to the shape of the three built by hand in `structure/natural`: the trees of a wood
    // that has no tree of its own.
    public static final ResourceKey<ConfiguredFeature<?, ?>> NATURAL_TREE_1_KEY = registerKey("tree/natural_tree_1");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NATURAL_TREE_2_KEY = registerKey("tree/natural_tree_2");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NATURAL_TREE_3_KEY = registerKey("tree/natural_tree_3");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PINE_KEY = registerKey("tree/pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HOLLY_KEY = registerKey("tree/holly");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CYPRESS_KEY = registerKey("tree/cypress");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEADWOOD_KEY = registerKey("tree/deadwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DWARVEN_MAPLE_KEY = registerKey("tree/dwarven_maple");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HARDENED_DWARVEN_MAPLE_KEY = registerKey("tree/hardened_dwarven_maple");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_BLOOM_DECAY_KEY = registerKey("tree/mushroom_bloom_decay");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_DECAY_BLOOM_KEY = registerKey("tree/mushroom_decay_bloom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MALLORN_FALLEN_LEAVES = registerKey("ground/mallorn_fallen_leaves");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRKWOOD_FALLEN_LEAVES = registerKey("ground/mirkwood_fallen_leaves");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CULUMALDA_FALLEN_LEAVES = registerKey("ground/culumalda_fallen_leaves");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEBETHRON_FALLEN_LEAVES = registerKey("ground/lebethron_fallen_leaves");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FANGORNOAK_FALLEN_LEAVES = registerKey("ground/fangornoak_fallen_leaves");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DWARVEN_MAPLE_FALLEN_LEAVES = registerKey("ground/dwarven_maple_fallen_leaves");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WEBS = registerKey("decoration/webs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_SPIKE = registerKey("ground/stone_spike");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOUNTAIN_PEAK = registerKey("ground/mountain_peak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MALLORN_LOG = registerKey("ground/mallorn_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MIRKWOOD_LOG = registerKey("ground/mirkwood_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CULUMALDA_LOG = registerKey("ground/culumalda_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEBETHRON_LOG = registerKey("ground/lebethron_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FANGORNOAK_LOG = registerKey("ground/fangornoak_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEADWOOD_LOG = registerKey("ground/deadwood_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DWARVEN_LOG = registerKey("ground/dwarven_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> RANDOM_RUBBLE = registerKey("ground/random_rubble");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROCK_PILE = registerKey("decoration/rock_pile");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STUMPS = registerKey("decoration/stumps");

    public static final ResourceKey<ConfiguredFeature<?, ?>> WOOD_ROOTS_SPREAD = registerKey("ore/wood_roots_spread");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_GRANITE = registerKey("small_granite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_DIORITE = registerKey("small_diorite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_ANDESITE = registerKey("small_andesite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PLANT_ROOTS = registerKey("plant_roots");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUD_SPLATTER = registerKey("mud_splatter");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DEAD_BODIES_KEY = registerKey("dead_bodies");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MARSH_POOL_KEY = registerKey("marsh_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ANGMAR_FIELD_KEY = registerKey("angmar_field");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DRAGON_CRATER_KEY = registerKey("dragon_crater");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DRAGON_CAVERN_KEY = registerKey("dragon_cavern");

    public static final ResourceKey<ConfiguredFeature<?, ?>> REEDS_KEY = registerKey("plants/reeds");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_IRIS_KEY = registerKey("plants/flower_iris");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_SIMBELMYNE_KEY = registerKey("plants/flower_simbelmyne");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_MIRKWOOD_KEY = registerKey("plants/flower_mirkwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_ALFIRIN_KEY = registerKey("plants/flower_alfirin");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_ATHELAS_KEY = registerKey("plants/flower_athelas");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_NIPHREDIL_KEY = registerKey("plants/flower_niphredil");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_SWAMPMILKWEED_KEY = registerKey("plants/flower_swamp_milkweed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_LILLYOFTHEVALLEY_KEY = registerKey("plants/flower_valley_lilly");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_ELANOR_KEY = registerKey("plants/flower_elanor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_AEGLOS_KEY = registerKey("plants/flower_aeglos");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_LISSUIN_KEY = registerKey("plants/flower_lissuin");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_MALLOS_KEY = registerKey("plants/flower_mallos");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWER_BRAMBLES_KEY = registerKey("plants/flower_brambles");

    public static final ResourceKey<ConfiguredFeature<?, ?>> PIPEWEED_KEY = registerKey("plants/pipeweed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PIPEWEED_OLDTOBY_KEY = registerKey("plants/pipeweed_oldtoby");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PIPEWEED_SOUTHLINCH_KEY = registerKey("plants/pipeweed_southlinch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> OVERWORLD_ORE_MITHRIL_KEY = registerKey("ore/ore_mithril");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_ORE_MITHRIL_KEY = registerKey("ore/nether_ore_mithril");
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_ORE_MITHRIL_KEY = registerKey("ore/end_ore_mithril");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OVERWORLD_ORE_MORGULIRON_KEY = registerKey("ore/ore_morguliron");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_ORE_MORGULIRON_KEY = registerKey("ore/nether_ore_morguliron");
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_ORE_MORGULIRON_KEY = registerKey("ore/end_ore_morguliron");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OVERWORLD_ORE_AMMOLITE_KEY = registerKey("ore/ore_ammolite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NETHER_ORE_AMMOLITE_KEY = registerKey("ore/nether_ore_ammolite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> END_ORE_AMMOLITE_KEY = registerKey("ore/end_ore_ammolite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COAL_ORE = registerKey("coal_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> IRON_ORE = registerKey("iron_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLD_ORE = registerKey("gold_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> REDSTONE_ORE = registerKey("redstone_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DIAMOND_ORE = registerKey("diamond_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAPIS_ORE = registerKey("lapis_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COPPER_ORE = registerKey("copper_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOUNTAIN_STONE_BLOB = registerKey("ore/mountain_stone_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLOOM_DECAY_MUSHROOMS = registerKey("bloom_decay_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DECAY_BLOOM_MUSHROOMS = registerKey("decay_bloom_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> NURN_LAKE = registerKey("lake/nurn_lake");

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, TolkienMobsMain.prefix(name));
    }

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?,?>> context) {
        RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest netherrackReplaceables = new BlockMatchTest(Blocks.NETHERRACK);
        RuleTest endReplaceables = new BlockMatchTest(Blocks.END_STONE);

        List<OreConfiguration.TargetBlockState> overworldMithrilOres = List.of(
                OreConfiguration.target(stoneReplaceables, TolkienBlocks.ORE_MITHRIL.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, TolkienBlocks.ORE_DEEPSLATE_MITHRIL.get().defaultBlockState()));
        List<OreConfiguration.TargetBlockState> overworldMorgulironOres = List.of(
                OreConfiguration.target(stoneReplaceables, TolkienBlocks.ORE_MORGULIRON.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, TolkienBlocks.ORE_DEEPSLATE_MORGULIRON.get().defaultBlockState()));
        List<OreConfiguration.TargetBlockState> overworldAmmoliteOres = List.of(
                OreConfiguration.target(stoneReplaceables, TolkienBlocks.ORE_AMMOLITE.get().defaultBlockState()),
                OreConfiguration.target(deepslateReplaceables, TolkienBlocks.ORE_DEEPSLATE_AMMOLITE.get().defaultBlockState()));

        context.register(COAL_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.COAL_ORE.defaultBlockState(), 16)));
        context.register(IRON_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.IRON_ORE.defaultBlockState(), 9)));
        context.register(GOLD_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.GOLD_ORE.defaultBlockState(), 9)));
        context.register(REDSTONE_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.REDSTONE_ORE.defaultBlockState(), 8)));
        context.register(DIAMOND_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.DIAMOND_ORE.defaultBlockState(), 8)));
        context.register(LAPIS_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.LAPIS_ORE.defaultBlockState(), 7)));
        context.register(COPPER_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.COPPER_ORE.defaultBlockState(), 10)));
        // The Blue Mountains' rock, laid down the way granite and andesite are: broad blobs through
        // the stone rather than a uniform bed. Where the biome's surface rule has already turned the
        // column to mountain stone this finds nothing to replace; it is what puts the rock in a
        // world that never applies the biome's surface rules at all, such as a single-biome world.
        context.register(MOUNTAIN_STONE_BLOB, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(
                new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), TolkienBlocks.MOUNTAIN_STONE.get().defaultBlockState(), 33)));


        context.register(OVERWORLD_ORE_MITHRIL_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(overworldMithrilOres, 5)));
        context.register(NETHER_ORE_MITHRIL_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(netherrackReplaceables,
                TolkienBlocks.ORE_NETHER_MITHRIL.get().defaultBlockState(), 4)));
        context.register(END_ORE_MITHRIL_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(endReplaceables,
                TolkienBlocks.ORE_END_MITHRIL.get().defaultBlockState(), 6)));
        context.register(OVERWORLD_ORE_MORGULIRON_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(overworldMorgulironOres, 5)));
        context.register(NETHER_ORE_MORGULIRON_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(netherrackReplaceables,
                TolkienBlocks.ORE_NETHER_MORGULIRON.get().defaultBlockState(), 4)));
        context.register(END_ORE_MORGULIRON_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(endReplaceables,
                TolkienBlocks.ORE_END_MORGULIRON.get().defaultBlockState(), 6)));
        context.register(OVERWORLD_ORE_AMMOLITE_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(overworldAmmoliteOres, 5)));
        context.register(NETHER_ORE_AMMOLITE_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(netherrackReplaceables,
                TolkienBlocks.ORE_NETHER_AMMOLITE.get().defaultBlockState(), 4)));
        context.register(END_ORE_AMMOLITE_KEY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(endReplaceables,
                TolkienBlocks.ORE_END_AMMOLITE.get().defaultBlockState(), 6)));

        // Reeds grow as sugar cane does: a column three high, each layer testing the one below it.
        context.register(REEDS_KEY, new ConfiguredFeature<>(Feature.BLOCK_COLUMN,
                BlockColumnConfiguration.simple(ConstantInt.of(1), BlockStateProvider.simple(TolkienBlocks.REED.get()))));
        context.register(FLOWER_IRIS_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_IRIS.get()))));
        context.register(FLOWER_SIMBELMYNE_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_SIMBELMYNE.get()))));
        context.register(FLOWER_MIRKWOOD_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_MIRKWOOD.get()))));
        context.register(FLOWER_ALFIRIN_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_ALFIRIN.get()))));
        context.register(FLOWER_ATHELAS_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_ATHELAS.get()))));
        context.register(FLOWER_NIPHREDIL_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_NIPHREDIL.get()))));
        context.register(FLOWER_SWAMPMILKWEED_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_SWAMPMILKWEED.get()))));
        context.register(FLOWER_LILLYOFTHEVALLEY_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_LILLYOFTHEVALLEY.get()))));
        context.register(FLOWER_ELANOR_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_ELANOR.get()))));
        context.register(FLOWER_AEGLOS_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_AEGLOS.get()))));
        context.register(FLOWER_LISSUIN_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_LISSUIN.get()))));
        context.register(FLOWER_MALLOS_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_MALLOS.get()))));
        context.register(FLOWER_BRAMBLES_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(TolkienBlocks.FLOWER_BRAMBLES.get()
                                .defaultBlockState().setValue(BramblesBushBlock.AGE, 3)))));

        // Wild pipe-weed stands ready to pick, the way the Shire grows it along every bank and hedge.
        context.register(PIPEWEED_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(ripePipeweed(TolkienBlocks.PIPEWEED.get()))));
        context.register(PIPEWEED_OLDTOBY_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(ripePipeweed(TolkienBlocks.PIPEWEED_OLDTOBY.get()))));
        context.register(PIPEWEED_SOUTHLINCH_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(ripePipeweed(TolkienBlocks.PIPEWEED_SOUTHLINCH.get()))));

        context.register(MALLORN_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_MALLORN.get()),
                new BranchingLargeTrunkPlacer(10, 3, 3, 5, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_MALLORN.get()), 4, 1, 10, 4, 0.23, 0.23), false),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_MALLORN.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new ThreeLayersFeatureSize(5, 1, 0, 1, 2, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .decorators(ImmutableList.of(TolkienDecorators.LIVING_ROOTS, TolkienDecorators.LIGHTNINGBUG))
                .build()));
        context.register(HARDENED_MALLORN_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_MALLORN.get()),
                new BranchingLargeTrunkPlacer(10, 3, 3, 5, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_MALLORN.get()), 4, 1, 10, 4, 0.23, 0.23), false),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_MALLORN.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new ThreeLayersFeatureSize(5, 1, 0, 1, 2, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .decorators(ImmutableList.of(TolkienDecorators.LIVING_ROOTS, TolkienDecorators.LIGHTNINGBUG))
                .build()));
        context.register(MIRKWOOD_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_MIRKWOOD.get()),
                new BranchingTrunkPlacer(10, 5, 5, 12, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_MIRKWOOD.get()), 4, 0, 8, 2, 0.23, 0.23), false),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_MIRKWOOD.get()),
                new SpheroidFoliagePlacer(4.5f, 2.25f, ConstantInt.of(0), 1, 0, 0.45f, (int) (LEAF_SHAG_FACTOR * 1.5f)),
                new TwoLayersFeatureSize(4, 1, 1))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .decorators(ImmutableList.of(TolkienDecorators.WALL_BLOOM, TolkienDecorators.LIVING_ROOTS))
                .build()));
        context.register(HARDENED_MIRKWOOD_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_MIRKWOOD.get()),
                new BranchingTrunkPlacer(10, 5, 5, 12, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_MIRKWOOD.get()), 4, 0, 8, 2, 0.23, 0.23), false),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_MIRKWOOD.get()),
                new SpheroidFoliagePlacer(4.5f, 2.25f, ConstantInt.of(0), 1, 0, 0.45f, (int) (LEAF_SHAG_FACTOR * 1.5f)),
                new TwoLayersFeatureSize(4, 1, 1))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .decorators(ImmutableList.of(TolkienDecorators.WALL_BLOOM, TolkienDecorators.LIVING_ROOTS))
                .build()));
        // Ten blocks of bole with five limbs in its upper half and a crown five out from it: the small tree.
        context.register(NATURAL_TREE_1_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_WOOD),
                new OpenGrownTrunkPlacer(8, 2, 2, 0, new LimbsConfig(BlockStateProvider.simple(Blocks.OAK_WOOD), 5, 1, 0.45D, 3.0D, 1.5D, 0.3D)),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new SpheroidFoliagePlacer(3.2F, 2.6F, ConstantInt.of(0), 0, 0, 0.35F, 18),
                new TwoLayersFeatureSize(1, 0, 1))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.DIRT))
                .build()));
        // Thirteen blocks of bole standing on a foot two blocks out, eight limbs, a crown eleven from the trunk.
        context.register(NATURAL_TREE_2_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_WOOD),
                new OpenGrownTrunkPlacer(10, 3, 3, 2, new LimbsConfig(BlockStateProvider.simple(Blocks.OAK_WOOD), 6, 2, 0.5D, 5.0D, 2.0D, 0.32D)),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new SpheroidFoliagePlacer(5.0F, 3.6F, ConstantInt.of(0), 1, 0, 0.4F, 24),
                new TwoLayersFeatureSize(2, 1, 1))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.DIRT))
                .build()));
        // Forty blocks of bole on a foot three blocks out, ten limbs and more, a crown nineteen from the trunk.
        context.register(NATURAL_TREE_3_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_WOOD),
                new OpenGrownTrunkPlacer(32, 6, 6, 3, new LimbsConfig(BlockStateProvider.simple(Blocks.OAK_WOOD), 10, 3, 0.45D, 8.0D, 3.0D, 0.3D)),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new SpheroidFoliagePlacer(7.0F, 4.5F, ConstantInt.of(0), 1, 0, 0.4F, 30),
                new ThreeLayersFeatureSize(3, 1, 2, 2, 3, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.DIRT))
                .build()));
        context.register(FANGORNOAK_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_FANGORNOAK.get()),
                new BranchingLargeTrunkPlacer(6, 6, 6, 5, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_FANGORNOAK.get()), 4, 0, 10, 4, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_FANGORNOAK.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(ImmutableList.of(TrunkVineDecorator.INSTANCE, new LeaveVineDecorator(0.25F), TolkienDecorators.PODZOL, TolkienDecorators.WALL_BROWN))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(HARDENED_FANGORNOAK_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_FANGORNOAK.get()),
                new BranchingLargeTrunkPlacer(6, 6, 6, 5, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_FANGORNOAK.get()), 4, 0, 10, 4, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_FANGORNOAK.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(ImmutableList.of(TrunkVineDecorator.INSTANCE, new LeaveVineDecorator(0.25F), TolkienDecorators.PODZOL, TolkienDecorators.WALL_BROWN))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(CULUMALDA_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_CULUMALDA.get()),
                new StraightTrunkPlacer(5, 2, 0),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_CULUMALDA.get()),
                new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .decorators(ImmutableList.of(TolkienDecorators.WALL_RED))
                .build()));
        context.register(HARDENED_CULUMALDA_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_CULUMALDA.get()),
                new StraightTrunkPlacer(5, 2, 0),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_CULUMALDA.get()),
                new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .decorators(ImmutableList.of(TolkienDecorators.WALL_RED))
                .build()));
        context.register(LEBETHRON_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_LEBETHRON.get()),
                new FancyTrunkPlacer(5, 11, 0),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_LEBETHRON.get()),
                new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                .decorators(ImmutableList.of(TolkienDecorators.LOCUST))
                .build()));
        context.register(HARDENED_LEBETHRON_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_LEBETHRON.get()),
                new FancyTrunkPlacer(5, 11, 0),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_LEBETHRON.get()),
                new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                .decorators(ImmutableList.of(TolkienDecorators.LOCUST))
                .build()));
        // The dark conifer: a fir of the north, and the pine of the Black Forest cape.
        context.register(PINE_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.SPRUCE_LOG),
                new StraightTrunkPlacer(7, 2, 0),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_PINE.get()),
                new PineFoliagePlacer(ConstantInt.of(1), ConstantInt.of(0), UniformInt.of(3, 4)),
                new TwoLayersFeatureSize(1, 0, 2)).ignoreVines().build()));
        // Holly: the country is named for it, and it is a low, dense, dark-leaved tree.
        context.register(HOLLY_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.LOG_LEBETHRON.get()),
                new StraightTrunkPlacer(4, 2, 0),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_HOLLY.get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build()));
        // The southern tree of Ithilien: tall, narrow and evergreen.
        context.register(CYPRESS_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.LOG_MIRKWOOD.get()),
                new StraightTrunkPlacer(9, 2, 0),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_CYPRESS.get()),
                new PineFoliagePlacer(ConstantInt.of(0), ConstantInt.of(1), UniformInt.of(4, 6)),
                new TwoLayersFeatureSize(1, 0, 2)).ignoreVines().build()));
        context.register(DEADWOOD_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_DEADWOOD.get()),
                new FancyTrunkPlacer(3, 11, 0),
                BlockStateProvider.simple(Blocks.AIR),
                new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4)))
                // No below-trunk block: the dead trees stand in Mordor's dark stone as well as on
                // grass, and a grass patch under each one would give the lie to both.
                .build()));
        context.register(DWARVEN_MAPLE_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_DWARVEN_MAPLE.get()),
                new BranchingTrunkPlacer(6, 5, 5, 7, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_DWARVEN_MAPLE.get()), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_DWARVEN_MAPLE.get()),
                new SpheroidFoliagePlacer(4.5F, 1.5F, ConstantInt.of(0), 1, 0, -0.25F, 0),
                new TwoLayersFeatureSize(4, 1, canopyDistancing))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(HARDENED_DWARVEN_MAPLE_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_DWARVEN_MAPLE.get()),
                new BranchingTrunkPlacer(6, 5, 5, 7, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_DWARVEN_MAPLE.get()), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_DWARVEN_MAPLE.get()),
                new SpheroidFoliagePlacer(4.5F, 1.5F, ConstantInt.of(0), 1, 0, -0.25F, 0),
                new TwoLayersFeatureSize(4, 1, canopyDistancing))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(OLDFORESTOAK_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.DARK_OAK_WOOD),
                new BranchingLargeTrunkPlacer(6, 3, 3, 5, new BranchesConfig(BlockStateProvider.simple(Blocks.DARK_OAK_WOOD), 4, 0, 10, 4, 0.3, 0.2), false),
                BlockStateProvider.simple(Blocks.DARK_OAK_LEAVES),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(ImmutableList.of(new LeaveVineDecorator(0.25F), TolkienDecorators.PODZOL, TolkienDecorators.LIGHTNINGBUG, TolkienDecorators.LIVING_ROOTS))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .ignoreVines()
                .build()));
        context.register(CULUMALDA_FIRIEN_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_CULUMALDA.get()),
                new BranchingTrunkPlacer(6, 3, 3, 5, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_CULUMALDA.get()), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_CULUMALDA.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new ThreeLayersFeatureSize(5, 1, 0, 1, 2, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(HARDENED_CULUMALDA_FIRIEN_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_CULUMALDA.get()),
                new BranchingTrunkPlacer(6, 3, 3, 5, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_CULUMALDA.get()), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_CULUMALDA.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new ThreeLayersFeatureSize(5, 1, 0, 1, 2, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(LEBETHRON_FIRIEN_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_LEBETHRON.get()),
                new BranchingTrunkPlacer(10, 5, 5, 12, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_LEBETHRON.get()), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.LEAVES_LEBETHRON.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new ThreeLayersFeatureSize(5, 1, 0, 1, 2, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(HARDENED_LEBETHRON_FIRIEN_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(TolkienBlocks.WOOD_LEBETHRON.get()),
                new BranchingTrunkPlacer(10, 5, 5, 12, new BranchesConfig(BlockStateProvider.simple(TolkienBlocks.WOOD_LEBETHRON.get()), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.HARDENED_LEAVES_LEBETHRON.get()),
                new FancyFoliagePlacer(ConstantInt.of(4), ConstantInt.of(4), 4),
                new ThreeLayersFeatureSize(5, 1, 0, 1, 2, OptionalInt.empty()))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.GRASS_BLOCK))
                .build()));
        context.register(MUSHROOM_BLOOM_DECAY_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.MUSHROOM_STEM),
                new BranchingTrunkPlacer(10, 5, 5, 12, new BranchesConfig(BlockStateProvider.simple(Blocks.MUSHROOM_STEM), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.BLOCK_BLOOM_DECAY.get()),
                new SpheroidFoliagePlacer(4.25f, 0F, ConstantInt.of(1), 1, 0, 0F, 0),
                new TwoLayersFeatureSize(11, 0, canopyDistancing))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.STONE))
                .build()));
        context.register(MUSHROOM_DECAY_BLOOM_KEY, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.MUSHROOM_STEM),
                new BranchingTrunkPlacer(10, 5, 5, 12, new BranchesConfig(BlockStateProvider.simple(Blocks.MUSHROOM_STEM), 3, 1, 10, 1, 0.3, 0.2), false),
                BlockStateProvider.simple(TolkienBlocks.BLOCK_DECAY_BLOOM.get()),
                new SpheroidFoliagePlacer(4.25f, 0F, ConstantInt.of(1), 1, 0, 0F, 0),
                new TwoLayersFeatureSize(11, 0, canopyDistancing))
                .belowTrunkProvider(BlockStateProvider.simple(Blocks.STONE))
                .build()));

        // Biome Features
        context.register(MALLORN_FALLEN_LEAVES, new ConfiguredFeature<>(TolkienFeatures.MALLORN_FALLEN_LEAVES.get(), FeatureConfiguration.NONE));
        context.register(MIRKWOOD_FALLEN_LEAVES, new ConfiguredFeature<>(TolkienFeatures.MIRKWOOD_FALLEN_LEAVES.get(), FeatureConfiguration.NONE));
        context.register(CULUMALDA_FALLEN_LEAVES, new ConfiguredFeature<>(TolkienFeatures.CULUMALDA_FALLEN_LEAVES.get(), FeatureConfiguration.NONE));
        context.register(LEBETHRON_FALLEN_LEAVES, new ConfiguredFeature<>(TolkienFeatures.LEBETHRON_FALLEN_LEAVES.get(), FeatureConfiguration.NONE));
        context.register(FANGORNOAK_FALLEN_LEAVES, new ConfiguredFeature<>(TolkienFeatures.FANGORNOAK_FALLEN_LEAVES.get(), FeatureConfiguration.NONE));
        context.register(DWARVEN_MAPLE_FALLEN_LEAVES, new ConfiguredFeature<>(TolkienFeatures.DWARVEN_MAPLE_FALLEN_LEAVES.get(), FeatureConfiguration.NONE));
        context.register(WEBS, new ConfiguredFeature<>(TolkienFeatures.WEBS.get(), FeatureConfiguration.NONE));
        context.register(STONE_SPIKE, new ConfiguredFeature<>(TolkienFeatures.STONE_SPIKE.get(), FeatureConfiguration.NONE));
        context.register(MOUNTAIN_PEAK, new ConfiguredFeature<>(TolkienFeatures.MOUNTAIN_PEAK.get(), FeatureConfiguration.NONE));
        context.register(MALLORN_LOG, new ConfiguredFeature<>(TolkienFeatures.MALLORN_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(MIRKWOOD_LOG, new ConfiguredFeature<>(TolkienFeatures.MIRKWOOD_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(CULUMALDA_LOG, new ConfiguredFeature<>(TolkienFeatures.CULUMALDA_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(LEBETHRON_LOG, new ConfiguredFeature<>(TolkienFeatures.LEBETHRON_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FANGORNOAK_LOG, new ConfiguredFeature<>(TolkienFeatures.FANGORNOAK_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(DEADWOOD_LOG, new ConfiguredFeature<>(TolkienFeatures.DEADWOOD_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(DWARVEN_LOG, new ConfiguredFeature<>(TolkienFeatures.DWARVEN_LOG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(RANDOM_RUBBLE, new ConfiguredFeature<>(TolkienFeatures.RANDOM_RUBBLE.get(), FeatureConfiguration.NONE));
        context.register(ROCK_PILE, new ConfiguredFeature<>(TolkienFeatures.ROCK_PILE.get(), FeatureConfiguration.NONE));
        context.register(STUMPS, new ConfiguredFeature<>(TolkienFeatures.STUMPS.get(), FeatureConfiguration.NONE));
        context.register(WOOD_ROOTS_SPREAD, new ConfiguredFeature<>(TolkienFeatures.WOOD_ROOTS.get(), new RootConfig(TolkienDecorators.ROOT_BLEND_PROVIDER, BlockStateProvider.simple(TolkienBlocks.LIVING_ROOTS.get()))));
        context.register(SMALL_GRANITE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.GRANITE.defaultBlockState(), 16)));
        context.register(SMALL_DIORITE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.DIORITE.defaultBlockState(), 16)));
        context.register(SMALL_ANDESITE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), Blocks.ANDESITE.defaultBlockState(), 16)));
        context.register(PLANT_ROOTS, new ConfiguredFeature<>(TolkienFeatures.UNDERGROUND_PLANTS.get(), new BlockStateConfiguration(TolkienBlocks.LIVING_ROOTS.get().defaultBlockState())));
        context.register(MUD_SPLATTER, new ConfiguredFeature<>(TolkienFeatures.MUD_SPLATTER.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(BLOOM_DECAY_MUSHROOMS, new ConfiguredFeature<>(TolkienFeatures.UNDERGROUND_PLANTS.get(), new BlockStateConfiguration(TolkienBlocks.MUSHROOM_BLOOM_DECAY.get().defaultBlockState())));
        context.register(DECAY_BLOOM_MUSHROOMS, new ConfiguredFeature<>(TolkienFeatures.UNDERGROUND_PLANTS.get(), new BlockStateConfiguration(TolkienBlocks.MUSHROOM_DECAY_BLOOM.get().defaultBlockState())));
        context.register(NURN_LAKE, new ConfiguredFeature<>(TolkienFeatures.NURN_LAKE.get(), FeatureConfiguration.NONE));
        context.register(DEAD_BODIES_KEY, new ConfiguredFeature<>(TolkienFeatures.DEAD_BODIES.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(MARSH_POOL_KEY, new ConfiguredFeature<>(TolkienFeatures.MARSH_POOL.get(), NoneFeatureConfiguration.INSTANCE));
        // A worked field for the two Fasachs. Which district it may stand in is the placement's business,
        // not the configuration's: the same field is what the second steading gets too.
        context.register(ANGMAR_FIELD_KEY, new ConfiguredFeature<>(TolkienFeatures.FIELD.get(), NoneFeatureConfiguration.INSTANCE));
        // Dragon territory's two ground scars: a shallow impact crater and a hollowed cavern with
        // a wide surface shaft. Both wait for a biome to name them.
        context.register(DRAGON_CRATER_KEY, new ConfiguredFeature<>(TolkienFeatures.DRAGON_CRATER.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(DRAGON_CAVERN_KEY, new ConfiguredFeature<>(TolkienFeatures.DRAGON_CAVERN.get(), NoneFeatureConfiguration.INSTANCE));
    }

    /** A pipe-weed plant as the Shire grows it: already ripe, so a walker can pick it straight off the bank. */
    private static BlockStateProvider ripePipeweed(Block crop) {
        return BlockStateProvider.simple(crop.defaultBlockState().setValue(PipeweedCropBlock.AGE, PipeweedCropBlock.MAX_AGE));
    }
}