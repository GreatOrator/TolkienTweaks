#!/usr/bin/env python3
"""Runs the street gallery's command sequence, adjusted to the road and the houses, and draws what it builds.

The commands started as the owner's, and three of their numbers are changed because the owner said the
length and the height were mine to set, other than the width: **the deck stays 5 wide**. What changed and why:

    the middle opening is 12 wide, not 8, so the 10-wide road passes with one block to spare each side -
    the same 12 clear the street arch gives it. The two end openings are 8 wide, so the piece is 34 long:
    8 + 3 + 12 + 3 + 8, where it was 28.

    the walk is y 9, not y 13, because the gallery joins a house's first floor and our three-storey houses
    carry that floor at y 7 to 9. The deck is y 8, the parapet y 10 and the torches y 11, so the piece is
    12 courses high, where it was 16.

Everything else is the owner's: a stair footing on each side of each pillar, a 3 by 5 pillar banded with dark
stone brick, arches springing off a stair at the shoulder with a lintel over each, a chiseled deck, a stone
brick walk with a 3-wide mountain stone strip, a parapet, a raised post at each pillar line, six torches on the
parapet and a wall torch on each pillar face.

The stone is the mod's own, the way the wall kit and the barn do it: stone brick is **iron stone brick** with
its stairs, wall and chiseled form, deepslate brick is **dark stone brick**, andesite is **mountain stone**, and
the torches are the mod's fangorn oak ones. The owner's own tools carry no mod blocks, so the swap is the one
hand that repaints them.

    python tools/carn_street_gallery.py             # draw it into docs/images/carn-street-gallery.png
    python tools/carn_street_gallery.py --write     # draw it, and write carn_street_gallery.nbt

The picture is three drawings of the same blocks: the street face, the plans at the footings and at the walk,
and a section on x 16 through the middle opening.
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
OUT = HERE.parent / 'docs/images/carn-street-gallery.png'
NAME = 'carn_street_gallery'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

# The palette the piece is written in. The commands stay vanilla; this is the hand that repaints them.
SWAP = {
    'minecraft:stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:stone_brick_stairs': 'tolkienmobs:stairs_iron_stone_bricks',
    'minecraft:chiseled_stone_bricks': 'tolkienmobs:chiseled_iron_stone_bricks',
    'minecraft:stone_brick_wall': 'tolkienmobs:wall_iron_stone_bricks',
    'minecraft:deepslate_bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:andesite': 'tolkienmobs:mountain_stone',
    'minecraft:torch': 'tolkienmobs:torch_fangornoak',
    'minecraft:wall_torch': 'tolkienmobs:wall_torch_fangornoak',
}

COMMANDS = """
# Pillar 1 (Footings, Core, and Dark Bands)
fill ~8 ~ ~ ~10 ~0 ~4 minecraft:stone_brick_stairs[facing=east]
fill ~10 ~ ~ ~10 ~0 ~4 minecraft:stone_brick_stairs[facing=west]
fill ~8 ~ ~ ~10 ~0 ~0 minecraft:stone_brick_stairs[facing=south]
fill ~8 ~ ~4 ~10 ~0 ~4 minecraft:stone_brick_stairs[facing=north]
fill ~8 ~1 ~ ~10 ~7 ~4 minecraft:stone_bricks
fill ~8 ~3 ~ ~10 ~3 ~4 minecraft:deepslate_bricks

# Pillar 2 (Footings, Core, and Dark Bands)
fill ~23 ~ ~ ~25 ~0 ~4 minecraft:stone_brick_stairs[facing=east]
fill ~25 ~ ~ ~25 ~0 ~4 minecraft:stone_brick_stairs[facing=west]
fill ~23 ~ ~ ~25 ~0 ~0 minecraft:stone_brick_stairs[facing=south]
fill ~23 ~ ~4 ~25 ~0 ~4 minecraft:stone_brick_stairs[facing=north]
fill ~23 ~1 ~ ~25 ~7 ~4 minecraft:stone_bricks
fill ~23 ~3 ~ ~25 ~3 ~4 minecraft:deepslate_bricks

# Main Deck & Trim
fill ~0 ~8 ~ ~33 ~8 ~4 minecraft:chiseled_stone_bricks
fill ~0 ~9 ~ ~33 ~9 ~4 minecraft:stone_bricks
fill ~0 ~9 ~1 ~33 ~9 ~3 minecraft:andesite

