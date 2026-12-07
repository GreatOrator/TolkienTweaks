#!/usr/bin/env python3
"""Draws both Fasach field belts with the pads the four steadings and their barn were given.

    python tools/carn_fasach_view.py

writes ``docs/images/carn-dum-fasach-pads.png``: each belt as the drawn ground, its wet corners, and the five
footprints on the ground `arda_scout` reported level. The pads come through `arda_holds` out of
`ArdaHolds`, so the sheet and the ground the fields are refused follow one table, and a rectangle
is the one the refusal covers - rounded down at the middle, not half a block either side of it.
"""
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import arda_districts  # noqa: E402
import arda_ground  # noqa: E402
import arda_holds  # noqa: E402
import arda_scout  # noqa: E402
import carn_wall_kit_view as v  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-fasach-pads.png'
W, H = 1280, 700
# The two belts, read out of `ArdaDistricts` by `arda_districts`: no second copy of their rectangles.
BELTS = [('-'.join(part.capitalize() for part in name.split('_')), (west, east, north, south))
         for name, group, west, north, east, south in arda_districts.places() if group == 'fasach']
PADS = arda_holds.pads()


def widths():
    """The pad widths the caption quotes, as one phrase: they are the pads' own, not a second list."""
    wide = [str(pad.width) for pad in PADS]
    return ', '.join(wide[:-1]) + ' and ' + wide[-1]

sx, ox, sz, oz = arda_scout.calibration()
river = arda_scout.raster('river') > 100
lake = arda_scout.raster('lake') > 100


def wet(x, z):
    column = int(np.clip((x - ox) / sx, 0, river.shape[1] - 1))
    row = int(np.clip((z - oz) / sz, 0, river.shape[0] - 1))
    return bool(river[row, column] or lake[row, column])


def shade(height, low, high):
    t = (height - low) / max(1.0, high - low)
    t = round(t * 5) / 5  # in bands, so the relief reads as steps rather than a wash
    return (int(150 + 84 * t), int(176 + 48 * t), int(138 + 40 * t))


def belt(paint, name, box, left, top, scale):
    x0, x1, z0, z1 = box
    heights = [[arda_ground.heights(x, z) for z in range(z0, z1 + 1, 4)] for x in range(x0, x1 + 1, 4)]
    flat = np.array(heights, dtype=float)
    low, high = float(flat.min()), float(flat.max())
    for i, x in enumerate(range(x0, x1 + 1, 4)):
        for j, z in enumerate(range(z0, z1 + 1, 4)):
            px = left + (x - x0) * scale
            py = top + (z - z0) * scale
            colour = (128, 150, 176) if wet(x, z) else shade(float(heights[i][j]), low, high)
            paint.rectangle([px, py, px + 4 * scale, py + 4 * scale], fill=colour)
    paint.rectangle([left, top, left + (x1 - x0) * scale, top + (z1 - z0) * scale],
                    outline=(120, 112, 92), width=2)
    paint.text((left + 4, top - 18), 'ground %d to %d' % (low, high), font=v.font(10), fill=v.MUTED)
    paint.text((left + 4, top + 4), 'N', font=v.font(10, True), fill=(60, 58, 54))
    paint.line([left + 8, top + 22, left + 8, top + 38], fill=(60, 58, 54), width=2)
    return left, top


def main():
    img = Image.new('RGB', (W, H), v.PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), 'The Fasach belts, and where the five pieces stand', font=v.font(27, True),
              fill=v.INK)
    draw.text((30, 58), 'Each pad is the flattest dry square in its belt that holds the piece: read with '
                        '`arda_scout` at %s wide.' % widths(),
              font=v.font(13), fill=v.MUTED)

    scale = 3.25
    for index, (name, box) in enumerate(BELTS):
        card = (30, 86, 630, 566) if index == 0 else (650, 86, 1250, 566)
        draw.rounded_rectangle(card, radius=10, fill=v.CARD, outline=v.BORDER, width=1)
        draw.text((card[0] + 14, 96), name, font=v.font(15, True), fill=v.INK)
        draw.text((card[0] + 14, 117), 'x %d..%d  z %d..%d' % box, font=v.font(10), fill=v.MUTED)
        paint = ImageDraw.Draw(img)
        left, top = belt(paint, name, box, card[0] + 40, 150, scale)
        for tag, pad in enumerate(PADS, 1):
            if not (box[0] <= pad.centre_x <= box[1] and box[2] <= pad.centre_z <= box[3]):
                continue
            px = left + (pad.west - box[0]) * scale
            py = top + (pad.north - box[2]) * scale
            paint.rectangle([px, py, px + pad.width * scale, py + pad.depth * scale],
                            outline=(40, 38, 34), width=2)
            mx = px + pad.width * scale / 2
            my = py + pad.depth * scale / 2
            paint.rectangle([mx - 4, my - 4, mx + 4, my + 4], fill=(196, 78, 64))
            paint.text((px + 8, py + pad.depth * scale + 3), str(tag), font=v.font(13, True),
                       fill=(40, 38, 34))

    draw.rounded_rectangle((30, 572, 1250, 660), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    for i, pad in enumerate(PADS, 1):
        column = (i - 1) % 2
        row = (i - 1) // 2
        draw.text((44 + column * 606, 584 + row * 22), '%d  %-22s %d by %d  at %d, %d'
                  % (i, pad.piece, pad.width, pad.depth, pad.centre_x, pad.centre_z),
                  font=v.font(11), fill=v.INK)
    draw.text((30, 670), 'Heights from `arda_ground`, wet squares from the drawing\'s river and lake layers; '
                         'blue is water. Nothing is placed in a world.', font=v.font(11), fill=v.MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
