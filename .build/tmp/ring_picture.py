"""Draws what a /tmwall trace at 148 finds round Himbar: the rim it walks, the arc the owner's command laid, and the arc
it left open, on the ground's own shading.

    py -3 -P .build/tmp/ring_picture.py

The window is the one `Contours.trace` reads: it starts 48 blocks past the two points and grows by 48 until the shelf at
148 is closed inside it, to 448 at most.
"""

import pathlib
import sys
from collections import deque

import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage

HERE = pathlib.Path(__file__).resolve().parent
TOOLS = HERE.parent.parent / "tools"
sys.path.insert(0, str(TOOLS))

import carn_shelf_sheet as sheet  # noqa: E402

AT, INSET, THICK = 148, 2, 3
FROM, TO, VIA, GATE = (4424, -7809), (4524, -8045), (4642, -7965), (4501, -7824)
PAD = (4520, -7900)
REACH, MOST_REACH = 48, 448
CROP = (4340, -8120, 400, 400)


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
        print("window x %d..%d z %d..%d (%dx%d): %s columns at %d, open: %s"
              % (x0, x0 + wide - 1, z0, z0 + deep - 1, wide, deep, format(int(cells.sum()), ","), AT, border))
        if not border or reach >= MOST_REACH:
            return x0, z0, wide, deep, drawn, height, water, cells
        reach += REACH


def walk(line, labels, start, end, deep):
    if labels[start[1], start[0]] != labels[end[1], end[0]]:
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
    x0, z0, wide, deep, drawn, height, water, cells = window()
    four = ndimage.generate_binary_structure(2, 1)
    eight = ndimage.generate_binary_structure(2, 2)
    inner = cells
    for _ in range(INSET):
        inner = ndimage.binary_erosion(inner, structure=four, border_value=0)
    line = inner & ~ndimage.binary_erosion(inner, structure=four, border_value=1)
    labels, count = ndimage.label(line, structure=eight)
    ys, xs = np.nonzero(line)

    def near(x, z):
        away = (xs + x0 - x) ** 2 + (ys + z0 - z) ** 2
        at = int(np.argmin(away))
        return (int(xs[at] + x0), int(ys[at] + z0))

    start, end, through = near(*FROM), near(*TO), near(*VIA)
    piece = labels[start[1] - z0, start[0] - x0]
    ring = labels == piece
    print("the from point's rim piece: %s columns of %s in the window, %d pieces"
          % (format(int(ring.sum()), ","), format(int(line.sum()), ","), count))
    print("  from %s, to %s, via %s" % (start, end, through))
    one, two = walk(line, labels, (start[1] - z0, start[0] - x0), (through[1] - z0, through[0] - x0), deep), \
        walk(line, labels, (through[1] - z0, through[0] - x0), (end[1] - z0, end[0] - x0), deep)
    path = one + two[1:] if one and two else []
    print("the command's walk: %d columns; the ring left open: %d" % (len(path), int(ring.sum()) - len(path)))
    shadow = walk(line, labels, (start[1] - z0, start[0] - x0), (end[1] - z0, end[0] - x0), deep)
    print("the same two points with no via: %d columns" % (len(shadow) if shadow else 0))

    always = sheet.paint(height, water, drawn)
    cx, cz, cw, cd = CROP
    picture = np.uint8(np.clip(always[cz - z0:cz - z0 + cd, cx - x0:cx - x0 + cw], 0, 255))
    image = Image.fromarray(picture).convert("RGB")
    draw = ImageDraw.Draw(image)
    done = {(cell[0] + z0, cell[1] + x0) for cell in path}
    for y, x in zip(*np.nonzero(ring)):
        at = (y + z0, x + x0)
        if not (cx <= at[1] < cx + cw and cz <= at[0] < cz + cd):
            continue
        spot = (at[1] - cx, at[0] - cz)
        draw.point(spot, fill=(20, 110, 220) if at in done else (225, 25, 25))
    for name, point, colour in (("from", FROM, (10, 150, 60)), ("to", TO, (150, 20, 200)),
                                ("via", VIA, (250, 150, 10)), ("gate", GATE, (0, 40, 250))):
        x, y = point[0] - cx, point[1] - cz
        draw.ellipse((x - 7, y - 7, x + 7, y + 7), outline=colour, width=3)
        draw.text((x + 10, y - 6), name, fill=colour)
    draw.ellipse((PAD[0] - 155 - cx, PAD[1] - 155 - cz, PAD[0] + 155 - cx, PAD[1] + 155 - cz),
                 outline=(255, 255, 255), width=2)
    out = HERE / "ring.png"
    image.save(out)
    print("wrote %s (blue the wall's arc, red the ring left open, white the pad's 155 radius)" % out)


if __name__ == "__main__":
    main()
