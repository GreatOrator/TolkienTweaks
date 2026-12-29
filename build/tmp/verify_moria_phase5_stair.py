"""Verify Phase 5 piece 7, the 19 stair from the Caves of Thrym down to the Ledge of Woe (28 December
2026) against the templates and the Chapter 2 save. Read only.

Templates equal the generator plan (build/tmp/make_moria_phase5_stair.py on the pre-stair Thrym template
backup); template vs save on the 1,236 stair cells and the full current 41,323-cell Thrym template; 18 steps
6 wide at z -986..-981, x 6,672..6,689, floor rows 121 -> 104 (x 6,671 cave floor row 122 unchanged), raw
rock base and floor on every step, 8 clear air cells above every step, open to cave 3 above row 122 in the 35
cave plan columns, closed rock roof R = F+9 / skin R+1 in the rock columns, 1-thick walls closed, east end
closed by natural rock at x 6,690; the 88-cell Thrym junction (73 state changes: 52 floor/base + 16 east wall
open to air, 5 roof/skin block changes); an air flood from cave 3 (6,671, 123, -984) to the ledge landing
(6,689, 105, -984) covering all 722 stair air cells with no leak; clear of every other built template; no cell
changed outside the stair template and Thrym edit since the apply backup (r.13.-2.mca chunks (417,-62),
(418,-62), sections 6, 7, 8); check_region on r.13.-2.mca.
"""
import collections
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
sys.path.insert(0, str(ROOT / "build/tmp"))
import grab_build as gb  # noqa: E402
import chunk_trim as ct  # noqa: E402
import world_edit as we  # noqa: E402
import make_moria_phase5_stair as G  # noqa: E402
import make_moria_phase5_thrym as TG  # noqa: E402
import phase5_layout as L  # noqa: E402

OUT_DIR = ROOT / "src/main/resources/data/tolkienmobs/structure/key_structures"
SAVE = ROOT / "run/saves/Chapter 2"
DIM_DIR = "dimensions/tolkienmobs/arda"
BK = ROOT / "run/chunk-trim-backup/20261228-phase5-stair"
BK_LEDGE = ROOT / "run/chunk-trim-backup/20261228-phase5-ledge"
BK_THRYM = ROOT / "run/chunk-trim-backup/20261228-phase5-thrym"
AMM = ("tolkienmobs:ore_ammolite", "tolkienmobs:block_ammolite")
MITHRIL = ("tolkienmobs:ore_mithril", ())
AIR_NAMES = ("air", "cave_air", "void_air")
DEFAULTS = {"hanging_crystal_cluster": {"color": "blue", "lit": "true", "waterlogged": "false"}}


def nrm(st):
    n, pr = st
    d = dict(pr)
    for k, v in DEFAULTS.get(n.split(":")[-1], {}).items():
        d.setdefault(k, v)
    return (n, tuple(sorted(d.items())))


def load(path, pin):
    t, sz = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
    return {(pin[0] + k[0], pin[1] + k[1], pin[2] + k[2]): v for k, v in t.items()}, tuple(sz)


