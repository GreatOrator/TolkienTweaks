---
push_when_confident: false
auto_push: false
git:
  push_on_success: false
---

## Ask when the ask is ambiguous, or when it fights the last one

The owner is working out the shape of a thing by looking at it, so requests arrive as "bring that in", "make it
stop sooner", "flip it round". Those are honest descriptions of a picture, and the words underdetermine the
change. **Ask, in one short question with the options spelled out, instead of picking one and building it.** One
question costs a minute; guessing wrong costs a regeneration, a world trimmed and a playtest, and the owner is the
one who pays it.

Ask when:

- **the request contradicts something already settled** - "no sheer walls" then "stand the rock up at the ends",
  "the ends must sink in" then "keep the foot on the floor". Say which earlier ask it collides with and what the
  trade is; usually one of the two was about a different surface (the world before placing, the world after).
- **one word could mean two mechanisms.** "Start the slope 24 blocks in" is a profile shifted inboard, or a foot
  lifted 24 blocks' worth of height, or an opening narrowed by 24 - three different changes, and only one of them
  keeps the shape that was just approved. Say the three back and let the owner pick.
- **a number has two reference points.** "24 blocks further" from the footprint's edge or from the drawn massif's
  edge; "the back 32 blocks away" a gap or a reach. Name the reference point in the question.
- **the change is to something the owner has already called right.** Ask before touching it, and offer to leave it.

It is not a reason to stop for routine choices (which file, which constant name, how to word a comment). Those get
made and mentioned.

## Reference material

- **The old quests are `G:\GitHub\TolkienCraft-3-Map\world\customnpcs`, and that is the copy to read first.**
  It is the TolkienCraft 3 quest database: `quests/<chapter>/<id>.json` is **233** pages, `dialogs/` is **629**
  conversation nodes, `markets/` 50, and `factions.dat`, `recipes.dat`, `spawns.dat` and `scripts/ecmascript/` hold the
  factions, trades, spawns and scripts. Chapter two is `quests/CH2-Last Refuge`, and its ids line up with the campaign's
  own pages one for one - `28` Return to Gundabad I, `29` Return to Gundabad II, `30` Key-Stone, `31` Last Refuge I
  (Gimli), `32` Last Refuge II (Gloin takes it back), `33` Steps of Evil I, `34` Steps of Evil II, `35` Evil Tidings,
  `36` Fire n Ice - so a chapter-two page's id is its own number plus 25. Each quest carries `"Title"`, `"Text"`,
  `"CompleteText"`, `"CompleterNpc"` and `"NextQuestId"`, which is the prose and the chain our `Page` records
  transcribe; its talk is the `dialogs` nodes named for it, and `184`-`187` are Gimli's four Last Refuge nodes.
- **Names and faces come from the client copy**,
  `G:\GitHub\TolkienCraft-3-Return-to-Middle-earth\client\minecraft\customnpcs`, which is where the bodies and the
  skins are:
  - `clones/1`..`clones/5` - **307** clone `*.json`, one per body in that world (194, 26, 45, 31, 11), which is what
    makes it the clone database rather than a sample of one.
  - `assets/customnpcs/textures/customskins/<group>/` - **445** skins in fourteen groups: `mobs` 100, `merchants` 61,
    `middleearth` 54, `male` 43, `umbar` 39, `dwarves` 35, `elves` 25, `female` 20, `rangers` 20, `military` 18,
    `hobbits` 15, `minecraftplayers` 9, `horses` 4, `creatures` 2.
  - **276 of the 307 clones resolve their own texture inside that folder.** The 31 that do not are mostly not bodies
    (`chest`, `cobblestone`, `endercrystal`, `cave_troll2`-`4`, `barrowwight 1`-`3`), so a factory for character
    faces should start here and expect to find almost every one.
  - **These are the modern 64x64 skins**: 425 of the 445 are 64x64, 10 are the legacy 64x32, and the rest are odd
    sizes - unlike the project's own `CustomSkins/` (338 files, 337 of them 64x32). A face taken from the pack is
    therefore copied, not converted.
  - **Dugorim** is `clones/1/Dugorim.json`, and the skin he wore is
    `assets/customnpcs/textures/customskins/dwarves/dwarfwarrior 4.png` (64x64). His name is not in any filename - a
    clone's `"Texture"` is often drawn from a generic body - so search clones by name and read the texture off the
    clone, never the other way round.
