#!/usr/bin/env python3
"""Re-palettes the owner's second barracks and his workshop into Carn Dum's materials, in place.

    python tools/carn_dum_new_builds.py            # say what each piece is and what would change
    python tools/carn_dum_new_builds.py --write    # swap both and read each one back

On 17 December 2026 the owner put two new schematics in `structure/carndum/`:

    carn_dum_barracks_2.nbt           36 x 26 x 42, 7,116 cells, 77 block kinds
    carn_dum_workshop-bloxelizer.nbt  29 x 24 x 22, 2,221 cells, 33 block kinds

They came in vanilla and were swapped by material, using the same table `carn_town_kit` and
`carn_dum_builds` use, with the rest of the vanilla palette these two add:

- **sandstone** to smooth mountain stone (the castle's quartz rule), **mycelium** to grass block,
  **birch logs** to Fangorn logs, **iron blocks** to `block_morguliron`, **nether brick fences** to
  `morguliron_bars` (they keep their connections), **obsidian** and **lapis ore** to dark stone,
  **diamond ore** to iron stone.
-   **The trims the barracks uses for colour:** diamond blocks become smooth mountain stone and brown
  mushroom blocks dark stone brick (the pale and dark dentils of its roof edge); its 21 sponge blocks
  become lit `morgul_lantern`, and its two gold blocks - at opposite corners of the box, (35,0,0) and
  (0,25,41) - are selection markers and go. The workshop's two sponges - at (28,0,0) and (0,0,21) -
  are its own opposite-corner markers and go too.
- **Redstone:** lamps to glowstone, dispensers to `barrel_fangornoak`, torches to the mod's own; the
  redstone dust, levers, signs, garden flowers, sapling, mushroom and the one note block are stripped.
- **The workshop takes the clean name `carn_dum_workshop.nbt`;** the `-bloxelizer` file name was the
  source tool's, not a piece name. The original is backed up and removed once the new file is verified.

What stays vanilla is the ground (dirt, grass, gravel, sand, water, snow), the cloth (all wool
colours), the garrison's furnishings (chests, furnaces, crafting tables, cauldrons, a brewing stand),
glass, glowstone, cobweb, dead bush, melon and both kinds of rail - the storehouse already keeps ten
rails. Both files are read back cell for cell and every mod block is checked against `TolkienBlocks`.

Nothing here is placed in a world.
"""
import argparse
import collections
import datetime
import os
import pathlib
import shutil
import sys

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import carn_dum_builds as builds  # noqa: E402
import carn_town_kit as kit  # noqa: E402
import grab_build as gb  # noqa: E402

FOLDER = HERE.parent / 'src/main/resources/data/tolkienmobs/structure/carndum'
BACKUPS = HERE.parent / '.build'

# (source stem, written stem, label, marker block, the two opposite-corner marker cells)
PIECES = [
    ('carn_dum_barracks_2', 'carn_dum_barracks_2', 'the second barracks',
     'minecraft:gold_block', ((35, 0, 0), (0, 25, 41))),
    ('carn_dum_workshop-bloxelizer', 'carn_dum_workshop', 'the workshop',
     'minecraft:sponge', ((28, 0, 0), (0, 0, 21))),
]

# Blocks these two add to the swaps `carn_dum_builds` already carries.
NEW = {
    'minecraft:sandstone': 'tolkienmobs:smooth_mountain_stone',
    'minecraft:mycelium': 'minecraft:grass_block',
    'minecraft:birch_log': 'tolkienmobs:log_fangornoak',
    'minecraft:stripped_birch_log': 'tolkienmobs:stripped_log_fangornoak',
    'minecraft:iron_block': 'tolkienmobs:block_morguliron',
    'minecraft:nether_brick_fence': 'tolkienmobs:morguliron_bars',
    'minecraft:obsidian': 'tolkienmobs:dark_stone',
    'minecraft:lapis_ore': 'tolkienmobs:dark_stone',
    'minecraft:diamond_ore': 'tolkienmobs:iron_stone',
    'minecraft:diamond_block': 'tolkienmobs:smooth_mountain_stone',
}
# A different shape or no state of its own, so the cell is filled plain.
NEW_RESHAPE = {
    'minecraft:brown_mushroom_block': 'tolkienmobs:dark_stone_bricks',
    'minecraft:oak_leaves': 'tolkienmobs:hardened_leaves_fangornoak',
    'minecraft:redstone_lamp': 'minecraft:glowstone',
    'minecraft:dispenser': 'tolkienmobs:barrel_fangornoak',
}
# What these two leave vanilla on purpose.
KEEP_VANILLA = {
    'minecraft:air', 'minecraft:water', 'minecraft:dirt', 'minecraft:grass_block',
    'minecraft:gravel', 'minecraft:sand', 'minecraft:snow_block', 'minecraft:dead_bush',
    'minecraft:melon', 'minecraft:glass', 'minecraft:glowstone', 'minecraft:cobweb',
    'minecraft:chest', 'minecraft:furnace', 'minecraft:crafting_table', 'minecraft:cauldron',
    'minecraft:brewing_stand', 'minecraft:rail', 'minecraft:powered_rail',
    'minecraft:white_wool', 'minecraft:black_wool', 'minecraft:brown_wool', 'minecraft:red_wool',
    'minecraft:gray_wool', 'minecraft:light_blue_wool', 'minecraft:yellow_wool',
    'minecraft:green_wool', 'minecraft:blue_wool',
}


