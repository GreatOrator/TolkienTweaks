package com.greatorator.tolkienmobs.world.components.structure.placement;

import com.greatorator.tolkienmobs.init.TolkienStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.List;

/**
 * A spread with a stretch of country it will not start in.
 * <p>
 * Vanilla's random spread is the right answer for a village met on the way somewhere: the world chooses, and every
 * world with that country in it has one. It is the wrong answer for a village beside a town that is built by hand -
 * the owner's look at Bucklebury on 8 December 2026 found a hobbit village grown in the middle of the ribbon, where
 * the plan already stands a hall, a ring of holes and two lanes. A structure's biomes say where it may stand and its
 * spacing says how often; neither can say "not there", which is the one thing this build needs.
 * <p>
 * So this is {@link RandomSpreadStructurePlacement} with one box it refuses: the same spacing, separation, spread type
 * and salt answer for every chunk, and a chunk overlapping the box is not a placement chunk at all. The box is in
 * blocks - x, z, far x, far z - and is written into the structure set beside the spread, so the town's keep-out is
 * data a re-survey can move rather than a number in code.
 * <p>
 * A refusal only stops a start: a village whose start already stands in a world keeps it, because the pieces are laid
 * by the start and not by the placement.
 */
public class AwayStructurePlacement extends RandomSpreadStructurePlacement {
    public static final MapCodec<AwayStructurePlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(1, 4096).fieldOf("spacing").forGetter(AwayStructurePlacement::spacing),
            Codec.intRange(0, 4096).fieldOf("separation").forGetter(AwayStructurePlacement::separation),
            RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR)
                    .forGetter(AwayStructurePlacement::spreadType),
            Codec.INT.fieldOf("salt").forGetter(AwayStructurePlacement::salt),
            Codec.INT.listOf().fieldOf("clear").forGetter(AwayStructurePlacement::clear)
    ).apply(instance, AwayStructurePlacement::new));

    private final int spacing;
    private final int separation;
    private final RandomSpreadType spreadType;
    private final int salt;
    /** x, z, far x, far z of the country no start may overlap, in blocks. */
    private final List<Integer> clear;

    public AwayStructurePlacement(int spacing, int separation, RandomSpreadType spreadType, int salt,
                                  List<Integer> clear) {
        super(spacing, separation, spreadType, salt);
        this.spacing = spacing;
        this.separation = separation;
        this.spreadType = spreadType;
        this.salt = salt;
        this.clear = List.copyOf(clear);
    }

    @Override
    public int spacing() {
        return this.spacing;
    }

    @Override
    public int separation() {
        return this.separation;
    }

    @Override
    public RandomSpreadType spreadType() {
        return this.spreadType;
    }

    @Override
    public int salt() {
        return this.salt;
    }

    public List<Integer> clear() {
        return this.clear;
    }

    /**
     * True where the spread says so and the chunk stands outside the box.
     * <p>
     * A chunk is sixteen blocks square, so it is asked by its whole footprint rather than by its corner: a start in a
     * chunk that only touches the box is a village on the town's edge, which is what the box is for.
     */
    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
        if (this.clear.size() >= 4) {
            int lowX = chunkX << 4;
            int lowZ = chunkZ << 4;
            if (lowX + 15 >= this.clear.get(0) && lowX <= this.clear.get(2)
                    && lowZ + 15 >= this.clear.get(1) && lowZ <= this.clear.get(3)) {
                return false;
            }
        }
        return super.isPlacementChunk(state, chunkX, chunkZ);
    }

    @Override
    public StructurePlacementType<?> type() {
        return TolkienStructures.AWAY_PLACEMENT.get();
    }
}