# Span 1 Arch (Blocks X: 0 to 7)
fill ~0 ~7 ~ ~7 ~7 ~4 minecraft:stone_bricks
fill ~0 ~6 ~ ~0 ~6 ~4 minecraft:stone_brick_stairs[facing=east,half=top]
fill ~7 ~6 ~ ~7 ~6 ~4 minecraft:stone_brick_stairs[facing=west,half=top]

# Span 2 Center Arch (Blocks X: 11 to 22, the road's 12)
fill ~11 ~7 ~ ~22 ~7 ~4 minecraft:stone_bricks
fill ~11 ~6 ~ ~11 ~6 ~4 minecraft:stone_brick_stairs[facing=east,half=top]
fill ~22 ~6 ~ ~22 ~6 ~4 minecraft:stone_brick_stairs[facing=west,half=top]

# Span 3 Arch (Blocks X: 26 to 33)
fill ~26 ~7 ~ ~33 ~7 ~4 minecraft:stone_bricks
fill ~26 ~6 ~ ~26 ~6 ~4 minecraft:stone_brick_stairs[facing=east,half=top]
fill ~33 ~6 ~ ~33 ~6 ~4 minecraft:stone_brick_stairs[facing=west,half=top]

# Side Wall Parapets
fill ~0 ~10 ~ ~33 ~10 ~0 minecraft:stone_brick_wall
fill ~0 ~10 ~4 ~33 ~10 ~4 minecraft:stone_brick_wall

# Raised Pillar Posts on Railings
setblock ~9 ~10 ~0 minecraft:chiseled_stone_bricks
setblock ~9 ~10 ~4 minecraft:chiseled_stone_bricks
setblock ~24 ~10 ~0 minecraft:chiseled_stone_bricks
setblock ~24 ~10 ~4 minecraft:chiseled_stone_bricks

# Top Walkway Torches
setblock ~4 ~11 ~0 minecraft:torch
setblock ~4 ~11 ~4 minecraft:torch
setblock ~16 ~11 ~0 minecraft:torch
setblock ~16 ~11 ~4 minecraft:torch
setblock ~29 ~11 ~0 minecraft:torch
setblock ~29 ~11 ~4 minecraft:torch

