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
 * ready to place: {@code /tmcut table dolguldur} and {@code /tmcut place dolguldur <corner>} work in any world off the
 * jar alone, and the same folder is what the world's own pass reads when it stands the fortress by itself.
 * <p>
 * <b>The anchor is the cut's own low corner</b> - its north-west bottom block, the corner the table measures its
 * offsets from. The table starts at 0, 0, 0, so the block a placement names is that corner, and the build runs
 * {@link #WIDE} east, {@link #HEIGHT} up and {@link #DEEP} south of it. The pin in {@link Pins} under {@link #NAME} is
 * that same corner, which is why the site the owner gave is one coordinate and not a box: 9,200, 133, -712, the block
 * that centres the cut's middle column on the summit of the drawn mound at 9,312, -600.
 * <p>
 * <b>How it comes to stand.</b> It stands itself, the way the Shire's village and the Carrock do: {@link #autospawn}
 * runs as the server comes up, takes that pin, and starts a pass that lays the pieces when this world has no note of the
 * fortress - so a world made after this ships holds Dol Guldur without a command being typed. The note is written beside
 * the cut in the save's own folder once the last piece is down, and every start after that reads it and does nothing.
 * Laying is a write of the cut's own blocks and nothing besides - the pieces carry no air - so a world whose note is
 * missing, or whose pin has been moved, is laid again rather than cut about.
 * <p>
 * <b>Why the pass is stepped and not done in the start.</b> The box is 224 by 224: fourteen by fourteen chunks, 196 of
 * them, and a million blocks. {@link CutCommands#lay} asks for a chunk before it writes into it, and a chunk that is not
 * loaded is generated there and then - so a lay made inside the start event generates all 196 on the thread that is
 * still loading the world, holds every one of them at once, and finishes, or does not, without a line in the log until
 * it does. The Shire's village was measured doing the same thing as one write and holding a tick for forty-three
 * seconds, and its answer is the one taken here: the ground is asked for and taken a chunk a tick, on the game's own
 * threads, and then a piece a tick, all of it inside {@link #BUDGET_MS} of a tick. The fortress is up in a few hundred
 * ticks - ten seconds or so - and the world keeps its twenty milliseconds the whole time. The start event now costs a
 * pin's read and a line in the log.
 * <p>
 * <b>What a world with nobody on it does.</b> A dedicated server stops ticking its world after
 * {@code pause-when-empty-seconds} with no players, and this pass runs exactly when nobody is on. The pause is lifted
 * for its length and given back when the fortress stands, the way the Shire's pass does it; a server stopped mid-pass
 * gives it back as it goes.
 * <p>
 * <b>What is not here: the clear and the drape.</b> Those are the two hand passes at the corner, and they stay hand
 * work - the clear cuts the country off the build's own top and its own trees out of the bank, and the drape grades the
 * ring thirty-two blocks out. Between them they reach about three hundred and twenty chunks and write well over a
 * million blocks, and neither has been written to be stepped yet. So a fresh world holds the cut with the country
 * standing round it as the drawing made it, up to thirteen blocks above the cut's edge in the columns measured here,
 * until somebody asks for the two passes.
 * <p>
 * <b>What was cut.</b> Boxed by four ammolite markers in the {@code Dol Guldur} save's overworld, all at y 50: 912 and
 * 1135 across, 880 and 1103 south. Everything inside the markers and above their course is kept and nothing below it
 * is, so the cut carries the hill the fortress stands on - 224 by 110 by 224, 1,005,407 cells in 33 pieces of 48, with
 * a {@code deck 39} line that tells the drape the build's rim is its own ground. Its palette, its wood and its ground
 * are the mod's own; see {@code docs/dolguldur.md}.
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
     * work nobody sees: the fortress is a one-time cost paid over a few hundred ticks. The same quarter the Shire's
     * pass takes, for the same reason.
     */
    private static final double BUDGET_MS = 5.0D;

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
     * The fortress in the middle of standing: its cut, its corner, and how far through the ground and the pieces it is.
     * <p>
     * Two stages, and they are the two costs: the ground the blocks go into, and the pieces themselves. The note is
     * written when the second ends, so a world that stops between them lays the cut again on its next start rather than
     * believing half a fortress is whole.
     */
    private static final class Standing {
        private final List<CutCommands.Part> parts;
        private final BlockPos planted;
        private final String fingerprint;
        /** The chunks the box stands over, as a rectangle: fourteen by fourteen for the 224 across and deep. */
        private final int chunkLowX;
        private final int chunkLowZ;
        private final int chunkWide;
        private final int chunkDeep;
        /** How far through the ground and the pieces the pass is. */
        private int asked;
        private int piece;
        private int ticks;

        private Standing(List<CutCommands.Part> parts, BlockPos planted, String fingerprint) {
            this.parts = parts;
            this.planted = planted;
            this.fingerprint = fingerprint;
            this.chunkLowX = planted.getX() >> 4;
            this.chunkLowZ = planted.getZ() >> 4;
            this.chunkWide = ((planted.getX() + WIDE - 1) >> 4) - this.chunkLowX + 1;
            this.chunkDeep = ((planted.getZ() + DEEP - 1) >> 4) - this.chunkLowZ + 1;
        }

        /** How many chunks of ground the fortress is laid over. */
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
         * One unit of the pass: a chunk of ground, or a piece of the cut.
         *
         * @return whether the last piece is down
         */
        private boolean step(ServerLevel level) throws IOException {
            if (this.asked < groundChunks()) {
                int at = this.asked++;
                // A ticket is what generates a chunk on the game's own threads, and the level's own getChunk is what
                // finishes it - its sections and its light. Asked for a chunk at a time, that finishing is paid a
                // chunk's worth a tick; asked for as one box it is a single drain, and the whole of it lands on the
                // thread that is still loading the world.
                level.getChunkSource().updateChunkForced(new ChunkPos(chunkX(at), chunkZ(at)), true);
                level.getChunk(chunkX(at), chunkZ(at));
                return false;
            }
            CutCommands.lay(level, NAME, this.parts.get(this.piece), this.planted);
            return ++this.piece >= this.parts.size();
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
     * a chunk and a piece at a time. That is what keeps a 196-chunk lay off the thread that is still loading the world.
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
        standing = new Standing(parts, base, fingerprint);
        holdAwake(server);
        LOGGER.info("Dol Guldur: raising the fortress at {} - {} chunks of ground to wait for, then {} pieces, at most"
                + " {} ms a tick", base.toShortString(), standing.groundChunks(), parts.size(), BUDGET_MS);
        return parts.size();
    }

    /**
     * One tick of the pass: a chunk of ground, or a piece, until the budget is spent.
     * <p>
     * Called from the server's own tick, after it, so the world has already been ticked. The note is written when the
     * last piece is down and the tickets are given back with it; a pass that fails on an unreadable piece releases its
     * ground and drops, so the next start lays the cut again instead of standing half a fortress forever.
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
            LOGGER.info("Dol Guldur: the fortress stands at {} in {} ticks ({} s), {} pieces of the {} cut",
                    work.planted.toShortString(), work.ticks,
                    String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D), work.parts.size(), work.fingerprint);
        } catch (IOException unreadable) {
            LOGGER.warn("Dol Guldur: the fortress could not be laid: {}", unreadable.getMessage());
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
     * differently and the world lays the build it was shipped with.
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
