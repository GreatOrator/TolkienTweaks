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

## The plan on the sheet, 14 December 2026

`docs/images/carn-dum-balchorth-plan.png` is the card's 22 pieces on that sheet, and
`docs/images/carn-dum-balchorth-true-size.psd` is the same plan in layers, so the owner can move any piece. Both come
from `tools/carn_balchorth_plan.py`. The ground is the sheet's own drawing with its names and its captions left off,
so no name stands under a piece. The icons are `carn_dum_pieces.py --tiles 3` at 100%: one block on one three-pixel
square, so every footprint is at its true size on the wall.

**The 22 pieces, in build order.** 16 inside the ring, the wall gate on the ring's gate, and 5 outside it.

| piece | block | where it stands |
| --- | --- | --- |
| `carn_dum_wall_gate` | 4,122..4,177 by -7,414..-7,396 | on the ring's gate at 4,150, -7,405, its passage south |
| `carn_hold_mouth` | 4,172..4,205 by -7,456..-7,427 | at the mound's south foot, its face to the gate |
| `carn_dum_tower`, 2 | 4,098..4,120 and 4,136..4,158 by -7,456..-7,434 | either side of the street, inside the gate |
| `carn_dum_barracks`, 2 | 4,038..4,078 and 4,082..4,122 by -7,600..-7,569 | the west part's north |
| `carn_dum_storehouse`, 3 | 4,058, 4,077 and 4,096 by -7,624..-7,609 | behind the barracks |
| `carn_dum_house`, 8 | 4,032, 4,054, 4,076 and 4,098 by -7,558..-7,536 and -7,527..-7,507 | two rows of four, west of the street |
| `carn_barrow`, 2 | 3,990..4,016 by -7,490..-7,466 and 4,300..4,326 by -7,510..-7,486 | outside the ring, west and east |
| `carn_wight_barrow` | 4,104..4,119 by -7,366..-7,351 | outside the ring, south of the gate |
| `carn_dum_farmhouse`, 2 | 4,040..4,059 by -7,392..-7,366 and 4,196..4,215 by -7,372..-7,346 | outside the ring, south-west and south-east |

**The street is ground, not a piece.** Four boxes, 10 wide: the gate court just inside the gate (4,124..4,168 by
-7,432..-7,418), the main street north along the mound's west foot (4,124..4,133 by -7,648..-7,432), the forecourt at
the mound's north foot (4,124..4,204 by -7,648..-7,623) and the cross street between the two house rows (4,030..4,123
by -7,537..-7,528).

**What is checked, and what it read.** Every box is held against the save's own wall, the enclosed flat and the mound
before anything is written:

- **0 overlaps.** No cell of one box is a cell of another.
- **0 boxes inside the ring's two-block line.** The wall gate is the one piece that meets the ring, because it stands
  on the gate. The other 16 inside are on the enclosed flat, which is the wall grown five blocks so the gate shuts,
  so each of them stands four blocks or more from the wall's stone by the wider count - two more than the line asks.
- **0 boxes on the mound.** No box meets x 4,150..4,241 by z -7,622..-7,457.
- **Every inner box on the flat and every outer box outside it.** A box that straddles the ring's line is a fault;
  none does.
- **The wall gate covers the gate.** 4,150, -7,405 is one of its cells.

