"""Bucklebury's ribbon, surveyed: each piece's own footprint, the ground under its plot, and the plan.

The drawing in `tools/bucklebury_plan.py` gave every plot a placeholder rectangle - 26 by 20 for a hole, 74 by 54
for a farm - because the pieces were not read yet. This reads them: every chosen template's own size, its doors and
the course those doors stand at, out of the `.nbt` in `structure/bucklebury/`, and then sets each piece down on the
ground the sample puts under its plot. The table it writes is what the ribbon's assembly will lay.

    ./gradlew -I tools/sampleprobe.gradle ardaSample -x createMinecraftArtifacts --offline -q \\
        -PprobeArgs="map 1240 -3680 1600 -3100 1 build/tmp/bucklebury-survey.bin"
    python tools/bucklebury_plots.py             print the survey and check it
    python tools/bucklebury_plots.py --write     write the plan, the grounds and the doc

Three things are read rather than assumed. **The footprints**, because a hole is not 26 by 20: the plan's rectangle
is the intent, and a piece that is deeper than it is wide takes its lane with it. **The door courses**, because y is
the ground less the course the piece stands on - the block under its doors, or its own lowest course where the piece
carries its bank - so a piece whose door is five courses up needs a step where the lane meets it. And **the ground**,
from `ArdaMap.sample` at one block to the pixel, without a world: no chunk of this site is generated, so the sample is
the only answer there is, and it is the one the generator's own surface rules start from.

Placement: a piece keeps its drawn corner when its real box lands there, inside the site, clear of the pieces already
set, clear of Brandy Hall's box and of both High Hay runs; when it does not, it takes the nearest corner where it
does, and the report says how far it moved and why. Nothing here reads a world's chunks and nothing here places a
block - the plan is the first artifact of the assembly, not the assembly.
"""
import argparse
import json
import math
import pathlib
import struct
import sys

import numpy as np

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import doors as D  # noqa: E402
import bucklebury_plan as PLANMOD  # noqa: E402  the approved site, the High Hay, the wood's edge

FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/bucklebury"
RASTER = HERE / "build/tmp/bucklebury-survey.bin"
PLAN = FOLDER / "bucklebury.plots"
JSON = HERE / "tools/bucklebury_grounds.json"
DOC = HERE / "docs/bucklebury-ribbon-plots.md"

SITE = PLANMOD.SITE                      # 1300, -3620, 278, 478
PIN = (SITE[0], SITE[1])                 # the north-west corner, which is where the pin stands
HALL = PLANMOD.HALL
HAY = [PLANMOD.HAY_NORTH, PLANMOD.HAY_SOUTH]

MAGIC = 0x41524441
LAND, RIVER, SHORE, SEA = 1, 2, 4, 8
GAP = 3                                   # clear blocks between two plots
HAY_CLEAR = 5                             # clear blocks from either High Hay run
HALL_CLEAR = 4                            # clear blocks from Brandy Hall's box
EDGE = 2                                  # clear blocks from the site's own edge
WOOD = PLANMOD.WOOD                       # the Old Forest's west edge: the town's east bound

#: The pieces and where the drawing puts them: piece, corner (x, z) as drawn, quarter turns, and the side its doors
#: should open onto - the lane a hobbit walks up to it by. The corner is the intent, not the answer.
PLOTS = [
    ("bucklebury_farm", 1306, -3466, 0, "east"),
    ("byre", 1306, -3390, 270, "east", -4),
    ("granary", 1362, -3386, 270, "east"),
    ("burrow", 1462, -3395, 90, "west", -3),
    ("hole_a", 1396, -3358, 90, "east"),
    ("hole_b", 1460, -3366, 90, "west"),
    ("hole_c", 1502, -3340, 90, "west"),
    ("silver_tournament_pavilion", 1306, -3292, 0, "east", -2),
    ("burrow", 1360, -3304, 270, "east"),
    ("ttmhouse_hobbit", 1452, -3304, 0, "west"),
    ("smial", 1391, -3275, 270, "east", -4),
    ("hole_a", 1352, -3240, 90, "east"),
    ("hole_c", 1370, -3226, 270, "east"),
    ("hole_b", 1330, -3190, 270, "east"),
    ("hole_c", 1348, -3172, 270, "east"),
    # The owner's note of 8 December 2026: a lot of road and little standing against it. Three more holes on the
    # long empty frontages, one on the west lane and two on the east, each opening onto the lane it stands beside.
    ("hole_b", 1362, -3478, 270, "east"),
    ("hole_c", 1462, -3478, 90, "west"),
    ("hole_a", 1462, -3530, 90, "west"),
]

DIRS = {"north": (0, -1), "east": (1, 0), "south": (0, 1), "west": (-1, 0)}
FACING_OF = {(0, -1): "north", (1, 0): "east", (0, 1): "south", (-1, 0): "west"}


class Raster:
    """The sample over the site, as `SampleProbe map` writes it: height, water, flags, country."""

    def __init__(self, path):
        if not path.exists():
            raise SystemExit("no survey raster at %s - run the probe command in this file's docstring"
                             % path.relative_to(HERE).as_posix())
        data = path.read_bytes()
        magic, self.wide, self.deep, self.step, self.x0, self.z0 = struct.unpack(">6i", data[:24])
        if magic != MAGIC:
            raise SystemExit("%s is not a survey raster" % path.name)
        self.body = data[24:]
        if len(self.body) != self.wide * self.deep * 6:
            raise SystemExit("%s does not hold its own window" % path.name)

    def index(self, x, z):
        column = x - self.x0
        row = z - self.z0
        if not (0 <= column < self.wide and 0 <= row < self.deep):
            raise SystemExit("%d, %d is outside the survey window %d..%d by %d..%d"
                             % (x, z, self.x0, self.x0 + self.wide - 1, self.z0, self.z0 + self.deep - 1))
        return (row * self.wide + column) * 6

    def at(self, x, z):
        at = self.index(x, z)
        high = self.body[at]
        if high > 127:
            high -= 256
        return dict(height=(high << 8) | self.body[at + 1],
                    water=(self.body[at + 2] << 8) | self.body[at + 3],
                    flags=self.body[at + 4], country=self.body[at + 5])

    def covers(self, box):
        x, z, wide, deep = box
        return (self.x0 <= x and x + wide - 1 < self.x0 + self.wide
                and self.z0 <= z and z + deep - 1 < self.z0 + self.deep)


