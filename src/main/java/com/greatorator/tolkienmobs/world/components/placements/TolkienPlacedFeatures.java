package com.greatorator.tolkienmobs.world.components.placements;

import com.google.common.collect.ImmutableList;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.TrapezoidInt;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.ArrayList;
import java.util.List;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;
import static com.greatorator.tolkienmobs.world.components.config.TolkienConfiguredFeatures.*;

public class TolkienPlacedFeatures {
    public static final ResourceKey<PlacedFeature> REEDS_PLACED_KEY = registerKey("reeds_placed");
    public static final ResourceKey<PlacedFeature> PINE_PLACED_KEY = registerKey("pine_placed");
    public static final ResourceKey<PlacedFeature> HOLLY_PLACED_KEY = registerKey("holly_placed");
    public static final ResourceKey<PlacedFeature> CYPRESS_PLACED_KEY = registerKey("cypress_placed");
    public static final ResourceKey<PlacedFeature> MALLORN_PLACED_KEY = registerKey("mallorn_placed");
    public static final ResourceKey<PlacedFeature> MIRKWOOD_PLACED_KEY = registerKey("mirkwood_placed");
    public static final ResourceKey<PlacedFeature> HARDENED_MIRKWOOD_PLACED_KEY = registerKey("hardened_mirkwood_placed");
    public static final ResourceKey<PlacedFeature> NATURAL_TREE_1_PLACED_KEY = registerKey("natural_tree_1_placed");
    public static final ResourceKey<PlacedFeature> NATURAL_TREE_2_PLACED_KEY = registerKey("natural_tree_2_placed");
    public static final ResourceKey<PlacedFeature> NATURAL_TREE_3_PLACED_KEY = registerKey("natural_tree_3_placed");
    public static final ResourceKey<PlacedFeature> CULUMALDA_PLACED_KEY = registerKey("culumalda_placed");
    public static final ResourceKey<PlacedFeature> LEBETHRON_PLACED_KEY = registerKey("lebethron_placed");
    public static final ResourceKey<PlacedFeature> FANGORNOAK_PLACED_KEY = registerKey("fangornoak_placed");
    public static final ResourceKey<PlacedFeature> DEADWOOD_PLACED_KEY = registerKey("deadwood_placed");
    public static final ResourceKey<PlacedFeature> DWARVEN_PLACED_KEY = registerKey("dwarven_placed");
    public static final ResourceKey<PlacedFeature> HARDENED_MALLORN_PLACED_KEY = registerKey("hardened_mallorn_placed");
    public static final ResourceKey<PlacedFeature> HARDENED_CULUMALDA_PLACED_KEY = registerKey("hardened_culumalda_placed");
    public static final ResourceKey<PlacedFeature> HARDENED_LEBETHRON_PLACED_KEY = registerKey("hardened_lebethron_placed");
    public static final ResourceKey<PlacedFeature> HARDENED_FANGORNOAK_PLACED_KEY = registerKey("hardened_fangornoak_placed");
    public static final ResourceKey<PlacedFeature> HARDENED_DWARVEN_PLACED_KEY = registerKey("hardened_dwarven_placed");
    public static final ResourceKey<PlacedFeature> OLDFORESTOAK_PLACED_KEY = registerKey("oldforestoak_placed");

