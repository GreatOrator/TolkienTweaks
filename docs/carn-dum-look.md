# Carn Dum - the castle, the palette it wears, and what the ground still needs

Written 7 December 2026, the same day the owner put the build in. `docs/carn-dum-ground.md` says which ground is
Carn Dum's and why the first three candidates were not; this file says what stands on it, what it is made of now,
and what is still to be built and graded before pages 33-36 can be walked.

## The shelf, 9 December 2026

The owner's look found the castle on a plain that falls from 109 to 85, so the town stood at the edge of its own ground
and the crag behind it had no hill to rise from. The north of Angmar is raised onto a shelf at **152** now, read by
`ArdaMap.carnDumShelf`: x 4,090..4,640 by z -8,160..-7,740 stands flat at 152, and outside it the ground climbs to the
shelf in terraces - 24 blocks of flat, wide enough for the small and middle pieces, then eight blocks of ramp that climb
a course every two, four courses to a step - until the steps meet the drawn plain. At 32 blocks a terrace the shelf's
foot is about eleven terraces and 350 blocks out, and its lowest terrace reads 108 against the 109 the owner named. A
drawn river or lake is left where it is.

Every level the crag is read over rises with the ground: the base and the slot's floor **152**, the west fin **287**, the
east fin **295**, the two ends **197**, and the stone line **195**. The town's crown stands at **264**, so the fins still
clear it by 23 and 31, and the bridge walks at **272**. The numbers below are the plain's reading, kept as the history
of how they were chosen.

## The shelf's shape, 10 December 2026

**Decided from three outlines, and drawn before any code.** The square box of 9 December read too squared where its
steps met the drawing, so three outlines were drawn from the drawing's own ground - the three pads, the ring, and the
ring with the castle at its north - and the owner chose the third: **one pad for each place, the castle's pad the north
of the mass, with the ring falling away south of it.** The steps are his numbers: **2 courses high, 14 blocks of tread**,
so one block of climb takes seven blocks of ground.

### The pads

Every place keeps a pad of its own, and a pad's top is the ground its pieces stand on. The castle's is the shelf's own
**152**; the rest step down from it, so the high ground begins at the castle and runs south.

| pad | block | radius | top |
|---|---|---|---|
| the castle | 4,336, -8,010 | 200 | **152** |
| Urugarth | 4,170, -7,850 | 145 | 138 |
| Himbar | 4,520, -7,900 | 155 | 134 |
| Gath Wor | 4,490, -7,620 | 155 | 144 |
| Balchorth | 4,150, -7,530 | 145 | 140 |

- **The castle's pad is the north of the mass.** Nothing is raised north of it, so it carries the crag's base at 152 and
  the town's plateau, and every other pad lies south. Its own footprint and eight blocks round it are held at its top -
  the seat, the town's plateau and the crag's slot floor all read that one level - and its outline wanders both ways
  outside that apron, so the mass is a mountain and not a disc.
- **A pad is flat to its outline, then stepped.** The outline is its radius, wobbled by 30% at 190 blocks and 12% at 70,
  and the distance out is nudged again by 3 blocks at 48 and 1.5 at 24. Both wobbles are read from the map's own hash, so
  they are the same every visit, and it is what turns five circles into a mass with bays and saddles. The castle's pad
  is the one that reads neither wobble.
- **The pads are joined, not five hills.** At 2 courses per 14 blocks one pad's skirt needs about 420 blocks to reach the
  drawn ground, so pads 200 to 400 apart meet along saddles. Only Balchorth's and Gath Wor's stand far enough south to
  read as ground of their own.

### The steps and the foot

- **2 courses a step, 14 blocks of tread.** A course every two over eight was the terrace the owner first asked for and
  read as a ramp; four courses over twenty-four was the first shelf and read as a stack.
- **The foot eases into the drawing over its last 12 blocks**, so the lowest step meets the ground it stands on without
  an edge.
- **No step within 8 blocks of drawn water.** The raise fades out over the next 40 and is full height from 48 blocks out,
  so a river or lake is never roofed and no slot is cut where the steps would have crossed it.
- **One mass only.** The water band cuts the skirt in two where the river crosses it, and only the piece the castle's pad
  stands on is kept, so nothing is left on the far bank.

### What the sheet came to

`docs/images/carn-dum-shelf-plan.png` is the sheet, drawn from `arda_ground` at one pixel to the block: the pads at their
own blocks, the nine places marked, the castle's footprint and the crag's box, a contour on every course, the drawing's
ground pale and its water blue.

- **1,145,741 ground columns raised**, over 1,334 by 1,420 blocks, top 152.
- **70,344 columns the old foot raised are left as drawn**, 47,588 of them within 40 blocks of water; the closest raised
  ground to water is **18 blocks**.
- **Built, 10 December 2026.** `ArdaMap.carnDumShelf` reads every rule above: the pads' tops and their ladder, the
  outline's wander on the drawing's own hash, the foot's ease over its last 12 courses, nothing raised inside 8 blocks of
  drawn water with the fade to 48, and one mass only. It answers x 3,500..4,970 by z -8,960..-7,230 before it reads any
  noise, and the water distance and the mass are read once over that box at 8 blocks a cell.
- **The sheet is drawn by a tool.** `tools/carn_shelf_sheet.py` draws it from the same rules the mod reads, so a change
  to the shape is one command away; the sheet's own pad was 190 and the built one is 200 with an apron.

### The trim box, and the ground it clears

The shape's raised ground runs **x 3,564..4,909 by z -8,897..-7,293** - 1,346 by 1,605 blocks - and the box that covers
it with a chunk of margin is **x 3,536..4,927 by z -8,928..-7,265**, 1,392 by 1,664 blocks and 9,048 chunks. The north
reach is the long one: the drawn plain there runs 60 to 76, so the foot needs some 560 blocks of terraces to come down from
152, where the south-east foot meets ground at 150 and stops after a step or two.

**Cleared for the ground, 10 December 2026:** a clear takes every chunk out of that box and the castle's record out of
`sites.dat` (61 to 60), so the next load makes the new ground and seats the castle on it, and copies each file it
rewrites to `run/chunk-trim-backup/<time>/` first. There were four: the shelf's first shape (9,069 chunks, 60.3 MB of
region files down to 16.1 MB, `20261209-171753` and `sites-before-20261209-171817.dat`); the four lower pads (6,940,
48.7 to 16.5 MB, `20261209-185101` and `sites-before-20261209-185107.dat`); the town's stair (5,449, 40.1 to 16.5 MB,
`20261209-191118` and `sites-before-20261209-191118.dat`), which a client then saved over; and the same clear done
again with the client closed (2,899, 28.9 to 16.5 MB, `20261210-032003` and `sites-before-20261210-032007.dat`), which
is the ground the world makes now.

**The box is cleared, and the shelf now fills it.** `carnDumShelf` lays the pads above, so a world opened on this build
makes the new ground inside the cleared box. The mass's own reach, x 3,564..4,909 by z -8,897..-7,293, stands inside the
box with some 30 blocks to spare at its nearest edge; the castle's pad is 200 with an eight-block apron that holds the
town's whole footprint at 152.

### The split mountain on the new shelf, 10 December 2026

`docs/images/carn-dum-crag-shelf.png` draws the crag standing on the pads above, from the mod's own numbers:
`crag_build.shape()` for the fins and the talus, the pads for the ground under them, and `ArdaMap`'s absolute levels.
North is up at two blocks to the pixel, a contour on every ten courses, and two sections under the plan - across the
fins through the slot's middle, and along the slot.

- **The slot's floor is 152**, the castle's pad, and the town's whole footprint reads 152 under it: the seat now lands at
  152 where the pre-shelf drawing had it at 100.
- **The town's crown stands at 264**, 112 over the plateau, and the fins are **287 west and 295 east** - 23 and 31 over
  the crown - 30 thick, with the 50-wide slot between them from z -8,110 to -8,001.
