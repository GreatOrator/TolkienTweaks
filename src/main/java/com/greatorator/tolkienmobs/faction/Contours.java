package com.greatorator.tolkienmobs.faction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.HashSet;
import java.util.function.Predicate;

import static com.greatorator.tolkienmobs.init.TolkienBlocks.COBBLED_MOUNTAIN_STONE;
import static com.greatorator.tolkienmobs.init.TolkienBlocks.STAIRS_COBBLED_MOUNTAIN_STONE;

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
 * {@link #LINES} is the record, and {@link #RINGS} the walls that close on themselves. A line or a ring added there is
 * laid in every world that walks near it, by the pass in {@link Sites}, with the ground the world itself makes - and
 * columns inside the box the owner lays by hand are left alone, the way the curtain pass leaves them.
 */
public final class Contours {
    /** How far round the two points the ground is read for the level's edge, in blocks. */
    public static final int REACH = 48;
    /** The most columns a rim may have and still be laid in one call. */
    public static final int MOST = 4096;
    /** Furthest the ground is read for a shelf's rim, in blocks each way from the two points. */
    private static final int MOST_REACH = 448;
    /**
     * How far a ring is read from its one point, in blocks: a rim that runs past this is refused, and a player who walks
     * this near the point sets the ring off. A line is set off from its own middle at this same reach, so the whole wall
     * stands in one pass rather than when the player walks to one end of it.
     */
    public static final int RING_REACH = 1024;
    /** A line with no via point: it takes the shorter way round the rim. */
    public static final int NONE = Integer.MIN_VALUE;

    /**
     * What a recorded wall says when the ground gives it no rim, so a wall that never appears has a reason in the log
     * instead of being a wall nobody can explain.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(Contours.class);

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
                       int thickness, int viaX, int viaZ, int gateX, int gateZ, int gate, boolean arch, boolean steps,
                       boolean towers, Crown crown, List<String> stones) {
    }

    /**
     * One recorded contour ring: a wall that closes on itself.
     * <p>
     * A ring names one point, the way {@code /tmwall round} does, so it holds no second point and no via point: it walks
     * every column of the rim that point stands on. The numbers are the command's own - the level, the inset, the height,
     * the thickness, the gate's point and width, whether the opening is arched, whether the gate is climbed by a stair,
     * whether towers stand on the hundred, the crown and the stones.
     */
    public record Ring(String name, int x, int z, int level, int inset, int height, int thickness, int gateX, int gateZ,
                       int gate, boolean arch, boolean steps, boolean towers, Crown crown, List<String> stones) {
    }

    /**
     * The mix of stones the owner walked both walls with on 10 and 11 December 2026: mountain bricks, mossy bricks, smooth
     * stone and cracked bricks. A record names these four, so a record is its numbers and nothing else.
     */
    private static final List<String> STONES = List.of("tolkienmobs:mountain_stone_bricks",
            "tolkienmobs:mossy_mountain_stone_bricks", "tolkienmobs:smooth_mountain_stone",
            "tolkienmobs:cracked_mountain_stone_bricks");

    /**
     * The recorded lines every world makes.
     * <p>
     * A wall is added here once it has been walked in a world and the owner likes it: then its command line becomes one
     * entry here,
     * in the same order - the two points, the level, the inset, the height, the thickness and up to four stones. For
     * example, the town's south-west rim at 152, two courses in, four courses high, two thick, in two stones, walked the
     * long way round past a gate on the shelf's south front:
     * <pre>{@code
     * new Line("carndum-south-west", 4330, -7820, 4190, -7950, 152, 2, 4, 2, 4270, -7816, 4270, -7816, 3, true, true,
     *         Crown.BLOCK,
     *         List.of("tolkienmobs:cobbled_mountain_stone", "tolkienmobs:mossy_cobbled_mountain_stone"))
     * }</pre>
     * {@code viaX} and {@code viaZ} are the point the wall must pass, or {@link #NONE} for a wall that takes the shorter
     * way round. {@code gateX} and {@code gateZ} are the point the gate stands at - any spot on the rim, not only the via
     * point - {@code gate} is how many columns wide the opening there is, or 0 for no gate, and {@code arch} cuts the
     * opening's top corners with upside-down stairs so the gate reads as an arch, {@code steps} climbs the wall's inner
     * face on either side of the gate, and {@code crown} is the shape of the
     * battlement course above the wall's top - {@link Crown#BLOCK}, {@link Crown#SLAB}, {@link Crown#STAIR} or
     * {@link Crown#NONE} for a flat top, and {@code towers} stands the wall tower on each end, every hundred columns,
     * and either side of the gate.
     */
    private static final List<Line> LINES = List.of(
            // Carn Dum's curtain: the rim at 152, two columns in, seven courses high and three thick, walked the long way
            // round past a gate seven columns wide on the shelf's north front, arched, with a stair up each side, a crown
            // of stairs and a tower on each end, every hundred columns, and either side of the gate. Walked on 10
            // December 2026 and called good enough by the owner; its command was
            // /tmwall 4387 153 -8137 4427 153 -8104 152 2 7 3 via 4270 153 -7816 gate 4319 153 -7819 7 arch steps
            // crown stairs towers bricks mossy_bricks smooth cracked
            new Line("carndum-curtain", 4387, -8137, 4427, -8104, 152, 2, 7, 3, 4270, -7816, 4319, -7819, 7, true,
                    true, true, Crown.STAIR, STONES));

    /**
     * The recorded rings every world makes: walls that close on themselves.
     * <p>
     * A ring is added here the way a line is: once it has been walked in a world and the owner likes it, its command line
     * becomes one entry in the same order. There are four. The wall round Himbar's 148 rim was walked on 11 December 2026
     * - the 2,109 columns the two-arc commands left short - and its command was
     * {@code /tmwall round 4424 149 -7809 148 2 7 3 gate 4501 149 -7824 7 arch steps crown stairs towers bricks
     * mossy_bricks smooth cracked}. The rims round Urugarth's 144, Balchorth's 140 and Gath Wor's 136 were walked after
     * it, in the same words with their own point and gate, and the owner called all four closed in.
     */
    private static final List<Ring> RINGS = List.of(
            // Himbar's rim at 148: every column of it, two columns in, seven courses high and three thick, with a gate
            // seven columns wide on its north front, arched, a stair up each side, a crown of stairs and its towers by the
            // hundred and either side of the gate.
            new Ring("carndum-himbar-ring", 4424, -7809, 148, 2, 7, 3, 4501, -7824, 7, true, true, true, Crown.STAIR,
                    STONES),
            // Urugarth's rim at 144, east of the fort, its gate seven columns wide at 4,189, -7,696. Walked and called
            // closed in: the chat read 2,130 columns, 9 towers and no note of a cut.
            new Ring("carndum-urugarth-ring", 4284, -7751, 144, 2, 7, 3, 4189, -7696, 7, true, true, true, Crown.STAIR,
                    STONES),
            // Balchorth's rim at 140, its gate at 4,150, -7,405. Walked and called closed in: 2,182 columns, 10 towers,
            // no cut - the band's neck is cut in the ground, so the ring keeps to the pad.
            new Ring("carndum-balchorth-ring", 4280, -7580, 140, 2, 7, 3, 4150, -7405, 7, true, true, true, Crown.STAIR,
                    STONES),
            // Gath Wor's rim at 136, its gate at 4,515, -7,470. Walked and called closed in: 2,315 columns, 10 towers,
            // no cut, so the 15-column finger the probe found never showed in the laid wall.
            new Ring("carndum-gath-wor-ring", 4620, -7660, 136, 2, 7, 3, 4515, -7470, 7, true, true, true, Crown.STAIR,
                    STONES));

    private Contours() {
    }

    public static List<Line> lines() {
        return LINES;
    }

    public static List<Ring> rings() {
        return RINGS;
    }

    /** The recorded line a name stands for, or {@code null} when no line has that name. */
    @Nullable
    public static Line line(String name) {
        for (Line line : LINES) {
            if (line.name().equals(name)) return line;
        }
        return null;
    }

    /**
     * A wall's gate as the ground can read it: the column the gate stands at, and the level the wall is laid at.
     * <p>
     * The wall is laid from here and the ground is shaped in {@code ArdaMap}, so the one thing both need to agree on is
     * the gate. It is read from the recorded line and never written down twice, so a gate that moves takes the ground
     * shaped to meet it with it.
     */
    public record Gate(int x, int z, int level) {
    }

    /** The gate of the recorded line a name stands for, or {@code null} when no line has that name. */
    @Nullable
    public static Gate gate(String name) {
        Line found = line(name);
        return found == null ? null : new Gate(found.gateX(), found.gateZ(), found.level());
    }

    /** The shape of the course above a wall's top: stone, slabs or stairs, with a gap after each merlon. */
    public enum Crown {
        NONE, BLOCK, SLAB, STAIR
    }

    /**
     * What a wall wears above its own courses: its gate - where the opening stands, how wide, and whether it is arched -
     * and its crown, the battlement course that runs along the top.
     * <p>
     * {@code merlons} are the blocks a crown of stone or slab is drawn from, one for each of the wall's stones, and
     * {@code stairs} the stairs an arched gate and a crown of stairs are cut from.
     */
    public record Trim(int gate, int gateAt, boolean arch, boolean steps, Crown crown, List<BlockState> stairs,
                       List<BlockState> merlons) {
        /** A wall with no gate or steps, and a flat top. */
        public static final Trim NONE = new Trim(0, -1, false, false, Crown.NONE, List.of(), List.of());
    }

    /** How many columns of wall stand clear between the opening and the foot of a staircase. */
    public static final int STEPS_CLEAR = 2;
    /** How many columns wide a staircase is, counted out from the wall's own inner face. */
    public static final int STEPS_WIDE = 2;

    /** The tower a wall wears: the Carn Dum copy of the wall tower, its stone the mountain stone, 9 by 21 by 9. */
    public static final String TOWER = "tolkienmobs:carndum/wall_tower";
    /** How many columns of wall stand between one tower and the next. */
    public static final int TOWER_SPACING = 100;
    /** How many columns stand between a gate's bottom step and the tower beside it. */
    public static final int TOWER_BESIDE_GATE = 3;
    /** How far a tower's footprint reaches from its centre: half its 9 blocks, rounded up, for spacing one from another. */
    public static final int TOWER_REACH = 4;
    /** How far a tower's own room reaches from its centre: its 3 by 3 inside, which the wall leaves to the tower. */
    public static final int TOWER_CORE = 1;
    /**
     * How far a tower's doorway runs from its centre: the door, the tunnel through its own wall, and the floor outside
     * it. The lane along that line is kept clear of the wall however thick the wall is.
     */
    public static final int TOWER_DOOR = 3;
    /** How near a ring's stretch must come to itself before the stretch counts as a spur, in blocks. */
    private static final int SPUR_MOUTH = 4;
    /** How many columns the shortest spur of a ring is, and the longest, before the cut is worth making. */
    private static final int SPUR_SHORT = 8;
    private static final int SPUR_LONG = 64;
    /** How far from its own mouth a stretch must stand to count as a spur, in blocks. */
    private static final int SPUR_OUT = 6;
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
     * The rim at a level, stepped in by an inset: the line a wall is laid along.
     * <p>
     * Every column whose ground is exactly the level is the shelf, and the edge of that set is its rim. The window the
     * ground is read in grows until the shelf - or, for a ring, the rim its one point stands on - is closed inside it,
     * because a window smaller than the shelf cuts its rim
     * into pieces that do not join - which is what made two points on one rim read as two rims. The rim is then walked
     * between the cells nearest the two points, in eight directions because a rim drawn on the block grid steps
     * diagonally as often as straight.
     * <p>
     * A {@code via} point, when one is given, makes the walk pass it. That is how a wall round a shelf is told to take
     * the long way when its two points stand close together and the short way would be a stub.
     */
    public static Trace trace(ServerLevel level, BlockPos from, BlockPos to, @Nullable BlockPos via, int at, int inset,
                              int thickness) {
        return trace(level, from, to, via, at, inset, thickness, false);
    }

    /**
     * As {@link #trace(ServerLevel, BlockPos, BlockPos, BlockPos, int, int, int)}, and a wall that closes: with
     * {@code round} every column of the piece of the rim the one point stands on is walked, so the wall stands all the way
     * round and meets itself with no gap, and the walk takes no shorter way, because a ring has none. A ring names one
     * point, so it reads that one and never {@code to}: the window grows until the rim the point stands on is closed inside
     * it, and a rim that runs past {@link #RING_REACH} is refused rather than cut straight at the window's own edge.
     */
    public static Trace trace(ServerLevel level, BlockPos from, BlockPos to, @Nullable BlockPos via, int at, int inset,
                              int thickness, boolean round) {
        int reach = Math.max(REACH, round ? REACH : Math.max(Math.abs(to.getX() - from.getX()),
                Math.abs(to.getZ() - from.getZ())) + REACH);
        int minX;
        int minZ;
        int wide;
        int deep;
        boolean[] inner;
        boolean[] line;
        int start;
        while (true) {
            if (round) {
                // A ring is measured from its one point: the window stands round it, reaching the same way each way.
                minX = from.getX() - reach;
                minZ = from.getZ() - reach;
                wide = 2 * reach + 1;
                deep = 2 * reach + 1;
            } else {
                minX = Math.min(from.getX(), to.getX()) - reach;
                minZ = Math.min(from.getZ(), to.getZ()) - reach;
                wide = Math.abs(to.getX() - from.getX()) + 2 * reach + 1;
                deep = Math.abs(to.getZ() - from.getZ()) + 2 * reach + 1;
            }
            boolean[] shelf = new boolean[wide * deep];
            for (int x = 0; x < wide; x++) {
                for (int z = 0; z < deep; z++) {
                    shelf[x * deep + z] = made(level, minX + x, minZ + z) == at;
                }
            }
            inner = shelf.clone();
            for (int step = 0; step < inset; step++) inner = erode(inner, wide, deep);
            line = edge(inner, wide, deep);
            start = nearest(line, wide, deep, from.getX() - minX, from.getZ() - minZ);
            if (round) {
                // The part of the shelf the point stands on is what has to be closed inside the window, not the whole
                // shelf: a ring stands on a part of a shelf far larger than the ring, and reading all of that would cost
                // more than the wall is worth.
                if (!reachesBorder(inner, wide, deep, from.getX() - minX, from.getZ() - minZ, inset)) break;
                if (reach >= RING_REACH) break;
            } else if (!open(shelf, wide, deep) || reach >= MOST_REACH) {
                break;
            }
            reach += REACH;
        }
        if (round && reachesBorder(inner, wide, deep, from.getX() - minX, from.getZ() - minZ, inset)) {
            return Trace.problem(at, "the rim that point stands on runs past " + RING_REACH
                    + " blocks from it - name a point nearer the middle of it");
        }

        int end = round ? -1 : nearest(line, wide, deep, to.getX() - minX, to.getZ() - minZ);
        if (start < 0 || (!round && end < 0)) {
            return Trace.problem(at, "no rim at " + at + " was found near " + (round ? "that point" : "those points"));
        }
        // A rim can come in pieces - a build standing on the shelf cuts its level set, and the crag's own foot is a ring
        // of its own - so the stretch is kept to the piece the first point stands on, and the note says where it stopped.
        int[] piece = piece(line, wide, deep, start);
        // A wall that closes walks its whole piece: every column of the rim the first point stands on, once, in the order
        // the rim runs. Its last column stands beside its first, so the wall meets itself with no gap.
        if (round) {
            int held = 0;
            for (int marked : piece) {
                if (marked != 0) held++;
            }
            if (held > MOST) {
                return Trace.problem(at, "that rim is " + held + " columns long - too long for one pass");
            }
            int[] loop = ring(piece, wide, deep, start, held);
            List<Stop> stops = new ArrayList<>(loop.length);
            for (int step = 0; step < loop.length; step++) {
                int x = minX + loop[step] / deep;
                int z = minZ + loop[step] % deep;
                int[] inward = inward(inner, wide, deep, loop, step, thickness);
                stops.add(new Stop(x, z, inward[0], inward[1], true));
            }
            List<Stop> cut = spurs(stops);
            // A ring that leaves columns out is a ring with a gap in it, and a gap nobody is told about is a fault
            // nobody can find: the walk says how many columns of the rim it reached, and a cut says how many it took.
            // The cast of a ring was reported as closed on 11 December 2026 while 37 columns of it stood unwalled,
            // because the message only echoed the word typed and never asked the walk.
            String note = null;
            if (loop.length < held) {
                Stop last = stops.get(stops.size() - 1);
                note = "the rim's walk reached " + loop.length + " of its " + held + " columns and met itself at "
                        + last.x() + "," + last.z();
            } else if (cut.size() < stops.size()) {
                note = (stops.size() - cut.size()) + " columns of rim were cut off as a leg";
            }
            return new Trace(cut, at, null, note);
        }
        String note = null;
        if (piece[end] == 0) {
            end = closest(piece, wide, deep, to.getX() - minX, to.getZ() - minZ);
            note = "the second point stands on a piece of the rim at " + at + " that does not join the first point's,"
                    + " so the wall stops at the nearest cell of the first point's piece";
        }
        int through = -1;
        if (via != null) {
            through = closest(piece, wide, deep, via.getX() - minX, via.getZ() - minZ);
            if (through < 0) {
                return Trace.problem(at, "no cell of the rim at " + at + " was found near the via point");
            }
        }
        int[] path;
        if (through < 0 || through == start || through == end) {
            path = walk(line, wide, deep, start, end);
        } else {
            int[] one = walk(line, wide, deep, start, through);
            int[] two = walk(line, wide, deep, through, end);
            path = one == null || two == null ? null : join(one, two);
        }
        if (path == null) {
            return Trace.problem(at, "the points stand on pieces of the rim at " + at + " with no walk between them");
        }
        if (path.length > MOST) {
            return Trace.problem(at, "that rim is " + path.length + " columns long - too long for one pass");
        }

        List<Stop> stops = new ArrayList<>(path.length);
        for (int step = 0; step < path.length; step++) {
            int x = minX + path[step] / deep;
            int z = minZ + path[step] % deep;
            int[] inward = inward(inner, wide, deep, path, step, thickness);
            stops.add(new Stop(x, z, inward[0], inward[1], true));
        }
        return new Trace(stops, at, null, note);
    }

    /**
     * Whether the part of a set one point stands on runs to the window's own border, so the window is too small for it.
     * <p>
     * A ring is read from the set stepped in by the inset and not from its rim: the rim stands that far inside the set, so
     * it can never touch the border itself, and a set that runs past the window leaves its stepped-in part that far from
     * the edge. Only the part the point stands on is followed, because a shelf holds other parts of the same level that
     * have nothing to do with this ring.
     */
    private static boolean reachesBorder(boolean[] inside, int wide, int deep, int x, int z, int inset) {
        int start = nearest(inside, wide, deep, x, z);
        if (start < 0) return true;
        boolean[] marks = new boolean[inside.length];
        Deque<Integer> queue = new ArrayDeque<>();
        marks[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            int cx = cell / deep;
            int cz = cell % deep;
            if (cx <= inset || cz <= inset || cx >= wide - 1 - inset || cz >= deep - 1 - inset) return true;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int nx = cx + dx;
                    int nz = cz + dz;
                    if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) continue;
                    int next = nx * deep + nz;
                    if (!inside[next] || marks[next]) continue;
                    marks[next] = true;
                    queue.add(next);
                }
            }
        }
        return false;
    }

    /** Whether any cell of the shelf stands on the window's own border, so the window is too small for it. */
    private static boolean open(boolean[] cells, int wide, int deep) {
        for (int x = 0; x < wide; x++) {
            if (cells[x * deep] || cells[x * deep + deep - 1]) return true;
        }
        for (int z = 0; z < deep; z++) {
            if (cells[z] || cells[(wide - 1) * deep + z]) return true;
        }
        return false;
    }

    /** The cell of a marked piece nearest a point, or -1 when the piece has no cells. */
    private static int closest(int[] piece, int wide, int deep, int x, int z) {
        int best = -1;
        long shortest = Long.MAX_VALUE;
        for (int cx = 0; cx < wide; cx++) {
            for (int cz = 0; cz < deep; cz++) {
                int cell = cx * deep + cz;
                if (piece[cell] == 0) continue;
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

    /** Two walks joined into one, with the cell they meet on kept once. */
    private static int[] join(int[] one, int[] two) {
        int[] path = new int[one.length + two.length - 1];
        System.arraycopy(one, 0, path, 0, one.length);
        System.arraycopy(two, 1, path, one.length, two.length - 1);
        return path;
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
     * Every cell of one piece of the rim, in the order a wall walks them, starting at {@code start}.
     * <p>
     * The walk keeps to the way the rim is running: of the neighbours not yet walked it takes the one that turns least,
     * so it follows the rim and never cuts across a bay. A part of the rim two cells thick, which an inside corner of the
     * shelf makes, is walked into and back out of - the way back is already laid, so nothing stands twice and no column is
     * missed. The answer holds every cell of the piece once, so a wall laid on it stands all the way round.
     */
    private static int[] ring(int[] piece, int wide, int deep, int start, int held) {
        boolean[] walked = new boolean[piece.length];
        int[] path = new int[held];
        int[] stack = new int[held];
        int[] runX = new int[held + 1];
        int[] runZ = new int[held + 1];
        int top = 0;
        int length = 0;
        stack[0] = start;
        walked[start] = true;
        path[length++] = start;
        while (top >= 0) {
            int cell = stack[top];
            int x = cell / deep;
            int z = cell % deep;
            int next = -1;
            int bestTurn = Integer.MIN_VALUE;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int nx = x + dx;
                    int nz = z + dz;
                    if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) continue;
                    int candidate = nx * deep + nz;
                    if (piece[candidate] == 0 || walked[candidate]) continue;
                    int turn = dx * runX[top] + dz * runZ[top];
                    if (turn > bestTurn) {
                        bestTurn = turn;
                        next = candidate;
                    }
                }
            }
            if (next < 0) {
                top--;
                continue;
            }
            walked[next] = true;
            runX[top + 1] = next / deep - x;
            runZ[top + 1] = next % deep - z;
            stack[++top] = next;
            path[length++] = next;
        }
        return length == held ? path : Arrays.copyOf(path, length);
    }

    /**
     * Cuts a ring's spurs off: a stretch of the rim that walks out along a finger of ground and comes back beside itself.
     * <p>
     * The level a ring stands on is not a circle: a pad's outline wanders, and its edge carries fingers and bays. A finger
     * wide enough to survive the inset leaves a loop of rim out and back, and a wall laid on it reads as a leg branching
     * off the ring, its two sides a block or two apart. The owner's ask of 11 December 2026 was that no leg hangs off a
     * ring, so such a stretch is found where the rim comes back to within {@link #SPUR_MOUTH} blocks of a column
     * {@link #SPUR_SHORT} or more before it and stands {@link #SPUR_OUT} blocks or more from the middle of that mouth. The
     * mouth's two columns are kept and the few between them added, so the ring closes across the finger instead of running
     * down it. A ring carries more than one such finger, so the cut is made again until none is left. A mouth the walk
     * only reaches by a jump is not a mouth: that is how a rim round a hole is walked, and cutting there takes the ring's
     * own side away.
     */
    private static List<Stop> spurs(List<Stop> stops) {
        List<Stop> ring = stops;
        for (int pass = 0; pass < 16; pass++) {
            List<Stop> cut = spur(ring);
            if (cut == ring) break;
            ring = cut;
        }
        return ring;
    }

    /** One spur of a ring cut away, or the ring itself when it carries none. */
    private static List<Stop> spur(List<Stop> stops) {
        int size = stops.size();
        for (int at = 0; at < size; at++) {
            Stop mouth = stops.get(at);
            for (int span = SPUR_SHORT; span <= Math.min(SPUR_LONG, size / 2); span++) {
                Stop back = stops.get((at + span) % size);
                if (Math.hypot(mouth.x() - back.x(), mouth.z() - back.z()) > SPUR_MOUTH) continue;
                double midX = (mouth.x() + back.x()) / 2.0D;
                double midZ = (mouth.z() + back.z()) / 2.0D;
                double out = 0.0D;
                for (int step = 1; step < span; step++) {
                    Stop between = stops.get((at + step) % size);
                    out = Math.max(out, Math.hypot(between.x() - midX, between.z() - midZ));
                }
                if (out < SPUR_OUT) continue;
                // A rim that runs round a hole - a rock standing in the shelf, say - is walked as the ring and then as
                // the hole's loop, and the walk jumps from one to the other. The jump's two ends stand close, so the
                // test above took it for a leg's mouth and cut the ring's own side with it: the 144 ring round Urugarth
                // lost 37 columns of its east wall that way on 11 December 2026. A leg is only a leg when the walk steps
                // from the mouth round to the other side, so the cut is made only when every step of the stretch joins.
                if (!joined(stops, at, span)) continue;
                return cutSpur(stops, at, span);
            }
        }
        return stops;
    }

    /** True when the walk goes from {@code at} over {@code span} columns to the other side one column at a time. */
    private static boolean joined(List<Stop> stops, int at, int span) {
        int size = stops.size();
        for (int step = 0; step <= span; step++) {
            Stop here = stops.get((at + step) % size);
            Stop next = stops.get((at + step + 1) % size);
            if (Math.abs(here.x() - next.x()) > 1 || Math.abs(here.z() - next.z()) > 1) return false;
        }
        return true;
    }

    /** A ring with one stretch cut away and its mouth joined, so the ring stays closed. */
    private static List<Stop> cutSpur(List<Stop> stops, int at, int span) {
        int size = stops.size();
        List<Stop> kept = new ArrayList<>(size - span + SPUR_MOUTH);
        Stop mouth = stops.get(at);
        Stop back = stops.get((at + span) % size);
        int runX = back.x() - mouth.x();
        int runZ = back.z() - mouth.z();
        int across = Math.max(Math.abs(runX), Math.abs(runZ));
        for (int step = 0; step < size; step++) {
            int seen = Math.floorMod(step - at, size);
            if (seen > 0 && seen < span) continue;
            kept.add(stops.get(step));
            if (seen != 0) continue;
            for (int join = 1; join < across; join++) {
                kept.add(new Stop(mouth.x() + Math.round(runX * (float) join / across),
                        mouth.z() + Math.round(runZ * (float) join / across), mouth.inwardX(), mouth.inwardZ(), true));
            }
        }
        return kept.size() >= 3 ? kept : stops;
    }

    /** How far round each wall column the plants and the snow are swept away from the ground. */
    public static final int BROOM = 5;

    /**
     * Stands a wall on the ground under every column of a traced rim, thickening into the shelf and drawing the stones
     * block by block.
     * <p>
     * The wall's foot is the ground the generator makes, not the top of whatever stands on it: a boulder, a snow layer or
     * a bush under one column used to raise that column's base, and the wall came out with spikes two courses for one.
     * The base is the made ground now, so the top of the wall follows the shelf and not the litter on it. The column the
     * wall stands in is emptied first, so no boulder is left inside the stone, and plants and snow are swept from the
     * ground five blocks round it ({@link #BROOM}), so nothing leans against the new wall and nothing stands on its foot.
     * A column reached twice is laid once, so a wall that laps over itself cannot stack two walls on one spot.
     * <p>
     * A column the skip test refuses is left alone, which is how a recorded line keeps out of the ground the owner lays
     * by hand. The stone is drawn from the world's own random, so a mixed wall reads as a mix and each world differs.
     *
     * @return the columns stood
     */
    public static int lay(ServerLevel level, List<Stop> stops, int height, int thickness, List<BlockState> stones,
                          Predicate<BlockPos> skip) {
        return lay(level, stops, height, thickness, stones, skip, Trim.NONE);
    }

    /**
     * As {@link #lay(ServerLevel, List, int, int, List, Predicate)}, with a gate: the columns within the gate's width of
     * {@code gateAt} are left open from the ground to one course below the top, and the top course spans them as a
     * lintel, so the wall walks through a gate rather than stopping at one. A width of 0 lays no gate.
     */
    public static int lay(ServerLevel level, List<Stop> stops, int height, int thickness, List<BlockState> stones,
                          Predicate<BlockPos> skip, Trim trim) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Set<Long> laid = new HashSet<>();
        int stood = 0;
        int gone = 0;
        int index = -1;
        int gate = trim.gate();
        int gateAt = trim.gateAt();
        boolean arch = trim.arch();
        List<BlockState> stairs = trim.stairs();
        int edge = (gate - 1) / 2;
        for (Stop stop : stops) {
            index++;
            boolean opening = gate > 0 && gateAt >= 0 && Math.abs(index - gateAt) <= edge;
            // The arch is the two end columns of the opening: each carries an upside-down stair at the top, so the corner
            // between the jamb and the lintel is cut away and the opening reads as an arch rather than a square hole.
            boolean corner = arch && opening && edge > 0 && height >= 2 && !stairs.isEmpty()
                    && Math.abs(index - gateAt) == edge;
            cursor.set(stop.x(), 0, stop.z());
            boolean held = skip.test(cursor);
            if (!held) broom(level, cursor, stop.x(), stop.z(), height, skip);
            int layers = stop.thick() ? thickness : 1;
            for (int thick = 0; thick < layers; thick++) {
                int bx = stop.x() + stop.inwardX() * thick;
                int bz = stop.z() + stop.inwardZ() * thick;
                // The rim runs the length of the shelf and a player has walked only part of it, so the column's
                // chunk is asked for and made when it is not there: a wall stands where it is told to stand.
                if (!level.hasChunkAt(bx, bz)) level.getChunk(bx >> 4, bz >> 4);
                cursor.set(bx, 0, bz);
                if (skip.test(cursor)) break;
                if (!laid.add(((long) bx << 32) ^ (bz & 0xFFFFFFFFL))) continue;
                int top = made(level, bx, bz);
                // A wall never stands in the air. The rim is read from the drawing's own base height and not from the
                // world's blocks, so ground taken away leaves the rim where it was; a column whose ground is gone is left
                // alone, and a notch in the shelf stays a notch in the wall instead of a span over it.
                //
                // The world's own surface is what is read, and not the block at the foot: a build standing on the shelf,
                // a fill under one, or the ground a doorway was swept clear of is ground the wall still stands on. Read
                // as the one block, the rule took the wall's columns out of Urugarth's ring wherever the fort had cleared
                // its own doors, and the circle stopped short of closing.
                if (level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1 < top) {
                    gone++;
                    // The ground is gone, so the stone the wall put in the air above it goes too - and only the wall's
                    // own stone, so what the owner has built there is left alone.
                    for (int y = top + 1; y <= top + height; y++) {
                        cursor.set(bx, y, bz);
                        if (stones.contains(level.getBlockState(cursor))) {
                            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                        }
                    }
                    continue;
                }
                // Two courses of headroom are emptied above the foot as well as the courses the wall takes: a wall laid
                // before the spikes were fixed leaves a column standing twice the height, and a second run clears it.
                for (int y = top + 1; y <= top + height + height; y++) {
                    cursor.set(bx, y, bz);
                    if (level.getBlockState(cursor).isAir()) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                }
                for (int course = opening ? height : 1; course <= height; course++) {
                    cursor.set(bx, top + course, bz);
                    level.setBlock(cursor, stones.get(level.getRandom().nextInt(stones.size())), 2);
                }
                if (corner) {
                    Direction toward = along(stops, index, index - gateAt < 0 ? index + 1 : index - 1);
                    cursor.set(bx, top + height - 1, bz);
                    level.setBlock(cursor, archState(stairs.get(level.getRandom().nextInt(stairs.size())),
                            toward.getOpposite()), 2);
                }
                // The crown is one course above the top, on the wall's two faces: a merlon on every other column, a gap
                // between them, and the middle of a thick wall left clear, so the wall reads as a battlement and the walk
                // between the merlons is open.
                boolean onFace = thick == 0 || thick == layers - 1;
                // The stair's top step comes up at the wall's inner face: a merlon there would stand in its way.
                boolean stairTop = trim.steps() && gateAt >= 0
                        && Math.abs(index - gateAt) == edge + STEPS_CLEAR;
                if (trim.crown() != Crown.NONE && onFace && index % 2 == 0 && !(stairTop && thick == layers - 1)) {
                    cursor.set(bx, top + height + 1, bz);
                    level.setBlock(cursor, crownState(level, trim, stops, index, face(stop, thick == 0 ? -1 : 1)), 2);
                }
                stood++;
            }
        }
        // A wall that leaves columns out of its own length is a wall with a gap in it, and a gap nobody is told about is
        // a fault nobody can find, so the count is said rather than swallowed.
        if (gone > 0) LOGGER.warn("Wall: {} columns left alone where the ground under them is gone", gone);
        return stood;
    }

    /**
     * Sweeps plants and snow from the ground round one wall column, from the made ground up to the wall's own height.
     * <p>
     * A block is swept when it holds nothing against motion - a tuft, a flower, a fallen leaf - or when it is snow, which
     * lies in layers over the shelf. The ground itself and any boulder in it are left: only the litter goes. A column the
     * skip test refuses is not swept, and neither is a column within one block of it, so the owner's hand-laid ground is
     * never touched.
     */
    private static void broom(ServerLevel level, BlockPos.MutableBlockPos cursor, int bx, int bz, int height,
                              Predicate<BlockPos> skip) {
        for (int dx = -BROOM; dx <= BROOM; dx++) {
            for (int dz = -BROOM; dz <= BROOM; dz++) {
                if (dx * dx + dz * dz > BROOM * BROOM) continue;
                int x = bx + dx;
                int z = bz + dz;
                if (!level.hasChunkAt(x, z)) continue;
                cursor.set(x, 0, z);
                if (skip.test(cursor)) continue;
                int ground = made(level, x, z);
                for (int y = ground + 1; y <= ground + height; y++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    if (!state.is(BlockTags.SNOW) && !state.getCollisionShape(level, cursor).isEmpty()) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    /** The way inward at one column of the rim: its own, or the nearest column's that has one, or null when none has. */
    @Nullable
    private static int[] inwardAt(List<Stop> stops, int index) {
        for (int reach = 0; reach < stops.size(); reach++) {
            int before = index - reach;
            if (before >= 0) {
                Stop stop = stops.get(before);
                if (stop.inwardX() != 0 || stop.inwardZ() != 0) return new int[] {stop.inwardX(), stop.inwardZ()};
            }
            int after = index + reach;
            if (after < stops.size()) {
                Stop stop = stops.get(after);
                if (stop.inwardX() != 0 || stop.inwardZ() != 0) return new int[] {stop.inwardX(), stop.inwardZ()};
            }
        }
        return null;
    }

    /** The way the rim runs from one column to the next, which is the way an arch's stair turns. */
    private static Direction along(List<Stop> stops, int from, int to) {
        if (to < 0 || to >= stops.size()) return Direction.NORTH;
        int dx = stops.get(to).x() - stops.get(from).x();
        int dz = stops.get(to).z() - stops.get(from).z();
        if (Math.abs(dx) >= Math.abs(dz)) return dx >= 0 ? Direction.EAST : Direction.WEST;
        return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /**
     * The flights up the wall's inside face, laid after the wall and after the towers.
     * <p>
     * A bent rim's wall stone can stand in a step's own column - the inner layer of one rim column is the step column of
     * its neighbour - and a tower's own stone can reach the top of a flight, so the flights come last of all and nothing
     * walls a step over.
     */
    public static void flights(ServerLevel level, List<Stop> stops, int height, int thickness, List<BlockState> stones,
                               Trim trim, Predicate<BlockPos> skip) {
        if (trim.steps()) steps(level, stops, height, thickness, stones, trim, skip);
    }

    /**
     * A staircase up the wall's inner face on either side of the gate, worked out from the wall's own columns.
     * <p>
     * The owner's ask of 10 December 2026: the wall's walk is reached from inside the town, so each side of the gate gets a
     * stair that climbs from the ground to the top. Each step is named by a column of the wall itself - the innermost
     * course the wall lays at that stop, however thick that stop is - so the flight cannot slip off the wall or skip a
     * column: a column already stepped is passed over, and a turn that runs sideways gets its corner stepped too.
     * <p>
     * The top step stands one course under the wall's top course at its own column, so its full half is the walk's own
     * surface: the height is read there and not at the rim column the gate is named by, which on a shoulder stands lower
     * than the wall's inner face, so the flight would start courses under the walk. Each step below is one course lower, and the flight runs on until it meets the ground: the column whose step would stand at or
     * in the ground is laid on the ground instead, so the bottom step meets it and the flight does not end on a pier over
     * a low shelf. Twice the wall's height is the most it runs. Under every step the wall's own stone runs down to the
     * ground under it, so nothing floats.
     */
    private static void steps(ServerLevel level, List<Stop> stops, int height, int thickness, List<BlockState> stones,
                              Trim trim, Predicate<BlockPos> skip) {
        if (trim.gate() <= 0 || trim.gateAt() < 0 || trim.stairs().isEmpty() || height < 2) return;
        int clear = (trim.gate() - 1) / 2 + STEPS_CLEAR;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Set<Long> stepped = new HashSet<>();
        for (int side = -1; side <= 1; side += 2) {
            int near = trim.gateAt() + side * clear;
            if (near < 0 || near >= stops.size()) continue;
            // The walk's own surface is read from the first step's own column, not from the rim column the gate is
            // named by: on a shoulder the rim dips under the wall's inner face, and a top step taken from the rim would
            // start courses under the walk and leave that gap above it.
            int top = 0;
            int laid = 0;
            int faceX = 0;
            int faceZ = 0;
            // The flight runs on past the wall's own height where the ground falls away, so its bottom meets the ground
            // and not a pier's top. Twice the wall's height is the most it runs.
            for (int index = near; index >= 0 && index < stops.size() && laid < height * 2; index += side) {
                Stop stop = stops.get(index);
                int[] inward = inwardAt(stops, index);
                if (inward == null) continue;
                int layers = stop.thick() ? thickness : 1;
                int x = stop.x() + inward[0] * (layers - 1);
                int z = stop.z() + inward[1] * (layers - 1);
                if (!stepped.add(((long) x << 32) ^ (z & 0xFFFFFFFFL))) continue;
                // One course under the wall's top course at this very column: the wall's own stone filled the column
                // above it, so the stair's full half lies level with the walk.
                if (laid == 0) top = made(level, x, z) + height;
                Direction climb = along(stops, index, index - trim.gateAt() < 0 ? index + 1 : index - 1);
                int ground = made(level, x, z);
                int y = top - laid;
                // The bottom step meets the ground: the column whose step would stand at or in the ground is laid on it,
                // and the flight ends there.
                boolean last = y <= ground + 1;
                if (last) y = ground + 1;
                // A turn of the rim can be a sideways step as well as a forward one: its corner is stepped too, so no
                // column of the turn is left out.
                if (laid > 0 && faceX != x && faceZ != z) {
                    stepped.add(((long) faceX << 32) ^ (z & 0xFFFFFFFFL));
                    step(level, cursor, faceX, z, inward, y, stones, trim.stairs(), climb, skip);
                }
                step(level, cursor, x, z, inward, y, stones, trim.stairs(), climb, skip);
                faceX = x;
                faceZ = z;
                laid++;
                if (last) break;
            }
        }
    }

    /**
     * One step of a flight: its stair and the wall's stone under it, {@link #STEPS_WIDE} columns out from one column of the
     * wall. The stair faces up the flight, flat part down, so a walker climbs toward the gate.
     */
    private static void step(ServerLevel level, BlockPos.MutableBlockPos cursor, int x, int z, int[] inward, int y,
                             List<BlockState> stones, List<BlockState> stairs, Direction climb, Predicate<BlockPos> skip) {
        for (int out = 1; out <= STEPS_WIDE; out++) {
            int bx = x + inward[0] * out;
            int bz = z + inward[1] * out;
            cursor.set(bx, 0, bz);
            if (skip.test(cursor)) continue;
            if (!level.hasChunkAt(bx, bz)) level.getChunk(bx >> 4, bz >> 4);
            int ground = made(level, bx, bz);
            for (int fill = ground + 1; fill < y; fill++) {
                cursor.set(bx, fill, bz);
                level.setBlock(cursor, stones.get(level.getRandom().nextInt(stones.size())), 2);
            }
            cursor.set(bx, y, bz);
            BlockState stair = stairs.get(level.getRandom().nextInt(stairs.size()));
            level.setBlock(cursor, stairState(stair, climb, Half.BOTTOM), 2);
        }
    }

    /**
     * One merlon of the crown course: a stone, a slab, or a stair with its flat part down, its face turned out from the
     * wall's own face, so the merlon stands on the wall and its step looks away over the drop or into the town.
     */
    private static BlockState crownState(ServerLevel level, Trim trim, List<Stop> stops, int index, Direction out) {
        List<BlockState> pool = trim.crown() == Crown.STAIR ? trim.stairs() : trim.merlons();
        if (pool.isEmpty()) return Blocks.AIR.defaultBlockState();
        BlockState state = pool.get(level.getRandom().nextInt(pool.size()));
        if (trim.crown() != Crown.STAIR) return state;
        if (state.hasProperty(StairBlock.HALF)) state = state.setValue(StairBlock.HALF, Half.BOTTOM);
        if (state.hasProperty(StairBlock.FACING)) state = state.setValue(StairBlock.FACING, out);
        return state;
    }

    /** The way one face of a wall looks: it's outside when {@code side} is -1, it's inside when it is 1. */
    private static Direction face(Stop stop, int side) {
        int x = stop.inwardX() * side;
        int z = stop.inwardZ() * side;
        if (Math.abs(x) >= Math.abs(z)) return x >= 0 ? Direction.EAST : Direction.WEST;
        return z >= 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /**
     * The slabs a wall's stones suggest, one for each: the same stone's own slab where the mod has one - cobbled mountain
     * stone's is {@code slab_cobbled_mountain_stone} - and the stone itself where it has none, so a crown always has
     * something to lay.
     */
    public static List<BlockState> slabsOf(List<BlockState> stones) {
        List<BlockState> slabs = new ArrayList<>(stones.size());
        for (BlockState stone : stones) {
            Identifier key = BuiltInRegistries.BLOCK.getKey(stone.getBlock());
            Identifier slab = Identifier.fromNamespaceAndPath(key.getNamespace(), "slab_" + key.getPath());
            Block block = BuiltInRegistries.BLOCK.get(slab).map(holder -> holder.value()).orElse(null);
            slabs.add(block == null ? stone : block.defaultBlockState());
        }
        return slabs;
    }

    /** An upside-down stair that rises towards {@code rise}, which is what cuts the arch's corner. */
    private static BlockState archState(BlockState stair, Direction rise) {
        return stairState(stair, rise, Half.TOP);
    }

    /** A stair of the given stone, facing {@code facing} and standing on {@code half}. */
    private static BlockState stairState(BlockState stair, Direction facing, Half half) {
        BlockState state = stair;
        if (state.hasProperty(StairBlock.FACING)) state = state.setValue(StairBlock.FACING, facing);
        if (state.hasProperty(StairBlock.HALF)) state = state.setValue(StairBlock.HALF, half);
        return state;
    }

    /**
     * The stairs a wall's stones suggest, one for each: the same stone's own stair where the mod has one - cobbled
     * mountain stone's is {@code stairs_cobbled_mountain_stone} - and the cobbled mountain stone's stair for any stone the
     * mod has no stair for, so an arch always has something to cut its corners with.
     */
    public static List<BlockState> stairsOf(List<BlockState> stones) {
        List<BlockState> stairs = new ArrayList<>(stones.size());
        for (BlockState stone : stones) {
            Identifier key = BuiltInRegistries.BLOCK.getKey(stone.getBlock());
            Identifier step = Identifier.fromNamespaceAndPath(key.getNamespace(), "stairs_" + key.getPath());
            Block block = BuiltInRegistries.BLOCK.get(step)
                    .filter(holder -> holder.value() instanceof StairBlock)
                    .map(holder -> holder.value())
                    .orElse(null);
            stairs.add(block == null ? STAIRS_COBBLED_MOUNTAIN_STONE.get().defaultBlockState()
                    : block.defaultBlockState());
        }
        return stairs;
    }

    /**
     * Where a wall's towers stand: one on each of its two ends, one every {@link #TOWER_SPACING} columns between them,
     * and one either side of a gate, {@link #TOWER_BESIDE_GATE} columns past the bottom step of its stair.
     * <p>
     * A tower is nine blocks across, so one that would stand inside another's footprint is dropped: the wall keeps its
     * ends and its gate and fills the rest by the hundred. No tower stands between the two beside the gate, because one
     * there would stand in the opening: the owner saw a third tower partly across his gate on 11 December 2026.
     */
    public static List<Integer> towerSpots(int length, int gateAt, int gate, int height, boolean steps) {
        return towerSpots(length, gateAt, gate, height, steps, false);
    }

    /**
     * As {@link #towerSpots(int, int, int, int, boolean)}, for a wall that closes: a ring has no ends, and its first and
     * last columns stand side by side, so a tower on each of them would be one tower laid on another. A ring keeps its
     * towers by the hundred from its first column, with no end tower, and one either side of its gate as before.
     */
    public static List<Integer> towerSpots(int length, int gateAt, int gate, int height, boolean steps, boolean closed) {
        if (length <= 0) return List.of();
        Set<Integer> wanted = new TreeSet<>();
        if (closed) {
            for (int index = 0; index < length; index += TOWER_SPACING) wanted.add(index);
        } else {
            wanted.add(0);
            wanted.add(length - 1);
            for (int index = TOWER_SPACING; index < length - 1; index += TOWER_SPACING) wanted.add(index);
        }
        // Three columns clear of the bottom step, then the tower's own half, so its near stone stands three from it. The
        // same distance is the gate's own front: no other tower stands nearer it than the two beside it.
        int beside = gate > 0 && gateAt >= 0
                ? (gate - 1) / 2 + STEPS_CLEAR + (steps ? Math.max(height - 1, 0) : 0) + TOWER_BESIDE_GATE + TOWER_REACH
                : 0;
        if (beside > 0) {
            if (gateAt - beside >= 0) wanted.add(gateAt - beside);
            if (gateAt + beside < length) wanted.add(gateAt + beside);
        }
        List<Integer> spots = new ArrayList<>();
        for (int index : wanted) {
            // A tower between the two beside the gate stood in the opening, so the gate's own front is kept clear: the
            // owner saw a third tower partly across his gate on 11 December 2026. On a ring the distance is read round the
            // wall, because its first and last columns stand side by side.
            if (beside > 0 && away(index, gateAt, length, closed) < beside) continue;
            boolean clear = true;
            for (int near : spots) {
                if (Math.abs(near - index) <= TOWER_REACH * 2) {
                    clear = false;
                    break;
                }
            }
            if (clear) spots.add(index);
        }
        return spots;
    }

    /** How far one column of a wall stands from another, read round the wall when it closes. */
    private static int away(int index, int other, int length, boolean closed) {
        int far = Math.abs(index - other);
        return closed ? Math.min(far, length - far) : far;
    }

    /**
     * Whether a column stands in a tower's own room or its doorway, which the wall leaves to the tower.
     * <p>
     * The room is the tower's 3 by 3 inside. The doorway is the lane on the door's side: the tower's door opens into the
     * shelf, so the wall thickens straight across that lane, and a wall of three courses and three thick reaches the
     * tunnel the door opens through. The lane is left clear for the tower's own depth and, past that, as deep as the wall
     * thickens, so the way in through the door is open whatever thickness is asked for.
     * <p>
     * Every other column is the wall's, laid through the tower's wall of the same stone, so the two meet and no gap
     * stands between them. The tower is placed after the wall, so its own blocks settle where the two overlap.
     */
    public static Predicate<BlockPos> inTowers(List<Stop> stops, List<Integer> spots, int thickness) {
        List<int[]> towers = new ArrayList<>(spots.size());
        for (int index : spots) {
            Stop stop = stops.get(index);
            towers.add(new int[] {stop.x(), stop.z(), stop.inwardX(), stop.inwardZ()});
        }
        int lane = Math.max(TOWER_DOOR, thickness - 1);
        return column -> {
            for (int[] tower : towers) {
                int dx = column.getX() - tower[0];
                int dz = column.getZ() - tower[1];
                if (Math.abs(dx) <= TOWER_CORE && Math.abs(dz) <= TOWER_CORE) return true;
                // A stop with no way inward has no lane: only its room is left alone.
                if (tower[2] == 0 && tower[3] == 0) continue;
                int along = dx * tower[2] + dz * tower[3];
                int across = dx * tower[3] - dz * tower[2];
                if (across == 0 && along >= 0 && along <= lane) return true;
            }
            return false;
        };
    }

    /**
     * Stands the towers, each turned so its door looks into the shelf, on the ground the generator makes under the column
     * the tower stands on, with a skirt of stone down to the ground under its whole footprint.
     * <p>
     * The Carn Dum copy carries no air, so a tower writes its own blocks and never clears the ground or the wall about it.
     * The wall leaves only the tower's room and its doorway alone ({@link #inTowers(List, List, int)}), so the wall runs
     * into the tower's wall, no gap is left between them, and the door still opens.
     *
     * @param thickness how many columns thick the wall is, so the doorway lane is cleared as deep as the wall is
     * @param held a column the owner lays by hand, where no tower stands
     * @return the towers stood
     */
    public static int towers(ServerLevel level, List<Stop> stops, List<Integer> spots, int thickness,
                              Predicate<BlockPos> held) {
        if (spots.isEmpty()) return 0;
        Identifier id = Identifier.tryParse(TOWER);
        if (id == null) return 0;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int stood = 0;
        for (int index : spots) {
            Stop stop = stops.get(index);
            cursor.set(stop.x(), 0, stop.z());
            // A tower in the ground the owner lays by hand is his to place.
            if (held.test(cursor)) continue;
            Rotation turn = turn(stop.inwardX(), stop.inwardZ());
            StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(turn).setIgnoreEntities(true);
            int base = made(level, stop.x(), stop.z()) + 1;
            BlockPos origin = seat(template, stop.x(), base, stop.z(), turn);
            // A turned template's box is not anchored at its corner: its low side reads -8 once the tower is turned, and
            // the corner the tower is laid from takes that back. Every column of the footprint is therefore read from the
            // box's own low corner and not from the origin, which on a turn stands eight blocks off the tower - that offset
            // laid a pad of stone beside every tower instead of under it.
            BoundingBox box = template.getBoundingBox(settings, BlockPos.ZERO);
            for (int x = box.minX(); x <= box.maxX(); x += 8) {
                for (int z = box.minZ(); z <= box.maxZ(); z += 8) {
                    int at = origin.getX() + x;
                    int be = origin.getZ() + z;
                    if (!level.hasChunkAt(at, be)) level.getChunk(at >> 4, be >> 4);
                }
            }
            // The rim steps, so the ground under the tower's own 9 blocks can stand below the column it is seated on, and a
            // tower on a clifftop rim stood with its outer corner in the air. The skirt runs the wall's stone down to the
            // ground under every column of the footprint, however far that is - the same way the wall's own columns reach
            // the ground - so no corner of the tower hangs and no gap shows under it.
            for (int x = box.minX(); x <= box.maxX(); x++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    int at = origin.getX() + x;
                    int be = origin.getZ() + z;
                    int ground = made(level, at, be);
                    for (int y = ground + 1; y < base; y++) {
                        cursor.set(at, y, be);
                        if (!level.getBlockState(cursor).isAir()) continue;
                        level.setBlock(cursor, COBBLED_MOUNTAIN_STONE.get().defaultBlockState(), 2);
                    }
                }
            }
            template.placeInWorld(level, origin, origin, settings, level.getRandom(), 2);
            // The doorway is the tower's own air, and the copy carries no air, so stone an earlier run put in the tunnel
            // would stay and seal the door. The lane is cleared here, one course for each of the door's two, as deep as
            // the wall thickens - the same lane the wall itself leaves alone.
            if (stop.inwardX() != 0 || stop.inwardZ() != 0) {
                int lane = Math.max(TOWER_DOOR, thickness - 1);
                for (int k = 2; k <= lane; k++) {
                    int at = stop.x() + stop.inwardX() * k;
                    int be = stop.z() + stop.inwardZ() * k;
                    for (int y = base + 1; y <= base + 2; y++) {
                        cursor.set(at, y, be);
                        if (level.getBlockState(cursor).isAir()) continue;
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
            stood++;
        }
        return stood;
    }

    /** The turn that puts a tower's east-facing door towards the inside of the wall. */
    private static Rotation turn(int inwardX, int inwardZ) {
        if (Math.abs(inwardX) >= Math.abs(inwardZ)) return inwardX < 0 ? Rotation.CLOCKWISE_180 : Rotation.NONE;
        return inwardZ > 0 ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90;
    }

    /** The corner a tower is laid from, so its middle stands on the column and its foot course on the ground. */
    private static BlockPos seat(StructureTemplate template, int x, int y, int z, Rotation turn) {
        BoundingBox box = template.getBoundingBox(new StructurePlaceSettings().setRotation(turn), BlockPos.ZERO);
        int across = box.maxX() - box.minX() + 1;
        int deep = box.maxZ() - box.minZ() + 1;
        return new BlockPos(x, y, z)
                .offset(-(across - 1) / 2 - box.minX(), -box.minY(), -(deep - 1) / 2 - box.minZ());
    }

    /** The stop nearest a point: where a gate stands, or -1 when the rim has no stop. */
    public static int gateAt(List<Stop> stops, int x, int z) {
        int best = -1;
        long shortest = Long.MAX_VALUE;
        for (int index = 0; index < stops.size(); index++) {
            long dx = stops.get(index).x() - x;
            long dz = stops.get(index).z() - z;
            long away = dx * dx + dz * dz;
            if (away < shortest) {
                shortest = away;
                best = index;
            }
        }
        return best;
    }

    /** The stones a recorded wall names, in order: an unknown id is left out, and none named wears the mod's stone. */
    public static List<BlockState> stonesOf(List<String> named) {
        List<BlockState> stones = new ArrayList<>(named.size());
        for (String id : named) {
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

    /**
     * The ground the world's own generator makes at a column, whatever stands on it now.
     * <p>
     * The rim is read from this and not from the surface, so a build standing on the shelf - a wall, a tower, a piece the
     * owner is trying out - cannot cut the shelf's level set and break its rim in two. It is also the same answer in every
     * world, which is what a recorded line needs, and it answers for ground that is not loaded, so the trace does not
     * depend on how far the player has walked.
     */
    public static int made(ServerLevel level, int x, int z) {
        return level.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, level,
                level.getChunkSource().randomState()) - 1;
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
        // A shoulder too narrow for the whole thickness still takes the wall: the side that holds the most columns is the
        // way inward, and the columns past the shelf stand on the wall's own fill over the drop. A wall never thins to a
        // single column, which is what left the owner a lone column beside the gate where three belong.
        return reached(inside, wide, deep, x, z, -side[0], -side[1], thickness)
                > reached(inside, wide, deep, x, z, side[0], side[1], thickness) ? new int[]{-side[0], -side[1]} : side;
    }

    /** How many of the columns towards one side stand inside the line, up to the wall's own thickness. */
    private static int reached(boolean[] inside, int wide, int deep, int x, int z, int stepX, int stepZ, int thickness) {
        int held = 0;
        for (int away = 0; away < thickness; away++) {
            int nx = x + stepX * away;
            int nz = z + stepZ * away;
            if (nx < 0 || nz < 0 || nx >= wide || nz >= deep || !inside[nx * deep + nz]) break;
            held++;
        }
        return held;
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
