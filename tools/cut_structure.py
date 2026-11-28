#!/usr/bin/env python3
"""Cuts one box out of a saved world and writes it as a single structure template.

`tools/grab_build.py` cuts a build into 48-cube tiles with a `.parts` table, which is how a town is
packed. A piece of dressing - a gate, a run of hedge, a lamppost - is one template and is placed by
its corner, so this reads the box and writes one file at the pack's own DataVersion.

    python tools/cut_structure.py --world run/saves/Arda --from 8356,40,6690 --to 8367,51,6696 \
        --out src/main/resources/data/tolkienmobs/structure/micheldelving/hedge_gate.nbt \
        --swap spruce_leaves=tolkienmobs:hardened_leaves_fangornoak

`--swap OLD=NEW` names a block to stand in another's cell. The swap drops the source's block state
with it, because the block going in is almost never the same shape: the fangorn oak hedge this cuts
is a plain cube, and a template that handed it `persistent`, `distance` and `waterlogged` from the
spruce leaves it replaces would be writing properties the block does not have. Pass `--keep-props`
for a swap between two blocks of the same shape.

Air is not written, the same as the pack's other templates: a piece dropped on graded ground should
not carry the capture's empty cells over the town's paving.
"""
import argparse
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb


def bare(name):
    return name.split(":", 1)[-1]


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--world", required=True, help="the saved world folder")
    parser.add_argument("--dim", default="minecraft:overworld", help="dimension id, minecraft:overworld by default")
    parser.add_argument("--from", dest="low", required=True, help="north-west bottom corner, x,y,z")
    parser.add_argument("--to", dest="high", required=True, help="south-east top corner, x,y,z")
    parser.add_argument("--out", required=True, help="the .nbt to write")
    parser.add_argument("--swap", action="append", default=[],
                        help="OLD=NEW, repeatable: stand NEW in every cell of OLD")
    parser.add_argument("--keep-props", action="store_true",
                        help="carry the source's block state across a swap")
    parser.add_argument("--drop", default="", help="names to leave out entirely, comma separated")
    args = parser.parse_args(argv[1:])

    low = tuple(int(v) for v in args.low.split(","))
    high = tuple(int(v) for v in args.high.split(","))
    if any(lo > hi for lo, hi in zip(low, high)):
        raise SystemExit("--from must be the north-west bottom corner: %s is not below %s"
                         % (args.low, args.high))

    swaps = []
    for pair in args.swap:
        old, _, new = pair.partition("=")
        if not new:
            raise SystemExit("--swap wants OLD=NEW, not %r" % pair)
        if ":" not in new:
            new = "tolkienmobs:" + new
        swaps.append((bare(old.strip()), new.strip()))
    dropped = {bare(name.strip()) for name in args.drop.split(",") if name.strip()}

    blocks, size, low = gb.blocks_from_world(args.world, args.dim, low, high)
    print("box %d x %d x %d, %d cells set" % (size[0], size[1], size[2], len(blocks)))

    changed = {}
    kept = {}
    for pos, state in list(blocks.items()):
        if bare(state[0]) in dropped:
            del blocks[pos]
            continue
        for old, new in swaps:
            if bare(state[0]) == old:
                blocks[pos] = (new, state[1] if args.keep_props else ())
                changed[old] = changed.get(old, 0) + 1
                kept[new] = kept.get(new, 0) + 1
                break

    for old, count in sorted(changed.items()):
        print("swapped %d %s -> %s" % (count, old, ", ".join(
            new for o, new in swaps if o == old)))

    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    gb.write_tile(blocks, low, size, out, False)

    root = gb.read_nbt(out.read_bytes())
    palette = [entry["Name"] + ("[%s]" % ",".join("%s=%s" % kv for kv in sorted(
        entry["Properties"].items())) if entry.get("Properties") else "")
        for entry in root["palette"]]
    print("%s: size %s, %d blocks, palette %d, DataVersion %s"
          % (out.name, tuple(int(v) for v in root["size"]), len(root["blocks"]), len(palette),
             root["DataVersion"]))
    for entry in palette:
        print("   " + entry)
    for old, _ in swaps:
        left = sum(1 for block in root["blocks"]
                   if palette[int(block["state"])].startswith(old))
        if left:
            print("!! %d cell(s) still carry %s" % (left, old))


if __name__ == "__main__":
    main(sys.argv)
