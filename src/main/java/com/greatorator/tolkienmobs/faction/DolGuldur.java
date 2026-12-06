package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Dol Guldur: the fortress in the southern Mirkwood, cut and shipped, and stood by the world at its own corner.
 * <p>
 * It is not a template but a cut - thirty-three pieces and a {@code dolguldur.parts} table, in the jar at
 * {@code /data/tolkienmobs/structure/dolguldur/}, in the shape {@link CutCommands} already reads. That is what makes it
 * ready to place: {@code /tmcut table dolguldur}, {@code /tmcut place}, {@code /tmcut clear} and {@code /tmcut drape}
 * all work in any world off the jar alone, and the same folder is what the world's own pass reads when it stands the
 * fortress by itself.
 * <p>
 * <b>The anchor is the cut's own low corner</b> - its north-west bottom block, the corner the table measures its
 * offsets from. The table starts at 0, 0, 0, so the block a placement names is that corner, and the build runs
 * {@link #WIDE} east, {@link #HEIGHT} up and {@link #DEEP} south of it. The pin in {@link Pins} under {@link #NAME} is
 * that same corner, which is why the site the owner gave is one coordinate and not a box: 9,200, 133, -712, the block
 * that centres the cut's middle column on the summit of the drawn mound at 9,312, -600.
 * <p>
 * <b>How it comes to stand.</b> It stands itself, the way the Shire's village does: {@link #autospawn} runs as the
 * server comes up, takes that pin, and starts a pass that lays the pieces, clears the country out of the footprint and
 * dresses the ground round it - the three commands the owner was typing by hand, in the order they have to run. A
 * world with a note under the pin's corner and this cut's fingerprint is left alone; the note is written when the last
 * of the three ends, so a world that stops half way raises the whole fortress again rather than believing a half-laid
 * one is whole.
 * <p>
 * <b>Why the pass is stepped and not done in the start.</b> The box is 224 by 224, so the lay is 196 chunks and the
 * join reaches thirty-two blocks out again - three hundred and forty-two chunks under the whole pass, and well over a
 * million blocks written. {@link CutCommands#lay} and {@link CutCommands#clearColumns} both ask the level for a chunk
 * before they write into it, and a chunk that is not loaded is generated there and then, so the same work inside the
 * start event would generate all of that on the thread still loading the world and say nothing in the log until it was
 * over. The Shire's raising measured that shape in its own first attempt: a single write into 1,326 fresh chunks held a
 * tick for forty-three seconds. So the ground is asked for with tickets a chunk a tick, the pieces go down a piece a
 * tick, the clear runs a band of 200 columns a tick through the same {@link CutCommands#clearColumns} the command uses,
 * and the drape is {@link Dressing#begin}'s own job stepped a step a tick - all of it inside {@link #BUDGET_MS} of a
 * tick. The fortress is up in about a thousand ticks, a minute or so, and the world keeps its twenty milliseconds the
 * whole time.
 * <p>
 * <b>The join is the command's join, at the command's reach.</b> The ring is dressed at {@link CutCommands#reach} -
 * the short bank of {@link CutCommands#GROUND_REACH}, because {@code dolguldur.parts} opens with {@code deck 39} and
 * says its own edge is ground - so the pass and {@code /tmcut drape} read one rule and lay one shape.
 * <p>
 * <b>What a world with nobody on it does.</b> A dedicated server stops ticking its world after
 * {@code pause-when-empty-seconds} with no players, and this pass runs exactly when nobody is on. The pause is lifted
 * for its length and given back when the fortress stands, the way the Shire's pass does it; a server stopped mid-pass
 * gives it back as it goes.
 * <p>
 * <b>What was cut.</b> Boxed by four ammolite markers in the {@code Dol Guldur} save's overworld, all at y 50: 912 and
 * 1135 across, 880 and 1103 south. Everything inside the markers and above their course is kept and nothing below it
 * is, so the cut carries the hill the fortress stands on - 224 by 110 by 224, 1,005,407 cells in 33 pieces of 48. Its
 * palette, its wood and its ground are the mod's own; see {@code docs/dolguldur.md}.
 */
@EventBusSubscriber(modid = MODID)
public final class DolGuldur {
    private static final Logger LOGGER = LoggerFactory.getLogger(DolGuldur.class);

    /** The name the build is asked for by: its folder in the jar, its table, and what a pin or a page would call it. */
    public static final String NAME = "dolguldur";

    /** How much ground the cut covers: east, up, south, from its low corner. */
    public static final int WIDE = 224;
    public static final int HEIGHT = 110;
    public static final int DEEP = 224;

    /**
     * The low corner: where a placement's coordinate goes, and the block the owner gave for Arda's mound on 6 December
     * 2026. It centres the cut's middle column on the summit the drawing makes at 9,312, -600.
     */
    public static final BlockPos CORNER = new BlockPos(9200, 133, -712);

    /**
     * How much wall clock the pass may take from a tick, in milliseconds.
     * <p>
     * The world has fifty a tick at twenty ticks a second, and a server already behind has less. A quarter of one is
     * work nobody sees: the fortress is a one-time cost paid over about a thousand ticks. The same quarter the Shire's
     * pass takes, for the same reason.
     */
    private static final double BUDGET_MS = 5.0D;

    /** How many of the footprint's columns one unit of the clear works, as the Shire's pass counts them. */
    private static final int COLUMNS_PER_UNIT = 200;

    /** Where this world's note about the fortress lives: beside its cut, in the save's own folder. */
    private static final String MARKER = "_stands.txt";

    /** The pass in flight, or null when the fortress stands or nothing has been asked for. */
    @Nullable
    private static Standing standing = null;

    /** The pause-when-empty a dedicated server had before this pass lifted it, or -1 when it was not lifted. */
    private static int heldPause = -1;

    /** A world's note about the fortress: the corner it is planted on, and the cut it was made from. */
    private record Note(BlockPos corner, String fingerprint) {
    }

    /**
     * The fortress in the middle of standing: its cut, its corner, and how far through the four stages it is.
     * <p>
     * The stages are the three commands with the ground taken first: wait for the chunks, lay the pieces, clear the
     * country out of the footprint, dress the ring. The note is written when the last of them ends, so a world that
     * stops between two lays the whole fortress again on its next start.
     */
    private static final class Standing {
        private final List<CutCommands.Part> parts;
        /** The same pieces in the shape the shared drape reads: the city's, which is the shape every cut is dressed in. */
        private final List<CityCommands.Part> cityParts;
        private final BlockPos planted;
        private final CutCommands.Box box;
        /** The same box in the shared drape's shape, which is the one it lays its ring in. */
        private final CityCommands.Box cityBox;
        private final int deck;
        private final int reach;
        private final String fingerprint;
        /** The chunks the pass writes over, as a rectangle: the footprint and the ring the drape reaches into. */
        private final int chunkLowX;
        private final int chunkLowZ;
        private final int chunkWide;
        private final int chunkDeep;
        private CutCommands.Shape shape;
        private Dressing.Job dressing;
        /** 0 asking for ground, 1 laying, 2 clearing, 3 dressing. */
        private int stage;
        private int asked;
        private int piece;
        private int column;
        private int banked;
        private int ticks;

        private Standing(List<CutCommands.Part> parts, BlockPos planted, String fingerprint, int deck, int reach) {
            this.parts = parts;
            this.cityParts = CutCommands.cityParts(parts);
            this.planted = planted;
            this.box = CutCommands.Box.of(parts, planted);
            this.cityBox = CityCommands.Box.of(this.cityParts, planted);
            this.deck = deck;
            this.reach = reach;
            this.fingerprint = fingerprint;
            this.chunkLowX = (this.box.lowX() - reach) >> 4;
            this.chunkLowZ = (this.box.lowZ() - reach) >> 4;
            this.chunkWide = ((this.box.highX() + reach) >> 4) - this.chunkLowX + 1;
            this.chunkDeep = ((this.box.highZ() + reach) >> 4) - this.chunkLowZ + 1;
        }

        /** How many chunks of ground the whole pass is. */
        private int groundChunks() {
            return this.chunkWide * this.chunkDeep;
        }

        /** Which chunk of the rectangle the nth chunk of it is. */
        private int chunkX(int at) {
            return this.chunkLowX + at / this.chunkDeep;
        }

        private int chunkZ(int at) {
            return this.chunkLowZ + at % this.chunkDeep;
        }

        /**
         * One unit of the pass: a chunk of ground, a piece of the cut, a band of the footprint, or a step of the drape.
         *
         * @return whether the ground round the fortress is dressed, which is the pass's last word
         */
        private boolean step(ServerLevel level) throws IOException {
            if (this.stage == 0) {
                if (this.asked < groundChunks()) {
                    int at = this.asked++;
                    // A ticket is what generates a chunk on the game's own threads, and the level's own getChunk is what
                    // finishes it - its sections and its light. Asked for a chunk at a time, that finishing is paid a
                    // chunk's worth a tick; asked for as one box it is a single drain, and all of it lands on the thread
                    // that is still loading the world.
                    level.getChunkSource().updateChunkForced(new ChunkPos(chunkX(at), chunkZ(at)), true);
                    level.getChunk(chunkX(at), chunkZ(at));
                    return false;
                }
                this.stage = 1;
                return false;
            }
            if (this.stage == 1) {
                CutCommands.lay(level, NAME, this.parts.get(this.piece), this.planted);
                if (++this.piece < this.parts.size()) return false;
                this.stage = 2;
                return false;
            }
            if (this.stage == 2) {
                return clearBand(level);
            }
            return !dressing(level).step(level);
        }

        /** A band of the footprint cleared, exactly as {@code /tmcut clear} clears it. */
        private boolean clearBand(ServerLevel level) throws IOException {
            if (this.shape == null) this.shape = CutCommands.shape(level, NAME, this.parts);
            int total = this.shape.wide() * this.shape.deep();
            int upto = Math.min(total, this.column + COLUMNS_PER_UNIT);
            this.banked += CutCommands.clearColumns(level, this.planted, this.box, this.shape, this.column, upto)
                    .banked();
            this.column = upto;
            if (this.column < total) return false;
            this.stage = 3;
            LOGGER.info("Dol Guldur: the footprint is cleared - {} columns cut back to the build, {} of its edge kept a"
                    + " bank of the country", total, this.banked);
            return false;
        }

        /** The shared drape, opened on the first step of its stage and stepped a step a tick from there. */
        private Dressing.Job dressing(ServerLevel level) {
            if (this.dressing == null) {
                this.dressing = Dressing.begin(level, CutCommands.folder(level).resolve(NAME),
                        piece -> CutCommands.raw(level, NAME, piece), this.cityParts, this.planted, this.cityBox,
                        true, this.deck, this.reach);
            }
            return this.dressing;
        }

        /** Gives the ground back: the fortress is up, so nothing needs the chunks held for it. */
        private void release(ServerLevel level) {
            for (int at = 0; at < groundChunks(); at++) {
                level.setChunkForced(chunkX(at), chunkZ(at), false);
            }
        }
    }

    /**
     * Starts the pass that stands the fortress, if this world does not already hold it.
     * <p>
     * Read at the server's start, before anybody has walked here, and it writes nothing: the note answers whether the
     * fortress is there, and a world without one has a {@link Standing} opened for it which {@link #onServerTick} steps
     * a chunk, a piece and a band at a time. That is what keeps a lay, a clear and a drape over 342 chunks off the
     * thread that is still loading the world.
     *
     * @return how many pieces the pass will lay, or nothing when the fortress already stands or there is nothing to lay
     */
    public static int autospawn(MinecraftServer server) {
        if (standing != null) return 0;
        ServerLevel level = server.getLevel(TolkienDimensions.ARDA);
        if (level == null) {
            LOGGER.warn("Dol Guldur: this server has no {} level, so the fortress is not stood",
                    TolkienDimensions.ARDA.identifier());
            return 0;
        }
        BlockPos pin = Pins.at(level, NAME);
        if (pin == null) {
            // A build that quietly does nothing is a build nobody can find: a missing pin is a mistake in this file's
            // own table or a name that does not match it, and it says which.
            LOGGER.warn("Dol Guldur: there is no pin under \"{}\" in this world or in the source table, so the"
                    + " fortress is not stood", NAME);
            return 0;
        }
        String fingerprint = CutCommands.fingerprint(level, NAME);
        Note note = note(level);
        if (note != null && note.corner().equals(pin) && note.fingerprint().equals(fingerprint)) return 0;
        List<CutCommands.Part> parts;
        try {
            parts = CutCommands.parts(level, NAME);
        } catch (IOException unreadable) {
            LOGGER.warn("Dol Guldur: the cut could not be read, so the fortress is not laid: {}",
                    unreadable.getMessage());
            return 0;
        }
        if (parts.isEmpty()) {
            LOGGER.warn("Dol Guldur: there is no {} cut in the jar or in this world's own folder, so nothing is laid",
                    NAME);
            return 0;
        }
        BlockPos base = plantedAt(parts, pin);
        standing = new Standing(parts, base, fingerprint, CutCommands.deck(level, NAME),
                CutCommands.reach(level, NAME));
        holdAwake(server);
        LOGGER.info("Dol Guldur: raising the fortress at {} - {} chunks of ground to wait for, {} pieces, then the"
                + " footprint, then the ring at {}, at most {} ms a tick", base.toShortString(),
                standing.groundChunks(), parts.size(), CutCommands.reach(level, NAME), BUDGET_MS);
        return parts.size();
    }

    /**
     * One tick of the pass: a chunk of ground, a piece, a band of columns or a step of the drape, until the budget is
     * spent.
     * <p>
     * Called from the server's own tick, after it, so the world has already been ticked. The note is written when the
     * ring is dressed and the tickets are given back with it; a pass that fails on an unreadable piece releases its
     * ground and drops, so the next start raises the fortress again instead of standing half of it forever.
     */
    public static void onServerTick(MinecraftServer server) {
        Standing work = standing;
        if (work == null) return;
        ServerLevel level = server.getLevel(TolkienDimensions.ARDA);
        if (level == null) return;
        long started = System.nanoTime();
        try {
            boolean done = false;
            while (!done) {
                done = work.step(level);
                if (elapsedMs(started) >= BUDGET_MS) break;
            }
            work.ticks++;
            if (!done) return;
            standing = null;
            work.release(level);
            write(level, work.planted, work.fingerprint);
            releaseAwake(server);
            LOGGER.info("Dol Guldur: the fortress stands at {} in {} ticks ({} s), {} pieces of the {} cut, its"
                    + " footprint cleared and the ring dressed at {}", work.planted.toShortString(), work.ticks,
                    String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D), work.parts.size(), work.fingerprint,
                    work.reach);
        } catch (IOException unreadable) {
            LOGGER.warn("Dol Guldur: the fortress could not be raised: {}", unreadable.getMessage());
            work.release(level);
            standing = null;
            releaseAwake(server);
        }
    }

    /** A server stopped with a pass half done gives its pause and its tickets back before it goes. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        Standing work = standing;
        standing = null;
        ServerLevel level = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (work != null && level != null) work.release(level);
        releaseAwake(event.getServer());
    }

    /**
     * Lifts the server's own pause for the length of the pass, and why it has to.
     * <p>
     * A dedicated server stops ticking its world once nobody has been on it for {@code pause-when-empty-seconds}, and
     * this pass runs at a start, before anybody has logged in. The Shire's raising measured the result on a server with
     * the property at five seconds: the log read {@code Server empty for 5 seconds, pausing} part way through, and the
     * pass never took another step, because the paused branch of the tick returns before the tick event the pass is
     * stepped from. So the setting is moved for the pass's length and put back the moment it ends - the file it lives
     * in is changed twice and ends as it began.
     */
    private static void holdAwake(MinecraftServer server) {
        if (heldPause >= 0) return;
        if (!(server instanceof DedicatedServer dedicated)) return;
        int seconds = dedicated.pauseWhenEmptySeconds();
        if (seconds <= 0) return;
        heldPause = seconds;
        dedicated.setPauseWhenEmptySeconds(0);
        LOGGER.info("Dol Guldur: this server pauses when empty after {} s, which is shorter than the pass; the pause is"
                + " lifted until the fortress stands", seconds);
    }

    /** Gives the server its pause back, if this pass took it. */
    private static void releaseAwake(MinecraftServer server) {
        if (heldPause < 0) return;
        int seconds = heldPause;
        heldPause = -1;
        if (!(server instanceof DedicatedServer dedicated)) return;
        dedicated.setPauseWhenEmptySeconds(seconds);
        LOGGER.info("Dol Guldur: the server's pause when empty is back to {} s", seconds);
    }

    private static double elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0D;
    }

    /**
     * Where the pieces go for a corner that was named: the same corner the command means.
     * <p>
     * A table that starts its offsets at zero lands its low corner on the block named, and one that starts them forty
     * blocks in lands it forty short - the rule {@code /tmcut place} already plants by, kept here so the world's own
     * pass and a hand's command cannot disagree about which block the pin is.
     */
    private static BlockPos plantedAt(List<CutCommands.Part> parts, BlockPos pointed) {
        int lowX = parts.stream().mapToInt(CutCommands.Part::dx).min().orElse(0);
        int lowY = parts.stream().mapToInt(CutCommands.Part::dy).min().orElse(0);
        int lowZ = parts.stream().mapToInt(CutCommands.Part::dz).min().orElse(0);
        return new BlockPos(pointed.getX() - lowX, pointed.getY() - lowY, pointed.getZ() - lowZ);
    }

    /**
     * This world's note about the fortress, or null when it has none it can read.
     * <p>
     * The note answers three questions for nothing: is it this dimension, is it this corner, and is it this cut - the
     * fingerprint being the piece count and a hash of the table, so a re-cut that moved a piece or added one answers
     * differently and the world raises the build it was shipped with.
     */
    @Nullable
    private static Note note(ServerLevel level) {
        Path marker = marker(level);
        if (!Files.isRegularFile(marker)) return null;
        try {
            String[] fields = Files.readString(marker).trim().split(" ");
            if (fields.length < 5) return null;
            if (!fields[0].equals(level.dimension().identifier().toString())) return null;
            return new Note(new BlockPos(Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[3])), fields[4]);
        } catch (IOException | NumberFormatException unreadable) {
            return null;
        }
    }

    /** Writes the note that says the fortress stands, so the next start leaves it alone. */
    private static void write(ServerLevel level, BlockPos planted, String fingerprint) {
        try {
            Path marker = marker(level);
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, level.dimension().identifier() + " " + planted.getX() + " " + planted.getY() + " "
                    + planted.getZ() + " " + fingerprint);
        } catch (IOException unwritable) {
            LOGGER.warn("Dol Guldur: the fortress stands, but that could not be written: {}", unwritable.getMessage());
        }
    }

    /** Where this world's note about the fortress lives: beside its cut, in the save's own folder. */
    private static Path marker(ServerLevel level) {
        return CutCommands.folder(level).resolve(NAME).resolve(MARKER);
    }

    private DolGuldur() {
    }
}
