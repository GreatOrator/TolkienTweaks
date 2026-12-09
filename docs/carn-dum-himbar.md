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
| wall corner | 18 by 18 | 1 in the kit | the north-east corner, 4,577, -8,002 |
| the hall | 35 by 34 by 22 | 1 | band 2, 4,471, -7,969 |
| the well | 12 by 11 by 14 | 1 | band 2, 4,520, -7,960 |
| `carn_town_house_a` | 20 by 19 | 10 | the wider plots |
| `carn_town_house_b` | 15 by 20 | 8 | the narrow ones |
| `carn_town_hut` | 13 by 14 | 5 | the back corners of bands 1 and 4 |
| `carn_village_farm` | 16 by 28 | 2 | the two plots either side of the south gate |

**The wall is the one thing the kit cannot finish.** A 528-block perimeter is **29 runs and 4 corners**; the
kit holds one of each. So the plan is honest about it: the gate and the stretch of wall either side of it are
what can stand today, and the rest of the line wants 28 more runs and 3 more corners. The same holds for the
houses - 26 of them are 26 placements of four templates - so they cannot come from pins, which name one spot
each. They want a plot list, the way Bucklebury's ribbon plots and Michel Delving's plots are laid: a list of
rectangles, each with the piece and its turn, laid by one pass. That is the next piece of work, and it is what
"pin nothing yet" is for.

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
