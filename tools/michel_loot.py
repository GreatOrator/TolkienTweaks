#!/usr/bin/env python3
"""What stands in Michel Delving's chests.

A piece is cut out of a saved world, and a chest cut that way carries no loot table at all: the town
places it empty, and it stays empty for ever. Three tables cover the town between them -

  hobbit_larder   the crocks and jars: a household's pantry, and what a bakehouse, a dairy, a
                  tearoom, an inn or a market stall sells over its counter.
  hobbit_stores   the working stores: string, cloth, leather, iron, coal, planks, bottles, a seed
                  tin and the one tool that works each - a weaver's, a cooper's or a forge's stock.
  hobbit_keeping  the family's own box: the pipe and the three weeds, a book, the flint, a bottle,
                  the jar of coppers with the silver under it, and the parlour's record.

A house is stocked by the room a chest stands in, because a burrow's three rooms are in one piece:
a chest below the course its doors stand on is the stores, a chest on that course is the larder, and
a chest above it is the keeping chest. Every other piece is one room doing one job - a weaver's, a
market's, the town hall's - so it is stocked from one table throughout. The courses come from
`tools/michel_grounds.json`, the same plan the town is laid from.

Only `minecraft:chest` is touched. A barrel is the household's own storage and an ender chest is
nobody's business, and a chest that already holds items is left alone: something put them there.

Running it again is a no-op. It belongs after any tool that rewrites a piece from its source, since
a rebuilt piece is a piece with no loot again - `tools/hobbit_holes.py` calls it for the burrows it
writes.

    python tools/michel_loot.py            # say what each piece would hold, and write nothing
    python tools/michel_loot.py --write    # point every chest in the town at its table
"""
import argparse
import json
import pathlib
import sys
from collections import Counter

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

from grab_build import read_nbt, write_nbt  # noqa: E402

OUT = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"
GROUNDS = HERE / "tools/michel_grounds.json"

LARDER = "tolkienmobs:chests/hobbit_larder"
STORES = "tolkienmobs:chests/hobbit_stores"
KEEPING = "tolkienmobs:chests/hobbit_keeping"

# A home is stocked room by room: its cellar, its larder and its own box.
HOMES = {"burrow", "hole_a", "hole_b", "hole_c", "town_hole", "house_a", "house_b", "house_c", "cottage"}

# One room, one job, one table.
BY_PIECE = {
    # The food of the town: what is baked, churned, brewed and sold over a counter.
    "bakehouse": LARDER,
    "dairy": LARDER,
    "tearoom": LARDER,
    "inn": LARDER,
    "market": LARDER,
    # The goods of the town: what is woven, coopered, forged, stored and traded.
    "weaver": STORES,
    "cooper": STORES,
    "forge": STORES,
    "blockhouse": STORES,
    "trading_hall": STORES,
    # The town's own rooms: its records, its mathoms and its takings.
    "town_hall": KEEPING,
    "mathom_house": KEEPING,
    "auction_house": KEEPING,
}

CHEST = "minecraft:chest"


def floors():
    """Each piece's door course, as the plan seats it, straight out of the grounds table."""
    grounds = json.loads(GROUNDS.read_text(encoding="utf-8"))
    found = {}
    for row in grounds["pieces"].values():
        piece = row["piece"]
        course = row["floor"]
        if found.setdefault(piece, course) != course:
            raise SystemExit("%s is laid on two different courses (%d and %d)"
                             % (piece, found[piece], course))
    return found


def piece_table(name, course):
    """The table a home's chest stands next to, or the piece's one table."""
    if name in HOMES:
        return STORES if course < 0 else LARDER if course == 0 else KEEPING
    if name in BY_PIECE:
        return BY_PIECE[name]
    raise SystemExit("%s holds chests but no table has been chosen for it; add it to BY_PIECE or"
                     " to HOMES in tools/michel_loot.py" % name)


def stamp_piece(name, floor, write):
    """Point every chest in one piece at its table. Returns (chests, already, tables used)."""
    path = OUT / (name + ".nbt")
    root = read_nbt(path.read_bytes())
    names = [entry.get("Name", "minecraft:air") for entry in root["palette"]]
    used = Counter()
    chests = already = held = 0
    for block in root["blocks"]:
        if names[block["state"]] != CHEST:
            continue
        nbt = block.get("nbt")
        if nbt and nbt.get("Items"):
            held += 1  # someone filled this one; leave what they put there
            continue
        chests += 1
        table = piece_table(name, block["pos"][1] - floor)
        used[table.split(":", 1)[1]] += 1
        if nbt is not None and nbt.get("LootTable") == table:
            already += 1
            continue
        if nbt is None:
            nbt = block["nbt"] = {}
        nbt["id"] = CHEST
        nbt["LootTable"] = table
    if write and chests != already:
        path.write_bytes(write_nbt(root))
    return chests, already, used, held


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--write", action="store_true", help="write the tables in, rather than report")
    args = parser.parse_args(argv[1:])

    courses = floors()
    total = Counter()
    pieces = 0
    for path in sorted(OUT.glob("*.nbt")):
        name = path.stem
        chests, already, used, held = stamp_piece(name, courses.get(name, 0), args.write)
        if not chests and not held:
            continue
        pieces += 1
        total.update(used)
        print("%-15s %3d chest(s)  %s%s" % (
            name, chests,
            ", ".join("%s %d" % (table.split("/", 1)[1], count) for table, count in sorted(used.items())),
            "" if not held else "  (%d kept as found)" % held))
    print("%d piece(s), %d chest(s): %s" % (
        pieces, sum(total.values()),
        ", ".join("%s %d" % (table, count) for table, count in sorted(total.items()))))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
