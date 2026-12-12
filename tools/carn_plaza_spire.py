#!/usr/bin/env python3
"""Runs the owner's own command sequence for the plaza spire and draws what it builds.

The commands below are the owner's, kept as they were written: `fill` and `setblock` from `~`, in vanilla
blackstone and deepslate, with soul lanterns at the four faces and a needle of iron bars at the top. This tool
does what the game would do with them - every command in order, later ones over an earlier one - so the drawing
and the template come from the same list. Nothing is guessed.

The stone is then stood in the mod's own: the bricks become `dark_stone_bricks`, the polished deepslate
`smooth_dark_stone`, the cobbled deepslate `cobbled_dark_stone`, the plain blackstone `dark_stone` and the
blackstone walls `wall_dark_stone_bricks`, so the spire is built like every other piece of Carn Dum. The
soul lanterns become **oxidized copper lanterns**, which burn a green light, and they stay on the pedestal at
y 2 rather than at the top: the flames mark the four ways into the plaza, not the point. Iron bars and the
torches stay as they are.

    python tools/carn_plaza_spire.py             # draw it into docs/images/carn-plaza-spire.png
    python tools/carn_plaza_spire.py --write     # draw it, and write carn_plaza_spire.nbt for placing

The picture is four drawings of the same blocks: the north face, a section on x 0 through the middle, and the
plans at four courses - the pedestal, the cage, the collar and the crown - so the shape can be read before a
block of it is written.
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
OUT = HERE.parent / 'docs/images/carn-plaza-spire.png'
NAME = 'carn_plaza_spire'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'
# The three blocks of the commands that the mod has no stand-in for.
VANILLA = {'minecraft:iron_bars', 'minecraft:torch', 'minecraft:wall_torch',
           'minecraft:oxidized_copper_lantern'}

COMMANDS = """
# --- LAYERS 1-2: Base Pedestal ---
fill ~-3 ~ ~-3 ~3 ~ ~3 minecraft:polished_blackstone_bricks
setblock ~ ~ ~-3 minecraft:cobbled_deepslate
setblock ~ ~ ~3 minecraft:cobbled_deepslate
setblock ~-3 ~ ~ minecraft:cobbled_deepslate
setblock ~3 ~ ~ minecraft:cobbled_deepslate

fill ~-2 ~1 ~-2 ~2 ~1 ~2 minecraft:polished_blackstone_bricks
fill ~-3 ~1 ~-2 ~-3 ~1 ~2 minecraft:polished_blackstone_brick_stairs[facing=east]
fill ~3 ~1 ~-2 ~3 ~1 ~2 minecraft:polished_blackstone_brick_stairs[facing=west]
fill ~-2 ~1 ~-3 ~2 ~1 ~-3 minecraft:polished_blackstone_brick_stairs[facing=south]
fill ~-2 ~1 ~3 ~2 ~1 ~3 minecraft:polished_blackstone_brick_stairs[facing=north]

# --- LAYER 3: Iron Cage & Core ---
fill ~-1 ~2 ~-1 ~1 ~2 ~1 minecraft:polished_deepslate
setblock ~ ~2 ~ minecraft:blackstone
fill ~ ~2 ~-2 ~ ~2 ~2 minecraft:polished_blackstone_bricks
fill ~-2 ~2 ~ ~2 ~2 ~ minecraft:polished_blackstone_bricks
setblock ~-2 ~2 ~-2 minecraft:iron_bars
setblock ~2 ~2 ~-2 minecraft:iron_bars
setblock ~-2 ~2 ~2 minecraft:iron_bars
setblock ~2 ~2 ~2 minecraft:iron_bars
setblock ~ ~2 ~-3 minecraft:soul_lantern
setblock ~ ~2 ~3 minecraft:soul_lantern
setblock ~-3 ~2 ~ minecraft:soul_lantern
setblock ~3 ~2 ~ minecraft:soul_lantern

