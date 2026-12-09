#!/usr/bin/env python3
"""Draws Urugarth on its drawn ground: the front, the yard, the curtain and a cut through the crag.

    python tools/carn_urugarth_view.py

writes ``docs/images/carn-dum-urugarth.png``. Every box is read out of the tables rather than typed here: the pins
come from ``Pins.SOURCE`` and the wall spots from ``Pins.EXTRA`` in ``Pins.java``, the template names from
``Sites.java``, and each piece's footprint out of its own ``.nbt``. The ground is `arda_ground`'s with Carn Dum's
crag laid over it, the way ``carn_himbar_plan.py`` lays it. Nothing here is placed.
"""
import pathlib
import re
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import arda_ground as arda  # noqa: E402
from carn_himbar_plan import crag  # noqa: E402
from carn_wall_kit_view import read  # noqa: E402

ROOT = HERE.parent
OUT = ROOT / "docs/images/carn-dum-urugarth.png"
PINS = ROOT / "src/main/java/com/greatorator/tolkienmobs/faction/Pins.java"
SITES = ROOT / "src/main/java/com/greatorator/tolkienmobs/faction/Sites.java"

X0, X1 = 4090, 4300
Z0, Z1 = -8030, -7715
SCALE = 3
MARGIN = 26
HEAD = 100

CUT_Z = -7820
CUT = (4090, 4340)
Y0, Y1 = 82, 132
CUT_X = 2.4
CUT_Y = 6.4

WALKS = [(4156, -7868), (4104, -7900), (4200, -7718), (4292, -7820)]


def tables():
    sites = dict(re.findall(r'public static final String (\w+) = "(tolkienmobs:carndum/[a-z_0-9]+)";',
                            SITES.read_text(encoding="utf-8")))
    text = PINS.read_text(encoding="utf-8")
    front = []
    for key, x, y, z in re.findall(r"Map\.entry\(Sites\.(\w+), new BlockPos\(([-\d]+), ([-\d]+), ([-\d]+)\)\)", text):
        if key.startswith("URUGARTH_") and key in sites:
            front.append((sites[key], int(x), int(y), int(z)))
    extra = []
    start = text.index("private static final Map<String, List<Spot>> EXTRA")
    body = text[start:]
    for chunk in body.split('"tolkienmobs:carndum/')[1:]:
        name, rest = chunk.split('"', 1)
        rest = rest.split("List.of(", 1)[1]
        for x, y, z, turn in re.findall(r"new Spot\(new BlockPos\(([-\d]+), ([-\d]+), ([-\d]+)\), Rotation\.(\w+)\)", rest):
            x, y, z = int(x), int(y), int(z)
            if X0 <= x <= X1 and Z0 <= z <= Z1:
                extra.append(("tolkienmobs:carndum/" + name, x, y, z, turn))
    return front, extra


def footprint(name, turn):
    _, (w, h, d) = read(name.split("/")[-1])
    if turn in ("CLOCKWISE_90", "COUNTERCLOCKWISE_90"):
        w, d = d, w
    return w, d


