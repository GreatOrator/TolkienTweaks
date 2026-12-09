#!/usr/bin/env python3
"""A shape-only blockout of Carn Dum's crag: two fins, the slot between them, and the talus.

    python tools/crag_build.py --out run/crag.png

The crag is a height field and nothing else yet. No block is written, no template is cut, and nothing is
dressed: what the picture and the numbers answer is whether the shape is right before any of that work
starts - the two fins, the slot sized to the castle's own footprint, and a skirt that runs out to meet the
slope the drawing already has north of the site.

The plan is the one `Sites` seats: the pin names the north-west corner of a 145 wide by 169 deep footprint,
so the castle stands from 4,264, -8,000 and -z is north. The template was turned a quarter anticlockwise in its
own file (`tools/carn_dum_turn.py`), so the town's entrance faces south onto the apron and its high side backs
onto the crag. The template is 113 courses tall - 145 is its
depth - so its highest cell is its top row. The crag stands behind the town, so its south face is the wall
the town backs onto and its skirt falls away north, east and west.

The landing is the seat's own arithmetic rather than a number typed in here: `Sites.plane` samples the
ground under the footprint every `max(wide, deep) / 24` blocks, halves the drop, caps it at `SEAT_SINK` 4,
and stands the build at the highest ground less that. On this site, sampled at the seat's own stride of six,
that is 104 less 4, so 100, and the crown (the top row, 112 courses up) is 212.

**The shelf is not in this file.** `ArdaMap.carnDumShelf` raises the ground under the site to 152 in the mod
(9 December 2026), and this reader still draws the plain the map has, so its landing, base, crown and fins
are 47 low. Add 47 to every height it prints and the mod's crag is what you have.

Deliberately absent, and to come after the shape is agreed: the folded noise that breaks a flank into
spurs, the surface (bare rock, and snow above a line), and every built thing - the bridge, the dressed
walls of the slot and the mouth.
"""

import argparse
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import arda_ground as arda  # noqa: E402

SITE = (4264, -8000)          # the pin, which is the footprint's north-west corner
WIDE, DEEP, TALL = 145, 169, 113
SEAT_SINK = 4                 # `Sites.SEAT_SINK`, the cap on how far a doorless build is sunk
FIN_WEST = 240                # the west fin, the owner's peak
FIN_EAST = 248                # the east fin, taller: the first crag's summit stood east of its slot
SLOT_WIDE = 50                # the width the bridge piece was cut for
SLOT_DEEP = 110               # long enough to take the town's rear third, about 48 of its 169 depth
FIN_THICK = 30                # the scan's thin fins, 28 to 30 thick, at the thicker end
CREST = 1.0                   # drop per block from a fin's ridge to its faces, so its top is a contour
FALL = 1.7                    # blocks of drop per block out from a fin: the talus, before any noise

PALETTE = (
    (45, (52, 60, 52)),
    (60, (64, 78, 60)),
    (75, (86, 96, 76)),
    (90, (108, 106, 92)),
    (105, (128, 124, 112)),
    (125, (140, 138, 136)),
    (150, (156, 156, 158)),
    (175, (178, 178, 184)),
    (205, (206, 206, 214)),
    (255, (238, 238, 246)),
)


def plan(site=SITE):
    """The fin rectangles and the slot, all read off the castle's own footprint."""
    x0, z0 = site
    margin = (WIDE - 2 * FIN_THICK - SLOT_WIDE) // 2
    west = (x0 + margin, x0 + margin + FIN_THICK - 1)
    slot = (west[1] + 1, west[1] + SLOT_WIDE)
    east = (slot[1] + 1, slot[1] + FIN_THICK)
    front = z0 - 1                     # one block clear of the footprint, so the seat's ground is untouched
    back = front - SLOT_DEEP + 1
    return west, slot, east, front, back


