#!/usr/bin/env python3
"""Draws the Carn Dum castle shelf from the mod's own rules, block for block.

    python tools/carn_castle_shelf.py

The picture is top-down, north up, three pixels a block - the same scale as the tiles
`tools/carn_dum_pieces.py --tiles 3` writes, so a tile pasted at 100% on it puts one block on one
three-pixel square. The ground is `carn_shelf_sheet.ground` - the rules `ArdaMap` reads: the five
pads and their rim stair, the eased foot, the hole the crag shapes its split mountain into (two
30-thick fins flanking a 50 x 110 slot floored at 152), the legs' cuts and the gate fan. Nothing
comes from a save.

The pale green is the 152 shelf, cream the rim stair and terraces below it, grey the crag above
it. Near-black is the curtain wall `Contours.LINES`'s "carndum-curtain" lays in every world: the
152 rim stepped in 2, three columns thick and seven courses high, walked the long way from
4,387, -8,137 via 4,270, -7,816 to 4,427, -8,104, with a gate 7 wide at 4,319, -7,819 and a
tower on each end, every hundred columns and 18 stops either side of the gate. The trace follows
`Contours.trace` step for step: the set at 152, stepped in twice, its edge, the piece the first
point stands on, the shortest walk along the edge through the via point, and the way the wall
thickens at each stop (`Contours.inward`). The crag's own foot is a ring of its own and carries
no wall, so it is not marked.

The existing castle is pasted in as its tile from `docs/images/carn-dum-tiles/carn_dum_castle.png`
at its pin 4,264, -8,032 (145 x 169, base 152, crown 264). The bridge is left out: the owner
says it has not been generating. The proposed new pieces and their boxes are on the plan sheet
`tools/carn_castle_plan.py`, not here.

It writes `docs/images/carn-dum-castle-shelf.png`. Nothing here is placed in a world.
"""
import math
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_shelf_sheet as sheet  # noqa: E402

OUT = ROOT / "docs/images"
TILES = ROOT / "docs/images/carn-dum-tiles"
SCALE = 3

# The window holds the whole 152 shelf rim (x 4,151..4,506 by z -8,208..-7,814) with ground round it,
# and reaches south past the gate fan's foot at z -7,724.
X0, Z0, X1, Z1 = 4080, -8270, 4580, -7700
WIDE, DEEP = X1 - X0 + 1, Z1 - Z0 + 1
LEFT, TOP, RIGHT, BOTTOM = 76, 84, 40, 252

SHELF = 152
# `Contours.LINES` "carndum-curtain".
FROM_X, FROM_Z = 4387, -8137
TO_X, TO_Z = 4427, -8104
VIA_X, VIA_Z = 4270, -7816
GATE_X, GATE_Z, GATE = 4319, -7819, 7
INSET, HEIGHT, THICK = 2, 7, 3
STEPS_CLEAR, TOWER_SPACING, TOWER_BESIDE_GATE, TOWER_REACH = 2, 100, 3, 4

# Pins.java: Sites.CARN_DUM_CASTLE at (ArdaMap.CARN_X, CARN_BASE, CARN_Z - 32).
CASTLE_X, CASTLE_Z, CASTLE_W, CASTLE_D = 4264, -8032, 145, 169
CASTLE_TILE = TILES / "carn_dum_castle.png"

# ArdaMap: the split mountain in the crag.
SLOT = (4311, 4360, -8110, -8001)
WEST_FIN = (4281, 4310, -8110, -8001, 287)
EAST_FIN = (4361, 4390, -8110, -8001, 295)

SHELF_COLOUR = (150, 172, 118)
TERRACE_NEAR, TERRACE_LOW = (248, 240, 218), (204, 184, 140)
CRAG_LOW, CRAG_HIGH = (176, 170, 154), (108, 106, 108)
TERRACE_STEP = (150, 128, 78)
CRAG_STEP = (92, 92, 96)
WALL = (26, 26, 34)
GATE_OPEN = (236, 230, 214)
GATE_MARK = (190, 30, 30)
PIN_MARK = (20, 60, 140)
CASTLE_LABEL = (250, 250, 248)
CASTLE_DARK = (18, 18, 22)


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t + 0.5) for i in range(3))


