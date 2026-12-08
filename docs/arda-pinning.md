# Pinning a location

Everything needed to put a location where it was scouted: the commands, what a pin does to placement, and
the ground the two chapters still want.

Ground is otherwise **surveyed from the drawing** - a country's middle, then a cell's middle, then the
nearest column inside that search that will take the footprint. That answers "somewhere in this part of the
country", which is the right answer for a world nobody has walked. A scout flying a generated world, finding
the gap between the crags or the dry bench above the water, is answering "here" - and a pin is how that
answer is kept.

## The commands

Creative, or a gamemaster-level operator (op 2), standing in **Arda**. The pin is read by the campaign's own
placement, so an overworld coordinate would mean nothing.

| command | what it does |
| --- | --- |
| `/tmpin place <id>` | Pins a catalogue **name** at the caller's feet: `rivendell`, `thorenhad`, `barachen`, `ford`, `keystone`, `carndum`, or any of the sixteen place ids. |
| `/tmpin build <name>` | Pins a **building** at the caller's feet: `camp` / `elledancamp`, `tent`, `ruin`, `cave` / `cave1`, `cave2`, `cave3`, `gloincamp`, `sheltercave`, `gundabad` / `keep`, `weathertop`, `castle`, `arena`, or a full template id. |
| `/tmpin list`, or no argument | What this world has pinned, and what the build pins for every world. |
| `/tmpin checklist` | The sixteen locations the two chapters ask for, each marked `this world`, `every world` or `not pinned`, with a count at the top. Places nothing. |
| `/tmpin remove <name>` | Forgets this world's pin for that name. A pin written into the build is in the jar, not the world, and this does not touch it. |

`place` and `build` are separate branches because one word can be both: Weathertop is a name announced on
arrival and a hilltop template raised for a page, and so are Gundabad and Gloin's camp.

## The two kinds of location

| kind | key it is pinned under | who reads it | what it is |
| --- | --- | --- | --- |
| a **name** | the catalogue id, e.g. `rivendell` | `Places.ensure` | a circle of ground announced on arrival, with folk standing in it |
| a **building** | the template id, e.g. `tolkienmobs:key_structures/elledancamp` | `Sites.survey` | ground raised for the player who was sent to it |

## What a pin changes

- **A name** stands exactly at the pinned block. The cell survey is skipped, and so is the one-name-per-cell
  spacing rule. This is also the only way a name stands where the drawing paints nothing at all: the valley,
  whose columns never sample as Imladris, so pinning `rivendell` is what lets the pages that need Elrond,
  Glorfindel and Legolas be finished.
- **A building** has its spot taken as given; the survey is skipped. The laying still measures the footprint
  and seats it - highest column under it, fill underneath - so the pin decides *where* and the ground decides
  *how it sits*. A building pinned on ground the world made badly is lifted and underpinned, not left hanging.
- **Anything unpinned** is surveyed from the drawing exactly as before, so an empty table works.
- **The y** is a note of the surface the scout stood on. It is not used to seat a building, so a y a block or
  two out is not an error.

## Markers on the ground

A location is scouted by standing on the block it belongs on and placing a `tolkienmobs:block_ammolite` there -
called simply "a marker" in conversation. Two markers side by side are a doorway and its road end: the first is
the block the door itself stands over, the second is the last block of the road that reaches it - so one visit
gives a build its door and the route from the previous place. A third marker, and any after it, is a **body's
feet**: ground level, where an NPC stands at that build. A cut's corners are marked when a build is captured.

The markers are read back out of the save rather than transcribed:

```
python tools/ammolite_markers.py --world "run/saves/Scouting World" --dim tolkienmobs:arda
python tools/ammolite_markers.py --world "run/saves/Scouting World" --dim tolkienmobs:arda \
    --compare rivendell:5200,75,-3370 --compare "the wood ruin:4782,79,-3058"
```

