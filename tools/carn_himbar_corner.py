#!/usr/bin/env python3
"""Draws Himbar's north-east corner twice - with the corner bastion and without it - so the choice is a look.

    python tools/carn_himbar_corner.py

writes ``docs/images/carn-dum-himbar-corner.png``. Nothing is placed. The bastion is the kit's corner piece, 18 by
18 by 15, 1,024 blocks; without it the two runs meet in a 6 by 6 square and the corner is as thick as the wall.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import arda_ground as arda  # noqa: E402
import carn_himbar_plan as plan  # noqa: E402  (its colour ramp, so the two sheets agree)

OUT = HERE.parent / "docs/images/carn-dum-himbar-corner.png"

X0, X1 = 4565, 4616
Z0, Z1 = -8022, -7971
SCALE = 10

NORTH = (4446, 4594, -8002, -7997)     # the north wall's run line, 6 deep
EAST = (4589, 4594, -8002, -7894)      # the east wall's run line
JOINT = (4589, 4594, -8002, -7997)     # where the two meet with no bastion
BASTION = (4577, 4594, -8002, -7985)   # the kit's 18 by 18 corner piece, as (west, east, north, south)
VIEW = (4610, -7972)                   # outside the corner, looking in


def ground():
    xs = np.arange(X0, X1 + 1)
    zs = np.arange(Z0, Z1 + 1)
    XX, ZZ = np.meshgrid(xs, zs)
    E = np.asarray(arda.heights(XX, ZZ))
    out = np.empty(E.shape, dtype=int)
    for i in range(E.shape[0]):
        for j in range(E.shape[1]):
            out[i, j] = plan.crag(int(xs[j]), int(zs[i]), int(E[i, j]))
    return out


def main():
    E = ground()
    scale = SCALE
    w = (X1 - X0 + 1) * scale
    h = (Z1 - Z0 + 1) * scale
    img = Image.new("RGB", (2 * w + 90, h + 120), (248, 246, 240))
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("arial.ttf", 15)
        small = ImageFont.truetype("arial.ttf", 12)
        big = ImageFont.truetype("arial.ttf", 19)
    except OSError:
        font = small = big = ImageFont.load_default()

    for panel, with_bastion in ((0, False), (1, True)):
        left = 30 + panel * (w + 30)

        def px(x, z, left=left):
            return (left + (x - X0) * scale, 70 + (z - Z0) * scale)

        for i in range(E.shape[0]):
            for j in range(E.shape[1]):
                a = px(X0 + j, Z0 + i)
                d.rectangle([a[0], a[1], a[0] + scale - 1, a[1] + scale - 1], fill=plan.band(int(E[i, j])))
        for i in range(1, E.shape[0]):
            for j in range(E.shape[1]):
                if (E[i, j] // 2) != (E[i - 1, j] // 2):
                    a = px(X0 + j, Z0 + i)
                    d.line([a[0], a[1], a[0] + scale - 1, a[1]], fill=(88, 84, 74))

        def box(b, fill=None, outline=(60, 60, 60), width=1):
            # Clipped to the panel: the east wall runs on past the bottom of the view.
            box_ = (max(b[0], X0), min(b[1], X1), max(b[2], Z0), min(b[3], Z1))
            if box_[0] > box_[1] or box_[2] > box_[3]:
                return
            a = px(box_[0], box_[2])
            bb = px(box_[1] + 1, box_[3] + 1)
            d.rectangle([a[0], a[1], bb[0], bb[1]], fill=fill, outline=outline, width=width)

        box(NORTH, fill=(150, 130, 112), outline=(60, 30, 20), width=2)
        box(EAST, fill=(150, 130, 112), outline=(60, 30, 20), width=2)
        if with_bastion:
            box(BASTION, fill=(133, 112, 96), outline=(45, 22, 14), width=3)
            a = px(BASTION[0], BASTION[2])
            bb = px(BASTION[1] + 1, BASTION[3] + 1)
            d.text((a[0] + 6, a[1] + 6), "18 by 18", font=small, fill=(245, 240, 220))
        else:
            box(JOINT, fill=(196, 170, 90), outline=(90, 60, 10), width=2)

        a = px(VIEW[0], VIEW[1])
        d.ellipse([a[0] - 5, a[1] - 5, a[0] + 5, a[1] + 5], fill=(20, 20, 20))
        d.text((a[0] - 22, a[1] + 8), "you", font=small, fill=(20, 20, 20))

        title = "With the corner bastion" if with_bastion else "Without it: the two runs meet"
        d.text((left, 16), title, font=big, fill=(40, 34, 30))
        note = ("18 by 18 by 15, 1,024 blocks. It juts 12 into the yard\non both sides and swallows the last run of each."
                if with_bastion else
                "A 6 by 6 square, 36 cells, the same 15 high. The corner\nis exactly as thick as the wall.")
        d.text((left, 40), note, font=small, fill=(80, 74, 70))

    d.text((30, h + 78), "Himbar's north-east corner, 10 px to the block, ground x 4,565..4,616 by z -8,022..-7,971. "
                         "Nothing is placed.", font=small, fill=(90, 84, 80))
    d.text((30, h + 94), "Both panels are the same drawn ground; the ground shades and contours are the plan "
                         "sheet's. Four bastions are 4,096 blocks and 4 spots.", font=small, fill=(90, 84, 80))
    img.save(OUT)

    xs = np.arange(BASTION[0], BASTION[1] + 1, 2)
    zs = np.arange(BASTION[2], BASTION[3] + 1, 2)
    XX, ZZ = np.meshgrid(xs, zs)
    top = int(np.asarray(arda.heights(XX, ZZ)).max())
    print("wrote %s" % OUT)
    print("bastion footprints: 4,577,-8,002 | 4,446,-8,002 | 4,446,-7,905 | 4,577,-7,905")
    print("ground under the north-east bastion: max %d" % top)


if __name__ == "__main__":
    main()
