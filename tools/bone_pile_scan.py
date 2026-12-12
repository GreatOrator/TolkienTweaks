#!/usr/bin/env python3
"""Finds the bone pile the owner built by hand, and prints how it is made.

An item frame is an entity, not a block, so it is not in the region files a piece is cut from: the game
keeps it under the world's `entities` folder, and a piece cannot carry one. This reads those files and
prints every frame's position, its facing and what sits in it. It then prints the blocks in a small box
round the frames, so the heap of bones under them can be read off as a list of cells.

    python tools/bone_pile_scan.py --world "run/saves/Mod Test" --frames
    python tools/bone_pile_scan.py --world "run/saves/Mod Test" --around 12,60,-30 --box 6
"""
import argparse
import pathlib
import sys
from collections import Counter

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

RAW = False


def entities_dir(world, dimension):
    """The entity region folder for a world, in the 26.1 layout or the older one."""
    root = pathlib.Path(world)
    if dimension in ('', 'overworld', 'minecraft:overworld'):
        return root / 'dimensions' / 'minecraft' / 'overworld' / 'entities'
    namespace, _, name = dimension.partition(':')
    return root / 'dimensions' / (namespace or 'minecraft') / name / 'entities'


def item_of(entity):
    """What an entity holds, as the item's name and count, or nothing."""
    for key in ('Item', 'item'):
        held = entity.get(key)
        if isinstance(held, dict):
            return held.get('id', '?'), int(held.get('count', 1))
    return None


def frames(world, dimension):
    """Every item frame and painting in the world, as (pos, id, facing, held)."""
    folder = entities_dir(world, dimension)
    if not folder.is_dir():
        raise SystemExit('no entities folder at %s' % folder)
    found = []
    files = 0
    for path in sorted(folder.glob('r.*.*.mca')):
        files += 1
        for local_x, local_z, chunk in gb.read_region(path):
            for entity in chunk.get('Entities', []):
                kind = entity.get('id', '')
                if 'frame' not in kind and 'painting' not in kind:
                    continue
                pos = tuple(int(v) for v in entity.get('Pos', (0, 0, 0)))
                facing = entity.get('Facing', entity.get('facing', '?'))
                found.append((pos, kind, str(facing), item_of(entity),
                              bool(entity.get('Invisible', entity.get('invisible', 0)))))
                if RAW:
                    print('    %s' % entity)
    return found, files


def box(world, dimension, centre, reach):
    """The blocks round a point, printed one layer at a time from the top down."""
    low = tuple(centre[axis] - reach for axis in range(3))
    high = tuple(centre[axis] + reach for axis in range(3))
    blocks, size, _ = gb.blocks_from_world(world, dimension, low, high)
    print('  box x %d..%d y %d..%d z %d..%d' % (low[0], high[0], low[1], high[1], low[2], high[2]))
    for y in range(high[1], low[1] - 1, -1):
        rows = []
        for z in range(low[2], high[2] + 1):
            line = []
            for x in range(low[0], high[0] + 1):
                state = blocks.get((x, y, z))
                name = state[0].split(':', 1)[-1] if state else 'air'
                line.append(name)
            if any(name != 'air' for name in line):
                rows.append((z, line))
        if rows:
            print('  y %d' % y)
            for z, line in rows:
                print('    z %3d  %s' % (z, ' '.join('%-18s' % name for name in line)))
    counts = Counter(state[0] for state in blocks.values() if state[0] != 'minecraft:air')
    print('  blocks there:')
    for name, count in counts.most_common():
        print('    %-44s %d' % (name, count))
    return blocks


def main():
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--world', required=True, help='saved world folder (the one holding level.dat)')
    parser.add_argument('--dim', default='', help='dimension folder; blank for the overworld')
    parser.add_argument('--frames', action='store_true', help='list every item frame in the world')
    parser.add_argument('--around', help='read the blocks round a point, x,y,z')
    parser.add_argument('--box', type=int, default=6, help='how far round that point to read (default 6)')
    parser.add_argument('--cells', action='store_true', help='print every block in the box as one cell a line')
    parser.add_argument('--raw', action='store_true', help='print each frame exactly as the world keeps it')
    args = parser.parse_args()

    if args.frames:
        global RAW
        RAW = args.raw
        found, files = frames(args.world, args.dim)
        print('  %d entity region files, %d frames or paintings' % (files, len(found)))
        for pos, kind, facing, held, hidden in found:
            print('    %-28s x %5d y %4d z %6d  facing %-6s %s %s'
                  % (kind, pos[0], pos[1], pos[2], facing,
                     'invisible' if hidden else 'shown    ',
                     '%s x%d' % held if held else 'empty'))

    if args.around:
        centre = tuple(int(v) for v in args.around.split(','))
        if args.cells:
            low = tuple(centre[axis] - args.box for axis in range(3))
            high = tuple(centre[axis] + args.box for axis in range(3))
            blocks, _, _ = gb.blocks_from_world(args.world, args.dim, low, high)
            for pos in sorted(blocks):
                state = blocks[pos]
                if state[0] == 'minecraft:air':
                    continue
                props = ','.join('%s=%s' % pair for pair in state[1])
                print('    %5d %4d %6d  %s%s'
                      % (pos[0], pos[1], pos[2], state[0], '  [' + props + ']' if props else ''))
        else:
            box(args.world, args.dim, centre, args.box)
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