It groups markers standing within a few blocks of each other - a doorway and the road end one block outside it,
or a cut's corners - and prints every group with its own coordinates; `--compare` prints each group's distance to
a known pin, which is how a marker is read against the ground it is supposed to mark without going back into the
game. Only `block_ammolite` counts: `pane_ammolite` and `ore_ammolite` are reported and left alone, since the ore
is generated ground and a marker is something a person put down.

A marker only exists in the world it was walked in. Nothing in normal play lays one, no generated world contains
one, and no cleanup is owed - the coordinates are the part that travels, through `Pins.SOURCE`.

A marker is a placeholder rather than scenery. Code that places what the marker marks consumes it - the stone
replaces it, the keeper or the steed stands where it stood (`<building>.keeper`, `<building>.body`) - so a
finished world does not keep a scout's ammolite
in it, and the next reader cannot mistake it for a player's leftover. Where a marker has been walked it is pinned
in `Pins.SOURCE` under the key it serves, and the code reads the pin rather than guessing the spot from a
template's shape.


## Buildings the world raises

A building pinned for every world is not waiting for a page. `Sites` walks every pinned build - the chapter's own list
(`SCENERY` - Elladan's camp, Barachen's fire, the wood ruin and the three crags) and every pin that names a template -
on the clock it already looks at where a player is standing, and for each one not standing in this world it plants a
site at the pin and builds it once a player is within four chunks. A pin is therefore the whole of adding a building:
scout it, write it down, and the next world has it standing there. Chapter one is the same six either way, since all
of its buildings are pinned and were on the list already; the rule is what will carry chapter two's four and the last
act's pair the day their pins are walked. Pages do not decide what exists - they decide who
is at a place and what they say - so a page that names a building already raised finds that building and
`Sites.standing` answers with it rather than raising a second. A world that has just been generated therefore has both camps, the ruin the rider
lies in and all three caves in it whether anybody has taken a page to them, and a page that names one is answered
with the ground already standing rather than a second copy.

The planting is cheap - a pin lookup and a template's own size - and nothing is raised until the chunks are
loaded, which is the same rule a page's own site is held to. Nothing here builds at a distance.

A pin also outranks a spot that was already written down. A building planted before its pin was walked is holding
the drawing's guess, so re-pinning it in the world re-seats the site at the pin the next time a player comes near -
which is what makes a newly walked pin the place a building rises from then on. Ground that is already built is not
moved: a camp standing at an old pin stays standing, and a second one is not raised beside it.

A site recorded as standing is checked against the ground before it is dressed, once a session. A world can keep the
record and lose the building - a save copied without the region files that held it is the case this was found on -
and a world that trusted the record forever dressed a camp that was not there and never raised it again. A sample of
the template's own blocks decides it: mostly present, the record stands; mostly gone, the site is forgotten and the
building raised from its pin.

Elladan's camp is raised only this way: the worldgen anchor it used to have at `4864, 0, -3328` is retired, so
the camp a world holds is the one at the pin and never a second at a cell middle. A camp stands with one of the
mod's folk at its fire - the keeper, two blocks outside the door the build is seated by - and the ruin keeps the
black steed its rider came off, standing where the ground was. The crags are raised empty, since what is at those
belongs to the page that sends you there.

Every building the world lays lays a milestone with it: `Sites` reads the entrance from the doorway table and
stands the stone two blocks out from the door and one block to the side, on the ground. A stone used to be
planted by each page that sent a player to the place, which is what put a second one at a camp whenever a second
page named it; ground that carries its own stone is stoned once, in the same spot in every world. The hall a
page is handed over in keeps the stone at its giver.

One stone stands on ground that has no build of ours under it: the valley's. `Sites` keeps a small table of them
(`STANDING`), each pinned under its own key, and stands the stone the first time a player comes near the spot - so
Rivendell's milestone lives at the city rather than wherever a page's giver happens to be standing. Its key is
`rivendell.stone`, and it is pinned at **6881, 212, -3512**, marked inside the city once it was standing; the
page-time hall stone is retired in favour of it.

