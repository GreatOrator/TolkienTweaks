#!/usr/bin/env python3
"""Adds the mound wall plan to imlad Balchorth's true-size file, one layer for each piece.

    python tools/carn_mound_wall_psd.py

The plan is `tools/carn_mound_wall_circuit.py`'s `circuit()`: the ring with its solid back wall, its four
corners and eight wall-top stairs, and the terrace fronts on steps 2-5 with their four staggered 7-wide kit
stairs and the owner's step-1 entry stair. Each piece goes in as one see-through layer on
`docs/images/carn-dum-balchorth-true-size.psd`, on the file's own grid (three pixels a block, north up,
`carn_balchorth_shelf.LEFT, TOP`), on top of the owner's layers.

Every layer the owner has stays as it is - same name, same place, same pixels, same masks. The layers this
tool adds are named `w01 .. w43` (wall runs, the overlap wall marked `overlap`), `c01 .. c04` (corners),
`s01 .. s05` (the terrace kit stairs) and `t01 .. t08` (wall-top stairs), each with its template name and
its west and north block. A piece that already stands in the save is marked `(in save)`, from the scan of
15 December 2026. A second run of the tool takes its own layers out first, so the file comes out the same.

Wall runs use the terrace wall tile turned for the side strips; corners use the corner tile turned to their
place; terrace stairs use the stair tile; wall-top stairs are drawn as five warm steps one block wide and
five deep. The tool reads the file back and checks every layer's name and place, every one of the owner's
layers pixel for pixel, and the merged picture before it reports success.

It also writes `docs/images/carn-dum-balchorth-walls.png`: the merged picture flat, with a caption.
Nothing here is placed in a world.
"""
import os
import pathlib
import re
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_balchorth_shelf as shelf  # noqa: E402
import carn_mound_wall_circuit as plan  # noqa: E402

PSD = ROOT / "docs/images/carn-dum-balchorth-true-size.psd"
FLAT = ROOT / "docs/images/carn-dum-balchorth-walls.png"
TILES = ROOT / "docs/images/carn-dum-tiles"
SCALE, X0, Z0, LEFT, TOP = shelf.SCALE, shelf.X0, shelf.Z0, shelf.LEFT, shelf.TOP

OURS = re.compile(r"^[wcst]\d\d (carn_terrace_wall|carn_terrace_corner|carn_terrace_stair|wall_top_stair) ")

# The plan pieces that already stand in the save, from the scan of Chapter 2 on 15 December 2026:
# the owner's two north-row walls, his NE corner, four east-strip walls (the step-2 pair 1 low, base 143),
# the first east wall-top stair and the 7-wide step-1 entry stair.
IN_SAVE = {
    ("wall", 4182, 4199, -7622, -7620, 138, 146),
    ("wall", 4207, 4224, -7622, -7620, 138, 146),
    ("corner", 4219, 4227, -7622, -7614, 138, 146),
    ("wall", 4225, 4227, -7622, -7605, 138, 146),
    ("wall", 4225, 4227, -7610, -7593, 138, 146),
    ("wall", 4225, 4227, -7592, -7575, 144, 152),
    ("wall", 4225, 4227, -7583, -7566, 144, 152),
    ("wstair", 4226, 4226, -7597, -7593, 146, 150),
    ("entry", 4200, 4206, -7628, -7620, 137, 146),
}

# Wall-top stair: five steps climbing south, low light to high dark.
STEPS = [(252, 222, 182), (246, 196, 136), (238, 166, 86), (226, 134, 48), (208, 104, 24)]
STEP_EDGE = (96, 46, 10)


def tile(name):
    return Image.open(TILES / (name + ".png")).convert("RGBA")


def px(x, z):
    return LEFT + (x - X0) * SCALE, TOP + (z - Z0) * SCALE


def wall_art(vertical):
    art = tile("carn_terrace_wall")
    return art.transpose(Image.ROTATE_90) if vertical else art


def corner_art(x0, z0):
    """The corner tile's arms run north and west; turn it so its arms run along the ring at this corner."""
    art = tile("carn_terrace_corner")
    west, north = x0 < 4200, z0 < -7540
    if west and north:
        return art                                       # arms north and west
    if not west and north:
        return art.transpose(Image.ROTATE_270)           # arms north and east
    if not west and not north:
        return art.transpose(Image.ROTATE_180)           # arms south and east
    return art.transpose(Image.ROTATE_90)                # arms south and west


