# Carn Dum, the five shelves

**What this is.** The count of pieces for each shelf of Carn Dum, and what stands on each one. It comes from the rule
already written in `docs/next-up.md`: **45% of the flat is building ground, 20% is streets and 35% is yards, at an
average piece of 450 columns.** Nothing here is placed, and no block is cut for it.

**Ground per piece.** A piece takes 450 columns of building ground, so a shelf needs 450 / 0.45 = **1,000 columns of
flat for each piece**. That is how this card divides the five shelves.

**Footprints** are the space a piece fills, read from its own `.nbt` on 13 December 2026: the tight box of its solid
blocks, not the file's `size` field, which pads the air around the piece. A row divides by these numbers.

| Shelf | Pieces | Flat | Streets | Yards | Building ground |
| --- | --- | --- | --- | --- | --- |
| Castle town | 45 | 45,000 | 9,000 | 15,750 | 20,250 |
| Himbar | 35 | 35,000 | 7,000 | 12,250 | 15,750 |
| Urugarth | 18 | 18,000 | 3,600 | 6,300 | 8,100 |
| Balchorth | 22 | 22,000 | 4,400 | 7,700 | 9,900 |
| Gath Wor | 12 | 12,000 | 2,400 | 4,200 | 5,400 |
| **All five** | **132** | **132,000** | **26,400** | **46,200** | **59,400** |

**One check.** Urugarth's shelf is **30,795 columns inside its wall**, against the 18,000 this card gives its 18 pieces
at 1,000 a piece. The pieces take 10,240, a third, so the shelf holds them with room for the street and the drill yard.

## The castle town - 45 pieces

The lower city inside the curtain, between the gate and the plaza. Dense: houses stand in touching rows of 4 to 8 with
2-wide alleys, which is what the gallery's `lower-city` photo shows.

| Piece | Footprint | Count |
| --- | --- | --- |
| `carn_house_timber_a` | 16 by 24 | 12 |
| `carn_house_timber_b` | 20 by 23 | 10 |
| `carn_house_timber_c` | 18 by 27 | 10 |
| `carn_street_gallery` | the street's own span | 6 |
| `carn_road_arch_point` | 16 wide, 12 clear | 4 |
| a watch tower on the gate | 9 by 9 | 2 |
| `carn_plaza_spire` | 7 by 7 | 1 |
| **Total** | | **45** |

The plaza is a place, not a piece: the spire stands in it and the four ways in carry the green light.

**The ground it stands on, 17 December 2026.** `docs/images/carn-dum-castle-shelf.png` comes from
`tools/carn_castle_shelf.py`: the 152 shelf, the rim stair and terraces, the split mountain's fins and slot, the
curtain `carndum-curtain` traced on the 152 rim (1,113 stops, 15 towers, gate 7 wide at 4,319, -7,819) and the
existing `carn_dum_castle` tile at 4,264, -8,032, at three pixels a block. The bridge is left out because it is
not generating; the proposed new pieces are on `docs/images/carn-dum-castle-plan.png`.

## Himbar - 35 pieces

Himbar's rows are already planned: 23 plots in four bands and 2 farms outside the south wall, with the hall and the
well between them (`tools/carn_himbar_plan.py` and `tools/carn_himbar_plots.py`). That is **25 bodies**, and the hall
and the well make **27**. The shelf needs **8 more**: 2 farms, 2 barns, 2 towers and 2 farmhouses.

| Piece | Footprint | Count |
| --- | --- | --- |
| `carn_town_house_a` | 20 by 19 | 10 |
| `carn_town_house_b` | 15 by 20 | 8 |
| `carn_town_hut` | 13 by 14 | 5 |
| `carn_town_hall` | 35 by 22 | 1 |
| `carn_town_well` | 12 by 14 | 1 |
| `carn_village_farm` | 16 by 28 | 4 |
| `carn_barn` | 19 by 17 | 2 |
| `carn_village_tower` | 12 by 13 | 2 |
| `carn_dum_farmhouse` | 20 by 27 | 2 |
| **Total** | | **35** |

**What the sizes say about the rows:** a band is 21 deep, so a barn fits one, a farmhouse at 27 deep and a farm at 28
deep do not, and the eight pieces outside the wall are what the bands cannot take.

