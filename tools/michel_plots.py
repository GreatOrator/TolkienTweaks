"""The plot table for Michel Delving: nineteen pieces on the redrawn site.

The plan drew the Town Hole at 28 by 29; the piece is 55 by 60, so the site is redrawn round it
rather than the build cut down. This is the first artifact of the assembly: every piece gets a
corner, a rotation and the course its own floor stands at, on a site whose lanes are 3 to 5 wide
and whose paving is the market square's own floor.

Coordinates are blocks from the pin (``Pins.SOURCE`` micheldelving, -40, 104, -2740), x east and
z south. A rect is ``(x, z, width, depth)`` and covers x..x+width-1, z..z+depth-1.

Rotation is quarter turns clockwise seen from above, and a corner is always the low corner of the
placed box. A template cell (x, z) lands at:

    0    (x, z)
    90   (sz - 1 - z, x)        the footprint becomes sz by sx
    180  (sx - 1 - x, sz - 1 - z)
    270  (z, sx - 1 - x)        the footprint becomes sz by sx

which is vanilla's Rotation order, so a facing turns north -> east -> south -> west.

The **floor course** a piece is given is the course its doors stand at - the level a hobbit walks
in at - so the block the piece stands on is one course under it. **y is that block**: a piece is
set down so the block under its doors lands in the ground's own top course, which puts its floor's
surface level with the lane's paving and its doors at the height a hobbit steps through them. A
piece with no door to read from (the market and the well, which are their own paving, and the road
and hedge tiles) stands on its own bottom course.

Two of the workshops are cut out of a bank and carry that bank under the course their doors stand
at - the byre's terraced garden and the trading hall's front stair. Both are laid whole: their own
lowest course is the block they stand on, so the byre's garden rises from the lane to its door and
the hall's stair climbs to its doors, instead of the town burying the five and twelve courses of
bank the pieces carry.

The **ring** is the bound's eight runs of 16-long tiles, each tile set back from the bound's line
by its own bay - 0 on the line, 5, 10 and 15 cut back into the town - so the hedge is an irregular
stepped outline inside the site rather than its rectangle. The four corners and the four gates stay
on the line, and every change of bay is turned by a five-block pier, so the ring closes and the
town is inside it.

Run it with no arguments to print the table and check it; ``--write`` also rewrites
``docs/michel-delving-plots.md``, ``--write-plan`` writes the plan the `MichelDelving` assembly
lays, and ``--map`` prints a coarse plan. Sizes, doors and door facings are read from the templates
themselves, so a reconverted piece cannot leave the table lying about its footprint, and a door
that no longer opens where the table says fails the check.
"""
import os
import argparse
import json
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import doors as D  # noqa: E402

FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"
DOC = HERE / "docs/michel-delving-plots.md"
SURVEY = HERE / "tools/michel_grounds.json"
PLAN = FOLDER / "micheldelving.plots"

PIN = (-40, -2740)                  # Pins.SOURCE micheldelving; its own column stands at 103
GROUND = 103                        # the pin's column, and the fallback before the site is surveyed
PIN_Y = GROUND + 1                  # the pin itself stands on its column, one over it

# The bound: 384 by 320. Each side reads corner(5) + 11 tiles(176) + pier(5) + gate(12) +
# pier(5) + 11 tiles(176) + corner(5), and 9 tiles either side of the gate on the west and
# east. The ring's tiles are set back from that line by their own bays: the bound is the site,
# not the hedge's shape. See HEDGE_RUNS.
BOUND = (-192, -160, 384, 320)

LANES = [
    # name, rect, road tile
    ("the High, west", (-186, -2, 162, 5), "road_5"),
    ("the High, east", (24, -2, 161, 5), "road_5"),
    ("the Cross, north", (-2, -155, 5, 137), "road_5"),
    ("the Cross, south", (-2, 18, 5, 135), "road_5"),
    ("the north lane", (-26, -61, 147, 4), "road_4"),
    ("the south lane", (-26, 57, 158, 4), "road_4"),
    ("the town hall close", (-28, -58, 3, 40), "road_3"),
    ("the burrow lane", (-145, -2, 4, 73), "road_4"),
    # The lane through the south-east, so the burrows south of the market have a way in. It
    # starts on the Cross and runs east between the south row and the hedge.
    ("the low lane", (-2, 100, 122, 4), "road_4"),
    # The works lane: a service lane behind the north lane's row, cut off the Cross across the
    # north-east green, so the workshops have a street of their own and the byre and the weaver
    # keep their doors on the north lane.
    ("the works lane", (3, -107, 88, 4), "road_4"),
]

YARDS = [
    ("the market square", (-24, -18, 48, 36)),
    ("the well yard", (24, -24, 17, 22)),
    # Three of the workshops are older buildings whose doors open more than one way - the dairy
    # on all four, the tearoom on all four, the bakehouse on its two long sides - so each stands in
    # a close of its own, four blocks of yard round it, and the yard is what its doors open onto.
    ("the dairy close", (-124, -144, 44, 38)),
    ("the bakehouse close", (64, -122, 26, 15)),
    ("the tearoom close", (-64, 66, 32, 27)),
]

# The house plots. ``floor`` is the template course the piece's doors stand at, so the block the
# piece stands on is one under it: the assembly sets that block into the ground's own top course,
# burying everything under it. It is checked against the doors the file actually carries.
HOUSES = [
    dict(piece="market", corner=(-24, -18), rot=0, floor=0, front=None, on_paving=True,
         why="the square is the crossroads, and the pin stands in it"),
    dict(piece="well", corner=(27, -20), rot=0, floor=0, front=None, on_paving=True, lift=-1,
         why="the well yard, a widening east of the square"),
    dict(piece="auction_house", corner=(-68, 3), rot=0, floor=0, front="north",
         why="on the High west of the square, its portico to the lane; it carries no door block, "
             "and it stands 17 east of where it did, off the Town Hole's east foot so the hill "
             "has room to fall away"),
    dict(piece="town_hall", corner=(-67, -57), rot=0, floor=1, front="east",
         why="its courtyard is the east third of the box, so the close is its front"),
    dict(piece="mathom_house", corner=(8, -57), rot=0, floor=1, front="north",
         why="two doors on the north face; the north lane is its forecourt"),
    dict(piece="trading_hall", corner=(60, -57), rot=0, floor=6, front="north", sit="bottom", lift=-1,
         why="a counting house on the north lane, standing whole: the six-course stair of its "
             "front court climbs from the lane to its doors"),
    dict(piece="blockhouse", corner=(96, -117), rot=0, floor=0, front="south",
         why="the far east, its long diagonal face to the south-west"),
    dict(piece="cottage", corner=(8, 39), rot=0, floor=0, front="south",
         why="the west end of the south row, door to the south lane"),
    dict(piece="smial", corner=(40, 41), rot=0, floor=1, front="south",
         why="sunk in a bank on the south row, door to the south lane"),
    dict(piece="burrow", corner=(88, 25), rot=0, floor=6, front="south",
         why="the walled burrow, 26 by 32: its garden gate on the south lane, the mill across it"),
    dict(piece="granary", corner=(64, 42), rot=0, floor=3, front="south",
         why="raised on its piers, deck at course 3, at the south row's back"),
    dict(piece="mill", corner=(96, 61), rot=0, floor=5, front="north", lift=4,
         why="south-east with its own pond, mill door on the south lane"),
    dict(piece="town_hole", corner=(-141, 10), rot=0, floor=9, front="west",
         why="west face on the burrow lane; its 55 by 60 hill fills the south-west"),
]

# The workshops the town was given as stand-ins: eight buildings from outside the palette's own
# shopkit, placed where a town of this size would need them. They are not drawn to the rows' nine
# or eleven: the byre is 50 by 41 and the dairy 36 by 30, so the big ones take the greens and the
# byre and the weaver alone keep the north lane's row. A ``floor`` is the lowest course its doors
# stand at, because that is the one a hobbit walks in at.
WORKSHOPS = [
    dict(piece="byre", corner=(4, -102), rot=0, floor=13, front="south", sit="bottom", lift=-1,
         why="the byre, 50 by 41, standing whole: its terraced garden rises from the north lane to "
             "its door, and the works lane runs at its back; the owner's look found it a course "
             "high over the lane, so the box sinks one"),
    dict(piece="weaver", corner=(58, -86), rot=180, floor=1, front="south",
         why="the weaver's shop, turned so its door faces the north lane"),
    dict(piece="cooper", corner=(4, -127), rot=90, floor=10, front="south",
         why="the cooper's, turned so its three doors open on the works lane"),
    dict(piece="forge", corner=(24, -124), rot=180, floor=7, front="south",
         why="the forge, turned so its door opens on the works lane"),
    dict(piece="chandler", corner=(44, -126), rot=180, floor=0, front=None, lift=-2,
         why="the chandler's, the one of the eight with no door block to read: turned about and "
             "set down one, and one more by the owner's look, which found it still a course proud"),
    dict(piece="bakehouse", corner=(68, -122), rot=0, floor=1, front=None, on_paving=True,
         why="the bakehouse, its two long sides on its own close"),
    dict(piece="dairy", corner=(-120, -140), rot=0, floor=2, front=None, on_paving=True,
         why="the dairy, 36 by 30, in the dairy close on the north-west green"),
    dict(piece="tearoom", corner=(-60, 70), rot=0, floor=1, front=None, on_paving=True,
         why="the tearoom, in its close south of the Low, west of the burrows"),
]

HOUSES.extend(WORKSHOPS)

GATES = [
    dict(corner=(-6, -160), rot=0, front="south", why="the north gate, on the Cross"),
    dict(corner=(-6, 153), rot=180, front="north", why="the south gate, on the Cross"),
    dict(corner=(-192, -6), rot=270, front="east", why="the west gate, on the High"),
    dict(corner=(185, -6), rot=90, front="west", why="the east gate, on the High"),
]

# A 16-long hedge tile, three crowns in a cycle so no ragged top repeats twice running.
HEDGE_CYCLE = ["hedge_wall", "hedge_wall_2", "hedge_wall_3"]