def wstair_art():
    img = Image.new("RGBA", (SCALE, 5 * SCALE), (0, 0, 0, 0))
    paint = ImageDraw.Draw(img)
    for i, colour in enumerate(STEPS):
        y = i * SCALE
        paint.rectangle([0, y, SCALE - 1, y + SCALE - 1], fill=colour + (255,))
        paint.line([0, y, SCALE - 1, y], fill=STEP_EDGE + (255,))
    paint.line([0, 0, 0, 5 * SCALE - 1], fill=STEP_EDGE + (255,))
    paint.line([SCALE - 1, 0, SCALE - 1, 5 * SCALE - 1], fill=STEP_EDGE + (255,))
    paint.line([0, 5 * SCALE - 1, SCALE - 1, 5 * SCALE - 1], fill=STEP_EDGE + (255,))
    return img


def plan_layers():
    """One layer for each piece of the plan: name, picture, left, top, piece."""
    out = []
    counts = {"w": 0, "c": 0, "s": 0, "t": 0}
    for piece in plan.circuit():
        kind, x0, x1, z0, z1, y0, y1, _ = piece
        existing = (kind, x0, x1, z0, z1, y0, y1) in IN_SAVE
        if kind in ("wall", "owall"):
            counts["w"] += 1
            art = wall_art(x1 - x0 == 2)
            label = "carn_terrace_wall" + (" overlap" if kind == "owall" else "")
            name = "w%02d %s %d,%d" % (counts["w"], label, x0, z0)
        elif kind == "corner":
            counts["c"] += 1
            art = corner_art(x0, z0)
            name = "c%02d carn_terrace_corner %d,%d" % (counts["c"], x0, z0)
        elif kind in ("tstair", "entry"):
            counts["s"] += 1
            art = tile("carn_terrace_stair")
            name = "s%02d carn_terrace_stair %d,%d" % (counts["s"], x0, z0)
        elif kind == "wstair":
            counts["t"] += 1
            art = wstair_art()
            name = "t%02d wall_top_stair %d,%d" % (counts["t"], x0, z0)
        else:
            raise SystemExit("unknown piece kind %s" % kind)
        if existing:
            name += " (in save)"
        want = ((x1 - x0 + 1) * SCALE, (z1 - z0 + 1) * SCALE)
        if art.size != want:
            raise SystemExit("%s: art %s, wanted %s" % (name, art.size, want))
        left, top = px(x0, z0)
        if left < 0 or top < 0 or left + art.width > shelf_wide() or top + art.height > shelf_deep():
            raise SystemExit("%s: off the canvas at %d, %d" % (name, left, top))
        out.append((name, art, left, top, piece))
    return out


def shelf_wide():
    return LEFT + (shelf.X1 - X0 + 1) * SCALE + shelf.RIGHT


def shelf_deep():
    return TOP + (shelf.Z1 - Z0 + 1) * SCALE + shelf.BOTTOM


def font(size):
    try:
        return ImageFont.truetype("C:/Windows/Fonts/consola.ttf", size)
    except OSError:
        return ImageFont.load_default()


def snapshot(layer):
    """What must stay the same for one of the owner's layers: name, box, picture, mask."""
    art = layer.composite()
    mask = layer.mask
    return (layer.name, tuple(layer.bbox),
            None if art is None else (art.size, art.tobytes()),
            None if mask is None else (mask.bbox, mask.topil().tobytes()))


