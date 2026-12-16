#!/usr/bin/env python3
"""Snaps the owner's new imlad Balchorth pieces to the block grid, names each by its icon, and adds the first terrace's decor.

    python tools/carn_balchorth_snap.py [--dry-run]

The owner placed his roads, huts, spires, rosettes and forecourt slabs on
`docs/images/carn-dum-balchorth-true-size.psd` by hand on 15 December 2026. Many of them sit one or two
pixels off the file's 3-pixel grid (a block is 3 px; a block's left edge is at 1 mod 3 and its top edge
at 0 mod 3), so each moves by -1, 0 or +1 px to the nearest whole block. Nothing is moved by more.

Every loose piece is named by its icon, old name dropped, so the layer list reads as what it is:
`road straight 6x16 4200,-7619`, `road corner 6x6 4200,-7607`, `road t 12x12 4185,-7538`,
`road arch 12x2 4197,-7617`, `hut 13x14 4161,-7565`, `spire 7x7 4168,-7548`,
`rosette 9x9 4159,-7511`, `paving slab 16x10 4166,-7638`. A piece is matched to the plan icons in
`docs/images/carn-dum-tiles/` (`carn_road_*_iron.png`, `carn_town_hut.png`, `carn_plaza_spire.png` and
the rest); the rosette and the slabs match no tile and are named by their size.

The first terrace (level 144, the gate court) gets nine see-through layers above the rest: a well east
of the gate lane, two banner posts flanking the lane, four brazier posts (two at the gate shoulders, two
flanking the entry stair s01), and two bone piles along the front wall between the stair and the lane. Each is placed clear of every
road, wall and stair, and each is one layer named the same way: `well 12x14 4211,-7613`,
`banner post 3x3 4196,-7613`, `brazier post 1x1 4198,-7619`, `bone pile 3x2 4197,-7600`.

A copy of the file as it was goes into `.build/backup-<date>-psd/` before anything is written. The tool
saves to a temp file, reads it back and checks every layer's name, place, pixels and mask and the merged
picture before it replaces the file. A second run finds the pieces snapped, named and the decor in
place, and writes the same file. Nothing here is placed in a world.
"""
import argparse
import datetime
import os
import pathlib
import re
import shutil
import sys

from PIL import Image, ImageChops
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
PSD = ROOT / "docs/images/carn-dum-balchorth-true-size.psd"
TILES = ROOT / "docs/images/carn-dum-tiles"
BACKUPS = ROOT / ".build"

# The file's own grid: three pixels a block, north up. left = 3x - 11894, top = 468 + 3(z + 7622)
# (carn_balchorth_shelf: LEFT 76, TOP 84 for x 3,990 and z -7,750, cropped to this canvas).
SCALE = 3
X_OFF = -11894
Z_OFF = 468 + 7622 * 3

# The wall plan layers from tools/carn_mound_wall_psd.py (and the copies the owner made of two of them).
PLAN = re.compile(r"^[wcst]\d\d ")

# Friendly names for the icons the owner uses, from the tile named.
KINDS = {
    "carn_road_straight_iron": "road straight",
    "carn_road_corner_iron": "road corner",
    "carn_road_cross_iron": "road cross",
    "carn_road_t_iron": "road t",
    "carn_road_steps_iron": "road steps",
    "carn_road_arch_point_iron": "road arch",
    "carn_town_hut": "hut",
    "carn_plaza_spire": "spire",
    "carn_town_well": "well",
    "carn_banner_post": "banner post",
    "carn_brazier_post": "brazier post",
    "carn_bone_pile": "bone pile",
    "carn_banner": "banner",
    "carn_dragon_banner": "dragon banner",
}

# Art the owner drew that matches no tile: name by what it is and its size in pixels.
CUSTOM = {
    (27, 27): "rosette",        # the round 9x9 tiles beside the hall
    (30, 30): "paving slab",    # the 10x10 forecourt slabs
    (48, 30): "paving slab",    # the 16x10 forecourt slabs
    (30, 48): "paving slab",    # the 10x16 forecourt slab
}

