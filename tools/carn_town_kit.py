#!/usr/bin/env python3
"""Swaps the pack's own town and village pieces into Carn Dum's materials, and files them under carndum/.

`docs/carn-dum-region.md` asks, after the gate and wall runs, for a town kit for Himbar and imlad Balchorth
and a village kit for Aughaire and Gorthwail: houses, a hall, a well, a farm, a watchtower and the barrow.
The pack already builds all of those - the `orcs/` pieces are orc work in vanilla stone and oak, and
`micheldelving/well` and `key_structures/tombom` are pieces of their own - so this does not draw anything new.
It reads each source, renames its palette, and writes the copy into `carndum/`:

    carndum/carn_town_house_a.nbt    orcs/orc_hut        20 x 19 x 19
    carndum/carn_town_house_b.nbt    orcs/orc_hall_2     15 x 14 x 20
    carndum/carn_town_hut.nbt        orcs/orc_tent       13 x 12 x 14
    carndum/carn_town_hall.nbt       orcs/orc_hall       35 x 34 x 22
    carndum/carn_town_well.nbt       micheldelving/well  12 x 11 x 14
    carndum/carn_village_farm.nbt    orcs/orc_farm       16 x 16 x 28
    carndum/carn_village_tower.nbt   orcs/orc_tower      12 x 22 x 13
    carndum/carn_barrow.nbt          key_structures/tombom  27 x 20 x 25

and rewrites one in place, `carndum/carn_dum_farmhouse.nbt`, which the owner put there themselves.

**The swap is by material, not by piece.** Vanilla stone goes to Angmar's mountain stone, cobblestone to
cobbled mountain stone, stone brick to iron stone brick with its cracked, chiseled and cut courses, bricks to
dark stone brick, smooth sandstone to smooth mountain stone; oak and spruce - logs, planks, stairs, slabs,
fences, gates, doors, trapdoors, buttons, plates, ladders - all go to Fangorn oak; iron bars to morguliron;
wall torches to the mod's own. Every target is read out of `TolkienBlocks` before it is used, so a name the
pack does not have is dropped from the map and printed rather than written into a piece.

What is left as it stands is the ground and the crops - dirt, grass, podzol, farmland, wheat, grass, water,
sand and gravel - and the dressing an orc would keep: wool, chests, barrels, crafting tables, furnaces,
torches, glass, bone and skulls. Red wool is the orcs' own colour and reads as a banner in Angmar as well as
it did where it came from, so it is not repainted.  **What is not kept is the hobbit dressing the pieces'
authors left in them.** A bookshelf, a hopper, a piston and a trapped chest fill a whole cell of a wall or
floor, so they are reshaped rather than removed - a barrel where a bookshelf was, planks where the piston was
- and the stone stays where it is. The things that stand in open air go, cell and all, leaving the stone
behind them: garden flowers and potted plants, the signs, a cake, the beds, the lily pads, redstone dust and
its levers, the loom and the carpets. Sign block entities go with the signs, so no piece carries text from the
world it came out of.

    python tools/carn_town_kit.py            # say what each piece is and what would change, write nothing
    python tools/carn_town_kit.py --write    # write the nine files
"""
import argparse
import collections
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))
import grab_build as gb  # noqa: E402

STRUCTURE = HERE / 'src/main/resources/data/tolkienmobs/structure'
OUT = STRUCTURE / 'carndum'
BLOCKS = HERE / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

PIECES = [
    ('orcs/orc_hut', 'carn_town_house_a'),
    ('orcs/orc_hall_2', 'carn_town_house_b'),
    ('orcs/orc_tent', 'carn_town_hut'),
    ('orcs/orc_hall', 'carn_town_hall'),
    ('micheldelving/well', 'carn_town_well'),
    ('orcs/orc_farm', 'carn_village_farm'),
    ('orcs/orc_tower', 'carn_village_tower'),
    ('key_structures/tombom', 'carn_barrow'),
]
IN_PLACE = ['carndum/carn_dum_farmhouse']

