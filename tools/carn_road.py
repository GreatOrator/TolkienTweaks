#!/usr/bin/env python3
"""Draws Carn Dum's road as five tiles: straight, corner, T, crossing and steps.

The road is 10 wide, as the plan of record has it, and every tile is 10 across the way it runs. Each tile
is two courses: row 0 is the road on the drawing's ground, row 1 is the kerb, so a tile placed with its
origin on the ground leaves a walkway at the ground's own height and a kerb a hand's width above it.

    the paving    cobbled_mountain_stone at row 0, with the worn track `mountain_stone` down the middle of
                  the straight where feet have polished it.
    the drain     a row of smooth_mountain_stone inside every kerb, so water runs at the wall's foot and
                  not down the middle of the road.
    the kerb      cobbled_mountain_stone with a slab_cobbled_mountain_stone cap, row 1, on every edge the
                  road does not run on through.

The kerb is worked out, not drawn by hand: a paved cell takes a kerb when a neighbour across one of its
four sides is not paved. That rule gives the straight its two long kerbs and no end kerbs, the corner its
two outer kerbs, the T its three arms' kerbs with the branch's mouth left open, and the crossing four
kerbs at its inner corners. The drain follows the kerb the same way. A tile's open sides are declared in
`TILES`, and an open side counts as paved, so no kerb is laid across a join.

Sizes, x across the road and z along it:

    carn_road_straight   10 x 16   open north and south
    carn_road_corner     10 x 10   open west and north
    carn_road_t          16 x 16   open north, south and east; the branch is 6 wide
    carn_road_cross      10 x 10   open all four ways, a 1-cell ground corner at each of the four
    carn_road_steps      10 x 6    five risers down to the south, 6 tall

Every block is the mod's own stone. **The files in the folder are no longer this design:** the owner changed
the five tiles and the arch in the Mod Test world and they were cut back on 12 December 2026, so this draws the
design they replaced and will not write over them without `--force`.

    python tools/carn_road.py            # draw all five, say what they are, write them, read them back
    python tools/carn_road.py --dry      # say what they are and write nothing
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

STRUCTURES = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
TALL = 2
FORCE = False  # --force: write over the owner's files

COBBLE = 'tolkienmobs:cobbled_mountain_stone'
WORN = 'tolkienmobs:mountain_stone'
DRAIN = 'tolkienmobs:smooth_mountain_stone'
CAP = 'tolkienmobs:slab_cobbled_mountain_stone'
CAP_BOTTOM = {'type': 'bottom'}

STEPS_LONG, STEPS_TALL = 6, 7

# name: (width, depth, open sides, paving)
TILES = {
    'carn_road_straight': (10, 16, {'n', 's'}, lambda x, z: True),
    'carn_road_corner': (10, 10, {'w', 'n'}, lambda x, z: True),
    'carn_road_t': (16, 16, {'n', 's', 'e'}, lambda x, z: x < 10 or 3 <= z < 13),
    'carn_road_cross': (10, 10, {'n', 's', 'e', 'w'}, lambda x, z: not (x in (0, 9) and z in (0, 9))),
}


def paved(tile, x, z):
    return TILES[tile][3](x, z)


def neighbours(tile, x, z):
    """The four sides, each either a paved cell or open to the next tile."""
    width, depth, opens, _ = TILES[tile]
    out = []
    for side, nx, nz in (('n', x, z - 1), ('s', x, z + 1), ('w', x - 1, z), ('e', x + 1, z)):
        if 0 <= nx < width and 0 <= nz < depth:
            out.append((side, paved(tile, nx, nz)))
        else:
            out.append((side, side in opens))
    return out


def draw(tile):
    width, depth, _, _ = TILES[tile]
    blocks = {}

    def put(x, y, z, name, properties=None):
        blocks[(x, y, z)] = (name, tuple(sorted((properties or {}).items())))

    kerbs = set()
    for z in range(depth):
        for x in range(width):
            if not paved(tile, x, z):
                continue
            if any(not state for _, state in neighbours(tile, x, z)):
                kerbs.add((x, z))

    for z in range(depth):
        for x in range(width):
            if not paved(tile, x, z):
                continue
            if (x, z) in kerbs:
                put(x, 0, z, COBBLE)
                put(x, 1, z, CAP, CAP_BOTTOM)
                continue
            beside = ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1))
            if any(n in kerbs for n in beside):
                put(x, 0, z, DRAIN)
            elif tile == 'carn_road_straight' and x in (4, 5):
                put(x, 0, z, WORN)
            else:
                put(x, 0, z, COBBLE)
    return blocks


def draw_steps():
    """Five risers over six rows: each row is a solid course to the floor, with the kerb one above it."""
    blocks = {}

    def put(x, y, z, name, properties=None):
        blocks[(x, y, z)] = (name, tuple(sorted((properties or {}).items())))

    for z in range(STEPS_LONG):
        top = STEPS_TALL - 2 - z
        for x in range(10):
            for y in range(top + 1):
                put(x, y, z, COBBLE)
            if x in (0, 9):
                put(x, top + 1, z, CAP, CAP_BOTTOM)
    return blocks


def write(blocks, path, size):
    if path.exists() and not FORCE:
        raise SystemExit('%s is the owner\'s piece now; add --force to write this design over it'
                         % path.name)
    gb.write_tile(blocks, (0, 0, 0), size, path, False)
    return path


def verify(tile, blocks, path, size):
    root = gb.read_nbt(path.read_bytes())
    if tuple(int(v) for v in root['size']) != size:
        raise SystemExit('%s came back as %s, not %s' % (path.name, tuple(int(v) for v in root['size']), size))
    palette = [gb.state_of(entry) for entry in root['palette']]
    back = {}
    for block in root['blocks']:
        x, y, z = (int(v) for v in block['pos'])
        back[(x, y, z)] = palette[int(block['state'])]
    if back != blocks:
        raise SystemExit('%s came back different from the draw' % path.name)
    width, depth, opens, _ = TILES[tile]
    for z in range(depth):
        for x in range(width):
            if not paved(tile, x, z):
                continue
            if (x, 0, z) not in back:
                raise SystemExit('%s has no road at %d, %d' % (path.name, x, z))
            if (x, 1, z) in back and (x, 0, z) not in back:
                raise SystemExit('%s has a kerb over air at %d, %d' % (path.name, x, z))
    edge = {'n': [(x, 0) for x in range(width)],
            's': [(x, depth - 1) for x in range(width)],
            'w': [(0, z) for z in range(depth)],
            'e': [(width - 1, z) for z in range(depth)]}
    for side in opens:
        run = best = 0
        for x, z in edge[side]:
            if paved(tile, x, z) and (x, 1, z) not in back:
                run += 1
                best = max(best, run)
            else:
                run = 0
        if best < 6:
            raise SystemExit('%s joins on its %s side through %d clear cells, not 6' % (path.name, side, best))
    if tile == 'carn_road_straight':
        worn = [x for x in range(width) if back.get((x, 0, 0), ('',))[0] == WORN]
        if worn != [4, 5]:
            raise SystemExit('%s has its worn track at %s, not 4 and 5' % (path.name, worn))
    return back


def show(tile, blocks, path, size):
    width, depth, tall = size[0], size[2], size[1]
    counts = collections.Counter(name for name, _ in blocks.values())
    print('%s  %d wide x %d deep x %d tall  %d cells' % (path.name, width, depth, tall, len(blocks)))
    for name, count in sorted(counts.items()):
        print('   %-42s %d' % (name, count))
    for z in range(depth):
        row = ''
        for x in range(width):
            state = blocks.get((x, 0, z))
            if state is None:
                row += '.'
            elif (x, 1, z) in blocks:
                row += 'K'
            elif state[0] == WORN:
                row += 'w'
            elif state[0] == DRAIN:
                row += 'd'
            else:
                row += '#'
        print('   ' + row)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--dry', action='store_true', help='say what they are and write nothing')
    parser.add_argument('--only', default='', help='one tile by name')
    parser.add_argument('--force', action='store_true', help="write over the owner's files")
    args = parser.parse_args(argv[1:])
    global FORCE
    FORCE = args.force

    made = 0
    for tile in TILES:
        if args.only and args.only != tile:
            continue
        width, depth, _, _ = TILES[tile]
        size = (width, TALL, depth)
        blocks = draw(tile)
        path = STRUCTURES / (tile + '.nbt')
        if not args.dry:
            write(blocks, path, size)
            verify(tile, blocks, path, size)
        show(tile, blocks, path, size)
        made += 1

    if not args.dry and (not args.only or args.only == 'carn_road_steps'):
        blocks = draw_steps()
        size = (10, STEPS_TALL, STEPS_LONG)
        path = STRUCTURES / 'carn_road_steps.nbt'
        write(blocks, path, size)
        root = gb.read_nbt(path.read_bytes())
        if tuple(int(v) for v in root['size']) != size:
            raise SystemExit('%s came back the wrong size' % path.name)
        print()
        print('%s  %d wide x %d deep x %d tall  %d cells' % (path.name, size[0], size[2], size[1], len(blocks)))
        for z in range(STEPS_LONG):
            print('   row %d: tread y %d, kerb y %d' % (z, STEPS_TALL - 2 - z, STEPS_TALL - 1 - z))

    print('\n%s' % ('dry run; nothing written' if args.dry else 'wrote %d pieces in %s' % (made + 1, path.parent)))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
