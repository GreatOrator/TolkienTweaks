#!/usr/bin/env python3
"""Swaps the owner's six later builds into Carn Dum's materials, in place in `carndum/`.

`docs/carn-dum-region.md` closed its needs list with four things nothing in the pack answered: a house 8-12
wide for Aughaire, a second farmhouse for Fasach-Larran, Urugarth's interior, and the second farm steading
with its own barn. The owner built all six pieces and dropped them into `carndum/`, where this reads them,
renames the palette the way the town kit and the great barn were renamed, and writes each one back:

    carndum/carn_dum_house.nbt        Aughaire's house          19 x 28 x 21
    carndum/carn_dum_farmhouse_2.nbt  Fasach-Larran's farmhouse 18 x 21 x 19
    carndum/carn_dum_farmhouse_3.nbt  the steading's cottage    16 x 19 x 9
    carndum/carn_dum_barn_2.nbt       the steading's barn       26 x 10 x 15
    carndum/carn_dum_barracks.nbt     Urugarth's barracks       41 x 33 x 32
    carndum/carn_dum_storehouse.nbt   Urugarth's storehouse     16 x 17 x 16

**The swap is by material, and it is the kits' swap.** `carn_town_kit` already carries the table from vanilla
stone, cobblestone and stone brick to mountain and iron stone, bricks to dark stone brick, the oak, spruce and
dark oak family to Fangorn oak, iron bars to morguliron and wall torches to the mod's own. What these six add
is the rest of the vanilla palette: **calcite** is the smooth mountain stone the castle's quartz became,
**diorite** the mountain stone andesite already went to, **granite** the iron stone for its warm rust,
**deepslate** in all its cuts the dark stone brick, **nether brick** that brick's stairs, **infested stone
brick** plain iron stone brick (no silverfish in a barracks), **red terracotta** iron stone, **smooth
sandstone** and **quartz** smooth mountain stone, **birch, jungle, mangrove and bamboo** Fangorn oak, **iron
doors** Fangorn doors, **flowering azalea leaves** hardened Fangorn leaves, **soul sand** the dark stone of a
cellar floor and **torches** the mod's own.

**What comes out is the dressing the kits already rule on:** beds, signs, potted plants, the garden flowers,
cakes, lily pads, carpets, redstone dust and its levers, the loom. Nothing here carries text from the world it
came out of, because the signs go with their block entities. The ground the pieces were cut with - grass,
dirt, gravel, water, farmland and the crops on it - stays, and so does the cloth, the chests, barrels, hay,
cauldrons, furnaces and campfires: an orc garrison keeps its stores.

    python tools/carn_dum_builds.py            # say what each piece is and what would change, write nothing
    python tools/carn_dum_builds.py --write    # swap all six and read every one back
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import carn_town_kit as kit  # noqa: E402
import grab_build as gb  # noqa: E402

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'

PIECES = [
    ('carn_dum_house', 'Aughaire\'s house'),
    ('carn_dum_farmhouse_2', 'Fasach-Larran\'s farmhouse'),
    ('carn_dum_farmhouse_3', 'the steading\'s cottage'),
    ('carn_dum_barn_2', 'the steading\'s barn'),
    ('carn_dum_barracks', 'Urugarth\'s barracks'),
    ('carn_dum_storehouse', 'Urugarth\'s storehouse'),
]

# The kit's tables do not reach past the town pieces' palette; these six use the rest of the vanilla set.
EXTRA = {
    # the pale cut stone: the castle's quartz and sandstone went to smooth mountain stone, and so do these
    'minecraft:calcite': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:smooth_sandstone': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:smooth_sandstone_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:smooth_sandstone_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:quartz_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:quartz_slab': 'tolkienmobs:slab_mountain_stone',
    # the grey stone: diorite joins andesite in the mountain stone
    'minecraft:diorite': 'tolkienmobs:mountain_stone',
    'minecraft:polished_diorite': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:diorite_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:diorite_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:diorite_wall': 'tolkienmobs:wall_mountain_stone',
    # the warm stone: granite is the rust vein the castle's cobblestone became
    'minecraft:granite': 'tolkienmobs:iron_stone',
    'minecraft:polished_granite': 'tolkienmobs:smooth_iron_stone',
    'minecraft:granite_stairs': 'tolkienmobs:stairs_iron_stone',
    'minecraft:granite_slab': 'tolkienmobs:slab_iron_stone',
    'minecraft:granite_wall': 'tolkienmobs:wall_iron_stone',
    # the black stone: deepslate in its cuts is the dark stone brick, and nether brick its stairs
    'minecraft:deepslate': 'tolkienmobs:dark_stone',
    'minecraft:polished_deepslate': 'tolkienmobs:smooth_dark_stone',
    'minecraft:deepslate_bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:deepslate_brick_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:deepslate_brick_slab': 'tolkienmobs:slab_dark_stone_bricks',
    'minecraft:deepslate_brick_wall': 'tolkienmobs:wall_dark_stone_bricks',
    'minecraft:deepslate_tiles': 'tolkienmobs:dark_stone_bricks',
    'minecraft:deepslate_tile_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:deepslate_tile_slab': 'tolkienmobs:slab_dark_stone_bricks',
    'minecraft:deepslate_tile_wall': 'tolkienmobs:wall_dark_stone_bricks',
    'minecraft:cracked_deepslate_bricks': 'tolkienmobs:cracked_dark_stone_bricks',
    'minecraft:cracked_deepslate_tiles': 'tolkienmobs:cracked_dark_stone_bricks',
    'minecraft:chiseled_deepslate': 'tolkienmobs:chiseled_dark_stone_bricks',
    'minecraft:nether_bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:nether_brick_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:nether_brick_slab': 'tolkienmobs:slab_dark_stone_bricks',
    'minecraft:nether_brick_wall': 'tolkienmobs:wall_dark_stone_bricks',
    'minecraft:mossy_stone_bricks': 'tolkienmobs:mossy_iron_stone_bricks',
    'minecraft:mossy_stone_brick_stairs': 'tolkienmobs:stairs_mossy_iron_stone_bricks',
    'minecraft:mossy_stone_brick_slab': 'tolkienmobs:slab_mossy_iron_stone_bricks',
    'minecraft:infested_stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:red_terracotta': 'tolkienmobs:iron_stone',
    'minecraft:terracotta': 'tolkienmobs:dark_stone_bricks',
    'minecraft:soul_sand': 'tolkienmobs:dark_stone',
    # the timber these add to the kits' oak, spruce and dark oak
    'minecraft:iron_door': 'tolkienmobs:door_fangornoak',
    'minecraft:flowering_azalea_leaves': 'tolkienmobs:hardened_leaves_fangornoak',
    'minecraft:torch': 'tolkienmobs:torch_fangornoak',
}

for wood in ('birch', 'jungle', 'mangrove', 'bamboo'):
    EXTRA['minecraft:%s_planks' % wood] = 'tolkienmobs:planks_fangornoak'
    EXTRA['minecraft:%s_stairs' % wood] = 'tolkienmobs:stairs_fangornoak'
    EXTRA['minecraft:%s_slab' % wood] = 'tolkienmobs:slab_fangornoak'
    EXTRA['minecraft:%s_fence' % wood] = 'tolkienmobs:fence_fangornoak'
    EXTRA['minecraft:%s_fence_gate' % wood] = 'tolkienmobs:fence_gate_fangornoak'
    EXTRA['minecraft:%s_door' % wood] = 'tolkienmobs:door_fangornoak'
    EXTRA['minecraft:%s_trapdoor' % wood] = 'tolkienmobs:trapdoor_fangornoak'
    EXTRA['minecraft:%s_button' % wood] = 'tolkienmobs:fangornoak_button'
    EXTRA['minecraft:%s_pressure_plate' % wood] = 'tolkienmobs:pressure_plate_fangornoak'
    EXTRA['minecraft:%s_wood' % wood] = 'tolkienmobs:wood_fangornoak'
    EXTRA['minecraft:stripped_%s_wood' % wood] = 'tolkienmobs:stripped_wood_fangornoak'

# A different shape, so the state cannot come with it: the cell is filled and the game lays it as it stands.
RESHAPE = {'minecraft:redstone_torch': 'tolkienmobs:torch_fangornoak'}

# The pieces were cut with the test world's ground; the tufts on it are the yard's, not the building's.
YARD = {'minecraft:short_grass': 'yard grass', 'minecraft:tall_grass': 'yard grass',
        'minecraft:fern': 'yard fern'}

FLOWERS = {
    'minecraft:dandelion', 'minecraft:poppy', 'minecraft:blue_orchid', 'minecraft:allium',
    'minecraft:azure_bluet', 'minecraft:red_tulip', 'minecraft:orange_tulip', 'minecraft:white_tulip',
    'minecraft:pink_tulip', 'minecraft:oxeye_daisy', 'minecraft:cornflower', 'minecraft:lily_of_the_valley',
    'minecraft:rose_bush', 'minecraft:peony', 'minecraft:lilac', 'minecraft:sunflower',
}
CARPETS = ('_carpet',)


def strip_reason(name):
    """What the kits take out, and why; a cell that goes takes its block entity with it."""
    if name in kit.STRIP:
        return kit.STRIP[name]
    if name.startswith('minecraft:potted_'):
        return 'a potted plant'
    if name.endswith('_sign'):
        return 'a sign'
    if name.endswith(CARPETS):
        return 'a carpet'
    if name in FLOWERS:
        return 'a garden flower'
    if name in YARD:
        return YARD[name]
    return None


def transform(blocks, table):
    out, dropped = {}, collections.Counter()
    for pos, state in blocks.items():
        name = state[0]
        why = strip_reason(name)
        if why:
            dropped[why] += 1
            continue
        if name in RESHAPE:
            out[pos] = (RESHAPE[name], ())
        elif name in kit.RESHAPE:
            out[pos] = (kit.RESHAPE[name], ())
        elif name in table:
            out[pos] = (table[name], state[1] if len(state) > 1 else ())
        else:
            out[pos] = state
    return out, dropped


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='swap the pieces in place')
    args = parser.parse_args(argv[1:])

    table, missing = kit.mapping()
    table.update(EXTRA)
    known = kit.registered()
    missing.update({k: v for k, v in EXTRA.items() if v.split(':', 1)[-1] not in known})
    if missing:
        print('not in the pack, left as they are:', missing)
    print('swapping %d vanilla blocks\n' % len(table))

    written = 0
    for name, where in PIECES:
        path = FOLDER / (name + '.nbt')
        blocks, size = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
        swapped, dropped = transform(blocks, table)
        posts = kit.support(swapped)
        c = collections.Counter(state[0] for state in swapped.values())
        left = {n: c[n] for n in c if n.startswith('minecraft:') and n not in kit.KEEP}
        print('%-26s %-30s %3d x %3d x %3d  %5d cells, %d posts'
              % (path.stem, where, size[0], size[1], size[2], len(swapped), posts))
        print('   %s' % ', '.join('%s(%d)' % (n.split(':', 1)[-1], k) for n, k in c.most_common(5)))
        for why, n in dropped.most_common():
            print('   -%4d %s' % (n, why))
        if left:
            print('   left vanilla: %s' % ', '.join('%s %d' % (n.split(':', 1)[-1], k)
                                                 for n, k in sorted(left.items())))
        if args.write:
            gb.write_tile(swapped, (0, 0, 0), list(size), path, False)
            back, box = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
            if back != swapped or tuple(box) != tuple(size):
                raise SystemExit('%s came back different from the swap' % path.name)
            written += 1

    if not args.write:
        print('\nreport only; pass --write to swap the pieces')
        return 0
    print('\nswapped %d pieces in place and read every one back' % written)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
