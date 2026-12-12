#!/usr/bin/env python3
"""Cuts the wall arch, 16 wide, 12 high and 4 thick, and checks it against the wall runs already built.

**The shape is the shape of the arches this project already has.** `carn_gate_green` gives the language: a cobbled
footing, three courses of dressed stone in its own colour, a chiseled impost where the arch springs, a point that
closes one column a course, and a chiseled capstone over the whole width. The reference photo, `archways`, is why the
arches are tall and pointed rather than round. Nothing here invents a new style.

**The stone is the wall's, not the town's.** A wall arch joins two wall runs, and those runs are
`cobbled_mountain_stone` from the wall kit. So the arch is dressed `mountain_stone_bricks` with a
`cobbled_mountain_stone` footing and `chiseled_mountain_stone_bricks` at the impost and the capstone - the gate's
courses in the wall's own stone, and its two torches match the `wall_torch_fangornoak` the runs already carry.

**The check, against `carn_dum_wall_run`, read from the file and not from memory:**

    the depth     the run is 6 deep in its file, but its dressed line is 4: the outer string course at z 1, the
                  shell at z 2 and z 4. The arch's four courses sit on z 1..z 4, so its faces meet that line.
    the top       the run's continuous top course is y 11, its merlons standing 2 and 3 courses above it. The arch
                  is 12 courses with its capstone at y 11, so the wall walk passes over it without a step.
    the spring    the run carries a full-depth band at y 7, from z 1 to z 5. The arch springs there, on an impost,
                  exactly as the gate springs on its own band.
    the span      the run's bay is 6 columns wide - a merlon at x 0, 6 and 12, so 18 columns is three bays. Sixteen
                  is 2 bays and 4 columns, so the arch is not a repeat of a run: it is a span between two runs, and
                  its 4-wide piers leave an 8-wide way, the same 8 the green gate opens.

    python tools/carn_wall_arch.py            # check it and draw it into docs/images/carn-wall-arch.png
    python tools/carn_wall_arch.py --write    # also write carndum/carn_wall_arch.nbt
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
OUT = HERE.parent / 'docs/images/carn-wall-arch.png'
BLOCKS = HERE.parent / 'src/main/java/com/greatorator/tolkienmobs/init/TolkienBlocks.java'
RUN = FOLDER / 'carn_dum_wall_run.nbt'

NAME = 'carn_wall_arch'
WIDE, TALL, DEEP = 16, 12, 4

STONE = 'tolkienmobs:mountain_stone_bricks'
COBBLE = 'tolkienmobs:cobbled_mountain_stone'
CHISEL = 'tolkienmobs:chiseled_mountain_stone_bricks'
TORCH = 'tolkienmobs:wall_torch_fangornoak'

PIER = 4                    # 4 wide at each end, so the way is 8
SPRING = 7                  # the run's band course, and the arch's impost
CAP = 11                    # the run's top course, and the arch's capstone


def build():
    """Piers, impost, the point closing one column a course, the capstone, and two torches a side."""
    blocks = {}

    def fill(x1, x2, y, z1=0, z2=DEEP - 1, name=STONE):
        for z in range(z1, z2 + 1):
            for x in range(x1, x2 + 1):
                blocks[(x, y, z)] = (name, ())

    fill(0, PIER - 1, 0, name=COBBLE)
    fill(WIDE - PIER, WIDE - 1, 0, name=COBBLE)
    for y in range(1, SPRING):
        fill(0, PIER - 1, y)
        fill(WIDE - PIER, WIDE - 1, y)
    fill(0, PIER - 1, SPRING, name=CHISEL)
    fill(WIDE - PIER, WIDE - 1, SPRING, name=CHISEL)

    # The point: the way is 8 wide under the impost, then 6, 4 and 2.
    for step, y in enumerate(range(SPRING + 1, CAP), start=1):
        fill(0, PIER - 1 + step, y)
        fill(WIDE - PIER - step, WIDE - 1, y)
    fill(0, WIDE - 1, CAP, name=CHISEL)

    # One torch on each jamb, on both faces of the opening, as the runs carry their own.
    for z in (1, 2):
        blocks[(PIER, 5, z)] = (TORCH, (('facing', 'east'),))
        blocks[(WIDE - PIER - 1, 5, z)] = (TORCH, (('facing', 'west'),))
    return blocks


def check_run():
    """Reads the wall run and returns the three lines the arch has to meet. Raises if the run is not as recorded."""
    cells, size = gb.blocks_from_template(gb.read_nbt(RUN.read_bytes()))
    if tuple(size) != (18, 15, 6):
        raise SystemExit('the wall run is %s, not 18 by 15 by 6' % (tuple(size),))
    faces = sorted({z for (x, y, z) in cells if x == 1 and y == 11})
    band = sorted({z for (x, y, z) in cells if x == 1 and y == 7})
    bays = sorted({x for (x, y, z) in cells if y == 14})
    if faces != [2, 4]:
        raise SystemExit('the run\'s top course is at z %s, not the two faces z 2 and z 4' % faces)
    if band != [1, 2, 4, 5]:
        raise SystemExit('the run\'s band at y 7 spans z %s, not z 1 to z 5' % band)
    return faces, band, bays


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
W, H = 1180, 720

MOUNTAIN = (118, 114, 106)
COBBLED = (100, 100, 98)
CHISELLED = (140, 136, 124)
FLAME = (236, 196, 126)
EMPTY = (246, 243, 236)


def colour_of(name):
    key = name.split(':', 1)[-1]
    if 'torch' in key:
        return FLAME
    if 'chiseled' in key:
        return CHISELLED
    if 'cobbled' in key:
        return COBBLED
    return MOUNTAIN


def font(size, bold=False):
    names = (['segoeuib.ttf'] if bold else []) + ['segoeui.ttf', 'arialbd.ttf', 'arial.ttf']
    for name in names:
        for root in ('C:/Windows/Fonts/', ''):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


def text(draw, xy, message, size=13, bold=False, fill=INK):
    draw.text(xy, message, font=font(size, bold), fill=fill)


def cell(draw, left, top, size, state):
    name = state[0]
    if 'torch' in name:
        draw.rectangle((left, top, left + size - 1, top + size - 1), fill=EMPTY)
        draw.rectangle((left + size // 2 - 2, top + 4, left + size // 2 + 1, top + size - 5), fill=FLAME)
        return
    rgb = colour_of(name)
    draw.rectangle((left, top, left + size - 1, top + size - 1), fill=rgb,
                   outline=tuple(max(0, c - 16) for c in rgb))


def face(draw, blocks, left, top, size):
    for y in range(TALL):
        for x in range(WIDE):
            found = next((blocks[(x, y, z)] for z in range(DEEP) if (x, y, z) in blocks), None)
            if found:
                cell(draw, left + x * size, top + (TALL - 1 - y) * size, size, found)


def section(draw, cells, along, size_depth, left, top, size, tall):
    for y in range(tall):
        for z in range(size_depth):
            state = cells.get((along, y, z))
            if state:
                cell(draw, left + z * size, top + (tall - 1 - y) * size, size, state)


def plan(draw, blocks, course, left, top, size):
    for z in range(DEEP):
        for x in range(WIDE):
            if (x, course, z) in blocks:
                cell(draw, left + x * size, top + z * size, size, blocks[(x, course, z)])


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='also write the template')
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    args = parser.parse_args(argv[1:])

    blocks = build()
    size = (WIDE, TALL, DEEP)
    print('%s %d x %d x %d, %d blocks, %d states' % ((NAME,) + size + (len(blocks), len(set(blocks.values())))))
    for name, count in collections.Counter(s[0] for s in blocks.values()).most_common():
        print('   %-44s %d' % (name, count))
    for (x, y, z) in blocks:
        if not (0 <= x < WIDE and 0 <= y < TALL and 0 <= z < DEEP):
            raise SystemExit('a block stands outside the box at %d, %d, %d' % (x, y, z))

    faces, band, bays = check_run()
    run_cells, run_size = gb.blocks_from_template(gb.read_nbt(RUN.read_bytes()))
    print('the run: top course at z %s, y 11; band at y 7 over z %s; merlons at x %s' % (faces, band, bays))
    if CAP != 11 or SPRING != 7:
        raise SystemExit('the arch does not stand on the run\'s own courses')
    print('the arch: springs at y %d, capstone at y %d, four courses on z 1..z 4' % (SPRING, CAP))

    img = Image.new('RGB', (W, H), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 18), 'Carn Dum - the wall arch, 16 wide and 12 high', 24, True)
    text(draw, (30, 50), 'The gate\'s courses in the wall\'s own stone: a cobbled footing, a chiseled impost, a point '
                         'that closes a column a course, and a chiseled capstone.', 12, False, MUTED)

    x_legend = 30
    for label, rgb in (('mountain stone bricks', MOUNTAIN), ('cobbled mountain stone', COBBLED),
                       ('chiseled mountain stone', CHISELLED), ('fangorn torch', FLAME)):
        draw.rectangle((x_legend, 78, x_legend + 11, 89), fill=rgb)
        text(draw, (x_legend + 16, 76), label, 10, False, MUTED)
        x_legend += 16 + int(draw.textlength(label, font=font(10))) + 18

    draw.rounded_rectangle((24, 100, 470, 640), radius=10, fill=CARD, outline=BORDER)
    text(draw, (38, 112), 'The face, from the road', 15, True)
    text(draw, (38, 134), 'Piers 4 wide, a way 8 wide and 8 courses clear, then the point.', 10, False, MUTED)
    size_cell = 22
    top = 172
    face(draw, blocks, 92, top, size_cell)
    for y in range(0, TALL, 2):
        text(draw, (58, top + (TALL - 1 - y) * size_cell + 6), str(y), 10, False, MUTED)
    text(draw, (92, top + TALL * size_cell + 8), 'The impost is at y 7, the capstone at y 11.', 10, False, MUTED)
    text(draw, (38, 500), 'Four courses of pier on the footing, then the impost', 10, False, MUTED)
    text(draw, (38, 518), 'and the point. The way is 8 wide, as the green', 10, False, MUTED)
    text(draw, (38, 536), 'gate\'s is, and 8 courses clear under the crown.', 10, False, MUTED)
    text(draw, (38, 566), 'The run\'s merlons stand 2 and 3 courses above', 10, False, MUTED)
    text(draw, (38, 584), 'the capstone, so the arch reads as the lower', 10, False, MUTED)
    text(draw, (38, 602), 'stretch of the same wall and not a gate.', 10, False, MUTED)

    draw.rounded_rectangle((484, 100, 782, 640), radius=10, fill=CARD, outline=BORDER)
    text(draw, (498, 112), 'A section on x 2, and a plan on y 1', 14, True)
    text(draw, (498, 134), 'The piece is 4 deep, and it is solid: an arch, not a hollow run.', 10, False, MUTED)
    section(draw, blocks, 2, DEEP, 604, 160, 24, TALL)
    for y in range(0, TALL, 2):
        text(draw, (500, 160 + (TALL - 1 - y) * 24 + 8), str(y), 9, False, MUTED)
    text(draw, (604, 160 + TALL * 24 + 8), 'x 2 - a pier, 4 deep', 10, False, MUTED)
    text(draw, (498, 490), 'The plan on y 1', 11, True)
    plan(draw, blocks, 1, 498, 512, 9)
    text(draw, (656, 520), 'Eight columns of air', 9, False, MUTED)
    text(draw, (656, 534), 'between the piers.', 9, False, MUTED)
    text(draw, (498, 566), 'The 4 courses sit on the run\'s z 1..z 4,', 9, False, MUTED)
    text(draw, (498, 580), 'so the faces meet the run\'s dressed line.', 9, False, MUTED)

    draw.rounded_rectangle((796, 100, 1156, 640), radius=10, fill=CARD, outline=BORDER)
    text(draw, (810, 112), 'The join, checked against the run', 14, True)
    text(draw, (810, 134), 'The run\'s section on x 1, read from carn_dum_wall_run.nbt.', 10, False, MUTED)
    run_top = 176
    section(draw, run_cells, 1, 6, 830, run_top, 13, 15)
    for y in (7, 11):
        yy = run_top + (15 - 1 - y) * 13
        draw.line([(812, yy), (1010, yy)], fill=(176, 60, 52), width=1)
        text(draw, (1014, yy - 5), 'y %d' % y, 9, False, (176, 60, 52))
    text(draw, (830, run_top + 15 * 13 + 6), 'x 1, z 0..5 - the run is 6 deep', 9, False, MUTED)

    lines = [
        ('Top', 'The run\'s top course is y 11, its merlons', 'above it. The capstone lands on y 11.'),
        ('Spring', 'The run bands full depth at y 7; the', 'arch springs there on a chiseled impost.'),
        ('Depth', 'The run\'s dressed line is z 1..z 4 inside', 'its 6; the arch is 4 thick on that line.'),
        ('Span', 'Bays are 6 columns (x 0, 6, 12). Sixteen', 'is 2 bays and 4: a span, not a run.'),
    ]
    y = 412
    for title, one, two in lines:
        text(draw, (810, y), title, 10, True)
        text(draw, (810, y + 15), one, 9, False, MUTED)
        text(draw, (810, y + 29), two, 9, False, MUTED)
        y += 50
    text(draw, (810, 620), 'Not seen in a world.', 9, False, MUTED)

    text(draw, (30, H - 22),
         ('Written as %s.nbt: /place template tolkienmobs:carndum/%s' % (NAME, NAME)) if args.write else
         'Nothing is written to the pack: --write puts it in the structure folder.', 11, False, MUTED)
    img.save(OUT)
    print('wrote', OUT)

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
        for pat in (r'registerBlock\("([a-z0-9_]+)"', r'registerNoItem\("([a-z0-9_]+)"',
                    r'registerBlockWithoutBlockItem\("([a-z0-9_]+)"'):
            registered |= set(re.findall(pat, BLOCKS.read_text(encoding='utf-8')))
        for name in sorted(names):
            if not (name.startswith('tolkienmobs:') and name.split(':', 1)[1] in registered):
                raise SystemExit('%s carries %s, which the mod does not register' % (path.name, name))
        print('wrote %s, %d blocks, %d states: %s'
              % (path.name, len(root['blocks']), len(names), ', '.join(sorted(names))))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
