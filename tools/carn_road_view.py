#!/usr/bin/env python3
"""Draws the road tiles out of their templates: five plans, a section and the stair in profile.

Nothing here is a world: it reads the five files in `carndum` the way a structure block would and draws
the cells it finds, so the sheet cannot drift from the pieces.

    the plans    are the road at row 0 seen from above, with the kerb of row 1 drawn in its lighter slab
                 colour. A cell with no block is left as the page, and a dashed edge marks the side a
                 tile is open on, where the next tile continues the road.
    the section  is the straight cut across its 10, one column a block, with the ground it stands on.
    the stair    is carn_road_steps seen along the road: five risers and the kerb cap over each tread.

    python tools/carn_road_view.py

writes ``docs/images/carn-road-tiles.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402

FOLDER = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE / 'docs/images/carn-road-tiles.png'

TILES = [
    ('carn_road_straight', 'straight', '10 x 16', {'n', 's'}),
    ('carn_road_corner', 'corner', '10 x 10', {'w', 'n'}),
    ('carn_road_t', 'T junction', '16 x 16', {'n', 's', 'e'}),
    ('carn_road_cross', 'crossing', '10 x 10', {'n', 's', 'e', 'w'}),
    ('carn_road_steps', 'steps', '10 x 6', {'n', 's'}),
]

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
VOID = (238, 233, 222)
GROUND = (198, 186, 164)

COBBLE = (98, 98, 93)
WORN = (152, 152, 140)
DRAIN = (58, 58, 56)
KERB = (205, 205, 191)
STEP = (128, 128, 120)
MOSS = (108, 124, 96)
W, H = 1280, 900


def shade(rgb, factor):
    return tuple(max(0, min(255, int(round(c * factor)))) for c in rgb)


def font(size, bold=False):
    names = ["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"]
    names += ["arialbd.ttf", "arial.ttf", "DejaVuSans.ttf"]
    for name in names:
        for root in ("C:/Windows/Fonts/", "/usr/share/fonts/truetype/", ""):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def card(draw, box, title, note):
    draw.rounded_rectangle(box, radius=10, fill=CARD, outline=BORDER, width=1)
    text(draw, (box[0] + 16, box[1] + 12), title, 15, True)
    text(draw, (box[0] + 16, box[1] + 34), note, 11, False, MUTED)


def read(name):
    root = gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes())
    blocks, size = gb.blocks_from_template(root)
    return blocks, size


def colour_of(name):
    key = name.split(':', 1)[-1]
    if key == 'slab_cobbled_mountain_stone':
        return KERB
    if key.startswith('stairs'):
        return STEP
    if 'mossy' in key:
        return MOSS
    if key == 'smooth_mountain_stone':
        return DRAIN
    if key == 'mountain_stone':
        return WORN
    return COBBLE


def plan(draw, blocks, size, x0, y0, cell, opens):
    width, depth = size[0], size[2]
    for z in range(depth):
        for x in range(width):
            state = blocks.get((x, 0, z))
            left, top = x0 + x * cell, y0 + z * cell
            box = (left, top, left + cell - 1, top + cell - 1)
            if state is None:
                draw.rectangle(box, fill=VOID)
                continue
            rgb = colour_of(state[0])
            if (x, 1, z) in blocks:
                rgb = KERB
            elif size[1] > 2:
                top = max(y for y in range(size[1]) if (x, y, z) in blocks)
                rgb = shade(rgb, 0.86 + 0.045 * top)
            draw.rectangle(box, fill=rgb, outline=shade(rgb, 0.55))
    draw.rectangle((x0, y0, x0 + width * cell, y0 + depth * cell), outline=shade(INK, 1.4), width=1)
    # a dashed edge on each open side: the road runs on through it
    for side in opens:
        if side == 'n':
            line = [(x0, y0), (x0 + width * cell, y0)]
        elif side == 's':
            line = [(x0, y0 + depth * cell), (x0 + width * cell, y0 + depth * cell)]
        elif side == 'w':
            line = [(x0, y0), (x0, y0 + depth * cell)]
        else:
            line = [(x0 + width * cell, y0), (x0 + width * cell, y0 + depth * cell)]
        (ax, ay), (bx, by) = line
        steps = 8
        for i in range(steps):
            if i % 2:
                continue
            t0, t1 = i / steps, (i + 1) / steps
            draw.line([(ax + (bx - ax) * t0, ay + (by - ay) * t0),
                       (ax + (bx - ax) * t1, ay + (by - ay) * t1)], fill=MUTED, width=2)


def main():
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 22), "Carn Dum - the road tiles, the owner's version", 26, True)
    text(draw, (30, 56),
         'Drawn from the five files in Carn Dum\'s folder. They are the owner\'s, cut back out of the Mod Test '
         'world on 12 December 2026. One course of road at row 0, the kerb at row 1. A dashed edge is a side '
         'the road runs on through.', 12, False, MUTED)

    cells = [13, 14, 13, 14, 14]
    x = 30
    for (name, title, note, opens), cell in zip(TILES, cells):
        blocks, size = read(name)
        box = (x, 90, x + 232, 424)
        card(draw, box, title, '%s, %d cells' % (note, len(blocks)))
        width = size[0] * cell
        depth = size[2] * cell
        px = box[0] + (232 - width) // 2
        py = box[1] + 62 + max(0, (200 - depth) // 2)
        plan(draw, blocks, size, px, py, cell, opens)
        text(draw, (box[0] + 16, 396), 'open: ' + ', '.join(sorted(opens)), 11, False, MUTED)
        x += 244

    # ---- section and stair ---------------------------------------------------------------------
    card(draw, (30, 440, 700, 880), 'Section - the straight, cut across its 10',
         'One column a block. Row 0 is the road on the drawing\'s ground, row 1 the kerb.')
    blocks, size = read('carn_road_straight')
    cell = 44
    sx, sy = 70, 540
    for gx in range(10):
        state = blocks.get((gx, 0, 8))
        rgb = colour_of(state[0]) if state else COBBLE
        left = sx + gx * cell
        draw.rectangle((left, sy + cell, left + cell - 1, sy + 2 * cell - 1), fill=GROUND,
                       outline=shade(GROUND, 0.8))
        draw.rectangle((left, sy, left + cell - 1, sy + cell - 1), fill=rgb, outline=shade(rgb, 0.6))
        if (gx, 1, 8) in blocks:
            draw.rectangle((left, sy + cell // 2, left + cell - 1, sy + cell - 1), fill=KERB,
                           outline=shade(KERB, 0.6))
    draw.line([(sx - 12, sy + 2 * cell), (sx + 10 * cell + 12, sy + 2 * cell)], fill=shade(INK, 1.5), width=2)
    text(draw, (sx - 12, sy - 22), 'kerb, row 1', 11, False, MUTED)
    text(draw, (sx + 4 * cell, sy - 22), 'worn track', 11, False, MUTED)
    text(draw, (sx, sy + 2 * cell + 12), 'ground', 11, False, MUTED)
    text(draw, (sx, sy + 2 * cell + 40),
         'The tile replaces the ground\'s top block, so the walk sits at the ground\'s own height and the '
         'kerb is one half-course above it.', 11, False, MUTED)

    card(draw, (720, 440, 1250, 880), 'The stair in profile - five risers',
         'carn_road_steps seen along the road: each row a solid course, the kerb one above the tread.')
    blocks, size = read('carn_road_steps')
    cell = 30
    ox, oy = 760, 540
    for z in range(size[2]):
        top = None
        for y in range(size[1]):
            if (0, y, z) in blocks:
                top = y
        for x in range(10):
            for y in range(size[1]):
                if (x, y, z) not in blocks:
                    continue
                rgb = colour_of(blocks[(x, y, z)][0])
                left = ox + z * cell
                t = oy + (size[1] - 1 - y) * cell
                draw.rectangle((left, t, left + cell - 1, t + cell - 1),
                               fill=shade(rgb, 0.86) if x not in (0, 9) else rgb,
                               outline=shade(rgb, 0.58))
    draw.line([(ox - 10, oy + size[1] * cell), (ox + 6 * cell + 10, oy + size[1] * cell)],
              fill=shade(INK, 1.5), width=2)
    for z in range(6):
        text(draw, (ox + z * cell + 4, oy + size[1] * cell + 8), 'z %d' % z, 10, False, MUTED)
    text(draw, (ox, oy - 26), 'the fall runs north to south, one course a row', 11, False, MUTED)

    for n, (label, rgb) in enumerate((('road', COBBLE), ('worn track', WORN), ('drain', DRAIN),
                                      ('kerb cap', KERB), ('step', STEP), ('mossy cobble', MOSS),
                                      ('ground', GROUND))):
        lx, ly = 1010 + (n % 2) * 110, 600 + (n // 2) * 28
        draw.rectangle((lx, ly, lx + 12, ly + 12), fill=rgb, outline=shade(rgb, 0.6))
        text(draw, (lx + 18, ly), label, 11, False, MUTED)

    text(draw, (30, H - 26),
         'The kerb is now a slab with a stair inside it, the paving is mottled with mossy cobble, and the '
         'crossing carries its kerb round all four corners. Nothing is placed in a world yet.', 11, False, MUTED)

    img.save(OUT)
    print('wrote %s  (%d x %d)' % (OUT.relative_to(HERE), W, H))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
