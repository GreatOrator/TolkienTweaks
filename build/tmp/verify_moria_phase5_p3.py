"""Verify the Phase 5 P3 tunnel (Den of Forgotten Stars north-east side -> Caves of Thrym, 28 December
2026) against the templates and the Chapter 2 save. Read only.

Templates vs save on every listed cell of P3 and the Den; the templates equal the generator plan
(build/tmp/make_moria_phase5_p3.py); the P3 structure in the save (floor block or bottom slab, base, air,
roof block + skin, raw rock walls, slabs, mithril ore, hanging crystals); the climb profile 81.0 -> 123.0 (12
level runs, 10 rises of 4 + 1 rise of 2 in 84 half-steps of 0.5, no neighbour step over 0.5); the 96-column
Caves of Thrym draft overlap at floor row 122 and the closed east cap; the Armouries box overhead clearance;
the 107-cell Den mouth; an air flood from the Den through the mouth and the tunnel to the Thrym junction; no
cell changed outside the templates since the apply backup; check_region.
"""
import collections
import math
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
sys.path.insert(0, str(ROOT / "build/tmp"))
import grab_build as gb  # noqa: E402
import chunk_trim as ct  # noqa: E402
import world_edit as we  # noqa: E402
import make_moria_phase5_p3 as G  # noqa: E402
import make_moria_phase5_thrym as TG  # noqa: E402
import phase5_layout as L  # noqa: E402

OUT_DIR = ROOT / "src/main/resources/data/tolkienmobs/structure/key_structures"
SAVE = ROOT / "run/saves/Chapter 2"
DIM_DIR = "dimensions/tolkienmobs/arda"
BK = ROOT / "run/chunk-trim-backup/20261228-phase5-p3"
BK_THRYM = ROOT / "run/chunk-trim-backup/20261228-phase5-thrym"
AIR_NAMES = ("air", "cave_air", "void_air")
AMM = ("tolkienmobs:ore_ammolite", "tolkienmobs:block_ammolite")
MITHRIL = ("tolkienmobs:ore_mithril", ())
DEFAULTS = {"slab_cobbled_dwarven_stone": {"type": "bottom", "waterlogged": "false"},
            "slab_dwarven_stone": {"type": "bottom", "waterlogged": "false"},
            "slab_mossy_cobbled_dwarven_stone": {"type": "bottom", "waterlogged": "false"},
            "slab_cracked_dwarven_stone_bricks": {"type": "bottom", "waterlogged": "false"},
            "hanging_crystal_cluster": {"color": "blue", "lit": "true", "waterlogged": "false"}}


def nrm(st):
    n, pr = st
    d = dict(pr)
    for k, v in DEFAULTS.get(n.split(":")[-1], {}).items():
        d.setdefault(k, v)
    return (n, tuple(sorted(d.items())))


def load(path, pin):
    t, sz = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
    return {(pin[0] + k[0], pin[1] + k[1], pin[2] + k[2]): v for k, v in t.items()}, tuple(sz)


