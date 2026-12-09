#!/usr/bin/env python3
"""Looks for misplaced ground in the Carn Dum country of a saved world.

Two faults were photographed in the Chapter 2 save on 9 December 2026: a wall that read
as if it had been draped over the slope, and plots of a town standing one on top of the
other up to the build ceiling. This reads the blocks back out of the region files and
reports the shapes that make those two faults: columns whose top stands far over the
ground around them, and columns that hold several separate bodies of one block stacked
in the air.

    py -3 -P tools/carn_anomaly_scan.py --world "run/saves/Chapter 2" \
        --box 3500,4700,-8200,-6700
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

SIDE = 32


def region_dir(world, dimension):
    root = pathlib.Path(world)
    namespace, _, name = dimension.partition(":")
    return root / "dimensions" / (namespace or "minecraft") / name / "region"


def columns_of(chunk, base_x, base_z):
    """{x, z: [(y, name), ...]} for every non-air block of one chunk."""
    out = collections.defaultdict(list)
    for section in chunk.get("sections", []):
        states = section.get("block_states")
        if not states:
            continue
        section_y = section.get("Y", 0)
        palette = [gb.state_of(entry)[0] for entry in states.get("palette", [])]
        if not palette:
            continue
        data = states.get("data")
        bits = max(4, (len(palette) - 1).bit_length())
        per_long = 64 // bits
        mask = (1 << bits) - 1
        packed = [value & 0xFFFFFFFFFFFFFFFF for value in data] if data else []
        for index in range(4096):
            x, z, y = index & 15, (index >> 4) & 15, index >> 8
            if packed:
                value = (packed[index // per_long] >> ((index % per_long) * bits)) & mask
            else:
                value = 0
            if value >= len(palette):
                value = 0
            name = palette[value]
            if name.endswith("air"):
                continue
            out[(base_x + x, base_z + z)].append((section_y * 16 + y, name))
    return out


def main():
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--world", required=True)
    parser.add_argument("--dim", default="tolkienmobs:arda")
    parser.add_argument("--box", default="3500,4700,-8200,-6700")
    parser.add_argument("--high", type=int, default=200, help="a top over this is suspect")
    parser.add_argument("--stack", type=int, default=4, help="separate bodies in one column")
    parser.add_argument("--grid", type=int, default=0, help="also print a top-height grid of this step")
    parser.add_argument("--profiles", default="", help="x,z;x,z columns to print in full")
    parser.add_argument("--slice", default="", metavar="X0,X1,Z,Y0,Y1",
                        help="print a vertical section along x at one z")
    args = parser.parse_args()

    x0, x1, z0, z1 = (int(value) for value in args.box.split(","))
    folder = region_dir(args.world, args.dim)
    if not folder.is_dir():
        raise SystemExit("no region folder at %s" % folder)
    window = (x0, x1, z0, z1)

    slab = {}
    tops = {}
    stacks = []
    high = collections.Counter()
    high_cells = collections.defaultdict(list)
    profiles = {}
    wanted = {(4516, -7813), (4408, -7865), (4524, -7832)}
    for pair in filter(None, args.profiles.split(";")):
        px, pz = (int(value) for value in pair.split(","))
        wanted.add((px, pz))
    soft = ("snow", "grass", "leaves", "fern", "flower", "tuft", "vine", "bush")
    columns = 0
    files = 0
    for rx in range((x0 >> 4) >> 5, ((x1 >> 4) >> 5) + 1):
        for rz in range((z0 >> 4) >> 5, ((z1 >> 4) >> 5) + 1):
            path = folder / ("r.%d.%d.mca" % (rx, rz))
            if not path.exists():
                continue
            files += 1
            for local_x, local_z, chunk in gb.read_region(path, window):
                bx = chunk.get("xPos", (rx << 5) + local_x) * 16
                bz = chunk.get("zPos", (rz << 5) + local_z) * 16
                seen = columns_of(chunk, bx, bz)
                for (x, z), cells in seen.items():
                    if not (x0 <= x <= x1 and z0 <= z <= z1):
                        continue
                    columns += 1
                    cells.sort()
                    tops[(x, z)] = cells[-1]
                    if args.slice:
                        for y, name in cells:
                            slab[(x, y, z)] = name
                    if (x, z) in wanted:
                        profiles[(x, z)] = cells
                    # Bodies of stone stacked in the air: a run of solid blocks, a gap, another
                    # run. A house laid on its own roof is exactly this, repeated.
                    bodies = []
                    run = 0
                    last = None
                    for y, name in cells:
                        if last is not None and y != last + 1:
                            if run >= 2:
                                bodies.append((last - run + 1, last))
                            run = 0
                        run += 1
                        last = y
                    if run >= 2:
                        bodies.append((last - run + 1, last))
                    upright = [body for body in bodies if body[1] >= 120]
                    if len(upright) >= args.stack and not any(word in tops[(x, z)][1] for word in soft):
                        stacks.append((x, z, len(upright), upright[0][0], upright[-1][1], tops[(x, z)][1]))
                    top_y, top_name = tops[(x, z)]
                    if top_y >= args.high:
                        high[top_name] += 1
                        high_cells[(x >> 4, z >> 4)].append((x, z, top_y))
            print("read %s" % path.name, flush=True)

    print("\n%d region files, %d columns, %d high tops (y >= %d)"
          % (files, columns, sum(high.values()), args.high))
    for name, count in high.most_common(12):
        print("  %-45s %6d" % (name, count))
    print("\nhigh tops in clusters of touching 16-block cells:")
    left = set(high_cells)
    while left:
        start = left.pop()
        group, edge = {start}, [start]
        while edge:
            cx, cz = edge.pop()
            for dx in (-1, 0, 1):
                for dz in (-1, 0, 1):
                    near = (cx + dx, cz + dz)
                    if near in left:
                        left.remove(near)
                        group.add(near)
                        edge.append(near)
        rows = [row for cell in group for row in high_cells[cell]]
        ys = [row[2] for row in rows]
        names = collections.Counter(tops[(x, z)][1] for x, z, _ in rows)
        print("  x %5d..%5d  z %6d..%6d  %5d columns  top y %d..%d  %s"
              % (min(r[0] for r in rows), max(r[0] for r in rows),
                 min(r[1] for r in rows), max(r[1] for r in rows),
                 len(rows), min(ys), max(ys), names.most_common(3)))
    print("\ncolumns with %d or more separate bodies over y 120: %d" % (args.stack, len(stacks)))
    for row in sorted(stacks, key=lambda r: r[0])[:40]:
        print("  %5d %6d  %2d bodies  y %d..%d  %s" % row)
    if stacks:
        by_block = collections.Counter(row[5] for row in stacks)
        print("  top blocks of stacked columns: %s" % by_block.most_common(6))
    if args.slice:
        sx0, sx1, sz, sy0, sy1 = (int(value) for value in args.slice.split(","))
        legend = {}
        print("\nsection x %d..%d at z %d, y %d..%d" % (sx0, sx1, sz, sy0, sy1))
        for y in range(sy1, sy0 - 1, -1):
            row = []
            for x in range(sx0, sx1 + 1):
                name = slab.get((x, y, sz))
                if name is None:
                    row.append(".")
                    continue
                short = name.split(":")[-1][:18]
                if short not in legend:
                    legend[short] = "#*+=~^%&@!?/abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"[len(legend) % 63]
                row.append(legend[short])
            print("%4d %s" % (y, "".join(row)))
        for short, mark in legend.items():
            print("  %s = %s" % (mark, short))
    if args.grid:
        step = args.grid
        print("\ntop height by %d-block cell (x across, z down):" % step)
        print("      " + "".join("%5d" % gx for gx in range(x0, x1 + 1, step)))
        for gz in range(z0, z1 + 1, step):
            row = []
            for gx in range(x0, x1 + 1, step):
                here = [tops[(x, z)][0] for (x, z) in tops
                        if gx <= x < gx + step and gz <= z < gz + step]
                row.append("%5s" % (max(here) if here else "-"))
            print("%5d " % gz + "".join(row))
    for pos, cells in profiles.items():
        print("\ncolumn %s comes to %d blocks:" % (pos, len(cells)))
        runs = []
        start = prev = None
        for y, name in cells:
            if start is None or (prev is not None and (y != prev + 1 or name != last)):
                if start is not None:
                    runs.append((start, prev, last))
                start, last = y, name
            prev = y
        runs = runs[:40]
        for start, end, name in runs:
            print("  y %4d..%4d  %s" % (start, end, name))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
