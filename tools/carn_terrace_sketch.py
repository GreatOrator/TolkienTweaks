#!/usr/bin/env python3
"""Draws the retaining wall and its stair that imlad Balchorth still needs, as a build sheet.

`docs/carn-dum-region.md` asks for a terrace kit and nobody has built one. The ground decides its size:
`arda_scout` reads the valley floor climbing about one in six - 161 at 4190,-7510 to 176 at 4190,-7400, and
147 at 4100,-7458 to 179 at 4280,-7458 - with each 20-block house site dropping four to eight. So the wall
holds steps of **four to nine courses**, and the piece is drawn at nine and sunk, rather than built to each
step's height:

    carndum/carn_terrace_wall   18 long, 8 high, 3 deep   a run with a buried plinth, a coping slab and a
                                                         buttress every 6
    carndum/carn_terrace_stair   7 wide, 9 high, 9 long   the wall's own courses stepped, 5 wide to walk,
                                                         cheeks two above the treads

Nothing is written to `carndum/`: this is the sheet to build or match from, not the piece. The three panels
are the face front on, the stair in the round, and a section through the terrace, which is the one that says
_not_ to build a nine-course wall on flat ground.

    python tools/carn_terrace_sketch.py

writes ``docs/images/carn-dum-terrace-sketch.png``.
"""
import pathlib
import sys

from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import carn_wall_kit_view as v  # noqa: E402

OUT = HERE / 'docs/images/carn-dum-terrace-sketch.png'
W, H = 1280, 780
CELL = 26

WALL = (18, 8, 3)
STAIR = (7, 11, 9)

BRICK = 'tolkienmobs:iron_stone_bricks'
CRACKED = 'tolkienmobs:cracked_iron_stone_bricks'
MOSSY = 'tolkienmobs:mossy_iron_stone_bricks'
CHISELED = 'tolkienmobs:chiseled_iron_stone_bricks'
COBBLE = 'tolkienmobs:cobbled_mountain_stone'
MOSSY_COBBLE = 'tolkienmobs:mossy_cobbled_mountain_stone'
SLAB = 'tolkienmobs:slab_iron_stone_bricks'
STAIRS = 'tolkienmobs:stairs_iron_stone_bricks'
TORCH = 'tolkienmobs:wall_torch_fangornoak'


def wall_blocks():
    """18 long, 8 high, 3 deep: two courses of plinth, four of face, a coping, and buttresses every six."""
    blocks = {}
    for x in range(WALL[0]):
        for z in range(WALL[2]):
            for y in range(2):
                blocks[(x, y, z)] = (MOSSY_COBBLE if (x + z) % 7 == 0 else COBBLE, ())
            for y in range(2, 6):
                name = BRICK
                if (x * 3 + y) % 11 == 0:
                    name = CRACKED
                elif z == 2 and y == 2 and x % 5 == 1:
                    name = MOSSY
                blocks[(x, y, z)] = (name, ())
            blocks[(x, 6, z)] = (SLAB, (('type', 'top'),))
    for x in (0, 6, 12, 17):
        for y in range(8):
            blocks[(x, y, 2)] = (CHISELED if y == 7 else BRICK, ())
    return blocks


def stair_blocks():
    """Seven wide, nine long, nine up: five to walk, a cheek each side, two courses of cheek above each tread."""
    blocks = {}
    walk = range(1, 6)
    for step in range(9):
        for x in walk:
            for y in range(step):
                blocks[(x, y, step)] = (COBBLE if y < 2 else BRICK, ())
            blocks[(x, step, step)] = (STAIRS, (('facing', 'south'), ('half', 'bottom')))
        for x in (0, 6):
            for y in range(min(step + 2, 9)):
                blocks[(x, y, step)] = (BRICK if y % 4 else CRACKED, ())
            blocks[(x, 9, step)] = (SLAB, (('type', 'top'),))
        if step in (2, 6):
            blocks[(0, step + 2, step)] = (TORCH, (('facing', 'east'),))
            blocks[(6, step + 2, step)] = (TORCH, (('facing', 'west'),))
    return blocks


def elevation(blocks, size, cell, paint, origin):
    """The face seen straight on, first block along z for each column."""
    left, top = origin
    for x in range(size[0]):
        for y in range(size[1]):
            state = next((blocks[(x, y, z)] for z in range(size[2]) if (x, y, z) in blocks), None)
            if state is None:
                continue
            shade = 1.0 - 0.08 * (size[1] - 1 - y) / max(1, size[1])
            colour = tuple(int(channel * shade) for channel in v.colour_of(state[0]))
            paint.rectangle([left + x * cell, top + (size[1] - 1 - y) * cell,
                             left + (x + 1) * cell - 1, top + (size[1] - y) * cell - 1], fill=colour)
    return left + size[0] * cell


def dimension(paint, x0, x1, y, text):
    paint.line([x0, y, x1, y], fill=v.MUTED)
    paint.line([x0, y - 4, x0, y + 4], fill=v.MUTED)
    paint.line([x1, y - 4, x1, y + 4], fill=v.MUTED)
    paint.text(((x0 + x1) / 2 - len(text) * 2.6, y - 16), text, font=v.font(10), fill=v.MUTED)


