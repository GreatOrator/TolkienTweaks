**Carn Dum second barracks: its 21 decorative sponges are hay, not morgul lanterns, 17 December 2026.**
`carn_dum_barracks_2.nbt` now carries 21 `minecraft:hay_block` cells (`axis=y`) where the palette held
`tolkienmobs:morgul_lantern`; the workshop had no morgul lanterns. `tools/carn_dum_new_builds.py` maps
`minecraft:sponge` to hay and keeps `minecraft:hay_block` vanilla. Readback: 36 by 26 by 42, 7,074 cells,
21 hay and 0 morgul lanterns, every other cell unchanged; backup
`.build/backup-2026-12-17-1640-barracks-hay/`. Docs updated (`docs/carn-dum-region.md`). Nothing placed
in a world.

**Floating glowstone cut from every structure template, 17 December 2026.** New `tools/floating_glowstone.py`
scanned all 1,458 templates in `src/main/resources/data/tolkienmobs/structure` and
`src/generated/resources/data/tolkienmobs/structure`; 149 carry glowstone (2,872 cells). It removes a glowstone
only when its face-connected glowstone group touches no other block on any face, edge or corner, so lamps,
ceiling fixtures, roof lights and base-corner glowstone stay. Five lone corner markers were cut: `carndum/carn_town_hall`
and `orcs/orc_hall` at (34,33,0), `carndum/carn_town_house_b` and `orcs/orc_hall_2` at (14,13,0), and
`orcs/orc_butcher` at (22,19,0). Each file was backed up in `.build/backup-2026-12-17-1637-floating-glowstone/`
and read back unchanged except the one removed cell; a rescan finds 0 floating. Docs updated (`docs/arda-pins.md`).
No Java changed; nothing placed in a world.

**Carn Dum second barracks and workshop re-paletted; icons cut for the PSDs, 17 December 2026.** Two new
vanilla schematics from the owner were swapped in place by new `tools/carn_dum_new_builds.py`:
`carn_dum_barracks_2.nbt` (36 by 26 by 42, 7,116 -> 7,074 cells, 53 kinds: 33 mod, 4,071 cells and 20
vanilla, 3,003 cells; 4,097 cells changed; 21 sponges now hay blocks; 2 gold corner markers and
40 cells stripped - 17 grass, 13 signs, 7 levers, 2 plants, 1 flower), and `carn_dum_workshop.nbt` (clean
name for `carn_dum_workshop-bloxelizer.nbt`; 29 by 24 by 22, 2,221 -> 2,210 cells, 27 kinds: 15 mod, 2,062
cells and 12 vanilla, 148 cells; 2,062 cells changed; 2 sponge corner markers and 9 cells stripped - 4
redstone dust, 4 signs, 1 note block). New swaps cover sandstone, mycelium, birch logs, iron blocks, nether
brick fences, obsidian, lapis ore, diamond ore, diamond blocks, brown mushroom blocks, oak leaves,
redstone lamps, dispensers and redstone wall torches. Both read back cell for cell; backup
`.build/backup-2026-12-17-1626-carndum-new-builds/`. New tiles at 3 pixels a block:
`docs/images/carn-dum-tiles/carn_dum_barracks_2.png` (108 x 126) and `carn_dum_workshop.png` (87 x 66),
with `tiles.txt` lines; `carn_dum_pieces.py` gains `--only` so the custom `carn_road_*_iron.png` tiles are
untouched. Docs updated (`docs/carn-dum-region.md`). Nothing placed in a world; not seen in a PSD.

**Carn Dum castle town on the shelf PSD; sunken town square noted, 17 December 2026.** The owner laid the town
round the gate on `docs/images/carn-dum-castle-shelf.psd` (untracked): 98 layers, the shelf plus 97 pieces (all
tiles from `carn-dum-tiles`, matched in four turns) - the walled square (2 court approach, 4 terrace corners,
6 terrace walls, 4 terrace stairs, well, 4 spires, 8 single braziers), the iron road ring and approach (23
straights, 8 corners, 3 T's), 15 arch points, 4 banner posts, 10 spires, 4 wall towers, 2 dum towers, 1 wall
gate, 2 wall runs. New `tools/carn_castle_town.py` adds one hideable note layer over the whole square between
the roads, x 4,213..4,252 by z -7,907..-7,872 (40 x 36 = 1,440 cells): it drops 6 and clears ground, shelf 152
-> floor 146, so the terrace wall top block 154 is 1 over the iron road kerb 153 (walls/corners base 146,
L-6; terrace stairs base 145, L-7; roads stay at 152). Checks: 0 faults; 1,440 cells covered and 152 border
cells all road; PSD read back 99 layers, every owner layer pixel for pixel, merged picture the same; backup
`.build/backup-2026-12-17-0607-psd-sunken-note/`. The owner's 97 piece layers are renamed to
`<template> <west>,<north>` (with `r90`/`r180`/`r270` when turned); all 99 layer names are distinct. The 8
single court marks are named `carn_brazier_post` (braziers, per the owner). New `docs/images/carn-dum-castle-town-plan.png` (owner's layout + note + caption band). 71 of 97 layers sit 1-2 px off the grid (snapped
for checks). **Owner's answers, 17 December 2026:** the chain fence is the top block, so drop 6 stands; the 8
single court marks are braziers; the 15 arch points and the gate wall pieces are part of the town to lay as
drawn. No layout question is open. Nothing is cut, no `CarnCastle` table, no Java changed, nothing seen in a
world. Full record: `docs/carn-dum-look.md`, section "The owner's town square on the castle shelf, 17 December 2026".

**Castle shelf sheet drawn, 17 December 2026.** New `tools/carn_castle_shelf.py` writes
`docs/images/carn-dum-castle-shelf.png` (1,619 x 2,049 pixels): the castle shelf at 3 pixels a block, north up -
the 152 shelf (x 4,151..4,506 by z -8,208..-7,814, 79,417 cells), the rim stair and terraces below it, the
split mountain's two 30-thick fins and 50 x 110 slot (floor 152), the curtain `Contours.LINES`
"carndum-curtain" traced on the 152 rim (1,113 stops, 3 thick, 7 high, inset 2, gate 7 wide at 4,319, -7,819,
15 towers: both ends, every 100 stops and 18 either side of the gate), and the existing `carn_dum_castle` tile
at its pin 4,264, -8,032 (145 x 169). The bridge is left out: the owner says it has not been generating.
Ground from `carn_shelf_sheet.ground` (the mod's own rules, no save); window x 4,080..4,580 by z -8,270..-7,700
(501 x 571 blocks); 0 faults; nothing placed in a world. The plan sheet block below is still open for the
owner's review; no pieces are cut yet.

**Pick up here, 17 December 2026: the Carn Dum castle plan sheet is drawn, for review in a PSD before
anything is cut.** New `tools/carn_castle_plan.py` draws the slot floor 152 (x 4,311..4,360 by z
-8,110..-8,001, 50 x 110), the two fins, the gate front and its fan, the bridge and the town at true size -
3 pixels a block, north up - from `carn_shelf_sheet.ground` (the mod's own rules, no save). It writes
`docs/images/carn-dum-castle-plan.png`, `docs/images/carn-dum-castle-plan-overlay.png` and untracked
`docs/images/carn-dum-castle-true-size.psd`: **28 layers** - the ground, one see-through tile or box per
piece, then `ZZZ labels - names and sizes` (hide it for the clean plan). **26 pieces**: 8 new boxes and 18
existing tiles. Existing: `carn_dum_castle` 145 x 169 at 4,264, -8,032 (base 152, crown 264), `carn_dum_bridge`
50 x 16 at 4,311, -8,063 (deck 272), `carn_road_arch_point_iron` 12 x 2 at 4,313, -7,814 and 5
`carn_road_straight_iron` 6 x 16 at 4,316, z -7,812..-7,733 up the fan, 2 banner posts with banners before the
hall and 6 braziers (10 decor tiles). New boxes (warm; optional ones dashed): `carn_road_court_throne` 44 x 74
at 4,314, -8,108 - the town pin is z -8,032, so the open slot behind its back wall is **78 deep, not 110**;
the first 84-deep sketch did not fit and 74 does with 2 clear at each end - `carn_throne_hall` 33 x 25 x 40 at
4,319, -8,105; `carn_castle_gate` 25 x 9 x 28 at 4,307, -7,823 over the curtain gate 4,319, -7,819 (7 wide;
151 cells on 152, 74 on 150); `carn_bridge_gate` 4 x 16 x 13 at each bridge end (x 4,311..4,314 and
4,357..4,360, z -8,063..-8,048); `carn_fin_crown` 15 x 15 x 35 on each fin summit (east 4,368, -8,063; west
twin optional 4,288, -8,063); optional `carn_fin_stair` 7 x 9 at 4,361, -8,060 between the east bridge gate and
the east crown. Checks: 0 faults (no overlap but the hall and decor on the court and the bridge and its gates
over it; court and hall on slot floor 152; gate covers the curtain gate; road inside the fan; bridge gates on
the bridge ends; crowns cover the 4 summit cells of each fin - rock 294 east and 286 west, the generator's own
top; stair on the east fin, rock 274..286); PSD read back 28 layers on 853 by 1,673, merged picture the same
within 1 on 302 pixels of the see-through boxes. **Not seen by the owner yet; nothing is cut or placed.**
Commit `fd822688` on `main` holds the tool and the two PNGs; the PSD is untracked. **Full record, open questions
and next steps:** `docs/carn-dum-look.md`, section "The castle plan sheet, 17 December 2026". Next: the owner
reviews the PSD, moves or deletes boxes (the west crown and stair are optional), answers the open questions
(flat stays or grows south; open-front or closed hall; bridge walkable or scenery), then the chosen pieces are
cut and, if they are to generate, the `CarnCastle` table is written and wired into `Sites.scenery`.

**Gath Wor is closed, 16 December 2026.** The owner walked it in a world with the 6 paved courts laid and
said it is way better. Gath Wor is closed, as Urugarth and Himbar were. The 6 court tiles are listed in
`docs/images/carn-dum-tiles/tiles.txt`; the other tiles were not regenerated. **Next:** the Carn Dum castle
area, the last shelf of the four; its plan sheet is drawn for review (`docs/images/carn-dum-castle-true-size.psd`),
nothing is cut or placed yet.

**Pick up here, 16 December 2026 (eighth pass): Gath Wor's 6 paved courts are real pieces now, and Chapter 2 is
cleared again.** The owner walked Gath Wor and said it looks good, but the plan's yellow areas had not
generated: those were the 6 paved courts, left as painted ground, not pieces. New
`tools/carn_gathwor_paving.py` writes 6 flat paving templates into
`src/main/resources/data/tolkienmobs/structure/carndum/` (`carn_road_court_forecourt` 93x28,
`carn_road_court_neck` 10x9, `carn_road_court_gate` 133x16, `carn_road_court_approach` 37x26,
`carn_road_court_mouth` 10x4, `carn_road_court_yard` 116x21): one course of `cobbled_mountain_stone` with a
one-cell `smooth_mountain_stone` border, each read back. Their names start with `carn_road_`, so `Sites.lots`
lays them as street pieces at deck 137, after the road pieces by rank and before buildings and decor; decor
on a court seats on the paving at 137. `tools/carn_gathwor_plan.py` now lists them in `COURTS` and
`COURT_PIECES`, draws their tiles (`carn_dum_pieces.py --tiles 3` wrote the 6 new court tiles only), and its
checks let decor stand on a court while courts, roads and buildings may not overlap: **166 pieces** (55
buildings, 44 road pieces, 6 courts, 61 decor), 167 PSD layers, 0 faults; ground: buildings 21,440, roads
6,680, courts 8,260, decor 2,255; flat used 37,502 of 61,415 (61.1%). `tools/carn_gathwor_java.py` writes
**166 lots** (`CarnGathwor.java`, 166 lot lines); `compileJava` BUILD SUCCESSFUL. Chapter 2 cleared for a
fresh load (backup `run/carn-dum-region-backup-2026-12-16-3/`, 31 region files, 2 flag files; site records
184 -> 15 kept, 169 dropped; contour marks 0) because the existing decor on the courts sat at 136 and the new
paving at 137 would have cut through it. Docs updated (`docs/carn-dum-gathwor.md`, `docs/carn-dum-shelves.md`).
**Seen in a world, 16 December 2026:** the owner walked Gath Wor with the courts laid and said it is way
better. Gath Wor is closed.

**Pick up here, 16 December 2026 (seventh pass): Gath Wor has a table and generates; the owner will log in and
check it.** `tools/carn_gathwor_java.py` writes `CarnGathwor.LOTS` from the plan's lists - **160 lots** (44
road pieces, 55 buildings, 61 decor; the 8 banner lots before their posts, as in Himbar's table) - and
`Sites.scenery` now calls `lots(level, player, CarnGathwor.LOTS, true)` after Himbar's table, so the town is
raised graded as a player comes near it: roads deck at 137 over the flat's 136, every other piece on the
lowest ground under its footprint, the hold mouth at 136 on the bank (its template's air cuts the 801 bank
cells; face top 154) and the wall gate at 136 on the ring's gate. The 6 paved courts are ground the plan
paints, not pieces, so the flat under them stays bare. Generator checks: 160 lots, no template missing, every
plan box equals the template's turned footprint, plan check 0 faults; `compileJava` BUILD SUCCESSFUL. Docs
updated (`docs/carn-dum-gathwor.md`, `docs/carn-dum-shelves.md`). **Not seen in a world yet.** Next: the owner
logs in, walks Gath Wor and names any adjustments; no region files were cleared this pass.

**Pick up here, 16 December 2026 (sixth pass): Gath Wor's western block is a siege park - 3 trebuchets and 3
siege towers.** The owner asked for a handful of siege engines in the blank western side of the plan: the block
west of the W lane between C1 and C2 (x 4,360..4,416 by z -7,666..-7,621) now holds 3 `carn_trebuchet` at
4,360,-7,648 (NONE), 4,384,-7,644 (CLOCKWISE_90, 21 wide by 11 deep) and 4,406,-7,664 (CLOCKWISE_180), and 3
`carn_siege_tower` at 4,373,-7,662 (NONE), 4,383,-7,666 (CLOCKWISE_90, 19 wide by 9 deep) and 4,408,-7,639
(NONE). With the north yard's two that makes 4 trebuchets and 4 siege towers. `tools/carn_gathwor_plan.py` now
plans **160 pieces** (55 buildings, 44 road pieces, 61 decor; 6 courts), 162 PSD layers. Checks: 0 faults;
decor 2,255 cells, flat at 136 used 37,502 of 61,415 (61.1%); PSD read back 162 layers on 1,499 by 1,689,
merged picture the same. Docs updated (`docs/carn-dum-gathwor.md`, `docs/carn-dum-shelves.md`). **Not seen in a
world.** Next: the owner edits `docs/images/carn-dum-gathwor-true-size.psd`, then a `carn_gathwor_java.py`
writes the table.

**Pick up here, 16 December 2026 (fifth pass): Gath Wor is drawn again as a dense town - 154 pieces on the
ring's 136 shelf, using what Himbar, Urugarth and Balchorth use.** The owner asked to rethink Gath Wor so it is
significantly more filled in, roads and decor included. `tools/carn_gathwor_plan.py` now holds: **55 buildings**
(wall gate 4,487,-7,479 on the ring's gate; hold mouth 4,484,-7,557 in the bank's north face; town hall
4,461,-7,609; 2 barracks 4,419,-7,710 and 4,565,-7,710 on Row D's corners; 2 towers 4,418,-7,546 and
4,562,-7,546 at the bank's foot; 9 `carn_dum_house`, 9 `carn_town_house_a`, 8 `carn_town_house_b`, 7
`carn_house_timber_b`, 3 `timber_c`, 1 `timber_a`, 4 storehouses, 3 huts, `farmhouse_2`, `barn`, `village_farm`,
`barn_2`); **44 road pieces** (38 `carn_road_straight`, 6 `carn_road_cross`): cross street C1 z -7,620..-7,611,
cross street C2 z -7,678..-7,669, side lanes W x 4,423..4,432 and E x 4,587..4,596, main street M x
4,497..4,506 south and north of C2, and the bank's east lane x 4,548..4,557; **55 decor** (7 spires, 22
braziers, 8 banner posts with 8 banners, 7 bone piles, the well in the gate court, 1 trebuchet and 1 siege
tower in the north yard); and **6 paved courts** as ground (forecourt, its neck, gate court, gate approach, the
lane's mouth, the north yard; 8,260 cells). Rows: A faces the forecourt, the forecourt flanks at z -7,564, B
faces C1, C faces C2, D faces C2 from the north, E is the north row on the yard. Plan: 0 faults; buildings
21,440 cells (20,639 flat + 801 bank; the wall gate not counted), roads 6,680, decor 1,049, courts 8,260; flat
at 136 used 36,296 of 61,415 (59.1%; the old 12-piece plan held 12,825 cells, 20% of the 63,675 inside the ring); PSD read back 156 layers on 1,499 by 1,689,
merged picture the same. `docs/carn-dum-gathwor.md` and `docs/carn-dum-shelves.md` updated; new plan PNG,
overlay and untracked PSD. **Not seen in a world.** Next: the owner edits
`docs/images/carn-dum-gathwor-true-size.psd`, then a `carn_gathwor_java.py` writes the table.

**Pick up here, 16 December 2026 (fourth pass): Gath Wor's bank moved 30 north, so the ring is the shelf's rim
alone; the layout is redrawn on the new ground and Chapter 2 is cleared again.** Until now the bank (z
-7,521..-7,492) stood so close to the pad's south rim that the 136 rim round its foot joined the shelf's rim as
one piece: the ring walked round the bank too (1,046 columns, 12 towers, a wall loop round the bank and a tower
in the gate bay at 4,521, -7,489). A 2-block move north or a 5-block move east broke the join, and so did
removing the bank; the owner picked moving it 30 north. `ArdaMap.carnBank` now has `CARN_BANK_NORTH` -7551,
`CARN_BANK_SOUTH` -7522 and `CARN_BANK_ROWS` {-7551, 137, 14}, {-7540, 147, 52}, {-7522, 137, 32}, x 4,444..4,548
and middle 4,496 as before. New raster `build/gathwor-ground.bin` (`ardaSample map`, untracked); the ring now
traces **830 columns**, walked in full, **10 towers**, 2,989 wall columns, 63,675 blocks inside (61,415 flat +
2,260 bank). `tools/carn_gathwor_shelf.py` and `tools/carn_gathwor_plan.py` were redrawn: the hold mouth
4,484,-7,557 is cut into the bank's north face (801 cells on the bank, 219 flat, no wall or tower under it),
tower 4,572,-7,540, barracks 4,450,-7,746, storehouses 4,428 and 4,447,-7,630, houses 4,428, 4,450, 4,472 and
4,513, 4,535,-7,592, farmhouse 4,513,-7,634, wall gate 4,487,-7,479; street 6 ground boxes, 5,853 cells (gate
court across the bay, east arm, lane up the bank's east side, forecourt, main street, cross street). Checks: 0
faults; PSD read back 14 layers on 1,499 by 1,689, merged picture the same. `compileJava` ok (BUILD
SUCCESSFUL). Save cleared: the owner's 16 December walk had made 34 region files with the old bank and loop
wall; backup `run/carn-dum-region-backup-2026-12-16-2/`, 12 regions + entities + poi deleted, contour marks 0,
site records 15. **Not seen in a world.** Next: the owner edits `docs/images/carn-dum-gathwor-true-size.psd`,
then a `carn_gathwor_java.py` writes the table. Full notes in `docs/carn-dum-gathwor.md`.

**Pick up here, 16 December 2026 (third pass): imlad Balchorth is locked in, and Gath Wor's layout is ready for the
owner's look.** The owner walked Balchorth in Chapter 2 and called it good after the west-flank fix (`fa697162`);
its auto-generation was already in place (`Sites.scenery` -> `Sites.balchorth`, for every world) and is unchanged.
For Gath Wor, `tools/carn_gathwor_shelf.py` draws `docs/images/carn-dum-gathwor-shelf.png` from the current
generator's ground (`ardaSample map` -> `build/gathwor-ground.bin`, untracked; not a save) and rebuilds the ring's
wall from `Contours`' rules: on this ground the 136 rim traces **1,046 columns**, walked in full, **12 towers**,
3,707 wall columns, 62,963 blocks inside (60,742 at 136, 2,221 on the bank) - the ring's comment still carries
2,315 columns and 10 towers from its walk on 11 December 2026, before the pad and bank were reshaped. The 136 rim
walks round the bank hill's foot too, so the ring lays a wall loop round the bank; its tower at 4,521, -7,489
pinches the bay inside the ring's gate, and the street's lane steps round the bank's east side (the west side has
no way through). `tools/carn_gathwor_plan.py` puts the card's 12 pieces on the sheet and writes
`docs/images/carn-dum-gathwor-plan.png`, `-plan-overlay.png` and `-true-size.psd` (untracked, 14 layers, read
back): wall gate 4,487,-7,479 (covers the gate 4,515,-7,470); hold mouth 4,484,-7,527 cut into the bank's north
face (801 cells on the bank, 97 wall columns of the loop's north side covered, beside the loop's tower at
4,479,-7,522); tower 4,572,-7,540; barracks 4,450,-7,746; 2 storehouses 4,428 and 4,447,-7,593; 5 houses 4,428,
4,450, 4,472 and 4,513, 4,535,-7,560; farmhouse 4,513,-7,600; street 9 ground boxes, 4,391 cells (gate court, 5
lane steps, forecourt, main street, cross street). Checks: 0 faults (no overlap, 2 clear of the wall and flat 136
for every piece but the gate and the hold, street flat and off the wall and pieces). No Java table yet: next, the
owner edits `docs/images/carn-dum-gathwor-true-size.psd`, then a `carn_gathwor_java.py` writes the table. Full
notes in `docs/carn-dum-gathwor.md`. **Not seen in a world.**

**Pick up here, 16 December 2026 (second pass): Balchorth's mound has no west flank, and Chapter 2 is cleared for a
look.** The owner picked option 1. `ArdaMap.carnMound` now starts at x 4158 (`CARN_MOUND_WEST` =
`CARN_MOUND_STEP_WEST`) and falls on the east and the back only, so the street's east lane (x 4143..4152,
z -7614..-7557), the jog's east end and the forecourt slab at 4143,-7628 stand on the flat at 140.
`Sites.balchorth` measures `groundSpan` for every fixed lot and passes the lowest ground as `groundAt` to `lay`,
so the west ring wall at x 4155..4157 (bases 144, 150, 156, 162) is underpinned down to the pad; ground lots keep
`groundAt = base` (no fill). `compileJava` ok. The clear script ran again: no region files were left from the 15
December clear (flag-only backup `run/carn-dum-region-backup-2026-12-16/`; the regions are in
`run/carn-dum-region-backup-2026-12-15-2/`), contour marks 0, site records 15. **Not seen in a world.**
To resume: `python tools/carn_balchorth_java.py`, then
`./gradlew compileJava -x createMinecraftArtifacts --console=plain`, then `.build/clear_carn_dum.py` (the game must be
closed; it backs up to a new `run/carn-dum-region-backup-<date>[-n]/` first) - clear the save after any table change.
Full notes and the resume steps are in `docs/carn-dum-balchorth.md` under "Picking this up later".
**Pick up here, 16 December 2026: Balchorth's stair doors, flat street and three seats are fixed; Chapter 2 is
cleared again.** The two stairs whose doors the dragged walls closed are back on the wall circuit: s02 at 4218,
s03 at 4158; w35 is back at 4200 and the two wall copies over the doors are gone (PSD 194 layers, backup
`.build/backup-2026-12-15-1944-psd-doors/`). The flat's painted street (`Layer 2 copy 3/4`) is laid as 30 road
pieces (`STREET_PIECES` in `tools/carn_balchorth_java.py`) at deck 140, checked against the paint. Bone piles sit
one course over the ground (`Lot.lift`), the well is at 143, the hold mouth at 169. 233 lots. Save cleared again,
backup `run/carn-dum-region-backup-2026-12-15-2/`. **Not seen in a world.** The mound's west flank was still open
then; the owner picked option 1 the same day (entry above).
To resume: `python tools/carn_balchorth_java.py`, then
`./gradlew compileJava -x createMinecraftArtifacts --console=plain`, then `.build/clear_carn_dum.py` (the game must be
closed; it backs up to a new `run/carn-dum-region-backup-<date>[-n]/` first) - clear the save after any table change.
Full notes and the resume steps are in `docs/carn-dum-balchorth.md` under "Picking this up later".
**Pick up here, 15 December 2026 (night): imlad Balchorth is in worldgen and Chapter 2 is cleared for a load.**
`tools/carn_balchorth_java.py` wrote `CarnBalchorth.LOTS` - 205 lots from the finished PSD: the flat and outside's
old pieces (78), the forecourt slabs (6) and the mound town (127: 45 terrace walls, 4 corners, 5 terrace stairs, 8
wall-top stairs, 29 iron roads, 12 huts, 7 spires, 2 wall_tower rosettes, 9 decor). `Sites.balchorth` lays the
table in its order - mound streets first by rank, then the rest in the file's layer order; walls, stairs and streets
stand at fixed courses (L-6, L-7, L, lower L+2; slabs 140) and every other lot on its own ground. `Sites.scenery` no
longer calls `terraces()`. New template `carn_wall_top_stair.nbt` (1 x 5 x 5) matches the owner's t01 cell for cell.
`ArdaMap.carnMound` steps widened to x 4158..4224, east foot still 4241. Save: 33 files of r.7..r.9 by -17..-14
deleted, 5 contour marks and 279 site records cleared; backup in `run/carn-dum-region-backup-2026-12-15/`.
Compiled; **not seen in a world** - the owner loads Chapter 2 and walks in. Open notes: 3 storehouses and 1 barrow
are mirrored in the file and laid at Rotation.NONE; w35 at 4207, w35 copy at 4201, w36 copy at 4158, s02 at 4216 and
s03 at 4160 are laid where the file has them (stairs over walls, as drawn).
**Pick up here, 15 December 2026 (late): the owner's Balchorth pieces are snapped to the grid, named by icon, and
terrace 1 has decor.** `tools/carn_balchorth_snap.py` (has `--dry-run`) moved 38 of the 56 loose pieces -1 or +1 px to
the 3-px grid, renamed all 56 by icon (`road straight 6x16 4200,-7619`, `road corner 6x6 ...`, `road t 12x12 ...`,
`road arch 12x2 ...`, `hut 13x14 ...`, `spire 7x7 ...`, `rosette 9x9 ...`, `paving slab 16x10 ...`) and added 9 decor
layers on the first terrace: `well 12x14 4211,-7613`, `banner post 3x3 4196,-7613` and `4207,-7613`, `brazier post
1x1 4198,-7619`, `4207,-7619`, `4174,-7600`, `4184,-7600`, `bone pile 3x2 4190,-7600` and `4197,-7600`. Read back:
196 layers, merged picture the same as expected, rerun unchanged; the pre-snap 17:51 file is in
`.build/backup-2026-12-15-1751-psd/`. Still open, unchanged: the owner's copies `w35 copy` and `w36 copy` close the
stair openings s02 and s03, and `02 carn_hold_mouth 4172,-7456` sits 10 px left and 32 px up from the 16:47 backup.
**Not seen in a world.**
**Pick up here, 15 December 2026 (night): the iron roads keep the kerb and gutter, the arch is 12 wide, and
the icons are in `docs/images/carn-dum-tiles/`.** `tools/carn_road_iron.py` cuts the iron copies from the 10-wide
mountain-stone sources by lane: kerb (0), gutter (1), worn stone (4, 5), gutter (8), kerb (9) become columns
0..5, so `carn_road_straight_iron.nbt` is 6 x 2 x 16 (128 cells), `_corner_iron` and `_cross_iron` 6 x 2 x 6 (48
and 40), `_t_iron` 12 x 2 x 12 (138) and `_steps_iron` 6 x 7 x 6 (126); the arch point is 12 x 16 x 2 (140) with
its 2-wide posts, an 8-wide opening and the lanterns at x 2 and 9. The cobble lanes are gone, the kerb slab caps
stay at row 1. `tools/carn_road_icons.py` wrote `carn_road_*_iron.png` (3 px/block, transparent, template frame)
and the sheet `docs/images/carn-iron-road-icons.png`. **Not seen in a world or a PSD.**
**Pick up here, 15 December 2026 (night): the iron road pieces are 6 wide now.** `tools/carn_road_iron.py`
cut the iron copies down from the 10-wide mountain-stone sources: `carn_road_straight_iron.nbt` 6 x 2 x 16,
`carn_road_corner_iron.nbt` 6 x 2 x 6, `carn_road_t_iron.nbt` 12 x 2 x 12, `carn_road_cross_iron.nbt` 6 x 2 x 6,
`carn_road_steps_iron.nbt` 6 x 7 x 6; `carn_road_arch_point_iron.nbt` stays 16 x 16 x 2. The middle two worn
lines stay the middle of each arm; the kerb and drain columns are gone, so the four flat pieces are one
course. The mountain-stone pieces are still 10 wide. Old 10-wide iron pieces already placed in a world
were not touched. **Not seen in a world.**
**Pick up here, 15 December 2026 (evening): the town roads now lay in rank order, and Himbar's missing
crossings are repaired on the next look.** `Sites.java`: `roadRank` (straight 0, corner 1, T 2, cross 3, steps 4,
arch point 5) sorts the street in `lots()` and `regrade()`; `underLaid` holds a junction until the lower road
pieces it overlaps have notes; `lay()` skips the `standsAt` majority guard for road pieces; `regrade()` checks
junctions with `wholeAt`; `relayOver` puts the higher noted pieces back over a road piece laid again. The
Himbar crossings had notes but no blocks because the same-stone straights met the majority guard. The two
table generators sort by the same ranks; the table files were not regenerated. **Not seen in a world yet:**
the owner's running client held the patched jar, so the check was `compileJava -x createMinecraftArtifacts`
and `.build/sim_new_roads.py` (all junctions whole on both tables, old broken Himbar state repaired, relay
of a straight restored its crossing).
# Next up

**Pick up here, 15 December 2026 (later): the wall plan is on the true-size PSD, and the road network is the
owner's next step.** `tools/carn_mound_wall_psd.py` added the 60 plan pieces from
`tools/carn_mound_wall_circuit.py` as layers on top of the owner's 72 in
`docs/images/carn-dum-balchorth-true-size.psd`, which now has 132 layers and stays untracked. The 9 pieces that
already stand in the save are marked `(in save)` in the layer names; the other 51 are planned. A backup of his
72-layer file is in `.build/backup-2026-12-15-psd/`. The flat preview is `docs/images/carn-dum-balchorth-walls.png`.
He will add the roads on top. **Not changed:** his four `Layer 5` wall-run sketches stay where he put them, and
the save is untouched.

**Pick up here, 15 December 2026: the owner changed the terrace kit in the Mod Test world, and the files
now hold his cut pieces.** The wall and the corner carry `chain_fence` along both edges of the top with
the middle open, where the slab row was; the stair tops out at a level landing two rows deep at y 7, with
four chain-fence posts at y 9; `carndum/carn_terrace_*.nbt` were cut back from the world and read back
(468, 360 and 390 cells) and copied into `Chapter 2`'s structure folder, with the six iron road copies
(`carn_road_*_iron.nbt`). **Where to look:** the pieces stand along z -300 on the flat grass at y -32:
the corner at x -520..-512, the stair at -500..-494, a wall at -480..-463 and a wall at -458..-441.
`/tp @s -510 -31 -310`, then face south (+z). The older 15-piece avenue is at z -335, x -520..-332.
**What to remember:** his PSD `docs/images/carn-dum-balchorth-true-size.psd` has 72 layers and stays
untracked; the 9 brazier and 6 bone-pile layer names still read the old places, so trust the boxes, not
the names; the three 'stretched' layers are true-size copies and need no fix. `tools/carn_terrace.py`
draws the old slab design and refuses to overwrite the owner's files without `--force`. `docs/HANDOFF.md`
ends with the full handover.

**Chapter 2, imlad Balchorth, 15 December 2026: two walls, a stair and one road piece stand on the mound's
first step.** Scanned for height before any terrace plan changes. In `tolkienmobs:arda`: two unrotated
`carn_terrace_wall` at 4,182, 138, -7,622 and 4,207, 138, -7,622 (x 4,182..4,199 and 4,207..4,224, y
138..146, z -7,622..-7,620); one unrotated `carn_terrace_stair` at 4,200, 137, -7,628 (x 4,200..4,206, y
137..146, z -7,628..-7,620) between them, low end north, top landing on the 144 platform; one
`carn_road_straight_iron` at 4,198, 144, -7,619 (x 4,198..4,207, z -7,619..-7,604, deck y 144, kerb y
145), its south end on the old front row z -7,604. No corner. Ground: lower shelf north top block y 140
(surface 141); first platform y 144 (surface 145), riser between z -7,620 and -7,619, about x
4,150..4,224; next step 150 starts at z -7,592. Wall base y 138 is 2 courses under the lower ground (plinth
138-139 buried) and 6 under the 144 platform; above ground the north face shows cells 141..145 plus chain
fence at 146, the south face cell 145 plus chain at 146. Stair base y 137 is 3 under the lower ground; its
two low treads (y 138 at z -7,628 and y 139 at z -7,627) are under it; top landing y 144 is flush with the
platform. Road deck y 144 is flush with the platform, kerb y 145 one above. The stair in Chapter 2 has
cracked bricks on the top landing at x 4,202 and 4,205, one east of our `carndum/carn_terrace_stair.nbt`
(4,201 and 4,204); the walls' chain links join to the stair posts in the game's own states. Two structure
blocks stand at 4,196, 141, -7,629 and 4,203, 145, -7,620. Not changed by the scan.


**Balchorth, 14 December 2026: the owner's layout takes the props, and the terrace kit stands in the Mod Test
world.** The owner's `docs/images/carn-dum-balchorth-true-size.psd` now has 72 layers: the 57 of the plan and 15
copies of the two props I added - 9 `carn_brazier_post` and 6 `carn_bone_pile`. The braziers sit at the lane
mouths where the two lanes meet the main street (x 4118, z -7538, -7527, -7485 and -7474), at the street's north
and south ends (4129,-7556 and 4129,-7435) and in the gate court (4144,-7424, 4144,-7412 and 4155,-7412); the
bone piles sit outside the ring in the gaps of the south-east barrow field (4283,-7428, 4297,-7420, 4311,-7401,
4283,-7394, 4322,-7385 and 4322,-7431). Their layer names still say the old places (`4123,-7533` and
`4155,-7452`). **The three layers that read as stretched are not:** `carn_siege_tower` is 7 copies of the 27 by
57 px tile, `carn_trebuchet` 3 copies turned a quarter turn and `carn_road_arch_point` 5 copies, every one the
tile's own pixels, so nothing was fixed. **Seen in a world:** the terrace corner, stair and two wall runs stand
on the flat grass at z -300, x -520..-441, and read back cell for cell. **Not seen at a screen:** the client was
not opened.

**Balchorth's 22 pieces stand on its shelf sheet, and the layered file is written, 14 December 2026.** The owner asked
for the card's pieces on the new sheet, checked, with the icons we have and a PSD to move them in. `tools/carn_balchorth_plan.py`
puts 16 pieces inside the ring, the wall gate on the ring's gate at 4,150, -7,405 and 5 outside it, with the street drawn as
ground 10 wide - the gate court, the main street up the mound's west foot, the forecourt at its north foot and a cross street
between the two house rows. The card's pieces all fit on the flat with room to spare: the two 41 by 32 barracks sit in the
west part's north, three storehouses behind them, eight houses in two rows of four, two towers either side of the street and
the hold mouth at the mound's south foot, its face to the gate. **Verified:** 0 overlaps, 0 boxes inside the ring's two-block
line, 0 boxes on the mound, every inner box on the enclosed flat and every outer box outside it; the PSD read back 24 layers
with the merged picture the same to the pixel; the plan and the overlay were looked at. **Not seen in a world:** nothing is
placed. `docs/images/carn-dum-balchorth-plan.png`, `...-plan-overlay.png` and `...-true-size.psd` are the three files, and
`docs/carn-dum-balchorth.md` has the layout and the four answers the owner's word is still wanted on.

**Balchorth's stepped mound is balanced on its three falling sides, 14 December 2026.** The owner looked from the
low end to the top and saw one flank run down short and the other long: the west fell over 66 blocks, the east over
14 and the back over 37 rows. All three now fall over the same 20, with the same eased curve, so the mound reads the
same from either side. It is 92 wide, and the west flank comes in from 4,104 to 4,150 because the ring leaves the
east no more room. **Verified:** `compileJava` exits 0, and `ardaSample` reads the same heights at the same distance
from the terraces on the west and the east, and the back falling from 168 to 140 over 20 rows. **Not seen in a
world:** the ground has not been made again since. The shelf sheet is drawn again with it:
`docs/images/carn-dum-balchorth-shelf.png`, from `tools/carn_balchorth_shelf.py`, draws the mound from the same code
numbers - 92 wide, x 4,150..4,241 by z -7,622..-7,457, the 20-block fall on the west, the east and the back - with
the platforms tinted, the steps lined and the foot outlined. Every column of its window is made in the save now.

**Carn Dum, 14 December 2026: Himbar loads correctly, and the plan for imlad Balchorth begins.** The owner walked
the town on build `ef193941` and found it all loaded correctly - the ground, the ring, its gate, the streets and their
deck. The layout is the table's own and not a save's: `Sites.scenery` calls `Sites.lots` with `CarnHimbar.LOTS` in
every Arda world, so a new world lays the same 186 pieces as a player comes near them. The cleared chunks and the
dropped notes were the repair of one save, and no new world needs them. Himbar is closed.

**Balchorth is next, and its plan is written.** `docs/carn-dum-balchorth.md` puts the town on the ground that
already stands: the five terraces with their nine buildings, and the ring at 140 with its gate at 4,150, -7,405.
The flat inside the ring is empty, so the plan sets the card's other pieces there - the hold mouth at the gate, two
barracks and three storehouses on the flat's north side, eight houses along its edge - with the two barrows, the
wight barrow and the two farmhouses outside the ring. A street 10 wide runs from the gate to the stair's foot at
4,179, -7,604 and is laid by the graded pass. **Not seen in a world:** no piece of it is laid. The first step is a
plan sheet drawn from the save's own flat, and the owner's word on the four questions at the end of the plan.

**The shelf's own sheet is drawn, and it measures the flat.** `tools/carn_balchorth_shelf.py` reads the save's own
region files and writes `docs/images/carn-dum-balchorth-shelf.png`: the whole walled shelf, block for block, three
pixels a block, so the build tiles from `carn_dum_pieces.py --tiles 3` paste straight onto it. It read 157,818
columns, 4,069 of them wall stone, and **53,417 blocks inside the wall's line**, 38,969 of those at 140 to 145. The
card gave the shelf 22,000 by its rule, so the plan has room it did not know it had. Next is the boxes of the 22
pieces on that sheet - `tools/carn_balchorth_plan.py` - and the four questions still stand.

**Carn Dum, 14 December 2026: Himbar's roads stand a course over the ground.** The owner walked the second build and
found every road a course too deep again. A street tile is two courses and its row 0 is the deck, so a tile seated in
the soil's own course stands under the grass. `Sites.STREET_SEAT` puts the deck one course over the course the street
reads, `Sites.streetCourse` counts the commonest ground under the street pieces and adds the seat, and
`Sites.regrade` relays a standing road onto the town's course with the seat over it - so the town in the save lifts on
the next walk, with no wipe. **Not seen in a world:** the game was not run. Walk in at the gate and look at the deck
against the grass: it should rest on the ground, with the kerb a course over it.

**Carn Dum, 14 December 2026: the rebuilt roads are lifted out of the ground.** The owner walked the rebuilt town
and found every road buried a course too deep. The grade took the lowest column under a road piece, so one dip
anywhere took the whole street down to it, and each piece was dropped onto its own lowest column too.
`Sites.streetCourse` now takes the course most of the columns under the reachable street pieces stand on, a tie
going to the higher, the fill under each piece closes the dips, and a road noted off that course is laid again on it
- so the town in the save comes right on the next walk, with no wipe. **Not seen in a world:** the game was not
run, so walk in at the gate and look at the road surface against the grass beside it.

**Carn Dum, 14 December 2026: Himbar is cleared to nothing, so the town comes back clean.** The owner had
walked the town twice and the roads would not settle, so he asked for the area to be cleared rather than
patched again. The whole 148 lobe is out of the save - x 4,394..4,736 by z -8,096..-7,744 in `tolkienmobs/arda`,
529 chunks with a chunk of margin, 658 entries across region, entity and point-of-interest files, 9.9 to 6.5 MB
(`run/chunk-trim-backup/20261214-060906/`) - so the ground, its rim and its gate are made again from the seed.
The town's 186 notes are out of `sites.dat` (294 to 108 records, `tools/sites_drop.py --box`), so every piece is
laid again as a player walks near it, and the Himbar ring's mark is out of `contour_marks.dat` (5 to 4), so the
wall lays again on the recorded rim. Nothing of Urugarth, the castle, the curtain or the other three rings was
touched. **Not seen in a world:** the game was not run, so the new ground and the rebuilt town are the next
walk's to say. Walk in at the gate and look at three things: the roads on the town's course, the junctions on
top, and the ring and its gate standing whole again.

**Carn Dum, 13 December 2026: Urugarth is done, and Himbar's layout is packed onto its shelf.** The owner walked the
compound and closed the shelf - the pieces fit, the street stands on one course, and the one fault he named, the
barrow a course low, is lifted in the table now: `CarnUrugarth.Lot` carries the courses a piece is lifted by, and a
lifted lot is laid again on the course it asks for. Himbar is next. `docs/carn-dum-himbar.md` has the town on its drawn ground and on the shelf, and
`docs/images/carn-dum-himbar-dense.png` is the layout asked for, at his compound's density and **packed onto the
shelf the world raises**: the 148 flat is a round lobe, the ring wall the save shows stands on its rim with its gate
in the south, and every foot of every piece is kept two blocks clear of that stone. It is 159 pieces - 39 bodies and
120 street pieces - in six rows either side of a main street that runs down to the gate, with a cross where the
streets meet and a T in front of the gate. It is a drawing: no Himbar
lot, plot or pin has changed, and the wall's pinned box, 66% on the flat, stays as it is until the owner moves or
drops it. The same layout is at true size on the shelf in `docs/images/carn-dum-himbar-true-size.png`, with one
see-through layer for each piece in the PSD beside it.

**Carn Dum, 13 December 2026: Urugarth's compound raises itself as a player walks in.** The owner laid the
compound on the shelf map, so the layout is written into the code rather than placed by hand:
`faction/CarnUrugarth.java` holds the 92 pieces in build order - streets, buildings, then the fittings -
each as a template, the block of its west and north corner, and its turn. `tools/carn_compound_java.py`
writes that file from his saved PSD and checks it. `Sites.compound` runs with the other build passes: a
piece within 160 blocks is seated on the lowest ground under its footprint, laid once, and recorded, so
the compound fills in as it is walked. **The street stands on one course, 13 December 2026:** a piece
measured on the ground under an overlap read a course low from the fill of the piece beside it, so several
joins came out stepped. Every street piece now stands on the course most of the street's laid pieces share,
and a street piece found a course under it is laid again on that course, with the old copy under the new
one. It is the one pass that ignores the hand box round Angmar, and the box stays for every other pass
because the fort those pins name is this same fort. **Not seen in a world:** compiled only; the seats, the
turns, the mended joins and the two farmhouses that stand into the shelf's wall are the first walk's to
say.

**Carn Dum, 12 December 2026: the gallery's eight photos are in the repo, and they name the pieces the city needs.**
The eight pictures from the wiki's Carn Dum gallery are saved at 1,200 wide in `docs/images`:
`carn-dum-gallery-archways.jpg`, `-bridges`, `-lower-city`, `-main-plaza`, `-mountain-pass`, `-road`,
`-south-ridge-entrance` and `-west`. They are screenshots of the game's Carn Dum, so they show what the city looks
like, not what the pack can build. Four things repeat in all eight: stone walls four and five storeys high with a
narrow crenellated top and a spike or a thorn crown on each tower; a cobbled street between them; dark timber frames
over the street; and red banners and green flame on everything that marks a way.

**The nine pieces.** In the order the city repeats them:

- **`carn_house_timber`** - a stone base, a jettied half-timbered upper floor, a steep dark roof and a dormer. 16 by 12,
  two storeys of 4 courses each. The piece the lower city is made of, and the one the counts lean on.
  **Cut from the owner's catalogue on 12 December:** `carn_house_timber_a` 16 by 24 by 17, `_b` 20 by 23 by 16 and
  `_c` 18 by 27 by 18, in `data/tolkienmobs/structure/carndum/` with the city's other pieces, with the four faces of
  each drawn in `docs/images/carn-houses.png`. They are three storeys and not two because the gallery's streets are
  four and five, so the 16 by 12 in this line is the plan's smallest house and not the one cut.
- **`carn_street_arch`** - the pointed timber frame over the road: a post on each wall face, a pair of braces, an apex
  14 up. 12 wide inside, for the 10-wide road, one every 30 blocks along it. **It is the owner's keeper point arch:**
  `carndum/carn_road_arch_point`, 16 wide and 16 high with 12 clear at the foot, and row 1 of the table below carries
  its placement.
- **`carn_watch_tower`** - square, crenellated, a spike finial on each corner, with the thorn crown on the gate's
  tower. 9 by 9, 28 high.
- **`carn_gate_green`** - the pointed gate arch with green flame in its opening, for the south ridge, the west and Gath
  Wor. 14 wide, 16 high.
- **`carn_plaza_spire`** - the black spire with a green light on its pedestal. **Built on 12 December from the owner's own
  command sequence: 7 by 7 and 24 high**, not the 3 by 3 and 14 set here. A 3-wide spire carried no shape to read at
  street level, so the bigger one is the piece and each stand takes 49 columns. The green light is four oxidized copper
  lanterns at y 2, where the four ways into the plaza meet; the point is a needle of iron bars. It is in
  `data/tolkienmobs/structure/carndum/` for placing: `/place template tolkienmobs:carndum/carn_plaza_spire`.
  **It is the tower's spike too:** the table's row 4 stands it on every tower top, 7 by 7 on a 9 by 9 crown.
- **`carn_banner`** - the red banner, hung from a bar on a wall. 1 wide and 2 high, one banner block, and the cloth is
the owner's own pattern list (row 7 of the table below).
- **`carn_brazier_post`** - the iron post with a fire on top and smoke above it. 1 by 1, 4 high.
- **`carn_chain_post`** - the short iron post with a chain slung to its neighbour, for the road's edge and the plaza's
  islands. 1 by 1, 2 high. **Cut on 13 December 2026, and `tolkienmobs:chain_fence` is the piece now:** the block is a
  post on its own that draws the chain to each neighbour, so no template is kept.
- **`carn_siege_engine`** - the timber catapult of the lower city and the west. 9 by 5, 7 high.

**Three of the nine are a cut, not a build.** `carn_dum_bridge` is the span between the two pierced walls,
`carn_dum_wall_gate` is the arch `carn_gate_green` needs, and `orcs/orc_ram` is close to the engine. The other six
have no piece in the pack, and the street arch is the one that carries the city's look - the walls could be any
hold's, and the arches are what the photos say Carn Dum.

**The road kit is the owner's now: six pieces cut back out of the Mod Test world, 12 December 2026.** The owner placed
the five tiles and the point arch in the Mod Test world and changed them there. `tools/find_pieces.py` found the six at
y -31 and cut each one out of its own box: the straight 10 by 2 by 16 at 192 cells, the corner 10 by 2 by 10 at 120, the T
16 by 2 by 16 at 254, the crossing 10 by 2 by 10 at 104, the steps 10 by 7 by 6 at 222 and the arch 16 by 16 by 2 at 160.
They replace the five tiles and the arch under the same names. The changes: the kerb is a slab with a smooth stair inside
it where it was a slab beside a drain, the paving is mottled with mossy cobble, the crossing carries its kerb round all
four corners where the corners were cut away, the steps carry stair risers, and the arch gained iron bars in the spandrel,
cracked-brick stair feet and a lantern on each side at row 8. `carn_road_arch` is deleted: the owner kept the point. Both
sheets are drawn again from the new files. The six stand in `data/tolkienmobs/structure/carndum/` with the city's pieces, so a
owner can place one and change it: `/place template tolkienmobs:carndum/carn_road_straight`. **The crossing is the
same box as the tile it replaced, 10 by 10, and the owner says that is right:** its change is the kerb carried round
all four corners, so no bigger crossing is coming. **Not seen in a world:** nothing has been placed from the new
files.

**Piece 15 of the list of pieces needed is `carn_boardwalk`, for the fen's crossings, and the owner's own file is the
piece.** `carn_dum_boardwalk.nbt` is 3 long by 5 wide by 6 high at 31 blocks: a 3 by 3 deck of unlit campfires between
two low walls of spruce trapdoors, and over every section an arch of spruce fence, fence gates and five unlit campfires,
with a hanging `morgul_lantern` for light. The posts stand on the two sides and the walk passes under them. **The five
is on purpose - an odd width reads better - and the three-long section is short on purpose, so the ends butt and the
walk repeats easily.** The fen is Malenhad - 550 by 331, 8.8% water in pools about 30 apart, and a 30-wide river down
its east side - so the crossings are the wet runs of the road from the castle to Balchorth's ring gate. It is in
`data/tolkienmobs/structure/carndum/` with the city's other pieces, and `docs/images/carn-boardwalk.png` draws it.

**Not seen in a world:** none of the nine is built, and nothing in the eight photos has been set against the pads'
ground.

## The pieces needed, 12 December 2026

**This table is the list, and it is kept as pieces are found, cut or built.** It comes from a second read of the eight
gallery photos. **Check the pack and the owner's own files before a piece is cut or drawn:** the boardwalk was cut,
drawn and written up before it turned out to be the owner's own file, so a piece is found before it is built. **A row is
never deleted.** A piece that is replaced by a cut or a repaint takes `cut from <file>` in its state and stays. A piece
that is built takes `built` and its file name and stays. A photo that shows something new adds a row at the end.

| # | Piece | Size, proposed | Where the photos show it | State |
|---|-------|----------------|--------------------------|-------|
| 1 | `carn_road_arch_point`, stood as the street arch | 16 wide, 16 high, 2 deep, clear 12 at the foot, one every 30 | `archways`, `lower-city`, `road` | built: `carndum/carn_road_arch_point` |
| 2 | `carn_street_gallery` | 34 long, 5 wide, 12 high, walk at y 9, middle opening 12 clear | `lower-city`, `road` | built: `carndum/carn_street_gallery` |
| 3 | `carn_gate_green` | 14 wide, 16 high, 3 deep, bars and fire to the point | `main-plaza`, `south-ridge-entrance` | built: `carndum/carn_gate_green` |
| 4 | `carn_plaza_spire`, stood as the tower spike | 7 by 7, 24 high, one on each 9 by 9 tower top | `lower-city`, `road`, `main-plaza` | built: `carndum/carn_plaza_spire` |
| 5 | `carn_tower_crown` | 9 by 9 by 4, 16 merlons and a bar on each corner | `lower-city`, `road` | built: `carndum/carn_tower_crown` |
| 6 | `carn_wall_arch` | 16 wide, 12 high, 4 thick, joins two wall runs | `bridges` | built: `carndum/carn_wall_arch` |
| 7 | `carn_banner` | 1 wide, 2 high, one banner block | `road`, `bridges`, `main-plaza` | built: `carndum/carn_banner` |
| 8 | `carn_dragon_standard` | 5 by 5, 14 high, red wings on a pole | `south-ridge-entrance` | closed: rows 15 and 16 carry it |
| 9 | `carn_brazier_post` | 1 by 1, 4 high, fire on top and smoke above | `main-plaza`, `west` | built: `carndum/carn_brazier_post` |
| 10 | `carn_chain_post` | replaced by `tolkienmobs:chain_fence`, a post that draws its own chain | `west`, `road` | replaced: the block, no template |
| 11 | `carn_siege_tower` | 9 by 28 by 19, timber on wheels | `west`, `lower-city` | built: `carndum/carn_siege_tower` |
| 12 | `carn_bone_pile` | 3 by 2, 3 high, a heap of bones with a wither skull and two held bones | `archways` | built: `carndum/carn_bone_pile` |
| 13 | `carn_trebuchet` | 11 by 17 by 21, timber with an iron chain | `west`, `lower-city` | built: `carndum/carn_trebuchet` |
| 14 | `carn_tower_roof` | 9 by 9 by 9, a pitched roof with a spire | `west`, `lower-city` | built: `carndum/carn_tower_roof` |
| 15 | `carn_dragon_banner` | 1 wide, 2 high, one banner block | `south-ridge-entrance`, `road` | built: `carndum/carn_dragon_banner` |
| 16 | `carn_banner_post` | 3 by 3, 6 high, a plinth and a pole under the cloth | `south-ridge-entrance`, `road`, `west` | built: `carndum/carn_banner_post` |

**Row 12 is the owner's own bone pile, built on 12 December: `carn_bone_pile`, 3 by 2 and 3 high at 9 blocks.** The
row asked for a 1 by 1 by 4 run of spikes along a wall's foot. The owner built the heap himself in the mod test world at
x -382..-380, y -31..-29, z -201..-200 and asked for that instead, so the 1 by 1 by 4 plan is dropped. Read back cell
for cell, it is five `bone_block` stood on end (`axis=y`), a `skeleton_skull` at each foot and one on the heap's top, and
his `wither_skeleton_skull` set in the middle course, at rotations 15, 2 and 15. **Two of its bones are items and not
blocks:** each is a `minecraft:bone` held by an invisible `item_frame`, which is how a bone sticks out where no block can
stand - and a frame is an entity, so it is in the piece's own `entities` list and not in a cell. **The piece keeps the
world's own numbers for both**: `Facing` 1, `ItemRotation` 0 and 2, `Invisible` 1 and `Fixed` 0, so nothing about how a
frame hangs is guessed - it reads as the owner's does. `StructurePlaceSettings` keeps entities on by default, so both
`/place template tolkienmobs:carndum/carn_bone_pile` and `/tmplace build` lay the frames with the bones.
`tools/carn_bone_pile.py` writes the file, reads the nine cells and both frames back, holds it against the world box and
draws `docs/images/carn-bone-pile.png`. **Not seen in a world:** the piece is a file and nothing is placed.

**Carn Dum, 12 December 2026: all 15 piece files stand in the Mod Test world, and a read-back of every block found two
flaws in the files.** The pieces stand in the table's own order along one avenue at z -335, from x -520 (the street arch)
to x -332 (the banner post), on the flat grass at y -32. **Thirteen pieces read back cell for cell.** Two do not: **the
plaza spire's four copper lanterns are gone**, because each stands on a stair and a lantern needs a full block under it,
and **the chain post's two chains are gone**, because a chain needs a full block above it. Both are faults in the piece
files and not in the placing code, and neither is fixed yet. **The bone pile's frames are right:** both invisible item
frames stand in the world with their bones, the way the file saved them. **Seen in a world:** the 15 pieces, the two
frames, and the read-back that found the two flaws.

**The campfire crashed a world on 12 December 2026, and the fix is that the block carries no block entity.** A hopper
beside the placed brazier asked for the campfire's block entity on its first tick. The game's campfire block entity is
typed to the game's own two campfires, so the request failed with `Invalid block entity minecraft:campfire` and the
server stopped - three times, once per start. `TolkienCampfireBlock` now answers no block entity, which keeps the lit
state, the shape, the water, the light and the green flame, and **gives up cooking**, because cooking is that block
entity's work. Copying `CampfireBlockEntity` into the pack with its own type is the way to get cooking back. **Seen in a
world:** the world that crashed now loads and ticks a hopper beside the fire with no error.

**Row 4 changed on 12 December: the spike is `carn_plaza_spire`, the owner's own piece.** The row asked for 3 by 3
and 8 to 12 high. The piece is 7 by 7 and 24 high, so the placement changes with it: the foot needs a 9 by 9 tower top
with its crown left clear, because the base covers 49 columns instead of 9; its point stands 23 above the foot, so a
spike on a 21-course tower rises well over the wall, which is what `lower-city` and `road` show; and the 1 by 1 version
for a wall end is dropped, because a 7 by 7 foot does not sit on a wall three blocks thick. The plaza keeps its own
copy at the four ways in, and `carn_thorn_spike` is closed by this row.

**Row 7's cloth is set on 12 December by the owner's own command, and the crown and cup I read from the photo are
dropped.** The command is `give @p minecraft:red_banner[banner_patterns=[...]]` with six patterns in this order:
`rhombus` yellow, `creeper` yellow, `circle` red, `triangle_bottom` yellow, `stripe_bottom` red and `border` yellow.
The game applies the list in order, so the last one stands on top. What it reads as: a yellow border round the cloth, a
yellow diamond with a creeper face in it, a red roundel through the middle of the face, a yellow triangle standing on
the bottom edge and a red stripe across its foot. **The piece is one banner block, 1 wide and 2 high.** The 12 of the first plan is dropped: a banner block draws two
blocks tall, the owner says that is the size the game gives and it is enough, so the city hangs short banners and one
block carries the whole pattern list.

**The banner is written: one `minecraft:red_banner` at rotation 0, with the owner's six patterns under its block
entity's `patterns` key.** That is where a placed banner keeps them - the command's `banner_patterns` component is the
item's form of the same list - and the template is 1 by 1 by 1 at `carndum/carn_banner.nbt`, read back with all six.
`tools/carn_banner.py` holds the list and draws the cloth. **A standing banner needs a solid block under it**, so the
piece goes on a wall's top or a ledge; a wall banner is the same cloth with a facing, and one line in the game.
**What the order gives:** the red roundel takes the middle of the yellow diamond and of the creeper face, so the cloth
reads as a yellow border, a small yellow mark near the top and the yellow triangle at the bottom. If the creeper should
show, the `circle` comes earlier in the list or goes.

**Row 1 changed on 12 December: the street arch is `carn_road_arch_point`, the keeper the owner approved, and
`carn_street_arch` is closed by it.** The row asked for 12 wide inside and an apex 14 up. The keeper is 16 wide and 16
high in a 2-deep frame at 160 blocks, and its clear width at the foot is 12, so the 10-wide road passes with one block
to spare each side. The placement follows: the two legs stand where the walls are, on cracked stone feet, the point
closes 15 courses above the road, the iron bars fill the spandrel, and a `morgul_lantern` hangs on each side at y 8, so
the light faces along the street. One stands every 30 blocks. It is placed as
`/place template tolkienmobs:carndum/carn_road_arch_point`, and `docs/images/carn-road-arch.png` draws it.

**Row 2 is built on 12 December from the owner's own commands, adjusted to the road and the houses: a bridge of two
pillars and three arches, and a deck 5 wide.** The row asked for a 12-wide walkway that joins two houses. The owner
kept the width at 5, so it reads as a gallery over a street and not a room across it, and left the length and the
height to the build. **Three numbers changed:** the middle opening is 12 wide, not 8, so the 10-wide road passes with
one block to spare each side, which is the same 12 clear the street arch gives it; that makes the piece 34 long -
8 + 3 + 12 + 3 + 8, where it was 28; and the walk is y 9, not y 13, to meet a house's first floor, which our three
storey houses carry at about y 7 to 9, so the piece is 12 high and not 16. The rest is the owner's: a stair footing on each
side of each pillar, a 3 by 5 pillar banded with dark stone brick at y 3, arches springing at y 6 with a stair at the
shoulder and a lintel at y 7, a chiseled deck at y 8, a stone brick walk at y 9 with a 3-wide mountain stone strip, a
parapet at y 10 with a raised post at each pillar line, and six torches at y 11.
**The commands are vanilla and the piece is stood in the mod's own stone**, the way the wall kit and the barn do
it: stone brick is `iron_stone_bricks` with its stairs, wall and chiseled form, deepslate brick is
`dark_stone_bricks`, andesite is `mountain_stone`, and the torches are the mod's fangorn oak ones. The owner's
own tools carry no mod blocks, so the swap is the one hand that repaints them.
The fit: **the walk is y 9**, so it meets a house floor at that course, and **the middle opening is 12 clear**, so the
road passes without narrowing; the two end openings are 8 wide and stand over the footings. The piece spans 34 blocks
of street, one gallery to a bay between two houses.
**Row 3 is drawn for approval on 12 December: a pointed gate arch 14 wide, 16 high and 3 deep, and the green fire
hangs in the head of the opening.** The shape is read off `archways` and `main-plaza`: the city's dark stone, a
`cobbled_dark_stone` footing, a `chiseled_dark_stone_bricks` impost at y 10, two 3-wide piers, and a point that closes
in five courses - 8 wide clear to y 11, 6 at y 12, 4 at y 13, 2 at y 14 and closed at y 15 under a chiseled capstone.
**The flame sits in two places:** a plane of `morguliron_bars` at z 1, x 3..10 by y 6..11, one course behind the face,
which the fire burns on; and four `wall_torch_mirkwood` on the inner faces at y 3 and y 5, two a side. **The way stays
open:** nothing stands below y 6 in the opening, so a walker and a road pass under the fire - which is what the plaza
photo shows, a green glow hanging in the arch and not a burning floor. `tools/carn_gate_arch.py` draws it, and
`docs/images/carn-gate-green.png` is the sheet: the face, a section on x 6, a plan on y 1 and the flame's two parts.
**Two ways to make the fire, and the arch is the same either way:** the pack already has `torch_mirkwood` and
`wall_torch_mirkwood`, which burn `TolkienParticleTypes.MIRKWOOD_FLAME` - a green flame - at light 10, and the piece as
drawn uses them; or a cosmetic fire block, a copy of `minecraft:fire` carrying the same green particle, that never
spreads and never hurts, which would fill the screen as a sheet of flame instead of a lattice and needs Java work. **No
template is written yet:** the owner picks the fire first. **The owner settled it on 12 December:** carry the bars
to the top to fill the gap above the screen, and call it good. So the screen now runs to the point - 8 wide at
y 11, 6 at y 12, 4 at y 13 and 2 at y 14, 60 bars in all - and the piece is written: 436 blocks in
`carndum/carn_gate_green.nbt`, every one of them a block the mod registers. The fire itself is still the mirkwood
torches and the light they throw on the bars; the cosmetic green fire block stays an option for later.

**Rows 11 and 13 are cut from the Medieval Siege Weapons Pack on 12 December.** The pack world is
`run/saves/Medieval Siege Weapons Pack`: its builds stand on a stone floor at y -61, and there are 20 of them in
pairs. **The owner picked a tower for the engine, and two fit:** `carn_siege_tower`, 9 by 28 by 19 at 80, -60, -29 -
a ladder face, a body on wheels and a hoist arm with a platform at the top, 1,636 blocks; and `carn_trebuchet`, 11 by
17 by 21 at -14, -60, -29 - the throwing arm, its counterweight and its frame, 321 blocks. **Both are repainted as they
are cut**, as the wall kit and the barn do it: every spruce, oak, jungle and dark oak part is fangorn oak, stone is
mountain stone, cobble is cobbled mountain stone, stone brick is iron stone brick, andesite is mountain stone, deepslate
is dark stone, mud brick is mountain stone brick, iron bars are morguliron bars, and the ladders are fangorn oak too.
The one block with no stand-in is the waxed lightning rod the hoist's axle is made of, eight of them, and it stays as
it is. `tools/carn_siege.py` cuts, repaints and draws both into `docs/images/carn-siege.png`.
**One build is left in the pack:** 11 by 12 by 24 at -69, -60, -30, which carries an anvil, a grindstone and a
tripwire - so it reads as a field workshop and not as an engine, and it has no name yet. The rest of the pack is ladders,
planks, gates and small frames, and none of them is a piece the city needs. **Not seen in a world:** both templates are
written and no block is placed.

**Row 14 is cut from the Medieval Tower Pack on 12 December.** The pack world is
`run/saves/Medieval Tower Pack (Templario)`, and it holds four towers within z -151 to -202: 11 by 32 by 11 at -126, 64,
-151; 13 by 32 by 13 at -127, 63, -202; 9 by 25 by 9 at -125, 64, -183; and 9 by 22 by 9 at -125, 64, -167. **All four
end the same way:** a stone body, an open stage with windows, a small eave that overhangs, and a pitched wooden roof with
a spire and a torch at its point. **None of them is a flat crenellated crown**, so none of them replaces row 5. The 9 wide
one is the size of `carndum/wall_tower`, and its top 9 courses are cut as `carn_tower_roof`: 9 by 9 by 9, 80 blocks - the
eave, the four slopes, the spire and the torch. **It is repainted as it is cut:** spruce and oak parts are fangorn oak,
stone brick is iron stone brick, cobble is cobbled mountain stone, and the torch at the point is a mirkwood torch.
`tools/carn_tower_roof.py` cuts, repaints and draws it into `docs/images/carn-tower-roof.png`. **The owner's choice:** the
crown of row 5 closes a tower flat, and this roof closes it pointed; both sit on the same 9 by 9 top and only one is
needed. **Not seen in a world:** the template is written and no block is placed.

**Row 15 is the cloth for row 8, drawn from the owner's second command on 12 December.** The six patterns are
a yellow straight cross, red bricks, a blue flower, a yellow flower, a yellow border and a red triangle top, and they
sit in `carndum/carn_dragon_banner.nbt` as one `minecraft:red_banner` with the list under the block entity's
`patterns` key, read back all six. **The second flower hides the first:** both are the same pattern, so the yellow
flower is laid over every cell the blue one covers and no cell is left blue in a world. **Two of the six also sit on
red:** the red bricks and the red triangle top draw in the cloth's own red, so they show only where they fall on the
yellow cross and the yellow border. `tools/carn_dragon_banner.py` writes the block and draws
`docs/images/carn-dragon-banner.png`, a 20 by 40 reading of the six names and not the game's own textures. **Row 8 is
still the pole and the wings**, 5 by 5 and 14 high, and this banner hangs on it or stands beside it. **Not seen in a
world:** the template is written and no block is placed.

**Row 16 is the small stand the dragon banner goes on, built on 12 December, and the cloth is the row above it
untouched.** A banner on a wall needs a wall; a standard at a gate or beside a road needs none, so the stand is its own
footing: a 3 by 3 plinth of cobbled dark stone round a dark stone brick floor, a four-course pole - a chiseled band, two
courses of brick and a smooth dark stone cap - and the banner on the cap, 14 blocks in all. `tools/carn_banner_post.py`
builds it, takes the six patterns straight out of `tools/carn_dragon_banner.py` so the two cannot drift, and writes
`carndum/carn_banner_post.nbt`, read back with all six patterns on the banner. **It works inside the game's own banner
code**, as the first banner does: the cloth draws two blocks tall from its one block, so the piece is 3 wide, 6 high and
3 deep in its file and stands 7 high in a world. `docs/images/carn-banner-post.png` draws the front, the side and the
post from above. **Row 8 is still the pole with the red wings**, 5 by 5 and 14 high, and it is a bigger piece than this
one. **Not seen in a world:** the template is written and no block is placed.

**Row 10 was the owner's own chain post, built in a world on 12 December and cut from it the same day: 1 by 2 by 4,
6 blocks. It is cut again on 13 December, and `tolkienmobs:chain_fence` is the piece now.** Each end is two `wall_morguliron` stacked, so the post stands 2.5 blocks and reads as 3, and two flat
`minecraft:chain` blocks run between the ends at y 1. The height is the point: a walker is 1.8 tall, so a chain at 1.5
between walls of 2.5 is a barrier that cannot be walked through and cannot be stepped over, and the chains are
decoration as well as a fence. It lays along a road edge and repeats end to end, so a longer barrier is more of the
same piece. **The states are written, not left to the game:** each lower wall carries `up=true`, so it draws as a column
and not as a capped post under the wall above it, and each chain carries `axis=z`, so it lies flat along the run.
The piece file, `tools/carn_chain_post.py` and `docs/images/carn-chain-post.png` are removed, because the block needs
no template. **The first cut was two posts five
apart with three chains**, and the owner's design replaces it: stacked walls stop a walker, and one flat span keeps the
piece small. **Not seen in a world by me:** the piece is the owner's own test, and the template is written and not
placed by this project.

**The city now has its own green fire: `tolkienmobs:campfire_mirkwood`, built on 12 December from the owner's
green textures.** The flame a player sees is a texture on the model, so the mod's campfire keeps the game's own campfire
model and swaps only its fire texture, its lit log texture and its item icon - the three files are the owner's, from
`Reference/soul fire green`. The one thing the game does in code is the ember a lit campfire throws up, and
`TolkienCampfireBlock` throws the mod's `mirkwood_flame` particle there instead of the game's lava, so the embers are
green too; the water, the shape and the crackle are the game's and are unchanged - **but not the cooking, which the block
entity does and this block no longer carries** (the crash note below says why). It burns at light 10, the
same as the mirkwood torch, drops itself, and sits in the mod's tab beside the fireplace. **The brazier post now uses
it** in place of the soul campfire: `cobbled_dark_stone`, `morguliron_bars`, a `hopper`, then `campfire_mirkwood` with
`lit=true`. **Row 9 is built on 12 December at `carndum/carn_brazier_post`**, and the owner keeps the template as it is:
nothing in it was changed again. **It is made the way the game makes its own campfire:** a stick arch over a log bed with a `torch_mirkwood`
where the coal sits, so the recipe is `" S "`, `"STS"`, `"LLL"` with `minecraft:stick` and `#minecraft:logs` beside it.
**Not seen in a world:** the block compiles and its files are in place, but no client has drawn it, so the green flame on
a lit campfire is the first thing to look at.

**Row 6, the wall arch, is built on 12 December: 16 wide, 12 high and 4 thick, 468 blocks.** It is the last big
piece on the list, and it was checked against `carn_dum_wall_run` before it was drawn, by reading that template rather
than by eye. **The depth:** the run is 6 deep in its file, but its dressed line is 4 - the outer string course at z 1 and
the shell at z 2 and z 4 - so the arch's four courses sit on the run's z 1..z 4 and its faces meet that line. **The top:**
the run's continuous top course is y 11, with its merlons standing 2 and 3 courses above it, so the arch's capstone is at
y 11 and a wall walk passes over it without a step. **The spring:** the run carries a full-depth band at y 7, and the arch
springs there on a chiseled impost, as the green gate springs on its own band. **The span:** the run's bay is 6 columns -
a merlon at x 0, 6 and 12, so its 18 columns are three bays - and 16 is two bays and 4, so the arch is a span between two
runs and not a repeat of one; its 4-wide piers leave an 8-wide way, the same 8 the green gate opens.

**The style is the arches already built, in the wall's stone.** `carn_gate_green` gives the courses: a cobbled footing, a
chiseled impost where the arch springs, a point that closes one column a course, and a chiseled capstone over the whole
width; the `archways` photo is why those arches are tall and pointed. The stone here is `mountain_stone_bricks` with
`cobbled_mountain_stone` and `chiseled_mountain_stone_bricks`, because the wall runs are mountain stone - the gate's
courses in the wall's own colour - and the four `wall_torch_fangornoak` match the torches the runs already carry.
`tools/carn_wall_arch.py` builds it, runs the four checks, and draws `docs/images/carn-wall-arch.png`: the face, a section
on a pier, the plan, and the run's own section with y 7 and y 11 marked. **Not seen in a world:** the template is written
and no block is placed, so the join at a real run's end is the first placement's to say.


**Row 5 is cut from the owner's command block on 12 December, and the crown is the choice over row 14.**
`tools/carn_tower_crown.py` carries the owner's 41 commands as its source and runs them in order on a 9 by 9 by 4 box:
a floor of dark stone bricks, a 32-cell border, 16 merlons one course above it - one every other cell on all four
sides, corners included - a dark stone brick slab capping each of the 12 side merlons, a cobbled dark stone wall on each
of the four corners, and a morguliron bar above each wall. That is 117 blocks in `carndum/carn_tower_crown.nbt`.
**One command is drawn a second way.** The floor border was `fill ~1 ~-2 ~1 ~9 ~-2 ~9 polished_blackstone_bricks
outline`, and on a box one course tall every cell is on the edge, so `outline` took the whole plate and the tile floor
never showed. The border is four runs here - two long sides and two short ones - so the tiles show inside it, 49 of the
81 floor cells. **The corner is a post and a bar, 2 above the deck, and not the 24-high spike:** a 7 by 7
`carn_plaza_spire` would cover the merlons, so the two do not go together. The palette is the mod's own: deepslate tiles
are `dark_stone_bricks`, the slab `slab_dark_stone_bricks`, polished blackstone bricks `smooth_dark_stone`, the wall
`wall_cobbled_dark_stone`, and the bars `morguliron_bars`, all checked against `TolkienBlocks` before the file is
written. `docs/images/carn-tower-crown.png` draws the front, the side and the crown from above. **Not seen in a world:**
the template is written and no block is placed.

It is placed as `/place template tolkienmobs:carndum/carn_street_gallery`,
`tools/carn_street_gallery.py` holds the commands, and `docs/images/carn-street-gallery.png` draws it.

**Rows that left the list, and why:**

- **`carn_watch_tower`** is not a piece of its own: `carndum/wall_tower` gives the 9 by 9 shaft and row 5 gives the crown.
- **The tall stone house** of `west` is `carndum/carn_town_house_a` and `_b` for the body, with row 5 for its top.
- **`carn_house_timber`** is cut: `carndum/carn_house_timber_a`, `_b` and `_c`, three storeys.
- **`carn_plaza_spire`** is built: `carndum/carn_plaza_spire`, 7 by 7 and 24 high.
- **`carn_dragon_standard`** is closed on 12 December, and rows 15 and 16 carry it: the standard a player sees is the
  owner's six-pattern banner on `carn_banner_post`, 7 high in a world. The wings were a reading of the gallery photo,
  and the banner block draws its own cloth, so there is no second piece to cut.
- **`carn_dum_boardwalk`** is the owner's own file, piece 15 of the old list, and needs nothing.
- **The six road pieces** are the owner's own cut files in `carndum/`, and `carn_road_arch` is gone.
- **Three of the old nine are cuts, not builds:** `carn_dum_bridge` is the long span, `carn_dum_wall_gate` is the plain
  arch piece 3 stands in, and `orcs/orc_battle_ram` is the near piece for row 11.

**Not seen in a world:** none of the twelve is built, and no photo has been set against the pads' ground.

**Carn Dum, 12 December 2026: Urugarth's gatehouse opens south, toward the ring's gate.** The gate's own file draws
its passage on its low-z face, so unturned it opens north, away from the pad's ring gate at 4,189, -7,696 - the way a
walker comes onto the pad. It is a line of its own on the gate key now, at 4,156, -7,820 turned half about, so
`Sites.curtain` lays it and the pinned path leaves it alone: the turn keeps the same 56 by 19 box on the front row,
and the passage opens on the box's south face. It also takes its height from the ground under it now, where the pin
still read the old drawing's 104. **Not seen in a world:** compiled only.

**Angmar, 12 December 2026: the map sets the plan of record for Malenhad, the road and the counts.** Read off
`Angmar_topographic_map.png` from the wiki, not from a world. Three things follow from it.

**Malenhad is six times its rectangle, and 331 deep, not 600.** The fen is `ArdaDistricts`' one rectangle of 181 by 161 round the two pins, and the map draws it far larger: 550 by 600, from Fasach-Larran in the west to Gorothlad in the east, and from the valley under Balchorth down to Ram Duach. Only **550 by 331 fits**: `x 3,500..4,049` by `z -7,290..-6,960`, **181,500 columns** against today's 29,141, **6.2 times**. Two things set that. The shelf's south foot is at z -7,293, and north of it the ground is the pads' 140 and not the fen's 82 to 86. Aughaire's north edge is at z -6,938, and the district is one rectangle with no notch. A fen 600 deep would take Aughaire's ground and climb the shelf.

**The water is 8.8%, one or two pools a chunk.** Measured on the image: in a 480 by 270 pixel sample of the fen, 8.8% of the pixels are water, in 121 pools. The median pool is 5 across, one in ten reaches 16, and the largest is 60. The pools stand about 30 blocks apart, so the dry ridges are about 25 blocks. That is **one pool every four chunks**, and no rule of two or four matches it by itself. The rule to set is **one or two pools a chunk of radius 2**: one is 10% water and two are 20%, against the map's 8.8%. The fen digs two of radius 3 to 8 today, which is up to 78% water where every pool finds a hollow.

**The river runs down the east side.** About 30 wide at `x 3,950..3,980`, from the shelf's foot at 3,980, -7,290 south to the fen's edge, **9,900 columns**, 5% of the fen. It enters under Balchorth's valley and leaves at the south-east, as the map draws it. The dark basin between Fasach-Falroid and the fen stays dry. Every column here is read off the image at eight blocks to the pixel, so none of it is a surveyed line.

**The road is the spine.** The map shows one road from Carn Dum, through Urugarth, on to imlad Balchorth, and a
second north-east through the Iron Pass to Himbar. Nothing in the tables lays either one. The first runs from the
curtain's gate at 4,319, -7,819 west to Urugarth's front at 4,183, -7,820, then south-west to Balchorth's ring gate
at 4,150, -7,405. The second leaves the same gate north-east for Himbar's gate at 4,513, -8,002. Both are **10 wide**,
not 6, because the map's streets carry 3 to 4 storey walls either side, and both carry the timber arch the gallery
draws over the road. A road is ground and a piece: the roadbed is terrain, the arches are templates.

**The counts are weighted, not even.** The map is dense at the castle and at Himbar and thin at the holds, so the
building count follows it. The rule is 45% of the flat as building ground, 20% streets, 35% yards, at an average
piece of 450 columns: **the castle town 45, Himbar 35, Urugarth 18, Balchorth 22 and Gath Wor 12 - 132 pieces**, up
from about 60. Houses stand in touching rows of 4 to 8 with 2-wide alleys between them, which is what the gallery's
lower city shows, so the same ground holds more than a plot list of separate houses would.

**Not seen in a world:** nothing of the fen, the roads or the counts is built; the map is a drawing of the game's
Angmar, and the shelf's own numbers still decide the ground.

**Carn Dum, 12 December 2026: Urugarth's front row is settled, and its yard is 70 deep.** The pins at z -7,820 are
right and the curtain moved to them. At -8,001 the row stands 151 blocks from the pad's centre against a radius of
145, on the ring wall's line; and the returns' own columns meet the front only there - 4,114..4,119 against the corner
bastion at 4,120, and 4,225..4,230 against the tower's east face at 4,230. Both returns now start at 4,114, -7,820 and
4,225, -7,820; the two north corner bastions are gone, because the front row closes those corners; and the -8,020 in
the comments is -7,820. The yard is 116 by 70, x 4,114..4,230 by -7,820..-7,750, and the barracks and stores fit it.
One thing still to set when the pieces are placed: the gatehouse's passage should face south, toward the ring's gate
at 4,189, -7,696. **Not seen in a world:** compiled only.

**Carn Dum, 12 December 2026: all four walls round the pads are walked and recorded.** The owner laid the rim at 144 round
Urugarth, the rim at 140 round Balchorth and the rim at 136 round Gath Wor, and called each one closed in. `Contours.RINGS`
holds all four now: `"carndum-himbar-ring"`, `"carndum-urugarth-ring"` (point 4,284, -7,751, gate 4,189, -7,696),
`"carndum-balchorth-ring"` (4,280, -7,580, gate 4,150, -7,405) and `"carndum-gath-wor-ring"` (4,620, -7,660, gate
4,515, -7,470), each inset 2, seven courses high and three thick, arched, with a stair up each side, a crown of stairs,
towers and the four stones. What the log said: 2,130 columns at 144 with 9 towers, 2,182 at 140 with 10, and 2,315 at 136
with 10, and each line closed on itself with no cut. Gath Wor's 15-column finger at 4,400..4,407 by z -7,714..-7,709 did
not show in the laid wall, so the leg rule had nothing to take there. **The three new records have not been laid from the
code yet** - the walls in the world stand from the owner's own commands. No chunk clear was made for them: a recorded ring
reads the generator's own ground for its foot, so walking into its window lays the same courses over the hand-laid copy.
**Not seen in a world:** compiled only; no ring has stood from the three new records.

**Carn Dum, 12 December 2026: Balchorth's 140 shelf ends at its pad, and Gath Wor's is already a pad.** Checked before
either wall was walked. Balchorth's flat joins a 140 contour band at its north tip, and the band runs six hundred blocks
north and east past the town's north side: a ring at 140 would walk the band (1,639 rim columns in the probe, and more
outside the window). `ArdaMap.CARN_LEG_CUTS` has a fourth row, a barrier across the band's neck, x 4,080..4,143 by
z -7,700..-7,673, held two courses down; the box stops short of the pad's floor east of x 4,143. On the cut dump the pad's
rim is 822 columns, closed, no cut, none of its disc left out. Gath Wor's 136 shelf needs no cut: 850 rim columns, closed,
and one 15-column finger at 4,400..4,407 by z -7,714..-7,709, which the leg test takes. **Not seen in a world:** compiled,
probed and drawn only. The chunks under Balchorth must be cleared before its wall is laid, because the world holds the old
ground.

The working state of the campaign, written so a session picking this up cold does not have to guess. **Read this first**,
then `docs/chapter-two-state.md` for the chapter being walked and `docs/chapter-three.md` for the one after.
`docs/HANDOFF.md` is the long history - how each thing came to be - and `docs/arda-roads.md` the road design.

**Carn Dum, 11 December 2026: a ring no longer cuts its own side for a hole's loop.** The new note came back from the
run: "58 columns of rim were cut off as a leg". The rim east of Urugarth also runs round a raised rock in the 144 shelf,
so the walk leaves the ring, walks the hole's loop and jumps back, and the jump's two ends stand three blocks apart. The
leg test took that for a leg's mouth, and the cut took the ring's own east line with the loop - the 37 column gap the
owner sees. `Contours.spur` now cuts only where the walk steps from the mouth to the far side one column at a time. On the
probe dump the ring keeps all 774 rim columns where it cut 56. **Seen in a world, 11 December 2026:** the owner laid the
ring again at 144 and called it closed in. The chat read 2,130 columns and "the whole rim walked and closed on itself",
with no note of a cut; the old run cut 58 columns and built 1,993. The one warning was 15 columns left alone where the
ground under them is gone, which is the rule from the same morning.

**Carn Dum, 11 December 2026: a ring says how far its walk got.** The 144 ring round Urugarth left a stretch of its own rim
unwalled - 37 columns on the east side, read from the save - and the chat still said the rim "walked and closed on itself",
because that phrase only echoed the word `round`. The message and the trace now report the walk: how many of the rim's columns
it reached, where it met itself, or how many columns a leg's cut took. Read the note on the next run before changing the walk.
**Seen in a world, 11 December 2026:** the note printed on the owner's run and said the whole rim was walked and closed.

**Carn Dum, 11 December 2026: a wall stands on the world's ground, not one block of it.** The 144 ring round Urugarth
did not close; its trace walked the whole rim and closed on itself, and the wall still stopped short. The cause was the rule
added that morning: a column whose ground was taken away is left alone, and it read the single block at the traced foot.
Where the fort had swept its own doorways and yard clear, that block was air, so those columns were left out. `Contours.lay`
reads the world's surface height at the column now, so a build, a fill or a swept doorway is ground the wall stands on, and
only a column whose ground really is gone is left alone. A lay that still leaves columns out says how many in the log.
**Not seen in a world:** compiled only; the ring has to be laid again.

**Carn Dum, 11 December 2026: Urugarth's second leg is cut, and the castle's wall has a reason in the log.** The ring the
owner laid at 144 east of Urugarth walked a band ten to fourteen blocks wide twice over, because east of x 4,300 the 144
ground is not a flat but a wandering contour band three hundred blocks long. A third row in `ArdaMap.CARN_LEG_CUTS` holds
that 144 ground two courses down inside x 4,300..4,760 by z -8,350..-7,600, and the probe says 0 columns at 144 are left
there. The shelf sheets carry the row and are drawn again. The castle's curtain did not stand after the box was cleared
and said nothing: a recorded line the ground will not give a rim to was skipped in silence. `Sites.contours` now logs the
line's name, its level and the trace's reason, so the next login says what is wrong. **Not seen in a world:** compiled,
probed and drawn only.

**Carn Dum, 11 December 2026: Urugarth's leg is cut too, and the shelf sheets carry both.** The owner walked the cut
Himbar shelf and the ring closed at the neck, so the same cut went in for Urugarth's 144 shelf, whose arm runs 11 to 19
blocks wide from z -7,958 north to -8,140. Both are one table now, `ArdaMap.CARN_LEG_CUTS`, read by `carnLegCut`: a
column standing at the arm's own level inside the bounds is held two courses down, and every other column is left alone.
The probe says 0 columns at either level remain inside either arm. `tools/carn_shelf_sheet.py` carries the same table, so
the base, pads and now sheets and the crag sheet show both cuts; the box is cleared again. **Not seen in a world:**
compiled, probed and drawn only; the Urugarth cut has not been walked.

**Carn Dum, 11 December 2026: the Himbar leg's ground is taken away where the code reads it.** The owner cut a notch in
the shelf's northern arm and the ring laid a span across it, because the rim is read from the ground the drawing makes
and never from the world's blocks. The arm is the leg: 148 runs from 4,526..4,588 at z -8,030 to 4,199..4,222 at
z -8,260, and the ring walks up it and back. `ArdaMap.carnLegCut` holds the shelf's own top two courses down at 146
north of z -8,032 inside x 4,100..4,620. The probe says 0 columns at 148 remain north of -8,032, where the arm was; the
shelf went from 55,141 columns and a 2,700-column rim to 44,216 and 1,554. The box is cleared again so the new ground is
made. **Not seen in a world:** compiled and probed only.

**Carn Dum, 11 December 2026: a wall stands only on ground.** The owner took a 4 to 8 block notch out of the Himbar shelf to
test the ring, and the ring laid a span across it with stone hanging in the air. The rim is read from the drawing's own
base height and never from the world's blocks, and the wall's foot is set to that same height, so a notch dug in the
world moves neither. `Contours.lay` now leaves a column alone when the block under its foot is air, and takes the wall's
own stone back out of the air above it, so a notch in the shelf stays a notch in the wall. **Not seen in a world:** compiled only.

**Carn Dum, 11 December 2026: the builds are back on, and the box holds plain ground.** `Sites.BUILDS` is true again, so
walking into the cleared box lays the chapter from its records: the curtain, the ring, the plots, the scenery, the roads
and the city dressing. The switch stays for the next time the ground is wanted on its own.

**Carn Dum, 11 December 2026: the builds stand down, and the box holds plain ground.** The owner asked to see the terrain
on its own before anything is raised again. `Sites.BUILDS` is false, so the whole building pass returns early - the
terraces, the curtain, the contour lines and rings, the plots, the scenery and the standing stones - and the roads that
begin on a chunk load and on the server tick wait with it, and so does the city dressing. The box is cleared again: 5,690
chunks out of x 3,536..4,927 by z -8,928..-7,265, 40.4 to 17.6 MB, `run/chunk-trim-backup/20261211-085425/`, and
`contour_marks.dat` is out (`contour_marks-before-20261211-085425.dat`) so the walls lay again on the day the flag goes
back. Walk in and the ground is the drawing's own: no walls, no gates, no towers, no camps, no roads. **Not seen in a
world:** compiled only.

**Carn Dum, 11 December 2026: the ring round Himbar is recorded, and the world is cleared to make it.** The owner laid
the wall round the 148 rim with `/tmwall round` and called it good, so its numbers are now the first entry in
`Contours.RINGS`, `"carndum-himbar-ring"`: the point 4,424, -7,809, level 148, inset 2, seven courses high and three
thick, a gate seven columns wide at 4,501, -7,824 under an arch with a stair up each side, a crown of stairs, towers, and
four stones. `Sites.rings` stands a recorded ring in one pass when the owner walks into the 1,024-block window its point
is read in, once a world by `ContourMarks`, and finds its towers for a wall that closes. The ground under it is cleared
again - 6,308 chunks out of the same box, 42.9 to 17.6 MB, `run/chunk-trim-backup/20261211-042035/` - `contour_marks.dat`
is out (`contour_marks-before-20261211-042035.dat`), and the castle is out of `sites.dat` again (61 to 60,
`sites-before-20261211-042035.dat`), so the curtain, the ring and every site stand from the record on the ground the seed
makes. **Not seen in a world:** the ring is compiled, not walked.

**Carn Dum, 11 December 2026: the ring's leg and its third tower are fixed from the rules.** The owner walked the ring
and saw two things wrong. **A leg branched off it** near 4,539, -8,034: the 148 edge carries fingers, and a finger wide
enough to survive the inset leaves a loop of rim out and back, so the wall ran down it and back and read as a leg.
`Contours.spurs` cuts such a stretch: where the ring comes back to within 4 blocks of a column 8 or more before it and
stands 6 or more from the middle of that mouth, the mouth's two columns are kept and the few between them laid, so the
ring closes across the finger. **A third tower stood partly across the gate**, found by the hundred and landing between
the two beside it: `towerSpots` now keeps the gate's front clear to that same distance, read round a wall that closes.
A plain ring is cut by nothing, checked on a drawn rim in a scratch script. **The box and the mark are cleared again** so
both are laid from the record: 4,572 chunks out of the same box, 35.8 to 17.6 MB, `run/chunk-trim-backup/20261211-061456/`,
and `contour_marks.dat` is out (`contour_marks-before-20261211-061456.dat`). The castle was already out of `sites.dat` on
the 04:21 clear and the ground rules did not change, so it was not dropped again. Walk out of the gate to see both.
**Not seen in a world:** the cut and the gate's tower spacing are compiled and checked on a drawn rim, not in a world.

**Carn Dum, 10 December 2026: where the day left it.** Three things changed in one day, and the world holds all of
it in the clear below. **The gate's way** is a cut of the shelf's own ground: one course off the lower half of each
two-course terrace, the gate's five blocks at the wall fanning to 49 at its foot 96 blocks out, never raising ground.
It leaves the first four blocks at the gate alone. 1,968 of its 3,684 columns are cut by a course, and the steps down
of two courses fall from 223 to 8. **The curtain wall's gate came out crooked** and the owner saw it: the way's cut
notched the rim at 152 that the wall is traced along, the trace erodes that rim by two, the notch grew, and the wall
bent round it. With the four clear blocks the rim the wall walks is 218 columns before and after the way and none of
them moved. **The four lower pads are one height each and four courses apart** - see the section below.

**What the world holds now.** The box is clear as of 11 December, and the numbers are above: 6,308 chunks out of
x 3,536..4,927 by z -8,928..-7,265, no `contour_marks.dat`, and 60 records in `sites.dat` with the castle's gone. The
cleared chunks make the new ground from the seed, so the curtain, the ring and every site lay again from their numbers
when the owner walks to them. The world must not be opened on a build older than the one that holds the ring.

**To pick it up.** Walk out of the gate and look at three things: the wall and its gate arch (straight rim, 7 courses,
3 thick), the way's steps (one course each, the gate's threshold still 152), and the four pads' flats (152, 148, 144,
140, 136, each one level). Anything the owner calls wrong is fixed from the rules and then the box is cleared again:
`py -3 -P tools/chunk_trim.py --world "run/saves/Chapter 2" --box 3536,4927,-8928,-7265 --dimension tolkienmobs/arda
--apply`, then `tools/sites_drop.py` for the castle and the wall's mark moved out.

**The pads a wall can be run round, 10 December 2026.** The owner asked for one height on each pad so a wall can stand
round each, four courses apart down the line: the castle 152 as it is, Himbar 148, Urugarth 144, Balchorth 140,
Gath Wor 136. He asked for two more things with it: each shelf is one uniform height, and the long trailing arms of
the lower pads go - the bits he circled on `carn-dum-shelf-pads.png`.

- **One height a shelf.** A lower pad's own outline is filled to its top where the drawing is lower and cut to it where
  the drawing is higher: `ArdaMap.carnFlatTop` answers the pad's top where its outline covers a column, and
  `carnShelfGround` fills to it. The tool mirrors it as `flat_top_field`. Balchorth and Gath Wor read 100% of their
  outline at their top, Urugarth and Himbar about two thirds - the rest is the town's own 152 and the rim stair down
  from it, which has to stay.
- **The trailing arms are gone.** A lower pad's outline keeps to its own radius outward: the bays the wander cuts into
  it stay, the arms it throws out do not. The castle's pad is not capped, because its outline is the town's own rim and
  the rim stair is read from it.
- **The town is not a lower pad's to cut.** With the pads four apart, a bank reaching under the town cut the gate's
  threshold by two courses; `carnFlat` leaves the town's own ground alone now.
- **The rim stair is a floor everywhere.** `carnShelfGround` used to skip the stair when no cut applied, and that is how
  the gate's threshold fell. It is `max(min(made, cut), stair)` now, so the join from 152 down to a pad is never a wall.
- **What it raises:** 1,306,050 columns, x 3,563..4,951 by z -8,898..-7,300. The sheets are drawn again from the rules
  and name the new levels: `docs/images/carn-dum-shelf-pads.png` and its three siblings.
- **One command rings a shelf.** `/tmwall round <from>` closes the wall on itself: it stands before the point and takes
  that one point, so there is no second point to type. It walks every column of the rim that point stands on, in the order
  the rim runs, so the wall is unbroken all the way round. The window is read round the point until the ring is closed
  inside it - not until the whole shelf is, which a ring's shelf is far too large for - and a rim that runs past 1,024
  blocks from the point is refused rather than cut at the window's edge. The walk turns into a
  part of the rim two cells thick and back out, so no column is left out and none stands twice. A ring stands no towers
  on its ends, which stand side by side: its towers keep to the hundred from the first column and either side of the
  gate. On Himbar's 148 rim that is the 2,109-column ring that two arcs could only close with two commands. The second
  point and the via point are then not read. Checked against the sheet's own ground, not in a world.
- **Still parked, not built:** walls along each pad's own rim. Himbar's ring is recorded now; the other pads' walls are
  still to walk.

## Still open

**Pick up here, 13 December 2026: the chain fence is finished and cut, and Carn Dum's shelves have a plan.**
`tolkienmobs:chain_fence` is a block now, and the owner walked round a pair and a line of posts: the piece, its tool and
its drawing are gone and row 10 of the build table carries the block. **The five shelves have a plan in
`docs/carn-dum-shelves.md`:** 132 pieces over five shelves, 1,000 columns of flat to each piece, and every piece's
footprint read from its own `.nbt`. **Himbar has its plots and Urugarth has its rows.** The castle town, Balchorth and
Gath Wor have their ground, their pieces and their footprints, and no rows. **Nothing is placed:** no piece of the plan
has been laid in a world.

**The next acts, in this order:**

1. Rows for the castle town - 45 pieces, the densest shelf, with its 6 street galleries and 4 point arches.
2. Rows for Balchorth (22 pieces) and Gath Wor (12). Gath Wor's wall gate at 56 by 19 is what sets its only row.
3. The two roads laid as ground, 10 wide, with their 28 point arches, and then the curtain.
4. A shelf placed one row at a time, from its rectangles, and looked at before the next row.

**Two things to settle when the rows are written.** Urugarth's yard takes 84% of its ground as building ground, against
the rule's 45%, because a hold is a walled yard and takes none of the rule's 35% yards. And its third storehouse stands
beside the gate, outside the front row. If a hold must keep a street of 20%, one barracks moves outside the ring and its
count falls by three units.

**Where the work is.** `docs/carn-dum-shelves.md` holds the plan and Urugarth's rows, and
`docs/images/carn-dum-urugarth-rows.png` draws those rows on the yard's ground. `tools/carn_himbar_plan.py` and
`tools/carn_himbar_plots.py` are the Himbar pass the rows follow, and `tools/carn_urugarth_plan.py` draws
Urugarth's sheet. The yard's own numbers and the ring's gates are in
this file's 12 December entries. **All of it is committed and nothing is pushed.**

**The Carn Dum ground was cleared on 13 December 2026, so it generates again from the same seed.** Twelve region
files came out of `run/saves/Chapter 2/dimensions/tolkienmobs/arda` - `r.7.-17` to `r.9.-14` - each with its
`entities` and `poi` twin: 33 files, x 3,584..5,119 by z -8,704..-7,169. That is the five shelves, the roads
between them and the wall's own run over the region's edges, which the first clear of five regions left standing.
**The first clear is copied to `run/carn-dum-region-backup-2026-12-13`** (its 15 files and the two flag files, 23 MB).
**The second clear is not copied,** by the owner's ask: the only thing that had generated between the two was the
castle.

**The wall flags came out with the ground, 13 December 2026, and the five that a run wrote back are out again.**
`contour_marks.dat` held the five Carn Dum lines as already stood - the curtain and the four rings - and a line written
there is never laid again, which is why the walls do not come back on cleared ground. Those notes came out at 03:31,
and with them the seven wall records in `sites.dat`: the three palisade pieces, the wall gate, the wall run, the wall
corner and the tower. The run that ended at 04:11 then stood the rings on the old ground - `Contours` logged a wall
five times, 33 to 103 columns left alone where the ground under them was gone - and wrote all five lines back, and the
clear that followed took those chunks. So the ground is new and the marks were not: the 04:23 run loaded it and laid no
wall. The five lines came out again at 04:40, and the file before that write is
`run/carn-dum-region-backup-2026-12-13/contour_marks-before-20261213-0440.dat`. `sites.dat` still holds no wall
record. **In the world:** walk near each ring and the pass stands it again; nothing is laid from this desk.

**Every other record of a build on that ground came out too, 13 December 2026.** 39 records left `sites.dat`, which
is every record whose centre is inside the cleared box: the castle, the bridge, the barracks, the storehouse, the
tower, the hold mouth, Himbar's 23 plot houses and its 2 farms, the palisade pieces, the orc pieces and the barrow.
15 records are left and all of them stand outside Carn Dum: the three camps, the troll caves, Weathertop, the
village, the wood's two and Gundabad. The file before the clear is `sites-before-the-build-clear.dat` in the same
backup folder.

**The castle is scenery, so a cleared record does not keep it away.** `Sites.scenery` raises each building of the
world's own list when a player comes near its pin, with or without a record, and Carn Dum's castle is on that list.
Himbar's plots are laid by the same pass (`plots`). A base that has neither means a change to that list, not a file
deleted from the save.

**The shelf floors are cut to their pads, 13 December 2026.** The wall is laid on the edge of the ground at its own
exact level (`Contours.trace`), so a hill left standing inside a pad is an island of that level, and the wall reads
the island's edge and runs inside the shelf instead of round its rim - what the owner met on Gath Wor's 136 and
Balchorth's 140. `ArdaMap.carnShelfGround` filled a lower pad's flat where the drawing was lower but only cut it
where the shelf's own mass was kept and dry, so a hill the fill never reached stood on. The pad's flat is now the
ground itself inside its outline: fill where the drawing is lower, cut where it is higher. The town's own ground
and the shelf's water are left alone, and `carnMound`'s terraces still come last, so the terrace build stands. The
mound's east flank also came in from 4,257 to 4,235, because Balchorth's rim wanders in to about 4,251 and the
flank's foot met it.

**Gath Wor's bank's south edge comes in to -7,492, 13 December 2026.** The owner's look in a world showed the bank's
foot still on the path round the shelf's rim at z -7,472 to -7,476, with the ring's turn cut off there. The south
edge came in twelve, from -7,480 to -7,492, so the edge path keeps sixteen blocks of flat to itself. **Verified:**
`compileJava` exits 0, and `ardaSample` at x 4,496 reads 137 at -7,520, the 147 crest at -7,510, and 136 again from
-7,490 out to the rim. **Not seen in a world yet.**

**Balchorth's mound moves ten blocks north at its first length, 13 December 2026.** The owner saw the hill's south
end come in ten blocks as the wrong end: the ring still walked round the mound's own face on the side the wall needs,
so the hill stands ten north of where it was drawn and has its first 183 rows back - the box runs -7,614 to -7,432,
where it ran -7,604 to -7,422 - and the five terraces' bands move with it. **Verified:** `compileJava` exits 0, and
`ardaSample` reads the four bands at -7,610, -7,580, -7,550 and -7,530 at 144, 150, 156 and 162, the 168 crest from
-7,500 and the fall back to 140 by -7,430. **Not seen in a world:** the ground has not been made again since, and
any front the owner built on the old band rows will sit ten rows off the new ones.

**Gath Wor's bank gets the mound's treatment, 13 December 2026: its north end comes in and its sides are eased.** The
wall's own columns stood on the bank's north foot at radius 85 from the pad's centre, where the rim runs at 145 to 155 -
the same bay the mound gave at its south end, which the owner called fixed after the ground was made again. So
`CARN_BANK_NORTH` came in from -7,531 to -7,521, its north face is a slope over the ten rows to the crest instead of
four, no row of it stands at the pad's own 136 - its foot is one course above the pad - and its sides fall eased over
their own width. **Verified:** `compileJava` exits 0, and `ardaSample` reads 136 at 4,496,-7,530 (the yard behind the
hold), 137 at -7,520 and 147 at -7,510 on the bank's own line, with 136 either side of it at 4,440 and 4,550. **Not
seen in a world:** the ground has not been made again since.

**The two hills come in off the shelves' rims, and the mound's sides are slopes now, 13 December 2026.** The wall's own
columns, read out of the save, stood on Gath Wor's bank at radius 84 from the pad's centre where the ring runs at 145 to
155, and round Balchorth's mound's foot: both hills' feet met the pad's rim, so the ring's walk followed them. The
owner's move, tried before the rings are changed: **`CARN_BANK_SOUTH` came in from -7,450 to -7,480**, so the bank's
whole foot stands inside the 136 flat, and **`CARN_MOUND_SOUTH` from -7,422 to -7,432**, because Balchorth's rim
wanders in to about -7,429 at the mound's east end. **The mound's sides are no longer a sawn block:** each falls from
the terraces to the pad over its own width - 36 blocks west, 14 east - and meets the pad at the box's edge, eased, so
it reads as a hill; the south end eases to the pad over the rows it has left. **Verified:** `compileJava` exits 0, and
`ardaSample` reads 136 at 4,496,-7,470 and 140 at 4,235,-7,530 where the east flank meets the pad. **Not seen in a
world:** the ground has not been made again, so the wall's line is not seen yet.

**Balchorth's mound moves four more north and comes thirty blocks further west, 13 December 2026.** The owner saw the
ring's walk take the hill's south-east corner - the wall's own columns stand at x 4,235 to 4,243 by z -7,432 to -7,441,
four of them within two blocks of the box - so the wall closed round the mound and left it walled in, and the hill read as
a small ridge he called unusable. The box runs -7,622 to -7,440 for the same 183 rows, and `CARN_MOUND_WEST` came out
from 4,134 to 4,104, so the hill is 30 wider and its west flank falls over 66 blocks. The east gained nothing: the ring
runs at x 4,237 to 4,251 down that side, so its foot stands four blocks off the box as it is. **Verified:** `compileJava`
exits 0, and `ardaSample` at x 4,195 reads 144 at -7,619, 150 at -7,592, 156 at -7,565, 162 at -7,538 and the 168 crest
at -7,511, with 152 at 4,134 and 140 at 4,104 on the west. **Not seen in a world:** the ground has not been made again
since, so the wall's line past the new corner is not seen yet.

**The curtain is set off from its own middle now, 13 December 2026, so the whole wall stands in one pass.** The four
rings are asked for from the point each one stands on, at a reach of 1,024 blocks, so a player who walks onto a pad
sets its ring off. The curtain was asked for from the two points its line is walked between, inside the pass's own 64
blocks: a 136 by 130 box on the crag's north side at 4,339..4,475 by -8,185..-8,056. So its wall waited for a walk to
that one side, and the owner walked the rim's whole perimeter before it appeared. `Sites.contours` reads the line's
middle now and asks the same 1,024 blocks a ring is asked, so any approach to the crag sets the wall off and it stands
in one pass. `Contours.lay` already makes each column's chunk as it lays, so no column waits on the player's loaded
ground. **Verified:** `compileJava` exits 0. **Not seen in a world:** no pass has run since, so the wall standing on
one approach is not seen yet.

**Walk the pins again before the first row.** Every height in this file and in `docs/carn-dum-shelves.md` was read
from the old chunks. The regen gives the same hills back only if the seed and the mod's terrain code are unchanged,
so the first act of the next session is a walk of the pins with F3 on screen, not a placement.

**Carn Dum's five shelves have a plan, 13 December 2026: `docs/carn-dum-shelves.md`.** It divides the 132 pieces by
the rule already here - 45% building ground, 20% streets, 35% yards, and 1,000 columns of flat to each piece - and
gives each shelf its ground, its streets, its yards and the pieces it stands. Himbar's rows are already planned; the
other four shelves have their ground and their counts, and not yet their rows. **Not seen in a world:** the plan is
counts on paper, and no piece of it has been laid.

**The chain fence is a block now, 13 December 2026: `tolkienmobs:chain_fence` is a morguliron post with the game's own
chain in place of the slats.** It stands alone as a post and draws a chain to each neighbour it connects to, so a run of
it keeps a template's connection states and needs no `minecraft:chain` blocks. **The chain post is cut, 13 December 2026:** its two chains became one chain fence in their place, its posts stay the
owner's own walls, and row 10 of the table carries the block now. **Drawn on 13 December, and the chain was missing its texture:** the owner's screenshot showed the chain as magenta
bars, because this version's chain texture is `minecraft:block/iron_chain` and the model asked for `minecraft:block/chain`.
The side model asks for the right texture now, and the item is a small fence of two posts and the same chain, so the hot
bar shows a fence and not a post. The chain was a band on two crossed planes before the box: the first crossed bars were turned 45 degrees about the
run, and at eye level they were seen edge on and drew nothing. Its texture
coordinates must stay inside one 16 by 16 tile: a cut out model that asks for more fails to bake, and the game draws
it as a pink cube. Each connection draws one link of that texture at the size of a chain block's links, from the
post's middle to the block's edge, the same reach as a wooden fence's bar, so two neighbours meet in the middle of
the gap and nothing shows behind a post. The link is a small box, 3 by 3 by 8, because a flat strip vanished when
it was seen along the fence and its back face read the texture the other way round, so the two sides did not match.
The owner asked for the box after seeing rope fences that are drawn the same way. **Seen in a world:** the owner
walked round a pair and a line of posts on 13 December and said the block works well enough.
**This work is closed:** the block is the piece, and the piece, its tool and its drawing are
removed.

**Pick up here, 12 December 2026: the four pad walls are walked and recorded, and the next parts of these places come
next.** Each wall is one entry in `Contours.RINGS` and stands in the world from the owner's own `/tmwall round` command;
none has been **seen in a world** laid from its record. `Sites.rings` stands a record when a player walks into the window
of its point, once a world, written down in `ContourMarks`, and the curtain stays the first recorded line,
`"carndum-curtain"` in `Contours.LINES`. **The first act of the next session is one walk:** walk into the window of one
pad's point and see its ring stand in one pass, with no tower on its first column; then walk away and back, and see that
nothing is laid twice. After that come the next parts of the four places, which the owner will name when he picks the work
up. The open asks recorded in the 11 December review stay open: a switch for the hand box, a way to forget a stood line, a
dry-run report for a line, and a log line per flight. A new wall is one entry in `Contours.LINES` or, for a ring,
`Contours.RINGS`; `docs/commands.md` carries the grammar of `/tmwall`.

**Parked, not to be built: two ways to use the contour wall elsewhere, 10 December 2026.** The owner asked whether the
wall code could serve Bucklebury and Michel Delving, with the gate placed as a structure and the line following a tree
line or a drawn edge. The answer is recorded here so the idea is not lost, and **nothing is to be built from it until he
asks**. What the code does now: the stones are any block ids (an arch or a stair crown needs `stairs_<block>`, a slab
crown needs `slab_<block>`, and a block without them falls back to the mountain stone forms); a gate is an opening of a
given width with an arched top, not a template; and the line is always the edge of the ground standing at one level, so
it cannot see a tree line and cannot run straight. What it would take: a second front end that walks a line of points -
the roads already walk waypoints - and a gate hook that places a template at the gate point, as `towers` already does.
Bucklebury and Michel Delving are not the place to start: both lay their own pieces and gates from a plan, and neither
stands on a shelf with a rim.

**Hard-topped pads, and a way down from the gate, 10 December 2026.** The owner asked for the four lower pads to be
hard-topped with a short cliff at each edge, and for the ground in front of the gate to come down to the next pad's level
as a way rather than as blocks. A pad's bank now stands a six-course face at its outline - two courses a block for three
blocks - and climbs at the old rate beyond it; the face is not as tall as the hill, because at Gath Wor that came to
fifty-eight courses. `ArdaMap.carnWay` carries a half-round fan south from the recorded wall's gate at 4,319,
-7,819 - its column read from `Contours.gate("carndum-curtain")`, not copied - five blocks wide at the wall and 49 at
its foot 96 blocks out. The owner walked the first try, a five-wide corridor, and it read as a slot between the town's
terraces; the second, a guided apron, stood four courses proud where the hill fell away sideways. On 10 December 2026
it is a cut of the ground and no level of its own: one course off the lower half of each two-course terrace, so a step
of two becomes two steps of one, 1,968 of its 3,684 columns cut by a course and nothing raised. The first four blocks
at the gate are left alone: the curtain wall's rim is read off the ground at 152, and a cut on the gate's own nose of
it notched the rim, so the wall bent round the notch and the gate came out crooked in a world. **The chunks inside the
trim box still have to be cleared again before it can be walked** - the shelf is a generation change, and a world
already made keeps its old ground. **Not seen in a world:** compiled only; the sheet is drawn from the same rules.

**A tower fills to the ground, 10 December 2026.** The owner asked whether the placement pass could drop stone under
anything left floating, and said to wire it up. The one floating thing on a contour wall is a tower: its skirt stopped at
`TOWER_SKIRT` courses, eight, so where the rim fell away past that the tower hung. The cap and its constant are gone and
the skirt runs from the tower's base down to `made(...)` under every column of its footprint, as the wall's own columns
do. Nothing else is capped: a wall column, a step and a flight already fill to the ground. **Not seen in a world:**
compiled only.

**A recorded wall inside the hand box, 10 December 2026.** The owner asked for recorded walls to stand inside the ground
he lays by hand, and for a note like the roads keep so a laid wall is not tried again. `Sites.contours` no longer asks
`byHand` and lays its three pieces with the tower room alone skipped. The per-session set is gone: `ContourMarks`, a
new `SavedData` beside the campaign, holds the line name and dimension of every wall stood, and `stands(level, line)` is
asked before the trace, `stood(level, line)` written after the laying. A line that stood once is left alone for good,
and a new world lays it once on the first visit. **Not seen in a world:** compiled only.

**Carn Dûm's curtain recorded, 10 December 2026.** The owner called the wall good enough and asked for it to regenerate.
The command line he walked is now the first entry in `Contours.LINES`, as `"carndum-curtain"`: 4387, -8137 to 4427,
-8104, level 152, inset 2, height 7, thickness 3, via 4270, -7816, gate 4319, -7819 seven wide, arched, with steps, a
crown of stairs, towers, and the four stones bricks, mossy_bricks, smooth and cracked. `Sites.contours` stands a line
when the owner walks near it, once a world, in every world. The whole wall stands inside the ground the owner lays by
hand (x 3,500 to 4,700, z -8,200 to -6,700), and a recorded line stands there too - see the next entry. **Not seen in a
world:** compiled only.

**A wall on a narrow shoulder, 10 December 2026.** The owner's side and top views of the gate's right side show a single
column of wall where three belong, with the stair gap still beside it. `inward(...)` demanded that all three columns
stand inside the shelf eroded by the inset; on the gate's shoulder only one does, so it returned null, the stop was laid
one column thick, and the flight's own base column fell on the rim cell. It now returns the side that holds the most
columns, and every stop is thick, so the wall is three thick there and the flight climbs the wall's inner face. **Not seen
in a world:** compiled only.

**A flight's top step, 10 December 2026.** The owner's second picture of the gate flights read off the world file: the
east flight climbs 153 to 159 in six columns and meets the walk, and the west flight tops out at 157, three columns
short. The rim column the gate is named by stands at `made` 150 there, while the wall's inner face, where the steps are
laid, stands at 152, so a top step taken from the rim started two courses low. The height now comes from the first
step's own column. **Not seen in a world:** compiled only.

**A flight runs to the ground, 10 December 2026.** The owner's flight ended on top of a stone pier: it stopped at the
wall's own height, but the ground under it stands lower, so its last step was courses above the shelf. The run now goes
on until a step would stand at or in the ground - that column is laid at `ground + 1` - with twice the wall's height as
the most it runs. **Not seen in a world:** compiled only. The owner asked whether to clear chunks to test: the wall, the
crown, the towers and the flights only write blocks, so stone from an earlier run stays and reads as a gap or a stub. A
box can be cleared of the mod's own stones with `/fill <x1> <y1> <z1> <x2> <y2> <z2> air replace <stone>`, one stone per
call and under 32,768 blocks a call; a region file removed is a truer test but changes the ground itself.

**A flight comes off the wall's own columns, 10 December 2026.** The steps were counted by rim index and set at an offset
from the rim, so a bent rim or a stop that could not thicken could leave a step out. Each step is now named by the wall's
own innermost column at its stop - `stop + inward * (layers - 1)`, where `layers` is the wall's thickness there -
and the run skips a column already stepped and steps the corner of a sideways turn, so no column is
stepped twice or left out. The top step is `made + height` at the first column clear of the gate, one course under the
wall's top course, so its full half is the walk's surface; the flight ends at the column whose step would stand at or in
the ground, laid at `ground + 1`, so the bottom step meets the ground. **Not seen in a world:** compiled only.

**A flight is two wide and meets the walk, 10 December 2026.** The owner stood at his gate and found the flights one
column against the wall, with steps missing and the top a course under the walk. `Contours.STEPS_WIDE` is 2: a flight is
two columns wide, standing out from the wall's inner face. Its courses are counted from the wall's own foot at the rim
(`made` at the stop) and not from the ground under each step, so the top step is level with the walk. The stone under each
step runs down to the ground under that column, so no stair stands on air. The flight still faces up itself, one course
a column, toward the gate. **Not seen in a world:** compiled only.

**A tower opens its own door, and the flights come last, 10 December 2026.** The owner found the tower doors sealed after
the lane fix: the Carn Dum copy carries no air, so the wall's stone from an earlier run stayed in the tunnel. `towers`
now clears the doorway lane when it places a tower - the two courses of the door, as deep as the wall is thick, the same
lane `inTowers` leaves alone - so a second run opens a door the first one sealed. The flights left the wall's own pass
and are laid by `Contours.flights` after `towers`, so nothing the wall or a tower writes can wall a step over. A watch
point for the next run: a tower's door sill stands one course above the ground outside it, the tower's own step. **Not
seen in a world:** compiled only.

**The crown and the flights read from a 3-thick wall, 10 December 2026.** The owner sent a picture of his gate: the crown
was laid on every course of the wall's thickness, so the middle of the walk was filled with merlons, and the flights up
the inside face were turned out from the wall, where each step is a full block above the last and cannot be walked up.
The crown now stands on the wall's two faces only, its middle clear, its stairs flat part down and looking out from their
own face. Each flight's stairs face up the flight - low side toward the step below, high side toward the gate - and the
flights are laid after the wall, because a bent rim's wall stone can stand in a step's own column and walled the steps
over; a column with no way inward of its own now borrows its neighbour's, so the run has no missing step. A merlon is
left out of the inner face where a flight comes up, so the stair has its way onto the walk. The stair reading, which the
flights and the crown share, is that a stair's rise is toward its `facing`: its flat part down, and the tall side toward
the way it is faced. **Not seen in a world:** compiled only.

**A wall can wear its towers, 10 December 2026.** The owner added a structure, `wall_tower`, and asked for towers in the
contour wall, so it is scanned, copied and placed. The file is 9 wide, 21 tall and 9 deep, with a door at (5, 1..2, 4)
facing east and one `smooth_stone_slab` at (7, 0, 4) on the same face, which is the floor outside the door. **That file has
no ammolite block**, so the tower is turned by its door's facing instead: the door looks into the shelf. The copy is
`src/main/resources/data/tolkienmobs/structure/carndum/wall_tower.nbt`, its stone swapped to the mod's - cobblestone and
mossy cobblestone to the cobbled and mossy cobbled mountain stone, their stairs and walls with them, stone bricks to the
mountain stone bricks, the marker slab to a cobbled mountain stone - and every air block left out, 452 blocks in all, so
a tower never clears the ground or the wall about it. `/tmwall ... towers` stands one on each end of the wall, one every
100 columns, and one either side of the gate three columns past the bottom step. The wall is laid through the tower's own
wall of the same stone and leaves only the tower's 3 by 3 room alone, so the two meet with no gap, and the tower is placed
after the wall so its own blocks settle where they overlap. A recorded line keeps the flag.

**A wall's stones have short names, 10 December 2026.** Four block ids ran to 269 characters and chat cut the fourth off
at its 256 cap, so `towers` takes short words after it: `stone`, `cobbled`, `mossy_cobbled`, `bricks`, `mossy_bricks`,
`cracked`, `smooth`, each a block of the mountain set, and a full id reads there too with `tolkienmobs:` left off when
none is named. The owner's command reads in 154 characters with the same four stones. The words sit under `towers` and
not beside the block arguments, so `gate` and `crown` still read as themselves. **Not seen in a world:** compiled only.

**The tower's doorway is left clear, 10 December 2026.** The copy's door stands one block from the tower's centre, at
x 5 of 0..8, and its tunnel runs two more blocks to the tower's outer face - x 6 and 7 are air at the door's two courses,
and the floor outside is x 7 at the tower's base. A wall three thick lays at the rim, one inward and two inward, so the
third cell stood in that tunnel and sealed the door. `Contours.TOWER_DOOR` is 3: `inTowers` now leaves the room (3 by 3)
and the lane on the door's side clear, from the centre out to 3 and, past that, to the wall's own thickness, so the way in
is open at any thickness. The wall still runs into the tower's wall either side of the door. **Not seen in a world:**
compiled only.

**Towers are grounded, and the words are free, 10 December 2026.** A read of the tower code before a rebuild found a
float: a tower was seated on the ground under its centre column alone, and the town's rim is a stair of one step per
seven blocks, so a corner of its 9 blocks could stand a course or two over air. `Contours.TOWER_SKIRT` was 8 then: the wall's
cobbled mountain stone ran down under every column of the tower's footprint, from its base to the ground there or eight
courses, whichever came first, so past eight the tower stood on its own stone. The cap is gone - see the first entry in
this file: the skirt runs to the ground however far that is. The base stays the centre
column's ground, so the door meets the wall walk's foot. Two more faults went with it: a recorded wall passed its
hand-built check to `lay` and not to `Contours.towers`, so a tower could stand in the owner's box - both took the check
from then on, and since 10 December 2026 a recorded wall no longer asks it at all - and the three words `steps`, `crown` and `towers` were chained one way each, which is what turned two of the owner's
commands red. They now read in any order, each at most once, and the stones end the command. Three smaller ones went with
them: the tower beside a gate is now three columns clear of the bottom step counted to its near stone, not from its
centre, so it no longer stands on the stair; a stop with no way inward no longer clears every column of the wall, which
it did because a zero inward made the doorway test true everywhere; and a short stone name now reads anywhere a block name
does, not only after `towers`. **Not seen in a world:** compiled only.

**Pick up here, 10 December 2026: the shelf's shape stands, and the owner's walk of the town's stair is the next thing.**
Nothing is uncommitted; `main` is 66 commits ahead of `origin/main` and none of them is pushed. The build draws the
recorded shape: five pads (the town's 152, Urugarth 138, Himbar 134, Gath Wor 144, Balchorth 140), 2 courses a step over
14 blocks, the outline's wander, the foot eased over its last 12 courses, nothing raised inside 8 blocks of drawn water,
and the town's rim a stair of one step per seven blocks (`CARN_RIM`). **The world holds the new ground now:** the last
clear took 2,899 chunks and the castle's record out of `sites.dat` (61 to 60, `run/chunk-trim-backup/20261210-032003`
and `sites-before-20261210-032007.dat`), a dry run reports 0 chunks in the box and 0 castle records, and the four
clears it took are in `docs/carn-dum-look.md`.

**Walls fall to the ground, 10 December 2026.** On the owner's ask, a plain curtain run and a bastion are draped: the
piece stands on its own highest column, then each of its columns is dropped to the ground under that column, so the wall
follows the hill and its top with it instead of stepping once every eighteen blocks. The gate is not draped, because its
doorway is one level through stone, and a run with a column that would drop more than six courses (`DRAPE_LIMIT`, in
`Sites`) keeps today's stepped line. The drape moves only a piece's own block names, so a trunk in a column waits for the
sweep. It applies where a curtain is walked, and the box the owner is laying by hand is skipped by that pass, so the walls
inside it will not change until he places them himself. **Not seen in a world:** compiled only.

**Forodwaith wears a biome of its own, 10 December 2026.** The owner saw a stretch of the northern waste read as
`minecraft:frozen_ocean` in a world. The country had no biome of its own and wore the frozen ocean's as a stand-in, which
is also why its ground was ocean ground. `tolkienmobs:forodwaith` is that biome now: temperature -0.9, white fog at
eight to ninety-six blocks, no feature above the snow but the weather's own freeze, and polar bears, goats and rabbits in
small numbers, tagged snowy, cold, wasteland and sparse. Its floor is a rule of its own - snow over rock, stone where the
ground is steep or the surface noise runs high - so the north reads as snow-covered land and not as ice-covered water.
`Country.FORODWAITH` points at it. **Not seen in a world:** compiled only; the biome has not been stood in a client.

**A wall can be drawn along the contour, 10 December 2026.** `/tmwall <from> <to> [level] [inset] [height] [thickness] [via <point>]`
reads the ground the world's own generator makes round the two points for the shelf at `level` (or at the first point's own ground when no level is
given), takes the set of columns standing exactly at it, steps that set's rim in by `inset` blocks, and stands a wall of
`height` courses and `thickness` blocks along the rim between the two points. Each column stands on its own ground, so a
rim that crosses a slope is followed. Up to four stones can be named, each any block state, and they are drawn evenly as
the wall is laid, one draw a block, so the wall reads as a mixed stone and not as courses; a stone named twice is drawn
twice as often. With none named it lays the mod's cobbled mountain stone - the stone the curtain pieces round the town are
made of. The two points are full positions; their y is only used to find the ground. The window the ground is read in grows until the shelf is closed inside it, so a window smaller than the shelf cannot cut its rim into pieces. The rim is read from the generator's own ground and not from the surface, so a build standing on the shelf cannot cut the shelf's level set, the same numbers give the same rim in every world, and no loaded chunks are needed: the points are read as plain numbers, not as positions that must be loaded, and a column whose chunk is not loaded asks for it while the wall is laid, so a wall round the whole shelf stands in one call and the rim's chunks are made as it goes. The stretch is the shortest walk along the rim, and it keeps to the piece of rim the first point stands on: where the crag's foot rings the shelf, a second point on another piece is snapped to the nearest cell of the first point's piece and the answer says so. Two points that stand close together have two ways round a closed rim and the short one is a stub, so `via <point>` makes the walk pass that point: the wall then runs the other way round, the length of the shelf. `gate <point> <width>` leaves the wall open where that point stands, so a gate may stand anywhere on the wall and not only at the point that sends it round the shelf: the column nearest the gate point is the columns within the width stand empty from the ground to one course below the top, and the top course spans them as a lintel, one to nine columns wide. A gate may be named after a via point, or with no via point at all, and the two points are independent. `arch` after the width cuts the opening's top corners: the two end columns of the opening carry an upside-down stair of the wall's own stone at one course below the top, so the gate reads as an arch and not as a square hole. The stair is the stair of the stone the wall is built of - `stairs_cobbled_mountain_stone` for the cobbled stone, the same pattern for its mix - and the cobbled mountain stone's stair for any stone the mod has no stair for. `crown` adds a battlement course above the wall's top: one merlon on every other column, with the gap beside it left
open, so the wall reads as a battlement and not as a flat top. `crown` alone lays merlons of the wall's own stone,
`crown slabs` lays them as slabs - the stone's own `slab_` block where the mod has one - and `crown stairs` lays them as
upside-down stairs turned along the wall. The course stands one block above the top, so the wall is a course taller where
a merlon stands; it runs over a gate as well as along the wall, and the gate's arch is cut under it. A recorded line
carries its via point, its gate, its arch, its steps and its crown, so the same wall stands in every world.
`steps` after the arch gives each side of the gate a staircase up the wall's inside face, as the owner asked on 10 December 2026: the first step stands two columns clear of the opening, one course higher a column, and the flight runs away from the gate down to the ground, so a walker turns off the wall walk at the gate and comes down into the town, and the two flights run in opposite directions. A step stands one column inside the wall's own thickness - the side away from the drop - and a column of rim with no way inward of its own borrows its neighbour's; every stop thickens since 10 December 2026, so no stop beside a gate is left without a step. Each step is cut from the wall's own column of rim, so the flight bends with the wall, and its tread faces out from the wall's inner face, as a side stair does. Each step stands on a solid flight of the wall's own stone, so the staircase is part of the wall's mass and nothing floats.
The wall stands on the made ground, not on the top of whatever lies on it: a boulder, a snow layer or a bush under one column used to raise that column's foot and the wall came out with spikes twice the height asked for. Each wall column is emptied two courses above the wall's top, so a re-run clears an old spike, and plants and snow are swept from a circle of five blocks round each column, leaving the ground and any boulder in it. A column reached twice is laid once.
The thickness is taken into the shelf and never out over the drop: the rim is one cell wide, so a wall thickens to a
side only when every cell it would take stands inside the inset line. Where neither side holds the whole thickness, the
side that holds the most is taken and the wall's inland columns stand on their own fill over the drop, so a wall never
falls back to one column - as it did before 10 December 2026. **A first try on the town's shelf:** stand over the shelf and run
`/tmwall 4330 153 -7820 4190 153 -7950 152 2 4 2 tolkienmobs:cobbled_mountain_stone tolkienmobs:mossy_cobbled_mountain_stone` - the same trace drawn on this build's ground runs 234 columns round
the shelf's south-west, steps the bay out with the rim, and keeps the second course inside the line at all 234 columns.
**The owner's own points, drawn 10 December 2026:**
`/tmwall 4387 153 -8137 4427 153 -8104 152 2 7 3 tolkienmobs:cobbled_mountain_stone tolkienmobs:mossy_cobbled_mountain_stone`
stands a stub of 361 columns: the two points sit either side of the crag's foot on the shelf's north-east, and the short
way crosses that foot. With `via 4190 153 -7950` named on the shelf's west it runs 1,106 columns, the whole shelf, and
comes back to the second point - the stretch the owner asked for. The window grew to 697 by 690 blocks before the shelf
closed inside it. **Not seen in a world:** compiled and drawn only.

**A chosen contour wall is recorded in code, 10 December 2026.** Once the owner has walked a `/tmwall` line and likes it, its
numbers become one entry in `Contours.LINES` (in `faction/Contours`): a name, the two points, the level, the inset, the
height, the thickness and up to four block ids. The commented example there is the town's south-west rim. `Sites` walks
those lines beside the terraces and the curtain, so every world traces the rim out of its own ground and stands the wall -
nothing is stored in a save, and a world makes it on the first walk near the line. Two rules: the stone is drawn fresh in
each world, as the owner chose, so the mix differs from world to world; and a line is stood once a world, written down in
`ContourMarks`. A recorded wall stands inside the box the owner lays by hand as well, since 10 December 2026, and the only
columns it leaves are the room its towers take.

**To look at it:** `./gradlew runClient` (it runs from the source, so do not use `build/libs`), load `Chapter 2`,
`/tmtp carndum` onto the apron's south at 4,336, 158, -7,823, then walk out of the town to each pad. **What to judge:**
that each walk down from the town 152 is a stair you can take and no cliff is left on any side; that the plateau, the
apron and the crag's slot floor still read 152; that Gath Wor reads 144 and Balchorth 140; that Himbar's 134 flat is
wide enough for the pieces, its centre now reading 144 on the stair; and that the foot still joins the plain.

**Three choices are still the owner's, and each is one change:** if the stair reads wrong, take it from the town's apron
instead - every pad keeps its whole flat and its centre, but the 152 plateau shrinks to the apron and the rest of the
200-block disc becomes terraces; if a pad's bank reads as a wall, give the bank its own rate constant, because
`CARN_STEP` and `CARN_TREAD` are shared with the shelf's ladder; if Himbar's crescent is too small, move Himbar's pad
some 60 blocks east so its centre is flat again, which moves the pieces pinned there.

**Where the numbers live.** `ArdaMap`: `CARN_BASE` 152, `CARN_X`/`CARN_Z`/`CARN_WIDE`/`CARN_DEEP` (the 145 by 169
footprint), `CARN_APRON` 8 with `CARN_APRON_WANDER` 6 (noise `fractal(x, z, 24, 35)`), the five `CARN_PADS` rows
(centre x, centre z, radius, top, apron flag), `CARN_STEP` 2, `CARN_TREAD` 14, `CARN_RIM` 7, `CARN_FOOT_EASE` 12 and the
`CARN_SWEEP_` set; `carnPad`/`carnApronOut`/`carnOut`/`carnFlat`/`carnBank` read a column's level, and `carnDumShelf`
makes the ground, with `carnDumCrag` over it. `tools/carn_shelf_sheet.py` mirrors every rule: `py -3 -P
tools/carn_shelf_sheet.py` redraws `docs/images/carn-dum-shelf-base.png` (the bare original, never mark it),
`carn-dum-shelf-pads.png` (each flat outlined and named with its level, on a 100-block grid), `carn-dum-shelf-now.png`
(the nine places, the footprint and the slot) and `carn-dum-crag-shelf.png` (the crag and its two sections).

**To clear the ground again after a shape change:** close the client and check that the region files' times have
stopped (`run/saves/Chapter 2/dimensions/tolkienmobs/arda/region`; if the trim prints `runs off its own end`, the client
is still writing - close it and run the trim again), then `py -3 -P tools/chunk_trim.py --world
"run/saves/Chapter 2" --box 3536,4927,-8928,-7265 --apply`, then `py -3 -P tools/sites_drop.py
"run/saves/Chapter 2/dimensions/minecraft/overworld/data/tolkienmobs/sites.dat"
run/chunk-trim-backup/sites-before-<time>.dat` to take the castle's record out; `--dry` on either shows what it would
take. Both tools back up what they rewrite.

**How this repo is worked.** The repo is `TolkienTweaks/`; `G:\GitHub\MC1_21_x` itself is not one. Commit to `main`,
never push, one CHANGELOG bullet per change, and never `git add .` - the Argonath schematic under `Templates/schematics`
is the owner's and stays untracked. "Verified" means `./gradlew compileJava -x createMinecraftArtifacts --offline -q`
exits 0, and a look in a world is always written as **Not seen in a world:** until the owner has seen it. `CHANGELOG.md`
and the Java files are CRLF, so patch them with a written Python script in `.build/tmp` and delete the script after; the
owner's templates and art are not edited without asking.

**Carn Dum is being laid by hand, 9 December 2026: the area is cleared and only the castle is raised there.** The owner
has seen the castle and is rebuilding Angmar's layout piece by piece in a world with structure blocks. `Sites.byHand`
holds the box x 3,500..4,700 by z -8,200..-6,700, and every pass that would stand something there asks it first: a pinned
piece inside the box is left out of `Sites.sceneryFor`, and a curtain run, a terrace and a town plot inside it are not
laid. The castle is the one fixed reference the layout is laid against. The pins, plots and terraces are still in the
tables, so an emptied box lays them again. The pieces are copied into `Chapter 2`'s
`generated/minecraft/structure/carndum/`, thirty files, which a structure block loads as `carndum/<file>`, and 2,970
chunks of the box were taken out of `Chapter 2` on 9 December 2026 (`run/chunk-trim-backup/20261209-150046`), so the
ground is made again from the seed. The north of Angmar stands on a stepped shelf at 152 now (`ArdaMap.carnDumShelf`), terraced up from the plain, so the castle, Urugarth, Himbar, the barrow and the camps all sit on the high ground and the crag rises out of it.

**How the shelf's shape came to be, 10 December 2026.** First the shelf itself: five pads, the castle's at the north, 2
courses a step over 14 blocks, the outline's wander, the foot eased over its last 12 courses, and nothing raised inside 8
blocks of drawn water. Then the four lower pads as flats cut to their own tops - Urugarth 138, Himbar 134, Gath Wor 144,
Balchorth 140 - each with a bank climbing out of it one step every fourteen blocks until it meets the mass, where two
banks cross the lower is the ground, and the town's own 145 by 169 footprint with its 8-block apron is held at 152. Then
the town's rim as a stair (`CARN_RIM` 7), because the pads' cut met that 152 in a 14-course wall; the plateau now ends in
terraces and the worst step on any line out of the town is 2 courses. The box is x 3,536..4,927 by z -8,928..-7,265 and
the four clears it took are in `docs/carn-dum-look.md`. `/tmtp carndum` lands on the apron's south at 4,336, 158, -7,823.
**What to judge, in this order:** that every walk out of the town down to a pad is a stair and no cliff is left; that
the castle's plateau, apron and slot floor still read 152 and nothing of the town moved; that Himbar's centre now reads
144 with its 134 flat as the crescent beyond it, and that Urugarth, Gath Wor and Balchorth still read their own tops; and
that the foot still joins the plain. **Not seen in a world:** compiled and drawn only.

**Back at Carn Dum, 9 December 2026: the castle is pinned and raised, and the owner walks it to tune the build.**
The town on its crag is `Sites.CARN_DUM_CASTLE` at 4,264, -8,000, the corner the build is laid from
(`Pins.SOURCE`), raised by `Sites.scenery` when a player stands within 64 blocks of its footprint; the name
`carndum` is pinned at its apron, 4,348, 111, -7,847, so `/tmtp carndum` lands at its foot. The crag is terrain -
`ArdaMap.carnDumCrag` - two 30-thick fins crested at 240 west and 248 east, a 50-wide slot floored at 105, their ends falling to 150 at the front and back so the pair read as a split mountain and not a sawn block, and the rock above 148 is stone by
`angmarSurface`. **No save has a chunk of it:** the footprint stands in region r.8.-16 and the crag runs from it into r.8.-17, neither of which any of `run/saves` held, so the first walk generates both from this build and not over old ground: on 9 December 2026 the owner closed the client and 953 chunks of x 4,131..4,542 by z -8,267..-7,807 were taken out of `Chapter 2` (`run/chunk-trim-backup/20261209-carndum/`), and its `sites` record for the castle was dropped so the world re-seats it turned at 105 rather than keeping the old copy standing. **Checked:**
`./gradlew compileJava -x createMinecraftArtifacts` exits 0; the template reads back at 240,870 cells in 145 by 113 by 169 after its quarter turn; the seat is the doorless `ON_SURFACE` one, base at 105. **Not seen:** any of it in a world.
**What to judge, in that order:** the base at 105, with its lowest four courses buried and its floor course at 113 against the apron's 104 to 115; the north-west shoulder, where the plain falls to 85 and the castle's foot stands about twenty proud; the apron south of the footprint, which the drawing has at 102 to 110 and wants a
cut; the two fins at 240 and 248, 30 thick and crested, with the crown at 217 under them by 23 and 31;
and the rock line at 148, where the flanks should turn to stone above it and keep their coarse dirt below it.
The bridge - `carndum/carn_dum_bridge.nbt`, 50 by 8 by 16, stood at 220 so its walk is 225 - is pinned at 4,311, 221, -8,063 and raises with the world, the apron track is not built and the wight's barrow is pinned at 4,126, 87, -8,028 (Carn Dum's copy of the Downs' `ttmbarrow`, `carndum/carn_wight_barrow`), Urugarth's nine pieces are pinned on its knoll (front 4,120..4,230 at z -8,020, barracks 4,130, -7,783, stores 4,185, -7,792), and page 33's four camps are pinned (seven orc pieces)
but not raised: two of the five pads stand under the new talus, so those two camps moved clear of it. Tune the build the way Bucklebury was tuned - name the block and what is wrong - with the numbers in
`docs/carn-dum-look.md`.
**The Bucklebury gates are closed.** The owner saw all six shirriffs standing at their three gates with the hats
facing the right way, 9 December 2026; the centring pass `37cba8fd` is committed and is the one look still owed.

**The Shirriff's hat is worn, and the six stand at Bucklebury's three gates.** 9 December 2026, and the owner's
first look found the hat broken and two gates empty; both are fixed and the six have since been seen standing, the hats the right way round.
**The hat** is `tolkienmobs:shirriff_hat`, a registered item whose model is the owner's own file, drawn on the head bone
by the held-item layer `HumanRender.holdItem` - the badge's layer, with the badge's lift and scale still applied to the
badge alone (the hat's entry is `ItemDisplayContext.HEAD` and skips both). Whose head is read from a synched int 0-6 on
`HobbitEntity` (`SHIRRIFFS`, `shirriff()`, `setShirriff()`), which is also what `HobbitRender.textureFor` reads the
skin from, so the hat goes with the person rather than with the clothes: `hobbit_shirriff_1..6` are the only heads that
wear it. **Its first look failed:** three of the brim's UVs sat off the left edge of the 128 by 128 sheet, the bake threw
"Cannot compute translucency out of bounds" and every shirriff drew the purple missing-model square - `dbf341bf` slides
those three rectangles onto the sheet at the width they had. **Still owed: the look.** The model is authored in the
player model's own space, where the head runs 24 to 32 units over the feet and its brim is at 31, while a bone's own
space starts at its pivot - the head's bottom course, on which the head's top is 8 units. **Seen in a world, 9 December
2026:** the hat draws and its size reads right, and it hung about a block and a half over the head, so `HumanRender` now places the hat on the hat's entry alone, the badge's lift and scale untouched: it turns a
half-turn about the head's axis (the first look had it backwards), comes down 16 units so the brim clears the eyes, and takes back the eight units of side and thirteen of depth that an item's model adds by being drawn around
the block's centre rather than around the head. **Owed:** the fourth pass - the centring plus four units back and three up, which the owner counted off in two
worlds on 9 December 2026 - and its look. The sheet is opaque all over with the brim's UVs on one flat
area, so the brim reads as a single colour - a repaint or a moved UV if that is not the hat he meant.
**The watch** is `faction/Shirriffs`: six `HobbitEntity` with no brain, posed by `TableIdle` like the halls' staff,
posted two at each of the three hedge gates once `BuckleburyPlots.complete` is true, each pair speaking one of ten
Shire lines to a player who comes within reach, once a visit. **Its first look found two gates empty:** the pass read
its ground only from chunks already loaded and the gates are 460 blocks apart, so the north gate (1,303, 90, -3,620) and
the south-east gate (1,527, 98, -3,162) read as bare ground and said so every ten seconds, while the south gate, where
the owner stood, was posted; and the pair was looked for a fixed two blocks either side of the plan's corner, which for
the south-east gate is the wood's own hedge. `c8797b59` asks for a column's chunk, sweeps along the wall up to eight
blocks each way taking the pair nearest the doorway, and reads eight courses under the plan's course for a gate set on
a bank. **The gates are `Shirriffs.Gate` rows** carrying the line each opening runs along - east to west for both High
Hay gates, north to south for the owner's gate in the wood's line - so a re-plan that moves a wall wants those numbers
read again.
**How the gate ground was checked with no world:** a throwaway Python reader over
`run/saves/Chapter 2/dimensions/tolkienmobs/arda/region` (anvil and NBT by hand, `build/tmp/watch_ground*.py`) runs the
same search and finds a pair at all three - 1,307/1,309, 90, -3,618 on grass; 1,382/1,384, 92, -3,159 on grass; and
1,525, 99 at -3,163 and -3,161 on podzol. That reader is also the cheapest way to check any other placement against
that save.
**What the next session should look at:** load `Chapter 2`, walk to 1,303, 90, -3,620 and to 1,527, 98, -3,162 and see
two shirriffs at each. The log should carry three `Bucklebury: shirriff N stands inside the gate at ...` lines and no
`no ground for the watch` line. Then the hat's height on the head, the pair's facing, and the greeting as a player comes
up. The pair already standing at the south gate in that save is left where it was posted - the held radius is 24 - so
only the two empty gates take a new pair.
**Housekeeping for the next session:** `Roads.java` is still modified in the tree (the owner's Bucklebury re-route, not
to be committed), `beorn.png` is staged but uncommitted, and the Argonath schematic is untracked.

**Bucklebury is re-sited on its ribbon, and the town wants assembling from pieces rather than laid from its cut.**
The owner's site of 8 December 2026 is x 1,300..1,577 by z -3,620..-3,143, 278 by 478 - read box by box off the
sample as 0.0% wet, 19 blocks of drop over the whole footprint, 42 blocks of the Old Forest inside it and 55 off the
Brandywine's bank, against the old site's 135 blocks off the water and 322 blocks of wood.
`docs/images/bucklebury-ribbon-plan.png` fixes what is where: **the High Hay** as two wavy runs from the river to the
wood at the north and the south and none down the river side, **the lanes** wandering in from the bridge's north gate
and south down the bank with a cross lane to the wood and a ring round the knoll, **two farms** by the water, **the
hobbit holes** down both lanes, **the tent** north-west of the hall, and **Brandy Hall** at 1,400..1,518 by
-3,252..-3,149, lifted eleven courses on a three-ring knoll with its ring lane graded up to the new floor. The
drawing is made by `tools/bucklebury_plan.py`, which reads the sample and no world, and prints the plot table the
assembly pass will read (`--table`).
**Why the ribbon is not a corner change:** the town the world raises is one baked cut - eighty 48-cube slabs of a
478 by 278 by 77 build, laid at grid offsets from `ArdaMap.buckleburyPlan()` at 1,380, 82, -3,432 - so 278 by 478
cannot be had by moving the pin or transposing the constants: the ribbon wants an assembly pass with a plot table,
the way `MichelDelving` has one and reads `micheldelving.plots`.
**The pieces exist:** ten hole-shaped ones (`hole_a`, `hole_b`, `hole_c`, `burrow`, `smial`, `ttmhouse_hobbit`,
`ttmhouse_hobbit_house_2`..`5`), the farms (`carn_village_farm`, `byre`, `granary`, `dairy`,
`crop_wheat`/`carrot`/`beetroot`), the houses for them (`house_a`..`c`, `cottage`, `ttmhouse_human_small_house`),
the hedge tiles (`hedge_wall` 1..5, `hedge_gate`), the lanes (`road_3`, `road_4`, `road_5`) and the lamps
(`lamppost` 1..3). There is no `hole_1..6` set by that name; the ten above are what "hobbit holes" means in this
pack. **The tent is settled:** the owner's own build, `structure/bucklebury/silver_tournament_pavilion.nbt`, 43 by 27
by 49 and 5,007 blocks, converted from his `creativemode.structure` export by `tools/json_structure.py` and drawn by
`tools/structure_view.py` at `docs/images/silver-tournament-pavilion.png`; its plot in the ribbon plan is 43 by 49 at
1,306, -3,292.
**The order of work, and it is this order:**
1. **The plot table is written** - 8 December 2026 - with its corners as blocks from the pin and no version beside
   them (see step 2),
   `structure/bucklebury/bucklebury.plots`. `tools/bucklebury_plots.py` is the pass that wrote it: it reads each
   chosen piece's own size, its doors and their courses out of `structure/bucklebury/` (the ten pieces copied there
   from `micheldelving/`, the farm from `carndum/`), sets every one on the ground `ArdaMap.sample` puts under its
   plot at one block to the pixel (`map 1240 -3680 1600 -3100 1 build/tmp/bucklebury-survey.bin`), and checks the
   result: 15 plots, all inside the site, all dry (0 wet columns of 132,884), clear of each other, of Brandy Hall's
   box and of both High Hay runs, and every piece with a door has one on its front. The site reads 84..104 and the
   pin's column stands at 89, so the pin's own block is 90 and every dy is against that.
   `docs/bucklebury-ribbon-plots.md` is the sheet and `tools/bucklebury_grounds.json` is the same read.
   **The drawing has no table of its own:** `tools/bucklebury_plan.py` reads `bucklebury.plots` itself and takes each
   footprint from the piece's own `.nbt`, so a corner or a size cannot be right in one place and stale in the other -
   and the plan writes its corners as blocks from the pin (`site 0 0 278 478`), which is how the assembly will read
   them.
   **What the pieces changed:** the drawing's rectangles were placeholders - the byre is 50 by 41, not 62 by 46, and
   a hole is 16 by 15, not 26 by 20 - and the drawn south end had two plots inside Brandy Hall's box, so those were
   re-laid by hand round it rather than by the fitter. Every piece stands on its own lowest course, so nothing is
   buried; three kinds of piece then have their doors above the lane - the byre's 13 courses, the burrows' 6, the
   granary's 3 - and the lane has to meet them.

2. **The assembly pass exists** - 8 December 2026 - as `faction/BuckleburyPlots.java`, modelled on `MichelDelving`'s:
   it reads `bucklebury.plots`, which carries no version - the fingerprint of its rows, written into `_plots.txt`
   beside the town, says whether a world already has this plan - awaits the ground a chunk a tick, and lays the
   plan's rows one a step: 15 pieces on their own lowest courses (nothing buried; the byre's door is then 13 courses
   above the lane, the burrows' 6, the granary's 3) and 195 road tiles. Its command is `/buckleburyplots raise`,
   temporary until the old cut pass is retired in step 5, and its marker is `_plots.txt` beside the plan.
   **The lanes are plan rows, not a router:** `tools/bucklebury_plots.py` measures the pack's own tiles first -
   `road_5` is ten long, one course thick and five across, `road_3` ten by three, both long in x, and the tool refuses
   a plan whose tiles are not that - copies the two it uses into `structure/bucklebury/` so the plan resolves beside
   the pieces, walks two lanes on a five-block lattice with every plot's box and Brandy Hall's a wall, cuts each walk
   into `road_5` rows, and gives every one of the 15 doorways a `road_3` spur ten blocks long that ends on its lane.
   The pass therefore carries no A*, no paving and no frontage rule: `walk`, `heuristic`, `straighten`, the blocked
   grid, `pave`, `paveSegment`, the kerb merge, `Cell`, `Front`, `fronts`, `stop`, `frontage`, the gates and the
   hall's box as a wall are all gone - 924 lines to 449 - and a lane is laid by `lay()`, the call that lays a piece.
   **Why the lanes weave:** the 15 doorways face all four ways, so no single straight street reaches them; the west
   lane is 88 rows and the east 92, and the drawing shows those rows.
   **Seen:** `./gradlew compileJava -x createMinecraftArtifacts` exits 0; `tools/bucklebury_plots.py` reports all 15
   plots inside the site, dry and clear of each other, of the hall and of both High Hay runs, 0 road tiles in a box,
   0 over water, and all 15 spurs ending on their lane; `tools/bucklebury_plan.py` redraws the plan with the lanes
   on it. **Not seen:** a block of it in a world - the pass cannot run headless.
   **The hedge ring is rows too:** the pack's hedge tiles, 16 long and 5 deep with a nine-course hedge, and a 5 by 5
   pier wherever a run steps in or out - the High Hay along the site's north and south, wavy in bays read off the drawn
   line, and a third run down the wood's side to close the ring. The west is the Brandywine's own bank and stays open,
   so the ring is three runs and the water is the fourth; the run begins where the bank does (the tiles over the river
   are left off), and a lane that ends on the hedge gets the pack's gate in the wall tile's place. 83 rows: 28 north,
   21 south, 34 the wood's side. A hedge tile stands on one course as a lane tile does, and its own sixteen blocks
   can fall across a slope: the ring is reported where the roads are, one note a tile that falls more than two blocks
   along its own length, and today one does - `hedge_wall_2` at 1,527, -3,446 falls three over its sixteen, so its
   ends are two courses apart.
   **The turned rows are checked against vanilla's own rotation, off the game:** every row is laid by handing the
   template an origin moved back by the depth its turn carries across, and nothing had tested that arithmetic - so
   `./gradlew -I tools/sampleprobe.gradle ardaRotate` runs the game's own `StructureTemplate.transform` over every cell
   of every row and compares the footprint with the plan's box: 293 rows, 144 of them turned, every one exactly in its
   box and every cell at its own `dy`. The tiles carry nothing to read a turn off - `road_5` is gravel either side of
   three stone across its whole width, and the same at every length of it - so a wrong turn can only show as a
   footprint, which is the thing this checks. **First look in a world:** the shoulder gravel lines, since a lane is
   five across and its rows ten long, so a row laid a corner out breaks the shoulder or steps it sideways every ten
   blocks; then a seam on a slope, each row's `dy` being its own and two rows able to stand a course apart; then a
   bend where a turned row meets an unturned one, where a stray gravel block in the stone means two rows a block
   apart. **Still to come in the pass:** the knoll and the hall on it;
3. ~~the lanes as `RoadPlan` routes between pins~~ - **settled in step 2, and not with `RoadPlan`:** the lanes are
   plan rows of the pack's own tiles, so nothing is routed at raise time at all; `RoadPlan` stays for the country's
   roads, which run thousands of blocks and cross rivers;
4. **Brandy Hall is a row of the plan, on a knoll the pass builds.** Its floor stands at 100 - eleven courses over the
   pin's ground, the lift the owner settled - in the new box x 1,400..1,517 by z -3,252..-3,149, and
   `tools/bucklebury_plots.py` writes it as the plan's last row (`brandyhall 100 10 368 180`), the template copied into
   the town's own folder beside the tiles. The pass builds its knoll before a row of the plan is laid: the columns
   under the box filled or cut to the floor, the twelve blocks out of it eased back to the country by a smoothstep -
   15,840 columns filled, 0 cut, the ground under the box reading 92 to 100 with its middle at 96. **The lift and the
   knoll are one number:** 100 is eleven over the pin's ground *and* the highest ground under the box, so the hall sits
   on the knoll's own crest rather than on a platform of its own making - 64 of the box's 12,154 columns reach it, the
   rest of the box filled up to 4 courses short of it, and `tools/bucklebury_plots.py` says so every run and would say
   the opposite if a re-survey moved either the pin or the crest. **A copse in the ring is not dressed flat:** a column
   is measured with its leaves ignored, so a trunk's own column reads the trunk and is left as it stands while its
   neighbours rise - one pit at each trunk, as deep as the fill there, which is up to nine courses at the hall's own wall
   and nothing in the ring's outer two (88% of the ring's 18,034 columns are filled at least a course, 64% at least
   four). The columns under a crown are filled from the ground the crown stands on, and where the fill is deep enough it
   reaches the leaves, which is the grass plate in a crown the owner asked to stop. The survey carries no trees - its
   flags are land, river, shore and sea - so how many of each a world has is counted by the raise and logged beside the
   knoll's own numbers rather than known now. A build's own box is left out of the
   knoll, so the smial west of the hall keeps the stand its doors gave it and the hill rises behind it, and the plan
   grades the 50 lane and hedge tiles that stand inside the ring to the same eased line, up to six courses, so they
   climb the skirt instead of being buried by it. **Turned 180:** as the template stands the hall's entrance faced the
   High Hay and came out within a few blocks of the hedge along it, the wrong way for the head of a town, so the plan's
   row carries 180 and the entrance faces the river with the whole ribbon between it and the hay; the box is 118 by 103
   either way, so no footprint and no knoll ground moved. **The knoll is `Drape`'s, not a fourth copy of the ring rule:**
   `Drape.knoll` builds it from `Drape.ringCap`, the smoothstep `Drape.dress` already reads, with the build's height at
   the wall taken as its floor instead of its roof; the reach is the plan's own `ring 12` header line, which is the
   number the fifty tiles were graded with, and `Drape.Counts` carries the tree and crown columns beside the cut and
   filled ones. **The country's growth is off the site before any of it:** a new first stage walks the site a band of
   columns at a time and takes trunks, leaves and plants, leaving the ground, so the knoll should find no copse inside
   the site and its own counters say whether it did. **The raise reports the tallest step it leaves at a piece's box,** the
   ring's line one block outside each box against the stand the plan gave the piece, so the cliff at a smial's wall is a
   number in the log. **Not seen in a world:** the knoll, the hall and the graded tiles are
   planned and compiled only. The old cut's own `HALL_AT` and `Bucklebury.drape` are untouched and go with the cut in
   step 5;
5. **stop the old town:** its pass is off now - `RAISE` in `Bucklebury`, so nothing autospawns the cut in a world
   that does not hold it, and `/bucklebury raise` refuses with the reason, while `/bucklebury drape` still dresses the
   ring round a town a world already holds. Off because the two footprints overlap by 198 by 279 blocks (the cut's
   x 1,380..1,857 by z -3,432..-3,154 against the ribbon's site), so a world raising both lays the ribbon through the
   cut's streets. **Still to come:** the old footprint's chunks trimmed out of the saves the way the Old Forest was
   (backup folder first, `tools/chunk_trim.py`, and the town's and the mustering hall's notes taken with it) - which is
   why a save that already holds the cut's town keeps it for now;
6. the first generation, then the owner's look, then tweaks.
**What is built:** the plan, the assembly pass (`/buckleburyplots raise`) with its lanes, hedge and Hay, and the
drawing. **What is not:** no piece is placed in a world, the hall is not lifted, not one lane, hedge or Hay tile is
laid, the hall is a row of the plan on its knoll and the knoll is the pass's but neither has been raised, the old cut
no longer raises although its chunks are still in the saves, and the site's growth is not cleared yet - the site's
chunks themselves are gone from "Almost There" (`tools/chunk_trim.py`, x 1,300..1,577 by z -3,620..-3,143), so the
ground regenerates on the first load. **Seen:** the site's numbers off the sample and the
drawing. **Not seen:** any of it in a world.

**The owner's look after the first raise, 8 December 2026, and the six things it asked for.** The raise was walked in
"Almost There" and came back with four faults and two placements, all six settled here without a world to see them in:
a fourth lane tile, the palette of the Angmar farm, a village grown inside the town, a gap in the south Hay, a cave
under the hall's road, and the ferry's two landings.
**The lanes are `road_rural` now:** the pack's `road_3` and `road_5` are gravel either side of stone, out of place
beside hedges and smials once the town stood there, so the plan uses one cell of its own lattice - 3 by 1 by 3, all
`minecraft:dirt_path` - and the lanes are 220 west rows, 252 east rows and 34 along the wood, with the 15 door spurs
three cells (nine blocks) each. **The lattice is three, not five:** a nine-long tile that turned a corner reached into
the plots beside it and left a one-block gap where the south lane met the Hay; a three-wide cell turns inside its own
corner and its walk ends on the hedge it is going through.
**The farm is re-paletted:** `carn_village_farm` is Angmar's piece, and `structure/bucklebury/bucklebury_farm.nbt` is
the same 904 blocks in the Shire's - lebethron planks for fangorn and mountain stone, cobblestone for the cobbled
mountain stone, hay for the red wool, oak leaves for the hardened ones, a stone button for the Angmar one; 47 kinds,
nothing left unmapped, and `carn_village_farm` stays in `carndum/` for Angmar's own villages.
**No village grows in the ribbon:** the new `AwayStructurePlacement` is vanilla's random spread with one box it will not
start in - `tolkienmobs:away`, the same spacing 32, separation 8 and salt, and `clear [1172, -3748, 1705, -3015]`, the
site grown 128 blocks against a village's own 112 - so the generated hamlet the owner photographed inside the town is a
world that generated before this, not one that can generate after it. A chunk is refused by its whole sixteen-block
footprint, and a village whose start already stands keeps it, because the pieces are laid by the start.
**The Hay's gate no longer replaces a tile:** the pack's gate is five across and the run's tile sixteen, so a gate laid
in the tile's place left eleven blocks of wall missing - the gap the owner photographed at 1,387, -3,155 - and the tile
is laid first and the gate cut into it at the tile's own course, with the run's step piers laid at a gate as at any
tile. The south gate's cell moved from 96, 460 to 88, 462: at 96 the lane's last cell ended two blocks short of the
hedge and eight blocks east of the opening the tile's own gate would stand in, and the cell is on the knoll's skirt
where the ground is 92 against a lane graded to 99. The south run is 23 rows now - 17 tiles and 6 piers - and the
gate is one of the 17.
**No row is cut under its own bed:** a row stands at one course and the knoll's line climbs the skirt it was graded
against, so a column under a lane was cut to the knoll and left the lane bridging a cave with the ground under it gone
- the owner's fourth picture, 1,374, 115, -3,204. `Drape.knoll` now takes a bed list (x, z, far x, far z, course) and
raises its cap to a bed's course, and `BuckleburyPlots.rowBeds` gives every row but the hall its own course, so the
ground under a lane is its bed and never lower. The hall's own box is still left out of the knoll, so a bed only ever
meets a lane, a spur or a hedge.
**Two landings, house dry and slip wet:** the plan searches four turns by plus or minus 24 blocks for the fit that
keeps the house's 9 by 20 columns on dry ground, puts at least half the slip's 300 columns over water and lands
nearest the owner's own block. It finds 1,279, -3,211 turned 0 (house on ground 84..85, 169 of 300 slip columns wet)
and 1,191, -3,163 turned 180 (on 83..84, 234 wet), both decks at 85 and both sets of pillars nine courses under the
pin. The file's four courses of pillar end in water a few blocks out and in air over the channel, so the raise carries
every column's lowest log down through air, water and plants to the course over the first solid block and logs how
many blocks it laid: the landing stands on the river's bed rather than over it.
**Seen:** `./gradlew compileJava -x createMinecraftArtifacts` exits 0; `tools/bucklebury_plots.py` reports all 15 plots
inside the site, dry and clear of each other, of the hall and of both Hay runs, the lanes and the wood's run in
`road_rural`, the south Hay at 23 rows with its gate cut into the wall tile, and both ferries' placements.
`tools/bucklebury_plan.py` redraws the plan with the rural lanes and the two landings on it. **Not seen:** not one block
of any of it in a world - the raise cannot run headless, so the gate, the beds and the pillars are arithmetic and a
compile only, and the keep-out's codec has not been through the game's own structure set loader.

**The Shire's countries stand where the reference has them, and the Withywindle runs from the new wood.**
`ArdaMap.draw()` fills `SHIRE` at columns 8-12 by rows 12-15, `OLD_FOREST` at 13 by 13-14 and `BARROW_DOWNS` at
14 by 14-15 - x -1,024..1,536 by z -4,096..-2,048, the wood over the Brandywine from Bucklebury and the barrows
east of it - after `docs/images/arda-cells-reference.png` showed the reference has no Shire at rows 19-21, where
the cells stood. The ground they left is Eriador's, not open sea, so the coast has no hole in it. The wood's
`/tmtp` point follows the fill, so `ArdaMap.anchor(OLD_FOREST)` is 1,792, -3,072 and the Withywindle is rebaked
from there. `docs/images/arda-map.png` is the whole map on the new cells with every country named and the Withywindle
marked on it in `arda_biomes.py`'s own colour, `docs/images/arda-map-places.png` the same with its pins, and
`docs/images/arda-withywindle.png` the new course.
**Seen:** the sample - Hobbiton, Michel Delving and Bucklebury read `SHIRE`, Bree `ERIADOR`, the wood's middle
`OLD_FOREST` and the old cells `ERIADOR`. **Not seen:** any chunk generated, and any world already made keeps the
biomes it has until its chunks are made again.

**The Withywindle runs from the wood's north, past Tom's house and Old Man Willow, and the wood's two build
themselves.** The stream is a bake of its own at three blocks to the pixel - `withywindle.png`, 288 by 200 cells in
a window of x 1,152..2,016 by z -3,288..-2,688 - read inside that window ahead of the coarse river mask in
`river()`, `waterCell()` and `riverCell()`. It rises at 1,848, -3,140 in the wood's north-east and runs 341 blocks
south past the two builds to join the Brandywine's eastern channel at 1,678, -2,864, nine blocks across, falling
the whole way from 21,376 raw to 16,815; the `/tmtp oldforest` anchor at 1,792, -3,072 is 21.5 blocks off the
water now, where it used to be the source itself. `Pins.SOURCE` carries both builds - Tom's house at 1,799, 99,
-3,106 and Old Man Willow at 1,764, 94, -3,046 - so every world raises them without a pin being walked, the house
with the dome clear and the twelve-block ring and the willow with neither: its file's air is passed over and the
wood crowds it. The house's pin moved one north on 8 December 2026: the wood's move had put the box's own
south-east corner in the stream at 1,824 and 1,825 on -3,081, so the pin's box is x 1,799..1,825 by -3,106..-3,082
now, dry on every column and one block off the water, and its y is the block the owner stood in, one over the
podzol at 98. The willow's pin is one over its ground for the same reason - 1,764, 94, -3,046, the podzol under it
at 93 - and its box x 1,764..1,786 by -3,046..-3,024 is dry in the drawing on all 529 of its columns: it puts no
river there, and the stream's west edge is 1,794 at that latitude, eight east. The cut's own water and kelp lie inland now.
Both stand a fixed number of blocks under their pins rather than on the seat's measurement, on the owner's word of
8 December 2026 after he judged the two copies by eye: the house's base course is at 97, two under its 99, and the
willow's at 89, five under its 94. The seat takes the highest column under a footprint and a wood's ground is grown
over, so it read the banks, the roots and a lightning bug in the leaves as the floor to sink from.
`/tmtp oldforest` needs nothing: the drawing puts 97 under 1,792, -3,072, the save's ground there is the same podzol
with no water in the column, and the jump's 8-block clearance lands a caller at 105, under the leaves at 106. `/tmpin
build tombom` and `/tmpin build willow` still move either one. Drawn in
`docs/images/arda-withywindle.png` by `tools/arda_withywindle.py`, which reads the masks and the fill rather than a
world. **Seen:** the fine sheet block by block along the course, the 8-block sample at the head, the bend, the
mouth, the anchor and both pins, and the drawing. **Not seen:** a chunk generated at either build, the willow laid,
or the wood's extent - which is the fill's two cells rather than a walked boundary.

**The chapter-one list is on the code, the four crags are marked at their mouths, and the bodies each build should
stand are tabled.** The owner's finalised list of 6 December 2026 - every build in the chapter, Gundabad the one row he
did not re-walk - was read against the four places a block is written: `Marks.VISITED`, the `.stone` pins with
`Sites.STANDING`, `ArdaMap.hobbitonMilestone` and `Pins.SOURCE`. Every row already matched except the four crags, whose
marks were still the ammolite 27-28 blocks west of each hill; a crag's mark is now the block a walker stands on at the
tunnel mouth - its pin's x + 16 and z + 34, two courses out from the south face - and the four `.end` pins were moved
onto the same blocks, so a jump, a needle and a re-laid road arrive at one block: 4,476, 115, -2,443; 4,584, 117,
-2,477; 4,524, 117, -2,395; 4,649, 122, -3,047. The crag pins themselves did not move. **Barliman comes up with Bree:**
the raise calls `standBarliman` beside `inhabit`, so the innkeeper no longer waits for `/bree folk`. **Who stands
where** is audited and tabled in `docs/arda-pins.md` under "Who stands here, and when": every body the chapter meets,
and whether the world stands it on its own or a page does - no giver was missing. **Open, one reading:** Gundabad's
stone stays at 5,584, 190, -6,830, the ammolite in the gate's facade, rather than the jump's own block 5,578, 190,
-6,833, which would put a caller inside a solid stone; his word settles it. **Not seen in a world:** no jump was taken
and no body was watched being stood.

**The walk itself has a sheet.** `docs/chapter-one-walk.md` is the quest-phase test sheet for chapter one: the
nineteen steps in the order the pages hand over, the block to arrive on at each, what has to be standing there,
which bodies the world stands against which a page does, what is allowed to be absent, and the six things a
failed stop has to report. The two images beside it are `docs/images/arda-map-places.png` - the whole of Arda
with every pin, milestone and road end, redrawn from `Pins.SOURCE` and `Marks` rather than from the old canon
anchors - and `docs/images/arda-map-places-chapter-one.png`, the Trollshaws as a plan at two blocks to the
pixel. **Not seen in a world:** no step was walked and the images are drawn from the code.

**The wall north of the city is measured, and a shorter `MOUTH_RUN` is the wrong way.** The apron outside the north
wall stands 223 at x 7,050 and 234 at x 7,100 two blocks out - 81 and 92 blocks over the floor at 142, and 95 and 84
under the crown at 318 - with the drawn river at 188 in a bed of 142 to 177 beyond it and a channel 46 deep. Patched
to 200, 160 and 120 and probed on the same lines, the apron rose to 251, 272 and 304 at x 7,050 and 271, 295 and 318
at x 7,100: shortening the run buries the city's rock skirt - at 120 the apron is flush with the crown - and steepens
the fall to the bank from 30 to 110 blocks over 82. Nothing was kept and `MOUTH_RUN` is 320. What would soften it is
a longer run (400 and 480, not yet probed) or the crest following the drawn country (option 3 in
`docs/rivendell-state.md`); the owner has the table and has not chosen. Method and table: `docs/HANDOFF.md`, "The
wall north of the city".

**The vale's fixes are generation passes, so the ground has to be made again to see them.** The 4 December trim
already took x 6,784..7,439 by z -4,032..-3,745 and x 7,136..7,439 by z -3,744..-3,599 out of `Rivendell
Generation`, so that window regenerates from this build on the next load - the towers and the x 6,863 wall with it -
while the city's own footprint, the nine blocks of apron beside its north wall, and everything outside the trim keep
the ground they were made with. A **second world** is therefore the way to see the whole face; the recommendation is
to keep the old save beside it and walk chapter one again. **Not seen:** no world has been made from this build.

**The Ford of Bruinin -> Rivendell road waits for the city.** The section the owner labelled so
(`tolkienmobs:roads/planned_6514_-3723_6552_-3838`) is in `Roads.BUILDS` under `rivendell`, so `Roads.waits` holds it
while `TownHalls.waits` is true for the city - `CityCommands.complete` - and `RoadCorridor` begins it from its own
ground the second the last band is down. **The ford is not held:** `ford_6260_-3407` raises at a world's first start
as it did before, and the gating first written for it is out of `Ford`/`CityCommands` again. **Not seen in a world.**

**The builds' walked coordinates are in the tables, and one town is held back.** The owner's list of 4 December 2026 -
seven towns with jumps, six milestones, and Weathertop - is recorded where each is read: the jumps in `Marks.VISITED`
(which outranks a pin for `/tmtp` and never moves a build), the milestones under `<place>.stone` pins with a
`Sites.STANDING` row, and Hobbiton's own in `ArdaMap.hobbitonMilestone`. `docs/builds.md` is the table, with what each
row now reads. **Michel Delving came in on its own blocks the same night:** the jump at 143, 100, -2746 and the milestone at
-34, 104, -2746 (6 east of the cut's corner pin, 177 west of the jump), and it is a town in the catalogue now with its
two language keys - the first list had Bree's blocks to the digit, which is why it was held back for an hour. Its old
`micheldelving` pin is still the block its cut is laid from, untouched. **Open - two readings:** Gundabad's stone stays on the
facade's ammolite (5,584, 190, -6,830) rather than the jump's own block, because a caller would arrive inside it; and
Bucklebury's jump (1,383, 98, -3,184) is 246 blocks north of the ground its pin was written on, which wants one look
in a world. **Not seen in a world:** no stone stood, no jump taken.

**Re-read 5 December 2026: the east's fall has moved since this was measured, and the reason given for it is gone.**
`giveWay`'s east half-plane was removed on 4 December and the run now comes from a field of distances to the drawn
river, so the east opens wherever the river is inside `WATER_REACH`; at z -3550 the crown still stands - 318 at 96 out -
but the line reads 322 at 16 out and 246 at 560 where this survey recorded 320 and 248, and 302 at 200 out and
290 at 296 against 311 and 298. The four items below are still the shape of the work; their numbers want re-reading
before any is built.

**The blend is measured, and it is a smaller job than the planting note says: the vale's crown only exists on the
east and south.** One `ardaSample` transect down each face (a `box` at eight blocks) says what the planted ground
actually stands at, and the west and north are not the vale's rock at all - `giveWay` has opened both to the water
that runs beside them, because the arm (239 blocks from the west face's far corner) and the stream (29 off the
north face) are both inside its 340-block walk, while the drawn river east of the city was on the side of the valley
`giveWay` never read - that half-plane is gone, and the east is open wherever the river is inside reach, as the
note above says. North is water from 52 out, 167 the stream's surface there and 142 its bed at forty-eight; west 199 at eleven and 156 at
sixty. East keeps the crown - 322 at 16 out and 318 at 96 (re-read on 5 December) - and south keeps it, 316 to 324 at
2 to 98. **What that leaves to blend, in order:** the fall's hand-back at 296 out, which arrives with `smooth()`'s zero slope and
lies level for thirty-two blocks before the drawing takes over (south: 263 at 258, 274 and 290 out, then 285 by 354);
the east crown, 96 blocks of flat 318 over a drawing at 287, the largest invented rock left and a plateau rather than a
mountain; the drape's sixty-block ring, now measured rather than inferred from the vale's heights: it leaves 138 blocks
of fill at the north wall over the opened half and 0 to 1 over the eastern half where the crown survives (17,483 columns
and 1,009,555 blocks), 88 on the west (19,188 columns and 797,100 blocks), tapering to nothing by sixty out - and it
takes 1,371 columns of the north stream's water under it, because the mountain is not exempt from the river it is
planted over; and shelves and talus on the fall, which cost no rock. **All of it moves ground only inside x 6291..7427
by z -4032..-3056** (the vale's 96 + 200), 4,464 chunks, and nothing outside. **For the road:** a pin inside that
rectangle is on ground the blend moves, and the arrival from the Last Bridge is in its south-west corner - that is the
stretch to hold, and any pin outside it can be built now. The measured account and the four items are the top section of
`docs/rivendell-state.md`.

**The water gate: the way out is a surveyed road, and the survey says it is level.** The mouth is open at world
z -3500 to -3489 in the cut's west edge, the shelf outside it is the vale's floor at 142, and the arm's water at the
mouth is 144 - so the only rise between the city's floor and the open vale is the three-block bank that holds the
water (`BANK_REACH` 12: 145 at the water's edge, one less a block out). Nothing has to be cut or stepped; what the
gate wants is a road, and it is the owner's to pin: `/tmroad pin <shelf x z> <mouth x z> urban` from the shelf's foot
to the arch's north bank, then `/tmroad build <minx> <minz> urban` standing at the near end. A road that names its kind
is held to the ground it crosses and cuts up to four blocks (`CUT_FILL`), which carries the bank; the arm is drawn
water, so the pass keeps the line off it and steps inland if the pin runs too close. **If it should read as built
rather than as a track**, the bank is the place for a flight - three steps down to the shelf - and that is a quay
rather than a stair, and it is the next decision here: nothing is hard-coded while it is not made. **On hold from
3 December 2026:** the road is the owner's walk and it waits for the terrain blend, because its last stretch runs
across ground the blend moves - the zone is the paragraph above this one.

**The path's mouth on the west face leaves at its own level now, and the stone closing it is still the cut's.**
`Dressing`'s new `edgeLine` reads a thin pier over an opening as the line the opening stands at, so the ring no longer
fills 63 blocks to the 210 and 211 end stone at 6587, -3465: the two pier rows fill 50 and 49 blocks to 197, the row at
-3463 fills to 202, and the path comes out onto a three-row shelf at its own level. 26 of the four faces' 1,309 edge
columns read the new way, drops of 8 to 14, so nothing else on the city moved. **For the road:** the end stone itself
(210 at local x 0..2, 211 at x 0..3) is inside the footprint, so a way out is a corridor through the cut's own three
columns - the road's, and the road is on hold. A re-dress takes the old fin down; nothing has to be regenerated.

**The vale's massif is the Imladris biome now, so the ring round the city is the vale.** `valley()` gave the floor the
valley's country and left the ring the drawn Trollshaws, which is what the drape's sixty blocks were dressed as while
the ground there was the vale's own rock; the country inside the wandering ridge is `IMLADRIS` now and past it the
drawing's, so the border is the crest. A survey walking in from the Trollshaws stops there rather than at the wall.
**Worth a look in a world:** the ring's grass and its spawning are the vale's; nothing was generated to check it.

**The staging plaza is sited: 6513, -3712, and the disc is drawn there again.** `Plaza.PLACED` is true with the
centre he marked on 4 December 2026 - the column he stood on in the vale west of the city, 74 west and 24 north of the
planted cut's corner at 6587, -3736, where the drawing reads 157 on the middle column and 156 round it. `RADIUS` 13,
the four-block rim and the hash floor are the signed-off shape and did not change, so the staging ground is what it
was, moved onto the corner he walked. It is a generation pass: a chunk made before this keeps its own ground and takes
only the clearing on load. **Still open on that line:** the road and the camps out of Rivendell to Glóin's camp at
8229, 180, -3654 - the camps and the goblin cave sit against the old city's ground and the old route, and he is
walking the new one.

**Rivendell is planted for good, and the ground round it is the decision now.** `ArdaMap.PLANTED` is true at
6587, 142, -3736 (floor 142, crown 318, footprint 544 by 384) and the old site's branch, dale and shoulder box are
off, so a world made from here raises the city and dresses its ring without a command. **What the vale draws there:**
318 from the first block outside the walls out to 96, then a 200-block fall to the drawn country - which is 155 at
the west face's foot, 182 north, 287 east and 249 south at 96 out, so the rim is 163 blocks of invented rock on the
west and 31 on the east, about 21.5M in the band. The city's own edge is already at the crown on three sides (local
176) and at 258 on the west, so the west is the face the vale is really shaping. **The options, ranked in
`docs/rivendell-state.md`:** (1) keep the vale and open the west to the river as it does now, shaping nothing else;
(2) no rim at all - the drawn mountain is the massif and the dressing's shoulder carries the country to the build's
own edge, about a fifth of the rock; (3) a crest that follows the country, at the crown only where the drawing is
under it; (4) shelves and talus on the 200-block fall, the Shire's terrace at city scale; (5) the water gate itself -
a road up the west shelf to the mouth, no terrain change. That ranking is before the faces were measured; the measurement, and the
four pieces of work it leaves, are the paragraph above in this section and the top section of
`docs/rivendell-state.md`. **The look owed:** a fresh world with the city raised and
the ring dressed, walking the west face and the arm.

**The stream along the build's north side now clears it by the 32 blocks he asked for, and its chunks are cut.**
It used to reach the north face's own line from x 6587 to x 6870, one block off the west corner. The reach is
shifted 32 blocks north in the mask, easing in from x 6480 to x 6560 so the junction with the confluence keeps
its drawn course; the south edge now stands 29 blocks off the face (32 within a mask cell of eight) and 45 to 93
further east. 1,182 chunks are out of `World Gen - Part Deux` for it (the two region files at x 6408..7152 by
z -3992..-3628, backed up under `run/chunk-trim-backup/20261203-055213`). **What to judge on the next look,**
with the build back on at `/tmcity raw 142`: that the north side has its room across the whole face, that the
stream still reads as one stream through the ramp - twenty blocks of it move 8 blocks at a time - and that the
ground it climbed onto (2 to 10 blocks higher, all of it the flank) has not put it in a slot. The bank pass is
what shapes that, and it has not been seen doing it.

**The fork's arm now comes out of the river, and its ground is cut out of the save for it to regenerate into.**
The arm was drawn to leave the split at 6462, -3538 and met the river twenty-eight blocks short - a tongue of
drawn bank ran between the two - so its head is moved fifty-four west and eighteen north to 6408, -3556, on the
same bearing and inside the river's own water: the arm east of 6462 is unchanged, and its first thirty blocks are
the confluence. It still reaches the mouth at 6586, -3497 fifteen across, 42 blocks south of where the drawing
had it. **The level is the build's, not the drawing's** - 150 at the head, one block of fall per thirty-one of
run, 144 at the mouth, 188 blocks of run - because the drawn ground is 150 under the head and 176 at the wall,
and a channel taking the drawing's own heights would run uphill into the city; that is `ArdaMap.CHANNELS`. **The
ground for the look is already gone:** 186 chunks out of `World Gen - Part Deux`, the two region files at
x 6392..6624 by z -3608..-3464, backed up under `run/chunk-trim-backup/20261203-062029`, so the reach makes
itself again when the world is loaded. **Then the build goes back on** - `/tmcity raw 142` - and the first thing
to judge is the junction: the arm should read as coming out of the river with no land between, and then the
gorge, which is the bank pass's. **One thing to know:** he took the fall as 14 blocks over 56 and 1 in 3; his
endpoints make it 6 over 188, which is 1 in 31, and that is what is built - if the head's water is meant to stand
higher it is the one number in `CHANNELS` and the grade with it.


**Rivendell's site is chosen and the cut is pinned to it: 6587, 142, -3736.** The middle of the build's
front face - the west wall, the side the drawn river comes from - stands on the block the owner read as water
at 6587, 158, -3544, so the cut's low corner is 192 north of it. **The reason it is the front and not the
lake's middle:** the drawn fork at 6456, -3570 is now **131 blocks west of the wall**, which is the room the
terrain work needs; anchoring the lake's middle on the same block put the split three blocks off the wall.
The city stands x 6587..7130 by z -3736..-3353 with its floor at 142, its front lake at 144 and its top at
318. `Pins.SOURCE` holds it and `ArdaMap.CITY_WEST`/`CITY_NORTH`/`PLANTED_FLOOR` follow; `PLANTED` stays
false, so no ground is laid and nothing is cut. **The look owed:** `/tmcity raw 142` standing anywhere in
Arda lays the whole 177-course cut with its low corner at 142 and writes nothing else - no marker, no drape,
no shoulder, nobody in it - which is the build on the drawn ground before any terrain work. **What to expect
there:** drawn ground of 159 to 283 under the footprint (mean 211, 14.50M blocks above 142, sixty-nine a
column), the ring thirty-two out at 219 mean and 284 worst, a twelfth of the 16-block samples wet, and the
drawn river crossing the front face over z -3564..-3512 at 159 to 167 - nine blocks north of where the
build's own mouth opens (world z -3503..-3490, dry at 176) and 9 to 23 courses above the lake, which is the
join to judge. The branch's own numbers (`BRUINEN_FORD_X`, `BRUINEN_OUTLET_Z`, the four legs) and
`SHOULDER_*`, whose box now falls inside the cut, are still the old fork's and want re-scouting before
`PLANTED` goes back on. The paragraph below is the cut before its site was chosen and stands as history.

**The cut is rebuilt from the owner's own Amulet trim and waiting to be looked at.** The first crop went wrong when
it stood in a world, so the owner went back to the original world - old format, so the slicing could not deal with
it - trimmed it in Amulet, converted it to 26.1.2 and put four ammolite blocks on the build's bottom corners: x 560
and 1103, z -640 and -257, at y 17, the build rising to y 193. The shipped cut is now **330 pieces, 544 wide by 384
deep by 177 tall, four bands**, cut from exactly that box by `build/tmp/cut_rivendell_world.py`; the four markers
are dropped and the box carries 78 block entities the old cut had none of. **What is owed: the look** - `/tmcity
raw` in `Mod Test` plants the corner under your feet and lays it with nothing around it, and running it again six
hundred blocks away holds a second copy beside the first. Four numbers are known and deliberately not acted on.
**First,** off the same pin the city now stands 5 blocks west, 5 lower and 66 north of where the 584-piece cut put
it, and its own floor is at local 2. That is read off the pieces and **seen in a world:** the cut's bottom
course is the ground the city stands on, the river at its front entrance runs three courses deep on it (local
0..2, surface at 2) with nothing beneath - 9,466 columns of x 0..242 by z 143..273 stop on that water - and the
ground beside it opens at local 3. In `Mod Test`, on flat ground at y -32, the cut laid with its first block at
y -31 puts that water on -31..-29 and its top at 145, 176 blocks above the first. An earlier note here said
local 1, then local 63; the second was the busiest open course in the box, which is the upper terraces and
their water at 48 to 65, and the floor is the lowest open ground rather than the commonest. The pin's height
and the valley's centre still want re-reading once the cut is walked. **Second,** `ArdaMap`'s valley is still
drawn to the old 554 by 512 footprint (`VALLEY_HALF_X` 277, `VALLEY_HALF_Z` 256) with `PLANTED_CROWN` 318 and
`PLANTED_FLOOR` 74, which leaves 272 blocks of floor each side of a 544-wide city and 67 of rock over its top.
**Third,** the build's water outlet now reaches
the west face between local z 233 and 246 at local y 0 to 2, so `BRUINEN_OUTLET_Z` (`CITY_NORTH + 303`) is about 63
blocks south of it. **Fourth,** the previous crop is kept at `run/rivendell_cropped/` and the 584-piece original at
`run/rivendell_original/`, both gitignored, so either can be restored with a copy. **Not seen in a world:** the new
cut is verified arithmetically and has not been raised.

**A camp's clear is a dome over the camp, not a shaft to the sky.** The inside cut used to take every column of a
camp's footprint down from its crown to the build's floor, so a tent pitched in a wood stood in a hole cut through
the wood with its trunks in a ring round the rim. `Drape` now clears the footprint's own oval grown by a block
(a sixteen by sixteen build takes a nine-block radius - just past its corners) and only to two courses over the
build's own top in that column; everything above stays, so the crowns still hang over the camp and the wood at its
corners is the wood growing over it. A build taller than the trees clears above them, because the cap follows the
build. The ring outside is unchanged: capped at the wall and eased to the country over twelve blocks, so the edges
are smoothed as before. Towns and the city keep their own passes. **What is owed: the look** - walk up to a camp in
a wood (Elladan's camp, Barachen's fire, the shelter camp) and see that the canopy is over it and its edges are
ground; a camp the world already holds is re-dressed once a session, so the next approach is enough. **Not seen in a
world:** compiled only.

**Michel Delving has its wood back on the ground the town has nothing in.** A seventh stage of the pass reads the
384 by 320 site a chunk at a time and gives every chunk holding no cell of the plan four to six oaks - never on a
lane, a yard or a field, only on the country's own soil, spaced four blocks apart and seeded by the chunk so the
same chunk grows the same trees every session. It runs after the earthworks and the folk, so nothing that moves
ground reads the new wood as country. A raise runs it; `/micheldelving drape` runs it too, because that pass begins
at the ring - which is how the town already standing in `World Gen - Part Deux` gets its trees without a piece
being laid again. The closing log line now ends `N trees planted in its empty chunks`. The leaves are written persistent (`LeavesBlock.PERSISTENT`) rather than given a distance, because the pass writes
with flag 2 and no neighbour update, so a default leaf would keep `distance` seven and moult on random ticks; the
trade is that felling one of these oaks leaves its crown. **What is owed: the look** -
`/micheldelving drape` in the standing town, then walk the outskirts and see whether four to six a chunk reads as
woodland or as a scatter; the numbers are `TREES_LOW` 4, `TREES_HIGH` 6 and `TREE_APART` 4 in `MichelDelving`.
**Not seen in a world:** compiled only.

**The biome drawing can be read as cells now, and the two countries that were in the wrong place are out of it.**
`./gradlew -I tools/sampleprobe.gradle ardaBiome -PprobeArgs="3 21 17 27"` prints a window of the drawing's 48 by 36
cells: one code per cell read at its middle, then the drawn heights at the same middles, then every cell whose own
blocks are not one country. It found Lórien painted at column 21 on rows 13-14, inside the Misty Mountains - its own
cell drawn at 147 against 177 to 238 either side of it - and Dorwinion painted twice, once at the Sea of Rhûn's
north-west corner and once four thousand blocks north in Rhûn's plain. Lórien is column 23 on those rows now, so it
is 23..24 by 13..18: a 1,024-block strip between the range and the Anduin instead of a 2,048-block one in the rock,
and the stray Dorwinion quarter-cell is gone. **Still loose, and left alone on purpose:** the range is five cells
wide (2,560 blocks) at rows 5..12 against two at rows 15..20, and its biome runs 19..23 while the drawn rock crests
at 22..24, so the corridor sits about a cell west of its own rock - tightening that is a quarter-cell patch read off
the poster's lines, not another fill, and it wants the poster in front of it. **Not seen in a world:** compiled
only; no world has loaded with the moved countries, and the borders still wander up to 192 blocks each way with the
world's own warp.

**The village by Weathertop has moved onto the Forsaken Inn's ground, is dressed as a town, and is a town in the
catalogue.** The owner's piece movement of 2 December 2026 - 32 blocks west, 16 south, a course of ground lower -
puts the cut's corner at **3,415, 136, -2,807** where it stood at 3,447, 148, -2,823, so the 143 by 104 town covers
x 3,415..3,557 by z -2,807..-2,704. One line in `Pins.SOURCE` is the whole of the move, and `Sites.SCENERY` still
raises it, its cut sitting at the pack's own `structure/small_medieval_village.nbt`. **The ground is a town's now:**
`Sites.sweep` hands the village to `Dressing` - the pass Bree and the Shire's village are dressed by - as one part at
its own corner, with a village's twelve-block shoulder rather than a camp's four-block cut, so the country standing
over the village comes off inside the footprint, the ground beside each field is graded up to it, and the ring is the
country again by the reach; the drawing's water keeps its channel. **And it is listed as a town called the Forsaken
Inn:** `forsakeninn` is in `Places.TOWNS` and the catalogue, its name pinned at the middle of the footprint, 3,486,
136, -2,756, so a world stands the name at a start, announces it inside a 280-block circle, offers it to a signpost
and accepts `/tmplace forsakeninn`. **What is owed: the look.** Load Arda and walk in - the town raises, its ground is
dressed, and the banner names it - and check how it seats on the new ground, which is the one thing the code cannot
answer: a build at a pin is seated on the highest ground under its footprint less half the drop, so the twelve blocks
he named come out of the ground at the new corner and not out of the file. If the piece still reads twelve high, the
answer is to pin its height (`Sites.ON_THE_PIN`) rather than move it again. **And the reach was the other half:**
the site is planned and recorded, but a town this size was never raised from its own pin, because `Sites.away`
measured to the middle of the footprint - 88 blocks from the corner the pin names - and `BUILD_REACH` is 64. The
distance is measured to the footprint now (nought anywhere on it), so standing on the pin raises the town.

**The second look: the trees, and 24 blocks west.** The town raises and its ground is dressed, and two things were
still wrong. The country's own trees stood in its streets - the drape's inside cut passes over leaves and logs on
purpose, so it cannot take them - and the whole build sat 24 blocks east of where the ground wanted it. `Sites.town`
now runs `Dressing.untree` before the drape: the cut is read once for the cells it draws wood in, and every other
leaf and log in the footprint comes off - once, on the laying, since a standing town's once-a-session re-dress would
otherwise take off a tree a player planted in a courtyard. The cut is planted at 3,391, 136, -2,807 (footprint 3,391..3,533 by
-2,807..-2,704), the name pin at 3,462, 136, -2,756, and the old and new ground is wiped with the site's record
excised again. **Seen in a world, and signed off:** his word of 2 December 2026, after the laying, is that it worked, and the world's own records agree - `sites.dat` holds the village `built 1` at centre 3,462, 152, -2,755 (the middle of the footprint seated on the ground, not the pin's 136) and `run/logs/latest.log` carries `The Forsaken Inn: 27913 blocks of the country's own trees came off the town` at 05:28:32. So the clear ran on the laying, the drape dressed the ground after it, and the town is a town. Nothing about the trees or the seating is owed any more, and the clear stays where it belongs: a standing town's once-a-session re-dress does not run it.

**The ford is signed off and locked: one shape, every crossing.** His word of 2 December 2026 on the crossing at
1,321, -1,762 is that the ford reads as a ford, so the shoal `FordShape` makes is what every entry in `Ford.SITES`
gets - the walk one course under the water, terraces to the bed, broken lips, layered deposit, the fan on the shallow
shoulder - and it is not to be retuned river by river. Nothing changed in the arithmetic to say so. **How a crossing
is added:** a row in `Ford.SITES` (the middle block, the axis the road runs over it on), which the first start of a
world that has not had that ford lays and records in `fords.txt`; a spot not yet worth writing down is tried with
`/tmford here [width] [depth]`, and the shape it reads offline is `./gradlew -I tools/sampleprobe.gradle ardaFord
-PprobeArgs="x z z|x width depth"`. **Leave alone:** `/tmford raise` in a world the start has already given that
ford - a second raise reads the shoal's crown as the bed and adds a course to the fan, and the command now says so
first. **Not seen:** a deep or wide river is still the drawing's arithmetic, and the second crossing (below) has been
read but not laid.

**A road wades a written ford now, on both crossings.** `Ford.water(x, z)` answers a column of a ford's own footprint
with the shoal's walk, `Roads.water` asks it before it asks the routes, and `RoadPlan.sections` keeps such a run as
`<leg>_ford_<n>` - a road section between the two dry columns rather than a span - so the grade goes down the bank,
the paving carries the shoal in the shoal's own stone, and nothing is stood. The new leg 6,205 -> 6,290 on -3,407 is
planned straight for the reason the Last Bridge leg is: searched, it met water in four runs and none was the ford.
**Leave alone:** `MAX_SPAN` - a written ford is asked before the span, so width no longer decides a crossing that is
written down. **Not seen in a world:** a leg already laid keeps the bridge or the stone bar it laid until `/tmroad
forget` and a re-plan.

**A second crossing is written down, and it is the drawing's own numbers.** The owner sent four photographs of the
two banks of the river west of the vale on 3 December 2026 - 6,244 and 6,276 on z -3,407, water at 145, the beds 134
to 141 under it - and asked for a ford there. `Ford.SITES` holds `ford_6260_-3407`: the middle block and `x` for the
axis the walk runs on, thirty-one columns of water from 6,245 to 6,275, crown 144 (one under the surface), the fan
on the +z shoulder. `ardaFord` reads 813 columns and 4,473 blocks, 138 of them the fan's sediment, the walk on 281
columns and terraces at 3, 5, 7 and 9 below it. **Nothing was retuned:** the shape is the signed-off one and the
entry is a row and nothing else. **Not seen:** the next start of a world that does not hold the name in `fords.txt`
raises it, and no block has been laid yet; the west edge of that crossing is frozen in the save the photographs
came from (ice at 6,245, 145), so the shoal there stands under ice rather than in open water.

**The vale is off the Misty Mountains' crest now, and the range stands on its own rock on both sides.** The audit's
last finding was `GLADDEN` on column 24 rows 7-14 - the highest ground in the corridor at 213 to 289 blocks against
143 to 258 where the river runs - and it is the range's: the mountain is columns 20..24 at those rows, the vale 25..26.
The mirror of it was at the west, where the mountain was painted over column 19 on rows 7-11 at 114 to 140 blocks,
the lowest band of the corridor, so the Ettenmoors and Rhudaur took those rows back and the range kept five cells on
its crest rather than six across the slope. Lórien is one column now, 24 on rows 15-18, the shelf
drawn at 178-214 between the crest at 23 and the river at 25-26; its rows 13-14 are gone because there is no shelf
there to stand on. **Read it yourself:** `./gradlew -I tools/sampleprobe.gradle ardaBiome -PprobeArgs="5 20 18 27"`
prints the cells and the drawn heights at the same middles, so a country on the wrong ground shows as a number
against its neighbour's. **Not seen in a world:** compiled only - the change reaches chunks generated after it, and
no world has loaded since.

**The southern stretch of the range is checked cell by cell, and one more foot came off it.** Reading rows 17-20
at 64 blocks across each cell rather than at its middle (`ardaSample -PprobeArgs="box 4608 -1536 8704 512 64"`)
found column 20 on rows 17 and 18 drawn 136-199 and 109-212, with nothing and an eighth of those cells over 200, while
the rock stands at column 21 at 88 and 78 per cent - so they are Firien's now, the country that held the foot below
them. Column 23 on row 18 stays the mountain although its middle reads 157: 70 per cent of the cell is over 200 at a
mean of 213, which is the crest and not a slope. **Left alone on purpose:** column 23 on row 19 (mean 179, 22 per
cent over 200 - within seven blocks of the shelf Lórien stands on) and column 22 on row 20 (98 per cent over 200).
**Not seen in a world:** compiled only; the cells reach new chunks.

**Lórien stays one column, and the measurement that decided it is in the repo.** After column 24 became mountain the
open question was whether Lórien should get its rows 13-14 back; it was answered by reading the drawing at 64 blocks
across every cell it touches (`ardaSample -PprobeArgs="box 6144 -3776 7808 -2432 64"`, 594 columns across the dale
east of Moria's gate). Column 24 on row 13 is 235-294 with every sample over 200 (mean 266) and on row 14 it is
190-290 at a mean of 244; column 23 beside them is 153-283 and 244-293. Lórien's own shelf cell, column 24 on row
15, is 161-232 at a mean of 196 - so a northern cell would stand 40 to 70 blocks above the wood below it. The low
ground is column 22, the dale's floor at 132-231, and column 25 at 165-190, which is already the Anduin's vale.
**Decision:** one column, 24 on rows 15-18, and no code change. The full table and the rejected quarter-cell are in
`docs/HANDOFF.md`. **Not seen in a world:** unwarped drawing heights only.

**The five other ranges are audited: three were a corridor out of place and are fixed, one is a real question, one has
nothing to fix.** Every cell was given its min, mean, max and share of rock, then each vale or wood cell compared with
the mountain cell it borders; clear meant 15 blocks above that neighbour with three quarters of it over 200.
`ERED_MITHRIN` now holds row 7 across columns 25-32 (245-276, all over 200, against its own 197-246 one row north),
`BLUE_MOUNTAINS` holds column 6 at row 16 (234, all over) and `ASH_MOUNTAINS` holds column 37 on rows 27-28 (243 and
244, 94 per cent). **`WHITE_MOUNTAINS` is on its crest now:** rows 27-28, row 27 across columns 15-29 and row 28 across 16-29, with row
26 handed back to the ground - Gondor from column 11, Rohan from 23, the same land row 25 is. Row 28 stops at column
16 because column 15 there is drawn at 125 and painted sea. The audit went from four clear cells to one, and the one
left is the eastern end: Gondor at (29, 25) drawn 242 and all rock against the range's 167 at (28, 25), with (29,
26) and (29, 27) close behind at +83 and +95 and under the rock line. At column 25 the drawn ridge steps a row south
- row 28 there is 161, row 29 is 240 - so the range stops a row short of its rock at that end the way it did in the
middle before. Low-ground mountain cells fell from 111 to 90, the White Mountains' own from 24 to 13. **Open:**
whether the east end takes row 29 at columns 24-27, or the ridge is accepted as the drawing has it; nothing further
was moved.
**`IRON_HILLS` needs nothing.** Left under the line, each below the mountain it borders: Mirkwood (7, 33) 206, Eriador
(17, 6) 197, Nurn (27, 38) 207 and (28, 38) 197, Lorinand (16, 24) 219 and (17, 24) 216, the Anduin's vale (11-13, 25)
225, 223, 214. **Also found, not touched:** a hundred-odd mountain cells drawn on ground no mountain would own, the
White Mountains' western cells at a mean of 31 among them. **Not seen in a world:** compiled only.

**The audit is a task now, so a bad fill no longer waits for someone to walk into it.** `./gradlew -I
tools/sampleprobe.gradle ardaAudit -x createMinecraftArtifacts` reads the whole drawing in about nine seconds and
prints every vale or wood cell standing above the mountain beside it, then every mountain cell drawn on low ground.
`-PprobeArgs="64"` reads each cell sixty-four times instead of sixteen; `-PprobeArgs="128 24 29 18 24"` a window of
rows and columns. **Run it after any fill change** and compare: a cell that has appeared in the clear list since the
last read is the one to look at. **Its first reading** is one clear cell - Gondor at (27, 21), mean 263 and every
reading over 200 against the White Mountains' 219, which is the crest left open on purpose - six near enough to read,
and 111 mountain cells on low ground, WHITE_MOUNTAINS 34 of them, ASH_MOUNTAINS 32, HITHAEGLIR 26, BLUE_MOUNTAINS
18, IRON_HILLS 1. Those 111 are the pass the audit says is still owing, not a regression. **Not seen in a world:**
unwarped drawing only.

**And the other ranges sit a cell north or west of their rock too, in the same sense.** Hithaeglir paints
columns 19-23 with its rock at 22-24; the Blue Mountains paint 3-5 with theirs at 5-6; the Ash Mountains' west
wall paints 34-36 with its at 36-37. Each shows on the axis its own shape runs along - a north-south range
reads as a column east, an east-west range as a row south - so it looks like one offset of about a cell rather
than separate slips. Ered Mithrin is on its rock now that row 7 is its own; the Iron Hills are not off their
rock, they are drawn low (132-157 across all ten cells with no rock within reach); Gundabad is at 206 against
211 east. **Nothing was moved** and nothing is proven - five ranges is a small sample.

**Rauros: the lake is in the drawing after all, as a circle in the river mask, and the falls are not there - marked
for later.** Nen Hithoel is not a lake sheet; it is a filled oval in `rivers.png`, **x 8744-9336 by z 1228-1385**,
about 570 by 150 blocks, where the Anduin's channel is 64-80 wide above and below it. Read with `ardaSample
-PprobeArgs="box 8600 1100 10200 1800 16"` and `box 8700 1300 9500 1300 32`, and the masks read directly on top of
that. **The basin is real; the water level is wrong.** The bed inside the oval is 111-116 and the ground at its south
rim 130-134, but the water is 122-126 - river water, following the channel's grade rather than a lake's - so the
three places where the ground inside the oval rises to 125-130 stand dry. It reads as a ring of eleven-block water
with reefs in it. **The outlet is a cut straight through the rim:** at z 1440 the channel is bed 114, water 125, with
banks at 130 (x 9260) and 134 (x 9340). Below it the river runs narrow to about z 1740, where the Wetwang widens, and
the water goes 125 to 117 over a thousand blocks - one block every two hundred, no step anywhere. **So the relief is
already drawn:** the rim is the fall's face, and the river is a channel cut through it. What is missing is a lake
level above the downstream water and a lip that is not cut through.

**Options, with what each costs** - nothing has been done.

1. *A lake sheet for the oval* - `lakes.png` and `lake-ids.png`, a level near 131, baked with
   `tools/arda_lake_ids.py`. The sheet machinery exists to give a lake one water level of its own instead of the
   ground's rise and fall, so it would flood the reefs and flatten the surface. Cost: one bake, one level constant,
   one probe run. Risk: an asset every world shares, and 131 leaves nine blocks of fall to the Wetwang's 122.
2. *A hand-laid lip in `groundHeight`*, the way the Gundabad pass, Imladris' valley and the Bruinen's fine bake
   already are: a small `rauros()` holding the lake at its level and dropping the channel 16-20 blocks over a two-to
   -eight-block run at the outlet. This is the only one that can hold a face - `height.png` is eight blocks to the
   pixel and read bilinearly, so any step baked into it smears over 8-16 blocks and reads as a rapid, while a
   function applied after the read does not. Cost: a function, constants, an evening of tuning. Risk: relief the
   poster only implies, and the water still has to be pinned or the fall just follows the ground.
3. *Deepen the downstream channel instead of raising the lake.* The bed below the lip is 114 and the ground round it
   140-155, so cutting the first 100-200 blocks to about 110 gives a fall of 131 to 116 without touching the rim.
   Cost: the same hook as 2, smaller. Risk: a gorge deeper than the drawing has, and still no flat lake without 1.
4. *A `Falls.SITES` table, one shape everywhere, like `Ford.SITES`* - `(x, z, axis, drop, run)`, laid at world
   start and recorded in a `falls.txt`. Cost: a new path in the hottest read in the mod, plus the per-world record.
   Risk: the largest blast radius of any of them; a fall is a water-level discontinuity more than a terrain feature.
5. *A built face at the lip* - a pinned structure with a sheet of water, standing on the twenty-block drop the rim
   already has. Cost: a template, a pin, a walk. Risk: Arda is drawn, not built, and the river still flows flat past
   it unless the channel is cut.
6. *Accept the rapid* - do 1 only and let the river leave the lake through the cut it has. Smallest, honest at this
   scale, but not the landmark.

**What it looks like it wants:** 1 and 2 together - lake sheet at 131 (the rim's own height, nothing invented above
it), downstream bed cut to 110-112 for the first 150 blocks, which is a 17-19 block fall over a four-block run into a
pool. **The two numbers that decide the level:** how much the Wetwang below can lose without drying (its water is
122 now), and whether the rim at x 9260-9340 holds 131 without spilling round. **And the geography round it is still
a row short:** the Emyn Muil is one row, (22, 29-30), the Dead Marshes begin at z 1536 straight under it, and the
Anduin at those latitudes runs x 8768-9280 inside the Wetwang's own cells, so the marsh stands on both banks.
**Check in a world first:** walk the Anduin from Lórien's southern end to the Dead Marshes and judge the flat river
and the two-bank marsh on the ground. **Not seen in a world:** drawing and masks only.

**Nen Hithoel waits on the owner's own walk, and the sheet is not to be drawn before it.** The lake sheet is the
first of the six ways above and the shape needs no invention: the oval is already drawn in `rivers.png`, x
8744-9336 by z 1228-1385, so the sheet is that oval lifted into `lakes.png`, baked with `tools/arda_lake_ids.py`,
at a level near 131 - the rim's own height, nothing invented above it. Two numbers decide that level and only a
walk settles them: how much water the Wetwang below (122 now) can lose without drying, and whether the rim at x
9260-9340 holds 131 without spilling round. **The same walk is wanted anyway**, for the falls and the rest of the
area's features, so nothing is drawn until it has happened. **What to bring back:**
the water's own surface at the oval's four corners and both ends, so the level is read and not assumed; where the
water actually leaves at the south end, and the drop from that lip to the channel below it; the Wetwang's
waterline at three or four points under the outlet; the rim's height along x 9260-9340, which is the one thing that
says whether 131 spills; and whether there is ground standing between the Emyn Muil's southern face and the Dead
Marshes' edge at z 1536, which is the row the geography is short of. With those five the level is arithmetic, the
falls can be sized against a measured lip rather than the drawing's round rapid, and the sheet is one paint and one
bake. **Not seen in a world:** nothing drawn and nothing built.

**The reference does not draw four canon landmarks at all, and it is measured now.** The Mirrormere, the Hoarwell
past its 600-block stub, the Carnen and the Harnen have no geometry in `rivers.png`, `lakes.png` or `height.png` -
and none in the painted layers the masks were cut from either, so they are gaps in the reference rather than bake
drops. The coordinates, the distances measured and the method are in `docs/arda-map-gaps.md` under "What the
reference does not draw at all", beside the cell-offset table.


Everything this log is waiting on, in one place. **This section and the newest paragraph under it are the only current
status** - the log below is history, newest first, so a `PLAN_VERSION` in an older paragraph was the pass when it was
written, and the worlds it names are the ones the town stood in then: `Michael Delving - 3` and `- 4` are not in
`run/saves` any more. The town lives in **`World Gen - Michael Delving`** (arda), whose note now reads
`tolkienmobs:arda -40 104 -2740 438-911995e 15` - the plan's own 438 pieces at pass **15**, so the byre and the
chandler are down their course and laid. **Michel Delving is done**, and the paragraph under this one is why the towns
round it are too.

**The ford comes up with the world now, so a fresh world has it without a command.** `Ford.onServerStarted` raises
every crossing in `Ford.SITES` in the Arda level on the first start that has not had it, and writes the name into
`fords.txt` in the world's folder so a restart leaves it alone - a second raise would read the shoal's own crown as
the river's floor and add a course to the fan. That file is a fact about the world, so a crossing added to the table
later still comes up in a world already started. **What is owed: the look.** Load the fresh world, go to Arda at
1,321, -1,762 - the river south of Hobbiton, where the Greenway road crosses - and see the walk one course under the
water, the terraces stepping down to the bed either side of it, the fan's sand on the shallow shoulder and the stairs
and slabs where each terrace gives way. The log line `Ford ford_1321_-1762: N blocks over M columns` is what the
start thinks it laid. **Not seen in a world:** compiled only, and the numbers a world lands on are the world's own -
the bank cut and the channel's levelling can move a bed a course or two from the drawing's 1,042 columns and 5,149
blocks. **And one thing to leave alone:** `/tmford raise ford_1321_-1762` in a world the start has already given it
lays a second course over the fan; the command now says so before it does.

**The ford's shape can be read offline now, and the numbers are the crossing's own.** `FordProbe` prints what
`FordShape` makes of a crossing the way `RoadProbe` plans a leg - section, terraces, block mix, counts - off
`ArdaMap.sample` with no world and no block raised:
`./gradlew -I tools/sampleprobe.gradle ardaFord -PprobeArgs="1321 -1762 z 7 1"`. The shape moved into `FordShape`
for it, so the world and the probe read one arithmetic rather than two that agree until one is edited. **At 1,321,
-1,762:** water 70, 41 columns of water from z -1782 to -1742 with the bed at 59 to 60 under the middle, crown 69,
1,042 columns and 5,149 blocks - 196 of them the fan - and the walk 1 course under on 337 columns with terraces at 3,
5, 7 and 9 courses under the surface, 152, 135, 113 and 109 columns each. **What is still owed:** the look in a
world, which is `/tmford raise ford_1321_-1762` - the probe reads the drawing unwarped, so the bank cut and the
channel's levelling can move a bed a course or two from what it prints, and only the world has the blocks.

**The ford is an eroded shoal with terraces now, and no world has one.** The owner's ask of 1 December 2026 was a
crossing that looks like water has worn it rather than a giant stone block, with the cross-section of a natural shoal:
a walkable shelf one block under the surface, ledges stepping down to the bed, boulders, fanning sediment and a ragged
edge. `Ford` now lays the crown one course under the water (it was two) on a path five to nine blocks wide whose edges
wander; steps down two courses every two blocks over a twelve-block shoulder to the river's own bed; breaks each
terrace's lip with waterlogged stairs and slabs where the ground beside it stands lower; layers the deposit from
gravel, cobble and mossy cobble on top to tuff and stone at the foot, with cobble running in ribbons along the walk;
and spreads a one-course fan of sand, gravel and clay over the shoulder the water runs shallow over, thinning to
nothing six blocks past it. Nothing is cut and nothing reaches the surface, so the river keeps its level and its run.
**What is owed:** a look at it in the world. `/tmford raise ford_1321_-1762` lays the crossing written down, and
`/tmford here` lays one under you, across the axis you face, with the default depth 1 or any depth from 1 to 4 as a
third argument. What to look at, in order: whether the walk reads as a path rather than a wall across the river (the
ribbon of cobble through it is what to follow); the terraces on both sides, and whether the steps down are visible
through the water or lost in it; the fan's edge, where it thins into the river's own bed; and the two ends, where the
ford meets the dry bank one course up. **Not seen in a world:** compiled only - no block of the shoal has been laid.

**The road from Michel Delving to the river at the last bridge is walked and good, and so are the towns along it.**
The owner walked out of Michel Delving's east gate on 1 December 2026, along the Hobbiton road, through the village and
down its arms to Bucklebury's west edge where the stone span crosses, and his answer is that there are **no issues
identified** anywhere on it. **Michel Delving, Hobbiton and Bucklebury are closed with the road, and so are the two
checks that were still standing on them:** Brandy Hall's water - the one-cell staircase climbing sixteen courses in two
places with 133 open faces against the template's own air - reads fine in the hall as Bucklebury stands, so it is not
the spill it was feared to be and neither a channel of its own stone nor taking the water out is owed; and the town
hall's 32 signs and the market's one stay blank, which is what they are, closed by his word with the town rather than
by a look at the boards - if they should say something, the map in `tools/michel_builds.py` that wrote `notice.nbt` is
still what would write them. **Still owed by his word of the same day:** the stairs and the trapdoors, deferred to
maintenance below, and nothing else on this road. **Not on this walk, and still open:** Bree, which stands beyond the
river at 2,030, 119, -3,601 with its twenty folk, Barliman's block and his face still unread; the ford at 1,321,
-1,762, which is on the Greenway road rather than this one; Weathertop, still unraised; and the village plans and the
Small Medieval Village, which are generation rather than a road.

**The stretch out to the Last Bridge is planned straight now, and the world still holds the search's line.** The
leg is in `Roads.NETWORK` as `planned_5029_-2803_4956_-2803` - `Kind.WILD`, three wide, from the pin he stood at
5029, -2803 west to 4956, -2803, one block beside the East Road's own end - with `lastbridge` against it and the new
`straight` flag set, so it is the line between those two blocks rather than a search: 74 blocks, and the Mitheithel
is one span stood from `last_end`/`last_middle`. The word still does its own work: `Roads.BRIDGES` names no block on
the water for the Last Bridge, so a span is the stone bridge only by the pieces its plan was written with. **What
the flag is for:** the search priced a lane of sidling at 1.5 against sixteen blocks of travel and a toll per wet
lane, so it left the line, crossed the river three times and reached seventy blocks north of the pin - the looped
causeway the owner saw. **Still to do, in `World Gen - Michael Delving`:** that world keeps the seven sections the
search found - four dry at 65, 40, 113 and 48 stations and `_bridge_1` to `_bridge_3`, every span with `last_end` and
`last_middle` at deck 116 - because a plan is read back from its own store, so `/tmroad forget` at any block of it
and then a re-plan lays this line over the same ground. **Not walked since:** nothing has been re-planned, laid or
looked at on this build.

**Not started.**
- **Which of the five hobbit plans the village actually places, and the weights rebalanced from it.** Blocked:
  `VILLAGES.md`'s verify command names `tolkienmobs_villages` and `build.gradle` registers that namespace, but there are
  no game-test sources in `src/`, so the server starts and finds nothing. `World Gen - Michael Delving` holds no
  villages - 3,929 chunks read, only `ttmruin_small` four times and `ttmruin_large` once. What is needed is a world
  with Shire villages generated, then a census of each chunk's `structures` starts.
- **The Small Medieval Village** - cut as `structure/small_medieval_village.nbt`, 143 by 19 by 104, 35,105 blocks, and
  it has no site. Give the location and the plan row follows.

**Deferred to maintenance, by the owner's word on 1 December 2026.** The stairs and the trapdoors are set aside
rather than dropped: turning 749 of the pieces' 2,780 stairs and matching a trapdoor sweep is tedious work a piece
at a time, and the time is better spent on substantial items first. Nothing below blocks anything else, and none of
it wants doing in halves - a piece half-turned reads worse than one unturned.
- **The roof stairs of the eight pieces the mill's rule has not been run on** - trading hall 225 of 350, blockhouse 192
  of 667, town hall 149 of 796, Mathom House 109 of 482, granary 18 of 159, well 15 of 83, cottage 4 of 21, market 0 of
  23; `tools/stairs.py --only <piece> --write`. The mill itself is written (197 east became 161 east, 21 south, 16
  north, 1 west; 199 stairs, 3,392 blocks unchanged). The blockhouse's and the Mathom House's are the two the owner
  named: he placed one spruce stair in the blockhouse by hand as the way the rest should read, and the Mathom House's
  are to be turned a quarter clockwise.
- **The trapdoors** - the Mathom House's four, which the owner fixed by hand and the rest of that piece are to match,
  and then the general sweep: his reading is that most trapdoors in the pieces should stand in the up position. No
  survey of the pieces' trapdoor states has been written yet, so what the sweep would turn is uncounted.
- **The stair rule's shape property** - a corner stair on a hip still reads straight; a second pass that recomputes
  inner and outer corners is the natural follow-up, and the 2,031 of 2,780 stairs the rule cannot read stay as they are.

**Elsewhere in the pack, from the log below.**
- **Weathertop** - planted and still unraised in `World Gen - Michael Delving`, whose record holds the pin itself as its
  centre: the next walk re-seats it to `3241, 146, -2813` and raises the hill once a player is within 64 blocks of
  *that* block, the middle of the footprint rather than the pin. The reach was measured from the pin - the north-west
  corner - until 1 December 2026, which is why walking up to the hill never raised it. The look owed is the north and
  east feet on the approach: ground falling at about a third of a block per block rather than as a face, and the hill
  bedded into a slope that falls 138 to 170 under its footprint.
- **Bree** - twenty folk stand only in a world started with the pin; a town that already holds Bree needs `/bree folk`.
  Open looks: whether twenty reads as a town, the face on the human model
  (`middle-earth/barliman_butterbur.png`), and the block under Barliman at 132. The north-west bank cut (`DRESS_VERSION`
  3) is compiled only; a world holding the town raises and dresses it again on its next start.
- **The ford** at 1,321, -1,762 - `/tmford raise ford_1321_-1762`, then look at the two landings and the shoulder on
  the deep side. 842 columns of bed, nothing laid yet.

**The byre and the chandler are a course lower, and Michel Delving is finished with them.** The owner walked the
town at 14 and the picture of it is the byre from the hill north of it: a 50-by-41 box standing whole on its own
terraced garden, a course over the north lane, with the chandler a course over the works lane behind it. Both are
`lift` rows, which is the knob for a piece that stands wrong while its template is right, so the byre's is **-1** and
the chandler's is **-2** - one more down than twelve stood it, after the turn that pass gave it. `michel_plots.py
--write --write-plan` rewrote the plan from its own table rather than by hand: two rows moved, `byre 4 -3 -102 0` and
`chandler 44 -2 -126 180`, and the other 436 are byte-identical; **59 templates, 320 boxes, 0 overlapping pairs, 92
doors walked, all clear**, and `michel_survey.py --write` prints the same ground it did before, because the surveyed
seat is the drawing's and not the lift's. `PLAN_VERSION` is 15. **Not seen in a world:** the two rows are the table's
only; `World Gen - Michael Delving` stands at `438-3206cc03 14`, so its note answers for neither this plan nor this
pass and the next walk in lays the 438 again.

**The new burrow is draped like the mayor's hill.** `Fall` rows name a piece and the reach it is given on each side, and the earthworks build every one of them: the mayor's hill (north 7, east 17, south 30, west 0 - the west face is the burrow lane's cut) and the new burrow (north 10, east 8, west 8, south 0 - its south side is the garden gate on the south lane). Both crowns come from `Shape.foot()`, so a bank rises to the compound's own mound rather than to the oaks on it. `PLAN_VERSION` is 13, so a town laid at twelve is laid again or draped: the hill is 6,984 columns and the bank 1,764, banded 400 at a time. **Not seen in a world:** the bank is arithmetic until a town is raised or draped at thirteen.

**The mill is four courses up, the trading hall and the well one down, and the chandler turned about and one down.** Plan rows take a `lift` now - positive raises a piece off its ground, negative sinks it - which is the knob for a piece that stands wrong while its template is right. The mill: 96 -4 61. Trading hall: 60 -3 -57. Well: 27 -3 -20. Chandler: 44 -1 -126, at 180. `PLAN_VERSION` was 12 at that pass - 13 now - so a town laid at eleven is laid again. **Not in this pass:** the blockhouse's and mathom house's stairs and trapdoors and the general trapdoor sweep - all three still open, in the list above.

**The hobbit holes hold fifteen hobbits between them, the town's burrows are planted differently, and the Small Medieval Village waits as a structure.** `House` takes `extraResidents` - solid floor blocks with room above, one per villager - so the old house holds three, the baker's three, the largest plan four, the compound three and the small burrow two, where every plan held one. The compound's wet blocks are dried in its own file now, so both the town's copy and the village's are dry. `tools/hobbit_holes.py` plants each timber's garden differently (allium and cornflower, the plan's own, four tulips). The new world's village is cut as `structure/small_medieval_village.nbt`, 143 by 19 by 104 and 35,105 blocks, awaiting a site - give the location and the plan row follows. **Not seen in a world:** the extra residents are sockets in the copies and no village has generated with them, the new gardens have not been walked through, and the medieval village has not been placed anywhere.

**Every chest a Shire town and village builds is stocked, three tables by the room it stands in.** `hobbit_larder` is the pantry - and what a bakehouse, a dairy, a tearoom, an inn or a market sells; `hobbit_stores` is string, wool, leather, iron, coal, planks, bottles, a seed tin and the one tool that works them; `hobbit_keeping` is the pipe and three pipeweeds, a book, the flint, the jar of coppers and the parlour's record. No quest item is in any of them, since none has a use a household would keep. A burrow's chests are chosen by the course they stand on - stores below the door's course, larder on it, keeping above it - which gives house 4's copy 3 stores, 9 larder and 7 keeping and house 5's 2 larder and 1 keeping. The village's copies are stocked at datagen time by `chestLoot`, Michel Delving's 166 chests in 22 pieces by `tools/michel_loot.py` (59 larder, 68 stores, 39 keeping). **Not seen in a world:** no chest has been opened and no table has been seen roll, so the weights are still only arithmetic; the pieces' own blocks are unchanged.

**Five hobbit holes in the village, and Michel Delving's holes are the plan drawn for it.** `house_4` (26 by 16 by 32, a walled compound with a gated garden and a cellar in its bank) and `house_5` (15 by 10 by 16, an arched way in under a walled garden) join the hobbit village's house pool at weight 6 each, so it draws on five plans. The compound's village copy gives up two of the six rows under its door - `House`'s new `cut` - because the game refuses a doorway more than four rows above a piece's bottom; its own file keeps all six. In the town, `tools/hobbit_holes.py` writes `hole_a`, `hole_b` and `hole_c` from house 5 in lebethron, oak and dark oak, and `burrow` from house 4 whole, so the holes on the Cross and the low lane are houses instead of thirteen-block stand-ins and the compound stands on the south lane at 88, 25. `PLAN_VERSION` is 11. **To do:** generate a Shire village and look at the two new holes in it - house 4's garden gate is three rows in from the street on its south edge, so the street meets the garden rather than the gate - and `/micheldelving raise` in `Michael Delving - 4`, then look at the hole rows' new proportions and at the walled burrow on the south lane. **Not seen in a world:** the copies and the plan only.

**The double arm is two heights now, not four: `level` 1 and 3 are gone and an `upper` says which half of the cell the pair takes.** The missing variants were the symptom; the block's own `shape()` (`level * 4`) and its doc put step 1 at 4-12 pixels and step 3 at 12-20, one mid-cell and one through the ceiling, and nothing ever placed either - so the state space was wrong, not the blockstate. `facing` + `upper` is eight states over the two models already drawn, `compileJava` 0, no client run. A world holding an old `level` 0/2 board falls back to south/lower and wants replacing; no piece carries one.

**The byre and the trading hall are their original files again and are laid whole, by their own lowest block, so neither is sunk in the town's lawn.**
Both came in as banks - `byre.nbt` carries a terraced garden under its door course and `trading_hall.nbt` a six-course stair under its own - and the plan seats a piece by the block under its doors, so twelve and six courses of each were buried and the piece's own bank read as a pit in the town's ground. The two levelling passes that moved their geometry are undone and both rows are marked `sit="bottom"`: the plan writes `byre 4 -2 -102 0` and `trading_hall 60 -2 -57 0`, so the piece's lowest course is the block it stands on and its bank rises from the lane instead of the lane being cut into it. Their broken states are repaired - the byre's door is one door again (`facing=south`, `half=lower|upper`) and the hall's buttons are `face=ceiling`, with its doors' halves paired - and a re-read finds 0 unreadable values and 0 blocks to dry in either file. `PLAN_VERSION` is 10, so a town an earlier pass laid is laid again. **To do:** `/micheldelving raise` in `Michael Delving - 4`, then look at the byre's north side, which should read as a terraced garden rising to the byre rather than a pit in the lawn, and at the hall's front stair, which should climb from the north lane to its doors. **Not seen in a world:** the files and the plan only.

**The pack's street pieces are cropped, re-timbered and placed - nothing has been laid from the plan yet.**
Ten templates come out of `rebirthmedievalpack.nbt` through `tools/michel_pack.py`: five planters, the brick lamp post, the white-wool market stall and three crop beds, with the display board dropped, each cut from its own base course so its rim or farmland sits flush in the ground, and the crimson/mangrove/jungle/acacia/cherry/birch timber re-cut in spruce and dark oak (plus concrete to wool, copper and iron to spruce, granite to cobble, mud brick to brick). Four stalls round the market square, five planters on the verges, four lamp posts at the junctions and the works lane's end, and carrot, beetroot and wheat beds by the granary; the table is 55 templates, 314 boxes, all clear. **To do:** `/micheldelving raise` in `Michael Delving - 4`, then look at the square's four corners, the High west's verge and the granary's field - and check the lamp posts: the pack's is nine courses tall, against the town's own four-block lamp, so it may read too tall beside the houses. The pack's bigger slab-canopy stalls were left out of that pass; they are in the town now, with the plan at 438. **Not seen in a world:** placed in the plan only.

**The pieces' unreadable state values are rewritten: 598 cells in 26 pieces, and the `NbtUtils` warnings stop.** Doors `half=bottom|top` -> `lower|upper` (38 cells in six Michel Delving pieces), wall sides `true|false` -> `low|none` with `tall` only where a solid block stands over the wall, which is `WallBlock.makeWallState`'s own rule (541 cells, Bucklebury's 20 tiles), and `stone_button facing=down` -> `face=ceiling` + `facing=north` (19 cells, town hall and trading hall). A re-read of all 26 finds 0 unreadable values and the same 953,200 blocks in the same places; a world sees them when the town is laid again.

**The waterlogged leaves were cut into the pieces: Brandy Hall's 5,688 wet leaves and Michel Delving's byre hedges are dry in the files, and the mill's launder and the byre's two high water bodies are closed.**
Read out of `Michael Delving - 4`, the byre's plot held 502 water cells against 219 in `byre.nbt`: the pond's 172 were there exactly (held), and 330 were flowing water at y 93..100 off the trough at course 6 and the spout at course 8, sheeting over the garden - though the blue hedges there were cut wet, not soaked by it. Those two bodies are out now (219 -> 172 cells), the pond is untouched, and the file's water has no open side and no air under it. The mill's launder is closed in the same way (three oak planks at its lip, which stood open at y 106, six courses over the lawn). **Measured and closed:** the byre is not placed low - frontage 102, the lane's stone 102, its doors 103 - the bowl is its own template's bank (ground 92..99 against the town's 102). **Found, and it was not the water:** the pieces carry `waterlogged=true` from the world they were cut out of, and `LiquidSettings.IGNORE_WATERLOGGING` keeps that value and never looks at the water round the new site - the byre's 977 wet leaves in the save touch no water at all. 7,147 blocks of it are now cleared out of five Michel Delving pieces and `brandyhall.nbt` (5,688 of them Brandy Hall), keeping only what has water on a side (the town hole's 4 trapdoors and the crops' 4; the byre's 172 water cells are untouched and it holds no wet block). **The other pieces are swept too:** 566 more blocks out of nine - elven_library 378, boss_castle 64, elven_house_2 49, elven_house_1 40, orc_farm 14, ttmhouse_hobbit_house_2 10, old_man_willow 9, ttmruin_large_2 1, barachans_camp 1 - and 33 kept because they stand in water (old_man_willow 12, gundabad 9, the hobbiton tiles 10, ch2_spiral 2). `ttmhouse_hobbit_house_4.nbt` keeps its 10: that file is not to be touched. A Shire or Bree town already standing keeps its wet blocks until its own town is raised again; new chunks get the dry ones. **Not seen in a world:** both fixes are in the files and no save has been raised since; the water already standing in `Michael Delving - 4` stays until it is cleaned up or the town re-laid.
`key_structures/brandyhall.nbt` carries a one-cell staircase of water climbing sixteen courses in two places (x 3..23, z 44..49, and x 33..36, z 65..95) with **133 open faces** against the template's own air - a stream with no channel - so that water will run into its garden when the hall is laid. **To decide:** line that staircase with a channel of the hall's own stone, or take the standing water out of the template and lose the stream.

**The town's own three street pieces are placed, each on paving of its own, and none of it has been raised.**
The **trough** (5 by 2 by 3) stands turned half round on the north lane's verge at the byre's east end, **x 55..57, z -66..-62** - the four-block gap between the byre and the weaver - its basin on the cobbled base the piece carries; the **woodpile** (6 by 3 by 2) against the forge's west wall at **x 22..23, z -120..-115**, on a new course of `cobblestone`; and the **notice board** (5 by 4 by 2) on the greens off the market square's south-east corner at **x 13..17, z 18..19**, on a new course of `stone_bricks`, its three signs facing north into the square. Every one of them sinks its bottom course into the ground's top one, so the paving shows at grass level rather than under the grass. **To do:** `/micheldelving raise`, then look at the byre's east side, the forge's flank and the square's south corner - the trough's water is a walled basin 1/8 under its rim, and if it reads too low in game the rim wants dropping a course. `docs/michel-street-pieces.png` still draws the first versions, without the two paving courses. **Not seen in a world:** three rows in the plan, no pieces raised.

**The eight workshops are placed and the plan is checked; nothing has been laid from it yet.**
The byre, dairy, weaver, tearoom, cooper, chandler, bakehouse and forge came in as schematics, and they are too big for the rows the town builds to - the byre is 50 by 41 - so they are placed by their doors: byre and weaver on the north lane, cooper, forge and chandler on a new works lane cut off the Cross at z -107, and dairy, tearoom and bakehouse in closes of four blocks' yard each, because their doors open more than one way. The table is 418 instances of 42 templates and every check is clear. **To do:** `/micheldelving raise` in `Michael Delving - 4` - the plan changed, so the note no longer answers for the town and the pass lays it again - then look at the works lane's row and the three closes, and see whether the byre's open front reads as a door on the north lane; it has no door block, so it cannot be checked from the file. The street furniture moved where the new buildings took its verge cells: 70 lamps, benches and signposts stand of the 74 the plan used to have. **Not seen in a world:** placed and checked in the table only.

**The mayor's hill now drapes from the Town Hole's own earth instead of the oaks standing on it, and a skirt an older pass grew to their crowns is settled back down.**
The cut is 55 by 49 by 60 with 4,359 tree blocks in it - a median of 14 and up to 37 blocks of tree over the earth in 1,760 of its 3,300 columns - and `hill` read its crown from `Shape.top`, which counts both. The save proves the consequence: one block outside the box's east face the ground matches the tree crown in all 60 edge columns and stands up to 22 blocks over the hill's own edge. It now reads `Shape.foot` (trees left out), settles the band both ways so those towers come down, starts the line at the higher of the crown and the country at that side's reach so the hole's low south back cannot become a trench, and turfs the top of a cut through soil. **Replay over `Michael Delving - 4`:** the old reading fills 2,390 columns and cuts none; the new one cuts 353 (deepest 22) and fills 1,987 (tallest 5). **To do:** `/micheldelving drape` in `Michael Delving - 4` - the ground stages alone, no piece laid, because a noted town counts as standing and `raise` would do nothing - then look at the hill's east and south feet, which should fall at the hill's own edge rather than rise to the trees. **Not seen in a world:** compiled only; the counts are a replay over the save's region files.

**Weathertop's wall is answered: the hilltop declares a 48-block shoulder that fills the ground outside its walls up to its edge, where the camp's four-block, cut-only ring left the north face standing.**
The save said what to fix. In `Michael Delving - 4` the hill is built at `3181, 151, -2873` (its site middle `3241, 151, -2813`), its drawn edge stands nought to five blocks over its base, and the ground one block outside the wall reads 140 north, 149 east, 148 west and 151 south - so the north face was a twelve-block wall and the east a wall of six, which is the two sides the owner saw. `Sites.shoulder`, which only `WEATHERTOP` reaches, asks `Drape.dress` for a ring of `HILL_REACH` = 48, fills as well as cuts, and discounts the template's own oaks; every other wide build keeps `Drape`'s four-block guard. The ring is also all it touches: the ordinary pass cuts a build's footprint to its floor, and the world's roads run through the hill's south-east side, so that cut would have taken 736 road blocks over 265 columns - `Drape.shoulder` lays the ring and nothing inside it, and an outline read with `trees` now keeps the build's own trees in its own set so nothing can cut what the build laid. **Next:** load `Michael Delving - 4` and walk to the hill - a standing build is swept once a session inside `BUILD_REACH`, so the shoulder is laid on the approach, about 7,800 columns of it, and a short hitch is expected - then look at the north and east feet, which should read as ground falling away at about a third of a block per block rather than as a face. **Not seen in a world:** compiled only (`compileJava` exit 0). The 7,776 filled columns and 2,489 cut ones are a replay of the pass over the save's region files, not a look at the hill, and the 11,562 columns left alone under trees are the same count's own caveat.

**Michel Delving's raise now writes its place down and resumes, `drape` accepts a town whose pieces are down, and the hill that never got built was blocked by the drape's own stage: it answered four for ever, so the earthworks were never reached.**
The place is `cuts/micheldelving/_raise.txt` - a header of dimension, pin, plan fingerprint and pass version, then the pass's counters - written when the pass enters a stage and deleted when the note is written, so a reload resumes at the stage a world stopped on (redoing that stage from its start, not the ticks before it) instead of laying 401 pieces over themselves from the first. `drape` used to refuse the one town that needed it (pieces down, note naming the 206-piece plan); it now also accepts a town whose pieces it can read on the ground - a cell of each of up to twenty-four pieces, turned the plan's way, nine in ten present - and its message says which case it took. And the reason the hill was never built even before that: `drapeBand` set the stage to four when the drape finished instead of five, so the pass looped on that stage for ever, never answered done, never wrote the note and never entered the earthworks. That is fixed. **What to do:** restart the client and `/micheldelving drape` in `Michael Delving - 3` - the pieces are down and the note names pass 4, which the new check accepts, dry-run offline against the save at **90 of 96 sampled cells present** (21 pieces, the plan's turns; the six misses are a sign that is air, two fallen oak leaves, a road column's stone now gravel, another's stone bricks now stone, and a hole's grass now dirt) - and the ring, the mill's basin and the mayor's hill are settled without laying the town again; `/micheldelving raise` picks a half-finished pass up at its own record. **First look:** the north fall from `(-160, 111, -2731)` down to `(-160, 103, -2737)`, the east foot at `x -109` beside the auction house's wall, and the south fall from `(-160, 111, -2671)` to `(-160, 101, -2641)`; then `/micheldelving plan`, which should say the town stands. **Not seen in a world:** compiled only - neither command has run since the change, so a resumed pass, the drape's reading of the pieces and the hill itself are still the owner's look.

**Before that fix, the state was this: the 29 November raise laid pass six's 401 pieces and was cut off before its earthworks, so the Town Hole stood as a three-sided box and the town's note still read pass 4.**
The save proves both halves. `cuts/micheldelving/_stands.txt` reads `206-ac699f10 4`, written 08:25 - it is only rewritten when a raise finishes - and the log holds `19:35:49 Michel Delving: 401 pieces on the surveyed ground are to be laid` followed by a client restart at 19:41 with no completion line and no failure line; the pass keeps its place in a static (`MichelDelving.standing`), so closing the world dropped it where it stood. **The pieces are down:** the region files hold the smithy at `1,-2751`, the bakery at `15,-2751` (`white_wool`), the inn at `-10,-2737`, the cottages, a low-lane burrow at `4,-2636`, a bench at `-37,-2692`, a signpost at `-37,-2674` and a lantern at `72,-2641`. **The ground is not:** north of the Town Hole's box the surface is `grass_block` at y 103-104 (x -160, z -2731..-2737), east of it y 100 (z -2700, x -124..-108), south y 101-102 - against the box's own wall top at y 111, which is the step being read as a box. **The pass needs no change:** `hill()` takes the crown from the nearest box column's top (y 111 here), eases a turf line out to the country's ground over `HILL_NORTH` 7, `HILL_EAST` 17 and `HILL_SOUTH` 30 inside a circle that rounds the corners, and skips the box's own columns and the west face. **What the raise needed:** starting the game, `/micheldelving raise` in `Michael Delving - 3`, and letting it run to its chat line without pausing or quitting - it lays the 401 pieces over themselves and carries on through the clear, the tree sweep, the ring and both earthworks (206 pieces and 4,360 columns took 9.6 s, so this is well under a minute). **First look:** the north fall from `(-160, 111, -2731)` down to `(-160, 103, -2737)`, the east foot at `x -109` beside the auction house's wall, and the south fall from `(-160, 111, -2671)` to `(-160, 101, -2641)`. **Not seen in a world:** the hill is arithmetic until that raise finishes, and whether the crown reads as a hill rather than a rim is the owner's look. **Owed:** `/micheldelving drape` refuses a town whose note names an older plan - the note's fingerprint is the 206-piece plan and the pin now lays 401 - so an interrupted raise can only be finished by raising again; a raise that writes its stage down and resumes, the way the road pass does, is the fix if this happens twice.

**Weathertop is pinned at `3241, 146, -2813`, the block the owner named with `/tmplace`, and the hilltop template now rises from `3181, 146, -2873` so its middle stands on that block in every world.**
The name was set in `Michael Delving - 3` and lives only in that world's `places.dat` (centre `[3241, 146, -2813]`, radius unset), so two lines in `Pins.SOURCE` carry it into the pack: the name at the block itself, and `tolkienmobs:key_structures/weathertop` at the cut's own north-west corner - 60 west and 60 north, because `Sites` lays a pinned build from its corner and the cut is 121 by 121. **Where that is on the drawing:** the cell the road table gives Weathertop, 15/18, is `2816, -768`, and Eriador's own middle - the fallback the hilltop was surveyed from before this pin - is cell 11/13, `768, 0, -3328`; the owner's block is 425 east and 2,045 south of the cell, which is Eriador ground either way. **What to do:** restart the client and walk within four chunks of `3241, 146, -2813`; `Sites` plants the pin and raises the 121 by 40 by 121 hill once every chunk under it is loaded, and `/tmtp weathertop` should stand you on the name. **Not seen in a world:** compiled only - nothing has been raised from this pin, and the hill's seat on that ground, its door and its stone are the owner's look.

**Michel Delving's auction house has moved 17 blocks east and the Town Hole's hill is sloped outside its box: 401 pieces, the plan regenerated, and `/micheldelving raise` is what lays it.**
The building in the first photograph was the auction house, and it stood where the hill's east fall now goes, so its corner is `-68,3` (world -108, -2737) rather than `-85,3`: unchanged in size, 44 by 24, and still with all 44 blocks of its north front on the widened High. The hill no longer has its rim cut inside the box - six builds the fall *outside* it, from the crown at the box's edge to the country's ground over 7 columns north, 17 east and 30 south, inside a circle that rounds the corners, turf at the line and the west face kept as the burrow lane's cut; the numbers are `HILL_REACH` in the tool and `HILL_NORTH`, `HILL_EAST`, `HILL_SOUTH` in `MichelDelving`. With it come the other five asks: a Men's quarter on the east High (smithy at x 41, bakery at 55, inn at 30, thirteen cottages in two rows), twenty hobbit holes on the Cross's west verge at x -15 and along a new low lane at z 100, 61 lamps on the verges, 4 benches and 4 signposts at the junctions, and 34 trees in the greens. The plan is 401 pieces, 291 solid boxes, no overlapping pair, 74 doors walked. **What to do:** restart the client and `/micheldelving raise` in `Michael Delving - 3` - the note names pass five and the plan is pass six, so it lays the 401 pieces over the standing town, sweeps, dresses the ring and builds the hill. **First look:** the auction house's new west wall at world `(-108, 102, -2737)` with the hill's east fall running down to `x -109`, the north fall at `(-112, 103, -2737)`, and the south fall from `(-120, 103, -2670)` out to `(-120, 103, -2641)`; then the Men's quarter's two rows either side of the High east of the market, and the low lane's eight burrows. **Not seen in a world:** the plan, the templates and the pass are checked and compiled only - not one block of the new town has been laid, so whether the hole reads as a burrow, whether the hill's foot looks like a hill and whether the quarter reads as a street are all still the owner's look.

**Michel Delving's hedge is off its rectangle, and the plan is regenerated from it: 250 pieces, the gates on their lanes, every plot inside the ring.**
The ring was eleven tiles either side of each gate on a five-deep band and it is now eight runs whose tiles each sit in their own bay - 0 on the bound's line, 5, 10 or 15 cut back into the town - so the hedge runs in and out in inlets of two to five tiles instead of straight. A tile five blocks out from its neighbour meets it only at a corner, so 44 five-block piers turn those seams, each in the five columns of the tile it precedes and stacked from the outer band inward; the 8 gate piers and the 4 corner blocks stay on the line, which is what keeps the four corners square and the gates exactly where the Cross and the High pass through them. `tools/michel_plots.py` now proves the town is inside the ring rather than inside a box: a flood from the bound's edge reaches 6,010 of the site's 122,880 columns - the bays and the strip between the hedge and the site's edge - and not one column of a house, a road tile, a gate or the middle of the site, and each gate's passage has to open on a paved lane rather than beside one. `tools/michel_survey.py` read the ground under every new tile and pier (y 95 to 108) and `micheldelving.plots` is rewritten: 250 pieces where it had 206, the site line and every house, lane and gate corner and dy unchanged. **What to do:** restart the client and `/micheldelving raise` in `Michael Delving - 3`. The note's fingerprint no longer matches the plan, so the raise lays all 250 pieces rather than refusing; the strips of the old straight hedge that the new ring leaves outside it come off with the country's trees in the sweep, since the hedge is `hardened_leaves_fangornoak` and none of the old line is drawn by the new plan where the two differ. **Not seen in a world:** the ring is a table read into a plan - no tile of the new line has been laid, nothing has been swept, and whether the bays read as an organic hedge rather than a hedge with pieces missing is the owner's look. First look: the north hedge west of the gate, whose bays go 0, 5, 10, 10, 15, 15, 10, 5, and the west side's deep inlet at z -123.

**Michel Delving's timber is safe from the sweep but the town still stands short it: the note says pass four, and four is the pass that ate the frames, so `raise` refuses to lay the pieces again - five is what lets it.**
The owner found the mill short 273 of its 508 oak logs and the town hall 72, which is the same damage `f247f783` was written for and stopped: `strays` asks the shape before it takes a cell and leaves a log whose axis is not `y` alone, and every one of the mill's 273 is a cell the plan draws, standing over air between world y 104 and 134, none of them in a column the mill's basin cuts. What that commit did not do is let the town be laid again: `PLAN_VERSION` stayed at four and `run/saves/Michael Delving - 3/tolkienmobs/cuts/micheldelving/_stands.txt` reads `206-ac699f10 4`, so `complete` calls the town standing and `raise` answers "Michel Delving already stands here". Five is the pass that keeps the timber, so the note's four is older and a raise lays all 206 pieces over the old ones before it clears, sweeps the country's trees, dresses the ring and cuts the basin and the flank. **What to do:** restart the client, `/micheldelving raise` in `Michael Delving - 3`, and the log line will now carry the count of the country's trees taken - the clause the 08:25 raise has not got. **Not seen in a world:** compiled only; the mill's timber and the hall's are still gone until that raise runs. First look: the mill's sill course at `(70,104,-2671)` and the hall's run at `(-83,105,-2796)`, then the roofs over them. The town's other losses - torches, doors, ladders, signs - are the older, separate absence the changelog already notes, not this sweep.
**The mill's roof stairs are turned and waiting on one look in game; the other eight pieces are listed and one command each.**
`tools/stairs.py` is the reviewable pass the owner asked for: it prints every cell it would turn, piece by piece, and writes only when told. The rule is the two tests that agreed with the two surviving pieces - the stair set against its own course (solid in front, open behind) and the stair under a roof plane rising one block a block - turning a stair only where both name the same way, which is 63 in 70 on the auction house and 37 in 43 on the Town Hole. **Across the nine converted pieces it names 749 of 2,780 stairs:** trading hall 225 of 350, blockhouse 192 of 667, town hall 149 of 796, Mathom House 109 of 482, mill 37 of 199, granary 18 of 159, well 15 of 83, cottage 4 of 21, market 0 of 23. **The mill is written**: 197 east became 161 east, 21 south, 16 north and 1 west, the cap's north and south rings now stepping inward and the peak doing the same, 199 stairs and 3,392 blocks unchanged. **What to look at:** the mill's cap at world y 117 to 135 - `(63,117,-2664)` and `(63,117,-2658)` are the two sides of the lower ring, `(64,135,-2663)` and `(64,135,-2659)` the peak pair. If the four sides read as a cone, say so and the rest go in one command each (`--only town_hall --write` and so on); if they do not, nothing else is touched and the roofs are the rebuild they were. **Two things this does not fix:** the shape property is left as it is, so a corner stair on a hip still reads straight and a second pass that recomputes inner and outer corners is the natural follow-up; and the stairs the rule cannot read - 2,031 of the 2,780 - stay as they are, so a piece turned this way is right where it can be read and still east where it cannot.
**Michel Delving's roofs are all turned one way, and it is not a placement fault - it is the 2013 sources, and the roofs have to be rebuilt rather than repaired.**
The owner is right about the town hall: its stairs do not read as a roof. `town_hall.nbt` has 765 of 796 stairs facing east, the mill 197 of 199, the trading hall 347 of 350, the Mathom House 455 of 482 - and the save holds exactly what the template says (796 of 796 match, cell for cell), so nothing about the assembly is wrong. The turn was lost in the `.schematic`: the Town Hall's source carries 699 of 796 stairs at metadata 0, the trading hall 239 of 350, the mill 176 of 199, the granary 89 of 159, and `state()` maps that to `facing=east` because that is what it says. The proof is the two pieces that do read as buildings - the auction house (157/242/250/170 across four facings) and the Town Hole from a modern `.schem` (108/115/114/104) - both from sources that kept their states. `schematic_structure.py` now reports it (`lost_stairs`, on all eight pieces), so no future conversion can lose a roof quietly. **What is left and why it is not done by machine:** a stair's facing is only recoverable from the shape round it, and the best rule I could build - the stair's own mass in front and the roof plane above it agreeing - chooses the facing the auction house actually has 63 times in 70, and 37 in 43 in the Town Hole, and can read the slope at all for only part of a piece. Turning 4,000 stairs on a rule that is nine-tenths right leaves one stair in ten wrong on a roof whose other nine now look right, which reads worse than uniformly east. **The two ways forward:** rebuild each roof in game and re-save the piece with a structure block (states survive that), which is certain and needs the owner's eye; or take the rule as far as it goes - ask me to turn every stair whose own mass and roof plane agree, piece by piece, with the count and the cells listed before anything is written. The buildings themselves are the 2013 shells the changelog already calls likely to be replaced; the auction house and the Town Hole show what the same hands do when the states survive.
**The river at 1,321, -1,762 has a ford written into the table, and `/tmford` is how the next crossing gets one.**
The owner wants a crossing he wades rather than swims, and the rivers are ten deep: this one is 41 blocks of water with its surface at 70 and its bed at 59 to 66. A road across it is not the answer - `Roads.Water` lays the road's own surface as the bed and that leaves a shelf with a drop on either side - so the bed is now raised: `Ford` builds a bar seven wide with its crown two under the surface, eases the bed back to the river's own over eight blocks each side, and shallows the bar to one block of water where it meets each bank. Read off the save that is 842 columns and about 2,500 blocks of stone, cobble and mossy cobble at 1321, -1762 - nothing cut, nothing above the water, the mix read off each block's coordinates so a rebuilt ford is the same ford. `/tmford list` says what is written down, `raise <name>` lays one of those, and `here [width] [depth]` lays one under your feet across the axis you face, which is the way to try a crossing before it becomes a line in `Ford.SITES`. **Not seen in a world:** compiled only; the shape was simulated against the save and no block has been laid. Raise it with `/tmford raise ford_1321_-1762` and look first at the two landings and at the shoulder on the deep side.
**Michel Delving's roofs are short their timber, and the town's ground is now swept of the country's trees; the Town Hole's foot wanders instead of following its box.**
The owner found the raised town's roofs broken on 29 November 2026 and read it as rotation. It is not: the plan turns only the roads, the hedges and the three gates, and every house is unturned, and the save holds the town hall complete but for 22 stair states. What is gone is wood - 72 of the town hall's 441 oak logs, 205 of the auction house's 623 dark-oak logs, 46 of the mathom house's 249 - each standing over air. `CutCommands.strays`, which takes a trunk that stands on nothing, ran over every column of the site including the ones the town draws, and a post on a stair or a slab, or a beam lying level, reads as a stray: the frame came out of the roofs a block at a time. The sweep is now told which cells the shape draws, and a log whose axis is not `y` is a beam and never a stray. The pass gained a sixth stage as well - the country's own trees off the site, wood and leaf, keeping everything a piece plants: 185,085 blocks in this world against 65,274 tree blocks the plan draws and leaves. The Town Hole's flank takes its own reach per column now (10 to 16 in, from the ring's wander), so the hill's foot runs in and out instead of ending on its box's straight lines. Restart the client and `/micheldelving raise` in `Michael Delving - 3`: it lays all 206 pieces again, clears, sweeps the trees, dresses and cuts the flank. **Not seen in a world:** compiled only - the timber, the swept ground and the wandered foot are all still to be raised. Look first at the town hall's roof and the trading hall's, at the ground inside the hedge where the pink and green forest stood, and at the Town Hole's north and west foot. The hedge's rectangle was the other open one and it is redrawn: the ring's bays are `HEDGE_RUNS` in `tools/michel_plots.py` and the plan is regenerated from them.
**Michel Delving stands, and its north-south roads are one block wide: every quarter-turned piece was clipped to the column on its corner, and the fix is in - the town needs one more raise.**
The owner walked the raised town on 29 November 2026 and reported two roads incomplete from the middle, as if the country had overwritten them. The save's region files say otherwise: read against the plan, piece by piece, every piece the plan leaves unturned is whole (`road_5` 1,599 of 1,600 at 0 degrees, `road_4` 1,160 of 1,160, all four hedge runs complete), and every quarter-turned piece is a single column (`road_5` 262 of 1,300, `road_4` at 90 degrees 70 of 280, `hedge_wall` 1,596 of 8,412). At -42, 105, -2885 and -42, 102, -2710 there is `gravel` in the column at x -42 and `grass_block` where the other four columns of each road belong. `lay` passed the plan's corner to `placeInWorld` as the point the piece turns about; vanilla's `CLOCKWISE_90` puts a cell at (x, z) on (-z, x), so a 5 by 10 tile went to x -4..0 and the bounding box - the plan's turned footprint, starting at x 0 - kept only the column on the corner. The corner is now moved back by the depth the turn carries across (`size.z - 1` for a quarter turn, both for a half), which is what `shape` has always done with a cell, so the clear reads the town that is actually laid. `PLAN_VERSION` is 4 and a raise lays an older pass's town again rather than only dressing it, so restart the client, `/micheldelving raise` in `Michael Delving - 3`, and the 206 pieces go down again inside their footprints over the old ones. The scan found nothing else wrong: no wall, floor, roof, stair or unturned road is missing; the stone and brick the plan lacks at the edge is the clear's own bank of country over the town's last columns, and the rest is decoration and planting (torches, signs, doors, ladders, ferns, grass, logs) absent from the unturned pieces too. **Not seen in a world:** the fix is compiled only - the town still stands with one-block roads until the raise runs - and the scan read the saved region files offline rather than the game. First look after the raise: the north and south lanes from the market, then the west hedge's line and the east hedge's.
**Michel Delving's second raise laid the town 2,740 blocks north of its pin, because the plan writer took the pin off corners that were already measured from it - fixed, and the plan regenerated.**
The owner's 29 November retry came up as `the town stands at -40, 104, -2740 - 206 pieces laid, 4360 columns cleared ... in 191 ticks (9.6 s)`, wrote its `_stands.txt`, and left nothing at the pin. `micheldelving.plots` had `dz` 2,580 to 2,895 against a site of `site -192 -160 384 320`: `plan_text` wrote `row["corner"][0] - PIN[0]` and `row["corner"][1] - PIN[1]`, and those corners are already blocks from the pin (`PIN = (-40, -2740)`; the site, lanes, houses, gates and hedge runs all use that frame), so the pin was subtracted twice. The pieces went down at world x -232..187 by z -160..155 at y 95..107, and every ground stage ran over the empty site at -232..151 by -2,900..-2,581 - the mill's basin and the Town Hole's flank moved nought, which is the tell. `plan_text` writes the corners as they stand now and `micheldelving.plots` is regenerated: `dx` -192..187, `dz` -160..155, all 206 pieces inside the site, `site` and every `dy` unchanged. The world's note names the old plan's fingerprint, so the retry is not blocked by it: restart the client, `/micheldelving raise`, and the pieces are laid again at their right corners over the ground the clear has already worked. The town of the first attempt is still standing near x -232..187, z -160..155 in Arda, 2,740 blocks north; nothing in the mod takes it up again, so it stays until a hand does. **Not seen in a world:** the regenerated plan is arithmetic - corners and site agree, and no raise has run from it. The first look is still the north hedge's corner, the lane tiles through the gate, and the Town Hole's west band meeting the burrow lane.
**Michel Delving's raise was a missing file extension, and it is fixed.** The owner's 29 November attempt went: 206 pieces on the surveyed ground at -40, 104, -2740, the pieces laid, then `the town could not be raised: no road_5 in the micheldelving cut` twenty-five seconds in. The plan names a piece as a template is named (`road_5`, no extension) because the structure manager wants exactly that and adds `.nbt` itself; the pass also reads the file raw, to build the town's own shape - top, bottom and filled cells of every column - and that reader opens the resource path byte for byte, where the file is `road_5.nbt`. Every piece name in `micheldelving.plots` is bare, so no piece could be read, and because the shape is built at the start of the clear, the town's 206 pieces were already down when it threw. `MichelDelving.raw` now adds the extension when the plan has not, so both spellings work, and the world that tried it is clean to retry: it has no `cuts/micheldelving` folder and no `_stands.txt`, so nothing believes the town stands, and `/micheldelving raise` lays the same pieces over themselves and carries on to the clear, the ring's drape, the mill's basin and the Town Hole's flank. **Not seen in a world:** compiled only - the shape and the ground after it are arithmetic until a raise runs. Look at the corner of the hedge on the north side, at the lane the lane-tiles make through the gate, and at the Town Hole's west band meeting the burrow lane.
**Barliman Butterbur has his block at last: 2,286, 132, -3,329, the one the owner stood in when he walked the moved town.**
`Bree.BARLIMAN` has been a pin nobody had: the town's twenty folk come up on columns of the deck, but the innkeeper is
placed by hand and `Bree.standBarliman` refuses to stand him without a pin, because a named body in a field is worse than
one nobody has placed. The block he gave is 256 east and 272 south of the cut's corner at 2,030, -3,601 - inside the 496 by
672 footprint, 64 blocks south of the middle the map's own label sits on - and its y is a body's own block, the ground
under it reading 131. It is one line in `Pins.SOURCE` beside Bree's hall, so nothing of the town, its people or its roads
changes with it: a world that starts from here stands twenty folk and Barliman on that block, homed twelve blocks to it, and
one that already holds a Barliman of its own keeps him, because `Pins` is read from the save. **Not seen in a world:**
compiled only - no world has been started with the pin, so no one stands on that block yet, and whether 132 is clear air over
the town's deck rather than a block of its floor is the owner's own feet and not a measurement; look at the name over him and
at the face, `middle-earth/barliman_butterbur.png`.
**Bree is on the drawing's own Bree now: the town's corner was 3.4 km south of where the sheet puts it.**
The owner walked the ground east of Bucklebury on 29 November 2026 and found the town nowhere near the pond he had
circled. `BREE_X`/`BREE_Z` were 1024, -256 from the 22 November survey, taken before the drawing was re-based and
never moved with it; the sheet's own Bree label (pixel 858, 722) reads 2,278, -3,265 through the four-lake fit, which
is 802 east and 234 north of the sheet's Bucklebury and 522 west and 319 north of the tarn at 2,800, -3,600. The
corner that centres the 496 by 672 footprint on it is **2,030, 119, -3,601**: ground 92 to 152, a median of 124, dry
throughout, nearest drawn water the tarn 139 blocks east, and `BREE_Y` at 119 keeps the grass line five over the
marker course on that median. Both pins carry their own offsets with it - `bree` to 2,065, 125, -3,376 and
`hall:bree` to 2,030, 125, -3,373, the box 2,030..2,045 by -3,373..-3,358. **The one leg towards Bree is out of
`Roads.NETWORK`** on his word: `planned_1743_-3159_1942_-2897` ran north-east out of Bucklebury and never arrived, so
the roads into the new town are his to walk once it stands. **Not seen in a world:** compiled only, nothing raised at
the new corner - look first at the hill's foot where it meets the country east of the box, at the ring's edge all
round, and at the hall's own plot on the west edge. A world that already holds the old town keeps it, so a start there
lays a second Bree beside the first; a fresh world is the clean one.
**Bree's north-west bank is cut now: the ring had been reading the town's own eastern stream across the whole west and north.** The owner's 29 November look at 1024, 77, -30 found the ground standing four tall with nothing dressing it. `Dressing.mapWater` floods the whole ring, so every column carries a distance to the nearest water *and* that water's level - Bree's stream at the east edge stands about a hundred over a plain of seventy-six - and the cut test asked only whether a distance existed. Every column of the west and north therefore read as ground the water holds up and was left as the land made it, which is why the seam was one-sided: the ring filled the south-west up to the plain and cut nothing where the plain stood under the land. A cut now only stops at the water's level within `SHORE_CUT` 24 of it. **What the save said:** the west ring's fills run 220 to 278 of 320 columns in every chunk row south of z 176 and none north of it, and the country outside the plain reads 79 to 81 against the town's 76 from z -250 to z 150. `DRESS_VERSION` 3, so a world that holds the town raises and dresses it again on its next start - the raise is 462 pieces and about 84 s, and the hall comes up from where it stood. **Not seen in a world:** compiled only; the ramp the west and north now take is arithmetic, not a look. Look at the west edge from 1024, 77, -30 north to -250 and at the north edge from 1180, -256, and at the south-west where the fills already worked, for the two ends meeting.

**The street the owner laid inside Bucklebury is recorded, and it waits for the town.** Read out of the Michel Delving
world's own `roads.dat` and `road_plans.dat`: `tolkienmobs:roads/planned_1477_-3271_1480_-3223`, dry, coarse dirt,
fifty-one stations from 1477, -3271 north to 1480, -3223 - the stretch just south of the hall's box at 1473..1488 by
-3221..-3206. It is one line in `Roads.NETWORK` now, so a fresh world plans it again, and one line in
`Roads.BUILDS` naming `bucklebury`, so `Roads.waits` holds it until the town's own note says it is finished and the
corridor's look asks again each second. **Recorded rather than cut into the build:** the second half of the owner's
offer would have meant re-cutting the pieces to carry a street, and a street inside a town that stands is a road laid
on the town's ground - so the easier way is also the one that leaves the cut alone. One thing it is not: the line
the owner walked, exactly. The table plans a road from its two ends and the search takes its own way over the drawing,
so forty-eight blocks of hall-side ground may come back a station or two off his own; if that matters, the fix is his
survey written as bends, not a second road. **Not seen in a world:** no fresh world has planned this street yet, so
nothing has been graded and nothing waits on a Bucklebury note in anger.

**Bree has its people, and Barliman Butterbur is prepped but not yet placed.** `Bree.inhabit` stands twenty of them -
twelve Men, four hobbits and four dwarves, each on a column within a block of the deck at 76 with clearance above and
ground below, each tagged `tolkienmobs:bree_folk` and homed twenty-four blocks to its spot. The pass counts before it
stands, so a town tops up to twenty and never doubles, and it never asks for a chunk: ground the level does not hold is
passed over. They come up with the town, after its hall, and `/bree folk` stands them in a town that already stands -
which is what the Michael Delving world needs, since its Bree was raised before this existed. **Barliman is the one
with a name and a face of his own:** his clone gives the name, his title (Bartender) and the 64 by 64 skin, which now
sits at `assets/tolkienmobs/textures/entity/middle-earth/barliman_butterbur.png` and is found by the name over his
head - `HumanRender` had only asked for a named skin for a giver or a keeper, so that ask is made for every named human
now, as `HobbitRender` and `DwarfRender` already did. **What he waits for is his ground:** `Bree.BARLIMAN` is
`bree.barliman` in `Pins`, and it is in `Pins.SOURCE` now - 2,286, 132, -3,329, the block the owner stood in on
29 November 2026 (the entry at the top of this file). **Next:** a look at whether twenty reads as a town, at the face on
the human model, and at the block itself under his feet. **Not seen in a world:** the pin is compiled only - nobody
stood, no face drawn, no count checked.

**Bree's mustering hall is four blocks south, at 1024, 77, -28, and a hall whose pin moves is a move rather than a second
hall.** The pin was 1024, 77, -32, the box 1024..1039 by -32..-17 with its board on the low-z face the two ammolite
markers were set against; the new pin puts the box at 1024..1039 by -28..-13, its west wall still on the cut's own west
edge and its board face four south of the markers, which stay where the owner set them. **The y is unchanged:** the
cut's own pieces read 76 under both boxes - grass, bar the 48 gravel columns of a path through the strip the old box
vacates - so the floor course is the same one. **And the move is code, not just a pin:** `TownHalls.stand` has always
read its record to decide whether to lay a hall, but a pin written somewhere else simply laid a second hall beside the
first; it now lifts the hall at the recorded pin first, through the new `Sites.takeOut` - the template's own blocks, by
name, from the course above its base - so the old hall comes up and the new one goes down in its place, its base course
left in the ground as paving. **To see it:** a world whose hall pin is its own (a `/tmpin hall add` in that save) takes
the move from `/tmpin hall add bree` standing in the block the new pin names, and the next `/bree` pass or start lays it
there; a world with only the source pin moves it at the next start by itself. **Not seen in a world:** nothing has been
moved - the pin, the lift and the ground are read off the files and the cut's pieces, and the first look is whether the
vacated strip reads as an apron under the hall's front rather than a scar.

**The deck's seam is flush now: a town whose edge is its own floor no longer carries a one-to-three block lip.** Bree's ring
was cut or filled one block off its plain, because the shoulder's run began at the first column outside the wall rather
than at the wall, and the wander added a block; country one or two over a deck was left standing because the bank rule
asked for three. The owner walked it on 29 November 2026 and found the lip round the lowest parts. `Dressing`'s join
now measures a deck's run from the wall, carries the first ring column to the deck itself, and cuts any country over a
deck at the seam; the wall's own seam and a spring's pool are as they were. **Bree's `DRESS_VERSION` is 2** - `/bree
drape` redresses a world that already holds the town and takes the old lip's fill back down to the plain, and the city
and the village get the same seam whenever they are next dressed. **Not seen in a world:** the seam has not been
walked since the change; the two numbers behind it are the cut's own outline (528 by 672, its edge at 76 on the plain)
and the drawn ground one block out of the box.

**Bree's page is in the re-based frame, and it says which of its heights are not.** `docs/bree.md` still gave the cut's
corner as 1024, 117, -256 and the floor as 122; `ArdaMap` plants the same cut at 71, its grass line on 76, and `Pins`
stands `bree` and `hall:bree` at 77. Both tables now carry a "before the re-base" column - x and z unchanged, the corner
117 to 71, the deck 122 to 76, the pins 123 to 77, every cut-derived height 46 lower (build's world top 224 to 178, the
rock's foot 171..221 to 125..175) - and the walk's own heights are brought with them. **Not re-read:** the drawn
stream's level and the distance at which the flank meets the country, and `BREE_FALL`'s comment still quotes the old
ground falling 120 to 101 east of the box, so those stay arithmetic until the site is walked. **A world raised at 117 is
not this town any more** - its note names the old corner, so the pass would lay a second Bree at 71 - and a fresh world
is the clean one. **Next:** the Bree re-raise that is owed anyway (154 of its 462 pieces laid to the wrong depth by the
size-order bug), which is the raise that settles the crest, the join and the stream in the new frame. **Not seen in a
world:** no Bree has been raised at these heights.

**The ground pass clears the pieces' hollows and finishes a town an older pass laid.** The clear's floor per column is now the piece's own lowest filled cell, so the country inside a room - a shelf of hillside, a bed of gravel, ground under a canopy - is taken out with everything above the top, while the block under the piece's lowest cell is kept as the ground it stands on. The pass is 3: a note whose plan matches but whose pass is older is read as pieces down and ground unsettled, so `raise` begins at the clear and `drape` runs the ground stages alone, and either writes the note again at 3. `plan` names the pass that laid the town. A ground-only run now builds the shape before the Town Hole's flank, which reached for one the clear had not made. **What is not done:** the pieces' own repair (the Town Hole's nine doorways facing a wall, the blockhouse's missing door), the ground under a piece the drawing stands far over, and any raise at all - none has run in a world, so no hollow has been swept and no flank cut against a generated chunk. **Next:** the first raise, then a pass 2 world taken over by `raise`, and the three questions the first raise settles - the mill's four-course pit, the Town Hole's rim cut, and whether twelve blocks of ring is enough at a 33-block seam. **Not seen in a world:** every number is arithmetic on the survey.

**Michel Delving is command-only and its ground pass is written.** Nothing is raised by a start or by walking near: `/micheldelving raise` lays the 206 pieces, clears the country off every column they stand in above their own tops, dresses a twelve-block ring outside the site to the ground at its edge, opens the mill's pond to the sky and cuts the Town Hole's rim to a graded foot - and only then writes the note that says the town stands. `/micheldelving drape` re-settles the ground on a town that already stands, and `/micheldelving plan` reads the plan without laying a block. **What is not done:** the pieces' own repair (the Town Hole's nine doorways that face a wall, the blockhouse's missing door), the ground under a piece the drawing stands far over, and any raise at all - none has run in a world. **Next:** the first raise, and the three questions it settles: whether the mill's four-course pit reads as a yard or wants the mill on its own ground, whether the Town Hole's rim cut leaves the hill's rooms whole, and whether the ring's twelve blocks are enough at a 33-block seam. **Not seen in a world:** every number is arithmetic on the survey - no clear, drape, basin or flank has touched a generated chunk.

**The Michel Delving assembly has begun: it lays the town and nothing else.** `micheldelving.plots` is the whole plan in one file - 206 pieces, their corners from the pin, their dy from the pin's own block and their turns - and `MichelDelving` reads it from the jar and lays a piece a tick at the surveyed heights. It raises the town when a player comes within 224 blocks, or at once on `/micheldelving raise`, and writes `cuts/micheldelving/_stands.txt` so a second start leaves it alone; `/micheldelving plan` reads the plan without laying it. **The next stage is the ground:** the clear that takes the country out of the footprint and the country out of the pieces' hollows, the drape that settles the ring to the town's outline, the mill's four-block basin under its pond, and the Town Hole's flank - 202 of its 226 edge columns stand over the ground by up to 33, which is the seam to dress. Until then a piece the drawing stands over stays interred, which is the first raise's to show. **Not seen in a world:** nothing raised and no note written - the pass has not run in a world.

**Michel Delving's plot table was a course low at every house, and the auction house is in.** The table's floor course is the course a piece's doors stand at - the air a hobbit walks through - so the block the piece stands on is one under it, and `y = ground - floor` set that block one course under the ground's own top course, with every door a course below its lane. The table reads `stands_on` now and `y = ground - stand`: the mill 96, the Town Hole 95, the trading hall 97, the granary 99, the town hall 103, the cottage, the Mathom House, the smial and the blockhouse 102; the road, hedge and gate tiles keep their ground, because their own bottom course is what they stand on. The cottage is the one piece whose door has no block under it in the file - it stands on the site's ground, and the table says so. **The auction house is the twentieth piece:** 44 by 24 at 9,397 blocks and no door block at all, on the High at -85, 3, its 44-block north front on the paved row for every block; the survey reads 101 to 102 under it and 102 at the middle of its frontage, so it is set at 102. **Next:** the assembly's first pass, which lays the pieces at these heights; the clear and the drape after it, the mill's four-block basin and the Town Hole's flank. **Not seen in a world:** nothing placed - no door walked through, no lane stood on.

**The ground under Michel Delving is surveyed off-game, and the plot table's y values come from it now.** `tools/michel_survey.py` reads the `ArdaMap` raster - `map -232 -2900 151 -2581 1`, the bound moved by the pin - at one block to the sample and without the world's warp, and gives every plot the ground under its corners, its box and its frontage; `--write` writes `tools/michel_grounds.json`, which `tools/michel_plots.py` now reads its y from. **The site reads 95 to 108, middle 102, a 13-block fall** (corners 108 north-west, 106 north-east, 96 south-east, 98 south-west), and the pin's own column is 103 - so the table's one figure was one column and the ground pushes **twelve of the fifteen houses and gates**: the south gate on 96, the east gate on 98, the mill on 100, the cottage and granary on 101, five more on 102, and the north and west gates up to 105 and 104; the market, the town hall and the Town Hole keep 103. **The lanes and the hedge step rather than tip** - each tile on its own ground, no worst step over one block, the Cross nine blocks down from north gate to south - and the plots' floors are set at `ground - floor course` (the trading hall 96, the mill 95, the Town Hole 94). **Two findings decide the assembly's first earthworks:** the mill's pond is its own lowest course and would sit at y 95 under ground of 99 to 100, so it needs a five-block basin cut (or the mill set on its own ground at 100, its floor five above the lane); and the Town Hole carries a hill to 142, thirty-nine over the lane, with 199 of its 226 edge columns over the ground by up to 32 - a mound whose flank is cut by its own plot edge. **And the drawing reads the site as Eriador**, the Shire's cells beginning 2,068 blocks south (Hobbiton's pin is in the same row), which is a drawing question rather than a pin one. **Next:** the `MichelDelving` assembly itself, modelled on Bucklebury - await ground, lay the lanes and the square from their tiles, set the houses on the surveyed y, then the hedge and its gates, and dress the mill's basin and the Town Hole's flank. **Not seen in a world:** the ground is read off the drawing and nothing is placed - no chunk generated, no door walked through, no lane stood on.

**Michel Delving has its plot table - the first artifact of the assembly - and it is checked rather than drawn.** `tools/michel_plots.py` holds the site and the nineteen plots, reads every size and every door out of the shipped files, and writes `docs/michel-delving-plots.md`; run it with no arguments and its exit status is the verdict. **The site is redrawn round the piece that outgrew the old plan:** 384 by 320, a five-deep hedge bound whose every side closes exactly (corner block, 11 tiles, a pier, the gate, a pier, 11 tiles, corner block), **the Town Hole's 55 by 60 in the south-west with its whole west face on a lane** - the four-wide burrow lane, which is where the cut into the hill will be made - the square on the pin as the crossroads, the hall, the Mathom House and the trading hall on the north lane, the blockhouse to the far east, the cottage, the smial and the granary on the south lane, and the mill south-east with its own pond. **The lanes are 3 to 5 wide** (5 for the High and the Cross, 4 for the north and south lanes and the burrow lane, 3 for the town hall close) and paved in the square's own floor, each filled with the road tile of its width from the end away from its gate. **Floors are read back, not remembered:** the table fails if a declared floor course is not one the piece's own doors stand at - nine for the Town Hole, six for the trading hall, five for the mill, three for the granary. **What it found:** 107 boxes with no pair overlapping; every front on paving for every block; **38 doors walked, 7 onto a lane or a yard, 26 inside their own piece, 5 set in a wall (all Town Hole)**; three pieces with doors open through an opening rather than a door (mill, trading hall, Town Hole) and the blockhouse has no door block at all; and the Town Hole's own file carries 9 doorways faced into a block, which `tools/doors.py` over that piece would fix. **Next:** the off-game survey of the ground the plots sit on, then the assembly pass itself, which is what places any of the nineteen. **Not seen in a world:** nothing placed, so every y is the pin's ground plus the floor course - no door walked through, no lane stood on, and the mill's pond has not met the ground round it.

**The doors are repaired in the six converted pieces, and the repair is a tool so a reconversion cannot undo it.** 19 doorways, 38 cells: the old `.schematic` format carries no door orientation at all (all 38 cells are metadata 0), so `tools/doors.py` derives `facing` from the wall - jamb cells across the doorway, passage through it, and the longer run of open air as the outside - and writes `half` from the course, so every door is one bottom and one top. **What a human eye still owes it:** nine of the doors stand between two rooms where both readings are true (five in the town hall, two in the trading hall, one in the mill), so the facing there is only about which face shows the panels; and the town hall's four tower doors are read as facing the hall rather than the landing they open onto, which is the one place the rule and the plan part. **Not seen in a world:** nothing placed, so no door has been walked through and no front face has been looked at from a lane.

**The templates folder is cut back to what the town used - 35 out, 27 kept - and what Michel Delving still needs is now a short list.** Kept because a piece of ours stands on each: `market9401729` (the square), `Medieval Town Hall`, `Medieval_Grainmill`, `well9671976`, `PKSJewelry` (Mathom House), `lawyer'shouse` (trading hall), `barracks` (blockhouse) - all seven converted, and their sizes match the files; `hobbit_holes/hobbit.schem` (Town Hole) and `Hobbit8` (smial); `nbbgranary` (granary) and `nbbhoveltown` (cottage, 13 wide by 18 deep); the nine `orcs/` files, because the mod ships `structure/orcs/` and these are what it was built from; and the six `2bl`-`2tr` tiles, because `Templates/nbtstructures` - which `gundabad_keep.py` reads - holds **six copies of one tile** (61 by 12 by 61, 44,652 blocks), so the `.schematic` are the only distinct copies. Gone: eight of the nine hobbit holes (fronts with no room), 24 of the 26 NBB builds (a 2012 human village; two survived judgement), and `Floor Guide`, which nothing reads. `goblincaves` is kept by a thread as the cave's shape reference and will go when the owner says so. The 34 never-committed files exist now only as blobs - ids in `build/tmp/removed_schematics.txt`, readable with `git cat-file -p` until git prunes - and `Floor Guide.schematic` was tracked, so its removal is in the commit. **What the town still needs, in order:** **a plot for the Town Hole, 55 by 60 with its west face on a lane** (the plan's 28 by 29 is 4.06 times too small, and a true plot at its drawn corner runs across the z70 lane); **the `MichelDelving` assembly**, which is what places any of the 19 templates - they are data files that nothing reads; **an auction floor**, open space and a counter ring, which the square (stalls only) and the trading hall (a counting-house with 54 bookshelves) are not; **a Training Hall**, which nothing in hand is; **signposts that say something** - `signpost_1` carries a blank board and a template cannot carry text, so the words at the four gates and the pin are the assembly's to write; **a hobbit civic hall** to replace the medieval town hall, the least Shire-like piece the town has; and **a probed site**, because no save has generated the ground at -40, -2740 and every height in this book is still on paper. Small things, when they come: the smial's chimney pot, one block, if the hearth should smoke; and the nineteen blank boards on the three wagons. **Checked:** 27 files read back in the folder, the seven converted sources and both NBB survivors and all nine orcs and the six keep tiles present, `git status` clean for `Templates` apart from the one tracked deletion, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing - a pruning, and no template has ever been loaded by the game.

**The Town Hole is open - thirty-nine cells cut, and every one of them on a line the owner already drew.** `tools/town_hole_cut.py` makes three cuts and measures the result rather than assuming it. **First, a correction:** the last note said no doorway opens outside, and that is wrong for one door - the mangrove door at `(18, 9-10, 33)` on the west has open terrace air and a plank sill in front of it. What it lacked was a front: a screen of spruce shutters one block outside it with a gap only at head height, and a bay one leaf wide between a post and a shutter. The bay is cleared from `x17` to `x19`, `z32` to `z33`, courses 9 to 10, and hung with **two mangrove doors on a threshold of the owner's own planks**. **Second, the stairwell** at `x37-43 z22-25`: it runs course 4 to 13 and its head was sealed by **one course of wall at `z26`** directly in front of the owner's door at `(39, 9-10, 27)`. Four cells out, and the door opens onto the stairs; the stairwell and the room at `z27-36` are now one space of 241 cells, and the **54-cell lower room** is reached through its own door off the stairwell's foot. **Third, the small lower room** at `x28-36 z37-41`: its only door opens into a three-wide well at `x38-40 z38-40` that climbs nine courses to a cap of slabs. The well's head is opened into the second hall at `(37, 9-10, 38-39)` and a **ladder** at `(39, 4-9, 38)` goes down it - six cells, the one new thing in the piece, and the pack's own way down. **Measured with a hobbit's rules** - walk, step up one, drop, climb, and **two clear courses above every standable cell**: from the terrace outside the front door a hobbit reaches **4,173 standable cells** and **all seven rooms** are among them (hall 345/349, second hall 73/73, room-and-stairwell 53/57, `z14-18` room 37/37, light well 22/23, small lower room **35/35**, 54-cell lower room 11/12); before the cuts the same test reached the terrace and nothing else. **What it costs:** 54,894 blocks become **54,885**, palette 530 to 533, and **all 258 block entities are untouched**. **The plot grows past the plan again:** the piece is **55 by 60**, **3,300 cells against the 812 drawn - 4.06 times the ground** - with its door on the **west face**, 17 blocks in at `z33`, so the plot must set that face on a lane; and at the corner the plan gives it (`-86, 30`) a true 55 by 60 plot runs `z30` to `z90`, straight across the **`z70` lane** from `x-200` to `x0` (grown north it takes the Town house plot at `(-64, 8)`). **The plan needs fresh ground for this building, not a bigger rectangle at the same corner.** **Checked:** read back at 55 by 49 by 60, 54,885 blocks, 533 palette names, 258 block entities, `DataVersion 4790`; the tool run twice, the second reporting **0 cells changed**; the walk test room by room; `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. The cut sheet is drawn from the finished file with every cut cell boxed. **Not seen in a world:** nothing placed - a two-leaf mangrove door in the owner's timber frame, the stairwell's stairs walked from top to bottom, and a ladder beside a full staircase. **Still wanted:** a **55 by 60 plot on a lane with its west face on the street** (the plan's Town Hole plot is 28 by 29 and cannot hold this), the auction floor, the Training Hall, signposts at the gates and the pin, a hobbit civic hall to replace the medieval one in time, and the `MichelDelving` assembly. The site is still unprobed - no save has generated the ground at -40, -2740.

**The smial is furnished - a hearth, a table, two chairs and a bed - and it is still one file rebuilt from Hobbit8's face.** `tools/smial.py` lays the furniture in before it checks the room, so the enclosure check still governs the written file. **Hearth** on the back wall opposite the door: a stone-brick hearthstone let into the oak floor at x7-9, two stone-brick cheeks, a lit **campfire** at (8,1,5) between them, a lintel and a mantel across x7-9 at courses 2 and 3, and the flue closed at (8,4,5) where it meets the ceiling. Campfire and not smoker for the pack's own reason - a smoker's fuel is a block entity a template cannot carry, so it burns out on the first tick and stops smoking. **Table** three oak slabs on two fence legs at (6,8) and (8,8). **Chairs** are the bench's own trick stood on end: a slab seat at (7,1,7) with an open trapdoor back at (7,2,7) facing north, and the same at (7,1,9) facing south, so the two sitters face each other. **Bed** red, head against the west wall at (4,1,11), foot at (5,1,11) - out of the door's line and in the corner, which is where a hobbit puts it. **Twelve cells of furniture, nine of hearth stone, and nothing else on the floor but the hearthstone** - no shelves, no barrels, no rug. **One thing is deliberately left undone: the hearth does not smoke out of the hill.** Smoke rises in a straight column and any solid block stops it, so it would need a one-by-one hole from the fire through the ceiling, the earth and the turf - and that hole is the hole the room exists to keep closed. The closed room wins; a chimney pot on the turf above the hearth is the one-block way to have both. **Checked:** read back at 19 by 11 by 16, 1,377 blocks, 25 palette names; every furniture state named and confirmed, both lanterns still hanging; room still sealed with none of its 320 cells reachable and no gap in walls, floor or ceiling; `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. The section sheet is redrawn from the finished file: section through the door, hearth and table, section through the table, plans at the seat and table-top courses, and the face. **Not seen in a world:** nothing placed - a stone-brick breast over a campfire read from the door, a slab and an open trapdoor read as a chair at hobbit height, and a fire with no flue looking right with someone standing in the room. **Still wanted:** the chimney pot if wanted, an entrance cut into `town_hole.nbt` plus its four-times plot, an auction floor, a Training Hall, signposts at the gates and the pin, and the `MichelDelving` assembly itself. The site is still unprobed - no save has generated the ground at -40, -2740.

**The smial is built: `micheldelving/smial.nbt`, 19 by 11 by 16 at 1,356 blocks, with a room behind the arch that is sealed, lit and has a door that closes.** `tools/smial.py` keeps `Hobbit8`'s face exactly as drawn and replaces everything north of it, because the 2015 file is a face and not a hole: its wall is one course thick at z13, sandstone with a plaster arch round x8-x10, two glass panes at (9, 4) and (12, 3) and a painted orange block at (9, 3) - and its doorway is a **one-course hole at the ground course**, closed again by the plaster above. **The door is cut:** the opening is x8-x9 over two courses, with the jamb at x10 filled back in sandstone and a pair of oak doors hung facing south, hinges meeting. **The room** is 10 wide by 8 deep by 4 tall - x4-13, z5-12, courses 1-4, **320 cells of air** - stone-brick walls at x3 and x14, a stone-brick back wall at z4, a stone-brick ceiling at course 5, an **oak-plank floor at course 0** level with the garden, and two hanging lanterns at (6, 4, 8) and (11, 4, 8) so it is not a room that grows spiders. **The bank is raised to the face's own silhouette** and held three courses above the ceiling (all 80 columns over the room carry two courses of earth), falling two courses per course at the back so it can stand on the town's hill; new grass is scattered with short grass, ferns, poppies and dandelions, and nothing stands in front of the door. **The face's porch had to be closed:** its ground course is open from x4 to x10 - that recess is a hole in the room's south wall - so the wall plane is made solid in the face's own sandstone from x3 to x14, the door excepted. **Two corrections to the source:** its three-course stone plinth comes off (the piece is 11 courses, not 14) and the `--shire` pass makes the 2015 daub one oak. **Enclosure is measured:** a flood fill from the box's edge reaches **none of the 320 room cells**, the walls, floor and ceiling are checked cell by cell with no gap, and the tool refuses to write a file whose room leaks - which is how the porch was found. **Checked:** read back at 19 by 11 by 16, 1,356 blocks, 18 palette names; 0 gaps; 4 door cells and 2 lanterns; `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. `docs/images/michel-delving-smial-section.png` is drawn from the finished file - a north-south section through the door, an east-west section through the room, the plan at the room's own course and the face, one pixel per block with air white. It fits the plan's **28 by 29 smial plot** with room to spare. **Not seen in a world:** nothing placed - a bank eight courses high reading as a hill rather than a mound, a two-block door in a three-wide plaster arch reading as a hobbit's own, and whether a bare 10 by 8 room wants its hearth on the back wall or the side. **Still wanted:** the room's dressing (hearth, table, chairs, a bed if the mayor sleeps here) from the assembly, an entrance cut into `town_hole.nbt` plus its four-times plot, an auction floor, a Training Hall, signposts, and the `MichelDelving` assembly itself. The site is still unprobed - no save has generated the ground at -40, -2740.

**The mayor's house is in hand and it is a real burrow: `micheldelving/town_hole.nbt`, 55 by 49 by 60 at 54,894 blocks with 258 block entities.** `hobbit.schem` is the first Sponge schematic taken here, so `tools/schem_structure.py` is new - it reads `.schem` versions 1 to 3 and it **carries block entities**, so the barrels, chests, furnaces and 43 blank sign boards come with their contents. Two floors (main on course 9, lower on course 4, a stairwell joining them), **a 1,400-cell main hall** 21 by 33 with five courses of headroom, a 327-cell second hall, five more rooms of 130, 124, 107, 79 and 54 cells, **sixteen doorways** in spruce, dark oak and mangrove, and a forge's worth of furnishing: 57 barrels, 13 chests, 10 blast furnaces, 13 bookshelves and 7 chiseled ones, an anvil, cauldrons, 28 campfires under 29 lanterns and 27 candles, two beds, 26 stained panes and 43 blank boards. Mud brick, packed mud, stone brick; grass, ferns and a mixed grove above to course 48. **What it is not is a building you can walk into:** it is a **55 by 60 prism of dirt fourteen courses thick** with the burrow cut inside and a garden on top, and **not one doorway opens outside** - every one has a wall on one side, and 2,418 cells of room air are sealed from the box edge, one lower room among them. **The work left is exact:** cut a way in at the main level, open the sealed lower room, and decide whether the dirt prism is kept as the hill (set against the town's bank) or trimmed and the hill built round it. **And the plot grows:** the plan drew the Town Hole at 28 by 29; this is 55 by 60, four times the ground, so the site is redrawn rather than the build cut down. **Two conversions were deliberately not run:** the Shire repaint would touch 1,651 cells and flatten a deliberate mixed-timber interior (316 spruce and 202 dark oak trapdoors doing joists and shutters), so it is left as drawn - only the **31 glowstone became sea lanterns**, the one Shire rule the build breaks. **Checked:** read back at the size and counts above with 258 block entities intact and no glowstone left; rooms, doors and their two sides enumerated; `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - a dirt prism read as a hillside, where a cut door lands against the main hall, and whether a 1,400-cell hall reads as a town hall or a barn. **Still wanted:** the entrance and the lower room on this piece plus its new plot, an auction floor, a Training Hall, signposts at the gates and the pin, the hobbit civic hall (this piece may be it), a room behind `Hobbit8`'s arch for a residence, and the `MichelDelving` assembly - which is what would place any of it. The site is still unprobed - no save has generated the ground at -40, -2740.

**The three wagons under `structure/decoration/` are read and sited, and they are sited props rather than pool decorations.** `wagon_merchant` (6 by 5 by 8, 82) is the one a market town wants - a six-wide bed on four hopper wheels with fence-gate shafts, four barrels, three chests and a flower pot, under a **striped white-and-blue wool awning** with its boards hung at the edge: a hawker's cart, the only piece in the set that reads as trade. `wagon_normal` (5 by 5 by 9, 78) is the covered cart - barrels inside, thirteen blank sign boards on its flanks as slats, white wool over rails for a tilt, ladders at the corners: the mill's yard and the granary, loading. `wagon_hay` (5 by 5 by 7, 35) is the weakest - six hay blocks, a slab bed, two lanterns, two hanging signs and only two courses of load: the mill and the fields, nothing more. **Nothing in the mod has ever placed one:** no structure, pool, feature or code path names a wagon anywhere, so the folder is a store of props. **Four things to know before one goes down.** They stand on **four hoppers each** as wheels - twelve in the three files - and a hopper pulls items in, so a parked wagon is four item sinks. They carry **nineteen sign block entities** (13, 4 and 2) and **every one is blank** - `front_text`, `back_text` and `is_waxed` present, no text in any - because a template cannot carry a sign's lines; they arrive as boards, and any words are the assembly's to write. The merchant's two boards hang under its awning and the hay cart's two under a slab with open air to the side, so the first placement is where to see whether they hold. And the merchant's cart keeps a skeleton skull and a three-pickle sea pickle among its goods - keep or drop by eye. **Why they are not in a village decor pool:** a decor socket draws a piece the width of a street's edge - vanilla's lamp is a fence post with torches, this pack's is 3 by 3 - while a wagon is five wide, five to nine long, with shafts running out behind, so a socket that drew one would lay it across the road and into the next plot. They belong with the benches and the lamp posts as **sited** decoration: the merchant's at the square's north edge with its shafts out and a second on the pin lane on market day, the covered cart at the mill and the granary, the hay cart at the mill and the fields. **The timber stays spruce on purpose** - the repaint rule turns a 2012 hand's six woods into one oak because a wall should not be built of six, and a cart is not a wall. **Checked:** all three at the sizes and counts above with states and supports enumerated, entity lists empty, every sign entity blank, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** none placed - a hopper read as a wheel, the merchant's boards holding under its awning, and a five-wide cart on the square's north edge without blocking the way. **Still wanted:** the smial and the Town Hole as rooms behind the two chosen faces (the next build), an auction floor, a Training Hall, signposts at the gates and the pin, a hobbit civic hall, and the `MichelDelving` assembly - which is what would sit these three wagons, since nothing else does. The site is still unprobed - no save has generated the ground at -40, -2740.

**The nine hobbit holes are fronts and not burrows, the trading hall and the blockhouse are in, and the lamp burns warm.** `templates/schematics/hobbit_holes/` holds nine plots at 16 by 14 by 15 to 30 by 14 by 15, and all nine convert cleanly - and all nine are a garden with a hillside face along one edge, a retaining wall, a doorway, windows, flowers, a tree and a fence, **with two or three blocks of recess behind the arch and nothing further**. None of them closes a room (the largest air pocket in any is three cells), none has a bed, chest, table, furnace or shelf, and eight have no door at all. The two burrows the hobbit village already builds from are the answer to what that means: `ttmhouse_hobbit_house_2` and `ttmhouse_hobbit_3` are dirt hills with a hollow room inside and beds in it. **So none of the nine will do alone** - not for the smial, not for the Town Hole, not in the village pool - because the room is what a hobbit hole is. **Two are worth finishing:** `Hobbit8` (19 by 14 by 16) as the smial's front - a five-wide arched doorway in pale plaster with a glazed window either side - and `Hobbit3` (30 by 14 by 15) as the Town Hole's, with three windows, brick, stained glass and a ladder down to a lower floor; `Hobbit9` (28 by 15 by 19) is the third, a yard or smithy front. The six others are garden fronts and are held as such. What both of the two need is one job: **a hill built round the face and a room carved behind the arch** - which is the smial work the plan has been waiting on, and it is the next build rather than a conversion. **`micheldelving/trading_hall.nbt`** is the lawyer's house at 23 by 21 by 19 and 2,437 blocks - two storeys, a stair roof with an iron-bar and glass lantern at the ridge, and 54 bookshelves on three walls upstairs: a counting-house that keeps its own ledgers, which suits a Vendor Hall, and is not an auction floor, which wants open space and a counter ring. **`micheldelving/blockhouse.nbt`** is the barracks at 25 by 26 by 56 and 3,850 blocks after the fourteen-course stone terrace it was built on was trimmed away - two gabled ranges, a tower, a courtyard of gravel paths, eight chests, ladders and vines; the biggest piece the town has, longer than the market square is wide, and it wants the ground outside the hedge. **The lamp is warm in both files:** `village/decor/lamppost_4` and the owner's new `village/decor/signpost_1` carry a **sea lantern** where the verdant froglight was, which is what this project's converter already puts in glowstone's place - *a Shire square is lit with iron and glass, not with a block of the Nether*. `signpost_1` (3 by 8 by 4, 21) is that lamp with a fence and a `hanging_sign_mirkwood` board hung under the hood: a lane lamp that also names the lane. **Checked:** all nine measured - recess, air pockets, roofed floor, and the three pack burrows the same way; both new buildings read back at the sizes and counts above; both decor pieces at 19 and 21 blocks with the sea lantern in and every other state unchanged; `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - a warm street light at night, the lawyer's house from the square, a 56-block blockhouse on open ground, and how much hill `Hobbit8`'s face needs round it before the arch reads as a way in. **Still wanted:** the smial and the Town Hole as **rooms behind the two chosen faces** (the biggest gap, and the next build), an auction floor, a Training Hall, signposts at the gates and the pin, a hobbit civic hall to replace the medieval one in time, and the `MichelDelving` assembly itself. The site is still unprobed - no save has generated the ground at -40, -2740.

**The lamp, the bench and the paving are in, and the hedge is three sections and a filler.** `village/decor/lamppost_4` (3 by 8 by 3, 72) is the better street lamp of the four - stone-brick plinth, fence shaft, four arms carrying a verdant froglight under a stair-and-trapdoor hood - and the older `lamppost` stays for the lanes; its light is **green**, which is one block to change if the streets should be warm. `village/decor/bench_1` (2 by 1 by 4, 8) is two slabs of seat, two open trapdoors of back and a spruce shelf at each end: right at a door, short for the square - two butted end to end make a long bench. **The hedge** is `hedge_wall` (x 8,382), `hedge_wall_2` (x 8,366) and `hedge_wall_3` (x 8,387) - three overlapping sixteen-course windows of the same run, so their ragged crowns fall in different places - plus `hedge_wall_5` as a filler, all 5 deep and 9 tall in `hardened_leaves_fangornoak` alone. No corner tile: two 5-deep runs overlap solidly at a corner. **The roads are the square's floor**, not dirt: `tools/market_roads.py` builds `road_3/4/5` from the square's section (gravel kerb, stone-brick inlay where there is room, stone field) at ten courses - the square's own band interval - with a brick band on the last course. They are built to that section rather than cut from the square, since a cut from its middle is plain stone. **Checked:** sizes and counts above, one palette entry per hedge file, the road strips verified cell by cell, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - a green street light at night, a 4-block bench against the square, three hedge sections at 370 blocks a side and the bands on a paved lane are all the first placement's to say. **Still wanted:** a hobbit smial with a round door sunk into a bank (the biggest gap), the Town Hole, Vendor and Auction halls as buildings, a Training Hall, a Far Blockhouse, **signposts** - fingerposts at the four gates and at the pin, naming the way each points in both languages, with the sign's lines written by the assembly because a template cannot carry them - a hobbit civic hall to replace the medieval one in time, and the `MichelDelving` assembly itself. The site is still unprobed - no save has generated the ground at -40, -2740.


**Michel Delving has its bound and its gate: a hedge wall in fangorn oak leaves, cut out of the old Bucklebury hedge at 8,362, 40, 6,693.** `micheldelving/hedge_wall.nbt` is 16 by 9 by 5 at 701 blocks - the owner's hedge is 5 deep and 9 courses tall with a ragged crown, and the tile is sixteen clear columns of it; `micheldelving/hedge_gate.nbt` is 12 by 12 by 7 at 452 - a four-block passage between spruce log jambs, an arch of eighteen spruce stairs, two stone buttons, and the hedge crown swelling to twelve courses over it. Both are `tolkienmobs:hardened_leaves_fangornoak`, which is the only leaf that can hold a hedge up: an ordinary leaf with no log in reach decays, and a hardened one does not. **The cutter is new:** `tools/cut_structure.py` cuts one box out of a save into a single template, and `--swap OLD=NEW` drops the source's block state with the swap because the block going in is almost never the same shape (`hardened_leaves_fangornoak` has no properties at all; `--keep-props` is there for a swap between two blocks of one shape). **Two swaps were needed, not one:** the leaves, and the 26 spruce_wood cells that are the hedge's own skeleton - visible at the top course, and a spruce log standing out of a fangorn oak hedge is the seam this avoids. The gate's timber stays spruce: the owner's word was *just replace the leaves*. **The plan follows:** the boundary is a solid 5-deep hedge band with a gate at each of the four ways in, and the roads are unchanged at 3 to 5 wide dirt path or gravel. **Checked:** both read back at the sizes and counts above, the wall with one palette entry and the gate with nine, no spruce leaves left in either, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - whether a 9-course fangorn oak hedge reads as a bound round a town of low roofs, whether one 16-block section repeats its ragged crown visibly along a 370-block side, and whether a four-block gate passage is the width the traffic wants are the first placement's to say. **Lamps are in hand** - `structure/lamppost.nbt` (3 by 8 by 3: cobblestone wall foot, oak fence shaft, oak slab lantern) and its two variants, so the town's lighting is not owed anything. **Still wanted:** a hobbit smial with a round door sunk into a bank, the Town Hole, Vendor and Auction halls as buildings, a Training Hall, a Far Blockhouse, a paving kit matching the square's stone, benches and signposts, a hobbit civic hall to replace the medieval one in time, and the `MichelDelving` assembly itself. The site is still unprobed - no save has generated the ground at -40, -2740.


**Michel Delving has a mill and a well, and its roads are 3 to 5 block paths of dirt path or gravel.** The owner's `Medieval_Grainmill.schematic` and `well9671976.schematic` are `micheldelving/mill.nbt` (29 by 41 by 28, 3,392 blocks: a stone mill house with a walled pond and a race under a square timber windmill tower, its sails above the roofs) and `micheldelving/well.nbt` (12 by 11 by 14, 618: a stone kerb round the water, four oak posts, a shingle dome, and a hopper for the bucket). The mill keeps its own ground plate, because its pond and race are cut into it. **Three table gaps the pair found, all fixed:** the fence and gate ids were mapped for oak and spruce only, so the well's birch post was falling out; the hopper (154) had no entry, which was the well's bucket; and the wooden button (143) had none either - eighteen cells of the well's roof, which `--shire` now puts the roof's own planks in, because a button cannot hang in a dome. The mill also brought the mixed-wood problem at its worst (508 oak logs against birch, spruce and jungle in one frame), so `--shire` repaints every other wood's log, planks, slab, stairs, fence and gate to oak and leaves the snow-block whitewash alone. **The roads have an owner's spec and the plan carries it:** 3 to 5 wide as needed, dirt path or gravel - 5 on the two through ways that meet at the pin, 4 in the cross lanes, 3 in the closes - and the proposed layout is redrawn with gravel on the through ways, dirt path in the lanes, the mill (22) west of the south pond at 8, 115 and the well (23) in the square's north-west corner at -20, -18. **Checked:** both read back at the sizes and counts above, no bare block name and no non-oak timber in the mill, the well keeping all 618 cells, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - no sail watched turning, no race filled, no water drawn, and no 5-block gravel street walked against a 3-block path. **Still wanted:** a hobbit smial with a round door sunk into a bank, the Town Hole, Vendor and Auction halls as buildings (the square seats stalls only), a Training Hall, a Far Blockhouse, hedges and garden walls, a gate piece for each of the four ways in, a paving kit matching the square's stone, benches and signposts, a hobbit civic hall to replace the medieval one in time, and the `MichelDelving` assembly itself - the seven templates are data files that nothing places. The mill's sail arms are bare timber: canvas on them is a two-minute change if the owner wants the sails to read as cloth. The site is still unprobed - no save has generated the ground at -40, -2740.


**The Mathom House is fitted out as a museum: `tools/mathom_house.py`, 33 fittings changed, no building block touched.** The shop's reading was in its fittings, not its walls, so the tool rewrites those and nothing else, and re-runs clean after any reconversion: nine **stone counters** along the north and west walls are now `chiseled_stone_bricks` **plinths with a glass case on each** (and the three flower pots that decorated the displays are cases too); the **three emerald blocks** on the open south counter are glass cases, with the gems moved behind the iron bars - a plinth and emerald in the screened niche at (17, 1, 13) and (17, 2, 13); **two free-standing cases** in the middle of the hall at (15, 10) and (18, 10); the **two furnaces** are bookshelves, the record being an archive rather than a workshop; and the lime and light-grey wools are white again. The tool checks every cell before writing it - only empty cells or the exact block being replaced - and asserts the bars are untouched, so it cannot cut a hole in the building. **Checked:** reads back at 31 by 16 by 19 and 2,659 blocks (12 more: the cases and the treasury), every changed cell verified by reading the file back, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - whether a case on a plinth reads from the door, and whether two cases fill an 18 by 11 hall enough, is the first placement's to say. **What blocks alone cannot do:** the cases are empty and the six signs blank, because a sign's lines and an item frame's item are block-entity data and a template carries none - the `write_tile` writer always writes an empty `entities` list. If the museum should actually *show* things, the assembler would have to place item frames and armour stands, or fill the cases' block entities, when it lays the build; that is a job for `MichelDelving` and not for this file. **The shell's own caveat stands:** the oak roof and square eaves are 2013's.

**The Mathom House's chimney carries smokers, not campfires, and the owner's call is that a live smoker smokes - the file stands as he wants it.** His block was always the smoker: its stone face hides in the stack where a campfire would read as a fire on the roof. `--smoke` writes `minecraft:smoker` with `lit=true`, `facing=north`, at **(16, 13, 14), (17, 13, 14), (18, 13, 14)** - the whole row of pots at the head of the chimney - with the seven cobwebs still gone and the hearth's own `fire` still a campfire, since that one must not spread. **What was weighed and decided:** a smoker smokes while it is active, which means burning fuel held in its block entity, and a template carries a block's state and not its contents - so the question was whether a placed one keeps smoking. The owner's answer on 28 November 2026 is that it does once live, so nothing changes in the file. **If it turns out to go out,** the fix is a top-up in `MichelDelving` when the assembly exists - a coal every eighty seconds, or re-lit whenever the town is raised - with campfires over the pots as the fallback that never stops. **Checked:** reads back at 31 by 16 by 19 and 2,647 blocks in 68 states, three smokers with `lit=true` and `facing=north`, no campfire or cobweb in the palette, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - the plume has not been watched, and the owner expects it to appear once the build is live.

**The town hall is in - `micheldelving/town_hall.nbt`, 39 by 28 by 27 at 3,838 blocks - and it is the biggest piece the town has and the least Shire-like.** The owner's `Medieval Town Hall.schematic` gives a long timbered hall, a central tower, a second tower on the wing and a courtyard between them: right massing for a hall, wrong century for a hobbit town, with gold finials and white-wool stairs spiralling the towers. It is taken as a shell for a hall to be placed and judged; a hobbit civic building would replace it. Two things had to go for it to be a building rather than a machine: **18 pistons and 18 piston heads** became oak planks in the same cells, and its two-course **dirt plinth** (2,223 blocks, with 18 torches buried in it) is trimmed, so the floor course becomes the template's own. The rest is kept - 20 chests, 12 bookshelves, 32 signs, 20 ladders, 18 doors, 61 torches, 728 oak stairs and 441 oak logs, and the two gold finials, which are attached and not markers. **Checked:** reads back at 39 by 28 by 27, 3,838 blocks in 62 states, no pistons, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed, so which way the front faces, how the courtyard meets a 48 by 36 market, and whether towers that tall sit right over a town of low roofs are the first placement's to say. **What the town still lacks:** a hobbit burrow - a smial with a round door sunk into a bank, which is the Shire's defining building and which none of the five templates is - the Town Hole, the Vendor and Auction halls as *buildings* (the square only seats stalls), a Training Hall, a Far Blockhouse for the bounders, a mill that reads as a mill on the south-west stream, a lane well, hedges and garden walls for the town's bounds, benches, a gate piece for each of the four ways in, a paving kit that matches the square's stone, and **the `MichelDelving` assembly itself**, which does not exist yet - the five templates are data files that nothing places. The site is still unprobed too: no save has generated the ground at `-40, -2740`.

**The Mathom House's chimney smokes with three lit campfires, and the cobweb plume is out of it.** The owner asked for the cobwebs taken out of the chimney and a campfire put at the top instead. The build's smoke was seven free-floating cobwebs in two drifts over a chimney head capped with three flower pots along `x 16..18` at `y 13, z 14`; cobweb does not smoke, a lit campfire does. `tools/schematic_structure.py` has `--smoke` for it now: a cobweb is walked down to the first block under it, and a chimney pot found there becomes a lit campfire - with the rest of that course's pots lit too, since a fire-pot-fire mouth reads wrong. The west drift had nothing under it but the roof, so it simply goes. The file is unchanged in size and count - 31 by 16 by 19 at 2,647 blocks - now in 68 states, with fire at **(16, 13, 14), (17, 13, 14), (18, 13, 14)**, no cobweb left, and the other eight pots (three on the west roof edge, four indoors) left alone. **Checked:** reads back with the three campfires carrying `lit=true` and no cobweb in the palette, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed, so no plume has been watched - whether three campfires read as one chimney smoking, and how the plume sits against the market square, is the first placement's to say. **The rest of the Mathom House note stands:** the shell is right, the oak roof and square eaves are 2013's, and the roof is the piece to rebuild first if it does not hold up.

**The Mathom House has a shell - `micheldelving/mathom_house.nbt`, 31 by 16 by 19 at 2,647 blocks - and it is the right massing in a 2013 finish.** The owner's `PKSJewelry.schematic` is a jeweller's shop, but a shop of this size is what the town's museum needs: everything else in hand is either Bree's grey stone or one storey of hobbit house, and this is a two-storey stone-brick building with deep eaves, a chimney, a second gable and an L-shaped yard, carrying counters, chests, a furnace, iron bars, ladders, flower pots and signs for the displays. It is laid whole with its own turf plate kept as the base, so the plot is dressed before anything stands on it. **What it is not is finished:** the roof is oak planks with smooth-stone ridges rather than slate or thatch, the eaves are square and boxy, and there is no round door - the silhouette is the part worth taking, and the roof is the piece to rebuild first if it does not hold up beside the market square. **Two more gaps in the tool, both fixed:** beds (id 26) were not in the table and their four cells fell out as air (they are `red_bed` now, with facing, part and occupied read off the nibble), and the end portal frame the build used for a jeweller's case becomes an emerald block under `--shire`. The author's smoke is five courses of cobweb stacked over the chimney, and dropping it is what takes the box from 23 high to 16. **Checked:** reads back at 31 by 16 by 19, 2,647 blocks in 67 states at `DataVersion 4790`, every palette name a block this build has, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - the two gables reading as one building beside the square, the oak roof against the pack's slates, and the yard as a forecourt are the first placement's to say. **Still wanted:** a hobbit civic hall and the Town Hole, a small smial to sink under a bank, a mill that reads as a mill on the south-west stream, and the small dressing - hedges, a well, benches and lamps.

**The market square is the town's, and it is the owner's own build: `micheldelving/market.nbt`, 48 by 10 by 36 at 2,892 blocks.** `Templates/schematics/market9401729.schematic` is a paved square with an inlaid border, eight stall canopies on fenced frames, four banner poles and a fountain ringed at its centre - the piece the plan's crossroads was missing, since `ttmhouse_human_market` is one 15 by 9 stall building rather than a square. Its bottom course fills all 48 by 36 cells, so it lays as pavement over the ground and has no interior and no pad to trim; it converts whole, and the only thing removed is one white wool standing alone at (6, 8, 33). The goods come with it - 22 chests, 20 iron bars, 5 anvils, bookshelves, a furnace, a cauldron and a crafting table - and the coloured wools are produce rather than markers. **The conversion found three real faults in `tools/schematic_structure.py`, all fixed:** sandstone (id 24) was not in the table at all, so 9 of the square's cells were being written as air; `cobblestone_wall` (id 139) was written as `minecraft:cobblestonewall`, which is not a block and would not have loaded; and the Nether blocks the build carried - netherrack, one glowstone, the author's monster-egg stone - are repainted under `--shire` to granite, a sea lantern and stone. **Checked:** reads back at 48 by 10 by 36, 2,892 blocks in 39 states at `DataVersion 4790`, every palette name a block this build has, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing placed - the square is a file, the plan it is meant for is still on paper, so the fountain's ring meeting the town's paving, the stalls facing the road in and the canopy heights against the pack's own houses are all the first placement's to say. **Still wanted for the town:** a hobbit civic hall and the Town Hole, the Mathom House and its forecourt, a small smial to sink under a bank, a mill that reads as a mill on the plan's south-west stream, and the small dressing - hedges, a well, benches and lamps - in this pack's own materials. **The vendor-stall ask is answered by this square;** an arcade round it, if the owner wants roofs over the stalls, is a second piece and not part of it.

**Michel Delving has two pieces of its own - the raised granary and the thatched cottage - and they are the only two of the 28 NBB builds worth having.** The owner's set is a 2012 human village: grey stone, cobble, dark shingle, snow-block whitewash and red brick roofs. It is Bree's architecture rather than the Shire's, with no round doors and no earth sheltering, and next to this pack's own houses it is a coarser hand; its buildings also have no interiors, which is why they read as skeletons in a picture and had to be measured course by course before being judged. Two survived that reading. `micheldelving/granary.nbt` - a deck at its second course on stone piers, closed walls above it, a ladder to the loft, brick-shingled roof - is **13 by 13 by 15**, 659 blocks, and belongs at the field edge and behind the market's stores. `micheldelving/cottage.nbt` - one room of 9 by 10 under a hay roof with a chimney - is **13 by 11 by 18**, 591 blocks, and belongs on the burrow fringe and at the ends of the lanes. The other 26 are out, and the reasons are worth keeping: the windmill and the smithy duplicate `ttmhouse_dwarf_windmill` and `ttmhouse_dwarf_blacksmith` at a worse finish, the stable is 36 by 41 of rubble, the waterwheel has no wheel that reads, the well is a mound of stone, and the shops, houses and apothecary are `ttmhouse_human_small_house` with white plaster gables and a lower finish. **The converter is the durable part:** `tools/schematic_structure.py` reads a legacy `.schematic`'s numeric ids and writes the pack's structure format through `grab_build.write_tile` at `DataVersion 4790`, with `--trim` for a capture's turf plate, `--drop-islands` for the gold block these authors pin over every roof, `--crop` to put the build's own corner on the template's, and `--shire` to repaint snow block to birch planks, sponge to hay, mycelium to grass, end stone and bedrock to smooth stone and stone, the nether-brick leftovers to their stone equivalents, dead bush to short grass, and to drop the cobwebs - a home on a lived-in lane is not a ruin. Signs come across blank, since a 1.12 tile entity is not a tile entity this build reads. **Checked:** both files read back at the sizes and counts above, `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing has been placed, and the block names are the converter's table rather than anything the game has loaded - the first placement is where a wrong stair facing or a slab on the wrong half will show. **Still wanted for the town, and not in either hand:** a hobbit civic hall and the Town Hole, the Mathom House, a market arcade with vendor bays, a small smial to go under a bank, a mill that reads as a mill on the stream at the plan's south-west, and the small dressing - hedges, a well, benches, stalls and lamps - in this pack's own materials. **The layout is still a proposal:** nothing has been assembled, so these two templates are unplaced until the `MichelDelving` assembly exists.

**Bucklebury is announced the way Hobbiton is, from a point in its own ground rather than from its pin.** Hobbiton has had an `ANNOUNCE` entry since 20 November, because the Shire is entered through the portal and a circle drawn on the mark inside the village did not reach the crossing; Bucklebury had none, so its banner was drawn round its pin, the cut's own low corner at 1380, 95, -3432, which reaches the road a traveller arrives on and stops 200 blocks short of the town's east edge at 1857. `Places.ANNOUNCE` now carries `bucklebury` -> `ArdaMap.buckleburyCentre()`, the middle of the 478 by 278 footprint at its own ground - **1619, 95, -3293**, the point `ArdaMap` already writes the town's name at. It stands 276 blocks from the pin and 264 from the town's north-west gate at 1379, -3183 where the road from the bridge arrives, so a player stepping onto that gate is inside the circle and every block of the town is too; Brandy Hall's west corner at 1561, -3231 is 85 away, the mustering hall at 1473, -3221 is 163 and the owner's own block at 1481, -3213 is 160. `Places.standTowns` re-stands a town whose arrival point has moved, so a world that already holds the corner pin moves its circle on the next start; the pin itself is untouched, and so are `Bucklebury.complete`, the hall and the roads. **Checked:** `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** no banner was watched and the town is not raised in any world yet - the reach is arithmetic on the constants.

**Bucklebury has its mustering hall, sited on the owner's block of 28 November 2026 and facing north.** `1481, 93, -3213` is the grass he stood on (92 under his feet) on the dry spit between the lake's two arms; a 16 by 16 box hung east and south of it takes 81 columns of the lake, so the box is centred on him - `x 1473..1488, z -3221..-3206`, dry throughout, ground 92 to 94 - and the pin is its low corner, **1473, 93, -3221**, the y being the block he stood in, so the floor course goes into the grass at 92. `TownHalls.TURNED` puts the notice board (template `[11, 1, 15]`, the south face) on the box's low-z face at **1477, 93, -3221**, with the north door beside it at 1480-1481, -3220: the job board entrance faces north. Bucklebury is in the catalogue now (`Places`: West, no beryl), so `TownHalls.template` answers `faction_hall_west`, `waits` asks `Bucklebury.complete`, and `Bucklebury` raises it at a start when the note says the town stands and after its own pass - never before, since the pass clears the footprint. **Checked:** `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing raised - the sweep of the knoll, the board's north face and the two-block relief across the box are the first raise's to say. **If the hall should stand further north or west of his block,** the pin is one block and the whole scan is in `Pins`; **if Bucklebury should keep no alliance hall at all,** taking `bucklebury` out of `Places.TOWNS` and the pin out of `Pins.SOURCE` is the whole of it.
**The ground is measured on its own ground now, not on the trees in it - the terraced ground and the plate of leaves of the three pictures of 28 November 2026 are one read, and it is out of both passes that made them.** `Drape.dress` (a build's declared shoulder, which is how a camp's ring is dressed) took each column's height from `MOTION_BLOCKING`, so the cap it eased to was the crown's own height - the ground terraced to the wood, and a fill whose top course was the column's own skin came out as a flat plate of that tree's leaves. `CutCommands.rim` (the band kept standing inside a cut's own edge) took its height from `MOTION_BLOCKING_NO_LEAVES`, which still answers with a trunk, and this mod's logs are in no tag; a tree in the band lifted the bank to its wood and the fill laid dirt and grass up through the tree. Both read the ground down through the tree now (`footing`, `Footing`), by the walk `Dressing.standing` has used since 26 November, stopping at the first solid or fluid block, and a column a tree stands over is left exactly as it stands - a shoulder is laid on ground and never through a crown. **Checked:** `compileJava` exit 0, diff-check clean, no lone LF, CRLF throughout. **Not seen in a world:** nothing raised or dressed since, and the pictured world is no longer in `run/saves` (`Road Construction` holds bare ground at 869, -2510), so a bank beside a tree is the next raise's to say. **Still the owner's:** the terraces already in his ground, because nothing lifts ground. **If a bank should still rise past a tree** - taking the tree with it rather than stopping at it - that is one line in `Drape.dress` and a probe before a world is loaded.

**The road leaves Hobbiton once now: its second arm begins at 597, -2787, where the owner's own section stops.** The five screenshots of 28 November 2026 are the reading of it - a fork at the village that should not be there, his own road (the left one) running out to 597, -2787 and stopping, and the line he corrected (the right one) leaving the same block and coming back east across z -2878 - and the saved ground says why: `planned_1166_-3126_868_-2518` was planned out of 868, -2518, the village's water lies across any line south from that junction (x 864 to 900 and wider, z -2866 to -2630), and the walk priced the water and the bank higher than the detour, so it ran west to x 706 by z -2782 and back east to 820, -2900 before heading south: 405 stations of hairpin, with `planned_1140_-3131_820_-2900` (329 stations of gravel) laid on from its far end. Both are out of the table. `planned_597_-2787_1140_-3131` starts where his road stops and runs to 1140, -3131 - one section, no water, no span - and `planned_597_-2787_868_-2518` is written from Hobbiton again (`at(868, -2518)` to `at(597, -2787)`), its id unchanged because that is the name the save knows. The crossing arm is as it was: three sections, one stone span at z -3212 between the banks at 1239 and 1277, thirty-nine columns of deck at 85, and its far end at 1380, -3200. Three legs probe as 1, 1 and 3 sections, five sections in all and one bridge. **Not seen in a world:** compiled and probed only - one road out of Hobbiton, the dry run from 597, -2787 to 1140, -3131 and the far end standing short of the town are the next fresh world's to say. **Still open:** `Roads are Hard` keeps the two arms it laid, hairpin and all, because nothing lifts a road - seeing this needs a fresh world, or those blocks taken up by hand. **And still his to lay:** the road on from 1380, -3200 into Bucklebury.

**Arm two bends west to 820, -2900, so the road from Hobbiton to Bucklebury crosses one river - the stone bridge - and nothing else.** The drawing puts a second water across any line from the junction: the Hobbiton side's own, x 864 to 900 and wider, from z -2866 up to where it meets the town's channel at -2630. The walk would not pay the toll, and a sixteen-block lane cannot see a one-column edge, so it ran the line down that edge, waded the last column for eighteen blocks, and the dense pass cut an eighteen-column span at x 863 - the second bridge `Bucklebury Ferry` stood. The bend goes round the water's south end, where the map is dry from z -2872 down: four legs now probe as 1, 1, 1 and 3 sections, six sections in all and one bridge, for 138 blocks more road (809 against 671). **Not seen in a world:** the bend graded on live ground is the next fresh world's to say. **If the straight line with a bridge at x 863 is what you want instead,** it is one line back and the probe will say what it plans first.

**The crossing arm is aimed at Bucklebury now - 1140, -3131 to 1380, -3200 - and crosses the river once.** `Bucklebury Ferry` (28 November 2026) laid nine sections and **two stone bridges 23 blocks apart**, at z -3108 and z -3085, with the road between them running back west and the arm ending at 1320, -3131 short of the town. The channel runs north-north-east, so a leg drawn due east along z -3131 runs along the water and the walk - pricing water by its depth and the bank beside it - followed it and crossed twice; a road's bridge word then stands every span it makes as the stone pair. Measured with a new off-game probe (`tools/sampleprobe`, task `ardaRoad`, class `RoadProbe`) that plans a leg from the same drawing a fresh world reads: on the old row no length mends it, and aimed at the town it plans three sections with one span of thirty-nine columns between the banks at 1239 and 1277 on z -3212 at deck 85, road in from 1140, -3131 and road on to 1380, -3200. **Not seen in a world:** compiled and probed only - the single span standing, the arrival on the town's west edge and the old two-bridge ground in `Bucklebury Ferry` staying put are for the next fresh world. **If the road should arrive elsewhere in the town,** it is one line, and the probe will say what it plans before a world is loaded.

**The crossing arm runs 1140, -3131 to 1320, -3131 now - seventy-five blocks of road into the near bank and sixty-four out of the far one, with the bridge where the drawing's channel is.** `Buckland` laid it as 7 stations running backwards from 1203 to 1197 and no span, because a span takes the sixteen blocks either side of its banks into itself and both of the arm's ends stood inside that reach. Read from `ArdaMap.sample` at z -3131: dry ground 83 from 1140 to 1215, channel 1216 to 1254 (bed 71 to 80, water 82), dry ground from 1256 rising to 86 at 1320 - a forty-two column span, two ends and one middle of the stone pair, deck 84. Arm two ends on 1140, -3131 so the three still meet. **Not seen in a world:** compiled only - the span standing, its ends on dry ground and the meet at 1140 are for the next fresh world.

**The three arms read as one road now: 597, -2787 into the junction, the junction on to 1180, -3131, and that across the river to 1271, -3131.** The owner found it in the table - the first two entries both began on 868, -2518 - so `planned_597_-2787_868_-2518` runs `at(597, -2787)` to `at(868, -2518)` and each arm begins on the block the one before it ends on. The ids and the bridge word are as they were; the country the line crosses is the same either way, since both ends are pinned to the blocks named, so what the order decides is where the arm's first station stands and which end its grade is settled from. **Not seen in a world:** compiled only - no fresh world has planned these ends yet.

**The three arms out of `868, -2518` now read in the order the road is walked, and the crossing arm starts far enough west of the river to plan a road.** `planned_1166_-3126_868_-2518` runs `at(868, -2518)` to `at(1180, -3131)`; `planned_1271_-3108_1166_-3126` runs `at(1180, -3131)` to `at(1271, -3131)`, still naming `bucklebury`; the 597 line is as the owner wrote it. The owner's fresh world `Buckland` (28 November 2026) is why: arms two and three were written from the bridge end, so the table read as a road home from the bridge, and arm three's west end at 1203, -3131 was only ten blocks off the water - inside the sixteen blocks a span takes into itself - so it laid 7 stations running backwards from 1203 to 1197 and no bridge at all, with the river at z -3131 water from x 1216 to 1252 and bare. 1180, -3131 is thirty-three blocks from the near bank and is the block arm two now ends on. **Not a coordinate fault, and still open:** arm two's plan stops in open water 58 blocks short of its own span in `Buckland`, because the drawing gives a sixteen-column channel at 1065, -2600 where the world has a lake some seventy wide - the plan reads the drawing and cannot see the lake. **Not seen in a world:** compiled only - no fresh world has planned the new ends, so the stretch of road before the crossing, the stone span standing over the river and the lake's cut through arm two are all the next fresh world's to say.

**The owner has re-cut where the eastern arms meet, and it is in the table as he wrote it.** The three lines out of `868, -2518` now read: `planned_597_-2787_868_-2518` with its ends the other way round (`at(868, -2518)` to `at(597, -2787)`, noted `/** Hobbiton -> Bucklebury */`); `planned_1166_-3126_868_-2518` from **1203, -3131** to the junction, where it started at 1166, -3126; and `planned_1271_-3108_1166_-3126` from **1271, -3131** to **1203, -3131**, still naming `bucklebury`. The stone span crosses at z -3131, banks x 1255 to 1213, so the bridge is now inside the 1271 line rather than forty-seven blocks east of where that line used to stop: the word and the crossing are on the same road. The ids stay because the save's store is keyed by them and a restored section replaces the named one, so `Bucklebury - Redux` is untouched and keeps what it laid. **Not seen in a world:** compiled only - no fresh world has planned these lines, so the stone pair standing over the river from the word alone, the dry foot at 1203, -3131 and the reversed 597 line's own section ids are unread. **If the reverse on the 597 line was not meant,** putting its ends back is one line; nothing else depends on the order except which end a fresh plan numbers from.

**Three more roads are named, and the bridge with no name on it is out.** `Roads.NETWORK` holds the owner's own `planned_597_-2787_868_-2518` (297 stations in `Bucklebury - Redux`), the arm from 1166, -3126 up to the junction at 868, -2518 (407 stations, standard bridge), and the arm from 1271, -3108 down to it, which names `bucklebury` so its span is the stone pair. They stay three lines - his word on the day - so the junction is three roads meeting, not one road turned a corner. `planned_1284_-3128_1166_-3126` is out: a bridge with no bridge named on it, 23 blocks from the stone one over the same river, and a world that walked it keeps it. `Named` now carries a bridge word, `network()` plans the road with it, and `Bridge.piers` is a supplier with `support()` reading it when a span is stood, so the table can be read as the class loads. **Checked:** `compileJava` exit 0, diff-check clean, no lone LF, CRLF in both files. **Not seen in a world:** compiled only - no fresh world has planned any of the three, and `Bucklebury - Redux` keeps the plans in its own store under the same ids, so nothing of its ground moves.

**Brandy Hall's inside is air, and its door side is cut open.** The template carried no air at all, so `placeInWorld` left the town's ground standing in every room; the 11,609 cells written last time were only the pockets the hall's own body encloses, because every doorway opens the inside to the outside and the flood fill walked in through them. Air is now written for every cell of a column the build draws a floor under and a roof over - **42,420 cells, 30,811 new**, 139,469 blocks in the file - and a column the build draws nothing in gets none, so nothing past the walls is touched. The doors were a second thing: the hall's floor is three under the town's deck line and the town's ring is measured from its own footprint, which knows nothing of a hall inside it, so the bank stood over the doors. `Bucklebury.drape` cuts the box to the hall's floor course and eases the 12-block ring past it back to the country, before the template is laid (a cut after would take the hall's lower walls with the bank), leaving water and never filling. **Not seen in a world:** nothing laid since - the ground at the doors, the drop to the street across the ring and whether 12 blocks are enough uphill are the next raise's to say. **A world already holding the hall keeps it as it is:** the guard finds it and lays nothing, so seeing this needs a fresh world or the hall's blocks lifted.

**The road out of 871, -2510 is the network's first leg again, and the only one of that day's walking.** The owner laid it on 27 November 2026 in `Bucklebury - 2`, whose `road_plans` store holds `tolkienmobs:roads/planned_1200_-3500_871_-2510`: three wide of the country's own surface (`WILD`), 1200, -3500 up to 871, -2510, with a span over the water it meets, so the store names three sections. `Roads.NETWORK` carries the two ends and the kind, exactly as the Bree-to-Shire stretches did on 25 November, and the plan's own section ids are the store's, so his world restores its plan over the named one instead of laying a second road. **The other road in that store is not recorded:** `planned_1387_-3196_14274_-3500` is his mistake and he is laying it again, so a fresh world plans nothing on that line. **Not seen in a world:** compiled only - no fresh world has planned this leg, and the road he walked keeps the blocks it has.

**Brandy Hall moved 26 south and 3 down, and it stopped cutting a box of air round itself.** `HALL_AT` is `1561, 92, -3231` now - box x 1561..1678, z -3231..-3129, front door 1620..1630, -3136 - so the build stands three under the town's deck line rather than on it. The sweep that cleared all 595,546 cells of the box before laying it is gone, because that is the box of air the owner saw. The template had no air of its own to replace it (97,049 blocks; `minecraft:air` in the palette, worn by no block), so a flood fill from the box's six faces found the 11,609 unwritten cells the hall's own body encloses - rooms, shafts, the space under its floors - and those are air in the template now (108,658 blocks), the other 486,888 left unwritten, so nothing past the walls is touched. **Not seen in a world:** nothing laid after the move - the ground at 92, the hall's own inside, and where its rill meets the town's water are the next raise's to say, and a world already holding the old hall gets a second one beside it, since nothing clears the old box any more.

**Brandy Hall stands in Bucklebury, and it is the town's fifth stage: the town's own pass lays it on the ground it has just dressed.** The owner set 1449, 92, -3203 as the spot, asked for it after the four steps and for the hall's little water feature to meet the town's water, with room for a path from its front door. That block is the bed of a peninsula in the lake - water five blocks east, twenty-three west, fifty-two north - so a 118 by 103 box there takes 1,611 lake columns, and no box inside the 478 by 278 footprint is dry at all (6,214 water columns run through the town). The box is the first ground east of the lake that holds the hall whole and stays inside the cut: **x 1561..1678, z -3257..-3155**, west edge at 1561 against the lake's nearest water at 1558, and the build's own rill meeting the town's water at **1594, -3189** on its own grounds. Laid unturned so the front doors at 1620..1630, -3162 open north over its grounds, with the ground course at **y 95** (corner 82 plus `deck` 13). `Bucklebury.hall` sweeps the box first so the town's streets and house feet do not stand through the walls, guards with `Sites.standsAt` so a hall already standing - even one a player has been inside - is left alone, and is called after the town's note in the finished branch and at a start only when the note says the town stands. It does not use `TownHalls`, which needs a catalogue town and a walked pin; the box is written in `Bucklebury`. **Not seen in a world:** nothing was raised - no world made, no hall laid, so the seat on the street course, the 206 wet columns inside the box, the rill's meet with the lake and the front are all unread.

**A road can be told which bridge to stand, and the stone bridge is named on the command that plans it.** `/tmroad build`, `pin` and `plan` take a bridge word after the kind - `/tmroad build 480 -6 main bucklebury` - and every span the plan makes carries that bridge's two pieces, so the owner's `bucklebury_end`/`bucklebury_middle` pair with its cobblestone-wall piers is stood without the road happening to cross the block `Roads.BRIDGES` names (438, -49, within 8). `last` and `lastbridge` name the Last Bridge's pair the same way; a word the table does not hold is refused with the names it does hold; a leg that crosses no water answers that the bridge stands nowhere. `Roads.bridge(span)` now reads the span's own pieces before the water, so a named bridge cannot be overridden by the table's block, and the choice survives a restart because a span's pieces are already what `road_plans` keeps. **Not seen in a world:** compiled only - no leg planned, no span stood.

**Bucklebury is finished for this stage, the owner's call of 27 November 2026; its strips were a size-order bug, not a hole in the cut, and the town stands four blocks higher.** `CutCommands.parts` passed the table's across, tall, deep into a `Part` that holds across, deep, tall; a 48-cube hides that swap, but Bucklebury's upper pieces are 48 by 29 by 48, so every one was laid 29 deep and its last 19 z-rows were dropped by `lay`'s box - 14 pieces, 64,208 blocks, 6,501 columns, and the two 19-row bands the owner photographed at z 29..47 and 77..95 are where that hillside stood over the country's own stone (y 125 diorite and gravel where the cut wants grass at 143..145). Bree has been losing the same way since its first raise: 154 of its 462 pieces are 48 by 12 by 48 or 16 by 12 by 48, 2,999,808 blocks over 249,984 columns, so a fresh Bree is owed too. The corner is now `1380, 82, -3432` - `ArdaMap.BUCKLEBURY_Y` 78 to 82, `Pins`'s `bucklebury` 91 to 95, the pin standing on the town's floor - because the hill stands over parts of the floor and the owner asked for four. The footprint, the `deck` of 13 and the drape are unchanged. **Not seen in a world:** nothing has been raised since the fix; `Drape Test - 4` holds the old build at 78, and re-raising there puts the new town over it, so use a fresh world or delete that region. **The stage is closed:** the size fix and the four-block lift are what it is, and whether four is enough on the north side is the owner's to see in a fresh world rather than a task left here. **Still owed:** Bree's re-raise, which is the same bug over 154 pieces and is not Bucklebury's.

**Bucklebury raises itself: the town is in the mod for every world, and any player who walks within 192 blocks of its ground gets it.** The cut has been in the jar since `71470467` and nothing had ever asked for it - the only way in was `/tmcut clear` then `/tmcut place` at a corner somebody worked out by hand. `Bucklebury` is Bree's pass with this town's numbers: at a world's start it reads the cut out of the jar and plants it at `ArdaMap.buckleburyPlan()` (`1380, 78, -3432`), then pays four stages at five milliseconds a tick - ground a chunk at a time, eighty pieces one a step, the country cleared two hundred columns at a time, then the ring dressed at `DRAPE_REACH` with the town's floor (the table's `deck`, thirteen) and its trees left out. `/bucklebury raise` asks for it at once and `/bucklebury drape` dresses the ring round a town that already stands. The note beside the cut, `_stands.txt`, is the village's own: dimension, corner, cut fingerprint, drape version and seven probes, so a world that holds the town is left alone, a re-cut or a bumped `DRESS_VERSION` raises it again, and a trimmed town is caught by its ground. **No folk and no hall** - Bucklebury has neither cut yet, and `TownHalls` answers 0 for a town with no pin. **The corner is the pin's column 13 down** because the art's west edge stands a median of 13 over its own low corner and the scouted ground at 1380, 91, -3432 reads 90 to 91; if the owner re-scouts the pin, the corner moves with it in `ArdaMap` and nowhere else. **Not seen in a world:** compiled only - no world made, no chunk generated, nothing laid, so the pass's timing, the deck it dresses to and the meet at the west edge are unmeasured, and the owner's scouting is still what settles the site.

**Bucklebury's pieces carry the reference's block entities now, and the reference holds no item to carry.** The cut wrote no per-block `nbt`, so the schem's 479 block entities - 241 barrels, 138 chests, 46 beds, 20 trapped chests, 14 campfires, 10 heads, 6 signs, 2 smokers, 2 brewing stands - were dropped with the pieces as the pieces had no third key to hold them. The file itself settles the question the owner raised: every `Items` list in it is empty, and 13,221,431 decompressed bytes hold no `Slot`, `Count`, `count` or `components` key at all; the six signs are `{"text":""}` on all four lines in `black`; the 23 flower pots are bare `flower_pot` blocks with no `potted_` palette entry and no flower-pot entity, so there is no potted plant in the build to lose. **What the pieces now carry is what the reference has:** each entity as its block's own `nbt`, translated from that file's DataVersion 1976 to this pack's 4790 - sign lines and colour to `front_text`/`back_text` plus `is_waxed`, `Owner` to a `profile` whose UUID is four ints and whose skin is a `textures` property, the furnace and smoker clocks to `cooking_time_spent`/`lit_time_remaining`/`cooking_total_time`, empty `Items` to compound lists - so the ten heads keep the skins they were made with and the signs keep their colour. `tools/grab_build.py`'s `cut` and `write_tile` take the map now instead of dropping entities on the floor, and its docstring says so. **Checked:** 3,638,985 of 3,638,985 cells identical to the reference, 207,962 with a state, 80 pieces, no overlap, box 478 by 77 by 278, `deck` 13; 479 entities carried of 479, none differing, none dropped, none conjured, none on a block that is not written, each id on its own block. Pieces 9,576,267 bytes, 9,146 more than before. **Not seen in a world:** nothing placed - the heads' skins and the signs' colour are unread in game. **Still open:** no item was carried because none exists in the reference, so a build whose chests do hold something would come across with 1.17's item keys (`Slot`, `Count`, `tag`) untouched - that translation is not written. The corner at the pin (1380, 91, -3432) and the choice of a `Bucklebury` raising class or the two commands by hand are as they were.

**Bucklebury is a cut in the jar now, and it was cut from the reference build rather than from the export, because the export has no block states.** `Reference/hobbitvillage.schem` and the 60 tiles in `run/bucklebury_art` are the same build cell for cell - 3,638,985 cells each way, none missing and none extra - but the tiles' palette names every block bare: 246,137 cells lost a state, so leaves come back at distance 7 and `persistent=false` (they decay), tall grass as two lower halves, falling water as level 0, horizontal trunks stood up and every stair, slab, wall, fence, door and bed unfaced. The cut in `src/main/resources/data/tolkienmobs/structure/bucklebury` is the reference's states with the export's modern names, carried over on exactly two renames (`grass` to `short_grass`, 37,874 cells; `grass_path` to `dirt_path`, 301), 80 pieces of 48 cubes or less in a 478 by 77 by 278 box, `deck` 13. **The table is verified against the files**: every piece present and listed, sizes agreeing, 3,638,985 cells placed once with no overlap, every cell identical to the reference, 207,962 carrying a state. **What is not in it:** block entities - chests, pots, campfires, signs, brewers, smokers and the cauldron arrive empty, as Hobbiton's pieces do. **Air is not written either, so the town must be cleared before it is placed** (`/tmcut clear bucklebury <x> <y> <z>` then `/tmcut place bucklebury <x> <y> <z>`), which is the order the Shire's own raising uses; 10,912 columns have a room in them that only a clear opens. **What placement still needs:** the corner and its height at the pin (1380, 91, -3432), which wants the art's west edge (ground 13 over its own corner) set at the drawn ground there, and then either a raising class of Bucklebury's own on the model of `Hobbiton` or the two commands by hand. **Not seen in a world:** no world was made and nothing was laid.

**The roots under the mallorn and the mirkwood never generated, and the cause is the first block of every strand.** The trace began at `logs().getFirst().below()` - the ground under the lowest trunk block - and `traceRoot` writes only into air or a replaceable block, so each strand returned before placing anything: nothing in the game ever grew a `living_roots` block under a mallorn, a hardened mallorn, a mirkwood, a hardened mirkwood or an Old Forest oak, and 26.1's log order being a set's means the start was not reliably the lowest log either. `place` now takes the foot from `TreeFeature.getLowestTrunkOrRootOfTree`, turns one strand per bearing from it (the first turned by a random share), and steps out one column at a time along the ground, laying the root on the first earth within one block up or two down - soil, rock, sand, moss, snow, gravel - and stopping at water, an occupied top and any drop past two. One strand in five ends early. **What to look at:** a mallorn in Lothlorien and a mirkwood oak, for roots running out from the foot of the trunk over the grass rather than a bare base; the count of blocks per tree is not measured yet, and the strands are five blocks long at most, which is the decorator's own number. **Not seen in a world:** compiled only - no tree grown, no biome walked.

**A build's shoulder is a declaration from its own file now, and an underground build has one too.** `Drape.declare(level, structure, corner, size)` reads the template with its trees discounted and fills in the whole declaration - `DEFAULT_REACH` 12, a deck of nought, fill on, `RULES` 1 - and `Drape.dress(level, structure, corner, size)` reads and dresses in one call, so the ordinary build no longer writes a `Declaration` by hand. `Drape.enclose(level, declaration)` is the member for a build cut into rock: the surface ring's heightmap answer belongs to the sky there, so it leaves everything above the roof and below the floor alone and fills the ring between them with the country's own stone, read from the first solid block above the build's roof in that column - which is the trench a capture's air cuts and leaves. Sky or water over a roof leaves that column to `dress`, the build's own blocks are never replaced, and water in the ring stays. **Nothing calls either yet:** the camp, the crag and the village keep the passes they had, so both are compiled and unplaced. **Not seen in a world:** no world was made or dressed with `declare`, `enclose` or the one-call `dress`.

**The shore under the village's edge is a straight bank from the build's own edge to the water now, and the seam's 13-block-plus faces fall from 262 to 41 on the same ground.** The owner's 28 November look on `Drape Test - 3` had the east edge's fill still not meeting the seam, with firien and culumalda crowns standing at the land. `join` capped its fill at `water + to - 1` - a cone from the nearest water - so under an edge standing 28 over a pond two blocks out the line was 80 against a wall of 107 and the fill was refused: a 27-block face at the seam. The line is the straight bank from the wall's top to the water's surface over the wall's distance from it now (`water + round((wall - water) * (to - 1) / (to + away - 2))`, clamped to the water), which is the old cone wherever the drop and the distance are equal. One seed (480923) raised twice, `Seam Old` against `Seam New`: the first step out from the cut's edge is 0..2 blocks on 1,701 of 2,038 columns and 13 or more on 262 in `Seam Old`, 0..2 on 1,981 and 13 or more on 41 in `Seam New`; the drape line goes `21043 filled, 2780 left alone, 3863 of the river taken` to `21346 filled, 2452 left alone, 3868 taken`. `DRESS_VERSION` 17. **The 41 left are the build's own rim standing over water** - `(x,-2918) 112 -> 82..86` on the south edge, `(1417,z) 107 -> 79..82` along the pond's east edge - where meeting the seam means burying the water's edge; the country's trees at those feet are the same columns, so the crown count barely moves (lebethron 734 to 750, culumalda 247 to 248, oak 100 to 81) and no leaf in the collar has ground more than two blocks over its own column's ground (`build/tmp/crowndepth.py`). **The next decision is the owner's:** bank those feet over the water (the seam meets, the pond and the river's margin go under the fill), or keep the water and the face - the ring cannot do both. **Not seen at a screen:** no client; the worlds are `run/Seam Old` and `run/Seam New`.

**The shoulder is laid through the river now: the bed is the column's ground, the water is ignored when the blocks go in, and any water the fill's top stays under keeps its place over the ground.** The owner asked for the cone to run through the river at the feet on 28 November and for the surface it takes to be counted. `join` reads the bed instead of skipping a water column (`waterline` walks from the top to the first of a fluid and ground, so a lily or a stand of seagrass is looked through rather than read as dry land), fills from the bed to the cone's cap, and leaves a column whose line is under its bed at full depth; nothing above the bed is cleared any more, which is the second half of the fix - the old clear took 502 columns of the Shire's own water on `Cone 1`'s ground, 188 of them with no ground laid in their place. `River 2`, fresh headless world: `13 cut, 20935 filled, 0 left for the water, 2720 left alone, 3931 of the river's surface taken (669 west, 138 north, 3124 east, 0 south)`, up in 1,123 ticks (56.2 s). `wall.py`: the step at the line is 0 to 2 blocks on 91 of 117 west columns and 95 of 140 north, 13-block-plus faces 8 and 25, longest runs 7 and 10 (`Cone 1`: 93/117, 91/140, 6, 29, 3, 11); east and south have no wall. `leafgrass.py`: 605 on a leaf or timber, 73 in the rim band (44 on `Cone 1`). `DRESS_VERSION` 16, `UNDRESSED` 4. **The cost is 3,931 columns of surface water, most of it the pond's near shore on the east** - the fill stands over the sheet for `wall - water level` columns out; capping one below the surface keeps every water block and shallows the same band. **Not seen at a screen:** no client; the world is `run/saves/River 2`.

**The shoulder is a cone now: one block down for every one out, so its run is the height it has to lose.** The owner's 28 November look found the drape counting tree tops on the village's line, a two-block lip under the top of the tall faces, and a one-block notch where the bank stopped short. All three were `join`'s own arithmetic: a fixed reach put the first column outside the wall a twelfth of the drop down and held a five-block edge out for twelve columns as a plate. `cap` is `clamp(top, wall - run, wall + run)` with `run` the horizontal distance to the nearest edge plus `CutCommands.wander` a quarter block, so a 25-block edge falls out over 25 blocks and a 5-block one over 5; the mountain's ring keeps its ease. The edge is read with `standing`, which walks down through leaves and wood to the ground, where the two heightmaps answered with a crown or a trunk; and a one-block step is only skipped now where the eight neighbours are level with it (`sloped`), so a step inside a bank is laid. `SHOULDER_REACH` is 32 and `DRESS_VERSION` 15. `Cone 1`, fresh headless world: `13 cut, 20953 filled, 0 left for the water, 2036 left alone`, up in 1,051 ticks (52.6 s) over 1,326 chunks - 0.6% more than the twelve-block shoulder. `wall.py`: the step at the line is 0 to 2 blocks on 93 of 117 sampled west columns and 91 of 140 north (18 and 2 in `Bare 1`); 13-block-plus faces are 6 west and 29 north, longest runs 3 and 11 columns. `leafgrass.py`: 590 on a leaf or timber, 44 in the rim band. **What is left is the shore rule and geometry:** `867,-2712` has the country at 82 and the river three blocks out, so the fill to the village's 98 is refused and the run is three columns. **Not seen at a screen:** no client; the world is in `run/saves/Cone 1`. **The water is priced, not built:** a cone laid through water touches 1,594 water columns with 21,378 blocks - 352 keep water over the fill, 1,242 come out of it; capping one below the surface keeps every water block and shallows the edge instead. The river foot stays the art's own bank for now.

**The village's downhill edge is a shoulder now, and the wall is a slope.** The owner's fresh world on 27 November showed the other half of the seam: the village's own hill comes down to the footprint's line at 89 to 98 and the land outside it is at 78 to 86, so the join was a face of dirt and stone one column wide - 66 columns along the west edge, 138 along the north, nine to eleven blocks high at the line. Nothing inside the footprint can mend that and nothing may be laid outside it under the old rule, so the rule is the old one at a shorter reach: a village with its ring off runs the ring's own join at `SHOULDER_REACH` 12 instead of sixty, `Dressing.Job` reads its reach as "the ring's sixty or a shoulder's twelve", the ring's mountain is planted only when the reach is the ring's (the owner's rejection stands), and the join measures the edge as the ground the village actually stands at - the clear's own bank included, without leaves. `Shoulder 2`: `1,184 chunks of ground` (1,050 before), `16,122 filled up, 0 cut down, 3,028 left alone, 0 of the build carried under the mountain`, the village up in 1,045 ticks (52.3 s). Measured back with `build/tmp/wall.py`, the west edge's 13-block-plus faces fell from 23 of 59 sampled columns to 2, its longest unbroken wall from 66 columns to 2; the north's from 56 of 93 to 15 of 70. **What is left is geometry, not a miss:** where the art's own hill stands within two blocks of the river - `867,-2708`, 98 in `Bare 1` too - the shore rule refuses a fill that would stand twelve over the water, so the bank keeps its face there. `leafgrass.py` reads 576 grass blocks on a leaf or on timber, 48 in the rim band against 1,830 in `Drape Test - 1`, and the rest is the art's own. `UNDRESSED` is 3 so an older world re-raises. **Not seen at a screen:** no client was run; the world is copied to `run/saves/Shoulder 2` to walk. The terraced skirt and the revetment are still unordered.

**The dressing's grass no longer stands on trees.** The owner's fresh world on 27 November, `Drape Test - 1`, read well where the ground is close - the join smooth, the dithering right - and wrong on the trees: plates of grass sitting on the crowns along the village's edge. The save answered it in one probe (`build/tmp/leafgrass.py`): 2,409 grass blocks inside the footprint stand directly on a leaf or a length of timber, 1,830 of them within the clear's own seventeen-block rim band, none in the 226-block strip of country west of the box that no pass touched. The cause is the bank's cap: `rim` measures the country with `MOTION_BLOCKING_NO_LEAVES`, so where the country stands in a tree the height the bank keeps falls inside it, the sweep takes everything above that height and leaves the leaf under it, and the grass went on the leaf - `grass_block` 85, four `hardened_leaves_lebethron` at 86 to 89, `grass_block` 90 at 866, -2519. The cap is walked down through the tree to the ground and the crown inside the bank is filled with dirt now; a crown over air or water is left alone. The two inside passes got the same rule: `skirt` leaves a column with anything standing on its ground alone - inside the village the trees are the village's own - and `dressInside` refuses to lay its grass top on tree material. **Checked:** `compileJava` exit 0, `git diff --check` clean, no lone LF. **Not seen in a world:** no world has been raised with the fix. **The next question is the tall faces:** with the skirt capped at `SKIRT_RISE` six, the village's west face (nine blocks over the country) and north face (nineteen) are still left raw, and the options for them are set out below in the rim paragraph and in `docs/dressing-state.md`.

**The Shire's rim is graded, and the measurement says where the seam actually is.** The village's own edge is dressed inside its footprint now, with the ring still off: the clear keeps a bank of the country at the cut's box line where the country stands over the build (`RIM_FEATHER` 14, wandered 0..3, capped 12, grass on top), and the drape grades the country up to the foot of the build's own ground over four to seven blocks (`SKIRT_REACH` 4 plus the wander, edges of three to six blocks, the country's own skin over its own dirt). The inside pass now runs with no ring: `Standing.step` no longer stops before `dressStep`, the job's reach is 0 so its chunk ring is the footprint alone, and the mountain's burial of the build's outer columns is the ring's alone - it was firing on 518 columns with no mountain round it. `DRESS_VERSION` 14, `UNDRESSED` 2. `Seam 2`: `8885 columns of its own edge kept a bank of the country`, every drape count 0 - including `0 of the build's own edge banked up` - and the south rim 88..83 over eleven columns against a flat 83 in `DoOver - 1`, west 92 against 91, north and east unchanged. **The zero is the useful number:** the Shire's cut is fully grounded, so no country survives inside its footprint to grade, and the west and north faces (nine and nineteen blocks) are the village's own hill. On 27 November those options were put again and ranked: a **terraced skirt** first - raise `SKIRT_RISE` and lay the bank in four-block steps over 8..12 columns, keeping the contour and the wander - then a **revetment and lane of the country's own stone** for the nineteen-block north face, then cutting the build's own hill back, then a tree belt, and the short outward shoulder last, because an underground site can never give outward ground. The long version, with what each costs, is `docs/dressing-state.md`. **Not seen in a client:** no client was opened on `Seam 1` or `Seam 2`. The dressing's whole state, the six options as they were put, and how each is checked are in `docs/dressing-state.md`.

**The drape's fill now runs down into water as a shore, because the walls the owner photographed were the drape's own plinth.** The pass in `run/logs/2026-11-25-2.log.gz` reads `0 columns cut down, 37063 filled up, 2656 left for the water, 6703 left alone, 0 cleared of a tree standing on nothing, 9663 inside the walls cut down to the cut` and then `the village stands at 866, 70, -2917 in 726 ticks` - it ran to the end, so nothing was left half-done and the note in `tolkienmobs/cuts/hobbiton/_stands.txt` is this site. **What the squares and the cliffs actually are:** the drawing at the cliff the owner stood at (1423, 79, -2723) reads 78 to 81 across the bank with the river bed at 67 under water at 78, and the world there stands at 96 to 100 - so the twenty-block wall beside the river is fill, not country. The two square patches are the same thing at the ring's north edge: 57 by 32 columns of fill capped with grass at 86 to 88 standing over the drawing's pond at 79 (the coordinates the owner sent, 1333..1389 by -2449..-2418, are that band, which is the drape's own 32-block reach). The holes are the 6,703 columns left alone and the 2,656 water columns, not a drape that stopped. Nothing was cut anywhere, which is why no cliff had been smoothed: the ring had only ever built up. **What changed:** `Job` reads the water across the whole ring before it dresses a column, a two-sweep distance in `mapWater`, and a fill is capped at `water level + distance - 1`; a column whose own ground is already over that line is left, so the rule can lower a fill and never cut country beside water. `DRESS_VERSION` is 3. **What to look at when it re-dresses:** the pond's north bank and the river's east edge (1420, -2722) for a slope instead of a face, the leg at 848..865, -2762..-2738 (a channel at 78 to 79 with fill at 89 to 95 either side) for the same, and the 32-block band north of the footprint at -2449..-2418. **The leg's fate is the owner's call and still open:** if the banks read as shores the leg stays, and if not the plan is to shift the build west and plug it - though a shift alone does not cover water, because `inside()` skips every fluid block. **Not seen in a world:** the change is compiled only; no world has been raised or re-dressed with it, and the extra stage has not been timed.

**The ring's fill is ground now, and the walls that are left are the village's own hill.** The owner's fresh world (`run/saves/Hobbiton Drape`) re-dressed with the shore rule in it - `the water is mapped over the ring - 29378 columns of it`, `47 columns cut down, 24417 filled up, 2656 left for the water, 13035 left alone, 0 cleared of a tree standing on nothing, 0 inside the walls cut down to the cut` - and his screenshots show the holes gone and the banks softened, with two things still grey and square. **Both were the fill's own body and shape.** Read from the save: country `83-85 dirt, 86 grass_block`, then `87-96 stone` and the old grass cap at 97, so a fill was eleven blocks of bare rock under a green top; and the shoulder held 15 to 16 blocks of fill level for twelve blocks out before dropping one in two, because the join eased - a flat plate at the village's height with a cliff at its outer edge, which is the "little bit of raised terrain" he photographed and the squares before it. `dressColumn` now keeps `SOIL_BLOCKS` three of dirt under a soil cap with stone below, and the join is the plain share of the reach: one block down for every one or two out, no plate. `DRESS_VERSION` is 4. **What the ring cannot do:** the sheer walls left are the cut's own hill - at 876, -2813 it is `70-91 stone, 92-95 dirt, 96 grass_block` on the drawn bed's sea pickle at 69, and the ring meets it at 103 on the south edge - so smoothing them means cutting the build (the inside pass did not: `0 inside the walls cut down to the cut`) or moving the village, and a plug is the only thing that removes the leg's water because the drape leaves every fluid column alone. The ponds inside the footprint (water 79 on a bed of 70 at 866..884, -2599) are the build's own and a blanket plug would fill those too. **What to look at:** the apron south and east of the village (1440, -2935 for the shoulder, 1430, -2917 for the join at the hill), the pond at 875, -2600, and the leg at 866..884, -2813. **Not seen in a world:** compiled only - nothing re-dressed, no client.

## Pick up here - 28 November 2026

- **The road table is the owner's three walked lines and nothing else.** As of 28 November 2026, `Roads.NETWORK` holds `planned_597_-2787_868_-2518` (ends now written 868, -2518 to 597, -2787, noted `/** Hobbiton -> Bucklebury */`), `planned_1166_-3126_868_-2518` (1203, -3131 to 868, -2518) and `planned_1271_-3108_1166_-3126` (1271, -3131 to 1203, -3131, naming `bucklebury`, so its own run holds the stone span at z -3131). `planned_1284_-3128_1166_-3126` stays out at his word, with the reason in the comment block under the table. The ids no longer describe their ends; they are kept because `Bucklebury - Redux`'s `road_plans` store is keyed by them and a restored section replaces the named one.
- **What is open, all his call:** whether the 597 line's ends were meant to be reversed (one line either way, and the order only decides which end a fresh plan numbers its sections from); whether the 1284 road is out for good or wants the `bucklebury` word and a line back; and whether the 1166 arm's own crossing at z -2786 is the country's water, which is why no bridge is named on it.
- **Before trusting any of it, raise a fresh world.** No world has ever planned a line from this table: the save that walked them (`Bucklebury - Redux`) restores its own plans under the same ids, so nothing of its ground moves, and nothing in the mod lifts a road. What to look at, in order: the stone span standing from the `bucklebury` word alone on the 1271 line; the foot of that span at 1203, -3131, whether the 1166 line starts on dry ground; the junction at 868, -2518, three roads meeting rather than one turned corner; and the 597 road planned the other way round from the 297 stations he walked, whose section ids a fresh plan will not match because that road has no entry in any plan store.
- **Do not touch:** `run/saves/*` (his worlds, read only - the stores there are keys to what he walked, not inputs) and the untracked `logs/` (never staged). `build/tmp/*.py` and `*.bin` are the gitignored probes these numbers came from; `build/tmp/record_handoff.py` is the script that wrote the 28 November entries.
- **The last verified state:** `compileJava` exit 0, `git -c core.whitespace=cr-at-eol diff --check` clean, no lone LF, CRLF everywhere. Local `main` is 21 commits ahead of `origin/main` and **nothing has been pushed** - that is deliberate.

## Pick up here - 26 November 2026

- **The Shire is re-based and the village has moved.** `ArdaMap.HOBBITON_X/Y/Z` are 866, 70, -2917 - footprint 866..1417 by -2917..-2449, the pond's north and east banks - with the village's water on 79 and its grass on 86, and `Hobbiton.autospawn` raises the cut there. `Pins.SOURCE` carries the gate at 1103, 81, -2529 and the hall at 1037, 84, -2479, and the portal arrives at `hobbitonGate()`, 1141, 86, -2683. Committed `52275f10`.
- **No road is planned anywhere.** `Roads.NETWORK`, `Roads.BUILDS` and `Roads.TOWNS` are empty, `NETWORK_OPEN` is gone, `ArdaMap.CHANNELS` is empty and `RoadPaint.LINES` was already empty. The fourteen surveyed roads and the valley's three are written down in the changelog of 25-26 November, not in the code. Committed `b6ce6d3b`.
- **The drape now runs its fill down into water as a shore.** The walls in the second set of photographs were the drape's own fill, twenty blocks of it beside the river; the water is read across the ring before it is dressed and no fill stands more than one block over its distance to it. `DRESS_VERSION` is 3, so a world that holds the village re-dresses on the next start. The paragraph above has the numbers and what to look at.
- **The ring's fill is dirt-banded ground on a straight slope now, `DRESS_VERSION` 4.** The grey plates and the shelf at the hill's foot were the fill's stone body and its eased join; the walls left are the village's own hill, which only a cut of the build or a move can smooth. The paragraph above has the columns and what to look at.
- **Every path that reads the network was walked against the empty table and none of them breaks** - the paragraph below has it path by path. No code changed for that, so a session finding this should not go looking for a bug: nothing waits, nothing throws, and no site is recorded as roaded when it is not.
- **The owner is generating the world.** What to look at first, in order: the cut raised at the pond, and the drape's edge where it meets the drawn water (13.1% of the footprint is drawn water, which the village replaces); the village's banks and ring; then the ground east from the new gate toward the Brandywine, whose only crossing is at 1230, -3490.
- **If the pond site reads wrong, the fallback is already measured.** The only wholly dry 551x468 box near it is corner 880, -2592 - 0.00% water, ground median 85, eleven blocks of relief, 325 south of the point the owner marked. Taking it moves the corner and the floor together, and both pins follow by the same offsets.
- **Roads go back one line at a time.** A `new Named(id, kind, town, at(x0, z0), at(x1, z1))` in `Roads.NETWORK` is a whole road - `RoadPlan` works out the way, the bends, the water and the span from the two ends - and `/tmroad plan` / `/tmroad build` do the same at a hand for a leg that is not in the code yet. A road out of a city also wants its id in `BUILDS`; a road that ends on a town wants a `Gate` in `TOWNS`; both tables are empty with the network. `BRIDGES` still holds Bucklebury's pair (a block on the water at 438, -49) and the Last Bridge with no block on its water, because a bridge is found by the water and not by a road. A leg can also name one after its kind (`/tmroad build 480 -6 main bucklebury`), which stands that pair wherever the road crosses.
- **Do not commit:** `tools/sampleprobe/.../SampleProbe.java` (modified, waiting from before) and `logs/` (untracked). `build/tmp/*.bin` and the `*_places.py` there are the probes these numbers come from - uncommitted and regenerable with `./gradlew -I tools/sampleprobe.gradle ardaSample -PprobeArgs="map x0 z0 x1 z1 step out.bin" -x createMinecraftArtifacts -q`.

**The road network is cleared: `Roads.NETWORK` is empty and every road goes back in a line at a time.** Fourteen pinned ends stood there - Gundabad's road, the old forest road, the four high-pass legs, Rivendell's three, Elladan's leg, the shoulder leg, and the owner's three Bree-to-Shire stretches - and none of them survives the re-base: the Shire's village has moved 2,400 blocks south-east to the pond and Bree and Rivendell are being re-scouted, so a road whose end moves is a different road with a different id. `Roads.BUILDS` and `Roads.TOWNS` are emptied with it (they are keyed by road id), `NETWORK_OPEN` is gone so a road added back plans without a switch to find, and `network()` plans whatever the table holds. Nothing else about roads changed: `RoadPlan`, the `/tmroad` pass, `RoadPaint`'s generated lines (empty already), `RoadCorridor` and `SignPosts` are as they were, and a save's own plan store (`RoadPlans`) still restores the roads that save planned - `/tmroad forget` on the line drops the plan and leaves the blocks. **The order to rebuild them in:** the owner's own walks first, since a walked leg is a surveyed one - Bree to the new village gate, then the village's road on to Michel Delving and Bucklebury once those exist - and the vale's three when Rivendell's site is settled. **Not seen in a world:** compiled only; no world made, loaded or walked, and no road lifted.

**Nothing in the code assumes a road exists: the empty table was walked against every path that reads it, and no code changed for it.** `Roads.forGround` answers null and all three callers take it: `Dressing.start` makes the job's `roadDown` true the moment there is no route (`route == null || RoadCommands.down`), so the dressing finishes rather than waiting; `Dressing.Job.apply` sets its own `road` flag and logs "no road is walked for this build, so the ground is all it gets"; `Sites.road` returns, leaving the site's road flag clear on purpose so the day a route is walked the world lays it. `Roads.waits` and `Roads.hold` answer false and null, because `BUILDS` and `TOWNS` are empty and `gatesOf` returns nothing - no build waits for a road. `RoadCorridor.start` (chunk load) and `look` (once a second) loop over `Roads.ROUTES` and begin no pass and no span. `Roads.nearest` null is tested at both of its `/tmroad` call sites, which say "No build has a road walked for it yet" and "No road has been planned or walked here" and return 0; `/tmroad plan` and `/tmroad build` still plan and lay a leg named at a hand. `SignPosts.lines` returns nothing and `placeAll` stops on the empty list, so `signposts place` reports "0 planted on 0 laid roads here"; `RoadCommands.onServerStarted` logs "Roads: 0 sections in hand, 0 read back from the save", the line that exists to tell a world that lays no road from one whose roads are missing. `Roads.water` and `Roads.bridge` are only ever asked of a span that already exists, and the client `RoadHud` is the page needle, not a road. **One thing was checked closely rather than changed:** a city dressed with no route still writes `road=1` into its `_dressed.txt`, and that bit decides nothing - `Dressing.start` recomputes `roadDown` from the route's own note each time it looks, so a route added later (a rebuilt table, hence a restart) reopens the job, and a route laid by hand in a session is begun by the command itself. `docs/arda-roads.md` needed no change for it either. **Not seen in a world: read from the code, with nothing generated, loaded or walked, and `compileJava` was not rerun because no file changed.**

**Hobbiton raises itself at the pond: corner 866, 70, -2917, water on 79, grass on 86, and no branch.** `ArdaMap.HOBBITON_X/Y/Z` moved on 26 November 2026 and `Hobbiton.autospawn` lays the cut where `hobbitonPlan()` answers, so those three numbers are the move - a fresh world raises the village on the pond's north and east banks at start or on the approach, and a world that still holds the old village at -700, -512 keeps it and raises this one too, because `stands` keys its note on the corner. The footprint 866..1417 by -2917..-2449 is 13.1% drawn water (8,461 of 64,350 sampled columns) with dry ground 79, 82 and 87 at the tenth centile, median and ninetieth; the only wholly dry box of that size nearby is 325 blocks south at 880, -2592, and it is not the pond. The floor is 70 so the cut's water (79) is the drawn water's level at the footprint's edge (77..79 inside, 78..79 just outside the east edge) and its grass is 86, four over the country's median; a floor on the median would put the village's water three under the water outside its walls, which is the fault the old site was lowered seven for. The 770-block branch west, its grade of 90 and its reach of 64 are deleted with it and `CHANNELS` is empty: nothing is held down or graded at the pond. The pins moved by the cut's own offsets - `hobbiton` gate 1103, 81, -2529 (corner +237, +11, +388) and the hall 1037, 84, -2479 (+171, +14, +438) - and the portal's `hobbitonGate()` arrival follows on its own at 1141, 86, -2683. **What to look at first:** the cut raised at the pond, the drape's edge where it meets the drawn water inside the footprint, and the pond's banks outside it. **Not seen in a world:** compiled only - no cut placed, nothing generated, loaded or walked, and the two pins are carried over from the old village's offsets rather than read off a stand in the new one.

**The Shire's three towns are pinned: Hobbiton 866, 82, -2917, Bucklebury 1380, 91, -3432, Michel Delving -40, 104, -2740.** The owner fixed the three sites on 26 November 2026, reading them off the re-based drawing, and `Pins.SOURCE` carries them so they cannot be lost while the builds are worked out. **Hobbiton** is the west bank of the pond he marked - ground 81, dry, the hill behind it to the north-west and the Water to the south-west - and its pin moves off -463, 44, -124, the east gate of the village whose cut still stands at -700, -512, because the Shire's ground moved under the village when the drawing was re-based; the name moves first and the village's own corner (`HOBBITON_X`/`Z`) follows when the plan is re-sited, and a world that already holds the old village keeps its own saved pin. **Bucklebury** is the first ground east of the only crossing: 150 east and 60 south of the Brandywine bridge at 1230, -3490, ground 90, dry from the bridge's east foot and dry the whole 1,076 blocks on to Bree - the 36-block channel under the span is the only water on the Hobbiton to Bree route, which is the map's own order kept (Hobbiton west, one crossing, Bucklebury east, Bree furthest east). The reference sheet's label at pixel 795, 740 is this place - 1,476, -3,031 in blocks - and not Hobbiton, which the sheet does not label at all; the table in `build/tmp/canon_places.py` is corrected with it. **Michel Delving** is the flat shelf 906 blocks due west of Hobbiton, ground 103: four blocks of relief across a hundred, eight across two hundred, the land climbing away west and north with a shallow vale to the south-east, and a dry line from Hobbiton that never steps more than one block in a column, so the road west would grade without a cut. Its old neighbour further east, around 420, -2520, is the worse ground of the two - a stream cuts a gully 36 columns wide and the ground dips to 69 between Hobbiton and there. Neither new town has a cut, a template or a catalogue entry, so no key places anything yet: they are the ground written down for later: neither is in `Places.CATALOGUE`, so `/tmpin place` refuses them, and `/tmtp` finds them as a set point until a build or a catalogue entry gives them a town. **No worldgen was touched** - the drawing, its masks and every build's own corner are where they were. **Not seen in a world:** compiled only, no world was made, loaded or walked, and the three columns are `ardaSample`'s heights off the drawing rather than a stand taken in game.

**The frame question is settled: the drawing was made on the committed frame, and 1:1 would move the sea over the Shire.** The owner's map was hand-made at one pixel per block over a 24576-pixel square, which is three blocks per 8192-pixel and not the committed 3.954 and 4.018, so both placements were put against his own drawing. The three inland seas land 13, 65 and 104 blocks from their drawn rectangles at the committed frame and 661 to 4,132 blocks out at 1:1, where no single origin fits them; the art's coast is 950 to 2,810 blocks east of the drawn coast at the committed frame and 3,300 to 4,000 east at 1:1, inside the Shire's own columns from z -512 south and east of the world origin from z 800 south. The large rasters are exactly three times the committed ones (IoU 1.000 at a zero-pixel shift), so they add resolution and cannot move the frame; the height has no original, and `Reference/Final Height-large.png` is a nearest-neighbour enlargement. `docs/arda-masks.md` carries the measurements and the cost of a rebuild. Nothing was changed: no code, no asset and no chunk - **not seen in a world**, because nothing was generated. What remains open is what the last paragraph of the sea's entry says: the water is where the art paints it, 950 to 2,810 blocks east of the drawn cells, and making it match the cells is a re-cut of the art (or of the drawing), not a frame change.

**The sea shoals into its coasts, and the shallows are the shallow sea.** The owner's fresh world at -948, 97, 418
(grass at 25 at his feet, `minecraft:deep_ocean` on the water eight blocks west) asked whether the map reads its
distances right and why the coast is a hard edge, and the answer is that the coast sits where the drawing puts it
while the bed is what made it read as a wall. The masks are read block for block through the committed
calibration: at z 418 the raster's zero runs from -1060 to -940 and `ardaSample` reads those columns
`TEMPERATE_SEA` at 0 to 3 - the reference's own bight, 930 blocks from the Shire's cell centre - so no scale or
offset moved and the Shire is untouched (55 at -700, -512; 65 at 0, 0). What was wrong is the bed: every drawn sea
stood on the sea country's own 0 to 3, twenty-two to twenty-five blocks under the water right up to the sand, and
every sea column was `minecraft:deep_ocean`. `ArdaMasks.coastDistance` measures a sea column's distance to the
drawing's nearest land and `ArdaMap.shelf` raises the bed toward it - two blocks of water at the coast, one more per
eight blocks of run, to twenty-one, inside 176 blocks - so the bight on z 418 is now two to eight deep and the
Brandywine's estuary shelves from four to sixteen where it was twenty-three to twenty-six; `ArdaMap.seaBiome` puts
water twelve deep or less in `minecraft:ocean` (`minecraft:frozen_ocean` in the north) and the biome list grew its
69th line by `runData`. Open sea past the reach and every land column are unchanged. **Not seen in a world:**
compiled and sampled, no chunk generated and no client - the old bed stays in the Shire's bay until that ground is
made again, and the shallows' colour is still to be looked at. **If the owner wants the water physically farther
from Hobbiton,** the next thing is not a worldgen rule but the masks' Eriador coast: the hand-drawn cells put it
about 1,560 blocks west of where the reference paints it, and moving it is a re-cut of `height.png` (and the
Rivers/Lakes masks with it), not a shelf.

**The tools read the ground the world stands at, raggedness and all.** `tools/arda_ground.py` is
`ArdaMap.groundHeight` in Python - the baked masks the game itself reads, its Catmull-Rom spline between
the height pixels, its bilinear cover of the mountain mask, the mask's climb of sixty-four and `ragged`'s
two folded octaves - and `mask_probe.py` and `arda_scout.py` both answer heights through it now. Two things
only a check against the game finds: Java's `getRGB` hands back grey pixels sRGB-encoded, so 202 in the
file reads 230 to the game and is worth six blocks of climb, and `ragged`'s hash wraps its 64-bit products,
which the port repeats with numpy's own wrap. Checked against `ardaSample`: the 81 Hithaeglir columns that
read a mean 12 low are 81 of 81 exact, the flank at 6518, -6461 at 266 and the summit at 303; a 56-column
grid across the Trollshaws is 54 exact, the two off by 12 at 5000, -3000 and 5000, -2800 where the game
grades the Bruinen's bank down and the tools do not. **Open: the bank grading, the vale under the city,
Bree's hill and the Gundabad pass are still not modelled**, and a drawn sea still answers the waterline
rather than its bed. **Not seen in a world: compared with the game's sampling task, not in a client.**

**`tools/arda_scout.py` reads the drawing at the game's own ends too.** Its relief reports were out at both ends - sea 63, crown 318, no mask lift - so a hill stood at 174 where the game says 138 and a summit at 258 where the game says 303. It is black 0 to white 318 plus the mask's own 64 now, in the heights it reports and in the shade it draws from them. Checked against `ardaSample`: 121/121 at 4608, -3072, 138/138 at 4352, -3840, 307 against 303 at the summit, 117 against 115 at the ford. Across 81 columns of mountainside it read 12 blocks under the game until `ragged` was ported, which is done below. **Not seen in a world: compared with the game's sampling task, not in a client.**

**`tools/mask_probe.py` reads the drawing at the game's own ends again.** It still had the pre-re-base pair (sea 63, crown 318, every sample blended up from sixty-three), so its heights ran about fifty blocks high - 114 at 455, 192 where the game answers 64, 258 at the brightest summit where the game answers 303. It is black 0 to white 318 now, plus the mountain mask's share of 64, and a column under the waterline of 25 says so instead of being called sea. Checked against `ardaSample`: 64/64 at 400, 192; 73/73 at 400, 792; 58/58 at 400, 1392; 46 against 47 at -200, 192; 307 (243 + 64) against 303 at 6878, -6509 - the few blocks being `ragged`, which the probe models now (below). `docs/arda-masks.md`'s probe paragraph is corrected with it. `tools/arda_scout.py` carried the same pair, and is corrected with it. **Not seen in a world: compared with the game's sampling task, not in a client.**

**The Brandywine has its own name now, at the bake and in the world.** The river mask fuses the Lune and the Brandywine into one component - the Lune's arm to the Gulf at -776, 64 and the Baranduin's loop from Evendim through the Shire to the coast at -215, 1812, meeting near 400, -700 - so the component's middle named both `lune`, and every Brandywine column read `river_lune`. `tools/arda_river_names.py` now divides such a component by water distance from points along each river's own course: the Lune keeps 2,338 cells (x -1024..368 by z -792..528) and the Brandywine 10,647 (x -264..1864 by z -4840..1864) as id 5, answered by the new `TolkienBiomes.RIVER_BRANDYWINE` (0x2E6F72 water, temperature 0.5 so it is tagged temperate where the Lune is cold), with the biome in the source's overlays, the water-bed and sand rules, the lang, the dimension list and the two tags. **Already-generated ground does not change:** the name is read only while a chunk is generated, so `Generation Redux - 3` keeps `river_lune` over the whole Shire stretch, Sarn Ford and the 274 generated chunks of the new reach down to z 1,247 - the Lune's name and colour until those chunks are made again, and `river_brandywine` when they are. The 294 reach chunks south of z 1,248 take it on first generation. **Not seen in a world: compiled only**, and the one thing the files cannot settle is whether a new registry entry moves the numeric ids a saved chunk carries - the first load should show `tolkienmobs:shire` over the Shire and `tolkienmobs:river_lune` over its Brandywine water.

**The Brandywine is drawn to the sea now, and no world has that reach south of the Shire.** The reference river layer's line stopped at z 192, so the water at 455, 195 ends against a dry bank; the canon map carries the Baranduin on past Sarn Ford and south-west through Minhiriath to the coast north of the Greyflood's mouth. That reach is drawn on `ME_SimpleTopoTerrain_Rivers_albedo.png` from the old stroke's taper at 456, 160 through 415, 600 to a mouth at -215, 1812 - 1,780 blocks, opening from 50 to a 100-block estuary - and `rivers.png` gains 1,969 water cells at x -264..480 by z 144..1864 and loses none. Only those cells were written: the committed masks are stale against today's references (a fresh bake of the pre-extension reference differs from HEAD in 43,329 river cells and 2.87M height pixels), so a full `tools/arda_masks.py` run would drag unrelated ground along, and `lakes.png`, `mountains.png`, `height.png` and `bruinen.png` were put back. `river-names.png` was not rebaked either, because the extension lands in the component that already carries the Lune (its centre moves from 234 to 755 blocks from `lune`'s point, still inside `REACH`), so the new water answers 0 and the generic river biome while the old reach still reads `river_lune` - giving the Brandywine an id of its own is the open job. **To see it in `Generation Redux - 3`:** 274 of the 568 chunks the new water touches are already generated - the whole reach down to z 1,247, in `r.0.0`/`r.0.1`/`r.0.2` - and they keep their dry ground; the 294 south of z 1,248 are ungenerated and will draw the river on first visit. With the twelve-block banks and the twenty-four-block level read, 1,206 chunks are in scope, 622 of them already made. **Not seen in a world: drawn and baked only; no chunk has been generated from it.**
**The drawn sea is water again, and the Brandywine's mouth opens into it.** The owner's screenshot of the estuary at -213, 1801 showed the river ending on grass under a thirty-six block wall of country, and his logout position in `Generation Redux - 3` (-1474.35, 35.85, 3005.49, read from `players/data/380df991-...dat`) put the sea he meant 1,500 blocks away: that was the coarse country grid's sea, while the drawing's own sea is at the river's mouth. `ArdaMap.groundAt` had been building every raster-sea column from the half-kilometre grid cell it fell in, and `readDrawn` held a land country's ground at the waterline, so the bay Cardolan paints over stood dry at 60 to 73 (61 at -360, 1801 against 25 at -296, 1801). Such a column is now the sea's own country - its bed read from that country's height and relief, under 25, and no land clamp - so -360/-320/-304 at 1801 read 2/-1/-5 `TEMPERATE_SEA`, and the Shire is unchanged (65 at 0, 0; 55 at -700, -512; 84 at 1024, -256). `shore` now uses the height the column stands at rather than the pre-clamp one, which is why the coast had no sand, and `ArdaMasks.nearSea` counts the raster's zero within three pixels, so -296..-280 at z 1801 is a 24-32 block beach. The mouth's `MOUTHS` line in `tools/arda_masks.py` is carried two cells into the sea to (-280, 1864), because the channel's inset ate the stamped tip and left a dry four-block lip; 51 cells of `rivers.png` and the same of `river-names.png` (id 5) are re-stamped, and the sample now reads river to -254 with sea at -266 on z 1864. **To see it:** the mouth's water lay in x -304..-192 by z 1840..1880 (`r.-1.3`), and the coast strip in x -304..-192 by z 1792..1839; both are taken out of `Generation Redux - 3` now (24 + 24 chunks, backup `20261125-133825-before-brandywine-coast`, every remaining chunk read back unchanged), so they regenerate on the next visit. The bay west of x -304 is untouched: the save's own surface stands 42 at x -306, 57 at -320 and 55..72 from -336 to -352 (chunks -20..-22), so the grey face in the screenshot is that shelf, and a 17..47-block wall stands at the strip's new west edge until those chunks are made again. **Not seen in a world: compiled and sampled off the game, no chunk generated and the save not loaded.**

**Last touched:** 25 November 2026 - **The terrain re-base is signed off in a world.** A fresh world, made after fully quitting the client, came up with the rivers and the drape as they were, the Shire's party tree standing, and no plinth of the country left under a drawn crown in the fields; the owner's report is "perfection, issues cleared". Nothing under the terrain is waiting on a fix now, and what that world did not look at is said where it belongs: caves and the lava line under the new noise settings, Bree's join and Bree-hill, the camp pins, and the Shire's four edge columns with a drawn channel in them. A world raised before these fixes keeps its faults, because each runs when a build is raised or dressed and nothing repairs a world already raised. **Rivendell is off and the surveyed roads are paused while the site is re-scouted.** The city's massif is not laid (`ArdaMap.PLANTED = false`), the assembly that generated it at 5200, 75, -3370 is out of the table with its two generated files deleted, and both pins (`rivendell` and `rivendell.stone`) are gone, so no new world raises it there; `Roads.NETWORK_OPEN = false` keeps every surveyed leg out of the plan while the table itself is untouched. The cut stays in the jar - 584 pieces, 554 by 512, **244 bands from y 75 to a crown of 318** - and the new pin goes on the block the lowest band stands on, the city occupying that y to y + 243. A world that already holds the city keeps it; the old site's ground is the drawing again in any world made from here. The city's own passes are off with it: the staging plaza (`Plaza`, 5117, -3409) is drawn only while `ArdaMap.planted()` is true, `CityCommands.rouse` refuses a pin a world still holds, and the `rivendell.stone` stand is empty - so a saved world's old pin puts neither a disc, a cut nor a stone into the vale. Chunks already generated keep what the old massif made there. The vale also no longer reaches the water: `ArdaMap.vale` (which every drawn channel's level is read through) and the dale run - a 2,000-block follow of the Bruinen from the ford that held it at the city's floor 74 and graded 256 blocks of bank to it - are now off with the city, so no river is dropped into a canyon and no ground is terraced down in a circle around it.

**The road the owner walked from Bree to the Shire is the network's record now, and its Brandywine crossing is the Bucklebury bridge's.** He built the road himself on 25 November 2026 in `Generation Redux - 3`, which planned it as three stretches - `planned_1031_-34_480_-6` (Bree's hall front at 1031, -34 to 480, -6, at the town's bands, recorded laid with 587 stations of dirt path), `planned_480_-6_381_-5` (dry to 472, -49, the span from 456 to 420 on z -49 at deck 65, dry again to 381, -5) and `planned_381_-5_-149_-382` (bending at 133, 60, -182 and arriving on the village's east side) - so the whole leg runs 1031, -34 to -149, -382. `Roads.NETWORK` holds all three in the order he walked them, with the kinds he planned them at, and `Roads.TOWNS` names Bree's hall front under the first and the village gate under the last, so the hold is measured from those blocks again; the middle stretch meets no town. **Nothing is laid by the record yet:** `NETWORK_OPEN` is off, so his world keeps the road he built and a fresh world plans these three stretches only when the survey is reopened. **The crossing** is the section the store calls `_bridge_1`, and `Roads.BRIDGES` now names `Bucklebury` at 438, -49 - between banks 456 and 420 - with `bucklebury_end`/`bucklebury_middle` and `cobblestone_wall` as the support. The standard pair is what stands there today (oak planks at 65, water at 60 to 62), and naming the bridge does not lift it: the span is re-stood by `/tmroad build` with the caller at the crossing, which sweeps the five standard woods and stands the stone pair. The pair is 17 + 20 + 17 columns and this crossing is thirty-seven, so the plan lays both ends and one middle and seventeen of that middle's columns stand inside the far abutment - the deck row is the same either way, so it stands, but it is not the fit the Brandywine's fifty-four columns had. **Not seen in a world: compiled only, and the standing oak bridge has not been re-stood.**

**The Last Bridge's pieces are in the table, and the crossing is the one thing missing.** The owner drew and added the pair on 25 November 2026 - `last_end` and `last_middle` in `structure/bridges` - and the table now holds `Last Bridge` with them and with `wall_cobbled_dwarven_stone` as its support, because the piers are cobbled dwarven stone under a `wall_dwarven_stone_bricks` parapet rather than the stone bricks the older note guessed. The abutment is seventeen long and twelve high on its own bank, the span twenty, both nine columns across, and the deck sits on the same rows as Bucklebury's - the end's row 1 over the middles' row 2 - so `bridgePlan` stands it exactly as it stands that pair. **What is not named is the crossing:** the entry's block is null, `Roads.bridge` skips it, and every span still stands the standard pair until a block goes in on the water the owner's own road crosses. That is one block in one line. The table is read when a span first asks for it rather than at class load, since the support is a block this mod registers. The captures were cleaned with `tools/bridge_pieces.py` before they were shipped (1346 air cells out of the end, 610 out of the middle), because a listed air cell is placed and would clear the box the piece stands in. The reserved names the notes had used, `last_bridge_end`/`last_bridge_middle`, are not the files' names - a piece is named by its leaf name - so the table uses `last_end`/`last_middle`. **Not seen in a world: compiled only, and nothing has been stood from either piece.**

**The road between the Shire and Bree and the road between Bree and Rivendell are out of the mod.** At the owner's word on 25 November 2026 - he is laying that road himself as the next build - `Roads.NETWORK` no longer holds `planned_1032_-34_-150_-382` or `planned_4648_-3316_1031_-36`, and `Roads.TOWNS`, which named their two gates, is empty. The ends are recorded beside the table rather than left behind `NETWORK_OPEN`'s flag, so opening the survey again after Rivendell's site is re-scouted does not put either line back on the ground he is building over; a leg walked later is a new entry under its new pair. **Not seen in a world, and nothing to see:** the signed-off world's arda region holds no road on either line - the points probed read grass and drawn trees, and the Bree end of the line is not generated - and its `road_plans` store is empty. A world that has already laid either road keeps those blocks, since nothing in the mod lifts a road: `/tmroad forget` standing on the line drops its plan so it is not laid again, and the four reserved bridge pairs (`bucklebury_*`, `last_*`) stay in the jar for the owner's own road.

**The clear no longer leaves the country standing under a tree.** The newest world (`Generation - Redux 2`) has a plinth of the country under every drawn crown in the fields: at -260, -216 the cut draws rock to 41, dirt to 46, a mushroom block on 47 and one birch leaf at 70, and the world keeps all of that and then the country's stone 48..63, dirt 64..67, grass 68, short grass 69 and a birch crown - twenty-two blocks of hill from the drawn ground to the canopy. `CutCommands.standsOnOwnGround` kept the column because the tree's ground was at or under the cut's own top and a drawn tree's top is a canopy; it now also wants the block the tree stands on to be one the cut places at or under `Shape.foot`, the top of the cut's own ground without its trees. 837 columns in 72 clusters fail the new test and are cleared; 11,309 tree-top columns still pass. **Seen in a world on 25 November 2026:** a fresh world came up with the fields clear - no country plinth under a drawn crown - which is what the owner signed off. A world already raised keeps its plinths, because the clear is part of the raise.

**The first world that showed the plinths was raised by the classes from before the fix, which is why it showed them.** The client session was started at 15:29:36 on 24 November and stayed up through three world starts (15:30:12, 16:24:06, 16:30:57); `Dressing` was edited and compiled at 15:56:20 and committed at 15:57 as `b8ac882a`, and a class is loaded once per process - this process had already loaded the old `Dressing` when it dressed the Shire at 15:32. The world it left behind (`Generation - Redux`, saved 16:36) shows exactly the old behaviour and no more: at -545, -128 the `hobbiton_3_0_8` piece draws dirt to 46 with an oak trunk on 47..51 and the world holds the dirt and nothing over it, and the river at -714, -192 has its water cut and a bank laid over it. Both are what the commit was for. **Fully quit the client, then make a fresh world** is still the rule - the marker in an existing world says the village is dressed, so it will not be re-dressed however the code changes - and the restart that followed this paragraph is what put the fixes in front of a world.

**The ring's spring exception is gone.** The water guard exempted a spring, and the river beside the footprint's edge is read as exactly that: `dressColumn` clamps a ring column to the nearest wall column, the drawn river is that column's top, so `channel` is true and `watered` stands ten blocks over the village floor - past `OUTLET_LIFT`, so not the outflow - and the column was dressed as a spring, cut to the pool and capped with the ground under it. A column that is itself water is now skipped whatever `spring` says; the build's own pool is inside the walls and never cut as ring. **Seen in a world on 25 November 2026:** the drawn channel along the footprint's edge is left as the drawing has it, with the fields beside it dry.

**The party tree is the build's, and the inside cut no longer takes it for the country.** The newest save is plain about it: at -514, -100 the `hobbiton_3_0_8` piece draws dirt to 44 with an oak trunk on 45..48 and a leaf at 49, and the world holds the dirt at 44 and nothing over it, for the party tree and every other drawn tree in the footprint - sawn-off poles with the lanterns and cobwebs hanging where the crowns had been. The clear is not the fault (its shape is the cut's own blocks, a drawn tree is in it, and `standsOnOwnGround` leaves such a tree whole); the drape's inside cut is. It reads the outline the ring reads, and that outline leaves trees out on purpose so the ring does not stand a wall of stone beside every tree, so a party-tree column read as the grass at its foot and `dressInside` cut the crown as country standing five blocks over the village. `Dressing.Job` now keeps `whole`, the same outline taken with the trees in and filled by the same `holes` pass, and the inside cut asks that one. **Seen in a world on 25 November 2026:** the party tree is intact in a fresh world. A world that already lost its trees keeps them lost - nothing plants them back, and `DRESS_VERSION` is still 2 because re-raising the village would lay and clear the cut over whatever a hand has done since.

**The drape no longer cuts the river it crosses.** The river at the Shire's north-west carries a stone-walled trench through the water where the ring met it, three blocks deep: `Dressing.dressColumn` read a river column through a height that counts fluids, so the water's own surface was its `surface`, the ground search walked to the bed, and the column was cut and filled against the nearest wall's height like land. A column with water as its top, or in the block over its top, is now left exactly as it stands (the rule `Drape` keeps with `wet`), a spring the build holds up excepted. **Seen in a world on 25 November 2026:** the rivers are back to normal, the ring meeting the water instead of cutting a trench through it. A save that already holds the trench keeps it in its blocks.

**Arda has its own noise settings, and their sea level is the drawing's.** The water lying over the Shire was the vanilla aquifer's water table - the overworld's sixty-three - left in the noise's voids under ground that stands at forty to sixty-two; the reshape and the seal plug it after the fact, and they stay, but the table itself is the drawing's now. `TolkienDimensions.bootstrapNoise` registers `tolkienmobs:arda` from `NoiseGeneratorSettings.overworld(context, false, false)` - the vanilla factory, so the router, the noise, the stone and water, the surface rule, the spawn target and the aquifer/ore-vein/legacy switches are the overworld's - rebuilt with `ArdaMap.SEA_LEVEL` 25, and the level stem reads it (`"settings": "tolkienmobs:arda"`). Datagen writes it out (`worldgen/noise_settings/arda.json`, 111,529 bytes, `sea_level` 25); reading the overworld's record at run time is what this avoids - it cannot be read while the patch is being built, which the first attempt found by throwing out of `RegistrySetBuilder$RegistryStub.apply`. **Caves and lava:** a carved cave in the drawing's land is air now instead of water up to sixty-three, and carved water appears only below twenty-five, under the sea; lava is unchanged, its status still at y -54, so what a carver opens below -54 still fills with lava, and the drawn ground never reaches that low. **Seen in a world on 25 November 2026:** the fresh world runs on Arda's settings - the fields carry no sheet of water and water stands only where the drawing puts it. **Still unlooked at:** no cave and no lava pocket has been opened below the drawing's ground, where a carving is now air rather than the old water up to sixty-three. A save made before this keeps the overworld's settings in its `level.dat`, and the plugs are what keep that one dry.

**The water on the Shire's fields was the noise's aquifer, and it is rock now.** The newest save reads it plainly: in the box x -1200..200 by z -900..-200, 304,863 of 442,112 columns carry water where the drawing has land, and inside that box 81,724 columns had water as their top block and 36,012 more had it under their ground, with the water tops piled on 44 to 62 - 54,593 of them at exactly 62, one under the overworld's sea level. Arda borrows `minecraft:overworld`'s noise settings, so the aquifer fills every void under y 63, and `reshape` filled only air with stone under the drawn top: a column whose top was aquifer water kept it, because water is not air, and the surface rules cannot dress water - so the drawn ground arrived as a sheet terraced at its own contours, every field a shallow pond. The fill now writes stone over fluids as well as air, and the map lays its own water on top as before. `seal` also lays the drawn top back after the carvers, down to the first rock under it (up to `SEAL_DEPTH`, read through `topAt` so a road cut is not given a lid), because the carvers cut after the ground was drawn and the aquifer refills what they take out with the same sixty-three; and the plug under a channel's bed fills fluid as well as air, so a cave under a river cannot drain it. **Seen in a world on 25 November 2026:** the fields are dry. Chunks already in an older save keep their water. Caves under the drawn ground are still filled to sixty-three where a carver opened them; that is underground water rather than the visible sheet, and if it is wanted gone the water table itself has to be Arda's 25 rather than the overworld's.

**The Shire's village stands seven lower, and its water seven lower with it.** The cut was planted on the drawing's own median - 56 over a footprint that reads 36 to 71 - but the world walked from that drawing has its ground 47 to 51 round the village, so the cut stood seven over the country it was cut into, and the village's own water at 49 stood two over the ground at the edge of the cut, where nothing held it and it ran out over the fields. `HOBBITON_Y` 33 puts the grass line on 49 and the village's water on 42, five under the fields. The village's own marks went down by the same seven - the milestone 47, the crossing the portal arrives at 43, `hobbiton` 44 and `hall:hobbiton` 47 - because they are columns of the cut and not heights on the country, and the village's drape and its folk read the pin too, so they move with it. `Marks.VISITED`'s Shire point is left at 67: it is the drawing's ground at its own column, one over, and that column is the footprint's edge, where the country shows. The branch's fall is `HOBBITON_GRADE` 90, not 40 - leaving at 42 it reaches the drawn channel's own 25 at the fork, where forty put it nine under the river it joins. **Seen in a world on 25 November 2026:** the village stands on its country at the lower height and the fields beside the drawing's own channels are dry. Only the columns the drawing paints as channel carry water.

**The builds sit on the re-based drawing, and none of them had to be scouted to get there.** The drawing is the ground now, so `tools/sampleprobe` answers a site without a world: the Shire plants at 40 instead of 87 (site median 56 over 1,050 columns, so its grass line stands on 56), Bree at 71 instead of 117 (median 76 over 1,376, grass line 76), and their own marks came down with them - milestone 54, crossing 50, `hobbiton` 51, `hall:hobbiton` 54, `bree` and `hall:bree` 77 - while the village's carried branch follows `HOBBITON_Y` by itself. The Carrock's pin is 156 instead of 187, one course over the drawn channel whose water reads 154 and 155 across its box; the goblin door is 146 and the shelter camp's corner 143; Gundabad is unchanged (gate 187 against 186 to 193 along the facade, pass mouth 175 against 176). The campaign's camp pins were re-read too, since a pin above its ground is a keeper who never stands and a `/tmtp` that lands inside the country - Thorenhad 119, Barachen's fire 120, the ford 118, Elladan's camp 117, the ruin 121, Matuna's crag 122, the three crags 112/116/115, Gloin's camp 181 with its ends at 180. Rivendell's departure pins are untouched: the city and its plaza are off, so there is no plaza there to stand on. **Seen in a world on 25 November 2026:** the Shire raises at its re-based height and stands on its country - that is the world signed off above. **Still unlooked at:** no town, camp or rock has been walked at its re-based pin. Two sites are worth looking at first: Bree carries a 140-block knob inside its footprint that the drape will cut to the roofline, and four columns of the Shire's footprint have a drawn channel in them at its edge.

**The marks a jump uses were re-read too, and the numbers that stay put were measured rather than assumed.** `Marks` is what `/tmtp` puts a caller on and what a place's board measures to, so each was re-read as the drawn ground of its own column plus one: Shire 67, Thorenhad 117, Barachen 120, the ruin 121, the crags 115/117/116, Matuna 122, Gloin 180, goblins 145 (was 114, 158, 159, 160, 155/157/157, 161, 224, 196), and `TeleportCommands.LOCKED`'s Trollshaws point is 119, not 87. Left alone: Moria's floor 14 and roof 40, because the whole rectangle's ground now runs 108 to 225 with no column under 41, so the halls are inside stone either way and the numbers are a depth band, not a reading of the country; Gundabad's gate 187, keep 176, pass mouth 176 and door screen 190..199, which still match the drawing at 186..193 and 175; and the orc pieces at 185..189, which stand on the pass's own carved floor. **Open: the Witch-king's seat.** `Campaign.CASTLE_SEAT` (3850, 107, -7425) is 13 blocks over the drawn ground now, and it cannot be re-based from the drawing because it is a block inside a castle `Sites` seats by survey - its x and z are as instance-specific as its y. Either walk the new chair or hold the seat as an offset from the castle's corner, or the last act seats him in the air above it.

**The drawing is read with its black at y0, its white at y318 and its water at 25.** Both ends of the height raster were implicit - black at `SEA_LEVEL` and white at the city's crown - and `ArdaMasks.lift` blended the ground toward that crown by the mountain mask, so as the mask reached white the drawing's relief was multiplied out and every bright column came out at 318, one block under a 384-tall world's sky; that was the flat tops. `BLACK_Y` 0 / `WHITE_Y` 318 / `SEA_LEVEL` 25 are now what the map means (the setting it was proofed at in a terrain editor), and `ArdaMasks.raise` adds the mask (gain 64, the climb the drawing's own top of 254 needs to reach 318) instead of blending it. On the rasters the same formula now reads p50 126, p90 192, p99 271, max 318, and land within three blocks of 318 falls from 1.75% to 0.001%. The three drawn sea beds moved under the new waterline (`SEA_LEVEL - 27 / -25 / -23`) and Nurn's and Umbar's shore bands are `SEA_LEVEL + 5`. **Seen in a world on 25 November 2026:** the drawing reads through to its own crown - the flat tops at 318 are gone - with the water at 25. A world made before this keeps the old sea and the old flat tops in the chunks it already has. The rivers are the next step and are untouched: widths are still whatever the mask draws, and `riverDepth` still reads a raw raster value where a height was meant, which saturates at `RIVER_STEEP_MAX` - so every drawn river's valley climbs at sixteen blocks a cell today, whatever the country beside it stands at.

**The water's beds are mixed now, and they roll.** A sea's floor now carries two octaves of the map's noise (`seabed`, six blocks at ninety-six and twenty-seven, held under the waterline) instead of its country's five blocks of relief, so a bay is not one depth; a lake's bed adds four blocks of roll on the coverage's dome (`lakebed`). And `dressWater` lays the owner's palettes per column instead of leaving the surface rules to answer by biome - the bed 90/5/5/5/10/21/1/3 of 140 coarse dirt, stone, andesite, gravel, podzol, mossy cobble, dirt and cobble; the bank 30/4/15/3/1/1/1/1/1/1 of 58 coarse dirt, podzol, grass, gravel, stone, andesite, two dead corals, cobble and mossy cobble - drawn from a hash of the column's own coordinates, so the pattern has no chunk seams, with a second block under the top half the time. A sea's bed is dressed and its shore is not; a bank is a dry land column with water in one of four neighbours. The pass costs 324 height samples a chunk (an 18 by 18 ring, the extra column so shores do not step at chunk edges). `PLACED_RIVER_REEDS` stands the mod's reed at eight a chunk among the cane's twelve, on all ten water biomes. Compiled and generated; the Shire's own rivers were walked in the 25 November world, though no bed or bank was examined block by block.

**A drawn river is narrowed by the fall of the country and allowed to wander where it is flat.** The channel's inset is now the drawing's sixth plus up to ten blocks a side of gorge where the ground falls (`steepness`, read over eight blocks, full at 0.3 a block) and less up to nine of that sixth where it does not, both banks cut on their own from a 128-block noise - so the water's edge wanders inside the drawn channel instead of running parallel to it. Measured on the drawing over 120,000 channel cells: the fall reads p50 0.15, 32.5% of the channel takes the whole wander, 1.9% the whole gorge, about 4 blocks narrower through steep country and 7 wider across flat on a 40-block channel. `ArdaMap.riverDepth` also stopped reading the raw sixteen-bit raster value as a block height - that pinned `rise` to `RIVER_STEEP_MAX` sixteen on every channel, so every river valley climbed two blocks a block; read through the drawing's ends, the climb is three a cell for a river five blocks under its country and nine for one two hundred under. **Seen in a world on 25 November 2026:** the rivers read as valleys cut by their country rather than sixteen-block walls, which was the change to judge.

**A land country's ground is held at the waterline.** The reference paints its sea black and the soft edge of that black runs inland under cells the country grid calls land, so those columns read nought to six blocks and the reshape laid twenty-five blocks of sea over the Shire - water twenty over the ground with no channel drawn on it. `ArdaMap.readDrawn` holds every land country's column at `SEA_LEVEL` after the grading; sampled over x -1200..300, z -800..400 at 32 blocks, 79 of 1,786 columns flooded before and 10 now, all of them a drawn channel's own bed. **Seen in a world on 25 November 2026:** no sea lies over ground the drawing calls land, and water stands only in a drawn channel's own bed. (The world the flood was seen in answered y122 at Hobbiton where the older map answered y55.)

**A carried backpack no longer kills the tick at the top of the world.** `Progress Check 6` crashed at 17:40 on 23 November with `Index 24 out of bounds for length 24`: the player stood at 5785, 320, -3001 - the block above the overworld's last one, whose sections stop at 319 - carrying a magnet bag with drops on the ground. The magnet reads a carried bag through a copy of it that is not in the world (`BackpackBlockEntity.createHeld`), and that copy was put at `player.blockPosition()`; Neoforge writes an attachment read on a block entity down as a block change on its chunk, and that write indexes sections by y, so the copy asked for section 24 of a 24-section chunk. The copy now takes the player's x and z with its y clamped into the level's range (`getMinY()` to `getMaxY() - 1`), so the read lands in a section the chunk has. Nothing else about a held bag changed, and no block in the world is touched. Compiled only - the position has not been stood in again. The two 22 November crash reports are unrelated: 09:56 was a missing `Sites$Lines` class and 08:17 the watchdog after a sixty-second tick.

**The road out of the Shire now lays from the end the hand is at.** `Progress Check 6` on 23 November: the Shire leg's second dry stretch (`..._2`) began at the village gate at 16:11, searched to Hobbiton, stopped 40 blocks short with 31 stations held for the village's note - and never finished its grade or laid the arrival, before or after the village stood at 16:12:41. The hold had turned it to grade from the far bank of the Brandywine, about nine hundred blocks east of the player, and the tick only steps a pass while the chunk under its head is loaded. `alignDry` now grades from the end the pass was asked from and cuts the town's margin wherever it falls on that walk; `heldFirst` carries the direction in the note, `joint`/`join` take the grade's start height and put the arrival in front of the line, and a pass waiting at a town's edge is stepped on the arrival's ground. The Bree leg shows the other half: built by the hand at 16:28 and stopped 38 stations short, it never laid that arrival when Bree stood at 16:32:53 because the player had left for the Shire. The Shire leg was forgotten at 16:25 (`/tmroad forget`, three sections), so `Progress Check 6` only finds it again at a new start, and nothing lifts the ground the forgotten pass laid. The road still fills in as it is walked - standing at the gate lays what the loaded chunks cover and the rest follows the walk.

**Bucklebury's drawn bridge is held for Bucklebury.** The pair (`bucklebury_end`/`bucklebury_middle`, cobblestone-wall piers) is not stood on the Shire leg's crossing on the owner's call: the road from the Shire to Bree keeps the standard `bridge_end`/`bridge_middle`, and the drawn bridge waits in the jar for the Hobbiton to Bucklebury road. `Roads.BRIDGES` is empty again, so `pieces` falls back to the standard pair at every span; nothing in `Progress Check 6` was stood from either piece (its `_bridge_1` began and never reached the bridge stage), so no world holds a bridge that has to be lifted.

**The Shire leg now arrives on the village's east side.** The owner moved its Hobbiton end from the `/tmtp` point at -463, -124 to -150, -382 in `Progress Check 6` on 23 November, after the leg laid, so it is `planned_1032_-34_-150_-382` now and `Roads.TOWNS` measures the village hold from that east-edge block. `Pins.SOURCE`'s `hobbiton` point is unchanged - a pin is where the town's name stands, not where a road meets it, so `/tmtp` still puts a traveller at -463, 98, -124. A world that walked the old line keeps it under `..._1032_-34_-463_-124` as a different road, and the ground it laid stays; the re-ended leg has not been planned or laid yet.

**Open now.** Nothing has been laid since 23 November and every paragraph in this block is compiled only. `Progress Check 6` holds a Bree leg built by hand between 16:25:44 and 16:28:41 (103401 columns, stopped 38 stations short): its record reads `stage=GRADE`, `approach=4056` from 1031, -36 to 4648, -3316, `graded at=2288/57172`, no held, and its 16:46 relog said "24 sections in hand" while Bree stood at 16:32:53 with no arrival line. The Shire leg's `..._2` began at the village gate at 16:11:13 from -488, -120, reached SEARCH with 31 stations held and no GRADE, and was forgotten at 16:25:29 (`/tmroad forget`, "3 sections and 0 planned"), so the re-ended `planned_1032_-34_-150_-382` is not in that world's pass and the ground the old `..._1032_-34_-463_-124` line laid stays. The Last Bridge is still unnamed because the Bree leg crosses no drawn water ("Nothing on the way is water, so nothing is bridged", 11:39 on 22 November), and the Shire leg's `_bridge_1` (471, 90 to 418, 90, fifty-four columns of the Brandywine at deck 116) began and never reached the bridge stage, so no span has been stood from either pair there; `Roads.BRIDGES` now names the Bucklebury pair at the new road's crossing, as the top of this file says. A road end needs at least `EXIT_REACH` 16 blocks of dry ground between the pin and the water on each side - the span's own section reaches 16 back from each bank, 8 of that `RUN_IN` straight onto the bridge line, and the dry road up to it is only written when it is at least one `LANE` 16 long - and the water must lie inside the leg: water at an end is trimmed and nothing is bridged there. `BANK_SEARCH` 96 bounds the bank hunt, `MAX_SPAN` 96 bounds the water, and a dry lane within `BANK_MARGIN` 3 lanes (48 blocks) of water is priced as bank so the road steps inland. The Shire's own milestone was refused at 16:46 ("no milestone could be stood at -503, 101, -314; the ground there is Block{minecraft:gravel}") because the village raise left gravel there, and nothing was changed for it. The 17:40 crash is the backpack, fixed above; the two 22 November reports are unrelated - 09:56 a missing `Sites$Lines` class, 08:17 the watchdog after a sixty-second tick.

Before that, 22 November 2026 - the owner's fresh `Progress Check 2` showed **holes at Bree's join**: where the
ring smooths the town into the country there are bare blocks of ground with no canopy over them, looking for all the
world like trees the drape took out and never filled. The cause was found in the draw and fixed - read *22 November*
first. The same day's housekeeping, while that new world was starting: **the Arda crossing waits for the Shire** rather
than putting a doorway down in a footprint the village's own pass is about to clear; **a camp's keeper is stood in a
column a body can stand in** and only once the camp's blocks are there, instead of being left in the hill when the
marker pin is a few blocks under the floor; **the towns' milestones are asked for again on a clock** until the ground
takes them, the Shire's only once its note says the village is complete; and **every laid road is posted near both of
its ends**, so a player leaving a town meets a fingerpost before the road takes them out of sight of the walls. And
**Bree's mustering hall now has its ground**, marked in `Progress Check 3`: two blocks of ammolite set into the grass
at 1031 and 1032, 122, -32, the middle two blocks of the hall's 16-block front (the side the job board is on), written
into `Pins.SOURCE` as `hall:bree` and stood after the town's own pass rather than before it. **The drape is now one
pass with declarations** (`Drape`): an outline read from either a cut folder or a structure template, and a build's
ring written as one line - box, reach, deck, trees, fill, version - with a camp's sweep already moved onto it unchanged.
**The country standing inside the walls is taken off too**: the ring is only the ring, and inside the footprint the
ground was the build's alone - which is right for a cut that fills its columns to its own top and wrong for a cut that
carves a valley, whose floors are left under the hill above them. A column inside the walls whose country stands
`BANK_BLOCKS` (3) or more over the top of the cut in that column has the country cut off down to that top: the cut's
own top course stays and nothing below it is touched, so no wall, floor or roof can be cut, and shallow grooves are
left as grooves. Counted with the rest - the log and `/tmcity drape` now end `N inside the walls cut down to the cut`.
Measured against the cut's own pieces, Rivendell's inner columns already stand within a block or two of the cut's top
at the edges sampled, so this changes little there: the raw face at the city's rim is the city's own terraced edge.

**A column with no ground under it is cleared, not walked past**: the city drape's ground search stops forty blocks
under a column's top, and a column that found nothing in that depth was left exactly as it stood - right for a cave,
wrong for a build's own carve. Rivendell's cut took the hill out from under its oaks and their crowns hung ninety-four
blocks over the city floor, which is the shelf and the raw face in that screenshot. The tree in such a column now
comes off (nothing is filled and nothing is joined: rock in the air is rock over a hole), and the pass counts both
what it leaves alone and what it clears that way, so the log and `/tmcity drape` say it without anybody reading
blocks: `18902 cut, 35078 filled, 320 water, N left alone, M cleared of a tree standing on nothing`.

**Bree's road to the Shire is in the network**: the leg the owner walked in `Progress Check 3` (five wide, from
Bree's hall front at 1032, -34) is a `Named` entry now, read back out of that world's own `road_plans.dat`, where it
was saved with its bends and its plan, and `roads.dat`, where it is recorded laid. Its first walk ended at -150, 114
- the village's east edge line but a hundred and fifty blocks south of the footprint, out in open wood - so the leg
is re-ended at the Shire's gate, -463, -124. An id is a road's two ends, so that renamed the road to
`..._1032_-34_-463_-124`; in `Progress Check 3` the old id is still planned and finished, and is a different road to
the pass until `/tmroad forget` is run on it (its northern bulge at 242, 227 is three hundred blocks from anything
the new line uses). Named roads are begun by the ground that crosses them, so the re-ended leg needs no command - it
lays as its chunks load - and the gravel the first attempt laid stays standing, because nothing lifts a laid road.

**Rivendell's road to Bree is in the network too**: marked by the owner in `Progress Check 4` on 22 November, five
wide, from the vale's road junction at 4648, -3316 - the block beside the join the three vale roads make at 4647,
-3315 - to Bree's own hall front at 1031, -36. The pin was first given with the whole far end wrong, the town's x
negated and the hall's height of 123 taken for its z (`..._4648_-3316_-1031_123`), which sent it two thousand
blocks out into Eriador; both numbers are corrected, and since an id is a road's two ends the corrected leg is
`..._4648_-3316_1031_-36` - a different road to the pass, not the old one moved. `Progress Check 4` has already laid
the last stretch of the first line (-803, 143 to -1031, 123) and holds the rest at `SEARCH`: `/tmroad forget` there
drops its plan and progress so it is not re-laid beside the corrected road, and the ground it laid stays, because
nothing in the mod lifts a road. The named leg needs no command - a named road is begun by the ground that crosses
it - and it has not been walked since the correction.

Before that, 21 November - the owner walked a fresh world, `Work Verification`, and signed off the Shire,
the road network and the Carrock, then started it again with the passage clear and found the hold's door open at the
end of it. The mustering hall is turned half round (its board faced away from the path), the
Shire's banner is drawn round the portal crossing so it is seen on stepping through, and the keep is moved twelve east
so its own doorway stands in the gate's chamber instead of ending at a wall; a road now also begins from the block a
player is set down on, because Gundabad's own mark is sixty-four blocks from its road's end. **The roads now post
themselves** - a fingerpost every thousand blocks and one at each junction, **signed off in a world on 21 November** -
and a leg too steep to climb is planned as the switchbacks it needs. Read *21 November* below.

**22 November - the holes at Bree's join.** The drape read every ring column's top from
`MOTION_BLOCKING_NO_LEAVES`, which answers with the highest block that is not a leaf; under a bough reaching out over
air that is the bough, one block over nothing. Read there, a column had its crown cleared - the leaves over the bough
stand above it - then found air, was taken for a column with nothing solid under it, and was returned from untouched:
the canopy gone and the ground left at the country's level, one per crown along the join. Measured by dressing a copy
of `Progress Check 2` headless with counters in the pass: **32,799 of the ring's 44,090 columns ended in that return**,
and the columns sampled at the south join read `surface 128 top 126 skin Air` - air two blocks under a crown. The
columns are now read from their blocks, down through air, leaves and wood to the first ground (`Dressing.ground`, up to
`COLUMN_DEPTH` 40), and `Dressing.tree` knows this mod's own `leaves_*`, `log_*` and `wood_*` names as well as
vanilla's, since its logs and wood are in no tag. `DRESS_VERSION` stays 1: `/bree drape` dresses an existing ring
again. **The fix is compiled and the cause is measured; the re-dressed ring has not been walked in game.**
**Before that, 20 November** - the Shire is raised on every world's start now (`raiseShireOnStart` defaults
`true`), because the arrival portal opens on the village's own crossing, -470, 97, -123, and the clearing pass took
the doorway with it; a dedicated server's `pause-when-empty-seconds` is lifted for the length of that pass, measured
rather than assumed: a fresh level with nobody online stood the village in **1053 ticks (52.7 s)** and had its pause
back afterwards. Before that, 19 November - a road that met one channel twice is walked again with its crossing held
straight, planned against the drawing with `tools/roadprobe`; a road no longer begins under a build that is still
going up (the valley's road waited for the city and left a gap in Road Test 7); the twelve builds the owner has
visited are marked at the block a traveller should arrive at, which `/tmtp`, the page's needle and the sign boards all
read; and a leg that runs beside a river now steps the line inland instead of refusing the road. Before that,
18 November - every walked road is erased and a road is now planned from its two ends by `RoadPlan`, kept in the save
and laid from that plan; **one road has been laid in a world and it was laid under a river**, the plan now reads its
line a block at a time to find the water, and that fix has since been run in a world and signed off (see *21 November*). Before that, 17 November - the
mustering halls are pinned per town and raise themselves, the marks the world draws are behind one client switch
that ships on, and the Shire's south cliff is dressed by a new bank rule (seen on 21 November); the Carrock is cut,
trimmed of its base plate, pinned at 8307, 187, -4165 and stood there by the world on the first start. **Signed off in
game that day:** Hobbiton's hall (and its pin, now in `Pins.SOURCE`) and every quest mark, icon for icon - neither
needs another hand. Read *21 November* first for the walk that signed the Shire, the roads and the Carrock off, then *20 November* for
the Shire's start, *17 November* for the halls and the marks, and *The Shire map* for the village itself.

The whole Gundabad line is walked and settled, the way in past the hold's door with it; chapter two is proven to
page 32 and **paused** there; the road east of Glóin's camp is the old forest road, planned from its two ends with both
crossings in its plan;
the keep's floor is **settled at `KEEP_FLOOR` 176**, and its entrance was moved twelve east on 21 November so the hold's
own doorway stands in the gate's chamber, with the passage to it **walked and the door open** on 21 November. The Shire
is **seen whole** and the road network is signed off; the quest walk is still paused where it was, at Carn Dûm.

## Where we stopped

- **Arda's terrain is signed off in a world - 25 November 2026.** A fresh world, made after fully quitting the client, shows the drawing's ground without the sheet of water it used to carry, the rivers and the drape as they were, the Shire's party tree standing and no country plinth left under a drawn crown; the owner's report is "perfection, issues cleared". What that world did not look at is named in the paragraphs above: caves and the deep lava line, Bree's join and hill, the camp pins, and the Shire's four edge columns with a drawn channel in them.
- **Chapter two works to page 32 (2-7).** Played in the test world from the chapter-one seam through the Gundabad pages:
  the courtyard scene, Glóin's camp, Ulmug's fires, the hold raised when its page is taken, the vault, Gimli in his own
  cave, and the captain and the wraith below the stair. It reads as written; nothing in it is waiting on a fix.
- **Paused at page 33.** The four left - 33 Steps of Evil I, 34 Steps of Evil II, 35 Evil Tidings, 36 Fire & Ice - are
  all Carn Dûm ground, and **Carn Dûm is what quests go to next**.
- **The keep's placement is settled, and the world is what settled it.** A fresh world drew the keep exactly at its plan
  and still had no way in: the keep's rooms stood on **200** with the gate's chamber on **189**, so the chamber opened
  under them and the keep's floor was the chamber's ceiling. The number that was wrong is `KEEP_FLOOR`: the template's
  rooms are lifted thirteen courses over its base, so the pin is **176**, not 187. See `docs/gundabad-keep.md`.

## 21 November 2026 - the walked world, and the four things it changed

The owner walked a fresh world, `Work Verification`. **The Shire stood before the portal was used and was ready when he
came through**; the road network laid itself and the bridges did not double back over a channel; the Carrock spawned in
perfectly. Three things came back to change.

- **The mustering hall is turned half round.** The board stood at the end of the build away from the path it sits on.
  `TownHalls` lays the hall with `Rotation.CLOCKWISE_180` about its box's own middle - same pin, same floor, same
  footprint, front the other way - and reads it back with `Sites.wholeAt` turned, so a hall standing the other way is
  laid again rather than left. One standing unturned is swept out of its box first: the file does not carry every cell
  of its 16x15x16 box (972 air, 1307 missing of 3840), so a turned lay over an unturned hall would leave the old walls
  where the file says nothing. Its bottom course is complete in the file, so the floor comes back with the lay.
- **The Shire's banner is drawn round the portal.** `Places.standTowns` preferred a town's mark, and the Shire's mark
  is (-150, 114, -382) - four hundred blocks from the crossing at (-470, 97, -123), which is further than the town's
  own 280-block radius, so stepping out of the portal was the one place the village was never announced. `Places` now
  has an `ANNOUNCE` point per town, read from `ArdaMap.hobbitonGate()` - the same constant the portal crosses at - and
  a town given one is re-stood when the point moves, so a world holding the old centre is moved to the new one.
- **The keep's entrance stands in the chamber now** - the twelve-east move and the doorway above.

**Two guards were still owed, and both are fixed.** The hall's was `Sites.wholeAt` read turned - the strict reading,
every sampled block - so **one block a player changed inside the hall made the next start sweep it and lay it again over
their work**. `TownHalls` now writes down which way it laid the hall, against the pin, in a file of its own (`halls`),
and asks that first: a hall recorded turned is returned from without touching a block, and a world made before the
record existed has the way it stands read off its own blocks - the two orientations compared by a majority, so a changed
block cannot move the answer - and then noted. Only a hall the record says was laid the other way is taken out and laid
again. The keep's guard asked only for the plan this build writes, so a world that already held the hold at the older
5516 would have had a second one laid at 5528, 110 of its 122 columns over the first. `ArdaMap.keepOlderPlans()` is
asked too - 5516 at 176, and at the 187 the plan used between 15 and 18 November - and a world holding either keeps its
hold, with only its mouth dressed. **The twelve-east shift is what a world made after 21 November gets; it is not a
migration.**

**A second fresh world found the passage thirteen blocks short, and the clear was the whole of it.** The hall laid its
floor, its roof and its two walls for the fifty-three blocks to the keep's wall, and the hold stood at its plan with the
door the plan was written around - 5571..5575, inside the chamber - but the passage between them was never opened: the
inside was cleared with `base.offset(x, y, z)`, in which the cell's own y and z are added to the gate's corner as well,
so the air was written about 377 courses up and seven thousand blocks north, where there is nothing. What stood between
the hold's mouth and the hall was therefore thirteen blocks of the mountain's own rising ground, from z -6910 to
-6922 - `clearMouth`'s eight blocks out from the wall being the only rock ever taken out of it, which is what made the
two read as a tunnel stopping short. `extendHall` now builds the cell from the corner and the passage's own x, and
`undressBack` - the strip behind the gate, which had the same double offset in its y - is fixed with it. Nothing in the
plan moves: the passage still ends on the keep's wall at -6930, its inside is cleared to the course before that wall -
the wall itself is never cleared, because the way in is the template's doorway in it and a hole the passage's width
would take the door out on every start after the first - and a world that already holds the hold is re-cut on its
next start, because the hall is carried on every pass.

**A road also now begins from the block a player is set down on.** `RoadCorridor.look` reached 32 blocks, and a road's
end stands at a build's door while the build's own mark can be much further in: Gundabad's road begins at the gate's
courtyard, 5578, -6769, and the hold's mark is 5578, 190, -6833, sixty-four blocks away - so a player teleported to
the hold stood outside the reach of its own road and nothing began. The log shows exactly that: the road's first
section began at world start from 5704, -6680 and then waited on a head whose chunks nobody was near, and its next
sections only began at 19:39 when a teleport to the Carrock loaded chunks of its line. The reach is 96 now. (At
Glóin's camp nothing was wrong: the Gundabad road joins the old forest road at 8583, -3617, three hundred and fifty
blocks east of the camp.)

**Seen 21 November, in a fresh world:** the hall laid turned, its board on the path side; the Shire's banner fired where
it should, at the portal; and the keep stood at 5528 with its door at 5571..5575 inside the chamber. **Then walked, with
the clear in:** the owner started that world again and reports the hold's door open - the passage runs from the gate's
hall to the template's own doorway and the way in is there, which was the thirteen blocks above. The rooms past the
door were not reported on separately. A world that already holds the hold at the older 5516 keeps it.

## 20 November 2026 - the Shire stands at every world's start

The portal out of the overworld opens on the village's own crossing, -470, 97, -123, which is inside the footprint
the clearing pass works over (x -700..-149 by z -512..-44), so a village raised by a player's arrival is a village
that takes that player's doorway away: the pass begins on the first tick after the crossing is used and the
ammolite doorway goes about ten seconds later. `raiseShireOnStart` now defaults `true`, so the village is raised at
the world's start, about a minute into a fresh world, before anybody can walk through to it.

A start is exactly when a dedicated server is empty, so the pass holds the server's own `pause-when-empty-seconds`
at 0 for its length and gives the number back when the village stands. That half was measured, not assumed: a fresh
level with the property at 5 s and nobody online logs `Server empty for 5 seconds, pausing` part way through the
pass and never takes another step, because the paused branch of `MinecraftServer.tickServer` returns before the tick
event and before the level's own tick. With the lift, the village stood at -700, 87, -512 in **1053 ticks (52.7 s)**
and the log read `the server's pause when empty is back to 5 s`. A server killed outright mid-pass keeps the zero,
which costs it its idle pause and nothing else, as it keeps the level's forced-chunk tickets until the next start
re-runs the pass.

**Seen 21 November:** the owner came through the crossing into the village and found the deck, the mouths, the ring
and the joins right - this is the walk that paragraph used to owe. A world that sets `raiseShireOnStart = false` keeps the older rule, the pass beginning when
somebody comes within `REACH` 192, and `/hobbiton raise` still asks for it at any time. The commit is `0e2c70f2`.

## 22 November 2026 - Bree is sited, and its hill is the world's

The owner's cut of Bree-town, converted into a save and marked at its four corners with ammolite, measures **496 by 672
by 108**: markers at y 14, highest block 121, about 7.5 million blocks above the marker course. The town's own ground
lies at 19 to 35 and its roofs top out at 63; the eastern 166 blocks - a third of the box - are Bree-hill, a treed slope
climbing to 121 that is cut off square where the markers stop.

**The site is pin (1024, -256).** Box x 1024..1519 by z -256..415, standing in cells 12/19 and 12/20 only, on ground
101 to 130 - a drop of 28, which is the Shire village's own - with no water inside it and the stream 58 east at its
southern end. The middle of the drawn cell 12/20, 1280, 256, where the East-West Road and the Greenway are drawn to
meet, falls inside the box in its south half. The one arrangement that put the town's own road junction on that middle
(1135, 31) was measured and refused: 44 blocks of fall, mean 110, 367 wet samples.

**The seat is the town's grass line.** `ArdaMap.BREE_DECK_LIFT` is 5 - the markers are at 14 and the plain's grass and
paving at 19 - so the pin's y 117 puts the grass line on 122, the mean of the ground surveyed. The drape is given the
same number, so a column whose top is the paving is a floor the country meets rather than a roofline it is cut down to.

**Bree-hill is laid by the world, not dressed to it.** `ArdaMap.breeHill` carries the build's own east edge out into
Eriador. At the foot - four blocks inside the footprint, over which the cut's columns are cleared and laid again - the
rock stands at the build's own top for that depth, read along its edge from the save (`BREE_EDGE_ZS`, `BREE_EDGE_TOPS`:
68 at the north corner, 118 where the hill is highest, 33 at the south end). East of the foot the flank falls a block
for a block until it meets the drawn country, and there it stops; the crest is eased to the country over 32 blocks past
either end, so the hill turns its corners; the flank carries the map's own folded noise, faded in off the foot; and a
column the drawing paints as river or lake is never raised, so the stream at the town's southern foot is left where it
is. The rock's highest block is 220 at (1515, 30), and it meets the drawn country between x 1545 and 1607 - west of the
stream everywhere.

**The raise is Hobbiton's pass with the village taken out.** `Bree.autospawn` asks for the ground a chunk a tick, lays
the cut piece by piece at `ArdaMap.breePlan()` (1024, 117, -256), clears the country out of the footprint a band of
columns at a time, and hands the rest to `Dressing.begin` with the town's own deck and its trees left out of its shape.
`/bree raise` asks for it at any time; a world otherwise begins at a start, or when somebody is within 192 blocks.
`Bree.complete` answers from the note alone. `Pins.SOURCE` carries the town at its walked arrival point, 1059, 123, -31
(it was `ArdaMap.breeCentre()`, 1272, 122, 80, which is a fifth of the way across the footprint from the west gate).

**The cut ships in the jar, as of 22 November.** The 462 pieces and their table are in
`src/main/resources/data/tolkienmobs/structure/bree/` - 91 MB, in the size of the other cuts - so every world raises
the town with nothing dropped into its save first. `CutCommands` asks the jar before the save, so a copy left in a save
folder cannot quietly win over it; `Bree` still writes `_stands.txt` into the played world's own
`tolkienmobs/cuts/bree/`, which is the note and not the cut.

That shipping answers a fault the owner found on the 22nd: the cut had only ever been left in `Progress Check 1`'s
save, that world was deleted, and the new `Progress Check 2` started with no cut at all - `autospawn` said so in the
log (`no bree cut to raise - nothing in ...\cuts\bree, and nothing in the jar beside it`) and stood nothing, which is
the warning the pass was given for exactly this. The cut is taken out of the `Bree-Town` save, which still holds the
build:

    python tools/grab_build.py --world "run/saves/Bree-Town" --from 11504,14,7856 --to 11999,121,8527 \
        --out src/main/resources/data/tolkienmobs/structure/bree --name bree

A rebuild of the jar is what puts it in a world; no restart of the save is needed, because `/bree raise` reads the cut
when it is asked. A cut regenerated into `run/` is read by nothing - `CutCommands.folder` is the save's own folder.

Its table needs no `deck` line: the pass passes its own. `tools/grab_build.py` cuts at 48 to a piece, and the table
carries each edge piece's own size - Bree ends in a 16-wide column and a 12-tall course - which is what the box the
ring and the clearing band are worked from is read as.

**What to walk once it is in:** `docs/bree.md` - the hill at the build's edge, the stream at the southern foot and the
drape's ring, each with what good looks like and the line to change under each thing that comes back wrong.

A world that already holds the town is left alone; one whose cut is replaced raises it again, because the note records
the table's fingerprint.

### Raised in a world, and the ring's plates - 22 November

**The town stood.** In `Progress Check 1` it was laid at 1024, 117, -256 in **935 ticks (46.8 s)**, 462 pieces over
1,610 chunks, and the drape reported **23,316 columns cut, 37,942 filled, none left for the water**. The owner walked it
and reported the build in. What came back wrong was one edge piece: **plates of bare stone standing in the air above
the ring's trees**, with the leaves still under them, on many of the town's edges - and the same pass dresses the city
and Hobbiton, so both wear it.

**The save named the drape, not the hill.** Read straight out of `Progress Check 1`, the south band of the ring
(x 1000..1200, z 416..447) held **1,609 columns topping in stone, 483 of them with air under the stone** - thirty per
cent - and a slice of the box's own interior, which the drape never touches (x 1024..1080, z 340..419), held **none**. Every one of the plates is that: a
column whose top is stone with air between it and its ground, and grass at the ground under it.

**The cause is how the ring read a tree.** `dressColumn` took its column height from `MOTION_BLOCKING`, whose answer
over a wood is the top of the leaves, and then walked down while the block was a leaf or a log. A big crown hangs over
air, so the walk stopped in that air: the column's `skin` was `cave_air` at five or ten blocks over its own ground, the
fill loop then started at `top + 1` - above the ground - and the cap's block, `skin.isSolid() ? skin : STONE`, had no
soil to be, so it was laid as `STONE`. A plate of rock in the air, one per crown, placed by the drape at the height the
crown used to be. The leaves left under it are the same reading: the removal loop only ever cleared down to `top`.

**Fixed the same day in the shared pass.** `Dressing.dressColumn` and `Dressing.openMouth` take the column's height
from `MOTION_BLOCKING_NO_LEAVES` - the ground under a crown - and walk down only a trunk from there; the removal loop
clears the whole crown to that ground; and a column with nothing solid under it is **left exactly as it stands**,
neither filled nor cut, so no fill can begin in the air and no cut can take the ground out from under a plate. The
fill's top block is the skin itself and never stone. `DRESS_VERSION` stays at 1 on purpose: a re-dress reads a plate as
ground and leaves it, so asking every held world to dress again would buy nothing.

**The test world's ring has been taken out, so the fix can be seen in it.** **308 chunks** - every chunk of
x 992..1551, z -288..447 that lies wholly outside the footprint, which is the drape's own reach and holds no part of
the build - were taken out of `Progress Check 1`'s Arda region, entity and poi files by the new
`tools/trim_ring.py`, which reuses `chunk_trim`'s reader, backup and read-back check:

    python tools/trim_ring.py --world "run/saves/Progress Check 1" --apply

The town's own chunks are untouched - the grass at 1060, 140 is still 122, the courtyard at 1272, 80 is still dirt to
127 under cobble at 128, 1512, 200 still carries the hill's trees to 207 - and the ring now reads as unmade. The two
notes beside the cut, `_stands.txt` and `_dressed.txt`, were removed with it, so the town is raised again next - by
the world's own pass, by `/bree raise`, or, if it is typed in the ten seconds the world waits before beginning, by
`/bree drape`, which dresses the fresh ring and lays nothing. Either way the ground comes back as the drawing and the
hill make it and the ring is dressed by the fixed pass; 935 ticks took the last raise. The rewritten files are under `run/chunk-trim-backup/20261122-060456`.
**Nothing has been re-seen: the ring is unmade until the world is opened.**

**The drape can be asked for on its own now.** `/bree drape` is the raise's last stage without the rest: it reads the
cut's outline and dresses the ring at the town's own deck and with its trees out of its shape, at the same 5 ms a tick,
and writes `_stands.txt` when it finishes, so the world neither raises the town again nor dresses it twice. No piece of
the town is laid and no country is cleared out of it, which is what makes it the pass for the ring whose ground has
been taken out and made again. It also replaces a raise the world has not begun - that one waits 200 ticks and a player
within 192 blocks - so it can be typed at a start. `/tmcut drape bree` is not this pass: a cut's table with no `deck`
line is dressed to the city's deck of 2, and Bree's floor stands 5 over its marker course.

**What the fix does not reach.** Ground already dressed keeps its plates. Seeing the fix in any other world means
chunks generated since it, or one of the two things below.

1. **A repair pass** - the only way to mend country already dressed. Walk the ring, take out stone that has air within
   three blocks under it and the ground further down, then dress the column again from that ground. It needs a rule
   that tells the drape's own fill from Bree-hill's rock (the hill is drawn ground and stands on itself; the fill was
   laid over air) and a command to ask for it, since `/bree` has only `raise`. Moderate work, small risk, and it mends
   the city's and the Shire's rings with the same pass.
2. **Cap the fill** - the largest change, and the one to agree before making. The ring fills every column whose ground
   stands under `wall`, the build's own edge at the nearest box column, easing to the ground over 32 blocks: on the
   town's edges that is what makes the stone skirt up to the roofs, and 37,942 filled columns in this raise. Stopping
   the fill above a couple of blocks - cutting instead, or leaving the ground - would change the silhouette of every
   dressed build, so it is the owner's call and wants a fresh world to judge it in.

## The list

| # | Item | Status | Where the detail is |
|---|------|--------|---------------------|
| 1 | **Carn Dûm's ground** - the castle, the camps on its borders and the wight's hall | **the build is in** - `tolkienmobs:carndum/carn_dum_castle` (169 by 113 by 145), dressed in Angmar's palette on 7 December 2026 and waiting on a pin: the north-west plain at 4,264, -8,000 (88, 3/14/21 of drop over 32/160/224) still reads best of the three Angmar sites, with five 48-block pads for page 33; its doors and storage are repaired on 7 December 2026 and it wants **no `DOORWAYS` row** - `ON_SURFACE`, the base buried 4 - because it is a hill town with no gate. **Pinned and raised, 9 December 2026:** `Sites.CARN_DUM_CASTLE` at 4,264, -8,000 - the block the crag's `CARN_X`/`CARN_Z` are read from - with the name `carndum` at the apron, 4,348, 111, -7,847. **Next:** walk it and tune the build; the five 48-block pads are page 33's, and nothing has generated there | `docs/carn-dum-look.md`, `docs/carn-dum-ground.md`. **Not this build:** the Witch-king's castle and arena (`Campaign.CASTLE_SEAT`, `Sites.BOSS_CASTLE`/`BOSS_ARENA`) belong to the finale's chapter and stay on hold |
| 2 | **The roads** - the whole network, rebuilt from two ends per road | **eleven roads in `Roads.NETWORK`**, each as the two ends it was pinned between: Gundabad's road (5578, -6769 to 8583, -3617), the old forest road, the four legs of the vale and the high pass, the wood ruin's nine-block connector, Rivendell to the meeting plaza and the plaza on to Glóin's camp, Rivendell to Elladan's camp, and the short leg at Rivendell's south gate. **Signed off 21 November:** the network laid itself in a fresh world and the crossings did not double back; see *21 November* for the one limit | `RoadPlan`, `/tmroad plan`/`build`/`pin`; see 18 November below |
| 3 | **Chapter two, pages 33-36** | paused on 1 | `docs/chapter-two-state.md` |
| 4 | **Chapter three** - eleven pages, prose written | not started | `docs/chapter-three.md` |
| 5 | **The keep's placement** | **settled**: `KEEP_FLOOR` 176 - rooms' floor 189, walked on 190, level with the passage. **Entrance moved twelve east on 21 November** (*The keep's doorway* below); a world that already holds the hold at 5516 keeps it (`ArdaMap.keepOlderPlans()`), so nothing is laid twice. **Walked 21 November:** the passage clears to the door and the door is open | `docs/gundabad-keep.md` |
| 6 | **Sign posts** | **built**: `SignPosts` plants one post every 1000 blocks of a laid road and one at each junction, arms naming the towns that way with their distances, the double arm where two towns lie down one road; a plinth already standing answers a target, so it runs on a clock and by hand without stacking. **Signed off in a world, 21 November** - five faults found in the first post and fixed the same day (a doubled post at a join, arms at the bottom, a town on the wrong arm, east/west arrows turned inward, posts on the road), the lettering with them, and the corrected posts confirmed by the owner | `SignPosts`, `/tmsign place`; see *The fingerposts* below |
| 7 | **Chinese** | on hold | whole, until a full public release |
| 8 | Chapter four onward, the finale, the job boards (quest 37) | not started | `FINALE_OPEN = false`, closed by design |
| 9 | **The Shire map** - Hobbiton | placed, cleared, draped; river rerouted; **raised at every world's start since 20 November**, and **seen whole on 21 November** - ready when the owner came through the portal, joins and south edge with it. Nothing is owed | `run/hobbiton_art`, `/tmcut`, `rivers.png`; see below |
| 10 | **Town halls** - one pinned per town, raised once the town is finished | Hobbiton's stands, was called perfect, and is **turned half round since 21 November** so its board faces the path; the way it was laid is recorded per pin, so one changed block no longer sweeps and re-lays it; its pin is in `Pins.SOURCE`; **Bree is sited at 1024, -256 and raises itself from its cut (22 November)**, and its hall is still to come | `TownHalls`, `PinCommands`, `/tmpin hall`; see 17 November below |
| 11 | **The Carrock** - the shaped rock in the Anduin | cut, base plate trimmed, pinned at 8307, 187, -4165, **stood by the world on the first start**, bedded into the river with stone, and **seen standing on 21 November** - the owner signed it off | `Carrock`, `Pins.SOURCE`, `data/tolkienmobs/structure/carrock/`; see 17 November below |
| 12 | **Bucklebury on the ribbon** - the town moved to the bank strip and rebuilt from pieces | **sited and drawn**: x 1,300..1,577 by z -3,620..-3,143 (278 by 478), 0.0% wet, 19 of drop, 55 off the Brandywine, with the High Hay's two runs, the wandering lanes, two farms, the hobbit holes, the tent and Brandy Hall lifted eleven courses on its knoll; **not built** - the town is still the baked 478 by 278 cut laid in eighty 48-cube slabs, which cannot become a ribbon by moving its pin | `docs/images/bucklebury-ribbon-plan.png`, `tools/bucklebury_plan.py`; the inventory and the six-step order are in *Bucklebury is re-sited on its ribbon* above |

## The fingerposts - built 21 November

**A post every thousand blocks and one at each junction.** `SignPosts` asks `RoadCommands.down` of every dry
section, turns each laid road into the line its sections' own ends and bends run along, and marks it every 1000
blocks measured along that line - so a road that switchbacks is not posted twice on one bend and unposted on the
next. Junctions are read from the network's own ends: three roads end on 4647, -3315 and two on 8229, -3654, and
the Gundabad road ends on the old forest road's line rather than on its end, so an end against an end and an end
against a line, both within 12 blocks, are found. The arms are turned on the ways each junction's roads leave it.

**The arms say what the blocks already know.** A town is down an arm when it lies within sixty degrees of it and
further than 64 blocks away - a post standing inside the village points at nothing - and it goes on the arm it
lies most nearly down and on no other, because a crossing's arms are different roads and a town down one of them
is not a town down the other. The nearest takes the first board and the next takes the second. The distance is the
block entity's own measure, straight line from the board, and the name is the one `Places.towns` already carries.

**A post is planted once**, and the plinth is the marker: a target with one already beside it is answered without
a block being touched. That is what lets the placer run on a clock (every 400 ticks), from `/tmsign place`, and in
any world without stacking posts, and a shoulder in a chunk nobody has made is not read at all, so a road posts
itself as the country around it loads.

**A post near a chunk border no longer waits for the column across it.** The verge is read outward from the
target in a ring, and a column in a chunk nobody has made was passed over - but the whole target was held back
with it, so a post whose ring reached over a border answered the same nothing every twenty seconds however long
the road had been walked. The unread column is skipped now and the nearest loaded one is planted; only a target
whose whole ring is in unmade country is left for a later pass. **Not seen in a world.**

**A post no longer stands beside itself.** The plinth is the marker, and the standing check read a couple of blocks
either way from one column's height - but a column holding a post answers with the top of that post, five courses above
its own plinth, and the ring a post is stood in reaches up to `CLEAR` 12 blocks from the mark. Read that way the post
just planted was invisible from the next sweep on, and the clock stood another beside it every twenty seconds at the
next free verge: `Progress Check 4` grew three posts at 4771, 4776 and 4781, -3068, on a shoulder with no crossing on
it. The check now walks the whole ring the post would be given, reading every column from its own height and a whole
post down to its foot. **Not seen in a world.**

**Five faults came back from the world on 21 November**, and all five were the placer's rather than the boards'.
The Gundabad crossing stood **two posts ten blocks apart** - a thousand-block mark that fell beside the junction
- so a mark within 32 blocks of a junction is that junction's post now, and a join found twice is folded into one.
The arms hung **at the bottom**, on the lowest shaft: they go beside the top course, flush under the cap, and step
down a course when a cell is already taken. **Rivendell stood on the Gundabad arm** because both lie west of the
join and a sixty-degree sector cannot tell two roads apart; a town now goes to the arm it lies most nearly down.
The **east and west arrows pointed in** - the blockstate turned the south-drawn model with a north-drawn model's
compass, so `facing=east` showed it facing west - and they point outward now on all twenty-four variants, the
lettering and the block's own shape with them. And the posts stood **on the road**: five blocks off a 3-wide line
and inside the road that joins it, because the verge was measured from the road's own kind. The verge is now the
nearest column clear of every line in the network by the band's half-width and three blocks more.

**A sixth came back the same day: the lettering stood off the board.** The double arm read `Hobbiton` and `Rivendell`
correctly, but half a board away from the plank, past its far end, and on one face only. A pose turned by `Axis.YP`
and a model turned by a blockstate's `y` do not turn the same way for the same number - the blockstates are the
chest's, where a south-drawn model at 90 faces west, and the pose at 90 faces east - so the lettering's yaw is
written as the negation of the model's, east 90 and west 270, and it starts at the shaft end again. **Seen and signed off in a world on
21 November.**

**Seen in a world on 21 November** as those five faults, all corrected the same day, and **signed off by the owner** once the lettering followed the arms. Three
limits are worth knowing: a road is posted only once it is down, no post stands on a bridge (the dry sections either
side are joined across it), and a third town down one arm's road is left off, since an arm carries two boards and
no more.

## The switchbacks - surveyed 21 November, closed unexercised 22 November

**No leg of the network climbs more than half its own run.** `RoadPlan` breaks a leg into switchbacks when its
two marks stand more than `LAYABLE_GRADE` 0.5 apart per block - 160 blocks over the 320 between marks - and the
drawing does not do that anywhere on the eleven roads. Every 320-block leg of all eleven was read from the game's
own masks - `arda/height.png` raised toward the 318 crown by `arda/mountains.png`, then the crags `ragged` adds on
42 blocks of rock - which is the ground `ArdaMap.sample` answers the plan with, less the pass's own carve and the
vale blend: 47 legs, and the steepest is **0.23**.

**The leg most likely to need them** is the old forest road east of Glóin's camp, the climb from **6893, -3638**
(ground 220) to **7215, -3642** (ground 293), 73 blocks over 322 - two blocks in nine. Nothing is expected of the
plan there: one mark at the 320-block beat each side, no traverse marks and no hairpins, and the pass lays the
climb at its usual half-block a station. Next steepest are the Gundabad road's climb over the hold's ridge - 6252,
-6062 (ground 254) to 6473, -5830 (308), 0.17 - and its descent off the same ridge, 7832, -4405 to 8053, -4173,
0.22.

**Read rather than seen.** The masks were calibrated against two known heights - the Carrock, mask 188 and world
187, and the Shire crossing, 106 and 97 - and the saved world's plan store is empty (a 30-byte `road_plans.dat`),
so the marks the world actually holds could not be read back. The walk is still worth making because the plan's
own line wanders up to 32 blocks either side of the pin-to-pin chord, and a leg that runs up a crag is the one
thing that could put a climb near the trigger: a switchback at that climb means the line is steeper than the
drawing's chord and should be written down, and no switchback means the placer's guard is what the walk confirmed.

**The wall that makes them fire** is the Gundabad pass's own: away from the corridor floor the ground rises
`PASS_STEP` 2.5 blocks per block, and a leg pinned across it is broken into traverses at once. **The test leg** is
**5610, -6790 to 5706, -6790** - 96 blocks east, the ground 185 under the first pin and 311 under the second, so the
climb is **126 over 96**, 1.31 a block, two and a half times the trigger. It cuts into **five traverses 47 wide**, and
every leg between them climbs at 0.45 or less: the road works north and south of the pin line by 47 blocks on its way
east, some 390 blocks of road for the climb, with four hairpins at the marks - **5629, -6743** (184), **5648, -6837**
(218), **5668, -6743** (261) and **5687, -6837** (299).

**To fire it without laying anything**, stand on the east pin and plan to the west one:

    /tmroad plan 5610 -6790        (standing at 5706, -6790)

`plan` names one end and takes the block underfoot for the other, and lays nothing. Chat answers "1 section at 3 wide,
planned, nothing laid"; the bend count is in the log, one line a section (`logs/latest.log`):

    Road plan <id>: <id>, 5706, -6790 to 5610, -6790, 4 bends

**Four bends means the branch fired.** Zero means it did not, and the leg wants a steeper pin - 5610, -6810 to 5706,
-6810 climbs 119 over 96 and takes the same five traverses. To see the hairpins on the ground instead, `/tmroad pin
5610 -6790 5706 -6790` names both ends and lays at once: a real road of about 390 blocks in that world, which `/tmroad
forget` unplans but does not unbuild.

**A leg shorter than `LANE` 4 - 64 blocks - never reaches the switchbacks:** `chain` gives up on the span, so no marks
are stored and the road is laid straight. 64 is the floor. At exactly 64 the same wall gives three traverses 91 wide,
a hairpin 182 blocks apart for 64 of advance, which is a stranger road than the 96-block leg for no less walking.

**These heights are the world's, not the drawing's:** every figure above is the top block of the saved world
`Progress Check 1`, read with `tools/world_height.py`, which stands a block or two above the ground the plan samples.
The bend count is what to check rather than the width - the width moves out in half again (47 to 70) if a traverse
comes out steeper, and five traverses is what the arithmetic gives for any climb between 107 and 152 blocks over 96.
**Not seen in a game:** no leg has been planned across that wall yet, so the branch is unexercised by a walk.

**Closed 22 November, on the owner's call.** No leg of the eleven roads reaches the trigger, so the only leg that
would put the branch through its paces is this test one across the pass wall, and the owner has taken the survey
and the arithmetic for it and left the branch unexercised rather than walk it. That is a limit worth carrying:
`switchbacks` and `marks` have never run against real ground, and the log line above - four bends on that leg -
is the signature to compare against the first time a road does climb more than half its run.

## The keep's doorway - answered in a world, 20-21 November

The question this section used to carry was whether the hold's own doorway stood in the gate's passage. **It did not.**
Read out of the template itself: the south wall carries four five-wide, seven-tall openings at local x 13..17, 43..47,
74..78 and 104..108, and behind them the wall is two courses deep over most of the passage's twenty-nine columns and
**twelve deep at local 58..63**, where an inner mass stands. The plan was written around the far opening (104..108),
which at `KEEP_X` 5516 is world 5620..5624 - twenty-nine blocks east of the passage's last column, 5591 - so the
chamber ended at wall over twenty-six of its columns, and the neighbouring openings only clipped its two edges.

**The fix is the one the owner gave:** the whole box moves **twelve east**, `KEEP_X` 5528, which puts the 43..47
opening at world **5571..5575** - inside the chamber, four blocks west of its axis 5577 because the openings stand on
a thirty-block beat. `DOOR_X` follows it (106 to 45), so `clearMouth` dresses the ground in front of the door the hold
is actually entered by. And the gate **no longer cuts a passage through that wall**: `extendHall` used to cut a hole
the passage's own width, fourteen courses deep, on every start - which on a first start the template then wrote over,
and on any later start took the doorway with it. The passage now stops at the wall, and the door is the template's own.

**The box still fits the crown** (x 5496..5656): 5528..5649 leaves seven blocks to the east. `KEEP_FLOOR` 176 is
unchanged, the rooms' floor 189 and the doorway's floor 189, level with the passage. **A world that already holds the
hold keeps it:** `ArdaMap.keepOlderPlans()` names the 5516 corner at 176 and at the 187 the plan used between 15 and 18
November, and a hold found on either is left standing with only its mouth dressed - the shift is the making of a world
after 21 November, not a migration. **Seen 21 November:** the passage clear from the gate's hall to the template's own
doorway, with the door open at the end of the walk - the thirteen blocks that stopped it are the paragraph above.

## 19 November 2026 - a road waits for its build, and the visited builds have marks

Two changes, both compiled with `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` (exit 0) and
neither seen in a game.

- **A road no longer begins under a build that is still going up.** The ground begins every road the world is given - a
  chunk the road passes through starts it, and so does a player within 32 blocks - and a city is raised band by band with
  its ring dressed after the last band, so the road out of Rivendell graded country the dressing then changed under it.
  That is Road Test 7's gap: the strip from the first bridge to the road's own end, with the road's own note saying it was
  down so a second laying owed nothing. `Roads.BUILDS` now names the build each of the valley's three roads leaves and
  `Roads.waits` asks `TownHalls.waits` (the same answer a town's hall waits on); `RoadCorridor.mayBegin` holds the road
  until the build is finished and the ground asks again a second later. Only a road that names its build is held.
  **Still owed:** a game check - the road out of the valley should begin by itself once the city is whole, and the strip
  already missing should come back after `/tmroad forget` at the gap and one visit. If the pass refuses it, the chat says
  which leg and why; that sentence is the next thing to read.
- **The visited builds are marked, and one answer feeds `/tmtp`, the needle and the boards.** `Marks` holds the owner's
  own fifteen blocks - Rivendell, Hobbiton, Thorenhad/Elladan's camp, Barachen's fire, the wood ruin, the three crags and
  Matuna's lair, Glóin's camp, the goblin fires and Gundabad - keyed as the commands ask, and `/tmtp` answers a name with
  its mark before the place or the pin. `Waypoint` reads the same marks for a site's page, a named place and the step after
  it; a body the campaign stands keeps its own block. A mark is not a pin, so no build is seated anywhere new. **Gundabad
  is a town** in `Places.TOWNS` now (`<- town` on the owner's list), and a town with no place yet is stood on its mark, so
  a board's distance and the banner's circle are measured from the block a player can stand on. **Still owed:** one in-game
  look at a jump per name, one page's needle, and a board's town list with Gundabad on it.

## 18 November 2026 - the roads are planned, not walked

Six commits on `main`, none pushed: `f1c7497e` the planner and the erased network, `408426c7` a crossing it will not
bridge refusing and its banks taken from the run's ends, `28421690` the width read from the ground, `eb308473` the plan
kept in the save and a failed leg laying nothing, `cbab2367` both ends named and refusals said in the chat, `63e3eeb0` the
line read a block at a time so a river is bridged. Every one compiled with
`./gradlew compileJava -x createMinecraftArtifacts -q`. **One road has been laid in a world, and it was laid wrong** - see
*Still open from tonight*.

- **The walked network is erased.** `Roads.ROUTES` is empty, and with it the bend table, the kinds, the cuttings, the banded
  list and the build names: the valley's road and its crossing, the Thorenhad road, Elladan's branch, Barachen's camp, the
  wood ruin and its link, the mountain way, the ford way, the three cave roads, the high pass road with its bridge and its
  climb, Glóin's road with its stream crossing and the road east, and the old forest road with both of its fords. The
  builds are all still standing, so the network comes back one place at a time. **Signed off 18 November:** the owner
  compared all twenty-one walked routes against the seven roads that replaced them that night and found no destination missing -
  the network came back as fewer, longer sections over the same ground, which is the whole of what the planner was for.
- **A road is now two ends and a plan.** `RoadPlan` walks the drawing - `ArdaMap.sample`, sixteen blocks a lane, ±192 wide -
  and prices grade over 0.35, turn, and river depth. No chunk is read or generated to plan one, and it leaves a bend every
  320 blocks so the pass's own search only has to sit each leg on the ground. Water on the chosen line becomes a
  `Route.Crossing` with its banks from the drawn ground and its deck two over the drawn water. **A leg too steep to
  climb is handed over as switchbacks:** the pass settles its surface on half a block a station, so nothing steeper than
  one in two can be built at all, and the plan now tests every leg against that and breaks a steeper one into traverses
  across the fall, each mark standing off the line far enough that the leg it carries holds its climb. Marks only - the
  pass's own grade and hairpins are untouched, and a leg that was walkable plans exactly the marks it did.
- **Three commands, one road.** `/tmroad plan <x> <z> [kind]` reads the country and says the sections, laying nothing;
  `/tmroad build <x> <z> [kind]` lays them from the block underfoot; `/tmroad pin <x> <z> <x> <z> [kind]` lays them from
  two named ends, so a leg is pinned by the ground it crosses and the same command answers the same road from anywhere -
  and two ends on one block are refused by name. The world steps each pass while the ground under its head is loaded, so a
  pass whose head is not loaded waits where it stands and the ground begins it again. **The width is
  automatic:** start on a town's ground (Hobbiton or Rivendell, or the approach out of either) and the road takes the bands -
  7 paved inside 32 blocks, 5 through 96, 3 beyond - and anywhere else it is a wild track 3 wide. The word after the
  coordinates overrides that: `wild` 3, `wide` 5, `main` 7 of country surface, `urban` 7 paved everywhere, `town` the bands
  wherever it starts. The worked example, from Glóin's camp's road end at 8231, -3641: `/tmroad plan 8539 -3668` then
  `/tmroad pin 8231 -3641 8539 -3668` - about three hundred blocks of wild track with one span, and the log has to name a
  bank near the old 8520/8481 pair. That is the leg whose first laying went under the Ford, so it is the one to try again
  after `RoadPlan.dense`.
- **A crossing it will not bridge lays nothing.** Water wider than 96 columns, no bank within 96 blocks, or a run that turns
  back on itself refuses the whole road and says why - in the command's answer, and in the log for a road the world asked
  for. The span's banks are taken from the two ends of the river run (back from where the road meets water, on from where it
  leaves it), not from the run's middle.
- **A leg the search cannot walk lays nothing.** No straight fallback survives: the whole road is given up, nothing is
  graded, no note is written saying it is down (so it can be planned again over better ground), and the leg, its two ends
  and the reason go to the log and - within 128 blocks of the road - to the chat. `Descent.why` tells the two faults apart:
  a leg longer than one window of the search wants another mark in it, ground with no way through it is country the road
  cannot cross at all. A pass whose step throws was swallowed by the tick that carries it; that is a warning in the log
  now.
- **A planned road survives a restart.** The plan is kept in `road_plans` beside the road notes - its sections, their
  kinds, their spans and their bends - and read back at server start into the tables the pass asks, after the previous
  world's planned roads have been taken back out. A road laid in an earlier session is still there to find with
  `/tmroad forget` and to lay again, and the start writes `Roads: N planned sections read back from the save` when it does.

- **The raise stopped halfway, and the fix is signed off in game.** A band's far end is ground no standing player loads, and the raise
  would not move on until every piece of the band was down, so it laid what it could see and waited in silence for ever -
  which is what "Rivendell only goes about half way" was. The numbers, out of Road Test 3's own save: band 0 is 132 pieces,
  23 of them inside a ten-chunk view of the corner the player was teleported to, the median 341 blocks out, the furthest
  624, and 71 never inside a view of anywhere they stood. After five empty passes the raise now makes the ground for the
  nearest waiting piece and lays it, one piece a pass, and logs one line per band saying what it is waiting on. **Road
  Test 7, a fresh world and no commands:** `raised from the pin` at 09:44:12, and every band went down with `/tmcity band`
  never run - 09:46:13, 09:47:54, 09:49:27, 09:50:46, 09:51:45 and `the whole city is down` at 09:52:26 - each asking
  for made ground exactly once, which is the ceiling kept.

- **The world no longer builds a city; only the raise does - both halves signed off.** Two changes on top of the stalled-band fix:
  a structure start is now probed for the cut's own blocks (a dozen interior samples of the piece the city is planted on, a
  majority enough) before the raise, `/tmcity summon`, the band hand or the dresser treats a city as standing; and no
  structure set is emitted for an assembly, so worldgen never places one. A world made before this keeps its start - it is
  ignored rather than removed, and the raise plants the city from the pin over the top. **Road Test 6, fresh, no commands:**
  `tolkienmobs:rivendell` appears in no chunk of the `arda` region files, so the worldgen half is settled. **The raise half
  is settled by Road Test 7** - a fresh world with no commands in it, the city planted from the pin and stood band by band,
  so the raise is the only thing building one (what went wrong before is the band-turn fix below).

- **A band turn threw away the band it turned to, and the raise finished a city with one floor in it - signed off in
  game.** Road Test 6's log: band 1 of 6 down, then bands 2, 3, 4, 5 and `the whole city is down` all inside **720 ms**,
  and the save has stone at the pin's column at 75 and 80 with air at 123 - the floor and nothing over it. The turn moved
  the marker and set `raisingBand` to the band just written while clearing `raisingOrder`, so the next pass believed the
  new band's order was already built, and an empty order is every piece down. The turn now leaves `raisingBand = -1`, so
  the pass that reads the marker builds that band's order and lays it; a band that closes with nothing in hand warns by
  name instead of passing quietly. **Road Test 7, fresh, no commands, the owner teleported to 5200, -3033 and left
  standing:** one `out of made ground` line per band and no warning line, the bands closing sixty to ninety seconds apart
  instead of all at once, `the whole city is down`, and the dresser's `19643 columns cut down, 35386 filled up, 320 left
  for the water` - and the owner found the city standing whole, which is the check that matters, since both earlier runs
  said "finished" too. **The valley's folk are the world's own, and that half is closed:** the seventeen `Elf suffocated
  in a wall` lines Road Test 6's floor was laid over and the eighteen in Road Test 7's are natural spawns the valley's
  own spawning walks into the footprint as it goes down - the raise itself stands no Elf anywhere. Every body the pack
  does stand is seated on ground looked for first: `Campaign`'s Glorfindel and Gimli by `floorNear`, `Sites`' keepers by
  `room`, `QuestGivers`' campaign givers by `groundNear` with twelve tries - so nothing here has to wait for a band, and
  no fix is owed.

### Still open from the road tests (18-19 November)

**Signed off in a world, 21 November.** The owner walked the network in `Work Verification` and calls it fixed: the
roads laid, the crossings stood bank to bank and no section doubled back over a channel. What follows is the record of
what those checks were, kept because its numbers are what a re-cut is judged against. **The climb is planned around
now** - a leg steeper than the grade can lay is handed over as switchbacks rather than as one impossible leg, see *A
road is now two ends and a plan* - but **it is still unmeasured in a world**, as is `road_plans.dat`, which has never
been written and read back.

- **The bridge has not been seen.** The first road laid in a world went under a river more than four blocks deep with no
  span over it: the plan was cut into sections from water read at the sixteen-block steps, and the channel fell between two
  dry samples. `RoadPlan.dense` now reads every block of the line, water being a column the drawing gives a bed below its
  own surface. **The check:** `/tmroad forget` on the bad road, re-pin the leg with fresh ends, and look for more than one
  section in the chat and a `Road plan <id>: span …, deck …` line in the log. If it still comes out as one section, the
  water test itself is wrong for that channel - `sample.river()` false where the world has water - and `ArdaMap.column` is
  the next thing to read.
- **A crossing was read down the river instead of across it, and that fix is unrun too.** The test world's last two pins
  (18 November, 04:15 and 04:18) were both refused on the mountains' channel - `the water at 6422, -3616 is 112 columns
  wide` and `no dry ground within 96 blocks of 6471, -3645` - and the drawn channel there is only forty to fifty-six
  columns across, so neither refusal was about the water. The span's axis was taken from the run's own two ends, which
  are a few blocks apart, and a road crossing a north-south channel almost square rounds to a north-south run: the banks
  were then searched *up* the channel, into the wide sheet that opens north of it (536 columns at z -3560), instead of
  across it. `RoadPlan.cut` reads both axes now and `pick` takes the narrower standing reading. **The check:** the same
  two pins again - `6398 -3654` to `6481 -3655` is the short one on the screenshots - and the chat should say `2 sections`
  with a span of about forty columns rather than nothing at all. If it still refuses, the next thing to read is `dry()`
  itself: the reading at 6471, -3645 that walks west across the channel should find the west bank at about 6420.
- **The crossing fix works, and the deck it planned was missing - fixed in `98e397cd`, unrun.** `pin 6398 -3654 8229
  -3654` planned and laid three sections, and the log's span is `6668, -3799 to 6668, -3748, deck 195`: fifty-one
  columns, the ford's own size, so nothing about the width was wrong. The pass stood the two abutments and no middles.
  Read out of the save at x 6668, the oak ends sit at z -3807..-3799 and -3748..-3740 and everything between them is
  water at 188-192, with the road's paving stopping at each abutment: `bridgePlan` walked the deck from the near bank
  towards the low coordinate only, so a span running the other way (bank at -3799, far bank at -3748, southwards) ran
  out at its first step. The gap is read from both ends now and the middles laid in the span's own direction, turned
  about for the other heading. **The check:** `/tmroad forget` on this road, then the same pin again - the sweep clears
  the two old ends, so the span is stood from scratch - and the deck should be planks and pillars from bank to bank,
  with `BRIDGE done in 10 steps` instead of 3 (two ends and seven middles for 51 columns). If the deck comes out
  but the pieces sit off the band or a piece short, the rotation the other way is what to look at:
  `Rotation.CLOCKWISE_90` for a southward span's middles and `CLOCKWISE_180` for an eastward one.
- **The ground already laid under water stays.** Forgetting a road clears its notes, not its blocks; the causeway has to be
  filled in by hand or the new road laid beside it.
- **No restart has been tested at all.** `road_plans.dat` has never been written and read back in a world. The check is one
  start: the log line, then `/tmroad forget` while standing on a road laid before the stop, then the command again.
- **A road planned twice stood twice - fixed, unrun.** The old forest road to the far side of the river east of Mirkwood
  was planned at 11818, -3801 and again at 11824, -3851; both plans were live after the restart and both laid at once,
  seven sections each (the log at 04:52 names both and at 04:53 shows both stepping "since the pass was last picked up").
  Two causes: `/tmroad forget` cleared the note of the section at the hand only, leaving the other six to be resumed, and
  a restored plan is in `ROUTES`, so `RoadCorridor` began it on a chunk load. Now `/tmroad forget` drops the whole road
  (every section whose id begins with it, from the passes, the list and `road_plans`) and a planned section with no note
  is never begun by the world - it waits for a command, while a road begun and unfinished still resumes. **The check on
  the existing mess:** stand near the old road and forget twice, once per road - each reply names the road and says how
  many sections went - then delete the regions and pin once;   nothing else should lay. Then restart and confirm no planned
  road begins by itself before a command is given.
- **A channel was crossed twice, and the walk will not dip in and out again - fixed in `ee907452`, unrun.** The same road's single clean plan
  (one plan, one pass per section, 05:07) still held two spans over one channel: `bridge_1` 11759, -3882 to 11710, -3882
  and `bridge_2` 11739, -3908 to 11685, -3908, joined by `_2` running *east* from 11694, -3882 to 11755, -3908 - a
  hairpin, and what looked like two roads and two bridges were the plan's own doubled crossing (the save has decks at
  z -3885..-3879 and z -3911..-3905, no third plan). The lane walk priced water per sixteen-block step, so a dip into the
  channel's edge and back out was cheap. It now keeps the count of dry lanes since the water in its own state and prices
  water met inside `DRY_AFTER_CROSSING` (4 lanes) at `CROSS_AGAIN` on top of the toll. **The check:** `/tmroad forget`,
  then the same build again - the plan should name *one* span over that channel instead of two, and no section should
  run east between two spans. The old decks stay standing: the sweep only clears timber inside a span's own box, so
  clear the ground at 11680..11760, -3920..-3870 before judging what the new one looks like. A port of the walk over a
  channel with an island in it takes one run under the new rule and two under the old; the drawing itself has not been
  re-planned. **And the probe's own doubled crossing is fixed, off the drawing only, 19 November.** `6300, -3580` to
  `6800, -3580` planned a 45-wide span at 6418, -3612, a section running back west to 6383, -3585 and a 56-wide span at
  6399, -3585 over the same water. A trace of the walk showed why: its readings are sixteen blocks apart, and between two
  of them it stepped two lanes onto the one dry block at 6441, -3580, on the channel's ragged edge, and back into the
  lane beside it. Both readings were dry and nine dry blocks apart, so neither `DRY_AFTER_CROSSING` nor the bank margin
  could see the water, while the staircase the plan is really read along went through it twice - and because a span's
  banks are read along one row, the first span ran on past the block the line left the water at, so the next section
  began beyond it and ran back. A plan now records that its line leaves water and meets water again inside
  `DRY_AFTER_CROSSING` lanes, and `RoadPlan.of` walks that leg a second time with a lane change refused on every step
  that leaves water: a straight crossing, on the lane the road reached the bank on. The first walk is untouched, so a
  leg whose line was sound plans the same line it did. **Probed:** that leg is three sections with one 45-wide span at
  6424, -3627 (deck 188) and no section running back, and every other leg probed - the roads in `Roads.NETWORK`, the 6398, -3654 pin and the 6420, -3560 bank leg - are byte for byte what they were, so no road already
  laid moves. **Not run in a world:** this is a planning change and nothing has laid it; the next fresh world is where
  the one-span crossing shows.
- **The laid network is in the code, and the test world is no longer the only place it exists.** `Roads.NETWORK` names
  eleven roads, each as the two ends it was pinned between and at the three-wide track, planned from the drawing when
  the class loads: Gundabad's road (5578, -6769 to 8583, -3617), the old forest road east of Mirkwood to Glóin's camp
  (11813, -3901 to 8229, -3654, five sections with spans at 11649, -4080 and 8551, -3626), the four legs of the vale
  and the high pass (4515, -2446 to 4705, -3169; 4528, -2541 to 4624, -2480; 4776, -3063 to 4684, -3050; 4819, -2887
  to 4647, -3315), the wood ruin's nine-block connector (4787, -3059 to 4778, -3059), Rivendell to the meeting plaza
  and the plaza on to Glóin's camp (5105, -3413 to 5605, -3622; 5606, -3622 to 8229, -3654), Rivendell to Elladan's
  camp (5200, -3033 to 4647, -3315) and the short leg at Rivendell's south gate (5111, -3399 to 5072, -3221), with the
  ids their pins were given, so the geometry in a fresh world is the geometry in the test world. `Roads.planned` is
  what tells a session plan from a named road now; a named road is begun by any chunk of its ground that loads, as the
  walked network was. **What to check on the fresh world:** the start log should carry a `Road plan <id>: …` line for
  each section before the world is entered, and the roads should lay themselves as the ground comes in - two bridges
  on the old forest road and none on the high pass legs. That the roads cover the same destinations as the twenty-one
  walked routes is not a guess: the owner read the two lists against each other and signed it off, so nothing from the
  old network is still owed. **Re-pinned on 6 December 2026:** the four high-pass legs' crag ends are the tunnel mouths now -
  4,476, -2,443; 4,584, -2,477; 4,524, -2,395; 4,649, -3,047 - so the four ends in this line are the ones the legs
  were planned from then, and `Roads` names the mouth blocks.
- **Road Test 2 laid nothing, and the reason is where the roads are.** The fresh world was entered at Rivendell
  (raised at 5200..5753 x, -3370..-2859 z) and left there: the old forest road runs 8229, -3654 to 11813, -3901 and the
  high pass legs sit at 4515..4819 x, so the nearest road line to the city's west edge is 380 blocks away, and the
  corridor begins a road only from a chunk of its own recorded line. Nothing refused and nothing errored - the logs had
  no road line in them beyond `Roads: 11 planned sections read back from the save`, and that line was the old world's.
  The save's ground agrees: besides Rivendell's own bands, only a narrow strip at x ~4790 for z -2880..-3312 has real
  chunks, the rest of the arda map along the roads has never been generated, and the old forest road has no region file
  at all past its west end. Two lines of instrumentation were added so the next start cannot be ambiguous: the start
  says `Roads: <n> sections in hand, <m> read back from the save`, and each pass says `Road <id>: begun from the ground
  at <x>, <z>`. **The rule is now the player as well as the chunk:** once a second `RoadCorridor.look` begins every road
  a player stands within 32 blocks of the line of, from where they are, so a road no longer waits for a chunk that has
  already loaded once; a road the ground refused is kept refused for the run (`RoadCommands.REFUSED`) rather than
  re-searched every second, and forgetting it clears that. **What to check:** launch, go to 4819, -2887 (Barachen's camp,
  the one place the ground is generated that G's line touches) or anywhere within 32 blocks of a leg's line and read the
  log - a `begun from the ground` line means the corridor found it and the road is laying, or refused with a reason in
  the chat within 128 blocks. Nothing at all in the log within 32 blocks of a road means neither path is seeing it.
- **A leg that runs beside a river stepped inland instead of refusing - fixed and planned offline, 19 November.**
  Reading the water a block at a time meant a leg along a bank was measured at the pool its own entry stood in: planning
  6420, -3560 to 6600, -3560, both ends inside the mountains' wide bend, refused with `the water at 6420, -3560 is 110
  columns wide, past the 96 this will bridge`. A refused leg is now walked a second time with the bank priced - a dry
  lane within `BANK_MARGIN` (3 lanes, 48 blocks) of drawn water costs `BANK_COST` (400) a step, so the line steps inland
  along the bank - and water at a leg's own two ends is the bank rather than a crossing, so a pin in the shallows begins
  on the first dry block of its own line. Only the second walk pays for the margin, so every leg that planned before
  plans the same line now. **Planned against the drawing with `tools/roadprobe`, no world:** that leg now plans one
  section, 6436, -3576 to 6589, -3560 - the pin in the water, the road beginning sixteen blocks inland of it; the
  signed-off geometry is unchanged, `11813, -3901` to `8229, -3654` still spanning at 11649, -4080 (52 wide, deck 170)
  and 8551, -3626 (46, deck 188), and `6398, -3654` to `8229, -3654` still spanning 52 at 6668, deck 195, which are the
  numbers the test world laid; a line that is water from end to end still refuses. **Not run in a world:** nothing has
  laid one of these roads, so what the pass makes of a section that begins on a bank rather than at the pin is
  unverified. **The instrument:** `tools/roadprobe` plans a leg against `ArdaMap` alone - no chunk, no world, no client -
  with `./gradlew -I tools/roadprobe.gradle roadProbe -PprobeArgs="leg WILD <x1> <z1> <x2> <z2>"`, and `sample`/`along`
  print what the drawing gives a column or a line of them. `marks` plans the same leg and prints the block of every
  bend it recorded, which is what a laid road's own `approach` in `roads.dat` is compared against.
- **`plan` is a look, not a plan.** Nothing is written to `road_plans` by it, so a road surveyed before a restart has to be
  surveyed again.
- **Untimed.** The planner reads one sample per lane per step and now every block of the chosen line; nothing has measured
  a long leg on a live server, and a four-thousand-block pin is the one to try.

## 17 November 2026 - the halls, the marks' switch, and the south edge

Four commits on `main`, none pushed: `067ae6cd`, `a0e8b645`, `56fba972`, `4b66b978`. Every one of them compiled
(`./gradlew compileJava -x createMinecraftArtifacts`); only the halls have been seen in a world.

**The mustering halls are pinned in their towns and raise themselves.** The three `faction_hall_*` worldgen definitions
are gone, with the twelve generated files (`structure`, `structure_set`, `template_pool`, `has_structure`), because one
hall per alliance for a dozen towns to come stood in a field before the town that owns it existed; the templates stay in
`data/tolkienmobs/structure/`. `/tmpin hall add|remove <town>` pins one where the caller stands - key `hall:<town>`,
template from the town's alliance (`tolkienmobs:faction_hall_west` for all three towns so far), towns suggested from
`Places.towns()`: hobbiton, bree, rivendell - and `TownHalls.raise` stands it: ground course in the block the builder
stood on, the box's chunks asked for, the template's own blocks as the guard against laying a second. It waits for its
town, because a town's pass lays, clears and dresses the ground a hall stood early would be taken away with:
`TownHalls.waits` asks `Hobbiton.complete` (the village's note) and `CityCommands.complete` (the valley's marker at its
last band). Three hands raise it - the end of the village's own pass, before its folk are stood; the next start in a
world whose town already stands; and the pin command itself, which says in its reply whether the hall is standing or
waiting. **Seen in game:** Hobbiton's hall stood at the pin in the owner's `Progress Check 1` world and he called it
perfect - the seat, the height and the front as the template was cut are all right, so it stays unturned. The pin it was
taken at is now the permanent one: **-529, 101, -74**, read back out of that world's `pins.dat` and written into
`Pins.SOURCE` under `TownHalls.key("hobbiton")`, so every world gets the Shire's hall without it being pinned again.

**The marks the world draws answer to one switch, which now ships on.** `questBadge` gates both the scroll over a
turn-in giver's head and `BoardMarks`' green mark over the notice boards, and defaults `true` where it defaulted
`false`; a plate's own mark is never touched by it, so a player who clears the world of marks still reads what is in
front of him. An existing config file that says `false` keeps its answer. **Seen in game:** the owner looked at the
marks and the icons are perfect - nine of them, the inks and the shapes both - so nothing about the art, the font, the
sizes or the seat moves from here; the badge's place over a head and the board mark's lift drew no complaint either and
are kept as they are.

**The Carrock - cut, trimmed and stood by the world.** The rock the owner shaped in the Anduin, boxed by
four ammolite markers in the `Arda` save's overworld (all at y 36 in the river: x 16694..16735, z 5627..5711), is cut to
`data/tolkienmobs/structure/carrock/`: three 48-cube pieces and a `carrock.parts` table, **42 x 57 x 85**, air, the
river's water and the markers all dropped. Seen standing at the pin, the first cut also carried the ground it was boxed
through - a plate six blocks deep or less, coming out of the water at the south end as **three tongues of bare dirt** -
so every column whose highest block stood at or under that plate's top (y 5) was cut away: 2,860 blocks in 1,189
columns, nothing above them touched, the rock's foot left whole, and the spruce's fourteen hanging leaf columns kept.
The pieces now hold **36,079 blocks in ten kinds**. `Carrock` holds the one name (`carrock`), the size and the anchor -
**its low north-west corner** - and `Pins.SOURCE` now carries that corner for this world: **8307, 187, -4165**, the block
`/tmcut place carrock 8307 187 -4165` is given. **It stands itself now:** `Carrock.autospawn` runs in `MilestoneHandler`
with the gate, the keep and the cave, reads that pin, lays the three pieces from it and writes a note beside the cut in
the save's folder - dimension, corner and the table's fingerprint - so every later start leaves it alone. A world whose
note is missing or whose pin has moved is laid again rather than cut about, since the pieces carry no air. **And it is
bedded into the river:** `Carrock.seat` reads down every column that carries one of the build's own blocks on its base
course, counts the water under it, and fills that water with plain stone only when the read ends on ground - a column
already standing on stone, or hanging over a cave or open air, is left alone. It runs with the autospawn and on every
start after it, so a world that has held the rock since before there was a bed gets one next time it comes up. **Open:** the
rock has not been seen standing from this pass - the first start after this ships is the check, and the pin's
`_stands.txt` beside `cuts/carrock/` is where that start leaves its word.

**The Shire's south cliff.** The drape never cut outside a deck, and a village at the foot of its own country read that
rule as an eleven-block cliff along its south edge (`Progress Check 1`, x -430..-438, z -45: village ground 97-98,
country 108-109). `Dressing.BANK_BLOCKS` (3) now cuts a bank that stands three blocks or more over the build's own
floor, to the same join every other column gets, while the shallow grooves round a city's open faces stay as they were.
`Hobbiton.DRESS_VERSION` is 2, so the village re-raises and re-dresses on the next start. The full note is in *The Shire
map* below.

### Still open from today

- **Bree's hall.** `bree` is a town in the catalogue with no build of its own, so `waits` has nothing to wait for and a
  hall pinned there stands straight away - and would be laid over whenever Bree is built. Give Bree a build and a
  completion answer before pinning one there.
- **The south edge and the joins are seen, 21 November.** The owner walked the village in `Work Verification` - raised
  on the world's start, before the portal was used - and called it right: the cliff at x -430..-438, z -45, the
  rerouted river, the two joins and the drape reading a wooded cut all stand in a world made after the mask edit.
  Nothing from the Shire is owed.

## The Shire map - cut 15 November, placed 16 November 2026

**Where it stands.** The build is cut and in a test world at pin **(-700, 87, -512)**; `place`, `clear` and `drape`
have all three been run on it, and since 20 November every world raises it on its first start with no command typed.
The river is now **rerouted round the west of it, a branch drawn out of its south mouth, and the two brought
together in a Y south of the village** (16 November - see below); the mask change needs a world made
after it. What has still not been seen in a world is any of the river work, or the drape reading a village's outline
from under its trees.

**The pass, in order** (a cut lives in `<save>/tolkienmobs/cuts/<name>/`, or in the jar beside the city's):

    cp -r run/hobbiton_art "<save>/tolkienmobs/cuts/hobbiton"
    /tmcut table hobbiton                  (143 pieces over 2 bands, x 0..550, z 0..467, y 0..89)
    /tmcut place hobbiton -700 87 -512
    /tmcut clear hobbiton -700 87 -512
    /tmcut drape hobbiton -700 87 -512

Anything drawn in `rivers.png` only reaches chunks generated **after** the edit, so a world that already holds the old
course has to be replaced to see the reroute - and `drape` must run after `clear` in that new world, or its outline is
the cut buried in Arda's ground.

**What each word does.** `place` lays the pieces from the cut's own low corner, no rotation. `clear` takes two bites:
everything above the cut's top comes off, then every position the cut leaves empty between its top and its bottom has
the country taken out, so Arda's stone under the canopies and the gravel in the old bed go. `drape` is the city's own
pass, generalised: it settles the ring outside the footprint to the build's outline, easing back over
`Dressing.DRAPE_REACH` (32) blocks, and leaves water at the edge alone where it is the build's outflow.

**The drape's two guards, and the deck line.** `OUTLET_LIFT` (24, water at the build's edge that is outflow) is the
city's and reads aright for the village. `DECK_LIFT` (2, a floor tile over the planted corner) did not: the village's
floor is sixteen blocks over its base, so nothing outside its walls was ever read as a deck and the whole ring was
settled to the tops of the walls. That is fixed by the cut saying what its own floor is - a `deck 16` line in
`hobbiton.parts` - and the drape taking the number from the cut, with the city's two kept as the answer for a cut that
says nothing. The straight band down the south edge's water was seen in game and is not the village's wall: the drape
works there.

**The south edge's cliff - 17 November, fixed but unseen.** Read out of the owner's `Progress Check 1` world rather than
seen: at x -430..-438 the last row of the footprint (z -45) has the village's own ground at 97-98 and the drawn country
at 108-109 on the other side, so the boundary is an eleven-block raw face - the wall photographed from (-504, 101, -46).
It is the deck rule read the other way round: the drape never cuts outside a deck because cutting round a face the build
leaves open trenches the country, and a village that sits *below* its own country gets a cliff from the same rule.
`Dressing.BANK_BLOCKS` (3) now separates the two - a column standing three blocks or more over the build's own floor is
dressed like every other column, cut to the join at the wall and eased back over the reach, while a groove of a block or
two round a city's open faces is left alone, and nothing at or below the floor is cut. `Hobbiton.DRESS_VERSION` is 2, so
the next start re-raises and re-dresses the village; **nothing has seen the new rule run**, and the village's own walls
(stone-brick faces at y 114 over paving at 100, x -518..-525) are build, not ground, and are untouched by it.

**21 November:** the village was walked whole and this was not called out again; kept as the record of what the
drape does inside a footprint rather than as work owed.

**What has been checked, and what has not.** Every step compiled (`./gradlew compileJava -x createMinecraftArtifacts`)
and the mask work was measured against the game's own 30% water threshold. None of that round had been run in a world
when it was written. **21 November it was:** the owner walked `Work Verification`, the village raised on the world's
start before the portal was used, and found it right - joins, south edge and wooded drape with it.

**The cut.** The player's own map `Hobbiton_Divici` is a hand-built Shire in its overworld, marked by four ammolite
blocks at (‑456, 6, 276), (94, 6, 276), (‑456, 6, 743) and (94, 6, 743): **551 × 468 across, base y 6, content y 8…95**,
palette vanilla throughout - 148 names, no modded blocks - so nothing had to be remapped. It is cut whole into
`run/hobbiton_art`: 143 pieces of 48-cube plus `hobbiton.parts`, 14 MB, every block kept except the four markers
(`cut_world.py --without tolkienmobs:block_ammolite`), verified block for block against a separate count of the world -
5,079,392 distinct positions on both sides - and rendered top-down to confirm the village, the pond and the field strips
came across whole.

**The height.** The Shire stands at **y 102** where the build goes, not the 68 its cells are painted at: read in game at
(-631, -436) the bank is grass at 102. Measured against the drawn channel's own water - 96 there - the pin is **(-700,
87, -512)**: the build's water sits 9 over its base so it lands at 96, level with the channel, and its grass line (16
over its base) at **103, one block over the bank**. Footprint x -700…-149, z -512…-45.

**The river - rerouted west, the branch cut, and a Y south of the village.** Drawn 16 November into `rivers.png`,
measured against the game's own 30% water threshold, and the picture of it is `run/river_reroute/shire_y_interpretation.png`
with the script that made it beside it (`shire_y_plan.py`). What it does:

- **The bypass.** The drawn channel used to cross the footprint's north-west corner - its east bank at x -584 at
  z -472, inside by 116 - and leave by the west wall at z -190. It is now slid west there: the channel is cut at z -600
  and redrawn as a bend west to x -744 by z -404, easing back to its own course at z -204, so its east bank stands 20
  to 28 blocks clear of the wall over the whole crossing and 4 at the mouth, where the water is meant to meet it. The
  west arm of the village's river comes out at z -203..-176 against water at 95-96 - the join the pin was chosen for.
- **The branch.** From the south mouth (28 wide at x -234..-178, water 96, bed 86) a channel runs south-west along
  `(-206,-46) (-230,-6) (-270,40) (-320,80) (-380,112) (-450,140) (-520,165) (-590,190) (-652,212) (-712,232)
  (-770,246)`: **56 wide at the wall narrowing to 36** at the fork, one block of fall per 40 of run.
- **The Y.** The drawn river stopped dead at z 40 (water 80), so it is carried on south from its own end and the two
  meet at **(-770, 246)**, water 80-81, and run on as one channel south-west down the vale - 76 at z 300, 70 by z 400 -
  into the head of the bay at about (-1000, 508), where the heightmap is sea from (-910, 340) west.

**Why the branch needs code.** The village's water is 96 and the country straight outside its south wall is drawn at
105…113 (the drape settles the ring at the mouth back to 96-98, then the hillside is the drawing's). A drawn river's
water is laid at the ground, so a branch drawn there would stand thirteen blocks over the village's own water and the
south arm would end against its own wall under it. So the branch is the one drawn channel whose level is not the
drawing's: `ArdaMap.SHIRE_WATER` (96, the village's own - base 87 plus the nine its water stands at) less one block per
`SHIRE_GRADE` (40) of run along its course, read for any column within `SHIRE_REACH` (64) of that course and taken as a
minimum in `drawnWater`, so nothing outside the branch moves. Everything else follows from that number: the bed is cut
under the surface (85 at the wall, 78 at the fork), so the branch is a gorge thirteen deep at the wall that opens to two
at the fork, and the ground beside it is graded against the water that is really there.

**The fall at the corner is deliberate.** The ground west of the channel is 5-9 blocks over the channel's own line, so
the bypass's water is up to 7 over the river it leaves at z -600; the game's 24-block level reach cuts that into a short
chute at the corner, north of the build and out of the village's sight, and everything downstream of it descends
properly. Accepted when the route was chosen.

**The bar across the mouth - fixed in the drape, 16 November.** The save showed four to six blocks of land lying across
the water where the village's west arm meets the drawn channel. The mouth itself was left open on purpose - a pass that
fills the ground over a build's outflow dams it - but the ring's columns in front of a mouth clamp to the mouth's own
column, so every one of them read as water and was left alone with it, and the country's own bank stood eight blocks
out. `Dressing.openMouth` now takes the ring's ground out at a mouth: down to `CityCommands.MOUTH_DEPTH` (3) under the
water's top where the ground stands over that bed, and untouched where the column is already the drawn river, so the join
is the drawing's channel meeting the build's rather than a trench dug through the river to reach it.

**The gap in the water - filled by the same cut, 16 November.** The bar went, and left the bed behind it: the mouth's
water stands in the build, the drawing's channel stands in the ring, and between them lay a strip three blocks deep with no
water in it at all, so the branch came out of the north mouth and stopped. `openMouth` fills what it takes out back up to
the level the mouth carries the water out at - never higher, so the fill cannot stand as a wall of water over the country
- and the city's water and the drawing's are one sheet across it. **This is a drape change, not a world change: `/tmcut
drape hobbiton -700 87 -512` again in the existing world clears the bar and fills the strip.**

**The river's banks - a valley instead of a slot, every drawn river, 16 November.** The save showed the Shire's branch
as a canal in a trench: its bed is cut under water the code reads from the village, and nothing was ever told to bring the
hillside down to it, because a drawn river normally stands at the height of the ground it is drawn on and its banks are the
country. That is only true where the channel's level is the drawing's own, though: the same trench is cut wherever the
mountain mask lifts the ground over a river, and by the same cause. So `ArdaMap.riverBank` is the other half of every such
cut - the dale's `daleBank` with the water's own edge taken out of it.

It is a raster of the whole map, grown out from every cell the drawing marks as river water (lakes aside: their shore has
`SHORE_CUT` of its own) one cell at a time, seeded at water + 1 and rising `RIVER_STEEP_MIN`…`RIVER_STEEP_MAX` (3…16
blocks a cell, a third of a block to two per block of run) until the ground beside it is the country's own again, never
further than `RIVER_BANK` (192) out. One rate could not serve both ends: at a half a block per block a valley fifty deep
wants a hundred blocks of run, and a channel the mask has lifted two hundred blocks of ground over wants four hundred, so
the reach would either leave a face standing at its own rim or bite a quarter of a cell into every river in the world. The
rate is read per channel instead - the tallest country `RIVER_SAMPLE` (96) blocks round the water, less the water, divided
by the reach, held between the two - and rounded up, so the wall always reaches the country before the raster ends. Read
between cells like the dale's bank, with `RIVER_ROLL` (2) of roll faded by how much the valley actually takes off the
column, so a bank it shaves by a block keeps its edge.

The dale's water is left to the dale: `buildRiverBanks` seeds nothing where `ArdaMasks.daleRun` reaches, and where the two
rasters overlap the lower wins, so the Bruinen is graded once, by `DALE_RISE` toward `DALE_BANK`, and the Shire's branch
is graded by this pass alone - `shireBank` and its `SHIRE_SHELF`/`SHIRE_SHOULDER`/`SHIRE_BANK`/`SHIRE_ROLL` are gone, and
the `SHIRE_WATER`/`SHIRE_GRADE`/`SHIRE_REACH` level rule is untouched.

Measured on the drawn ground against the ceiling. The branch: at z 40 the ground comes down from 108 at x -380 to 94
beside water of 93…96 and climbs back to 105 by x -220; at z 140 from 112 to 89 and back to 104 by x -260. An ordinary
drawn river, at z -560 and z -620 west of the build, is untouched: the ceiling stands 1…10 blocks over the country along
the whole of both banks, so nothing is graded. The deepest lift over river water in the world - 204 blocks, at (15840,
7616) - is cut into a valley and closes to within a dozen blocks of the 285…301 country at the raster's rim. **This is
world generation: it needs chunks made after it.**

**The village stands itself, and the towns have names, 16 November.** The Shire was three commands a hand had to type
in the right order, with a world rebuilt in between if the river had moved - which is how a build is tested and no way
to ship one. `Hobbiton.autospawn` raises it on the first start of a world, from the cut shipped in the jar at
`data/tolkienmobs/structure/hobbiton/` (143 pieces and the table, fourteen megabytes beside the city's), at
`ArdaMap.hobbitonPlan()`: the cut laid, the country cleared out of it, and the ring dressed, a band of columns and a
few pieces a tick, because seven hundred blocks of ring in one call is a stall at the exact moment a player is waiting.
The dressing is the city's own `Dressing` job, stepped by the village - a second drape rule for a second build is how a
country ends up with two ideas about where a wall stops. A note beside the cut (`_stands.txt`) is what says the village
is up, and it says *what* stood it as well as where: the cut's own fingerprint (its piece count and a CRC of its table,
`143-fe676c68` as shipped - the table lists every piece, its corner and its size and the `deck` line, so a re-cut, a moved
piece or another floor all read differently, and the whole answer costs a few hundred bytes at a start rather than the
fourteen megabytes of the pieces), a `DRESS_VERSION` a hand bumps when the drape's rules move, and seven probes of the
ground: the top of a column and the block it stands on. A start that finds the print or the version changed raises the village again,
so a re-cut and a ring fixed in code now reach a world that already holds a village instead of only worlds made after
them; a start that finds most of the probes moved raises it too, which is what catches chunks trimmed or a world replaced under
the note; a column counts as moved when its top has moved more than six blocks or the block it stands on is not the block
the note wrote, and most of the seven have to have moved, so one grown tree or one trampled grass block does not cost a
village. The probes read only chunks the level already holds - asking the level for one would generate it on the
start-up thread, the thing this whole pass exists to avoid - so a start that holds none leaves the question to the first
tick somebody is near enough to make it free. The three commands still work and are still the way to re-cut
one.

**The village's own folk, and the hill they stand on, 16 November.** The chunks under the village are the Shire's, so the
game populated them as they were generated - on ground the pass then cleared and laid again. The first raises paid for
that: **eighteen** `Hobbit hit the ground too hard` deaths in one of them, bodies falling with the hill they stood on. A
spawn *rule* is the wrong gate there, because a chunk-generation spawn is finalised before it has a position: the body is
refused as it joins the level instead, while the pass holds the footprint, which is the first moment both the body and its
ground are known. With that gate the same raise logs **no deaths at all**, and runs a little quicker for not carrying
them - 920 ticks (46.0 s), against 1242 (62.1 s) on the run before. Once the ground has settled, `Hobbiton.inhabit`
stands a deliberate handful: **eight** of the Shire's own folk, on columns whose top is within a block of the cut's own
deck with room to stand and something to stand on, so roofs, tree crowns and the hillside outside the walls are passed
over. They are persistent, so a player who comes back finds the same village, and a village raised again over itself is
topped up rather than doubled. The line that says so is part of the measurement: `8 of the Shire's folk are standing in
the village at -700, 87, -512, 0 were there already`.

**The village's folk are somebody, 16 November.** The old pack's clone database holds twenty-two hobbits and fifteen
skins under `customskins/hobbits`; thirteen of those are modern 64x64 art that sits on this model (the two legacy 64x32
ones are left out rather than drawn wrong), so the village now keeps thirteen, one per face. Each is stood with a name
taken from the pack - Belba Butcher, Gararic Rumblebelly, Gomatrudis Proudmead, Ingunde Silentfoot, Isembard Underlake,
Leufroy Swiftfoot, Marcus Hairyfoot, Nick Greenhill, Godomar Barrowes, Amanda Brockhouse, Melissa Headstrong,
Regnetrudis Fallohide, and Hal Cotton, the one name that is ours because the pack's seventh male body has a skin and no
name on it. The name is what finds the face: `HobbitRender` already asks for `middle-earth/<slug>.png` for any named
hobbit, the same rule the tall folk are drawn by, so the thirteen files were copied in beside Frodo's and Bilbo's and no
renderer changed. A name already in the village is not stood twice, so a village raised again over itself keeps its
people. The line now says who: `13 of the Shire's folk are standing in the village at -700, 87, -512, 0 were there
already - Amanda Brockhouse, ...`.

The water out of the village is no longer a rule named after the Shire. `ArdaMap.Channel` is a drawn channel whose level
is a *build's*: the level it leaves at, the grade it falls at, the reach of its corridor and the course the mask drew,
one entry per place, with the village's level read as its pin plus the nine its water stands over it. A second build
with a channel out of it is one more entry and no new code. The Shire's own levels are unchanged: 96 at the wall, one
block in forty of run, 80 at the Y.

The towns are `Places.TOWNS` - Hobbiton, Bree and Rivendell - and a sign board now cycles only those the world has
actually stood, instead of every planted name in the catalogue including barrows and a scout's fire. Rivendell and
Hobbiton are stood at their pins on the first start (`Places.standTowns`), with a `TOWN_RADIUS` of 280 rather than a
camp's 32, so walking into either from any road announces it. **Bree has a catalogue entry, a name and a place among the
towns, and no ground yet** - the first thing it needs is a build and a pin.

`/tmriver at` and `/tmriver along <from> <to> [step]` print what the drawing and the grading make of a column or of a
line of them - ground, water, the valley's ceiling, and how much the valley takes off - read out of `ArdaMap` itself
rather than re-derived in a script. That is the instrument for the next round of tuning, and for the rivers the owner
walks past as the map goes on.

**What the rise costs, measured, 16 November.** A dedicated server on a fresh level, nothing else running, the pass
asked to raise the village with nobody in the world: **1326 chunks of ground** under the 551x468 footprint, asked for
two at a time on tickets and waited for over 1996 ticks; **143 pieces laid in 9.8 s** (68.6 ms a piece, worst 349 ms);
**1290 bands of 200 columns cleared - 257,868 columns and 1.99 million blocks - in 9.5 s**; **701 dress steps in 3.3 s**;
the whole pass about 60 s of wall clock over 1200 ticks against a 5 ms budget. Three ways of doing it were measured and
thrown out. `setChunkForced` on every chunk in one tick generated all 1326 on the server thread and held a tick for
**49 s**. `ServerChunkCache.getChunkFuture` is worse than it sounds - it parks the main thread on the worker pool
(`BlockableEventLoop.managedBlock`) and held a tick for the watchdog's full **60 s**. Laying the cut with the plain
`2` flags ran a shape update per block, which asked the level for the neighbour chunk each time: **11 s** of laying.
The one long tick that is left is **43.2 s**, the game finishing the 1326 newly generated chunks' sections and light in
one go - the same 43 s that used to land in the first piece of the cut (`hobbiton_0_0_0.nbt`, 42.3 s). It was paid in
one tick because the whole region had been generated before anything was written into it, and the drain is the
engine's. The pass now asks for a chunk and takes it in the same tick, a chunk at a time, so nothing is ever pending
for the region as a whole. **That shape is measured now, 16 November, and it holds.** `raiseShireOnStart` in the mod's
server settings takes the gate off at start, and `tools/raise_shire.sh` boots a level of its own with the switch set,
waits for the line, prints the numbers and puts `server.properties` and the config back afterwards. On a fresh level
with **nobody online** the village stood in **1200 ticks (60.0 s)**, and 1210 (60.5 s) on the run before it: a warm
build, 1326 chunks of ground, 143 pieces, 1290 bands and 701 dress steps, and no tick went near the sixty-second
watchdog. That is the run that was missing, and
it is one command away from being repeated.

**The switch is on by default now, 20 November.** The portal out of the overworld opens on the village's own crossing,
(-470, 97, -123), which is inside the footprint the pass clears - x -700..-149 by z -512..-44 - so a village raised by
an arrival is a village that takes the traveller's doorway with it: the pass begins on the first tick after the crossing
is used and the ammolite doorway is gone about ten seconds later. Raised at the start it stands about a minute into a
fresh world, before anybody can walk through to it. **And a start is exactly when a server is empty**, so the pass lifts
the server's own `pause-when-empty-seconds` while it runs and puts it back when the village stands: measured on a fresh
level with the property at 5 s and nobody online, the log reads `Server empty for 5 seconds, pausing` part way through
and the pass never takes another step - the paused branch of `MinecraftServer.tickServer` returns before the tick event
and before the level's own tick, so there is nothing for the pass to be woken by. The lift is
`DedicatedServer.setPauseWhenEmptySeconds(0)` for the pass's length, given back on the pass finishing, on an unreadable
cut and on the server stopping with the pass half done, so `server.properties` is written twice and ends as it began. A
server killed outright mid-pass keeps the zero, which costs it its idle pause and nothing else - as it keeps the level's
forced-chunk tickets until the next start re-runs the pass.

A world that sets `raiseShireOnStart = false` keeps the older rule: the village is raised only while somebody is within
`REACH` 192 of it, so the chunks are in a view, ticking and being finished as the player arrives. `/hobbiton raise`
still asks for it at any time in either world, and a world that already holds the village is left alone. **Not seen in a
client session**: whether the deck, the mouths and the ring look right is still a walk to Hobbiton, and 60 s is wall
clock on a warm build, not a bound on a cold one. The pass keeps its own tick count, because the measurement is the line
that says it stands.

**The two town roads are in the network, and a leg lays up to the town that is still going up.** The Shire to Bree
and Bree on to Rivendell are both in `Roads.NETWORK`, and `Progress Check 4` is why they could not simply be laid:
the Shire's stretch arriving at the village (`..._2`) was begun at 11:23 on 22 November while the village was still
rising and never reported laid, and the Bree leg's arrival was taken out with Bree's ring nineteen seconds after the
whole 4049-block road reported laid. Holding the whole leg until both towns had written their notes was the first
answer, and it is safe and slow: four thousand blocks of open country none of which the town would ever touch.
`Roads.TOWNS` now names the ground each town is met on, `Roads.hold` answers which end of a *section* arrives there
- a leg over water is a section per span and per dry stretch, and only the arriving one is graded on the town's
ground - and a pass that finds one end held lays from the other, stops `SHORT_OF_TOWN` 40 blocks clear of the town,
and waits at that edge for the town's note. The held stations are kept in the pass's own note, so a restart in the
middle of the wait resumes where it stopped, and the arrival is graded as a second profile from the height the road
stopped at to the town's finished ground. **Not seen in a world: neither leg has been walked with the partial hold,
in this world or a fresh one.**

**What has not been checked.** None of the river work has been seen in a world: the bypass's new bend and its fall, the
branch's valley and its mouth at the wall, the fork, and the merged channel's run to the bay are all unbuilt territory.
A world made before 16 November holds the old course and cannot show any of it. The bar's fix is the one piece that can
be seen in the existing world, by running the drape again.

## The portal between the worlds - built 16 November

The ask, in the owner's words: **a portal made in the overworld puts the traveller in Hobbiton, and the way back puts
them at the overworld's spawn point.** Not the same coordinates on both sides, which is what the portal used to do.

It was one method, as expected. `ArdaPortalBlock.getPortalDestination` used to take the traveller's own x and z as the
crossing in the other world; it now takes a place:

- **overworld to Arda:** the crossing is `ArdaMap.hobbitonGate()` - **(1095, 81, -2528) since 5 December 2026**, the
  block beside the one the owner stood on at the village's crossing inside the Shire the 26 November cut raised by the
  pond (his feet: 1096.7, 81, -2528.35; a doorway is two wide, so it is built on the block west of him and a traveller
  steps out at 1096, 81, -2528.5). It was (-470, 97, -123), the old village's gravel, which the re-base left 2,869
  blocks south-west of the ground that stands - so every traveller out of the overworld arrived at the wrong end of
  the Shire until this moved. The same constant is the circle the Shire's banner is drawn round.
- **Arda to the overworld:** the crossing is the world spawn's block (`ServerLevel.getRespawnData().pos()`), so the
  way home is always the same doorway. Since 5 December 2026 that record names **Arda** - `MilestoneHandler` writes
  it to the Hobbiton crossing, so `/spawn` and a bed-less death land there - and only its block is read here, so the
  overworld end stands at the crossing's own column in the overworld. A bed still overrides the record per player.
- Both ends then do what they always did: a portal standing within 16 blocks of the crossing is used, and if there is
  none one is built and lit on the ground there, so a traveller never arrives somewhere with no way back.

One thing left, and cheap to change when it is next looked at: the arrival doorway is built of ammolite (`buildExit`), so
a doorway that is auto-built inside the Shire looks like the hold's rather than the village's. The second half of this
note is settled - the village is raised at the world's start now, so there is nothing to arrive ahead of.

## The Shire's milestone - built 16 November

The travel stone of the village stands at the paving the owner marked, (-503, 101, -314), in the village's north-east
where the paths meet: `ArdaMap.hobbitonMilestone()`, stood with the hold's stone on every start
(`MilestoneHandler.onServerStarted`). That mark is gravel rather than one of the mod's ammolite markers, so the stone is
tried in the spot and then on top of it, and the paving is not dug up for it. A world older than the stone gets it on its
next start, and one that has it keeps it.

## The river that did not drape - settled, not a fault

The owner pointed at (-265, 98, -72): stepped grass terraces running down into water on the village's north-east, straight
edges and a sand lip - country that was cleared and never settled. It is inside the footprint, not in the ring, and that
is the reason: the drape settles the columns *outside* the cut's box, while inside it the clear takes each column down to
the cut's own floor and leaves it, so any column the cut does not fill - the river corridor running through the north-east
of the village - is left as a staircase beside the water. Settling those columns too is a change to the drape's own rule,
it wants `DRESS_VERSION` bumped so the fix reaches villages that already stand, and it would be re-run over whatever the
river's mouths look like now.

**Settled: it is not a fault.** The owner confirmed the terraces read as the village's own bank rather than as ground
that was missed, so the drape's rule stands as it is - no `DRESS_VERSION` bump, no second pass over the mouths, and
nothing owed at -265, 98, -72. The paragraph above is kept as the reason the rule is what it is.

## The old forest road - history, since re-planned from its two ends

This is the first road the walk laid and called right in game, and its walked form is gone: `Roads.ROUTES` holds no
hand-written route now, and the same road is `tolkienmobs:roads/planned_11813_-3901_8229_-3654` in `Roads.NETWORK`,
planned from its two ends against the drawing. What it laid is worth remembering, because the plan is judged against it:

- **The walked road.** 8231, -3641 to 11842, -3877, three thousand eight hundred blocks, five wide, the hundred and one
  ammolite marks each a bend, graded on halves so the terraces are stairs rather than jumps.
- **Mirkwood.** The road walked up into the canopy until the nine hardened leaves were tagged `minecraft:leaves`
  (`0e5e98fb`); it walks the floor now.
- **The two crossings, as they were stood** - nine-wide decks of `bridge_end`/`bridge_middle` with oak-log piers drawn
  to the bed. These are the old walked bridges; the plan now spans the same rivers at 8551, -3626 (46 wide, deck 188)
  and 11649, -4080 (52 wide, deck 170), which is the geometry a fresh world gets.

| crossing | old route | banks (east → west) | deck | abutments' base | middles' base | water |
| --- | --- | --- | --- | --- | --- | --- |
| Old Ford | `OLD_FORD_BRIDGE` | 8520, -3668 → 8481, -3668 | 189 | 188 | 187 | 186 |
| Forest River | `FOREST_RIVER_BRIDGE` | 11775, -3841 → 11736, -3841 | 169 | 168 | 167 | 167 |

A road already laid keeps its heights, so the old decks stay where they are; `/tmroad forget` at the crossing and its
camp end is still how a leg is re-laid. A span is planned as a `Route.Crossing` from its banks, and a road leaves water
to it within `CROSSING_ACROSS` (12 blocks) of the span's line. `docs/arda-roads.md`, section *Water a road was told
about*, has the design.

## The named bridges - named 23 November, art still to build

A span is the standard bridge's - nine wide, `bridge_end` and `bridge_middle` from the jar's `bridges` folder, oak-log
piers drawn to the bed - unless a block on its water is named in `Roads.BRIDGES`. That table is the whole of how a
crossing gets a bridge of its own: a name for the log, a block on the water, the two piece names and the block the
pieces' own piers are made of.
`Roads.bridge(span)` answers which span covers a named bridge, the way `Roads.water` answers for a column - between the
banks on the span's own axis and within half the deck plus `BRIDGE_LEEWAY` 8 of its line - and it is asked by the ground
rather than by the span's section number, because `_bridge_<n>` counts from the end the plan walked from and moves the
moment the plan meets another river before it. `RoadCommands.pieces` asks it once when the pass reaches the span, so the
plan, the stand and `pillarsColumns` all take the same pair and the same material; the sweep before the pieces are stood
still clears only the five standard woods, because clearing stone out of the box the abutments stand in would take the
bank, and a stone bridge laid twice stands its pieces over the ones already there.

- **Bucklebury** - the span on the road the owner walked from Bree to the Shire, named in the table at 438, -49: the
  section the store calls `planned_480_-6_381_-5_bridge_1`, between banks 456 and 420 on z -49 at deck 65. The drawn
  pair is in the jar, cut from the owner's own build of the Brandywine crossing with the ground taken out (see
  below); its piers are cobblestone walls, which is the support the entry names, and the parapet above the deck is
  stone brick. It was held back while the Shire leg was the mod's and is named now that the crossing is his own
  road's. The pair is 17 + 20 + 17 columns for a thirty-seven-column crossing, so the plan lays both ends and one
  middle with the far abutment over most of it: it stands, but it is not the fit the Brandywine's had.
- **The Last Bridge** - the East-West Road's crossing of the Mitheithel. Its pair is `last_end` and
  `last_middle` in the jar, and its table line went in on 25 November 2026 with no block: the leg that would have
  crossed the river, `planned_4648_-3316_1031_-36`, plans as one dry section against the drawing - *"Nothing on the
  way is water, so nothing is bridged"*, 11:39 on 22 November - and it left the table on 25 November. The entry
  answers no span until the owner names a block on the water his own road crosses there, and its piers are
  cobbled dwarven stone, not the stone bricks this note used to guess.

The **Last Bridge**'s pair is in the jar, so its table line stands it wherever its crossing is named; a bridge
named before its art arrives is the fallback case, where
`pieces` falls back to the standard pair and the log says `the Last Bridge bridge is not in the jar (last_bridge_end
and last_bridge_middle), so its crossing is stood with the standard bridge` once for the pass. The files go in `src/main/resources/data/tolkienmobs/structure/bridges/`, beside
the standard pair, and a piece is named by its leaf name alone wherever it is written down - `RoadPlan`'s
`END_PIECE`, a `Roads.BRIDGES` line, a world's `road_plans.dat` - so `RoadCommands.BRIDGE_PIECES` is the one place a
bridge's path is spelled. A piece is nine columns across - the plan's `HALF`, four either side of the line -
and any length along the span: `bridgePlan` reads each piece's own length and repeats the middle as far as the water
needs. The support has to be a block only the piers are made of, the standard bridge's being oak log under a plank deck,
because a support the deck itself is built from would carry every column of the span to the bed.

**Bucklebury's two pieces, as drawn** (23 November). The owner's cut of the crossing was the right bridge in the
wrong box, so the pair kept for the Shire to Bucklebury road is drawn from it to the four numbers `bridgePlan` holds a
piece to.
`tools/bridge_build.py` writes both files and reads each one back cell for cell; nothing in either is ground, so a
span stands the bridge and nothing else. The cut itself is in this repository's history (`71e6270d`, `a6a7b30a`)
if the drawn pair is not wanted.

- **Nine columns across.** `HALF` 4 either side of the span's line, and the box is the deck edge to edge - the
  cut's seven columns inside an eleven-wide box would have covered `low` to `low + 6` at one bank and `low + 2` to
  `low + 8` at the other, because the near end is stood turned half round and its z is mirrored.
- **The end is seventeen long, the middle twenty.** The end's deck's bank edge sits on local x 0, so the plan's
  first middle begins where the end's deck does. The Shire crossing's fifty-four columns (471 to 418) lay as
  17 + 20 + 17 with nothing open and nothing doubled; the cut's twenty-long end left 454 to 452 as open water.
- **The deck is on the row the road arrives at.** The ends stand at `endBase`, one over the middles'
  `bridgeBase`, so the walked course is row 1 of the end and row 2 of the middle, and both are at `deck`. The
  cut's deck was three courses thick and four rows over the water, which would have stood the bridge two blocks
  proud of the road at both bridgeheads.
- **Only the piers are cobblestone wall.** The parapet is `stone_brick_wall`, because `pillarsColumns` takes the
  lowest support block it finds in each column and draws down from it: a cobblestone parapet running the length of
  the deck would have been found in every column it crossed and drawn to the bed as a curtain of pier under the
  edge of the deck.
- **The piers are on both the end and the middle.** The end's at x 4-5 and 12-13 of its length, the middle's at
  9-10, all on z 0 and 8 under the parapet, so a span of one end, one middle and one end is drawn to the bed at
  five places and a run of middles is propped every twenty columns. The cut's middle carried none, which would
  have left its twenty columns hanging.
- **The bridgehead.** Two stone-brick towers to row 9, spruce plank caps, spruce slab seats and a torch each, with
  the parapet starting clear of them at x 3, so the gate between the towers is five of the nine columns; column
  x 0 is open deck so the road walks straight on.

Not seen in a world: no span has been stood from either piece. The two things the first laying has to answer are
whether the towers read right at the bank and whether the deck meets the road flush at both abutments.


## Quests - chapter two

Eleven pages, 26 to 36, written and wired; **played through page 32** and working. The page table is in
`docs/chapter-two-state.md`. What a session needs:

- **Gundabad's bodies:** Gimli in his own cave east of the gate, on the room's dais (5703, 188, -6676); the captain on
  the throne (5546, 204, -7036) with the wraith three blocks along (5546, 204, -7039) - both placed from
  `ArdaMap.keepThrone()`/`keepThroneWatch()`, so they follow the hold.
- **The gate and cave** stand themselves as the server comes up; the coal lattice door is x 5575-5581, y 190-199,
  z -6856 and opens for `item_keystone` within 12 blocks.
- **The keep** stands itself, and its placement is **settled at `KEEP_FLOOR` 176** - its rooms' floor 189,
  level with the passage - and the walk from the gate's hall to its own door is **signed off on 21 November**
  (item 5).
- **Pages 33-36** are Carn Dûm ground and are paused (items 1 and 3).

**Red for the door, green for the boards - 16 November.** Two more inks, both the drawn gold art with its three shades
re-read as a ramp, so the outline and the light sit where the artist put them: `available_locked` (red `!`) and
`board_available` / `board_turn_in` (green `!` and `?`), codes ``-`` of the same font. Red is the hall's own
page in a herald's hand while the player is below `STRANGER`: the mark used to be silence there, and silence is the one
reading nobody can tell from a hall with no work left. It asks `hallPage` - the herald's own front, not a speaker's page
down the road - so a red mark cannot stand over a body who would hand his page over freely. Cyan keeps its meaning and is
now the ink of the wandering traveller's errand, which is what `QuestGivers` has always spawned.

**A mark over the notice boards - 16 November, built.** The board had no state that could carry a mark, since the paper
lives in the player's pack and a blockstate is the same for everyone looking at the block. It therefore grew an empty
block entity (`notice_board` type, no data, no ticker, no packets) purely to have a renderer, `NoticeBoardMarkRenderer`,
which hangs the mark as a **nameplate** through `submitNameTag` - so the billboard, the distance scaling and the hiding
behind ground are vanilla's, not ours - 2.35 blocks up, clear of the frame's top rail. What it says comes from
`BoardMarks`, which reads the reader's own inventory: no contract means green `!`, a finished one means green `?`, and
work still in hand means no mark, since the board only repeats that it is carried. It answers to `questBadge` too, the
same client switch as the scroll over a giver's head (on by default), so a player who would rather the world carried no
marks turns one setting off and the boards go bare while the plates read as they always did. Existing boards in a world
get the entity when their chunk next loads.

**The marks are the artwork, not letters - 16 November.** The sheet the owner drew (`quest-marks-v0-....webp`, two shapes by
three inks) was cut into six icons on its own pixel grid - a 4x11 `!` and an 8x11 `?`, black outline and three shades of
fill - and each icon is a glyph of a font of its own: `assets/tolkienmobs/font/quest_marks.json` pointing at
`assets/tolkienmobs/textures/font/quest_marks/<shape>_<ink>.png`. The plate names one glyph and puts the mark font on it
(`FontDescription.Resource`), so what it draws is still a letter and the nameplate is untouched in kind - no render pass,
no texture pass, no culling to write. White is work in hand, gold the mainline, cyan an errand; the shape is still the
state. The white `?` has no state that can wear it, since work in hand is by definition the `!`, so it ships with its code
(``) reserved. Two things are unverified because no client has drawn them: the size (11px, about 1.4x the name) and
the seat (ascent 10, one pixel below the baseline).

**The badge over a giver's head - built 16 November, off by default.** The cheap half of the item-over-head idea: a scroll
(`item_scroll`) hung on the giver's own head bone, drawn by the same `BlockAndItemGeoLayer` the hand item already uses, and
shown for the turn-in state only. It goes in that layer rather than a second one because every `BlockAndItemGeoLayer`
shares one data ticket (`CONTENTS`), so two of them on one render state would each read the other's list - the badge is a
second entry in the same list, and `submitItemStackRender` picks its pose by bone name: `head` lifts it 1.15 and draws it
at 0.65 scale, the hand keeps its own offset. `TolkienMobsConfig.questBadge` (client, default true) is the switch for every
mark the world draws - the notice board's as well as the scroll - and the plate's own mark is never touched by it, so the
text `?` and the scroll can be put side by side; the state it reads is `QuestMarkRenderer.asksForReturn`, which asks the
same call the plate asks, so the two marks cannot disagree. It is bone-locked: it turns and ducks with the head and the
ground hides it the way it hides him, which is the trade for not building a billboard pass. **Not looked at**: no client
ran, so where the scroll actually sits over a man's head and a hobbit's - and whether 0.65 at 1.15 reads at ten paces - is
unverified.

**The mustering halls are pinned in their towns, not generated - 16 November.** There is one hall per alliance and a
dozen towns to come, so a hall scattered by a spread stood in a field before the town that owns it existed. The three
definitions are gone from `TolkienStructureProvider.STRUCTURES` and with them the generated structure, structure set,
template pool and `has_structure` tag files (`runData` regenerates the rest cleanly); the templates stay in
`data/tolkienmobs/structure/faction_hall_<alliance>.nbt`. In their place is a pin per town: `/tmpin hall add <town>` puts
the hall where the caller stands and prints the `Pins.SOURCE` line, `/tmpin hall remove <town>` forgets it, and the town
argument is suggested from the catalogue's towns - Hobbiton, Bree, Rivendell - rather than typed freehand. The key is
`hall:<town>` (`TownHalls.key`) and the template is chosen from the town's alliance, which is the one thing the caller
does not have to say.

**The hall stands itself - 17 November.** `TownHalls.raise` reads the pin and lays the town's own template, unturned,
with its ground course in the block the builder stood on (the pin is then the hall's floor, not a slab one course above
it), asking for every chunk the box touches first and leaving a hall that already stands alone. It waits for its town,
because a town's pass lays, clears and dresses the ground a hall stood early would be taken away with: `TownHalls.waits`
asks `Hobbiton.complete` (the village's note, written as its pass ends) and `CityCommands.complete` (the valley's marker
at its last band). Three hands raise it - the village at the end of its own pass, before its folk are stood so nobody is
placed inside a wall; the next start, for a world whose town already stands; and `/tmpin hall add` itself, when the town
is finished, which says so in the reply and otherwise says the hall is waiting for the town. **Not looked at:** no hall
has stood in a town in game, so the seat, the 16x16 box against the village's own paving, and the front of the build are
all unverified.

## Settled - do not re-open

- **The Gundabad gate is final.** `GundabadGate.autospawn` stands it at `ArdaMap.gatePlan()` and leaves a standing gate
  alone on two answers: the netherrack course, and the pieces' own blocks through `Sites.standsAt`. `/tmgate place`
  re-lays; `clear` is the way back.
- **The captain of the Dourhands is down once, and stays down.** `DUGORIM_DOWN_TAG` on the hand that fells him; seen in
  game, felled again, did not come back.
- **The wraith was never broken.** Its mark was always in place and it behaved - killed once, gone.
- **The switchbacks are closed unexercised, 22 November.** The survey of all 47 legs of the eleven roads found the
  steepest at 0.23, so the traverse branch fires nowhere in the drawing, and the owner has called it closed rather
  than walk the pass-wall test. The test leg itself is written above (5610, -6790 to 5706, -6790: five traverses 47
  wide, four bends) if the branch ever needs signing off. Nothing is owed.
- **The inner keep's stair is final and open.** No door goes over it; the hold is a place to explore, page 29 stays
  dialogue.
- **The chapter-one seam is final.** The courtyard scene between pages 25 and 26 ran smoothly as staged;
  `docs/departure-scene.md` is a record, not a task.
- **The spikes are settled** as decoration with incidental damage.
- **The river's north-east bank is settled - not a fault.** The stepped terraces at -265, 98, -72 are the drape's own
  rule working: it settles the columns outside the cut's box and leaves those inside it to the cut. Confirmed in the
  world, so the rule stays and nothing is re-dressed.
- **The biome audit is closed whole** - eleven findings applied, the Barrow-downs' deadwood kept on purpose, the four new
  leaf textures called right. `docs/arda-biome-canon.md`.
- **The keep's placement is settled at `KEEP_FLOOR` 176** (18 November, x 5528 since 21 November). `ArdaMap` carries
  `KEEP_X` 5528, `KEEP_Z` -7112, `KEEP_FLOOR` 176 - the rooms' floor 189, level with the passage - with the box x 5528…5649,
  z -7112…-6930 and the south wall at -6930 where `keepWall()` ends the hall; `GundabadKeep.autospawn` reads the
  template's own blocks through `Sites.standsAt` and carries the hall to the keep's wall every pass. The x moved twelve
  east on 21 November so the hold's own doorway stands in the chamber, and a fresh world walked on 21 November found it
  there - with the passage between thirteen blocks short, because the hall's clear was addressed to the wrong cells. The
  coordinates are fixed (see the 21 November paragraph), a world that already holds the hold is re-cut on its next
  start, and the walk on 21 November found the door open at the end of it.

## On hold, and what unblocks each

- **Chinese** - unblocked by a public release; the rework's lines are translated then, not line by line.

## Not started

- **The two town roads walked end to end.** Both are in `Roads.NETWORK`, and both now stop at a town that is still
  being raised and lay the arrival when it stands, so what is left is the walk: the Shire's east side at -150, -382 to
  Bree's hall front at 1032, -34, and Bree on to the vale's junction at 4648, -3316 - checking that each arrival is
  the ground its town dressed rather than the ground the town was later built over.
- **Chapter three.** Eleven pages (3-1 to 3-11) written, nothing in `Campaign`. Before code it needs ground, bodies and
  objects: Mitheithel, Stoneyford, **the Watchers**, the dead stones, Dol Guldur and the Moria camp; five bodies
  (Aragorn, Guthwine, Manwyn, Narmos, Rurain) and the wight as the Ancient Spirit; two props and one charm. Its first
  question decides the rest: **whether Stoneyford and the Watchers are built here or already stand in the map's world.**
- **Chapter four onward**, the finale (`FINALE_OPEN = false`, one front in `FRONTS`, closed by design), and the notes'
  job boards (quest 37).

## Small, recorded, harmless

- `Places` canon's the place `gloin` to `HITHAEGLIR` while the camp's site is in `GLADDEN`. Nothing targets
  `placeTarget("gloin")` today; a page that did would point into the mountains.
- `Wet.FORD` and `carry` are unused now that both crossings are bridges - kept with the path intact for a future ford.
- A road already laid is never taken back: `surfaceAt` reads the old embankment as ground, and `forget` clears only the
  saved alignment and grade.

- **The village's worn ground has a repair, and it is a hand's**: `/hobbiton heal` puts the cut's own grass back over every column of the cut's
  footprint where the world holds plain `dirt` or `coarse_dirt` at the height the cut draws grass, with nothing solid or wet over it. It is not on
  a clock and nothing calls it: the wear is the village's own folk walking, so it returns, and a pass that watches a village for a living is idle
  work. It asks the whole cut rather than a circle round the caller, because the world says the circle is worth little: `Generation Redux - 3`
  holds 5,450 worn columns in the footprint and 5,446 of them are further than 64 blocks from the spot behind the muster hall. **Run by the owner
  on 25 November 2026, and the patch in the picture did not change** - nor could it: the 25 bare columns under the camera lie past the cut's
  southern edge at z -45, where the cut draws nothing and the repair never looks, and untouched country is mottled the same way (1.1-1.7% bare),
  so that brown is the Shire's own top rather than a skipped pass. The widened pass has not been run; the 5,450 columns still read as dirt.
  It reads the cut the jar holds, so it is worth running in a world raised from that cut and not in one raised before a re-cut.

- **A biome key added without its JSON is a world that will not open.** 25 Nov: `Generation Redux - 3` stopped at
  registry load with `Unbound values ... [tolkienmobs:river_brandywine]` because `4b6782fa` added the key, the
  maker, the biome source overlay, the dimension list, both tags and both lang lines but did not run `runData`, so
  `data/tolkienmobs/worldgen/biome/river_brandywine.json` did not exist. Datagen writes it now and nothing else in
  `src/generated/resources` moved. Whenever a datapack-registry entry is added - a biome, a dimension, a structure -
  run `runData` in the same commit and look for its file in `git status`.

- **The apron is built and measured, not yet walked.** 26 Nov: `Hobbiton`'s `DRESS_VERSION` is 5 and `Dressing`'s inside
  cut grades a bank of `APRON_CAP = 8` or less over `APRON_WIDTH = 4` before it reaches the cut's own top (`apron`,
  `shoulder`, `earth`), refusing banks over eight, columns whose roof course is built, and columns with no shoulder
  within four. A new world raised headless on the dedicated server (`runServer`, level `Apron Check`) dressed itself in
  38 s: 9,871 columns inside the walls over the cut, 0 ring cuts, 39,881 fills, 2,656 left for the water. The save reads
  back 256 columns still three or more over a real roof - 120 in the three-to-eight band (the top row of a graded bank,
  by design) and 136 at the footprint's edge, which is the ring's join and the unbuilt hem's business. The 48-cube step
  histogram of the dressed ground is 1% >= 3 across a cube edge (max 8 east-west, 23 north-south) against 1% and 26-27
  inside a cube: no worse. Nothing was walked - the shape is numbers only, and the band left at full height has not been
  looked at.

- **Stray water at the edge is drained, and the apron is next if it is not enough.** 26 Nov: `EDGE_WATER = 3` in `Dressing`,
  `stray(x, z)` and `drain(level, x, z, surface)`, so a pool within three blocks of the box edge that is not within three of
  a cut water column is turned to dirt and then dressed by the ordinary join; `DRESS_VERSION = 6`. Same seed and corner as
  `Apron Check` on the dedicated server (`Water Check`): 6,789 left alone against 7,798, 40,864 filled against 39,881, 15
  cut outside the walls against none, 2,656 left for the water both times. Not looked at in game. The answer to "if this
  does not fix it": yes - the lift-only hem already measured (reach 96, smoothstep, cap 24, the four rim tables) is the
  apron round the high points, and it is the next thing to build if the pools are still not the whole of it.

- **The mountain over the high points is built, not yet shown.** 26 Nov: `HEM_INSET = 4`, `HEM_REACH = 45`,
  `HEM_CREST = 3`, `HEM_TALL = 10` in `Dressing`, with `tall(at)`, `edge(x, z)`, `crest(x, z, at)` for the columns
  inside the crest and `mound(outX, outZ, at, top)` raising the ring's cap over the same 45 blocks; `DRESS_VERSION = 7`.
  Compiles; the one headless attempt ran a stale build (no new counter in the log), so the shape is not measured and
  not looked at. Next: dress a new world and read the `carried under the mountain` count, then look at the same two
  spots; if the crest is too high or stands too far in, it is one constant each.

- **The mountain now reaches the world.** 26 Nov: `mountain(x, z, at)` and `mouth(x, z)` in `Dressing`, `onFlank`
  bypassing the shore clamp and the tap-water guard for ring columns on the mountain's flank; the crest raises the
  build's outer four blocks (`crest`), lifts the ring's cap (`mound`), and only the outflow stays open. Headless `Hill
  Check`: 46,525 filled, 2,487 left alone, 2,112 carried under the mountain, 27,806 on its flank. Not looked at. Next:
  the owner's new world on this build, and the shape tuned from the pictures - `HEM_CREST` for height, `HEM_REACH` for
  spread, `HEM_TALL` for how much of the perimeter is buried, `HEM_INSET` for how far the crest sits inside.

- **Mountain tuned to the owner's four answers.** 26 Nov: `HEM_REACH = 60`, `HEM_DROP = 3`, `HEM_TALL = 4`, the
  `mouth()` guard deleted so the outflow is buried; `DRESS_VERSION = 8`. Headless `Ring Check`: 49,584 filled,
  95 left alone, 38,464 on the flank, 518 carried under the mountain. Not looked at. If the ring is still short
  somewhere, the remaining suspects are the `tall` gate at the very edge of the build's low fronts, and columns the
  cut leaves empty (`outline` of `MIN_VALUE`), which no mountain can be hung from.

- **The mountain's edge and its missing places are fixed; the edge tree is not.** 26 Nov: `DRAPE_REACH` 32 -> 60,
  `HEM_FEATHER = 2`, `mound` signed so the same line fills where the country is low and cuts where it is high, and the
  mountain's line now replaces the ring's join on its flank; `DRESS_VERSION = 9`. Headless `Smooth Check`: 91,533
  filled, 67 cut, 54,111 on the flank, 1,216 left alone, dressed in 47 s. Not looked at. The tree-shaped pieces at the
  edge are open: the ring reads ground from the top of the column down, and a crown that reaches out over the build's
  own edge is the case it has always been weakest at - if they are still there, the next step is to read such a
  column's ground from the ring's side rather than its own.

## The rules this project is walked by

- One `CHANGELOG.md` bullet per change, in the long `- **Claim.** …` prose.
- Commit to `main` from `TolkienTweaks/`; **never push**.
- "Verified" means `./gradlew compileJava -x createMinecraftArtifacts -q --no-build-cache` exits 0, and the answer always
  says what was **not** seen in game. Never claim a playtest.
- Java files are CRLF; docs are mixed - check before writing - and patches go through a `build/` script that is deleted
  after.
- `runData` cannot run while the client is open, and `src/generated/resources/.cache` has to be deleted or it writes
  nothing.
- `docs/HANDOFF.md` is the long history and is worth reading before changing a system it explains.

The lip and the water beside a cut are answered in `Dressing` (a one-block join is left alone, and a cut stops at the surface of the water within `EDGE_WATER` of it). What is still open is the spot at 859/124/-2769, the one the owner keeps coming back to: the village's own edge there stands nine blocks over the water at its foot, and no hill is planted because `HEM_TALL` measures the edge against the village's own deck (three there) and asks for four - the owner's own rule, "ring every edge where the build is 4+ over the deck". Measuring it against the country and the water just outside the edge instead would plant the hill there and bury the cliff, at the cost of ring much more of a village that sits on a plateau; that answer is the owner's to give. The water walls are not reproduced from the coordinates given (848/-2863 and 1347/-2457), where the reading shows grass to the water's own level - one coordinate of a wall still standing would pin it. A tree on the build's own edge remains the one shape the ring has no answer for.
- **The seam and the pad.** 26 Nov, second batch of screenshots: the lip round the whole build, a stone step in a   field on the east side, a hollow beside the west edge that refuses to meet the village, and the river walled off
  after the drape. The cause was one thing read three ways: the ring clamped every column outside the footprint to
  the edge of the forty-eight-block tile the cut was laid in, and the village fills only part of that tile - its east
  edge 25 blocks short, its south 12 - so the whole of those sides was skipped as having no wall to join, and the
  country's own steps stood where the join belonged. `Dressing.held` now walks in along the row and then the column
  to the nearest filled column (`HEM_HELD = 64`), a column of the tiles the cut leaves empty is dressed by that join,
  the crest no longer loses its two-block feather, the bank rule is measured over the build's own top rather than the
  deck, and the mountain's flank answers the shore rule; `DRESS_VERSION = 11`. Headless `Pad Check 3`: 71,715 filled,
  9,523 cut, 30,361 left alone, 65,016 on the flank (the owner's world on the previous build: 75,715 / 33 / 26,265 /
  54,096). At 1416/1417 the ground now steps 91 to 91 rather than 91 to 89; the hollow at 861/-2784 ramps 88 to 80 in
  ones instead of standing six deep; the bank at 1455/-2862 meets the sheet at 79. Not looked at in game. Open: the
  hollow's floor stays at its pond's own level, because the shore rule holds a fill down beside water, and burying it
  would bury the pond - the owner's call; country steps more than twelve blocks past the south edge, and the mid-field
  step at 1450/-2725, are the country's own and stand under a bank of three; and a tree standing in the new pad keeps
  its crown over ground that is now at the village's own height, which may be the "trees blocking it" the owner
  meant at 12.20.18 - whether those crowns come off is theirs to say.

**The ring stops cutting under the water's own level, and the country under the village's trees comes off, `DRESS_VERSION` 12.**
A fresh world on this build reads `9525 cut, 71638 filled, 4980 left for the water, 30394 left alone, 45383 inside the
walls cut down to the cut, 518 of the build carried under the mountain, 65029 of the ring on its flank`; the owner's
world ten on the build before it read 9,415 inside, so the 36,000 columns that moved are the country under the village's
crowns. **Why they moved:** `dressInside` compared the country against `whole`, the cut's top with its trees counted. At
1412..1422 by -2521..-2507 the cut's outline is 85..88 and its whole 94..106, the world stood its country at 99..102 in
those columns and the field four blocks east was graded to 87 - `surface - roof` was two at most, so a twelve-block wall
of country stayed up under each grove, which is the standing wall in two of the owner's screenshots, and passing a bank
where there was none is why no apron ran. The measure is the outline now, with the whole only where the cut draws no
ground under a crown, and the clear skips leaves and wood so a crown is not taken with the country it hid. **Why the
water moved:** the cut's guard against standing below a sheet was `beside <= EDGE_WATER`, three blocks, and water spreads,
so a cut thirteen blocks back from a lake left it a way in; it now holds at `shoreLevel(x, z)` wherever the ring holds
water. **What to look at in the next world:** the north lake's bank (1354..1370 by -2440..-2424) and the west one
(832..848 by -2596..-2582) for stepped ground *above* the sheet and no face at the waterline, and the grove at
1412..1422 by -2521..-2507 for the wall gone with the crowns intact. **Still open, and the owner's to call:** the
1-block terraces are the country's own and stay; the fill's material was left as it was at his word that he is not
concerned with the ground's type; and the trees that look as though they stand in water are on a bank seven over it at
1360, -2430 - if they still read as drowned in a picture, the answer is the sheet's own level, not the dressing. **Not
seen in a world:** nothing was opened in a client on this build, and a re-dress of world ten could not be saved, so the
before and after are two worlds of the same shape rather than one world twice.


**The trees and the pond are answered, `DRESS_VERSION` 13.** A fresh world on this build (`run/Dress 13`) reads `13,264 cut, 71,838 filled, 0 left for the water, 31,088 left alone, 0 orphaned, 0 inside the walls cut to the cut, 518 covered, 65,016 of the ring on its flank`; the build before it cut 45,149 columns inside the walls. **Why the inside went to nothing:** every one of those columns was a tree. `dressInside` asked `MOTION_BLOCKING` for the country's height, that height is the canopy, so a column under a crown measured its tree over the cut's own ground, read as a bank past `APRON_CAP`, and was cut flat to that ground - a pit in the shape of the crown with the country beside it left standing between the crowns, which is the chunks with pillars shaped like the trees above that the owner pointed at. Read by its ground it is not a bank at all, so nothing inside the village is cut. **Why the water moved:** the mouth test compared the held column's water with `box.lowY()` and `OUTLET_LIFT`, so the Shire's pond - 79 over a base of 70 - answered as the city's outflow along its whole edge, and every one of those columns had a channel three deep dug in front of it and filled to 79. It now needs `watered[at] > surface`: water the build holds up over the country, not water lying where the drawing put it. The same window of the save reads 711 thin water columns against 3,763 - the rest of them were the channels. **Still open, and not touched this build:** the ring's own reach is 60 blocks from the box on every side with `share` taken as `hypot`, so the dressed band is 60 blocks wide at a side and 85 at a corner, which is the distance from the build the owner sees vary round corners and sides; the mountain ring's stepped fill is untouched; and `Dress 13` reports `0 left for the water` where `Hobbiton - 11` reported 4,980, which no change here explains - the two are different worlds and this project's rule is that two seeds are not one world twice. **Not seen in a world:** no client was opened on this build, and the two worlds' counters are not a before and after of one world.


**The ring is off, and the village is laid as a cut laid alone.** The owner's 26 November answer was to start over: take away the mountain round the build and stop the dress, so a fresh world shows what the village does to the country with nothing dressed over it. That is now one setting, `dressShireRing`, off by default. The ring was never separable into the four things it drew - the join, the shoulder, the shore beside water and the mountain over the build's high points are a single pass over a single rectangle of chunks, and the mountain is its outermost ring - so one switch takes all of it. The pass ends after the footprint is cleared, and it asks vanilla for the footprint's own 1050 chunks rather than 1326. `Bare 1` reads `the village stands at 866, 70, -2917 in 534 ticks (26.7 s), on the country as the cut lays it, with the ring left alone`, with thirteen of the folk stood and the hall at 1037, 83, -2479, and no drape line in the log at all. The note records `0` in place of the `DRESS_VERSION`, so the two cannot be confused: turning the ring back on re-dresses, turning it off re-clears. **The next question this is meant to put on the table:** what a lone cut actually needs at its edge. Four rounds of rules - a lip, a shoulder, a shore, a mouth, a mountain - were each answering a seam that the cut itself makes, and the honest reading of the owner's screenshots is that the village's own edge should be in the cut's own pieces: a finished ground of the build's own blocks laid under and beside it by the piece that carries its wall, so there is no country to change at all. That is a change to the cut's table and its 143 pieces, not to the drape, and it is worth measuring on a bare world first. **Not seen in a world:** the bare village has not been opened in a client.

**A trunk that stands on nothing now comes off a cut, and the Shire's bare posts are gone.** The posts in the owner's 26 November screenshot of `DoOver - 1` are the cut's own blocks, not the country's: 269 columns of the box are topped by wood, all `minecraft:oak_wood`, and the cut holds exactly the 5,781 the world held. They read as pillars because they hang - at 1319, -2507, `oak_wood` 90..95 with air 86..89 over `short_grass` 85 - and the clear could not see them: it takes country over the cut's top, skips a column the cut draws nothing in, and never questions a block the cut draws. `CutCommands.strays` sweeps every column of the box from the top of the world to the cut's floor and takes a trunk with air under it, upward as far as it is wood; a trunk on ground or on its own roots stays, and crowns are never questioned. `Hobbiton.UNDRESSED` is 1, so `DoOver - 1` (noted 0) raises again on the next start. **Not seen in a world:** compiled only. **What is left in that save after it:** the leafy trees standing inside the box are the cut's own crowns (its 152,386 drawn `oak_leaves` are all still in the world) and the country's culumalda and lebethron, which the clear leaves where the cut draws nothing - they are trees, not posts, and nothing in this change touches them.

**The bounce at the build's edge is not a blend yet, and the measurements say what one would cost.** Read off `DoOver - 1`, the box's rim against the country ten to twenty blocks outside it: west `866` stands 96.9 over 86.5, a mean step of 10.3 and 40 at the worst; south `-2917` stands 109.7 over 88.5, a mean of 21.2 and 54 at the worst; east `1441` is 84.5 over 83.9, level; north `-2450` is 83.2 under 89.8, a hollow. So the 45 degree dirt and gravel faces are the cut's own hill ending at the rectangle's rim, and a 1:1 slope that met it honestly would want twenty to fifty blocks of country on the south and west sides - the mountain again, in the one place the owner has said twice he does not want it. **The cheap way out is inward, not outward:** feather the cut's own outermost six to eight columns down to the country's surface, so the village's land runs out instead of stopping in a face. It adds no ground, leaves every column inside that band exactly as the cut draws it, and touches only the rim of the art - about nine thousand columns of one pass, against the sixty-odd thousand of ground the old ring worked on every side. The alternatives measured and rejected for now: putting the country back up to the rim (the mountain), and caping the faces in the cut's own soil (cosmetic, and it keeps a twenty-block wall). **Not started:** this is the shape of the next change, not a change; the owner's call is which way the feather runs, and a fresh world is what it needs to be seen in.

**The land's trees come off the Shire whole now, and `Pillar Check` is the world to look at.** The owner's 26 November reading was right: the bare stems in `DoOver - 1` are the country's culumalda and lebethron, not the art's. Two things let them through - the sweep above a cut's top began at the heightmap, which the template's own flags leave stale, and `standsOnOwnGround` kept any column whose tree's foot touched the build's ground, drawing or not. The sweep now starts at `box.highY() + 16` and a column is kept only where every block of its tree is the cut's. `Pillar Check` against `DoOver - 1`, same box: country wood 5,439+2,390 to 273+89, country hardened leaves 56,490 to 4,452, country-tree tops over the cut's own top 16,617 to 0, drawn `oak_leaves` 152,317 to 152,281 (the art intact). The drawn posts over air went too (oak_wood 5,781 to 2,770) - `strays` takes any trunk with nothing under it - and 77 wood-topped columns remain where a drawn post still has something beneath it. **Look at:** the field east and north of the courtyard the owner photographed (1330..1400 by -2530..-2470), the drawn oaks around the party garden for crowns still whole, and the pond's edge. **Not seen in a client:** compiled and raised headless only; `Pillar Check` is on disk at `run/Pillar Check` for the owner to open.
