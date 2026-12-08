"""Draws the drawing's cells and the world's pins over the reference terrain.

`arda_grid_overlay.py` measures hard-coded boxes against `Reference/ME_Terrain_albedo.png` through the same
calibration the bake uses. This does the same for the cells `ArdaMap.draw()` fills and for the pins in
`Pins.SOURCE`, so a fill can be read against the country the reference draws: a cell over the reference's
Shire is right, a cell over open Eriador while the pins stand on the Shire is not.

    python tools/arda_cells.py --x -1600 3200 --z -4400 2000 \\
        --country SHIRE --country OLD_FOREST --country BARROW_DOWNS \\
        --out build/tmp/shire-cells.png

`--country` may be given more than once; the fills are read out of `ArdaMap.java` by name, so the boxes are
the code's and not a copy. `--bare` draws the reference with the cell grid alone, and `--pins` adds
`Pins.SOURCE`. `--fill NAME:c0,r0,c1,r1` draws a dashed cell range instead of the code's, for a corrected
shape read off the terrain:

    python tools/arda_cells.py --x -2000 3500 --z -4600 -400 --pins \\
        --fill SHIRE:8,12,12,15 --out build/tmp/shire-corrected.png
"""
import argparse
import json
import os
import re
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import arda_frame  # noqa: E402
import arda_map  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REFERENCE = os.path.join("Reference", "ME_Terrain_albedo.png")
ARDA_MAP = "src/main/java/com/greatorator/tolkienmobs/world/registration/ArdaMap.java"
PIN_SOURCE = "src/main/java/com/greatorator/tolkienmobs/faction/Pins.java"
COLOURS = [(226, 40, 40), (240, 190, 40), (60, 210, 220), (230, 120, 230), (120, 220, 120)]


def calibration():
    cal = json.load(open(os.path.join("Reference", "work", "calibration.json")))
    return (cal["blocks_per_8192_pixel"]["x"], cal["origin_block"]["x"],
            cal["blocks_per_8192_pixel"]["z"], cal["origin_block"]["z"])


def fills(wanted):
    text = open(os.path.join(ROOT, ARDA_MAP), encoding="utf-8").read()
    found = {}
    for name, c0, r0, c1, r1 in re.findall(
            r"fill\(map, Country\.([A-Z_0-9]+), (\d+), (\d+), (\d+), (\d+)\)", text):
        if name in wanted:
            found.setdefault(name, []).append(tuple(int(v) for v in (c0, r0, c1, r1)))
    return found


def pins():
    text = open(os.path.join(ROOT, PIN_SOURCE), encoding="utf-8").read()
    rows = re.findall(r'Map\.entry\("([^"]+)",\s*new BlockPos\((-?\d+),\s*(-?\d+),\s*(-?\d+)\)\)', text)
    return [(name, int(x), int(z)) for name, x, y, z in rows]