def stats(values):
    ordered = sorted(values)
    return dict(n=len(ordered), low=ordered[0], high=ordered[-1],
                middle=ordered[len(ordered) // 2], mean=round(sum(ordered) / float(len(ordered)), 1))


def template(name):
    size, cells = D.load(FOLDER / (name + ".nbt"))
    return size, cells


def rect(corner, size, turn):
    x, z = corner
    sx, sz = size[0], size[2]
    if turn in (90, 270):
        sx, sz = sz, sx
    return (x, z, sx, sz)


def turn_cell(turn, size, x, z):
    """A cell of a template where the piece's quarter turn puts it, relative to the piece's own corner."""
    if turn == 90:
        return (size[2] - 1 - z, x)
    if turn == 180:
        return (size[0] - 1 - x, size[2] - 1 - z)
    if turn == 270:
        return (z, size[0] - 1 - x)
    return (x, z)


def _inside(box, x, z):
    return box[0] <= x < box[0] + box[2] and box[1] <= z < box[1] + box[3]


def cells_of(box):
    x, z, wide, deep = box
    return [(cx, cz) for cx in range(x, x + wide) for cz in range(z, z + deep)]


def rotate_dir(turn, facing):
    """A template's facing turned by the piece's quarter turns, the way vanilla turns it."""
    order = ["north", "east", "south", "west"]
    return order[(order.index(facing) + turn // 90) % 4]


def door_read(cells, size):
    """Every doorway a hobbit walks through: its lower course, the way it faces, and how open that way is."""
    out = []
    for lower, upper, _, _ in D.doors(cells):
        if upper is None:
            continue
        facing, lengths, _ = D.decide(cells, size, lower)
        out.append(dict(lower=list(lower), facing=facing, open=max(lengths.values())))
    return out


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--write", action="store_true", help="write the plan, the grounds and the doc")
    args = parser.parse_args(argv[1:])

    ground = Raster(RASTER)
    if ground.step != 1:
        raise SystemExit("the raster is %d blocks to the sample, and the survey needs one" % ground.step)

    hay_lines = {name: np.array(PLANMOD.smoothed(points), dtype=np.float64)
                 for name, points in zip(("north", "south"), HAY)}

    def hay_distance(x, z):
        return min(float(np.min(np.hypot(line[:, 0] - x, line[:, 1] - z))) for line in hay_lines.values())

    sizes, reads = {}, {}
    for piece, *_ in PLOTS:
        if piece in sizes:
            continue
        size, cells = template(piece)
        sizes[piece] = size
        reads[piece] = cells

    placed, notes, problems = [], [], []
    pin_ground = ground.at(*PIN)["height"]
    pin_y = pin_ground + 1

    for piece, x, z, turn, front, *lift in PLOTS:
        size, cells = sizes[piece], reads[piece]
        bottoms = sorted({d["lower"][1] for d in door_read(cells, size)})
        lowest = min(pos[1] for pos in cells)
        # The piece's floor course is the lowest course its doors stand at; a piece with none to read stands on
        # its own bottom course.
        floor = bottoms[0] if bottoms else lowest
        # A piece that carries its own bank or garden under its doors is laid whole, by its own lowest course, so
        # no part of the earth it was built into is buried by the ground it is set on.
        sit = "bottom" if lowest < floor - 1 else "door"
        stand = lowest if sit == "bottom" else (floor - 1 if bottoms else lowest)

        def valid(box, taken):
            bx, bz, bw, bd = box
            if (bx < SITE[0] + EDGE or bz < SITE[1] + EDGE
                    or bx + bw > SITE[0] + SITE[2] - EDGE or bz + bd > SITE[1] + SITE[3] - EDGE):
                return "the site's edge"
            if bx + bw > WOOD:
                return "the wood"
            for other in taken:
                ox, oz, ow, od = other
                if (bx < ox + ow + GAP and ox < bx + bw + GAP
                        and bz < oz + od + GAP and oz < bz + bd + GAP):
                    return "another plot"
            hx, hz, hw, hd = HALL
            if (bx < hx + hw + HALL_CLEAR and hx < bx + bw + HALL_CLEAR
                    and bz < hz + hd + HALL_CLEAR and hz < bz + bd + HALL_CLEAR):
                return "Brandy Hall"
            for cx, cz in ((bx, bz), (bx + bw - 1, bz), (bx, bz + bd - 1), (bx + bw - 1, bz + bd - 1),
                           (bx + bw // 2, bz + bd // 2)):
                if hay_distance(cx, cz) < HAY_CLEAR:
                    return "the High Hay"
            return None

        taken = [row["box"] for row in placed]
        best = None
        for radius in range(0, 141):
            for dx in range(-radius, radius + 1):
                for dz in range(-radius, radius + 1):
                    if max(abs(dx), abs(dz)) != radius:
                        continue
                    box = rect((x + dx, z + dz), size, turn)
                    if valid(box, taken) is None:
                        best = ((x + dx, z + dz), box, (dx, dz))
                        break
                if best:
                    break
            if best:
                break
        if best is None:
            problems.append("%s at %d, %d finds no corner it fits in within 140 blocks" % (piece, x, z))
            continue
        corner, box, move = best
        if lift and lift[0]:
            notes.append("%s is set %+d course(s) by hand, off the ground its doors gave it"
                         % (piece, lift[0]))
        if move != (0, 0):
            notes.append("%s moves %+d, %+d from the drawing's %d, %d, to %d, %d: its own box is %d by %d"
                         % (piece, move[0], move[1], x, z, corner[0], corner[1], box[2], box[3]))

        if not ground.covers(box):
            problems.append("%s at %d, %d runs out of the survey window" % (piece, corner[0], corner[1]))
            continue

        box_read = stats([ground.at(cx, cz)["height"] for cx, cz in cells_of(box)])
        # The ground is the middle of the row the piece opens onto, which is the row a lane paves.
        dx, dz = DIRS[front]
        if front == "east":
            line = [(box[0] + box[2], cz) for cz in range(box[1], box[1] + box[3])]
        elif front == "west":
            line = [(box[0] - 1, cz) for cz in range(box[1], box[1] + box[3])]
        elif front == "north":
            line = [(cx, box[1] - 1) for cx in range(box[0], box[0] + box[2])]
        else:
            line = [(cx, box[1] + box[3]) for cx in range(box[0], box[0] + box[2])]
        inside = [c for c in line if ground.covers((c[0], c[1], 1, 1))]
        frontage = stats([ground.at(cx, cz)["height"] for cx, cz in inside]) if inside else None
        datum = frontage["middle"] if frontage else box_read["middle"]
        y = datum - stand
        # The owner's own look at the town: a piece that stands a course or two proud of its ground is named here
        # and set down by that many courses, which the survey cannot know from a height sample.
        down = lift[0] if lift else 0
        if down:
            y += down

        wet = sum(1 for cx, cz in cells_of(box)
                  if ground.at(cx, cz)["flags"] & (RIVER | SHORE | SEA))
        if wet:
            problems.append("%s at %d, %d stands over %d wet column(s)" % (piece, corner[0], corner[1], wet))
        if box_read["high"] - box_read["low"] > 6:
            notes.append("%s's box falls %d blocks (%d..%d), so its own ground has to be dressed"
                         % (piece, box_read["high"] - box_read["low"], box_read["low"], box_read["high"]))

        doors = door_read(cells, size)
        facing_ok = [d for d in doors if rotate_dir(turn, d["facing"]) == front]
        blocked = [r["piece"] for r in placed if r is not None and any(
            _inside(r["box"], cx, cz) for cx, cz in line)]
        placed.append(dict(piece=piece, corner=list(corner), turn=turn, front=front, size=list(size),
                           box=list(box), drawn=list((x, z)), moved=list(move), floor=floor, stand=stand,
                           sit=sit, doorless=not bottoms, bottom=lowest, y=y, dy=y - pin_y, ground=datum,
                           box_ground=box_read, frontage=frontage,
                           doors=dict(count=len(doors), courses=bottoms, on_front=len(facing_ok),
                                      step=[d["lower"][1] - stand for d in doors]),
                           onto=blocked))
        if blocked:
            notes.append("%s's %s front runs onto %s, so its door has a wall in front of it, not a lane"
                         % (piece, front, " and ".join(blocked)))

    # --- the lanes: two through-lanes and a spur from every doorway --------------------------------
    # The pack's own road tiles: ten long, one course thick, and three or five across. A lane is rows of them -
    # a corner and a quarter turn each - so it is part of the same plan the pieces are, and the assembly lays it
    # with the same call it lays a piece with. The two lanes are walked on a five-block lattice with every plot's
    # box a wall, so they go round the byre and round Brandy Hall rather than through them; each doorway then gets
    # one road_3 out of its frontage, which meets the lane the doorway's own side was walked to.
    ROAD = {"road_rural": (3, 3)}       # the lane tile: one lattice cell, one course thick, three across
    STEP = 3                            # the lattice a lane is walked on: one tile's width, so rows abut
    SPUR = 9                            # a door's spur runs nine blocks out, three cells
    CELLS = ROAD["road_rural"][0] // STEP    # lattice cells a tile reaches: one, so a row cannot reach a plot
    # The lane's two ends, from the pin: the west lane's head at 1,316, -3,520 and the south gate at 1,388,
    # -3,158. The north gate the owner pointed at on 8 December 2026 is a third: it is walked out to below,
    # because a lane that starts at the town's own head leaves the High Hay with no way through it.
    GATES = ((16, 100), (88, 462))

    for name, (length, across) in ROAD.items():
        tile, _ = template(name)
        if tuple(int(v) for v in tile) != (length, 1, across):
            problems.append("%s is %s, and a lane tile here is one cell long, one course thick and %d across"
                            % (name, " by ".join(str(v) for v in tile), across))

    fronts = []

    for row in placed:
        size, cells = sizes[row["piece"]], reads[row["piece"]]
        for door in door_read(cells, size):
            facing = rotate_dir(row["turn"], door["facing"])
            x, z = turn_cell(row["turn"], size, door["lower"][0], door["lower"][2])
            x += row["corner"][0]
            z += row["corner"][1]
            box = row["box"]
            fx, fz = x, z
            if facing == "east":
                fx = box[0] + box[2]
            elif facing == "west":
                fx = box[0] - 1
            elif facing == "north":
                fz = box[1] - 1
            else:
                fz = box[1] + box[3]
            if facing in ("east", "west"):
                fz = max(box[1], min(fz, box[1] + box[3] - 1))
            else:
                fx = max(box[0], min(fx, box[0] + box[2] - 1))
            fronts.append(dict(piece=row["piece"], box=box, door=(x, z), facing=facing, front=(fx, fz)))
    fronts.sort(key=lambda front: (front["front"][1], front["front"][0]))

    walls = [row["box"] for row in placed] + [HALL]
    lowx, lowz = SITE[0], SITE[1]
    spanx, spanz = SITE[2] // STEP, SITE[3] // STEP

    def cell(i, j):
        return (lowx + i * STEP, lowz + j * STEP)

    def clear(i, j):
        bx, bz = cell(i, j)
        for wx, wz, ww, wd in walls:
            if bx < wx + ww and wx < bx + STEP and bz < wz + wd and wz < bz + STEP:
                return False
        return True

    def cell_of(x, z):
        return ((x - lowx) // STEP, (z - lowz) // STEP)

    def walk(start, end):
        """Four ways over the lattice, a plot's box or the hall's a wall: a lane goes round a building, not through it."""
        if not clear(*start) or not clear(*end):
            return None
        came, queue, head = {start: None}, [start], 0
        while head < len(queue):
            at = queue[head]
            head += 1
            if at == end:
                break
            for di, dj in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nxt = (at[0] + di, at[1] + dj)
                if nxt in came or not (0 <= nxt[0] < spanx and 0 <= nxt[1] < spanz):
                    continue
                if not clear(*nxt):
                    continue
                came[nxt] = at
                queue.append(nxt)
        if end not in came:
            return None
        path, at = [], end
        while at is not None:
            path.append(at)
            at = came[at]
        return path[::-1]

    def tiles(path):
        """The lattice path cut into road tiles, CELLS at a time, so consecutive rows abut end to end."""
        out, at = [], 0
        while at < len(path) - 1:
            step = (path[at + 1][0] - path[at][0], path[at + 1][1] - path[at][1])
            end = at + 1
            while end + 1 < len(path) and (path[end + 1][0] - path[end][0],
                                           path[end + 1][1] - path[end][1]) == step:
                end += 1
            for k in range(at, end, CELLS):
                out.append((path[k], step))
            last_step = step
            at = end
        if path and not any(cell == path[-1] for cell, _ in out):
            # The last cell of the walk is a lane's too: a route that ends at a door's waypoint has to cover it, or
            # the spur ends one tile short of the lane it was walked to.
            out.append((path[-1], last_step))
        return out

    def spur_cell(front):
        """The first lattice cell of a door's spur: the nearest cell outward that is clear of the piece's own box.

        The lattice is the lanes' own, three blocks square from the site's corner, and a piece stands on the ground at
        whatever block its own file gave it - so the cell holding a frontage can begin inside the piece, and the cell
        outside it can end inside it. A three-by-three tile there is a tile in the piece's own wall, which is why the
        first cell is stepped out until it is clear."""
        step = DIRS[front["facing"]]
        i, j = cell_of(*front["front"])
        bx, bz, bw, bd = front["box"]
        while True:
            x, z = lowx + i * STEP, lowz + j * STEP
            if not (x < bx + bw and bx < x + STEP and z < bz + bd and bz < z + STEP):
                return (i, j)
            i += step[0]
            j += step[1]

    def waypoint(front):
        """The lattice cell a door's spur reaches: three cells out, where its own lane has to be."""
        step = DIRS[front["facing"]]
        i, j = spur_cell(front)
        return (i + step[0] * (SPUR // STEP), j + step[1] * (SPUR // STEP))

    def road_dy(box):
        heights = [ground.at(cx, cz)["height"] for cx, cz in cells_of(box) if ground.covers((cx, cz, 1, 1))]
        if not heights:
            return None, None
        return stats(heights)["middle"] - pin_ground, max(heights) - min(heights)

    lane_rows, lane_notes = [], []
    middle = lowx + SITE[2] // 2
    for half, gates in (("west", (GATES[0], GATES[1])), ("east", (GATES[0], GATES[1]))):
        mine = [front for front in fronts
                if (front["front"][0] < middle) == (half == "west")]
        route = [cell_of(lowx + gates[0][0], lowz + gates[0][1])]
        for front in mine:
            leg = walk(route[-1], waypoint(front))
            if leg is None:
                problems.append("the %s lane cannot reach %s's doorway at %d, %d"
                                % (half, front["piece"], front["front"][0], front["front"][1]))
                continue
            route.extend(leg[1:])
        leg = walk(route[-1], cell_of(lowx + gates[1][0], lowz + gates[1][1]))
        if leg is None:
            problems.append("the %s lane cannot reach the south gate" % half)
        else:
            route.extend(leg[1:])
        for (i, j), step in tiles(route):
            # A tile is one lattice cell, so its corner is the cell's own whichever way the lane runs: the old
            # arithmetic shifted a row back by a depth because a ten-long tile reached forward from its corner, and
            # with a cell a tile a row laid that way stands one cell off its own walk.
            corner, turn = (lowx + i * STEP, lowz + j * STEP), 0 if step[0] else 90
            box = rect(corner, (ROAD["road_rural"][0], 1, ROAD["road_rural"][1]), turn)
            dy, drop = road_dy(box)
            if dy is None:
                problems.append("the %s lane at %d, %d runs out of the survey window" % (half, corner[0], corner[1]))
                continue
            lane_rows.append(dict(piece="road_rural", corner=list(corner), turn=turn, dy=dy, lane=half, box=box,
                                  drop=drop))
        mine_rows = [row for row in lane_rows if row["lane"] == half]
        lane_notes.append("the %s lane is %d road_rural rows from z %d to %d, serving %d doorways"
                          % (half, len(mine_rows), min(row["corner"][1] for row in mine_rows),
                             max(row["corner"][1] for row in mine_rows) + ROAD["road_rural"][1], len(mine)))

    spur_rows = []
    for front in fronts:
        fx, fz = front["front"]
        facing = front["facing"]
        step = DIRS[facing]
        turn = 0 if facing in ("east", "west") else 90
        i, j = spur_cell(front)
        for k in range(SPUR // STEP):
            corner = (lowx + (i + step[0] * k) * STEP, lowz + (j + step[1] * k) * STEP)
            box = rect(corner, (ROAD["road_rural"][0], 1, ROAD["road_rural"][1]), turn)
            dy, drop = road_dy(box)
            if dy is None:
                problems.append("%s's spur at %d, %d runs out of the survey window"
                                % (front["piece"], corner[0], corner[1]))
                break
            spur_rows.append(dict(piece="road_rural", corner=list(corner), turn=turn, dy=dy,
                                  lane=front["piece"], box=box, drop=drop, front=front))

    # --- the north gate's approach ---------------------------------------------------------------
    # The owner's north gate is in the High Hay's north run at 1,312, -3,616, and the west lane's head is 96
    # blocks south of it: the lane began inside the town, so the wall had no opening. This walks the first three
    # rows of it out to the wall on the lanes' own lattice. The cell is the one whose three blocks stand inside
    # the gate's own arch - the gate is cut into the middle of its 16-long tile, six wide - and the last two cells
    # step across to the lane's head so the two runs abut.
    NORTH_GATE = (9, 4)          # blocks from the pin: the lane cell under the gate's arch, 1,309, -3,616
    north_gate = cell_of(lowx + NORTH_GATE[0], lowz + NORTH_GATE[1])
    lane_head = cell_of(lowx + GATES[0][0], lowz + GATES[0][1])
    approach = []
    at = (north_gate[0], north_gate[1])
    while at[1] <= lane_head[1]:
        approach.append(at)
        at = (at[0], at[1] + 1)
    for i in range(north_gate[0] + 1, lane_head[0] + 1):
        approach.append((i, lane_head[1]))
    for i, j in approach:
        corner = (lowx + i * STEP, lowz + j * STEP)
        box = rect(corner, (ROAD["road_rural"][0], 1, ROAD["road_rural"][1]), 0)
        dy, drop = road_dy(box)
        if dy is None:
            problems.append("the north gate's approach at %d, %d runs out of the survey window"
                            % (corner[0], corner[1]))
            continue
        lane_rows.append(dict(piece="road_rural", corner=list(corner), turn=0, dy=dy, lane="the north gate",
                              box=box, drop=drop))
    notes.append("the north gate's approach is %d road_rural rows from z %d to the lane's head at %d, -3,520"
                 % (len(approach), lowz + north_gate[1] * STEP, lowx + lane_head[0] * STEP))

    lanes = lane_rows + spur_rows
    paved = set()
    for row in lane_rows:
        paved.update(cells_of(row["box"]))
    for front in fronts:
        step = DIRS[front["facing"]]
        i, j = spur_cell(front)
        beyond = (lowx + (i + step[0] * (SPUR // STEP)) * STEP,
                  lowz + (j + step[1] * (SPUR // STEP)) * STEP)
        if beyond not in paved:
            problems.append("%s's spur reaches %d, %d, which no lane covers"
                            % (front["piece"], beyond[0], beyond[1]))
    for row in lanes:
        for name, (wx, wz, ww, wd) in [(r["piece"], r["box"]) for r in placed] + [("Brandy Hall", HALL)]:
            if any(wx <= cx < wx + ww and wz <= cz < wz + wd for cx, cz in cells_of(row["box"])):
                problems.append("%s at %d, %d runs into %s" % (row["piece"], row["corner"][0], row["corner"][1], name))
                break
        wet = sum(1 for cx, cz in cells_of(row["box"])
                  if ground.at(cx, cz)["flags"] & (RIVER | SHORE | SEA))
        if wet:
            problems.append("%s at %d, %d stands over %d wet column(s)"
                            % (row["piece"], row["corner"][0], row["corner"][1], wet))
        if row["drop"] > 2:
            notes.append("%s at %d, %d falls %d blocks across its own ten, so its ends are two courses apart"
                         % (row["piece"], row["corner"][0], row["corner"][1], row["drop"]))
    for note in lane_notes:
        notes.append(note)

    # --- the hedge ring: the two High Hay runs and the wood's side of the town -------------------
    # The pack's hedge tiles: 16 long and 5 deep with a nine-course hedge, and a 5 by 5 pier that turns one band into
    # the next. The High Hay runs from the bank to the wood along the site's north and south, wavy where the drawn line
    # is wavy; the third run closes the ring down the wood's side. The west is the river's own bank and stays open - the
    # owner's rule, no hay down the river side - so the ring is three runs and the water's edge is the fourth.
    HEDGE = ("hedge_wall", "hedge_wall_2", "hedge_wall_3")
    PIER = "hedge_wall_5"
    HEDGE_LONG, HEDGE_DEEP, BAY = 16, 5, 5
    EAST_HAY = [(PLANMOD.WOOD - 5, -3606), (PLANMOD.WOOD - 13, -3520), (PLANMOD.WOOD - 5, -3440),
                (PLANMOD.WOOD - 13, -3360), (PLANMOD.WOOD - 5, -3280), (PLANMOD.WOOD - 13, -3200),
                (PLANMOD.WOOD - 5, -3150)]

    for name in HEDGE + (PIER,):
        tile, _ = template(name)
        wanted = (HEDGE_LONG, HEDGE_DEEP) if name != PIER else (HEDGE_DEEP, HEDGE_DEEP)
        if (tile[0], tile[2]) != wanted:
            problems.append("%s is %d by %d across, and this ring is laid from %d by %d tiles"
                            % (name, tile[0], tile[2], wanted[0], wanted[1]))

    def hedge_band(along, bay, axis, line, inward):
        """A tile's corner: `along` on the run, set back from the line by its bay, five deep."""
        across = line + inward * bay if inward > 0 else line - (HEDGE_DEEP - 1) - bay
        return (along, across) if axis == "x" else (across, along)

    def hedge_run(points, axis, line, inward, name):
        """One run of the ring: a 16-long tile every sixteen blocks, its bay read off the drawn line."""
        curve = np.array(PLANMOD.smoothed(points), dtype=np.float64)
        along, across = (0, 1) if axis == "x" else (1, 0)
        low = min(point[along] for point in points)
        high = max(point[along] for point in points)
        place, at = [], low
        while at + HEDGE_LONG <= high:
            middle = at + HEDGE_LONG / 2.0
            near = curve[int(np.argmin(np.abs(curve[:, along] - middle)))]
            bay = int(round((near[across] - inward * (HEDGE_DEEP - 1) / 2.0 - line) * inward / BAY)) * BAY
            place.append((at, max(0, min(bay, 20))))
            at += HEDGE_LONG
        def clear(tile_name, along_at, bay):
            """The deepest bay this tile can keep without running into a plot or Brandy Hall."""
            size, _ = template(tile_name)
            while bay > 0:
                box = rect(hedge_band(along_at, bay, axis, line, inward), size, 0 if axis == "x" else 90)
                hit = any(cx >= wx and cx < wx + ww and cz >= wz and cz < wz + wd
                          for wx, wz, ww, wd in walls for cx, cz in cells_of(box))
                if not hit:
                    break
                bay -= BAY
            return bay

        place = [(along_at, clear(HEDGE[index % len(HEDGE)], along_at, bay))
                 for index, (along_at, bay) in enumerate(place)]
        def crosses(box, other):
            return (box[0] < other[0] + other[2] and other[0] < box[0] + box[2]
                    and box[1] < other[1] + other[3] and other[1] < box[1] + box[3])

        def piers(index, bay):
            """The 5 by 5 piers a run steps in or out by, between this tile and the one before it."""
            if not index:
                return
            step = bay - place[index - 1][1]
            for k in range(1, abs(step) // BAY + 1):
                pier_bay = place[index - 1][1] + (BAY * k if step > 0 else -BAY * k)
                pier_at = place[index][0] - (HEDGE_DEEP - 1) // 2
                pier = hedge_band(pier_at, pier_bay, axis, line, inward)
                size, _ = template(PIER)
                pier_box = rect(pier, size, 0 if axis == "x" else 90)
                pier_dy, pier_drop = road_dy(pier_box)
                if pier_dy is None:
                    continue
                made.append(dict(piece=PIER, corner=list(pier), turn=0 if axis == "x" else 90, dy=pier_dy,
                                 hedge=name, box=pier_box, drop=pier_drop))

        made, wet_tiles = [], 0
        for index, (along_at, bay) in enumerate(place):
            tile_name = HEDGE[index % len(HEDGE)]
            corner = hedge_band(along_at, bay, axis, line, inward)
            size, _ = template(tile_name)
            box = rect(corner, size, 0 if axis == "x" else 90)
            # The run starts out on the bank, so its first tile can be over the water: the hedge begins where the
            # ground does, and the tiles beyond it are left off rather than standing in the Brandywine.
            if any(ground.at(cx, cz)["flags"] & (RIVER | SHORE | SEA) for cx, cz in cells_of(box)):
                wet_tiles += 1
                continue
            # A lane that ends on the run opens the hedge: the pack's gate takes the place of the wall tile there.
            crossing = next((other for other in lane_rows + spur_rows if crosses(box, other["box"])), None)
            if crossing is not None:
                # The gate is laid over the wall tile, not in its place: the pack's gate is five across and the run's
                # tile sixteen, so a gate that took the tile's place left eleven blocks of hole in the wall - the gap
                # the owner photographed in the south run. The tile goes down first and the gate over it carves the
                # opening, at the wall's own course, so the gate stands in the wall it opens rather than beside it.
                dy, drop = road_dy(box)
                gate_size, _ = template("hedge_gate")
                gate = ((corner[0] + (HEDGE_LONG - gate_size[0]) // 2, corner[1]) if axis == "x"
                        else (corner[0], corner[1] + (HEDGE_LONG - gate_size[2]) // 2))
                gate_box = rect(gate, gate_size, 0 if axis == "x" else 90)
                if dy is None:
                    problems.append("%s at %d, %d runs out of the survey window" % (name, corner[0], corner[1]))
                    continue
                made.append(dict(piece=tile_name, corner=list(corner), turn=0 if axis == "x" else 90, dy=dy,
                                 hedge=name, box=box, drop=drop, gate=True))
                made.append(dict(piece="hedge_gate", corner=list(gate), turn=0 if axis == "x" else 90, dy=dy,
                                 hedge=name, box=gate_box, drop=drop))
                notes.append("%s opens for the lane at %d, %d, its gate cut into the wall tile and not in its place"
                             % (name, gate[0], gate[1]))
                # A run that steps in or out at the gate gets its piers as any tile does: the step is the run's, not
                # the gate's, and skipping them left a notch the width of the step beside the opening.
                piers(index, bay)
                continue
            dy, drop = road_dy(box)
            if dy is None:
                problems.append("%s at %d, %d runs out of the survey window" % (name, corner[0], corner[1]))
                continue
            made.append(dict(piece=tile_name, corner=list(corner), turn=0 if axis == "x" else 90, dy=dy,
                             hedge=name, box=box, drop=drop))
            piers(index, bay)
        if wet_tiles:
            notes.append("%s begins where the bank does: %d tile(s) at its west end left in the water"
                         % (name, wet_tiles))
        if not made:
            problems.append("%s has no tile in it: the drawn line is shorter than one hedge tile" % name)
        return made

    hay_rows = []
    hay_rows += hedge_run(PLANMOD.HAY_NORTH, "x", SITE[1], 1, "the High Hay, north")
    hay_rows += hedge_run(PLANMOD.HAY_SOUTH, "x", SITE[1] + SITE[3] - 1, -1, "the High Hay, south")
    hay_rows += hedge_run(EAST_HAY, "z", PLANMOD.WOOD - HEDGE_DEEP, -1, "the ring, the wood's side")

    # --- the ring's south-east corner: filled, and gated -----------------------------------------
    # The south run's last tile stops at x 1,524 and the wood's run at z -3,151, so the corner stood open with a
    # pocket in it - the hole in the High Hay the owner photographed on 8 December 2026, its mouth at 1,518..1,529,
    # -3,152. A tile one bay in from the line closes the pocket, the corner tile closes the way to the wood's run,
    # and the owner asked for a gate in it as well: the tile goes down first and its gate over it, the way a lane's
    # crossing is laid, so the pass opens the gate through the wall.
    CORNER = SITE[1] + SITE[3] - 9                  # the south line one bay in: z -3,151
    # The wood's line's own band at the corner: a tile set four blocks west of where it stood, on the band the run
    # below it was laid on, so the two meet flush. It was the owner's own read of the corner - "the right-hand piece
    # of high hay is shifted ... if it were to move left 5-6 blocks, the gap would close" - and the gap was the
    # triangle the shifted tile left between its west face, the corner tile's south face and the run's north end.
    WOOD_BAND = hedge_band(CORNER - HEDGE_LONG + 1, 0, "z", PLANMOD.WOOD - HEDGE_DEEP, -1)   # 1,527, -3,166
    # The gate is not the south line's any more: the owner stood on the wood's run at 1,527, -3,161 and at
    # 1,531, -3,154 and asked for the gate nearest those blocks to be there. So the wood's tile is the one gated, and
    # its gate takes the tile's own corner, so its twelve-block span runs from the corner down the run it joins.
    CORNER_TILES = [
        ("hedge_wall", (1525 - HEDGE_LONG, CORNER), 0, False),       # 1,509, -3,151, the south line's last tile
        ("hedge_wall_3", (1525, CORNER), 0, False),                  # 1,525, -3,151, the corner itself
        ("hedge_wall_2", WOOD_BAND, 90, True),                       # 1,527, -3,151, the wood's line, gated
    ]
    for name, corner, turn, gated in CORNER_TILES:
        size, _ = template(name)
        box = rect(corner, size, turn)
        dy, drop = road_dy(box)
        if dy is None:
            problems.append("%s at %d, %d runs out of the survey window" % (name, corner[0], corner[1]))
            continue
        hay_rows.append(dict(piece=name, corner=list(corner), turn=turn, dy=dy, hedge="the corner of the ring",
                             box=box, drop=drop, gate=True))
        if not gated:
            continue
        gate_size, _ = template("hedge_gate")
        # Centred along a south-line tile's sixteen; a turned tile's gate takes its corner instead, so the span runs
        # from the corner down the run the tile joins.
        gate = ((corner[0], corner[1] + HEDGE_LONG - gate_size[0]) if turn
                else (corner[0] + (HEDGE_LONG - gate_size[0]) // 2, corner[1]))
        hay_rows.append(dict(piece="hedge_gate", corner=list(gate), turn=turn, dy=dy,
                             hedge="the corner of the ring", box=rect(gate, gate_size, turn), drop=drop))
        notes.append("the ring's south-east corner is closed at %d, %d, at %d, %d and at %d, %d, with the owner's"
                     " gate at %d, %d cut into the wood's line's tile"
                     % (CORNER_TILES[0][1][0], CORNER_TILES[0][1][1], CORNER_TILES[1][1][0],
                        CORNER_TILES[1][1][1], CORNER_TILES[2][1][0], CORNER_TILES[2][1][1], gate[0], gate[1]))
    for name in ("the High Hay, north", "the High Hay, south", "the ring, the wood's side",
                 "the corner of the ring"):
        mine = [row for row in hay_rows if row["hedge"] == name]
        notes.append("%s is %d rows: %d of the ring's hedge tiles and %d piers"
                     % (name, len(mine), sum(1 for row in mine if row["piece"] != PIER),
                        sum(1 for row in mine if row["piece"] == PIER)))

    for row in hay_rows:
        # A hedge stands on one course as a lane does, so a tile whose own line falls more than a course cannot be
        # set flat: report it where the road tiles are reported, with the length it falls across.
        length = HEDGE_DEEP if row["piece"] == PIER else HEDGE_LONG
        if row["drop"] is not None and row["drop"] > 2:
            notes.append("%s at %d, %d falls %d blocks across its own %s, so its ends are two courses apart"
                         % (row["piece"], row["corner"][0], row["corner"][1], row["drop"],
                            {5: "five", 12: "twelve", 16: "sixteen"}.get(length, str(length))))
        if row["piece"] == "hedge_gate" or row.get("gate"):
            continue          # a gate is where the lane ends, so the tile it is cut into and the lane meet by design
        for other in lane_rows + spur_rows:
            if (row["box"][0] < other["box"][0] + other["box"][2]
                    and other["box"][0] < row["box"][0] + row["box"][2]
                    and row["box"][1] < other["box"][1] + other["box"][3]
                    and other["box"][1] < row["box"][1] + row["box"][3]):
                problems.append("%s at %d, %d runs into %s at %d, %d"
                                % (row["piece"], row["corner"][0], row["corner"][1], other["piece"],
                                   other["corner"][0], other["corner"][1]))
                break
        for name, (wx, wz, ww, wd) in [(r["piece"], r["box"]) for r in placed] + [("Brandy Hall", HALL)]:
            if any(wx <= cx < wx + ww and wz <= cz < wz + wd for cx, cz in cells_of(row["box"])):
                problems.append("%s at %d, %d runs into %s" % (row["piece"], row["corner"][0], row["corner"][1], name))
                break
        wet = sum(1 for cx, cz in cells_of(row["box"])
                  if ground.at(cx, cz)["flags"] & (RIVER | SHORE | SEA))
        if wet:
            problems.append("%s at %d, %d stands over %d wet column(s)"
                            % (row["piece"], row["corner"][0], row["corner"][1], wet))

    # --- the ferry: the town's landing on the Brandywine, twice over ------------------------------
    # The owner marked two blocks on the bank - 1,291, -3,211 and 1,206, -3,163 - and asked for one `buckleburyferry` at
    # each: the house part on land, the rest in the water, its log pillars carried down to the bed. The template is 24
    # by 14 by 20 with the house in its x 15..23 end and the slip and its mast in the other, so each row is set with
    # its house east - inland, on the bank - and its slip west over the river, its deck (the build's own y 4) on the
    # ground the house stands on. The pillars are the raise's: a landing's own four courses end in the water, so
    # `BuckleburyPlots` carries every log column down to the bed once the row is laid.
    FERRY = "buckleburyferry"
    FERRY_SITES = [(1291, -3211), (1206, -3163)]     # the owner's two blocks, the house's west wall and its middle
    FERRY_HOUSE = (15, 23)      # the columns the house part stands in, from the template's own corner
    FERRY_DECK = 4              # the build's own deck course: the walkway, and the house's floor
    ferry_rows = []
    ferry_size, _ = template(FERRY)
    if (ferry_size[0], ferry_size[2]) != (24, 20):
        problems.append("%s is %d by %d across, and these two sites are set for a 24 by 20 landing"
                        % (FERRY, ferry_size[0], ferry_size[2]))
    WET = RIVER | SHORE | SEA
    SLIP = ferry_size[0] * ferry_size[2] - (FERRY_HOUSE[1] - FERRY_HOUSE[0] + 1) * ferry_size[2]

    def house_box(turn, corner):
        """The columns the house part stands in, turned the way the row is laid."""
        x, z, wide, deep = rect(corner, ferry_size, turn)
        across = FERRY_HOUSE[1] - FERRY_HOUSE[0] + 1
        if turn == 0:
            return (x + FERRY_HOUSE[0], z, across, deep)
        if turn == 180:
            return (x, z, across, deep)
        if turn == 90:
            return (x, z + FERRY_HOUSE[0], wide, across)
        return (x, z, wide, across)

    for x, z in FERRY_SITES:
        found = []
        for turn in (0, 90, 180, 270):
            for dx in range(-24, 25):
                for dz in range(-24, 25):
                    corner = (x + dx, z + dz)
                    box = rect(corner, ferry_size, turn)
                    if not ground.covers(box):
                        continue
                    house = house_box(turn, corner)
                    wet_house = sum(1 for cx in range(house[0], house[0] + house[2])
                                    for cz in range(house[1], house[1] + house[3])
                                    if ground.at(cx, cz)["flags"] & WET)
                    wet_box = sum(1 for cx, cz in cells_of(box) if ground.at(cx, cz)["flags"] & WET)
                    found.append((wet_house, wet_box - wet_house, abs(dx) + abs(dz), turn, corner, box, house))
        if not found:
            problems.append("the ferry at %d, %d has no box the survey covers" % (x, z))
            continue
        # The owner's rule: the house dry, the rest in the water. So a dry house first, then half the slip wet,
        # then the corner nearest the block he stood on - and a dry house with any water at all before anything else.
        dry = [row for row in found if row[0] == 0 and row[1] * 2 >= SLIP]
        if not dry:
            dry = [row for row in found if row[0] == 0 and row[1] > 0]
        if not dry:
            dry = [min(found, key=lambda row: (row[0], -row[1]))]
        wet_house, wet_slip, _, turn, corner, box, house = min(dry, key=lambda row: (row[2], -row[1]))
        if wet_house:
            problems.append("the ferry at %d, %d stands its house over %d wet column(s): no corner within 24"
                            " blocks keeps it dry" % (x, z, wet_house))
        heights = [ground.at(cx, cz)["height"] for cx, cz in cells_of(house)]
        # The deck is a course over the ground the house stands on; the template's own deck course is its y 4, so the
        # four courses of pillars under the build hang below the bank and the raise carries them down to the bed.
        deck = sorted(heights)[len(heights) // 2] + 1
        dy = deck - FERRY_DECK - pin_y
        ferry_rows.append(dict(piece=FERRY, corner=list(corner), turn=turn, dy=dy, box=box, ferry_at=[x, z],
                               drop=max(heights) - min(heights), ferry=True))
        notes.append("the ferry at %d, %d stands at %d, %d turned %d: its house, %d by %d, on ground %d..%d, and"
                     " %d of the slip's %d column(s) in the water; its deck %d, dy %d"
                     % (x, z, corner[0], corner[1], turn, house[2], house[3], min(heights), max(heights),
                        wet_slip, SLIP, deck, dy))
    if len(ferry_rows) != len(FERRY_SITES):
        problems.append("%d of the %d ferries have a site; the rest want another look on the bank"
                        % (len(ferry_rows), len(FERRY_SITES)))

    # --- Brandy Hall: the plan's last row, stood on the knoll its ring builds --------------------
    # The hall is not one of the pack's small builds - 118 by 103, four times the byre - and the owner lifted it eleven
    # courses: its floor eleven over the ground the pin stands on, so it reads as the hall of a town on a knoll rather
    # than a hall its hill has half swallowed. Its ring is the twelve blocks out of its box, eased back to the country
    # by a smoothstep; the pass fills and cuts that, and every row of the plan that falls inside the ring is set to the
    # same eased line here, so a lane or a hedge beside the hall climbs its skirt instead of being buried by it. The two
    # must agree: the pass reads the world's own ground, this reads the sample's, and they are the same generator. The
    # ring is written into the plan's header so the pass takes the reach from here rather than holding a second copy.
    #
    # The hall is turned 180: as the template stands its entrance faces the High Hay and comes out within a few blocks
    # of the hedge along it, which is the wrong way for a hall at the head of a town - the owner's read of it in game.
    # Turned, the entrance faces the river at the town's other end, with the whole ribbon between it and the hay. The
    # box is 118 by 103 either way, so the turn moves no footprint and the knoll's ground is the same ground.
    HALL_RING = 12
    hall_name, hall_size = "brandyhall", None
    hall_size, _ = template(hall_name)
    if (hall_size[0], hall_size[2]) != (HALL[2], HALL[3]):
        problems.append("%s is %d by %d across, and this plan holds it at %d by %d"
                        % (hall_name, hall_size[0], hall_size[2], HALL[2], HALL[3]))
    hall_floor = pin_ground + PLANMOD.HALL_LIFT
    hall_box = (HALL[0], HALL[1], HALL[2], HALL[3])

    def out_of(box):
        """How far a box stands outside the hall's, in blocks: 0 inside it."""
        x, z, w, d = box
        return max(0, max(HALL[0] - (x + w - 1), x - (HALL[0] + HALL[2] - 1),
                          HALL[1] - (z + d - 1), z - (HALL[1] + HALL[3] - 1)))

    def knoll_cap(x, z):
        """The knoll's own surface over one column: the hall's floor inside its box, eased to the country by the ring.

        This is Drape.ringCap in the pass, course for course: the same smoothstep, read here so the rows can be graded
        against the line the pass will build before a world is asked for one."""
        out = out_of((x, z, 1, 1))
        surface = ground.at(x, z)["height"]
        if out == 0:
            return hall_floor
        share = min(1.0, out / float(HALL_RING))
        ease = share * share * (3.0 - 2.0 * share)
        return int(round(hall_floor + (surface - hall_floor) * ease))

    if any(ground.at(cx, cz)["flags"] & (RIVER | SHORE | SEA) for cx, cz in cells_of(hall_box)):
        problems.append("Brandy Hall's box holds wet column(s)")
    hall_ground = [ground.at(cx, cz)["height"] for cx, cz in cells_of(hall_box)]
    hall_row = dict(piece=hall_name, corner=[HALL[0], HALL[1]], turn=180, dy=hall_floor - pin_y, box=hall_box,
                    drop=max(hall_ground) - min(hall_ground), hall=True)

    # Every tile inside the ring is set to the knoll's own line, and a tile cannot bend, so its dy is the middle of the
    # caps under it and its fall is what the knoll makes across it. The pieces are not graded: a build's own ground is
    # the build's, and the pass leaves a piece's box out of the knoll - the smial west of the hall keeps the stand its
    # doors gave it and the hill rises behind it, which is what a hole in a bank is.
    graded, climbed = [], 0
    ring_box = (HALL[0] - HALL_RING, HALL[1] - HALL_RING, HALL[2] + 2 * HALL_RING, HALL[3] + 2 * HALL_RING)
    filled = cut = 0
    for cx, cz in cells_of(ring_box):
        cap = knoll_cap(cx, cz)
        if ground.at(cx, cz)["height"] < cap:
            filled += 1
        elif ground.at(cx, cz)["height"] > cap:
            cut += 1
    for row in lanes + hay_rows:
        if out_of(row["box"]) > HALL_RING:
            continue
        caps = sorted(knoll_cap(cx, cz) for cx, cz in cells_of(row["box"]))
        was = row["dy"]
        row["dy"] = caps[len(caps) // 2] - pin_y
        row["drop"] = caps[-1] - caps[0]
        graded.append(row)
        climbed = max(climbed, row["dy"] - was)

    notes.append("Brandy Hall is a row of the plan, its floor %d: %d courses over the pin's ground, on a knoll of %d"
                 " columns filled and %d cut, the ground under its box reading %d to %d, its middle %d; it is turned"
                 " %d, so its entrance faces the river and not the High Hay"
                 % (hall_floor, PLANMOD.HALL_LIFT, filled, cut, min(hall_ground), max(hall_ground),
                    sorted(hall_ground)[len(hall_ground) // 2], hall_row["turn"]))
    # The lift and the knoll's own high ground are two readings of one number, and this plan is only right while they
    # agree: eleven courses over the pin's ground is 100, and 100 is the highest ground under the box. A re-survey that
    # moves either the pin or the crest would leave the hall on a filled platform of its own making, or cut into its
    # crest, and this says so before a block is laid.
    crest = max(hall_ground)
    if hall_floor == crest:
        notes.append("the hall's floor is the knoll's own crest as well as the lift: %d is %d over the pin's ground and"
                     " the highest ground under the box, so the two readings agree" % (hall_floor, PLANMOD.HALL_LIFT))
    else:
        notes.append("the hall's floor %d is %d course(s) over the ground's own crest under its box (%d): the lift and"
                     " the knoll's high ground no longer agree, so the hall stands on built ground"
                     % (hall_floor, hall_floor - crest, crest))
    if graded:
        kinds = sorted({row["piece"] for row in graded})
        notes.append("%d row(s) stand inside the hall's %d-block ring and climb its skirt - %s - up to %d course(s)"
                     % (len(graded), HALL_RING, ", ".join(kinds), climbed))
    else:
        notes.append("no row of the plan stands inside the hall's %d-block ring" % HALL_RING)

    # --- the plan the assembly lays ------------------------------------------------------------
    def plan_text():
        header = [
            "# Bucklebury, as the ribbon's assembly lays it on the surveyed ground.",
            "# One line a piece: name, then dx dy dz from the pin's own block at %d, %d, %d, then quarter"
            % (PIN[0], pin_y, PIN[1]),
            "# turns clockwise seen from above. x and z are blocks from the pin at the site's north-west corner, so a",
            "# world that pins the town on its own ground moves every piece with it; dy is the world y of the piece's",
            "# course 0, less the pin's own block. That y is the surveyed ground less the course the piece stands on:",
            "# one under the course its doors stand at, or the piece's own lowest course where it carries its bank.",
            "# No footprint is written - it is the piece's own, which is what the drawing reads. Written by",
            "# tools/bucklebury_plots.py --write; do not edit it by hand.",
            "site %d %d %d %d" % (0, 0, SITE[2], SITE[3]),
            "ring %d" % HALL_RING,
        ]
        for row in placed + lanes + hay_rows + ferry_rows + [hall_row]:
            header.append("%s %d %d %d %d" % (row["piece"], row["corner"][0] - PIN[0], row["dy"],
                                              row["corner"][1] - PIN[1], row["turn"]))
        return "\r\n".join(header) + "\r\n"

    # --- the doc ------------------------------------------------------------------------------
    out = []

    def add(line=""):
        out.append(line + "\n")

    site_read = stats([ground.at(cx, cz)["height"] for cx, cz in cells_of(SITE)])
    wet = sum(1 for cx, cz in cells_of(SITE) if ground.at(cx, cz)["flags"] & (RIVER | SHORE | SEA))
    add("# The plots of Bucklebury on its ribbon")
    add()
    add("Every piece read from its own file, every plot set on the ground the sample puts under it, and the plan "
        "the ribbon's assembly will lay. The raster is `ArdaMap.sample` one block to the pixel over x %d..%d by "
        "z %d..%d - `map %d %d %d %d 1 build/tmp/bucklebury-survey.bin` - read by `tools/bucklebury_plots.py`. "
        "The site is x %d..%d by z %d..%d." % (ground.x0, ground.x0 + ground.wide - 1, ground.z0,
                                               ground.z0 + ground.deep - 1, ground.x0, ground.z0,
                                               ground.x0 + ground.wide - 1, ground.z0 + ground.deep - 1,
                                               SITE[0], SITE[0] + SITE[2] - 1, SITE[1], SITE[1] + SITE[3] - 1))
    add()
    add("## The site")
    add()
    add("| | blocks |")
    add("| --- | --- |")
    add("| ground | %d at the lowest, %d at the highest, %d at the middle, %.1f on average |"
        % (site_read["low"], site_read["high"], site_read["middle"], site_read["mean"]))
    add("| fall | %d blocks over the 478 |" % (site_read["high"] - site_read["low"]))
    add("| wet columns | %d of %d |" % (wet, SITE[2] * SITE[3]))
    add("| the pin's column | %d, %d stands at %d |" % (PIN[0], PIN[1], pin_ground))
    add()
    add("## The pieces, read from their files")
    add()
    add("| piece | size | lowest course | door courses | doors | cap | stands on | sit |")
    add("| --- | --- | --- | --- | --- | --- | --- | --- |")
    for row in placed:
        add("| %s | %d by %d by %d | %d | %s | %d | %d | %d | %s |"
            % (row["piece"], row["size"][0], row["size"][1], row["size"][2], row["bottom"],
               ", ".join(str(c) for c in row["doors"]["courses"]) or ("none" if row["doorless"] else "-"),
               row["doors"]["count"], row["doors"]["count"] and max(row["doors"]["step"]) or 0, row["stand"],
               "its own bottom" if row["sit"] == "bottom" else "under its doors"))
    add()
    add("A piece's floor is the lowest course its doors stand at. y is the ground less the course the piece stands "
        "on - the block under those doors, or the piece's own lowest course where it carries its bank - so a piece "
        "laid on its bottom shows its doors `cap` courses above the lane, which is what the lane's ramp meets.")
    add()
    add("## The plots, placed")
    add()
    add("| piece | drawn at | placed at | moved | box | fronts | ground | frontage | y | dy |")
    add("| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |")
    for row in placed:
        add("| %s | %d, %d | %d, %d | %s | %d by %d | %s | %d | %s | %d | %d |"
            % (row["piece"], row["drawn"][0], row["drawn"][1], row["corner"][0], row["corner"][1],
               ("%+d, %+d" % (row["moved"][0], row["moved"][1])) if row["moved"] != [0, 0] else "kept",
               row["box"][2], row["box"][3], row["front"], row["ground"],
               ("%d..%d" % (row["frontage"]["low"], row["frontage"]["high"])) if row["frontage"] else "-",
               row["y"], row["dy"]))
    add()
    if notes:
        add("**What the pieces and the ground moved:**")
        add()
        for note in notes:
            add("- %s." % note)
        add()
    add("## The plan")
    add()
    add("`structure/bucklebury/bucklebury.plots`: the site line, then one line a piece with its "
        "corner as blocks from the pin at %d, %d, its dy - the world y of the piece's course 0, less the pin's own "
        "block at %d - and its quarter turns. No footprint is written: the width and the depth are the piece's own, "
        "which is what `tools/bucklebury_plan.py` reads when it draws, so the drawing and this table cannot disagree "
        "about a piece's size or its corner. **There is no version number:** the pass takes a fingerprint of these "
        "rows and writes it into the note beside the town, so a world that already has this plan is left alone and a "
        "world that does not lays it." % (PIN[0], PIN[1], pin_y))
    add()
    add("## The lanes")
    add()
    add("Two lanes, walked on a three-block lattice with every plot's own box and Brandy Hall's a wall to them, so "
        "they go round the byre and round the hall; then three `road_rural` tiles out of every doorway's frontage, nine "
        "out, which meet the lane its own side was walked to. Every lane and spur is the one rural tile - three by "
        "three, one course thick, dirt path and nothing else, which is the owner's fourth road type and the "
        "one a Shire lane wants: the pack's `road_5` and `road_3` are gravel either side of a stone crown, and the "
        "stonework read as out of place once it stood in the town. So a lane is part of the same plan the pieces "
        "are, and the assembly lays it with the same call.")
    add()
    add("| lane | rows | from z | to z |")
    add("| --- | --- | --- | --- |")
    for half in ("west", "east"):
        mine_rows = [row for row in lane_rows if row["lane"] == half]
        add("| the %s lane | %d | %d | %d |" % (half, len(mine_rows), min(row["corner"][1] for row in mine_rows),
                                                max(row["corner"][1] for row in mine_rows) + ROAD["road_rural"][1]))
    add("| the door spurs | %d | - | - |" % len(spur_rows))
    add()
    add("Every doorway gets its own spur, and each spur's far end is covered by the lane: %s."
        % ("all %d check out" % len(spur_rows) if not any("spur ends" in p for p in problems) else "some do not"))
    add()
    add("## The hedge ring")
    add()
    add("The pack's hedge tiles, 16 long and 5 deep with a nine-course hedge, and a 5 by 5 pier wherever a run steps "
        "in or out: the High Hay along the site's north and south, wavy where the drawn line is wavy, and a third run "
        "down the wood's side to close the ring. The west is the Brandywine's own bank and stays open, so the ring is "
        "three runs and the water is the fourth.")
    add()
    add("| run | rows | hedge tiles | piers |")
    add("| --- | --- | --- | --- |")
    for name in ("the High Hay, north", "the High Hay, south", "the ring, the wood's side"):
        mine = [row for row in hay_rows if row["hedge"] == name]
        add("| %s | %d | %d | %d |" % (name, len(mine), sum(1 for row in mine if row["piece"] != PIER),
                                       sum(1 for row in mine if row["piece"] == PIER)))
    add()
    add("**Not seen in a world:** this is the drawing read off-game, through the same `ArdaMap` the generator starts "
        "from but with no warp and no dress. No chunk of the site has been generated, nothing has been placed, and "
        "no block of the town has been walked.")
    text = "".join(out)

    # --- stdout -------------------------------------------------------------------------------
    print("=== THE SITE: ground %d..%d, middle %d; %d wet column(s) of %d; pin at %d, %d on %d"
          % (site_read["low"], site_read["high"], site_read["middle"], wet, SITE[2] * SITE[3],
             PIN[0], PIN[1], pin_ground))
    print("\n=== THE PIECES (size, doors, stand, sit, box)")
    for row in placed:
        print("  %-28s %3d x %3d x %3d  bottom %2d  doors %-10s (%d)  stand %2d %-18s box %d by %d"
              % (row["piece"], row["size"][0], row["size"][1], row["size"][2], row["bottom"],
                 ",".join(str(c) for c in row["doors"]["courses"]) or "-", row["doors"]["count"],
                 row["stand"], "own bottom" if row["sit"] == "bottom" else "under the doors",
                 row["box"][2], row["box"][3]))
    print("\n=== THE PLOTS (corner, ground, y, dy from the pin)")
    for row in placed:
        print("  %-28s drawn %5d,%-6d placed %5d,%-6d %-10s front %-5s ground %3d y %3d dy %3d%s%s"
              % (row["piece"], row["drawn"][0], row["drawn"][1], row["corner"][0], row["corner"][1],
                 ("%+d,%+d" % (row["moved"][0], row["moved"][1])) if row["moved"] != [0, 0] else "kept",
                 row["front"], row["ground"], row["y"], row["dy"],
                 ("  door %d up" % max(row["doors"]["step"])) if row["sit"] == "bottom" else "",
                 ("  front %d/%d" % (row["doors"]["on_front"], row["doors"]["count"]))
                 if row["doors"]["count"] else "  no door block"))
    print("\n=== THE LANES (rows, from z, to z)")
    for half in ("west", "east"):
        mine_rows = [row for row in lane_rows if row["lane"] == half]
        print("  the %-5s lane %3d road_rural rows, z %d..%d" % (half, len(mine_rows),
                                                                 min(row["corner"][1] for row in mine_rows),
                                                                 max(row["corner"][1] for row in mine_rows) + 3))
    print("  the %d door spurs: road_rural, nine out, each ending on its lane" % len(spur_rows))
    for row in ferry_rows:
        print("  the ferry at %d, %d: corner %d, %d turned %d, dy %d"
              % (row["ferry_at"][0], row["ferry_at"][1], row["corner"][0], row["corner"][1], row["turn"],
                 row["dy"]))
    print("\n=== THE HEDGE RING")
    for name in ("the High Hay, north", "the High Hay, south", "the ring, the wood's side"):
        mine = [row for row in hay_rows if row["hedge"] == name]
        print("  %-26s %3d rows (%d hedge tiles, %d piers)" % (name, len(mine),
                                                               sum(1 for row in mine if row["piece"] != PIER),
                                                               sum(1 for row in mine if row["piece"] == PIER)))
    print("\n=== CHECKS")
    if problems:
        print("  FAILING:")
        for problem in problems:
            print("   - " + problem)
    else:
        print("  all %d plots inside the site, dry, clear of each other, of the hall and of the hay" % len(placed))
    for note in notes:
        print("  note: " + note)

    if args.write:
        PLAN.parent.mkdir(parents=True, exist_ok=True)
        PLAN.write_text(plan_text(), encoding="utf-8", newline="")
        JSON.write_text(json.dumps(dict(site=list(SITE), pin=list(PIN), pin_ground=pin_ground, pin_y=pin_y,
                                        plots={"%s@%d,%d" % (r["piece"], r["corner"][0], r["corner"][1]): r
                                               for r in placed},
                                        lanes=[dict(name=r["piece"], lane=r["lane"], corner=list(r["corner"]),
                                                    turn=r["turn"], dy=r["dy"]) for r in lanes],
                                        hedge=[dict(name=r["piece"], run=r["hedge"], corner=list(r["corner"]),
                                                    turn=r["turn"], dy=r["dy"]) for r in hay_rows]),
                                      indent=1) + "\n",
                        encoding="utf-8", newline="\n")
        DOC.write_text(text, encoding="utf-8", newline="\r\n")
        print("\nwrote %s, %s and %s" % (PLAN.relative_to(HERE).as_posix(), JSON.relative_to(HERE).as_posix(),
                                         DOC.relative_to(HERE).as_posix()))
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
