package com.greatorator.tolkienmobs.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The recorded contour walls each world has already stood, by line name and dimension.
 * <p>
 * A recorded line is numbers, and a pass stands it when a player walks near - which is every session, so a wall that
 * stood last night was laid again on the next visit. This is the note that keeps it to once a world: a line whose name
 * is written here is left alone, for good.
 */
final class ContourMarks extends SavedData {
    private static final String SAVE_DATA_NAME = "contour_marks";

    /** One line already stood: its name and the world it stands in. */
    public record Mark(String dim, String line) {
        public static final Codec<Mark> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("dim").forGetter(Mark::dim),
                Codec.STRING.fieldOf("line").forGetter(Mark::line)
        ).apply(instance, Mark::new));
    }

    public static final Codec<ContourMarks> CODEC = Mark.CODEC.listOf()
            .xmap(ContourMarks::fromMarks, ContourMarks::toMarks);

    public static final SavedDataType<ContourMarks> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", SAVE_DATA_NAME), ContourMarks::new, CODEC);

    private static final Set<String> MARKS = new LinkedHashSet<>();
    private static final ContourMarks NO_SERVER = new ContourMarks(false);

    /**
     * The instance a world with no note starts from. The clearing is the point: this set is static, so a player who
     * leaves one world and starts another in the same session would otherwise find the last world's walls written down
     * as stood. A world that has a file is cleared again by {@link #fromMarks} before it is filled.
     */
    private ContourMarks() {
        this(true);
    }

    private ContourMarks(boolean fresh) {
        super();
        if (fresh) MARKS.clear();
    }

    private static ContourMarks fromMarks(List<Mark> marks) {
        MARKS.clear();
        for (Mark mark : marks) MARKS.add(key(mark.dim(), mark.line()));
        return new ContourMarks(false);
    }

    private static List<Mark> toMarks(ContourMarks marks) {
        List<Mark> out = new ArrayList<>(MARKS.size());
        for (String key : MARKS) {
            int split = key.indexOf('|');
            out.add(new Mark(key.substring(0, split), key.substring(split + 1)));
        }
        return out;
    }

    private static String key(String dim, String line) {
        return dim + "|" + line;
    }

    private static String dimension(ServerLevel level) {
        return level.dimension().identifier().toString();
    }

    private static ContourMarks instance(ServerLevel level) {
        if (level.getServer() != null) {
            ServerLevel overworld = level.getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) return overworld.getDataStorage().computeIfAbsent(TYPE);
        }
        return NO_SERVER;
    }

    /** Whether this world has already stood the line, so no pass lays it again. */
    static boolean stands(ServerLevel level, String line) {
        // Asked first, so a world that has a note reads it before the answer: the set is only filled by a load.
        instance(level);
        return MARKS.contains(key(dimension(level), line));
    }

    /** Writes the line down as stood in this world. A line already written is left as it is. */
    static void stood(ServerLevel level, String line) {
        ContourMarks data = instance(level);
        if (MARKS.add(key(dimension(level), line))) data.setDirty();
    }
}
