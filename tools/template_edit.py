#!/usr/bin/env python3
"""Edits one structure template by its own blocks, writes it, and reads the file back before anything trusts it.

A piece is a file of blocks and a palette, and some of what it needs is a change to the blocks themselves - a top
carried down at the rim so a hill reads as a mound and not as a square of hillside. This is the writing half of
`tools/doors.py`: that reads a template's blocks and says where its doors are, `grab_build` reads and writes the NBT
itself, and this takes the two and edits the file.

    py -3 tools/template_edit.py <file.nbt> --surface              print the ground map, highest block a column
    py -3 tools/template_edit.py <file.nbt> --mound                say what would come off, write nothing
    py -3 tools/template_edit.py <file.nbt> --mound --write        write it, then read the file back and check it

Nothing is written without `--write`. The write is checked before it is trusted: the file is read again, its size is
the size it had, every block stands inside the template, no two blocks share a position, and every state is a palette
entry. A file that fails a check is reported rather than passed.

**The mound.** Bucklebury's burrow was cut out of a hillside, so it arrived as a box: a plateau at one course with
three cut faces standing square where the cut left them. `--mound` lowers the ground towards the north, west and east
edges of the box, a course a block for six blocks in, with the corners rounded, so the plateau becomes a slope down to
a rim. The south side is left alone because the piece already falls that way and its garden and door are there. Two
rules keep the piece whole:

- only ground comes off - grass, dirt, stone, gravel, sand and the plants on them. A column whose surface is a fence, a
  wall, a plank, a door or a tree stops at it, so nothing the build stands is left standing in the air;
- no column is cut to within a course of its own rooms. The read walks down from the surface, and an air block under the
  ground is a room: the cut stops a course over it, so the burrow stays sealed.
"""
import argparse
import collections
import math
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb  # noqa: E402

#: What a cut may take: the country's own blocks, and the garden's stone edging and steps, which are
     #: part of the shape the cut left square.
GROUND = {
    "minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:rooted_dirt",
    "minecraft:podzol", "minecraft:mycelium", "minecraft:mud", "minecraft:clay", "minecraft:gravel",
    "minecraft:sand", "minecraft:red_sand", "minecraft:sandstone", "minecraft:smooth_sandstone",
    "minecraft:stone", "minecraft:andesite", "minecraft:granite", "minecraft:diorite", "minecraft:tuff",
    "minecraft:deepslate", "minecraft:dirt_path", "minecraft:farmland", "minecraft:snow_block",
    "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:stone_bricks",
    "minecraft:mossy_stone_bricks", "minecraft:stone_stairs", "minecraft:stone_brick_stairs",
    "minecraft:stone_slab", "minecraft:stone_brick_slab",
}
#: What grows on the ground and goes with it.
PLANTS = {
    "minecraft:short_grass", "minecraft:grass", "minecraft:tall_grass", "minecraft:fern", "minecraft:large_fern",
    "minecraft:dandelion", "minecraft:poppy", "minecraft:cornflower", "minecraft:azure_bluet",
    "minecraft:oxeye_daisy", "minecraft:allium", "minecraft:lily_of_the_valley", "minecraft:torchflower",
    "minecraft:dead_bush", "minecraft:sweet_berry_bush",
}

#: How many blocks in from the box's edge the mound is carried, and the course it reaches at the edge itself.
SHOULDER = 8
RIM = 3
#: How far the corners are rounded, in blocks: the edge distance is shortened inside a corner by a quarter circle.
ROUND = 4
#: How far under a surface the read looks for the piece's own rooms before it gives up and cuts the column.
ROOM_DEPTH = 10
#: The tag type of a compound, which is what a list of blocks is.
COMPOUND = 10


def load(path):
    """A template as its root tag, size, palette and blocks: {(x, y, z): (name, properties)}."""
    root = gb.read_nbt(path.read_bytes())
    size = tuple(int(value) for value in root["size"])
    palette = [gb.state_of(entry) for entry in root["palette"]]
    blocks = {}
    for block in root["blocks"]:
        blocks[tuple(int(value) for value in block["pos"])] = palette[block["state"]]
    return root, size, palette, blocks


def write(path, root):
    """Writes a root tag back as a gzipped structure template."""
    path.write_bytes(gb.write_nbt(root))


def name_of(state):
    return state[0]


def surface(blocks, size):
    """The highest block in every column of the template's footprint, or nothing where the column is all air."""
    top = {}
    for (x, y, z), state in blocks.items():
        if name_of(state).endswith(":air"):
            continue
        if y > top.get((x, z), -1):
            top[(x, z)] = y
    return top


def room_under(blocks, x, z, top):
    """The first air block under a column's surface: the piece's own room, or None within ROOM_DEPTH."""
    for y in range(top - 1, max(-1, top - 1 - ROOM_DEPTH), -1):
        state = blocks.get((x, y, z))
        if state is not None and name_of(state).endswith(":air"):
            return y
    return None


