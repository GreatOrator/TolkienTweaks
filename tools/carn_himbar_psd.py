#!/usr/bin/env python3
"""Puts Himbar's dense layout on the town's own ground at the pieces' true size, as a layered file.

    python tools/carn_himbar_psd.py

This is the Himbar of `carn-dum-himbar-dense.png`, drawn the way the compound's true-size file was: the
ground from the save's own columns at three pixels a block, north up, then one see-through layer for
each piece, on the map's grid, at the size it really takes. It writes

    docs/images/carn-dum-himbar-true-size.psd   the map and 63 layers, one for each piece
    docs/images/carn-dum-himbar-true-size.png   the same, flat
    docs/images/carn-dum-himbar-plan-overlay.png   the boxes alone, see-through, on the map's canvas

The layout is not written twice: the pieces and their places come from `carn_himbar_dense`, so this
file and the drawing cannot drift apart. The tool reads the PSD back and checks every layer's place
and the merged picture before it reports success. Nothing here is placed in a world.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_dum_pieces as kit  # noqa: E402
import carn_himbar_dense as dense  # noqa: E402
import carn_urugarth_shelf as shelf  # noqa: E402

OUT = ROOT / "docs/images/carn-dum-himbar-true-size.psd"
FLAT = ROOT / "docs/images/carn-dum-himbar-true-size.png"
OVERLAY = ROOT / "docs/images/carn-dum-himbar-plan-overlay.png"

WINDOW = (4405, 4640, -8050, -7835)
SCALE = 3
LEFT, TOP, RIGHT, BOTTOM = 56, 104, 46, 140
MISSING = (206, 204, 198)
# The pieces are drawn in a cool ramp, so they read against the browns and greens of the ground.
COOL = [(216, 226, 240), (174, 192, 216), (132, 154, 184), (94, 116, 148), (60, 78, 106)]
OUTLINE = (32, 42, 62)
X0, X1, Z0, Z1 = WINDOW

STREET_BOX = (70, 110, 190)
BODY_BOX = (190, 60, 50)
KEEP_BOX = (40, 40, 40)
FARM_BOX = (60, 140, 70)


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return (ImageFont.truetype(path, 13), ImageFont.truetype(path, 11),
                ImageFont.truetype(path, 18), ImageFont.truetype(path, 11))
    except OSError:
        face = ImageFont.load_default()
        return face, face, face, face


def art(piece, scale):
    """The piece's tight box at this scale, see-through, coloured by its top course as the compound's file is."""
    info = dense.PIECES[piece["name"]]
    img = Image.new("RGBA", ((piece["box"][1] - piece["box"][0] + 1) * scale,
                             (piece["box"][3] - piece["box"][2] + 1) * scale), (0, 0, 0, 0))
    paint = ImageDraw.Draw(img)
    for (x, z), top in piece["cols"].items():
        px, py = x * scale, z * scale
        paint.rectangle([px, py, px + scale - 1, py + scale - 1],
                        fill=shade(top, info["low"], info["high"]))
    cols = piece["cols"]
    for (x, z) in cols:
        px, py = x * scale, z * scale
        if (x, z - 1) not in cols:
            paint.line([px, py, px + scale - 1, py], fill=OUTLINE + (255,))
        if (x, z + 1) not in cols:
            paint.line([px, py + scale - 1, px + scale - 1, py + scale - 1], fill=OUTLINE + (255,))
        if (x - 1, z) not in cols:
            paint.line([px, py, px, py + scale - 1], fill=OUTLINE + (255,))
        if (x + 1, z) not in cols:
            paint.line([px + scale - 1, py, px + scale - 1, py + scale - 1], fill=OUTLINE + (255,))
    return img


def shade(top, low, high):
    if high <= low:
        return COOL[len(COOL) // 2]
    step = (top - low) * (len(COOL) - 1) / (high - low)
    return COOL[max(0, min(len(COOL) - 1, int(round(step))))]


def draw_map(grid):
    """The save's own ground, three pixels a block, with the wall's line and the gate marked."""
    font, small, big, tiny = fonts()
    wide, deep = X1 - X0 + 1, Z1 - Z0 + 1
    img = Image.new("RGB", (LEFT + wide * SCALE + RIGHT, TOP + deep * SCALE + BOTTOM), (250, 250, 248))
    d = ImageDraw.Draw(img)
    for x in range(X0, X1 + 1):
        for z in range(Z0, Z1 + 1):
            cell = grid.get((x, z))
            px, py = LEFT + (x - X0) * SCALE, TOP + (z - Z0) * SCALE
            if cell is None:
                # A chunk the save has not written: a flat grey, so a hole in the ground is not read as a plan.
                d.rectangle([px, py, px + SCALE - 1, py + SCALE - 1], fill=MISSING)
                continue
            seen = shelf.colour(cell)
            ground = tuple(int(0.55 * c + 0.45 * 168) for c in seen)
            d.rectangle([px, py, px + SCALE - 1, py + SCALE - 1], fill=ground)

    # The wall's line, which the pins already hold: the outer faces, six thick. It is ground here, not a layer,
    # because it is not one of the pieces this sheet lays out.
    wx0, wx1, wz0, wz1 = dense.WALL
    for rect, tone in (((wx0, wx1, wz0, wz0 + dense.THICK - 1), (86, 80, 74)),
                       ((wx0, wx1, wz1 - dense.THICK + 1, wz1), (86, 80, 74)),
                       ((wx0, wx0 + dense.THICK - 1, wz0, wz1), (78, 72, 66)),
                       ((wx1 - dense.THICK + 1, wx1, wz0, wz1), (78, 72, 66))):
        a = (LEFT + (rect[0] - X0) * SCALE, TOP + (rect[2] - Z0) * SCALE)
        b = (LEFT + (rect[1] - X0 + 1) * SCALE - 1, TOP + (rect[3] - Z0 + 1) * SCALE - 1)
        d.rectangle([a[0], a[1], b[0], b[1]], fill=tone)

    for x in range((X0 // 32 + 1) * 32, X1 + 1, 32):
        px = LEFT + (x - X0) * SCALE
        d.line([px, TOP, px, TOP + deep * SCALE], fill=(0, 0, 0), width=1)
    for z in range((Z0 // 32 + 1) * 32, Z1 + 1, 32):
        py = TOP + (z - Z0) * SCALE
        d.line([LEFT, py, LEFT + wide * SCALE, py], fill=(0, 0, 0), width=1)
    for x in range((X0 // 64 + 1) * 64, X1 + 1, 64):
        px = LEFT + (x - X0) * SCALE
        d.line([px, TOP - 5, px, TOP - 1], fill=(0, 0, 0))
        d.text((px - 14, TOP - 20), "%d" % x, font=small, fill=(20, 20, 20))
    for z in range((Z0 // 64 + 1) * 64, Z1 + 1, 64):
        py = TOP + (z - Z0) * SCALE
        d.line([LEFT - 5, py, LEFT - 1, py], fill=(0, 0, 0))
        d.text((4, py - 7), "%d" % z, font=small, fill=(20, 20, 20))

    d.text((LEFT, 10), "Himbar, 13 December 2026 - the dense layout at the pieces' true size",
           font=big, fill=(15, 15, 15))
    d.text((LEFT, 32), "three pixels a block, north up | 58 pieces of Urugarth's own kit, each on its own layer",
           font=small, fill=(50, 50, 50))
    legend = [("snow", (240, 244, 250)), ("water", (47, 111, 179)), ("grass", (127, 174, 85)),
              ("rock", (139, 139, 139)), ("wall", shelf.WALL), ("timber", (176, 122, 63))]
    lx = LEFT
    for label, swatch in legend:
        swatch = tuple(int(0.55 * c + 0.45 * 168) for c in swatch)
        d.rectangle([lx, 74, lx + 12, 84], fill=swatch, outline=(0, 0, 0))
        d.text((lx + 15, 72), label, font=small, fill=(20, 20, 20))
        lx += 15 + 6 * len(label) + 14

    nx, ny = LEFT + wide * SCALE + 14, TOP + 12
    d.polygon([(nx, ny), (nx - 7, ny + 18), (nx, ny + 12), (nx + 7, ny + 18)], fill=(20, 20, 20))
    d.text((nx - 4, ny + 20), "N", font=small, fill=(20, 20, 20))

    d.line([LEFT, TOP + deep * SCALE + 116, LEFT + 20 * SCALE, TOP + deep * SCALE + 116],
           fill=(20, 20, 20), width=2)
    d.text((LEFT + 20 * SCALE + 8, TOP + deep * SCALE + 108), "20 blocks", font=small, fill=(20, 20, 20))
    return img, font, small, tiny


def caption(d, font, small, total, bodies, street):
    x, y = LEFT, TOP + (Z1 - Z0 + 1) * SCALE + 12
    ground = (dense.INNER[1] - dense.INNER[0] + 1) * (dense.INNER[3] - dense.INNER[2] + 1)
    covered = sum((p["box"][1] - p["box"][0] + 1) * (p["box"][3] - p["box"][2] + 1) for p in bodies)
    lines = [
        "%d pieces at true size: %d bodies, %d street pieces, the gate, 4 bastions and 2 farms."
        % (total, len(bodies), len(street)),
        "The bodies take %s of the %s columns inside the wall, %d%%."
        % (format(covered, ","), format(ground, ","), round(100 * covered / ground)),
        "Each piece is one see-through layer, named after it with its west and north block.",
        "The dark band is the wall's line the pins already hold; the gate and the four bastions stand on it.",
        "The ground is the save's own columns. The pieces are a plan, not anything laid. Grid every 32 blocks.",
    ]
    for i, line in enumerate(lines):
        d.text((x, y + i * 17), line, font=small, fill=(40, 40, 40))


def main():
    bodies = [dense.place(*row) for row in dense.BODIES]
    street = [dense.place(*row) for row in dense.streets()]
    farms = [dense.place(*row) for row in dense.OUTSIDE]
    gate = dense.place("carn_dum_wall_gate", dense.GATE[0], dense.GATE[1], 0)
    bastions = [dense.place("carn_dum_wall_corner", west, north, 0) for west, north in dense.BASTIONS]
    faults = dense.check(bodies, street, farms)
    if faults:
        print("refused: %d faults in the layout" % faults)
        return 1

    shelf.X0, shelf.X1, shelf.Z0, shelf.Z1 = X0, X1, Z0, Z1
    grid = shelf.read_tops()
    print("ground: %d columns read from the save" % len(grid))
    base, font, small, tiny = draw_map(grid)

    order = street + bodies + farms + bastions + [gate]
    caption(ImageDraw.Draw(base), font, small, len(order), bodies, street)
    layers = []
    for piece in order:
        img = art(piece, SCALE)
        layers.append(dict(name="%s %d,%d" % (piece["name"], piece["west"], piece["north"]), piece=piece,
                           art=img, left=LEFT + (piece["west"] - X0) * SCALE,
                           top=TOP + (piece["north"] - Z0) * SCALE))

    merge = base.copy()
    for row in layers:
        merge.paste(row["art"], (row["left"], row["top"]), row["art"])

    doc = PSDImage.new("RGB", merge.size, color=(250, 250, 248))
    doc.create_pixel_layer(base, name="Himbar map", top=0, left=0)
    for row in layers:
        doc.create_pixel_layer(row["art"], name=row["name"], top=row["top"], left=row["left"])
    doc.save(OUT)
    print("wrote", OUT)
    merge.save(FLAT)
    print("wrote", FLAT)

    overlay = Image.new("RGBA", merge.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)
    for row in layers:
        piece = row["piece"]
        name = piece["name"]
        colour = (STREET_BOX if "/road_" in name else FARM_BOX if "farm" in name
                  else KEEP_BOX if "wall_" in name else BODY_BOX)
        a = (row["left"], row["top"])
        b = (row["left"] + (piece["box"][1] - piece["box"][0] + 1) * SCALE,
             row["top"] + (piece["box"][3] - piece["box"][2] + 1) * SCALE)
        paint.rectangle([a[0], a[1], b[0], b[1]], outline=colour + (255,), width=1)
    paint.text((LEFT, 46), "Himbar's dense layout: every piece's box at true size, see-through, three pixels a block",
               font=font, fill=(20, 20, 20))
    lx = LEFT
    for label, colour in (("street", STREET_BOX), ("building", BODY_BOX), ("wall", KEEP_BOX), ("farm", FARM_BOX)):
        paint.rectangle([lx, 70, lx + 26, 80], outline=colour + (255,), width=2)
        paint.text((lx + 32, 68), label, font=tiny, fill=(20, 20, 20))
        lx += 32 + 7 * len(label) + 18
    overlay.save(OVERLAY)
    print("wrote", OVERLAY)

    back = PSDImage.open(OUT)
    print("read back: canvas %s, %d layers" % (back.size, len(back)))
    bad = 0
    if back.size != merge.size:
        print("canvas %s, wanted %s" % (back.size, merge.size))
        bad += 1
    if len(back) != len(layers) + 1:
        print("layer count %d, wanted %d" % (len(back), len(layers) + 1))
        bad += 1
    for row, layer in zip(layers, list(back)[1:]):
        want = (row["left"], row["top"], row["left"] + row["art"].size[0], row["top"] + row["art"].size[1])
        if tuple(layer.bbox) != want or layer.name != row["name"]:
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), want))
            bad += 1
    drawn = back.topil().convert("RGB")
    wrong = sum(1 for a, b in zip(drawn.getdata(), merge.getdata()) if a != b)
    print("merged picture: %d pixels differ of %d" % (wrong, merge.size[0] * merge.size[1]))
    if wrong:
        bad += 1
    print("check: %s" % ("ok" if not bad else "%d problems" % bad))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
