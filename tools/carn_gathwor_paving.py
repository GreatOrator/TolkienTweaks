#!/usr/bin/env python3
"""Writes Gath Wor's six paved court templates: one flat paving course per court.

    python tools/carn_gathwor_paving.py           # write them and read them back

Each court is one rectangle from the plan's own list (`carn_gathwor_plan.COURTS`): the hold's
forecourt, the forecourt's neck, the gate court, the gate approach, the bank lane's mouth and the
north yard. Each template is one course (y 0) of the mod's own stone, as the road tiles use:
`cobbled_mountain_stone` with a one-cell border of `smooth_mountain_stone`. The names start
with `carn_road_` (`carn_road_court_*`) so `Sites.lots` lays them as street pieces: deck at 137
over the flat 136, the same deck the road pieces stand on. Nothing here is placed in a world.

It writes into src/main/resources/data/tolkienmobs/structure/carndum/ and reads every file back.
"""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_gathwor_plan as plan  # noqa: E402
import grab_build as gb  # noqa: E402

STRUCTURES = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
COBBLE = "tolkienmobs:cobbled_mountain_stone"
DRAIN = "tolkienmobs:smooth_mountain_stone"


def draw(wide, deep):
    """One course of paving: a drain border round a cobbled field."""
    blocks = {}
    for z in range(deep):
        for x in range(wide):
            edge = x in (0, wide - 1) or z in (0, deep - 1)
            blocks[(x, 0, z)] = (DRAIN if edge else COBBLE, ())
    return blocks


def write(stem, wide, deep):
    path = STRUCTURES / (stem + ".nbt")
    size = (wide, 1, deep)
    blocks = draw(wide, deep)
    gb.write_tile(blocks, (0, 0, 0), [wide, 1, deep], path, False)
    root = gb.read_nbt(path.read_bytes())
    if tuple(int(v) for v in root["size"]) != size:
        raise SystemExit("%s came back as %s, not %s" % (path.name, tuple(int(v) for v in root["size"]), size))
    palette = [gb.state_of(entry) for entry in root["palette"]]
    back = {}
    for block in root["blocks"]:
        x, y, z = (int(v) for v in block["pos"])
        back[(x, y, z)] = palette[int(block["state"])]
    if back != blocks:
        raise SystemExit("%s came back different from the draw" % path.name)
    if len(back) != wide * deep:
        raise SystemExit("%s holds %d cells, not %d" % (path.name, len(back), wide * deep))
    return path


def main():
    wrote = 0
    for label, stem, west, east, north, south in plan.COURTS:
        wide, deep = east - west + 1, south - north + 1
        path = write(stem, wide, deep)
        print("%-38s %3d by %2d, %5d cells  (%s)" % (path.name, wide, deep, wide * deep, label))
        wrote += 1
    print("wrote %d paving templates in %s" % (wrote, STRUCTURES.relative_to(ROOT)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
