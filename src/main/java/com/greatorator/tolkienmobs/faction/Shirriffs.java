package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.entity.npc.HobbitEntity;
import com.greatorator.tolkienmobs.init.TolkienEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Bucklebury's watch: the six shirriffs, two inside each of the town's three gates.
 * <p>
 * The watch is not a crowd of villagers with a tag on. Each of the six is one of the six skins the pack draws for
 * it ({@code hobbit_shirriff_1} to {@code _6}), and a shirriff's skin is what the hat is read from: the number is
 * the person, and the badge goes with the person. Two at a gate is the point - a gate has one way through it and a
 * pair can hold either side of it - so the six are dealt out as they come, two a gate.
 * <p>
 * The gates are the ribbon's own: the plan that lays the town names three {@code hedge_gate} rows, and the corners
 * below are those rows' blocks. A corner is the piece's north-west low corner rather than its doorway, so the pair
 * is not put on the corner: the town's middle says which way is in, the pair is walked in from the gate until it
 * finds ground it can stand on either side of the opening, and stands there. A gate whose pair is already standing
 * is left alone, which is what makes this safe to ask for at every start.
 * <p>
 * They are stood with no brain, holding the post the town gave them, and posed by {@link
 * com.greatorator.tolkienmobs.entity.util.TableIdle} the way the halls' staff are - so a gate is held by two people
 * who breathe and turn to whoever comes through, rather than by two statues.
 */
public final class Shirriffs {
    private static final Logger LOGGER = LoggerFactory.getLogger(Shirriffs.class);

    /** How near a gate one of the watch has to stand for the gate to count as held, in blocks. */
    private static final double HELD = 24.0D;
    /** How far inside a gate the pair is looked for, and how far to either side of the opening. */
    private static final int FIRST_STEP = 3;
    private static final int LAST_STEP = 10;
    private static final int SIDE = 2;

    /**
     * The three gaps in the ribbon's hedge, from its plan's own rows: the north-west gate at 3, 0, 0 from the pin,
     * the south gate the bridge road arrives on at 83, 2, 463, and the south-east gate at 227, 8, 458.
     */
    private static final List<BlockPos> GATES = List.of(
            new BlockPos(1303, 90, -3620),
            new BlockPos(1383, 92, -3157),
            new BlockPos(1527, 98, -3162));

    /** The middle of the town, which is the way "inside" means: the sidewalk a gate opens onto. */
    private static final BlockPos MIDDLE = new BlockPos(1438, 90, -3381);

    private Shirriffs() {
    }

    /**
     * Stands a pair inside every gate that has none, once the town is up.
     *
     * @return whether all three gates are now held - false while the ribbon is still being laid, which is every
     *         start of a new world for the first few minutes, and the answer that sends the caller back to its clock
     */
    public static boolean raise(ServerLevel level) {
        // A watch stands on the town's ground, and there is no ground before the ribbon has laid it. Asking the
        // town's own note rather than the calendar is what keeps the six out of a field.
        if (!BuckleburyPlots.complete(level)) return false;
        int stood = 0;
        boolean all = true;
        for (int gate = 0; gate < GATES.size(); gate++) {
            BlockPos at = GATES.get(gate);
            if (held(level, at)) continue;
            int posted = post(level, at, gate * 2 + 1);
            stood += posted;
            if (posted == 0) all = false;
        }
        if (stood > 0) {
            LOGGER.info("Bucklebury: {} of the watch are standing inside the town's gates", stood);
        }
        return all;
    }

    /** Whether one of the watch is already standing at this gate, so a start stands no second pair. */
    private static boolean held(ServerLevel level, BlockPos gate) {
        AABB reach = new AABB(gate).inflate(HELD);
        return !level.getEntities((Entity) null, reach,
                body -> body instanceof HobbitEntity hobbit && hobbit.shirriff() > 0).isEmpty();
    }

    /**
     * Walks in from a gate until it finds two columns either side of the opening that a hobbit can stand in, and
     * puts the pair there. Answers how many were stood.
     */
    private static int post(ServerLevel level, BlockPos gate, int first) {
        int dx = MIDDLE.getX() - gate.getX();
        int dz = MIDDLE.getZ() - gate.getZ();
        // The way in is the axis the middle is furthest along; the opening runs the other way.
        boolean acrossX = Math.abs(dx) >= Math.abs(dz);
        int inX = acrossX ? Integer.signum(dx) : 0;
        int inZ = acrossX ? 0 : Integer.signum(dz);
        int sideX = acrossX ? 0 : 1;
        int sideZ = acrossX ? 1 : 0;
        for (int step = FIRST_STEP; step <= LAST_STEP; step++) {
            BlockPos middle = gate.offset(inX * step, 0, inZ * step);
            BlockPos left = feet(level, middle.offset(-sideX * SIDE, 0, -sideZ * SIDE), gate.getY());
            BlockPos right = feet(level, middle.offset(sideX * SIDE, 0, sideZ * SIDE), gate.getY());
            if (left == null || right == null) continue;
            stand(level, left, first, gate);
            stand(level, right, first + 1, gate);
            return 2;
        }
        LOGGER.warn("Bucklebury: no ground for the watch inside the gate at {}, {} blocks in from {}",
                gate.toShortString(), LAST_STEP, gate.toShortString());
        return 0;
    }

    /**
     * The first block a hobbit can stand in, in one column, looking up from a little under the gate's own course.
     * <p>
     * The plan's y is the piece's lowest course, which is the ground the gate was set on; the arch's floor is that
     * and a course or two either way, since the ribbon's ground rolls. Reading the blocks is what finds it rather
     * than trusting the plan's number, and a column with no such block is a column the arch does not open onto.
     */
    private static BlockPos feet(ServerLevel level, BlockPos column, int floor) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = floor - 4; y <= floor + 8; y++) {
            cursor.set(column.getX(), y, column.getZ());
            if (!level.isLoaded(cursor)) return null;
            if (!level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) continue;
            if (!level.getBlockState(cursor.above()).getCollisionShape(level, cursor.above()).isEmpty()) continue;
            BlockPos ground = cursor.below();
            if (level.getBlockState(ground).getCollisionShape(level, ground).isEmpty()) continue;
            return cursor.immutable();
        }
        return null;
    }

    /** One of the watch, stood where it was told and facing out through the gate it holds. */
    private static void stand(ServerLevel level, BlockPos spot, int which, BlockPos gate) {
        Entity body = TolkienEntities.ENTITY_TTM_HOBBIT.get().create(level, EntitySpawnReason.EVENT);
        if (!(body instanceof HobbitEntity hobbit)) return;
        double dx = gate.getX() + 0.5D - (spot.getX() + 0.5D);
        double dz = gate.getZ() + 0.5D - (spot.getZ() + 0.5D);
        float facing = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        hobbit.setShirriff(which);
        hobbit.addTag(HobbitEntity.SHIRRIFF_TAG);
        hobbit.setPersistenceRequired();
        // A post, not a stroll: the brain is taken away and TableIdle does the little life, so the pair is still at
        // the gate after a night of players coming and going.
        hobbit.setNoAi(true);
        hobbit.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, facing, 0.0F);
        hobbit.setYHeadRot(facing);
        if (!level.addFreshEntity(hobbit)) return;
        LOGGER.info("Bucklebury: shirriff {} stands inside the gate at {}", which, spot.toShortString());
    }
}
