#!/usr/bin/env python3
"""Draws the three cut houses out of their templates: the four faces of each, flat, on one sheet.

Nothing here is a world: it reads `carn_house_timber_a.nbt`, `_b` and `_c` from the pack's structure folder and
draws every face from the blocks it finds, so the drawing cannot drift from the files.

Each face is the nearest block in every column seen square on - what a walker in the street sees - drawn in the
colour of its material instead of its texture, because the house is judged by its storeys, its roof and its
windows and not by its grain. One column is one block, one row is one course.

    python tools/carn_houses_view.py

writes ``docs/images/carn-houses.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402

FOLDER = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE / 'docs/images/carn-houses.png'
PIECES = (('carn_house_timber_a', 'A - the narrow house'),
          ('carn_house_timber_b', 'B - the wide house'),
          ('carn_house_timber_c', 'C - the tall house'))

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 1400, 1000
CELL = 7

PLANKS = (126, 98, 64)
LOG = (72, 56, 38)
STRIPPED = (176, 154, 120)
TRAPDOOR = (96, 74, 48)
STONE = (112, 110, 104)
SMOOTH = (146, 142, 132)
DARK = (44, 42, 46)
WINDOW = (150, 188, 200)
LIGHT = (238, 196, 108)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if key == 'glass_pane':
        return WINDOW
    if 'dark_stone' in key:
        return DARK
    if 'smooth_mountain' in key:
        return SMOOTH
    if 'cobbled_mountain' in key:
        return STONE
    if 'stripped' in key:
        return STRIPPED
    if 'log_' in key:
        return LOG
    if 'planks' in key:
        return PLANKS
    if 'trapdoor' in key or 'fence' in key or 'door' in key:
        return TRAPDOOR
    if 'stairs' in key or 'slab' in key:
        return PLANKS
    if 'lantern' in key or 'torch' in key:
        return LIGHT
    if 'button' in key or 'pressure_plate' in key or 'ladder' in key or 'barrel' in key:
        return TRAPDOOR
    return (170, 90, 170)


def font(size, bold=False):
    names = (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arialbd.ttf', 'arial.ttf', 'DejaVuSans.ttf']
    for name in names:
        for root in ('C:/Windows/Fonts/', '/usr/share/fonts/truetype/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def wrap(message, width):
    lines, line = [], ''
    for word in message.split():
        if line and len(line) + 1 + len(word) > width:
            lines.append(line)
            line = word
        else:
            line = word if not line else line + ' ' + word
    if line:
        lines.append(line)
    return lines


def read(name):
    root = gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes())
    blocks, size = gb.blocks_from_template(root)
    return blocks, size


def face(draw, blocks, size, side, left, top, cell):
    """The nearest block in every column, seen square on."""
    wide, tall, deep = size
    along = wide if side in ('north', 'south') else deep
    for y in range(tall):
        for step in range(along):
            if side in ('north', 'south'):
                levels = range(deep) if side == 'north' else range(deep - 1, -1, -1)
                pos = [(step, y, level) for level in levels]
            else:
                levels = range(wide) if side == 'west' else range(wide - 1, -1, -1)
                pos = [(level, y, step) for level in levels]
            found = next((blocks[p] for p in pos if p in blocks), None)
            if found is None:
                continue
            rgb = colour_of(found[0])
            draw.rectangle((left + step * cell, top + (tall - 1 - y) * cell,
                            left + step * cell + cell - 1, top + (tall - 1 - y) * cell + cell - 1),
                           fill=rgb)


def legend(draw):
    x = 30
    for name, rgb in (('planks_fangornoak', PLANKS), ('log_fangornoak', LOG),
                      ('slab_fangornoak', PLANKS), ('slab_dark_stone', DARK),
                      ('cobbled_mountain_stone', STONE), ('smooth_mountain_stone', SMOOTH),
                      ('glass_pane', WINDOW), ('morgul_lantern', LIGHT)):
        draw.rectangle((x, 84, x + 11, 84 + 11), fill=rgb, outline=(0, 0, 0, 0))
        text(draw, (x + 16, 82), name, 10, False, MUTED)
        x += 16 + int(draw.textlength(name, font=font(10))) + 24


def main():
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)

    text(draw, (30, 20), 'Carn Dum - three timber houses, cut from the owner\'s catalogue', 26, True)
    text(draw, (30, 54),
         'Repainted in the mod\'s own timber and stone: the dark oak roofs became dark stone, every other wood '
         'became fangorn oak, and the windows stay vanilla glass panes. Nothing is placed in a world.', 12, False, MUTED)
    legend(draw)

    y = 112
    for name, title in PIECES:
        blocks, size = read(name)
        draw.rounded_rectangle((30, y, W - 30, y + size[1] * CELL + 66), radius=10, fill=CARD, outline=BORDER)
        text(draw, (48, y + 14), title, 15, True)
        for index, line in enumerate(('carn_house_timber_' + name[-1], '%d x %d x %d, %d cells'
                                      % (size[0], size[1], size[2], len(blocks)))):
            text(draw, (48, y + 38 + index * 15), line, 10, False, MUTED)
        x = 300
        for side in ('north', 'west', 'south', 'east'):
            text(draw, (x, y + 14), side, 10, False, MUTED)
            face(draw, blocks, size, side, x, y + 32, CELL)
            x += (size[0] if side in ('north', 'south') else size[2]) * CELL + 34
        y += size[1] * CELL + 66 + 16

    for line in wrap('Say which of the three you want; the others can go. A house cut this way keeps its '
                     'footprint and its roof, and its inside is empty where the catalogue furniture was '
                     'dropped.', 150):
        text(draw, (30, y + 4), line, 11, False, MUTED)
        y += 15

    img.save(OUT)
    print('wrote %s (%d x %d)' % (OUT.relative_to(HERE), W, H))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
