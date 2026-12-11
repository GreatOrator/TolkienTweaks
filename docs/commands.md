# The mod's commands

Every command the pack registers. All twenty roots are for arranging a world rather than for playing in one:
each asks for **creative, or a gamemaster-level operator (op 2)**, and none of them is how a player plays the
campaign. Nothing here reaches the world by a menu, so this file is also the only list of what the pack can be
told to do. The sections after the map take the `tm*` roots one at a time, except the three that have a file of their
own: the gate in `docs/gundabad-gate.md`, the cave in `docs/goblin-cave.md`, and the scene in
`docs/departure-scene.md`. The four towns that build themselves have roots of their own - `/hobbiton`,
`/bucklebury`, `/bree` and `/micheldelving` - listed in the table below and described where each town is: Michel
Delving in `docs/michel-delving-plots.md` (its open work in `docs/next-up.md`) and Bree in `docs/bree.md`.

## The map — which root is which

Read this before reaching for one. **Eleven roots touch blocks, and only one of them is general.**

| root | what it is for | blocks |
|---|---|---|
| `/tmplace` | **the general one.** `build <name>` lays that building at your feet, facing your way; `orcs` raises the pieces whose spots were marked with ammolite (`OrcPieces`: eight towers, four huts, the pit, two rams, the farm and twelve tents); `add <id> [radius]`, `remove <id>`, `list`, `where`, `forget <targets>` put a name on ground and take it off. | lays a template |
| `/tmpin` | **writes a spot down and nothing else.** `place <id>` pins named ground, `build <name>` pins a template, `list`, `checklist`, `remove <name>`. A pinned build is raised later by the page that names it, not here. | none — it writes |
| `/tmgate` | the Gundabad gate. `place` / `site` lays it at its own site in the pass, `here` lays it at your feet, `keep` lays the hold behind it, `cave` re-cuts the cave east of it, `undress` strips the old skirt behind it, `clear` and `clear here` take it out again. It also stands by itself when a world starts. | lays, fills |
| `/tmcave` | the goblin cave, cut out of ground the world already made: `cut` behind the pin, `dress` to lay the hall from its structure. The campaign does this on its own as a player comes near. | cuts, fills |
| `/tmcity` | the hand-built Rivendell: `origin`, `summon`, `folk`, `band [count]`, `relay`, `apron`, `drape`, `goto`, `status`. Detailed below. | lays, cuts, fills |
| `/tmroad` | the graded roads, planned from two pinned ends and laid by the pass: `build [x z] [kind]`, `pin <x z> <x z> [kind]`, `plan <x z> [kind]`, `forget`. Detailed below. | lays, cuts, fills |
| `/tmsign` | the fingerposts on the roads: `place` posts whatever the laid roads here are owed - one post every 1000 blocks and one at each junction - and a world does the same for itself every twenty seconds. Detailed below. | stands posts |
| `/tmscene` | the chapter-one seam by hand: `state`, `note`, `play` (a rehearsal, taken away after), `stop`, `skip`, `forget`, `marks`, `route`. | stands bodies |
| `/tmquest` | the work by hand: `give [count]`, `quit`, `complete [count]`, `spawn`, `campaign_giver <alliance>`, `pages`, `start <step>`. | none — it writes |
| `/tmfaction` | `set` and `get` a player's standing with the three alliances; the same two are flat as `/tmsetfaction` and `/tmgetfaction`. | none |
| `/tmcourage` | `get`, or set a player's deeds, so a high rung can be tried without a week of questing. | none |
| `/tmtp` | the quick map: `list`, then a jump per country, place or build. Points are computed from the drawing, so they follow it. | none |
| `/tmcut` | the plain hand for a cut that is not the city: `list`, `table <cut>`, `place <cut> [corner]`, `clear <cut> [corner]`, `drape <cut> [corner]`. It plants no marker, stands nobody and opens no road. | lays, cuts |
| `/tmriver` | reads the drawing's own river rules back out of the world: `at` under the caller, `along <from> <to>` for a section across a valley or a profile down one. | none |
| `/tmford` | a bar of stone across a river so the water over it is wadeable: `list` the crossings written into the table, `raise <name>` lays one of those, `here [width] [depth]` lays one under the caller, crossing on the axis they face. | raises the bed |
| `/tmwall` | the wall along a shelf's own rim: `from`, `to`, `level`, `inset`, `height`, `thickness`, then `via <point>`, `gate <point> <width>`, `arch`, `steps`, `crown [slabs \| stairs]`, `towers` and up to four stones; or `round <from>` and the same numbers and words, with no second point, for a wall that closes. The recorded lines stand themselves in every world. Detailed below. | lays, fills |
| `/hobbiton` | the Shire village's own hand: `raise` lays, clears and dresses the village now at the same budget a tick, and `heal` puts back the grass its own folk have worn to dirt. | lays, fills |
| `/bucklebury` | the second Shire town: `raise` lays it and writes its note, `drape` dresses the ground round a town that already stands and lays nothing of it. | lays, fills |
| `/bree` | the town east of the Shire: `raise` and `drape` as for the other towns, and `folk` stands its twenty people on the deck - topping up to twenty and counting each by its tag, so a second word stands nobody twice. | lays, fills |
| `/micheldelving` | the town that builds itself from `micheldelving.plots`: it raises itself when a player comes within 192 blocks of its site, as the other three do, resuming from `cuts/micheldelving/_raise.txt` when a pass was cut off; `raise` asks for that pass at once, `drape` settles the ground only and stands its folk, and `plan` reads the plan and lays nothing. | lays, cuts, fills |

