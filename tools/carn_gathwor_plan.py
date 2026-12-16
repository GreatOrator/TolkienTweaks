#!/usr/bin/env python3
"""Puts Gath Wor's 12 card pieces on the shelf sheet and writes the layered file.

    python tools/carn_gathwor_plan.py

The ground is `carn_gathwor_shelf.draw` with the sheet's own names and captions left off, three
pixels a block, so the tiles in `docs/images/carn-dum-tiles/` paste at 100% and land on the grid.
The tool reads only `build/gathwor-ground.bin` (see the shelf tool); nothing comes from a save.

The plan holds the card's 12 pieces: 11 inside the ring and the wall gate on the ring's gate. The
hold mouth is cut into the bank's north face, its gate to the town and its yard dug south into the
bank. The bank stands at z -7,551..-7,522 (30 north of where it stood until 16 December 2026), so
the ring is the shelf's rim alone and the bay inside the gate is open flat. The street is ground,
not a piece: ten wide - the gate court across the bay, its east arm, the lane up the bank's east
side, the hold's forecourt, the main street north and the cross street.

Before anything is written, every box is checked against the ring's wall, its towers and the
generator's ground: no two boxes overlap, every box but the wall gate stands two clear of the wall
inside the ring, every box but the hold mouth stands on the flat at 136, the hold mouth stands on
the bank and flat only (no wall, no tower, no cell below 136), the wall gate covers the gate, and
every street cell is flat 136, off the wall and off every piece.

It writes

    docs/images/carn-dum-gathwor-plan.png          the shelf with the street and the 12 pieces
    docs/images/carn-dum-gathwor-true-size.psd     the layered file: ground, street, 12 pieces
    docs/images/carn-dum-gathwor-plan-overlay.png  every piece's box, see-through

The tool reads the PSD back and checks every layer's place and the merged picture. Nothing here is
placed in a world.
"""
import pathlib
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_gathwor_shelf as shelf  # noqa: E402

TILES = ROOT / "docs/images/carn-dum-tiles"
PLAN = ROOT / "docs/images/carn-dum-gathwor-plan.png"
PSD = ROOT / "docs/images/carn-dum-gathwor-true-size.psd"
OVERLAY = ROOT / "docs/images/carn-dum-gathwor-plan-overlay.png"

SCALE = shelf.SCALE
X0, Z0, X1, Z1 = shelf.X0, shelf.Z0, shelf.X1, shelf.Z1
LEFT, TOP = shelf.LEFT, shelf.TOP
GATE_X, GATE_Z = shelf.GATE_X, shelf.GATE_Z
SHELF = shelf.SHELF
CLEARANCE = 2
STREET_FILL = (232, 222, 194, 150)
STREET_EDGE = (120, 100, 60, 230)
STREET_BOX = (150, 120, 60)
BODY_BOX = (190, 60, 50)
GATE_BOX = (40, 60, 120)
HOLD_BOX = (120, 70, 30)

# The 12 card pieces, in build order: template, west, north, and where it stands. All at their own
# turn - none is turned.
PIECES = [
    ("carn_dum_wall_gate", 4487, -7479, "the ring's gate 4,515, -7,470, its passage south"),
    ("carn_hold_mouth", 4484, -7557, "cut into the bank's north face, its gate to the town"),
    ("carn_dum_tower", 4572, -7540, "the flat's south-east shoulder, east of the lane"),
    ("carn_dum_barracks", 4450, -7746, "the flat's north end, west of the main street"),
    ("carn_dum_storehouse", 4428, -7630, "north of the cross street, west end"),
    ("carn_dum_storehouse", 4447, -7630, "north of the cross street, west end"),
    ("carn_dum_house", 4428, -7592, "south of the cross street, west of the main street"),
    ("carn_dum_house", 4450, -7592, "south of the cross street, west of the main street"),
    ("carn_dum_house", 4472, -7592, "south of the cross street, west of the main street"),
    ("carn_dum_house", 4513, -7592, "south of the cross street, east of the main street"),
    ("carn_dum_house", 4535, -7592, "south of the cross street, east of the main street"),
    ("carn_dum_farmhouse", 4513, -7634, "east of the main street, facing the cross street"),
]

# The street: ground, not a piece. West, east, north, south. The lanes are 10 wide; the gate court
# and the forecourt are courts.
STREET = [
    ("the gate court", 4498, 4534, -7521, -7480),
    ("the court's east arm", 4535, 4557, -7521, -7513),
    ("the lane up the bank's east side", 4548, 4557, -7557, -7522),
    ("the hold's forecourt", 4486, 4561, -7564, -7558),
    ("the main street", 4497, 4506, -7746, -7564),
    ("the cross street", 4424, 4560, -7604, -7595),
]

