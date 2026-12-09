"""Lays out Himbar's houses on its plots and writes the list `Sites.PLOTS` takes.

A plot is a rectangle of ground, the piece that stands in it and the way that piece is turned. The pass centres the
piece in the rectangle and sets it on the highest earth under the piece's own footprint, so this file's job is to say
where the rectangles are, work out the body the centring will give, and refuse the sheet if two bodies would meet or
if one would cross the wall, the hall, the well or a street.

Run it from the project root: `python -P tools/carn_himbar_plots.py`.
"""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
OUT = ROOT / "build/tmp/plots_java.txt"

TOWN = (4446, -8002, 4594, -7888)            # the wall's outer face
INNER = (4452, -7996, 4589, -7895)           # inside it: the west face is 4,451, the east 4,589
HALL = (4471, 4505, -7969, -7949)
WELL = (4520, 4531, -7960, -7949)
MAIN = (4511, 4516, -7996, -7894)
CROSS = [(-7975, -7970), (-7948, -7943), (-7921, -7916)]
BANDS = [(-7996, -7976), (-7969, -7949), (-7942, -7922), (-7915, -7895)]

# name: (structure, wide, deep, blocks) - the blocks read out of the files by build/tmp/wall_cost.py
PIECES = {
    "house_a": ("tolkienmobs:carndum/carn_town_house_a", 20, 19, 1054),
    "house_b": ("tolkienmobs:carndum/carn_town_house_b", 15, 20, 965),
    "hut": ("tolkienmobs:carndum/carn_town_hut", 13, 14, 366),
    "farm": ("tolkienmobs:carndum/carn_village_farm", 16, 28, 904),
}

# A hut stands back in its plot; a house fills its ground; a field keeps a yard.
YARD = {"house_a": 0, "house_b": 0, "hut": 2, "farm": 1}

# band, column, piece, turn. The hall covers band 2 at 4,471..4,505 and the well 4,520..4,531, so band 2 has room
# for one wide house east of the street and no more.
PLAN = [
    (0, 4452, "house_a", "NONE"),
    (0, 4472, "house_a", "NONE"),
    (0, 4492, "hut", "CLOCKWISE_180"),
    (0, 4517, "house_a", "NONE"),
    (0, 4537, "house_b", "NONE"),
    (0, 4556, "house_b", "NONE"),
    (0, 4573, "house_b", "NONE"),
    (1, 4452, "hut", "NONE"),
    (1, 4537, "house_a", "NONE"),
    (1, 4573, "hut", "CLOCKWISE_90"),
    (2, 4452, "house_a", "NONE"),
    (2, 4472, "house_a", "NONE"),
    (2, 4492, "house_b", "CLOCKWISE_180"),
    (2, 4517, "house_a", "NONE"),
    (2, 4537, "hut", "CLOCKWISE_90"),
    (2, 4556, "house_b", "NONE"),
    (3, 4452, "house_a", "NONE"),
    (3, 4472, "house_a", "NONE"),
    (3, 4492, "hut", "NONE"),
    (3, 4517, "house_a", "NONE"),
    (3, 4537, "house_b", "NONE"),
    (3, 4556, "house_b", "NONE"),
    (3, 4573, "house_b", "NONE"),
]

# Two farms outside the south wall, where a field belongs: 16 by 28 is deeper than a 21-deep band.
FARMS = [(4452, -7880, "NONE"), (4545, -7880, "NONE")]


def turned(wide, deep, turn):
    return (deep, wide) if turn in ("CLOCKWISE_90", "COUNTERCLOCKWISE_90") else (wide, deep)


def clip(box):
    return (max(INNER[0], box[0]), max(INNER[1], box[1]), min(INNER[2], box[2]), min(INNER[3], box[3]))


def plot_of(column, z0, z1, wide, deep, yard):
    """A band's cell, opened by the yard, widened so it can hold the piece, and kept inside the wall."""
    box = (column - yard, z0 - yard, column + 18 + yard, z1 + yard)
    box = (box[0], box[1], max(box[2], box[0] + wide - 1), max(box[3], box[1] + deep - 1))
    return clip(box)


def body_in(box, wide, deep):
    """Where the pass will put the piece: the middle of its plot."""
    x = box[0] + (box[2] - box[0] + 1 - wide) // 2
    z = box[1] + (box[3] - box[1] + 1 - deep) // 2
    return x, z, x + wide - 1, z + deep - 1


def inside(p, q):
    return p[0] <= q[2] and q[0] <= p[2] and p[1] <= q[3] and q[1] <= p[3]


def main():
    pieces = []
    for band, column, name, turn in PLAN:
        struct, wide, deep, blocks = PIECES[name]
        w, d = turned(wide, deep, turn)
        z0, z1 = BANDS[band]
        box = plot_of(column, z0, z1, w, d, YARD[name])
        body = body_in(box, w, d)
        assert box[2] - box[0] + 1 >= w and box[3] - box[1] + 1 >= d, (name, box)
        pieces.append((name, struct, box, body, turn, blocks))

    for x, z, turn in FARMS:
        struct, wide, deep, blocks = PIECES["farm"]
        w, d = turned(wide, deep, turn)
        box = (x - YARD["farm"], z - YARD["farm"], x + w - 1 + YARD["farm"], z + d - 1 + YARD["farm"])
        pieces.append(("farm", struct, box, body_in(box, w, d), turn, blocks))

    keep = [("hall", HALL), ("well", WELL), ("main street", MAIN)]
    keep += [("cross street %d" % (i + 1), (4446, 4592, a, b)) for i, (a, b) in enumerate(CROSS)]
    for i, a in enumerate(pieces):
        name, struct, box, body, turn, blocks = a
        struct, wide, deep, _ = PIECES[name]
        w, d = turned(wide, deep, turn)
        assert body[2] - body[0] + 1 == w and body[3] - body[1] + 1 == d, (name, body)
        if name == "farm":
            # A field stands south of the town, clear of the wall's outer face at z -7,888.
            assert body[1] > TOWN[3] + 6 and body[3] < -7800, (name, body)
        else:
            assert (body[0] >= INNER[0] and body[2] <= INNER[2]
                    and body[1] >= INNER[1] and body[3] <= INNER[3]), (name, body)
        for label, other in keep:
            assert not inside(body, other), (name, label, body, other)
        for b in pieces[i + 1:]:
            assert not inside(body, b[3]), (name, b[0], body, b[3])

    counts = {}
    for piece in pieces:
        counts[piece[0]] = counts.get(piece[0], 0) + 1
    assert counts.get("house_a") == 10, counts
    assert counts.get("house_b") == 8, counts
    assert counts.get("hut") == 5, counts
    assert counts.get("farm") == 2, counts

    lines = ['            new Plot("%s", %d, %d, %d, %d, Rotation.%s)'
             % (struct, box[0], box[1], box[2], box[3], turn)
             for name, struct, box, body, turn, blocks in pieces]
    OUT.write_text(",\n".join(lines), encoding="utf-8")

    blocks = sum(p[5] for p in pieces)
    print("plots %d  blocks %d  (a %d, b %d, hut %d, farm %d)"
          % (len(pieces), blocks, counts.get("house_a"), counts.get("house_b"),
             counts.get("hut"), counts.get("farm")))
    for name, struct, box, body, turn, blocks in pieces:
        print("%-8s %-16s plot %d,%d..%d,%d  body %d,%d..%d,%d  %5d blocks"
              % (name, turn, box[0], box[1], box[2], box[3], body[0], body[1], body[2], body[3], blocks))
    return 0


if __name__ == "__main__":
    sys.exit(main())
