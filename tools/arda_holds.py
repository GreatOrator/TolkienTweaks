"""The pads `ArdaHolds` keeps, read out of the Java.

    python tools/arda_holds.py

The tools that need them read the pads here - the ground sheet `carn_fasach_view` draws, and
`carn_field_clearance` counts the fields that would reach - so one line in `ArdaHolds` moves a piece's ground
in both, and neither can disagree with the refusal, the way `arda_districts` reads `ArdaDistricts`. The first
column is the build a piece is made from.

A pad's rectangle is its middle less half its size, rounded down, as `west()` in the Java takes it: an odd
width keeps the middle's own column rather than half a block either side, which is the ground a field is
refused over.
"""

import dataclasses
import pathlib
import re

HERE = pathlib.Path(__file__).resolve().parents[1]
SOURCE = HERE / 'src/main/java/com/greatorator/tolkienmobs/world/registration/ArdaHolds.java'
PAD = re.compile(r'^\s*[A-Z_]+\(\s*"([a-z0-9_]+)",\s*(-?\d+),\s*(-?\d+),\s*(\d+),\s*(\d+)\)',
                 re.MULTILINE)


@dataclasses.dataclass(frozen=True)
class Pad:
    """One piece's pad: the build, the block at its middle, and its size."""
    piece: str
    centre_x: int
    centre_z: int
    width: int
    depth: int

    @property
    def west(self):
        return self.centre_x - self.width // 2

    @property
    def north(self):
        return self.centre_z - self.depth // 2

    @property
    def east(self):
        return self.west + self.width - 1

    @property
    def south(self):
        return self.north + self.depth - 1

    def touches(self, west, north, east, south):
        """Whether a rectangle of ground touches this pad, as `ArdaHolds.touches` asks it."""
        return west <= self.east and self.west <= east and north <= self.south and self.north <= south


def pads():
    """The pads, in the order `ArdaHolds` lists them."""
    found = [Pad(piece, int(x), int(z), int(wide), int(deep))
             for piece, x, z, wide, deep in PAD.findall(SOURCE.read_text(encoding='utf-8'))]
    if not found:
        raise SystemExit('%s: no pads read' % SOURCE.name)
    return found


def main():
    for pad in pads():
        print('%-22s %d by %d at %d, %d  x %d..%d z %d..%d'
              % (pad.piece, pad.width, pad.depth, pad.centre_x, pad.centre_z,
                 pad.west, pad.east, pad.north, pad.south))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