The one distinction that is easy to lose: **`/tmpin` only writes a spot down; `/tmplace build` lays the
blocks now.** Both read the same table of building names, so anything one knows the other answers to as well.
The orc buildings are in it: `ram` (or `orcram`), `orctent`, `tower`, `hut`, `farm`, `butcher`, `hall`,
`hall2` — and any full template id works in either command.

## `/tmcity` — the hand-built city

The build's own hand, for standing the city up band by band when it has to be looked at while it goes. The
cut ships in the mod - three hundred and thirty pieces and the two tables that place them, under
`data/tolkienmobs/structure/rivendell` - so a world gets the city with nothing beside it, and nothing of it is
read from beside the game directory. A file the jar does not carry is read from the world's own folder,
`<save>/tolkienmobs/rivendell`, so a re-cut is picked up by dropping it in the save; the jar is asked first, so
a shipped world is the cut the pack was tested with. The marker `_laid.txt` is the world's, beside the re-cut,
being world state rather than part of the cut: it says where the corner was planted, how far the city has been
laid, and in which dimension.

The hands answer for a city the world generated as well as one they planted. A generated world has no marker,
because a marker is a file the hands write in the save and worldgen writes none, so the commands read the
structure start in the chunk the pin falls in instead: `status` reports such a city as standing with every band
down, `goto`, `drape`, `apron` and `folk` work on it unchanged, and `band` finds nothing left to lay rather than
laying the city a second time. `origin` and `summon` refuse to plant while a generated city stands, since in the
valley the corner comes from the pin and a planting would land on the same blocks. To lay a re-cut over a
generated city, `relay` takes the generated corner as its own and puts the counter back at the bottom.

The campaign reads the same city. Where a quest asks where the valley's city stands, the answer is the marker
if there is one and the world's own generation if there is not, so a generated city gets its quest dressing
instead of looking cityless. The lookup stays a tick-time one: it only ever reads a chunk that is already made,
never makes one, and asks again at most once a second while the answer is no, because the valley is empty until
a player walks into it.

The ground and the road no longer wait for the hands. A world with a finished city in it - generated, or laid to
its last band - has the ring of ground outside its walls draped to the build's own outline and the road carried
across the Bruinen, done by the server a few pieces, a couple of chunks and one stage of the road at a time, so no
tick pays for more than the game already pays for a chunk being made - the sweep of the span, the bridge, the
pillars, the search for the way down and each graded road all take steps of their own. Nothing is done while
nobody is near the city: the passes wait until a player is within a few hundred blocks of its footprint, since a
world that dresses unseen ground is a world loading a thousand chunks for nobody. `/tmcity drape` and `/tmroad build` are still there for looking at a
city by hand, and run the same passes. What has been done is kept in `_dressed.txt` beside the cut's folder, by
dimension and corner, so a world is dressed once rather than on every start.