def main():
    front, extra = tables()
    pieces = []
    for name, x, y, z in front:
        w, d = footprint(name, "NONE")
        pieces.append((name, x, y, z, w, d, name.split("/")[-1]))
    spots = []
    for name, x, y, z, turn in extra:
        w, d = footprint(name, turn)
        spots.append((name, x, y, z, w, d, turn))

    xs = np.arange(X0, X1 + 1)
    zs = np.arange(Z0, Z1 + 1)
    XX, ZZ = np.meshgrid(xs, zs)
    H = np.asarray(arda.heights(XX, ZZ))
    E = np.array([[crag(int(x), int(z), int(h)) for x, h in zip(row_x, row_h)]
                  for row_x, row_h in zip(XX, H)])

    w = (X1 - X0 + 1) * SCALE
    h = (Z1 - Z0 + 1) * SCALE
    cw = int((CUT[1] - CUT[0] + 1) * CUT_X)
    ch = int((Y1 - Y0 + 1) * CUT_Y)
    img = Image.new("RGB", (max(w, cw) + 2 * MARGIN, HEAD + h + ch + 110), (248, 246, 240))
    d = ImageDraw.Draw(img)
    try:
        small = ImageFont.truetype("arial.ttf", 12)
        mid = ImageFont.truetype("arial.ttf", 14)
        big = ImageFont.truetype("arial.ttf", 20)
    except OSError:
        small = mid = big = ImageFont.load_default()

    lo, hi = int(E.min()), int(E.max())

    def px(x, z):
        return (MARGIN + (x - X0) * SCALE, HEAD + (z - Z0) * SCALE)

    def shade(v):
        t = min(1.0, max(0.0, (v - lo) / max(1, hi - lo)))
        a = (214, 210, 180)
        b = (120, 118, 88)
        return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

    for i in range(E.shape[0]):
        for j in range(E.shape[1]):
            a = px(X0 + j, Z0 + i)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=shade(int(E[i, j])))
    for i in range(1, E.shape[0]):
        for j in range(E.shape[1]):
            if E[i, j] // 3 == E[i - 1, j] // 3:
                continue
            a = px(X0 + j, Z0 + i)
            heavy = E[i, j] // 15 != E[i - 1, j] // 15
            d.line([a[0], a[1], a[0] + SCALE - 1, a[1]],
                   fill=(70, 66, 52) if heavy else (150, 144, 120), width=2 if heavy else 1)

    def rect(x, z, wd, dp, fill, outline, width=1):
        a = px(x, z)
        b = px(x + wd - 1, z + dp - 1)
        d.rectangle([a[0], a[1], b[0] + SCALE - 1, b[1] + SCALE - 1], fill=fill, outline=outline, width=width)

    for name, x, y, z, wd, dp, turn in spots:
        stone = "corner" in name
        rect(x, z, wd, dp, (168, 162, 146) if stone else (186, 180, 164), (54, 50, 42), 1)
    for name, x, y, z, wd, dp, label in pieces:
        if "palisade" in name:
            rect(x, z, wd, dp, (146, 110, 70), (60, 40, 20), 2)
        elif "barracks" in name or "storehouse" in name:
            rect(x, z, wd, dp, (226, 214, 190), (90, 80, 66), 2)
        else:
            rect(x, z, wd, dp, (150, 132, 116), (46, 26, 18), 2)

    # The six-wide passage through the gatehouse.
    gate = [p for p in pieces if p[6] == "carn_dum_wall_gate"][0]
    rect(gate[1] + 25, gate[3], 6, gate[5], (232, 196, 80), (70, 50, 8), 2)

    for x, z in WALKS:
        a = px(x, z)
        d.ellipse([a[0] - 4, a[1] - 4, a[0] + 4, a[1] + 4], fill=(20, 20, 20))

    def tag(x, z, text, colour=(30, 26, 20), back=True):
        a = px(x, z)
        if back:
            wide = d.textlength(text, font=small)
            d.rectangle([a[0] - 2, a[1] - 1, a[0] + wide + 2, a[1] + 14], fill=(248, 246, 240))
        d.text((a[0], a[1]), text, font=small, fill=colour)

    tag(4100, -7837, "bastion 18")
    tag(4140, -7847, "run 18")
    tag(4160, -7837, "gatehouse 56, passage 6")
    tag(4214, -7837, "tower")
    tag(4228, -7847, "palisade run, gate, corner", (60, 40, 20))
    tag(4130, -7779, "barracks 41 by 32")
    tag(4185, -7788, "stores 16 by 16")
    tag(4112, -7990, "west return, 21 runs", (40, 40, 40))
    tag(4230, -7990, "east return, 21 runs", (40, 40, 40))
    tag(4132, -7742, "south line, 10 runs and 2 corners", (40, 40, 40))

    d.text((MARGIN, 12), "Urugarth - the front, the yard and the curtain on the knoll", font=big, fill=(40, 34, 30))
    d.text((MARGIN, 42), "front row at z %d, curtain box x %d..%d by z %d..%d | 52 runs, 2 corners | drawn ground %d to %d"
           % (-7820, min(s[1] for s in spots), max(s[1] + s[4] - 1 for s in spots),
              min(s[3] for s in spots), max(s[3] + s[5] - 1 for s in spots), lo, hi),
           font=small, fill=(80, 74, 70))
    d.text((MARGIN, 58), "grey is stone, brown the palisade, tan the barracks and stores, yellow the passage; dots are "
                         "blocks to stand on", font=small, fill=(80, 74, 70))
    d.text((MARGIN, 74), "the curtain's north end is 181 blocks north of the front row: that is the wall as the table "
                         "lays it", font=small, fill=(150, 60, 40))

    # A cut west to east through the front and on into the crag.
    top = HEAD + h + 34
    floor = top + ch - 40
    d.text((MARGIN, top - 22), "West to east at z %d: the knoll the fort stands on, and the crag behind it"
           % CUT_Z, font=mid, fill=(40, 34, 30))
    cx = np.arange(CUT[0], CUT[1] + 1)
    prof = np.array([crag(int(x), CUT_Z, int(h)) for x, h in zip(cx, np.asarray(arda.heights(cx, np.full(cx.size, CUT_Z))))])

    def cy(v):
        return floor - (v - Y0) * CUT_Y

    for v in range(Y0, Y1 + 1, 5):
        d.line([MARGIN, cy(v), MARGIN + cw, cy(v)], fill=(228, 224, 208))
        d.text((MARGIN + cw + 4, cy(v) - 6), str(v), font=small, fill=(120, 116, 104))
    pts = [(MARGIN + k * CUT_X, cy(int(prof[k]))) for k in range(len(cx))]
    for k in range(len(cx) - 1):
        d.line([pts[k][0], pts[k][1], pts[k + 1][0], pts[k + 1][1]], fill=(96, 86, 64), width=2)
    for name, x, y, z, wd, dp, label in pieces:
        if x <= CUT[1] and x + wd >= CUT[0]:
            a = MARGIN + (x - CUT[0]) * CUT_X
            b = MARGIN + (x + wd - CUT[0]) * CUT_X
            d.rectangle([a, cy(y) - 1, b, cy(y) + 1], fill=(120, 40, 30))
    for x, z in WALKS:
        a = MARGIN + (x - CUT[0]) * CUT_X
        d.ellipse([a - 3, cy(int(prof[x - CUT[0]])) - 8, a + 3, cy(int(prof[x - CUT[0]])) - 2], fill=(20, 20, 20))
    d.text((MARGIN, floor + 10), "the cut reads %d under the fort and %d into the crag; the red line is each front "
                                 "piece's base course" % (int(min(prof)), int(max(prof))), font=small,
           fill=(90, 84, 80))

    img.save(OUT)
    print("wrote %s (%d, %d)" % (OUT, img.size[0], img.size[1]))
    print("front %d pieces, curtain %d spots" % (len(pieces), len(spots)))
    print("front row z -7820; curtain x %d..%d by z %d..%d"
          % (min(s[1] for s in spots), max(s[1] + s[4] - 1 for s in spots),
             min(s[3] for s in spots), max(s[3] + s[5] - 1 for s in spots)))
    for x, z in WALKS:
        print("walk %d, %d -> ground %d" % (x, z, int(np.asarray(arda.heights(np.array([x]), np.array([z]))).ravel()[0])))


if __name__ == "__main__":
    main()
