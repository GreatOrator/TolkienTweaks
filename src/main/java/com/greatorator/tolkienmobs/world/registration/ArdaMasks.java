package com.greatorator.tolkienmobs.world.registration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * The reference masks, as world generation reads them.
 * <p>
 * Arda's ground began as a hand-drawn 48 by 36 grid with seven river polylines on it. The maps the
 * world was drawn from are rasters, and they are read here instead: a river mask and a lake mask, which
 * say how much of each cell the drawing marks, and a mountain mask whose brightness is height. All cover the
 * world's own frame at {@link #BLOCKS} blocks to the pixel, which is x -5120..19456 by
 * z -10240..8192, or 3072 by 2304 pixels, and they are baked from the 8192 originals by
 * {@code tools/arda_masks.py} using the calibration in {@code Reference/work/calibration.json}.
 * <p>
 * Nothing here is fatal. A missing image leaves its mask empty and the drawing answers as it did
 * before, so a build without the assets still makes a world.
 */
final class ArdaMasks {
    /** Blocks to the pixel in all three masks. */
    static final int BLOCKS = 8;
    private static final int WEST = -5120;
    private static final int NORTH = -10240;
    private static final int WIDTH = (19456 - WEST) / BLOCKS;
    private static final int HEIGHT = (8192 - NORTH) / BLOCKS;

    /** The rivers and lakes masks: the share of each cell the drawing marks, 0 to 255. */
    private static final byte[] RIVERS = coverage("rivers.png");
    /**
     * The Bruinen's own corner, baked again at three blocks to the pixel and read over its own window.
     * <p>
     * Eight-block pixels cannot place a channel twelve blocks wide: the mask says a river runs through
     * an eight-block square, and the river the city runs out to has to be met block for block. So the
     * corner of the map the city stands in has a fine bake of its own, and inside that window it answers
     * instead of the coarse one.
     */
    private static final int BRUINEN_BLOCKS = 3;
    private static final int BRUINEN_WEST = 4200;
    private static final int BRUINEN_NORTH = -4100;
    private static final int BRUINEN_WIDE = (5400 - BRUINEN_WEST) / BRUINEN_BLOCKS;
    private static final int BRUINEN_DEEP = (-2900 - BRUINEN_NORTH) / BRUINEN_BLOCKS;
    private static final boolean[] BRUINEN = fine("bruinen.png", BRUINEN_WIDE, BRUINEN_DEEP);
    /**
     * The Withywindle's own corner, baked at three blocks to the pixel for the reason the Bruinen's is.
     * <p>
     * The drawing's cell is eight blocks across, which cannot say a channel nine blocks wide: the wood's stream
     * would come out as a run of whole squares between the Old Forest and the Brandywine. The window holds the
     * wood and the water west of it, and inside it the fine sheet answers instead of the coarse one.
     */
    private static final int WITHY_BLOCKS = 3;
    private static final int WITHY_WEST = 1152;
    private static final int WITHY_NORTH = -3288;
    private static final int WITHY_WIDE = (2016 - WITHY_WEST) / WITHY_BLOCKS;
    private static final int WITHY_DEEP = (-2688 - WITHY_NORTH) / WITHY_BLOCKS;
    private static final boolean[] WITHY = fine("withywindle.png", WITHY_WIDE, WITHY_DEEP);
    private static final byte[] LAKES = coverage("lakes.png");
    /**
     * The named rivers, one byte per cell: 0 where the channel has no name of its own and 1..4 for the
     * rivers the bake could name without guessing. Baked by {@code tools/arda_river_names.py}.
     */
    private static final byte[] RIVER_NAMES = coverage("river-names.png");
    /**
     * How much of a cell the drawing has to mark before the game calls it water.
     * <p>
     * Cells are eight blocks across and the drawing's own pixel is four, so a river crossing a cell
     * covers half of it, and a thin tributary drawn along a cell's middle covers a third. Held at a
     * third, the tributary is still a channel and a wide river's bank falls just outside the line drawn.
     */
    private static final double WATER = 0.3D;
    /** The narrowest a drawn channel is cut to, in blocks: a river a person can still stand in. */
    private static final int RIVER_MIN = 3;
    /** How finely, and how far, a channel's width is walked when a third of it is taken off. */
    private static final int RIVER_STEP = 4;
    private static final int RIVER_WALK = 60;
    /**
     * The mountain mask: brightness is height, and its whitest pixel is the crown.
     * <p>
     * It reaches pure white, so the pin is on the ranges' own summits: a column the mask draws white
     * stands at the crown the city's massif reaches, and the ground is raised toward it by the brightness
     * between, which the blur turns into a range rising out of the country.
     */
    private static final byte[] ROCK = coverage("mountains.png");
    /** How bright the mask's brightest pixel is, from 0 to 1: the climb that pins the crown. */
    private static final double PEAK = peak(ROCK);

    /** The topography, unsigned 16-bit at BLOCKS to the pixel; sea is zero. */
    private static final char[] GROUND = ground("height.png");
    /** What {@link #ground} answers where the heightmap has no land. */
    static final int NO_GROUND = Integer.MIN_VALUE;

    private ArdaMasks() {
    }

