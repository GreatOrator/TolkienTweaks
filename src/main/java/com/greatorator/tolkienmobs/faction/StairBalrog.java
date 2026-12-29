package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.entity.boss.BalrogEntity;
import com.greatorator.tolkienmobs.init.TolkienEntities;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

/**
 * The Balrog at the foot of the Endless Stair.
 * <p>
 * The shaft foot (Moria Endless Stair shaft, x 6,322..6,342 by z -714..-694, foot landing floor y 36, walk
 * y 37) holds one Balrog. Worldgen does not place it: it rises on the foot landing the first time a player in
 * Arda comes within 80 blocks of it, and it stays, because it is persistence-required and wears the tag
 * {@code tolkienmobs:stair_balrog}. The foot counts only its own Balrog, and only its death starts the wait.
 * A killed Balrog leaves the foot landing alone for thirty minutes; the time is written in the world's saved
 * data, so the wait survives a restart, and a player who comes near after it raises the Balrog again.
 * <p>
 * The planned Phase 5 cave at the foot (piece 23, Foot of the Endless Stair, floor 36, south of the shaft) is
 * not built yet, so the Balrog stands on the built foot landing inside the shaft; when that cave is built it
 * can take the middle of the cave instead.
 */
public final class StairBalrog extends SavedData {
    /** Worn by the stair's own Balrog, so the foot counts only it and only its death starts the wait. */
    static final String TAG = "tolkienmobs:stair_balrog";
    /** The shaft middle: the foot landing is the octagon x 6,322..6,342 by z -714..-694, walk y 37. */
    private static final int CENTRE_X = 6332;
    private static final int CENTRE_Y = 37;
    private static final int CENTRE_Z = -704;
    /** How close a player in Arda must stand for the Balrog to rise (straight-line distance). */
    private static final double REACH = 80.0D;
    /** How long the foot landing is left alone after its Balrog is killed: thirty minutes. */
    static final long COOLDOWN_MS = 30L * 60L * 1000L;
    /** How often a player is looked at, in ticks: every two seconds. */
    private static final int INTERVAL = 40;
    /**
     * Columns on the foot landing the Balrog can rise in, nearest the middle first (x, z), at feet y 37. All
     * four are clear of the brazier at 6,332, 37, -704 and the four mithril bar posts, and stand on the floor
     * row y 36.
     */
    private static final int[][] SPOTS = {
            {6332, -707}, {6332, -701}, {6329, -704}, {6335, -704}
    };
    /** Where the foot's Balrog is counted: the foot landing, the shaft and the rock round them. */
    private static final AABB FOOT = new AABB(6230.0D, 20.0D, -806.0D, 6434.0D, 200.0D, -602.0D);

    /** The one number this note keeps: the time (epoch millis) before which no Balrog rises again. */
    private record Wait(long until) {
        static final Codec<Wait> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("respawn_at").forGetter(Wait::until)
        ).apply(instance, Wait::new));
    }

    public static final Codec<StairBalrog> CODEC = Wait.CODEC.xmap(StairBalrog::new, StairBalrog::note);
    public static final SavedDataType<StairBalrog> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", "stair_balrog"), StairBalrog::new, CODEC);

    private long respawnAt;

    private StairBalrog() {
    }

    private StairBalrog(Wait note) {
        this.respawnAt = note.until();
    }

    private Wait note() {
        return new Wait(respawnAt);
    }

    @Nullable
    private static StairBalrog instance(ServerLevel level) {
        ServerLevel overworld = level.getServer() == null ? null : level.getServer().getLevel(Level.OVERWORLD);
        return overworld == null ? null : overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Called from the player tick: raises the foot's Balrog when a player in Arda stands near the shaft foot. */
    public static void tick(ServerPlayer player) {
        if (player.tickCount % INTERVAL != 0) return;
        if (!TolkienDimensions.ARDA.equals(player.level().dimension())) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        double dx = player.getX() - (CENTRE_X + 0.5D);
        double dy = player.getY() - CENTRE_Y;
        double dz = player.getZ() - (CENTRE_Z + 0.5D);
        if (dx * dx + dy * dy + dz * dz > REACH * REACH) return;
        if (stands(level)) return;
        StairBalrog data = instance(level);
        if (data == null || System.currentTimeMillis() < data.respawnAt) return;
        BlockPos spot = spot(level, player);
        if (spot == null) return;
        BalrogEntity balrog = TolkienEntities.ENTITY_TTM_BALROG.get().create(level, EntitySpawnReason.EVENT);
        if (balrog == null) return;
        balrog.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        balrog.setPersistenceRequired();
        balrog.addTag(TAG);
        level.addFreshEntity(balrog);
    }

    /** Called when a Balrog dies, whoever struck it: the foot's own starts the thirty-minute wait. */
    static void killed(BalrogEntity balrog) {
        if (!balrog.entityTags().contains(TAG)) return;
        if (!(balrog.level() instanceof ServerLevel level)) return;
        StairBalrog data = instance(level);
        if (data == null) return;
        data.respawnAt = System.currentTimeMillis() + COOLDOWN_MS;
        data.setDirty();
    }

    /** Whether the foot's own Balrog is alive in or by the shaft foot. */
    private static boolean stands(ServerLevel level) {
        return !level.getEntitiesOfClass(BalrogEntity.class, FOOT,
                balrog -> balrog.isAlive() && balrog.entityTags().contains(TAG)).isEmpty();
    }

    /**
     * The first column in SPOTS whose chunk is loaded, whose floor is solid and whose four body cells are air,
     * and that is not right under the player.
     */
    @Nullable
    private static BlockPos spot(ServerLevel level, ServerPlayer player) {
        for (int[] column : SPOTS) {
            int x = column[0];
            int z = column[1];
            BlockPos feet = new BlockPos(x, CENTRE_Y, z);
            if (!level.hasChunkAt(feet)) continue;
            if (level.getBlockState(feet.below()).isAir() || level.getBlockState(feet.below()).is(Blocks.WATER)) continue;
            boolean clear = true;
            for (int y = 0; y < 4; y++) {
                if (!level.getBlockState(feet.above(y)).isAir()) {
                    clear = false;
                    break;
                }
            }
            if (!clear) continue;
            if (player.distanceToSqr(x + 0.5D, CENTRE_Y, z + 0.5D) < 9.0D) continue;
            return feet;
        }
        return null;
    }
}