**The layout on the shelf, 14 December 2026.** `docs/images/carn-dum-himbar-dense.png` comes from
`tools/carn_himbar_dense.py`, and that tool draws it from the same layers as the layered file
`carn-dum-himbar-true-size.psd`: **186 pieces** - 177 from the owner's own copy and 9 added on top of them.
His six rows of houses that touch wall to wall, his main street down to the ring's south gate, his cross
streets, his T in front of the gate, his arches, spires, braziers, siege towers and trebuchets all stand where
he put them. The 9 added pieces are three banner posts, each with a banner, on the main street and three bone
piles between houses, which make 7 posts and 7 piles with his own. **The shelf decides where it stands:** the
148 flat is a round lobe, the ring wall the save shows stands on its rim with its gate in the south, and no
piece stands off the flat. Eight of his pieces stand inside the two blocks kept clear of the wall. The wall's
pinned box 4,446..4,594 by -8,002..-7,888 is 66% on the flat and is not used by the layout.

## Urugarth - 18 pieces

The shelf is 30,795 blocks inside its wall, x 4,038..4,280 by z -7,947..-7,702, and its gate is at 4,189, -7,696.

| Piece | Footprint | Count | Where |
| --- | --- | --- | --- |
| `carn_dum_house` | 19 by 21 | 6 | the street's two sides |
| `carn_dum_barracks` | 41 by 32 | 3 | the back |
| `carn_dum_storehouse` | 16 by 16 | 3 | beside the street |
| `carn_dum_tower` | 23 by 23 | 2 | the gate court |
| `carn_dum_farmhouse` | 20 by 27 | 2 | outside the gate |
| `carn_hold_mouth` | 34 by 30 | 1 | the north tip, the keep |
| `carn_dum_wall_gate` | 56 by 19 | 1 | the shelf's gate at 4,189, -7,696 |
| **Total** | | **18** | |

**What the sizes say about the shelf:** three barracks at 41 by 32 in one line are 123 wide; the shelf's back narrows
to about 143, so the three stand as a row of two with the third across their north.

### Urugarth on its shelf

**The shelf is the ground now.** The whole 144 shelf is loaded and its wall is walked and closed: the wall's line holds
**30,795 blocks, 243 by 246**, and **30,057 of them are the flat at 144-145**. The recorded gate is at **4,189, -7,696**
on the south side. That is nearly four times the old 116 by 70 yard's 8,120.

**The plan.** A pass fort fills the shelf, entered through the shelf's own gate. All 18 pieces fit. Every rectangle was
checked column by column against the wall's inside: none crosses the wall but the gate, and none overlaps another.

| Ground | Rectangle (x by z) | Piece | Turn |
| --- | --- | --- | --- |
| The shelf's gate | 4,161..4,216 by -7,705..-7,687 (56 by 19) | 1 `carn_dum_wall_gate` | none; the passage south |
| The north tip | 4,121..4,154 by -7,938..-7,909 (34 by 30) | 1 `carn_hold_mouth` | half about; the gate south |
| The back | 4,080..4,120 by -7,905..-7,874 | 1 `carn_dum_barracks` | none |
| The back | 4,054..4,094 and 4,098..4,138 by -7,872..-7,841 | 2 `carn_dum_barracks` | none |
| The street's west side | 4,150..4,168 by -7,834..-7,814, -7,812..-7,792, -7,790..-7,770 and -7,768..-7,748 | 4 `carn_dum_house` | none |
| The street's east side | 4,225..4,243 by -7,784..-7,764 and -7,762..-7,742 | 2 `carn_dum_house` | none |
| The gate court | 4,148..4,170 and 4,198..4,220 by -7,742..-7,720 | 2 `carn_dum_tower` | none |
| Beside the street | 4,070..4,085 by -7,823..-7,808 and -7,798..-7,783; 4,196..4,211 by -7,766..-7,751 | 3 `carn_dum_storehouse` | none |
| Outside the gate | 4,140..4,159 and 4,218..4,237 by -7,684..-7,658 | 2 `carn_dum_farmhouse` | none |
| **Total** | | **18** | |

**What it reads as.** The gate court and its two towers first; then the street climbs between four houses on the west and
two on the east; three stores stand by the street; three barracks close the back; the rock keep sits on the north tip;
and the two farmhouses hold the road outside the gate. The pieces take **10,240 of the shelf's 30,795 columns, 33%**,
leaving two thirds for the street, the drill yard and the alleys - a fort's share, not a town's.

