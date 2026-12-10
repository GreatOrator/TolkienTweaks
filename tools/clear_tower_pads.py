#!/usr/bin/env python3
"""Takes out the squares of stone the tower skirt laid eight blocks beside each tower.

The skirt that closes the ground under a tower first read the tower's footprint from the corner the
tower is laid from rather than from the tower's own low corner. A turned template's box is not
anchored at its corner - after a quarter turn its low side reads -8 - so every column of the skirt
stood eight blocks past the tower, and each tower wore a 9 by 9 pad of stone on the ground beside
it. The code is fixed; a world laid before the fix still holds the pads, because nothing revisits a
column it no longer fills.

This finds them by what they are, not by replaying the wall: cobbled mountain stone that stands
below the tower's own courses, with no wood above it in its column, outside every tower's own 9 by
9. The tower's floor, its own stone and the stone under it are all inside that 9 by 9, so they stay;
the wall wears a different stone, so it stays too.

    python tools/clear_tower_pads.py --world "run/saves/Chapter 2"
    python tools/clear_tower_pads.py --world "run/saves/Chapter 2" --apply

Nothing is written without `--apply`, and nothing is written while the world is open: Minecraft
holds `session.lock` while a save is loaded and would write its own copy of the chunks back over the
top. Each region file is copied to a backup folder outside the save before it is rewritten, and
every file is read back and checked after it is written - every chunk's sector inside the file, no
two chunks sharing a sector - then the blocks are counted again in the file.

The chunks are told their light is out of date as they are written, so the game relights them when
it loads them. Their height maps are left as they were: a column reads up to four blocks too high
until the game next writes that chunk, which no build and no walk depends on.
"""

import argparse
import pathlib
import shutil
import struct
import sys
import time
import zlib
import collections

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb  # noqa: E402
import chunk_trim as ct  # noqa: E402

# The curtain's own ground: the shelf rim the wall walks, with room for the towers' pads beside it.
BOX = (4100, 140, -8260, 4530, 175, -7780)
DIMENSION = "tolkienmobs/arda"
STONE = "tolkienmobs:cobbled_mountain_stone"
# The wood a tower wears: its boards, its roof, its rails. The wall carries none, so wood over a
# column says a tower stands on it.
WOOD = frozenset((
    "minecraft:spruce_planks", "minecraft:spruce_slab", "minecraft:spruce_stairs",
    "minecraft:oak_log", "minecraft:oak_planks", "minecraft:oak_fence"))
TOWER_SIDE = 7          # the least width of wood a tower wears, its 9 by 9 with the corners cut
TOP = 155               # the highest course a stray pad stands at: the towers' base is 153
SECTOR = 4096
AIR = {"Name": "minecraft:air"}
MASK64 = 0xFFFFFFFFFFFFFFFF


def world_open(world):
    """Whether a save is loaded: Minecraft holds session.lock while it is."""
    lock = world / "session.lock"
    if not lock.exists():
        return False
    try:
        with open(lock, "r+b"):
            return False
    except OSError:
        return True


def region_folder(world, dimension):
    """The region folder of one dimension of a save."""
    namespace, _, name = dimension.partition(":")
    folder = world / "dimensions" / (namespace or "minecraft") / name / "region"
    if not folder.is_dir():
        raise SystemExit("no region folder at %s" % folder)
    return folder


