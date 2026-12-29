"""Moria Phase 5 piece 2: 21 Den of Forgotten Stars (27 December 2026).

Natural cave under the built lower street, from the approved layout draft (shape DEN in
build/tmp/phase5_layout.py: lobes + noise, clamp x 6,527..6,590, z -822..-756):
  * floor y 80 (rough: a block higher here and there, kept flat near the shaft and the P1/P2/P3 mouths);
  * dome from 92 at the rim to 108 at the apex (depth based), 1-thick raw rock walls and roof skin
    (carve_north_cavern.raw_rock), mithril ore in the roof, blue hanging crystal clusters;
  * small pool x 6,553..6,561, z -795..-791: bottom 78, water 79..80 (2 deep, surface flush with walk 81);
  * shaft 5 x 5 at x 6,555..6,559, z -784..-780 from the Den floor (81) to the street floor row (y 119),
    own raw rock walls (x 6,554 / 6,560, z -785 / -779) and a ladder on the south wall (z -780, facing
    north, y 81..120);
  * street edit (moria_street_lower.nbt): 5 x 5 hole in the floor row y 120 (25 cells to air) and     a 1-high chisel kerb ring at y 121 round it (21 cells: 24 ring cells less a 3-wide gap on the north side
    x 6,556..6,558 for the ladder exit).

New template moria_den_of_stars.nbt: pin 6,527, 78, -822, size 64 x 42 x 67, sparse.
Dry run by default; --write backs up moria_street_lower.nbt to run/chunk-trim-backup/20261227-phase5-den/
and writes both templates. --write keeps the P1/P2/P3 mouth openings from the current Den template.
"""
import collections
import pathlib
import shutil
import sys

import numpy as np

ROOT = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
sys.path.insert(0, str(ROOT / "build/tmp"))
import grab_build as gb  # noqa: E402
import make_moria_phase2 as P2  # noqa: E402
import phase5_layout as L  # noqa: E402
from carve_north_cavern import raw_rock  # noqa: E402

AIR, CHISEL, CRACKED = P2.AIR, P2.CHISEL, P2.CRACKED
HANG_BLUE = P2.HANG_BLUE
AIR_NAMES = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
MOUTH_BOXES = [(6548, 6553, -764, -764, 81, 85),   # P1 mouth
               (6531, 6533, -800, -792, 81, 89),   # P2 mouth
               (6571, 6580, -814, -807, 81, 90)]   # P3 mouth
WATER = ("minecraft:water", (("level", "0"),))
MITHRIL = ("tolkienmobs:ore_mithril", ())
LADDER_N = ("tolkienmobs:ladder_dwarven_maple", (("facing", "north"), ("waterlogged", "false")))

OUT_DIR = ROOT / "src/main/resources/data/tolkienmobs/structure/key_structures"
DEN_NBT = OUT_DIR / "moria_den_of_stars.nbt"
STREET_NBT = OUT_DIR / "moria_street_lower.nbt"
BK = ROOT / "run/chunk-trim-backup/20261227-phase5-den"
WRITE = "--write" in sys.argv

DEN_PIN = (6527, 78, -822)
DEN_SIZE = (64, 42, 67)                 # x 6527..6590, y 78..119, z -822..-756
STREET_PIN = (6491, 120, -793)
STREET_SIZE = (115, 26, 22)

FLOOR = 80
POOL = (6553, 6561, -796, -790)         # bounding box of the natural pool (29 December 2026)
POOL_BOTTOM = 78
POOL_SEED = 5501
SHAFT = (6555, 6559, -784, -780)        # x0, x1, z0, z1
SHAFT_TOP = 119                         # top air cell under the street floor block row y 120
LADDER_XZ = (6557, -780)
KERB_GAP = (6556, 6558, -785)           # north side kerb gap (x0, x1, z -785)
FLAT_ZONES = [(6553, 6562, -797, -788),  # pool and round it
              (6551, 6563, -787, -777),  # shaft foot
              (6544, 6556, -774, -766),  # P1 mouth (south-west bay)
              (6533, 6543, -800, -790),  # P2 mouth (west bay)
              (6571, 6582, -812, -802)]  # P3 mouth (north-east bay)

DEN_SPEC = L.DEN


