# Where the work stands

This is the note that survives a compacted conversation. The transcript can be summarised away; this file is not. Read
it before starting, then `CHANGELOG.md` for the per-change history and `docs/arda-roads.md` for how the roads are
designed. Update it at the end of a session rather than trusting the chat to be there next time. The dated sections
below are history; the running state is `docs/next-up.md`, and the newest section at the end of this file is the
handover.

## The goal

Chapter one of Arda: every scouted structure and every finalised road stands or is laid automatically in every world,
with no commands typed. A player walks the chapter and the world has already built it.

## Standing rules

- One `CHANGELOG.md` bullet per change.
- Commit to `main`; never push.
- Never playtest; the player relaunches and reports.
- "Verified" means `./gradlew compileJava -x createMinecraftArtifacts` exits 0. Say plainly when something is only
  compiled and not seen in a world.
- Commit generated JSON beside the code that generates it.
- Edits to Java are byte-level scripts in `build/tmp/` (files are CRLF; `sed -i` strips it and long heredocs truncate).
  Generated biome JSON is LF by `.gitattributes`.

## Where things live

| File | What it does |
| --- | --- |
| `faction/Pins.java` | The scouted spots: `SOURCE`, crag pins, the ford marker. "The pin wins, the marker only informs facing." |
| `faction/Keepers.java` | The bodies the line has stood, by tag, UUID and last ground, so a keeper is found in an unloaded chunk. |
| `faction/Sites.java` | Seats a build at its pin with no drift, underpins it, sweeps the ground to its roofline, and plans a road for it. `Sites.contours` stands the recorded contour walls. |
| `faction/Contours.java` | The contour wall: the trace of a shelf's rim, the wall, gate, arch, crown, stairs, flights and towers, and `LINES` - the walls a world makes. |
| `faction/ContourMarks.java` | The recorded contour lines each world has already stood, by name and dimension, so a line is laid once a world. |
| `faction/Roads.java` | `NETWORK`: the eleven roads every world is given, each as its two ends and planned by `RoadPlan` when the class loads; `ROUTES` is what the world actually holds (nothing at load, then a plan is added as it is made or read back); `BENDS`, `KINDS`, `BANDED` and `CUTS` are empty tables the planned roads answer through, and `BUILDS`/`waits` hold a road until its town stands. |
| `faction/RoadCommands.java` | The road pass: sweep, bridge, pillars, search, grade, lips, and `Progress` (the road's own record). |
| `faction/Dressing.java` | The city's own drape and the check that plans a road when one is not down. |
| `faction/RoadPaint.java` | Roads painted at world generation, as a pure function of the column. |
| `world/registration/ArdaChunkGenerator.java` | Draws every column to `ArdaMap`, lays the water, cuts Moria's halls. |
| `world/registration/TolkienBiomeGenerationSettings.java` | What a biome generates: only the mod's own features, and no carvers. |
| `run/logs/latest.log` | The evidence. `grep "Road \|laid in\|will not take\|Dressing"` answers most questions. |

A column's ground for the road pass is read by `RoadCommands.surfaceAt`, which walks down through everything
`RoadPaint.cover` calls cover - leaves, trunks, vines, snow, replaceable plants - to the soil. Both use that one
method on purpose: the reading and the corridor clearing must agree, or the clearing takes away what the road was
standing on and leaves it in the air. Roads 7 had road blocks sitting on oak leaves at the junction above
Barachen's camp, and seventy-eight columns of the camp's road left hanging when the canopy went.

The city raises itself in `CityCommands.rouse`: one piece at a time while a player is within 160 blocks of its box,
nearest piece first, and only into chunks already made - `lay(..., false)` never generates ground for a piece, so
the city fills in as it is walked. `lay(..., true)` is the hand's own path (`/tmcity band`) and still makes its
ground. The cadence follows `MinecraftServer.getCurrentSmoothedTickTime()` between four ticks and twenty. A band
whose far pieces are ground no standing player loads would otherwise wait for ever, so after five empty passes the
raise makes the ground for the nearest waiting piece and lays it, one piece a pass, and logs what the band is waiting
on; that is what closed "Rivendell only goes about half way" (Road Test 7, signed off 18 November). A road that names
its build waits for the city through `Roads.waits`, so the road out of the valley is laid after the dressing rather
than under it.

Sugar cane is placed only by `TolkienPlacedFeatures.PLACED_SHORE_REEDS`: `not(water)` at the position *and*
`would_survive` for the cane itself, because either one alone leaves a case - the refusal lets a position above a
channel through, and survival alone accepts a bed with water round it. The marsh names that feature too. Note
that `runData` cannot run while the client is open (it rewrites `build/moddev/artifacts/minecraft-patched-*.jar`
and Windows locks it); the placed-feature and biome JSONs for that change were hand-written in its shape,
and the first `runData` after the client was closed confirmed them (three files written, no differences).

The fen's trees are `TolkienPlacedFeatures.PLACED_SWAMP_TREES`, vanilla's `swamp_oak` planted exactly as
vanilla plants it (weighted 2/3 a chunk, in square, `surface_water_depth_filter(2)`, `HEIGHTMAP_OCEAN_FLOOR`,
`would_survive` an oak sapling). Vanilla's own `trees_swamp` could not be used: the generator keeps only the
mod's features, so the marsh's data listed no trees at all. The Dead Marshes still name vanilla's and still
have none, which is their look; note that every other vanilla list in both fens is stripped the same way -
the fen's grass, flowers, dead bush, mushrooms, pumpkin and lily are now the mod's own features as well
(`PLACED_MARSH_GRASS`, `PLACED_MARSH_FLOWERS`, `PLACED_DEAD_BUSH`, `PLACED_MARSH_BROWN_MUSHROOMS`,
`PLACED_MARSH_RED_MUSHROOMS`, `PLACED_PUMPKINS`), each carrying vanilla's modifier list in order; the lily
reuses `PLACED_WATERLILY`. A vanilla placed feature asked for by name is stripped and grows nothing, so a new
fen plant is a copy of vanilla's list under a mod key.

## Where it stood on 8 November 2026

Done and seen in a world by the player: the camp, Barachen's camp, the wood tower and one crag place at their pins; the
camp-to-ford road lays; the Rivendell crossing lays in full (`laid in 53 steps, 2621 columns`).

Done and only compiled (not seen): two refused crags re-attempting, the ground past plants, the sweep that carries the
ground around every build to its roofline, no vanilla world generation in Arda, and roads spanning a hole.

A keeper is now asked of the world by its tag rather than found in a box round his post, a body left outside his reach
of the post is walked back to it, and every stood body is written down in the save (`tolkienmobs:keepers`) so he is
found in an unloaded chunk rather than stood again. The crag's troll, the Witch-king and the three of his ring keep the
same note (a tag may own several bodies, and the ring is stood only for the slots its count leaves empty): compiled, not
yet seen in a world.

The camps stand their own men now. `Sites.CAMP_OWNERS` gives Thorenhad Elladan and Barachen's fire Barachen, wearing
the campaign's giver tags and written into `tolkienmobs:keepers` under the tag `Campaign.keeperWith` asks for, so the
line finds the body the world stood instead of standing a second one; a nameless keeper already at a named camp is
taken away. A camp the world raised from its pin is not laid again at its place's middle (`Sites.raisedAt` guards
`standTent`), and Barachen's fire gets Barachen's cut rather than Elladan's. Compiled, not yet seen in a world.

Roads can be bent through recorded points now: `Roads.BENDS` holds a list of blocks per route, and the walk is split
into a leg per bend so the line is forced through each one. A route with no entry there is walked exactly as before,
one leg from the door to the far end. The Thorenhad road is bent through the three marks walked in Roads 3 - 4875, 74, -3179, then 4885, 74, -3133,
then 4903, 74, -3102. Its first alignment, before them, was 1016 stations long: it looped north and east
and back to the far end, which is why it went through the ford.
Compiled, not yet seen in a world.
A road already in progress keeps its saved alignment, so `/tmroad forget` at the build clears the note and
the site's road flag, and the next tick walks it again with whatever bends are recorded for it.

A road is one of three kinds, and the kind is its width: a wild track three blocks wide, the transition's five, a
city's own seven. `Roads.BANDED` names the roads the bands decide - Rivendell's crossing and the Thorenhad main road -
so those are a road where they meet a build and a track in between; every other route is a wild build's own way out
and is laid wild from its door, width and surface both. A route naming a kind in `Roads.KINDS` overrides both (none
named yet). A hairpin's apron is one kind wider than the run it turns, and a wild edge is worn by one column in three.
`Roads.BUILDS` says which build a road leaves from where the road has a name of its own, so forgetting the road at a
camp still clears the camp's flag.

The Thorenhad road's camp branch is recorded: Elladan's camp walks out of its door at 4648, 90, -3314 down its own
paving to a bend at 4648, 89, -3321 - where the camp's stone path ends - and then over to the main road's own start
mark at 4633, 91, -3331 as a wild track three wide (`ELLADAN_BRANCH`). The turn is about sixty degrees, taken at the
paving's end, so the branch comes down onto the main road along the line that road runs rather than carrying straight
on past the junction into the trees. The main road runs from that mark
the ford being its other end - from which it runs banded down to the ford's road end at 4972, 86, -3075. The camp is
dressed first, so the branch is the road its own approach plans; the main road is planned by standing near its end and
running `/tmroad build`. The camp's old main-road note is under `tolkienmobs:key_structures/elledancamp`, which no
route uses now, so it is ignored rather than resumed.

Roads are begun by ground now, not by a build being found: a pass is the world's, held by road, and any
chunk a dry road passes through starts that road from whichever end the player meets it - stepping while the
ground under its head is loaded, waiting when it is not, so a road survives a walk away or a logout. The end
it is met at is the end it lays from: `RoadJob.outward` is set at planning time from the point that asked
(the chunk's centre, a build's middle) and measured along the road's own line - its door, the bends in the
order the road walks them, its far end - rather than through the hill between them, so a player on a bend is
placed by the bend they are beside. A dry road met at its far end has its stations turned round and
its two ends' ground swapped before the grade is laid, so the player facing the road sees it come towards them
rather than fill in behind a hill three hundred blocks away. The note keeps the alignment in laying order, so
a pass carried over a restart resumes the same way. A crossing is still begun by its city's dressing, because
a bridge needs its span and abutments first, and keeps its own order - its geometry is the span, not a place.
`RoadCommands.PASSES` is the one store, so a build's approach and a road met in the open cannot plan two passes
over the same stretch.

A road already laid keeps the width and the surface it was laid with: `/tmroad forget` at the build then a re-walk
lays the new kind over it, but columns the old road paved or widened are not taken back.

Barachen's fire has its track: from the camp's south door at 4820, 76, -2886 to the mark at 4892, 74, -3097 where the
Thorenhad road runs past, wild and three wide the whole way. Compiled, not yet seen in a world.

## The session that stopped here: 8 November, Roads 5

