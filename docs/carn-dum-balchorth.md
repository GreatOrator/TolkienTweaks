# imlad Balchorth - the plan, and what already stands

Written 14 December 2026. `docs/carn-dum-region.md` has the valley and the ground, `docs/carn-dum-shelves.md` has
the pieces it asks for, and `docs/carn-dum-look.md` has the pad. This file is the plan for the town as it now
stands on the world's own ground, and the work that is left.

## What stands now

- **The five terraces.** 144, 150, 156, 162 and 168, six apart, each 52 long and 27 deep, stepping up the west
  flank. Each front is a corner's 9 at x 4,170, the stair's 7 at 4,179, then two runs of 18 at 4,186 and 4,204, on
  the rows z -7,604, -7,577, -7,550, -7,523 and -7,496. The four flights are at the west end, so one line climbs
  the whole town. They are in `Sites.TERRACES`, 20 wall pieces at fixed heights.
- **Nine buildings on the terraces,** also in `Sites.TERRACES`: the well at 4,190, -7,600 and a hut at 4,205; a
  house_b at 4,188, -7,574 and a hut at 4,206; a house_a at 4,186, -7,547 and a hut at 4,208; a house_a at 4,186,
  -7,520 and a hut at 4,208; and the hall at 4,180, -7,493.
- **The ring at 140.** Walked and called closed in: 2,182 columns, 10 towers, no cut. Its gate is at 4,150,
  -7,405, seven columns wide. The rim is in `Contours.RINGS`, so every world lays it again on the recorded line.
- **The pin's shelf at 171,** at 4,190, -7,458, three over the hall's terrace. The crag's foot climbs north of it
  and the town ends there.
- **The flat inside the ring at 140 is empty.** The pad is 4,150, -7,530, radius 145, top 140.

## The shelf's own sheet, 14 December 2026

`docs/images/carn-dum-balchorth-shelf.png` is the whole walled shelf, block for block, read from the save's own
region files by `tools/carn_balchorth_shelf.py`. It is top-down, north up, **three pixels a block** - the scale the
tiles are written at - so a tile from `carn_dum_pieces.py --tiles 3` pasted at 100% puts one block on one
three-pixel square and the build icons come out at their true size against the wall.

The window is x 3,990..4,380 by z -7,750..-7,345: the pad's rim, 145 round 4,150, -7,530 as `Sites` reads it, so
the 140 contour the ring is laid on fits with ground to spare. **158,746 columns** were read - every column of the
window. **4,069** of them are the mountain stone the wall, its towers and the crag are made of. The wall's line holds
**53,417 blocks**, and **38,969** of those stand at 140 to 145, the shelf's own floor. The ground it holds runs
x 4,026..4,282 by z -7,741..-7,412.

- **The ring is a closed loop, 270 by 285, not a circle.** It follows the 140 contour of the pad's rim, so its west
  side is x 4,030, its east x 4,290 and its south z -7,405. Its gate is the red mark at 4,150, -7,405.
- **The wall's top reads as a dotted line.** The crown is a stair course, so seen from straight above its merlons
  and the gaps between them alternate a column at a time. The wall is continuous; only its top is dotted.
- **The stepped mound is drawn from the code's numbers, not the save's.** `ArdaMap.carnMound` makes the ground the
  terraces stand on: five platforms at 144, 150, 156, 162 and 168 - the last 35 rows for the hall - and a fall of
  20 blocks on the west, the east and the back, the same on all three. The mound is 92 wide, x 4,150..4,241 by
  z -7,622..-7,457. The picture tints it a stronger cream with height, draws the steps and outlines its foot in blue;
  the five fronts and the stair's 7 are the blue lines `Sites.TERRACES` stands. The save still holds the old mound -
  66 blocks west, 14 east, 37 back - so the mound in the picture is the one the code makes.
- **The pin 4,190, -7,458** is the ringed mark at the mound's south foot, on its shelf at 171.
- **The two rings meet at the north.** Balchorth's 140 ring and Urugarth's 144 ring touch, so the count of the ground
  the wall holds runs north to Urugarth's south wall. Every column of the window is made in the save now.

