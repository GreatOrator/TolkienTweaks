#!/usr/bin/env python3
"""Builds the small post the dragon banner stands on, and draws it.

**The cloth is the owner's, as it came:** `carn_dragon_banner` is not touched here - its six patterns are read from
`tools/carn_dragon_banner.py` and put back on the banner block that crowns this post, so the two cannot drift apart.
The cloth draws two blocks tall from its one block, which is the game's own doing and the owner's choice for both
banners, so the post only has to be tall enough to lift it.

**The post is a small stand, and it can stand on its own:** a 3 by 3 plinth of the city's stone, a four-course pole up
from its middle, a smooth dark stone cap, and the banner on the cap. It is 3 wide, 6 high and 3 deep, and 14 blocks:
a banner on a wall needs a wall, and a standard at a gate or beside a road needs none.

    python tools/carn_banner_post.py            # build and draw into docs/images/carn-banner-post.png
    python tools/carn_banner_post.py --write    # also write the template into carndum/
"""
import argparse
import collections
import pathlib
import re
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb
import carn_dragon_banner as dg

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-banner-post.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

NAME = 'carn_banner_post'
SIZE = (3, 6, 3)

PLINTH = 'tolkienmobs:cobbled_dark_stone'
FLOOR = 'tolkienmobs:dark_stone_bricks'
BAND = 'tolkienmobs:chiseled_dark_stone_bricks'
CAP = 'tolkienmobs:smooth_dark_stone'
CLOTH = dg.BLOCK

KEPT = {'minecraft:red_banner'}


def build():
    """The plinth, the pole and the cloth, as cells from the low corner."""
    cells = {}
    for x in range(3):
        for z in range(3):
            rim = x in (0, 2) or z in (0, 2)
            cells[(x, 0, z)] = (PLINTH if rim else FLOOR, ())
    cells[(1, 1, 1)] = (BAND, ())
    cells[(1, 2, 1)] = (FLOOR, ())
    cells[(1, 3, 1)] = (FLOOR, ())
    cells[(1, 4, 1)] = (CAP, ())
    cells[(1, 5, 1)] = (CLOTH, (('rotation', '0'),))
    return cells


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)

COLOURS = {
    'cobbled_dark_stone': (104, 98, 112), 'dark_stone_bricks': (74, 68, 86),
    'chiseled_dark_stone_bricks': (96, 90, 106), 'smooth_dark_stone': (120, 112, 124),
}
CLOTH_RED = (176, 46, 38)


def colour(name):
    key = name.split(':', 1)[-1]
    if key == 'red_banner':
        return CLOTH_RED
    return COLOURS.get(key, (110, 106, 112))


def font(size, bold=False):
    for name in (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arial.ttf']:
        for root in ('C:/Windows/Fonts/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the template into carndum/')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    cells = build()
    kinds = collections.Counter(state[0] for state in cells.values())
    print('%-16s %d x %d x %d  %4d blocks' % (NAME, SIZE[0], SIZE[1], SIZE[2], len(cells)))
    for block, count in kinds.most_common():
        print('   %-40s %d' % (block, count))

    registered = set()
    for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
        registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))

    scale = 26
    img = Image.new('RGB', (1180, 500), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 18), 'Carn Dum - the post the dragon banner stands on', 22, True)
    text(draw, (30, 48), '3 by 3 by 6: a plinth of cobbled dark stone round a dark stone brick floor, a four-course '
                         'pole and the cloth on its cap.', 11, False, MUTED)
    draw.rounded_rectangle((30, 76, 1150, 480), radius=10, fill=CARD, outline=BORDER)

    top = 90
    for y in range(SIZE[1]):
        for x in range(SIZE[0]):
            found = next((cells[(x, y, z)] for z in range(SIZE[2]) if (x, y, z) in cells), None)
            if found:
                draw.rectangle((70 + x * scale, top + (SIZE[1] - 1 - y) * scale,
                                70 + x * scale + scale - 1, top + (SIZE[1] - 1 - y) * scale + scale - 1),
                               fill=colour(found[0]))
    side = 70 + SIZE[0] * scale + 60
    for y in range(SIZE[1]):
        for z in range(SIZE[2]):
            found = next((cells[(x, y, z)] for x in range(SIZE[0]) if (x, y, z) in cells), None)
            if found:
                draw.rectangle((side + z * scale, top + (SIZE[1] - 1 - y) * scale,
                                side + z * scale + scale - 1, top + (SIZE[1] - 1 - y) * scale + scale - 1),
                               fill=colour(found[0]))

    plan = side + SIZE[2] * scale + 60
    text(draw, (plan, top), 'seen from above', 11, True, MUTED)
    for z in range(SIZE[2]):
        for x in range(SIZE[0]):
            found = next((cells[(x, y, z)] for y in range(SIZE[1] - 1, -1, -1) if (x, y, z) in cells), None)
            if found:
                draw.rectangle((plan + x * scale, top + 26 + z * scale,
                                plan + x * scale + scale - 1, top + 26 + z * scale + scale - 1),
                               fill=colour(found[0]))

    text(draw, (70, 350), '  '.join('%s x%d' % (kind.split(':', 1)[-1], count)
                                    for kind, count in kinds.most_common(6)), 10, False, MUTED)
    text(draw, (70, 370), 'the front face, the side, and the post from above; the red block is the banner', 10,
         False, MUTED)
    text(draw, (70, 390), 'the cloth draws two blocks tall from its one block, so the piece stands 7 high in the world',
         10, False, MUTED)
    text(draw, (70, 410), 'it needs no wall: the plinth is its own footing, on a road, a gate pier or a ledge', 10,
         False, MUTED)
    img.save(OUT)
    print('wrote', OUT)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        patterns = gb.NbtList(10, [{'pattern': name, 'color': colour} for name, colour in dg.PATTERNS])
        nbt = {(1, 5, 1): {'patterns': patterns}}
        gb.write_tile(cells, (0, 0, 0), SIZE, path, False, nbt)
        root = gb.read_nbt(path.read_bytes())
        names = {gb.state_of(entry)[0] for entry in root['palette']}
        for block in sorted(names):
            if block in KEPT:
                continue
            if not (block.startswith('tolkienmobs:') and block.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, block))
        banner = [b for b in root['blocks'] if gb.state_of(root['palette'][b['state']])[0] == CLOTH]
        carried = (banner[0].get('nbt') or {}).get('patterns') if banner else None
        if not carried or len(carried) != len(dg.PATTERNS):
            raise SystemExit('%s carries the banner without its six patterns' % path.name)
        print('wrote %s, %d blocks, %d states, %d patterns on the banner' %
              (path.name, len(root['blocks']), len(names), len(carried)))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
