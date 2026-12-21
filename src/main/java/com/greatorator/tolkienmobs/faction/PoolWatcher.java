package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.entity.boss.WatcherEntity;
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
 * The Watcher of the Moria west-gate pool.
 * <p>
 * The pool at the river head (x 5,838..5,916 by z -516..-388, surface y 179) holds one Watcher. Worldgen does not
 * place it: it rises from the water the first time a player in Arda comes within 80 blocks of the pool's middle,
 * and it stays, because it is persistence-required and wears the tag {@code tolkienmobs:gate_watcher}. The pool
 * counts only its own Watcher, and only its death starts the wait. A killed Watcher leaves the pool alone for
 * thirty minutes; the time is written in the world's saved data, so the wait survives a restart, and a player
 * who comes near after it raises the Watcher again.
 */
public final class PoolWatcher extends SavedData {
    /** Worn by the pool's own Watcher, so the pool counts only it and only its death starts the wait. */
    static final String TAG = "tolkienmobs:gate_watcher";
    /** The pool's middle: the pool is x 5,838..5,916 by z -516..-388, surface y 179, bed y 171..175. */
    private static final int CENTRE_X = 5877;
    private static final int CENTRE_Z = -452;
    /** How close a player in Arda must stand for the Watcher to rise. */
    private static final double REACH = 80.0D;
    /** How long the pool is left alone after its Watcher is killed: thirty minutes. */
    static final long COOLDOWN_MS = 30L * 60L * 1000L;
    /** How often a player is looked at, in ticks: every two seconds. */
    private static final int INTERVAL = 40;
    /**
     * Columns the Watcher can rise in, nearest the gate front first (x, z). A column is used only when its chunk
     * is loaded and its water is at least three blocks deep; the Watcher stands at the lowest water block.
     */
    private static final int[][] SPOTS = {
            {5893, -444}, {5891, -450}, {5895, -438}, {5888, -438}, {5887, -452},
            {5884, -445}, {5880, -450}, {5882, -458}, {5875, -445}
    };
    /** Where the pool's Watcher is counted: the pool and the bank round it. */
    private static final AABB POOL = new AABB(5790.0D, 120.0D, -560.0D, 5950.0D, 230.0D, -340.0D);

    /** The one number this note keeps: the time (epoch millis) before which no Watcher rises again. */
    private record Wait(long until) {
        static final Codec<Wait> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("respawn_at").forGetter(Wait::until)
        ).apply(instance, Wait::new));
    }

    public static final Codec<PoolWatcher> CODEC = Wait.CODEC.xmap(PoolWatcher::new, PoolWatcher::note);
    public static final SavedDataType<PoolWatcher> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", "pool_watcher"), PoolWatcher::new, CODEC);

    private long respawnAt;

    private PoolWatcher() {
    }

    private PoolWatcher(Wait note) {
        this.respawnAt = note.until();
    }

    private Wait note() {
        return new Wait(respawnAt);
    }

    @Nullable
    private static PoolWatcher instance(ServerLevel level) {
        ServerLevel overworld = level.getServer() == null ? null : level.getServer().getLevel(Level.OVERWORLD);
        return overworld == null ? null : overworld.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Called from the player tick: raises the pool's Watcher when a player in Arda stands near the pool. */
    public static void tick(ServerPlayer player) {
        if (player.tickCount % INTERVAL != 0) return;
        if (!TolkienDimensions.ARDA.equals(player.level().dimension())) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        double dx = player.getX() - CENTRE_X;
        double dz = player.getZ() - CENTRE_Z;
        if (dx * dx + dz * dz > REACH * REACH) return;
        if (stands(level)) return;
        PoolWatcher data = instance(level);
        if (data == null || System.currentTimeMillis() < data.respawnAt) return;
        BlockPos spot = spot(level);
        if (spot == null) return;
        WatcherEntity watcher = TolkienEntities.ENTITY_TTM_WATCHER.get().create(level, EntitySpawnReason.EVENT);
        if (watcher == null) return;
        watcher.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        watcher.setPersistenceRequired();
        watcher.addTag(TAG);
        level.addFreshEntity(watcher);
    }

    /** Called when a Watcher dies, whoever struck it: the pool's own starts the thirty-minute wait. */
    static void killed(WatcherEntity watcher) {
        if (!watcher.entityTags().contains(TAG)) return;
        if (!(watcher.level() instanceof ServerLevel level)) return;
        PoolWatcher data = instance(level);
        if (data == null) return;
        data.respawnAt = System.currentTimeMillis() + COOLDOWN_MS;
        data.setDirty();
    }

    /** Whether the pool's own Watcher is alive in or by the pool. */
    private static boolean stands(ServerLevel level) {
        return !level.getEntitiesOfClass(WatcherEntity.class, POOL,
                watcher -> watcher.isAlive() && watcher.entityTags().contains(TAG)).isEmpty();
    }

    /** The first column in the pool that is loaded and deep enough, at its lowest water block. */
    @Nullable
    private static BlockPos spot(ServerLevel level) {
        for (int[] column : SPOTS) {
            int x = column[0];
            int z = column[1];
            if (!level.hasChunkAt(new BlockPos(x, 175, z))) continue;
            int top = -1;
            int bottom = -1;
            for (int y = 180; y >= 165; y--) {
                boolean water = level.getBlockState(new BlockPos(x, y, z)).is(Blocks.WATER);
                if (!water) {
                    if (top >= 0) break;
                    continue;
                }
                if (top < 0) top = y;
                bottom = y;
            }
            if (top < 0 || top - bottom < 2) continue;
            return new BlockPos(x, bottom, z);
        }
        return null;
    }
}
