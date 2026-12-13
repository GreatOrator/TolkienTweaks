#!/usr/bin/env python3
"""One image of every Carn Dum template's footprint, and a tile for each piece.

    python tools/carn_dum_pieces.py                # the sheet, one pixel a block
    python tools/carn_dum_pieces.py --tiles 3      # one file for each piece, three pixels a block

Each tile draws the tight box of the piece's solid blocks from above, north up, coloured by its top
course. Every piece is drawn at one pixel a block, so the tiles compare by eye; the caption gives the
width by depth, the filled columns and the height.

--tiles writes the pieces for an image editor, into docs/images/carn-dum-tiles/. A file is the piece's
width by depth in blocks times the scale, with no border or margin, so a tile pasted at 100% on the
shelf map (three pixels a block) sits on the map's grid.
"""
import argparse
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import grab_build  # noqa: E402

BASE = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
OUT = ROOT / "docs/images/carn-dum-pieces.png"
TILES = ROOT / "docs/images/carn-dum-tiles"
TILE_W, TILE_H = 196, 214
COLS = 8
HEAD = 84
BOX = 176
RAMP = [(158, 180, 202), (118, 143, 171), (78, 105, 137), (44, 69, 101), (20, 38, 64)]


def read_pieces():
    pieces = []
    for path in sorted(BASE.glob("*.nbt")):
        root = grab_build.read_nbt(path.read_bytes())
        blocks, size = grab_build.blocks_from_template(root)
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
                           minx=min(xs), minz=min(zs), wide=size[0], deep=size[2]))
    return pieces


def shade(level, low, high):
    if high <= low:
        return RAMP[2]
    step = (level - low) * (len(RAMP) - 1) / (high - low)
    return RAMP[max(0, min(len(RAMP) - 1, int(round(step))))]


def sheet(pieces):
    rows = (len(pieces) + COLS - 1) // COLS
    path = "C:/Windows/Fonts/consola.ttf"
    font = ImageFont.truetype(path, 12)
    small = ImageFont.truetype(path, 10)
    big = ImageFont.truetype(path, 20)

    img = Image.new("RGB", (COLS * TILE_W, HEAD + rows * TILE_H + 34), (250, 250, 248))
    draw = ImageDraw.Draw(img)
    draw.text((16, 14), "Carn Dum: every piece's footprint, one pixel a block - north up",
              font=big, fill=(15, 15, 15))
    draw.text((16, 42), "The tight box of the piece's solid blocks, seen from above, coloured by its top course.",
              font=small, fill=(40, 40, 40))
    draw.text((16, 58), "Every piece is at the same scale, so the tiles compare by eye. "
                        "A tile's line is its width by depth, filled columns and height.",
              font=small, fill=(40, 40, 40))

    for index, piece in enumerate(pieces):
        ox = (index % COLS) * TILE_W
        oy = HEAD + (index // COLS) * TILE_H
        draw.rectangle([ox + 2, oy + 2, ox + TILE_W - 3, oy + TILE_H - 3], outline=(222, 222, 218))
        wide, deep = piece["w"], piece["d"]
        left = ox + (TILE_W - wide) // 2
        top = oy + 10 + (BOX - deep) // 2
        for (x, z), y in piece["cols"].items():
            px = left + (x - piece["minx"])
            py = top + (z - piece["minz"])
            draw.rectangle([px, py, px, py], fill=shade(y, piece["low"], piece["high"]))
        draw.rectangle([left - 1, top - 1, left + wide, top + deep], outline=(70, 70, 70))
        draw.text((ox + 6, oy + BOX + 14), piece["name"], font=font, fill=(15, 15, 15))
        draw.text((ox + 6, oy + BOX + 30),
                  "%d by %d, %d columns, %d high" % (piece["w"], piece["d"], piece["filled"],
                                                     piece["high"] - piece["low"] + 1),
                  font=small, fill=(50, 50, 50))

    draw.text((16, HEAD + rows * TILE_H + 10),
              "The box is the piece's own frame, not the file's padded size. Nothing here is placed.",
              font=small, fill=(60, 60, 60))
    img.save(OUT)
    print("wrote", OUT, img.size, "pieces", len(pieces))


def tiles(pieces, scale):
    """One file for each piece, the template's own frame, so a corner pasted on a block is exact."""
    TILES.mkdir(parents=True, exist_ok=True)
    largest = (0, 0)
    lines = ["%s  %d by %d blocks, footprint at %d, %d in the frame, %d columns, %d high"
             % (piece["name"], piece["wide"], piece["deep"], piece["minx"], piece["minz"],
                piece["filled"], piece["high"] - piece["low"] + 1) for piece in pieces]
    for piece in pieces:
        img = Image.new("RGBA", (piece["wide"] * scale, piece["deep"] * scale), (0, 0, 0, 0))
        paint = ImageDraw.Draw(img)
        for (x, z), y in piece["cols"].items():
            px = x * scale
            py = z * scale
            paint.rectangle([px, py, px + scale - 1, py + scale - 1], fill=shade(y, piece["low"], piece["high"]))
        img.save(TILES / (piece["name"] + ".png"))
        largest = max(largest, img.size)
    (TILES / "tiles.txt").write_text("\n".join(lines) + "\n")
    print("wrote %d files to %s, %d pixels a block, largest %d by %d"
          % (len(pieces), TILES, scale, largest[0], largest[1]))


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--tiles", type=int, default=0, metavar="SCALE",
                        help="also write one PNG for each piece at this many pixels a block")
    parser.add_argument("--no-sheet", action="store_true", help="skip the sheet")
    args = parser.parse_args()

    pieces = read_pieces()
    if not args.no_sheet:
        sheet(pieces)
    if args.tiles:
        tiles(pieces, args.tiles)


if __name__ == "__main__":
    main()
