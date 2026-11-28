#!/usr/bin/env python3
"""Builds the town's road paving out of the market square's own floor.

The owner's word on 28 November 2026 is to pave the roads in the square's floor rather than in dirt
path or gravel, 3 to 5 blocks wide as the traffic needs. The square (`micheldelving/market.nbt`) has
one course of flooring, and its section reads: a gravel kerb on the outside, a stone-brick inlay one
in, and a stone field, with a stone-brick band every ten courses across it.

A road is a strip of that section rather than a slice of the square, because the pattern only lives
at the square's edges - a 10 by 3 cut out of the middle of a 48 by 36 floor is plain stone. So each
width gets the outermost courses of the square's section and the field between them:

    3 wide   gravel  stone          stone        gravel
    4 wide   gravel  stone          stone  stone gravel
    5 wide   gravel  bricks  stone  bricks       gravel

The tile is ten courses long - the square's own band interval - and its last course is all
stone-brick, so a run of tiles bands every ten blocks the way the square does. Tiles butt end to
end; where two roads cross, the far one is simply laid over the near one and its inlays cross, which
is the same thing the square's own cross bands do.

    python tools/market_roads.py
"""
import argparse
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb

ROOT = pathlib.Path(__file__).resolve().parents[1]
MARKET = ROOT / "src/main/resources/data/tolkienmobs/structure/micheldelving/market.nbt"
OUT = MARKET.parent
BAND = 10              # the square's stone-brick bands are ten courses apart
GRAVEL, BRICK, STONE = "minecraft:gravel", "minecraft:stone_bricks", "minecraft:stone"

SECTIONS = {
    3: [GRAVEL, STONE, GRAVEL],
    4: [GRAVEL, STONE, STONE, GRAVEL],
    5: [GRAVEL, BRICK, STONE, BRICK, GRAVEL],
}


def square_palette(path):
    root = gb.read_nbt(path.read_bytes())
    names = {entry["Name"] for entry in root["palette"]}
    return root, names


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--market", default=str(MARKET), help="the square to copy the floor of")
    parser.add_argument("--out", default=str(OUT), help="where the road pieces go")
    args = parser.parse_args(argv[1:])

    market = pathlib.Path(args.market)
    root, names = square_palette(market)
    width, _, deep = (int(v) for v in root["size"])
    floor = [b for b in root["blocks"] if int(b["pos"][1]) == 0]
    palette = [entry["Name"] for entry in root["palette"]]
    laid = {palette[int(b["state"])] for b in floor}
    print("%s: %d by %d floor, %d cells, laid in %d kind(s) of block"
          % (market.name, width, deep, len(floor), len(laid)))
    for need in (GRAVEL, BRICK, STONE):
        if need not in laid:
            raise SystemExit("%s's floor has no %s in it, so it is not the floor this copies"
                             % (market.name, need))
    print("floor is laid in: %s" % ", ".join(sorted(name.split(":")[1] for name in laid)))

    out = pathlib.Path(args.out)
    for wide, section in sorted(SECTIONS.items()):
        blocks = {}
        for x in range(BAND):
            for z, name in enumerate(section):
                # The last course of the tile is the square's band: bricks across, kerbs still gravel.
                band = x == BAND - 1
                if band and name not in (GRAVEL,):
                    name = BRICK
                blocks[(x, 0, z)] = (name, ())
        path = out / ("road_%d.nbt" % wide)
        gb.write_tile(blocks, (0, 0, 0), (BAND, 1, wide), path, keep_air=False)
        back = gb.read_nbt(path.read_bytes())
        print("%s: size %s, %d blocks, palette %d"
              % (path.name, tuple(int(v) for v in back["size"]), len(back["blocks"]),
                 len(back["palette"])))
        print("   section: " + " | ".join(name.split(":")[1] for name in section))
        for row in range(wide):
            print("     " + "".join("%%" if section[row] == GRAVEL else
                                   ("B" if section[row] == BRICK else
                                    ("b" if x == BAND - 1 else "S")) for x in range(BAND)))


if __name__ == "__main__":
    main(sys.argv)