    /**
     * The Hobbiton site: the footprint the village is cut in and the reach the drawn water still has beside it,
     * where the drawing is not allowed to flood at all.
     * <p>
     * The village stands on the pond's north and east banks - {@code ArdaMap}'s footprint, 866..1,417 by
     * -2,917..-2,449 - and the drawing floods its west edge, its east edge and a branch through its middle. The
     * village's cut lays its own pond and its own ground over the footprint, so every column the drawing floods under
     * it is cleared and dressed as dry land, and what the drawing kept flooding just outside the edges survived as
     * water the build does not have: a pool at either end and a channel running up to the village. The owner
     * photographed exactly that on 5 December 2026 - the western water at 707, -2,783 and its last blocks at 850,
     * -2,831, the eastern at 1,441, -2,737 and 1,435, -2,784 - which are the two farthest reaches either side of the
     * build.
     * <p>
     * So the water is taken out of the drawing itself: the footprint, carried 166 blocks west to 700 - the western
     * water's own end, since nothing is drawn west of 704 on these rows, so that branch goes whole - and 33 east to
     * 1,450, past the eastern channel's inner bank. Everything at the site then reads as the dry Shire country it
     * stands in: no water, no bank graded to hold it, no bed cut under the village, and nothing left outside the
     * walls to poke out of the build.
     * <p>
     * The east side is faded rather than cut. The drawn pond runs on east of the build, and a mask taken to nought at
     * one column leaves that water ending on a straight line with a bank built up along it - a wall of water at the
     * village's shoulder. Over {@link #HOBBITON_FADE} blocks the water comes back instead, so the pond's own west
     * shore is a shore: the coverage ramps up, the bed is graded by it, and the ground rises out of the water where
     * the drawing puts the bank.
     */
    private static final int HOBBITON_WEST = 700;
    private static final int HOBBITON_EAST = 1450;
    private static final int HOBBITON_NORTH = -2917;
    private static final int HOBBITON_SOUTH = -2449;
    /** How far outside that core the drawing's water is faded back in, in blocks. */
    private static final int HOBBITON_FADE = 24;

    /**
     * How much of the drawing's water a column keeps: none inside the Hobbiton site, all of it
     * {@link #HOBBITON_FADE} blocks outside, and a ramp between the two.
     * <p>
     * Multiplied into the water masks rather than tested beside them, so every read of the drawing agrees: a column
     * half way out keeps half its river, the channel narrows to nothing, its bank stops being grown, and a lake's bed
     * grades up through the same ramp as the water it holds.
     */
    private static double wetness(int blockX, int blockZ) {
        double out = Math.max(Math.max(HOBBITON_WEST - blockX, blockX - HOBBITON_EAST),
                Math.max(HOBBITON_NORTH - blockZ, blockZ - HOBBITON_SOUTH));
        if (out <= 0.0D) {
            return 0.0D;
        }
        return out >= HOBBITON_FADE ? 1.0D : out / HOBBITON_FADE;
    }

    /**
     * Whether the river mask runs through a column, narrowed by a third.
     * <p>
     * The rivers the map is drawn from are wide - the bake marks a channel forty blocks across and more
     * - and water laid across the whole of that is a river with no banks worth the name: nothing to
     * bridge, nothing to ford, and every drawn brook the width of a lake. A third of the width is taken
     * off, a sixth from each bank, so a forty-block channel reads at twenty-eight and a wide one at
     * about two-thirds of what it was. The cut is proportional rather than a fixed number of blocks because the
     * drawings are not one width: a channel is cut where the drawing is still water that far in from each
     * bank, and never taken under {@link #RIVER_MIN} blocks, which is the narrowest a channel can be and
     * still be a channel.
     */
    static boolean river(int blockX, int blockZ) {
        int column = Math.floorDiv(blockX - BRUINEN_WEST, BRUINEN_BLOCKS);
        int row = Math.floorDiv(blockZ - BRUINEN_NORTH, BRUINEN_BLOCKS);
        if (column >= 0 && column < BRUINEN_WIDE && row >= 0 && row < BRUINEN_DEEP) {
            return BRUINEN[row * BRUINEN_WIDE + column];
        }
        if (fineWater(blockX, blockZ, WITHY_WEST, WITHY_NORTH, WITHY_WIDE, WITHY_DEEP, WITHY_BLOCKS, WITHY)) {
            return true;
        }
        if (!drawn(blockX, blockZ)) {
            return false;
        }
        int cut = cut(blockX, blockZ);
        if (cut == 0) {
            return true;
        }
        // The two banks are narrowed on their own and each may give some of that back, so the channel is not a
        // rectangle cut down its middle: a river crossing flat country wanders out and back by a few blocks a bend,
        // and the same river in a gorge keeps the straight walls the drawing gives it. The wander is read off the
        // ground's own fall, which is the map's own answer to how steep the country there is.
        double steep = steepness(blockX, blockZ);
        return drawn(blockX + inset(blockX, blockZ, cut, 1, 0, steep), blockZ)
                && drawn(blockX - inset(blockX, blockZ, cut, -1, 0, steep), blockZ)
                && drawn(blockX, blockZ + inset(blockX, blockZ, cut, 0, 1, steep))
                && drawn(blockX, blockZ - inset(blockX, blockZ, cut, 0, -1, steep));
    }

