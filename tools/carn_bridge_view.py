#!/usr/bin/env python3
"""Draws the crag's bridge out of its template: a side elevation and the view from under the span.

Nothing here is a world: it reads `carndum/carn_dum_bridge.nbt` the way a structure block would and
draws the cells it finds, so the drawing cannot drift from the file.

    the side elevation   is a cut at z 2, looking north from the south: the parapet at z 0 stands full
                         height, the kerb slab at z 1 is drawn as the half course it is in front of it,
                         and the walkway at z 2 is the empty cell between. The wood is at z 0 and z 1
                         only, so the cut loses nothing of the arch, which runs the full 16 wide.
    the under view       is the soffit looked up at from below: for every column of the 50 by 16
                         footprint, the lowest block it holds, shaded by how far that column hangs
                         below the deck's bottom - three rows at the springings, one at the centre.

A column of the elevation is one block and a row is one course; the rows are numbered as the template
numbers them, so the walk is the top of row 4 and the arch's springings are row 0.

    python tools/carn_bridge_view.py

writes ``docs/images/carn-dum-bridge.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import grab_build as gb  # noqa: E402

PIECE = HERE / 'src/main/resources/data/tolkienmobs/structure/carndum/carn_dum_bridge.nbt'
OUT = HERE / 'docs/images/carn-dum-bridge.png'

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INSET = (243, 234, 217)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
RULE = (226, 218, 203)
VOID = (241, 238, 231)
W, H = 1280, 900

BRICK = (96, 100, 106)
MOSSY = (88, 101, 90)
CHISEL = (110, 114, 120)
STAIR = (92, 96, 102)
SLAB = (101, 105, 111)
COBBLE = (117, 115, 109)
BUTTON = (134, 132, 125)
WOOD = (158, 132, 94)
TORCH = (198, 152, 84)
FALLBACK = (150, 140, 120)
SOFFIT = (122, 128, 136)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if 'mossy' in key:
        return MOSSY
    if 'chiseled' in key:
        return CHISEL
    if 'stairs' in key:
        return STAIR
    if 'slab' in key:
        return SLAB if 'iron' in key else (139, 136, 128)
    if 'button' in key:
        return BUTTON
    if 'trapdoor' in key:
        return WOOD
    if 'torch' in key:
        return TORCH
    if 'wall' in key or 'cobbled' in key:
        return COBBLE
    if 'iron_stone' in key:
        return BRICK
    return FALLBACK


def shade(rgb, factor):
    return tuple(max(0, min(255, int(round(c * factor)))) for c in rgb)


def font(size, bold=False):
    names = (["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"])
    names += ["arialbd.ttf", "arial.ttf", "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"]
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
    x0, y0, x1, y1 = box
    draw.rounded_rectangle(box, radius=10, fill=CARD, outline=BORDER, width=1)
    text(draw, (x0 + 18, y0 + 14), title, 17, True)
    text(draw, (x0 + 18, y0 + 40), note, 12, False, MUTED)


def read():
    root = gb.read_nbt(PIECE.read_bytes())
    blocks, size = gb.blocks_from_template(root)
    return blocks, size


def elevation(blocks, size, draw, x0, y0, cell, cut=2):
    """The cut at `cut`: the parapet behind, the kerb in front of it, the arch under both."""
    for x in range(size[0]):
        lowest = None
        for y in range(size[1]):
            present = [z for z in range(cut + 1) if (x, y, z) in blocks]
            if not present:
                continue
            lowest = y if lowest is None else min(lowest, y)
            top = y0 + (size[1] - 1 - y) * cell
            left = x0 + x * cell
            for z in present:
                name = blocks[(x, y, z)][0]
                rgb = colour_of(name)
                half = 'slab' in name
                box = (left, top + (cell // 2 if half else 0), left + cell - 1, top + cell - 1)
                draw.rectangle(box, fill=shade(rgb, 0.84 + 0.08 * z), outline=shade(rgb, 0.52))
                if half:
                    draw.line([box[0], box[1], box[2], box[1]], fill=shade(rgb, 0.40), width=2)
        if lowest:
            for y in range(lowest):
                top = y0 + (size[1] - 1 - y) * cell
                draw.rectangle((x0 + x * cell, top, x0 + x * cell + cell - 1, top + cell - 1), fill=VOID)
            draw.line([(x0 + x * cell, y0 + (size[1] - lowest) * cell),
                       (x0 + x * cell + cell, y0 + (size[1] - lowest) * cell)], fill=INK, width=3)
    return True


def soffit(blocks, size, draw, x0, y0, cell):
    """The lowest block in each column, shaded by how far that column hangs under the deck's bottom."""
    low = {}
    for (x, y, z), state in blocks.items():
        if (x, z) not in low or y < low[(x, z)][0]:
            low[(x, z)] = (y, state[0])
    for x in range(size[0]):
        for z in range(size[2]):
            y, name = low[(x, z)]
            hang = 3 - y                                  # 1 row at the centre, 3 at each springing
            base = shade(SOFFIT, 1.24 - 0.17 * (hang - 1))
            left, top = x0 + x * cell, y0 + z * cell
            draw.rectangle((left, top, left + cell - 1, top + cell - 1),
                           fill=base, outline=shade(base, 0.94))
            for nx, nz in ((x + 1, z), (x, z + 1)):
                if (nx, nz) in low and low[(nx, nz)][0] != y:
                    if nx > x:
                        draw.line([(left + cell - 1, top), (left + cell - 1, top + cell - 1)],
                                  fill=shade(base, 0.45), width=2)
                    else:
                        draw.line([(left, top + cell - 1), (left + cell - 1, top + cell - 1)],
                                  fill=shade(base, 0.45), width=2)
    return low


