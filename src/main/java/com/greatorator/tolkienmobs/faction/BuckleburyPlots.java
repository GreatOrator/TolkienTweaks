package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.zip.CRC32;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Bucklebury's ribbon, laid from its plot table: the pieces first, then the lanes between their own doors.
 * <p>
 * The town on the east bank is a plan before it is a build. {@code tools/bucklebury_plots.py} reads every piece's own
 * file, sets it on the ground the sample puts under its plot, and writes
 * {@code data/tolkienmobs/structure/bucklebury/bucklebury.plots}: the site, and one line a piece - its name,
 * its corner and its stand as blocks from the pin at the site's north-west corner, and its quarter turns. This is the
 * pass that reads that file and puts it in a world, modelled on {@link MichelDelving}'s:
 * <ul>
 * <li>the ground, asked for a chunk at a time and taken as it comes, so the first start of a world does not generate
 * the whole ribbon in one tick;</li>
 * <li>the pieces, one a step, each at its plan corner in its plan turn - and no footprint written anywhere, because the
 * template's own size is the footprint;</li>
 * <li>Brandy Hall's knoll, filled and cut to its own floor before any row is laid, its ring eased back to the
 * country over twelve blocks - and the hall itself the plan's last row, on the floor that knoll makes;</li>
 * <li>the lanes, which are plan rows like the pieces are: the pack's own {@code road_5} and {@code road_3} tiles,
 * ten long and one course thick, set out by {@code tools/bucklebury_plots.py} - so a lane's shape is in the plan where
 * it can be read and checked, and the pass places it with the same call it places a piece with.</li>
 * </ul>
 * <p>
 * Nothing here moves a piece the plan settled: the corner, the turn and the stand are the plan's, and a piece laid twice
 * is the same piece. The lanes are the plan's too, so this neither draws nor paves one: it lays rows.
 * <p>
 * This is not yet the town's only pass. {@link Bucklebury} still raises the old cut at the old site; the order of work
 * retires that after the ribbon first generates, and the pin, the constants and this command's name go with it. So the
 * command is {@code /buckleburyplots} while both exist, and a world that notes this pass' town in {@code _plots.txt}
 * beside its cut is a world that will not lay it again.
 */
@EventBusSubscriber(modid = MODID)
public final class BuckleburyPlots {
    private static final Logger LOGGER = LoggerFactory.getLogger(BuckleburyPlots.class);

    /** The town's folder in the jar: the plan and the pieces are both in it. */
    private static final String NAME = "bucklebury";
    private static final String PLAN = "/data/tolkienmobs/structure/" + NAME + "/bucklebury.plots";
    private static final String TEMPLATES = NAME + "/";
    /** How much wall clock a tick of the pass may take, in milliseconds: the town's own quarter. */
    private static final double BUDGET_MS = 5.0D;
    /** How near a player has to be to the site for the world's own pass to raise it, in blocks. */
    private static final int REACH = 192;
    /** How long after a start the pass waits before it touches anything. */
    private static final int GRACE_TICKS = 200;
    /**
     * The pin: the site's north-west corner, on the block its own column stands on.
     * <p>
     * The site is x 1,300..1,577 by z -3,620..-3,143; the survey read the pin's column at 89, and a pin stands one over
     * its ground, so 1,300, 90, -3,620. Every corner in the plan is measured from it, and the plan's own header names
     * the same three numbers.
     */
    private static final BlockPos PIN = new BlockPos(1300, 90, -3620);
    /** What this world has made of the ribbon, beside its cut: dimension, pin, plan fingerprint. */
    private static final String MARKER = "_plots.txt";
    /**
     * Brandy Hall: the plan's last row, and the name its template goes by in the town's own folder.
     * <p>
     * The hall is the one piece of the ribbon that is not a small build - 118 by 103 against the byre's 50 by 41 - and
     * the owner lifted it eleven courses: the plan sets its floor eleven blocks over the ground the pin stands on,
     * which is what makes it the hall of a town on a knoll instead of a hall its hill has half swallowed.
     */
    private static final String HALL = "brandyhall";
    /** The pieces whose cut faces the lane has to meet: the two burrows, each a column of the hill. */
    private static final String BURROW = "burrow";
    /** The hobbit holes, whose own bank stands a course or two proud of the ground a hole is set on. */
    private static final java.util.Set<String> HOLES = java.util.Set.of("hole_a", "hole_b", "hole_c", "smial");
    /** How far out the ground round a burrow or a hole is carried to it, in blocks: the knoll's own ring. */
    private static final int APRON_RING = 12;
    /** The ring's reach when a plan does not name one: the number the tool writes into the plan's header. */
    private static final int HALL_RING = 12;
    /** How many bands of the site one step clears, a band being one block of its depth. */
    private static final int CLEAR_BAND = 8;
    /** How far over a column's top the site clear looks for the country's growth, in blocks. */
    private static final int CLEAR_REACH = 28;
    /** How far under a row the pass will carry the ground up to it, in courses. */
    private static final int FOOT_REACH = 12;
    /** The gate of a hedge run: a plan row that opens the wall tile laid just before it. */
    private static final String GATE = "hedge_gate";
    /** One piece of the plan: its template, its corner from the pin, and its turn. */
    private record Piece(String name, int dx, int dy, int dz, Rotation turn) {
    }