**The sheets.** `docs/images/carn-dum-urugarth-shelf.png` is the shelf as it stands, three pixels a block, with the wall
and the block space its line holds. `docs/images/carn-dum-pieces.png` is every one of the kit's 55 templates' footprint at one pixel a block,
labelled. `docs/images/carn-dum-urugarth-plan.png` is the plan on the shelf. `tools/carn_urugarth_shelf.py` draws the
first and third from the save, and `tools/carn_dum_pieces.py` the second from the files.

**Placing the pieces in an image editor.** `python tools/carn_dum_pieces.py --tiles 3` writes one PNG for each
piece into `docs/images/carn-dum-tiles/`. Each file is the template's own frame at three pixels a block, with a
see-through background and no border, so the file pasted at 100% on the shelf map puts one block on one 3-pixel
square. The file's top-left corner is the piece's west and north block. `tiles.txt` in the same folder gives each
frame's width by depth, where its solid part starts in the frame, its filled columns and its height.
`docs/images/carn-dum-urugarth-plan-overlay.png` is the plan's boxes alone, see-through, on the map's own canvas,
so it can be pasted over the map to mark the 18 places.

**His first compound, at true size.** He pasted 39 tiles on the shelf map in the PSD. The tiles are one pixel a block
and the map is three, so his picture, 56 by 44 blocks, is a third of the true size in both directions. With the pieces
at their real size the same arrangement spans **163 by 127 blocks**: the pieces need **11,374 blocks of ground**, 37% of
the shelf's 30,795. Two things go wrong at true size. If his gaps stay as drawn, 281 of the 741 pairs of pieces
overlap. And **12 pieces cross the wall**, the east column and the north-west corner. `docs/images/carn-dum-compound-rebuilt.png`
shows the rebuild, and `tools/carn_compound_rebuild.py` reads the PSD, matches each tile to its piece, and draws it.

**The same compound as a layered file.** `docs/images/carn-dum-compound-true-size.psd` is that rebuild written as a PSD he can
open: the shelf map at the bottom, then one see-through layer for each of the 39 pieces, named after the piece, its tight box
at three pixels a block and on the map's grid. `tools/carn_compound_psd.py` matches the tiles again, writes the file, then
reads it back to check every layer's place and the merged picture. A flat copy sits beside it as
`carn-dum-compound-true-size.png`.

**His own layout, as a plan.** He saved that file back with 80 pieces on it, and
`docs/carn-dum-urugarth-build.md` reads it and writes the rows in build order, with the ground each kind
takes and the fittings the last pass added. `tools/carn_compound_read.py` reads and names the pieces,
and `tools/carn_compound_decor.py` adds the fittings.

**Superseded.** The earlier rows put the fort's yard at 116 by 70 with its front at z -7,820. They were drawn before the
shelf was loaded: the wall's east side leaves a bay outside it, so those rectangles do not lie on this ground. The plan
above replaces the rows, and the shelf's 18 pieces still stand.

**Not placed.** Nothing is placed, and no block is cut for it.


**Done, 13 December 2026.** The owner walked the compound and closed the shelf. The table in
`CarnUrugarth` raises it, the street stands on one course, and the one fault he named - the barrow a course low - is
the table's own: `Lot` carries the courses a piece is lifted by and the barrow's says one.

## Balchorth - 22 pieces

A hold in a valley, thinner than Urugarth and with barrows outside it.

| Piece | Footprint | Count | Where |
| --- | --- | --- | --- |
| `carn_dum_house` | 19 by 21 | 8 | the flat inside the 140 ring |
| `carn_dum_storehouse` | 16 by 16 | 3 | the flat's north side |
| `carn_dum_barracks` | 41 by 32 | 2 | the flat's north side |
| `carn_dum_tower` | 23 by 23 | 2 | the ring's corners |
| `carn_barrow` | 27 by 25 | 2 | outside the ring, on the valley's shoulders |
| `carn_wight_barrow` | 16 by 16 | 1 | outside the ring, the largest |
| `carn_dum_farmhouse` | 20 by 27 | 2 | outside the ring |
| `carn_hold_mouth` | 34 by 30 | 1 | the gate |
| `carn_dum_wall_gate` | 56 by 19 | 1 | the ring's gate at 4,150, -7,405 |
| **Total** | | **22** | |

## Gath Wor - the card's 12, and the dense layout on the ground

