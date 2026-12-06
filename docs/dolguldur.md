# Dol Guldur, cut and shipped

The fortress in the southern Mirkwood, boxed by four ammolite markers the owner placed in the `Dol Guldur`
save's overworld and cut into a build the world can ask for by name. Every number here was read out of that
save with `tools/ammolite_markers.py` and `tools/grab_build.py`, and out of the pieces themselves once they
were cut - nothing is a guess about what stands in the box.

## The markers

Four single blocks of `tolkienmobs:block_ammolite`, all at **y 50**, at the four corners of the build:

| | |
| --- | --- |
| north-west | 912, 50, 880 |
| north-east | 1135, 50, 880 |
| south-west | 912, 50, 1103 |
| south-east | 1135, 50, 1103 |

Nothing else of the mod's ammolite was scored in the scan, and the markers themselves are not in the cut: the
pieces hold none of them.

## The box

**x 912 to 1135, z 880 to 1103, y 50 to 159** - 224 by 110 by 224, which is 5,521,600 cells. Everything
inside the four markers and above their course is kept, and nothing below y 50 is: the box under the markers
is the world's own stone and bedrock, and the owner asked for the markers up.

The build's own material spans **x 913 to 1135, z 882 to 1097** and reaches **y 159**, so it sits inside the
markers with the corners clear - a wall or a tower at the box's edge would have meant the box was cut short,
and none is.

## What the box holds

**1,005,407 blocks, 31 kinds, 155 block states.** It is a fortress standing on a hill and not a building on
air: the cut carries the ground the fortress is set into, which is what the markers ask for - stone, dirt,
coarse dirt, red sand, podzol and grass, with every log and every leaf in it now Mirkwood's.

| the build's own material | blocks |
| --- | --- |
| dark stone bricks | 3,421 |
| cracked dark stone bricks | 2,905 |
| mossy dark stone bricks | 2,751 |
| dark stone brick stairs | 1,445 |
| cobbled dark stone | 677 |
| cobbled dark stone stairs | 592 |
| cobweb | 355 |
| dark stone brick slab | 116 |

That is **12,457 blocks of built material over 224 columns** - the dark stone brick and cobble families,
cobweb, iron, glass, fire and the like; the rest of the box is the hill and its wood.

## The palette

The cut came out of the save in vanilla stone brick and is worn now in **the mod's dark stone family**:
stone bricks, its cracked and mossy forms, cobble and its mossy form, and each family's stairs, slabs and
walls, all the way down through the foundation courses. The swap is a palette edit and not a rebuild, so
every shape is the one the builder made - stairs keep their facing, half and shape, slabs keep bottom, top
or double, walls keep the sides they connect to.

| the save had | the cut wears | blocks |
| --- | --- | --- |
| stone bricks | dark stone bricks | 3,421 |
| cracked stone bricks | cracked dark stone bricks | 2,905 |
| mossy stone bricks | mossy dark stone bricks | 2,751 |
| stone brick stairs | dark stone brick stairs | 1,445 |
| cobblestone | cobbled dark stone | 677 |
| cobblestone stairs | cobbled dark stone stairs | 592 |
| stone brick slab | dark stone brick slab | 116 |
| cobblestone wall | cobbled dark stone wall | 98 |
| cobblestone slab | cobbled dark stone slab | 31 |
| mossy cobblestone | mossy cobbled dark stone | 7 |
| mossy cobblestone wall | mossy cobbled dark stone wall | 3 |

**12,046 blocks, in 16 of the 33 pieces** - the other 17 are pure hillside and carry none of the stone work.
Nothing else moved for this swap: the hill's stone, dirt, coarse dirt, podzol and grass and the cobwebs are
the ones the save had, and the ground, the bars and the rest of the vanilla that used to stand in the box has
its own swap below. Plain `stone` is deliberately not in it, because the stone in this box is the hill the
fortress stands on and not the build.

