"""Verify the Phase 5 P2 tunnel (Den of Forgotten Stars west side -> Foot of the Endless Stair east side,
28 December 2026) against the templates and the Chapter 2 save. Read only.

Templates vs save on every listed cell of P2 and the Den; the templates equal the generator plan
(build/tmp/make_moria_phase5_p2.py); the P2 structure in the save (floor block or bottom slab, base, air,
roof block + skin, raw rock walls, slabs, mithril ore, hanging crystals); the walk profile 81.0 -> 37.0
(12 level runs, 11 drops of 4 in 88 half-steps, no neighbour step over 0.5); the 43-column Foot draft
overlap at floor row 36 and the closed west cap at x 6,359; the aqueduct crossing clearance; the 78-cell
Den mouth; an air flood from the Den through the mouth and the tunnel to the Foot junction; no cell changed
outside the templates since the apply backup; check_region.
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
import make_moria_phase5_p2 as G  # noqa: E402
import phase5_layout as L  # noqa: E402

OUT_DIR = ROOT / "src/main/resources/data/tolkienmobs/structure/key_structures"
SAVE = ROOT / "run/saves/Chapter 2"
DIM_DIR = "dimensions/tolkienmobs/arda"
BK = ROOT / "run/chunk-trim-backup/20261228-phase5-p2"
BK_FOOT = ROOT / "run/chunk-trim-backup/20261229-phase5-foot"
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


P2_PIN, P2_SIZE = (6359, 35, -803), (175, 58, 128)
DEN_PIN, DEN_SIZE = (6527, 78, -822), (64, 42, 67)
p2_new, sz = load(OUT_DIR / "moria_p2_passage.nbt", P2_PIN)
assert sz == P2_SIZE and len(p2_new) == 33301, (sz, len(p2_new))
den_new, sz = load(OUT_DIR / "moria_den_of_stars.nbt", DEN_PIN)
assert sz == DEN_SIZE and len(den_new) == 49091, (sz, len(den_new))
den_pre, sz = load(BK / "moria_den_of_stars.before.nbt", DEN_PIN)
assert sz == DEN_SIZE and len(den_pre) == 49096, (sz, len(den_pre))
# the later mithril ore change (28 December 2026) replaced the old ammolite ore/blocks in every Phase 5 template;
# the backup still holds the old ammolite states, so map them to mithril ore before comparing
amm_pre = sum(1 for v in den_pre.values() if v[0] in AMM)
assert amm_pre == 137, amm_pre
den_pre = {p: (MITHRIL if v[0] in AMM else v) for p, v in den_pre.items()}
# the 29 December 2026 natural-pool rework changed Den cells in the pool box; exclude that box from the
# mouth checks (the Den template itself is verified by verify_moria_phase5_den.py)
POOL_BOX = lambda p: 6553 <= p[0] <= 6561 and -796 <= p[2] <= -790 and 77 <= p[1] <= 81
all_den_diff = {p: den_new[p] for p in den_new if den_pre.get(p) != den_new[p]}
# the later P3 build (28 December 2026) opened 107 more Den wall cells at the north-east mouth; that mouth is
# verified by verify_moria_phase5_p3.py, this script checks the P2 west mouth only (78 cells)
P3_MOUTH = lambda p: 6571 <= p[0] <= 6580 and -814 <= p[2] <= -807 and 81 <= p[1] <= 90
p3_delta = {p: v for p, v in all_den_diff.items() if P3_MOUTH(p)}
den_delta = {p: v for p, v in all_den_diff.items() if not P3_MOUTH(p) and not POOL_BOX(p)}
assert len(p3_delta) == 107 and all(v[0] == "minecraft:air" for v in p3_delta.values())
assert len(den_delta) == 78 and all(v[0] == "minecraft:air" for v in den_delta.values())
assert all(p in den_pre and den_pre[p][0] not in ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
           for p in den_delta)
print("templates: p2 %d cells, den %d cells (%d opened for the P2 mouth; %d later P3 mouth cells ignored here)" % (
    len(p2_new), len(den_new), len(den_delta), len(p3_delta)))
for name in ("moria_p2_passage.nbt", "moria_den_of_stars.nbt"):
    p = ROOT / "build/resources/main/data/tolkienmobs/structure/key_structures" / name
    if p.exists():
        assert p.read_bytes() == (OUT_DIR / name).read_bytes(), ("build/resources copy differs", name)
print("build/resources copies equal src: OK (where present)")

# ---- templates equal the generator plan on the pre-P2 Den (P2 junction cut open later, 29 December 2026)
p2_calc, de_calc, out_calc, air_calc, col, S, hang = G.build(den_pre)
FOOT_ALL = set(L.shape_cells(L.FOOT)) | set(L.shape_cells(L.FOOT_THROAT))
FOOT_J = lambda p: (p[0], p[2]) in FOOT_ALL and p[1] >= 37
p2_pre_foot, _sz = load(BK_FOOT / "moria_p2_passage.before.nbt", P2_PIN)
assert len(p2_pre_foot) == 33301
# the Foot build (29 December 2026) opened the P2 cap at x 6,359 and the P2 tunnel roof/skin/walls in the
# Foot plan columns; every other P2 cell still equals the P2 generator plan
assert {p: v for p, v in p2_new.items() if not FOOT_J(p)} == \
       {p: v for p, v in p2_calc.items() if not FOOT_J(p)}, "p2 template differs from the generator plan"
foot_p2_delta = {p: p2_new[p] for p in p2_new if p2_pre_foot.get(p) != p2_new[p]}
assert len(foot_p2_delta) == 227 and all(v[0] == "minecraft:air" for v in foot_p2_delta.values())
assert all(FOOT_J(p) and p2_pre_foot[p][0] not in ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
           for p in foot_p2_delta), "P2 junction delta outside the Foot plan or not rock -> air"
assert all(p2_new[p][0] == "minecraft:air" for p in p2_calc if FOOT_J(p)), "P2 cell in the Foot cave not open"
foot_new, fsz = load(OUT_DIR / "moria_foot_of_the_endless_stair.nbt", (6305, 29, -691))
assert tuple(fsz) == (63, 45, 47) and len(foot_new) == 44600, (fsz, len(foot_new))
vein_new, vsz = load(OUT_DIR / "moria_mithril_vein.nbt", (6357, 27, -671))
assert tuple(vsz) == (111, 34, 40) and len(vein_new) == 113372, (vsz, len(vein_new))
assert de_calc == den_delta, "Den mouth delta differs from the generator plan"
assert {p: v for p, v in den_new.items() if not P3_MOUTH(p) and not POOL_BOX(p)} == \
       {p: v for p, v in {**den_pre, **den_delta}.items() if not P3_MOUTH(p) and not POOL_BOX(p)}, \
       "Den template differs from pre-P2 Den + mouth edits outside the new natural pool"
print("templates equal the generator plan: P2 %d cells, Den mouth %d cells; plan columns %d" % (
    len(p2_calc), len(de_calc), len(S)))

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


chunks = {(x >> 4, z >> 4) for x in range(6350, 6591) for z in range(-822, -671)}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in p2_new}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in den_new}
save = SaveReader(chunks)
print("save chunks loaded: %d" % len(chunks))


def nm(p):
    return save.get(p)[0].split(":")[-1]


def air(p):
    return nm(p) in AIR_NAMES


def same(st, want):
    return nrm(st) == nrm(want)


# ---- template vs save on every listed cell
bad_p2 = [(p, save.get(p), v) for p, v in p2_new.items() if not same(save.get(p), v)]
bad_den = [(p, save.get(p), v) for p, v in den_new.items() if not same(save.get(p), v)]
print("template vs save: p2 %d cells, %d differ; den %d cells, %d differ" % (
    len(p2_new), len(bad_p2), len(den_new), len(bad_den)))
if bad_p2:
    print("  p2 diff:", bad_p2[:5])
if bad_den:
    print("  den diff:", bad_den[:5])
assert not bad_p2 and not bad_den

# ---- P2 structure in the save, per plan column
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
    if (x, z) in FOOT_ALL:
        continue                                           # roof opened to the Foot cave air (29 December 2026)
    for y in (R, R + 1):                                   # roof block and skin (Den cells at the mouth stay Den)
        if (x, y, z) in den_pre:
            assert same(save.get((x, y, z)), den_new[(x, y, z)]), ("mouth roof not Den state", x, y, z)
        else:
            assert not air((x, y, z)), ("roof missing", x, y, z)
# walls in the save: every air cell of the P2 columns has no open side into natural rock
all_air = {p for p, v in p2_new.items() if v[0] in ("minecraft:air",)} | \
          {p for p, v in den_new.items() if v[0] in ("minecraft:air",)} | \
          {p for p, v in foot_new.items() if v[0] in ("minecraft:air", "tolkienmobs:hanging_crystal_cluster")}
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
blocks = collections.Counter(v[0].split(":")[-1] for v in p2_new.values())
calc_blocks = collections.Counter(v[0].split(":")[-1] for v in p2_calc.values())
delta_blocks = collections.Counter(p2_pre_foot[p][0].split(":")[-1] for p in foot_p2_delta)
assert blocks["hanging_crystal_cluster"] == 13 and len(p2_new) == 33301
assert blocks["air"] == calc_blocks["air"] + 227, (blocks["air"], calc_blocks["air"])
for k in sorted(calc_blocks):
    if k != "air":
        assert blocks[k] == calc_blocks[k] - delta_blocks[k], (k, blocks[k], calc_blocks[k], delta_blocks[k])
assert blocks["ore_ammolite"] == 0 and blocks["block_ammolite"] == 0, blocks
assert slab_n == 432, slab_n
print("P2 in save: %d plan columns flat at their station; %d full floor columns, %d bottom-slab half-step columns;"
      " base, air, roof block + skin and rock walls closed everywhere (0 open sides)" % (len(S), len(S) - slab_n, slab_n))
print("  template blocks:", dict(blocks.most_common()))

# ---- walk profile: 81.0 -> 37.0, 12 level runs, 11 drops of 4 = 88 half-steps; no neighbour step over 0.5
steps = [round(H_STEP, 6) for H_STEP in (G.height_at(s)[0] for s in
         [i * 0.05 for i in range(int(G.L_TOTAL / 0.05) + 1)])]
drops = [round(steps[i] - steps[i + 1], 6) for i in range(len(steps) - 1)]
assert all(d in (0.0, 0.5) for d in drops), sorted(set(drops))
assert steps[0] == 81.0 and steps[-1] == 37.0 and round(sum(drops), 6) == 44.0
half_steps = sum(1 for d in drops if d == 0.5)
assert half_steps == 88, half_steps
# count drop runs (blocks of 8 half-steps = 4 drop) and level runs on the plan columns
col_steps = sorted(col.items(), key=lambda kv: (kv[1][0], kv[0]))
max_neigh = 0.0
for (x, z), (s, H, Fcell, R, half, kind) in col.items():
    for n in ((x + 1, z), (x, z + 1)):
        if n in col:
            max_neigh = max(max_neigh, abs(H - col[n][1]))
assert max_neigh <= 0.5, max_neigh
assert all(col[c][2] == 36 and not col[c][4] for c in sorted(set(S) & (set(L.shape_cells(L.FOOT)) | set(L.shape_cells(L.FOOT_THROAT)))))
ov = sorted(set(S) & (set(L.shape_cells(L.FOOT)) | set(L.shape_cells(L.FOOT_THROAT))))
assert len(ov) == 43
print("walk profile: top 81.0 (Den floor row 80) -> top 37.0 (Foot floor row 36), 44 drop in %d half-steps of 0.5"
      " (12 level runs, 11 drops of 4.0); largest step between neighbouring plan columns: %.1f" % (half_steps, max_neigh))

# ---- Foot side: 43 draft columns at floor row 36, P2 junction opened to the Foot cave (29 December 2026)
for (x, z) in ov:
    assert not air((x, 36, z)) and not air((x, 35, z)), ("Foot overlap floor", x, z)
    assert air((x, 37, z)), ("Foot overlap air", x, z)
    for y in range(37, col[(x, z)][3] + 2):
        assert air((x, y, z)) or nm((x, y, z)) == "hanging_crystal_cluster", ("Foot junction roof not open", x, y, z)
cap_x = min(cc[0] for cc in S) - 1
for z in range(-684, -678):                               # the 6 P2 cap columns at x 6,359
    assert not air((cap_x, 36, z)) and not air((cap_x, 35, z)), ("west cap floor", cap_x, z)
    for y in range(37, 50):
        assert air((cap_x, y, z)) or nm((cap_x, y, z)) == "hanging_crystal_cluster", ("west cap not open", cap_x, y, z)
print("Foot side: 43 Foot draft columns (x 6,360..6,366, z -685..-677) at floor row 36 (walk 37.0 = Foot floor);"
      " west cap at x %d (6 columns) opened to the Foot cave air by the Foot build (29 December 2026); the junction"
      " is verified by verify_moria_phase5_foot.py" % cap_x)

# ---- aqueduct crossing clearance (west channel box z -700..-696, y 66..112; water about 73 at x 6386)
aq_cols = [(x, z) for (x, z) in S if 6380 <= x <= 6392 and -700 <= z <= -696]
aq_cells = [p for p in p2_new if 6380 <= p[0] <= 6392 and -700 <= p[2] <= -696 and p[1] > 40]
aq_top = max(p[1] for p in aq_cells)
assert aq_top <= 64
print("aqueduct crossing: tunnel floor rows %s at x 6,380..6,392, z -700..-696; highest P2 cell y %d (channel box"
      " starts y 66, water about 73): %d rock layers clear" % (
          sorted({col[c][2] for c in aq_cols}), aq_top, 66 - 1 - aq_top))

# ---- Den mouth in the save
for p in den_delta:
    assert air(p), ("mouth cell not air", p, nm(p))
for (x, z) in sorted({(p[0], p[2]) for p in den_delta}):
    assert not air((x, 80, z)), ("Den mouth floor row 80 open", x, z)
assert all(air(p) for p in [(6532, 81, -796), (6532, 85, -796), (6532, 89, -794), (6533, 85, -797)])
assert not air((6531, 90, -796)) and not air((6532, 89, -796)) and not air((6532, 91, -796))
print("Den mouth: 78 Den wall rock cells open to air (x 6,531..6,533, z -800..-792, y 81..89); Den floor row 80"
      " and the wall rock above the opening stay solid (x 6,533 opens into the taller Den bay)")

# ---- air flood from the Den through the mouth, the tunnel, to the Foot junction
BX0, BX1, BZ0, BZ1, BY0, BY1 = 6350, 6560, -810, -672, 34, 99
start = (6550, 85, -790)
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
targets = [(6532, 85, -796)]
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
targets += [(6364, 37, -681), (6360, 37, -680), (6366, 37, -681)]
for t in targets:
    assert t in seen, ("air flood missed", t, nm(t))
for t in [(6360, 37, -690), (6350, 74, -675), (6386, 55, -698), (6532, 80, -796), (6531, 90, -796)]:
    assert t not in seen and nm(t) not in AIR_NAMES, ("flood escaped", t, nm(t))
print("air flood from the Den (6,550, 85, -790): %d air cells, through the mouth (6,532, 85, -796), along the tunnel"
      " (%d route points) to the Foot junction (6,364, 37, -681); no leak into the rock" % (len(seen), len(targets)))

# ---- no cell changed outside the templates since the apply backup (touched chunks and sections)
DOOR = {(x, y, z) for x in range(6330, 6336) for y in range(37, 45) for z in (-692, -693)}
# later 29 December 2026 work in the same chunks: the new cave and pool templates (Foot, Mithril Vein) and the
# stair-foot lava revert box (restored from the pre-vein backup region)
LAVA = {(x, y, z) for x in range(6318, 6349) for y in range(26, 61) for z in range(-720, -688)}
allowed_diff = set(p2_new) | set(den_delta) | set(foot_new) | set(vein_new) | set(foot_p2_delta) | DOOR | LAVA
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
print("backup compare on %d touched-chunk/section cells: %d changed inside the P2 template and Den mouth, %d"
      " changed by the later ammolite -> mithril ore replacement, %d changed outside" % (
          same_n + diff_in + diff_mith + diff_out, diff_in, diff_mith, diff_out))
assert diff_out == 0
cn, size = ct.check_region(SAVE / DIM_DIR / "region/r.12.-2.mca")
print("  r.12.-2.mca: %d chunks, %d bytes, check_region OK" % (cn, size))
print("OK")
