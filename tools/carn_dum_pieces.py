#!/usr/bin/env python3
"""One image of every Carn Dum template's footprint, labelled.

    python tools/carn_dum_pieces.py

Each tile draws the tight box of the piece's solid blocks from above, north up, coloured by its top
course. A piece is drawn at 4, 3 or 2 pixels a block by its size, and one for the castle, so every
tile is used; the caption gives the true width by depth, the filled columns and the height.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import grab_build  # noqa: E402

BASE = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
OUT = ROOT / "docs/images/carn-dum-pieces.png"
TILE_W, TILE_H = 252, 258
COLS = 7
HEAD = 84
BOX = 178
RAMP = [(158, 180, 202), (118, 143, 171), (78, 105, 137), (44, 69, 101), (20, 38, 64)]


def read_pieces():
    pieces = []
    for path in sorted(BASE.glob("*.nbt")):
        root = grab_build.read_nbt(path.read_bytes())
        blocks, _ = grab_build.blocks_from_template(root)
        solid = {p: state for p, state in blocks.items() if "air" not in state[0]}
        if not solid:
            continue
        columns = {}
        for (x, y, z) in solid:
            if (x, z) not in columns or y > columns[(x, z)]:
                columns[(x, z)] = y
        xs = [p[0] for p in columns]
        zs = [p[1] for p in columns]
        ys = list(columns.values())
        pieces.append(dict(name=path.stem, cols=columns, w=max(xs) - min(xs) + 1,
                           d=max(zs) - min(zs) + 1, low=min(ys), high=max(ys), filled=len(columns),
                           minx=min(xs), minz=min(zs)))
    return pieces


def shade(level, low, high):
    if high <= low:
        return RAMP[2]
    step = (level - low) * (len(RAMP) - 1) / (high - low)
    return RAMP[max(0, min(len(RAMP) - 1, int(round(step))))]


def main():
    pieces = read_pieces()
    rows = (len(pieces) + COLS - 1) // COLS
    path = "C:/Windows/Fonts/consola.ttf"
    font = ImageFont.truetype(path, 13)
    small = ImageFont.truetype(path, 11)
    big = ImageFont.truetype(path, 20)

    img = Image.new("RGB", (COLS * TILE_W, HEAD + rows * TILE_H + 34), (250, 250, 248))
    draw = ImageDraw.Draw(img)
    draw.text((16, 14), "Carn Dum: every piece's footprint, read from its .nbt file - north up",
              font=big, fill=(15, 15, 15))
    draw.text((16, 42), "The tight box of the piece's solid blocks, seen from above, coloured by its top course.",
              font=small, fill=(40, 40, 40))
    draw.text((16, 60), "Each piece is drawn to fit its tile, so sizes compare by the numbers, not the tiles. "
                        "A tile's line is its width by depth, filled columns and height.",
              font=small, fill=(40, 40, 40))

    for index, piece in enumerate(pieces):
        ox = (index % COLS) * TILE_W
        oy = HEAD + (index // COLS) * TILE_H
        draw.rectangle([ox + 2, oy + 2, ox + TILE_W - 3, oy + TILE_H - 3], outline=(222, 222, 218))
        span = max(piece["w"], piece["d"])
        scale = 4 if span <= 30 else 3 if span <= 50 else 2 if span <= 84 else 1
        wide, deep = piece["w"] * scale, piece["d"] * scale
        left = ox + (TILE_W - wide) // 2
        top = oy + 10 + (BOX - deep) // 2
        for (x, z), y in piece["cols"].items():
            px = left + (x - piece["minx"]) * scale
            py = top + (z - piece["minz"]) * scale
            draw.rectangle([px, py, px + scale - 1, py + scale - 1],
                           fill=shade(y, piece["low"], piece["high"]))
        draw.rectangle([left - 1, top - 1, left + wide, top + deep], outline=(70, 70, 70))
        draw.text((ox + 8, oy + BOX + 16), piece["name"], font=font, fill=(15, 15, 15))
        draw.text((ox + 8, oy + BOX + 32),
                  "%d by %d, %d columns, %d high" % (piece["w"], piece["d"], piece["filled"],
                                                     piece["high"] - piece["low"] + 1),
                  font=small, fill=(50, 50, 50))

    draw.text((16, HEAD + rows * TILE_H + 10),
              "The box is the piece's own frame, not the file's padded size. Nothing here is placed.",
              font=small, fill=(60, 60, 60))
    img.save(OUT)
    print("wrote", OUT, img.size, "pieces", len(pieces))


if __name__ == "__main__":
    main()