### Wood and leaves

The timber and the trees go the same way, so the build reads as Mirkwood's own and lands in Mirkwood without
looking imported:

| the save had | the cut wears | blocks |
| --- | --- | --- |
| oak, dark oak and birch logs | mirkwood log | 7,329 |
| oak and birch wood | mirkwood wood | 164 |
| oak fence | mirkwood fence | 6 |
| oak, birch and jungle leaves | hardened mirkwood leaves | 30,122 |

**37,621 blocks.** The logs and the wood keep their axis and the fence keeps the sides it connects to. The
leaves lose their state entirely: `hardened_leaves_mirkwood` is a plain block - the mod's own frozen leaf,
the one its hardened-Mirkwood trees are grown from - while a vanilla leaf carries distance, persistent and
waterlogged, so those go with the swap. Hardened and not `leaves_mirkwood` so the trees in the cut do not
decay or shed once they are standing in a world. The vines stay vines - they are not wood - and the nether
brick fence stays nether brick.

### Ground and the spare pieces

Mirkwood's own floor is `woodlandFloor` in `TolkienSurfaceRules`: grass, dirt, coarse dirt and podzol, and
nothing else. Those four are native and were left alone - so were the stone the hill is made of and the
cobwebs, which the mod's `WebFeature` strings through Mirkwood's trees beside exactly the mirkwood wood and
hardened leaves this cut now holds. What the save's hill also carried was a badlands tint and a few pieces
from other places, and those are gone:

| the save had | the cut wears | blocks |
| --- | --- | --- |
| red sand | coarse dirt | 26,245 |
| sand | dirt | 5,092 |
| nether brick fence | mirkwood fence | 32 |
| iron bars | morguliron bars | 16 |
| orange stained glass pane | morguliron bars | 8 |
| netherrack | cobbled dark stone | 28 |
| dead bush | short grass | 1,297 |

**32,718 blocks.** The two ground pairs are chosen to keep the hill's roughness rather than flatten it to one
soil: the red sand was the dry stain through it and coarse dirt is the woodland's own dry ground, and the sand
was the palest patches. The nether brick fence is the railing on the timber walks - twenty of its neighbours
were mirkwood logs before the wood swap - so it becomes a mirkwood fence and keeps its connections. The iron
bars are a grille set in mossy dark brick, and the orange panes sit over the fire in the burnt pit; both are
morguliron's now, which is the right iron for Dol Guldur and the only window furniture the mod has. The
netherrack was that pit's floor, under its fire and lava, and is cobbled dark stone so the pit reads as
scorched stone rather than as a piece of the Nether. The dead bushes were the last desert tell on the hill and
are short grass. Grass and vines are vanilla still, but both take the biome's tint, so they come up Mirkwood's
own colour where the cut lands - there was nothing to swap.

The palette is checked against the pieces themselves, not by eye: every swapped block was counted out of
the cut after the edit, and the blockstates and models for the dark stone and the mirkwood families exist
under `src/generated/resources`. The before and after were also drawn from the pieces to look at, with
`tools/render_cut.py --cut dolguldur --before ad5120af` - the cut as it was first shipped beside the cut as
it stands, every block coloured from the pack's own texture by name: the same geometry, the fortress grey and
then dark, the canopy green and then Mirkwood's.

## The pieces

**33 pieces of 48, and a `dolguldur.parts` table**, in the jar at
`/data/tolkienmobs/structure/dolguldur/`: 25 in the low band, 6 in the band at 48 and 2 in the one at 96, so
the cut is 48 by 48 by the box's own 224 across and deep and three bands tall. 2.8 MB, because an empty piece
is not written and the pieces carry no air.

The table's sizes are **across, tall, deep**, the order `CutCommands.parts` reads them back as, and every
line was checked against its own piece's NBT size after the cut.

## The tool bug this cut found