P3_PIN, P3_SIZE = (6569, 79, -1014), (70, 56, 208)
DEN_PIN, DEN_SIZE = (6527, 78, -822), (64, 42, 67)
p3_new, sz = load(OUT_DIR / "moria_p3_passage.nbt", P3_PIN)
assert sz == P3_SIZE and len(p3_new) == 30749, (sz, len(p3_new))
# the later Caves of Thrym build (28 December 2026) opened 463 P3 cells at the junction (the x 6,638 cap and
# the P3 roof/skin under the Thrym dome); that junction is verified by verify_moria_phase5_thrym.py, so this
# script checks the P3 tunnel on its pre-Thrym template (backup in the Thrym backup folder)
p3_pre, sz = load(BK_THRYM / "moria_p3_passage.before.nbt", P3_PIN)
assert sz == P3_SIZE and len(p3_pre) == 30749, (sz, len(p3_pre))
# the later mithril ore change (28 December 2026) replaced every ammolite ore/block in the Phase 5 templates;
# map the old ammolite states in the pre-Thrym backup to mithril ore before comparing
amm_pre = sum(1 for v in p3_pre.values() if v[0] in AMM)
assert amm_pre == 212, amm_pre
p3_pre = {p: (MITHRIL if v[0] in AMM else v) for p, v in p3_pre.items()}
assert set(p3_pre) == set(p3_new), "P3 template cell set changed"
p3_delta = {p: p3_new[p] for p in p3_new if p3_pre.get(p) != p3_new[p]}
assert len(p3_delta) == 463 and all(v[0] == "minecraft:air" for v in p3_delta.values()), len(p3_delta)
assert all(p3_pre[p][0] not in ("minecraft:air", "minecraft:cave_air", "minecraft:void_air") for p in p3_delta)
assert {**p3_pre, **p3_delta} == p3_new
den_new, sz = load(OUT_DIR / "moria_den_of_stars.nbt", DEN_PIN)
assert sz == DEN_SIZE and len(den_new) == 49091, (sz, len(den_new))
den_pre, sz = load(BK / "moria_den_of_stars.before.nbt", DEN_PIN)
assert sz == DEN_SIZE and len(den_pre) == 49096, (sz, len(den_pre))
amm_den = sum(1 for v in den_pre.values() if v[0] in AMM)
assert amm_den == 137, amm_den
den_pre = {p: (MITHRIL if v[0] in AMM else v) for p, v in den_pre.items()}
# the 29 December 2026 natural-pool rework changed Den cells in the pool box; exclude that box from the
# mouth checks (the Den template itself is verified by verify_moria_phase5_den.py)
POOL_BOX = lambda p: 6553 <= p[0] <= 6561 and -796 <= p[2] <= -790 and 77 <= p[1] <= 81
P3_MOUTH = lambda p: 6571 <= p[0] <= 6580 and -814 <= p[2] <= -807 and 81 <= p[1] <= 90
all_den_diff = {p: den_new[p] for p in den_new if den_pre.get(p) != den_new[p]}
den_delta = {p: v for p, v in all_den_diff.items() if P3_MOUTH(p)}
assert len(den_delta) == 107 and all(v[0] == "minecraft:air" for v in den_delta.values())
assert all(p in den_pre and den_pre[p][0] not in ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
           for p in den_delta)
print("templates: p3 %d cells (%d opened to air later for the Thrym junction), den %d cells (%d opened for the P3 mouth)" % (
    len(p3_new), len(p3_delta), len(den_new), len(den_delta)))
for name in ("moria_p3_passage.nbt", "moria_den_of_stars.nbt"):
    p = ROOT / "build/resources/main/data/tolkienmobs/structure/key_structures" / name
    if p.exists():
        assert p.read_bytes() == (OUT_DIR / name).read_bytes(), ("build/resources copy differs", name)
print("build/resources copies equal src: OK (where present)")

# ---- templates equal the generator plan on the pre-P3 Den
p3_calc, de_calc, out_calc, air_calc, col, S, hang = G.build(den_pre)
assert p3_calc == p3_pre, "pre-Thrym p3 template differs from the generator plan"
assert de_calc == den_delta, "Den mouth delta differs from the generator plan"
assert {p: v for p, v in den_new.items() if not POOL_BOX(p)} == \
       {p: v for p, v in {**den_pre, **den_delta}.items() if not POOL_BOX(p)}, \
       "Den template differs from pre-P3 Den + mouth edits outside the new natural pool"
t_out, t_de, t_info = TG.build(p3_pre)
assert t_de == p3_delta, "P3 junction delta differs from the Thrym generator plan"
assert not (set(t_out) & set(p3_new)), "Thrym template overlaps P3 cells"
print("templates equal the generator plan: P3 %d cells, Den mouth %d cells, Thrym junction %d cells; plan columns %d" % (
    len(p3_calc), len(de_calc), len(p3_delta), len(S)))


