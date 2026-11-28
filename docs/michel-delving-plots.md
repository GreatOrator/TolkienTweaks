# The Michel Delving plot table

Every piece of the town on the redrawn site, as `tools/michel_plots.py` checks it. Coordinates are blocks from the pin at -40, 104, -2740, x east and z south; the pin's ground is 103, and no ground at the town's own corners has been surveyed yet.

**The site is 384 by 320**, ringed by a five-deep fangorn oak hedge. Each side reads corner block + 11 tiles of 16 + a five-block pier + the twelve-wide gate + a pier + 11 tiles + a corner block on the north and south, and 9 tiles either side of the gate on the west and east, so the bound closes without a gap and without a run overlapping another. **The Town Hole's 55 by 60 plot stands west-on-a-lane**: its whole west face is on the burrow lane, which runs up to the High.

Lanes are 3 to 5 wide and paved in the market square's own floor - the square's floor is the template's own bottom course, so the paving is the square's section rather than a guess at it. Each lane is filled with the separate road tile of its width, laid from the end away from the gate so that the blocks which do not divide by ten fall at the gate end, where the gate's own ground covers them, or at a junction, where the next lane's tiles meet them. Those odd blocks are pavement the assembly lays by hand from the square's section.

## Lanes

| lane | rect (x, z, w, d) | width | length | tile | tiles | odd blocks |
| --- | --- | --- | --- | --- | --- | --- |
| the High, west | -186, -2, 161, 5 | 5 | 161 | road_5 | 16 | 1 at -186, -2 |
| the High, east | 24, -2, 161, 5 | 5 | 161 | road_5 | 16 | 1 at 184, -2 |
| the Cross, north | -2, -155, 5, 137 | 5 | 137 | road_5 | 13 | 5 at -2, -155 |
| the Cross, south | -2, 18, 5, 135 | 5 | 135 | road_5 | 13 | 5 at -2, 148 |
| the north lane | -26, -61, 147, 4 | 4 | 147 | road_4 | 14 | 4 at -26, -61 |
| the south lane | -26, 57, 158, 4 | 4 | 158 | road_4 | 15 | 4 at -26, 57 |
| the town hall close | -28, -58, 3, 40 | 3 | 40 | road_3 | 4 | - |
| the burrow lane | -145, -2, 4, 73 | 4 | 73 | road_4 | 7 | 3 at -145, -2 |

## The pieces

| piece | corner (x, z) | rot | floor course | box (w x d) | front | frontage | doors: paved / inside |
| --- | --- | --- | --- | --- | --- | --- | --- |
| market | -24, -18 | 0 | 0 | 48 x 36 | - | - | 0 / 0 |
| well | 27, -20 | 0 | 0 | 12 x 14 | - | - | 0 / 0 |
| town_hall | -67, -57 | 0 | 1 | 39 x 27 | east | 27/27 | 1 / 8 |
| mathom_house | 8, -57 | 0 | 1 | 31 x 19 | north | 31/31 | 2 / 0 |
| trading_hall | 60, -57 | 0 | 6 | 23 x 19 | north | 23/23 | 0 / 2 |
| blockhouse | 96, -117 | 0 | 0 | 25 x 56 | south | 25/25 | 0 / 0 |
| cottage | 8, 39 | 0 | 0 | 13 x 18 | south | 13/13 | 1 / 0 |
| smial | 40, 41 | 0 | 1 | 19 x 16 | south | 19/19 | 2 / 0 |
| granary | 64, 42 | 0 | 3 | 13 x 15 | south | 13/13 | 1 / 0 |
| mill | 96, 61 | 0 | 5 | 29 x 28 | north | 29/29 | 0 / 4 |
| town_hole | -141, 10 | 0 | 9 | 55 x 60 | west | 60/60 | 0 / 12 |
| hedge_gate | -6, -160 | 0 | 0 | 12 x 7 | south | 5/12 | no door |
| hedge_gate | -6, 153 | 180 | 0 | 12 x 7 | north | 5/12 | no door |
| hedge_gate | -192, -6 | 270 | 0 | 7 x 12 | east | 5/12 | no door |
| hedge_gate | 185, -6 | 90 | 0 | 7 x 12 | west | 5/12 | no door |

