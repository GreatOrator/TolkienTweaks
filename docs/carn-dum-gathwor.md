# Gath Wor - the plan, and what already stands

Written 16 December 2026; the plan was drawn again the same day as the dense plan below. `docs/carn-dum-region.md` §7
has the valley's ground, `docs/carn-dum-shelves.md` has the 12-piece card, and this file is the plan for the town on
the ground the world generator makes now.

## What already stands

- **The shelf at 136.** Gath Wor is a pad: 4,490, -7,620, radius 155, top 136. Its 136 shelf runs x 4,343..4,644 by
  z -7,767..-7,465 with the gate at 4,515, -7,470, in the south.
- **The ring at 136.** `Contours.RINGS` holds `carndum-gath-wor-ring` (4,620, -7,660, level 136, inset 2, height 7,
  thickness 3, gate 4,515, -7,470, 7 wide, arched, steps, crown stairs, towers). On the current ground it traces
  **830 columns**, walked in full, no cut, with **10 towers**; the gate's opening is the gap at 4,515, -7,470. The
  ring's record still says 2,315 columns and 10 towers from its walk on 11 December 2026; the trace reads the
  current ground.
- **The bank hill.** `ArdaMap.carnBank` raises x 4,444..4,548 by z -7,551..-7,522, crest 147 at 4,496, -7,540, with
  the flat at 136 round it. It is the hill the hold's face is cut into. It moved 30 north on 16 December 2026 (it
  stood at z -7,521..-7,492): there its foot joined the shelf's rim and the ring walked a wall loop round the bank.
- **No town stands yet.** The flat inside the ring at 136 is empty.

## The shelf's own sheet, 16 December 2026

`docs/images/carn-dum-gathwor-shelf.png` comes from `tools/carn_gathwor_shelf.py`. It draws the ground the world
generator makes now (`ArdaMap.sample` through `SampleProbe map`), not a save's blocks: the pad at 136 is pale green,
137 to 147 is cream (the bank is the hill inside the ring), 148 and up is the grey crag. It is top-down, north up,
three pixels a block - the tiles' own scale - so a tile from `carn_dum_pieces.py --tiles 3` pasted at 100% lands on
the grid.

The window is x 4,260..4,720 by z -7,850..-7,400: **207,911 columns**, one block to the sample. The raster is made
before the tool runs:

    ./gradlew -I tools/sampleprobe.gradle ardaSample -PprobeArgs="map 4260 -7850 4720 -7400 1 build/gathwor-ground.bin" -x createMinecraftArtifacts
    python tools/carn_gathwor_shelf.py