# Base Pillar Wall Torches
setblock ~9 ~2 ~-1 minecraft:wall_torch[facing=north]
setblock ~9 ~2 ~5 minecraft:wall_torch[facing=south]
setblock ~24 ~2 ~-1 minecraft:wall_torch[facing=north]
setblock ~24 ~2 ~5 minecraft:wall_torch[facing=south]
"""

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 1240, 812

BRICKS = (122, 124, 128)
CHISEL = (144, 146, 150)
DARK = (58, 52, 66)
ANDESITE = (108, 110, 114)
WALL = (96, 98, 102)
STEP = (132, 134, 138)
TORCH = (236, 172, 84)
EMPTY = (246, 243, 236)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if 'torch' in key:
        return TORCH
    if 'stairs' in key:
        return STEP
    if 'dark_stone' in key:
        return DARK
    if 'chiseled' in key:
        return CHISEL
    if key.startswith('wall_'):
        return WALL
    if 'mountain_stone' in key:
        return ANDESITE
    return BRICKS


def number(token):
    """`~` is the origin, `~2` two along, `~-2` two back, and a plain number is itself."""
    token = token.strip()
    if token.startswith('~'):
        return int(token[1:] or 0)
    return int(token)


def parse(commands):
    """Every command in order, as {pos: (name, props)}."""
    blocks = {}
    fills = sets = 0
    for line in commands.splitlines():
        line = line.split('#', 1)[0].strip()
        if not line:
            continue
        words = line.split()
        if words[0] == 'fill':
            x1, y1, z1 = (number(v) for v in words[1:4])
            x2, y2, z2 = (number(v) for v in words[4:7])
            spec = words[7]
            fills += 1
        elif words[0] == 'setblock':
            x1, y1, z1 = (number(v) for v in words[1:4])
            x2, y2, z2 = x1, y1, z1
            spec = words[4]
            sets += 1
        else:
            raise SystemExit('unknown command %r' % line)
        name, _, rest = spec.partition('[')
        props = {}
        if rest:
            for pair in rest.rstrip(']').split(','):
                key, _, value = pair.partition('=')
                props[key.strip()] = value.strip()
        name = name if ':' in name else 'minecraft:' + name
        name = SWAP.get(name, name)
        state = (name, tuple(sorted(props.items())))
        for y in range(min(y1, y2), max(y1, y2) + 1):
            for z in range(min(z1, z2), max(z1, z2) + 1):
                for x in range(min(x1, x2), max(x1, x2) + 1):
                    blocks[(x, y, z)] = state
    return blocks, fills, sets


def size_of(blocks):
    xs = [p[0] for p in blocks]
    ys = [p[1] for p in blocks]
    zs = [p[2] for p in blocks]
    return (min(xs), min(ys), min(zs)), (max(xs) - min(xs) + 1, max(ys) - min(ys) + 1,
                                         max(zs) - min(zs) + 1)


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


def block(draw, left, top, cell, state, outline=False):
    name, props = state
    rgb = colour_of(name)
    right, bottom = left + cell - 1, top + cell - 1
    if 'torch' in name:
        mid = cell // 2
        draw.rectangle((left, top, right, bottom), fill=EMPTY)
        draw.rectangle((left + mid - 1, top, left + mid + 1, bottom - max(1, cell // 5)), fill=rgb)
        return
    draw.rectangle((left, top, right, bottom), fill=rgb)
    if 'stairs' in name:
        half = cell // 2
        facing = dict(props).get('facing', 'north')
        high = dict(props).get('half', 'bottom') == 'top'
        edge = tuple(max(0, c - 18) for c in rgb)
        if facing in ('south', 'north'):
            y = top if (facing == 'south') == high else top + half
            draw.rectangle((left, y, right, y + half - 1), fill=edge)
        else:
            x = left if (facing == 'east') == high else left + half
            draw.rectangle((x, top, x + half - 1, bottom), fill=edge)
    if outline:
        draw.rectangle((left, top, right, bottom), outline=tuple(max(0, c - 14) for c in rgb))


def face(draw, blocks, size, left, top, cell):
    """The street face: the nearest block in every column, seen square on."""
    wide, tall, deep = size
    for y in range(tall):
        for x in range(wide):
            found = next((blocks[(x, y, z)] for z in range(deep) if (x, y, z) in blocks), None)
            if found:
                block(draw, left + x * cell, top + (tall - 1 - y) * cell, cell, found, outline=True)


def section(draw, blocks, size, along, left, top, cell):
    """The blocks on one plane through the bridge, across the walk."""
    wide, tall, deep = size
    for y in range(tall):
        for z in range(deep):
            if (along, y, z) in blocks:
                block(draw, left + z * cell, top + (tall - 1 - y) * cell, cell,
                      blocks[(along, y, z)], outline=True)


def plan(draw, blocks, size, course, left, top, cell):
    wide, _, deep = size
    for z in range(deep):
        for x in range(wide):
            if (x, course, z) in blocks:
                block(draw, left + x * cell, top + z * cell, cell, blocks[(x, course, z)], outline=True)
            else:
                draw.rectangle((left + x * cell, top + z * cell, left + x * cell + cell - 1,
                                top + z * cell + cell - 1), fill=EMPTY)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='also write the template')
    parser.add_argument('--out', default=str(OUT), help='the picture to write')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    blocks, fills, sets = parse(COMMANDS)
    origin, size = size_of(blocks)
    print('%d fill and %d setblock commands, %d blocks, %d states'
          % (fills, sets, len(blocks), len(set(blocks.values()))))
    print('box %d x %d x %d from %s' % (size[0], size[1], size[2], origin))
    for name, count in collections.Counter(s[0] for s in blocks.values()).most_common():
        print('   %-40s %d' % (name, count))
    shifted = {(x - origin[0], y - origin[1], z - origin[2]): state for (x, y, z), state in blocks.items()}
    for (x, y, z) in shifted:
        if not (0 <= x < size[0] and 0 <= y < size[1] and 0 <= z < size[2]):
            raise SystemExit('a block stands outside the box at %d, %d, %d' % (x, y, z))

    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 20), 'Carn Dum - the street gallery, adjusted to the road and the houses', 26, True)
    text(draw, (30, 54),
         '%d fill and %d setblock commands: %d x %d x %d, %d blocks. The deck stays 5 wide; the middle opening is '
         '12 clear and the walk is y 9.' % (fills, sets, size[0], size[1], size[2], len(blocks)),
         12, False, MUTED)

    x_legend = 30
    for name, rgb in (('iron stone bricks', BRICKS), ('chiseled iron stone', CHISEL), ('dark stone bricks', DARK),
                      ('mountain stone', ANDESITE), ('brick wall', WALL), ('brick stairs', STEP),
                      ('fangorn oak torch', TORCH)):
        draw.rectangle((x_legend, 84, x_legend + 11, 84 + 11), fill=rgb)
        text(draw, (x_legend + 16, 82), name, 10, False, MUTED)
        x_legend += 16 + int(draw.textlength(name, font=font(10))) + 18

    draw.rounded_rectangle((30, 110, 700, 566), radius=10, fill=CARD, outline=BORDER)
    text(draw, (44, 122), 'The street face', 15, True)
    text(draw, (44, 144), 'The nearest block in every column, stood on the ground line.', 10, False, MUTED)
    cell = 17
    top = 190
    face(draw, shifted, size, 56, top, cell)
    for y in range(0, size[1], 2):
        text(draw, (36, top + (size[1] - 1 - y) * cell + 4), str(y), 9, False, MUTED)
    draw.line([(46, top + size[1] * cell), (56 + size[0] * cell, top + size[1] * cell)], fill=INK, width=1)
    text(draw, (56, top + size[1] * cell + 6),
         'the 10-wide road runs through the middle opening, which is 12 clear', 10, False, MUTED)

    draw.rounded_rectangle((716, 110, 1210, 566), radius=10, fill=CARD, outline=BORDER)
    text(draw, (730, 122), 'A section on x 16, and one on x 9', 15, True)
    text(draw, (730, 144), 'The blocks of one plane, across the walk.', 10, False, MUTED)
    section(draw, shifted, size, 16, 752, 200, 26)
    for y in range(0, size[1], 2):
        text(draw, (736, 200 + (size[1] - 1 - y) * 26 + 6), str(y), 9, False, MUTED)
    section(draw, shifted, size, 9, 990, 200, 26)
    text(draw, (752, 200 + size[1] * 26 + 8), 'x 16 - the middle opening', 10, False, MUTED)
    text(draw, (990, 200 + size[1] * 26 + 8), 'x 9 - the first pillar', 10, False, MUTED)

    draw.rounded_rectangle((30, 578, 1210, 796), radius=10, fill=CARD, outline=BORDER)
    text(draw, (44, 590), 'The plans at the footings and at the walk', 15, True)
    text(draw, (44, 612), 'One course from above: the stair footings on y 0, the mountain stone walk on y 9.',
         10, False, MUTED)
    plan(draw, shifted, size, 0, 64, 642, 8)
    plan(draw, shifted, size, 9, 64, 712, 8)
    text(draw, (360, 646), 'y 0 - the stair footings', 10, True)
    text(draw, (360, 664), 'a stair on each side of each pillar, and', 10, False, MUTED)
    text(draw, (360, 678), 'stone brick under it', 10, False, MUTED)
    text(draw, (360, 716), 'y 9 - the walk', 10, True)
    text(draw, (360, 734), 'stone bricks with a 3-wide mountain stone', 10, False, MUTED)
    text(draw, (360, 748), 'strip down the middle, 5 wide in all', 10, False, MUTED)
    text(draw, (700, 646), 'The deck stays 5 wide, where the list asked for 12.', 10, True)
    text(draw, (700, 664), 'The middle opening is 12 clear, the same the', 10, False, MUTED)
    text(draw, (700, 678), 'street arch gives the 10-wide road, so the', 10, False, MUTED)
    text(draw, (700, 692), 'piece is 34 long and not 28.', 10, False, MUTED)
    text(draw, (700, 716), 'The walk is y 9 so it meets a house first floor;', 10, False, MUTED)
    text(draw, (700, 730), 'the piece is 12 high and not 16.', 10, False, MUTED)

    text(draw, (30, H - 14),
         ('Written as %s.nbt in the structure folder: /place template tolkienmobs:carndum/%s' % (NAME, NAME))
         if args.write else
         'Nothing is written to the pack yet: --write puts it in the structure folder for placing.',
         11, False, MUTED)

    img.save(args.out)
    print('wrote %s' % args.out)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        gb.write_tile(shifted, (0, 0, 0), size, path, False)
        root = gb.read_nbt(path.read_bytes())
        if tuple(int(v) for v in root['size']) != size:
            raise SystemExit('%s came back the wrong size' % path.name)
        names = {gb.state_of(entry)[0] for entry in root['palette']}
        registered = set()
        for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"'):
            registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))
        for name in sorted(names):
            if not (name.startswith('tolkienmobs:') and name.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, name))
        print('wrote %s, %d blocks, %d states: %s'
              % (path.name, len(root['blocks']), len(names), ', '.join(sorted(names))))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
