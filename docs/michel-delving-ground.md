# The ground under Michel Delving

What the drawing puts under the town, read off the game's own map with no world: `ArdaMap.sample` at every block of the 384 by 320 site, one column to the sample, from `tools/sampleprobe.gradle`'s raster. Coordinates are blocks from the pin at -40, 104, -2740, x east and z south. The pin's own column stands at 103; the site is not one column, and that is what this survey is for.

The raster is written with `map -232 -2900 151 -2581 1 build/michel-survey.bin` - the bound moved by the pin - and read back by `tools/michel_survey.py`, whose `--write` also writes `tools/michel_grounds.json`. The plot table reads its y values from that file.

**This file is a snapshot and its plot columns are history.** It was taken against the plan of its day - 61
houses and gates, `town_hole` at -141, 10 - and the plan is 435 pieces at pass 13 now, so read the rows below as the
survey's own record rather than as the table. `docs/michel-delving-plots.md` is the current one. **What has not moved is
the ground:** the heights, the countries and the water below are the drawing's, and the town is still seated on them.

## The site

| | blocks |
| --- | --- |
| ground | 95 at the lowest, 108 at the highest, 102 at the middle, 101.5 on average |
| the bound's corners | 108 north-west, 106 north-east, 96 south-east, 98 south-west |
| fall across the site | 13 blocks |
| countries | ERIADOR 100% |
| the Shire's drawn cells | 8..11 by 19..21, whose northern edge is 2068 blocks south of the site's southern edge |
| water | no river, shore or sea in the bound; the drawn waterline is 25 |

**The town stands on a slope, not a plate**: 12 blocks from the north-west corner of the bound to the south-east one. The pin's 103 is one column of it, and that column happens to stand at the town's middle height - which is why it read plausibly and was wrong.

**The drawing reads the whole site as Eriador, not the Shire.** The Shire's own cells are 8 to 11 by 19 to 21, and their northern edge is at z -512 - 2068 blocks south of this site's southern edge. Hobbiton's pin at 866, -2917 falls in the same row of cells, so this is the drawing's own state and not a Michel Delving mistake; but the ground here answers with Eriador's biome, and a town that should be Shire ground needs the drawing moved, not the pin.

## What the ground did to the table

The plot table's y was the pin's ground, 103, less the piece's floor course. It is now the middle of the ground along the row the piece opens onto - its frontage, the row a lane paves - less the course of the block the piece stands on: that block is set into the ground's own top course, which stands the floor's surface level with the lane. The table's floor course is the course its doors stand at, one above that block, so y is the ground less the door course plus one. A piece with no front in the table (the market and the well, in paved yards) takes the middle of its own box, and a gate, which is walked through, the middle of its passage.

