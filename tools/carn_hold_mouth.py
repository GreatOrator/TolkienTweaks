#!/usr/bin/env python3
"""Cuts Gath Wor's and Dan Gurch's hold mouth: a rock face with a gate, and a yard behind it.

`docs/carn-dum-region.md` asks for one piece, 30-40 wide, a gate in it and a yard behind, used twice - at
Gath Wor and at Dan Gurch, the two holds cut into Angmar's north-east and south-east crags. Both pins have
the shape for it: the ground is level at the mouth and falls away from it, 49 and 50 over a district against
8 over a building. Nothing in the pack is a gate cut into a slope, so this draws one, the way
`carn_palisade.py` draws a palisade rather than cutting it from a save.

    carndum/carn_hold_mouth.nbt    34 x 19 x 30: 34 wide across the face, the yard 27 deep behind it

**Everything is the mod's own stone and wood.** The face is `mountain_stone` broken by courses of
`cobbled_mountain_stone` and `mossy_cobbled_mountain_stone`; the gatehouse set into it is `iron_stone_bricks`
with its cracked and chiseled courses - jambs, a lintel and a keystone - so the gate reads as built into the
rock rather than as a hole in it; the gate itself is two `log_fangornoak` posts under a raised
`morguliron_bars` portcullis; the yard is floored in `cobbled_mountain_stone` with moss and gravel in it, lit
by `wall_torch_fangornoak`, with a campfire and a forge of chiseled brick at the back.

The piece is cut with its face pointing north - the yard behind it to the south - so the same file turned
four times serves either hold. The crest of the face and the tops of the yard's walls are broken by a
deterministic hash rather than by chance, so the piece is the same every time it is cut.

    python tools/carn_hold_mouth.py            # say what the piece is, write nothing
    python tools/carn_hold_mouth.py --write    # write the file
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))
import grab_build as gb  # noqa: E402
import carn_town_kit as kit  # noqa: E402

OUT = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
NAME = 'carn_hold_mouth'

WIDTH, HEIGHT, DEPTH = 34, 20, 30
# The face and the passage through it, z 0..FACE-1.
FACE = 3
GATE_LEFT, GATE_RIGHT = 14, 19
GATE_TOP = 4

ROCK = 'tolkienmobs:mountain_stone'
COBBLE = 'tolkienmobs:cobbled_mountain_stone'
MOSSY = 'tolkienmobs:mossy_cobbled_mountain_stone'
BRICK = 'tolkienmobs:iron_stone_bricks'
CRACKED = 'tolkienmobs:cracked_iron_stone_bricks'
CHISELED = 'tolkienmobs:chiseled_iron_stone_bricks'
SLAB = 'tolkienmobs:slab_mountain_stone'
WALL_BLOCK = 'tolkienmobs:wall_mountain_stone'
BARS = 'tolkienmobs:morguliron_bars'
LOG = 'tolkienmobs:log_fangornoak'
TORCH = 'tolkienmobs:wall_torch_fangornoak'


def noise(x, y, z, salt=0):
    """A small deterministic hash, so the piece is the same every time it is cut."""
    n = (x * 0x1F123BB5 + y * 0x27D4EB2D + z * 0x165667B1 + salt * 0x9E3779B1) & 0xFFFFFFFF
    n ^= n >> 15
    n = (n * 0x2545F491) & 0xFFFFFFFF
    n ^= n >> 13
    return n / 0xFFFFFFFF


def put(blocks, x, y, z, name, **props):
    blocks[(x, y, z)] = (name, tuple(sorted((key, str(value).lower()) for key, value in props.items())))


def rock(x, y, z, salt=3):
    """The face's own stone: mountain stone, with cobble and moss in it in courses rather than at random."""
    roll = noise(x, y, z, salt)
    if roll < 0.09:
        return COBBLE
    if roll < 0.15:
        return MOSSY
    return ROCK


def crest(x):
    """How high the face stands at a column: broken, and shouldered up at both ends to frame the gate."""
    shoulder = 3 if x <= 4 or x >= WIDTH - 5 else 0
    return min(HEIGHT - 2, 13 + int(noise(x, 0, 0, 1) * 5) + shoulder)