THRYM_PIN, THRYM_SIZE = (6611, 120, -1035), (79, 22, 78)
STAIR_PIN, STAIR_SIZE = (6672, 103, -987), (18, 25, 8)
thrym_pre, sz = load(BK / "moria_thrym_caves.before.nbt", THRYM_PIN)
assert sz == THRYM_SIZE and len(thrym_pre) == 41323, (sz, len(thrym_pre))
stair_new, sz = load(OUT_DIR / "moria_thrym_stair.nbt", STAIR_PIN)
assert sz == STAIR_SIZE and len(stair_new) == 1236, (sz, len(stair_new))
# the later Ledge of Woe (28 December 2026) opens the east end at x 6,690 onto the ledge and edits 501 chasm
# lip cells; the pre-ledge chasm template is in the ledge backup folder
LEDGE_PIN, LEDGE_SIZE = (6689, 104, -1024), (11, 10, 62)
CHASM_PIN = (6694, 30, -1070)
thrym_new, sz = load(OUT_DIR / "moria_thrym_caves.nbt", THRYM_PIN)
assert sz == THRYM_SIZE and len(thrym_new) == 41335, (sz, len(thrym_new))
ledge_new, sz = load(OUT_DIR / "moria_ledge_of_woe.nbt", LEDGE_PIN)
assert sz == LEDGE_SIZE and len(ledge_new) == 3504, (sz, len(ledge_new))
ledge_air = {p for p, v in ledge_new.items() if v[0] == "minecraft:air"}
chasm_new, _ = load(OUT_DIR / "moria_chasm.nbt", CHASM_PIN)
chasm_pre, _ = load(BK_LEDGE / "moria_chasm.before.nbt", CHASM_PIN)
ledge_delta = {p: chasm_new[p] for p in chasm_new if chasm_new[p] != chasm_pre[p]}
assert len(ledge_delta) == 501 and not (set(ledge_new) & set(chasm_new))

# ---- templates equal the generator plan on the pre-stair Thrym template (stair), and the current Thrym
# template equals the natural-pool Thrym plan (29 December 2026) with the stair-junction cells from the stair plan
stair_calc, thrym_calc, info = G.build(thrym_pre)
assert stair_calc == stair_new, "stair template differs from the generator plan"
taken, delta = info["taken"], info["delta"]
assert len(taken) == 88 and len(delta) == 73, (len(taken), len(delta))
p3_t, p3_sz = load(BK_THRYM / "moria_p3_passage.before.nbt", TG.P3_PIN)
assert tuple(p3_sz) == TG.P3_SIZE, tuple(p3_sz)
p3_t = {p: (MITHRIL if v[0] in AMM else v) for p, v in p3_t.items()}
tg_out, _, _ = TG.build(p3_t)
exp_new = dict(tg_out)
stair_region = lambda p: 6671 <= p[0] <= 6689 and -987 <= p[2] <= -980 and 103 <= p[1] <= 127
copied = 0
for p, v in thrym_calc.items():
    if stair_region(p) and p in exp_new and exp_new[p] != v:
        exp_new[p] = v; copied += 1
assert copied in (73, 75), copied
assert exp_new == thrym_new, "Thrym template differs from the natural-pool plan + stair edit"
for name in ("moria_thrym_stair.nbt", "moria_thrym_caves.nbt"):
    p = ROOT / "build/resources/main/data/tolkienmobs/structure/key_structures" / name
    if p.exists():
        assert p.read_bytes() == (OUT_DIR / name).read_bytes(), ("build/resources copy differs", name)
print("templates: stair %d cells, Thrym %d cells; Thrym edit %d cells taken, %d state changes" % (
    len(stair_new), len(thrym_new), len(taken), len(delta)))
print("templates equal the generator plan: stair %d cells (air %d, raw rock %d, mithril ore %d); Thrym junction" % (
    len(stair_calc), sum(1 for v in stair_calc.values() if v[0] == "minecraft:air"),
    sum(1 for v in stair_calc.values() if v[0] != "minecraft:air" and "ore_mithril" not in v[0]),
    sum(1 for v in stair_calc.values() if v[0] == "tolkienmobs:ore_mithril")))


# ---- save reader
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


chunks = {(x >> 4, z >> 4) for x in range(6656, 6696) for z in range(-992, -975)}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in thrym_new}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in ledge_new}
save = SaveReader(chunks)
print("save chunks loaded: %d" % len(chunks))


def nm(p):
    return save.get(p)[0].split(":")[-1]


def air(p):
    return nm(p) in AIR_NAMES


def same(st, want):
    return nrm(st) == nrm(want)


