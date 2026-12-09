#!/usr/bin/env python3
"""Draws both hold mouths on their drawn slopes, so where each gate meets the fall can be seen before a walk.

    python tools/carn_hold_view.py

writes ``docs/images/carn-dum-holds.png``: Gath Wor on the left, Dan Gurch on the right, each at 6 pixels to the
block on the ground the drawing made, with the piece's box, its face, its gate and its yard, the way the slope falls
and the blocks to stand on. Nothing here is placed.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import arda_ground as arda  # noqa: E402

OUT = HERE.parent / "docs/images/carn-dum-holds.png"

WIDE, DEEP, FACE = 34, 30, 3
GATE_LEFT, GATE_RIGHT = 14, 19
SCALE = 6
MARGIN = 26
VIEW = 44                                   # blocks of ground drawn round the piece

# name, corner (west, north), turn, base course on the drawing, where the fall goes, blocks to stand on
HOLDS = [
    ("Gath Wor", (4480, -7560), "NONE", 186, "north",
     [(4496, 182, -7585), (4496, 175, -7602), (4460, 185, -7545)]),
    ("Dan Gurch", (4384, -6929), "CLOCKWISE_180", 164, "south",
     [(4400, 162, -6880), (4400, 158, -6865), (4360, 161, -6880)]),
]

LOW = (214, 208, 180)
HIGH = (128, 124, 92)


def turned(x, z, turn):
    if turn == "CLOCKWISE_180":
        return WIDE - 1 - x, DEEP - 1 - z
    if turn == "CLOCKWISE_90":
        return DEEP - 1 - z, x
    if turn == "COUNTERCLOCKWISE_90":
        return z, WIDE - 1 - x
    return x, z


def box_of(corner, turn, x0, x1, z0, z1):
    """A rectangle of the template, in the world, after the turn."""
    a = turned(x0, z0, turn)
    b = turned(x1, z1, turn)
    return (corner[0] + min(a[0], b[0]), corner[0] + max(a[0], b[0]),
            corner[1] + min(a[1], b[1]), corner[1] + max(a[1], b[1]))


def shade(h, lo, hi):
    span = max(1, hi - lo)
    t = min(1.0, max(0.0, (h - lo) / span))
    return tuple(int(LOW[i] + (HIGH[i] - LOW[i]) * t) for i in range(3))


def main():
    panels = []
    for name, corner, turn, base, fall, walks in HOLDS:
        body = (corner[0], corner[0] + WIDE - 1, corner[1], corner[1] + DEEP - 1)
        x0, x1 = body[0] - VIEW, body[1] + VIEW
        z0, z1 = body[2] - VIEW, body[3] + VIEW
        xs = np.arange(x0, x1 + 1)
        zs = np.arange(z0, z1 + 1)
        XX, ZZ = np.meshgrid(xs, zs)
        E = np.asarray(arda.heights(XX, ZZ))
        panels.append((name, corner, turn, base, fall, walks, body, E, x0, z0))

    cells_w, cells_h = panels[0][7].shape[1], panels[0][7].shape[0]
    w, h = cells_w * SCALE, cells_h * SCALE
    img = Image.new("RGB", (2 * w + 3 * MARGIN, h + 130), (248, 246, 240))
    d = ImageDraw.Draw(img)
    try:
        small = ImageFont.truetype("arial.ttf", 12)
        big = ImageFont.truetype("arial.ttf", 20)
    except OSError:
        small = big = ImageFont.load_default()

    for panel, (name, corner, turn, base, fall, walks, body, E, x0, z0) in enumerate(panels):
        left = MARGIN + panel * (w + MARGIN)
        lo, hi = int(E.min()), int(E.max())

        def px(x, z, left=left):
            return (left + (x - x0) * SCALE, 84 + (z - z0) * SCALE)

        for i in range(E.shape[0]):
            for j in range(E.shape[1]):
                a = px(x0 + j, z0 + i)
                d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1],
                            fill=shade(int(E[i, j]), lo, hi))
        # A line every two blocks of drop, heavier every six.
        for i in range(1, E.shape[0]):
            for j in range(E.shape[1]):
                if (E[i, j] // 2) == (E[i - 1, j] // 2):
                    continue
                a = px(x0 + j, z0 + i)
                heavy = (E[i, j] // 6) != (E[i - 1, j] // 6)
                d.line([a[0], a[1], a[0] + SCALE - 1, a[1]],
                       fill=(70, 66, 52) if heavy else (150, 144, 120), width=2 if heavy else 1)

        def box(b, fill=None, outline=(60, 60, 60), width=1):
            a = px(b[0], b[2])
            bb = px(b[1] + 1, b[3] + 1)
            d.rectangle([a[0], a[1], bb[0], bb[1]], fill=fill, outline=outline, width=width)

        yard = box_of(corner, turn, 0, WIDE - 1, FACE, DEEP - 1)
        face = box_of(corner, turn, 0, WIDE - 1, 0, FACE - 1)
        gate = box_of(corner, turn, GATE_LEFT, GATE_RIGHT, 0, FACE - 1)
        box(yard, fill=(238, 232, 210), outline=(120, 110, 96))
        for line in range(yard[0] + 2, yard[1], 3):
            a = px(line, yard[2] + 2)
            b = px(line, yard[3] - 2)
            d.line([a[0], a[1], b[0], b[1]], fill=(220, 212, 190))
        box(face, fill=(122, 100, 86), outline=(50, 26, 18), width=2)
        box(gate, fill=(232, 196, 80), outline=(70, 50, 8), width=2)

        # The fall: an arrow out of the gate, drawn to the edge of the view.
        gx = (gate[0] + gate[1]) / 2
        gz = gate[2] if fall == "north" else gate[3] + 1
        tip = gz - VIEW if fall == "north" else gz + VIEW
        a1 = px(gx, gz)
        a2 = px(gx, tip)
        d.line([a1[0], a1[1], a2[0], a2[1]], fill=(24, 84, 140), width=4)
        up = -1 if fall == "north" else 1
        d.polygon([(a2[0], a2[1]), (a2[0] - 8, a2[1] - 14 * up), (a2[0] + 8, a2[1] - 14 * up)],
                  fill=(24, 84, 140))
        d.text((a2[0] + 12, a2[1] - 6), "falls to %d" % (lo if fall == "north" else lo),
               font=small, fill=(24, 84, 140))

        for x, y, z in walks:
            a = px(x, z)
            d.ellipse([a[0] - 4, a[1] - 4, a[0] + 4, a[1] + 4], fill=(20, 20, 20))
            low = z < z0 + 3
            d.text((a[0] + 7, a[1] + (2 if low else -14)), "%d" % y, font=small, fill=(20, 20, 20))

        d.text((left, 12), "%s - the gate in its slope" % name, font=big, fill=(40, 34, 30))
        d.text((left, 42), "face %s | gate %d..%d by %d | base course %d | drawn ground %d to %d"
               % (fall, gate[0], gate[1], gate[2] if fall == "north" else gate[3], base, lo, hi),
               font=small, fill=(80, 74, 70))
        d.text((left, 58), "dark brown is the rock face, pale is the yard behind it, yellow is the six-wide gate, "
                           "dots are blocks to stand on", font=small, fill=(80, 74, 70))

        a = px(body[0], body[2] - 5)
        d.text((a[0], a[1]), "corner %d, %d" % (corner[0], corner[1]), font=small, fill=(30, 30, 30))

    d.text((MARGIN, h + 96), "Both holds at 6 px to the block on the drawn ground, %d blocks either way. The arrow "
                             "is down the fall each gate opens onto; a heavy line is six blocks of drop, a light one "
                             "two." % VIEW, font=small, fill=(90, 84, 80))
    d.text((MARGIN, h + 112), "Nothing is placed. Gath Wor's gate reads 187 and its base lands at 186; Dan Gurch's "
                              "gate reads 165 and its base lands at 164.", font=small, fill=(90, 84, 80))
    img.save(OUT)
    print("wrote %s (%d, %d)" % (OUT, img.size[0], img.size[1]))
    for name, corner, turn, base, fall, walks, body, E, x0, z0 in panels:
        print("%-10s box %d..%d by %d..%d  ground %d..%d" % (name, body[0], body[1], body[2], body[3],
                                                             E.min(), E.max()))


if __name__ == "__main__":
    main()
