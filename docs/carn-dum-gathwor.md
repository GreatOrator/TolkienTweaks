# Gath Wor - the plan, and what already stands

Written 16 December 2026. `docs/carn-dum-region.md` §7 has the valley's ground, `docs/carn-dum-shelves.md` has the
12-piece card, and this file is the plan for the town on the ground the world generator makes now.

## What already stands

- **The shelf at 136.** Gath Wor is a pad: 4,490, -7,620, radius 155, top 136. Its 136 shelf runs x 4,343..4,644 by
  z -7,767..-7,465 with the gate at 4,515, -7,470, in the south.
- **The ring at 136.** `Contours.RINGS` holds `carndum-gath-wor-ring` (4,620, -7,660, level 136, inset 2, height 7,
  thickness 3, gate 4,515, -7,470, 7 wide, arched, steps, crown stairs, towers). On the current ground it traces
  **1,046 columns**, walked in full, no cut, with **12 towers**; the gate's opening is the gap at 4,515, -7,470. The
  ring's record says 2,315 columns and 10 towers from its walk on 11 December 2026; the pad and the bank were reshaped
  after that walk, and the trace reads the current ground.
- **The bank hill.** `ArdaMap.carnBank` raises x 4,444..4,548 by z -7,521..-7,492, crest 147 at 4,496, -7,510, with
  the flat at 136 round it. It is the hill the hold's face is cut into.
- **The ring's wall walks round the bank too.** The 136 rim runs round the bank hill's foot as well as the shelf, and
  the bank's loop joins the ring's own line as one piece, so the ring the world lays is one closed wall: the ring
  round the shelf and a wall loop round the bank. Two of its towers stand there: 4,479, -7,522 on the loop's north
  side and 4,521, -7,489 on its south chord, in the bay inside the ring's gate.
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

The wall is drawn from `Contours`' own rules, not from a save's blocks: the shelf at 136 stepped in 2, its edge, the
piece of the rim the ring's point (4,620, -7,660) stands on, walked, thickened 3 into the shelf, gate 7 wide, a tower
every 100 columns and beside the gate. **3,707 wall columns** result (rim, thickness and the 12 towers' 9 by 9
squares). The wall's line holds **62,963 blocks**: **60,742** at the shelf's own floor 136 and **2,221** on the bank
at 137..147.

- **The ring is a closed loop, not a circle.** Its rim wanders between x 4,344 and 4,644 and z -7,766 and -7,466, and
  the wall runs round the bank loop at 4,438..4,560 by -7,524..-7,482. Its gate is the red mark at 4,515, -7,470.
- **The wall's top reads as a dotted line** because its crown is a stair course; the wall is continuous.
- **The pin 4,480, -7,560** is the blue ringed mark. `Pins.SOURCE` still holds it at height 186 (the old drawn
  ground); the pad's cut puts its column at 136 now.
- **The crag.** Outside the pad the ground climbs about two courses a block: 140 two blocks south of the gate, 142 at
  five, 144 at nine. There is no flat outside the ring for a card piece.

## The plan on the sheet, 16 December 2026

`docs/images/carn-dum-gathwor-plan.png` is the card's 12 pieces on that sheet, and
`docs/images/carn-dum-gathwor-true-size.psd` is the same plan in layers, so the owner can move any piece. Both come
from `tools/carn_gathwor_plan.py`. The ground is the sheet's own drawing with its names and captions left off. The
icons are `carn_dum_pieces.py --tiles 3` at 100%.

**The 12 pieces, in build order.** 10 on the flat inside the ring, the hold mouth cut into the bank, and the wall
gate on the ring's gate. All at their own turn - none is turned.

| piece | block | where it stands |
| --- | --- | --- |
| `carn_dum_wall_gate` | 4,487..4,542 by -7,479..-7,461 | on the ring's gate at 4,515, -7,470, its passage south |
| `carn_hold_mouth` | 4,484..4,517 by -7,527..-7,498 | cut into the bank's north face, its gate to the town at 4,498..4,503 |
| `carn_dum_tower` | 4,572..4,594 by -7,540..-7,518 | the flat's south-east shoulder, by the lane round the bank |
| `carn_dum_barracks` | 4,450..4,490 by -7,746..-7,715 | the flat's north end, west of the main street |
| `carn_dum_storehouse`, 2 | 4,428..4,443 and 4,447..4,462 by -7,593..-7,578 | north of the cross street, west end |
| `carn_dum_house`, 5 | 4,428, 4,450, 4,472 and 4,513, 4,535 by -7,560..-7,540 | one row south of the cross street: 3 west of the main street, 2 east |
| `carn_dum_farmhouse` | 4,513..4,532 by -7,600..-7,574 | east of the main street, facing the cross street |

