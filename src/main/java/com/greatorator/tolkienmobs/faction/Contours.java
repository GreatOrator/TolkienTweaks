package com.greatorator.tolkienmobs.faction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;

import static com.greatorator.tolkienmobs.init.TolkienBlocks.COBBLED_MOUNTAIN_STONE;

/**
 * Walls drawn along the ground's own contour: the line, the trace that finds it, and the recorded lines every world
 * makes.
 * <p>
 * The shelf the town stands on is a forced shape, the same in every world the seed makes, so its rim is the same too and
 * a wall along it can be written down as numbers rather than stored as blocks. A line is two points and the shelf they
 * stand on: {@link #trace} reads the ground for the level, takes the set of columns standing exactly at it, steps that
 * set's rim in by an inset, and walks the rim between the two points. {@link #lay} then stands the wall on the ground
 * under every column, thickening into the shelf and never out over the drop.
 * <p>
 * The stone is drawn block by block into a mixed wall. A recorded line draws its own mix in each world, as the owner
 * chose on 10 December 2026, so two worlds lay the same line in different stones.
 * <p>
 * {@link #LINES} is the record. A line added there is laid in every world that walks near it, by the pass in
 * {@link Sites}, with the ground the world itself makes - and columns inside the box the owner lays by hand are left
 * alone, the way the curtain pass leaves them.
 */
public final class Contours {
    /** How far round the two points the ground is read for the level's edge, in blocks. */
    public static final int REACH = 48;
    /** The most columns a rim may have and still be laid in one call. */
    public static final int MOST = 4096;

    /**
     * One recorded contour wall.
     * <p>
     * {@code level} is the shelf's own top, {@code inset} how far inside its rim the wall stands, and the two points are
     * any two spots over that shelf - the trace snaps each to the nearest cell of the rim. {@code stones} are block ids;
     * an empty list lays the mod's cobbled mountain stone.
     * <p>
     * Written as numbers, one line of code stands the same wall in every world: no blocks are stored and nothing goes in
     * a save. The shape is forced, so the numbers are the same everywhere.
     */
    public record Line(String name, int fromX, int fromZ, int toX, int toZ, int level, int inset, int height,
                       int thickness, List<String> stones) {
    }

    /**
     * The recorded lines every world makes.
     * <p>
     * Empty until a wall has been walked in a world and the owner likes it: then its command line becomes one entry here,
     * in the same order - the two points, the level, the inset, the height, the thickness and up to four stones. For
     * example, the town's south-west rim at 152, two courses in, four courses high, two thick, in two stones:
     * <pre>{@code
     * new Line("carndum-south-west", 4330, -7820, 4190, -7950, 152, 2, 4, 2,
     *         List.of("tolkienmobs:cobbled_mountain_stone", "tolkienmobs:mossy_cobbled_mountain_stone"))
     * }</pre>
     */
    private static final List<Line> LINES = List.of();

    private Contours() {
    }

    public static List<Line> lines() {
        return LINES;
    }

    /** One column of a traced rim: where it stands, and the way the wall thickens there. */
    public record Stop(int x, int z, int inwardX, int inwardZ, boolean thick) {
    }

    /**
     * What a trace found: its columns, why there is no line to lay, or a note when the line is shorter than the caller
     * asked for.
     */
    public record Trace(List<Stop> stops, int rim, String problem, String note) {
        /** A trace that answered plainly: no note to give back. */
        static Trace found(List<Stop> stops, int rim) {
            return new Trace(stops, rim, null, null);
        }

        /** A trace that could not find a line, with the reason. */
        static Trace problem(int rim, String problem) {
            return new Trace(List.of(), rim, problem, null);
        }
    }

