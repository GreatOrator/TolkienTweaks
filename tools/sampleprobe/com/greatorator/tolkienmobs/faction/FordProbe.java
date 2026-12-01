package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.ArdaMap;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Prints the shoal {@link FordShape} makes of a crossing, off the game: see tools/sampleprobe.gradle.
 * <p>
 * The same arithmetic a world lays blocks from - the walk, the terraces, the broken lips, the layers, the fan - read
 * off {@link ArdaMap#sample} instead of off a save, so a ford can be looked at before a world is loaded or a block is
 * raised. What it does not model is a world's own grading: the bank cut and the channel's levelling move a bed by a
 * course or two, so these are the drawing's numbers.
 *
 * <pre>FordProbe x z [z|x] [width] [depth]</pre>
 */
public final class FordProbe {
    private FordProbe() {
    }

    public static void main(String[] args) {
        int x = args.length > 0 ? Integer.parseInt(args[0]) : 1321;
        int z = args.length > 1 ? Integer.parseInt(args[1]) : -1762;
        boolean alongZ = args.length <= 2 || !args[2].equalsIgnoreCase("x");
        int width = args.length > 3 ? Integer.parseInt(args[3]) : FordShape.WIDTH;
        int depth = args.length > 4 ? Integer.parseInt(args[4]) : FordShape.DEPTH;
        FordShape.Shoal shoal = FordShape.read(x, z, alongZ, Math.max(1, width / 2), depth, drawing());
        if (shoal == null) {
            System.out.printf("no water at %d, %d in the drawing%n", x, z);
            return;
        }
        report(x, z, alongZ, width, depth, shoal);
    }

    /**
     * The drawing, read the way the generator reads it: the channel's own level and the bed under it.
     * <p>
     * A column is wet where the drawing marks it a river, not where its {@code water} is set: every column carries a
     * level - the sea's, for land - so the level alone says nothing about whether there is water to cross.
     */
    private static FordShape.Ground drawing() {
        return new FordShape.Ground() {
            @Override
            public int water(int x, int z) {
                ArdaMap.Sample sample = ArdaMap.sample(x, z);
                return sample.river() ? sample.water() : FordShape.NONE;
            }

            @Override
            public int bed(int x, int z) {
                return ArdaMap.sample(x, z).height();
            }
        };
    }

    private static void report(int x, int z, boolean alongZ, int width, int depth, FordShape.Shoal shoal) {
        String axis = alongZ ? "z" : "x";
        int middle = alongZ ? z : x;
        System.out.printf("ford at %d, %d - crossing on %s, %d wide, walk %d under the surface%n", x, z, axis, width,
                depth);
        System.out.printf("drawing: water %d in the middle column, %d columns of water (%s %d to %d), crown %d,"
                        + " sediment fan on the %s%s side%n", shoal.waterTop(), shoal.span(), axis,
                middle + shoal.low(), middle + shoal.high(), shoal.crown(),
                shoal.fanSide() > 0 ? "+" : "-", alongZ ? "x" : "z");
        System.out.printf("%d columns, %d blocks, %d of them the fan's sediment%n",
                shoal.columns().size(), shoal.blocks(), shoal.fan());
        int wide = 0;
        for (FordShape.Column column : shoal.columns()) {
            wide = Math.max(wide, Math.abs(column.d()));
        }
        section(x, z, alongZ, shoal, wide);
        profile(alongZ, shoal, wide);
        terraces(shoal);
        materials(shoal);
    }

    /** The shoal in section, down the middle column of the crossing: water, deposit, and the river's own bed. */
    private static void section(int x, int z, boolean alongZ, FordShape.Shoal shoal, int wide) {
        int cx = alongZ ? z : x;
        Map<Integer, FordShape.Column> slice = new TreeMap<>();
        int lowest = shoal.waterTop();
        for (FordShape.Column column : shoal.columns()) {
            if (column.along() != 0) {
                continue;
            }
            slice.put(column.d(), column);
            lowest = Math.min(lowest, column.bed());
        }
        System.out.printf("%ncross-section at %s %d - the middle column of the crossing, d %d to %d:",
                alongZ ? "z" : "x", cx, -wide, wide);
        System.out.println();
        for (int y = shoal.waterTop(); y >= lowest; y--) {
            StringBuilder line = new StringBuilder();
            for (int d = -wide; d <= wide; d++) {
                FordShape.Column column = slice.get(d);
                if (column == null) {
                    // A column the water does not reach: the bank, drawn where its own ground stands.
                    int ground = alongZ ? ArdaMap.sample(x + d, z).height() : ArdaMap.sample(x, z + d).height();
                    line.append(y <= ground ? ':' : ' ');
                } else if (y <= column.bed()) {
                    line.append('=');
                } else if (y <= column.top()) {
                    line.append(letter(column, y));
                } else if (y <= shoal.waterTop()) {
                    line.append('~');
                } else {
                    line.append(' ');
                }
            }
            System.out.printf("%4d |%s|%n", y, line);
        }
        StringBuilder ruler = new StringBuilder("     |");
        for (int d = -wide; d <= wide; d++) {
            ruler.append(Math.abs(d) % 5 == 0 ? (char) ('0' + Math.abs(d) % 10) : ' ');
        }
        ruler.append('|');
        System.out.println(ruler);
        System.out.println("legend: g gravel  c cobble  m mossy cobble  a andesite  s stone  t tuff  n sand  y clay"
                + "  / stair  ^ andesite stair  _ slab  ~ water  = the river's own bed  : the bank"
                + "  (capitals are the walk, the ruler marks every 5 blocks of d)");
    }

    /** One line per d: the crown it stands at, the water over it, and what its top course is made of. */
    private static void profile(boolean alongZ, FordShape.Shoal shoal, int wide) {
        Map<Integer, List<FordShape.Column>> byD = new TreeMap<>();
        for (FordShape.Column column : shoal.columns()) {
            byD.computeIfAbsent(column.d(), key -> new ArrayList<>()).add(column);
        }
        System.out.printf("%n  d %5s  %-7s %5s  %4s  %s%n", alongZ ? "x" : "z", "top", "over", "cols",
                "top course (letter:count)");
        for (int d = -wide; d <= wide; d++) {
            List<FordShape.Column> line = byD.get(d);
            if (line == null) {
                System.out.printf("%4d %5s  %-7s %5s  %4d  dry%n", d, "-", "-", "-", 0);
                continue;
            }
            FordShape.Column middle = line.get(0);
            int top = middle.top();
            int low = top;
            for (FordShape.Column column : line) {
                if (column.along() == 0) {
                    middle = column;
                }
                top = Math.max(top, column.top());
                low = Math.min(low, column.top());
            }
            Map<Character, Integer> mix = new LinkedHashMap<>();
            for (FordShape.Column column : line) {
                mix.merge(letter(column, column.top()), 1, Integer::sum);
            }
            StringBuilder counts = new StringBuilder();
            for (Map.Entry<Character, Integer> entry : mix.entrySet()) {
                counts.append(entry.getKey()).append(entry.getValue()).append(' ');
            }
            int highest = shoal.crown() - top + 1;
            int lowest = shoal.crown() - low + 1;
            System.out.printf("%4d %5d  %-7s %5s  %4d  %s%n", d, alongZ ? middle.x() : middle.z(),
                    top == low ? String.valueOf(top) : top + "-" + low,
                    highest == lowest ? String.valueOf(highest) : highest + "-" + lowest,
                    line.size(), counts.toString().trim());
        }
        System.out.println("  (a range of tops at one d is a terrace at some columns of the crossing and the fan's"
                + " thin course over a shallower bed at others)");
    }

    /** The terraces themselves: what each one stands at, how far out it reaches, and what it is made of. */
    private static void terraces(FordShape.Shoal shoal) {
        Map<Integer, List<FordShape.Column>> byStep = new TreeMap<>();
        List<FordShape.Column> fan = new ArrayList<>();
        for (FordShape.Column column : shoal.columns()) {
            if (column.sediment()) {
                fan.add(column);
            } else {
                byStep.computeIfAbsent((shoal.crown() - column.top()) / FordShape.TERRACE, key -> new ArrayList<>())
                        .add(column);
            }
        }
        System.out.printf("%nterrace  water over  |d|       columns  blocks  top course (letter:count)%n");
        for (Map.Entry<Integer, List<FordShape.Column>> entry : byStep.entrySet()) {
            List<FordShape.Column> line = entry.getValue();
            int reachLow = Integer.MAX_VALUE;
            int reachHigh = 0;
            int blocks = 0;
            boolean walk = entry.getKey() == 0;
            Map<Character, Integer> mix = new LinkedHashMap<>();
            for (FordShape.Column column : line) {
                reachLow = Math.min(reachLow, Math.abs(column.d()));
                reachHigh = Math.max(reachHigh, Math.abs(column.d()));
                blocks += column.courses();
                mix.merge(letter(column, column.top()), 1, Integer::sum);
            }
            StringBuilder counts = new StringBuilder();
            for (Map.Entry<Character, Integer> count : mix.entrySet()) {
                counts.append(count.getKey()).append(count.getValue()).append(' ');
            }
            System.out.printf("%-7s  %10d  %-8s  %7d  %6d  %s%n", walk ? "walk" : String.valueOf(entry.getKey()),
                    shoal.crown() - line.get(0).top() + 1,
                    reachLow == reachHigh ? String.valueOf(reachLow) : reachLow + ".." + reachHigh,
                    line.size(), blocks, counts.toString().trim());
        }
        if (!fan.isEmpty()) {
            Map<Character, Integer> mix = new LinkedHashMap<>();
            for (FordShape.Column column : fan) {
                mix.merge(letter(column, column.top()), 1, Integer::sum);
            }
            StringBuilder counts = new StringBuilder();
            for (Map.Entry<Character, Integer> count : mix.entrySet()) {
                counts.append(count.getKey()).append(count.getValue()).append(' ');
            }
            System.out.printf("%-7s  %10d  %-8s  %7d  %6d  %s%n", "fan", 1, "", fan.size(), fan.size(),
                    counts.toString().trim());
        }
    }

    /** What the whole shoal is made of, course by course. */
    private static void materials(FordShape.Shoal shoal) {
        Map<String, Integer> totals = new TreeMap<>();
        for (FordShape.Column column : shoal.columns()) {
            for (int y = column.bed() + 1; y <= column.top(); y++) {
                totals.merge(at(column, y).label(), 1, Integer::sum);
            }
        }
        System.out.println();
        StringBuilder line = new StringBuilder("blocks by material: ");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : totals.entrySet()) {
            line.append(first ? "" : ", ").append(entry.getKey()).append(' ').append(entry.getValue());
            first = false;
        }
        System.out.println(line);
    }

    /** The stone a course of a column stands as, the lip's broken course included. */
    private static FordShape.Stone at(FordShape.Column column, int y) {
        if (y == column.top() && column.lip() != null) {
            return FordShape.lip(column.x(), y, column.z());
        }
        return FordShape.deposit(column.x(), y, column.z(), column.top() - y + 1, column.path(),
                column.sediment());
    }

    /** One character per block, capitalised where the block is part of the walk. */
    private static char letter(FordShape.Column column, int y) {
        char letter = at(column, y).letter();
        return column.path() && !column.sediment() ? Character.toUpperCase(letter) : letter;
    }
}
