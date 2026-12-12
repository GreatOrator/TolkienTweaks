#!/usr/bin/env python3
"""Cuts the owner's tower crown into the mod's own blocks, writes it, and draws it.

The owner's command block is the design, kept as it was run: it lays a 9 by 9 floor, a floor border, a ring of merlons
one course above it, a slab on every merlon but the four corners, a cobbled deepslate wall on each corner, and an iron
bar on top of each of the four. The commands are the source and are read in order, exactly as the game would run them.

**One command is drawn a second way.** The floor border was `fill ~1 ~-2 ~1 ~9 ~-2 ~9 polished_blackstone_bricks
outline`, and that box is one course tall, so every cell of it is on the edge and `outline` takes the whole plate: the
deepslate tile floor came out one colour. The border is four runs here instead - the two long sides and the two short
ones - so the tile field shows inside it. Everything else is the owner's own.

**It is cut into the mod's own blocks:** deepslate tiles are dark stone bricks, the slab is the dark stone brick slab,
polished blackstone brick is smooth dark stone, the cobbled deepslate wall is the cobbled dark stone wall, and the bars
are morguliron bars.

    python tools/carn_tower_crown.py            # cut, repaint and draw into docs/images/carn-tower-crown.png
    python tools/carn_tower_crown.py --write    # also write the template into carndum/
"""
import argparse
import collections
import pathlib
import re
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-tower-crown.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

NAME = 'carn_tower_crown'

# The owner's 41 commands, in the order the gadget runs them, with the one floor border drawn as four runs.
COMMANDS = """fill 1 -2 1 9 -2 9 minecraft:deepslate_tiles
fill 1 -2 1 9 -2 1 minecraft:polished_blackstone_bricks
fill 1 -2 9 9 -2 9 minecraft:polished_blackstone_bricks
fill 1 -2 2 1 -2 8 minecraft:polished_blackstone_bricks
fill 9 -2 2 9 -2 8 minecraft:polished_blackstone_bricks
fill 1 -1 1 9 -1 9 minecraft:polished_blackstone_bricks outline
fill 2 -1 2 8 -1 8 minecraft:air
fill 2 -1 1 8 -1 9 minecraft:air replace minecraft:polished_blackstone_bricks
fill 1 -1 2 9 -1 8 minecraft:air replace minecraft:polished_blackstone_bricks
setblock 1 -1 1 minecraft:polished_blackstone_bricks
setblock 3 -1 1 minecraft:polished_blackstone_bricks
setblock 5 -1 1 minecraft:polished_blackstone_bricks
setblock 7 -1 1 minecraft:polished_blackstone_bricks
setblock 9 -1 1 minecraft:polished_blackstone_bricks
setblock 1 -1 9 minecraft:polished_blackstone_bricks
setblock 3 -1 9 minecraft:polished_blackstone_bricks
setblock 5 -1 9 minecraft:polished_blackstone_bricks
setblock 7 -1 9 minecraft:polished_blackstone_bricks
setblock 9 -1 9 minecraft:polished_blackstone_bricks
setblock 1 -1 3 minecraft:polished_blackstone_bricks
setblock 1 -1 5 minecraft:polished_blackstone_bricks
setblock 1 -1 7 minecraft:polished_blackstone_bricks
setblock 9 -1 3 minecraft:polished_blackstone_bricks
setblock 9 -1 5 minecraft:polished_blackstone_bricks
setblock 9 -1 7 minecraft:polished_blackstone_bricks
setblock 3 0 1 minecraft:deepslate_tile_slab[type=bottom]
setblock 5 0 1 minecraft:deepslate_tile_slab[type=bottom]
setblock 7 0 1 minecraft:deepslate_tile_slab[type=bottom]
setblock 3 0 9 minecraft:deepslate_tile_slab[type=bottom]
setblock 5 0 9 minecraft:deepslate_tile_slab[type=bottom]
setblock 7 0 9 minecraft:deepslate_tile_slab[type=bottom]
setblock 1 0 3 minecraft:deepslate_tile_slab[type=bottom]
setblock 1 0 5 minecraft:deepslate_tile_slab[type=bottom]
setblock 1 0 7 minecraft:deepslate_tile_slab[type=bottom]
setblock 9 0 3 minecraft:deepslate_tile_slab[type=bottom]
setblock 9 0 5 minecraft:deepslate_tile_slab[type=bottom]
setblock 9 0 7 minecraft:deepslate_tile_slab[type=bottom]
setblock 1 0 1 minecraft:cobbled_deepslate_wall
setblock 9 0 1 minecraft:cobbled_deepslate_wall
setblock 1 0 9 minecraft:cobbled_deepslate_wall
setblock 9 0 9 minecraft:cobbled_deepslate_wall
setblock 1 1 1 minecraft:iron_bars
setblock 9 1 1 minecraft:iron_bars
setblock 1 1 9 minecraft:iron_bars
setblock 9 1 9 minecraft:iron_bars"""

SWAP = {
    'minecraft:deepslate_tiles': 'tolkienmobs:dark_stone_bricks',
    'minecraft:deepslate_tile_slab[type=bottom]': 'tolkienmobs:slab_dark_stone_bricks',
    'minecraft:polished_blackstone_bricks': 'tolkienmobs:smooth_dark_stone',
    'minecraft:cobbled_deepslate_wall': 'tolkienmobs:wall_cobbled_dark_stone',
    'minecraft:iron_bars': 'tolkienmobs:morguliron_bars',
}
KEPT = {'minecraft:air'}


