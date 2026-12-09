#!/usr/bin/env python3
"""Scans a whole saved world for ground that stands in stacks.

A building laid again on its own roof leaves a column of separate bodies of the same
block: house, dirt plinth, house, dirt plinth, up to the build ceiling. Natural ground is
one body from bedrock to the surface. This reads every chunk of a dimension and reports
the 64-block cells that hold columns of six or more separate bodies above y 120, and the
cells whose ground stands higher than any natural ground should.

    py -3 -P tools/world_anomaly_scan.py --world "run/saves/Chapter 2" --dim tolkienmobs:arda
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb

SOFT = ("snow", "leaves", "grass_block", "short_grass", "fern", "flower", "tuft", "vine", "bush")


def region_dir(world, dimension):
    root = pathlib.Path(world)
    namespace, _, name = dimension.partition(":")
    return root / "dimensions" / (namespace or "minecraft") / name / "region"


def columns_of(chunk, base_x, base_z):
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
    parser.add_argument("--bodies", type=int, default=6)
    parser.add_argument("--floor", type=int, default=120)
    parser.add_argument("--shard", default="0/1", help="N/M: scan every Mth file, starting at N")
    args = parser.parse_args()
    shard, shards = (int(value) for value in args.shard.split("/"))

    folder = region_dir(args.world, args.dim)
    if not folder.is_dir():
        raise SystemExit("no region folder at %s" % folder)
    cells = collections.defaultdict(lambda: [None, None, None, None, 0, collections.Counter()])
    columns = 0
    chunks = 0
    paths = sorted(folder.glob("r.*.mca"))
    for path in paths[shard::shards]:
        rx, rz = int(path.name.split(".")[1]), int(path.name.split(".")[2])
        for local_x, local_z, chunk in gb.read_region(path):
            chunks += 1
            bx = chunk.get("xPos", (rx << 5) + local_x) * 16
            bz = chunk.get("zPos", (rz << 5) + local_z) * 16
            for (x, z), cells_here in columns_of(chunk, bx, bz).items():
                columns += 1
                cells_here.sort()
                bodies = 0
                run = 0
                last = None
                for y, name in cells_here:
                    if last is not None and y != last + 1:
                        if run >= 2 and last >= args.floor:
                            bodies += 1
                        run = 0
                    run += 1
                    last = y
                if run >= 2 and last >= args.floor:
                    bodies += 1
                top_y, top_name = cells_here[-1]
                if bodies < args.bodies and top_y < 250:
                    continue
                if any(word in top_name for word in SOFT):
                    continue
                cell = cells[(x >> 6, z >> 6)]
                cell[0] = x if cell[0] is None else min(cell[0], x)
                cell[1] = x if cell[1] is None else max(cell[1], x)
                cell[2] = z if cell[2] is None else min(cell[2], z)
                cell[3] = z if cell[3] is None else max(cell[3], z)
                cell[4] = max(cell[4], bodies)
                cell[5][top_name] += 1
        if chunks % 5000 < 1100:
            print("read %s: %d chunks, %d columns" % (path.name, chunks, columns), flush=True)

    print("\n%d chunks, %d columns; %d cells hold stacks or very high ground"
          % (chunks, columns, len(cells)))
    ranked = sorted(cells.items(), key=lambda row: -sum(row[1][5].values()))
    for (cx, cz), (x0, x1, z0, z1, bodies, names) in ranked:
        print("  x %5d..%5d  z %6d..%6d  %5d columns  %d bodies high  %s"
              % (x0, x1, z0, z1, sum(names.values()), bodies, names.most_common(4)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
