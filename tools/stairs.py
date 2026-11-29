"""Turn the stairs of a piece the converter had no metadata for.

The 2012 and 2013 `.schematic` files left the stair halves out - the Town Hall carries 699 of its 796
stairs at metadata 0, the blockhouse 1011 of 1082 - so `schematic_structure.py` wrote every one of
them `facing=east`, and a roof whose slopes do not run east reads as a staircase.  `lost_stairs()`
says so at conversion; this turns them back where the shape is sure enough to say which way.

**The two tests, and why both.**  A stair's turn is in the shape around it, and there are two shapes
that speak:

* *the wall it is set against* - its own course is solid in front of it and open behind it, which is
  what a stair set into a roof looks like from above.  Alone, this answers for a lot of stairs and
  is wrong about one in four.
* *the plane it stands on* - the tops of the columns within three blocks of it fit a roof plane
  rising one block a block, and the stair faces up it.  Alone, this answers for fewer stairs.

Where both name the same direction the answer is the one this writes.  **It is not certain.**  On
the two pieces whose states survived - the auction house, which is the owner's own build, and the
Town Hole, cut from a modern `.schem` - both tests agree with the face the build already has 63 times
in 70 and 37 in 43.  That is the best this repo can do with the shape alone, which is why the pass is
listed before it is written and why the two surviving pieces are not in the default list: running it
on them would turn ninety-eight and forty-one stairs that are already right.

    python tools/stairs.py                 what every converted piece would change
    python tools/stairs.py --only mill     the same, for one piece
    python tools/stairs.py --only mill --write

Re-running it writes nothing: a stair the tests already agree with is left alone.
"""
import argparse
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import grab_build as gb  # noqa: E402

FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"

# The pieces converted from a `.schematic`, in plan order.  The auction house is not here: it was
# built here and its stairs are the answer, and neither is the Town Hole, which came from a `.schem`
# that kept its states.
PIECES = ["market", "cottage", "granary", "mathom_house", "mill", "trading_hall", "town_hall",
          "blockhouse", "well"]

# What a stair can be set against: anything but these.  A plant, a torch or a pane is not a wall, and
# a stair laid against one is a stair in the open.
OPEN = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:water",
        "minecraft:lava", "minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern",
        "minecraft:dead_bush", "minecraft:snow", "minecraft:vine", "minecraft:lily_pad",
        "minecraft:cobweb", "minecraft:rail", "minecraft:carpet", "minecraft:banner",
        "minecraft:torch", "minecraft:wall_torch", "minecraft:lantern",
        "minecraft:white_wool", "minecraft:magenta_wool", "minecraft:yellow_wool",
        "minecraft:light_blue_wool", "minecraft:lime_wool", "minecraft:pink_wool",
        "minecraft:gray_wool", "minecraft:light_gray_wool", "minecraft:cyan_wool",
        "minecraft:purple_wool", "minecraft:blue_wool", "minecraft:brown_wool",
        "minecraft:green_wool", "minecraft:red_wool", "minecraft:black_wool",
        "minecraft:orange_wool"}

FACING = [((-1, 0), "west"), ((1, 0), "east"), ((0, -1), "north"), ((0, 1), "south")]

# The plane: a window this wide, this many columns of it before it is trusted, and a slope this
# steep (blocks of fall per block out).  Measured against the two pieces whose states survived.
WINDOW = 3
COLUMNS = 16
SLOPE = 0.75


def load(path):
    root = gb.read_nbt(path.read_bytes())
    palette = []
    for entry in root["palette"]:
        props = entry.get("Properties") or {}
        palette.append((entry["Name"], tuple(sorted((k, str(v)) for k, v in props.items()))))
    cells = {}
    for block in root["blocks"]:
        cells[tuple(int(v) for v in block["pos"])] = palette[int(block["state"])]
    return tuple(int(v) for v in root["size"]), cells


def solid(cells, pos):
    """Whether a stair could lean on this cell: absent from the template counts as open."""
    state = cells.get(pos)
    return state is not None and state[0] not in OPEN


def tops(cells):
    """The highest solid block in each column of the piece."""
    top = {}
    for (x, y, z) in cells:
        if solid(cells, (x, y, z)) and top.get((x, z), -999) < y:
            top[(x, z)] = y
    return top


def against(cells, pos):
    """The way a stair is set into its own course, or None when the course does not say."""
    x, y, z = pos
    fits = [name for (dx, dz), name in FACING
            if solid(cells, (x + dx, y, z + dz)) and not solid(cells, (x - dx, y, z - dz))]
    return fits[0] if len(fits) == 1 else None


