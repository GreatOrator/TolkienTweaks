#!/usr/bin/env python3
"""Turns the converted jeweller's shop into a museum, block for block.

`PKSJewelry` was built as a shop, and the things that say *shop* rather than *museum* are its fittings,
not its walls: three emerald blocks standing open on the south counter, stone counters along the north
and west walls with flower pots set on them, and two furnaces in the south-west corner with iron bars
screening a niche behind. The shell stays exactly as it is - this rewrites fittings only, and never a
block that is part of the building.

What it does, and why each one is a museum and not a shop:

    counter   `stone` counters become `chiseled_stone_bricks` plinths - a display stands on a carved
              block where goods sat on a plain one - and every plinth gets a `glass` case above it,
              replacing the flower pots that were decorating the shop's displays.
    stock     the three emerald blocks on the open counter become glass cases; the gems go behind
              the iron bars instead, a plinth in the niche at (17, 1, 13) with the emerald on it,
              which is how a museum shows the one thing worth showing.
    aisle     two free-standing cases in the middle of the hall, plinth and glass each, so the floor
              reads as a gallery to walk round rather than a room to cross.
    archive   the two furnaces become bookshelves: the record of the town's mathoms, not a workshop.
    colour    the lime and light-grey wools go back to white - bunting is not display.

Every placement is checked first: a cell is only written where it is empty (or holds exactly the block
being replaced), and anything that is not as expected is reported and left alone, so this cannot cut a
hole in the building. Run it after `schematic_structure.py` has written the template:

    python tools/schematic_structure.py "Templates/schematics/PKSJewelry.schematic" \\
        src/main/resources/data/tolkienmobs/structure/micheldelving/mathom_house.nbt \\
        --shire --smoke --drop-islands --crop
    python tools/mathom_house.py
"""
import argparse
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb

HERE = pathlib.Path(__file__).resolve().parent.parent
DEFAULT = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving/mathom_house.nbt"

PLINTH = ("minecraft:chiseled_stone_bricks", ())
CASE = ("minecraft:glass", ())
SHELF = ("minecraft:bookshelf", ())
GEM = ("minecraft:emerald_block", ())
WHITE = ("minecraft:white_wool", ())
BAR = "minecraft:iron_bars"

# The hall's floor course, and the two cells that make a free-standing case.
HALL_X = range(10, 25)
HALL_Z = range(3, 14)
AISLE = (15, 18)
TREASURY = (17, 13)


def load(path):
    root = gb.read_nbt(path.read_bytes())
    palette = []
    for entry in root["palette"]:
        props = entry.get("Properties") or {}
        palette.append((entry["Name"], tuple(sorted((k, str(v)) for k, v in props.items()))))
    cells = {}
    for block in root["blocks"]:
        pos = tuple(int(v) for v in block["pos"])
        cells[pos] = palette[int(block["state"])]
    return tuple(int(v) for v in root["size"]), cells


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--file", default=str(DEFAULT), help="the template to fit out")
    args = parser.parse_args(argv[1:])

    path = pathlib.Path(args.file)
    size, cells = load(path)
    wide, tall, deep = size
    before = dict(cells)
    changed = []
    refused = []

    def put(pos, state, why):
        if pos in cells and cells[pos][0] == state[0]:
            return
        cells[pos] = state
        changed.append((pos, state[0].replace("minecraft:", ""), why))

    # 1. Every stone counter is a plinth now, and a plinth carries a case.
    counters = [pos for pos, state in cells.items()
                if state[0] == "minecraft:stone" and pos[1] == 1 and pos[0] in HALL_X and pos[2] in HALL_Z]
    for pos in sorted(counters):
        put(pos, PLINTH, "counter to plinth")
        above = (pos[0], pos[1] + 1, pos[2])
        if above not in cells:
            put(above, CASE, "case on plinth")
        elif cells[above][0] == "minecraft:flower_pot":
            put(above, CASE, "decorating pot to case")

    # 2. The open stock becomes cases; the gems go behind the bars.
    for pos in sorted(p for p, state in cells.items() if state[0] == "minecraft:emerald_block"):
        put(pos, CASE, "open stock to case")

    # 3. A workshop is not an archive.
    for pos in sorted(p for p, state in cells.items() if state[0] == "minecraft:furnace"):
        put(pos, SHELF, "furnace to archive")

    # 4. Bunting is not display.
    for pos in sorted(p for p, state in cells.items()
                      if state[0] in ("minecraft:lime_wool", "minecraft:light_gray_wool")):
        put(pos, WHITE, "coloured wool to white")

    # 5. The one thing worth showing, on a plinth in the screened niche.
    gem_at = (TREASURY[0], 1, TREASURY[1])
    if gem_at not in cells and (gem_at[0], gem_at[1] + 1, gem_at[2]) not in cells:
        put(gem_at, PLINTH, "treasury plinth")
        put((gem_at[0], gem_at[1] + 1, gem_at[2]), GEM, "the exhibit")

    # 6. Two cases out in the hall, so the floor reads as a gallery.
    for x in AISLE:
        floor = (x, 1, 10)
        if floor not in cells and (x, 2, 10) not in cells:
            put(floor, PLINTH, "aisle plinth")
            put((x, 2, 10), CASE, "aisle case")
        else:
            refused.append((floor, "not empty, left alone"))

    # 7. Nothing this tool does should touch the bars: they are the niche's screen, not a fitting.
    for pos, state in cells.items():
        was = before.get(pos)
        if was and was[0] == BAR and state is not was:
            cells[pos] = was
            refused.append((pos, "iron bar left as it was"))

    # keep_air=False: the template writes the blocks it is made of, never its empty cells.
    gb.write_tile(cells, (0, 0, 0), size, path, False)

    # Read it back the way the game would.
    read_size, after = load(path)
    if read_size != size or len(after) != len(cells):
        raise SystemExit("the file did not read back as written: %s, %d blocks" % (read_size, len(after)))
    for pos, state in cells.items():
        if after[pos] != state:
            raise SystemExit("block at %s did not read back: %s" % (pos, after[pos]))

    print("%s: %d x %d x %d, %d blocks" % (path.name, wide, tall, deep, len(after)))
    print("  %d fitting(s) changed, %d refused" % (len(changed), len(refused)))
    for pos, name, why in changed:
        print("   %-16s %-24s %s" % (pos, name, why))
    for pos, why in refused:
        print("   refused %-16s %s" % (pos, why))


if __name__ == "__main__":
    main(sys.argv)
