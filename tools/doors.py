"""Put the doors of a converted .schematic back together.

The 2012 and 2013 .schematic authors left every door's orientation out of the file: all 38 doors in
the six pieces converted from that format carry metadata 0, so the converter wrote them all facing
east, and it wrote ``half`` off the wrong bit, so every door arrived as two bottom halves.

A door's orientation is not lost, though - it is in the wall it sits in. The two cells across the
doorway are jambs and the two cells through it are passage, which fixes the axis; which of the two
sides is the outside is read from the length of open air on each side, and from the box's middle
when the two sides answer alike. The half is the course: the lower cell is the bottom of the door
and the one above it the top.

Run it over the converted pieces after any reconversion. Re-running it writes nothing.
"""
import argparse
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import grab_build as gb  # noqa: E402

FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"
PIECES = ["cottage", "granary", "mathom_house", "mill", "town_hall", "trading_hall"]

# A door needs a hole to open onto; anything but these counts as the wall it is set in.
OPEN = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:water",
        "minecraft:lava", "minecraft:short_grass", "minecraft:fern", "minecraft:tall_grass",
        "minecraft:dead_bush", "minecraft:snow"}
REACH = 12
FACING = [((-1, 0), "west"), ((1, 0), "east"), ((0, -1), "north"), ((0, 1), "south")]
STEPS = {name: step for step, name in FACING}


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


def open_at(cells, pos):
    """Whether a hobbit could stand in this cell: absent from the template counts as air."""
    state = cells.get(pos)
    return state is None or state[0] in OPEN


def run(cells, pos, step, reach=REACH):
    """How many clear cells stand in one direction from a door, before the first wall."""
    x, y, z = pos
    dx, dz = step
    for far in range(1, reach + 1):
        if not open_at(cells, (x + dx * far, y, z + dz * far)):
            return far - 1
    return reach


def doors(cells):
    """Every door in the piece, as (lower corner, upper course, block name).

    A column can hold more than one door - the town hall's towers carry one on the ground floor
    and another four courses up - so the cells are taken in runs of adjacent courses, not as one
    group per column.
    """
    found = {}
    for pos, state in cells.items():
        if not state[0].endswith("_door"):
            continue
        found.setdefault((pos[0], pos[2]), []).append((pos[1], state[0]))
    out = []
    for (x, z), courses in sorted(found.items()):
        courses.sort()
        start = None
        for at, (y, block) in enumerate(courses):
            if start is None:
                start = y
            last = at == len(courses) - 1
            if last or courses[at + 1][0] != y + 1:
                run = [c[0] for c in courses if start <= c[0] <= y]
                lower = (x, start, z)
                upper = start + 1 if len(run) == 2 and run[1] == start + 1 else None
                out.append((lower, upper, block, len(run)))
                start = None
    return out