- **The south face is the wall the town backs onto**, 143 over the base, and the talus runs out 79 blocks west and 84
  east and north before it meets the shelf.
- **It is a drawing of heights, not a picture of the world.** What it cannot show is the dressing below.

### Angmar's own ground

The shelf changes a column's height and nothing else. The biome is the drawing's own country at that column -
`ArdaBiomeSource.getNoiseBiome` reads `ArdaMap.sample` and never the height - so every column the shelf raises stays
Angmar's, and `TolkienSurfaceRules.angmarSurface()` dresses it as it dresses the plain: stone above 195, stone where the
surface noise is over 0.25, coarse dirt down to -0.15, podzol to -0.5 and grass in the hollows, with the biome's own
freezing laying snow over all of it. The shelf therefore wears the same soil, the same ribs of broken stone and the same
snow as the country beside it, and only its shape is new. What it does not carry is the drawing's `ragged` noise, which
the pads' terraces replace.

### What the built shape comes to, 10 December 2026

`docs/images/carn-dum-shelf-now.png` is the shelf and the crag as the mod makes them, at one pixel to the block over
x 3,320..5,280 by z -9,020..-6,860, with nothing built on them. A contour runs on every terrace and a heavy one every
ten courses, the town's footprint and the slot are drawn where they will stand, the nine places carry the height the
world will seat them at, and a grid every 100 blocks lets a placement be read off the sheet. It is drawn from the same
rules as `ArdaMap` - the pads, the steps, the eased foot, the hold-off from drawn water and the crag - on
`arda_ground`'s drawing, so the heights are within a course or two rather than exact.

**The pads' sheet marks the flats, 10 December 2026.** `docs/images/carn-dum-shelf-pads.png` is the base with a
100-block grid and each pad's flat outlined in its own colour and named with the level it stands at - the castle 152,
Urugarth 138, Himbar 134, Gath Wor 144, Balchorth 140 - and the town's 145 by 169 footprint as a thin grey box. A
placement is planned on it against the same ground the bare sheet shows, and the bare sheet stays the original.

**The base sheet is the original, 10 December 2026.** `docs/images/carn-dum-shelf-base.png` is the same window with
nothing drawn on it - no grid, no places, no footprint, no lettering - so a plan is a copy of it and every copy
registers with the marked sheet. `tools/carn_shelf_sheet.py` writes it first, then draws the marked one over the same
ground.

| place | its pad's top | the drawn ground | the ground now |
|---|---|---|---|
| the castle | 152 | 87 | **152** |
| Urugarth | 138 | 101 | **138** |
| Himbar | 134 | 99 | **134** |
| Gath Wor | 144 | 163 | **144** |
| Balchorth | 140 | 164 | **140** |

**Ready to load, 10 December 2026:** the box is still clear of chunks and `/tmtp carndum` lands on the apron's south
at 4,336, 158, -7,823, so a client on this build makes the ground above and seats the castle on it.

### The four lower pads are flats, 10 December 2026

Every pad is a flat now, read as a cut as well as a fill. The owner asked for Urugarth and Himbar to have levels of
their own, and for the castle's pad to stay exactly as it is.

- **A pad's flat is its own top inside its own outline, and a bank outside it.** The bank climbed one step of two
  courses every fourteen blocks until it met the mass, the same rate the shelf's steps fall at. It is a six-course
  face since 10 December 2026, and the old rate beyond that: see *The pads stand on a hard edge* below.
- **Where two banks cross, the lower is the ground.** A cut leaves the lowest surface, and a bank only ever lowers
  what it covers, so no bank can raise ground or open a pit beside its flat.
- **The castle's own ground is never cut.** Its footprint, its wandering apron and its whole pad read 152 whatever the
  other four banks do, so the town and the crag's slot floor are untouched; 77,812 of the castle pad's 200-block disc
  read 152, the same as before the four were cut.
- **What the four read now:** Urugarth 138, Himbar 134, Gath Wor 144 and Balchorth 140, each with its own flat inside
  its radius. Urugarth and Himbar were ten and sixteen over their tops on the castle's skirt; Gath Wor and Balchorth
  were under the drawing at 163 and 164, and are cut into it.
- **The town's rim is a stair, not a wall.** The owner walked it and found the town's level a cliff: at Urugarth's side
  the ground fell 14 courses in one block, and at Himbar's 18. The cut may now stand no more than a step below the
  town's ground for every seven blocks outside it (`CARN_RIM` 7), so the plateau ends in terraces. Every walk out of
  the town down to a pad is a stair of two-course steps; the worst step left on any line out of the town is 2 courses.
- **What the stair costs the pads.** Its run is 49 blocks for Urugarth's 14 courses and 63 for Himbar's 18, so the near
  edge of each flat is now that far below the plateau: Urugarth's flat keeps its centre, and Himbar's begins some 63
  blocks east of the plateau, so the pad's centre reads 144 on the stair and its 134 flat is the crescent beyond it.
- **The mass still stands inside the cleared box:** the raised ground runs x 3,563..4,912 by z -8,898..-7,300.

### The pads stand on a hard edge, and the gate has its way, 10 December 2026

The owner asked for the four lower pads to be hard-topped - a flat that ends in a short cliff instead of a bank
smoothed down into the hillside - and for the ground in front of the gate to come down to the next pad's level as a
way he can walk.

- **A pad's edge is a six-course face now.** The bank rose one step of two courses every fourteen blocks, so the cut
  planed the hill down into a long shallow bowl and no pad read as a shelf. It now stands two courses a block for three
  blocks at the outline - a six-course face - and climbs at the old rate beyond it.
- **The face is six courses, not the height of the hill.** A bank that climbed until it met the mass read as a quarry
  where a pad is cut into high ground: at Gath Wor it left a face fifty-eight courses tall, with the ground under it at
  206. At six the pad keeps its shelf, and the hill above it stays the hill.
- **What it changes:** 38,132 columns of ground, none of them by more than six courses, and each flat a little smaller -
  Urugarth 38,004 columns to 36,632, Himbar 27,494 to 24,551, Gath Wor 59,986 to 58,416, Balchorth 33,625 to 32,211.
- **The gate has a way, and it is the ground itself, cut down to steps of one.** A half-round fan runs south from the
  recorded wall's gate at 4,319, -7,819: the gate's own five blocks at the wall, widening on a half-ellipse to 49
  blocks at its foot 96 blocks out. Its floor is not a level of its own - a fixed grade stood four courses proud at its
  rim, because the hill falls away sideways under it - so it never raises ground and cannot stand proud. It takes one
  course off the lower half of each two-course terrace it stands on, which turns a step of two into two steps of one.
  The terrace is read off the term that made the column: the taller of the town's rim stair and the lowest lower-pad
  bank, or the ladder of the pad the column is raised to, each halved off its own risers and no other's.
- **What it changes, read from the rules:** 1,968 of its 3,684 columns are cut, every one by a single course, and
  1,716 are left as the shelf makes them. Steps down of two courses fall from 223 to 8; steps of one rise from 1 to 458.
  Upward steps go from 12 to 38, the worst of them three courses, where the ground itself steps up and the cut ends
  just under it. Nothing is laid as blocks.
- **The way leaves the first four blocks at the gate alone, and that is a wall fix.** The curtain wall's rim is the
  edge of the ground standing at 152, and every column of the wall - two inside that edge and three thick - is read
  off it. The first cut reached the nose of 152 ground at the gate's own column and lowered it a course, which notched
  the rim; the trace erodes the rim by two, so the notch grew and the wall bent round it at the gate. **Seen in a
  world:** the gate came out crooked. Four blocks clear of the gate keep the rim exactly as it was before the way - 220
  columns of rim line, none of them moved - and the way starts at the shelf's own step four blocks out.
- **A corridor and then an apron were the two tries, and the owner saw both.** Five blocks wide, cut through the town's
  rim terraces, the corridor left the two-course stair still standing either side of it, so the way read as a slot. The
  apron cut and filled against the ground instead, and stood up to four courses proud at its own rim. Both are gone on
  10 December 2026.
