"""Clear the cut-away waterlogging out of structure pieces, keeping the blocks that stand in water.

A piece is cut out of a saved world, so a leaf, a rail or a stair that stood in or beside water there is
written into its palette with `waterlogged=true`, and the towns place every piece with
`LiquidSettings.IGNORE_WATERLOGGING` - which keeps each stored state exactly as it is and never looks at the
water round the new site. So a wet block arrives wet in a dry town and nothing in the world dries it.

A block is only in water if one of its six sides is water in the piece itself, and that is the test used
here: everything else is written dry, which is what the block defaults to. A block that was wet when the
piece was cut and now has no water beside it is water that has since receded, not a block to keep wet -
the old flag is the thing that is wrong, so it cannot be its own evidence.

    python tools/dry_pieces.py pieces/micheldelving/byre.nbt     # say what would change
    python tools/dry_pieces.py --write pieces/                   # dry every .nbt under a directory
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import grab_build as G
from grab_build import NbtList

WATER = {'minecraft:water'}
SIDES = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))


def dry(path, write):
    root = G.read_nbt(path.read_bytes())
    if 'palette' not in root:
        return None
    entries = list(root['palette'])
    states = [G.state_of(entry) for entry in entries]
    index_of = {state: i for i, state in enumerate(states)}
    blocks = root['blocks']
    at = {tuple(b['pos']): states[b['state']] for b in blocks}
    water = {pos for pos, state in at.items() if state[0] in WATER}

    dried = kept = 0
    for block in blocks:
        x, y, z = pos = tuple(block['pos'])
        name, props = states[block['state']]
        if dict(props).get('waterlogged') != 'true':
            continue
        if any((x + dx, y + dy, z + dz) in water for dx, dy, dz in SIDES):
            kept += 1
            continue
        trimmed = tuple(kv for kv in props if kv[0] != 'waterlogged')
        state = (name, trimmed)
        if state not in index_of:
            entry = {'Name': name}
            if trimmed:
                entry['Properties'] = dict(trimmed)
            entries.append(entry)
            index_of[state] = len(entries) - 1
        block['state'] = index_of[state]
        dried += 1

    if dried and write:
        root['palette'] = NbtList(10, entries)
        path.write_bytes(G.write_nbt(root))
    return dried, kept, len(blocks), len(water)


def main(argv):
    write = '--write' in argv
    names = [arg for arg in argv if not arg.startswith('--')]
    if not names:
        print(__doc__)
        return 1
    for name in names:
        target = Path(name)
        for path in sorted(target.rglob('*.nbt')) if target.is_dir() else [target]:
            result = dry(path, write)
            if result is None:
                print('%-50s no single palette, skipped' % path.name)
                continue
            dried, kept, blocks, water = result
            print('%-50s %s %5d, kept %4d in water  (%d blocks, %d water)'
                  % (path.name, 'dried' if write else 'would dry', dried, kept, blocks, water))
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
