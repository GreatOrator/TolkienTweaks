#!/usr/bin/env python3
"""Draws a dense Himbar from the same pieces Urugarth's compound stands on.

    python tools/carn_himbar_dense.py

Himbar's wall is 149 by 115 blocks with its gate in the north wall - the line `Pins.EXTRA` holds. This
sheet fills that ground the way the owner fills his shelf: three rows of houses that touch one another, a
ten-wide street of the road kit down the middle, two ten-wide cross streets of the same kit, the hall and
the big workshops closing the rows, two farms outside the south wall.

The tool measures every piece from its own `.nbt`, checks the layout, and refuses to draw if two bodies
meet, if a body stands in the wall, or if a street piece leaves its street. Nothing here is placed.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_dum_pieces as kit  # noqa: E402
import carn_himbar_plan as plan  # noqa: E402

OUT = ROOT / "docs/images/carn-dum-himbar-dense.png"

# The sheet's ground, six pixels to the block.
X0, X1, Z0, Z1 = 4420, 4700, -8050, -7845
SCALE = 5
# Himbar's shelf: the 148 flat its pad makes. The wall stands on the flat and the whole town inside it, so the
# two are measured, not copied: `carn_shelf_sheet.ground` is the field the mod's pads read.
SHELF = (4490, -8030, 180, 180)   # the window the shelf is read over, and the level it stands at
SHELF_LEVEL = 148
# The wall: outer faces, six thick, and the ground a piece may stand on inside it.
WALL = (4511, 4620, -8006, -7894)
THICK = 6
INNER = (4517, 4614, -8000, -7900)
GATE = (4538, -8006)
BASTIONS = [(4511, -8006), (4603, -8006), (4511, -7911), (4603, -7911)]
# The streets: a name, and the ground it holds. The main street is ten wide, which is the road kit's width.
STREETS = {"main street": (4561, 4570, -8000, -7900),
           "cross 1": (4517, 4614, -7979, -7970),
           "cross 2": (4517, 4614, -7948, -7939)}
CROSS = ["cross 1", "cross 2"]
CROSS_NORTH = -7979

# The rows, north to south, on the ground the shelf really gives: four bands with a ten-wide street between each
# pair of the first three, the hall closing the south row. The main street is ten wide down the middle.
BODIES = [
    # row 1, its front on the first cross street
    ("carn_dum_house", 4517, -8000, 0), ("carn_house_timber_b", 4536, -8000, 0),
    ("carn_town_house_a", 4571, -8000, 0), ("carn_house_timber_c", 4591, -8000, 0),
    # row 2, the well and the spire in the east end's court
    ("carn_house_timber_a", 4517, -7969, 0), ("carn_dum_house", 4533, -7969, 0),
    ("carn_town_house_b", 4571, -7969, 0), ("carn_town_well", 4587, -7969, 0),
    ("carn_plaza_spire", 4600, -7969, 0),
    # row 3, shops, and a barn on its east end
    ("carn_house_timber_a", 4517, -7938, 0), ("carn_dum_storehouse", 4534, -7938, 0),
    ("carn_house_timber_a", 4571, -7938, 0), ("carn_barn", 4587, -7938, 0),
    # row 4, the hall and a house on the lane
    ("carn_town_hall", 4517, -7921, 0),
    ("carn_dum_house", 4571, -7921, 0), ("carn_house_timber_c", 4590, -7921, 0),
]
OUTSIDE = [("carn_village_farm", 4520, -7878, 0), ("carn_village_farm", 4590, -7878, 0)]


def pieces():
    """Every template the layout uses, its tight box and its top course by column, the box's own corner at 0,0."""
    out = {}
    for piece in kit.read_pieces():
        out[piece["name"]] = dict(
            cols={(x - piece["minx"], z - piece["minz"]): y for (x, z), y in piece["cols"].items()},
            low=piece["low"], high=piece["high"], filled=piece["filled"])
    return out


PIECES = pieces()


def turned(cols, turn):
    """The piece's columns after a turn, moved so its tight box starts at 0,0."""
    if turn == 90:
        moved = {(-z, x): y for (x, z), y in cols.items()}
    elif turn == 180:
        moved = {(-x, -z): y for (x, z), y in cols.items()}
    elif turn == 270:
        moved = {(z, -x): y for (x, z), y in cols.items()}
    else:
        moved = dict(cols)
    minx = min(x for x, z in moved)
    minz = min(z for x, z in moved)
    return {(x - minx, z - minz): y for (x, z), y in moved.items()}


