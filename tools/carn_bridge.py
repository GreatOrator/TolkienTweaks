#!/usr/bin/env python3
"""Draws Carn Dum's bridge across the crag's slot: 50 long, 16 wide, in the castle's own stone.

The crag's slot is 50 wide between the fins, and the bridge 220 is the walk over it - eight above the
crown at 212, so the town's two halves join over the slot and not around it. A span that length is the
piece: the fins are its abutments, and its masonry runs down into both faces.

    x    along the span, 0..49
    y    up. The deck is rows 3 and 4, so the walk is the top of row 4, five above the piece's origin:
         stood with its origin at 215 the walk is 220 and the springings, at row 0, are into the fins'
         faces three rows above the crown.
    z    across the span, 0..15. Parapet at 0 and 15, kerb at 1 and 14, walkway at 2..13.

Under the deck the masonry arches: each column hangs one row plus `depth(x)` below the deck's bottom,
nothing at the centre of the span and two rows at each springing, so the underside is a shallow segment
whose lowest courses meet the rock. The column where the arch steps gets an upside-down stair at its
lowest cell, facing the shallower neighbour, so the soffit reads as a slope and not a staircase.

**The stone is Carn Dum's, not vanilla's.** The castle is `iron_stone_bricks` with `mossy_iron_stone_bricks`
weathered through it, `chiseled_iron_stone_bricks` on the faces, `slab_iron_stone_bricks` and
`stairs_iron_stone_bricks` for the cut stone, `cobbled_mountain_stone` for the walls and kerbs, and the
mod's own Fangorn-oak trapdoors and torches; every one of those is a name this bridge uses, so it stands
in the same masonry as the town it joins. The moss is placed by where a block sits, so the draw is the
same every run.

    python tools/carn_bridge.py            # draw it, say what it is, write it, read it back

The file replaces `carn_dum_bridge.nbt` in the jar's `carndum` folder. The piece it replaces was 28 long
and could not reach across the slot.
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

STRUCTURES = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
NAME = 'carn_dum_bridge'

LONG, WIDE = 50, 16
DECK_TOP, DECK_BOTTOM = 4, 3
ARCH_DEEP = 2
TALL = DECK_TOP + 4                    # deck, two rows of parapet, a coping
PARAPET, KERB = (0, WIDE - 1), (1, WIDE - 2)
WALK = (KERB[0] + 1, KERB[1] - 1)

BRICK = 'tolkienmobs:iron_stone_bricks'
MOSSY = 'tolkienmobs:mossy_iron_stone_bricks'
CHISEL = 'tolkienmobs:chiseled_iron_stone_bricks'
STAIR = 'tolkienmobs:stairs_iron_stone_bricks'
SLAB = 'tolkienmobs:slab_iron_stone_bricks'
KERB_SLAB = 'tolkienmobs:slab_cobbled_mountain_stone'
WALL = 'tolkienmobs:wall_cobbled_mountain_stone'
BUTTON = 'tolkienmobs:mountain_stone_button'
TRAP = 'tolkienmobs:trapdoor_fangornoak'
TORCH = 'tolkienmobs:wall_torch_fangornoak'

WALL_ALONG = {'up': 'true', 'north': 'none', 'south': 'none', 'east': 'low', 'west': 'low'}
SLAB_BOTTOM = {'type': 'bottom'}
BUTTON_SOUTH = {'face': 'wall', 'facing': 'south', 'powered': 'false'}
BUTTON_NORTH = {'face': 'wall', 'facing': 'north', 'powered': 'false'}
TRAP_FLAT = {'facing': 'north', 'half': 'bottom', 'open': 'false'}
TORCH_SOUTH = {'facing': 'south'}
TORCH_NORTH = {'facing': 'north'}

# Buttons every sixth column on the inner face of each parapet; torches at the bridgeheads.
BUTTON_X = (6, 12, 18, 24, 30, 36, 42)
TORCH_X = (2, LONG - 3)
HATCH_X = (2, LONG - 3)
HATCH_Z = (3, WIDE - 4)


def stone(x, y, z):
    """A brick, or the same brick weathered, placed by where it sits so the draw is the same every run."""
    if (x * 3 + y * 5 + z * 7) % 23 == 0:
        return MOSSY
    return BRICK


def depth(x):
    """Rows the arch hangs below the deck's bottom in this column: none at the centre, `ARCH_DEEP` at the ends."""
    reach = abs((x + 0.5) - LONG / 2) / (LONG / 2)
    return int(round(ARCH_DEEP * reach * reach))