| piece | corner (x, z) | rot | floor | corners nw/ne/se/sw | box ground | frontage | ground | y | vs 103 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| market | -24, -18 | 0 | 0 | 102/102/103/102 | 102..103 | - | 103 | 103 | same |
| well | 27, -20 | 0 | 0 | 102/102/102/102 | 102..102 | - | 102 | 102 | -1 |
| auction_house | -68, 3 | 0 | 0 | 102/102/101/101 | 101..102 | 101..102 | 102 | 102 | -1 |
| town_hall | -67, -57 | 0 | 1 | 103/103/103/102 | 102..103 | 102..103 | 103 | 103 | same |
| mathom_house | 8, -57 | 0 | 1 | 102/102/102/102 | 102..103 | 102..102 | 102 | 102 | -1 |
| trading_hall | 60, -57 | 0 | 6 | 102/102/102/102 | 101..102 | 102..102 | 102 | 102 | -1 |
| blockhouse | 96, -117 | 0 | 0 | 104/104/102/102 | 102..104 | 102..102 | 102 | 102 | -1 |
| cottage | 8, 39 | 0 | 0 | 102/102/101/101 | 101..102 | 100..101 | 101 | 102 | -2 |
| smial | 40, 41 | 0 | 1 | 102/102/102/102 | 102..102 | 102..102 | 102 | 102 | -1 |
| burrow | 88, 25 | 0 | 6 | 101/101/100/101 | 100..101 | 100..101 | 100 | 95 | -3 |
| granary | 64, 42 | 0 | 3 | 102/101/101/101 | 101..102 | 101..101 | 101 | 99 | -2 |
| mill | 96, 61 | 0 | 5 | 101/100/99/100 | 99..101 | 100..101 | 100 | 96 | -3 |
| town_hole | -141, 10 | 0 | 9 | 104/102/100/101 | 100..104 | 101..105 | 103 | 95 | same |
| byre | 4, -102 | 0 | 13 | 103/103/102/102 | 102..103 | 102..102 | 102 | 102 | -1 |
| weaver | 58, -86 | 180 | 1 | 103/103/102/102 | 102..103 | 102..102 | 102 | 102 | -1 |
| cooper | 4, -127 | 90 | 10 | 104/104/103/103 | 103..104 | 103..103 | 103 | 94 | same |
| forge | 24, -124 | 180 | 7 | 104/104/103/103 | 103..104 | 103..103 | 103 | 97 | same |
| chandler | 44, -126 | 0 | 0 | 105/104/103/103 | 103..105 | - | 104 | 104 | +1 |
| bakehouse | 68, -122 | 0 | 1 | 104/104/103/103 | 103..104 | - | 103 | 103 | same |
| dairy | -120, -140 | 0 | 2 | 105/105/104/104 | 104..105 | - | 105 | 104 | +2 |
| tearoom | -60, 70 | 0 | 1 | 99/99/98/98 | 98..99 | - | 98 | 98 | -5 |
| smithy | 41, -11 | 0 | 1 | 102/102/102/102 | 102..102 | 102..102 | 102 | 102 | -1 |
| bakery | 55, -11 | 0 | 1 | 102/102/102/102 | 102..102 | 102..102 | 102 | 102 | -1 |
| house_a | 67, -11 | 0 | 1 | 102/102/102/102 | 101..102 | 102..102 | 102 | 102 | -1 |
| house_b | 79, -11 | 0 | 1 | 101/101/101/102 | 101..102 | 101..102 | 101 | 101 | -2 |
| house_c | 93, -11 | 0 | 1 | 102/101/101/102 | 101..102 | 101..102 | 102 | 102 | -1 |
| house_a | 105, -11 | 0 | 1 | 102/102/101/101 | 101..102 | 101..101 | 101 | 101 | -2 |
| house_b | 117, -11 | 0 | 1 | 101/101/101/101 | 101..101 | 101..101 | 101 | 101 | -2 |
| house_c | 131, -11 | 0 | 1 | 101/101/101/101 | 101..101 | 101..101 | 101 | 101 | -2 |
| inn | 30, 3 | 180 | 1 | 102/102/102/103 | 102..103 | 102..102 | 102 | 102 | -1 |
| house_a | 46, 3 | 180 | 1 | 102/102/102/102 | 102..103 | 102..102 | 102 | 102 | -1 |
| house_b | 58, 3 | 180 | 1 | 102/102/102/102 | 102..102 | 102..102 | 102 | 102 | -1 |
| house_c | 72, 3 | 180 | 1 | 102/101/101/101 | 101..102 | 101..102 | 101 | 101 | -2 |
| house_a | 84, 3 | 180 | 1 | 101/102/101/101 | 101..102 | 101..102 | 101 | 101 | -2 |
| house_b | 96, 3 | 180 | 1 | 102/101/101/101 | 101..102 | 101..102 | 101 | 101 | -2 |
| house_c | 110, 3 | 180 | 1 | 101/101/101/101 | 101..101 | 101..101 | 101 | 101 | -2 |
| house_a | 122, 3 | 180 | 1 | 101/101/101/101 | 101..101 | 101..101 | 101 | 101 | -2 |
| hole_a | -18, -134 | 270 | 1 | 104/104/104/103 | 103..104 | 104..104 | 104 | 103 | +1 |
| hole_b | -18, -116 | 270 | 1 | 103/104/103/104 | 103..104 | 103..104 | 103 | 103 | same |
| hole_c | -18, -98 | 270 | 1 | 103/103/102/103 | 102..103 | 102..103 | 103 | 103 | same |
| hole_a | -18, -80 | 270 | 1 | 103/103/102/103 | 102..103 | 102..103 | 103 | 102 | same |
| hole_b | -18, -57 | 270 | 1 | 103/102/103/103 | 102..103 | 102..103 | 103 | 103 | same |
| hole_a | -18, 26 | 270 | 1 | 102/103/102/101 | 101..103 | 102..103 | 102 | 101 | -1 |
| hole_b | -18, 61 | 270 | 1 | 100/101/99/99 | 99..101 | 99..101 | 100 | 100 | -3 |
| hole_c | -18, 79 | 270 | 1 | 99/99/99/98 | 98..99 | 99..99 | 99 | 99 | -4 |
| hole_a | -18, 97 | 270 | 1 | 98/99/98/97 | 97..99 | 98..99 | 98 | 97 | -5 |
| hole_b | -18, 115 | 270 | 1 | 97/97/97/96 | 96..98 | 97..97 | 97 | 97 | -6 |
| hole_c | -18, 133 | 270 | 1 | 96/97/96/96 | 96..97 | 96..97 | 96 | 96 | -7 |
| hole_a | 8, 84 | 0 | 1 | 99/100/99/99 | 99..100 | 98..99 | 99 | 98 | -4 |
| hole_b | 26, 84 | 0 | 1 | 100/100/99/99 | 99..100 | 99..99 | 99 | 99 | -4 |
| hole_c | 44, 84 | 0 | 1 | 100/100/99/99 | 99..100 | 99..99 | 99 | 99 | -4 |
| hole_a | 62, 84 | 0 | 1 | 100/101/100/99 | 99..101 | 99..100 | 99 | 98 | -4 |
| hole_b | 10, 104 | 180 | 1 | 98/98/98/97 | 97..99 | 98..99 | 99 | 99 | -4 |
| hole_c | 28, 104 | 180 | 1 | 99/99/98/98 | 98..99 | 99..99 | 99 | 99 | -4 |
| hole_a | 46, 104 | 180 | 1 | 98/99/98/98 | 98..99 | 98..99 | 99 | 98 | -4 |
| hole_b | 64, 104 | 180 | 1 | 99/99/99/98 | 98..99 | 99..99 | 99 | 99 | -4 |
| hole_c | 82, 104 | 180 | 1 | 99/99/98/98 | 98..99 | 99..99 | 99 | 99 | -4 |
| hedge_gate | -6, -160 | 0 | 0 | 105/106/105/105 | 105..106 | - | 105 | 105 | +2 |
| hedge_gate | -6, 153 | 180 | 0 | 96/96/96/95 | 95..96 | - | 96 | 96 | -7 |
| hedge_gate | -192, -6 | 270 | 0 | 104/105/104/104 | 104..105 | - | 104 | 104 | +1 |
| hedge_gate | 185, -6 | 90 | 0 | 99/99/98/98 | 98..99 | - | 98 | 98 | -5 |