Committed, compiled, not seen in a world: `6f6f829c` furnished the water biomes; `3b70723d` made the Thorenhad road
a main road (`Kind.MAIN`, seven wide, of the country's own surface, removed from `BANDED`); `aa747f35` made its grade
answer to its own column's ground within the same cut-and-fill, water keeping the relief because the river is the
bridge's; `b5bc3323` stopped `shore_reeds` placing cane in a water column.

The player made `Scouting World - Roads 5` and reported three things from it: the Thorenhad road is significantly
better but still lifts toward its far end and stays there to the termination point; Barachen's road digs down at its
end but does terminate properly; and the rivers were standing full of sugar cane across their width, which was the
`WORLD_SURFACE_WG` bed read described in `b5bc3323`.

**Markers walked in Roads 5**, read with `tools/ammolite_markers.py` (6 `block_ammolite`, 4 groups):

| marker | position | the player's word for it |
| --- | --- | --- |
| 4741, 81, -3092 | cave end | three cave ends for the chapter's four crags, two of them converging on one |
| 4741, 81, -3086 | cave end | as above |
| 4741, 81, -3082 | cave end | as above |
| 4786, 78, -3082 | not yet explained | 24 south of the wood ruin's own `.end` at 4787, 78, -3058 |
| 4819, 76, -2897 | bend | guides the track away from Barachen's camp, 11 south of its door |
| 4895, 74, -3075 | road end | where Barachen's track should go, nearer the ford than the 4892, 74, -3097 in `ROUTES` |

So no cave marker is missing: three markers for four caves is what the player described. What is missing is the
**pairing** - which of the three at x 4741 ends Bandrith's, Hoklond's, Sholdroth's or Matuna's road, and which two
share one. It cannot be derived: the three sit within ten blocks of each other, the three crags are 620 to 720 blocks
north of them and Matuna's lair is 63. A wrong pairing lays a road to the wrong crag.

**Not yet measured.** An attempt to read the two reported ends out of the save scanned the arda dimension for
`minecraft:dirt_path` and found 1,004 paths in 18 cells, so the save reads; but a `gb.blocks_from_world` read of the
box round the ford end (4880, 60, -3130 to 5000, 110, -3030) came back with no blocks at all, which was the probe's own bug - it took
the topmost block of each column, and the topmost block in a saved section is air, so every column read as
air and no road could be found. The chunks were there all along; `blocks_from_world` reads this save fine. Both defects are
therefore still unmeasured: the player's F3 coordinates for the lift and for the dig are what settles which chunks to
look at. The suspicion on the lift is the two `SETTLE_PASSES` sweeps that run after the ground clamp - they answer to
the pinned ends and not to the ground, so a far end whose `endGround` reads a mound can carry the last stretch up
above its own ground; on the dig it is the opposite, a pinned end below the ground it meets.

**The lift at the ford end is explained and fixed, only compiled.** Read out of Roads 5 by a probe over the road's own
columns (surface in the main road's mix with stone under it): three hundred stations level at y 80 while the ground
either side ran 74 to 79, four to five blocks of stone under the surface the whole way. The grade was *seeded* from
`relief`, the middle of the ground eight stations either side, so it began as a shelf and the +/-4 band could only
stop it drifting further. A route that names its kind now seeds from its own column's ground instead. The dig at
Barachen's end is the same rule seen the other way round and should move with it. Neither has been seen in a world:
re-laying over the old road will keep reading the old fill as ground, so only a fresh world or pristine ground shows
the difference.

**The lift and the digs are one fault, and it is ground that was never made.** Roads 6 was graded with `f635badd` in
it, and the shelf stayed, because the seeding was not the cause. `surfaceAt` read heights off chunks nobody had
generated, `fillVoid` carried the nearest readable station across them, and each route's middle became a flat line at
the height of the stations its own ends stood on. The save's own notes (`dimensions/minecraft/overworld/data/tolkienmobs/
roads.dat`: `approach` is the line, `height` the grade) show it: Barachen's camp 241 stations at 74 while its country
rises to 90; `troll_cave`, `_2`, `_3` at 75 up Eregion, climbing only at the crag end, which had been visited. The same
missing ground steered the search into the corridor it could read, which is why three cave roads share one lane at
x 4832 and two of them set off south first (cave 2 and cave 3: 909 stations within seven blocks). `surfaceAt` now
calls `level.getChunk` first. Not yet seen in a world, and it costs chunk generation during the walk; a fresh world
will show whether the grades and the three separate lines come out as country roads.

**The ruin's road now ends on Barachen's own road.** The scout set two marks in Roads 7: 4787, 78, -3082 below the
ruin - one block from the bend already recorded - and 4892, 74, -3044, which stands on Barachen's camp road's own
line. `Sites.WOOD_RUIN` now leaves the ruin's south edge at 4787, -3058, runs south through 4787, -3082 and east to
4892, -3044, so the ruin joins the track the camp uses instead of ending in open country on the crag pin; the crags'
three roads still share their pins without it. The ruin measures 4783..4795 by -3058..-3047 of stone brick, spruce
fence and trapdoor, so its footprint is that box less the row the road leaves on. Not yet seen in a world.

**Wild tracks were cutting notches through terraces; they now step up them.** A route naming no kind was held to the
same four blocks of cut and fill as a named road and measured from `relief`, which on stepped ground sits below the
terrace being crossed - hence the slot in the cave-road images, five blocks into the hillside at the median at
4573, -2414. Such a route now takes its own column's ground with a band of one block (`WILD_BAND`), the sweeps making
a terrace a two-station step; named roads keep `CUT_FILL`. Not yet seen in a world.

*(Answered in Roads 7 - see above.)* **The wood ruin's road was laid end to end with nothing to join.** Its line runs
4741, -3092 to 4787, -3058, and the world has road within a block of both ends, so the laying is whole. But 4787,
-3058 stands in open country: the cave corridor that passes Barachen's camp runs at x 4832, forty-six blocks east,
and the main road is two hundred away to the south-west. If the ruin is meant to join that corridor, it is a route
change - the far end or a bend - not a laying fault, and the shared pin at 4741, -3092 is what it ties to now.

**The next three moves**, in order: the two graded ends - the lift at the Thorenhad road's far end and the dig at
Barachen's - once the player's F3 coordinates name the chunks to read; then the five new roads in a world, since none
of them has been seen laid and a 700-block road between countries is where a search is most likely to fall back on the
straight line (the log says `no walked way to ..., so the straight line is laid instead` when it does); then the crag
footprints these routes assume, twenty-eight either side of the middle, against what `Sites` measures for a crag.

Reminder for the next session: `forget` then `build` re-lays a road, but the blocks already laid are read back by
`surfaceAt` as ground, so a re-lay over an old embankment will keep riding it. Only pristine ground shows a grading
change.

### The network as walked

Eleven markers now read out of Roads 5, every one the player described and nothing scanned that was not named:

| marker | what it is |
| --- | --- |
| 4460, 124, -2477 | the crag Bandrith's cave, marker on its pin |
| 4508, 123, -2429 | the crag Sholdroth's cave |
| 4568, 111, -2511 | the crag Hoklond's cave |
| 4633, 92, -3081 | the crag Matuna's lair |
| 4741, 81, -3082 | a cave road's end, for the nearest cave |
| 4741, 81, -3086 | a cave road's end, for the next cave |
| 4741, 81, -3092 | a cave road's end shared by the last two, and the start of the wood ruin's road |
| 4786, 78, -3082 | the wood ruin road's bend |
| 4819, 76, -2903 | Barachen's track's first bend, 11 south of its door |
| 4896, 74, -2980 | Barachen's track's second bend |
| 4895, 74, -3075 | where Barachen's track terminates |

**The cave pairing is by closest to furthest**, measured from the three pins: Matuna's lair (108 blocks) is nearest
and takes 4741, 81, -3082; Hoklond's cave (604) is next and takes 4741, 81, -3086; Bandrith's (670) and Sholdroth's
(698) are the last two and share 4741, 81, -3092. The shared pin is also where the wood ruin's road begins: the ruin's
own `.end` at 4787, 78, -3058, through the bend at 4786, 78, -3082, to 4741, 81, -3092 - which is what ties the ruin,
the four crags and the cluster into one network.

**Barachen's track** is walked as door 4820, 76, -2886 - bend 4819, 76, -2903 - bend 4896, 74, -2980 - terminus
4895, 74, -3075, replacing the single straight leg that `ROUTES` holds now.

**Asked of the player before the routes are written**, since both change where a road is graded to:

1. Is a cave road's crag end the recorded `.end` pin, 27-28 blocks out from the middle of the crag (4515, 121, -2446;
   4624, 107, -2479; 4562, 120, -2398; 4689, 86, -3050), or the marker standing at the crag's own middle (4460, 124,
   -2477 and the others)? The `.end` pins are what `Pins` calls "the ground a road arriving at a crag has to meet".
2. Is Barachen's terminus the marker at 4895, 74, -3075, or the 4892, 74, -3097 that `ROUTES` still names?

Answered: the `.end` pins are the crag ends, and Barachen's terminus stays 4892, 74, -3097. The five routes and
the three bends are written in `Roads` - the four crags, the ruin's connector and Barachen's two bends - and
`RoadCorridor` starts a pass for anything in `ROUTES`, so nothing else has to be told about them. **Re-answered on
6 December 2026:** the crag ends are the **mouth blocks**, not the 27-28-block offsets this question asks about, and
the four `.end` pins were moved onto them (4,476, 115, -2,443 and its three neighbours) so that the mark and the
road head are one block. The numbers in the question above are the old answer and stand as history.

## Open

- **Two crags** were refused by `plane`/`ground()`; the fix reads ground past plants and a refusal now names the column
  and the block. If one is still refused the log says why — water is still a refusal, and that means a re-pin.
- **Runtime files are per world.** `CityCommands.folder(level)` resolves `<save>/tolkienmobs/rivendell`, and the
  jar cut is the source of pieces (`cut()` tries the jar first, then that folder). Nothing in the mod writes beside the
  game directory any more; a world that used the old folder re-dresses once.
- **Crags are seated fifteen blocks in** (nine before), so the rock skirt and the bare shell are underground and only
  the mouth and the crown's rock show. A crag already standing keeps the seat it was placed with; the new seat applies
  to a crag built after the change.
- **The camp road** stopped mid-grade in the last session: `SEARCH done` with no `GRADE done` after it. A pass steps
  only while a player is within `ROAD_REACH` (96) of the block it has reached, so a road that looks stopped may just be
  waiting. Check for `laid in` before calling it a failure.
- **Vanilla structures** still reach the four vanilla biomes the dimension borrows (`deep_ocean`, `warm_ocean`,
  `frozen_ocean`/`deep_frozen_ocean`, `river`, `beach`): shipwrecks, ocean ruins, buried treasure. Mod biomes are in no
  vanilla structure tag, so nothing vanilla places on land.
- **Arda's ground grows only what is ours.** No vanilla features at all, so the country is furnished by the mod's own
  tree features through `neoforge/biome_modifier/tree/arda_*.json` (broadleaf, woodland, Imladris) and by
  `plants/arda_cover.json`, which lays the new ground cover over every land biome in the `arda_cover` tag. Chunks made
  before the change keep what they have, so a seam is expected at the old edge.
- **The default trees are grown, not laid.** `natural_tree_1..3` are `Feature.TREE` configurations now, shaped by
  `OpenGrownTrunkPlacer` (limb settings in `LimbsConfig`) from the three templates kept in `structure/natural`;
  `NaturalTreeFeature` and its feature registrations are gone. The measurements they were built from: bole 10/13/40,
  foot 0/2/3, limbs 5/6/10 with one or two more, crown radius 5/11/19, templates 13/24/46 tall. Unseen in a world -
  check a Trollshaws or Eryn Vorn wood for the foot reading as roots, for a crown that still reads as a rounded dome,
  and for a limb ever ending inside a neighbouring tree's trunk.
  **Arda's worldgen is read from the pack's JSON**, not from the code bootstrap: `TolkienConfiguredFeatures` and
  `TolkienPlacedFeatures` only feed the data generator, and `./gradlew runData` has to follow any change to a
  configured or placed feature. Missing that is what stopped Roads 7 loading - the generated JSON still named the
  retired `tolkienmobs:natural_tree_1..3` features, and the registry refused it as unbound. `runData` rewrote just
  those three files (`written: 3`), so the rest of the pack is unchanged.
  **The trees need their ground filter.** `NaturalTreeFeature` judged soil itself; `Feature.TREE` only knows what
  the placement gives it, and the tree placement's heightmap is `OCEAN_FLOOR`, which ignores leaves but counts
  logs - so with no filter a tree stands on the last trunk's top and a wood grows to build height (measured: 3,091
  wood columns above y 150 in 61x61 at the ruin, crowns at 319). The three placed features pass `Blocks.OAK_SAPLING`
  so the sapling's own survival test is the ground rule. Roads 7's already-generated chunks still hold the stacked
  trees; the fix shows in chunks generated after it.
- A build already standing in an older world keeps its old seat; the sweep does not re-seat it.

- **A road's note is checked, not believed.** `Progress` writes `at` (where the road met the build) and `block`
  (what stood there) with `down`, and `RoadCommands.standing` only takes the note while that block is still the block;
  `down()` and `RoadJob.restore` both go through it. This is why the crossing never started in the Scouting World:
  `.../overworld/data/tolkienmobs/roads.dat` held `rivendell -> down` with no probe, `Dressing.start` therefore saw
  `roadDown`, the ring was dressed, `_dressed.txt` was written `1 1`, and no pass was ever planned. The old note is now
  stale by construction and the crossing is planned on the next load. `/tmroad build` answered
  `Index 2 out of bounds for length 2` because `ALREADY_DOWN` carried a two-number far side; it carries three now.
- **Mallorns no longer grow in Imladris.** The valley is `tolkienmobs:imladris`, so `#tolkienmobs:arda_mallorn` (that
  biome, and only it) carpeted the city's own floor in golden crowns the cut cannot clear: a cut lays its pieces and
  leaves the country beside them. The tag names `tolkienmobs:lorinand` now. Chunks already generated keep their trees,
  so the current world's valley stays wooded until those chunks are remade.
- **The drape no longer floors the ring with leaves.** Its skin was the motion-blocking top of the column - a leaf
  block on a wooded column - and it laid that back down at the cap. The skin now comes from under the crown and the
  tree above it is cleared with the column.

- **Arda's sky is y 320, not 319.** `arda_type` is `min_y -64, height 384`, so `level.getMaxY()` is 320 and the last
  standable block is 319. The city cut's guards compared a piece's top against `getMaxY()` as if it were standable, so
  tops at exactly 320 were laid; `lay()` now clips every piece with a `BoundingBox` whose top is `getMaxY() - 1`, and
  both guards refuse `>= getMaxY()`. The `sectionPos out of bounds` errors in the 18:17 log came from those writes. The
  `DUMMY block entity` warnings at y 320-326 in `Scouting World` are already in those chunks (from a city raised six
  blocks higher, before the pin moved down); clipping stops new ones, but the old records stay until those chunks are
  remade.

- **The test world's above-sky records are gone.** `Scouting World` carried 1,436 chunk sections at section Y 20
  (y 320-335, 442 of them holding blocks) and 4 block entities at y 320-326, all from a city laid before the cut was
  clipped to the sky. `build/tmp/ceiling_entities.py` (scan|strip, untracked, rebuilt on demand) reads the Anvil region
  and POI files directly and drops `block_entities` with y >= 320 and `sections`/POI `Sections` with Y >= 20, backing up
  the files first. Run over `run/saves/Scouting World/dimensions/tolkienmobs/arda`: 5 regions rewritten, 4,800 chunks
  compared against the backup with `clean(original) == live` holding for every one, so nothing but those records moved.
  Backups at `build/tmp/arda-region-backup/20261107-190006` and `.../20261107-190141`. A section's `Y` is an absolute
  section coordinate (-4..19 here), stored as a **signed byte**: read unsigned, -4..-1 look like 252..255 and a filter
  on "Y >= 20" deletes the bottom four sections of every chunk. That mistake was made and restored from the first
  backup before the strip above.

- **The valley's crowd is counted, not re-stood.** `Campaign.crowd` stood `VALLEY_FOLK - stood` bodies on every pass
  while `stood` counted only the marks answered that pass, so a full city (all marks taken, `stood` 0) stood 24 new
  elves every second: the 19:39 session's files hold 3,439 Elves, 2,570 of them `valley_folk`, and 5,211 items, with
  `Can't keep up` climbing from 2s to 8.4s. It now counts the loose walkers first (`looseFolk`), and `nearby` searches
  the home radius rather than 6 blocks so a wanderer is not doubled. The bodies the old loop made are still in the
  world's `entities` files and will keep the test world slow until they are stripped; the ceiling stripper's approach
  works on `entities` region files too.

- **The test world's folk are back to 24.** `build/tmp/arda_folk.py` (report|strip|verify) splices each chunk's
  `Entities` list in place, so nothing but that list moves. Arda held 10,353 entities: 5,211 dropped items, 3,439 Elves,
  2,570 `valley_folk` and 620 bodies wearing a mark slot. Kept: one body per mark (15 slots), the three Elves of the line
  (tagged by name, not by slot, and untouched) and six loose walkers - 24 in all - and every item removed, 8,377 entities
  gone, 1,976 left. Verified by rebuilding all 2,823 chunks from the backup and comparing bytes, and by checking every
  other entity type's count is unchanged. Backup: `build/tmp/arda-entity-backup/20261108-033557` (the original) and
  `.../033640`. A mark's tag is `tolkienmobs:valley_folk:N`, **not** the base tag: a first pass that matched the base tag
  kept 620 slot duplicates, was restored byte-for-byte from the backup, and was re-run with the slot rule.

- **One body for each Elf of the line.** Arda held 45 Glorfindels (all stacked at 5614,250,-3210), 43 Elronds and 29
  Legolases: a keeper the campaign could not find within its reach was stood again wherever the player happened to be.
  One body per name tag is kept - the one nearest the stand `VALLEY_STANDS` writes for it around `rivendell`'s centre,
  5206,136,-3033 from `places.dat` - and 114 were dropped (all `entityttmhuman`, the keepers' own body type; the 270
  Elves are untouched). Kept: Elrond at 5183,132,-3027 (inside the valley), Glorfindel at 5614,250,-3210 and Legolas at
  5400,158,-3218 (both still outside the 128-block reach, so a visit will stand the valley's own beside them). Nothing
  points at these bodies by UUID - `quest_ledger.dat`'s givers name none of them - so the stand is the whole of the
  choice. Verified by rebuilding all 2,823 chunks from the pre-cleanup backup (10,353 entities) with both rules
  applied, and matching the live bytes chunk for chunk; only items, surplus folk and the 114 humans changed.

## What the player is likely to ask next

`docs/next-up.md` is the running list - on 20 November that is Carn Dûm's ground first, then the fresh-world checks
the road rework and the Shire's start still owe. The list that used to stand here was the chapter-one forecast and
is history.

The drawing's default country is `Country.TEMPERATE_SEA`, so any cell a fill misses is sea, and the shore is read
off the ground now, not off the blended cell height, which is what stopped a cell drawn at 70 beside a sea drawn at
38 from painting an eighty-block beach across country nowhere near water. `build/tmp/grid_holes.py` rebuilds the
grid from `draw()` (fills and the mountains' `line()`) and lists the landlocked holes left: (13,22)-(16,22), (22,22),
(27,19), (24,13)-(24,14), (23,5)-(23,6), (15,27), (21,31), (34,30), (37,30)-(42,30) and (2,19) are still sea in the
middle of land. Firien's western cell and its southern foot are filled.
`build/tmp/fill_all.py` rebuilds the grid from `draw()` - the fills and the mountains' `line()`, which the
first checker silently skipped - and fills every cell closed in by land on five or more of its eight sides,
with one override: the cell below Lindon goes to Lindon, not to Ered Luin behind it. Filling a cell uncovers
the next, so it sweeps until the list settles (four sweeps, 44 cells); `build/tmp/check_holes.py` exits non-zero
if any landlocked hole is left. The drawing's default is `Country.TEMPERATE_SEA`, so a country without a `fill`
is sea, and the inland seas the map does draw (Rhun, Nurnen) survive because they reach open water.
Every `Country` in the enum now has cells but `IMLADRIS`, which is the valley laid over the Trollshaws' cells
and blended back into them, and the three seas, which are the grid's default. `python build/tmp/check_holes.py`
prints the countries with no cells as well as the landlocked holes, so a new country is added to the enum, given
a `fill`, and checked there.

A country's tags and the lists it inherits are read together. `UMBAR` was registered `hostile` but took `gondorSpawning()`, so the corsairs' country had no monster in it at all; it takes `haradwaithSpawning()` now. `MINHIRIATH` is `density/sparse` but sat in `#tolkienmobs:arda_broadleaf`, so culumalda and lebethron grew over an empty coast: it is out of that tag, and its tints are grey-green (`#82996a` grass, `#6e8060` leaves) instead of blue. `CARDOLAN` and `ENEDWAITH` keep Eriador's and Dunland's ground and spawns, and `DORWINION` keeps the Gladden's peaceful list - all three match their tags. No surface rule names any of the five, so they wear `overworldLikeFloor()`'s grass over dirt: right for the four temperate ones, but Umbar is hot and rainless beside Harad's sand, so if it should read as a desert coast it needs a `SAND`/`SANDSTONE` rule of its own.`runData` after touching any of these writes just the biome files (`written: 2` here).

Umbar's floor is its own rule now (`TolkienSurfaceRules.umbarSurface`): sand below y 68, the biome's olive grass
above it, and sandstone under the sand. The fallback gave it grass over dirt in a rainless country beside Harad's
dunes. `arda_cover`'s short grass will not stand on sand, so the low coast is bare and the hills are the only green
- and only chunks generated after the rule show it. Surface rules are code, not JSON: no `runData` is needed for
this, unlike a changed configured or placed feature.

The tag-versus-list check now covers the older countries, and the rule is: a country's registered tags, its spawn
list, its surface rule and its `arda_*` memberships are read together. Ered Mithrin (`hostile`) had no monster and
takes `hithaeglirSpawning()`; Eregion (`peaceful`) had Firien's Hurons and has `eregionSpawning()`, Firien's list
without them; Brown Lands and Emyn Muil (`density/sparse`) are out of `#tolkienmobs:arda_broadleaf`; Khand
(`desert`) shares Harad's sand rule now; Brown Lands and Eastern Waste (`wasteland`, `dry`) get `wastelandFloor()` -
coarse dirt, gravel outcrops, grass only by water. `SOUTHRON` and `ORC_TRADER` were the only land spawns without a
charge, added where they spawn (`haradwaithSpawning`, `mordorSpawning`, `nurnSpawning`), which rewrote the spawn
costs of haradwaith, khand, umbar, mordor, ash_mountains and nurn. Dagorlad is tagged plains and temperate, so it
keeps the grass floor. The ten water biomes give their fish no spawn charge either - vanilla's river and ocean do
the same, so that is not a defect.


Umbar's shore split was checked before anything else touched it: `UMBAR` is drawn at 70+/-8, sea level is 63 and
Belfalas (68+/-5) is the northern neighbour, so `UMBAR_SHORE_HEIGHT` 68 leaves a five-block beach and stops the sand
at the Belfalas border. It was left as it was. Dagorlad and the Brown Lands are not a hostile/peaceful pair - neither
carries `HOSTILE` or `PEACEFUL`, and both spawn `dagorladSpawning` (brigand, warg, mordor orc, uruk, swarm), so both
are hostile in effect; Dagorlad joined `wastelandFloor()`, which is surface only. If one of them should be peaceful,
its tag and its spawn list both need changing, and neither was.

The canon floors added to `TolkienSurfaceRules`: `waterBed()` for river, river_anduin, river_celduin, river_gwathlo,
river_lune, lake, lake_evendim, long_lake, sea_of_rhun, sea_of_nurnen; `snowFloor()` for forochel, forochel_slopes,
ered_mithrin; mountain stone for moria; `highlandFloor()` for cardolan, rhudaur, dunland, ettenmoors, barrow_downs,
emyn_muil, trollshaws, eregion; `wetFloor()` for enedwaith, gladden; `woodlandFloor()` for mirkwood, mirkwood_spooky,
eryn_vorn, old_forest, fangorn, lorianand, wild_wood, firien. Eleven countries stay on the shared fallback -
belfalas, dale, dorwinion, eriador, gondor, ithilien, lindon, minhiriath, rhun, rohan, shire - because grass over
dirt is the ground they want and a rule would only duplicate it. `MUD` was missing from the class's block constants
(`TolkienSurfaceRuleData` has its own), which the first compile caught.

The two floors are now measured rather than estimated. A throwaway datagen provider built the overworld's own
`RandomState` (`RandomState.create(settings, noiseParams, 0L)`) and sampled `Noises.SURFACE` over every column of the
drawn Dunland cells (columns 12-23, rows 22-26) and Mirkwood cells (columns 27-33, rows 5-18), walking y across each
country's drawn height band (`Country.height()` plus or minus `relief()`), 552,960 and 903,168 samples. The noise is
near-normal about zero with a standard deviation of 0.31 and a range near -1.5..1.45, which is why the first bands
were off in both directions: stone at 0.45+ was 8.3% of the highlands, and podzol over -0.15..0.25 was 46.9% of the
woods. The bands in the code measure 3.0% rock, 7.9% coarse dirt and 89.0% grass on Dunland, and 2.6% coarse dirt,
24.9% podzol and 72.4% grass on Mirkwood. `steep()` is not counted, so cliffs add stone on top of those shares. The
probe and its datagen registration are deleted; these numbers are the record.

Elladan's camp at Thorenhad came out as a tower of camps, one every tick, up to build height, with Elladan
standing on the ground at the bottom of it. Two placements were each laying themselves on their own output.
`Campaign.standTent` is the fallback for a camp whose own pinned site never rose: it seated the cut on the highest
column under its footprint and laid it again on every look while `Sites.raisedAt` answered null, and once one copy
stood the heightmap answered with that copy's roof, so every look was one camp higher - its own note claimed laying it
twice was laying the same blocks, which stopped being true the moment the ground was the camp. `Sites.build` had the
same shape in a narrower window: the site's `built` record was written after the keeper, animal and stone were dressed,
so a throw at the door left the walls standing and unrecorded, and the next tick seated the next copy on the roof.
`standTent` now seats on the place's own y - the ground the name was walked on, which cannot move - and records the
camp through the new `Sites.laid`; `Sites.build` writes its record straight after the sweep and before the dressing.
Worlds that took the tower keep it: it is blocks, not data, and it has to be cleared where it stands.

A build also cannot be laid over itself now. `Sites.standsAt` reads a template's own blocks from its file and
answers whether a majority of them already stand at a corner, scanning a band of six blocks above and below because
the hands that seat a cut measure different ground (the world's pass takes the highest column, the campaign's fallback
takes the place's own y). `Sites.build` asks it before underpin and placement, `Campaign.standTent` before its own lay,
and `standingBlocks` now reads a site's record through the same guard so a record a few blocks off still counts as
standing. Road pieces and city pieces are not guarded on purpose: their positions come from a route or a band rather
than from measuring their own ground, and re-laying one is the same blocks in the same place.

The ruin came out of the ground packed with it. `ttmruin_large_2` is 14 by 29 by 13, every one of its 182 columns
has a block at y 0 (101 grass, 38 dirt, planks - the cut carries its own pad), and 101 columns are hollow above that.
Seated on the highest ground under the footprint, the hill stands inside those walls, and `Sites.sweep` only ever cut
*above* the roofline: for a column carrying the keep that is y 26-28, so the ground came up to the keep's top and the
ruin read as a mound. The sweep now reads the template's own top *and* bottom per column and its block list in one pass
(`Sites.lines`), cuts the inside down to the build's floor, skips any block the template itself stands, and leaves
fluids alone; the ring outside still eases from the roofline to the country. The place needle now asks
`Sites.stoneGround(level, place)`, which resolves a place's `<place>.stone` pin to the milestone standing on it (or the
ground it will stand on), so Rivendell's arrow goes to the stone at 6881, 212, -3512 rather than the city pin at 6587,
142, -3736.

Bandrith's and Hoklond's crags stood above the ground, and the seat was written down instead of measured:
`SUNK_CRAG` was `Seat(15, 16, ...)` and `plane()` clamps its sink between those two numbers, so every crag went down
fifteen or sixteen blocks. `troll_cave.nbt` is 56 by 36 by 56 with 42,292 blocks: layers 0 to 9 are full 2285-block rock
slabs, the chambers and tunnels are air from y 6 to 22, the way in is cut through the east flank at y 6 on x 46, z 31,
and the grass crown is at y 27. Fifteen blocks therefore buried the tunnel eleven blocks under the hill's own flank and
left the crown eleven above the highest ground - a mound sitting on a hillside with its entrance inside it. Seating by
the crown instead (this was tried first) buries the way in by the hill's own height, which is a crag nobody can enter:
the mouth has to be the datum. Each crag now has a `CRAG_MOUTHS` entry - the mouth's column and the layer its floor
sits on, read off each of the four cuts with a flood fill of their outside air (y 6 for the three the stone asks in,
y 15 for Matuna's lair) - so `plane()`'s doorway branch sets the mouth's floor at the ground the road arrives on. The
crown is still read through `lines()` and cached in `CROWNS`, now as the cap that bounds how far a crag may be set in.

The wood ruin's door was the corner of its floor plate rather than where its road arrives: `DOORWAYS` named `(0, 0)`
while the `WOOD_RUIN.end` pin is corner + 5 east on the same north face, so the seat measured the ground five blocks
west of the way in and the travel stone stood there. The plate is uniform at layer 0 - every one of its 182 columns has
a block there and the layers above are open across the whole footprint - so the arrival column is the valid sill, and
`doorX` is now 5. The same audit found the camps' doors right, found `SEAT_SINK` (4) clamping the doorway sink on
broken ground, and found Barachen's `.keeper` and `.end` pins two layers lower than the same arithmetic gives at
Elladan's camp.

## Where we stopped - 9 November 2026

The chapter-one ground is settled pending a playtest: the crags are seated by the mouth each cut opens (`CRAG_MOUTHS`,
measured off the four templates) and the wood ruin's doorway points at where its road arrives. Both are blocks, so
crags and ruins already standing in a world keep the seat they were given.

The biomes have just been audited against canon - `docs/arda-biome-canon.md` holds twelve findings with what each fix
costs, and the list of what already stands. **None of it is applied**: it is waiting on a decision, not on work.

The next sitting is chapter two's builds and roads, done the way chapter one's were - a `key_structures` cut per
beat, a site pinned in `Sites`/`Pins`, a place canon'd to its country, and the road laid from the previous build -
and then the cutscene that carries the player from chapter one's last page into chapter two's first. The pages are
already written (`docs/chapter-two-state.md`, pages 26-36) and never walked; the seam scene is that file's open
decision 3, and is the one piece of chapter two with nothing built at all.

- **Reeds and irises stand in the Gladden, and three lands have their trees.** `tolkienmobs:reed` is `SugarCaneBlock`'s
  plant under the mod's own model (`models/block/reed.json`, `textures/block/reed.png`, both brought in from the
  owner's `reed-1.19` pack), placed three high along water through `plants/add_reeds`; `tolkienmobs:flower_iris` is a
  flower like the others, through `plants/add_flower_iris`. The three new woods are `pine` (Eryn Vorn, Mirkwood
  Spooky), `holly` (Eregion) and `cypress` (Ithilien), each with `leaves_*` and `hardened_leaves_*`. Their leaf
  textures are first drafts: `textures/block/leaves_pine.png`, `leaves_holly.png`, `leaves_cypress.png`. If a texture
  is replaced, only the PNG changes - the blocks and the features do not care.
- **The reed's trunk is sugar cane's logic, not ours.** `TolkienReedBlock extends SugarCaneBlock`, so it keeps sugar
  cane's support test and growth; only the shape and the texture are the mod's. Anything that looks wrong about reeds
  standing where they should not is vanilla's own rule, not a new one.


## The seam scene - recovered, 10 November 2026

The parked note this replaces was written before the old pack was read. The scene, its script and its
cast are recovered and written up in `docs/departure-scene.md`: `FellowshipDepart1` on Gandalf (1138
ticks) spawns the household, speaks the departure and sends the eight walking, then `ElrondBye` says
the last five lines. It was never a camera scene - the old world has no camera in it - so the port needs
a tick-driven beat list and a keeper that can walk to a mark, and no camera machinery at all.

Two things are still owed by the owner: the marker set and its legend (one spot per body, plus the road
the nine leave by), and eight faces - `bilbo`, `gandalf`, `aragorn`, `boromir`, `frodo`, `samwise`,
`merry`, `pippin`. Elrond, Legolas, Gimli and Gloin are already drawn. The ground the seam was blocked
on is done: the camp and the pass road are pinned and built (87f2217a).

Nothing of the scene was built yet on the 10th - and this entry is history: the seam went in on 11 November (see
`docs/chapter-two-state.md`, *The seam*), was played on 15 November 2026 and ran smoothly as staged, so **nothing is
owed on it** and the faces and marker set above are no longer a task.


## Where we stopped - 12 November 2026

Chapter one's ground is settled and the chapter-two line stands where `docs/chapter-two-state.md` says: eleven
pages, 26 to 36, written and wired, never walked. Since the last note the shelter camp is seated on its pin and
seen in game, the goblin cave cuts and dresses itself as the player comes near, the key is stocked from
`tolkienmobs:chests/dungeonkey`, and the courtyard seam is built and driven from `Campaign.tick`.

The one thing to read before touching a structure file: a structure block never saves a structure void cell, so a
**sparse** template is how a build leaves its ground alone, and a dense one takes a cube of hillside with it. That
is `docs/structure-void.md`, with `tools/structure_void_audit.py` to check any file or the whole tree.

Next, in order: walk 26 to 36 in a fresh world; gate the inner keep's stair behind the plans; then place the ten
`ch2_*` templates and the eight key templates that have no ground. The Pinnath Fenui came off the list on 12
November 2026 - the goblin fires are a place now, written from the cave's pin rather than described as a
bearing. The full open list, with what each one costs, is the last section of `docs/chapter-two-state.md`.

## Where we stopped - 13 November 2026

The Gundabad gate is a build at last. Eight templates cut out of the map, a pass through Mount Gundabad
cut to the gate's own box so the walls stand at its edges and the plateau closes behind it, and a drape
that dresses the seam after every laying: `docs/gundabad-gate.md` has the numbers, the decisions and the
open list. The procedural cut the gate was judged against is gone.

Three things wait on the owner there. **The keep is planned** - `docs/gundabad-keep.md` now has it where the owner wants it: **underground and
dwarven**, reached through the chamber the gate carries north. Pin **(5516, 187, −7112)**, box x 5516…5637
by z −7112…−6930, floor top 189 level with the passage's, and 19 more blocks of passage to reach its south
wall. Two things must change before a page may raise it: `ON_THE_PIN`, or the seating pass lifts it 78 blocks
onto the crown, and `SELF_DRESSED`, or the sweep quarries a 122 × 183 pit down to 187.

**The gate is finished** (tag `gate-complete`): the eight pieces, the narrowed opening, the rock-only ends,
the floor bedded to its own top, the seam dressed at six blocks, and the chamber's passage carried 34 blocks north
into the mountain. It stands by itself now - `GundabadGate.autospawn` runs as the server comes up and lays it once per
world. The next work at this location is the keep, and the orc buildings in `structure/orcs` are waiting for it.

The last ground the owner called right before the opening was narrowed is tagged `gate-slope-good` (commit
1eb3595d), so a reset to it is one command. The gate is placed with `/tmgate place`, which lays it at the map's own coordinates (5575, 187,
-6830, facade south) rather than where the player stands, and is still not reached by any pin - a pin needs a name in
`PinCommands.BUILDINGS` and a raise that lays all eight pieces, or the "no commands on the map" rule is not
met. The keep's pin at 5655, 189, -6877 now sits inside the pass's new east wall and is being moved once
the gate is settled; its ground is the courtyard south of the gate, not behind it. And the sky over the
wings is carried as air until `tools/gate_capture.py --trim-sky` is run.

Nothing in the gate has been seen in game with the new ground: the chunks in the test world were made with
the first, wide pass, so they have to be made again before the gate can be measured against it.

How the ground should look now has a note of its own: `docs/terrain-style.md` sets vanilla's mountain
geometry - ridged noise, splines, 3D density, surface rules by slope - against what `ArdaMap` does, and
`AGENTS.md` points at it from the worldgen section.

The first world with the pass has been read back out of `run/saves/Mod Test` and the walls reshaped from
what it showed: the drawn rock is twenty-five blocks higher east of the gate than west, so the old wall -
which climbed straight back into the drawing - was too small to read on the left and would have swallowed
the build on the right, and its smooth blend laid down one-block treads for eighty blocks. Both walls now
reach a shoulder of 302, thirty-five above the wings, in sixteen blocks, hand back to the drawing over
the mountain climbing out of the floor at two and a half blocks per block (`PASS_STEP`) until it meets the country's
own drawn surface about fifty blocks out, where the drawing takes over. That is the shape: the gate's ends are into
the rock by about thirty blocks, nothing is stood up above the drawn massif, and there is no crest to end in a face. Not generated yet; `docs/gundabad-gate.md` has both measured tables.

The Hithaeglir's and Gundabad's fog is lifted for the screenshots (`BiomeMaker.CLEAR_RANGE_FOG`): both read a far
plane of 1024 instead of 38 and 44. It is temporary - false puts both mists back, and their own numbers never left
the two calls.

## Where we stopped - 15 November 2026

The running state is `docs/next-up.md`; this is what changed under the roads since the note above.

The old forest road east of Glóin's camp is laid and seen (`OLD_FOREST_ROAD` - the walked route, now planned from its two ends; 8231, -3641 to 11842, -3877, five wide,
every ammolite mark a bend), and it is graded on halves now - `MAX_STEP` 0.5 with the slab laid *on top* of the road
block, so the slab is the step rather than a patch under it. It climbed into Mirkwood's canopy because the hardened
leaves are a plain `Block` and nothing had tagged them, so the no-leaves heightmap read the crowns as ground; all nine
are in `minecraft:leaves` now (`0e5e98fb`).

Its two crossings are spans of their own, `OLD_FORD_BRIDGE` and `FOREST_RIVER_BRIDGE` (`015687fc`), built by the same
pass as `GLOIN_BRIDGE` from `bridge_end`/`bridge_middle` and oak-log piers to the bed. What had gone wrong before that
is worth remembering: the road asked a column *what its ground was* and only then whether a crossing covered it, so a
river column answered water (or a lily pad on the water), the crossing never fired, and the grade followed the river
down - a holey ribbon at the Old Ford and a dive at the Forest River. The pass now leaves a span's water to the span,
and pins every station of the road standing in it to the crossing's `deckY`. `Roads.water` answers from the routes
rather than from the old `WATERS` table, and a column counts as on a crossing within `CROSSING_ACROSS` (12) blocks of
the span's line, because the scout's line and the searched road do not run within three.

Both decks are raised a block above their banks (`ed220cc9`) - the Old Ford 189/188/187, the Forest River 169/168/167 -
and the rebuild was seen in a world and called right: each deck sits flush on its bank, the piers reach the bed, and the
road steps up onto the deck from either side. The pieces are stood from the near bank *down* the span's axis, which is
why both crossings are written east bank first.

## The Gundabad line, and where the walk stopped - 15 November 2026 - and works on it stopped here for a side project

The running state is `docs/next-up.md` - a table of what is next, what is paused and what is on hold, with the detail
behind each - and `docs/chapter-two-state.md` is the chapter's own record. This is how the pieces came to be what they
are, so nobody re-opens a settled thing by accident.

**The gate.** `GundabadGate.autospawn` stands it at `ArdaMap.gatePlan()` as the server comes up and had one answer for
"already standing": a netherrack course in the west wing. Break that course and the next start lays eight templates'
air over the courtyard, so it now asks the pieces' own blocks too, through `Sites.standsAt`. `/tmgate place` stays the
deliberate re-lay and `clear` the way back. The cave east of it cuts itself the same way.

**The keep.** Its plan was written down twice and differently - `ArdaMap` had 5471/-7100/176, the note had
5516/-7112/187 - and the built passage's floor top is 189, so the code's plan stood the hold eleven blocks under the
hall it opens off. The note's plan won, and the constants now read 5516/-7112/187: floor top 189, south wall at -6930
where `keepWall()` ends the hall. The captain and the wraith are placed from `keepThrone()`/`keepThroneWatch()`, so they
moved with it, to (5546, 204, -7036) and (5546, 204, -7039); the owner's mock-up of the seat at (5501, 192, -7024) is a
mark rather than part of the build and was left where it stood. The reason no hold had ever appeared is that
`GundabadKeep.autospawn` asked whether the doorway's floor was `deepslate` - and Arda's rock under the mountain is
deepslate, so every world answered "already standing". It reads the template's own blocks now, opening the box first so
an unvisited hold is read rather than assumed missing. The keep's autospawn also carries the hall to the wall every
pass, because a world whose gate already stood had its chamber ending at the older wall. **The placement looked off in
game and was on hold at the time** (settled at `KEEP_FLOOR` 176 on 18 November - see the end of this file): the world it was looked at in was built around the older plan, so it is read from a
brand-new world, which is how the rest of the walk is meant to be done.

**The captain's hunt.** `keepDugorim` filled the seat from page 2-7, and that page stays in the player's book until
Glóin takes it - so killing him left a page still naming him and the hunt stood another dwarf every pass. He now wears
`DUGORIM_DOWN_TAG` on the hand that ended him, the same scoreboard-tag answer the wraith behind him had from the start,
which is why the wraith never had the fault: it was walked and behaved. The fix was confirmed in game - felled once
more, he did not come back.

**The decisions closed.** The inner keep's spiral stair stays **open** - the hold is a place to explore, not a lock, and
page 29 stays dialogue. The chapter-one seam was played and ran smoothly as staged, so it is final. Chinese is parked
whole until a public release. Sign posts wait on a second town. The spikes are decoration with incidental damage, and
the biome audit is closed whole with its four leaf textures called right.

**The walk.** Chapter two was played in the test world from the chapter-one seam through page 32 - camp, Ulmug's fires,
the hold raised from its page, the vault, Gimli in his own cave, the captain and the wraith below the stair - and paused
there: pages 33 to 36 are all Carn Dûm ground, and Carn Dûm is what quests go to next.

## Where we stopped - 20 November 2026

The running state is `docs/next-up.md`; this is what changed since 15 November, so the dated sections above are not
mistaken for the present.

- **The Shire stands at every world's start (`0e2c70f2`).** `raiseShireOnStart` defaults `true`, because the arrival
  portal opens on the village's own crossing inside the footprint the pass clears. The pass also lifts the dedicated
  server's `pause-when-empty-seconds` for its length and gives it back when the village stands - measured, not assumed:
  a fresh level with the property at 5 s and nobody online froze the pass at `Server empty for 5 seconds, pausing`, and
  with the lift the village stood in 1053 ticks (52.7 s). Not seen in a client session.
- **The roads are planned from their two ends, not walked (`f1c7497e` onwards, 18 November).** The twenty-one walked
  routes are erased; `Roads.NETWORK` holds eleven roads as two ends each, `RoadPlan` plans them against the drawing, and
  the plan is kept in `road_plans`. Since then a leg beside a river steps inland (`6ff7d617`), a road waits for its
  build (`f3c98759`), and a crossing that met one channel twice is walked straight (`ee907452`). **None of those three
  has been laid in a world**, and no restart has ever read `road_plans.dat` back.
- **The visited builds are marked (`f3c98759`).** `Marks` holds the owner's fifteen blocks; `/tmtp`, `Waypoint`, the
  page's needle and the sign boards read them; Gundabad is a town. Not seen in a game.
- **The mustering halls are pinned per town (`067ae6cd`-`4b66b978`, 17 November).** Hobbiton's stands at -529, 101, -74
  and was called perfect in game; its pin is in `Pins.SOURCE`.
- **The keep's placement is settled at `KEEP_FLOOR` 176 (`9f88c9a0`, 18 November).** A fresh world showed the rooms on
  200 with the chamber's floor on 189; the pin is 176, the rooms' floor 189. The walk from the gate to the rooms was
  signed off on 21 November, once `d15a5ebc` cleared the passage: the hold's door is open at the end of it.
- **The Carrock and the Shire's south edge are built and unseen.** The rock stands itself at 8307, 187, -4165 and beds
  itself into the river; the village's south bank rule (`BANK_BLOCKS` 3, `DRESS_VERSION` 2) has not been looked at, and
  neither have the Shire's joins.
- **Chapter two is played through page 32 and paused at 33.** Pages 33-36 are Carn Dûm ground, and Carn Dûm is what
  quests go to next.


## Where we stopped - 23 November 2026

The running state is `docs/next-up.md`; this is what changed since 20 November, so the dated sections above are not
mistaken for the present. All five commits are on `main` and none is pushed. Each was compiled and whitespace-checked
(`./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0, `git -c core.whitespace=cr-at-eol
diff --check` exit 0); nothing here was seen in a world.

- **A held backpack no longer crashes the tick at the top of the world (`8899c615`).** `Progress Check 6` died at
  17:40:51 on 23 November with `ArrayIndexOutOfBoundsException: Index 24 out of bounds for length 24` in
  `crash-2026-11-23_17.40.51-server.txt`. The player stood at 5785, 320, -3001 - the block above the overworld's last
  one, whose 24 sections stop at 319 - carrying a magnet bag with drops on the ground. `BackpackMagnet.tick` (every
  five ticks) read the carried bag by building a detached copy in `BackpackBlockEntity.createHeld` at
  `player.blockPosition()`; Neoforge writes an attachment read on a block entity down as a block change on its chunk,
  and that write indexes sections by y, so `getMachineHandler()` asked for section 24 of 24 and the exception came out
  of the player tick. `createHeld` now keeps the player's x/z and clamps y into `getMinY()`..`getMaxY() - 1`. The copy
  is only read and saved back to its stack, so nothing else changes. The other two reports are unrelated: 22 November
  09:56 was a missing `Sites$Lines` class, 08:17 the watchdog after a sixty-second tick.
- **The Shire leg re-ends on the village's east side (`a0f54fc3`).** The owner moved its Hobbiton end from the `/tmtp`
  point at -463, -124 to -150, -382 in `Progress Check 6`, so the leg is `planned_1032_-34_-150_-382` in
  `Roads.NETWORK`, and `Roads.TOWNS` measures the 40-block village hold from that east-edge block. `Pins.SOURCE`'s
  `hobbiton` point is untouched (a pin is where the town's name stands); a world that walked the old line keeps it as
  `..._1032_-34_-463_-124` and keeps the ground it laid.
- **The Shire leg's crossing keeps the standard bridge (`3fa5d8f9`).** The drawn `bucklebury_end`/`bucklebury_middle`
  pair is reserved for the future Hobbiton-to-Bucklebury road, so `Roads.BRIDGES` is empty and `pieces` falls back to
  `bridge_end`/`bridge_middle`; the files and `tools/bridge_build.py` stay in the jar/repo. The span is `_bridge_1`,
  471, 90 to 418, 90 - fifty-four columns of the Brandywine at deck 116 - and nothing has been stood from either pair.
- **A road held at a town's edge grades from the end the hand is on (`3d8603bb`).** The hold used to grade from the
  far end, whose chunk was never loaded, so the tick never stepped it. `alignDry` now grades from the end the pass was
  asked from and cuts the town's margin wherever it falls; `heldFirst` carries the direction in the note, `joint`
  takes the grade's start height, `join` puts the arrival in front, and a waiting pass steps on the arrival's own
  ground.
- **A tree standing on a build's own ground is the build's (`bc79aab7`).** The clear reads a column top down through
  leaves and wood before deciding: a tree at or under the cut's own top is left whole (party tree), one on a hill over
  the build still goes with the hill, a crown over air still goes. `/tmcut clear` ends `N trees left standing on its
  own ground`.
- **How far a road end must be from a river bank.** The plan reads the line between the two pins block by block and
  trims water at either end (the road begins/ends on the bank, no span there), so the channel must lie **inside** the
  leg with dry ground beyond both banks. Keep at least `EXIT_REACH` 16 blocks between a pin and the water: the span's
  section reaches 16 back from each bank (8 of it `RUN_IN` forced straight onto the bridge line), and the near dry road
  is only written when it is at least one `LANE` 16 long. 32+ each side is comfortable. `BANK_SEARCH` 96 bounds the
  hunt for the first dry column; water over `MAX_SPAN` 96 columns is refused rather than bridged; `pick` takes the
  narrower of the two readings; a dry lane within `BANK_MARGIN` 3 lanes (48 blocks, `BANK_OFFSET`) of water is priced
  as bank so the road steps inland. The deck stands `DECK_OVER_WATER` 2 over the highest water and the pieces are 9
  wide (`HALF` 4).
- **What `Progress Check 6` holds.** The Shire leg's `..._2` began 16:11:13 from -488, -120, reached SEARCH with 31
  stations held and no GRADE (`_2` stopped short 16:12:05); Hobbiton stood 16:12:41; `/tmroad forget` at 16:25:29
  answered "3 sections and 0 planned". The Bree leg was built by hand 16:25:44-16:28:41 (103401 columns, stopped 38
  stations short), Bree stood 16:32:53 with no arrival line, and the 16:46:11 relog said "24 sections in hand". The
  saved record has it `stage=GRADE`, `approach=4056` from 1031, -36 to 4648, -3316, `graded at=2288/57172`, no held.
  The 16:46 milestone log warned "The Shire: no milestone could be stood at -503, 101, -314; the ground there is
  Block{minecraft:gravel}" - the village raise took that spot, and nothing was changed for it.

## Where we stopped - 25 November 2026

The running state is `docs/next-up.md`; this is what changed since 23 November. **The terrain re-base is signed off in a world.** The owner fully quit the client, made a fresh world, and reports the rivers and the drape as they were, the Shire's party tree standing, and no country plinth left under a drawn crown in the fields: "perfection, issues cleared". Every "not seen in a world" note under the terrain in `CHANGELOG.md` and `docs/next-up.md` has been closed against that world; each also names what it did not look at - caves under the drawing's land and the lava line at -54, Bree's join and its hill, the camp pins, and the Shire's four edge columns with a drawn channel in them. Nothing repairs a world raised before these fixes, so a save from before 25 November keeps its plinths, its river trench, its sawn trees and its flat tops; `Generation - Redux 2` is that broken reference, and the fresh world is the good one.

The fifteen commits since `c942dcd0` are on `main` and none is pushed: `28f70a6e` (Rivendell off and the surveyed roads paused), `6db99c2e` (the city's own passes off with it), `3fa37cf7` (the vale no longer pulls a drawn river down), `375b160b` (black 0, white 318, water 25), `9574b5ef` (the water's beds and banks mixed and rolled), `8fb015f2` (a river's width from the fall of its country), `2b54525f` (a land country held at the waterline), `a5f64647` (the builds re-based onto the drawing), `88e41834` (the walked marks re-read), `f3b9a11a` (the Shire's village seven lower), `f2372e3e` (the aquifer's water under the drawn ground filled with rock), `548fa8fa` (Arda's own noise settings at water 25), `b8ac882a` (the ring no longer cuts the river it crosses), `4e424336` (the spring exception gone), `f7c5f180` (a tree is kept only where it stands on the build's own ground). All were compiled and whitespace-checked; the last four and everything they sit on are now in a world.

**What is open.** Rivendell is off while its site is re-scouted (`ArdaMap.PLANTED = false`, no pins, the vale and the dale run off) and `Roads.NETWORK_OPEN = false` keeps the surveyed legs out of the plan. The Witch-king's seat (`Campaign.CASTLE_SEAT`, 3850, 107, -7425) still stands 13 over its castle's drawn ground and needs a walked seat or an offset from the castle's corner. The quest walk is paused at page 33, and Carn Dûm is what it goes to next.

## Where we stopped - 30 November 2026 (Michel Delving's water)

**The blue in Michel Delving's gardens was water out of a build, and the leaves were only the messenger.** `micheldelving/mill.nbt`'s launder ended in open air at course 10 - with the mill's base at y 96 over ground at 100 that is **y 106**, six courses over the lawn - and water spreads sideways before it falls, so it came down outside its own pond, ran through the garden and went on down the terrace. Leaves are waterloggable blocks and a waterlogged leaf passes the water to the next one, so a single leak soaks a whole hedge and reads as a blue mass with green tops. The launder is closed with three oak planks (the two side walls one cell further at (14, 10, 15) and (16, 10, 15), a closed end at (15, 10, 16)) and every water cell in the file is held now; `build/tmp/fix_mill_water.py` is the patch and it round-trips through `grab_build.write_tile`. **The rule this leaves behind:** a template's water is only as held as its weakest face, so before a build with water in it is placed, read its water cells for open sides - and read them against the height they will stand at over the town's own ground, not just against each other. `tools/michel_plots.py` does not check this, and the plot table said "all clear" with the leak in it. **Brandy Hall is the same fault, larger and unfixed:** `key_structures/brandyhall.nbt` carries a one-cell water staircase climbing sixteen courses in two places (x 3..23, z 44..49 and x 33..36, z 65..95) with **133 open faces** against the template's own air, and `Bucklebury.drape` cuts the hall's box level to its floor course before the hall is laid, taking away the bank such a stream would have stood in. The owner has to choose between lining that staircase as a channel and taking the standing water out. **Open too:** one Michel Delving build is reported a block or two too low and has not been named; the plan's `y` agrees with `tools/michel_grounds.json` for every piece, and `stands_on` reads the door courses out of each file, so the answer is in the build or in the ground the survey read for it rather than in the table.

**The build the owner named is the byre, and its own stream was the flood.** At world 2, -2812 the plan holds the byre (plan corner 4, -102, box 50 by 41), not the mill. Read out of `Michael Delving - 4` (`tolkienmobs:arda`, which sits inside the project at `run/saves`, so `grab_build.blocks_from_world` answers for any of it): the byre's plot held **502 water cells** where `byre.nbt` has 219, and the pond's 172 cells were there exactly - the pond is a basin and holds - while the other 330 were *flowing* water at y 93..100 that had come down out of its trough at course 6 (39 cells) and spout at course 8 (8 cells) and sheeted across the garden. Those two bodies are out (`build/tmp/fix_byre_water.py`, 219 -> 172 cells, 14,936 -> 14,889 blocks) and what is left has no open side and no air under it. **The byre is not placed low:** its frontage is flat at 102, the lane's stone is 102 and its doors land at 103, one step up, which is what the survey said; what reads as low is its own garden, whose template ground runs 92 to 99 against the town's 102 - the template's bank, three to ten courses of bowl in a flat lawn, and the reason water pools there at all. **The lesson that generalises:** "the build's water is held" has to be read in the *world*, not in the file - `byre.nbt`'s 219 cells passed a file-only check for open sides (0 of them) and still lost 330 cells in the save, because what holds a build's water is the ground the town left round it. Read a save before trusting a template's water.

**The waterlogged leaves were in the palettes all along, and no water made them.** A piece is cut out of a saved world, so a leaf, a rail or a stair that stood in or beside water there is written into the piece's palette with `waterlogged=true`. The towns place pieces through `PoolElementStructurePiece` with `LiquidSettings.IGNORE_WATERLOGGING`, and `StructureTemplate.placeInWorld` treats that setting as: `previousFluidState = null`, and with it a skipped waterlogging pass - each state is placed exactly as stored and the water around the new site is never consulted (26.1.2 has only IGNORE and APPLY; DROP is gone). So the wet blocks arrive wet in a dry town and stay wet for good. **The measurement that settles it:** in `Michael Delving - 4` the byre's plot holds 977 waterlogged leaves and **0 of them touch water**; `brandyhall.nbt` carried 5,688 waterlogged blocks (4,587 oak leaves, 1,101 spruce) and touches no leaf with its own 194 water cells. That is also why it is not every build with water in it - `mill.nbt` carries none, so its water never went blue, and a piece only carries wet blocks if its cut touched water. **What was done:** `tools/dry_pieces.py` clears `waterlogged` from a piece's blocks unless one of their six sides is water in the piece itself, and it has been run over the five Michel Delving pieces that carried it and `brandyhall.nbt` - 7,147 blocks (byre 934, weaver 504, cooper 10, forge 7, dairy 4, brandyhall 5,688), with block and water counts unchanged (byre 14,889 blocks / 172 water, brandyhall 139,469 / 194) and nothing left wet that is not in water. A block whose water is only diagonal is written dry, and that was measured too: the six such blocks in `old_man_willow` - a spruce slab, dark oak stairs and a slab, a sea pickle, at the pond's surface course - had water on all four diagonals and on no side, so the flag was what was stale, not the pond. **The lesson:** `IGNORE_WATERLOGGING` means the piece's own stored waterlogging wins, so any waterlogged block a cut picks up is a bug in the piece, not in the water - and it will never be fixed by fixing the water. **The rest of them are done too** - 566 more blocks cleared out of nine pieces: `elven_library.nbt` 378, `boss_castle.nbt` 64, `elven_house_2.nbt` 49, `elven_house_1.nbt` 40, `orc_farm.nbt` 14, `ttmhouse_hobbit_house_2.nbt` 10, `old_man_willow.nbt` 9, `ttmruin_large_2.nbt` 1 and `barachans_camp.nbt` 1, with 33 kept because a face of them is water - `old_man_willow` 12, `gundabad` 9, `hobbiton_3_0_5` 4, `hobbiton_4_0_8` 3, `hobbiton_3_0_7` 2, `ch2_spiral` 2, `hobbiton_4_0_7` 1 - so six of the fifteen had nothing to clear at all. Block and water counts are unchanged and no waterlogged block is left that is not in water. `ttmhouse_hobbit_house_4.nbt` still carries 10 and is left alone: this session is not to touch that file. These are laid by world generation and by their own towns, so the dry blocks reach a world through new chunks, and a Shire or Bree town already standing keeps the wet ones until its own town is raised again.

**The unreadable state values are rewritten.** `NbtUtils: Unable to read property` fires while a piece's palette is read into the world, and the property is dropped and the block takes its default - so a door's upper half was placed as a lower half, every wall as an unconnected post, every ceiling button as a floor button. 598 cells in 26 pieces: doors `half=bottom|top` -> `lower|upper` (38, six Michel Delving pieces); wall sides `true|false` -> `low|none` (541, Bucklebury's 20 tiles), with `tall` written only where a solid block stands directly over the wall - which is `WallBlock.makeWallState`'s own rule (`isCovered(aboveShape, testShape)`), not a preference, so a blanket `tall` would have raised every boundary wall's arms to meet nothing and a blanket `low` would have left covered stretches short - giving `none` 1,256, `low` 831, `tall` 77; and `stone_button facing=down` -> `face=ceiling` + `facing=north` (19, town hall and trading hall), the old format having carried no horizontal direction for a ceiling button. **Checked:** 0 unreadable values left on a re-read, the same 953,200 blocks in the same places (three files compared against `HEAD`), doors 30 `lower` / 30 `upper`, water untouched at 3,751 cells, `compileJava` 0. **A world sees this when the town is laid again:** Michel Delving is on pass 7 and not yet raised at it, so its next raise lays the fixed pieces; a Bucklebury already dressed keeps its own until `DRESS_VERSION` is bumped or the town is dressed again, and that was left alone because re-dressing a standing town is a bigger act than the owner asked for.

**The double sign post arm's missing models were its state space, not its blockstate.** The startup warnings were `sign_post_arm_double` variants for `level` 1 and 3, and `SignPostDoubleArmBlock` says what those are: `shape()` puts the pair's underside at `level * 4` and the pair is eight pixels, so step 1 is boards from 4 to 12 and step 3 from 12 to 20, out through the cell's ceiling - heights the class itself said never occur (`LOWER = 0`, `UPPER = 2`, "level is 0 or 2 and never anything else"), that placement never writes and that `/signposts` never writes. Reusing the two drawn models there would have put boards at the wrong heights; drawing 4-12 and 12-20 would have drawn arms no post can stand. So the block declares `facing` and `upper=false|true` - the eight states it can be in, over the two models already there - and stops inheriting the single board's four-step `level`. `SignPostArmBlock` registers its default through an overridable `initialState()` (the subclass builds its definition before the parent's constructor body, so the parent could not set `level` for it) and offers `step(BlockState)`, answered 0 or 2 by the double, so the renderer still measures its lettering from the boards' underside. `compileJava` 0. **Not run in a client**, so the quiet is reasoned from the definition and the blockstate; and a world already holding a `level` 0/2 arm now reads no `level`, falls back to south on the lower half, and wants placing again - no piece out of the 1,437 carries one.

**The byre's plot and the trading hall's court were pits because each piece came off a slope, and a flat town cannot seat a slope.** `byre.nbt`'s garden is a terraced bank falling ten courses to its pond with the byre on a platform at 12 and the box's rim at 2-6; `trading_hall.nbt` has a stone-brick stair and fence rails running from its floor at 6 down to a landing at 0, a lane that stood six courses lower where it was cut. The plan seats every piece by its doors on flat ground and buries the own-ground below its floor - `floor` 13 for the byre and 6 for the hall - so each pit's walls were the town's lawn, and no ground work outside the box can fix what is inside it. **The judgement:** seat lower and the doors go under the lane; trim the byre's box to its building and the pond, the box and every plot check go with the garden; so the ground comes up to `floor` - 1, which is 12 and 5, the town's 102. **How it comes up matters more than that it does.** Filling the byre's plot flat - the first attempt - buried the garden, which is most of what the piece is: its path, terraces, hedges, gates, trees and pond. So the byre is *carried* up: each column's own stack is lifted by exactly what its ground rises (10,715 blocks, 14,402 of earth beneath them), which keeps every thing on the ground at its own height above it, so the garden's plan survives on a flat lawn at the town's grade. The hall has no garden - its sunken stair is the thing being taken out - so it is filled flat, 69 blocks of bricks and dirt. **Checked:** no building block moved or was lost (468 byre columns above 12: 428 identical, 40 gaining only garden blocks above them), all 1,482 garden columns at 12 with no empty cell under the grade, water the same 172 cells in the same 118 columns and depths at surface 12, corners at 12, palettes rebuilt from use with none dead, and a second run a no-op. **A world sees it when the town is laid again:** `PLAN_VERSION` is 9.

**The byre and the trading hall are the files they were cut as again, their broken states repaired, and both are seated by their own lowest block.** The two levelling passes were the wrong shape of answer: `micheldelving/byre.nbt` is a byre on a platform at 12 with a terraced garden falling ten courses to its pond, and `micheldelving/trading_hall.nbt` is a hall floored at 6 with a stone-brick stair and fence rails running down to a landing at 0 - both cut off the slope they stood on, with their own earth under them. The plan seats a piece by the block under its doors, so a piece carrying a bank under that course is buried to the doors, and the town's lawn becomes the walls of the pit; filling the byre flat buried the garden, and carrying the garden up with the ground moved the piece instead of where it stands. **The rule now:** a row marked `sit="bottom"` is seated by its own lowest course - `stands_on` reads `min(cells)` for it - so the piece stands whole on the ground. The plan is `byre 4 -2 -102 0` and `trading_hall 60 -2 -57 0`, and the rest of the town is unchanged. **The files are `30529b54`'s** (14,889 and 2,437 blocks, every block the levelling added gone) **with only their broken states repaired:** the byre's door halves carried different facings and are one door now (`facing=south hinge=left half=lower|upper`), the hall's buttons are `face=ceiling facing=north` and its doors `facing=north` with their halves paired. `tools/doors.py` wrote `half=bottom|top`, which a door cannot read, and now writes `lower|upper` - worth knowing before it is run over a converted piece. **Checked:** 0 unreadable values in either file, 0 blocks to dry, 55 templates and 317 boxes with no overlap and all checks clear, `PLAN_VERSION` 10 so a town an earlier pass laid is laid again. **Not seen in a world:** the pieces are files and the placement is arithmetic.

**Both towns get the two burrows the owner drew, and Michel Delving's holes are the plan made for it.** The file added as `ttmhouse_hobbit_5.nbt` is `ttmhouse_hobbit_house_5.nbt` now - a plan's template is named after the plan, and `houseSource` writes `ttmhouse_hobbit_house_5` from a plan called `house_5`, as it has written `_2`, `_3` and `_4` all along. **The village:** the hobbit pool holds five plans at weight 6 each (plus the farm at 1). `house_5` is 15 by 10 by 16 and its way in is on its own south edge: an arched opening at x 7, z 13..14 behind a fence gate at z 15, with the garden walled in front of it - so its entrance coordinate is (7,0,15), the gate's own floor, and the porch lands one row beyond it. `house_4` is 26 by 16 by 32, a walled compound: a gated path (oak fence gate at 14,6,28), the house behind it with its door at 14,6,19, two beds, 20 chests and 91 barrels, and six rows of stone and earth under its floor because it was cut out of a hillside. **That bank is the one thing the village cannot take:** `JigsawPlacement` refuses a piece whose doorway sits more than four rows above its own bottom (`requireShallowFooting` has measured five refused and four joined), so `House` carries a `cut` - rows of its own ground the village copy gives up - and `prepareHouse` takes them off the copy only, renumbering its blocks and moving its entities down. The copy is 26 by 14 by 33 with its garden at row 4; the file is untouched for the town, which buries those rows anyway. The plan also arrived with no `entities` list, which datagen writes into (the porch and the resident), so prepareHouse makes sure a copy has the three lists a template is made of before it edits them. **The town:** the new `tools/hobbit_holes.py` writes the Delving's burrows from the two plans. `hole_a`, `hole_b` and `hole_c` are `house_5` in three timbers - lebethron over dark oak, oak over spruce, dark oak over oak - with 386 blocks a copy renamed to the same shape in the copy's wood (planks, stairs, slabs, trapdoors, fences, gates, doors, stripped logs), the mod's own woods spelled shape-first and everything else left exactly as drawn; the leaves stay as they are because they are the garden's planting rather than its joinery. `burrow` is `house_4` copied whole, and every copy is put through `tools/dry_pieces.py` on the way out - the compound carried 10 cut-away waterlogged blocks and the town lays with `IGNORE_WATERLOGGING`, so wet would arrive wet. The 20 hole instances along the Cross and the low lane are the new 15 by 10 by 16 burrows, and the compound of 26 by 32 stands on the south lane at 88, 25, 26 wide by 32 deep, its garden gate on the lane and the mill across it; its own two doors open inside its walls, so it joins the byre and the Town Hole in the table's list of pieces whose way in is an opening rather than a door. **A tooling fault found on the way:** `tools/michel_survey.py` rebuilt every row it surveyed without the `sit` flag, so the byre and the trading hall were written at the course under their doors again (90 and 97) and the survey failed its own check - it carries `sit` now, and both read 102 as `michel_plots.py` has them. **Checked:** datagen exit 0; the two new copies read back with their entrance markers on the front edge (house_4 14,4,32; house_5 7,1,16) and their resident connectors on floor blocks inside; the plot table 56 templates, 317 boxes, 0 overlaps, 92 doors walked, all clear; the survey all clear; `compileJava` exit 0; `PLAN_VERSION` 11. **Not seen in a world:** no village has generated and no town has been raised since.

**A hobbit town and a village stock every chest they build from three tables, by the room the chest stands in.** The town's 166 chests in 22 pieces were all placed empty: a chest cut out of a saved world carries no loot table at all, so the game fills nothing and the piece arrives with its lids shut on nothing. Three tables are what a household actually keeps - a larder of crocks and jars, stores of cloth, iron, coal and the one tool that works each, and the keeping chest of pipe, weed, flint, coppers and a record - and no quest item is in any of them, because a letter, a scroll, a key fragment or a sigil has no use in a house. A burrow's three rooms are in one plan, so its chests are chosen by the course they stand on: stores below the door's course, larder on it, keeping above it. That gives house 4's copy 3 stores, 9 larder and 7 keeping and house 5's 2 larder and 1 keeping, and the baker's house keeps its baker's pantry. The village's copies are stocked by `chestLoot` in `TolkienVillageTemplateProvider` as datagen writes them; the town's by `tools/michel_loot.py`, which touches only `minecraft:chest` (a barrel is the household's own storage and an ender chest is nobody's) and keeps the per-piece choice in one map - 59 larder, 68 stores, 39 keeping. A second run writes nothing, and `tools/hobbit_holes.py` calls it after rewriting a burrow, because a rebuilt piece is an empty piece again. All 22 pieces keep their palettes and blocks exactly as they were, so the plan and the plot table did not move. **Not seen in a world:** no chest has been opened and no loot has been seen roll; the weights are arithmetic and nothing else. The two doc entries the last pass left damaged were repaired here as well - the changelog's previous entry had lost its opening marker and next-up carried the five-holes paragraph twice.

**A burrow now holds the household its rooms say it holds, the town's burrows are planted differently, and the Small Medieval Village is a piece of the mod.** One connector per plan meant a 26 by 32 compound with a cellar, a larder and a front room housed one hobbit, and the five plans held five people between them. `House` takes `extraResidents` - each one a solid floor block with room to stand above it, the same rule as `residentFloor`, and the connector restores the floor after the game places the villager - and the five plans now name eleven more cells between them: the old house's two ends, the baker's counter and oven, three in the largest plan, the compound's front room and hall, and one more in the small burrow. That is fifteen hobbits where there were five. The cells were read off the prepared copies rather than guessed: air at the cell and above it, a solid block under it, three or four open sides, and the floor block itself named in the record. The compound's ten cut-away waterlogged blocks are dried in `ttmhouse_hobbit_house_4.nbt` now, so both the town's copy and the village's are dry without a pass of their own. `tools/hobbit_holes.py` gained `GARDENS`: the three timber copies are planted differently too - allium and cornflower over lebethron, the plan's own poppies and daisies over oak, four tulips over dark oak - and only the flowers move, since the lawn, the hedges and the fence are the garden's own. The new save's Small Medieval Village is cut by `tools/medieval_village.py` into `structure/small_medieval_village.nbt`: the four ammolite markers are its corners and its ground course, so the piece is everything above that course inside them, 143 by 19 by 104, 35,105 blocks of 100 kinds, no air, the markers taken out and replaced with the grass they were set in, the garden pond kept as the piece's own water. It is in no plan: a site row and the course it is to stand on are all it is waiting for. **Not seen in a world:** no village has generated with the new sockets, the new gardens have not been walked, and the medieval village has not been placed.

**Four Michel Delving pieces are seated by what the world showed: the mill up four, the trading hall and the well down one, the chandler turned and down one.** The plan seated every piece by its own doors' course, and that is right for a template drawn on its own ground; it is wrong for one cut with four courses of its bank still under it, which is what the mill is - it stood four deep in the town's lawn - and it says nothing about a piece cut out of a slope and seated by its own lowest block, which is why the trading hall still sat a course proud of the north lane. Rows take a `lift` now: positive raises the piece off the surveyed ground, negative sinks it, and the seating rule is left alone. The well's yard was a course over the paving it opens off, so it sinks too; and the chandler's, the one piece of the eight with no door block to read a front from, was facing the wrong way on its plot, so it is turned about and set down one. The table still walks every door and overlaps nothing, and `PLAN_VERSION` is 12.

**The earthworks take a list of falls rather than one piece's hill, so the new burrow's three flat sides are draped the way the mayor's is.** A cut-away build is a box of earth with a house in it: the town's ring settles ground twelve columns out from the site, which never reaches a piece's own faces, and cutting a box's rim inside itself only chamfers a prism - which is what the fifth pass did to the Town Hole before the sixth built its fall outside the box. That fall was written round `town_hole` and its three reaches. It is a `Fall` now - a piece and the reach each of its four sides gets - with two rows: the mayor's hill at north 7, east 17, south 30 and west 0, and the new burrow at north 10, east 8, west 8 and south 0. The two are not alike and the rows say why: the Town Hole's west face is the burrow lane's cut and has a door in it, and the burrow's south side is the garden gate the south lane meets it at, so both are left alone while the other three rise to the box's crown and ease to the country's ground. The crown is the same `Shape.foot()` the hill reads - the highest cell of the nearest box column with the trees left out - so the bank climbs to the compound's own mound rather than to whatever grew over it, and the line is settled both ways so ground already grown is cut back down. The bands run over both pieces through one offset, so a pass that stops midway resumes on the column it stopped at and not at the hill's first. `PLAN_VERSION` is 13. **Not seen in a world:** the burrow's bank is arithmetic until a town is raised or draped at thirteen - whether sixteen courses of its box read as a hillside over an eight-column fall, and whether the bank's east fall crowds the mill's plot, are the owner's look.

**The open work is one list at the top of `next-up.md` now, and four notes that had drifted from it are corrected.** The log in that file is history, newest first, and it had reached the length where a session could not tell a live ask from a spent one: the same file named the town in three worlds, gave four different pass versions as current, and every older `What to do` line named a save. Reading the saves settles it - `run/saves` holds one world with a Michel Delving note, `World Gen - Michael Delving`, and that note reads `tolkienmobs:arda -40 104 -2740 435-8705ef8c 11`: the plan's own 435 pieces at pass 11, against a pass of 13, so the town that stands predates both the `lift` rows and the drape and one `raise` lays it again. The `Still open` section is grouped by what it needs - commands that are waiting, looks that are the owner's, work not started, and the open items elsewhere in the pack - and the section, not the log, is the current status. **Four notes were wrong and are fixed:** the paragraph that added `lift` still said the burrow's three flat sides wanted draping, which the next commit did, and called the pass 12; `VILLAGES.md` offered `./gradlew runGameTestServer -PgameTestNamespaces=tolkienmobs_villages` and claimed it covered five styles, biome filtering, seeded layouts and full placement when `src/` holds no `@GameTest` or `GameTestHolder` source at all - the namespace is registered in `build.gradle`, the task exits clean, and it measures nothing; `docs/commands.md` opened "Every command the pack registers. All fifteen roots" when nineteen register, the four missing ones being the towns' own (`/hobbiton`, `/bucklebury`, `/bree`, `/micheldelving`), which are in its table now; and `docs/michel-delving-ground.md`, whose per-plot heights were read against a 61-house plan, says at its head that it is a snapshot of that plan and points at `docs/michel-delving-plots.md` for the current rows. **Not checked in a world:** this is a reading of the files and the one save, not of a town; which of the listed looks have been settled since they were written is the owner's word alone.

**The stairs and the trapdoors are set aside as maintenance, by the owner's word on 1 December 2026.** Both were
listed as not started and both want the same thing - a piece at a time, with the owner's eye on what the rule cannot
read - and against what else is open that is a lot of tedious work for a small part of the town, so they move to a
deferred group at the top of `next-up.md` rather than being dropped. The mill's 199 turned stairs stay written; its
cap look now decides the mill alone, not whether the other eight pieces are turned. The stair rule's corner shape went
into that group with them, since a second pass over corners is the same work, and its `Elsewhere in the pack` line is
gone so the item is written once. No stair and no trapdoor was touched.

**Michel Delving stands its own people now, and they are counted before they are stood.** All 56 of the town's pieces
were read and not one carries an entity, so every raise so far has left the town empty - and the reason the villages'
households were never copied into it is that a template's entities are laid down again with the template, so a town
raised twice would have had two of everyone. The answer is a roll rather than entities in a piece: a build keeps the
household its rooms are drawn for, which is the village's own count where the plan is shared (`house_5`'s burrow two,
the walled `house_4` three) and a number for the town's own pieces - one in the smial, two in the cottage, two in each
of the thirteen Men's cottages, one each in the smithy and the bakery, two at the inn, and nobody in the halls, the
works, the fields or the street furniture. That is forty-six hobbits and thirty Men. The spots are not a table: the
rule reads the build's own floors out of the world - a full block under the feet, two courses of air over it, a ceiling
within four courses so a roof is not a room, two open sides so a closet is not one, and no hedge top - at the course
its doors stand on first, and spreads a household three apart. **The count:** every body carries
`tolkienmobs:micheldelving_folk` and a tag naming its build by name and corner rather than by index, since the plan is
rewritten often and an index would hand a build's people to its neighbour; the count is made over that build's ground
widened by the twenty-four blocks its people wander in, so a hobbit who has stepped out of his room is still counted,
and only the shortfall is stood. A sweep before the first build takes up any tagged body whose build the plan no
longer has. The folk are the pass's last stage, after the earthworks and before the note, so a pass cut off in the
middle of it begins that stage again and still stands nobody twice. `PLAN_VERSION` is 14. **Not seen in a world:** no
body has been stood; the counts, the floors and the tags are compiled only, and the look that matters is whether 76
people read as the Shire's chief town.

**The pack's three bigger slab-canopy stalls are in the town now.** They were the ones left out when the ten small
pieces were cropped, and the reason was their timber: each awning is a stepped run of slabs, and the pack built them in
mangrove, crimson, jungle and acacia with a prismarine counter and coloured candles on the candle stall. All three are
cropped to their own base course - the flower and candle stalls stood on a five-course cyan terracotta plinth, which is
dropped with the board, so their lowest block is their own base and not the board's - and the timbers become spruce and
dark oak in the same shape, the prismarine
`stone_brick_slab` (the town's own stone, as the polished diorite and granite of the other pieces already became), the
coloured candles the plain candle the lamp post carries, and the nether shelf's crimson fungus a red mushroom. The
brewing stands, lanterns, decorated pots and potted plants are kept: they are furniture, not a material the town lacks.
**Orientation is the whole of placing them:** the awning's high side is the counter and it falls away toward the piece's
own +x (the brewer's, built on the diagonal, toward its south-east), so the flower and candle stalls are turned rot 90 on
the north green either side of the Cross, awnings to the square, and the brewer's rot 180 on the south-east green, its
counter to the square's corner. The plan is 438 pieces and the table 59 templates, 320 solid boxes, no overlap, 92 doors
walked, all clear. **One thing regenerated with it:** `docs/michel-delving-ground.md` was written again by
`michel_survey.py --write`, so its head no longer carries the snapshot warning added two passes ago - the doc now matches
the table, and its chandler row reads rot 180, which is what the plan has said since the lift pass. **Not seen in a
world:** nothing raised; the stalls are files and rows, and the look that matters is whether an awning turned to the
square reads as a market.

**Bucklebury's street is settled: it generates.** It has been watched working on several fresh towns, so the hold
in `Roads.waits` - a road that names a build waits for that build, and this one names `bucklebury` - is doing its job
and needs no change; the road's own coarse dirt and its 51 stations from 1477, -3271 are confirmed in world. The ford at
1,321, -1,762 is the one road still waiting a look.
**The Michel street pieces, by contrast, are still numbers:** the three the town drew itself (trough, woodpile, notice
board), the thirteen pack templates and the 89 lamps, benches and signposts stand in the plan and in no world - the
save's note says pass 11 against `PLAN_VERSION` 14 - so `/micheldelving raise` in `Michael Delving - 4` is what puts
them down, and the owner's look is the trough's rim (its basin stands 1/8 under the rim), the pack lamp post's nine
courses against the town's own four, and the three new stalls' awnings. **One thing found while asking that question:**
`notice.nbt` carries three `oak_wall_sign`s and no block entity on any of them, and nothing in the mod writes sign text,
so the board reads blank; it is in `docs/next-up.md` as an open item, and `docs/michel-street-pieces.png` still draws
the pieces' first versions without their paving courses.

**Michel Delving raises itself now, so none of the four towns needs a command to exist.** The class said it was
command-only on purpose - a town half buried is worse than no town - but that argument died when the pass became
resumable: `_raise.txt` keeps the built ground's place and the note is only written at the end, so a raise cut off at
start resumes instead of standing half in the country. The shape is Bucklebury's exactly: `onServerStarted` plans the
pass and lays nothing, `onServerTick` holds it until 200 ticks have passed and a player is within 192 blocks of the
site's box - the site is 384 by 320, so the box and not the pin - and then it runs at 5 ms a tick. `/micheldelving
raise` and `/micheldelving drape` set `found` and start at once, so the commands are unchanged in meaning. **So the
old instruction to run `/micheldelving raise` by hand is gone:** the owner's `World Gen - Michael Delving` reads pass
11 against the plan's 14, so it is not standing, and walking near it raises it - through 438 pieces, the clear, the
tree sweep, the ring, both falls and its own folk. **Verified in the files, not in a world:** `compileJava` 0, and the
built resources hold the plan and all 59 templates it names with `MichelDelving.class` beside them. **Not seen in a
world:** no client ran, so the first walk is the owner's, and whether the town comes up in one go at 5 ms a tick is
what that walk will say.

**A queued raise now gives way to `/micheldelving drape`.** Self-raising made the drape refuse at every start, since
the world queues the raise before the first tick and the command read that queue as work in hand - the wording said
`already being worked` about a pass that had laid nothing. `Standing.began` is set when the pass takes its first step
(and at once for a resume past the ground stage, which has pieces down), and `drapeNow` drops a raise that has not
begun rather than refusing; one that has begun is still refused. That is Bucklebury's rule verbatim. So the sequence
the docs describe for a town laid by an older pass - drape it at a start, then raise when the pieces are wanted -
works again. **Not seen in a world:** compiled only.

**The build is on Gradle 9.9.3 now, and `compileJava` is green on it.** Only the wrapper's `distributionUrl`
changed: the 9.9.1 and 9.9.3 wrapper scripts and jars are the same bytes, and the jar's sha256
(`621008af...73cdaf8`) is the one Gradle publishes for 9.9.3. `./gradlew wrapper --gradle-version 9.9.3` was run
twice so the second pass ran under the new distribution, which is what rewrites the jar when it does change - worth
remembering for the next bump, since one pass only rewrites the properties. `compileJava -x
createMinecraftArtifacts --no-build-cache` exits 0 on 9.9.3 with the moddev plugin 2.0.148 and the same twelve JEI
deprecation warnings; `createMinecraftArtifacts` is still the one thing that cannot run on this machine.

**The notice board says something now.** Its three `oak_wall_sign`s had no block entity, so the board stood as
three blank pages - and nothing in the mod writes sign text, so only the template could fix it. `tools/michel_builds.py`
keeps the lines in `SIGNS` (by the cell each sign hangs in) and writes them through `write_tile`'s `nbt` map; the
shape of the compound was read out of the game's own sources rather than remembered: `SignBlockEntity.saveAdditional`
stores `front_text` and `back_text` from `SignText`'s codec - four `messages`, `color`, `has_glowing_text` - plus
`is_waxed`, and a message is a bare string, because `ComponentSerialization.CODEC` reads `Codec.STRING` as literal
text before it tries a full component. The NBT list's element type is **8** (string), not 9: `grab_build.write_tile`
writes the element type it is handed, so a list of four strings is `NbtList(8, ...)`. The piece was written again and
read back, and the plan regenerated byte-identically - no row moved, so nothing else needed doing. The town hall's 32
signs and the market's one are still blank and are in `docs/next-up.md`; the same map is all they need.

**`docs/michel-street-pieces.png` is generated now, from the three templates themselves.** The old picture was drawn
once by hand and went stale: it showed the woodpile without its cobblestone, the notice board without its stone foot,
and 20 and 28 blocks where the files hold 32 and 33. `tools/michel_street_pieces.py` reads the three `.nbt` files and
draws them - isometric, one block to a cell, drawn at twice the size and reduced so the edges are clean - with
fences and walls as posts, slabs as half a course, stairs as a step, water a little under the trough's rim, and a
wall sign as a plate on the near face of its cell (the first version hung the plates a course in front of the board,
which read as paper floating in the air). Re-run it after any change to those three pieces; it prints the size and
block count it drew, which is the same pair the card prints.

**Michel Delving is done: the byre and the chandler are a course lower, and the owner has called the town finished.**
He walked the raised town on 1 December 2026 - it stands at pass 14, `cuts/micheldelving/_stands.txt` reading
`tolkienmobs:arda -40 104 -2740 438-3206cc03 14` - and his answer was two blocks: the byre and the chandler each stood
a course proud of the lane they open onto. Both are `lift` rows in `tools/michel_plots.py`, which is the knob for a
piece that stands wrong while its template is right and says nothing about its floor course: the byre's goes from
nought to -1 (it stands whole on its own terraced garden, so its garden sinks with it) and the chandler's from -1 to -2
(after the turn twelve gave it, which is the only reason a piece with no door block had a course to give at all). The
plan was regenerated from the table, not edited: **two rows moved** - `byre 4 -3 -102 0` and `chandler 44 -2 -126 180`
- and the other 436 are byte-identical; **59 templates in the table and in the folder, 320 solid boxes, 0 overlapping
pairs, 92 doors walked, all clear**; `michel_survey.py --write` prints the same survey it did before (320 instances,
118 road tiles, all clear) and `tools/michel_grounds.json` is unchanged, because the ground doc records the drawing's
own seat and the lift is applied on top of it. `PLAN_VERSION` is **15**. `compileJava -x createMinecraftArtifacts`
exits 0. **What is left:** walk into `World Gen - Michael Delving` - the note is older than this pass in version and in
fingerprint - and the 438 pieces lay again with the two a course down; then the town wants no more looking. The stairs
and the trapdoors are still deferred to maintenance, by his word of the same day, and the town hall's blank signs and
the market's are still in `docs/next-up.md`. **Not seen in a world:** the two rows are the table's only.

**A pinned build arms itself from the middle of its footprint now.** The reach that raises a site was measured from
`site.centre()`, and `Sites.survey` wrote the pin in as that centre - a pin being the corner a build is laid from,
not its middle - so Weathertop, 121 across, armed itself only inside a 64-block circle round its north-west corner
while its middle stood 85 blocks away: the owner walked up to it on 1 December 2026 and it never rose, with nothing in
the log, because the reach test is a silent `continue`. `Sites.centreAt` reads a pin as the middle of the footprint it
opens onto (the north-west corner, or the front's south-west for a piece laid back from the builder's face), `survey`
stores that, and the three pin comparisons - `plan`, `scenery`, and `tick`'s re-seat, which used to write the pin in as
the centre - all read it, so a record already holding the pin is re-seated once on its next approach. Every other
`centre()` reader already assumes a middle (`road`, `dress`, `standingBlocks`, `raisedAt`, `locate`, the campaign's
keeper reaches, the waypoints), which is what `ArdaSurvey` answers and what `Sites.laid` writes. `build` still lays a
pinned build from the pin. `World Gen - Michael Delving` still holds weathertop's old record and the floating
`/tmplace` copy the owner laid at his feet was cut back out of that world the same day with `tools/chunk_trim.py` -
105 chunks over x 199-207 by z -188..-180, backed up under `run/chunk-trim-backup/20261201-081802` - so the world is
clean and waiting for the walk. **Not seen in a world:** compiled only.

**The road from Michel Delving to the river at the last bridge is walked and good, and the towns on it close with
it.** The owner walked it on 1 December 2026 - out of Michel Delving's east gate, along the Hobbiton road, through the
village and down the arms `Roads.NETWORK` holds to Bucklebury's west edge, where the stone span crosses - and reported
no issues identified anywhere on the path. The world he walked is `World Gen - Michael Delving`, and its notes are the
proof of what stood on it: `cuts/micheldelving/_stands.txt` reads `tolkienmobs:arda -40 104 -2740 438-911995e 15`, so
the pass-15 town with the byre and the chandler a course down is the one he saw, and `cuts/hobbiton`, `cuts/bucklebury`
and `cuts/bree` all hold their own notes, so the three towns the road runs through were up. **The two checks that were
still standing on that path are closed:** Brandy Hall's water - the one-cell staircase climbing sixteen courses in two
places with 133 open faces against the template's own air, carried into the cut and feared to run into the hall's
garden - reads fine in the hall as Bucklebury lays it, so neither a channel of the hall's own stone nor taking the
water out is owed; and Michel Delving's blank boards, the town hall's 32 signs and the market's one, close with the
town by his word rather than by a look at them, the map in `tools/michel_builds.py` still being what would write them
if they are ever wanted. **Still owed on this road: nothing but the stairs and the trapdoors** he deferred to
maintenance the same day. **Not on this walk, so still open:** Bree beyond the river (its twenty folk, Barliman's
block at 132 and the face on the human model), the ford at 1,321, -1,762 on the Greenway road, Weathertop unraised,
and the village plans and the Small Medieval Village. Only `docs/next-up.md`, `CHANGELOG.md` and this file changed -
no code, nothing compiled, nothing seen that is not the owner's own report.

**The Last Bridge's stretch is written down from the owner's own laying, not from a walk of it.** He laid a road
on 1 December 2026 from a pin at 5029, -2803 west across the Mitheithel to 4956, -2803, which is one block beside
the block `planned_3241_-2754_4955_-2803` ends on, and `Roads.NETWORK` now holds it as
`planned_5029_-2803_4956_-2803` - `Kind.WILD`, three wide, `lastbridge` written against it. **The word is the whole
reason the line is more than two ends:** `Roads.BRIDGES` still names no block on the water for the Last Bridge, so a
span is that bridge only by the two pieces its own plan was written with, and a leg planned from this table without
the word would stand the standard oak bridge over the river in a world that has no note of his. In `World Gen -
Michael Delving`, the save he laid it in, the plan store keeps all seven sections - four dry at 65, 40, 113 and 48
stations and `_bridge_1` to `_bridge_3`, every span with `last_end` and `last_middle` and a deck at 116 - so that
world keeps the line the plan found and a fresh one plans the same leg from these two ends. **Not seen:** he laid
the ground and reported nothing of a look along it, and nobody has walked the stretch since; this change is the
record of his laying. Changed: `Roads.java`, `CHANGELOG.md`, `docs/next-up.md`, this file.

**A road in the table can be planned straight, and the Last Bridge's stretch is the first one that is.** The owner
asked on 1 December 2026 why the leg he had just laid looped instead of running across the river, and the plan's own
price is the answer: the walk reads the country a lane at a time - sixteen blocks - and charges 1.5 for a lane of
sidling against 16 for a step of travel, so any line inside its 192-block corridor that keeps a turn or two is
cheaper than the straight one; water is priced per lane and per block of depth (220 and up), so leaving the line to
cross where it read shallow and coming back over the same channel was worth doing. What that made of the Mitheithel
leg is on disk in `World Gen - Michael Delving`: 333 stations for a 74-block leg, four dry sections at 65, 40, 113
and 48 stations, three spans, a line that reaches seventy blocks north of the pin, and the `doubled` guard firing
uselessly - its second walk only forbids a lane change on the line it already found. **The fix is an option rather
than a better walk:** `Roads.Named` takes a `straight` flag, `RoadPlan.of` takes it too, and a leg with it set is
cut from `straightLine` - the line between the two ends sampled a block at a time, a corner written as its two steps
so no column is left out of the water reading - by the same `sections` a searched line gets. So the water on the
line is the span it meets, the dry stretches either side bend through their own marks, and the second walks (banks
priced, crossing held) are skipped, because the line is what was asked for; a refusal is the line's own and names
the stretch and its width. The Last Bridge leg is the one entry with the flag: 74 blocks, and a channel 55 columns
wide at the drawing - about 37 once the map's own bank cut is taken off - against the 96 a span bridges. **Not seen
in a world:** `compileJava -x createMinecraftArtifacts` exits 0 and nothing else was run. That world keeps the
search's seven sections until the road is forgotten at any block of it and planned again, which is the owner's to
do. Changed: `Roads.java`, `RoadPlan.java`, `CHANGELOG.md`, `docs/next-up.md`, this file.

**The ford is an eroded shoal now: one course under the water, terraced down to the river's bed, and layered like a
deposit.** The owner brought two cutaways of a natural ford on 1 December 2026 and asked for a crossing made from
them - a walkable shelf one block under the surface, ledges stepping down to the bed, exposed boulders, sediment
fanning downstream, and an edge that looks eroded rather than cut - with the two hard requirements that it must work
across the drawn rivers and must reach their beds. `Ford` already raised the bed rather than laying a road on it, so
the shape changed rather than the mechanism: `DEPTH` is 1 now, so the walk stands one course under the surface;
`WIDTH` 7 is the walk before its edge wanders, the edge being a smooth noise at 14 blocks so the path is a ragged
ribbon of five to nine blocks with no gap along the crossing; past it the shoal steps down `TERRACE` 2 courses every
2 blocks over `SHOULDER` 12, each lip wandering a block, until it is the river's own bed - five terraces in a channel
ten deep, two in a channel four deep. A terrace's lip is broken into waterlogged stairs turned so the step faces down
and out, or a bottom slab, wherever the column beyond stands lower; the deposit is layered by depth under the shoal's
own top (gravel/cobble/mossy, then cobble/mossy/andesite, then andesite/cobble/stone, then tuff/andesite/stone) with
cobble in ribbons across the walk; and a one-course fan of sand, gravel and clay spreads over the shoulder the water
runs shallowest over, thinning to nothing six blocks past it. Nothing is cut, nothing reaches the surface, and every
block is chosen from its own coordinates, so the same world always lays the same shoal. The footprint is read in two
passes - the first works out each column's crown, the second lays it - because a lip is only a lip where its neighbour
stands lower. **Not seen in a world:** `compileJava -x createMinecraftArtifacts` exits 0 and nothing else was run; no
block of the shoal has been laid. `/tmford raise ford_1321_-1762` is the crossing to lay, `/tmford here [width]
[depth]` lays one anywhere. Changed: `faction/Ford.java`, `CHANGELOG.md`, `docs/next-up.md`, this file.

**A ford is read before a world is loaded now, and its shape is one class both hands read.** The owner asked on
1 December 2026 to see the terraces of the crossing at 1,321, -1,762 without raising them, the way `RoadProbe`
plans a leg. The shoal was arithmetic inside `Ford` fed by a `ServerLevel`, which a probe cannot have, so it moved to
`FordShape`: the crown of every column, the terraces and their wandering lips, the layered deposit and the sediment
fan, read through a two-method `Ground` - the water's level in a column and the bed under it - and answered as a
`Stone` rather than a block. That last part is not a style choice: `Bootstrap.bootStrap` throws in NeoForge's patched
`SharedConstants` outside the loader, so a probe that named a `BlockState` could not run at all, and the deposit's
name is what it prints. `Ford` wraps the level into a `Ground` and lays what the shape says. **The probe:**
`tools/sampleprobe/com/greatorator/tolkienmobs/faction/FordProbe.java`, task `ardaFord` registered in
`tools/sampleprobe.gradle` beside `ardaSample` and `ardaRoad`; `x z [z|x] [width] [depth]`. It reads wetness as
`ArdaMap.sample().river()` and not as `water()`, because every column of the map carries a level - the sea's on dry
land - so the level alone calls the whole Shire wet. **Its reading at the table's crossing:** water 70, 41 columns
from z -1782 to -1742 (the save's own 41), bed 59 to 60 under the middle, crown 69, fan on the +x side; 1,042
columns, 5,149 blocks, 196 of them the fan; the walk 1 course under on 337 columns and terraces at 3, 5, 7 and 9 on
152, 135, 113 and 109; cobble 1,453, andesite 1,238, stone 822, mossy 604, tuff 423, gravel 219, sand 119, stairs
201, slabs 54, clay 16. **Not seen in a world:** compiled and probed only - nothing has been laid, and the probe
reads the drawing unwarped, so a world's grading can move a bed a course or two. Changed: `faction/FordShape.java`
(new), `faction/Ford.java`, `tools/sampleprobe/.../FordProbe.java` (new), `tools/sampleprobe.gradle`, `CHANGELOG.md`,
`docs/next-up.md`, this file.

**Every world raises its written fords at its first start, and remembers which ones it has given.** The crossing at
1,321, -1,762 sat in `Ford.SITES` and was laid only by `/tmford raise`, so a fresh world had no ford in it - which is
not what a table called "the fords every world is owed" is for. `Ford.onServerStarted` now takes
`TolkienDimensions.ARDA` from the server and raises each `Site` the world is not already written down as having,
logging blocks, columns and the water it crossed; the names go into `fords.txt` at the root of the world's own folder,
read at start and rewritten when it grows. **Why a file and not just an idempotent raise:** the shoal only ever raises
the bed, and `bedAt` reads whatever is solid under the water - so on a second pass the walk's own crown is the
"bed", the walk lays nothing (its top and bed are the same block) and the fan, whose course is the bed plus one, gains
a course. Five restarts would leave a shelf of five. The marker is about the world rather than the code, so a new
entry in the table is still raised in a world that has been started before. `/tmford raise` still lays by hand and now
warns in chat when the world already has that ford. **Not seen in a world:** compiled only - no world has been started
since, so what the first start logs and what stands at 1,321, -1,762 are still to be read. Changed:
`faction/Ford.java`, `CHANGELOG.md`, `docs/next-up.md`, this file.

## 2 December 2026 - the biome drawing, read as a cell at a time

The owner's ask was an audit: the biome drawing has wander built into it, and near Lórien and the Misty Mountains
countries read as out of place, so tighten the corridors and cut the overlap wherever it can be cut. The map is a 48
by 36 grid of 512-block cells painted by `ArdaMap.draw()` and read by `ArdaBiomeSource`, with the rock coming from
the reference raster and its mountain mask rather than from the cell - so a cell decides *what grows* and the drawing
decides *how high*, and the two can disagree.

`tools/sampleprobe/.../BiomeProbe.java`, run as `./gradlew -I tools/sampleprobe.gradle ardaBiome -PprobeArgs="rowFrom
rowTo columnFrom columnTo"`, is the instrument: the grid of cells read at their middles, the drawn height at each of
those middles, and a list of every cell whose sixteen readings are not one country. It is unwarped on purpose - a
world moves the lookup up to `WARP` = 192 blocks either way, so what it prints is the drawing underneath.

Two countries were in the wrong place. Lórien's northern fill was at column 21 on rows 13-14, inside the range (147
drawn against 177-238 either side); it is column 23 now, so Lórien runs 23..24 by 13..18 and not 21..24. Dorwinion
was painted twice, the second time by a quarter-cell patch at 150, 34 - cells 37..39 on rows 8..10, four thousand
blocks north of the sea its cells stand on - and that patch is deleted. Everything else in the audit is a matter of
degree rather than of a country in the wrong place: the range is 2,560 blocks wide in the north and 1,024 in the
south, its biome sits about a cell west of its drawn crest, and `GLADDEN`'s cell at column 24 on rows 7..14 carries
heights of 213 to 295 - a vale's biome on the range's own rock - because the gap pass, not the vale, decided it. That
last one is the next thing to fix if the owner wants the corridor tighter than this, and it needs the poster's own
lines rather than a guess about which cell is the river's.

**Not seen in a world:** compiled only. No world has loaded with the moved countries.

## 2 December 2026 - the Small Medieval Village has a site

The town the owner built and had cut (`tools/medieval_village.py`, 143 by 19 by 104, 35,105 blocks, at
`structure/small_medieval_village.nbt`) had been waiting on a location since it was cut. He gave one: the corner
3,447, 148, -2,825, with the town running south of it, because an east-west road runs along that line and the town
must not stand over it.

Three things were needed and all three are in `Sites` and `Pins`. A constant, `Sites.MEDIEVAL_VILLAGE`, holding the
template id. A row in `Sites.SCENERY`, because `Sites.isStructure` reads a pin as a build only when its key names a
folder (`a/b`), and this cut is at the pack's root - `tolkienmobs:small_medieval_village` - so a pin alone would be
read as a place to announce and nothing would be built. And the pin itself in `Pins.SOURCE` at **3,447, 148,
-2,823**: the owner's -2,825 is the road's row, and a three-wide carriageway takes -2,826..-2,824, so the corner is
laid one block further south and no block of the town stands on the road. The y is a note; a pinned build is seated
on the ground measured under its footprint. The town therefore covers x 3,447..3,589 by z -2,823..-2,719.

**If the road is wider than three blocks**, that one line in `Pins.SOURCE` is the whole of the change; the town is
otherwise where he put it. **Not seen in a world:** compiled only. It raises when a player is within the build reach
of it, the way the camps do, so the look is the owner's walk.

## 2 December 2026 - the ford is locked

The owner's look at the crossing at 1,321, -1,762 - the river south of Hobbiton, where the Greenway crosses - came
back as "the ford looks good, lock it in so we can use it over". That is the shape signed off, not one crossing:
`FordShape` is the mod's ford, every entry in `Ford.SITES` is laid with it, and it is not to be tuned per river.

Nothing was changed to record it, on purpose. The shape already lives in one place, read by both the world (`Ford`)
and the probe (`FordProbe`), so there is no second copy to drift; adding a constant or a flag would be a knob nobody
asked for. What the sign-off settles is the question the work was carrying: the terraces, the broken lips, the
deposit and the fan are the answer, not a first pass.

**Adding a crossing** is a row in `Ford.SITES`; the first start of a world that has not had it lays it and writes the
name into `fords.txt`. **Trying a spot** is `/tmford here [width] [depth]`, which lays the same shape under the
player. **Reading it offline** is `./gradlew -I tools/sampleprobe.gradle ardaFord -PprobeArgs="x z z|x width depth"`.
**Never** re-raise a ford a world already has: the shoal's crown is read as the bed and the fan gains a course.

**Not seen:** no second crossing has been laid. The shape at a river deeper than eleven or wider than the walk is
the drawing's arithmetic until somebody wades one.

## 2 December 2026 - the crest and the vale, on the right cells

The biome audit left one thing named and not fixed: `GLADDEN` on column 24, rows 7 to 14, which the gap-closing pass
at the end of `ArdaMap.draw()` had filled in. Those eight cells are the highest ground in the whole Misty Mountains
corridor, so the Anduin's vale was painted on the range's own summit.

The numbers, read at each cell's middle: column 24 is 284, 213, 274, 268, 289, 256, 276 and 245 across rows 7 to 14,
while column 25 is 161 to 258 and column 26 is 143 to 265 - the river's own valley. Column 19, painted as mountain,
is 114 to 140 across rows 7 to 11, the lowest band of the corridor, with the rock standing at 20 to 24. So the
mountain was a cell west of itself on that side and the vale a cell west of itself on the other, and the two errors
met at the crest.

The fix is symmetric. Column 24 on rows 7 to 14 is `HITHAEGLIR` now, one fill in place of eight; column 19 on rows 7
to 11 goes back to the countries that own it - `ETTENMOORS` 7..9 and `RHUDAUR` 10..11, since row 12 was already the
Trollshaws' - which leaves the range five cells wide, as it was, but on its crest instead of across the slope. The vale is columns 25 and 26.

One consequence follows through Lórien, which had been moved to the range's east flank a commit earlier. With column
24 now mountain, the wood at column 23 sat on the crest (263 to 282), so the earlier mistake had only moved a cell
east. Lórien is **one column, 24 on rows 15 to 18** - the shelf drawn at 178 to 214, between the crest at 23 and the
river's valley at 25 and 26 - and its rows 13 and 14 are gone: every cell there reads 113 to 276, so there is no
shelf to put a wood on. That is the tightest the drawing can be read without inventing ground.

**Not seen in a world:** compiled only. The change reaches chunks generated after this build; a world that already
holds the old cells keeps them.

## 2 December 2026 - rows 17 to 20, checked the same way

After the crest and the vale, the owner pointed at rows 17-20: column 20 on rows 17-18 and column 23 on row 18, all
reading 150 to 160 at their middles. The check is the one that settled the crest - read every cell at 64 blocks
across its own 512 rather than at the middle, and judge by how much of the cell is actually rock.

| cell | min | mean | max | share over 200 | verdict |
| --- | --- | --- | --- | --- | --- |
| (20, 17) | 136 | 160 | 199 | 0% | no rock at all - Firien's |
| (20, 18) | 109 | 158 | 212 | 8% | an eighth of a sliver - Firien's |
| (21, 17) | 186 | 234 | 269 | 88% | the rock is here |
| (21, 18) | 145 | 228 | 291 | 78% | the rock is here |
| (23, 18) | 143 | 213 | 275 | 70% | the owner's suspect, but this is the crest |
| (23, 19) | 134 | 179 | 236 | 22% | left alone - within seven blocks of Lórien's own shelf |
| (22, 20) | 196 | 245 | 291 | 98% | the rock is here |

Only the first two moved: `fill(map, Country.FIRIEN, 20, 17, 20, 18)` in the same late block as the western-foot
fills above, with the numbers in the comment. Column 23 on row 18 keeps the mountain even though its middle is the
number that drew the owner's eye, because a middle is one sample of sixty-four and this cell's other sixty-three are
mostly mountain.

**Not seen in a world:** compiled only; new chunks only.

## 2 December 2026 - Lórien's north, measured

Column 24 became mountain on rows 7-14, which took Lórien's rows 13 and 14 with it. The question that followed was
whether Lórien should get a northern cell back on ground it truly has, or stay the one-column shelf. The answer came
off the raster: `ardaSample -PprobeArgs="box 6144 -3776 7808 -2432 64"` reads 594 columns at 64-block steps over
x 6,144-7,808 and z -3,776..-2,432 - the Dimrill Dale and the range either side of it. Moria's rock is x 5,120-6,144
by z -4,096..-2,304 and its hollowed hall 5,376-5,888 by -3,712..-2,688, so the window is the dale east of the gate
and the cells Lórien lost.

Every cell below was read at 64 blocks across its own 512 - the same method as the crest and rows 17-20, and the
reason a single middle is not evidence.

| cell | min | mean | max | share over 200 | what it is |
| --- | --- | --- | --- | --- | --- |
| (23, 13) | 153 | 233 | 283 | 80% | the range's crest east side |
| (23, 14) | 244 | 268 | 293 | 100% | crest |
| (24, 13) | 235 | 266 | 294 | 100% | crest - Lórien's lost cell |
| (24, 14) | 190 | 244 | 290 | 95% | crest - Lórien's lost cell |
| (24, 15) | 161 | 196 | 232 | 42% | Lórien's shelf, where the wood stands now |
| (22, 12) | 143 | 158 | 167 | 0% | the dale's floor, east of the halls' rock |
| (22, 13) | 132 | 170 | 231 | 17% | dale floor, rising east |
| (22, 14) | 150 | 198 | 243 | 48% | dale floor, rising east |
| (25, 14) | 169 | 197 | 223 | 46% | the Anduin's vale, `GLADDEN` |

So the ground Lórien would get back is 40 to 70 blocks *above* the shelf it already stands on, and the two low bands
nearby are both spoken for - column 22 is the dale's own floor and the rock rectangle's eastern approach, column 25
is the vale and the river. A quarter-cell patch at the south-east corner of (24, 14) was considered: that corner is
190 to 226, the toe of the slope into the river, which is the crest argument again at a smaller size.

**Decision: Lórien stays one column, 24 on rows 15 to 18** - 512 by 2,048 blocks, the only shelf-shaped ground in
that country. Nothing in `ArdaMap` changed for this; the measurement and the reasoning are kept here so the question
does not have to be re-run from scratch. The heights are unwarped: a world moves the lookup up to 192 blocks either
way, which cannot reorder a hundred-block difference.

## 2 December 2026 - the other five ranges, audited

After the Misty Mountains, the same reading over White Mountains, Ash Mountains, Blue Mountains, Ered Mithrin and Iron
Hills. The instrument: `ardaSample -PprobeArgs="box -5120 -10240 19456 8192 128"`, 27,991 columns over the whole
drawing, bucketed per cell in `build/tmp/mountains.py` and `build/tmp/mountain-borders.py`. Two numbers per cell decide
it - the mean of the drawn ground and the share of blocks over 200 - and the test that matters is *comparative*: a
vale or wood cell is wrong when it stands above the mountain cell it borders. Clear meant 15 blocks above that
neighbour with three quarters of it over 200.

| range | vale or wood cell | its ground | the mountain's cell | difference | verdict |
| --- | --- | --- | --- | --- | --- |
| Ered Mithrin | (7, 25), (7, 26) Gladden | 252, 254 (100%) | (6, 25), (6, 26) 210, 213 | +42, +41 | fixed |
| Ered Mithrin | (7, 27)-(7, 32) Mirkwood | 265, 276, 276, 275, 260, 245 (100%) | (6, 27)-(6, 32) 216-232 | +13 to +51 | fixed |
| Blue Mountains | (16, 6) Eriador | 234 (100%) | (16, 5) 205 | +29 | fixed |
| Ash Mountains | (27, 37) Nurn | 243 (94%) | (27, 36) 217 | +26 | fixed |
| Ash Mountains | (28, 37) Nurn | 244 (94%) | (28, 36) 203 | +41 | fixed |
| White Mountains | (27, 21) Gondor | 263 (100%) | (26, 21) 219 | +44 | not a slip - see below |
| White Mountains | (27, 22) Gondor | 217 (75%) | (26, 22) 157 | +60 | not a slip - see below |
| Ered Mithrin | (7, 33) Mirkwood | 206 (50%) | (6, 33) 197 | +9 | left, half a cell |
| Blue Mountains | (17, 6) Eriador | 197 (50%) | (17, 5) 180 | +17 | left, half a cell |
| Ash Mountains | (27, 38), (28, 38) Nurn | 207 (62%), 197 (44%) | (27, 36), (28, 36) 217, 203 | -10, -6 | left |
| Misty Mountains | (16, 24), (17, 24) Lorinand | 219 (75%), 216 (62%) | (16, 23), (17, 23) 268, 271 | -49, -55 | left - below the mountain |
| Misty Mountains | (11-13, 25) the Anduin's vale | 225, 223, 214 (75%) | (11-13, 24) 277, 263, 268 | -52, -40, -54 | left - the east flank |

The three fixes are three fills in the late block of `draw()`, each with its numbers in the comment:
`fill(map, Country.ERED_MITHRIN, 25, 7, 32, 7)`, `fill(map, Country.BLUE_MOUNTAINS, 6, 16, 6, 16)` and
`fill(map, Country.ASH_MOUNTAINS, 37, 27, 37, 28)`. Note the argument order - the fills take **column** first and row
second. The Blue one was written as `16, 6` on the first attempt, which painted a mountain cell in northern Eriador at
(6, 16) instead of the ridge at (16, 6); the probe run over the window caught it, the line was corrected, and the
Eriador cell was read back as Eriador before the commit.

**The White Mountains are the open question.** Their cells are drawn 25 to 219 - the western end at a mean of 31 - while
the ground one and two rows south of them is 205 to 263 across twelve Gondor cells, which is where the poster's crest
stands. Handing those over would put Gondor's interior under a mountain biome: a map decision, not a corridor a step out
of place, so it waits on the owner's word.

**Iron Hills:** no cell on their borders stands above them; nothing to fix.

**Found in the other direction, and not touched:** a hundred-odd mountain cells are drawn on ground no mountain would
own - `WHITE_MOUNTAINS` (25, 12) mean 31 and (24, 11) mean 25, `BLUE_MOUNTAINS` rows 13 to 19 at 28 to 180,
`HITHAEGLIR` rows 1 to 4 at 54 to 120, the Ash Mountains' northern wall on rows 21 to 23 at 110 to 190. That is a pass
of its own, and it has to decide whether those cells are mountains the poster drew low or cells that belong to their
neighbours.

**Not seen in a world:** compiled only; the cells reach chunks generated after this build.

## 2 December 2026 - the audit became a task

The measurements behind the range work lived in `build/tmp/*.py`, which a clean build deletes. They are
`tools/sampleprobe/com/greatorator/tolkienmobs/world/registration/ArdaAuditProbe.java` now, run as `ardaAudit` from
`tools/sampleprobe.gradle`, so a fill is read the same way whoever is looking at it.

```
./gradlew -I tools/sampleprobe.gradle ardaAudit -x createMinecraftArtifacts
./gradlew -I tools/sampleprobe.gradle ardaAudit -PprobeArgs="64" -x createMinecraftArtifacts
./gradlew -I tools/sampleprobe.gradle ardaAudit -PprobeArgs="128 24 29 18 24" -x createMinecraftArtifacts
```

`[step] [rowFrom rowTo columnFrom columnTo]`: the readings stand a quarter of the step inside the cell - at 128 they
are 64, 192, 320 and 448, sixteen to a cell - and the window is optional. The whole drawing is 1,728 cells and takes
about nine seconds at 128; 64 is four times the readings.

Each cell is given its lowest, mean and highest drawn ground and the share of that ground at or over 200. Two lists
come out of it, and they are the two ways a fill has been wrong since the ranges were audited:

| reading | what it is | what counts |
| --- | --- | --- |
| crest | a vale or wood cell standing above the mountain cell it borders | clear at +15 blocks and 75 per cent rock; listed as near from -30 |
| mirror | a mountain cell drawn on low ground | under 40 per cent rock, and a mean 10 or more blocks under the height its own country claims |

The thresholds are constants at the head of the probe, so that is the one place to change them; the margin of ten
blocks on the mirror is there because a cell a block or two under its country's height is not a defect and was
crowding the report. The mountain set is named explicitly - Hithaeglir, Gundabad, White, Ash, Blue, Ered Mithrin, Iron
Hills - so a new range has to be added to it deliberately.

**Its first reading, 2 December 2026:** 1,728 cells read, one clear cell and six near enough to read, and 111
mountain cells on low ground.

| reading | cell | numbers |
| --- | --- | --- |
| clear | Gondor (27, 21) | mean 263, every reading over 200, against White Mountains (26, 21) 219, +44 |
| near | Gondor (27, 22) | 216 at 62 per cent rock, beside 165, +51 - the second White Mountains crest cell |
| near | Gondor (27, 20) | 221 at 68 per cent, beside 204, +17 |
| near | Forochel's slopes (8, 4) | 215 at 75 per cent, beside Blue Mountains (9, 4) 221, -6 |
| near | Eriador (16, 7) | 208 at 81 per cent, beside Blue Mountains (16, 6) 226, -18 - the cell the range took yesterday |
| near | Rohan (21, 21) | 254, every reading over 200, beside Hithaeglir (20, 21) 272, -18 - the range's southern tip |
| near | Nurn (27, 38) | 215 at 68 per cent, beside Ash Mountains (27, 37) 244, -29 |
| mirror | 111 cells | White Mountains 34, Ash Mountains 32, Hithaeglir 26, Blue Mountains 18, Iron Hills 1 |
| worst | Ash Mountains (21, 43) | mean 23, min 1, max 42, none over 200, against the 150 the country claims |
| next | White Mountains (26, 12) mean 38, (25, 12) 39; Hithaeglir (1, 19) and (1, 20) 56; Blue Mountains (14, 4) 32, (18, 3) 33, (13, 3) 35 | |

Two things to remember when reading a number off it. The readings stand a quarter of the step inside the cell, not
on a global grid like `ardaSample`'s box, so a share of rock can differ by a reading either way between the two; the
same Gondor cell at (27, 22) reads 75 per cent in the 64-block box read of 2 December and 62 here, either side of
the clear line. And the audit is unwarped: a world moves the lookup up to 192 blocks either way, so this is the
drawing underneath the world, which is the thing a fill changes.

**Not seen in a world:** the drawing read off the game, whole and over windows at 64 and 128; nothing has generated
with it.

## 2 December 2026 - the White Mountains moved onto their crest, and the other ranges read

`fill(map, Country.WHITE_MOUNTAINS, 11, 25, 34, 26)` became rows 26-27, columns 15-29, with row 25 handed to the
ground below it. The instrument was `ardaBiome -PprobeArgs="24 30 17 28"` before and after, and `ardaAudit` whole.

Before, the corridor's cells at their middles:

```
 24  DUN DUN DUN DUN DUN DUN ROH ROH ROH ROH MAR MAR
 25  WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT
 26  WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT
 27  GON GON GON GON GON GON GON GON GON GON GON GON
 28  GON GON GON GON GON GON GON GON GON GON GON GON
```

After:

```
 24  DUN DUN DUN DUN DUN DUN ROH ROH ROH ROH MAR MAR
 25  GON GON GON GON GON GON ROH ROH ROH ROH ROH ROH
 26  WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT
 27  WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT
 28  GON GON GON GON GON GON GON GON GON GON GON GON
```

Row 25 goes to Rohan from column 23 and to Gondor west of it: the shelf at columns 11-22 has no land country under it
at rows 27-31 (the Bay of Belfalas), so leaving it unpainted opens a sea hole in country drawn at 38 to 94 blocks.
**Columns 11-14 keep a single row, 26**, and that is a measurement rather than a tidy-up: row 27 there is drawn 13,
55, 79 and 82, which is the bay, and painting the range over it put a mountain biome on a shore at sea level. The
first attempt did exactly that - the probe showed `WAR` at columns 12-14 turning to `WMT` - so the fill was split into
`11, 26, 14, 26` and `15, 26, 29, 27`.

**What the audit says after the move.** Clear cells went from one to four, and every one of them is at row 28:

| cell | Gondor | the range beside it | grant |
| --- | --- | --- | --- |
| (28, 19) | 255, every reading over 200 | (27, 19) 186 | +69 |
| (28, 20) | 257, every reading over 200 | (27, 20) 221 | +36 |
| (28, 22) | 255, every reading over 200 | (27, 22) 216 | +39 |
| (28, 23) | 239 at 87 per cent | (27, 23) 181 | +58 |
| (28, 24) near | 219 at 68 per cent | (27, 24) 136 | +83 |
| (28, 18) near | 207 at 62 per cent | (27, 18) 166 | +41 |

Row 26 reads 179 across those columns, row 27 213, and row 28 251 - so the drawn crest is row 28, and moving the
range from 25-26 to 26-27 put it on the northern half of its ridge rather than on the ridge. Rows 27-28 is what the
numbers point at, or a three-row range; both change more than a move and were left for the owner. Mountain cells
drawn on low ground fell 111 to 101, because row 25's low cells are no longer the range's.

**The other ranges, read and not moved.** For each, the fill's cells against where the rock line actually stands:

| range | painted | the rock | offset |
| --- | --- | --- | --- |
| Hithaeglir | columns 19-23 | 22-24, at 245-300 on the northern rows | about a column east |
| Blue Mountains | columns 3-5 | 5-6, at 180-234 on rows 10-16 | about a column east |
| Ash Mountains, west wall | columns 34-36 | 36-37, at 203-244 | about a column east |
| White Mountains | rows 26-27 | 27-28, at 239-257 on row 28 | about a row south |
| Ered Mithrin | rows 5-7 | 6-7, at 197-276 | on it, since row 7 became the range's |
| Iron Hills | rows 6-7 and 11-12 | nothing at or over 200 within reach | not off it - drawn low, 132-157 |
| Gundabad | four cells | 206 against 211 east | on it |

The direction is the same in every case that is off: the fill sits **north or west** of its rock, never the other way.
Which axis it shows on follows the range's shape - a north-south range reads as a column east, an east-west range as
a row south - so the seven are consistent with a single offset of about a cell rather than five unrelated slips.
**That is a reading, not a proof:** five ranges is a small sample, and nothing has been measured against
`Reference/ME_Terrain_albedo.png` directly, which is what would settle it.

**Not seen in a world:** compiled only; every number here is the drawing read off the game.

## 2 December 2026 - Rauros read off the drawing, and it is not there

The owner asked after the area at the Emyn Muil's southern end: Nen Hithoel, the lake, the falls of Rauros into the
Wetwang - the ground the Fellowship walks into Gondor over. Read with `ardaSample -PprobeArgs="box 8600 512 11300
2200 64"` and against the reference masks themselves.

**No fall.** The Anduin's water surface and bed, southward:

| z | 1024 | 1280 | 1536 | 1664 | 1792 | 2048 | 2304 | 2496 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| water | 124 | 125 | 124 | 122 | 121 | 126 | 119 | 117 |
| bed | 113 | 111 | 113 | 111 | 111 | 113 | 108 | 106 |

One block every two hundred or so, all the way through the latitude the falls belong at. Water is laid per column
from the lake or river's own level, so with a bed this even there is no cascade to fall down.

**No lake.** `lakes.png` and `lake-ids.png` carry six sheets, and their extents on the drawing are:

| sheet | blocks west to east | north to south |
| --- | --- | --- |
| 1 | x 248 to 760 | z -5176 to -4608 |
| 2 | x 11424 to 11552 | z -5120 to -4704 |
| 3 | x 18608 to 19040 | z -4368 to -4104 |
| 4 | x 2656 to 3016 | z -3736 to -3456 |
| 5 | x 16336 to 18792 | z -1400 to 1160 |
| 6 | x 14312 to 16592 | z 6488 to 7640 |

Nothing within 6,400 blocks of x 9,900, z 1,300, where the lake belongs. Nen Hithoel is missing from the reference,
so no amount of work in `ArdaMap` would have brought it in.

**And the geography around it is a row short.** The Emyn Muil is two cells, (22, 29) and (22, 30) - x 9728 to 10752,
z 1024 to 1536 - drawn 111 to 179, and the Dead Marshes begin at z 1536 straight under them. The Anduin at those
latitudes runs at x 8768 to 9280, inside the Wetwang's own cells (x 8704 to 9728) and 450 to 960 blocks west of the
hills, so the marsh stands on both banks instead of the river marking the boundary between them. At z 1024 it is one
column wide at 8792, with Rohan west of it and marsh east.

**What a fix needs**, for whoever takes it: a lake sheet for Nen Hithoel in `lakes.png` and `lake-ids.png` (baked by
`tools/arda_lake_ids.py`), a bed fifteen to twenty blocks lower below its outlet - either a re-bake of `height.png` or
a hand-laid step like the Gundabad pass - and a second row for the Emyn Muil, or the marsh moved a row south, so
there is ground between the hills and the Dead Marshes. **Nothing was changed on 2 December 2026.** The owner wants
to stand in it before it is built, so the note is to walk the Anduin from Lórien's southern end to the Dead Marshes
and judge the flat river and the two-bank marsh on the ground first.

**Not seen in a world:** drawing and masks only; no chunk of it has been generated.

## 2 December 2026 - The White Mountains onto their crest, and Rauros is there after all

**The White Mountains are rows 27-28.** The move before this one put them on rows 26-27, and the audit read four
Gondor cells at row 28 standing 36 to 69 blocks over the range beside them - a range a row north of its rock. They
are row 27 across columns 15-29 and row 28 across 16-29 now, and row 26 went back to the ground: Gondor from column
11, Rohan from 23, which is what row 25 already was. Row 28 stops at 16 because column 15 there is drawn at 125 and
painted sea; row 27 keeps column 15, the last land before the bay. The cells round the range, before and after
(`ardaBiome -PprobeArgs="22 30 9 31"`, one code a cell, columns 9 to 31):

```
     01111111111222222222233
     90123456789012345678901
 25  TEM TEM TEM GON GON GON GON GON GON GON GON GON GON GON ROH ROH ROH ROH ROH ROH ROH ITH ITH
 26  TEM TEM TEM WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT ITH ITH
 27  WAR WAR WAR WAR WAR WAR WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT ITH ITH
 28  WAR WAR WAR WAR WAR WAR WAR GON GON GON GON GON GON GON GON GON GON GON GON GON GON ITH ITH

     01111111111222222222233
     90123456789012345678901
 25  TEM TEM TEM GON GON GON GON GON GON GON GON GON GON GON ROH ROH ROH ROH ROH ROH ROH ITH ITH
 26  TEM TEM TEM GON GON GON GON GON GON GON GON GON GON GON ROH ROH ROH ROH ROH ROH ROH ITH ITH
 27  WAR WAR WAR WAR WAR WAR WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT ITH ITH
 28  WAR WAR WAR WAR WAR WAR WAR WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT WMT ITH ITH
```

| | before | after |
| --- | --- | --- |
| clear cells (a vale or wood cell 15+ over the mountain it borders, three quarters rock) | 4 | 1 |
| where | (28, 19) +69, (28, 20) +36, (28, 22) +39, (28, 23) +58 | (29, 25) +75 |
| mountain cells drawn on low ground | 111 | 90 |
| White Mountains among them | 24 | 13 |

**The one clear cell left is the east end, and it is a real reading.** At column 25 the drawn ridge steps a row
south: row 28 is 161 there and row 29 is 240, so the mask now stops a row north of its rock at that end the way it
did in the middle before. (29, 26) at +83 and (29, 27) at +95 are close behind but under the rock line. **Open:**
row 29 at the east end, or the ridge accepted as the drawing has it. Nothing further was moved. `compileJava` exit
0, diff-check clean; not seen in a world.

**And Rauros is in the drawing after all.** The section above said it was not, because the search was `lakes.png`.
The owner pointed at the river mask, and the lake is there: a filled oval in `rivers.png`, x 8744-9336 by z
1228-1385, about 570 by 150 blocks, where the channel either side is 64-80 wide. What the drawing has and has not:

| | drawing |
| --- | --- |
| the basin | bed 111-116 inside the oval, south rim 130-134 |
| the lake | water 122-126 - river water, on the channel's grade - so ground at 125-130 inside the oval stands dry |
| the outlet | at z 1440, bed 114 and water 125 in a channel cut through banks of 130 and 134 |
| the river below | narrow to z 1740, water 125 to 117 over a thousand blocks, a block every two hundred |

So the relief is already drawn - the rim is the fall's face and the river is a channel cut through it - and what is
missing is a lake level above the downstream water and a lip that is not cut through. The options and their costs are
in `docs/next-up.md` under Rauros: a lake sheet at 131, a hand-laid lip (the only one that can hold a face, because
`height.png` is eight blocks to the pixel and read bilinearly), a deeper downstream cut, a `Falls.SITES` table, a
built face, or just the rapid. **The owner asked for it marked for later**, so nothing was changed: the note is the
pick-up point. **Not seen in a world:** the move is compiled only; Rauros is drawing and masks.

## 2 December 2026 - four landmarks the reference does not draw

The owner asked what else was missing after Rauros, and the answer is four landmarks and no bake bug. Each was
checked in `rivers.png`, `lakes.png` and `height.png`, in the painted layers they were cut from, and in a 128-block
water map of the whole area in both - and the mask and the painted river layer agree character for character in
every band, so the drawing itself is missing them.

| | where it should be | mask, nearest water | painted layer |
| --- | --- | --- | --- |
| Mirrormere | Dimrill Dale, x 6,400-7,000 by z -3,000..-2,700 | 583 to a river, 3,932 to a lake | 819 and 5,608 |
| Hoarwell | x 3,400-4,800 by z -6,300..-2,400 | 1,581 (a 600-block stub only) | 2,226 |
| Carnen | x 14,000-15,500 by z -6,700..-5,000 | 1,322 | 1,863 |
| Harnen | x 11,000-13,000 by z 4,800..7,600 | 906 | 1,287 |

The height has no hollow at the Mirrormere either - 158 to 191 inside the dale against 129 in the ring outside -
and it has no basin for any of the six drawn lakes, so it cannot be used to find a missing one. The method, the
calibration of the painted layers and the two caveats (Nen Hithoel drawn as river, and the unnamed northern lake
that feeds the Hoarwell stub) are in `docs/arda-map-gaps.md` under "What the reference does not draw at all".
Nothing was changed; `docs/next-up.md` carries the pointer. **Not seen in a world:** drawing and reference layers
only.

## 2 December 2026 - the village becomes the Forsaken Inn, and a town's ground under it

The owner's piece movement, verbatim: 32 blocks west, 16 south, lower 12 blocks. The cut's corner goes from
3,447, 148, -2,823 to **3,415, 136, -2,807** - one line in `Pins.SOURCE` - and the footprint, 143 by 104, now stands
x 3,415..3,557 by z -2,807..-2,704. **The height is the one number the code does not take from the pin:** a build at
a pin is seated on the highest ground under its footprint less half the drop, so the twelve blocks come out of the new
ground. Nothing in the file can stand the piece at exactly 136 except `Sites.ON_THE_PIN`, the shelter camp's rule,
which would hold the whole town at the pin's y and leave its low side over the ground.

**Dressed as a town, not as a camp.** The village went through `Sites.sweep`, whose wide guard cuts a ring of four on
a footprint this size and whose cap is the build's own roofline - a camp's rule, and a berm round a town. It now goes
through `Dressing`, the pass Bree, Bucklebury and the Shire's village are dressed by, handed the template as one part:
a deck of nought (the piece's lowest course is the village's ground), its trees out of the ring's shape, and a reach
of twelve - the village shoulder, not the city's sixty, because sixty brings `HEM_REACH`'s mountain with it, and the
mountain is laid over whatever stands highest: four blocks of hill over a village's roofs. That buys the inside cut,
the skirt that takes the country up to each field's edge, the join at the wall, and the drawing's water left in its
channel. `Dressing` grew two small things for it: a `drape` overload that takes a reach, and `Pieces.ofStructure`, so
a template the world lays itself can be read by the pass a cut is.

**Listed as a town called the Forsaken Inn.** `forsakeninn` joins `Places.TOWNS` and the catalogue, with a name pin
at the middle of the footprint, 3,486, 136, -2,756. `Places.standTowns` therefore stands the name at a start with no
player to ask, the banner draws its 280-block circle, `Places.towns()` offers it to a signpost and `/tmplace` accepts
it; the name and its line are in both language providers.

**Checked:** `compileJava` exit 0, diff-check clean, every edited file still CRLF. **Not seen in a world:** no world
was loaded - the drape has not run, the banner has not been read, and how the town seats on the new ground is the
owner's look.

## 2 December 2026 - a build is as near as its nearest wall

The village did not rise for the owner, and nothing was broken: it had been planned at the pin (the record is in
`sites.dat` at 3,486, 136, -2,755, the middle of the footprint) and never built, because `Sites.away` measured from
that middle and `BUILD_REACH` is 64. The owner stood on the pin - the corner the build is laid from, 3,415, 136,
-2,807 - which is 88 blocks from the middle of a 143 by 104 town, so the gate that raises it never opened and the log
said nothing, since nothing refused.

`away` now takes the footprint into account: nought anywhere on the build's own ground and the distance to its nearest
edge outside it. Camps are sixteen across and their answer barely moves; a town and a hilltop are answered where a
player actually arrives. **Not seen in a world:** compiled only; the town had not been raised when this was written,
and the two things still owed are the raise itself and the town drape running over it.

## 2 December 2026 (second look) - the village's own trees, and 24 blocks west

Two answers to the owner's look at the raised town. **Trees:** the country's trees standing in the village's streets were
never taken off, and the drape cannot take them - its inside cut passes over every leaf and log on purpose, because a
column can be country all the way up under a crown the cut itself draws, and clearing from the top saws that crown off.
`Dressing.untree` reads the cut once for the cells it draws wood in, then walks each column of the footprint from its
crown down to under the build's ground and clears the wood that is not one of those cells. `Sites.town` runs it before
`Dressing.drape`, so the dressing reads the country rather than a canopy. **Move:** the pin is 3,391, 136, -2,807 (24
west of where it was), the name pin 3,462, 136, -2,756, footprint x 3,391..3,533 by z -2,807..-2,704. The old and new
ground was wiped and the site's record excised a second time, so the world lays the town at the new corner on the next
load. **Not seen in a world:** compiled only; neither the clear nor the move has been looked at.

## 2 December 2026 (third look) - the tree clear is the laying's, not the session's

`Dressing.untree` was called from `Sites.town`, and `Sites.town` runs twice in the life of a village: once when it is
laid, and once a session afterwards through `Sites.dress` -> `sweep`, the pass that keeps a standing build's ground
dressed. So every approach to the town would have walked the footprint and taken off every leaf and log that is not the
cut's - including a tree a player planted in a courtyard and a timber frame raised inside the walls, once a session,
for ever. `sweep` now carries a `laid` flag: `Sites.build` passes true from the branch that has just laid the template,
`Sites.dress` passes false, and `town` runs `Dressing.untree` only on true. The drape re-runs on both paths unchanged.
**Not seen in a world:** compiled only.

## 2 December 2026 (fourth look) - the Inn is signed off

The owner's word after the laying is that the town worked: it raised at 3,391, 136, -2,807, its ground was dressed, and the country's trees came off it. The world's own records say the same, so this is not only his look - `sites.dat` holds `tolkienmobs:small_medieval_village` `built 1` at centre 3,462, 152, -2,755, the middle of the footprint seated on the ground rather than the pin's y, and `run/logs/latest.log` carries `The Forsaken Inn: 27913 blocks of the country's own trees came off the town` at 05:28:32 on 2 December. The clear stays on the laying (`Sites.sweep`'s `laid` flag) and the drape still re-runs on every approach. **Signed off; nothing owed.**

## 2 December 2026 (fifth) - a camp's dome, and the town's wood put back

Two asks from the owner, and both are the same complaint from opposite ends: the drape takes too much away from
small builds and the town has had too much taken away. **Camps:** the inside cut of `Drape.pour` ran from each
column's crown down to the build's floor, which is the whole of the country over a camp - a tent in a wood stood in
a shaft with the wood in a ring around it. It now clears a dome: the footprint's oval grown by a block (`DOME_GROWTH`
1, so 16 by 16 takes a nine-block radius) and only to `DOME_LIFT` two courses over the build's own top in that
column, with everything above left standing. A camp keeps its canopy and takes the wood at its corners; a ruin
taller than the trees clears above them because the cap follows the build. The ring is untouched, so the edges are
eased as they were, and towns and the city keep their own passes. A standing camp is re-dressed once a session
(`Sites.dress` -> `sweep(..., false)`), so no version flag was needed - `SWEEP_VERSION` is written into a
declaration and read by nothing. **The town:** stage three of `MichelDelving` takes the country's trees off the
site and the town read as a lawn. A seventh stage now gives every chunk of the site with no cell of the plan in it
four to six oaks - natural soil only, four blocks apart, seeded by the chunk, skipped on water, drawn trees and any
column a neighbouring piece fills - and runs after the earthworks and the folk so no ground-moving pass reads the
new wood. `/micheldelving drape` begins at stage 4, so the town already standing gets the planting without a piece
being laid again; the log's closing line carries the count. **Not seen in a world:** compiled only - neither the
dome nor the planting has been looked at.

**The leaves, and why they are persistent.** The planting wrote its leaves with the default leaf state and
`setBlock(..., 2)`. That flag changes the block and asks for nothing else - no neighbour update - so the leaf's
`distance` stayed at its default seven and the first random tick that found a leaf more than four blocks from a log
would have taken it, trunk or no trunk: the trees the town was given would have gone bald on their own. Every
planted leaf now carries `persistent` true, which is the one state that keeps a crown without depending on
bookkeeping this pass never does; writing a distance per leaf was the alternative and it is worse here, because it
has to be right on every leaf and it is a number nothing else in the pass computes. The cost, recorded rather than
hidden: felling one of these oaks leaves the crown standing where a vanilla oak's would drop.

## 2 December 2026 (sixth) - the cut, bare, for measuring a trim

The owner asked to see the raw Rivendell build in the mod's flat test world, with no frills, to judge how much can be
trimmed from it. Nothing that stood the city was frill-free: `band` and `summon` underpin the floor band, dress the
ground to the build's outline when the last piece lands, put the folk in and write the marker. `/tmcity raw` therefore
plants the corner under the caller's feet on the world's own ground and lays the pieces band by band with `lay` and
nothing else - `lay` itself forces the chunks it writes, so the whole 554 by 512 cut comes in from one player's view -
and it records nothing: no marker, no `Campaign` origin, no underpinning, no dress, no folk. It reports the box and
the height, and can be run again elsewhere for a second copy to compare. The cut is 584 pieces, 554 x 512 across, 244
tall, six bands of 48 (`rivendell.parts`, frame 0,0,0 to 553,243,511). **Not seen in a world:** compiled only.

## 2 December 2026 (seventh) - the Nen Hithoel sheet, held for a scout

Asked what the lake sheet near the Emyn Muil would take, the answer is a mask job: the oval is already in
`rivers.png` (x 8744-9336 by z 1228-1385), so it is lifted into `lakes.png`, `tools/arda_lake_ids.py` re-bakes
`lake-ids.png` and `lake-boxes.txt`, and `LakeLevels.measure()` gives the new sheet its level at load - no Java at
all unless the lake should be named and take its own biome. The owner stopped it there on purpose: the level it
would come out at depends on the Wetwang's tolerance (122 now) and on whether the rim at x 9260-9340 holds 131, and
he wants to scout the Anduin from Lorien's southern end to the Dead Marshes anyway to settle the falls and the rest
of the area. `docs/next-up.md` carries the five measurements to bring back - the oval's surface at its corners and
ends, the outlet lip and its drop, the Wetwang's waterline below, the rim's height, and whether ground stands
between the Emyn Muil and the marsh. Nothing was drawn. **Not seen in a world:** drawing and masks only.

## 2 December 2026 (eighth) - the cut cropped to the owner's numbers

The owner walked the raw build in `Mod Test` and gave a trim: 57 blocks off the massif on either side, 6 off the
whole bottom, 60 off the whole top - about 66 blocks of height, and narrower without touching the city. The cut is
cropped: **383 pieces, 440 by 512 by 178, four bands**, 27,051,834 non-air blocks against 41,231,016, so 14,179,182
come off and the worked blocks in all four trims together number 1,577 (mostly glowstone and the orange-wool cluster
above the roofs, which is exactly what the top cut was for). Done with `build/tmp/trim_rivendell.py`: every piece is
written dense, so the cut reads into one 554 x 244 x 512 grid, is sliced, and is written back as tiles with the
parts table and the folk table rewritten in the game's own orders. **Verified:** no cell covered twice, every parts
line agrees with its piece's NBT size, and the block count read back from the files equals the cropped grid's count
exactly. The original 584-piece cut is untouched at `run/rivendell_original/` (586 files, 104 MB, gitignored).
**Two consequences, not acted on:** the build's floor is now local 0, so the city stands six blocks lower off the
same pin; and `ArdaMap`'s valley is still drawn to the old 554 by 512 footprint with its crown at 318, so the drawn
valley is 57 blocks wider than the city each side and 67 blocks above its top. `docs/next-up.md` carries both, to be
decided after the owner walks the cropped cut. **Not seen in a world:** the crop is arithmetic and files only.


## 2 December 2026 (ninth) - the cut rebuilt from the owner's Amulet trim

The crop above went wrong the first time it stood in a world - "wrong in a way I cannot accurately explain" - so the
owner did the trim himself, in the tool the old-format world needed. He trimmed the original world in Amulet,
converted it to 26.1.2, and put four ammolite blocks on the build's bottom corners: 560 and 1103 on x, -640 and
-257 on z, y 17, with the build rising to y 193. That box is 544 by 384 across and 177 tall. `tools/ammolite_markers.py`
found them (four block markers in the overworld; the twelve ammolite panes in `tolkienmobs:arda` are the old
scout's), and `build/tmp/cut_rivendell_world.py` read the box straight out of `run/saves/Rivendell_Imladris` into
pieces.

**330 pieces, 544 by 384 by 177, four bands, 79.5 MB.** 54 of the 384 tiles are wholly air and are not written. The
box carries 23,084,359 non-air blocks, 263,668 of them water, and 78 block entities - 33 chests, 26 beds, 9 hoppers,
9 enchanting tables, a beacon - which ride along as each block's `nbt`, the way `cave.nbt` carries its chests; the
old cut had none. The four ammolite markers are dropped, being the corners rather than the build. The 18 folk are
moved into the new frame by (52, 1, -66) from the cropped cut's table and all 18 land inside the box.

**Checked against the cached original.** The new cut is the same build at a window 5, 5, 66 into the 584-piece grid:
99.997% of block-for-block cells are the same state, and the 1,224 that differ are leaves whose distance decayed
when the world was loaded and grass that turned to dirt - not edits. **Verified:** every piece read back, every
parts line agrees with its piece's NBT size, no cell covered twice, no non-air cell left uncarried, and the rebuilt
grid's count equals the world box's exactly (23,084,359 both). **Geometry:** off the same pin the city stands 5
blocks west, 5 lower and 66 north of where the 584-piece cut put it, and its own floor is at local 2: the river
at the build's front entrance runs three courses deep on the cut's own bottom course (0..2, surface at 2) with
nothing beneath it, and the ground beside it opens at local 3. **This entry first said local 1, then local 63,
and both were wrong** - the second because the measure took the busiest open course in the box, which is the
upper terraces and their water at 48 to 65, for the floor, and the floor is the lowest open ground rather than
the commonest. **Seen in a world:** in `Mod Test`, on flat ground at y -32, the cut lays with its first block at
-31, that water on -31..-29 and its top at 145 - the whole 177-course build with nothing under the river. The
previous crop is kept at `run/rivendell_cropped/` beside the original at `run/rivendell_original/`.

## Where we stopped - 3 December 2026 (the arm's head)

**The arm that runs to Rivendell's mouth now starts in the river.** He saw it in the gorge before anything else:
the arm redrawn to leave the split at 6462, -3538 began twenty-eight blocks clear of the river's own edge -
x 6424 to x 6452 dry right through - so the drawn bank ran between the two and the fork read as a channel beside
the river rather than out of it. **The cause was the old course's clearance:** the arm the drawing had,
(6466, -3556) to (6586, -3550), is taken out of the mask 46 blocks either side of its line before the new one is
painted, and that circle covers the river's own east bank, so the water the new head was meant to leave from was
already gone. **The head is moved, not the clearance narrowed:** it stands at 6408, -3556 now - fifty-four west
and eighteen north, on the bearing the approved arm already had, so the arm east of 6462 is unchanged - and its
whole thirty-block band, 6393 to 6423, is inside the river's water. **The level follows the ground there:**
`ArdaMap.CHANNELS` holds `Channel.of(150, 31, 32, {6408, 6586}, {-3556, -3497})` - 150 at the head, which is the
drawn river's own water, one block of fall per thirty-one of run, 144 at the mouth - so the branch is 188 blocks
of run and 6 of fall where it was 130 and 8. **Measured:** the arm's centre line is water all the way to the
mouth and a flood fill from the head reaches it, so the two are one body with no land between; 76 cells changed,
all of them in x 6424..6584 by z -3568..-3504; the arm reads 32 blocks across at x 6480, 24 at 6540 and 16 at
6580 (his 30 to 15 within a cell of eight). **The ground is cut:** 186 chunks out of `World Gen - Part Deux`
(`tools/chunk_trim.py --box 6424,6592,-3576,-3496 --margin 2 --apply`, the two region files at x 6392..6624 by
z -3608..-3464), backed up under `run/chunk-trim-backup/20261203-062029`; `/tmcity raw 142` replaces the build to
test it. **The bake flag is `--fork`** for this reach alone - the north turn is already in the mask and a second
pass would turn the stream sixty-four blocks - and `--reaches` still carries both for a bake from the reference.
**Open:** the junction is the mask's; no world was opened. The branch's own `BRUINEN_*` numbers, the dale and
`SHOULDER_*` are still the old fork's and want re-scouting before `PLANTED` goes back on.

## Where we stopped - 3 December 2026 (the north side)

**The stream that ran along the build's north face is turned 32 blocks north.** The owner asked for the room: its
water reached the face's own line from x 6587 to x 6870, one block off the wall at the west corner, and the north
side of the build needs ground for the terrain work. The reach is shifted 32 north in the river mask by
`arda_masks.north_turn()` - a translation of the drawing's own band, since 32 is four cells of eight exactly, so
its shape and width are the drawing's, moved - easing in from x 6480 to x 6560, west of the build, so the junction
with the confluence keeps its drawn course. **Measured:** the water's south edge is 29 blocks north of the face
line across x 6587..6666 (32 within a mask cell; a 40-block turn would read 37) and 45 to 93 blocks north from
x 6683 east, where it was already clear; the face line is dry from x 6587 past x 6875, and every column from
x 6440 to x 7090 still carries water, so the band is unbroken through the ramp. **The ground it moved onto** is 2
to 10 blocks higher - the flank climbs east - so the stream's level is still the drawing's and no channel was
carried for it. **The ground is cut:** 1,182 chunks out of `World Gen - Part Deux`
(`tools/chunk_trim.py --box 6440,7120,-3960,-3660 --margin 2 --apply`, the two region files at x 6408..7152 by
z -3992..-3628), backed up under `run/chunk-trim-backup/20261203-055213`; `/tmcity raw 142` replaces the build to
test it. **The bake flag is `--reaches`** now, carrying the fork's redraw and this one together. **Open:** the new
bank has not been seen shaped - the clearance is the mask's - and one more cell (a 40-block turn) is the constant
if 29 blocks of ground reads thin.

## Where we stopped - 3 December 2026 (the fork)

**The arm that runs to Rivendell's mouth is redrawn and its ground is cut for regeneration.** The owner's ask:
shift the split's arm 42 blocks south so it meets the doorway instead of the wall beside it, narrow it from 30
blocks to 15, and drop it to the lake. **Redrawn** in the river mask by `tools/arda_masks.py`'s `fork()` - 30
wide at 6462, -3538 narrowing to 15 at 6586, -3497, with the old course cleared 46 blocks either side of
(6466, -3556) to (6586, -3550) first, or the wall keeps both mouths. Applied with `--fork-only`, because a full
re-bake no longer reproduces the committed masks: the reference has moved on from them (its topography differs
at 2.9M pixels) and a bake would rewrite the whole world. The function is in the bake all the same, so a bake
that is regenerated carries the fork with it. **The level is code, not mask:** `ArdaMap.CHANNELS` holds
`Channel.of(152, 16, 32, {6462, 6586}, {-3538, -3497})` - 152 at the fork, one block of fall per sixteen of run,
144 at the mouth - because the drawn ground climbs from 153 at the fork to 175 at the wall and a channel taking
the drawing's heights would run uphill into the city. The bed is cut under that surface and the corridor is
graded against the water, which is the gorge. **The ground is ready:** 255 chunks out of `World Gen - Part Deux`
(`tools/chunk_trim.py --box 6432,6586,-3620,-3456 --margin 2 --apply`, the two region files at x 6400..6618 by
z -3652..-3424), backed up under `run/chunk-trim-backup/20261203-054810`, so the reach regenerates on load; then
`/tmcity raw 142` replaces the build to test it. **Open:** the fall he described (14 over 56, 1 in 3) is not the
fall his endpoints give (8 over 130, 1 in 16), and what is built is the endpoints; `SHOULDER_*` and the branch's
own `BRUINEN_*` numbers are still the old fork's.

## Where we stopped - 3 December 2026 (Rivendell's site)

**Rivendell has a site again, and it is pinned rather than walked.** The owner stood in the drawn river at the
fork, read the water at 6587, 158, -3544 and set 318 as the most the build's crown may stand: the cut is 177
courses tall, so that is a floor of 142. The anchor is the middle of the build's **front face** - the west
wall, the side the drawn river comes from - because the point of the placement is room: the drawn fork at
6456, -3570 is **131 blocks west of the wall**, where putting the front lake's own middle on the same block
(the first pin, 6453, 142, -3772) left the split three blocks off it. The pin is **6587, 142, -3736** - the
block the cut's lowest course goes on, 192 north of the water he read - and the city stands x 6587..7130 by
z -3736..-3353, lake surface 144, top 318. `Pins.SOURCE` holds the pin, `ArdaMap.CITY_WEST`/`CITY_NORTH`
follow and `PLANTED_FLOOR` is 142 rather than 74; `PLANTED` stays false, so no floor, massif, shoulder or
dale is laid and nothing is cut. **What the drawing says there:** ground of 159 to 283 under the footprint
(mean 211, 14.50M blocks above 142 - sixty-nine a column against forty-three at the old anchor), the ring
thirty-two out at 219 mean and 284 worst, a twelfth of the footprint's 16-block samples wet, and the drawn
river crossing the front face over z -3564..-3512 at 159 to 167, nine blocks north of the build's own mouth
(world z -3503..-3490, dry at 176) and 9 to 23 courses over the lake. **The look owed is `/tmcity raw 142`**,
which takes a height: standing anywhere in Arda it lays the whole cut with its low corner at 142 and writes
nothing else. **Open with it:** the branch's own numbers (`BRUINEN_FORD_X`, `BRUINEN_OUTLET_Z`, the four
course legs and the dale) are still the old west-side fork's and want re-scouting before `PLANTED` goes back
on - `SHOULDER_*` with them, its box now falling inside the cut - and the vale is still drawn to the 554 by
512 footprint of the 584-piece cut while this one is 544 by 384.

## 3 December 2026 - planted for good, and the ground round the city

**Rivendell's ground is on and its old site's passes are off.** The fork's join read as correct in the world, so
`ArdaMap.PLANTED` is true at 6587, 142, -3736: floor 142 over the cut's 544 by 384 footprint, massif at the crown for
96 blocks outside it, the vale past that, and the plaza carried to 6504, -3775. `CityCommands.rouse` and the
`Dressing` job already tick and already ask `planted()`, so nothing new was needed for the city to raise itself; what
was needed was to stop the old site's machinery from running: `BRANCH` is false (the course ran 1,500 blocks west to
5054, -3086), the dale from that ford is not built, and the shoulder box - the 554 by 512 cut's empty corner - is
off, because this cut fills it (5,940 columns at local 176). The valley's rectangle is the cut's now (272 and 192
from the corner, halves the same, where it was 276/277 and 256).

**The arm's join was the one thing that would have broken.** `channelAt` read every drawn channel through `vale()`,
which at the old site held the river down to the vale's floor; at this site the floor is 142 and the arm stands at
150 at the fork, so the apron pulled the arm to 142 - two blocks under the lake it feeds. It no longer goes through
the vale: a drawn channel keeps the drawing's level, and the arm's 150-to-144 fall is `CHANNELS`'.

**The numbers the next session will want.** At 96 blocks out the drawing stands at 155 west, 182 north, 287 east,
249 south; the massif stands at 318 on all four. The cut's own edge is at the crown (local 176) on the east, north
and south and at 258 on the west - so the west is the face the vale shapes and the east is a 31-block fill over a
mountain that was already there. The rim band is about 21.5M blocks of invented rock. The options - the vale, no rim
at all, a crest that follows the country, shelves and talus, and the water gate - are ranked in
`docs/rivendell-state.md`, with what each costs. `/tmtp rivendell` is at 6570, 146, -3497, read off the mask and not
walked. No world was made with the vale on, so none of this has been seen: it is the pieces, the mask and the
arithmetic.

## 3 December 2026 - the plaza is held, and the whole line wants re-surveying

**`Plaza.PLACED` is false.** The planted ground had brought the staging disc with it onto a corner carried over from
the old valley (6504, -3775, the old 5117, -3409 by the same 83 west and 39 north), and the owner has stopped it:
where the Company gathers is his to walk. With the switch off the disc answers no height, surfaces nothing and clears
nothing; `RADIUS` 13, the four-block rim and the hash floor are untouched, and the disc comes back with a new centre
and the one switch.

**The reason is bigger than the disc.** The road and plaza from Rivendell to Glóin's camp at 8229, 180, -3654, and
the builds along that line - the camps, the goblin cave, the shelter - were all surveyed against the old city and
the old route. They are being redone together as one survey, so nothing there should be treated as settled until he
has walked it. `Roads.NETWORK_OPEN` is still false, which keeps the old surveyed legs out of the plan while that
happens.

**Still unverified from the planting:** no world has been made with the vale on, so the massif, the vale's opening to
the arm and the water gate's shelf are the mask and the arithmetic only.

## 3 December 2026 - the water gate surveyed: level, and a road rather than a stair

**What was asked:** a road and stair from the west shelf up to the city's mouth, surveyed from the world rather than
hard-coded, because the gate is the only way out of the planted city and the walk will show how the west face reads.

**What the cut and the map answer.** The mouth is a gap in the cut's west edge at local z 236..247 - world z -3500 to
-3489 - with no piece standing there above the lowest band; the edge either side is world 144 at z -3504, 147 at
-3488, 154 at -3512, 158 at -3480, 163 at -3528, 178 at -3536, 211 at -3464, 239 at -3456. The vale's ground outside
is the floor (142) all the way out to 96 blocks, where the drawing stands at 176. The arm's water is 144 at the mouth.
The one rise is the bank that holds that water: `BANK_REACH` is 12, and a column inside it stands one over the water's
level at the edge, one less for each block out - 145 to 142 across twelve blocks.

**So there is no stair to build at the gate.** A three-block bank over twelve blocks is 1-in-4, and the pass's own
grade (MAX_STEP 0.5, `CUT_FILL` 4 for a road that names its kind) walks it in six blocks of run without leaving the
cut it is allowed. Anything stepped here would be inventing a fall. The west face's real climb is on the flanks either
side of the doorway.

**What was NOT done, on purpose:** no route was written into `Roads.NETWORK` and no pass was added. The gate is
surveyed the way the other roads are - two pins from the world - and the walk is the owner's:
`/tmroad pin <shelf x z> <mouth x z> urban`, then `/tmroad build <minx> <minz> urban`. `TOWNS` is empty, so nothing
holds the road at the city's end; the arm is drawn water, so the plan keeps off it and steps inland if the pins run
too close, and `RoadPlan` starts and ends a leg on dry ground.

**Still open:** whether the bank should carry a quay - three steps down to the shelf at the gate - which is a built
thing rather than a road, and wants the owner's eye before the blocks go down.

## 3 December 2026 - the blend surveyed: the crown stands only on the east and south

**What was asked:** hold the road and work out what it will take to sit the planted city into the country, so that
the stretch from the Last Bridge can be gated to the terrain's finish.

**How it was read.** `ardaSample` with a `box` at eight blocks, one transect down each face, from the drawn country
into the wall: east z -3550, south x 6900, west z -3620 and z -3500 at the mouth, north x 6800. The probe answers
`ArdaMap.sample`, so with `PLANTED` on it is the planted ground and not the drawing.

**What it says, by distance outside the wall.** East: 320 at fifteen blocks, 323 at thirty, 318 at 96, 311 at 200,
298 at 296, 292 at 383 and 248 at 560 - a flat shelf at the roofline, then a thirty-two-block fall over two hundred
and the drawing's own descent beyond. South: 316 to 324 at 2 to 98, then 296, 274 and 263 at 258 to 290, and the
drawing climbing back to 285 at 354 and 294 at 402 - the fall cuts a bench into a hillside that rises again. West:
199 at eleven blocks, 178 at 43, 156 at 60, 154 at 96, and the drawn river's bed at 140 to 142 a hundred and forty
out, then 153 to 171 and 158 to 159 west of it. North: 167 at sixteen, 142 at forty-eight, 149 at eighty, 170 at 96,
195 at 192, 206 at 288, 232 at 464 - a broad valley rising away, no crown at all.

**Why two faces have no rock: `giveWay`.** It walks eight directions to `WATER_REACH` 340 for drawn water, opens the
rock over `MOUTH_RUN` 320, and breaks its walk the moment it looks east of the valley's middle - so the drawn river
east of the city can never open the east, and the drawn mountain has no water in it. The arm runs 239 blocks from
the west face's far corner and the stream clears the north face by 29, both inside the walk, so the west and north
bands are river bank from the wall out. The vale's 21.5M blocks of rim are therefore mostly not laid; what is left
is the east shelf and the south fall, which are the two sides the drawn mountain already stands on.

**The four pieces of work.** (1) The hand-back: the fall ends at a fixed 296 out and `smooth()` arrives with zero
slope, so the ground lies level for thirty-odd blocks before the drawing takes over - fix by ending the fall where
it meets the drawn ground, or by matching the exit slope to the drawn gradient read thirty-two blocks out. (2) The
east crown: `min(crown, drawn + n)`, the crest following the country, which removes a 96-block mesa over a drawing
at 287 and about 37,000 columns of fill. (3) The drape's skirt: where the ground outside is more than twenty-four
blocks below the build's edge, stop filling the sixty-block ring to the roofline and let the build's wall be the
cliff - the north plinth is a hundred and fifty to a hundred and seventy-six blocks of dirt, the west about ninety.
Those depths are an inference from the vale's heights; the ring was measured the same day in the entry below
(138 at the north wall over the opened half, 0 to 1 over the crown, 88 on the west).
(4) Shelves and talus on the fall, four-block steps with a talus at each foot: no rock, breaks the single contour.

**The zone.** All four move ground only inside x 6291..7427 by z -4032..-3056 - the vale's 96 + 200 - which is
4,464 chunks at x 393..464 by z -252..-191, four times the largest trim done so far. A pin inside that rectangle is
on ground the blend moves; the arrival from the Last Bridge is in its south-west, so its last three hundred blocks
are the stretch to hold. Nothing outside the rectangle moves.

**Not done, on purpose:** no source changed and no ground moved. The survey is what the gating decision needs, and
moving terrain under a road being walked is the one thing it must not do yet.

**Still open:** which of the four comes first - the hand-back is the cheapest and the widest, the east crest the
largest single read - and whether the drape's skirt is a `Dressing` change or a `k` in the city's declaration.

**Not seen in a world:** the probe and the arithmetic only; no chunk has been generated with the vale on.

## 3 December 2026 - the ring's plinth measured: 138 at the north wall, 88 on the west, and nothing over the crown

Before any ground moved, item 3 was given a number instead of an inference. The blend survey had priced the drape's
skirt as "a hundred and fifty to a hundred and seventy-six blocks of dirt round the north wall (about ninety on the
west)", and that was the build's edge less the vale's own heights - the ground the ring starts from. What the ring
leaves is `Dressing.join`'s own answer, and it is four rules rather than a subtraction: the cut's nearest filled
column is `wall`; `mound` draws a smoothstep from it to the country over `HEM_REACH` 60; a column below the cap is
cut down to the line from the wall's top to the nearest water's surface (the shore rule, with the water's level
carried to it); and a one-block difference is left as a lip.