def landing(drawn, xs, zs, site=SITE):
    """The seat's own landing: highest ground under the footprint, less half its drop capped at four."""
    x0, z0 = site
    stride = max(1, max(WIDE, DEEP) // 24)
    # the seat steps out from the corner, so the sample is phased from the corner too: striding an array that
    # starts at the far edge lands on a different set of columns and reads a different high
    fx = np.searchsorted(xs, np.arange(x0, x0 + WIDE, stride))
    fz = np.searchsorted(-zs, -np.arange(z0, z0 + DEEP, stride))
    sample = drawn[np.ix_(fz, fx)]
    low, high = float(sample.min()), float(sample.max())
    sink = min(SEAT_SINK, max(0, int((high - low) / 2)))
    return int(high - sink), int(high), int(low), sink, sample


def shape(site=SITE):
    """The crag's height at every column of the box it could reach, and the drawing under it."""
    west, slot, east, front, back = plan(site)
    x0, z0 = site
    reach = int(np.ceil(high_ground(site) / FALL)) + 24
    xs = np.arange(x0 - reach, x0 + WIDE + reach + 1)
    zs = np.arange(z0 + DEEP + 24, back - reach - 25, -1)
    XX, ZZ = np.meshgrid(xs, zs)
    drawn = np.asarray(arda.heights(XX, ZZ), dtype=float)
    base, _, _, _, _ = landing(drawn, xs, zs, site)

    # Each fin is a rectangle at its own top, falling away from its edges at the talus' rate.
    mass = np.zeros_like(drawn)
    for (fx0, fx1), top in ((west, FIN_WEST), (east, FIN_EAST)):
        dx = np.maximum(np.maximum(fx0 - XX, 0), XX - fx1)
        dz = np.maximum(np.maximum(back - ZZ, 0), ZZ - front)
        mass = np.maximum(mass, top - FALL * np.hypot(dx, dz))

    # Each fin's own top is a ridge: it falls from the fin's middle to both its faces.
    for (fx0, fx1), top in ((west, FIN_WEST), (east, FIN_EAST)):
        inside = (XX >= fx0) & (XX <= fx1) & (ZZ >= back) & (ZZ <= front)
        crest = top - CREST * np.maximum(0.0, np.abs(XX - (fx0 + fx1) / 2.0) - 1.0)
        mass = np.where(inside, np.minimum(mass, crest), mass)

    height = np.maximum(drawn, mass)
    # The slot is one level: the seat's landing, cut into whatever stone stands between the fins.
    inside = (XX >= slot[0]) & (XX <= slot[1]) & (ZZ >= back) & (ZZ <= front)
    height = np.where(inside, np.maximum(drawn, base), height)
    # South of the front face there is no crag at all: that face is the wall the town backs onto.
    height = np.where(ZZ > front, drawn, height)
    return xs, zs, drawn, height, (west, slot, east, front, back)


def high_ground(site=SITE):
    """The tallest the crag can be, for sizing the box: the taller fin, less the lowest drawn ground."""
    low, high = 250, 0
    cols = np.arange(site[0] - 320, site[0] + 320, 8)
    rows = np.arange(site[1] - 400, site[1] + 200, 8)
    XX, ZZ = np.meshgrid(cols, rows)
    drawn = np.asarray(arda.heights(XX, ZZ), dtype=float)
    return float(np.max(FIN_EAST - drawn))


def render(xs, zs, drawn, height, parts, base, out):
    west, slot, east, front, back = parts
    crown = base + TALL - 1
    bridge = crown + 8
    nx, nz = len(xs), len(zs)
    lo, hi = 40, 260
    ys = hi - lo + 1
    plan_h = nz
    picture = Image.new('RGB', (nx, plan_h + 2 * ys + 6), (250, 250, 248))
    px = picture.load()

    for j in range(nz):
        for i in range(nx):
            h = height[j, i]
            colour = (30, 34, 30)
            for level, tint in PALETTE:
                if h >= level:
                    colour = tint
            px[i, j] = colour
    # the crown, the bridge and the taller fin, so the drawing can be read against the castle's own height
    for level, tint in ((crown, (90, 120, 170)), (bridge, (150, 110, 60)), (FIN_EAST - 3, (200, 60, 60))):
        band = np.abs(height - level) <= 0.5
        rows, cols = np.nonzero(band)
        for r, c in zip(rows, cols):
            px[int(c), int(r)] = tint
    # the two fin tops are flat, and a flat top reads as a plateau beside a talus of the same colour, so the
    # plateau is tinted: west blue, east red, so the plan says which fin is which
    for (fx0, fx1), top, tint in ((west, FIN_WEST, (150, 190, 235)), (east, FIN_EAST, (235, 165, 165))):
        cols = np.nonzero((xs >= fx0) & (xs <= fx1))[0]
        rows = np.nonzero(zs >= back)[0]
        for j in rows:
            for i in cols:
                if height[j, i] >= top - 0.01:
                    px[i, j] = tint
    draw = ImageDraw.Draw(picture)
    fx0, fz0 = SITE[0], SITE[1]
    draw.rectangle([fx0 - xs[0], fz0 - zs[0], fx0 + WIDE - 1 - xs[0], fz0 + DEEP - 1 - zs[0]],
                   outline=(255, 255, 255))
    draw.rectangle([slot[0] - xs[0], back - zs[0], slot[1] - xs[0], front - zs[0]], outline=(255, 220, 120))

    def section(top, profile, under):
        for i in range(min(len(profile), picture.width)):
            y_lo = int(round(under[i]))
            y_hi = int(round(profile[i]))
            for y in range(max(lo, y_lo), min(hi, y_hi) + 1):
                tint = (120, 120, 124) if y > y_lo + 1 else (86, 86, 92)
                px[i, top + (hi - y)] = tint
            for y in range(lo, min(hi, y_lo)):
                px[i, top + (hi - y)] = (214, 214, 208)
        draw.line([(0, top - 1), (nx - 1, top - 1)], fill=(120, 120, 120))

    j_mid = int(np.argmin(np.abs(zs - (front + back) // 2)))
    section(plan_h + 3, height[j_mid, :], drawn[j_mid, :])
    j_east = np.nonzero((xs >= east[0]) & (xs <= east[1]))[0]
    i_east = (j_east[0] + j_east[-1]) // 2
    # the z axis runs north to south in the grid, so the section is read the other way for the picture
    section(plan_h + ys + 6, height[::-1, i_east], drawn[::-1, i_east])

    picture.save(out)
    return picture


def report(xs, zs, drawn, height, parts, base, high, low, sink, ground):
    west, slot, east, front, back = parts
    crown = base + TALL - 1
    bridge = crown + 8
    crag = height - drawn
    raised = crag > 0
    print('site   %d,%d, footprint %d x %d (%d columns)' % (SITE[0], SITE[1], WIDE, DEEP, WIDE * DEEP))
    print('seat   ground %d..%d, drop %d, halved and capped at %d -> base %d' % (
        low, high, high - low, sink, base))
    print('       crown %d (top row %d), bridge %d, fins %d west and %d east' % (
        crown, TALL - 1, bridge, FIN_WEST, FIN_EAST))
    print('       the fins clear the crown by %d and %d' % (FIN_WEST - crown, FIN_EAST - crown))
    print('crag   x %d..%d, z %d..%d, %d columns' % (xs[0], xs[-1], zs[-1], zs[0], len(xs) * len(zs)))
    print('drawn  %d..%d over the box' % (drawn.min(), drawn.max()))
    print('       %d columns raised, %s blocks above the drawing' % (
        int(raised.sum()), format(int(np.rint(crag[raised].sum())), ',')))
    print('fins   west %d (x %d..%d), east %d (x %d..%d), %d thick' % (
        FIN_WEST, west[0], west[1], FIN_EAST, east[0], east[1], west[1] - west[0] + 1))
    print('slot   x %d..%d by z %d..%d, floor %d, walls to %d' % (
        slot[0], slot[1], back, front, base, FIN_EAST))
    print('face   south wall at z %d, %d over the base' % (front, FIN_EAST - base))

    for level in (120, 160, 200, 240):
        here = height >= level
        if not here.any():
            continue
        rows, cols = np.nonzero(here)
        print('  >= %-3d %6s columns, x %d..%d (%d wide), z %d..%d (%d deep)' % (
            level, format(int(here.sum()), ','), xs[cols.min()], xs[cols.max()],
            cols.max() - cols.min() + 1, zs[rows.min()], zs[rows.max()], rows.max() - rows.min() + 1))

    row = int(np.argmin(np.abs(zs - (front + back) // 2)))
    line = np.nonzero(height[row, :] > drawn[row, :])[0]
    print('  skirt meets the drawing %d west of the west fin (x %d) and %d east of the east fin (x %d)' % (
        west[0] - xs[line.min()], xs[line.min()], xs[line.max()] - east[1], xs[line.max()]))
    col = int(np.argmin(np.abs(xs - (east[0] + east[1]) // 2)))
    line = np.nonzero(height[:, col] > drawn[:, col])[0]
    line = line[zs[line] < back]
    if len(line):
        print('  skirt meets the drawing %d north of the fins, at z %d' % (
            back - zs[line.max()], zs[line.max()]))

    x0, z0 = SITE
    fx = np.nonzero((xs >= x0) & (xs < x0 + WIDE))[0]
    fz = np.nonzero((zs >= z0) & (zs < z0 + DEEP))[0]
    inside = height[np.ix_(fz, fx)] - drawn[np.ix_(fz, fx)]
    apron = np.nonzero((xs >= x0) & (xs < x0 + WIDE))[0]
    below = np.nonzero((zs >= z0 + DEEP) & (zs < z0 + DEEP + 24))[0]
    if len(below):
        ground = drawn[np.ix_(below, apron)]
        print('apron  south of the footprint %d..%d over 24 blocks' % (ground.min(), ground.max()))
    print('seat   %d columns inside the footprint, %d of them raised, %d at their drawn height' % (
        inside.size, int((inside > 0).sum()), int((inside == 0).sum())))


def main():
    global SITE
    parser = argparse.ArgumentParser(description='A shape-only blockout of the Carn Dum crag.')
    parser.add_argument('--site', default='%d,%d' % SITE, help='the pin the seat lays from, x,z')
    parser.add_argument('--out', default='run/crag.png', help='where the preview render is written')
    args = parser.parse_args()
    site = tuple(int(v) for v in args.site.split(','))
    SITE = site
    xs, zs, drawn, height, parts = shape(site)
    base, high, low, sink, ground = landing(drawn, xs, zs, site)
    report(xs, zs, drawn, height, parts, base, high, low, sink, ground)
    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    picture = render(xs, zs, drawn, height, parts, base, out)
    print('wrote  %s (%d x %d): plan over a section across the fins and one along the slot' % (
        out, picture.width, picture.height))
    return 0


if __name__ == '__main__':
    sys.exit(main())
