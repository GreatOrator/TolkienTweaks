"""The pieces Michel Delving was still short: workshops, houses, burrows and street furniture.

The town's twenty templates are 2013 shells and the mayor's hole; a town that reads as busy needs
the small buildings a town actually has - a smithy, a bakery, an inn, a row of houses for Men and
a scatter of hobbit holes - and it needs the things that stand in the street: lamps, benches and
signposts. This tool writes them, all in the palette the town already uses, so nothing arrives in
a material the rest of Michel Delving does not have.

Every piece is built on the same grid the plan reads:

* a **door** is an ``oak_door`` with a solid block under its sill, so ``tools/michel_plots.py``
  can read the course its floor stands at and set the piece down with that block in the ground's
  top course;
* a **house** is a stone plinth, three courses of timber and infill, and a gable roof of planks
  with stairs on the slopes, its ridge running north to south so the front shows a gable;
* a **burrow** is a turf mound behind a stone face with a round-headed door and two round windows,
  the room cut inside it and two courses of earth carried over the ceiling;
* a **workshop** is a house with its front opened as a porch and its trade built into it - a forge
  and a chimney, an oven and a counter;
* **street furniture** is counted in blocks, not in storeys: a post and a lantern, a bench of
  slabs and fence legs, a signpost with a board on a log.

A piece may also carry block entities, and the notice board does: its three ``oak_wall_sign``s
carry the town's notices, because a sign written into a template is worth nothing without the
text a sign's block entity holds, and a board of blank pages is not a notice board. Nothing
else in the town is a block entity yet.

Run it with no arguments to rewrite every piece; ``--only NAME`` writes one and leaves the rest.
It prints what it wrote, with the size, the block count and the course every door stands at, so a
piece that comes out wrong says so before the plan is read again.
"""
import argparse
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import grab_build as gb  # noqa: E402

FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"


def put(cells, x, y, z, name, **props):
    """One block, by its short name, with only the properties that matter to its look."""
    cells[(x, y, z)] = ("minecraft:" + name, tuple(sorted((k, str(v)) for k, v in props.items())))


def fill(cells, x0, y0, z0, x1, y1, z1, name, **props):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                put(cells, x, y, z, name, **props)


def box(cells, x0, y0, z0, x1, y1, z1, name, **props):
    """The four walls of a box, no floor and no lid."""
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                for y in range(y0, y1 + 1):
                    put(cells, x, y, z, name, **props)


def door(cells, x, y, z, facing):
    """One two-course door, hinged on the left, bottom and top halves named."""
    put(cells, x, y, z, "oak_door", facing=facing, half="lower", hinge="left")
    put(cells, x, y + 1, z, "oak_door", facing=facing, half="upper", hinge="left")


