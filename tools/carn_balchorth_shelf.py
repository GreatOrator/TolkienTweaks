#!/usr/bin/env python3
"""Draws imlad Balchorth's walled shelf from the loaded save, block for block.

    python tools/carn_balchorth_shelf.py

The picture is top-down, north up, three pixels a block - the same scale as the tiles
`tools/carn_dum_pieces.py --tiles 3` writes, so a tile pasted at 100% on it puts one block on one
three-pixel square. The ground is coloured by its top block, the ring wall and the terraces'
stone in near black, the streets in pale grey, grid lines every 32 blocks and the numbers every 64.

The stepped mound is drawn over the ground from `ArdaMap.carnMound`'s own numbers: the five
platforms under the terraces and the 20-block fall on the west, the east and the back, 92 wide and
x 4,150..4,241 by z -7,622..-7,457. The save still holds the old, unbalanced mound, so the mound
in this picture is the code's, not the save's.

The window is the shelf and its gate: the pad's rim, 145 round 4,150, -7,530 as `Sites` reads it, so
the 140 contour the ring is laid on fits with room to spare - x 3,990..4,380 by z -7,750..-7,345. Its
west side is x 4,020 and its east x 4,340, which is why the window keeps more than a rim's margin.
The save is the chapter's own Arda dimension. A wall column is one whose top block, or the block under
a layer of snow, is one of the mod's mountain stones. Nothing here is placed in a world.
"""
import os
import pathlib
import struct
import sys
import zlib

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import grab_build  # noqa: E402

SAVE = ROOT / "run/saves/Chapter 2/dimensions/tolkienmobs/arda"
OUT = ROOT / "docs/images"

# The pad's rim, 145 round 4,150, -7,530, is where the ring's 140 contour is laid, and the ground's wander
# takes the wall to about x 4,020..4,340 by z -7,690..-7,405. The window holds that with ground round it.
# The gate is at 4,150, -7,405, in the south-west.
X0, Z0, X1, Z1 = 3990, -7750, 4380, -7345
GATE_X, GATE_Z = 4150, -7405
SCALE = 3
LEFT, TOP, RIGHT, BOTTOM = 76, 84, 40, 196

COLOURS = {
    "minecraft:snow": (240, 244, 250),
    "minecraft:water": (47, 111, 179),
    "minecraft:coarse_dirt": (138, 106, 74),
    "minecraft:podzol": (107, 79, 51),
    "minecraft:dirt": (122, 90, 60),
    "minecraft:grass_block": (111, 155, 79),
    "minecraft:short_grass": (127, 174, 85),
    "tolkienmobs:moss_patch": (109, 143, 74),
    "tolkienmobs:rockpile": (139, 139, 139),
    "minecraft:stone": (154, 154, 154),
    "minecraft:cobblestone": (119, 119, 123),
    "minecraft:mossy_cobblestone": (107, 123, 106),
    "minecraft:deepslate": (76, 76, 82),
    "minecraft:gravel": (148, 141, 132),
    "minecraft:cobbled_deepslate": (90, 90, 96),
    "minecraft:tuff": (108, 109, 102),
    "tolkienmobs:flower_brambles": (96, 126, 74),
}
WOOD = ("planks", "stairs", "slab", "fence", "log", "door", "trapdoor", "ladder", "scaffolding")
WALL = (26, 26, 34)
PATH = (206, 198, 176)
CACHE = {}

# `Sites.TERRACES`: five rows, 52 long from x 4,170 and 27 deep, at z -7,604, -7,577, -7,550, -7,523 and
# -7,496 for the levels 144, 150, 156, 162 and 168. The stair takes x 4,179..4,185 of every front.
TERRACES = [(144, -7604), (150, -7577), (156, -7550), (162, -7523), (168, -7496)]
TERRACE_X, TERRACE_LONG, TERRACE_DEEP = 4170, 52, 27
STAIR_X, STAIR_WIDE = 4179, 7
DECK = (246, 242, 228)
FRONT = (52, 66, 116)
# The pin of Balchorth, on the shelf at 171 north of the hall: `docs/carn-dum-region.md`'s own point.
PIN_X, PIN_Z = 4190, -7458

