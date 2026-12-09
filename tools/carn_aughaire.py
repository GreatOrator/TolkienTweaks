"""Lays out Aughaire, the village in the south-west, and writes the plot lines `Sites.PLOTS` takes.

Aughaire is the flattest of the nine places: the drawn ground is 85 across 65 blocks of the pin and 84 only at the
south-west corner, so the village does not need a pad and every piece stands on the same course. It is a village of
seven pieces, so it is a plot list and not a pin: the chief's hall, four houses, the watchtower at the entry and the
farm behind them, all on one green.

    python -P tools/carn_aughaire.py
"""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
OUT = ROOT / "build/tmp/aughaire_java.txt"

# name: (structure, wide, deep, blocks)
PIECES = {
    "hall": ("tolkienmobs:carndum/carn_town_house_b", 15, 20, 965),
    "house": ("tolkienmobs:carndum/carn_dum_house", 19, 21, 1860),
    "tower": ("tolkienmobs:carndum/carn_village_tower", 12, 13, 728),
    "farm": ("tolkienmobs:carndum/carn_village_farm", 16, 28, 904),
}

# A green runs east to west between two rows, 85 all over. Each entry is the piece's own rectangle: west, north,
# then its name. The hall heads the north row, the watchtower guards the east entry, the farm stands back to the west.
LAYOUT = [
    ("farm", 3600, -6936),
    ("hall", 3628, -6930),
    ("house", 3648, -6931),
    ("house", 3672, -6931),
    ("house", 3640, -6890),
    ("house", 3664, -6890),
    ("tower", 3692, -6886),
]

GREEN = (3620, -6910, 3720, -6892)      # the open ground between the rows
YARD = 2


def main():
    pieces = []
    for name, x, z in LAYOUT:
        struct, wide, deep, blocks = PIECES[name]
        body = (x, z, x + wide - 1, z + deep - 1)
        box = (x - YARD, z - YARD, body[2] + YARD, body[3] + YARD)
        pieces.append((name, struct, box, body, blocks))

    for i, a in enumerate(pieces):
        for b in pieces[i + 1:]:
            overlap = (a[3][0] <= b[3][2] and b[3][0] <= a[3][2]
                       and a[3][1] <= b[3][3] and b[3][1] <= a[3][3])
            assert not overlap, (a[0], b[0], a[3], b[3])
        # Nothing stands in the green.
        assert not (a[3][0] <= GREEN[2] and GREEN[0] <= a[3][2]
                    and a[3][1] <= GREEN[3] and GREEN[1] <= a[3][3]), (a[0], a[3])

    lines = ['            new Plot("%s", %d, %d, %d, %d, Rotation.NONE)'
             % (struct, box[0], box[1], box[2], box[3]) for name, struct, box, body, blocks in pieces]
    OUT.write_text(",\n".join(lines), encoding="utf-8")

    total = sum(p[4] for p in pieces)
    print("plots %d  blocks %d" % (len(pieces), total))
    for name, struct, box, body, blocks in pieces:
        print("%-6s plot %d,%d..%d,%d  body %d,%d..%d,%d  %5d blocks"
              % (name, box[0], box[1], box[2], box[3], body[0], body[1], body[2], body[3], blocks))
    xs = [p[3][0] for p in pieces] + [p[3][2] for p in pieces]
    zs = [p[3][1] for p in pieces] + [p[3][3] for p in pieces]
    print("the village spans x %d..%d by z %d..%d" % (min(xs), max(xs), min(zs), max(zs)))


if __name__ == "__main__":
    sys.exit(main())
