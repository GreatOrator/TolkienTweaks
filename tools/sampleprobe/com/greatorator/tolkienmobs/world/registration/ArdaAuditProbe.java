package com.greatorator.tolkienmobs.world.registration;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Arda's drawing read against itself, off the game: see tools/sampleprobe.gradle.
 *
 * <p>Every cell is read at a grid of points across its own 512 blocks - sixteen at the default step of 128 - and
 * given its lowest, mean and highest drawn ground and the share of that ground standing at or over {@value #ROCK}
 * blocks. Two readings come out of it, and they are the two ways a fill has been found wrong:
 *
 * <ul>
 *   <li><b>a vale or wood cell standing above the mountain cell it borders.</b> A crest painted one cell wide of
 *   its range leaves the highest ground of a corridor in the country beside the range. The test is comparative on
 *   purpose: the drawing is broadly high across the south, so an absolute height says little, while a vale standing
 *   above the mountain beside it is the range's rock in the wrong hands. Clear means at least {@value #CLEAR_GRANT}
 *   blocks above that neighbour with three quarters of the cell over the rock line.</li>
 *   <li><b>a mountain cell drawn on low ground.</b> The mirror of it: the range's own cells sitting on ground no
 *   mountain would own, which is a mountain biome on a hill a player can walk over. Clear means most of the cell
 *   under the rock line and a mean below the height the country itself claims.</li>
 * </ul>
 *
 * <p>The thresholds are the constants below, and they are the ones the audit of the five ranges used; change them
 * here rather than in a throwaway script. Unwarped on purpose - a world moves the lookup by up to
 * {@link ArdaMap#CELL} either way with its own noise - so this is the drawing underneath that, which is the thing
 * a fill changes.
 *
 * <pre>ArdaAuditProbe [step] [rowFrom rowTo columnFrom columnTo]</pre>
 *
 * <p>{@code step} is how far apart the samples stand inside a cell - 64, 128 or 256 blocks, and it must divide the
 * cell. No window reads the whole drawing.
 */
public final class ArdaAuditProbe {
    /** A block at or over this is rock: the line the audit counts a cell's ground by. */
    private static final int ROCK = 200;
    /** How far above the mountain beside it a vale or wood cell must stand to be called clear. */
    private static final int CLEAR_GRANT = 15;
    /** How much of such a cell must be over the rock line for it to be clear, in per cent. */
    private static final int CLEAR_ROCK = 75;
    /** How far below the mountain beside it a cell is still near enough to be worth printing. */
    private static final int NEAR_GRANT = -30;
    /** How much of a cell must be over the rock line before it is read against the mountains at all. */
    private static final int NEAR_ROCK = 60;
    /** How little of a mountain cell may be over the rock line for it to count as drawn on low ground. */
    private static final int LOW_ROCK = 40;
    /** How far under the height its country claims a mountain cell must stand to be worth reporting, in blocks. */
    private static final int LOW_MARGIN = 10;

    /** The countries that are a range rather than the ground around one. */
    private static final Set<ArdaMap.Country> MOUNTAINS = EnumSet.of(ArdaMap.Country.HITHAEGLIR,
            ArdaMap.Country.GUNDABAD, ArdaMap.Country.WHITE_MOUNTAINS, ArdaMap.Country.ASH_MOUNTAINS,
            ArdaMap.Country.BLUE_MOUNTAINS, ArdaMap.Country.ERED_MITHRIN, ArdaMap.Country.IRON_HILLS);

    private ArdaAuditProbe() {
    }

    public static void main(String[] args) {
        int step = args.length > 0 ? Integer.parseInt(args[0]) : 128;
        if (step < 32 || ArdaMap.CELL % step != 0) {
            System.out.printf("ardaAudit: step must divide the drawing's %d-block cell, so 32, 64, 128 or 256%n",
                    ArdaMap.CELL);
            System.exit(2);
            return;
        }
        int rowFrom = args.length > 4 ? Integer.parseInt(args[1]) : 0;
        int rowTo = args.length > 4 ? Integer.parseInt(args[2]) : ArdaMap.ROWS - 1;
        int columnFrom = args.length > 4 ? Integer.parseInt(args[3]) : 0;
        int columnTo = args.length > 4 ? Integer.parseInt(args[4]) : ArdaMap.COLUMNS - 1;

        int readings = ArdaMap.CELL / step;
        System.out.printf("ardaAudit - Arda's drawing read against itself, %d blocks apart inside each %d-block"
                + " cell (%d readings a cell), unwarped.%n", step, ArdaMap.CELL, readings * readings);
        System.out.printf("Rock is a block at or over %d. A vale or wood cell is clear when it stands %d blocks"
                + " above the mountain it borders and %d per cent of it is rock; a mountain cell is low when under"
                + " %d per cent of it is rock and its mean is %d or more blocks under the height its own country"
                + " claims.%n%n", ROCK, CLEAR_GRANT, CLEAR_ROCK, LOW_ROCK, LOW_MARGIN);

        Cell[][] cells = read(step, rowFrom, rowTo, columnFrom, columnTo);
        int[] crests = crests(cells);
        int low = lows(cells);
        int counted = count(cells);

        System.out.printf("%nardaAudit: %d cells read.%n  clear vale or wood cells: %d%n  near enough to read:"
                + " %d%n  mountain cells on low ground: %d%n", counted, crests[0], crests[1], low);
        if (crests[0] == 0 && low == 0) {
            System.out.println("ardaAudit: clean - no cell stands above the mountain beside it and every mountain"
                    + " cell is drawn at or above its own rock.");
        } else {
            System.out.println("ardaAudit: those are the drawing as it stands - a cell that has appeared here since"
                    + " the last read is the one to look at.");
        }
    }

    /** Every cell of the window, read at the points inside it. */
    private static Cell[][] read(int step, int rowFrom, int rowTo, int columnFrom, int columnTo) {
        Cell[][] cells = new Cell[ArdaMap.ROWS][ArdaMap.COLUMNS];
        int readings = ArdaMap.CELL / step;
        for (int row = Math.max(0, rowFrom); row <= Math.min(ArdaMap.ROWS - 1, rowTo); row++) {
            for (int column = Math.max(0, columnFrom); column <= Math.min(ArdaMap.COLUMNS - 1, columnTo); column++) {
                Cell cell = new Cell(row, column);
                for (int across = 0; across < readings; across++) {
                    for (int along = 0; along < readings; along++) {
                        cell.add(ArdaMap.sample(blockX(column) + step / 2 + across * step,
                                blockZ(row) + step / 2 + along * step));
                    }
                }
                cells[row][column] = cell;
            }
        }
        return cells;
    }

    /** Vale and wood cells standing above the mountain beside them, clear first; returns the clear and near counts. */
    private static int[] crests(Cell[][] cells) {
        List<Finding> clear = new ArrayList<>();
        List<Finding> near = new ArrayList<>();
        for (Cell here : cellsOf(cells)) {
            ArdaMap.Country mine = here.country();
            if (mine == null || MOUNTAINS.contains(mine) || !mine.land() || here.rock() < NEAR_ROCK) {
                continue;
            }
            for (int[] side : SIDES) {
                Cell there = at(cells, here.row + side[0], here.column + side[1]);
                if (there == null) {
                    continue;
                }
                ArdaMap.Country theirs = there.country();
                if (theirs == null || !MOUNTAINS.contains(theirs)) {
                    continue;
                }
                int grant = here.mean() - there.mean();
                if (grant < NEAR_GRANT) {
                    continue;
                }
                String line = String.format("  %-9s %-16s mean %4d  rock %3d%%  beside %-16s %-9s mean %4d"
                        + "  grant %+4d", here.where(), mine, here.mean(), here.rock(), theirs, there.where(),
                        there.mean(), grant);
                if (grant >= CLEAR_GRANT && here.rock() >= CLEAR_ROCK) {
                    clear.add(new Finding(grant, line));
                } else {
                    near.add(new Finding(grant, line));
                }
            }
        }
        clear.sort(Comparator.comparingInt(Finding::grant).reversed());
        near.sort(Comparator.comparingInt(Finding::grant).reversed());

        System.out.printf("a vale or wood cell standing above the mountain cell it borders - %d clear, %d near"
                + " enough to read:%n", clear.size(), near.size());
        if (clear.isEmpty()) {
            System.out.println("  none clear - no vale or wood cell stands above the mountain beside it");
        } else {
            System.out.println("clear:");
            for (Finding finding : clear) {
                System.out.println(finding.line());
            }
        }
        if (!near.isEmpty()) {
            System.out.println("near enough to read, under the clear line:");
            for (Finding finding : near) {
                System.out.println(finding.line());
            }
        }
        return new int[]{clear.size(), near.size()};
    }

    /** Mountain cells drawn under the rock their own country claims, worst first; returns how many. */
    private static int lows(Cell[][] cells) {
        List<Finding> lows = new ArrayList<>();
        Map<ArdaMap.Country, Integer> byCountry = new EnumMap<>(ArdaMap.Country.class);
        for (Cell here : cellsOf(cells)) {
            ArdaMap.Country mine = here.country();
            if (mine == null || !MOUNTAINS.contains(mine) || here.rock() >= LOW_ROCK
                    || here.mean() >= mine.height() - LOW_MARGIN) {
                continue;
            }
            byCountry.merge(mine, 1, Integer::sum);
            String line = String.format("  %-9s %-16s mean %4d  min %4d  max %4d  rock %3d%%  its country says %4d"
                    + "  short by %d", here.where(), mine, here.mean(), here.min(), here.max(), here.rock(),
                    mine.height(), mine.height() - here.mean());
            lows.add(new Finding(here.mean() - mine.height(), line));
        }
        lows.sort(Comparator.comparingInt(Finding::grant));

        System.out.printf("%nmountain cells drawn on low ground - %d, against the height their own country"
                + " claims:%n", lows.size());
        if (lows.isEmpty()) {
            System.out.println("  none - every mountain cell is drawn at or above the height of its own country");
        } else {
            List<Map.Entry<ArdaMap.Country, Integer>> counted = new ArrayList<>(byCountry.entrySet());
            counted.sort(Comparator.comparingInt((Map.Entry<ArdaMap.Country, Integer> entry) -> entry.getValue())
                    .reversed());
            StringBuilder tally = new StringBuilder("  by country: ");
            boolean first = true;
            for (Map.Entry<ArdaMap.Country, Integer> entry : counted) {
                if (!first) {
                    tally.append(", ");
                }
                tally.append(entry.getKey()).append(' ').append(entry.getValue());
                first = false;
            }
            System.out.println(tally);
        }
        for (Finding finding : lows) {
            System.out.println(finding.line());
        }
        return lows.size();
    }

    /** A cell's four sides, as row and column offsets. */
    private static final int[][] SIDES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    /** Every cell of the window that was read. */
    private static List<Cell> cellsOf(Cell[][] cells) {
        List<Cell> read = new ArrayList<>();
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                if (cell != null) {
                    read.add(cell);
                }
            }
        }
        return read;
    }

    private static Cell at(Cell[][] cells, int row, int column) {
        if (row < 0 || row >= ArdaMap.ROWS || column < 0 || column >= ArdaMap.COLUMNS) {
            return null;
        }
        return cells[row][column];
    }

    private static int count(Cell[][] cells) {
        return cellsOf(cells).size();
    }

    /** A cell's first block on x, as the drawing counts it: the Shire's cell starts at block -512. */
    private static int blockX(int column) {
        return (column - 10) * ArdaMap.CELL;
    }

    /** A cell's first block on z, as the drawing counts it: the Shire's cell starts at block -1024. */
    private static int blockZ(int row) {
        return (row - 20) * ArdaMap.CELL;
    }

    /** What one cell's readings came to. */
    private static final class Cell {
        private final int row;
        private final int column;
        private final Map<ArdaMap.Country, Integer> tally = new EnumMap<>(ArdaMap.Country.class);
        private int samples;
        private int sum;
        private int min = Integer.MAX_VALUE;
        private int max = Integer.MIN_VALUE;
        private int over;

        private Cell(int row, int column) {
            this.row = row;
            this.column = column;
        }

        private void add(ArdaMap.Sample sample) {
            this.tally.merge(sample.country(), 1, Integer::sum);
            int height = sample.height();
            this.sum += height;
            this.min = Math.min(this.min, height);
            this.max = Math.max(this.max, height);
            if (height >= ROCK) {
                this.over++;
            }
            this.samples++;
        }

        /** The country most of the cell's readings agree on, which is the country the cell is painted. */
        private ArdaMap.Country country() {
            ArdaMap.Country most = null;
            int best = -1;
            for (Map.Entry<ArdaMap.Country, Integer> entry : this.tally.entrySet()) {
                if (entry.getValue() > best) {
                    best = entry.getValue();
                    most = entry.getKey();
                }
            }
            return most;
        }

        private int mean() {
            return (int) Math.round(this.sum / (double) this.samples);
        }

        /** The share of the cell standing at or over the rock line, in per cent. */
        private int rock() {
            return this.over * 100 / this.samples;
        }

        private int min() {
            return this.min;
        }

        private int max() {
            return this.max;
        }

        private String where() {
            return String.format("(%d, %d)", this.row, this.column);
        }
    }

    /** One line of the report, with the number it is sorted by. */
    private record Finding(int grant, String line) {
    }
}
