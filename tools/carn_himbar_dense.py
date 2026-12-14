#!/usr/bin/env python3
"""Draws Himbar's plan from the same layers as the layered file, on the shelf's own ground.

    python tools/carn_himbar_dense.py

There is one Himbar layout in this repo: the layered file `docs/images/carn-dum-himbar-true-size.psd`,
which starts from the owner's own copy and adds the extra banners and bone piles. This tool opens that
file and pastes its layers, at their own places, on a plan of the 148 flat the pads make and the ring
wall the save has raised. So the picture and the layered file cannot drift apart.

It writes `docs/images/carn-dum-himbar-dense.png`. Nothing here is placed in a world.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_dum_pieces as kit  # noqa: E402
import carn_shelf_sheet as field  # noqa: E402
import carn_urugarth_shelf as save  # noqa: E402

OUT = ROOT / "docs/images/carn-dum-himbar-dense.png"
LAYERED = ROOT / "docs/images/carn-dum-himbar-true-size.psd"

X0, X1, Z0, Z1 = 4400, 4700, -8060, -7790
SCALE = 3
SHELF_LEVEL = 148
# The ring's gate, for the label only.
SOUTH_GATE = -7835
LEFT, TOP, RIGHT, BOTTOM = 56, 104, 46, 150

FLAT_TONE = (214, 208, 186)
SHELF_TONE = (150, 158, 140)
STONE = (66, 62, 58)


def pieces():
    """Every template the kit holds, its tight box and its top course by column, the box's own corner at 0, 0."""
    out = {}
    for piece in kit.read_pieces():
        out[piece["name"]] = dict(
            cols={(x - piece["minx"], z - piece["minz"]): y for (x, z), y in piece["cols"].items()},
            low=piece["low"], high=piece["high"], filled=piece["filled"])
    return out


PIECES = pieces()


def turned(cols, turn):
    """The piece's columns after a turn, moved so its tight box starts at 0, 0."""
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
    """The 148 flat the pads make, as a set of columns."""
    x0, z0 = X0, Z0
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    drawn, made, mass, height, water = field.ground(x0, z0, wide, deep)
    return height == SHELF_LEVEL


FLAT = shelf()
# Nothing may stand in the ring wall or touch it: two blocks are kept clear on the wall's town side.
CLEARANCE = 2
WALLS = wall_cells()
CLEAR = {(x + dx, z + dz) for (x, z) in WALLS
         for dx in range(-CLEARANCE, CLEARANCE + 1) for dz in range(-CLEARANCE, CLEARANCE + 1)}


def on_shelf(piece):
    off = 0
    for (x, z) in piece["cols"]:
        wx, wz = piece["west"] + x, piece["north"] + z
        if not (X0 <= wx <= X1 and Z0 <= wz <= Z1) or not FLAT[wz - Z0, wx - X0]:
            off += 1
    return off