    public static final ResourceKey<PlacedFeature> FLOWER_IRIS_PLACED_KEY = registerKey("flower_iris_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_SIMBELMYNE_PLACED_KEY = registerKey("flower_simbelmyne_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_MIRKWOOD_PLACED_KEY = registerKey("flower_mirkwood_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_ALFIRIN_PLACED_KEY = registerKey("flower_alfirin_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_ATHELAS_PLACED_KEY = registerKey("flower_athelas_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_NIPHREDIL_PLACED_KEY = registerKey("flower_niphredil_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_SWAMPMILKWEED_PLACED_KEY = registerKey("flower_swamp_milkweed_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_LILLYOFTHEVALLEY_PLACED_KEY = registerKey("flower_valley_lilly_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_ELANOR_PLACED_KEY = registerKey("flower_elanor_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_AEGLOS_PLACED_KEY = registerKey("flower_aeglos_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_LISSUIN_PLACED_KEY = registerKey("flower_lissuin_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_MALLOS_PLACED_KEY = registerKey("flower_mallos_placed");
    public static final ResourceKey<PlacedFeature> FLOWER_BRAMBLES_PLACED_KEY = registerKey("flower_brambles_placed");

    public static final ResourceKey<PlacedFeature> PLACED_PIPEWEED = registerKey("pipeweed_placed");
    public static final ResourceKey<PlacedFeature> PLACED_PIPEWEED_OLDTOBY = registerKey("pipeweed_oldtoby_placed");
    public static final ResourceKey<PlacedFeature> PLACED_PIPEWEED_SOUTHLINCH = registerKey("pipeweed_southlinch_placed");

    public static final ResourceKey<PlacedFeature> PLACED_DECAY_BLOOM_MUSHROOMS = registerKey("decay_bloom_mushrooms");
    public static final ResourceKey<PlacedFeature> PLACED_BLOOM_DECAY_MUSHROOMS = registerKey("bloom_decay_mushrooms");

    public static final ResourceKey<PlacedFeature> PLACED_FANGORN_FALLEN_LOG = registerKey("fangorn_fallen_log");
//    public static final ResourceKey<PlacedFeature> PLACED_DEADWOOD_FALLEN_LOG = registerKey("deadwood_fallen_log");
    public static final ResourceKey<PlacedFeature> PLACED_DEADWOOD_FALLEN_LOG = registerKey("deadwood_fallen_log");
    public static final ResourceKey<PlacedFeature> PLACED_MIRKWOOD_FALLEN_LOG = registerKey("mirkwood_fallen_log");
    public static final ResourceKey<PlacedFeature> PLACED_MALLORN_FALLEN_LOG = registerKey("mallorn_fallen_log");
    public static final ResourceKey<PlacedFeature> PLACED_LEBETHRON_FALLEN_LOG = registerKey("lebethron_fallen_log");
    public static final ResourceKey<PlacedFeature> PLACED_CULUMALDA_FALLEN_LOG = registerKey("culumalda_fallen_log");
    public static final ResourceKey<PlacedFeature> PLACED_DWARVEN_MAPLE_FALLEN_LOG = registerKey("dwarven_maple_fallen_log");

    public static final ResourceKey<PlacedFeature> PLACED_FANGORN_FALLEN_LEAVES = registerKey("fangorn_fallen_leaves");
    public static final ResourceKey<PlacedFeature> PLACED_MIRKWOOD_FALLEN_LEAVES = registerKey("mirkwood_fallen_leaves");
    public static final ResourceKey<PlacedFeature> PLACED_MALLORN_FALLEN_LEAVES = registerKey("mallorn_fallen_leaves");
    public static final ResourceKey<PlacedFeature> PLACED_CULUMALDA_FALLEN_LEAVES = registerKey("culumalda_fallen_leaves");
    public static final ResourceKey<PlacedFeature> PLACED_LEBETHRON_FALLEN_LEAVES = registerKey("lebethron_fallen_leaves");
    public static final ResourceKey<PlacedFeature> PLACED_DWARVEN_MAPLE_FALLEN_LEAVES = registerKey("dwarven_maple_fallen_leaves");

    public static final ResourceKey<PlacedFeature> PLACED_ROCKPILE = registerKey("rockpile");
    public static final ResourceKey<PlacedFeature> PLACED_STONE_SPIKE = registerKey("stone_spike");
    public static final ResourceKey<PlacedFeature> PLACED_MOUNTAIN_PEAK = registerKey("mountain_peak");
    public static final ResourceKey<PlacedFeature> PLACED_RANDOM_RUBBLE = registerKey("random_rubble");
    public static final ResourceKey<PlacedFeature> PLACED_WEBS = registerKey("webs");
    public static final ResourceKey<PlacedFeature> PLACED_STUMPS = registerKey("stumps");

    public static final ResourceKey<PlacedFeature> MITHRIL_ORE_PLACED_KEY = registerKey("mithril_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_MITHRIL_ORE_PLACED_KEY = registerKey("nether_mithril_ore_placed");
    public static final ResourceKey<PlacedFeature> END_MITHRIL_ORE_PLACED_KEY = registerKey("end_mithril_ore_placed");
    public static final ResourceKey<PlacedFeature> MORGULIRON_ORE_PLACED_KEY = registerKey("morguliron_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_MORGULIRON_ORE_PLACED_KEY = registerKey("nether_morguliron_ore_placed");
    public static final ResourceKey<PlacedFeature> END_MORGULIRON_ORE_PLACED_KEY = registerKey("end_morguliron_ore_placed");
    public static final ResourceKey<PlacedFeature> AMMOLITE_ORE_PLACED_KEY = registerKey("ammolite_ore_placed");
    public static final ResourceKey<PlacedFeature> NETHER_AMMOLITE_ORE_PLACED_KEY = registerKey("nether_ammolite_ore_placed");
    public static final ResourceKey<PlacedFeature> END_AMMOLITE_ORE_PLACED_KEY = registerKey("end_ammolite_ore_placed");

    public static final ResourceKey<PlacedFeature> PLACED_COAL_ORE = registerKey("legacy_coal_ore");
    public static final ResourceKey<PlacedFeature> PLACED_IRON_ORE = registerKey("legacy_iron_ore");
    public static final ResourceKey<PlacedFeature> PLACED_GOLD_ORE = registerKey("legacy_gold_ore");
    public static final ResourceKey<PlacedFeature> PLACED_REDSTONE_ORE = registerKey("legacy_redstone_ore");
    public static final ResourceKey<PlacedFeature> PLACED_DIAMOND_ORE = registerKey("legacy_diamond_ore");
    public static final ResourceKey<PlacedFeature> PLACED_LAPIS_ORE = registerKey("legacy_lapis_ore");
    public static final ResourceKey<PlacedFeature> PLACED_COPPER_ORE = registerKey("legacy_copper_ore");
    public static final ResourceKey<PlacedFeature> MOUNTAIN_STONE_PLACED_KEY = registerKey("mountain_stone_placed");

    public static final ResourceKey<PlacedFeature> PLACED_SMALL_GRANITE = registerKey("small_granite");
    public static final ResourceKey<PlacedFeature> PLACED_SMALL_DIORITE = registerKey("small_diorite");
    public static final ResourceKey<PlacedFeature> PLACED_SMALL_ANDESITE = registerKey("small_andesite");
    public static final ResourceKey<PlacedFeature> PLACED_WOOD_ROOTS_SPREAD = registerKey("wood_roots");
    public static final ResourceKey<PlacedFeature> PLACED_PLANT_ROOTS = registerKey("plant_roots");
    public static final ResourceKey<PlacedFeature> PLACED_MUD_SPLATTER = registerKey("mud_splatter");
    public static final ResourceKey<PlacedFeature> PLACED_NURN_LAKE = registerKey("nurn_lake");
    public static final ResourceKey<PlacedFeature> PLACED_DEAD_BODIES = registerKey("dead_bodies");
    public static final ResourceKey<PlacedFeature> PLACED_MARSH_POOLS = registerKey("marsh_pools");
    public static final ResourceKey<PlacedFeature> PLACED_ANGMAR_FIELDS = registerKey("angmar_fields");
    public static final ResourceKey<PlacedFeature> PLACED_ANGMAR_PINES = registerKey("angmar_pines");
    public static final ResourceKey<PlacedFeature> PLACED_DRAGON_CRATERS = registerKey("dragon_craters");
    public static final ResourceKey<PlacedFeature> PLACED_DRAGON_CAVERNS = registerKey("dragon_caverns");

    public static final ResourceKey<PlacedFeature> PLACED_RIVERBED_CLAY = registerKey("riverbed_clay");
    public static final ResourceKey<PlacedFeature> PLACED_RIVERBED_GRAVEL = registerKey("riverbed_gravel");
    public static final ResourceKey<PlacedFeature> PLACED_SHORE_SAND = registerKey("shore_sand");
    public static final ResourceKey<PlacedFeature> PLACED_RIVERBED_ROCKS = registerKey("riverbed_rocks");
    public static final ResourceKey<PlacedFeature> PLACED_SEAGRASS = registerKey("seagrass");
    public static final ResourceKey<PlacedFeature> PLACED_TALL_SEAGRASS = registerKey("tall_seagrass");
    public static final ResourceKey<PlacedFeature> PLACED_KELP = registerKey("kelp");
    public static final ResourceKey<PlacedFeature> PLACED_SEA_PICKLE = registerKey("sea_pickle");
    public static final ResourceKey<PlacedFeature> PLACED_WATERLILY = registerKey("waterlily");
    public static final ResourceKey<PlacedFeature> PLACED_SHORE_REEDS = registerKey("shore_reeds");
    public static final ResourceKey<PlacedFeature> PLACED_RIVER_REEDS = registerKey("river_reeds");
    public static final ResourceKey<PlacedFeature> PLACED_SWAMP_TREES = registerKey("swamp_trees");
    public static final ResourceKey<PlacedFeature> PLACED_MARSH_GRASS = registerKey("marsh_grass");
    public static final ResourceKey<PlacedFeature> PLACED_MARSH_FLOWERS = registerKey("marsh_flowers");
    public static final ResourceKey<PlacedFeature> PLACED_DEAD_BUSH = registerKey("dead_bush");
    public static final ResourceKey<PlacedFeature> PLACED_MARSH_BROWN_MUSHROOMS = registerKey("marsh_brown_mushrooms");
    public static final ResourceKey<PlacedFeature> PLACED_MARSH_RED_MUSHROOMS = registerKey("marsh_red_mushrooms");
    public static final ResourceKey<PlacedFeature> PLACED_PUMPKINS = registerKey("pumpkins");

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(MODID, name));
    }

    /**
     * One of vanilla's configured features, asked for by its own name.
     * <p>
     * The plants that grow in water are vanilla's own work and worth borrowing: seagrass, kelp and the pickle each
     * know how deep they will grow and how they spread, and none of it cares whose biome they are in. Seagrass comes
     * in three heights named for their length rather than by species - {@code seagrass_short}, {@code _mid} and
     * {@code _tall} - so the short one is the bed and the tall one the stands above it.
     * <p>
     * What may not be borrowed is the <em>placed</em> feature, because Arda keeps only features named in the mod's
     * namespace: the configured feature is asked for here and given a placement of the mod's own.
     */
    private static ResourceKey<ConfiguredFeature<?, ?>> configured(String path) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.withDefaultNamespace(path));
    }

    private static ImmutableList.Builder<PlacementModifier> tolkienFeatureCheckArea(AvoidLandmarkModifier filter, int rarity, PlacementModifier... extra) {
        return ImmutableList.<PlacementModifier>builder().add(extra).add(filter, RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome());
    }

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> features = context.lookup(Registries.CONFIGURED_FEATURE);

        // Reeds stand in beds along the water, so they are placed in clumps the way the flowers are. The origin is the
        // ocean floor rather than the surface height, so the survival test sees the water beside the bank instead of
        // the air above it: the same reason sugar cane grows on the shore and not in the middle of a meadow.
        context.register(REEDS_PLACED_KEY, new PlacedFeature(features.getOrThrow(REEDS_KEY), List.of(
                RarityFilter.onAverageOnceEvery(2),
                InSquarePlacement.spread(),
                net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG),
                CountPlacement.of(40),
                net.minecraft.world.level.levelgen.placement.BlockPredicateFilter.forPredicate(net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate.wouldSurvive(TolkienBlocks.REED.get().defaultBlockState(), net.minecraft.core.BlockPos.ZERO)),
                BiomeFilter.biome())));
        context.register(PINE_PLACED_KEY, new PlacedFeature(features.getOrThrow(PINE_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1f, 1), Blocks.SPRUCE_SAPLING)));
        context.register(HOLLY_PLACED_KEY, new PlacedFeature(features.getOrThrow(HOLLY_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1f, 1), Blocks.OAK_SAPLING)));
        context.register(CYPRESS_PLACED_KEY, new PlacedFeature(features.getOrThrow(CYPRESS_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1f, 1), Blocks.OAK_SAPLING)));
        context.register(MALLORN_PLACED_KEY, new PlacedFeature(features.getOrThrow(MALLORN_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_MALLORN.get())));
        context.register(HARDENED_MALLORN_PLACED_KEY, new PlacedFeature(features.getOrThrow(HARDENED_MALLORN_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_MALLORN.get())));
        context.register(MIRKWOOD_PLACED_KEY, new PlacedFeature(features.getOrThrow(MIRKWOOD_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_MIRKWOOD.get())));
        context.register(HARDENED_MIRKWOOD_PLACED_KEY, new PlacedFeature(features.getOrThrow(HARDENED_MIRKWOOD_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(80, 0.1f, 2),
                        TolkienBlocks.SAPLING_MIRKWOOD.get())));
        context.register(CULUMALDA_PLACED_KEY, new PlacedFeature(features.getOrThrow(CULUMALDA_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_CULUMALDA.get())));
        context.register(HARDENED_CULUMALDA_PLACED_KEY, new PlacedFeature(features.getOrThrow(HARDENED_CULUMALDA_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_CULUMALDA.get())));
        context.register(LEBETHRON_PLACED_KEY, new PlacedFeature(features.getOrThrow(LEBETHRON_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_LEBETHRON.get())));
        context.register(HARDENED_LEBETHRON_PLACED_KEY, new PlacedFeature(features.getOrThrow(HARDENED_LEBETHRON_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2),
                        TolkienBlocks.SAPLING_LEBETHRON.get())));
        context.register(FANGORNOAK_PLACED_KEY, new PlacedFeature(features.getOrThrow(FANGORNOAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(25, 0.1f, 2),
                        TolkienBlocks.SAPLING_FANGORNOAK.get())));
        context.register(HARDENED_FANGORNOAK_PLACED_KEY, new PlacedFeature(features.getOrThrow(HARDENED_FANGORNOAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(25, 0.1f, 2),
                        TolkienBlocks.SAPLING_FANGORNOAK.get())));
        // Dead trees stand on bare rock as well as soil, which is why this one does not go through the
        // sapling overload: that filter only lets a tree place where the sapling itself would survive.
        context.register(DEADWOOD_PLACED_KEY, new PlacedFeature(features.getOrThrow(DEADWOOD_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.1f, 2))));
        context.register(DWARVEN_PLACED_KEY, new PlacedFeature(features.getOrThrow(DWARVEN_MAPLE_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 2),
                        TolkienBlocks.SAPLING_DWARVEN_MAPLE.get())));
        context.register(HARDENED_DWARVEN_PLACED_KEY, new PlacedFeature(features.getOrThrow(HARDENED_DWARVEN_MAPLE_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 2),
                        TolkienBlocks.SAPLING_DWARVEN_MAPLE.get())));
        context.register(OLDFORESTOAK_PLACED_KEY, new PlacedFeature(features.getOrThrow(OLDFORESTOAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(35, 0.1f, 2),
                        Blocks.DARK_OAK_SAPLING)));

        // The default trees, weighted the way a wood's own trees are: the first is what the wood is mostly made of,
        // the second is a tree in every few, and the third is the one worth walking to. They are oaks, so they are
        // tested against an oak sapling - which is the ground rule, soil below and room above, and not a species.
        // Without it a tree takes whatever the heightmap calls the surface for its ground, and that heightmap reads
        // logs: a wood grown with no soil test climbed its own trunks, tree standing on tree, to y 319.
        context.register(NATURAL_TREE_1_PLACED_KEY, new PlacedFeature(features.getOrThrow(NATURAL_TREE_1_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(60, 0.1f, 2), Blocks.OAK_SAPLING)));
        context.register(NATURAL_TREE_2_PLACED_KEY, new PlacedFeature(features.getOrThrow(NATURAL_TREE_2_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(8, 0.1f, 2), Blocks.OAK_SAPLING)));
        context.register(NATURAL_TREE_3_PLACED_KEY, new PlacedFeature(features.getOrThrow(NATURAL_TREE_3_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1f, 2), Blocks.OAK_SAPLING)));

        context.register(MITHRIL_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(OVERWORLD_ORE_MITHRIL_KEY),
                TolkienOrePlacement.commonOrePlacement(25, HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(16)))));
        context.register(NETHER_MITHRIL_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(NETHER_ORE_MITHRIL_KEY),
                TolkienOrePlacement.commonOrePlacement(25, HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(16)))));
        context.register(END_MITHRIL_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(END_ORE_MITHRIL_KEY),
                TolkienOrePlacement.commonOrePlacement(25, HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(16)))));
        context.register(MORGULIRON_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(OVERWORLD_ORE_MORGULIRON_KEY),
                TolkienOrePlacement.commonOrePlacement(50, HeightRangePlacement.triangle(VerticalAnchor.absolute(0), VerticalAnchor.absolute(80)))));
        context.register(NETHER_MORGULIRON_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(NETHER_ORE_MORGULIRON_KEY),
                TolkienOrePlacement.commonOrePlacement(50, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(80)))));
        context.register(END_MORGULIRON_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(END_ORE_MORGULIRON_KEY),
                TolkienOrePlacement.commonOrePlacement(50, HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(80)))));
        context.register(AMMOLITE_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(OVERWORLD_ORE_AMMOLITE_KEY),
                TolkienOrePlacement.commonOrePlacement(100, HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(480)))));
        context.register(NETHER_AMMOLITE_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(NETHER_ORE_AMMOLITE_KEY),
                TolkienOrePlacement.commonOrePlacement(100, HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(480)))));
        context.register(END_AMMOLITE_ORE_PLACED_KEY, new PlacedFeature(features.getOrThrow(END_ORE_AMMOLITE_KEY),
                TolkienOrePlacement.commonOrePlacement(100, HeightRangePlacement.uniform(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(480)))));

        context.register(PLACED_COAL_ORE, new PlacedFeature(features.getOrThrow(COAL_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(127)), InSquarePlacement.spread(), CountPlacement.of(20), BiomeFilter.biome()).build()));
        context.register(PLACED_IRON_ORE, new PlacedFeature(features.getOrThrow(IRON_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(63)), InSquarePlacement.spread(), CountPlacement.of(20), BiomeFilter.biome()).build()));
        context.register(PLACED_GOLD_ORE, new PlacedFeature(features.getOrThrow(GOLD_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(31)), InSquarePlacement.spread(), CountPlacement.of(2), BiomeFilter.biome()).build()));
        context.register(PLACED_REDSTONE_ORE, new PlacedFeature(features.getOrThrow(REDSTONE_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)), InSquarePlacement.spread(), CountPlacement.of(8), BiomeFilter.biome()).build()));
        context.register(PLACED_DIAMOND_ORE, new PlacedFeature(features.getOrThrow(DIAMOND_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)), InSquarePlacement.spread(), BiomeFilter.biome()).build()));
        context.register(PLACED_LAPIS_ORE, new PlacedFeature(features.getOrThrow(LAPIS_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(30)), InSquarePlacement.spread(), CountPlacement.of(2), BiomeFilter.biome()).build()));
        context.register(PLACED_COPPER_ORE, new PlacedFeature(features.getOrThrow(COPPER_ORE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(96)), InSquarePlacement.spread(), CountPlacement.of(6), BiomeFilter.biome()).build()));
        context.register(MOUNTAIN_STONE_PLACED_KEY, new PlacedFeature(features.getOrThrow(MOUNTAIN_STONE_BLOB),
                TolkienOrePlacement.commonOrePlacement(16, HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(128)))));

        context.register(FLOWER_IRIS_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_IRIS_KEY), 10));
        context.register(FLOWER_SIMBELMYNE_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_SIMBELMYNE_KEY), 64));
        context.register(FLOWER_MIRKWOOD_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_MIRKWOOD_KEY), 96));
        context.register(FLOWER_ALFIRIN_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_ALFIRIN_KEY), 80));
        context.register(FLOWER_ATHELAS_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_ATHELAS_KEY), 64));
        context.register(FLOWER_NIPHREDIL_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_NIPHREDIL_KEY), 64));
        context.register(FLOWER_SWAMPMILKWEED_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_SWAMPMILKWEED_KEY), 96));
        context.register(FLOWER_LILLYOFTHEVALLEY_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_LILLYOFTHEVALLEY_KEY), 96));
        context.register(FLOWER_ELANOR_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_ELANOR_KEY), 96));
        context.register(FLOWER_AEGLOS_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_AEGLOS_KEY), 224));
        context.register(FLOWER_LISSUIN_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_LISSUIN_KEY), 96));
        context.register(FLOWER_MALLOS_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_MALLOS_KEY), 64));
        context.register(FLOWER_BRAMBLES_PLACED_KEY, flowerClumps(features.getOrThrow(FLOWER_BRAMBLES_KEY), 96));

        // The common leaf is the commonest plant; the two finer strains are found in fewer patches.
        context.register(PLACED_PIPEWEED, wildPipeweed(features.getOrThrow(PIPEWEED_KEY), 2));
        context.register(PLACED_PIPEWEED_OLDTOBY, wildPipeweed(features.getOrThrow(PIPEWEED_OLDTOBY_KEY), 6));
        context.register(PLACED_PIPEWEED_SOUTHLINCH, wildPipeweed(features.getOrThrow(PIPEWEED_SOUTHLINCH_KEY), 10));

        context.register(PLACED_DECAY_BLOOM_MUSHROOMS, new PlacedFeature(features.getOrThrow(DECAY_BLOOM_MUSHROOMS), ImmutableList.<PlacementModifier>builder().add(PlacementUtils.HEIGHTMAP_WORLD_SURFACE, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)), CountPlacement.of(3), AvoidLandmarkModifier.checkUnderground(), BiomeFilter.biome()).build()));
        context.register(PLACED_BLOOM_DECAY_MUSHROOMS, new PlacedFeature(features.getOrThrow(BLOOM_DECAY_MUSHROOMS), ImmutableList.<PlacementModifier>builder().add(PlacementUtils.HEIGHTMAP_WORLD_SURFACE, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)), CountPlacement.of(3), AvoidLandmarkModifier.checkUnderground(), BiomeFilter.biome()).build()));

        context.register(PLACED_MALLORN_FALLEN_LOG, new PlacedFeature(features.getOrThrow(MALLORN_LOG), List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(PLACED_MIRKWOOD_FALLEN_LOG, new PlacedFeature(features.getOrThrow(MIRKWOOD_LOG), List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(PLACED_CULUMALDA_FALLEN_LOG, new PlacedFeature(features.getOrThrow(CULUMALDA_LOG), List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(PLACED_LEBETHRON_FALLEN_LOG, new PlacedFeature(features.getOrThrow(LEBETHRON_LOG), List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(PLACED_FANGORN_FALLEN_LOG, new PlacedFeature(features.getOrThrow(FANGORNOAK_LOG), List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(PLACED_DEADWOOD_FALLEN_LOG, new PlacedFeature(features.getOrThrow(DEADWOOD_LOG), List.of(RarityFilter.onAverageOnceEvery(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(PLACED_DWARVEN_MAPLE_FALLEN_LOG, new PlacedFeature(features.getOrThrow(DWARVEN_LOG), List.of(RarityFilter.onAverageOnceEvery(3), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));

        context.register(PLACED_MALLORN_FALLEN_LEAVES, new PlacedFeature(features.getOrThrow(MALLORN_FALLEN_LEAVES), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkSurface(), 1).build()));
        context.register(PLACED_MIRKWOOD_FALLEN_LEAVES, new PlacedFeature(features.getOrThrow(MIRKWOOD_FALLEN_LEAVES), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkSurface(), 1).build()));
        context.register(PLACED_CULUMALDA_FALLEN_LEAVES, new PlacedFeature(features.getOrThrow(CULUMALDA_FALLEN_LEAVES), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkSurface(), 1).build()));
        context.register(PLACED_LEBETHRON_FALLEN_LEAVES, new PlacedFeature(features.getOrThrow(LEBETHRON_FALLEN_LEAVES), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkSurface(), 1).build()));
        context.register(PLACED_FANGORN_FALLEN_LEAVES, new PlacedFeature(features.getOrThrow(FANGORNOAK_FALLEN_LEAVES), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkSurface(), 1).build()));
        context.register(PLACED_DWARVEN_MAPLE_FALLEN_LEAVES, new PlacedFeature(features.getOrThrow(DWARVEN_MAPLE_FALLEN_LEAVES), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkSurface(), 1).build()));

        context.register(PLACED_ROCKPILE, new PlacedFeature(features.getOrThrow(ROCK_PILE), ImmutableList.<PlacementModifier>builder().add(PlacementUtils.HEIGHTMAP_WORLD_SURFACE, CountPlacement.of(6), InSquarePlacement.spread(), BiomeFilter.biome()).build()));
        context.register(PLACED_RANDOM_RUBBLE, new PlacedFeature(features.getOrThrow(RANDOM_RUBBLE), ImmutableList.<PlacementModifier>builder().add(PlacementUtils.HEIGHTMAP_WORLD_SURFACE, CountPlacement.of(6), InSquarePlacement.spread(), BiomeFilter.biome()).build()));
        context.register(PLACED_STONE_SPIKE, new PlacedFeature(features.getOrThrow(STONE_SPIKE), ImmutableList.<PlacementModifier>builder().add(RarityFilter.onAverageOnceEvery(6), CountPlacement.of(UniformInt.of(1, 2)), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()).build()));
        // One summit every two dozen chunks or so (was one in twelve until the owner asked for half
        // as many, 21 December 2026): frequent enough that the range reads as a range, rare enough
        // that the slopes between them keep their shape.
        context.register(PLACED_MOUNTAIN_PEAK, new PlacedFeature(features.getOrThrow(MOUNTAIN_PEAK), ImmutableList.<PlacementModifier>builder().add(RarityFilter.onAverageOnceEvery(24), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()).build()));
        // HEIGHTMAP is MOTION_BLOCKING, which is primed at the start of feature placement and kept
        // up to date as features place blocks, so under a canopy it reads the top of the tree.
        // HEIGHTMAP_WORLD_SURFACE reads the worldgen heightmap instead, which is only ever the
        // terrain and would leave every web trying to hang off bare ground.
        context.register(PLACED_WEBS, new PlacedFeature(features.getOrThrow(WEBS), ImmutableList.<PlacementModifier>builder().add(CountPlacement.of(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome()).build()));
        context.register(PLACED_STUMPS, new PlacedFeature(features.getOrThrow(STUMPS), ImmutableList.<PlacementModifier>builder().add(RarityFilter.onAverageOnceEvery(6), CountPlacement.of(UniformInt.of(1, 2)), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()).build()));

        context.register(PLACED_SMALL_GRANITE, new PlacedFeature(features.getOrThrow(SMALL_GRANITE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(64)), RarityFilter.onAverageOnceEvery(10), InSquarePlacement.spread(), CountPlacement.of(5), BiomeFilter.biome()).build()));
        context.register(PLACED_SMALL_DIORITE, new PlacedFeature(features.getOrThrow(SMALL_DIORITE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(64)), RarityFilter.onAverageOnceEvery(10), InSquarePlacement.spread(), CountPlacement.of(5), BiomeFilter.biome()).build()));
        context.register(PLACED_SMALL_ANDESITE, new PlacedFeature(features.getOrThrow(SMALL_ANDESITE), ImmutableList.<PlacementModifier>builder().add(HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(64)), RarityFilter.onAverageOnceEvery(10), InSquarePlacement.spread(), CountPlacement.of(5), BiomeFilter.biome()).build()));
        context.register(PLACED_WOOD_ROOTS_SPREAD, new PlacedFeature(features.getOrThrow(WOOD_ROOTS_SPREAD), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkUnderground(), 40, HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(0))).build()));
        context.register(PLACED_PLANT_ROOTS, new PlacedFeature(features.getOrThrow(PLANT_ROOTS), tolkienFeatureCheckArea(AvoidLandmarkModifier.checkUnderground(), 1, CountPlacement.of(4), HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(10))).build()));
        context.register(PLACED_MUD_SPLATTER, new PlacedFeature(features.getOrThrow(MUD_SPLATTER), List.of(CountPlacement.of(1), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())));
        // A lake attempt fails often, because the site has to be level, so early attempts were
        // generous and the biome came out crowded: one attempt every eighteen chunks leaves the
        // lowland with the occasional lake rather than a chain of them.
        context.register(PLACED_NURN_LAKE, new PlacedFeature(features.getOrThrow(NURN_LAKE), List.of(RarityFilter.onAverageOnceEvery(18), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome())));
        // Two tries a chunk, on the sea's own floor rather than on the surface: the feature refuses any
        // column whose bed is dry or whose water is too shallow, so the marsh gets its dead only where
        // the drawing puts water and the bank stays empty.
        context.register(PLACED_DEAD_BODIES, new PlacedFeature(features.getOrThrow(DEAD_BODIES_KEY), List.of(CountPlacement.of(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        // Zero to four pools a chunk, average two, dug into the ground the marsh stands on. A varied count
        // per chunk breaks the grid a fixed two a chunk made. A pool is water the bodies laid later
        // in the same chunk can be found in, which is why neither the drawing nor the mask had to be cut.
        context.register(PLACED_MARSH_POOLS, new PlacedFeature(features.getOrThrow(MARSH_POOL_KEY), List.of(CountPlacement.of(UniformInt.of(0, 4)), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())));
        // Dragon territory's ground scars: craters are common enough to read as old strikes, and a
        // hollowed cavern is a rare landmark. Both are attached to the dragon territory.
        context.register(PLACED_DRAGON_CRATERS, new PlacedFeature(features.getOrThrow(DRAGON_CRATER_KEY), List.of(RarityFilter.onAverageOnceEvery(12), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())));
        context.register(PLACED_DRAGON_CAVERNS, new PlacedFeature(features.getOrThrow(DRAGON_CAVERN_KEY), List.of(RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_TOP_SOLID, BiomeFilter.biome())));

        // The Fasachs' fields and the pine belts above them are placed across the whole of Angmar and kept
        // to their own rectangle by DistrictModifier: a country is half a kilometre a cell and cannot be
        // cut that finely. A field is 24 to 40 across and refuses a slope, so one attempt every other
        // chunk fills a belt with fields and leaves the slopes between them to the broom.
        context.register(PLACED_ANGMAR_FIELDS, new PlacedFeature(features.getOrThrow(ANGMAR_FIELD_KEY),
                List.of(RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID, DistrictModifier.fasach(), BiomeFilter.biome())));
        // The mod's own pine - spruce trunk, pine needles, the northern conifer - at the density a stand is
        // planted at, with vanilla's tree placement and the belt asked for last.
        List<PlacementModifier> pines = new ArrayList<>(VegetationPlacements.treePlacement(
                PlacementUtils.countExtra(6, 0.1F, 1), Blocks.SPRUCE_SAPLING));
        pines.add(DistrictModifier.pines());
        context.register(PLACED_ANGMAR_PINES, new PlacedFeature(features.getOrThrow(PINE_KEY), pines));

        // The water's own furnish, registered here because Arda grows nothing that is not the mod's own: a
        // placed feature borrowed from vanilla's lists is stripped out of the biome data by
        // TolkienBiomeGenerationSettings, which is what left every lake and river bare after the water's
        // vanilla lists were taken out of them. The configured feature under each of these is still vanilla's -
        // it is the *placement* that has to carry the mod's name, and the placement is where the differences
        // between a stream and a sea are decided.
        //
        // The bed is laid first, because it is the ground the rest stands on: a disk of clay, gravel or sand in
        // the floor of the water, which is the reference's riverbed layer done as a feature rather than as a
        // painted surface. Vanilla's own soft disks are placed at this step in the overworld, so they are placed
        // here too, and a column whose bed is neither soil nor rock simply refuses the disk and keeps its ground.
        context.register(PLACED_RIVERBED_CLAY, new PlacedFeature(features.getOrThrow(MiscOverworldFeatures.DISK_CLAY),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        context.register(PLACED_RIVERBED_GRAVEL, new PlacedFeature(features.getOrThrow(MiscOverworldFeatures.DISK_GRAVEL),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        // Sand is the third bed and the first shore: an ocean floor of sand is a shore where the water runs
        // shallow, and the same feature on a bank that is one block under the surface is the beach the
        // reference's spray can was for.
        context.register(PLACED_SHORE_SAND, new PlacedFeature(features.getOrThrow(MiscOverworldFeatures.DISK_SAND),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        // Pebbles and boulders on the bed, the reference's underwater rocks: the same pile the crags are
        // strewn with, laid on the floor of the water rather than on the world's surface, and rare enough that
        // a river is a river between them.
        context.register(PLACED_RIVERBED_ROCKS, new PlacedFeature(features.getOrThrow(ROCK_PILE),
                List.of(RarityFilter.onAverageOnceEvery(6), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));

        // What grows in the water. Every one of these is placed on the ocean floor and refuses the column if
        // the water over it is too shallow, so the depth bands the reference carved by hand - a stream two or
        // three deep, a river four or five, a sea six to eight - need no band here: the feature reads the
        // depth it is actually in. That is why one set serves all ten water biomes.
        context.register(PLACED_SEAGRASS, new PlacedFeature(features.getOrThrow(configured("seagrass_short")),
                List.of(CountPlacement.of(24), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        context.register(PLACED_TALL_SEAGRASS, new PlacedFeature(features.getOrThrow(configured("seagrass_tall")),
                List.of(CountPlacement.of(6), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        // Kelp is the deep water's own: it will not take where the bed is nearer than a few blocks of the
        // surface, so a stream keeps none and a sea is a forest.
        context.register(PLACED_KELP, new PlacedFeature(features.getOrThrow(configured("kelp")),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));
        context.register(PLACED_SEA_PICKLE, new PlacedFeature(features.getOrThrow(configured("sea_pickle")),
                List.of(RarityFilter.onAverageOnceEvery(4), CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome())));

        // And what floats or stands at the edge. A lily pad is placed on the surface rather than the floor,
        // which is what HEIGHTMAP reads once the water is there; reeds are placed on the land, and the cane
        // feature itself refuses any column without water beside it, so the highest count still only reeds
        // the water's edge.
        //
        // The cane is also refused the water itself. Arda's drawn rivers hand WORLD_SURFACE a bed rather than a
        // surface - the height the generator kept is the ground it laid, not the water it filled over it - so a
        // cane placed on that height starts on the riverbed, and the feature finds sand under it and water beside
        // it and grows up through the water. A river came out standing full of reeds, which is a marsh's look and
        // not a river's. The filter tests the block it is about to stand in: air on a bank, water in the middle of
        // the channel, and only the first is reeded.
        // The fen's plants. These are vanilla's configured features - the grass, the swamp flowers, the dead bush, the
        // two mushrooms and the pumpkin are the same plants they always were - but each is placed by a feature the mod
        // names, because a biome that lists a vanilla placed feature has it stripped straight back out again and grows
        // nothing. The modifiers below are vanilla's own lists, copied in order and in full.
        context.register(PLACED_MARSH_GRASS, new PlacedFeature(features.getOrThrow(configured("grass")),
                List.of(CountPlacement.of(5), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome(), CountPlacement.of(32),
                        RandomOffsetPlacement.of(TrapezoidInt.of(-7, 7, 0), TrapezoidInt.of(-3, 3, 0)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, Blocks.AIR)))));
        context.register(PLACED_MARSH_FLOWERS, new PlacedFeature(features.getOrThrow(configured("flower_swamp")),
                List.of(RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP,
                        BiomeFilter.biome(), CountPlacement.of(64),
                        RandomOffsetPlacement.of(TrapezoidInt.of(-6, 6, 0), TrapezoidInt.of(-2, 2, 0)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, Blocks.AIR)))));
        context.register(PLACED_DEAD_BUSH, new PlacedFeature(features.getOrThrow(configured("dead_bush")),
                List.of(InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome(),
                        CountPlacement.of(4),
                        RandomOffsetPlacement.of(TrapezoidInt.of(-7, 7, 0), TrapezoidInt.of(-3, 3, 0)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, Blocks.AIR)))));
        context.register(PLACED_MARSH_BROWN_MUSHROOMS, new PlacedFeature(features.getOrThrow(configured("brown_mushroom")),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome(),
                        CountPlacement.of(96),
                        RandomOffsetPlacement.of(TrapezoidInt.of(-7, 7, 0), TrapezoidInt.of(-3, 3, 0)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, Blocks.AIR)))));
        context.register(PLACED_MARSH_RED_MUSHROOMS, new PlacedFeature(features.getOrThrow(configured("red_mushroom")),
                List.of(RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP,
                        BiomeFilter.biome(), CountPlacement.of(96),
                        RandomOffsetPlacement.of(TrapezoidInt.of(-7, 7, 0), TrapezoidInt.of(-3, 3, 0)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(BlockPos.ZERO, Blocks.AIR)))));
        // The pumpkin is vanilla's one test with a second clause: air to stand in and grass under it, so a marsh
        // pumpkin is never on mud or in a pool.
        context.register(PLACED_PUMPKINS, new PlacedFeature(features.getOrThrow(configured("pumpkin")),
                List.of(RarityFilter.onAverageOnceEvery(300), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP,
                        BiomeFilter.biome(), CountPlacement.of(96),
                        RandomOffsetPlacement.of(TrapezoidInt.of(-7, 7, 0), TrapezoidInt.of(-3, 3, 0)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                BlockPredicate.matchesBlocks(BlockPos.ZERO, Blocks.AIR),
                                BlockPredicate.matchesBlocks(BlockPos.ZERO.below(), Blocks.GRASS_BLOCK))))));
        // The fen's trees, which are vanilla's swamp oak planted exactly the way vanilla plants it: a weighted
        // two or three a chunk, in square, on the ocean floor through no more than two blocks of water, and only
        // where an oak sapling itself would stand - which is what keeps a tree out of a pool, off the reeds and off
        // another tree's trunk. Only the feature's name had to change. Vanilla's `trees_swamp` is another world's
        // list, and Arda keeps only the features it names itself, so the marsh asking for vanilla's left both fens
        // with no trees in their data at all.
        context.register(PLACED_SWAMP_TREES, new PlacedFeature(features.getOrThrow(configured("swamp_oak")),
                List.of(CountPlacement.of(new WeightedListInt(WeightedList.<IntProvider>builder()
                                .add(ConstantInt.of(2), 9).add(ConstantInt.of(3), 1).build())),
                        InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(2),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome(),
                        BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(
                                Blocks.OAK_SAPLING.defaultBlockState(), BlockPos.ZERO)))));
        context.register(PLACED_WATERLILY, new PlacedFeature(features.getOrThrow(configured("waterlily")),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        // And the cane has to be able to stand where it is put, which is a different question from what the column
        // reads. Refusing water at the position leaves two ways to be wrong: a column read above a channel passes the
        // refusal and is placed, and a position at the bed is soil with water round it, which the cane's own survival
        // test accepts - cane standing in the water it was meant to keep out of. Asking the cane itself is the fix:
        // soil under the position and water beside it, and never a position that is water.
        context.register(PLACED_SHORE_REEDS, new PlacedFeature(features.getOrThrow(configured("sugar_cane")),
                List.of(CountPlacement.of(12), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.matchesBlocks(Blocks.WATER))),
                        BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.SUGAR_CANE.defaultBlockState(),
                                BlockPos.ZERO)),
                        BiomeFilter.biome())));
        // And the mod's own reeds stand among that cane at the same edges: the same refusal of a water column and the
        // same wouldSurvive at the bank, at the mod's reed rather than vanilla's cane. The Gladden's beds are the
        // dense ones (forty a chunk, in clumps); these are the loose stands a river carries along its course.
        context.register(PLACED_RIVER_REEDS, new PlacedFeature(features.getOrThrow(REEDS_KEY),
                List.of(CountPlacement.of(8), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(BlockPredicate.not(BlockPredicate.matchesBlocks(Blocks.WATER))),
                        BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(TolkienBlocks.REED.get().defaultBlockState(),
                                BlockPos.ZERO)),
                        BiomeFilter.biome())));
    }

    /**
     * A flower's clumps.
     * <p>
     * Every flower in the mod is placed the same way: once a chunk's roll comes up, one burst of
     * attempts is made at a single column and spread over the ground around it, so what a player sees
     * is a patch rather than an even scatter. The roll is the same for all of them - a clump every
     * other chunk - and the attempts differ instead, because a patch is only as full as the ground
     * under it allows: a meadow keeps most attempts, while a mountainside, a downs of bare earth or a
     * dark wood keeps few and is given correspondingly more, so their patches come out as full as the
     * meadows'. These counts were measured in single-biome worlds rather than guessed; a flower whose
     * biome changes its ground should be re-measured rather than nudged.
     */
    /**
     * A patch of wild pipe-weed. It is scattered over the meadow rather than laid out in a bed, so the
     * tries spread across the chunk and wander a little from where they land. The spread is sideways
     * only: a plant has to sit one above the ground it stands on, so asking the offset to lift it as
     * well puts most of the tries inside the soil or in the air above it, where none of them take.
     */
    private static PlacedFeature wildPipeweed(Holder<ConfiguredFeature<?, ?>> feature, int rarity) {
        return new PlacedFeature(feature, List.of(
                RarityFilter.onAverageOnceEvery(rarity),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                CountPlacement.of(24),
                RandomOffsetPlacement.ofTriangle(6, 0),
                BiomeFilter.biome()));
    }

    private static PlacedFeature flowerClumps(Holder<ConfiguredFeature<?, ?>> feature, int attempts) {
        return new PlacedFeature(feature, List.of(
                RarityFilter.onAverageOnceEvery(2),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                CountPlacement.of(attempts),
                RandomOffsetPlacement.ofTriangle(7, 3),
                BiomeFilter.biome()));
    }
}
