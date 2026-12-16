#!/usr/bin/env python3
"""Writes imlad Balchorth's final layout as the Java table the world raises, and checks every piece of it.

    python tools/carn_balchorth_java.py            # write the table and say what it holds
    python tools/carn_balchorth_java.py --check    # say what it would write, write nothing

There is one Balchorth layout in this repo and it is the finished layered file,
`docs/images/carn-dum-balchorth-true-size.psd`, as the owner left it: the old card's pieces on the flat
(several of them moved, copied, and rows of siege towers, trebuchets and street arches added), the
forecourt slabs, and the mound town on the wall plan of `carn_mound_wall_circuit.py`. This tool reads
every piece layer of it, names the piece and its turn by matching its picture against the plan icons
in `docs/images/carn-dum-tiles/` (`carn_dum_pieces.py --tiles 3`), snaps loose pieces by one pixel to
the 3-pixel block grid, and writes `CarnBalchorth.LOTS`.

A lot on the mound's walls, stairs and streets carries its own course, from the plan's height rule:
ring walls and corners base L-6, terrace stairs base L-7, road deck L (144, 150, 156, 162, 168, and
140 for the forecourt slabs on the pad), wall-top stairs base lower L+2. The flat's street, painted as two
identical layers on the file (`Layer 2 copy 3` and `copy 4`), is laid as the 30 road pieces of `STREET_PIECES`
checked against that paint: straights, corners and two T's at deck 140. Every other lot stands on its own
ground, the way Urugarth's and Himbar's tables do, with three seats set by the owner's look at the town on
15 December 2026: the bone piles sit one course over their ground (a pile stands on the ground, not in it),
the well drops one course into its terrace (its own grass floor is its course 1) and the hold mouth on the top
terrace rises one course over it (its cobble floor is its course 0). The mound's rock is `ArdaMap.carnMound`,
whose steps this table's widened walls were planned on. Each piece's box is the template's own turned size.
The pass reads the table in its own order - the streets first, by rank, so junctions lie over the straight
runs they meet, and then the rest in the file's own layer order, so a stair or a wall lies over what the file
draws under it.
"""
import pathlib
import re
import sys

import numpy as np
from PIL import Image
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_balchorth_snap as snap  # noqa: E402
import carn_mound_wall_circuit as plan  # noqa: E402
import grab_build as gb  # noqa: E402

PSD = ROOT / "docs/images/carn-dum-balchorth-true-size.psd"
TILES = ROOT / "docs/images/carn-dum-tiles"
TEMPLATES = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
OUT = ROOT / "src/main/java/com/greatorator/tolkienmobs/faction/CarnBalchorth.java"
ID = "tolkienmobs:carndum/"
SCALE = snap.SCALE

PLAN = re.compile(r"^[wcst]\d\d ")
KIND_NAMES = {"carn_brazier_post": "brazier post", "carn_banner_post": "banner post",
              "carn_bone_pile": "bone pile"}