def notch_top(x):
    """How high the rock may stand beside the gateway: the gatehouse fills the recess the rest would be."""
    if GATE_LEFT - 3 <= x <= GATE_RIGHT + 3:
        return 6
    if GATE_LEFT - 5 <= x <= GATE_RIGHT + 5:
        return 9
    return None


def wall_crest(x):
    """The yard's own walls: low enough that the face over them is a cliff rather than a wall's equal."""
    return min(HEIGHT - 6, 7 + int(noise(x, 1, 0, 2) * 4))


def build():
    blocks = {}

    # --- the face and its passage -------------------------------------------------
    for x in range(WIDTH):
        for z in range(FACE):
            put(blocks, x, 0, z, COBBLE)
        top = crest(x)
        cap = notch_top(x)
        if cap is not None:
            top = min(top, cap)
        for y in range(1, top + 1):
            for z in range(FACE):
                put(blocks, x, y, z, rock(x, y, z))

    # the gatehouse in the notch: brick courses as high as the step beside it, then a stepped pediment over
    # the arch rather than a flat top, and a keystone in it
    for x in range(GATE_LEFT - 3, GATE_RIGHT + 4):
        for y in range(1, 7):
            for z in range(2):
                put(blocks, x, y, z, CRACKED if noise(x, y, z, 4) < 0.18 else BRICK)
    for x in range(GATE_LEFT - 4, GATE_RIGHT + 5):
        for z in range(2):
            put(blocks, x, 6, z, BRICK)
    for x in range(GATE_LEFT - 2, GATE_RIGHT + 3):
        for z in range(2):
            put(blocks, x, 7, z, CHISELED if (x - GATE_LEFT) % 2 else BRICK)
    for x in range(GATE_LEFT, GATE_RIGHT + 1):
        put(blocks, x, 8, 0, CHISELED if (x - GATE_LEFT) % 2 else BRICK)
    for x in range(GATE_LEFT + 2, GATE_RIGHT - 1):
        put(blocks, x, 9, 0, CRACKED)
    # the arch's shoulders, in step above the jambs
    for x in (GATE_LEFT - 1, GATE_RIGHT + 1):
        for y in (5, 6):
            for z in range(2):
                put(blocks, x, y, z, CHISELED)

    # the opening: six wide, four tall, through the gatehouse and the rock behind it
    for x in range(GATE_LEFT, GATE_RIGHT + 1):
        for y in range(1, GATE_TOP + 1):
            for z in range(FACE):
                blocks.pop((x, y, z), None)

    # --- the gate itself: two timber posts under a portcullis raised into the lintel ------
    for x in (GATE_LEFT, GATE_RIGHT):
        for y in range(1, GATE_TOP + 1):
            put(blocks, x, y, 0, LOG, axis='y')
    for x in range(GATE_LEFT + 1, GATE_RIGHT):
        put(blocks, x, GATE_TOP, 0, BARS, east='true', north='false', south='false', west='true')

    # the face's foot: a plinth of rock stepping into the yard either side of the gate, so the cliff is
    # thicker at the bottom than at the top, as a rock face is
    for x in range(WIDTH):
        if GATE_LEFT - 3 <= x <= GATE_RIGHT + 3:
            continue
        for z in (FACE, FACE + 1):
            for y in range(1, 4 if z == FACE else 2):
                put(blocks, x, y, z, rock(x, y, z, 6))

    # --- the yard -----------------------------------------------------------------
    for x in range(WIDTH):
        for z in range(FACE, DEPTH):
            if x < 2 or x >= WIDTH - 2:
                put(blocks, x, 0, z, COBBLE)
                continue
            roll = noise(x, 5, z, 5)
            floor = MOSSY if roll < 0.12 else COBBLE
            if 0.12 <= roll < 0.16:
                floor = 'minecraft:gravel'
            put(blocks, x, 0, z, floor)

    # its walls: two thick on either side, two at the back, broken along the top
    for z in range(FACE, DEPTH):
        for x in list(range(2)) + [WIDTH - 2, WIDTH - 1]:
            for y in range(1, wall_crest(z) + 1):
                put(blocks, x, y, z, rock(x, y, z))
    for x in range(WIDTH):
        for z in (DEPTH - 2, DEPTH - 1):
            for y in range(1, wall_crest(x) + 1):
                put(blocks, x, y, z, rock(x, y, z))

    # a coping course on the yard's walls, and lantern-lit posts either side of the gate
    for z in range(FACE, DEPTH - 2, 2):
        for x in (1, WIDTH - 2):
            put(blocks, x, wall_crest(z) + 1, z, SLAB, type='bottom')
    for z in range(FACE, DEPTH - 2, 2):
        put(blocks, 0, wall_crest(z) + 1, z, WALL_BLOCK)
        put(blocks, WIDTH - 1, wall_crest(z) + 1, z, WALL_BLOCK)

    # the yard's own light, on both side walls, and the gate's on the passage wall
    for z in (7, 15, 23):
        put(blocks, 2, 3, z, TORCH, facing='east')
        put(blocks, WIDTH - 3, 3, z, TORCH, facing='west')
    put(blocks, GATE_LEFT - 1, 3, FACE, TORCH, facing='south')
    put(blocks, GATE_RIGHT + 1, 3, FACE, TORCH, facing='south')

    # --- what a yard holds: a forge, its fire, the stores ----------------------------------
    for x in range(GATE_LEFT - 2, GATE_RIGHT + 3):
        put(blocks, x, 1, DEPTH - 3, CHISELED)
        put(blocks, x, 2, DEPTH - 3, BRICK if x % 2 else CRACKED)
    for x in (GATE_LEFT, GATE_RIGHT):
        put(blocks, x, 3, DEPTH - 3, BRICK)
    put(blocks, GATE_LEFT + 2, 3, DEPTH - 3, 'minecraft:campfire', facing='north', lit='true')
    put(blocks, GATE_RIGHT - 2, 3, DEPTH - 3, 'minecraft:campfire', facing='north', lit='true')
    for x, z in ((4, 24), (5, 24), (WIDTH - 5, 22)):
        put(blocks, x, 1, z, 'minecraft:barrel', facing='up')
    put(blocks, WIDTH - 6, 1, 24, 'minecraft:chest', facing='west', type='single')
    # timber stacked against the wall, as a hold keeps it
    for x, z in ((3, 8), (3, 9), (4, 8)):
        put(blocks, x, 1, z, LOG, axis='x')
    put(blocks, 4, 2, 8, LOG, axis='z')

    return blocks