# ---- save reader (compact: one 4096-entry state list per decoded section)
def section_states(root, sy):
    sec = [s for s in root["sections"] if int(s.get("Y", 0)) == sy]
    if not sec:
        return [("minecraft:air", ())] * 4096
    stt = sec[0]["block_states"]
    pal = [gb.state_of(e) for e in stt["palette"]]
    data = stt.get("data")
    if not data:
        return [pal[0]] * 4096
    bit = max(4, (len(pal) - 1).bit_length())
    per = 64 // bit
    mask = (1 << bit) - 1
    packed = [v & 0xFFFFFFFFFFFFFFFF for v in data]
    return [pal[(packed[i // per] >> ((i % per) * bit)) & mask]
            if ((packed[i // per] >> ((i % per) * bit)) & mask) < len(pal) else pal[0]
            for i in range(4096)]


class SaveReader:
    def __init__(self, chunks):
        regs = we.load_chunks(SAVE, DIM_DIR, sorted(chunks))
        self.roots = {k: v[1] for path, (loc, stamps, blobs, ck) in regs.items() for k, v in ck.items()}
        self.cache = {}

    def get(self, p):
        ckey = (p[0] >> 4, p[2] >> 4)
        sy = p[1] >> 4
        cur = self.cache.get((ckey, sy))
        if cur is None:
            cur = self.cache[(ckey, sy)] = section_states(self.roots[ckey], sy)
        li = (p[0] & 15) + ((p[2] & 15) << 4) + ((p[1] & 15) << 8)
        return cur[li]


thrym_new, tsz = load(OUT_DIR / "moria_thrym_caves.nbt", (6611, 120, -1035))
assert tsz == (79, 22, 78) and len(thrym_new) == 41335, (tsz, len(thrym_new))
chunks = {(p[0] >> 4, p[2] >> 4) for p in p3_new}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in den_new}
chunks |= {(x >> 4, z >> 4) for x in range(6555, 6646) for z in range(-1018, -794)}
save = SaveReader(chunks)
print("save chunks loaded: %d" % len(chunks))


def nm(p):
    return save.get(p)[0].split(":")[-1]


def air(p):
    return nm(p) in AIR_NAMES


def same(st, want):
    return nrm(st) == nrm(want)


# ---- template vs save on every listed cell
bad_p3 = [(p, save.get(p), v) for p, v in p3_new.items() if not same(save.get(p), v)]
bad_den = [(p, save.get(p), v) for p, v in den_new.items() if not same(save.get(p), v)]
print("template vs save: p3 %d cells, %d differ; den %d cells, %d differ" % (
    len(p3_new), len(bad_p3), len(den_new), len(bad_den)))
if bad_p3:
    print("  p3 diff:", bad_p3[:5])
if bad_den:
    print("  den diff:", bad_den[:5])
assert not bad_p3 and not bad_den

# ---- P3 structure in the save, per plan column
slab_n = 0
for (x, z), (s, H, Fcell, R, half, kind) in col.items():
    fv = save.get((x, Fcell, z))
    assert not (fv[0].split(":")[-1] in AIR_NAMES), ("floor missing", x, z, Fcell, fv)
    if half:
        assert fv[0].split(":")[-1].startswith("slab_") and dict(fv[1]).get("type") == "bottom", ("slab", x, z, fv)
        slab_n += 1
    else:
        assert not fv[0].split(":")[-1].startswith("slab_"), ("full floor is a slab", x, z, fv)
    assert not air((x, Fcell - 1, z)), ("floor base missing", x, z, Fcell - 1)
    for y in range(Fcell + 1, R):
        v = nm((x, y, z))
        assert v in AIR_NAMES or v == "hanging_crystal_cluster", ("air gap", x, y, z, v)
    for y in (R, R + 1):                                   # roof block and skin (Den cells at the mouth stay Den)
        if (x, y, z) in p3_delta:                          # opened to air by the Thrym junction
            assert air((x, y, z)), ("opened roof cell not air", x, y, z)
        elif (x, y, z) in den_pre:
            assert same(save.get((x, y, z)), den_new[(x, y, z)]), ("mouth roof not Den state", x, y, z)
        else:
            assert not air((x, y, z)), ("roof missing", x, y, z)
# walls in the save: every air cell of the P3 columns has no open side into natural rock
all_air = {p for p, v in p3_new.items() if v[0] in ("minecraft:air",)} | \
          {p for p, v in den_new.items() if v[0] in ("minecraft:air",)} | \
          {p for p, v in thrym_new.items() if v[0] in ("minecraft:air",)}
wall_bad = 0
for (x, z), (s, H, Fcell, R, half, kind) in col.items():
    for y in range(Fcell + 1, R):
        if nm((x, y, z)) not in AIR_NAMES:
            continue
        for n in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1)):
            if n in all_air:
                continue
            if air(n):
                wall_bad += 1
assert wall_bad == 0, wall_bad
blocks = collections.Counter(v[0].split(":")[-1] for v in p3_pre.values())
blocks_new = collections.Counter(v[0].split(":")[-1] for v in p3_new.values())
assert blocks["hanging_crystal_cluster"] == 12 and blocks["air"] == 18568 and len(p3_pre) == 30749
assert blocks_new["air"] == 18568 + len(p3_delta) and len(p3_new) == 30749
assert blocks_new["hanging_crystal_cluster"] == 12
assert blocks["ore_mithril"] == 212 and blocks_new["ore_mithril"] == 204, (blocks["ore_mithril"], blocks_new["ore_mithril"])
assert blocks_new["ore_ammolite"] == 0 and blocks_new["block_ammolite"] == 0
assert slab_n == 412, slab_n
print("P3 in save: %d plan columns flat at their station; %d full floor columns, %d bottom-slab half-step columns;"
      " base, air, roof block + skin and rock walls closed everywhere (0 open sides)" % (len(S), len(S) - slab_n, slab_n))
print("  template blocks:", dict(blocks.most_common()))

# ---- climb profile: 81.0 -> 123.0, 12 level runs, 10 rises of 4 + 1 rise of 2 = 84 half-steps; max step 0.5
samples = [i * 0.05 for i in range(int(G.L_TOTAL / 0.05) + 1)]
hs = [G.height_at(s)[0] for s in samples]
drops = [round(hs[i + 1] - hs[i], 6) for i in range(len(hs) - 1)]
assert all(d in (0.0, 0.5) for d in drops), sorted(set(drops))
assert hs[0] == 81.0 and hs[-1] == 123.0 and round(sum(drops), 6) == 42.0
half_steps = sum(1 for d in drops if d == 0.5)
assert half_steps == 84, half_steps
assert G.RISE_UNITS.count(8) == 10 and G.RISE_UNITS.count(4) == 1
max_neigh = 0.0
for (x, z), (s, H, Fcell, R, half, kind) in col.items():
    for n in ((x + 1, z), (x, z + 1)):
        if n in col:
            max_neigh = max(max_neigh, abs(H - col[n][1]))
assert max_neigh <= 0.5, max_neigh
print("climb profile: top 81.0 (Den floor row 80) -> top 123.0 (Caves of Thrym floor row 122), 42.0 rise in %d"
      " half-steps of 0.5 (12 level runs, 10 rises of 4.0 + 1 of 2.0); largest step between neighbouring plan"
      " columns: %.1f" % (half_steps, max_neigh))

# ---- Caves of Thrym side: 96 shared plan columns at floor row 122, closed raw rock cap at the east end
thrym = set()
for spec in L.THRYM:
    thrym |= set(L.shape_cells(spec))
th_cols = sorted(set(S) & thrym)
assert len(th_cols) == 96
for (x, z) in th_cols:
    assert col[(x, z)][2] == 122 and not col[(x, z)][4], ("Thrym overlap floor", x, z, col[(x, z)])
    assert not air((x, 122, z)) and not air((x, 121, z)), ("Thrym overlap floor missing", x, z)
    assert air((x, 123, z)), ("Thrym overlap air", x, z)
max_x = max(c[0] for c in S)
cap = sorted(p for p in p3_delta if p[0] == max_x + 1)
cap_cols = sorted({(p[0], p[2]) for p in cap})
assert len(cap) == 27 and cap_cols == [(6638, -1007), (6638, -1006), (6638, -1005)], (len(cap), cap_cols)
for (x, z) in cap_cols:
    assert not air((x, 122, z)) and not air((x, 121, z)), ("cap floor", x, z)
for p in cap:
    assert air(p), ("cap cell still solid", p, nm(p))
for p in p3_delta:
    assert air(p), ("opened P3 cell not air", p, nm(p))
for (x, z) in th_cols:
    assert not air((x, 122, z)) and not air((x, 121, z)), ("Thrym overlap floor", x, z)
    assert air((x, 123, z)), ("Thrym overlap air", x, z)
print("Thrym side: 96 P3 draft columns shared with the Caves of Thrym (cave 1: 81, cave 2 west edge: 53), x 6,625.."
      "6,637, z -1,013..-997, all at floor row 122 (walk 123.0 = cave floor 122); junction OPEN: the %d P3 cells"
      " opened by the Caves of Thrym build are air in the save (%d at the cap x %d, columns z -1,007..-1,005; the"
      " rest P3 roof and roof skin under the Thrym dome)" % (len(p3_delta), len(cap), max_x + 1))

# ---- Armouries overhead clearance
arm_cells = [p for p in p3_new if 6589 <= p[0] <= 6596 and -903 <= p[2] <= -868]
arm_top = max(p[1] for p in arm_cells)
arm_w, arm_bb, _ = L.BUILT["moria_armouries"]
arm_bot = min(p[1] for p in arm_w)
assert arm_top < arm_bot
print("Armouries overhead: P3 floor rows %s under the Armouries box (x 6,589..6,596, z -903..-868); highest P3"
      " cell y %d, lowest Armouries built cell y %d: %d clear" % (
          sorted({col[c][2] for c in S if 6589 <= c[0] <= 6596 and -903 <= c[1] <= -868}), arm_top, arm_bot,
          arm_bot - 1 - arm_top))

# ---- Den mouth in the save
for p in den_delta:
    assert air(p), ("mouth cell not air", p, nm(p))
for (x, z) in sorted({(p[0], p[2]) for p in den_delta}):
    assert not air((x, 80, z)), ("Den mouth floor row 80 open", x, z)
mouth_mid = sorted(den_delta)[len(den_delta) // 2]
assert air(mouth_mid)
print("Den mouth: 107 Den wall rock cells open to air (12 columns x 6,571..6,580, z -814..-807, y 81..90); Den"
      " floor row 80 solid under every mouth column")

# ---- air flood from the Den through the mouth, the tunnel, to the Thrym junction
BX0, BX1, BZ0, BZ1, BY0, BY1 = 6555, 6645, -1018, -795, 78, 136
start = (6575, 85, -800)
assert air(start)
seen = {start}
stack = [start]
while stack:
    x, y, z = stack.pop()
    for q in ((x + 1, y, z), (x - 1, y, z), (x, y + 1, z), (x, y - 1, z), (x, y, z + 1), (x, y, z - 1)):
        if q in seen:
            continue
        if not (BX0 <= q[0] <= BX1 and BZ0 <= q[2] <= BZ1 and BY0 <= q[1] <= BY1):
            continue
        if nm(q) in AIR_NAMES:
            seen.add(q)
            stack.append(q)
targets = [mouth_mid]
for sg in G.SEGS:
    ax, az, vx, vz, vv, s0, d = sg
    k = 0.0
    while k <= d:
        ss = s0 + k
        if 3.0 <= ss <= G.L_TOTAL - 3.0:
            t = k / d
            x, z = round(ax + t * vx), round(az + t * vz)
            if (x, z) in col:
                targets.append((x, col[(x, z)][2] + 1, z))
        k += 1.0
tpl_air = {p for p, v in p3_new.items() if v[0] == "minecraft:air"} | \
          {p for p, v in den_new.items() if v[0] == "minecraft:air"} | \
          {p for p, v in thrym_new.items() if v[0] == "minecraft:air"}
targets += [(6632, 123, -1008), (6630, 123, -1000)]
for t in targets:
    assert t in seen, ("air flood missed", t, nm(t))
assert seen <= tpl_air, ("flood left the templates", sorted(seen - tpl_air)[:5])
for t in [(6560, 85, -900), (6592, 120, -885), (6575, 79, -800), (6632, 122, -1008)]:
    assert t not in seen and nm(t) not in AIR_NAMES, ("flood escaped", t, nm(t))
print("air flood from the Den (6,575, 85, -800): %d air cells, through the mouth, along the tunnel (%d route"
      " points) to the Thrym junction and into the Caves of Thrym (6,632, 123, -1,008); no leak outside the"
      " templates" % (len(seen), len(targets)))

# ---- no cell changed outside the templates since the apply backup (touched chunks and sections)
# the 29 December 2026 natural-pool rework also changed Thrym cells at the junction in the same chunks: include
# both the new Thrym template and the old backup template cells that the rework no longer overwrites
BK_REWORK = ROOT / "run/chunk-trim-backup/20261229-phase5-caves-rework"
thrym_old, tsz_old = load(BK_REWORK / "moria_thrym_caves.before.nbt", (6611, 120, -1035))
assert tsz_old == (79, 22, 78) and len(thrym_old) == 41323, (tsz_old, len(thrym_old))
allowed_diff = set(p3_new) | set(den_delta) | \
    {p for tpl in (thrym_new, thrym_old) for p in tpl if (p[0] >> 9) == 12 and (p[2] >> 9) == -2}
bpath = BK / DIM_DIR / "region/r.12.-2.mca"
assert bpath.exists(), bpath
bchunks = {(12 * 32 + lx, -2 * 32 + lz): root for lx, lz, root in gb.read_region(bpath)}
touch_chunks = sorted({(p[0] >> 4, p[2] >> 4) for p in allowed_diff})
sections = sorted({p[1] >> 4 for p in allowed_diff})
regs = we.load_chunks(SAVE, DIM_DIR, touch_chunks)
diff_in = diff_out = diff_mith = same_n = 0
for path, (loc, stamps, blobs, ck) in regs.items():
    for (cx, cz), (index, root) in ck.items():
        bx, bz = cx * 16, cz * 16
        broot = bchunks[(cx, cz)]
        for sy in sections:
            nc, oc = we.cells_of(root, sy), we.cells_of(broot, sy)
            for i in range(4096):
                p = (bx + (i & 15), sy * 16 + (i >> 8), bz + ((i >> 4) & 15))
                if nc[i] == oc[i]:
                    same_n += 1
                elif p in allowed_diff:
                    diff_in += 1
                elif oc[i][0] in AMM and nc[i] == MITHRIL:
                    diff_mith += 1               # the later ammolite -> mithril ore replacement in the Den
                else:
                    diff_out += 1
                    if diff_out <= 5:
                        print("  changed outside:", p, oc[i], "->", nc[i])
print("backup compare on %d touched-chunk/section cells: %d changed inside the P3 template, Den mouth and Thrym"
      " junction, %d changed by the later ammolite -> mithril ore replacement, %d changed outside" % (
          same_n + diff_in + diff_mith + diff_out, diff_in, diff_mith, diff_out))
assert diff_out == 0
cn, size = ct.check_region(SAVE / DIM_DIR / "region/r.12.-2.mca")
print("  r.12.-2.mca: %d chunks, %d bytes, check_region OK" % (cn, size))
print("OK")