- **The way is read from the gate, not copied beside it.** The corridor's column and its level come from
  `Contours.gate("carndum-curtain")`, which reads the recorded line's gate numbers, so a gate that moves takes its way
  with it and the two cannot drift apart; a line that is missing stops `ArdaMap` loading rather than guessing. The way
  is a cut of the shelf's own ground (`carnShelfGround`), so a column off the fan reads the shelf's own ground, and a
  column on it reads that ground one course lower where its terrace asks for it.
- **The sheets are drawn again** from the same rules - `docs/images/carn-dum-shelf-pads.png` and its three siblings -
  so the marked flat edges are the new pad edges.

**Not seen in a world:** the ground here is the drawing's, read through the rules; no chunk has made it.

### The fins as ridges, 10 December 2026

The owner found the fins' tops still too flat: a level crest over the middle thirty blocks and a blunt shoulder at each
end read as two walls with a slit, not as a mountain split in half. They are ridges now.

- **The crest climbs from the nose to the crown.** It stands at 197 at the spine's front and back and rises on
  `CARN_CLIMB` 0.8 to the crown over the middle of the spine, so each fin comes to a summit instead of running level and
  ending in a shoulder.
- **The shoulders are notched.** The drawing's own folded noise cuts up to `CARN_RIBS` 8 blocks out of them, so a ridge
  has summits and gaps between them. The cuts are held 30 blocks off the crown, where the bridge's deck has to meet rock:
  the west ridge stands at 274 where the bridge crosses, 6 over its deck of 268.
- **287 and 295 are still the most a fin may stand.** The notches only cut, never raise, so the highest course is the
  crown's: 287 west and 295 east, less a course or two where the noise touches the crown itself.
- **Nothing else moved.** The slot's floor is 152 and its walls are the fins' inner faces, the talus runs out the same 79
  to 84 blocks, and the town's ground is flat at 152.

Both sheets are drawn from it: `docs/images/carn-dum-crag-shelf.png` close up with a section across the fins and one
along the slot, and `docs/images/carn-dum-shelf-now.png` wide with the nine places.

### The castle's pad wanders again, 10 December 2026

Held flat as a plain circle of 200 - the shape the shelf was first built to - the pad's ladder drew the whole mass, and
the shelf came out a disc about 1,500 blocks across; the owner saw it at once in `docs/images/carn-dum-shelf-now.png`. The
fix is an apron, not a circle: the town's own footprint and eight blocks round it are held at 152, and the pad's outline
wanders both ways outside it, as the draft's did.

- **The flat is the footprint, not the pad.** 153 by 177 blocks at 152 - the seat's own ground with eight blocks to
  spare - and every contour outside it follows a wandering edge.
- **The bays are back.** The outline runs from 116 to 284 blocks of the pad's centre: 30% of 200 on a 190-block lattice
  and 12% at 70, plus the nudges, so the terraces form spurs and inlets again.
- **The mass still stands inside the cleared box.** The raised ground now runs x 3,563..4,912 by z -8,898..-7,300, inside
  x 3,536..4,927 by z -8,928..-7,265, with 15 to 35 blocks to spare on every side.
- **Nothing of the town moves.** Its ground is 152 across the footprint, the crag's slot floor is 152, and a bay can only
  take a course or two off the ground at the apron's edge.
- **Both sheets are drawn by a tool now.** `tools/carn_shelf_sheet.py` draws them from the rules the mod reads, so a
  change to the shape is one command away.

**The apron's edge wanders too, 10 December 2026.** The owner walked the shelf in a world and found one square piece of
ground at the castle's level in the south-east: the eight-block border was a rectangle, and its corner stood proud of
the pad's outline where the outline cut inside it. The border's edge reads the map's own hash now - two to fourteen
blocks out - so it has bays like the outline above it, and the footprint it is measured from is flat whatever the edge
does, so the seat, the slot's floor and every hand-placed piece still read 152. It is a generation change: the ground a
world has already made keeps the square corner until those chunks are made again.

## What arrived

The owner found a castle and dropped it in as

    src/main/resources/data/tolkienmobs/structure/carndum/carn_dum_castle.nbt
    tolkienmobs:carndum/carn_dum_castle

**169 by 113 by 145**, 240,870 cells, 330 palette states, `DataVersion` 4790, 754,173 bytes, and **no block
entities** - so its chests and signs carry no contents and a locked chest in it would have no lock. The counts are
after the palette pass, the door repair and the storage pass; each is below. It is one
template and not a `.parts` cut, which is the same shape as Gundabad's own (122 by 26 by 183, 580,476 cells), so
nothing here has to be cut into pieces to be placed.

## What it is

It is not a walled keep on a plain, it is **a town on a crag, and the file carries the crag**. Its lowest 27
courses are ground - stone, dirt, grass, sand, gravel and a little water, from y 0 to 26 - with the lower town on
that at 7 to about 20, the upper houses and halls above, two round towers with conical roofs standing over the
whole of it, and the tallest spire at y 107. The hill is the build, which answers the question the ground doc left
open: **Carn Dum does not need a plinth, a built crag or a scree slope.** What it needs is to be set into the plain
so its own skirt reads as the hill's foot.

**It has no gate, and it wants none.** The file is a hillside town: paths climb its own skirt off the plain, and
nothing on the outside has to be aimed at. The only opening that crossed the box's boundary turned out to be three
door cells alone in the empty margin - crop debris from the template's edge, removed (§ *The doors and the
storage*) - so there is no doorway for a seat to measure its sill against. Every door in the box is interior: the
lower town's at 6 to 8, the upper levels' morguliron ones at 15 to 20 and 40 to 41.

    python tools/render_cut.py --folder src/main/resources/data/tolkienmobs/structure/carndum \
        --before worktree --after worktree --out build/tmp/carndum.png

draws it from the file, without a world.

## The palette it wears now

It came in a warm desert-ish cut of vanilla: grey stone, sandstone, sand, spruce and dark oak, and a green grass
apron, with **481 cells of `minecraft:undefined`** where the builder's own fence mod had gone missing. It is
Angmar's now - cold blue-grey rock, a rust-red rough course, dark fangornoak timber, pines, and Morgul iron. The
swap is **palette-only**: one entry for one entry, so no block list was touched and the shape the builder made is
exactly where they put it.

| Was | Is now | Cells | Why |
|---|---|---|---|
| stone, sandstone, cut sandstone, grey terracotta | `mountain_stone` | 86,098 | the crag and the range's own rock; Carn Dum stands at the mountains' foot |
| stone bricks (+ chiseled, mossy) | `mountain_stone_bricks` (its chiseled and mossy forms) | 29,931 | the dressed walls and towers |
| cobblestone and its stairs, slabs and walls | `cobbled_iron_stone` and its forms | 14,398 | the rough work - foundations, bailey, retaining - and the rust vein in the grey |
| dirt, grass, sand | `coarse_dirt` | 74,383 | Angmar's own floor, bare; the sheet draws no lawn, and grass block would have taken the biome's tint and gone dark green anyway |
| spruce, oak, jungle and dark oak - planks, logs, wood, stairs, slabs, fences, gates, doors, trapdoors, ladders, torches, barrels | the fangornoak forms | 17,500 | one dark northern timber, not Dol Guldur's mirkwood; piece for piece, with facing, half, shape, hinge and axis kept |
| dark oak and oak leaves | `hardened_leaves_pine` | 2,585 | Angmar's pines; hardened, so nothing in the town sheds once it stands |
| iron bars, iron doors, iron blocks | `morguliron_bars`, `door_morguliron`, `block_morguliron` | 90 | the Witch-king's iron, not a smith's |
| dandelions, poppies, tulips, bluets, sunflowers, lilac, rose bush | `dead_bush` | 319 | Angmar is blighted; the gardens are weeds now |
| `minecraft:undefined` (the missing fence) | `fence_fangornoak` | 481 | its own states were the fence's - east, west, north, south |
| purple and pink shulker boxes | `barrel_morguliron` (36) and `barrel_fangornoak` (16) | 52 | the pack's own storage; see *The doors and the storage* |
| bricks, acacia door, dark oak and red sandstone slabs | the stone and timber above | 20 | stragglers |