# The 30 small layers of the owner's original 72 (backup of 15 December 2026 16:47). Not pieces to snap.
ORIGINAL_SMALL = {
    "Layer 4", "Layer 4 copy", "Layer 4 copy 2", "Layer 4 copy 3", "Layer 4 copy 4", "Layer 4 copy 5",
    "Layer 4 copy 6", "Layer 5", "Layer 5 copy", "Layer 5 copy 2", "Layer 5 copy 3", "carn_gate_green",
    "carn_plaza_spire", "carn_plaza_spire copy", "carn_plaza_spire copy 2",
    "d03 carn_brazier_post 4123,-7533", "d03 carn_brazier_post 4123,-7533 copy",
    "d03 carn_brazier_post 4123,-7533 copy 2", "d03 carn_brazier_post 4123,-7533 copy 3",
    "d03 carn_brazier_post 4123,-7533 copy 4", "d03 carn_brazier_post 4123,-7533 copy 5",
    "d03 carn_brazier_post 4123,-7533 copy 6", "d03 carn_brazier_post 4123,-7533 copy 7",
    "d03 carn_brazier_post 4123,-7533 copy 8",
    "d12 carn_bone_pile 4155,-7452", "d12 carn_bone_pile 4155,-7452 copy",
    "d12 carn_bone_pile 4155,-7452 copy 2", "d12 carn_bone_pile 4155,-7452 copy 3",
    "d12 carn_bone_pile 4155,-7452 copy 4", "d12 carn_bone_pile 4155,-7452 copy 5",
}

# The first terrace's decor: (tile, west block, north block). All on the gate court, clear of roads and walls.
DECOR = [
    ("carn_brazier_post", 4198, -7619),   # gate shoulder, west of the entry stair
    ("carn_brazier_post", 4207, -7619),   # gate shoulder, east of the entry stair
    ("carn_banner_post", 4196, -7613),    # flanking the gate lane, west
    ("carn_banner_post", 4207, -7613),    # flanking the gate lane, east
    ("carn_brazier_post", 4174, -7600),   # flanking the stair s01, west
    ("carn_brazier_post", 4184, -7600),   # flanking the stair s01, east
    ("carn_town_well", 4211, -7613),      # the well, east of the gate lane
    ("carn_bone_pile", 4190, -7600),      # along the front wall, between stair s01 and the lane
    ("carn_bone_pile", 4197, -7600),
]


def px(x, z):
    return SCALE * x + X_OFF, SCALE * z + Z_OFF


def blk_x(left):
    return (left - X_OFF) / SCALE


def blk_z(top):
    return (top - Z_OFF) / SCALE


def snap_delta(left, top):
    """Pixels to the nearest block: left edges are at 1 mod 3, top edges at 0 mod 3."""
    return {0: 1, 1: 0, 2: -1}[left % SCALE], {0: 0, 1: -1, 2: 1}[top % SCALE]


_tiles = {}


def tile(stem):
    if stem not in _tiles:
        _tiles[stem] = Image.open(TILES / (stem + ".png")).convert("RGBA")
    return _tiles[stem]


def sig(art):
    return (art.size, art.tobytes())


def plain(art):
    """The art with see-through pixels made black: pasting an icon into the PSD can leave white under alpha 0."""
    art = art.convert("RGBA")
    pixels = art.load()
    for y in range(art.height):
        for x in range(art.width):
            if pixels[x, y][3] == 0:
                pixels[x, y] = (0, 0, 0, 0)
    return art


def classify(art):
    """What icon this art is: its friendly kind, or None when no tile matches and the size is not known."""
    key = sig(plain(art))
    for stem in sorted(KINDS):
        base = plain(tile(stem))
        for turned in (base, base.transpose(Image.ROTATE_90), base.transpose(Image.ROTATE_180),
                       base.transpose(Image.ROTATE_270)):
            if sig(turned) == key:
                return KINDS[stem]
    return CUSTOM.get(art.size)


