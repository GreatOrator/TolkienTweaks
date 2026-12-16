# Gath Wor - the plan, and what already stands

Written 16 December 2026. `docs/carn-dum-region.md` §7 has the valley's ground, `docs/carn-dum-shelves.md` has the
12-piece card, and this file is the plan for the town on the ground the world generator makes now.

## What already stands

- **The shelf at 136.** Gath Wor is a pad: 4,490, -7,620, radius 155, top 136. Its 136 shelf runs x 4,343..4,644 by
  z -7,767..-7,465 with the gate at 4,515, -7,470, in the south.
- **The ring at 136.** `Contours.RINGS` holds `carndum-gath-wor-ring` (4,620, -7,660, level 136, inset 2, height 7,
  thickness 3, gate 4,515, -7,470, 7 wide, arched, steps, crown stairs, towers). On the current ground it traces
  **830 columns**, walked in full, no cut, with **10 towers**; the gate's opening is the gap at 4,515, -7,470. The
  ring's record still says 2,315 columns and 10 towers from its walk on 11 December 2026; the pad was cut to its pad
  and the bank was moved after that walk, and the trace reads the current ground.
- **The bank hill.** `ArdaMap.carnBank` raises x 4,444..4,548 by z -7,551..-7,522, crest 147 at 4,496, -7,540, with
  the flat at 136 round it. It is the hill the hold's face is cut into.
- **The bank moved 30 north on 16 December 2026.** It stood at z -7,521..-7,492 until then. There its foot lay close
  to the pad's south rim, the 136 rim round its foot joined the shelf's rim as one piece, and the ring the world lays
  walked round the bank as well as the shelf (1,046 columns, 12 towers, with a wall loop round the bank and a tower in
  the gate bay at 4,521, -7,489). Even a 2-block move north or a 5-block move east broke the join, and removing the
  bank did too, but the owner picked moving it 30 north: the hold keeps its hill. Now the 136 rim round the bank's foot
  is a loop of its own, the ring's trace keeps to the piece its point stands on, and the ring is the shelf's rim alone.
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
every 100 columns and beside the gate. **2,989 wall columns** result (rim, thickness and the 10 towers' 9 by 9
squares). The wall's line holds **63,675 blocks**: **61,415** at the shelf's own floor 136 and **2,260** on the bank
at 137..147.

- **The ring is a closed loop, not a circle.** Its rim wanders between x 4,344 and 4,644 and z -7,766 and -7,466. Its
  gate is the red mark at 4,515, -7,470. No wall loop stands round the bank.
- **The wall's top reads as a dotted line** because its crown is a stair course; the wall is continuous.
- **The pin 4,480, -7,560** is the blue ringed mark, on the flat 9 north of the bank's north foot. `Pins.SOURCE` still
  holds it at height 186 (the old drawn ground); the pad's cut puts its column at 136 now.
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
| `carn_hold_mouth` | 4,484..4,517 by -7,557..-7,528 | cut into the bank's north face, its gate to the town at 4,498..4,503 |
| `carn_dum_tower` | 4,572..4,594 by -7,540..-7,518 | the flat's south-east shoulder, east of the lane |
| `carn_dum_barracks` | 4,450..4,490 by -7,746..-7,715 | the flat's north end, west of the main street |
| `carn_dum_storehouse`, 2 | 4,428..4,443 and 4,447..4,462 by -7,630..-7,615 | north of the cross street, west end |
| `carn_dum_house`, 5 | 4,428, 4,450, 4,472 and 4,513, 4,535 by -7,592..-7,572 | one row south of the cross street: 3 west of the main street, 2 east |
| `carn_dum_farmhouse` | 4,513..4,532 by -7,634..-7,608 | east of the main street, facing the cross street |

**The hold mouth.** Its rock face is the north 3 rows (z -7,557..-7,555); the gate at x 4,498..4,503 opens onto the
flat at 136, and the yard runs south to -7,528, dug into the bank. Of its 1,020 cells, **801 stand on the bank**
(137..147) and 219 on the flat. It covers no wall column and no tower: the ring is the shelf's rim alone.

**The street is ground, not a piece.** 6 boxes, 5,853 cells:

- **The gate court:** 4,498..4,534 by -7,521..-7,480, the whole bay between the ring's gate and the bank's south
  foot, 37 wide and 42 deep.
- **The court's east arm:** 4,535..4,557 by -7,521..-7,513.
- **The lane up the bank's east side:** 4,548..4,557 by -7,557..-7,522.
- **The hold's forecourt:** 4,486..4,561 by -7,564..-7,558.
- **The main street:** 4,497..4,506 by -7,746..-7,564, from the forecourt to the barracks' north end.
- **The cross street:** 4,424..4,560 by -7,604..-7,595, between the house row and the storehouses and farmhouse.

**What is checked, and what it read.** Every box is held against the ring's wall, its towers and the generator's
ground before anything is written:

- **0 overlaps.** No cell of one box is a cell of another.
- **0 boxes inside the ring's two-block line.** The wall gate is the one piece that meets the wall; the other 11,
  the hold mouth included, stand two blocks clear of every wall and tower column.
- **Every one of the 10 flat pieces is wholly on the flat at 136 inside the ring:** 0 cells off the flat, 0 outside
  the ring.
- **The hold mouth** stands wholly inside the ring: 801 cells on the bank, 219 on the flat, no wall column, no tower,
  no cell below 136 and none above 147.
- **The wall gate covers the gate** 4,515, -7,470.
- **Street:** all 5,853 cells are flat 136, off the wall and off every piece.
- **Read back:** the PSD has 14 layers on a 1,499 by 1,689 canvas, every layer at the canvas's own corner, and the
  merged picture is the same to the pixel.

**The layered file.** `docs/images/carn-dum-gathwor-true-size.psd` (untracked): `00 the shelf, 3 pixels a block`,
`00 the street, ground only`, then one see-through layer a piece in build order - `01 carn_dum_wall_gate 4487,-7479`
through `12 carn_dum_farmhouse 4513,-7634`. `docs/images/carn-dum-gathwor-plan-overlay.png` is the boxes alone,
each named, for a look at the plan.

## What this plan answers, and what is left open

- **The gate bay is open now.** With the bank 30 north and the wall loop gone, the bay inside the ring's gate is flat
  and free, the gate court fills it, and the ring has the 10 towers of the shelf's rim (the towers that stood at
  4,479, -7,522 and 4,521, -7,489 are gone).
- **The hold mouth's face** stands 18 courses over the flat (top 154), and its yard needs the bank's 801 cells inside
  its box cut to the flat when it is laid; whether `Sites.lay` places a template's air must be checked when the table
  is written.
- **All 12 pieces are inside the ring.** The farmhouse stands on the flat, not outside the ring: the ground outside
  the ring is the crag.
- **The town stands in the middle and north of the flat,** from the hold's forecourt at -7,564 to the barracks at
  -7,746, with the gate court and the lane south of it.
- **Nothing is placed in a world.** No Java table exists for Gath Wor yet; the next step is the owner's edit of the
  PSD, then a table generator of the `carn_balchorth_java.py` kind.

**Not verified in a world:** nothing of this plan is laid. Chapter 2 was cleared again on 16 December 2026 after the
bank move (backup `run/carn-dum-region-backup-2026-12-16-2/`, 12 region files, 2 flag files; contour marks 0, site
records 15) for a fresh load.
