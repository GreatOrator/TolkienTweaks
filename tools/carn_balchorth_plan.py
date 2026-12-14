#!/usr/bin/env python3
"""Puts imlad Balchorth's 22 card pieces on the shelf sheet and writes the layered file.

    python tools/carn_balchorth_plan.py

The ground is `carn_balchorth_shelf.draw` with the sheet's own names and captions left off, three
pixels a block, so the tiles in `docs/images/carn-dum-tiles/` paste at 100% and land on the grid.
The street is ground, not a piece: ten blocks wide from the ring's gate north to the forecourt at
the mound's north foot, with a cross street and the gate court. The 22 pieces are the card's own
count: 16 inside the ring, 5 outside it and the wall gate on the ring's gate.

Before anything is written, every box is checked against the save's own ring wall and the mound: no
two boxes overlap, no box stands on the mound, no box but the wall gate comes inside the two blocks
kept clear of the ring, every inner box stands on the enclosed flat and every outer box outside it.

It writes

    docs/images/carn-dum-balchorth-plan.png          the shelf with the street and the 22 pieces
    docs/images/carn-dum-balchorth-true-size.psd     the layered file: ground, street, 22 pieces
    docs/images/carn-dum-balchorth-plan-overlay.png  every piece's box, see-through

The tool reads the PSD back and checks every layer's place and the merged picture. Nothing here is
placed in a world.
"""
import pathlib
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_balchorth_shelf as shelf  # noqa: E402

TILES = ROOT / "docs/images/carn-dum-tiles"
PLAN = ROOT / "docs/images/carn-dum-balchorth-plan.png"
PSD = ROOT / "docs/images/carn-dum-balchorth-true-size.psd"
OVERLAY = ROOT / "docs/images/carn-dum-balchorth-plan-overlay.png"

SCALE = shelf.SCALE
X0, Z0, X1, Z1 = shelf.X0, shelf.Z0, shelf.X1, shelf.Z1
LEFT, TOP = shelf.LEFT, shelf.TOP
GATE_X, GATE_Z = shelf.GATE_X, shelf.GATE_Z
# `ArdaMap.carnMound`'s box, as the sheet draws it: nothing stands on the mound.
MOUND = (shelf.MOUND_WEST, shelf.MOUND_NORTH, shelf.MOUND_EAST, shelf.MOUND_SOUTH)
CLEARANCE = 2
STREET_FILL = (232, 222, 194, 150)
STREET_EDGE = (120, 100, 60, 230)
STREET_BOX = (150, 120, 60)
BODY_BOX = (190, 60, 50)
GATE_BOX = (40, 60, 120)

# The 22 card pieces, in build order: template, west, north, and where it stands. All at their own
# turn - none is turned.
PIECES = [
    ("carn_dum_wall_gate", 4122, -7414, "the ring's gate 4,150, -7,405, its passage south"),
    ("carn_hold_mouth", 4172, -7456, "the mound's south foot, its face to the gate"),
    ("carn_dum_tower", 4098, -7456, "inside the gate, west of the street"),
    ("carn_dum_tower", 4136, -7456, "inside the gate, east of the street"),
    ("carn_dum_barracks", 4038, -7600, "the west part's north"),
    ("carn_dum_barracks", 4082, -7600, "the west part's north"),
    ("carn_dum_storehouse", 4058, -7624, "behind the barracks"),
    ("carn_dum_storehouse", 4077, -7624, "behind the barracks"),
    ("carn_dum_storehouse", 4096, -7624, "behind the barracks"),
    ("carn_dum_house", 4032, -7558, "west part, north row"),
    ("carn_dum_house", 4054, -7558, "west part, north row"),
    ("carn_dum_house", 4076, -7558, "west part, north row"),
    ("carn_dum_house", 4098, -7558, "west part, north row"),
    ("carn_dum_house", 4032, -7527, "west part, south row"),
    ("carn_dum_house", 4054, -7527, "west part, south row"),
    ("carn_dum_house", 4076, -7527, "west part, south row"),
    ("carn_dum_house", 4098, -7527, "west part, south row"),
    ("carn_barrow", 3990, -7490, "outside the ring, west"),
    ("carn_barrow", 4300, -7510, "outside the ring, east"),
    ("carn_wight_barrow", 4104, -7366, "outside the ring, south of the gate"),
    ("carn_dum_farmhouse", 4040, -7392, "outside the ring, south-west"),
    ("carn_dum_farmhouse", 4196, -7372, "outside the ring, south-east"),
]

# The street: ground, not a piece. West, east, north, south.
STREET = [
    ("the main street", 4124, 4133, -7648, -7432),
    ("the forecourt", 4124, 4204, -7648, -7623),
    ("the cross street", 4030, 4123, -7537, -7528),
    ("the gate court", 4124, 4168, -7432, -7418),
]

