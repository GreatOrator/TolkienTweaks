#!/usr/bin/env python3
"""Finds and removes floating glowstone from every structure template, in place.

    python tools/floating_glowstone.py            # say what would come out, write nothing
    python tools/floating_glowstone.py --write    # back up, cut it out, read each file back

Schematic tools often leave a glowstone marker in the corner of a template's box, and some of
the pack's pieces still carry theirs. A glowstone is floating when its face-connected group of
glowstone touches nothing at all: no other block on any face, edge or corner. That leaves
every lamp that hangs from a fence or a ceiling, every light set into a roof or leaves, and the
glowstone built into a base corner. Only the lone markers in empty space come out.

The scan reads both structure folders:

    src/main/resources/data/tolkienmobs/structure
    src/generated/resources/data/tolkienmobs/structure

Nothing is written without `--write`. Each file is backed up under
`.build/backup-<date>-<time>-floating-glowstone/`, then read back: its size and palette must
be unchanged, every remaining block must stand exactly where it did, the removed cells must be
gone, and the scan must find no floating glowstone left. A file that fails a check is reported
and its original is not replaced.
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
import grab_build as gb  # noqa: E402

ROOT = HERE.parent
BACKUPS = ROOT / '.build'
STRUCTURES = [
    ROOT / 'src/main/resources/data/tolkienmobs/structure',
    ROOT / 'src/generated/resources/data/tolkienmobs/structure',
]
GLOWSTONE = 'minecraft:glowstone'
AIR = {'minecraft:air', 'minecraft:cave_air', 'minecraft:void_air', 'minecraft:structure_void'}
FACES = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))
AROUND = tuple((dx, dy, dz) for dx in (-1, 0, 1) for dy in (-1, 0, 1) for dz in (-1, 0, 1)
               if (dx, dy, dz) != (0, 0, 0))


def blocks_of(root):
    """Every written cell as {(x, y, z): name}, plus the palette's states."""
    palette = [gb.state_of(entry) for entry in root['palette']]
    blocks = {}
    for entry in root['blocks']:
        pos = tuple(int(value) for value in entry['pos'])
        blocks[pos] = palette[entry['state']][0]
    return blocks, palette


def floating_glowstone(blocks):
    """Glowstone cells whose face-connected glowstone group touches no block outside itself."""
    glow = {pos for pos, name in blocks.items() if name == GLOWSTONE}
    seen = set()
    floating = set()
    for start in sorted(glow):
        if start in seen:
            continue
        stack = [start]
        seen.add(start)
        group = set()
        while stack:
            x, y, z = stack.pop()
            group.add((x, y, z))
            for dx, dy, dz in FACES:
                neighbor = (x + dx, y + dy, z + dz)
                if neighbor in glow and neighbor not in seen:
                    seen.add(neighbor)
                    stack.append(neighbor)
        touches = False
        for x, y, z in group:
            for dx, dy, dz in AROUND:
                neighbor = (x + dx, y + dy, z + dz)
                if neighbor in group:
                    continue
                name = blocks.get(neighbor)
                if name is not None and name not in AIR:
                    touches = True
                    break
            if touches:
                break
        if not touches:
            floating |= group
    return floating


def verify(path, before_root, before_size, before_blocks, removed):
    """Reads the file back and checks that only the floating glowstone cells changed."""
    root = gb.read_nbt(path.read_bytes())
    size = tuple(int(value) for value in root['size'])
    if size != before_size:
        return 'size reads %s, not %s' % (size, before_size)
    palette = [gb.state_of(entry) for entry in root['palette']]
    before_palette = [gb.state_of(entry) for entry in before_root['palette']]
    if palette != before_palette:
        return 'palette changed'
    blocks, _ = blocks_of(root)
    wanted = {pos: name for pos, name in before_blocks.items()
              if not (pos in removed and name == GLOWSTONE)}
    if blocks != wanted:
        missing = sorted(set(wanted) - set(blocks))
        extra = sorted(set(blocks) - set(wanted))
        changed = sorted(pos for pos in set(wanted) & set(blocks) if wanted[pos] != blocks[pos])
        return 'cells differ: %d missing, %d extra, %d changed' % (len(missing), len(extra), len(changed))
    if floating_glowstone(blocks):
        return 'floating glowstone still present'
    if root.get('entities') != before_root.get('entities'):
        return 'entities changed'
    if root.get('block_entities') != before_root.get('block_entities'):
        return 'block entities changed'
    return None


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--write', action='store_true', help='cut out the floating glowstone and read back')
    args = parser.parse_args(argv[1:])

    files = sorted({path for folder in STRUCTURES if folder.is_dir()
                    for path in folder.rglob('*.nbt')})
    found = []
    with_glowstone = 0
    total_glowstone = 0
    for path in files:
        data = path.read_bytes()
        raw = gb.gzip.decompress(data) if data[:2] == b'\x1f\x8b' else data
        if b'minecraft:glowstone' not in raw:
            continue
        root = gb.read_nbt(data)
        blocks, _ = blocks_of(root)
        glow = {pos for pos, name in blocks.items() if name == GLOWSTONE}
        if not glow:
            continue
        with_glowstone += 1
        total_glowstone += len(glow)
        floating = floating_glowstone(blocks)
        if floating:
            found.append((path, root, blocks, sorted(floating)))

    print('scanned %d templates in %d folders; %d carry glowstone (%d cells)'
          % (len(files), sum(folder.is_dir() for folder in STRUCTURES),
             with_glowstone, total_glowstone))
    print('%d file(s) with floating glowstone, %d cell(s)' % (len(found), sum(len(row[3]) for row in found)))
    for path, _, _, floating in found:
        print('  %-72s %s' % (path.relative_to(ROOT).as_posix(),
                              ', '.join('%d,%d,%d' % pos for pos in floating)))
    if not found:
        return 0
    if not args.write:
        print('\nreport only; pass --write to cut them out')
        return 0

    stamp = datetime.datetime.now().strftime('%Y-%m-%d-%H%M')
    backup = BACKUPS / ('backup-%s-floating-glowstone' % stamp)
    backup.mkdir(parents=True, exist_ok=True)
    problems = 0
    changed = 0
    for path, root, blocks, floating in found:
        relative = path.relative_to(ROOT).as_posix()
        backup_path = backup / path.name
        if backup_path.exists():
            print('FAIL %s: backup name %s already exists' % (relative, backup_path.name))
            problems += 1
            continue
        shutil.copy2(path, backup_path)
        before_size = tuple(int(value) for value in root['size'])
        keep = [entry for entry in root['blocks'] if tuple(int(v) for v in entry['pos']) not in set(floating)]
        root['blocks'] = gb.NbtList(10, keep)
        temp = path.with_name(path.name + '.writing.nbt')
        temp.write_bytes(gb.write_nbt(root))
        problem = verify(temp, root, before_size, blocks, set(floating))
        if problem:
            temp.unlink(missing_ok=True)
            print('FAIL %s: %s' % (relative, problem))
            problems += 1
            continue
        os.replace(temp, path)
        changed += 1
        print('cut %d floating glowstone from %s; read back %d blocks, every other cell unchanged'
              % (len(floating), relative, len(blocks) - len(floating)))

    if problems:
        print('%d problem(s); originals of every tried file are in %s'
              % (problems, backup.relative_to(ROOT).as_posix()))
        return 1
    print('cut %d file(s); backup: %s' % (changed, backup.relative_to(ROOT).as_posix()))
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
