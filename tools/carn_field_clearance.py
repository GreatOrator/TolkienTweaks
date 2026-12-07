#!/usr/bin/env python3
"""How many of the fields `FieldFeature` can draw would reach a Fasach pad.

    python tools/carn_field_clearance.py

Both halves are read out of the code rather than copied here: the pads through `arda_holds` out of
`ArdaHolds`, and the field's sizes, its chunk and its margin out of `FieldFeature`, so the share of a
steading's ground a belt would have furrowed cannot drift from what the world generates.

A field's width, its depth and then its corner are each drawn uniform, so the share is the mean over the width
and depth pairs of the corners that would touch, not the mean over all their rectangles: a 9 by 7 field is
refused as often as a 14 by 14 one, not in proportion to the room it takes.

Each pad is reported with the belt it stands in, because a pad outside both is never asked for a field at all
and its share would mean nothing.
"""

import pathlib
import re
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / 'tools'))

import arda_districts  # noqa: E402
import arda_holds  # noqa: E402

FEATURE = HERE / 'src/main/java/com/greatorator/tolkienmobs/world/components/feature/FieldFeature.java'
NEEDED = ('MIN_WIDTH', 'MAX_WIDTH', 'MIN_DEPTH', 'MAX_DEPTH', 'CHUNK', 'MARGIN')
SIZE = re.compile(r'private static final int (%s) = (\d+);' % '|'.join(NEEDED))


def sizes():
    """The field's own numbers, as `FieldFeature` declares them."""
    found = {name: int(value) for name, value in SIZE.findall(FEATURE.read_text(encoding='utf-8'))}
    if set(found) != set(NEEDED):
        missing = [name for name in NEEDED if name not in found]
        raise SystemExit('%s no longer declares %s' % (FEATURE.name, ', '.join(missing)))
    return found


def coverage(pad, sizes):
    """What the field draws over this pad would do, as one row of numbers."""
    chunk = sizes['CHUNK']
    span = chunk - 2 * sizes['MARGIN']
    widths = range(sizes['MIN_WIDTH'], min(sizes['MAX_WIDTH'], span) + 1)
    depths = range(sizes['MIN_DEPTH'], min(sizes['MAX_DEPTH'], span) + 1)
    chunks = sorted({(x // chunk * chunk, z // chunk * chunk)
                     for x in (pad.west, pad.east) for z in (pad.north, pad.south)})
    shares = []
    rectangles = whole = widest = 0
    for chunk_x, chunk_z in chunks:
        for wide in widths:
            for deep in depths:
                corners = (span - wide + 1) * (span - deep + 1)
                touching = 0
                for offset_x in range(0, span - wide + 1):
                    x0 = chunk_x + sizes['MARGIN'] + offset_x
                    for offset_z in range(0, span - deep + 1):
                        z0 = chunk_z + sizes['MARGIN'] + offset_z
                        east, south = x0 + wide - 1, z0 + deep - 1
                        rectangles += 1
                        if not pad.touches(x0, z0, east, south):
                            continue
                        touching += 1
                        widest = max(widest, (min(east, pad.east) - max(x0, pad.west) + 1)
                                            * (min(south, pad.south) - max(z0, pad.north) + 1))
                        if pad.west <= x0 and east <= pad.east and pad.north <= z0 and south <= pad.south:
                            whole += 1
                shares.append(touching / corners)
    return {'chunks': len(chunks), 'share': 100.0 * sum(shares) / len(shares),
            'rectangles': rectangles, 'whole': whole, 'widest': widest}


def main():
    numbers = sizes()
    belts = [place for place in arda_districts.places() if place[1] == 'fasach']
    print('FieldFeature: %d to %d by %d to %d, inside a %d-block chunk with a margin of %d'
          % (numbers['MIN_WIDTH'], numbers['MAX_WIDTH'], numbers['MIN_DEPTH'], numbers['MAX_DEPTH'],
             numbers['CHUNK'], numbers['MARGIN']))
    print()
    print('%-3s %-20s %-9s %-9s %-6s %-7s %-14s %-13s %s'
          % ('pad', 'piece', 'pad', 'at', 'chunks', 'share', 'wholly on it', 'worst draw', 'belt'))
    for index, pad in enumerate(arda_holds.pads(), 1):
        found = coverage(pad, numbers)
        held = next((name for name, _, west, north, east, south in belts
                     if west <= pad.centre_x <= east and north <= pad.centre_z <= south), 'none')
        print('%-3d %-20s %-9s %-9s %-6d %-7s %-14s %-13s %s'
              % (index, pad.piece, '%d by %d' % (pad.width, pad.depth),
                 '%d,%d' % (pad.centre_x, pad.centre_z), found['chunks'], '%.1f%%' % found['share'],
                 '%d of %d' % (found['whole'], found['rectangles']),
                 '%d of %d' % (found['widest'], pad.width * pad.depth), held))
    print()
    print('A draw is one width, one depth and one corner, so the share is the mean over the width and depth'
          '\npairs, which is how `FieldFeature` draws them. `wholly on it` counts the rectangles, and `worst '
          'draw`\nis the most blocks of a pad any one draw would cover.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