**Left alone on purpose:** glass and panes, the wool awnings and hangings (cloth is cloth), the hay, melon and
pumpkins of the town's plots, the furniture and the mechanisms - pistons, hoppers, dispensers, pressure plates,
redstone blocks and lamps, and 15 TNT, which is a working trap the builder left and not a material - and the coal
and iron ore in the crag, which is what a crag is made of.

**The shulker boxes are gone with the palette**, because they were the other imported thing in the box: 52 of
them, 36 purple and 16 pink, now the pack's own barrels (§ below). The 548 white wool and the rest of the coloured
wool stay - cloth is cloth, and a market's awnings are not an End artefact.

**Carn Dum is not Dol Guldur.** Dol Guldur is `dark_stone` - near-black - and it was the whole point of that cut's
palette pass. This one is deliberately the other grey: the mountains' blue, with iron-stone rust in the rough
courses. The two fortresses should not read as one quarry.

## The seat the castle has to be given

`Sites.Seat` is `(floor, cap, doorX, doorZ, doorY, front)`, and a non-negative `doorY` is what makes a build be
seated by its doorway rather than by its footprint's highest column:

    sink = min(cap, max(0, high - (sill - 1 - doorY)))

This template has **no doorway to give it**, so it takes the rule every other doorless building takes:
`ON_SURFACE`, the build's own `Seat(0, SEAT_SINK, 0, 0, -1, Direction.NORTH)`, and no `DOORWAYS` row at all.

    sink = min(4, max(0, (104 - 85) / 2)) = 4

- **floor 0, cap `SEAT_SINK` 4** - the other branch of `plane`: half the drop under the footprint, never more than
  four. On the north-west plain (4,264, -8,000) the drawing's ground under the 169 by 145 footprint, sampled
  from the pin as its north-west corner every seven blocks, runs **85 to 104**, so half the drop is 9 and the
  cap takes it to 4.
