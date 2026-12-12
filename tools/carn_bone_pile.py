#!/usr/bin/env python3
"""Cuts the bone pile the owner built by hand in the mod test world.

The owner's pile is a heap of nine blocks - three wide, two deep and three high - with a skull lying at each
foot, one standing on the heap's top and a wither skeleton skull set in its middle. Two of its bones are not
blocks at all: each is a `minecraft:bone` held by an **invisible item frame**, which is how a bone is made to
stick out sideways where no block can stand. The frames are entities, so they are carried in the piece's own
`entities` list, the same place a structure file keeps a chest's cart or a villager, and the game lays them
with the blocks.

Read out of `run/saves/Mod Test`: x -382..-380, y -31..-29, z -201..-200, at the stone pile south of the
spawn field. The bone blocks are all stood on end (`axis=y`); the skulls keep the owner's own rotations.

    python tools/carn_bone_pile.py                 # draw docs/images/carn-bone-pile.png
    python tools/carn_bone_pile.py --write         # also write carndum/carn_bone_pile.nbt
    python tools/carn_bone_pile.py --check --world "run/saves/Mod Test"   # the file against the world
"""
import argparse
import collections
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import grab_build as gb
import bone_pile_scan as scan

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
OUT = HERE.parent / 'docs/images/carn-bone-pile.png'

NAME = 'carn_bone_pile'
SIZE = (3, 3, 2)
ORIGIN = (-382, -31, -201)

BONE = 'minecraft:bone_block'
SKULL = 'minecraft:skeleton_skull'
WITHER = 'minecraft:wither_skeleton_skull'
VANILLA = {BONE, SKULL, WITHER}


def cells():
    """The nine blocks, cell for cell as the world has them: three courses over a three by two foot."""
    return {
        (0, 0, 0): (SKULL, (('powered', 'false'), ('rotation', '15'))),
        (1, 0, 0): (BONE, (('axis', 'y'),)),
        (2, 0, 0): (SKULL, (('powered', 'false'), ('rotation', '2'))),
        (0, 0, 1): (BONE, (('axis', 'y'),)),
        (1, 0, 1): (BONE, (('axis', 'y'),)),
        (2, 0, 1): (BONE, (('axis', 'y'),)),
        (1, 1, 0): (WITHER, (('powered', 'false'), ('rotation', '15'))),
        (1, 1, 1): (BONE, (('axis', 'y'),)),
        (1, 2, 1): (SKULL, (('powered', 'false'), ('rotation', '15'))),
    }


def frames():
    """The owner's two invisible frames, in the piece's own frame: one bone each, the bytes the world saved."""
    held = [((0.5, 1.03125, 1.5), (0, 1, 1), 0),
            ((2.5, 1.03125, 1.5), (2, 1, 1), 2)]
    listed = []
    for pos, block, rotation in held:
        listed.append({
            'pos': gb.NbtList(6, [gb.NbtDouble(value) for value in pos]),
            'blockPos': gb.NbtList(3, list(block)),
            'nbt': {'id': 'minecraft:item_frame',
                    'Facing': gb.NbtByte(1),
                    'Invisible': gb.NbtByte(1),
                    'Fixed': gb.NbtByte(0),
                    'ItemRotation': gb.NbtByte(rotation),
                    'Item': {'id': 'minecraft:bone', 'count': 1}},
        })
    return listed


PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
COLOURS = {'bone_block': (186, 174, 146), 'skeleton_skull': (246, 242, 230),
           'wither_skeleton_skull': (58, 56, 60)}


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


def elevation(draw, blocks, size, x0, baseline, scale, across, other, stand=()):
    """One face flat: `across` is the horizontal axis, `other` the depth the face looks through."""
    for row in range(size[1]):
        for step in range(size[across]):
            found = None
            for depth in range(size[other]):
                pos = [0, 0, 0]
                pos[across] = step
                pos[1] = row
                pos[other] = depth
                if tuple(pos) in blocks:
                    found = blocks[tuple(pos)]
                    break
            if found:
                draw.rectangle((x0 + step * scale, baseline - (row + 1) * scale,
                                x0 + step * scale + scale - 1, baseline - row * scale - 1),
                               fill=colour(found[0]), outline=(60, 56, 66))
    # A held bone is no block, so it is drawn as the small stick it is: one tick on the face it hangs on.
    for step, row in stand:
        mid_x = x0 + step * scale + scale // 2
        mid_y = baseline - (row + 1) * scale + scale // 2
        draw.line((mid_x - 7, mid_y, mid_x + 7, mid_y), fill=(243, 239, 226), width=3)
        draw.line((mid_x - 7, mid_y, mid_x + 7, mid_y), fill=(90, 84, 70), width=1)


