# The Michel Delving plot table

Every piece of the town on the redrawn site, as `tools/michel_plots.py` checks it. Coordinates are blocks from the pin at -40, 104, -2740, x east and z south. Each piece's **y** is the ground `tools/michel_survey.py` read under its plot, less the course of the block it stands on: the piece is set down so that block lands in the ground's own top course, which stands its floor's surface level with the lane's paving. The table's **floor course** is the course its doors stand at, one above that block. The pin's own column is 103, and the survey says how far the town's ground is from it.

**The assembly's plan** is `micheldelving.plots` beside the templates, written by `--write-plan`: one line a piece, with its corner from the pin, its dy from the pin's own block and its quarter turns, in the order the pass lays them - the lanes, the square and the well, the houses, the gates and the bound. A piece is named the way a template is named, without its extension (`road_5`, not `road_5.nbt`), because that is the id the structure manager resolves and it adds the `.nbt` itself; the pass's own reader puts the extension back before it opens the file, which is the only place the two spellings meet.

**The site is 384 by 320, and its hedge is not its rectangle.** Each side reads corner block + 11 tiles of 16 + a five-block pier + the twelve-wide gate + a pier + 11 tiles + a corner block on the north and south, and 9 tiles either side of the gate on the west and east, and every tile is set back from the bound's line by its own **bay**: 0 is the line, and 5, 10 and 15 are cut back into the town, so the hedge runs in and out of the site in bays of two to five tiles. Every run starts and ends on the line, so the four corners stay square and the gates keep their piers and their lane; what moves is the hedge between them. A tile at a different bay from its neighbour meets it only at a corner, so every seam is turned by one pier of five per five blocks of step, stacked from the outer band inward: **56 piers of five** carry the ring - the eight gate piers, the four corner blocks and the steps between the bays. **The Town Hole's 55 by 60 plot stands west-on-a-lane**: its whole west face is on the burrow lane, which runs up to the High.

Lanes are 3 to 5 wide and paved in the market square's own floor - the square's floor is the template's own bottom course, so the paving is the square's section rather than a guess at it. Each lane is filled with the separate road tile of its width, laid from the end away from the gate so that the blocks which do not divide by ten fall at the gate end, where the gate's own ground covers them, or at a junction, where the next lane's tiles meet them. Those odd blocks are pavement the assembly lays by hand from the square's section. **Each lane's y is its own surveyed ground**, so a lane on a slope is laid as a stair of ten-block treads, a course or two at a time, rather than as one flat run.

## Lanes

| lane | rect (x, z, w, d) | width | length | tile | tiles | odd blocks | ground | y |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| the High, west | -186, -2, 162, 5 | 5 | 162 | road_5 | 16 | 2 at -186, -2 | 103 | 102..105 |
| the High, east | 24, -2, 161, 5 | 5 | 161 | road_5 | 16 | 1 at 184, -2 | 101 | 99..102 |
| the Cross, north | -2, -155, 5, 137 | 5 | 137 | road_5 | 13 | 5 at -2, -155 | 103 | 102..105 |
| the Cross, south | -2, 18, 5, 135 | 5 | 135 | road_5 | 13 | 5 at -2, 148 | 99 | 96..102 |
| the north lane | -26, -61, 147, 4 | 4 | 147 | road_4 | 14 | 4 at -26, -61 | 102 | 102..103 |
| the south lane | -26, 57, 158, 4 | 4 | 158 | road_4 | 15 | 4 at -26, 57 | 101 | 100..102 |
| the town hall close | -28, -58, 3, 40 | 3 | 40 | road_3 | 4 | - | 103 | 102..103 |
| the burrow lane | -145, -2, 4, 73 | 4 | 73 | road_4 | 7 | 3 at -145, -2 | 104 | 101..105 |
| the low lane | -2, 100, 122, 4 | 4 | 122 | road_4 | 12 | 2 at -2, 100 | 99 | 98..99 |
| the works lane | 3, -107, 88, 4 | 4 | 88 | road_4 | 8 | 4 at 3, -107 | 103 | 103..103 |