def strip_reason(name):
    """What the kits strip, plus the garden odds and the note block these two carry."""
    why = builds.strip_reason(name)
    if why:
        return why
    if name in ('minecraft:red_mushroom', 'minecraft:oak_sapling'):
        return 'a garden plant'
    if name == 'minecraft:note_block':
        return 'a note block'
    return None


def transform(blocks, table, known):
    """The swapped cells and what was taken out; keeps a block's state where the swap is the same shape."""
    out, dropped, changes = {}, collections.Counter(), collections.Counter()
    for pos, state in blocks.items():
        name = state[0]
        props = state[1] if len(state) > 1 else ()
        why = strip_reason(name)
        if why:
            dropped[why] += 1
            continue
        if name == 'minecraft:sponge':
            target = 'tolkienmobs:morgul_lantern'
            out[pos] = (target, (('hanging', 'false'), ('lit', 'true'), ('waterlogged', 'false')))
            changes[(name, target)] += 1
        elif name == 'minecraft:redstone_wall_torch':
            target = 'tolkienmobs:wall_torch_fangornoak'
            out[pos] = (target, tuple((key, value) for key, value in props if key == 'facing'))
            changes[(name, target)] += 1
        elif name in NEW_RESHAPE:
            target = NEW_RESHAPE[name]
            out[pos] = (target, ())
            changes[(name, target)] += 1
        elif name in builds.RESHAPE:
            target = builds.RESHAPE[name]
            out[pos] = (target, ())
            changes[(name, target)] += 1
        elif name in kit.RESHAPE:
            target = kit.RESHAPE[name]
            out[pos] = (target, ())
            changes[(name, target)] += 1
        elif name in table:
            target = table[name]
            out[pos] = (target, props)
            changes[(name, target)] += 1
        else:
            out[pos] = state
    for name, target in list(NEW.items()):
        if target.startswith('tolkienmobs:') and target.split(':', 1)[1] not in known:
            raise SystemExit('the pack does not register %s' % target)
    for name, target in list(NEW_RESHAPE.items()):
        if target.startswith('tolkienmobs:') and target.split(':', 1)[1] not in known:
            raise SystemExit('the pack does not register %s' % target)
    return out, dropped, changes