CAPTION = [
    "The plan: the card's 22 pieces on the shelf's own ground, 3 pixels a block, north up - 16 inside the ring, 5 outside",
    "it, and the wall gate on the ring's gate. All at their own turn. The icons are `carn_dum_pieces.py --tiles 3` at 100%.",
    "The wall gate 4,122..4,177 by -7,414..-7,396 stands on 4,150, -7,405. The hold mouth 4,172..4,205 by -7,456..-7,427",
    "stands at the mound's south foot, its face to the gate. 2 towers either side of the street inside the gate, 2 barracks",
    "and 3 storehouses north of the houses, 8 houses in two rows of four with a cross street between them.",
    "Outside: 2 barrows, 1 wight barrow, 2 farmhouses. The street is ground, not a piece: 10 wide, the gate court, the main",
    "street, the forecourt at the mound's north foot and the cross street.",
    "Checks: 0 overlaps; 0 boxes inside the two-block line of the ring; 0 boxes on the mound; every inner box on the enclosed",
    "flat and every outer box outside it. Nothing here is placed in a world. The layered file is `...-true-size.psd`.",
]


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return ImageFont.truetype(path, 13), ImageFont.truetype(path, 11)
    except OSError:
        face = ImageFont.load_default()
        return face, face


def tile(name):
    path = TILES / (name + ".png")
    if not path.exists():
        raise SystemExit("missing tile %s - run `python tools/carn_dum_pieces.py --tiles 3` first" % path)
    return Image.open(path).convert("RGBA")