The doorway table is also where a build's facing comes from. Each entry records the column on the footprint's
edge that is the doorway, the layer its sill sits on and the direction the gap opens onto the outside, so the
seat, the keeper and the stone are all measured from numbers the cut already supplies and nothing has to be told
which way round a building is. The ruin's door and the arena's are cut in a corner, where the entrance itself
does not say which face it is in: both take the direction the road reaches them by, and those are the two lines
to change if one of them ever seems to face the wrong way.

A crag's pin is a sighting point, not a doorway: it marks ground close enough to see the hill from, and the way
in is the player's to find. Nothing here records which side a cave mouth opens on, and nothing needs to.

## A pin in the world's own generation

The pins above are read while the game runs: `Places` and `Sites` ask for one when a page needs a location.
A build can also be pinned into the world's **generation**, so it is standing in a world nobody has walked,
with no command typed and no pass left to run.

A pinned build is one template and one anchor block, placed by a structure type and a placement of its own:

- **`tolkienmobs:pinned` structure** places the pieces of one pool at the chunk's own corner, rounded out by
  the anchor's place inside that chunk, and seats them on the ground under them - the start is projected onto
  `WORLD_SURFACE_WG` and bearded beneath. The same anchor therefore stands on the same hillside in every
  world, because the ground under it is drawn rather than walked.
- **`tolkienmobs:pinned` placement** answers for exactly one chunk, the one holding the anchor, and no other.
  Vanilla's `random_spread` cannot be asked for a block at all: its cells are a hash of the seed, which is
  why every scattered build in the mod is a scatter.
- The anchor is a **block**, not a cell. A cell is the drawing's precision and a build needs the block; a
  cell middle works anyway, being 512 blocks from its neighbour's and always on a chunk corner, which is how
  Thorenhad's camp is pinned.

What it costs the world: nothing at startup. A structure's start places its pieces as the chunks they touch
are made, so a one-piece camp and a five-hundred-piece city both arrive the way the terrain around them does
- when someone walks there.

The first is `tolkienmobs:thorenhad_camp`: Elladan's camp, `key_structures/elledancamp`, pinned at
Thorenhad's own cell middle, **4864, 0, -3328**, in the Trollshaws. Every build the campaign names follows
the same shape - one `Pinned` line in `TolkienStructureProvider.PINNED_BUILDS`, and the datagen writes the
structure, its one-element pool, the set carrying the placement, and the `has_structure/` tag.

**A build that is a whole cut** is pinned the same way, with `tolkienmobs:piece_layout` in place of
`tolkienmobs:pinned`. That structure carries the cut's corner and its own piece table - a template and the step
from the corner, for every piece - and places each one there with no ground reading, no rotation and no terrain
adaptation, because the floor a cut was taken against is the build's and not the world's. The table is not
transcribed: the data generator reads the cut's own `.parts` file out of the jar, the same file `CityCommands`
lays bands from, so a piece goes on the same block whether a world generated it or an operator asked for it.
Rivendell was the first - 330 pieces from **6587, 142, -3736**, tagged for Imladris and the Trollshaws - and its
shoulder is the drape's business, run after the city is standing. It does not generate as an assembly now
(`TolkienStructureProvider.ASSEMBLIES` is empty): the cut is raised at the pin by `CityCommands.rouse` when a
player comes near, which is why the pin below is what places it.

## Keeping a pin for every world

Every pin prints its own source line:

```
For every world, add to Pins.SOURCE: Map.entry("thorenhad", new BlockPos(4864, 157, -3328)),
```

Send that line back and it goes into `Pins.SOURCE`, which holds in every world including one nobody has
walked. Lookup order is **world pin -> source pin -> the drawing**: a spot chosen in this save outranks one
written into the build.

## The ground to scout

### Chapter one - the Trollshaws and the valley

