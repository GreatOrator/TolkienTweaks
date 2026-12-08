package com.greatorator.tolkienmobs.faction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Checks that a turned plan row lands exactly in the box the plan names, off the game.
 * <p>
 * The pass lays a row by computing an origin for the row's quarter turn and handing that origin to the template as
 * both its corner and its pivot ({@link BuckleburyPlots} {@code lay}). Whether a turned tile really fills the plan's
 * box is a question about vanilla's rotation and nothing else, so this asks vanilla: {@link StructureTemplate#transform}
 * is run over every cell of the template, the way vanilla transforms it, and the footprint that comes out is compared
 * with the plan's own box.
 * <p>
 * What this does not model is the ground: it says where a row's blocks would be asked to go, not that the world
 * agrees to put them there.
 */
public final class RotateProbe {
    private static final BlockPos PIN = new BlockPos(1300, 90, -3620);
    private static final Path PLAN = Path.of("src/main/resources/data/tolkienmobs/structure/bucklebury/bucklebury.plots");
    private static final Path FOLDER = Path.of("src/main/resources/data/tolkienmobs/structure/bucklebury");

    private RotateProbe() {
    }

    public static void main(String[] args) throws IOException {
        Map<String, int[]> byKind = new LinkedHashMap<>();
        List<String> failures = new ArrayList<>();
        int checked = 0;
        int turnedRows = 0;
        for (String[] row : readPlan()) {
            String name = row[0];
            if (name.equals("site")) continue;
            int dx = Integer.parseInt(row[1]);
            int dy = Integer.parseInt(row[2]);
            int dz = Integer.parseInt(row[3]);
            Vec3i size = size(name);
            if (size == null) {
                failures.add(name + " at " + dx + ", " + dz + ": no template to measure");
                continue;
            }
            Rotation turn = turn(Integer.parseInt(row[4]));
            boolean turned = turn == Rotation.CLOCKWISE_90 || turn == Rotation.COUNTERCLOCKWISE_90;
            if (turned) turnedRows++;
            int wide = turned ? size.getZ() : size.getX();
            int deep = turned ? size.getX() : size.getZ();
            BlockPos at = PIN.offset(dx, dy, dz);
            BlockPos origin = origin(size, at, turn);

            // Vanilla turns the absolute cell - the origin plus the template's own position - about the pivot, and the
            // pass gives it the origin as both corner and pivot.
            int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
            int outside = 0, offInY = 0;
            String stray = "";
            for (int x = 0; x < size.getX(); x++) {
                for (int y = 0; y < size.getY(); y++) {
                    for (int z = 0; z < size.getZ(); z++) {
                        BlockPos placed = StructureTemplate.transform(origin.offset(x, y, z), Mirror.NONE, turn, origin);
                        minX = Math.min(minX, placed.getX());
                        minZ = Math.min(minZ, placed.getZ());
                        maxX = Math.max(maxX, placed.getX());
                        maxZ = Math.max(maxZ, placed.getZ());
                        if (placed.getX() < at.getX() || placed.getX() >= at.getX() + wide
                                || placed.getZ() < at.getZ() || placed.getZ() >= at.getZ() + deep) {
                            if (outside++ == 0) stray = " first " + placed.toShortString();
                        }
                        if (placed.getY() != at.getY() + y) offInY++;
                    }
                }
            }
            checked++;
            int[] kind = byKind.computeIfAbsent(kindOf(name), k -> new int[4]);
            kind[0]++;
            boolean inBox = outside == 0 && offInY == 0 && minX == at.getX() && minZ == at.getZ()
                    && maxX == at.getX() + wide - 1 && maxZ == at.getZ() + deep - 1;
            if (inBox) {
                kind[1]++;
            } else {
                kind[2]++;
                failures.add(String.format("%s turn %d at %d, %d: fills x %d..%d by z %d..%d, plan says x %d..%d by z %d..%d, %d cell(s) outside,%d off in y%s",
                        name, degrees(turn), at.getX(), at.getZ(), minX, maxX, minZ, maxZ,
                        at.getX(), at.getX() + wide - 1, at.getZ(), at.getZ() + deep - 1, outside, offInY, stray));
            }
        }

        System.out.println("=== does a row land in the plan's box, by vanilla's own rotation");
        for (Map.Entry<String, int[]> e : byKind.entrySet()) {
            int[] k = e.getValue();
            System.out.printf("  %-7s %3d rows: %3d exactly in their box, %3d not%n", e.getKey(), k[0], k[1], k[2]);
        }
        System.out.printf("  %d rows checked, %d of them turned%n", checked, turnedRows);

        System.out.println("=== road_5 laid four ways from one corner, cell by cell");
        Vec3i size = size("road_5");
        BlockPos at = new BlockPos(1300, 90, -3620);
        for (int degrees : new int[]{0, 90, 180, 270}) {
            Rotation turn = turn(degrees);
            boolean turned = turn == Rotation.CLOCKWISE_90 || turn == Rotation.COUNTERCLOCKWISE_90;
            BlockPos origin = origin(size, at, turn);
            BlockPos first = StructureTemplate.transform(origin, Mirror.NONE, turn, origin);
            BlockPos last = StructureTemplate.transform(origin.offset(size.getX() - 1, 0, size.getZ() - 1),
                    Mirror.NONE, turn, origin);
            System.out.printf("  turn %3d: origin %s, cell (0,0) -> %s, cell (%d,0,%d) -> %s, so x %d..%d by z %d..%d"
                            + " (the plan's box: x %d..%d by z %d..%d)%n",
                    degrees, origin.toShortString(), first.toShortString(), size.getX() - 1, size.getZ() - 1,
                    last.toShortString(), Math.min(first.getX(), last.getX()), Math.max(first.getX(), last.getX()),
                    Math.min(first.getZ(), last.getZ()), Math.max(first.getZ(), last.getZ()),
                    at.getX(), at.getX() + (turned ? size.getZ() : size.getX()) - 1,
                    at.getZ(), at.getZ() + (turned ? size.getX() : size.getZ()) - 1);
        }

        System.out.println("=== failures");
        if (failures.isEmpty()) {
            System.out.println("  none");
        } else {
            failures.stream().limit(12).forEach(f -> System.out.println("  " + f));
            if (failures.size() > 12) System.out.println("  ... " + (failures.size() - 12) + " more");
        }
    }