**How it was read.** Two sources, no world. The ground the ring starts from is the probe's own: `ardaSample
-PprobeArgs="map 6527 -3796 7191 -3292 1 build/tmp/ring1.bin"`, a metre-block raster of the vale and its ring, with
the ground and the water's level in it. The wall is the cut's: the highest non-air block in every column of the 222
pieces that touch local x < 192 or z < 192 of `rivendell.parts` - the edge rows `held` clamps to, plus the cells
`holes` propagates - as world y = 142 + local y. `build/tmp/plinth.py` repeats the rule chain over both, and the
distance to the nearest water is the game's two-sweep chamfer (Chebyshev), which is what `mapWater` computes.

**What it leaves.** North: the cut's edge is 286 to 318 over 546 wall columns, and 277 of them stand more than
twenty-four over the ground outside. The fill, median over every column at that distance, is 138 at the wall, 134 at
4, 118 at 8, 105 at 12, 94 at 16, 70 at 24, 45 at 32, 33 at 40, 17 at 48 and 0 by 60 - 17,483 columns and 1,009,555
blocks, deepest 156 at 6580, -3784. Over the 269 columns where the vale's crown still stands (x 6850..7131) it is 0
to 1, so the northern plinth is the opened half of the face and the other half is already the ground the city stands
on. West: the edge is 144 to 318 over 384 columns, 301 more than twenty-four over their ground; 88, 80, 73, 68, 61,
51, 36, 20, 9 and 0 by the same steps - 19,188 columns and 797,100 blocks - with 396 columns in front of the water
gate opened as the outflow instead (the ground cut out to the water at 144) and nothing filled there. Both faces the
fill takes water with it: 1,371 columns of the north stream go under it, the fill standing up to 45 over a surface at
159, and 10 on the west, because a mountain is not exempt from the river it is planted over - the same rule the
owner gave for the city's outflow.

**What it changes.** Item 3's fix - where the ground outside is more than twenty-four below the build's edge, let the
wall be the cliff with a twelve to twenty-four block shoulder at its foot - engages on 277 north wall columns and
301 west ones, not on four faces. The east and south already stand their ground at the wall (the ring fills a column
or two there), so they are not this item's, which the survey had suspected and the ring now says. The plinth's price
as it stands is 1.81M blocks of fill on those two faces together, and the fill is what a `k` would replace.

**Checked:** the probe and the cut's own pieces, with `Dressing`'s rule chain repeated over them; not modelled are
`wander`, the country `bank` cut, the `stray`/`drain` pools and the `sloped` retest, so the totals are a few columns
either way. **Not seen in a world:** no chunk has been made with the vale on, and no ground moved - the arithmetic
and the probe are the whole of it.

## 3 December 2026 - the vale's massif reads the Imladris biome, not the Trollshaws'

**What was asked:** make sure the Imladris biome is layered over Rivendell. It was, over the floor only.

**What the code did.** `ArdaMap.valley()` set `Country.IMLADRIS` for columns inside the floor's rectangle - the city's
own 544 by 384 footprint - and left `country = ground.country()` for everything outside it, which is the drawn
Trollshaws. But the ground out to `VALLEY_RIM` 96 is not the drawing's: the massif stands at the city's crown from its
walls, climbs to a ridge that wanders in and out, and only past that ridge does `valley()` blend back to the drawn
country over `VALLEY_FALL` 200. So the band the drape shapes - its 60-block ring - and every block between the walls
and the crest read the Trollshaws: their grass, their surface rules, their spawning, on ground no column of the
drawing made. The biome was right where the build covers it and wrong everywhere it shows.

**What changed.** One line in the flank branch: the country out to the ridge is `IMLADRIS`, and past it still the
drawing's. The border is therefore the crest, which is the line the code already calls the hand-back. `Country`
drives the biome (`Sample.biome()`), the surface rules are keyed on the biome, and spawning and features follow both,
so nothing else needed changing. **What it moves with it:** `ArdaSurvey` refuses a column whose country is not the one
being surveyed, so a walk in from the Trollshaws now stops at the crest rather than at the wall, and that is the
country `Sites` writes down; up to 215,040 columns of the vale's 736 by 576 ground take the new country before the
ridge's rounding.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0. **Not seen in a world:**
no chunk has been made with it, and the column count is two rectangles' arithmetic rather than a sampled map.

## 3 December 2026 - a pier is read as the line it stands over: the west path's mouth leaves at 197

**What was asked.** A photograph of the west face at 6589, 197, -3465, where the city's own path leaves it: cobbles
meeting a grey pillar with a second tall piece beside it, the country sixty blocks under. Could the drape keep the road
flat instead of that pillar and the bit beside it? The rule he gave: cap at the wall's own line where the held column
stands eight or more over its neighbours along the wall, and feed that line to `tall`/`crest`/`mound`.

**What the cut says, and why the obvious reading does not work.** `build/tmp/pillar.py` reads the cut's tops round the
mouth. The path is a 197 ledge behind it - the whole row at z 270, from local x 3 at z 271 and x 4 at z 272 - and the
cut closes the mouth with its own stone: 210 at x 0..2 for z 271, 211 at x 0..3 for z 272. The west face beside it is a
staircase, 150 at z 250, 197 at z 270, 210 to 213 over z 271..274, 221 at z 275, 260 at z 288, so eight-to-fifteen
block risers are the face's normal shape and the mouth is not a notch in the run at all - the path runs *behind* the
staircase. Read for the step alone (the rule as stated), the caps land on 52 of the 1,309 edge columns, and every one
is a riser: one 8-to-21 block notch per riser along a face whose fill is a 60-block cone, which is a crack in the
hillside rather than a mouth. It also fixes nothing at the mouth, because the pier's lower neighbour is one column
wide: the 211 at z 272 stands one block over the 210 at z 271 and is not a post by that test, so the pillar would only
have narrowed.

**The rule as it went in** (`Dressing.edgeLine`, `Dressing.post`, `HEM_POST` 8, `HEM_PIER` 4). A column of the box's
four faces is a pier when three things hold: it stands `HEM_POST` over the lowest edge column within `HEM_PIER` blocks
along the face's run (the wall steps down beside it), it stands `HEM_POST` over the build's own top within `HEM_PIER`
columns inside it (the edge is an end stone and not the build's own thickness), and the opening it stands over is at or
over that wall's line (a step down to a shelf, not a hole into a hollow). Its line is the opening's own, and `join`'s
`wall`, `tall`, `crest` and `mound` all read `edgeLine` instead of `outline`, so the shoulder eases from the opening
rather than from the stone. `join` also takes the pier's line after the ground read, so the stone standing on the
pier cannot put the old height back. A column off the four faces - a corner, or a hole inside the footprint - is left
at its own height: a corner belongs to two runs and to neither, and an interior hollow's rim is the city's own cliff.

**What each test is worth, measured over the cut's own tops** (`build/tmp/post.py`): the step alone, 52 columns; the
step and the thinness, 45 (the south face is the city's own crown at 316 with its floor thirty blocks under it, so
without the shelf test its whole outer edge reads as a mouth and the fill would come down to 282); all three, 26
columns, drops of 8 to 14, one column apiece, and the mouth is two of them.

**What it leaves at the mouth.** z -3465 and -3464 read 197, so the ring fills 50 and 49 blocks where it filled 63,
and z -3463 reads 202: a three-row shelf at the path's own level, with 202 one row further on. The 210 and 211 stone
is inside the footprint and is the cut's own, so it stays and the drape only stops filling over it. **A way through
it is the road's** - a corridor through three columns of the cut - and the road is on hold, so nothing here touches it
or `Roads.java`.

**Re-dress, not regeneration.** At 197 the column stands 13 over its wall, so `join`'s cut branch (`bank`,
`BANK_BLOCKS` 3) carries the standing fill down to the new line on the next pass over the strip.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0, and the rule repeated
over the cut's tops in `build/tmp/post.py` for every count above; not modelled are `wander`, the shore rule and the
`sloped` retest. **Not seen in a world:** no chunk has been made with the rule in, and every number is the cut's tops
and arithmetic.

## 3 December 2026 - a second ford is written down: the drawn river west of the vale at 6,260, -3,407

**What was asked.** Four photographs of the two banks of the river west of Rivendell's vale on 3 December 2026 -
the west bank snow at 148 with ice at 6,245 on 145, the east bank coarse dirt at 147, the water at 145 between them
- and one question: wire a ford at this location.

**What the drawing says** (`ardaSample -PprobeArgs="box 6235 -3407 6285 -3407 1"`): the marked channel runs 6,245
to 6,275 at z -3,407, thirty-one columns of water at 145 over a bed of 134 to 141, `HITHAEGLIR` on both banks and
river between. The middle block is 6,260: fifteen columns to each bank.

**What went in.** One row in `Ford.SITES`, beside the Greenway crossing:
`new Site("ford_6260_-3407", 6260, -3407, Direction.Axis.X, WIDTH, DEPTH)`. Nothing else - the shape is the
signed-off one and is not retuned river by river, and the axis is `X` because the walk runs east and west over a
channel that runs north and south. The table's javadoc carries the crossing and where its numbers came from.

**What it reads** (`ardaFord -PprobeArgs="6260 -3407 x 7 1"`): water 145, 31 columns from 6,245 to 6,275, crown
144, the fan on the +z shoulder; 813 columns and 4,473 blocks, 138 of them the fan's sediment; the walk on 281
columns one course under the surface and terraces at 3, 5, 7 and 9 below it; the mix cobble 1,156, andesite 1,132,
stone 744, mossy cobble 527, tuff 434, gravel 171, sand 84, with 157 waterlogged stairs and 57 slabs at the lips.
The channel is 31 columns wide against the Greenway crossing's 41, its beds 4 to 11 under the surface against that
one's 10 to 11.

**When it comes up.** `Ford.onServerStarted` raises every entry the world does not hold in `fords.txt`, so the next
start of the owner's world lays it - the ground at 6,260 is already generated, and the shoal raises blocks through
`setBlock` on it. **Not seen in a world:** no block has been laid, the numbers are the drawing's, and a save's own
grading moves a bed by a course or two. One thing the photographs show and the drawing does not: the first column
of the crossing is frozen (ice at 6,245, 145), so the shoal's west end stands under ice rather than in open water.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0. Changed:
`faction/Ford.java`, `CHANGELOG.md`, `docs/next-up.md`, this file, `docs/rivendell-state.md`.

## 3 December 2026 - a road wades a written ford instead of bridging it: both crossings now

**What was asked.** The owner added the leg that comes down to the new ford - 6,205, -3,407 to 6,290, -3,407 - and saw
it bridged, and asked for the roads to cross on the ford instead: this leg and the Greenway's at 1,321, -1,762.

**Why they were bridged.** `RoadPlan.sections` cuts every run of drawn water out of a leg and stands a
`Route.Crossing` on it, and `Roads.water` answered `Wet.SPAN` for every crossing. The `Wet.FORD` lane in
`RoadCommands.carry` - surface at the survey's walk, stone down to the bed, water left standing - had no producer at
all, so a ford was invisible to the planner: water was water, and a thirty-one column channel is well inside
`MAX_SPAN` 96.

**What went in.** `Ford.water(x, z)`: a column of a written ford's own footprint - the walk's half-width, the
shoulder and the fan either side, and `CROSSING_REACH` 64 along the crossing - answers the ford's walk, the drawing's
water at the ford's middle less the walk's depth (144 on 145 at 6,260; 69 on 70 at 1,321). `Roads.water` asks that
first, so the answer is the water's rather than a road's. `RoadPlan.sections` keeps a run that meets a written ford
as its own section - `<leg>_ford_<n>`, between the two dry columns, no pieces - instead of a span, and asks before
`crossing`, so a ford too wide for `MAX_SPAN` is still a ford. `RoadCommands`' descent gained `stand(ground, x, z)`:
a water column a ford covers is the shoal's crown, so the walk goes down the bank onto it rather than stopping at the
water as it does at a span; and `carry` lays a ford's crossing in `FordShape.deposit`'s own top course rather than
the country's grass and path.

**The new leg is planned straight.** Searched, it met water four times - 6,270, -3,431; 6,276, -3,411; 6,248, -3,382
and 6,265, -3,378 - because the walk crosses a channel wherever the toll is cheapest, and none of those runs was the
ford. `Roads.Named`'s `straight` flag, which the Last Bridge leg already carries, plans it as the line between its
ends, and that line passes over 6,260. Its id named a far end it does not have; it is
`planned_6205_-3407_6290_-3407` now. `RoadProbe` grew the word `straight`, because the flag is what decides a ford
leg and a probe that cannot try it cannot answer for one.

**What the plan reads** (`ardaRoad -PprobeArgs="6205,-3407,6290,-3407,straight"` and the Greenway leg the same way):
6,205 -> 6,244 road, 6,244 -> 6,276 the ford, 6,276 -> 6,290 road; and 1,321, -1,795 -> -1,783 road, -1,783 ->
-1,741 the ford, -1,741 -> -1,732 road. The Greenway ford's section is exactly the two banks the table has held since
November, and the new one is the channel 6,245..6,275 with a bank column either side.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0, and the two plans above.
**Not seen in a world:** no block has been laid, the walk height is the drawing's at the ford's middle rather than
the save's, and a world that already laid either leg holds the bridge or stone bar it laid - a planned road is
planned once - so it wants `/tmroad forget` and a re-plan to walk the ford. Changed: `faction/Ford.java`,
`faction/Roads.java`, `faction/RoadPlan.java`, `faction/RoadCommands.java`,
`tools/sampleprobe/com/greatorator/tolkienmobs/faction/RoadProbe.java`, `tools/sampleprobe.gradle`, `CHANGELOG.md`,
`docs/next-up.md`, `docs/arda-roads.md`, `docs/rivendell-state.md`, this file.

## 4 December 2026 - the staging plaza is sited at 6513, -3712

**What was asked.** The owner marked the middle of the plaza in the vale west of the city and sent the coordinate with
the block he stood on: 6513, 156, -3712, crosshair on the dirt under his feet.

**What the drawing says** (`ardaSample -PprobeArgs="box 6498 -3712 6528 -3712 1"`, and the same line down z): 157 on
the column he stood on and 156 on every column either side out past the disc's rim, `IMLADRIS` and dry; north to
-3,700 four columns read 155; east it climbs toward the cut - 158 at 6,530, 162 at 6,536, seventeen and twenty-three
blocks out, past `RADIUS` 13.

**What went in.** `Plaza.PLACED` true and `CENTRE_X`/`CENTRE_Z` 6513/-3712, with the class note and the rim's note
re-read from the probe. The shape is the signed-off one and is not retuned site by site: `RADIUS` 13 (twenty-seven
across), `RIM` 4, `INNER` 6, the hash floor. **Where it stands:** 74 west and 24 north of the planted cut's corner at
6587, -3736, so the disc is in the vale outside the west face rather than inside the walls.

**When it comes up.** `heightAt` and `surface` are read while the ground is made, and `clear` on chunk load, so a
chunk made after this build carries the disc's floor and its surface and every chunk takes the wood off the disc's
footprint as it loads. A chunk already generated keeps the ground it was made with.

**Not seen in a world:** the height, the surface and the rim are the drawing and the arithmetic. The photograph he
sent is the ground the disc is cut on, not the disc. **One course to expect:** his world reads 156 on the block he
stood on where the drawing reads 157 on that column, so a disc cut in a fresh chunk stands one above the ground the
photograph shows - the rim's ease carries it back down over four blocks rather than stepping.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0, and the two transects
above. Changed: `faction/Plaza.java`, `CHANGELOG.md`, `docs/next-up.md`, `docs/rivendell-state.md`, this file.

## 4 December 2026 - the owner's walked coordinates: the towns' jumps and their stones

**What was asked.** The blocks he has walked so far, one list, with `town` meaning both the jump and the fact that it
is a town, and `milestone` meaning where that location's travel stone goes. More will come as the roads are reworked.

**Where each kind of block lives - and why they are three tables, not one.**

| what | table | why that one |
|---|---|---|
| the jump a town answers | `Marks.VISITED` | it is the block a caller means: `/tmtp` reads a mark before a pin and before a place, and a mark never moves a build |
| the block a build is planted from | `Pins.SOURCE` | the corner of a cut or a template - the wrong end of the same building, and the one the world raises it on |
| a milestone | `<place>.stone` in `Pins.SOURCE` + a `Sites.STANDING` row | the stand names the stone and the pin is where it stands; a world that already stands its towns gets the stone without a rebuild |

**What went in.** Twelve lines are read by something now. Jumps: Hobbiton 1,056, 85, -2,721 (was -150, 67, -382, the
village the re-base moved away from); Bucklebury 1,383, 98, -3,184 (new); Bree 2,276, 131, -3,322 (new); the Forsaken
Inn 3,411, 153, -2,740 (new); Rivendell 6,591, 198, -3,465 (was the mask's shelf at 6,570, 146, -3,497, which was read
off the mask and never walked); Weathertop 3,243, 182, -2,812 (new, on the cut's crown rather than the name pin's 146);
Gundabad 5,578, 190, -6,833 (unchanged - it was already his block). Milestones: Hobbiton 1,099, 81, -2,524 in
`ArdaMap.hobbitonMilestone` (was the old village's paving at -503, 47, -314); Bucklebury 1,483, 93, -3,225; Bree 2,031,
124, -3,374; the Forsaken Inn 3,480, 153, -2,747; Rivendell 6,881, 212, -3,512 - the last four as new `STANDING` rows.

**What was held back, and why.** Michel Delving's town block and milestone are Bree's numbers to the digit, and
`micheldelving` is not in `Places.CATALOGUE` at all - so writing either would put a jump and a stone on Bree's ground
under another town's name. Nothing is written for it; `docs/builds.md` holds the line as given and the two things it
needs (a corrected walk, then the catalogue entry and its two keys).

**Gundabad's stone stays where it is.** The facade's ammolite is at 5,584, 190, -6,830, six west and three north of the
block he named; `Stones.stone` refuses a second stone of the same name within 24 blocks, and a stone standing on the
jump's own block would teleport a caller into a solid one, since `/tmtp` lands on the point as given.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0, `git diff --check` clean,
no lone LF. **Not seen in a world:** no stone has been stood and no jump taken. The blocks are his; the seating, the
24-block rule and the arrival y are the code's own arithmetic.

### Michel Delving, on its own blocks - the same night

The first list gave it Bree's town block and Bree's milestone to the digit, and `micheldelving` was not in
`Places.CATALOGUE`, so the whole town was held back: a jump written then would have put a caller on Bree's ground under
another town's name. The corrected line came the same night.

| | | |
|---|---|---|
| jump | 143, 100, -2746 | `Marks.VISITED` `micheldelving` |
| milestone | -34, 104, -2746 | `Pins` `micheldelving.stone` + `Sites.STANDING` |
| the cut's corner | -40, 104, -2740 | `Pins` `micheldelving`, untouched - 183 west and six south of the jump |

**What it needed beyond the two blocks:** a `new Name("micheldelving", Alliance.WEST, false)` in `Places.CATALOGUE`, a
row in `Places.TOWNS`, and `place.tolkienmobs.micheldelving` with its `.line` in both language providers - a town a
board may point at and a banner may name, which is what "town" in his list means. `Places.standTowns` draws the circle
at the mark rather than the pin, so the banner is centred on the block he walked.

**Checked:** `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exit 0, `git diff --check` clean,
no lone LF. **Not seen in a world.**