## The pieces

| piece | corner (x, z) | rot | floor course | ground | y | box (w x d) | front | frontage | doors: paved / inside |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| market | -24, -18 | 0 | 0 | 103 | 103 | 48 x 36 | - | - | 0 / 0 |
| well | 27, -20 | 0 | 0 | 102 | 101 | 12 x 14 | - | - | 0 / 0 |
| auction_house | -68, 3 | 0 | 0 | 102 | 102 | 44 x 24 | north | 44/44 | 0 / 0 |
| town_hall | -67, -57 | 0 | 1 | 103 | 103 | 39 x 27 | east | 27/27 | 1 / 8 |
| mathom_house | 8, -57 | 0 | 1 | 102 | 102 | 31 x 19 | north | 31/31 | 2 / 0 |
| trading_hall | 60, -57 | 0 | 6 | 102 | 101 | 23 x 19 | north | 23/23 | 0 / 2 |
| blockhouse | 96, -117 | 0 | 0 | 102 | 102 | 25 x 56 | south | 25/25 | 0 / 0 |
| cottage | 8, 39 | 0 | 0 | 101 | 102 | 13 x 18 | south | 13/13 | 1 / 0 |
| smial | 40, 41 | 0 | 1 | 102 | 102 | 19 x 16 | south | 19/19 | 2 / 0 |
| burrow | 88, 25 | 0 | 6 | 100 | 95 | 26 x 32 | south | 26/26 | 0 / 2 |
| granary | 64, 42 | 0 | 3 | 101 | 99 | 13 x 15 | south | 13/13 | 1 / 0 |
| mill | 96, 61 | 0 | 5 | 100 | 100 | 29 x 28 | north | 29/29 | 0 / 4 |
| town_hole | -141, 10 | 0 | 9 | 103 | 95 | 55 x 60 | west | 60/60 | 0 / 12 |
| byre | 4, -102 | 0 | 13 | 102 | 102 | 50 x 41 | south | 50/50 | 0 / 1 |
| weaver | 58, -86 | 180 | 1 | 102 | 102 | 28 x 25 | south | 28/28 | 1 / 0 |
| cooper | 4, -127 | 90 | 10 | 103 | 94 | 17 x 20 | south | 17/17 | 1 / 2 |
| forge | 24, -124 | 180 | 7 | 103 | 97 | 17 x 17 | south | 17/17 | 1 / 0 |
| chandler | 44, -126 | 180 | 0 | 104 | 103 | 19 x 19 | - | - | 0 / 0 |
| bakehouse | 68, -122 | 0 | 1 | 103 | 103 | 18 x 15 | - | - | 2 / 1 |
| dairy | -120, -140 | 0 | 2 | 105 | 104 | 36 x 30 | - | - | 2 / 3 |
| tearoom | -60, 70 | 0 | 1 | 98 | 98 | 24 x 19 | - | - | 3 / 6 |
| smithy | 41, -11 | 0 | 1 | 102 | 102 | 11 x 9 | south | 11/11 | 1 / 0 |
| bakery | 55, -11 | 0 | 1 | 102 | 102 | 9 x 9 | south | 9/9 | 1 / 0 |
| house_a | 67, -11 | 0 | 1 | 102 | 102 | 9 x 9 | south | 9/9 | 5 / 0 |
| house_b | 79, -11 | 0 | 1 | 101 | 101 | 11 x 9 | south | 11/11 | 4 / 0 |
| house_c | 93, -11 | 0 | 1 | 102 | 102 | 9 x 9 | south | 9/9 | 4 / 0 |
| house_a | 105, -11 | 0 | 1 | 101 | 101 | 9 x 9 | south | 9/9 | 5 / 0 |
| house_b | 117, -11 | 0 | 1 | 101 | 101 | 11 x 9 | south | 11/11 | 4 / 0 |
| house_c | 131, -11 | 0 | 1 | 101 | 101 | 9 x 9 | south | 9/9 | 4 / 0 |
| inn | 30, 3 | 180 | 1 | 102 | 102 | 13 x 9 | north | 13/13 | 1 / 0 |
| house_a | 46, 3 | 180 | 1 | 102 | 102 | 9 x 9 | north | 9/9 | 5 / 0 |
| house_b | 58, 3 | 180 | 1 | 102 | 102 | 11 x 9 | north | 11/11 | 4 / 0 |
| house_c | 72, 3 | 180 | 1 | 101 | 101 | 9 x 9 | north | 9/9 | 4 / 0 |
| house_a | 84, 3 | 180 | 1 | 101 | 101 | 9 x 9 | north | 9/9 | 5 / 0 |
| house_b | 96, 3 | 180 | 1 | 101 | 101 | 11 x 9 | north | 11/11 | 4 / 0 |
| house_c | 110, 3 | 180 | 1 | 101 | 101 | 9 x 9 | north | 9/9 | 4 / 0 |
| house_a | 122, 3 | 180 | 1 | 101 | 101 | 9 x 9 | north | 9/9 | 5 / 0 |
| hole_a | -18, -134 | 270 | 1 | 104 | 103 | 16 x 15 | east | 15/15 | 0 / 0 |
| hole_b | -18, -116 | 270 | 1 | 103 | 103 | 16 x 15 | east | 15/15 | 0 / 7 |
| hole_c | -18, -98 | 270 | 1 | 103 | 103 | 16 x 15 | east | 15/15 | 0 / 6 |
| hole_a | -18, -80 | 270 | 1 | 103 | 102 | 16 x 15 | east | 15/15 | 0 / 0 |
| hole_b | -18, -57 | 270 | 1 | 103 | 103 | 16 x 15 | east | 15/15 | 0 / 7 |
| hole_a | -18, 26 | 270 | 1 | 102 | 101 | 16 x 15 | east | 15/15 | 0 / 0 |
| hole_b | -18, 61 | 270 | 1 | 100 | 100 | 16 x 15 | east | 15/15 | 0 / 7 |
| hole_c | -18, 79 | 270 | 1 | 99 | 99 | 16 x 15 | east | 15/15 | 0 / 6 |
| hole_a | -18, 97 | 270 | 1 | 98 | 97 | 16 x 15 | east | 15/15 | 0 / 0 |
| hole_b | -18, 115 | 270 | 1 | 97 | 97 | 16 x 15 | east | 15/15 | 0 / 7 |
| hole_c | -18, 133 | 270 | 1 | 96 | 96 | 16 x 15 | east | 15/15 | 0 / 6 |
| hole_a | 8, 84 | 0 | 1 | 99 | 98 | 15 x 16 | south | 15/15 | 0 / 0 |
| hole_b | 26, 84 | 0 | 1 | 99 | 99 | 15 x 16 | south | 15/15 | 0 / 7 |
| hole_c | 44, 84 | 0 | 1 | 99 | 99 | 15 x 16 | south | 15/15 | 0 / 6 |
| hole_a | 62, 84 | 0 | 1 | 99 | 98 | 15 x 16 | south | 15/15 | 0 / 0 |
| hole_b | 10, 104 | 180 | 1 | 99 | 99 | 15 x 16 | north | 15/15 | 0 / 7 |
| hole_c | 28, 104 | 180 | 1 | 99 | 99 | 15 x 16 | north | 15/15 | 0 / 6 |
| hole_a | 46, 104 | 180 | 1 | 99 | 98 | 15 x 16 | north | 15/15 | 0 / 0 |
| hole_b | 64, 104 | 180 | 1 | 99 | 99 | 15 x 16 | north | 15/15 | 0 / 7 |
| hole_c | 82, 104 | 180 | 1 | 99 | 99 | 15 x 16 | north | 15/15 | 0 / 6 |
| hedge_gate | -6, -160 | 0 | 0 | 105 | 105 | 12 x 7 | south | 5/12 | no door |
| hedge_gate | -6, 153 | 180 | 0 | 96 | 96 | 12 x 7 | north | 5/12 | no door |
| hedge_gate | -192, -6 | 270 | 0 | 104 | 104 | 7 x 12 | east | 5/12 | no door |
| hedge_gate | 185, -6 | 90 | 0 | 98 | 98 | 7 x 12 | west | 5/12 | no door |


