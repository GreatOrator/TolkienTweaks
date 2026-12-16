#!/usr/bin/env python3
"""Draws Gath Wor's walled shelf from the world generator's own ground, block for block.

    ./gradlew -I tools/sampleprobe.gradle ardaSample -PprobeArgs="map 4260 -7850 4720 -7400 1 build/gathwor-ground.bin" -x createMinecraftArtifacts
    python tools/carn_gathwor_shelf.py

The picture is top-down, north up, three pixels a block - the same scale as the tiles
`tools/carn_dum_pieces.py --tiles 3` writes, so a tile pasted at 100% on it puts one block on one
three-pixel square. The ground is the generator's own (`ArdaMap.sample` through `SampleProbe map`),
not a save's blocks: the pad at 136 is pale green, the bank hill 137 to 147 is cream, the crag that
rises outside the pad is grey. The ring's wall, its towers and the wall loop round the bank are
drawn in near black from the same rules `Contours` follows: the shelf at 136 stepped in two, its
edge, the piece the ring's point stands on, walked, thickened three into the shelf, with the gate
seven wide at 4,515, -7,470 and a tower every hundred columns and either side of the gate.

The bank is `ArdaMap.carnBank`'s: x 4,444..4,548 by z -7,521..-7,492, crest 147. The ring's 136 rim
runs round the bank's foot too, so the ring the world lays walks the shelf's rim and the bank loop
as one line, and the sheet shows the wall loop round the bank as well as the ring round the shelf.

It writes `docs/images/carn-dum-gathwor-shelf.png`. Nothing here is placed in a world.
"""
import math
import pathlib
import struct
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
OUT = ROOT / "docs/images"
RASTER = ROOT / "build/gathwor-ground.bin"

# The window holds the pad and its ring with ground round them. The pad's rim is 155 round 4,490,
# -7,620, top 136; the ring's 136 rim runs x 4,343..4,644 by z -7,767..-7,465, gate at 4,515, -7,470.
X0, Z0, X1, Z1 = 4260, -7850, 4720, -7400
GATE_X, GATE_Z = 4515, -7470
RING_X, RING_Z = 4620, -7660
PIN_X, PIN_Z = 4480, -7560
SCALE = 3
LEFT, TOP, RIGHT, BOTTOM = 76, 84, 40, 224

SHELF = 136
BANK_WEST, BANK_NORTH, BANK_EAST, BANK_SOUTH = 4444, -7521, 4548, -7492
BANK_CREST = 147
# `Contours.RINGS`'s "carndum-gath-wor-ring": level 136, inset 2, seven high, three thick, gate seven
# wide at 4,515, -7,470, stair up, towers on the hundred and either side of the gate.
INSET, HEIGHT, THICK, GATE = 2, 7, 3, 7
STEPS_CLEAR = 2
TOWER_SPACING, TOWER_BESIDE_GATE, TOWER_REACH = 100, 3, 4
SPUR_MOUTH, SPUR_SHORT, SPUR_LONG, SPUR_OUT = 4, 8, 64, 6
MAGIC = 0x41524441

WALL = (26, 26, 34)
GATE_MARK = (190, 30, 30)
GATE_OPEN = (236, 230, 214)
PIN_MARK = (20, 60, 140)
SHELF_COLOUR = (150, 172, 118)
BANK_LOW, BANK_HIGH = (204, 184, 140), (248, 240, 218)
CRAG_LOW, CRAG_HIGH = (176, 170, 154), (108, 106, 108)
BANK_STEP = (160, 128, 78)
CRAG_STEP = (92, 92, 96)


