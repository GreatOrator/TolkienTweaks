#!/usr/bin/env python3
"""Copies the six road pieces in the wall's iron stone, and files them beside the originals.

The owner's road kit in `carndum/` is mountain stone. This tool reads each road piece, swaps every
`mountain_stone` name in its palette for the matching `iron_stone` name, and writes the copy back into
`carndum/` with `_iron` on its name. The blocks, their positions and their states stay as they are.

    carn_road_straight_iron.nbt      10 x 2 x 16
    carn_road_corner_iron.nbt        10 x 2 x 10
    carn_road_t_iron.nbt             16 x 2 x 16
    carn_road_cross_iron.nbt         10 x 2 x 10
    carn_road_steps_iron.nbt         10 x 7 x 6
    carn_road_arch_point_iron.nbt    16 x 16 x 2

Every swapped name is checked against the pack's own blocks before the file is written, and each file
is read back and compared with its source: same size, same blocks, same states, only the stone changed.

    python tools/carn_road_iron.py            # say what the copies are, write nothing
    python tools/carn_road_iron.py --write    # write all six and read each one back
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import carn_town_kit as kit  # noqa: E402
import grab_build as gb  # noqa: E402

OUT = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
SOURCES = (
    'carn_road_straight',
    'carn_road_corner',
    'carn_road_t',
    'carn_road_cross',
    'carn_road_steps',
    'carn_road_arch_point',
)
OLD = 'mountain_stone'
NEW = 'iron_stone'


def swap_name(name):
    return name.replace(OLD, NEW)


def copy_piece(root):
    """The same template with every palette name's mountain stone turned to iron stone."""
    out = dict(root)
    palette = gb.NbtList(10, [])
    for entry in root['palette']:
        made = dict(entry)
        made['Name'] = swap_name(entry.get('Name', 'minecraft:air'))
        palette.append(made)
    out['palette'] = palette
    return out


def verify(source_root, written_root, known):
    a = gb.blocks_from_template(source_root)
    b = gb.blocks_from_template(written_root)
    if a[1] != b[1]:
        return 'size reads %s, not %s' % (b[1], a[1])
    if set(a[0]) != set(b[0]):
        return 'the block positions differ'
    for pos, state in a[0].items():
        want = (swap_name(state[0]), state[1])
        if b[0][pos] != want:
            return 'block at %s reads %s, not %s' % (pos, b[0][pos], want)
    for entry in written_root['palette']:
        name = entry.get('Name', 'minecraft:air')
        if not name.startswith('tolkienmobs:') or name.split(':', 1)[1] not in known:
            return 'the pack does not register %s' % name
    if len(source_root.get('entities', [])) != len(written_root.get('entities', [])):
        return 'the entity count differs'
    return None


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write all six copies')
    args = parser.parse_args(argv[1:])

    known = kit.registered()
    for name in SOURCES:
        source = OUT / (name + '.nbt')
        target = OUT / (name + '_iron.nbt')
        root = gb.read_nbt(source.read_bytes())
        out = copy_piece(root)
        blocks, size = gb.blocks_from_template(root)
        changes = collections.Counter()
        for entry in root['palette']:
            before = entry.get('Name', 'minecraft:air')
            after = swap_name(before)
            if before != after:
                changes[(before.split(':', 1)[-1], after.split(':', 1)[-1])] += 1
        missing = sorted(after for after in
                         {swap_name(e.get('Name', 'minecraft:air')) for e in root['palette']}
                         if not after.startswith('tolkienmobs:')
                         or after.split(':', 1)[1] not in known)
        print('%-24s  %2d x %2d x %2d  %4d cells' % (target.name, size[0], size[1], size[2], len(blocks)))
        if not changes:
            raise SystemExit('%s has no mountain stone to swap' % source.name)
        for (before, after), count in sorted(changes.items()):
            print('   %-38s -> %-30s %d palette entries' % (before, after, count))
        if missing:
            raise SystemExit('%s would use %s, which the pack does not register' % (target.name, missing))
        if args.write:
            target.write_bytes(gb.write_nbt(out))
            back = gb.read_nbt(target.read_bytes())
            problem = verify(root, back, known)
            if problem:
                raise SystemExit('%s came back different: %s' % (target.name, problem))
            print('   wrote %s and read back %d cells matching, only the stone swapped'
                  % (target.name, len(blocks)))

    if not args.write:
        print('\nreport only; pass --write to write all six copies')
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