### The wall north of the vale - 4 December 2026

The owner walked into a 130-block face at 6,795 / 213 / -3,869, east of him at x 6863, and asked what made it and
whether it could be fixed. Two pictures: the face itself with `6863 214 -3861` on the debug screen, and the same wall
seen from the floor of the canyon, `tolkienmobs:hithaeglir` round about.

**What the world has.** `tools/world_height.py` against `run/saves/Rivendell Generation` (`tolkienmobs:arda`), on the
line z -3,870: top block `snow_block` at 167..174 from x 6,700 to 6,856, then `stone` at 306..315 from x 6,860 east.
`WorldScan slice` at y 214 puts the face between 6,862 and 6,863 and shows it running the whole length of the
window. Not a chunk seam (it is not on a 16-block boundary) and not old ground beside new: the drawing answers the
same step, 176..190 west of 6,863 and 296..298 east, with a 14-block step at 6,860 just in front of it.

**Why it is there.** `ArdaMap.giveWay` walks eight directions out from a column to find drawn water, and it carried a
guard: a sample east of the valley's floor middle (`VALLEY_X`, x 6859) abandoned the whole direction (`break`). The
guard's reason was real and is in the old comment - giving way to the drawn Bruinen on the valley's east side brought
that flank down to the river. But a half-plane through a river that crosses it is a face: at x 6863 only the due-west
ray survives (its 4-block sample lands on 6859), and at 6864 no ray survives at all, so those columns find no water,
get no carve, and keep the massif's crown. That is the 106-to-130-block step, exactly where the guard's arithmetic
puts it, and it is why the drawn Bruinen east of it lies under a flat 318 crown with the water showing through only
in the patches where a column still found a ray.

