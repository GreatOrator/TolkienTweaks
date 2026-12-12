package com.greatorator.tolkienmobs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * A campfire whose fire is the mirkwood flame.
 *
 * <p>The flame a player sees is the fire texture on the model, so the green comes from the texture alone - the same
 * trick the mirkwood torch uses for its light. The one thing the game does in code is the ember particle a lit
 * campfire throws up, and this block throws the mod's own green flame there instead of the game's lava.
 *
 * <p>Everything else - the cooking, the water putting it out, the shape, the crackle - is the game's campfire, which
 * this class extends and does not change.
 */
public class TolkienCampfireBlock extends CampfireBlock {
    private final Supplier<SimpleParticleType> flameParticle;

    public TolkienCampfireBlock(boolean spawnParticles, int fireDamage, Supplier<SimpleParticleType> flameParticle,
                                Properties properties) {
        super(spawnParticles, fireDamage, properties);
        this.flameParticle = flameParticle;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }

        if (random.nextInt(10) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.CAMPFIRE_CRACKLE,
                    SoundSource.BLOCKS, 0.5F + random.nextFloat(), random.nextFloat() * 0.7F + 0.6F, false);
        }

        if (random.nextInt(5) == 0) {
            for (int i = 0; i < random.nextInt(1) + 1; i++) {
                level.addParticle(this.flameParticle.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        random.nextFloat() / 2.0F, 5.0E-5, random.nextFloat() / 2.0F);
            }
        }
    }
}
