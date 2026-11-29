"""The ground under Michel Delving, read out of the drawing instead of the pin.

The plot table (`michel_plots.py`) set every piece on the pin's own ground, 103, because nothing had
been surveyed: the pin is one column, and the town is 384 by 320. This reads the ground the game will
actually stand the town on - `ArdaMap.sample`, the same answer the generator's surface rules start
from, one block to the sample and without the world's warp, which a survey of ground no chunk has
generated cannot have - and gives every plot in the table the ground under its four corners, its box
and its frontage.

    ./gradlew -I tools/sampleprobe.gradle ardaSample \\
        -PprobeArgs="map -232 -2900 151 -2581 1 build/michel-survey.bin" \\
        -x createMinecraftArtifacts
    python tools/michel_survey.py            print the survey and check it
    python tools/michel_survey.py --write    write tools/michel_grounds.json and the doc

The raster's frame is the site's own moved by the pin: the bound is -192..191 by -160..159 blocks
from the pin at -40, 104, -2740, so the probe's window is -232..151 by -2900..-2581, one byte pair to
the column.

A plot's ground is the middle of the ground along the row it opens onto - its frontage, the row a
lane paves - because that is the row its floor meets. A piece with no front in the table (the market
and the well, which stand in paved yards) takes the middle of its own box, and a gate, which is walked
through rather than fronted, takes the middle of its passage. The piece is then set down so the block
it stands on - the one under its doors, one course under the floor course the table records - lands
in the ground's own top course: ``y = ground - stand``, where a piece with no door to read from
stands on its own bottom course. That is the table's own convention, with 103 replaced by a read
height and the door course read as the course it is.

The survey is the drawing alone: no chunk of this site has been generated, so there is no warp, no
surface rule and no feature in what is read here. What it cannot say is what the ground looks like
once it is dressed; what it can say is how far the table's one figure was from the ground, and which
plots the real ground pushes somewhere else.
"""
import argparse
import json
import pathlib
import struct
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import doors as D  # noqa: E402
import michel_plots as P  # noqa: E402

RASTER = HERE / "build/michel-survey.bin"
ARDA = HERE / "src/main/java/com/greatorator/tolkienmobs/world/registration/ArdaMap.java"
JSON = HERE / "tools/michel_grounds.json"
DOC = HERE / "docs/michel-delving-ground.md"

PIN = P.PIN
GROUND = P.GROUND                    # 103: the pin's own column, which the table used for the town
MAGIC = 0x41524441
LAND, RIVER, SHORE, SEA = 1, 2, 4, 8


class Raster:
    """The drawing over the site, as `SampleProbe map` writes it: height, water, flags, country."""

    def __init__(self, path):
        if not path.exists():
            raise SystemExit("no survey raster at %s - run the probe command in this file's "
                             "docstring" % path.relative_to(HERE).as_posix())
        data = path.read_bytes()
        magic, self.wide, self.deep, self.step, self.x0, self.z0 = struct.unpack(">6i", data[:24])
        if magic != MAGIC:
            raise SystemExit("%s is not a survey raster" % path.name)
        self.body = data[24:]
        if len(self.body) != self.wide * self.deep * 6:
            raise SystemExit("%s is %d bytes, and %d x %d x 6 is %d"
                             % (path.name, len(self.body), self.wide, self.deep,
                                self.wide * self.deep * 6))

    def index(self, x, z):
        """The sample for a column, x and z blocks from the pin."""
        column = x + PIN[0] - self.x0
        row = z + PIN[1] - self.z0
        if not (0 <= column < self.wide and 0 <= row < self.deep):
            raise SystemExit("%d, %d is outside the survey window %d..%d by %d..%d"
                             % (x, z, -PIN[0] + self.x0, -PIN[0] + self.x0 + self.wide - 1,
                                -PIN[1] + self.z0, -PIN[1] + self.z0 + self.deep - 1))
        return (row * self.wide + column) * 6

    def at(self, x, z):
        at = self.index(x, z)
        high = self.body[at]
        if high > 127:
            high -= 256
        height = (high << 8) | self.body[at + 1]
        water = (self.body[at + 2] << 8) | self.body[at + 3]
        return dict(height=height, water=water, flags=self.body[at + 4],
                    country=self.body[at + 5])

    def covers(self, box):
        """Whether a box's own corner columns are inside the window."""
        x, z, wide, deep = box
        for column, row in ((x, z), (x + wide - 1, z), (x, z + deep - 1),
                            (x + wide - 1, z + deep - 1)):
            column += PIN[0] - self.x0
            row += PIN[1] - self.z0
            if not (0 <= column < self.wide and 0 <= row < self.deep):
                return False
        return True

    def heights(self, cells):
        return [self.at(x, z)["height"] for x, z in cells]


