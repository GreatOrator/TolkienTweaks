#!/usr/bin/env python3
"""The Small Medieval Village, cut out of the save it was built in.

Four ammolite markers stand on the build's own ground: (828, 4, -654), (970, 4, -654), (828, 4, -551)
and (970, 4, -551). They are the corners, they are the course the village stands on, and the
village is everything above that course inside them - 143 by 104, nineteen rows up to y 22.

The markers themselves are taken out of the piece: they were put there to say where the corners
were, and a structure that carries four blocks of ammolite in its corners carries a stranger's
scaffolding. Each becomes the grass it was placed into, so the cut is the build and nothing else.

What the cut keeps is what the mod's pieces keep: no air, so a piece is a shape rather than a box,
and its waterlogged flags are read against its own water, the same as `tools/dry_pieces.py`. The
pond in the garden is the piece's own water and stays.

The piece is written to `structure/small_medieval_village.nbt` and waits there. It is not in any
plan: it is placed once a site is chosen, and the site's own row goes into whatever plan the site
belongs to - `tools/michel_grounds.json` for Michel Delving, or a faction's own plan - with the
course the village's ground is to stand on.

    python tools/medieval_village.py            # say what the cut is, and write nothing
    python tools/medieval_village.py --write    # write the structure
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import dry_pieces  # noqa: E402
from grab_build import blocks_from_world, write_tile  # noqa: E402

WORLD = "run/saves/Small Medieval Village"
DIMENSION = "overworld"
LOW = (828, 4, -654)
HIGH = (970, 22, -551)
MARKER = "tolkienmobs:block_ammolite"
GROUND = ("minecraft:grass_block", ())
OUT = HERE / "src/main/resources/data/tolkienmobs/structure/small_medieval_village.nbt"


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--write", action="store_true", help="write the structure")
    args = parser.parse_args(argv[1:])

    blocks, size, low = blocks_from_world(WORLD, DIMENSION, LOW, HIGH)
    markers = [pos for pos, state in blocks.items() if state[0] == MARKER]
    for pos in markers:
        blocks[pos] = GROUND
    kinds = collections.Counter(state[0].split(":")[-1] for state in blocks.values()
                                if state[0] != "minecraft:air")
    water = sum(1 for state in blocks.values() if state[0] == "minecraft:water")
    print("cut %d by %d by %d from %s at %s: %d block(s) of %d kinds, %d marker(s) taken out, %d water"
          % (size[0], size[1], size[2], WORLD, LOW, sum(kinds.values()), len(kinds), len(markers), water))
    for name, count in kinds.most_common(8):
        print("    %-28s %d" % (name, count))
    if not args.write:
        return 0
    OUT.parent.mkdir(parents=True, exist_ok=True)
    if not write_tile(blocks, low, size, OUT, False):
        raise SystemExit("the cut wrote no block at all")
    dried, kept, total, in_water = dry_pieces.dry(OUT, True)
    print("wrote %s (%d bytes): %d block(s), dried %d cut-away waterlogged block(s), kept %d in water"
          % (OUT.relative_to(HERE), OUT.stat().st_size, total, dried, kept))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
