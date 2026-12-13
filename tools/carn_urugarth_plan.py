#!/usr/bin/env python3
"""Draws Urugarth's rows on the yard's own ground.

    python tools/carn_urugarth_plan.py

writes ``docs/images/carn-dum-urugarth-rows.png``: the yard at x 4,114..4,229 by z -7,819..-7,750, its front band of
six houses, the street, the back block of three turned barracks with two storehouses beside them, and the front row's
gatehouse and towers on the wall's line, reaching outward so they take none of the yard.

The rectangles are ``docs/carn-dum-shelves.md``'s. The asserts check them against the piece footprints, so the sheet
cannot drift from the plan: every piece fills its rectangle and no two rectangles overlap. Nothing here is placed - the
sheet is what a look is taken from, the way the pads sheets are.
"""
import pathlib

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
OUT = HERE.parent / "docs/images/carn-dum-urugarth-rows.png"

# The yard: 116 wide by 70 deep, the front row on its south side at z -7,820.
YARD = (4114, 4229, -7819, -7750)
WALL_Z = -7820

FRONT = (4115, 4228, -7818, -7798)          # 114 by 21: six houses, touching
STREET = (4114, 4229, -7797, -7795)         # 116 by 3, ground only
BACK = (4114, 4209, -7794, -7754)           # 96 by 41: three barracks, each 32 wide
WALKWAY = (4114, 4229, -7753, -7750)        # 116 by 4, behind the back block

HOUSES = [(4115 + 19 * i, 4115 + 19 * i + 18, -7818, -7798) for i in range(6)]
BARRACKS = [(4114 + 32 * i, 4114 + 32 * i + 31, -7794, -7754) for i in range(3)]
STORES = [(4211, 4226, -7794, -7779), (4211, 4226, -7777, -7762)]

# The front row, all of it reaching outward from the wall's line.
HOLD_MOUTH = (4170, 4203, -7850, -7821)     # 34 wide by 30 deep
TOWERS = [(4114, 4136, -7843, -7821), (4207, 4229, -7843, -7821)]
GATE_STORE = (4140, 4155, -7836, -7821)     # the third storehouse, beside the gate

X0, X1 = 4100, 4245
Z0, Z1 = -7860, -7740
SCALE = 8


def wide(b):
    return b[1] - b[0] + 1


def deep(b):
    return b[3] - b[2] + 1


def inside(inner, outer):
    return outer[0] <= inner[0] and inner[1] <= outer[1] and outer[2] <= inner[2] and inner[3] <= outer[3]


def overlaps(a, b):
    return a[0] <= b[1] and b[0] <= a[1] and a[2] <= b[3] and b[2] <= a[3]


def check():
    assert (wide(YARD), deep(YARD)) == (116, 70), (wide(YARD), deep(YARD))
    assert (wide(FRONT), deep(FRONT)) == (114, 21)
    assert (wide(BACK), deep(BACK)) == (96, 41)
    assert len(HOUSES) == 6 and all((wide(h), deep(h)) == (19, 21) for h in HOUSES)
    assert len(BARRACKS) == 3 and all((deep(b), wide(b)) == (41, 32) for b in BARRACKS)
    assert all((wide(s), deep(s)) == (16, 16) for s in STORES)
    assert (wide(HOLD_MOUTH), deep(HOLD_MOUTH)) == (34, 30)
    assert all((wide(t), deep(t)) == (23, 23) for t in TOWERS)
    assert (wide(GATE_STORE), deep(GATE_STORE)) == (16, 16)
    pieces = HOUSES + BARRACKS + STORES
    for p in pieces:
        assert inside(p, YARD), p
    for i, a in enumerate(pieces):
        for b in pieces[i + 1:]:
            assert not overlaps(a, b), (a, b)
    for p in [HOLD_MOUTH, GATE_STORE] + TOWERS:
        assert p[2] >= WALL_Z or p[3] < WALL_Z, p
        assert not overlaps(p, YARD), p
    for i, a in enumerate(TOWERS + [HOLD_MOUTH, GATE_STORE]):
        for b in (TOWERS + [HOLD_MOUTH, GATE_STORE])[i + 1:]:
            assert not overlaps(a, b), (a, b)
    # Building ground inside the yard: 6 houses at 19 by 21, 3 barracks at 41 by 32, 2 storehouses at 16 by 16.
    ground = 6 * 19 * 21 + 3 * 41 * 32 + 2 * 16 * 16
    assert ground == 6842, ground