def cell_box(column, row):
    """The blocks a cell covers, as `fill` numbers them."""
    return ((column - arda_frame.ORIGIN_COLUMN) * arda_frame.CELL,
            (row - arda_frame.ORIGIN_ROW) * arda_frame.CELL,
            (column - arda_frame.ORIGIN_COLUMN + 1) * arda_frame.CELL,
            (row - arda_frame.ORIGIN_ROW + 1) * arda_frame.CELL)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--x", nargs=2, type=int, required=True)
    parser.add_argument("--z", nargs=2, type=int, required=True)
    parser.add_argument("--out", required=True)
    parser.add_argument("--country", action="append", default=[])
    parser.add_argument("--fill", action="append", default=[], metavar="NAME:C0,R0,C1,R1")
    parser.add_argument("--pins", action="store_true")
    parser.add_argument("--bare", action="store_true")
    parser.add_argument("--title", default="")
    args = parser.parse_args()

    sx, ox, sz, oz = calibration()
    reference = Image.open(REFERENCE).convert("RGB")
    left = int((args.x[0] - ox) / sx)
    right = int((args.x[1] - ox) / sx)
    top = int((args.z[0] - oz) / sz)
    bottom = int((args.z[1] - oz) / sz)
    crop = reference.crop((left, top, right, bottom))

    def across(block_x):
        return (block_x - args.x[0]) / sx

    def along(block_z):
        return (block_z - args.z[0]) / sz

    pen = ImageDraw.Draw(crop, "RGBA")
    font = arda_map.font

    # The cell grid, numbered where a corrected fill would be read off it.
    for column in range(0, 48):
        cell_left, cell_right = cell_box(column, 0)[0], cell_box(column, 0)[2]
        x = across(cell_left)
        if -1 <= x <= crop.width:
            pen.line([(x, 0), (x, crop.height)], fill=(255, 255, 255, 70), width=1)
            pen.text((x + 2, 2), str(column), font=font(13), fill=(255, 255, 255, 230))
    for row in range(0, 36):
        cell_top = cell_box(0, row)[1]
        z = along(cell_top)
        if -1 <= z <= crop.height:
            pen.line([(0, z), (crop.width, z)], fill=(255, 255, 255, 70), width=1)
            pen.text((2, z + 1), str(row), font=font(13), fill=(255, 255, 255, 230))

    if not args.bare:
        found = fills(set(args.country))
        for index, name in enumerate(args.country):
            colour = COLOURS[index % len(COLOURS)]
            for c0, r0, c1, r1 in found.get(name, []):
                box = [across(cell_box(c0, r0)[0]), along(cell_box(c0, r0)[1]),
                       across(cell_box(c1, r1)[2]), along(cell_box(c1, r1)[3])]
                pen.rectangle(box, outline=colour + (255,), width=3)
                pen.text((box[0] + 4, box[1] + 3), "%s  c%d-%d r%d-%d" % (name, c0, c1, r0, r1),
                         font=font(15), fill=colour + (255,))

    # A corrected range, dashed so it cannot be mistaken for a box the code already draws.
    for index, spec in enumerate(args.fill):
        name, _, numbers = spec.partition(":")
        c0, r0, c1, r1 = (int(v) for v in numbers.split(","))
        colour = COLOURS[(index + len(args.country)) % len(COLOURS)]
        box = [across(cell_box(c0, r0)[0]), along(cell_box(c0, r0)[1]),
               across(cell_box(c1, r1)[2]), along(cell_box(c1, r1)[3])]
        for first, second in (((box[0], box[1]), (box[2], box[1])), ((box[2], box[1]), (box[2], box[3])),
                              ((box[2], box[3]), (box[0], box[3])), ((box[0], box[3]), (box[0], box[1]))):
            length = max(1.0, ((second[0] - first[0]) ** 2 + (second[1] - first[1]) ** 2) ** 0.5)
            for step in range(0, int(length), 14):
                share, tail = step / length, min(1.0, (step + 8) / length)
                pen.line([(first[0] + (second[0] - first[0]) * share,
                           first[1] + (second[1] - first[1]) * share),
                          (first[0] + (second[0] - first[0]) * tail,
                           first[1] + (second[1] - first[1]) * tail)], fill=colour + (255,), width=4)
        pen.text((box[0] + 4, box[1] + 3), "%s  c%d-%d r%d-%d  (corrected)" % (name, c0, c1, r0, r1),
                 font=font(15), fill=colour + (255,))

    if args.pins:
        for name, block_x, block_z in pins():
            x, z = across(block_x), along(block_z)
            if not (0 <= x < crop.width and 0 <= z < crop.height):
                continue
            pen.ellipse([x - 4, z - 4, x + 4, z + 4], fill=(255, 255, 255, 255))
            pen.ellipse([x - 3, z - 3, x + 3, z + 3], fill=(200, 30, 30, 255))
            arda_map.label(pen, int(x) + 6, int(z) - 18, name, 14)

    caption = args.title or "Reference terrain, the drawing's cells and the pins"
    caption = "%s   x %d..%d  z %d..%d" % (caption, args.x[0], args.x[1], args.z[0], args.z[1])
    canvas = Image.new("RGB", (crop.width, crop.height + 26), (250, 250, 248))
    canvas.paste(crop, (0, 0))
    arda_map.label(ImageDraw.Draw(canvas), 6, crop.height + 4, caption, 15)

    os.makedirs(os.path.dirname(args.out) or ".", exist_ok=True)
    canvas.save(args.out)
    print("%s %s" % (args.out, canvas.size))
    for spec in args.fill:
        name, _, numbers = spec.partition(":")
        c0, r0, c1, r1 = (int(v) for v in numbers.split(","))
        print("  %-14s columns %d-%d  rows %d-%d  ->  x %d..%d  z %d..%d  (given)"
              % (name, c0, c1, r0, r1, cell_box(c0, r0)[0], cell_box(c1, r1)[2],
                 cell_box(c0, r0)[1], cell_box(c1, r1)[3]))
    for name in args.country:
        for c0, r0, c1, r1 in fills({name}).get(name, []):
            print("  %-14s columns %d-%d  rows %d-%d  ->  x %d..%d  z %d..%d"
                  % (name, c0, c1, r0, r1, cell_box(c0, r0)[0], cell_box(c1, r1)[2],
                     cell_box(c0, r0)[1], cell_box(c1, r1)[3]))


if __name__ == "__main__":
    main()
