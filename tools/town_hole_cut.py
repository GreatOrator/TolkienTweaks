"""Cut the Town Hole open: a door you can walk in at the main level, and a way down to the lower level.

The owner's `hobbit.schem` is a burrow inside a 55 by 60 prism of hill, and every room in it is sealed:
sixteen doorways, and every one has a wall on the far side. Three cuts fix that, and each lands on
something the owner already built:

  * **The front door**, at x18 z33 on the west: a mangrove door with a plate either side and open
    terrace in front of it, so this one already led out - what it lacked was a front. It is widened
    to two leaves and the reveal of stairs and shutters round it cleared, so it reads as a door in a
    wall instead of a gate in a fence.
  * **The stairwell** at x37-43 z22-25: it runs from the lower level to course 13, and its head is
    sealed by one course of wall at z26 standing directly in front of the owner's own door at
    (39, 9-10, 27). Take that course out and the door opens onto the stairs.
  * **The light well** over the small lower room at x28-36 z37-41: the room's only door opens into a
    three-wide well (x38-40 z38-40) that climbs to course 12 and is capped, so the room can be
    reached from nowhere. Open the well's head into the second hall and put a ladder down it.

Nothing is invented: the doors are the owner's mangrove, the sill his own mangrove planks, the
ladder is the pack's own way down (its hobbit houses use one), and no wall is moved that is not
standing in front of a door.

Run with `--write` to save; without it the cuts are made and measured but the file is untouched.
"""
import pathlib
import sys
from collections import deque

sys.path.insert(0, pathlib.Path(__file__).resolve().parent)
import grab_build as gb

PATH = pathlib.Path("src/main/resources/data/tolkienmobs/structure/micheldelving/town_hole.nbt")

AIR = ("minecraft:air", ())
PLANKS = ("minecraft:mangrove_planks", ())
LADDER = ("minecraft:ladder", (("facing", "south"), ("waterlogged", "false")))

SOFT = ("door", "sign", "torch", "candle", "carpet", "tripwire", "button", "lever",
        "short_grass", "tall_grass", "fern", "poppy", "dandelion", "bush", "flower", "sapling",
        "wheat", "vine", "azalea_leaves")


def door(hinge, half):
    return ("minecraft:mangrove_door",
            (("facing", "east"), ("half", half), ("hinge", hinge), ("open", "false"),
             ("powered", "false")))


def load():
    root = gb.read_nbt(PATH.read_bytes())
    size = tuple(int(v) for v in root["size"])
    states = root["palette"]
    blocks = {}
    for entry in root["blocks"]:
        pos = tuple(int(v) for v in entry["pos"])
        state = states[int(entry["state"])]
        blocks[pos] = (state["Name"], tuple(sorted(state.get("Properties", {}).items())))
    entities = {tuple(int(v) for v in b["pos"]): b["nbt"] for b in root["blocks"] if "nbt" in b}
    return blocks, size, entities, root


# --- what a hobbit can stand in, on and beside ------------------------------------------------
def kind(state):
    return None if state is None else state[0].split(":")[-1]


def props(state):
    return dict(state[1]) if state else {}


def soft(state):
    k = kind(state)
    if k is None:
        return True
    if 'potted' in k:
        return False
    return any(s in k for s in SOFT)


def climbable(state):
    return kind(state) == "ladder"


def walkable_floor(state):
    """A block you can stand on the top of: solid, or a bottom slab, a stair, a plate."""
    k = kind(state)
    if k is None:
        return False
    if 'slab' in k or 'stairs' in k or 'trapdoor' in k:
        return props(state).get('half', props(state).get('type', 'bottom')) == 'bottom'
    if 'fence' in k or 'pane' in k or 'wall_' in k or k.endswith('_wall'):
        return True
    return not soft(state) and 'door' not in k


def passable(state, doors_open=True):
    k = kind(state)
    if k is None:
        return True
    if k == 'ladder':
        return True
    if 'door' in k and 'trapdoor' not in k:
        return doors_open
    return soft(state)


def standable(blocks, p, doors_open=True):
    """A hobbit stands here only if the course above is open too: two courses is the height."""
    st = blocks.get(p)
    if climbable(st):
        return True
    if not passable(st, doors_open):
        return False
    if not passable(blocks.get((p[0], p[1] + 1, p[2])), doors_open):
        return False
    below = blocks.get((p[0], p[1] - 1, p[2]))
    if climbable(below):
        return True
    return walkable_floor(below)


def reach(blocks, start, doors_open=True, size=(60, 60, 70)):
    """Everything a hobbit can get to from `start`: walk, step up one, drop, climb a ladder."""
    seen = {start}
    q = deque([start])
    while q:
        p = q.popleft()
        x, y, z = p
        moves = []
        if climbable(blocks.get(p)):
            for dy in (1, -1):
                moves.append((x, y + dy, z))
        for dx in (-1, 0, 1):
            for dz in (-1, 0, 1):
                if not (dx or dz):
                    continue
                for dy in (0, 1):
                    moves.append((x + dx, y + dy, z + dz))
                # fall: through open air until something to stand on
                qy = y - 1
                while qy > 0 and passable(blocks.get((x + dx, qy, z + dz)), doors_open):
                    if standable(blocks, (x + dx, qy, z + dz), doors_open):
                        moves.append((x + dx, qy, z + dz))
                        break
                    qy -= 1
        for m in moves:
            if m in seen:
                continue
            if 0 <= m[0] < size[0] and 0 <= m[1] < size[1] and 0 <= m[2] < size[2] \
                    and standable(blocks, m, doors_open):
                seen.add(m)
                q.append(m)
    return seen


