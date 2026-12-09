#!/usr/bin/env python3
"""Draws Himbar's plan on the drawn ground, with Carn Dum's crag laid over it.

    python tools/carn_himbar_plan.py

writes ``docs/images/carn-dum-himbar.png``: the ground the town would stand on, its wall line and gate, four
house bands with their plots, the hall and the well. Nothing here is placed - the sheet is what a look is
taken from, the way the pads sheets are.

The heights are `arda_ground`'s with `ArdaMap.carnDumCrag`'s numbers laid over them, because the crag is
terrain and the drawing does not know it: the pin column 4,470, -7,980 reads 89 either way, and the talus
stops about 40 blocks west of it.
"""
import math
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import arda_ground as arda  # noqa: E402

OUT = HERE.parent / "docs/images/carn-dum-himbar.png"

CARN_X, CARN_Z = 4264, -8000
CARN_WIDE, CARN_BASE, CARN_SLOT, CARN_SLOT_DEEP = 145, 105, 50, 110
CARN_FIN, CARN_CREST = 30, 1.0
FW, FE, FALL, REACH, NOSE = 240, 248, 1.7, 120, 150
front = CARN_Z - 1
back = front - CARN_SLOT_DEEP + 1
margin = (CARN_WIDE - 2 * CARN_FIN - CARN_SLOT) // 2
wf = CARN_X + margin
wt = wf + CARN_FIN - 1
sf = wt + 1
st = sf + CARN_SLOT - 1
ef = st + 1
et = ef + CARN_FIN - 1


def crag(x, z, h):
    if z >= CARN_Z or x < wf - REACH or x > et + REACH or z < back - REACH:
        return h
    dz = max(0, max(back - z, z - front))
    wo = math.hypot(max(0, max(wf - x, x - wt)), dz)
    eo = math.hypot(max(0, max(ef - x, x - et)), dz)
    if sf <= x <= st and back <= z <= front:
        return max(h, CARN_BASE)
    s = max(FW - FALL * wo, FE - FALL * eo)
    if wf <= x <= wt:
        s = min(s, FW - max(0.0, abs(x - (wf + wt) / 2) - 1.0))
    if ef <= x <= et:
        s = min(s, FE - max(0.0, abs(x - (ef + et) / 2) - 1.0))
    t = min(max(min(z - back, front - z) / (CARN_SLOT_DEEP / 2), 0.0), 1.0)
    s -= (max(FW, FE) - NOSE) * (1 - math.sin(math.pi / 2 * t))
    return int(round(max(h, s)))


X0, X1 = 4370, 4615
Z0, Z1 = -8040, -7860
SCALE = 5

TOWN = (4446, 4594, -8002, -7888)
GATE = (4486, 4541, -8002, -7997)
MAIN = (4511, 4516, -7996, -7894)
STREETS = [(4446, 4594, -7975, -7970), (4446, 4594, -7948, -7943), (4446, 4594, -7921, -7916)]
BANDS = [(4452, 4592, -7996, -7976), (4452, 4592, -7969, -7949),
         (4452, 4592, -7942, -7922), (4452, 4592, -7915, -7895)]
HALL = (4471, 4505, -7969, -7949)
WELL = (4520, 4531, -7960, -7949)


def surface():
    xs = np.arange(X0, X1 + 1)
    zs = np.arange(Z0, Z1 + 1)
    XX, ZZ = np.meshgrid(xs, zs)
    H = np.asarray(arda.heights(XX, ZZ))
    E = np.empty(H.shape, dtype=int)
    for i in range(H.shape[0]):
        for j in range(H.shape[1]):
            E[i, j] = crag(int(xs[j]), int(zs[i]), int(H[i, j]))
    return E


def band(hi):
    if hi <= 90:
        return (96, 116, 88)
    if hi <= 95:
        return (116, 132, 96)
    if hi <= 100:
        return (142, 146, 104)
    if hi <= 108:
        return (172, 166, 128)
    if hi <= 150:
        return (150, 150, 150)
    return (110, 110, 115)


