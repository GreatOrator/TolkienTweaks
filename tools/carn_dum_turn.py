#!/usr/bin/env python3
"""Turns Carn Dum's castle a quarter anticlockwise in its own file.

    python tools/carn_dum_turn.py              # say what the turn does, write nothing
    python tools/carn_dum_turn.py --write      # turn the file and read every cell back

The owner's look in a world had the town's entrance facing into the crag's split instead of out
of it: the town climbs from its west side, and the crag stands behind it to the north, so the
entrance has to come round to the south. A quarter turn anticlockwise in the template does that
and keeps every other number where it is - the pin is still the north-west corner, and the crag
still stands at CARN_X, CARN_Z - but the footprint swaps from 169 by 145 to 145 by 169, so the
site's seat, the crag's plan and the name's pin all move with it.

The turn is in the file rather than at placement so that nothing in `Sites` has to know a build
can be laid turned: a template is laid from its pin as its own rows stand, and a file that already
stands the way the world wants it needs no special case. Blockstate directions are turned here as
the game turns them - a facing rotates, an axis swaps x and z, a fence's or a wall's four
connections move round, and a stair's shape does not change, because a turn keeps its handedness.
"""

import argparse
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from grab_build import read_nbt, write_nbt  # noqa: E402

PIECE = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum/carn_dum_castle.nbt'

# A quarter turn anticlockwise seen from above, +x east and +z south: east goes to north, north to
# west, west to south and south to east.
FACING = {'north': 'west', 'west': 'south', 'south': 'east', 'east': 'north', 'up': 'up', 'down': 'down'}
AXIS = {'x': 'z', 'z': 'x', 'y': 'y'}
# The four connection properties are keys, not values: the one that pointed east now points north.
SIDE = {'north': 'west', 'east': 'north', 'south': 'east', 'west': 'south'}
SHAPE = {'north_south': 'east_west', 'east_west': 'north_south',
         'ascending_east': 'ascending_north', 'ascending_north': 'ascending_west',
         'ascending_west': 'ascending_south', 'ascending_south': 'ascending_east'}


def turn_properties(properties):
    """One palette entry's properties, turned with the block."""
    out = {}
    for key, value in (properties or {}).items():
        if key == 'facing':
            out[key] = FACING[value]
        elif key == 'axis':
            out[key] = AXIS[value]
        elif key in SIDE:
            out[SIDE[key]] = value
        elif key == 'shape':
            out[key] = SHAPE.get(value, value)
        else:
            out[key] = value
    return out


def turn(root):
    """One quarter turn anticlockwise, in place: the positions and their palette entries."""
    wide = root['size'][0]
    for cell in root['blocks']:
        pos = cell['pos']
        x, y, z = pos[0], pos[1], pos[2]
        pos[0], pos[2] = z, wide - 1 - x
    for entity in root.get('block_entities') or []:
        pos = entity['pos']
        x, y, z = pos[0], pos[1], pos[2]
        pos[0], pos[2] = z, wide - 1 - x
    for entry in root['palette']:
        entry['Properties'] = turn_properties(entry.get('Properties'))
    root['size'][0], root['size'][2] = root['size'][2], root['size'][0]
    return root


def cells(root):
    palette = [tuple([entry.get('Name')] + sorted((entry.get('Properties') or {}).items()))
               for entry in root['palette']]
    here = {}
    for block in root['blocks']:
        x, y, z = block['pos']
        here[(x, y, z)] = palette[block['state']]
    return here


def doors(here):
    """Every door's lower and upper half, paired by column, with what each says."""
    pairs, lone = [], 0
    for (x, y, z), state in here.items():
        name, properties = state[0], dict(state[1:])
        if 'hinge' not in properties or properties.get('half') != 'lower':
            continue
        above = here.get((x, y + 1, z))
        if above is None or above[0] != name:
            lone += 1
            continue
        pairs.append((properties, dict(above[1:])))
    return pairs, lone


def broken(pairs):
    return [pair for pair in pairs
            if pair[0].get('facing') != pair[1].get('facing')
            or pair[0].get('hinge') != pair[1].get('hinge')]


def report(root, label):
    here = cells(root)
    pairs, lone = doors(here)
    print('%-8s size %s, %d cells, %d palette states, %d door pairs, %d unpaired, %d disagreeing'
          % (label, list(root['size']), len(here), len(root['palette']), len(pairs), lone, len(broken(pairs))))
    return here


def main(argv):
    parser = argparse.ArgumentParser(description="Turn Carn Dum's castle a quarter anticlockwise.")
    parser.add_argument('--write', action='store_true', help='write the turned file and read it back')
    parser.add_argument('--piece', default=str(PIECE), help='the template to turn')
    args = parser.parse_args(argv)

    path = pathlib.Path(args.piece)
    raw = path.read_bytes()
    before = report(read_nbt(raw), 'before')

    turned = turn(read_nbt(raw))
    after = report(turned, 'after')

    # The turn is its own inverse four times over: a second, third and fourth turn has to give the file back
    # exactly, which is the whole of the direction arithmetic in one check.
    check = read_nbt(raw)
    for _ in range(4):
        turn(check)
    print('four turns give the file back: %s' % (cells(check) == before and list(check['size']) == [169, 113, 145]))

    if not args.write:
        print('nothing written; pass --write to turn the file')
        return 0
    path.write_bytes(write_nbt(turned))
    reread = read_nbt(path.read_bytes())
    here = cells(reread)
    pairs, lone = doors(here)
    print('written  size %s, %d cells, %d palette states' % (list(reread['size']), len(here), len(reread['palette'])))
    print('reads back as turned: %s' % (len(here) == len(before) == 240870 and here == after))
    print('doors    %d pairs, %d unpaired, %d disagreeing' % (len(pairs), lone, len(broken(pairs))))
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