`tools/cut_world.py` wrote its sizes **across, deep, tall** - the order the table was read in before the
Bucklebury fix, and not the order it is read in now. `CutCommands.lay` clips a piece to the table's tall for
its sky and its deep for its z, so a piece 32 deep and 48 tall would have lost its top sixteen courses on
every band: invisible on a 48-cube, which is why the tool's own cuts looked right until a piece was not one.
It writes across, tall, deep now.

**`hobbiton.parts` has the same transposition and is not fixed here.** Its tables read deep-then-tall - the
Shire's `48 42 48` pieces are written `48 48 42` - so the lay clips each of them six columns deep. Fixing it
is not a table edit: `CutCommands.fingerprint` hashes the table, so a corrected table is a different cut and
every world that holds the Shire would raise it again on its next start. That is the owner's call, not this
file's.

## The join on Arda's mound - 9200, 133, -712

The owner gave the site on 6 December 2026: the corner is **9200, 133, -712**, which centres the box on the
summit column of the drawn mound - `arda_ground.heights(9312, -600)` is 173, and the cut's own middle column
stands its ground on 173 - so the box is x 9200..9423, z -712..-489, y 133..242. `/tmcut place`,
`/tmcut clear` and `/tmcut drape` all read that corner.

Two passes ran in `Almost There` on 6 December and were measured back out of its region files:

| pass | what its own log said | what the save measures |
| --- | --- | --- |
| `/tmcut clear dolguldur 9200 133 -712` (12:54:13) | 49,482 columns cut back to the build, 843,572 blocks of the country removed, 50 deep at the worst, 0 trees left standing on its own ground, 7,842 columns of its edge kept a bank | the cut's own blocks are intact (30,122 leaves, 7,329 logs, 164 wood); the interior surface is the cut's own top for every column beyond the rim band and one block over it, up to twelve, in the band |
| `/tmcut drape dolguldur 9200 133 -712` (12:55:08) | 43,453 columns cut down, 5,481 built up, 0 left for the water | 0 ring columns with a fill top over air and 0 topped by a tree; the ring's ground matches a smoothstep from the cut's **tree-free** rim within +-2 across a 4,960-column window; against the drawing it is 10 under at one block out, 9 at eight, 6 at twenty, 3 at thirty-two and 0 from fifty-two out |

That second line is the fault the owner photographed from 9427, 159, -711 on 6 December, facing west along the
box's north-east corner: a straight twelve-block cliff on their left at the box's own line, and wide terraced
strips falling away on their right. The drape had not counted any crown as ground - the fill tops are all
ground and the crest is the tree-free rim - but the **rim is where the cut's trees stand**, so joining the ring
to the rim is joining it to the trees' roots: 266 of the 892 edge columns are topped by the cut's own tree,
and 213 stand three or more under the drawn ground (182 of them tree-topped). The clear had already kept a
bank of the country up to twelve over that rim, so inside the box the ground stood at the country's own level
and outside it the drape cut down to the rim, sixty blocks wide: a bowl round a build that was never in one,
with the bank's face left as the cliff.

## What the join does now

- **The line is the ground standing at the build's edge**, for every column and not only for decks and
  villages - `standing`, read down through leaves, wood and the air a bough reaches over. A join measured from
  a player's eye rather than from the cut's tile was already the rule for a deck; it is the rule for a hill
  cut's rim too.
- **The mountain's crest is that line**, not `edgeLine(at)` - `mound` takes the line as an argument.
- **An edge column that carries the cut's own trees** joins at the country's own ground outside it, a raise
  only, so a wall with a tree at its edge keeps the wall's line and a pier keeps the line it stands over.
- **A column the join leaves exactly as it stands keeps its trees**, and a fill takes the plants off the
  column it is laid through - the waterline is still read first, but nothing is cleared until the pass knows
  it is moving that column's ground.

