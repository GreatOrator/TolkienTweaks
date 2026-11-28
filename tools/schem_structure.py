#!/usr/bin/env python3
"""Converts a Sponge schematic (`.schem`, versions 1 to 3) into a structure template.

The 2015 files in `templates/schematics` are the old MCEdit `.schematic` - numeric block ids, a
nibble of metadata each - and `schematic_structure.py` reads those. WorldEdit writes the Sponge
format instead: a palette of block *states* written as text, and one varint per cell, which is
what this reads. A `.schem` is also where a modern build keeps its block entities - the chests
with things in them, the barrels, the signs with their lines - so they come across as each
block's own `nbt`, which is the only way a templet can carry them.

The palette is text, so there is nothing to translate except what the owner's rules change: the
same Shire pass `schematic_structure.py` applies (one timber, glowstone out of the Nether, no
cobweb in a dwelling), and the same care that a swap between two blocks of different shapes drops
the source's states while a swap between two of one shape keeps them.

    python tools/schem_structure.py Templates/schematics/hobbit_holes/hobbit.schem \\
        build/tmp/hobbit.nbt --shire --crop --report
"""
import argparse
import gzip
import pathlib
import sys
from collections import Counter

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb
from schematic_structure import DROP, REPLACE, SHIRE, SMOKE

ROOT = pathlib.Path(__file__).resolve().parents[1]

# A WorldEdit selection carries the tools it was drawn with: a structure void filling the gaps in a
# box, `light` blocks lit where a lamp will be, and sometimes a barrier. None of them is the build.
MARKERS = {"minecraft:light", "minecraft:structure_void", "minecraft:barrier",
           "minecraft:command_block", "minecraft:structure_block", "minecraft:jigsaw"}
FIRE = REPLACE["minecraft:fire"]
PISTON = REPLACE["minecraft:piston"]


def read_varints(data):
    """Sponge's BlockData: unsigned LEB128, one index per cell."""
    out = []
    value = shift = 0
    for byte in data:
        byte = byte[0] if isinstance(byte, (bytes, bytearray)) else byte
        value |= (byte & 0x7F) << shift
        if byte & 0x80:
            shift += 7
            continue
        out.append(value)
        value = shift = 0
    return out


def parse_state(text):
    """`minecraft:oak_stairs[facing=east,half=bottom]` as (name, {props})."""
    if "[" not in text:
        return text, {}
    name, rest = text.split("[", 1)
    rest = rest.rstrip("]")
    props = {}
    for pair in rest.split(","):
        if "=" in pair:
            key, value = pair.split("=", 1)
            props[key.strip()] = value.strip()
    return name, props


def suffix(name):
    """The block a wood prefix is in front of: `spruce_stairs` -> `stairs`."""
    return name.split(":")[-1].split("_", 1)[-1]


def convert(name, props, shire, smoke, swaps=None):
    """One cell's state after the owner's rules, or None for air."""
    if name == "minecraft:air":
        return None
    if swaps and name in swaps:
        target = swaps[name]
        keep = suffix(target) == suffix(name)
        return (target, tuple(sorted(props.items())) if keep else ())
    if name in DROP or name in MARKERS:
        return None
    if name == "minecraft:fire":
        return FIRE
    if name in ("minecraft:piston", "minecraft:piston_head"):
        return PISTON
    if name in REPLACE:
        return REPLACE[name]
    if shire and name in SHIRE:
        target = SHIRE[name]
        # Stairs, slabs, fences and the like keep their shape when only the wood changes; a leaf
        # going into a hardened leaf has no such states to keep.
        keep = suffix(target) == suffix(name) and suffix(name) in (
            "planks", "log", "wood", "slab", "stairs", "fence", "fence_gate", "button", "sign")
        return (target, tuple(sorted(props.items())) if keep else ())
    return (name, tuple(sorted(props.items())))


