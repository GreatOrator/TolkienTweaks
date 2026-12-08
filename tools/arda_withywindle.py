"""Draws the Withywindle where it runs: the Old Forest's middle to the Brandywine.

The sheet is the masks' own answer, read the way `ArdaMasks` reads them - the coarse rivers over the cell,
the fine `withywindle.png` inside its window - with the ground shaded by `height.png` so the course can be
read against the wood and the two rivers either side of it. The channel is the part of the fine sheet that
is not the coarse water resampled under it, so the Brandywine and the Gwathlo keep their own colour and the
window itself is not drawn as a rectangle.

    python tools/arda_withywindle.py --out docs/images/arda-withywindle.png

The /tmtp point is `ArdaMap.anchor(Country.OLD_FOREST)`; the window, the course and the width come out of
`tools/arda_masks.py` rather than being copied here.
"""
import argparse
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import arda_cells  # noqa: E402  (beside this file, not installed)
import arda_frame  # noqa: E402
import arda_masks  # noqa: E402

ASSETS = "src/main/resources/assets/tolkienmobs/arda/"
WEST, NORTH, BLOCKS = arda_frame.WEST, arda_frame.NORTH, arda_frame.BLOCKS
WATER = arda_masks.WATER / 255.0
ANCHOR = (1792, -3072)                   # /tmtp oldforest: ArdaMap.anchor(Country.OLD_FOREST)
MOUTH = arda_masks.WITHY_POINTS[-1]
LAND_LOW, LAND_HIGH = (96, 128, 84), (172, 156, 124)
RIVER = (58, 118, 186)
WITHY = (26, 74, 154)
WITHY_EDGE = (14, 40, 92)
INK = (24, 30, 38)
HEADER = 108


def load(name):
    return np.array(Image.open(ASSETS + name).convert("L")).astype(np.float64)


