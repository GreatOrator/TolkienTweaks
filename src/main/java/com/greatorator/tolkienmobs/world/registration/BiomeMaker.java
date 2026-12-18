package com.greatorator.tolkienmobs.world.registration;

import com.greatorator.tolkienmobs.init.TolkienParticleTypes;
import com.greatorator.tolkienmobs.init.TolkienSounds;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.AmbientMoodSettings;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.AmbientSounds;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.Optional;

/**
 * 26.1 keeps only the colours in {@link BiomeSpecialEffects}: the fog and sky colours, the ambient
 * particles and sounds and the background music are environment attributes on the biome itself, so
 * each one is set on the builder instead of on the effects.
 */
public class BiomeMaker extends BiomeHelper{

    /** A loop sound is one field of {@link AmbientSounds}; the mood-only settings have their own constant. */
    private static AmbientSounds ambientLoop(Holder<SoundEvent> loop) {
        return new AmbientSounds(Optional.of(loop), Optional.empty(), List.of());
    }

    /**
     * TEMPORARY, 13 November 2026: the Hithaeglir's and Mount Gundabad's mists, lifted while the gate's ground is
     * photographed. A fog whose far plane is thirty-eight blocks cannot show a mountain, so while this is on those
     * two biomes read {@link #CLEAR_FOG_START} and {@link #CLEAR_FOG_END} instead of their own numbers - which are
     * still written at the two calls, one ternary away. Nothing else reads this. Set it false to put both mists
     * back; it is a look, not a world rule, so no generated data depends on it.
     */
    private static final boolean CLEAR_RANGE_FOG = true;
    /** The near and far planes the two ranges read while {@link #CLEAR_RANGE_FOG} is on: past any view. */
    private static final float CLEAR_FOG_START = 512.0F;
    private static final float CLEAR_FOG_END = 1024.0F;

    /**
     * A biome's own fog. 26.1 reads the near and far planes from the biome's environment attributes
     * rather than from a dimension effect, so a thick fog is just a short far plane: the sky and the
     * clouds end where the terrain fog does, which is what closes a mist in overhead instead of
     * leaving a clear sky above a grey floor.
     * <p>
     * The distances are blocks. A view of twelve chunks is 192 blocks, so 20% visibility is an end
     * of about 38, 40% about 76 and 50% about 96.
     */
    private static Biome.BiomeBuilder foggedBiome(float start, float end) {
        return new Biome.BiomeBuilder()
                .setAttribute(EnvironmentAttributes.FOG_START_DISTANCE, start)
                .setAttribute(EnvironmentAttributes.FOG_END_DISTANCE, end)
                .setAttribute(EnvironmentAttributes.SKY_FOG_END_DISTANCE, end)
                .setAttribute(EnvironmentAttributes.CLOUD_FOG_END_DISTANCE, end);
    }