- **doorY -1** - no doorway, which is what turns the doorway branch off.
- **The base lands at y 100.** Its lowest four courses - skirt stone and coarse dirt - are **buried**, and the rest
  of the skirt is the hill. That is enough for the town to sit above the highest ground (its floor course lands at
  108 against the plain's 104) while the north-west foot, where the plain falls to 85, stands about fifteen
  proud.

**Withdrawn from this file's first draft:** `new Seat(0, 9, 81, 144, 7, Direction.SOUTH)`. It was read off the
boundary column at x 81, which looked like a gate and was three orphan doors in the margin; the cap of 9 was
arithmetic on a door that is not there. A hill town is entered over its skirt, and sinking it 9 would have put the
lower town's floor course at 94 - under the plain at the south end of the footprint.

**The castle must be its own site** too: `carndum`, with its own pin, plan and seat. `Sites.BOSS_CASTLE` is
`key_structures/boss_castle`, 46 by 52 by 46, and belongs to the finale's castle and arena, which are still on
hold. Nothing here should reuse that row.

## The crag the castle stands in

**Turned and thinned, 9 December 2026.** The owner walked the first version in a world: the town's entrance faced
into the split and the crag read as two tall blocks of stone. Both are changed, and the numbers in the rest of this
section are the unturned, 59-thick reading kept as the history of how they were chosen.
**The turn is in the template.** `tools/carn_dum_turn.py` turns `carn_dum_castle.nbt` a quarter anticlockwise: the
town's climb was up its west face, and west goes to south, so the entrance now opens onto the apron and the high side
backs onto the rock. The pin did not move, so the footprint is 145 wide by 169 deep from 4,264, -8,000 - 24 blocks
deeper south than the cut box - and the seat reads 85 to 109 under it, landing the base at **105**. Every stair,
slab, door, fence, wall, pane and ladder is turned with the block; the tool reads the file back cell for cell and
turns it four times to prove the direction arithmetic. The file is 145 by 113 by 169, 240,870 cells.
**The fins are thin and crested.** Each fin is **30 thick** - the thicker end of the scan's 28 to 30 - so the spine
is 30 + 50 + 30 = 110 across and centred on the town's 145, and 17 blocks of the rear wall have the talus falling
away behind them at either end. A fin's top is not a course: it falls a block a block from its two-wide ridge to both
its faces, 14 courses over the half-thickness, so the pair read as blades with summits. The slot keeps the **50** the

**The ends come down to the plain.** The owner's look of 9 December 2026 found the fins' two ends flat planes, a sawn
block standing on the plain. A mountain split in half has no end face: its ridge comes down to the ground and the cut
is the only vertical side it has. The fins keep 240 and 248 over the middle 30 blocks of the 110-deep spine, where the
slot and the bridge are, and fall from there to **150** at the front and the back on a quarter sine - steep at the
foot, flat at the summit. The fall comes off the talus with the rock, so the whole mass steps down together. At the
mouth that leaves the slot's walls 128 against its 105 floor, so the split still opens as a cut; at mid-span the walls
are 226 and 234, and the bridge's walk at 225 runs level with the west wall's edge and nine under the east's.
bridge piece was cut for and the **110** depth, on the base's own floor. **240** west and **248** east still stand,
and the town's crown is now **217**, so the fins clear it by 23 and 31. `tools/crag_build.py` draws the plan and the
two sections from these numbers: 189,932 columns in the box, 58,372 of them raised, 4,459,516 blocks over the
drawing, and the south face at z -8,001 clear of the footprint on all 24,505 of its columns. The stone line stays at
**148**, 43 over the base.


The castle is not to stand alone on the plain. It is to be set into a generated crag shaped like the owner's
first hand-built Carn Dum in the Arda world (`12264, 39, 2957`, overworld): **two thin rock fins with a narrow
open slot between them**, the town in the mouth of the slot and a bridge across it. That is what the scan
there found - fins about 28 to 30 blocks thick, a 12-wide slot open from around y 105 to a 214 summit, and the
old build's stone-brick bridge across it at 120 (`run/carndum_wall_z2674.png` draws the section). At Carn
Dum's own scale the slot widens to about 50 and runs back 110, so its floor can take the town's rear third.

**The keep does not clash with the peak, now that the template has been read the right way round.** The file
is **113 tall and 145 deep** - 145 is its depth, not its height - so its highest occupied cell is its top row,
y 112. Over the seat's own landing at 100 the crown stands at **212**, and the west fin clears it by 28 and
the east by 36.

| Level | What stands there | How it was got |
|---|---|---|
| 85 to 104 | the drawn ground under the footprint | `arda_ground`, at the seat's stride of 7 |
| **100** | **the base, and the slot's floor** | the seat: `min(4, (104 - 85) / 2)` |
| 207 | the tallest spire's tip | template y 107 |
| **212** | **the crown, the template's top row** | template y 112 |
| **220** | **the bridge across the slot** | 8 above the crown |
| **240** | **the west fin** | the owner's peak, 28 above the crown |
| **248** | **the east fin, the summit** | 36 above the crown |

**Decided:**

- **The base stays at 100**, because the seat fixes it and not the crag: floor 0, cap 4, half the drop under
  the 169 by 145 footprint, sampled from the pin as its north-west corner. Nothing about the crag may move it.
- **The keep is inside the rock and not through it.** The crown at 212 stands **28 below the west fin and 36
  below the east**, which is the keep in the mouth of the slot; a peak of 240 that it poked through would have
  been a keep wearing a hat.
- **240 stands, as the west fin.** It is 6 above Barad Gularan's drawn 234, which is the "highest thing in
  Angmar" the owner asked for.
- **The east fin is 8 higher, at 248**, because the old crag's own summit stood east of its slot - 214 at
  `12270, 2674`, with the slot at x 12250 to 12262 - and a pair of level fins reads as a wall rather than a
  split peak. At 248 Carn Dum is 14 above Barad Gularan.
- **The bridge is at 220**, eight above the crown, 50 long and 16 wide, so the town's two halves join over
  their own roofs; the fins clear it by 20 and 28.
- **The slot is 50 wide, 110 long and 148 deep** - floor at 100, open sky to 240 - with the town's rear third
  in its mouth, and the fins' inner faces full height.

The crown, the bridge and the slot's depth are offsets from the base, so a re-pin keeps them: **crown +112,
bridge +120, slot 148 deep to the east fin's 248**. The two fins are heights of their own, **240 and 248**,
because a peak that rises with its hill stops being the highest thing in Angmar; if a pin puts the base much
above 100 the clearance closes and the two heights have to be looked at again.

**This does not make the crag a plinth.** The castle still lands on its own 27-course skirt at 100 (*What it
is*), and the crag stands behind and around the town rather than under it. The two meet at the base and along
the slot's walls, which is the one place the crag's south face has to be drawn against the template's own
skirt rather than against the plain.

**The mass is generated terrain, not a built piece.** No part of the crag is laid as a template. It is a
`carnDumCrag` hook in `ArdaMap`, called outermost in the height chain: it wraps `breeHill` and `gundabadPass`
rather than taking `breeHill`'s place, so the column comes back as

    carnDumCrag(blockX, blockZ, breeHill(blockX, blockZ, gundabadPass(blockX, blockZ, height)))

and the crag cuts what they leave instead of being cut by them. It is shaped the way `breeHill` is shaped: the
fins' tops flat, their flanks falling a block for a block, the talus eased to nothing where it meets the drawn
ground, and the map's own folded noise faded in off the fins so they read as rock rather than as cones. The
slot is cut rather than raised: its floor is the seat's landing and its walls are the fins' inner faces at
full height, which is the one place the hook has to leave a vertical face.

**The rock needs a surface rule of its own.** `TolkienSurfaceRules.angmarSurface()` is all `Noises.SURFACE` -
stone over one threshold, coarse dirt, podzol and grass under the others - and carries no height at all, so a
crag raised by the hook would come out grassed like the plain it stands over. The branch added ahead of the
noise is one line: **stone at and above y 148**, forty-eight over the base, with everything below it left the
coarse dirt, podzol and grass the biome already lays. **The line is Angmar's, not the crag's:** a surface rule
can test biome, noise and height but not a box of columns, so every Angmar column at or above 148 goes to bare
stone - the fins, and with them Barad Gularan's drawn 234 and any mask-lifted ridge that reaches the line.
That breadth is what a rule with no position in it costs; narrowing it to the crag would take a
`SurfaceRules.ConditionSource` testing the footprint and its skirt, which is not written. Decide in a world
whether Angmar wants stone above the line or only the crag does.

**Two built pieces, and only two.** The **bridge at 225**, 50 long and 16 wide, crosses the slot; the
**dressed slot mouth** is cut stone where the town's own skirt meets the rock, because a generated face
carries no gate. Everything else - the fins, the slot's floor and walls, the talus - is terrain, so the town
and the crag meet at the base and at the mouth and nowhere else.

**The bridge's piece is drawn, and it is Carn Dum's stone.** `carndum/carn_dum_bridge.nbt` is 50 long,
8 tall and 16 wide - the slot's width and the doc's two numbers - with its deck on rows 3 and 4, so a
piece stood at 220 walks at 225 and its springings, on row 0, are into the two fins' faces three rows
above the crown. Under the deck the masonry arches: every column hangs one row below the deck's bottom
plus two more at each springing and none at the centre, and the column where that step falls takes an
upside-down stair facing the shallower neighbour, so the soffit is a shallow segment and not a
staircase. The deck is 16 wide with a parapet of cobbled mountain stone on each edge and a kerb slab
inside it, the walkway between them 12 wide; four flat Fangorn-oak trapdoors sit over the abutments,
and fourteen mountain-stone buttons and four wall torches face the walkway from the parapets' inner
faces. Its stone is the castle's own - `iron_stone_bricks` with `mossy_iron_stone_bricks` weathered
through it, `chiseled_iron_stone_bricks` on the two end faces, `slab_iron_stone_bricks` and
`stairs_iron_stone_bricks` for the cut courses - so the bridge stands in the town's masonry and not in
vanilla stone brick. `tools/carn_bridge.py` draws it, writes it and reads it back cell for cell, and
`docs/images/carn-dum-bridge.png` is drawn from the file: the side cut at z 2 - the kerb half a course in
front of the parapet, the deck above it, the soffit stepping from three rows at each springing up to one
at the centre - and the soffit itself looked up at from below, banded by how far each column hangs.
**Not seen in a world:** the piece has never been stood in the slot.

**Checked:** the template read back - 240,870 cells, 169 by 113 by 145, its highest occupied cell its top row
at y 112 - and the levels are that read over the seat's landing, `min(4, (104 - 85) / 2)` on the ground
`arda_ground` gives under the footprint at `Sites.plane`'s own stride of 7 from the pin. `tools/crag_build.py`
derives the landing the same way and prints the same 100. **`arda_ground` no longer answers inside the crag:**
it mirrors the drawing and knows nothing of `ArdaMap`'s hooks, so once `carnDumCrag` exists its heights there
are the old plain, and the skirt's 91, 95 and 102 and the fins' extents are the drawing's numbers, to be
re-read from the hook in a world. The landing itself is measured on the plain under the footprint, and the
hook is not to raise it, which is what keeps 100 true.
**Not seen in a world:** the hook is written - `ArdaMap.carnDumCrag`, outermost over `breeHill` and
`gundabadPass` - but no world has generated it and no column of it has been stood on, and the base is the
north-west plain's (4,264, -8,000) until the site is pinned.


## What still has to be built

In the order they block each other.

1. **The pin - done.** The castle is pinned at the north-west plain's own corner, **4,264, -8,000**
   (`Pins.SOURCE`, `Sites.CARN_DUM_CASTLE`), which is the block the crag's `CARN_X` and `CARN_Z` are read
   from: the build, the rock behind it and the seat's landing cannot drift apart. The name `carndum` is pinned
   at the apron south of the footprint, **4,348, 111, -7,847** - a hillside town has no gate, and the paths
   climb from the plain - so page 2-8's circle is drawn at the town's foot and not at the middle of its rock.
2. **The crag, as terrain.** `carnDumCrag` in `ArdaMap`, called outermost so it wraps both `breeHill` and
   `gundabadPass` - `carnDumCrag(blockX, blockZ, breeHill(blockX, blockZ, gundabadPass(blockX, blockZ,
   height)))` - and cuts what they leave, raising the two fins, the slot and the talus against the drawing,
   with the map's own folded noise on the flanks. It comes before the site because the drape grades the ring
   around the castle to the ground as it stands: seat the castle first and the ring is graded to a plain the
   hook then buries. `tools/crag_build.py` is the shape to build it from, and the footprint itself must stay
   at the drawing's height, since that is what the seat samples.
3. **The rock's surface.** A height-keyed branch in `angmarSurface()`: stone at and above **y 148**,
   forty-eight over the base, so the fins and the upper flanks are bare rock and the talus below stays the
   coarse dirt it already is. It ships with the hook and nothing waits on it, but without it the crag comes
   out grassed like the plain. **It is Angmar-wide, not crag-shaped:** the rule can test height and not a box
   of columns, so Barad Gularan's drawn 234 and the mask-lifted ridges above 148 go to stone with it.
   Narrowing it to the crag needs a `SurfaceRules.ConditionSource` over the footprint and its skirt, which is
   not written.
4. **The site - done.** `Sites.CARN_DUM_CASTLE` is in `Sites.SCENERY`, so the world raises the castle as a
   player comes near it, and it takes the doorless seat with no `DOORWAYS` row (`ON_SURFACE`, half the drop
   capped at 4). **Not seen in a world:** nothing has raised it yet.
5. **The two built pieces.** `carndum/carn_dum_bridge.nbt`, 50 long by 8 tall by 16 wide, stood at 220 so its walk is 225, and the dressed stone at the slot's mouth, once the castle is seated and the crag
   stands: the bridge joins the town's two halves over the slot, and the mouth is cut stone where the
   castle's skirt meets a generated face. Both are laid by hand like the town, not part of the hook, and
   the mouth cannot be dressed until the crag is there to meet.
6. **The camps on its borders (page 33).** Page 2-8 is a `LOCATION` page at `carndum`, and the notes put the
   camps on the border of the name rather than at it. Five 48-block pads are already inside 240 blocks of the
   north-west plain, all dry and flat (`docs/carn-dum-ground.md`); four of them take the mod's own orc
   pieces, which need no new art:

   | Pad | Block | Ground | Piece | Size |
   |---|---|---|---|---|
   | 5 | 4,200, -8,120 | 80 | `orcs/orc_tent` with `orcs/orc_farm` | 13 x 12 x 14, 16 x 16 x 28 |
   | 1 | 4,168, -7,912 | 96 | `orcs/orc_hut` and `orcs/orc_tower` | 20 x 19 x 19, 12 x 22 x 13 |
   | 4 | 4,392, -8,072 | 81 | `orcs/orc_butcher` and `orcs/orc_lava_pit` | 20 x 19 x 19, 22 x 15 x 22 |

   `orcs/orc_hall` (35 x 34 x 22) is the one piece that wants a pad of its own - pad 3 at 4,040, -8,072. **Pad
   2 at 4,328, -7,976 is struck:** the castle is laid from its pin as its north-west corner, so its 169 by 145
   footprint covers x 4,264 to 4,432 by z -8,000 to -7,855, and pad 2 stands inside that. The tent and farm
   are pad 5's instead. The pieces are `ON_THE_PIN` and `FRONT_CORNER` already: they are pinned by hand
   against a wall or the back of a yard and sit one course below the pin, so they want a walk, not a plan.

**Pinned, 9 December 2026, and two pads moved.** Seven pins, one a piece, because every orc piece is front-cornered:
the pin is the block a builder stands in at the west end of the piece's own front row, and the piece runs back from
it by its depth and sits one course below it. **Pads 1 and 3 keep their ground:** the hut at 4,168, 97, -7,910 and
the tower at 4,192, 97, -7,910; the hall at 4,048, 82, -8,074. **Pads 4 and 5 are under the new talus** - 244 at
4,392, -8,072 and 101 at 4,200, -8,120, against ground of 81 and 80 - so those two camps stand on the nearest flat,
dry ground clear of the rock instead: the butcher at 4,512, 87, -8,076 with the pit at 4,537, 87, -8,076, east of
the east fin, and the tent at 4,128, 79, -8,126 with the farm at 4,144, 79, -8,126, west of the west fin. Every
box is level within two courses, read off `arda_ground` under the crag's own numbers, and every pin is one over
its piece's base. The sheet's pad blocks above are still the survey's; the four camp numbers are in `Pins.SOURCE`.

7. **The approach.** The apron south of the castle is the cut the ground section names - 102 to 110, two to
   ten over the base - so the first stage is that cut and a track from the skirt's foot out to the camp line.
   After that the drawn road's end is at 5,578, -6,769, **1,647 away**: the road to Carn Dum is its own build
   and its own chapter of work, not a corner of this one.
8. **The wight's ground (page 36).** 2-11 is a `HUNT` on `tolkienmobs:entityttmbarrow`, so the page needs a
   body and a place to meet it, not a circle. The mound is the Downs' own, copied as
   `tolkienmobs:carndum/carn_wight_barrow`: 16 by 8 by
   16, a dome of grass and dirt round a stone-brick chamber, cobwebs in it and a small stone cap on the crown.
   The chamber is sealed - its 169 air cells touch no outside face - so the wight is met at the mound, not
   inside it. It stands on the plain west of the town at 4,126, 87, -8,028, its base one below its pin at 86, on
   ground level within a course - raised a course on the owner's look of 9 December 2026. `carndum/carn_barrow` is not it: that piece is the pack's `tombom` recoloured,
   and `tombom` is Tom Bombadil's house. The body is still the page's: who stands at the mound, and the page
   that sends a player there, are chapter work.
9. **Not this chapter, and not this file:** the walled town the reference sheet draws (Himbar), the watch-line
   of towers on the Rammas Deluon, and Barad Gularan. They are the country's, and the chapter's pages do not
   go to them.

## The terrain edits, with numbers

The whole of this is **burying the skirt, filling one shoulder and cutting the apron**; nothing else is graded.

- **No cliff, channel or water to cut.** The plain is dry, the mountain mask reads 0 to 2, and the nearest river is 594 away. No
  cliff, no channel, no water line.
- **Bury the base by 4**, which is what `ON_SURFACE` does on this footprint (§ above). The skirt's own stone,
  coarse dirt and gravel become the hill's foot; no plinth, no built crag, no scree.
- **The apron south of the footprint is above the base.** The 24 blocks south of it, x 4,264 to 4,432, read
  102 to 110, so the entrance edge at 100 stands 2 to 10 under the ground it opens onto: a cut, not a fill.
  Decide it in a world, not from the drawing.
- **The north-west shoulder wants about fifteen courses of fill.** The footprint is 85 at its lowest against
  the base's 100, so the castle's back and west feet stand about fifteen proud where the plain falls away; a
  bank at the
  drape's own 32-block reach closes it, and the alternative - leaving it - reads as a crag's back wall, which is
  also honest. Decide it in a world, not from the drawing.
- **Five pads, no grading of their own** - 4,168, -7,912 (96); 4,328, -7,976 (89); 4,040, -8,072 (79); 4,392,
  -8,072 (81); 4,200, -8,120 (80) - each 48 square and dry with the mask at 0.
- **The ground between the castle and the camps** is the plain at 79 to 96 over about 200 blocks: a track, not a
  road cut.

## The doors and the storage

**The doors came out of the save half broken.** 41 of the box's 41 door pairs had an upper half carrying the same
`east`/`left` default instead of its own door's facing and hinge, so every door in the town would have stood with
its top turned a quarter from its bottom; three more cells were lower halves alone - 81, 7, 144 and 117, 10, 5 and
7 - with nothing within three blocks of them, where the crop that made the box had cut their buildings away.

- **The 41 uppers now carry their lower's facing, hinge, open and powered**, and the lowers that never declared
  `powered` are given it, so both halves of every door say the same thing rather than one of them leaning on the
  default. All 41 pairs now match.
- **The three orphans are gone.** A door with no wall, no ground and no building around it is debris; adding an
  upper half would only have made it debris two blocks tall. Their cells are left out of the template, which is
  what a placer leaves alone, so they are air.

**The 52 shulker boxes are the pack's barrels now.** 36 purple - the ones set into the rock and the floors as
caches - are `barrel_morguliron`; 16 pink, the ones standing in the open, are `barrel_fangornoak`; each keeps the
facing it stood with, because a shulker box's and a barrel's `facing` mean the same thing. A shulker box is an End
artefact, and in Angmar it read the way the desert palette did; storage is something a town actually needs, so the
storage stays and the box goes.

## How these numbers were taken

The template read back with `tools/grab_build.py` - size, palette, counts, the doors paired column by column and
compared property by property - and drawn with `tools/render_cut.py` before and after each pass. The seat
arithmetic is `Sites.plane`'s own formula, read out of the source. Heights are `tools/arda_ground.py`'s drawing
heights, the same ones `docs/carn-dum-ground.md` used, sampled every two blocks over the footprint and every two
along its southern edge.

**Checked:** the file reads back at 240,870 cells in 169 by 113 by 145, `DataVersion` 4790, with every one of its
330 palette states resolving to a blockstate the pack has, every stair, slab, trapdoor and gate keeping its shape
properties, 41 door pairs and none mismatched, no shulker box left, and a render before and after that changed
nothing else. **Not seen in a world:** nothing has been placed, no door has been opened, no barrel has been
filled, and no ground of this has been stood on. The heights are the drawing's, not a generated world's.

## The castle plan sheet, 17 December 2026

**Where it stands.** The castle plan sheet is drawn for the owner's review before anything is cut or placed.
Commit `fd822688` on `main` holds `tools/carn_castle_plan.py`, `docs/images/carn-dum-castle-plan.png` and
`docs/images/carn-dum-castle-plan-overlay.png`; the layered file `docs/images/carn-dum-castle-true-size.psd` is
untracked, as every plan PSD is. The tool reads the mod's own ground rules (`carn_shelf_sheet.ground`, no save),
draws the slot floor, gate front, bridge and fins at true size - 3 pixels a block, north up - and writes the
three files. Run it again with `python tools/carn_castle_plan.py` (about 2 seconds).

**The ground and the pins (all from the code).**
- `ArdaMap`: `CARN_X` 4,264, `CARN_Z` -8,000, `CARN_BASE` 152, `CARN_WIDE` 145, `CARN_DEEP` 169. The slot is 50
  wide by 110 deep, x 4,311..4,360 by z -8,110..-8,001, floor 152. The fins are 30 thick: west x 4,281..4,310,
  east x 4,361..4,390, z -8,110..-8,001; crests 287 west and 295 east (the generator's own top reads 286 at
  4,295, -8,056 and 294 at 4,375, -8,056).
- `Pins.SOURCE`: `carn_dum_castle` at 4,264, 152, -8,032 (`CARN_Z - 32`: the town is set 32 blocks back into the
  split), 145 x 169, base 152, crown 264; `carn_dum_bridge` at 4,311, 268, -8,063, 50 x 16, deck 272, base 267.
- `Contours.LINES` "carndum-curtain": gate 7 wide at 4,319, -7,819, ground 152. `ArdaMap.carnWay`: the fan
  starts 4 blocks clear of the gate line, 96 out, 5 wide at the wall widening to 49 wide at its foot.
- **The open slot behind the town is 78 deep, not 110.** The town's pin is z -8,032, so its back wall stands at
  z -8,032 and the slot runs north to -8,110. The first sketch's 44 x 84 court did not fit; the sheet uses
  44 x 74, with 2 blocks clear at each end. A larger court needs the town pin or the flat moved first.

**What is on the sheet: 26 pieces, 28 PSD layers.**
- Ground layer: the ground with a 32-block grid, the slot and fin outlines, the castle footprint, the curtain
  gate mark and the fan outline.
- Existing tiles (18): `carn_dum_castle` 145 x 169 at 4,264, -8,032; `carn_dum_bridge` 50 x 16 at 4,311,
  -8,063; `carn_road_arch_point_iron` 12 x 2 at 4,313, -7,814; 5 `carn_road_straight_iron` 6 x 16 at 4,316,
  z -7,812, -7,796, -7,780, -7,764, -7,748 (to -7,733); 2 `carn_banner_post` with `carn_banner` at 4,321,
  -8,078 and 4,347, -8,078 (banners at 4,322, -8,077 and 4,348, -8,077); 6 `carn_brazier_post` at 4,317,
  -8,105; 4,354, -8,105; 4,317, -8,038; 4,354, -8,038; 4,310, -7,810; 4,327, -7,810.
- Proposed new boxes (8, warm; optional ones dashed):

| Piece | Size (x by z by y) | Box (x by z) | Where | Ground |
| --- | --- | --- | --- | --- |
| `carn_road_court_throne` | 44 x 74, one course at 153 | 4,314..4,357 by -8,108..-8,035 | slot floor | 152 all |
| `carn_throne_hall` | 33 x 25 x 40 | 4,319..4,351 by -8,105..-8,081 | on the court, facing south | 152 all |
| `carn_castle_gate` | 25 x 9 x 28 | 4,307..4,331 by -7,823..-7,815 | over the curtain gate | 151 cells 152, 74 cells 150 |
| `carn_bridge_gate` (west) | 4 x 16 x 13 | 4,311..4,314 by -8,063..-8,048 | bridge west end | deck 272 |
| `carn_bridge_gate` (east) | 4 x 16 x 13 | 4,357..4,360 by -8,063..-8,048 | bridge east end | deck 272 |
| `carn_fin_crown` (east) | 15 x 15 x 35 | 4,368..4,382 by -8,063..-8,049 | east fin summit | rock 277..294 |
| `carn_fin_crown` (west, optional) | 15 x 15 x 35 | 4,288..4,302 by -8,063..-8,049 | west fin summit | rock 268..286 |
| `carn_fin_stair` (optional) | 7 x 9 | 4,361..4,367 by -8,060..-8,052 | between east bridge gate and east crown | rock 274..286 |

- PSD layers: `000 the ground, 3 pixels a block`, then `001`..`026` one per piece (new ones named `NEW ...`,
  optional ones `OPTIONAL`), then `ZZZ labels - names and sizes (hide for the clean plan)`. Canvas 853 by 1,673.
- Checks: 0 faults. Allowed overlaps only: the hall and decor on the court, the bridge and its gates over the
  court, bridge gates on the bridge, banners on their post centres. Court and hall on slot floor 152 and inside
  the slot; gate covers the curtain gate; road inside the fan and contiguous; bridge gates on the bridge ends;
  crowns cover the 4 summit cells of each fin; stair on the east fin. PSD read back 28 layers with the right
  names and boxes; merged picture the same within 1 colour step on 302 pixels of the see-through boxes.

**Still the owner's to decide (before any piece is cut).**
1. Review the PSD: move, keep or delete any box. The west fin crown and the fin stair are optional.
2. The court is 44 x 74 because the open slot is 78 deep. If a larger court is wanted, the town pin or the flat
   must move first.
3. From the first suggestions, still open: keep the 152 flat as it is or grow it south; open-front throne hall
   or closed hall; bridge walkable with a stair or scenery only.
4. Whether the new pieces are cut as templates and laid by a `CarnCastle` table (like `CarnGathwor`), or built
   by hand in the world first.

**Next steps after the owner's review.**
1. Update `tools/carn_castle_plan.py` boxes if the owner moved or deleted any, and run it again.
2. Cut the chosen new templates into `src/main/resources/data/tolkienmobs/structure/carndum/` with a new tool
   (sizes above), add their tiles to `docs/images/carn-dum-tiles/` and `tiles.txt`, and read each back.
3. If the pieces are to generate: write `CarnCastle.java` (lots, like `CarnGathwor`), call
   `lots(level, player, CarnCastle.LOTS, ...)` in `Sites.scenery`, compile with
   `./gradlew compileJava -x createMinecraftArtifacts --offline -q`, and clear the castle chunks and site
   records if the ground changes.
4. Update `docs/next-up.md`, `docs/carn-dum-shelves.md` and `CHANGELOG.md`, and commit explicit paths.

**Not seen in a world:** nothing of the plan is cut or placed; the owner has not opened the PSD yet.

**The shelf sheet, 17 December 2026.** `docs/images/carn-dum-castle-shelf.png` comes from
`tools/carn_castle_shelf.py`. It draws the castle shelf the way the other shelves are drawn: top-down, north
up, three pixels a block, 1,619 x 2,049 pixels, in a window x 4,080..4,580 by z -8,270..-7,700 (501 x 571
blocks). The ground is `carn_shelf_sheet.ground` - the mod's own ArdaMap rules, nothing from a save. Pale green
is the 152 shelf, x 4,151..4,506 by z -8,208..-7,814, **79,417 cells**; cream is the rim stair and terraces
below it; grey is the crag, 153 to 294 in the window (ground 126..294). The split mountain is the two 30-thick
fins flanking the 50 x 110 slot floored at 152 (x 4,311..4,360 by z -8,110..-8,001), west crest 287, east 295.

Near-black is the curtain `Contours.LINES` "carndum-curtain" lays: the 152 rim stepped in 2, 3 columns thick,
7 courses high, walked the long way from 4,387, -8,137 via 4,270, -7,816 to 4,427, -8,104 by `Contours.trace`'s
own rules (set at 152, eroded twice, edge, the piece the first point stands on, shortest walk through the via
point, `Contours.inward`). On this ground that is **1,873 rim cells, 1,113 stops**, gate stop 649 at 4,319,
-7,820, and **15 towers** (`Contours.towerSpots`: both ends, every 100 stops, and 18 either side of the gate -
(4,301, -7,819) and (4,337, -7,822)). The wall and towers mark 2,787 wall, 21 gate and 1,215 tower
columns. The gate is 7 wide at 4,319, -7,819, pale in the wall. The crag's own foot is a separate ring and
carries no wall.

The existing `carn_dum_castle` tile (435 x 507 pixels, 145 x 169 blocks) is pasted at its pin 4,264, -8,032, the
blue mark at its north-west corner; its tile is the blue-grey footprint the plan sheet reuses. **The bridge is
left out:** the owner says it has not been generating. The proposed new pieces and boxes are on the plan sheet,
not on this ground sheet. The tool checks the window (the 152 shelf does not touch the border), the walk
(contiguous, every stop on the stepped-in shelf), the wall cells (inside the window) and the tile's size:
**0 faults**. **Not seen in a world:** nothing here is placed, and the wall is the code's trace, not a save's
blocks.


## The owner's town square on the castle shelf, 17 December 2026

**What the owner did.** He opened the shelf sheet in his editor, laid the town round the gate on it and saved
the layered file `docs/images/carn-dum-castle-shelf.psd` (untracked): **98 layers**, the base shelf and 97 piece
layers, every one a tile from `docs/images/carn-dum-tiles/` pasted at 100% (all 97 match a tile exactly in one
of four turns). His editor also saved the flat picture over `docs/images/carn-dum-castle-shelf.png`; that
working copy is left as he saved it and is not committed. `docs/images/carn-dum-castle-town-plan.png` is the
same picture with the sunken-square note added and a caption band under it, written by `tools/carn_castle_town.py`.

**What he placed (97 layers).**
- **The walled square**, west of the gate fan: 2 `carn_road_court_approach` (37 x 26, overlapping), 4
  `carn_terrace_corner` (9 x 9), 6 `carn_terrace_wall` (18 x 3; 4 across and 2 turned down the sides), 4
  `carn_terrace_stair` (7 x 9, one in the middle of each side), `carn_town_well` (12 x 14 at 4,227, -7,896), 4
  `carn_plaza_spire` inside the court and 8 single `carn_brazier_post` marks in it (the owner says they are
  braziers, 17 December 2026). The square is x 4,213..4,252 by z -7,907..-7,872 (40 x 36).
- **The 6-wide iron roads round it**: a corner at each outer corner, 4 straights on each side and a T at each of
  the north and south middles (both T's at x 4,227..4,238). A road then runs east and joins the gate approach,
  which climbs to the north-south gate road at x 4,321..4,326. 23 `carn_road_straight_iron`, 8
  `carn_road_corner_iron` and 3 `carn_road_t_iron` in all.
- **At the gate and the fan**: `carn_dum_wall_gate` 56 x 19 at 4,296, -7,826 with a `carn_dum_wall_run` 18 x 6
  each side (4,278, -7,824 and 4,352, -7,824); 2 `carn_dum_tower` 23 x 23 at 4,267 and 4,358, z -7,853; 4
  `wall_tower` 9 x 9 at 4,294, 4,306, 4,333 and 4,345, z -7,837; 6 `carn_plaza_spire` 7 x 7 in a row at
  z -7,845 (x 4,294, 4,303, 4,311 and 4,330, 4,339, 4,348); 4 `carn_banner_post` 3 x 3 flanking the T
  approaches (4,227 and 4,236, z -7,916 and -7,865).
- **15 `carn_road_arch_point_iron`** laid across the roads in runs of five: along the north-south road at
  x 4,347 (z -7,870..-7,854), the gate approach (z -7,844..-7,829) and south of the wall (z -7,806..-7,790).

**The sunken square, noted in the PSD.** `tools/carn_castle_town.py` adds one hideable layer on top of his 98
(`NOTE sunken town square - drop 6, clear ground`): a tinted, hatched box over the whole 40 x 36 hollow between
the roads, the words SUNKEN SQUARE / DROP 6 on it, and a callout with the levels. The owner's 97 piece layers
are renamed to say what piece they are and where they sit: `<template> <west>,<north>`, with `r90`, `r180` or
`r270` when the tile is turned (for example `carn_terrace_wall 4213,-7898 r90`, `carn_dum_tower 4267,-7853`).
The base layer keeps the name `Background` and the note keeps its name, so all 99 layer names are distinct.
Every owner layer keeps its box, pixels and mask; the PSD is read back 99 layers, merged picture the same. The
backup before the brazier rename is `.build/backup-2026-12-17-0607-psd-sunken-note/` (earlier:
`.build/backup-2026-12-17-0602-psd-sunken-note/` before the first rename, `.build/backup-2026-12-17-0558-psd-sunken-note/`
before the first note).
- **The area.** The whole square between the iron road ring: x 4,213..4,252 by z -7,907..-7,872, 40 x 36 =
  **1,440 cells**. Its 152 border cells are all iron road, no road cell lies inside, and snapped, the square's
  own pieces cover all 1,440 cells.
- **The drop: 6 blocks.** Shelf 152 -> court floor **146**; clear ground y 147..152 over the square (1,440
  cells x 6 = 8,640 blocks removed).
- **The rule.** The iron roads stay on the shelf at 152 (deck row 0 at 152, walk 153; kerb cap row 1 at
  **153**, top 153.5). `carn_terrace_wall` and `carn_terrace_corner` are 9 rows: rows 0..7 solid brick, row 8
  the chain-fence top the owner cut on 15 December. The wall top block at **154** = kerb 153 + 1 puts the
  wall/corner base at **146 (L-6)**, the same rule as Balchorth's ring walls. `carn_terrace_stair` is base
  **145 (L-7)**: its row-7 top landing is block 152, flush with the road deck, and its row-1 first tread sits
  at 146 on the court floor. The court approach, well, spires and braziers drop with the square.
- **Not yet a table.** 71 of the 97 owner layers sit 1-2 px off the 3-pixel grid; the checks snapped each to
  blocks. Nothing is cut, no `CarnCastle` table is written, and nothing is seen in a world.

**The owner's answers (17 December 2026).**
1. **Drop 6 is right.** The chain fence is the wall's top block. The drop stays 6: floor 146, walls/corners
   base 146 (L-6), terrace stairs base 145 (L-7). The note says so.
2. **The 8 single marks in the court are braziers.** Each one is a `carn_brazier_post` (1 x 1, 4 high). The 1x1
   `carn_banner` and `carn_brazier_post` tiles are the same flat blue picture, so the first pass called them
   banners. Those 8 layers now read `carn_brazier_post <west>,<north>`: 4228,-7899; 4236,-7899; 4228,-7880;
   4236,-7880; 4244,-7894; 4244,-7886; 4221,-7894; 4221,-7886. The 4 `carn_banner_post` at 4,227 / 4,236 by
   -7,916 and -7,865 are separate pieces.
3. **The arch runs and the gate wall pieces are part of the town.** The 15 `carn_road_arch_point_iron` in runs
   of five, the `carn_dum_wall_gate`, the 2 `carn_dum_wall_run`, the 2 `carn_dum_tower`, the 4 `wall_tower` and
   the 6 gate-row `carn_plaza_spire` are all to be laid as drawn. No layout question is left open.
