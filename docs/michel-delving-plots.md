# The Michel Delving plot table

Every piece of the town on the redrawn site, as `tools/michel_plots.py` checks it. Coordinates are blocks from the pin at -40, 104, -2740, x east and z south. Each piece's **y** is the ground `tools/michel_survey.py` read under its plot, less the course of the block it stands on: the piece is set down so that block lands in the ground's own top course, which stands its floor's surface level with the lane's paving. The table's **floor course** is the course its doors stand at, one above that block. The pin's own column is 103, and the survey says how far the town's ground is from it.

**The assembly's plan** is `micheldelving.plots` beside the templates, written by `--write-plan`: one line a piece, with its corner from the pin, its dy from the pin's own block and its quarter turns, in the order the pass lays them - the lanes, the square and the well, the houses, the gates and the bound. A piece is named the way a template is named, without its extension (`road_5`, not `road_5.nbt`), because that is the id the structure manager resolves and it adds the `.nbt` itself; the pass's own reader puts the extension back before it opens the file, which is the only place the two spellings meet.

**The site is 384 by 320, and its hedge is not its rectangle.** Each side reads corner block + 11 tiles of 16 + a five-block pier + the twelve-wide gate + a pier + 11 tiles + a corner block on the north and south, and 9 tiles either side of the gate on the west and east, and every tile is set back from the bound's line by its own **bay**: 0 is the line, and 5, 10 and 15 are cut back into the town, so the hedge runs in and out of the site in bays of two to five tiles. Every run starts and ends on the line, so the four corners stay square and the gates keep their piers and their lane; what moves is the hedge between them. A tile at a different bay from its neighbour meets it only at a corner, so every seam is turned by one pier of five per five blocks of step, stacked from the outer band inward: **56 piers of five** carry the ring - the eight gate piers, the four corner blocks and the steps between the bays. **The Town Hole's 55 by 60 plot stands west-on-a-lane**: its whole west face is on the burrow lane, which runs up to the High.

Lanes are 3 to 5 wide and paved in the market square's own floor - the square's floor is the template's own bottom course, so the paving is the square's section rather than a guess at it. Each lane is filled with the separate road tile of its width, laid from the end away from the gate so that the blocks which do not divide by ten fall at the gate end, where the gate's own ground covers them, or at a junction, where the next lane's tiles meet them. Those odd blocks are pavement the assembly lays by hand from the square's section. **Each lane's y is its own surveyed ground**, so a lane on a slope is laid as a stair of ten-block treads, a course or two at a time, rather than as one flat run.

## Lanes

| lane | rect (x, z, w, d) | width | length | tile | tiles | odd blocks | ground | y |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| the High, west | -186, -2, 161, 5 | 5 | 161 | road_5 | 16 | 1 at -186, -2 | 103 | 102..105 |
| the High, east | 24, -2, 161, 5 | 5 | 161 | road_5 | 16 | 1 at 184, -2 | 101 | 99..102 |
| the Cross, north | -2, -155, 5, 137 | 5 | 137 | road_5 | 13 | 5 at -2, -155 | 103 | 102..105 |
| the Cross, south | -2, 18, 5, 135 | 5 | 135 | road_5 | 13 | 5 at -2, 148 | 99 | 96..102 |
| the north lane | -26, -61, 147, 4 | 4 | 147 | road_4 | 14 | 4 at -26, -61 | 102 | 102..103 |
| the south lane | -26, 57, 158, 4 | 4 | 158 | road_4 | 15 | 4 at -26, 57 | 101 | 100..102 |
| the town hall close | -28, -58, 3, 40 | 3 | 40 | road_3 | 4 | - | 103 | 102..103 |
| the burrow lane | -145, -2, 4, 73 | 4 | 73 | road_4 | 7 | 3 at -145, -2 | 104 | 101..105 |

## The pieces

| piece | corner (x, z) | rot | floor course | ground | y | box (w x d) | front | frontage | doors: paved / inside |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| market | -24, -18 | 0 | 0 | 103 | 103 | 48 x 36 | - | - | 0 / 0 |
| well | 27, -20 | 0 | 0 | 102 | 102 | 12 x 14 | - | - | 0 / 0 |
| auction_house | -85, 3 | 0 | 0 | 102 | 102 | 44 x 24 | north | 44/44 | 0 / 0 |
| town_hall | -67, -57 | 0 | 1 | 103 | 103 | 39 x 27 | east | 27/27 | 1 / 8 |
| mathom_house | 8, -57 | 0 | 1 | 102 | 102 | 31 x 19 | north | 31/31 | 2 / 0 |
| trading_hall | 60, -57 | 0 | 6 | 102 | 97 | 23 x 19 | north | 23/23 | 0 / 2 |
| blockhouse | 96, -117 | 0 | 0 | 102 | 102 | 25 x 56 | south | 25/25 | 0 / 0 |
| cottage | 8, 39 | 0 | 0 | 101 | 102 | 13 x 18 | south | 13/13 | 1 / 0 |
| smial | 40, 41 | 0 | 1 | 102 | 102 | 19 x 16 | south | 19/19 | 2 / 0 |
| granary | 64, 42 | 0 | 3 | 101 | 99 | 13 x 15 | south | 13/13 | 1 / 0 |
| mill | 96, 61 | 0 | 5 | 100 | 96 | 29 x 28 | north | 29/29 | 0 / 4 |
| town_hole | -141, 10 | 0 | 9 | 103 | 95 | 55 x 60 | west | 60/60 | 0 / 12 |
| hedge_gate | -6, -160 | 0 | 0 | 105 | 105 | 12 x 7 | south | 5/12 | no door |
| hedge_gate | -6, 153 | 180 | 0 | 96 | 96 | 12 x 7 | north | 5/12 | no door |
| hedge_gate | -192, -6 | 270 | 0 | 104 | 104 | 7 x 12 | east | 5/12 | no door |
| hedge_gate | 185, -6 | 90 | 0 | 98 | 98 | 7 x 12 | west | 5/12 | no door |