def edge_distance(x, z, wide, deep):
    """How far a column stands inside the box's north, west and east edges, its corners rounded.

    The south edge is not read: a piece cut off a hillside already falls that way, and the burrow's own garden and
    door are down there, so the mound is the three faces the cut left square.
    """
    dx = min(x, wide - 1 - x)
    dz = z
    if dx < ROUND and dz < ROUND:
        return max(0, int(round(ROUND - math.hypot(ROUND - dx, ROUND - dz))))
    return min(dx, dz)


def mound(blocks, size):
    """Carries a template's square top down to a rim, and says what it took.

    Every column inside the shoulder is read for its surface, the course the mound wants there, and the first room
    under it. A column with a room within reach is cut no lower than a course over that room; a column whose surface is
    not ground is left exactly as it stands.

    @return (removed, courses, kept): the blocks taken by name, the same by course, and what stopped a column
    """
    wide, deep = size[0], size[2]
    top = surface(blocks, size)
    removed = collections.Counter()
    courses = collections.Counter()
    kept = collections.Counter()
    for x in range(wide):
        for z in range(deep):
            here = top.get((x, z), -1)
            if here < 0:
                continue
            target = RIM + min(SHOULDER, edge_distance(x, z, wide, deep))
            if here <= target:
                continue
            room = room_under(blocks, x, z, here)
            if room is not None:
                target = max(target, room + 2)
            if here <= target:
                continue
            for y in range(here, target, -1):
                state = blocks.get((x, y, z))
                if state is None:
                    continue
                name = name_of(state)
                if name not in GROUND and name not in PLANTS:
                    kept[name] += 1
                    break
                del blocks[(x, y, z)]
                removed[name] += 1
                courses[y] += 1
    return removed, courses, kept


def check(path, size, palette):
    """Reads the file that was written back: its size, every position inside it, its palette, and one block a cell."""
    root, again, written, blocks = load(path)
    if again != size:
        return "size reads %s, not %s" % (again, size)
    if len(root["blocks"]) != len(blocks):
        return "%d block entries for %d columns: two blocks share a position" % (len(root["blocks"]), len(blocks))
    states = set(palette)
    for (x, y, z), state in blocks.items():
        if not (0 <= x < size[0] and 0 <= y < size[1] and 0 <= z < size[2]):
            return "a block stands outside the template at %d, %d, %d" % (x, y, z)
        if state not in states:
            return "a block at %d, %d, %d has a state off the palette" % (x, y, z)
    return None


def draw(top, size):
    """The ground map, one character a column: the highest course in hex, or '.' for a column with no block."""
    out = []
    for z in range(size[2]):
        out.append("%2d " % z + "".join(("%X" % (top[(x, z)] & 0xF)) if (x, z) in top else "."
                                        for x in range(size[0])))
    return "\n".join(out)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("file", help="the structure template to read, and to write with --write")
    parser.add_argument("--surface", action="store_true", help="print the ground map and stop")
    parser.add_argument("--mound", action="store_true", help="carry the square top down to a rim")
    parser.add_argument("--write", action="store_true", help="write the file (default: say what would go)")
    args = parser.parse_args(argv[1:])

    path = pathlib.Path(args.file)
    if not path.is_file():
        raise SystemExit("no template at %s" % path)
    root, size, palette, blocks = load(path)
    if not (args.surface or args.mound):
        parser.error("say what to do: --surface or --mound")
    print("%s: %s, %d blocks, %d palette entries"
          % (path.name, " by ".join(str(value) for value in size), len(blocks), len(palette)))

    if args.surface:
        print(draw(surface(blocks, size), size))
        return 0

    before = len(blocks)
    removed, courses, kept = mound(blocks, size)
    if not removed:
        print("  nothing to take: the top is already a mound")
        return 0
    print("  %d block(s) come off, %d left" % (sum(removed.values()), before - sum(removed.values())))
    for course in sorted(courses, reverse=True):
        print("    y %2d: %d" % (course, courses[course]))
    for name, count in removed.most_common():
        print("    %-34s %d" % (name, count))
    if kept:
        print("  %d column(s) stopped at what the build stands:" % sum(kept.values()))
        for name, count in kept.most_common():
            print("    %-34s %d" % (name, count))
    if not args.write:
        print("  nothing was written (add --write)")
        return 0

    # The entries the cut emptied are dropped and every other entry is left as it was, in its own order and with its
    # own tag: a chest that is still there keeps its loot table, and one the cut took goes with its column.
    root["blocks"] = gb.NbtList(COMPOUND, [block for block in root["blocks"]
                                           if tuple(int(value) for value in block["pos"]) in blocks])
    write(path, root)
    problem = check(path, size, palette)
    if problem:
        raise SystemExit("  written, but the file does not read back clean: %s" % problem)
    print("  written and read back: %s, %d blocks, inside its own size, one block a column, palette intact"
          % (path.name, len(blocks)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