**Two experiments, measured.** Dropping the ray instead of the sample (`continue`) is not enough: over
x 6,600..7,100 by z -4,000..-3,700 the steps of sixty blocks or more fall from 271 to 224 and the worst merely moves
east to about x 6,928, where the eight-ray walk stops finding the western water inside `WATER_REACH` - the same face,
relocated. Removing the guard is the one that works: 271 to 27, the steepest remaining 176 blocks at x 7,100, z
-3,740, which is the city's own floor edge under the build's wall (as is the 46 at z -3,352 and the 33 at x 7,128).
The drawn river now runs open through the massif on the east side too, with the bank climbing away from it on
`mouthRise`'s 320-block curve.

**What changed.** `ArdaMap.giveWay` has no half-plane any more. The comment in its place says what the guard did,
what it cost, and what was measured, so the next hand does not re-add it.

**Checked:** `compileJava` exit 0; the drawing probed before and after over the same window, and the wide window
6,000..7,700 by -4,600..-2,900 (12-block step) probed after - 114 steps of sixty or more, all at the floor's edges
but for a handful of 60-to-78s at the massif's east skirt, x 7,140..7,200. City floor inside the footprint still 142
at every sampled column. **Taken out of the save:** the owner asked for the ground over it to be made again, so on 4 December
`tools/chunk_trim.py` took the chunks out of `run/saves/Rivendell Generation`, `tolkienmobs/arda`: x 6,784..7,439 by
z -4,032..-3,745 (the wall and the buried river north of the city) and x 7,136..7,439 by z -3,744..-3,599 (east of
it) - 1,020 chunks across region, entities and poi, backed up under `run/chunk-trim-backup/`. The city's own
footprint and its north wall chunk are untouched, and the tool's read-back check ran on every rewritten file.
**Not seen in a world:** no chunk has been generated since; the wall stands until new
ground is made, and the change cannot reach a chunk that already exists.

