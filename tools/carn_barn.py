#!/usr/bin/env python3
"""Cuts the owner's barn out of the `Barn` test world and files it in `carndum/`, in Carn Dum's materials.

The barn was built on flat test ground with three ammolite markers round it; the markers are outside the barn
itself, so the cut is taken to the barn: 62 by 32 by 44 at 9,-61,-2, the floor course at the bottom and the
ridge at -30. What comes out is the great barn the farm steading was missing - a long timber nave with its
aisles, a hay loft, pens, stalls and store - swapped by material the way the town and village kits were:

    oak, spruce and dark oak   -> Fangorn oak (logs, bark blocks, planks, stairs, slabs, fences, gates,
                                  doors, trapdoors, buttons and plates)
    stone, andesite            -> mountain stone
    cobblestone                -> cobbled mountain stone, and its mossy form
    stone bricks, mossy bricks -> iron stone bricks, and the mossy course
    wall torch, iron bars      -> the mod's own

Three things are taken out rather than swapped. The **barriers** the builder left in the pen walls are
invisible and solid, so they would stop a player walking a barn that looks open; the **yard grass, flowers and
leaves** are the test world's ground rather than the barn; and the **carpets**, because the town kit already
rules that a carpet is hobbit dressing. A rail left on nothing goes too, the same rule the kits use.

    python tools/carn_barn.py            # say what would be cut and swapped, write nothing
    python tools/carn_barn.py --write    # write carndum/carn_barn.nbt and read it back
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import carn_town_kit as kit  # noqa: E402
import grab_build as gb  # noqa: E402

WORLD = HERE.parent / 'run/saves/Barn'
DIM = 'minecraft:overworld'
LOW = (9, -61, -2)
HIGH = (70, -30, 41)
OUT = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum/carn_barn.nbt'

# The kit's tables cover log, planks, stairs, slab, fence, gate, door, trapdoor, button and plate; the barn is
# built of bark blocks and mossy brick courses as well, so those are added here.
EXTRA = {
    'minecraft:oak_wood': 'tolkienmobs:wood_fangornoak',
    'minecraft:spruce_wood': 'tolkienmobs:wood_fangornoak',
    'minecraft:dark_oak_wood': 'tolkienmobs:wood_fangornoak',
    'minecraft:stripped_oak_wood': 'tolkienmobs:stripped_wood_fangornoak',
    'minecraft:stripped_spruce_wood': 'tolkienmobs:stripped_wood_fangornoak',
    'minecraft:stripped_dark_oak_wood': 'tolkienmobs:stripped_wood_fangornoak',
    'minecraft:andesite_wall': 'tolkienmobs:wall_mountain_stone',
    'minecraft:mossy_stone_bricks': 'tolkienmobs:mossy_iron_stone_bricks',
    'minecraft:mossy_stone_brick_stairs': 'tolkienmobs:stairs_mossy_iron_stone_bricks',
    'minecraft:mossy_stone_brick_slab': 'tolkienmobs:slab_mossy_iron_stone_bricks',
    'minecraft:mossy_cobblestone': 'tolkienmobs:mossy_cobbled_mountain_stone',
    'minecraft:mossy_cobblestone_slab': 'tolkienmobs:slab_mossy_cobbled_mountain_stone',
    'minecraft:mossy_cobblestone_stairs': 'tolkienmobs:stairs_mossy_cobbled_mountain_stone',
    'minecraft:infested_cobblestone': 'tolkienmobs:cobbled_mountain_stone',
}

# Not the barn: the builder's invisible walls, the test world's own ground, and the dressing the kits drop.
STRIP = {
    'minecraft:barrier': 'the builder\'s invisible wall',
    'minecraft:short_grass': 'yard grass',
    'minecraft:tall_grass': 'yard grass',
    'minecraft:oak_leaves': 'yard leaves',
    'minecraft:dandelion': 'yard flower',
    'minecraft:poppy': 'yard flower',
    'minecraft:azure_bluet': 'yard flower',
    'minecraft:oxeye_daisy': 'yard flower',
    'minecraft:cornflower': 'yard flower',
    'minecraft:brown_carpet': 'a carpet',
    'minecraft:yellow_carpet': 'a carpet',
    'minecraft:cyan_wool': 'the builder\'s marker',
}

# What has to stand on something: a rail on air goes, a lantern over a post gets the post made solid.
ON_FLOOR = {'minecraft:rail', 'minecraft:torch', 'minecraft:lantern', 'minecraft:campfire',
            'minecraft:water_cauldron', 'minecraft:cauldron'}
POSTS = ('fence', 'fence_gate')


def cut():
    blocks, size, low = gb.blocks_from_world(str(WORLD), DIM, LOW, HIGH)
    return blocks, size, low


def transform(blocks, table):
    out, dropped = {}, collections.Counter()
    for pos, state in blocks.items():
        name = state[0]
        if name in STRIP:
            dropped[STRIP[name]] += 1
            continue
        if name in table:
            out[pos] = (table[name], state[1] if len(state) > 1 else ())
        else:
            out[pos] = state
    return out, dropped


def settle(blocks):
    """Makes a post solid under a lamp, and drops a rail or a torch that has nothing at all under it."""
    settled, dropped = 0, collections.Counter()
    for pos, state in list(blocks.items()):
        name = state[0]
        if name not in ON_FLOOR:
            continue
        below = blocks.get((pos[0], pos[1] - 1, pos[2]))
        if below is None:
            continue
        bname = below[0].split(':')[-1]
        if any(bname.startswith(p) or bname.endswith('_' + p) for p in POSTS):
            blocks[(pos[0], pos[1] - 1, pos[2])] = ('tolkienmobs:log_fangornoak', ())
            settled += 1
    # a rail or torch with nothing under it and no post to stand on: the ground under the barn is the world's
    for pos, state in list(blocks.items()):
        if state[0] not in ('minecraft:rail', 'minecraft:torch'):
            continue
        if (pos[0], pos[1] - 1, pos[2]) not in blocks:
            del blocks[pos]
            dropped['a rail or torch on air'] += 1
    return settled, dropped


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the piece')
    args = parser.parse_args(argv[1:])

    table, missing = kit.mapping()
    table.update(EXTRA)
    known = kit.registered()
    missing.update({k: v for k, v in EXTRA.items() if v.split(':', 1)[-1] not in known})
    if missing:
        print('not in the pack, left as they are:', missing)

    blocks, size, low = cut()
    blocks = {p: s for p, s in blocks.items() if s[0] != 'minecraft:air'}
    print('cut from %s: %d cells, %d x %d x %d at %d,%d,%d' % (
        WORLD.name, len(blocks), size[0], size[1], size[2], low[0], low[1], low[2]))

    swapped, dropped = transform(blocks, table)
    settled, settled_dropped = settle(swapped)
    dropped.update(settled_dropped)

    print('%d cells left, %d lamp posts made solid' % (len(swapped), settled))
    for why, n in dropped.most_common():
        print('   -%4d %s' % (n, why))

    vanilla = collections.Counter(s[0].split(':')[-1] for s in swapped.values()
                                  if s[0].startswith('minecraft:'))
    print('vanilla blocks kept:', ', '.join('%s %d' % kv for kv in vanilla.most_common()) or 'none')

    if not args.write:
        print('\n(dry run: nothing written)')
        return 0

    rebased = {(p[0] - low[0], p[1] - low[1], p[2] - low[2]): s for p, s in swapped.items()}
    OUT.parent.mkdir(parents=True, exist_ok=True)
    gb.write_tile(rebased, (0, 0, 0), list(size), OUT, False)
    back, box = gb.blocks_from_template(gb.read_nbt(OUT.read_bytes()))
    same = sum(1 for p, s in rebased.items() if back.get(p) == s)
    print('wrote %s: %d cells read back at %d x %d x %d, %d match' % (
        OUT.relative_to(HERE.parent), len(back), box[0], box[1], box[2], same))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
