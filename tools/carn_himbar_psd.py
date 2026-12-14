#!/usr/bin/env python3
"""Finishes the owner's own Himbar file and draws it flat.

    python tools/carn_himbar_psd.py

The layout is the owner's: `docs/images/carn-dum-himbar-true-size-owner.psd` is the file he adjusted, and this
tool copies every layer of it, name and place, then puts the extra banners and bone piles on top. Nothing he
drew is dropped or moved. It writes

    docs/images/carn-dum-himbar-true-size.psd   his layers, then the extra fittings
    docs/images/carn-dum-himbar-true-size.png   the same, flat, with a caption
    docs/images/carn-dum-himbar-plan-overlay.png   every piece's box, see-through

The tool reads the file back and checks every layer's place and the merged picture before it reports success.
Nothing here is placed in a world.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_himbar_dense as dense  # noqa: E402

OWNER = ROOT / "docs/images/carn-dum-himbar-true-size-owner.psd"
OUT = ROOT / "docs/images/carn-dum-himbar-true-size.psd"
FLAT = ROOT / "docs/images/carn-dum-himbar-true-size.png"
OVERLAY = ROOT / "docs/images/carn-dum-himbar-plan-overlay.png"

X0, Z0 = dense.X0, dense.Z0
SCALE = 3
LEFT, TOP = 56, 104
# The fittings keep the colours of the world: dark wood, red cloth, pale bone.
WARM = {
    "carn_banner_post": [(158, 154, 148), (128, 122, 116), (98, 92, 86), (66, 60, 54), (40, 36, 32)],
    "carn_banner": [(232, 116, 108), (206, 74, 66), (170, 44, 40), (128, 26, 26), (86, 16, 18)],
    "carn_bone_pile": [(252, 248, 236), (234, 228, 210), (208, 200, 180), (176, 168, 148), (140, 132, 116)],
}
STREET_BOX = (70, 110, 190)
BODY_BOX = (190, 60, 50)
FITTING_BOX = (30, 128, 60)

# The extras the owner asked for after he sent his file: banners along the main street and bone piles between
# the houses. His own banners, piles, arches, spires, braziers and siege engines stay where he put them.
EXTRA_POSTS = [(4523, -7972, "on the main street, row 2"),
               (4523, -7913, "on the main street, row 4"),
               (4524, -7880, "on the main street, row 5")]
EXTRA_PILES = [(4592, -7975, "between the houses of row 2"),
               (4561, -7941, "between the houses of row 3"),
               (4576, -7882, "between the houses of row 5")]


def extras():
    """The new posts, each with its banner, and the new piles."""
    out = []
    for west, north, _ in EXTRA_POSTS:
        out.append(dense.place("carn_banner_post", west, north, 0))
        out.append(dense.place("carn_banner", west + 1, north + 1, 0))
    for west, north, _ in EXTRA_PILES:
        out.append(dense.place("carn_bone_pile", west, north, 0))
    return out


def art(piece, scale):
    """The piece's tight box at this scale, see-through, coloured by its top course as the owner's file is."""
    info = dense.PIECES[piece["name"]]
    img = Image.new("RGBA", ((piece["box"][1] - piece["box"][0] + 1) * scale,
                             (piece["box"][3] - piece["box"][2] + 1) * scale), (0, 0, 0, 0))
    paint = ImageDraw.Draw(img)
    ramp = WARM.get(piece["name"])
    low, high = info["low"], info["high"]
    for (x, z), top in piece["cols"].items():
        px, py = x * scale, z * scale
        paint.rectangle([px, py, px + scale - 1, py + scale - 1], fill=dense.shade(top, low, high, ramp))
    cols = piece["cols"]
    for (x, z) in cols:
        px, py = x * scale, z * scale
        if (x, z - 1) not in cols:
            paint.line([px, py, px + scale - 1, py], fill=(32, 42, 62, 255))
        if (x, z + 1) not in cols:
            paint.line([px, py + scale - 1, px + scale - 1, py + scale - 1], fill=(32, 42, 62, 255))
        if (x - 1, z) not in cols:
            paint.line([px, py, px, py + scale - 1], fill=(32, 42, 62, 255))
        if (x + 1, z) not in cols:
            paint.line([px + scale - 1, py, px + scale - 1, py + scale - 1], fill=(32, 42, 62, 255))
    return img


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return ImageFont.truetype(path, 13), ImageFont.truetype(path, 11)
    except OSError:
        face = ImageFont.load_default()
        return face, face


def layer_art(layer):
    """The layer's picture with its see-through part kept: an old file holds it as a layer mask."""
    img = layer.topil().convert("RGBA")
    if layer.mask is not None:
        mask = layer.mask.topil().convert("L")
        if mask.size != img.size:
            mask = mask.resize(img.size)
        img.putalpha(mask)
    return img


def owner_layers():
    """Every layer of his file, name, place and picture, bottom to top."""
    doc = PSDImage.open(OWNER)
    return doc.size, [(layer.name, tuple(layer.bbox), layer_art(layer)) for layer in doc]


def kind(name):
    if "/road_" in name:
        return "street"
    for fitting in ("banner", "bone_pile", "brazier"):
        if fitting in name:
            return "fitting"
    return "body"


def lap(a, b):
    return a[0] <= b[1] and b[0] <= a[1] and a[2] <= b[3] and b[2] <= a[3]


