#!/usr/bin/env python3
"""Puts Gath Wor's dense layout on the shelf sheet and writes the layered file.

    python tools/carn_gathwor_plan.py

The ground is `carn_gathwor_shelf.draw` with the sheet's own names and captions left off, three
pixels a block, so the tiles in `docs/images/carn-dum-tiles/` paste at 100% and land on the grid.
The tool reads only `build/gathwor-ground.bin` (see the shelf tool); nothing comes from a save.

The plan fills the flat inside the ring with what the three finished shelves use - the houses,
timber houses, storehouses, barracks, towers, hall, farm, barns, huts, well and spires of the
Himbar, Urugarth and Balchorth tables, the 10-wide stone road pieces, and the brazier, banner,
bone-pile, spire, siege-tower and trebuchet fittings:

- **Five building rows** on the flat: Row A faces the hold's forecourt; Row B faces the south
  cross street (C1) and Row C the middle one (C2); Row D faces C2 from the north; Row E is the
  north row facing the north yard. Side lanes W (x 4,423..4,432) and E (x 4,587..4,596) split
  Rows B and C; the main street M (x 4,497..4,506) runs from the forecourt to the north yard.
- **The streets are road pieces**: two cross streets C1 (z -7,620..-7,611) and C2 (z
  -7,678..-7,669) of `carn_road_straight` (turned CLOCKWISE_90) and `carn_road_cross` at the
  junctions, the W, E and M lanes of `carn_road_straight`, and the lane up the bank's east side.
- **The paved courts are pieces**: six flat paving templates (`carn_road_court_*`, one course of
  cobbled_mountain_stone with a smooth_mountain_stone edge, written by `carn_gathwor_paving.py`)
  cover the hold's forecourt and its neck, the gate court, the gate approach, the bank lane's
  mouth and the north yard. Their names start with `carn_road_` so the table lays them as street
  pieces, decked at 137 over the flat 136 like the roads.
- **Decor**: spires, braziers, banner posts with banners, bone piles, the well in the gate court,
  a trebuchet and a siege tower in the north yard, and two banner posts with bone piles in the
  back lane between Rows B and C. **The siege park** fills the western block (x 4,360..4,416 by
  z -7,666..-7,621) west of the W lane between C1 and C2: 3 trebuchets and 3 siege towers at
  mixed turns (two turned CLOCKWISE_90, one CLOCKWISE_180).
- **The hold mouth** is cut into the bank's north face; the **wall gate** stands on the ring's gate.
  The two towers flank the bank's foot at the bay, and the two barracks close Row D's corners.

Before anything is written, every box is checked against the ring's wall, its towers and the
generator's ground: no two pieces overlap (a banner sits on its banner post's centre cell only,
and decor may stand on a paved court); every piece but the wall gate stands two clear of the
wall and inside the ring; every piece but the hold mouth stands on the flat at 136; no building or
road piece stands on a court; the hold mouth stands on the bank and flat only (no wall, no tower,
no cell below 136 or above 147); the wall gate covers the gate; and every court box is its
template's own size, and every court cell is flat 136, off the wall and inside the ring.

It writes

    docs/images/carn-dum-gathwor-plan.png          the shelf with the courts, roads, pieces and decor
    docs/images/carn-dum-gathwor-true-size.psd     the layered file: ground, then every piece
    docs/images/carn-dum-gathwor-plan-overlay.png  every piece's box, see-through, colour by kind

The tool reads the PSD back and checks every layer's name, place and size, and the merged picture.
Nothing here is placed in a world.
"""
import pathlib
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_gathwor_shelf as shelf  # noqa: E402

TILES = ROOT / "docs/images/carn-dum-tiles"
PLAN = ROOT / "docs/images/carn-dum-gathwor-plan.png"
PSD = ROOT / "docs/images/carn-dum-gathwor-true-size.psd"
OVERLAY = ROOT / "docs/images/carn-dum-gathwor-plan-overlay.png"

