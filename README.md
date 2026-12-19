# Tolkien Tweaks — Mobs Edition

Tolkien Tweaks adds the creatures, folk, places and quests of Middle-earth to Minecraft.

This release is a **beta**. Chapter one and chapter two (*Last Refuge*) of the campaign are open and play from start to finish. Chapter three is in development and is closed in this build: the campaign book ends at chapter two's last page, page 2-11.

## Requirements

- Minecraft 26.1.2
- NeoForge 26.1.2.116 or newer
- Java 25
- TerraBlender 26.1.2.0.3 or newer
- GeckoLib 5.5.2

TerraBlender and GeckoLib are required. The CurseForge app installs them with this mod, and the Dependencies tab lists them for players who install the jar by hand.

Curios 15.0.0 and JEI are optional: with Curios, the backpack can sit in a Curios slot; with JEI, recipes show in the recipe viewer.

## What the mod adds

- **Middle-earth's creatures.** Orcs, goblins, wargs, trolls, spiders, wights and other monsters, with bosses among them. The free folk and their villages stand beside them.
- **The land of Arda.** A full dimension drawn from a map of Middle-earth, with its own countries, biomes, rivers and landmarks.
- **A campaign.** The West's line runs through chapters one and two from a quest book: the herald's pages, the road, the halls, and the standing and courage that come with them.
- **Blocks, items and trinkets.** Ammolite, mithril and morgul iron, backpacks, rings and amulets, sleeping bags, silver and bronze coin, camo spawners and much more.
- **Builds to find.** Villages, ruins, halls, camps and towns that rise in the world as a player comes near, with no command needed.

## Installing

**CurseForge app:** find *Tolkien Tweaks - Mobs Edition*, choose the Minecraft 26.1.2 version, and install. The app brings the required companion mods with it.

**By hand:** put this mod's jar, TerraBlender and GeckoLib for Minecraft 26.1.2 into your `mods` folder on a NeoForge 26.1.2.116 or newer installation.

## Reporting bugs and feedback

The beta is read by the author. Please report crashes, broken pages, builds that look wrong, or other problems at:

https://github.com/GreatOrator/TolkienTweaks/issues

Please attach `latest.log` and, if the game crashed, the crash report.

## Building from source

The project builds with Gradle and the NeoForge ModDev plugin. It needs Java 25.

- `./gradlew compileJava -x createMinecraftArtifacts` compiles the mod.
- `./gradlew runData` regenerates the data-driven resources (lang, models, tags, loot, recipes).
- `./gradlew jar` builds the mod jar. It rolls the build number in `gradle.properties` up by one.
- `./gradlew runClient` starts the development client.

The mod metadata is `src/main/templates/META-INF/neoforge.mods.toml`; the build fills in its version and other values from `gradle.properties`.

## License

MIT License. See [LICENSE](LICENSE).

## Credits

Created by GreatOrator. Built on NeoForge, TerraBlender and GeckoLib, with optional support for Curios and JEI. Middle-earth and its names belong to the Tolkien Estate; this is an unofficial fan project.
