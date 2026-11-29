package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Rotation;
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
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Michel Delving, raised on the ground the drawing actually puts under it.
 * <p>
 * The town is not a cut: it is nineteen templates placed at chosen corners, turned where the site wants them turned -
 * four gates, two hedge runs and every house - and each at its own surveyed height. So the plan is a file rather than a
 * folder of cut pieces: {@code data/tolkienmobs/structure/micheldelving/micheldelving.plots}, written by {@code
 * tools/michel_plots.py --write-plan}, one line a piece with its corner from the pin, its {@code dy} from the pin's own
 * block and its quarter turns. The dy is the survey's own work: {@code tools/michel_survey.py} reads the ground under
 * every plot out of the drawing ({@code ArdaMap.sample}, one block to the sample) and the plot table sets the block a
 * piece stands on into the ground's own top course, so the town's floors stand level with its lanes instead of on one
 * column's height.
 * <p>
 * This is the first stage of the assembly and it lays the town and nothing else: the lanes and the square, the houses,
 * the gates and the hedge, each piece with its chunks made first and one piece a tick at the same budget a raise gets.
 * It writes the note that says the plan has been laid, so a second start does not lay it again, and it leaves the
 * country where the country is. What it does not yet do is the ground: the clear that takes the country out of the
 * footprint, the drape that settles the ring to the town's outline, the mill's basin and the Town Hole's flank. A
 * template carries only its own blocks, so where the drawing stands over a piece's floor the piece is interred until
 * that pass exists; that is the next stage, and it is written down in {@code docs/next-up.md}.
 * <p>
 * Nothing has to be asked for: a world holds the town as soon as a player walks within {@link #REACH} of the site, and
 * {@code /micheldelving raise} asks for it at any time. {@code /micheldelving plan} says what the plan holds without
 * laying a block of it. The pin is {@link Pins}'s own {@code micheldelving} entry, so a world that moves the town moves
 * every piece with it.
 */
@EventBusSubscriber(modid = MODID)
public final class MichelDelving {
    private static final Logger LOGGER = LoggerFactory.getLogger(MichelDelving.class);

    /** The town's name: its pin in {@link Pins}, and the folder its templates and its plan are in. */
    public static final String NAME = "micheldelving";
    /** The plan: one line a piece, the surveyed ground worked into each dy by {@code tools/michel_plots.py}. */
    private static final String PLAN = "/data/tolkienmobs/structure/" + NAME + "/micheldelving.plots";
    /** Where the templates are in the jar: the plan names them without the folder. */
    private static final String TEMPLATES = NAME + "/";
    /** How much wall clock the pass may take from a tick, in milliseconds: the town's own budget. */
    private static final double BUDGET_MS = 5.0D;
    /**
     * How near a player has to be to the site for the town to be raised, in blocks.
     * <p>
     * Measured from the footprint rather than from the pin, as the village's and the town's are: the bound is 384 by
     * 320, and a player standing at one wall is not far from the other.
     */
    private static final int REACH = 224;
    /** How long after a start the pass waits before it will touch anything: a start is busy enough as it is. */
    private static final int GRACE_TICKS = 200;
    /** The note beside the cut: what plan, at what pin, in what version, so a world knows the town is up. */
    private static final String MARKER = "_stands.txt";
    /**
     * The version of this pass, as a number a hand bumps when it changes.
     * <p>
     * The note's fingerprint answers for the plan; this answers for the code that lays it, so a fix to the pass reaches
     * a world that already holds the town. One is the first: nothing has been raised under these rules yet.
     */
    private static final int PLAN_VERSION = 1;

    /** The plan, read once from the jar: it does not change in a session. */
    private static Plan plan;
    /** The town being raised, or null when there is one standing or nothing to raise. */
    @Nullable
    private static Standing standing;

    private MichelDelving() {
    }

    /** One piece of the plan: the template, the block of the pin its own corner goes on, and its turn. */
    record Piece(String name, int dx, int dy, int dz, Rotation turn) {
    }

    /**
     * The plan as the assembly lays it: the site's box round the pin, every piece in the order the pass lays them, and
     * the fingerprint that says whether the plan has changed since a world laid it.
     */
    record Plan(int siteX, int siteZ, int wide, int deep, List<Piece> pieces, String fingerprint) {
    }

    /**
     * Reads the plan, once.
     * <p>
     * The first line is the site's own box from the pin, so the reach reads the footprint and not a constant; every
     * other line is a piece. Comments and blank lines are the file's own, which is what makes it a plan a person can
     * read rather than a table only the tool can.
     */
    private static Plan plan() throws IOException {
        if (plan != null) return plan;
        try (InputStream in = MichelDelving.class.getResourceAsStream(PLAN)) {
            if (in == null) throw new IOException("no plan at " + PLAN);
            List<String> lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines().toList();
            int[] site = null;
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
                if (fields.length < 5) continue;
                pieces.add(new Piece(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[3]), turn(Integer.parseInt(fields[4]))));
            }
            if (site == null) throw new IOException("the plan has no site line");
            if (pieces.isEmpty()) throw new IOException("the plan has no pieces");
            plan = new Plan(site[0], site[1], site[2], site[3], List.copyOf(pieces),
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

    /**
     * Lays one piece at its plan corner, in its plan turn.
     * <p>
     * The chunks are made first, as a cut's are: a chunk that is not loaded cannot take blocks. The box is clipped to
     * the sky it stands under rather than trusted to fit it, so a block written above the ceiling is dropped with the
     * rest of its piece's top instead of being asked for. Flags 2|16 tell the clients and do not run the shape updates:
     * a town is a build and not a circuit, and every shape update asks the level for the neighbour it stands against.
     */
    private static void lay(ServerLevel level, Piece piece, BlockPos pin) throws IOException {
        Identifier id = Identifier.fromNamespaceAndPath(MODID, TEMPLATES + piece.name());
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) throw new IOException("no template at " + id);
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) return;
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90
                || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        BlockPos at = pin.offset(piece.dx(), piece.dy(), piece.dz());
        for (int dx = 0; dx < wide; dx += 16) {
            for (int dz = 0; dz < deep; dz += 16) {
                level.getChunk((at.getX() + dx) >> 4, (at.getZ() + dz) >> 4);
            }
        }
        if (at.getY() >= level.getMaxY()) return;
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(piece.turn());
        settings.setBoundingBox(new BoundingBox(at.getX(), Math.max(at.getY(), level.getMinY()), at.getZ(),
                at.getX() + wide - 1, Math.min(at.getY() + size.getY() - 1, level.getMaxY() - 1),
                at.getZ() + deep - 1));
        template.placeInWorld(level, at, at, settings, level.getRandom(), 2 | 16);
    }

    /** Whether this world has laid the town: the note names this pin, this plan and this pass. */
    public static boolean complete(ServerLevel level) {
        BlockPos pin = Pins.at(level, NAME);
        if (pin == null) return false;
        try {
            return complete(level, pin, plan());
        } catch (IOException unreadable) {
            return false;
        }
    }

    private static boolean complete(ServerLevel level, BlockPos pin, Plan read) {
        Path marker = marker(level);
        if (!Files.isRegularFile(marker)) return false;
        try {
            String[] fields = Files.readString(marker).trim().split("\\s+");
            if (fields.length < 6) return false;
            return fields[0].equals(level.dimension().identifier().toString())
                    && Integer.parseInt(fields[1]) == pin.getX()
                    && Integer.parseInt(fields[2]) == pin.getY()
                    && Integer.parseInt(fields[3]) == pin.getZ()
                    && fields[4].equals(read.fingerprint())
                    && Integer.parseInt(fields[5]) == PLAN_VERSION;
        } catch (IOException | NumberFormatException unreadable) {
            return false;
        }
    }

    /**
     * Begins raising the town if this world does not already hold it.
     *
     * @return the town being raised, or null when it already stands or there is nothing to raise
     */
    @Nullable
    private static Standing autospawn(MinecraftServer server) {
        if (standing != null) return standing;
        ServerLevel level = server.getLevel(TolkienDimensions.ARDA);
        if (level == null) return null;
        BlockPos pin = Pins.at(level, NAME);
        if (pin == null) {
            LOGGER.warn("Michel Delving: no pin, so there is no ground to lay the town on");
            return null;
        }
        Plan read;
        try {
            read = plan();
        } catch (IOException unreadable) {
            LOGGER.warn("Michel Delving: {} - nothing is laid", unreadable.getMessage());
            return null;
        }
        if (complete(level, pin, read)) return null;
        standing = new Standing(read, pin, server.getTickCount());
        LOGGER.info("Michel Delving: {} pieces on the surveyed ground are to be laid at {}, when somebody is within"
                + " {} blocks", read.pieces().size(), pin.toShortString(), REACH);
        return standing;
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(NAME)
                .requires(source -> Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source))
                .then(Commands.literal("raise").executes(MichelDelving::raiseNow))
                .then(Commands.literal("plan").executes(MichelDelving::planNow)));
    }

    /** Lays the town now, wherever the players are, at the same budget a tick. */
    private static int raiseNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Standing work = autospawn(source.getServer());
        if (work == null) {
            source.sendFailure(Component.literal("Michel Delving already stands here, or its plan could not be"
                    + " read."));
            return 0;
        }
        work.found = true;
        int pieces = work.plan.pieces().size();
        source.sendSuccess(() -> Component.literal("Raising Michel Delving: " + pieces + " pieces on the surveyed"
                + " ground, at most " + BUDGET_MS + " ms a tick. The country is not cleared and the ground is not"
                + " dressed yet."), true);
        return pieces;
    }

    /** Says what the plan holds without laying a block of it. */
    private static int planNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        try {
            Plan read = plan();
            BlockPos pin = Pins.at(source.getLevel(), NAME);
            String where = pin == null ? "no pin" : pin.toShortString();
            source.sendSuccess(() -> Component.literal("Michel Delving: " + read.pieces().size() + " pieces over "
                    + read.wide() + " by " + read.deep() + " from " + where + ", plan " + read.fingerprint()
                    + ", pass " + PLAN_VERSION + (complete(source.getLevel()) ? " - standing" : " - not laid")), false);
            return read.pieces().size();
        } catch (IOException unreadable) {
            source.sendFailure(Component.literal("The plan could not be read: " + unreadable.getMessage()));
            return 0;
        }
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
            // A hand's ask is taken at once; the world's own waits for the start to settle and for somebody to be near.
            if (!work.found && event.getServer().getTickCount() < work.grace) return;
            if (!work.found && !watched(level, work)) return;
            work.began = event.getServer().getTickCount();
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
                note(level, work.pin, work.plan);
                LOGGER.info("Michel Delving: the town stands at {} - {} pieces in {} ticks ({} s), nothing cleared"
                                + " and nothing dressed yet", work.pin.toShortString(),
                        work.plan.pieces().size(), work.ticks,
                        String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D));
            }
        } catch (IOException unreadable) {
            LOGGER.warn("Michel Delving: the town could not be laid: {}", unreadable.getMessage());
            standing = null;
        }
    }

    /** Whether anybody is near enough, measured from the footprint rather than from the pin. */
    private static boolean watched(ServerLevel level, Standing work) {
        for (ServerPlayer player : level.players()) {
            BlockPos at = player.blockPosition();
            int dx = Math.max(0, Math.max(work.lowX - at.getX(), at.getX() - work.highX));
            int dz = Math.max(0, Math.max(work.lowZ - at.getZ(), at.getZ() - work.highZ));
            if (Math.hypot(dx, dz) <= REACH) return true;
        }
        return false;
    }

    private static double elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0D;
    }

    /** The town in the middle of being raised: its plan, its pin, the site's box, and how far through it is. */
    private static final class Standing {
        private final Plan plan;
        private final BlockPos pin;
        private final int lowX;
        private final int lowZ;
        private final int highX;
        private final int highZ;
        /** The tick the world's own ask may begin on, so a start is not spent laying a town. */
        private final int grace;
        private int piece;
        private int ticks;
        /** The tick the pass began on, -1 until it does. */
        private int began = -1;
        /** Whether a hand asked for it, rather than a player being near. */
        private boolean found;

        private Standing(Plan plan, BlockPos pin, int tick) {
            this.plan = plan;
            this.pin = pin;
            this.lowX = pin.getX() + plan.siteX();
            this.lowZ = pin.getZ() + plan.siteZ();
            this.highX = this.lowX + plan.wide() - 1;
            this.highZ = this.lowZ + plan.deep() - 1;
            this.grace = tick + GRACE_TICKS;
        }

        /** One piece; true when the whole town is up. */
        private boolean step(ServerLevel level) throws IOException {
            lay(level, this.plan.pieces().get(this.piece), this.pin);
            return ++this.piece >= this.plan.pieces().size();
        }
    }

    /** Where this world's note about the town lives: beside its cuts, in the save's own folder. */
    private static Path marker(ServerLevel level) {
        return CutCommands.folder(level).resolve(NAME).resolve(MARKER);
    }

    /** Writes the note that says what the town was laid on, so the next start does not lay it again. */
    private static void note(ServerLevel level, BlockPos pin, Plan read) {
        try {
            Path marker = marker(level);
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, level.dimension().identifier() + " " + pin.getX() + " " + pin.getY()
                    + " " + pin.getZ() + " " + read.fingerprint() + " " + PLAN_VERSION);
        } catch (IOException unwritable) {
            LOGGER.warn("Michel Delving: the town stands, but that could not be written: {}",
                    unwritable.getMessage());
        }
    }
}
