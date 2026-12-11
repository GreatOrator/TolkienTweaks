"""Checks the round walk `Contours.ring` copies: every column of the rim once, and the ends beside each other.

    py -3 -P .build/tmp/ring_check.py
"""

import pathlib
import sys

import numpy as np
from scipy import ndimage

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent.parent / "tools"))

import carn_shelf_sheet as sheet  # noqa: E402

AT, INSET = 148, 2
FROM, TO = (4424, -7809), (4524, -8045)
REACH, MOST_REACH = 48, 448
FOUR = ndimage.generate_binary_structure(2, 1)
EIGHT = np.ones((3, 3), dtype=int)


def window():
    reach = max(REACH, max(abs(TO[0] - FROM[0]), abs(TO[1] - FROM[1])) + REACH)
    while True:
        x0 = min(FROM[0], TO[0]) - reach
        z0 = min(FROM[1], TO[1]) - reach
        wide = abs(TO[0] - FROM[0]) + 2 * reach + 1
        deep = abs(TO[1] - FROM[1]) + 2 * reach + 1
        drawn, made, shelf, rock, water = sheet.ground(x0, z0, wide, deep)
        height = np.rint(np.maximum(shelf, rock)).astype(int)
        cells = height == AT
        border = cells[0, :].any() or cells[-1, :].any() or cells[:, 0].any() or cells[:, -1].any()
        if not border or reach >= MOST_REACH:
            return x0, z0, wide, deep, cells
        reach += REACH


def ring(piece, wide, deep, start, held):
    """The walk `Contours.ring` makes: keep to the run, and back out of a corner."""
    walked = np.zeros(piece.shape, dtype=bool)
    path = []
    stack = [(start[0], start[1], 0, 0)]
    walked[start] = True
    path.append((start[0], start[1]))
    backs = 0
    while stack:
        y, x, run_y, run_x = stack[-1]
        best, best_turn = None, None
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if dy == 0 and dx == 0:
                    continue
                ny, nx = y + dy, x + dx
                if not (0 <= ny < piece.shape[0] and 0 <= nx < piece.shape[1]):
                    continue
                if not piece[ny, nx] or walked[ny, nx]:
                    continue
                turn = dy * run_y + dx * run_x
                if best_turn is None or turn > best_turn:
                    best, best_turn = (ny, nx, dy, dx), turn
        if best is None:
            stack.pop()
            backs += 1
            continue
        ny, nx, dy, dx = best
        walked[ny, nx] = True
        path.append((ny, nx))
        stack.append((ny, nx, dy, dx))
    return path, backs


def main():
    x0, z0, wide, deep, cells = window()
    inner = cells
    for _ in range(INSET):
        inner = ndimage.binary_erosion(inner, structure=FOUR, border_value=0)
    line = inner & ~ndimage.binary_erosion(inner, structure=FOUR, border_value=1)
    labels, count = ndimage.label(line, structure=EIGHT)
    rows, cols = np.nonzero(line)
    away = (cols + x0 - FROM[0]) ** 2 + (rows + z0 - FROM[1]) ** 2
    start = (int(rows[np.argmin(away)]), int(cols[np.argmin(away)]))
    piece = labels == labels[start]
    held = int(piece.sum())
    print("the rim the from point stands on: %d columns of %d in the window, %d pieces"
          % (held, int(line.sum()), count))
    # is the rim a closed band? every cell of a closed one has a neighbour each way along it
    near = ndimage.convolve(piece.astype(int), np.ones((3, 3), dtype=int), mode="constant") - piece
    degree = np.where(piece, near, 0)
    tips = int(((degree == 1) & piece).sum())
    print("neighbours a cell of the rim has: 1 on %d cells, 2 on %d, 3 or more on %d"
          % (tips, int(((degree == 2) & piece).sum()), int(((degree >= 3) & piece).sum())))
    print("  a closed band has no cell with one neighbour: %s" % (tips == 0))

    path, backs = ring(piece, wide, deep, start, held)
    print("the round walk: %d columns, %d cells of the rim not walked, %d backs out of a corner"
          % (len(path), held - len(set(path)), backs))
    print("  every cell once: %s" % (len(path) == held == len(set(path))))
    first, last = path[0], path[-1]
    print("  the last column stands beside the first: %s (%s and %s)"
          % (max(abs(first[0] - last[0]), abs(first[1] - last[1])) <= 1,
             (first[1] + x0, first[0] + z0), (last[1] + x0, last[0] + z0)))
    print("  it reaches x %d..%d, z %d..%d"
          % (min(c for _, c in path) + x0, max(c for _, c in path) + x0,
             min(r for r, _ in path) + z0, max(r for r, _ in path) + z0))
    print("  over %d columns, so %d towers by the hundred with none on the ends"
          % (len(path), (len(path) + 99) // 100))


if __name__ == "__main__":
    main()