## The town's other buildings, and its street

The twenty templates the site was drawn round are the town's landmarks and its 2013 shells; a town is also the small buildings it runs on and the things that stand in its street. **168 more pieces stand in this plan**: 45 houses, workshops and burrows, 89 lamps, benches and signposts, and 34 trees. The **east High is the Men's quarter** - the smithy, the bakery and the inn nearest the market, a house either side of the road and the rest of the row in the same three shapes so no two neighbours are the same size - while the **Cross's two verges and the new low lane** carry the hobbit holes, and the trees keep to the greens between them. Every lamp stands on the grass verge one block outside its lane and never on the paving; every tree's whole box is inside the ring and off every lane, so no crown hangs in a lane or a doorway. A tree and a lamp are templates like any other, so the plan lays them and the checks read them: the same survey sets their y, the same flood says they are inside the hedge, and the same overlap test says no two stand in one place.

**Eight of the buildings are workshops the town was given as stand-ins** rather than drawn to its rows of nine and eleven: the **byre** (50 by 41), the **dairy** (36 by 30), the **weaver**, the **tearoom**, the **cooper**, the **chandler**, the **bakehouse** and the **forge**. They are not this tool's palette at its own scale, so they are placed by their doors and their size: the byre and the weaver keep the north lane's row, the **works lane** is cut off the Cross behind it for the cooper, the forge and the chandler, and the three whose doors open more than one way - the dairy on all four sides, the tearoom on all four, the bakehouse on its two long ones - stand in closes of their own, four blocks of yard round each, because a door in the middle of a field is the one thing this table will not allow.

