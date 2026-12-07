#!/usr/bin/env python3
"""Draws `carndum/carn_barn.nbt` as it is filed: a long section, a gable section and the loft plan.

    python tools/carn_barn_view.py

writes ``docs/images/carn-dum-barn.png``. The barn is a nave with an aisle roof either side of it, so the
isometric of a piece this deep reads as a stack of slabs and hides the shape; the sections are where it reads.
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

WOOD = (156, 126, 84)
WOOD2 = (186, 148, 96)
STONE = (150, 148, 142)
STONE2 = (108, 106, 104)
HAY = (208, 178, 70)
METAL = (110, 114, 130)
LIGHT = (240, 214, 120)


def colour(name):
    n = name.split(':')[-1]
    if 'hay' in n:
        return HAY
    if 'glowstone' in n or 'torch' in n or 'lantern' in n:
        return LIGHT
    if 'iron' in n or 'hopper' in n:
        return METAL
    if any(w in n for w in ('oak', 'spruce', 'planks', 'log', 'fence', 'trapdoor', 'slab', 'button')):
        return WOOD if 'planks' in n or 'slab' in n else WOOD2
    return STONE if 'cobble' in n else STONE2


def view(blocks, cell, w, h, cell_px=17):
    img = Image.new('RGB', (w * cell_px + 8, h * cell_px + 8), v.PAGE)
    d = ImageDraw.Draw(img)
    for a in range(w):
        for b in range(h):
            s = blocks.get(cell(a, b))
            if not s:
                continue
            x = 4 + a * cell_px
            y = 4 + (h - 1 - b) * cell_px
            d.rectangle([x, y, x + cell_px - 1, y + cell_px - 1], fill=colour(s[0]),
                        outline=(84, 80, 72))
    return img


def main():
    blocks, size = gb.blocks_from_template(gb.read_nbt(PIECE.read_bytes()))
    W, H, D = size
    long_side = view(blocks, lambda a, b: (a, b, 8), W, H)
    gable = view(blocks, lambda a, b: (14, b, a), D, H)
    loft = view(blocks, lambda a, b: (a, 5, b), W, D)

    panels = ((long_side, 'long section at z 8: nave, aisle roofs, loft at 5'),
              (gable, 'gable at x 14: aisle, nave, gable to 17'),
              (loft, 'plan at course 5: the loft floor'))
    tally = 30 + sum(p[0].width + 44 for p in panels)
    tall = 92 + max(p[0].height for p in panels) + 76
    img = Image.new('RGB', (tally, tall), v.PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), 'Carn Dum - the barn', font=v.font(27, True), fill=v.INK)
    draw.text((30, 58), '%d by %d by %d, %d blocks, the owner\'s build trimmed to its walls and swapped into '
                        'Angmar\'s stone and Fangorn oak.' % (W, H, D, len(blocks)),
              font=v.font(13), fill=v.MUTED)
    x = 30
    for art, label in panels:
        img.paste(art, (x, 92))
        draw.text((x, 92 + art.height + 6), label, font=v.font(11), fill=v.MUTED)
        x += art.width + 44
    draw.text((30, tall - 22), 'One cell a block. Stone, andesite and diorite are mountain stone, cobble is '
                               'cobbled mountain stone, stone brick is iron stone brick, oak and spruce are '
                               'Fangorn oak; the builder\'s hay hoist is trimmed off with the hooks on it.',
              font=v.font(11), fill=v.MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))


if __name__ == '__main__':
    main()
