#!/usr/bin/env python3
"""Copies the six road pieces in the wall's iron stone, cut to 6 wide, and files them beside the originals.

The owner's road kit in `carndum/` is mountain stone and 10 wide. This tool reads each road piece, swaps
every `mountain_stone` name in its palette for the matching `iron_stone` name, and cuts the road pieces
from 10 wide to 6: the two outer columns on each side of every arm come off, and the middle two lines of
worn stone (x 4..5 of the 10-wide road) stay in the middle of the 6-wide paving. The owner asked for this
on 15 December 2026: the 10-wide pieces leave no room on the terrace.

    carn_road_straight_iron.nbt      6 x 2 x 16    middle columns x 2..7; the kerbs and drain stairs go
    carn_road_corner_iron.nbt        6 x 2 x 6     middle columns x 2..7 and rows z 2..7; open west, north
    carn_road_t_iron.nbt             12 x 2 x 12   main run x 2..7 all along; east branch x 8..13, z 5..10
    carn_road_cross_iron.nbt         6 x 2 x 6     middle columns x 2..7 and rows z 2..7; open all four ways
    carn_road_steps_iron.nbt         6 x 7 x 6     middle columns x 2..7; the 5 risers stay as they are
    carn_road_arch_point_iron.nbt    16 x 16 x 2   not a road surface: stone swapped, box and cells unchanged

Every swapped name is checked against the pack's own blocks before the file is written, and each file is
read back and compared with its trimmed source: same box, same cells at their shifted places, same states,
only the stone changed. The mountain-stone road pieces stay 10 wide and are not touched.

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

# The cut from 10 wide to 6, piece by piece, on the source's own box: what to keep, the shift to 0,0, and the
# new box. The straight, the corner, the cross and the steps keep the middle six columns x 2..7; the corner
# and the cross also keep the middle six rows z 2..7. The T keeps its main run x 2..7 for its whole length
# and its east branch x 2..13 across the six branch rows z 5..10, so its 16 x 16 box becomes 12 x 12. The
# arch point is not a road surface and keeps every cell.
TRIM = {
    'carn_road_straight': (lambda x, z: 2 <= x <= 7, (2, 0), (6, 2, 16)),
    'carn_road_corner': (lambda x, z: 2 <= x <= 7 and 2 <= z <= 7, (2, 2), (6, 2, 6)),
    'carn_road_t': (lambda x, z: (2 <= x <= 7 and 2 <= z <= 13)
                              or (8 <= x <= 13 and 5 <= z <= 10), (2, 2), (12, 2, 12)),
    'carn_road_cross': (lambda x, z: 2 <= x <= 7 and 2 <= z <= 7, (2, 2), (6, 2, 6)),
    'carn_road_steps': (lambda x, z: 2 <= x <= 7, (2, 0), (6, 7, 6)),
    'carn_road_arch_point': (lambda x, z: True, (0, 0), (16, 16, 2)),
}


def swap_name(name):
    return name.replace(OLD, NEW)


def trimmed(name, source_root):
    """The iron copy of one road piece, cut to its 6-wide box: (blocks, size, notes)."""
    keep, (dx, dz), size = TRIM[name]
    source_blocks, source_size = gb.blocks_from_template(source_root)
    blocks = {}
    for (x, y, z), state in source_blocks.items():
        if not keep(x, z):
            continue
        blocks[(x - dx, y, z - dz)] = (swap_name(state[0]), state[1])
    return blocks, size


def verify(name, source_root, written_root, known):
    keep, (dx, dz), size = TRIM[name]
    source_blocks, _ = gb.blocks_from_template(source_root)
    written_blocks, written_size = gb.blocks_from_template(written_root)
    if written_size != size:
        return 'size reads %s, not %s' % (written_size, size)
    want = {}
    for (x, y, z), state in source_blocks.items():
        if keep(x, z):
            want[(x - dx, y, z - dz)] = (swap_name(state[0]), state[1])
    if set(written_blocks) != set(want):
        missing = sorted(set(want) - set(written_blocks))
        extra = sorted(set(written_blocks) - set(want))
        return 'cells differ: %d missing %s, %d extra %s' % (
            len(missing), missing[:3], len(extra), extra[:3])
    for pos, state in want.items():
        if written_blocks[pos] != state:
            return 'block at %s reads %s, not %s' % (pos, written_blocks[pos], state)
    for entry in written_root['palette']:
        name_ = entry.get('Name', 'minecraft:air')
        if not name_.startswith('tolkienmobs:') or name_.split(':', 1)[1] not in known:
            return 'the pack does not register %s' % name_
    if len(written_root.get('entities', [])) != 0:
        return 'the copy carries entities'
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
        blocks, size = trimmed(name, root)
        source_blocks, source_size = gb.blocks_from_template(root)
        changes = collections.Counter()
        for entry in root['palette']:
            before = entry.get('Name', 'minecraft:air')
            after = swap_name(before)
            if before != after:
                changes[(before.split(':', 1)[-1], after.split(':', 1)[-1])] += 1
        missing = sorted(state[0] for state in blocks.values()
                         if not state[0].startswith('tolkienmobs:')
                         or state[0].split(':', 1)[1] not in known)
        print('%-30s %2d x %2d x %2d  %3d cells  (source %2d x %2d x %2d, %3d cells)' % (
            target.name, size[0], size[1], size[2], len(blocks),
            source_size[0], source_size[1], source_size[2], len(source_blocks)))
        if not changes:
            raise SystemExit('%s has no mountain stone to swap' % source.name)
        for (before, after), count in sorted(changes.items()):
            print('   %-38s -> %-30s %d palette entries' % (before, after, count))
        if missing:
            raise SystemExit('%s would use %s, which the pack does not register' % (target.name, missing))
        if args.write:
            gb.write_tile(blocks, (0, 0, 0), size, target, False)
            back = gb.read_nbt(target.read_bytes())
            problem = verify(name, root, back, known)
            if problem:
                raise SystemExit('%s came back different: %s' % (target.name, problem))
            print('   wrote %s and read back %d cells matching the cut, only the stone swapped'
                  % (target.name, len(blocks)))

    if not args.write:
        print('\nreport only; pass --write to write all six copies')
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
