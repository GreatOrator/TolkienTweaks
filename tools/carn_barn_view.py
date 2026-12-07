#!/usr/bin/env python3
"""Draws `carndum/carn_barn.nbt` as it is filed, one cell a block.

    python tools/carn_barn_view.py

writes ``docs/images/carn-dum-barn.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402
import carn_wall_kit_view as v  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-barn.png'
PIECE = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum/carn_barn.nbt'

v.COLOURS.update({
    'planks_fangornoak': (156, 126, 84), 'stairs_fangornoak': (150, 120, 80),
    'slab_fangornoak': (152, 122, 82), 'fence_fangornoak': (140, 112, 74),
    'trapdoor_fangornoak': (146, 116, 78), 'log_fangornoak': (110, 84, 56),
    'wood_fangornoak': (104, 78, 52), 'stripped_wood_fangornoak': (168, 140, 96),
    'stripped_log_fangornoak': (168, 140, 96), 'hay_block': (196, 168, 66),
    'barrel': (128, 100, 64), 'chest': (152, 112, 66), 'lantern': (206, 168, 92),
    'iron_chain': (96, 96, 100), 'crafting_table': (150, 116, 78), 'campfire': (120, 96, 66),
    'iron_stone_bricks': (120, 118, 112), 'mossy_iron_stone_bricks': (104, 112, 98),
    'wall_mountain_stone': (132, 132, 128), 'stonecutter': (150, 148, 142),
    'smithing_table': (110, 106, 120), 'grindstone': (146, 138, 128), 'rail': (140, 120, 96),
})

blocks, size = gb.blocks_from_template(gb.read_nbt(PIECE.read_bytes()))

img = Image.new('RGB', (1280, 1000), v.PAGE)
draw = ImageDraw.Draw(img)
draw.text((30, 22), 'Carn Dum — the great barn', font=v.font(27, True), fill=v.INK)
draw.text((30, 58), '62 by 32 by 44, 15,651 blocks, from the owner\'s Barn world, in Angmar\'s stone and '
                    'Fangorn oak. Nothing is placed in a world.', font=v.font(13), fill=v.MUTED)
art = v.draw_piece(blocks, size, 1220, 850)
img.paste(art, (30, 90), art)
draw.text((30, 960), 'Isometric, one cell a block. Barriers, yard grass, flowers, leaves and carpets '
                     'are stripped; oak and spruce are Fangorn, stone brick is iron stone brick.',
          font=v.font(11), fill=v.MUTED)
OUT.parent.mkdir(parents=True, exist_ok=True)
img.save(OUT, 'PNG', optimize=True)
print('wrote', OUT.relative_to(HERE))