| piece | in the plan | what it is |
| --- | --- | --- |
| house_a | 5 | a cottage: oak plinth, dark-oak roof, a gable to the street |
| house_b | 4 | a whitewashed cottage: wool infill, spruce roof |
| house_c | 4 | a stone cottage: stone-brick walls, oak roof |
| smithy | 1 | a forge porch, two blast furnaces, a chimney through the roof |
| bakery | 1 | a brick oven and chimney, a slab counter, flour in the corners |
| inn | 1 | a wide house with a board over the door and lanterns at its corners |
| hole_a | 7 | a burrow in the Shire's lebethron, trimmed in dark oak: an arched way in, a walled garden and a fence gate on the lane |
| hole_b | 7 | the same burrow in oak, trimmed in spruce |
| hole_c | 6 | the same burrow in dark oak, trimmed in oak |
| burrow | 1 | the walled burrow, 26 by 32: a gated path through its garden, the house behind it and a cellar in the bank under its floor |
| lamp | 63 | a stone base, a fence post and a lantern |
| bench | 1 | slab seat, fence legs, fence arms |
| signpost | 3 | a log post with a board on its face |
| oak_tree | 16 | an oak: five-block trunk, a crown of leaves |
| pine_tree | 18 | a spruce: seven-block trunk, a cone of leaves |
| byre | 1 | a big byre, 50 by 41: its open front on the north lane, its back on the works lane |
| dairy | 1 | a dairy, 36 by 30, in a close of its own on the north-west green |
| weaver | 1 | the weaver's shop, turned so its door faces the north lane |
| tearoom | 1 | a tearoom in a close south of the Low, open on all four sides |
| cooper | 1 | the cooper's, its three doors on the works lane |
| chandler | 1 | the chandler's: the one of the eight with no door block |
| bakehouse | 1 | a bakehouse whose two long sides stand on its own close |
| forge | 1 | the forge, its door on the works lane |
| trough | 1 | a stone watering trough on its own cobbled base: a walled rim with water between |
| woodpile | 1 | firewood on a cobbled shelf: two courses of logs with the block it is split on beside them |
| notice | 1 | a notice board on a stone foot: two posts, a planked board with signs pinned to it and a pent roof |
| planter_rose | 1 | a flower box of roses behind spruce trapdoors |
| planter_peony | 1 | a flower box of peonies and pink petals |
| planter_tulip | 1 | a square bed of white tulips |
| planter_daisy | 1 | a square bed of oxeye daisies |
| planter_barrel | 1 | a bed of pink petals with a barrel at its corner |
| lamp_post | 4 | four lanterns and four candles on a brick post |
| stall | 4 | a market stall: a white-wool awning over a counter |
| crop_carrot | 1 | a bed of carrots behind dark-oak trapdoors |
| crop_beetroot | 1 | a bed of beetroot behind dark-oak trapdoors |
| crop_wheat | 1 | a bed of wheat with a composter at its corner |