def read_back(path):
    root = gb.read_nbt(path.read_bytes())
    names = {gb.state_of(entry)[0] for entry in root['palette']}
    return root, names


def check(world, dimension):
    """The file against the world it came from: every cell, and both frames."""
    blocks, _, _ = gb.blocks_from_world(world, dimension, ORIGIN,
                                       (ORIGIN[0] + SIZE[0] - 1, ORIGIN[1] + SIZE[1] - 1,
                                        ORIGIN[2] + SIZE[2] - 1))
    wanted = cells()
    wrong = 0
    for pos, state in wanted.items():
        found = blocks.get((ORIGIN[0] + pos[0], ORIGIN[1] + pos[1], ORIGIN[2] + pos[2]))
        if found != state:
            wrong += 1
            print('    %-22s %s' % (str(pos), 'the file has %s, the world has %s' % (state, found)))
    print('  blocks: %d of %d cells as the file has them' % (len(wanted) - wrong, len(wanted)))
    found, _ = scan.frames(world, dimension)
    return wrong, found


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='write carndum/%s.nbt' % NAME)
    parser.add_argument('--force', action='store_true', help='write over a template that is there')
    parser.add_argument('--check', action='store_true', help='read the world box back and compare')
    parser.add_argument('--world', help='saved world folder, for --check')
    parser.add_argument('--dim', default='', help='dimension folder; blank for the overworld')
    args = parser.parse_args(argv[1:])

    blocks = cells()
    kinds = collections.Counter(state[0] for state in blocks.values())
    print('%-18s %d x %d x %d  %d blocks, %d frames' % ((NAME,) + SIZE + (len(blocks), len(frames()))))
    for block, count in kinds.most_common():
        print('   %-40s %d' % (block, count))

    if args.write:
        path = FOLDER / (NAME + '.nbt')
        if path.exists() and not args.force:
            raise SystemExit('%s is there already; --force writes over it' % path.name)
        gb.write_tile(blocks, (0, 0, 0), SIZE, path, False, entities=frames())
        root, names = read_back(path)
        held = root['entities']
        print('wrote %s, %d blocks, %d states, %d entities'
              % (path.name, len(root['blocks']), len(names), len(held)))
        for entry in held:
            print('   %-20s at %s, holds %s x%d'
                  % (entry['nbt']['id'], list(entry['pos']), entry['nbt']['Item']['id'],
                     entry['nbt']['Item']['count']))
        for name in sorted(names):
            if name not in VANILLA:
                raise SystemExit('%s carries %s, which is not a bone or a skull' % (path.name, name))

    if args.check:
        if not args.world:
            raise SystemExit('--check needs --world')
        wrong, found = check(args.world, args.dim)
        print('  frames in the world: %d' % len(found))
        for pos, kind, facing, item, hidden in found:
            print('    %-24s %s facing %s %s %s' % (kind, pos, facing,
                                                    'invisible' if hidden else 'shown',
                                                    '%s x%d' % item if item else 'empty'))
        if wrong:
            raise SystemExit('the file and the world differ')

    img = Image.new('RGB', (760, 470), PAGE)
    draw = ImageDraw.Draw(img)
    text(draw, (30, 16), 'Carn Dum - the bone pile', 22, True)
    text(draw, (30, 46), 'Nine blocks and two invisible frames: the bones that stick out are items, not blocks.',
         11, False, MUTED)
    draw.rounded_rectangle((30, 74, 730, 452), radius=10, fill=CARD, outline=BORDER)
    text(draw, (46, 86), NAME, 14, True)
    text(draw, (46, 106), '%d by %d by %d, %d blocks, %d frames' % (SIZE[0], SIZE[2], SIZE[1],
                                                                   len(blocks), len(frames())), 10,
         False, MUTED)
    text(draw, (46, 122), 'a heap at a wall foot: three wide, two deep, three high', 10, False, MUTED)

    elevation(draw, blocks, SIZE, 60, 330, 46, 0, 2, stand=((0, 1), (2, 1)))
    elevation(draw, blocks, SIZE, 300, 330, 46, 2, 0)
    text(draw, (46, 342), 'front: skulls at the foot, wither skull over them', 10, False, MUTED)
    text(draw, (300, 342), 'side: two deep', 10, False, MUTED)

    text(draw, (46, 380), 'Each frame keeps the world\'s own facing, turn and invisibility.', 10, False, MUTED)
    text(draw, (46, 396), 'The piece carries both in its entities list, and the game lays them with the bones.',
         10, False, MUTED)
    text(draw, (46, 420), 'wither skeleton skull', 9, False, MUTED)
    draw.rectangle((180, 421, 192, 429), fill=COLOURS['wither_skeleton_skull'], outline=(60, 56, 66))
    img.save(OUT)
    print('wrote', OUT)
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