def gable_roof(cells, w, d, y0, roof, stair, wall):
    """A stepped gable: each course a slab of planks narrowed by one at each end, the two edge
    cells of the course turned into stairs facing up the slope, and the ends filled as gable
    walls. The ridge runs north to south, so the front of the house shows a triangle.
    """
    top = 0
    for level in range((w + 1) // 2):
        lo, hi = level, w - 1 - level
        y = y0 + level
        top = y
        for x in range(lo, hi + 1):
            for z in range(d):
                put(cells, x, y, z, roof)
        if lo != hi:
            for z in range(d):
                put(cells, lo, y, z, stair, facing="east", half="bottom")
                put(cells, hi, y, z, stair, facing="west", half="bottom")
        for x in range(lo, hi + 1):
            put(cells, x, y, 0, wall)
            put(cells, x, y, d - 1, wall)
    return top


def house(w, d, wall="oak_planks", trim="oak_log", roof="dark_oak_planks",
          stair="dark_oak_stairs", base="cobblestone", floor="oak_planks", height=3,
          furnish=True):
    """A small house: plinth, three courses of wall, a gable roof and a door in the south face."""
    cells = {}
    for x in range(w):
        for z in range(d):
            put(cells, x, 0, z, base)
            if 0 < x < w - 1 and 0 < z < d - 1:
                put(cells, x, 0, z, floor)
    cx = w // 2
    for y in range(1, height + 1):
        for x in range(w):
            for z in range(d):
                if x in (0, w - 1) or z in (0, d - 1):
                    corner = x in (0, w - 1) and z in (0, d - 1)
                    put(cells, x, y, z, trim if corner else wall)
    door(cells, cx, 1, d - 1, "north")
    # windows: two either side of the door, one on each side wall and the back
    for x in (1, w - 2):
        put(cells, x, 2, d - 1, "glass_pane")
        put(cells, x, 2, 0, "glass_pane")
    for z in (d // 2,):
        put(cells, 0, 2, z, "glass_pane")
        put(cells, w - 1, 2, z, "glass_pane")
    top = gable_roof(cells, w, d, height + 1, roof, stair, wall)
    put(cells, cx, height, d // 2, "lantern", hanging="true")
    if furnish:
        # a table against the back wall, and a chest beside it
        put(cells, 2, 1, 2, "oak_fence")
        put(cells, 3, 1, 2, "oak_fence")
        put(cells, 2, 2, 2, "oak_slab", type="bottom")
        put(cells, 3, 2, 2, "oak_slab", type="bottom")
        put(cells, w - 3, 1, 1, "chest", facing="south", type="single")
    return cells, (w, top + 1, d)

def smithy():
    """A smithy: the front opened as a porch, the forge at the back with its chimney through the
    roof, an anvil in the porch and barrels along the wall."""
    w, d = 11, 9
    cells, size = house(w, d, wall="stone_bricks", trim="oak_log", roof="spruce_planks",
                        stair="spruce_stairs", base="cobblestone", floor="stone_bricks",
                        furnish=False)
    cx = w // 2
    for x in (cx - 2, cx + 2):
        for y in (1, 2):
            cells.pop((x, y, d - 1), None)
    for x in (cx - 1, cx + 1):
        for y in (1, 2):
            put(cells, x, y, d - 2, "oak_fence")
    # the forge: two blast furnaces and a lit campfire under a hood of stone bricks
    put(cells, 2, 1, 1, "blast_furnace", facing="south", lit="true")
    put(cells, 3, 1, 1, "blast_furnace", facing="south", lit="true")
    put(cells, 2, 2, 1, "stone_bricks")
    put(cells, 3, 2, 1, "stone_bricks")
    put(cells, 2, 1, 2, "campfire", lit="true", signal_fire="false", waterlogged="false")
    # the chimney, from the forge hood through the roof
    for y in range(3, size[1]):
        put(cells, 2, y, 1, "stone_bricks")
        put(cells, 3, y, 1, "stone_bricks")
    put(cells, 2, size[1] - 1, 1, "bricks")
    put(cells, 3, size[1] - 1, 1, "bricks")
    put(cells, cx, 1, 3, "anvil", facing="north")
    put(cells, cx + 2, 1, 2, "crafting_table")
    put(cells, w - 2, 1, 1, "barrel", facing="up", open="false")
    put(cells, w - 2, 1, 2, "barrel", facing="up", open="false")
    put(cells, 1, 1, d - 2, "barrel", facing="up", open="false")
    put(cells, w - 2, 3, d - 1, "lantern", hanging="false")
    return cells, size


def bakery():
    """A bakery: a brick oven and its chimney at the back, a slab counter across the front and
    sacks of flour along the wall."""
    w, d = 9, 9
    cells, size = house(w, d, wall="white_wool", trim="oak_log", roof="oak_planks",
                        stair="oak_stairs", base="cobblestone", floor="oak_planks",
                        furnish=False)
    put(cells, 2, 1, 1, "bricks")
    put(cells, 3, 1, 1, "bricks")
    put(cells, 4, 1, 1, "bricks")
    put(cells, 3, 1, 2, "campfire", lit="true", signal_fire="false", waterlogged="false")
    put(cells, 2, 2, 1, "bricks")
    put(cells, 3, 2, 1, "bricks")
    put(cells, 4, 2, 1, "bricks")
    for y in range(3, size[1]):
        put(cells, 3, y, 1, "bricks")
    put(cells, 3, size[1] - 1, 1, "bricks")
    for x in (1, 2):
        put(cells, x, 1, d - 2, "oak_slab", type="bottom")
    for x in (w - 3, w - 2):
        put(cells, x, 1, 1, "hay_block")
        put(cells, x, 2, 1, "hay_block")
    put(cells, w - 2, 1, 2, "barrel", facing="up", open="false")
    put(cells, 1, 1, 2, "barrel", facing="up", open="false")
    put(cells, w - 2, 3, d - 1, "lantern", hanging="false")
    return cells, size


def inn():
    """An inn: a wide house with a board over the door, lanterns at the corners and a bench in
    the porch."""
    w, d = 13, 9
    cells, size = house(w, d, wall="white_wool", trim="dark_oak_log", roof="dark_oak_planks",
                        stair="dark_oak_stairs", base="stone_bricks", floor="dark_oak_planks")
    cx = w // 2
    for x in range(cx - 2, cx + 3):
        put(cells, x, 3, d - 1, "dark_oak_planks")
    put(cells, 1, 3, d - 1, "lantern", hanging="false")
    put(cells, w - 2, 3, d - 1, "lantern", hanging="false")
    for x in (2, 3):
        put(cells, x, 1, d - 2, "barrel", facing="up", open="false")
    put(cells, w - 3, 1, d - 2, "oak_fence")
    put(cells, w - 3, 2, d - 2, "oak_slab", type="bottom")
    return cells, size


def burrow(w=13, d=13, face="stone_bricks", trim="oak_log", window="glass_pane",
           ridge=5, seed=0):
    """A hobbit hole: a turf mound behind a stone face, a round-headed door and two round windows.

    The mound is a half-ellipsoid of earth, so its crown falls away on all sides and the hill
    reads as ground rather than as a box. The room is cut inside it and the earth is carried two
    courses over the ceiling; the face is a wall of stone with the door and the windows set in.
    """
    cells = {}
    big, deep = w, d
    cx, cz = big // 2, (deep - 1) // 2
    # the ground course, and the room's own floor
    for x in range(big):
        for z in range(deep):
            put(cells, x, 0, z, "grass_block")
    for x in range(3, big - 3):
        for z in range(3, deep):
            put(cells, x, 0, z, "oak_planks")
    # the mound: earth to a half-ellipsoid, grass on its crown
    for x in range(big):
        for z in range(deep):
            fx = (x - cx) / (big / 2.0)
            fz = (z - cz) / (deep / 2.0)
            drop = max(0.0, 1.0 - fx * fx - fz * fz)
            height = 1 + int(round(ridge * (drop ** 0.55)))
            if x in (0, big - 1) or z == 0:
                height = min(height, 2)
            for y in range(1, height):
                put(cells, x, y, z, "dirt")
            put(cells, x, height, z, "grass_block")
    # the room: four courses of air, three wide from the door to the back wall
    for x in range(3, big - 3):
        for z in range(3, deep):
            for y in range(1, 4):
                cells.pop((x, y, z), None)
    # earth two courses over the ceiling, so nothing shows through the turf
    for x in range(3, big - 3):
        for z in range(3, deep):
            for y in range(4, 6):
                put(cells, x, y, z, "dirt")
            put(cells, x, 6, z, "grass_block")
    # the face: a stone wall with a round-headed door and two round windows
    for x in range(big):
        for y in range(1, 5):
            put(cells, x, y, deep - 1, face)
    door(cells, cx, 1, deep - 1, "north")
    for x in (cx - 3, cx + 3):
        put(cells, x, 2, deep - 1, window)
        put(cells, x, 3, deep - 1, face)
    for x in (cx - 2, cx + 2):
        put(cells, x, 4, deep - 1, face)
    for x in (cx - 1, cx, cx + 1):
        put(cells, x, 4, deep - 1, face)
    put(cells, cx - 2, 3, deep - 1, face)
    put(cells, cx + 2, 3, deep - 1, face)
    # a timber frame round the door and two lanterns on the face
    for x in (cx - 1, cx + 1):
        for y in (1, 2, 3):
            put(cells, x, y, deep - 1, trim)
    put(cells, cx - 1, 3, deep - 1, trim)
    put(cells, cx + 1, 3, deep - 1, trim)
    put(cells, cx, 3, deep - 1, trim)
    put(cells, cx - 4, 3, deep - 1, "lantern", hanging="false")
    put(cells, cx + 4, 3, deep - 1, "lantern", hanging="false")
    # inside: a floor of planks, a table, a chest and a hanging lantern
    put(cells, cx, 3, 6, "lantern", hanging="true")
    put(cells, cx - 2, 1, 4, "oak_fence")
    put(cells, cx - 1, 1, 4, "oak_fence")
    put(cells, cx - 2, 2, 4, "oak_slab", type="bottom")
    put(cells, cx - 1, 2, 4, "oak_slab", type="bottom")
    put(cells, big - 4, 1, 5, "chest", facing="south", type="single")
    put(cells, 4, 1, 8, "bookshelf")
    return cells, (big, 7, deep)


def lamp():
    cells = {}
    put(cells, 0, 0, 0, "stone_bricks")
    put(cells, 0, 1, 0, "oak_fence")
    put(cells, 0, 2, 0, "oak_fence")
    put(cells, 0, 3, 0, "lantern", hanging="false")
    return cells, (1, 4, 1)


def bench():
    cells = {}
    put(cells, 0, 0, 0, "oak_fence")
    put(cells, 2, 0, 0, "oak_fence")
    for x in range(3):
        put(cells, x, 1, 0, "oak_slab", type="bottom")
    put(cells, 0, 2, 0, "oak_fence")
    put(cells, 2, 2, 0, "oak_fence")
    return cells, (3, 3, 1)


def signpost():
    cells = {}
    for y in range(3):
        put(cells, 0, y, 0, "oak_log", axis="y")
    put(cells, 0, 3, 0, "oak_wall_sign", facing="south")
    return cells, (1, 4, 2)


def trough():
    """A stone watering trough: a cobbled basin with a walled rim and water standing in it, wide
    enough for two beasts to drink at once and low enough for a hobbit's pony.

    The rim is a wall, not a slab: a slab's top is half a course and the water would stand over
    it, so the trough reads as a puddle rather than as a basin.
    """
    cells = {}
    fill(cells, 0, 0, 0, 4, 0, 2, "cobblestone")
    for x in range(5):
        for z in range(3):
            if x in (0, 4) or z in (0, 2):
                put(cells, x, 1, z, "cobblestone_wall")
            else:
                put(cells, x, 1, z, "water", level="0")
    return cells, (5, 2, 3)


def woodpile():
    """Firewood on a cobbled shelf: two courses of logs with their cut ends to the street, the top
    course a log short so the stack steps down at one end, and the block it is split on beside it.

    The shelf is the piece's own paving: the plan sets a piece's bottom course into the ground's
    top one, so a woodpile laid on stone stands on stone rather than sinking into the verge.
    """
    cells = {}
    fill(cells, 0, 0, 0, 5, 0, 1, "cobblestone")
    # A column of one wood at a time, the way a woodpile is stacked out of what was cut that day:
    # oak, then spruce, then the stripped lengths, then dark oak.
    stacks = ("oak_log", "spruce_log", "stripped_oak_log", "dark_oak_log", "oak_log",
              "spruce_log")
    for y in (1, 2):
        for x in range(5 if y == 1 else 4):
            for z in range(2):
                put(cells, x, y, z, stacks[(x + y - 1 + (1 if z else 0)) % len(stacks)], axis="z")
    put(cells, 5, 1, 0, "oak_log", axis="y")
    put(cells, 5, 2, 0, "oak_slab", type="bottom")
    return cells, (6, 3, 2)


def notice():
    """A notice board on a stone foot: two oak posts, a spruce board between them with three signs
    pinned to it, and a pent roof of stairs and slab, so the notices keep the rain off.

    The foot is the piece's own paving - a course of stone brick under the posts and the board -
    so the board stands on stone where the plan sets its bottom course into the ground's top one.

    The signs' own lines are in :data:`SIGNS` and are written as the blocks' block entities; the
    cells here are the ones the notices hang in, and each faces the same way the sign does.
    """
    cells = {}
    fill(cells, 0, 0, 0, 4, 0, 1, "stone_bricks")
    for x in (0, 4):
        for y in (1, 2):
            put(cells, x, y, 0, "oak_fence")
    for y in (1, 2):
        for x in range(1, 4):
            put(cells, x, y, 0, "spruce_planks")
    # A wall sign hangs on the block behind it, so each one stands a course in front of the
    # board, which is what the board is for: the notices face the lane, over the board's face.
    for x, y in ((1, 1), (2, 2), (3, 1)):
        put(cells, x, y, 1, "oak_wall_sign", facing="south")
    for x in range(5):
        put(cells, x, 3, 0, "spruce_stairs", facing="south", half="bottom")
        put(cells, x, 3, 1, "spruce_slab", type="bottom")
    return cells, (5, 4, 2)


def oak_tree():
    cells = {}
    for y in range(5):
        put(cells, 3, y, 3, "oak_log", axis="y")
    for y, r in ((3, 2), (4, 3), (5, 2), (6, 1)):
        for x in range(3 - r, 4 + r):
            for z in range(3 - r, 4 + r):
                edge = abs(x - 3) == r and abs(z - 3) == r
                if edge and r > 1:
                    continue
                put(cells, x, y, z, "oak_leaves", distance="7", persistent="false",
                    waterlogged="false")
    return cells, (7, 7, 7)


def pine_tree():
    cells = {}
    for y in range(7):
        put(cells, 3, y, 3, "spruce_log", axis="y")
    for y, r in ((2, 2), (3, 2), (4, 1), (5, 1), (6, 0), (7, 0)):
        for x in range(3 - r, 4 + r):
            for z in range(3 - r, 4 + r):
                if abs(x - 3) == r and abs(z - 3) == r and r > 0:
                    continue
                put(cells, x, y, z, "spruce_leaves", distance="7", persistent="false",
                    waterlogged="false")
    return cells, (7, 8, 7)


#: A sign's four lines, and none at all: the back of every board stays blank.
BLANK = ("", "", "", "")


def sign(lines, waxed=True):
    """One sign's block entity, in the shape this version reads it.

    ``SignBlockEntity.saveAdditional`` stores ``front_text`` and ``back_text`` by ``SignText``'s
    codec - four ``messages``, a ``color`` and ``has_glowing_text`` - and ``is_waxed`` beside
    them. A message is a plain string and is read as literal text: ``ComponentSerialization.CODEC``
    tries ``Codec.STRING`` before the full component, so a notice needs no JSON round it. The
    board is waxed so the town's own notices cannot be written over.
    """
    return {
        "id": "minecraft:sign",
        "front_text": {
            "messages": gb.NbtList(8, lines),
            "color": "black",
            "has_glowing_text": gb.NbtByte(0),
        },
        "back_text": {
            "messages": gb.NbtList(8, BLANK),
            "color": "black",
            "has_glowing_text": gb.NbtByte(0),
        },
        "is_waxed": gb.NbtByte(1 if waxed else 0),
    }


#: The block entities a piece carries, by the cell they stand in and the lines written on it.
SIGNS = {
    "notice": {
        (1, 1, 1): ("TOWN HOLE", "open all hours", "the lane west", "mind the step"),
        (2, 2, 1): ("MARKET DAY", "Thursday dawn", "stalls to let", "ask the Mayor"),
        (3, 1, 1): ("LOST: one goat", "brown, answers", "to Bramble", "reward: thanks"),
    },
}


BUILDS = {
    "house_a": lambda: house(9, 9),
    "house_b": lambda: house(11, 9, wall="white_wool", trim="oak_log",
                             roof="spruce_planks", stair="spruce_stairs"),
    "house_c": lambda: house(9, 9, wall="stone_bricks", trim="oak_log",
                             roof="oak_planks", stair="oak_stairs", base="cobblestone"),
    "smithy": smithy,
    "bakery": bakery,
    "inn": inn,
    "hole_a": lambda: burrow(13, 13),
    "hole_b": lambda: burrow(13, 13, face="sandstone", trim="dark_oak_log"),
    "hole_c": lambda: burrow(15, 13, face="stone_bricks", trim="oak_log", ridge=6),
    "lamp": lamp,
    "bench": bench,
    "signpost": signpost,
    "trough": trough,
    "woodpile": woodpile,
    "notice": notice,
    "oak_tree": oak_tree,
    "pine_tree": pine_tree,
}


def write(name):
    cells, size = BUILDS[name]()
    path = FOLDER / (name + ".nbt")
    signs = SIGNS.get(name)
    nbt = None if signs is None else {pos: sign(lines) for pos, lines in signs.items()}
    gb.write_tile(cells, (0, 0, 0), size, path, False, nbt)
    return path, size, cells


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--only", action="append", default=[], help="a piece to write")
    args = parser.parse_args(argv[1:])
    names = args.only or list(BUILDS)
    for name in names:
        path, size, cells = write(name)
        print("%-10s %2d x %2d x %2d, %d blocks" % (name, size[0], size[1], size[2], len(cells)))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