    /**
     * How far in from the drawn bank one side of the channel is cut, in blocks: the drawing's own sixth, plus the
     * gorge where the country falls, less the wander where it does not.
     * <p>
     * The inset is what the channel is narrowed by, so more of it is a narrower river. Steep ground takes six more
     * blocks a side, which is a stream in the hills where the drawing has a river forty across; flat ground gives up
     * to {@link #MEANDER} of the drawing's own sixth again, and the banks bulge and draw in as the noise turns.
     */
    private static int inset(int blockX, int blockZ, int cut, int stepX, int stepZ, double steep) {
        int gorge = (int) Math.round(steep * STEEP_CUT);
        int wander = (int) Math.round((noise(blockX, blockZ, MEANDER_SCALE, stepX * 3 + stepZ * 11 + 17) - 0.5D)
                * 2.0D * MEANDER * (1.0D - steep));
        return Math.max(1, cut + gorge - wander);
    }

    /**
     * How steeply the drawn ground falls at a column, from nothing to one, read over {@link #SLOPE_RUN} blocks in
     * each of the two directions a bank is measured along.
     * <p>
     * The height raster is sixteen bits with the drawing's white at three hundred and eighteen blocks, so a fall of
     * one block in one block of run is that many raw units. Held at nothing to one, the number is the share of the
     * cut the gorge takes and the share of the wander that is given back.
     */
    private static double steepness(int blockX, int blockZ) {
        int here = ground(blockX, blockZ);
        if (here == NO_GROUND) {
            return 1.0D;
        }
        int east = ground(blockX + SLOPE_RUN, blockZ);
        int south = ground(blockX, blockZ + SLOPE_RUN);
        if (east == NO_GROUND || south == NO_GROUND) {
            return 1.0D;
        }
        double drop = Math.max(Math.abs(east - here), Math.abs(south - here));
        return Math.min(1.0D, drop / (RAW_PER_BLOCK * SLOPE_RUN * SLOPE_STEEP));
    }

    /** How many raw units of the height raster stand for one block of ground: the drawing's white is 318. */
    private static final double RAW_PER_BLOCK = 65535.0D / 318.0D;
    /** How far the ground is read in each direction for its fall, in blocks. */
    private static final int SLOPE_RUN = 8;
    /** The fall, in blocks a block, at which the country is called steep enough to take the whole gorge. */
    private static final double SLOPE_STEEP = 0.3D;
    /** How many blocks a side the channel is narrowed further where the country is steep. */
    private static final int STEEP_CUT = 10;
    /** How many blocks a bank may wander out of its drawn line where the country is flat, and the noise's size. */
    private static final int MEANDER = 9;
    private static final int MEANDER_SCALE = 128;

    /** A smooth noise over the block plane, from the mask's own integer hash: the banks' wander is read from it. */
    private static double noise(int blockX, int blockZ, int scale, int seed) {
        double across = blockX / (double) scale;
        double along = blockZ / (double) scale;
        int west = (int) Math.floor(across);
        int north = (int) Math.floor(along);
        double shareX = smooth(across - west);
        double shareZ = smooth(along - north);
        double north1 = hash(west, north, seed) + (hash(west + 1, north, seed) - hash(west, north, seed)) * shareX;
        double south1 = hash(west, north + 1, seed) + (hash(west + 1, north + 1, seed) - hash(west, north + 1, seed)) * shareX;
        return north1 + (south1 - north1) * shareZ;
    }

    private static double smooth(double share) {
        return share * share * (3.0D - 2.0D * share);
    }

    private static double hash(int west, int north, int seed) {
        int mixed = west * 0x27D4EB2D ^ north * 0x165667B1 ^ seed * 0x9E3779B1;
        mixed ^= mixed >>> 15;
        mixed *= 0x2545F491;
        mixed ^= mixed >>> 13;
        return (mixed >>> 8) / (double) (1 << 24);
    }

    /** Whether the drawing marks a column as water, before any narrowing. */
    private static boolean drawn(int blockX, int blockZ) {
        return cover(RIVERS, blockX, blockZ) * wetness(blockX, blockZ) >= WATER;
    }

    /**
     * How far each bank is taken in, in blocks: a sixth of the channel's width, never enough to leave it
     * under {@link #RIVER_MIN} across.
     */
    private static int cut(int blockX, int blockZ) {
        int width = channelWidth(blockX, blockZ);
        int sixth = width / 6;
        return Math.max(0, Math.min(sixth, (width - RIVER_MIN) / 2));
    }

    /**
     * The channel's width at a column, in blocks.
     * <p>
     * Walked as far as the drawing is water along each of the four axes and read as the shorter of the
     * two chords through the column: the long one runs down the river, the short one crosses it. Every
     * column across a straight channel is on the same chord, so the width is the channel's own and not
     * the reader's distance from the bank.
     */
    static int channelWidth(int blockX, int blockZ) {
        int across = reach(blockX, blockZ, 1, 0) + reach(blockX, blockZ, -1, 0) + 1;
        int along = reach(blockX, blockZ, 0, 1) + reach(blockX, blockZ, 0, -1) + 1;
        return Math.min(across, along);
    }

