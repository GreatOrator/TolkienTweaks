#!/usr/bin/env python3
"""Cuts one house at a time out of the catalogue template and repaints it in the mod's own blocks.

`Templates/nbtstructures/Houses-bloxelizer.nbt` is a plate of 284 by 136 with 26 houses standing on grass,
each one a separate mass, which is what this reads: it finds each house as the blocks joined to each other,
takes its box, drops the ground and the red plot frame it stands in, repaints every timber and every stone
in Carn Dum's own palettes, and writes the house as one template.

    python tools/carn_houses.py --list                      # every house's box, size and count
    python tools/carn_houses.py --pick 0 --out /tmp/one     # cut house 0 into its own file
    python tools/carn_houses.py --pick 0,2 --names timber_a,timber_b \
        --out src/main/resources/data/tolkienmobs/structure/carndum

A block's state is kept across a repaint when the two blocks are the same shape - a stair stays a stair with
its facing and its half, a slab keeps its type - because a roof of stairs turned north would be a ruin. A
block with no shape of its own, or one whose state the new block does not have, is written plain.

What is dropped: the ground the house stands on, the red frame of its plot, and the catalogue's clutter -
command blocks, barriers, bedrock, cake, note blocks, and the like. What is left is listed, so a block the
table below has never met is visible before the house goes anywhere.

    python tools/carn_houses.py --pick 0 --out /tmp/one --report   # say what would happen, write nothing
"""
import argparse
import collections
import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

CATALOGUE = HERE.parent / 'Templates/nbtstructures/Houses-bloxelizer.nbt'
FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'

# The ground a house stands on, and the red frame the catalogue draws round its plot.
GROUND = {
    'grass_block', 'dirt', 'grass_path', 'coarse_dirt', 'podzol', 'mycelium', 'short_grass', 'tall_grass',
    'fern', 'gravel', 'red_terracotta', 'red_wool', 'red_carpet', 'redstone_lamp', 'redstone_wire',
    'redstone_wall_torch',
}

# The catalogue's furniture, machines and toys. None of it belongs in a house the mod ships.
CLUTTER = {
    'command_block', 'barrier', 'bedrock', 'end_portal_frame', 'cake', 'brewing_stand', 'enchanting_table',
    'jukebox', 'note_block', 'anvil', 'cauldron', 'dispenser', 'hopper', 'piston', 'rail', 'detector_rail',
    'tripwire', 'tripwire_hook', 'lever', 'repeater', 'daylight_detector', 'heavy_weighted_pressure_plate',
    'cobweb', 'skeleton_skull', 'flower_pot', 'white_wall_banner', 'ice', 'packed_ice', 'snow_block',
    'gold_block', 'lapis_block', 'emerald_block', 'iron_block', 'coal_block', 'sea_lantern',
    'white_stained_glass', 'light_blue_stained_glass',
}

# The plate's own soil, which is what a house's foot is set into.
SOIL = {'grass_block', 'dirt', 'grass_path', 'coarse_dirt', 'podzol'}

DROP = GROUND | CLUTTER

# Timbers and stones, by the family their name ends in. The mod's own shapes stand in for the catalogue's.
WOOD_STAIRS = 'tolkienmobs:stairs_fangornoak'
WOOD_SLAB = 'tolkienmobs:slab_fangornoak'
STONE = 'tolkienmobs:cobbled_mountain_stone'
STONE_SMOOTH = 'tolkienmobs:smooth_mountain_stone'
STONE_SLAB = 'tolkienmobs:slab_cobbled_mountain_stone'
STONE_STAIRS = 'tolkienmobs:stairs_cobbled_mountain_stone'
ROOF_SLAB = 'tolkienmobs:slab_dark_stone'
ROOF_STAIRS = 'tolkienmobs:stairs_dark_stone'
WINDOW = 'minecraft:glass_pane'

STONE_KINDS = {'stone', 'smooth_stone', 'andesite', 'polished_andesite', 'granite', 'diorite',
               'cobblestone', 'stone_bricks', 'cracked_stone_bricks', 'infested_stone_bricks',
               'mossy_cobblestone', 'chiseled_stone_bricks', 'cobblestone_wall', 'stone_brick_wall'}


def bare(name):
    return name.split(':', 1)[-1]