SKIP = ("00 the shelf, 3 pixels a block",)
# The owner's painted flat street: two layers holding the same picture, not pieces.
PAINT_LAYERS = ("Layer 2 copy 3", "Layer 2 copy 4")
# The flat's street tiled from `carn_road_straight` (10 x 16 at NONE), `carn_road_corner` (10 x 10; NONE joins
# north and west, CLOCKWISE_90 north and east, CLOCKWISE_180 south and east, COUNTERCLOCKWISE_90 south and west)
# and `carn_road_t` (16 x 16; NONE is the straight north-south run with a 6-block stub east, CLOCKWISE_180 the same
# run with the stub west): the main west lane x 4119..4128 from the forecourt jog south to the gate jog, the east lane
# x 4143..4152 down from the forecourt, the south-east lane x 4145..4154 out to the gate, the two cross streets west
# at z -7537..-7528 and -7484..-7475 between the house rows, and the two jogs. Checked block for block against the paint.
STREET_PIECES = [
    ("carn_road_straight", 4143, -7614, "NONE"), ("carn_road_straight", 4143, -7598, "NONE"),
    ("carn_road_straight", 4143, -7582, "NONE"), ("carn_road_corner", 4143, -7566, "NONE"),
    ("carn_road_straight", 4129, -7566, "CLOCKWISE_90"), ("carn_road_corner", 4119, -7566, "CLOCKWISE_180"),
    ("carn_road_straight", 4119, -7556, "NONE"), ("carn_road_straight", 4119, -7540, "NONE"),
    ("carn_road_straight", 4119, -7524, "NONE"), ("carn_road_straight", 4119, -7508, "NONE"),
    ("carn_road_straight", 4119, -7492, "NONE"), ("carn_road_straight", 4119, -7476, "NONE"),
    ("carn_road_straight", 4119, -7460, "NONE"), ("carn_road_straight", 4119, -7444, "NONE"),
    ("carn_road_straight", 4033, -7537, "CLOCKWISE_90"), ("carn_road_straight", 4049, -7537, "CLOCKWISE_90"),
    ("carn_road_straight", 4065, -7537, "CLOCKWISE_90"), ("carn_road_straight", 4081, -7537, "CLOCKWISE_90"),
    ("carn_road_straight", 4097, -7537, "CLOCKWISE_90"), ("carn_road_t", 4113, -7540, "CLOCKWISE_180"),
    ("carn_road_straight", 4033, -7484, "CLOCKWISE_90"), ("carn_road_straight", 4049, -7484, "CLOCKWISE_90"),
    ("carn_road_straight", 4065, -7484, "CLOCKWISE_90"), ("carn_road_straight", 4081, -7484, "CLOCKWISE_90"),
    ("carn_road_straight", 4097, -7484, "CLOCKWISE_90"), ("carn_road_t", 4113, -7487, "CLOCKWISE_180"),
    ("carn_road_corner", 4119, -7434, "CLOCKWISE_90"), ("carn_road_straight", 4129, -7434, "CLOCKWISE_90"),
    ("carn_road_corner", 4145, -7434, "COUNTERCLOCKWISE_90"), ("carn_road_straight", 4145, -7424, "NONE"),
]
GROUND = None
PIL_PLAN = 4  # the old full-canvas pieces are drawn 4 pixels up from the padded shelf's top

TURNS = ["NONE", "CLOCKWISE_90", "CLOCKWISE_180", "COUNTERCLOCKWISE_90"]
PIL_TURN = {None: "NONE", Image.ROTATE_270: "CLOCKWISE_90", Image.ROTATE_180: "CLOCKWISE_180",
            Image.ROTATE_90: "COUNTERCLOCKWISE_90"}
# The height rule of the mound plan: the terrace level L of each step's first row, and the row of each front.
TERRACE = [(-7619, -7593, 144), (-7592, -7566, 150), (-7565, -7539, 156), (-7538, -7512, 162),
           (-7511, -7477, 168)]
FRONT_LEVEL = {-7592: 150, -7565: 156, -7538: 162, -7511: 168}
PAD = 140
IRON = ("carn_road_straight_iron", "carn_road_corner_iron", "carn_road_t_iron", "carn_road_arch_point_iron")
SLABS = ("carn_road_straight", "carn_road_corner")
MOUND_STREET = IRON + SLABS
PLAN_STEM = {
    "carn_terrace_wall": "carn_terrace_wall",
    "carn_terrace_corner": "carn_terrace_corner",
    "carn_terrace_stair": "carn_terrace_stair",
    "wall_top_stair": "carn_wall_top_stair",
}


def plain(art):
    """The art with see-through pixels made black."""
    a = art.convert("RGBA")
    px = a.load()
    for y in range(a.height):
        for x in range(a.width):
            if px[x, y][3] == 0:
                px[x, y] = (0, 0, 0, 0)
    return a


def sig(art):
    return (art.size, art.tobytes())


def turned(art, turn):
    return {"NONE": art, "CLOCKWISE_90": art.transpose(Image.ROTATE_270),
            "CLOCKWISE_180": art.transpose(Image.ROTATE_180),
            "COUNTERCLOCKWISE_90": art.transpose(Image.ROTATE_90)}[turn]


def footprint(turn, size):
    """The (wide, deep) footprint in blocks of a template of size [x, y, z] at a turn."""
    return (size[2], size[0]) if turn in ("CLOCKWISE_90", "COUNTERCLOCKWISE_90") else (size[0], size[2])


