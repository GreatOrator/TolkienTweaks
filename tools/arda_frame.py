"""The drawing's frame in blocks, read out of `ArdaMasks` and `ArdaMap`.

    python tools/arda_frame.py

Every tool that turns a block into a mask pixel, or a drawn cell into blocks, needs the same numbers: where
the masks start (`WEST`, `NORTH`), where they end (`EAST`, `SOUTH`), how many blocks a mask pixel is
(`BLOCKS`), how many blocks a cell is (`CELL`), and where column 0, row 0 of the cells falls
(`ORIGIN_COLUMN`, `ORIGIN_ROW`). They are the Java's, read here once, rather than copied into each tool, so
a mask rebaked over a wider frame or a cell drawn larger moves every tool together.
"""

import pathlib
import re

MOD = pathlib.Path(__file__).resolve().parents[1] / 'src/main/java/com/greatorator/tolkienmobs'
MASKS = MOD / 'world/registration/ArdaMasks.java'
ARDA = MOD / 'world/registration/ArdaMap.java'


def _value(source, pattern, name):
    """One constant, or a message naming what went missing rather than a number that quietly changed."""
    found = re.search(pattern, source.read_text(encoding='utf-8'))
    if not found:
        raise SystemExit('%s no longer declares %s' % (source.name, name))
    return int(found.group(1))


WEST = _value(MASKS, r'static final int WEST = (-?\d+);', 'WEST')
NORTH = _value(MASKS, r'static final int NORTH = (-?\d+);', 'NORTH')
BLOCKS = _value(MASKS, r'static final int BLOCKS = (\d+);', 'BLOCKS')
EAST = _value(MASKS, r'static final int WIDTH = \((\d+) - WEST\) / BLOCKS;', 'WIDTH')
SOUTH = _value(MASKS, r'static final int HEIGHT = \((\d+) - NORTH\) / BLOCKS;', 'HEIGHT')
CELL = _value(ARDA, r'static final int CELL = (\d+);', 'CELL')
ORIGIN_COLUMN = _value(ARDA, r'static final int ORIGIN_COLUMN = (\d+);', 'ORIGIN_COLUMN')
ORIGIN_ROW = _value(ARDA, r'static final int ORIGIN_ROW = (\d+);', 'ORIGIN_ROW')


def main():
    print('masks x %d..%d z %d..%d at %d blocks to the pixel' % (WEST, EAST, NORTH, SOUTH, BLOCKS))
    print('cells %d blocks across, column 0 at x %d, row 0 at z %d'
          % (CELL, ORIGIN_COLUMN * CELL, ORIGIN_ROW * CELL))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