**51 of the 61 houses and gates move**: 46 down and 5 up. market at -24, -18 and town_hall at -67, -57 and town_hole at -141, 10 and cooper at 4, -127 and forge at 24, -124 and bakehouse at 68, -122 and hole_b at -18, -116 and hole_c at -18, -98 and hole_a at -18, -80 and hole_b at -18, -57 stay on the pin's column. The three the ground pushes furthest are hole_c at -18, 133 by 7, hedge_gate at -6, 153 by 7, hole_b at -18, 115 by 6. The Town Hole keeps 103 because its frontage's middle is the pin's own height, but its box runs 100 to 104, so its hill's foot has four blocks of ground to deal with under it.

## The lanes

| lane | ground | ends (nw / se) | tiles | y | worst step |
| --- | --- | --- | --- | --- | --- |
| the High, west | 101..105, middle 103 | 104 and 102 | 16 | 102..105 | +1 |
| the High, east | 98..103, middle 101 | 103 and 98 | 16 | 99..102 | -1 |
| the Cross, north | 102..105, middle 103 | 105 and 102 | 13 | 102..105 | -1 |
| the Cross, south | 96..103, middle 99 | 103 and 96 | 13 | 96..102 | -1 |
| the north lane | 102..103, middle 102 | 103 and 102 | 14 | 102..103 | -1 |
| the south lane | 99..102, middle 101 | 100 and 100 | 15 | 100..102 | +1 |
| the town hall close | 102..103, middle 103 | 103 and 102 | 4 | 102..103 | -1 |
| the burrow lane | 101..105, middle 104 | 104 and 101 | 7 | 101..105 | -1 |
| the low lane | 98..100, middle 99 | 98 and 99 | 12 | 98..99 | +1 |
| the works lane | 103..104, middle 103 | 103 and 103 | 8 | 103..103 | +0 |

A lane's tiles are each set on their own ground, so a lane is a stair of ten-block treads rather than one flat run. The Cross loses 9 blocks between the north gate and the south, and no lane's worst step is more than 1.

## The hedge

