#!/usr/bin/env python3
"""Draws the wall kit as one sheet, so the gatehouse, the runs, the corner and the two towers can be seen.

Read from the five templates in `carndum/`, one cell a block, in isometric: walls as the posts they are,
slabs as half a course, stairs as a step, bars as the thin bars they are. Colours are hand-picked for the
mod's stone, because the pack's own art is not read here.

    python tools/carn_wall_kit_view.py

writes ``docs/images/carn-dum-wall-kit.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402
from michel_street_pieces import COS30, View, box, post, quad, shade, stair  # noqa: E402

FOLDER = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE / 'docs/images/carn-dum-wall-kit.png'

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INSET = (243, 234, 217)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
RULE = (226, 218, 203)
W, H = 1280, 940

COLOURS = {
    'cobbled_mountain_stone': (120, 118, 112),
    'wall_cobbled_mountain_stone': (110, 108, 102),
    'slab_cobbled_mountain_stone': (115, 113, 107),
    'stairs_cobbled_mountain_stone': (117, 115, 109),
    'mossy_cobbled_mountain_stone': (100, 114, 96),
    'mountain_stone': (134, 132, 126),
    'slab_mountain_stone': (128, 126, 120),
    'iron_stone_bricks': (94, 98, 104),
    'cracked_iron_stone_bricks': (86, 90, 96),
    'chiseled_iron_stone_bricks': (108, 112, 118),
    'stairs_iron_stone_bricks': (90, 94, 100),
    'slab_iron_stone_bricks': (99, 103, 109),
    'dark_stone_bricks': (70, 74, 80),
    'stairs_dark_stone_bricks': (66, 70, 76),
    'morguliron_bars': (84, 88, 94),
    'planks_fangornoak': (152, 128, 94),
    'stairs_fangornoak': (146, 122, 88),
    'slab_fangornoak': (148, 124, 90),
    'log_fangornoak': (118, 96, 68),
    'fence_fangornoak': (140, 116, 84),
    'black_wool': (44, 44, 48),
    'beacon': (200, 232, 232),
    'glowstone': (238, 218, 140),
    'glass': (204, 222, 222),
    'bedrock': (72, 72, 72),
    'torch': (206, 162, 90),
    'wall_torch_fangornoak': (206, 162, 90),
}
FALLBACK = (160, 150, 140)


def colour_of(name):
    return COLOURS.get(name.split(':', 1)[-1], FALLBACK)


def font(size, bold=False):
    names = ["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"]
    names += ["arialbd.ttf", "arial.ttf", "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"]
    for name in names:
        for root in ("C:/Windows/Fonts/", "/usr/share/fonts/truetype/", ""):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def read(name):
    blocks, size = gb.blocks_from_template(gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes()))
    return blocks, size


def draw_piece(blocks, size, area_w, area_h, scale_cap=None):
    wide, tall, deep = size
    span = wide + deep
    fit = min(area_w / ((span + 1) * COS30), area_h / ((span + 1) * 0.5 + tall + 1))
    scale = fit * 2
    if scale_cap:
        scale = min(scale, scale_cap * 2)
    hw, hh = scale * COS30, scale * 0.5
    low_x, high_x = -deep * hw, wide * hw
    low_y, high_y = -tall * scale, (wide + deep) * hh
    left = (area_w * 2 - (high_x - low_x)) / 2.0 - low_x
    top = (area_h * 2 - (high_y - low_y)) / 2.0 - low_y
    view = View(scale, left, top)
    img = Image.new('RGBA', (int(area_w * 2), int(area_h * 2)), INSET + (255,))
    draw = ImageDraw.Draw(img, 'RGBA')
    for (x, y, z), state in sorted(blocks.items(), key=lambda item: (sum(item[0]), item[0][1])):
        name = state[0].split(':', 1)[-1]
        props = dict(state[1]) if len(state) > 1 else {}
        rgb = colour_of(state[0])
        if name.endswith('_slab'):
            box(draw, view, x, y, z, x + 1, y + 0.5, z + 1, rgb)
        elif name.endswith('_stairs'):
            stair(draw, view, x, y, z, rgb, props.get('facing', 'south'))
        elif name.endswith('_bars'):
            post(draw, view, x, y, z, rgb, wide=0.12)
        elif name.endswith('_fence'):
            post(draw, view, x, y, z, rgb, wide=0.25)
        elif name.endswith('_wall'):
            post(draw, view, x, y, z, rgb, wide=0.34)
        elif 'torch' in name:
            post(draw, view, x, y, z, rgb, wide=0.16)
        else:
            box(draw, view, x, y, z, x + 1, y + 1, z + 1, rgb)
    return img.resize((area_w, area_h), Image.LANCZOS)


def main():
    pieces = [
        ('carn_dum_wall_gate', 'The gatehouse', '56 x 15 x 19 — a 6-wide passage, iron bars over it, a walkway inside the wall'),
        ('carn_dum_tower', 'The landmark tower', '23 x 71 x 23 — the tower for Barad Gularan, nether brick in dark stone now'),
        ('carn_dum_wall_run', 'The wall run', '18 x 15 x 6 — its crenellation turns over every six columns'),
        ('carn_dum_wall_corner', 'The corner', '18 x 15 x 18 — the run turned through a right angle'),
        ('urugarth_wall_tower', 'Urugarth\'s corner tower', '19 x 61 x 19 — the stepped tower from the Medieval wall save'),
    ]
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), "Carn Dum — the wall kit, in its own stone", font=font(27, True), fill=INK)
    draw.text((30, 58), 'Drawn from the five templates in carndum/: the gatehouse and runs from carn_dum_wall.nbt, '
               'the towers from the owner\'s landmark tower and the Medieval wall save.', font=font(13), fill=MUTED)

    cards = [(30, 96, 640, 470), (650, 96, 1250, 470),
             (30, 486, 430, 900), (440, 486, 840, 900), (850, 486, 1250, 900)]
    for (name, title, note), (x0, y0, x1, y1) in zip(pieces, cards):
        blocks, size = read(name)
        draw.rounded_rectangle((x0, y0, x1, y1), radius=10, fill=CARD, outline=BORDER, width=1)
        draw.text((x0 + 16, y0 + 12), title, font=font(16, True), fill=INK)
        draw.text((x0 + 16, y0 + 34), note, font=font(11), fill=MUTED)
        inner = (x1 - x0 - 28, y1 - y0 - 78)
        art = draw_piece(blocks, size, int(inner[0]), int(inner[1]))
        img.paste(art, (x0 + 14, y0 + 56), art)
        draw.text((x0 + 16, y1 - 20), '%d blocks' % len(blocks), font=font(11), fill=MUTED)

    draw.text((30, H - 24), 'Isometric, one block a cell; walls, bars, fences and torches are drawn as the posts '
              'they are, slabs as half a course. Nothing here is placed in a world.', font=font(11), fill=MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