**The layered file.** 24 layers on the sheet's own canvas, 1,289 by 1,498: `00 the shelf, 3 pixels a block`, `00 the
street, ground only`, then one see-through layer a piece, named in build order - `01 carn_dum_wall_gate 4122,-7414`
through `22 carn_dum_farmhouse 4196,-7372`. The tool reads the file back: 24 layers, every one at the canvas's own
corner, and the merged picture the same to the pixel. `docs/images/carn-dum-balchorth-plan-overlay.png` is the boxes
alone, see-through and each named, for the checks at a glance.

**What the plan answers, and what it leaves open.** The hold mouth stays, at the mound's south foot, 21 blocks from
the wall, so the ring's gate is still the way in and the hold's gate is its own. The eight houses stand in two rows
of four with a cross street. The barracks stand in the west part's north, and not in the bay the ring leaves at its
east, because that bay is 40 wide at its widest and a barracks is 41. The road ends inside the ring, at the forecourt
under the mound's north face; the straight run the first plan had, from the gate to 4,179, -7,604, is inside the
mound now, so the climb is the mound's own west fall, 140 to 144 over the 20 columns from x 4,152, beside the street,
and then the flights at the west end of every front.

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
| `carn_dum_wall_gate` | 56 by 19 | 1 | on the ring's gate at 4,150, -7,405, its passage south |
| `carn_hold_mouth` | 34 by 30 | 1 | at the mound's south foot, its face to the gate |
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

- **10 wide, ground only, from the ring's gate at 4,150, -7,405 up the mound's west foot to the forecourt at its
  north foot,** with the gate court at the gate and a cross street between the two house rows. The first plan ran it
  straight north to 4,179, -7,604, but the mound's platforms stand over that line: the forecourt is at their north
  face, and the climb is the mound's west fall.
- **The same tile as Himbar's:** two courses, row 0 the deck and row 1 the kerb, on one course for the whole run.
  The grade reads the flat, so the deck rests on it and the kerbs stand a course over.
- **Laid by the same pass.** `Sites.lots` with the grade flag set, so `regrade` lifts or strips a road that is off
  the course and relays it, and the crossings go down after the straights. Himbar's fixes are the flat's fixes.

## The order of work

1. **A plan sheet from the save's own ground.** Done, 14 December 2026:
   `docs/images/carn-dum-balchorth-shelf.png` from `tools/carn_balchorth_shelf.py`, and the card's 22 boxes on it in
   `docs/images/carn-dum-balchorth-plan.png` from `tools/carn_balchorth_plan.py`, checked for overlaps, for the
   two-block line off the wall and for the mound.
2. **His layered file.** Done: `docs/images/carn-dum-balchorth-true-size.psd`, one see-through layer a piece, named
   in build order, on the sheet's own canvas. Nothing is built from it until he says the layout is his.
3. **The table.** `CarnBalchorth.LOTS` written from the finished file by a tool of the `carn_himbar_java.py` kind,
   then `Sites.scenery` calls `Sites.lots` with it and the grade flag set.
4. **The walk.** The flat's ground is generated and not seen, so the first look is at the gate: the street on the
   flat, the hold mouth, the barracks clear of the ring, and the stair's four flights.

## Open asks for the owner

The plan draws an answer to each of these; his word is still wanted on all four.

- **The barracks.** The west part's north, north of the houses. The bay the ring leaves at its east is 40 wide at its
  widest and a barracks is 41, so a barracks will not stand there unturned.
- **The road.** It ends inside the ring, at the forecourt under the mound's north face. Nothing is drawn outside the
  wall.
- **The hold mouth.** Kept, at the mound's south foot, its face to the gate and 21 blocks from the wall, so the
  ring's gate stays the way in and the hold's gate is its own.
- **The eight houses.** Two rows of four with a cross street between them.

## What this plan does not do

- It cuts no ground. The flat is 140 and the terraces are the shelf's own; no cut is asked for until a row is
  walked.
- It moves nothing of the ring, the terraces or the pin. `Pins.LINES` and the hand-lay box are as they are.
- It writes down no height for a piece. A building stands on its own ground and the street stands on the course
  the flat's columns share, as at Himbar.

**Not verified:** no piece of this plan is laid, and no chunk has made its ground.

## Done, 15 December 2026 (night)

`tools/carn_balchorth_java.py` wrote `CarnBalchorth.LOTS` from the finished file: 205 lots. The mound's walls,
stairs and streets carry fixed courses from the plan's rule (ring walls base L-6, terrace stairs base L-7, road deck
L, wall-top stairs base lower L+2, forecourt slabs 140); every other lot stands on its ground. `Sites.balchorth`
lays them, `Sites.scenery` no longer calls `terraces()`, and `ArdaMap.carnMound`'s steps run x 4158..4224 for the
new ring (east foot still 4241). Chapter 2 was cleared for a fresh load: the 33 files of r.7..r.9 by -17..-14, all
5 contour marks and the 279 site records inside that box; backup in `run/carn-dum-region-backup-2026-12-15/`.
**Not verified in a world.**

## Fixed after the owner's look in a world, 16 December 2026

- **Stair doors.** s02 and s03 stand back where the wall circuit puts them (4218 and 4158), w35 is back at 4200 and
  the two wall copies across the doors are removed from the layered file.
- **The flat street.** The painted street (`Layer 2 copy 3/4`) is laid as 30 road pieces: the east lane down from the
  forecourt, the jog west, the west lane past the houses, two west cross streets with a T at each, the jog east and
  the gate lane.
- **Seats.** Bone piles one course over their ground; the well one course down (base 143); the hold mouth one course
  up (base 169).
- **The mound's west flank (the owner picked option 1).** `ArdaMap.carnMound` no longer rises west of x 4158, so the
  street's east lane and the forecourt slab stand on the flat at 140. `Sites.balchorth` passes the lowest ground under
  each fixed lot to `lay` as `groundAt`, so the west ring wall at x 4155..4157 is underpinned down to 140.
**Not verified in a world.**

## Picking this up later (state after 16 December 2026)

**Where it stands.** `CarnBalchorth.LOTS` has 233 lots, written from the layered file by
`CarnBalchorth.java`. `Sites.balchorth` lays them; `Sites.scenery` calls it after the other tables and no
longer calls the retired `terraces()`. `ArdaMap.carnMound` has no west fall since 16 December 2026: the mound's box
is x 4158..4241 and its terraces rise straight from the pad; `Sites.balchorth` underpins every fixed lot down to the
lowest ground under its footprint. Chapter 2 is cleared for a fresh load (regions removed on 15 December 2026,
backup `run/carn-dum-region-backup-2026-12-15-2/`; the clear run again on 16 December 2026 found no region files
left and made the flag-only backup `run/carn-dum-region-backup-2026-12-16/`). **The owner looked at the town in a world on
16 December 2026 and called it good: imlad Balchorth is locked in.** Its auto-generation was already in place:
`Sites.tick` -> `Sites.scenery` -> `Sites.balchorth` runs for any world. Commits on `main`, not pushed:
`3c102737`, then `fa697162` (the west-flank change).

**Commands** (from `TolkienTweaks/`, Python `../.venv-audio/Scripts/python.exe`):
- `python tools/carn_balchorth_java.py` rewrites `CarnBalchorth.java` from the PSD and runs its checks (233 lots,
  `STREET_PIECES` against the paint). `--check` writes nothing.
- `./gradlew compileJava -x createMinecraftArtifacts --console=plain` compiles.
- `python .build/clear_carn_dum.py` clears the 12 regions of r.7..r.9 by -17..-14 (region, entities, poi) and resets
  `contour_marks.dat` and `sites.dat`; it refuses while the game holds `session.lock`, backs up first to
  `run/carn-dum-region-backup-<date>/` (then `-2`, `-3`... on the same day) and reads both flags back.
- The helpers in `.build/` stay untracked: `clear_carn_dum.py`, `fix_balchorth_psd_doors.py`,
  `patch_balchorth_lift.py`, `update_docs_balchorth2.py`, `update_docs_balchorth3.py`, and the PSD backups
  `.build/backup-2026-12-15-1944-psd-doors/` (the file before the door fix, 196 layers) and
  `.build/backup-2026-12-15-1751-psd/` (before the snap).

**Clear the save after any table change.** `sites.dat` keeps a record per laid lot keyed
`lot:<structure>:<west>,<north>:<turn>`; a recorded lot is skipped, so a changed base or lift will not apply, and the
blocks of a moved or removed lot (the old stairs, the two wall copies, the old bone piles) stay in the chunks. Clear
and reload. After the clear `contour_marks.dat` holds 0 lines and `sites.dat` 15 records (the ones outside the box).

**The layered file.** `docs/images/carn-dum-balchorth-true-size.psd` is untracked and holds 194 layers. On 16
December 2026 `.build/fix_balchorth_psd_doors.py` moved s02 to 4218,-7574, s03 to 4158,-7547 and w35 to 4200,-7568,
and removed the layers `w35 carn_terrace_wall 4200,-7568 copy` and `w36 carn_terrace_wall 4165,-7541 copy`. For
psd-tools: `layer.offset` moves the layer but not its mask; the masks are all white and the tool shifts
`layer.mask._data.left/top/right/bottom` by the same delta, or `layer.composite()` loses the moved columns.

**Stair doors on the mound.** Front z -7568..-7566: walls at 4158, 4172, 4186, 4200 (4200..4217) and stair s02 at
4218..4224 (east jamb is the ring wall 4225..4227). Front z -7541..-7539: walls at 4165, 4179, 4193, 4207 and stair
s03 at 4158..4164 (west jamb is the ring wall 4155..4157). Each stair is 7 x 9, base L-7 (s02 149, s03 155), flush
with its wall face.

**The flat street.** `STREET_PIECES` in `tools/carn_balchorth_java.py`: 30 pieces (24 `carn_road_straight`, 4
`carn_road_corner`, 2 `carn_road_t`) at deck 140, sorted by rank before the forecourt slabs. Lanes: east lane
x 4143..4152 z -7614..-7557 (3 straights and a corner); jog z -7566..-7557 x 4119..4152 (1 straight and 2 corners);
west lane x 4119..4128 z -7566..-7425 (8 straights); cross streets z -7537..-7528 and -7484..-7475 x 4033..4128
(5 straights each and a T at 4113, stub 4113..4118); jog z -7434..-7425 x 4119..4154; gate lane x 4145..4154
z -7434..-7409. Template turns (top-down, north up): corner NONE joins north and west, CLOCKWISE_90 north and east,
CLOCKWISE_180 south and east, COUNTERCLOCKWISE_90 south and west; T NONE is the north-south run with a 6-block stub
east and CLOCKWISE_180 the same with the stub west; straight NONE is north-south (10 x 16) and CLOCKWISE_90
east-west. The 5 flat `carn_road_arch_point` lots stand over the west lane (rank 5, after the straights);
`carn_gate_green` lies over the street's south end; the forecourt slab at 4143,-7628 overlaps the first straight by
2 rows and lays after it. The paint is drawn dark edge, empty block, 6 fill, empty block, dark edge, and sits 1 px
off the block grid on some strips (369 fringe blocks, 109 empty gap blocks inside the pieces); the generator checks
the pieces against it.

**The three seats.** `CarnBalchorth.Lot` is `(structure, west, north, turn, base, lift)` with 4- and 5-arg
constructors. `Sites.balchorth` takes `base` (written or the `groundSpan` low), adds `lot.lift()` and calls `lay` with
`groundAt = base` for a ground lot (no underpin), and `groundAt = span[0]` (the lowest ground under the footprint)
for a fixed lot, so any gap under a fixed lot is filled down to the ground. Values: the 8 `carn_bone_pile` lots `GROUND, 1` (the
pile's own blocks are template y=0); `carn_town_well` at 4211,-7613 base 143 (terrace 144 less 1; its grass floor is
template y=1); `carn_hold_mouth` at 4175,-7507 base 169 (top terrace 168 plus 1; its cobble floor is template y=0).

**The mound's west flank (decided 16 December 2026: option 1, done).** The old west fall ran x 4138..4157 over 20
blocks and buried the street's east lane (x 4143..4152, z -7614..-7557), the east end of the jog (x 4138..4152,
z -7566..-7557) and the south 7 rows of the forecourt slab at 4143,-7628 (z -7619..-7613), 1 to 8 courses over
their deck 140. The owner picked the first idea on 16 December 2026:
- `ArdaMap.carnMound`: `CARN_MOUND_WEST` is now `CARN_MOUND_STEP_WEST` (4158) and the fall runs on the east only
  (`out = blockX - CARN_MOUND_STEP_EAST`). The terraces still run x 4158..4224, the east foot is 4241 and the back
  still falls from `CARN_MOUND_SOUTH` -7457 over 20 rows. Rows z -7622..-7619 stay at the flat 140.
- `Sites.balchorth`: every fixed lot now measures `groundSpan` and passes the lowest ground as `groundAt` to `lay`,
  so `lay` fills under the lot down to that ground (`underpin`/`fillColumn`, each column in the ground's own block,
  up to `UNDERPIN_MAX` 24). The west ring wall at x 4155..4157 (bases 144, 150, 156, 162 over the pad at 140) is
  filled down to the pad; fixed lots whose base is at or below their ground keep zero fill; ground lots pass
  `groundAt = base` as before. The terrain cliff at x 4158 (top at 144, 150, 156, 162) is hidden by the wall.
- The other ideas were kept as history only: shorten the west fall to about 5 blocks (foot about 4153), reroute the
  lane west of 4138 (collides with the storehouses x 4127..4142 and the timber row 4129..4148), or run the lane on
  the slope (not recommended).

**Still open from earlier.** 3 `carn_dum_storehouse` and 1 `carn_barrow` are mirrored in the PSD and laid at
`Rotation.NONE`; the 2 wight barrows on the top terrace (4209,-7493, 4158,-7493) are laid as drawn; the old card's
siege-tower row, trebuchet row, 5 street arches, timber row, `gate_green` and hold mouth (moved to the top terrace)
are in the table because they are in the PSD. **Not seen in a world since the fixes.**