def channel():
    """The Withywindle's own cells on the fine sheet, read off the course the bake paints."""
    fine = load("withywindle.png")
    wide = (arda_masks.WITHY_X1 - arda_masks.WITHY_X0) // arda_masks.WITHY_BLOCKS
    deep = (arda_masks.WITHY_Z1 - arda_masks.WITHY_Z0) // arda_masks.WITHY_BLOCKS
    xs = np.broadcast_to((arda_masks.WITHY_X0 + np.arange(wide) * arda_masks.WITHY_BLOCKS
                          + arda_masks.WITHY_BLOCKS / 2.0)[None, :], (deep, wide))
    zs = np.broadcast_to((arda_masks.WITHY_Z0 + np.arange(deep) * arda_masks.WITHY_BLOCKS
                          + arda_masks.WITHY_BLOCKS / 2.0)[:, None], (deep, wide))
    wet = np.zeros((deep, wide), dtype=bool)
    course = arda_masks._course(arda_masks.WITHY_POINTS)
    for (ax, az), (bx, bz) in zip(course, course[1:]):
        away, _ = arda_masks._band(xs, zs, ax, az, bx, bz)
        wet |= away <= arda_masks.WITHY_WIDTH / 2.0
    return fine > 100, wet


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--x", nargs=2, type=int, default=[1050, 2150])
    parser.add_argument("--z", nargs=2, type=int, default=[-3650, -2520])
    parser.add_argument("--step", type=int, default=1)
    parser.add_argument("--out", default="run/arda-withywindle.png")
    args = parser.parse_args()

    x0, x1 = args.x
    z0, z1 = args.z
    xs = np.arange(x0, x1, args.step) + args.step / 2.0
    zs = np.arange(z0, z1, args.step) + args.step / 2.0
    columns = ((xs - WEST) // BLOCKS).astype(int)
    rows = ((zs - NORTH) // BLOCKS).astype(int)

    height = load("height.png")[rows][:, columns]
    rivers = load("rivers.png")[rows][:, columns] / 255.0 >= WATER
    lakes = load("lakes.png")[rows][:, columns] / 255.0 >= WATER

    # The fine sheet answers inside its own window, exactly as ArdaMasks.river() does.
    fine, wet = channel()
    fine_columns = np.clip(np.floor((xs - arda_masks.WITHY_X0) / arda_masks.WITHY_BLOCKS).astype(int),
                           0, fine.shape[1] - 1)
    fine_rows = np.clip(np.floor((zs - arda_masks.WITHY_Z0) / arda_masks.WITHY_BLOCKS).astype(int),
                        0, fine.shape[0] - 1)
    inside_x = (xs >= arda_masks.WITHY_X0) & (xs < arda_masks.WITHY_X1)
    inside_z = (zs >= arda_masks.WITHY_Z0) & (zs < arda_masks.WITHY_Z1)
    window = inside_z[:, None] & inside_x[None, :]
    fine_water = window & fine[fine_rows][:, fine_columns]
    stream = window & wet[fine_rows][:, fine_columns]

    low, high = np.percentile(height, 1), np.percentile(height, 99)
    shade = np.clip((height - low) / max(1.0, high - low), 0.0, 1.0)[:, :, None]
    picture = (np.array(LAND_LOW) * (1.0 - shade) + np.array(LAND_HIGH) * shade)
    # A gentle relief so the ground reads: the drawing's own fall, lit from the north-west.
    along_z, along_x = np.gradient(height)
    relief = np.clip(1.0 - (along_x * 0.6 + along_z * 0.6) / 6.0, 0.82, 1.18)[:, :, None]
    picture = np.clip(picture * relief, 0, 255).astype(np.uint8)
    picture[rivers | lakes | fine_water] = RIVER
    edge = np.zeros_like(stream)
    for shift_x, shift_z in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        edge |= np.roll(np.roll(stream, shift_z, axis=0), shift_x, axis=1)
    picture[edge & ~stream] = WITHY_EDGE
    picture[stream] = WITHY

    width, depth = len(xs), len(zs)
    image = Image.new("RGB", (width, depth + HEADER), (250, 250, 245))
    image.paste(Image.fromarray(picture), (0, HEADER))
    draw = ImageDraw.Draw(image)
    try:
        font = ImageFont.load_default(size=19)
        small = ImageFont.load_default(size=15)
        title = ImageFont.load_default(size=25)
    except TypeError:                                     # Pillow before 10
        font = small = title = ImageFont.load_default()

    def at(block_x, block_z):
        return ((block_x - x0) / float(args.step), HEADER + (block_z - z0) / float(args.step))

    def text(spot, words, face=font, fill=INK, halo=(250, 250, 245)):
        draw.text(spot, words, font=face, fill=fill, stroke_width=3, stroke_fill=halo)

    def dot(block_x, block_z, radius=5, fill=(190, 40, 40)):
        px, pz = at(block_x, block_z)
        draw.ellipse([px - radius, pz - radius, px + radius, pz + radius], fill=(250, 250, 245))
        draw.ellipse([px - radius + 1, pz - radius + 1, px + radius - 1, pz + radius - 1], fill=fill)

    text((14, 8), "The Withywindle", title, INK, (250, 250, 245))
    text((14, 42), "Arda, x and z in blocks; drawn from rivers.png, withywindle.png and height.png",
         small, (70, 76, 84))
    text((14, 60), "a spring in the wood's north, past Tom's house and the willow, to the Brandywine, 9 blocks wide", small, (70, 76, 84))

    legend_x = 14
    draw.rectangle([legend_x, 84, legend_x + 22, 98], fill=RIVER)
    text((legend_x + 30, 81), "drawn water", small, (40, 46, 52))
    draw.rectangle([legend_x + 150, 84, legend_x + 172, 98], fill=WITHY)
    text((legend_x + 180, 81), "the Withywindle", small, (40, 46, 52))
    draw.ellipse([legend_x + 330, 83, legend_x + 344, 97], fill=(190, 40, 40))
    text((legend_x + 352, 81), "/tmtp oldforest", small, (40, 46, 52))

    # The wood the stream runs through, as `ArdaMap.draw()` fills it, so the course can be read against
    # the country it is meant to be in rather than against bare ground.
    for c0, r0, c1, r1 in arda_cells.fills({"OLD_FOREST"}).get("OLD_FOREST", []):
        west, north = arda_cells.cell_box(c0, r0)[0], arda_cells.cell_box(c0, r0)[1]
        east, south = arda_cells.cell_box(c1, r1)[2], arda_cells.cell_box(c1, r1)[3]
        corner = [at(west, north), at(east, north), at(east, south), at(west, south)]
        for start, end in zip(corner, corner[1:] + corner[:1]):
            length = max(1.0, ((end[0] - start[0]) ** 2 + (end[1] - start[1]) ** 2) ** 0.5)
            for step in range(0, int(length), 18):
                share, tail = step / length, min(1.0, (step + 10) / length)
                draw.line([(start[0] + (end[0] - start[0]) * share, start[1] + (end[1] - start[1]) * share),
                           (start[0] + (end[0] - start[0]) * tail, start[1] + (end[1] - start[1]) * tail)],
                          fill=(70, 96, 48), width=3)
        text(at(west + 12, south - 34), "OLD FOREST  columns %d-%d  rows %d-%d" % (c0, c1, r0, r1),
             small, (52, 72, 36))

    text(at(1580, -3060), "WITHYWINDLE", font, (16, 44, 96))
    text(at(1180, -3390), "BRANDYWINE", font, (16, 44, 96))
    text(at(MOUTH[0] - 40, MOUTH[1] + 30), "the mouth, %d, %d" % MOUTH, small, INK)
    text(at(ANCHOR[0] + 24, ANCHOR[1] + 24), "the /tmtp point, %d, %d" % ANCHOR, small, (150, 30, 30))
    dot(*ANCHOR)
    dot(MOUTH[0], MOUTH[1], 4, (210, 120, 30))

    for block_x in range(1200, x1, 200):
        px, _ = at(block_x, z0)
        draw.line([px, HEADER, px, HEADER + 8], fill=INK, width=1)
        text((px + 4, HEADER + 10), "%d" % block_x, small, (40, 46, 52))
    for block_z in range(z0 + 100, z1, 100):
        _, pz = at(x0, block_z)
        draw.line([0, pz, 8, pz], fill=INK, width=1)
        text((12, pz - 8), "%d" % block_z, small, (40, 46, 52))

    bar = 500 / float(args.step)
    base = depth + HEADER - 26
    draw.line([130, base, 130 + bar, base], fill=INK, width=3)
    draw.line([130, base - 5, 130, base + 5], fill=INK, width=3)
    draw.line([130 + bar, base - 5, 130 + bar, base + 5], fill=INK, width=3)
    text((134, base - 30), "500 blocks", small, INK)
    arrow = depth + HEADER - 70
    draw.line([width - 34, arrow + 46, width - 34, arrow + 8], fill=INK, width=3)
    draw.polygon([(width - 34, arrow - 2), (width - 42, arrow + 18), (width - 26, arrow + 18)],
                 fill=INK)
    draw.text((width - 42, arrow + 52), "N", font=font, fill=INK, stroke_width=3,
              stroke_fill=(250, 250, 245))

    os.makedirs(os.path.dirname(args.out) or ".", exist_ok=True)
    image.save(args.out)
    print("%s  %dx%d  step %d blocks  channel %d columns  window %d water columns  anchor %s mouth %s"
          % (args.out, image.size[0], image.size[1], args.step, int(stream.sum()), int(fine_water.sum()),
             ANCHOR, MOUTH))


if __name__ == "__main__":
    main()