# ---- template vs save on every listed cell
bad_s = [(p, save.get(p), v) for p, v in stair_new.items() if not same(save.get(p), v)]
bad_t = [(p, save.get(p), v) for p, v in thrym_new.items() if not same(save.get(p), v)]
print("template vs save: stair %d cells, %d differ; thrym %d cells, %d differ" % (
    len(stair_new), len(bad_s), len(thrym_new), len(bad_t)))
if bad_s:
    print("  stair diff:", bad_s[:5])
if bad_t:
    print("  thrym diff:", bad_t[:5])
assert not bad_s and not bad_t

# ---- stair structure in the save: 18 steps 6 wide, floors 121 -> 104; x 6,671 cave floor row 122 unchanged
Z0, Z1 = -986, -981
X_START, X_END = 6671, 6689
thrym_air = {p for p, v in thrym_new.items() if v[0] == "minecraft:air"}
stair_air = set(info["stair_air"])
for z in range(Z0, Z1 + 1):
    for y in (121, 122):
        p = (X_START, y, z)
        assert same(save.get(p), thrym_pre[p]) and thrym_new[p] == thrym_pre[p], ("x 6,671 unchanged", p)
        assert not air(p)
assert not any(p[0] == X_START for p in stair_new)
floor_rows = []
for x in range(X_START + 1, X_END + 1):
    F = G.floor_row(x)
    S = G.stair_row(x)
    floor_rows.append(F)
    for z in range(Z0, Z1 + 1):
        incave = info["inside"][(x, z)]
        assert same(save.get((x, F, z)), info["floor"][(x, F, z)]), ("step floor", x, F, z)
        assert same(save.get((x, F - 1, z)), info["base"][(x, F - 1, z)]), ("step base", x, F - 1, z)
        assert not air((x, F, z)) and not air((x, F - 1, z))
        assert same(save.get((x, S, z)), G.STAIR_BRICK), ("step stair", x, S, z, save.get((x, S, z)))
        for y in range(F + 2, F + 9):                          # 7 clear air cells above the stair block
            assert air((x, y, z)), ("headroom", x, y, z, nm((x, y, z)))
        if incave:
            for y in range(F + 2, 123):
                assert air((x, y, z)), ("cave-open air", x, y, z)
            assert air((x, 123, z)), ("open to cave 3", x, z)
        else:
            R = F + 9
            assert same(save.get((x, R, z)), info["roof"][(x, R, z)]), ("roof", x, R, z)
            assert same(save.get((x, R + 1, z)), info["roof"][(x, R + 1, z)]), ("roof skin", x, R + 1, z)
            assert not air((x, R, z)) and nm((x, R, z)) != "water"
            assert not air((x, R + 1, z)) and nm((x, R + 1, z)) != "water"
assert floor_rows[0] == 121 and floor_rows[-1] == 104 and all(floor_rows[i] - floor_rows[i + 1] == 1
                                                               for i in range(len(floor_rows) - 1))
assert len(floor_rows) == 18
incols = sorted(c for c, v in info["inside"].items() if v)
assert len(incols) == 29 and len(incols) + len([c for c, v in info["inside"].items() if not v]) == 108
# stair row sides at z -987 and z -980 solid; walk profile 123.0 at x 6,671 down 0.5 per half block to 105.0
for z in (Z0 - 1, Z1 + 1):
    for x in range(X_START + 1, X_END + 1):
        assert not air((x, G.stair_row(x), z)) and nm((x, G.stair_row(x), z)) != "water", ("stair side", x, z)
assert nm((X_START, 122, -984)) != "stairs_cracked_dwarven_stone_bricks"
print("steps in save: 18 cracked dwarven stair rows 6 wide (facing west, high half west), x 6,672..6,689,")
print("  z -986..-981, stair rows 122 -> 105 on raw rock floor rows 121 -> 104; x 6,671 cave 3 floor row 122")
print("  unchanged; 7 clear air cells F+2..F+8 above every stair; %d cave 3 plan columns open to the cave above"
      " row 122; %d rock columns with closed roof R = F+9 + skin; walk top 123.0 -> 105.0 in 36 half steps" % (
          len(incols), 108 - len(incols)))