def draw():
    blocks = {}

    def put(x, y, z, name, properties=None):
        blocks[(x, y, z)] = (name, tuple(sorted((properties or {}).items())))

    for x in range(LONG):
        face = CHISEL if x in (0, LONG - 1) else None
        for z in range(WIDE):
            for y in (DECK_BOTTOM, DECK_TOP):
                put(x, y, z, face or stone(x, y, z))
        bottom = DECK_BOTTOM - 1 - depth(x)
        for y in range(bottom, DECK_BOTTOM):
            for z in range(WIDE):
                put(x, y, z, stone(x, y, z))
        for step in (-1, 1):
            neighbour = x + step
            if 0 <= neighbour < LONG and depth(neighbour) < depth(x):
                for z in range(WIDE):
                    put(x, bottom, z, STAIR,
                        {'facing': 'east' if step > 0 else 'west', 'half': 'top', 'shape': 'straight'})
        for z in PARAPET:
            for y in (DECK_TOP + 1, DECK_TOP + 2):
                put(x, y, z, WALL, WALL_ALONG)
            put(x, DECK_TOP + 3, z, SLAB, SLAB_BOTTOM)
        for z in KERB:
            put(x, DECK_TOP + 1, z, KERB_SLAB, SLAB_BOTTOM)

    for x in BUTTON_X:
        put(x, DECK_TOP + 2, KERB[0], BUTTON, BUTTON_SOUTH)
        put(x, DECK_TOP + 2, KERB[1], BUTTON, BUTTON_NORTH)
    for x in TORCH_X:
        put(x, DECK_TOP + 2, KERB[0], TORCH, TORCH_SOUTH)
        put(x, DECK_TOP + 2, KERB[1], TORCH, TORCH_NORTH)
    for x in HATCH_X:
        for z in HATCH_Z:
            put(x, DECK_TOP + 1, z, TRAP, TRAP_FLAT)
    return blocks


def walk_level():
    """The walk's row, and where the piece's origin stands so that walk is at 220."""
    return DECK_TOP + 1, 220 - (DECK_TOP + 1)


def write(blocks, path):
    gb.write_tile(blocks, (0, 0, 0), (LONG, TALL, WIDE), path, False)
    return path


def verify(blocks, path):
    """Reads the file back and holds it to the four things the crag stands the piece by."""
    root = gb.read_nbt(path.read_bytes())
    size = tuple(int(v) for v in root['size'])
    if size != (LONG, TALL, WIDE):
        raise SystemExit('%s came back as %s, not %s' % (path.name, size, (LONG, TALL, WIDE)))
    palette = [gb.state_of(entry) for entry in root['palette']]
    back = {}
    for block in root['blocks']:
        x, y, z = (int(v) for v in block['pos'])
        back[(x, y, z)] = palette[int(block['state'])]
    if back != blocks:
        raise SystemExit('%s came back different from the draw' % path.name)
    for x in range(LONG):
        for z in range(WIDE):
            if (x, DECK_TOP, z) not in back:
                raise SystemExit('%s has no deck at %d, %d' % (path.name, x, z))
    top = max(z for x, y, z in back if y == DECK_TOP)
    if top != WIDE - 1:
        raise SystemExit('%s is %d across at the deck, not %d' % (path.name, top + 1, WIDE))
    if depth(0) != ARCH_DEEP or depth(LONG // 2) != 0:
        raise SystemExit('the arch does not spring at the ends and flatten at the centre')
    for x in (0, LONG - 1):
        if (x, 0, WIDE // 2) not in back:
            raise SystemExit('%s does not carry its masonry down to row 0 at %d' % (path.name, x))
    if (LONG // 2, DECK_BOTTOM - 1, WIDE // 2) not in back:
        raise SystemExit('%s does not flatten the arch at the centre' % path.name)
    if (LONG // 2, DECK_BOTTOM - 2, WIDE // 2) in back:
        raise SystemExit('%s hangs deeper than one row at the centre' % path.name)
    if not any(name == TORCH for name, _ in back.values()):
        raise SystemExit('%s carries no torch' % path.name)
    if not any(name == TRAP for name, _ in back.values()):
        raise SystemExit('%s carries no trapdoor' % path.name)
    return back


def show(blocks, path):
    counts = collections.Counter(name for name, _ in blocks.values())
    print('%s  %d long x %d tall x %d wide  %d cells' % (path.name, LONG, TALL, WIDE, len(blocks)))
    for name, count in sorted(counts.items()):
        print('   %-46s %d' % (name, count))
    row, origin = walk_level()
    print('   walk is row %d, so the origin stands at %d and the walk at %d' % (row, origin, origin + row))
    print('   arch depth by column:', ''.join(str(depth(x)) for x in range(LONG)))
    print()
    print('  side, the z 8 section (x across, y up):')
    for y in range(TALL - 1, -1, -1):
        print('   %2d ' % y + ''.join('#' if (x, y, 8) in blocks else '.' for x in range(LONG)))
    print()
    print('  plan, the walk row %d and the deck under it:' % (DECK_TOP + 1))
    for y in (DECK_TOP + 3, DECK_TOP + 2, DECK_TOP + 1, DECK_TOP):
        print('   %2d ' % y + ''.join('#' if (0, y, z) in blocks else '.' for z in range(WIDE)) + '   (x 0)')


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--out', default='', help='write here instead of the carndum folder')
    parser.add_argument('--dry', action='store_true', help='say what it is and write nothing')
    args = parser.parse_args(argv[1:])

    blocks = draw()
    path = pathlib.Path(args.out) if args.out else STRUCTURES / (NAME + '.nbt')
    if args.dry:
        show(blocks, path)
        print('\ndry run; nothing written')
        return 0
    write(blocks, path)
    verify(blocks, path)
    show(blocks, path)
    print('\nwrote %s' % path)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