SCALE = shelf.SCALE
X0, Z0, X1, Z1 = shelf.X0, shelf.Z0, shelf.X1, shelf.Z1
LEFT, TOP = shelf.LEFT, shelf.TOP
GATE_X, GATE_Z = shelf.GATE_X, shelf.GATE_Z
SHELF = shelf.SHELF
CLEARANCE = 2
BANK = "carn_hold_mouth"
GATE = "carn_dum_wall_gate"
POST = "carn_banner_post"
BANNER = "carn_banner"
SMALL = ("carn_banner", "carn_dragon_banner")
TURNS = {"NONE": None, "CLOCKWISE_90": Image.ROTATE_270, "CLOCKWISE_180": Image.ROTATE_180,
         "COUNTERCLOCKWISE_90": Image.ROTATE_90}
STREET_BOX = (150, 120, 60)
ROAD_BOX = (60, 100, 150)
BODY_BOX = (190, 60, 50)
GATE_BOX = (40, 60, 120)
HOLD_BOX = (120, 70, 30)
DECOR_BOX = (40, 130, 60)

# The paved courts: label, template, west, east, north, south. Paving pieces at deck 137, as the roads;
# decor may stand on them (it seats on their paving course, 137).
COURTS = [
    ("the hold's forecourt", "carn_road_court_forecourt", 4470, 4562, -7585, -7558),
    ("the forecourt's neck", "carn_road_court_neck", 4497, 4506, -7594, -7586),
    ("the gate court", "carn_road_court_gate", 4444, 4576, -7521, -7506),
    ("the gate approach", "carn_road_court_approach", 4498, 4534, -7505, -7480),
    ("the bank lane's mouth", "carn_road_court_mouth", 4548, 4557, -7525, -7522),
    ("the north yard", "carn_road_court_yard", 4445, 4560, -7731, -7711),
]
COURT_PIECES = [(stem, west, north) for _, stem, west, east, north, south in COURTS]

# The road pieces: template, west, north, turn. C1 z -7,620..-7,611, C2 z -7,678..-7,669.
ROADS = [
    ('carn_road_straight', 4359, -7620, 'CLOCKWISE_90'), ('carn_road_straight', 4375, -7620, 'CLOCKWISE_90'),
    ('carn_road_straight', 4391, -7620, 'CLOCKWISE_90'), ('carn_road_straight', 4407, -7620, 'CLOCKWISE_90'),
    ('carn_road_cross', 4423, -7620, 'NONE'), ('carn_road_straight', 4433, -7620, 'CLOCKWISE_90'),
    ('carn_road_straight', 4449, -7620, 'CLOCKWISE_90'), ('carn_road_straight', 4465, -7620, 'CLOCKWISE_90'),
    ('carn_road_straight', 4481, -7620, 'CLOCKWISE_90'), ('carn_road_cross', 4497, -7620, 'NONE'),
    ('carn_road_straight', 4507, -7620, 'CLOCKWISE_90'), ('carn_road_straight', 4523, -7620, 'CLOCKWISE_90'),
    ('carn_road_straight', 4539, -7620, 'CLOCKWISE_90'), ('carn_road_straight', 4555, -7620, 'CLOCKWISE_90'),
    ('carn_road_straight', 4571, -7620, 'CLOCKWISE_90'), ('carn_road_cross', 4587, -7620, 'NONE'),
    ('carn_road_straight', 4597, -7620, 'CLOCKWISE_90'), ('carn_road_straight', 4613, -7620, 'CLOCKWISE_90'),
    ('carn_road_straight', 4391, -7678, 'CLOCKWISE_90'), ('carn_road_straight', 4407, -7678, 'CLOCKWISE_90'),
    ('carn_road_cross', 4423, -7678, 'NONE'), ('carn_road_straight', 4433, -7678, 'CLOCKWISE_90'),
    ('carn_road_straight', 4449, -7678, 'CLOCKWISE_90'), ('carn_road_straight', 4465, -7678, 'CLOCKWISE_90'),
    ('carn_road_straight', 4481, -7678, 'CLOCKWISE_90'), ('carn_road_cross', 4497, -7678, 'NONE'),
    ('carn_road_straight', 4507, -7678, 'CLOCKWISE_90'), ('carn_road_straight', 4523, -7678, 'CLOCKWISE_90'),
    ('carn_road_straight', 4539, -7678, 'CLOCKWISE_90'), ('carn_road_straight', 4555, -7678, 'CLOCKWISE_90'),
    ('carn_road_straight', 4571, -7678, 'CLOCKWISE_90'), ('carn_road_cross', 4587, -7678, 'NONE'),
    ('carn_road_straight', 4597, -7678, 'CLOCKWISE_90'), ('carn_road_straight', 4423, -7668, 'NONE'),
    ('carn_road_straight', 4423, -7652, 'NONE'), ('carn_road_straight', 4423, -7636, 'NONE'),
    ('carn_road_straight', 4587, -7668, 'NONE'), ('carn_road_straight', 4587, -7652, 'NONE'),
    ('carn_road_straight', 4587, -7636, 'NONE'), ('carn_road_straight', 4497, -7610, 'NONE'),
    ('carn_road_straight', 4497, -7694, 'NONE'), ('carn_road_straight', 4497, -7710, 'NONE'),
    ('carn_road_straight', 4548, -7557, 'NONE'), ('carn_road_straight', 4548, -7541, 'NONE'),
]