def repaint(name):
    """The mod's block for one of the catalogue's, or None to drop it."""
    key = bare(name)
    if key in DROP:
        return None
    if key in STONE_KINDS:
        return STONE_SMOOTH if key in ('smooth_stone', 'polished_andesite', 'stone') else STONE
    if key in ('stone_brick_slab', 'cobblestone_slab', 'smooth_stone_slab', 'stone_slab'):
        return STONE_SLAB
    if key in ('stone_brick_stairs', 'cobblestone_stairs'):
        return STONE_STAIRS
    if 'sandstone' in key:
        return STONE_SMOOTH
    if 'glass' in key:
        return WINDOW
    # The catalogue roofs in dark oak and walls in the lighter woods, so the dark oak goes to dark stone
    # and everything else to the chapter's own timber.
    if key.startswith('dark_oak') and (key.endswith('stairs') or key.endswith('slab')):
        return ROOF_STAIRS if key.endswith('stairs') else ROOF_SLAB
    if 'log' in key or key.endswith('_wood') or key == 'wood':
        return 'tolkienmobs:log_fangornoak'
    if 'stripped' in key:
        return 'tolkienmobs:stripped_log_fangornoak'
    if key.endswith('stairs'):
        return WOOD_STAIRS
    if key.endswith('slab'):
        return WOOD_SLAB
    if key.endswith('fence_gate'):
        return 'tolkienmobs:fence_gate_fangornoak'
    if key.endswith('fence'):
        return 'tolkienmobs:fence_fangornoak'
    if key.endswith('trapdoor'):
        return 'tolkienmobs:trapdoor_fangornoak'
    if key.endswith('door'):
        return 'tolkienmobs:door_fangornoak'
    if key.endswith('button'):
        return 'tolkienmobs:fangornoak_button'
    if key.endswith('pressure_plate'):
        return 'tolkienmobs:pressure_plate_fangornoak'
    if 'torch' in key:
        return 'tolkienmobs:wall_torch_fangornoak' if key.startswith('wall_') else 'tolkienmobs:torch_fangornoak'
    if key == 'lantern':
        return 'tolkienmobs:morgul_lantern'
    if key.endswith('planks') or key.endswith('sign') or key in ('planks',):
        return 'tolkienmobs:planks_fangornoak'
    if key.endswith('ladder'):
        return 'tolkienmobs:ladder_fangornoak'
    if key.endswith('barrel'):
        return 'tolkienmobs:barrel_fangornoak'
    if key in ('bookshelf', 'crafting_table', 'furnace', 'chest', 'trapped_chest', 'iron_bars',
               'white_wool', 'gray_wool', 'light_gray_wool', 'green_wool', 'black_wool', 'magenta_wool',
               'brown_carpet', 'white_carpet', 'yellow_carpet', 'gray_carpet', 'red_carpet',
               'light_blue_carpet', 'light_gray_carpet', 'brown_mushroom_block', 'oak_leaves',
               'spruce_leaves', 'jungle_fence', 'iron_trapdoor', 'bed'):
        return None
    return None


# A state keeps the properties the new block also has; one that names a property the new block does not
# carry is written without it, so a stair keeps its facing and a plain block takes none.
KEEP = {'facing', 'half', 'type', 'shape', 'axis', 'open', 'powered', 'waterlogged', 'north', 'south',
        'east', 'west', 'up', 'down', 'in_wall', 'hinge', 'hanging', 'lit', 'face', 'part'}

# The mod's own block names, read out of its registration class: a name it does not have would be written as
# air by the game and the hole would never show in the file.
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'


