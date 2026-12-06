package com.greatorator.tolkienmobs.entity.util;

import com.greatorator.tolkienmobs.entity.TolkienVillagerEntity;
import com.greatorator.tolkienmobs.entity.npc.DwarfEntity;
import com.greatorator.tolkienmobs.entity.npc.ElvesEntity;
import com.greatorator.tolkienmobs.entity.npc.HobbitEntity;
import com.greatorator.tolkienmobs.entity.npc.HumanEntity;
import com.greatorator.tolkienmobs.entity.npc.OrcEntity;
import com.greatorator.tolkienmobs.entity.npc.SouthronEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

/**
 * The face an unnamed body of the mod's folk wears.
 * <p>
 * A body the mod's passes stand by hand - a town's street, a hall's door, a scene's cast - is created, placed and
 * added, and nothing on that path ever picks a variant: every one of them keeps the first file of its folk, which
 * is a street of the same person over and over. This is the one rule that gives them faces of their own, and it is
 * asked by the folk themselves on their first tick rather than by each pass, so a pass written tomorrow is dressed
 * without being told to be.
 * <p>
 * The rule is a count, not a lottery: a body is given one of the faces of its folk that the fewest of its kin
 * already wear, at random among those, so a crowd fills with different people before any face is worn twice. A body
 * whose face nobody near it wears is left exactly as it is, which is what keeps a saved town from being reshuffled
 * every time it is loaded - and what mends one that was stood before this rule existed.
 */
public final class Faces {
    /**
     * How far a body looks for kin when its own first tick gives it a face: ninety-six blocks, so that a village's
     * two ends and a hall's far room count as the one place rather than as two.
     */
    public static final double NEARBY = 96.0D;

    /**
     * The faces a folk is drawn with: the first variants, because those are the ones its renderer has a file apiece
     * for. A dwarf's are ten; the other folk of the mod have sixteen.
     */
    private static final TolkienVariant[] TEN = first(10);
    private static final TolkienVariant[] SIXTEEN = first(16);

    private Faces() {
    }

    /** The first {@code count} variants, in the order every renderer numbers its files by. */
    private static TolkienVariant[] first(int count) {
        return Arrays.copyOf(TolkienVariant.values(), count);
    }

    /**
     * The faces a body's folk is drawn with, or null for a body the pack draws with one sheet only.
     * <p>
     * The files run one to a variant in order - {@code human1.png} to {@code human16.png}, {@code hobbit1.png} to
     * {@code hobbit16.png}, {@code elves1.png} to {@code elves16.png}, and so on - and the variants past the last
     * file repeat the first ones, so dealing one of those would be a twin by itself.
     */
    @Nullable
    public static TolkienVariant[] poolFor(TolkienVillagerEntity body) {
        if (body instanceof DwarfEntity) return TEN;
        if (body instanceof HumanEntity || body instanceof HobbitEntity || body instanceof ElvesEntity
                || body instanceof OrcEntity || body instanceof SouthronEntity) {
            return SIXTEEN;
        }
        return null;
    }

    /** Which of a folk's faces a variant is, or -1 for one the pack has no file of its own for. */
    public static int indexOf(TolkienVariant[] faces, TolkienVariant variant) {
        for (int at = 0; at < faces.length; at++) {
            if (faces[at] == variant) return at;
        }
        return -1;
    }

    /** Gives a body a face of its own among the bodies of its folk within {@code reach} blocks of it. */
    public static void spread(TolkienVillagerEntity body, double reach) {
        spread(body, body.getBoundingBox().inflate(reach));
    }

    /**
     * Gives a body a face of its own, if another body of its folk in the box already wears the one it has.
     * <p>
     * The face is drawn at random from the ones the fewest of its kin wear, so a crowd fills with different people
     * before any face is worn twice. A named body is passed over: its art is the file drawn under its name, and its
     * variant is never what is seen. A body whose face is its own is not touched at all, so this is safe to ask of
     * a town that is already right - and a body read from a save is dressed only when it shares a face, which is
     * how a world stood before this rule is mended without being stood again.
     */
    public static void spread(TolkienVillagerEntity body, AABB around) {
        if (!(body.level() instanceof ServerLevel level)) return;
        if (body.hasCustomName()) return;
        TolkienVariant[] faces = poolFor(body);
        if (faces == null) return;
        int[] worn = new int[faces.length];
        for (Entity seen : level.getEntities(body, around,
                found -> found.getClass() == body.getClass() && !found.hasCustomName())) {
            if (!(seen instanceof TolkienVillagerEntity other)) continue;
            int at = indexOf(faces, other.getTolkienVariant());
            if (at >= 0) worn[at]++;
        }
        int mine = indexOf(faces, body.getTolkienVariant());
        if (mine >= 0 && worn[mine] == 0) return;
        int fewest = Integer.MAX_VALUE;
        for (int count : worn) fewest = Math.min(fewest, count);
        int among = 0;
        for (int count : worn) if (count == fewest) among++;
        int pick = level.getRandom().nextInt(among);
        for (int at = 0; at < faces.length; at++) {
            if (worn[at] != fewest || pick-- > 0) continue;
            body.setVariant(faces[at]);
            return;
        }
    }
}