# --- LAYER 4: Lower Buttresses ---
fill ~-1 ~3 ~-1 ~1 ~3 ~1 minecraft:polished_blackstone_bricks
setblock ~ ~3 ~ minecraft:polished_deepslate
setblock ~ ~3 ~-2 minecraft:polished_blackstone_brick_stairs[facing=south]
setblock ~ ~3 ~2 minecraft:polished_blackstone_brick_stairs[facing=north]
setblock ~-2 ~3 ~ minecraft:polished_blackstone_brick_stairs[facing=east]
setblock ~2 ~3 ~ minecraft:polished_blackstone_brick_stairs[facing=west]

# --- LAYERS 5-7: Lower Shaft ---
fill ~ ~4 ~-1 ~ ~6 ~1 minecraft:polished_blackstone_bricks
fill ~-1 ~4 ~ ~1 ~6 ~ minecraft:polished_blackstone_bricks
fill ~ ~4 ~ ~ ~6 ~ minecraft:polished_deepslate
fill ~-1 ~5 ~-1 ~-1 ~5 ~-1 minecraft:blackstone_wall
fill ~1 ~5 ~-1 ~1 ~5 ~-1 minecraft:blackstone_wall
fill ~-1 ~5 ~1 ~-1 ~5 ~1 minecraft:blackstone_wall
fill ~1 ~5 ~1 ~1 ~5 ~1 minecraft:blackstone_wall
setblock ~ ~6 ~-2 minecraft:torch
setblock ~ ~6 ~2 minecraft:torch
setblock ~-2 ~6 ~ minecraft:torch
setblock ~2 ~6 ~ minecraft:torch

# --- LAYERS 8-10: Middle Flare / Collar ---
fill ~-1 ~7 ~-1 ~1 ~9 ~1 minecraft:polished_blackstone_bricks
setblock ~ ~7 ~-2 minecraft:polished_blackstone_brick_stairs[facing=south,half=top]
setblock ~ ~7 ~2 minecraft:polished_blackstone_brick_stairs[facing=north,half=top]
setblock ~-2 ~7 ~ minecraft:polished_blackstone_brick_stairs[facing=east,half=top]
setblock ~2 ~7 ~ minecraft:polished_blackstone_brick_stairs[facing=west,half=top]

fill ~ ~8 ~-2 ~ ~8 ~2 minecraft:polished_blackstone_bricks
fill ~-2 ~8 ~ ~2 ~8 ~ minecraft:polished_blackstone_bricks
setblock ~-2 ~8 ~-2 minecraft:iron_bars
setblock ~2 ~8 ~-2 minecraft:iron_bars
setblock ~-2 ~8 ~2 minecraft:iron_bars
setblock ~2 ~8 ~2 minecraft:iron_bars

setblock ~ ~9 ~-2 minecraft:polished_blackstone_brick_stairs[facing=south]
setblock ~ ~9 ~2 minecraft:polished_blackstone_brick_stairs[facing=north]
setblock ~-2 ~9 ~ minecraft:polished_blackstone_brick_stairs[facing=east]
setblock ~2 ~9 ~ minecraft:polished_blackstone_brick_stairs[facing=west]

# --- LAYERS 11-14: Upper Shaft ---
fill ~ ~10 ~ ~ ~13 ~ minecraft:polished_deepslate
fill ~ ~10 ~-1 ~ ~12 ~-1 minecraft:blackstone_wall
fill ~ ~10 ~1 ~ ~12 ~1 minecraft:blackstone_wall
fill ~-1 ~10 ~ ~-1 ~12 ~ minecraft:blackstone_wall
fill ~1 ~10 ~ ~1 ~12 ~ minecraft:blackstone_wall
fill ~ ~13 ~-1 ~ ~13 ~1 minecraft:polished_blackstone_bricks
fill ~-1 ~13 ~ ~1 ~13 ~ minecraft:polished_blackstone_bricks