| hand | what it does |
|---|---|
| `origin` | Plants the cut's lowest corner at the caller's feet, in the dimension they stand in, forgetting any earlier plant. Answers with the ground the city covers and how many bands it has. |
| `summon` | `origin`, every band in one word, and the city's people after them. One long stall: about two thousand chunks and forty million blocks. |
| `folk` | Stands Elrond, Legolas and Glorfindel at the marks the build gives them, the fifteen unnamed walkers at theirs, and the rest of a crowd of twenty-four wherever the city has ground. A mark whose body exists is walked back onto the mark rather than left where it wandered, a killed one is put back, and the hand sends on any copies of a mark's body beyond the one nearest it - the city pass itself keeps one and does not sweep, because it runs once a second. |
| `band [count]` | Lays the next band, or `count` of them (1–8), and stops. The last one also blends the shoulder. Answers with pieces laid, which bands went down, pieces left out above the sky, and bands still to come. |
| `relay` | Puts the counter back at the bottom of a city already standing, keeping the corner, so a re-cut can be laid over it. Adding is safe; removing is not — a piece that lost blocks leaves the old ones standing. |
| `apron` | Blends the shoulder by hand and reports what it came to: columns cut down, columns built up, and columns left standing because they were more than six blocks off the city's base. |
| `goto` | Stands the caller in the middle of the city. |
| `status` | The city's ground, its middle, which band it is on, and whether the shoulder is blended. Also refuses politely when the corner was planted in another dimension. |

The marker lives in the save rather than beside it, so a world carries its own record of the city wherever it
is copied, and the dimension is written down with it because one save holds several countries.

## `/tmroad` — the road out of the nearest build

The first road with ground under it, and settled: from 6586, -3465, one block off the city's west face
whose floor is 142, across the Bruinen at the ford on z -3407, and out the far side toward the Last
Bridge. It is a hand rather than a worldgen pass because the alignment is a search over the live
heightmap, which chunk generation cannot run - and because the country between those two ends has not
been walked: the city's floor is 142 and the ford's water 145, three blocks apart where the old valley's
two ends were sixty. The pass itself ships in the jar, beside the bridge pieces, so any world gets the
same road by running it on the same ground.

| hand | what it does |
|---|---|
| `build [x z] [kind] [bridge]` | Sweeps any bridge timbers already in the water, stands the bridge from the shipped `bridge_end`
and `bridge_middle` pieces, and draws every pillar the pieces carry down through air and water to the bed
under it. Then it searches its own way over the country between its two ends, rounds every corner
into a curve - eased up to twenty-four blocks either way for an ordinary bend, ten for a switchback, and
closed back until the arc stays off the river, out of the city and on ground a corner can answer for -
widens the surface two blocks either side only at a switchback, grades the road either side of the bridge
within twelve blocks of the ground and a step at a station, cutting the hillside down to its line and
standing it on stone where the ground falls away, turns the higher column of every one-block step into a
cobblestone-slab lip, and carries only the road's own three columns over water. Answers with pieces laid,
pillar blocks drawn, the approach's length and its steepest graded step, and columns laid, cut, filled,
cleared and left open. |
| `pin <x z> <x z> [kind] [bridge]` | Plans a road between two blocks named as numbers - the only form that does not read the caller's own block - and lays nothing. |
| `plan <x z> [kind] [bridge]` | Plans a road from the ground the caller stands on to that block, says what the drawing found for the way between them, and lays nothing. |

**A bridge is named after the kind.** `bucklebury` stands every span the plan makes from the owner's
`bucklebury_end`/`bucklebury_middle` pair and its cobblestone-wall piers, and `last`/`lastbridge` the
Last Bridge's pair, instead of the standard `bridge_end`/`bridge_middle` and oak log; the word is a
bridge's name in `Roads.BRIDGES` with its spaces taken out, or the start of one. A word the table does
not hold is refused, with the names it does hold, rather than quietly laid with the standard pair; a leg
that crosses no water answers that the bridge stands nowhere. Without a word, a span is still found by
the water when the table names a block on the crossing the road met.

The waypoints are the markers walked in the scouted world, and the ones written here are the old valley's:
the planting at 5200, 75, -3370 put its path's last block at 5200, 134, -3034 and crossed the Bruinen
between 5055 and 5006 on z -3075, and the road out of the city at 6587, 142, -3736 has not been walked
since it moved. What the plan holds is its legs - the Last Bridge at 5035, -2829 to 6205, -3407, then to
6290, -3407 across the water, and on to 6586, -3465 one block off the city's west face - and where it meets
the river the bed is already raised: `ford_6260_-3407` stands between banks at **6244** and **6276** on
z -3407, thirty-one columns of water with the surface at 145 and a bed of 134 to 141, its shoal's own walk a
course under that surface at 144, the crossing running east and west. **Still to walk:** the country
between those two ends, since a plan's end is two blocks and carries no height, and the grade reads the
live heightmap where it is laid. Both ends of a bridge are met along the span's own line, never diagonally,
and the far side leaves along that same line.