def main():
    blocks, size = read()
    long_, tall, wide = size
    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)

    text(draw, (30, 24), "Carn Dum — the bridge across the crag's slot", 27, True)
    text(draw, (30, 60),
         'Drawn from carndum/carn_dum_bridge.nbt: %d long, %d tall, %d wide, the castle\'s own stone. '
         'Nothing is placed in a world.' % (long_, tall, wide), 13, False, MUTED)

    # ---- the side elevation -------------------------------------------------------------------
    card(draw, (30, 96, W - 30, 486),
         'Side elevation — cut at z 2, looking north: the kerb in front, the parapet behind',
         'One column a block, one row a course; the rows are the template\'s own. The arch runs the full '
         '16 wide, so this cut loses none of it.')

    cell, x0, y0 = 19, 88, 166
    elevation(blocks, size, draw, x0, y0, cell)
    ground = y0 + tall * cell
    draw.line([(x0 - 10, ground), (x0 + long_ * cell, ground)], fill=INK, width=1)

    for y in range(tall):
        row = y0 + (tall - 1 - y) * cell
        text(draw, (x0 - 40, row + 3), 'y %d' % y, 11, False, MUTED)
        draw.line([(x0 - 10, row), (x0 - 4, row)], fill=MUTED, width=1)

    draw.line([(x0, ground + 24), (x0 + long_ * cell, ground + 24)], fill=MUTED, width=1)
    for edge in (x0, x0 + long_ * cell):
        draw.line([(edge, ground + 18), (edge, ground + 30)], fill=MUTED, width=1)
    text(draw, (x0 + long_ * cell // 2 - 46, ground + 30), '%d blocks along the span' % long_, 11, False, MUTED)

    labels = [
        (7, 'coping slab, both edges'),
        (6, 'parapet, cobbled mountain stone'),
        (5, 'kerb slab, half a course, in front'),
        (4, 'deck — the walk is on top of it, y 220'),
        (0, 'springing, row 0: set in the fins\' faces'),
    ]
    lx = x0 + long_ * cell + 16
    for y, message in labels:
        row = y0 + (tall - 1 - y) * cell
        draw.line([(x0 + long_ * cell + 3, row + 7), (lx - 4, row + 7)], fill=RULE, width=1)
        text(draw, (lx, row), message, 11, False, MUTED)

    text(draw, (88, ground + 62),
         'The underside steps up from three rows at each springing to one at the centre — the soffit line, '
         'drawn bold. Stood at 215 the walk is 220 and the springings are three rows above the crown at 212.',
         11, False, MUTED)

    lx, ly = 88, 452
    for name, message, rgb in (('brick', 'iron stone bricks', BRICK), ('moss', 'mossy', MOSSY),
                               ('chisel', 'chiseled', CHISEL), ('cobble', 'cobbled mountain stone', COBBLE),
                               ('wood', 'Fangorn-oak', WOOD), ('torch', 'torch', TORCH)):
        draw.rectangle((lx, ly, lx + 13, ly + 13), fill=rgb, outline=shade(rgb, 0.55))
        text(draw, (lx + 19, ly + 1), message, 11, False, MUTED)
        lx += 22 + int(draw.textlength(message, font=font(11))) + 16

    # ---- the view from under the span ----------------------------------------------------------
    card(draw, (30, 500, W - 30, 866),
         'From under the span — looking up at the soffit, %d by %d' % (long_, wide),
         'The lowest block of every column, shaded by how far it hangs: darkest at the springings, three '
         'rows; lightest at the centre, one.')

    cell = 15
    sx0 = 30 + ((W - 60) - long_ * cell) // 2
    sy0 = 566
    low = soffit(blocks, size, draw, sx0, sy0, cell)
    draw.rectangle((sx0 - 1, sy0 - 1, sx0 + long_ * cell, sy0 + wide * cell), outline=BORDER, width=1)

    for hang, message in ((3, '3 rows - springing'), (2, '2 rows'), (1, '1 row - centre')):
        rgb = shade(SOFFIT, 1.24 - 0.17 * (hang - 1))
        draw.rectangle((46, sy0 + (3 - hang) * 24, 59, sy0 + 13 + (3 - hang) * 24), fill=rgb,
                       outline=shade(rgb, 0.55))
        text(draw, (66, sy0 + (3 - hang) * 24), message, 11, False, MUTED)

    draw.line([(sx0, sy0 + wide * cell + 24), (sx0 + long_ * cell, sy0 + wide * cell + 24)], fill=MUTED, width=1)
    for edge in (sx0, sx0 + long_ * cell):
        draw.line([(edge, sy0 + wide * cell + 18), (edge, sy0 + wide * cell + 30)], fill=MUTED, width=1)
    text(draw, (sx0 + long_ * cell // 2 - 46, sy0 + wide * cell + 30),
         '%d blocks along the span' % long_, 11, False, MUTED)

    for z, message in ((0, 'parapet edge'), (1, 'kerb'), (7, 'walkway, 12 wide')):
        row = sy0 + z * cell
        draw.line([(sx0 + long_ * cell + 3, row + 7), (sx0 + long_ * cell + 12, row + 7)], fill=RULE, width=1)
        text(draw, (sx0 + long_ * cell + 16, row), message, 11, False, MUTED)

    text(draw, (30, H - 22), 'Both views are orthographic, one cell a block; stairs and slabs are drawn at '
         'the shape they hold in the piece, and the bold soffit line is where the masonry stops and the '
         'slot\'s air begins.', 11, False, MUTED)

    img.save(OUT)
    print('wrote %s  (%d x %d)  from %d cells' % (OUT.relative_to(HERE), W, H, len(blocks)))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
