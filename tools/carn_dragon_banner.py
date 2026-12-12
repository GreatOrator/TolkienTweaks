#!/usr/bin/env python3
"""Writes the Carn Dum dragon banner and draws its cloth.

The owner's command is the design, kept as it was written:

    give @p minecraft:red_banner[banner_patterns=[{"pattern":"minecraft:straight_cross","color":"yellow"},
        {"pattern":"minecraft:bricks","color":"red"},{"pattern":"minecraft:flower","color":"blue"},
        {"pattern":"minecraft:flower","color":"yellow"},{"pattern":"minecraft:border","color":"yellow"},
        {"pattern":"minecraft:triangle_top","color":"red"}]]

**It is one banner block.** A banner draws two blocks tall from the one block it stands in, and the six patterns live
in the block's own data under the `patterns` key, which is where a placed banner keeps them. `carn_dragon_standard`,
row 8, is the pole and the wings; this is the cloth that hangs on it.

**Two flowers sit in the list, and the second hides the first.** Both use the same pattern, so the yellow flower is
laid over every cell the blue one covers, and the blue never shows in a world. The reading below draws it as the game
would: the blue is under the yellow and no cell is left blue. If the blue is meant to show, one of the two flowers has
to give way to a shape the other does not cover.

    python tools/carn_dragon_banner.py              # draw it into docs/images/carn-dragon-banner.png
    python tools/carn_dragon_banner.py --write      # draw it, and write carn_dragon_banner.nbt

The shapes here are a reading of the six names, 20 by 40 pixels each, not the game's own textures: the order and the
colours can be checked before the block is written. The block and its data are the command's own.

A standing banner needs a solid block under it, so the piece is laid on a wall's top or a ledge. A wall banner hangs
from the face of a block instead; that is the same cloth with a facing, and one line in the game.
"""
import argparse
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-dragon-banner.png'
NAME = 'carn_dragon_banner'

BLOCK = 'minecraft:red_banner'
PATTERNS = [
    ('minecraft:straight_cross', 'yellow'),
    ('minecraft:bricks', 'red'),
    ('minecraft:flower', 'blue'),
    ('minecraft:flower', 'yellow'),
    ('minecraft:border', 'yellow'),
    ('minecraft:triangle_top', 'red'),
]

DYE = {
    'white': (249, 255, 254), 'orange': (249, 128, 29), 'magenta': (199, 78, 189),
    'light_blue': (58, 179, 218), 'yellow': (254, 216, 61), 'lime': (128, 199, 31),
    'pink': (243, 139, 170), 'gray': (71, 79, 82), 'light_gray': (157, 157, 151),
    'cyan': (22, 156, 156), 'purple': (137, 50, 184), 'blue': (60, 68, 170),
    'brown': (131, 84, 50), 'green': (94, 124, 22), 'red': (176, 46, 38), 'black': (29, 29, 33),
}
CLOTH_W, CLOTH_H = 20, 40


