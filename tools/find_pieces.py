#!/usr/bin/env python3
"""Finds the pieces of a kit standing in a saved world, one box each, and can cut them back out.

A test world holds templates placed by hand and then changed. The pieces of one kit are loose in it,
apart from each other, and made of the pack's own blocks, so the pack's blocks are the signature: this
reads every chunk that carries one, groups the cells that touch into pieces, and prints a box for each.

The grouping is 26-neighbour, so two pieces that touch at a corner come out as one - `--gap` then joins
any two boxes standing within that many blocks instead, which is how a piece broken by a vanilla block
in it is read as one piece again.

    python tools/find_pieces.py --world "run/saves/Mod Test"
    python tools/find_pieces.py --world "run/saves/Mod Test" --cut build/tmp/found

Nothing here writes to the world. `--cut` writes one template a piece, at the piece's own box.
"""
import argparse
import collections
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import grab_build as gb  # noqa: E402


def region_dir(world, dimension):
    root = pathlib.Path(world)
    if dimension in ("", "overworld", "minecraft:overworld"):
        for guess in (root / "region", root / "dimensions" / "minecraft" / "overworld" / "region"):
            if guess.is_dir():
                return guess
        raise SystemExit("no region folder in %s" % root)
    namespace, _, name = dimension.partition(":")
    return root / "dimensions" / (namespace or "minecraft") / name / "region"


def cells_of(folder, prefixes):
    """Every cell in the region folder whose block starts with one of the prefixes."""
    cells = {}
    chunks = 0
    for path in sorted(folder.glob("r.*.*.mca")):
        region_x, region_z = int(path.name.split(".")[1]), int(path.name.split(".")[2])
        for local_x, local_z, chunk in gb.read_region(path):
            carried = False
            base_x = chunk.get("xPos", (region_x << 5) + local_x) * 16
            base_z = chunk.get("zPos", (region_z << 5) + local_z) * 16
            for section in chunk.get("sections", []):
                states = section.get("block_states")
                if not states:
                    continue
                palette = [gb.state_of(entry) for entry in states.get("palette", [])]
                if not palette or not any(state[0].startswith(prefixes) for state in palette):
                    continue
                carried = True
                section_y = section.get("Y", 0)
                data = states.get("data")
                bit = max(4, (len(palette) - 1).bit_length())
                per_long, mask = 64 // bit, (1 << bit) - 1
                packed = [value & 0xFFFFFFFFFFFFFFFF for value in data] if data else []
                for index in range(4096):
                    x, z, y = index & 15, (index >> 4) & 15, index >> 8
                    if packed:
                        value = (packed[index // per_long] >> ((index % per_long) * bit)) & mask
                    else:
                        value = 0
                    if value >= len(palette):
                        value = 0
                    state = palette[value]
                    if state[0].startswith(prefixes):
                        cells[(base_x + x, section_y * 16 + y, base_z + z)] = state
            if carried:
                chunks += 1
    return cells, chunks


STEPS = [(dx, dy, dz) for dx in (-1, 0, 1) for dy in (-1, 0, 1) for dz in (-1, 0, 1)
         if (dx, dy, dz) != (0, 0, 0)]


def groups(cells):
    """The cells that touch, as lists."""
    left = set(cells)
    found = []
    while left:
        start = left.pop()
        group = [start]
        queue = collections.deque([start])
        while queue:
            x, y, z = queue.popleft()
            for dx, dy, dz in STEPS:
                nxt = (x + dx, y + dy, z + dz)
                if nxt in left:
                    left.remove(nxt)
                    group.append(nxt)
                    queue.append(nxt)
        found.append(group)
    return found


def box(group):
    low = tuple(min(cell[axis] for cell in group) for axis in range(3))
    high = tuple(max(cell[axis] for cell in group) for axis in range(3))
    return low, high


def close(left, right, gap):
    """True when two boxes stand within `gap` blocks of each other."""
    low_l, high_l = left
    low_r, high_r = right
    return all(low_l[axis] - gap <= high_r[axis] and low_r[axis] - gap <= high_l[axis]
               for axis in range(3))


def merge(groups, gap):
    """Groups whose boxes stand within `gap` of each other, joined until nothing is left to join."""
    pieces = [(box(group), group) for group in groups]
    joined = True
    while joined:
        joined = False
        for first in range(len(pieces)):
            for second in range(first + 1, len(pieces)):
                if close(pieces[first][0], pieces[second][0], gap):
                    both = pieces[first][1] + pieces[second][1]
                    pieces[first] = (box(both), both)
                    del pieces[second]
                    joined = True
                    break
            if joined:
                break
    return pieces


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--world", required=True, help="saved world folder (the one holding level.dat)")
    parser.add_argument("--dim", default="", help="dimension folder; blank for the overworld")
    parser.add_argument("--prefix", default="tolkienmobs:",
                        help="block names to look for, comma separated (default: the pack's own)")
    parser.add_argument("--gap", type=int, default=0, help="join boxes standing this close (default 0)")
    parser.add_argument("--min", type=int, default=8, help="leave out pieces with fewer cells (default 8)")
    parser.add_argument("--cut", help="folder to write one template a piece into")
    args = parser.parse_args(argv[1:])

    prefixes = tuple(name.strip() for name in args.prefix.split(",") if name.strip())
    folder = region_dir(args.world, args.dim)
    if not folder.is_dir():
        raise SystemExit("no region folder at %s" % folder)

    cells, chunks = cells_of(folder, prefixes)
    print("%s: %d chunks carry %s" % (folder, chunks, ", ".join(prefixes)))
    if not cells:
        raise SystemExit("no such blocks anywhere in the folder")
    print("%d cells in all" % len(cells))

    pieces = [group for group in groups(cells) if len(group) >= args.min]
    pieces = merge(pieces, args.gap)
    pieces.sort(key=lambda piece: (-len(piece[1]), piece[0][0]))

    print("%d pieces" % len(pieces))
    for number, (low, group) in enumerate(pieces, 1):
        low, high = box(group)
        size = tuple(high[axis] - low[axis] + 1 for axis in range(3))
        kinds = collections.Counter(state[0] for state in (cells[cell] for cell in group))
        print("  %2d  %4d cells  %3d x %3d x %3d  at %d, %d, %d  %3d kinds"
              % (number, len(group), size[0], size[1], size[2], low[0], low[1], low[2], len(kinds)))
        print("      %s" % ", ".join("%s x%d" % (name.split(":", 1)[1], count)
                                     for name, count in kinds.most_common(6)))
        if args.cut:
            out = pathlib.Path(args.cut)
            out.mkdir(parents=True, exist_ok=True)
            # The whole box is cut, not only the pack's cells, so a vanilla block set into a piece comes
            # with it instead of leaving a hole.
            whole, _, _ = gb.blocks_from_world(args.world, args.dim, low, high)
            piece = {tuple(cell[axis] - low[axis] for axis in range(3)): state
                     for cell, state in whole.items() if state[0] != "minecraft:air"}
            path = out / ("found_%02d.nbt" % number)
            if gb.write_tile(piece, (0, 0, 0), size, path, keep_air=False):
                print("      wrote %s (%d blocks, %d KB)"
                      % (path, len(piece), path.stat().st_size // 1024))


if __name__ == "__main__":
    main(sys.argv)
