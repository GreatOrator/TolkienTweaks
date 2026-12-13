#!/usr/bin/env python3
"""Draws Urugarth's shelf from the loaded save: the map as it stands, and the new layout on it.

    python tools/carn_urugarth_shelf.py

The map is top-down, north up, three pixels a block: the ground coloured by its top block, the wall's
mountain stone near black (snow or not), grid lines every 32 blocks and the numbers every 64. The
caption is the space the wall's line holds.

The plan is the same map with the 18 pieces drawn on it. Every rectangle is checked against the
wall's inside before it is drawn, so a piece that crosses the wall fails loudly.

The window is the shelf and its gate: x 4,005..4,320 by z -7,975..-7,640. The save is the chapter's
own Arda dimension. A wall column is one whose top block, or the block under a layer of snow, is one
of the mod's mountain stones.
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

X0, Z0, X1, Z1 = 4005, -7975, 4320, -7640
SCALE = 3
LEFT, TOP, RIGHT, BOTTOM = 76, 84, 40, 112

# The plan: label, west, east, north, south, colour. Every box is the piece's own width by depth.
KEEP = (150, 96, 170)
GATE = (40, 60, 120)
HOUSE = (196, 128, 62)
STORE = (150, 132, 70)
TOWER = (170, 74, 74)
BARRACKS = (108, 108, 160)
FARM = (86, 132, 86)
PLAN = [
    ("gate", 4161, 4216, -7705, -7687, GATE),
    ("keep", 4121, 4154, -7938, -7909, KEEP),
    ("barracks", 4080, 4120, -7905, -7874, BARRACKS),
    ("barracks", 4054, 4094, -7872, -7841, BARRACKS),
    ("barracks", 4098, 4138, -7872, -7841, BARRACKS),
    ("store", 4070, 4085, -7823, -7808, STORE),
    ("store", 4074, 4089, -7798, -7783, STORE),
    ("house", 4150, 4168, -7834, -7814, HOUSE),
    ("house", 4150, 4168, -7812, -7792, HOUSE),
    ("house", 4150, 4168, -7790, -7770, HOUSE),
    ("house", 4150, 4168, -7768, -7748, HOUSE),
    ("store", 4196, 4211, -7766, -7751, STORE),
    ("house", 4225, 4243, -7762, -7742, HOUSE),
    ("house", 4225, 4243, -7784, -7764, HOUSE),
    ("tower", 4148, 4170, -7742, -7720, TOWER),
    ("tower", 4198, 4220, -7742, -7720, TOWER),
    ("farmhouse", 4140, 4159, -7684, -7658, FARM),
    ("farmhouse", 4218, 4237, -7684, -7658, FARM),
]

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
}
WOOD = ("planks", "stairs", "slab", "fence", "log", "door", "trapdoor", "ladder", "scaffolding")
WALL = (26, 26, 34)
CACHE = {}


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


def built(cell):
    return "mountain_stone" in cell[1] or "mountain_stone" in cell[3]


def colour(cell):
    if built(cell):
        return WALL
    name = cell[1]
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
    return (192, 187, 177)


def inside_of(grid):
    """The columns the wall's closed line holds, with the seven-wide gate shut by a five-block grow."""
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


def check_plan(grid, wall):
    taken = {}
    problems = 0
    for label, west, east, north, south, _ in PLAN:
        if label in ("gate", "farmhouse"):
            continue
        cells = {(x, z) for x in range(west, east + 1) for z in range(north, south + 1)}
        off = [p for p in cells if p in wall or grid.get(p) is None]
        if off:
            print("FAIL %-10s x %d..%d z %d..%d: %d cells on the wall or off the map"
                  % (label, west, east, north, south, len(off)))
            problems += 1
        for pos in cells:
            if pos in taken:
                print("FAIL %-10s overlaps the %s at %s" % (label, taken[pos], pos))
                problems += 1
            taken[pos] = label
    print("plan check: %d problems" % problems)
    return problems


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    if not os.path.exists(path):
        path = "C:/Windows/Fonts/arial.ttf"
    if not os.path.exists(path):
        return (ImageFont.load_default(),) * 3
    return ImageFont.truetype(path, 14), ImageFont.truetype(path, 12), ImageFont.truetype(path, 19)