- A clone answers what the mod cannot invent. `"Name"` and `"Title"` are how the body introduced itself
  (`"Elrond"`, `"Lord of Rivendell"`); `"Texture"` is the skin it wore
  (`customnpcs:textures/CustomSkins/MiddleEarth/Elrond.png`, the same file under
  `assets/customnpcs/textures/customskins/middleearth/`); `"NpcLines"`, `"NpcInteractLines"` and
  `"NpcScenes"` are what it said and the scenes it played; `"FactionID"` is who it answered to. These are
  not strict JSON - they carry `1b`, `300s` and `5.0f` literals - so read them with a regex or a lenient
  parser rather than `json.load`.
- A face drawn there is copied into the mod at `textures/entity/middle-earth/<name>.png`, the path
  `HumanRender` looks a named body's art up at. `elrond.png`, `legolas.png` and `glorfindel.png` came from
  the project's own 64x32 `CustomSkins` and were converted to the model's 64x64; a face taken from the pack's
  `customskins` is already 64x64 and only needs copying.

## Changelog Updates
- **Requirement**: Whenever you complete a task, fix a bug, or add a feature, you must update `CHANGELOG.md` before finishing the session.
- **Exception**: Tools that live outside the mod - the Amulet plugins such as `fill_modded_block.py`, and the audit scripts - are not part of the mod, so they get no changelog entry.
- **Format**: Follow the [Keep a Changelog](https://keepachangelog.com) standard under an `[Unreleased]` section.
- **Categories**: Group entries under:
  - `Added` for new features.
  - `Changed` for changes in existing functionality.
  - `Deprecated` for soon-to-be removed features.
  - `Removed` for now removed features.
  - `Fixed` for any bug fixes.
- **Tone**: Write concise, user-facing summary bullet points (do not just dump raw git commit logs).

## Campaign Direction

**Where the work stands is written down in `docs/next-up.md`, and it is the first file to read.** It carries the state
of the chapter being walked, the list of things that are committed but never seen in game, and the task the session is
picking up next. Read it before anything else; keep it current in the same commit as the work it describes, because a
summarised session loses everything that is only in the conversation.

- **No page leaves a player without a direction.** The campaign comes from quest pages whose design rule
  was that a player is never left not knowing what to do next: a completed page is always replaced by the
  next one, or by the name of the body and the ground where the next one is handed over. Every new page,
  front or beat keeps that. A page that settles leaves something behind - `Campaign.announceNext` for the
  pointer, `Campaign.handOnward` for a page the player issues to themselves - and a line that runs out
  names what is left of the war (`Campaign.sayWhatIsLeft`). The long form of the rule, with the reasons,
  is in `docs/war-of-the-three-fronts.md`; check a new page against it before committing.

## Everything built for the map is automated

- **A build a player is meant to find reaches the world without a command.** The players who walk the map do
  not have commands and must never need them, so a cave, a camp, a hall or a quest scene is raised by the
  campaign clock on approach: a reach in blocks and a chunk that has to be loaded before a block is written
  into it. `Sites.scenery` is the model - it plants what the pins name and stands each build as a player comes
  near - and `GoblinCave.raised` cuts and dresses the goblin cave the same way. Commands such as `/tmcave` and
  `/tmpin` stay as development tools, for walking something a world has not made yet; nothing may depend on
  them, and a new feature is not finished until it reaches a world on its own.
- **A raise happens once, and the world is the record.** The ground outranks a flag: a build that already
  stands is found by asking the world rather than by trusting saved state - the goblin hall by its own log
  bench - so a rolled-back or regenerated world puts the build back on the next approach. A session set is
  there only to stop the clock paying for the same cut twice.
- **Nothing is announced.** The build is simply there when the ground opens; a message saying a cave has been
  cut is a message about the code rather than about the world.

## Scouting markers are ammolite blocks

- **A location is scouted by placing one `tolkienmobs:block_ammolite` on the ground where the thing belongs**,
  and it is called simply "a marker" in conversation. **Two markers side by side are a doorway and its road
  end**: the first is the block the door itself stands over, the second is the last block of the road that
  reaches it, which is how one visit gives a build its door and the route to it. **A third marker, and any after
  it, is a body's feet**: ground level, where an NPC stands at that build. A cut's corners are marked when a
  build is captured (`FACTION-HALL-BRIEF.md`). Nothing derives these spots from a template's shape while a marker
  for them exists - the marker is the answer, and it was placed by someone standing there.
- **Markers are read back out of a save, not transcribed.** `python tools/ammolite_markers.py --world
  "run/saves/<world>" --dim tolkienmobs:arda` groups the blocks it finds (within a few blocks of each other)
  and prints every group's coordinates; `--compare name:x,y,z` measures each group against a known pin, so a
  marker can be read against the ground it marks without opening the game. Only `block_ammolite` counts:
  `pane_ammolite` and `ore_ammolite` are reported and ignored, because ore is generated ground and a marker is
  something a person put down.
- **A marker is a placeholder, not scenery.** Code that places what a marker marks consumes it: the milestone
  replaces it, the keeper or the steed stands where it stood (`Sites.marker`). A finished world must not keep a
  scout's ammolite standing in it, because the next reader cannot tell it from a player's leftover.
- **A marker only ever exists in the world it was walked in.** Nothing in normal play lays one and no world the
  pack generates contains one, so the ammolite is a scouting aid rather than part of a build - the coordinates are
  the part that travels, through `Pins.SOURCE`. Code that consumes a marker while scouting is scouting-only code.
- A walked marker is pinned in `Pins.SOURCE` under the key it serves, so every world after it gets the same spot:
  `<building>.keeper` and `<building>.body` for a body's feet, `<building>.end` for the road half of a pair, and a
  place key for a name. A marker given in chat becomes a `Map.entry` there rather than a one-off number in code.


# Project Core Guidelines & Agent Directives

> **CRITICAL AUTOMATION NOTE:** the maintainer pushes to GitHub when they are ready to, and nothing
> here does it for them. `push_when_confident`, `auto_push` and `git.push_on_success` are all **FALSE**
> on purpose: commit your work to `main` when it verifies, and stop there. A local commit costs nothing
> to amend; a push is published, and publishing is the maintainer's decision, not the agent's.

## Committing

- **Commit when the work is verified, and never push.** A finished change is verified locally, written
  up in `CHANGELOG.md`, and committed straight to `main` - and that is the end of it. The maintainer
  pushes when they are ready, so all they have to do is `git push`: nothing is left lying uncommitted
  for them to sort through, and nothing reaches GitHub that they did not send.
- **Verified means** `./gradlew compileJava` (and `runData` when datagen output moved) exited `0`.
  Anything that can only be seen in game is named as unverified in the commit body or the reply, never
  claimed as tested.
- **One change, one commit.** The changelog bullet and the generated JSON go in beside the code they
  describe, so a commit is a whole change and not half of one. Never commit a failing build, and never
  sweep someone else's unfinished work into the same commit.
- **A commit message says why.** Short, sentence style, focused on what needed fixing rather than a
  list of files.

## Verification

The maintainer keeps a **test world for each biome**, so a change can be checked in game quickly
after a pull. Prefer that loop over a long local test: verify what can be verified locally
(`./gradlew compileJava`; a dev server through `./gradlew runServer` when world generation is
involved), then commit to `main` and leave the push to the maintainer, saying plainly what was verified and what was not.

Keep commit messages short, sentence style, and focused on why the change is needed.

Anything under `src/generated/resources` is datagen output: after touching biomes, features,
placed features, tags or loot, regenerate and commit the generated JSON alongside the code.

## Terrain is drawn, and it should still look like the game's mountains

- **Before changing where the ground stands, read `docs/terrain-style.md`.** It sets out how 1.18+
  Minecraft builds mountains - multi-noise controls, folded ridged noise, splines, 3D density for
  overhangs - against what `ArdaMap` actually does, and which of those this generator can and cannot
  imitate. The short version: the heights are drawn, the detail is cut into the drawing, and
  `ArdaMap.ragged` is the folded-noise pass that keeps a range from being a cone.
- **A column's height is a function of the column alone,** in `ArdaMap.sample`, or two chunks that
  meet will not agree at their border.
- **Blends are smoothsteps with chosen runs** - a rock face ten to twenty blocks, a hillside a
  hundred or more, a courtyard's easing two to four hundred. A hard step between two heights is the
  one shape that never reads as the game's ground.
- **There are no overhangs in Arda and cannot be.** `ArdaChunkGenerator.reshape` retargets every
  column to one height, so a build may be cut into a face but the terrain will never be undercut.
- **Faces are dressed by slope, not by hand:** `SurfaceRules.steep()` in the surface rules, altitude
  for snow, and `materials()` as the one place the mod's own stone, dirt and grass live.
- **Measure it, then say it is unverified.** Mirror the shaping function in Python against
  `assets/tolkienmobs/arda/height.png` and `mountains.png` and read the heights off it before
  generating anything; terrain is only ever judged in a fresh chunk, in game.

## A capture's air is written too, and it cuts

- **Air in a template is not nothing.** Placing a structure writes the air it carries, so every air cell a build
  was cut with erases whatever the world has at that cell - and a build cut out of a hillside carries a great deal
  of it: the Gundabad gate's eight files hold 489,812 air cells against 132,268 blocks, and one of them
  (`gundabad_gate_3_1_0.nbt`, the top course's east end) is 25,344 cells of nothing but air. Placed into a
  mountain, that file alone clears a sixteen by thirty-three by forty-eight box.
- **So when a build leaves a flat cut face, the air is one of the two things to try.** Either the ground is not
  shaped to the build (worldgen) or the build is clearing ground it does not need (the capture): trim the air and
  the face goes with it. `tools/gate_capture.py --trim-sky` is the pass that exists - it drops air above the
  highest block of each column, so a template ends where the build does - and the same reasoning covers any
  capture: keep the air inside the rooms, drop the air that is only the box's own sky.
- **Check what the air is for before dropping it.** Some of it is load-bearing: a passage's air is what keeps the
  passage open, and air above a roof is what stops the rock closing over the build. Trim only the part that is
  removing ground nobody asked to remove, and say in the commit which pieces were trimmed.
- **Do not reach for `minecraft:structure_void`.** It reads like the answer - a block whose whole job is "leave
  this cell alone" - and it is not one: this game's placement does not skip it, so a template full of it raises an
  invisible lattice and cuts exactly what the air cut. The rising hollow cavern was cut that way once, and the save
  came back holding 21,661 structure void blocks with its bottom course standing at the crag's base layer and the
  square still in the ground. Leave the cell out of `blocks` instead: a cell the template does not list is the only
  one a placer never touches. `docs/structure-void.md` is the note and `tools/structure_void_audit.py` the check.

### The gate's end tiles carry no air

Every capture in the pack still carries its air and that air still cuts. The Gundabad gate's four **end** tiles are
the exception, as of the commit that took it out: `gundabad_gate_0_0_0`, `0_1_0`, `3_0_0` and `3_1_0` hold rock and
nothing else, because a gate set into a mountain has to meet the mountain at its ends, and air written there cut the
rock back to the gate's own silhouette and left a trench wall. The middle two tiles (`1_*`, `2_*`) still carry their
air, so the plaza the gate opens onto is still cleared. `git checkout <commit> -- src/main/resources/data/
tolkienmobs/structure/key_structures` puts the air back.

## World generation facts worth not rediscovering

- **Which fluid fills a biome is not a biome property.** The overworld aquifer is built in
  `NoiseBasedChunkGenerator.createFluidPicker` from the dimension's `minecraft:overworld` noise
  settings alone (`sea_level: 63`, `aquifers_enabled: true`, `default_fluid: minecraft:water`), plus
  the aquifer noises in the noise router. No biome field, tag, feature, carver or surface rule is
  consulted, so a biome cannot switch its own fluid.
- Aquifer water therefore appears (a) everywhere empty below y=63, and (b) in local pockets whose
  level is `min(nearby surface, floorDiv(y, 40) * 40 + 20 + spread noise)`, which can sit far above
  sea level - water has been measured at y=95 inside a Mordor mountain whose columns top out at 160.
- `aquifers_enabled: false` is **not** a fix for wet biomes. Measured on seed 77777: water above sea
  level in Mordor columns went 260 -> 0, but water below sea level went 4 -> 15,412, because a
  disabled aquifer simply floods everything under the waterline.
- The lava lakes added by `MiscOverworldPlacements.LAKE_LAVA_SURFACE` only place surface lava
  (`rarity_filter 200`, `heightmap WORLD_SURFACE_WG`); they never remove water.
- Because of all that, Mordor and the Ash Mountains have their water swapped for lava on chunk load
  in `event/MordorLavaEvents`. It converts only columns whose surface biome is one of those two, and
  it writes into the sections directly: placing blocks through the chunk runs block placement, whose
  fluid interactions reach into neighbouring chunks and deadlock while the chunk is still loading.
- A village house joins its street only from its own front edge. Datagen writes the
  `minecraft:building_entrance` jigsaw one block outside the house's front wall, and the marker has to
  sit on the template's outermost column in the direction it faces; one set inside the footprint asks
  the street to grow into the walls, the game refuses it and drops the whole house, so a village shows
  its town centre and no houses (that is what kept Forochel's houses away). An entrance coordinate in
  `TolkienVillageProvider.VILLAGES_BY_STYLE` is written against that house's own template, never
  against the template whose other numbers it borrows, and `TolkienVillageTemplateProvider
  .requireFrontEdge` fails `runData` when it is not.
- **A building wider than a street never joins one.** The jigsaw fills a street's house sockets with a
  piece and drops it if its bounding box touches anything already placed; a street is 11-16 blocks
  long, so a plan wider than that is refused nearly every time the pool draws it. That is why the
  human village never showed a church (31 blocks across where a house is 15) and why the dwarven
  meadhall and smithy, 20 each, were just as rare. Plans like these are `Landmark`s instead: a
  village with landmarks paves its meeting point out into a 21-block square, moves the meeting
  point's own street sockets out to the square's edge (a street leaving from inside the square grows
  across paving that belongs to the same piece, is refused, and the village loses that street), and
  writes a doorway socket on each side a landmark fronts. The landmark's own pool holds one element,
  so exactly one stands per village - the meeting point is built once. Its socket carries
  `placement_priority: 1`, because the game works a piece's sockets through a priority queue: at the
  same depth a street placed first takes the room the landmark needs, which is what left one tested
  village with no smithy. Measured in a fresh world after the change, every village held its church
  and inn (and its meadhall and smithy) once.
- Mordor, the Ash Mountains and most other Tolkien biomes have `"carvers": {}`, and the mod's own
  `tolkien_caves` and `highland_caves` carvers (which deliberately carve `CAVE_AIR`) are registered
  and datagenned but attached to no biome, so they never run.
- **Arda does not take the surface from its noise settings.** It reuses `minecraft:overworld`'s
  settings, whose rule TerraBlender wraps into a *namespaced* source: a mod biome is painted by the
  registered `tolkienSurface()` and, where that returns null, by the vanilla rule under it - which is
  why mod biomes still get vanilla's bedrock and deepslate. Both rules are gated by
  `abovePreliminarySurface`, and that gate is `blockY >= preliminarySurfaceLevel(x,z) + surfaceDepth
  - 8`, read from the *noise*: Arda keeps the noise and replaces its height with `ArdaMap`'s, so most
  drawn columns fail a gate measured against ground nobody stands on, every material rule is skipped
  and the ground stays the stone the reshape wrote (269 of 289 Shire columns had stone on top).
  `ArdaChunkGenerator.buildSurface` therefore lays `TolkienSurfaceRules.ardaSurface()` itself - the same
  materials unguarded, then `SurfaceRuleData.overworld()` for the map's vanilla biomes and for
  bedrock/deepslate - so a change to the mod's materials belongs in `materials()` and reaches both
  worlds. The generator also rocks over the noise's own voids below the drawn top, because the surface
  pass runs *before* the carvers: without it a void cut for a height the map does not draw is a cave
  whose floor the rules would dress. Caves in Arda are therefore the carvers' own, cut from the drawn
  ground, and the drawn water is laid again after them (`seal`).
- **A country's biome is read from its ground, not its cell.** `ArdaMap.Sample` carries `shore` and
  `upland`: a column within `BEACH_HEIGHT` of sea level *with a drawn sea among the four cells it
  blends* is `minecraft:beach` (a height-only test made every low field in the Shire sand), and a sea
  cell whose blended ground stands more than `BEACH_HEIGHT` above the waterline is named for the
  heaviest land country beside it (a height-only test left dry grass reading `minecraft:deep_ocean`).
  Both tests use the blended `drawn` height, not the relieved one, so the noise on top of a plain
  cannot invent a coast.
- **A village's lamp is a decor piece, and a decor piece needs a socket.** Vanilla's plains streets
  carry `minecraft:bottom` jigsaw blocks - name and target `minecraft:bottom`, pool
  `minecraft:village/plains/decor`, facing `up_north`, final state the path block - and the decor
  pool puts pieces into them. A piece drawn from that pool must carry a matching socket of its own: a
  jigsaw block at the foot of the build, facing `down_south` (the opposite of the street's), name and
  target `minecraft:bottom`, pool `minecraft:empty`, joint `rollable`, and `final_state` set to the
  block that belongs in that cell once it is placed. Without it the game finds no connector to join
  and the piece is refused, which is why the mod's `lamppost.nbt` sat unused for years. Five of the
  villages alias their vanilla style's decor pool to a pool of their own, at vanilla's own weights,
  beside vanilla's hay bale, tree, flowers, cactus and empty draw - so only the light post changes:
  the human and dwarven villages stand `village/decor/lamppost`, the orc village of Mordor
  `village/decor/lamppost_2` (black stone and soul fire) and Harad and Nurn
  `village/decor/lamppost_3` (sandstone and a sea lantern). Each is the mod's free-standing post of
  that name with the socket written into the foot of it, and `TolkienVillageProvider.LAMPPOSTS` is
  the whole table. Nurn is the one village that drops a draw of its own: it keeps no cacti, and its
  post is recoloured with the rest of the village, which reaches the socket's `final_state` too
  because the element's processors run after the jigsaw replacement. Measured after `/place
  structure` on flat worlds: 6 posts in a Harad village, 4 in a Mordor one and 2 in a Nurn one, none
  of vanilla's, every post with its foot on the grass at -60 and its head at -57.

## Which climate a Tolkien biome gets

- The region does not make its own climate: `TolkienClimate.SLOT_REPLACEMENTS` renames twenty vanilla
  slots, so a biome is exactly as common as the slot it took.  
- `TolkienClimate.CLAIMS` moves cells between slots: each claim names a source slot, the temperature,
  humidity and erosion bands that suit the biome, and TerraBlender is asked to drop those vanilla
  points (`removeParameter`) while a point for the Tolkien biome is emitted in their place. The cell
  is *moved*, never shared - two points covering one climate tie, and the vanilla side of the tie
  stands. Whole-slot replacements win over per-point ones inside TerraBlender, so a claim cannot be
  written against a point of a slot that is also in `SLOT_REPLACEMENTS` without removing it first.
- The bands are matched by their middle, not their edges: TerraBlender's `ParameterUtils` erosion
  bands end at -0.375 and -0.2225 where vanilla's end at -0.38 and -0.22, so an `equals` test on a
  parameter silently matches nothing.
- Erosion, not temperature, is what makes a mountain: `EROSION_0..3` is the steep ground and
  `EROSION_4..6` the flat, and plain and forest slots hold every erosion band. A range is therefore
  given steep cells of plains or forest, not a whole peak slot - vanilla's peak and slope slots are
  tiny in world space, which is why the Ash Mountains, Hithaeglir and Forochel Slopes were
  unreachable before.
- **The overworld's list of the mod's countries is `TolkienClimate.SLOT_REPLACEMENTS` plus
  `TolkienClimate.CLAIMS`, and nothing else.** A biome that is in neither list is drawn by `ArdaMap`
  and met in Arda alone, however complete the rest of its data is - `#tolkienmobs:overworld`, the
  feature and spawn modifiers and every climate, mob and tag it belongs to do not put it in the
  overworld. `ArdaBiomeSource` deliberately does not read either list, so adding a country to the
  overworld cannot disturb Arda's drawing. The seven countries the map called for all sit in one list
  or the other now: Rohan, the White Mountains, Dunland, Lindon and Gondor each rename the vanilla
  slot whose ground they share (savanna, stony peaks, windswept savanna, cherry grove, meadow), and
  the Wild Wood and Eriador take cells the region's own slots had left (the warm rolling half of the
  forest, the cool dry flats of the plains). Measured with `/locate biome` in a fresh overworld, all
  seven answer within 2,500 blocks of the origin.
- No structure is placed in those seven countries: every `has_structure/<name>` biome tag names the
  older biomes only, so no village, ruin or warcamp stands in Rohan, Gondor, Eriador, Lindon,
  Dunland, the Wild Wood or the White Mountains - in Arda or in the overworld.
- The region weight is the mod's share of the world as `weight / (weight + 50)`, vanilla's overworld
  region weighing 50: 2 gave about 4% and 7 gives about 12%. Cold and hot cells are much rarer in
  world space than their share of the parameter list suggests, so the snowy plains cannot support
  Forochel, Forochel Slopes and Hithaeglir at once; two of the three have to take cool or mild cells
  and rely on their own biome temperature for the snow.

## Nurn, the watered half of that country

- Nurn's water is the aquifer's water, not a biome feature. Sea level is 63 and the lowland sits at
  or below it, so the aquifer floods it at y=62; measured over 289 chunks of the northern lowland,
  3681 of 14208 Nurn columns are water topped and the dry ones beside them are grass or dark stone.
  That standing water is what the biome's own lakes are cut into, and it is why a Nurn lake never
  shows as a body "above sea level" in a heightmap audit.
- Nurn places no lava of its own (`BiomeHelper.nurnGen` has no lava lake and no lava spring). The
  lava that turns up under Nurn columns belongs to the vanilla cave biomes - lush caves hold lava
  lakes down there in every biome of the world - and to the dimension floor below y=-54. Highest
  lava block in a Nurn biome cell measured 88 blocks below the surface, none at or above it.
- Do not give the Nurn lake feature a global flatness test. Nurn is eroded badlands country: over
  24 chunks of untouched terrain there was no disc of radius 24 whose ground varied by 3 blocks or
  less, and a feature that insisted on one never placed a single lake. `NurnLakeFeature` instead
  takes its water line from the lowest ground in the disc, digs only the ground within `MAX_BANK` of
  it, keeps the largest connected body, and lays grass `SHORE_WIDTH` blocks out from the water.
- A feature may only write to the chunks one step from the one being decorated: `ChunkStatus.FEATURES`
  has `blockStateWriteRadius(1)`, and every write beyond that is refused block by block with a
  `Detected setBlock in a far chunk` line in the log. A lake that reached further than that left its
  edge missing and flooded the log as the player walked, so `NurnLakeFeature` anchors itself at the
  middle of its own chunk, where it has `WRITE_LIMIT` blocks of room, and keeps both its water and
  its shore inside that. Keep any change to `MIN_RADIUS`, `MAX_RADIUS` or `SHORE_WIDTH` inside that
  budget rather than growing the lake past it.
- Nurn's floor is dark stone, not grass: `TolkienSurfaceRules.nurnSurface` lays grass only below
  `NURN_SHORE_HEIGHT` (y=68), the low shores and islands of the flooded lowland, and a lake lays its
  own meadow around water that sits higher. There is no way to ask a surface rule how far it is from
  water - it only sees its own column - so the two heights of grass are what "near water" means.
  A Nurn village therefore starts on dry ground, not on grass, and the lake shore can only reach one
  chunk from the water because of the write radius above.
## Config facts worth not rediscovering

- One file, `config/tolkienmobs-common.toml`, registered as `ModConfig.Type.COMMON`, split into a
  `[server]` section for what the world decides and a `[client]` section for what a listener decides
  for themselves. The only genuinely client-side options so far are the two fell beast dive-wind
  volumes: `DiveWindSound` runs on each client and reads them from that client's own file, so they
  must stay out of `[server]` and must keep being read as plain static fields.
- The content switches cannot empty a registry, so they close the paths that hand content out.
  Mobs are refused in `EntityJoinLevelEvent`, which every route into a level passes through
  (`ServerLevel.addEntity` -> `entityManager.addNewEntity`), and entities with `loadedFromDisk()`
  are deliberately left alone so switching a mob off does not delete the ones already living in a
  world. Blocks and items are dropped from `BuildCreativeModeTabContentsEvent` (a mod bus event,
  registered by hand in the mod's constructor since a class cannot subscribe to both buses) and
  from `ModifyRecipeJsonsEvent`, which runs before the recipe JSON is deserialized and so also keeps
  the item out of the recipe book; it re-runs on `/reload`, which is what makes the switch
  reversible. `/summon` still answers `Summoned new X` when the mob was refused, because vanilla's
  `tryAddFreshEntityWithPassengers` does not look at whether the entity landed.
- The mob switches are one boolean per mob (`enableGoblin`, `enableMordorOrc`, `enableShelob`, ...)
  under `[server.mobs]`, from a hand-written table in `TolkienMobsConfig.MOB_TOGGLES` that pairs each
  switch with the entity id it stands for. The table cannot be derived: the spec is built while the
  mod is still being constructed, so the mod's entities are not in the entity registry yet, and a
  display name for the comment would need a language file that is not loaded that early either. The
  price is that a mob added later needs a line there, which is what `warnOnMobsWithoutSwitch` is for:
  it reads the spawn eggs on startup and names in the log any mob with no switch of its own. The
  family headings ("Ambient mobs", "Passive mobs", "NPCs", "Hostile mobs", "Boss mobs") ride as the
  first comment line of the first switch in each group, since `ModConfigSpec` cannot write a comment
  that belongs to no entry.
- **`BuiltInRegistries.ENTITY_TYPE` and `BuiltInRegistries.ITEM` are *defaulted* registries in
  26.1**: an id no entry answers to comes back as the registry's default entry (an entity type, or
  air) rather than as null. Any config name that is resolved against them has to be checked with
  `containsKey` first; a bare `getValue` silently turns a typo into whichever mob the registry
  happens to default to. This was caught only by running a server and summoning the mob.
- `[server.spawner]`'s numbers are what a *new* camo spawner starts with: each spawner keeps its own
  copy in its NBT and its screen writes those, so a change in the file shows on the next one placed,
  not on the ones already standing. `CamoSpawnerBlockEntity` builds its `SpawnerRanges`/`SpawnerDelays`
  from the config at construction, and `spawnerMaxDelay()` never returns less than `spawnerMinDelay()`
  whatever the two say. The screen's buttons allow exactly the ranges the config does.
- The magnet's reach is read where it is used - `BackpackUpgrades.magnetRange()` asks the config for
  the tier - and `BackpackMagnet` sweeps a box the size of the largest configured tier, so raising
  one range widens every sweep. The three magnet items are `MagnetUpgradeItem`s because their lore
  states that reach: the language file holds `%s` and the item fills it from the config at tooltip
  time, which is why those three are registered without `setHasLore`.
- Vanilla badlands strata still colour a few Nurn columns at biome borders. The surface system and
  `execute if biome` both read the fuzzed biome manager, so within a few blocks of a wooded badlands
  or jungle cell the badlands terracotta banding runs even where the stored biome cell is Nurn
  (355 such blocks across 2272 fresh Nurn columns). It is a boundary effect, and it is also why a
  Nurn village can have a sandstone or terracotta block in its outskirts that the village did not
  place.

## Naming facts worth not rediscovering

- **26.1 names an entity through `getTypeName()`, not through its entity type.** `Entity.getName()`
  answers with the custom name, or otherwise `Entity.getTypeName()`, which is the type's own
  description - but `Villager` overrides it with its *profession's* name, and an unprofessed villager
  holds `minecraft:none`, whose name is "Villager". A mod entity extending `Villager` therefore
  introduces itself as a villager in its name tag, in vanilla's `/summon` message and in death
  messages until it takes a job, which is what made every one of the mod's folk a villager.
  `TolkienVillagerEntity.getTypeName()` answers the no-trade case with its own type's description.
  The wandering-trader branch is unaffected: `AbstractVillager` does not override the method, so
  `TolkienWanderingEntity` and the traders based on it have always shown their own names. The title
  of the screen a villager trades in is that same `getDisplayName()`, so a name change shows there
  too, and a driven race+trade table would have to keep it sensible.
- The lang table for the mod's villagers carries a race name (`entity.tolkienmobs.entityttmdwarf` =
  "Dwarf") beside a race-then-trade name for every profession, written by `addVillager`; its
  no-trade entry (`entity.tolkienmobs.entityttmdwarf.tolkienmobs.none`) writes the race it was
  handed. It used to hardcode "Human" there for every race, and the pet-merchant and junk-trader
  entries had each other's names - in the villager table and in the profession names the game shows
  (`entity.minecraft.villager.tolkienmobs.pet_merchant`) alike. Nothing reads the per-race keys today
  - the trade's own name is what shows - so those strings were inert rather than visible.
- **A POI type's blocks are what makes a block a work block.** Each of the mod's professions names
  its job site by comparing the POI holder against its own `PoiType`, so the grocers' bamboo block,
  the banker's gold block and the trinket smith's ancient debris were the only blocks those trades
  would work at. They are the mod's own furniture now - fireplace, piggy bank, trinket table - read
  off the block's own state definition. `BuiltInRegistries` declares `POINT_OF_INTEREST_TYPE` after
  `BLOCK`, so the block registry is filled when a POI type's supplier runs and it may name mod
  blocks. A POI is created where a block is placed, by a player and by a structure alike.
- A jobless villager only claims a POI that `#minecraft:acquirable_job_site` names, and the trade it
  takes is the first registered profession whose `heldJobSite` test passes for the POI at the position
  it remembered (`AssignProfessionFromJobSite` reads that POI again and walks the profession registry),
  so a site no profession names leaves the villager unprofessed and reading `minecraft:none`. Two
  traps cost a lot of time here: a villager summoned into a chunk that is not force-loaded is created
  and then dropped (`No entity was found` on the next command), and one that cannot path to the site
  takes no job at all - so read the summon's `Pos` back before believing a null result, and pave the
  ground first. A site's existence can be read straight out of the world instead: the saved poi data
  under `<level>/dimensions/minecraft/overworld/poi` holds one record per site, with the type as a
  string, so a `Sections`/`Records` NBT dump answers "is this block a work block" without a villager.
  Read the whole inflated record though - the region file's length field is the *compressed* size, and
  a buffer that size truncates the records after the first and invents a missing POI that is not.

## Mount and passenger facts worth not rediscovering

- **A riding entity's saved position is not its own.** 26.1's `Entity.saveWithoutId` writes `Pos`
  for a passenger as `(vehicle.getX(), this.getY(), vehicle.getZ())`, so `/data get entity` on a
  ridden mob always reports its mount's x/z with the passenger's own height. A seat, a jockey's
  place or any other riding offset therefore *reads* as zero however well it works - this is what
  made the steed's attachment-point seat look broken while it was placing the rider correctly.
  Measure a seat another way: teleport a witness entity to the rider (`execute as <rider>
  positioned as @s run tp <witness> ~ ~ ~` - `as` alone does not adopt the entity's position), print
  it from inside `positionRider`, or move the mount itself.
- A horse keeps a seat through `EntityAttachment.PASSENGER` on its entity type: `.attach(PASSENGER,
  x, y, z)` declares the point in the animal's own frame, `EntityAttachments.getClamped` turns it by
  the mount's yaw, and `Entity.positionRider` sets the rider to `mount.position() + point -
  passenger.getVehicleAttachmentPoint(...)`. `AbstractHorse.getPassengerAttachmentPoint` adds a
  rearing shift of `(0, 0.15 * standAnimO, -0.7 * standAnimO)`, which is zero for a standing horse,
  so a declared point lands exactly. Measured on the Nazgûl steed, whose seat is
  `(0.3, 1.375, 0.25)`: the rider stands at `(0.30, 1.375, 0.25)` at yaw 0, `(-0.25, 1.375, 0.30)`
  at 90, and the mirrors of those at 180 and 270.

Before starting work, read `docs/HANDOFF.md`: it is the durable state of this project, kept up to date at the
end of every session, and it is what survives a compacted conversation. Update it when the work moves on.