def load_ground(path=RASTER):
    """The generator's own ground for the window, as `ArdaMap.Sample` gives it: height and water."""
    path = pathlib.Path(path)
    if not path.exists():
        raise SystemExit("no ground raster at %s - make it first:\n"
                         "  ./gradlew -I tools/sampleprobe.gradle ardaSample "
                         "-PprobeArgs=\"map %d %d %d %d 1 build/gathwor-ground.bin\" "
                         "-x createMinecraftArtifacts" % (path, X0, Z0, X1, Z1))
    raw = path.read_bytes()
    magic, wide, deep, step, x0, z0 = struct.unpack(">6i", raw[:24])
    if magic != MAGIC or step != 1 or len(raw) != 24 + wide * deep * 6:
        raise SystemExit("%s is not a one-block ground raster from `ardaSample map`" % path)
    ground = {}
    at = 24
    for row in range(deep):
        z = z0 + row
        for col in range(wide):
            height, water = struct.unpack_from(">hh", raw, at)
            at += 6
            x = x0 + col
            if X0 <= x <= X1 and Z0 <= z <= Z1:
                ground[(x, z)] = (height, water)
    want = (X1 - X0 + 1) * (Z1 - Z0 + 1)
    if len(ground) != want:
        raise SystemExit("the raster covers %d of the window's %d columns - read x %d..%d by z %d..%d"
                         % (len(ground), want, X0, X1, Z0, Z1))
    return ground


def erode(cells, wide, deep):
    out = bytearray(len(cells))
    for x in range(1, wide - 1):
        for z in range(1, deep - 1):
            cell = x * deep + z
            if cells[cell] and cells[cell - deep] and cells[cell + deep] and cells[cell - 1] and cells[cell + 1]:
                out[cell] = 1
    return out


def edge_of(cells, wide, deep):
    out = bytearray(len(cells))
    for x in range(wide):
        for z in range(deep):
            cell = x * deep + z
            if not cells[cell]:
                continue
            if x == 0 or z == 0 or x == wide - 1 or z == deep - 1 \
                    or not cells[cell - deep] or not cells[cell + deep] \
                    or not cells[cell - 1] or not cells[cell + 1]:
                out[cell] = 1
    return out


def nearest(marked, wide, deep, x, z):
    """The marked cell nearest a point, ties by lowest x then lowest z, as `Contours.nearest`."""
    best = -1
    shortest = None
    for cx in range(wide):
        for cz in range(deep):
            cell = cx * deep + cz
            if not marked[cell]:
                continue
            away = (cx - x) ** 2 + (cz - z) ** 2
            if shortest is None or away < shortest:
                shortest = away
                best = cell
    return best


def piece_marks(line, wide, deep, start):
    marks = bytearray(len(line))
    marks[start] = 1
    stack = [start]
    while stack:
        cell = stack.pop()
        x, z = divmod(cell, deep)
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if dx == 0 and dz == 0:
                    continue
                nx, nz = x + dx, z + dz
                if 0 <= nx < wide and 0 <= nz < deep:
                    nxt = nx * deep + nz
                    if line[nxt] and not marks[nxt]:
                        marks[nxt] = 1
                        stack.append(nxt)
    return marks


def ring_walk(piece, wide, deep, start, held):
    walked = bytearray(len(piece))
    path = []
    stack = []
    run_x = [0] * (held + 1)
    run_z = [0] * (held + 1)
    stack.append(start)
    walked[start] = 1
    path.append(start)
    while stack:
        cell = stack[-1]
        x, z = divmod(cell, deep)
        top = len(stack) - 1
        nxt = -1
        best = None
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if dx == 0 and dz == 0:
                    continue
                nx, nz = x + dx, z + dz
                if 0 <= nx < wide and 0 <= nz < deep:
                    candidate = nx * deep + nz
                    if piece[candidate] and not walked[candidate]:
                        turn = dx * run_x[top] + dz * run_z[top]
                        if best is None or turn > best:
                            best = turn
                            nxt = candidate
        if nxt < 0:
            stack.pop()
            continue
        walked[nxt] = 1
        nx, nz = divmod(nxt, deep)
        run_x[len(stack)] = nx - x
        run_z[len(stack)] = nz - z
        stack.append(nxt)
        path.append(nxt)
    return path


def holds(cells, wide, deep, x, z, sx, sz):
    for away in range(THICK):
        nx, nz = x + sx * away, z + sz * away
        if not (0 <= nx < wide and 0 <= nz < deep) or not cells[nx * deep + nz]:
            return False
    return True