def under(cells, top, pos):
    """The way the roof plane above a stair rises, or None when there is no plane to read."""
    x, y, z = pos
    points = [(dx, dz, top[(x + dx, z + dz)])
              for dx in range(-WINDOW, WINDOW + 1) for dz in range(-WINDOW, WINDOW + 1)
              if (x + dx, z + dz) in top]
    if len(points) < COLUMNS:
        return None
    n = len(points)
    mean_x = sum(p[0] for p in points) / n
    mean_z = sum(p[1] for p in points) / n
    mean_y = sum(p[2] for p in points) / n
    xx = sum((p[0] - mean_x) ** 2 for p in points)
    zz = sum((p[1] - mean_z) ** 2 for p in points)
    xz = sum((p[0] - mean_x) * (p[1] - mean_z) for p in points)
    xy = sum((p[0] - mean_x) * (p[2] - mean_y) for p in points)
    zy = sum((p[1] - mean_z) * (p[2] - mean_y) for p in points)
    det = xx * zz - xz * xz
    if abs(det) < 1e-9:
        return None
    rise_x = (xy * zz - zy * xz) / det
    rise_z = (zy * xx - xy * xz) / det
    if abs(rise_x) < SLOPE and abs(rise_z) < SLOPE:
        return None
    # The plane is highest uphill, and a stair faces up its own step.
    if abs(rise_x) > abs(rise_z):
        return "east" if rise_x < 0 else "west"
    return "north" if rise_z < 0 else "south"


def planned(cells):
    """Every stair the two tests agree on, as (pos, facing now, facing that fits)."""
    top = tops(cells)
    out = []
    for pos, state in sorted(cells.items()):
        name, props = state
        if not name.endswith("_stairs"):
            continue
        if dict(props).get("half") != "bottom":
            continue
        wall = against(cells, pos)
        if wall is None:
            continue
        slope = under(cells, top, pos)
        if slope is None or slope != wall:
            continue
        if dict(props).get("facing") == wall:
            continue
        out.append((pos, dict(props).get("facing"), wall))
    return out


def turn(state, facing):
    name, props = state
    props = tuple(sorted((k, facing if k == "facing" else v) for k, v in props))
    return (name, props)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("files", nargs="*", help="templates to read; the converted pieces by default")
    parser.add_argument("--only", action="append", default=[],
                        help="one piece by name, repeatable")
    parser.add_argument("--write", action="store_true", help="write the files")
    args = parser.parse_args(argv[1:])

    if args.files:
        paths = [pathlib.Path(p) for p in args.files]
    elif args.only:
        paths = [FOLDER / (p + ".nbt") for p in args.only]
    else:
        paths = [FOLDER / (p + ".nbt") for p in PIECES]

    total_stairs = total_planned = changed_files = 0
    for path in paths:
        size, cells = load(path)
        stairs = sum(1 for state in cells.values() if state[0].endswith("_stairs"))
        plan = planned(cells)
        total_stairs += stairs
        total_planned += len(plan)
        print("%s: %d x %d x %d, %d stairs, %d of them lined up with their wall and their roof"
              % (path.name, size[0], size[1], size[2], stairs, len(plan)))
        for pos, was, now in plan:
            print("   %-16s %-5s -> %-5s" % (str(pos), was, now))
        if plan and args.write:
            for pos, _, now in plan:
                cells[pos] = turn(cells[pos], now)
            gb.write_tile(cells, (0, 0, 0), size, path, False)
            changed_files += 1
            check_size, after = load(path)
            if check_size != size:
                raise SystemExit("%s did not read back at its size" % path.name)
            for pos, _, now in plan:
                state = after.get(pos)
                if state is None or dict(state[1]).get("facing") != now:
                    raise SystemExit("%s: %s did not read back: %s" % (path.name, pos, state))
            for state in after.values():
                if state[0].endswith("_stairs") and dict(state[1]).get("facing") not in {
                        name for _, name in FACING}:
                    raise SystemExit("%s: a stair came back with no facing: %s" % (path.name, state))
            again = planned(after)
            if again:
                raise SystemExit("%s: %d stair(s) still line up the other way: %s"
                                 % (path.name, len(again), again[:4]))
            print("   wrote %s and read it back; nothing lines up the other way now" % path.name)
        elif plan:
            print("   unchanged%s" % ("" if args.write else " (dry run: pass --write)"))
    print("\n%d stairs in %d piece(s), %d lined up with their wall and their roof, %d file(s) changed"
          % (total_stairs, len(paths), total_planned, changed_files))
    if not args.write:
        print("Dry run: nothing has been written.  Add --write for one piece, then look at it.")


if __name__ == "__main__":
    main(sys.argv)