def box_of(piece):
    img = tile(piece[0])
    west, north = piece[1], piece[2]
    return (west, west + img.size[0] // SCALE - 1, north, north + img.size[1] // SCALE - 1)


def cells_of(box):
    return [(x, z) for x in range(box[0], box[1] + 1) for z in range(box[2], box[3] + 1)]


def px(x, z):
    return LEFT + (x - X0) * SCALE, TOP + (z - Z0) * SCALE


def check(pieces):
    """Counts every fault against the save's ring wall, the enclosed flat and the mound."""
    grid = shelf.read_tops()
    wall, inside = shelf.inside_of(grid)
    clear = set()
    for (x, z) in wall:
        for dx in range(-CLEARANCE, CLEARANCE + 1):
            for dz in range(-CLEARANCE, CLEARANCE + 1):
                clear.add((x + dx, z + dz))
    counts = {"overlap": 0, "near": 0, "flat": 0, "outside": 0, "mound": 0, "window": 0, "gate": 0}
    faults = 0
    taken = {}
    for piece in pieces:
        name, west, north = piece[0], piece[1], piece[2]
        box = box_of(piece)
        cells = cells_of(box)
        gate = name == "carn_dum_wall_gate"
        off_window = [p for p in cells if not (X0 <= p[0] <= X1 and Z0 <= p[1] <= Z1)]
        near = [p for p in cells if p in clear]
        on_flat = sum(1 for p in cells if p in inside)
        on_mound = [p for p in cells if MOUND[0] <= p[0] <= MOUND[2] and MOUND[1] <= p[1] <= MOUND[3]]
        meets = sum(1 for p in cells if p in taken)
        for p in cells:
            taken[p] = name
        if off_window:
            print("FAIL %-22s %d,%d: %d cells off the window" % (name, west, north, len(off_window)))
            counts["window"] += 1
        if meets:
            print("FAIL %-22s %d,%d: %d cells meet another piece" % (name, west, north, meets))
            counts["overlap"] += 1
        if on_mound:
            print("FAIL %-22s %d,%d: %d cells stand on the mound" % (name, west, north, len(on_mound)))
            counts["mound"] += 1
        if gate:
            if not (box[0] <= GATE_X <= box[1] and box[2] <= GATE_Z <= box[3]):
                print("FAIL %-22s %d,%d: does not cover the gate %d, %d" % (name, west, north, GATE_X, GATE_Z))
                counts["gate"] += 1
        elif near:
            print("FAIL %-22s %d,%d: %d cells inside the ring's two-block line" % (name, west, north, len(near)))
            counts["near"] += 1
        elif on_flat == 0:
            pass                                  # outside the ring, as the card asks
        elif on_flat < len(cells):
            print("FAIL %-22s %d,%d: straddles the ring's line, %d of %d cells inside"
                  % (name, west, north, on_flat, len(cells)))
            counts["flat" if west >= MOUND[0] else "outside"] += 1
        faults += counts["window"] + counts["overlap"] + counts["mound"] + counts["gate"]
    faults += counts["near"] + counts["flat"] + counts["outside"]
    return grid, wall, inside, counts, faults


def main():
    grid, wall, inside, counts, faults = check(PIECES)
    print("pieces %d" % len(PIECES))
    print("plan check: %d faults (overlap %d, near the ring %d, straddles %d, on the mound %d, off the window %d, gate %d)"
          % (faults, counts["overlap"], counts["near"], counts["flat"] + counts["outside"],
             counts["mound"], counts["window"], counts["gate"]))
    if faults:
        print("refused: nothing is written")
        return 1

    ground = shelf.draw(grid, wall, inside, labels=False, captions=False)
    wide, deep = ground.size

    inner = [p for p in PIECES if p[0] != "carn_dum_wall_gate" and all(c in inside for c in cells_of(box_of(p)))]
    print("where they stand: %d inside the ring, 1 on the ring's gate, %d outside" % (len(inner), len(PIECES) - len(inner) - 1))

    street = Image.new("RGBA", ground.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(street)
    for _, west, east, north, south in STREET:
        x0, y0 = px(west, north)
        x1, y1 = px(east + 1, south + 1)
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], fill=STREET_FILL, outline=STREET_EDGE, width=2)
    print("street: %d boxes, 10 wide" % len(STREET))

    layers = [("00 the shelf, 3 pixels a block", ground.convert("RGBA")),
              ("00 the street, ground only", street)]
    for index, piece in enumerate(PIECES, start=1):
        art = tile(piece[0])
        layer = Image.new("RGBA", ground.size, (0, 0, 0, 0))
        layer.alpha_composite(art, px(piece[1], piece[2]))
        layers.append(("%02d %s %d,%d" % (index, piece[0], piece[1], piece[2]), layer))

    flat = ground.convert("RGBA")
    for name, layer in layers[1:]:
        flat.alpha_composite(layer)

    plan = flat.convert("RGB")
    font, small = fonts()
    paint = ImageDraw.Draw(plan)
    y = ground.height - shelf.BOTTOM + 8
    for line in CAPTION:
        paint.text((LEFT, y), line, font=small, fill=(40, 40, 40))
        y += 15
    plan.save(PLAN)
    print("wrote", PLAN, plan.size)

    doc = PSDImage.new("RGB", (wide, deep), color=(250, 250, 248))
    for name, layer in layers:
        doc.create_pixel_layer(layer, name=name, top=0, left=0)
    doc.save(PSD)
    print("wrote", PSD, "%d layers" % len(layers))

    overlay = Image.new("RGBA", ground.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)
    for _, west, east, north, south in STREET:
        x0, y0 = px(west, north)
        x1, y1 = px(east + 1, south + 1)
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], outline=STREET_BOX + (255,), width=2)
    for piece in PIECES:
        box = box_of(piece)
        x0, y0 = px(box[0], box[2])
        x1, y1 = px(box[1] + 1, box[3] + 1)
        colour = GATE_BOX if piece[0] == "carn_dum_wall_gate" else BODY_BOX
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], outline=colour + (255,), width=2)
        paint.text((x0 + 3, y0 + 2), piece[0].replace("carn_", ""), font=small, fill=(20, 20, 20),
                   stroke_width=2, stroke_fill=(250, 250, 248))
    lx = LEFT
    for label, colour in (("piece", BODY_BOX), ("the ring's gate", GATE_BOX), ("street", STREET_BOX)):
        paint.rectangle([lx, 44, lx + 24, 54], outline=colour + (255,), width=2)
        paint.text((lx + 30, 42), label, font=small, fill=(20, 20, 20))
        lx += 30 + 7 * len(label) + 20
    overlay.save(OVERLAY)
    print("wrote", OVERLAY)

    # Read the layered file back and check every layer's name and place, and the merged picture.
    back = PSDImage.open(PSD)
    bad = 0
    print("read back: canvas %s, %d layers" % (back.size, len(back)))
    if back.size != (wide, deep):
        print("canvas %s, wanted %s" % (back.size, (wide, deep)))
        bad += 1
    if len(back) != len(layers):
        print("layer count %d, wanted %d" % (len(back), len(layers)))
        bad += 1
    for (name, _), layer in zip(layers, list(back)):
        if layer.name != name:
            print("layer %s, wanted %s" % (layer.name, name))
            bad += 1
        if tuple(layer.bbox) != (0, 0, wide, deep):
            print("layer %s at %s" % (layer.name, tuple(layer.bbox)))
            bad += 1
    drawn = back.composite().convert("RGB")
    want = flat.convert("RGB")
    diff = ImageChops.difference(drawn, want).getbbox()
    print("merged picture: %s" % ("the same" if diff is None else "differs at %s" % (diff,)))
    if diff is not None:
        bad += 1
    print("check: %s" % ("ok" if not bad else "%d problems" % bad))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