def ground_colour(h):
    if h < SHELF:
        return mix(TERRACE_NEAR, TERRACE_LOW, (SHELF - h) / 48.0)
    if h == SHELF:
        return SHELF_COLOUR
    return mix(CRAG_LOW, CRAG_HIGH, min(1.0, (h - SHELF) / 142.0))


def erode(cells, times):
    out = cells.copy()
    for _ in range(times):
        nxt = np.zeros_like(out)
        nxt[1:-1, 1:-1] = (out[1:-1, 1:-1] & out[:-2, 1:-1] & out[2:, 1:-1]
                           & out[1:-1, :-2] & out[1:-1, 2:])
        out = nxt
    return out


def edge_of(cells):
    """A set's own edge, as `Contours.edge`: any cell with a neighbour outside it (4 ways)."""
    out = np.zeros_like(cells)
    out[0, :] = cells[0, :]
    out[-1, :] = cells[-1, :]
    out[:, 0] = cells[:, 0]
    out[:, -1] = cells[:, -1]
    out[1:-1, 1:-1] = cells[1:-1, 1:-1] & ~(cells[:-2, 1:-1] & cells[2:, 1:-1]
                                            & cells[1:-1, :-2] & cells[1:-1, 2:])
    return out


def nearest(points, x, z):
    """The cell nearest a point, ties by lowest x then lowest z, as `Contours.nearest`."""
    best = -1
    shortest = None
    for index, (gx, gz) in enumerate(points):
        away = (gx - x) ** 2 + (gz - z) ** 2
        if shortest is None or away < shortest:
            shortest = away
            best = index
    return best


def piece_marks(line, points, start, wide, deep):
    """Marks the rim cells that join one cell, 8 ways, as `Contours.piece`."""
    index = {point: at for at, point in enumerate(points)}
    marks = {start}
    stack = [start]
    while stack:
        cell = stack.pop()
        gx, gz = points[cell]
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if dx == 0 and dz == 0:
                    continue
                nx, nz = gx + dx, gz + dz
                if not (X0 <= nx <= X1 and Z0 <= nz <= Z1):
                    continue
                nxt = index.get((nx, nz))
                if nxt is not None and nxt not in marks:
                    marks.add(nxt)
                    stack.append(nxt)
    return marks


def walk(points, index, start, end):
    """The shortest walk along the rim itself between two cells, 8 ways, as `Contours.walk`."""
    previous = {start: start}
    queue = [start]
    head = 0
    while head < len(queue) and end not in previous:
        cell = queue[head]
        head += 1
        gx, gz = points[cell]
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if dx == 0 and dz == 0:
                    continue
                nxt = index.get((gx + dx, gz + dz))
                if nxt is None or nxt in previous:
                    continue
                previous[nxt] = cell
                queue.append(nxt)
    if end not in previous:
        return None
    path = [end]
    while path[-1] != start:
        path.append(previous[path[-1]])
    return path[::-1]


def holds(inner, x, z, sx, sz):
    for away in range(THICK):
        nx, nz = x + sx * away, z + sz * away
        if not (0 <= nx < WIDE and 0 <= nz < DEEP) or not inner[nz, nx]:
            return False
    return True


def reached(inner, x, z, sx, sz):
    held = 0
    for away in range(THICK):
        nx, nz = x + sx * away, z + sz * away
        if not (0 <= nx < WIDE and 0 <= nz < DEEP) or not inner[nz, nx]:
            break
        held += 1
    return held


def inward(inner, points, path, step):
    """The way the wall thickens at one stop, as `Contours.inward`."""
    before = points[path[max(0, step - 2)]]
    after = points[path[min(len(path) - 1, step + 2)]]
    run_x = (after[0] > before[0]) - (after[0] < before[0])
    run_z = (after[1] > before[1]) - (after[1] < before[1])
    sx, sz = run_z, -run_x
    if sx == 0 and sz == 0:
        sx = 1
    x, z = points[path[step]]
    if holds(inner, x, z, sx, sz):
        return sx, sz
    if holds(inner, x, z, -sx, -sz):
        return -sx, -sz
    if reached(inner, x, z, -sx, -sz) > reached(inner, x, z, sx, sz):
        return -sx, -sz
    return sx, sz