- **The reach for a cut whose edge is its own ground is the shoulder's**, not the mountain's sixty:
  `/tmcut drape` passes `CutCommands.GROUND_REACH` 32 when the cut's table names a floor over the city's own
  `DECK_LIFT`, and `dolguldur.parts` now opens with `deck 39` - its rim's own top (172) over its corner (133).
  No column of the edge is `tall` over that floor, so the mountain is never planted at all and the join is the
  one-block-out cone: a bank as wide as the step it covers, nine to twelve columns here, with the ring beyond
  it left exactly as it stands.

**The save was then reset under it.** The first drape had already cut the ring, and no drape can put back
ground it did not take: dressed again at sixty blocks it laid **18,010** columns of fill over the bowl and left
a shallower ramp of made ground, which is worse to look at than the cut it was repairing - on 6 December the
chunks round the corner (chunk x 570..593, z -49..-27: the box, its sixty-block ring and two chunks of margin,
552 chunk slots plus 65 entity and 1 POI chunk) were taken out of `Almost There`'s region files instead, with
the originals kept in `build/tmp/save_backup/`. The ground there generates from the drawing again, so the next
pass starts from country no drape has touched: `place`, then `clear`, then `drape`, at the same corner. What
that should show is the ring untouched wherever the country already stands at the build's edge and a bank nine
to twelve columns wide where it does not.

### Trees buried in the bank - 6 December 2026

The stage-one drape left none, but the clear's bank puts ground on the build's own trees. A bank is measured
from the build's own top **with its trees left out**, so its line can land in the middle of one of them: the
grass cap goes on a leaf and the crown's trunk is taken off above it, and the tree reads as buried in the
ground - a block of ground sitting on a tree block with open air under it. Measured in `Almost There` after
`place`, `clear` and `drape`: **649 columns** of the box's own edge carry that, every one of them ground laid
directly on `hardened_leaves_mirkwood`, and the ring outside carries none - the band at the footprint's line
is the clear's (the drape returns before it at `CutCommands.RIM_REACH`).

Fixed on 6 December 2026 in `CutCommands.clearColumns`: where the cut draws its own trees up to the bank's
line there is no bank at all - the country over the build's ground still comes off, the cut's own blocks are
passed over, and the tree stands free on the ground it was drawn on. A column with no drawn wood over it is
graded exactly as before. **A world already dressed keeps its buried trees:** run `/tmcut clear` again at the
corner, which is what takes the cap off them, then `/tmcut drape`. **Not seen in a world:** the change is
compiled and the columns it applies to are the 649 measured here; the bank's new look at those columns has not
been looked at.

**Still open:** 31 edge columns stand three or more under the drawn ground with no tree on them, so their ring
is still carried down to the rim; the trees the first pass cut are gone from `Almost There` for good, so a fresh
world is where their staying is seen; and the towns' `DRESS_VERSION`s are deliberately not bumped, so a world
that holds a Shire, Bree, Bucklebury or Michel Delving keeps the ring it has. **Not seen in a world:** every
statement here is the save's own blocks and `tools/arda_ground.py`, not a client.

## What is ready, and what is not

- **Ready:** `/tmcut table dolguldur` and `/tmcut place dolguldur <x> <y> <z>` work in any world off the jar
  alone, and the folder is the same one a world's own pass would read.