def main():
    E = surface()
    W = (X1 - X0 + 1) * SCALE
    Hh = (Z1 - Z0 + 1) * SCALE
    img = Image.new("RGB", (W + 40, Hh + 96), (248, 246, 240))
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("arial.ttf", 15)
        small = ImageFont.truetype("arial.ttf", 12)
        big = ImageFont.truetype("arial.ttf", 22)
    except OSError:
        font = small = big = ImageFont.load_default()

    def px(x, z):
        return (20 + (x - X0) * SCALE, 60 + (z - Z0) * SCALE)

    for i in range(E.shape[0]):
        for j in range(E.shape[1]):
            a = px(X0 + j, Z0 + i)
            d.rectangle([a[0], a[1], a[0] + SCALE - 1, a[1] + SCALE - 1], fill=band(int(E[i, j])))
    for i in range(1, E.shape[0]):
        for j in range(E.shape[1]):
            if (E[i, j] // 2) != (E[i - 1, j] // 2):
                a = px(X0 + j, Z0 + i)
                d.line([a[0], a[1], a[0] + SCALE - 1, a[1]], fill=(88, 84, 74))

    def box(b, fill=None, outline=(60, 60, 60), width=1):
        a = px(b[0], b[2])
        bb = px(b[1] + 1, b[3] + 1)
        d.rectangle([a[0], a[1], bb[0], bb[1]], fill=fill, outline=outline, width=width)

    box(TOWN, outline=(70, 40, 30), width=6)
    for b in BANDS:
        box(b, fill=(222, 214, 194), outline=(150, 140, 128))
    for b in STREETS:
        box(b, fill=(198, 188, 162), outline=(160, 150, 130))
    box(MAIN, fill=(198, 188, 162), outline=(160, 150, 130))
    box(GATE, fill=(140, 120, 105), outline=(60, 30, 20), width=3)
    box(HALL, fill=(150, 120, 110), outline=(70, 30, 30), width=3)
    box(WELL, fill=(120, 150, 170), outline=(40, 60, 80), width=2)

    # The plots: 20 wide, two west of the main street and three east of it in each band.
    plots = []
    for z0, z1 in ((b[2], b[3]) for b in BANDS):
        for x0 in (4452, 4472, 4492, 4517, 4537, 4556, 4573):
            plots.append((x0, x0 + 18, z0, z1))
    # A plot is a house's ground, so none may stand under the hall or the well: the hall at 4,471 covers exactly two
    # plots in band 2 (4,472 and 4,492) and the well's yard covers one (4,517). 7 + 4 + 7 + 7 = 25.
    def overlaps(a, b):
        return a[0] <= b[1] and b[0] <= a[1] and a[2] <= b[3] and b[2] <= a[3]

    plots = [p for p in plots if not overlaps(p, HALL) and not overlaps(p, WELL)]
    for p in plots:
        for keep in (HALL, WELL):
            assert not overlaps(p, keep), (p, keep)
    assert len(plots) == 25, len(plots)
    for p in plots:
        box(p, outline=(120, 110, 100))

    d.text((px(GATE[0] + 4, GATE[2] + 1)), "gate 56", font=small, fill=(255, 255, 255))
    d.text((px(HALL[0] + 4, HALL[2] + 8)), "hall 35", font=small, fill=(255, 255, 255))
    d.text((px(WELL[0] + 1, WELL[2] + 4)), "well", font=small, fill=(255, 255, 255))
    d.text((px(MAIN[1] + 3, MAIN[3] - 8)), "main street", font=small, fill=(60, 50, 40))

    d.text((20, 12), "Himbar - the plan on the drawn ground, 5 px to the block", font=big, fill=(40, 34, 30))
    d.text((20, 36), "wall x 4,446..4,594 by z -8,002..-7,888 | gate 4,486..4,541 in the north wall | "
                     "25 plots, 4 bands, 3 streets | ground 88 to 105", font=small, fill=(80, 74, 70))
    d.text((20, Hh + 62), "Ground by height: 88-90 green, 91-95, 96-100, 101-108, then grey where Carn Dum's crag "
                          "stands over the drawing.", font=small, fill=(90, 84, 80))
    d.text((20, Hh + 76), "Nothing here is placed. The pin column 4,470, -7,980 reads 89 drawn and 89 with the crag; "
                          "the talus stops about 40 blocks west.", font=small, fill=(90, 84, 80))
    d.line([W - 60, 40, W - 60, 88], fill=(60, 60, 60), width=2)
    d.text((W - 66, 20), "N", font=font, fill=(60, 60, 60))
    d.line([20, Hh + 36, 20 + 20 * SCALE, Hh + 36], fill=(60, 60, 60), width=2)
    d.text((20 + 20 * SCALE + 6, Hh + 28), "20 blocks", font=small, fill=(60, 60, 60))
    img.save(OUT)
    print("wrote", OUT, img.size, "plots", len(plots))


if __name__ == "__main__":
    main()
