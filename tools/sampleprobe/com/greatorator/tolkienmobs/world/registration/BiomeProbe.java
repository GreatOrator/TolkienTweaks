package com.greatorator.tolkienmobs.world.registration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Prints Arda's biomes as the drawing paints them, off the game: see tools/sampleprobe.gradle.
 * <p>
 * The first table is the grid of cells, each read at its own middle, so it is the painting as {@code draw()} lays
 * it. The second is what a column of the world actually reads as: every cell is read at sixteen points across its
 * own 512 blocks, and the cells whose sixteen do not agree are listed with their tally - that is where a country
 * is not where the painting says it is, which is what a patch, a sea, or a pass laid over a cell looks like.
 * <p>
 * Unwarped on purpose. A world moves the lookup by up to {@link ArdaMap#CELL} either way with its own noise, so a
 * border the drawing puts in one place stands up to two hundred blocks off it in a world; this is the drawing
 * underneath that, which is the thing to tighten.
 *
 * <pre>BiomeProbe [rowFrom rowTo columnFrom columnTo]</pre>
 */
public final class BiomeProbe {
    /** How many points a cell is read at, across each axis, at even spacing. */
    private static final int READINGS = 4;

    private BiomeProbe() {
    }

    public static void main(String[] args) {
        int rowFrom = args.length > 0 ? Integer.parseInt(args[0]) : 0;
        int columnFrom = args.length > 2 ? Integer.parseInt(args[2]) : 0;
        int rowTo = args.length > 1 ? Integer.parseInt(args[1]) : ArdaMap.ROWS - 1;
        int columnTo = args.length > 3 ? Integer.parseInt(args[3]) : ArdaMap.COLUMNS - 1;

        grid(rowFrom, rowTo, columnFrom, columnTo);
        spans();
        wander(rowFrom, rowTo, columnFrom, columnTo);
    }

    /** One code per cell, the cell read at its middle. */
    private static void grid(int rowFrom, int rowTo, int columnFrom, int columnTo) {
        System.out.printf("Arda's cells, row by row, each read at its own middle (%d blocks a cell, the Shire's"
                + " middle at 0, 0)%n", ArdaMap.CELL);
        StringBuilder ruler = new StringBuilder("     ");
        StringBuilder tens = new StringBuilder("     ");
        for (int column = columnFrom; column <= columnTo; column++) {
            tens.append(column / 10 % 10);
            ruler.append(column % 10);
        }
        System.out.println(tens);
        System.out.println(ruler);
        for (int row = rowFrom; row <= rowTo; row++) {
            StringBuilder line = new StringBuilder(String.format("%3d  ", row));
            for (int column = columnFrom; column <= columnTo; column++) {
                line.append(code(center(column, row))).append(' ');
            }
            System.out.println(line);
        }
        System.out.printf("%nthe same window as drawn heights, read at the same middles - a mountain biome on"
                + " ground drawn low, or grass on ground drawn high, is a country in the wrong place:%n");
        System.out.println(tens);
        System.out.println(ruler);
        for (int row = rowFrom; row <= rowTo; row++) {
            StringBuilder line = new StringBuilder(String.format("%3d  ", row));
            for (int column = columnFrom; column <= columnTo; column++) {
                line.append(String.format("%4d", ArdaMap.sample(blockX(column) + ArdaMap.CELL / 2,
                        blockZ(row) + ArdaMap.CELL / 2).height()));
            }
            System.out.println(line);
        }
        StringBuilder legend = new StringBuilder("codes: ");
        for (ArdaMap.Country country : ArdaMap.Country.values()) {
            legend.append(code(country)).append(' ').append(country.name().charAt(0))
                    .append(country.name().substring(1, 2).toLowerCase()).append("  ");
        }
        System.out.println(legend);
    }

    /** How many cells and how wide a corridor each country is drawn as. */
    private static void spans() {
        Map<ArdaMap.Country, int[]> spans = new EnumMap<>(ArdaMap.Country.class);
        for (int row = 0; row < ArdaMap.ROWS; row++) {
            for (int column = 0; column < ArdaMap.COLUMNS; column++) {
                ArdaMap.Country country = center(column, row);
                int[] span = spans.get(country);
                if (span == null) {
                    span = new int[]{0, column, row, column, row};
                    spans.put(country, span);
                }
                span[0]++;
                span[1] = Math.min(span[1], column);
                span[2] = Math.min(span[2], row);
                span[3] = Math.max(span[3], column);
                span[4] = Math.max(span[4], row);
            }
        }
        System.out.printf("%ncountry                      cells  columns  rows   width x depth (blocks)%n");
        for (Map.Entry<ArdaMap.Country, int[]> entry : spans.entrySet()) {
            int[] span = entry.getValue();
            System.out.printf("%-28s %5d  %3d..%-3d %3d..%-3d %5d x %d%n", entry.getKey(), span[0], span[1], span[3],
                    span[2], span[4], (span[3] - span[1] + 1) * ArdaMap.CELL, (span[4] - span[2] + 1) * ArdaMap.CELL);
        }
    }

    /** The cells whose own blocks do not all read as the country the cell is painted: where the overlaps are. */
    private static void wander(int rowFrom, int rowTo, int columnFrom, int columnTo) {
        List<String> mixed = new ArrayList<>();
        for (int row = rowFrom; row <= rowTo; row++) {
            for (int column = columnFrom; column <= columnTo; column++) {
                Map<ArdaMap.Country, Integer> tally = new LinkedHashMap<>();
                int readings = 0;
                for (int across = 0; across < READINGS; across++) {
                    for (int along = 0; along < READINGS; along++) {
                        int x = blockX(column) + across * (ArdaMap.CELL / READINGS);
                        int z = blockZ(row) + along * (ArdaMap.CELL / READINGS);
                        tally.merge(ArdaMap.sample(x, z).country(), 1, Integer::sum);
                        readings++;
                    }
                }
                if (tally.size() == 1) {
                    continue;
                }
                StringBuilder line = new StringBuilder(String.format("row %2d column %2d  ", row, column));
                boolean first = true;
                for (Map.Entry<ArdaMap.Country, Integer> entry : tally.entrySet()) {
                    line.append(first ? "" : ", ").append(entry.getKey()).append(' ')
                            .append(entry.getValue() * 100 / readings).append('%');
                    first = false;
                }
                mixed.add(line.toString());
            }
        }
        System.out.printf("%ncells whose own blocks are not all one country" + " (%d of the window's %d):%n",
                mixed.size(), Math.max(0, rowTo - rowFrom + 1) * Math.max(0, columnTo - columnFrom + 1));
        if (mixed.isEmpty()) {
            System.out.println("  none - every cell reads its own country from edge to edge");
        }
        for (String line : mixed) {
            System.out.println("  " + line);
        }
    }

    /** The country at a cell's middle block. */
    private static ArdaMap.Country center(int column, int row) {
        return ArdaMap.sample(blockX(column) + ArdaMap.CELL / 2, blockZ(row) + ArdaMap.CELL / 2).country();
    }

    /** A cell's first block on x, as the drawing counts it: the Shire's cell starts at block -512. */
    private static int blockX(int column) {
        return (column - 10) * ArdaMap.CELL;
    }

    /** A cell's first block on z, as the drawing counts it: the Shire's cell starts at block -1024. */
    private static int blockZ(int row) {
        return (row - 20) * ArdaMap.CELL;
    }

    /** Three letters, enough to tell every country of the drawing apart. */
    private static String code(ArdaMap.Country country) {
        String name = country.name();
        if (name.equals("HITHAEGLIR")) {
            return "HIT";
        }
        if (name.equals("WHITE_MOUNTAINS")) {
            return "WMT";
        }
        if (name.equals("BLUE_MOUNTAINS")) {
            return "BLU";
        }
        if (name.equals("ASH_MOUNTAINS")) {
            return "ASH";
        }
        String[] parts = name.split("_");
        StringBuilder code = new StringBuilder(parts[0].substring(0, Math.min(3, parts[0].length())));
        for (int index = 1; index < parts.length && code.length() < 3; index++) {
            code.append(parts[index].charAt(0));
        }
        while (code.length() < 3) {
            code.append(code.charAt(1));
        }
        return code.toString();
    }
}
