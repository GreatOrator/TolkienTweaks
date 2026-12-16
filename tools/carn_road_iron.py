#!/usr/bin/env python3
"""Copies the six road pieces in the wall's iron stone, cut from 10 wide to 6, and files them beside the originals.

The owner's road kit in `carndum/` is mountain stone and 10 wide. This tool reads each road piece, swaps
every `mountain_stone` name in its palette for the matching `iron_stone` name, and cuts the iron copies
from 10 wide to 6. The owner asked for this on 15 December 2026: the 10-wide pieces leave no room on the
terrace. He keeps the kerb and the drain gutter and takes out the two cobbled paving lanes on each side of
the worn stone, so a 6-wide road reads kerb, gutter, worn stone, worn stone, gutter, kerb.

    carn_road_straight_iron.nbt      6 x 2 x 16    old columns 0, 1, 4, 5, 8, 9 → 0..5; rows 0..15
    carn_road_corner_iron.nbt        6 x 2 x 6     the same lanes on x and z; open west and north
    carn_road_t_iron.nbt             12 x 2 x 12   main run lanes on x; east branch old columns 10..15 →
                                                   6..11; the branch's cobble rows 5, 6, 9, 10 come out
    carn_road_cross_iron.nbt         6 x 2 x 6     the same lanes on x and z; open all four ways
    carn_road_steps_iron.nbt         6 x 7 x 6     middle columns x 2..7, the stair treads; risers unchanged
    carn_road_arch_point_iron.nbt    12 x 16 x 2   the posts stay 2 wide at each edge and the arch top is
                                                   squeezed from 14 columns to 10; the opening is 8 wide

The kerb cap sits at row 1 on the kerb columns, as in the owner's pieces. The mountain-stone road pieces
stay 10 wide and are not touched.

Every swapped name is checked against the pack's own blocks before the file is written. Each file is read
back and compared with the cells this tool cut from its source, and the open edges of the straight, corner,
T and cross are checked against the straight's own 6-wide section so the pieces join.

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

# One 10-wide road section, edge to edge: 0 kerb, 1 gutter, 2-3 cobble, 4-5 worn stone, 6-7 cobble,
# 8 gutter, 9 kerb. The iron copy keeps the kerb, the gutter and the worn stone: 0,1,4,5,8,9 → 0..5.
LANE = {0: 0, 1: 1, 4: 2, 5: 3, 8: 4, 9: 5}
# The T's old rows kept, in order: the branch's cobble rows 5, 6, 9 and 10 come out, which also brings the
# main run from 16 rows to 12.
T_ROWS = (0, 1, 2, 3, 4, 7, 8, 11, 12, 13, 14, 15)
# The arch point's old column to its new column: the 2-wide posts at both edges stay 2 wide, and the arch
# top's 12 inner columns fold to 8, so the old 16 columns become 12.
ARCH_COLS = (0, 1, 2, 2, 3, 4, 4, 5, 6, 7, 7, 8, 9, 9, 10, 11)

SIZES = {
    'carn_road_straight': (6, 2, 16),
    'carn_road_corner': (6, 2, 6),
    'carn_road_t': (12, 2, 12),
    'carn_road_cross': (6, 2, 6),
    'carn_road_steps': (6, 7, 6),
    'carn_road_arch_point': (12, 16, 2),
}


def swap_name(name):
    return name.replace(OLD, NEW)


def cut_cell(name, x, z):
    """Where one old column goes in the iron copy, or None when the cut takes it out."""
    if name == 'carn_road_straight':
        return (LANE[x], z) if x in LANE else None
    if name in ('carn_road_corner', 'carn_road_cross'):
        return (LANE[x], LANE[z]) if x in LANE and z in LANE else None
    if name == 'carn_road_steps':
        return (x - 2, z) if 2 <= x <= 7 else None
    if name == 'carn_road_t':
        if z not in T_ROWS:
            return None
        nz = T_ROWS.index(z)
        if x in LANE:
            return (LANE[x], nz)
        if 10 <= x <= 15:
            return (x - 4, nz)
        return None
    if name == 'carn_road_arch_point':
        return (ARCH_COLS[x], z)
    raise KeyError(name)


def trimmed(name, source_root):
    """The iron copy of one road piece, cut to its 6-wide box: (blocks, size, notes)."""
    source_blocks, _ = gb.blocks_from_template(source_root)
    size = SIZES[name]
    blocks = {}
    notes = []
    for (x, y, z), state in source_blocks.items():
        spot = cut_cell(name, x, z)
        if spot is None:
            continue
        pos = (spot[0], y, spot[1])
        made = (swap_name(state[0]), state[1])
        if pos in blocks and blocks[pos] != made:
            # Two old columns fold into one: the arch ring (logs, stairs) stays, the bars lattice yields.
            bars = 'morguliron_bars'
            notes.append((pos, blocks[pos][0].split(':', 1)[-1], made[0].split(':', 1)[-1]))
            if bars in blocks[pos][0] and bars not in made[0]:
                blocks[pos] = made
            elif bars in made[0] and bars not in blocks[pos][0]:
                pass
            else:
                raise SystemExit('%s: %s and %s fold onto %s' % (name, blocks[pos][0], made[0], pos))
        else:
            blocks[pos] = made
    return blocks, size, notes


def verify(name, source_root, written_root, known):
    keep_blocks, size, _ = trimmed(name, source_root)
    written_blocks, written_size = gb.blocks_from_template(written_root)
    if written_size != size:
        return 'size reads %s, not %s' % (written_size, size)
    if written_blocks != keep_blocks:
        missing = sorted(set(keep_blocks) - set(written_blocks))
        extra = sorted(set(written_blocks) - set(keep_blocks))
        return 'cells differ: %d missing %s, %d extra %s' % (
            len(missing), missing[:3], len(extra), extra[:3])
    for entry in written_root['palette']:
        name_ = entry.get('Name', 'minecraft:air')
        if not name_.startswith('tolkienmobs:') or name_.split(':', 1)[1] not in known:
            return 'the pack does not register %s' % name_
    if len(written_root.get('entities', [])) != 0:
        return 'the copy carries entities'
    return None


def section(blocks, size, side):
    """The top-course names across one open edge, edge to edge."""
    names = []
    if side == 'n':
        cells = [(x, 0, 0) for x in range(size[0])]
    elif side == 's':
        cells = [(x, 0, size[2] - 1) for x in range(size[0])]
    elif side == 'w':
        cells = [(0, 0, z) for z in range(size[2])]
    else:
        cells = [(size[0] - 1, 0, z) for z in range(size[2])]
    for pos in cells:
        state = blocks.get(pos)
        names.append(state[0].split(':', 1)[-1] if state else None)
    return names


def check_joins(read):
    """Every open edge of the 6-wide flat pieces matches the straight's own section."""
    root = read('carn_road_straight')
    straight, ssize = gb.blocks_from_template(root)
    want = section(straight, ssize, 'n')
    problems = []
    if len(want) != 6:
        problems.append('straight section is %d wide' % len(want))
    if not all(n == 'iron_stone' for n in want[2:4]):
        problems.append('straight centre is %s' % want[2:4])
    if not (want[0].startswith('cobbled') and want[5].startswith('cobbled')):
        problems.append('straight edges are %s, %s' % (want[0], want[5]))
    if not (want[1].startswith('stairs') and want[4].startswith('stairs')):
        problems.append('straight gutters are %s, %s' % (want[1], want[4]))
    checks = [('carn_road_corner', 'n', want), ('carn_road_corner', 'w', want),
              ('carn_road_cross', 'n', want), ('carn_road_cross', 's', want),
              ('carn_road_cross', 'w', want), ('carn_road_cross', 'e', want),
              ('carn_road_t', 'n', want), ('carn_road_t', 's', want)]
    for piece, side, expected in checks:
        blocks, size = gb.blocks_from_template(read(piece))
        edge = section(blocks, size, side)
        if side in ('n', 's') and piece == 'carn_road_t':
            edge = edge[:6]
        if edge != expected:
            problems.append('%s %s edge is %s' % (piece, side, edge))
    # T branch: open east edge, rows z 3..8 only
    blocks, size = gb.blocks_from_template(read('carn_road_t'))
    branch = [blocks.get((size[0] - 1, 0, z), ('',))[0].split(':', 1)[-1] for z in range(3, 9)]
    if branch != want:
        problems.append('T east branch edge is %s' % branch)
    for z in (0, 1, 2, 9, 10, 11):
        if (size[0] - 1, 0, z) in blocks:
            problems.append('T east edge has a block outside the branch at z %d' % z)
    # kerb caps at row 1 on the outer columns of the flat pieces
    for piece in ('carn_road_straight', 'carn_road_corner', 'carn_road_cross', 'carn_road_t'):
        blocks, size = gb.blocks_from_template(read(piece))
        caps = [(p, s) for p, s in blocks.items() if p[1] == 1]
        if not caps:
            problems.append('%s has no kerb caps at row 1' % piece)
        for p, s in caps:
            if 'slab' not in s[0]:
                problems.append('%s row 1 at %s is %s' % (piece, p, s[0]))
    # arch point: 12 wide, posts 2 wide, symmetric, opening 8 wide between the posts
    blocks, size = gb.blocks_from_template(read('carn_road_arch_point'))
    if size != (12, 16, 2):
        problems.append('arch size is %s' % (size,))
    for (x, y, z), state in blocks.items():
        props = dict(state[1])
        single_bar = state[0].endswith('morguliron_bars') and props.get('east') == 'false'             and props.get('west') == 'false'
        twin = blocks.get((11 - x, y, z))
        if single_bar:
            # the two single bars at y 9 sit on opposite layers, left and right, as in the owner's arch
            twin = blocks.get((11 - x, y, 1 - z))
        if twin is None or twin[0] != state[0]:
            problems.append('arch not symmetric at x %d y %d z %d: %s' % (x, y, z, state[0]))
            break
    for post_x in (0, 1, 10, 11):
        if not any((post_x, 1, z) in blocks for z in (0, 1)):
            problems.append('arch post at x %d has no foot at y 1' % post_x)
        for y in range(2, 8):
            if (post_x, y, 0) not in blocks:
                problems.append('arch post at x %d is open at y %d' % (post_x, y))
    for y in range(0, 8):
        for x in range(2, 10):
            if (x, y, 0) in blocks or (x, y, 1) in blocks:
                problems.append('arch opening is filled at x %d y %d' % (x, y))
    for lantern in ((2, 8, 0), (9, 8, 0)):
        state = blocks.get(lantern)
        if state is None or not state[0].endswith('morgul_lantern'):
            problems.append('arch lantern missing at %s' % (lantern,))
    return problems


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
        blocks, size, notes = trimmed(name, root)
        changes = collections.Counter()
        for entry in root['palette']:
            before = entry.get('Name', 'minecraft:air')
            after = swap_name(before)
            if before != after:
                changes[(before.split(':', 1)[-1], after.split(':', 1)[-1])] += 1
        missing = sorted(state[0] for state in blocks.values()
                         if not state[0].startswith('tolkienmobs:')
                         or state[0].split(':', 1)[1] not in known)
        print('%-30s %2d x %2d x %2d  %3d cells' % (target.name, size[0], size[1], size[2], len(blocks)))
        if not changes:
            raise SystemExit('%s has no mountain stone to swap' % source.name)
        if missing:
            raise SystemExit('%s would use %s, which the pack does not register' % (target.name, missing))
        if notes:
            print('   %d column folds: %s' % (len(notes), sorted(set((a, b) for _, a, b in notes))))
        if args.write:
            gb.write_tile(blocks, (0, 0, 0), size, target, False)
            back = gb.read_nbt(target.read_bytes())
            problem = verify(name, root, back, known)
            if problem:
                raise SystemExit('%s came back different: %s' % (target.name, problem))
            print('   wrote %s and read back %d cells matching the cut, only the stone swapped'
                  % (target.name, len(blocks)))

    if args.write:
        problems = check_joins(lambda piece: gb.read_nbt((OUT / (piece + '_iron.nbt')).read_bytes()))
        for problem in problems:
            print('   JOIN CHECK:', problem)
        if problems:
            raise SystemExit('%d join check(s) failed' % len(problems))
        print('join check: every open edge is 6 wide and matches the straight section; arch is 12 wide, symmetric, opening 8')

    if not args.write:
        print('\nreport only; pass --write to write all six copies')
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
