#!/usr/bin/env python3
"""Draws the green gate arch, 14 wide and 16 high, and shows where the green flame sits.

The shape is read off the archways photo and the plaza photo: a tall pointed gateway in the city's dark
stone, a broad moulding at the foot and a point that closes in five courses, with the green fire hanging in
the head of the opening and licking up the jambs. The way through stays open - the screen of fire is above
y 6, so a walker passes under it.

The piece, in the mod's dark stone:

    the frame    14 wide, 16 high and 3 deep, x 0..13 by y 0..15 by z 0..2;
    the opening  8 wide (x 3..10) and 12 high, then 6 wide at y 12, 4 at y 13, 2 at y 14 and closed at 15;
    the footing  `cobbled_dark_stone` at y 0, and a `chiseled_dark_stone_bricks` impost at y 10;
    the piers    `dark_stone_bricks`, 3 wide, either side;
    the screen   `morguliron_bars` at z 1, x 3..10 by y 6..11 - what the fire burns on;
    the flame    four `wall_torch_mirkwood` on the jambs at y 3 and y 5, and the screen itself, green.

**The green fire has two ways to be made, and the arch does not change either way.** The mod already has it:
`torch_mirkwood` and `wall_torch_mirkwood` burn `TolkienParticleTypes.MIRKWOOD_FLAME`, a green flame, at light
10. A cosmetic fire block is the other: a copy of `minecraft:fire` that carries the same green particles, never
spreads and never hurts, laid on the screen. The drawing marks the flame in green and names both.

    python tools/carn_gate_arch.py            # draw it into docs/images/carn-gate-green.png
    python tools/carn_gate_arch.py --write    # draw it, and write carn_gate_green.nbt for placing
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
OUT = HERE.parent / 'docs/images/carn-gate-green.png'
NAME = 'carn_gate_green'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'

STONE = 'tolkienmobs:dark_stone_bricks'
COBBLE = 'tolkienmobs:cobbled_dark_stone'
CHISEL = 'tolkienmobs:chiseled_dark_stone_bricks'
BARS = 'tolkienmobs:morguliron_bars'
TORCH = 'tolkienmobs:wall_torch_mirkwood'

WIDE, TALL, DEEP = 14, 16, 3


def build():
    """The arch, cell by cell. The flame is in the screen and the four jambs' torches."""
    blocks = {}

    def fill(x1, x2, y1, y2, z1, z2, name, props=()):
        for y in range(y1, y2 + 1):
            for z in range(z1, z2 + 1):
                for x in range(x1, x2 + 1):
                    blocks[(x, y, z)] = (name, tuple(sorted(props)))

    # The footing and the impost run the whole width, so the frame reads as one stone.
    fill(0, WIDE - 1, 0, 0, 0, DEEP - 1, COBBLE)
    fill(0, 2, 10, 10, 0, DEEP - 1, CHISEL)
    fill(11, 13, 10, 10, 0, DEEP - 1, CHISEL)

    # The piers, three wide each, from the footing to the impost.
    fill(0, 2, 1, 9, 0, DEEP - 1, STONE)
    fill(11, 13, 1, 9, 0, DEEP - 1, STONE)

    # The arch: the spring at y 11 keeps the full 8, then one step a course to the point at y 15.
    fill(0, 2, 11, 11, 0, DEEP - 1, STONE)
    fill(11, 13, 11, 11, 0, DEEP - 1, STONE)
    fill(0, 3, 12, 12, 0, DEEP - 1, STONE)
    fill(10, 13, 12, 12, 0, DEEP - 1, STONE)
    fill(0, 4, 13, 13, 0, DEEP - 1, STONE)
    fill(9, 13, 13, 13, 0, DEEP - 1, STONE)
    fill(0, 5, 14, 14, 0, DEEP - 1, STONE)
    fill(8, 13, 14, 14, 0, DEEP - 1, STONE)
    fill(0, WIDE - 1, 15, 15, 0, DEEP - 1, CHISEL)

    # The screen the fire burns on, up to the point, and the four jamb torches. The owner asked for the bars
    # carried to the top, so no gap is left above them.
    fill(3, 10, 6, 11, 1, 1, BARS)
    fill(4, 9, 12, 12, 1, 1, BARS)
    fill(5, 8, 13, 13, 1, 1, BARS)
    fill(6, 7, 14, 14, 1, 1, BARS)
    blocks[(3, 3, 1)] = (TORCH, (('facing', 'east'),))
    blocks[(3, 5, 1)] = (TORCH, (('facing', 'east'),))
    blocks[(10, 3, 1)] = (TORCH, (('facing', 'west'),))
    blocks[(10, 5, 1)] = (TORCH, (('facing', 'west'),))
    return blocks


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 1100, 700