STONE = {
    'minecraft:stone': 'tolkienmobs:mountain_stone',
    'minecraft:smooth_stone': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:stone_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:stone_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:stone_button': 'tolkienmobs:mountain_stone_button',
    'minecraft:stone_pressure_plate': 'tolkienmobs:pressure_plate_mountain_stone',
    'minecraft:cobblestone': 'tolkienmobs:cobbled_mountain_stone',
    'minecraft:cobblestone_slab': 'tolkienmobs:slab_cobbled_mountain_stone',
    'minecraft:cobblestone_stairs': 'tolkienmobs:stairs_cobbled_mountain_stone',
    'minecraft:cobblestone_wall': 'tolkienmobs:wall_cobbled_mountain_stone',
    'minecraft:mossy_cobblestone': 'tolkienmobs:mossy_cobbled_mountain_stone',
    'minecraft:stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:cracked_stone_bricks': 'tolkienmobs:cracked_iron_stone_bricks',
    'minecraft:chiseled_stone_bricks': 'tolkienmobs:chiseled_iron_stone_bricks',
    'minecraft:stone_brick_slab': 'tolkienmobs:slab_iron_stone_bricks',
    'minecraft:stone_brick_stairs': 'tolkienmobs:stairs_iron_stone_bricks',
    'minecraft:stone_brick_wall': 'tolkienmobs:wall_iron_stone_bricks',
    'minecraft:bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:brick_slab': 'tolkienmobs:slab_dark_stone_bricks',
    'minecraft:brick_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:brick_wall': 'tolkienmobs:wall_dark_stone_bricks',
    'minecraft:smooth_sandstone': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:petrified_oak_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:smooth_stone_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:mossy_cobblestone_wall': 'tolkienmobs:wall_mossy_cobbled_mountain_stone',
    'minecraft:andesite': 'tolkienmobs:mountain_stone',
    'minecraft:polished_andesite': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:polished_andesite_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:polished_andesite_stairs': 'tolkienmobs:stairs_mountain_stone',
    'minecraft:cut_sandstone': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:quartz_block': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:netherrack': 'tolkienmobs:dark_stone',
    'minecraft:oak_leaves': 'tolkienmobs:hardened_leaves_fangornoak',
    'minecraft:spruce_leaves': 'tolkienmobs:hardened_leaves_fangornoak',
}

# Same shape, so the state goes with the name: an iron trapdoor for a Fangorn one, a torch for a pitch one.
STONE.update({
    'minecraft:iron_trapdoor': 'tolkienmobs:trapdoor_fangornoak',
    'minecraft:redstone_wall_torch': 'tolkienmobs:wall_torch_fangornoak',
    'minecraft:player_head': 'minecraft:skeleton_skull',
})

# A different shape: the state cannot go with it, so the cell is filled and the game lays it as it stands.
RESHAPE = {
    'minecraft:bookshelf': 'tolkienmobs:barrel_fangornoak',
    'minecraft:hopper': 'tolkienmobs:barrel_fangornoak',
    'minecraft:piston': 'tolkienmobs:planks_fangornoak',
    'minecraft:trapped_chest': 'minecraft:chest',
}

# Hobbit dressing that has no place in an orc town and stands in open air: the cell goes, the stone does not.
STRIP = {
    'minecraft:sunflower': 'a hobbit garden flower',
    'minecraft:lilac': 'a hobbit garden flower',
    'minecraft:flower_pot': 'a potted flower',
    'minecraft:potted_dandelion': 'a potted flower',
    'minecraft:oak_sign': 'a hobbit sign',
    'minecraft:oak_wall_sign': 'a hobbit sign',
    'minecraft:spruce_wall_sign': 'a hobbit sign',
    'minecraft:cake': 'a cake',
    'minecraft:red_bed': 'a hobbit bed',
    'minecraft:lily_pad': 'a pond lily',
    'minecraft:redstone_wire': 'redstone dust',
    'minecraft:lever': 'a lever',
    'minecraft:piston_head': 'an extended piston',
    'minecraft:loom': 'a loom',
    'minecraft:white_carpet': 'a carpet',
    'minecraft:brown_carpet': 'a carpet',
    'minecraft:gray_carpet': 'a carpet',
    'minecraft:green_carpet': 'a carpet',
}
WOOD = {}
for wood in ('oak', 'spruce', 'dark_oak'):
    WOOD['minecraft:%s_log' % wood] = 'tolkienmobs:log_fangornoak'
    WOOD['minecraft:stripped_%s_log' % wood] = 'tolkienmobs:stripped_log_fangornoak'
    WOOD['minecraft:%s_planks' % wood] = 'tolkienmobs:planks_fangornoak'
    WOOD['minecraft:%s_stairs' % wood] = 'tolkienmobs:stairs_fangornoak'
    WOOD['minecraft:%s_slab' % wood] = 'tolkienmobs:slab_fangornoak'
    WOOD['minecraft:%s_fence' % wood] = 'tolkienmobs:fence_fangornoak'
    WOOD['minecraft:%s_fence_gate' % wood] = 'tolkienmobs:fence_gate_fangornoak'
    WOOD['minecraft:%s_door' % wood] = 'tolkienmobs:door_fangornoak'
    WOOD['minecraft:%s_trapdoor' % wood] = 'tolkienmobs:trapdoor_fangornoak'
    WOOD['minecraft:%s_button' % wood] = 'tolkienmobs:fangornoak_button'
    WOOD['minecraft:%s_pressure_plate' % wood] = 'tolkienmobs:pressure_plate_fangornoak'
WOOD['minecraft:ladder'] = 'tolkienmobs:ladder_fangornoak'
METAL = {
    'minecraft:iron_bars': 'tolkienmobs:morguliron_bars',
    'minecraft:wall_torch': 'tolkienmobs:wall_torch_fangornoak',
}

