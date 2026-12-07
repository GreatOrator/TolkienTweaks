package com.greatorator.tolkienmobs.world.components.placements;

import com.greatorator.tolkienmobs.init.TolkienFeatureModifiers;
import com.greatorator.tolkienmobs.world.registration.ArdaDistricts;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.stream.Stream;

/**
 * Keeps a feature inside one of Angmar's districts.
 *
 * <p>A biome is a country here, half a kilometre to a cell, and the region sheet draws five smaller things
 * inside Angmar's: the two Fasachs' fields, the two pine belts and the marsh at Malenhad. A biome cannot be
 * cut up that finely, so the feature that belongs to one of them is placed in the whole country and asked
 * here whether the column it landed on is in the district at all - a field on Angmar's upland is a field in
 * the wrong place, and a pine belt on the plain is not a belt.
 *
 * <p>The same modifier serves the pine belt with a vanilla tree placement, which is the other half of why
 * it is a placement and not a feature: the trees themselves are the mod's pine configured feature and do
 * not need to know where they are.
 */
public class DistrictModifier extends PlacementModifier {
    public static final MapCodec<DistrictModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
            Codec.STRING.xmap(ArdaDistricts.Group::byName, ArdaDistricts.Group::id)
                    .fieldOf("district").forGetter(o -> o.district)
    ).apply(instance, DistrictModifier::new));

    private final ArdaDistricts.Group district;

    public DistrictModifier(ArdaDistricts.Group district) {
        this.district = district;
    }

    public static DistrictModifier fasach() {
        return new DistrictModifier(ArdaDistricts.Group.FASACH);
    }

    public static DistrictModifier pines() {
        return new DistrictModifier(ArdaDistricts.Group.PINES);
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos position) {
        return ArdaDistricts.within(this.district, position.getX(), position.getZ())
                ? Stream.of(position)
                : Stream.empty();
    }

    @Override
    public PlacementModifierType<?> type() {
        return TolkienFeatureModifiers.DISTRICT.get();
    }
}