    public static Biome makeBiomeMirkwood(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        mirkwoodGen(placedFeatureGetter, carverGetter);
        mirkwoodSpawning();
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                // Mirkwood closes at half the view, in the same grey-green the wood's floor has.
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(5988193))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(5541815))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_WARPED_FOREST_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.MIRKWOOD_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0)
                        .foliageColorOverride(738353)
                        .grassColorOverride(738353)
                        .build())
                .mobSpawnSettings(mirkwoodSpawning().build())
                .generationSettings(mirkwoodGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeMirkwoodSpooky(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        mirkwoodSpookyGen(placedFeatureGetter, carverGetter);
        mirkwoodSpookySpawning();
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(5988193))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(5541815))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_WARPED_FOREST_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.MIRKWOOD_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0)
                        .foliageColorOverride(738353)
                        .grassColorOverride(738353)
                        .build())
                .mobSpawnSettings(mirkwoodSpookySpawning().build())
                .generationSettings(mirkwoodSpookyGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeIronHills(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        ironHillsGen(placedFeatureGetter, carverGetter);
        ironHillsSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.1F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MUSIC_DISC_ALLTHATGLITTERS))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.DWARVEN_MAPLE_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x51683F)
                        .grassColorOverride(0x5D7345)
                        .build())
                .mobSpawnSettings(ironHillsSpawning().build())
                .generationSettings(ironHillsGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * The Blue Mountains follow the Iron Hills' shape without their northern cold: temperate, with
     * the same teal (#59B6BD) for the grass and the water. The water fog is that same teal, darkened
     * so it reads as depth rather than as the surface itself.
     */
    public static Biome makeBiomeBlueMountains(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        blueMountainsGen(placedFeatureGetter, carverGetter);
        blueMountainsSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.1F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x3E8A90))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MUSIC_DISC_ALLTHATGLITTERS))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.DWARVEN_MAPLE_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x59B6BD)
                        .grassColorOverride(0x64A183)
                        .build())
                .mobSpawnSettings(blueMountainsSpawning().build())
                .generationSettings(blueMountainsGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeFangorn(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        fangornForestGen(placedFeatureGetter, carverGetter);
        fangornForestSpawning();
        return foggedBiome(8.0F, 80.0F)
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                // A grey wood: a little under half the view is fog, and it is the grey of old woodsmoke.
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x9EA3A3))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x00D2FB))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.FANGORNOAK_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x3F76E4)
                        .foliageColorOverride(0x4EAD4E)
                        .grassColorOverride(0x4EAD4E)
                        .build())
                .mobSpawnSettings(fangornForestSpawning().build())
                .generationSettings(fangornForestGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeHithaelgir(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        hithaeglirGen(placedFeatureGetter, carverGetter);
        hithaeglirSpawning();
        // The Misty Mountains' own mist is a far plane of 38, put back by CLEAR_RANGE_FOG going false.
        return foggedBiome(CLEAR_RANGE_FOG ? CLEAR_FOG_START : 0.0F, CLEAR_RANGE_FOG ? CLEAR_FOG_END : 38.0F)
                .hasPrecipitation(true)
                .temperature(0.1F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.1F)))
                // The Misty Mountains: a cold, near-opaque mist, so about a fifth of the view is all
                // there is. The leaves are gone too - snow is the only thing that should fall here.
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xD7DDE0))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_WARPED_FOREST_MOOD))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x5C7150)
                        .grassColorOverride(0x66794F)
                        .build())
                .mobSpawnSettings(hithaeglirSpawning().build())
                .generationSettings(hithaeglirGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Mount Gundabad: the frozen massif at the north end of the range, three peaks over the orcs'
     * northern capital.
     *
     * <p>It is colder than the Misty Mountains around it - the snow lies all year and the fall is snow
     * rather than rain - and the mist is closer, because the peaks themselves hold the weather rather
     * than the range's low cloud. The rock is the range's, dressed by {@code TolkienSurfaceRules}, and
     * what little grows is the mountain's grass in the lee of the rubble. Its people are the goblins and
     * orcs of the capital, the wargs of the slopes and the duergar in the halls under it.
     */
    public static Biome makeBiomeGundabad(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        var generation = gundabadGen(placedFeatureGetter, carverGetter);
        var spawning = gundabadSpawning();
        // Gundabad's own mist is a far plane of 44, put back by CLEAR_RANGE_FOG going false.
        return foggedBiome(CLEAR_RANGE_FOG ? CLEAR_FOG_START : 4.0F, CLEAR_RANGE_FOG ? CLEAR_FOG_END : 44.0F)
                .hasPrecipitation(true)
                .temperature(-0.3F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(-0.3F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xC3CCD4))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x14283A))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_WARPED_FOREST_MOOD))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SNOWFLAKE, 0.0125F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x2E4E5E)
                        .foliageColorOverride(0x46503F)
                        .grassColorOverride(0x525C46)
                        .build())
                .mobSpawnSettings(spawning.build())
                .generationSettings(generation.build())
                .build();
    }

    public static Biome makeBiomeGladden(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        gladdenGen(placedFeatureGetter, carverGetter);
        marshSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x8FA88C))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(329011)
                        .foliageColorOverride(0x5E8245)
                        .grassColorOverride(0x6B8F4E)
                        .build())
                .mobSpawnSettings(marshSpawning().build())
                .generationSettings(gladdenGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeDagorland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        dagorladGen(placedFeatureGetter, carverGetter);
        dagorladSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.7F)
                .downfall(0.15F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.7F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(329011)
                        .foliageColorOverride(14596231)
                        .grassColorOverride(14596231)
                        .build())
                .mobSpawnSettings(dagorladSpawning().build())
                .generationSettings(dagorladGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeHaradwaith(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        haradwaithGen(placedFeatureGetter, carverGetter);
        haradwaithSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(2.0F)
                .downfall(0.0F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(2.0F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_BASALT_DELTAS_LOOP))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .build())
                .mobSpawnSettings(haradwaithSpawning().build())
                .generationSettings(haradwaithGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeFirien(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        firienGen(placedFeatureGetter, carverGetter);
        firienSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.9F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.9F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.LEBETHRON_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x6F8C42)
                        .grassColorOverride(0x7E9B4A)
                        .build())
                .mobSpawnSettings(firienSpawning().build())
                .generationSettings(firienGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeShire(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        shireGen(placedFeatureGetter, carverGetter);
        shireSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(TolkienSounds.MUSIC_DISC_CONCERNINGHOBBITS)))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x5E9B3F)
                        .grassColorOverride(0x77B255)
                        .build())
                .mobSpawnSettings(shireSpawning().build())
                .generationSettings(shireGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Ithilien: the warm green land between the Anduin and Mordor's western wall. */
    public static Biome makeBiomeIthilien(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(1.1F)
                .downfall(0.45F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11184810))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(6328900)
                        .grassColorOverride(8106000)
                        .build())
                .mobSpawnSettings(gondorSpawning().build())
                .generationSettings(gondorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Ered Mithrin: the grey, cold range north of Mirkwood and above the Long Lake. It is tagged hostile, so it
     * carries the Misty Mountains' list - trolls, goblins, duergar - rather than the Iron Hills' peaceful one. */
    public static Biome makeBiomeEredMithrin(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.0F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.0F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11184810))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4020182)
                        .foliageColorOverride(6974058)
                        .grassColorOverride(10987431)
                        .build())
                .mobSpawnSettings(hithaeglirSpawning().build())
                .generationSettings(ironHillsGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Rhudaur: the cold troll-fells between the Ettenmoors and the Trollshaws. */
    public static Biome makeBiomeRhudaur(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.4F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.4F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11184810))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4020182)
                        .foliageColorOverride(5000268)
                        .grassColorOverride(6058346)
                        .build())
                .mobSpawnSettings(barrowSpawning().build())
                .generationSettings(barrowGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

/**
     * Rhun: the dry steppe east of Mirkwood and round the inland sea, whose shore the drawn water lays.
     * <p>
     * It was Gladden's grass, which is a wet field in the Vales of Anduin - the wrong country for the plain
     * that runs from Mirkwood's edge to the Orocarni, and the reason the east read as more of the west.
     */
    public static Biome makeBiomeRhun(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.9F)
                .downfall(0.2F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.9F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12697274))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(10663026)
                        .grassColorOverride(11118421)
                        .build())
                .mobSpawnSettings(rohanSpawning().build())
                .generationSettings(gladdenGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * The empty east: the wasteland canon leaves unpeopled beyond Rhun. The ground is bare and it is
     * nobody's country, which is why it is its own biome and not the Haradwaith's dune.
     */
    public static Biome makeBiomeEasternWaste(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(1.0F)
                .downfall(0.1F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.0F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(13158600))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(789516))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(9079434)
                        .grassColorOverride(10066329)
                        .build())
                .mobSpawnSettings(angmarSpawning().build())
                .generationSettings(angmarGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Moria: the halls under the Misty Mountains. The surface above keeps the range's own biome and ground;
     * this is the rock beneath it, handed out by the biome source below Moria's roof. Dark, dry and still,
     * with the fog close in so a hall reads as depth rather than weather.
     */
    public static Biome makeBiomeMoria(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return foggedBiome(8.0F, 48.0F)
                .hasPrecipitation(false)
                .temperature(0.9F)
                .downfall(0.0F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(0x0A0A0A))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x0A0A0A))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x0A0A0A))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(0x0F0F0F)
                        .foliageColorOverride(0x2B2B24)
                        .grassColorOverride(0x2B2B24)
                        .build())
                .mobSpawnSettings(hithaeglirSpawning().build())
                .generationSettings(hithaeglirGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Umbar: the corsairs' haven and its dry brown hills, on the warm coast below Belfalas, held by the
     * Haradwaith's own people rather than Gondor's. */
    public static Biome makeBiomeUmbar(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(1.2F)
                .downfall(0.3F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.2F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(13426175))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(7377486)
                        .grassColorOverride(10066206)
                        .build())
                .mobSpawnSettings(haradwaithSpawning().build())
                .generationSettings(gondorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Dorwinion: the vineyards and gardens on the Sea of Rhun's north-west shore. */
    public static Biome makeBiomeDorwinion(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(1.1F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(6581840)
                        .grassColorOverride(8106000)
                        .build())
                .mobSpawnSettings(gladdenSpawning().build())
                .generationSettings(gladdenGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Cardolan: the downs south of the Shire, between the Baranduin and the Greyflood. */
    public static Biome makeBiomeCardolan(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(6581840)
                        .grassColorOverride(8106000)
                        .build())
                .mobSpawnSettings(emptyLandsSpawning().build())
                .generationSettings(eriadorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Minhiriath: the grey, empty coast between the Baranduin and the Greyflood. */
    public static Biome makeBiomeMinhiriath(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11843706))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(7241824)
                        .grassColorOverride(8558954)
                        .build())
                .mobSpawnSettings(emptyLandsSpawning().build())
                .generationSettings(eriadorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Enedwaith: the wet interior between the Greyflood and Dunland, north of the Isen. */
    public static Biome makeBiomeEnedwaith(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.7F)
                .downfall(0.9F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.7F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11184810))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(6328900)
                        .grassColorOverride(8160094)
                        .build())
                .mobSpawnSettings(dunlandSpawning().build())
                .generationSettings(dunlandGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

/** Eregion, the holly country west of the mountains and south of the Trollshaws. */
    public static Biome makeBiomeEregion(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.9F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(4351321)
                        .grassColorOverride(6985776)
                        .build())
                .mobSpawnSettings(eregionSpawning().build())
                .generationSettings(firienGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** The Ettenmoors: the cold fells between Angmar and Rhudaur, above the road out of the Trollshaws. */
    public static Biome makeBiomeEttenmoors(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.1F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11184810))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4020182)
                        .foliageColorOverride(6974058)
                        .grassColorOverride(9013642)
                        .build())
                .mobSpawnSettings(dunlandSpawning().build())
                .generationSettings(dunlandGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** The Brown Lands: the barren ground north of Mordor that the Last Alliance left bare. */
    public static Biome makeBiomeBrownLands(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.8F)
                .downfall(0.1F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11316396))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(789516))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(9079434)
                        .grassColorOverride(10519131)
                        .build())
                .mobSpawnSettings(dagorladSpawning().build())
                .generationSettings(dagorladGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** The Emyn Muil: the bare, broken rock between Rohan and the Dagorlad. */
    public static Biome makeBiomeEmynMuil(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11184810))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(6974058)
                        .grassColorOverride(8421504)
                        .build())
                .mobSpawnSettings(emptyLandsSpawning().build())
                .generationSettings(firienGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Eryn Vorn: the dark wood on the western cape, south of Lindon and its blue mountains. */
    public static Biome makeBiomeErynVorn(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.9F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(5921370))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(2772833)
                        .grassColorOverride(3629914)
                        .build())
                .mobSpawnSettings(oldForestForestSpawning().build())
                .generationSettings(oldForestForestGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Dale: the north-east's open ground below Erebor, on the Long Lake the drawn water fills. */
    public static Biome makeBiomeDale(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.4F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.4F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12632301))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(5993082)
                        .grassColorOverride(8160086)
                        .build())
                .mobSpawnSettings(eriadorSpawning().build())
                .generationSettings(eriadorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Belfalas: the warm coast of south Gondor, between the Ered Nimrais and the Bay. */
    public static Biome makeBiomeBelfalas(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(1.1F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(13426175))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4445678)
                        .foliageColorOverride(6056834)
                        .grassColorOverride(8160086)
                        .build())
                .mobSpawnSettings(gondorSpawning().build())
                .generationSettings(gondorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /** Khand: the dry plains east of Mordor, where the Variags ride. */
    public static Biome makeBiomeKhand(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(1.2F)
                .downfall(0.25F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.2F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(13421772))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(4159204)
                        .foliageColorOverride(10658968)
                        .grassColorOverride(11448723)
                        .build())
                .mobSpawnSettings(khandSpawning().build())
                .generationSettings(haradwaithGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeOldForest(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        oldForestForestGen(placedFeatureGetter, carverGetter);
        oldForestForestSpawning();
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.9F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(5988193))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(5541815))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS,
                        new AmbientSounds(Optional.of(SoundEvents.AMBIENT_CRIMSON_FOREST_LOOP), Optional.of(AmbientMoodSettings.LEGACY_CAVE_SETTINGS), List.of()))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.FANGORNOAK_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(54011)
                        .foliageColorOverride(5163086)
                        .grassColorOverride(5163086)
                        .build())
                .mobSpawnSettings(oldForestForestSpawning().build())
                .generationSettings(oldForestForestGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeBarrowDowns(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        barrowGen(placedFeatureGetter, carverGetter);
        barrowSpawning();
        return foggedBiome(4.0F, 64.0F)
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(11119017))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(5541815))
                // A low mist among the barrows, closing well before the downs run out.
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.PATH_OF_UNDEAD))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(808080)
                        .foliageColorOverride(14481884)
                        .grassColorOverride(14481884)
                        .build())
                .mobSpawnSettings(barrowSpawning().build())
                .generationSettings(barrowGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeLorinad(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        lorinadGen(placedFeatureGetter, carverGetter);
        lorinadSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.7F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.7F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xD8CDA6))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x7C8A5E))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(TolkienSounds.MUSIC_DISC_LIGHTOFLOTHLORIEN)))
                // 26.1 takes a list here; the old single-valued builder kept only the mallorn leaves,
                // so the second particle is the one that used to survive.
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.MALLORN_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(54011)
                        .foliageColorOverride(0x9DA24A)
                        .grassColorOverride(0x7E8B3E)
                        .build())
                .mobSpawnSettings(lorinadSpawning().build())
                .generationSettings(lorinadGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeMordor(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        mordorGen(placedFeatureGetter, carverGetter);
        mordorSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(2.0F)
                .downfall(0.0F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(2.0F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.ASH, 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0)
                        .foliageColorOverride(2329)
                        .grassColorOverride(2329)
                        .build())
                .mobSpawnSettings(mordorSpawning().build())
                .generationSettings(mordorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeNurn(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        nurnGen(placedFeatureGetter, carverGetter);
        nurnSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(1.2F)
                .downfall(0.2F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.2F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                // The sea of Nurnen is fed by the ash of Mordor, so the water fog is not blue.
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x5A4D33))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.ASH, 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x9A8455)
                        .foliageColorOverride(0x8A9A4F)
                        .grassColorOverride(0x9BAA5F)
                        .build())
                .mobSpawnSettings(nurnSpawning().build())
                .generationSettings(nurnGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeAshMountain(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        mordorGen(placedFeatureGetter, carverGetter);
        mordorSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false)
                .temperature(0.7F)
                .downfall(0.1F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.7F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.ASH, 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0)
                        .foliageColorOverride(2329)
                        .grassColorOverride(2329)
                        .build())
                .mobSpawnSettings(mordorSpawning().build())
                .generationSettings(mordorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeMarshes(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        marshesGen(placedFeatureGetter, carverGetter);
        marshesSpawning();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.9F)
                .downfall(0.9F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.9F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(5988193))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP)))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.ASH, 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(14745540)
                        .foliageColorOverride(6316071)
                        .grassColorOverride(6316071)
                        .build())
                .mobSpawnSettings(marshesSpawning().build())
                .generationSettings(marshesGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * The Dead Marshes: the drowned battlefield north of the Black Gate, and the one place in Arda the
     * building is meant to be felt before it is seen. The fog closes at forty blocks, so the far bank is
     * never there and a figure in the water appears out of nothing; the sky and the water are the colours
     * of a fen under cloud, and the only light in them is what the marsh gives off itself.
     * <p>
     * The spawn list has no fell spirits in it: the bodies in the water are laid by the generation, and a
     * spirit that spawned as a monster would walk the shore. What does spawn is the hag, the swarm and the
     * crows, at rates low enough that the marsh stays quiet.
     */
    public static Biome makeBiomeDeadMarshes(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        var generation = deadMarshesGen(placedFeatureGetter, carverGetter);
        var spawning = deadMarshesSpawning();
        return foggedBiome(0.0F, 40.0F)
                .hasPrecipitation(true)
                .temperature(0.6F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(0x1A201C))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x252B24))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x11160F))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SOUL, 0.0125F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x1E2A1A)
                        .foliageColorOverride(0x3C4632)
                        .grassColorOverride(0x46513A)
                        .build())
                .mobSpawnSettings(spawning.build())
                .generationSettings(generation.build())
                .build();
    }

    /**
     * Angmar, the Witch-king's country: a subarctic highland, open and cold under a low grey sky.
     *
     * <p>The wind never stops, so the fog sits far out and the falling weather is snow. The ground is
     * thin cold soil over broken stone, dressed by {@code TolkienSurfaceRules}, and what grows on it is
     * the blighted growth of the enemy's country: brambles, deadwood and the stumps of what little wood
     * ever stood here. The snowflake particles are thin enough to read as weather, not as a whiteout.
     */
    public static Biome makeBiomeAngmar(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        var generation = angmarGen(placedFeatureGetter, carverGetter);
        var spawning = angmarSpawning();
        return foggedBiome(32.0F, 160.0F)
                .hasPrecipitation(true)
                .temperature(-0.1F)
                .downfall(0.3F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(-0.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x9AA3A8))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x24394A))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SNOWFLAKE, 0.0125F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x24394A)
                        .foliageColorOverride(0x5F6B4E)
                        .grassColorOverride(0x6B6F52)
                        .build())
                .mobSpawnSettings(spawning.build())
                .generationSettings(generation.build())
                .build();
    }

    /**
     * Malenhad: the marsh at Angmar's south-west, where the drawing goes flat at 82 and the sheet puts
     * the country's fen. Angmar's cold and Angmar's fog, with a fen's own water and the reeds and pools
     * that make a drawn flat read as water standing in it - the same ground as the Wetwang, without its
     * trees, because under this sky a fen is reeds and standing water rather than a drowned wood.
     * <p>
     * The temperature is Angmar's, below the game's 0.15 snow line, so the weather is snow, but the biome
     * has no freeze feature: snow and ice would cover only the Malenhad rectangle and leave a hard edge
     * against Angmar. The pools stay open water all year. The sky and fog are the fen's own grey-green, a
     * little closer than Angmar's, and the snowflake particles match the country's snowfall.
     */
    public static Biome makeBiomeMalenhad(HolderGetter<PlacedFeature> placedFeatureGetter,
                                          HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return foggedBiome(24.0F, 128.0F)
                .hasPrecipitation(true)
                .temperature(-0.1F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(0x8C9792))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xA7B0AA))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x2C3A32))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SNOWFLAKE, 0.0125F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x2F3F33)
                        .foliageColorOverride(0x5A6647)
                        .grassColorOverride(0x5F6B4E)
                        .build())
                .mobSpawnSettings(angmarSpawning().build())
                .generationSettings(malenhadGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Dragon territory: the cold north-east where the eastern Grey Mountains meet the northern
     * waste, claimed by dragons. Snow and scorched dark rock under a low grey sky, scarred by the
     * craters of old strikes, hollowed by caverns wide enough for a dragon to fly into, and dotted
     * with the ruins of the outposts built to hold it. Cold enough for snow, hostile, and sparse.
     */
    public static Biome makeBiomeDragonTerritory(HolderGetter<PlacedFeature> placedFeatureGetter,
                                                 HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return foggedBiome(24.0F, 160.0F)
                .hasPrecipitation(true)
                .temperature(-0.2F)
                .downfall(0.2F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(-0.2F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x9A938E))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x2E3A42))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.SNOWFLAKE, 0.0125F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x2F3F4A)
                        .foliageColorOverride(0x5B5E55)
                        .grassColorOverride(0x69695C)
                        .build())
                .mobSpawnSettings(dragonTerritorySpawning().build())
                .generationSettings(dragonTerritoryGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeForochel(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        forochelGen(placedFeatureGetter, carverGetter);
        forochelSpawning();
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(-0.5F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(-0.5F)))
                // Snow-blind white, at half the view.
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xF2F6F8))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4020182)
                        .build())
                .mobSpawnSettings(forochelSpawning().build())
                .generationSettings(forochelGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    public static Biome makeBiomeForochelSlopes(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        forochelSlopesGen(placedFeatureGetter, carverGetter);
        forochelSlopesSpawning();
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(-0.7F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(-0.7F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xF2F6F8))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4020182)
                        .build())
                .mobSpawnSettings(forochelSlopesSpawning().build())
                .generationSettings(forochelSlopesGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Forodwaith, the northern waste: bare snow over rock from the Ice Bay to the northern sea. It is the coldest country
     * of the map, and the one thing it holds is snow: the weather leaves a layer on every flat block, the water freezes
     * where it touches, and nothing grows. Its fog is white at half the view, as Forochel's is.
     */
    public static Biome makeBiomeForodwaith(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(-0.9F)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(-0.9F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xE6EFF5))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(329011)
                        .build())
                .mobSpawnSettings(forodwaithSpawning().build())
                .generationSettings(forodwaithGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * The Wild Wood: the broadleaf belt the maps draw across Rhovanion, between Mirkwood's southern
     * edge and the Brown Lands. It is a wood of the enemy's country, so it is fogged like Mirkwood
     * but with a lighter, greener mist, and its ground is a brighter green than that wood's floor.
     */
    public static Biome makeBiomeWildWood(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return foggedBiome(8.0F, 144.0F)
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.6F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x89A66B))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x3F76E4))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_WARPED_FOREST_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x3F76E4)
                        .foliageColorOverride(0x4E8C3A)
                        .grassColorOverride(0x4E8C3A)
                        .build())
                .mobSpawnSettings(wildWoodSpawning().build())
                .generationSettings(wildWoodGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Rohan, the Mark: open grass with the noon light the north does not get, a little warmer and
     * drier than the fields beside it, and a settled land's music rather than a wild one's.
     */
    public static Biome makeBiomeRohan(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(1.1F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(12638463))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(329011)
                        .foliageColorOverride(0x8FA83C)
                        .grassColorOverride(0x9AB54A)
                        .build())
                .mobSpawnSettings(rohanSpawning().build())
                .generationSettings(rohanGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Ered Nimrais, the white wall between the Mark and Gondor. A cold, snowblind range like Forochel
     * to look at, and like the Misty Mountains in what grows on it; its stone is laid by
     * {@code TolkienSurfaceRules.whiteMountainsSurface}.
     */
    public static Biome makeBiomeWhiteMountains(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return foggedBiome(8.0F, 96.0F)
                .hasPrecipitation(true)
                .temperature(0.0F)
                .downfall(0.4F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.0F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xF0F4F7))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_WARPED_FOREST_MOOD))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x718568)
                        .grassColorOverride(0x7E9174)
                        .build())
                .mobSpawnSettings(whiteMountainsSpawning().build())
                .generationSettings(whiteMountainsGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Dunland and the worn hills: the green hill country of Enedwaith, Minhiriath, Cardolan and the
     * Weather Hills, greyer and gustier than the settled lands it lies between.
     */
    public static Biome makeBiomeDunland(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.6F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.6F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x6E8F4A)
                        .grassColorOverride(0x7C9B52)
                        .build())
                .mobSpawnSettings(dunlandSpawning().build())
                .generationSettings(dunlandGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Lindon, the green land behind the Grey Havens, west of Ered Luin. The elves' own country: the
     * Shire's grass with an elven wood's colours over it.
     */
    public static Biome makeBiomeLindon(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(Musics.createGameMusic(TolkienSounds.MUSIC_DISC_LIGHTOFLOTHLORIEN)))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_CRIMSON_FOREST_LOOP))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x4EAD4E)
                        .grassColorOverride(0x5CB35C)
                        .build())
                .mobSpawnSettings(lindonSpawning().build())
                .generationSettings(lindonGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * The fields of Gondor, from Anorien down to Belfalas. Green, well watered and warm, with the
     * white flowers the kingdom is named for in the mod's own palette rather than the Shire's.
     */
    public static Biome makeBiomeGondor(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(1.1F)
                .downfall(0.45F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(1.1F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.LEBETHRON_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x4F9E46)
                        .grassColorOverride(0x62AB4E)
                        .build())
                .mobSpawnSettings(gondorSpawning().build())
                .generationSettings(gondorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Eriador, the lost realm of Arnor: Bree-land and the downs about it, green and settled, with
     * Bree and the hobbit villages of the Shire's eastern fringe among its fields.
     */
    /**
     * The Trollshaws, the hill-trolls' wood. A cool upland forest rather than a lowland one, so it is
     * greyer and more open than Firien beside it: the light of a northern autumn, the water of a
     * mountain river, and grass and leaves darker than the fields below the hills.
     */
    public static Biome makeBiomeTrollshaws(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        var generation = trollshawsGen(placedFeatureGetter, carverGetter);
        var spawning = trollshawsSpawning();
        return foggedBiome(24.0F, 128.0F)
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0x8FA6B8))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x1E3A4A))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x3F76E4)
                        .foliageColorOverride(0x5F7C3F)
                        .grassColorOverride(0x6E8B4A)
                        .build())
                .mobSpawnSettings(spawning.build())
                .generationSettings(generation.build())
                .build();
    }

    /**
     * Open water, and the one body every water biome is made of.
     * <p>
     * A lake is a lake whatever its name: the same water, the same plants, the same fish, and the same
     * open sky. What a player reads is the biome's own name, so each of the named ones differs only in the
     * colour of its water and the light over it - Rhun's eastern water is deeper and colder than Evendim's,
     * and Nurnen's stands under Mordor's ash - rather than in anything it generates.
     */
    private static Biome waterBiome(HolderGetter<PlacedFeature> placedFeatureGetter,
                                    HolderGetter<ConfiguredWorldCarver<?>> carverGetter,
                                    int water, int sky, int fog, float temperature) {
        var generation = waterGen(placedFeatureGetter, carverGetter);
        var spawning = waterSpawning();
        return foggedBiome(96.0F, 320.0F)
                .hasPrecipitation(true)
                .temperature(temperature)
                .downfall(0.5F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(sky))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(fog))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(water))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(water)
                        .build())
                .mobSpawnSettings(spawning.build())
                .generationSettings(generation.build())
                .build();
    }

    public static Biome makeBiomeRiver(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x3F76E4, 0x78A7FF, 0xC0D8FF, 0.5F);
    }

    public static Biome makeBiomeLake(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x3F76E4, 0x78A7FF, 0xC0D8FF, 0.5F);
    }

    public static Biome makeBiomeRiverAnduin(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x2F6E9E, 0x7FA8C9, 0xB6CFE2, 0.6F);
    }

    public static Biome makeBiomeRiverCelduin(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x2C6A86, 0x83A5B5, 0xB4C6D0, 0.5F);
    }

    public static Biome makeBiomeRiverGwathlo(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x356F8A, 0x8FAFC2, 0xBCCFDC, 0.5F);
    }

    public static Biome makeBiomeRiverLune(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x2B6478, 0x86A9B6, 0xB9CDD6, 0.45F);
    }

    /**
     * The Brandywine, the Baranduin: the Shire's eastern border and the river its own folk call the
     * Brandywine, wide and slow with Eriador's silt in it - so its water is greener and lighter than the
     * Lune's beside it, and it is temperate where that river is cold.
     */
    public static Biome makeBiomeRiverBrandywine(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x2E6F72, 0x8AB2BC, 0xBFD6D8, 0.5F);
    }

    public static Biome makeBiomeLakeEvendim(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x2E5F8A, 0x6E93BE, 0xA8C0D8, 0.4F);
    }

    public static Biome makeBiomeSeaOfRhun(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x1F5C74, 0x6C93A8, 0x9FB6C4, 0.6F);
    }

    public static Biome makeBiomeSeaOfNurnen(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x243F33, 0x6A7F72, 0x93A398, 0.7F);
    }

    public static Biome makeBiomeLongLake(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return waterBiome(placedFeatureGetter, carverGetter, 0x2D6489, 0x7A9FBB, 0xA9C3D6, 0.35F);
    }

    public static Biome makeBiomeEriador(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.8F)
                .downfall(0.8F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.8F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(10518688))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(329011))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.00625F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(4159204)
                        .foliageColorOverride(0x54A34C)
                        .grassColorOverride(0x6BB055)
                        .build())
                .mobSpawnSettings(eriadorSpawning().build())
                .generationSettings(eriadorGen(placedFeatureGetter, carverGetter).build())
                .build();
    }

    /**
     * Imladris, the hidden valley under the western feet of the Misty Mountains.
     * <p>
     * A cool, semi-continental hollow inside an alpine gorge: pine and fir hold the walls above it and
     * the mountain's own rock shows through them, while the floor - sheltered, wet, and warm enough for
     * it - is broadleaf, oak and beech over deep grass, with gardens and terraces rather than a wild
     * forest floor. The water is the valley's whole weather: it falls into the hollow off the mountains
     * and leaves it by the Bruinen, which is what the springs, the ferns and the sound of it are for.
     * <p>
     * Its fog is set far out, unlike the Trollshaws' closing mist. The valley is meant to be looked
     * across, from the road at its rim to the houses at its heart; a countryside that hides its own
     * walls in fog is a countryside a player cannot find their way down into.
     */
    public static Biome makeBiomeImladris(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        var generation = imladrisGen(placedFeatureGetter, carverGetter);
        var spawning = imladrisSpawning();
        return foggedBiome(48.0F, 192.0F)
                .hasPrecipitation(true)
                .temperature(0.5F)
                .downfall(0.7F)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, ARGB.opaque(getSkyColorWithTemperatureModifier(0.5F)))
                .setAttribute(EnvironmentAttributes.FOG_COLOR, ARGB.opaque(0xA9C3D6))
                .setAttribute(EnvironmentAttributes.WATER_FOG_COLOR, ARGB.opaque(0x24485C))
                .setAttribute(EnvironmentAttributes.AMBIENT_SOUNDS, ambientLoop(TolkienSounds.MEDIEVAL_CITY))
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(TolkienParticleTypes.CULUMALDA_LEAVES.get(), 0.003125F))
                .specialEffects((new BiomeSpecialEffects.Builder())
                        .waterColor(0x3E8CC8)
                        .foliageColorOverride(0x4C7A3E)
                        .grassColorOverride(0x5E8F4C)
                        .build())
                .mobSpawnSettings(spawning.build())
                .generationSettings(generation.build())
                .build();
    }
}
