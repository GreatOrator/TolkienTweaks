#!/usr/bin/env python3
"""Draws the town and village kits as one sheet: nine pieces, read from the templates in carndum/.

    python tools/carn_town_kit_view.py

writes ``docs/images/carn-dum-town-kit.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402
from carn_wall_kit_view import (BORDER, CARD, FALLBACK, HERE as ROOT, INK, INSET, MUTED, PAGE,  # noqa: E402
                                draw_piece, font)

OUT = HERE / 'docs/images/carn-dum-town-kit.png'
FOLDER = ROOT / 'src/main/resources/data/tolkienmobs/structure/carndum'
W, H = 1280, 1010

PIECES = [
    ('carn_town_house_a', 'A house', '20 x 19 x 19, from orcs/orc_hut'),
    ('carn_town_house_b', 'A smaller house', '15 x 14 x 20, from orcs/orc_hall_2'),
    ('carn_town_hut', 'A hut or tent', '13 x 12 x 14, from orcs/orc_tent'),
    ('carn_town_hall', 'The town hall', '35 x 34 x 22, from orcs/orc_hall'),
    ('carn_town_well', 'The well', '12 x 11 x 14, from micheldelving/well'),
    ('carn_village_farm', 'The village farm', '16 x 16 x 28, from orcs/orc_farm'),
    ('carn_village_tower', 'The village watchtower', '12 x 22 x 13, from orcs/orc_tower'),
    ('carn_barrow', 'The barrow', '27 x 20 x 25, from key_structures/tombom'),
    ('carn_dum_farmhouse', 'The farmhouse', '20 x 20 x 27, the owner\'s own piece'),
]


def read(name):
    blocks, size = gb.blocks_from_template(gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes()))
    return blocks, size


def main():
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), "Carn Dum — the town and village kits", font=font(27, True), fill=INK)
    draw.text((30, 58), 'Nine pieces the pack already had, swapped into Angmar\'s materials: mountain and iron '
               'stone, dark stone, Fangorn oak. Nothing is placed in a world.', font=font(13), fill=MUTED)

    card_w, card_h = 396, 288
    for index, (name, title, note) in enumerate(PIECES):
        col, row = index % 3, index // 3
        x0 = 30 + col * (card_w + 22)
        y0 = 96 + row * (card_h + 16)
        blocks, size = read(name)
        draw.rounded_rectangle((x0, y0, x0 + card_w, y0 + card_h), radius=10, fill=CARD, outline=BORDER, width=1)
        draw.text((x0 + 14, y0 + 10), title, font=font(15, True), fill=INK)
        draw.text((x0 + 14, y0 + 31), note, font=font(10), fill=MUTED)
        art = draw_piece(blocks, size, card_w - 24, card_h - 82)
        img.paste(art, (x0 + 12, y0 + 52), art)
        draw.text((x0 + 14, y0 + card_h - 20), '%d blocks, %d x %d x %d' % (len(blocks), size[0], size[1], size[2]),
                  font=font(10), fill=MUTED)

    draw.text((30, H - 26), 'Isometric, one cell a block; walls, bars, fences and torches drawn as the posts they '
              'are, slabs as half a course. Colours are hand-picked for the mod\'s stone.', font=font(11), fill=MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
