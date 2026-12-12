#!/usr/bin/env python3
"""Draws the road arch out of its template, square on, so the crown can be read before it is placed.

Nothing here is a world: it reads `carn_road_arch_point.nbt` from the pack's structure folder the way a
structure block would and draws the cells it finds, so the drawing cannot drift from the file.

**The file is the owner's version**, cut back out of the Mod Test world on 12 December 2026: two legs of
fangorn oak on cracked stone feet, a curve that closes to a one-block stair point, iron bars in the
spandrel and a `morgul_lantern` on each side at row 8. The kit's other arch, `carn_road_arch`, is not
used; the owner kept the point.

    the elevation  is the frame seen square on, one column a block and one row a course, stood on the
                   ground line, so the point and the bars read as they do over the road.
    the legend     names every block the file holds.

Stairs are drawn as stairs, half-block high on their low side, so the point reads as a point.

    python tools/carn_road_arch_view.py

writes ``docs/images/carn-road-arch.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402

FOLDER = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE / 'docs/images/carn-road-arch.png'

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 1400, 760

FRAME = (118, 96, 68)
ACCENT = (176, 156, 124)
STEP = (150, 126, 90)
STONE = (117, 115, 109)
CRACK = (104, 102, 96)
BARS = (58, 58, 62)
LIGHT = (168, 196, 116)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if key.startswith('stairs_fangornoak') or key.startswith('stairs_'):
        return STEP
    if key.startswith('stripped'):
        return ACCENT
    if 'bars' in key:
        return BARS
    if 'lantern' in key:
        return LIGHT
    if 'cracked' in key:
        return CRACK
    if 'cobbled' in key:
        return STONE
    return FRAME


def shade(rgb, factor):
    return tuple(max(0, min(255, int(round(c * factor)))) for c in rgb)


def font(size, bold=False):
    names = (["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"])
    names += ["arialbd.ttf", "arial.ttf", "DejaVuSans.ttf"]
    for name in names:
        for root in ("C:/Windows/Fonts/", "/usr/share/fonts/truetype/", ""):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def card(draw, box, title, note):
    draw.rounded_rectangle(box, radius=10, fill=CARD, outline=BORDER, width=1)
    text(draw, (box[0] + 18, box[1] + 14), title, 16, True)
    text(draw, (box[0] + 18, box[1] + 40), note, 12, False, MUTED)


def read(name):
    root = gb.read_nbt((FOLDER / (name + '.nbt')).read_bytes())
    blocks, size = gb.blocks_from_template(root)
    return blocks, size


def cell(draw, left, top, size, state, capped=False):
    """One block, as the elevation sees it: a slab is half high, a stair is half high on its low side."""
    name, props = state
    rgb = colour_of(name)
    right, bottom = left + size - 1, top + size - 1
    edge = shade(rgb, 0.55)
    if 'slab' in name:
        draw.rectangle((left, top + size // 2, right, bottom), fill=rgb, outline=edge)
        return
    if name.split(':', 1)[-1].startswith('stairs'):
        facing = dict(props).get('facing', 'east')
        half = size // 2
        if capped:
            draw.rectangle((left, top, right, bottom), fill=rgb, outline=edge)
            line = shade(rgb, 0.58)
            if facing == 'west':
                draw.line([(left + half, top + half), (right, top + half)], fill=line)
            else:
                draw.line([(left, top + half), (left + half, top + half)], fill=line)
            draw.line([(left + half, top + half), (left + half, bottom)], fill=line)
            return
        if facing == 'west':
            points = [(left, top), (left + half, top), (left + half, top + half),
                      (right, top + half), (right, bottom), (left, bottom)]
        else:
            points = [(left, bottom), (left, top + half), (left + half, top + half),
                      (left + half, top), (right, top), (right, bottom)]
        draw.polygon(points, fill=rgb, outline=edge)
        return
    draw.rectangle((left, top, right, bottom), fill=rgb, outline=edge)


def elevation(draw, blocks, size, x0, y0, step):
    for y in range(size[1]):
        for x in range(size[0]):
            if (x, y, 0) in blocks:
                cell(draw, x0 + x * step, y0 + (size[1] - 1 - y) * step, step, blocks[(x, y, 0)],
                     (x, y + 1, 0) in blocks)


def legend(draw, blocks, x, y):
    seen = []
    for state in blocks.values():
        if state[0] not in seen:
            seen.append(state[0])
    for name in sorted(seen):
        rgb = colour_of(name)
        draw.rectangle((x, y, x + 11, y + 11), fill=rgb, outline=shade(rgb, 0.55))
        text(draw, (x + 16, y - 2), name.split(':', 1)[-1], 10, False, MUTED)
        x += 16 + int(draw.textlength(name.split(':', 1)[-1], font=font(10))) + 22


def main():
    blocks, size = read('carn_road_arch_point')
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)

    text(draw, (30, 20), 'Carn Dum - the road arch, the keeper', 27, True)
    text(draw, (30, 56),
         'The owner\'s version, cut from the Mod Test world: %d wide, %d tall, %d deep, %d cells, the road '
         'clear through the middle.' % (size[0], size[1], size[2], len(blocks)), 12, False, MUTED)
    legend(draw, blocks, 30, 88)

    card(draw, (30, 112, W - 30, H - 60), 'Seen square on',
         'one column a block, one row a course, stood on the ground line')
    step = 34
    span = size[0] * step
    ground = H - 132
    x0 = 30 + ((W - 60) - span) // 2
    y0 = ground - size[1] * step
    elevation(draw, blocks, size, x0, y0, step)
    draw.line([(x0 - 16, ground), (x0 + span + 16, ground)], fill=INK, width=1)
    for y in range(size[1]):
        text(draw, (x0 - 40, y0 + (size[1] - 1 - y) * step + 10), 'y %d' % y, 10, False, MUTED)
    text(draw, (x0, ground + 8), 'the road runs through at y 0', 11, False, MUTED)
    text(draw, (x0 + span - 250, ground + 8),
         'iron bars fill the spandrel; a lantern hangs each side at y 8', 11, False, MUTED)

    text(draw, (30, H - 34),
         'Place it with /place template tolkienmobs:carndum/carn_road_arch_point. The kit\'s other arch is not used: '
         'the owner kept this one. Not seen in a world.', 11, False, MUTED)

    img.save(OUT)
    print('wrote %s  (%d x %d)  from %d cells'
          % (OUT.relative_to(HERE), W, H, len(blocks)))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