The smallest of the five, on the 136 shelf. This is the card's count; **the plan on the ground was drawn again on 16
December 2026 as a dense town** (`docs/carn-dum-gathwor.md`, `tools/carn_gathwor_plan.py`): 166 pieces on the
ring's shelf - 55 buildings, 44 road pieces, 6 paved court pieces and 61 decor. That plan sets this 12-piece card
aside for Gath Wor.

| Piece | Footprint | Count |
| --- | --- | --- |
| `carn_dum_house` | 19 by 21 | 5 |
| `carn_dum_storehouse` | 16 by 16 | 2 |
| `carn_dum_barracks` | 41 by 32 | 1 |
| `carn_dum_tower` | 23 by 23 | 1 |
| `carn_hold_mouth` | 34 by 30 | 1 |
| `carn_dum_wall_gate` | 56 by 19 | 1 |
| `carn_dum_farmhouse` | 20 by 27 | 1 |
| **Total** | | **12** |

**What the sizes say about this shelf:** the wall gate at 56 by 19 is the widest piece the shelf stands, so the ring's
gate decides where the row of houses can begin.

**The dense layout, 16 December 2026.** The plan uses what the three finished shelves use: `carn_dum_house` 9,
`carn_town_house_a` 9, `carn_town_house_b` 8, `carn_house_timber_b` 7, `carn_house_timber_c` 3, `carn_house_timber_a`
1, `carn_dum_storehouse` 4, `carn_town_hut` 3, `carn_dum_farmhouse_2` 1, `carn_barn` 1, `carn_village_farm` 1,
`carn_dum_barn_2` 1, `carn_town_hall` 1, `carn_dum_barracks` 2, `carn_dum_tower` 2, `carn_hold_mouth` 1 and
`carn_dum_wall_gate` 1; 38 `carn_road_straight`, 6 `carn_road_cross` and 6 paved court pieces (`carn_road_court_*`:
forecourt, neck, gate court, gate approach, the bank lane's mouth, north yard); 7 `carn_plaza_spire`, 22
`carn_brazier_post`, 8 `carn_banner_post` with 8 `carn_banner`, 7 `carn_bone_pile`, 1 `carn_town_well`, 4
`carn_trebuchet` and 4 `carn_siege_tower` (three of each in the western siege park). The flat at 136 used is 37,502
of 61,415 cells (61.1%). Checks: 0 faults; the PSD reads back 167 layers, merged picture the same.
`tools/carn_gathwor_java.py` writes `CarnGathwor.LOTS` - 166 lots, raised graded by `Sites.lots` after Himbar.
The owner walked Gath Wor in a world and found the plan's yellow areas - the courts - were bare ground; the 6
court templates were added and Chapter 2 cleared for a fresh load (backup
`run/carn-dum-region-backup-2026-12-16-3/`). **Closed, 16 December 2026:** the owner walked Gath Wor with the courts laid and said it is way better.

## The two roads

A road is ground and a piece: the roadbed is terrain, the arches are templates. Both roads are **10 wide** and carry a
point arch every 30 blocks.

| Road | Run | Length | Arches |
| --- | --- | --- | --- |
| Castle gate 4,319, -7,819 to Urugarth's front 4,183, -7,820 | east to west | 136 | 5 |
| Urugarth's front to Balchorth's ring gate 4,150, -7,405 | south-west | 416 | 14 |
| Castle gate to Himbar's gate 4,513, -8,002 | north-east | 267 | 9 |
| **All three runs** | | **819** | **28** |

The arches are not part of the 132: a road is laid as ground, and only its arches are pieces.

## What is still open

- **Rows for two shelves, and Himbar's second plan.** Urugarth is closed and Himbar has a dense layout as a drawing,
  not as rows. The castle town, Balchorth and Gath Wor have their ground, their pieces and their footprints, and not yet
  their rows: which piece stands where, and how it is turned.
- **The order of build.** The roads and the curtain first, then the castle town, then Himbar, then the holds, because
  the roads are what the pieces stand against.
- **Nothing is placed.** No piece of this card has been laid in a world. Himbar's plots and the walls stand as
  drawings and as records, not as laid rows.
- **The ground is cleared.** On 13 December 2026 the Carn Dum region files came out of the save, so the shelves
  generate again from the same seed (`docs/next-up.md` says which). The heights this card and the rows were read
  from are the old chunks: walk the pins once more before the first row.