def section(paint, x, y, cell):
    """A cut through the terrace: lower ground left, wall, upper ground and a house right."""
    base = y + 182
    high = base - 9 * cell
    wall_x0 = x + 244
    wall_x1 = wall_x0 + 3 * cell
    right = x + 1160
    paint.rectangle([x, base, wall_x0, y + 222], fill=(216, 210, 196))
    paint.rectangle([x, base, wall_x0, base + 4], fill=(122, 114, 96))
    paint.rectangle([wall_x1, high, right, y + 222], fill=(226, 221, 209))
    paint.rectangle([wall_x1, high, right, high + 4], fill=(122, 114, 96))
    # the wall: plinth buried, face proud of the lower ground, coping flush with the upper one
    paint.rectangle([wall_x0, high, wall_x1, base + 3 * cell], fill=(96, 94, 90))
    paint.rectangle([wall_x0, base - 3 * cell, wall_x1, base + 3 * cell], fill=(124, 124, 120))
    paint.rectangle([wall_x0 - 5, high - 5, wall_x1 + 5, high], fill=(152, 150, 144))
    # a house on the upper terrace, its floor the coping's own level
    house = wall_x1 + 180
    paint.rectangle([house, high - 5 * cell, house + 12 * cell, high], fill=(122, 102, 78))
    paint.polygon([(house - cell, high - 5 * cell), (house + 6 * cell, high - 8 * cell),
                   (house + 13 * cell, high - 5 * cell)], fill=(90, 86, 82))
    paint.text((house, high - 8 * cell - 16), 'a house, its floor on the terrace',
               font=v.font(10), fill=v.INK)

    pink, muted = v.INK, v.MUTED
    paint.text((x + 40, base - 30), 'the step: 5 to 9 courses', font=v.font(10), fill=pink)
    paint.line([x + 186, base - 24, wall_x0 - 2, base - 26], fill=muted)
    paint.text((x + 40, base + 28), 'plinth: three courses, buried', font=v.font(10), fill=pink)
    paint.line([x + 200, base + 26, wall_x0 - 2, base + 16], fill=muted)
    paint.text((x + 40, high - 42), 'coping, flush with the upper ground', font=v.font(10), fill=pink)
    paint.line([x + 232, high - 36, wall_x0 - 2, high + 2], fill=muted)
    paint.text((x + 40, base + 54), 'lower ground', font=v.font(10), fill=muted)
    paint.text((right - 96, base + 54), 'upper ground', font=v.font(10), fill=muted)


def main():
    img = Image.new('RGB', (W, H), v.PAGE)
    draw = ImageDraw.Draw(img)
    draw.text((30, 22), 'Carn Dum — the terrace wall imlad Balchorth needs', font=v.font(27, True), fill=v.INK)
    draw.text((30, 58), 'A sheet to build from or match: the valley climbs about one in six and each house site '
               'drops four to eight, so the wall holds four to nine courses.', font=v.font(13), fill=v.MUTED)

    draw.rounded_rectangle((30, 96, 640, 430), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((44, 106), 'The face, front on', font=v.font(15, True), fill=v.INK)
    draw.text((44, 127), '18 long, 8 high, 3 deep: two courses of plinth, four of face, the coping slab',
              font=v.font(10), fill=v.MUTED)
    paint = ImageDraw.Draw(img)
    right = elevation(wall_blocks(), WALL, CELL, paint, (58, 160))
    dimension(paint, 58, right, 402, '18 long')
    draw.text((44, 372), 'buttress every 6, a course proud of the face', font=v.font(10), fill=v.MUTED)

    draw.rounded_rectangle((660, 96, 1250, 430), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((674, 106), 'The stair, in the round', font=v.font(15, True), fill=v.INK)
    draw.text((674, 127), '7 wide, 9 long, 9 up: the wall\'s own courses stepped, 5 to walk, cheeks two above',
              font=v.font(10), fill=v.MUTED)
    # the near cheek is left out of the drawing so the flight of treads can be seen
    art = v.draw_piece({p: s for p, s in stair_blocks().items() if p[0] != 6}, STAIR, 380, 258)
    img.paste(art, (760, 152), art)

    draw.rounded_rectangle((30, 446, 1250, 706), radius=10, fill=v.CARD, outline=v.BORDER, width=1)
    draw.text((44, 456), 'A section through the terrace', font=v.font(15, True), fill=v.INK)
    draw.text((44, 477), 'the wall is sunk by the step it holds - the bottom three courses never show',
              font=v.font(10), fill=v.MUTED)
    section(ImageDraw.Draw(img), 56, 470, 9)

    draw.text((30, 722), 'The wall run and the stair are one masonry in iron stone brick over cobbled mountain '
                         'stone; the stair can also be cut into a run, the way Urugarth\'s gatehouse carries its '
                         'own steps. Nothing here is built and no piece is filed.', font=v.font(11), fill=v.MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    img.save(OUT, 'PNG', optimize=True)
    print('wrote', OUT.relative_to(HERE))
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