def depth_map(S):
    x0, x1, z0, z1 = DEN_SPEC[-1]
    allc = {(x, z) for x in range(x0, x1 + 1) for z in range(z0, z1 + 1)}
    comp = allc - S
    dist = {c: 0 for c in comp}
    q = collections.deque(sorted(comp))
    while q:
        x, z = q.popleft()
        for n in ((x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)):
            if n in allc and n not in dist:
                dist[n] = dist[(x, z)] + 1
                q.append(n)
    return dist


def h3(x, y, z, seed):
    m = (x * 374761393 + y * 668265263 + z * 2147483647 + seed * 1442695041) & 0x7FFFFFFF
    m = ((m ^ (m >> 13)) * 1274126177) & 0x7FFFFFFF
    return (m ^ (m >> 16)) & 0xFFFF


def in_flat(x, z):
    return any(a <= x <= b and c <= z <= d for a, b, c, d in FLAT_ZONES)


def pool_cells(S):
    """Natural pool outline: noisy ellipse in the old pool place, clipped to the cave shape."""
    x0, x1, z0, z1 = POOL
    X, Z = np.meshgrid(np.arange(x0, x1 + 1), np.arange(z0, z1 + 1))
    cx, cz = (x0 + x1) / 2.0, (z0 + z1) / 2.0
    rx, rz = (x1 - x0) / 2.0, (z1 - z0) / 2.0
    f = 1.0 - np.hypot((X - cx) / rx, (Z - cz) / rz)
    f = f + 0.26 * L._vnoise(X * 0.33, Z * 0.33, POOL_SEED) + 0.14 * L._vnoise(X * 0.7, Z * 0.7, POOL_SEED + 5)
    return {(int(X[i, j]), int(Z[i, j])) for i, j in np.argwhere(f > 0)} & S


def build():
    S = {tuple(c) for c in L.shape_cells(DEN_SPEC)}
    dist = depth_map(S)
    dmax = max(dist[c] for c in S)
    out = {}
    air = set()
    floor_y = {}
    roof_y = {}
    for (x, z) in S:
        base = FLOOR
        if not in_flat(x, z) and L._vnoise(np.array([x * 0.31]), np.array([z * 0.31]), 2199)[0] > 0.55:
            base = FLOOR + 1
        floor_y[(x, z)] = base
        t = max(0.0, (dist[(x, z)] - 1) / float(dmax - 1))
        roof_y[(x, z)] = FLOOR + 12 + int(round(16.0 * min(1.0, t) ** 0.5))
    # floor, pool, air, roof
    PC = pool_cells(S)
    assert all(in_flat(x, z) for (x, z) in PC), "pool outside the flat zone"
    for (x, z) in S:
        f = floor_y[(x, z)]
        r = roof_y[(x, z)]
        inpool = (x, z) in PC
        if inpool:
            out[(x, POOL_BOTTOM, z)] = raw_rock(x, POOL_BOTTOM, z), ()
            out[(x, POOL_BOTTOM + 1, z)] = WATER
            out[(x, POOL_BOTTOM + 2, z)] = WATER
            start = POOL_BOTTOM + 3
        else:
            out[(x, f - 1, z)] = raw_rock(x, f - 1, z), ()
            out[(x, f, z)] = raw_rock(x, f, z), ()
            start = f + 1
        for y in range(start, r):
            out[(x, y, z)] = AIR
            air.add((x, y, z))
        # roof block: raw rock with mithril ore (the stars)
        hv = h3(x, 0, z, 7) % 100
        if hv < 8:
            out[(x, r, z)] = MITHRIL
        elif hv < 10:
            out[(x, r, z)] = CRACKED
        else:
            out[(x, r, z)] = raw_rock(x, r, z), ()
        out[(x, r + 1, z)] = raw_rock(x, r + 1, z), ()          # roof skin above
    # hanging crystal clusters under the roof
    hang = []
    for (x, z) in S:
        r = roof_y[(x, z)]
        if not (11 <= x <= 6580 and -818 <= z <= -760):
            continue
        if dist[(x, z)] < 3 or dist[(x, z)] > dmax - 3:
            continue
        if SHAFT[0] - 1 <= x <= SHAFT[1] + 1 and SHAFT[2] - 1 <= z <= SHAFT[3] + 1:
            continue
        if h3(x, 1, z, 11) % 997 < 14:
            y = r - 1
            if (x, y, z) in air and all(abs(x - hx) + abs(z - hz) > 2 for hx, _, hz in hang):
                out[(x, y, z)] = HANG_BLUE
                hang.append((x, y, z))
    # walls: 1-thick raw rock skin around the air cells
    for (x, y, z) in sorted(air):
        for n in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1)):
            if n in air or n in out:
                continue
            nx, ny, nz = n
            if not (DEN_PIN[0] <= nx < DEN_PIN[0] + DEN_SIZE[0] and DEN_PIN[2] <= nz < DEN_PIN[2] + DEN_SIZE[2]):
                continue
            out[n] = raw_rock(*n), ()
    # shaft: 5 x 5 air column up through the roof to y 119, raw rock ring walls, ladder on the south wall
    for y in range(FLOOR + 1, SHAFT_TOP + 1):
        for x in range(SHAFT[0], SHAFT[1] + 1):
            for z in range(SHAFT[2], SHAFT[3] + 1):
                if FLOOR + 1 <= y <= SHAFT_TOP:
                    out[(x, y, z)] = AIR
                    air.add((x, y, z))
        for x in range(SHAFT[0] - 1, SHAFT[1] + 2):
            for z in range(SHAFT[2] - 1, SHAFT[3] + 2):
                if SHAFT[0] <= x <= SHAFT[1] and SHAFT[2] <= z <= SHAFT[3]:
                    continue
                if z == SHAFT[2] - 1 and y <= FLOOR + 4:      # north doorway at the shaft foot, 5 wide x 4 high
                    continue
                out[(x, y, z)] = raw_rock(x, y, z), ()
    for y in range(FLOOR + 1, SHAFT_TOP + 1):               # ladder y 81..119; the top rung at y 120 is the street edit
        out[(LADDER_XZ[0], y, LADDER_XZ[1])] = LADDER_N
    return out, S, dist, dmax, floor_y, roof_y, hang