def shade(y, low, high, ramp):
    if high <= low:
        return ramp[len(ramp) // 2]
    step = (y - low) * (len(ramp) - 1) / (high - low)
    return ramp[max(0, min(len(ramp) - 1, int(round(step))))]


def layer_art(layer):
    """The layer's picture with its see-through part kept: the file holds it as a layer mask."""
    img = layer.topil().convert("RGBA")
    if layer.mask is not None:
        mask = layer.mask.topil().convert("L")
        if mask.size != img.size:
            mask = mask.resize(img.size)
        img.putalpha(mask)
    return img


def layers():
    """The pieces of the layered file, name, box and picture, without the ground layers."""
    doc = PSDImage.open(LAYERED)
    size = doc.size
    out = []
    for layer in doc:
        bbox = tuple(layer.bbox)
        if bbox == (0, 0, size[0], size[1]):
            continue
        out.append((layer.name, bbox, layer_art(layer)))
    return size, out


def main():
    size, rows = layers()
    print("layered file: canvas %s, %d pieces" % (size, len(rows)))

    wide = (X1 - X0 + 1) * SCALE
    deep = (Z1 - Z0 + 1) * SCALE
    img = Image.new("RGB", (LEFT + wide + RIGHT, TOP + deep + BOTTOM), (250, 250, 248))
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 15)
        small = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 12)
        tiny = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 11)
        big = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 20)
    except OSError:
        font = small = tiny = big = ImageFont.load_default()

    def px(x, z):
        return LEFT + (x - X0) * SCALE, TOP + (z - Z0) * SCALE

    for z in range(Z0, Z1 + 1):
        for x in range(X0, X1 + 1):
            a = px(x, z)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1],
                        fill=FLAT_TONE if FLAT[z - Z0, x - X0] else SHELF_TONE)
    for (x, z) in WALLS:
        a = px(x, z)
        d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=STONE)

    for name, bbox, art in rows:
        img.paste(art, (bbox[0], bbox[1]), art)

    for x in range((X0 // 32 + 1) * 32, X1 + 1, 32):
        a = px(x, Z0)
        d.line([a[0], TOP, a[0], TOP + deep], fill=(0, 0, 0), width=1)
    for z in range((Z0 // 32 + 1) * 32, Z1 + 1, 32):
        a = px(X0, z)
        d.line([LEFT, a[1], LEFT + wide, a[1]], fill=(0, 0, 0), width=1)
    for x in range((X0 // 64 + 1) * 64, X1 + 1, 64):
        a = px(x, Z0)
        d.text((a[0] - 14, TOP - 20), "%d" % x, font=tiny, fill=(20, 20, 20))
    for z in range((Z0 // 64 + 1) * 64, Z1 + 1, 64):
        a = px(X0, z)
        d.text((4, a[1] - 7), "%d" % z, font=tiny, fill=(20, 20, 20))

    d.text((LEFT, 10), "Himbar - the plan, drawn from the same layers as the layered file", font=big,
           fill=(15, 15, 15))
    d.text((LEFT, 34), "three pixels a block, north up | the 148 flat in cream, the bank in green, the ring wall "
                       "in dark stone", font=small, fill=(50, 50, 50))
    lx = LEFT
    for label, colour in (("flat at 148", FLAT_TONE), ("bank", SHELF_TONE), ("ring wall", STONE)):
        d.rectangle([lx, 70, lx + 12, 80], fill=colour, outline=(0, 0, 0))
        d.text((lx + 16, 68), label, font=tiny, fill=(20, 20, 20))
        lx += 16 + 7 * len(label) + 16

    d.text(px(4460, SOUTH_GATE - 2), "the ring's gate, in the south", font=tiny, fill=(20, 20, 20))
    nx, ny = LEFT + wide + 10, TOP + 10
    d.polygon([(nx, ny), (nx - 7, ny + 18), (nx, ny + 12), (nx + 7, ny + 18)], fill=(20, 20, 20))
    d.text((nx - 4, ny + 20), "N", font=tiny, fill=(20, 20, 20))

    # Every box is checked against the shelf's own ground and the two blocks kept clear of the ring wall.
    off, near = 0, 0
    for name, bbox, art in rows:
        west = X0 + (bbox[0] - LEFT) // SCALE
        north = Z0 + (bbox[1] - TOP) // SCALE
        wide_ = (bbox[2] - bbox[0]) // SCALE
        deep_ = (bbox[3] - bbox[1]) // SCALE
        outside = 0
        hits = 0
        for i in range(wide_):
            for j in range(deep_):
                x, z = west + i, north + j
                if not (X0 <= x <= X1 and Z0 <= z <= Z1) or not FLAT[z - Z0, x - X0]:
                    outside += 1
                if (x, z) in CLEAR:
                    hits += 1
        off += 1 if outside else 0
        near += 1 if hits else 0
    print("pieces off the 148 flat: %d; pieces in the wall's two-block line: %d" % (off, near))

    y = TOP + deep + 12
    lines = [
        "%d pieces, pasted at their own places: the owner's own layers and the three banner posts with a banner"
        % len(rows),
        "on each and the three bone piles that were added on top of them in the layered file.",
        "His T at the gate, his arches, spires, braziers, siege towers and trebuchets stand where he put them.",
        "Pieces off the 148 flat: %d. Pieces in the two blocks kept clear of the ring wall: %d." % (off, near),
    ]
    for i, line in enumerate(lines):
        d.text((LEFT, y + i * 17), line, font=small, fill=(40, 40, 40))
    d.line([LEFT, y + 4 * 17 + 8, LEFT + 20 * SCALE, y + 4 * 17 + 8], fill=(20, 20, 20), width=2)
    d.text((LEFT + 20 * SCALE + 8, y + 4 * 17), "20 blocks", font=small, fill=(20, 20, 20))
    img.save(OUT)
    print("wrote", OUT, img.size, "pieces", len(rows))
    return 0


if __name__ == "__main__":
    sys.exit(main())