# `ArdaMap.carnMound`, 14 December 2026: the platforms start at z -7,619 and run 27 rows each at 144, 150, 156
# and 162 and 35 rows at 168 for the hall; the back then falls to the pad over 20 rows. The flanks fall from the
# terraces' own columns, x 4,170..4,221, to the pad over the same 20 blocks, so the mound is 92 wide.
MOUND_STEP_WEST, MOUND_STEP_EAST = 4170, 4221
MOUND_NORTH, MOUND_ROW0, MOUND_SOUTH = -7622, -7619, -7457
MOUND_FOOT, MOUND_FALL = 140, 20
MOUND_WEST = MOUND_STEP_WEST - MOUND_FALL
MOUND_EAST = MOUND_STEP_EAST + MOUND_FALL


def chunk_body(cx, cz):
    key = (cx >> 5, cz >> 5)
    if key not in CACHE:
        path = SAVE / "region" / ("r.%d.%d.mca" % key)
        CACHE[key] = path.read_bytes() if path.exists() else None
    raw = CACHE[key]
    if raw is None:
        return None
    index = 4 * ((cx & 31) + (cz & 31) * 32)
    offset = (raw[index] << 16) | (raw[index + 1] << 8) | raw[index + 2]
    if raw[index + 3] == 0:
        return None
    start = offset * 4096
    length, kind = struct.unpack(">IB", raw[start:start + 5])
    body = raw[start + 5:start + 4 + length]
    return zlib.decompress(body) if kind == 2 else body


