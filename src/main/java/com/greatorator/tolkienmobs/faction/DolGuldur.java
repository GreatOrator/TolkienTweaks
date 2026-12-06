package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
 * <b>How it comes to stand.</b> It stands itself, the way the Carrock and the Gundabad gate do: {@link #autospawn} runs
 * as the server comes up, takes that pin, and lays the pieces from it when this world has no note of the fortress - so a
 * world made after this ships holds Dol Guldur without a command being typed. The note is written beside the cut in the
 * save's own folder once the pieces are down, and every start after that reads it and does nothing. Laying is a write
 * of the cut's own blocks and nothing besides - the pieces carry no air - so a world whose note is missing, or whose
 * pin has been moved, is laid again rather than cut about.
 * <p>
 * <b>What the first start pays.</b> The box is 224 by 224, so the fourteen by fourteen chunks under it are generated to
 * take the blocks: {@link CutCommands#lay} asks for a chunk before it writes into it, and a chunk that is not loaded
 * cannot take a block. That is the one-time cost of a world nobody has walked, and every start after it is a read of
 * one line.
 * <p>
 * <b>What is not here: the clear and the drape.</b> Those are the two hand passes at the corner, and they stay hand
 * work. The clear cuts the country off the build's own top and its own trees out of the bank, and the drape grades the
 * ring from the cut's edge out thirty-two blocks; between them they reach about three hundred and twenty chunks and
 * write well over a million blocks. A start event is not the place for that - the towns do their own raising on a chunk
 * ticket over minutes for exactly this reason - so a fresh world holds the cut with the country standing round it as
 * the drawing made it, up to thirteen blocks above the cut's edge in the columns measured here, until somebody asks
 * for the two passes.
 * <p>
 * <b>What was cut.</b> Boxed by four ammolite markers in the {@code Dol Guldur} save's overworld, all at y 50: 912 and
 * 1135 across, 880 and 1103 south. Everything inside the markers and above their course is kept and nothing below it
 * is, so the cut carries the hill the fortress stands on - 224 by 110 by 224, 1,005,407 cells in 33 pieces of 48, with
 * a {@code deck 39} line that tells the drape the build's rim is its own ground. Its palette, its wood and its ground
 * are the mod's own; see {@code docs/dolguldur.md}.
 */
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

    /** Where this world's note about the fortress lives: beside its cut, in the save's own folder. */
    private static final String MARKER = "_stands.txt";

    /** A world's note about the fortress: the corner it is planted on, and the cut it was made from. */
    private record Note(BlockPos corner, String fingerprint) {
    }

    /**
     * Stands the fortress at its pin if this world does not already hold it.
     * <p>
     * Read at the server's start, before anybody has walked here. The note answers whether the fortress is there, so
     * only a world without one has the pieces laid - which is the first start of a world, and the case the whole build
     * is shipped for.
     *
     * @return how many pieces were laid, or nothing when the fortress already stands or there is nothing to lay
     */
    public static int autospawn(MinecraftServer server) {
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
        try {
            for (CutCommands.Part part : parts) {
                CutCommands.lay(level, NAME, part, base);
            }
        } catch (IOException unreadable) {
            LOGGER.warn("Dol Guldur: the fortress could not be laid: {}", unreadable.getMessage());
            return 0;
        }
        write(level, base, fingerprint);
        LOGGER.info("Dol Guldur: stood at {}, {} pieces of the {} cut, {} by {} by {} from its low north-west corner",
                base.toShortString(), parts.size(), fingerprint, WIDE, HEIGHT, DEEP);
        return parts.size();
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