def scan(folder, low, high):
    """Every wooden and every cobbled block in a box, as lists of world positions."""
    wood, stone = [], []
    for path in sorted(folder.glob("r.*.*.mca")):
        region_x, region_z = int(path.name.split(".")[1]), int(path.name.split(".")[2])
        for local_x, local_z, chunk in gb.read_region(path, (low[0], high[0], low[2], high[2])):
            base_x = chunk.get("xPos", (region_x << 5) + local_x) * 16
            base_z = chunk.get("zPos", (region_z << 5) + local_z) * 16
            for section in chunk.get("sections", []):
                states = section.get("block_states")
                if not states:
                    continue
                section_y = section.get("Y", 0)
                if section_y * 16 + 15 < low[1] or section_y * 16 > high[1]:
                    continue
                palette = [gb.state_of(entry) for entry in states.get("palette", [])]
                if not palette:
                    continue
                kinds = {}
                for index, state in enumerate(palette):
                    if state[0] == STONE:
                        kinds[index] = stone
                    elif state[0] in WOOD:
                        kinds[index] = wood
                if not kinds:
                    continue
                data = states.get("data")
                bits = max(4, (len(palette) - 1).bit_length())
                per_long = 64 // bits
                mask = (1 << bits) - 1
                packed = [value & MASK64 for value in data] if data else []
                for index in range(4096):
                    x, z, y = index & 15, (index >> 4) & 15, index >> 8
                    wx, wy, wz = base_x + x, section_y * 16 + y, base_z + z
                    if not (low[0] <= wx <= high[0] and low[1] <= wy <= high[1]
                            and low[2] <= wz <= high[2]):
                        continue
                    value = (packed[index // per_long] >> ((index % per_long) * bits)) & mask \
                        if packed else 0
                    where = kinds.get(value)
                    if where is not None:
                        where.append((wx, wy, wz))
    return wood, stone


def near(points, steps=((-1, 0, 1), (-1, 0, 1), (-1, 0, 1))):
    """The points grouped into pieces whose blocks touch in any of the eight ways, each way its own."""
    rest = set(points)
    parts = []
    while rest:
        start = rest.pop()
        queue, part = [start], [start]
        while queue:
            x, y, z = queue.pop()
            for dx in steps[0]:
                for dy in steps[1]:
                    for dz in steps[2]:
                        next_to = (x + dx, y + dy, z + dz)
                        if next_to in rest:
                            rest.remove(next_to)
                            queue.append(next_to)
                            part.append(next_to)
        parts.append(part)
    return parts


def footprints(wood):
    """Every tower's own 9 by 9, read from the wood it wears, as (low x, high x, low z, high z)."""
    feet = []
    for part in near(wood):
        xs = [p[0] for p in part]
        zs = [p[2] for p in part]
        if max(xs) - min(xs) + 1 < TOWER_SIDE or max(zs) - min(zs) + 1 < TOWER_SIDE:
            continue
        feet.append((min(xs), max(xs), min(zs), max(zs)))
    return feet


def loose(wood, stone, feet, top):
    """The stray stone: cobbled blocks below the towers' own courses, in the open, clear of a tower."""
    above = collections.defaultdict(lambda: -1)
    for (x, y, z) in wood:
        above[(x, z)] = max(above[(x, z)], y)

    def in_tower(x, z):
        return any(x0 <= x <= x1 and z0 <= z <= z1 for (x0, x1, z0, z1) in feet)

    return sorted((x, y, z) for (x, y, z) in stone
                  if y <= top and y > above.get((x, z), -1) and not in_tower(x, z))


def unpack(entries, bits):
    """A section's 4,096 block values, as packed into its long array."""
    per_long = 64 // bits
    mask = (1 << bits) - 1
    packed = [value & MASK64 for value in entries]
    return [(packed[index // per_long] >> ((index % per_long) * bits)) & mask
            for index in range(4096)]


def pack(values, bits):
    """The values back as a long array, the way the game lays them out."""
    per_long = 64 // bits
    out = gb.LongArray()
    for start in range(0, 4096, per_long):
        word = 0
        for at in range(per_long):
            index = start + at
            if index >= 4096:
                break
            word |= (values[index] & ((1 << bits) - 1)) << (at * bits)
        out.append(word - (1 << 64) if word >= (1 << 63) else word)
    return out


def clear(root, targets, base_x, base_z):
    """Empties the target positions of one chunk. Returns how many blocks were taken out."""
    taken = 0
    buckets = collections.defaultdict(set)
    for (x, y, z) in targets:
        buckets[y >> 4].add((x - base_x, y, z - base_z))
    for section in root.get("sections", []):
        states = section.get("block_states")
        if not states:
            continue
        section_y = section.get("Y", 0)
        here = buckets.get(section_y)
        if not here:
            continue
        palette = states.setdefault("palette", gb.NbtList(10, []))
        names = [gb.state_of(entry) for entry in palette]
        air = ("minecraft:air", ())
        if air in names:
            air_at = names.index(air)
        else:
            palette.append(AIR)
            names.append(air)
            air_at = len(names) - 1
        bits = max(4, (len(palette) - 1).bit_length())
        data = states.get("data")
        values = unpack(data, bits) if data else [0] * 4096
        changed = False
        for (x, y, z) in here:
            index = x + z * 16 + (y - section_y * 16) * 256
            if values[index] != air_at:
                values[index] = air_at
                changed = True
                taken += 1
        if changed:
            states["data"] = pack(values, bits)
    return taken


def rework(path, wanted, backup, world, says):
    """Empties one region file's share of the targets. Returns (chunks changed, blocks taken out)."""
    region_x, region_z = int(path.name.split(".")[1]), int(path.name.split(".")[2])
    locations, stamps, chunks = ct.read_region(path)
    changed = taken = 0
    for index, blob in enumerate(chunks):
        if blob is None:
            continue
        base_x = ((region_x << 5) + index % 32) * 16
        base_z = ((region_z << 5) + index // 32) * 16
        if (base_x, base_z) not in wanted:
            continue
        length = struct.unpack_from(">I", blob, 0)[0]
        kind = blob[4]
        payload = blob[5:4 + length]
        if kind == 2:
            raw = zlib.decompress(payload)
        elif kind == 1:
            raw = zlib.decompress(payload, 16 + zlib.MAX_WBITS)
        elif kind == 3:
            raw = payload
        else:
            raise SystemExit("%s has an unknown compression %d in chunk %d" % (path, kind, index))
        root = gb.read_nbt(raw)
        if "Level" in root:
            root = root["Level"]
        # The chunk's own position, which is the index written into this file by every version of the game.
        base_x, base_z = root.get("xPos", base_x >> 4) * 16, root.get("zPos", base_z >> 4) * 16
        targets = wanted.get((base_x, base_z))
        if not targets:
            continue
        gone = clear(root, targets, base_x, base_z)
        if not gone:
            continue
        # The light this chunk holds was read with the pads in place: the game relights it on load.
        root["isLightOn"] = gb.NbtByte(0)
        body = zlib.compress(b"\x0a\x00\x00" + gb.write_payload(root), 6)
        chunks[index] = struct.pack(">I", len(body) + 1) + b"\x02" + body
        changed += 1
        taken += gone
    if changed:
        place = backup / path.relative_to(world)
        place.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(path, place)
        ct.write_region(path, stamps, chunks)
        ct.check_region(path)
        says.append("  %s: %d blocks out of %d chunks (copied to the backup first)"
                    % (path.name, taken, changed))
    return changed, taken


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--world", required=True, help="saved world folder holding level.dat")
    parser.add_argument("--dimension", default=DIMENSION,
                        help="which dimension's chunks (tolkienmobs/arda by default)")
    parser.add_argument("--box", default=",".join(str(v) for v in BOX),
                        metavar="X0,Y0,Z0,X1,Y1,Z1", help="the ground to search, y low to y high")
    parser.add_argument("--top", type=int, default=TOP,
                        help="the highest course a stray pad may stand at (%d by default)" % TOP)
    parser.add_argument("--apply", action="store_true", help="write the files, not just report")
    parser.add_argument("--backup", default=None,
                        help="where the copies go (default: run/tower-pads-backup)")
    args = parser.parse_args(argv[1:])

    world = pathlib.Path(args.world)
    if not (world / "level.dat").exists():
        raise SystemExit("%s is not a save: no level.dat in it" % world)
    low = tuple(int(v) for v in args.box.split(",")[:3])
    high = tuple(int(v) for v in args.box.split(",")[3:])
    if len(low) != 3 or len(high) != 3:
        raise SystemExit("--box wants six numbers: x0,y0,z0,x1,y1,z1")
    if args.apply and world_open(world):
        raise SystemExit("that save is open in Minecraft: close the world first, or the game will "
                         "write its own chunks back over these")
    folder = region_folder(world, args.dimension)
    print("%s: %s, x %d..%d, y %d..%d, z %d..%d"
          % (world.name, args.dimension, low[0], high[0], low[1], high[1], low[2], high[2]))

    wood, stone = scan(folder, low, high)
    feet = footprints(wood)
    stray = loose(wood, stone, feet, args.top)
    print("  %d towers, %d columns of cobbled stone with no tower over them, %d blocks"
          % (len(feet), len({(x, z) for (x, y, z) in stray}), len(stray)))
    if not stray:
        print("  nothing to take out")
        return 0

    patches = near([(x, 0, z) for (x, z) in {(x, z) for (x, y, z) in stray}])
    patches.sort(key=len, reverse=True)
    blocks = collections.Counter((x, z) for (x, y, z) in stray)
    for part in patches[:8]:
        xs = [p[0] for p in part]
        zs = [p[2] for p in part]
        print("    x %d..%d, z %d..%d: %d blocks in %d columns"
              % (min(xs), max(xs), min(zs), max(zs),
                 sum(blocks[(p[0], p[2])] for p in part), len(part)))
    if len(patches) > 8:
        rest = [p for part in patches[8:] for p in part]
        print("    %d smaller patches: %d blocks in %d columns"
              % (len(patches) - 8, sum(blocks[(p[0], p[2])] for p in rest), len(rest)))

    wanted = collections.defaultdict(set)
    for (x, y, z) in stray:
        wanted[(x & ~15, z & ~15)].add((x, y, z))
    paths = []
    for (rx, rz) in sorted({(x >> 9, z >> 9) for (x, y, z) in stray}):
        path = folder / ("r.%d.%d.mca" % (rx, rz))
        if path.exists():
            paths.append(path)
    stamp = time.strftime("%Y%m%d-%H%M%S")
    backup = pathlib.Path(args.backup) if args.backup else \
        pathlib.Path(__file__).resolve().parent.parent / "run" / "tower-pads-backup" / stamp

    if not args.apply:
        print("  %d chunks in %d region files would change; nothing was written (add --apply)"
              % (len(wanted), len(paths)))
        return 0

    says, chunks, taken = [], 0, 0
    for path in paths:
        changed, gone = rework(path, wanted, backup, world, says)
        chunks += changed
        taken += gone
    print("\n".join(says) if says else "  nothing was written")
    print("  %d blocks taken out of %d chunks; the files are copied under %s" % (taken, chunks, backup))

    left = 0
    for path in paths:
        left += scan_region(path, wanted)
    print("  read back: %d of the %d blocks are still there" % (left, len(stray)))
    return 1 if left else 0


def scan_region(path, wanted):
    """Counts the targets still standing in one region file, after it was written. Returns them."""
    region_x, region_z = int(path.name.split(".")[1]), int(path.name.split(".")[2])
    left = 0
    for local_x, local_z, chunk in gb.read_region(path):
        base_x = chunk.get("xPos", (region_x << 5) + local_x) * 16
        base_z = chunk.get("zPos", (region_z << 5) + local_z) * 16
        here = wanted.get((base_x, base_z))
        if not here:
            continue
        for section in chunk.get("sections", []):
            states = section.get("block_states")
            if not states:
                continue
            section_y = section.get("Y", 0)
            names = [gb.state_of(entry)[0] for entry in states.get("palette", [])]
            if STONE not in names:
                continue
            data = states.get("data")
            bits = max(4, (len(names) - 1).bit_length())
            values = unpack(data, bits) if data else [0] * 4096
            for (x, y, z) in here:
                if y >> 4 != section_y:
                    continue
                index = (x - base_x) + (z - base_z) * 16 + (y - section_y * 16) * 256
                if names[values[index]] == STONE:
                    left += 1
    return left


if __name__ == "__main__":
    sys.exit(main(sys.argv))