# The ring, off its rectangle: eight runs of 16-long tiles, and each tile set back from the
# bound's line by its own **bay**. A bay of 0 is the line the rectangle stood on; 5, 10 and 15
# are cut back into the town, so the hedge runs in and out of the site in bays of two to five
# tiles instead of round it in one line. Every run starts and ends on the line - the corner
# block and the gate pier are both 5 by 5 there - so the four corners close square and the
# gates keep their flanks and their approach up the lanes; what moves is the hedge between.
#
# A tile set back by a different bay does not meet its neighbour along a face: the two bands
# are offset by the difference, so the seam is filled with |difference| / 5 piers of five,
# stacked from the outer of the two bands inward. The wall turns a right angle instead of
# ending in the air, and one step of five blocks is one pier.
HEDGE_RUNS = [
    # axis, turn, the first tile's corner, and each tile's bay in the order the run is laid:
    # the first run on a side starts at its corner, the one after a gate at the gate
    ("x", 0, (-187, -160), [0, 5, 10, 10, 15, 15, 10, 5, 0, 0, 0]),
    ("x", 0, (11, -160), [0, 0, 0, 5, 10, 10, 5, 5, 10, 5, 0]),
    ("x", 0, (-187, 155), [0, 5, 5, 10, 15, 10, 5, 5, 5, 0, 0]),
    ("x", 0, (11, 155), [0, 0, 5, 10, 5, 5, 10, 10, 5, 0, 0]),
    ("z", 90, (-192, -155), [0, 5, 10, 15, 10, 5, 5, 0, 0]),
    ("z", 90, (-192, 11), [0, 0, 5, 10, 10, 5, 5, 0, 0]),
    ("z", 90, (187, -155), [0, 5, 10, 10, 15, 10, 5, 0, 0]),
    ("z", 90, (187, 11), [0, 5, 5, 10, 10, 5, 5, 0, 0]),
]

# The 5 by 5 filler: a pier either side of every gate, laid so each gate keeps its flanks.
GATE_PIERS = [(-11, -160), (6, -160), (-11, 155), (6, 155),
              (-192, -11), (-192, 6), (187, -11), (187, 6)]

# The four corners of the bound, which every run of the ring starts and ends against.
CORNERS = [(-192, -160), (187, -160), (-192, 155), (187, 155)]

ROADS = [
    # tile, lane, axis, rotation, and the end the blocks that do not divide by ten fall at
    ("road_5", "the High, west", "x", 0, "low"),
    ("road_5", "the High, east", "x", 0, "high"),
    ("road_5", "the Cross, north", "z", 90, "low"),
    ("road_5", "the Cross, south", "z", 90, "high"),
    ("road_4", "the north lane", "x", 0, "low"),
    ("road_4", "the south lane", "x", 0, "low"),
    ("road_3", "the town hall close", "z", 90, "low"),
    ("road_4", "the burrow lane", "z", 90, "low"),
    ("road_4", "the low lane", "x", 0, "low"),
    ("road_4", "the works lane", "x", 0, "low"),
]

PIECES = ["auction_house", "blockhouse", "cottage", "granary", "hedge_gate", "hedge_wall",
          "hedge_wall_2", "hedge_wall_3", "hedge_wall_5", "market", "mathom_house", "mill",
          "road_3", "road_4", "road_5", "smial", "town_hall", "town_hole", "trading_hall",
          "well",
          # the town's own additions: workshops, houses, burrows and street furniture
          "house_a", "house_b", "house_c", "smithy", "bakery", "inn",
          "hole_a", "hole_b", "hole_c", "burrow", "lamp", "bench", "signpost",
          "oak_tree", "pine_tree",
          # the eight workshops, given to the town as stand-ins for the ones it would have built
          "byre", "dairy", "weaver", "tearoom", "cooper", "chandler", "bakehouse", "forge",
          # built and waiting for a place in the plan: the street pieces the town was still short
          "trough", "woodpile", "notice",
          # cropped out of rebirthmedievalpack.nbt by tools/michel_pack.py
          "planter_rose", "planter_peony", "planter_tulip", "planter_daisy", "planter_barrel",
          "lamp_post", "stall", "stall_flowers", "stall_candles", "stall_brews",
          "crop_carrot", "crop_beetroot", "crop_wheat"]

DIRS = {"north": (0, -1), "east": (1, 0), "south": (0, 1), "west": (-1, 0)}
LANE = dict((name, rect) for name, rect, _ in LANES)
LANE_TILE = dict((name, tile) for name, _, tile in LANES)
SIZES = {}
CELLS = {}


def template(name):
    """A template's size and cells, read once from the shipped file."""
    if name not in SIZES:
        size, cells = D.load(FOLDER / (name + ".nbt"))
        SIZES[name] = size
        CELLS[name] = cells
    return SIZES[name], CELLS[name]


def load_survey():
    """What `michel_survey.py` read under each plot, or None before the site has been surveyed."""
    if not SURVEY.exists():
        return None
    return json.loads(SURVEY.read_text(encoding="utf-8"))


def survey_ground(survey, row):
    """The ground the survey read under one instance, or None when it has none."""
    if survey is None:
        return None
    piece = row.get("piece") or row["template"]
    entry = survey["pieces"].get("%s@%d,%d" % (piece, row["corner"][0], row["corner"][1]))
    return entry["ground"] if entry else None


def rect(corner, size, rot):
    x, z = corner
    sx, sz = size[0], size[2]
    if rot in (90, 270):
        sx, sz = sz, sx
    return (x, z, sx, sz)


def inside(rect_, x, z):
    return rect_[0] <= x < rect_[0] + rect_[2] and rect_[1] <= z < rect_[1] + rect_[3]


def overlap(a, b):
    return (a[0] < b[0] + b[2] and b[0] < a[0] + a[2]
            and a[1] < b[1] + b[3] and b[1] < a[1] + a[3])


def cells_of(rect_):
    for x in range(rect_[0], rect_[0] + rect_[2]):
        for z in range(rect_[1], rect_[1] + rect_[3]):
            yield x, z


def rotate_point(rot, size, x, z):
    sx, sz = size[0], size[2]
    if rot == 0:
        return x, z
    if rot == 90:
        return sz - 1 - z, x
    if rot == 180:
        return sx - 1 - x, sz - 1 - z
    if rot == 270:
        return z, sx - 1 - x
    raise SystemExit("rotation %s is not a quarter turn" % rot)


def unrotate(rot, size, rx, rz):
    sx, sz = size[0], size[2]
    if rot == 0:
        return rx, rz
    if rot == 90:
        return rz, sz - 1 - rx
    if rot == 180:
        return sx - 1 - rx, sz - 1 - rz
    if rot == 270:
        return sx - 1 - rz, rx
    raise SystemExit("rotation %s is not a quarter turn" % rot)