    /**
     * How deep the water stands in a river column: one block at the bank, deepening a block per block
     * toward the middle, and never more than {@code cap}.
     * <p>
     * Measured from the narrowed bank rather than from the drawing's: the cut is already taken off the
     * edge, so the distance to the drawn bank is that much further out and a slope measured from it would
     * begin outside the water and leave the channel square again - which is exactly what it did. The walk
     * is in single blocks, because one block out of the water is one block of depth it cannot have, and it
     * ends at the cap's own distance, since past that the cap answers and deeper is flat.
     */
    static int riverDepth(int blockX, int blockZ, int cap) {
        int cut = cut(blockX, blockZ);
        int edge = 0;
        for (int step = 1; step <= cap + cut; step++) {
            if (!drawn(blockX + step, blockZ) || !drawn(blockX - step, blockZ)
                    || !drawn(blockX, blockZ + step) || !drawn(blockX, blockZ - step)) {
                edge = step - 1;
                break;
            }
            edge = step;
        }
        return Math.max(1, Math.min(cap, edge - cut + 1));
    }

    /** How far the drawing is still water from a column, walking out in one direction. */
    private static int reach(int blockX, int blockZ, int stepX, int stepZ) {
        int out = 0;
        for (int step = RIVER_WALK; step >= RIVER_STEP; step -= RIVER_STEP) {
            if (!drawn(blockX + stepX * step, blockZ + stepZ * step)) {
                continue;
            }
            out = step;
            break;
        }
        return out;
    }

    /**
     * How bright the mountain mask is over a column, from nothing to the pin.
     * <p>
     * Read between the cells like the water masks, because a bright ridge taken nearest would climb in
     * steps of eight blocks and terrace the flanks it is meant to smooth.
     */
    static double rock(int blockX, int blockZ) {
        return PEAK <= 0.0D ? 0.0D : cover(ROCK, blockX, blockZ) / PEAK;
    }

    /**
     * The ground at a column, raised by how bright the mountain mask is over it.
     * <p>
     * A climb, not a blend toward one height. The blend read as a way to make the drawn ranges and the build reach
     * the same sky, and it is what made the flat tops: every bright column was pulled toward the crown in proportion
     * to the brightness, so the height the drawing gave a peak was multiplied out as the mask reached white and a
     * whole summit came out as one plane at the crown, however much relief the drawing had in it. Added instead, the
     * mask lifts a column by its own share of {@code gain} and the drawing's relief survives the climb: the tallest
     * drawn ground under the brightest mask reaches the sky, and a shoulder a dozen blocks under it stays a dozen
     * blocks under it. Black leaves the ground exactly as it was drawn.
     */
    static int raise(int blockX, int blockZ, int height, int gain) {
        double rock = rock(blockX, blockZ);
        if (rock <= 0.0D || gain <= 0) {
            return height;
        }
        return height + (int) Math.round(rock * gain);
    }

    /**
     * Which named river a column's water belongs to, or 0 for water the bake could not name.
     * <p>
     * Read nearest rather than between cells: the name is a fact about the whole channel, so a bank that
     * falls inside a named river takes that name to its own edge instead of fading into the generic one.
     */
    static int riverName(int blockX, int blockZ) {
        if (RIVER_NAMES.length == 0) {
            return 0;
        }
        int column = Math.floorDiv(blockX - WEST, BLOCKS);
        int row = Math.floorDiv(blockZ - NORTH, BLOCKS);
        if (column < 0 || column >= WIDTH || row < 0 || row >= HEIGHT) {
            return 0;
        }
        return RIVER_NAMES[row * WIDTH + column] & 0xFF;
    }

    /**
     * Whether the drawing marks a cell as river water, read a cell at a time.
     * <p>
     * The bank the ground beside a river is graded over is grown from these, so the test has to answer for
     * a whole cell at once and to cost nothing: the narrowed channel a block at a time is what the water is,
     * but the drawn edge is where the ground beside it has to start coming down.
     */
    static boolean waterCell(int column, int row) {
        if (column < 0 || column >= WIDTH || row < 0 || row >= HEIGHT) {
            return false;
        }
        double wet = wetness(WEST + column * BLOCKS + BLOCKS / 2, NORTH + row * BLOCKS + BLOCKS / 2);
        if (wet <= 0.0D) {
            return false;
        }
        int fineColumn = Math.floorDiv(column * BLOCKS + WEST - BRUINEN_WEST, BRUINEN_BLOCKS);
        int fineRow = Math.floorDiv(row * BLOCKS + NORTH - BRUINEN_NORTH, BRUINEN_BLOCKS);
        if (fineColumn >= 0 && fineColumn < BRUINEN_WIDE && fineRow >= 0 && fineRow < BRUINEN_DEEP
                && BRUINEN[fineRow * BRUINEN_WIDE + fineColumn]) {
            return true;
        }
        if (fineWater(WEST + column * BLOCKS + BLOCKS / 2, NORTH + row * BLOCKS + BLOCKS / 2,
                WITHY_WEST, WITHY_NORTH, WITHY_WIDE, WITHY_DEEP, WITHY_BLOCKS, WITHY)) {
            return true;
        }
        return RIVERS.length != 0 && (RIVERS[row * WIDTH + column] & 0xFF) * wet >= WATER * 255.0D;
    }