CAPTION = [
    "The plan: the card's 12 pieces on the shelf's own ground, 3 pixels a block, north up - 11 inside the ring and the",
    "wall gate on the ring's gate. The hold mouth is cut into the bank's north face, its gate to the town. All at their",
    "own turn. The icons are `carn_dum_pieces.py --tiles 3` at 100%.",
    "The wall gate 4,487..4,542 by -7,479..-7,461 stands on 4,515, -7,470. The hold mouth 4,484..4,517 by -7,557..-7,528",
    "stands in the bank's north face: 801 of its 1,020 cells are the bank cut away to the flat (137..147), 219 are flat.",
    "The bank (x 4,444..4,548 by z -7,551..-7,522) moved 30 north, so the ring is the shelf's rim alone; the gate court",
    "fills the bay inside the gate up to the bank's south foot, and the lane climbs the bank's east side to the forecourt.",
    "3 houses west of the main street and 2 east of it, one row south of the cross street; 2 storehouses north of the",
    "cross street; the farmhouse east of the main street facing the cross street; the tower east of the lane; the",
    "barracks at the north end.",
    "The street is ground, not a piece: 10 wide - the gate court and its east arm, the lane, the hold's forecourt, the",
    "main street and the cross street.",
    "Checks: 0 overlaps; every piece but the wall gate is two clear of the wall and inside the ring; every piece but the",
    "hold mouth stands on the flat at 136; the hold mouth covers no wall and no tower; the wall gate covers the gate;",
    "every street cell is flat 136, off the wall and off every piece. Nothing here is placed in a world. The layered",
    "file is `...-true-size.psd`.",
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


def check(pieces, heights, geom, street):
    """Counts every fault against the ring's wall, its towers, the flat and the bank."""
    wall = geom["wall"]
    inside = shelf.inside_of(wall)
    clear = set()
    for (x, z) in wall:
        for dx in range(-CLEARANCE, CLEARANCE + 1):
            for dz in range(-CLEARANCE, CLEARANCE + 1):
                clear.add((x + dx, z + dz))
    counts = {"overlap": 0, "near": 0, "flat": 0, "outside": 0, "window": 0, "gate": 0, "tower": 0, "low": 0,
              "wall": 0}
    taken = {}
    for piece in pieces:
        name, west, north = piece[0], piece[1], piece[2]
        box = box_of(piece)
        cells = cells_of(box)
        gate = name == "carn_dum_wall_gate"
        hold = name == "carn_hold_mouth"
        off_window = [p for p in cells if not (X0 <= p[0] <= X1 and Z0 <= p[1] <= Z1)]
        meets = sum(1 for p in cells if p in taken)
        for p in cells:
            taken[p] = name
        if off_window:
            print("FAIL %-22s %d,%d: %d cells off the window" % (name, west, north, len(off_window)))
            counts["window"] += 1
        if meets:
            print("FAIL %-22s %d,%d: %d cells meet another piece" % (name, west, north, meets))
            counts["overlap"] += 1
        if gate:
            if not (box[0] <= GATE_X <= box[1] and box[2] <= GATE_Z <= box[3]):
                print("FAIL %-22s %d,%d: does not cover the gate %d, %d" % (name, west, north, GATE_X, GATE_Z))
                counts["gate"] += 1
            continue
        near = [p for p in cells if p in clear]
        outside = [p for p in cells if p not in inside]
        if near:
            print("FAIL %-22s %d,%d: %d cells inside the ring's two-block line" % (name, west, north, len(near)))
            counts["near"] += 1
        if outside:
            print("FAIL %-22s %d,%d: %d cells outside the ring" % (name, west, north, len(outside)))
            counts["outside"] += 1
        if hold:
            on_wall = [p for p in cells if p in wall]
            on_tower = [p for p in cells if wall.get(p) == "tower"]
            low = [p for p in cells if heights[p] < SHELF]
            high = [p for p in cells if heights[p] > shelf.BANK_CREST]
            if on_wall:
                print("FAIL %-22s %d,%d: %d cells on the wall" % (name, west, north, len(on_wall)))
                counts["wall"] += 1
            if on_tower:
                print("FAIL %-22s %d,%d: %d cells on a tower" % (name, west, north, len(on_tower)))
                counts["tower"] += 1
            if low:
                print("FAIL %-22s %d,%d: %d cells below 136" % (name, west, north, len(low)))
                counts["low"] += 1
            if high:
                print("FAIL %-22s %d,%d: %d cells above 147" % (name, west, north, len(high)))
                counts["flat"] += 1
            on_bank = sum(1 for p in cells if SHELF < heights[p] <= shelf.BANK_CREST)
            print("hold mouth %d,%d: %d cells on the bank (137..147), %d on the flat"
                  % (west, north, on_bank, len(cells) - on_bank))
        else:
            off_flat = [p for p in cells if heights[p] != SHELF]
            if off_flat:
                print("FAIL %-22s %d,%d: %d cells off the flat at 136" % (name, west, north, len(off_flat)))
                counts["flat"] += 1
    bad_street = []
    street_cells = 0
    for label, west, east, north, south in street:
        for x in range(west, east + 1):
            for z in range(north, south + 1):
                street_cells += 1
                if not (X0 <= x <= X1 and Z0 <= z <= Z1):
                    bad_street.append((label, x, z, "off the window"))
                elif heights[(x, z)] != SHELF:
                    bad_street.append((label, x, z, "ground %d" % heights[(x, z)]))
                elif (x, z) in wall:
                    bad_street.append((label, x, z, "on the wall's %s" % wall[(x, z)]))
                elif (x, z) in taken:
                    bad_street.append((label, x, z, "under %s" % taken[(x, z)]))
    if bad_street:
        print("FAIL street: %d cells bad, first %s" % (len(bad_street), bad_street[:5]))
    faults = sum(counts.values()) + len(bad_street)
    return wall, inside, counts, len(bad_street), street_cells, faults


def main():
    ground = shelf.load_ground()
    heights = {pos: value[0] for pos, value in ground.items()}
    geom = shelf.trace(heights)
    wall, inside, counts, bad_street, street_cells, faults = check(PIECES, heights, geom, STREET)
    print("ring: %d columns walked, %d towers; inside %d" % (len(geom["stops"]), len(geom["spots"]), len(inside)))
    print("pieces %d, street %d boxes, %d cells" % (len(PIECES), len(STREET), street_cells))
    print("plan check: %d faults (overlap %d, near the ring %d, off the flat %d, outside %d, off the window %d, "
          "gate %d, wall %d, tower %d, below 136 %d, street %d)"
          % (faults, counts["overlap"], counts["near"], counts["flat"], counts["outside"], counts["window"],
             counts["gate"], counts["wall"], counts["tower"], counts["low"], bad_street))
    if faults:
        print("refused: nothing is written")
        return 1

    ground_img = shelf.draw(heights, wall, inside, labels=False, captions=False)
    wide, deep = ground_img.size

    inner = [p for p in PIECES if p[0] not in ("carn_dum_wall_gate", "carn_hold_mouth")]
    print("where they stand: %d on the flat inside the ring, the hold mouth in the bank, the wall gate on the ring's gate"
          % len(inner))

    street = Image.new("RGBA", ground_img.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(street)
    for _, west, east, north, south in STREET:
        x0, y0 = px(west, north)
        x1, y1 = px(east + 1, south + 1)
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], fill=STREET_FILL, outline=STREET_EDGE, width=2)
    print("street: %d boxes, the lanes 10 wide" % len(STREET))

    layers = [("00 the shelf, 3 pixels a block", ground_img.convert("RGBA")),
              ("00 the street, ground only", street)]
    for index, piece in enumerate(PIECES, start=1):
        art = tile(piece[0])
        layer = Image.new("RGBA", ground_img.size, (0, 0, 0, 0))
        layer.alpha_composite(art, px(piece[1], piece[2]))
        layers.append(("%02d %s %d,%d" % (index, piece[0], piece[1], piece[2]), layer))

    flat = ground_img.convert("RGBA")
    for name, layer in layers[1:]:
        flat.alpha_composite(layer)

    plan = flat.convert("RGB")
    font, small = fonts()
    paint = ImageDraw.Draw(plan)
    y = ground_img.height - shelf.BOTTOM + 8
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

    overlay = Image.new("RGBA", ground_img.size, (0, 0, 0, 0))
    paint = ImageDraw.Draw(overlay)
    for _, west, east, north, south in STREET:
        x0, y0 = px(west, north)
        x1, y1 = px(east + 1, south + 1)
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], outline=STREET_BOX + (255,), width=2)
    for piece in PIECES:
        box = box_of(piece)
        x0, y0 = px(box[0], box[2])
        x1, y1 = px(box[1] + 1, box[3] + 1)
        if piece[0] == "carn_dum_wall_gate":
            colour = GATE_BOX
        elif piece[0] == "carn_hold_mouth":
            colour = HOLD_BOX
        else:
            colour = BODY_BOX
        paint.rectangle([x0, y0, x1 - 1, y1 - 1], outline=colour + (255,), width=2)
        paint.text((x0 + 3, y0 + 2), piece[0].replace("carn_", ""), font=small, fill=(20, 20, 20),
                   stroke_width=2, stroke_fill=(250, 250, 248))
    lx = LEFT
    for label, colour in (("piece", BODY_BOX), ("the ring's gate", GATE_BOX), ("the hold mouth", HOLD_BOX),
                          ("street", STREET_BOX)):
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