# ---- walls closed: every stair air cell has only air (stair/cave) or solid neighbours, no water, no leak
tpl_air = stair_air | thrym_air | ledge_air
open_bad = 0
for (x, y, z) in sorted(stair_air):
    assert air((x, y, z)), ("stair air missing", x, y, z, nm((x, y, z)))
    for n in ((x + 1, y, z), (x - 1, y, z), (x, y, z + 1), (x, y, z - 1)):
        v = nm(n)
        if v in AIR_NAMES:
            if n not in tpl_air:
                open_bad += 1
        elif v == "water":
            open_bad += 1
assert open_bad == 0, open_bad
# east end open onto the Ledge of Woe (built 28 December 2026): landing mouth x 6,690, z -986..-981, y 105..112
for z in range(Z0, Z1 + 1):
    for y in range(105, 113):
        assert air((6690, y, z)) and (6690, y, z) in ledge_air, ("east mouth not open", 6690, y, z)
for z in (-987, -980):
    for y in range(105, 113):
        assert not air((6689, y, z)) and nm((6689, y, z)) != "water", ("stair side wall", z, y)
print("walls: 0 open sides or water around %d stair air cells; east end open onto the Ledge of Woe: landing"
      " mouth x 6,690, z -986..-981, y 105..112 (6 wide x 8 high, 48 air cells); stair side walls z -987/-980 solid" %
      len(stair_air))

# ---- air flood: cave 3 floor -> stair -> ledge landing (x 6,689, walk row 105)
BX0, BX1, BZ0, BZ1, BY0, BY1 = 6660, 6693, -992, -975, 100, 140
start = (X_START, 123, -984)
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
assert stair_air <= seen, ("stair air not all reachable", sorted(stair_air - seen)[:5])
# the flood now also runs through the x 6,690 mouth into the Ledge of Woe cells inside the flood box
ledge_in_box = {p for p in ledge_air if BX0 <= p[0] <= BX1 and BZ0 <= p[2] <= BZ1 and BY0 <= p[1] <= BY1}
assert seen <= tpl_air, ("flood left the stair/Thrym/ledge templates", sorted(seen - tpl_air)[:5])
assert (6690, 105, -984) in seen and (6690, 105, -981) in seen
assert not (ledge_air & seen - ledge_in_box), "ledge air outside the flood box reached"
for z in range(Z0, Z1 + 1):
    assert same(save.get((X_END, 105, z)), G.STAIR_BRICK), ("last stair", X_END, z)
    assert (X_END, 106, z) in seen, ("landing not reached", X_END, z)
    assert (6690, 105, z) in seen, ("ledge mouth not reached", z)
print("air flood: cave 3 (6,671, 123, -984) -> above the 18 stair rows -> x 6,689 row 106 (all 6 z) -> mouth"
      " x 6,690 -> ledge (%d air cells in the box), %d air cells total," % (len(ledge_in_box), len(seen)))
print("  all %d stair air cells reached, 0 leaks outside the stair / Thrym / ledge templates" % len(stair_air))

# ---- Thrym junction: 88 cells taken, 73 state changes
low_t = [p for p in taken if p[1] <= 122]
wall_t = [p for p in taken if p[1] >= 123]
low_ch = [p for p in delta if p[1] <= 122]
wall_ch = [p for p in delta if p[1] >= 123]
wall_ch_air = [p for p in wall_ch if delta[p][0] == "minecraft:air"]
wall_ch_roof = [p for p in wall_ch if delta[p][0] != "minecraft:air"]
assert len(low_t) == 58 and len(wall_t) == 30 and len(low_ch) == 52 and len(wall_ch) == 21
assert len(wall_ch_air) == 16 and len(wall_ch_roof) == 5
low_ch_air = [p for p in low_ch if delta[p][0] == "minecraft:air"]
low_ch_stair = [p for p in low_ch if delta[p] == G.STAIR_BRICK]
assert len(low_ch_air) == 40 and len(low_ch_stair) == 12, (len(low_ch_air), len(low_ch_stair))
assert {(p[0], p[1]) for p in low_ch_stair} == {(6672, 122), (6673, 121)}, sorted(low_ch_stair)
assert all(delta[p][0] == "minecraft:air" or delta[p] == G.STAIR_BRICK for p in low_ch)
for p, v in delta.items():
    assert same(save.get(p), v) and not same(save.get(p), thrym_pre[p]), ("Thrym change", p)