The wall is drawn from `Contours`' own rules, not from a save's blocks. **2,989 wall columns** result (rim, thickness
3 and the 10 towers' 9 by 9 squares). The wall's line holds **63,675 blocks**: **61,415** at the shelf's own floor
136 and **2,260** on the bank at 137..147. The ring is a closed loop, not a circle; its rim wanders between x 4,344
and 4,644 and z -7,766 and -7,466. No wall loop stands round the bank. The pin 4,480, -7,560 is the blue ringed
mark, on the flat 9 north of the bank's north foot.

## The dense plan on the sheet, 16 December 2026

`docs/images/carn-dum-gathwor-plan.png` is the plan now: **166 pieces** on that sheet at three pixels a block - **55
buildings**, **44 road pieces**, **6 paved court pieces** and **61 decor** (later the same day 6 siege engines joined
the decor in the western siege park) - on 8,260 court cells. It replaces the 12-piece card drawing of the morning. The
layered file `docs/images/carn-dum-gathwor-true-size.psd` (untracked) holds the same in 167 layers, and
`docs/images/carn-dum-gathwor-plan-overlay.png` is the boxes alone, colour by kind. All three come from
`tools/carn_gathwor_plan.py`. The icons are `carn_dum_pieces.py --tiles 3` at 100%.

**Why it was drawn again.** The owner asked to rethink Gath Wor with what the three finished shelves use - Himbar,
Urugarth and Balchorth - so the shelf is filled in like them: rows of buildings along real road pieces, a hall,
barracks, towers, farm and barns, and the fittings the tables carry (spires, braziers, banner posts with banners,
bone piles, the well, a siege tower and a trebuchet). The card's 12 pieces are set aside for Gath Wor.

### The streets - 44 road pieces

38 `carn_road_straight` and 6 `carn_road_cross`, all on the flat at 136 inside the ring. The lanes are 10 wide; the
cross streets' straights are turned CLOCKWISE_90 (east-west). The crosses stand at the three N-S lanes: x 4,423
(W), x 4,497 (M) and x 4,587 (E).

| street | box | pieces |
| --- | --- | --- |
| cross street C1 | x 4,359..4,628 by z -7,620..-7,611 | 15 straights + 3 crosses |
| cross street C2 | x 4,391..4,612 by z -7,678..-7,669 | 12 straights + 3 crosses |
| side lane W | x 4,423..4,432 by z -7,668..-7,621 | 3 straights (NONE) |
| side lane E | x 4,587..4,596 by z -7,668..-7,621 | 3 straights (NONE) |
| main street M | x 4,497..4,506 by z -7,610..-7,595 | 1 straight (NONE) |
| main street M (north) | x 4,497..4,506 by z -7,710..-7,679 | 2 straights (NONE) |
| the bank's east lane | x 4,548..4,557 by z -7,557..-7,526 | 2 straights (NONE) |

### The paved courts - 6 pieces, 8,260 cells

Six flat paving templates written by `tools/carn_gathwor_paving.py` into
`src/main/resources/data/tolkienmobs/structure/carndum/`: each is one course of `cobbled_mountain_stone` with a
one-cell border of `smooth_mountain_stone`, the mod's own stone as the road tiles use. Their names start with
`carn_road_` (`carn_road_court_*`) so `Sites.lots` lays them as street pieces: deck at 137 over the flat 136, the
same deck the roads stand on, and decor standing on a court seats on that deck at 137. They were added on
16 December 2026 after the owner walked Gath Wor: the plan's yellow areas were bare ground, because the plan
painted them and the table left them out.

| court | template | box | size | cells |
| --- | --- | --- | --- | --- |
| the hold's forecourt | `carn_road_court_forecourt` | x 4,470..4,562 by z -7,585..-7,558 | 93 by 28 | 2,604 |
| the forecourt's neck | `carn_road_court_neck` | x 4,497..4,506 by z -7,594..-7,586 | 10 by 9 | 90 |
| the gate court | `carn_road_court_gate` | x 4,444..4,576 by z -7,521..-7,506 | 133 by 16 | 2,128 |
| the gate approach | `carn_road_court_approach` | x 4,498..4,534 by z -7,505..-7,480 | 37 by 26 | 962 |
| the bank lane's mouth | `carn_road_court_mouth` | x 4,548..4,557 by z -7,525..-7,522 | 10 by 4 | 40 |
| the north yard | `carn_road_court_yard` | x 4,445..4,560 by z -7,731..-7,711 | 116 by 21 | 2,436 |

The neck joins C1 to the forecourt; the lane's mouth joins the bank's east lane to the gate court; the gate approach
leads from the gate court to the wall gate.

### The buildings - 55, all at their own turn - none is turned

| piece | count | where |
| --- | --- | --- |
| `carn_dum_wall_gate` | 1 | 4,487, -7,479 on the ring's gate 4,515, -7,470, its passage south |
| `carn_hold_mouth` | 1 | 4,484, -7,557 in the bank's north face, its gate to the town |
| `carn_town_hall` | 1 | 4,461, -7,609, the west side of Row A at the end of the forecourt's axis |
| `carn_dum_barracks` | 2 | 4,419, -7,710 and 4,565, -7,710: Row D's west and east corners |
| `carn_dum_tower` | 2 | 4,418, -7,546 and 4,562, -7,546: flanking the bank's foot at the gate court |
| `carn_dum_house` | 9 | 4 in Row A, 2 in the forecourt flanks, 2 in Row D, 1 west of the west tower |
| `carn_town_house_a` | 9 | 4 in Row A, 2 in the flanks, 2 in Row B, 1 in Row D |
| `carn_town_house_b` | 8 | 3 in Row A, 2 in the flanks, 1 in Row B, 2 in Row D |
| `carn_house_timber_b` | 7 | 3 in Row B, 2 in Row C, 2 in Row E |
| `carn_house_timber_c` | 3 | 1 in Row B, 2 in Row C |
| `carn_house_timber_a` | 1 | Row C, 4,570, -7,649 |
| `carn_dum_storehouse` | 4 | 1 in Row C, 2 in Row E, 1 east of the bank lane at 4,586, -7,540 |
| `carn_town_hut` | 3 | 2 in the forecourt flanks, 1 east of the E lane at 4,616, -7,662 |
| `carn_dum_farmhouse_2` | 1 | Row B, 4,433, -7,623 |
| `carn_barn` | 1 | Row C, 4,507, -7,649 |
| `carn_village_farm` | 1 | 4,598, -7,652, east of the E lane (rows -7,652..-7,625) |
| `carn_dum_barn_2` | 1 | Row E, 4,487, -7,733 |

**The rows.** Each row faces a street or the forecourt; pieces stand 1 to 2 blocks apart for the most part:

- **Row A** (faces the forecourt, front at z -7,588; rows -7,609..-7,588): west of the hall 4,353 `town_house_a`,
  4,375 `house`, 4,396 `town_house_a`, 4,418 `house`, 4,439 `town_house_b`; the hall 4,461..4,495; east of M 4,508
  `town_house_a`, 4,530 `house`, 4,551 `town_house_a`, 4,573 `house`, 4,594 `town_house_b`, 4,611 `town_house_b`.
- **The forecourt flanks** (front at z -7,564; rows -7,584..-7,564): west 4,363 `house`, 4,384 `town_house_a`, 4,406
  `house`, 4,427 `town_house_b`, 4,444 `hut`; east 4,571 `town_house_a`, 4,593 `town_house_b`, 4,610 `hut`.
- **Row B** (faces C1, front at z -7,623; rows -7,642..-7,623): between W and M 4,433 `farmhouse_2`, 4,453
  `town_house_a`, 4,475 `timber_b`; between M and E 4,507 `town_house_a`, 4,529 `timber_b`, 4,551 `town_house_b`,
  4,568 `timber_c`; east of E 4,616 `timber_b`.
- **Row C** (faces C2, front at z -7,649; rows -7,666..-7,649): between W and M 4,434 `timber_b`, 4,456 `timber_c`,
  4,476 `storehouse`; between M and E 4,507 `barn`, 4,528 `timber_c`, 4,548 `timber_b`, 4,570 `timber_a`; east of E the
  farm at 4,598 and the hut at 4,616.
- **Row D** (faces C2 from the north, front at z -7,681; rows -7,701..-7,681; the barracks -7,710..-7,679): the west
  barracks 4,419; 4,462 `house`, 4,482 `town_house_b`; M; 4,507 `town_house_a`, 4,529 `house`, 4,550 `town_house_b`;
  the east barracks 4,565.
- **Row E** (the north row on the yard, front at z -7,733; rows -7,747..-7,733): 4,447 `timber_b`, 4,469
  `storehouse`, 4,487 `barn_2`, 4,515 `storehouse`, 4,533 `timber_b`.
- **The bank's sides:** the west tower 4,418, -7,546 and the house 4,397, -7,550 west of the bank; the east tower
  4,562, -7,546 and the storehouse 4,586, -7,540 east of the bank lane.

### The decor - 61

- **7 `carn_plaza_spire`:** forecourt 4,472,-7,572 and 4,554,-7,572; gate court 4,446,-7,519 and 4,570,-7,519;
  north yard 4,450,-7,717, 4,487,-7,725 and 4,511,-7,725.
- **22 `carn_brazier_post`:** forecourt 6 (4,490/4,512/4,474/4,528,-7,560 and 4,488/4,516,-7,584); gate court 4
  (4,450/4,478/4,544/4,566,-7,508); gate approach kerbs 4,502 and 4,530,-7,486; north yard 4 (4,462/4,516/4,534/4,484,
  -7,712); cross-street kerbs 4,435/4,452/4,551/4,583,-7,621 and 4,440/4,575,-7,668.
- **8 `carn_banner_post`, each with its `carn_banner`:** forecourt 4,486 and 4,511,-7,565; gate court 4,494 and
  4,525,-7,509; north yard 4,492 and 4,509,-7,714; back lane between Rows B and C 4,478 and 4,540,-7,648. Each
  banner stands on its post's centre cell.
- **7 `carn_bone_pile`:** forecourt 4,471 and 4,560,-7,560; gate court 4,548,-7,508; north yard 4,462,-7,726 and
  4,519,-7,714; back lane 4,458 and 4,520,-7,647.
- **`carn_town_well`** at 4,458, -7,520 in the gate court, **`carn_trebuchet`** at 4,470, -7,731 and
  **`carn_siege_tower`** at 4,540, -7,729 in the north yard.
- **The western siege park - 6 more siege engines:** the blank block west of the W lane between C1 and C2 (x
  4,360..4,416 by z -7,666..-7,621) now holds 3 `carn_trebuchet` at 4,360, -7,648 (NONE), 4,384, -7,644
  (CLOCKWISE_90, 21 wide by 11 deep) and 4,406, -7,664 (CLOCKWISE_180), and 3 `carn_siege_tower` at 4,373, -7,662
  (NONE), 4,383, -7,666 (CLOCKWISE_90, 19 wide by 9 deep) and 4,408, -7,639 (NONE). With the north yard's two that
  makes 4 trebuchets and 4 siege towers.

### What is checked, and what it read

- **0 overlaps.** No piece covers another piece's cells. A banner covers its own post's centre cell only.
- **0 pieces in the ring's two-block line** but the wall gate; every other piece, decor included, stands inside the
  ring.
- **Every building, road piece and decor piece stands on the flat at 136**, except the hold mouth: **801 cells on
  the bank** (137..147) and 219 on the flat, no wall column, no tower, none below 136 or above 147.
- **0 cells of a building or road piece on a paved court.** All 6 courts: every cell flat 136, off the wall, inside
  the ring. Decor may stand on the courts.
- **The wall gate covers the gate** 4,515, -7,470.
- **Ground:** buildings 21,440 cells (20,639 flat + 801 bank; the wall gate's 1,064 cells not counted), roads 6,680,
  decor 2,255 (1,049 before the siege park), courts 8,260. **Flat at 136 used: 37,502 of 61,415 = 61.1%**; 23,913
  flat cells stay open (courtyards, alleys and the gaps inside the pieces' frames). The old 12-piece plan held 12,825
  cells, 20% of the 63,675 inside the ring.
- **Read back:** the PSD has **167 layers** on a 1,499 by 1,689 canvas - `00 the shelf, 3 pixels a block`, then
  `001 carn_road_court_forecourt 4470,-7585` through `166 ...` - every layer at its own corner and size, and the
  merged picture is the same to the pixel.

### What this plan answers, and what is left open

- **Dense like the finished shelves.** 55 buildings on five rows, two forecourt flanks and the bank's sides; 44 road
  pieces on two cross streets and the lanes; 61 decor, including the western siege park of 3 trebuchets and 3 siege
  towers. The 10-wide lanes and the two cross streets carry the buildings that hold them; the forecourt, the gate
  court and the north yard are open paved courts; the western block between C1 and C2 is the siege park.
- **The hold mouth's face** stands 18 courses over the flat (top 154), and its yard cuts the bank's 801 cells.
  `Sites.lay` places a template's air too - `BlockIgnoreProcessor.STRUCTURE_AND_AIR` is added only for the Old
  Man Willow - so the hold mouth, seated at 136, cuts the bank's 801 cells and its yard is open. Not seen in a
  world yet.
- **All 55 buildings are inside the ring at their own turn.** The cross streets' 27 straights are turned
  CLOCKWISE_90; the other 11 straights are NONE; the 6 crosses are NONE. The siege engines are decor: of the six in
  the west park, two are turned CLOCKWISE_90 and one CLOCKWISE_180; the other three and the north yard's two are
  NONE.
- **The table is written and wired; the owner walked the town once, and the 6 courts were added after that walk.**
  See the table section below.

## The table, 16 December 2026

`tools/carn_gathwor_java.py` writes `CarnGathwor.LOTS` from the plan's own lists (`ROADS`, `COURTS`, `BUILDINGS`,
`DECOR`) and runs the plan's checks before it writes:

    python tools/carn_gathwor_java.py            # write CarnGathwor.java and say what it holds
    python tools/carn_gathwor_java.py --check    # say what it would write, write nothing

**166 lots.** 44 road pieces, 6 paved court pieces, 55 buildings, 61 decor, one `CarnUrugarth.Lot` line each: the
template, the west and north block of its box, and its turn. The table is in the plan's order - roads, courts,
buildings, decor - with the 8 `carn_banner` lots put before their `carn_banner_post` lots, as in
`CarnHimbar.LOTS`: a banner sits on its post's centre cell, and the post's own centre block and the banner its
template carries on top lie over it. The pass lays the streets by rank, so every crossing lies over the straight
runs it meets.

**How it stands.** `Sites.scenery` calls `lots(level, player, CarnGathwor.LOTS, true)` after Himbar's table -
the graded path Himbar uses. The road pieces deck at 137 over the flat's own course 136 (the tile's row 0 is its
deck); every other piece stands on the lowest ground under its footprint, 136 on the flat. The hold mouth's
footprint spans the bank (lowest ground 136), so it is seated at 136, its template's air cuts the bank's 801
cells and its face rises 18 courses to 154; the wall gate stands at 136 on the ring's gate. The pass ignores
`byHand`, as it does for Urugarth, Himbar and Balchorth. The 6 paved courts are pieces: their templates are
named `carn_road_court_*`, so the pass lays them as street pieces on the street's deck at 137 (after the road
pieces by rank, before the buildings and decor), and decor standing on a court then reads the paving course at
137 as its ground and seats at 137.