def tower_spots(length, gate_at):
    """`Contours.towerSpots` for a wall that does not close: ends, every hundred, and beside the gate."""
    beside = ((GATE - 1) // 2 + STEPS_CLEAR + max(HEIGHT - 1, 0) + TOWER_BESIDE_GATE + TOWER_REACH)
    wanted = {0, length - 1}
    for index in range(TOWER_SPACING, length - 1, TOWER_SPACING):
        wanted.add(index)
    if beside > 0 and gate_at >= 0:
        if gate_at - beside >= 0:
            wanted.add(gate_at - beside)
        if gate_at + beside < length:
            wanted.add(gate_at + beside)
    spots = []
    for index in sorted(wanted):
        if beside > 0 and abs(index - gate_at) < beside:
            continue
        if any(abs(near - index) <= TOWER_REACH * 2 for near in spots):
            continue
        spots.append(index)
    return spots


def trace(height):
    """The curtain's stops and wall cells on this ground, as `Contours.trace` + `lay` read them."""
    shelf = height == SHELF
    inner = erode(shelf, INSET)
    line = edge_of(inner)
    xs, zs = np.nonzero(line.T)  # x-major, then z-major, as nearest() scans them
    points = [(X0 + int(x), Z0 + int(z)) for x, z in zip(xs, zs)]
    index = {point: at for at, point in enumerate(points)}
    start = nearest(points, FROM_X, FROM_Z)
    end = nearest(points, TO_X, TO_Z)
    if start < 0 or end < 0:
        raise SystemExit("no rim at %d found near the curtain's points" % SHELF)
    marks = piece_marks(line, points, start, WIDE, DEEP)
    if end not in marks:
        end = min(marks, key=lambda at: ((points[at][0] - TO_X) ** 2 + (points[at][1] - TO_Z) ** 2, at))
    through = min(marks, key=lambda at: ((points[at][0] - VIA_X) ** 2 + (points[at][1] - VIA_Z) ** 2, at))
    one = walk(points, index, start, through)
    two = walk(points, index, through, end)
    if one is None or two is None:
        raise SystemExit("the curtain's rim has no walk between its points")
    path = one + two[1:]
    stops = []
    for step, at in enumerate(path):
        gx, gz = points[at]
        sx, sz = inward(inner, points, path, step)
        stops.append((gx, gz, sx, sz))
    gate_at = min(range(len(stops)), key=lambda at: (
        (stops[at][0] - GATE_X) ** 2 + (stops[at][1] - GATE_Z) ** 2, at))
    spots = tower_spots(len(stops), gate_at)
    edge = (GATE - 1) // 2
    wall = {}
    for at, (gx, gz, sx, sz) in enumerate(stops):
        opening = abs(at - gate_at) <= edge
        for k in range(THICK):
            cell = (gx + sx * k, gz + sz * k)
            if cell in wall:
                continue
            wall[cell] = "gate" if opening else "wall"
    for at in spots:
        gx, gz, _, _ = stops[at]
        for dx in range(-TOWER_REACH, TOWER_REACH + 1):
            for dz in range(-TOWER_REACH, TOWER_REACH + 1):
                wall[(gx + dx, gz + dz)] = "tower"
    return {
        "rim": int(line.sum()), "held": len(marks), "stops": stops, "path": path, "gate_at": gate_at,
        "spots": spots, "towers": [(stops[i][0], stops[i][1]) for i in spots], "wall": wall,
        "inner": inner, "points": points,
    }


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return ImageFont.truetype(path, 14), ImageFont.truetype(path, 12), ImageFont.truetype(path, 19)
    except OSError:
        face = ImageFont.load_default()
        return face, face, face


def check(height, geom):
    """Faults against the window, the shelf and the tile; returns a list of messages."""
    faults = []
    shelf = height == SHELF
    border = bool(shelf[0, :].any() or shelf[-1, :].any() or shelf[:, 0].any() or shelf[:, -1].any())
    if border:
        faults.append("the 152 shelf touches the window's border: the rim is cut")
    path = geom["stops"]
    for i in range(1, len(path)):
        if abs(path[i][0] - path[i - 1][0]) > 1 or abs(path[i][1] - path[i - 1][1]) > 1:
            faults.append("the curtain's walk jumps at stop %d" % i)
            break
    for (gx, gz), kind in geom["wall"].items():
        if not (X0 <= gx <= X1 and Z0 <= gz <= Z1):
            faults.append("a %s cell at %d,%d is off the window" % (kind, gx, gz))
            break
    for at, (gx, gz, _, _) in enumerate(geom["stops"]):
        if abs(at - geom["gate_at"]) <= (GATE - 1) // 2:
            continue
        if not geom["inner"][gz - Z0, gx - X0]:
            faults.append("wall stop %d at %d,%d is not on the stepped-in shelf" % (at, gx, gz))
            break
    tile = Image.open(CASTLE_TILE)
    if tile.size != (CASTLE_W * SCALE, CASTLE_D * SCALE):
        faults.append("castle tile is %s, wanted %s" % (tile.size, (CASTLE_W * SCALE, CASTLE_D * SCALE)))
    if not (X0 <= CASTLE_X and CASTLE_X + CASTLE_W - 1 <= X1 and Z0 <= CASTLE_Z and CASTLE_Z + CASTLE_D - 1 <= Z1):
        faults.append("the castle box is off the window")
    return faults


def draw(height, water, geom):
    """The sheet: ground, wall, grid, the existing castle tile, marks and captions."""
    font, small, big = fonts()
    img = Image.new("RGB", (LEFT + WIDE * SCALE + RIGHT, TOP + DEEP * SCALE + BOTTOM), (250, 250, 248))

    small_ground = Image.new("RGB", (WIDE, DEEP))
    pixels = small_ground.load()
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            x0 = x - X0
            z0 = z - Z0
            h = int(height[z0, x0])
            pixels[x0, z0] = (92, 138, 182) if water[z0, x0] else ground_colour(h)
    img.paste(small_ground.resize((WIDE * SCALE, DEEP * SCALE), Image.NEAREST), (LEFT, TOP))
    paint = ImageDraw.Draw(img)

    # the courses of the terraces and the crag: a line on each face that looks north or west
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            h = int(height[z - Z0, x - X0])
            if h == SHELF:
                continue
            step = CRAG_STEP if h > SHELF else TERRACE_STEP
            px0 = LEFT + (x - X0) * SCALE
            py0 = TOP + (z - Z0) * SCALE
            if z > Z0:
                north = int(height[z - 1 - Z0, x - X0])
                if north < h:
                    paint.line([px0, py0, px0 + SCALE - 1, py0], fill=step)
            if x > X0:
                west = int(height[z - Z0, x - 1 - X0])
                if west < h:
                    paint.line([px0, py0, px0, py0 + SCALE - 1], fill=step)

    for (x, z), kind in geom["wall"].items():
        px0 = LEFT + (x - X0) * SCALE
        py0 = TOP + (z - Z0) * SCALE
        paint.rectangle([px0, py0, px0 + SCALE - 1, py0 + SCALE - 1],
                        fill=GATE_OPEN if kind == "gate" else WALL)

    for x in range((X0 // 32 + 1) * 32, X1 + 1, 32):
        px0 = LEFT + (x - X0) * SCALE
        paint.line([px0, TOP, px0, TOP + DEEP * SCALE], fill=(0, 0, 0), width=1)
    for z in range((Z0 // 32 + 1) * 32, Z1 + 1, 32):
        py0 = TOP + (z - Z0) * SCALE
        paint.line([LEFT, py0, LEFT + WIDE * SCALE, py0], fill=(0, 0, 0), width=1)
    for x in range((X0 // 64 + 1) * 64, X1 + 1, 64):
        px0 = LEFT + (x - X0) * SCALE
        paint.line([px0, TOP - 5, px0, TOP - 1], fill=(0, 0, 0))
        paint.text((px0 - 14, TOP - 20), "%d" % x, font=small, fill=(20, 20, 20))
    for z in range((Z0 // 64 + 1) * 64, Z1 + 1, 64):
        py0 = TOP + (z - Z0) * SCALE
        paint.line([LEFT - 5, py0, LEFT - 1, py0], fill=(0, 0, 0))
        paint.text((4, py0 - 7), "%d" % z, font=small, fill=(20, 20, 20))

    # the existing castle, pasted at its pin, three pixels a block
    tile = Image.open(CASTLE_TILE).convert("RGBA")
    img.paste(tile, (LEFT + (CASTLE_X - X0) * SCALE, TOP + (CASTLE_Z - Z0) * SCALE), tile)
    paint = ImageDraw.Draw(img)

    paint.text((LEFT, 12), "Carn Dum castle shelf, 17 December 2026: the world generator's own ground, "
               "%d pixels a block, north up" % SCALE, font=big, fill=(15, 15, 15))
    legend = [("shelf 152", SHELF_COLOUR), ("below 152", TERRACE_LOW), ("crag 153+", CRAG_LOW),
              ("wall and towers", WALL), ("the gate's gap", GATE_OPEN)]
    lx = LEFT
    for label, swatch in legend:
        paint.rectangle([lx, 40, lx + 12, 50], fill=swatch, outline=(0, 0, 0))
        paint.text((lx + 16, 38), label, font=small, fill=(20, 20, 20))
        lx += 16 + int(paint.textlength(label, font=small)) + 18

    def at(block_x, block_z):
        return LEFT + (block_x - X0) * SCALE, TOP + (block_z - Z0) * SCALE

    gx, gy = at(GATE_X, GATE_Z)
    paint.ellipse([gx - 7, gy - 7, gx + 7, gy + 7], outline=GATE_MARK, width=2)
    paint.line([gx + 8, gy + 8, gx + 40, gy + 40], fill=GATE_MARK, width=2)
    paint.text((gx + 42, gy + 34), "gate 4,319, -7,819 (7 wide)", font=small, fill=(150, 20, 20),
               stroke_width=2, stroke_fill=(250, 250, 248))

    for label, bx, bz in (("west fin", 4282, -8118), ("crest 287", 4282, -8113),
                          ("east fin", 4362, -8118), ("crest 295", 4362, -8113)):
        paint.text(at(bx, bz), label, font=small, fill=(50, 48, 44), stroke_width=2,
                   stroke_fill=(250, 250, 248))
    paint.text(at(4313, -8103), "slot floor 152", font=small, fill=(50, 48, 44), stroke_width=2,
               stroke_fill=(250, 250, 248))
    paint.text(at(4318, -8098), "50 x 110", font=small, fill=(50, 48, 44), stroke_width=2,
               stroke_fill=(250, 250, 248))
    paint.text(at(4412, -7992), "the shelf 152", font=small, fill=(30, 60, 20), stroke_width=2,
               stroke_fill=(250, 250, 248))

    cx, cz = at(CASTLE_X + 4, CASTLE_Z + 6)
    paint.text((cx, cz), "carn_dum_castle 145 x 169", font=small, fill=CASTLE_LABEL,
               stroke_width=2, stroke_fill=CASTLE_DARK)
    paint.text((cx, cz + 15), "base 152, crown 264", font=small, fill=CASTLE_LABEL,
               stroke_width=2, stroke_fill=CASTLE_DARK)
    px_, pz_ = at(CASTLE_X, CASTLE_Z)
    paint.ellipse([px_ - 5, pz_ - 5, px_ + 5, pz_ + 5], outline=PIN_MARK, width=2)
    paint.text(at(CASTLE_X + 4, CASTLE_Z - 12), "pin 4,264, -8,032", font=small, fill=PIN_MARK,
               stroke_width=2, stroke_fill=(250, 250, 248))

    nx, ny = LEFT + WIDE * SCALE + 12, TOP + 14
    paint.polygon([(nx, ny), (nx - 7, ny + 18), (nx, ny + 12), (nx + 7, ny + 18)], fill=(20, 20, 20))
    paint.text((nx - 4, ny + 20), "N", font=small, fill=(20, 20, 20))

    shelf = height == SHELF
    rows, cols = np.nonzero(shelf)
    shelf_count = len(rows)
    shelf_box = (X0 + cols.min(), X0 + cols.max(), Z0 + rows.min(), Z0 + rows.max())
    low = int(height.min())
    high = int(height.max())
    stops = len(geom["stops"])
    towers = len(geom["spots"])
    lines = [
        ("The 152 shelf holds %s blocks; the curtain's rim walks %s stops, with %d towers; the gate gap is pale."
         % (format(shelf_count, ","), format(stops, ","), towers), font, (20, 20, 20)),
        ("Ground from `carn_shelf_sheet.ground`, the mod's own ArdaMap rules (pads, rim stair, leg cuts, gate fan, "
         "crag); nothing from a save.", small, (60, 60, 60)),
        ("Pale green: the 152 shelf, x %s..%s by z %s..%s (%s blocks). Cream: the rim stair and terraces below, down "
         "to %d. Grey: the crag, 153 to %d."
         % (format(shelf_box[0], ","), format(shelf_box[1], ","), format(shelf_box[2], ","),
            format(shelf_box[3], ","), format(shelf_count, ","), low, high), small, (60, 60, 60)),
        ("Near-black: the curtain `Contours.LINES` \"carndum-curtain\" - the 152 rim stepped in 2, 3 thick, 7 high, "
         "walked the long way from 4,387, -8,137", small, (60, 60, 60)),
        ("via 4,270, -7,816 to 4,427, -8,104: %s stops, %d towers. Gate 7 wide at 4,319, -7,819, a stair up each "
         "side; a tower on each end," % (format(stops, ","), towers), small, (60, 60, 60)),
        ("every 100 columns and 18 stops either side of the gate. The wall keeps to the shelf's rim; the crag's own "
         "foot is a ring of its own and carries none.", small, (60, 60, 60)),
        ("Blue mark: the pin and the existing `carn_dum_castle` tile at 4,264, -8,032 (145 x 169, base 152, crown "
         "264). The bridge is left out: it is not generating.", small, (60, 60, 60)),
        ("The split mountain: two 30-thick fins flank a 50 x 110 slot floored at 152 (x 4,311..4,360 by z "
         "-8,110..-8,001); west crest 287, east crest 295.", small, (60, 60, 60)),
        ("The proposed new pieces and their boxes are on the plan sheet `docs/images/carn-dum-castle-plan.png`, not "
         "on this ground sheet.", small, (60, 60, 60)),
        ("Three pixels a block, so a tile from `carn_dum_pieces.py --tiles 3` pasted at 100%% lands on this grid. "
         "Window x 4,080..4,580 by z -8,270..-7,700, %d x %d blocks." % (WIDE, DEEP), small, (60, 60, 60)),
        ("`tools/carn_castle_shelf.py` draws this image. Nothing here is placed in a world.", small, (60, 60, 60)),
    ]
    width = LEFT + WIDE * SCALE + RIGHT - LEFT - 8
    y = TOP + DEEP * SCALE + 12
    for text, face, colour in lines:
        if paint.textlength(text, font=face) > width:
            print("CAPTION TOO WIDE (%.0f px): %s" % (paint.textlength(text, font=face), text))
            return None
        paint.text((LEFT, y), text, font=face, fill=colour)
        y += 22 if face is font else 18
    return img


def main():
    drawn, made, shelf, height, water = sheet.ground(X0, Z0, WIDE, DEEP)
    geom = trace(height)
    faults = check(height, geom)
    print("window x %d..%d by z %d..%d, %d x %d blocks, %d pixels a block" % (X0, X1, Z0, Z1, WIDE, DEEP, SCALE))
    shelf_cells = int((height == SHELF).sum())
    rows, cols = np.nonzero(height == SHELF)
    print("shelf 152: %s cells, x %d..%d by z %d..%d; ground %d..%d"
          % (format(shelf_cells, ","), X0 + cols.min(), X0 + cols.max(), Z0 + rows.min(), Z0 + rows.max(),
             int(height.min()), int(height.max())))
    print("rim %d cells, piece %d, stops %d, gate at stop %d %s, towers %d at %s"
          % (geom["rim"], geom["held"], len(geom["stops"]), geom["gate_at"],
             geom["stops"][geom["gate_at"]][:2], len(geom["spots"]), geom["towers"]))
    kinds = {}
    for kind in geom["wall"].values():
        kinds[kind] = kinds.get(kind, 0) + 1
    print("wall columns: %s" % kinds)
    print("castle tile %s at %d, %d (%d x %d blocks)" % (Image.open(CASTLE_TILE).size, CASTLE_X, CASTLE_Z,
                                                         CASTLE_W, CASTLE_D))
    if faults:
        for message in faults:
            print("FAIL", message)
        print("refused: nothing is written")
        return 1
    print("check: 0 faults")
    img = draw(height, water, geom)
    if img is None:
        return 1
    OUT.mkdir(parents=True, exist_ok=True)
    img.save(OUT / "carn-dum-castle-shelf.png")
    print("wrote", (OUT / "carn-dum-castle-shelf.png").relative_to(ROOT), img.size)
    return 0


if __name__ == "__main__":
    sys.exit(main())
