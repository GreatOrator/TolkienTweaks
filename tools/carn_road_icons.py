#!/usr/bin/env python3
"""Draws a plan icon for each of the six iron road pieces, to paste into the layout PSDs.

The owner asked on 15 December 2026 for icons of the iron road pieces so he can represent them in the
PSD. Each icon is drawn from its template the way a structure block reads it, seen from above, north up,
at three pixels a block: the scale of the Balchorth true-size PSD, so an icon pasted at 100% sits on the
grid. The frame is the template's own frame (west and north block at the top-left), with a see-through
background and no border.

    docs/images/carn-dum-tiles/carn_road_straight_iron.png     6 x 16 blocks  18 x 48 px
    docs/images/carn-dum-tiles/carn_road_corner_iron.png       6 x 6 blocks   18 x 18 px
    docs/images/carn-dum-tiles/carn_road_t_iron.png            12 x 12 blocks 36 x 36 px
    docs/images/carn-dum-tiles/carn_road_cross_iron.png        6 x 6 blocks   18 x 18 px
    docs/images/carn-dum-tiles/carn_road_steps_iron.png        6 x 6 blocks   18 x 18 px
    docs/images/carn-dum-tiles/carn_road_arch_point_iron.png   12 x 2 blocks  36 x 6 px

The colours are the plan's, not the game's: the kerb cap is pale, the gutter stair dark, the worn stone
light, the cobble mid, the mossy cobble green-grey, and the steps run from dark at the lowest riser to
light at the top. The arch uses wood browns, dark bars and a lantern orange. The sheet
`docs/images/carn-iron-road-icons.png` shows all six at three times the icon size with their sizes.

    python tools/carn_road_icons.py
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
sys.path.insert(0, str(HERE))

import grab_build as gb  # noqa: E402

BASE = ROOT / 'src/main/resources/data/tolkienmobs/structure/carndum'
TILES = ROOT / 'docs/images/carn-dum-tiles'
SHEET = ROOT / 'docs/images/carn-iron-road-icons.png'
SCALE = 3
PIECES = ('straight', 'corner', 't', 'cross', 'steps', 'arch_point')

PAGE = (250, 246, 238)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
BORDER = (228, 219, 203)

KERB = (222, 210, 188)
COBBLE = (124, 114, 102)
MOSS = (106, 118, 94)
SMOOTH = (146, 136, 124)
WORN = (182, 166, 144)
GUTTER = (62, 54, 48)
STEP_RAMP = [(70, 60, 52), (98, 86, 74), (124, 110, 94), (150, 134, 114), (176, 156, 132), (202, 180, 150)]

ARCH = {
    'log_fangornoak': (108, 80, 54),
    'stripped_log_fangornoak': (172, 138, 100),
    'morguliron_bars': (60, 60, 68),
    'morgul_lantern': (238, 176, 76),
    'stairs_fangornoak': (142, 110, 78),
    'stairs_cracked_iron_stone_bricks': (104, 98, 92),
    'cobbled_iron_stone': COBBLE,
}


def colour(piece, name, top_y):
    """The plan colour of the top block in one column."""
    short = name.split(':', 1)[-1]
    if piece == 'arch_point':
        return ARCH.get(short, COBBLE)
    if short.startswith('slab'):
        return KERB
    if piece == 'steps' and short.startswith('stairs'):
        return STEP_RAMP[max(0, min(len(STEP_RAMP) - 1, top_y))]
    if short.startswith('stairs'):
        return GUTTER
    if short == 'iron_stone':
        return WORN
    if short == 'mossy_cobbled_iron_stone':
        return MOSS
    if short == 'smooth_iron_stone':
        return SMOOTH
    return COBBLE


def read(piece):
    root = gb.read_nbt((BASE / ('carn_road_' + piece + '_iron.nbt')).read_bytes())
    blocks, size = gb.blocks_from_template(root)
    return blocks, size


def icon(piece, blocks, size):
    """The piece's frame at SCALE pixels a block, north up, see-through where there is no block."""
    img = Image.new('RGBA', (size[0] * SCALE, size[2] * SCALE), (0, 0, 0, 0))
    paint = ImageDraw.Draw(img)
    for z in range(size[2]):
        for x in range(size[0]):
            tops = [(y, state) for (bx, y, bz), state in blocks.items() if bx == x and bz == z]
            if not tops:
                continue
            top_y, state = max(tops, key=lambda row: row[0])
            rgb = colour(piece, state[0], top_y)
            px, py = x * SCALE, z * SCALE
            paint.rectangle([px, py, px + SCALE - 1, py + SCALE - 1], fill=rgb + (255,))
    return img


def font(size, bold=False):
    names = ['segoeuib.ttf', 'segoeui.ttf'] if bold else ['segoeui.ttf']
    names += ['arialbd.ttf', 'arial.ttf', 'DejaVuSans.ttf']
    for name in names:
        for root in ('C:/Windows/Fonts/', '/usr/share/fonts/truetype/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def sheet(icons):
    zoom = 3
    pad, gap, card_w = 24, 14, 178
    top = 92
    tall = max(img.size[1] * zoom for _, _, _, img in icons)
    width = pad * 2 + card_w * len(icons) + gap * (len(icons) - 1)
    height = top + tall + 64
    img = Image.new('RGB', (width, height), PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((pad, 18), 'Carn Dum - iron road pieces, plan icons at 3 pixels a block', font=font(22, True), fill=INK)
    draw.text((pad, 50),
              'Each icon is its template seen from above, north up, at the Balchorth PSD scale (3 pixels a block). '
              'Paste one at 100% and it lands on the grid. Shown here at three times the icon size.',
              font=font(11), fill=MUTED)
    for index, (piece, blocks, size, icon_img) in enumerate(icons):
        cx = pad + index * (card_w + gap)
        draw.rounded_rectangle([cx, top - 8, cx + card_w, top + tall + 42],
                               radius=8, fill=(255, 255, 255), outline=BORDER, width=1)
        w, h = icon_img.size
        ox = cx + (card_w - w * zoom) // 2
        draw.rectangle([ox, top, ox + w * zoom - 1, top + h * zoom - 1], fill=(238, 233, 222))
        big = icon_img.resize((w * zoom, h * zoom), Image.NEAREST)
        img.paste(big, (ox, top), big)
        draw.text((cx + 8, top + tall + 6), 'carn_road_%s_iron' % piece, font=font(12, True), fill=INK)
        draw.text((cx + 8, top + tall + 23),
                  '%d x %d blocks, %d x %d px' % (size[0], size[2], w, h), font=font(11), fill=MUTED)
    img.save(SHEET)
    return img


def main():
    TILES.mkdir(parents=True, exist_ok=True)
    icons = []
    for piece in PIECES:
        blocks, size = read(piece)
        img = icon(piece, blocks, size)
        path = TILES / ('carn_road_%s_iron.png' % piece)
        img.save(path)
        icons.append((piece, blocks, size, img))
        print('%-34s %2d x %2d x %2d  %3d cells  %d x %d px  %s' % (
            path.name, size[0], size[1], size[2], len(blocks), img.size[0], img.size[1], path.parent.name))
    sheet(icons)
    print('wrote', SHEET.relative_to(ROOT), '(all six, three times the icon size)')


if __name__ == '__main__':
    main()