def houses(blocks):
    """Every house as its own mass of blocks joined to each other, as a box in the catalogue's frame."""
    build = {pos for pos, state in blocks.items() if bare(state[0]) not in DROP}
    seen, found = set(), []
    for start in sorted(build):
        if start in seen:
            continue
        stack, members = [start], []
        seen.add(start)
        while stack:
            x, y, z = stack.pop()
            members.append((x, y, z))
            for step in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                other = (x + step[0], y + step[1], z + step[2])
                if other in build and other not in seen:
                    seen.add(other)
                    stack.append(other)
        if len(members) < 200:
            continue
        xs = [p[0] for p in members]
        ys = [p[1] for p in members]
        zs = [p[2] for p in members]
        found.append((min(xs), min(ys), min(zs), max(xs), max(ys), max(zs), len(members)))
    found.sort(key=lambda box: (box[2] // 20, box[0]))
    return found


def base_of(blocks, box):
    """The course the house stands on: one above the highest ground under its footprint.

    The catalogue's houses were built on the plate's grass, and their stone feet are set into it, so a box
    that starts at the house's lowest block leaves the walls ragged where one foot went deeper than another.
    Cutting one course above the grass makes the template's own bottom flat, which is what a piece dropped on
    flat ground needs.
    """
    x0, y0, z0, x1, y1, z1 = box[:6]
    levels = [y for (x, y, z), state in blocks.items()
              if x0 <= x <= x1 and z0 <= z <= z1 and bare(state[0]) in SOIL]
    return max(levels) + 1 if levels else y0


def cut(blocks, box, swaps=()):
    """One house's box, repainted, with its ground and its clutter gone."""
    x0, y0, z0, x1, y1, z1 = box[:6]
    y0 = base_of(blocks, box)
    out, dropped = {}, collections.Counter()
    for (x, y, z), state in blocks.items():
        if not (x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1):
            continue
        name = repaint(state[0])
        if name is None:
            dropped[bare(state[0])] += 1
            continue
        for old, new in swaps:
            if name == old:
                name = new
                break
        props = tuple(sorted((key, value) for key, value in state[1] if key in KEEP))
        out[(x - x0, y - y0, z - z0)] = (name, props)
    close_foot(out, (x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1))
    return out, dropped, (x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1)


# A column whose lowest block stands this close to the plate is a wall or a sill, and gets stone under it so
# the house stands on flat ground without a gap. One that starts higher is an eave or a jetty, and is left.
FOOT = 5


def close_foot(blocks, size):
    lowest = {}
    for (x, y, z) in blocks:
        lowest[(x, z)] = min(y, lowest.get((x, z), y))
    for (x, z), y in lowest.items():
        if y == 0 or y > FOOT:
            continue
        for fill in range(y):
            blocks[(x, fill, z)] = (STONE, ())


def verify(path, size, expect, registered):
    root = gb.read_nbt(path.read_bytes())
    if tuple(int(v) for v in root['size']) != size:
        raise SystemExit('%s came back as %s, not %s' % (path.name, root['size'], size))
    palette = [gb.state_of(entry) for entry in root['palette']]
    back = {}
    for block in root['blocks']:
        x, y, z = (int(v) for v in block['pos'])
        back[(x, y, z)] = palette[int(block['state'])]
    if back != expect:
        raise SystemExit('%s came back different from the draw' % path.name)
    for state in back.values():
        if bare(state[0]) in DROP:
            raise SystemExit('%s carries %s, which it should have dropped' % (path.name, state[0]))
        if not state[0].startswith('tolkienmobs:') and state[0] != WINDOW:
            raise SystemExit('%s carries the vanilla block %s' % (path.name, state[0]))
        if state[0].startswith('tolkienmobs:') and bare(state[0]) not in registered:
            raise SystemExit('%s carries %s, which the mod does not register' % (path.name, state[0]))
    return back


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--source', default=str(CATALOGUE), help='the catalogue template')
    parser.add_argument('--list', action='store_true', help='say what houses the catalogue holds')
    parser.add_argument('--pick', default='', help='house numbers, comma separated')
    parser.add_argument('--names', default='', help='file names for the picks, comma separated')
    parser.add_argument('--out', default=str(FOLDER), help='the folder to write into')
    parser.add_argument('--swap', action='append', default=[], help='OLD=NEW, repeatable, after the repaint')
    parser.add_argument('--report', action='store_true', help='say what would happen, write nothing')
    args = parser.parse_args(argv[1:])

    root = gb.read_nbt(pathlib.Path(args.source).read_bytes())
    blocks, size = gb.blocks_from_template(root)
    found = houses(blocks)
    if args.list or not args.pick:
        print('%s: %d x %d x %d, %d houses' % (pathlib.Path(args.source).name, *size, len(found)))
        for index, box in enumerate(found):
            x0, y0, z0, x1, y1, z1, count = box
            print('%2d  x %3d..%3d (%2d)  y %2d..%2d (%2d)  z %3d..%3d (%2d)  %6d cells'
                  % (index, x0, x1, x1 - x0 + 1, y0, y1, y1 - y0 + 1, z0, z1, z1 - z0 + 1, count))
        return 0

    picks = [int(v) for v in args.pick.split(',') if v.strip()]
    names = [v.strip() for v in args.names.split(',') if v.strip()]
    if not names:
        names = ['carn_house_%d' % pick for pick in picks]
    if len(names) != len(picks):
        raise SystemExit('--names wants one name for each pick')

    swaps = []
    for pair in args.swap:
        old, _, new = pair.partition('=')
        if not new:
            raise SystemExit('--swap wants OLD=NEW, not %r' % pair)
        swaps.append((old.strip() if ':' in old else 'tolkienmobs:' + old.strip(),
                      new.strip() if ':' in new else 'tolkienmobs:' + new.strip()))

    registered = set(re.findall(r'register[A-Za-z]*\("([a-z0-9_]+)"', BLOCKS.read_text(encoding='utf-8')))

    out = pathlib.Path(args.out)
    for pick, name in zip(picks, names):
        if pick >= len(found):
            raise SystemExit('no house %d in the catalogue' % pick)
        box = found[pick]
        cut_blocks, dropped, kept = cut(blocks, box, swaps)
        counts = collections.Counter(state[0] for state in cut_blocks.values())
        print('%2d  %-22s %d x %d x %d, %d cells, %d kinds'
              % (pick, name, kept[0], kept[1], kept[2], len(cut_blocks), len(counts)))
        for block, count in counts.most_common():
            print('       %-44s %d' % (block, count))
        if dropped:
            print('   dropped: ' + ', '.join('%s %d' % (k, v) for k, v in dropped.most_common()))
        if args.report:
            continue
        path = out / (name + '.nbt')
        out.mkdir(parents=True, exist_ok=True)
        gb.write_tile(cut_blocks, (0, 0, 0), kept, path, False)
        verify(path, kept, cut_blocks, registered)
        print('   wrote %s' % path)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