def place(name, west, north, turn):
    cols = turned(PIECES[name]["cols"], turn)
    wide = max(x for x, z in cols) + 1
    deep = max(z for x, z in cols) + 1
    return dict(name=name, west=west, north=north, cols=cols, box=(west, west + wide - 1, north, north + deep - 1),
                wide=wide, deep=deep)


def streets():
    """The street pieces: the road kit the compound uses, stepped so neighbours overlap by three or four blocks."""
    rows = [("carn_road_straight", STREETS["main street"][0], north, 0)
            for north in [-8000, -7987, -7974, -7961, -7948, -7935, -7922, -7915]]
    for name in CROSS:
        for west in list(range(4517, 4600, 13)) + [4599]:
            rows.append(("carn_road_straight", west, STREETS[name][2], 90))
    rows.append(("carn_road_arch_point", STREETS["main street"][0] - 3, CROSS_NORTH + 5, 0))
    rows.append(("carn_road_arch_point", STREETS["main street"][0] - 3, CROSS_NORTH + 34, 0))
    return rows


def lap(a, b):
    return a[0] <= b[1] and b[0] <= a[1] and a[2] <= b[3] and b[2] <= a[3]


def inside(box, rect):
    return rect[0] <= box[0] and box[1] <= rect[1] and rect[2] <= box[2] and box[3] <= rect[3]


def shelf_heights():
    """The ground the mod's pads make, as `carn_shelf_sheet` reads it: the level every foot of the town must stand on."""
    import carn_shelf_sheet as field
    x0, z0, wide, deep = SHELF
    drawn, made, shelf, height, water = field.ground(x0, z0, wide, deep)
    return x0, z0, height


def check(bodies, street, farms):
    faults = 0
    x0, z0, height = shelf_heights()

    def on_shelf(piece):
        off = 0
        for (x, z) in piece["cols"]:
            wx, wz = piece["west"] + x, piece["north"] + z
            if not (x0 <= wx < x0 + height.shape[1] and z0 <= wz < z0 + height.shape[0]):
                off += 1
            elif height[wz - z0, wx - x0] != SHELF_LEVEL:
                off += 1
        return off

    for piece in bodies + street:
        if "arch" in piece["name"]:
            continue
        off = on_shelf(piece)
        if off:
            print("fault: %s at %d, %d stands off the shelf on %d columns"
                  % (piece["name"], piece["west"], piece["north"], off))
            faults += 1
    for body in bodies:
        if not inside(body["box"], INNER):
            print("fault: %s at %d, %d stands outside the wall: %s" % (body["name"], body["west"], body["north"],
                                                                      body["box"]))
            faults += 1
    for i, one in enumerate(bodies):
        for other in bodies[i + 1:]:
            if lap(one["box"], other["box"]):
                print("fault: %s and %s meet" % (one["name"], other["name"]))
                faults += 1
    bands = [STREETS["main street"]] + [STREETS[name] for name in CROSS]
    for piece in street:
        if "arch" not in piece["name"]:
            if not any(inside(piece["box"], band) for band in bands):
                print("fault: street piece %s at %d, %d leaves its street: %s"
                      % (piece["name"], piece["west"], piece["north"], piece["box"]))
                faults += 1
        for body in bodies:
            if lap(piece["box"], body["box"]):
                print("fault: street piece at %d, %d runs into %s" % (piece["west"], piece["north"], body["name"]))
                faults += 1
    for farm in farms:
        if farm["box"][2] <= WALL[3]:
            print("fault: %s at %d, %d stands inside the wall" % (farm["name"], farm["west"], farm["north"]))
            faults += 1
    return faults


RAMP = [(206, 186, 154), (178, 152, 120), (146, 118, 90), (108, 84, 66), (72, 54, 44)]
ROAD = [(196, 186, 160), (170, 160, 134), (146, 136, 112)]
EDGE, ROAD_EDGE = (54, 40, 32), (92, 82, 64)