**The floor course** is the template course the piece's own floor stands at, and the assembly sets the piece down that many courses below the plot's ground, burying what is under it: the trading hall's six, the mill's five, the Town Hole's nine below its entrance. Every one of those is a course the piece's own doors stand at, read back from the file, except the Town Hole's nine, which is the upper of its two floors - its lower level has doors at course 4 and 9 both.

### The tiling pieces

| piece | where | corner (x, z) | rot | floor | tiles |
| --- | --- | --- | --- | --- | --- |
| hedge_wall | the bound, in the three-crown cycle | first at -187, -160 | 0 / 90 | 0 | 27 |
| hedge_wall_2 | the bound, in the three-crown cycle | first at -171, -160 | 0 / 90 | 0 | 27 |
| hedge_wall_3 | the bound, in the three-crown cycle | first at -155, -160 | 0 / 90 | 0 | 26 |
| hedge_wall_5 | 8 gate piers and 4 corner blocks | first at -11, -160 | 0 | 0 | 12 |
| road_5 | the Cross, north, the Cross, south, the High, east, the High, west | first at -185, -2 | 0 / 90 | 0 | 58 |
| road_4 | the burrow lane, the north lane, the south lane | first at -19, -61 | 0 / 90 | 0 | 36 |
| road_3 | the town hall close | first at -28, -58 | 0 / 90 | 0 | 4 |

Every tile of a run is placed from the one before it: 16 blocks further along the bound's side for the hedge, 10 along the lane for the road, in the rotation the run carries. The gate rows in the table above are four instances of one template, and the filler's twelve instances are the corners of the bound and the piers either side of each gate; the tool's `PIERS` and `HEDGE_RUNS` hold the corners themselves. For a gate the frontage column counts the blocks of the row just outside its town side that a lane paves: a gate is walked through rather than fronted, and five of its twelve blocks are the lane - the Cross is five wide and the passage is four.

## What the checks found

- **No two solid plots overlap.** 107 boxes - eleven houses, four gates, 92 hedge tiles and piers - and no pair meets.
- **Every lane is 3 to 5 wide**, and each road tile is the width of the lane it fills.
- **The Town Hole is 55 by 60** and its west face is on the burrow lane for all sixty blocks.
- **Every declared front stands on paving**, every block of it, and no house stands on a lane or a yard.
- **38 doors were walked**: 7 open onto a lane or a yard, 26 are inside their own piece - a room door, or a courtyard door that a wall stops before the box's edge - and 5 are set in a wall, with no open cell on any side at their own course.

**Three pieces with doors open to the site through an opening rather than a door, and the table says so rather than pretending otherwise:** mill, town_hole, trading_hall. Their fronts stand on paving for every block, so the way in is there to be walked; a door where there is only an opening is a piece's job. The Town Hole's way in is the cut the plot exists to make - west, through its own band, to the burrow lane.

- blockhouse has no door block at all, so the table cannot say where its way in is.

**What the pieces still owe the table:**

- town_hole: 5 of its 17 doorways have no open cell on any side at their own course ((27, 9, 11), (28, 9, 11), (37, 9, 28), (38, 9, 28), (38, 9, 33)), so the door stands inside the wall. That is the piece's own state and not the conversion's; opening one is a cut, not a facing.
- town_hole: 9 of its 17 doorways carry a facing that points into a block - (26, 9, 45) (file west, wall north), (26, 9, 46) (file west, wall south), (27, 9, 11) (file south, wall north), (28, 9, 11) (file south, wall north) and 5 more. The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.

**Not seen in a world:** nothing is placed, and no ground at the town's own corners has been surveyed, so every y here is the pin's ground plus the piece's floor course and not a read height. No door has been walked through, no lane has been stood on, and the mill's pond, which is part of its own plate, has not met the ground round it.