### The Ford of Bruinin -> Rivendell road waits for the city - 4 December 2026

The owner's ask: the road section he has labelled `Ford of Bruinin -> Rivendell` should only spawn once Rivendell is
fully raised. Said once before that as "the last bridge to Rivendell", which is how the first pass read it as the
crossing's own ford.

**The first pass was the wrong end of the pair and was taken back out.** It gated `ford_6260_-3407` itself
(`Ford.AFTER_THE_CITY`, skipped at the start while `CityCommands.complete` was false, raised by the band hand) and
that is now gone: `Ford.java` and `CityCommands.java` are as they were before it, and the ford raises at a world's
first start like the one south of Hobbiton. A ford is the river's; the road onto it is the city's - the owner meant
the road.

**What is in place instead, and it is one line.** `Roads.BUILDS` names
`tolkienmobs:roads/planned_6514_-3723_6552_-3838` -> `rivendell`, the section being the `/* Ford of Bruinin ->
Rivendell */` entry in `Roads.NETWORK`. Everything else was already there: `Roads.waits` holds a road of a build's own
while `TownHalls.waits(level, "rivendell")` is true (`!CityCommands.complete`), `RoadCorridor.mayBegin` refuses such
a section from the chunk load and from the player look, and the look asks again every second - so the road grades
itself from its own ground the moment the last band of the cut is down, with nothing typed. `buildOf` matches the
section's own id and any `_2`/`_bridge_n` cut of it, so every piece of the leg waits, not just the first.