def build():
    """The commands run in order on a 9 by 9 by 4 box, shifted so its low corner is 0, 0, 0."""
    grid = {}
    for line in COMMANDS.splitlines():
        words = line.split()
        if words[0] == 'fill':
            x1, y1, z1, x2, y2, z2 = (int(v) for v in words[1:7])
            block = words[7]
            mode = words[8] if len(words) > 8 else ''
            target = words[9] if len(words) > 9 else ''
            for x in range(min(x1, x2), max(x1, x2) + 1):
                for y in range(min(y1, y2), max(y1, y2) + 1):
                    for z in range(min(z1, z2), max(z1, z2) + 1):
                        rim = (x in (min(x1, x2), max(x1, x2)) or y in (min(y1, y2), max(y1, y2))
                               or z in (min(z1, z2), max(z1, z2)))
                        if mode == 'outline' and not rim:
                            continue
                        if mode == 'replace' and grid.get((x, y, z)) != target:
                            continue
                        if block == 'minecraft:air':
                            grid.pop((x, y, z), None)
                        else:
                            grid[(x, y, z)] = block
        elif words[0] == 'setblock':
            grid[(int(words[1]), int(words[2]), int(words[3]))] = words[4]
    low = tuple(min(pos[axis] for pos in grid) for axis in range(3))
    high = tuple(max(pos[axis] for pos in grid) for axis in range(3))
    size = tuple(high[axis] - low[axis] + 1 for axis in range(3))
    cells = {tuple(pos[axis] - low[axis] for axis in range(3)): (SWAP.get(name, name), ())
             for pos, name in grid.items()}
    return cells, size


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)

COLOURS = {
    'dark_stone_bricks': (74, 68, 86), 'slab_dark_stone_bricks': (96, 90, 108),
    'smooth_dark_stone': (120, 112, 124), 'wall_cobbled_dark_stone': (104, 98, 112),
    'morguliron_bars': (176, 184, 190),
}


def colour(name):
    key = name.split(':', 1)[-1]
    return COLOURS.get(key, (110, 106, 112))


def font(size, bold=False):
    for name in (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arial.ttf']:
        for root in ('C:/Windows/Fonts/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the template into carndum/')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    cells, size = build()
    kinds = collections.Counter(state[0] for state in cells.values())
    print('%-16s %d x %d x %d  %4d blocks' % (NAME, size[0], size[1], size[2], len(cells)))
    for block, count in kinds.most_common():
        print('   %-40s %d' % (block, count))

    registered = set()
    for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
        registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))

    scale = 22
    img = Image.new('RGB', (1180, 470), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 18), "Carn Dum - the tower crown, cut from the owner's command block", 22, True)
    text(draw, (30, 48), '9 by 9 by 4: a dark stone brick floor inside a smooth dark stone border, 16 merlons with '
                         'slab caps, and a wall and a bar on each corner.', 11, False, MUTED)
    draw.rounded_rectangle((30, 76, 1150, 450), radius=10, fill=CARD, outline=BORDER)

    top = 110
    for y in range(size[1]):
        for x in range(size[0]):
            found = next((cells[(x, y, z)] for z in range(size[2]) if (x, y, z) in cells), None)
            if found:
                draw.rectangle((60 + x * scale, top + (size[1] - 1 - y) * scale,
                                60 + x * scale + scale - 1, top + (size[1] - 1 - y) * scale + scale - 1),
                               fill=colour(found[0]))
    side = 60 + size[0] * scale + 40
    for y in range(size[1]):
        for z in range(size[2]):
            found = next((cells[(x, y, z)] for x in range(size[0]) if (x, y, z) in cells), None)
            if found:
                draw.rectangle((side + z * scale, top + (size[1] - 1 - y) * scale,
                                side + z * scale + scale - 1, top + (size[1] - 1 - y) * scale + scale - 1),
                               fill=colour(found[0]))
    plan = side + size[2] * scale + 50
    text(draw, (plan, top - 6), 'seen from above', 11, True, MUTED)
    for z in range(size[2]):
        for x in range(size[0]):
            found = next((cells[(x, y, z)] for y in range(size[1] - 1, -1, -1) if (x, y, z) in cells), None)
            if found:
                draw.rectangle((plan + x * scale, top + 16 + z * scale,
                                plan + x * scale + scale - 1, top + 16 + z * scale + scale - 1),
                               fill=colour(found[0]))

    text(draw, (60, 330), '  '.join('%s x%d' % (kind.split(':', 1)[-1], count)
                                    for kind, count in kinds.most_common(7)), 10, False, MUTED)
    text(draw, (60, 350), 'the front face, the side, and the crown from above; the tile field is 49 of the 81 floor '
                          'cells', 10, False, MUTED)
    text(draw, (60, 370), 'the border is four runs here, because one outline fill on a one-course box takes the whole '
                          'plate', 10, False, MUTED)
    text(draw, (60, 400), 'one piece stands on each 9 by 9 tower top, and its merlons are its own parapet', 10,
         False, MUTED)

    img.save(OUT)
    print('wrote', OUT)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        gb.write_tile(cells, (0, 0, 0), size, path, False)
        root = gb.read_nbt(path.read_bytes())
        names = {gb.state_of(entry)[0] for entry in root['palette']}
        for block in sorted(names):
            if block in KEPT:
                continue
            if not (block.startswith('tolkienmobs:') and block.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, block))
        print('wrote %s, %d blocks, %d states' % (path.name, len(root['blocks']), len(names)))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
