#!/usr/bin/env python3
"""Swaps Carn Dum's wall kit into its own materials and cuts the pieces Urugarth needs.

`docs/carn-dum-region.md` asks for a gatehouse 40-60 wide with a 5-7 passage, wall runs 24-32 and a
corner tower 16-20. The owner's `carn_dum_wall.nbt`, in the project's root, was the first of those (it was
removed after the cut, the three pieces below being the record of it): 56
long, 15 tall, 19 deep, a hollow curtain wall with a walkway inside it, a 6-wide passage through it and
a square tower either side of the gate. This tool reads that file and writes three pieces of it:

    carndum/carn_dum_wall_gate.nbt     the whole piece, 56 x 15 x 19, as the gatehouse
    carndum/carn_dum_wall_run.nbt      x 2..19 of it, 18 x 15 x 6: a run whose crenellation turns over
                                       every six columns, so a line of them tiles
    carndum/carn_dum_wall_corner.nbt   the run turned through a right angle and joined at its end,
                                       18 x 15 x 18: the corner the gatehouse's returns meet

and it swaps two pieces the owner dropped in:

    carndum/carn_dum_tower.nbt         the landmark tower for Barad Gularan, 23 x 71 x 23, swapped in place
    carndum/urugarth_wall_tower.nbt    the stepped tower cut from the Medieval wall save at 19 x 61 x 19,
                                       the corner tower for Urugarth's wall runs

**Everything is Carn Dum's own stone.** Cobblestone becomes `cobbled_mountain_stone` with its slab,
stairs and wall; stone bricks become `iron_stone_bricks` with the cracked and chiseled courses and the
iron stone slab and stairs; the tower's nether brick becomes `dark_stone_bricks`; its fence spires become
`morguliron_bars`; spruce logs become `log_fangornoak`; the medieval tower's dark oak becomes Fangorn oak
with its stairs, slabs, fence and gate; and vanilla torches and iron bars go to the mod's own. What is
left alone is what has no Angmar counterpart and is doing its own job: black wool in the tower's core,
its beacons, glowstone, glass and bedrock, and the floor torches of the gate.

A swap between two blocks of different shape drops the state with the name: a fence's `north=true` is not
a bar's `north=low`, so fences that become bars are re-read as `low` and `none`, and the rest are left to
the game to connect when the piece is stood.

    python tools/carn_wall_kit.py            # say what each piece is, write nothing
    python tools/carn_wall_kit.py --write    # write the five files
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))
import grab_build as gb  # noqa: E402

SOURCE = HERE / 'carn_dum_wall.nbt'
STRUCTURES = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
TOWER = STRUCTURES / 'carn_dum_tower.nbt'
WORLD = HERE / 'run/saves/Medieval wall'
URUGARTH_BOX = ((19, 38, 14), (37, 98, 32))

SWAP = {
    'minecraft:cobblestone': 'tolkienmobs:cobbled_mountain_stone',
    'minecraft:cobblestone_slab': 'tolkienmobs:slab_cobbled_mountain_stone',
    'minecraft:cobblestone_stairs': 'tolkienmobs:stairs_cobbled_mountain_stone',
    'minecraft:cobblestone_wall': 'tolkienmobs:wall_cobbled_mountain_stone',
    'minecraft:mossy_cobblestone': 'tolkienmobs:mossy_cobbled_mountain_stone',
    'minecraft:stone_bricks': 'tolkienmobs:iron_stone_bricks',
    'minecraft:cracked_stone_bricks': 'tolkienmobs:cracked_iron_stone_bricks',
    'minecraft:chiseled_stone_bricks': 'tolkienmobs:chiseled_iron_stone_bricks',
    'minecraft:stone_brick_stairs': 'tolkienmobs:stairs_iron_stone_bricks',
    'minecraft:stone_brick_slab': 'tolkienmobs:slab_iron_stone_bricks',
    'minecraft:stone_slab': 'tolkienmobs:slab_mountain_stone',
    'minecraft:nether_bricks': 'tolkienmobs:dark_stone_bricks',
    'minecraft:nether_brick_stairs': 'tolkienmobs:stairs_dark_stone_bricks',
    'minecraft:nether_brick_slab': 'tolkienmobs:slab_dark_stone_bricks',
    'minecraft:iron_bars': 'tolkienmobs:morguliron_bars',
    'minecraft:wall_torch': 'tolkienmobs:wall_torch_fangornoak',
    'minecraft:spruce_log': 'tolkienmobs:log_fangornoak',
    'minecraft:dark_oak_planks': 'tolkienmobs:planks_fangornoak',
    'minecraft:dark_oak_stairs': 'tolkienmobs:stairs_fangornoak',
    'minecraft:dark_oak_slab': 'tolkienmobs:slab_fangornoak',
    'minecraft:dark_oak_fence': 'tolkienmobs:fence_fangornoak',
    'minecraft:dark_oak_log': 'tolkienmobs:log_fangornoak',
    'minecraft:dark_oak_fence_gate': 'tolkienmobs:fence_gate_fangornoak',
}
# A fence is not a bar: these lose their state and are re-read when they become one.
FENCE_LIKE = {'minecraft:nether_brick_fence': 'tolkienmobs:morguliron_bars'}
KEPT = {'minecraft:black_wool', 'minecraft:beacon', 'minecraft:glowstone', 'minecraft:glass',
        'minecraft:bedrock', 'minecraft:torch', 'minecraft:air'}


def read(path):
    return gb.blocks_from_template(gb.read_nbt(path.read_bytes()))


def swap(blocks):
    """Every cell in Carn Dum's materials, with a bar's arms read off a fence's own connections."""
    out = {}
    blocks = {pos: state for pos, state in blocks.items() if state[0] != 'minecraft:air'}
    for pos, state in blocks.items():
        name, props = state[0], dict(state[1]) if len(state) > 1 else {}
        if name in FENCE_LIKE:
            arms = {}
            for side in ('north', 'east', 'south', 'west'):
                if side in props:
                    arms[side] = 'low' if props[side] in ('true', 'low', 'tall') else 'none'
            if 'waterlogged' in props:
                arms['waterlogged'] = props['waterlogged']
            out[pos] = (FENCE_LIKE[name], tuple(sorted(arms.items())))
        elif name in SWAP:
            out[pos] = (SWAP[name], state[1] if len(state) > 1 else ())
        else:
            out[pos] = state
    return out


