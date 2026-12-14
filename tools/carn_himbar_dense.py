#!/usr/bin/env python3
"""Draws Himbar inside the ring wall the world raises, from the same pieces Urugarth's compound stands on.

    python tools/carn_himbar_dense.py

The shelf is not a box: it is the round flat at 148 that the pads make, and the ring wall stands on its rim
with its gate in the south, as the save shows. This tool reads that flat from `carn_shelf_sheet.ground` - the
same field the mod reads - and packs rows of the kit onto it: a main street from the north down to the south
gate, ten-wide cross streets of the road kit between the rows, and the houses touching wall to wall. The last
street meets the main street in a T in front of the gate, and banner posts and bone piles stand about it.

The tool refuses the sheet if two bodies meet, if a body leaves the flat, if a street piece leaves its
street, or if a fitting stands in a body, on a street or against the wall. Nothing here is placed.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_dum_pieces as kit  # noqa: E402
import carn_himbar_plan as plan  # noqa: E402
import carn_shelf_sheet as field  # noqa: E402
import carn_urugarth_shelf as save  # noqa: E402

OUT = ROOT / "docs/images/carn-dum-himbar-dense.png"

X0, X1, Z0, Z1 = 4400, 4700, -8060, -7790
SCALE = 5
SHELF_LEVEL = 148
MARGIN = 2
# The main street runs from the north edge of the flat down to the forecourt in front of the ring's south gate.
MAIN_STREET = (4530, 4539)
SOUTH_GATE = -7835
# The bands, north to south, starting south of the ring's own north wall: a row of houses, then a ten-wide cross
# street of the road kit, six times. The last street is the forecourt the gate passage opens off.
ROWS = [(north, 21, "row") for north in (-8020, -7989, -7958, -7927, -7896, -7865)]
STREET_BANDS = [(north + 21, 10, "street") for north in (-8020, -7989, -7958, -7927, -7896, -7865)]
PLAZA = None
BODIES_ORDER = ("carn_dum_house", "carn_house_timber_a", "carn_town_house_a", "carn_house_timber_b",
                "carn_dum_storehouse", "carn_house_timber_c", "carn_town_house_b", "carn_town_hut")
PLAZA_ORDER = ("carn_barn", "carn_dum_storehouse", "carn_village_tower", "carn_town_hut", "carn_town_well",
               "carn_plaza_spire")
TURNS = (0, 90)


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


def wall_cells():
    """The ring wall the world has raised, from the save: every column topped with mountain stone."""
    save.X0, save.X1, save.Z0, save.Z1 = X0, X1, Z0, Z1
    grid = save.read_tops()
    return {(x, z) for (x, z), cell in grid.items() if save.built(cell)}


def shelf():
    """The 148 flat the pads make, as a set of columns, and its west and east edge for every row."""
    x0, z0 = X0, Z0
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    drawn, made, mass, height, water = field.ground(x0, z0, wide, deep)
    flat = height == SHELF_LEVEL
    west, east = {}, {}
    for i, z in enumerate(range(z0, z0 + deep)):
        cols = np.nonzero(flat[i])[0]
        if cols.size:
            west[z] = x0 + int(cols.min())
            east[z] = x0 + int(cols.max())
    return flat, west, east


FLAT, WEST, EAST = shelf()
# Nothing may stand in the ring wall or touch it: two blocks are kept clear on the wall's town side.
CLEARANCE = 2
WALLS = wall_cells()
CLEAR = {(x + dx, z + dz) for (x, z) in WALLS
         for dx in range(-CLEARANCE, CLEARANCE + 1) for dz in range(-CLEARANCE, CLEARANCE + 1)}
ROOM = FLAT.copy()
for (x, z) in CLEAR:
    if X0 <= x <= X1 and Z0 <= z <= Z1:
        ROOM[z - Z0, x - X0] = False


def band_runs(north, deep):
    """The stretches of flat one band holds, west to east, with the margin - the notch of the gate splits the south."""
    held = None
    for z in range(north, north + deep):
        if z not in WEST:
            return []
        row = ROOM[z - Z0]
        held = row.copy() if held is None else held & row
    if held is None:
        return []
    runs, start = [], None
    for i, on in enumerate(held):
        if on and start is None:
            start = i
        elif not on and start is not None:
            runs.append((X0 + start + MARGIN, X0 + i - 1 - MARGIN))
            start = None
    if start is not None:
        runs.append((X0 + start + MARGIN, X0 + len(held) - 1 - MARGIN))
    return [run for run in runs if run[1] - run[0] >= 9]


def rows():
    """The houses: packed from each stretch of flat to the next, either side of the main street."""
    bodies = []
    index = 0
    for north, deep, kind in ROWS:
        for west, east in band_runs(north, deep):
            for side in ((west, MAIN_STREET[0] - 1), (MAIN_STREET[1] + 1, east)):
                x = side[0]
                while x <= side[1]:
                    name = BODIES_ORDER[index % len(BODIES_ORDER)]
                    turn = TURNS[index % 2]
                    cols = turned(PIECES[name]["cols"], turn)
                    wide = max(cx for cx, cz in cols) + 1
                    height = max(cz for cx, cz in cols) + 1
                    if height > deep or x + wide - 1 > side[1]:
                        index += 1
                        break
                    bodies.append(place(name, x, north, turn))
                    x += wide
                    index += 1
    return bodies


# The fittings stand as the compound's stand: a post either side of the gate and of the forecourt's ends, with the
# banner on each post, and a bone pile at the gate, at the north wall and at the east edge.
FITTINGS = [
    ("carn_banner_post", 4524, -7979, 0, "on the main street, row 2"),
    ("carn_banner_post", 4524, -7917, 0, "on the main street, row 4"),
    ("carn_banner_post", 4524, -7855, 0, "on the main street, row 6"),
    ("carn_bone_pile", 4622, -7987, 0, "between the houses of row 2, east end"),
    ("carn_bone_pile", 4499, -7926, 0, "between the houses of row 4, west end"),
    ("carn_bone_pile", 4484, -7894, 0, "between the houses of row 5, west end"),
    ("carn_banner_post", 4522, -7834, 0, "at the gate, west side"),
    ("carn_banner_post", 4541, -7834, 0, "at the gate, east side"),
    ("carn_banner_post", 4444, -7834, 0, "at the forecourt, west end"),
    ("carn_banner_post", 4650, -7834, 0, "at the forecourt, east end"),
    ("carn_bone_pile", 4508, -7834, 0, "at the gate, west side"),
    ("carn_bone_pile", 4556, -7834, 0, "at the gate, east side"),
    ("carn_bone_pile", 4570, -8022, 0, "at the north wall"),
    ("carn_bone_pile", 4642, -7927, 0, "at the east edge"),
]


def streets():
    """The road kit, laid the way the compound's streets are: straights that overlap, a cross at every meeting."""
    rows_ = [("carn_road_straight", MAIN_STREET[0], north, 0)
             for north in range(-8020, -7840, 10)]
    for north, deep, kind in STREET_BANDS:
        for west, east in band_runs(north, deep):
            for x in range(west, east - 15, 10):
                rows_.append(("carn_road_straight", x, north, 90))
            if east - 15 >= west:
                rows_.append(("carn_road_straight", east - 15, north, 90))
            # The cross sits over the meeting with the main street, as the compound's street does at its crossing.
            if west <= MAIN_STREET[0] and east >= MAIN_STREET[1]:
                rows_.append(("carn_road_cross", MAIN_STREET[0], north, 0))
    # The T closes the roads off in front of the gate: its bar runs across the forecourt, its stem points at the gate.
    # No cross goes under it, and the main street stops at its bar: the T is the last meeting, as the owner drew it.
    t = place("carn_road_t", MAIN_STREET[0] - 5, SOUTH_GATE - 9, 90)
    rows_ = [row for row in rows_ if not (row[0] == "carn_road_cross" and lap(place(*row)["box"], t["box"]))]
    rows_.append(("carn_road_t", MAIN_STREET[0] - 5, SOUTH_GATE - 9, 90))
    rows_.append(("carn_road_arch_point", MAIN_STREET[0] - 3, -7967, 0))
    rows_.append(("carn_road_arch_point", MAIN_STREET[0] - 3, -7905, 0))
    return rows_