def mask(name):
    """The cells one pattern covers, as a set of (x, y) on a 20 by 40 cloth."""
    cells = set()
    key = name.split(':', 1)[-1]
    if key == 'border':
        for x in range(CLOTH_W):
            cells |= {(x, 0), (x, CLOTH_H - 1)}
        for y in range(CLOTH_H):
            cells |= {(0, y), (CLOTH_W - 1, y)}
    elif key == 'straight_cross':
        for y in range(CLOTH_H):
            for x in range(8, 12):
                cells.add((x, y))
        for y in range(17, 23):
            for x in range(CLOTH_W):
                cells.add((x, y))
    elif key == 'bricks':
        for y in range(CLOTH_H):
            if y % 4 == 0:
                for x in range(CLOTH_W):
                    cells.add((x, y))
                continue
            offset = 0 if (y // 4) % 2 == 0 else 4
            for x in range(CLOTH_W):
                if (x + offset) % 8 == 0:
                    cells.add((x, y))
    elif key == 'flower':
        for y in range(CLOTH_H):
            for x in range(CLOTH_W):
                if abs(x - 9.5) + abs(y - 19.5) <= 3.0:
                    cells.add((x, y))
        for dx, dy in ((0, -7), (0, 7), (-6, 0), (6, 0)):
            cx, cy = 9.5 + dx, 19.5 + dy
            for y in range(CLOTH_H):
                for x in range(CLOTH_W):
                    if abs(x - cx) + abs(y - cy) <= 2.0:
                        cells.add((x, y))
    elif key == 'triangle_top':
        for y in range(CLOTH_H // 2):
            half = int((y + 1) * (CLOTH_W / 2) / (CLOTH_H / 2))
            for x in range(int(9.5 - half), int(9.5 + half) + 1):
                if 0 <= x < CLOTH_W:
                    cells.add((x, y))
    elif key == 'rhombus':
        cx, cy, rx, ry = 9.5, 19.5, 7.0, 12.5
        for y in range(CLOTH_H):
            for x in range(CLOTH_W):
                if abs(x - cx) / rx + abs(y - cy) / ry <= 1.0:
                    cells.add((x, y))
    elif key == 'circle':
        cx, cy, r = 9.5, 19.5, 8.5
        for y in range(CLOTH_H):
            for x in range(CLOTH_W):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    cells.add((x, y))
    elif key == 'triangle_bottom':
        for y in range(CLOTH_H // 2, CLOTH_H):
            half = int((y - CLOTH_H // 2) * (CLOTH_W / 2) / (CLOTH_H / 2)) + 1
            for x in range(int(9.5 - half) + 1, int(9.5 + half)):
                if 0 <= x < CLOTH_W:
                    cells.add((x, y))
    elif key == 'stripe_bottom':
        for y in range(CLOTH_H - 8, CLOTH_H):
            for x in range(CLOTH_W):
                cells.add((x, y))
    elif key == 'creeper':
        for y in range(14, 17):
            for x in list(range(5, 8)) + list(range(12, 15)):
                cells.add((x, y))
        for y in range(19, 24):
            for x in range(6, 14):
                if 9 <= x <= 10 and y <= 21:
                    continue
                cells.add((x, y))
        for y in range(24, 27):
            for x in (6, 7, 12, 13):
                cells.add((x, y))
    else:
        raise SystemExit('no reading of pattern %r' % name)
    return cells


def cloth(layers=None):
    """The red field with every pattern of `layers` (all by default) laid over it."""
    cells = {}
    for y in range(CLOTH_H):
        for x in range(CLOTH_W):
            cells[(x, y)] = DYE['red']
    for name, colour in (PATTERNS if layers is None else layers):
        for pos in mask(name):
            cells[pos] = DYE[colour]
    return cells


def font(size, bold=False):
    names = (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arialbd.ttf', 'arial.ttf', 'DejaVuSans.ttf']
    for name in names:
        for root in ('C:/Windows/Fonts/', '/usr/share/fonts/truetype/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=(36, 33, 28)):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def swatch(draw, cells, left, top, size):
    for (x, y), rgb in cells.items():
        draw.rectangle((left + x * size, top + y * size, left + (x + 1) * size - 1,
                        top + (y + 1) * size - 1), fill=rgb)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='also write the template')
    parser.add_argument('--out', default=str(OUT), help='the picture to write')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    page = (250, 246, 238)
    card = (255, 255, 255)
    border = (228, 219, 203)
    muted = (122, 114, 101)
    ink = (36, 33, 28)
    img = Image.new('RGB', (1020, 660), page)
    draw = ImageDraw.Draw(img)

    text(draw, (30, 20), "Carn Dum - the dragon banner, one block and the owner's six patterns", 24, True)
    text(draw, (30, 54), 'Applied in order, the last on top: straight cross, bricks, flower, flower, border, '
                         'triangle top.', 12, False, muted)

    draw.rounded_rectangle((30, 92, 330, 620), radius=10, fill=card, outline=border)
    text(draw, (46, 106), 'The cloth, as the six lay it', 15, True)
    text(draw, (46, 128), 'A reading of the pattern list, 20 by 40 pixels.', 10, False, muted)
    swatch(draw, cloth(), 76, 168, 10)
    text(draw, (60, 600), 'one banner block, two blocks tall in the world', 10, False, muted)

    draw.rounded_rectangle((344, 92, 990, 620), radius=10, fill=card, outline=border)
    text(draw, (360, 106), 'Each pattern in turn', 15, True)
    text(draw, (360, 128), 'Yellow carries the cross and the border; red is the bricks and the top triangle.',
         10, False, muted)
    for index, (name, colour) in enumerate(PATTERNS):
        left = 372 + (index % 3) * 206
        top = 164 + (index // 3) * 216
        text(draw, (left, top), '%d. %s' % (index + 1, name.split(':', 1)[1].replace('_', ' ')), 11, True)
        text(draw, (left, top + 16), colour, 9, False, muted)
        swatch(draw, cloth(PATTERNS[:index + 1]), left, top + 32, 4)

    text(draw, (30, 634),
         'The block is minecraft:red_banner with its patterns under the patterns key: %s.'
         % ', '.join('%s %s' % (n.split(':', 1)[1], c) for n, c in PATTERNS),
         10, False, muted)

    img.save(args.out)
    print('wrote %s' % args.out)
    print('block: %s, %d patterns' % (BLOCK, len(PATTERNS)))

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        cells = {(0, 0, 0): (BLOCK, (('rotation', '0'),))}
        patterns = gb.NbtList(10, [
            {'pattern': name, 'color': colour} for name, colour in PATTERNS
        ])
        nbt = {(0, 0, 0): {'patterns': patterns}}
        gb.write_tile(cells, (0, 0, 0), (1, 1, 1), path, False, nbt)
        root = gb.read_nbt(path.read_bytes())
        entry = root['blocks'][0]
        carried = entry.get('nbt') or {}
        patterns = carried.get('patterns') or []
        if len(patterns) != len(PATTERNS):
            raise SystemExit('%s came back with %d patterns' % (path.name, len(patterns)))
        print('wrote %s, %d block, size %s, %d patterns' % (path.name, len(root['blocks']), root['size'],
                                                           len(patterns)))
        for one in patterns:
            print('   %s %s' % (one['pattern'], one['color']))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