def main():
    size, layers = owner_layers()
    print("his file: canvas %s, %d layers" % (size, len(layers)))
    merge = Image.new("RGB", size, (250, 250, 248))
    for name, bbox, img in layers:
        if bbox == (0, 0, size[0], size[1]):
            merge.paste(img.convert("RGB"), (0, 0), img)
        else:
            merge.paste(img, (bbox[0], bbox[1]), img)

    added = []
    faults = 0
    for piece in extras():
        left = LEFT + (piece["west"] - X0) * SCALE
        top = TOP + (piece["north"] - Z0) * SCALE
        img = art(piece, SCALE)
        want = (left, left + img.size[0], top, top + img.size[1])
        for name, bbox, _ in layers:
            if bbox == (0, 0, size[0], size[1]):  # the ground layers lie under everything
                continue
            # A PSD box is left, top, right, bottom; lap() wants west, east, north, south.
            if lap(want, (bbox[0], bbox[2], bbox[1], bbox[3])):
                print("fault: %s at %d, %d meets %s" % (piece["name"], piece["west"], piece["north"], name))
                faults += 1
        off = dense.on_shelf(piece)
        if off:
            print("fault: %s at %d, %d stands off the 148 flat on %d columns"
                  % (piece["name"], piece["west"], piece["north"], off))
            faults += 1
        added.append((piece, img, left, top))
    if faults:
        print("refused: %d faults" % faults)
        return 1

    merge_added = merge.copy()
    for piece, img, left, top in added:
        merge_added.paste(img, (left, top), img)

    doc = PSDImage.new("RGB", size, color=(250, 250, 248))
    for name, bbox, img in layers:
        doc.create_pixel_layer(img, name=name, top=bbox[1], left=bbox[0])
    count = len(layers)
    names = []
    for piece, img, left, top in added:
        count += 1
        name = "%d %s %d,%d" % (count, piece["name"], piece["west"], piece["north"])
        names.append((name, piece, img, left, top))
        doc.create_pixel_layer(img, name=name, top=top, left=left)
    doc.save(OUT)
    print("wrote", OUT)

    flat = merge_added.copy()
    font, small = fonts()
    his = [name for name, bbox, img in layers if bbox != (0, 0, size[0], size[1])]
    lines = [
        "%d pieces at true size: %d from the owner's file and %d added here, on the 148 flat inside the ring wall."
        % (len(his) + len(added), len(his), len(added)),
        "His own layers stand where he put them - the T at the gate, the arches, the spires, the braziers,",
        "the siege towers and the trebuchets - and nothing of his was dropped or moved.",
        "Added here: three banner posts with a banner on each, and three bone piles.",
        "Each piece is one see-through layer, named after it with its west and north block.",
        "The ground is the save's own columns. The pieces are a plan, not anything laid.",
    ]
    d = ImageDraw.Draw(flat)
    y = TOP + (dense.Z1 - Z0 + 1) * SCALE + 12
    for i, line in enumerate(lines):
        d.text((LEFT, y + i * 17), line, font=small, fill=(40, 40, 40))
    flat.save(FLAT)
    print("wrote", FLAT)

    overlay = Image.new("RGBA", size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)
    for name, bbox, img in layers:
        if bbox == (0, 0, size[0], size[1]):
            continue
        colour = {"street": STREET_BOX, "body": BODY_BOX, "fitting": FITTING_BOX}[kind(name)]
        paint.rectangle([bbox[0], bbox[1], bbox[2], bbox[3]], outline=colour + (255,), width=1)
    for name, piece, img, left, top in names:
        paint.rectangle([left, top, left + img.size[0], top + img.size[1]], outline=FITTING_BOX + (255,), width=1)
    paint.text((LEFT, 46), "Himbar's layout on its shelf: every piece's box at true size, three pixels a block",
               font=font, fill=(20, 20, 20))
    lx = LEFT
    for label, colour in (("street", STREET_BOX), ("building", BODY_BOX), ("fitting", FITTING_BOX)):
        paint.rectangle([lx, 70, lx + 26, 80], outline=colour + (255,), width=2)
        paint.text((lx + 32, 68), label, font=small, fill=(20, 20, 20))
        lx += 32 + 7 * len(label) + 18
    overlay.save(OVERLAY)
    print("wrote", OVERLAY)

    back = PSDImage.open(OUT)
    print("read back: canvas %s, %d layers" % (back.size, len(back)))
    bad = 0
    if back.size != size:
        print("canvas %s, wanted %s" % (back.size, size))
        bad += 1
    if len(back) != count:
        print("layer count %d, wanted %d" % (len(back), count))
        bad += 1
    for (name, bbox, img), layer in zip(layers, list(back)[:len(layers)]):
        if tuple(layer.bbox) != bbox or layer.name != name:
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), bbox))
            bad += 1
    for row, layer in zip(names, list(back)[len(layers):]):
        name, piece, img, left, top = row
        want = (left, top, left + img.size[0], top + img.size[1])
        if tuple(layer.bbox) != want or layer.name != name:
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), want))
            bad += 1
    drawn = back.composite().convert("RGB")
    wrong = sum(1 for a, b in zip(drawn.getdata(), merge_added.getdata()) if a != b)
    print("merged picture: %d pixels differ of %d" % (wrong, size[0] * size[1]))
    if wrong:
        bad += 1
    print("check: %s" % ("ok" if not bad else "%d problems" % bad))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