| run | corner (x, z) | tiles | bays (in the order laid) | y | worst step |
| --- | --- | --- | --- | --- | --- |
| along x | -187, -160 | 11 | 0 5 10 10 15 15 10 5 0 0 0 | 105..107 | 1 |
| along x | 11, -160 | 11 | 0 0 0 5 10 10 5 5 10 5 0 | 105..106 | 1 |
| along x | -187, 155 | 11 | 0 5 5 10 15 10 5 5 5 0 0 | 95..98 | 1 |
| along x | 11, 155 | 11 | 0 0 5 10 5 5 10 10 5 0 0 | 96..98 | 1 |
| along z | -192, -155 | 9 | 0 5 10 15 10 5 5 0 0 | 105..107 | 1 |
| along z | -192, 11 | 9 | 0 0 5 10 10 5 5 0 0 | 98..103 | 1 |
| along z | 187, -155 | 9 | 0 5 10 10 15 10 5 0 0 | 99..105 | 1 |
| along z | 187, 11 | 9 | 0 5 5 10 10 5 5 0 0 | 97..98 | 1 |

The 56 piers are surveyed with the tiles: the eight gate piers, the four corner blocks and the steps between the bays, `hedge_wall_5` reading 95..108 across all of them, so the ring's own corners are 13 blocks apart in height. The ring is laid a piece at a time, each on its own ground, which is what the five-block depth of the tiles is for - and a bay's step is one piece per five blocks it turns.

## The mill's pond

| | blocks |
| --- | --- |
| the mill's y (standing block course 4, doors 5) | 96 |
| the pond's surface, template course 0 | 96 |
| ground over the pond | 99..100, middle 100 |
| cut to the water | 4 at the middle, 4 at the deepest column |
| the piece's plate below its floor | 497 columns, down to course 4 |
| drawn water under the pond | 25 |

**The pond does not meet the ground, and the piece says so itself.** Its water is the mill's lowest course, the yard round it is grass and dirt on courses 0 to 4, and the table sets the mill so the block under its floor (course 4) is the ground's own top course: the whole plate - 497 columns, the pond included - is under the site by up to four courses. Cutting the basin to the water is a 4-block hole over the pond's 104 columns; cutting the plate as well is a four-block cut at its deepest over the whole 29 by 28. The other reading is the piece's own ground: set course 0 on the site (y 100) and the yard and pond are on the ground, the mill's floor stands four over it, and its doors at course 5 are four steps up. That is a question for the mill's own piece, not the site; the survey's part is that the pond cannot be laid at y 96 without a cut.

The 20 water cells standing above the pond - template courses 1 to 10, at local x 15 - are the mill's own race, not the drawing: the drawn waterline under the pond is 25.

## The Town Hole's bank

| | blocks |
| --- | --- |
| the Town Hole's y (standing block course 8, doors 9) | 95 |
| its hill's crown, at -117, 38 | 143 |
| its west face's top | 101..123, against the lane's middle 103 |
| the west face against the ground under it | -1..21 |
| the lane under the face | 101..105, middle 103 |
| the box's edge | 226 columns: 202 over the ground by 33, 10 under it by 1 |
| the hill against the ground | 3003 columns over it, 38 under it |

**The bank is carried, not found.** The drawing under the 55 by 60 plot is 100 to 104, and the piece's hill rises to 143, 40 over the lane's middle. So the Town Hole stands as a mound with a lane cut into its west face, and what the ground does is take its foot: the west face's top runs -1 to 21 against the ground beneath it, so the lane covers its foot for part of the run and the bank shows 21 blocks at its highest. 202 of the box's edge columns stand over the ground by up to 33, and 10 are buried by up to 1: those are the seams the assembly has to dress.

## What the checks found

- **Every plot is on the survey's ground**: 317 solid instances and 118 road tiles, all inside the window, all dry land, and every y is its ground less its floor course.
- **The site is all dry land**: no river, shore or sea column anywhere in the bound, and the drawn waterline is 25 - the mill's pond is dug, not drawn.
- **Every plot's ground lies inside its own box's range**, give or take two, so no plot is set on a height its footprint does not reach.

**What the ground makes the assembly do:**

- town_hole's west frontage falls 4 blocks (101..105), so the lane along it is a graded run, not a flat one.

**Not seen in a world:** this is the drawing read off-game, through the same `ArdaMap` the generator starts from but with no warp and no dress, so it is the ground the site will stand on only as nearly as the drawing can say. No chunk of it has been generated, nothing has been placed, and no block of the town has been walked.