def verify(path, size, expected, known):
    """Reads the file back: its box, every cell, every mod block name, and no stray vanilla block."""
    root = gb.read_nbt(path.read_bytes())
    box = tuple(int(value) for value in root['size'])
    if box != tuple(size):
        return 'size reads %s, not %s' % (box, size)
    back, _ = gb.blocks_from_template(root)
    if back != expected:
        missing = sorted(set(expected) - set(back))
        extra = sorted(set(back) - set(expected))
        return 'cells differ: %d missing %s, %d extra %s' % (len(missing), missing[:3], len(extra), extra[:3])
    for entry in root['palette']:
        name = entry.get('Name', 'minecraft:air')
        if name.startswith('tolkienmobs:') and name.split(':', 1)[1] not in known:
            return 'the pack does not register %s' % name
    stray = sorted({state[0] for state in back.values()
                    if state[0].startswith('minecraft:') and state[0] not in KEEP_VANILLA})
    if stray:
        return 'left vanilla: %s' % ', '.join(stray)
    if root.get('entities') or root.get('block_entities'):
        return 'carries entities'
    return None


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='swap both pieces and read each back')
    args = parser.parse_args(argv[1:])

    table, unregistered = kit.mapping()
    table.update(builds.EXTRA)
    table.update(NEW)
    known = kit.registered()
    if unregistered:
        print('not in the pack, left as they are:', unregistered)
    print('swapping %d vanilla blocks' % len(table))

    backup = None
    if args.write:
        stamp = datetime.datetime.now().strftime('%Y-%m-%d-%H%M')
        backup = BACKUPS / ('backup-%s-carndum-new-builds' % stamp)
        n = 2
        while backup.exists() and any(backup.iterdir()):
            backup = BACKUPS / ('backup-%s-carndum-new-builds-%d' % (stamp, n))
            n += 1
        backup.mkdir(parents=True, exist_ok=True)

    problems = 0
    for source_stem, dest_stem, label, marker, marker_cells in PIECES:
        source = FOLDER / (source_stem + '.nbt')
        dest = FOLDER / (dest_stem + '.nbt')
        root = gb.read_nbt(source.read_bytes())
        blocks, size = gb.blocks_from_template(root)
        found = {pos for pos, state in blocks.items() if state[0] == marker}
        if found != set(marker_cells):
            print('FAIL %s: %s markers are %s, wanted %s' % (source.name, marker, sorted(found), sorted(marker_cells)))
            problems += 1
            continue
        for pos in marker_cells:
            del blocks[pos]

        swapped, dropped, changes = transform(blocks, table, known)
        posts = kit.support(swapped)
        if args.write:
            shutil.copy2(source, backup / source.name)

        counts = collections.Counter(state[0] for state in swapped.values())
        vanilla = {name: count for name, count in counts.items()
                   if name.startswith('minecraft:') and name != 'minecraft:air'}
        mods = {name: count for name, count in counts.items() if name.startswith('tolkienmobs:')}
        print('\n%-32s %s  %dx%dx%d  %d cells in, %d out, %d kinds'
              % (source.name, label, size[0], size[1], size[2], len(blocks) + len(marker_cells),
                 len(swapped), len(counts)))
        print('  markers dropped: %d %s at %s' % (len(marker_cells), marker.split(':')[1],
                                                 ', '.join('%d,%d,%d' % p for p in sorted(marker_cells))))
        print('  swapped: %d cells in %d changes' % (sum(changes.values()), len(changes)))
        for (old, new), count in changes.most_common():
            print('    %-34s -> %-36s %4d' % (old.split(':', 1)[1], new.split(':', 1)[1], count))
        if dropped:
            print('  stripped: %d cells' % sum(dropped.values()))
            for why, count in dropped.most_common():
                print('    %-28s %4d' % (why, count))
        if posts:
            print('  fence posts under torches replaced with logs: %d' % posts)
        print('  wrote palette: %d mod kinds (%d cells), %d vanilla kinds kept (%d cells)'
              % (len(mods), sum(mods.values()), len(vanilla), sum(vanilla.values())))
        print('  kept vanilla: %s' % ', '.join('%s %d' % (name.split(':', 1)[1], count)
                                               for name, count in sorted(vanilla.items())))

        stray = sorted(name for name in vanilla if name not in KEEP_VANILLA)
        if stray:
            print('FAIL left vanilla: %s' % ', '.join(stray))
            problems += 1
            continue

        if args.write:
            temp = dest.with_name(dest.name + '.writing.nbt')
            gb.write_tile(swapped, (0, 0, 0), list(size), temp, False)
            problem = verify(temp, size, swapped, known)
            if problem:
                temp.unlink(missing_ok=True)
                print('FAIL %s: %s' % (dest.name, problem))
                problems += 1
                continue
            os.replace(temp, dest)
            if source != dest:
                source.unlink()
            back, back_size = gb.blocks_from_template(gb.read_nbt(dest.read_bytes()))
            print('  wrote %s%s; read back %d cells at %dx%dx%d, every cell matching the swap'
                  % (dest.relative_to(FOLDER), '' if source_stem == dest_stem else ' (was %s)' % source.name,
                     len(back), back_size[0], back_size[1], back_size[2]))

    if not args.write:
        print('\nreport only; pass --write to swap the pieces')
        return 1 if problems else 0
    if problems:
        print('\n%d problem(s); original files are in %s' % (problems, backup.relative_to(BACKUPS.parent)))
        return 1
    print('\nswapped and read back both pieces; backup: %s' % backup.relative_to(BACKUPS.parent))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