| pages | location | pin as | what to look for |
| --- | --- | --- | --- |
| 1, 2, 5, 6, 7, 8, 12, 13, 14, 15 | Rivendell, where the Elves stand | `place rivendell` | pinned at **6587, 142, -3736** - the cut's own low corner of its 544 by 384 footprint, which is the block `/tmcity` plants the corner on, covering x 6587..7130 by z -3736..-3353 - on ground the map now lays for it - its floor at 142 and its massif at the crown 318 from the footprint's edge outward (`PLANTED = true`); **unblocks every page whose giver or turn-in is Elrond, Glorfindel or Legolas**, and chapter two's 2-1, 2-10 and 2-11 come back to the same city |
| 2, 3, 4, 5, 8, 9, 10, 11, 12 | Thorenhad, Elladan's camp | `place thorenhad` | level ground a walk east of the valley, off the road |
| 2, 4, 8 | Elladan's camp itself | `build camp` | 16 by 8 by 16; about 16 by 16 of level ground |
| 3 | the wood ruin the black horse lies in | `build ruin` | a standing wall in the channels south of the road; about fourteen blocks across |
| 6 | the ford the beryl is carried to | `place ford` | **water the road can cross** - the drawn cell has neither water nor the road |
| 9 | Bandrith's, Hoklond's and Sholdroth's | `build cave`, `cave2`, `cave3` | three hillsides; each crag is cut rock and seats nine to ten blocks into the ground |
| 10, 11 | Barachen's fire | `place barachen` | level ground south of the road |
| 14 | Matuna's lair | `build cave4` | a crag of its own, `troll_cave_4`, cut like the three the stone asks in; a marker at the hillside pins it |

### Chapter two - the Misty Mountains and Angmar

| page | location | pin as | what to look for |
| --- | --- | --- | --- |
| 2-1, 2-4 | Gloin's camp at the pass mouth | `build gloincamp` | 28 by 8 by 22, door in the middle of its south wall; the Gladden side of the High Pass |
| 2-3, 2-6, 2-7 | Gundabad | `build gundabad` | **122 by 183 by 26** - the biggest ground ask in the pack; a Hithaeglir shelf that will take it. No pin is written for it today, so it searches out from the range's middle, and a pin is what would stop that search |
| 2-5 | the vault at the source of the Bruinen | `place keystone` | the ruin the key-stone sits in |
| 2-8, 2-11 | Carn Dum | `place carndum` | the camps on its borders; the wight is a hunt, so the circle is all the ground it needs |

### The last act

| page | location | pin as | what to look for |
| --- | --- | --- | --- |
| the castle | the Witch-king's keep | `build castle` | Angmar, ground for a castle |
| the arena | beneath the castle | `build arena` | the shelf it was cut for |

### What needs no pin

Five quarries are stood up ahead of the player rather than at a place: the Giant in the valley of the
giants, Ulmug's goblins, Dugorim below Gundabad's stair, the barrow-wight in Carn Dum, and the Rider.

The rest of the catalogue - `greenway`, `barrows`, `hobbiton`, `bree`, `weathertop`, `forsakeninn`, `tharbad`, `oldforest`,
`vault`, `gloin`, `gundabad` as a name - is vocabulary no page in either chapter names by id.

## Checking progress

`/tmpin checklist` prints the sixteen - the six names first, then the ten buildings - with the ones still
leaning on the drawing marked `not pinned`, and a count at the top. Its keys come from the `Sites`
constants, so a checklist line and a placement can never disagree about what counts as pinned.

## Notes and traps

- A pin on a key nothing references yet does nothing. Pin it anyway if you like; it applies the moment the
  page or the building names that key.
- A world pin lives in the save. A source pin lives in the jar. `/tmpin remove` only removes the first.
- Pinning a name skips the spacing rule deliberately - two names may be pinned inside one cell.
- A building still has to find ground: the pin is a target, not a guarantee, and `build` waits until the
  player is within four chunks before it lays anything.

## See also

`arda-pins.md` - the pin table itself, and what a pin is. `arda-faces.md` - the named cast and their art.
