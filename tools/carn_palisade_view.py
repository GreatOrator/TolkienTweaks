#!/usr/bin/env python3
"""Draws the three palisade pieces as they are filed.

    python tools/carn_palisade_view.py

writes ``docs/images/carn-dum-palisade.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402
import carn_wall_kit_view as v  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-palisade.png'
BASE = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'

PIECES = [
    ('carn_palisade_run', 'The run', '16 x 6 x 2, tiles end to end'),
    ('carn_palisade_corner', 'The corner', '8 x 6 x 8, the run turned and joined'),
    ('carn_palisade_gate', 'The gate', '16 x 6 x 2, a two-wide gate and its posts'),
]

img = Image.new('RGB', (1280, 520), v.PAGE)
draw = ImageDraw.Draw(img)
draw.text((30, 22), 'Carn Dum — Gorthwail\'s palisade', font=v.font(26, True), fill=v.INK)
draw.text((30, 56), 'Three pieces out of the mod\'s own fence, log and wall blocks: a run, a corner and a '
                    'gate. Nothing is placed in a world.', font=v.font(13), fill=v.MUTED)

for i, (name, title, note) in enumerate(PIECES):
    blocks, size = gb.blocks_from_template(gb.read_nbt((BASE / (name + '.nbt')).read_bytes()))
    x0 = 30 + i * 410
    draw.rounded_rectangle((x0, 92, x0 + 390, 460), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((x0 + 14, 102), title, font=v.font(15, True), fill=v.INK)
    draw.text((x0 + 14, 123), note, font=v.font(10), fill=v.MUTED)
    art = v.draw_piece(blocks, size, 370, 290)
    img.paste(art, (x0 + 10, 145), art)
    draw.text((x0 + 14, 438), '%d blocks, %d x %d x %d' % (len(blocks), size[0], size[1], size[2]),
              font=v.font(10), fill=v.MUTED)

draw.text((30, 480), 'Isometric, one cell a block; stakes are logs capped with slabs, the walkway behind '
                     'them planks with a fence rail.', font=v.font(11), fill=v.MUTED)
OUT.parent.mkdir(parents=True, exist_ok=True)
img.save(OUT, 'PNG', optimize=True)
print('wrote', OUT.relative_to(HERE))
