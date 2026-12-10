package com.greatorator.tolkienmobs.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * The recorded contour walls each world has already stood, by line name and dimension.
 * <p>
 * A recorded line is numbers, and a pass stands it when a player walks near - which is every session, so a wall that stood
 * last night was laid again on the next visit. This note keeps it to once a world: a line written here is left alone.
 */
final class ContourMarks extends SavedData {
    /** One line already stood: its name and the world it stands in. */
    private record Mark(String dim, String line) {
        static final Codec<Mark> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("dim").forGetter(Mark::dim),
                Codec.STRING.fieldOf("line").forGetter(Mark::line)
        ).apply(instance, Mark::new));
    }

    public static final Codec<ContourMarks> CODEC = Mark.CODEC.listOf()
            .xmap(ContourMarks::new, ContourMarks::lines);

    public static final SavedDataType<ContourMarks> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", "contour_marks"), ContourMarks::new, CODEC);

    private final List<Mark> marks = new ArrayList<>();

    private ContourMarks() {
    }

    private ContourMarks(List<Mark> lines) {
        marks.addAll(lines);
    }

    private List<Mark> lines() {
        return List.copyOf(marks);
    }

    @Nullable
    private static ContourMarks instance(ServerLevel level) {
        ServerLevel overworld = level.getServer() == null ? null : level.getServer().getLevel(Level.OVERWORLD);
        return overworld == null ? null : overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    private static Mark mark(ServerLevel level, String line) {
        return new Mark(level.dimension().identifier().toString(), line);
    }

    /** Whether this world has already stood the line, so no pass lays it again. */
    static boolean stands(ServerLevel level, String line) {
        ContourMarks marks = instance(level);
        return marks != null && marks.marks.contains(mark(level, line));
    }

    /** Writes the line down as stood in this world. A line already written is left as it is. */
    static void stood(ServerLevel level, String line) {
        ContourMarks data = instance(level);
        if (data == null) return;
        Mark note = mark(level, line);
        if (!data.marks.contains(note)) {
            data.marks.add(note);
            data.setDirty();
        }
    }
}
