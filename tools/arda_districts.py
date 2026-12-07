"""The districts `ArdaDistricts` draws, and the ground the drawing gives each of them.

The rectangles are read out of the Java rather than copied here, so this cannot drift from what the
world will generate: one line in `ArdaDistricts` moves a field belt, and the next run of this reports
whatever it moved onto.

    python tools/arda_districts.py            # every district, its rectangle and its ground
    python tools/arda_districts.py --grid     # ...and the same for a lattice across it, block by block

`arda_ground` is the game's own reading of the masks, so the heights are the ones a column will stand
at; what it does not answer is anything `ArdaMap` does to the ground afterwards - the marsh's pools are
dug at generation, not drawn - so this says what the ground is before it is grown, not after.
"""

import argparse
import pathlib
import re
import sys

import numpy as np

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))
import arda_ground  # noqa: E402

SOURCE = HERE / 'src/main/java/com/greatorator/tolkienmobs/world/registration/ArdaDistricts.java'
PLACE = re.compile(r'^\s*([A-Z_]+)\((?:ArdaDistricts\.)?Group\.([A-Z]+),\s*(-?\d+),\s*(-?\d+),'
                   r'\s*(-?\d+),\s*(-?\d+)\)', re.MULTILINE)


def places():
    return [(name, group.lower(), int(west), int(north), int(east), int(south))
            for name, group, west, north, east, south in PLACE.findall(SOURCE.read_text(encoding='utf-8'))]


def ground(west, north, east, south, step=8):
    xs, zs = np.meshgrid(np.arange(west, east + 1, step), np.arange(north, south + 1, step))
    return arda_ground.heights(xs, zs)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--grid', action='store_true',
                        help='print a lattice of the drawing for each district')
    args = parser.parse_args(argv[1:])

    for name, group, west, north, east, south in places():
        heights = ground(west, north, east, south)
        step = np.abs(np.diff(heights, axis=1)).max()
        print('%-15s %-6s %5d..%5d x %6d..%6d  %3d x %3d  ground %3d..%3d  mean %5.1f  '
              'p95 %3d  worst step %2d  under 30 %d%%' % (
                  name, group, west, east, north, south, east - west + 1, south - north + 1,
                  heights.min(), heights.max(), heights.mean(), np.percentile(heights, 95),
                  step, round(100 * np.mean(heights < 30))))
        if args.grid:
            coarser = ground(west, north, east, south, step=16)
            for row in coarser:
                print('    ' + ' '.join('%3d' % value for value in row))

    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
