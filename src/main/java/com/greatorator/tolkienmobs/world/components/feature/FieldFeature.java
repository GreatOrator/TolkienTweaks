package com.greatorator.tolkienmobs.world.components.feature;

import com.greatorator.tolkienmobs.init.TolkienBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A worked field: furrows of crop inside a boundary of hedge and drystone, with a gap for the gate.
 *
 * <p>The two Fasachs are the sheet's farmland, and a farmland is not a piece of ground that can be cut out
 * of a save - it is the pattern the ground is in, field beside field, each one bounded and each one worked
 * to a different crop. So the field is drawn at generation: a rectangle of the drawn country, its top
 * block turned to furrows, its rim planted, and its inside left to grow.
 *
 * <p>Three things make it read as a farm rather than as a square of dirt. The furrows are rows, not a
 * texture: every third column is the ridge the plough turned up, and the two between it carry wheat or
 * beetroot, which is the pair the owner's own farmhouse carries. The boundary alternates in runs of six
 * between a fangorn oak hedge and a drystone wall of cobbled mountain stone, because a boundary that is
 * all one material is a fence and the sheet draws a patchwork. And the field is refused unless the ground
 * under it is nearly level - a field across a slope is a terraced field, and none of these is drawn as one
 * - so a belt comes out as fields on the flats with the slopes between them left to the broom and the
 * brambles.
 *
 * <p>Nothing is placed on a column whose ground is not bare: a drawn river crossing the belt, or a pool,
 * refuses the field rather than burying it.
 */
public class FieldFeature extends Feature<NoneFeatureConfiguration> {
    /** The smallest and largest field the plough can draw, in blocks. */
    private static final int MIN_WIDTH = 24;
    private static final int MAX_WIDTH = 40;
    private static final int MIN_DEPTH = 16;
    private static final int MAX_DEPTH = 30;
    /** How far the ground may wander across a whole field before it is refused as a slope. */
    private static final int MAX_RELIEF = 2;
    /** The gate's width, and the length of a hedge or a drystone run along the boundary. */
    private static final int GATE = 3;
    private static final int RUN = 6;
    /** Every third column is the ridge between two furrows. */
    private static final int FURROW = 3;

    private static final BlockState FARMLAND = Blocks.FARMLAND.defaultBlockState()
            .setValue(BlockStateProperties.MOISTURE, 7);
    private static final BlockState RIDGE = Blocks.COARSE_DIRT.defaultBlockState();
    private static final BlockState WHEAT = Blocks.WHEAT.defaultBlockState()
            .setValue(BlockStateProperties.AGE_7, 7);
    private static final BlockState BEETROOT = Blocks.BEETROOTS.defaultBlockState()
            .setValue(BlockStateProperties.AGE_3, 3);
    /** A hedge is clipped, so its leaves are persistent: a run of them is not a canopy and will not decay. */
    private static final BlockState HEDGE = TolkienBlocks.LEAVES_FANGORNOAK.get().defaultBlockState()
            .setValue(LeavesBlock.PERSISTENT, true);
    private static final BlockState DRYSTONE = TolkienBlocks.WALL_COBBLED_MOUNTAIN_STONE.get()
            .defaultBlockState();

    public FieldFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int width = MIN_WIDTH + random.nextInt(MAX_WIDTH - MIN_WIDTH + 1);
        int depth = MIN_DEPTH + random.nextInt(MAX_DEPTH - MIN_DEPTH + 1);
        int west = origin.getX() - width / 2;
        int north = origin.getZ() - depth / 2;

        // The ground the field will stand on, read at a lattice across it rather than at the origin: the
        // origin is one column, and a field laid from it is a field laid at the height of a stone.
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = west; x < west + width; x += 6) {
            for (int z = north; z < north + depth; z += 6) {
                int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (!GroundRules.isBareGround(level.getBlockState(cursor.set(x, ground, z)))) {
                    return false;
                }
                lowest = Math.min(lowest, ground);
                highest = Math.max(highest, ground);
            }
        }
        if (highest - lowest > MAX_RELIEF || highest <= level.getMinY() + 2) {
            return false;
        }

        boolean laid = false;
        for (int x = west; x < west + width; x++) {
            for (int z = north; z < north + depth; z++) {
                int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                // Ground that is not the field's own level is the slope the field was laid beside, not on.
                if (ground > highest || ground < highest - MAX_RELIEF) {
                    continue;
                }
                // Clear what stood here - a bramble, a stump, the grass of the rim - before laying the field.
                for (int y = ground + 1; y <= highest + 2; y++) {
                    cursor.set(x, y, z);
                    if (!level.isEmptyBlock(cursor)) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                }

                boolean westEdge = x == west || x == west + width - 1;
                boolean northEdge = z == north || z == north + depth - 1;
                boolean gate = z == north && Math.abs(x - (west + width / 2)) <= GATE / 2;
                if (gate) {
                    continue;
                }
                if (westEdge || northEdge) {
                    int along = westEdge ? z - north : x - west;
                    if ((along / RUN) % 2 == 0) {
                        set(level, x, highest + 1, z, HEDGE);
                        set(level, x, highest + 2, z, HEDGE);
                    } else {
                        set(level, x, highest + 1, z, DRYSTONE);
                    }
                    laid = true;
                    continue;
                }
                if (Math.floorMod(x - west, FURROW) == FURROW - 1) {
                    set(level, x, highest, z, RIDGE);
                } else {
                    set(level, x, highest, z, FARMLAND);
                    set(level, x, highest + 1, z, Math.floorMod(z - north, 5) < 3 ? WHEAT : BEETROOT);
                }
                laid = true;
            }
        }
        return laid;
    }

    private static void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
        level.setBlock(new BlockPos(x, y, z), state, 2);
    }
}