    /**
     * Whether the drawing marks a cell as river water, a cell at a time and lakes aside.
     * <p>
     * {@link #waterCell} answers for rivers and lakes together, which is what the bank a lake keeps its water with
     * wants. A river's valley is grown from its channel, and a lake's shore is graded by a rule of its own, so the
     * growing needs the rivers alone or every lake in the world would have a river's valley cut round it.
     */
    static boolean riverCell(int column, int row) {
        if (column < 0 || column >= WIDTH || row < 0 || row >= HEIGHT) {
            return false;
        }
        double wet = wetness(WEST + column * BLOCKS + BLOCKS / 2, NORTH + row * BLOCKS + BLOCKS / 2);
        if (wet <= 0.0D) {
            return false;
        }
        int fineColumn = Math.floorDiv(column * BLOCKS + WEST - BRUINEN_WEST, BRUINEN_BLOCKS);
        int fineRow = Math.floorDiv(row * BLOCKS + NORTH - BRUINEN_NORTH, BRUINEN_BLOCKS);
        if (fineColumn >= 0 && fineColumn < BRUINEN_WIDE && fineRow >= 0 && fineRow < BRUINEN_DEEP
                && BRUINEN[fineRow * BRUINEN_WIDE + fineColumn]) {
            return true;
        }
        if (fineWater(WEST + column * BLOCKS + BLOCKS / 2, NORTH + row * BLOCKS + BLOCKS / 2,
                WITHY_WEST, WITHY_NORTH, WITHY_WIDE, WITHY_DEEP, WITHY_BLOCKS, WITHY)) {
            return true;
        }
        return RIVERS.length != 0 && (RIVERS[row * WIDTH + column] & 0xFF) * wet >= WATER * 255.0D;
    }

    /**
     * How far each cell of drawn water runs from the ford by the water's own way, on both halves of the
     * river: 0 for water the dale does not reach, and the run in cells plus one otherwise.
     * <p>
     * Both halves are needed, and they are needed as one number: the level the dale holds and the bank the
     * ground beside it is graded over are the same distance read twice, and they have to agree. Kept for the
     * leaving half alone, the water coming down into the vale had no run at all and took its level off the
     * vale's apron - a radius, measured from the floor's rectangle rather than from the river. A radius is
     * not a channel, so the surface was pulled down across the river instead of along it: seventeen blocks
     * over a forty-block channel at the vale's south rim, water lying on a hillside in plates. And where the
     * two halves met at the ford, the held level and the apron's met in one step of twenty-four blocks,
     * which is the wall of water standing in the ford.
     */
    private static volatile byte[] DALE_RUN = new byte[0];

    /**
     * Builds the dale: the Bruinen's own drawn course downstream of the vale, grown out by the bank the
     * ground beside it is graded over.
     * <p>
     * A radius round the vale cannot tell the Bruinen from the Brandywine, and no radius reaches the end of
     * the course: the river leaves the vale at 155 in the drawing and runs six thousand blocks to come down
     * to the vale's own level, through every bend and crossing on the way. So the water is followed from the
     * ford itself - the ford's own water is the seed, the following takes a cell at a time along the channel,
     * and the reach caps how far it goes - and the number it gives is the water's own distance from the
     * crossing, which is what the fall is measured along, on both halves of the river.
     * <p>
     * One following comes out of it, and one number. The level the dale holds and the bank the ground beside
     * the water is graded over are that number read twice: kept apart - the level from the leaving half and
     * the bank from both - the two disagreed at the ford, and the disagreement was the wall of water.
     * <p>
     * Built once and read a byte at a time: every river column asks it, so the answer has to cost nothing.
     * <p>
     * The ford's own cells are the run of nought: the water the dale holds at the vale's level. Every
     * other cell of water is its distance along the channel from that crossing, and the fall of the water
     * is measured along the same run.
     */
    static void buildDale(int fromX, int fromZ, int reachBlocks) {
        DALE_RUN = follow(fromX, fromZ, reachBlocks);
    }

    /** One following of the drawn water from the ford, out along both halves of the river. */
    private static byte[] follow(int fromX, int fromZ, int reachBlocks) {
        byte[] run = new byte[WIDTH * HEIGHT];
        if (RIVER_NAMES.length == 0) {
            return run;
        }
        int fordColumn = Math.floorDiv(fromX - WEST, BLOCKS);
        int fordRow = Math.floorDiv(fromZ - NORTH, BLOCKS);
        int[] queue = new int[1 << 14];
        int tail = 0;
        // The ford's own water is the only seed. Seeded from every water cell at once - which is what this
        // did - every stretch of the river had a run of nought, the following never took a step, and the
        // fall came out as the vale's water from the ford to the sea: the river lay eighty blocks under the
        // drawing for a thousand blocks, with the drawn country standing over it as a wall either side.
        for (int spread = 0; spread <= 3 && tail == 0; spread++) {
            for (int row = fordRow - spread; row <= fordRow + spread; row++) {
                for (int column = fordColumn - spread; column <= fordColumn + spread; column++) {
                    if (Math.max(Math.abs(row - fordRow), Math.abs(column - fordColumn)) != spread) {
                        continue;
                    }
                    if (!waterCell(column, row)) {
                        continue;
                    }
                    run[row * WIDTH + column] = 1;
                    if (tail == queue.length) {
                        queue = java.util.Arrays.copyOf(queue, tail * 2);
                    }
                    queue[tail++] = row * WIDTH + column;
                }
            }
        }
        int limit = Math.max(1, Math.min(254, reachBlocks / BLOCKS));
        for (int step = 1; step < limit; step++) {
            int end = tail;
            for (int at = 0; at < end; at++) {
                int cell = queue[at];
                int next = (run[cell] & 0xFF) + 1;
                int row = cell / WIDTH;
                int column = cell - row * WIDTH;
                for (int dir = 0; dir < 4; dir++) {
                    int nearRow = row + (dir == 0 ? 1 : dir == 1 ? -1 : 0);
                    int nearColumn = column + (dir == 2 ? 1 : dir == 3 ? -1 : 0);
                    if (nearRow < 0 || nearRow >= HEIGHT || nearColumn < 0 || nearColumn >= WIDTH) {
                        continue;
                    }
                    int nearCell = nearRow * WIDTH + nearColumn;
                    if (run[nearCell] != 0 || !waterCell(nearColumn, nearRow)) {
                        continue;
                    }
                    run[nearCell] = (byte) next;
                    if (tail == queue.length) {
                        queue = java.util.Arrays.copyOf(queue, tail * 2);
                    }
                    queue[tail++] = nearCell;
                }
            }
        }
        return run;
    }