def crop(blocks, low, high):
    """A box of the piece, moved to its own origin."""
    return {(x - low[0], y - low[1], z - low[2]): state
            for (x, y, z), state in blocks.items()
            if low[0] <= x <= high[0] and low[1] <= y <= high[1] and low[2] <= z <= high[2]}


def turned(blocks):
    """The run through a right angle: x and z exchange, so the wall turns from the x axis onto the z axis."""
    return {(z, y, x): state for (x, y, z), state in blocks.items()}


def joined(first, second):
    """Two arms as one piece: the first's cells, and the second's where the first has none."""
    out = dict(first)
    for pos, state in second.items():
        out.setdefault(pos, state)
    return out


def write(blocks, size, path):
    gb.write_tile(blocks, (0, 0, 0), size, path, False)
    return path


def cells(blocks):
    return len(blocks)


def report(name, blocks, size, path=None):
    left = collections.Counter(state[0] for state in blocks.values()
                               if not state[0].startswith('tolkienmobs:') and state[0] not in KEPT)
    print('%-30s %3d x %3d x %3d  %5d cells' % (name, size[0], size[1], size[2], len(blocks)))
    if left:
        print('   left as they stand: %s' % dict(left))
    if path is not None:
        print('   -> %s' % path.relative_to(HERE).as_posix())


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the pieces')
    args = parser.parse_args(argv[1:])

    if not SOURCE.exists():
        raise SystemExit('%s is gone: the gate, run and corner it cut were written in 56733312 and are committed. '
                         'Put the file back to cut them again.' % SOURCE.name)

    source, source_size = read(SOURCE)
    gate = swap(source)
    report('carn_dum_wall_gate', gate, source_size, STRUCTURES / 'carn_dum_wall_gate.nbt')

    run = swap(crop(source, (2, 0, 1), (19, source_size[1] - 1, 6)))
    report('carn_dum_wall_run', run, (18, source_size[1], 6), STRUCTURES / 'carn_dum_wall_run.nbt')

    corner = joined(run, turned(run))
    report('carn_dum_wall_corner', corner, (18, source_size[1], 18),
           STRUCTURES / 'carn_dum_wall_corner.nbt')

    tower, tower_size = read(TOWER)
    tower_swapped = swap(tower)
    report('carn_dum_tower', tower_swapped, tower_size, TOWER)

    low, high = URUGARTH_BOX
    world, world_size, _ = gb.blocks_from_world(str(WORLD), 'overworld', low, high)
    urugarth = swap(crop(world, low, high))
    urugarth_size = (high[0] - low[0] + 1, high[1] - low[1] + 1, high[2] - low[2] + 1)
    report('urugarth_wall_tower', urugarth, urugarth_size, STRUCTURES / 'urugarth_wall_tower.nbt')

    if not args.write:
        print('\nreport only; pass --write to write the pieces')
        return 0

    pieces = [
        (gate, source_size, STRUCTURES / 'carn_dum_wall_gate.nbt'),
        (run, (18, source_size[1], 6), STRUCTURES / 'carn_dum_wall_run.nbt'),
        (corner, (18, source_size[1], 18), STRUCTURES / 'carn_dum_wall_corner.nbt'),
        (tower_swapped, tower_size, TOWER),
        (urugarth, urugarth_size, STRUCTURES / 'urugarth_wall_tower.nbt'),
    ]
    for blocks, size, path in pieces:
        write(blocks, size, path)
        back, back_size = read(path)
        if back != blocks or tuple(back_size) != tuple(size):
            raise SystemExit('%s came back different from the draw' % path.name)
        stray = sorted({state[0] for state in back.values()
                        if state[0].startswith('minecraft:') and state[0] not in KEPT})
        if stray:
            raise SystemExit('%s still carries %s' % (path.name, stray))
    print('\nwrote %d pieces and read every one back' % len(pieces))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
