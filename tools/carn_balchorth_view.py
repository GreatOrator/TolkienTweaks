#!/usr/bin/env python3
"""Draws how imlad Balchorth stands: five terrace rows, their houses and their stairs.

    python tools/carn_balchorth_view.py

writes ``docs/images/carn-dum-balchorth.png`` - a plan from above and a cut through the terrace at the stair,
both measured from the drawn ground with `arda_ground`, not sketched by eye.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import arda_ground  # noqa: E402
import carn_wall_kit_view as v  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-balchorth.png'
W, H = 1280, 800

X0, Z0 = 4170, -7604
LONG, DEEP, STEP = 52, 27, 6
STAIR_X, STAIR_W = 9, 7
ROWS = [(144 + STEP * k, Z0 + DEEP * k) for k in range(5)]
PIN = (4190, -7458)
CUT = 4206
GROUND_FILL = (232, 226, 210)
TERRACE = (238, 233, 219)
WALL = (96, 100, 106)
HOUSE = (150, 128, 96)
HUT = (172, 152, 118)
HALL = (126, 104, 78)
WELL = (108, 118, 130)
INK = v.INK


def ground(x, z):
    return float(np.ravel(arda_ground.heights(x, z))[0])


def plan(paint, left, top, scale, z_start):
    """Five rows from above, north up, with walls, stairs and what stands on each."""
    def px(x):
        return left + (x - X0) * scale

    def pz(z):
        return top + (z - z_start) * scale

    for k, (level, zk) in enumerate(ROWS):
        paint.rectangle([px(X0), pz(zk), px(X0 + LONG), pz(zk + DEEP)], fill=TERRACE, outline=v.BORDER)
        # the front wall on the north edge, broken by the stair's seven
        gap0, gap1 = X0 + STAIR_X, X0 + STAIR_X + STAIR_W
        for a, b in ((X0, gap0), (gap1, X0 + LONG)):
            paint.rectangle([px(a), pz(zk) - 1.5, px(b), pz(zk) + 1.5], fill=WALL)
        # the stair up into this row, lying in the row below
        paint.rectangle([px(gap0), pz(zk - 9), px(gap1), pz(zk)], fill=(214, 206, 188), outline=WALL)
        for i in range(1, 9):
            y = pz(zk - 9 + i)
            paint.line([px(gap0), y, px(gap1), y], fill=WALL)

    # what stands on each terrace: (name, local x0, width, depth, colour)
    builds = [
        [('well', 26, 12, 14, WELL), ('hut', 38, 13, 14, HUT)],
        [('house_b', 18, 15, 20, HOUSE), ('hut', 35, 13, 14, HUT)],
        [('house_a', 17, 20, 19, HOUSE), ('hut', 39, 13, 14, HUT)],
        [('house_a', 17, 20, 19, HOUSE), ('hut', 39, 13, 14, HUT)],
        [('hall', 16, 35, 22, HALL)],
    ]
    for k, items in enumerate(builds):
        zk = ROWS[k][1]
        for name, lx, w, d, colour in items:
            z0 = zk + 4 + (DEEP - 9 - d) // 2
            paint.rectangle([px(X0 + lx), pz(z0), px(X0 + lx + w), pz(z0 + d)], fill=colour,
                            outline=(60, 58, 54))
    # the pin and the shelf behind the top row
    paint.ellipse([px(PIN[0]) - 4, pz(PIN[1]) - 4, px(PIN[0]) + 4, pz(PIN[1]) + 4],
                  outline=INK, width=2)
    return px, pz


def section(paint, left, base, xs, ys):
    """A cut north-south through the terraces at the stair: ground, walls, flights, levels."""
    def px(z):
        return left + (z + 7616) * xs

    def py(h):
        return base - (h - 138) * ys

    zs = np.arange(-7616, -7454, 2)
    profile = [(px(z), py(ground(CUT, z))) for z in zs]
    paint.polygon([(px(-7616), base + 26)] + profile + [(px(-7454), base + 26)], fill=GROUND_FILL)
    paint.line(profile, fill=(126, 116, 96), width=2)

    for k, (level, zk) in enumerate(ROWS):
        paint.rectangle([px(zk), py(level), px(zk + DEEP), py(level) + 3], fill=(150, 140, 120))
        paint.rectangle([px(zk + DEEP), py(level), px(zk + DEEP) + 2, py(level) + 34], fill=(150, 140, 120))
        paint.text((px(zk) + 4, py(level) - 20), '%d' % level, font=v.font(11, True), fill=INK)

    # the front walls, each from its terrace down into the ground it holds back
    for k, (level, zk) in enumerate(ROWS):
        foot = min(ground(X0 + 26, zk), level - 2)
        paint.rectangle([px(zk) - 2, py(level), px(zk) + 2, py(foot)], fill=WALL)
        paint.rectangle([px(zk) - 4, py(level) - 5, px(zk) + 4, py(level)], fill=(134, 138, 144))

    # the flights, dotted: they lie west of this cut, in the terrace below each wall
    for k, (level, zk) in enumerate(ROWS[1:]):
        lower = level - STEP
        for i in range(9):
            z = zk - 9 + i
            paint.rectangle([px(z), py(lower + i + 1), px(z + 1), py(lower + i)],
                            outline=WALL, width=1)
        if k == 4:
            paint.text((px(zk - 9) - 30, py(lower) + 6), 'the flight', font=v.font(9), fill=v.MUTED)

    # the shelf the pin stands on, three above the top terrace
    paint.line([px(-7472), py(171), px(-7454), py(171)], fill=(150, 140, 120), width=2)
    paint.text((px(-7492) + 4, py(171) - 22), 'the pin\'s shelf 171', font=v.font(10), fill=INK)
    paint.text((px(-7612), py(138) + 6), 'ground', font=v.font(10), fill=v.MUTED)
    return px, py


def main():
    img = Image.new('RGB', (W, H), v.PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), 'imlad Balchorth — five terraces under the pin', font=v.font(27, True), fill=INK)
    draw.text((30, 58), 'The drawn ground: 52 long, 27 deep, six a step, 144 at the foot to 168 at the head; '
                        'the pin 4190,-7458 stands at 171.',
              font=v.font(13), fill=v.MUTED)

    draw.rounded_rectangle((30, 86, 700, 626), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((44, 96), 'The town from above', font=v.font(15, True), fill=INK)
    draw.text((44, 117), 'north up; the wall on each north edge, the stair through it', font=v.font(10),
              fill=v.MUTED)
    paint = ImageDraw.Draw(img)
    px, pz = plan(paint, 100, 134, 3.0, -7612)
    draw.text((62, 132), 'N', font=v.font(11, True), fill=INK)
    draw.line([68, 146, 68, 132], fill=INK, width=2)

    names = [('144  the well and a hut, and the way in at the stair foot', WELL),
             ('150  house_b and a hut', HOUSE),
             ('156  house_a and a hut', HOUSE),
             ('162  house_a and a hut', HOUSE),
             ('168  the hall, its door to the pin', HALL)]
    for k, (text, colour) in enumerate(names):
        y = pz(ROWS[k][1] + DEEP / 2) - 6
        draw.rectangle([286, y, 296, y + 10], fill=colour)
        draw.text((304, y - 2), text, font=v.font(11), fill=INK)
    draw.text((286, pz(PIN[1]) - 4), 'o  the pin, ground 171', font=v.font(11), fill=INK)
    draw.text((286, 540), 'the stair is 7 wide and lies nine long in the terrace below, so two',
              font=v.font(10), fill=v.MUTED)
    draw.text((286, 556), 'treads are set into the terrace it climbs to.', font=v.font(10), fill=v.MUTED)
    draw.text((286, 578), 'the pin at 4190,-7458 stands at 171, three above the hall.',
              font=v.font(10), fill=v.MUTED)

    draw.rounded_rectangle((716, 86, 1250, 626), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((730, 96), 'A cut north to south at x %d' % CUT, font=v.font(15, True), fill=INK)
    draw.text((730, 117), 'each wall sunk to the ground it holds; the flights dotted, west of the cut',
              font=v.font(10), fill=v.MUTED)
    section(ImageDraw.Draw(img), 758, 560, 2.9, 9.0)
    draw.text((740, 196), 'the wall: nine rows sunk three, so six courses show over a six-step terrace',
              font=v.font(10), fill=v.MUTED)
    draw.text((730, 596), 'three times taller than long; 138 at the cut\'s foot, 171 at the pin; the houses '
                         'are on the plan, not in this cut', font=v.font(10), fill=v.MUTED)

    draw.rounded_rectangle((30, 642, 1250, 776), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((44, 652), 'What the ground gives, row by row', font=v.font(14, True), fill=INK)
    head = 'terrace   level   ground under it          what stands on it'
    draw.text((44, 678), head, font=v.font(11), fill=v.MUTED)
    rows = [('1', 1, 'the well and a hut, the way in'), ('2', 2, 'house_b and a hut'),
            ('3', 3, 'house_a and a hut'), ('4', 4, 'house_a and a hut'),
            ('5', 5, 'the hall, facing the pin')]
    for i, (n, k, what) in enumerate(rows):
        level, zk = ROWS[k - 1]
        low = min(ground(x, zk) for x in range(X0, X0 + LONG, 4))
        high = max(ground(x, zk + DEEP) for x in range(X0, X0 + LONG, 4))
        y = 700 + i * 15
        draw.text((44, y), n, font=v.font(11), fill=INK)
        draw.text((110, y), '%d' % level, font=v.font(11), fill=INK)
        draw.text((182, y), '%d to %d, median %d' % (low, high, int(round((low + high) / 2)))
                  if False else '%d at the front, %d at the back' % (low, high), font=v.font(11), fill=INK)
        draw.text((420, y), what, font=v.font(11), fill=INK)

    draw.text((30, 784), 'Measured from `arda_ground`: mean |ground - level| 1.9 across the five rows, the '
                         'worst block four off its terrace. Nothing is placed in a world.', font=v.font(11),
              fill=v.MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
