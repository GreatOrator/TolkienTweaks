#!/usr/bin/env python3
"""Makes Gorthwail's palisade out of the mod's own fence, log and wall pieces, and files it in `carndum/`.

`docs/carn-dum-region.md` asks for a hall 30-40 wide at Gorthwail with *a palisade and a yard*, and for the
stretches of Urugarth's wall the gatehouse and its runs do not reach. Nothing in the pack is a palisade, so
this draws one: a run of stakes that tiles end to end, the corner that turns it, and a gate with its own
opening and posts.

    carndum/carn_palisade_run.nbt      16 x 6 x 2: the wall, tiling end to end
    carndum/carn_palisade_corner.nbt   8 x 6 x 8: the run through a right angle and joined to itself
    carndum/carn_palisade_gate.nbt     16 x 6 x 2: the run with a 2-wide gate and its posts in the middle

**Every block is the mod's.** The bank is `cobbled_mountain_stone`; the stakes are `log_fangornoak`, sawn off
at two heights so the top is serrated, each capped with `slab_fangornoak`; the walkway behind them is
`planks_fangornoak` with a `fence_fangornoak` rail on top of it; the gate leaves are `fence_gate_fangornoak`
between posts capped with `wall_mountain_stone`, with a `wall_torch_fangornoak` on each post. The run's two
ends are drawn as if the wall goes on, so a line of them reads as one wall.

    python tools/carn_palisade.py            # say what each piece is, write nothing
    python tools/carn_palisade.py --write    # write the three files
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
LENGTH, HEIGHT, DEPTH = 16, 6, 2

BANK = 'tolkienmobs:cobbled_mountain_stone'
STAKE = 'tolkienmobs:log_fangornoak'
CAP = 'tolkienmobs:slab_fangornoak'
DECK = 'tolkienmobs:planks_fangornoak'
RAIL = 'tolkienmobs:fence_fangornoak'
LEAF = 'tolkienmobs:fence_gate_fangornoak'
POST_CAP = 'tolkienmobs:wall_mountain_stone'
TORCH = 'tolkienmobs:wall_torch_fangornoak'


def slab(bottom=True):
    return (CAP, (('type', 'bottom' if bottom else 'top'),))


def rail():
    """A rail along the wall's line: east and west only, so it reads as a run rather than a corner."""
    return (RAIL, (('east', 'true'), ('north', 'false'), ('south', 'false'), ('west', 'true')))


def gate(facing='south'):
    return (LEAF, (('facing', facing), ('in_wall', 'false'), ('open', 'false'), ('powered', 'false')))


def run(length=LENGTH):
    """The wall itself: a bank, two courses of stake, a walkway behind and a rail on it."""
    blocks = {}
    for x in range(length):
        for z in range(DEPTH):
            blocks[(x, 0, z)] = (BANK, ())
        # the outer stakes: tall, then shorter, so the top is serrated with a two-block repeat
        tall = x % 2 == 0
        top = 4 if tall else 3
        for y in range(1, top + 1):
            blocks[(x, y, 0)] = (STAKE, (('axis', 'y'),))
        blocks[(x, top + 1, 0)] = slab()
        # the back is filled to the second course, then the walkway and its rail
        for y in (1, 2):
            blocks[(x, y, 1)] = (STAKE, (('axis', 'y'),))
        blocks[(x, 3, 1)] = (DECK, ())
        blocks[(x, 4, 1)] = rail()
    return blocks


def gate_piece(length=LENGTH):
    """The run with a two-wide gate in the middle: posts either side, a leaf in it, a lintel over it."""
    blocks = run(length)
    mid = length // 2
    left, right = mid - 2, mid + 1
    for x in (left, right):
        for z in (0, 1):
            for y in range(1, 5):
                blocks[(x, y, z)] = (STAKE, (('axis', 'y'),))
            blocks[(x, 5, z)] = (POST_CAP, ())
        blocks[(x, 4, 1)] = (TORCH, (('facing', 'south'),))   # on the post's yard face
    for x in range(left + 1, right):
        for y in (1, 2, 3, 4):
            blocks.pop((x, y, 0), None)          # the opening, clear up to the lintel
        blocks[(x, 1, 0)] = gate('south')        # the leaf itself
        blocks[(x, 3, 0)] = (DECK, ())           # the lintel over it
        blocks[(x, 4, 0)] = (DECK, ())
        for y in (1, 2):
            blocks[(x, y, 1)] = (STAKE, (('axis', 'y'),))
    return blocks


def corner(blocks):
    """The run's first half turned through a right angle and joined to itself, the way the wall corner was."""
    arm = {(x, y, z): state for (x, y, z), state in blocks.items() if x < LENGTH // 2}
    turned = {(z, y, x): state for (x, y, z), state in arm.items()}
    out = dict(arm)
    for pos, state in turned.items():
        out.setdefault(pos, state)
    return out


def size_of(blocks):
    xs = [p[0] for p in blocks]
    ys = [p[1] for p in blocks]
    zs = [p[2] for p in blocks]
    return [max(xs) + 1, max(ys) + 1, max(zs) + 1]


def check(blocks):
    known = kit.registered()
    return {name for name, _ in ((s[0], None) for s in blocks.values())
            if name.startswith('tolkienmobs:') and name.split(':', 1)[-1] not in known}


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the three pieces')
    args = parser.parse_args(argv[1:])

    pieces = [
        ('carn_palisade_run', run()),
        ('carn_palisade_corner', corner(run())),
        ('carn_palisade_gate', gate_piece()),
    ]
    for name, blocks in pieces:
        unknown = check(blocks)
        if unknown:
            raise SystemExit('%s uses blocks the mod does not register: %s' % (name, sorted(unknown)))
        size = size_of(blocks)
        print('%-24s %3d x %3d x %3d  %4d cells  %s' % (
            name, size[0], size[1], size[2], len(blocks),
            ', '.join('%s %d' % kv for kv in collections.Counter(s[0].split(':')[-1]
                                                                 for s in blocks.values()).most_common(4))))

    if not args.write:
        print('\n(dry run: nothing written)')
        return 0

    OUT.mkdir(parents=True, exist_ok=True)
    for name, blocks in pieces:
        size = size_of(blocks)
        path = OUT / (name + '.nbt')
        gb.write_tile(blocks, (0, 0, 0), size, path, False)
        back, box = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
        same = sum(1 for p, s in blocks.items() if back.get(p) == s)
        print('wrote %-34s %d cells read back at %d x %d x %d, %d match' % (
            path.name, len(back), box[0], box[1], box[2], same))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
