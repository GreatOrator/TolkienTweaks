package com.greatorator.tolkienmobs.world.registration;

import com.greatorator.tolkienmobs.init.TolkienEntities;
import com.greatorator.tolkienmobs.world.components.placements.TolkienPlacedFeatures;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.Carvers;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public abstract class BiomeHelper {
	public static int getSkyColorWithTemperatureModifier(float temp) {
		float lvt_1_1_ = temp / 3.0F;
		lvt_1_1_ = Mth.clamp(lvt_1_1_, -1.0F, 1.0F);
		return Mth.hsvToRgb(0.62222224F - lvt_1_1_ * 0.05F, 0.5F + lvt_1_1_ * 0.1F, 1.0F);
	}

		// Mob Spawning
	/**
	 * One country's own people in its spawn list.
	 *
	 * <p>26.1 cannot spawn a {@link MobCategory#MISC} mob out of biome data: its
	 * {@code NaturalSpawner} leaves the misc list out of the categories it rolls and refuses a MISC
	 * entry when it does meet one, and {@link MobSpawnSettings.SpawnerData} quietly replaces such a
	 * mob with a pig as it is built. That is what turned every NPC in these lists into
	 * {@code minecraft:pig}. Arda's people are registered {@link MobCategory#CREATURE} for it, and
	 * this refuses to write the biome data if one is ever named against a category that cannot
	 * spawn, rather than letting a country fill with pigs again.
	 */
	private static MobSpawnSettings.SpawnerData npc(EntityType<?> type, int min, int max) {
		if (type.getCategory() != MobCategory.CREATURE) {
			throw new IllegalStateException("NPC " + EntityType.getKey(type) + " is a "
					+ type.getCategory().getName() + " mob, and 26.1 spawns none of those from biome data");
		}
		return new MobSpawnSettings.SpawnerData(type, min, max);
	}

	public static MobSpawnSettings.Builder lorinadSpawning() {

			return new MobSpawnSettings.Builder()
					.addSpawn(MobCategory.CREATURE, 35, npc(TolkienEntities.ENTITY_TTM_ELVES.get(), 1, 2))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
					.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
					.addMobCharge(TolkienEntities.ENTITY_TTM_ELVES.get(), 0.6, 0.15)
					.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
					.addMobCharge(EntityType.PIG, 0.6, 0.15)
					.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
					.addMobCharge(EntityType.COW, 0.6, 0.15)
					.addMobCharge(EntityType.HORSE, 0.6, 0.15)
					.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
					.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
	}

	/**
	 * The Iron Hills are the Lonely Mountain's own country: Dale, Esgaroth and the dwarf-city under
	 * Erebor stand in them, so the hills carry dwarves and their flocks - the battle goats of the
	 * mod's own making, one in a hundred of which comes with a dwarf already in the saddle, in place
	 * of vanilla's shepherds' sheep. They are tagged a heartland, which means this list names no
	 * monster at all - it used to hand the hills to the Haradrim.
	 */
	public static MobSpawnSettings.Builder ironHillsSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_DWARF.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOAT.get(), 1, 3))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_DWARF.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOAT.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * The Blue Mountains are a heartland - Belegost and Nogrod stand in them, and the dwarven
	 * village brings the range's own people - so the slopes carry only the creatures that live
	 * there, the dwarves' battle goats and the crebain. They used to hand the range to the goblins
	 * of the deep.
	 */
	public static MobSpawnSettings.Builder blueMountainsSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOAT.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 1, 3))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOAT.get(), 0.6, 0.15)
				.addMobCharge(EntityType.RABBIT, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder gladdenSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_HUMAN.get(), 1, 5))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HUMAN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder dagorladSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SWARM.get(), 1, 1))
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SWARM.get(), 0.6, 0.15);
	}

	/**
	 * Harad. The southrons' own country, so it carries their traders as well as the mumakil the
	 * Haradrim ride. The trader is one entry of five against the beasts, which is a meeting every
	 * sixty-odd chunks of the country rather than a fixture of it, and a trader is only ever placed
	 * as the country is made - see {@code TolkienEventBusEvents} - so he is met in the field rather
	 * than gathered around whoever stands still in it.
	 */
	public static MobSpawnSettings.Builder haradwaithSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_HARADRIM.get(), 1, 4))
				.addSpawn(MobCategory.CREATURE, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MUMAKIL.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 5, npc(TolkienEntities.ENTITY_TTM_SOUTHRON.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_SOUTHRON.get(), 0.6, 0.15)
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 1))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HARADRIM.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_MUMAKIL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder hithaeglirSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_TROLL.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 5))
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_DUERGAR.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 15, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_TROLL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_DUERGAR.get(), 0.6, 0.15)
				.addMobCharge(EntityType.GOAT, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * Gundabad's people: the tribes of the northern capital, the wargs bred on its slopes and the duergar
	 * in the halls under it. The counts are larger than the pass carries, because the books put an army
	 * here rather than a band - and the duergar stand in for the dwarves the notes name, since the
	 * Longbeards lost the mountain and the halls under it are held against everyone else.
	 */
	public static MobSpawnSettings.Builder gundabadSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 2, 6))
				.addSpawn(MobCategory.MONSTER, 30, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_ORC.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 2, 4))
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_DUERGAR.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_ORC.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_DUERGAR.get(), 0.6, 0.15)
				.addMobCharge(EntityType.GOAT, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * The dragon territory's people: the scavengers and raiders that live under a dragon's notice.
	 * Goblins, trolls and duergar in the caves and ruins, wargs and goats on the mountain, crebain in
	 * the air. No villagers and no herds.
	 */
	public static MobSpawnSettings.Builder dragonTerritorySpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_TROLL.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_DUERGAR.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_TROLL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_DUERGAR.get(), 0.6, 0.15)
				.addMobCharge(EntityType.GOAT, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * Eregion is a peaceful country - Hollin after the rings were made, empty of everything but the
	 * Elves who pass through it - so its list is Firien's without the wild Hurons that walk that
	 * country's hills. Its tag and its list say the same thing now.
	 */
	public static MobSpawnSettings.Builder eregionSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 35, npc(TolkienEntities.ENTITY_TTM_ELVES.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addMobCharge(TolkienEntities.ENTITY_TTM_ELVES.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
	}
	public static MobSpawnSettings.Builder firienSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 35, npc(TolkienEntities.ENTITY_TTM_ELVES.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_HURON.get(), 1, 5))
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addMobCharge(TolkienEntities.ENTITY_TTM_ELVES.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_HURON.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder shireSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_HOBBIT.get(), 1, 5))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HOBBIT.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder oldForestForestSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_HURON.get(), 1, 5))
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HURON.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder barrowSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BARROW.get(), 1, 5))
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SWARM.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_BARROW.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SWARM.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * Angmar's own people: the Witch-king's orcs and uruks, the wargs that run with them, and the
	 * wolves and crebain of the cold. The country answers to the East, so this list names monsters and
	 * nothing peaceful - a heartland's sheep and farmers have no business in it.
	 */
	public static MobSpawnSettings.Builder angmarSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 3))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder mirkwoodSpookySpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 55, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MIRKWOODSPIDER.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.30)
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.30)
				.addMobCharge(TolkienEntities.ENTITY_TTM_MIRKWOODSPIDER.get(), 0.6, 0.02)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.30);
	}

	public static MobSpawnSettings.Builder mirkwoodSpawning() {

        return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 5))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FELLSPIRIT.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MIRKWOODSPIDER.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 4))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FELLSPIRIT.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_MIRKWOODSPIDER.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	public static MobSpawnSettings.Builder fangornForestSpawning() {

        return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_TREEENT.get(), 1, 1))
				.addMobCharge(TolkienEntities.ENTITY_TTM_TREEENT.get(), 0.6, 0.15);
	}

	/**
	 * Mordor, the orcs' own country, which is where their traders walk - and the Ash Mountains with
	 * it, since they share this list. The trader is the country's only creature, so what keeps him a
	 * rare meeting rather than one at every turn is Mordor's own
	 * generation rate: an entry this bare is otherwise rolled into a tenth of the country's chunks,
	 * and a hundredth is a trader every thousand blocks or so. A trader is placed only as a country
	 * is made, never by the tick pass, so that rate is the whole story. Nurn, inside the same ring,
	 * carries the same trader among its farmers - see {@link #nurnSpawning()}.
	 */
	public static MobSpawnSettings.Builder mordorSpawning() {

        return new MobSpawnSettings.Builder()
				.creatureGenerationProbability(0.01F)
				.addSpawn(MobCategory.CREATURE, 1, npc(TolkienEntities.ENTITY_TTM_ORC_TRADER.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_ORC_TRADER.get(), 0.6, 0.15)
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 5))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 4))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}    /** Nurn is worked ground inside Mordor, so the same wardens patrol it, and its farms are where
     * the dark tower's own traders come to deal - the trader is one entry of nine in its creature
     * list, a meeting every ninety chunks or so of farmland. */
    public static MobSpawnSettings.Builder nurnSpawning() {

        return new MobSpawnSettings.Builder()
                .addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 4))
                .addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 3))
                .addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 1, 4))
                .addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 1, 2))
                .addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 4))
                .addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 3))
                .addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 3))
                .addSpawn(MobCategory.CREATURE, 2, npc(TolkienEntities.ENTITY_TTM_ORC_TRADER.get(), 1, 2))
                .addMobCharge(TolkienEntities.ENTITY_TTM_ORC_TRADER.get(), 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_MORDORORC.get(), 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_URUKHAI.get(), 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
                .addMobCharge(EntityType.SHEEP, 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
    }

    public static MobSpawnSettings.Builder marshesSpawning() {

        return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FELLSPIRIT.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SWAMPHAG.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SWARM.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 5))
				.addMobCharge(TolkienEntities.ENTITY_TTM_FELLSPIRIT.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SWAMPHAG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SWARM.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

    public static MobSpawnSettings.Builder forochelSpawning() {

        return new MobSpawnSettings.Builder()
                .addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_HUMAN.get(), 1, 5))
                .addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.POLAR_BEAR, 1, 2))
                .addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 2, 4))
                .addSpawn(MobCategory.CREATURE, 15, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3))
                .addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
                .addMobCharge(TolkienEntities.ENTITY_TTM_HUMAN.get(), 0.6, 0.15)
                .addMobCharge(EntityType.POLAR_BEAR, 0.6, 0.15)
                .addMobCharge(EntityType.RABBIT, 0.6, 0.15)
                .addMobCharge(EntityType.GOAT, 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15);
    }

    /**
     * The north waste's spawn list: the few beasts that live on bare snow and rock. It is tagged sparse and cold, so it
     * keeps little else.
     */
    public static MobSpawnSettings.Builder forodwaithSpawning() {

        return new MobSpawnSettings.Builder()
                .addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(EntityType.POLAR_BEAR, 1, 2))
                .addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 2))
                .addSpawn(MobCategory.CREATURE, 6, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 1, 3))
                .addMobCharge(EntityType.POLAR_BEAR, 0.6, 0.15)
                .addMobCharge(EntityType.GOAT, 0.6, 0.15)
                .addMobCharge(EntityType.RABBIT, 0.6, 0.15);
    }

    public static MobSpawnSettings.Builder forochelSlopesSpawning() {

        return new MobSpawnSettings.Builder()
                .addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_TROLL.get(), 1, 2))
                .addSpawn(MobCategory.MONSTER, 45, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 5))
                .addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.POLAR_BEAR, 1, 2))
                .addSpawn(MobCategory.CREATURE, 15, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 3))
                .addMobCharge(TolkienEntities.ENTITY_TTM_TROLL.get(), 0.6, 0.15)
                .addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
                .addMobCharge(EntityType.POLAR_BEAR, 0.6, 0.15)
                .addMobCharge(EntityType.GOAT, 0.6, 0.15);
    }

	/**
	 * The Wild Wood's spawn list. The wood is the enemy's country: its orcs hold it, its spiders nest
	 * in it and the vale's brigands hide in it, and it is tagged hostile, so it keeps them whatever
	 * else is placed there. Wolves, crebain and squirrels are the only quiet company in it.
	 */
	public static MobSpawnSettings.Builder wildWoodSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_MIRKWOODSPIDER.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 3))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_GOBLIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_MIRKWOODSPIDER.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15);
	}

	/**
	 * The Mark. Rohan is a heartland - Edoras, Aldburg and the Hornburg stand in it - so its riders,
	 * herds and horses are the whole list and no monster is named.
	 */
	public static MobSpawnSettings.Builder rohanSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_HUMAN.get(), 1, 5))
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 2, 6))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HUMAN.get(), 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15);
	}

	/**
	 * Ered Nimrais. Nothing is settled above the Mark's valleys, so the white wall carries the wild
	 * things that live on stone: trolls out of the deeps, wargs on the passes, goats and wolves.
	 */
	public static MobSpawnSettings.Builder whiteMountainsSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_TROLL.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 15, new MobSpawnSettings.SpawnerData(EntityType.GOAT, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 2))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 3))
				.addMobCharge(TolkienEntities.ENTITY_TTM_TROLL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(EntityType.GOAT, 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * Dunland and the worn hills: Enedwaith, Minhiriath, Cardolan and the Weather Hills. Wild
	 * country, so the hillmen's brigands and their wargs keep it, among sheep and cattle.
	 */
	public static MobSpawnSettings.Builder dunlandSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 4))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15);
	}

	/**
	 * Lindon, the green land behind the Grey Havens. The elves' own country and a heartland, so the
	 * list is elves and their herds.
	 */
	public static MobSpawnSettings.Builder lindonSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_ELVES.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_ELVES.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15);
	}

	/**
	 * The fields of Gondor: Minas Tirith, Pelargir, Dol Amroth, Linhir and the rest stand in them,
	 * so the kingdom is a heartland and its people and herds are the whole list.
	 */
	public static MobSpawnSettings.Builder gondorSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 45, npc(TolkienEntities.ENTITY_TTM_HUMAN.get(), 1, 5))
				.addSpawn(MobCategory.CREATURE, 15, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HUMAN.get(), 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.DONKEY, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15);
	}

	/**
	 * Eriador: Bree-land and the lost realm of Arnor, whose towns - Bree, Archet, Combe, Staddle,
	 * Annuminas and Fornost - stand in it. A heartland, so hobbits, men and their herds, no monster.
	 */
	public static MobSpawnSettings.Builder eriadorSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 25, npc(TolkienEntities.ENTITY_TTM_HUMAN.get(), 1, 5))
				.addSpawn(MobCategory.CREATURE, 25, npc(TolkienEntities.ENTITY_TTM_HOBBIT.get(), 1, 5))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.PIG, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.CHICKEN, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.COW, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HUMAN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_HOBBIT.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(EntityType.PIG, 0.6, 0.15)
				.addMobCharge(EntityType.CHICKEN, 0.6, 0.15)
				.addMobCharge(EntityType.COW, 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15);
	}

	/**
	 * The Trollshaws. A temperate upland wood: beech and oak below, pine on the higher slopes, ferns and
	 * fallen timber under them, and the mod's own rubble where the rock shows through - the country is
	 * hilly and cut by gorges rather than flat, so its floor is never tidy. Aurochs and wolves keep it
	 * with the hill-trolls, and the brigands of the old Rhudaur forts hide in it.
	 */
	/**
	 * The valley's own people and its quiet company. No monster is named, because the valley is tagged
	 * peaceful and the hill-trolls of the country outside come no further than its rim. The elves are
	 * Arda's own people, registered as creatures for exactly this reason.
	 */
	public static MobSpawnSettings.Builder imladrisSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 35, npc(TolkienEntities.ENTITY_TTM_ELVES.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 3))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_ELVES.get(), 0.6, 0.15)
				.addMobCharge(EntityType.RABBIT, 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15);
	}

	/**
	 * The valley's ground: broadleaf on the floor with the tall grass, ferns and flowers of a tended
	 * place rather than a wild wood, elanor at the water, fallen mallorn leaves among the oak and beech,
	 * and the springs and lakes the vanilla forests ask for - the valley is made by water as much as by
	 * trees. No mountain trees: those belong to the walls, which are the Misty Mountains' ground and not
	 * this country's.
	 */
	public static BiomeGenerationSettings.Builder imladrisGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_ELANOR_PLACED_KEY);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MALLORN_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MALLORN_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);

		BiomeDefaultFeatures.addBirchTrees(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addForestGrass(biome);
		BiomeDefaultFeatures.addFerns(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultExtraVegetation(biome, true);
		BiomeDefaultFeatures.addCommonBerryBushes(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static MobSpawnSettings.Builder trollshawsSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 35, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_TROLL.get(), 1, 2))
				.addSpawn(MobCategory.MONSTER, 25, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 1, 3))
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_WARG.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 3))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 4))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SHEEP, 1, 4))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_TROLL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_BRIGAND.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_WARG.get(), 0.6, 0.15)
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15)
				.addMobCharge(EntityType.SHEEP, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15);
	}

	public static BiomeGenerationSettings.Builder trollshawsGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);

		// Beech and oak below the broken ground and pine above it: the mix the country is drawn with
		// rather than the single wood of a lowland forest.
		BiomeDefaultFeatures.addBirchTrees(biome);
		BiomeDefaultFeatures.addTaigaTrees(biome);
		BiomeDefaultFeatures.addMountainTrees(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addForestGrass(biome);
		BiomeDefaultFeatures.addFerns(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultExtraVegetation(biome, true);
		BiomeDefaultFeatures.addCommonBerryBushes(biome);
		addLegacyOres(biome);

		return biome;
	}

		// Biome Settings
	public static BiomeGenerationSettings.Builder lorinadGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_ELANOR_PLACED_KEY);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MALLORN_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_WOOD_ROOTS_SPREAD);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.AMMOLITE_ORE_PLACED_KEY);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MALLORN_FALLEN_LEAVES);

		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder ironHillsGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BADLANDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DWARVEN_MAPLE_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DWARVEN_MAPLE_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MITHRIL_ORE_PLACED_KEY);

		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addMountainTrees(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addForestGrass(biome);
		BiomeDefaultFeatures.addDefaultExtraVegetation(biome, true);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addExtraEmeralds(biome);
		BiomeDefaultFeatures.addFerns(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addCommonBerryBushes(biome);
		addLegacyOres(biome);

		return biome;
	}

	/**
	 * The Blue Mountains are the Iron Hills' generation with the mountain's own stone underfoot; the
	 * block itself is laid by {@code TolkienSurfaceRules.blueMountainsSurface}.
	 */
	public static BiomeGenerationSettings.Builder blueMountainsGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BADLANDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DWARVEN_MAPLE_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DWARVEN_MAPLE_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MOUNTAIN_STONE_PLACED_KEY);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MITHRIL_ORE_PLACED_KEY);

		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addMountainTrees(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addForestGrass(biome);
		BiomeDefaultFeatures.addDefaultExtraVegetation(biome, true);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addExtraEmeralds(biome);
		BiomeDefaultFeatures.addFerns(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addCommonBerryBushes(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder gladdenGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BADLANDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);

		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addForestGrass(biome);
		BiomeDefaultFeatures.addBadlandExtraVegetation(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addExtraEmeralds(biome);
		BiomeDefaultFeatures.addFerns(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addCommonBerryBushes(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder dagorladGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_BADLANDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);

		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultGrass(biome);
		BiomeDefaultFeatures.addBadlandExtraVegetation(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder haradwaithGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		BiomeDefaultFeatures.addDesertExtraDecoration(biome);
		BiomeDefaultFeatures.addDesertVegetation(biome);
		BiomeDefaultFeatures.addDesertExtraVegetation(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder hithaeglirGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DWARVEN_MAPLE_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DWARVEN_MAPLE_FALLEN_LOG);        biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MITHRIL_ORE_PLACED_KEY);

        BiomeDefaultFeatures.addMountainTrees(biome);
        // Summits go in above the trees but before the freeze, so the snow lands on them and none
        // of them is planted with a spruce.
        biome.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TolkienPlacedFeatures.PLACED_MOUNTAIN_PEAK);
        BiomeDefaultFeatures.addSurfaceFreezing(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		addLegacyOres(biome);

		return biome;
	}

	/**
	 * Gundabad's ground: the range's own rock and mountain trees, with the rockpiles and rubble of a
	 * mountain that has been quarried and fought over, and no fallen leaves - nothing broadleaf grows this
	 * far north. The peaks and the surface freezing go on last, as they do on the Misty Mountains, so the
	 * snow lies on the summits rather than under a spruce.
	 */
	public static BiomeGenerationSettings.Builder gundabadGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_ROCKPILE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MITHRIL_ORE_PLACED_KEY);

        BiomeDefaultFeatures.addMountainTrees(biome);
        biome.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TolkienPlacedFeatures.PLACED_MOUNTAIN_PEAK);
        BiomeDefaultFeatures.addSurfaceFreezing(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder firienGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.DARK_FOREST_VEGETATION);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER);

		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder shireGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_PIPEWEED);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_PIPEWEED_OLDTOBY);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_PIPEWEED_SOUTHLINCH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER);

		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder oldForestForestGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FOREST_FLOWERS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_FANGORN_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_FANGORN_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);

		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder barrowGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_ROCKPILE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEADWOOD_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);

		addLegacyOres(biome);

		return biome;
	}

	public static BiomeGenerationSettings.Builder mirkwoodSpookyGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {

		return new TolkienBiomeGenerationSettings(featureGetter, carverGetter)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_MIRKWOOD_PLACED_KEY)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MIRKWOOD_FALLEN_LOG)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MIRKWOOD_FALLEN_LEAVES)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS)
				// Webs hang off the mirkwood canopy, and the trees reach this biome through the
				// add_tree_mirkwood biome modifier, which appends them to the end of the vegetal
				// decoration step. Running webs in the last step is what guarantees the canopy is
				// standing before they go looking for it.
				.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TolkienPlacedFeatures.PLACED_WEBS);
	}

	public static BiomeGenerationSettings.Builder mirkwoodGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {

        return new TolkienBiomeGenerationSettings(featureGetter, carverGetter)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_MIRKWOOD_PLACED_KEY)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MIRKWOOD_FALLEN_LOG)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MIRKWOOD_FALLEN_LEAVES);
	}

	public static BiomeGenerationSettings.Builder fangornForestGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {

        return new TolkienBiomeGenerationSettings(featureGetter, carverGetter)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_JUNGLE)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_FANGORN_FALLEN_LOG)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_FANGORN_FALLEN_LEAVES);
	}

	public static BiomeGenerationSettings.Builder mordorGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {

        return new TolkienBiomeGenerationSettings(featureGetter, carverGetter)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_JUNGLE)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEADWOOD_FALLEN_LOG)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_BRAMBLES_PLACED_KEY)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_ROCKPILE)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STONE_SPIKE)
				.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.LAKE_LAVA_SURFACE)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE)
				.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MORGULIRON_ORE_PLACED_KEY)
				.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_SMALL_ANDESITE)
				.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_SMALL_DIORITE)
				.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_SMALL_GRANITE);
	}    /**
     * Nurn's land, without a trace of the vanilla lava. The vanilla springs and lava lakes are
     * deliberately left out - the aquifer still puts lava in the deepest bedrock layers, which is
     * the dimension's own floor rather than a biome feature - and water is the only fluid added.
     */
    public static BiomeGenerationSettings.Builder nurnGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

        biome.addFeature(GenerationStep.Decoration.LAKES, TolkienPlacedFeatures.PLACED_NURN_LAKE);
        biome.addFeature(GenerationStep.Decoration.FLUID_SPRINGS, MiscOverworldPlacements.SPRING_WATER);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_PLAIN);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEADWOOD_FALLEN_LOG);
        biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MORGULIRON_ORE_PLACED_KEY);

        biome.addCarver(Carvers.CAVE);
        biome.addCarver(Carvers.CAVE_EXTRA_UNDERGROUND);
        biome.addCarver(Carvers.CANYON);

        BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
        BiomeDefaultFeatures.addDefaultMushrooms(biome);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
        addLegacyOres(biome);

        return biome;
    }

    public static BiomeGenerationSettings.Builder marshesGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {

        return new TolkienBiomeGenerationSettings(featureGetter, carverGetter)
				// The trees are the mod's own feature carrying vanilla's placement: vanilla's `trees_swamp` is stripped
				// out of every Arda biome, so asking for it here grew nothing.
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_SWAMP_TREES)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_GRASS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_SWAMPMILKWEED_PLACED_KEY)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_FLOWERS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEAD_BUSH)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_BROWN_MUSHROOMS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_RED_MUSHROOMS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MUD_SPLATTER)
				.addFeature(GenerationStep.Decoration.LAKES, TolkienPlacedFeatures.PLACED_MARSH_POOLS)
				// The marsh's cane is the mod's own placed feature, not vanilla's: the vanilla swamp cane has no filter on
				// it at all, so a marsh pool came out reeded across its water while the shores were being kept clear.
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_SHORE_REEDS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_PUMPKINS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_WATERLILY)
				.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
	}

	/**
	 * Malenhad's ground: a cold fen - reeds and marsh grass at the water, dead bush and mud on the bank,
	 * pools dug into the one flat the drawing gives Angmar, and stumps where the fen's windfall went. No
	 * swamp trees, no pumpkins and no waterlilies: the Wetwang's list is right for a drowned southern
	 * wood, and this is a fen under Angmar's sky. There is no freeze step: it would cover only the
	 * Malenhad rectangle in snow and ice and leave a hard edge against Angmar, so the pools stay open.
	 */
	public static BiomeGenerationSettings.Builder malenhadGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_GRASS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_FLOWERS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEAD_BUSH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MUD_SPLATTER);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_SHORE_REEDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);
		biome.addFeature(GenerationStep.Decoration.LAKES, TolkienPlacedFeatures.PLACED_MARSH_POOLS);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);

		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultSprings(biome);

		return biome;
	}

	/**
	 * The dragon territory's ground: craters struck into the drawn surface, the rare hollow cavern
	 * with its wide mouth, the loose rubble and fallen deadwood of a burned land, and the Grey
	 * Mountains' mithril. The ruined outposts come from the {@code dragon_ruins} structure set, not
	 * the feature list.
	 */
	public static BiomeGenerationSettings.Builder dragonTerritoryGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.LAKES, TolkienPlacedFeatures.PLACED_DRAGON_CRATERS);
		biome.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, TolkienPlacedFeatures.PLACED_DRAGON_CAVERNS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEADWOOD_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MITHRIL_ORE_PLACED_KEY);

		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		addLegacyOres(biome);

		return biome;
	}

	/**
	 * The water's own furnish: the bed it is laid on, what grows in it, and what stands at its edge.
	 * <p>
	 * One list serves all ten water biomes, because the differences the eye expects are decided in the water
	 * rather than by the biome: every plant here is placed on the ocean floor and refuses a column whose water is
	 * too shallow, so grass takes the shallows a stream is made of and keeps out of the deep, kelp takes the deep
	 * and will not grow in a stream, and a lake between the two keeps both. That is the depth banding a painted
	 * map would have carved by hand, read back out of the world the drawing already made.
	 * <p>
	 * These are the mod's own placed features rather than vanilla's, which matters: Arda's biomes keep only
	 * features named in the mod's namespace, so the vanilla lily and grass that used to be listed here were
	 * stripped out of the biome data and the lakes and rivers came out with no furnish at all.
	 */
	public static BiomeGenerationSettings.Builder waterGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		// The bed first, because it is the ground everything else stands on. Clay, gravel and sand in the floor,
		// at the step vanilla lays its own soft disks on, and stones among them where the water runs over rock.
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_RIVERBED_CLAY);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_RIVERBED_GRAVEL);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_SHORE_SAND);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_RIVERBED_ROCKS);

		// Then what grows in it, from the floor up: the beds of grass, the tall stands among them, the kelp in
		// the deep, and the pickles on the floor of the salt water.
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_SEAGRASS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_TALL_SEAGRASS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_KELP);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_SEA_PICKLE);

		// And the edge: pads on the still sheets, and both plants of a bank - the vanilla cane and the mod's own
		// reeds, each placed on the soil a person would stand on with water beside it.
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_WATERLILY);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_SHORE_REEDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RIVER_REEDS);
		return biome;
	}

	/** The fish of Arda's fresh water, so a lake and a river are worth fishing rather than only looking at. */
	public static MobSpawnSettings.Builder waterSpawning() {
		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.WATER_CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.COD, 3, 6))
				.addSpawn(MobCategory.WATER_CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SALMON, 1, 5))
				.addSpawn(MobCategory.WATER_CREATURE, 10, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 1, 4));
	}

	/**
	 * The Dead Marshes: the swamp's drowned trees and reeds with the colour taken out of them, dead bush
	 * where the water has drawn back, and the mud the marsh is made of. No cane and no pumpkin - nothing
	 * here is tended - and the bodies are laid by {@link com.greatorator.tolkienmobs.world.components.feature.DeadBodiesFeature}
	 * in whatever water a chunk keeps.
	 */
	public static BiomeGenerationSettings.Builder deadMarshesGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		return new TolkienBiomeGenerationSettings(featureGetter, carverGetter)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.TREES_SWAMP)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEAD_BUSH)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_BROWN_MUSHROOMS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MARSH_RED_MUSHROOMS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_SWAMPMILKWEED_PLACED_KEY)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MUD_SPLATTER)
				.addFeature(GenerationStep.Decoration.LAKES, TolkienPlacedFeatures.PLACED_MARSH_POOLS)
				.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEAD_BODIES)
				.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, MiscOverworldPlacements.DISK_CLAY);
	}

	/**
	 * The Dead Marshes' own spawns: the swamp hag and the swarm, and the crows, with the fell spirits left
	 * out of the list. Their bodies are laid in the water at generation and do not wander; a spirit that
	 * spawned as an ordinary monster would walk the bank, and the marsh is meant to hold its dead.
	 */
	public static MobSpawnSettings.Builder deadMarshesSpawning() {
		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SWAMPHAG.get(), 1, 1))
				.addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SWARM.get(), 1, 4))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 3))
				.addMobCharge(TolkienEntities.ENTITY_TTM_SWAMPHAG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SWARM.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}

	/**
	 * Angmar's vegetation: tussocks and thin grass in the lee of the rocks, the boulders and rubble the
	 * upland is strewn with, deadwood and stumps where a stunted tree stood, and the enemy's brambles.
	 * There is no wood here - the cold and the thin soil do not carry one - so the only trees are the
	 * wind-beaten spruces the mountain list scatters, and freezing lays snow over the whole of it.
	 */
	public static BiomeGenerationSettings.Builder angmarGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_ROCKPILE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEADWOOD_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.FLOWER_BRAMBLES_PLACED_KEY);
		// The two Fasachs' fields, laid at the surface before the vegetation comes over them, and the pine
		// belts above: both are kept to their own district by the placement, so Angmar's upland - which is
		// most of this biome - never sees either.
		biome.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, TolkienPlacedFeatures.PLACED_ANGMAR_FIELDS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_ANGMAR_PINES);

		BiomeDefaultFeatures.addMountainTrees(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addSurfaceFreezing(biome);
		addLegacyOres(biome);

		return biome;
	}

    public static BiomeGenerationSettings.Builder forochelGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_PUMPKIN);

        BiomeDefaultFeatures.addDefaultOres(biome);
        BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
        BiomeDefaultFeatures.addDefaultMushrooms(biome);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
        BiomeDefaultFeatures.addSurfaceFreezing(biome);
        addLegacyOres(biome);

        return biome;
    }

    /**
     * The north waste's ground: no feature of its own above the snow. The ore, the caves and the freezing weather are the
     * whole of it, and {@code addSurfaceFreezing} is what lays the snow layer on every flat block it can reach.
     */
    public static BiomeGenerationSettings.Builder forodwaithGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

        BiomeDefaultFeatures.addDefaultOres(biome);
        BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
        BiomeDefaultFeatures.addSurfaceFreezing(biome);
        addLegacyOres(biome);

        return biome;
    }

    public static BiomeGenerationSettings.Builder forochelSlopesGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
        biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);

        BiomeDefaultFeatures.addDefaultOres(biome);
        BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
        BiomeDefaultFeatures.addDefaultMushrooms(biome);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
        BiomeDefaultFeatures.addSurfaceFreezing(biome);
        BiomeDefaultFeatures.addMountainTrees(biome);
        addLegacyOres(biome);

        return biome;
    }

	/**
	 * The Wild Wood's ground: forest floor, ferns and flowers under the wood's own beeches, with the
	 * fallen timber and stumps of an unworked wood. The trees themselves arrive through the
	 * add_tree_mirkwood biome modifier.
	 */
	public static BiomeGenerationSettings.Builder wildWoodGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FOREST_FLOWERS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MIRKWOOD_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_MIRKWOOD_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_WOOD_ROOTS_SPREAD);

		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		addLegacyOres(biome);

		return biome;
	}

	/**
	 * The Mark: open grass with the plain's oaks and flowers, a settled land's orchards, and the
	 * springs and ores any grass country gets.
	 */
	public static BiomeGenerationSettings.Builder rohanGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_PLAIN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER);

		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		addLegacyOres(biome);

		return biome;
	}

	/**
	 * Ered Nimrais, the white wall. Bare stone with snow on it, spruce below the snow line - the
	 * Misty Mountains' generation with the ice softened to snow, and the mod's own rock underfoot.
	 */
	public static BiomeGenerationSettings.Builder whiteMountainsGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.MOUNTAIN_STONE_PLACED_KEY);
		// Summits go in above the trees but before the freeze, so the snow lands on them.
		biome.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TolkienPlacedFeatures.PLACED_MOUNTAIN_PEAK);

		BiomeDefaultFeatures.addMountainTrees(biome);
		BiomeDefaultFeatures.addSurfaceFreezing(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		addLegacyOres(biome);

		return biome;
	}

	/**
	 * The worn hills of Dunland: grass and fern over stone, with the rubble and the boulders the
	 * hill country is strewn with, and the stumps of wood the hillmen cut.
	 */
	public static BiomeGenerationSettings.Builder dunlandGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_ROCKPILE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_RANDOM_RUBBLE);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_STUMPS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_DEADWOOD_FALLEN_LOG);

		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultSprings(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		addLegacyOres(biome);

		return biome;
	}

	/** Lindon: the Shire's green ground, kept as the elves' own country rather than the hobbits'. */
	public static BiomeGenerationSettings.Builder lindonGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER);

		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		addLegacyOres(biome);

		return biome;
	}

	/** Gondor's fields: the same green ground as Lindon, with the kingdom's white flowers over it. */
	public static BiomeGenerationSettings.Builder gondorGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_NORMAL);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER);

		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		addLegacyOres(biome);

		return biome;
	}

	/** Eriador: the Shire's ground again, for Bree-land and the lost realm of Arnor beside it. */
	public static BiomeGenerationSettings.Builder eriadorGen(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
		BiomeGenerationSettings.Builder biome = new TolkienBiomeGenerationSettings(featureGetter, carverGetter);

		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_GRASS_FOREST);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_LARGE_FERN);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.FLOWER_PLAINS);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.BROWN_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.RED_MUSHROOM_OLD_GROWTH);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LEAVES);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_CULUMALDA_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TolkienPlacedFeatures.PLACED_LEBETHRON_FALLEN_LOG);
		biome.addFeature(GenerationStep.Decoration.LAKES, MiscOverworldPlacements.SPRING_WATER);

		BiomeDefaultFeatures.addPlainVegetation(biome);
		BiomeDefaultFeatures.addDefaultOres(biome);
		BiomeDefaultFeatures.addDefaultSoftDisks(biome);
		BiomeDefaultFeatures.addDefaultMonsterRoom(biome);
		BiomeDefaultFeatures.addDefaultMushrooms(biome);
		BiomeDefaultFeatures.addDefaultUndergroundVariety(biome);
		BiomeDefaultFeatures.addDefaultCarversAndLakes(biome);
		BiomeDefaultFeatures.addDefaultFlowers(biome);
		addLegacyOres(biome);

		return biome;
	}

	public static void addLegacyOres(BiomeGenerationSettings.Builder biome) {
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_COAL_ORE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_IRON_ORE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_GOLD_ORE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_REDSTONE_ORE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_DIAMOND_ORE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_LAPIS_ORE);
		biome.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, TolkienPlacedFeatures.PLACED_COPPER_ORE);
	}

	/** The empty lands: no people and no herds, only what lives on a hill nobody farms. */
	public static MobSpawnSettings.Builder emptyLandsSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 20, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 1, 2))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addMobCharge(EntityType.WOLF, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15);
	}

	/**
	 * The Gladden's own people: none. It is a marsh of frogs and birds, and the human list it carried
	 * was the Vales' settled country, not the reeds.
	 */
	public static MobSpawnSettings.Builder marshSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.AMBIENT, 20, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_FROG.get(), 2, 4))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_THRUSH.get(), 1, 2))
				.addSpawn(MobCategory.AMBIENT, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 1, 2))
				.addSpawn(MobCategory.CREATURE, 10, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_AUROCH.get(), 1, 3))
				.addMobCharge(TolkienEntities.ENTITY_TTM_FROG.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_THRUSH.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_SQUIRREL.get(), 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_AUROCH.get(), 0.6, 0.15);
	}

	/**
	 * Khand: Variag riders and their horses. The pack has no Variag, so the plain men are the generic
	 * human until one is made; what it must not have is Harad's muster - no mumakil, no Haradrim.
	 */
	public static MobSpawnSettings.Builder khandSpawning() {

		return new MobSpawnSettings.Builder()
				.addSpawn(MobCategory.CREATURE, 30, npc(TolkienEntities.ENTITY_TTM_HUMAN.get(), 1, 3))
				.addSpawn(MobCategory.CREATURE, 25, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 2, 4))
				.addSpawn(MobCategory.AMBIENT, 15, new MobSpawnSettings.SpawnerData(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 1, 2))
				.addMobCharge(TolkienEntities.ENTITY_TTM_HUMAN.get(), 0.6, 0.15)
				.addMobCharge(EntityType.HORSE, 0.6, 0.15)
				.addMobCharge(TolkienEntities.ENTITY_TTM_CREBAIN.get(), 0.6, 0.15);
	}
}