**The mayor's hill is sloped, and the auction house is 17 blocks off it.** The Town Hole is a 55 by 60 prism of earth whose three open sides stand in a wall up to 33 blocks high; cutting its rim inside the box only chamfers a prism, so the pass now builds the hill's fall *outside* the box - from the crown at the box's edge to the country's ground over 7 columns north, 17 east and 30 south, inside a circle that rounds the corners - and the west face is kept, because that is the burrow lane's cut and the door is in it. The auction house stood against the box's east foot, which is why it has moved 17 east of where it was: every column of the hill's east fall is now clear, and the table refuses any house, lamp or tree on it.

**The street pieces are bought in rather than drawn.** Thirteen of them are cropped out of `Templates/rebirthmedievalpack.nbt` by `tools/michel_pack.py`: the pack is a display board of some seventy builds in one structure file, so each piece is cut to its own box, from its own base course - the builds lie one course over the board - and the board's concrete with it. On the way out its timber is re-cut in the town's woods: the pack's crimson, mangrove, jungle, acacia, cherry and birch become spruce and dark oak, and the concrete, cut copper, granite, mud brick and iron under them the town's own wool, spruce, cobble, brick and wood, so nothing arrives in a material the rest of Michel Delving does not have. The three bigger slab-canopy stalls come in with them - the flower stall, the candle stall and the brewer's stall - and their awning, a stepped run of slabs with the counter on its high side, falls to the piece's own +x, so each is turned to open on what it faces. **Seven stalls stand in the greens the market square opens onto** - four white-wool market stalls at its edges, the flower and candle stalls either side of the Cross, the brewer's on the south-east green - **five planters on the lanes' verges** - roses and peonies on the High west, tulips and daisies on the south lane, a petal bed with a barrel at the square's south-east corner - **four lamp posts** at the head of the market's north row, the square's south-west corner and the works lane's east end, and **three crop beds in the field the granary looks over**.

**The floor course** is the template course the piece's doors stand at - the air a hobbit walks through, with the floor block under it - and it is read back from the file: the trading hall's six, the mill's five, the Town Hole's nine, the granary's three, and one for the town hall, the Mathom House and the smial. The Town Hole has two levels and two courses, 4 and 9, and the table takes the upper. **The block the piece stands on is one course under that**, and that is the block y measures to: the piece is set down so it lands in the ground's own top course, which stands its floor's surface level with the lane's paving and its doors at hobbit height. So **y is the corner the piece is set at**, and **ground is the survey's middle of the row it opens onto** - its frontage, the row a lane paves; the market and the well, which are their own paving, take the middle of their own box, and a gate, walked through, the middle of its passage.

