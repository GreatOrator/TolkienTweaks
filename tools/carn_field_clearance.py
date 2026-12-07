#!/usr/bin/env python3
"""How many of the fields `FieldFeature` can draw would reach a Fasach pad.

    python tools/carn_field_clearance.py

Both halves are read out of the code rather than copied here: the pads out of `ArdaHolds`, and the field's
sizes, its chunk and its margin out of `FieldFeature`, so the share of a steading's ground a belt would have
furrowed cannot drift from what the world generates. A field is drawn inside the chunk its origin fell in, a
margin in from the edge - a width, a depth, then a corner, each uniform - so a draw is weighted per width and
depth pair rather than per rectangle: a 9 by 7 field is refused as often as a 14 by 14 one, not in proportion
to the room it takes.

The pads are read with the same reader `tools/carn_fasach_view.py` draws them with, and each is reported with
whether a belt holds it, because a pad outside both rectangles is never asked for a field at all.
"""

import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import arda_districts  # noqa: E402

MOD = HERE / 'src/main/java/com/greatorator/tolkienmobs'
HOLDS = MOD / 'world/registration/ArdaHolds.java'
FEATURE = MOD / 'world/components/feature/FieldFeature.java'

PAD = re.compile(r'^\s*[A-Z_]+\(\s*"([a-z0-9_]+)",\s*(-?\d+),\s*(-?\d+),\s*(\d+),\s*(\d+)\)',
                 re.MULTILINE)
SIZE = re.compile(r'private static final int (MIN_WIDTH|MAX_WIDTH|MIN_DEPTH|MAX_DEPTH|CHUNK|MARGIN) = (\d+);')


def pads():
    """The pads, as (piece, centre x, centre z, width, depth)."""
    return [(piece, int(x), int(z), int(wide), int(deep))
            for piece, x, z, wide, deep in PAD.findall(HOLDS.read_text(encoding='utf-8'))]


def sizes():
    """The field's own numbers, as `FieldFeature` declares them."""
    found = dict(SIZE.findall(FEATURE.read_text(encoding='utf-8')))
    missing = {'MIN_WIDTH', 'MAX_WIDTH', 'MIN_DEPTH', 'MAX_DEPTH', 'CHUNK', 'MARGIN'} - set(found)
    if missing:
        raise SystemExit('%s no longer declares %s' % (FEATURE.name, ', '.join(sorted(missing))))
    return {name: int(value) for name, value in found.items()}


def overlaps(field, pad):
    return field[0] <= pad[2] and pad[0] <= field[2] and field[1] <= pad[3] and pad[1] <= field[3]


def coverage(pad, sizes):
    """The share of the field draws over this pad that would touch it, and the rest of what is wanted."""
    span = sizes['CHUNK'] - 2 * sizes['MARGIN']
    widths = range(sizes['MIN_WIDTH'], min(sizes['MAX_WIDTH'], span) + 1)
    depths = range(sizes['MIN_DEPTH'], min(sizes['MAX_DEPTH'], span) + 1)
    chunks = sorted({(x // sizes['CHUNK'] * sizes['CHUNK'], z // sizes['CHUNK'] * sizes['CHUNK'])
                     for x in (pad[0], pad[2]) for z in (pad[1], pad[3])})
    touches = draws = rects = hit_rects = inside = 0
    worst = (0, None)
    for chunk_x, chunk_z in chunks:
        for wide in widths:
            for deep in depths:
                corners = (span - wide + 1) * (span - deep + 1)
                hits = 0
                for offset_x in range(0, span - wide + 1):
                    for offset_z in range(0, span - deep + 1):
                        x0 = chunk_x + sizes['MARGIN'] + offset_x
                        z0 = chunk_z + sizes['MARGIN'] + offset_z
                        field = (x0, z0, x0 + wide - 1, z0 + deep - 1)
                        rects += 1
                        if not overlaps(field, pad):
                            continue
                        hits += 1
                        hit_rects += 1
                        covered = ((min(field[2], pad[2]) - max(field[0], pad[0]) + 1) *
                                   (min(field[3], pad[3]) - max(field[1], pad[1]) + 1))
                        if covered > worst[0]:
                            worst = (covered, field)
                        if (pad[0] <= field[0] and field[2] <= pad[2]
                                and pad[1] <= field[1] and field[3] <= pad[3]):
                            inside += 1
                touches += hits
                draws += corners
    return {'chunks': len(chunks), 'share': 100.0 * touches / draws, 'draws': draws,
            'rectangles': 100.0 * hit_rects / rects, 'rects': rects, 'inside': inside,
            'area': (pad[2] - pad[0] + 1) * (pad[3] - pad[1] + 1), 'worst': worst}


def main():
    numbers = sizes()
    belts = [place for place in arda_districts.places() if place[1] == 'fasach']
    print('FieldFeature: %d to %d by %d to %d, inside a %d-block chunk with a margin of %d'
          % (numbers['MIN_WIDTH'], numbers['MAX_WIDTH'], numbers['MIN_DEPTH'], numbers['MAX_DEPTH'],
             numbers['CHUNK'], numbers['MARGIN']))
    print()
    print('%-3s %-22s %-9s %-9s %-6s %-8s %-15s %s'
          % ('pad', 'piece', 'pad', 'at', 'chunks', 'draws', 'wholly on it', 'worst one draw'))
    for index, (piece, x, z, wide, deep) in enumerate(pads(), 1):
        pad = (x - wide // 2, z - deep // 2, x - wide // 2 + wide - 1, z - deep // 2 + deep - 1)
        found = coverage(pad, numbers)
        held = any(west <= x <= east and north <= z <= south for _, _, west, north, east, south in belts)
        worst = found['worst']
        print('%-3d %-22s %-9s %-9s %-6d %-8s %-15s %s'
              % (index, piece, '%d by %d' % (wide, deep), '%d,%d' % (x, z), found['chunks'],
                 '%.1f%%' % found['share'],
                 '%d of %d' % (found['inside'], found['rects']),
                 '%d of %d columns at x %d..%d z %d..%d'
                 % (worst[0], found['area'], worst[1][0], worst[1][2], worst[1][1], worst[1][3])
                 if worst[1] else 'none'))
        print('    %s; every rectangle of the four chunks weighted alike it would be %.1f%%'
              % ('a belt holds it' if held else 'OUTSIDE both belts: no field is asked for here',
                 found['rectangles']))
    print()
    print('A draw is one width, one depth and one corner: the share is the mean over the width and depth '
          'pairs,\nwhich is how `FieldFeature` draws them, not the mean over rectangles.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
