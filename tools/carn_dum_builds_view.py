#!/usr/bin/env python3
"""Draws the owner's six later builds as one sheet, read from the swapped templates in carndum/.

    python tools/carn_dum_builds_view.py

writes ``docs/images/carn-dum-additions.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import carn_wall_kit_view as wall  # noqa: E402
import grab_build as gb  # noqa: E402

OUT = HERE.parent / 'docs/images/carn-dum-additions.png'
FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
W, H = 1280, 780

# What these six stand on and in, on top of the stone and timber the wall kit already colours.
wall.COLOURS.update({
    'grass_block': (96, 122, 74),
    'dirt': (110, 86, 62),
    'coarse_dirt': (106, 82, 58),
    'gravel': (128, 122, 116),
    'farmland': (104, 78, 56),
    'dirt_path': (140, 118, 80),
    'wheat': (204, 184, 116),
    'potatoes': (108, 132, 72),
    'melon': (120, 140, 62),
    'pumpkin': (196, 132, 44),
    'hay_block': (198, 172, 88),
    'water': (78, 108, 128),
    'dark_stone': (58, 60, 66),
    'smooth_dark_stone': (64, 66, 72),
    'stairs_dark_stone_bricks': (66, 70, 76),
    'slab_dark_stone_bricks': (74, 78, 84),
    'wall_dark_stone_bricks': (66, 70, 76),
    'cracked_dark_stone_bricks': (62, 66, 72),
    'chiseled_dark_stone_bricks': (78, 82, 88),
    'mossy_iron_stone_bricks': (88, 104, 88),
    'stairs_mossy_iron_stone_bricks': (84, 100, 84),
    'slab_mossy_iron_stone_bricks': (86, 102, 86),
    'smooth_mountain_stone': (146, 144, 138),
    'stairs_mountain_stone': (130, 128, 122),
    'slab_mountain_stone': (136, 134, 128),
    'wall_mountain_stone': (124, 122, 116),
    'iron_stone': (108, 96, 90),
    'smooth_iron_stone': (114, 102, 96),
    'stairs_iron_stone': (102, 90, 84),
    'slab_iron_stone': (105, 93, 87),
    'wall_iron_stone': (100, 88, 82),
    'barrel_fangornoak': (128, 100, 68),
    'door_fangornoak': (140, 116, 82),
    'trapdoor_fangornoak': (144, 120, 86),
    'ladder_fangornoak': (150, 126, 92),
    'hardened_leaves_fangornoak': (86, 104, 72),
    'campfire': (120, 84, 56),
    'lantern': (214, 182, 108),
    'iron_chain': (100, 100, 106),
    'furnace': (110, 110, 110),
    'crafting_table': (150, 116, 70),
    'composter': (140, 110, 70),
    'anvil': (90, 90, 96),
    'chipped_anvil': (92, 92, 98),
    'cauldron': (80, 80, 86),
    'chest': (150, 116, 70),
    'white_wool': (226, 226, 222),
    'black_wool': (44, 44, 48),
    'red_wool': (152, 54, 54),
    'glass_pane': (198, 216, 216),
    'rail': (150, 146, 140),
    'vine': (76, 104, 66),
    'fern': (86, 112, 68),
    'torch_fangornoak': (206, 162, 90),
    'morguliron_bars': (84, 88, 94),
})

PIECES = [
    ('carn_dum_house', 'Aughaire\'s house', '19 x 28 x 21 — the village piece the pack had none of'),
    ('carn_dum_farmhouse_2', 'Fasach-Larran\'s farmhouse', '18 x 21 x 19 — the second Fasach\'s own steading'),
    ('carn_dum_farmhouse_3', 'The steading\'s cottage', '16 x 19 x 9 — 12-16 wide, with its own plot'),
    ('carn_dum_barn_2', 'The steading\'s barn', '26 x 10 x 15 — the cottage barn the great one is not'),
    ('carn_dum_barracks', 'Urugarth\'s barracks', '41 x 33 x 32 — the fort\'s interior, walls and yard'),
    ('carn_dum_storehouse', 'Urugarth\'s storehouse', '16 x 17 x 16 — stores, a rail and a cellar'),
]


def read(name):
    return gb.blocks_from_template(gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes()))


def main():
    img = Image.new('RGB', (W, H), wall.PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), "Carn Dum — the owner's six later builds", font=wall.font(27, True), fill=wall.INK)
    draw.text((30, 58), 'Aughaire, the two Fasachs and the inside of Urugarth, swapped into Angmar\'s stone '
               'and Fangorn oak. Nothing is placed in a world.', font=wall.font(13), fill=wall.MUTED)

    card_w, card_h = 396, 300
    for index, (name, title, note) in enumerate(PIECES):
        col, row = index % 3, index // 3
        x0 = 30 + col * (card_w + 22)
        y0 = 96 + row * (card_h + 16)
        blocks, size = read(name)
        draw.rounded_rectangle((x0, y0, x0 + card_w, y0 + card_h), radius=10, fill=wall.CARD,
                               outline=wall.BORDER, width=1)
        draw.text((x0 + 14, y0 + 10), title, font=wall.font(15, True), fill=wall.INK)
        draw.text((x0 + 14, y0 + 31), note, font=wall.font(10), fill=wall.MUTED)
        art = wall.draw_piece(blocks, size, card_w - 24, card_h - 82)
        img.paste(art, (x0 + 12, y0 + 52), art)
        draw.text((x0 + 14, y0 + card_h - 20), '%d blocks, %d x %d x %d'
                  % (len(blocks), size[0], size[1], size[2]), font=wall.font(10), fill=wall.MUTED)

    draw.text((30, H - 26), 'Isometric, one cell a block; walls, bars, fences and torches drawn as the posts '
              'they are, slabs as half a course. Colours are hand-picked for the mod\'s stone.',
              font=wall.font(11), fill=wall.MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE.parent))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