A route with no water on it takes the same pass without the bridge: the search runs from the build's own
entry point to the far end, the alignment is simplified and rounded the same way, and the grade arrives on the
ground at the far end instead of on a deck. Nothing is swept, bridged or pillared, and the answer leaves the
bridge out of it. A route is one line in `Roads` - a `Route.Crossing` where there is water, a
`Route.Riverless` where there is not - so a dry road is the build's entry point and a far end.

## `/tmsign` — the fingerposts on the roads

| command | what it does |
|---|---|
| `place` | Posts whatever the roads here are owed: one post every thousand blocks of a laid road, measured along
the road, and one at each junction where a road ends on another. A post already standing answers for itself, so a
second `place` plants only what is missing. |

A post is five blocks - a plinth, three courses of shaft and a cap - standing on the shoulder rather than in the
band, with its arms in the cells beside the shafts, each pointing away from the post along the road it speaks for.
An arm names the nearest town that lies down it (within sixty degrees of its line, and not the town the post
already stands in) with the distance the arm measures for itself; when a second town lies the same way the double
arm takes both, one destination per board. A third town down one road is left off, an arm carrying two boards.

Nothing is planted twice: the plinth is the marker a target is answered by. A road is posted only once it is down,
no post stands on a bridge, and a target whose chunk is not loaded waits for the next pass rather than making the
country to stand a sign in. The world does this for itself every 400 ticks, so a road laid during a session is
posted as its ground loads; `/tmsign place` does the same on demand and reports how many posts it planted.

## `/tmquest` — work, given by hand

| command | what it does |
|---|---|
| `page <kind> <target> [goal]` | Writes one page of the chosen kind against the named target, goal 1–64 (default 1). Kinds: `faction`, `fetch`, `hunt`, `location`, `dialogue`, `survey`. |
| `<targets> give [count]` | Fills the targets' books with work drawn as a giver draws it, from the country they stand in. |
| `<targets> quit` | Takes the work back off the targets without paying for any of it. |
| `<targets> spawn` | Stands a giver beside each target, holding work of its own. |
| `<targets> complete [count]` | Settles what the targets carry, up to `count` pages, without earning it. A campaign page settled this way moves its front on. |
| `pages` | Lists the West's line: each step's number, its name and the two bodies it passes between. The step the caller is on is green. |
| `start <step>` | Puts the caller's West front on that step, forgets the page they were carrying, and names the body who holds the chosen one. Steps are the numbers `pages` prints, from one. |
| `<targets> campaign_giver <alliance>` | Stands the campaign's own herald for `west`, `east` or `harad`. |

## `/tmplace` — ground the world knows by name

A place is a circle of ground with a name and a radius, not a border. It is what makes a road announce
itself, and what the beryl's survey counts as ground.

| command | what it does |
|---|---|
| `add <id> [radius]` | Sets a catalogue place at the caller's feet, radius 4–512 (default 32). |
| `remove <id>` | Takes a name back off the ground, so nothing is introduced there any more. |
| `list` | Every catalogue name, where it stands in this world, or that it has not been set. |
| `where` | Which place the caller is standing in — how a radius is checked by hand. |
| `forget <targets>` | Clears what the targets have been shown, so the banners on a road can be walked again. |

The catalogue: `greenway`, `barrows`, `hobbiton`, `bree`, `weathertop`, `forsakeninn`, `ford`, `tharbad`, `rivendell`;
`thorenhad`, `barachen`, `gloin`, `gundabad`, `vault`, `keystone`, `carndum`, `oldforest`.

## `/tmwall` — a wall along the shelf's own rim

