#!/usr/bin/env python3
"""Draws the brazier post in isometric, so it can be judged before it is committed.

**The bone row that was here is gone:** row 12 is the owner's own pile now, drawn by `tools/carn_bone_pile.py`. The
chain post is not here either: the owner built that one by hand and it is cut and drawn by `tools/carn_chain_post.py`.

Read from the template in `carndum/`, one cell a block, from above and to one side. A light plate is drawn under the
piece so it can be read standing on the ground; the plate is not part of any piece. The campfire is drawn as a low
bowl of logs with its flame.

    python tools/carn_small_pieces_view.py

writes ``docs/images/carn-small-pieces-concept.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402
from michel_street_pieces import COS30, View, box, post  # noqa: E402

FOLDER = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE / 'docs/images/carn-small-pieces-concept.png'

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INSET = (247, 243, 235)
GROUND = (216, 210, 198)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 760, 660

COLOURS = {
    'cobbled_dark_stone': (112, 106, 120),
    'morguliron_bars': (92, 96, 102),
    'campfire_mirkwood': (108, 84, 62),
    'hopper': (110, 112, 118),
    'bone_block': (196, 184, 154),
    'skeleton_skull': (238, 234, 222),
}
FALLBACK = (150, 146, 150)
FLAME = (86, 208, 200)
FLAME_HOT = (168, 240, 226)


def colour_of(name):
    return COLOURS.get(name.split(':', 1)[-1], FALLBACK)


def font(size, bold=False):
    names = ["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"]
    names += ["arialbd.ttf", "arial.ttf"]
    for name in names:
        for root in ("C:/Windows/Fonts/", ""):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def read(name):
    return gb.blocks_from_template(gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes()))


def render(blocks, size, area_w, area_h, ground=True):
    wide, tall, deep = size
    span = wide + deep
    fit = min(area_w / ((span + 3) * COS30), area_h / ((span + 3) * 0.5 + tall + 2))
    scale = fit * 2
    hw, hh = scale * COS30, scale * 0.5
    low_x, high_x = -deep * hw, wide * hw
    low_y, high_y = -tall * scale, (wide + deep) * hh
    left = (area_w * 2 - (high_x - low_x)) / 2.0 - low_x
    top = (area_h * 2 - (high_y - low_y)) / 2.0 - low_y
    view = View(scale, left, top)
    img = Image.new('RGBA', (int(area_w * 2), int(area_h * 2)), INSET + (255,))
    draw = ImageDraw.Draw(img, 'RGBA')

    if ground:
        box(draw, view, -1, -1, -1, wide + 1, 0, deep + 1, GROUND)

    for (x, y, z), state in sorted(blocks.items(), key=lambda item: (sum(item[0]), item[0][1])):
        name = state[0].split(':', 1)[-1]
        rgb = colour_of(state[0])
        if name == 'campfire_mirkwood':
            box(draw, view, x, y, z, x + 1, y + 0.45, z + 1, rgb)
            box(draw, view, x + 0.2, y + 0.45, z + 0.2, x + 0.8, y + 0.7, z + 0.8, FLAME)
            box(draw, view, x + 0.35, y + 0.7, z + 0.35, x + 0.65, y + 1.0, z + 0.65, FLAME_HOT)
        elif name == 'hopper':
            box(draw, view, x, y + 0.15, z, x + 1, y + 1, z + 1, rgb)
            box(draw, view, x + 0.22, y, z + 0.22, x + 0.78, y + 0.15, z + 0.78, rgb)
        elif name == 'skeleton_skull':
            box(draw, view, x + 0.12, y, z + 0.12, x + 0.88, y + 0.82, z + 0.88, rgb)
        elif name.endswith('_bars'):
            post(draw, view, x, y, z, rgb, wide=0.12)
        else:
            box(draw, view, x, y, z, x + 1, y + 1, z + 1, rgb)
    return img.resize((area_w, area_h), Image.LANCZOS)


PIECES = (
    ('carn_brazier_post', 'The brazier post',
     '1 by 4 by 1, 4 blocks',
     ['A cobbled dark stone foot on the paving.',
      'One block of morguliron bars as the shaft.',
      'A hopper for the bowl, its funnel down on the',
      'shaft - the owner\'s change.',
      'The new mirkwood campfire in it: lit, never',
      'spreading, a green flame from its own texture.'],
     ['Its embers are the mirkwood flame particle,',
      'the same green the torches burn.']),
)

CARDS = ((30, 96, 730, 610),)


def main():
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 20), 'Carn Dum - the brazier post, before it is committed', font=font(25, True), fill=INK)
    draw.text((30, 54), 'Drawn from the template in carndum/, one cell a block, isometric. The pale plate under it is '
                        'not part of it.', font=font(12), fill=MUTED)

    for (name, title, note, lines, decision), (x0, y0, x1, y1) in zip(PIECES, CARDS):
        blocks, size = read(name)
        draw.rounded_rectangle((x0, y0, x1, y1), radius=10, fill=CARD, outline=BORDER, width=1)
        draw.text((x0 + 16, y0 + 12), title, font=font(16, True), fill=INK)
        draw.text((x0 + 16, y0 + 34), note, font=font(11), fill=MUTED)
        area_w, area_h = x1 - x0 - 32, 300
        art = render(blocks, size, area_w, area_h)
        img.paste(art, (x0 + 16, y0 + 58), art)
        y = y0 + 370
        draw.line([(x0 + 16, y - 8), (x1 - 16, y - 8)], fill=BORDER, width=1)
        for line in lines:
            draw.text((x0 + 16, y), line, font=font(11), fill=INK)
            y += 16
        y += 6
        for line in decision:
            draw.text((x0 + 16, y), line, font=font(10), fill=MUTED)
            y += 14

    draw.text((30, H - 26), 'Nothing here is placed in a world. The template is written and not committed; the plate '
                            'and the campfire flame are the drawing\'s own.', font=font(11), fill=MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
