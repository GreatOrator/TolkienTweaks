package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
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
import java.util.List;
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
 * {@code data/tolkienmobs/structure/bucklebury/bucklebury.plots}: a version, the site, and one line a piece - its name,
 * its corner and its stand as blocks from the pin at the site's north-west corner, and its quarter turns. This is the
 * pass that reads that file and puts it in a world, modelled on {@link MichelDelving}'s:
 * <ul>
 * <li>the ground, asked for a chunk at a time and taken as it comes, so the first start of a world does not generate
 * the whole ribbon in one tick;</li>
 * <li>the pieces, one a step, each at its plan corner in its plan turn - and no footprint written anywhere, because the
 * template's own size is the footprint;</li>
 * <li>the lanes, routed over the town from the door blocks the pieces actually carry: every doorway in the plan's files
 * is a stop, the two lanes run north to south one either side of the ribbon through their own stops, and the walk
 * refuses every column inside a plot or inside Brandy Hall's box - so a lane cannot cross the byre or the hall the way
 * the drawn ones did;</li>
 * <li>the lanes' paving, a column a step, gravel with a stone-brick kerb - the palette the pack's own road tiles are
 * made of.</li>
 * </ul>
 * <p>
 * Nothing here moves a piece the plan settled: the corner, the turn and the stand are the plan's, and a piece laid twice
 * is the same piece. What the pass adds is the town's ways in, which the plan does not carry, because a lane is a line
 * between doors rather than a piece of its own.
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
    /**
     * The plan version this pass lays.
     * <p>
     * Two is the first written with its corners as blocks from the pin, which is the reading below; one was absolute
     * world coordinates under a header that said otherwise, and no world ever laid a block from it. Three moves a
     * corner - the southern smial had four blocks between it and Brandy Hall's wall, and a five-wide lane needs more
     * than four. A plan at another version is refused rather than guessed at, because a town laid from a corner read the
     * wrong way is a town in the wrong place, which is worse than a town that waits.
     */
    private static final int PLAN_VERSION = 3;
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
    /** How wide a lane is, kerbs included: the pack's own five-wide road tiles. */
    private static final int LANE_WIDTH = 5;
    /** How wide a door's own walk out to its lane is. */
    private static final int DOOR_WIDTH = 3;
    /** Where the two lanes enter and leave the ribbon, as blocks from the pin: the north gate and the hall's approach. */
    private static final int[] NORTH_GATE = {16, 100};
    private static final int[] SOUTH_GATE = {96, 460};
    /** Brandy Hall's box on the ribbon, as the plan draws it: the lane keeps clear of it before it is stood. */
    private static final int[] HALL_BOX = {1400, -3252, 118, 103};
    /** How far a lane keeps from a plot's own box, so its kerb stands on open ground and not against a wall. */
    private static final int LANE_CLEAR = 2;

    /** One piece of the plan: its template, its corner from the pin, and its turn. */
    private record Piece(String name, int dx, int dy, int dz, Rotation turn) {
    }

    /** The plan as the pass lays it: the site's box, the version it was written at, and its fingerprint. */
    private record Plan(int siteX, int siteZ, int wide, int deep, int version, List<Piece> pieces,
                        String fingerprint) {
    }

    /**
     * A doorway of a piece, in the world: the block it opens from, the way it faces once the piece is turned, and the
     * box of the piece it opens out of.
     * <p>
     * The box is what the lane is drawn to rather than the door itself: these pieces carry a yard, a garden or a bank
     * inside their own footprint, and the byre's door is nineteen blocks in from the edge of its garden. A lane drawn to
     * the door would pave across the piece's own ground; a lane drawn to the frontage is a lane outside the wall, which
     * is what the town's streets are.
     */
    private record Front(int x, int z, Direction facing, int[] box) {
    }

    /** One column of a lane: where it is, and whether it is the lane's kerb. */
    private record Cell(int x, int z, boolean kerb) {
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
     * Comments and blank lines are the file's own, so it stays a plan a hand can read. The version is checked against
     * {@link #PLAN_VERSION} and a mismatch is an error with both numbers in it.
     */
    private static Plan plan() throws IOException {
        if (plan != null) return plan;
        try (InputStream in = BuckleburyPlots.class.getResourceAsStream(PLAN)) {
            if (in == null) throw new IOException("no plan at " + PLAN);
            List<String> lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines().toList();
            int[] site = null;
            Integer version = null;
            List<Piece> pieces = new ArrayList<>();
            CRC32 crc = new CRC32();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                crc.update(trimmed.getBytes(StandardCharsets.UTF_8));
                String[] fields = trimmed.split("\\s+");
                if ("version".equals(fields[0]) && fields.length >= 2) {
                    version = Integer.parseInt(fields[1]);
                    continue;
                }
                if ("site".equals(fields[0]) && fields.length >= 5) {
                    site = new int[]{Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                            Integer.parseInt(fields[3]), Integer.parseInt(fields[4])};
                    continue;
                }
                if (fields.length < 5) continue;
                pieces.add(new Piece(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[3]), turn(Integer.parseInt(fields[4]))));
            }
            if (version == null) throw new IOException("the plan has no version line");
            if (version != PLAN_VERSION) {
                throw new IOException("the plan is version " + version + " and this pass lays " + PLAN_VERSION
                        + "; write it again with tools/bucklebury_plots.py --write");
            }
            if (site == null) throw new IOException("the plan has no site line");
            if (pieces.isEmpty()) throw new IOException("the plan has no pieces");
            plan = new Plan(site[0], site[1], site[2], site[3], version, List.copyOf(pieces),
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

    /**
     * Every doorway the plan's pieces carry, in the world.
     * <p>
     * A door's way out is in the file: the lower course of the pair carries the {@code facing}, and the plan's turn then
     * turns that facing the same way it turns the piece and turns the doorway's own column with it. This is why the
     * lanes are the pieces' rather than a drawing's - a lane is drawn to a door the file has, so a piece reconverted,
     * turned or re-cut takes its lane with it.
     */
    private static List<Front> fronts(ServerLevel level, Plan read) throws IOException {
        List<Front> out = new ArrayList<>();
        for (Piece piece : read.pieces()) {
            CompoundTag raw = CutCommands.raw(level, NAME, piece.name() + ".nbt");
            ListTag palette = raw.getList("palette").orElseGet(ListTag::new);
            ListTag blocks = raw.getList("blocks").orElseGet(ListTag::new);
            String[] names = new String[palette.size()];
            String[] facings = new String[palette.size()];
            for (int i = 0; i < palette.size(); i++) {
                CompoundTag entry = palette.getCompoundOrEmpty(i);
                names[i] = entry.getStringOr("Name", "");
                facings[i] = entry.getCompoundOrEmpty("Properties").getStringOr("facing", "");
            }
            // A column can hold two doors - one on the ground floor, one above - so they are grouped and paired by
            // adjacent courses rather than taken a block at a time.
            Map<Long, List<int[]>> byColumn = new LinkedHashMap<>();
            for (int i = 0; i < blocks.size(); i++) {
                CompoundTag block = blocks.getCompoundOrEmpty(i);
                int state = block.getIntOr("state", 0);
                if (state < 0 || state >= names.length || !names[state].endsWith("_door")) continue;
                ListTag pos = block.getList("pos").orElseGet(ListTag::new);
                if (pos.size() < 3) continue;
                long key = ((long) pos.getIntOr(0, 0) << 32) | (pos.getIntOr(2, 0) & 0xFFFFFFFFL);
                byColumn.computeIfAbsent(key, unused -> new ArrayList<>())
                        .add(new int[]{pos.getIntOr(1, 0), pos.getIntOr(0, 0), pos.getIntOr(2, 0), state});
            }
            Vec3i size = size(level, piece.name());
            if (size == null) continue;
            for (List<int[]> courses : byColumn.values()) {
                courses.sort(Comparator.comparingInt(cell -> cell[0]));
                for (int at = 0; at < courses.size(); at++) {
                    int y = courses.get(at)[0];
                    if (at + 1 >= courses.size() || courses.get(at + 1)[0] != y + 1) continue;
                    Direction facing = facing(facings[courses.get(at)[3]]);
                    if (facing == null) continue;
                    int[] world = place(piece, size, courses.get(at)[1], courses.get(at)[2]);
                    boolean turned = piece.turn() == Rotation.CLOCKWISE_90
                            || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
                    int[] box = {PIN.getX() + piece.dx(), PIN.getZ() + piece.dz(),
                            turned ? size.getZ() : size.getX(), turned ? size.getX() : size.getZ()};
                    out.add(new Front(world[0], world[1], turn(facing, piece.turn()), box));
                    at++;
                }
            }
        }
        out.sort(Comparator.comparingInt(front -> front.z()));
        return out;
    }

    /** A piece's own cell, where the plan and the piece's turn put it in the world: vanilla's rotation, cell by cell. */
    private static int[] place(Piece piece, Vec3i size, int x, int z) {
        int turnedX = x;
        int turnedZ = z;
        switch (piece.turn()) {
            case CLOCKWISE_90 -> {
                turnedX = size.getZ() - 1 - z;
                turnedZ = x;
            }
            case CLOCKWISE_180 -> {
                turnedX = size.getX() - 1 - x;
                turnedZ = size.getZ() - 1 - z;
            }
            case COUNTERCLOCKWISE_90 -> {
                turnedX = z;
                turnedZ = size.getX() - 1 - x;
            }
            default -> {
            }
        }
        return new int[]{PIN.getX() + piece.dx() + turnedX, PIN.getZ() + piece.dz() + turnedZ};
    }

    @Nullable
    private static Direction facing(String name) {
        return switch (name) {
            case "north" -> Direction.NORTH;
            case "east" -> Direction.EAST;
            case "south" -> Direction.SOUTH;
            case "west" -> Direction.WEST;
            default -> null;
        };
    }

    /** The way a template's own facing points once the piece is turned: vanilla's order, a quarter at a time. */
    private static Direction turn(Direction facing, Rotation turn) {
        Direction[] order = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        int quarter = switch (turn) {
            case CLOCKWISE_90 -> 1;
            case CLOCKWISE_180 -> 2;
            case COUNTERCLOCKWISE_90 -> 3;
            default -> 0;
        };
        int at = 0;
        for (int i = 0; i < order.length; i++) {
            if (order[i] == facing) at = i;
        }
        return order[(at + quarter) % 4];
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
        LOGGER.info("Bucklebury's ribbon: {} pieces at plan version {} are to be laid at {}, then the lanes - when"
                + " somebody is within {} blocks", read.pieces().size(), read.version(), PIN.toShortString(), REACH);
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
        source.sendSuccess(() -> Component.literal("Laying the ribbon: " + work.read().pieces().size() + " pieces,"
                + " then the lanes - at most " + BUDGET_MS + " ms a tick."), true);
        return work.read().pieces().size();
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        standing = null;
        autospawn(event.getServer());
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
            LOGGER.info("Bucklebury's ribbon: laying it - {} pieces, then the lanes, at {} ms a tick",
                    work.read().pieces().size(), BUDGET_MS);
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
                LOGGER.info("Bucklebury's ribbon stands at {} in {} ticks ({} s): {} pieces and {} lane columns{}",
                        PIN.toShortString(), work.ticks, String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D),
                        work.read().pieces().size(), work.laneCells.size(),
                        work.refusal == null ? "" : ", a lane refused: " + work.refusal);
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
     * The ribbon in the middle of being laid: the plan, the ground it needs, the lane's columns, and the work done.
     * <p>
     * Every stage is a count of work done, so a step resumes where it stopped, and laying a piece or a lane column twice
     * is the same block again. The lane's columns are worked out once, before any of them is painted: which columns the
     * lanes run through is a question about the plan and the ground's heights, and what each of them is made of is a
     * question the ground answers when it is painted.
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
        /** The lane's columns, in the order they are painted, worked out before the first block is written. */
        private final List<Cell> laneCells = new ArrayList<>();
        private boolean lanesCut;
        private int piece;
        private int askedUpto;
        private int painted;
        /** 0 asking for ground, 1 laying, 2 cutting the lanes, 3 paving them. */
        private int stage;
        private int began = -1;
        private int ticks;
        private boolean found;
        /** Why a leg of a lane could not be walked, said once: a town with a lane that failed says so. */
        @Nullable
        private String refusal;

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
            if (this.stage == 1) return layPiece(level);
            if (this.stage == 2) return cutLanes(level);
            return pave(level);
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

        private boolean layPiece(ServerLevel level) throws IOException {
            BuckleburyPlots.lay(level, this.read.pieces().get(this.piece));
            if (++this.piece < this.read.pieces().size()) return false;
            this.stage = 2;
            return false;
        }

        /**
         * Works out the lanes: the doors, the two routes through them, and the columns each route paves.
         * <p>
         * The walk runs over the town as the plan places it - every plot's own box and Brandy Hall's are walls to it -
         * so a lane that would cross a building is not drawn, rather than drawn over. One step, because it touches no
         * world but the ground's own heights, and those are one answer a column.
         */
        private boolean cutLanes(ServerLevel level) throws IOException {
            if (this.lanesCut) {
                this.stage = 3;
                return false;
            }
            List<int[]> walls = new ArrayList<>();
            for (Piece piece : this.read.pieces()) {
                Vec3i size = size(level, piece.name());
                if (size == null) continue;
                boolean turned = piece.turn() == Rotation.CLOCKWISE_90
                        || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
                walls.add(new int[]{PIN.getX() + piece.dx(), PIN.getZ() + piece.dz(),
                        turned ? size.getZ() : size.getX(), turned ? size.getX() : size.getZ()});
            }
            walls.add(HALL_BOX);
            boolean[] blocked = new boolean[this.wide * this.deep];
            for (int z = 0; z < this.deep; z++) {
                for (int x = 0; x < this.wide; x++) {
                    blocked[z * this.wide + x] = insideAny(walls, lowX + x, lowZ + z);
                }
            }
            Ground ground = new Ground(level, this.lowX, this.lowZ, this.wide, this.deep);
            List<Front> doors = fronts(level, this.read);
            List<int[]> west = new ArrayList<>();
            List<int[]> east = new ArrayList<>();
            for (Front door : doors) {
                int[] stop = stop(door);
                if (stop == null) continue;
                // A lane keeps to its own half of the town, whatever way the door it serves faces: the two routes never
                // have to cross the middle, so no leg is ever forced to cut through the pieces standing there.
                (stop[0] - lowX < this.wide / 2 ? west : east).add(stop);
            }
            west.sort(Comparator.comparingInt(stop -> stop[1]));
            east.sort(Comparator.comparingInt(stop -> stop[1]));
            Map<Long, Boolean> cells = new HashMap<>();
            for (List<int[]> stops : List.of(west, east)) {
                List<int[]> route = new ArrayList<>();
                route.add(gate(NORTH_GATE));
                route.addAll(stops);
                route.add(gate(SOUTH_GATE));
                List<int[]> points = new ArrayList<>();
                for (int at = 0; at + 1 < route.size(); at++) {
                    List<int[]> leg = walk(blocked, ground, route.get(at), route.get(at + 1));
                    if (leg == null) {
                        if (this.refusal == null) {
                            this.refusal = "no dry way from " + Arrays.toString(route.get(at)) + " to "
                                    + Arrays.toString(route.get(at + 1));
                        }
                        points.clear();
                        continue;
                    }
                    if (!points.isEmpty()) leg.remove(0);
                    points.addAll(leg);
                }
                for (int at = 0; at + 1 < points.size(); at++) {
                    paveSegment(points.get(at), points.get(at + 1), LANE_WIDTH, cells);
                }
            }
            // Every door gets its own way out to the lane: three wide, from the doorway's outside block to the lane's
            // centre, so a hobbit steps out of a door onto paving rather than onto the strip the lane's kerb left.
            for (Front door : doors) {
                int[] stop = stop(door);
                if (stop == null) continue;
                paveSegment(frontage(door), stop, DOOR_WIDTH, cells);
            }
            for (Map.Entry<Long, Boolean> entry : cells.entrySet()) {
                this.laneCells.add(new Cell((int) (entry.getKey() >> 32), (int) (long) entry.getKey(),
                        entry.getValue()));
            }
            this.lanesCut = true;
            this.stage = 3;
            return false;
        }

        /**
         * Where a lane runs for a door: the strip outside the piece's own frontage, on the side the door faces.
         * <p>
         * Set back {@link #LANE_CLEAR} past the wall, so a five-wide lane's kerb stands on open ground rather than
         * against the piece. The doorway's own column is kept across, clamped inside the frontage, so every door of a
         * piece opens onto its own length of street.
         */
        @Nullable
        private int[] stop(Front door) {
            int[] frontage = frontage(door);
            int x = frontage[0] + door.facing().getStepX() * LANE_CLEAR;
            int z = frontage[1] + door.facing().getStepZ() * LANE_CLEAR;
            if (x < lowX + 1 || x >= lowX + this.wide - 1 || z < lowZ + 1 || z >= lowZ + this.deep - 1) return null;
            return new int[]{x, z};
        }

        /** The column just outside a piece's wall, in the way its door faces, level with the door. */
        private int[] frontage(Front door) {
            int[] box = door.box();
            int x = door.x();
            int z = door.z();
            switch (door.facing()) {
                case EAST -> x = box[0] + box[2];
                case WEST -> x = box[0] - 1;
                case NORTH -> z = box[1] - 1;
                default -> z = box[1] + box[3];
            }
            if (door.facing().getAxis() == Direction.Axis.X) {
                z = Math.max(box[1], Math.min(z, box[1] + box[3] - 1));
            } else {
                x = Math.max(box[0], Math.min(x, box[0] + box[2] - 1));
            }
            return new int[]{x, z};
        }

        private int[] gate(int[] fromPin) {
            return new int[]{PIN.getX() + fromPin[0], PIN.getZ() + fromPin[1]};
        }

        /** Paints one column of a lane: the ground's own top takes the surface, and the air above it is cleared. */
        private boolean pave(ServerLevel level) {
            if (this.painted >= this.laneCells.size()) return true;
            Cell cell = this.laneCells.get(this.painted++);
            if (!level.hasChunkAt(new BlockPos(cell.x(), PIN.getY(), cell.z()))) return false;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cell.x(), cell.z()) - 1;
            if (top <= level.getMinY()) return false;
            BlockPos at = new BlockPos(cell.x(), top, cell.z());
            BlockState under = level.getBlockState(at);
            if (!under.getFluidState().isEmpty()) return false;
            BlockState surface = cell.kerb() ? Blocks.STONE_BRICKS.defaultBlockState()
                    : Blocks.GRAVEL.defaultBlockState();
            if (!under.equals(surface)) level.setBlock(at, surface, 2 | 16);
            if (level.getBlockState(at.below()).isAir()) {
                level.setBlock(at.below(), Blocks.STONE.defaultBlockState(), 2 | 16);
            }
            for (int up = 1; up <= 2; up++) {
                BlockPos air = at.above(up);
                if (!level.getBlockState(air).isAir()) level.setBlock(air, Blocks.AIR.defaultBlockState(), 2 | 16);
            }
            return false;
        }

        /** Gives the ground back: the ribbon is up, so nothing needs the chunks held for it. */
        private void release(ServerLevel level) {
            for (int at = 0; at < groundChunks(); at++) {
                level.setChunkForced(chunkX(at), chunkZ(at), false);
            }
        }
    }

    /** Whether a column is inside a plot's own box, with the lane's clearance round it. */
    private static boolean insideAny(List<int[]> walls, int x, int z) {
        for (int[] wall : walls) {
            if (x >= wall[0] - LANE_CLEAR && x < wall[0] + wall[2] + LANE_CLEAR
                    && z >= wall[1] - LANE_CLEAR && z < wall[1] + wall[3] + LANE_CLEAR) return true;
        }
        return false;
    }

    /** The heights a lane walk reads, one answer a column: the ground as it stands, not the plan's. */
    private static final class Ground {
        private final ServerLevel level;
        private final int lowX;
        private final int lowZ;
        private final int wide;
        private final int deep;
        private final int[] heights;

        private Ground(ServerLevel level, int lowX, int lowZ, int wide, int deep) {
            this.level = level;
            this.lowX = lowX;
            this.lowZ = lowZ;
            this.wide = wide;
            this.deep = deep;
            this.heights = new int[wide * deep];
            Arrays.fill(this.heights, Integer.MIN_VALUE);
        }

        private int at(int index) {
            int cached = this.heights[index];
            if (cached != Integer.MIN_VALUE) return cached;
            int height = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    lowX + index % this.wide, lowZ + index / this.wide);
            this.heights[index] = height;
            return height;
        }
    }

    /**
     * A lane between two columns, over the town: eight ways, no cutting a corner, and a price on every step up or down.
     * <p>
     * The walk is over the site's own rectangle, so its answer is a line the lane can be paved along. A column inside a
     * plot, inside the hall's box, or off the site is a wall - which is how a lane is kept out of the byre and out of the
     * hall rather than by a hand drawing the line where they are not.
     *
     * @return the columns from here to there, both ends included, or null when the town walls it off
     */
    @Nullable
    private static List<int[]> walk(boolean[] blocked, Ground ground, int[] from, int[] to) {
        int wide = ground.wide;
        int deep = ground.deep;
        int startX = from[0] - ground.lowX;
        int startZ = from[1] - ground.lowZ;
        int endX = to[0] - ground.lowX;
        int endZ = to[1] - ground.lowZ;
        if (startX < 0 || startX >= wide || startZ < 0 || startZ >= deep) return null;
        if (endX < 0 || endX >= wide || endZ < 0 || endZ >= deep) return null;
        int start = startZ * wide + startX;
        int end = endZ * wide + endX;
        if (blocked[start] || blocked[end]) return null;
        int[] cost = new int[wide * deep];
        int[] came = new int[wide * deep];
        Arrays.fill(cost, Integer.MAX_VALUE);
        Arrays.fill(came, -1);
        cost[start] = 0;
        PriorityQueue<long[]> open = new PriorityQueue<>(Comparator.comparingLong(node -> node[0]));
        open.add(new long[]{heuristic(startX, startZ, endX, endZ), start});
        int[] stepX = {1, -1, 0, 0, 1, 1, -1, -1};
        int[] stepZ = {0, 0, 1, -1, 1, -1, 1, -1};
        while (!open.isEmpty()) {
            int at = (int) open.poll()[1];
            if (at == end) break;
            int x = at % wide;
            int z = at / wide;
            for (int way = 0; way < 8; way++) {
                int nx = x + stepX[way];
                int nz = z + stepZ[way];
                if (nx < 0 || nx >= wide || nz < 0 || nz >= deep) continue;
                int next = nz * wide + nx;
                if (blocked[next]) continue;
                boolean diagonal = stepX[way] != 0 && stepZ[way] != 0;
                if (diagonal && (blocked[z * wide + nx] || blocked[nz * wide + x])) continue;
                int rise = Math.abs(ground.at(next) - ground.at(at));
                int price = cost[at] + (diagonal ? 14 : 10) + rise * 8;
                if (price >= cost[next]) continue;
                cost[next] = price;
                came[next] = at;
                open.add(new long[]{price + heuristic(nx, nz, endX, endZ), next});
            }
        }
        if (came[end] < 0 && end != start) return null;
        List<int[]> back = new ArrayList<>();
        for (int at = end; at >= 0; at = came[at]) {
            back.add(new int[]{ground.lowX + at % wide, ground.lowZ + at / wide});
            if (at == start) break;
        }
        List<int[]> out = new ArrayList<>(back.size());
        for (int at = back.size() - 1; at >= 0; at--) out.add(back.get(at));
        return straighten(out);
    }

    /** Octile distance: the walk's own steps priced, so the search aims rather than floods. */
    private static long heuristic(int x, int z, int toX, int toZ) {
        int dx = Math.abs(x - toX);
        int dz = Math.abs(z - toZ);
        return 14L * Math.min(dx, dz) + 10L * Math.abs(dx - dz);
    }

    /** The walk's staircase with the runs in it kept and the bends left: a lane runs in legs, not in jogs. */
    private static List<int[]> straighten(List<int[]> path) {
        if (path.size() < 3) return path;
        List<int[]> out = new ArrayList<>();
        out.add(path.get(0));
        for (int at = 1; at + 1 < path.size(); at++) {
            int[] before = path.get(at - 1);
            int[] here = path.get(at);
            int[] after = path.get(at + 1);
            if (here[0] - before[0] != after[0] - here[0] || here[1] - before[1] != after[1] - here[1]) {
                out.add(here);
            }
        }
        out.add(path.get(path.size() - 1));
        return out;
    }

    /**
     * Paves one straight leg of a lane, a column across at a time, into the lane's own set of columns.
     * <p>
     * The kerb is the outer column either side, which is the reading of the pack's road tiles: gravel down the middle,
     * stone brick at the edges. A leg's width is measured across the way it runs, so a diagonal leg is a diagonal band
     * and a straight one is a straight band. Where two legs meet, the middle wins: a junction is paving, not a kerb, so
     * a lane's own turn does not read as a wall.
     */
    private static void paveSegment(int[] from, int[] to, int width, Map<Long, Boolean> cells) {
        int dx = Integer.signum(to[0] - from[0]);
        int dz = Integer.signum(to[1] - from[1]);
        if (dx == 0 && dz == 0) {
            cells.merge(key(from[0], from[1]), false, (was, now) -> was && now);
            return;
        }
        int acrossX = -dz;
        int acrossZ = dx;
        int half = width / 2;
        int x = from[0];
        int z = from[1];
        while (true) {
            for (int offset = -half; offset <= half; offset++) {
                boolean kerb = Math.abs(offset) == half;
                cells.merge(key(x + acrossX * offset, z + acrossZ * offset), kerb, (was, now) -> was && now);
            }
            if (x == to[0] && z == to[1]) break;
            x += dx;
            z += dz;
        }
    }

    private static long key(int x, int z) {
        return ((long) x << 32) | (z & 0xFFFFFFFFL);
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