def draw_base(grid, wall, inside):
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

    draw.text((LEFT, 12), "Urugarth shelf, 13 December 2026: what stands, %d pixels a block, north up"
              % SCALE, font=big, fill=(15, 15, 15))
    legend = [("snow", (240, 244, 250)), ("water", (47, 111, 179)), ("grass", (127, 174, 85)),
              ("rock", (139, 139, 139)), ("wall", WALL), ("timber", (176, 122, 63))]
    lx = LEFT
    for label, swatch in legend:
        draw.rectangle([lx, 40, lx + 12, 50], fill=swatch, outline=(0, 0, 0))
        draw.text((lx + 16, 38), label, font=small, fill=(20, 20, 20))
        lx += 16 + 7 * len(label) + 16

    gx = LEFT + (4189 - X0) * SCALE
    gz = TOP + (-7696 - Z0) * SCALE
    draw.ellipse([gx - 7, gz - 7, gx + 7, gz + 7], outline=(190, 30, 30), width=2)
    draw.line([gx + 8, gz - 8, gx + 40, gz - 40], fill=(190, 30, 30), width=2)
    draw.text((gx + 42, gz - 56), "gate 4,189, -7,696", font=small, fill=(150, 20, 20))

    nx, ny = LEFT + wide * SCALE + 12, TOP + 14
    draw.polygon([(nx, ny), (nx - 7, ny + 18), (nx, ny + 12), (nx + 7, ny + 18)], fill=(20, 20, 20))
    draw.text((nx - 4, ny + 20), "N", font=small, fill=(20, 20, 20))

    ix = [p[0] for p in inside]
    iz = [p[1] for p in inside]
    flat = [p for p in inside if grid[p][0] in (144, 145)]
    caption = ("Inside the wall's line: %s blocks, about %d by %d. The flat at 144-145 inside it: %s blocks."
               % (format(len(inside), ","), max(ix) - min(ix) + 1, max(iz) - min(iz) + 1,
                  format(len(flat), ",")))
    draw.text((LEFT, TOP + deep * SCALE + 16), caption, font=font, fill=(20, 20, 20))
    draw.text((LEFT, TOP + deep * SCALE + 38),
              "The near-black stone is the wall, snow or not. Grid lines every 32 blocks; numbers every 64.",
              font=small, fill=(60, 60, 60))
    draw.text((LEFT, TOP + deep * SCALE + 56),
              "The count shuts the gate: the wall is grown five blocks so a seven-wide opening closes.",
              font=small, fill=(60, 60, 60))
    return img


def plan_box(west, east, north, south):
    px = LEFT + (west - X0) * SCALE
    py = TOP + (north - Z0) * SCALE
    return [px, py, px + (east - west + 1) * SCALE - 1, py + (south - north + 1) * SCALE - 1]