def middle(values):
    """The middle column of a run of heights, the higher of the two middles for an even count."""
    return sorted(values)[len(values) // 2]


def stats(values):
    ordered = sorted(values)
    return dict(n=len(ordered), low=ordered[0], high=ordered[-1],
                middle=ordered[len(ordered) // 2],
                mean=round(sum(ordered) / float(len(ordered)), 1))


def corners(ground, box):
    """The four corner columns of a box, north-west first and clockwise."""
    x, z, wide, deep = box
    return [ground.at(x, z)["height"], ground.at(x + wide - 1, z)["height"],
            ground.at(x + wide - 1, z + deep - 1)["height"],
            ground.at(x, z + deep - 1)["height"]]


def country_names():
    """`ArdaMap.Country`'s constants in the order the enum declares them, which is how a raster
    names a country: one byte, the ordinal, so the source is the table the byte reads against."""
    text = ARDA.read_text(encoding="utf-8")
    start = text.index("public enum Country {")
    names = []
    for line in text[start:].splitlines()[1:]:
        stripped = line.strip()
        if stripped.startswith("}"):
            break
        if stripped and stripped[0].isupper() and "(" in stripped:
            names.append(stripped.split("(")[0].strip().rstrip(","))
    if not names:
        raise SystemExit("no countries read out of %s" % ARDA.name)
    return names


def countries(ground, box):
    """Which countries the drawing puts over a box, and how many columns of each."""
    names = country_names()
    seen = {}
    for x, z in P.cells_of(box):
        sample = ground.at(x, z)
        name = names[sample["country"]] if sample["country"] < len(names) \
            else "country %d" % sample["country"]
        seen[name] = seen.get(name, 0) + 1
    return seen


def threshold(row, box, cells, size, lower):
    """Where a door's walk reaches the site's ground, or None when a wall stops it inside the box."""
    facing = P.rotate_dir(row["rot"], D.decide(cells, size, lower)[0])
    dx, dz = P.DIRS[facing]
    world = P.rotate_point(row["rot"], size, lower[0], lower[2])
    x, z = box[0] + world[0] + dx, box[1] + world[1] + dz
    while P.inside(box, x, z):
        local = P.unrotate(row["rot"], size, x - box[0], z - box[1])
        if not D.open_at(cells, (local[0], lower[1], local[1])):
            return None, facing
        x, z = x + dx, z + dz
    return (x, z), facing


def doors_of(ground, row, box, size, cells, datum):
    """Every doorway: what it opens on, and the ground a hobbit steps onto outside it."""
    out = []
    for lower, upper, _, _ in D.doors(cells):
        if upper is None:
            continue
        world = P.rotate_point(row["rot"], size, lower[0], lower[2])
        door = (box[0] + world[0], lower[1], box[1] + world[1])
        at, facing = threshold(row, box, cells, size, lower)
        if at is None:
            out.append(dict(local=list(lower), world=list(door), facing=facing,
                            opens="inside", ground=None, step=None))
            continue
        height = ground.at(at[0], at[1])["height"]
        out.append(dict(local=list(lower), world=list(door), facing=facing, opens="site",
                        at=list(at), ground=height, step=height - datum))
    return out


def solid_plots(ground):
    """Every solid instance of the table - houses, gates, hedge tiles and piers - surveyed."""
    out = []
    for row in P.HOUSES:
        size, cells = P.template(row["piece"])
        box = P.rect(row["corner"], size, row["rot"])
        box_read = stats(ground.heights(P.cells_of(box)))
        line = P.front_cells(box, row["front"]) if row["front"] else None
        front_read = stats(ground.heights(line)) if line else None
        datum = front_read["middle"] if front_read else box_read["middle"]
        out.append(dict(piece=row["piece"], kind="house", corner=list(row["corner"]),
                        rot=row["rot"], floor=row["floor"], front=row["front"],
                        box=list(box), size=list(size), box_ground=box_read,
                        frontage=front_read, ground=datum, y=datum - P.stands_on(row),
                        push=datum - GROUND, corners=corners(ground, box),
                        doors=doors_of(ground, row, box, size, cells, datum)))
    for row in P.GATES:
        size, _ = P.template("hedge_gate")
        box = P.rect(row["corner"], size, row["rot"])
        box_read = stats(ground.heights(P.cells_of(box)))
        out.append(dict(piece="hedge_gate", kind="gate", corner=list(row["corner"]),
                        rot=row["rot"], floor=0, front=row["front"], box=list(box),
                        size=list(size), box_ground=box_read, frontage=None,
                        ground=box_read["middle"], y=box_read["middle"] - P.stands_on(row),
                        push=box_read["middle"] - GROUND, corners=corners(ground, box),
                        doors=[]))
    phase = 0
    for axis, rot, corner, count in P.HEDGE_RUNS:
        for i in range(count):
            tpl = P.HEDGE_CYCLE[(phase + i) % len(P.HEDGE_CYCLE)]
            size, _ = P.template(tpl)
            at = (corner[0] + i * 16, corner[1]) if axis == "x" \
                else (corner[0], corner[1] + i * 16)
            box = P.rect(at, size, rot)
            box_read = stats(ground.heights(P.cells_of(box)))
            out.append(dict(piece=tpl, kind="hedge", corner=list(at), rot=rot, floor=0,
                            front=None, box=list(box), size=list(size),
                            box_ground=box_read, frontage=None,
                            ground=box_read["middle"], y=box_read["middle"] - P.stands_on(row),
                            push=box_read["middle"] - GROUND, corners=corners(ground, box),
                            doors=[]))
        phase += count
    for corner in P.PIERS:
        size, _ = P.template("hedge_wall_5")
        box = P.rect(corner, size, 0)
        box_read = stats(ground.heights(P.cells_of(box)))
        out.append(dict(piece="hedge_wall_5", kind="hedge", corner=list(corner), rot=0,
                        floor=0, front=None, box=list(box), size=list(size),
                        box_ground=box_read, frontage=None, ground=box_read["middle"],
                        y=box_read["middle"] - P.stands_on(row), push=box_read["middle"] - GROUND,
                        corners=corners(ground, box), doors=[]))
    return out


def road_plots(ground):
    """Every road tile, surveyed on its own: a lane on a slope is a stair of ten-block treads."""
    out = []
    for tile in P.road_rows():
        box = tile["box"]
        size, _ = P.template(tile["template"])
        box_read = stats(ground.heights(P.cells_of(box)))
        out.append(dict(piece=tile["template"], kind="road", lane=tile["lane"],
                        corner=list(tile["corner"]), rot=tile["rot"], floor=0, front=None,
                        box=list(box), size=list(size), box_ground=box_read,
                        frontage=None, ground=box_read["middle"],
                        y=box_read["middle"] - P.stands_on(tile),
                        push=box_read["middle"] - GROUND, corners=corners(ground, box),
                        doors=[], odd=tile.get("odd")))
    return out


def lane_read(ground, lane_name, tiles):
    """A lane's ground: its ends, its fall, and the steps its tiles make."""
    lane = P.LANE[lane_name]
    box_read = stats(ground.heights(P.cells_of(lane)))
    mine = [t for t in tiles if t["lane"] == lane_name]
    along = sorted(mine, key=(lambda t: t["corner"][0]) if lane[2] >= lane[3]
                   else (lambda t: t["corner"][1]))
    steps = [along[i + 1]["y"] - along[i]["y"] for i in range(len(along) - 1)]
    return dict(name=lane_name, box=list(lane), ground=box_read,
                ends=[ground.at(lane[0], lane[1])["height"],
                      ground.at(lane[0] + lane[2] - 1, lane[1] + lane[3] - 1)["height"]],
                tiles=len(mine), low=min(t["y"] for t in mine),
                high=max(t["y"] for t in mine),
                steps=steps, biggest=max([abs(s) for s in steps] or [0]))


def hedge_runs(surveyed):
    """The bound's eight runs, each tile in the order it is laid."""
    by_key = dict(((r["piece"], tuple(r["corner"])), r) for r in surveyed)
    out = []
    phase = 0
    for axis, rot, corner, count in P.HEDGE_RUNS:
        tiles = []
        for i in range(count):
            tpl = P.HEDGE_CYCLE[(phase + i) % len(P.HEDGE_CYCLE)]
            at = (corner[0] + i * 16, corner[1]) if axis == "x" \
                else (corner[0], corner[1] + i * 16)
            tiles.append(by_key[(tpl, at)])
        steps = [tiles[i + 1]["y"] - tiles[i]["y"] for i in range(len(tiles) - 1)]
        out.append(dict(axis=axis, rot=rot, corner=list(corner), tiles=tiles,
                        low=min(t["y"] for t in tiles), high=max(t["y"] for t in tiles),
                        biggest=max([abs(s) for s in steps] or [0])))
        phase += count
    return out


def mill_pond(ground, surveyed):
    """The mill's pond against the ground: its surface is the piece's own lowest water course."""
    row = [r for r in surveyed if r["piece"] == "mill"][0]
    size, cells = P.template("mill")
    box = row["box"]
    water = [(pos, s) for pos, s in cells.items() if "water" in s[0]]
    surface = min(pos[1] for pos, _ in water)
    pond = sorted({(box[0] + P.rotate_point(row["rot"], size, pos[0], pos[2])[0],
                    box[1] + P.rotate_point(row["rot"], size, pos[0], pos[2])[1])
                   for pos, _ in water if pos[1] == surface})
    read = stats(ground.heights(pond))
    water_y = row["y"] + surface
    top = {}
    for (x, y, z), _ in cells.items():
        if y > top.get((x, z), -999):
            top[(x, z)] = y
    plate = [v for v in top.values() if v < row["floor"]]
    race = sorted({(pos[1], pos[0], pos[2]) for pos, _ in water if pos[1] > surface})
    return dict(box=box, corner=row["corner"], ground=row["ground"], y=row["y"],
                floor=row["floor"], surface_course=surface, water=water_y,
                pond=[[min(x for x, _ in pond), min(z for _, z in pond)],
                      [max(x for x, _ in pond), max(z for _, z in pond)]],
                pond_columns=len(pond), pond_ground=read,
                cut=read["middle"] - water_y, deepest=read["high"] - water_y,
                shallowest=read["low"] - water_y,
                drawn_water=min(ground.at(x, z)["water"] for x, z in pond),
                plate_columns=len(plate), plate_deep=max(plate) if plate else None,
                race_cells=len(race), race_top=max(c[0] for c in race) if race else None,
                race_x=sorted({c[1] for c in race}))


def town_hole_bank(ground, surveyed):
    """The Town Hole's hill against the ground: where its foot is buried and where it is a seam."""
    row = [r for r in surveyed if r["piece"] == "town_hole"][0]
    size, cells = P.template("town_hole")
    box = row["box"]
    top = {}
    for (x, y, z), _ in cells.items():
        if y > top.get((x, z), -999):
            top[(x, z)] = y
    per_column = []
    for (lx, lz), course in top.items():
        world = P.rotate_point(row["rot"], size, lx, lz)
        x, z = box[0] + world[0], box[1] + world[1]
        per_column.append((x, z, row["y"] + course, ground.at(x, z)["height"]))
    edge = [(x, z, mine, theirs) for x, z, mine, theirs in per_column
            if x in (box[0], box[0] + box[2] - 1) or z in (box[1], box[1] + box[3] - 1)]
    over = [mine - theirs for _, _, mine, theirs in edge if mine > theirs]
    under = [theirs - mine for _, _, mine, theirs in edge if mine < theirs]
    west = [(z, mine, theirs) for x, z, mine, theirs in per_column if x == box[0]]
    lane = [ground.at(box[0] - 1, z)["height"] for z in range(box[1], box[1] + box[3])]
    crown = max(per_column, key=lambda c: c[2])
    return dict(box=box, corner=row["corner"], ground=row["ground"], y=row["y"],
                floor=row["floor"], crown=crown[2], crown_at=[crown[0], crown[1]],
                box_ground=row["box_ground"],
                edge_columns=len(edge), edge_over=len(over), edge_worst=max(over or [0]),
                edge_under=len(under), edge_buried=max(under or [0]),
                west_low=min(m for _, m, _ in west), west_high=max(m for _, m, _ in west),
                west_face=[min(m - t for _, m, t in west), max(m - t for _, m, t in west)],
                lane=stats(lane),
                over_ground=sum(1 for _, _, mine, theirs in per_column if mine > theirs + 1),
                buried=sum(1 for _, _, mine, theirs in per_column if mine < theirs))


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--write", action="store_true",
                        help="write %s and %s" % (JSON.name, DOC.relative_to(HERE).as_posix()))
    args = parser.parse_args(argv[1:])

    ground = Raster(RASTER)
    problems = []
    notes = []

    if ground.step != 1:
        problems.append("the raster is %d blocks to the sample, and the survey is one" % ground.step)

    # --- the window, and the site as a whole ---------------------------------------------------
    planned = road_plots(ground)
    surveyed = solid_plots(ground)
    houses = [r for r in surveyed if r["kind"] == "house"]
    gates = [r for r in surveyed if r["kind"] == "gate"]
    hedge = [r for r in surveyed if r["kind"] == "hedge"]

    site = stats(ground.heights(P.cells_of(P.BOUND)))
    bound_corners = corners(ground, P.BOUND)
    flags = {}
    for x, z in P.cells_of(P.BOUND):
        sample = ground.at(x, z)
        for name, bit in (("land", LAND), ("river", RIVER), ("shore", SHORE), ("sea", SEA)):
            if sample["flags"] & bit:
                flags[name] = flags.get(name, 0) + 1
    site_countries = countries(ground, P.BOUND)
    site["corners"] = bound_corners
    site["countries"] = site_countries
    site["flags"] = flags
    site["water"] = stats([ground.at(x, z)["water"] for x, z in P.cells_of(P.BOUND)])["middle"]

    if "river" in flags or "shore" in flags or "sea" in flags:
        problems.append("the site is not all dry land: %s" % ", ".join(
            "%s %d" % (k, v) for k, v in sorted(flags.items()) if k != "land"))

    for row in surveyed + planned:
        if not ground.covers(row["box"]):
            problems.append("%s at %d, %d runs out of the survey window"
                            % (row["piece"], row["corner"][0], row["corner"][1]))

    # --- the ground and the floor course --------------------------------------------------------
    for row in surveyed + planned:
        if row["y"] != row["ground"] - P.stands_on(row):
            problems.append("%s at %d, %d: y %d is not ground %d less stand %d"
                            % (row["piece"], row["corner"][0], row["corner"][1], row["y"],
                               row["ground"], P.stands_on(row)))
        low, high = row["box_ground"]["low"], row["box_ground"]["high"]
        if not low - 2 <= row["ground"] <= high + 2:
            problems.append("%s at %d, %d: ground %d is outside its box's %d..%d"
                            % (row["piece"], row["corner"][0], row["corner"][1], row["ground"],
                               low, high))

    for row in houses:
        if not row["frontage"]:
            continue
        span = row["frontage"]["high"] - row["frontage"]["low"]
        if span > 3:
            notes.append("%s's %s frontage falls %d blocks (%d..%d), so the lane along it is a "
                         "graded run, not a flat one"
                         % (row["piece"], row["front"], span, row["frontage"]["low"],
                            row["frontage"]["high"]))
        steps = [d["step"] for d in row["doors"] if d["step"] is not None]
        if steps and max(abs(s) for s in steps) > 1:
            worst = max(row["doors"], key=lambda d: abs(d["step"] or 0))
            notes.append("%s: the ground outside a door is %+d from the plot's own, at %s"
                         % (row["piece"], worst["step"], worst["world"]))

    lanes = [lane_read(ground, name, planned) for name, _, _ in P.LANES]
    for lane in lanes:
        if lane["biggest"] > 2:
            notes.append("%s steps %d blocks between tiles, so it is graded in its tiles"
                         % (lane["name"], lane["biggest"]))
    runs = hedge_runs(surveyed)
    for run in runs:
        if run["biggest"] > 2:
            notes.append("the hedge run from %d, %d steps %d blocks between tiles"
                         % (run["corner"][0], run["corner"][1], run["biggest"]))

    # --- the mill's pond and the Town Hole's bank ----------------------------------------------
    pond = mill_pond(ground, surveyed)
    if pond["water"] > pond["pond_ground"]["low"]:
        problems.append("the mill's pond would stand at %d, over ground as low as %d"
                        % (pond["water"], pond["pond_ground"]["low"]))
    bank = town_hole_bank(ground, surveyed)

    # --- what the ground did -------------------------------------------------------------------
    plots = houses + gates
    moved = [r for r in plots if r["push"] != 0]
    kept = [r for r in plots if r["push"] == 0]
    down = [r for r in moved if r["push"] < 0]
    up = [r for r in moved if r["push"] > 0]

    # --- the survey file -----------------------------------------------------------------------
    pieces = {}
    for row in surveyed + planned:
        key = "%s@%d,%d" % (row["piece"], row["corner"][0], row["corner"][1])
        pieces[key] = row
    grounds = dict(pin=list(PIN), pin_ground=GROUND, site=site, pieces=pieces,
                   lanes=dict((lane["name"], lane) for lane in lanes), mill=pond,
                   town_hole=bank)

    # --- the doc -------------------------------------------------------------------------------
    def human(push):
        return "same" if push == 0 else "%+d" % push

    out = []

    def add(line=""):
        out.append(line + "\n")

    add("# The ground under Michel Delving")
    add()
    add("What the drawing puts under the town, read off the game's own map with no world: "
        "`ArdaMap.sample` at every block of the 384 by 320 site, one column to the sample, from "
        "`tools/sampleprobe.gradle`'s raster. Coordinates are blocks from the pin at %d, 104, %d, "
        "x east and z south. The pin's own column stands at %d; the site is not one column, and "
        "that is what this survey is for." % (PIN[0], PIN[1], ground.at(0, 0)["height"]))
    add()
    add("The raster is written with `map -232 -2900 151 -2581 1 build/michel-survey.bin` - the "
        "bound moved by the pin - and read back by `tools/michel_survey.py`, whose `--write` also "
        "writes `tools/michel_grounds.json`. The plot table reads its y values from that file.")
    add()
    add("## The site")
    add()
    add("| | blocks |")
    add("| --- | --- |")
    add("| ground | %d at the lowest, %d at the highest, %d at the middle, %.1f on average |"
        % (site["low"], site["high"], site["middle"], site["mean"]))
    add("| the bound's corners | %d north-west, %d north-east, %d south-east, %d south-west |"
        % (bound_corners[0], bound_corners[1], bound_corners[2], bound_corners[3]))
    add("| fall across the site | %d blocks |" % (site["high"] - site["low"]))
    add("| countries | %s |" % ", ".join("%s %d%%" % (k, round(100.0 * v /
                                                              (P.BOUND[2] * P.BOUND[3])))
                                         for k, v in sorted(site_countries.items())))
    add("| the Shire's drawn cells | 8..11 by 19..21, whose northern edge is %d blocks south of "
        "the site's southern edge |" % (-512 - (PIN[1] + P.BOUND[1] + P.BOUND[3])))
    add("| water | no river, shore or sea in the bound; the drawn waterline is %d |"
        % site["water"])
    add()
    add("**The town stands on a slope, not a plate**: %d blocks from the north-west corner of the "
        "bound to the south-east one. The pin's 103 is one column of it, and that column happens "
        "to stand at the town's middle height - which is why it read plausibly and was wrong."
        % (bound_corners[0] - bound_corners[2]))
    add()
    shire = -512 - (PIN[1] + P.BOUND[1] + P.BOUND[3])
    add("**The drawing reads the whole site as Eriador, not the Shire.** The Shire's own cells are "
        "8 to 11 by 19 to 21, and their northern edge is at z -512 - %d blocks south of this "
        "site's southern edge. Hobbiton's pin at 866, -2917 falls in the same row of cells, so this "
        "is the drawing's own state and not a Michel Delving mistake; but the ground here answers "
        "with Eriador's biome, and a town that should be Shire ground needs the drawing moved, not "
        "the pin." % shire)
    add()
    add("## What the ground did to the table")
    add()
    add("The plot table's y was the pin's ground, 103, less the piece's floor course. It is now the "
        "middle of the ground along the row the piece opens onto - its frontage, the row a lane "
        "paves - less the course of the block the piece stands on: that block is set into the "
        "ground's own top course, which stands the floor's surface level with the lane. The table's "
        "floor course is the course its doors stand at, one above that block, so y is the ground "
        "less the door course plus one. A piece with no front in the table (the market and the "
        "well, in paved yards) takes the middle of its own box, and a gate, which is walked "
        "through, the middle of its passage.")
    add()
    add("| piece | corner (x, z) | rot | floor | corners nw/ne/se/sw | box ground | frontage | "
        "ground | y | vs 103 |")
    add("| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |")
    for row in plots:
        front = row["frontage"]
        add("| %s | %d, %d | %d | %d | %d/%d/%d/%d | %d..%d | %s | %d | %d | %s |"
            % (row["piece"], row["corner"][0], row["corner"][1], row["rot"], row["floor"],
               row["corners"][0], row["corners"][1], row["corners"][2], row["corners"][3],
               row["box_ground"]["low"], row["box_ground"]["high"],
               ("%d..%d" % (front["low"], front["high"])) if front else "-",
               row["ground"], row["y"], human(row["push"])))
    add()
    add("**%d of the %d houses and gates move**: %d down and %d up. %s stay on the pin's column. "
        "The three the ground pushes furthest are %s. The Town Hole keeps 103 because its "
        "frontage's middle is the pin's own height, but its box runs %d to %d, so its hill's foot "
        "has four blocks of ground to deal with under it."
        % (len(moved), len(plots), len(down), len(up),
           " and ".join("%s at %d, %d" % (r["piece"], r["corner"][0], r["corner"][1])
                        for r in kept) or "no plot does",
           ", ".join("%s at %d, %d by %d" % (r["piece"], r["corner"][0], r["corner"][1],
                                             -r["push"])
                     for r in sorted(moved, key=lambda r: r["push"])[:3]),
           [r for r in plots if r["piece"] == "town_hole"][0]["box_ground"]["low"],
           [r for r in plots if r["piece"] == "town_hole"][0]["box_ground"]["high"]))
    add()
    add("## The lanes")
    add()
    add("| lane | ground | ends (nw / se) | tiles | y | worst step |")
    add("| --- | --- | --- | --- | --- | --- |")
    for lane in lanes:
        add("| %s | %d..%d, middle %d | %d and %d | %d | %d..%d | %s |"
            % (lane["name"], lane["ground"]["low"], lane["ground"]["high"],
               lane["ground"]["middle"], lane["ends"][0], lane["ends"][1], lane["tiles"],
               lane["low"], lane["high"],
               ("%+d" % max(lane["steps"], key=abs)) if lane["steps"] else "-"))
    add()
    add("A lane's tiles are each set on their own ground, so a lane is a stair of ten-block treads "
        "rather than one flat run. The Cross loses %d blocks between the north gate and the south, "
        "and no lane's worst step is more than %d."
        % (lanes[2]["ends"][0] - lanes[3]["ends"][1], max(l["biggest"] for l in lanes)))
    add()
    add("## The hedge")
    add()
    add("| run | corner (x, z) | tiles | y | worst step |")
    add("| --- | --- | --- | --- | --- |")
    for run in runs:
        add("| %s | %d, %d | %d | %d..%d | %d |"
            % ("along x" if run["axis"] == "x" else "along z", run["corner"][0],
               run["corner"][1], len(run["tiles"]), run["low"], run["high"], run["biggest"]))
    add()
    piers = [r for r in hedge if r["piece"] == "hedge_wall_5"]
    add("The twelve piers and corner blocks are surveyed with the tiles: `hedge_wall_5` reads %d..%d "
        "across its twelve, so the bound's own corners are %d blocks apart in height. The ring is "
        "laid a tile at a time, each on its own ground, which is what the five-block depth of the "
        "tiles is for."
        % (min(r["y"] for r in piers), max(r["y"] for r in piers),
           max(r["y"] for r in piers) - min(r["y"] for r in piers)))
    add()
    add("## The mill's pond")
    add()
    add("| | blocks |")
    add("| --- | --- |")
    add("| the mill's y (standing block course 4, doors 5) | %d |" % pond["y"])
    add("| the pond's surface, template course %d | %d |" % (pond["surface_course"],
                                                              pond["water"]))
    add("| ground over the pond | %d..%d, middle %d |" % (pond["pond_ground"]["low"],
                                                         pond["pond_ground"]["high"],
                                                         pond["pond_ground"]["middle"]))
    add("| cut to the water | %d at the middle, %d at the deepest column |"
        % (pond["cut"], pond["deepest"]))
    add("| the piece's plate below its floor | %d columns, down to course %d |"
        % (pond["plate_columns"], pond["plate_deep"]))
    add("| drawn water under the pond | %d |" % pond["drawn_water"])
    add()
    add("**The pond does not meet the ground, and the piece says so itself.** Its water is the "
        "mill's lowest course, the yard round it is grass and dirt on courses 0 to 4, and the "
        "table sets the mill so the block under its floor (course 4) is the ground's own top "
        "course: the whole plate - %d columns, the pond included - is under the site by up to four "
        "courses. Cutting the basin to the water is a %d-block hole over the pond's %d columns; "
        "cutting the plate as well is a four-block cut at its deepest over the whole 29 by 28. "
        "The other reading is the piece's own ground: set course 0 on the site (y %d) and the "
        "yard and pond are on the ground, the mill's floor stands four over it, and its doors at "
        "course 5 are four steps up. That is a question for the mill's own piece, not the site; "
        "the survey's part is that the pond cannot be laid at y %d without a cut."
        % (pond["plate_columns"], pond["cut"], pond["pond_columns"],
           pond["pond_ground"]["middle"], pond["water"]))
    add()
    add("The %d water cells standing above the pond - template courses 1 to %d, at local x %s - "
        "are the mill's own race, not the drawing: the drawn waterline under the pond is %d."
        % (pond["race_cells"], pond["race_top"],
           ", ".join(str(x) for x in pond["race_x"]), pond["drawn_water"]))
    add()
    add("## The Town Hole's bank")
    add()
    add("| | blocks |")
    add("| --- | --- |")
    add("| the Town Hole's y (standing block course 8, doors 9) | %d |" % bank["y"])
    add("| its hill's crown, at %d, %d | %d |" % (bank["crown_at"][0], bank["crown_at"][1],
                                                  bank["crown"]))
    add("| its west face's top | %d..%d, against the lane's middle %d |"
        % (bank["west_low"], bank["west_high"], bank["lane"]["middle"]))
    add("| the west face against the ground under it | %d..%d |"
        % (bank["west_face"][0], bank["west_face"][1]))
    add("| the lane under the face | %d..%d, middle %d |" % (bank["lane"]["low"],
                                                              bank["lane"]["high"],
                                                              bank["lane"]["middle"]))
    add("| the box's edge | %d columns: %d over the ground by %d, %d under it by %d |"
        % (bank["edge_columns"], bank["edge_over"], bank["edge_worst"],
           bank["edge_under"], bank["edge_buried"]))
    add("| the hill against the ground | %d columns over it, %d under it |"
        % (bank["over_ground"], bank["buried"]))
    add()
    add("**The bank is carried, not found.** The drawing under the 55 by 60 plot is %d to %d, and "
        "the piece's hill rises to %d, %d over the lane's middle. So the Town Hole stands as a "
        "mound with a lane cut into its west face, and what the ground does is take its foot: the "
        "west face's top runs %d to %d against the ground beneath it, so the lane covers its foot "
        "for part of the run and the bank shows %d blocks at its highest. %d of the box's edge "
        "columns stand over the ground by up to %d, and %d are buried by up to %d: those are the "
        "seams the assembly has to dress."
        % (bank["box_ground"]["low"], bank["box_ground"]["high"], bank["crown"],
           bank["crown"] - bank["lane"]["middle"], bank["west_face"][0], bank["west_face"][1],
           max(0, bank["west_face"][1]), bank["edge_over"], bank["edge_worst"],
           bank["edge_under"], bank["edge_buried"]))
    add()
    add("## What the checks found")
    add()
    if problems:
        add("**Failing:**")
        add()
        for p in problems:
            add("- %s" % p)
    else:
        add("- **Every plot is on the survey's ground**: %d solid instances and %d road tiles, all "
            "inside the window, all dry land, and every y is its ground less its floor course."
            % (len(surveyed), len(planned)))
        add("- **The site is all dry land**: no river, shore or sea column anywhere in the bound, "
            "and the drawn waterline is %d - the mill's pond is dug, not drawn." % site["water"])
        add("- **Every plot's ground lies inside its own box's range**, give or take two, so no "
            "plot is set on a height its footprint does not reach.")
    if notes:
        add()
        add("**What the ground makes the assembly do:**")
        add()
        for note in notes:
            add("- %s." % note)
    add()
    add("**Not seen in a world:** this is the drawing read off-game, through the same `ArdaMap` "
        "the generator starts from but with no warp and no dress, so it is the ground the site "
        "will stand on only as nearly as the drawing can say. No chunk of it has been generated, "
        "nothing has been placed, and no block of the town has been walked.")

    text = "".join(out)

    # --- stdout ---------------------------------------------------------------------------------
    print("=== THE SITE")
    print("  ground %d..%d, middle %d, mean %.1f, fall %d; corners nw/ne/se/sw %s"
          % (site["low"], site["high"], site["middle"], site["mean"],
             site["high"] - site["low"], bound_corners))
    print("  countries %s; water %d; flags %s"
          % (", ".join(sorted(site_countries)), site["water"], sorted(flags)))
    print("  note: the drawing reads the site as %s, not the Shire; the Shire's cells begin %d "
          "blocks south" % (", ".join(sorted(site_countries)),
                             -512 - (PIN[1] + P.BOUND[1] + P.BOUND[3])))
    print("\n=== HOUSES AND GATES (ground -> y = ground - stand; vs the pin's %d)" % GROUND)
    for row in plots:
        front = row["frontage"]
        print("  %-13s %5d,%-6d rot %3d floor %d  corners %s  box %3d..%3d  front %-9s "
              "ground %3d  y %2d  %s"
              % (row["piece"], row["corner"][0], row["corner"][1], row["rot"], row["floor"],
                 row["corners"], row["box_ground"]["low"], row["box_ground"]["high"],
                 ("%d..%d" % (front["low"], front["high"])) if front else "-",
                 row["ground"], row["y"], human(row["push"])))
    print("\n=== LANES")
    for lane in lanes:
        print("  %-20s ground %3d..%3d mid %3d  ends %3d/%3d  tiles %2d  y %3d..%3d  "
              "worst step %d" % (lane["name"], lane["ground"]["low"], lane["ground"]["high"],
                                 lane["ground"]["middle"], lane["ends"][0], lane["ends"][1],
                                 lane["tiles"], lane["low"], lane["high"], lane["biggest"]))
    print("\n=== THE HEDGE: %d tiles, y %d..%d, worst step %d"
          % (len(hedge), min(r["y"] for r in hedge), max(r["y"] for r in hedge),
             max(r["biggest"] for r in runs)))
    print("\n=== THE MILL'S POND: water %d, ground %d..%d mid %d, cut %d (deepest %d), "
          "plate %d columns down to %d"
          % (pond["water"], pond["pond_ground"]["low"], pond["pond_ground"]["high"],
             pond["pond_ground"]["middle"], pond["cut"], pond["deepest"],
             pond["plate_columns"], pond["plate_deep"]))
    print("\n=== THE TOWN HOLE'S BANK: crown %d, west face %d..%d, lane %d..%d mid %d, "
          "edge over %d/%d worst %d, buried %d"
          % (bank["crown"], bank["west_low"], bank["west_high"], bank["lane"]["low"],
             bank["lane"]["high"], bank["lane"]["middle"], bank["edge_over"],
             bank["edge_columns"], bank["edge_worst"], bank["buried"]))
    print("\n=== CHECKS")
    print("  solid instances %d, road tiles %d, moved houses/gates %d of %d"
          % (len(surveyed), len(planned), len(moved), len(plots)))
    if problems:
        print("  FAILING:")
        for p in problems:
            print("   - " + p)
    else:
        print("  all clear")
    for note in notes:
        print("  note: " + note)

    if args.write:
        JSON.write_text(json.dumps(grounds, indent=1) + "\n", encoding="utf-8", newline="\n")
        DOC.write_text(text, encoding="utf-8", newline="\r\n")
        print("\nwrote %s and %s" % (JSON.relative_to(HERE).as_posix(),
                                     DOC.relative_to(HERE).as_posix()))
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
