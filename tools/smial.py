#!/usr/bin/env python3
"""Builds Michel Delving's smial: the owner's arched face, a bank raised behind it, and a room.

`Hobbit8.schematic` is one of the nine 2015 hobbit holes in `templates/schematics/hobbit_holes/`,
and like the rest it is a *face*: a grass mound with a sandstone-and-plaster arch and a garden
behind it, and nothing hollow anywhere in its box. The owner's word is to build the smial for
real from it - raise the hill round the face and carve a room behind the arch with a floor, walls,
a ceiling and a door that closes - so this keeps the face as it is and replaces everything north
of it with a bank.

What the source's south wall actually is, cell by cell:

    z 13 is the wall, one course thick, sandstone with a plaster arch (white terracotta) round
    x8 to x10, a glass pane at (9, 7) and a painted orange block at (9, 6);
    the wall is *open* at y4 for x8 to x10 and blocked again at y5 by the plaster, so the doorway
    it draws is one course tall - a painted hole, not a door.

So the door is cut here: the opening is x8 to x9, two courses (y4 and y5), with x10 filled back in
at y4 to give the hole a jamb, and a pair of oak doors hung in it - lower halves on the sill at y4,
upper halves at y5, hinges meeting in the middle. The room behind is 10 wide (x4 to x13), 8 deep
(z5 to z12) and 4 tall (y4 to y7), with stone-brick walls at x3 and x14, a stone-brick back wall
at z4, a stone-brick ceiling at y8 and an oak-plank floor at y3 - the sill of the door, level with
the ground outside, so a hobbit walks in without a step.

The bank is raised to the face's own silhouette: each column is filled up to the height of the
face in front of it, so the mound keeps the profile it was drawn with, and it is held at least two
courses above the ceiling over the room so the room is buried in earth rather than in a shell. At
the back (z0 to z4) it falls away two courses per course down to the ground, so the piece can
stand on the town's hill instead of ending in a wall of dirt.

    python tools/smial.py --out src/main/resources/data/tolkienmobs/structure/micheldelving/smial.nbt
"""
import argparse
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb
from schematic_structure import DROP, REPLACE, SHIRE, read_schematic, state

ROOT = pathlib.Path(__file__).resolve().parents[1]
SOURCE = ROOT / "templates/schematics/hobbit_holes/Hobbit8.schematic"
DEFAULT_OUT = ROOT / "src/main/resources/data/tolkienmobs/structure/micheldelving/smial.nbt"

WALL = "minecraft:stone_bricks"
FLOOR = "minecraft:oak_planks"
DOOR = "minecraft:oak_door"
SILL = "minecraft:sandstone"

# The wall plane, the room, and the face's own edges.
FACE_Z = 13
ROOM_X = (4, 13)
ROOM_Z = (5, 12)
ROOM_Y = (4, 7)
CEIL = 8
WALL_X = (3, 14)
BACK_Z = 4
OVERHEAD = 11       # the bank rises to the face's own crown, three courses over the ceiling
DOOR_X = (8, 9)
DOOR_Y = (4, 5)
# The 2015 file was saved on a plinth of three courses of stone brick, which is the schematic's
# floor rather than the build's; the piece sits on the ground, so those courses come off and the
# garden's own ground course becomes the template's.
PLINTH = 3

GRASS = "minecraft:grass_block"
DIRT = "minecraft:dirt"
PLANTS = ["minecraft:short_grass", "minecraft:fern", "minecraft:poppy", "minecraft:dandelion"]

# The room's furniture, in the template's own courses: the hearth on the back wall opposite the
# door, a table under it with a chair on each side, and the bed in the corner by the west wall.
# Nothing here is a new kind of thing - it is stone brick from the walls, the oak of the floor,
# the pack's own bench of a slab and an open trapdoor, a campfire that never goes out and a bed.
FIRE = ("minecraft:campfire", (("facing", "north"), ("lit", "true"), ("signal_fire", "false"),
                              ("waterlogged", "false")))
SEAT = ("minecraft:oak_slab", (("type", "bottom"),))
TABLE_TOP = ("minecraft:oak_slab", (("type", "bottom"),))
LEG = ("minecraft:oak_fence", ())
BACK = ("minecraft:oak_trapdoor", (("facing", "north"), ("half", "bottom"), ("open", "true"),
                                  ("powered", "false"), ("waterlogged", "false")))
BACK_S = ("minecraft:oak_trapdoor", (("facing", "south"), ("half", "bottom"), ("open", "true"),
                                    ("powered", "false"), ("waterlogged", "false")))


def load(path):
    """The face as drawn, through the same Shire pass every other piece here takes."""
    width, height, length, cells, unknown = read_schematic(pathlib.Path(path))
    out = {}
    for pos, (block_id, meta) in cells.items():
        named = state(block_id, meta)
        if named is None:
            continue
        if named[0] in DROP:
            continue
        if named[0] in REPLACE:
            named = REPLACE[named[0]]
        elif named[0] in SHIRE:
            named = (SHIRE[named[0]], named[1])
        out[pos] = (named[0], tuple(sorted(named[1])))
    if unknown:
        print("unmapped ids, left as air: %s" % sorted(unknown.items()))
    return (width, height, length), out