def decide(cells, size, lower):
    """The facing a door must have: jamb axis first, then the longer way out."""
    x, y, z = lower
    solid = {}
    for (dx, dz), name in FACING:
        # Both courses of the doorway, so a jambs' course cannot answer for the door.
        solid[name] = (not open_at(cells, (x + dx, y, z + dz))
                       and not open_at(cells, (x + dx, y + 1, z + dz)))
    wall_x = solid["west"] and solid["east"]
    wall_z = solid["north"] and solid["south"]

    if wall_x and not wall_z:
        axis = ["north", "south"]
    elif wall_z and not wall_x:
        axis = ["east", "west"]
    elif wall_x and wall_z:
        axis = ["north", "south", "east", "west"]
    else:
        axis = ["north", "south", "east", "west"]

    lengths = {name: run(cells, lower, STEPS[name]) for name in axis}
    best = max(lengths.values())
    ahead = [name for name in axis if lengths[name] == best]

    if len(ahead) > 1:
        # The box's own middle: a door turns its back on the building.
        mid_x, mid_z = (size[0] - 1) / 2.0, (size[2] - 1) / 2.0
        ahead.sort(key=lambda name: -((x + STEPS[name][0] - mid_x) * (x - mid_x)
                                      + (z + STEPS[name][1] - mid_z) * (z - mid_z)))
    return ahead[0], lengths, solid


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("files", nargs="*", help="templates to repair; the six by default")
    parser.add_argument("--write", action="store_true", help="write the files")
    args = parser.parse_args(argv[1:])

    paths = [pathlib.Path(p) for p in args.files] or [FOLDER / (p + ".nbt") for p in PIECES]
    total = 0
    wrote = 0
    for path in paths:
        size, cells = load(path)
        before = dict(cells)
        changed = []
        odd = []
        pairs = doors(cells)
        for lower, upper, block, cells_in_run in pairs:
            x, y, z = lower
            if upper is None:
                odd.append((lower, "%d course(s) in the run - not a door a hobbit walks through"
                            % cells_in_run))
                continue
            facing, lengths, solid = decide(cells, size, lower)
            # A double door: two leaves side by side at one course, hinges to the outsides so the
            # pair meets in the middle. The leaf at the lower x (or z, for a door facing along x)
            # takes the left hinge, which is the arrangement the smial was built with.
            step = STEPS[facing]
            beside = [(x - step[1], z + step[0]), (x + step[1], z - step[0])]
            leaves = [pos for pos in beside
                      if (cells.get((pos[0], y, pos[1])) or ("",))[0] == block]
            hinge = "left"
            if leaves:
                mine = x if step[1] else z
                others = [pos[0] if step[1] else pos[1] for pos in leaves]
                hinge = "left" if mine < min(others) else "right"

            # A door's two halves are `lower` and `upper`; `bottom` and `top` are the trapdoor's
            # words, and a door written with them is a door this version drops the state of.
            for course, half in ((y, "lower"), (y + 1, "upper")):
                props = (("facing", facing), ("half", half), ("hinge", hinge),
                         ("open", "false"), ("powered", "false"))
                state = (block, props)
                if cells.get((x, course, z)) != state:
                    cells[(x, course, z)] = state
                    changed.append(((x, course, z), facing, half, hinge))
        total += len(pairs)
        if changed:
            wrote += 1
        print("%s: %s x %s x %s, %d door(s), %d cell(s) changed, %d odd" %
              (path.name, size[0], size[1], size[2], len(pairs), len(changed), len(odd)))
        for pos, why in odd:
            print("   odd   %-14s %s" % (pos, why))
        for pos, facing, half, hinge in changed:
            print("   %-14s facing=%-5s half=%-6s hinge=%s" % (pos, facing, half, hinge))
        for lower, upper, _, _ in pairs:
            facing, lengths, solid = decide(before, size, lower)
            best = max(lengths.values())
            second = sorted(lengths.values())[-2] if len(lengths) > 1 else -1
            print("   read  %-14s %-5s open n/s/e/w %d/%d/%d/%d  jambs %s  margin %d%s" %
                  (lower, facing, lengths.get("north", -1), lengths.get("south", -1),
                   lengths.get("east", -1), lengths.get("west", -1),
                   "".join(k[0] for k, v in solid.items() if v), best - second,
                   "  <-- by eye" if best - second <= 1 else ""))
        if changed and args.write:
            gb.write_tile(cells, (0, 0, 0), size, path, False)
            check_size, after = load(path)
            if check_size != size:
                raise SystemExit("%s did not read back at its size" % path.name)
            for pos, facing, half, hinge in changed:
                state = after.get(pos)
                if state is None or dict(state[1]).get("facing") != facing \
                        or dict(state[1]).get("half") != half \
                        or dict(state[1]).get("hinge") != hinge:
                    raise SystemExit("%s: %s did not read back: %s" % (path.name, pos, state))
            print("   wrote %s and read it back" % path.name)
    print("\n%d doors in %d pieces, %d file(s) changed%s" %
          (total, len(paths), wrote, "" if args.write else " (dry run: pass --write)"))


if __name__ == "__main__":
    main(sys.argv)
