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

- **Rows for four shelves.** Himbar has its rows. The castle town, Urugarth, Balchorth and Gath Wor have their ground,
  their pieces and now their footprints, and not yet their rows: which piece stands where, and how it is turned.
- **The order of build.** The roads and the curtain first, then the castle town, then Himbar, then the holds, because
  the roads are what the pieces stand against.
- **Nothing is placed.** No piece of this card has been laid in a world. Himbar's plots and the walls stand as
  drawings and as records, not as laid rows.