def read_tops():
    """The top block of every column of the window, and the block under it."""
    out = {}
    for cx in range(X0 >> 4, (X1 >> 4) + 1):
        for cz in range(Z0 >> 4, (Z1 >> 4) + 1):
            body = chunk_body(cx, cz)
            if body is None:
                continue
            root = grab_build.read_nbt(body)
            sections = []
            for section in root.get("sections", []):
                states = section.get("block_states")
                if not states:
                    continue
                palette = [entry.get("Name") for entry in states.get("palette", [])]
                data = states.get("data")
                bits = max(4, (len(palette) - 1).bit_length())
                per = 64 // bits
                mask = (1 << bits) - 1
                cells = [0] * 4096
                if data is not None:
                    for i in range(4096):
                        cells[i] = (data[i // per] & ((1 << 64) - 1)) >> ((i % per) * bits) & mask
                sections.append((section.get("Y", 0), palette, cells))
            kept = {}
            for section_y, palette, cells in sorted(sections, key=lambda s: s[0], reverse=True):
                for i in range(4095, -1, -1):
                    name = palette[cells[i]]
                    if name == "minecraft:air":
                        continue
                    wx = cx * 16 + (i % 16)
                    wz = cz * 16 + ((i // 16) % 16)
                    if not (X0 <= wx <= X1 and Z0 <= wz <= Z1):
                        continue
                    y = section_y * 16 + (i // 256)
                    held = kept.get((wx, wz))
                    if held is None:
                        kept[(wx, wz)] = [y, name, 0, ""]
                    elif held[2] == 0 and held[3] == "":
                        held[2] = y
                        held[3] = name
            for pos, held in kept.items():
                if pos not in out:
                    out[pos] = (held[0], held[1], held[2], held[3])
    return out


def smooth(value):
    value = max(0.0, min(1.0, value))
    return value * value * (3.0 - 2.0 * value)


def mound(x, z):
    """The mound's height at a column, as `ArdaMap.carnMound` makes it; None outside its box."""
    if x < MOUND_WEST or x > MOUND_EAST or z < MOUND_NORTH or z > MOUND_SOUTH:
        return None
    row = z - MOUND_ROW0
    if row < 0:
        level = MOUND_FOOT
    elif row < 27:
        level = 144
    elif row < 54:
        level = 150
    elif row < 81:
        level = 156
    elif row < 108:
        level = 162
    elif row < 143:
        level = 168
    else:
        level = 168 - int((168 - MOUND_FOOT) * smooth((row - 142) / MOUND_FALL) + 0.5)
    out = max(MOUND_STEP_WEST - x, x - MOUND_STEP_EAST)
    if out > 0:
        level -= int((level - MOUND_FOOT) * smooth(out / MOUND_FALL) + 0.5)
    return max(level, MOUND_FOOT)


def built(cell):
    return "mountain_stone" in cell[1] or "mountain_stone" in cell[3]


def colour(cell):
    if built(cell):
        return WALL
    name = cell[1] if not cell[1].endswith("snow") else cell[3]
    if name in COLOURS:
        return COLOURS[name]
    if any(word in name for word in WOOD):
        return (176, 122, 63)
    if "leaves" in name:
        return (63, 107, 58)
    if "snow" in name:
        return COLOURS["minecraft:snow"]
    if "water" in name:
        return COLOURS["minecraft:water"]
    if "brick" in name:
        return (70, 70, 78)
    if "fence" in name:
        return (176, 122, 63)
    if "path" in name or "stone_brick" in name:
        return PATH
    return (192, 187, 177)


def inside_of(grid):
    """The columns the ring's closed line holds, with the seven-wide gate shut by a five-block grow."""
    wall = {pos for pos, cell in grid.items() if built(cell)}
    grown = set()
    for (x, z) in wall:
        for dx in range(-5, 6):
            for dz in range(-5, 6):
                if dx * dx + dz * dz <= 25:
                    grown.add((x + dx, z + dz))
    outside = {(x, Z0) for x in range(X0, X1 + 1)} | {(x, Z1) for x in range(X0, X1 + 1)} \
              | {(X0, z) for z in range(Z0, Z1 + 1)} | {(X1, z) for z in range(Z0, Z1 + 1)}
    outside = {p for p in outside if p not in grown}
    stack = list(outside)
    while stack:
        x, z = stack.pop()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            n = (x + dx, z + dz)
            if X0 <= n[0] <= X1 and Z0 <= n[1] <= Z1 and n not in grown and n not in outside:
                outside.add(n)
                stack.append(n)
    return wall, {p for p in grid if p not in grown and p not in outside}


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    if not os.path.exists(path):
        path = "C:/Windows/Fonts/arial.ttf"
    if not os.path.exists(path):
        return (ImageFont.load_default(),) * 3
    return ImageFont.truetype(path, 14), ImageFont.truetype(path, 12), ImageFont.truetype(path, 19)


def draw(grid, wall, inside, labels=True, captions=True):
    """The sheet. `labels` off drops the names drawn on the map, `captions` off the lines under it."""
    font, small, big = fonts()
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    img = Image.new("RGB", (LEFT + wide * SCALE + RIGHT, TOP + deep * SCALE + BOTTOM), (250, 250, 248))
    draw = ImageDraw.Draw(img)
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            cell = grid.get((x, z))
            if cell is None:
                continue
            px = LEFT + (x - X0) * SCALE
            py = TOP + (z - Z0) * SCALE
            draw.rectangle([px, py, px + SCALE - 1, py + SCALE - 1], fill=colour(cell))

    # the stepped mound, from `ArdaMap.carnMound`'s own numbers: the five platforms and the 20-block fall on the
    # west, the east and the back. A higher course is tinted stronger, so the steps read, and the foot is outlined.
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)
    raised = {}
    for x in range(MOUND_WEST, MOUND_EAST + 1):
        for z in range(MOUND_NORTH, MOUND_SOUTH + 1):
            h = mound(x, z)
            if h is not None and h > MOUND_FOOT:
                raised[(x, z)] = h
    for (x, z), h in raised.items():
        px = LEFT + (x - X0) * SCALE
        py = TOP + (z - Z0) * SCALE
        paint.rectangle([px, py, px + SCALE - 1, py + SCALE - 1], fill=DECK + (int(30 + (h - MOUND_FOOT) * 3.5),))
    edge = FRONT + (255,)
    step = (150, 116, 64, 190)
    for (x, z), h in raised.items():
        px = LEFT + (x - X0) * SCALE
        py = TOP + (z - Z0) * SCALE
        north = raised.get((x, z - 1))
        south = raised.get((x, z + 1))
        west = raised.get((x - 1, z))
        east = raised.get((x + 1, z))
        if north is None:
            paint.rectangle([px, py, px + SCALE - 1, py + 1], fill=edge)
        elif abs(north - h) >= 4:
            paint.line([px, py, px + SCALE - 1, py], fill=step)
        if south is None:
            paint.rectangle([px, py + SCALE - 2, px + SCALE - 1, py + SCALE - 1], fill=edge)
        elif abs(south - h) >= 4:
            paint.line([px, py + SCALE - 1, px + SCALE - 1, py + SCALE - 1], fill=step)
        if west is None:
            paint.rectangle([px, py, px + 1, py + SCALE - 1], fill=edge)
        elif abs(west - h) >= 4:
            paint.line([px, py, px, py + SCALE - 1], fill=step)
        if east is None:
            paint.rectangle([px + SCALE - 2, py, px + SCALE - 1, py + SCALE - 1], fill=edge)
        elif abs(east - h) >= 4:
            paint.line([px + SCALE - 1, py, px + SCALE - 1, py + SCALE - 1], fill=step)
    # the five terrace fronts, where `Sites.TERRACES` stands them, with the stair's 7 left open
    for level, zk in TERRACES:
        z0 = TOP + (zk - Z0) * SCALE
        for a, b in ((TERRACE_X, STAIR_X), (STAIR_X + STAIR_WIDE, TERRACE_X + TERRACE_LONG)):
            paint.rectangle([LEFT + (a - X0) * SCALE, z0 - 1, LEFT + (b - X0) * SCALE - 1, z0 + 1],
                            fill=FRONT + (255,))
    img = Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")
    draw = ImageDraw.Draw(img)

    for x in range((X0 // 32 + 1) * 32, X1 + 1, 32):
        px = LEFT + (x - X0) * SCALE
        draw.line([px, TOP, px, TOP + deep * SCALE], fill=(0, 0, 0), width=1)
    for z in range((Z0 // 32 + 1) * 32, Z1 + 1, 32):
        py = TOP + (z - Z0) * SCALE
        draw.line([LEFT, py, LEFT + wide * SCALE, py], fill=(0, 0, 0), width=1)
    for x in range((X0 // 64 + 1) * 64, X1 + 1, 64):
        px = LEFT + (x - X0) * SCALE
        draw.line([px, TOP - 5, px, TOP - 1], fill=(0, 0, 0))
        draw.text((px - 14, TOP - 20), "%d" % x, font=small, fill=(20, 20, 20))
    for z in range((Z0 // 64 + 1) * 64, Z1 + 1, 64):
        py = TOP + (z - Z0) * SCALE
        draw.line([LEFT - 5, py, LEFT - 1, py], fill=(0, 0, 0))
        draw.text((4, py - 7), "%d" % z, font=small, fill=(20, 20, 20))

    draw.text((LEFT, 12), "imlad Balchorth's walled shelf, 14 December 2026: what stands, "
              "%d pixels a block, north up" % SCALE, font=big, fill=(15, 15, 15))
    legend = [("snow", (240, 244, 250)), ("water", (47, 111, 179)), ("grass", (127, 174, 85)),
              ("rock", (139, 139, 139)), ("wall", WALL), ("mound", DECK), ("timber", (176, 122, 63))]
    lx = LEFT
    for label, swatch in legend:
        draw.rectangle([lx, 40, lx + 12, 50], fill=swatch, outline=(0, 0, 0))
        draw.text((lx + 16, 38), label, font=small, fill=(20, 20, 20))
        lx += 16 + 7 * len(label) + 16

    if labels:
        gx = LEFT + (GATE_X - X0) * SCALE
        gz = TOP + (GATE_Z - Z0) * SCALE
        draw.ellipse([gx - 7, gz - 7, gx + 7, gz + 7], outline=(190, 30, 30), width=2)
        draw.line([gx + 8, gz + 8, gx + 40, gz + 40], fill=(190, 30, 30), width=2)
        draw.text((gx + 42, gz + 34), "gate 4,150, -7,405", font=small, fill=(150, 20, 20))

        # the five terrace rows, named by their level, and the pin's shelf north of the hall
        for level, zk in TERRACES:
            tz = TOP + (zk - Z0) * SCALE + 4
            draw.text((LEFT + (TERRACE_X - X0) * SCALE + 4, tz), "%d" % level, font=small, fill=(40, 50, 90))
        tx = LEFT + (TERRACE_X - X0) * SCALE
        draw.text((tx, TOP + (-7597 - Z0) * SCALE), "the stair town", font=small, fill=(40, 50, 90))
        for i, line in enumerate(("the mound, 92 wide,", "20-block fall on", "west, east and back")):
            draw.text((LEFT + (4062 - X0) * SCALE, TOP + (-7568 + i * 10 - Z0) * SCALE), line, font=small,
                      fill=(40, 50, 90), stroke_width=2, stroke_fill=(250, 250, 248))

        pxx = LEFT + (PIN_X - X0) * SCALE
        pzz = TOP + (PIN_Z - Z0) * SCALE
        draw.ellipse([pxx - 5, pzz - 5, pxx + 5, pzz + 5], outline=(20, 60, 140), width=2)
        draw.text((pxx + 9, pzz + 4), "the pin, shelf 171", font=small, fill=(20, 60, 140),
                  stroke_width=2, stroke_fill=(250, 250, 248))

    nx, ny = LEFT + wide * SCALE + 12, TOP + 14
    draw.polygon([(nx, ny), (nx - 7, ny + 18), (nx, ny + 12), (nx + 7, ny + 18)], fill=(20, 20, 20))
    draw.text((nx - 4, ny + 20), "N", font=small, fill=(20, 20, 20))

    if not captions:
        return img
    flat = [p for p in inside if 140 <= grid[p][0] <= 145]
    caption = ("The ground the wall's line holds: %s blocks. Of them, %s stand at 140 to 145, the shelf's own floor."
               % (format(len(inside), ","), format(len(flat), ",")))
    draw.text((LEFT, TOP + deep * SCALE + 12), caption, font=font, fill=(20, 20, 20))
    draw.text((LEFT, TOP + deep * SCALE + 34),
              "Near-black is mountain stone - the ring wall, its towers and the crag; its crowned top reads as a dotted "
              "line from above.", font=small, fill=(60, 60, 60))
    draw.text((LEFT, TOP + deep * SCALE + 52),
              "Three pixels a block, so a tile from `carn_dum_pieces.py --tiles 3` pasted at 100% lands on this grid.",
              font=small, fill=(60, 60, 60))
    draw.text((LEFT, TOP + deep * SCALE + 70),
              "The count shuts the gate: the wall is grown five blocks so a seven-wide opening closes. The two rings "
              "meet at the north,", font=small, fill=(60, 60, 60))
    draw.text((LEFT, TOP + deep * SCALE + 88),
              "so the count runs to Urugarth's south wall there.", font=small, fill=(60, 60, 60))
    draw.text((LEFT, TOP + deep * SCALE + 142),
              "Every column of the window is made in the save: %s of %d read."
              % (format(len(grid), ","), wide * deep), font=small, fill=(60, 60, 60))
    draw.text((LEFT, TOP + deep * SCALE + 106),
              "The mound is drawn from ArdaMap.carnMound's numbers, not from the save: x 4,150..4,241 by z -7,622..-7,457,",
              font=small, fill=(40, 50, 90))
    draw.text((LEFT, TOP + deep * SCALE + 124),
              "the terraces' platforms and a 20-block fall on the west, the east and the back - the same on all three.",
              font=small, fill=(40, 50, 90))
    return img


def main():
    grid = read_tops()
    wall, inside = inside_of(grid)
    print("read %d columns, %d wall columns, %d inside" % (len(grid), len(wall), len(inside)))
    if inside:
        ix = [p[0] for p in inside]
        iz = [p[1] for p in inside]
        print("inside box x %d..%d by z %d..%d" % (min(ix), max(ix), min(iz), max(iz)))
    OUT.mkdir(parents=True, exist_ok=True)
    img = draw(grid, wall, inside)
    img.save(OUT / "carn-dum-balchorth-shelf.png")
    print("wrote", OUT / "carn-dum-balchorth-shelf.png", img.size)


if __name__ == "__main__":
    main()