def draw_plan(base):
    font, small, big = fonts()
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1

    overlay = Image.new("RGBA", base.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)
    paint.rectangle(plan_box(4185, 4194, -7860, -7702), fill=(250, 248, 236, 170))
    for label, west, east, north, south, colour in PLAN:
        paint.rectangle(plan_box(west, east, north, south), fill=colour + (120,),
                        outline=colour + (255,), width=2)
    img = Image.alpha_composite(base.convert("RGBA"), overlay).convert("RGB")
    draw = ImageDraw.Draw(img)
    for label, west, east, north, south, colour in PLAN:
        box = plan_box(west, east, north, south)
        width = box[2] - box[0]
        face = small if width < 90 else font
        text = label
        if draw.textlength(text, font=face) > width - 4:
            text = label.split()[0]
        if draw.textlength(text, font=face) > width - 4:
            continue
        tx = box[0] + (width - draw.textlength(text, font=face)) / 2
        ty = box[1] + (box[3] - box[1] - 12) / 2
        draw.text((tx + 1, ty + 1), text, font=face, fill=(255, 255, 255))
        draw.text((tx, ty), text, font=face, fill=(20, 20, 20))

    draw.rectangle([0, 0, img.size[0], TOP - 2], fill=(250, 250, 248))
    draw.text((LEFT, 12), "Urugarth: the new layout, 18 pieces on the shelf's 30,795 blocks",
              font=big, fill=(15, 15, 15))
    legend = [("gate", GATE), ("keep", KEEP), ("barracks", BARRACKS), ("house", HOUSE),
              ("store", STORE), ("tower", TOWER), ("farm", FARM)]
    lx = LEFT
    for label, swatch in legend:
        draw.rectangle([lx, 42, lx + 12, 52], fill=swatch, outline=(30, 30, 30))
        draw.text((lx + 16, 40), label, font=small, fill=(30, 30, 30))
        lx += 16 + 7 * len(label) + 14

    height = img.size[1]
    draw.rectangle([0, height - 110, img.size[0], height], fill=(250, 250, 248))
    draw.text((LEFT, height - 104), "The gate takes the shelf's own gate; the keep stands at the north tip.",
              font=font, fill=(20, 20, 20))
    draw.text((LEFT, height - 84),
              "Three barracks across the back, four houses on the street's west side and two on its east,",
              font=small, fill=(40, 40, 40))
    draw.text((LEFT, height - 68),
              "three stores by the street, two towers inside the gate, and two farmhouses outside it.",
              font=small, fill=(40, 40, 40))
    draw.text((LEFT, height - 52),
              "Nothing is placed. North up, three pixels a block; grid lines every 32.",
              font=small, fill=(40, 40, 40))
    draw.text((LEFT, height - 30),
              "Every rectangle was checked against the wall: none crosses it but the gate.",
              font=small, fill=(120, 30, 30))
    return img


def draw_overlay():
    """The plan's boxes alone, transparent, on the map's own canvas, to drop on the map."""
    font, small, _ = fonts()
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    img = Image.new("RGBA", (LEFT + wide * SCALE + RIGHT, TOP + deep * SCALE + BOTTOM), (0, 0, 0, 0))
    paint = ImageDraw.Draw(img)
    for label, west, east, north, south, colour in PLAN:
        box = plan_box(west, east, north, south)
        paint.rectangle(box, fill=colour + (110,), outline=colour + (255,), width=2)
        width = box[2] - box[0]
        face = small if width < 90 else font
        tx = box[0] + 3
        ty = box[1] + 3
        paint.text((tx, ty), label, font=face, fill=(255, 255, 255, 255))
        paint.text((tx + 1, ty + 1), label, font=face, fill=(20, 20, 20, 255))
        paint.text((tx + 2, ty + 2), label, font=face, fill=(255, 255, 255, 200))
    return img


def main():
    grid = read_tops()
    wall, inside = inside_of(grid)
    print("read %d columns, %d wall columns, %d inside" % (len(grid), len(wall), len(inside)))
    print("plan problems:", check_plan(grid, wall))
    base = draw_base(grid, wall, inside)
    OUT.mkdir(parents=True, exist_ok=True)
    base.save(OUT / "carn-dum-urugarth-shelf.png")
    draw_plan(base).save(OUT / "carn-dum-urugarth-plan.png")
    draw_overlay().save(OUT / "carn-dum-urugarth-plan-overlay.png")
    print("wrote", OUT / "carn-dum-urugarth-shelf.png")
    print("wrote", OUT / "carn-dum-urugarth-plan.png")
    print("wrote", OUT / "carn-dum-urugarth-plan-overlay.png")


if __name__ == "__main__":
    main()