**A side effect worth knowing:** `Roads.build(route)` answers `rivendell` for this road now, so forgetting the road at
the city clears the city's own road flag and stops its passes with it - which is what "the city's road" means.

**Checked:** `compileJava` exit 0, `git diff --check` clean, no lone LF. **Not seen in a world:** no band pass and no
start were run; the hold is read from the code, not watched.

## The caves' new ground - 4 December 2026

The goblin cave and its shelter camp stand in the northern massif of the Misty Mountains, both ways in facing west:
the door at 7,179, 265, -3,988 and the camp's mouth at 7,222, 275, -3,978, its corner at 7,222, 275, -3,990. The pins
are in `Pins.SOURCE`, the goblins jump in `Marks.VISITED`, and the heading is `GoblinCave.FACE` rather than a reading
of the ground - at this pin the steeper bank is north, so the old reading would have cut the cave a quarter away from
the face the owner chose. The camp's template was turned a quarter in the file itself, so the game lays it unturned:
`shelter_cave.nbt` is 21 by 24 with its mouth on the west face, `Sites.DOORWAYS` names the column (0, 12), and the
mouth's block is the one the old north face's door named.

**Not seen in a world:** the pair has not been raised since the move - no cut, no placement, no walk - so the shelf's
ground under the door and the ridge the cut runs into are read from the drawing, and the turned template has been read
back from its own file rather than seen standing in Minecraft.

## The camps' stones and Glóin's ground - 5 December 2026

The owner walked the full list again - Elladan's camp and its stone, Barachen's camp and its stone, the wood ruin, the
four crags, Glóin's camp, the goblins and the shelter camp, the six towns with their stones, and Weathertop - and it
was nearly all already right, including the two camps and four crags he had doubted. Three numbers were not, and are
in the source now.

**Glóin's camp was 44 blocks out in y.** `Pins` and `Marks` had 180/181, which was the drawing's reading before the
camp was ever stood; the Mod Test save has grass at 224 on the corner column and coarse dirt at 223 under the fire.
The pin, the `.end`, the `gloin` name and both marks are 224 now, with the `.end` at 223 - the air over the cobbled
step outside the wall. The seat measures its own ground, so the build was never in the air; the jumps were.