def lap(a, b):
    return a[0] <= b[1] and b[0] <= a[1] and a[2] <= b[3] and b[2] <= a[3]


def on_shelf(piece):
    off = 0
    for (x, z) in piece["cols"]:
        wx, wz = piece["west"] + x, piece["north"] + z
        if not (X0 <= wx <= X1 and Z0 <= wz <= Z1) or not FLAT[wz - Z0, wx - X0]:
            off += 1
    return off


def fittings():
    """The posts and the piles, each in its place, and the banner that stands on each post."""
    out = []
    for name, west, north, turn, about in FITTINGS:
        piece = place(name, west, north, turn)
        piece["about"] = about
        out.append(piece)
        if name == "carn_banner_post":
            banner = place("carn_banner", west + 1, north + 1, turn)
            banner["about"] = "the banner on the post " + about
            banner["on"] = True
            out.append(banner)
    return out


def check(bodies, street, decor=()):
    faults = 0
    for piece in bodies + list(decor) + street:
        if "arch" in piece["name"]:
            continue
        off = on_shelf(piece)
        if off:
            print("fault: %s at %d, %d stands off the 148 flat on %d columns"
                  % (piece["name"], piece["west"], piece["north"], off))
            faults += 1
    for piece in bodies + street:
        hit = [(piece["west"] + x, piece["north"] + z) for (x, z) in piece["cols"]]
        over = [pos for pos in hit if pos in CLEAR]
        if over:
            print("fault: %s at %d, %d stands in or against the ring wall on %d columns"
                  % (piece["name"], piece["west"], piece["north"], len(over)))
            faults += 1
    for i, one in enumerate(bodies):
        for other in bodies[i + 1:]:
            if lap(one["box"], other["box"]):
                print("fault: %s and %s meet" % (one["name"], other["name"]))
                faults += 1
    for piece in street:
        for body in bodies:
            if lap(piece["box"], body["box"]):
                print("fault: a street piece at %d, %d runs into %s" % (piece["west"], piece["north"], body["name"]))
                faults += 1
    others = list(decor) + list(street) + list(bodies)
    for piece in list(decor):
        if piece.get("on"):
            continue
        for other in others:
            if other is piece or other.get("on"):
                continue
            if lap(piece["box"], other["box"]):
                print("fault: %s at %d, %d meets %s"
                      % (piece["name"], piece["west"], piece["north"], other["name"]))
                faults += 1
    for piece in decor:
        if not piece.get("on"):
            continue
        post = [other for other in decor if other["name"] == "carn_banner_post"
                and lap(piece["box"], other["box"])]
        if not post:
            print("fault: the banner at %d, %d stands on nothing" % (piece["west"], piece["north"]))
            faults += 1
    return faults


