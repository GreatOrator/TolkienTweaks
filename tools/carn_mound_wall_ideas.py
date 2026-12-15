#!/usr/bin/env python3
"""Draws five ideas for wall placement round imlad Balchorth's mound, over the Chapter 2 ground.

Each picture has a plan view (north up, one block three pixels) and a north-south section at
x 4,210 with the terrace levels and the wall/corner/stair boxes drawn at their real heights.

    python tools/carn_mound_wall_ideas.py
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools'))
import grab_build as gb  # noqa: E402

SAVE = str(ROOT / 'run/saves/Chapter 2')
OUT = ROOT / 'docs/images'
X0, X1 = 4105, 4245
Z0, Z1 = -7648, -7420
Y0, Y1 = 132, 176
S = 3
W, H = 1500, 1000
FONT = "C:/Windows/Fonts/consola.ttf"
BOLD = "C:/Windows/Fonts/consolab.ttf"
PAGE = (247, 244, 237)
INK = (38, 38, 40)
MUTED = (112, 108, 100)
CARD = (252, 250, 244)
BORDER = (218, 212, 198)
WALL_COL = (64, 100, 142)
CORNER_COL = (32, 132, 124)
STAIR_COL = (218, 128, 40)

GROUND_OK = {'grass_block', 'dirt', 'stone', 'deepslate', 'gravel', 'coarse_dirt', 'podzol',
             'bedrock', 'water', 'sand', 'clay', 'cobblestone', 'mossy_cobblestone'}
SKIP = {'short_grass', 'tall_grass', 'fern', 'dead_bush', 'rockpile', 'flower_brambles', 'moss_patch',
        'structure_block'}
STOPS = [(140, (226, 231, 217)), (144, (234, 225, 198)), (150, (238, 212, 168)),
         (156, (232, 193, 145)), (162, (223, 171, 120)), (168, (210, 148, 98)),
         (172, (196, 127, 84))]


def font(size, bold=False):
    try:
        return ImageFont.truetype(BOLD if bold else FONT, size)
    except OSError:
        return ImageFont.truetype(FONT, size)


def short(s):
    return s[0].split(':', 1)[-1]


def ground_colour(h):
    if h <= STOPS[0][0]:
        return STOPS[0][1]
    for (h0, c0), (h1, c1) in zip(STOPS, STOPS[1:]):
        if h <= h1:
            t = (h - h0) / float(h1 - h0)
            return tuple(int(c0[i] + (c1[i] - c0[i]) * t) for i in range(3))
    return STOPS[-1][1]


def load_heights():
    world, size, low = gb.blocks_from_world(SAVE, 'tolkienmobs:arda', (X0, Y0, Z0), (X1, Y1, Z1))
    tops = {}
    for (x, y, z), s in world.items():
        n = short(s)
        if n in SKIP or n not in GROUND_OK:
            continue
        if y > tops.get((x, z), -999):
            tops[(x, z)] = y
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            h = tops.get((x, z), 140)
            if z <= -7620 and 4178 <= x <= 4230:
                h = 140
            if -7619 <= z <= -7603 and 4195 <= x <= 4210 and h < 144:
                h = 144
            if h < 140:
                h = 140
            tops[(x, z)] = h
    return tops


def front_line(L, F):
    """One 52-wide front: corner at the west, stair, then two wall runs."""
    return [
        ('corner', 4170, 4178, F - 3, F + 5, L - 6, L + 2, False),
        ('stair', 4179, 4185, F - 9, F - 1, L - 7, L + 2, False),
        ('wall', 4186, 4203, F - 3, F - 1, L - 6, L + 2, False),
        ('wall', 4204, 4221, F - 3, F - 1, L - 6, L + 2, False),
    ]


TIERS = [(144, -7619), (150, -7592), (156, -7565), (162, -7538), (168, -7511)]


def idea_a():
    pieces = []
    for L, F in TIERS:
        pieces += front_line(L, F)
    return pieces


def keep_ring():
    """Top terrace keep: 54 x 36, corners 9, 6 runs, base 162, chain top 170."""
    p = [
        ('corner', 4167, 4175, -7514, -7506, 162, 170, False),
        ('corner', 4212, 4220, -7514, -7506, 162, 170, False),
        ('corner', 4167, 4175, -7487, -7479, 162, 170, False),
        ('corner', 4212, 4220, -7487, -7479, 162, 170, False),
        ('wall', 4176, 4193, -7514, -7512, 162, 170, False),
        ('wall', 4194, 4211, -7514, -7512, 162, 170, False),
        ('wall', 4176, 4193, -7481, -7479, 162, 170, False),
        ('wall', 4194, 4211, -7481, -7479, 162, 170, False),
        ('wall', 4167, 4169, -7505, -7488, 162, 170, False),
        ('wall', 4218, 4220, -7505, -7488, 162, 170, False),
        ('stair', 4190, 4196, -7520, -7512, 161, 170, True),
    ]
    return p


def bailey(north=True):
    """Foot curtain 126 x 180 on the Chapter 2 140 shelf: corners 9, runs 18, base 140, chain top 148."""
    bx0, bx1, bz0, bz1 = 4111, 4236, -7622, -7443
    pieces = [
        ('corner', bx0, bx0 + 8, bz0, bz0 + 8, 140, 148, False),
        ('corner', bx1 - 8, bx1, bz0, bz0 + 8, 140, 148, False),
        ('corner', bx0, bx0 + 8, bz1 - 8, bz1, 140, 148, False),
        ('corner', bx1 - 8, bx1, bz1 - 8, bz1, 140, 148, False),
    ]
    if north:
        for k in range(6):
            pieces.append(('wall', bx0 + 9 + 18 * k, bx0 + 26 + 18 * k, bz0, bz0 + 2, 140, 148, False))
    for k in range(6):
        pieces.append(('wall', bx0 + 9 + 18 * k, bx0 + 26 + 18 * k, bz1 - 2, bz1, 140, 148, False))
    for k in range(9):
        z = bz0 + 9 + 18 * k
        pieces.append(('wall', bx0, bx0 + 2, z, z + 17, 140, 148, False))
        pieces.append(('wall', bx1 - 2, bx1, z, z + 17, 140, 148, False))
    return pieces


def idea_c():
    return bailey(north=True)


def idea_d():
    return bailey(north=True) + keep_ring()


def idea_e():
    return bailey(north=False)


def idea_da():
    """Idea D (outer bailey + top keep) plus Idea A fronts on the steps, stairs offset in a zigzag.

    Outer bailey 115 x 180 on the 140 shelf (x 4122..4236, z -7622..-7443), base 138, chain top 146.
    Its north side is the step-1 front, with the step-1 stair cut into it at x 4203..4209.
    South side has a 7-wide postern gap at x 4185..4191.
    Steps 2-4 use 52-wide fronts with stairs at 4179, 4215 and 4170 (centres 4182, 4218, 4173).
    Step 5 is the top keep ring 54 x 36, base 162, chain top 170, stair dashed at 4205..4211.
    """
    bx0, bx1, bz0, bz1 = 4122, 4236, -7622, -7443
    p = [
        ('corner', bx0, bx0 + 8, bz0, bz0 + 8, 138, 146, False),
        ('corner', bx1 - 8, bx1, bz0, bz0 + 8, 138, 146, False),
        ('corner', bx0, bx0 + 8, bz1 - 8, bz1, 138, 146, False),
        ('corner', bx1 - 8, bx1, bz1 - 8, bz1, 138, 146, False),
    ]
    # north side between corners x 4131..4227 = 4 runs + stair + 1 run
    for k in range(4):
        p.append(('wall', 4131 + 18 * k, 4148 + 18 * k, bz0, bz0 + 2, 138, 146, False))
    p.append(('stair', 4203, 4209, -7628, -7620, 137, 146, False))
    p.append(('wall', 4210, 4227, bz0, bz0 + 2, 138, 146, False))
    # south side: 3 runs + 7-wide gap + 2 runs
    for k in range(3):
        p.append(('wall', 4131 + 18 * k, 4148 + 18 * k, bz1 - 2, bz1, 138, 146, False))
    for k in range(2):
        p.append(('wall', 4192 + 18 * k, 4209 + 18 * k, bz1 - 2, bz1, 138, 146, False))
    # west and east sides: 9 runs each
    for k in range(9):
        z = bz0 + 9 + 18 * k
        p.append(('wall', bx0, bx0 + 2, z, z + 17, 138, 146, False))
        p.append(('wall', bx1 - 2, bx1, z, z + 17, 138, 146, False))
    # step 2 (L 150): corner west, stair 4179..4185 (centre 4182)
    L, F = 150, -7592
    p += [
        ('corner', 4170, 4178, F - 3, F + 5, L - 6, L + 2, False),
        ('stair', 4179, 4185, F - 9, F - 1, L - 7, L + 2, False),
        ('wall', 4186, 4203, F - 3, F - 1, L - 6, L + 2, False),
        ('wall', 4204, 4221, F - 3, F - 1, L - 6, L + 2, False),
    ]
    # step 3 (L 156): corner west, stair 4215..4221 (centre 4218)
    L, F = 156, -7565
    p += [
        ('corner', 4170, 4178, F - 3, F + 5, L - 6, L + 2, False),
        ('stair', 4215, 4221, F - 9, F - 1, L - 7, L + 2, False),
        ('wall', 4179, 4196, F - 3, F - 1, L - 6, L + 2, False),
        ('wall', 4197, 4214, F - 3, F - 1, L - 6, L + 2, False),
    ]
    # step 4 (L 162): stair 4170..4176 (centre 4173), corner east
    L, F = 162, -7538
    p += [
        ('corner', 4213, 4221, F - 3, F + 5, L - 6, L + 2, False),
        ('stair', 4170, 4176, F - 9, F - 1, L - 7, L + 2, False),
        ('wall', 4177, 4194, F - 3, F - 1, L - 6, L + 2, False),
        ('wall', 4195, 4212, F - 3, F - 1, L - 6, L + 2, False),
    ]
    # step 5 keep ring (L 168), stair 4205..4211 (centre 4208)
    for piece in keep_ring():
        if piece[0] == 'stair':
            p.append(('stair', 4205, 4211, -7520, -7512, 161, 170, True))
        else:
            p.append(piece)
    return p


def draw_plan(img, draw, tops, pieces, route=None):
    card = (30, 104, 540, 822)
    draw.rounded_rectangle(card, radius=10, fill=CARD, outline=BORDER, width=1)
    px0, pz0 = 64, 122
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            colour = ground_colour(tops[(x, z)])
            draw.rectangle([px0 + (x - X0) * S, pz0 + (z - Z0) * S,
                            px0 + (x - X0) * S + S - 1, pz0 + (z - Z0) * S + S - 1], fill=colour)
    # piece boxes on their own layer
    over = Image.new('RGBA', img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(over)
    colours = {'wall': WALL_COL, 'corner': CORNER_COL, 'stair': STAIR_COL}
    letters = {'wall': 'W', 'corner': 'C', 'stair': 'S'}
    for kind, x0, x1, z0, z1, y0, y1, dashed in pieces:
        r = [px0 + (x0 - X0) * S, pz0 + (z0 - Z0) * S, px0 + (x1 - X0 + 1) * S - 1, pz0 + (z1 - Z0 + 1) * S - 1]
        col = colours[kind]
        if dashed:
            od.rectangle(r, outline=col + (255,), width=2)
        else:
            od.rectangle(r, fill=col + (205,), outline=(25, 25, 25, 255), width=1)
            w, h = r[2] - r[0], r[3] - r[1]
            if w >= 16 and h >= 16:
                f = font(12 if w >= 24 else 10, True)
                tw = od.textlength(letters[kind], font=f)
                od.text(((r[0] + r[2]) / 2 - tw / 2, (r[1] + r[3]) / 2 - 7), letters[kind], font=f,
                        fill=(255, 255, 255, 240))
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
    # terrace level labels at the right of the plan
    for L, F in TIERS:
        zc = F + 13
        pz = pz0 + (zc - Z0) * S
        draw.text((px0 + (X1 - X0 + 1) * S + 6, pz - 5), 'L %d' % L, font=font(10, True), fill=INK)
    if route:
        pts = [(px0 + (xc - X0) * S + S / 2, pz0 + (zc - Z0) * S + S / 2) for xc, zc in route]
        for (xa, ya), (xb, yb) in zip(pts, pts[1:]):
            steps = int(max(abs(xb - xa), abs(yb - ya)) / 7) + 1
            for i in range(steps + 1):
                t = i / float(steps)
                dx, dy = xa + (xb - xa) * t, ya + (yb - ya) * t
                draw.ellipse([dx - 1.5, dy - 1.5, dx + 1.5, dy + 1.5], fill=(150, 60, 30))
        for i, (cx, cy) in enumerate(pts):
            draw.ellipse([cx - 9, cy - 9, cx + 9, cy + 9], fill=(252, 250, 244), outline=STAIR_COL, width=2)
            label = str(i + 1)
            f = font(11, True)
            tw = draw.textlength(label, font=f)
            draw.text((cx - tw / 2, cy - 7), label, font=f, fill=(120, 62, 12))
    return draw


def draw_section(img, draw, tops, pieces, title, note):
    SX, BOT = 650, 892
    HS, VS = 2.2, 6.0
    YMIN = 136

    def sx(z):
        return SX + (z - Z0) * HS

    def sy(y):
        return BOT - (y - YMIN) * VS

    for z in range(Z0, Z1):
        h = tops.get((4210, z), 140)
        draw.rectangle([sx(z), sy(h + 1), sx(z + 1) - 1, BOT], fill=(214, 206, 188))
    # level lines
    f9 = font(9)
    for L in (140, 144, 150, 156, 162, 168):
        py = sy(L)
        for xx in range(int(SX), int(sx(Z1)), 6):
            draw.line([(xx, py), (xx + 3, py)], fill=(140, 128, 112), width=1)
        draw.text((SX - 30, py - 5), str(L), font=f9, fill=MUTED)
    # piece boxes where they cross x 4210
    colours = {'wall': WALL_COL, 'corner': CORNER_COL, 'stair': STAIR_COL}
    for kind, x0, x1, z0, z1, y0, y1, dashed in pieces:
        if not (x0 <= 4210 <= x1):
            continue
        r = [sx(z0), sy(y1 + 1), sx(z1 + 1) - 1, sy(y0)]
        col = colours[kind]
        if dashed:
            continue
        draw.rectangle(r, fill=col, outline=(25, 25, 25), width=1)
    draw.text((SX, 432), title, font=font(13, True), fill=INK)
    draw.text((SX, 452), 'north left, south right; pieces drawn at their own z and height', font=f9, fill=MUTED)
    for zv in range(-7640, -7419, 20):
        draw.text((sx(zv) - 14, BOT + 8), str(zv), font=f9, fill=MUTED)
    draw.text((SX, 934), note, font=font(10), fill=MUTED)


def draw_legend(draw, pieces):
    lx, ly = 588, 108
    draw.text((lx, ly), 'Key', font=font(12, True), fill=INK)
    f10 = font(10)
    swatches = [('wall', 'wall run  18 x 9 x 3'), ('corner', 'corner  9 x 9 x 9'),
                ('stair', 'stair  7 x 10 x 9  (9 deep)')]
    colours = {'wall': WALL_COL, 'corner': CORNER_COL, 'stair': STAIR_COL}
    for i, (kind, label) in enumerate(swatches):
        y = ly + 22 + i * 20
        draw.rectangle([lx, y, lx + 16, y + 13], fill=colours[kind], outline=(25, 25, 25))
        draw.text((lx + 24, y), label, font=f10, fill=INK)
    draw.text((lx + 24, ly + 82), 'dashed outline = optional stair / opening', font=font(9), fill=MUTED)
    ty = ly + 106
    draw.text((lx, ty), 'Height rule for a terrace at top block L:', font=font(10, True), fill=INK)
    lines = [
        '  wall / corner:  base L - 6,  chain top L + 2',
        '  stair:          base L - 7,  landing L, chain L + 2',
        '  road:           deck L,  kerb L + 1',
    ]
    for i, text in enumerate(lines):
        draw.text((lx, ty + 17 + i * 15), text, font=f10, fill=INK)
    ty2 = ty + 72
    draw.text((lx, ty2), 'Per terrace (L):   wall base..chain / stair base..chain', font=font(9), fill=MUTED)
    for i, (L, F) in enumerate(TIERS):
        draw.text((lx, ty2 + 16 + i * 14),
                  '%d:  wall %d..%d   stair %d..%d' % (L, L - 6, L + 2, L - 7, L + 2), font=f10, fill=INK)


def build(tops, name, title, subtitle, pieces, notes, section_title, section_note, route=None):
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 16), 'imlad Balchorth  -  wall ideas round the mound', font=font(22, True), fill=INK)
    draw.text((30, 48), title, font=font(16, True), fill=INK)
    draw.text((30, 74), subtitle, font=font(10), fill=MUTED)
    draw = draw_plan(img, draw, tops, pieces, route=route)
    draw.rounded_rectangle((560, 96, 1470, 982), radius=10, fill=CARD, outline=BORDER, width=1)
    draw_legend(draw, pieces)
    draw_section(img, draw, tops, pieces, section_title, section_note)
    y = 834
    draw.rounded_rectangle((30, 830, 540, 982), radius=10, fill=CARD, outline=BORDER, width=1)
    for line in notes:
        draw.text((44, y), line, font=font(10), fill=INK)
        y += 17
    path = OUT / ('carn-dum-mound-walls-%s.png' % name)
    img.save(path, 'PNG', optimize=True)
    print('wrote', path.relative_to(ROOT))


def main():
    tops = load_heights()
    build(tops, 'a', 'Idea A  -  Tiered front walls (the ziggurat citadel)',
          'One wall line and stair on every terrace front; tops 2 courses over each terrace level.',
          idea_a(),
          ['- 5 fronts, each 52 wide: corner 9 + stair 7 + wall 18 + wall 18 = 52.',
           '- 5 corners, 5 stairs, 10 walls = 20 pieces.',
           '- Bases and tops follow L on each step; stairs line up in one flight.',
           '- Above the 140 shelf step 1 shows 5 full courses + chain; steps 2-5',
           '  show 7 full courses + chain over the terrace below.',
           '- Corners turn 9 back along the west edge of each step.'],
          'Section at x 4,210: five wall lines, each chain top 2 above its terrace',
          'chain rows 146, 152, 158, 164, 170')
    build(tops, 'b', 'Idea B  -  Walled crown on the top terrace',
          'Only the top step (L 168) is walled, as a keep round the hall; lower tiers stay open.',
          keep_ring(),
          ['- Top step only (L 168): ring 54 x 36, base 162, chain top 170.',
           '- 4 corners + 6 walls = 10 pieces.',
           '- Fit: 2 walls on front and back, 1 wall on each side; top platform',
           '  in the save is about 58 x 38.',
           '- Entry: the 7-wide stair at the front needs a break in the ring',
           '  (dashed box).'],
          'Section at x 4,210: keep ring on the top terrace, chain top 170',
          'ring front z -7,514..-7,512 and back z -7,481..-7,479')
    build(tops, 'c', 'Idea C  -  Outer bailey wall at the mound foot',
          'A closed curtain on the 140 shelf round the Chapter 2 mound, 126 x 180.',
          idea_c(),
          ['- Closed curtain 126 x 180 on the 140 shelf: 4 corners + 30 walls = 34 pieces.',
           '- Base 140, chain top 148: 7 full courses + chain over the shelf.',
           '- Chapter 2 foot spans x ~4,120..4,234 and z -7,620..-7,443, so the',
           '  wall sits out on flat ground (not on the wide west slope).',
           '- A 90 x 162 curtain (4 corners + 24 walls) fits the newer 92 x 165',
           '  mound footprint (x 4,150..4,241, z -7,622..-7,457).',
           '- Base 138 gives chain top 146, the same skyline as your step-1 wall.',
           '- No gate piece: enter by a 7-wide break or keep the north line as your',
           '  stair gateway.'],
          'Section at x 4,210: foot curtain north and south, chain top 148',
          'north wall z -7,622..-7,620 and back wall z -7,445..-7,443')
    build(tops, 'd', 'Idea D  -  Concentric fortress: outer bailey plus top keep',
          'Idea C plus Idea B: a walled bailey at the foot and a walled keep on top.',
          idea_d(),
          ['- Outer bailey (Idea C) + top keep (Idea B) = 44 pieces (34 + 10).',
           '- Shelf curtain 126 x 180: base 140, chain top 148.',
           '- Top keep ring 54 x 36: base 162, chain top 170.',
           '- Reads from the town: ring wall, bailey wall, stepped earth, keep.',
           '- Adds banners/towers/braziers at corners and stair heads later.'],
          'Section at x 4,210: bailey wall top 148, keep wall top 170',
          'outer wall at z -7,622..-7,620 and z -7,445..-7,443; keep as Idea B')
    build(tops, 'e', 'Idea E  -  Flank and back curtain (open to the north)',
          'Idea C without the north runs: walls down the west and east edges and across the back.',
          idea_e(),
          ['- U-shaped curtain on the shelf: 4 corners + 24 walls = 28 pieces.',
           '- Same 126 x 180 line as Idea C on the Chapter 2 shelf, open on the north.',
           '- Base 140, chain top 148; corners close the north ends of the flanks.',
           '- Leaves the front steps open; hides the side and back falls.',
           '- Lighter than Idea C and keeps the north view of the terraces.'],
          'Section at x 4,210: back wall only (north side open), chain top 148',
          'back wall at z -7,445..-7,443; no north wall')
    da = idea_da()
    stairs = sorted([pc for pc in da if pc[0] == 'stair'], key=lambda pc: pc[3])
    route = [((pc[1] + pc[2]) / 2.0, (pc[3] + pc[4]) / 2.0) for pc in stairs]
    build(tops, 'da', 'Idea D + A  -  Concentric fortress with tiered fronts and offset stairs',
          'Outer bailey and top keep (D), a wall line and stair on every step (A); stairs zigzag side to side.',
          da,
          ['- Idea D (outer bailey + top keep) with Idea A fronts on the steps.',
           '- Outer bailey 115 x 180 on the 140 shelf, base 138, chain top 146:',
           '  its north side is the step-1 front, with the stair cut into it.',
           '- 4 corners + 28 walls + 1 stair = 33 pieces; 7-wide south postern gap.',
           '- Step 2 stair 4179..4185; step 3 4215..4221; step 4 4170..4176.',
           '- Step 5 is the keep ring 54 x 36 (base 162, top 170), stair 4205..4211.',
           '- Stair centres 4206, 4182, 4218, 4173, 4208: E, W, E, W, E.',
           '- 40 walls, 11 corners, 4 stairs (+1 keep stair) = 55 pieces (+1).'],
          'Section at x 4,210: bailey, three inner fronts and the keep ring',
          'chain tops 146 (L144), 152 (L150), 158 (L156), 164 (L162), 170 (L168)',
          route=route)


if __name__ == '__main__':
    main()