KEEP = {
    'minecraft:air', 'minecraft:cave_air', 'minecraft:void_air', 'minecraft:water',
    'minecraft:dirt', 'minecraft:coarse_dirt', 'minecraft:rooted_dirt', 'minecraft:podzol',
    'minecraft:grass_block', 'minecraft:farmland', 'minecraft:wheat', 'minecraft:short_grass',
    'minecraft:tall_grass', 'minecraft:fern', 'minecraft:dead_bush', 'minecraft:sand',
    'minecraft:gravel', 'minecraft:clay', 'minecraft:snow',
    'minecraft:red_wool', 'minecraft:white_wool', 'minecraft:black_wool', 'minecraft:brown_wool',
    'minecraft:chest', 'minecraft:trapped_chest', 'minecraft:barrel', 'minecraft:crafting_table',
    'minecraft:furnace', 'minecraft:torch', 'minecraft:glass', 'minecraft:glass_pane',
    'minecraft:iron_block', 'minecraft:anvil', 'minecraft:cauldron', 'minecraft:hopper',
    'minecraft:lantern', 'minecraft:campfire', 'minecraft:lava', 'minecraft:bone_block',
    'minecraft:cobweb', 'minecraft:spawner', 'minecraft:fire',
    'minecraft:skeleton_skull', 'minecraft:hay_block', 'minecraft:blast_furnace', 'minecraft:iron_chain',
    'minecraft:glowstone',
}


def registered():
    """Every block name the mod registers, read out of TolkienBlocks."""
    text = BLOCKS.read_text(encoding='utf-8')
    return set(re.findall(r'register(?:Block|NoItem)\("([a-z0-9_]+)"', text))


def mapping():
    known = registered()
    wanted = {}
    wanted.update(STONE)
    wanted.update(WOOD)
    wanted.update(METAL)
    wanted.update(RESHAPE)
    # A vanilla target needs no check; a mod one is only used if the mod registers it.
    dropped = {old: new for old, new in wanted.items()
               if new.startswith('tolkienmobs:') and new.split(':', 1)[-1] not in known}
    return {old: new for old, new in wanted.items() if old not in dropped}, dropped


def read(path):
    return gb.blocks_from_template(gb.read_nbt(path.read_bytes()))


# What the pack stands on a fence post and the game will not: a torch needs a solid top face, a fence post
# has none. The post becomes a log of the same height, so the light stays and nothing is left in the air.
STANDS = {'minecraft:torch', 'minecraft:soul_torch', 'minecraft:lantern', 'minecraft:campfire',
          'minecraft:redstone_torch'}


def support(blocks):
    posts = 0
    for pos, state in list(blocks.items()):
        if state[0] not in STANDS:
            continue
        if any(p[0] == 'hanging' and p[1] == 'true' for p in (state[1] if len(state) > 1 else ())):
            continue
        below_pos = (pos[0], pos[1] - 1, pos[2])
        below = blocks.get(below_pos)
        if below is None:
            continue
        name = below[0].split(':')[-1]
        if (name.endswith('_fence') or name.endswith('_fence_gate') or name.startswith('fence_')
                or name.startswith('fence_gate_')):
            blocks[below_pos] = ('tolkienmobs:log_fangornoak', ())
            posts += 1
    return posts


def swap(blocks, table):
    out = {}
    stripped = 0
    for pos, state in blocks.items():
        name, props = state[0], state[1] if len(state) > 1 else ()
        if name in STRIP:
            stripped += 1
            continue
        if name in RESHAPE:
            out[pos] = (RESHAPE[name], ())
        elif name in table:
            out[pos] = (table[name], props)
        else:
            out[pos] = state
    return out, stripped


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the pieces')
    args = parser.parse_args(argv[1:])

    table, dropped = mapping()
    if dropped:
        print('not in the pack, left as they are:', dropped)
    print('swapping %d vanilla blocks\n' % len(table))

    jobs = [(STRUCTURE / (source + '.nbt'), OUT / (name + '.nbt'), source)
            for source, name in PIECES]
    jobs += [(STRUCTURE / (rel + '.nbt'), STRUCTURE / (rel + '.nbt'), rel) for rel in IN_PLACE]

    written = 0
    for source, path, rel in jobs:
        blocks, size = read(source)
        swapped, stripped = swap(blocks, table)
        posts = support(swapped)
        c = collections.Counter(state[0] for state in swapped.values())
        left = collections.Counter(name for name in c
                                   if name.startswith('minecraft:') and name not in KEEP)
        print('%-30s from %-26s %3d x %3d x %3d  %5d cells, %d stripped, %d posts'
              % (path.stem, rel, size[0], size[1], size[2], len(swapped), stripped, posts))
        print('   %s' % ', '.join('%s(%d)' % (name.split(':', 1)[-1], n) for name, n in c.most_common(5)))
        if left:
            print('   left vanilla: %s' % dict(left))
        if args.write:
            gb.write_tile(swapped, (0, 0, 0), size, path, False)
            back, back_size = read(path)
            if back != swapped or tuple(back_size) != tuple(size):
                raise SystemExit('%s came back different from the swap' % path.name)
            written += 1

    if not args.write:
        print('\nreport only; pass --write to write the pieces')
        return 0
    print('\nwrote %d pieces and read every one back' % written)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