def street_edits():
    out = {}
    for x in range(SHAFT[0], SHAFT[1] + 1):
        for z in range(SHAFT[2], SHAFT[3] + 1):
            out[(x, 120, z)] = AIR
    out[(LADDER_XZ[0], 120, LADDER_XZ[1])] = LADDER_N          # top rung in the street floor hole
    for x in range(SHAFT[0] - 1, SHAFT[1] + 2):
        for z in range(SHAFT[2] - 1, SHAFT[3] + 2):
            if SHAFT[0] <= x <= SHAFT[1] and SHAFT[2] <= z <= SHAFT[3]:
                continue
            if KERB_GAP[0] <= x <= KERB_GAP[1] and z == KERB_GAP[2]:
                continue
            out[(x, 121, z)] = CHISEL
    return out


def main():
    out, S, dist, dmax, floor_y, roof_y, hang = build()
    PC = pool_cells(S)
    x0, y0, z0 = DEN_PIN
    x1, y1, z1 = x0 + DEN_SIZE[0] - 1, y0 + DEN_SIZE[1] - 1, z0 + DEN_SIZE[2] - 1
    assert (x0, x1, y0, y1, z0, z1) == (6527, 6590, 78, 119, -822, -756)
    bad = [k for k in out if not (x0 <= k[0] <= x1 and y0 <= k[1] <= y1 and z0 <= k[2] <= z1)]
    assert not bad, bad[:5]
    print("den shape: %d floor cells, x %d..%d (max %d), z %d..%d (max %d), max depth %d" % (
        len(S), min(c[0] for c in S), max(c[0] for c in S), max(c[0] for c in S) - min(c[0] for c in S) + 1,
        min(c[1] for c in S), max(c[1] for c in S), max(c[1] for c in S) - min(c[1] for c in S) + 1, dmax))
    # checks
    rs = [roof_y[c] for c in S]
    assert min(rs) == 92 and max(rs) == 108, (min(rs), max(rs))
    fs = sorted(set(floor_y.values()))
    assert fs == [80, 81], fs
    # air above every floor cell; roof block above; headroom >= 10
    for (x, z) in S:
        r = roof_y[(x, z)]
        inpool = (x, z) in PC
        f = floor_y[(x, z)]
        if inpool:
            assert out[(x, POOL_BOTTOM, z)][0] == raw_rock(x, POOL_BOTTOM, z)
            assert out[(x, 79, z)] == WATER and out[(x, 80, z)] == WATER
            assert out[(x, 81, z)] == AIR and out[(x, r, z)] not in (AIR, WATER)
        else:
            assert out[(x, f, z)][0] != "minecraft:air"
            ring = (6554 <= x <= 6560 and -785 <= z <= -779 and not (6555 <= x <= 6559 and -784 <= z <= -780)
                    and not (z == -785 and f + 1 <= 84)) or (x, z) == LADDER_XZ
            if not ring:
                assert out[(x, f + 1, z)] == AIR
            else:
                assert out[(x, f + 1, z)][0] != "minecraft:air" and out[(x, f + 1, z)] != WATER
            assert r - f >= 10, ("headroom", x, z, f, r)
        if SHAFT[0] <= x <= SHAFT[1] and SHAFT[2] <= z <= SHAFT[3]:
            assert all(out[(x, y, z)] in (AIR, LADDER_N) for y in range(81, 120)), ("shaft column", x, z)
        else:
            assert out[(x, r + 1, z)][0] != "minecraft:air" and out[(x, r, z)] not in (AIR, WATER)
    # pool cells inside the shape
    assert 35 <= len(PC) <= 75, len(PC)
    assert sum(1 for v in out.values() if v == WATER) == len(PC) * 2, len(PC)
    # mithril ore in the roof and hanging clusters
    ore_n = sum(1 for (x, y, z), v in out.items() if v == MITHRIL and y == roof_y.get((x, z)))
    assert 100 <= ore_n <= 250, ore_n
    assert 15 <= len(hang) <= 45, len(hang)
    # shaft air column, ring walls, ladder
    for y in range(81, 120):
        for x in range(6555, 6560):
            for z in range(-784, -779):
                assert out[(x, y, z)] in (AIR, LADDER_N), ("shaft blocked", x, y, z)
    for x in range(6554, 6561):
        for z in range(-785, -778):
            if 6555 <= x <= 6559 and -784 <= z <= -780:
                continue
            for y in range(81, 120):
                if z == -785 and y <= 84:
                    if (x, z) in S:
                        assert out[(x, y, z)] == AIR, ("shaft doorway", x, y, z)
                    continue
                assert out[(x, y, z)][0] != "minecraft:air", ("shaft wall gap", x, y, z)
    assert all(out[(x, y, -785)] in (AIR, LADDER_N) for x in range(6555, 6560) for y in range(81, 85) if (x, -785) in S)
    assert all(out[(x, 85, -785)][0] != "minecraft:air" for x in range(6555, 6560))
    assert all(out[(6557, y, -779)][0] != "minecraft:air" for y in range(81, 120)), "ladder wall missing"
    lads = sorted(k for k, v in out.items() if v == LADDER_N)
    assert len(lads) == 39 and all(k[0] == 6557 and k[2] == -780 for k in lads) and min(k[1] for k in lads) == 81 and max(k[1] for k in lads) == 119, len(lads)
    assert street_edits()[(6557, 120, -780)] == LADDER_N
    print("dome: roof block y %d at the rim to y %d at the apex; floor 80/81 (%d cells a block higher); 2-thick roof; mithril ore %d cells in the roof; %d blue hanging clusters" % (
        min(rs), max(rs), sum(1 for c in S if floor_y[c] == 81), ore_n, len(hang)))
    print("pool: natural outline in x %d..%d, z %d..%d (%d cells), bottom 78, water 79..80 (%d water cells); shaft 5x5 x 6555..6559, z -784..-780, y 81..119; %d ladders y 81..119 + top rung at y 120 in the street floor hole" % (
        POOL[0], POOL[1], POOL[2], POOL[3], len(PC), sum(1 for v in out.values() if v == WATER), len(lads)))

    # ---- street template edits
    se = street_edits()
    old_root = gb.read_nbt(STREET_NBT.read_bytes())
    old_t, old_sz = gb.blocks_from_template(old_root)
    assert tuple(old_sz) == STREET_SIZE, old_sz
    old_w = {(STREET_PIN[0] + k[0], STREET_PIN[1] + k[1], STREET_PIN[2] + k[2]): v for k, v in old_t.items()}
    for k in se:
        assert k in old_w, ("street edit outside listed cells", k)
    delta = {k: se[k] for k in se if old_w[k] != se[k]}
    hole = [k for k in se if k[1] == 120]
    kerb = [k for k in se if k[1] == 121]
    assert len(hole) == 25 and len(kerb) == 21, (len(hole), len(kerb))
    assert len(delta) == sum(1 for k in se if old_w[k] != se[k]), len(delta)
    kerb_changed = sum(1 for k in kerb if old_w[k] != se[k])
    print("kerb ring: %d cells set, %d of them already chiseled in the street template, %d change" % (
        len(kerb), len(kerb) - kerb_changed, kerb_changed))
    assert sum(1 for k in hole if se[k] == AIR) == 24 and se[(6557, 120, -780)] == LADDER_N
    print("street edits: %d cells set (%d hole at y 120 = 24 air + 1 ladder top, %d chisel kerb at y 121), %d change the old state" % (
        len(se), len(hole), len(kerb), len(delta)))
    for k in sorted(delta)[:3]:
        print("   ", k, old_w[k], "->", delta[k])
    new_street = dict(old_w)
    new_street.update(se)

    # ---- no clash with other built templates
    clashes = []
    for n, (w, bb, _) in L.BUILT.items():
        if n in ("moria_street_lower", "moria_den_of_stars"):
            continue
        sh = [p for p in out if p in w]
        if sh:
            clashes.append((n, len(sh), sorted(sh)[:5]))
    assert not clashes, clashes
    # the stair hall (waiting stairs template) is west of the den
    ws_t, ws_sz = gb.blocks_from_template(gb.read_nbt((OUT_DIR / "moria_waiting_stairs.nbt").read_bytes()))
    ws = {(6509 + k[0], 84 + k[1], -771 + k[2]): v for k, v in ws_t.items()}
    assert not (set(out) & set(ws)), "den overlaps the waiting stairs"
    print("clear of every built template and the waiting stairs")

    # keep the P1/P2/P3 mouth openings opened by the tunnel builds; without this a rewrite closes them
    mouth_restored = 0
    if DEN_NBT.exists():
        ot, osz = gb.blocks_from_template(gb.read_nbt(DEN_NBT.read_bytes()))
        assert tuple(osz) == DEN_SIZE, osz
        old_den = {(DEN_PIN[0] + k[0], DEN_PIN[1] + k[1], DEN_PIN[2] + k[2]): v for k, v in ot.items()}
        for (mx0, mx1, mz0, mz1, my0, my1) in MOUTH_BOXES:
            for x in range(mx0, mx1 + 1):
                for z in range(mz0, mz1 + 1):
                    for y in range(my0, my1 + 1):
                        p = (x, y, z)
                        ov = old_den.get(p)
                        if ov and ov[0] in AIR_NAMES and p in out and out[p][0] not in AIR_NAMES:
                            out[p] = ov
                            mouth_restored += 1
        print("mouth openings kept from the current Den template: %d cells (P1/P2/P3)" % mouth_restored)

    cnt = collections.Counter(v[0].split(":")[-1] for v in out.values())
    print("den template cells:", len(out), "pin", DEN_PIN, "size", DEN_SIZE)
    print("  by block:", dict(cnt.most_common()))

    if not WRITE:
        print("dry run: templates not written")
        return
    BK.mkdir(parents=True, exist_ok=True)
    if not (BK / "moria_street_lower.before.nbt").exists():
        shutil.copy2(STREET_NBT, BK / "moria_street_lower.before.nbt")
    local = {(k[0] - DEN_PIN[0], k[1] - DEN_PIN[1], k[2] - DEN_PIN[2]): v for k, v in out.items()}
    n = P2.write_sparse(local, DEN_SIZE, DEN_NBT)
    back, bsz = gb.blocks_from_template(gb.read_nbt(DEN_NBT.read_bytes()))
    assert tuple(bsz) == DEN_SIZE and len(back) == n and all(back[k] == v for k, v in local.items())
    print("wrote %s: %d cells, %d bytes" % (DEN_NBT.name, n, DEN_NBT.stat().st_size))
    slocal = {(k[0] - STREET_PIN[0], k[1] - STREET_PIN[1], k[2] - STREET_PIN[2]): v for k, v in new_street.items()}
    n = P2.write_sparse(slocal, STREET_SIZE, STREET_NBT)
    back, bsz = gb.blocks_from_template(gb.read_nbt(STREET_NBT.read_bytes()))
    assert tuple(bsz) == STREET_SIZE and len(back) == n and all(back[k] == v for k, v in slocal.items())
    for k, v in se.items():
        assert back[(k[0] - STREET_PIN[0], k[1] - STREET_PIN[1], k[2] - STREET_PIN[2])] == v
    print("wrote %s: %d cells, %d bytes (street backup: %s)" % (
        STREET_NBT.name, n, STREET_NBT.stat().st_size, BK / "moria_street_lower.before.nbt"))


if __name__ == "__main__":
    main()