    /**
     * The rim at a level between two points, stepped in by an inset: the line a wall is laid along.
     * <p>
     * Every column whose ground is exactly the level is the shelf, and the edge of that set is its rim. The rim is
     * walked between the two points that stand nearest each of them, in eight directions because a rim drawn on the
     * block grid steps diagonally as often as straight.
     */
    public static Trace trace(ServerLevel level, BlockPos from, BlockPos to, int at, int inset, int thickness) {
        int minX = Math.min(from.getX(), to.getX()) - REACH;
        int maxX = Math.max(from.getX(), to.getX()) + REACH;
        int minZ = Math.min(from.getZ(), to.getZ()) - REACH;
        int maxZ = Math.max(from.getZ(), to.getZ()) + REACH;
        if (!level.hasChunksAt(new BlockPos(minX, from.getY(), minZ), new BlockPos(maxX, from.getY(), maxZ))) {
            return Trace.problem(at, "the ground round those two points is not loaded far enough - walk closer first");
        }

        int wide = maxX - minX + 1;
        int deep = maxZ - minZ + 1;
        boolean[] shelf = new boolean[wide * deep];
        for (int x = 0; x < wide; x++) {
            for (int z = 0; z < deep; z++) {
                shelf[x * deep + z] = surface(level, minX + x, minZ + z) == at;
            }
        }
        boolean[] inner = shelf.clone();
        for (int step = 0; step < inset; step++) inner = erode(inner, wide, deep);
        boolean[] line = edge(inner, wide, deep);

        int start = nearest(line, wide, deep, from.getX() - minX, from.getZ() - minZ);
        int end = nearest(line, wide, deep, to.getX() - minX, to.getZ() - minZ);
        if (start < 0 || end < 0) {
            return Trace.problem(at, "no rim at " + at + " was found within " + REACH + " blocks of those points");
        }
        // A rim can come in pieces - a build standing on the shelf cuts its level set, and the crag's own foot is a
        // ring of its own - so the stretch is kept to the piece the first point stands on, and the note says where it
        // stopped.
        int[] piece = piece(line, wide, deep, start);
        String note = null;
        if (piece[end] == 0) {
            long shortest = Long.MAX_VALUE;
            for (int cx = 0; cx < wide; cx++) {
                for (int cz = 0; cz < deep; cz++) {
                    int cell = cx * deep + cz;
                    if (piece[cell] == 0) continue;
                    long dx = cx - (to.getX() - minX);
                    long dz = cz - (to.getZ() - minZ);
                    long away = dx * dx + dz * dz;
                    if (away < shortest) {
                        shortest = away;
                        end = cell;
                    }
                }
            }
            note = "the second point stands on a piece of the rim at " + at + " that does not join the first point's,"
                    + " so the wall stops at the nearest cell of the first point's piece";
        }
        int[] path = walk(line, wide, deep, start, end);
        if (path == null) {
            return Trace.problem(at, "the two points stand on two pieces of the rim at " + at
                    + " with no walk between them");
        }
        if (path.length > MOST) {
            return Trace.problem(at, "that rim is " + path.length + " columns long - too long for one pass");
        }

        List<Stop> stops = new ArrayList<>(path.length);
        for (int step = 0; step < path.length; step++) {
            int x = minX + path[step] / deep;
            int z = minZ + path[step] % deep;
            int[] inward = inward(inner, wide, deep, path, step, thickness);
            stops.add(inward == null ? new Stop(x, z, 0, 0, false) : new Stop(x, z, inward[0], inward[1], true));
        }
        return new Trace(stops, at, null, note);
    }