def reached(cells, wide, deep, x, z, sx, sz):
    held = 0
    for away in range(THICK):
        nx, nz = x + sx * away, z + sz * away
        if not (0 <= nx < wide and 0 <= nz < deep) or not cells[nx * deep + nz]:
            break
        held += 1
    return held


def inward(cells, wide, deep, path, step):
    before = path[max(0, step - 2)]
    after = path[min(len(path) - 1, step + 2)]
    run_x = (after // deep > before // deep) - (after // deep < before // deep)
    run_z = (after % deep > before % deep) - (after % deep < before % deep)
    side = (run_z, -run_x)
    if side == (0, 0):
        side = (1, 0)
    x, z = divmod(path[step], deep)
    if holds(cells, wide, deep, x, z, side[0], side[1]):
        return side
    back = (-side[0], -side[1])
    if holds(cells, wide, deep, x, z, back[0], back[1]):
        return back
    if reached(cells, wide, deep, x, z, back[0], back[1]) > reached(cells, wide, deep, x, z, side[0], side[1]):
        return back
    return side


def spurs(stops):
    ring = stops
    for _ in range(16):
        cut = spur(ring)
        if cut is ring:
            break
        ring = cut
    return ring


def spur(stops):
    size = len(stops)
    for at in range(size):
        mouth = stops[at]
        for span in range(SPUR_SHORT, min(SPUR_LONG, size // 2) + 1):
            back = stops[(at + span) % size]
            if math.hypot(mouth[0] - back[0], mouth[1] - back[1]) > SPUR_MOUTH:
                continue
            mid_x = (mouth[0] + back[0]) / 2.0
            mid_z = (mouth[1] + back[1]) / 2.0
            out = 0.0
            for step in range(1, span):
                between = stops[(at + step) % size]
                out = max(out, math.hypot(between[0] - mid_x, between[1] - mid_z))
            if out < SPUR_OUT:
                continue
            joined = True
            for step in range(span + 1):
                here = stops[(at + step) % size]
                nxt = stops[(at + step + 1) % size]
                if abs(here[0] - nxt[0]) > 1 or abs(here[1] - nxt[1]) > 1:
                    joined = False
                    break
            if joined:
                return cut_spur(stops, at, span)
    return stops


def cut_spur(stops, at, span):
    size = len(stops)
    mouth = stops[at]
    back = stops[(at + span) % size]
    run_x = back[0] - mouth[0]
    run_z = back[1] - mouth[1]
    across = max(abs(run_x), abs(run_z))
    kept = []
    for step in range(size):
        seen = (step - at) % size
        if 0 < seen < span:
            continue
        kept.append(stops[step])
        if seen != 0:
            continue
        for join in range(1, across):
            kept.append((mouth[0] + math.floor(run_x * join / across + 0.5),
                         mouth[1] + math.floor(run_z * join / across + 0.5), mouth[2], mouth[3]))
    return kept if len(kept) >= 3 else stops


def tower_spots(stops, gate_at):
    """`Contours.towerSpots` for a closed wall: every hundred from the first column, and beside the gate."""
    size = len(stops)
    if size <= 0:
        return []
    beside = (GATE - 1) // 2 + STEPS_CLEAR + max(HEIGHT - 1, 0) + TOWER_BESIDE_GATE + TOWER_REACH
    wanted = set(range(0, size, TOWER_SPACING))
    if gate_at - beside >= 0:
        wanted.add(gate_at - beside)
    if gate_at + beside < size:
        wanted.add(gate_at + beside)
    spots = []
    for index in sorted(wanted):
        far = abs(index - gate_at)
        away = min(far, size - far)
        if beside > 0 and away < beside:
            continue
        if any(abs(near - index) <= TOWER_REACH * 2 for near in spots):
            continue
        spots.append(index)
    return spots


def trace(heights):
    """The ring's wall footprint on the window's ground, by `Contours`'s own rules."""
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    shelf = bytearray(wide * deep)
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            if heights[(x, z)] == SHELF:
                shelf[(x - X0) * deep + (z - Z0)] = 1
    inner = shelf
    for _ in range(INSET):
        inner = erode(inner, wide, deep)
    line = edge_of(inner, wide, deep)
    start = nearest(line, wide, deep, RING_X - X0, RING_Z - Z0)
    marks = piece_marks(line, wide, deep, start)
    held = sum(marks)
    loop = ring_walk(marks, wide, deep, start, held)
    raw = []
    for step, cell in enumerate(loop):
        x, z = divmod(cell, deep)
        side = inward(inner, wide, deep, loop, step)
        raw.append((x + X0, z + Z0, side[0], side[1]))
    stops = spurs(raw)
    gate_at = -1
    shortest = None
    for index, stop in enumerate(stops):
        away = (stop[0] - GATE_X) ** 2 + (stop[1] - GATE_Z) ** 2
        if shortest is None or away < shortest:
            shortest = away
            gate_at = index
    spots = tower_spots(stops, gate_at)
    edge = (GATE - 1) // 2
    wall = {}
    for index, (x, z, ix, iz) in enumerate(stops):
        opening = abs(index - gate_at) <= edge
        for k in range(THICK):
            cell = (x + ix * k, z + iz * k)
            if cell in wall:
                continue
            wall[cell] = "gate" if opening else "wall"
    for index in spots:
        x, z = stops[index][0], stops[index][1]
        for dx in range(-TOWER_REACH, TOWER_REACH + 1):
            for dz in range(-TOWER_REACH, TOWER_REACH + 1):
                wall[(x + dx, z + dz)] = "tower"
    return {"stops": stops, "gate_at": gate_at, "spots": spots, "wall": wall, "line": len(line and loop),
            "held": held, "walked": len(loop)}


def inside_of(wall):
    """The columns the ring's closed line holds: every cell the wall does not block from the window's edge."""
    outside = set()
    stack = []

    def push(x, z):
        if not (X0 <= x <= X1 and Z0 <= z <= Z1) or (x, z) in outside or (x, z) in wall:
            return
        outside.add((x, z))
        stack.append((x, z))

    for x in range(X0, X1 + 1):
        push(x, Z0)
        push(x, Z1)
    for z in range(Z0, Z1 + 1):
        push(X0, z)
        push(X1, z)
    while stack:
        x, z = stack.pop()
        push(x + 1, z)
        push(x - 1, z)
        push(x, z + 1)
        push(x, z - 1)
    return {(x, z) for x in range(X0, X1 + 1) for z in range(Z0, Z1 + 1)
            if (x, z) not in wall and (x, z) not in outside}


def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(a[i] + (b[i] - a[i]) * t + 0.5) for i in range(3))


def ground_colour(h):
    if h <= SHELF:
        return SHELF_COLOUR
    if h <= BANK_CREST:
        return mix(BANK_LOW, BANK_HIGH, (h - SHELF) / float(BANK_CREST - SHELF))
    return mix(CRAG_LOW, CRAG_HIGH, min(1.0, (h - BANK_CREST) / 26.0))


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return ImageFont.truetype(path, 14), ImageFont.truetype(path, 12), ImageFont.truetype(path, 19)
    except OSError:
        face = ImageFont.load_default()
        return face, face, face


def draw(heights, wall, inside, labels=True, captions=True):
    """The sheet. `labels` off drops the names drawn on the map, `captions` off the lines under it."""
    font, small, big = fonts()
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    img = Image.new("RGB", (LEFT + wide * SCALE + RIGHT, TOP + deep * SCALE + BOTTOM), (250, 250, 248))
    paint = ImageDraw.Draw(img)

    small_ground = Image.new("RGB", (wide, deep))
    pixels = small_ground.load()
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            pixels[x - X0, z - Z0] = ground_colour(heights[(x, z)])
    img.paste(small_ground.resize((wide * SCALE, deep * SCALE), Image.NEAREST), (LEFT, TOP))
    paint = ImageDraw.Draw(img)

    # the shelf's edge and the courses of the bank and the crag: a line on each face that looks north or west
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            h = heights[(x, z)]
            if h <= SHELF:
                continue
            step = BANK_STEP if h <= BANK_CREST else CRAG_STEP
            px0 = LEFT + (x - X0) * SCALE
            py0 = TOP + (z - Z0) * SCALE
            north = heights.get((x, z - 1))
            west = heights.get((x - 1, z))
            if north is not None and north < h:
                paint.line([px0, py0, px0 + SCALE - 1, py0], fill=step)
            if west is not None and west < h:
                paint.line([px0, py0, px0, py0 + SCALE - 1], fill=step)

    for (x, z), kind in wall.items():
        px0 = LEFT + (x - X0) * SCALE
        py0 = TOP + (z - Z0) * SCALE
        paint.rectangle([px0, py0, px0 + SCALE - 1, py0 + SCALE - 1],
                        fill=GATE_OPEN if kind == "gate" else WALL)

    for x in range((X0 // 32 + 1) * 32, X1 + 1, 32):
        px0 = LEFT + (x - X0) * SCALE
        paint.line([px0, TOP, px0, TOP + deep * SCALE], fill=(0, 0, 0), width=1)
    for z in range((Z0 // 32 + 1) * 32, Z1 + 1, 32):
        py0 = TOP + (z - Z0) * SCALE
        paint.line([LEFT, py0, LEFT + wide * SCALE, py0], fill=(0, 0, 0), width=1)
    for x in range((X0 // 64 + 1) * 64, X1 + 1, 64):
        px0 = LEFT + (x - X0) * SCALE
        paint.line([px0, TOP - 5, px0, TOP - 1], fill=(0, 0, 0))
        paint.text((px0 - 14, TOP - 20), "%d" % x, font=small, fill=(20, 20, 20))
    for z in range((Z0 // 64 + 1) * 64, Z1 + 1, 64):
        py0 = TOP + (z - Z0) * SCALE
        paint.line([LEFT - 5, py0, LEFT - 1, py0], fill=(0, 0, 0))
        paint.text((4, py0 - 7), "%d" % z, font=small, fill=(20, 20, 20))

    paint.text((LEFT, 12), "Gath Wor's walled shelf, 16 December 2026: the world generator's own ground, "
               "%d pixels a block, north up" % SCALE, font=big, fill=(15, 15, 15))
    legend = [("shelf 136", SHELF_COLOUR), ("137..147", BANK_LOW), ("crag 148+", CRAG_LOW),
              ("wall and towers", WALL), ("the gate's gap", GATE_OPEN)]
    lx = LEFT
    for label, swatch in legend:
        paint.rectangle([lx, 40, lx + 12, 50], fill=swatch, outline=(0, 0, 0))
        paint.text((lx + 16, 38), label, font=small, fill=(20, 20, 20))
        lx += 16 + 7 * len(label) + 16

    if labels:
        gx = LEFT + (GATE_X - X0) * SCALE
        gz = TOP + (GATE_Z - Z0) * SCALE
        paint.ellipse([gx - 7, gz - 7, gx + 7, gz + 7], outline=GATE_MARK, width=2)
        paint.line([gx + 8, gz + 8, gx + 40, gz + 40], fill=GATE_MARK, width=2)
        paint.text((gx + 42, gz + 34), "gate 4,515, -7,470", font=small, fill=(150, 20, 20),
                   stroke_width=2, stroke_fill=(250, 250, 248))

        for i, line in enumerate(("the bank, crest 147, 104 by 30:",
                                  "the hold's face is cut into",
                                  "its north face")):
            paint.text((LEFT + (4456 - X0) * SCALE, TOP + (-7517 + i * 6 - Z0) * SCALE), line, font=small,
                       fill=(60, 44, 24), stroke_width=2, stroke_fill=(250, 250, 248))
        paint.text((LEFT + (4352 - X0) * SCALE, TOP + (-7533 - Z0) * SCALE),
                   "the ring's wall walks round the bank too", font=small, fill=(40, 40, 50),
                   stroke_width=2, stroke_fill=(250, 250, 248))

        pxx = LEFT + (PIN_X - X0) * SCALE
        pzz = TOP + (PIN_Z - Z0) * SCALE
        paint.ellipse([pxx - 5, pzz - 5, pxx + 5, pzz + 5], outline=PIN_MARK, width=2)
        paint.text((pxx - 12 - 7 * len("the pin, shelf 136"), pzz + 4), "the pin, shelf 136", font=small,
                   fill=PIN_MARK, stroke_width=2, stroke_fill=(250, 250, 248))

    nx, ny = LEFT + wide * SCALE + 12, TOP + 14
    paint.polygon([(nx, ny), (nx - 7, ny + 18), (nx, ny + 12), (nx + 7, ny + 18)], fill=(20, 20, 20))
    paint.text((nx - 4, ny + 20), "N", font=small, fill=(20, 20, 20))

    if not captions:
        return img
    flat = sum(1 for p in inside if heights[p] == SHELF)
    bank = sum(1 for p in inside if SHELF < heights[p] <= BANK_CREST)
    y = TOP + deep * SCALE + 12
    paint.text((LEFT, y), "The ground the ring's wall holds: %s blocks. Of them, %s stand at the shelf's own floor, 136, "
               "and %s on the bank, 137 to 147." % (format(len(inside), ","), format(flat, ","), format(bank, ",")),
               font=font, fill=(20, 20, 20))
    y += 22
    for line, colour in (
            ("Drawn from the world generator's own ground (`ardaSample map`, current code): the pad, the bank and the "
             "crag, not a save's blocks.", (60, 60, 60)),
            ("Near-black is the ring `Contours` lays on the 136 rim: 1,046 columns walked, 12 towers, the rim stepped in "
             "two and the wall three thick,", (60, 60, 60)),
            ("a tower on the hundred and beside the gate. The gate's gap is at 4,515, -7,470.", (60, 60, 60)),
            ("The ring's 136 rim runs round the bank hill's foot too, so the same ring walks the shelf's rim and the bank "
             "loop as one line, and the wall", (60, 60, 60)),
            ("closes a loop round the bank. The bank is `ArdaMap.carnBank`'s: x 4,444..4,548 by z -7,521..-7,492, "
             "crest 147 at 4,496, -7,510.", (60, 60, 60)),
            ("Three pixels a block, so a tile from `carn_dum_pieces.py --tiles 3` pasted at 100% lands on this grid.",
             (60, 60, 60)),
            ("The raster: x 4,260..4,720 by z -7,850..-7,400, one block to the sample, from `./gradlew -I "
             "tools/sampleprobe.gradle ardaSample`", (60, 60, 60)),
            ("`-PprobeArgs=\"map 4260 -7850 4720 -7400 1 build/gathwor-ground.bin\" -x createMinecraftArtifacts`.",
             (60, 60, 60))):
        paint.text((LEFT, y), line, font=small, fill=colour)
        y += 18
    return img


def main():
    path = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else RASTER
    ground = load_ground(path)
    heights = {pos: value[0] for pos, value in ground.items()}
    geom = trace(heights)
    wall = geom["wall"]
    inside = inside_of(wall)
    print("read %d columns from %s" % (len(heights), path))
    print("rim %d columns, walked %d, stops %d, towers %d, wall columns %d, inside %d"
          % (geom["line"], geom["walked"], len(geom["stops"]), len(geom["spots"]), len(wall), len(inside)))
    print("towers:", [(geom["stops"][i][0], geom["stops"][i][1]) for i in geom["spots"]])
    OUT.mkdir(parents=True, exist_ok=True)
    img = draw(heights, wall, inside)
    img.save(OUT / "carn-dum-gathwor-shelf.png")
    print("wrote", OUT / "carn-dum-gathwor-shelf.png", img.size)
    return 0


if __name__ == "__main__":
    sys.exit(main())