def terrace_of(z):
    """The level of the mound's ground at a row, or None north of the mound's first platform."""
    if z < TERRACE[0][0]:
        return PAD
    for north, south, level in TERRACE:
        if north <= z <= south:
            return level
    return None


def load():
    """The kit: templates with their sizes, and the plan icons that match them, with every turn."""
    sizes = {}
    for path in sorted(TEMPLATES.glob("*.nbt")):
        root = gb.read_nbt(path.read_bytes())
        sizes[path.stem] = [int(v) for v in root["size"]]
    tiles, known = {}, {}
    for path in sorted(TILES.glob("*.png")):
        stem = path.stem
        art = plain(Image.open(path).convert("RGBA"))
        tiles[stem] = art
        size = sizes.get(stem)
        if size is None:
            continue
        if art.width % SCALE or art.height % SCALE:
            continue
        if (art.width // SCALE, art.height // SCALE) != (size[0], size[2]):
            print("icon %s is %dx%d blocks, template is %dx%d: not used" % (
                stem, art.width // SCALE, art.height // SCALE, size[0], size[2]))
            continue
        known[stem] = size
    exact = {}
    for stem in known:
        for turn in TURNS:
            exact.setdefault(sig(plain(turned(tiles[stem], turn))), []).append((stem, turn))
    return sizes, tiles, known, exact


def snapped(px0, py0):
    dx, dy = snap.snap_delta(px0, py0)
    return round(snap.blk_x(px0 + dx)), round(snap.blk_z(py0 + dy)), (dx, dy)


def tight(layer):
    """The layer's visible picture, trimmed to its pixels, and the absolute pixel of its west and north corner."""
    art = layer.composite()
    if art is None:
        return None, None, None
    a = np.array(art.convert("RGBA"))
    ys, xs = np.nonzero(a[:, :, 3] > 0)
    if len(xs) == 0:
        return None, None, None
    crop = plain(Image.fromarray(a[ys.min():ys.max() + 1, xs.min():xs.max() + 1]))
    return crop, layer.left + int(xs.min()), layer.top + int(ys.min())


def bands(mask):
    """The runs of True along a one-dimensional mask, as (start, end) pairs."""
    out, start = [], None
    for i, on in enumerate(mask):
        if on and start is None:
            start = i
        if not on and start is not None:
            out.append((start, i - 1))
            start = None
    if start is not None:
        out.append((start, len(mask) - 1))
    return out


def fit_at(view, a):
    """The share of live pixels two same-sized pictures agree on, at offsets of one pixel either way."""
    h, w = a.shape[:2]
    best = 0.0
    for sy in (-1, 0, 1):
        for sx in (-1, 0, 1):
            ay0, ay1 = max(0, sy), min(h, h + sy)
            ax0, ax1 = max(0, sx), min(w, w + sx)
            vy0, vy1 = max(0, -sy), min(h, h - sy)
            vx0, vx1 = max(0, -sx), min(w, w - sx)
            part = a[ay0:ay1, ax0:ax1]
            other = view[vy0:vy1, vx0:vx1]
            live = (part[:, :, 3] > 0) | (other[:, :, 3] > 0)
            if live.sum() == 0:
                continue
            same = float((np.abs(other[:, :, :3] - part[:, :, :3]).max(axis=2) <= 6)[live].mean())
            best = max(best, same)
    return best


def match_best(art, tiles, known):
    """The template and turn whose icon best fits the art, for a copy that is not pixel for pixel the icon.
    <p>
    The copy is tried at offsets of one pixel either way, because a layer the owner dragged by hand can sit
    one pixel off the file's grid: the fit is read over the overlap, and the position is snapped afterwards.
    A copy the owner mirrored is not a picture any turn can make; it answers (score, stem, turn, True) with
    the best plain turn of its template, and the caller decides whether the mirror is close enough to lay it.
    """
    a = np.array(art).astype(np.int16)
    best = (0.0, None, None, False)
    for stem, size in known.items():
        plain_best = (0.0, None)
        for turn in TURNS:
            view = np.array(turned(tiles[stem], turn)).astype(np.int16)
            if view.shape[:2] != a.shape[:2]:
                continue
            same = fit_at(view, a)
            if same > plain_best[0]:
                plain_best = (same, turn)
            if same > best[0]:
                best = (same, stem, turn, False)
        # A mirrored copy: flip the screenshot's own side of the picture, then read the plain turns.
        for flip in (Image.FLIP_LEFT_RIGHT, Image.FLIP_TOP_BOTTOM):
            mirror = plain(tiles[stem].transpose(flip))
            for turn in TURNS:
                view = np.array(turned(mirror, turn)).astype(np.int16)
                if view.shape[:2] != a.shape[:2]:
                    continue
                same = fit_at(view, a)
                if same >= 0.95 and same > best[0] + 1e-9:
                    best = (same, stem, plain_best[1], True)
    return best


def band_turn(band, stem, tiles):
    """The turn and pixel offset at which a whole icon of one stem fits into a cropped copy of it."""
    b = np.array(band).astype(np.int16)
    best = (999.0, None)
    for turn in TURNS:
        view = np.array(turned(tiles[stem], turn)).astype(np.int16)
        h = min(b.shape[0], view.shape[0])
        w = min(b.shape[1], view.shape[1])
        for dy in range(0, view.shape[0] - h + 1):
            for dx in range(0, view.shape[1] - w + 1):
                part = b[:h, :w]
                sub = view[dy:dy + h, dx:dx + w]
                live = part[:, :, 3] > 200
                both = live & (sub[:, :, 3] > 200)
                if both.sum() < live.sum() * 0.9:
                    continue
                diff = float(np.abs(sub[:, :, :3] - part[:, :, :3]).max(axis=2)[both].mean())
                if diff < best[0]:
                    best = (diff, turn)
    return best


def shape(stem, turn, sizes, shapes):
    """The columns a template covers at a turn, as (dx, dz) offsets from its west and north corner."""
    key = (stem, turn)
    if key not in shapes:
        root = gb.read_nbt((TEMPLATES / (stem + ".nbt")).read_bytes())
        sx, _, sz = sizes[stem]
        cells = set()
        for b in root["blocks"]:
            tx, _, tz = (int(v) for v in b["pos"])
            if turn == "NONE":
                rx, rz = tx, tz
            elif turn == "CLOCKWISE_90":
                rx, rz = sz - 1 - tz, tx
            elif turn == "CLOCKWISE_180":
                rx, rz = sx - 1 - tx, sz - 1 - tz
            else:
                rx, rz = tz, sx - 1 - tx
            cells.add((rx, rz))
        shapes[key] = sorted(cells)
    return shapes[key]


def check_paint(name, art, px0, py0, seen, sizes):
    """Checks `STREET_PIECES` against the owner's painted street, block for block.
    <p>
    The paint is two identical layers, three pixels a block on the file's own grid. Each of its road strips is drawn as a
    dark edge block, an empty block, six fill blocks, an empty block and a dark edge block, so a block a piece covers
    must hold paint or be one of those empty blocks between two painted ones; every block the paint fills by six of its
    nine pixels or more must be covered by a piece; the thin fringe of a pixel row either side of the paint's own
    edges (five pixels or fewer) is noted, not a fault. The second layer must hold the first layer's exact picture.
    """
    key = (art.size, art.tobytes(), px0, py0)
    if name == PAINT_LAYERS[1]:
        if seen.get("paint") != key:
            raise SystemExit("%s does not match %s: the two road layers differ" % (name, PAINT_LAYERS[0]))
        return
    seen["paint"] = key
    shapes = seen.setdefault("shapes", {})
    alpha = np.array(art.convert("RGBA"))[:, :, 3] > 0

    def cover(bx, bz):
        lx, ly = 3 * bx + snap.X_OFF - px0, 3 * bz + snap.Z_OFF - py0
        x0, y0 = max(0, lx), max(0, ly)
        x1, y1 = min(art.width, lx + 3), min(art.height, ly + 3)
        if x0 >= x1 or y0 >= y1:
            return 0.0
        return float(alpha[y0:y1, x0:x1].sum()) / 9.0

    covered = set()
    gaps = 0
    for stem, x, z, turn in STREET_PIECES:
        for rx, rz in shape(stem, turn, sizes, shapes):
            bx, bz = x + rx, z + rz
            if cover(bx, bz) <= 0:
                gap = ((cover(bx - 1, bz) > 0 and cover(bx + 1, bz) > 0)
                       or (cover(bx, bz - 1) > 0 and cover(bx, bz + 1) > 0))
                if not gap:
                    raise SystemExit("street piece %s at %d,%d sticks out of the paint at %d,%d" % (
                        stem, x, z, bx, bz))
                gaps += 1
            covered.add((bx, bz))
    first_x = (px0 - snap.X_OFF) // 3 - 1
    first_z = (py0 - snap.Z_OFF) // 3 - 1
    last_x = (px0 + art.width - snap.X_OFF) // 3 + 1
    last_z = (py0 + art.height - snap.Z_OFF) // 3 + 1
    fringe = 0
    for bx in range(first_x, last_x + 1):
        for bz in range(first_z, last_z + 1):
            f = cover(bx, bz)
            if f >= 0.6 and (bx, bz) not in covered:
                raise SystemExit("%s: the paint fills block %d,%d and no street piece covers it" % (name, bx, bz))
            if f > 0 and (bx, bz) not in covered:
                fringe += 1
    print("  flat street: %d pieces tile the paint (%d empty gap blocks inside them); %d one-pixel fringe blocks lie off the tiles" % (
        len(STREET_PIECES), gaps, fringe))


def read_lots():
    sizes, tiles, known, exact = load()
    doc = PSDImage.open(PSD)
    layers = list(doc)
    paint = {}
    circuit = {}
    for piece in plan.circuit():
        kind, x0, x1, z0, z1, y0, y1, _ = piece
        stem = {"wall": "carn_terrace_wall", "owall": "carn_terrace_wall", "corner": "carn_terrace_corner",
                "tstair": "carn_terrace_stair", "entry": "carn_terrace_stair",
                "wstair": "carn_wall_top_stair"}[kind]
        circuit[(stem, x0, z0)] = piece
    lots = []
    notes = []
    for index, layer in enumerate(layers):
        name = layer.name
        if name in SKIP:
            continue
        art, px0, py0 = tight(layer)
        if art is None:
            continue
        if name in PAINT_LAYERS:
            check_paint(name, art, px0, py0, paint, sizes)
            if name == PAINT_LAYERS[0]:
                for seq, (stem, x, z, turn) in enumerate(STREET_PIECES):
                    lots.append({"seq": (index, seq), "layer": name, "stem": stem, "west": x, "north": z,
                                 "turn": turn, "base": PAD, "lift": 0, "street": True,
                                 "what": "flat street deck %d" % PAD})
            continue
        is_plan = bool(PLAN.match(name))
        is_old = index <= 74 and not is_plan
        sub = []

        def add(seq, stem, x, z, turn, base, what, lift=0, street=False):
            sub.append({"seq": (index, seq), "layer": name, "stem": stem, "west": x, "north": z,
                        "turn": turn, "base": base, "lift": lift, "street": street, "what": what})

        if is_plan:
            stem = None
            for token, mapped in PLAN_STEM.items():
                if token in name:
                    stem = mapped
                    break
            if stem is None:
                raise SystemExit("plan layer %s names no known template" % name)
            x, z, _ = snapped(px0, py0)
            if stem == "carn_wall_top_stair":
                if art.size != (3, 15):
                    raise SystemExit("%s: art %s is not 1 x 5 blocks" % (name, art.size))
                turn = "NONE"
            else:
                fits = [(s, t) for s, t in exact.get(sig(art), []) if s == stem]
                if not fits:
                    raise SystemExit("%s: picture matches no turn of %s" % (name, stem))
                turn = "NONE" if any(t == "NONE" for _, t in fits) else fits[0][1]
            piece = circuit.get((stem, x, z))
            if piece is not None:
                base = piece[5]
                what = "plan %s" % piece[0]
            elif stem == "carn_terrace_wall" and art.size[0] > art.size[1]:
                front = z + 3
                if front not in FRONT_LEVEL:
                    raise SystemExit("%s: wall at %d,%d is on no front" % (name, x, z))
                base = FRONT_LEVEL[front] - 6
                what = "wall on front L %d" % FRONT_LEVEL[front]
                notes.append("%s stands at %d,%d, not on the plan's own list: base %d" % (name, x, z, base))
            elif stem == "carn_terrace_stair" and (z + 9) in FRONT_LEVEL:
                base = FRONT_LEVEL[z + 9] - 7
                what = "stair on front L %d" % FRONT_LEVEL[z + 9]
                notes.append("%s stands at %d,%d, not on the plan's own list: base %d" % (name, x, z, base))
            else:
                raise SystemExit("%s: plan layer at %d,%d is on no piece of the circuit" % (name, x, z))
            add(0, stem, x, z, turn, base, what)
        elif is_old and name in ("carn_road_arch_point", "carn_siege_tower", "carn_trebuchet"):
            # One layer holding a row of copies of one icon: split it on its empty rows or columns.
            a = np.array(art.convert("RGBA"))
            stem = name
            if stem == "carn_road_arch_point":
                runs = [(b0, b1, 0, a.shape[1] - 1) for b0, b1 in bands(a[:, :, 3].max(axis=1) > 0)]
            else:
                runs = [(0, a.shape[0] - 1, b0, b1) for b0, b1 in bands(a[:, :, 3].max(axis=0) > 0)]
            for seq, (r0, r1, c0, c1) in enumerate(runs):
                cut = a[r0:r1 + 1, c0:c1 + 1]
                ys, xs = np.nonzero(cut[:, :, 3] > 0)
                piece_art = plain(Image.fromarray(cut[ys.min():ys.max() + 1, xs.min():xs.max() + 1]))
                x, z, _ = snapped(px0 + c0 + int(xs.min()), py0 + r0 + int(ys.min()))
                fits = [t for s, t in exact.get(sig(piece_art), []) if s == stem]
                if fits:
                    turn = "NONE" if "NONE" in fits else fits[0]
                else:
                    diff, turn = band_turn(piece_art, stem, tiles)
                    if turn is None or diff > 4:
                        raise SystemExit("%s band %d (at %d,%d) fits no turn of %s" % (
                            name, seq, x, z, stem))
                add(seq, stem, x, z, turn, GROUND, "row piece %d of %d" % (seq + 1, len(runs)))
        else:
            fits = exact.get(sig(art), [])
            fits = [(s, t) for s, t in fits if s in known]
            if fits:
                # Three tiles hold one picture - the banner, the brazier post and the dragon banner - so a tie
                # goes to the piece the layer is named for, then to the brazier post, then to the plain turn.
                def tie(pair):
                    stem0, turn0 = pair
                    named = stem0 in name or KIND_NAMES.get(stem0, "\0") in name
                    return (0 if named else 1, 0 if stem0 == "carn_brazier_post" else 1,
                            0 if turn0 == "NONE" else 1)

                stem, turn = sorted(fits, key=tie)[0]
                score = 1.0
            else:
                score, stem, turn, mirrored = match_best(art, tiles, known)
                if stem is None or score < 0.90:
                    raise SystemExit("layer %d %s: no icon fits it (best %.2f)" % (index, name, score))
                if mirrored:
                    notes.append("%s is a mirror of %s: laid at its plain turn %s" % (name, stem, turn))
                else:
                    notes.append("%s fits %s at %.0f%%" % (name, stem, score * 100))
            x, z, _ = snapped(px0, py0)
            wide, deep = footprint(turn, sizes[stem])
            if (art.size[0] // SCALE, art.size[1] // SCALE) != (wide, deep):
                raise SystemExit("%s: art %s blocks is not %s's %dx%d footprint" % (
                    name, (art.size[0] / SCALE, art.size[1] / SCALE), stem, wide, deep))
            base, what, lift = GROUND, "ground", 0
            if stem == "carn_bone_pile":
                lift, what = 1, "ground, one course up (the pile sits on the ground)"
            elif stem == "carn_town_well":
                level = terrace_of(z)
                if level is None or level == PAD or terrace_of(z + deep - 1) != level:
                    raise SystemExit("%s: the well at %d,%d is on no one terrace" % (name, x, z))
                base, what = level - 1, "well on terrace L %d, one course down" % level
                notes.append("%s at %d,%d: base %d (terrace L %d less one)" % (name, x, z, base, level))
            elif stem == "carn_hold_mouth":
                level = terrace_of(z)
                if level is None or level == PAD or terrace_of(z + deep - 1) != level:
                    raise SystemExit("%s: the hold mouth at %d,%d is on no one terrace" % (name, x, z))
                base, what = level + 1, "hold mouth on terrace L %d, one course up" % level
                notes.append("%s at %d,%d: base %d (terrace L %d plus one)" % (name, x, z, base, level))
            elif stem in IRON:
                levels = [terrace_of(row) for row in range(z, z + deep)]
                if None in levels or len(set(levels)) != 1 or levels[0] == PAD:
                    raise SystemExit("%s at %d,%d spans terraces %s" % (name, x, z, levels))
                base, what = levels[0], "street deck L %d" % levels[0]
            elif stem in SLABS:
                if index > 74 or x < 4143 or x + wide - 1 > 4207 or z < -7638 or z + deep - 1 > -7613:
                    raise SystemExit("%s at %d,%d is not one of the forecourt slabs" % (name, x, z))
                base, what = PAD, "forecourt deck %d" % PAD
            add(0, stem, x, z, turn, base, what, lift)
        if not sub:
            raise SystemExit("layer %d %s made no lot" % (index, name))
        lots.extend(sub)
    return lots, sizes, notes


def rank(stem):
    if stem.startswith("carn_road_straight"):
        return 0
    if stem.startswith("carn_road_corner"):
        return 1
    if stem.startswith("carn_road_t"):
        return 2
    if stem.startswith("carn_road_arch") or stem.startswith("carn_road_cross"):
        return 5
    return 99


def order(lots):
    return sorted(lots, key=lambda lot: (rank(lot["stem"]) if lot.get("street") else 99, lot["seq"]))


def main(check_only):
    lots, sizes, notes = read_lots()
    lots = order(lots)
    problems = 0
    print("%d lots" % len(lots))
    for note in notes:
        print("  note: %s" % note)
    counts = {}
    boxes = []
    for lot in lots:
        counts[lot["stem"]] = counts.get(lot["stem"], 0) + 1
        wide, deep = footprint(lot["turn"], sizes[lot["stem"]])
        lot["box"] = (lot["west"], lot["north"], lot["west"] + wide - 1, lot["north"] + deep - 1)
        boxes.append(lot)
        base = "ground" if lot["base"] is GROUND else str(lot["base"])
        if lot["lift"]:
            base += "%+d" % lot["lift"]
        print("  %-26s %5d,%-6d %-18s %-6s %s" % (lot["stem"], lot["west"], lot["north"], lot["turn"], base, lot["layer"]))
    print("counts:")
    for stem, count in sorted(counts.items(), key=lambda kv: (-kv[1], kv[0])):
        print("  %3d  %s  (%d x %d x %d)" % (count, stem, *sizes[stem]))
    # Overlaps: the drawing overlaps its own copies on purpose. Say which pairs do, and fail on a template
    # the kit does not hold.
    pairs = {}
    for i, a in enumerate(boxes):
        for b in boxes[i + 1:]:
            if a["box"][0] <= b["box"][2] and b["box"][0] <= a["box"][2] and a["box"][1] <= b["box"][3] and b["box"][1] <= a["box"][3]:
                key = tuple(sorted((a["stem"], b["stem"])))
                pairs[key] = pairs.get(key, 0) + 1
    print("overlapping pairs:")
    for key, count in sorted(pairs.items()):
        print("  %3d  %s + %s" % (count, key[0], key[1]))
    for lot in lots:
        if lot["stem"] not in sizes:
            print("no template for %s (%s)" % (lot["stem"], lot["layer"]))
            problems += 1
    xs = [lot["west"] for lot in lots]
    zs = [lot["north"] for lot in lots]
    bases = sorted({lot["base"] for lot in lots if lot["base"] is not GROUND})
    print("west/north span x %d..%d, z %d..%d; fixed courses %s" % (min(xs), max(xs), min(zs), max(zs), bases))
    print("check: %s" % ("ok" if not problems else "%d problems" % problems))

    lines = []
    for lot in lots:
        if lot["base"] is GROUND:
            if lot["lift"]:
                lines.append('            new Lot("%s%s", %d, %d, Rotation.%s, GROUND, %d),' % (
                    ID, lot["stem"], lot["west"], lot["north"], lot["turn"], lot["lift"]))
            else:
                lines.append('            new Lot("%s%s", %d, %d, Rotation.%s),' % (
                    ID, lot["stem"], lot["west"], lot["north"], lot["turn"]))
        else:
            lines.append('            new Lot("%s%s", %d, %d, Rotation.%s, %d),' % (
                ID, lot["stem"], lot["west"], lot["north"], lot["turn"], lot["base"]))
    lines[-1] = lines[-1].rstrip(",") + ");"
    table = "\r\n".join(lines)
    if check_only:
        print("would write %d lines, the first three:" % len(lines))
        print("\r\n".join(lines[:3]))
        return 1 if problems else 0
    source = JAVA.replace("@COUNT@", str(len(lots))).replace("@TABLE@", table)
    OUT.write_bytes(source.replace("\r\n", "\n").replace("\n", "\r\n").encode("utf-8"))
    print("wrote", OUT.relative_to(ROOT))
    print("%d lines, %d bytes" % (len(lines), OUT.stat().st_size))
    return 1 if problems else 0


JAVA = '''package com.greatorator.tolkienmobs.faction;

import java.util.List;
import net.minecraft.world.level.block.Rotation;

/**
 * imlad Balchorth, piece by piece, as the owner left it in the layered file on 15 December 2026.
 * <p>
 * The layout is the finished layered file, {@code docs/images/carn-dum-balchorth-true-size.psd}: the old card's
 * pieces on the flat, the flat's own street (painted on the file as two layers and tiled here as road pieces),
 * the forecourt slabs, and the mound town on the wall plan of {@code tools/carn_mound_wall_circuit.py}.
 * {@code tools/carn_balchorth_java.py} reads every piece layer of it, names the piece and its turn by its icon,
 * snaps loose pieces to the block grid, and writes this table.
 * <p>
 * A lot is the block of the piece's west and north corner, the turn it takes there, the course its lowest layer
 * stands on and the courses it is lifted by: the mound's walls, stairs and streets stand at fixed heights from the
 * plan's rule - ring walls base L-6, terrace stairs base L-7, road deck L, wall-top stairs base lower L+2 - and the
 * flat's street and the forecourt slabs at 140; every other piece stands on its own ground
 * ({@link CarnBalchorth#GROUND}), the way Urugarth's and Himbar's tables do. Three seats are set from the owner's
 * look at the town: the bone piles stand one course over their ground (a pile sits on the ground, not in it), the
 * well drops one course into its terrace, and the hold mouth on the top terrace rises one course over it.
 * <p>
 * The table is in the order the pass lays it: the streets first, by rank, so a junction lies over the
 * straight runs it meets, and then the rest in the file's own layer order, so a stair or a wall lies over what
 * the file draws under it.
 */
public final class CarnBalchorth {

    /** A piece that stands on the ground under it rather than at a written course. */
    public static final int GROUND = Integer.MIN_VALUE;

    /**
     * One piece of Balchorth: its template, the west and north block of its box, its turn, the course its lowest
     * layer stands on - {@link #GROUND} for a piece seated on its own ground - and the courses it is lifted by.
     */
    public record Lot(String structure, int west, int north, Rotation turn, int base, int lift) {
        /** A piece on its own ground at its own course. */
        public Lot(String structure, int west, int north, Rotation turn) {
            this(structure, west, north, turn, GROUND, 0);
        }

        /** A piece at a written course. */
        public Lot(String structure, int west, int north, Rotation turn, int base) {
            this(structure, west, north, turn, base, 0);
        }
    }

    /** Balchorth's @COUNT@ pieces, streets first by rank and the rest in the file's order. */
    public static final List<Lot> LOTS = List.of(
@TABLE@

    private CarnBalchorth() {}
}
'''


if __name__ == "__main__":
    sys.exit(main("--check" in sys.argv))
