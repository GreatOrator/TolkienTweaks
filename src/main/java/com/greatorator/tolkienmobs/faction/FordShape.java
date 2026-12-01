package com.greatorator.tolkienmobs.faction;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The shoal a ford is raised into, as arithmetic rather than as blocks.
 * <p>
 * {@link Ford} lays this into a world and {@code FordProbe} reads it off the drawing, and both call this class so there
 * is one shape rather than two that agree until one of them is edited. Nothing here touches a level: it is asked what
 * the water stands at in a column - {@link Ground} - and answers what the shoal's own top is there, what the column is
 * made of, and which of its courses is broken into a stair or a slab.
 * <p>
 * The shape is the same whatever river it is asked of. The walk is {@link #WIDTH} blocks across its crown, laid
 * {@link #DEPTH} courses under the water's surface, and its edges wander with the block's own coordinates so the path
 * is a ragged ribbon rather than a paved lane. Off each edge of that path the shoal steps down {@link #TERRACE} courses
 * for every {@link #TERRACE} blocks out, a terrace at a time, until it meets the river's own bed - which is what makes a
 * bar over ten blocks of water a slope a person can see and climb rather than a wall. The lips of those terraces are
 * broken into stairs and slabs wherever the column beside them stands lower, and on the shoulder the water runs shallow
 * over, the terraces give out into a fan of sand and gravel that thins as it spreads.
 */
final class FordShape {
    /** How wide the walkable path is across the crossing, before its edges wander. */
    static final int WIDTH = 7;
    /** How many courses under the water's surface the path stands - one, so a walker wades. */
    static final int DEPTH = 1;
    /** How far the shoal steps down past the edge of the path before it is the river's bed again. */
    static final int SHOULDER = 12;
    /** How many courses each terrace drops, and how many blocks of run each one takes. */
    static final int TERRACE = 2;
    /** How far past the shoulder the sediment fan spreads, thinning as it goes. */
    static final int FAN = 6;
    /** How far the water is walked out from the middle looking for each bank, at most. */
    static final int LONGEST = 256;
    /** No water in a column, or no shoal in one. */
    static final int NONE = Integer.MIN_VALUE;

    /** How far the path's edge wanders, in blocks of its own noise. */
    private static final int EDGE_SCALE = 14;
    /** How far a terrace's lip wanders out or in, in its own noise. */
    private static final int LIP_SCALE = 11;
    /** How long a ribbon of cobble runs through the walk, in its own noise. */
    private static final int RIBBON_SCALE = 6;
    private static final int EDGE_SEED = 0x51ED;
    private static final int LIP_SEED = 0x71B5;
    private static final int RIBBON_SEED = 0x3A17;
    private static final int FAN_SEED = 0x2CD3;

    private FordShape() {
    }

    /**
     * What the shoal needs to know about the river: from a world's own blocks, or from the drawing.
     */
    interface Ground {
        /**
         * One read of a column: the water standing in it and the bed under that water, or {@link Water#DRY} where it
         * stands dry. Both come out of one read because a world answers a column by scanning down through it.
         */
        Water read(int x, int z);
    }

    /** The water standing in a column and the bed under it, as one reading. */
    record Water(int top, int bed) {
        /** A column the water does not reach. */
        static final Water DRY = new Water(NONE, NONE);

        /** Whether the column stands dry. */
        boolean dry() {
            return top == NONE;
        }
    }

    /**
     * One column of the footprint: where its crown stands, what it stands on, and what it is made of.
     *
     * @param along how far along the crossing it lies, from the middle of the water
     * @param lip   which way a terrace's broken course faces, or null where the column keeps its own top
     */
    record Column(int d, int along, int x, int z, int bed, int top, int edge, boolean sediment, Direction lip) {
        /** Whether the column is part of the walk rather than a shoulder. */
        boolean path() {
            return Math.abs(d) <= edge;
        }

        /** How many courses of deposit stand over the bed here. */
        int courses() {
            return top - bed;
        }
    }

    /** The whole footprint, read: the water it crosses, the crown it walks at, and every column in it. */
    record Shoal(int low, int high, int crown, int waterTop, int fanSide, boolean alongZ, List<Column> columns) {
        /** How many columns of water the shoal crosses. */
        int span() {
            return high - low + 1;
        }

        /** How many blocks of deposit it stands. */
        int blocks() {
            int blocks = 0;
            for (Column column : columns) {
                blocks += column.courses();
            }
            return blocks;
        }

        /** How many of its columns are the fan's thin sediment rather than stone. */
        int fan() {
            int fan = 0;
            for (Column column : columns) {
                if (column.sediment()) fan++;
            }
            return fan;
        }
    }

    /**
     * Reads the shoal a crossing would be raised into.
     * <p>
     * Two passes, because a lip is only a lip where the column beside it stands lower and that is a fact about a
     * neighbour: the first reads the crown of every column of the footprint, the second keeps them with the lip each
     * one has earned.
     *
     * @return the footprint, or null when the drawing has no water in the middle column
     */
    static Shoal read(int cx, int cz, boolean alongZ, int half, int depth, Ground ground) {
        // One read a column, remembered: the walk out to each bank, the six columns the shallow shoulder is read at
        // and the footprint itself all ask about the same blocks, and a world answers a column by walking down
        // through its water.
        Ground river = cached(ground);
        Water middle = river.read(cx, cz);
        if (middle.dry()) {
            return null;
        }
        int waterTop = middle.top();
        int crown = waterTop - Math.max(1, depth);
        // The water's own reach across the ford, read out from the middle both ways until a column's bed stands dry.
        int low = 0;
        int high = 0;
        while (low > -LONGEST && !river.read(x(alongZ, cx, 0, low - 1), z(alongZ, cz, 0, low - 1)).dry()) {
            low--;
        }
        while (high < LONGEST && !river.read(x(alongZ, cx, 0, high + 1), z(alongZ, cz, 0, high + 1)).dry()) {
            high++;
        }
        // Which shoulder the river runs shallow over. Sediment settles where the water has lost its speed to stand
        // shallow; the deep shoulder keeps its scoured rock, which is the asymmetry a shoal has in a real channel.
        int fanSide = fanSide(alongZ, cx, cz, half, river);

        // The footprint: the walk, its shoulders, the fan past them, and the block the path's own edge may wander into.
        int wide = half + 1 + SHOULDER + FAN;
        int length = high - low + 1;
        int[] tops = new int[(2 * wide + 1) * length];
        int[] beds = new int[tops.length];
        int[] edges = new int[tops.length];
        byte[] sediment = new byte[tops.length];
        Arrays.fill(tops, NONE);
        for (int d = -wide; d <= wide; d++) {
            int row = (d + wide) * length;
            for (int step = 0; step < length; step++) {
                int along = low + step;
                int x = x(alongZ, cx, d, along);
                int z = z(alongZ, cz, d, along);
                Water water = river.read(x, z);
                if (water.dry()) {
                    continue;
                }
                int bed = water.bed();
                int out = Math.abs(d);
                int edge = half + wander(x, z, EDGE_SCALE, EDGE_SEED);
                int top = shoal(out, edge, crown, bed, x, z);
                if (top == NONE && fan(out, edge, d, fanSide, x, z, bed, water.top())) {
                    top = bed + 1;
                    sediment[row + step] = 1;
                }
                if (top == NONE) {
                    continue;
                }
                tops[row + step] = top;
                beds[row + step] = bed;
                edges[row + step] = edge;
            }
        }

        List<Column> columns = new ArrayList<>();
        for (int d = -wide; d <= wide; d++) {
            int row = (d + wide) * length;
            for (int step = 0; step < length; step++) {
                int top = tops[row + step];
                if (top == NONE) {
                    continue;
                }
                int bed = beds[row + step];
                int along = low + step;
                Direction lip = null;
                if (sediment[row + step] == 0) {
                    int outer = d > 0 ? d + 1 : d - 1;
                    if (Math.abs(outer) <= wide) {
                        int beside = tops[(outer + wide) * length + step];
                        if (beside != NONE && top - beside >= 1 && top - 1 > bed) {
                            lip = inward(alongZ, d);
                        }
                    }
                }
                columns.add(new Column(d, along, x(alongZ, cx, d, along), z(alongZ, cz, d, along), bed, top,
                        edges[row + step], sediment[row + step] != 0, lip));
            }
        }
        return new Shoal(low, high, crown, waterTop, fanSide, alongZ, columns);
    }

    /** The block column of the crossing's own frame, {@code d} blocks across it and {@code along} blocks down it. */
    private static int x(boolean alongZ, int cx, int d, int along) {
        return alongZ ? cx + d : cx + along;
    }

    private static int z(boolean alongZ, int cz, int d, int along) {
        return alongZ ? cz + along : cz + d;
    }

    /**
     * The crown of the shoal at one column: the walk's own course out to the edge of the path, a terrace lower for
     * every {@link #TERRACE} blocks past it, and {@link #NONE} where the terraces have run into the river's bed.
     */
    private static int shoal(int out, int edge, int crown, int bed, int x, int z) {
        if (out <= edge) {
            return crown;
        }
        int past = out - edge - 1;
        int step = Math.max(0, (past + wander(x, z, LIP_SCALE, LIP_SEED) + 1) / TERRACE);
        int shelf = crown - step * TERRACE;
        return shelf >= bed + 1 ? shelf : NONE;
    }

    /**
     * Whether the sediment fan covers a column the terraces have given out over: one course of sand and gravel over the
     * river's own bed, only on the shallow shoulder, thinning as it spreads until it is nothing.
     */
    private static boolean fan(int out, int edge, int d, int fanSide, int x, int z, int bed, int water) {
        if (d * fanSide <= 0) {
            return false;
        }
        int past = out - edge - 1;
        if (past < 0 || past > SHOULDER + FAN) {
            return false;
        }
        // A fan is laid over water, never at its surface: the river keeps its level or the ford is a weir.
        if (bed + 1 > water - 1) {
            return false;
        }
        double thin = past <= SHOULDER ? 1.0D : 1.0D - (past - SHOULDER) / (double) (FAN + 1);
        return chance(x, z, FAN_SEED) < thin * 0.8D;
    }

    /** Which shoulder the water stands shallowest over: +1 for the positive side of the crossing, -1 for the other. */
    private static int fanSide(boolean alongZ, int cx, int cz, int half, Ground ground) {
        int out = half + SHOULDER;
        int negative = 0;
        int positive = 0;
        for (int along = -4; along <= 4; along += 4) {
            negative += depth(alongZ, cx, cz, -out, along, ground);
            positive += depth(alongZ, cx, cz, out, along, ground);
        }
        return positive <= negative ? 1 : -1;
    }

    /** How deep the water stands at a column of the crossing's own frame, in blocks; nothing where it stands dry. */
    private static int depth(boolean alongZ, int cx, int cz, int across, int along, Ground ground) {
        Water water = ground.read(x(alongZ, cx, across, along), z(alongZ, cz, across, along));
        return water.dry() ? 0 : water.top() - water.bed();
    }

    /**
     * The same river, read a column at a time and remembered.
     * <p>
     * The crossing is asked about its columns three times over - the walk out to each bank, the six columns the
     * shallow shoulder is read at, and the footprint - and a world answers one column by scanning down through its
     * water. Kept, a column costs what it costs once.
     */
    private static Ground cached(Ground ground) {
        return new Ground() {
            private final Map<Long, Water> columns = new HashMap<>();

            @Override
            public Water read(int x, int z) {
                long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
                Water known = columns.get(key);
                if (known != null) {
                    return known;
                }
                Water water = ground.read(x, z);
                columns.put(key, water);
                return water;
            }
        };
    }

    /**
     * The stone a course of the shoal is made of, read off its own coordinates so the mix is the same the next time the
     * ford is raised. {@code under} is the course's depth below the shoal's top, one at the surface of the deposit, so
     * the layers follow the shoal's own shape rather than one level of the world.
     */
    static Stone deposit(int x, int y, int z, int under, boolean path, boolean sediment) {
        int pick = pick(x, y, z);
        if (sediment) {
            if (pick < 6) return Stone.SAND;
            if (pick < 9) return Stone.GRAVEL;
            return Stone.CLAY;
        }
        if (under <= 1) {
            if (path) {
                // Cobble runs in ribbons through the walk rather than speckling it, so the crossing reads as the
                // interconnected paths of a shoal and a walker can see where the firm ground goes.
                int cobble = noise(x, z, RIBBON_SCALE, RIBBON_SEED) > 0.15D ? 7 : 3;
                if (pick < cobble) return Stone.COBBLE;
                if (pick < 9) return Stone.MOSSY;
                return Stone.GRAVEL;
            }
            if (pick < 4) return Stone.GRAVEL;
            if (pick < 7) return Stone.COBBLE;
            if (pick < 9) return Stone.MOSSY;
            return Stone.ANDESITE;
        }
        if (under <= 3) {
            if (pick < 5) return Stone.COBBLE;
            if (pick < 8) return Stone.MOSSY;
            return Stone.ANDESITE;
        }
        if (under <= 6) {
            if (pick < 4) return Stone.ANDESITE;
            if (pick < 7) return Stone.COBBLE;
            return Stone.STONE;
        }
        if (pick < 4) return Stone.TUFF;
        if (pick < 7) return Stone.ANDESITE;
        return Stone.STONE;
    }

    /**
     * The broken course at the lip of a terrace: stairs whose high side is the terrace above, so the step faces down
     * and out, and the rest a bottom slab that reads as a notch the water has cut.
     */
    static Stone lip(int x, int y, int z) {
        int pick = pick(x, y, z);
        if (pick < 2) return Stone.COBBLE_SLAB;
        return pick < 6 ? Stone.COBBLE_STAIR : Stone.ANDESITE_STAIR;
    }

    /**
     * What a course of the shoal is, as a name rather than as a block.
     * <p>
     * The shape is arithmetic and has to be readable with no registries up - the probe that prints a ford before a world
     * is loaded cannot touch {@code Blocks}, and NeoForge's own {@code SharedConstants} will not start outside a
     * loader - so the deposit answers a stone and only the hand laying it asks for the block. A stair's facing is the
     * way its high side points, which is set when the block is asked for, not when the course is chosen.
     */
    enum Stone {
        GRAVEL("gravel", 'g'),
        COBBLE("cobble", 'c'),
        MOSSY("mossy cobble", 'm'),
        ANDESITE("andesite", 'a'),
        STONE("stone", 's'),
        TUFF("tuff", 't'),
        SAND("sand", 'n'),
        CLAY("clay", 'y'),
        COBBLE_STAIR("cobble stair", '/'),
        ANDESITE_STAIR("andesite stair", '^'),
        COBBLE_SLAB("cobble slab", '_');

        private final String label;
        private final char letter;

        Stone(String label, char letter) {
            this.label = label;
            this.letter = letter;
        }

        /** What the course is called in a note or on a command's answer. */
        String label() {
            return label;
        }

        /** One character for it, which is how a section of the shoal is drawn. */
        char letter() {
            return letter;
        }

        /** The block this course is laid as. {@code inward} is read only by a stair, as the way its high side faces. */
        BlockState state(Direction inward) {
            switch (this) {
                case GRAVEL:
                    return Blocks.GRAVEL.defaultBlockState();
                case COBBLE:
                    return Blocks.COBBLESTONE.defaultBlockState();
                case MOSSY:
                    return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                case ANDESITE:
                    return Blocks.ANDESITE.defaultBlockState();
                case STONE:
                    return Blocks.STONE.defaultBlockState();
                case TUFF:
                    return Blocks.TUFF.defaultBlockState();
                case SAND:
                    return Blocks.SAND.defaultBlockState();
                case CLAY:
                    return Blocks.CLAY.defaultBlockState();
                case COBBLE_SLAB:
                    return Blocks.COBBLESTONE_SLAB.defaultBlockState()
                            .setValue(SlabBlock.TYPE, SlabType.BOTTOM)
                            .setValue(SlabBlock.WATERLOGGED, true);
                case COBBLE_STAIR:
                    return Blocks.COBBLESTONE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, inward)
                            .setValue(StairBlock.WATERLOGGED, true);
                default:
                    return Blocks.ANDESITE_STAIRS.defaultBlockState()
                            .setValue(StairBlock.FACING, inward)
                            .setValue(StairBlock.WATERLOGGED, true);
            }
        }
    }

    /** The direction of the shoal's high ground from a shoulder column: the way a terrace's lip has to face. */
    private static Direction inward(boolean alongZ, int d) {
        if (alongZ) {
            return d > 0 ? Direction.WEST : Direction.EAST;
        }
        return d > 0 ? Direction.NORTH : Direction.SOUTH;
    }

    /** How far a line of the shoal wanders at a column, in blocks: -1, 0 or 1, in long waves rather than speckle. */
    private static int wander(int x, int z, int scale, int seed) {
        return (int) Math.round(noise(x, z, scale, seed));
    }

    /** A smooth noise over the block plane, from -1 to 1. */
    private static double noise(int x, int z, int scale, int seed) {
        double across = x / (double) scale;
        double along = z / (double) scale;
        int west = (int) Math.floor(across);
        int north = (int) Math.floor(along);
        double shareX = smooth(across - west);
        double shareZ = smooth(along - north);
        double north1 = hash(west, north, seed) + (hash(west + 1, north, seed) - hash(west, north, seed)) * shareX;
        double south1 = hash(west, north + 1, seed)
                + (hash(west + 1, north + 1, seed) - hash(west, north + 1, seed)) * shareX;
        return 2.0D * (north1 + (south1 - north1) * shareZ) - 1.0D;
    }

    private static double smooth(double share) {
        return share * share * (3.0D - 2.0D * share);
    }

    /** A coin toss at a column, from 0 to 1. */
    private static double chance(int x, int z, int seed) {
        return hash(x, z, seed);
    }

    private static double hash(int west, int north, int seed) {
        int mixed = mix(west * 0x27D4EB2D, north * 0x165667B1, seed * 0x9E3779B1);
        return (mixed >>> 8) / (double) (1 << 24);
    }

    /** One of ten courses, read off a block's own coordinates. */
    private static int pick(int x, int y, int z) {
        return Math.floorMod(mix(x * 0x27D4EB2D, z * 0x165667B1, y * 0x9E3779B1), 10);
    }

    private static int mix(int west, int north, int seed) {
        int mixed = west ^ north ^ seed;
        mixed ^= mixed >>> 15;
        mixed *= 0x2545F491;
        mixed ^= mixed >>> 13;
        return mixed;
    }
}
