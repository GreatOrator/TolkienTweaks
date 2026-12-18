package com.greatorator.tolkienmobs.world.components.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * A hollowed dragon cavern: one enormous, high-ceilinged chamber reached from the surface by a
 * wide, irregular shaft.
 * <p>
 * The chamber is drawn with a flat floor, a domed ceiling and a seeded, lobed outline. Its floor
 * stands deep enough under the lowest ground of the site that at least three blocks of rock stay
 * over the highest part of the ceiling. The shaft is at least eighteen blocks across at its
 * narrowest, and the chamber is wider still, so a dragon's sixteen-by-eight hitbox can fly or
 * walk in and turn around inside.
 * <p>
 * This is a feature rather than a world carver on purpose. Arda's carvers run before features
 * and {@code ArdaChunkGenerator.seal} puts rock and water back over any opening a carver leaves
 * within eight blocks of the surface, so a carver's mouth would be plugged. A feature runs after
 * the seal and can cut the ground cleanly.
 * <p>
 * The chamber and its shaft are anchored in the chunk being decorated; their outlines are kept
 * inside the one-neighbour write window that feature placement allows, and the whole site is
 * checked for water, claimed blocks and roof thickness before a single block changes.
 */
public class DragonCavernFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_RADIUS = 11;
    private static final int MAX_RADIUS = 15;
    /** Clear height at the middle of the chamber, floor to ceiling. */
    private static final int MIN_HEIGHT = 10;
    private static final int MAX_HEIGHT = 13;
    /** Rock kept between the highest part of the chamber's air and the lowest ground of the site. */
    private static final int ROOF = 3;
    /** The surface shaft's radius; at its narrowest it still spans more than sixteen blocks. */
    private static final int MIN_ENTRY_RADIUS = 10;
    private static final int MAX_ENTRY_RADIUS = 11;
    /** How much the surface may climb or fall across the whole site before it is refused. */
    private static final int MAX_RELIEF = 14;
    private static final int SENTINEL = Integer.MIN_VALUE;

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private static final BlockState[] FLOOR_BLOCKS = {
            Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
            Blocks.DEEPSLATE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.GRAVEL.defaultBlockState(),
            Blocks.COARSE_DIRT.defaultBlockState()
    };
    private static final int[] FLOOR_WEIGHTS = {34, 20, 22, 14, 10};

    private static final BlockState[] WALL_BLOCKS = {
            Blocks.DEEPSLATE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
            Blocks.STONE.defaultBlockState(),
            Blocks.GRAVEL.defaultBlockState()
    };
    private static final int[] WALL_WEIGHTS = {36, 24, 18, 16, 6};

    public DragonCavernFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int chunkX = SectionPos.blockToSectionCoord(origin.getX());
        int chunkZ = SectionPos.blockToSectionCoord(origin.getZ());
        int centerX = chunkX * 16 + 8;
        int centerZ = chunkZ * 16 + 8;
        int chamberX = centerX + random.nextInt(5) - 2;
        int chamberZ = centerZ + random.nextInt(5) - 2;
        int radius = MIN_RADIUS + random.nextInt(MAX_RADIUS - MIN_RADIUS + 1);

        double angle = random.nextDouble() * Math.PI * 2.0D;
        int distance = 3 + random.nextInt(3);
        int entryX = chamberX + (int) Math.round(Math.cos(angle) * distance);
        int entryZ = chamberZ + (int) Math.round(Math.sin(angle) * distance);
        int entryRadius = MIN_ENTRY_RADIUS + random.nextInt(MAX_ENTRY_RADIUS - MIN_ENTRY_RADIUS + 1);

        int chamberSeed = shapeSeed(chamberX, chamberZ, 0x43415256);
        int entrySeed = shapeSeed(entryX, entryZ, 0x454E5452);

        int chamberSpan = radius + 2;
        int entrySpan = entryRadius + 2;
        int west = Math.min(chamberX - chamberSpan, entryX - entrySpan);
        int east = Math.max(chamberX + chamberSpan, entryX + entrySpan);
        int north = Math.min(chamberZ - chamberSpan, entryZ - entrySpan);
        int south = Math.max(chamberZ + chamberSpan, entryZ + entrySpan);
        int width = east - west + 1;
        int depth = south - north + 1;

        int[] grounds = new int[width * depth];
        Arrays.fill(grounds, SENTINEL);
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int x = west; x <= east; x++) {
            for (int z = north; z <= south; z++) {
                boolean inChamber = chamberReach(x - chamberX, z - chamberZ, radius, chamberSeed) <= 1.04D;
                boolean inEntry = entryReach(x - entryX, z - entryZ, entryRadius, entrySeed) <= 1.05D;
                if (!inChamber && !inEntry) {
                    continue;
                }
                int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (ground <= level.getMinY() + 4 || ground >= level.getMaxY() - 4) {
                    return false;
                }
                BlockPos top = new BlockPos(x, ground, z);
                BlockState state = level.getBlockState(top);
                if (!state.blocksMotion() || !state.getFluidState().isEmpty()
                        || !level.getFluidState(top.above()).isEmpty()) {
                    return false;
                }
                grounds[(x - west) * depth + (z - north)] = ground;
                lowest = Math.min(lowest, ground);
                highest = Math.max(highest, ground);
            }
        }
        if (lowest == Integer.MAX_VALUE || highest - lowest > MAX_RELIEF) {
            return false;
        }

        int ceilingHeight = MIN_HEIGHT + random.nextInt(MAX_HEIGHT - MIN_HEIGHT + 1);
        int floorY = lowest - ceilingHeight - ROOF;
        if (floorY <= level.getMinY() + 3) {
            return false;
        }

        // A cave filled with aquifer water, or one whose floor would be within rock that must not
        // be replaced, is refused whole before anything is written.
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = west; x <= east; x++) {
            for (int z = north; z <= south; z++) {
                int ground = grounds[(x - west) * depth + (z - north)];
                if (ground == SENTINEL) {
                    continue;
                }
                int topY = Math.min(level.getMaxY() - 1, ground + 4);
                for (int y = floorY; y <= topY; y++) {
                    cursor.set(x, y, z);
                    if (!level.getFluidState(cursor).isEmpty()) {
                        return false;
                    }
                }
            }
        }

        Set<Long> carved = new HashSet<>();
        for (int x = west; x <= east; x++) {
            for (int z = north; z <= south; z++) {
                int ground = grounds[(x - west) * depth + (z - north)];
                if (ground == SENTINEL) {
                    continue;
                }
                double chamber = chamberReach(x - chamberX, z - chamberZ, radius, chamberSeed);
                if (chamber <= 1.0D) {
                    int ceilY = floorY + Math.max(1, (int) Math.round(ceilingHeight
                            * Math.pow(Math.max(0.0D, 1.0D - chamber * chamber), 0.55D)));
                    ceilY = Math.min(ceilY, ground - ROOF);
                    if (ceilY > floorY) {
                        carveColumn(level, x, floorY, ceilY, z, carved);
                        lineFloor(level, x, floorY, z);
                    }
                }
                double entry = entryReach(x - entryX, z - entryZ, entryRadius, entrySeed);
                if (entry <= 1.0D) {
                    carveColumn(level, x, floorY, ground, z, carved);
                    lineFloor(level, x, floorY, z);
                    // Clear loose plants and snow over the mouth.
                    for (int y = ground + 1; y <= ground + 4 && y < level.getMaxY(); y++) {
                        cursor.set(x, y, z);
                        BlockState above = level.getBlockState(cursor);
                        if (!above.isAir() && above.getFluidState().isEmpty()
                                && !above.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                            level.setBlock(cursor, AIR, 2);
                        }
                    }
                    // Break the ground round the lip into the cavern's own rubble.
                    if (entry >= 0.86D) {
                        cursor.set(x, ground, z);
                        BlockState top = level.getBlockState(cursor);
                        if (top.blocksMotion() && top.getFluidState().isEmpty()
                                && !top.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                            level.setBlock(cursor, pick(FLOOR_BLOCKS, FLOOR_WEIGHTS,
                                    at(x, ground, z, 0x1B0AL)), 2);
                        }
                    }
                }
            }
        }

        // Dress the exposed walls and ceiling in broken rock, one block deep.
        for (long key : carved) {
            BlockPos air = BlockPos.of(key);
            for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST,
                    Direction.WEST, Direction.UP}) {
                cursor.set(air).move(dir);
                BlockState state = level.getBlockState(cursor);
                if (state.blocksMotion() && state.getFluidState().isEmpty()
                        && !state.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                    level.setBlock(cursor, pick(WALL_BLOCKS, WALL_WEIGHTS,
                            at(cursor.getX(), cursor.getY(), cursor.getZ(), 0x3A11L)), 2);
                }
            }
        }
        return !carved.isEmpty();
    }

    private static void carveColumn(WorldGenLevel level, int x, int floorY, int topY, int z, Set<Long> carved) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = floorY + 1; y <= topY && y < level.getMaxY(); y++) {
            cursor.set(x, y, z);
            BlockState state = level.getBlockState(cursor);
            if (state.isAir()) {
                continue;
            }
            if (!state.getFluidState().isEmpty() || state.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                continue;
            }
            level.setBlock(cursor, AIR, 2);
            carved.add(cursor.asLong());
        }
    }

    private static void lineFloor(WorldGenLevel level, int x, int floorY, int z) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        cursor.set(x, floorY, z);
        BlockState state = level.getBlockState(cursor);
        if (state.blocksMotion() && state.getFluidState().isEmpty()
                && !state.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
            level.setBlock(cursor, pick(FLOOR_BLOCKS, FLOOR_WEIGHTS, at(x, floorY, z, 0xF100L)), 2);
        }
    }

    private static int shapeSeed(int x, int z, int salt) {
        int h = x * 0x27d4eb2d ^ z * 0x165667b1 ^ salt;
        h ^= h >>> 15;
        h *= 0x85ebca6b;
        h ^= h >>> 13;
        h *= 0xc2b2ae35;
        return h ^ h >>> 16;
    }

    private static double phase(int seed, int harmonic) {
        int h = seed + harmonic * 0x9e3779b9;
        h ^= h >>> 16;
        h *= 0x7feb352d;
        h ^= h >>> 15;
        return (h & 0xFFFF) / 65536.0D * Math.PI * 2.0D;
    }

    /** The chamber outline: gently lobed, never narrower than 0.86 of its radius. */
    private static double chamberReach(double dx, double dz, double radius, int seed) {
        double angle = Math.atan2(dz, dx);
        double lobes = 0.92D
                + 0.08D * Math.sin(2.0D * angle + phase(seed, 2))
                + 0.07D * Math.sin(3.0D * angle + phase(seed, 3))
                + 0.05D * Math.sin(4.0D * angle + phase(seed, 4))
                + 0.04D * Math.sin(5.0D * angle + phase(seed, 5));
        lobes = Math.max(0.86D, Math.min(1.04D, lobes));
        return Math.sqrt(dx * dx + dz * dz) / (radius * lobes);
    }

    /** The shaft outline: close to round, never narrower than 0.92 of its radius. */
    private static double entryReach(double dx, double dz, double radius, int seed) {
        double angle = Math.atan2(dz, dx);
        double lobes = 0.97D
                + 0.06D * Math.sin(2.0D * angle + phase(seed, 2))
                + 0.05D * Math.sin(3.0D * angle + phase(seed, 3))
                + 0.03D * Math.sin(4.0D * angle + phase(seed, 4))
                + 0.02D * Math.sin(5.0D * angle + phase(seed, 5));
        lobes = Math.max(0.92D, Math.min(1.05D, lobes));
        return Math.sqrt(dx * dx + dz * dz) / (radius * lobes);
    }

    private static long at(int x, int y, int z, long salt) {
        long h = x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL
                ^ z * 0x165667B19E3779F9L ^ salt;
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        return h ^ h >>> 33;
    }

    private static BlockState pick(BlockState[] states, int[] weights, long hash) {
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        int at = (int) Math.floorMod(hash, total);
        for (int i = 0; i < weights.length; i++) {
            at -= weights[i];
            if (at < 0) {
                return states[i];
            }
        }
        return states[states.length - 1];
    }
}