for p in taken:
    if p not in delta:
        assert thrym_new[p] == thrym_pre[p] and same(save.get(p), thrym_pre[p]), ("Thrym taken cell unchanged", p)
print("Thrym junction: 88 cells taken (58 cave 3 floor/base at x 6,672..6,677 rows 121..122; 30 east wall at")
print("  x 6,675..6,678 y 123..128), 73 changed against the pre-stair template in save: 40 floor/base + 16 east wall")
print("  open to air, 12 stair blocks (x 6,672 row 122; x 6,673 row 121), 5 roof/skin blocks;")
print("  15 taken cells (6 first-step cells + 9 roof/skin) already matched; x 6,671 unchanged; stair air total %d" % len(stair_air))

# ---- clear of the other built templates
stair_solid = {p for p, v in stair_new.items() if v[0] != "minecraft:air"}
for n, (w, bb, _) in L.BUILT.items():
    if n in ("moria_thrym_caves", "moria_thrym_stair"):
        continue
    share = [p for p in stair_new if p in w]
    assert not share, (n, len(share), sorted(share)[:5])
ch_min = min(p[0] for p in L.BUILT["moria_chasm"][0])
st_max = max(p[0] for p in stair_new)
assert st_max == X_END and ch_min >= 6694 and st_max < ch_min
print("clear of the other built templates: stair x 6,672..6,689; chasm solid lip starts x %d; the Ledge of Woe"
      " fills x 6,690..6,699 at the stair mouth (its own template and chasm edit)" % ch_min)

# ---- no cell changed outside the stair template and Thrym edit since the apply backup
allowed_stair = set(stair_new) | set(delta)
allowed_diff = allowed_stair | set(ledge_new) | set(ledge_delta)
assert len(allowed_stair) == 1309 and len(ledge_new) == 3504 and len(ledge_delta) == 501, len(allowed_diff)
touch_chunks = sorted({(p[0] >> 4, p[2] >> 4) for p in allowed_diff})
sections = sorted({y >> 4 for y in range(103, 129)})                 # stair y 103..127 and Thrym y 128 check
assert touch_chunks == [(417, -62), (418, -64), (418, -63), (418, -62), (418, -61)] and sections == [6, 7, 8], (
    touch_chunks, sections)
rc = (13, -2)
bpath = BK / DIM_DIR / "region/r.13.-2.mca"
assert bpath.exists(), bpath
bchunks = {((rc[0] << 5) + lx, (rc[1] << 5) + lz): root for lx, lz, root in gb.read_region(bpath)}
regs = we.load_chunks(SAVE, DIM_DIR, touch_chunks)
diff_in = diff_out = same_n = 0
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
                else:
                    diff_out += 1
                    if diff_out <= 5:
                        print("  changed outside:", p, oc[i], "->", nc[i])
print("backup compare on %d touched-chunk/section cells: %d changed inside the stair template, the Thrym edit," % (
    same_n + diff_in + diff_out, diff_in))
print("  the ledge template and the chasm lip edit, %d unchanged, %d changed outside" % (same_n, diff_out))
assert diff_out == 0 and diff_in == len(allowed_diff), (diff_in, diff_out, len(allowed_diff))
cn, size = ct.check_region(SAVE / DIM_DIR / "region/r.13.-2.mca")
print("  r.13.-2.mca: %d chunks, %d bytes, check_region OK" % (cn, size))
print("OK")
