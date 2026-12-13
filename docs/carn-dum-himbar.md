# Himbar - the plan, before anything stands

Written 9 December 2026. `docs/carn-dum-region.md` names the town and the pieces it takes; this file is the plan
on the drawn ground it would stand on: the wall line, the gate, the streets, the four house bands and their
plots, the hall and the well. **Nothing is placed and nothing is pinned.** `docs/images/carn-dum-himbar.png`
draws it, and `tools/carn_himbar_plan.py` makes that sheet.

## What the ground gives

The pin is `4,470, -7,980`, and the drawn ground under the town's 149 by 115 block plan runs **88 to 105** -
seventeen blocks over the whole of it, which is the region sheet's own reading.

**The crag is checked, because it is not in the drawing.** `ArdaMap.carnDumCrag` stands east of the castle and
its talus runs out to x 4,390 + 120, so a site read off `arda_ground` alone could be under rock. At Himbar's
column it is not: 4,470, -7,980 reads 89 drawn and 89 with the crag laid over it, and the talus stops about
forty blocks west of the town. The wall's north-west corner, 4,446, -8,002, stands at the scree's foot and is
clear of it by a block.

The plan is a skirt, not a platform: the north wall sits at **88 to 92**, the south wall at **100 to 105**, and
each band of houses is five to six blocks above the one north of it. Every piece seats itself on its own ground,
so the wall steps with the hill and no cutting pass is needed.

## The town

| what | x | z | notes |
|---|---|---|---|
| the wall, outer face | 4,446 to 4,594 | -8,002 to -7,888 | 149 by 115, perimeter 528 |
| the gate, 56 by 19 | 4,486 to 4,541 | -8,002 to -7,984 | in the north wall, the road from the castle |
| main street, 6 wide | 4,511 to 4,516 | -7,984 to -7,895 | from the gate's passage to the south wall |
| cross street 1, 6 wide | 4,446 to 4,594 | -7,975 to -7,970 | |
| cross street 2, 6 wide | 4,446 to 4,594 | -7,948 to -7,943 | |
| cross street 3, 6 wide | 4,446 to 4,594 | -7,921 to -7,916 | |
| band 1, 21 deep | 4,452 to 4,591 | -7,983 to -7,963 | ground 88 to 93 |
| band 2, 21 deep | 4,452 to 4,591 | -7,969 to -7,949 | ground 91 to 96 |
| band 3, 21 deep | 4,452 to 4,591 | -7,942 to -7,922 | ground 95 to 99 |
| band 4, 21 deep | 4,452 to 4,591 | -7,915 to -7,895 | ground 98 to 102 |

**The plots.** Seven to a band, 19 wide by 21 deep: three west of the main street at x 4,452, 4,472 and 4,492,
four east of it at x 4,517, 4,537, 4,556 and 4,573. That is 28 plots; the hall takes two in band 2, at 4,472 and
4,492, and the well's yard takes one, at 4,517, which leaves **25 houses** - inside the sheet's 20 to 30. The
hall stands at 4,471 so that it covers exactly those two plots and not a block of the plot west of it; nothing is
drawn under the hall or the well, and `tools/carn_himbar_plan.py` asserts it before it writes the sheet.

| piece | size | how many | where |
|---|---|---|---|
| gatehouse | 56 by 15 by 19 | 1 | the north wall, 4,486, -8,002 |
| wall run | 18 by 15 by 6 | 1 in the kit | the stretch east of the gate, 4,542, -8,002 |
| wall corner | 18 by 15 by 18 | 1 in the kit | the north-east corner, 4,577, -8,002 |
| the hall | 35 by 34 by 22 | 1 | band 2, 4,471, -7,969 |
| the well | 12 by 11 by 14 | 1 | band 2, 4,520, -7,960 |
| `carn_town_house_a` | 20 by 19 | 10 | the wider plots |
| `carn_town_house_b` | 15 by 20 | 8 | the narrow ones |
| `carn_town_hut` | 13 by 14 | 5 | the back corners of bands 1 and 4 |
| `carn_village_farm` | 16 by 28 | 2 | two fields south of the south wall |