# The buildings in build order: the hold mouth and the wall gate first, then Row A (south edge
# -7,588), the forecourt flanks (south edge -7,564), Row B (south edge -7,623), Row C (south edge
# -7,649), the farm and hut east of the E lane, Row D with its two barracks (south edge -7,681),
# Row E (south edge -7,733), the two bank towers, the storehouse east of the bank and the house
# west of the bank's foot. All at their own turn - none is turned.
BUILDINGS = [
    ('carn_town_house_a', 4353, -7606), ('carn_dum_house', 4375, -7608), ('carn_town_house_a', 4396, -7606),
    ('carn_dum_house', 4418, -7608), ('carn_town_house_b', 4439, -7607), ('carn_town_hall', 4461, -7609),
    ('carn_town_house_a', 4508, -7606), ('carn_dum_house', 4530, -7608), ('carn_town_house_a', 4551, -7606),
    ('carn_dum_house', 4573, -7608), ('carn_town_house_b', 4594, -7607), ('carn_town_house_b', 4611, -7607),
    ('carn_dum_farmhouse_2', 4433, -7641), ('carn_town_house_a', 4453, -7641), ('carn_house_timber_b', 4475, -7638),
    ('carn_town_house_a', 4507, -7641), ('carn_house_timber_b', 4529, -7638), ('carn_town_house_b', 4551, -7642),
    ('carn_house_timber_c', 4568, -7640), ('carn_house_timber_b', 4616, -7638), ('carn_house_timber_b', 4434, -7664),
    ('carn_house_timber_c', 4456, -7666), ('carn_dum_storehouse', 4476, -7664), ('carn_barn', 4507, -7665),
    ('carn_house_timber_c', 4528, -7666), ('carn_house_timber_b', 4548, -7664), ('carn_house_timber_a', 4570, -7665),
    ('carn_village_farm', 4598, -7652), ('carn_town_hut', 4616, -7662), ('carn_dum_barracks', 4419, -7710),
    ('carn_dum_house', 4462, -7701), ('carn_town_house_b', 4482, -7700), ('carn_town_house_a', 4507, -7699),
    ('carn_dum_house', 4529, -7701), ('carn_town_house_b', 4550, -7700), ('carn_dum_barracks', 4565, -7710),
    ('carn_house_timber_b', 4447, -7748), ('carn_dum_storehouse', 4469, -7748), ('carn_dum_barn_2', 4487, -7747),
    ('carn_dum_storehouse', 4515, -7748), ('carn_house_timber_b', 4533, -7748), ('carn_dum_house', 4363, -7584),
    ('carn_town_house_a', 4384, -7582), ('carn_dum_house', 4406, -7584), ('carn_town_house_b', 4427, -7583),
    ('carn_town_hut', 4444, -7577), ('carn_town_house_a', 4571, -7582), ('carn_town_house_b', 4593, -7583),
    ('carn_town_hut', 4610, -7577), ('carn_dum_storehouse', 4586, -7540), ('carn_dum_house', 4397, -7550),
    ('carn_hold_mouth', 4484, -7557), ('carn_dum_wall_gate', 4487, -7479), ('carn_dum_tower', 4418, -7546),
    ('carn_dum_tower', 4562, -7546),
]