**The hold mouth.** Its rock face is the north 3 rows (z -7,527..-7,525); the gate at x 4,498..4,503 opens onto the
flat at 136, and the yard runs south to -7,498, dug into the bank. Of its 1,020 cells, **801 stand on the bank**
(137..147) and 219 on the flat, and it covers **97 wall columns** of the bank loop's north side: the face replaces
the loop's north chord from x 4,484 to 4,517, and the loop's tower at 4,479, -7,522 (x 4,475..4,483) stands against
the face's west corner. The rest of the loop - its west and east sides and its south chord - stays.

**The street is ground, not a piece.** 9 boxes, 4,391 cells:

- **The gate court:** 4,498..4,534 by -7,482..-7,480, just inside the wall gate.
- **The lane round the bank's east side:** 5 ten-wide steps, 4,535..4,544 by -7,488..-7,482, 4,544..4,553 by
  -7,493..-7,488, 4,552..4,561 by -7,503..-7,493, 4,560..4,569 by -7,515..-7,503 and 4,560..4,569 by -7,534..-7,515.
- **The hold's forecourt:** 4,486..4,515 by -7,534..-7,528.
- **The main street:** 4,497..4,506 by -7,746..-7,534, from the forecourt to the barracks' north end.
- **The cross street:** 4,424..4,560 by -7,572..-7,563, between the house row and the storehouses and farmhouse.

**What is checked, and what it read.** Every box is held against the ring's wall, its towers and the generator's
ground before anything is written:

- **0 overlaps.** No cell of one box is a cell of another.
- **0 boxes inside the ring's two-block line.** The wall gate and the hold mouth are the two pieces that meet the
  wall: the gate stands on the gate, and the hold's face stands over the bank loop's north wall. The other 10 stand
  two blocks clear of every wall and tower column.
- **Every one of those 10 is wholly on the flat at 136 inside the ring:** 0 cells off the flat, 0 outside the ring.
- **The wall gate covers the gate** 4,515, -7,470. **The hold mouth covers no tower** and no cell below 136.
- **Street:** all 4,391 cells are flat 136, off the wall and off every piece.
- **Read back:** the PSD has 14 layers on a 1,499 by 1,661 canvas, every layer at the canvas's own corner, and the
  merged picture is the same to the pixel.

**The layered file.** `docs/images/carn-dum-gathwor-true-size.psd` (untracked): `00 the shelf, 3 pixels a block`,
`00 the street, ground only`, then one see-through layer a piece in build order - `01 carn_dum_wall_gate 4487,-7479`
through `12 carn_dum_farmhouse 4513,-7600`. `docs/images/carn-dum-gathwor-plan-overlay.png` is the boxes alone,
each named, for a look at the plan.

## What this plan answers, and what is left open

- **The gate bay is pinched.** The bank loop and its tower at 4,521, -7,489 leave the bay inside the ring's gate 41
  to 48 wide at z -7,482..-7,480 and the lane to the flat 16 to 25 wide; the west side of the bank loop has no way
  through (9 free columns at z -7,504, 6 at -7,502, none south of -7,501). The lane steps round the bank's east side.
  If the owner wants the bank's wall loop gone, so the wall is the ring alone, that is a `Contours` or ground change
  before the layout is locked.
- **The hold mouth's face** stands 18 courses over the flat (top 154) and its yard needs the bank's 137..147 columns
  inside its box cleared when it is laid; whether `Sites.lay` places a template's air must be checked when the table
  is written.
- **All 12 pieces are inside the ring.** The farmhouse stands on the flat, not outside the ring: the ground outside
  the ring is the crag.
- **The town stands in the middle and south of the flat,** from the cross street at -7,572 to the hold's forecourt
  at -7,534, with the barracks alone at the north end; the rest of the flat (60,742 blocks at 136) is open.
- **Nothing is placed in a world.** No Java table exists for Gath Wor yet; the next step is the owner's edit of the
  PSD, then a table generator of the `carn_balchorth_java.py` kind.

**Not verified in a world:** nothing of this plan is laid, and no chunk of Gath Wor has made its ground since the
15 December 2026 clear.
