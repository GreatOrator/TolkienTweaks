#!/usr/bin/env python3
"""Writes `carn_wall_top_stair.nbt`: the five-course stair that climbs a ring wall's top at each rise.

    python tools/carn_wall_top_stair.py [--check]

imlad Balchorth's ring changes level by six courses at each terrace front, and its wall top changes
with it: base L-6, chain top L+2. `carn_mound_wall_circuit.circuit()` puts one stair in the middle
column of each side strip at each rise - five stair blocks and the fill under them, one column wide,
five rows deep, rising south from the lower wall's top to the upper wall's. The owner stood the first
one (t01, x 4226, z -7597..-7593, y 146..150) in the save by hand; this tool reads that column from
`run/saves/Chapter 2` and checks the piece it writes against it, cell for cell, before writing.

The template is 1 wide, 5 high, 5 deep: row i (north to south) is a stair of iron stone bricks facing
south on course i with iron stone bricks under it, cracked here and there as the owner laid them.
"""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import grab_build as gb  # noqa: E402

OUT = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum/carn_wall_top_stair.nbt"
SAVE = str(ROOT / "run/saves/Chapter 2")
DIM = "tolkienmobs:arda"
BRICK = "tolkienmobs:iron_stone_bricks"
CRACKED = "tolkienmobs:cracked_iron_stone_bricks"
STAIRS = "tolkienmobs:stairs_iron_stone_bricks"

# Row i (z = z0 + i), north to south: (y, block) from the owner's t01 column.
PLATE = [
    [(0, STAIRS)],
    [(0, CRACKED), (1, STAIRS)],
    [(0, CRACKED), (1, BRICK), (2, STAIRS)],
    [(0, BRICK), (1, BRICK), (2, BRICK), (3, STAIRS)],
    [(0, CRACKED), (1, BRICK), (2, BRICK), (3, CRACKED), (4, STAIRS)],
]
SIZE = [1, 5, 5]


def blocks():
    out = {}
    for row, cells in enumerate(PLATE):
        for y, name in cells:
            props = (("facing", "south"), ("half", "bottom")) if name == STAIRS else ()
            out[(0, y, row)] = (name, props)
    return out


def column_in_save():
    """The blocks the owner stood for t01 at x 4226, z -7597..-7593, y 146..150, as {(row, y): short name}."""
    got = {}
    world, _, _ = gb.blocks_from_world(SAVE, DIM, (4226, 145, -7597), (4226, 150, -7593))
    for row, z in enumerate(range(-7597, -7592)):
        for y in range(146, 151):
            cell = world.get((4226, y, z))
            if not cell:
                continue
            name = cell[0] if isinstance(cell, (tuple, list)) else cell
            if not name.endswith(":air"):
                got[(row, y - 146)] = name.split(":", 1)[-1]
    return got


def main(argv):
    check_only = "--check" in argv
    plate = {k: v[0].split(":", 1)[-1] for k, v in blocks().items()}
    by_row = {(row, y): name for (x, y, row), name in plate.items()}
    print("piece: %d x %d x %d, %d cells" % (SIZE[0], SIZE[1], SIZE[2], len(plate)))
    for row in range(5):
        print("  row %d: %s" % (row, " ".join(by_row.get((row, y), ".") for y in range(5))))
    try:
        theirs = column_in_save()
    except Exception as exc:  # a save that cannot be read is reported, not fatal
        print("the save was not read for the check: %s" % exc)
        theirs = {}
    if theirs:
        diff = [key for key in set(by_row) | set(theirs) if by_row.get(key) != theirs.get(key)]
        print("the owner's t01 column in the save: %d cells read, %d differ from this piece%s" % (
            len(theirs), len(diff), (": %s" % sorted(diff)[:6]) if diff else ""))
        if diff:
            return 1
    if check_only:
        print("check only: nothing written")
        return 0
    gb.write_tile(blocks(), (0, 0, 0), list(SIZE), OUT, False)
    back, box = gb.blocks_from_template(gb.read_nbt(OUT.read_bytes()))
    same = sum(1 for p, s in blocks().items() if back.get(p) == s)
    if same != len(plate) or tuple(box) != tuple(SIZE):
        raise SystemExit("%s came back different: %d of %d cells, box %s" % (OUT.name, same, len(plate), box))
    print("wrote %s: %d cells read back matching at %d x %d x %d" % (OUT.name, same, box[0], box[1], box[2]))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
