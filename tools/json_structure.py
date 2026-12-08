#!/usr/bin/env python3
"""Converts a `creativemode.structure` JSON into a structure template.

The editor the owner builds in exports one JSON per build: a `palette` of block names, and a `blocks` list of
`[x, y, z, palette]` rows, with the box in `bounds` and the pivot in `anchor`. That is everything a vanilla
structure template holds, except that the template wants a list of named palette entries and a per-block state
index, so the conversion is a rename and a re-pack, not a translation.

    python tools/json_structure.py silver_tournament_pavilion.json build/tmp/tent/tent.nbt
    python tools/json_structure.py build/tmp/export.json build/tmp/piece.nbt --report

`--report` prints the box, the counts and every block the palette names, so a build can be read before it is placed.
Nothing is swapped and nothing is dropped: the JSON is taken as it stands, and what the build looks like is what the
picture of it shows.
"""
import argparse
import json
import pathlib
import sys
from collections import Counter

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb


def read_json(path):
    """The box, the palette and the cells of one export."""
    data = json.loads(pathlib.Path(path).read_text(encoding="utf-8"))
    if data.get("format") != "creativemode.structure":
        raise SystemExit("%s is not a creativemode.structure export (format %r)"
                         % (path, data.get("format")))
    names = list(data.get("palette") or [])
    if not names:
        raise SystemExit("%s names no blocks in its palette" % path)
    bounds = data.get("bounds") or {}
    size = [int(v) for v in (bounds.get("dimensions") or [0, 0, 0])]
    if min(size) <= 0:
        raise SystemExit("%s has no box to lay a template into (bounds %r)" % (path, bounds))
    cells = {}
    for row in data.get("blocks") or []:
        if len(row) < 4:
            continue
        x, y, z, state = (int(v) for v in row[:4])
        if state < 0 or state >= len(names):
            raise SystemExit("%s puts block state %d, which its palette does not have" % (path, state))
        cells[(x, y, z)] = (names[state], ())
    if not cells:
        raise SystemExit("%s holds no blocks" % path)
    return size, cells, names, data.get("anchor")


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("source", help="the creativemode.structure json")
    parser.add_argument("out", help="the structure template to write")
    parser.add_argument("--report", action="store_true", help="print the box and the block counts")
    args = parser.parse_args(argv[1:])

    size, cells, names, anchor = read_json(args.source)
    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    if not gb.write_tile(cells, (0, 0, 0), size, out, False):
        raise SystemExit("%s laid no block" % args.source)

    lowest = min(y for _, y, _ in cells)
    highest = max(y for _, y, _ in cells)
    print("%s -> %s" % (args.source, out))
    print("box %d x %d x %d, %d blocks, %d palette names, courses %d..%d, pivot %s"
          % (size[0], size[1], size[2], len(cells), len(names), lowest, highest, anchor))
    if args.report:
        counts = Counter(name for name, _ in cells.values())
        for name, count in counts.most_common():
            print("   %-34s %5d" % (name, count))
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