def shade(y, low, high, ramp):
    if high <= low:
        return ramp[len(ramp) // 2]
    step = (y - low) * (len(ramp) - 1) / (high - low)
    return ramp[max(0, min(len(ramp) - 1, int(round(step))))]


def surface():
    xs = np.arange(X0, X1 + 1)
    zs = np.arange(Z0, Z1 + 1)
    XX, ZZ = np.meshgrid(xs, zs)
    H = np.asarray(plan.arda.heights(XX, ZZ))
    E = np.empty(H.shape, dtype=int)
    for i in range(H.shape[0]):
        for j in range(H.shape[1]):
            E[i, j] = plan.crag(int(xs[j]), int(zs[i]), int(H[i, j]))
    return E


def main():
    bodies = [place(*row) for row in BODIES]
    street = [place(*row) for row in streets()]
    farms = [place(*row) for row in OUTSIDE]
    faults = check(bodies, street, farms)
    if faults:
        print("refused: %d faults" % faults)
        return 1

    E = surface()
    wide = (X1 - X0 + 1) * SCALE
    deep = (Z1 - Z0 + 1) * SCALE
    img = Image.new("RGB", (wide + 40, deep + 170), (246, 244, 238))
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("arial.ttf", 15)
        small = ImageFont.truetype("arial.ttf", 12)
        tiny = ImageFont.truetype("arial.ttf", 11)
        big = ImageFont.truetype("arial.ttf", 24)
    except OSError:
        font = small = tiny = big = ImageFont.load_default()

    def px(x, z):
        return (20 + (x - X0) * SCALE, 60 + (z - Z0) * SCALE)

    for i in range(E.shape[0]):
        for j in range(E.shape[1]):
            a = px(X0 + j, Z0 + i)
            c = plan.band(int(E[i, j]))
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1],
                        fill=(max(0, c[0] - 26), max(0, c[1] - 24), max(0, c[2] - 20)))
    for i in range(1, E.shape[0]):
        for j in range(E.shape[1]):
            if (E[i, j] // 4) != (E[i - 1, j] // 4):
                a = px(X0 + j, Z0 + i)
                d.line([a[0], a[1], a[0] + SCALE - 1, a[1]], fill=(196, 192, 180))

    def box(rect, fill=None, outline=(60, 60, 60), width=1):
        a = px(rect[0], rect[2])
        b = px(rect[1] + 1, rect[3] + 1)
        d.rectangle([a[0], a[1], b[0], b[1]], fill=fill, outline=outline, width=width)

    def mass(piece, ramp, low, high, edge, shadow=0):
        cols, west, north = piece["cols"], piece["west"], piece["north"]
        if shadow:
            for (x, z) in cols:
                a = px(west + x + shadow, north + z + shadow)
                d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=(52, 48, 40))
        for (x, z), y in cols.items():
            a = px(west + x, north + z)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=shade(y, low, high, ramp))
        for (x, z) in cols:
            a = px(west + x, north + z)
            if (x, z - 1) not in cols:
                d.line([a[0], a[1], a[0] + SCALE - 1, a[1]], fill=edge)
            if (x, z + 1) not in cols:
                d.line([a[0], a[1] + SCALE - 1, a[0] + SCALE - 1, a[1] + SCALE - 1], fill=edge)
            if (x - 1, z) not in cols:
                d.line([a[0], a[1], a[0], a[1] + SCALE - 1], fill=edge)
            if (x + 1, z) not in cols:
                d.line([a[0] + SCALE - 1, a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=edge)

    # The streets' paving, then the wall, so a wall foot is never paved over.
    for name, rect in STREETS.items():
        box(rect, fill=(202, 194, 172), outline=(168, 158, 138))

    x0, x1, z0, z1 = WALL
    for rect in ((x0, x1, z0, z0 + THICK - 1), (x0, x1, z1 - THICK + 1, z1),
                 (x0, x0 + THICK - 1, z0, z1), (x1 - THICK + 1, x1, z0, z1)):
        box(rect, fill=(104, 98, 90), outline=(48, 42, 36), width=2)
    for west, north in BASTIONS:
        box((west, west + 17, north, north + 17), fill=(92, 86, 78), outline=(36, 32, 26), width=3)
    gate = place("carn_dum_wall_gate", GATE[0], GATE[1], 0)
    box(gate["box"], fill=(80, 70, 60), outline=(26, 20, 16), width=3)
    for step in range(gate["box"][0], gate["box"][1], 4):
        a = px(step, gate["box"][2])
        b = px(step, gate["box"][2] + THICK + 3)
        d.line([a[0], a[1], b[0], b[1]], fill=(58, 50, 42))

    low = min(min(p["cols"].values()) for p in street)
    high = max(max(p["cols"].values()) for p in street)
    for piece in street:
        for (x, z), y in piece["cols"].items():
            a = px(piece["west"] + x, piece["north"] + z)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=shade(y, low, high, ROAD))
    for piece in street:
        if "arch" not in piece["name"]:
            a = px(piece["box"][0], piece["box"][2])
            b = px(piece["box"][1] + 1, piece["box"][3] + 1)
            d.rectangle([a[0], a[1], b[0], b[1]], outline=(176, 166, 144))
            for corner in ((a[0], a[1]), (b[0], a[1]), (a[0], b[1]), (b[0], b[1])):
                d.ellipse([corner[0] - 2, corner[1] - 2, corner[0] + 2, corner[1] + 2], fill=(150, 138, 114))

    low = min(min(p["cols"].values()) for p in bodies + farms)
    high = max(max(p["cols"].values()) for p in bodies + farms)
    for piece in farms:
        mass(piece, [(198, 204, 172), (170, 178, 146), (140, 148, 120)], 0, 9, (70, 78, 52))
    for piece in bodies:
        mass(piece, RAMP, low, high, EDGE, shadow=1)
    for piece in bodies + farms:
        a = px(piece["box"][0], piece["box"][2])
        b = px(piece["box"][1] + 1, piece["box"][3] + 1)
        d.rectangle([a[0], a[1], b[0], b[1]], outline=(44, 30, 22))

    def label(text, x, z, fill=(34, 26, 20), face=None):
        d.text(px(x, z), text, font=face or tiny, fill=fill)

    label("gate", 4543, -8001, (250, 240, 228), font)
    label("main street", 4561, -7976)
    label("cross 1", 4520, -7976)
    label("cross 2", 4520, -7945)
    label("market", 4589, -7964)
    label("hall", 4522, -7917)
    label("farm", 4522, -7874)
    label("farm", 4592, -7874)

    total = len(bodies) + len(street) + len(farms) + 1 + len(BASTIONS)
    covered = sum(p["wide"] * p["deep"] for p in bodies)
    ground = (INNER[1] - INNER[0] + 1) * (INNER[3] - INNER[2] + 1)
    d.text((20, 12), "Himbar - a dense layout from Urugarth's own pieces, five pixels to the block",
           font=big, fill=(38, 30, 24))
    d.text((20, 38), "wall x %d..%d by z %d..%d, 149 by 115 | gate at %d in the north wall | %d pieces: %d bodies, "
                     "%d street pieces of the road kit, the gate and 4 bastions"
           % (x0, x1, z0, z1, GATE[0], total, len(bodies), len(street)), font=small, fill=(78, 68, 62))
    rows = ["Four rows of houses touch wall to wall, 21 and 22 deep, with two ten-wide cross streets of the same road "
            "kit and the hall closing the south row.",
            "The bodies cover %d of the %d columns inside the wall, %d%%; with the streets, the wall and the "
            "bastions the town uses %d%%." % (covered, ground, round(100 * covered / ground),
                                              round(100 * (covered + sum((r[1] - r[0] + 1) * (r[3] - r[2] + 1)
                                                                        for r in STREETS.values())) / ground)),
            "Nothing here is placed. Every box is checked before the sheet is drawn, and two pieces may not meet."]
    for i, line in enumerate(rows):
        d.text((20, deep + 76 + i * 17), line, font=small, fill=(90, 82, 76))
    d.line([20, deep + 44, 20 + 20 * SCALE, deep + 44], fill=(60, 60, 60), width=2)
    d.text((20 + 20 * SCALE + 8, deep + 36), "20 blocks", font=small, fill=(60, 60, 60))
    d.line([wide - 44, 38, wide - 44, 86], fill=(60, 60, 60), width=2)
    d.text((wide - 50, 18), "N", font=font, fill=(60, 60, 60))
    img.save(OUT)
    print("wrote", OUT, img.size, "pieces", total, "bodies", len(bodies), "street", len(street),
          "bodies cover %d%%" % round(100 * covered / ground))
    return 0


if __name__ == "__main__":
    sys.exit(main())
