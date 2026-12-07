#!/usr/bin/env python3
"""Draws `carndum/carn_hold_mouth.nbt` as it is filed.

    python tools/carn_hold_mouth_view.py

writes ``docs/images/carn-dum-hold-mouth.png``: the face front on - which is the view the gate has to work
from - and the same piece in the round, so the yard behind the gate is visible.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402
import carn_wall_kit_view as v  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-hold-mouth.png'
PIECE = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum/carn_hold_mouth.nbt'

v.COLOURS.update({
    'mountain_stone': (138, 138, 134), 'cobbled_mountain_stone': (122, 122, 120),
    'mossy_cobbled_mountain_stone': (104, 114, 96), 'gravel': (150, 142, 134),
    'iron_stone_bricks': (96, 90, 84), 'cracked_iron_stone_bricks': (84, 78, 72),
    'chiseled_iron_stone_bricks': (110, 102, 92), 'slab_mountain_stone': (132, 132, 128),
    'wall_mountain_stone': (128, 128, 124), 'morguliron_bars': (92, 92, 96),
    'log_fangornoak': (110, 84, 56), 'wall_torch_fangornoak': (206, 168, 92),
    'campfire': (120, 96, 66), 'barrel': (128, 100, 64), 'chest': (152, 112, 66),
})


def colour_of(state):
    return v.COLOURS.get(state[0].split(':')[-1], (150, 150, 150))


def elevation(blocks, size, cell):
    """The face seen straight on: the first block up each column, from the face side."""
    art = Image.new('RGB', (size[0] * cell, size[1] * cell), (226, 224, 216))
    paint = ImageDraw.Draw(art)
    for x in range(size[0]):
        for y in range(size[1]):
            state = next((blocks[(x, y, z)] for z in range(size[2]) if (x, y, z) in blocks), None)
            if state is None:
                continue
            shade = 1.0 - 0.10 * (size[1] - 1 - y) / max(1, size[1])
            paint.rectangle([x * cell, (size[1] - 1 - y) * cell,
                             (x + 1) * cell - 1, (size[1] - y) * cell - 1],
                            fill=tuple(int(channel * shade) for channel in colour_of(state)))
    return art


blocks, size = gb.blocks_from_template(gb.read_nbt(PIECE.read_bytes()))

img = Image.new('RGB', (1280, 700), v.PAGE)
draw = ImageDraw.Draw(img)
draw.text((30, 22), 'Carn Dum — the hold mouth', font=v.font(27, True), fill=v.INK)
draw.text((30, 58), '34 by %d by 30, %d blocks: a rock face with a six-wide gate and a yard behind it, in '
                    'Angmar\'s own stone. Nothing is placed in a world.' % (size[1], len(blocks)),
          font=v.font(13), fill=v.MUTED)

# left: the face, front on
face_card = (30, 92, 470, 420)
draw.rounded_rectangle(face_card, radius=10, fill=v.CARD, outline=v.BORDER, width=1)
draw.text((44, 102), 'The face, front on', font=v.font(15, True), fill=v.INK)
draw.text((44, 123), '34 wide, crest 13 to 18, the gate six wide and four tall',
          font=v.font(10), fill=v.MUTED)
front = elevation(blocks, size, 12)
img.paste(front, (44, 150))
draw.text((44, 392), "The recess over the gate is the gatehouse's; the portcullis is raised into it.",
          font=v.font(9), fill=v.MUTED)

# right: the piece in the round, seen from the yard's side
draw.rounded_rectangle((490, 92, 1250, 640), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
draw.text((504, 102), 'In the round, from the yard', font=v.font(15, True), fill=v.INK)
draw.text((504, 123), 'the same piece as filed; the face is the far wall, its passage through it',
          font=v.font(10), fill=v.MUTED)
art = v.draw_piece(blocks, size, 730, 500)
img.paste(art, (500, 145), art)

draw.text((30, 660), 'Isometric and elevation, one cell a block. The gate is two Fangorn posts under a '
                     'raised morguliron portcullis, in a gatehouse of iron stone brick set into the rock; '
                     'the yard is floored in cobbled mountain stone, lit by torches, with a forge behind.',
          font=v.font(11), fill=v.MUTED)
OUT.parent.mkdir(parents=True, exist_ok=True)
img.save(OUT, 'PNG', optimize=True)
print('wrote', OUT.relative_to(HERE))
