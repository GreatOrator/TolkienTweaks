#!/usr/bin/env python3
"""Cuts the brazier post, one of Carn Dum's small pieces.

**It is small enough to write by hand, and it leans on the game rather than on new blocks.** The flame is the mod's own
mirkwood campfire, so it stays lit, does not spread, burns green, and the game draws its smoke for free; the bowl under
it is a hopper, the owner's change, which reads as a brazier's pan. Every stone and iron block is one of the mod's own.

    carn_brazier_post   1 by 4 by 1    foot, an iron shaft, a stone bowl, the fire on top

**The bone row that was here is gone: row 12 is the owner's own pile now, cut in `tools/carn_bone_pile.py`.** **The chain
post is not here either.** The owner built that one by hand - two stacked morguliron walls and two chains - and it is cut
in `tools/carn_chain_post.py`.

    python tools/carn_small_pieces.py            # build and draw into docs/images/carn-small-pieces.png
    python tools/carn_small_pieces.py --write    # also write the template into carndum/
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

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-small-pieces.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

STONE = 'tolkienmobs:cobbled_dark_stone'
BARS = 'tolkienmobs:morguliron_bars'
FIRE = 'tolkienmobs:campfire_mirkwood'
HOPPER = 'minecraft:hopper'
KEPT = {HOPPER}


def brazier():
    """Foot, shaft, hopper bowl, fire: four blocks up, and the game's smoke above them.

    The hopper is the owner's change: its funnel points down onto the shaft, so it reads as the bowl of a brazier,
    and the fire in it is the mod's own mirkwood campfire, whose flame is green.
    """
    return {(0, 0, 0): (STONE, ()),
            (0, 1, 0): (BARS, ()),
            (0, 2, 0): (HOPPER, (('enabled', 'true'), ('facing', 'down'))),
            (0, 3, 0): (FIRE, (('facing', 'north'), ('lit', 'true'), ('signal_fire', 'false'),
                               ('waterlogged', 'false')))}


PIECES = (
    ('carn_brazier_post', brazier, (1, 4, 1), 'the fire post on the plaza and the west road',
     'a hopper for the bowl; the green flame is the mod\'s own campfire'),
)

PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
COLOURS = {
    'cobbled_dark_stone': (104, 98, 112), 'morguliron_bars': (128, 132, 138),
    'campfire_mirkwood': (108, 84, 62), 'hopper': (110, 112, 118),
}


def colour(name):
    return COLOURS.get(name.split(':', 1)[-1], (150, 146, 150))


def font(size, bold=False):
    for name in (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arial.ttf']:
        for root in ('C:/Windows/Fonts/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=12, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def elevation(draw, cells, size, x0, baseline, scale, across, other):
    """Draws one face flat: `across` is the horizontal axis, `other` the depth the face looks through."""
    for row in range(size[1]):
        for step in range(size[across]):
            found = None
            for depth in range(size[other]):
                pos = [0, 0, 0]
                pos[across] = step
                pos[1] = row
                pos[other] = depth
                if tuple(pos) in cells:
                    found = cells[tuple(pos)]
                    break
            if found:
                draw.rectangle((x0 + step * scale, baseline - (row + 1) * scale,
                                x0 + step * scale + scale - 1, baseline - row * scale - 1),
                               fill=colour(found[0]), outline=(60, 56, 66))


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write the three templates into carndum/')
    parser.add_argument('--force', action='store_true', help='write over templates that are there')
    args = parser.parse_args(argv[1:])

    registered = set()
    for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
        registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))

    img = Image.new('RGB', (760, 470), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 16), 'Carn Dum - the brazier post', 22, True)
    text(draw, (30, 46), 'A hand-written stand that leans on the game: the mod\'s own green campfire and smoke.',
         11, False, MUTED)

    for index, (name, build, size, caption, note) in enumerate(PIECES):
        cells = build()
        kinds = collections.Counter(state[0] for state in cells.values())
        print('%-20s %d x %d x %d  %2d blocks' % ((name,) + size + (len(cells),)))
        for block, count in kinds.most_common():
            print('   %-40s %d' % (block, count))

        left = 30 + index * 380
        draw.rounded_rectangle((left, 74, left + 356, 452), radius=10, fill=CARD, outline=BORDER)
        text(draw, (left + 16, 86), name, 14, True)
        text(draw, (left + 16, 106), '%d by %d by %d, %d blocks' % (size[0], size[2], size[1], len(cells)), 10,
             False, MUTED)
        text(draw, (left + 16, 122), caption, 10, False, MUTED)

        scale = 38 if size[0] == 1 and size[2] == 1 else 28
        elevation(draw, cells, size, left + 20, 320, scale, 2, 0)
        elevation(draw, cells, size, left + 210, 320, scale, 0, 2)
        text(draw, (left + 20, 330), 'along the run', 10, False, MUTED)
        text(draw, (left + 210, 330), 'front', 10, False, MUTED)

        line = ', '.join('%s x%d' % (kind.split(':', 1)[-1], count) for kind, count in kinds.most_common())
        text(draw, (left + 16, 366), line[:52], 10, False, MUTED)
        if len(line) > 52:
            text(draw, (left + 16, 382), line[52:104], 10, False, MUTED)
        text(draw, (left + 16, 414), note, 9, False, MUTED)

        if args.write:
            path = FOLDER / (name + '.nbt')
            if path.exists() and not args.force:
                raise SystemExit('%s is there already; --force writes over it' % path.name)
            gb.write_tile(cells, (0, 0, 0), size, path, False)
            root = gb.read_nbt(path.read_bytes())
            names = {gb.state_of(entry)[0] for entry in root['palette']}
            for block in sorted(names):
                if block in KEPT:
                    continue
                if not (block.startswith('tolkienmobs:') and block.split(':', 1)[1] in registered):
                    raise SystemExit('%s carries %s, which the mod does not register' % (path.name, block))
            print('wrote %s, %d blocks, %d states' % (path.name, len(root['blocks']), len(names)))

    img.save(OUT)
    print('wrote', OUT)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
