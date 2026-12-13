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

**One check.** Urugarth's yard is 116 by 70 inside its front row, **8,120 columns**, against the 8,100 this card gives
it. The rule and the walked wall agree to 20 columns.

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

## Urugarth - 18 pieces

The yard is 116 by 70 inside the front row at z -7,820, and the gatehouse opens south, toward the ring's gate.

| Piece | Footprint | Count | Where |
| --- | --- | --- | --- |
| `carn_dum_house` | 19 by 21 | 6 | the yard, in two rows against the side walls |
| `carn_dum_barracks` | 41 by 32 | 3 | the yard's north side |
| `carn_dum_storehouse` | 16 by 16 | 3 | the yard's north side, beside the barracks |
| `carn_dum_tower` | 23 by 23 | 2 | the front row's corners |
| `carn_dum_farmhouse` | 20 by 27 | 2 | outside the ring |
| `carn_hold_mouth` | 34 by 30 | 1 | the gate |
| `carn_dum_wall_gate` | 56 by 19 | 1 | the ring's gate at 4,189, -7,696 |
| **Total** | | **18** | |

**What the sizes say about the yard:** three barracks at 41 by 32 in one line are 123 wide, and the yard is 116, so no
three stand in one line: one is turned, or one stands against the north wall.

### Urugarth's rows

**The yard is the plan's ground:** **x 4,114..4,229 (116 wide) by z -7,819..-7,750 (70 deep)**, with the front row on
its south side at z -7,820 and the gatehouse's passage facing south. A row works the way Himbar's plots do: a
rectangle of ground, the piece that stands in it, and the way that piece is turned. The pass centres each piece in
its rectangle and sets it on the highest earth under its footprint.

| Ground | Rectangle (x by z) | Piece | Turn |
| --- | --- | --- | --- |
| The front band | 4,115..4,228 by -7,818..-7,798 (114 by 21) | 6 `carn_dum_house`, touching in one row | none |
| The yard's street | 4,114..4,229 by -7,797..-7,795 (116 by 3) | ground only, no piece | |
| The back block | 4,114..4,209 by -7,794..-7,754 (96 by 41) | 3 `carn_dum_barracks`, 32 wide each | one quarter turn |
| The back block's east side | 4,211..4,226 by -7,794..-7,779 and -7,777..-7,762 | 2 `carn_dum_storehouse` | none |
| The back of the yard | 4,114..4,229 by -7,753..-7,750 (116 by 4) | a walkway behind the back block | |
| The front row | x 4,170..4,203 on the wall's line | 1 `carn_hold_mouth`, its passage south | none |
| The front row's two corners | the wall's line, one on each corner | 2 `carn_dum_tower` | none |
| Beside the gate, outside the front row | one plot, 16 by 16 | 1 `carn_dum_storehouse` | none |
| Outside the ring, west and east | two plots, 20 by 27 each | 2 `carn_dum_farmhouse` | none |
| The ring's gate at 4,189, -7,696 | on the ring | 1 `carn_dum_wall_gate` | none |

**Totals:** 6 houses, 3 barracks, 3 storehouses, 2 towers, 2 farmhouses, 1 hold mouth and 1 wall gate, **18 pieces** as
the shelf's table says.

**What the fit says.** The pieces inside the yard take **6,842 of its 8,120 columns**, 84%, and leave 1,278 for the
street, the back walkway and the alleys. The rule's shares for a town are 45% building, 20% streets and 35% yards;
a hold is a walled yard, so it takes none of the last. **The counts still stand:** the rule's 450-column unit is a
house, and a barracks at 41 by 32 is nearly three of them, so 18 pieces of a hold weigh more than 18 houses. **If the
hold must keep a street of 20%,** one barracks moves outside the ring and the shelf's count falls by three units.

**The third storehouse has no ground in the yard.** Two stand in the back block's east side, and the third stands
beside the gate, outside the front row, which is where a store for the road's goods belongs.

**The sheet.** `docs/images/carn-dum-urugarth-rows.png` draws the rows on the yard's ground, 8 pixels to the block,
north up: `python tools/carn_urugarth_plan.py` writes it. The tool holds the rectangles above and checks each piece
against its footprint, so the sheet cannot drift from this page.

**Not placed.** No block of these rows has been laid, and the rectangles are the yard's own numbers, not a walk of the
ground.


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

## Gath Wor - 12 pieces

The smallest of the five, on the 136 shelf.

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

- **Rows for three shelves.** Himbar has its plots and Urugarth has its rows. The castle town, Balchorth and Gath Wor
  have their ground, their pieces and their footprints, and not yet their rows: which piece stands where, and how it
  is turned.
- **The order of build.** The roads and the curtain first, then the castle town, then Himbar, then the holds, because
  the roads are what the pieces stand against.
- **Nothing is placed.** No piece of this card has been laid in a world. Himbar's plots and the walls stand as
  drawings and as records, not as laid rows.
- **The ground is cleared.** On 13 December 2026 the Carn Dum region files came out of the save, so the shelves
  generate again from the same seed (`docs/next-up.md` says which). The heights this card and the rows were read
  from are the old chunks: walk the pins once more before the first row.