def rooms(blocks, size):
    """The air rooms, as sealed pockets (doors counted as walls)."""
    sx, sy, sz = size
    seen = set()
    found = []
    for y in range(sy):
        for x in range(sx):
            for z in range(sz):
                p = (x, y, z)
                if p in seen or p in blocks:
                    continue
                q = deque([p]); seen.add(p); cells = []
                while q:
                    c = q.popleft(); cells.append(c)
                    for d in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
                        n = (c[0] + d[0], c[1] + d[1], c[2] + d[2])
                        if 0 <= n[0] < sx and 0 <= n[1] < sy and 0 <= n[2] < sz \
                            and n not in seen and n not in blocks:
                            seen.add(n); q.append(n)
                found.append(cells)
    found.sort(key=len, reverse=True)
    return found


def cut_plan():
    """Every cell the three cuts touch, and the state it should end in."""
    plan = {}

    def put(pos, state, why):
        plan[pos] = (state, why)

    # 1. the front door, x17-19 z32-33 y9-10, widened to two leaves
    for x in range(17, 20):
        for z in (32, 33):
            for y in (9, 10):
                put((x, y, z), AIR, "front door opening")
    for x in (17, 18):
        for z in (32, 33):
            put((x, 8, z), PLANKS, "front threshold")
    put((18, 9, 32), door("left", "lower"), "front door leaf")
    put((18, 10, 32), door("left", "upper"), "front door leaf")
    put((18, 9, 33), door("right", "lower"), "front door leaf")
    put((18, 10, 33), door("right", "upper"), "front door leaf")

    # 2. the one course of wall in front of the owner's door at (39, 9-10, 27)
    for x in (39, 40):
        for y in (9, 10):
            put((x, y, 26), AIR, "stairwell head")

    # 3. the light well over the small lower room: its head, and a ladder down it
    for z in (38, 39):
        for y in (9, 10):
            put((37, y, z), AIR, "light well head")
    for y in range(4, 10):
        put((39, y, 38), AIR, "ladder chase")
    for y in range(4, 10):
        put((39, y, 38), LADDER, "ladder")
    return plan


def main():
    blocks, size, entities, root = load()
    sx, sy, sz = size
    before = len(blocks)
    print("town_hole: %d x %d x %d, %d blocks, %d block entities" % (sx, sy, sz, before, len(entities)))

    plan = cut_plan()

    def apply():
        changed = []
        for pos, (state, why) in plan.items():
            old = blocks.get(pos)
            if old == state or (old is None and state[0] == "minecraft:air"):
                continue
            changed.append((pos, old, state, why))
            if state[0] == "minecraft:air":
                blocks.pop(pos, None)
                entities.pop(pos, None)
            else:
                blocks[pos] = state
        return sorted(changed)
    changed = apply()
    print("\n%d cells changed:" % len(changed))
    for pos, old, new, why in changed:
        print("  %-10s %-40s -> %-30s %s" % (
            "%d,%d,%d" % pos,
            "air" if old is None else old[0].replace("minecraft:", "") + str(props(old) or ""),
            new[0].replace("minecraft:", "") + str(props(new) or ""), why))

    # --- measure
    found = [cells for cells in rooms(blocks, size) if 25 < len(cells) < 3000]
    print("\nrooms (doors counted as walls):")
    for cells in found:
        xs = [c[0] for c in cells]; ys = [c[1] for c in cells]; zs = [c[2] for c in cells]
        print("  %5d cells  x%2d-%2d y%2d-%2d z%2d-%2d" % (
            len(cells), min(xs), max(xs), min(ys), max(ys), min(zs), max(zs)))

    terrace = (16, 9, 33)
    outside = reach(blocks, terrace, size=size)
    hall = reach(blocks, (20, 9, 4) if standable(blocks, (20, 9, 4)) else (21, 9, 5), size=size)
    print("\nfrom the terrace a hobbit reaches %d cells (doors counted as walls)" % len(outside))
    print("from the hall floor a hobbit reaches %d cells (doors counted as walls)" % len(hall))
    for cells in found:
        xs = [c[0] for c in cells]; ys = [c[1] for c in cells]; zs = [c[2] for c in cells]
        stand = [c for c in cells if standable(blocks, c, doors_open=False)]
        inside = [c for c in stand if c in hall]
        print("  room x%2d-%2d y%2d-%2d z%2d-%2d: %4d cells, %3d standable, %3d reached from the hall, %3d from outside"
              % (min(xs), max(xs), min(ys), max(ys), min(zs), max(zs),
                 len(cells), len(stand), len(inside), len([c for c in stand if c in outside])))

    print("\n%d blocks now, %d block entities" % (len(blocks), len(entities)))
    if "--write" in sys.argv:
        gb.write_tile(blocks, (0, 0, 0), [sx, sy, sz], PATH, False, entities)
        print("wrote %s" % PATH)


if __name__ == "__main__":
    main()
