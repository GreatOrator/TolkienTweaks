#!/usr/bin/env python3
"""Draws Aughaire on its drawn ground: the green, the seven pieces and the ground across them.

    python tools/carn_aughaire_view.py

writes ``docs/images/carn-dum-aughaire.png``. The pieces and the green come out of ``carn_aughaire.py``, which writes
the plot list `Sites.PLOTS` takes, so the sheet cannot drift from the village that is laid. The ground is
`arda_ground`'s. Nothing here is placed.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import arda_ground as arda  # noqa: E402
from carn_aughaire import GREEN, LAYOUT, PIECES, YARD  # noqa: E402

OUT = HERE.parent / "docs/images/carn-dum-aughaire.png"

X0, X1 = 3586, 3732
Z0, Z1 = -6950, -6860
SCALE = 6
MARGIN = 26
HEAD = 92
PROF = 190

WALKS = [(3650, -6901), (3700, -6890), (3620, -6915), (3655, -6855)]
ENTRY = (3732, -6886)


def main():
    xs = np.arange(X0, X1 + 1)
    zs = np.arange(Z0, Z1 + 1)
    XX, ZZ = np.meshgrid(xs, zs)
    E = np.asarray(arda.heights(XX, ZZ))
    lo, hi = int(E.min()), int(E.max())

    pieces = []
    for name, x, z in LAYOUT:
        struct, wide, deep, blocks = PIECES[name]
        body = (x, z, x + wide - 1, z + deep - 1)
        box = (x - YARD, z - YARD, body[2] + YARD, body[3] + YARD)
        pieces.append((name, body, box, wide, deep, blocks))

    w = (X1 - X0 + 1) * SCALE
    h = (Z1 - Z0 + 1) * SCALE
    img = Image.new("RGB", (w + 2 * MARGIN, HEAD + h + PROF + 60), (248, 246, 240))
    d = ImageDraw.Draw(img)
    try:
        small = ImageFont.truetype("arial.ttf", 12)
        mid = ImageFont.truetype("arial.ttf", 14)
        big = ImageFont.truetype("arial.ttf", 20)
    except OSError:
        small = mid = big = ImageFont.load_default()

    def px(x, z):
        return (MARGIN + (x - X0) * SCALE, HEAD + (z - Z0) * SCALE)

    # The ground. Two courses apart at most, so the shade is a step and not a ramp.
    for i in range(E.shape[0]):
        for j in range(E.shape[1]):
            a = px(X0 + j, Z0 + i)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1],
                        fill=(190, 198, 168) if E[i, j] >= 85 else (208, 210, 184))
    for i in range(1, E.shape[0]):
        for j in range(E.shape[1]):
            if E[i, j] != E[i - 1, j]:
                a = px(X0 + j, Z0 + i)
                d.line([a[0], a[1], a[0] + SCALE - 1, a[1]], fill=(96, 104, 76))

    def rect(b, fill=None, outline=(60, 60, 60), width=1):
        a = px(b[0], b[1])
        bb = px(b[2] + 1, b[3] + 1)
        d.rectangle([a[0], a[1], bb[0], bb[1]], fill=fill, outline=outline, width=width)

    rect((GREEN[0], GREEN[1], GREEN[2], GREEN[3]), fill=(222, 226, 190), outline=(96, 104, 76), width=2)
    a = px(ENTRY[0], ENTRY[1])
    b = px(3684, -6886)
    d.line([a[0], a[1], b[0], b[1]], fill=(150, 118, 70), width=4)
    for i, (name, body, box, wide, deep, blocks) in enumerate(pieces):
        rect(box, fill=(226, 216, 192), outline=(120, 110, 96))
        rect(body, fill=(176, 146, 118), outline=(60, 30, 20), width=2)
        a = px(body[0] + 1, body[3])
        d.text((a[0], a[1] - 13), "%s %d" % (name, blocks), font=small, fill=(30, 26, 20))

    for x, z in WALKS:
        a = px(x, z)
        d.ellipse([a[0] - 4, a[1] - 4, a[0] + 4, a[1] + 4], fill=(20, 20, 20))

    lbl = "the way in, from the east"
    d.rectangle([b[0] - 118, b[1] - 30, b[0] - 4, b[1] - 14], fill=(248, 246, 240))
    d.text((b[0] - 116, b[1] - 28), lbl, font=small, fill=(110, 84, 46))

    gx = (GREEN[0] + GREEN[2]) // 2
    gz = (GREEN[1] + GREEN[3]) // 2
    a = px(gx, gz)
    d.text((a[0] - 26, a[1] - 6), "the green", font=small, fill=(70, 76, 52))

    d.text((MARGIN, 12), "Aughaire - one green, seven plots, no pad", font=big, fill=(40, 34, 30))
    vx = [p[2][0] for p in pieces] + [p[2][2] for p in pieces]
    vz = [p[2][1] for p in pieces] + [p[2][3] for p in pieces]
    V = np.asarray(arda.heights(np.arange(min(vx), max(vx) + 1)[:, None],
                                np.arange(min(vz), max(vz) + 1)[None, :]))
    d.text((MARGIN, 42), "the village's own square reads %d to %d over %d blocks | 7 plots, %d blocks | the pale band is "
                         "the green, x %d..%d by z %d..%d"
           % (int(V.min()), int(V.max()), max(vx) - min(vx) + 1, sum(p[5] for p in pieces),
              GREEN[0], GREEN[2], GREEN[1], GREEN[3]),
           font=small, fill=(80, 74, 70))
    d.text((MARGIN, 58), "brown is a piece's own rectangle, tan its plot with the 2-block yard; dots are the blocks to "
                         "stand on", font=small, fill=(80, 74, 70))

    # A cut west to east through the green, at one pixel to the block each way.
    top = HEAD + h + 30
    floor = top + PROF - 34
    d.text((MARGIN, top - 18), "West to east through the green at z %d: one course of step up from the west field"
           % gz, font=mid, fill=(40, 34, 30))
    prof = np.asarray(arda.heights(np.arange(X0, X1 + 1), np.full(X1 - X0 + 1, gz)))
    ylo, yhi = int(prof.min()) - 1, int(prof.max()) + 2
    for y in range(ylo, yhi + 1):
        yy = floor - (y - ylo) * ((PROF - 50) / max(1, (yhi - ylo)))
        d.line([MARGIN, yy, MARGIN + w, yy], fill=(226, 222, 206))
        d.text((MARGIN - 22, yy - 6), str(y), font=small, fill=(120, 116, 104))
    pts = []
    for k, x in enumerate(range(X0, X1 + 1)):
        yy = floor - (int(prof[k]) - ylo) * ((PROF - 50) / max(1, (yhi - ylo)))
        pts.append((MARGIN + k * SCALE, yy))
    d.line(pts, fill=(70, 96, 60), width=3)
    for x, z in WALKS:
        yy = floor - (int(prof[x - X0]) - ylo) * ((PROF - 50) / max(1, (yhi - ylo)))
        a = (MARGIN + (x - X0) * SCALE, yy)
        d.ellipse([a[0] - 4, a[1] - 4, a[0] + 4, a[1] + 4], fill=(20, 20, 20))
    d.text((MARGIN, floor + 8), "the whole cut reads %d, and %d only where it leaves the village"
           % (int(prof.max()), int(prof.min())), font=small, fill=(90, 84, 80))

    img.save(OUT)
    print("wrote %s (%d, %d)" % (OUT, img.size[0], img.size[1]))
    print("ground %d..%d  plots %d  blocks %d" % (lo, hi, len(pieces), sum(p[5] for p in pieces)))
    for x, z in WALKS:
        print("walk %d, %d -> ground %d" % (x, z, int(np.asarray(arda.heights(np.array([x]), np.array([z]))).ravel()[0])))


if __name__ == "__main__":
    main()
