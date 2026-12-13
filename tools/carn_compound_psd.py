#!/usr/bin/env python3
"""Writes the owner's compound as a layered PSD at the pieces' true size, so he can open it and go on.

    python tools/carn_compound_psd.py

His shelf PSD holds the map as its background and one tile for each piece he pasted. The tiles are one
pixel a block and the map is three, so each slot is a third of its piece. This tool matches each tile to
its piece as `carn_compound_rebuild.py` does, then puts the real piece on that slot, scaled by three
about the west and north corner, so his streets and his order stay.

The new file has a map layer at the bottom, then one see-through layer for each piece, named after the
piece. A layer holds the piece's tight box at three pixels a block. The tool reads the file back and
checks every layer's place and the merged picture before it reports success.
"""
import pathlib
import sys

from PIL import Image, ImageDraw
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_compound_rebuild as rebuild  # noqa: E402
import carn_dum_pieces as kit  # noqa: E402

MAP = ROOT / "docs/images/carn-dum-urugarth-shelf.png"
TILES = ROOT / "docs/images/carn-dum-tiles"
OUT = ROOT / "docs/images/carn-dum-compound-true-size.psd"
FLAT = ROOT / "docs/images/carn-dum-compound-true-size.png"
SCALE = 3
LEFT, TOP = rebuild.LEFT, rebuild.TOP


def tight(piece, scale):
    """The piece's tight box at this scale, see-through, no rim."""
    img = Image.new("RGBA", (piece["w"] * scale, piece["d"] * scale), (0, 0, 0, 0))
    paint = ImageDraw.Draw(img)
    for (x, z), top in piece["cols"].items():
        px = (x - piece["minx"]) * scale
        py = (z - piece["minz"]) * scale
        paint.rectangle([px, py, px + scale - 1, py + scale - 1],
                        fill=kit.shade(top, piece["low"], piece["high"]))
    return img


def snap(value, low):
    """The nearest pixel that sits on the map's grid, so a piece stays on the blocks."""
    return low + (value - low) // SCALE * SCALE


def main():
    pieces = kit.read_pieces()
    refs = [(piece, rebuild.turns(rebuild.reference(piece))) for piece in pieces]
    tiles = rebuild.read_tiles()
    print("%d tiles from %s" % (len(tiles), rebuild.PSD.name))

    found = []
    for index, name, img, (x0, y0, x1, y1), (bx, bz) in tiles:
        best = sorted(((rebuild.score(img, view), piece, turn) for piece, views in refs
                       for turn, view in enumerate(views)), key=lambda row: -row[0])[0]
        fit, piece, turn = best
        # his tile carries a one-pixel rim, so the piece's first block is one pixel in from its corner
        found.append(dict(tile=name, piece=piece, turn=turn, fit=fit,
                          x=x0 + 1 - bx, y=y0 + 1 - bz))
    print("lowest fit %.0f%%" % (min(row["fit"] for row in found) * 100))

    anchor_x = min(row["x"] for row in found)
    anchor_y = min(row["y"] for row in found)
    start_x, start_y = snap(anchor_x, LEFT), snap(anchor_y, TOP)

    layers = []
    for row in found:
        art = tight(row["piece"], SCALE)
        if row["turn"]:
            art = art.rotate(90 * row["turn"], expand=True)
        left = start_x + (row["x"] - anchor_x) * SCALE
        top = start_y + (row["y"] - anchor_y) * SCALE
        layers.append(dict(name=row["piece"]["name"], art=art, left=left, top=top))

    source = PSDImage.open(rebuild.PSD)
    background = source[0].topil().convert("RGB")
    size = background.size
    print("canvas %d by %d, background %s" % (size[0], size[1], background.size))

    doc = PSDImage.new("RGB", size, color=(250, 250, 248))
    doc.create_pixel_layer(background, name="shelf map", top=0, left=0)
    for row in layers:
        doc.create_pixel_layer(row["art"], name=row["name"], top=row["top"], left=row["left"])
    doc.save(OUT)
    print("wrote", OUT)

    merge = background.copy()
    for row in layers:
        merge.paste(row["art"], (row["left"], row["top"]), row["art"])
    merge.save(FLAT)
    print("wrote", FLAT)

    back = PSDImage.open(OUT)
    print("read back: canvas %s, %d layers" % (back.size, len(back)))
    bad = 0
    if len(back) != len(layers) + 1:
        print("layer count %d, wanted %d" % (len(back), len(layers) + 1))
        bad += 1
    if back[0].name != "shelf map":
        print("bottom layer is", back[0].name)
        bad += 1
    for row, layer in zip(layers, list(back)[1:]):
        want = (row["left"], row["top"], row["left"] + row["art"].size[0],
                row["top"] + row["art"].size[1])
        if tuple(layer.bbox) != want or layer.name != row["name"]:
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), want))
            bad += 1
    drawn = back.topil().convert("RGB")
    wrong = sum(1 for a, b in zip(drawn.getdata(), merge.getdata()) if a != b)
    print("merged picture: %d pixels differ of %d" % (wrong, size[0] * size[1]))
    if wrong:
        bad += 1
    print("check: %s" % ("ok" if not bad else "%d problems" % bad))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