def main():
    check()
    W = (X1 - X0 + 1) * SCALE
    H = (Z1 - Z0 + 1) * SCALE
    img = Image.new("RGB", (W + 40, H + 150), (248, 246, 240))
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("arial.ttf", 16)
        small = ImageFont.truetype("arial.ttf", 13)
        tiny = ImageFont.truetype("arial.ttf", 11)
        big = ImageFont.truetype("arial.ttf", 24)
    except OSError:
        font = small = tiny = big = ImageFont.load_default()

    def px(x, z):
        return (20 + (x - X0) * SCALE, 78 + (z - Z0) * SCALE)

    def box(b, fill=None, outline=(60, 60, 60), width=1):
        a = px(b[0], b[2])
        bb = px(b[1] + 1, b[3] + 1)
        d.rectangle([a[0], a[1], bb[0], bb[1]], fill=fill, outline=outline, width=width)

    # The ground under everything, then the yard's own edge.
    box((X0, X1, Z0, Z1), fill=(232, 226, 212), outline=(232, 226, 212))
    box(YARD, fill=(226, 220, 202), outline=(92, 78, 62), width=5)
    box(STREET, fill=(198, 188, 162), outline=(160, 150, 130))
    box(WALKWAY, fill=(212, 204, 184), outline=(176, 166, 146))
    box(FRONT, fill=(236, 228, 206), outline=(190, 180, 160))
    box(BACK, fill=(228, 220, 198), outline=(190, 180, 160))

    for h in HOUSES:
        box(h, fill=(214, 190, 154), outline=(120, 100, 76))
    for b in BARRACKS:
        box(b, fill=(160, 116, 96), outline=(80, 50, 40), width=2)
    for s in STORES:
        box(s, fill=(176, 176, 160), outline=(110, 110, 96), width=2)

    # The wall's line, then the front row's pieces, reaching outward from it.
    a = px(YARD[0] - 4, WALL_Z)
    b = px(YARD[1] + 5, WALL_Z)
    d.rectangle([a[0], a[1] - 5, b[0], b[1] + 1], fill=(128, 104, 84))
    box(HOLD_MOUTH, fill=(118, 84, 70), outline=(52, 30, 24), width=3)
    for t in TOWERS:
        box(t, fill=(104, 96, 92), outline=(48, 44, 42), width=3)
    box(GATE_STORE, fill=(176, 176, 160), outline=(110, 110, 96), width=2)

    d.text(px(HOUSES[0][0] + 2, HOUSES[0][2] + 6), "6 houses, touching", font=small, fill=(70, 54, 38))
    d.text(px(BARRACKS[0][0] + 3, BARRACKS[0][2] + 16), "3 barracks", font=small, fill=(255, 236, 224))
    d.text(px(BARRACKS[0][0] + 3, BARRACKS[0][2] + 20), "turned, 32 wide by 41 deep", font=tiny, fill=(255, 236, 224))
    d.text(px(STORES[0][0] + 1, STORES[0][2] + 6), "store", font=tiny, fill=(60, 60, 50))
    d.text(px(STORES[1][0] + 1, STORES[1][2] + 6), "store", font=tiny, fill=(60, 60, 50))
    d.text(px(GATE_STORE[0] + 1, GATE_STORE[2] + 6), "store", font=tiny, fill=(60, 60, 50))
    d.text(px(HOLD_MOUTH[0] + 3, HOLD_MOUTH[2] + 13), "hold mouth 34", font=small, fill=(255, 240, 230))
    d.text(px(TOWERS[0][0] + 2, TOWERS[0][2] + 10), "tower", font=tiny, fill=(240, 240, 240))
    d.text(px(TOWERS[1][0] + 2, TOWERS[1][2] + 10), "tower", font=tiny, fill=(240, 240, 240))
    d.text(px(STREET[0] + 42, STREET[2] - 1), "street, 3 deep", font=tiny, fill=(70, 62, 50))
    d.text(px(WALKWAY[0] + 40, WALKWAY[2] + 1), "walkway", font=tiny, fill=(80, 72, 60))

    d.text((20, 12), "Urugarth - its rows, 8 px to the block", font=big, fill=(40, 34, 30))
    d.text((20, 44), "yard x 4,114..4,229 by z -7,819..-7,750 | front row on the south side at z -7,820 | "
                    "18 pieces | north is up", font=small, fill=(80, 74, 70))
    d.text((20, H + 100), "Building ground 6,842 of the yard's 8,120 columns, 84%: the street, the walkway and the "
                          "alleys take the other 1,278.", font=small, fill=(90, 84, 80))
    d.text((20, H + 118), "2 farmhouses stand outside the ring, and the wall gate is on the ring's gate at "
                          "4,189, -7,696. Nothing here is placed.", font=small, fill=(90, 84, 80))
    d.line([W - 44, 96, W - 44, 60], fill=(60, 60, 60), width=2)
    d.polygon([(W - 44, 54), (W - 49, 66), (W - 39, 66)], fill=(60, 60, 60))
    d.text((W - 50, 72), "N", font=font, fill=(60, 60, 60))
    d.line([20, H + 76, 20 + 20 * SCALE, H + 76], fill=(60, 60, 60), width=2)
    d.text((20 + 20 * SCALE + 6, H + 68), "20 blocks", font=small, fill=(60, 60, 60))
    img.save(OUT)
    print("wrote", OUT, img.size)


if __name__ == "__main__":
    main()