The one root that reads the ground the world's generator makes rather than the ground under the caller's feet. It takes
the set of columns standing exactly at `level` (or at the first point's own ground when no level is given), steps that
set's rim in by `inset` blocks, and stands a wall of `height` courses and `thickness` columns along the rim between the
two points. The thickness is taken into the shelf, never out over the drop; where neither side holds it, the side that
holds more is taken and the wall's inland columns stand on their own fill. The rim is read from the generator's own
ground, so the same numbers give the same wall in every world, and a build standing on the shelf cannot change it.

`via <point>` sends the walk past a point, which is how a wall takes the long way round a shelf. `gate <point> <width>`
opens the wall where that point stands - one to nine columns wide, the top course spanning the opening as a lintel - and
`arch` cuts its top corners with upside-down stairs of the wall's own stone. `round` stands first, right after `/tmwall`,
and names one point and no second point: `/tmwall round <from> <level> <inset> <height> <thickness> ...` walks every
column of the rim that point stands on, so the wall stands all the way round and meets itself, and one command rings a
shelf instead of covering one stretch of it. The ground is read round that point until the ring is closed inside it, and a
rim that runs past 1,024 blocks from the point is refused rather than cut off at the window's edge. The via point is not
read. A ring has no ends, so `towers` stands none on its first and last columns - those stand side by side - and keeps them
by the hundred from the first column and either side of its gate. `steps` climbs the wall's inside face on
either side of the gate, one course a column, from the walk down to the ground. Bare `crown` lays merlons of the wall's own stone above its top, one every other
column; `crown slabs` lays them as slabs and `crown stairs` as upside-down stairs. `towers` stands the wall tower on each
end, one every hundred columns, and one either side of the gate three columns past the bottom step; a tower fills down to
the ground under every one of its columns, so none floats.

Up to four stones may be named, each any block id, and they are drawn evenly as the wall is laid. After `towers` the
short words `stone`, `cobbled`, `mossy_cobbled`, `bricks`, `mossy_bricks`, `cracked` and `smooth` read as the mod's own
mountain set, so the owner's command fits chat's 256 characters. With no stone named the wall wears the mod's cobbled
mountain stone.

**A wall that is liked is recorded, not remembered.** Its numbers become one entry in `Contours.LINES`, and
`Sites.contours` stands every recorded line when a player walks near it - nothing of the wall is stored in the save.
A ring is recorded the same way, as one entry in `Contours.RINGS`, and `Sites.rings` stands it in one pass when a player
walks into the window its one point is read in. `ContourMarks` writes a line or a ring down once it has stood, by name and
dimension, so a world lays it once and not once a session. A recorded wall stands inside the ground the owner lays by hand
too.

## `/tmfaction` — standing with the three alliances

| command | what it does |
|---|---|
| `set <targets> <west \| east \| harad> <amount>` | Puts every target at one standing, clamped to the same bounds a hand-in or a kill is held to. |
| `get <targets> [alliance]` | Reads a standing back: one alliance, or all three with their ranks. Answered to the caller only, so asking about a player is not an announcement. |

`/tmsetfaction` and `/tmgetfaction` are the same two branches under flat names, for anyone who would rather
type the verb first.

## `/tmcourage` — where a player is on the climb

| command | what it does |
|---|---|
| `<targets> get` | What each target has earned, and the stage that makes them. |
| `<targets> <deeds>` | Sets courage to an exact number of deeds, 0 to the ceiling. |

Courage is earned in play; this exists because the rungs are a long climb by design, and trying what the
fourth rung does to a Nazgul should not cost an afternoon.

## `/tmtp` — the quick map

A jump to any of the drawing's 49 countries, or to any ground the world knows by name.

| command | what it does |
|---|---|
| *(no argument)*, or `list` | Every region name, then the ground that has a name of its own. Both are what tab completion offers. |
| `<name>` | Stands the caller in Arda, moving them into the dimension from wherever they were. A place or a build answers first, then a region. |

A region is stood on at that country's middle, eight blocks over its ground - or over its water, for the
three seas. The point is not typed: it is `ArdaMap.anchor`, the middle of the cells the country was drawn
in, with the height read off the drawing itself. The table in `docs/arda-teleports.md` is the same set of
points worked out by hand before the command existed, so the two agree - but only the command follows a
fill that moves.

A name is read out of the world, so it is wherever the ground actually is. `rivendell` is the place the
world has named - the same circle `/tmplace` moves, so moving a name moves the jump with it - and
`troll_cave` is the build's pin, named by the last word of its key
(`tolkienmobs:key_structures/troll_cave`; the whole key is accepted too, and a name that is the whole key is
matched before one that is only its end). A pin is stood on as given, since its y is the block the scout
stood on, and a country is only what answers when no ground has taken the name. What it landed on is said
back: `the place named rivendell`, `the pin tolkienmobs:key_structures/troll_cave`, `a set point` for a
locked country, or `the middle of the country`.

A country whose build is settled wants the build, not its middle. Add one line to `LOCKED` in
`TeleportCommands` - `id(ArdaMap.Country.BREE), new BlockPos(x, y, z)` - and that country lands on the build
exactly, with no other change anywhere. That is how the quick map becomes a map of the world rather than of
the poster.

## `/tmpin` - pinning a location to the ground it was scouted on

Stand where a build or a named place belongs and say which it is; the caller's feet become the pin, and
the exact line for `Pins.SOURCE` is printed back, so a spot can be kept for every world by copying rather
than by retyping coordinates out of a debug screen.

| command | what it does |
|---|---|
| *(no argument)*, or `list` | What this world has pinned, and what the build pins for every world. |
| `checklist` | The seventeen locations the two chapters ask for - six names, eleven buildings - each marked `this world`, `every world` or `not pinned`, with the count at the top. Places nothing; it is what scouting still owes. |
| `place <id>` | Pins a catalogue name at the caller's feet - one of the sixteen `/tmplace` lists. |
| `build <name>` | Pins a template at the caller's feet: `camp`/`elledancamp` (Elladan's camp), `tent` (the camp errand's), `ruin`, `cave`/`cave1`, `cave2`, `cave3`, `gloincamp`, `sheltercave`, `gundabad`/`keep`, `weathertop`, `castle`, `arena`, or a full template id. |
| `remove <name>` | Forgets this world's pin for that name. A pin written into the build is in the jar, not in the world, and this does not touch it. |

A pin outranks the drawing. What each kind does to placement, the ground still to scout and the traps
are all in [`arda-pinning.md`](arda-pinning.md), which is the one place they are written down.

Arda only: the pin is read by the campaign's own placement, so the caller has to be standing in Arda.

# Standing Rivendell in a world

What it needs: the mod itself, which carries the cut (330 pieces, `rivendell.parts`, `rivendell.npcs`), a
world with cheats, and creative or op 2. The city is **544 x 177 x 384**, and its lowest corner is planted at the
caller's feet, so **the feet must be at y 143 or below**: above that the top bands are left out with a
message rather than laid.

1. **Pick the ground.** In Arda, Rivendell is pinned at `6587, 142, -3736` (`Pins.SOURCE`): the low corner of
   the 544 by 384 footprint, at the site the owner chose on 3 December 2026. Its own valley floor is laid there
   (`PLANTED = true` in `ArdaMap`), so the city stands on the generator's floor at 142 rather than on the drawn
   ground. To look at it, `/execute in tolkienmobs:arda run tp @s 6587 160 -3736`. You do not have to stand on
   the corner: in Arda the pin decides where the city goes, so `/tmcity origin` puts the cut's low corner on
   6587, 142, -3736 from whatever block you are on: the 544 by 384 footprint covers x 6587..7130 by
   z -3736..-3353, the crown at 318, one block under the ceiling. In any other world, pick flat ground with
   544 x 384 clear and feet at or below 143.

2. **Plant it.** `/tmcity origin`. Whatever ground was there stays around it; the city replaces its own box
   and underpins the bottom band with dirt.
3. **Raise it.** `/tmcity summon` for the whole city in one word (long stall), or `/tmcity band 1` four times
   to watch it come up band by band from the bottom.
4. **Stand its people.** `summon` does this already; otherwise `/tmcity folk`.
5. **Blend the shoulder and open the water.** `/tmcity apron` re-runs the shoulder and reports the counts —
   ground "already standing on its line" was level enough to need nothing, and a shoulder that moved nothing
   on ground that was not level is one that did not run. It then runs the water line: every column of the
   build's edge that carries water is an outlet, and where that water stands more than twelve blocks over
   the first dry ground outside it, a bank is built under it - a bed one block below the water, falling one
   block per block out until it meets the ground. Nothing is cut. The report adds the outlets found and the
   columns built out.
6. **Walk it.** `/tmcity goto`, then `/tmcity status` for which band it is on and whether the shoulder is done.
7. **After a re-cut.** Replace the folder, `/tmcity relay`, `/tmcity band 8`, and `/tmcity apron` again.

**What ships now.** The cut is in the jar and a world raises the city without a command: `CityCommands.rouse`
watches the pin at `6587, 142, -3736` and, once a player comes within 160 blocks of the city's box, lays the cut a
piece every four ticks over the floor the generator puts there (`ArdaMap.PLANTED`, on since 3 December 2026). No
structure generates it - `TolkienStructureProvider.ASSEMBLIES` is empty - so `/tmcity` remains the hand for a
re-cut band by band, and the marker file is the world's own; a city raised from the pin has none, and the hands
take the corner from `Pins.SOURCE` when the world holds no marker.
