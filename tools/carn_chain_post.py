#!/usr/bin/env python3
"""Cuts the chain post the owner built by hand: two stacked morguliron walls at each end, two chains between.

**The owner's own reading of the photo, and it is better than the first cut.** Each end is two `wall_morguliron`
stacked, so the post stands 3 courses tall to the eye - a wall block is 1.5 high - and two flat `minecraft:chain`
blocks run between the posts at y 1. The height is the point: a walker is 1.8 tall, so a chain at 1.5 with walls at
3 is a barrier that cannot be walked through, and it is decoration as well.

**The piece is small on purpose:** 1 wide, 2 high and 4 deep, 6 blocks - two walls a side and two chains between. It
lays along a road edge, and repeats end to end so a longer barrier is more of the same piece.

**The states are written, not left to the game.** The lower wall of each end carries `up=true`, so it draws as a
column and not as a capped post under the wall above it; the chain carries `axis=z`, so it lies flat along the run.

    python tools/carn_chain_post.py            # build and draw into docs/images/carn-chain-post.png
    python tools/carn_chain_post.py --write    # also write carndum/carn_chain_post.nbt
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
from michel_street_pieces import COS30, View, box, post

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-chain-post.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

NAME = 'carn_chain_post'
WIDE, TALL, DEEP = 1, 2, 4
WALL = 'tolkienmobs:wall_morguliron'
CHAIN = 'minecraft:chain'
KEPT = {CHAIN}


def build():
    """Two stacked walls at each end, two flat chains between them at y 1."""
    lower = (WALL, (('up', 'true'), ('waterlogged', 'false')))
    upper = (WALL, (('up', 'false'), ('waterlogged', 'false')))
    chain = (CHAIN, (('axis', 'z'), ('waterlogged', 'false')))
    cells = {(0, 0, 0): lower, (0, 1, 0): upper,
             (0, 0, DEEP - 1): lower, (0, 1, DEEP - 1): upper}
    for z in range(1, DEEP - 1):
        cells[(0, 1, z)] = chain
    return cells


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INSET = (247, 243, 235)
GROUND = (216, 210, 198)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 980, 560

STONE = (104, 100, 114)
IRON = (88, 92, 98)


def colour_of(name):
    return STONE if name.endswith('wall_morguliron') else IRON


def font(size, bold=False):
    names = ["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"]
    names += ["arialbd.ttf", "arial.ttf"]
    for name in names:
        for root in ("C:/Windows/Fonts/", ""):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=12, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def render(cells, area_w, area_h):
    span = WIDE + DEEP
    fit = min(area_w / ((span + 3) * COS30), area_h / ((span + 3) * 0.5 + TALL + 2))
    scale = fit * 2
    hw, hh = scale * COS30, scale * 0.5
    low_x, high_x = -DEEP * hw, WIDE * hw
    low_y, high_y = -TALL * scale, (WIDE + DEEP) * hh
    left = (area_w * 2 - (high_x - low_x)) / 2.0 - low_x
    top = (area_h * 2 - (high_y - low_y)) / 2.0 - low_y
    view = View(scale, left, top)
    img = Image.new('RGBA', (int(area_w * 2), int(area_h * 2)), INSET + (255,))
    draw = ImageDraw.Draw(img, 'RGBA')
    box(draw, view, -1, -1, -1, WIDE + 1, 0, DEEP + 1, GROUND)
    for (x, y, z), state in sorted(cells.items(), key=lambda item: (sum(item[0]), item[0][1])):
        name = state[0]
        rgb = colour_of(name)
        if name == CHAIN:
            box(draw, view, x + 0.42, y + 0.40, z, x + 0.58, y + 0.60, z + 1, rgb)
        else:
            # A wall block is 1.5 high and thin: a post 0.4 wide and 1.5 tall is nearer than a cube.
            box(draw, view, x + 0.3, y, z + 0.3, x + 0.7, y + 1.5, z + 0.7, rgb)
    return img.resize((area_w, area_h), Image.LANCZOS)


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the template into carndum/')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    cells = build()
    size = (WIDE, TALL, DEEP)
    kinds = collections.Counter(state[0] for state in cells.values())
    print('%s %d x %d x %d, %d blocks' % ((NAME,) + size + (len(cells),)))
    for block, count in kinds.most_common():
        print('   %-40s %d' % (block, count))

    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 20), 'Carn Dum - the chain post', 24, True)
    text(draw, (30, 52), 'Two morguliron walls stacked at each end and two chains between them: the owner\'s own '
                         'barrier, 1 by 2 by 4.', 12, False, MUTED)

    draw.rounded_rectangle((24, 82, 600, H - 24), radius=10, fill=CARD, outline=BORDER)
    art = render(cells, 540, 380)
    img.paste(art, (42, 100), art)
    text(draw, (42, H - 74), 'The pale plate is drawn to show the piece standing; it is not part of it.', 9,
         False, MUTED)

    draw.rounded_rectangle((612, 82, W - 24, H - 24), radius=10, fill=CARD, outline=BORDER)
    x = 628
    text(draw, (x, 96), 'What it is', 13, True)
    lines = [
        'Two wall_morguliron stacked at each end,',
        'so the post stands 2.5 blocks and reads as 3.',
        'Two minecraft:chain between them at y 1,',
        'flat along the run, axis z.',
        '',
        '6 blocks in all: 4 walls and 2 chains.',
        '',
        'The lower wall carries up=true, so it draws',
        'as a column and not as a capped post under',
        'the wall above it.',
    ]
    y = 116
    for line in lines:
        text(draw, (x, y), line, 10, False, INK if line else MUTED)
        y += 16

    text(draw, (x, y + 10), 'Why it works', 13, True)
    y += 30
    for line in ['A chain at 1.5 with walls at 2.5 is a', 'barrier: a walker is 1.8 tall and cannot',
                 'pass it, and cannot step over it either.', 'It repeats end to end along a road edge.']:
        text(draw, (x, y), line, 10, False, MUTED)
        y += 16

    text(draw, (x, y + 10), 'Not seen in a world: the template is written,', 10, False, MUTED)
    text(draw, (x, y + 24), 'and this piece comes from the owner\'s own test.', 10, False, MUTED)

    img.save(OUT)
    print('wrote', OUT)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        gb.write_tile(cells, (0, 0, 0), size, path, False)
        root = gb.read_nbt(path.read_bytes())
        if tuple(int(v) for v in root['size']) != size:
            raise SystemExit('%s came back the wrong size' % path.name)
        names = {gb.state_of(entry)[0] for entry in root['palette']}
        registered = set()
        for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                    r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
            registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))
        for block in sorted(names):
            if block in KEPT:
                continue
            if not (block.startswith('tolkienmobs:') and block.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, block))
        chain = [b for b in root['blocks'] if gb.state_of(root['palette'][b['state']])[0] == CHAIN]
        if len(chain) != 2:
            raise SystemExit('%s carries %d chains, not two' % (path.name, len(chain)))
        print('wrote %s, %d blocks, %d states: %s'
              % (path.name, len(root['blocks']), len(names), ', '.join(sorted(names))))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