# Decor: forecourt, gate court, gate approach kerbs, north yard, cross-street kerbs, back lane, then the siege
# park in the western block (x 4,360..4,416 by z -7,666..-7,621): 3 trebuchets and 3 siege towers at mixed
# turns - two turned CLOCKWISE_90 and one CLOCKWISE_180.
DECOR = [
    ('carn_banner_post', 4486, -7565), ('carn_banner', 4487, -7564), ('carn_banner_post', 4511, -7565),
    ('carn_banner', 4512, -7564), ('carn_plaza_spire', 4472, -7572), ('carn_plaza_spire', 4554, -7572),
    ('carn_brazier_post', 4490, -7560), ('carn_brazier_post', 4512, -7560), ('carn_brazier_post', 4474, -7560),
    ('carn_brazier_post', 4528, -7560), ('carn_brazier_post', 4488, -7584), ('carn_brazier_post', 4516, -7584),
    ('carn_bone_pile', 4471, -7560), ('carn_bone_pile', 4560, -7560), ('carn_town_well', 4458, -7520),
    ('carn_banner_post', 4494, -7509), ('carn_banner', 4495, -7508), ('carn_banner_post', 4525, -7509),
    ('carn_banner', 4526, -7508), ('carn_plaza_spire', 4446, -7519), ('carn_plaza_spire', 4570, -7519),
    ('carn_brazier_post', 4450, -7508), ('carn_brazier_post', 4478, -7508), ('carn_brazier_post', 4544, -7508),
    ('carn_brazier_post', 4566, -7508), ('carn_bone_pile', 4548, -7508), ('carn_brazier_post', 4502, -7486),
    ('carn_brazier_post', 4530, -7486), ('carn_trebuchet', 4470, -7731), ('carn_siege_tower', 4540, -7729),
    ('carn_banner_post', 4492, -7714), ('carn_banner', 4493, -7713), ('carn_banner_post', 4509, -7714),
    ('carn_banner', 4510, -7713), ('carn_plaza_spire', 4450, -7717), ('carn_plaza_spire', 4487, -7725),
    ('carn_plaza_spire', 4511, -7725), ('carn_brazier_post', 4462, -7712), ('carn_brazier_post', 4516, -7712),
    ('carn_brazier_post', 4534, -7712), ('carn_brazier_post', 4484, -7712), ('carn_bone_pile', 4462, -7726),
    ('carn_bone_pile', 4519, -7714), ('carn_brazier_post', 4435, -7621), ('carn_brazier_post', 4452, -7621),
    ('carn_brazier_post', 4551, -7621), ('carn_brazier_post', 4583, -7621), ('carn_brazier_post', 4440, -7668),
    ('carn_brazier_post', 4575, -7668), ('carn_bone_pile', 4458, -7647), ('carn_bone_pile', 4520, -7647),
    ('carn_banner_post', 4478, -7648), ('carn_banner', 4479, -7647), ('carn_banner_post', 4540, -7648),
    ('carn_banner', 4541, -7647),
    ('carn_trebuchet', 4360, -7648), ('carn_siege_tower', 4373, -7662),
    ('carn_trebuchet', 4384, -7644, 'CLOCKWISE_90'), ('carn_siege_tower', 4383, -7666, 'CLOCKWISE_90'),
    ('carn_trebuchet', 4406, -7664, 'CLOCKWISE_180'), ('carn_siege_tower', 4408, -7639),
]

