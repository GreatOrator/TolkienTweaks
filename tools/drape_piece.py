"""Raise a piece's ground to a course, carrying what stands on it up with it.

The byre's ground is a terraced garden falling ten courses to its pond, all of it inside the box below the
course the doors stand on, so in a flat town the plot is a pit with the town's lawn for its walls. Filling it
flat would bury the garden - its hedges, brick path and steps, its gates, its rails, its trees and its pond -
which is not what raising the ground should cost.

So each column's own stack is lifted by exactly as much as its ground rises, and the ground beneath is filled:
the terrain, its paving, the hedges and the trees on it all land together at the new grade, keeping their
heights relative to each other, so the garden's plan survives on a flat lawn. A column that has something
above the grade - the byre's platform, a canopy over a trunk - is lifted only as far as its headroom allows
and then filled under, so nothing is pushed into what is already there.

    python build/tmp/drape_byre.py           # say what would change
    python build/tmp/drape_byre.py --write
"""
import sys
from collections import Counter
from pathlib import Path

sys.path.insert(0, 'tools')
import grab_build as G
from grab_build import NbtList

PIECE = Path('src/main/resources/data/tolkienmobs/structure/micheldelving/byre.nbt')
TARGET = 12          # floor 13, the town's 102
WATER = 'minecraft:water'
DIRT = 'minecraft:dirt'

# Terrain and paving: what a person stands on. Anything on top of it is carried up with it.
GROUND = {
    'minecraft:dirt', 'minecraft:grass_block', 'minecraft:coarse_dirt', 'minecraft:rooted_dirt',
    'minecraft:podzol', 'minecraft:mycelium', 'minecraft:moss_block', 'minecraft:mud',
    'minecraft:packed_mud', 'minecraft:clay', 'minecraft:stone', 'minecraft:cobblestone',
    'minecraft:mossy_cobblestone', 'minecraft:gravel', 'minecraft:sand', 'minecraft:red_sand',
    'minecraft:sandstone', 'minecraft:dirt_path', 'minecraft:bricks', 'minecraft:stone_bricks',
    'minecraft:cracked_stone_bricks', 'minecraft:mossy_stone_bricks', 'minecraft:chiseled_stone_bricks',
    'minecraft:andesite', 'minecraft:granite', 'minecraft:diorite', 'minecraft:tuff',
    'minecraft:snow_block', 'minecraft:farmland',
}
PAVING_SUFFIXES = ('_stairs', '_slab')


def is_groundish(name):
    if name in GROUND or name == WATER or name.endswith(PAVING_SUFFIXES):
        return True
    return False


def drape(path, target, write=False):
    root = G.read_nbt(path.read_bytes())
    states = [G.state_of(e) for e in root['palette']]
    blocks = {tuple(b['pos']): b['state'] for b in root['blocks']}
    at = {pos: states[state] for pos, state in blocks.items()}
    usage = Counter(blocks.values())

    by_name = {}
    for index, (name, props) in enumerate(states):
        by_name.setdefault(name, Counter())[index] = usage[index]

    def pick(name):
        counts = by_name.get(name)
        return states[counts.most_common(1)[0][0]] if counts else (name, ())

    fill = pick(DIRT)
    sx, sy, sz = G.blocks_from_template(root)[1]

    columns = {}
    for (x, y, z) in at:
        columns.setdefault((x, z), []).append(y)

    lifted_blocks = added = 0
    deltas = Counter()
    capped = []
    for (x, z), ys in sorted(columns.items()):
        below = sorted(y for y in ys if y < target)
        above = sorted(y for y in ys if y >= target)
        if not below:
            # A canopy over the old bank: give it the lawn to stand on, so no hole is left under it.
            if above and (x, target, z) not in at and 'leaves' in at[(x, above[0], z)][0]:
                at[(x, target, z)] = pick('minecraft:grass_block')
                blocks[(x, target, z)] = None
                added += 1
            continue

        # The ground is the run of ground and paving up from the column's own base: a hedge, a fence, a step
        # standing over a gap or a floor over a room is not the surface, so it is carried up rather than buried.
        holds = set(below)
        terrain = None
        y = below[0]
        while y in holds and is_groundish(at[(x, y, z)][0]):
            terrain = y
            y += 1
        if terrain is None:
            terrain = below[0]  # nothing under it: the column's own base is what it stands on
        top = max(below)
        ceil = above[0] if above else None
        need = target - terrain
        cap = (ceil - 1 - top) if ceil is not None else need
        delta = max(0, min(need, cap))
        if delta == 0:
            continue  # already at the grade, or under something that is
        deltas[delta] += 1
        if delta < need:
            capped.append((x, z, terrain, top, ceil))

        stack = [(y, at[(x, y, z)]) for y in below]
        for y, _ in stack:
            del at[(x, y, z)]
            del blocks[(x, y, z)]
        for y, state in stack:
            moved = y + delta
            if moved >= target and ceil is not None and moved >= ceil:
                continue  # headroom ran out: the block above keeps its cell
            at[(x, moved, z)] = state
            blocks[(x, moved, z)] = None
            lifted_blocks += 1

        bottom = min(y for y, _ in stack) + delta
        ground = terrain + delta
        for y in range(0, bottom):
            if (x, y, z) not in at:
                at[(x, y, z)] = fill
                blocks[(x, y, z)] = None
                added += 1
        if ground < target - 1:
            for y in range(ground + 1, target):
                if (x, y, z) not in at:
                    at[(x, y, z)] = fill
                    blocks[(x, y, z)] = None
                    added += 1
        if (x, target, z) not in at:
            # The column's own surface, so a path stays a path and a lawn stays a lawn.
            at[(x, target, z)] = at.get((x, ground, z), fill)
            added += 1

    # Rebuild the palette from what is used.
    order, index_of = [], {}
    for pos in sorted(at):
        state = at[pos]
        if state not in index_of:
            index_of[state] = len(order)
            order.append(state)
    root['palette'] = NbtList(10, [{'Name': name, **({'Properties': dict(props)} if props else {})}
                                   for name, props in order])
    root['blocks'] = NbtList(10, [{'pos': NbtList(3, list(pos)), 'state': index_of[at[pos]]}
                                  for pos in sorted(at)])
    if write:
        path.write_bytes(G.write_nbt(root))

    # What the result is.
    tops = {}
    for (x, y, z) in at:
        tops[(x, z)] = max(tops.get((x, z), -1), y)
    under = sum(1 for (x, z), t in tops.items() if t < target and (x, target, z) not in at)
    water = [(x, y, z) for (x, y, z), s in at.items() if s[0] == WATER]
    water_cols = {}
    for x, y, z in water:
        water_cols.setdefault((x, z), []).append(y)
    print('%s: %s %d blocks lifted, %d filled, %d blocks, %d water in %d columns, palette %d'
          % (path.name, 'lifted' if write else 'would lift', lifted_blocks, added, len(at), len(water),
             len(water_cols), len(order)))
    print('   lifts: %s' % dict(sorted(deltas.items())))
    print('   capped by headroom: %d %s' % (len(capped), capped[:6]))
    print('   columns left below the grade with nothing at it: %d' % under)
    print('   tops: %s' % dict(sorted(Counter(tops.values()).items())))
    print('   water depths: %s, surface courses %s'
          % (dict(sorted(Counter(len(v) for v in water_cols.values()).items())),
             dict(sorted(Counter(max(v) for v in water_cols.values()).items()))))
    return lifted_blocks, added


drape(PIECE, TARGET, write='--write' in sys.argv)
