#!/usr/bin/env python3
"""Draws the retaining wall and the stair imlad Balchorth needs, and files them in `carndum/`.

`docs/carn-dum-region.md` asks for a terrace kit, and the ground sizes it: the valley climbs about one in
six and each 20-block house site drops four to eight, so the wall holds a house row's step rather than the
district's forty. `docs/images/carn-dum-terrace.png` is the sheet.

    carndum/carn_terrace_wall.nbt     18 long, 9 high, 3 deep
    carndum/carn_terrace_stair.nbt    7 wide, 10 high, 9 long
    carndum/carn_terrace_corner.nbt   9 by 9, 9 high - the wall's own section turned through a right angle

**The wall** is nine rows so one piece serves every step: two courses of `cobbled_mountain_stone` plinth,
four of `iron_stone_bricks` with cracked and mossy courses through them, a string course, a last full
course, and a `slab_iron_stone_bricks` coping laid as a bottom slab on the last full course. Sunk three it
shows six courses; sunk five it shows four; left on the ground it shows nine. The pilasters at either end
and every six columns are `chiseled_iron_stone_bricks`, flush in the face, which is what makes a wall 3
deep read as work rather than a fence.

**The stair** climbs one block a block - nine treads, 5 wide to walk, a cheek each side standing two
courses above the treads with a coping slab on it, and a `wall_torch_fangornoak` on each cheek at the third
and sixth treads. It is the wall's own masonry stepped, which is what the region doc meant when it said
the stairs could be courses of the wall.

**The corner** is the wall's section, not a new one: two legs of nine - half a run each, the palisade's own
proportion - meeting at a right angle, with the same plinth, face, string course, last course and coping, the
same pilasters on both ends and every six, and a quoin in the outer corner where the two faces meet. A terrace
edge is then a run, a corner, a run, with nothing cut by hand; the leg ends butt the runs' own ends and the
stair's 9-long flight tiles against them.

**The files in the folder are no longer this design:** the owner changed the four pieces in the Mod Test
world on 15 December 2026 - the wall and the corner carry `chain_fence` along both edges of the top in
place of the slab coping, and the stair's top is full brick with four chain-fence posts on the cheeks -
so they were cut back on 15 December 2026 and this draws the design they replaced. It will not write over
them without `--force`.

Why the wall run is not this: `carn_dum_wall_run` is 18 x 15 x 6 but only 560 cells of a 1,620 box - two
one-block leaves with a hollow between them, its middle layer air from y 2 to y 8, and a broken top whose
skyline runs from y 7 at the faces to y 14 on a one-wide spine. Sunk 7 the leaves show 1 course and the
spine 7, so it presents a step and a trench rather than a face, and the terrace would hang over its void.

    python tools/carn_terrace.py            # say what the pieces are, write nothing
    python tools/carn_terrace.py --write    # write all three and read each back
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
WALL = (18, 9, 3)
STAIR = (7, 10, 9)
CORNER = (9, 9, 9)

BRICK = 'tolkienmobs:iron_stone_bricks'
CRACKED = 'tolkienmobs:cracked_iron_stone_bricks'
CHISELED = 'tolkienmobs:chiseled_iron_stone_bricks'
MOSSY = 'tolkienmobs:mossy_iron_stone_bricks'
COBBLE = 'tolkienmobs:cobbled_mountain_stone'
MOSSY_COBBLE = 'tolkienmobs:mossy_cobbled_mountain_stone'
SLAB = 'tolkienmobs:slab_iron_stone_bricks'
STAIRS = 'tolkienmobs:stairs_iron_stone_bricks'
TORCH = 'tolkienmobs:wall_torch_fangornoak'


def wall():
    """Two courses of plinth, four of face, a string course, a last course, and the coping on top."""
    blocks = {}
    for x in range(WALL[0]):
        for z in range(WALL[2]):
            for y in (0, 1):
                blocks[(x, y, z)] = (MOSSY_COBBLE if (x + z) % 7 == 0 else COBBLE, ())
            for y in range(2, 6):
                name = BRICK
                if (x * 3 + y) % 11 == 0:
                    name = CRACKED
                elif z == 2 and y == 2 and x % 5 == 1:
                    name = MOSSY
                blocks[(x, y, z)] = (name, ())
            blocks[(x, 6, z)] = (BRICK, ())
            blocks[(x, 7, z)] = (BRICK, ())
            blocks[(x, 8, z)] = (SLAB, (('type', 'bottom'),))
    for x in (0, 6, 12, 17):
        for y in range(2, 8):
            blocks[(x, y, 2)] = (CHISELED, ())
    return blocks


def stair():
    """Nine treads rising one a block, 5 to walk, a cheek each side two courses above them."""
    blocks = {}
    for step in range(9):
        for x in range(1, 6):
            for y in range(step):
                blocks[(x, y, step)] = (COBBLE if y < 2 else BRICK, ())
            blocks[(x, step + 1, step)] = (STAIRS, (('facing', 'south'), ('half', 'bottom')))
        top = min(step + 3, 9)
        for x in (0, 6):
            for y in range(top):
                blocks[(x, y, step)] = (CRACKED if y % 4 == 3 else BRICK, ())
            blocks[(x, top, step)] = (SLAB, (('type', 'bottom'),))
        if step in (2, 5):
            blocks[(1, step + 2, step)] = (TORCH, (('facing', 'east'),))
            blocks[(5, step + 2, step)] = (TORCH, (('facing', 'west'),))
    return blocks


def corner():
    """The wall's section turned through a right angle: two nine-long legs, the outer corner quoined."""
    blocks = {}
    for leg in (0, 1):
        for step in range(9):
            for depth in range(3):
                x, z = (step, depth) if leg == 0 else (depth, step)
                quoin = depth == 2 and step in (0, 6, 8)
                if leg == 1 and x < 3 and z < 3:
                    # the first leg laid the corner square; this leg only adds its end pilaster
                    if quoin:
                        for y in range(2, 8):
                            blocks[(x, y, z)] = (CHISELED, ())
                    continue
                for y in (0, 1):
                    blocks[(x, y, z)] = (MOSSY_COBBLE if (x + z) % 7 == 0 else COBBLE, ())
                for y in range(2, 6):
                    name = BRICK
                    if (x + 3 * z + y) % 11 == 0:
                        name = CRACKED
                    elif depth == 2 and y == 2 and step % 5 == 1:
                        name = MOSSY
                    blocks[(x, y, z)] = (name, ())
                blocks[(x, 6, z)] = (BRICK, ())
                blocks[(x, 7, z)] = (BRICK, ())
                blocks[(x, 8, z)] = (SLAB, (('type', 'bottom'),))
                if quoin:
                    for y in range(2, 8):
                        blocks[(x, y, z)] = (CHISELED, ())
    for y in range(2, 8):
        blocks[(2, y, 2)] = (CHISELED, ())
    return blocks


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write all three pieces')
    parser.add_argument('--force', action='store_true', help="write over the owner's files")
    args = parser.parse_args(argv[1:])

    known = kit.registered()
    written = 0
    for name, blocks, size in (('carn_terrace_wall', wall(), WALL),
                               ('carn_terrace_stair', stair(), STAIR),
                               ('carn_terrace_corner', corner(), CORNER)):
        used = {state[0] for state in blocks.values()}
        missing = sorted(b for b in used if not b.startswith('tolkienmobs:')
                         or b.split(':', 1)[-1] not in known)
        c = collections.Counter(state[0].split(':', 1)[-1] for state in blocks.values())
        print('%-20s %2d x %2d x %2d  %4d cells' % (name, size[0], size[1], size[2], len(blocks)))
        print('   %s' % ', '.join('%s %d' % kv for kv in c.most_common()))
        if missing:
            raise SystemExit('%s uses %s, which the pack does not register' % (name, missing))
        if args.write:
            path = OUT / (name + '.nbt')
            if path.exists() and not args.force:
                raise SystemExit("%s is the owner's piece now; add --force to write this design over it"
                                 % path.name)
            gb.write_tile(blocks, (0, 0, 0), list(size), path, False)
            back, box = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
            same = sum(1 for p, s in blocks.items() if back.get(p) == s)
            if same != len(blocks) or tuple(box) != tuple(size):
                raise SystemExit('%s came back different: %d of %d, box %s'
                                 % (path.name, same, len(blocks), box))
            print('   wrote %s: %d cells read back matching at %d x %d x %d'
                  % (path.name, same, box[0], box[1], box[2]))
            written += 1

    if not args.write:
        print('\nreport only; pass --write to write all three pieces')
        return 0
    print('\nwrote %d pieces and read each one back cell for cell' % written)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