def rotate_dir(rot, facing):
    dx, dz = DIRS[facing]
    for _ in range(rot // 90):
        dx, dz = -dz, dx
    for name, step in DIRS.items():
        if step == (dx, dz):
            return name
    raise SystemExit("no facing for %s, %s" % (dx, dz))


def paving():
    """Every paved cell of the site, by the lane or yard that paves it."""
    out = {}
    for name, rect_ in [(n, r) for n, r, _ in LANES] + YARDS:
        for pos in cells_of(rect_):
            out.setdefault(pos, name)
    return out


def hedge_rows():
    """Every tile, pier and corner block of the ring, in the order the plan lays them.

    A run is 16-long tiles along one side of the bound, each set back from the line by its bay,
    so the hedge wanders in and out of the site. Two tiles at different bays meet only at a
    corner, so the seam between them is filled with |difference| / 5 piers of five, stacked
    from the outer of the two bands inward: the hedge turns rather than ending in the air. The
    gate piers and the four corner blocks are the sixteen pieces every run butts against, so
    they are laid first and last and the runs keep their bays off them.
    """
    out = []
    for corner in GATE_PIERS:
        size, _ = template("hedge_wall_5")
        out.append(dict(piece="hedge_wall_5", template="hedge_wall_5", kind="hedge",
                        corner=corner, rot=0, floor=0, box=rect(corner, size, 0),
                        run=None, bay=0, why="a gate's pier"))
    phase = 0
    for run, (axis, rot, corner, bays) in enumerate(HEDGE_RUNS):
        if bays[0] or bays[-1]:
            raise SystemExit("the hedge run at %d, %d is %d and %d off the bound's line, and a "
                             "run has to start and end on it: its corner block and its gate "
                             "pier are there, and a bay at either end leaves the ring open"
                             % (corner[0], corner[1], bays[0], bays[-1]))
        base = corner[1] if axis == "x" else corner[0]
        inward = 1 if base == (BOUND[1] if axis == "x" else BOUND[0]) else -1
        for i, bay in enumerate(bays):
            tpl = HEDGE_CYCLE[(phase + i) % len(HEDGE_CYCLE)]
            size, _ = template(tpl)
            at = (corner[0] + i * 16, base + inward * bay) if axis == "x" \
                else (base + inward * bay, corner[1] + i * 16)
            out.append(dict(piece=tpl, template=tpl, kind="hedge", corner=at, rot=rot,
                            floor=0, box=rect(at, size, rot), run=run, bay=bay,
                            why="the bound" if not bay else "the bound, %d in" % bay))
            # The step from the tile before (or from the pier or corner the run starts
            # against, which is on the line): the piers cover, in the five columns this tile
            # stands on, everything between the two bands that this tile's own band does not -
            # stepping into the town from the previous band when the bay grows, and back out
            # from this one's inner edge when it shrinks.
            before = bays[i - 1] if i else 0
            if bay != before:
                out.extend(step(at, axis, base, inward,
                                before if bay > before else bay + 5,
                                abs(bay - before) // 5))
        phase += len(bays)
    for corner in CORNERS:
        size, _ = template("hedge_wall_5")
        out.append(dict(piece="hedge_wall_5", template="hedge_wall_5", kind="hedge",
                        corner=corner, rot=0, floor=0, box=rect(corner, size, 0),
                        run=None, bay=0, why="a corner of the bound"))
    return out


# --- the hill the Town Hole's earthwork builds ------------------------------------------------
# The mayor's hole is a 55 by 60 prism of earth, so its three outer sides stand in a wall however
# the rim is cut. The pass now builds a slope outside the box on the north, east and south - the
# west is the burrow lane's own cut - falling from the hill's crown to the ground within the reach
# of each side, and rounding at the corners. These are the same three numbers the Java pass uses,
# and this is the reservation that keeps a house, a lamp or a tree off the slope.
HILL_REACH = dict(north=7, east=17, south=30)


def town_hole():
    return [r for r in HOUSES if r["piece"] == "town_hole"][0]


def hill_skirt_cells():
    """The columns the hill's slope will stand on: outside the hole's box on three sides, within
    each side's reach and inside the circle that rounds the corners."""
    hole = town_hole()
    size, _ = template("town_hole")
    x0, z0, wide, deep = rect(hole["corner"], size, hole["rot"])
    out = set()
    for x in range(x0, x0 + wide + HILL_REACH["east"]):
        for z in range(z0 - HILL_REACH["north"], z0 + deep + HILL_REACH["south"]):
            if x < x0 + wide and z0 <= z < z0 + deep:
                continue
            dx = max(0, x - (x0 + wide - 1))
            reach = None
            if z < z0:
                dz, reach = z0 - z, HILL_REACH["north"]
            elif z >= z0 + deep:
                dz, reach = z - (z0 + deep - 1), HILL_REACH["south"]
            else:
                dz = 0
            if x >= x0 + wide:
                reach = HILL_REACH["east"] if reach is None else min(reach, HILL_REACH["east"])
            if reach is None:
                continue
            if (dx * dx + dz * dz) ** 0.5 < reach:
                out.add((x, z))
    return out


def step(at, axis, base, inward, from_bay, count):
    """The piers that turn one bay into the next, in the five columns a tile starts on."""
    size, _ = template("hedge_wall_5")
    out = []
    for k in range(count):
        bay = from_bay + 5 * k
        corner = (at[0], base + inward * bay) if axis == "x" else (base + inward * bay, at[1])
        out.append(dict(piece="hedge_wall_5", template="hedge_wall_5", kind="hedge",
                        corner=corner, rot=0, floor=0, box=rect(corner, size, 0),
                        run=None, bay=bay, why="a bay's step"))
    return out


def flood(blocked):
    """The country's own cells: a flood from the bound's edge round everything the ring stands
    on. A cell in the answer is outside the town, so a plot standing on one is outside the
    hedge, and the town's own middle in the answer is a ring that does not close.
    """
    x0, z0, wide, deep = BOUND
    seen = set()
    queue = []
    for cell in ([(x, z0) for x in range(x0, x0 + wide)]
                 + [(x, z0 + deep - 1) for x in range(x0, x0 + wide)]
                 + [(x0, z) for z in range(z0, z0 + deep)]
                 + [(x0 + wide - 1, z) for z in range(z0, z0 + deep)]):
        if cell in blocked or cell in seen:
            continue
        seen.add(cell)
        queue.append(cell)
    while queue:
        x, z = queue.pop()
        for cell in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
            if not (x0 <= cell[0] < x0 + wide and z0 <= cell[1] < z0 + deep):
                continue
            if cell in blocked or cell in seen:
                continue
            seen.add(cell)
            queue.append(cell)
    return seen


def solid_rows():
    """Every solid instance: houses, gates, hedge tiles and piers, the street furniture and the
    trees, with its box."""
    out = []
    for row in HOUSES:
        size, _ = template(row["piece"])
        out.append(dict(row, template=row["piece"], kind="house",
                        box=rect(row["corner"], size, row["rot"])))
    for row in GATES:
        size, _ = template("hedge_gate")
        out.append(dict(row, piece="hedge_gate", template="hedge_gate", kind="gate", floor=0,
                        box=rect(row["corner"], size, row["rot"])))
    out.extend(hedge_rows())
    for row in DRESSED:
        size, _ = template(row["piece"])
        out.append(dict(row, template=row["piece"], box=rect(row["corner"], size, row["rot"])))
    return out


def road_rows():
    """The road tiles that fill each lane, laid from the square's end so the odd blocks fall
    at the gate, where the gate's own ground covers them."""
    out = []
    for tpl, lane_name, axis, rot, odd_end in ROADS:
        lane = LANE[lane_name]
        size, _ = template(tpl)
        length = lane[2] if axis == "x" else lane[3]
        count, rest = divmod(length, 10)
        # Laid from the end away from the gate, so the odd blocks land at the gate.
        fill = count * 10
        if axis == "x":
            low, high = lane[0], lane[0] + lane[2]
            start = low + rest if odd_end == "low" else high - fill
            odd = (low, lane[1], rest, lane[3]) if odd_end == "low" \
                else (high - rest, lane[1], rest, lane[3])
            corners = [(start + i * 10, lane[1]) for i in range(count)]
        else:
            low, high = lane[1], lane[1] + lane[3]
            start = low + rest if odd_end == "low" else high - fill
            odd = (lane[0], low, lane[2], rest) if odd_end == "low" \
                else (lane[0], high - rest, lane[2], rest)
            corners = [(lane[0], start + i * 10) for i in range(count)]
        tiles = [dict(template=tpl, lane=lane_name, corner=corner, rot=rot,
                      box=rect(corner, size, rot)) for corner in corners]
        if rest:
            tiles[0]["odd"] = odd
        out.extend(tiles)
    return out


# --- the town's other buildings ---------------------------------------------------------------
# The site is 384 by 320 and the twenty pieces of the survey stand in its middle, so the town's
# edge was parkland. This is what turns a green with a hall in it into a town: a row of houses and
# workshops along the east High, a street of hobbit holes south of the market, a lane through the
# south-east so those burrows have a way in, and the things that stand in a street.
ROT = {"south": 0, "north": 180, "east": 270, "west": 90}
NEW_HOUSES = ("house_a", "house_b", "house_c", "smithy", "bakery", "inn",
              "hole_a", "hole_b", "hole_c", "burrow",
              "byre", "dairy", "weaver", "tearoom", "cooper", "chandler", "bakehouse",
              "forge")


def _ring():
    """Every cell the hedge and the gates stand on, which is where nothing else may be placed."""
    out = set()
    for row in hedge_rows():
        size, _ = template(row["piece"])
        out.update(cells_of(rect(row["corner"], size, row["rot"])))
    for gate in GATES:
        size, _ = template("hedge_gate")
        out.update(cells_of(rect(gate["corner"], size, gate["rot"])))
    return out


def neighbourhood():
    """The new houses, workshops and burrows, each row placed along a lane's own paving edge.

    A row starts at a given point and walks along its lane until the next piece fits clear of
    everything already standing - the surveyed houses, the lanes and yards, the hedge and the
    ground the hill's slope will take. A piece's front row is the lane itself, which is what
    keeps every door on paving.
    """
    paved = [r for _, r, _ in LANES] + [r for _, r in YARDS]
    blocked = _ring() | hill_skirt_cells()
    taken = [rect(r["corner"], template(r["piece"])[0], r["rot"]) for r in HOUSES]
    taken += [rect(r["corner"], template("hedge_gate")[0], r["rot"]) for r in GATES]
    out = []

    def fits(box):
        if any(overlap(box, other) for other in taken):
            return False
        if any(overlap(box, lane) for lane in paved):
            return False
        return not any(cell in blocked for cell in cells_of(box))

    def run(pieces, start, fixed, front, gap=3):
        at = start
        for name in pieces:
            size, _ = template(name)
            if front in ("south", "north"):
                width, depth = size[0], size[2]
            else:
                width, depth = size[2], size[0]
            for _ in range(400):
                if front == "south":
                    corner = (at, fixed - depth)
                elif front == "north":
                    corner = (at, fixed + 1)
                elif front == "east":
                    corner = (fixed - width, at)
                else:
                    corner = (fixed + 1, at)
                box = rect(corner, size, ROT[front])
                if fits(box):
                    out.append(dict(piece=name, corner=corner, rot=ROT[front], floor=1,
                                    front=front,
                                    why="a %s fronting %s" %
                                        (name.rstrip("_abc").replace("_", " "),
                                         "the lane")))
                    taken.append(box)
                    at += (width if front in ("south", "north") else depth) + gap
                    break
                at += 1
            else:
                raise SystemExit("no room in the row for %s from %d" % (name, start))

    # The Men's quarter: the east High, both sides, workshops nearest the market.
    run(["smithy", "bakery", "house_a", "house_b", "house_c", "house_a", "house_b",
         "house_c"], 40, -2, "south")
    run(["inn", "house_a", "house_b", "house_c", "house_a", "house_b", "house_c",
         "house_a"], 30, 2, "north")
    # Hobbit holes: the Cross's north and south verges, and the low lane's two sides.
    run(["hole_a", "hole_b", "hole_c", "hole_a", "hole_b"], -134, -2, "east")
    run(["hole_a", "hole_b", "hole_c", "hole_a", "hole_b", "hole_c"], 26, -2, "east")
    run(["hole_a", "hole_b", "hole_c", "hole_a"], 8, 100, "south")
    run(["hole_b", "hole_c", "hole_a", "hole_b", "hole_c"], 10, 103, "north")
    return out


HOUSES.extend(neighbourhood())

# --- the street pieces the town buys in ---------------------------------------------------------
# Cropped out of ``Templates/rebirthmedievalpack.nbt`` by ``tools/michel_pack.py`` and re-cut in the
# town's own timber. They are furniture, not houses: no door, no floor course, and nothing to pave
# under them - so each one is placed where it reads best and the table's own checks say whether it
# stands on a lane, on the hill's slope or in another plot.
STREET = [
    # the stalls, in the greens the market square opens onto, facing it
    dict(piece="stall", corner=(3, -27), rot=180, floor=0, kind="furniture",
         why="a stall on the north side of the market square"),
    dict(piece="stall", corner=(-23, -27), rot=180, floor=0, kind="furniture",
         why="a stall on the north side of the market square"),
    dict(piece="stall", corner=(3, 19), rot=0, floor=0, kind="furniture",
         why="a stall on the south side of the market square"),
    dict(piece="stall", corner=(-23, 18), rot=0, floor=0, kind="furniture",
         why="a stall on the south side of the market square"),
    # the three bigger stalls the pack also gave, each opening the way its awning falls: the
    # flower stall and the candle stall on the north green either side of the Cross, facing the
    # square, and the brewer's on the south-east green with its diagonal counter to the corner
    dict(piece="stall_flowers", corner=(13, -27), rot=90, floor=0, kind="furniture",
         why="a flower stall on the north green, its awning to the market square"),
    dict(piece="stall_candles", corner=(-13, -27), rot=90, floor=0, kind="furniture",
         why="a candle stall beside the market's north row, its awning to the square"),
    dict(piece="stall_brews", corner=(26, 18), rot=180, floor=0, kind="furniture",
         why="the brewer's stall on the south-east green, its corner to the square"),
    dict(piece="planter_barrel", corner=(18, 19), rot=0, floor=0, kind="furniture",
         why="a planter at the square's south-east corner"),
    # the planters, on the verges the lanes open onto
    dict(piece="planter_rose", corner=(-104, -6), rot=0, floor=0, kind="furniture",
         why="a flower box on the north verge of the High west"),
    dict(piece="planter_peony", corner=(-92, -6), rot=0, floor=0, kind="furniture",
         why="a flower box on the north verge of the High west"),
    dict(piece="planter_tulip", corner=(12, 61), rot=0, floor=0, kind="furniture",
         why="a bed on the south verge of the south lane"),
    dict(piece="planter_daisy", corner=(30, 61), rot=0, floor=0, kind="furniture",
         why="a bed on the south verge of the south lane"),
    # the lamp posts, at the junctions and the ends of the town's lanes
    dict(piece="lamp_post", corner=(3, -30), rot=0, floor=0, kind="furniture",
         why="the Cross's east verge, head of the market's north row"),
    dict(piece="lamp_post", corner=(-5, -30), rot=0, floor=0, kind="furniture",
         why="the Cross's west verge, head of the market's north row"),
    dict(piece="lamp_post", corner=(-5, 18), rot=0, floor=0, kind="furniture",
         why="the square's south-west corner"),
    dict(piece="lamp_post", corner=(91, -111), rot=0, floor=0, kind="furniture",
         why="the works lane's east end, on the blockhouse's green"),
    # the crop beds, on the field the granary looks over
    dict(piece="crop_carrot", corner=(79, 44), rot=0, floor=0, kind="furniture",
         why="carrots in the field east of the granary"),
    dict(piece="crop_beetroot", corner=(79, 49), rot=0, floor=0, kind="furniture",
         why="beetroot in the field east of the granary"),
    dict(piece="crop_wheat", corner=(44, 62), rot=0, floor=0, kind="furniture",
         why="wheat south of the granary, on the south lane's field"),
    # the three the town built itself, each on its own paving: the trough's basin on its cobbled
    # base, the woodpile on a cobbled shelf, the notice board on a course of stone brick
    dict(piece="trough", corner=(55, -66), rot=90, floor=0, kind="furniture",
         why="the trough at the byre's east end, on the north lane's verge"),
    dict(piece="woodpile", corner=(22, -120), rot=90, floor=0, kind="furniture",
         why="the woodpile against the forge's west wall"),
    dict(piece="notice", corner=(13, 18), rot=180, floor=0, kind="furniture",
         why="the notice board at the market square's south-east corner, its face to the square"),
]


def dressed_rows():
    """Lamps at the kerbs, benches and signposts at the junctions, and the trees in the green.

    Furniture stands on the lane's own edge row, one block in from the grass, so a lamp never
    blocks a lane and never stands inside a house. A tree is placed only where its whole box is
    inside the ring, off every lane and building, and at least two blocks clear of a house, so no
    crown hangs in a doorway; the scatter is the same every run.
    """
    pave = paving()
    paved = [r for _, r, _ in LANES] + [r for _, r in YARDS]
    blocked = _ring() | hill_skirt_cells()
    taken = [rect(r["corner"], template(r["piece"])[0], r["rot"]) for r in HOUSES]
    taken += [rect(r["corner"], template("hedge_gate")[0], r["rot"]) for r in GATES]
    taken += [rect(r["corner"], template(r["piece"])[0], r["rot"]) for r in STREET]
    out = []

    def free(corner, size, pad=0):
        box = rect(corner, size, 0)
        grown = (box[0] - pad, box[1] - pad, box[2] + 2 * pad, box[3] + 2 * pad)
        if any(overlap(grown, other) for other in taken):
            return False
        if any(overlap(box, lane) for lane in paved):
            return False
        return not any(cell in blocked for cell in cells_of(box))

    # lamps: the grass verge just outside each lane, one side at a time, one every eighteen
    # blocks or the first free verge cell a gap between two houses offers.
    for name, lane, _tile in LANES:
        along_x = lane[2] >= lane[3]
        length = lane[2] if along_x else lane[3]
        kerbs = (lane[1] - 1, lane[1] + lane[3]) if along_x             else (lane[0] - 1, lane[0] + lane[2])
        for i, at in enumerate(range(6, max(7, length - 6), 18)):
            placed = False
            for side in (i % 2, 1 - i % 2):
                for off in range(0, 7):
                    if placed:
                        break
                    spot = at + off
                    corner = ((lane[0] + spot, kerbs[side]) if along_x
                              else (kerbs[side], lane[1] + spot))
                    if not free(corner, (1, 4, 1)):
                        continue
                    out.append(dict(piece="lamp", corner=corner, rot=0, floor=0,
                                    kind="furniture", why="a lamp on %s" % name))
                    taken.append(rect(corner, (1, 4, 1), 0))
                    placed = True

    # benches and signposts where the lanes meet the market and the yard
    for piece, corner in (("bench", (3, -126)), ("bench", (3, -90)),
                          ("bench", (3, 24)), ("bench", (3, 48)),
                          ("signpost", (3, -150)), ("signpost", (3, -36)),
                          ("signpost", (3, 18)), ("signpost", (3, 66))):
        size, _ = template(piece)
        if not free(corner, size):
            if os.environ.get("MP_DEBUG"):
                box = rect(corner, size, 0)
                hit = [t for t in taken if overlap(box, t)]
                lane = [l for l in paved if overlap(box, l)]
                bad = [c for c in cells_of(box) if c in blocked]
                print("skip %s %s: taken %s paved %s blocked %s"
                      % (piece, corner, hit[:2], lane[:2], bad[:3]))
            continue
        out.append(dict(piece=piece, corner=corner, rot=0, floor=0, kind="furniture",
                        why="street furniture"))
        taken.append(rect(corner, size, 0))

    # trees: a fixed lattice, thinned by its own arithmetic, accepted only with room round it
    country = flood(blocked)
    candidates = []
    for xi in range(10, BOUND[2] - 10, 11):
        for zi in range(10, BOUND[3] - 10, 11):
            h = (xi * 7919 + zi * 104729) % 13
            if h > 4:
                continue
            candidates.append((BOUND[0] + xi + (h * 3) % 9 - 4, BOUND[1] + zi + (h * 5) % 7 - 3, h))
    candidates.sort(key=lambda c: (c[1], c[0]))
    trees = 0
    for x, z, h in candidates:
        if trees >= 34:
            break
        name = "oak_tree" if h % 2 else "pine_tree"
        size, _ = template(name)
        box = rect((x, z), size, 0)
        if any(overlap(box, other) for other in taken):
            continue
        if any(cell in country or cell in blocked for cell in cells_of(box)):
            continue
        if any(pos in pave for pos in cells_of(box)):
            continue
        if any(overlap((box[0] - 7, box[1] - 7, box[2] + 14, box[3] + 14), other)
               for other in taken):
            continue
        out.append(dict(piece=name, corner=(x, z), rot=0, floor=0, kind="tree",
                        why="a tree in the green"))
        taken.append(box)
        trees += 1
    return out


DRESSED = STREET + dressed_rows()


def door_bottoms(cells):
    """Every doorway's bottom course in a piece, lower corner and all."""
    return sorted({lower[1] for lower, upper, _, _ in D.doors(cells) if upper is not None})


def stands_on(row):
    """The template course of the block a piece stands on.

    The floor course the table records is the course the piece's doors stand at - the air a hobbit
    walks through, with the floor block under it - so the block the piece stands on is one course
    lower. A piece with no doorway to read from (the market and the well, which are their own
    paving, and the road and hedge tiles) has its own bottom course as the block it stands on.

    A piece marked ``sit="bottom"`` is laid by its own lowest block instead: it is a piece cut out
    of a bank, with its garden or its front stair standing on the file's bottom course, so that
    course is the block it stands on and no part of it is buried in the ground it is set on.
    """
    floor = row.get("floor", 0)
    piece = row.get("piece")
    if piece:
        _, cells = template(piece)
        if row.get("sit") == "bottom":
            return min(pos[1] for pos in cells)
        bottoms = door_bottoms(cells)
        if bottoms and floor in bottoms:
            return floor - 1
    return floor


def door_facing(cells, door):
    """The facing the file carries, which is what the game will read."""
    state = cells.get(door)
    props = dict(state[1]) if state else {}
    facing = props.get("facing")
    if facing not in DIRS:
        raise SystemExit("door at %s carries no facing" % (door,))
    return facing


def door_walk(row, door, lower, size, cells, pave):
    """Walk out of a door and say what it opens on.

    ``paved`` with the lane or yard's name, ``interior`` when a wall inside the box stops the
    walk, ``wall`` when the door's own facing points straight into a block. The facing is read
    at the template's own cell (``lower``); the walk is in the world.
    """
    x, y, z = door
    # The wall rule, not the file's own facing: eight of the Town Hole's doors carry a facing
    # that points into a block, so the file alone would walk them into a wall.
    facing = rotate_dir(row["rot"], D.decide(cells, size, lower)[0])
    dx, dz = DIRS[facing]
    box = row["box"]
    x, z = x + dx, z + dz
    first = True
    while inside(box, x, z):
        tx, tz = unrotate(row["rot"], size, x - box[0], z - box[1])
        if not D.open_at(cells, (tx, y, tz)):
            # A door with no open cell on any of its four sides at its own course is a door set
            # inside a wall - the piece's fault, not the site's.
            return ("sealed" if first else "interior"), (x, z)
        first = False
        x, z = x + dx, z + dz
    if (x, z) in pave:
        return "paved", pave[(x, z)]
    return "unpaved", (x, z)


def edge_cells(box, front):
    """The box's own cells along one side, the row a door or a gate passage stands in."""
    if front == "north":
        return [(x, box[1]) for x in range(box[0], box[0] + box[2])]
    if front == "south":
        return [(x, box[1] + box[3] - 1) for x in range(box[0], box[0] + box[2])]
    if front == "west":
        return [(box[0], z) for z in range(box[1], box[1] + box[3])]
    if front == "east":
        return [(box[0] + box[2] - 1, z) for z in range(box[1], box[1] + box[3])]
    raise SystemExit("front %r is not a side" % front)


def front_cells(box, front):
    if front == "north":
        return [(x, box[1] - 1) for x in range(box[0], box[0] + box[2])]
    if front == "south":
        return [(x, box[1] + box[3]) for x in range(box[0], box[0] + box[2])]
    if front == "west":
        return [(box[0] - 1, z) for z in range(box[1], box[1] + box[3])]
    if front == "east":
        return [(box[0] + box[2], z) for z in range(box[1], box[1] + box[3])]
    raise SystemExit("front %r is not a side" % front)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--write", action="store_true",
                        help="rewrite %s" % DOC.relative_to(HERE).as_posix())
    parser.add_argument("--write-plan", action="store_true",
                        help="write %s" % PLAN.relative_to(HERE).as_posix())
    parser.add_argument("--map", action="store_true", help="print a coarse plan")
    args = parser.parse_args(argv[1:])

    problems = []
    notes = []
    pave = paving()
    rows = solid_rows()
    roads = road_rows()

    # The ground each plot stands on, read off the drawing by tools/michel_survey.py. A y is the
    # block the piece stands on - one under the course its doors stand at - set down below the
    # ground it meets, so that block lands in the ground's own top course.
    survey = load_survey()
    unsurveyed = []
    for row in rows + roads:
        ground = survey_ground(survey, row)
        if ground is None:
            unsurveyed.append("%s at %d, %d" % (row.get("piece") or row["template"],
                                                row["corner"][0], row["corner"][1]))
            ground = GROUND
        row.setdefault("floor", 0)
        row["ground"] = ground
        # ``lift`` is a piece laid a course or four off its own ground on purpose: positive raises it,
        # negative sinks it. It is the one knob for a piece the world says stands wrong without
        # meaning anything about the template's own floor course.
        row["y"] = ground - stands_on(row) + row.get("lift", 0)

    # --- every piece is a file, and there are nineteen of them ---------------------------------
    missing = [p for p in PIECES if not (FOLDER / (p + ".nbt")).exists()]
    if missing:
        problems.append("no template for: " + ", ".join(missing))
    stray = sorted(p.stem for p in FOLDER.glob("*.nbt") if p.stem not in PIECES)
    if stray:
        problems.append("a template in the folder is not in the table: " + ", ".join(stray))

    # --- the floor course is one the piece's own doors stand at -------------------------------
    floors = {}
    for name in PIECES:
        if name.startswith("road_") or name == "hedge_wall_5":
            continue
        size, cells = template(name)
        floors[name] = (size, cells, door_bottoms(cells))
    for row in rows:
        if row["kind"] != "house":
            continue
        _, _, bottoms = floors[row["piece"]]
        if bottoms and row["floor"] not in bottoms:
            problems.append("%s: the table says floor %d, its doors are at %s"
                            % (row["piece"], row["floor"],
                               ", ".join(str(b) for b in bottoms)))

    # --- the block under a doorway is the floor the piece stands on ----------------------------
    sills = {}
    for name, (_, cells, _) in floors.items():
        pairs = [lower for lower, upper, _, _ in D.doors(cells) if upper is not None]
        if not pairs:
            continue
        solid = sum(1 for lower in pairs if (lower[0], lower[1] - 1, lower[2]) in cells)
        sills[name] = (solid, len(pairs))
        if solid == 0:
            notes.append("%s's doors stand on the site's own ground - not one has a block under "
                         "its sill in the piece - so the course they stand at is the course the "
                         "piece is laid into and its floor is the site's, not the file's" % name)

    # --- every plot has a surveyed ground, and its y is that ground less its floor ------------
    if survey is not None and unsurveyed:
        problems.append("the survey has no ground under: " + ", ".join(unsurveyed))
    if survey is None:
        notes.append("the site has not been surveyed, so every y here is the pin's own ground "
                     "less the piece's floor course; run `tools/michel_survey.py --write`")

    # --- lanes are 3 to 5 wide, and each lane's tile is that wide ------------------------------
    for name, lane, tpl in LANES:
        width = min(lane[2], lane[3])
        length = max(lane[2], lane[3])
        if not 3 <= width <= 5:
            problems.append("%s is %d wide, and a lane is 3 to 5" % (name, width))
        # The road tile is ten long in x and 3 to 5 wide in z; a quarter turn swaps the two.
        size, _ = template(tpl)
        if size[2] != width or size[0] != 10:
            problems.append("%s is %d wide but %s is %d by %d"
                            % (name, width, tpl, size[0], size[2]))
        if length < 10:
            problems.append("%s is %d long, shorter than one road tile" % (name, length))

    # --- no two solid plots overlap ------------------------------------------------------------
    overlaps = 0
    for i, a in enumerate(rows):
        for b in rows[i + 1:]:
            if not overlap(a["box"], b["box"]):
                continue
            overlaps += 1
            problems.append("%s at %d, %d overlaps %s at %d, %d"
                            % (a["piece"], a["corner"][0], a["corner"][1],
                               b["piece"], b["corner"][0], b["corner"][1]))

    # --- a house does not stand on a lane or a yard -------------------------------------------
    for row in rows:
        if row["kind"] != "house" or row.get("on_paving"):
            continue
        hit = sorted({pave[pos] for pos in cells_of(row["box"]) if pos in pave})
        if hit:
            problems.append("%s at %d, %d stands on %s"
                            % (row["piece"], row["corner"][0], row["corner"][1],
                               ", ".join(hit)))

    # --- road tiles stay in their lane and off the solid plots --------------------------------
    for road in roads:
        lane = LANE[road["lane"]]
        if any(not inside(lane, x, z) for x, z in cells_of(road["box"])):
            problems.append("%s tile at %d, %d runs out of %s"
                            % (road["template"], road["corner"][0], road["corner"][1],
                               road["lane"]))
        for row in rows:
            if overlap(road["box"], row["box"]):
                problems.append("%s tile at %d, %d runs into %s"
                                % (road["template"], road["corner"][0], road["corner"][1],
                                   row["piece"]))
    for i, a in enumerate(roads):
        for b in roads[i + 1:]:
            # Two lanes meeting pave the same cells at the junction; one lane's own tiles never do.
            if a["lane"] == b["lane"] and overlap(a["box"], b["box"]):
                problems.append("%s tiles at %d, %d and %d, %d overlap"
                                % (a["lane"], a["corner"][0], a["corner"][1],
                                   b["corner"][0], b["corner"][1]))

    # --- the ring closes, and every plot is inside it ------------------------------------------
    # The hedge is not a rectangle any more, so "inside" is not a box: it is a flood from the
    # bound's edge round everything the ring stands on. A house column the flood reaches is a
    # house outside the hedge; the site's own middle in it is a ring with a gap in it.
    blocked = set()
    for row in hedge_rows() + [r for r in rows if r["kind"] == "gate"]:
        blocked.update(cells_of(row["box"]))
    country = flood(blocked)
    for row in rows:
        if row["kind"] != "house":
            continue
        escaped = sorted(set(cells_of(row["box"])) & country)
        if escaped:
            problems.append("%s at %d, %d reaches outside the hedge: %d of its columns are open "
                            "to the country, the first at %d, %d"
                            % (row["piece"], row["corner"][0], row["corner"][1], len(escaped),
                               escaped[0][0], escaped[0][1]))
    middle = (BOUND[0] + BOUND[2] // 2, BOUND[1] + BOUND[3] // 2)
    if middle in country:
        problems.append("the hedge does not close: the country walks from the bound's edge to "
                        "%d, %d, the middle of the site" % middle)

    # --- the hill's slope is left clear, and the town's trees stand inside the ring -------------
    skirt = hill_skirt_cells()
    for row in rows:
        if row["kind"] not in ("house", "furniture", "tree"):
            continue
        on_slope = sorted(set(cells_of(row["box"])) & skirt)
        if on_slope:
            problems.append("%s at %d, %d stands on the Town Hole's slope: %d columns, the first "
                            "at %d, %d"
                            % (row["piece"], row["corner"][0], row["corner"][1], len(on_slope),
                               on_slope[0][0], on_slope[0][1]))
    for row in rows:
        if row["kind"] != "tree":
            continue
        on_paving = sorted(pos for pos in cells_of(row["box"]) if pos in pave)
        if on_paving:
            problems.append("%s at %d, %d grows out of the paving"
                            % (row["piece"], row["corner"][0], row["corner"][1]))
        in_country = sorted(set(cells_of(row["box"])) & country)
        if in_country:
            problems.append("%s at %d, %d stands outside the hedge"
                            % (row["piece"], row["corner"][0], row["corner"][1]))

    # --- the Town Hole is 55 by 60 with its west face on a lane -------------------------------
    hole = [r for r in rows if r["piece"] == "town_hole"][0]
    if hole["box"][2] != 55 or hole["box"][3] != 60:
        problems.append("the Town Hole's plot is %d by %d, not 55 by 60"
                        % (hole["box"][2], hole["box"][3]))
    west = hole["box"][0] - 1
    bare = [z for z in range(hole["box"][1], hole["box"][1] + hole["box"][3])
            if not (pave.get((west, z)) in LANE)]
    if bare:
        problems.append("the Town Hole's west face is on a lane for %d of its %d blocks"
                        % (hole["box"][3] - len(bare), hole["box"][3]))

    # --- the front of every plot stands on paving ---------------------------------------------
    frontage = {}
    for row in rows:
        front = row.get("front")
        if not front:
            continue
        if row["kind"] == "gate":
            # A gate is walked through, not approached along its whole face: the question is
            # whether the lane is paved under its passage.
            box = row["box"]
            line = front_cells(box, front)
            covered = [pos for pos in line if pos in pave]
            frontage[id(row)] = (len(covered), len(line))
            if len(covered) < 4:
                problems.append("the gate at %d, %d is walked through on %d paved blocks"
                                % (box[0], box[1], len(covered)))
            # The gate is on its lane and not beside it: the middle of the passage it opens on
            # is paved, so one lane's own column runs through the gap the gate leaves.
            middle = line[len(line) // 2]
            if middle not in pave:
                problems.append("the gate at %d, %d stands beside its lane: the middle of its "
                                "passage at %d, %d is not paved"
                                % (box[0], box[1], middle[0], middle[1]))
            continue
        cells = front_cells(row["box"], front)
        covered = [pos for pos in cells if pos in pave]
        frontage[id(row)] = (len(covered), len(cells))
        if len(covered) != len(cells):
            problems.append("%s's %s front stands on paving for %d of its %d blocks"
                            % (row["piece"], front, len(covered), len(cells)))

    # --- every door opens onto a lane or a yard -----------------------------------------------
    doors_checked = interiors = 0
    per_piece = {}
    for row in rows:
        if row["kind"] != "house":
            continue
        size, cells = template(row["piece"])
        stats = per_piece.setdefault(row["piece"],
                                     dict(paved=0, interior=0, eyes=[], mismatch=[], doors=0,
                                          sealed=0, sealed_at=[]))  # noqa: E501
        for lower, upper, _, _ in D.doors(cells):
            if upper is None:
                stats["eyes"].append(lower)
                continue
            world = rotate_point(row["rot"], size, lower[0], lower[2])
            door = (row["box"][0] + world[0], lower[1], row["box"][1] + world[1])
            doors_checked += 1
            stats["doors"] += 1
            verdict, detail = door_walk(row, door, lower, size, cells, pave)
            if verdict == "paved":
                stats["paved"] += 1
            elif verdict == "interior":
                stats["interior"] += 1
                interiors += 1
            elif verdict == "sealed":
                stats["sealed"] = stats.get("sealed", 0) + 1
                stats["sealed_at"] = stats.get("sealed_at", []) + [lower]
            else:
                problems.append("%s: the door at %s opens onto %d, %d, which nobody paves"
                                % (row["piece"], door, detail[0], detail[1]))
            derived, _, _ = D.decide(cells, size, lower)
            if derived != door_facing(cells, lower):
                stats["mismatch"].append((lower, derived, door_facing(cells, lower)))
        if not D.doors(cells) and row["piece"] not in ("market", "well"):
            notes.append("%s has no door block at all, so the table cannot say where its way in "
                         "is" % row["piece"])

    sealed = sum(s["sealed"] for s in per_piece.values())
    no_exterior = [name for name, s in per_piece.items()
                   if s["doors"] and s["paved"] == 0]

    # --- the table -----------------------------------------------------------------------------
    out = []

    def add(line=""):
        out.append(line + "\n")

    add("# The Michel Delving plot table")
    add()
    add("Every piece of the town on the redrawn site, as `tools/michel_plots.py` checks it. "
        "Coordinates are blocks from the pin at %d, 104, %d, x east and z south. Each piece's **y** "
        "is the ground `tools/michel_survey.py` read under its plot, less the course of the block it "
        "stands on: the piece is set down so that block lands in the ground's own top course, which "
        "stands its floor's surface level with the lane's paving. The table's **floor course** is "
        "the course its doors stand at, one above that block. The pin's own column is %d, and the "
        "survey says how far the town's ground is from it." % (PIN[0], PIN[1], GROUND))
    add()
    add("**The assembly's plan** is `micheldelving.plots` beside the templates, written by "
        "`--write-plan`: one line a piece, with its corner from the pin, its dy from the pin's own "
        "block and its quarter turns, in the order the pass lays them - the lanes, the square and "
        "the well, the houses, the gates and the bound. A piece is named the way a template is "
        "named, without its extension (`road_5`, not `road_5.nbt`), because that is the id the "
        "structure manager resolves and it adds the `.nbt` itself; the pass's own reader puts the "
        "extension back before it opens the file, which is the only place the two spellings meet.")
    add()
    add("**The site is 384 by 320, and its hedge is not its rectangle.** Each side reads corner "
        "block + 11 tiles of 16 + a five-block pier + the twelve-wide gate + a pier + 11 tiles + "
        "a corner block on the north and south, and 9 tiles either side of the gate on the west "
        "and east, and every tile is set back from the bound's line by its own **bay**: 0 is the "
        "line, and 5, 10 and 15 are cut back into the town, so the hedge runs in and out of the "
        "site in bays of two to five tiles. Every run starts and ends on the line, so the four "
        "corners stay square and the gates keep their piers and their lane; what moves is the "
        "hedge between them. A tile at a different bay from its neighbour meets it only at a "
        "corner, so every seam is turned by one pier of five per five blocks of step, stacked "
        "from the outer band inward: **%d piers of five** carry the ring - the eight gate piers, "
        "the four corner blocks and the steps between the bays. **The Town Hole's 55 by 60 plot "
        "stands west-on-a-lane**: its whole west face is on the burrow lane, which runs up to "
        "the High."
        % len([r for r in rows if r["piece"] == "hedge_wall_5"]))
    add()
    add("Lanes are 3 to 5 wide and paved in the market square's own floor - the square's floor "
        "is the template's own bottom course, so the paving is the square's section rather than "
        "a guess at it. Each lane is filled with the separate road tile of its width, laid from "
        "the end away from the gate so that the blocks which do not divide by ten fall at the "
        "gate end, where the gate's own ground covers them, or at a junction, where the next "
        "lane's tiles meet them. Those odd blocks are pavement the assembly lays by hand from "
        "the square's section. **Each lane's y is its own surveyed ground**, so a lane on a slope "
        "is laid as a stair of ten-block treads, a course or two at a time, rather than as one "
        "flat run.")
    add()
    add("## Lanes")
    add()
    add("| lane | rect (x, z, w, d) | width | length | tile | tiles | odd blocks | ground | y |")
    add("| --- | --- | --- | --- | --- | --- | --- | --- | --- |")
    by_lane = {}
    for road in roads:
        by_lane.setdefault(road["lane"], []).append(road)
    for name, lane, tpl in LANES:
        laid = by_lane.get(name, [])
        odd = [r["odd"] for r in laid if r.get("odd")]
        read = (survey or {}).get("lanes", {}).get(name)
        add("| %s | %d, %d, %d, %d | %d | %d | %s | %d | %s | %s | %s |"
            % (name, lane[0], lane[1], lane[2], lane[3], min(lane[2], lane[3]),
               max(lane[2], lane[3]), tpl, len(laid),
               ("%d at %d, %d" % (min(odd[0][2], odd[0][3]), odd[0][0], odd[0][1]))
               if odd else "-",
               read["ground"]["middle"] if read else "-",
               ("%d..%d" % (read["low"], read["high"])) if read else "-"))
    add()
    add("## The pieces")
    add()
    add("| piece | corner (x, z) | rot | floor course | ground | y | box (w x d) | front | "
        "frontage | doors: paved / inside |")
    add("| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |")
    for row in rows:
        if row["kind"] in ("hedge", "furniture", "tree"):
            continue
        stats = per_piece.get(row["piece"])
        span = frontage.get(id(row))
        add("| %s | %d, %d | %d | %d | %d | %d | %d x %d | %s | %s | %s |"
            % (row["piece"], row["corner"][0], row["corner"][1], row["rot"], row["floor"],
               row["ground"], row["y"], row["box"][2], row["box"][3],
               row.get("front") or "-",
               ("%d/%d" % span) if span else "-",
               ("%d / %d" % (stats["paved"], stats["interior"])) if stats else "no door"))
    add()
    counts = {}
    for row in rows:
        if row["kind"] in ("house", "furniture", "tree"):
            counts[row["piece"]] = counts.get(row["piece"], 0) + 1
    new_houses = [r for r in rows if r["piece"] in NEW_HOUSES]
    furniture = [r for r in rows if r["kind"] == "furniture"]
    trees = [r for r in rows if r["kind"] == "tree"]
    add()
    add("## The town's other buildings, and its street")
    add()
    add("The twenty templates the site was drawn round are the town's landmarks and its 2013 shells; a "
        "town is also the small buildings it runs on and the things that stand in its street. **%d more "
        "pieces stand in this plan**: %d houses, workshops and burrows, %d lamps, benches and "
        "signposts, and %d trees. The **east High is the Men's quarter** - the smithy, the bakery and "
        "the inn nearest the market, a house either side of the road and the rest of the row in the "
        "same three shapes so no two neighbours are the same size - while the **Cross's two verges and "
        "the new low lane** carry the hobbit holes, and the trees keep to the greens between them. "
        "Every lamp stands on the grass verge one block outside its lane and never on the paving; "
        "every tree's whole box is inside the ring and off every lane, so no crown hangs in a lane or "
        "a doorway. A tree and a lamp are templates like any other, so the plan lays them and the "
        "checks read them: the same survey sets their y, the same flood says they are inside the "
        "hedge, and the same overlap test says no two stand in one place."
        % (len(new_houses) + len(furniture) + len(trees), len(new_houses), len(furniture), len(trees)))
    add()
    add("**Eight of the buildings are workshops the town was given as stand-ins** rather than "
        "drawn to its rows of nine and eleven: the **byre** (50 by 41), the **dairy** (36 by 30), "
        "the **weaver**, the **tearoom**, the **cooper**, the **chandler**, the **bakehouse** and the "
        "**forge**. They are not this tool's palette at its own scale, so they are placed by their "
        "doors and their size: the byre and the weaver keep the north lane's row, the **works lane** "
        "is cut off the Cross behind it for the cooper, the forge and the chandler, and the three "
        "whose doors open more than one way - the dairy on all four sides, the tearoom on all four, "
        "the bakehouse on its two long ones - stand in closes of their own, four blocks of yard round "
        "each, because a door in the middle of a field is the one thing this table will not allow.")
    add()
    add("| piece | in the plan | what it is |")
    add("| --- | --- | --- |")
    for name, what in (("house_a", "a cottage: oak plinth, dark-oak roof, a gable to the street"),
                       ("house_b", "a whitewashed cottage: wool infill, spruce roof"),
                       ("house_c", "a stone cottage: stone-brick walls, oak roof"),
                       ("smithy", "a forge porch, two blast furnaces, a chimney through the roof"),
                       ("bakery", "a brick oven and chimney, a slab counter, flour in the corners"),
                       ("inn", "a wide house with a board over the door and lanterns at its corners"),
                       ("hole_a", "a burrow in the Shire's lebethron, trimmed in dark oak: an "
                                "arched way in, a walled garden and a fence gate on the lane"),
                       ("hole_b", "the same burrow in oak, trimmed in spruce"),
                       ("hole_c", "the same burrow in dark oak, trimmed in oak"),
                       ("burrow", "the walled burrow, 26 by 32: a gated path through its garden, "
                                "the house behind it and a cellar in the bank under its floor"),
                       ("lamp", "a stone base, a fence post and a lantern"),
                       ("bench", "slab seat, fence legs, fence arms"),
                       ("signpost", "a log post with a board on its face"),
                       ("oak_tree", "an oak: five-block trunk, a crown of leaves"),
                       ("pine_tree", "a spruce: seven-block trunk, a cone of leaves"),
                       ("byre", "a big byre, 50 by 41: its open front on the north lane, its back on "
                                "the works lane"),
                       ("dairy", "a dairy, 36 by 30, in a close of its own on the north-west green"),
                       ("weaver", "the weaver's shop, turned so its door faces the north lane"),
                       ("tearoom", "a tearoom in a close south of the Low, open on all four sides"),
                       ("cooper", "the cooper's, its three doors on the works lane"),
                       ("chandler", "the chandler's: the one of the eight with no door block"),
                       ("bakehouse", "a bakehouse whose two long sides stand on its own close"),
                       ("forge", "the forge, its door on the works lane"),
                       ("trough", "a stone watering trough on its own cobbled base: a walled "
                                  "rim with water between"),
                       ("woodpile", "firewood on a cobbled shelf: two courses of logs with "
                                    "the block it is split on beside them"),
                       ("notice", "a notice board on a stone foot: two posts, a planked "
                                  "board with signs pinned to it and a pent roof"),
                       ("planter_rose", "a flower box of roses behind spruce trapdoors"),
                       ("planter_peony", "a flower box of peonies and pink petals"),
                       ("planter_tulip", "a square bed of white tulips"),
                       ("planter_daisy", "a square bed of oxeye daisies"),
                       ("planter_barrel", "a bed of pink petals with a barrel at its corner"),
                       ("lamp_post", "four lanterns and four candles on a brick post"),
                       ("stall", "a market stall: a white-wool awning over a counter"),
                       ("crop_carrot", "a bed of carrots behind dark-oak trapdoors"),
                       ("crop_beetroot", "a bed of beetroot behind dark-oak trapdoors"),
                       ("crop_wheat", "a bed of wheat with a composter at its corner")):
        add("| %s | %d | %s |" % (name, counts.get(name, 0), what))
    add()
    add("**The mayor's hill is sloped, and the auction house is 17 blocks off it.** The Town Hole is a "
        "55 by 60 prism of earth whose three open sides stand in a wall up to 33 blocks high; cutting "
        "its rim inside the box only chamfers a prism, so the pass now builds the hill's fall "
        "*outside* the box - from the crown at the box's edge to the country's ground over 7 columns "
        "north, 17 east and 30 south, inside a circle that rounds the corners - and the west face is "
        "kept, because that is the burrow lane's cut and the door is in it. The auction house stood "
        "against the box's east foot, which is why it has moved 17 east of where it was: every column "
        "of the hill's east fall is now clear, and the table refuses any house, lamp or tree on it.")
    add()
    add("**The street pieces are bought in rather than drawn.** Thirteen of them are cropped out of "
        "`Templates/rebirthmedievalpack.nbt` by `tools/michel_pack.py`: the pack is a display board "
        "of some seventy builds in one structure file, so each piece is cut to its own box, from its "
        "own base course - the builds lie one course over the board - and the board's concrete with "
        "it. On the way out its timber is re-cut in the town's woods: the pack's crimson, mangrove, "
        "jungle, acacia, cherry and birch become spruce and dark oak, and the concrete, cut copper, "
        "granite, mud brick and iron under them the town's own wool, spruce, cobble, brick and wood, "
        "so nothing arrives in a material the rest of Michel Delving does not have. The three "
        "bigger slab-canopy stalls come in with them - the flower stall, the candle stall and the "
        "brewer's stall - and their awning, a stepped run of slabs with the counter on its high "
        "side, falls to the piece's own +x, so each is turned to open on what it faces. **Seven "
        "stalls stand in the greens the market square opens onto** - four white-wool market stalls "
        "at its edges, the flower and candle stalls either side of the Cross, the brewer's on the "
        "south-east green - **five planters on the lanes' verges** "
        "- roses and peonies on the High west, tulips and daisies on the south lane, a petal bed "
        "with a barrel at the square's south-east corner - **four lamp posts** at the head of the "
        "market's north row, the square's south-west corner and the works lane's east end, and "
        "**three crop beds in the field the granary looks over**.")
    add()
    add("**The floor course** is the template course the piece's doors stand at - the air a "
        "hobbit walks through, with the floor block under it - and it is read back from the file: "
        "the trading hall's six, the mill's five, the Town Hole's nine, the granary's three, and "
        "one for the town hall, the Mathom House and the smial. The Town Hole has two levels and "
        "two courses, 4 and 9, and the table takes the upper. **The block the piece stands on is "
        "one course under that**, and that is the block y measures to: the piece is set down so it "
        "lands in the ground's own top course, which stands its floor's surface level with the "
        "lane's paving and its doors at hobbit height. So **y is the corner the piece is set at**, "
        "and **ground is the survey's middle of the row it opens onto** - its frontage, the row a "
        "lane paves; the market and the well, which are their own paving, take the middle of their "
        "own box, and a gate, walked through, the middle of its passage.")
    add()
    if sills:
        stood = sum(1 for solid, total in sills.values() if solid == total)
        add("**%d of the %d pieces with doors stand on a floor of their own**: every doorway has "
            "a block under its sill in the file. %s"
            % (stood, len(sills),
               " ".join("%s reads %d of %d." % (name, solid, total)
                        for name, (solid, total) in sills.items() if solid != total)
               or "Every one of them reads all of its doors."))
    add()
    add("### The tiling pieces")
    add()
    add("| piece | where | corner (x, z) | rot | floor | ground | y | tiles |")
    add("| --- | --- | --- | --- | --- | --- | --- | --- |")
    def span_of(group):
        return ("%d..%d" % (min(r["ground"] for r in group),
                             max(r["ground"] for r in group)),
                "%d..%d" % (min(r["y"] for r in group), max(r["y"] for r in group)))

    for tpl in ("hedge_wall", "hedge_wall_2", "hedge_wall_3"):
        tiles = [r for r in rows if r["piece"] == tpl]
        add("| %s | the bound's eight runs, in the three-crown cycle | first at %d, %d | 0 / 90 | "
            "0 | %s | %s | %d |"
            % ((tpl, tiles[0]["corner"][0], tiles[0]["corner"][1]) + span_of(tiles)
               + (len(tiles),)))
    piers = [r for r in rows if r["piece"] == "hedge_wall_5"]
    add("| hedge_wall_5 | the 8 gate piers, the 4 corner blocks and the bays' steps | first at "
        "%d, %d | 0 | 0 | %s | %s | %d |"
        % ((piers[0]["corner"][0], piers[0]["corner"][1]) + span_of(piers) + (len(piers),)))
    for tpl in ("road_5", "road_4", "road_3"):
        laid = [r for r in roads if r["template"] == tpl]
        lanes = sorted({r["lane"] for r in laid})
        first = laid[0]
        add("| %s | %s | first at %d, %d | 0 / 90 | 0 | %s | %s | %d |"
            % ((tpl, ", ".join(lanes), first["corner"][0], first["corner"][1])
               + span_of(laid) + (len(laid),)))
    add()
    add("Every tile of a run is placed from the one before it: 16 blocks further along the "
        "bound's side for the hedge, 10 along the lane for the road, in the rotation the run "
        "carries. A hedge tile's bay is how far its band is set back from the bound's line - the "
        "`HEDGE_RUNS` table is the ring, tile by tile - and the pier that turns one bay into the "
        "next stands in the five columns of the tile it precedes, at the outer of the two bands, "
        "so the ring never ends in mid air. The gate rows in the table above are four instances "
        "of one template, and every pier in the ring is the same `hedge_wall_5`: the eight at "
        "the gates, the four at the bound's corners, and the forty-four that turn the bays, each "
        "of them a line of `HEDGE_RUNS`. For a "
        "gate the frontage column counts the blocks of the row just outside its town side that "
        "a lane paves: a gate is walked through rather than fronted, and five of its twelve "
        "blocks are the lane - the Cross is five wide and the passage is four.")
    add()
    add("## What the checks found")
    add()
    if problems:
        add("**Failing:**")
        add()
        for p in problems:
            add("- %s" % p)
    else:
        houses = len([r for r in rows if r["kind"] == "house"])
        gates = len([r for r in rows if r["kind"] == "gate"])
        add("- **No two solid plots overlap.** %d boxes - %d houses, %d gates, %d hedge tiles and "
            "piers - and no pair meets."
            % (len(rows), houses, gates, len(rows) - houses - gates))
        add("- **The ring closes and every plot is inside it**: a flood from the bound's edge round "
            "the hedge and the gates reaches no column of any house and not the middle of the "
            "site, and every gate's passage opens on a paved lane rather than beside one.")
        add("- **Every lane is 3 to 5 wide**, and each road tile is the width of the lane it "
            "fills.")
        add("- **The Town Hole is 55 by 60** and its west face is on the burrow lane for all "
            "sixty blocks.")
        add("- **Every declared front stands on paving**, every block of it, and no house stands "
            "on a lane or a yard.")
        add("- **The street and the greens are part of the plan**: every lamp stands on the verge "
            "outside its lane and not on the paving, every tree's box is inside the ring and off "
            "every lane and building, and no house, lamp or tree stands on the Town Hole's new "
            "slope.")
        add("- **%d doors were walked**: %d open onto a lane or a yard, %d are inside their own "
            "piece - a room door, or a courtyard door that a wall stops before the box's edge "
            "- and %d are set in a wall, with no open cell on any side at their own course."
            % (doors_checked, doors_checked - interiors - sealed, interiors, sealed))
        if survey is not None:
            pushes = sorted({r["ground"] - GROUND for r in rows
                             if r["kind"] in ("house", "gate")})
            add("- **Every y comes from the survey, not from the pin**: %d boxes and %d road "
                "tiles read, the ground %d to %d, and the houses and gates stand %+d to %+d of "
                "the pin's %d. The plots the ground pushed are in "
                "`docs/michel-delving-ground.md`."
                % (len(rows), len(roads), min(r["ground"] for r in rows + roads),
                   max(r["ground"] for r in rows + roads), pushes[0], pushes[-1], GROUND))
    if no_exterior:
        add()
        add("**Three pieces with doors open to the site through an opening rather than a door, "
            "and the table says so rather than pretending otherwise:** %s. Their fronts stand "
            "on paving for every block, so the way in is there to be walked; a door where there "
            "is only an opening is a piece's job. The Town Hole's way in is the cut the plot "
            "exists to make - west, through its own band, to the burrow lane."
            % ", ".join(sorted(no_exterior)))
        add()
    for note in notes:
        add("- %s." % note)
    eyes = [(name, s) for name, s in per_piece.items() if s["eyes"] or s["mismatch"]]
    if eyes:
        add()
        add("**What the pieces still owe the table:**")
        add()
        for name, s in eyes:
            if s["eyes"]:
                add("- %s: %s is one course and not a doorway the table can walk."
                    % (name, ", ".join(str(p) for p in s["eyes"])))
            if s["sealed"]:
                add("- %s: %d of its %d doorways have no open cell on any side at their own "
                    "course (%s), so the door stands inside the wall. That is the piece's own "
                    "state and not the conversion's; opening one is a cut, not a facing."
                    % (name, s["sealed"], s["doors"],
                       ", ".join(str(p) for p in s["sealed_at"][:6])))
            if s["mismatch"]:
                shown = ", ".join("%s (file %s, wall %s)" % (p, f, d)
                                  for p, d, f in s["mismatch"][:4])
                more = " and %d more" % (len(s["mismatch"]) - 4) \
                    if len(s["mismatch"]) > 4 else ""
                add("- %s: %d of its %d doorways carry a facing that points into a block - %s%s. "
                    "The wall rule walks them the other way; running `tools/doors.py` over the "
                    "piece is the repair, and it is a piece's job rather than the site's."
                    % (name, len(s["mismatch"]), s["doors"], shown, more))
    add()
    add("**Not seen in a world:** the ground is read off the drawing by `tools/michel_survey.py` "
        "and not walked, and nothing is placed. No door has been walked through, no lane stood on, "
        "the mill's pond has not been cut into the ground the survey found under it, and no tile "
        "of the ring's new line has been laid - see `docs/michel-delving-ground.md`.")
    text = "".join(out)

    # --- stdout ---------------------------------------------------------------------------------
    print("=== LANES")
    for name, lane, tpl in LANES:
        laid = by_lane.get(name, [])
        odd = [r["odd"] for r in laid if r.get("odd")]
        print("  %-20s %5d,%-6d %d x %3d  %-7s %2d tiles%s"
              % (name, lane[0], lane[1], min(lane[2], lane[3]), max(lane[2], lane[3]), tpl,
                 len(laid), ("  odd %d at %d, %d" % (min(odd[0][2], odd[0][3]),
                                                     odd[0][0], odd[0][1]))
                 if odd else ""))
    print("\n=== HOUSES AND GATES")
    for row in rows:
        if row["kind"] == "hedge":
            continue
        stats = per_piece.get(row["piece"])
        span = frontage.get(id(row))
        print("  %-14s %5d,%-6d rot %3d  floor %d  ground %3d  y %3d  %3d x %-3d  %-6s "
              "%-7s %s"
              % (row["piece"], row["corner"][0], row["corner"][1], row["rot"], row["floor"],
                 row["ground"], row["y"], row["box"][2], row["box"][3],
                 row.get("front") or "-",
                 ("%d/%d" % span) if span else "-",
                 ("doors %d paved, %d inside" % (stats["paved"], stats["interior"]))
                 if stats else ""))
    print("\n=== TILING: %d hedge tiles, %d road tiles" %
          (len([r for r in rows if r["kind"] == "hedge"]), len(roads)))
    print("\n=== CHECKS")
    print("  pieces in the table: %d (%d templates in the folder)" % (len(PIECES), len(PIECES)))
    print("  solid boxes: %d, overlapping pairs: %d" % (len(rows), overlaps))
    print("  doors walked: %d (paved %d, inside %d, set in a wall %d)"
          % (doors_checked, doors_checked - interiors - sealed, interiors, sealed))
    if no_exterior:
        print("  no door reaches the site: " + ", ".join(sorted(no_exterior)))
    if problems:
        print("  FAILING:")
        for p in problems:
            print("   - " + p)
    else:
        print("  all clear")

    if args.map:
        print_map(rows, roads, rows)
    if args.write:
        DOC.write_text(text, encoding="utf-8", newline="\r\n")
        print("\nwrote %s" % DOC.relative_to(HERE).as_posix())
    if args.write_plan:
        PLAN.write_text(plan_text(rows, roads), encoding="utf-8", newline="\r\n")
        print("wrote %s" % PLAN.relative_to(HERE).as_posix())
    return 1 if problems else 0


def plan_text(rows, roads):
    """The plan the assembly lays: every piece, its corner from the pin, its stand and its turn.

    The lanes come first, then the square and the well, then the houses, then the gates, then the
    bound, so a pass that is stopped part-way has the ways in before the things they lead to. dy is
    blocks from the pin's own block, so a world that pins the town on its own ground moves every
    piece with it.

    The corners in the table are already blocks from the pin, which is how the site, the lanes and
    the hedge runs are read; the plan writes them as they stand. Subtracting the pin's own x and z
    again would move every piece by the pin's own coordinates, which is two axes of nothing when
    the pin is the origin and the whole town when it is not: a plan written that way laid Michel
    Delving 2,740 blocks north of the ground it settled.
    """
    out = ["# Michel Delving, as the assembly lays it on the surveyed ground.",
           "# One line a piece: name, then dx dy dz from the pin's own block at %d, %d, %d, then"
           % (PIN[0], PIN_Y, PIN[1]),
           "# quarter turns clockwise seen from above. y is the surveyed ground less the course of",
           "# the block the piece stands on: one under the course its doors stand at, or the piece's",
           "# own lowest course where its bank stands under that course (the byre, the trading hall).",
           "# Written by tools/michel_plots.py --write-plan; do not edit it by hand.",
           "site %d %d %d %d" % BOUND]
    ordered = list(roads) + [r for r in rows if r["kind"] == "house"] \
        + [r for r in rows if r["kind"] in ("furniture", "tree")] \
        + [r for r in rows if r["kind"] == "gate"] \
        + [r for r in rows if r["kind"] == "hedge"]
    for row in ordered:
        out.append("%s %d %d %d %d" % (row.get("piece") or row["template"],
                                       row["corner"][0], row["y"] - PIN_Y,
                                       row["corner"][1], row["rot"]))
    return "\n".join(out) + "\n"


def print_map(rows, roads, solid):
    """A coarse plan, four blocks to a character, so the town can be read at a glance."""
    step = 4
    x0, z0, w, d = BOUND
    grid = [[" "] * ((w + step - 1) // step) for _ in range((d + step - 1) // step)]
    for name, rect_, _tile in LANES:
        for x, z in cells_of(rect_):
            grid[(z - z0) // step][(x - x0) // step] = "="
    for name, rect_ in YARDS:
        for x, z in cells_of(rect_):
            grid[(z - z0) // step][(x - x0) // step] = ":"
    for row in rows:
        ch = {"hedge": "H", "gate": "G", "furniture": "l", "tree": "t"}.get(row["kind"]) or {
            "market": "M", "well": "w", "auction_house": "A", "town_hall": "T",
            "mathom_house": "h", "trading_hall": "t", "blockhouse": "B", "cottage": "c",
            "smial": "s", "granary": "g", "mill": "m", "town_hole": "O",
            "house_a": "n", "house_b": "n", "house_c": "n", "smithy": "S",
            "bakery": "b", "inn": "i", "hole_a": "o", "hole_b": "o",
            "hole_c": "o"}.get(row["piece"], "n")
        for x, z in cells_of(row["box"]):
            grid[(z - z0) // step][(x - x0) // step] = ch
    print("\n=== THE SITE (4 blocks a character; = lane, : yard, H hedge, G gate)")
    for i, line in enumerate(grid):
        print("  %4d %s" % (z0 + i * step, "".join(line)))
    print("       " + "".join("|" if (x0 + i * step) % 40 == 0 else " "
                              for i in range(len(grid[0]))))


if __name__ == "__main__":
    sys.exit(main(sys.argv))