**What the wall costs, measured 9 December 2026.** The kit's pieces are smaller than their boxes: a **wall run**
is 18 by 15 by 6 and holds **560 blocks** (35% of 1,620, the rest is the walkway's air), a **corner** holds 1,024 of
4,860, the **gate** 2,333 of 15,960. All three files are already on disk, so more copies cost **nothing**: one
template can stand at any number of spots, which is what `Pins.EXTRA` and `Sites.curtain` now do.

The line measured: the outer face is 528, the **centreline 504**. The gate takes 56 of it; the rest is five
stretches - 40, 53, 149, 103 and 103 - because the runs carry the corners themselves: two runs meeting at right angles
already fill the 6 by 6 square, so the corner piece is a bastion and not a joint. 40 needs 3 runs, 53 needs 3, 149
needs 9, and each 103 needs 6, so the line is **27 runs** and the gate. The count is:

| the line, cheapest | pieces | blocks | spots |
|---|---|---|---|
| the gate | 1 | 2,333 | 1 |
| wall run | 27 | 15,120 | 27 |
| **total** | **28** | **17,453** | **28** |

Four corner bastions are a look, not a need: they add 4,096 blocks and 4 spots, which makes **21,549 blocks and
32 spots**, and they are in the table now as the optional layer below. Each spot also gets its footprint underpinned
with at most 6 of dirt and swept above the roofline, so the line is 32 terrain edits on ground that falls 17 blocks
from the north-east to the south-west; the runs step with it, 1 block at a time.

**The other way - the wall as ground.** A pass in `Sites` that writes the line block by block: 480 of length, 6
thick, 15 tall, which is 43,200 solid, or about 15,000 if it is hollowed to the kit's 35%. It needs no art and no
spot list, it follows the slope exactly so nothing is filled or swept, and it cannot leave a seam. But it is plain
cobble unless the merlons, the walkway, the torches, the arrow slits and the buttressed base are all written again,
and that is design the owner has to look at in game. Cost in code: about 120 lines and a new look to judge.

**So the cheapest is the pieces**: 32 spots of files that exist, 21,549 blocks, and a mechanism that already
stands Urugarth's 54. The gate is the only piece that must be pinned by eye, because its passage has to meet the
road.

**The line is in the ground table, 9 December 2026.** `Pins.EXTRA` now holds Himbar's wall: **27 runs, one gate
spot and the four corner bastions - 32 spots, 21,549 blocks**. The run count settled at 27 and not the 25 the
arithmetic gave, because a run cannot be split across a side: the stretches are 40 (north-west of the gate), 53
(north-east), 149 (south), 103 (east) and 103 (west), and 40 needs 3, 53 needs 3, 149 needs 9, and each 103 needs 6.
The north and south ends carry the corners, and the four bastions are the corner towers on top of them.

Opposite sides are turned half about from each other: north and south are 180 apart and east and west are, so
whichever long face of the run is the outer one, both sides of a pair show it outward. Urugarth's west return has
since been turned the same way about, so both its returns face out too.

Each spot's height is the highest ground under its own footprint, so the line steps with the fall: 88 at the
north-west end, 91 at the gate, 92 to 93 east of it, 95 to 102 down the east side and 99 to 103 along the south.

The gate is one spot under the gate key, which is also Urugarth's single pin - one piece of stonework, two places.
It lays in the same approach as the two runs nearest to it, so standing at it raises the gate and its neighbours
together; the passage is the thing to look at, because it has to meet the road in.

**Blocks to judge it from:** 4,513, 88, -8,035 for the gate passage, head on from the north road; 4,460, 89, -8,030
for the north side from the west; 4,600, 96, -7,995 for the north-east corner, looking west along the wall.
**Not seen in a world:** nothing raised.

### The four corner bastions, an optional layer

The kit's corner piece is 18 by 18 by 15 and holds 1,024 blocks. It **is** in `Pins.EXTRA` now, under the
corner key, as this layer. The line would stand without it - two runs meeting at right angles already fill the 6 by 6
square, so the piece is a look and not a joint - but what it buys is a tower at each corner, 18 thick instead of 6,
that juts 12 blocks into the yard on both sides. It costs 4,096 blocks and 4 spots, which makes the wall **32 spots
and 21,549 blocks**.

| corner | spot (north-west corner of the piece) | ground under it |
|---|---|---|
| north-west | 4,446, **89**, -8,002 | 87 to 89 |
| north-east | 4,577, **94**, -8,002 | 92 to 94 |
| south-west | 4,446, **99**, -7,905 | 96 to 99 |
| south-east | 4,577, **103**, -7,905 | 100 to 103 |

The runs do not have to move. Each bastion swallows the first run of the two sides it joins - the north side's
westernmost run is 4,446..4,463 and the bastion at the north-west corner is 4,446..4,463 by -8,002..-7,985 - so the
stone inside the bastion is simply hidden and the wall reads as continuous into it. The four spots are in the
corner key's list in `Pins.EXTRA`, after Urugarth's two:

```java
            new Spot(new BlockPos(4446, 89, -8002), Rotation.NONE),
            new Spot(new BlockPos(4577, 94, -8002), Rotation.NONE),
            new Spot(new BlockPos(4446, 99, -7905), Rotation.NONE),
            new Spot(new BlockPos(4577, 103, -7905), Rotation.NONE)
```

**The look is drawn both ways:** `docs/images/carn-dum-himbar-corner.png`, from `tools/carn_himbar_corner.py`, the
north-east corner at 10 pixels to the block. Without the bastion the corner is a 6 by 6 square, the same 15 high,
and the wall turns at right angles with nothing but its own thickness at the turn. With it the north wall stops at
the bastion's west face and the east wall leaves from its south face, so the corner is a square tower that reads as
one from three sides. **Not seen in a world:** the drawing is the plan, not a render.

**The plots are a list, and the town is laid from it, 9 December 2026.** A pin gives a template one spot, which
cannot build a town: twenty-three houses of four kinds in a grid. So `Sites.Plot` is a rectangle of ground, the piece
that stands in it and the way it is turned, and `Sites.PLOTS` is Himbar's twenty-five - ten house_a, eight house_b,
five huts and the two farms. `tools/carn_himbar_plots.py` writes the list and refuses it if two bodies would meet or
one would cross the wall, the hall, the well or a street, so the drawing and the build cannot drift apart.

The pass works out what a plot does not say. It centres the piece in its rectangle, turns it, and sets it on the
**highest earth under the piece's own footprint**, so every house stands on its own ground and the town steps down
the fall from 88 at the north wall to 102 at the south in one-block steps rather than on one plinth. The ground under
the rest of the footprint is filled with dirt, and the hill above the roof is swept off, as it is for any build.

Read in a world, it is this: you come in from the gate and band 1 raises first - three wide houses facing the road,
a hut, three of the narrow ones - then the far bands as you walk south, plot by plot, because a plot 64 blocks away
is not laid. Nothing rises until you are near it, and nothing lays twice: a plot whose corner already holds its piece
is left alone. The huts stand two blocks back from the street in a yard; the houses fill theirs; the hall and the well
keep their own pins. The two farms are not in the town at all: a field is 16 by 28 and a band is 21 deep, so they
stand south of the south wall, flanking the ground below the town.

Two plots do not take a house: band 2 at 4,556 and band 3 at 4,573. They read as yards, which is what a town has.
**Not seen in a world:** nothing raised, and the centring puts the last column of houses at 4,574..4,588, one clear of
the east wall's inner face at 4,589.

## Walking it, when it stands

| what to stand on | block | look |
|---|---|---|
| the road in from Carn Dum, facing the gate | 4,513, 90, -8,030 | south |
| inside the gate, on the main street | 4,513, 91, -7,978 | south |
| the first cross street, west arm | 4,480, 93, -7,972 | west |
| the hall's north face | 4,487, 96, -7,974 | south |
| the well | 4,526, 95, -7,958 | east, then south |
| the south wall, looking back up the street | 4,513, 101, -7,880 | north |
| outside the east wall, looking in | 4,600, 97, -7,940 | west |

**The order to judge it**

1. From the road, the gate and the wall line against the crag's foot: is the north edge of town clear of the
   scree, and is the gate wide enough to be the only way in?
2. Through the gate and down the main street: the six-wide passage, then the first band of plots either side.
3. The fall between bands - band 1 at 88 to 93, band 4 at 98 to 102. Are five or six blocks of step right, or
   does the town want a longer, shallower fall?
4. The hall on band 2, then the well beside it.
5. The three cross streets: at 6 wide they are alleys, and the sheet's own town reads on alleys.
6. The south wall and the ground outside it: the town's south end is its highest, and the sheet's road leaves
   there.

**Not seen in a world:** nothing is placed, and the plan has not been walked. The heights are `arda_ground`'s
and the crag's own arithmetic; the ground in a world can differ by the crag's noise and the masks.

## A dense layout from the same pieces, 13 December 2026

The owner asked for Himbar at the density he laid Urugarth at, from the same kit - and then for it to stay inside
Himbar's shelf, which the first try did not. `tools/carn_himbar_dense.py` now reads the shelf itself, from the same
field the pads make (`carn_shelf_sheet.ground`), and refuses any piece that stands off the 148 flat.

**What the shelf gives.** The flat at 148 is a lobe, not the box the wall was pinned round. Where the town stands it
runs about 4,510..4,620 by -8,006..-7,894, and it narrows to the north. The box the wall's pins hold,
4,446..4,594 by -8,002..-7,888, is **66% on the flat**: its western third stands on the bank, which is the ground
the first try put pieces on. The town and its wall now sit on the flat - the wall's outer faces **4,511..4,620 by
-8,006..-7,894**, six thick, and the ground inside it **4,517..4,614 by -8,000..-7,900** is 100% at 148.

| what | ground | pieces |
| --- | --- | --- |
| row 1, its front on the first cross street | 4,517..4,614 by -8,000..-7,980 | 4 |
| row 2, the well and the spire in its east court | 4,517..4,614 by -7,969..-7,949 | 5 |
| row 3, the shops and the barn | 4,517..4,614 by -7,938..-7,922 | 4 |
| row 4, the hall and a house on the lane | 4,517..4,614 by -7,921..-7,900 | 3 |
| main street, 10 wide | 4,561..4,570 by -8,000..-7,900 | 8 `carn_road_straight` and 2 arches |
| cross 1, 10 wide | 4,517..4,614 by -7,979..-7,970 | 8 `carn_road_straight`, turned |
| cross 2, 10 wide | 4,517..4,614 by -7,948..-7,939 | 8 `carn_road_straight`, turned |
| the gate | 4,538..4,593 by -8,006..-7,988 | 1 `carn_dum_wall_gate` |
| four bastions | the wall's corners | 4 `carn_dum_wall_corner` |
| two farms | south of the south wall | 2 `carn_village_farm` |

**49 pieces, and 16 of them are bodies.** The ground inside a wall that stands on the shelf is 98 by 101, smaller
than the first try's 137 by 103, so the town holds fewer pieces. The bodies cover **5,227 of the 9,898 columns,
53%**; with the streets, the wall and the bastions the town fills 83%. The bodies are `carn_dum_house` 4,
`carn_town_house_a` 1, `carn_town_house_b` 1, `carn_house_timber_a` 3, `carn_house_timber_b` 2,
`carn_house_timber_c` 3, `carn_dum_storehouse` 1, `carn_barn` 1, `carn_town_well` 1, `carn_plaza_spire` 1 and the
`carn_town_hall`.

**What the tool checks.** Every piece's footprint comes from its own `.nbt` and is turned in its own frame, and every
foot of it must stand on the 148 flat. The sheet is refused if two bodies meet, if a body leaves the wall's inner
face, if a street piece leaves its street, if a farm stands inside the wall, or if any piece stands off the shelf.

**The wall's pins still hold the old box.** `Pins.LINES` has Himbar's north and south sides at z -8,002 and -7,894,
its returns at x 4,446 and 4,589, and its gate at 4,486; this sheet stands the wall at the new box above. Moving the
pins moves stone in a world, so it is not done here: the numbers to change are those five lines, the four corners
and the gate.

### At true size, on the town's own ground

`docs/images/carn-dum-himbar-true-size.png` is the same layout at the pieces' real size on Himbar's ground: the
save's own columns, three pixels a block, north up, then every piece cut to its tight box and laid on its block.
`docs/images/carn-dum-himbar-true-size.psd` is the layered file beside it - the map as the bottom layer and one
see-through layer for each of the 49 pieces, named after it with its west and north block, so a piece can be
dragged. `docs/images/carn-dum-himbar-plan-overlay.png` is the boxes alone on the same canvas, see-through, to
paste over a map as the compound's overlay is. The dark band is the wall this layout stands on the shelf; the gate
and the four bastions are layers of their own. `tools/carn_himbar_psd.py` writes all three, and it reads the
layered file back to check every layer's place and the merged picture.

**Not seen in a world:** nothing is placed, and the ground is the save's columns, not a fresh walk.
