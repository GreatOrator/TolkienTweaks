#!/usr/bin/env python3
"""Cuts the medieval siege weapons out of the pack world, repaints them in the mod's own, and writes them.

The pack world is `run/saves/Medieval Siege Weapons Pack`: its builds stand on a stone floor at y -61, and
each one is a handful of blocks tall. The three taken here are the ones that fit Carn Dum's war yard:

    carn_siege_tower  9 wide by 28 tall by 19 deep at 80, -60, -29 - the tower the owner picked: a ladder
                      face, a body on wheels and a hoist arm with a platform at the top;
    carn_trebuchet    11 by 17 by 21 at -14, -60, -29 - the throwing arm, its counterweight and its frame.

The pack's third tall build, 11 by 12 by 24 at -69, -60, -30, is left in the world: it carries an anvil, a
grindstone and a tripwire, so it reads as a field workshop and not as an engine, and no name fits it yet.

**They are repainted as they are cut**, the way the wall kit and the barn do it: every spruce, oak, jungle
and dark oak part is **fangorn oak**, stone is **mountain stone**, stone brick is **iron stone brick**,
deepslate is **dark stone**, and iron bars are **morguliron bars**. A block the mod has no stand-in for is
left as it is and named in the run, so nothing is dropped in silence.

    python tools/carn_siege.py              # cut, repaint and draw all three into docs/images/carn-siege.png
    python tools/carn_siege.py --write      # also write the three templates into carndum/
    python tools/carn_siege.py --only tower # one of tower, trebuchet, catapult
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

WORLD = HERE.parent / 'run/saves/Medieval Siege Weapons Pack'
FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-siege.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

PIECES = {
    'tower': ('carn_siege_tower', (80, -60, -29), (9, 28, 19)),
    'trebuchet': ('carn_trebuchet', (-14, -60, -29), (11, 17, 21)),
}

WOODS = ('spruce', 'oak', 'jungle', 'dark_oak', 'mangrove', 'birch', 'acacia')
SPRUCE = 'minecraft:spruce'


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
        if part == 'hanging_wall_sign':
            return 'tolkienmobs:hanging_sign_wall_fangornoak'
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
    'minecraft:cobblestone': 'tolkienmobs:cobbled_mountain_stone',
    'minecraft:cobblestone_stairs': 'tolkienmobs:stairs_cobbled_mountain_stone',
    'minecraft:cobblestone_slab': 'tolkienmobs:slab_cobbled_mountain_stone',
    'minecraft:cobblestone_wall': 'tolkienmobs:wall_cobbled_mountain_stone',
    'minecraft:polished_andesite': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:andesite': 'tolkienmobs:mountain_stone',
    'minecraft:andesite_wall': 'tolkienmobs:wall_mountain_stone',
    'minecraft:ladder': 'tolkienmobs:ladder_fangornoak',
    'minecraft:quartz_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:deepslate': 'tolkienmobs:dark_stone',
    'minecraft:cobbled_deepslate': 'tolkienmobs:cobbled_dark_stone',
    'minecraft:cobbled_deepslate_stairs': 'tolkienmobs:stairs_cobbled_dark_stone',
    'minecraft:polished_deepslate': 'tolkienmobs:smooth_dark_stone',
    'minecraft:polished_deepslate_slab': 'tolkienmobs:slab_smooth_dark_stone',
    'minecraft:deepslate_bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:deepslate_brick_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:mud_brick_slab': 'tolkienmobs:slab_mountain_stone_bricks',
    'minecraft:mud_brick_wall': 'tolkienmobs:wall_mountain_stone_bricks',
    'minecraft:iron_bars': 'tolkienmobs:morguliron_bars',
    'minecraft:torch': 'tolkienmobs:torch_fangornoak',
    'minecraft:wall_torch': 'tolkienmobs:wall_torch_fangornoak',
}
# What the mod has no stand-in for, kept as it is. Every one is printed on the run.
KEPT = {'minecraft:iron_chain', 'minecraft:lantern', 'minecraft:white_stained_glass_pane',
        'minecraft:campfire', 'minecraft:gray_carpet', 'minecraft:lever', 'minecraft:stone_button',
        'minecraft:polished_blackstone_button', 'minecraft:waxed_lightning_rod', 'minecraft:air'}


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
    'fence_fangornoak': (132, 100, 68), 'fence_gate_fangornoak': (132, 100, 68),
    'sign_fangornoak': (176, 148, 108), 'sign_wall_fangornoak': (176, 148, 108),
    'log_fangornoak': (96, 72, 48), 'wood_fangornoak': (92, 68, 46),
    'iron_stone_bricks': (122, 124, 128), 'stairs_iron_stone_bricks': (116, 118, 122),
    'slab_iron_stone_bricks': (128, 130, 134),
    'mountain_stone': (110, 112, 116), 'slab_mountain_stone': (116, 118, 122),
    'stairs_mountain_stone': (106, 108, 112),
    'cobbled_mountain_stone': (104, 104, 108), 'stairs_cobbled_mountain_stone': (98, 98, 102),
    'slab_cobbled_mountain_stone': (108, 108, 112), 'wall_cobbled_mountain_stone': (96, 96, 100),
    'smooth_mountain_stone': (118, 120, 124), 'dark_stone': (62, 56, 70),
    'cobbled_dark_stone': (70, 64, 78), 'stairs_cobbled_dark_stone': (66, 60, 74),
    'smooth_dark_stone': (66, 60, 76), 'slab_smooth_dark_stone': (70, 64, 80),
    'dark_stone_bricks': (58, 52, 66), 'stairs_dark_stone_bricks': (54, 48, 62),
    'slab_mountain_stone_bricks': (112, 114, 118), 'wall_mountain_stone_bricks': (104, 106, 110),
    'morguliron_bars': (52, 56, 58), 'torch_fangornoak': (232, 170, 90),
    'wall_torch_fangornoak': (232, 170, 90),
    'iron_chain': (90, 90, 96), 'lantern': (226, 180, 100), 'campfire': (120, 80, 50),
    'white_stained_glass_pane': (230, 236, 240), 'gray_carpet': (110, 110, 112),
    'lever': (140, 120, 90), 'stone_button': (128, 128, 128),
    'polished_blackstone_button': (44, 40, 46),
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
    parser.add_argument('--write', action='store_true', help='write the templates into carndum/')
    parser.add_argument('--only', default='', help='one of tower, trebuchet')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    chosen = [args.only] if args.only else list(PIECES)
    cut = {}
    for key in chosen:
        name, low, size = PIECES[key]
        whole, _, _ = gb.blocks_from_world(str(WORLD), '', low,
                                           tuple(low[axis] + size[axis] - 1 for axis in range(3)))
        cells = {tuple(pos[axis] - low[axis] for axis in range(3)): state
                 for pos, state in whole.items() if state[0] != 'minecraft:air'}
        painted, kept = repaint(cells)
        cut[key] = (name, painted, size, kept)
        print('%-10s %-18s %2d x %2d x %2d  %4d blocks' % (key, name, size[0], size[1], size[2], len(painted)))
        for block, count in kept.most_common():
            print('    kept as it is: %-34s %d' % (block, count))

    registered = set()
    for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
        registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))

    img = Image.new('RGB', (1180, 320 * len(chosen) + 90), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 18), 'Carn Dum - the siege weapons, cut from the pack and repainted', 24, True)
    text(draw, (30, 50), 'Every wood part is fangorn oak, stone is mountain stone, stone brick is iron stone brick, '
                         'deepslate is dark stone.', 11, False, MUTED)

    for index, key in enumerate(chosen):
        name, cells, size, kept = cut[key]
        draw.rounded_rectangle((30, 80 + index * 320, 1150, 400 + index * 320), radius=10, fill=CARD,
                               outline=BORDER)
        text(draw, (44, 92 + index * 320), '%s - %d by %d by %d' % (name, size[0], size[1], size[2]), 15, True)
        top = 128 + index * 320
        scale = max(1, min(6, 150 // size[1]))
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
        kinds = collections.Counter(state[0] for state in cells.values())
        lines = ['%s x%d' % (kind.split(':', 1)[-1], count) for kind, count in kinds.most_common(6)]
        text(draw, (60, 296 + index * 320), '  '.join(lines), 10, False, MUTED)
        text(draw, (60, 316 + index * 320), 'the street face, and the side seen from the road',
             10, False, MUTED)
        text(draw, (60, 336 + index * 320), 'every block is the mod\'s own, or one it has no stand-in for',
             10, False, MUTED)

    img.save(OUT)
    print('wrote', OUT)

    if args.write:
        for key in chosen:
            name, cells, size, _ = cut[key]
            path = FOLDER / (name + '.nbt')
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