    /** Marks the rim cells that join one cell, walking in the same eight directions a rim is walked in. */
    private static int[] piece(boolean[] line, int wide, int deep, int start) {
        int[] marks = new int[line.length];
        Deque<Integer> queue = new ArrayDeque<>();
        marks[start] = 1;
        queue.add(start);
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            int x = cell / deep;
            int z = cell % deep;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int nx = x + dx;
                    int nz = z + dz;
                    if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) continue;
                    int next = nx * deep + nz;
                    if (!line[next] || marks[next] != 0) continue;
                    marks[next] = 1;
                    queue.add(next);
                }
            }
        }
        return marks;
    }

    /**
     * Stands a wall on the ground under every column of a traced rim, thickening into the shelf and drawing the stones
     * block by block.
     * <p>
     * A column the skip test refuses is left alone, which is how a recorded line keeps out of the ground the owner lays
     * by hand. The stone is drawn from the world's own random, so a mixed wall reads as a mix and each world differs.
     *
     * @return the columns stood
     */
    public static int lay(ServerLevel level, List<Stop> stops, int height, int thickness, List<BlockState> stones,
                          Predicate<BlockPos> skip) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int stood = 0;
        for (Stop stop : stops) {
            int layers = stop.thick() ? thickness : 1;
            for (int thick = 0; thick < layers; thick++) {
                int bx = stop.x() + stop.inwardX() * thick;
                int bz = stop.z() + stop.inwardZ() * thick;
                if (!level.hasChunkAt(bx, bz)) break;
                cursor.set(bx, 0, bz);
                if (skip.test(cursor)) break;
                int top = surface(level, bx, bz);
                for (int course = 1; course <= height; course++) {
                    cursor.set(bx, top + course, bz);
                    level.setBlock(cursor, stones.get(level.getRandom().nextInt(stones.size())), 2);
                }
                stood++;
            }
        }
        return stood;
    }

    /** The stones a line names, in order: an unknown id is left out, and a line that names none wears the mod's stone. */
    public static List<BlockState> stonesOf(Line line) {
        List<BlockState> stones = new ArrayList<>(line.stones().size());
        for (String id : line.stones()) {
            Identifier key = Identifier.tryParse(id);
            if (key == null) continue;
            Block block = BuiltInRegistries.BLOCK.get(key).map(holder -> holder.value()).orElse(null);
            if (block != null) stones.add(block.defaultBlockState());
        }
        if (stones.isEmpty()) stones.add(COBBLED_MOUNTAIN_STONE.get().defaultBlockState());
        return stones;
    }

    /** The ground's own top block at a column: what a wall stands on. */
    public static int surface(ServerLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
    }

    /** The set with its outermost ring taken off, once a step. */
    private static boolean[] erode(boolean[] cells, int wide, int deep) {
        boolean[] out = new boolean[cells.length];
        for (int x = 1; x < wide - 1; x++) {
            for (int z = 1; z < deep - 1; z++) {
                int cell = x * deep + z;
                if (!cells[cell]) continue;
                out[cell] = cells[(x - 1) * deep + z] && cells[(x + 1) * deep + z]
                        && cells[x * deep + z - 1] && cells[x * deep + z + 1];
            }
        }
        return out;
    }

    /** The cells of a set that have a neighbour outside it: the set's own edge. */
    private static boolean[] edge(boolean[] cells, int wide, int deep) {
        boolean[] out = new boolean[cells.length];
        for (int x = 0; x < wide; x++) {
            for (int z = 0; z < deep; z++) {
                int cell = x * deep + z;
                if (!cells[cell]) continue;
                out[cell] = x == 0 || z == 0 || x == wide - 1 || z == deep - 1
                        || !cells[(x - 1) * deep + z] || !cells[(x + 1) * deep + z]
                        || !cells[x * deep + z - 1] || !cells[x * deep + z + 1];
            }
        }
        return out;
    }

    /** The edge cell nearest a point, or -1 when the line has no cells. */
    private static int nearest(boolean[] line, int wide, int deep, int x, int z) {
        int best = -1;
        long shortest = Long.MAX_VALUE;
        for (int cx = 0; cx < wide; cx++) {
            for (int cz = 0; cz < deep; cz++) {
                int cell = cx * deep + cz;
                if (!line[cell]) continue;
                long dx = cx - x;
                long dz = cz - z;
                long away = dx * dx + dz * dz;
                if (away < shortest) {
                    shortest = away;
                    best = cell;
                }
            }
        }
        return best;
    }

    /** The stretch of the line between two of its cells, as the shortest walk along the line itself; null when they are apart. */
    private static int[] walk(boolean[] line, int wide, int deep, int start, int end) {
        int[] previous = new int[line.length];
        Arrays.fill(previous, -1);
        Deque<Integer> queue = new ArrayDeque<>();
        previous[start] = start;
        queue.add(start);
        while (!queue.isEmpty() && previous[end] == -1) {
            int cell = queue.remove();
            int x = cell / deep;
            int z = cell % deep;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int nx = x + dx;
                    int nz = z + dz;
                    if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) continue;
                    int next = nx * deep + nz;
                    if (!line[next] || previous[next] != -1) continue;
                    previous[next] = cell;
                    queue.add(next);
                }
            }
        }
        if (previous[end] == -1) return null;
        int steps = 0;
        for (int cell = end; cell != start; cell = previous[cell]) steps++;
        int[] path = new int[steps + 1];
        int cell = end;
        for (int at = steps; at >= 0; at--) {
            path[at] = cell;
            if (at > 0) cell = previous[cell];
        }
        return path;
    }

    /**
     * The way a wall thickens at one cell of the rim: the line's own run turned a quarter, taken to the side the inset
     * line lies on, and null when neither side is line all the way through.
     */
    private static int[] inward(boolean[] inside, int wide, int deep, int[] path, int step, int thickness) {
        int before = path[Math.max(0, step - 2)];
        int after = path[Math.min(path.length - 1, step + 2)];
        int runX = Integer.signum(after / deep - before / deep);
        int runZ = Integer.signum(after % deep - before % deep);
        int[] side = {runZ, -runX};
        if (side[0] == 0 && side[1] == 0) side = new int[]{1, 0};
        int x = path[step] / deep;
        int z = path[step] % deep;
        if (holds(inside, wide, deep, x, z, side[0], side[1], thickness)) return side;
        if (holds(inside, wide, deep, x, z, -side[0], -side[1], thickness)) return new int[]{-side[0], -side[1]};
        return null;
    }

    /** Whether every cell the wall would take on one side stands inside the line, the rim's own cell included. */
    private static boolean holds(boolean[] inside, int wide, int deep, int x, int z, int stepX, int stepZ,
                                 int thickness) {
        for (int away = 0; away < thickness; away++) {
            int nx = x + stepX * away;
            int nz = z + stepZ * away;
            if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) return false;
            if (!inside[nx * deep + nz]) return false;
        }
        return true;
    }
}
