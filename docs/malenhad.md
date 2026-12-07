# Malenhad

The sheet's marsh in Angmar's west, and what a pass over it would take. A working note, not a plan of record:
nothing here is built, flooded or written into a world, and no column has been walked. The place, the ground
round it and the sourcing list for the rest of the sheet are in `carn-dum-region.md`; this is only the marsh.

## The ground

The pin is `3680, -7040`, **82** in `arda_ground` - the region doc's Malenhad pin a little west at `3648,
-7040` is 83, and the two are the same ground. Angmar's cells are 1,572,864 blocks, `x 3584..4607`, `z
-8192..-6657`, and the marsh is the low ground of their west.

**The cutoff is a choice, so it is named.** The rule measured here is *ground at or below 88, plus every drawn
water column, connected to the pin*: it is the reading this note began with, and it sits above the marsh's own
82 to 86 band. It is not a boundary, though. `ArdaMap` draws the sea at 25, so any cutoff of 26 or more joins
the fen to the ocean, and the walk then runs out along the seaboard as readily as round the fen - on a 1,100
by 1,400 box at step 8, the 88 walk returned 4,323,456 blocks and was still standing on the sample edge. What
ended that walk was the box.

So the extent is quoted inside Angmar's cells, with the cutoff shown against its neighbours:

| connected ground | blocks | of Angmar | drawn water in it | stops inside the district |
|---|---|---|---|---|
| the drawn water alone | 69,456 | 4% | 100% | no |
| at or below 82, plus water | 76,816 | 5% | 90% | no |
| at or below 84, plus water | 106,656 | 7% | 65% | no |
| at or below 86, plus water | 154,272 | 10% | 45% | no |
| **at or below 88, plus water** | **175,376** | 11% | 40% | no |
| at or below 90, plus water | 192,192 | 12% | 36% | no |

Three things in that table matter more than its top row.

- **The water does not move.** Every row from 82 to 90 holds exactly **69,456 blocks** of drawn water: the
  cutoff only adds the dry ground between the channels, and water falls from 90% of the walk at 82 to 36% at
  90 as it does. The number measures the low ground round the fen, not the fen.
- **No row stops inside the district.** Every one reaches `x 3584` and `z -6660`, Angmar's west and north
  edges, and even the drawn water alone leaves the district to the west, where the channels run on toward the
  coast. Each figure is a sock cut at the district line, not an edge the drawing has.
- **The headline is the 88 row**: **175,376 blocks, 11% of Angmar, 40% of it water**, ground 79 to 111, median
  85, spanning `x 3584..3936`, `z -7640..-6660`. It is a convention and not a feature - the walk grows by
  about twenty thousand blocks for the two blocks of cutoff either side of it, and nothing in the drawing
  marks 88. What makes it usable is that it is stated, bounded by the district, and 40% of it is the water
  that does not change.

The first reading of this - 103,008 blocks - was the same walk inside a 340 by 460 sample box, and on a box of
1,100 by 1,400 the 88 walk reaches 453,264 before the box ends it. It measured the box.

Two things about that water change what a pass has to do.

- **It is all river, not lakes.** Sampled across Angmar at the drawing's eight blocks there are 1,117 river
  samples and 0 lake samples, so the `LAKE_DEPTH = 6` bed never applies here. `ArdaMap.riverDepth` settles the
  level, and its own javadoc says it: at the channel the answer is nothing, because the water is laid at the
  ground it is drawn on. The sheet standing in the marsh is therefore **one block deep over ground at its own
  height**, not a trench.
- **The water is already there.** The generator floods every drawn water column to its drawn height, so two
  fifths of the walk is standing water today. It is drawn at eight blocks to the pixel, though, so its
  shorelines are **8-by-8 staircases** and its banks step by whole pixels. What is missing is everything below
  that resolution: the mud, the reeds, the drowned stumps, and the pools in the hollows the drawing left dry.

One water line is the wrong instrument for the walk, which the numbers say plainly:

| a single line | columns it floods | two or more under it |
|---|---|---|
| 82 | 10.6% | 2.4% |
| 83 | 18.3% | 5.8% |
| 84 | 33.0% | 10.6% |
| 85 | 51.0% | 18.3% |
| 86 | 69.1% | 33.0% |

A line at 84 would flood a third of it and leave a tenth under two or more blocks of water - a sheet and not a
fen; at 82 it floods a tenth and leaves nine tenths dry. The marsh the drawing has is a dozen pools at a dozen
levels, which is exactly what the pack's own pool feature already does.

## What the pack already has

### Reeds

`tolkienmobs:reed` is `TolkienReedBlock extends SugarCaneBlock`: the plant, the growth and the survival test
all come from the cane, and the model and texture are the mod's own. Its rule is the marsh's and not the cane
field's - it takes its root on any wet-footed ground (the dirt tag, the sand tag, `minecraft:mud`,
`minecraft:muddy_mangrove_roots`, clay or gravel) with water at its own level **or within three blocks below
or beside it**, which is what lets a reed stand on a tussock above a pool. It is placed as a one-high column
in a clump (`BLOCK_COLUMN`, `REEDS_KEY`), with `PLACED_SHORE_REEDS` and `PLACED_RIVER_REEDS` already built on
it, and its blockstate and model are hand-written in `src/main/resources`, so there is nothing to generate.

### Mud

`MudSplatterFeature` takes a column of grass and lays `minecraft:mud` in it, with podzol and a brown mushroom
as the dry variant. It is in `marshesGen` as `PLACED_MUD_SPLATTER`. The blocks a reed needs are the same set:
mud, muddy roots, clay, gravel. Mud and reeds are already designed to meet.

### Drowned stumps

`StumpFeature` is nearly it: a `tolkienmobs:log_fangornoak` stump standing in `rooted_dirt` or `coarse_dirt`,
with a `dead_bush` on top, and the ground round the foot turned to rooted dirt. One catch - its `placeOn` asks
for `minecraft:grass_block`, so as written a stump cannot stand in a marsh. The blocks are right; the
predicate is the grass's.

### Pools

`MarshPoolFeature` is the pack's own answer to a marsh drawn dry, and it is the primitive this pass wants: a
disc of radius 3 to 8, the water line read from the **lowest ground anywhere in the disc** rather than from
its origin, every column up to 3 above that line cut down and flooded, a lip of 3 left as the bank, a middle
no deeper than 3, and the whole pool kept inside the one chunk it is decorated in. It runs in `marshesGen` as
`PLACED_MARSH_POOLS` (two to a chunk) and in `deadMarshesGen`.

### The whole marsh, already assembled

`marshesGen` is a complete fen: marsh trees, marsh grass, swamp milkweed, marsh flowers, dead bushes, both
mushrooms, mud splatter, marsh pools, shore reeds, pumpkins, waterlilies and clay disks in the ground. The
biomes exist - `TolkienBiomes.MARSHES` and `DEAD_MARSHES`, tagged SWAMP, WET and HOSTILE - and `ArdaMap`
already fills `Country.MARSHES` into cells of its own.

What the pack does **not** have is the three things a pass needs: a stump that accepts mud, a marsh that can
be laid on ground already generated, and any way to reach either from a command.

## Why generation cannot supply it

- **A country is chosen per drawn cell and carries its own height.** `Country.MARSHES(TolkienBiomes.MARSHES,
  64, 3, true)` is a base ground of 64 wandering by 3; Angmar's cells are drawn at 79 to 92. Painting that
  district as marsh would drop its ground by nearly twenty blocks and change the drawing for every world made
  from it, not just this one.
- **There is no per-district biome.** `ArdaBiomeSource.OVERLAYS` is water biomes only - river, lake, sea - and
  every other biome comes from `ArdaMap.sample`, which answers the cell's country. There is nothing to point
  at a rectangle inside Angmar.
- **A generated chunk keeps what it has.** Its biome and its ground are in the save; `chunk_trim.py` will take
  chunks out so the world makes them again, but it makes them as the same country. Regenerating the marsh
  gives the marsh back with the same 8-block staircase and no reeds.

So this is a world edit, and it will be one whatever else happens to the drawing.

## The shape of the script

`tools/marsh_fill.py`, in the family of `cut_world.py` and `chunk_trim.py` - the two tools that already read
and write a save's region files - and not a command, and not a template:

- **Not a template.** A template is a fixed box, and the marsh has to follow ground that moves thirteen blocks
  across a hundred and seventy thousand columns. Laid flat it floats over the hollows; laid on the deepest
  column it buries the tussocks.
- **Not a command.** `/tmcut` writes what a build asks for - place a template, drape a ring - and the one job
  that dresses ground, `drape`, fills it flat, which is the opposite of a bog. Nearly seven hundred chunks of
  per-column decisions is offline work and not a tick budget, and the command layer has no pool.
- **A script reads the water the world already laid**, which is the whole trick: the levels do not have to be
  invented, only the ground round them changed.

Its shape:

    python tools/marsh_fill.py --world run/saves/<name> --from 3584,-7640 --to 3936,-6660 [--dry-run]

Per column, in this order:

1. **A water column keeps its surface.** Its bed and its rim are what the pass touches: the 8-block staircase
   is rounded on the shoreline columns, cutting or filling a block or two so the edge wanders rather than
   steps.
2. **A hollow with no water** is a pool by `MarshPoolFeature`'s own rule - the lowest ground in a disc of 3 to
   8, cut up to 3 above that line, a lip of 3 for the bank, a middle no deeper than 3.
3. **Dry ground within three of water** takes mud, and the reed's own test is run on each candidate column
   before a reed is placed - water within 3, wet-footed below - so a bank the reed would refuse stays bare.
4. **Scattered through the mud and the shallows**, fangornoak stumps in rooted dirt with dead bushes.

It writes only the chunks it changed, prints what it laid (columns of water, pools, mud, reeds, stumps) and
takes `--dry-run` to print the same counts and write nothing. At 175,376 columns and 685 chunks the write is
the work of seconds.

Two things it must not do:

- **Take its levels from `arda_view.drawn_water`.** That tool is written on the overworld's waterline - `SEA,
  FLOOR, CROWN = 63, 74, 318` - while `arda_ground` reads the drawing's 25, and it answers 64 for a column
  `arda_ground` puts at 82. The levels come from the save.
- **Assume a reed will stand.** Its survival test is cheap to run and is the only thing that decides whether
  the bank it was planted on is wet enough.

## The decisions this leaves

### Ice

`angmarGen` ends with `BiomeDefaultFeatures.addSurfaceFreezing`, so exposed water at the surface freezes as
ice. The marsh's one-block sheet would therefore come out frozen for much of the year, with the reeds standing
through it. **A frozen fen is a defensible Angmar** - ice, snow on the tussocks, brown reeds - but it is a
choice and not an accident, and the alternatives are closed: there is no per-district biome to keep the water
liquid, and making the country marsh would move its ground twenty blocks (above). The only other answer is to
leave the water out - mud, stumps and reeds with no pools - which loses the thing the drawing is made of. So:
a frozen fen, or a fen of mud and no water.

### The stumps

Two ways, and they are different work. **Widen `StumpFeature.placeOn`** to accept mud and shallow water - one
predicate, and the feature then stands stumps in any marsh the mod makes, including the Wetwang's - or **have
the script place the blocks directly** and leave the feature for the grass it was written for. The first is
the better fix for the pack; the second is the safer one for a single district.

### How much of the staircase

The drawing is eight blocks to the pixel, so the marsh's shoreline arrives as 8-by-8 steps. Rounding all of it
means cutting and filling every water edge in the district; rounding none leaves a marsh with pixel edges,
which reads as a flood fill and not as ground. The middle - round the edges a visitor can stand on, leave the
ones inside the sheet alone - is probably the honest one, and it is a choice to make against the save rather
than against the numbers.

## What is not known

- **No world has been touched.** The whole note is the drawing read through `arda_ground` and the water masks;
  the script does not exist, and the levels it would use are the generator's, unread.
- **Every extent here is a floor, and the district is the only boundary.** All six walks reach Angmar's west
  and north edges, so 175,376 blocks is where the count was cut rather than where the fen ends, and the fen's
  channels run on west of the district line.
- **The reed's reach is 3 and the pool's lip is 3**, so where they meet is geometry rather than a guarantee:
  some pool rims will take reeds and some will not, and which is which is only visible in a world.
- **Ice is untested here.** The freezing is `angmarGen`'s list and not a measurement: how much of the year a
  pool at 82 stands as ice is the biome's temperature and the world's calendar, neither of which has been
  read.
