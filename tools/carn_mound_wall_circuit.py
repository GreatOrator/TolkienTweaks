#!/usr/bin/env python3
"""Draws the new layout round imlad Balchorth's mound: the ring circuit and the terrace fronts.

Plan and two sections: the east ring wall at x 4,226 (wall-top stairs at each rise)
and the terrace fronts at x 4,195 (a wall on every terrace, the solid back wall
closed by an overlap wall, and the staggered 7-wide kit stairs shown at their own z).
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
CLOSED_COL = (22, 122, 78)
STAIR_W = (238, 130, 22)
TSTAIR = (222, 112, 24)
font = mw.font

# Kinds:
#   wall   ring or terrace wall run, 18 x 9 x 3
#   owall  ring wall run that overlaps its neighbours to close the back gap
#   corner ring corner, 9 x 9 x 9
#   wstair ring wall-top stair: 5 stair blocks + fill, middle column (1 wide x 5 rows)
#   tstair terrace kit stair: 7 wide x 9 deep x 10 high, base L-7, landing L, chain top L+2
#   entry  the owner's existing 7-wide step-1 stair (dashed in plan)


def circuit():
    p = []
    # ring: north row L 144, z -7622..-7620
    p += [
        ('wall', 4164, 4181, -7622, -7620, 138, 146, False),   # new closure
        ('wall', 4182, 4199, -7622, -7620, 138, 146, False),   # your old wall
        ('wall', 4207, 4224, -7622, -7620, 138, 146, False),   # your old wall (corner covers east 6)
    ]
    # ring side strips: two overlapped runs per terrace
    strips = [
        (138, 146, -7622, -7605), (138, 146, -7610, -7593),    # step 1  L 144
        (144, 152, -7592, -7575), (144, 152, -7583, -7566),    # step 2  L 150
        (150, 158, -7565, -7548), (150, 158, -7556, -7539),    # step 3  L 156
        (156, 164, -7538, -7521), (156, 164, -7529, -7512),    # step 4  L 162
        (162, 170, -7511, -7494), (162, 170, -7501, -7484),    # step 5  L 168
    ]
    for x0 in (4225, 4155):
        for y0, y1, z0, z1 in strips:
            p.append(('wall', x0, x0 + 2, z0, z1, y0, y1, False))
    # back row L 168, z -7477..-7475: solid, no stairs; one wall overlaps to close the 7-wide gap
    p += [
        ('wall', 4164, 4181, -7477, -7475, 162, 170, False),
        ('wall', 4176, 4193, -7477, -7475, 162, 170, False),
        ('owall', 4187, 4204, -7477, -7475, 162, 170, False),
        ('wall', 4201, 4218, -7477, -7475, 162, 170, False),
    ]
    # ring corners
    p += [
        ('corner', 4219, 4227, -7622, -7614, 138, 146, False),  # your corner (NE)
        ('corner', 4155, 4163, -7622, -7614, 138, 146, False),  # NW
        ('corner', 4219, 4227, -7483, -7475, 162, 170, False),  # SE
        ('corner', 4155, 4163, -7483, -7475, 162, 170, False),  # SW
    ]
    # ring wall-top stairs: 5 stair blocks + fill, middle column of each strip,
    # rows z upper-5..upper-1, cells y lower L+2..lower L+6
    for mid in (4226, 4156):
        p.append(('wstair', mid, mid, -7597, -7593, 146, 150, False))
        p.append(('wstair', mid, mid, -7570, -7566, 152, 156, False))
        p.append(('wstair', mid, mid, -7543, -7539, 158, 162, False))
        p.append(('wstair', mid, mid, -7516, -7512, 164, 168, False))
    # terrace fronts inside the ring, x 4158..4224, steps 2-5 at rule heights;
    # stairs staggered side to side; wall runs around each stair gap
    fronts = [
        # L, front z F, stair x0, wall runs (x0, x1)
        (150, -7592, 4176, [(4158, 4175), (4183, 4200), (4195, 4212), (4207, 4224)]),
        (156, -7565, 4218, [(4158, 4175), (4172, 4189), (4186, 4203), (4200, 4217)]),
        (162, -7538, 4158, [(4165, 4182), (4179, 4196), (4193, 4210), (4207, 4224)]),
        (168, -7511, 4188, [(4158, 4175), (4170, 4187), (4195, 4212), (4207, 4224)]),
    ]
    for L, F, sx0, runs in fronts:
        p.append(('tstair', sx0, sx0 + 6, F - 9, F - 1, L - 7, L + 2, False))
        for ax0, ax1 in runs:
            p.append(('wall', ax0, ax1, F - 3, F - 1, L - 6, L + 2, False))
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
    order = {'wall': 0, 'owall': 0, 'tstair': 1, 'wstair': 2, 'corner': 3, 'entry': 4}
    colours = {'wall': WALL_COL, 'owall': WALL_COL, 'corner': CORNER_COL,
               'wstair': STAIR_W, 'tstair': TSTAIR, 'entry': STAIR_COL}
    letters = {'wall': 'W', 'corner': 'C', 'tstair': 'S'}
    for kind, x0, x1, z0, z1, y0, y1, dashed in sorted(pieces, key=lambda pc: order[pc[0]]):
        r = [px0 + (x0 - X0) * S, pz0 + (z0 - Z0) * S,
             px0 + (x1 - X0 + 1) * S - 1, pz0 + (z1 - Z0 + 1) * S - 1]
        col = colours[kind]
        if dashed:
            od.rectangle(r, outline=col + (255,), width=2)
        elif kind == 'wstair':
            cx = (r[0] + r[2]) / 2.0
            r2 = [cx - 2.5, r[1], cx + 2.5, r[3]]
            od.rectangle(r2, fill=col + (255,), outline=(25, 25, 25, 255), width=1)
        elif kind == 'owall':
            od.rectangle(r, fill=col + (225,), outline=CLOSED_COL + (255,), width=2)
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
    callouts = [
        (4198, 4208, -7629, -7619, 'OPEN 1', OPEN_COL),
        (4186, 4205, -7479, -7473, 'CLOSED', CLOSED_COL),
    ]
    for x0, x1, z0, z1, label, colour in callouts:
        r = [px0 + (x0 - X0) * S, pz0 + (z0 - Z0) * S,
             px0 + (x1 - X0 + 1) * S - 1, pz0 + (z1 - Z0 + 1) * S - 1]
        dashed_rect(draw, r, colour, width=2)
        f = font(10, True)
        tw = draw.textlength(label, font=f)
        bx = (r[0] + r[2]) / 2.0 - tw / 2 - 6
        by = r[1] - 24
        draw.rounded_rectangle((bx, by, bx + tw + 12, by + 17), radius=6,
                               fill=(250, 255, 252) if colour == CLOSED_COL else (255, 252, 254),
                               outline=colour, width=2)
        draw.text((bx + 6, by + 2), label, font=f, fill=colour)
        draw.line([((r[0] + r[2]) / 2.0, by + 17), ((r[0] + r[2]) / 2.0, r[1] - 1)], fill=colour, width=2)
    return draw


def draw_section(draw, tops, pieces, x_at, bot, project_stairs=False):
    """North-south section; x_at(z) gives the x column cut at row z."""
    SX, HS, VS, YMIN = 640, 4.6, 4.8, 136
    ZA, ZB = -7630, -7460

    def sx(z):
        return SX + (z - ZA) * HS

    def sy(y):
        return bot - (y - YMIN) * VS

    # terrain along the cut
    for z in range(ZA, ZB):
        h = tops.get((x_at(z), z), 140)
        draw.rectangle([sx(z), sy(h + 1), sx(z + 1) - 1, bot], fill=(214, 206, 188))
    for z in range(ZA, ZB):
        h = tops.get((x_at(z), z), 140)
        draw.line([(sx(z), sy(h + 1)), (sx(z + 1), sy(h + 1))], fill=(150, 140, 124), width=1)
    # level lines
    f9 = font(9)
    for L in (144, 150, 156, 162, 168):
        py = sy(L)
        for xx in range(int(SX), int(sx(ZB)), 7):
            draw.line([(xx, py), (xx + 3, py)], fill=(140, 128, 112), width=1)
        draw.text((SX - 28, py - 5), str(L), font=f9, fill=MUTED)
    draw.text((SX - 28, bot - 4), '136', font=f9, fill=MUTED)
    for zv in range(-7620, -7459, 20):
        draw.text((sx(zv) - 14, bot + 7), str(zv), font=f9, fill=MUTED)
    draw.text((SX, bot - 48), 'north', font=f9, fill=MUTED)
    draw.text((sx(ZB) - 28, bot - 48), 'back', font=f9, fill=MUTED)

    # kit stairs shown at their own z, behind the cut (terrace section only)
    if project_stairs:
        for kind, x0, x1, z0, z1, y0, y1, dashed in pieces:
            if kind != 'tstair':
                continue
            land = y0 + 7
            for i in range(9):
                zrow = z0 + i
                ycell = min(y0 + i + 1, land)
                draw.rectangle([sx(zrow), sy(ycell), sx(zrow + 1) - 1, sy(y0)], fill=(248, 214, 170))
                draw.rectangle([sx(zrow), sy(ycell + 1), sx(zrow + 1) - 1, sy(ycell)],
                               fill=(244, 176, 96), outline=(160, 90, 30), width=1)

    def cut_runs(x0, x1, z0, z1):
        out = []
        z = z0
        while z <= z1:
            if x0 <= x_at(z) <= x1:
                a = z
                while z + 1 <= z1 and x0 <= x_at(z + 1) <= x1:
                    z += 1
                out.append((a, z))
            z += 1
        return out

    order = {'wall': 0, 'owall': 0, 'corner': 1, 'wstair': 2}
    colours = {'wall': WALL_COL, 'owall': WALL_COL, 'corner': CORNER_COL}
    earth = (202, 191, 171)
    for kind, x0, x1, z0, z1, y0, y1, dashed in sorted(pieces, key=lambda pc: order.get(pc[0], 9)):
        if kind == 'wstair':
            if not any(x0 <= x_at(z) <= x1 for z in range(z0, z1 + 1)):
                continue
            for i in range(z1 - z0 + 1):
                ycell = y0 + i
                zrow = z0 + i
                if i > 0:
                    draw.rectangle([sx(zrow), sy(ycell), sx(zrow + 1) - 1, sy(y0)],
                                   fill=(246, 200, 150))
                draw.rectangle([sx(zrow), sy(ycell + 1), sx(zrow + 1) - 1, sy(ycell)],
                               fill=STAIR_W, outline=(90, 45, 10), width=1)
            continue
        if kind == 'tstair' or kind == 'entry':
            continue
        runs = cut_runs(x0, x1, z0, z1)
        if not runs:
            continue
        for a, b in runs:
            for z in range(a, b + 1):
                h = tops.get((x_at(z), z), 140)
                if sy(h + 1) > sy(y0):
                    draw.rectangle([sx(z), sy(y0), sx(z + 1) - 1, sy(h + 1)], fill=earth)
            r = [sx(a), sy(y1 + 1), sx(b + 1) - 1, sy(y0)]
            draw.rectangle(r, fill=colours[kind], outline=(25, 25, 25), width=1)
            if kind == 'owall':
                draw.rectangle([r[0] - 1, r[1] - 1, r[2] + 1, r[3] + 1], outline=CLOSED_COL, width=2)


def draw_swatch(draw, x, y, colour, label, dashed=False, outline=None):
    if dashed:
        draw.rectangle([x, y, x + 16, y + 13], outline=colour, width=2)
    else:
        draw.rectangle([x, y, x + 16, y + 13], fill=colour, outline=outline or (25, 25, 25),
                       width=2 if outline else 1)
    draw.text((x + 24, y), label, font=font(10), fill=INK)


def main():
    tops = mw.load_heights()
    pieces = circuit()
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 16), 'imlad Balchorth  -  wall circuit with walls at every terrace',
              font=font(22, True), fill=INK)
    draw.text((30, 48), 'Ring at rule heights with a solid back wall; inner walls on steps 2-5 with staggered 7-wide stairs.',
              font=font(16, True), fill=INK)
    draw.text((30, 74), 'Plan north up; sections cut the east ring wall at x 4,226 and the terrace fronts at x 4,195.',
              font=font(10), fill=MUTED)
    draw = draw_plan(img, draw, tops, pieces)
    draw.rounded_rectangle((560, 96, 1470, 982), radius=10, fill=CARD, outline=BORDER, width=1)

    # Key
    lx = 586
    draw.text((lx, 106), 'Key', font=font(12, True), fill=INK)
    draw_swatch(draw, lx, 124, WALL_COL, 'ring / terrace wall run  18 x 9 x 3  (base L - 6, chain top L + 2)')
    draw_swatch(draw, lx, 143, WALL_COL, 'overlap wall closes the back gap (same wall piece)', outline=CLOSED_COL)
    draw_swatch(draw, lx, 162, CORNER_COL, 'ring corner  9 x 9 x 9  (keeps the 1-wide top walk open)')
    draw_swatch(draw, lx, 181, STAIR_W, 'ring wall-top stair  5 stairs + fill, middle of the strip')
    draw_swatch(draw, lx, 200, TSTAIR, 'terrace kit stair  7 x 10 x 9, staggered (base L - 7, landing L)')
    draw_swatch(draw, lx, 219, STAIR_COL, 'your existing 7-wide step-1 stair (dashed) and road entry', dashed=True)

    # Decisions
    draw.text((lx, 248), 'Layout decisions', font=font(11, True), fill=INK)
    lines = [
        (OPEN_COL, 'OPEN 1  North front x 4,200..4,206: your 7-wide step-1 stair and road entry stay open.'),
        (CLOSED_COL, 'CLOSED  Back gap x 4,194..4,200: closed by wall x 4,187..4,204 overlapping its neighbours.'),
        (INK, '        Back wall at L 168, z -7,477..-7,475: solid, no stairs.'),
    ]
    yy = 264
    for colour, line in lines:
        draw.text((lx, yy), line, font=font(10, colour != INK), fill=colour)
        yy += 15

    # Height rule
    ty = 316
    draw.text((lx, ty), 'Height rule for a terrace at top block L:', font=font(10, True), fill=INK)
    rule = [
        '  wall / corner: base L - 6, chain top L + 2;  terrace stair: base L - 7, landing L, chain top L + 2',
        '  wall-top stair: 5 stairs + fill, rows z upper - 5..upper - 1, cells y lower L + 2..lower L + 6',
        '  144: 138..146   150: 144..152   156: 150..158   162: 156..164   168: 162..170',
        '  Terrace stairs (7 wide, 9 deep): x 4,176..4,182 z -7,601..-7,593 (L 150), 4,218..4,224',
        '    z -7,574..-7,566 (L 156), 4,158..4,164 z -7,547..-7,539 (L 162), 4,188..4,194 z -7,520..-7,512 (L 168)',
        '  Wall-top stairs at x 4,226 and 4,156: z -7,597..-7,593, -7,570..-7,566, -7,543..-7,539, -7,516..-7,512',
    ]
    for i, text in enumerate(rule):
        draw.text((lx, ty + 17 + i * 15), text, font=font(10), fill=INK)

    # Panel 1: east ring wall at x 4,226
    draw.text((lx, 428), 'East ring wall at x 4,226: wall tops at L + 2 and 4 wall-top stairs to the back',
              font=font(12, True), fill=INK)
    draw.text((lx, 445), 'north left, back right; wall boxes base to chain top, each rise 5 stairs (orange) with fill',
              font=font(9), fill=MUTED)
    draw_section(draw, tops, pieces, lambda z: 4226, 636)

    # Panel 2: terrace fronts at x 4,195
    draw.text((lx, 668), 'Terrace section at x 4,195: a wall on every terrace and the solid back wall',
              font=font(12, True), fill=INK)
    draw.text((lx, 685), 'walls solid at rule heights; light-orange steps are the staggered kit stairs drawn at their own z',
              font=font(9), fill=MUTED)
    draw_section(draw, tops, pieces, lambda z: 4195, 898, project_stairs=True)
    draw.text((lx, 924),
              'Terrace walls span x 4,158..4,224 between the ring strips; the back wall at x 4,187..4,204 is the overlap piece.',
              font=font(10), fill=MUTED)

    # Notes card
    draw.rounded_rectangle((30, 828, 540, 982), radius=10, fill=CARD, outline=BORDER, width=1)
    notes = [
        '- Ring at rule heights: 3-wide wall, 1-wide top, 4 corners, solid back.',
        '- North row (L 144): your 2 walls + new wall x 4,164..4,181 + 2 corners.',
        '- Side strips x 4,225..4,227 and 4,155..4,157, z -7,622..-7,475.',
        '- Back row (L 168) z -7,477..-7,475: 4 walls, no stairs; x 4,187..4,204 closes the gap.',
        '- Terrace walls inside x 4,158..4,224 on steps 2-5 (base L - 6, chain top L + 2).',
        '- Stair entrances staggered: x 4,200..4,206 (yours), 4,176..4,182, 4,218..4,224,',
        '  4,158..4,164, 4,188..4,194; each rises 9 deep from base L - 7 to landing L.',
        '- Wall-top stairs: 5 stairs + fill per rise, same on east and west strips.',
        '- Counts: 43 walls, 4 corners, 4 kit stairs, 8 wall-top stairs, your entry stair.',
        '- Your corner + 4 east walls sit on this line; step-2 pair is 1 low (143).',
    ]
    y = 832
    for line in notes:
        draw.text((44, y), line, font=font(9), fill=INK)
        y += 15

    path = OUT / 'carn-dum-mound-wall-layout.png'
    img.save(path, 'PNG', optimize=True)
    print('wrote', path.relative_to(ROOT))


if __name__ == '__main__':
    main()
