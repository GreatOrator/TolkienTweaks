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

import java.util.HashSet;
import java.util.Set;

/**
 * A shallow, irregular impact crater left where a dragon struck the earth.
 * <p>
 * The bowl is cut into the drawn ground and lined with cobbled deepslate, tuff, gravel and
 * deepslate, with a low displaced lip round its rim. Its outline is drawn from a seeded set of
 * low harmonics, so no two craters are the same circle, and the depth falls away from the middle
 * to the rim. A site whose ground is water, claimed by a structure or too steep for a single
 * shallow bowl is refused before a block moves.
 * <p>
 * The crater is anchored near the middle of the chunk being decorated. Its lip reaches at most
 * about twelve blocks from the centre, which keeps every write inside the chunk's own write
 * window (the chunk and one neighbour each way).
 */
public class DragonCraterFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_RADIUS = 4;
    private static final int MAX_RADIUS = 10;
    /** How deep the middle of a bowl stands, in blocks; the rim is always one. */
    private static final int MAX_DEPTH = 5;
    /** Inside this share of the nominal radius the ground is cut into the bowl. */
    private static final double BOWL_EDGE = 0.80D;
    /** The highest ground difference across the footprint that still reads as one bowl. */
    private static final int MAX_RELIEF = 9;
    private static final int SENTINEL = Integer.MIN_VALUE;

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private static final BlockState[] FLOOR_BLOCKS = {
            Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
            Blocks.DEEPSLATE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.GRAVEL.defaultBlockState(),
            Blocks.COARSE_DIRT.defaultBlockState()
    };
    private static final int[] FLOOR_WEIGHTS = {32, 20, 22, 16, 10};

    private static final BlockState[] WALL_BLOCKS = {
            Blocks.DEEPSLATE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
            Blocks.STONE.defaultBlockState(),
            Blocks.GRAVEL.defaultBlockState()
    };
    private static final int[] WALL_WEIGHTS = {34, 24, 20, 14, 8};

    private static final BlockState[] RIM_BLOCKS = {
            Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(),
            Blocks.GRAVEL.defaultBlockState(),
            Blocks.COARSE_DIRT.defaultBlockState(),
            Blocks.STONE.defaultBlockState()
    };
    private static final int[] RIM_WEIGHTS = {24, 20, 22, 18, 16};

    public DragonCraterFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int chunkX = SectionPos.blockToSectionCoord(origin.getX());
        int chunkZ = SectionPos.blockToSectionCoord(origin.getZ());
        int centerX = chunkX * 16 + 8 + random.nextInt(5) - 2;
        int centerZ = chunkZ * 16 + 8 + random.nextInt(5) - 2;
        int rolls = MAX_RADIUS - MIN_RADIUS + 1;
        // The smaller of two rolls makes small craters common and large ones rare.
        int radius = MIN_RADIUS + Math.min(random.nextInt(rolls), random.nextInt(rolls));
        int seed = shapeSeed(centerX, centerZ);

        // Read the ground first, so a refused site leaves nothing half dug behind.
        int span = radius + 2;
        int width = 2 * span + 1;
        int[] grounds = new int[width * width];
        java.util.Arrays.fill(grounds, SENTINEL);
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                if (reach(dx, dz, radius, seed) > 1.04D) {
                    continue;
                }
                int x = centerX + dx;
                int z = centerZ + dz;
                int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (ground <= level.getMinY() + 3 || ground >= level.getMaxY() - 3) {
                    return false;
                }
                cursor.set(x, ground, z);
                BlockState top = level.getBlockState(cursor);
                if (!top.blocksMotion() || !top.getFluidState().isEmpty()
                        || !level.getFluidState(cursor.above()).isEmpty()
                        || top.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                    return false;
                }
                grounds[(dx + span) * width + (dz + span)] = ground;
                lowest = Math.min(lowest, ground);
                highest = Math.max(highest, ground);
            }
        }
        if (lowest == Integer.MAX_VALUE || highest - lowest > MAX_RELIEF) {
            return false;
        }

        Set<Long> carved = new HashSet<>();
        int placed = 0;
        for (int dx = -span; dx <= span; dx++) {
            for (int dz = -span; dz <= span; dz++) {
                int ground = grounds[(dx + span) * width + (dz + span)];
                if (ground == SENTINEL) {
                    continue;
                }
                int x = centerX + dx;
                int z = centerZ + dz;
                double reach = reach(dx, dz, radius, seed);

                // Clear plants, snow or loose blocks standing inside the footprint.
                for (int y = ground + 1; y <= ground + 3 && y < level.getMaxY(); y++) {
                    cursor.set(x, y, z);
                    BlockState above = level.getBlockState(cursor);
                    if (!above.isAir() && above.getFluidState().isEmpty()
                            && !above.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                        level.setBlock(cursor, AIR, 2);
                    }
                }

                if (reach > BOWL_EDGE) {
                    // The displaced lip: highest a little inside the edge, falling to the old ground.
                    double lip = 1.0D - Math.abs(reach - 0.90D) / 0.16D;
                    if (lip <= 0.0D) {
                        continue;
                    }
                    int height = 1;
                    if (lip > 0.55D && (at(x, ground, z, 0x71A1L) & 3L) == 0L) {
                        height = 2;
                    }
                    cursor.set(x, ground, z);
                    BlockState top = level.getBlockState(cursor);
                    if (!top.is(BlockTags.FEATURES_CANNOT_REPLACE) && top.getFluidState().isEmpty()) {
                        level.setBlock(cursor, pick(RIM_BLOCKS, RIM_WEIGHTS, at(x, ground, z, 0x1B0AL)), 2);
                        placed++;
                    }
                    for (int k = 1; k <= height; k++) {
                        cursor.set(x, ground + k, z);
                        BlockState here = level.getBlockState(cursor);
                        if (here.isAir() || here.canBeReplaced()) {
                            level.setBlock(cursor, pick(RIM_BLOCKS, RIM_WEIGHTS, at(x, ground + k, z, 0x21AL)), 2);
                            placed++;
                        }
                    }
                    continue;
                }

                double norm = reach / BOWL_EDGE;
                int depth = 1 + (int) Math.round((1.0D - Math.min(1.0D, norm)) * (MAX_DEPTH - 1));
                int floor = ground - depth;
                if (floor <= level.getMinY() + 1) {
                    continue;
                }
                boolean blocked = false;
                for (int y = floor; y <= ground; y++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (!state.getFluidState().isEmpty() || state.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                        blocked = true;
                        break;
                    }
                }
                if (blocked) {
                    continue;
                }
                for (int y = floor + 1; y <= ground; y++) {
                    cursor.set(x, y, z);
                    level.setBlock(cursor, AIR, 2);
                    carved.add(cursor.asLong());
                }
                cursor.set(x, floor, z);
                level.setBlock(cursor, pick(FLOOR_BLOCKS, FLOOR_WEIGHTS, at(x, floor, z, 0xF100L)), 2);
                placed++;
            }
        }

        // Dress the exposed bowl walls in broken rock, one block deep.
        for (long key : carved) {
            BlockPos air = BlockPos.of(key);
            for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
                cursor.set(air).move(dir);
                BlockState state = level.getBlockState(cursor);
                if (state.blocksMotion() && state.getFluidState().isEmpty()
                        && !state.is(BlockTags.FEATURES_CANNOT_REPLACE)) {
                    level.setBlock(cursor, pick(WALL_BLOCKS, WALL_WEIGHTS,
                            at(cursor.getX(), cursor.getY(), cursor.getZ(), 0x3A11L)), 2);
                }
            }
        }
        return placed > 0;
    }

    /** A stable seed for one crater's outline, read from its centre. */
    private static int shapeSeed(int x, int z) {
        int h = x * 0x27d4eb2d ^ z * 0x165667b1;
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

    /** How far out a cell lies inside the crater's own outline: 0 at the middle and 1 at the edge. */
    private static double reach(double dx, double dz, double radius, int seed) {
        double angle = Math.atan2(dz, dx);
        double lobes = 0.86D
                + 0.16D * Math.sin(2.0D * angle + phase(seed, 2))
                + 0.13D * Math.sin(3.0D * angle + phase(seed, 3))
                + 0.08D * Math.sin(4.0D * angle + phase(seed, 4))
                + 0.05D * Math.sin(5.0D * angle + phase(seed, 5));
        lobes = Math.max(0.58D, Math.min(1.04D, lobes));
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
