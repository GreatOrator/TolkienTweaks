#!/usr/bin/env python3
"""Cuts the top of a tower out of the medieval tower pack, repaints it, and writes it as a tower roof.

The pack world is `run/saves/Medieval Tower Pack (Templario)`. It holds four towers, all round -151 to -202 in z
and 63 to 64 in y:

    tower 1  11 wide by 32 tall by 11 deep at -126, 64, -151
    tower 2  13 by 32 by 13 at -127, 63, -202
    tower 3   9 by 25 by  9 at -125, 64, -183
    tower 4   9 by 22 by  9 at -125, 64, -167

**All four end the same way: a stone body, an open stage with windows, a small eave that overhangs, and a pitched
wooden roof with a spire and a torch at its point.** None of them is a flat crenellated crown. Tower 3 is the one
9 wide tower with an iron stone body, so its top 9 courses are cut as `carn_tower_roof`, 9 by 9 by 9: the eave, the
four slopes, the spire and the torch. It sits on a 9 by 9 tower and closes it with a roof instead of a crown.

**It is repainted as it is cut**: spruce and oak parts are fangorn oak, stone brick is iron stone brick, cobble is
cobbled mountain stone, and the torch at the point is a mirkwood torch, so the flame is green.

    python tools/carn_tower_roof.py            # cut, repaint and draw into docs/images/carn-tower-roof.png
    python tools/carn_tower_roof.py --write    # also write the template into carndum/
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

WORLD = HERE.parent / 'run/saves/Medieval Tower Pack (Templario)'
FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-tower-roof.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

# tower 3 stands at -125, 64, -183 and is 9 by 25 by 9; its top 9 courses are y 80 to 88
NAME = 'carn_tower_roof'
LOW = (-125, 80, -183)
SIZE = (9, 9, 9)

WOODS = ('spruce', 'oak', 'jungle', 'dark_oak', 'mangrove', 'birch', 'acacia')


def wood_swap(name):
    """Every wood part of the pack in fangorn oak, its stairs, slab and trim with it."""
    key = name.split(':', 1)[1]
    for wood in WOODS:
        prefix = wood + '_'
        if not key.startswith(prefix):
            continue
        part = key[len(prefix):]
        if part in ('slab', 'stairs', 'fence', 'fence_gate', 'trapdoor', 'door', 'sign', 'hanging_sign'):
            return 'tolkienmobs:%s_fangornoak' % part
        if part == 'wall_sign':
            return 'tolkienmobs:sign_wall_fangornoak'
        if part in ('log', 'wood'):
            return 'tolkienmobs:%s_fangornoak' % part
        return 'tolkienmobs:planks_fangornoak'
    return None


SWAP = {
    'minecraft:stone': 'tolkienmobs:mountain_stone',
    'minecraft:stone_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:stone_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:stone_brick_stairs': 'tolkienmobs:stairs_iron_stone_bricks',
    'minecraft:stone_brick_slab': 'tolkienmobs:slab_iron_stone_bricks',
    'minecraft:stone_brick_wall': 'tolkienmobs:wall_iron_stone_bricks',
    'minecraft:mossy_stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:cracked_stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:cobblestone': 'tolkienmobs:cobbled_mountain_stone',
    'minecraft:cobblestone_stairs': 'tolkienmobs:stairs_cobbled_mountain_stone',
    'minecraft:cobblestone_slab': 'tolkienmobs:slab_cobbled_mountain_stone',
    'minecraft:cobblestone_wall': 'tolkienmobs:wall_cobbled_mountain_stone',
    'minecraft:mossy_cobblestone_wall': 'tolkienmobs:wall_cobbled_mountain_stone',
    'minecraft:sandstone': 'tolkienmobs:mountain_stone',
    'minecraft:sandstone_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:sandstone_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:torch': 'tolkienmobs:torch_mirkwood',
    'minecraft:wall_torch': 'tolkienmobs:wall_torch_mirkwood',
    'minecraft:iron_bars': 'tolkienmobs:morguliron_bars',
    'minecraft:ladder': 'tolkienmobs:ladder_fangornoak',
}
# What the mod has no stand-in for, kept as it is. Every one is printed on the run.
KEPT = {'minecraft:glass', 'minecraft:glass_pane', 'minecraft:air', 'minecraft:oak_button',
        'minecraft:stone_button', 'minecraft:lantern'}


def repaint(blocks):
    """The cells in the mod's own blocks, and the names that had no stand-in."""
    out = {}
    kept = collections.Counter()
    for pos, (name, props) in blocks.items():
        target = wood_swap(name) or SWAP.get(name)
        if target:
            out[pos] = (target, props)
        else:
            out[pos] = (name, props)
            if name not in KEPT:
                kept[name] += 1
    return out, kept


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)