**23 of the 24 pieces with doors stand on a floor of their own**: every doorway has a block under its sill in the file. cottage reads 0 of 1.

### The tiling pieces

| piece | where | corner (x, z) | rot | floor | ground | y | tiles |
| --- | --- | --- | --- | --- | --- | --- | --- |
| hedge_wall | the bound's eight runs, in the three-crown cycle | first at -187, -160 | 0 / 90 | 0 | 95..107 | 95..107 | 27 |
| hedge_wall_2 | the bound's eight runs, in the three-crown cycle | first at -171, -155 | 0 / 90 | 0 | 95..107 | 95..107 | 27 |
| hedge_wall_3 | the bound's eight runs, in the three-crown cycle | first at -155, -150 | 0 / 90 | 0 | 95..107 | 95..107 | 26 |
| hedge_wall_5 | the 8 gate piers, the 4 corner blocks and the bays' steps | first at -11, -160 | 0 | 0 | 95..108 | 95..108 | 56 |
| road_5 | the Cross, north, the Cross, south, the High, east, the High, west | first at -184, -2 | 0 / 90 | 0 | 96..105 | 96..105 | 58 |
| road_4 | the burrow lane, the low lane, the north lane, the south lane, the works lane | first at -19, -61 | 0 / 90 | 0 | 98..105 | 98..105 | 56 |
| road_3 | the town hall close | first at -28, -58 | 0 / 90 | 0 | 102..103 | 102..103 | 4 |

Every tile of a run is placed from the one before it: 16 blocks further along the bound's side for the hedge, 10 along the lane for the road, in the rotation the run carries. A hedge tile's bay is how far its band is set back from the bound's line - the `HEDGE_RUNS` table is the ring, tile by tile - and the pier that turns one bay into the next stands in the five columns of the tile it precedes, at the outer of the two bands, so the ring never ends in mid air. The gate rows in the table above are four instances of one template, and every pier in the ring is the same `hedge_wall_5`: the eight at the gates, the four at the bound's corners, and the forty-four that turn the bays, each of them a line of `HEDGE_RUNS`. For a gate the frontage column counts the blocks of the row just outside its town side that a lane paves: a gate is walked through rather than fronted, and five of its twelve blocks are the lane - the Cross is five wide and the passage is four.

## What the checks found

- **No two solid plots overlap.** 320 boxes - 57 houses, 4 gates, 259 hedge tiles and piers - and no pair meets.
- **The ring closes and every plot is inside it**: a flood from the bound's edge round the hedge and the gates reaches no column of any house and not the middle of the site, and every gate's passage opens on a paved lane rather than beside one.
- **Every lane is 3 to 5 wide**, and each road tile is the width of the lane it fills.
- **The Town Hole is 55 by 60** and its west face is on the burrow lane for all sixty blocks.
- **Every declared front stands on paving**, every block of it, and no house stands on a lane or a yard.
- **The street and the greens are part of the plan**: every lamp stands on the verge outside its lane and not on the paving, every tree's box is inside the ring and off every lane and building, and no house, lamp or tree stands on the Town Hole's new slope.
- **92 doors were walked**: 33 open onto a lane or a yard, 54 are inside their own piece - a room door, or a courtyard door that a wall stops before the box's edge - and 5 are set in a wall, with no open cell on any side at their own course.
- **Every y comes from the survey, not from the pin**: 320 boxes and 118 road tiles read, the ground 95 to 108, and the houses and gates stand -7 to +2 of the pin's 103. The plots the ground pushed are in `docs/michel-delving-ground.md`.

**Three pieces with doors open to the site through an opening rather than a door, and the table says so rather than pretending otherwise:** burrow, byre, hole_b, hole_c, mill, town_hole, trading_hall. Their fronts stand on paving for every block, so the way in is there to be walked; a door where there is only an opening is a piece's job. The Town Hole's way in is the cut the plot exists to make - west, through its own band, to the burrow lane.