    /** The plan as the pass lays it: the site's box, its pieces, and the fingerprint of the rows it was read from. */
    private record Plan(int siteX, int siteZ, int wide, int deep, int ring, List<Piece> pieces,
                        String fingerprint) {
        /** Brandy Hall's row, or null in a plan that holds none: the last row, laid after its own knoll is built. */
        @Nullable
        private Piece hall() {
            for (Piece piece : this.pieces) {
                if (piece.name().equals(HALL)) return piece;
            }
            return null;
        }
    }

    /** The plan, read once from the jar: it does not change in a session. */
    private static Plan plan;
    /** The ribbon being laid, or null when there is nothing in hand. */
    @Nullable
    private static Standing standing;

    private BuckleburyPlots() {
    }

    /**
     * Reads the plan, once.
     * <p>
     * Comments and blank lines are the file's own, so it stays a plan a hand can read. There is no version number: the
     * rows are the answer, and the fingerprint taken of them as they are read is what {@link #stands} holds against the
     * note a world keeps, so a plan whose corners, turns or stands changed is laid again and one that did not is left
     * alone.
     */
    private static Plan plan() throws IOException {
        if (plan != null) return plan;
        try (InputStream in = BuckleburyPlots.class.getResourceAsStream(PLAN)) {
            if (in == null) throw new IOException("no plan at " + PLAN);
            List<String> lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines().toList();
            int[] site = null;
            int ring = HALL_RING;
            List<Piece> pieces = new ArrayList<>();
            CRC32 crc = new CRC32();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                crc.update(trimmed.getBytes(StandardCharsets.UTF_8));
                String[] fields = trimmed.split("\\s+");
                if ("site".equals(fields[0]) && fields.length >= 5) {
                    site = new int[]{Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                            Integer.parseInt(fields[3]), Integer.parseInt(fields[4])};
                    continue;
                }
                if ("ring".equals(fields[0]) && fields.length >= 2) {
                    ring = Integer.parseInt(fields[1]);
                    continue;
                }
                if (fields.length < 5) continue;
                pieces.add(new Piece(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[3]), turn(Integer.parseInt(fields[4]))));
            }
            if (site == null) throw new IOException("the plan has no site line");
            if (pieces.isEmpty()) throw new IOException("the plan has no pieces");
            plan = new Plan(site[0], site[1], site[2], site[3], ring, List.copyOf(pieces),
                    pieces.size() + "-" + Long.toHexString(crc.getValue()));
            return plan;
        }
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

    /** A template's size, or null when the jar does not hold it. */
    @Nullable
    private static Vec3i size(ServerLevel level, String piece) {
        Identifier id = Identifier.fromNamespaceAndPath(MODID, TEMPLATES + piece);
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        return template == null ? null : template.getSize();
    }

    /**
     * The footprints the plan's pieces stand on, the hall's left out: x, z, far x, far z of each, read from the
     * templates' own sizes and the rows' turns. The knoll leaves these columns alone - what the ground inside a build's
     * walls is, the build itself settled, which is {@link Drape}'s own rule.
     */
    /**
     * The names {@link #buildBoxes} answers for, in its own order: the hall's knoll is not a piece standing on it, and a
     * piece whose template cannot be read has no box to name, so the two lists stay the same length.
     */
    private static String[] buildNames(ServerLevel level, Plan read) {
        List<String> names = new ArrayList<>();
        for (Piece piece : read.pieces()) {
            if (piece.name().equals(HALL)) continue;
            Vec3i size = size(level, piece.name());
            if (size == null || size.getX() <= 0 || size.getZ() <= 0) continue;
            names.add(piece.name());
        }
        return names.toArray(new String[0]);
    }

    private static int[][] buildBoxes(ServerLevel level, Plan read) {
        List<int[]> boxes = new ArrayList<>();
        for (Piece piece : read.pieces()) {
            if (piece.name().equals(HALL)) continue;
            Vec3i size = size(level, piece.name());
            if (size == null || size.getX() <= 0 || size.getZ() <= 0) continue;
            boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
            int wide = turned ? size.getZ() : size.getX();
            int deep = turned ? size.getX() : size.getZ();
            BlockPos corner = PIN.offset(piece.dx(), piece.dy(), piece.dz());
            boxes.add(new int[]{corner.getX(), corner.getZ(), corner.getX() + wide - 1, corner.getZ() + deep - 1,
                    corner.getY()});
        }
        return boxes.toArray(new int[0][]);
    }

    /**
     * The courses the plan's rows stand at, for the knoll to carry the ground under them to: every row but the hall,
     * its box and the course the plan gave it.
     * <p>
     * The hall's knoll leaves a piece's own box alone, so a bed only ever meets a lane, a spur or a hedge - and a lane
     * cut to the knoll's line under its own course is the cave the owner photographed at Brandy Hall's side. A row's
     * ground is therefore carried up to its bed and never below it.
     */
    private static int[][] rowBeds(ServerLevel level, Plan read) {
        List<int[]> beds = new ArrayList<>();
        for (Piece piece : read.pieces()) {
            if (piece.name().equals(HALL)) continue;
            Vec3i size = size(level, piece.name());
            if (size == null || size.getX() <= 0 || size.getZ() <= 0) continue;
            boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
            int wide = turned ? size.getZ() : size.getX();
            int deep = turned ? size.getX() : size.getZ();
            BlockPos corner = PIN.offset(piece.dx(), piece.dy(), piece.dz());
            beds.add(new int[]{corner.getX(), corner.getZ(), corner.getX() + wide - 1, corner.getZ() + deep - 1,
                    corner.getY()});
        }
        return beds.toArray(new int[0][]);
    }

    /**
     * Carries a landing's log pillars down to the bed.
     * <p>
     * A ferry is a build of one bank stood half in the river: the four courses of pillar under its deck end in water a
     * few blocks out and in air over the channel. Every column of the row that carries a log is read for its lowest
     * one, and that pillar is carried down through air, water and plants to the course over the first solid block, so
     * the landing stands on the river's own bed rather than floating over it. Nothing solid is replaced, and a column
     * with no log in it is left alone.
     *
     * @return how many blocks of pillar were laid
     */
    private static int foot(ServerLevel level, Piece piece) {
        Vec3i size = size(level, piece.name());
        if (size == null) return 0;
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        BlockPos at = PIN.offset(piece.dx(), piece.dy(), piece.dz());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int laid = 0;
        for (int dx = 0; dx < wide; dx++) {
            for (int dz = 0; dz < deep; dz++) {
                int x = at.getX() + dx;
                int z = at.getZ() + dz;
                if (!level.hasChunkAt(cursor.set(x, at.getY(), z))) continue;
                int lowest = Integer.MIN_VALUE;
                for (int y = Math.min(level.getMaxY() - 1, at.getY() + size.getY() - 1); y >= at.getY(); y--) {
                    if (level.getBlockState(cursor.set(x, y, z)).is(BlockTags.LOGS)) lowest = y;
                }
                if (lowest == Integer.MIN_VALUE) continue;
                BlockState pillar = level.getBlockState(cursor.set(x, lowest, z));
                for (int y = lowest - 1; y > level.getMinY(); y--) {
                    BlockState state = level.getBlockState(cursor.set(x, y, z));
                    if (!state.isAir() && !state.is(Blocks.WATER) && !state.canBeReplaced()) break;
                    level.setBlock(cursor, pillar, 2 | 16);
                    laid++;
                }
            }
        }
        return laid;
    }

    /**
     * Lays one piece at its plan corner, in its plan turn.
     * <p>
     * The chunks are made first, as a cut's are: a chunk that is not loaded cannot take blocks. Vanilla turns a
     * template about its own zero corner, so a quarter turn reaches back past the block it is placed at; the origin is
     * moved back by the depth the turn carries across, which is the reading {@link MichelDelving} takes of a plan cell,
     * so the piece lands inside the footprint the plan names.
     */
    private static void lay(ServerLevel level, Piece piece) throws IOException {
        Identifier id = Identifier.fromNamespaceAndPath(MODID, TEMPLATES + piece.name());
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) throw new IOException("no template at " + id);
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) return;
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        BlockPos at = PIN.offset(piece.dx(), piece.dy(), piece.dz());
        for (int dx = 0; dx < wide; dx += 16) {
            for (int dz = 0; dz < deep; dz += 16) {
                level.getChunk((at.getX() + dx) >> 4, (at.getZ() + dz) >> 4);
            }
        }
        if (at.getY() >= level.getMaxY()) return;
        BlockPos origin = switch (piece.turn()) {
            case CLOCKWISE_90 -> at.offset(size.getZ() - 1, 0, 0);
            case CLOCKWISE_180 -> at.offset(size.getX() - 1, 0, size.getZ() - 1);
            case COUNTERCLOCKWISE_90 -> at.offset(0, 0, size.getX() - 1);
            default -> at;
        };
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(piece.turn());
        settings.setBoundingBox(new BoundingBox(at.getX(), Math.max(at.getY(), level.getMinY()), at.getZ(),
                at.getX() + wide - 1, Math.min(at.getY() + size.getY() - 1, level.getMaxY() - 1),
                at.getZ() + deep - 1));
        template.placeInWorld(level, origin, origin, settings, level.getRandom(), 2 | 16);
    }

    /** A row's footprint in the world, as x, z, far x, far z, read from its template and its turn. */
    @Nullable
    private static int[] footprint(ServerLevel level, Piece piece) {
        Vec3i size = size(level, piece.name());
        if (size == null) return null;
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        BlockPos at = PIN.offset(piece.dx(), piece.dy(), piece.dz());
        return new int[]{at.getX(), at.getZ(), at.getX() + wide - 1, at.getZ() + deep - 1};
    }

    /** A template column turned the way the row is laid, relative to the row's corner: the pass' x of it. */
    private static int turnedX(Rotation turn, int sizeX, int sizeZ, int x, int z) {
        return switch (turn) {
            case CLOCKWISE_90 -> sizeZ - 1 - z;
            case CLOCKWISE_180 -> sizeX - 1 - x;
            case COUNTERCLOCKWISE_90 -> z;
            default -> x;
        };
    }

    /** A template column turned the way the row is laid, relative to the row's corner: the pass' z of it. */
    private static int turnedZ(Rotation turn, int sizeX, int sizeZ, int x, int z) {
        return switch (turn) {
            case CLOCKWISE_90 -> x;
            case CLOCKWISE_180 -> sizeZ - 1 - z;
            case COUNTERCLOCKWISE_90 -> sizeX - 1 - x;
            default -> z;
        };
    }

    /**
     * Opens a gate through the hedge tile it was laid over.
     * <p>
     * The tile goes down first and the gate over it, because the gate is five across and a tile sixteen: a gate in the
     * tile's place leaves eleven blocks of hole in the wall. But a template's air is not placed - {@code
     * StructureTemplate} writes the blocks and leaves the air as it finds it - so the tile's hedge is still standing in
     * the gate's own arch, and the gate reads as filled, which is what the owner photographed in the south run on
     * 8 December 2026.
     * <p>
     * So the arch is cut back out, from the gate's own file rather than from a number: every column of the gate is read
     * for the lowest block it has, and a column whose lowest block stands over the row's own course is opened from that
     * course up to just under it. A column the gate has no block in at all is not part of its frame, so
     * the wall is left standing there: opened, the gate would take a twelve-wide notch out of the hedge.
     * Only columns inside the wall tile's own footprint are touched, so a gate beside another run cannot
     * notch it either.
     *
     * @return how many blocks of the wall were taken out of the opening
     */
    private static int openArch(ServerLevel level, Piece piece, int[] wall) throws IOException {
        Identifier file = Identifier.fromNamespaceAndPath(MODID, "structure/" + TEMPLATES + piece.name() + ".nbt");
        CompoundTag tag;
        try (InputStream stream = level.getServer().getResourceManager().getResourceOrThrow(file).open()) {
            tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
        } catch (IOException | RuntimeException unreadable) {
            LOGGER.warn("Bucklebury's ribbon: {} cannot be read, so its arch is not opened: {}", file,
                    unreadable.getMessage());
            return 0;
        }
        ListTag palette = tag.getList("palette").orElseGet(ListTag::new);
        String[] names = new String[palette.size()];
        for (int index = 0; index < palette.size(); index++) {
            names[index] = palette.getCompoundOrEmpty(index).getStringOr("Name", "");
        }
        ListTag cells = tag.getList("blocks").orElseGet(ListTag::new);
        Set<Long> solid = new HashSet<>();
        for (int index = 0; index < cells.size(); index++) {
            CompoundTag cell = cells.getCompoundOrEmpty(index);
            int state = cell.getIntOr("state", -1);
            if (state < 0 || state >= names.length) continue;
            String name = names[state];
            if (name.endsWith(":air") || name.endsWith("cave_air") || name.endsWith("void_air")) continue;
            ListTag pos = cell.getList("pos").orElseGet(ListTag::new);
            if (pos.size() < 3) continue;
            solid.add(cellKey(pos.getIntOr(0, 0), pos.getIntOr(2, 0), pos.getIntOr(1, 0)));
        }
        Vec3i shape = size(level, piece.name());
        if (shape == null) return 0;
        int sizeX = shape.getX();
        int sizeY = shape.getY();
        int sizeZ = shape.getZ();
        BlockPos at = PIN.offset(piece.dx(), piece.dy(), piece.dz());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int opened = 0;
        for (int x = 0; x < sizeX; x++) {
            for (int z = 0; z < sizeZ; z++) {
                int worldX = at.getX() + turnedX(piece.turn(), sizeX, sizeZ, x, z);
                int worldZ = at.getZ() + turnedZ(piece.turn(), sizeX, sizeZ, x, z);
                if (worldX < wall[0] || worldX > wall[2] || worldZ < wall[1] || worldZ > wall[3]) continue;
                for (int y = 0; y < sizeY; y++) {
                    if (solid.contains(cellKey(x, z, y))) continue;
                    int course = at.getY() + y;
                    if (course >= level.getMaxY() || !level.hasChunkAt(cursor.set(worldX, course, worldZ))) continue;
                    if (level.getBlockState(cursor).isAir()) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2 | 16);
                    opened++;
                }
            }
        }
        return opened;
    }

    /** One cell of a template, packed into a long: x, then z, then y, so a set of them is cheap to ask. */
    private static long cellKey(int x, int z, int y) {
        return ((long) x << 42) | ((long) z << 21) | (y & 0x1FFFFF);
    }

    /**
     * Carries the ground up under a row that was laid over air.
     * <p>
     * A lane graded to a knoll's skirt is laid at one course across its whole three blocks, and the ground under it can
     * stand a course or two lower - or be open to a cave the cut has met - so the row reads as a bridge with a void
     * beneath it, which is what the owner photographed at Brandy Hall's side. A foot is the other half of the knoll's
     * bed: every column of the row is read down through air, and the air is filled with the first ground found below it,
     * so the row stands on the country rather than over it. Nothing solid is replaced, water stops the walk, and a
     * column whose ground is deeper than {@link #FOOT_REACH} is left alone.
     *
     * @return how many blocks of ground were carried up
     */
    private static int footRows(ServerLevel level, Piece piece) {
        Vec3i size = size(level, piece.name());
        if (size == null) return 0;
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        BlockPos at = PIN.offset(piece.dx(), piece.dy(), piece.dz());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int[] air = new int[FOOT_REACH];
        int laid = 0;
        for (int dx = 0; dx < wide; dx++) {
            for (int dz = 0; dz < deep; dz++) {
                int x = at.getX() + dx;
                int z = at.getZ() + dz;
                if (!level.hasChunkAt(cursor.set(x, at.getY() - 1, z))) continue;
                int count = 0;
                BlockState body = null;
                for (int y = at.getY() - 1; y >= at.getY() - FOOT_REACH && y > level.getMinY(); y--) {
                    BlockState state = level.getBlockState(cursor.set(x, y, z));
                    if (state.isAir() || (!state.isSolid() && state.getFluidState().isEmpty())) {
                        if (count == FOOT_REACH) break;
                        air[count++] = y;
                        continue;
                    }
                    if (state.isSolid() && state.getFluidState().isEmpty()) body = state;
                    break;
                }
                if (body == null) continue;
                for (int index = 0; index < count; index++) {
                    level.setBlock(cursor.set(x, air[index], z), body, 2 | 16);
                    laid++;
                }
            }
        }
        return laid;
    }

    /** Whether this world's ribbon has been laid to the end of its pass. */
    public static boolean complete(ServerLevel level) {
        return stands(level);
    }

    /** Begins laying the ribbon if this world does not already hold it. */
    @Nullable
    private static Standing autospawn(MinecraftServer server) {
        if (standing != null) return standing;
        ServerLevel level = server.getLevel(TolkienDimensions.ARDA);
        if (level == null) return null;
        if (stands(level)) return null;
        Plan read;
        try {
            read = plan();
        } catch (IOException unreadable) {
            LOGGER.warn("Bucklebury's ribbon: the plan cannot be read, so the town is not laid: {}",
                    unreadable.getMessage());
            return null;
        }
        standing = new Standing(read);
        LOGGER.info("Bucklebury's ribbon: {} rows from plan {} are to be laid at {}, when somebody is within {} blocks",
                read.pieces().size(), read.fingerprint(), PIN.toShortString(), REACH);
        return standing;
    }

    /** Whether this world notes the ribbon as laid, from this plan. */
    private static boolean stands(ServerLevel level) {
        Path marker = marker(level);
        if (!Files.isRegularFile(marker)) return false;
        try {
            String[] fields = Files.readString(marker).trim().split("\\s+");
            if (fields.length < 5) return false;
            return fields[0].equals(level.dimension().identifier().toString())
                    && Integer.parseInt(fields[1]) == PIN.getX()
                    && Integer.parseInt(fields[2]) == PIN.getY()
                    && Integer.parseInt(fields[3]) == PIN.getZ()
                    && fields[4].equals(fingerprint());
        } catch (IOException | NumberFormatException unreadable) {
            return false;
        }
    }

    /** What the note answers for: the plan's own rows, not the world's blocks. */
    private static String fingerprint() {
        try {
            return plan().fingerprint();
        } catch (IOException unreadable) {
            return "unreadable";
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("buckleburyplots")
                .requires(source -> Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source))
                .then(Commands.literal("raise").executes(BuckleburyPlots::raiseNow)));
    }

    /** Lays the ribbon now, wherever the players are, at the same budget a tick. */
    private static int raiseNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Standing work = autospawn(source.getServer());
        if (work == null) {
            source.sendFailure(Component.literal("Bucklebury's ribbon either stands here already, or its plan cannot"
                    + " be read."));
            return 0;
        }
        work.found = true;
        source.sendSuccess(() -> Component.literal("Laying the ribbon: " + work.read().pieces().size() + " rows,"
                + " at most " + BUDGET_MS + " ms a tick."), true);
        return work.read().pieces().size();
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        standing = null;
        autospawn(event.getServer());
        // The town's mustering hall is the alliance's own, pinned like Hobbiton's and Bree's, and it waits for the
        // ribbon: this pass clears the site's growth and builds the knoll, so a hall stood there first would be laid
        // over. A world that already holds the ribbon gets it here, and a hall already standing is left alone.
        ServerLevel arda = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (arda != null && complete(arda)) TownHalls.raise(arda, "bucklebury");
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        Standing work = standing;
        if (work == null) return;
        ServerLevel level = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (level == null) return;
        if (work.began < 0) {
            if (!work.found && event.getServer().getTickCount() < GRACE_TICKS) return;
            if (!work.found && !watched(level, work)) return;
            work.began = event.getServer().getTickCount();
            LOGGER.info("Bucklebury's ribbon: laying it - {} rows at {} ms a tick", work.read().pieces().size(),
                    BUDGET_MS);
        }
        long started = System.nanoTime();
        try {
            boolean done = false;
            while (!done) {
                done = work.step(level);
                if (elapsedMs(started) >= BUDGET_MS) break;
            }
            work.ticks++;
            if (done) {
                standing = null;
                work.release(level);
                note(level);
                // The mustering hall goes up with the town and after it, for the reason it waited: the ground it stands
                // in is this pass's to settle, and the note above is what tells the hall the town is finished.
                TownHalls.raise(level, "bucklebury");
                LOGGER.info("Bucklebury's ribbon stands at {} in {} ticks ({} s): {} rows of the plan, and {} block(s)"
                                + " of ground carried up under them",
                        PIN.toShortString(), work.ticks, String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D),
                        work.read().pieces().size(), work.footed);
            }
        } catch (IOException unreadable) {
            LOGGER.warn("Bucklebury's ribbon could not be laid: {}", unreadable.getMessage());
            standing = null;
            work.release(level);
        }
    }

    /** Whether anybody is near enough, measured from the site's box rather than from a corner. */
    private static boolean watched(ServerLevel level, Standing work) {
        int lowX = PIN.getX() + work.read().siteX();
        int lowZ = PIN.getZ() + work.read().siteZ();
        int highX = lowX + work.read().wide() - 1;
        int highZ = lowZ + work.read().deep() - 1;
        for (ServerPlayer player : level.players()) {
            BlockPos at = player.blockPosition();
            int dx = Math.max(0, Math.max(lowX - at.getX(), at.getX() - highX));
            int dz = Math.max(0, Math.max(lowZ - at.getZ(), at.getZ() - highZ));
            if (Math.hypot(dx, dz) <= REACH) return true;
        }
        return false;
    }

    private static double elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0D;
    }

    /**
     * The ribbon in the middle of being laid: the plan, the ground it needs, and the work done.
     * <p>
     * Every stage is a count of work done, so a step resumes where it stopped, and laying a row twice is the same block
     * again. A piece and a road tile are both rows of the plan, so both are laid by the same call.
     */
    private static final class Standing {
        private final Plan read;
        private final int lowX;
        private final int lowZ;
        private final int wide;
        private final int deep;
        private final int chunkLowX;
        private final int chunkLowZ;
        private final int chunkWide;
        private final int chunkDeep;
        private int piece;
        private int askedUpto;
        /** The footprint of the hedge tile laid last, x, z, far x, far z, for the gate row that follows it. */
        private int[] lastHedge;
        /** How many blocks of ground the pass carried up under the plan's rows. */
        private int footed;
        /** 0 asking for ground, 1 clearing the site's growth, 2 building the hall's knoll, 3 laying the rows. */
        private int stage;
        /** How far along the site the clear has walked, in bands of its depth, and how much growth came off. */
        private int clearTo;
        private int clearBlocks;
        /** The pieces' own boxes, read once: x, z, far x, far z, and the stand the plan gave each. */
        private int[][] builds;
        private String[] buildNames;
        private int began = -1;
        private int ticks;
        private boolean found;

        private Standing(Plan read) {
            this.read = read;
            this.lowX = PIN.getX() + read.siteX();
            this.lowZ = PIN.getZ() + read.siteZ();
            this.wide = read.wide();
            this.deep = read.deep();
            int reach = 16;
            this.chunkLowX = (lowX - reach) >> 4;
            this.chunkLowZ = (lowZ - reach) >> 4;
            this.chunkWide = ((lowX + wide + reach) >> 4) - this.chunkLowX + 1;
            this.chunkDeep = ((lowZ + deep + reach) >> 4) - this.chunkLowZ + 1;
        }

        private Plan read() {
            return this.read;
        }

        private int groundChunks() {
            return this.chunkWide * this.chunkDeep;
        }

        private int chunkX(int index) {
            return this.chunkLowX + index / this.chunkDeep;
        }

        private int chunkZ(int index) {
            return this.chunkLowZ + index % this.chunkDeep;
        }

        private boolean step(ServerLevel level) throws IOException {
            if (this.stage == 0) return awaitGround(level);
            if (this.stage == 1) return clear(level);
            if (this.stage == 2) return knoll(level);
            return layPiece(level);
        }

        /** Asks vanilla for the ground a chunk a tick, and takes each as it comes. */
        private boolean awaitGround(ServerLevel level) {
            if (this.askedUpto < groundChunks()) {
                int at = this.askedUpto++;
                level.getChunkSource().updateChunkForced(new ChunkPos(chunkX(at), chunkZ(at)), true);
                level.getChunk(chunkX(at), chunkZ(at));
                return false;
            }
            this.stage = 1;
            return false;
        }

        /**
        /**
         * The ground Brandy Hall stands on, before a row of the plan is laid: {@link Drape#knoll} over its box and the
         * ring the plan names, with every other piece's box kept out of it - a build's ground is that build's, which is
         * the rule {@link Drape} follows inside a wall and this follows at a box's edge.
         * <p>
         * The ring is the plan's number ({@code ring} in its header, written by {@code tools/bucklebury_plots.py}), so
         * the rows the plan graded to the knoll's line and the line this builds are one reach. The line itself is
         * {@link Drape#ringCap}, the same smoothstep every shoulder in the mod uses, and the pass is the same one
         * {@link Drape#dress} pours: a knoll is a shoulder whose height at the wall is the build's floor.
         * <p>
         * The site's own growth is off before this runs, so a tree's column is left standing and counted only where a
         * copse grows back between the clear and the knoll, or stands outside the site but inside the ring.
         */
        private boolean knoll(ServerLevel level) {
            Piece hall = this.read.hall();
            Vec3i size = hall == null ? null : BuckleburyPlots.size(level, hall.name());
            if (size == null || size.getX() <= 0 || size.getZ() <= 0) {
                this.stage = 3;
                return false;
            }
            BlockPos at = PIN.offset(hall.dx(), hall.dy(), hall.dz());
            if (this.builds == null) {
                this.builds = buildBoxes(level, this.read);
                this.buildNames = buildNames(level, this.read);
            }
            Identifier id = Identifier.fromNamespaceAndPath(MODID, TEMPLATES + hall.name());
            Drape.Declaration drape = Drape.declare(level, id.toString(), at, size, this.read.ring());
            if (drape == null) {
                LOGGER.warn("Bucklebury's ribbon: Brandy Hall's outline cannot be read, so its knoll is not built");
                this.stage = 3;
                return false;
            }
            Drape.Counts counts = Drape.knoll(level, drape, this.builds, rowBeds(level, this.read));
            LOGGER.info("Bucklebury's ribbon: Brandy Hall's knoll stands at {} - {} columns filled, {} cut, its floor"
                            + " {} over the ground, the ring {} out; {} column(s) left at a tree, one pit each, and {}"
                            + " filled up under a crown", at.toShortString(), counts.filled(), counts.cut(), at.getY(),
                    this.read.ring(), counts.trees(), counts.crowns());
            reportStep(level, at, size, this.read.ring());
            this.stage = 3;
            return false;
        }

        /**
         * The tallest step the knoll leaves at a piece's box, in courses: the ring's line one block outside each piece's
         * box against the stand the plan gave that piece. The knoll does not enter a piece's box, so that difference is
         * the cliff a player will see at its wall - a piece whose ground the plan set low has the knoll rising behind
         * it - and this says by how much the tallest of them does.
         */
        private void reportStep(ServerLevel level, BlockPos hall, Vec3i size, int ring) {
            int worst = 0;
            String which = null;
            for (int index = 0; index < this.builds.length; index++) {
                int[] box = this.builds[index];
                int stand = box[4];
                for (int x = box[0] - 1; x <= box[2] + 1; x++) {
                    for (int z = box[1] - 1; z <= box[3] + 1; z++) {
                        if (x >= box[0] && x <= box[2] && z >= box[1] && z <= box[3]) continue;
                        if (!level.hasChunkAt(new BlockPos(x, stand, z))) continue;
                        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                        if (surface <= level.getMinY()) continue;
                        int out = Math.max(0, Math.max(Math.max(hall.getX() - x, x - (hall.getX() + size.getX() - 1)),
                                Math.max(hall.getZ() - z, z - (hall.getZ() + size.getZ() - 1))));
                        int step = Math.abs(Drape.ringCap(hall.getY(), out, ring, surface) - stand);
                        if (step > worst) {
                            worst = step;
                            which = this.buildNames[index];
                        }
                    }
                }
            }
            if (which != null) {
                LOGGER.info("Bucklebury's ribbon: the tallest step the knoll leaves at a piece's box is {} course(s),"
                        + " at {}", worst, which);
            }
        }

        /**
         * The country's own growth off the site, a band of columns a step, so the ribbon is not laid through a copse.
         * <p>
         * What comes off is what grows on the ground - trunks, leaves and the plants that stand over it - and the ground
         * itself is left as the world made it: the plan's stands are set on that ground, so cutting it here would move
         * every piece the plan settled. A block that is solid and not wood stops the walk, so the ground under a crown
         * is not read into the tree above it.
         */
        private boolean clear(ServerLevel level) {
            int from = this.clearTo;
            int to = Math.min(this.deep, from + CLEAR_BAND);
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dz = from; dz < to; dz++) {
                for (int dx = 0; dx < this.wide; dx++) {
                    int x = this.lowX + dx;
                    int z = this.lowZ + dz;
                    if (!level.hasChunkAt(cursor.set(x, PIN.getY(), z))) continue;
                    int top = Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z),
                            level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)) - 1;
                    for (int y = top; y > top - CLEAR_REACH && y > level.getMinY(); y--) {
                        BlockState state = level.getBlockState(cursor.set(x, y, z));
                        if (state.isAir()) continue;
                        if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)
                                || (!state.isSolid() && state.getFluidState().isEmpty())) {
                            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2 | 16);
                            this.clearBlocks++;
                            continue;
                        }
                        break;
                    }
                }
            }
            this.clearTo = to;
            if (this.clearTo < this.deep) return false;
            LOGGER.info("Bucklebury's ribbon: the site's growth is off - {} blocks of the country's own, no ground"
                    + " taken", this.clearBlocks);
            this.stage = 2;
            return false;
        }

    private boolean layPiece(ServerLevel level) throws IOException {
            Piece piece = this.read.pieces().get(this.piece);
            BuckleburyPlots.lay(level, piece);
            if (piece.name().endsWith("ferry")) {
                int laid = foot(level, piece);
                LOGGER.info("Bucklebury's ribbon: the ferry at {} is footed - {} block(s) of log carried down to the"
                        + " river's bed", PIN.offset(piece.dx(), piece.dy(), piece.dz()).toShortString(), laid);
            }
            // A gate is laid over its own wall tile, and its arch is air in its file: the tile's hedge is still
            // standing in the opening, so the gate has to be opened through the wall it was laid in.
            if (piece.name().startsWith("hedge_wall")) {
                this.lastHedge = footprint(level, piece);
            } else if (piece.name().equals(GATE) && this.lastHedge != null) {
                int opened = openArch(level, piece, this.lastHedge);
                if (opened > 0) {
                    LOGGER.info("Bucklebury's ribbon: the gate at {} is opened - {} block(s) of the wall taken out of"
                                    + " its arch", PIN.offset(piece.dx(), piece.dy(), piece.dz()).toShortString(),
                            opened);
                }
                this.lastHedge = null;
            } else {
                this.lastHedge = null;
            }
            if (!piece.name().equals(HALL)) {
                this.footed += footRows(level, piece);
            }
            this.piece++;
            if (this.piece < this.read.pieces().size()) return false;
            apron(level);
            return true;
        }

    /**
     * Meets the lane with the two burrows' cut faces.
     * <p>
     * A burrow's file is a column of the hillside it was cut from, so its box ends in cut faces standing a course or two
     * over the ground the lanes run on. {@link Drape#skirt} carries the ground outside each box up to the piece's own
     * rim and eases it back to the country over the knoll's ring, with the plan's rows held to their own course - so a
     * lane is met by a bank and never buried by one. It runs once, after the last row: the wall's height is read from
     * the world, and until the piece is laid there is no wall to read.
     */
    private void apron(ServerLevel level) {
        int[][] beds = rowBeds(level, this.read);
        int[][] keep = this.builds == null ? new int[0][] : this.builds;
        for (Piece piece : this.read.pieces()) {
            if (!piece.name().equals(BURROW) && !HOLES.contains(piece.name())) continue;
            Vec3i size = size(level, piece.name());
            if (size == null) continue;
            boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
            int wide = turned ? size.getZ() : size.getX();
            int deep = turned ? size.getX() : size.getZ();
            BlockPos at = PIN.offset(piece.dx(), piece.dy(), piece.dz());
            Drape.Box box = new Drape.Box(at.getX(), at.getY(), at.getZ(),
                    at.getX() + wide - 1, at.getZ() + deep - 1);
            boolean burrow = piece.name().equals(BURROW);
            Drape.Counts counts = Drape.skirt(level, box, APRON_RING, keep, beds, burrow);
            LOGGER.info("Bucklebury's ribbon: the {} at {} is met by the lane - {} column(s) cut, {} filled, out to"
                            + " {} blocks", piece.name(), at.toShortString(), counts.cut(), counts.filled(),
                    APRON_RING);
        }
    }

        /** Gives the ground back: the ribbon is up, so nothing needs the chunks held for it. */
        private void release(ServerLevel level) {
            for (int at = 0; at < groundChunks(); at++) {
                level.setChunkForced(chunkX(at), chunkZ(at), false);
            }
        }
    }

    /** Writes the note that says the ribbon stands, so the next start does not lay it again. */
    private static void note(ServerLevel level) {
        Path marker = marker(level);
        try {
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, level.dimension().identifier() + " " + PIN.getX() + " " + PIN.getY() + " "
                    + PIN.getZ() + " " + fingerprint() + "\n");
        } catch (IOException unwritable) {
            LOGGER.warn("Bucklebury's ribbon stands, but that could not be written: {}", unwritable.getMessage());
        }
    }

    /** Where this world's note about the ribbon lives: beside its cut, in the save's own folder. */
    private static Path marker(ServerLevel level) {
        return CutCommands.folder(level).resolve(NAME).resolve(MARKER);
    }
}
