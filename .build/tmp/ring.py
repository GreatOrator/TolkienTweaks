"""What a /tmwall trace at 148 finds round Himbar, and what the owner's command left open.

    py -3 -P .build/tmp/ring.py

The ground is the sheet tool's own reading of the rules, in the window `Contours.trace` reads: 48 blocks past the two
points, grown by 48 until the shelf at 148 is closed inside it, to 448 at most.
"""

import pathlib
import sys
from collections import deque

import numpy as np
from scipy import ndimage

HERE = pathlib.Path(__file__).resolve().parent
TOOLS = HERE.parent.parent / "tools"
sys.path.insert(0, str(TOOLS))

import carn_shelf_sheet as sheet  # noqa: E402

AT, INSET = 148, 2
FROM, TO, VIA, GATE = (4424, -7809), (4524, -8045), (4642, -7965), (4501, -7824)
PAD = (4520, -7900)
REACH, MOST_REACH = 48, 448
EIGHT = np.ones((3, 3), dtype=int)
FOUR = ndimage.generate_binary_structure(2, 1)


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
            return x0, z0, wide, deep, deep, cells
        reach += REACH


def walk(line, labels, start, end, deep):
    if labels[start] != labels[end]:
        return None
    before = np.full(line.shape, -1, dtype=np.int64)
    seen = np.zeros(line.shape, dtype=bool)
    seen[start] = True
    queue = deque([start])
    while queue:
        cell = queue.popleft()
        if cell == end:
            break
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if dy == 0 and dx == 0:
                    continue
                ny, nx = cell[0] + dy, cell[1] + dx
                if not (0 <= ny < line.shape[0] and 0 <= nx < line.shape[1]):
                    continue
                if not line[ny, nx] or seen[ny, nx]:
                    continue
                seen[ny, nx] = True
                before[ny, nx] = cell[0] * deep + cell[1]
                queue.append((ny, nx))
    if not seen[end]:
        return None
    path = []
    cell = end
    while True:
        path.append(cell)
        if cell == start:
            break
        flat = before[cell]
        cell = (flat // deep, flat % deep)
    return path[::-1]


def main():
    x0, z0, wide, deep, _, cells = window()
    inner = cells
    for _ in range(INSET):
        inner = ndimage.binary_erosion(inner, structure=FOUR, border_value=0)
    line = inner & ~ndimage.binary_erosion(inner, structure=FOUR, border_value=1)
    labels, count = ndimage.label(line, structure=EIGHT)
    rows, cols = np.nonzero(line)

    def near(x, z):
        away = (cols + x0 - x) ** 2 + (rows + z0 - z) ** 2
        at = int(np.argmin(away))
        return int(rows[at]), int(cols[at])

    start, end, through, gate = near(*FROM), near(*TO), near(*VIA), near(*GATE)
    piece = labels[start]
    ring = labels == piece
    ring_rows, ring_cols = np.nonzero(ring)
    away = np.hypot(ring_cols + x0 - PAD[0], ring_rows + z0 - PAD[1])
    print("window x %d..%d z %d..%d: %s columns at %d in %d rim pieces"
          % (x0, x0 + wide - 1, z0, z0 + deep - 1, format(int(cells.sum()), ","), AT, count))
    print("the from point's rim: %s columns, x %d..%d, z %d..%d, %.0f..%.0f from Himbar's centre (%.0f average)"
          % (format(len(ring_rows), ","), ring_cols.min() + x0, ring_cols.max() + x0,
             ring_rows.min() + z0, ring_rows.max() + z0, away.min(), away.max(), away.mean()))
    print("  from %s, to %s, via %s, gate %s"
          % tuple((int(c + x0), int(r + z0)) for r, c in (start, end, through, gate)))

    one = walk(line, labels, start, through, deep)
    two = walk(line, labels, through, end, deep)
    if not one or not two:
        print("  no walk joins the three points")
        return
    path = one + two[1:]
    laid = np.zeros(ring.shape, dtype=bool)
    for cell in path:
        laid[cell] = True
    print("the command's walk: %d steps, %d columns stood (%d of them in the ring), from %s to %s"
          % (len(path), int(laid.sum()), int((laid & ring).sum()),
             tuple(int(v) for v in (path[0][1] + x0, path[0][0] + z0)),
             tuple(int(v) for v in (path[-1][1] + x0, path[-1][0] + z0))))
    short = walk(line, labels, start, end, deep)
    print("  the same two points with no via: %d columns" % (len(short) if short else 0))

    open_cells = ring & ~laid
    parts, parts_count = ndimage.label(open_cells, structure=EIGHT)
    sizes = ndimage.sum(open_cells, parts, range(1, parts_count + 1))
    big = int(np.argmax(sizes)) + 1
    print("the ring left open: %d columns, in %d pieces; the longest holds %d"
          % (int(open_cells.sum()), parts_count, int(sizes[big - 1])))
    reach = ndimage.distance_transform_edt(~laid)
    far = np.where(parts == big, reach, 0.0)
    pick = np.unravel_index(int(np.argmax(far)), far.shape)
    print("  the middle of the open arc, %d columns from the wall: %d, %d"
          % (int(far[pick]), pick[1] + x0, pick[0] + z0))
    print("  the open arc runs x %d..%d, z %d..%d"
          % (ring_cols[parts[ring_rows, ring_cols] == big].min() + x0,
             ring_cols[parts[ring_rows, ring_cols] == big].max() + x0,
             ring_rows[parts[ring_rows, ring_cols] == big].min() + z0,
             ring_rows[parts[ring_rows, ring_cols] == big].max() + z0))

    # the pad's own rim, for the comparison: the edge of its outline at 148
    XX, ZZ = np.meshgrid(np.arange(x0, x0 + wide), np.arange(z0, z0 + deep))
    own = sheet.out_field(XX, ZZ, (PAD[0], PAD[1], 155, AT, 100, 0))
    edge = (own <= 0.0) & ~ndimage.binary_erosion(own <= 0.0, structure=FOUR, border_value=1)
    print("Himbar's own outline: %s columns, %.0f blocks round" % (format(int(edge.sum()), ","), float(edge.sum())))


if __name__ == "__main__":
    main()