**Checks read (eighth pass):** 166 lots from the plan; no template missing; every plan box equals the template's
turned footprint (9 x 2 x 16 road straight, 10 x 2 x 10 crossing, 1 course x court box for the 6 courts,
34 x 19 x 30 hold mouth, 56 x 15 x 19 wall gate); plan check 0 faults; ground 21,440 building cells (20,639
flat, 801 bank), 6,680 road, 8,260 court cells, 2,255 decor; PSD read back 167 layers, merged picture the same;
`compileJava` BUILD SUCCESSFUL.

**Not verified in a world since the courts were added.** The owner walked Gath Wor in Chapter 2 and said the
layout looks good, but the plan's yellow areas - the 6 paved courts - had not generated: they were ground the
plan painted, not pieces. The 6 court templates were written and added to the table, and Chapter 2 was cleared
again on 16 December 2026 for a fresh load (backup `run/carn-dum-region-backup-2026-12-16-3/`, 31 region
files, 2 flag files; site records 184 -> 15 kept, 169 inside the box dropped; contour marks 0). The save was
cleared so the courts are laid before the decor that stands on them: on the existing save the decor on the
courts sat at 136 and the new paving at 137 would have cut through it. On the fresh load decor on a court
reads the paving at 137 and seats there.

**Closed, 16 December 2026.** The owner walked Gath Wor with the 6 paved courts laid and said it is way
better. Gath Wor is closed, and the 6 court tiles are listed in `docs/images/carn-dum-tiles/tiles.txt`.