    /**
     * How far a column of drawn water runs from the ford by the water's own way, in blocks, on both halves of
     * the river, or -1 where the dale does not reach it.
     */
    static int daleRun(int blockX, int blockZ) {
        return runOf(DALE_RUN, blockX, blockZ);
    }

    private static int runOf(byte[] run, int blockX, int blockZ) {
        if (run.length == 0) {
            return -1;
        }
        int column = Math.floorDiv(blockX - WEST, BLOCKS);
        int row = Math.floorDiv(blockZ - NORTH, BLOCKS);
        if (column < 0 || column >= WIDTH || row < 0 || row >= HEIGHT) {
            return -1;
        }
        int value = run[row * WIDTH + column] & 0xFF;
        if (value == 0) {
            // The channel is narrowed from the drawn one and the cells are the drawing's own, so water can
            // stand in a cell the run never reached. The nearest step out is the run it has.
            value = Integer.MAX_VALUE;
            for (int dir = 0; dir < 4; dir++) {
                int nearRow = row + (dir == 0 ? 1 : dir == 1 ? -1 : 0);
                int nearColumn = column + (dir == 2 ? 1 : dir == 3 ? -1 : 0);
                if (nearRow < 0 || nearRow >= HEIGHT || nearColumn < 0 || nearColumn >= WIDTH) {
                    continue;
                }
                int near = run[nearRow * WIDTH + nearColumn] & 0xFF;
                if (near != 0) {
                    value = Math.min(value, near);
                }
            }
            if (value == Integer.MAX_VALUE) {
                return -1;
            }
        }
        return (value - 1) * BLOCKS;
    }

    /**
     * The lake sheets, one byte per cell: 0 for dry ground and 1..6 for the sheet a cell belongs to. Baked by
     * {@code tools/arda_lake_ids.py} from the same mask, so a lake can be given one water level of its own
     * instead of inheriting the rise and fall of the ground it is drawn over.
     */
    private static final byte[] LAKE_SHEETS = coverage("lake-ids.png");