    /** The origin the pass lays a row at: a quarter turn reaches back past the block it is placed at. */
    private static BlockPos origin(Vec3i size, BlockPos at, Rotation turn) {
        return switch (turn) {
            case CLOCKWISE_90 -> at.offset(size.getZ() - 1, 0, 0);
            case CLOCKWISE_180 -> at.offset(size.getX() - 1, 0, size.getZ() - 1);
            case COUNTERCLOCKWISE_90 -> at.offset(0, 0, size.getX() - 1);
            default -> at;
        };
    }

    private static String kindOf(String name) {
        if (name.startsWith("road_")) return "lanes";
        if (name.startsWith("hedge_")) return "hedge";
        return "pieces";
    }

    /** A quarter turn as the plan writes it: degrees clockwise seen from above. */
    private static Rotation turn(int degrees) {
        return switch (degrees) {
            case 90 -> Rotation.CLOCKWISE_90;
            case 180 -> Rotation.CLOCKWISE_180;
            case 270 -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    private static int degrees(Rotation turn) {
        return switch (turn) {
            case CLOCKWISE_90 -> 90;
            case CLOCKWISE_180 -> 180;
            case COUNTERCLOCKWISE_90 -> 270;
            default -> 0;
        };
    }

    private static List<String[]> readPlan() throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (String line : Files.readAllLines(PLAN)) {
            String text = line.trim();
            if (text.isEmpty() || text.startsWith("#")) continue;
            String[] fields = text.split("\\s+");
            if (fields.length < 5) continue;
            rows.add(fields);
        }
        return rows;
    }

    /** The size a template's NBT writes, read straight off the file: three ints under "size". */
    private static Vec3i size(String name) {
        Path file = FOLDER.resolve(name + ".nbt");
        if (!Files.isRegularFile(file)) return null;
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(
                new java.util.zip.GZIPInputStream(Files.newInputStream(file))))) {
            int type = in.readUnsignedByte();
            in.readUTF();
            if (type != 10) return null;
            Map<String, Object> root = compound(in);
            List<?> size = (List<?>) root.get("size");
            return new Vec3i(((Number) size.get(0)).intValue(), ((Number) size.get(1)).intValue(),
                    ((Number) size.get(2)).intValue());
        } catch (IOException e) {
            return null;
        }
    }

    private static Map<String, Object> compound(DataInputStream in) throws IOException {
        Map<String, Object> map = new LinkedHashMap<>();
        while (true) {
            int type = in.readUnsignedByte();
            if (type == 0) return map;
            map.put(in.readUTF(), payload(in, type));
        }
    }

    private static Object payload(DataInputStream in, int type) throws IOException {
        switch (type) {
            case 0: return null;
            case 1: return in.readByte();
            case 2: return in.readShort();
            case 3: return in.readInt();
            case 4: return in.readLong();
            case 5: return in.readFloat();
            case 6: return in.readDouble();
            case 7: { byte[] b = new byte[in.readInt()]; in.readFully(b); return b; }
            case 8: return in.readUTF();
            case 9: {
                int elem = in.readUnsignedByte();
                int n = in.readInt();
                List<Object> list = new ArrayList<>(n);
                for (int i = 0; i < n; i++) list.add(payload(in, elem));
                return list;
            }
            case 10: return compound(in);
            case 11: { int[] r = new int[in.readInt()]; for (int i = 0; i < r.length; i++) r[i] = in.readInt(); return r; }
            case 12: { long[] r = new long[in.readInt()]; for (int i = 0; i < r.length; i++) r[i] = in.readLong(); return r; }
            default: throw new IOException("tag " + type);
        }
    }
}