def piece_name(kind, width_px, height_px, x, z):
    return "%s %dx%d %d,%d" % (kind, width_px // SCALE, height_px // SCALE, x, z)


def decor_layers():
    """(name, picture, left, top, x0, z0, x1, z1) for each decor piece, on the grid."""
    out = []
    for stem, x, z in DECOR:
        art = tile(stem)
        left, top = px(x, z)
        w, h = art.width // SCALE, art.height // SCALE
        name = piece_name(KINDS[stem], art.width, art.height, x, z)
        out.append((name, art, left, top, x, z, x + w, z + h))
    return out


def snapshot(layer):
    """What must stay the same for a layer: name, box, picture, mask."""
    art = layer.composite()
    mask = layer.mask
    return (layer.name, tuple(layer.bbox),
            None if art is None else sig(art),
            None if mask is None else (tuple(mask.bbox), mask.topil().tobytes()))


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--dry-run", action="store_true", help="print the plan and touch nothing")
    args = parser.parse_args()

    doc = PSDImage.open(PSD)
    before_layers = list(doc)  # bottom to top, the file's own order
    size = doc.size
    decor = decor_layers()
    decor_names = {row[0] for row in decor}
    old_decor = [layer for layer in before_layers if layer.name in decor_names]
    kept = [layer for layer in before_layers if layer.name not in decor_names]

    # The owner's loose pieces: small, not a plan layer, not one of the original 72's small layers.
    pieces = []
    for layer in kept:
        w, h = layer.width, layer.height
        if layer.is_group() or PLAN.match(layer.name) or layer.name in ORIGINAL_SMALL:
            continue
        if w > 60 or h > 60:
            continue
        art = layer.composite()
        if art is None:
            print("layer %s has no pixels" % layer.name)
            return 1
        kind = classify(art)
        if kind is None:
            print("piece %s (%dx%d px at %s) matches no icon and no known size: refused" % (
                layer.name, w, h, tuple(layer.bbox)))
            return 1
        if layer.mask is not None:
            print("piece %s has a mask: refused" % layer.name)
            return 1
        dx, dy = snap_delta(layer.left, layer.top)
        x, z = round(blk_x(layer.left + dx)), round(blk_z(layer.top + dy))
        pieces.append({
            "layer": layer, "old": layer.name, "dx": dx, "dy": dy, "kind": kind, "art": art,
            "left": layer.left + dx, "top": layer.top + dy, "x": x, "z": z,
            "name": piece_name(kind, w, h, x, z),
        })

    moved = [p for p in pieces if p["dx"] or p["dy"]]
    renamed = [p for p in pieces if p["old"] != p["name"]]
    print("pieces: %d; off grid: %d; to rename: %d" % (len(pieces), len(moved), len(renamed)))
    for p in pieces:
        flag = "moved %+d,%+d" % (p["dx"], p["dy"]) if (p["dx"] or p["dy"]) else "on grid"
        print("  %-24s -> %-34s %s" % (p["old"][:24], p["name"], flag))

    # The decor must stand clear of every road, wall, stair and building in the file.
    others = []
    for layer in kept:
        if layer.name in ORIGINAL_SMALL or layer.width > 60 or layer.height > 60:
            continue
        others.append((layer.name, *layer.bbox))
    bad = 0
    for name, art, left, top, x0, z0, x1, z1 in decor:
        for other, l, t, r, b in others:
            if l < left + art.width and r > left and t < top + art.height and b > top:
                print("  decor %s overlaps %s" % (name, other))
                bad += 1
    if bad:
        print("refused: %d decor overlaps" % bad)
        return 1
    print("decor on the first terrace: %d layers%s" % (
        len(decor), " (%d already there)" % len(old_decor) if old_decor else ""))
    for row in decor:
        print("  %s" % row[0])

    if args.dry_run:
        print("dry run: the file was not touched")
        return 0

    # A copy of the file as it was, in .build next to the other backups, named from its own save time.
    stamp = datetime.datetime.fromtimestamp(PSD.stat().st_mtime).strftime("%Y-%m-%d-%H%M")
    backup_dir = BACKUPS / ("backup-%s-psd" % stamp)
    backup = backup_dir / PSD.name
    if not backup.exists():
        backup_dir.mkdir(parents=True, exist_ok=True)
        shutil.copy2(PSD, backup)
    print("backup: %s" % backup.relative_to(ROOT))

    # What the file must hold afterwards.
    expect = {}
    for layer in kept:
        expect[id(layer)] = snapshot(layer)
    for p in pieces:
        art = p["art"]
        want = (p["left"], p["top"], p["left"] + art.width, p["top"] + art.height)
        if tuple(p["layer"].bbox) != (p["layer"].left, p["layer"].top, p["layer"].left + art.width,
                                      p["layer"].top + art.height):
            print("piece %s: box %s is not its art size %s" % (p["old"], tuple(p["layer"].bbox), art.size))
            return 1
        expect[id(p["layer"])] = (p["name"], want, sig(art), None)

    # The merged picture: every kept layer at its place (a piece at its new place), then the decor on top.
    merged = Image.new("RGBA", size, (0, 0, 0, 0))
    piece_by_layer = {id(p["layer"]): p for p in pieces}
    for layer in kept:
        art = layer.composite()
        if art is None:
            continue
        p = piece_by_layer.get(id(layer))
        left, top = (p["left"], p["top"]) if p else (layer.left, layer.top)
        merged.alpha_composite(art, (left, top))
    for name, art, left, top, *_ in decor:
        merged.alpha_composite(art, (left, top))

    # Move and rename the pieces, take out our own old decor, put the decor back on top.
    for p in pieces:
        layer = p["layer"]
        if p["dx"] or p["dy"]:
            layer.offset = (p["left"], p["top"])
        if layer.name != p["name"]:
            layer.name = p["name"]
    for layer in old_decor:
        doc.remove(layer)
    for name, art, left, top, *_ in decor:
        doc.create_pixel_layer(art, name=name, top=top, left=left)

    temp = PSD.with_name(PSD.name + ".writing.psd")
    doc.save(temp)
    try:
        back = PSDImage.open(temp)
    except Exception:
        temp.unlink(missing_ok=True)
        raise
    problems = 0
    if back.size != size:
        print("read back: canvas %s, wanted %s" % (back.size, size))
        problems += 1
    if len(back) != len(kept) + len(decor):
        print("read back: %d layers, wanted %d" % (len(back), len(kept) + len(decor)))
        problems += 1
    rows = list(back)  # bottom to top
    # The first len(kept) layers are the kept ones in order; the decor follows on top.
    for layer, before in zip(rows[:len(kept)], kept):
        want = expect[id(before)]
        got = snapshot(layer)
        if got != want:
            print("layer changed: %s -> %s" % (want[0], got[0]))
            problems += 1
    for row, layer in zip(decor, rows[len(kept):]):
        name, art, left, top, *_ = row
        want_box = (left, top, left + art.width, top + art.height)
        got_art = layer.composite()
        ok = (layer.name == name and tuple(layer.bbox) == want_box and got_art is not None
              and sig(plain(got_art)) == sig(plain(art)))
        # psd-tools adds a full-white layer mask with each new pixel layer; anything else is a fault.
        if layer.mask is not None and (tuple(layer.mask.bbox) != want_box or layer.mask.topil().getextrema() != (255, 255)):
            ok = False
        if not ok:
            print("decor layer %s: got %s at %s" % (name, layer.name, tuple(layer.bbox)))
            problems += 1
    for layer in rows:
        if layer.name in decor_names:
            if layer.left % SCALE != 1 or layer.top % SCALE != 0:
                print("decor layer %s off grid at %d,%d" % (layer.name, layer.left, layer.top))
                problems += 1
    for p in pieces:
        if p["left"] % SCALE != 1 or p["top"] % SCALE != 0:
            print("piece %s off grid at %d,%d" % (p["name"], p["left"], p["top"]))
            problems += 1
    drawn = back.composite().convert("RGBA")
    box = ImageChops.difference(drawn, merged).getbbox()
    print("read back: canvas %s, %d layers (%d kept, %d decor), merged picture %s" % (
        back.size, len(back), len(kept), len(decor), "the same" if box is None else "differs at %s" % (box,)))
    if box is not None:
        problems += 1
    if problems:
        temp.unlink(missing_ok=True)
        print("refused: %d problems, the file was not touched" % problems)
        return 1
    os.replace(temp, PSD)
    print("wrote", PSD.relative_to(ROOT))
    return 0


if __name__ == "__main__":
    sys.exit(main())
