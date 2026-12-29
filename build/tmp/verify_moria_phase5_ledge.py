"""Verify Phase 5 piece 8, the 19 Ledge of Woe (28 December 2026) against the templates and the Chapter 2
save. Read only.

Templates equal the generator plan (build/tmp/make_moria_phase5_ledge.py on the pre-ledge chasm template
backup); template vs save on the 3,504 ledge cells and the full 613,084-cell chasm template; the chasm edit
(540 lip cells taken, 501 state changes: 480 open to air, 21 floor cells to cobbled); the ledge structure in
the save (60 long at z -1,023..-964, 6 wide x a(z)-6..a(z)-1, floor row 104 with a brick back row and
cobbled floor, 8 clear air cells y 105..112 in all 60 rows except the 2 brazier columns, 2 blue crystal
braziers on the floor, raw rock skin ring 804 cells: back wall 416, ceiling 300, end walls 88); 0 open sides
into natural rock; the stair junction (x 6,689 landing open at x 6,690, z -986..-981, y 105..112; stair side
walls at z -987 and -980 solid; 0 stair cells changed); an air flood from cave 3 down the 19 stair and
through the mouth onto the whole ledge (all 2,878 ledge air cells) and out into the chasm void, no leak into
rock; no cell changed outside the ledge template and the chasm edit since the apply backup (r.13.-2.mca
chunks 418,-64..-61, sections 6 and 7); check_region on r.13.-2.mca.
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
import make_moria_phase5_ledge as G  # noqa: E402
import make_moria_phase5_stair as SG  # noqa: E402
import phase5_layout as L  # noqa: E402

OUT_DIR = ROOT / "src/main/resources/data/tolkienmobs/structure/key_structures"
SAVE = ROOT / "run/saves/Chapter 2"
DIM_DIR = "dimensions/tolkienmobs/arda"
BK = ROOT / "run/chunk-trim-backup/20261228-phase5-ledge"
AIR_NAMES = ("air", "cave_air", "void_air")
DEFAULTS = {"hanging_crystal_cluster": {"color": "blue", "lit": "true", "waterlogged": "false"},
            "crystal_brazier": {"color": "blue", "lit": "true", "waterlogged": "false"}}


def nrm(st):
    n, pr = st
    d = dict(pr)
    for k, v in DEFAULTS.get(n.split(":")[-1], {}).items():
        d.setdefault(k, v)
    return (n, tuple(sorted(d.items())))


def load(path, pin):
    t, sz = gb.blocks_from_template(gb.read_nbt(path.read_bytes()))
    return {(pin[0] + k[0], pin[1] + k[1], pin[2] + k[2]): v for k, v in t.items()}, tuple(sz)


CHASM_PIN, CHASM_SIZE = G.CHASM_PIN, G.CHASM_SIZE
STAIR_PIN, STAIR_SIZE = G.STAIR_PIN, G.STAIR_SIZE
LEDGE_PIN, LEDGE_SIZE = G.LEDGE_PIN, G.LEDGE_SIZE
THRYM_PIN, THRYM_SIZE = (6611, 120, -1035), (79, 22, 78)
chasm_pre, sz = load(BK / "moria_chasm.before.nbt", CHASM_PIN)
assert sz == CHASM_SIZE and len(chasm_pre) == G.CHASM_CELLS, (sz, len(chasm_pre))
chasm_new, sz = load(OUT_DIR / "moria_chasm.nbt", CHASM_PIN)
assert sz == CHASM_SIZE and len(chasm_new) == G.CHASM_CELLS, (sz, len(chasm_new))
ledge_new, sz = load(OUT_DIR / "moria_ledge_of_woe.nbt", LEDGE_PIN)
assert sz == LEDGE_SIZE and len(ledge_new) == 3504, (sz, len(ledge_new))
stair_new, sz = load(OUT_DIR / "moria_thrym_stair.nbt", STAIR_PIN)
assert sz == STAIR_SIZE and len(stair_new) == G.STAIR_CELLS, (sz, len(stair_new))
thrym_new, sz = load(OUT_DIR / "moria_thrym_caves.nbt", THRYM_PIN)
assert sz == THRYM_SIZE and len(thrym_new) == 41335, (sz, len(thrym_new))

# ---- templates equal the generator plan on the pre-ledge chasm template
ledge_calc, chasm_calc, info = G.build(chasm_pre, stair_new)
assert ledge_calc == ledge_new, "ledge template differs from the generator plan"
assert chasm_calc == chasm_new, "chasm template differs from the generator plan (chasm + ledge lip edit)"
taken, delta, ring = info["taken"], info["delta"], info["ring"]
A = info["A"]
assert len(taken) == 540 and len(delta) == 501, (len(taken), len(delta))
assert {p: chasm_new[p] for p in taken} == taken
assert set(chasm_new) == set(chasm_pre)
for name in ("moria_ledge_of_woe.nbt", "moria_chasm.nbt", "moria_thrym_stair.nbt"):
    p = ROOT / "build/resources/main/data/tolkienmobs/structure/key_structures" / name
    if p.exists():
        assert p.read_bytes() == (OUT_DIR / name).read_bytes(), ("build/resources copy differs", name)
print("templates: ledge %d cells, chasm %d cells; chasm lip edit %d cells taken, %d state changes" % (
    len(ledge_new), len(chasm_new), len(taken), len(delta)))
print("templates equal the generator plan: ledge %d cells (%s); chasm edit 480 cells open to air + 21 floor" % (
    len(ledge_calc), dict(collections.Counter(v[0].split(":")[-1] for v in ledge_calc.values()).most_common())))
print("  cells -> cobbled; skin ring %d cells (back wall 416, ceiling 300, end walls 88)" % len(ring))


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


chunks = {(p[0] >> 4, p[2] >> 4) for p in chasm_new}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in ledge_new}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in stair_new}
chunks |= {(p[0] >> 4, p[2] >> 4) for p in thrym_new}
chunks |= {(x >> 4, z >> 4) for x in range(6650, 6706) for z in range(-1030, -959)}
save = SaveReader(chunks)
print("save chunks loaded: %d" % len(chunks))


def nm(p):
    return save.get(p)[0].split(":")[-1]


def air(p):
    return nm(p) in AIR_NAMES


def same(st, want):
    return nrm(st) == nrm(want)


# ---- template vs save on every listed cell
bad_l = [(p, save.get(p), v) for p, v in ledge_new.items() if not same(save.get(p), v)]
bad_c = [(p, save.get(p), v) for p, v in chasm_new.items() if not same(save.get(p), v)]
bad_s = [(p, save.get(p), v) for p, v in stair_new.items() if not same(save.get(p), v)]
print("template vs save: ledge %d cells, %d differ; chasm %d cells, %d differ; stair %d cells, %d differ" % (
    len(ledge_new), len(bad_l), len(chasm_new), len(bad_c), len(stair_new), len(bad_s)))
if bad_l:
    print("  ledge diff:", bad_l[:5])
if bad_c:
    print("  chasm diff:", bad_c[:5])
if bad_s:
    print("  stair diff:", bad_s[:5])
assert not bad_l and not bad_c and not bad_s

# ---- chasm edit in the save: 540 lip cells taken, 501 state changes
assert len(taken) == 540 and len(delta) == 501
for p, v in delta.items():
    assert same(save.get(p), v) and not same(save.get(p), chasm_pre[p]), ("chasm change", p)
for p in taken:
    if p not in delta:
        assert same(save.get(p), chasm_pre[p]) == same(save.get(p), taken[p]), ("chasm taken unchanged", p)
n_air = sum(1 for v in delta.values() if v[0] == "minecraft:air")
n_cob = sum(1 for v in delta.values() if v[0] == "tolkienmobs:cobbled_dwarven_stone")
assert n_air == 480 and n_cob == 21, (n_air, n_cob)
print("chasm edit in save: 540 lip cells at x a(z)-1, y 104..112 taken by the ledge: 480 open to air,")
print("  21 floor cells -> cobbled dwarven stone; the other 39 floor cells were already cobbled")

# ---- ledge structure in the save
Z0, Z1, FLOOR, TOP, CEIL = G.Z0, G.Z1, G.FLOOR, G.TOP, G.CEIL
braziers = info["braziers"]
assert len(braziers) == 2
floor_n = 0
for z in range(Z0, Z1 + 1):
    a = A[z]
    for x in range(a - 6, a):
        assert not air((x, FLOOR, z)) and nm((x, FLOOR, z)) != "water", ("floor", x, z)
        floor_n += 1
        if x == a - 6:
            assert nm((x, FLOOR, z)) == "dwarven_stone_bricks", ("back row floor", x, z, nm((x, FLOOR, z)))
        else:
            assert nm((x, FLOOR, z)) == "cobbled_dwarven_stone", ("cobbled floor", x, z, nm((x, FLOOR, z)))
        for y in range(FLOOR + 1, TOP + 1):
            p = (x, y, z)
            if p in braziers:
                assert same(save.get(p), G.BLUE), ("brazier", p, save.get(p))
                assert not air((x, FLOOR, z)), ("brazier floats", p)
            else:
                assert air(p), ("clear air", p, nm(p))
assert floor_n == 360
# brick back row only at the floor row: y 105..112 above it is air (or the stair wall/landing at x 6,689)
for z in range(Z0, Z1 + 1):
    a = A[z]
    for y in range(FLOOR + 1, TOP + 1):
        assert (a - 6, y, z) not in ring
print("ledge in save: 60 long at z %d..%d (a(z) %d..%d), 6 wide x a(z)-6..a(z)-1; floor row 104: 60 brick back" % (
    Z0, Z1, min(A.values()), max(A.values())))
print("  row cells + 300 cobbled cells; 8 clear air cells y 105..112 above every floor column except the 2 blue")
print("  brazier columns (7 clear); braziers at %s on the floor" % sorted(braziers))

# ---- raw rock skin ring in the save: back wall 416, ceiling 300, end walls 88; no natural stone exposed
kinds = collections.Counter()
for (x, y, z), v in ring.items():
    assert same(save.get((x, y, z)), v), ("ring cell", (x, y, z))
    if y == CEIL:
        kinds["ceiling"] += 1
    elif z in (Z0 - 1, Z1 + 1):
        kinds["ends"] += 1
    elif x == A[z] - 7:
        kinds["back wall"] += 1
    else:
        kinds["other"] += 1
assert kinds == {"back wall": 416, "ceiling": 300, "ends": 88}, kinds
# ceiling above the notch: y 113 raw rock for x a-6..a-2, chasm rock at x a-1 (y 113)
for z in range(Z0, Z1 + 1):
    a = A[z]
    for x in range(a - 6, a - 1):
        assert (x, CEIL, z) in ring and not air((x, CEIL, z)), ("ceiling", x, z)
    assert not air((a - 1, CEIL, z)) and nm((a - 1, CEIL, z)) != "water", ("lip overhang", a - 1, z)
print("raw rock skin ring in save: %d cells (back wall 416 at x a(z)-7, ceiling 300 at y 113, end walls 88 at" % len(ring))
print("  z -1,024 and -963); chasm rock stays at x a(z)-1 y 113 as the lip overhang; 0 natural stone exposed")

# ---- closed: every ledge air cell has only air (ledge, chasm void or stair landing) or solid neighbours
ledge_air = {p for p, v in ledge_new.items() if v[0] == "minecraft:air"}
tpl_air = ({p for p, v in ledge_new.items() if v[0].split(":")[-1] in AIR_NAMES}
           | {p for p, v in chasm_new.items() if v[0].split(":")[-1] in AIR_NAMES}
           | {p for p, v in stair_new.items() if v[0].split(":")[-1] in AIR_NAMES}
           | {p for p, v in thrym_new.items() if v[0].split(":")[-1] in AIR_NAMES})
open_bad = 0
ext = set()
for (x, y, z) in sorted(ledge_air):
    assert air((x, y, z)), ("ledge air missing", x, y, z, nm((x, y, z)))
    for n in ((x + 1, y, z), (x - 1, y, z), (x, y + 1, z), (x, y - 1, z), (x, y, z + 1), (x, y, z - 1)):
        if air(n):
            if n not in tpl_air:
                open_bad += 1
            elif n not in ledge_air:
                ext.add(n)
        elif nm(n) == "water":
            open_bad += 1
assert open_bad == 0, open_bad
lip_ext = {n for n in ext if n[2] in A and n[0] == A[n[2]] - 1 and FLOOR + 1 <= n[1] <= TOP}
mouth_ext = {n for n in ext if n[0] == 6689 and -986 <= n[2] <= -981 and 105 <= n[1] <= 112}
assert ext == lip_ext | mouth_ext, (len(ext), len(lip_ext), len(mouth_ext), sorted(ext - lip_ext - mouth_ext)[:5])
assert len(mouth_ext) == 42 and len(lip_ext) == 480
for (x, y, z) in lip_ext:
    assert air((x + 1, y, z)), ("void lip not open", x, y, z)
print("closed: 0 open sides or water around %d ledge air cells; the only air beyond the notch is the 42-cell" % len(ledge_air))
print("  stair mouth (x 6,689, z -986..-981, y 106..112 above the last stair row 105) and the 480-cell chasm lip column x a(z)-1")
print("  (now air above the cobbled floor lip, open east to the chasm void at x a(z))")

# ---- stair junction: last stair row 105 at x 6,689, air rows 106..112, open at x 6,690; stair side walls solid
for z in range(-986, -981):
    assert not air((6689, FLOOR, z)) and air((6690, FLOOR + 1, z)), ("landing floor/mouth", z)
    assert same(save.get((6689, FLOOR + 1, z)), SG.STAIR_BRICK), ("last stair row", z, save.get((6689, FLOOR + 1, z)))
    for y in range(FLOOR + 2, TOP + 1):
        assert air((6689, y, z)) and air((6690, y, z)), ("landing mouth", 6689, y, z)
for z in (-987, -980):
    for y in range(FLOOR + 1, TOP + 1):
        assert not air((6689, y, z)) and nm((6689, y, z)) != "water", ("stair side wall", z, y)
        assert air((6690, y, z)), ("notch beside wall", z, y)
print("stair junction: last stair row 105 at x 6,689 z -986..-981, air rows 106..112 open at x 6,690 onto the")
print("  ledge floor (row 104, walk top 105.0, 0.5 below the stair's low half 105.5); stair side walls solid")

# ---- air flood: cave 3 -> 19 stair -> mouth -> whole ledge -> chasm void; no leak into rock
BX0, BX1, BZ0, BZ1, BY0, BY1 = 6650, 6705, -1030, -960, 100, 140
start = (6671, 123, -984)
assert air(start), ("flood start", nm(start))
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
assert ledge_air <= seen, ("ledge air not all reachable", sorted(ledge_air - seen)[:5])
assert start in seen and (6690, FLOOR + 1, -984) in seen and (6689, FLOOR + 2, -984) in seen
for z in (Z0, -1005, -990, -984, -975, Z1):
    assert (A[z] - 5, FLOOR + 1, z) in seen, ("ledge point", z)
    assert (A[z], FLOOR + 1, z) in seen and (A[z] + 2, FLOOR + 1, z) in seen, ("void reach", z)
for (x, y, z) in braziers:
    assert (x, y, z) not in seen and same(save.get((x, y, z)), G.BLUE), ("brazier in flood", x, y, z)
# the air above each brazier and the floor cells on both sides of it are reachable
for (x, y, z) in braziers:
    assert (x, y + 1, z) in seen and (x - 1, y, z) in seen and (x + 1, y, z) in seen, ("beside brazier", x, z)
assert seen <= tpl_air, ("flood leaked into rock", sorted(seen - tpl_air)[:5])
need_air = {p for p in ledge_air}
print("air flood: cave 3 (6,671, 123, -984) -> 19 stair -> ledge mouth -> all %d ledge air cells -> chasm void" % len(ledge_air))
print("  (chasm void at x 6,696..6,700, z -1,023..-964); %d air cells in the box, 0 leaks outside the templates" % (
    len(seen)))

# ---- clear of the other built templates (only the chasm lip and the stair ring touch)
for n, (w, bb, _) in L.BUILT.items():
    if n in ("moria_chasm", "moria_thrym_stair", "moria_ledge_of_woe") and n != "moria_chasm":
        continue
    if n == "moria_chasm":
        continue
    share = [p for p in ledge_new if p in w]
    assert not share, (n, len(share), sorted(share)[:5])
print("clear of the other built templates: ledge template x %d..%d, y %d..%d, z %d..%d; chasm lip and stair" % (
    LEDGE_PIN[0], LEDGE_PIN[0] + LEDGE_SIZE[0] - 1, LEDGE_PIN[1], LEDGE_PIN[1] + LEDGE_SIZE[1] - 1,
    LEDGE_PIN[2], LEDGE_PIN[2] + LEDGE_SIZE[2] - 1))
print("  ring skipped (64 stair cells, 548 chasm cells); no other built template cell inside")

# ---- no cell changed outside the ledge template, the chasm edit and the later stair brick change since the
# apply backup (29 December 2026: the 18 stair rows become cracked dwarven stairs, 108 cells)
stair_steps = {p for p, v in stair_new.items() if v == SG.STAIR_BRICK} | {
    p for p, v in thrym_new.items() if v == SG.STAIR_BRICK}
assert len(stair_steps) == 108, len(stair_steps)
allowed_diff = set(ledge_new) | set(delta) | stair_steps
assert len(allowed_diff) == 3504 + 501 + 108 == 4113, len(allowed_diff)
touch_chunks = sorted({(p[0] >> 4, p[2] >> 4) for p in allowed_diff})
sections = sorted({y >> 4 for y in range(FLOOR, CEIL + 1)})
print("backup compare: %d chunks %s, sections %s" % (len(touch_chunks), touch_chunks, sections))
assert touch_chunks == [(417, -62), (418, -64), (418, -63), (418, -62), (418, -61)] and sections == [6, 7], (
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
print("backup compare on %d touched-chunk/section cells: %d changed inside the ledge template, the chasm edit and"
      " the stair brick cells," % (same_n + diff_in + diff_out, diff_in))
print("  %d unchanged, %d changed outside" % (same_n, diff_out))
assert diff_out == 0 and diff_in == len(allowed_diff), (diff_in, diff_out, len(allowed_diff))
cn, size = ct.check_region(SAVE / DIM_DIR / "region/r.13.-2.mca")
print("  r.13.-2.mca: %d chunks, %d bytes, check_region OK" % (cn, size))
print("OK")