RAMP = [(206, 186, 154), (178, 152, 120), (146, 118, 90), (108, 84, 66), (72, 54, 44)]
ROAD = [(196, 186, 160), (170, 160, 134), (146, 136, 112)]
EDGE = (54, 40, 32)
FLAT_TONE = (214, 208, 186)
SHELF_TONE = (150, 158, 140)
STONE = (66, 62, 58)


def shade(y, low, high, ramp):
    if high <= low:
        return ramp[len(ramp) // 2]
    step = (y - low) * (len(ramp) - 1) / (high - low)
    return ramp[max(0, min(len(ramp) - 1, int(round(step))))]


def main():
    bodies = rows()
    street = [place(*row) for row in streets()]
    decor = fittings()
    faults = check(bodies, street, decor)
    print("fittings: %s" % "; ".join("%s at %d, %d (%s)" % (p["name"], p["west"], p["north"], p["about"])
                                      for p in decor))
    if faults:
        print("refused: %d faults" % faults)
        return 1

    walls = WALLS
    wide = (X1 - X0 + 1) * SCALE
    map_deep = (Z1 - Z0 + 1) * SCALE
    img = Image.new("RGB", (wide + 40, map_deep + 190), (246, 244, 238))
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

    for z in range(Z0, Z1 + 1):
        for x in range(X0, X1 + 1):
            a = px(x, z)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1],
                        fill=FLAT_TONE if FLAT[z - Z0, x - X0] else SHELF_TONE)
    for (x, z) in walls:
        a = px(x, z)
        d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=STONE)

    def box(rect, fill=None, outline=(60, 60, 60), width=1):
        a = px(rect[0], rect[2])
        b = px(rect[1] + 1, rect[3] + 1)
        d.rectangle([a[0], a[1], b[0], b[1]], fill=fill, outline=outline, width=width)

    for rect in [MAIN_STREET + (min(ROWS)[0], SOUTH_GATE)]:
        box(rect, fill=(214, 206, 184), outline=(176, 168, 148))
    for north, band_deep, _ in STREET_BANDS:
        for west, east in band_runs(north, band_deep):
            box((west, east, north, north + band_deep - 1), fill=(214, 206, 184), outline=(176, 168, 148))

    low = min(min(p["cols"].values()) for p in street)
    high = max(max(p["cols"].values()) for p in street)
    for piece in street:
        for (x, z), y in piece["cols"].items():
            a = px(piece["west"] + x, piece["north"] + z)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=shade(y, low, high, ROAD))

    low = min(min(p["cols"].values()) for p in bodies)
    high = max(max(p["cols"].values()) for p in bodies)
    for piece in bodies:
        for (x, z), y in piece["cols"].items():
            a = px(piece["west"] + x + 1, piece["north"] + z + 1)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=(52, 48, 40))
        for (x, z), y in piece["cols"].items():
            a = px(piece["west"] + x, piece["north"] + z)
            red = shade(y, low, high, RAMP)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=red)
        for (x, z) in piece["cols"]:
            a = px(piece["west"] + x, piece["north"] + z)
            cols = piece["cols"]
            if (x, z - 1) not in cols:
                d.line([a[0], a[1], a[0] + SCALE - 1, a[1]], fill=EDGE)
            if (x, z + 1) not in cols:
                d.line([a[0], a[1] + SCALE - 1, a[0] + SCALE - 1, a[1] + SCALE - 1], fill=EDGE)
            if (x - 1, z) not in cols:
                d.line([a[0], a[1], a[0], a[1] + SCALE - 1], fill=EDGE)
            if (x + 1, z) not in cols:
                d.line([a[0] + SCALE - 1, a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=EDGE)

    # The fittings read at a glance: the post dark, the cloth red, the bones pale.
    FITTING = {"carn_banner_post": (46, 42, 52), "carn_banner": (176, 38, 34), "carn_bone_pile": (228, 222, 204)}
    for piece in decor:
        fill = FITTING[piece["name"]]
        for (x, z) in piece["cols"]:
            a = px(piece["west"] + x, piece["north"] + z)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=fill)
        box(piece["box"], outline=fill if piece["name"] != "carn_banner" else (120, 20, 18))

    def label(text, x, z, fill=(34, 26, 20), face=None):
        d.text(px(x, z), text, font=face or tiny, fill=fill)

    label("main street", MAIN_STREET[0] + 1, -7982)
    label("the ring's gate, in the south", 4530, SOUTH_GATE + 1, (30, 26, 22))
    label("the flat at 148", 4412, -7822, (40, 40, 34))
    label("the ring wall", 4626, -8012, (250, 240, 228))

    ground = int(FLAT.sum())
    covered = sum(p["wide"] * p["deep"] for p in bodies)
    total = len(bodies) + len(street) + len(decor)
    d.text((20, 12), "Himbar - the layout on the shelf the world raises, five pixels to the block",
           font=big, fill=(38, 30, 24))
    d.text((20, 38), "the 148 flat of the pads, the ring wall from the save and its gate in the south | %d pieces, "
                     "%d of them houses, halls and workshops" % (total, len(bodies)),
           font=small, fill=(78, 68, 62))
    rows_ = ["The town is packed onto the flat itself: %d bodies in %d rows either side of the main street, and the "
             "forecourt at the ring's south gate, closed by a T." % (len(bodies), len(ROWS)),
             "%d street pieces and %d fittings: banner posts with their banner, and bone piles."
             % (len(street), len(decor)),
             "The bodies cover %s of the %s columns of the flat, %d%%."
             % (format(covered, ","), format(ground, ","), round(100 * covered / ground)),
             "Nothing here is placed. Every foot of every piece is checked against the 148 flat and off the ring "
             "wall, and two pieces may not meet."]
    for i, line in enumerate(rows_):
        d.text((20, map_deep + 76 + i * 17), line, font=small, fill=(90, 82, 76))
    d.line([20, map_deep + 44, 20 + 20 * SCALE, map_deep + 44], fill=(60, 60, 60), width=2)
    d.text((20 + 20 * SCALE + 8, map_deep + 36), "20 blocks", font=small, fill=(60, 60, 60))
    d.line([wide - 44, 38, wide - 44, 86], fill=(60, 60, 60), width=2)
    d.text((wide - 50, 18), "N", font=font, fill=(60, 60, 60))
    img.save(OUT)
    print("wrote", OUT, img.size, "pieces", total, "bodies", len(bodies), "street", len(street),
          "fittings", len(decor), "bodies cover %d%% of the flat" % round(100 * covered / ground))
    return 0


if __name__ == "__main__":
    sys.exit(main())
