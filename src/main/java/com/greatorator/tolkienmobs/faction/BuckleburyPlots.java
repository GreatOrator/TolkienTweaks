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
    /** The ring's reach when a plan does not name one: the number the tool writes into the plan's header. */
    private static final int HALL_RING = 12;
    /** How many bands of the site one step clears, a band being one block of its depth. */
    private static final int CLEAR_BAND = 8;
    /** How far over a column's top the site clear looks for the country's growth, in blocks. */
    private static final int CLEAR_REACH = 28;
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
                LOGGER.info("Bucklebury's ribbon stands at {} in {} ticks ({} s): {} rows of the plan",
                        PIN.toShortString(), work.ticks, String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D),
                        work.read().pieces().size());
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
            return ++this.piece >= this.read.pieces().size();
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
