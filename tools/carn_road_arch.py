#!/usr/bin/env python3
"""Draws the two timber arches that go over Carn Dum's roads: the one built for approval and the rebuilt one.

The gallery is full of them. Every street in the eight photos runs between walls four and five storeys high,
and the walls are joined over the road by a pointed frame of dark timber - a post on each face, two legs that
curve inward and meet at a point, and a keystone where they meet. It is the piece that says Carn Dum, more
than any house does.

Two pieces, one name each:

    carn_road_arch         16 wide, 17 tall, 2 deep. The crown at row 15 is four blocks across and a
                           two-block keystone of stripped log sits on it.
    carn_road_arch_point   16 wide, 16 tall, 2 deep. A stair either side of the point makes the crown one
                           block wide; a stair brace fills the corner of each leg; and a stair at each
                           shoulder turns the two-block step of the springing into a slope.

Both keep the same figure: x across the road, 0..15, the legs at 0..1 and 14..15 and the middle 12 clear;
y up, the legs straight to row 8; z across the road's width, 0..1, so the frame is 2 deep and reads as a beam
and not a plank when you walk under it.

Why the point is two stairs and not one block: 16 wide with 2-block legs and 12 clear puts the middle of the
frame on the joint between x 7 and x 8, so no single block can stand on the centre. Two stairs whose high
sides face each other make one block of point, and it sits on that joint. The pale keystone moves from above
the crown to the two cells under the point, because nothing single can stand on it.

A stair's facing is the way its high side points, the way the rest of the mod reads it.

The wood is the mod's own - `log_fangornoak` for the members, `stripped_log_fangornoak` for the keystone,
`stairs_fangornoak` for the point, the braces and the shoulders - and the corbels under the legs are
`cobbled_mountain_stone` with a `slab_cobbled_mountain_stone` cap, the same stone as the shelf and the walls.
There is no vanilla block in either piece.

Both pieces stand in Carn Dum's own folder, `data/tolkienmobs/structure/carndum/`, so a template can be
placed by hand in a test world - `/place template tolkienmobs:carndum/carn_road_arch_point` - and changed
there. No key in the code names either of them.

    python tools/carn_road_arch.py                 # draw both, say what they are, write them, read them back
    python tools/carn_road_arch.py --kind point    # only the rebuilt one
    python tools/carn_road_arch.py --dry           # say what they are and write nothing
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

STRUCTURES = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
PLAIN = 'carn_road_arch'
POINT = 'carn_road_arch_point'

LONG, DEEP = 16, 2
CLEAR = 12
LEGS = (0, 1, 14, 15)

FRAME = 'tolkienmobs:log_fangornoak'
ACCENT = 'tolkienmobs:stripped_log_fangornoak'
STEP = 'tolkienmobs:stairs_fangornoak'
STONE = 'tolkienmobs:cobbled_mountain_stone'
CAP = 'tolkienmobs:slab_cobbled_mountain_stone'
CAP_BOTTOM = {'type': 'bottom'}
SYMBOL = {FRAME: '#', ACCENT: 'K', STEP: 'S', STONE: 'c', CAP: '_'}

# The piece built for approval, unchanged.
PLAIN_TALL, PLAIN_SPRINGING, PLAIN_APEX = 17, 8, 15
# The inner edge of the left leg, from the springing up: where the timber's inner face stands at each row.
PLAIN_INNER = {9: 2, 10: 2, 11: 3, 12: 4, 13: 5, 14: 6, 15: 7}

# The rebuilt piece: the curve runs one cell inward a row, from the springing to the course under the point.
POINT_TALL, POINT_SPRINGING, POINT_CROWN = 16, 9, 15
POINT_INNER = {9: 2, 10: 3, 11: 4, 12: 5, 13: 6, 14: 7}
# The stairs of the rebuilt piece, on the left; the right is the same cells mirrored, with the facing turned.
POINT_STAIRS = {(7, 15): 'east', (2, 9): 'west', (3, 9): 'west', (4, 10): 'west'}
POINT_TOP = (7, 8)  # the two cells of the top course


def put(blocks, x, y, z, name, properties=None):
    blocks[(x, y, z)] = (name, tuple(sorted((properties or {}).items())))


def draw_plain():
    blocks = {}
    for z in range(DEEP):
        for x in LEGS:
            for y in range(PLAIN_SPRINGING + 1):
                put(blocks, x, y, z, FRAME)
        for y, inner in PLAIN_INNER.items():
            for x in (inner - 1, inner, 15 - inner, 16 - inner):
                put(blocks, x, y, z, FRAME)
        for x in (7, 8):
            put(blocks, x, PLAIN_APEX + 1, z, ACCENT)
    for z in range(DEEP):
        for x in LEGS:
            put(blocks, x, 1, z, STONE)
            put(blocks, x, 0, z, CAP, CAP_BOTTOM)
    return blocks


def draw_point():
    blocks = {}
    for z in range(DEEP):
        for x in LEGS:
            for y in range(POINT_SPRINGING):
                put(blocks, x, y, z, FRAME)
        for y, inner in POINT_INNER.items():
            for x in (inner - 1, inner, 15 - inner, 16 - inner):
                pale = y == POINT_CROWN - 1 and x in (7, 8)
                put(blocks, x, y, z, ACCENT if pale else FRAME)
        # The stairs go in last: the shoulder replaces the arc's own inner cell at the springing.
        for (x, y), facing in POINT_STAIRS.items():
            put(blocks, x, y, z, STEP, {'facing': facing})
            put(blocks, 15 - x, y, z, STEP, {'facing': mirror(facing)})
    for z in range(DEEP):
        for x in LEGS:
            put(blocks, x, 1, z, STONE)
            put(blocks, x, 0, z, CAP, CAP_BOTTOM)
    return blocks


def mirror(facing):
    return {'east': 'west', 'west': 'east'}.get(facing, facing)


def size_of(kind):
    return (LONG, PLAIN_TALL if kind == PLAIN else POINT_TALL, DEEP)


def write(blocks, kind, path):
    gb.write_tile(blocks, (0, 0, 0), size_of(kind), path, False)
    return path


def verify(blocks, kind, path):
    """Reads the file back and holds it to the things a road arch stands the piece by."""
    root = gb.read_nbt(path.read_bytes())
    size = tuple(int(v) for v in root['size'])
    if size != size_of(kind):
        raise SystemExit('%s came back as %s, not %s' % (path.name, size, size_of(kind)))
    palette = [gb.state_of(entry) for entry in root['palette']]
    back = {}
    for block in root['blocks']:
        x, y, z = (int(v) for v in block['pos'])
        back[(x, y, z)] = palette[int(block['state'])]
    if back != blocks:
        raise SystemExit('%s came back different from the draw' % path.name)

    springing = PLAIN_SPRINGING if kind == PLAIN else POINT_SPRINGING
    for z in range(DEEP):
        for y in range(springing):
            for x in range(2, 14):
                if (x, y, z) in back:
                    raise SystemExit('%s blocks the road at %d, %d, %d' % (path.name, x, y, z))
    for (x, y, z), state in back.items():
        twin = back.get((15 - x, y, z))
        if twin is None or twin[0] != state[0] or props(twin) != flipped_props(state):
            raise SystemExit('%s is not the same either side of the road, at %d, %d' % (path.name, x, y))
    if not any(name == CAP for name, _ in back.values()):
        raise SystemExit('%s carries no corbel cap' % path.name)
    if not any(name == ACCENT for name, _ in back.values()):
        raise SystemExit('%s carries no keystone' % path.name)
    if kind == PLAIN:
        for x in range(6, 10):
            if (x, PLAIN_APEX, 0) not in back:
                raise SystemExit('%s has no crown at row %d' % (path.name, PLAIN_APEX))
        if (8, 0, 0) in back:
            raise SystemExit('%s has something under the crown at the road' % path.name)
    else:
        top = [pos for pos in back if pos[1] == POINT_CROWN]
        if sorted(x for x, _, _ in top) != [POINT_TOP[0], POINT_TOP[0], POINT_TOP[1], POINT_TOP[1]]:
            raise SystemExit('%s crown is not the one point at row %d' % (path.name, POINT_CROWN))
        for x in POINT_TOP:
            if back[(x, POINT_CROWN, 0)][0] != STEP:
                raise SystemExit('%s has no stair at the point' % path.name)
        if back[(7, POINT_CROWN, 0)][1] != (('facing', 'east'),):
            raise SystemExit('%s left point stair does not turn inward' % path.name)
        for (x, y) in ((2, 9), (3, 9), (4, 10)):
            if back[(x, y, 0)][0] != STEP or back[(x, y, 1)][0] != STEP:
                raise SystemExit('%s has no stair at %d, %d' % (path.name, x, y))
        for (x, y) in ((2, 9), (3, 9), (4, 10)):
            if back[(x, y, 0)][1] != (('facing', 'west'),):
                raise SystemExit('%s stair at %d, %d does not lie on the leg' % (path.name, x, y))
        if (1, POINT_SPRINGING, 0) not in back or (2, POINT_SPRINGING - 1, 0) in back:
            raise SystemExit('%s does not spring from the top of the leg' % path.name)
    return back


def props(state):
    return state[1]


def flipped_props(state):
    return tuple(sorted((key, mirror(value)) for key, value in state[1]))


def show(blocks, kind, path):
    size = size_of(kind)
    counts = collections.Counter(name for name, _ in blocks.values())
    print('%s  %d wide x %d tall x %d deep  %d cells, %d clear'
          % (path.name, size[0], size[1], size[2], len(blocks), CLEAR))
    for name, count in sorted(counts.items()):
        print('   %-42s %d' % (name, count))
    print()
    print('  elevation at z 0 (x across, y up; S stair, K keystone):')
    for y in range(size[1] - 1, -1, -1):
        row = ''.join(SYMBOL.get(blocks[(x, y, 0)][0], '?') if (x, y, 0) in blocks else '.'
                      for x in range(LONG))
        print('   %2d %s' % (y, row))
    print('      ' + ''.join(str(x % 10) for x in range(LONG)))
    print()
    print('  plan at y 0 (x across, z down):')
    for z in range(DEEP):
        print('   z%d %s' % (z, ''.join(SYMBOL.get(blocks[(x, 0, z)][0], '?') if (x, 0, z) in blocks
                                       else '.' for x in range(LONG))))
    print()


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--kind', default='both', choices=['plain', 'point', 'both'],
                        help='which piece to draw')
    parser.add_argument('--out', default='', help='write here instead of the carndum folder')
    parser.add_argument('--dry', action='store_true', help='say what it is and write nothing')
    parser.add_argument('--force', action='store_true',
                        help="write over the owner's files in the structure folder")
    args = parser.parse_args(argv[1:])
    if not args.dry and not args.force:
        raise SystemExit("the two arch files are the owner's now - carn_road_arch_point was cut from the Mod "
                         "Test world on 12 December 2026 and carn_road_arch is not used; add --force to write "
                         "this design over them")
    if args.out and args.kind == 'both':
        parser.error('--out takes one piece: give --kind plain or --kind point')

    kinds = [PLAIN, POINT] if args.kind == 'both' else [PLAIN if args.kind == 'plain' else POINT]
    for kind in kinds:
        blocks = draw_plain() if kind == PLAIN else draw_point()
        path = pathlib.Path(args.out) if args.out else STRUCTURES / (kind + '.nbt')
        if args.dry:
            show(blocks, kind, path)
            continue
        write(blocks, kind, path)
        verify(blocks, kind, path)
        show(blocks, kind, path)
        print('wrote %s\n' % path)
    if args.dry:
        print('dry run; nothing written')
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
