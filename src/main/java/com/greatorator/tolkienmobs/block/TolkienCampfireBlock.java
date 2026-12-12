package com.greatorator.tolkienmobs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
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

    /**
     * No block entity of its own, and that is on purpose.
     *
     * <p>The game's campfire block entity is typed to the game's own two campfires - `minecraft:campfire` and
     * `minecraft:soul_campfire` - and its type is not something a mod block can join. A block entity of that type under
     * this block therefore fails the game's own check the moment anything asks for it, and a hopper beside the fire asks
     * on its first tick: the world crashed on 12 December 2026 with "Invalid block entity minecraft:campfire" at a placed
     * brazier. The flame needs no block entity - it is the model's texture and the ember is drawn below - so this block
     * keeps the game's lit state, shape, waterlogging and light and carries no block entity at all.
     *
     * <p>What that costs: the game's campfire cooking is the block entity's work, so nothing can be cooked on this one.
     * Copying `CampfireBlockEntity` into the pack with its own type is the way to get it back, if it is wanted.
     */
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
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