def main():
    layers = plan_layers()
    added_names = [row[0] for row in layers]
    existing = [row for row in layers if row[0].endswith("(in save)")]
    walls = sum(1 for row in layers if row[0].startswith("w"))
    corners = sum(1 for row in layers if row[0].startswith("c"))
    tstairs = sum(1 for row in layers if row[0].startswith("s"))
    wstairs = sum(1 for row in layers if row[0].startswith("t"))
    print("plan: %d pieces - %d walls (%d overlap), %d corners, %d terrace stairs (1 entry), %d wall-top stairs"
          % (len(layers), walls, sum(1 for row in layers if " overlap " in row[0]), corners, tstairs, wstairs))
    print("in the save already: %d; planned: %d" % (len(existing), len(layers) - len(existing)))

    doc = PSDImage.open(PSD)
    old = list(doc)
    ours = [layer for layer in old if OURS.match(layer.name)]
    for layer in ours:
        doc.remove(layer)
    his = [layer for layer in list(doc) if not OURS.match(layer.name)]
    print("file: %d layers (%d the owner's, %d from an earlier run of this tool)"
          % (len(old), len(his), len(ours)))
    before_layers = [snapshot(layer) for layer in his]
    before = doc.composite().convert("RGBA")
    size = doc.size
    if size != (shelf_wide(), shelf_deep()):
        print("canvas %s, the shelf sheet is %s" % (size, (shelf_wide(), shelf_deep())))
        return 1

    expected = before.copy()
    for name, art, left, top, _ in layers:
        doc.create_pixel_layer(art, name=name, top=top, left=left)
        expected.alpha_composite(art, (left, top))

    temp = PSD.with_name(PSD.name + ".writing.psd")
    doc.save(temp)
    try:
        back = PSDImage.open(temp)
    except Exception:
        temp.unlink(missing_ok=True)
        raise
    bad = 0
    if back.size != size:
        print("read back: canvas %s, wanted %s" % (back.size, size))
        bad += 1
    if len(back) != len(his) + len(layers):
        print("read back: %d layers, wanted %d" % (len(back), len(his) + len(layers)))
        bad += 1
    rows = list(back)
    for i, (layer, want) in enumerate(zip(rows[:len(his)], before_layers)):
        got = snapshot(layer)
        if got != want:
            print("owner layer %d changed: %s" % (i, layer.name))
            bad += 1
    for row, layer in zip(layers, rows[len(his):]):
        name, art, left, top, _ = row
        want = (left, top, left + art.width, top + art.height)
        if layer.name != name or tuple(layer.bbox) != want:
            print("added layer %s at %s, wanted %s at %s" % (layer.name, tuple(layer.bbox), want, name))
            bad += 1
    drawn = back.composite().convert("RGBA")
    diff = ImageChops.difference(drawn, expected)
    box = diff.getbbox()
    print("read back: canvas %s, %d layers (%d the owner's, %d added), %d of the owner's layers pixel for pixel"
          % (back.size, len(back), len(his), len(layers), len(his) - sum(
              1 for layer, want in zip(rows[:len(his)], before_layers) if snapshot(layer) != want)))
    print("merged picture: %s" % ("the same" if box is None else "differs at %s" % (box,)))
    if box is not None:
        bad += 1
    if bad:
        temp.unlink(missing_ok=True)
        print("refused: %d problems, the file was not touched" % bad)
        return 1
    os.replace(temp, PSD)
    print("wrote", PSD.relative_to(ROOT))

    flat = expected.convert("RGB")
    paint = ImageDraw.Draw(flat)
    small, tiny = font(13), font(11)
    lines = [
        "imlad Balchorth, 15 December 2026: the wall plan on the owner's true-size shelf file, 3 pixels a block, north up.",
        "Added on top of the owner's %d layers, each kept in place: %d pieces on the mound - %d wall runs, %d ring corners,"
        % (len(his), len(layers), walls, corners),
        "%d terrace kit stairs and %d wall-top stairs. The back wall (L 168) is solid; one wall run overlaps its neighbours"
        % (tstairs, wstairs),
        "to close the 7-wide gap. Ring walls base L-6, chain top L+2; terrace stairs base L-7, landing L, chain top L+2.",
        "%d pieces already stand in the save and are marked (in save) in the layer names: 2 north walls, the NE corner,"
        % len(existing),
        "4 east strip walls (the step-2 pair stands 1 low, base 143), the first east wall-top stair and the step-1 entry stair.",
        "Each piece is one layer named with its template and west,north block: wall 18 by 3, corner 9 by 9, terrace stair",
        "7 by 9, wall-top stair 1 by 5 (five warm steps). The plan is tools/carn_mound_wall_circuit.py. Nothing is placed in a world.",
    ]
    y = TOP + (shelf.Z1 - Z0 + 1) * SCALE + 14
    for i, line in enumerate(lines):
        paint.text((LEFT, y + i * 19), line, font=small if i == 0 else tiny, fill=(40, 40, 40))
    flat.save(FLAT)
    print("wrote", FLAT.relative_to(ROOT))

    for row in layers:
        print("  %-46s %s" % (row[0], "in save" if row[0].endswith("(in save)") else "planned"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