# --- LAYERS 15-17: Upper Crown Flare ---
fill ~-1 ~14 ~-1 ~1 ~15 ~1 minecraft:polished_blackstone_bricks
setblock ~ ~14 ~-2 minecraft:polished_blackstone_brick_stairs[facing=south,half=top]
setblock ~ ~14 ~2 minecraft:polished_blackstone_brick_stairs[facing=north,half=top]
setblock ~-2 ~14 ~ minecraft:polished_blackstone_brick_stairs[facing=east,half=top]
setblock ~2 ~14 ~ minecraft:polished_blackstone_brick_stairs[facing=west,half=top]

fill ~ ~15 ~-2 ~ ~15 ~2 minecraft:polished_blackstone_bricks
fill ~-2 ~15 ~ ~2 ~15 ~ minecraft:polished_blackstone_bricks
setblock ~ ~16 ~-2 minecraft:iron_bars
setblock ~ ~16 ~2 minecraft:iron_bars
setblock ~-2 ~16 ~ minecraft:iron_bars
setblock ~2 ~16 ~ minecraft:iron_bars

fill ~ ~16 ~ ~ ~16 ~ minecraft:polished_blackstone_bricks
setblock ~ ~16 ~-1 minecraft:polished_blackstone_brick_stairs[facing=south]
setblock ~ ~16 ~1 minecraft:polished_blackstone_brick_stairs[facing=north]
setblock ~-1 ~16 ~ minecraft:polished_blackstone_brick_stairs[facing=east]
setblock ~1 ~16 ~ minecraft:polished_blackstone_brick_stairs[facing=west]

# --- LAYERS 18-24: Needle Tip ---
fill ~ ~17 ~ ~ ~18 ~ minecraft:polished_blackstone_bricks
fill ~ ~17 ~-1 ~ ~18 ~-1 minecraft:blackstone_wall
fill ~ ~17 ~1 ~ ~18 ~1 minecraft:blackstone_wall
fill ~-1 ~17 ~ ~-1 ~18 ~ minecraft:blackstone_wall
fill ~1 ~17 ~ ~1 ~18 ~ minecraft:blackstone_wall

fill ~ ~19 ~ ~ ~20 ~ minecraft:blackstone_wall
setblock ~ ~19 ~-1 minecraft:iron_bars
setblock ~ ~19 ~1 minecraft:iron_bars
setblock ~-1 ~19 ~ minecraft:iron_bars
setblock ~1 ~19 ~ minecraft:iron_bars