COLOURS = {
    'planks_fangornoak': (150, 118, 82), 'stairs_fangornoak': (140, 108, 74),
    'slab_fangornoak': (158, 126, 88), 'trapdoor_fangornoak': (166, 136, 98),
    'fence_fangornoak': (132, 100, 68), 'log_fangornoak': (96, 72, 48), 'wood_fangornoak': (92, 68, 46),
    'iron_stone_bricks': (122, 124, 128), 'stairs_iron_stone_bricks': (116, 118, 122),
    'slab_iron_stone_bricks': (128, 130, 134),
    'mountain_stone': (110, 112, 116), 'slab_mountain_stone': (116, 118, 122),
    'stairs_mountain_stone': (106, 108, 112),
    'cobbled_mountain_stone': (104, 104, 108), 'stairs_cobbled_mountain_stone': (98, 98, 102),
    'slab_cobbled_mountain_stone': (108, 108, 112), 'wall_cobbled_mountain_stone': (96, 96, 100),
    'morguliron_bars': (52, 56, 58), 'torch_mirkwood': (120, 200, 120),
    'wall_torch_mirkwood': (120, 200, 120), 'glass': (200, 216, 226), 'glass_pane': (200, 216, 226),
    'oak_button': (150, 120, 84), 'stone_button': (128, 128, 128), 'lantern': (226, 180, 100),
}


def colour(name):
    key = name.split(':', 1)[-1]
    if key in COLOURS:
        return COLOURS[key]
    digest = sum(ord(c) for c in key)
    return [(150, 120, 90), (110, 110, 120), (140, 130, 120), (90, 80, 80)][digest % 4]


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

    whole, _, _ = gb.blocks_from_world(str(WORLD), '', LOW,
                                       tuple(LOW[axis] + SIZE[axis] - 1 for axis in range(3)))
    cells = {tuple(pos[axis] - LOW[axis] for axis in range(3)): state
             for pos, state in whole.items() if state[0] != 'minecraft:air'}
    painted, kept = repaint(cells)
    print('%-16s %2d x %2d x %2d  %4d blocks' % (NAME, SIZE[0], SIZE[1], SIZE[2], len(painted)))
    for block, count in kept.most_common():
        print('    kept as it is: %-34s %d' % (block, count))

    registered = set()
    for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
        registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))

    scale = 16
    img = Image.new('RGB', (1180, 470), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 18), 'Carn Dum - the tower roof, cut from the pack and repainted', 22, True)
    text(draw, (30, 48), 'Tower 3 of the Medieval Tower Pack: its top 9 courses, 9 by 9 by 9. Every wood part is '
                         'fangorn oak and the point is a mirkwood torch.', 11, False, MUTED)
    draw.rounded_rectangle((30, 76, 1150, 450), radius=10, fill=CARD, outline=BORDER)

    top = 100
    for y in range(SIZE[1]):
        for x in range(SIZE[0]):
            found = next((painted[(x, y, z)] for z in range(SIZE[2]) if (x, y, z) in painted), None)
            if found:
                draw.rectangle((60 + x * scale, top + (SIZE[1] - 1 - y) * scale,
                                60 + x * scale + scale - 1, top + (SIZE[1] - 1 - y) * scale + scale - 1),
                               fill=colour(found[0]))
    side = 60 + SIZE[0] * scale + 40
    for y in range(SIZE[1]):
        for z in range(SIZE[2]):
            found = next((painted[(x, y, z)] for x in range(SIZE[0]) if (x, y, z) in painted), None)
            if found:
                draw.rectangle((side + z * scale, top + (SIZE[1] - 1 - y) * scale,
                                side + z * scale + scale - 1, top + (SIZE[1] - 1 - y) * scale + scale - 1),
                               fill=colour(found[0]))
    plan = side + SIZE[2] * scale + 50
    text(draw, (plan, top), 'seen from above', 11, True, MUTED)
    for z in range(SIZE[2]):
        for x in range(SIZE[0]):
            found = next((painted[(x, y, z)] for y in range(SIZE[1] - 1, -1, -1) if (x, y, z) in painted), None)
            if found:
                draw.rectangle((plan + x * scale, top + 30 + z * scale,
                                plan + x * scale + scale - 1, top + 30 + z * scale + scale - 1),
                               fill=colour(found[0]))
    kinds = collections.Counter(state[0] for state in painted.values())
    text(draw, (60, 410), '  '.join('%s x%d' % (kind.split(':', 1)[-1], count)
                                    for kind, count in kinds.most_common(7)), 10, False, MUTED)
    text(draw, (60, 428), 'the front face, the side, and the roof from above', 10, False, MUTED)

    img.save(OUT)
    print('wrote', OUT)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        gb.write_tile(painted, (0, 0, 0), SIZE, path, False)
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