def face_profile(cells, size):
    """The height of the face at each x: the highest cell written in the wall plane."""
    width, height, _ = size
    top = {}
    for x in range(width):
        high = 3
        for y in range(height):
            if (x, y, FACE_Z) in cells:
                high = max(high, y)
        top[x] = high
    return top


def build(size, cells):
    width, height, depth = size
    out = {}
    profile = face_profile(cells, size)

    # The face itself, and the garden in front of it, stay exactly as drawn, less the plinth.
    for pos, state in cells.items():
        if pos[2] >= FACE_Z and pos[1] >= PLINTH:
            out[pos] = state

    # The bank: fill each column up to the face's silhouette, never lower than two courses over
    # the ceiling, falling two courses per course at the back so the piece sits on a hill.
    for x in range(width):
        base = profile.get(x, 3)
        if ROOM_X[0] - 1 <= x <= ROOM_X[1] + 1:
            base = max(base, OVERHEAD)
        for z in range(FACE_Z):
            surface = base - 2 * (BACK_Z - z) if z < BACK_Z else base
            surface = min(surface, height - 2)
            if surface < 3:
                continue
            for y in range(3, surface + 1):
                out[(x, y, z)] = (DIRT, ())
            out[(x, surface, z)] = (GRASS, ())

    # The room: floor at the sill, air to the ceiling, walls a block thick, ceiling over the lot.
    for x in range(ROOM_X[0], ROOM_X[1] + 1):
        for z in range(ROOM_Z[0], ROOM_Z[1] + 1):
            out[(x, 3, z)] = (FLOOR, ())
            for y in range(ROOM_Y[0], ROOM_Y[1] + 1):
                out.pop((x, y, z), None)
    for y in range(ROOM_Y[0], ROOM_Y[1] + 1):
        for z in range(BACK_Z, FACE_Z):
            out[(WALL_X[0], y, z)] = (WALL, ())
            out[(WALL_X[1], y, z)] = (WALL, ())
        for x in range(WALL_X[0], WALL_X[1] + 1):
            out[(x, y, BACK_Z)] = (WALL, ())
    for x in range(WALL_X[0], WALL_X[1] + 1):
        for z in range(BACK_Z, FACE_Z):
            out[(x, CEIL, z)] = (WALL, ())

    # The face's ground course is open from x4 to x10 - the porch the arch draws - and a porch is
    # a hole in the room's south wall. Every cell of the wall plane the room stands behind is made
    # solid in the face's own sandstone, so the wall is one course thick from x3 to x14 all the way
    # up, with the window panes and the torch the face already hangs in it left where they are.
    for y in range(ROOM_Y[0], ROOM_Y[1] + 1):
        for x in range(WALL_X[0], WALL_X[1] + 1):
            if (x, y, FACE_Z) not in out:
                out[(x, y, FACE_Z)] = (SILL, ())

    # The doorway the face only painted: a two-course hole, a jamb where the wall was open, and
    # a pair of doors hung so the two leaves meet in the middle.
    out[(DOOR_X[0], DOOR_Y[0] - 1, FACE_Z)] = (FLOOR, ())
    out[(DOOR_X[1], DOOR_Y[0] - 1, FACE_Z)] = (FLOOR, ())
    out[(DOOR_X[1] + 1, DOOR_Y[0], FACE_Z)] = (SILL, ())
    for index, x in enumerate(DOOR_X):
        hinge = "left" if index == 0 else "right"
        for y in DOOR_Y:
            half = "lower" if y == DOOR_Y[0] else "upper"
            out[(x, y, FACE_Z)] = (DOOR, (("facing", "south"), ("half", half), ("hinge", hinge),
                                         ("open", "false"), ("powered", "false")))

    # A room with no light in it is a room that grows spiders: two lanterns hang from the ceiling,
    # symmetric about the door, and the hearth and the furniture are the assembly's to place.
    for x in (6, 11):
        out[(x, ROOM_Y[1], 8)] = ("minecraft:lantern", (("hanging", "true"),
                                                      ("waterlogged", "false")))

    # A scatter of grass and flowers on the new bank, and nothing standing in front of the door.
    seed = 7919
    for x in range(width):
        for z in range(FACE_Z):
            surface = None
            for y in range(height - 1, 2, -1):
                if out.get((x, y, z), (None,))[0] == GRASS:
                    surface = y
                    break
            if surface is None:
                continue
            if x in (DOOR_X[0], DOOR_X[1], DOOR_X[1] + 1) and z >= FACE_Z - 2:
                continue
            seed = (seed * 1103515245 + 12345) & 0x7FFFFFFF
            roll = (seed >> 16) % 11
            if roll < 3:
                out[(x, surface + 1, z)] = (PLANTS[roll % len(PLANTS)], ())

    return furnish(out)