**The floor course** is the template course the piece's doors stand at - the air a hobbit walks through, with the floor block under it - and it is read back from the file: the trading hall's six, the mill's five, the Town Hole's nine, the granary's three, and one for the town hall, the Mathom House and the smial. The Town Hole has two levels and two courses, 4 and 9, and the table takes the upper. **The block the piece stands on is one course under that**, and that is the block y measures to: the piece is set down so it lands in the ground's own top course, which stands its floor's surface level with the lane's paving and its doors at hobbit height. So **y is the corner the piece is set at**, and **ground is the survey's middle of the row it opens onto** - its frontage, the row a lane paves; the market and the well, which are their own paving, take the middle of their own box, and a gate, walked through, the middle of its passage.

**7 of the 8 pieces with doors stand on a floor of their own**: every doorway has a block under its sill in the file. cottage reads 0 of 1.

### The tiling pieces

| piece | where | corner (x, z) | rot | floor | ground | y | tiles |
| --- | --- | --- | --- | --- | --- | --- | --- |
| hedge_wall | the bound's eight runs, in the three-crown cycle | first at -187, -160 | 0 / 90 | 0 | 95..107 | 95..107 | 27 |
| hedge_wall_2 | the bound's eight runs, in the three-crown cycle | first at -171, -155 | 0 / 90 | 0 | 95..107 | 95..107 | 27 |
| hedge_wall_3 | the bound's eight runs, in the three-crown cycle | first at -155, -150 | 0 / 90 | 0 | 95..107 | 95..107 | 26 |
| hedge_wall_5 | the 8 gate piers, the 4 corner blocks and the bays' steps | first at -11, -160 | 0 | 0 | 95..108 | 95..108 | 56 |
| road_5 | the Cross, north, the Cross, south, the High, east, the High, west | first at -185, -2 | 0 / 90 | 0 | 96..105 | 96..105 | 58 |
| road_4 | the burrow lane, the north lane, the south lane | first at -19, -61 | 0 / 90 | 0 | 100..105 | 100..105 | 36 |
| road_3 | the town hall close | first at -28, -58 | 0 / 90 | 0 | 102..103 | 102..103 | 4 |

Every tile of a run is placed from the one before it: 16 blocks further along the bound's side for the hedge, 10 along the lane for the road, in the rotation the run carries. A hedge tile's bay is how far its band is set back from the bound's line - the `HEDGE_RUNS` table is the ring, tile by tile - and the pier that turns one bay into the next stands in the five columns of the tile it precedes, at the outer of the two bands, so the ring never ends in mid air. The gate rows in the table above are four instances of one template, and every pier in the ring is the same `hedge_wall_5`: the eight at the gates, the four at the bound's corners, and the forty-four that turn the bays, each of them a line of `HEDGE_RUNS`. For a gate the frontage column counts the blocks of the row just outside its town side that a lane paves: a gate is walked through rather than fronted, and five of its twelve blocks are the lane - the Cross is five wide and the passage is four.

## What the checks found

- **No two solid plots overlap.** 152 boxes - 12 houses, 4 gates, 136 hedge tiles and piers - and no pair meets.
- **The ring closes and every plot is inside it**: a flood from the bound's edge round the hedge and the gates reaches no column of any house and not the middle of the site, and every gate's passage opens on a paved lane rather than beside one.
- **Every lane is 3 to 5 wide**, and each road tile is the width of the lane it fills.
- **The Town Hole is 55 by 60** and its west face is on the burrow lane for all sixty blocks.
- **Every declared front stands on paving**, every block of it, and no house stands on a lane or a yard.
- **38 doors were walked**: 7 open onto a lane or a yard, 26 are inside their own piece - a room door, or a courtyard door that a wall stops before the box's edge - and 5 are set in a wall, with no open cell on any side at their own course.
- **Every y comes from the survey, not from the pin**: 152 boxes and 98 road tiles read, the ground 95 to 108, and the houses and gates stand -7 to +2 of the pin's 103. The plots the ground pushed are in `docs/michel-delving-ground.md`.

**Three pieces with doors open to the site through an opening rather than a door, and the table says so rather than pretending otherwise:** mill, town_hole, trading_hall. Their fronts stand on paving for every block, so the way in is there to be walked; a door where there is only an opening is a piece's job. The Town Hole's way in is the cut the plot exists to make - west, through its own band, to the burrow lane.

- cottage's doors stand on the site's own ground - not one has a block under its sill in the piece - so the course they stand at is the course the piece is laid into and its floor is the site's, not the file's.
- auction_house has no door block at all, so the table cannot say where its way in is.
- blockhouse has no door block at all, so the table cannot say where its way in is.

**What the pieces still owe the table:**

- town_hole: 5 of its 17 doorways have no open cell on any side at their own course ((27, 9, 11), (28, 9, 11), (37, 9, 28), (38, 9, 28), (38, 9, 33)), so the door stands inside the wall. That is the piece's own state and not the conversion's; opening one is a cut, not a facing.
- town_hole: 9 of its 17 doorways carry a facing that points into a block - (26, 9, 45) (file west, wall north), (26, 9, 46) (file west, wall south), (27, 9, 11) (file south, wall north), (28, 9, 11) (file south, wall north) and 5 more. The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.

**Not seen in a world:** the ground is read off the drawing by `tools/michel_survey.py` and not walked, and nothing is placed. No door has been walked through, no lane stood on, the mill's pond has not been cut into the ground the survey found under it, and no tile of the ring's new line has been laid - see `docs/michel-delving-ground.md`.