fill ~ ~21 ~ ~ ~23 ~ minecraft:iron_bars
"""

# The palette the piece is written in. The commands stay the owner's; this is the hand that repaints them.
SWAP = {
    'minecraft:polished_blackstone_bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:polished_blackstone_brick_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:blackstone': 'tolkienmobs:dark_stone',
    'minecraft:polished_deepslate': 'tolkienmobs:smooth_dark_stone',
    'minecraft:cobbled_deepslate': 'tolkienmobs:cobbled_dark_stone',
    'minecraft:blackstone_wall': 'tolkienmobs:wall_dark_stone_bricks',
    'minecraft:soul_lantern': 'minecraft:oxidized_copper_lantern',
}

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 1180, 760

BRICKS = (58, 52, 64)
BLACKSTONE = (42, 39, 46)
DEEPSLATE = (74, 72, 80)
COBBLE = (88, 88, 94)
WALL = (48, 44, 52)
BARS = (118, 118, 126)
GREEN = (104, 168, 118)
TORCH = (236, 172, 84)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if key == 'iron_bars':
        return BARS
    if 'copper_lantern' in key:
        return GREEN
    if key == 'torch':
        return TORCH
    if key == 'wall_dark_stone_bricks':
        return WALL
    if key == 'dark_stone':
        return BLACKSTONE
    if key == 'smooth_dark_stone':
        return DEEPSLATE
    if key == 'cobbled_dark_stone':
        return COBBLE
    return BRICKS


def number(token):
    """`~` is the origin, `~2` two up, `~-2` two down, and a plain number is itself."""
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


# The direction a torch points when the block holding it is one cell back towards the spire's middle.
AWAY = {(1, 0): 'east', (-1, 0): 'west', (0, 1): 'south', (0, -1): 'north'}


def stand_torches(blocks):
    """A torch with nothing under it falls the moment the world updates, so it is set as a wall torch.

    The four torches of the owner's sequence stand two cells out from the shaft at y 6, and the shaft's arms stop
    one cell short of them, so each one had air under it. Every one is also beside the arm's own end, so it is
    turned into a wall torch on that end - the same cell, the same light - and the piece holds.
    """
    moved = 0
    for (x, y, z), (name, _) in list(blocks.items()):
        if name != 'minecraft:torch' or (x, y - 1, z) in blocks:
            continue
        for (dx, dz), facing in AWAY.items():
            if (x - dx, y, z - dz) in blocks:
                blocks[(x, y, z)] = ('minecraft:wall_torch', (('facing', facing),))
                moved += 1
                break
    return moved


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
    if name.endswith('iron_bars'):
        draw.line([(left + cell // 2, top), (left + cell // 2, bottom)], fill=rgb, width=max(1, cell // 7))
        draw.line([(left, top + cell // 2), (right, top + cell // 2)], fill=rgb, width=max(1, cell // 7))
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
    """The north face: the nearest block in every column, seen square on."""
    wide, tall, deep = size
    for y in range(tall):
        for x in range(wide):
            found = next((blocks[(x, y, z)] for z in range(deep) if (x, y, z) in blocks), None)
            if found:
                block(draw, left + x * cell, top + (tall - 1 - y) * cell, cell,
                      found, outline=True)


def section(draw, blocks, size, left, top, cell):
    """The blocks on the middle plane, so the core and the walls it carries show as a slice."""
    wide, tall, deep = size
    middle = wide // 2
    for y in range(tall):
        for z in range(deep):
            if (middle, y, z) in blocks:
                block(draw, left + z * cell, top + (tall - 1 - y) * cell, cell,
                      blocks[(middle, y, z)], outline=True)


def plan(draw, blocks, size, course, left, top, cell):
    wide, _, deep = size
    for z in range(deep):
        for x in range(wide):
            if (x, course, z) in blocks:
                block(draw, left + x * cell, top + z * cell, cell, blocks[(x, course, z)], outline=True)
            else:
                draw.rectangle((left + x * cell, top + z * cell, left + x * cell + cell - 1,
                                top + z * cell + cell - 1), fill=(246, 243, 236))


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='also write the template')
    parser.add_argument('--out', default=str(OUT), help='the picture to write')
    args = parser.parse_args(argv[1:])

    blocks, fills, sets = parse(COMMANDS)
    torches = stand_torches(blocks)
    if torches:
        print('%d torch(es) had no block under them and are wall torches now' % torches)
    for (x, y, z), (name, _) in blocks.items():
        if name == 'minecraft:torch' and (x, y - 1, z) not in blocks:
            raise SystemExit('the torch at %d, %d, %d still has nothing under it' % (x, y, z))
    origin, size = size_of(blocks)
    print('%d fill and %d setblock commands, %d blocks, %d states' % (fills, sets, len(blocks),
                                                                     len(set(blocks.values()))))
    print('box %d x %d x %d from %s' % (size[0], size[1], size[2], origin))
    for name, count in collections.Counter(s[0] for s in blocks.values()).most_common():
        print('   %-44s %d' % (name, count))
    shifted = {(x - origin[0], y - origin[1], z - origin[2]): state for (x, y, z), state in blocks.items()}
    for (x, y, z) in shifted:
        if not (0 <= x < size[0] and 0 <= y < size[1] and 0 <= z < size[2]):
            raise SystemExit('a block stands outside the box at %d, %d, %d' % (x, y, z))

    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 20), 'Carn Dum - the plaza spire, drawn from the owner\'s commands', 26, True)
    text(draw, (30, 54), '%d fill and %d setblock commands, run in order, then stood in the mod\'s own dark stone: '
                         '%d x %d x %d, %d blocks.' % (fills, sets, size[0], size[1], size[2], len(blocks)),
         12, False, MUTED)

    x_legend = 30
    for name, rgb in (('dark stone bricks', BRICKS), ('dark stone', BLACKSTONE), ('smooth dark stone', DEEPSLATE),
                      ('cobbled dark stone', COBBLE), ('wall bricks', WALL), ('iron bars', BARS),
                      ('oxidized copper lantern', GREEN), ('torch', TORCH)):
        draw.rectangle((x_legend, 84, x_legend + 11, 84 + 11), fill=rgb)
        text(draw, (x_legend + 16, 82), name, 10, False, MUTED)
        x_legend += 16 + int(draw.textlength(name, font=font(10))) + 20

    cell = 20
    for box, title, note in (((30, 112, 230, 700), 'The north face',
                              'The nearest block in each column.'),
                             ((248, 112, 448, 700), 'The section on x 0',
                              'The blocks of the middle plane.')):
        draw.rounded_rectangle(box, radius=10, fill=CARD, outline=BORDER)
        text(draw, (box[0] + 14, box[1] + 12), title, 15, True)
        text(draw, (box[0] + 14, box[1] + 34), note, 10, False, MUTED)
    top = 190
    face(draw, shifted, size, 60, top, cell)
    for y in range(0, size[1], 2):
        text(draw, (36, top + (size[1] - 1 - y) * cell + 4), str(y), 9, False, MUTED)
    draw.line([(52, top + size[1] * cell), (208, top + size[1] * cell)], fill=INK, width=1)
    section(draw, shifted, size, 276, top, cell)
    for y in range(0, size[1], 2):
        text(draw, (250, top + (size[1] - 1 - y) * cell + 4), str(y), 9, False, MUTED)
    draw.line([(268, top + size[1] * cell), (436, top + size[1] * cell)], fill=INK, width=1)

    draw.rounded_rectangle((466, 112, 1150, 700), radius=10, fill=CARD, outline=BORDER)
    text(draw, (480, 124), 'The plans at four courses', 15, True)
    text(draw, (480, 146), 'One course of the spire from above: the pedestal, the cage, the collar and the crown.',
         10, False, MUTED)
    for index, (course, label) in enumerate(((0, 'y 0 - the pedestal'), (2, 'y 2 - the cage'),
                                             (8, 'y 8 - the collar'), (16, 'y 16 - the crown'))):
        left = 494 + (index % 2) * 330
        above = 176 + (index // 2) * 250
        text(draw, (left, above), label, 11, True)
        plan(draw, shifted, size, course, left, above + 18, 22)
    text(draw, (480, 660), 'The four plans are a slice at each course, not a filled footprint.',
         10, False, MUTED)

    text(draw, (30, H - 22),
         ('Written as %s.nbt in the structure folder: /place template tolkienmobs:carndum/%s' % (NAME, NAME))
         if args.write else
         'Nothing is written to the pack yet: --write puts it in the structure folder for placing.',
         11, False, MUTED)

    img.save(args.out)
    print('wrote %s' % args.out)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        gb.write_tile(shifted, (0, 0, 0), size, path, False)
        root = gb.read_nbt(path.read_bytes())
        if tuple(int(v) for v in root['size']) != size:
            raise SystemExit('%s came back the wrong size' % path.name)
        names = {gb.state_of(entry)[0] for entry in root['palette']}
        registered = set(re.findall(r'register[A-Za-z]*\("([a-z0-9_]+)"',
                                    BLOCKS.read_text(encoding='utf-8')))
        for name in sorted(names):
            if name in VANILLA:
                continue
            if not (name.startswith('tolkienmobs:') and name.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, name))
        print('wrote %s, %d blocks, %d states: %s'
              % (path.name, len(root['blocks']), len(names), ', '.join(sorted(names))))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