- cottage's doors stand on the site's own ground - not one has a block under its sill in the piece - so the course they stand at is the course the piece is laid into and its floor is the site's, not the file's.
- auction_house has no door block at all, so the table cannot say where its way in is.
- blockhouse has no door block at all, so the table cannot say where its way in is.
- chandler has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.
- hole_a has no door block at all, so the table cannot say where its way in is.

**What the pieces still owe the table:**

- burrow: 2 of its 2 doorways carry a facing that points into a block - (11, 6, 5) (file west, wall east), (14, 6, 19) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- town_hole: 5 of its 17 doorways have no open cell on any side at their own course ((27, 9, 11), (28, 9, 11), (37, 9, 28), (38, 9, 28), (38, 9, 33)), so the door stands inside the wall. That is the piece's own state and not the conversion's; opening one is a cut, not a facing.
- town_hole: 9 of its 17 doorways carry a facing that points into a block - (26, 9, 45) (file west, wall north), (26, 9, 46) (file west, wall south), (27, 9, 11) (file south, wall north), (28, 9, 11) (file south, wall north) and 5 more. The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- weaver: 1 of its 1 doorways carry a facing that points into a block - (14, 1, 5) (file south, wall north). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- cooper: 1 of its 3 doorways carry a facing that points into a block - (10, 10, 6) (file west, wall east). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- bakehouse: 1 of its 3 doorways carry a facing that points into a block - (8, 4, 7) (file east, wall west). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- dairy: 3 of its 5 doorways carry a facing that points into a block - (21, 2, 7) (file west, wall east), (23, 2, 14) (file north, wall south), (26, 5, 21) (file east, wall west). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- tearoom: 4 of its 9 doorways carry a facing that points into a block - (7, 5, 5) (file west, wall south), (16, 5, 5) (file east, wall south), (17, 5, 8) (file south, wall north), (17, 5, 11) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- smithy: 1 of its 1 doorways carry a facing that points into a block - (5, 1, 8) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- bakery: 1 of its 1 doorways carry a facing that points into a block - (4, 1, 8) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- house_a: 5 of its 5 doorways carry a facing that points into a block - (4, 1, 8) (file north, wall south), (4, 1, 8) (file north, wall south), (4, 1, 8) (file north, wall south), (4, 1, 8) (file north, wall south) and 1 more. The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- house_b: 4 of its 4 doorways carry a facing that points into a block - (5, 1, 8) (file north, wall south), (5, 1, 8) (file north, wall south), (5, 1, 8) (file north, wall south), (5, 1, 8) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- house_c: 4 of its 4 doorways carry a facing that points into a block - (4, 1, 8) (file north, wall south), (4, 1, 8) (file north, wall south), (4, 1, 8) (file north, wall south), (4, 1, 8) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- inn: 1 of its 1 doorways carry a facing that points into a block - (6, 1, 8) (file north, wall south). The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- hole_b: 7 of its 7 doorways carry a facing that points into a block - (7, 1, 11) (file north, wall south), (7, 1, 11) (file north, wall south), (7, 1, 11) (file north, wall south), (7, 1, 11) (file north, wall south) and 3 more. The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.
- hole_c: 6 of its 6 doorways carry a facing that points into a block - (7, 1, 11) (file north, wall south), (7, 1, 11) (file north, wall south), (7, 1, 11) (file north, wall south), (7, 1, 11) (file north, wall south) and 2 more. The wall rule walks them the other way; running `tools/doors.py` over the piece is the repair, and it is a piece's job rather than the site's.

**Not seen in a world:** the ground is read off the drawing by `tools/michel_survey.py` and not walked, and nothing is placed. No door has been walked through, no lane stood on, the mill's pond has not been cut into the ground the survey found under it, and no tile of the ring's new line has been laid - see `docs/michel-delving-ground.md`.
