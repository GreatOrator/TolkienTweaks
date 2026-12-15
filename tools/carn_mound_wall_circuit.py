#!/usr/bin/env python3
"""Draws the full wall circuit round imlad Balchorth's mound on the owner's pattern.

Plan and east-wall elevation, rule heights, wall-top stairs at each terrace change,
and two marked open points: the north front entry and a back opening.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools'))
import carn_mound_wall_ideas as mw  # noqa: E402

OUT = ROOT / 'docs/images'
W, H = 1500, 1000
S = mw.S
X0, X1, Z0, Z1 = mw.X0, mw.X1, mw.Z0, mw.Z1
PAGE, INK, MUTED, CARD, BORDER = mw.PAGE, mw.INK, mw.MUTED, mw.CARD, mw.BORDER
WALL_COL, CORNER_COL, STAIR_COL = mw.WALL_COL, mw.CORNER_COL, mw.STAIR_COL
OPEN_COL = (190, 28, 112)
STAIR_W = (238, 130, 22)
font = mw.font

# kinds: wall, corner, wstair (wall-top stair, 1 wide x 6 rows x 6 blocks), entry (existing stair, dashed)
def circuit():
    p = []
    # walls first
    p += [
        ('wall', 4164, 4181, -7622, -7620, 138, 146, False),   # new north closure
        ('wall', 4182, 4199, -7622, -7620, 138, 146, False),   # your old wall
        ('wall', 4207, 4224, -7622, -7620, 138, 146, False),   # your old wall (corner covers its east 6)
    ]
    for x0 in (4225, 4155):
        x1 = x0 + 2
        # step 1 L144 base 138
        p.append(('wall', x0, x1, -7622, -7605, 138, 146, False))
        p.append(('wall', x0, x1, -7610, -7593, 138, 146, False))
        # step 2 L150 base 144
        p.append(('wall', x0, x1, -7592, -7575, 144, 152, False))
        p.append(('wall', x0, x1, -7583, -7566, 144, 152, False))
        # step 3 L156 base 150
        p.append(('wall', x0, x1, -7565, -7548, 150, 158, False))
        p.append(('wall', x0, x1, -7556, -7539, 150, 158, False))
        # step 4 L162 base 156
        p.append(('wall', x0, x1, -7538, -7521, 156, 164, False))
        p.append(('wall', x0, x1, -7529, -7512, 156, 164, False))
        # step 5 L168 base 162
        p.append(('wall', x0, x1, -7511, -7494, 162, 170, False))
        p.append(('wall', x0, x1, -7501, -7484, 162, 170, False))
    # back wall L168, z -7477..-7475, 7-wide marked gap x 4194..4200
    p += [
        ('wall', 4164, 4181, -7477, -7475, 162, 170, False),
        ('wall', 4176, 4193, -7477, -7475, 162, 170, False),
        ('wall', 4201, 4218, -7477, -7475, 162, 170, False),
    ]
    # wall-top stairs, middle column of each strip, six blocks per rise
    for mid in (4226, 4156):
        p.append(('wstair', mid, mid, -7598, -7593, 146, 151, False))
        p.append(('wstair', mid, mid, -7571, -7566, 152, 157, False))
        p.append(('wstair', mid, mid, -7544, -7539, 158, 163, False))
        p.append(('wstair', mid, mid, -7517, -7512, 164, 169, False))
    # corners on top
    p += [
        ('corner', 4219, 4227, -7622, -7614, 138, 146, False),  # your corner (NE)
        ('corner', 4155, 4163, -7622, -7614, 138, 146, False),  # NW
        ('corner', 4219, 4227, -7483, -7475, 162, 170, False),  # SE
        ('corner', 4155, 4163, -7483, -7475, 162, 170, False),  # SW
    ]
    # existing 7-wide step-1 stair in the north row
    p.append(('entry', 4200, 4206, -7628, -7620, 137, 146, True))
    return p


def dashed_rect(draw, r, colour, width=2, dash=5, gap=3):
    x0, y0, x1, y1 = r
    for a, b in (((x0, y0), (x1, y0)), ((x1, y0), (x1, y1)),
                 ((x1, y1), (x0, y1)), ((x0, y1), (x0, y0))):
        length = max(abs(b[0] - a[0]), abs(b[1] - a[1]))
        pos = 0
        while pos < length:
            t0 = pos / float(length)
            t1 = min(pos + dash, length) / float(length)
            draw.line([(a[0] + (b[0] - a[0]) * t0, a[1] + (b[1] - a[1]) * t0),
                       (a[0] + (b[0] - a[0]) * t1, a[1] + (b[1] - a[1]) * t1)], fill=colour, width=width)
            pos += dash + gap


def plan_xy(x, z):
    return 64 + (x - X0) * S, 122 + (z - Z0) * S


def draw_plan(img, draw, tops, pieces):
    draw.rounded_rectangle((30, 104, 540, 822), radius=10, fill=CARD, outline=BORDER, width=1)
    px0, pz0 = 64, 122
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            colour = mw.ground_colour(tops[(x, z)])
            draw.rectangle([px0 + (x - X0) * S, pz0 + (z - Z0) * S,
                            px0 + (x - X0) * S + S - 1, pz0 + (z - Z0) * S + S - 1], fill=colour)
    over = Image.new('RGBA', img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(over)
    order = {'wall': 0, 'wstair': 1, 'corner': 2, 'entry': 3}
    colours = {'wall': WALL_COL, 'corner': CORNER_COL, 'wstair': STAIR_W, 'entry': STAIR_COL}
    letters = {'wall': 'W', 'corner': 'C'}
    for kind, x0, x1, z0, z1, y0, y1, dashed in sorted(pieces, key=lambda pc: order[pc[0]]):
        r = [px0 + (x0 - X0) * S, pz0 + (z0 - Z0) * S,
             px0 + (x1 - X0 + 1) * S - 1, pz0 + (z1 - Z0 + 1) * S - 1]
        col = colours[kind]
        if dashed:
            od.rectangle(r, outline=col + (255,), width=2)
        elif kind == 'wstair':
            # one block wide; widen a touch so it shows at this scale
            cx = (r[0] + r[2]) / 2.0
            r2 = [cx - 2.5, r[1], cx + 2.5, r[3]]
            od.rectangle(r2, fill=col + (255,), outline=(25, 25, 25, 255), width=1)
        else:
            od.rectangle(r, fill=col + (205,), outline=(25, 25, 25, 255), width=1)
            w, h = r[2] - r[0], r[3] - r[1]
            if kind in letters and w >= 16 and h >= 16:
                f = font(12 if w >= 24 else 10, True)
                tw = od.textlength(letters[kind], font=f)
                od.text(((r[0] + r[2]) / 2 - tw / 2, (r[1] + r[3]) / 2 - 7), letters[kind],
                        font=f, fill=(255, 255, 255, 240))
    img.paste(over, (0, 0), over)
    draw = ImageDraw.Draw(img)
    # axes
    f9 = font(9)
    for xv in range(4120, 4241, 20):
        px = px0 + (xv - X0) * S
        draw.text((px - 12, pz0 - 15), str(xv), font=f9, fill=MUTED)
    for zv in range(-7640, -7419, 20):
        pz = pz0 + (zv - Z0) * S
        draw.text((px0 - 38, pz - 5), str(zv), font=f9, fill=MUTED)
    draw.text((px0 + 4, pz0 + 6), 'N', font=font(12, True), fill=INK)
    draw.line([(px0 + 26, pz0 + 6), (px0 + 26, pz0 + 24)], fill=INK, width=2)
    draw.polygon([(px0 + 22, pz0 + 10), (px0 + 26, pz0 + 2), (px0 + 30, pz0 + 10)], fill=INK)
    for L, F in mw.TIERS:
        zc = F + 13
        pz = pz0 + (zc - Z0) * S
        draw.text((px0 + (X1 - X0 + 1) * S + 6, pz - 5), 'L %d' % L, font=font(10, True), fill=INK)
    # open point boxes and pills
    callouts = [
        (4198, 4208, -7629, -7619, 'OPEN 1'),
        (4193, 4201, -7479, -7473, 'OPEN 2'),
    ]
    for x0, x1, z0, z1, label in callouts:
        r = [px0 + (x0 - X0) * S, pz0 + (z0 - Z0) * S,
             px0 + (x1 - X0 + 1) * S - 1, pz0 + (z1 - Z0 + 1) * S - 1]
        dashed_rect(draw, r, OPEN_COL, width=2)
        f = font(10, True)
        tw = draw.textlength(label, font=f)
        bx = (r[0] + r[2]) / 2.0 - tw / 2 - 6
        by = r[1] - 24
        draw.rounded_rectangle((bx, by, bx + tw + 12, by + 17), radius=6, fill=(255, 252, 254), outline=OPEN_COL, width=2)
        draw.text((bx + 6, by + 2), label, font=f, fill=OPEN_COL)
        draw.line([((r[0] + r[2]) / 2.0, by + 17), ((r[0] + r[2]) / 2.0, r[1] - 1)], fill=OPEN_COL, width=2)
    return draw


def draw_elevation(draw, tops, pieces):
    SX, BOT = 640, 898
    HS, VS = 4.6, 7.5
    YMIN = 136
    ZA, ZB = -7630, -7460

    def sx(z):
        return SX + (z - ZA) * HS

    def sy(y):
        return BOT - (y - YMIN) * VS

    # terrain at x 4,226
    for z in range(ZA, ZB):
        h = tops.get((4226, z), 140)
        draw.rectangle([sx(z), sy(h + 1), sx(z + 1) - 1, BOT], fill=(214, 206, 188))
    for z in range(ZA, ZB):
        h = tops.get((4226, z), 140)
        draw.line([(sx(z), sy(h + 1)), (sx(z + 1), sy(h + 1))], fill=(150, 140, 124), width=1)
    # level lines
    f9 = font(9)
    for L in (144, 150, 156, 162, 168):
        py = sy(L)
        for xx in range(int(SX), int(sx(ZB)), 7):
            draw.line([(xx, py), (xx + 3, py)], fill=(140, 128, 112), width=1)
        draw.text((SX - 28, py - 5), str(L), font=f9, fill=MUTED)
    # pieces cut by x 4,226
    order = {'wall': 0, 'corner': 1, 'wstair': 2, 'entry': 3}
    colours = {'wall': WALL_COL, 'corner': CORNER_COL}
    for kind, x0, x1, z0, z1, y0, y1, dashed in sorted(pieces, key=lambda pc: order[pc[0]]):
        if not (x0 <= 4226 <= x1):
            continue
        if kind in ('wall', 'corner'):
            for z in range(z0, z1 + 1):
                h = tops.get((4226, z), 140)
                top_ground = sy(h + 1)
                bottom_wall = sy(y0)
                if top_ground > bottom_wall:
                    draw.rectangle([sx(z), bottom_wall, sx(z + 1) - 1, top_ground],
                                   fill=(202, 191, 171))
            r = [sx(z0), sy(y1 + 1), sx(z1 + 1) - 1, sy(y0)]
            draw.rectangle(r, fill=colours[kind], outline=(25, 25, 25), width=1)
        elif kind == 'wstair':
            for i in range(6):
                ycell = y0 + i
                zrow = z0 + i
                # support under the step up to the stair block
                if i > 0:
                    draw.rectangle([sx(zrow), sy(ycell), sx(zrow + 1) - 1, sy(y0)], fill=(246, 200, 150))
                r = [sx(zrow), sy(ycell + 1), sx(zrow + 1) - 1, sy(ycell)]
                draw.rectangle(r, fill=STAIR_W, outline=(90, 45, 10), width=1)
    draw.text((SX - 28, BOT - 4), '136', font=f9, fill=MUTED)
    for zv in range(-7620, -7459, 20):
        draw.text((sx(zv) - 14, BOT + 8), str(zv), font=f9, fill=MUTED)
    draw.text((SX, BOT - 58), 'north', font=f9, fill=MUTED)
    draw.text((sx(ZB) - 28, BOT - 58), 'back', font=f9, fill=MUTED)


def draw_swatch(draw, x, y, colour, label, dashed=False):
    if dashed:
        draw.rectangle([x, y, x + 16, y + 13], outline=colour, width=2)
    else:
        draw.rectangle([x, y, x + 16, y + 13], fill=colour, outline=(25, 25, 25))
    draw.text((x + 24, y), label, font=font(10), fill=INK)


def main():
    tops = mw.load_heights()
    pieces = circuit()
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 16), 'imlad Balchorth  -  full wall circuit round the mound', font=font(22, True), fill=INK)
    draw.text((30, 48), 'One 3-wide wall round the mound on the owner\'s pattern, at rule heights, with stairs in the wall top.', font=font(16, True), fill=INK)
    draw.text((30, 74), 'Plan north up; elevation cuts the east wall at x 4,226. Magenta boxes mark the two open points for a decision.', font=font(10), fill=MUTED)
    draw = draw_plan(img, draw, tops, pieces)
    draw.rounded_rectangle((560, 96, 1470, 982), radius=10, fill=CARD, outline=BORDER, width=1)

    # Key
    lx = 588
    draw.text((lx, 108), 'Key', font=font(12, True), fill=INK)
    draw_swatch(draw, lx, 130, WALL_COL, 'wall run  18 x 9 x 3  (base L - 6, chain top L + 2)')
    draw_swatch(draw, lx, 150, CORNER_COL, 'corner  9 x 9 x 9  (keeps the 1-wide top walk open)')
    draw_swatch(draw, lx, 170, STAIR_W, 'wall-top stair  1 wide x 6 rows x 6 blocks per terrace rise')
    draw_swatch(draw, lx, 190, STAIR_COL, 'your existing 7-wide step-1 stair (dashed) and road entry', dashed=True)

    # Open points
    draw.text((lx, 218), 'Open points to decide', font=font(11, True), fill=OPEN_COL)
    lines = [
        'OPEN 1  North front (x 4,200..4,206): the 7-wide stair and road entry stay.',
        '        Keep the gap open for the walk up, or add a gate / bridge over it.',
        'OPEN 2  Back (x 4,194..4,200): 7-wide gap marked in the back wall.',
        '        Keep it as a back opening, or close it with overlapping wall runs.',
    ]
    yy = 238
    for i, line in enumerate(lines):
        colour = OPEN_COL if i % 2 == 0 else INK
        draw.text((lx, yy), line, font=font(10, bool(i % 2 == 0)), fill=colour)
        yy += 15

    # Height rule
    ty = 304
    draw.text((lx, ty), 'Height rule for a terrace at top block L:', font=font(10, True), fill=INK)
    for i, text in enumerate([
        '  wall / corner:  base L - 6,  chain top L + 2',
        '  wall-top stair: six blocks in the middle row, one per row, climbing to the next wall top',
    ]):
        draw.text((lx, ty + 17 + i * 15), text, font=font(10), fill=INK)
    draw.text((lx, ty + 50),
              '  144: wall 138..146   150: 144..152   156: 150..158   162: 156..164   168: 162..170',
              font=font(10), fill=INK)
    draw.text((lx, ty + 68),
              '  Stairs: z -7,598..-7,593 y 146..151; -7,571..-7,566 y 152..157;',
              font=font(10), fill=INK)
    draw.text((lx, ty + 83),
              '          -7,544..-7,539 y 158..163; -7,517..-7,512 y 164..169 (same on west).',
              font=font(10), fill=INK)

    # Elevation header and drawing
    draw.text((lx, 500), 'East wall elevation at x 4,226: wall tops at L + 2 and 4 stair rises to the back',
              font=font(12, True), fill=INK)
    draw.text((lx, 518), 'north left, back right; wall boxes drawn base to chain top, stairs orange',
              font=font(9), fill=MUTED)
    draw_elevation(draw, tops, pieces)
    draw.text((lx, 936),
              'Six stair blocks per rise: y 146..151, 152..157, 158..163, 164..169. Your low east pair has 5.',
              font=font(10), fill=MUTED)

    # Notes card
    draw.rounded_rectangle((30, 828, 540, 982), radius=10, fill=CARD, outline=BORDER, width=1)
    notes = [
        '- Full circuit: 3-wide wall round the mound at rule heights.',
        '- Strips at x 4,225..4,227 and 4,155..4,157, z -7,622..-7,475.',
        '- North row (L 144): your 2 walls + new wall x 4,164..4,181 + 2 corners.',
        '- Back row (L 168) at z -7,477..-7,475, base 162, chain top 170.',
        '- 4 corners, 26 walls, 8 wall-top stairs (6 stair blocks each).',
        '- Stairs at z -7,598..-7,593, -7,571..-7,566, -7,544..-7,539,',
        '  -7,517..-7,512; y 146..151, 152..157, 158..163, 164..169.',
        '- Your corner + 4 east walls sit on this line; step-2 pair is 1 low (143).',
        '- Fill ground under the outer wall course where the slope falls away.',
    ]
    y = 834
    for line in notes:
        draw.text((44, y), line, font=font(10), fill=INK)
        y += 16

    path = OUT / 'carn-dum-mound-wall-circuit.png'
    img.save(path, 'PNG', optimize=True)
    print('wrote', path.relative_to(ROOT))


if __name__ == '__main__':
    main()
