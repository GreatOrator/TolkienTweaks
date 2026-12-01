#!/usr/bin/env python3
"""The town's burrows: one plan in three timbers, and the walled compound laid whole.

`ttmhouse_hobbit_house_5` was drawn for Michel Delving: a small burrow with an arched way in at
the south, a walled garden in front of it and a fence gate on the street, 15 by 10 by 16. A row
of five identical burrows reads as one house repeated, so the plan is written out three times,
each in a different timber, and the town's `hole_a`, `hole_b` and `hole_c` are those copies.

Only the wood changes. Every plank, stair, slab, trapdoor, fence, gate and door of the plan's own
timber - spruce, with dark oak accents - is renamed to the same shape in the copy's timber, and
nothing else is touched: not the white terracotta face, not the stone, not the furniture, not the
beds. The garden's fence and gate change with the house, because a fence of another wood round a
lebethron burrow is a fence borrowed from somewhere else. The plan's leaves are left alone: they
are the garden's planting rather than its joinery.

Each copy is stocked from the same three tables the rest of the town uses, room by room: a chest
below the course its doors stand on is the stores, one on it is the larder and one above it is the
keeping chest (`tools/michel_loot.py` decides, and does the rest of the town).

`ttmhouse_hobbit_house_4` is the town's other burrow, 26 by 16 by 32: a walled garden with a
gated path, the house behind it, a cellar in the bank under its floor and two doors inside the
compound. It is one of a kind, so it is copied whole, and its few cut-away waterlogged blocks are
dried on the way in - the town lays every piece with `LiquidSettings.IGNORE_WATERLOGGING`, so a
wet block in the file arrives wet in a dry town. `tools/dry_pieces.py` is the test, and the same
one is used here.

    python tools/hobbit_holes.py            # write hole_a, hole_b, hole_c and burrow
    python tools/hobbit_holes.py --check    # say what each copy would change, and write nothing
"""
import argparse
import pathlib
import sys
from collections import Counter

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import dry_pieces  # noqa: E402
import michel_loot  # noqa: E402
from grab_build import blocks_from_template, read_nbt, write_tile  # noqa: E402

STRUCTURE = HERE / "src/main/resources/data/tolkienmobs/structure"
OUT = STRUCTURE / "micheldelving"

# The plan's own timber: the primary wood of the house, then the accent it is trimmed in.
SPRUCE, DARK_OAK = "spruce", "dark_oak"

# A copy named here, its source plan, and the two timbers it is cut in: the house, then its trim.
# A wood named here is the mod's own and is spelled shape first - planks_lebethron, not
# lebethron_planks - so a copy can be in the Shire's own lebethron beside the vanilla woods.
COPIES = {
    "hole_a": ("ttmhouse_hobbit_house_5", "lebethron", DARK_OAK),
    "hole_b": ("ttmhouse_hobbit_house_5", "oak", SPRUCE),
    "hole_c": ("ttmhouse_hobbit_house_5", DARK_OAK, "oak"),
    # The walled compound, copied as it stands; no timber is swapped, because it is the only one.
    "burrow": ("ttmhouse_hobbit_house_4", None, None),
}

# The garden's planting, per copy: the plan's own flowers are the middle one's, and the other two are
# planted differently, because a row of burrows with the same four flowers in every garden reads as one
# garden repeated. Only the flowers change - the lawn, the hedges, the fence and the furniture are the
# plan's, and nothing here is a block the garden stands on.
GARDENS = {
    "hole_a": {
        "minecraft:poppy": "minecraft:allium",
        "minecraft:dandelion": "minecraft:cornflower",
        "minecraft:oxeye_daisy": "minecraft:azure_bluet",
        "minecraft:azure_bluet": "minecraft:oxeye_daisy",
    },
    "hole_b": {},
    "hole_c": {
        "minecraft:poppy": "minecraft:red_tulip",
        "minecraft:dandelion": "minecraft:orange_tulip",
        "minecraft:oxeye_daisy": "minecraft:white_tulip",
        "minecraft:azure_bluet": "minecraft:pink_tulip",
    },
}

# The shapes a plan's timber can be asked for by name, and the mod's spelling for its own woods.
SHAPES = ("stripped_log", "stripped_wood", "fence_gate", "pressure_plate", "trapdoor", "planks",
          "stairs", "button", "fence", "slab", "door", "wood", "log", "sign")
SOURCE_WOODS = (SPRUCE, DARK_OAK, "mangrove")
MOD_WOODS = {"lebethron", "mallorn", "culumalda", "dwarven_maple", "mirkwood", "deadwood",
             "fangoak", "fangornoak"}


def swap(name, wood):
    """The same block in another wood, or None when it is not a timber of this plan."""
    if not name.startswith("minecraft:"):
        return None
    short = name.split(":", 1)[1]
    for shape in SHAPES:
        if short.endswith("_" + shape):
            if short[: -len(shape) - 1] not in SOURCE_WOODS:
                return None
            return ("tolkienmobs:%s_%s" % (shape, wood) if wood in MOD_WOODS
                    else "minecraft:%s_%s" % (wood, shape))
    return None


def recut(source, primary, accent, garden=None):
    """The plan's blocks in this copy's two timbers and this copy's planting, and what each became."""
    blocks, size = blocks_from_template(read_nbt((STRUCTURE / (source + ".nbt")).read_bytes()))
    garden = garden or {}
    out = {}
    changed = Counter()
    for pos, state in blocks.items():
        timber = state[0].split(":", 1)[1].rsplit("_", 1)[0] if state[0].startswith("minecraft:") else ""
        wood = primary if timber in (SPRUCE, "mangrove") else accent if timber == DARK_OAK else None
        renamed = (swap(state[0], wood) if wood else None) or garden.get(state[0])
        if renamed:
            changed[(state[0], renamed)] += 1
            out[pos] = (renamed, state[1])
        else:
            out[pos] = state
    return out, size, changed


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--check", action="store_true", help="report and write nothing")
    args = parser.parse_args(argv[1:])

    for name, (source, primary, accent) in COPIES.items():
        garden = GARDENS.get(name, {})
        blocks, size, changed = recut(source, primary, accent, garden)
        print("%s  %d by %d by %d  from %s%s%s: %d block(s) in %d kind(s)"
              % (name, size[0], size[1], size[2], source,
                 "" if primary is None else " in %s over %s" % (primary, accent),
                 "" if not garden else " with its own planting",
                 sum(changed.values()), len(changed)))
        for (before, after), count in changed.most_common(4):
            print("    %-34s -> %-34s %d" % (before, after, count))
        if args.check:
            continue
        path = OUT / (name + ".nbt")
        if not write_tile(blocks, (0, 0, 0), size, path, True):
            raise SystemExit("%s wrote no block at all" % name)
        dried, kept, total, water = dry_pieces.dry(path, True)
        print("    wrote %s (%d bytes), dried %d cut-away waterlogged block(s), kept %d in water"
              % (path.relative_to(HERE), path.stat().st_size, dried, kept))
        # A piece written from its source carries no loot again, so it is stocked here as well.
        floor = michel_loot.floors()[name]
        chests, already, used, held = michel_loot.stamp_piece(name, floor, True)
        print("    %d chest(s) stocked: %s"
              % (chests, ", ".join("%s %d" % (table.split("/", 1)[1], count)
                                   for table, count in sorted(used.items()))))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