    static int lakeId(int blockX, int blockZ) {
        if (LAKE_SHEETS.length == 0 || wetness(blockX, blockZ) <= 0.0D) {
            return 0;
        }
        int column = Math.floorDiv(blockX - WEST, BLOCKS);
        int row = Math.floorDiv(blockZ - NORTH, BLOCKS);
        if (column < 0 || column >= WIDTH || row < 0 || row >= HEIGHT) {
            return 0;
        }
        int id = LAKE_SHEETS[row * WIDTH + column] & 0xFF;
        if (id != 0) {
            return id;
        }
        // The coverage test interpolates between cells, so a column can be water while the cell under it is
        // dry. Reading only that cell would leave a rim of the sheet with no level, and a rim laid at the
        // ground is the first step of the staircase this bake exists to remove.
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                int nearColumn = column + dx;
                int nearRow = row + dz;
                if (nearColumn < 0 || nearColumn >= WIDTH || nearRow < 0 || nearRow >= HEIGHT) {
                    continue;
                }
                int near = LAKE_SHEETS[nearRow * WIDTH + nearColumn] & 0xFF;
                if (near != 0) {
                    return near;
                }
            }
        }
        return 0;
    }

    static byte[] lakeSheets() {
        return LAKE_SHEETS;
    }

    /**
     * Whether the drawing's sea is within three of its own pixels of a column.
     * <p>
     * The height raster is the map's coast and the country grid is a poster: the grid's cells are half a kilometre
     * across and paint land over water, so the shore cannot be read off the cells - a beach would only appear where
     * two drawn cells happened to meet. The raster's own zero is the sea, and a column within a pixel of it is the
     * water's edge. Read nearest, from the same raster the ground comes from, so the test costs forty-nine array reads
     * and no spline.
     */
    static boolean nearSea(int blockX, int blockZ) {
        if (GROUND.length == 0) {
            return false;
        }
        int column = Math.floorDiv(blockX - WEST, BLOCKS);
        int row = Math.floorDiv(blockZ - NORTH, BLOCKS);
        // Three pixels, twenty-four blocks: the raster's coast is a stair of its own pixels, and a beach read only
        // over the one beside it would be eight blocks wide or absent wherever the stair runs the other way.
        for (int dz = -3; dz <= 3; dz++) {
            int nearRow = row + dz;
            if (nearRow < 0 || nearRow >= HEIGHT) {
                continue;
            }
            for (int dx = -3; dx <= 3; dx++) {
                int nearColumn = column + dx;
                if (nearColumn < 0 || nearColumn >= WIDTH) {
                    continue;
                }
                if (GROUND[nearRow * WIDTH + nearColumn] == 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * How far the shelf reach is looked for, in blocks: the sea's own depths stand past it, so this is the width
     * of the shallows a coast is given rather than a distance anything else is measured at.
     */
    static final int COAST_REACH = 176;

    /**
     * How far a column of the drawn sea stands from the drawing's nearest land, in blocks: nothing where the
     * column is land itself, and {@link #COAST_REACH} where there is no land within that reach.
     * <p>
     * The drawing paints the sea at zero and says nothing at all about its bed, so a coast read off the raster
     * alone is a wall: the water stands over the sand and twenty-five deep over the ground beside it, because
     * there is no drawn ground under the sea to shoal toward. This is the measure the generator's shelf is graded
     * on. It is read outward along eight rays a pixel at a time - eight-block steps, so a coast is found within a
     * pixel of where the raster puts it - and answered as the distance from the block to that pixel's own edge,
     * which is the line the drawing calls the shore.
     */
    static int coastDistance(int blockX, int blockZ) {
        if (GROUND.length == 0) {
            return COAST_REACH;
        }
        int column = Math.floorDiv(blockX - WEST, BLOCKS);
        int row = Math.floorDiv(blockZ - NORTH, BLOCKS);
        if (column < 0 || column >= WIDTH || row < 0 || row >= HEIGHT) {
            return COAST_REACH;
        }
        int reach = COAST_REACH / BLOCKS;
        for (int r = 1; r <= reach; r++) {
            int nearest = Integer.MAX_VALUE;
            for (int ray = 0; ray < RAY_X.length; ray++) {
                int nearColumn = column + RAY_X[ray] * r;
                int nearRow = row + RAY_Z[ray] * r;
                if (nearColumn < 0 || nearColumn >= WIDTH || nearRow < 0 || nearRow >= HEIGHT) {
                    continue;
                }
                if (GROUND[nearRow * WIDTH + nearColumn] == 0) {
                    continue;
                }
                double outX = blockX - (WEST + nearColumn * BLOCKS + BLOCKS / 2.0D);
                double outZ = blockZ - (NORTH + nearRow * BLOCKS + BLOCKS / 2.0D);
                nearest = Math.min(nearest,
                        (int) Math.max(0.0D, Math.round(Math.hypot(outX, outZ) - BLOCKS / 2.0D)));
            }
            if (nearest != Integer.MAX_VALUE) {
                return nearest;
            }
        }
        return COAST_REACH;
    }

    /** The eight directions the coast is looked for along, as pixel steps. */
    private static final int[] RAY_X = {1, -1, 0, 0, 1, 1, -1, -1};
    private static final int[] RAY_Z = {0, 0, 1, -1, 1, -1, 1, -1};

    static int maskWidth() {
        return WIDTH;
    }

    static int maskHeight() {
        return HEIGHT;
    }

    static int maskWest() {
        return WEST;
    }

    static int maskNorth() {
        return NORTH;
    }

    static int maskBlocks() {
        return BLOCKS;
    }

    /**
     * How much of a column the lake sheet covers, from 0 at the fen to 1 well inside it, read between cells.
     * <p>
     * The value ramps across the mask's own edge, which is the only measure of "how far into the lake" the
     * game has without a distance field: used to grade the bed, it turns the sheet's edge into a slope.
     */
    static double lakeCoverage(int blockX, int blockZ) {
        return cover(LAKES, blockX, blockZ) * wetness(blockX, blockZ);
    }

    /** Whether the lake mask covers a column. */
    static boolean lake(int blockX, int blockZ) {
        return cover(LAKES, blockX, blockZ) * wetness(blockX, blockZ) >= WATER;
    }

    /**
     * The heightmap at a block column, interpolated between its pixels, or {@link #NO_GROUND} at sea.
     * <p>
     * The map is read at eight blocks to the pixel, so a value taken nearest steps the ground a pixel at a
     * time and makes terraces with an eight-block tread. Interpolating between two pixels removes the tread
     * but makes every pixel a flat facet: the ground's contours run straight through a pixel and turn at its
     * edge, and a drawn hill comes out squared off at eight blocks. A Catmull-Rom spline across four pixels
     * takes each one's slope from its neighbours instead, so the facets join without a crease.
     */
    static int ground(int blockX, int blockZ) {
        if (GROUND.length == 0) {
            return NO_GROUND;
        }
        double across = (blockX - WEST) / (double) BLOCKS;
        double along = (blockZ - NORTH) / (double) BLOCKS;
        if (across < 0.0D || along < 0.0D || across > WIDTH - 1 || along > HEIGHT - 1) {
            return NO_GROUND;
        }
        int west = (int) Math.floor(across);
        int north = (int) Math.floor(along);
        double shareX = across - west;
        double shareZ = along - north;

        int x0 = Math.max(0, west - 1);
        int x1 = west;
        int x2 = Math.min(WIDTH - 1, west + 1);
        int x3 = Math.min(WIDTH - 1, west + 2);
        int z0 = Math.max(0, north - 1);
        int z1 = north;
        int z2 = Math.min(HEIGHT - 1, north + 1);
        int z3 = Math.min(HEIGHT - 1, north + 2);

        double north2 = spline(z0, x0, x1, x2, x3, shareX);
        double north1 = spline(z1, x0, x1, x2, x3, shareX);
        double south1 = spline(z2, x0, x1, x2, x3, shareX);
        double south2 = spline(z3, x0, x1, x2, x3, shareX);
        double raw = spline(north2, north1, south1, south2, shareZ);

        // A spline overshoots a ridge and undershoots a coast. The drawn ground is what it is, so the answer
        // is held between the four pixels the column actually stands between.
        double low = Math.min(Math.min(at(z1, x1), at(z1, x2)), Math.min(at(z2, x1), at(z2, x2)));
        double high = Math.max(Math.max(at(z1, x1), at(z1, x2)), Math.max(at(z2, x1), at(z2, x2)));
        raw = Math.min(high, Math.max(low, raw));
        return raw <= 0.5D ? NO_GROUND : (int) Math.round(raw);
    }

    /** One pixel of the height raster. */
    private static double at(int row, int column) {
        return GROUND[row * WIDTH + column];
    }

    /** A pixel row's worth of the raster, splined across the four pixels astride the column. */
    private static double spline(int row, int x0, int x1, int x2, int x3, double t) {
        return spline(at(row, x0), at(row, x1), at(row, x2), at(row, x3), t);
    }

    /** Catmull-Rom through four values: the curve from v1 to v2, with v0 and v3 setting their slopes. */
    private static double spline(double v0, double v1, double v2, double v3, double t) {
        return v1 + 0.5D * t * (v2 - v0)
                + t * t * (2.0D * v0 - 5.0D * v1 + 4.0D * v2 - v3)
                + 0.5D * t * t * t * (3.0D * (v1 - v2) + v3 - v0);
    }

    private static char[] ground(String name) {
        BufferedImage image = read(name);
        if (image == null) {
            return new char[0];
        }
        char[] raster = new char[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                raster[y * WIDTH + x] = (char) image.getRaster().getSample(x, y, 0);
            }
        }
        return raster;
    }

    /**
     * How much of the cell under a column the mask marks, read between the cells round it.
     * <p>
     * A cell's share stands at its middle, so a bank falls between two cells instead of snapping onto
     * one: read nearest, every edge is a step of eight blocks, and a river running obliquely - which is
     * most of them - is a staircase rather than a river.
     */
    private static double cover(byte[] mask, int blockX, int blockZ) {
        if (mask.length == 0) {
            return 0.0D;
        }
        double across = (blockX - WEST) / (double) BLOCKS - 0.5D;
        double along = (blockZ - NORTH) / (double) BLOCKS - 0.5D;
        if (across < -0.5D || along < -0.5D || across > WIDTH - 0.5D || along > HEIGHT - 0.5D) {
            return 0.0D;
        }
        int west = (int) Math.floor(Math.max(0.0D, across));
        int north = (int) Math.floor(Math.max(0.0D, along));
        int east = Math.min(WIDTH - 1, west + 1);
        int south = Math.min(HEIGHT - 1, north + 1);
        double shareX = Math.min(1.0D, Math.max(0.0D, across - west));
        double shareZ = Math.min(1.0D, Math.max(0.0D, along - north));
        double north1 = share(mask, north, west, east, shareX);
        double south1 = share(mask, south, west, east, shareX);
        return (north1 * (1.0D - shareZ) + south1 * shareZ) / 255.0D;
    }

    private static double share(byte[] mask, int row, int west, int east, double shareX) {
        return (mask[row * WIDTH + west] & 0xFF) * (1.0D - shareX) + (mask[row * WIDTH + east] & 0xFF) * shareX;
    }

    private static double peak(byte[] mask) {
        int brightest = 0;
        for (byte value : mask) {
            brightest = Math.max(brightest, value & 0xFF);
        }
        return brightest / 255.0D;
    }

    private static byte[] coverage(String name) {
        BufferedImage image = read(name);
        if (image == null) {
            return new byte[0];
        }
        byte[] mask = new byte[WIDTH * HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                mask[y * WIDTH + x] = (byte) (image.getRGB(x, y) & 0xFF);
            }
        }
        return mask;
    }

    /** A mask baked over its own window at its own blocks-to-the-pixel. */
    private static boolean[] fine(String name, int wide, int deep) {
        boolean[] mask = new boolean[wide * deep];
        BufferedImage image = read(name);
        if (image == null || image.getWidth() != wide || image.getHeight() != deep) {
            return mask;
        }
        for (int y = 0; y < deep; y++) {
            for (int x = 0; x < wide; x++) {
                mask[y * wide + x] = (image.getRGB(x, y) & 0xFF) > 100;
            }
        }
        return mask;
    }

    /**
     * Whether one of the fine bakes marks a column as water. False outside the window and false where the bake left
     * the column dry, so a caller can go on to the coarse cell without having to ask where the window ends.
     */
    private static boolean fineWater(int blockX, int blockZ, int west, int north, int wide, int deep, int blocks,
                                     boolean[] mask) {
        int column = Math.floorDiv(blockX - west, blocks);
        int row = Math.floorDiv(blockZ - north, blocks);
        return column >= 0 && column < wide && row >= 0 && row < deep && mask[row * wide + column];
    }

    private static BufferedImage read(String name) {
        try (InputStream in = ArdaMasks.class.getResourceAsStream("/assets/tolkienmobs/arda/" + name)) {
            return in == null ? null : ImageIO.read(in);
        } catch (IOException | RuntimeException failed) {
            return null;
        }
    }
}