DARK_STONE = (74, 68, 82)
DARK_COBBLE = (92, 88, 100)
DARK_CHISEL = (96, 88, 110)
IRON = (52, 56, 58)
GREEN = (108, 186, 108)
GREEN_HOT = (162, 224, 138)
EMPTY = (246, 243, 236)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if 'torch' in key:
        return GREEN_HOT
    if 'bars' in key:
        return GREEN
    if 'chiseled' in key:
        return DARK_CHISEL
    if 'cobbled' in key:
        return DARK_COBBLE
    return DARK_STONE


def font(size, bold=False):
    names = (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arialbd.ttf', 'arial.ttf', 'DejaVuSans.ttf']
    for name in names:
        for root in ('C:/Windows/Fonts/', '/usr/share/fonts/truetype/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def cell(draw, left, top, size, state, outline=True):
    name, _ = state
    rgb = colour_of(name)
    right, bottom = left + size - 1, top + size - 1
    if 'torch' in name:
        draw.rectangle((left, top, right, bottom), fill=EMPTY)
        mid = size // 2
        draw.rectangle((left + mid - 2, top + 2, left + mid + 1, bottom - 4), fill=GREEN_HOT)
        return
    if 'bars' in name:
        draw.rectangle((left, top, right, bottom), fill=(238, 246, 236))
        step = max(2, size // 4)
        for x in range(left + step // 2, right, step):
            draw.line([(x, top + 1), (x, bottom - 1)], fill=GREEN, width=max(1, size // 9))
        for y in range(top + step // 2, bottom, step):
            draw.line([(left + 1, y), (right - 1, y)], fill=GREEN, width=max(1, size // 9))
        return
    draw.rectangle((left, top, right, bottom), fill=rgb)
    if outline:
        draw.rectangle((left, top, right, bottom), outline=tuple(max(0, c - 14) for c in rgb))


def face(draw, blocks, left, top, size):
    for y in range(TALL):
        for x in range(WIDE):
            found = next((blocks[(x, y, z)] for z in range(DEEP) if (x, y, z) in blocks), None)
            if found:
                cell(draw, left + x * size, top + (TALL - 1 - y) * size, size, found)


def section(draw, blocks, along, left, top, size):
    for y in range(TALL):
        for z in range(DEEP):
            if (along, y, z) in blocks:
                cell(draw, left + z * size, top + (TALL - 1 - y) * size, size, blocks[(along, y, z)])


def plan(draw, blocks, course, left, top, size):
    for z in range(DEEP):
        for x in range(WIDE):
            if (x, course, z) in blocks:
                cell(draw, left + x * size, top + z * size, size, blocks[(x, course, z)])


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='also write the template')
    parser.add_argument('--out', default=str(OUT), help='the picture to write')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    blocks = build()
    size = (WIDE, TALL, DEEP)
    print('%d blocks, %d states' % (len(blocks), len(set(blocks.values()))))
    for name, count in collections.Counter(s[0] for s in blocks.values()).most_common():
        print('   %-40s %d' % (name, count))
    for (x, y, z) in blocks:
        if not (0 <= x < WIDE and 0 <= y < TALL and 0 <= z < DEEP):
            raise SystemExit('a block stands outside the box at %d, %d, %d' % (x, y, z))

    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 20), 'Carn Dum - the green gate arch, 14 wide and 16 high', 24, True)
    text(draw, (30, 52), 'The city\'s dark stone, a point that closes in five courses, the green fire hanging in the '
                         'head of the opening, and its bars carried up to the point.', 12, False, MUTED)

    x_legend = 30
    for name, rgb in (('dark stone bricks', DARK_STONE), ('cobbled dark stone', DARK_COBBLE),
                      ('chiseled dark stone', DARK_CHISEL), ('morguliron bars - the screen', GREEN),
                      ('mirkwood flame - the fire', GREEN_HOT)):
        draw.rectangle((x_legend, 80, x_legend + 11, 91), fill=rgb)
        text(draw, (x_legend + 16, 78), name, 10, False, MUTED)
        x_legend += 16 + int(draw.textlength(name, font=font(10))) + 18

    draw.rounded_rectangle((24, 104, 470, 616), radius=10, fill=CARD, outline=BORDER)
    text(draw, (38, 116), 'The face, from the road', 15, True)
    text(draw, (38, 138), 'The flame is drawn in green: the screen at y 6..11 and four torches on the jambs.',
         10, False, MUTED)
    size_cell = 24
    top = 160
    face(draw, blocks, 96, top, size_cell)
    for y in range(0, TALL, 2):
        text(draw, (60, top + (TALL - 1 - y) * size_cell + 8), str(y), 10, False, MUTED)
    draw.line([(82, top + TALL * size_cell + 2), (96 + WIDE * size_cell, top + TALL * size_cell + 2)], fill=INK,
              width=1)
    text(draw, (96, top + TALL * size_cell + 8),
         'The way is 8 wide and 11 courses clear, then the point closes', 10, False, MUTED)

    draw.rounded_rectangle((484, 104, 762, 620), radius=10, fill=CARD, outline=BORDER)
    text(draw, (498, 116), 'A section on x 6, and a plan on y 1', 14, True)
    text(draw, (498, 138), 'The frame is 3 deep, and the way through is clear.', 10, False, MUTED)
    section(draw, blocks, 6, 604, 164, 22)
    for y in range(0, TALL, 2):
        text(draw, (498, 164 + (TALL - 1 - y) * 22 + 8), str(y), 9, False, MUTED)
    text(draw, (604, 164 + TALL * 22 + 6), 'x 6 - the screen at z 1', 10, False, MUTED)
    text(draw, (498, 540), 'The plan on y 1', 11, True)
    plan(draw, blocks, 1, 498, 562, 9)
    text(draw, (640, 560), 'The way is 8 columns of air', 9, False, MUTED)
    text(draw, (640, 574), 'between the two piers.', 9, False, MUTED)
    text(draw, (640, 596), 'The screen is at z 1.', 9, False, MUTED)

    draw.rounded_rectangle((776, 104, 1076, 616), radius=10, fill=CARD, outline=BORDER)
    text(draw, (790, 116), 'The green flame: where it sits', 14, True)
    text(draw, (790, 140), '1. The screen.', 11, True)
    text(draw, (790, 158), 'A plane of morguliron bars at z 1,', 9, False, MUTED)
    text(draw, (790, 172), 'x 3..10 by y 6..11, then 6 wide at', 9, False, MUTED)
    text(draw, (790, 186), 'y 12, 4 at y 13 and 2 at y 14, so the', 9, False, MUTED)
    text(draw, (790, 200), 'bars fill the opening to the point.', 9, False, MUTED)
    text(draw, (790, 224), '2. The jambs.', 11, True)
    text(draw, (790, 242), 'Four mirkwood wall torches on the', 9, False, MUTED)
    text(draw, (790, 256), 'inner faces at y 3 and y 5, two a', 9, False, MUTED)
    text(draw, (790, 270), 'side, so the fire licks up from the', 9, False, MUTED)
    text(draw, (790, 284), 'foot and the screen glows above.', 9, False, MUTED)
    draw.line([(790, 304), (1062, 304)], fill=BORDER, width=1)
    text(draw, (790, 312), 'Two ways to make the fire', 11, True)
    text(draw, (790, 332), 'A. Mirkwood torches.', 10, True)
    text(draw, (790, 348), 'torch_mirkwood and wall_torch_mirkwood', 9, False, MUTED)
    text(draw, (790, 362), 'are in the pack and burn', 9, False, MUTED)
    text(draw, (790, 376), 'MIRKWOOD_FLAME, a green flame, at', 9, False, MUTED)
    text(draw, (790, 390), 'light 10. Nothing new is needed, and', 9, False, MUTED)
    text(draw, (790, 404), 'the piece as drawn uses them.', 9, False, MUTED)
    text(draw, (790, 428), 'B. A green fire block.', 10, True)
    text(draw, (790, 444), 'A copy of minecraft:fire that carries', 9, False, MUTED)
    text(draw, (790, 458), 'the same green particle, never', 9, False, MUTED)
    text(draw, (790, 472), 'spreads and never hurts. It fills the', 9, False, MUTED)
    text(draw, (790, 486), 'screen as a sheet of flame instead of', 9, False, MUTED)
    text(draw, (790, 500), 'a lattice, and needs Java work.', 9, False, MUTED)
    draw.line([(790, 520), (1062, 520)], fill=BORDER, width=1)
    text(draw, (790, 528), 'The way through stays open', 11, True)
    text(draw, (790, 548), 'Nothing stands below y 6 in the', 9, False, MUTED)
    text(draw, (790, 562), 'opening, so a walker and a road pass', 9, False, MUTED)
    text(draw, (790, 576), 'under the fire.', 9, False, MUTED)
    text(draw, (790, 598), 'Not seen in a world.', 9, False, MUTED)

    text(draw, (30, H - 16),
         ('Written as %s.nbt: /place template tolkienmobs:carndum/%s' % (NAME, NAME)) if args.write else
         'Nothing is written to the pack: --write puts it in the structure folder once the flame is chosen.',
         11, False, MUTED)

    img.save(args.out)
    print('wrote %s' % args.out)

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        gb.write_tile(blocks, (0, 0, 0), size, path, False)
        root = gb.read_nbt(path.read_bytes())
        if tuple(int(v) for v in root['size']) != size:
            raise SystemExit('%s came back the wrong size' % path.name)
        names = {gb.state_of(entry)[0] for entry in root['palette']}
        registered = set()
        for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"'):
            registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))
        for name in sorted(names):
            if not (name.startswith('tolkienmobs:') and name.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, name))
        print('wrote %s, %d blocks, %d states: %s'
              % (path.name, len(root['blocks']), len(names), ', '.join(sorted(names))))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