def furnish(out):
    """A hearth, a table with two chairs, and a bed - plain, and all of it out of what the room
    is already built of. Coordinates are the template's own courses; the plinth is added here."""
    def put(x, y, z, state):
        out[(x, y + PLINTH, z)] = state

    # The hearth: a hearthstone in the floor, two stone-brick cheeks, a fire between them and the
    # breast carried up into the ceiling - all of it against the back wall, facing the door.
    for x in range(7, 10):
        put(x, 0, 5, (WALL, ()))
        put(x, 2, 5, (WALL, ()))
        put(x, 3, 5, (WALL, ()))
    put(7, 1, 5, (WALL, ()))
    put(9, 1, 5, (WALL, ()))
    put(8, 1, 5, FIRE)
    put(8, 4, 5, (WALL, ()))

    # The table: three planks of oak slab laid on two fence legs, one course above the floor.
    for x in range(6, 9):
        put(x, 2, 8, TABLE_TOP)
    put(6, 1, 8, LEG)
    put(8, 1, 8, LEG)

    # A chair on each side of it: a slab to sit on and an open trapdoor for a back.
    put(7, 1, 7, SEAT)
    put(7, 2, 7, BACK)
    put(7, 1, 9, SEAT)
    put(7, 2, 9, BACK_S)

    # The bed in the corner: head against the west wall, foot towards the room.
    put(4, 1, 11, ("minecraft:red_bed", (("facing", "west"), ("occupied", "false"),
                                         ("part", "head"))))
    put(5, 1, 11, ("minecraft:red_bed", (("facing", "west"), ("occupied", "false"),
                                         ("part", "foot"))))
    return out


def enclosed(size, cells):
    """True when the room's air cannot be reached from the box's edge."""
    from collections import deque
    width, height, depth = size
    air = {(x, y, z) for x in range(width) for y in range(height) for z in range(depth)
           if (x, y, z) not in cells}
    seen = set()
    queue = deque()
    for cell in air:
        if cell[0] in (0, width - 1) or cell[1] in (0, height - 1) or cell[2] in (0, depth - 1):
            seen.add(cell)
            queue.append(cell)
    while queue:
        x, y, z = queue.popleft()
        for n in ((x + 1, y, z), (x - 1, y, z), (x, y + 1, z), (x, y - 1, z), (x, y, z + 1),
                  (x, y, z - 1)):
            if n in air and n not in seen:
                seen.add(n)
                queue.append(n)
    room = [(x, y, z) for x in range(ROOM_X[0], ROOM_X[1] + 1) for y in range(ROOM_Y[0], ROOM_Y[1] + 1)
            for z in range(ROOM_Z[0], ROOM_Z[1] + 1)]
    open_cells = [c for c in room if c in seen]
    return not open_cells, len(open_cells)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--out", default=str(DEFAULT_OUT))
    args = parser.parse_args(argv[1:])

    size, cells = load(SOURCE)
    print("face %d x %d x %d, %d cells as drawn" % (size + (len(cells),)))
    out = build(size, cells)

    height = size[1]
    top = max(y for (x, y, z) in out)
    height = max(height, top + 1)
    cells_out = {pos: state for pos, state in out.items()}

    sealed, leaking = enclosed((size[0], height, size[2]), cells_out)
    print("room %d x %d x %d at x%d-%d z%d-%d y%d-%d: %s"
          % (ROOM_X[1] - ROOM_X[0] + 1, ROOM_Y[1] - ROOM_Y[0] + 1, ROOM_Z[1] - ROOM_Z[0] + 1,
             ROOM_X[0], ROOM_X[1], ROOM_Z[0], ROOM_Z[1], ROOM_Y[0], ROOM_Y[1],
             "sealed" if sealed else "%d cell(s) open to the outside" % leaking))
    doors = sum(1 for state in cells_out.values() if state[0] == DOOR)
    print("doors %d, wall-plane cells %d" % (doors, sum(1 for p in cells_out if p[2] == FACE_Z)))
    furniture = {}
    for (x, y, z), state in cells_out.items():
        name = state[0]
        if name in ("minecraft:campfire", "minecraft:oak_fence", "minecraft:red_bed") or (
                name in ("minecraft:oak_slab", "minecraft:oak_trapdoor") and y >= PLINTH + 1):
            furniture[(x, y - PLINTH, z)] = name
    print("furniture %d cells: %s" % (len(furniture),
          ", ".join(sorted(name.replace("minecraft:", "") for name in furniture.values()))))
    if not sealed:
        raise SystemExit("the room is not enclosed")

    shifted = {(x, y - PLINTH, z): state for (x, y, z), state in cells_out.items()
               if y >= PLINTH}
    path = pathlib.Path(args.out)
    path.parent.mkdir(parents=True, exist_ok=True)
    gb.write_tile(shifted, (0, 0, 0), (size[0], height - PLINTH, size[2]), path, False)

    root = gb.read_nbt(path.read_bytes())
    print("%s: size %s, %d blocks, palette %d, DataVersion %s"
          % (path.name, tuple(root["size"]), len(root["blocks"]), len(root["palette"]),
             root["DataVersion"]))


if __name__ == "__main__":
    main(sys.argv)