CAPTION = [
    "The dense plan on the shelf's own ground, 3 pixels a block, north up: %d pieces - %d buildings (hold mouth in the bank's north face,",
    "wall gate on the ring's gate, 2 barracks, 2 towers, the hall), %d road pieces on 2 cross streets and 3 lanes, %d paved court pieces, %d decor (7 spires,",
    "22 braziers, 8 banner posts with banners, 7 bone piles, the well, 4 trebuchets and 4 siege towers - the western siege park has 3 of each).",
    "The courts are pieces (`carn_road_court_*`: forecourt, neck, gate court, gate approach, lane's mouth, north yard) and deck at 137 like the roads.",
    "Tiles are `carn_dum_pieces.py --tiles 3`. Rows: A faces the forecourt; B and C face C1 (z -7,620..-7,611) and C2 (z -7,678..-7,669),",
    "split by the lanes W (x 4,423..4,432) and E (x 4,587..4,596); D faces C2 from the north with the barracks on its corners; E is the",
    "north row on the yard. M is the main street (x 4,497..4,506). The hold mouth 4,484..4,517 by -7,557..-7,528 is cut into the",
    "bank (801 cells on the bank, 219 flat); the wall gate 4,487..4,542 by -7,479..-7,461 stands on 4,515, -7,470; the towers 4,418 and",
    "4,562, -7,546. The siege park fills the western block (x 4,360..4,416 by z -7,666..-7,621): 3 trebuchets and 3 siege towers, turned.",
    "Checks: 0 overlaps (banner on its post only; decor may stand on a court); every piece but the wall gate 2 clear of the wall and inside the ring;",
    "every piece but the hold mouth on the flat 136; no building or road on a court; the hold covers no wall or tower; the wall gate covers",
    "the gate; every court cell flat 136 off the wall and inside the ring. Nothing here is placed in a world. Layered file: `...-true-size.psd`.",
]



def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return ImageFont.truetype(path, 13), ImageFont.truetype(path, 11), ImageFont.truetype(path, 9)
    except OSError:
        face = ImageFont.load_default()
        return face, face, face


def tile(name, turn="NONE"):
    path = TILES / (name + ".png")
    if not path.exists():
        raise SystemExit("missing tile %s - run `python tools/carn_dum_pieces.py --tiles 3` first" % path)
    art = Image.open(path).convert("RGBA")
    if TURNS[turn] is not None:
        art = art.transpose(TURNS[turn])
    return art