**What the sheet changes in this plan.** The card gave Balchorth 22,000 blocks of flat by its 1,000-a-piece rule; the
wall actually holds **53,417**, and **38,969** of them stand at 140 to 145. The five terraces take 7,020 of that, so
about **32,000** of the shelf's floor is free for the card's pieces - more than the card allowed, and the reason the
two barracks and the eight houses both fit without touching a terrace.

## The town is two parts

1. **The stair town.** It stands, and it is the picture in `docs/images/carn-dum-balchorth.png`. It is nine
   buildings, not a town: the terraces are 27 deep and the stair takes the west end of every front, so a row of
   houses does not simply repeat along them.
2. **The flat inside the ring.** This is the plan's work. It has the room the terraces do not: the gate, the way
   in, the barracks, the stores and the houses in rows.

## What goes on the flat

The counts and sizes are `docs/carn-dum-shelves.md`'s 22-piece card, which was drawn for this flat.

| piece | footprint | count | where |
| --- | --- | --- | --- |
| `carn_hold_mouth` | 34 by 30 | 1 | just inside the ring's gate, its face to the gate |
| `carn_dum_barracks` | 41 by 32 | 2 | the flat's north side, two clear of the ring |
| `carn_dum_storehouse` | 16 by 16 | 3 | behind the barracks, on the same side |
| `carn_dum_house` | 19 by 21 | 8 | rows along the flat's edge, two clear of the ring |
| `carn_dum_tower` | 23 by 23 | 2 | the ring's corners |
| `carn_barrow` | 27 by 25 | 2 | outside the ring, on the valley's shoulders |
| `carn_wight_barrow` | 16 by 16 | 1 | outside the ring, the largest |
| `carn_dum_farmhouse` | 20 by 27 | 2 | outside the ring, on the flat ground |

The eight houses are the card's own "the flat inside the 140 ring". The barracks are 32 deep, so no terrace can
take one; they are the reason the flat is the town and not an afterthought.

## The street

- **10 wide, from the ring's gate at 4,150, -7,405 to the stair's foot at 4,179, -7,604.** The stair's foot is the
  north edge of the first terrace, the one at 144.
- **The same tile as Himbar's:** two courses, row 0 the deck and row 1 the kerb, on one course for the whole run.
  The grade reads the flat, so the deck rests on it and the kerbs stand a course over.
- **Laid by the same pass.** `Sites.lots` with the grade flag set, so `regrade` lifts or strips a road that is off
  the course and relays it, and the crossings go down after the straights. Himbar's fixes are the flat's fixes.

## The order of work

1. **A plan sheet from the save's own ground.** The flat, the ring, the gate and the terraces on one picture at
   true size, then the card's boxes on it, checked for overlaps and for the two-block line off the wall - the way
   `carn_himbar_dense.py` checks Himbar. **The ground half is done:** `docs/images/carn-dum-balchorth-shelf.png`
   from `tools/carn_balchorth_shelf.py`, above. `tools/carn_balchorth_plan.py` puts the boxes on it.
2. **His layered file.** The same sheet as a PSD with one layer a piece, named in build order, so he can move any
   piece. Nothing is built from it until he says the layout is his.
3. **The table.** `CarnBalchorth.LOTS` written from the finished file by a tool of the `carn_himbar_java.py` kind,
   then `Sites.scenery` calls `Sites.lots` with it and the grade flag set.
4. **The walk.** The flat's ground is generated and not seen, so the first look is at the gate: the street on the
   flat, the hold mouth, the barracks clear of the ring, and the stair's four flights.

## Open asks for the owner

- **The barracks.** The flat's north side, or the bay the ring leaves at its east?
- **The road.** Does it end at the ring's gate, or run round outside the wall to the stair's foot?
- **The hold mouth.** Is it still wanted beside a ring gate that already stands? It is a second gate in the same
  wall.
- **The eight houses.** One row along the flat's edge, or two rows with a cross street?

## What this plan does not do

- It cuts no ground. The flat is 140 and the terraces are the shelf's own; no cut is asked for until a row is
  walked.
- It moves nothing of the ring, the terraces or the pin. `Pins.LINES` and the hand-lay box are as they are.
- It writes down no height for a piece. A building stands on its own ground and the street stands on the course
  the flat's columns share, as at Himbar.

**Not verified:** no piece of this plan is laid, and no chunk has made its ground.
