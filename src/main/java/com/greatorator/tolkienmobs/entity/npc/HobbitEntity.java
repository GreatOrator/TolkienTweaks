package com.greatorator.tolkienmobs.entity.npc;

import com.greatorator.tolkienmobs.entity.TolkienVillagerEntity;
import com.greatorator.tolkienmobs.entity.util.TolkienVariant;
import com.greatorator.tolkienmobs.init.TolkienEntities;
import net.minecraft.util.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import com.geckolib.animatable.GeoEntity;

import java.util.UUID;

public class HobbitEntity extends TolkienVillagerEntity implements GeoEntity {
    /**
     * The tag one of the Shire's watch carries, so a pass can see one standing where it was put and a second
     * start stands no second pair. The skin is the synched fact; this is the file's own mark.
     */
    public static final String SHIRRIFF_TAG = "tolkienmobs:shirriff";
    /** How many shirriff skins the pack draws, and so how many of the watch there are. */
    public static final int SHIRRIFFS = 6;
    /** How close a player must come to be spoken to, and how long a shirriff waits before speaking again. */
    private static final double GREETING_RANGE = 4.5D;
    private static final int GREETING_COOLDOWN = 400;
    /** How many lines the watch has, numbered from one in the language file. */
    private static final int GREETING_LINES = 10;

    private static final EntityDataAccessor<Integer> SHIRRIFF =
            SynchedEntityData.defineId(HobbitEntity.class, EntityDataSerializers.INT);

    /** Server-side only: the player this shirriff last spoke to, so one visitor is greeted once a visit. */
    @Nullable private UUID greeted;
    /** Server-side only: ticks still owed before this shirriff may speak again. */
    private int greetingCooldown;

    public HobbitEntity(EntityType<? extends TolkienVillagerEntity> entityType, Level level) {
        super(entityType, level);
    }

    /** Which of the watch's six this hobbit is, or 0 for a hobbit who is not one of them. */
    public int shirriff() {
        return this.entityData.get(SHIRRIFF);
    }

    /**
     * Puts a hobbit in the watch, as one of its six. The skin and the hat are both read off this number, so a
     * shirriff is one of six people rather than a hobbit somebody dressed: the file under the number is the
     * livery, and the hat is the badge that goes with it.
     */
    public void setShirriff(int which) {
        this.entityData.set(SHIRRIFF, Math.max(0, Math.min(SHIRRIFFS, which)));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHIRRIFF, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.shirriff() > 0) {
            this.keepWatch();
        }
    }

    /**
     * Says a shirriff's piece to a player who comes up to the gate, once a visit.
     * <p>
     * The watch stands in pairs, so only the one the player is actually walking up to speaks and the other keeps
     * it to itself; stepping away and coming back is a new visit, and the line is offered again. What is said is
     * one of ten lines at random - a question, a warning, a rule, or a hobbit's own way of rounding off a
     * sentence - because a pair that repeated one sentence would stop sounding like two people.
     */
    private void keepWatch() {
        if (this.greetingCooldown > 0) {
            this.greetingCooldown--;
            return;
        }
        Player player = this.level().getNearestPlayer(this, GREETING_RANGE);
        if (player == null || !player.isAlive() || player.isSpectator()) {
            this.greeted = null;
            return;
        }
        if (player.getUUID().equals(this.greeted) || this.anotherShirriffIsCloser(player)) return;
        this.greeted = player.getUUID();
        this.greetingCooldown = GREETING_COOLDOWN;
        player.sendOverlayMessage(Component.translatable(
                "faction.tolkienmobs.shirriff." + (1 + this.random.nextInt(GREETING_LINES))));
    }

    /** Whether the other half of this pair is the one the player is walking up to, so this one stays quiet. */
    private boolean anotherShirriffIsCloser(Player player) {
        var reach = this.getBoundingBox().inflate(GREETING_RANGE * 2.0D);
        var others = this.level().getEntitiesOfClass(HobbitEntity.class, reach,
                hobbit -> hobbit != this && hobbit.shirriff() > 0);
        for (HobbitEntity other : others) {
            if (other.distanceToSqr(player) < this.distanceToSqr(player)) return true;
        }
        return false;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Shirriff", this.shirriff());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setShirriff(input.getIntOr("Shirriff", 0));
    }

    @Nullable
    @Override
    public Villager getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        super.getBreedOffspring(level, otherParent);
        TolkienVariant variant = Util.getRandom(TolkienVariant.values(), this.random);
        HobbitEntity baby = TolkienEntities.ENTITY_TTM_HOBBIT.get().create(level, EntitySpawnReason.BREEDING);
        baby.setVariant(variant);

        return baby;
    }
}