def box_of(piece):
    """Template, west, north[, turn] -> west, east, north, south of the piece's own frame."""
    name, west, north = piece[0], piece[1], piece[2]
    turn = piece[3] if len(piece) > 3 else "NONE"
    art = tile(name, turn)
    return (west, west + art.size[0] // SCALE - 1, north, north + art.size[1] // SCALE - 1)


def cells_of(box):
    return [(x, z) for x in range(box[0], box[1] + 1) for z in range(box[2], box[3] + 1)]


def px(x, z):
    return LEFT + (x - X0) * SCALE, TOP + (z - Z0) * SCALE


def check(heights, geom):
    """Counts every fault against the ring's wall, its towers, the flat and the bank."""
    wall = geom["wall"]
    inside = shelf.inside_of(wall)
    clear = set()
    for (x, z) in wall:
        for dx in range(-CLEARANCE, CLEARANCE + 1):
            for dz in range(-CLEARANCE, CLEARANCE + 1):
                clear.add((x + dx, z + dz))
    counts = {"overlap": 0, "near": 0, "flat": 0, "outside": 0, "window": 0, "gate": 0, "tower": 0, "low": 0,
              "wall": 0, "court": 0, "plaza": 0, "banner": 0}
    plaza_cells = {}
    for label, stem, west, east, north, south in COURTS:
        box = box_of((stem, west, north))
        if box != (west, east, north, south):
            print("FAIL court %-22s: template %s covers %s, not the box %s"
                  % (label, stem, box, (west, east, north, south)))
            counts["plaza"] += 1
        for x in range(west, east + 1):
            for z in range(north, south + 1):
                plaza_cells[(x, z)] = label
                if not (X0 <= x <= X1 and Z0 <= z <= Z1):
                    print("FAIL court %-22s: %d,%d off the window" % (label, x, z))
                    counts["plaza"] += 1
                elif heights.get((x, z)) != SHELF:
                    print("FAIL court %-22s: ground %s at %d,%d" % (label, heights.get((x, z)), x, z))
                    counts["plaza"] += 1
                elif (x, z) in wall:
                    print("FAIL court %-22s: on the wall's %s at %d,%d" % (label, wall[(x, z)], x, z))
                    counts["plaza"] += 1
                elif (x, z) not in inside:
                    print("FAIL court %-22s: outside the ring at %d,%d" % (label, x, z))
                    counts["plaza"] += 1

    taken = {}
    stats = {"bank_flat": 0, "building": 0, "building_bank": 0, "road": 0, "decor": 0, "court": 0}
    for kind, items in (("court", COURT_PIECES), ("road", ROADS), ("building", BUILDINGS), ("decor", DECOR)):
        for piece in items:
            name, west, north = piece[0], piece[1], piece[2]
            box = box_of(piece)
            cells = cells_of(box)
            gate = name == GATE
            hold = name == BANK
            banner = name in SMALL
            off_window = [p for p in cells if not (X0 <= p[0] <= X1 and Z0 <= p[1] <= Z1)]
            if off_window:
                print("FAIL %-24s %d,%d: %d cells off the window" % (name, west, north, len(off_window)))
                counts["window"] += 1
            if banner:
                host = taken.get((west, north))
                if not host or host[0] != POST:
                    print("FAIL %-24s %d,%d: a banner is not on a banner post's centre cell" % (name, west, north))
                    counts["banner"] += 1
            else:
                meets = [p for p in cells if p in taken and not (kind == "decor" and taken[p][1] == "court")]
                if meets:
                    print("FAIL %-24s %d,%d: %d cells meet %s" % (name, west, north, len(meets), taken[meets[0]][0]))
                    counts["overlap"] += 1
                if kind in ("road", "building"):
                    on_court = [p for p in cells if p in plaza_cells]
                    if on_court:
                        print("FAIL %-24s %d,%d: %d cells on %s" % (name, west, north, len(on_court),
                                                                     plaza_cells[on_court[0]]))
                        counts["court"] += 1
                for p in cells:
                    taken[p] = (name, kind)
                if kind == "building" and not gate:
                    stats["building"] += len(cells)
                    stats["building_bank"] += sum(1 for p in cells if SHELF < heights.get(p, 0) <= shelf.BANK_CREST)
                elif kind == "road":
                    stats["road"] += len(cells)
                elif kind == "court":
                    stats["court"] += len(cells)
                elif kind == "decor":
                    stats["decor"] += len(cells)
            if gate:
                if not (box[0] <= GATE_X <= box[1] and box[2] <= GATE_Z <= box[3]):
                    print("FAIL %-24s %d,%d: does not cover the gate %d, %d" % (name, west, north, GATE_X, GATE_Z))
                    counts["gate"] += 1
                continue
            near = [p for p in cells if p in clear]
            outside = [p for p in cells if p not in inside]
            if near:
                print("FAIL %-24s %d,%d: %d cells inside the ring's two-block line" % (name, west, north, len(near)))
                counts["near"] += 1
            if outside:
                print("FAIL %-24s %d,%d: %d cells outside the ring" % (name, west, north, len(outside)))
                counts["outside"] += 1
            if hold:
                on_wall = [p for p in cells if p in wall]
                on_tower = [p for p in cells if wall.get(p) == "tower"]
                low = [p for p in cells if heights[p] < SHELF]
                high = [p for p in cells if heights[p] > shelf.BANK_CREST]
                if on_wall:
                    print("FAIL %-24s %d,%d: %d cells on the wall" % (name, west, north, len(on_wall)))
                    counts["wall"] += 1
                if on_tower:
                    print("FAIL %-24s %d,%d: %d cells on a tower" % (name, west, north, len(on_tower)))
                    counts["tower"] += 1
                if low:
                    print("FAIL %-24s %d,%d: %d cells below 136" % (name, west, north, len(low)))
                    counts["low"] += 1
                if high:
                    print("FAIL %-24s %d,%d: %d cells above 147" % (name, west, north, len(high)))
                    counts["flat"] += 1
                on_bank = sum(1 for p in cells if SHELF < heights[p] <= shelf.BANK_CREST)
                print("hold mouth %d,%d: %d cells on the bank (137..147), %d on the flat"
                      % (west, north, on_bank, len(cells) - on_bank))
            else:
                off_flat = [p for p in cells if heights.get(p) != SHELF]
                if off_flat:
                    print("FAIL %-24s %d,%d: %d cells off the flat at 136 (%d,%d = %s)" %
                          (name, west, north, len(off_flat), off_flat[0][0], off_flat[0][1],
                           heights.get(off_flat[0])))
                    counts["flat"] += 1
    faults = sum(counts.values())
    return wall, inside, counts, plaza_cells, taken, stats, faults


def counts_of(items):
    out = {}
    for piece in items:
        out[piece[0]] = out.get(piece[0], 0) + 1
    return out


def main():
    ground = shelf.load_ground()
    heights = {pos: value[0] for pos, value in ground.items()}
    geom = shelf.trace(heights)
    wall, inside, counts, plaza_cells, taken, stats, faults = check(heights, geom)
    flat_inside = sum(1 for p in inside if heights.get(p) == SHELF)
    print("ring: %d columns walked, %d towers; inside %d (flat %d)"
          % (len(geom["stops"]), len(geom["spots"]), len(inside), flat_inside))
    print("pieces %d: %d buildings, %d road pieces, %d paved courts, %d decor; %d court cells"
          % (len(BUILDINGS) + len(ROADS) + len(COURTS) + len(DECOR), len(BUILDINGS), len(ROADS),
             len(COURTS), len(DECOR), len(plaza_cells)))
    for title, items in (("buildings", BUILDINGS), ("roads", ROADS), ("courts", COURT_PIECES), ("decor", DECOR)):
        tally = counts_of(items)
        print("  %s: %s" % (title, ", ".join("%s %d" % (k.replace("carn_", ""), v) for k, v in sorted(tally.items()))))
    used = set(plaza_cells)
    for items in (ROADS, BUILDINGS, DECOR):
        for piece in items:
            used.update(cells_of(box_of(piece)))
    used_flat = sum(1 for p in used if heights.get(p) == SHELF)
    print("ground: buildings %d cells (%d on the flat, %d on the bank; the wall gate not counted), roads %d, courts %d, decor %d"
          % (stats["building"], stats["building"] - stats["building_bank"], stats["building_bank"],
             stats["road"], stats["court"], stats["decor"]))
    print("flat at 136 used: %d of %d (%.1f%%); flat free: %d"
          % (used_flat, flat_inside, 100.0 * used_flat / flat_inside, flat_inside - used_flat))
    print("plan check: %d faults (%s)"
          % (faults, ", ".join("%s %d" % (k, v) for k, v in counts.items() if v)))
    if faults:
        print("refused: nothing is written")
        return 1

    ground_img = shelf.draw(heights, wall, inside, labels=False, captions=False)
    wide, deep = ground_img.size

    print("courts: %d paving pieces, %d cells" % (len(COURTS), len(plaza_cells)))

    layers = [("00 the shelf, 3 pixels a block", ground_img.convert("RGBA"))]
    flat = ground_img.convert("RGBA")
    index = 0
    for kind, items in (("court", COURT_PIECES), ("road", ROADS), ("building", BUILDINGS), ("decor", DECOR)):
        for piece in items:
            index += 1
            art = tile(piece[0], piece[3] if len(piece) > 3 else "NONE")
            x, y = px(piece[1], piece[2])
            flat.alpha_composite(art, (x, y))
            layers.append(("%03d %s %d,%d" % (index, piece[0], piece[1], piece[2]), art, x, y))

    plan = flat.convert("RGB")
    font, small, tiny = fonts()
    paint = ImageDraw.Draw(plan)
    y = ground_img.height - shelf.BOTTOM + 8
    lines = [CAPTION[0] % (len(BUILDINGS) + len(ROADS) + len(COURTS) + len(DECOR), len(BUILDINGS)),
             CAPTION[1] % (len(ROADS), len(COURTS), len(DECOR))] + CAPTION[2:]
    for line in lines:
        paint.text((LEFT, y), line, font=small, fill=(40, 40, 40))
        y += 15
    plan.save(PLAN)
    print("wrote", PLAN, plan.size)

    doc = PSDImage.new("RGB", (wide, deep), color=(250, 250, 248))
    doc.create_pixel_layer(layers[0][1], name=layers[0][0], top=0, left=0)
    for name, art, x, y in layers[1:]:
        doc.create_pixel_layer(art, name=name, top=y, left=x)
    doc.save(PSD)
    print("wrote", PSD, "%d layers" % len(layers))

    overlay = Image.new("RGBA", ground_img.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)

    def outline(piece, colour, width=2):
        box = box_of(piece)
        x0, y0 = px(box[0], box[2])
        x1, y1 = px(box[1] + 1, box[3] + 1)
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], outline=colour + (255,), width=width)

    for _, west, east, north, south in ((c[0], c[2], c[3], c[4], c[5]) for c in COURTS):
        x0, y0 = px(west, north)
        x1, y1 = px(east + 1, south + 1)
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], outline=STREET_BOX + (255,), width=2)
    for piece in ROADS:
        outline(piece, ROAD_BOX, 1)
    for piece in DECOR:
        if piece[0] in SMALL:
            continue
        outline(piece, DECOR_BOX, 1)
    for piece in BUILDINGS:
        if piece[0] == GATE:
            colour = GATE_BOX
        elif piece[0] == BANK:
            colour = HOLD_BOX
        else:
            colour = BODY_BOX
        outline(piece, colour, 2)
        box = box_of(piece)
        x0, y0 = px(box[0], box[2])
        paint.text((x0 + 2, y0 + 1), piece[0].replace("carn_", ""), font=tiny, fill=(20, 20, 20),
                   stroke_width=2, stroke_fill=(250, 250, 248))
    lx = LEFT
    for label, colour in (("building", BODY_BOX), ("the ring's gate", GATE_BOX), ("the hold mouth", HOLD_BOX),
                          ("road piece", ROAD_BOX), ("decor", DECOR_BOX), ("paved court", STREET_BOX)):
        paint.rectangle([lx, 44, lx + 24, 54], outline=colour + (255,), width=2)
        paint.text((lx + 30, 42), label, font=small, fill=(20, 20, 20))
        lx += 30 + 7 * len(label) + 18
    overlay.save(OVERLAY)
    print("wrote", OVERLAY)

    # Read the layered file back and check every layer's name, place and size, and the merged picture.
    back = PSDImage.open(PSD)
    bad = 0
    print("read back: canvas %s, %d layers" % (back.size, len(back)))
    if back.size != (wide, deep):
        print("canvas %s, wanted %s" % (back.size, (wide, deep)))
        bad += 1
    if len(back) != len(layers):
        print("layer count %d, wanted %d" % (len(back), len(layers)))
        bad += 1
    wanted = [(layers[0][0], 0, 0, wide, deep)]
    wanted += [(name, x, y, x + art.size[0], y + art.size[1]) for name, art, x, y in layers[1:]]
    for (name, x, y, r, b), layer in zip(wanted, list(back)):
        if layer.name != name:
            print("layer %s, wanted %s" % (layer.name, name))
            bad += 1
        if tuple(layer.bbox) != (x, y, r, b):
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), (x, y, r, b)))
            bad += 1
    drawn = back.composite().convert("RGB")
    want = flat.convert("RGB")
    diff = ImageChops.difference(drawn, want).getbbox()
    print("merged picture: %s" % ("the same" if diff is None else "differs at %s" % (diff,)))
    if diff is not None:
        bad += 1
    print("check: %s" % ("ok" if not bad else "%d problems" % bad))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