def read_schem(path):
    raw = path.read_bytes()
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    root = gb.read_nbt(raw)
    if "Schematic" in root:
        root = root["Schematic"]
    width, height, length = int(root["Width"]), int(root["Height"]), int(root["Length"])
    blocks = root["Blocks"] if "Blocks" in root else root
    if isinstance(blocks["Palette"], dict):
        table = {int(index): text for text, index in blocks["Palette"].items()}
    else:
        table = {}
        for entry in blocks["Palette"]:
            text = entry["Name"]
            props = entry.get("Properties", {})
            table[len(table)] = text + ("[" + ",".join("%s=%s" % kv for kv in props.items()) + "]"
                                        if props else "")
    data = blocks.get("Data", blocks.get("BlockData"))
    indices = read_varints(data)
    cells = {}
    for index, value in enumerate(indices):
        x = index % width
        z = (index // width) % length
        y = index // (width * length)
        cells[(x, y, z)] = table.get(value, "minecraft:air")
    entities = {}
    for entry in blocks.get("BlockEntities", []) or []:
        tag = entry.get("Data")
        pos = entry.get("Pos")
        if tag is None or pos is None:
            continue
        compound = dict(tag.items()) if hasattr(tag, "items") else {}
        compound.pop("x", None)
        compound.pop("y", None)
        compound.pop("z", None)
        if "id" not in compound and "Id" in entry:
            compound["id"] = entry["Id"]
        entities[(int(pos[0]), int(pos[1]), int(pos[2]))] = compound
    return (width, height, length), cells, entities, root.get("DataVersion")


def crop(size, cells, entities):
    """Lops off the outer courses that are all air, and nothing else."""
    sx, sy, sz = size
    bounds = [0, sx - 1, 0, sy - 1, 0, sz - 1]
    changed = True
    while changed:
        changed = False
        for axis in (0, 1, 2):
            low, high = (0, 1) if axis == 0 else (2, 3) if axis == 1 else (4, 5)
            for edge, step in ((low, 1), (high, -1)):
                plane = bounds[edge]
                if plane == bounds[low + 1]:
                    break
                hit = False
                for a in range(bounds[0], bounds[1] + 1):
                    for b in range(bounds[2], bounds[3] + 1):
                        c = ((plane, b, a) if axis == 0 else (a, plane, b) if axis == 1 else (a, b, plane))
                        if cells.get(c) not in (None, "minecraft:air"):
                            hit = True
                            break
                    if hit:
                        break
                if hit:
                    break
                bounds[edge] += step
                changed = True
    sx = bounds[1] - bounds[0] + 1
    sy = bounds[3] - bounds[2] + 1
    sz = bounds[5] - bounds[4] + 1
    origin = (bounds[0], bounds[2], bounds[4])
    shifted = {(x - origin[0], y - origin[1], z - origin[2]): v for (x, y, z), v in cells.items()}
    moved = {(x - origin[0], y - origin[1], z - origin[2]): v for (x, y, z), v in entities.items()}
    return (sx, sy, sz), shifted, moved, origin


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("source")
    parser.add_argument("out")
    parser.add_argument("--shire", action="store_true", help="apply the owner's Shire block rules")
    parser.add_argument("--smoke", action="store_true", help="stand a lit smoker in each chimney pot")
    parser.add_argument("--crop", action="store_true", help="lop off the outer all-air courses")
    parser.add_argument("--no-entities", action="store_true", help="drop the block entities")
    parser.add_argument("--swap", action="append", default=[], metavar="OLD=NEW",
                        help="stand one block in another's cell; repeatable")
    parser.add_argument("--report", action="store_true", help="print the box and every course")
    args = parser.parse_args(argv[1:])

    size, cells, entities, data_version = read_schem(pathlib.Path(args.source))
    print("box %d x %d x %d, %d cells set, %d block entities, DataVersion %s"
          % (size + (len(cells), len(entities), data_version)))
    if args.crop:
        size, cells, entities, origin = crop(size, cells, entities)
        print("cropped to %dx%dx%d from %s" % (size + (origin,)))

    origin = (0, 0, 0)
    blocks = {}
    counts = Counter()
    swaps = {}
    for pair in args.swap:
        old, _, new = pair.partition("=")
        swaps[old] = new
    for pos, text in cells.items():
        name, props = parse_state(text)
        swapped = convert(name, props, args.shire, args.smoke, swaps)
        if swapped is None:
            continue
        blocks[pos] = swapped
        counts[swapped[0]] += 1
    for old, new in swaps.items():
        moved = sum(1 for (name, props) in blocks.values() if name == new) - counts.get(new, 0)
        print("swapped %s -> %s (%d cell(s))" % (old.replace("minecraft:", ""),
                                                new.replace("minecraft:", ""), moved))

    if args.smoke:
        smoke = 0
        for pos, (name, props) in list(blocks.items()):
            x, y, z = pos
            if blocks.get((x, y + 1, z), (None,))[0] == "minecraft:campfire":
                blocks[pos] = SMOKE
                smoke += 1
        print("set %d smoker(s) in the chimney pots" % smoke)

    if args.no_entities:
        entities = {}
    live = {pos: tag for pos, tag in entities.items()
            if blocks.get(pos) not in (None, ("minecraft:air",))}
    dropped = len(entities) - len(live)

    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    gb.write_tile(blocks, origin, size, out, False, live)

    if args.report:
        for y in range(size[1]):
            row = Counter(name for (x, yy, z), (name, props) in blocks.items() if yy == y)
            if not row:
                continue
            top = ", ".join("%s x%d" % (n.replace("minecraft:", ""), c) for n, c in row.most_common(6))
            print("  y %2d  %4d blocks  %s" % (y, sum(row.values()), top))
        print("  of %d block entities, %d stand on a block that was written" % (len(entities), len(live)))

    root = gb.read_nbt(out.read_bytes())
    print("%s: size %s, %d blocks, palette %d, %d block entities, DataVersion %s"
          % (out.name, tuple(root["size"]), len(root["blocks"]), len(root["palette"]),
             len(root.get("palette", [])) and len(live), root["DataVersion"]))


if __name__ == "__main__":
    main(sys.argv)
