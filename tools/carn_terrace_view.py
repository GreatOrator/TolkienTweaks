#!/usr/bin/env python3
"""Draws `carndum/carn_terrace_wall.nbt` and `carndum/carn_terrace_stair.nbt` as one sheet.

    python tools/carn_terrace_view.py

writes ``docs/images/carn-dum-terrace.png``: the wall front on and in the round, the stair in the round,
and a section through a terrace it holds - the panel that says the wall is sunk by its step rather than
built nine courses high on flat ground.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import carn_wall_kit_view as v  # noqa: E402
import grab_build as gb  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-terrace.png'
FOLDER = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
W, H = 1280, 780
CELL = 26

v.COLOURS.update({
    'mossy_iron_stone_bricks': (88, 104, 88),
    'mossy_cobbled_mountain_stone': (100, 114, 96),
})


def read(name):
    return gb.blocks_from_template(gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes()))


def elevation(blocks, size, cell, paint, origin):
    """The face seen straight on, first block along z for each column."""
    left, top = origin
    for x in range(size[0]):
        for y in range(size[1]):
            state = next((blocks[(x, y, z)] for z in range(size[2]) if (x, y, z) in blocks), None)
            if state is None:
                continue
            shade = 1.0 - 0.08 * (size[1] - 1 - y) / max(1, size[1])
            colour = tuple(int(channel * shade) for channel in v.colour_of(state[0]))
            paint.rectangle([left + x * cell, top + (size[1] - 1 - y) * cell,
                             left + (x + 1) * cell - 1, top + (size[1] - y) * cell - 1], fill=colour)
    return left + size[0] * cell


def dimension(paint, x0, x1, y, text):
    paint.line([x0, y, x1, y], fill=v.MUTED)
    paint.line([x0, y - 4, x0, y + 4], fill=v.MUTED)
    paint.line([x1, y - 4, x1, y + 4], fill=v.MUTED)
    paint.text(((x0 + x1) / 2 - len(text) * 2.6, y - 16), text, font=v.font(10), fill=v.MUTED)


def section(paint, blocks, size, left, cell):
    """A cut across the wall, sunk three: lower ground left, upper ground and a house right."""
    ground = 665
    bottom = ground + 3 * cell
    top = bottom - size[1] * cell
    wall_x0 = left + 110
    upper_x = wall_x0 + size[2] * cell
    right = left + 548
    paint.rectangle([left, ground, wall_x0, 694], fill=(206, 196, 174))
    paint.rectangle([left, ground, wall_x0, ground + 3], fill=(112, 104, 86))
    paint.rectangle([upper_x, top, right, 694], fill=(233, 228, 216))
    paint.rectangle([upper_x, top, right, top + 3], fill=(112, 104, 86))
    for z in range(size[2]):
        for y in range(size[1]):
            state = blocks.get((9, y, z))
            if state is None:
                continue
            paint.rectangle([wall_x0 + z * cell, bottom - (y + 1) * cell,
                             wall_x0 + (z + 1) * cell - 1, bottom - y * cell - 1],
                            fill=v.colour_of(state[0]))
    house = upper_x + 70
    paint.rectangle([house, top - 6 * cell, house + 12 * cell, top], fill=(122, 102, 78))
    paint.polygon([(house - cell, top - 6 * cell), (house + 6 * cell, top - 9 * cell),
                   (house + 13 * cell, top - 6 * cell)], fill=(90, 86, 82))

    paint.text((left + 16, ground + 12), 'lower ground', font=v.font(10), fill=v.MUTED)
    paint.text((upper_x + 16, ground + 12), 'upper ground', font=v.font(10), fill=v.MUTED)
    paint.text((left + 14, top - 74), 'six courses show, three are buried', font=v.font(10), fill=v.INK)
    paint.line([left + 14, top - 46, wall_x0 - 2, top + 14], fill=v.MUTED)
    paint.text((left + 14, top - 106), "the coping is the terrace's level", font=v.font(10), fill=v.INK)
    paint.line([left + 186, top - 100, wall_x0 - 2, top + 2], fill=v.MUTED)
    paint.text((house + 12 * cell + 18, top - 26), 'a house on the terrace', font=v.font(10), fill=v.INK)


def main():
    wall_blocks, wall_size = read('carn_terrace_wall')
    stair_blocks, stair_size = read('carn_terrace_stair')

    img = Image.new('RGB', (W, H), v.PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), 'Carn Dum — the terrace wall and its stair', font=v.font(27, True), fill=v.INK)
    draw.text((30, 58), 'Filed as carndum/carn_terrace_wall.nbt (%d cells) and '
               'carn_terrace_stair.nbt (%d cells), in Angmar\'s own stone.'
              % (len(wall_blocks), len(stair_blocks)), font=v.font(13), fill=v.MUTED)

    draw.rounded_rectangle((30, 96, 620, 430), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((44, 106), 'The wall, front on', font=v.font(15, True), fill=v.INK)
    draw.text((44, 127), '18 long, 9 high, 3 deep: plinth, face, string course, coping, pilasters every 6',
              font=v.font(10), fill=v.MUTED)
    paint = ImageDraw.Draw(img)
    right = elevation(wall_blocks, wall_size, CELL, paint, (58, 150))
    dimension(paint, 58, right, 414, '18 long')
    draw.text((44, 390), 'sunk 3 it shows 6 courses; sunk 5, four', font=v.font(10), fill=v.MUTED)

    draw.rounded_rectangle((640, 96, 1250, 430), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((654, 106), 'The wall, in the round', font=v.font(15, True), fill=v.INK)
    draw.text((654, 127), '3 deep, the coping half a course proud of the face it crowns',
              font=v.font(10), fill=v.MUTED)
    art = v.draw_piece(wall_blocks, wall_size, 540, 260)
    img.paste(art, (668, 148), art)

    draw.rounded_rectangle((30, 446, 620, 730), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((44, 456), 'The stair, in the round', font=v.font(15, True), fill=v.INK)
    draw.text((44, 477), '7 wide, 9 long, 9 up: 5 to walk, cheeks two courses above the treads',
              font=v.font(10), fill=v.MUTED)
    # the near cheek is left out of the drawing so the flight of treads can be seen
    art = v.draw_piece({p: s for p, s in stair_blocks.items() if p[0] != 6}, stair_size, 330, 200)
    img.paste(art, (150, 500), art)
    draw.text((44, 706), 'two torches, one on each cheek', font=v.font(10), fill=v.MUTED)

    draw.rounded_rectangle((640, 446, 1250, 730), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((654, 456), 'A section through the terrace', font=v.font(15, True), fill=v.INK)
    draw.text((654, 477), 'the wall is sunk by the step it holds - its plinth never shows',
              font=v.font(10), fill=v.MUTED)
    section(ImageDraw.Draw(img), wall_blocks, wall_size, 676, 9)

    draw.text((30, 746), 'Isometric, elevation and section, one cell a block. Nothing is placed in a world: '
                         'the wall is 18 by 9 by 3 and the stair 7 by 10 by 9, both read back cell for cell.',
              font=v.font(11), fill=v.MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