**The two camps' stones are pins.** The stones he walked stand at 4,643, 117, -3,315 (Thorenhad) and 4,813, 120,
-2,888 (Barachen's fire), both west of the door; `Sites.stoneAt` had been measuring its own spot beside each door,
two blocks out and one aside. `Sites.stoneAt` now reads a `<structure>.stone` pin first, replacing a marker left
under it, the way the towns' `STANDING` stones already work. No `.stone` pin exists for any other building, so
nothing else moves. `Sites.isStructure` has `.stone` in its role list now, beside `.keeper`, `.body`, `.end` and
`.road`, so a stone key is never read as a building.

**The rest of the list:** the goblins jump is 7,177, 266, -3,987 (the snow shelf two west of the door, walked, in
place of the drawing's block five west); the shelter camp has a mark at 7,220, 275, -3,978, the ground outside its
mouth - its pin is the cut's own corner, which is rock; and the third crag's mark is 117, his feet one over the
marker its road ends on, which keeps 116. Every other number in the list matched what was written.

**Checked:** `compileJava` exit 0, `git diff --check` clean, no lone LF. **Not seen in a world:** the stones are not
standing at the new pins yet - they stand the next time a player comes within reach of either camp, which is also
when an old world catches up its stone - and no jump was taken. The terrain faults at the river fork and the city's
north skirt are still diagnosed and untouched. Gundabad is the next walk.

**Glóin's camp itself is still to be scouted** - the owner corrected the record on 5 December: the 8229, 224,
-3654 in his list was not a new placement, so the 224 put in above is only the ground at the old column (the Mod
Test save has coarse dirt at 223 and grass at 224 there). Its pin, `.end`, `gloin` name and both marks move
together when he walks the real spot; nothing else about the camp was changed.

## The stalled Last Bridge stretch, and the posts in the trees - 5 December 2026

Two faults the owner found walking chapter one.

**The road to the Last Bridge would not lay.** The log has it begun from the ground at 4,984, -2,840 on 4 December,
bent through its four recorded points, and then nothing - and a minute later the owner forgot it. The pass was not
refused: `RoadJob.head()` reports the end the ask came from while a road is being searched, and `RoadCorridor` only
steps a pass whose head chunk is loaded. Begun at the bridge, its search ran from the Bree end, the player left the
bridge for Thorenhad, that chunk unloaded, and the search was never stepped again. `RoadJob.loaded` now lets a search
step while any of its recorded bends or either of its ends is loaded; only a grade keeps the head gate, because only
a grade writes, and it writes where the head is.

**The posts were on treetops.** Not because the hardened leaves are untagged: they have been in `minecraft:leaves`
since 15 November and the generated tag ships all nine of them, so a chunk made after that reads its ground under a
hardened canopy correctly. A chunk keeps the heightmap it was generated with, though, and the Trollshaws' woods
predate the tag - so the stored no-leaves height is the canopy, `SignPosts` planted its plinth there, and the
once-only rule kept it there for ever. `SignPosts.topAt` now walks down through `RoadPaint.cover` (leaves, logs,
replaceable plants, vine, snow) to the first block that is ground, for the verge search and for the existing-post
check alike, so a post lands beside the road whatever its chunk's heightmap says. Posts already standing in old
canopies stay where they are; there is no rule that moves a planted post.

**Checked:** `compileJava` exit 0, `git diff --check` clean, no lone LF. **Not seen in a world:** no pass was stepped
and no post planted after the change. The road's own note was written mid-search, so the world should ask for that
section again and the search should now finish wherever the owner meets it.

## The towers north-east of Rivendell - 5 December 2026

The owner reported one-column towers 70 to 80 blocks high on the ridge north-east of the vale, along the line from
7,136, -3,888 to 7,176, -3,928. `giveWay` was walking eight rays out from the column four blocks at a time and taking
the first `ArdaMasks.river` sample each ray met. A channel thin enough to run diagonally between two of those samples
was missed outright for some columns; a column that found no water kept the massif's crown, while its neighbours - whose
rays happened to cross the channel - came down the `mouthRise` cone to the water. The probe showed the fault exactly:
299 at the tower columns against 214 beside them, a largest 4-block step of 83 blocks, and rows that alternated between
about 292 and 220.

**The run is a field now.** `buildRiverRuns` seeds every drawn river column in the vale's window at four-block samples
(the window is the floor rectangle plus `VALLEY_RIM`, `VALLEY_FALL` and `WATER_REACH`, so it reaches past where the vale
can cut), grows the distance out from the seeds two sweeps, and carries the nearest seed's water level with it; the
seeding reads the mask's river cells and the eight cells about each, because a cell is eight blocks square and the
drawing's edge is read between pixels, so a channel crossing a cell's line is still found. `riverRun` reads the field
between samples and `riverRunLevel` takes the nearest sample's level; `giveWay` takes the smaller of that run and the
branch course's exact distance. The field is built once under `BRUINEN_LOCK` like `riverBanks`, and `liftTo` drops it
with the banks, since a raised world changes the drawn water's level. `mouthRise`, `MOUTH_RUN`, the ribs and the seam
are untouched - only where the run comes from changed - and the branch's own course is still measured exactly.

**Checked:** `compileJava` exit 0, `git diff --check` clean, no lone LF. Probed before and after over box 7,100 -3,930
to 7,210 -3,860 step 4: maximum height 299 to 238, largest 4-block step 83 to 4. The recorded tower line reads 216,
216, 217, 218, 220, 223 (was 299, 296, 293, 292, 291, 293); z -3,904 reads 216 to 226 (was 216, 292, 219, 292). A
1,200 by 1,100 window over the vale (step 8) has no step over 40 blocks outside the city's floor edge and the drawn
river's bank - the city's east wall at 7,124/-3,356 is still the floor at 142 beside the massif at 317, which is the
floor's own edge under the walls and not new. **Not seen in a world:** nothing was loaded and no chunk was generated;
the numbers above are the probe's arithmetic. The city's north skirt and the river-fork fault are still diagnosed and
untouched, and Gundabad is still the next walk.

## The wall north of the city - measured, and not changed - 5 December 2026

The towers north-east of the vale are fixed (`ba7d5b55`, above). The owner's other fault, the flat wall north of the
city, is the vale's own shape: `MOUTH_RUN` is still 320 and the cone, the ribs and the seam are as they were. What
follows is the measurement, so the next hand does not spend an afternoon on the direction that makes it worse.

**What the wall is** (`ardaSample`, one block a step, z -3,736 to -3,900 at x 7,050 and x 7,100): the floor's own
column at the north wall is 142; two blocks outside it the apron stands 223 at x 7,050 and 234 at x 7,100, a face of
81 and 92 blocks at the cut's edge, and it runs on north, easing from 223 down to 193 at the drawn river's bank on
z -3,820 and from 234 to 207 on x 7,100, where the line never meets the water. The crown stands at 318 east of both,
so the apron is also 95 and 84 blocks under the crown, and the "flat wall" is that apron's face at the floor's edge
with the shelf behind it. Beyond the river the ground is 199 at z -3,900 and 204 to 207 by z -3,936 and -4,032. An
eight-block scan of the vale finds no other step over 20 blocks north of the city: the two that are there are the
floor's own edge, 142 against 220 to 238 across z -3,736, and the river's bank, which reads 58 between a bed of 143
and a bank of 201 at x 7,084, z -3,844 - the channel is 46 blocks deep under water at 188.

**Shorter is the wrong way.** `MOUTH_RUN` was patched to 200, 160 and 120 in turn and probed on the same two lines,
then the source was restored byte for byte (`build/tmp/mouth_run.py`; the pristine copy is
`build/tmp/ArdaMap.orig.java`, sha 45f34f1df7875d25, `git diff` clean and `compileJava` exit 0 after the restore):

| `MOUTH_RUN` | apron 2 out, x 7,050 | x 7,100 | under the crown, x 7,050 / x 7,100 |
| --- | --- | --- | --- |
| 320 (committed) | 223 | 234 | 95 / 84 |
| 200 | 251 | 271 | 67 / 47 |
| 160 | 272 | 295 | 46 / 23 |
| 120 | 304 | 318 | 14 / 0 |

The apron at x 7,100 reaches the crown exactly at 120 - the city's rock skirt flush with the ground and buried - and
the fall from the wall to the bank at x 7,050 steepens from 30 blocks to 110 over the same 82 (0.37 a block to 1.34),
while the bank's own 193 is the water's line and does not move. **Nothing was kept.**

**What would soften it, neither chosen nor built:** a longer `MOUTH_RUN`, which lowers the shelf instead of raising it
- the same two lines at 400 and 480 would say how much - or the crest following the drawn country
(`min(crown, drawn + n)`, option 3 in `docs/rivendell-state.md`), which takes the crown down over the north rather
than moving the apron at all. The owner has the table and has not chosen; the code is where it was.

## Where the vale's fixes can be seen - 5 December 2026

All three of the vale's recent fixes are generation passes - the guard's removal (4 December), the run field and the
towers (5 December) - and a chunk keeps the ground it was made with, so what a save shows is decided by which of its
chunks were cut out. `Rivendell Generation` has already had the ground over the wall and the river taken out of it:
`tools/chunk_trim.py` removed x 6,784..7,439 by z -4,032..-3,745 and x 7,136..7,439 by z -3,744..-3,599 on 4 December
(1,020 chunks across region, entities and poi, backed up under `run/chunk-trim-backup/`), so that window regenerates
from this build the next time the save is loaded - the towers' ridge and the x 6,863 wall should come back as this
build draws them, with no new world needed for that stretch.

**What the trim does not cover:** the city's own footprint and its north wall chunk, and the nine blocks of apron
between them and the trim (z -3,744 to -3,736), which are the wall's near face at the floor's edge; the vale's east,
south and west; and the rest of the save. So the apron right beside the city stays as that save made it, and a
**second world** made from this build is the only way to see the whole face - recommended as an addition, with the
old save kept beside it rather than replaced, at the cost of walking chapter one again. **Not seen yet:** no world
has been made from this build, so every number above is the probe's arithmetic, not a view; when one is made, the
look owed is the north wall's apron (x 7,050 and 7,100, z -3,740) and the towers' line (7,136, -3,888 to 7,176,
-3,928), which the probe now reads 216 to 223 where it read 299.

## The arrival, the banners and the words - 5 December 2026

**`ArdaMap.hobbitonGate()` was the old village's crossing, and that is what the portal was still doing.** The portal out
of the overworld reads that one constant, and it had not moved with the Shire: it was (-470, 43, -123), the gravel of
the village walked in Progress Check 3, 2,869 blocks south-west of the village the 26 November cut raised by the pond.
A test doorway on 5 December put the owner there. It is **1095, 81, -2528** now, which is the block he stood beside:
his own feet were 1096.7, 81, -2528.35, and since a doorway is two wide the portal is built on the block west of him
and the traveller steps out at 1096, 81, -2528.5. The block is inside the village footprint (x 866..1417 by
-2917..-2449) that the pass clears, so a village raised by that pass cannot bury the doorway it arrives at. The same
constant is `Places.ANNOUNCE`'s `hobbiton`, so the Shire's banner still fires as a traveller steps out.

**Why the walls and the banners could disagree at all.** `Places.standTowns` stood the towns, and a town without an
`ANNOUNCE` point was drawn round `Marks.at(id)` - the block the owner walked - or, failing that, its pin, while
`/tmtp` reads a mark before a pin and a pin before a place. Every name that is not a town was stood by `ensure` when a
page asked for it, and `ensure` took the **pin** first: for a cut camp or a crag that is the corner the template is
planted from, so the banner fired at the back of the build while the jump landed at the door. The standing pass is
`Places.standPlaces` now, it walks the whole catalogue, and it stands each name on the mark first and the pin second -
`knownGround` - so a banner's circle and a `/tmtp` landing are the same block. `ensure` asks the same ground first, so
the two cannot drift when a page names ground for the first time. **A world keeps its own centres until the next
start:** a name standing anywhere but its known ground is re-stood, which is how a save that has been played since
before this change picks the moved circles up.

**The troll caves had no words at all.** Bandrith's, Hoklond's and Sholdroth's crags and Matuna's lair are cut by the
pack, not templated, and the catalogue is the only thing a banner can announce from - and none of the four was in it,
so no banner could fire at any cave door no matter where the circle was drawn. Four names are in the catalogue now,
with `Places.AT_BUILD` mapping each to the crag it belongs to so the circle is drawn round the walked mark:
`bandrith` -> `Sites.TROLL_CAVE` (4,476, 115, -2,443, its mouth since 6 December 2026), `hoklond` ->
`TROLL_CAVE_2` (4,584, 117, -2,477), `sholdroth` -> `TROLL_CAVE_3` (4,524, 117, -2,395) and `matuna` ->
`TROLL_CAVE_4` (4,649, 122, -3,047). The words are "Cave of Bandrith",
"Cave of Hoklond", "Cave of Sholdroth" and "Matuna's Lair" - the last keeps the books' name for it and `Sites`'
traveller-stone name, where the other three follow the shape the owner asked for. They are **not** towns, so a board
still offers only the towns. `/tmtp bandrith` and the rest answer now, through the place; `/tmtp troll_cave` answers
through the mark as it always did.

**The two place names the 4 December re-read added never reached the generated files.** `micheldelving` and
`forsakeninn` (name and line, both languages) were written into `TolkienLangProviderUS` and `TolkienLangProviderCN` and
datagen was never run over them, so `en_us.json` and `zh_cn.json` were missing all four keys each and the Forsaken
Inn's banner read nothing in either language - the owner's own suspicion, confirmed. All four are in both generated
files now, and the four new cave names went into both providers and both files with them. **The US sweep:** every
literal `tolkienmobs` key in the code was compared with `en_us.json`; what is left unanswered is sound-event ids
(`ambient.tolkienmobs.*`, `music_disc.tolkienmobs.*`, which the game resolves through `sounds.json` and never
translates) and the keys the lang helpers build by concatenation (`block.tolkienmobs.barrel_` and its neighbours, and
`screen.tolkienmobs.code` + a description id). No hand-written key is missing. **Both generated files were
edited by hand, not regenerated:** `runData` cannot run on this machine - it needs the same patched jar
`createMinecraftArtifacts` is denied - so the twelve entries were written into `en_us.json` and `zh_cn.json` in
their sorted places, formatting and all. A later datagen run writes the same lines from the providers, which
carry them.

**What a session picking this up should know.** The docs above this section that name `Places.standTowns` describe the
pass as it was before 5 December; it is `standPlaces` now and stands more than towns. The numbers in the older portal
sections - (-470, 97, -123) and the footprint x -700..-149 by -512..-44 - are the old village's, kept as history. **Not
seen in a world:** nothing here has been walked. The arrival block is the owner's own stand and the doorway's two-wide
build is `buildExit`'s arithmetic; no banner has been watched firing at a cave door or at the new crossing.

**Arda's spawn record is written to the same crossing, and that record is the server's only one.** `/spawn` and a death
with no bed behind it read `LevelData.RespawnData`, and in 26.1 `ServerLevel.getRespawnData` and `setRespawnData` both
delegate to `MinecraftServer`, whose single effective record carries its own dimension (`ServerLevel#getRespawnData`
returns `this.getServer().getRespawnData()`; the write goes to `worldData.overworldData().setSpawn(...)` and broadcasts
the new default spawn). So there is no separate Arda spawn to set: writing it from Arda **is** `/setworldspawn` from
inside Arda, and every dimension reads that one record. `MilestoneHandler.onServerStarted` does it on every start, and
only when the record has moved - `RespawnData.of(TolkienDimensions.ARDA, ArdaMap.hobbitonGate(), 0, 0)` - so a start
neither dirties `level.dat` nor re-sends the default spawn.

**What one record means, and what the owner should expect.** A bed-less death and `/spawn` land at 1095, 81, -2528 in
Arda from anywhere, including from the overworld; a bed or a respawn anchor still overrides the record for the player
who set it, so a bed in the overworld keeps putting its owner in the overworld. The portal's way home reads only the
record's block (`destination.getRespawnData().pos()`), so the overworld end now stands at the crossing's own column in
the overworld rather than at whatever the old spawn was: the two worlds share a map, so it is the same place, and it is
still the same doorway every time. **Not seen in a world:** nobody has died bed-less or typed `/spawn` since the write,
and the overworld ground at the new home doorway (1095, -2528 of the overworld's own terrain) has not been looked at.


## The chapter-one list, the crag mouths and the bodies at each build - 6 December 2026

**The owner's finalised list was checked row by row, and the four crags were the only rows that moved.** Every line of
it was read against the table it would be written in: `Marks.VISITED` for a jump, `Sites.STANDING` with the `.stone`
pins for a milestone, `ArdaMap.hobbitonMilestone` for the Shire's, and `Pins.SOURCE` for a build. Thorenhad, Barachen's
fire, the wood ruin, the goblin fires, the shelter camp, Gloin's camp, Weathertop, the seven towns with their stones and
Gundabad's jump were all already exact - several are the blocks this file recorded on 4 and 5 December, unchanged. The
four crags were the exception: their marks were still the ammolite the scout laid 27-28 blocks west of each hill, while
the mouth is on the build's own column. A crag's mouth is its pin's x + 16 and z + 34 - the template's mouth stands at
local 16, 32, its floor at 14, facing south, and the two courses below that are the ground a walker stands on - so
`Marks` and the four `.end` pins now read 4,476, 115, -2,443 (Bandrith); 4,584, 117, -2,477 (Hoklond); 4,524, 117,
-2,395 (Sholdroth); 4,649, 122, -3,047 (Matuna). The pins are untouched, so no crag moves, and the road ends are the
same blocks `Roads` already names after the owner's own edit, so a jump, a needle and a re-laid road arrive together.
Nothing that stands a body reads a mark: the cave troll is stood on the crag's own deepest floor and Matuna on the
ground the page calls him to, so the move changes where a player arrives and not who is waiting.

**Barliman comes up with Bree now.** The raise stood the town's twenty and stopped; the innkeeper waited for
`/bree folk`, which a world that raised the town and reloaded never typed, and the note in the class already said that
was not how he arrives. `standBarliman` is called beside `inhabit` at the end of the pass, and he still refuses to be
stood twice.

**Every body the chapter meets was accounted for, and the roster is `docs/arda-pins.md`, "Who stands here, and when".**
The split that matters in a quest walk is what stands a body: the world stands the two camps' men (`Sites.CAMP_OWNERS`
with `SCENERY`'s keeper, wearing the campaign giver tags so `keepElladan`/`keepBarachen` find them), the ruin's steed,
Bree's twenty and Barliman, the Shire's named villagers, Rivendell's folk (the city's own once it is planted, the six
valley Elves and the folk when it is not) and Ulmug with his kin as the cave raises itself; a page stands Glorfindel,
Elrond, Legolas, Gloin (from the camp's **site**, not its mark), Gimli, the cave troll, Matuna, Dugorim and then the
wraith, the Witch-king with the ring of the Nine, and the Company at the departure. No giver was missing from either
half, so nothing of the audit wanted code beyond Barliman.

**The other records brought in line.** `docs/builds.md` carries the rest of the list now - the camps, the ruin, the
crags, the goblin fires, the shelter camp and Gloin's camp, each with the table that reads it - and its Gundabad bullet
says the one reading still open rather than presenting the stone as settled. `docs/next-up.md` opens with the same
state. The old question above, "is a cave road's crag end the recorded `.end` pin, 27-28 blocks out", is marked as the
old answer with this one beside it, and so is the paragraph that listed the four cave names at the old marks; the
history logs keep their old numbers, because a log is what a number was at the time. `Marks`' javadoc counted "the
twenty" keys where the table holds twenty-two, which is corrected.

**Open - one reading.** Gundabad's stone stands at 5,584, 190, -6,830, the ammolite in the gate's facade, and his list
repeats 5,578, 190, -6,833 for both rows. `Stones.stone` refuses a second stone within 24 blocks and `/tmtp` lands on
the jump's own block, so a stone there would put a caller inside it; the stone stays at the facade until he says
otherwise. The row is the only one of his list not re-walked.

**Not seen in a world:** no jump was taken, no road re-laid, and no body watched being stood. The crag arithmetic is
the template's own numbers and the marks are his walk.
**The seven woods have shelves.** A sweep of every vanilla wood block and item against the mod's seven woods found one
hole - vanilla's shelf, added with the Copper Age - and closed it: `shelf_mallorn` through `shelf_dwarven_maple`, each a
plain vanilla `ShelfBlock`, added to `BlockEntityType.SHELF` through `BlockEntityTypeAddBlocksEvent` the way the mod's
signs already extend vanilla's sign types. The storage, the hotbar swap, the powered chain and its comparator output
therefore come with the block, and vanilla's `ShelfRenderer` draws what is on it; the board draws from the wood's own
planks and breaks with its stripped log's particles. The stone families needed nothing: all six already carry the base
block, cobbled, mossy cobbled, bricks, cracked, mossy and chiseled bricks and smooth stone, with stairs, slab, wall,
button and pressure plate. **Not seen in a world:** compiled only, and the datagen output was written by hand because
`runData` still dies in `createMinecraftArtifacts`; the JSON matches what the providers emit.

## The Withywindle, and the wood's two names: 7 December 2026

The owner's ask was the wood's stream drawn into the river layer - "use the center tmtp for the old forest for
the start, then from there wind it to the brandywine river", 5 to 9 blocks wide and not a straight line.
`Reference/withywindle.png` is the course: out of the wood's east, west along its north side, then
south-southwest into the river. The world's own drawing is not the book's: `locate biome tolkienmobs:old_forest`
answers around 1,080-1,472 by z 956-1,280, which is the country's cell 11-12 by 22 and the anchor `/tmtp` uses,
1,280, 1,280 - the Bucklebury pin at z -3,432 is a different part of the map and not where the wood is - and the
nearest Brandywine is the band at x 168-264 between z 1,200 and 1,350, named 5 in `river-names.png`. So the
mouth is at 262, 1,230, not by Bucklebury.

The river is not painted into `rivers.png`: eight blocks to the pixel cannot draw it. A one-cell band would be
a staircase of eight-block squares a thousand blocks long, and the game's own narrowing would leave six blocks
at its best and nothing where the country falls. It is baked instead as `withywindle.png` at three blocks to
the pixel, the way the Bruinen's corner is - `window`-style resample of the coarse mask for the base, so the
Brandywine inside the window keeps the shape it has, and the course painted over it at nine blocks - and
`ArdaMasks` reads the window ahead of the coarse cell in `river()`, `waterCell()` and `riverCell()`. `fine()`
took a width and a depth rather than the Bruinen's own, and `fineWater()` is the one test the three readers
share. `tools/arda_masks.py --withy` writes the sheet from the mask as it stands, and the full bake calls the
same function after the fork and the north turn.

**Seen in a throwaway world** made from this build: `if block` water at y 63 and 64 and `if biome
tolkienmobs:river` at all eleven points probed along the course, from the anchor to the mouth. **Not seen:** the
channel's look from the ground, and whether the banks read as a stream rather than a canal - the sheet is
nine blocks across from end to end.

The wood's two templates are named in the same session. `Sites.TOMBOM` and `Sites.OLD_MAN_WILLOW` are
`tombom.nbt` and `old_man_willow.nbt`; `PinCommands.BUILDINGS` carries `tombom`, `bombadil`, `willow` and
`oldmanwillow`, so `/tmpin build` and the command that lays a building both know them, and both are surveyed in
`Country.OLD_FOREST` in `Sites.CANON` for the day a page names one. **Not seen in a world:** neither pinned nor
stood.

**Carn Dum's pieces are in `carndum/`, and the country's districts are grown.** Thirty files stand in
Angmar's materials: the castle, the bridge, the tower, the hold mouth that serves Gath Wor and Dan Gurch,
Urugarth's gate, run, corner and wall tower, five town pieces, two village pieces and the barrow (`carn_barrow`), the
farmhouse, the barn at 19 by 18 by 17, the palisade `tools/carn_palisade.py` draws, and the owner's
six later builds `tools/carn_dum_builds.py` swaps - Aughaire's house, Larran's second farmhouse,
Urugarth's barracks and storehouse, and the second steading's cottage and barn. Page 33's camp
is sited too, on pad 1 at 4,168, -7,912. **The pieces added since 12 December 2026 stand there too:** the six
road pieces the owner changed in the Mod Test world, the boardwalk, the three timber houses and the plaza spire,
so a road piece is placed as `/place template tolkienmobs:carndum/carn_road_straight` and the spire as
`tolkienmobs:carndum/carn_plaza_spire`. The wight's mound on the plain west of the town is the Downs' own
`ttmbarrow` copied block for block to `carndum/carn_wight_barrow`, which `Sites.CARN_BARROW` names, so the town
no longer reads the piece the Downs generate. The three jobs the sheet called ground are not files at all:
`ArdaDistricts` holds the five rectangles over the pins, `FieldFeature` lays the two Fasachs' fields,
`angmar_pines` plants Gorochlad's and Maechad's belts - on vanilla spruce trunks under the mod's pine needles,
which is the base game's own pine and needs no wood of its own - and `malenhad` is a new biome the map answers
inside the fen, all three kept to their own rectangle by `DistrictModifier`. `docs/carn-dum-region.md` carries the piece list, which is now complete, and how imlad
Balchorth stands: five terraces at 144, 150, 156, 162 and 168 under the pin, six apart, 52 by 27,
the stair through every step - and the four Fasach steadings' pads, read off both field belts with
`arda_scout`. The five pads are `ArdaHolds` in the code now, and `FieldFeature` refuses
any field that would reach one: 70% to 95% of the fields each pad's chunks can draw would have
touched it, and a pad is level to within two, which is what a field allows.
**Seen in a throwaway world:** the refusal fires - nine logged refusals, one to three at every pad, with ten
flat pad-free chunks of the belts growing 280 field blocks and none at a pad (7 December 2026). The harness is
`build/tmp/field_check.py` and `build/tmp/field_log.py`, scratch, and the log line was removed again with the
source byte-identical; `docs/carn-dum-region.md`, "The fields keep off the pads", has the figures.
`tools/carn_field_clearance.py` re-derives those shares from both classes, and `tools/arda_holds.py`
is the one reader the sheet and the count share. Both drawn:
`docs/images/carn-dum-balchorth.png` and `docs/images/carn-dum-fasach-pads.png`. **Not seen in a
world:** no piece of the thirty has been stood
anywhere, no camp walked, and none of the districts visited.

## The contour wall: recorded, 10 December 2026

The owner's wall at Carn Dum's gate is good enough, and it is now one recorded contour line rather than a command he has
to remember. `Contours.LINES` holds `"carndum-curtain"`: 4387, -8137 to 4427, -8104, level 152, inset 2, height 7,
thickness 3, via 4270, -7816, gate 4319, -7819 seven wide and arched, with steps, a crown of stairs, towers, and the four
stones bricks, mossy_bricks, smooth and cracked. It is numbers, so each world traces the rim out of its own ground.

**What the pass does now.** `Sites.contours` asks `ContourMarks.stands(level, line)` before the trace and writes
`ContourMarks.stood(level, line)` after the laying, so a wall stands once a world and not once a session. The hand-built
box is no longer asked: a recorded wall is the owner's own design and stands inside it, and the only columns skipped are
the room a tower takes. The marks are a `SavedData` of their own beside the campaign, holding a line name and a
dimension, so a save copied to another machine carries them.

**Three wall faults were fixed on the way, each compiled only.** A shoulder too narrow for the whole thickness kept one
column, which left a lone column beside the gate where three belong; the trace now takes the side that holds the most and
every stop thickens. A flight's top step was read at the rim column the gate is named by instead of the flight's own
first column, which left the west flight two courses short. And a tower's skirt stopped eight courses under its base,
which left a tower on a clifftop rim in the air; the skirt now runs to the ground under every column.

**Not seen in a world:** none of this has been looked at. The next act is a walk in a fresh world at 4,300, 152, -7,820,
then away and back to see that nothing is laid twice. `docs/next-up.md` opens with the same state, and
`docs/commands.md` carries the grammar of `/tmwall` - a root it did not list before this pass.

## Balchorth's layout and the terrace kit in Mod Test, 14 December 2026

**Where it stands, 15 December 2026:** the owner is logging in to walk the terrace kit in
`run/saves/Mod Test`, to judge its size before he designs the next part. The next message is his: what the
sizes read as, then his layout plan for the terrace kit. Nothing more is placed or changed until he speaks.

**His PSD, read 14 December.** `docs/images/carn-dum-balchorth-true-size.psd` has 72 layers: the 57 of the
plan and 15 copies of two props I had added - 9 `carn_brazier_post` and 6 `carn_bone_pile`. The braziers
sit at the lane mouths (4118,-7538; 4118,-7527; 4118,-7485; 4118,-7474), the street ends (4129,-7556;
4129,-7435) and the gate court (4144,-7424; 4144,-7412; 4155,-7412). The bone piles sit outside the ring in
the gaps of the south-east barrow field (4283,-7428; 4297,-7420; 4311,-7401; 4283,-7394; 4322,-7385;
4322,-7431). **Their layer names are stale:** the braziers read `4123,-7533` and the bone piles
`4155,-7452`, so trust the boxes, not the names. Nothing else moved. `.build/where_owner.py` reads the
layer boxes in blocks and `.build/check_owner.py` checks the ring wall.

**The 'stretched' siege layers are not stretched.** Each is a row of true-size copies whose tile is the
pack's own pixels: `carn_siege_tower` 7 copies of the 27 by 57 px tile, 2-block gaps, x 4046..4120,
z -7621..-7603; `carn_trebuchet` 3 copies of the tile turned 270 degrees, 20 by 11 blocks, x 4042..4106,
z -7567..-7556; `carn_road_arch_point` 5 copies of the 48 by 6 tile, x 4116..4132, z -7541..-7459. Nothing
was changed.

**The terrace kit in Mod Test.** Placed with `/place template tolkienmobs:carndum/<name>`:
`carn_terrace_corner` at -520 -31 -300, `carn_terrace_stair` at -500 -31 -300, `carn_terrace_wall` at
-480 -31 -300 and again at -458 -31 -300. The world there is flat grass at y -32. The four read back 405,
367, 486 and 486 cells, with only the game's defaults added (`waterlogged=false`, `shape=straight`). The
15 earlier pieces at z -335, x -520..-332 are intact. **To look:** `/tp @s -510 -31 -310`, then face south
(+z). **Seen in a world:** the four pieces and the read-back. **Not seen at a screen:** the client was not
opened.

**Files and rerun recipe.** `.build/place_terrace.py` is the RCON placer. `.build/backup-2026-12-14/`
holds `Mod Test`'s level.dat and overworld region files from before the placement. The dedicated server
reads worlds at `run/<level-name>`, not `run/saves/<level-name>`, so a run needs a temporary directory
junction `run/Mod Test` -> `run/saves/Mod Test`; without it the server makes a fresh `run/Mod Test` folder
- delete that if it appears. Set `run/server.properties` to level-name=Mod Test, enable-rcon=true,
rcon.password=test and server-ip=127.0.0.1, start `./gradlew runServer -x createMinecraftArtifacts --offline
--console=plain` in the background, and wait for `Done (` and `RCON running` (about two minutes). The RCON
client is Python (`.build/place_terrace.py`), because system Java is 1.8 and the repo's Rcon.java needs
records. After the run, restore `run/server.properties` from `.build/server.properties.bak` and remove the
junction; both were done on 14 December and verified. Read blocks back with `tools/grab_build.py`
(`blocks_from_world`, `blocks_from_template`). Python is `../.venv-audio/Scripts/python.exe` from the
project folder.

**Still open.** The four asks at the end of `docs/carn-dum-balchorth.md` (the barracks, the road, the hold
mouth, the eight houses) wait for the owner's word. His PSD and `.build/` are untracked and must stay so.

**15 December: the terrace coping is a bottom slab, and the road has iron stone copies.**
`tools/carn_terrace.py` lays `slab_iron_stone_bricks` as `type=bottom` in the wall, the stair and the
corner; the three files were written and read back, and the four pieces were placed again at the same spots
in `run/saves/Mod Test` and read back (405, 367, 486 and 486 cells; all 171 slabs bottom). The wall top is
half a block lower than before. `.build/backup-2026-12-15-051139/` holds the save's level.dat and overworld
region files from before this placement; `.build/prep_modtest.py` and `.build/cleanup_modtest.py` do the
backup, properties and junction for a server run. `tools/carn_road_iron.py` writes the six
`carn_road_*_iron.nbt` copies in `carndum/`, mountain stone swapped to iron stone. **Seen in a world:** the
four terrace pieces. **Not seen in a world:** the iron road copies.

**15 December, later: the terrace kit is the owner's cut.** He changed the four pieces in the Mod Test
world, and `.build/cut_terrace_owner.py` cut them back into `carndum/` - `carn_terrace_wall.nbt` 468
cells, `carn_terrace_corner.nbt` 390 and `carn_terrace_stair.nbt` 365, each read back against the world.
The wall and the corner carry `chain_fence` along both edges of the top instead of the slab coping; the
stair's top tread is full brick at y 8 with four chain-fence posts at y 9. `tools/carn_terrace.py` draws
the old design and refuses to overwrite the owner's files without `--force`. **Seen in a world:** the
pieces stand in Mod Test with the new tops and the files match them. **Not seen at a screen:** the client
was not opened.

**15 December, again: the terrace stair changed a second time.** He changed the stair in the Mod Test
world once more; the middle at z 7 is full brick at y 7, the walkway at z 8 y 8 is open, and each cheek
top at z 7 y 8 is a stair facing out, so the top two rows are one level landing at y 7.
`carn_terrace_stair.nbt` is now 360 cells (7 by 10 by 9), read back cell for cell against the world; the
corner and both walls were unchanged. The new stair is also copied into `Chapter 2`'s structure folder.