def size_of(blocks):
    xs = [p[0] for p in blocks]
    ys = [p[1] for p in blocks]
    zs = [p[2] for p in blocks]
    return [max(xs) + 1, max(ys) + 1, max(zs) + 1]


def unknown(blocks):
    known = kit.registered()
    names = {state[0] for state in blocks.values()}
    return sorted(name for name in names
                  if name.startswith('tolkienmobs:') and name.split(':', 1)[-1] not in known)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the piece')
    args = parser.parse_args(argv[1:])

    blocks = build()
    missing = unknown(blocks)
    if missing:
        raise SystemExit('the piece uses blocks the mod does not register: %s' % missing)
    size = size_of(blocks)
    counts = collections.Counter(state[0].split(':')[-1] for state in blocks.values())
    print('%-16s %3d x %3d x %3d  %5d cells' % (NAME, size[0], size[1], size[2], len(blocks)))
    print('  ' + ', '.join('%s %d' % pair for pair in counts.most_common(8)))
    print('  face %d wide, gate %d wide and %d tall, yard %d deep, crest %d to %d' % (
        WIDTH, GATE_RIGHT - GATE_LEFT + 1, GATE_TOP, DEPTH - FACE,
        min(crest(x) for x in range(WIDTH)), max(crest(x) for x in range(WIDTH))))

    if not args.write:
        print('\n(dry run: nothing written)')
        return 0

    OUT.mkdir(parents=True, exist_ok=True)
    path = OUT / (NAME + '.nbt')
    gb.write_tile(blocks, (0, 0, 0), size, path, False)
    back, box = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
    same = sum(1 for pos, state in blocks.items() if back.get(pos) == state)
    print('wrote %-34s %d cells read back at %d x %d x %d, %d match' % (
        path.name, len(back), box[0], box[1], box[2], same))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