- **Standing itself since 6 December 2026:** `DolGuldur.autospawn`, asked from the server's start pass
  (`MilestoneHandler.onServerStarted`, after the Carrock's) and pinned in `Pins.SOURCE` under `dolguldur` at the
  cut's own low north-west corner, 9,200, 133, -712 - the same block `/tmcut place` is given. Since the same day it
  runs the clear and the drape too, stepped a chunk and a band a tick: the section below is all four stages.

## It stands itself

`DolGuldur` copies the Carrock's pin and note and the Shire's clock. `autospawn` runs in the server's start pass
(`MilestoneHandler.onServerStarted`, after the Carrock's) and writes nothing: it reads the pin under `dolguldur` -
`Pins.SOURCE`, the cut's own low north-west corner at 9,200, 133, -712, the same block `/tmcut place` is given - and
opens a pass if this world holds no `_stands.txt` note for the fortress. `MilestoneHandler.onServerTick` steps that
pass through the three commands in the order they have to run, and the note holding the corner and the table's
fingerprint is written when the ring is dressed. A world whose note names this corner and this cut reads one line and
does nothing.

### The four stages, and what each one costs

| stage | one unit of it | units | what it is |
| --- | --- | --- | --- |
| ground | a chunk asked for with a forced ticket and taken | 342 | the 224-block box and the drape's 32-block ring |
| lay | one piece of the cut | 33 | `CutCommands.lay`, the command's own lay |
| clear | 200 columns of the footprint | 251 | `CutCommands.clearColumns`, the command's own sweep, a band at a time |
| drape | one step of the shared job | a few hundred | `Dressing.begin`, at the cut's own reach of 32 |

About a thousand ticks - fifty seconds to a minute - at no more than 5 ms of wall clock a tick. The clear is the banded
call the Shire's raise uses, and the drape is the stepping job it uses; neither is a second idea about how a cut's
footprint is cleared or how a ring is graded. Both read the cut's own pieces, so the pass dresses the same outline
`/tmcut clear` and `/tmcut drape` do.

### Why it is stepped and not done in the start

The lay alone is 196 chunks and the ring reaches 32 blocks out again, so the whole pass is 342 chunks and well over a
million block writes: the cut's 1,005,407 blocks, the country the clear takes out of the footprint - 843,572 blocks
when it ran by hand on 6 December - and the ring. `CutCommands.lay` and `CutCommands.clearColumns` both ask the level
for a chunk before they write into it, and a chunk that is not loaded is generated right there, so the same work inside
the start event would generate all of that on the thread still loading the world and say nothing in the log until it
was over. The Shire's raising measured that shape in its own first attempt: a single write into 1,326 freshly generated
chunks held a tick for forty-three seconds. Asked a chunk a tick, the same cost is paid in ticks that run thirty-odd
milliseconds - so the ground is asked for with a forced ticket and taken, one chunk a tick, as
`Hobbiton.Standing#awaitGround` does it, and the rest goes a piece, a band and a step a tick.

### A world with nobody on it

A dedicated server stops ticking its world after `pause-when-empty-seconds` with no players, and this pass runs before
anybody has logged in. The setting is moved to zero for the pass and put back when the fortress stands, the way the
Shire's pass does it, and a server stopped mid-pass gives it back as it goes. The Shire's log has the case the lift
exists for: `Server empty for 5 seconds, pausing` part way through, and the pass never took another step.

### A stop or a failure mid-pass

The forced tickets are given back when the ring is dressed and on a `ServerStoppedEvent`, so a server killed mid-pass
does not leave 342 chunks forced in `chunks.dat`. The note is written last, so a world that stopped anywhere in the pass
runs all four stages again on its next start rather than believing a half-graded fortress is whole; a piece that cannot
be read releases the ground and drops the pass with a warning.

### What this has not seen

Nothing here has been started in a world. The pin, the table's own extents (224 by 110 by 224, 33 pieces, bands at 0,
48 and 96), the pass's chunk rectangle (18 by 19) and the reach (32, from `deck 39` over the city's floor) are read off
the jar, and `compileJava` is the only check that ran. The stage order is the order the owner ran by hand on the box in
`Almost There` - place, clear, drape - and the passes are the commands' own, but no fresh world has been through it: the
ground the clear and the drape will meet there is the drawing's, not a world already graded once, and the join on that
ground is the thing to look at when a new world is made.

### Not a page's ground yet

There is no row in `Pins.NEEDED` and no catalogue name, because nothing in either chapter asks for Dol Guldur: the pin
is what stands the build, not what points a page at it.
