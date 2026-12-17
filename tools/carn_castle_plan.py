#!/usr/bin/env python3
"""Draws the Carn Dum castle plan sheet: slot floor, gate front, bridge and fins at true size,
with boxes for the proposed new pieces and tiles for the existing ones.

    python tools/carn_castle_plan.py

The ground is `carn_shelf_sheet.ground` - the same rules `ArdaMap` reads, including the crag
(`carnDumCrag`) with its 50-wide, 110-deep slot floored at 152 and its two 30-thick fins - drawn
top-down, north up, three pixels a block, so the tiles in `docs/images/carn-dum-tiles/` pasted at
100% land on the grid. Nothing comes from a save.

The pins are `Pins.SOURCE` / `Sites`:
- `carn_dum_castle` 145 x 169 at 4,264, 152, -8,032 (CARN_X, CARN_BASE, CARN_Z - 32: the town is
  set 32 blocks back into the split), base 152, crown 264.
- `carn_dum_bridge` 50 x 16 at 4,311, 268, -8,063, deck 272 (one over its base course at 267):
  x 4,311..4,360 by z -8,063..-8,048, spanning the slot.
- The curtain gate (`Contours.LINES` "carndum-curtain") is 7 wide at 4,319, -7,819, ground 152;
  `ArdaMap.carnWay` cuts its fan 4 blocks clear, 96 out, 5 wide at the wall widening to 49 wide.

Proposed new pieces (boxes, see-through, one layer each; warm colours, optional ones dashed):
- `carn_road_court_throne` 44 x 74, one course, at x 4,314..4,357, z -8,108..-8,035. The slot is
  50 x 110, but the town's pin stands 32 north of the ground footprint, so the open slot behind
  its back wall (z -8,032) is 78 deep, not 110: 84 did not fit, 74 fits with 2 clear at each end.
- `carn_throne_hall` 33 x 25 x 40 at x 4,319..4,351, z -8,105..-8,081, on the court, facing
  south to the bridge. The bridge crosses the slot 119 blocks above the court's top (153).
- `carn_castle_gate` 25 x 9 x 28 at x 4,307..4,331, z -7,823..-7,815, over the curtain gate; its
  north 5 rows on 152, its south 4 on 150.
- `carn_fin_crown` 15 x 15 x 35 on each fin summit: east at 4,368, -8,063 (with the stair), west
  twin optional at 4,288, -8,063. Both boxes cover the crested cells the generator makes.
- `carn_bridge_gate` 4 x 16 x 13 at each bridge end: x 4,311..4,314 and 4,357..4,360, z
  -8,063..-8,048, on the bridge deck.
- `carn_fin_stair` 7 x 9, optional, at x 4,361..4,367, z -8,060..-8,052, between the east bridge
  gate and the east fin crown.

Existing pieces reused (tiles):
- `carn_dum_castle`, `carn_dum_bridge` at their pins.
- The iron road up the fan: `carn_road_arch_point_iron` 12 x 2 at 4,313, -7,814, then five
  `carn_road_straight_iron` 6 x 16 at 4,316, z -7,812..-7,733 (x 4,316..4,321, inside the 7-wide
  gate opening).
- Decor: two `carn_banner_post` with `carn_banner` before the hall, four `carn_brazier_post` on
  the court and two at the gate front.

Checks before writing: every box in the window; no overlap (bridge over court, bridge gates on
bridge/over court, banners on their posts, decor on the court only); court and hall on slot floor
152 and inside the slot; castle gate covers the curtain gate and stands on 150..152; road inside
the gate fan and contiguous; bridge gates on the two bridge ends; crowns inside their fins and
over the fin summits; stair on the east fin between gate and crown.

It writes

    docs/images/carn-dum-castle-plan.png          the flat sheet with captions
    docs/images/carn-dum-castle-true-size.psd     the layered file: ground, every piece, then labels
    docs/images/carn-dum-castle-plan-overlay.png  every box, see-through, plus the labels

The tool reads the PSD back and checks every layer's name, place and size, and the merged
picture. Nothing here is placed in a world or cut into a template.
"""
import math
import pathlib
import sys

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_shelf_sheet as sheet  # noqa: E402

TILES = ROOT / "docs/images/carn-dum-tiles"
PLAN = ROOT / "docs/images/carn-dum-castle-plan.png"
PSD = ROOT / "docs/images/carn-dum-castle-true-size.psd"
OVERLAY = ROOT / "docs/images/carn-dum-castle-plan-overlay.png"

SCALE = 3
# The window holds the town, the slot and fins, the bridge, the gate front and the fan's foot.
X0, Z0, X1, Z1 = 4216, -8142, 4456, -7700
WIDE_B, DEEP_B = X1 - X0 + 1, Z1 - Z0 + 1
LEFT, TOP, RIGHT, BOTTOM = 80, 92, 50, 252
CANVAS_W = LEFT + WIDE_B * SCALE + RIGHT
CANVAS_H = TOP + DEEP_B * SCALE + BOTTOM

# ArdaMap: the crag's slot and fins.
SLOT = (4311, 4360, -8110, -8001)          # west, east, north, south; floor 152
SLOT_FLOOR = 152
FINS = {"west": (4281, 4310, -8110, -8001), "east": (4361, 4390, -8110, -8001)}
# Pins.SOURCE: castle at CARN_X, CARN_BASE, CARN_Z - 32; bridge at 4,311, 268, -8,063.
CASTLE = ("carn_dum_castle", 4264, -8032, 145, 169)
BRIDGE = ("carn_dum_bridge", 4311, -8063, 50, 16)
# Contours.LINES "carndum-curtain": gate 7 wide at 4,319, -7,819; ArdaMap.carnWay's fan.
GATE_X, GATE_Z, GATE_WIDE = 4319, -7819, 7
FAN_X, FAN_Z, FAN_WIDE, FAN_SIDE, FAN_REACH, FAN_CLEAR = 4319, -7819, 5, 24, 96, 4

# Proposed new pieces: footprint as x by z, and the height the first sketch gave (blocks).
NEW_FOOT = {
    "carn_road_court_throne": (44, 74),
    "carn_throne_hall": (33, 25),
    "carn_castle_gate": (25, 9),
    "carn_bridge_gate": (4, 16),
    "carn_fin_crown": (15, 15),
    "carn_fin_stair": (7, 9),
}
NEW_STYLE = {
    "carn_road_court_throne": ("court", (72, 66, 88), (34, 30, 46)),
    "carn_throne_hall": ("roof", (150, 44, 50), (86, 18, 24)),
    "carn_castle_gate": ("gate", (166, 74, 32), (96, 36, 12)),
    "carn_bridge_gate": ("bridge_gate", (184, 108, 32), (110, 58, 10)),
    "carn_fin_crown": ("crown", (104, 40, 106), (56, 14, 62)),
    "carn_fin_stair": ("stair", (170, 140, 44), (96, 74, 14)),
}

# Ordered bottom to top: kind, template, west, north, optional, role.
PIECES = [
    ("new", "carn_road_court_throne", 4314, -8108, False, "court"),
    ("new", "carn_throne_hall", 4319, -8105, False, "roof"),
    ("tile", "carn_dum_castle", 4264, -8032, False, "existing"),
    ("tile", "carn_dum_bridge", 4311, -8063, False, "existing"),
    ("tile", "carn_road_arch_point_iron", 4313, -7814, False, "road"),
    ("tile", "carn_road_straight_iron", 4316, -7812, False, "road"),
    ("tile", "carn_road_straight_iron", 4316, -7796, False, "road"),
    ("tile", "carn_road_straight_iron", 4316, -7780, False, "road"),
    ("tile", "carn_road_straight_iron", 4316, -7764, False, "road"),
    ("tile", "carn_road_straight_iron", 4316, -7748, False, "road"),
    ("new", "carn_castle_gate", 4307, -7823, False, "gate"),
    ("new", "carn_bridge_gate", 4311, -8063, False, "bridge_gate"),
    ("new", "carn_bridge_gate", 4357, -8063, False, "bridge_gate"),
    ("new", "carn_fin_crown", 4368, -8063, False, "crown"),
    ("new", "carn_fin_crown", 4288, -8063, True, "crown"),
    ("new", "carn_fin_stair", 4361, -8060, True, "stair"),
    ("tile", "carn_banner_post", 4321, -8078, False, "decor"),
    ("tile", "carn_banner", 4322, -8077, False, "banner"),
    ("tile", "carn_banner_post", 4347, -8078, False, "decor"),
    ("tile", "carn_banner", 4348, -8077, False, "banner"),
    ("tile", "carn_brazier_post", 4317, -8105, False, "decor"),
    ("tile", "carn_brazier_post", 4354, -8105, False, "decor"),
    ("tile", "carn_brazier_post", 4317, -8038, False, "decor"),
    ("tile", "carn_brazier_post", 4354, -8038, False, "decor"),
    ("tile", "carn_brazier_post", 4310, -7810, False, "decor"),
    ("tile", "carn_brazier_post", 4327, -7810, False, "decor"),
]

TILE = {}


def tile(name):
    if name not in TILE:
        path = TILES / (name + ".png")
        if not path.exists():
            raise SystemExit("missing tile %s - run `python tools/carn_dum_pieces.py --tiles 3` first" % path)
        TILE[name] = Image.open(path).convert("RGBA")
    return TILE[name]


def fonts():
    path = "C:/Windows/Fonts/consola.ttf"
    try:
        return {size: ImageFont.truetype(path, size) for size in (15, 11, 10, 9, 8, 7)}
    except OSError:
        face = ImageFont.load_default()
        return {size: face for size in (15, 11, 10, 9, 8, 7)}


FONT = fonts()


def px(x, z):
    return LEFT + (x - X0) * SCALE, TOP + (z - Z0) * SCALE


def box_px(box):
    west, east, north, south = box
    x0, y0 = px(west, north)
    x1, y1 = px(east + 1, south + 1)
    return x0, y0, x1 - 1, y1 - 1


def box_of(piece):
    kind, name, west, north, _, _ = piece
    if kind == "new":
        wide, deep = NEW_FOOT[name]
        return west, west + wide - 1, north, north + deep - 1
    art = tile(name)
    if art.size[0] % SCALE or art.size[1] % SCALE:
        raise SystemExit("tile %s is %s, not whole blocks at %d pixels" % (name, art.size, SCALE))
    return west, west + art.size[0] // SCALE - 1, north, north + art.size[1] // SCALE - 1


def cells_of(box):
    return [(x, z) for x in range(box[0], box[1] + 1) for z in range(box[2], box[3] + 1)]


def fan_half(along):
    left = 1.0 - along / float(FAN_REACH)
    return FAN_WIDE / 2.0 + (FAN_SIDE - FAN_WIDE / 2.0) * math.sqrt(max(0.0, 1.0 - left * left))


def on_fan(x, z):
    along = z - FAN_Z
    return FAN_CLEAR <= along < FAN_REACH and abs(x - FAN_X) <= fan_half(along)


def dashed_rect(draw, rect, colour, width=2, dash=6, gap=4):
    x0, y0, x1, y1 = rect

    def edge(xa, ya, xb, yb):
        length = max(abs(xb - xa), abs(yb - ya))
        if length == 0:
            return
        sx = (xb - xa) // length if xb != xa else 0
        sy = (yb - ya) // length if yb != ya else 0
        pos = 0
        while pos < length:
            end = min(pos + dash, length)
            draw.line([(xa + sx * pos, ya + sy * pos), (xa + sx * end, ya + sy * end)], fill=colour, width=width)
            pos += dash + gap

    edge(x0, y0, x1, y0)
    edge(x1, y0, x1, y1)
    edge(x1, y1, x0, y1)
    edge(x0, y1, x0, y0)


def new_tile(piece):
    """A see-through box for one proposed new piece, 3 pixels a block, with a simple plan mark."""
    _, name, _, _, optional, _ = piece
    wide, deep = NEW_FOOT[name]
    style, fill, edge = NEW_STYLE[name]
    w, h = wide * SCALE, deep * SCALE
    art = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(art)
    d.rectangle([0, 0, w - 1, h - 1], fill=fill + (140,))
    outline = (232, 138, 20) if optional else edge
    if style == "court":
        d.rectangle([2, 2, w - 3, h - 3], outline=edge + (230,), width=1)
        for gx in range(6, wide, 6):
            x = gx * SCALE
            d.line([(x, 3), (x, h - 4)], fill=edge + (70,), width=1)
        for gz in range(6, deep, 6):
            y = gz * SCALE
            d.line([(3, y), (w - 4, y)], fill=edge + (70,), width=1)
    elif style == "roof":
        d.rectangle([3, 3, w - 4, h - 4], outline=edge + (230,), width=1)
        mid = h // 2
        a, b = int(w * 0.26), int(w * 0.74)
        d.line([(a, mid), (b, mid)], fill=edge + (240,), width=2)
        for cx, cy in ((3, 3), (3, h - 4), (w - 4, 3), (w - 4, h - 4)):
            d.line([(cx, cy), (a if cx < w // 2 else b, mid)], fill=edge + (210,), width=1)
    elif style == "gate":
        d.rectangle([2, 2, w - 3, h - 3], outline=edge + (240,), width=2)
        p0 = ((wide - 7) // 2) * SCALE
        p1 = p0 + 7 * SCALE
        d.rectangle([p0, 3, p1 - 1, h - 4], fill=(255, 236, 200, 90))
        d.line([(p0, 3), (p0, h - 4)], fill=edge + (240,), width=2)
        d.line([(p1, 3), (p1, h - 4)], fill=edge + (240,), width=2)
    elif style == "bridge_gate":
        d.rectangle([2, 2, w - 3, h - 3], outline=edge + (240,), width=2)
        d.line([(w // 2, 4), (w // 2, h - 5)], fill=edge + (150,), width=1)
    elif style == "crown":
        d.rectangle([12, 12, w - 13, h - 13], outline=edge + (240,), width=2)
        c0 = ((wide - 5) // 2) * SCALE
        c1 = c0 + 5 * SCALE
        d.rectangle([c0, c0, c1 - 1, c1 - 1], fill=edge + (90,), outline=edge + (240,), width=2)
    else:  # stair
        d.rectangle([2, 2, w - 3, h - 3], outline=edge + (220,), width=1)
        for gz in range(2, deep, 2):
            y = gz * SCALE
            d.line([(3, y), (w - 4, y)], fill=edge + (230,), width=1)
    if optional:
        dashed_rect(d, (0, 0, w - 1, h - 1), outline + (255,), width=2)
    else:
        d.rectangle([0, 0, w - 1, h - 1], outline=outline + (255,), width=2)
    return art


def draw_base(drawn, height, water):
    """The ground alone with grid, title, legend and the fixed reference marks (no pieces)."""
    picture = np.uint8(np.clip(sheet.paint(height, water, drawn), 0, 255))
    ground = Image.fromarray(picture).resize((WIDE_B * SCALE, DEEP_B * SCALE), Image.NEAREST)
    canvas = Image.new("RGB", (CANVAS_W, CANVAS_H), (250, 250, 248))
    canvas.paste(ground, (LEFT, TOP))
    d = ImageDraw.Draw(canvas)

    # 32-block grid, labelled every line.
    for gx in range((X0 // 32 + 1) * 32, X1 + 1, 32):
        x = LEFT + (gx - X0) * SCALE
        d.line([(x, TOP), (x, TOP + DEEP_B * SCALE)], fill=(64, 64, 64), width=1)
        d.text((x + 2, TOP - 15), str(gx), font=FONT[8], fill=(20, 20, 20))
    for gz in range((Z0 // 32 + 1) * 32, Z1 + 1, 32):
        y = TOP + (gz - Z0) * SCALE
        d.line([(LEFT, y), (LEFT + WIDE_B * SCALE, y)], fill=(64, 64, 64), width=1)
        d.text((4, y - 5), str(gz), font=FONT[8], fill=(20, 20, 20))

    # Fixed reference marks: slot, fins, castle footprint, curtain gate, gate fan.
    d.rectangle(box_px(SLOT), outline=(196, 132, 16), width=2)
    for box in FINS.values():
        d.rectangle(box_px(box), outline=(96, 88, 76), width=1)
    d.rectangle(box_px((CASTLE[1], CASTLE[1] + CASTLE[3] - 1, CASTLE[2], CASTLE[2] + CASTLE[4] - 1)),
                outline=(70, 96, 132), width=1)
    gx0, gy = px(GATE_X - GATE_WIDE // 2, GATE_Z)
    gx1, _ = px(GATE_X + GATE_WIDE // 2 + 1, GATE_Z)
    d.line([(gx0, gy + 1), (gx1, gy + 1)], fill=(190, 30, 30), width=3)
    edge_pts = []
    for along in range(FAN_CLEAR, FAN_REACH, 2):
        z = FAN_Z + along
        half = fan_half(along)
        edge_pts.append(px(FAN_X + half, z))
    for along in range(FAN_REACH - 2, FAN_CLEAR - 1, -2):
        z = FAN_Z + along
        half = fan_half(along)
        edge_pts.append(px(FAN_X - half, z))
    d.line(edge_pts + [edge_pts[0]], fill=(170, 106, 24), width=1)

    def ref(text, bx, bz, colour=(28, 24, 18)):
        x, y = px(bx, bz)
        d.text((x, y), text, font=FONT[8], fill=colour, stroke_width=2, stroke_fill=(250, 250, 248))

    ref("slot floor 152, 50 x 110", 4312, -8138)
    ref("west fin", 4284, -8030)
    ref("crest 287", 4284, -8026)
    ref("east fin", 4364, -8030)
    ref("crest 295", 4364, -8026)
    ref("curtain gate 4,319, -7,819", 4336, -7807, (150, 20, 20))
    lx0, ly0 = px(GATE_X + GATE_WIDE // 2 + 1, GATE_Z)
    lx1, ly1 = px(4335, -7809)
    d.line([(lx0, ly0), (lx1, ly1)], fill=(190, 30, 30), width=1)
    ref("gate fan: 96 out,", 4346, -7762)
    ref("49 wide at foot", 4346, -7758)

    d.text((LEFT, 10), "Carn Dum castle plan, 17 December 2026: 3 pixels a block, north up",
           font=FONT[15], fill=(15, 15, 15))
    d.text((LEFT, 32), "ground from the mod's own rules; boxes = proposed new pieces, tiles = existing pieces; grid lines every 32 blocks",
           font=FONT[10], fill=(60, 60, 60))
    lx, ly = LEFT, 54
    legend = [("flat 152", (176, 168, 132)), ("terrace", (136, 140, 108)), ("fin rock", (192, 194, 202)),
              ("slot / fin outline", (196, 132, 16)), ("curtain gate", (190, 30, 30)), ("gate fan", (170, 106, 24))]
    if water.any():
        legend.append(("water", tuple(int(v) for v in sheet.WATER)))
    for label, colour in legend:
        d.rectangle([lx, ly, lx + 12, ly + 10], fill=colour, outline=(20, 20, 20))
        d.text((lx + 16, ly - 1), label, font=FONT[10], fill=(20, 20, 20))
        lx += 16 + int(d.textlength(label, font=FONT[10])) + 16
    return canvas


def draw_labels():
    """Full-canvas see-through layer of names, sizes and leaders; hide it to see the plan clean."""
    img = Image.new("RGBA", (CANVAS_W, CANVAS_H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    dark = (18, 18, 22, 255)
    light = (250, 250, 248, 255)
    line = (30, 30, 36, 255)

    def text(bx, bz, words, fill, stroke, font=8, anchor="la"):
        x, y = px(bx, bz)
        d.text((x, y), words, font=FONT[font], fill=fill, stroke_width=2, stroke_fill=stroke, anchor=anchor)

    def inside(box, words, dy, fill, stroke, font=9):
        x0, y0, x1, _ = box_px(box)
        tw = d.textlength(words, font=FONT[font])
        d.text(((x0 + x1) / 2 - tw / 2, y0 + dy), words, font=FONT[font], fill=fill, stroke_width=2, stroke_fill=stroke)

    # Existing places: castle and bridge, written on their tiles.
    castle = (CASTLE[1], CASTLE[1] + CASTLE[3] - 1, CASTLE[2], CASTLE[2] + CASTLE[4] - 1)
    cx0, cy0, _, _ = box_px(castle)
    d.text((cx0 + 12, cy0 + 10), "carn_dum_castle 145 x 169", font=FONT[9], fill=light,
           stroke_width=2, stroke_fill=dark)
    d.text((cx0 + 12, cy0 + 23), "base 152, crown 264, pin 4,264, -8,032", font=FONT[8], fill=light,
           stroke_width=2, stroke_fill=dark)
    bridge = (BRIDGE[1], BRIDGE[1] + BRIDGE[3] - 1, BRIDGE[2], BRIDGE[2] + BRIDGE[4] - 1)
    inside(bridge, "carn_dum_bridge 50 x 16", 7, light, dark, 8)
    inside(bridge, "deck 272, base 267", 20, light, dark, 8)

    # Court and hall.
    court = (4314, 4357, -8108, -8035)
    x0, _, _, _ = box_px(court)
    d.text((x0 + 3, px(0, -8046)[1]), "carn_road_court_throne 44 x 74", font=FONT[7], fill=light,
           stroke_width=2, stroke_fill=dark)
    d.text((x0 + 3, px(0, -8042)[1]), "one course at 153, floor 152", font=FONT[7], fill=light,
           stroke_width=2, stroke_fill=dark)
    hall = (4319, 4351, -8105, -8081)
    inside(hall, "carn_throne_hall", 20, light, dark, 9)
    inside(hall, "33 x 25 x 40", 34, light, dark, 8)

    # Castle gate, callout to the right.
    gx, gy = px(4332, -7819)
    d.line([(gx, gy), px(4335, -7817)], fill=line, width=1)
    text(4336, -7822, "carn_castle_gate 25 x 9 x 28", dark, light, 8)
    text(4336, -7818, "over the curtain gate 4,319, -7,819", dark, light, 8)

    # Bridge gates, callouts above on each fin.
    text(4283, -8078, "bridge gate W", dark, light, 8)
    text(4283, -8074, "4 x 16 x 13", dark, light, 8)
    d.line([px(4306, -8070), px(4311, -8064)], fill=line, width=1)
    text(4366, -8078, "bridge gate E", dark, light, 8)
    text(4366, -8074, "4 x 16 x 13", dark, light, 8)
    d.line([px(4364, -8070), px(4360, -8064)], fill=line, width=1)

    # Fin crowns: east below it, west (optional) right-aligned below it.
    text(4362, -8047, "carn_fin_crown 15 x 15 x 35", dark, light, 8)
    text(4362, -8043, "east fin summit 295", dark, light, 8)
    text(4308, -8047, "carn_fin_crown 15 x 15 x 35", dark, light, 8, anchor="ra")
    text(4308, -8043, "west twin OPTIONAL", dark, light, 8, anchor="ra")

    # Optional stair callout and its leader down to the stair.
    text(4362, -8097, "carn_fin_stair 7 x 9 OPTIONAL", dark, light, 8)
    d.line([px(4364, -8091), px(4364, -8061)], fill=line, width=1)

    # Iron road callout.
    text(4327, -7787, "iron road: arch + 5 straights", dark, light, 8)
    text(4327, -7783, "carn_road_*_iron, 6 wide, down the fan", dark, light, 8)
    d.line([px(4325, -7785), px(4322, -7778)], fill=line, width=1)
    return img


def check(height):
    """Every fault against the ground, the slot, the fins, the gate fan and the pins."""
    counts = {"window": 0, "overlap": 0, "banner": 0, "slot": 0, "court": 0, "hall": 0, "gate": 0,
              "road": 0, "bridge": 0, "crown": 0, "stair": 0, "tile": 0}
    faults = 0

    def fail(key, message):
        nonlocal faults
        print("FAIL", message)
        counts[key] += 1
        faults += 1

    # Ground facts.
    slot_vals = [height[z - Z0, x - X0] for x in range(SLOT[0], SLOT[1] + 1) for z in range(SLOT[2], SLOT[3] + 1)]
    if min(slot_vals) != SLOT_FLOOR or max(slot_vals) != SLOT_FLOOR:
        fail("slot", "slot floor reads %d..%d, not all %d" % (min(slot_vals), max(slot_vals), SLOT_FLOOR))

    def at(x, z):
        return int(height[z - Z0, x - X0])

    summits = {}
    for fin_name, (xa, xb, za, zb) in FINS.items():
        best = max(at(x, z) for x in range(xa, xb + 1) for z in range(za, zb + 1))
        spots = [(x, z) for x in range(xa, xb + 1) for z in range(za, zb + 1) if at(x, z) == best]
        summits[fin_name] = (best, set(spots))

    boxes = [(piece, box_of(piece)) for piece in PIECES]

    def find(name, west=None):
        hits = [(piece, box) for piece, box in boxes
                if piece[1] == name and (west is None or piece[2] == west)]
        if len(hits) != 1:
            raise SystemExit("expected one %s%s, found %d" % (name, "" if west is None else " at %d" % west, len(hits)))
        return hits[0]

    # Expected footprints from the pins and the proposed sizes.
    expected = {"carn_dum_castle": (145, 169), "carn_dum_bridge": (50, 16), "carn_road_arch_point_iron": (12, 2),
                "carn_road_straight_iron": (6, 16), "carn_banner_post": (3, 3), "carn_banner": (1, 1),
                "carn_brazier_post": (1, 1)}
    for piece, box in boxes:
        name = piece[1]
        got = (box[1] - box[0] + 1, box[3] - box[2] + 1)
        if name in expected and got != expected[name]:
            fail("tile", "%s is %s, wanted %s" % (name, got, expected[name]))
        if name in NEW_FOOT and got != NEW_FOOT[name]:
            fail("tile", "%s is %s, wanted %s" % (name, got, NEW_FOOT[name]))

    # Overlap, with only the allowed pairs: decor on the court; bridge over the court; bridge gates on bridge/over court.
    taken = {}
    court_cells = set(cells_of(find("carn_road_court_throne")[1]))
    for piece, box in boxes:
        kind, name, west, north, optional, role = piece
        cells = cells_of(box)
        if any(not (X0 <= x <= X1 and Z0 <= z <= Z1) for x, z in cells):
            fail("window", "%s %d,%d runs off the window" % (name, west, north))
        if role == "banner":
            host = taken.get((west, north))
            if not host or host[0] != "carn_banner_post":
                fail("banner", "%s %d,%d is not on a banner post's centre cell" % (name, west, north))
            continue
        for x, z in cells:
            if (x, z) not in taken:
                continue
            other = taken[(x, z)][0]
            allowed = False
            if role == "decor" and other == "carn_road_court_throne":
                allowed = True
            if name == "carn_throne_hall" and other == "carn_road_court_throne":
                allowed = True
            if name == "carn_dum_bridge" and other == "carn_road_court_throne":
                allowed = True
            if name == "carn_bridge_gate" and other in ("carn_dum_bridge", "carn_road_court_throne"):
                allowed = True
            if not allowed:
                fail("overlap", "%s %d,%d meets %s at %d,%d" % (name, west, north, other, x, z))
                break
        for x, z in cells:
            taken[(x, z)] = (name, role)

    # Court and hall on the slot floor 152, inside the slot.
    for label, name in (("court", "carn_road_court_throne"), ("hall", "carn_throne_hall")):
        _, box = find(name)
        for x, z in cells_of(box):
            if not (SLOT[0] <= x <= SLOT[1] and SLOT[2] <= z <= SLOT[3]):
                fail(label, "%s at %d,%d is off the slot floor" % (name, x, z))
                break
            if at(x, z) != SLOT_FLOOR:
                fail(label, "%s at %d,%d stands on %d, not %d" % (name, x, z, at(x, z), SLOT_FLOOR))
                break
        if label == "hall":
            court_box = find("carn_road_court_throne")[1]
            if not (court_box[0] <= box[0] and box[1] <= court_box[1] and
                    court_box[2] <= box[2] and box[3] <= court_box[3]):
                fail("hall", "the hall %s is not inside the court %s" % (box, court_box))

    # Castle gate covers the curtain gate, on ground 150..152.
    _, gate_box = find("carn_castle_gate")
    if not (gate_box[0] <= GATE_X <= gate_box[1] and gate_box[2] <= GATE_Z <= gate_box[3]):
        fail("gate", "the castle gate does not cover the curtain gate %d, %d" % (GATE_X, GATE_Z))
    if gate_box[1] - gate_box[0] + 1 < GATE_WIDE:
        fail("gate", "the castle gate is narrower than the %d-wide curtain gate" % GATE_WIDE)
    gate_vals = [at(x, z) for x, z in cells_of(gate_box)]
    if min(gate_vals) < 150 or max(gate_vals) > 152:
        fail("gate", "castle gate ground reads %d..%d, wanted 150..152" % (min(gate_vals), max(gate_vals)))

    # Road: arch + five straights, contiguous, inside the fan and the gate opening.
    _, arch_box = find("carn_road_arch_point_iron")
    straights = sorted([(piece, box) for piece, box in boxes if piece[1] == "carn_road_straight_iron"],
                       key=lambda item: item[1][2])
    if len(straights) != 5:
        fail("road", "expected 5 straights, found %d" % len(straights))
    road_cells = cells_of(arch_box)
    for _, box in straights:
        road_cells += cells_of(box)
    for x, z in road_cells:
        if not on_fan(x, z):
            fail("road", "road at %d,%d is off the gate fan" % (x, z))
            break
    if straights:
        first = straights[0][1]
        last = straights[-1][1]
        if arch_box[3] + 1 != first[2]:
            fail("road", "the arch ends at z %d but the first straight starts at %d" % (arch_box[3], first[2]))
        for i in range(1, len(straights)):
            if straights[i - 1][1][3] + 1 != straights[i][1][2]:
                fail("road", "straight %d ends at z %d but the next starts at %d"
                     % (i, straights[i - 1][1][3], straights[i][1][2]))
            if straights[i][1][:2] != first[:2]:
                fail("road", "straights do not share the same x")
        if first[0] != 4316 or straights[-1][1][3] != -7733:
            fail("road", "road runs x %d, z %d..%d, wanted x 4316, z -7812..-7733"
                 % (first[0], first[2], last[3]))
        for x in range(first[0], first[1] + 1):
            if not (GATE_X - GATE_WIDE // 2 <= x <= GATE_X + GATE_WIDE // 2):
                fail("road", "road column %d is outside the 7-wide gate opening" % x)

    # Bridge gates on the bridge ends.
    _, bridge_box = find("carn_dum_bridge")
    if bridge_box != (4311, 4360, -8063, -8048):
        fail("bridge", "the bridge box is %s, wanted (4311, 4360, -8063, -8048)" % (bridge_box,))
    _, bwest = find("carn_bridge_gate", west=4311)
    _, beast = find("carn_bridge_gate", west=4357)
    for label, box, edge_ok in (("west", bwest, bwest[0] == bridge_box[0]),
                                ("east", beast, beast[1] == bridge_box[1])):
        if box[2:] != bridge_box[2:]:
            fail("bridge", "%s bridge gate z %s does not match the bridge's %s" % (label, box[2:], bridge_box[2:]))
        if not edge_ok:
            fail("bridge", "%s bridge gate %s is not on the %s bridge end" % (label, box, label))
        if not (bridge_box[0] <= box[0] and box[1] <= bridge_box[1]):
            fail("bridge", "%s bridge gate %s is not over the bridge" % (label, box))

    # Fin crowns: inside the fins and over the summits; report the rock under them.
    crown_stats = {}
    for fin_name, west in (("east", 4368), ("west", 4288)):
        piece, box = find("carn_fin_crown", west=west)
        fin = FINS[fin_name]
        if not (fin[0] <= box[0] and box[1] <= fin[1] and fin[2] <= box[2] and box[3] <= fin[3]):
            fail("crown", "%s crown box %s is not inside the %s fin %s" % (fin_name, box, fin_name, fin))
        best, spots = summits[fin_name]
        missing = spots - set(cells_of(box))
        if missing:
            fail("crown", "%s crown does not cover the fin summit cells %s" % (fin_name, sorted(missing)))
        vals = [at(x, z) for x, z in cells_of(box)]
        crown_stats[fin_name] = (box, min(vals), max(vals), best)

    # Optional stair: east fin, between the east bridge gate and the east crown.
    _, stair_box = find("carn_fin_stair")
    _, east_crown = find("carn_fin_crown", west=4368)
    fin = FINS["east"]
    if not (fin[0] <= stair_box[0] and stair_box[1] <= fin[1] and fin[2] <= stair_box[2] and stair_box[3] <= fin[3]):
        fail("stair", "the stair %s is not inside the east fin %s" % (stair_box, fin))
    if stair_box[0] != fin[0]:
        fail("stair", "the stair starts at x %d, not on the east fin face %d" % (stair_box[0], fin[0]))
    if stair_box[1] + 1 != east_crown[0]:
        fail("stair", "the stair ends at x %d, not against the east crown at x %d" % (stair_box[1], east_crown[0]))
    if not (bridge_box[2] <= stair_box[2] and stair_box[3] <= bridge_box[3]):
        fail("stair", "the stair z %s..%d is not between the bridge rows %d..%d"
             % (stair_box[2], stair_box[3], bridge_box[2], bridge_box[3]))
    stair_vals = [at(x, z) for x, z in cells_of(stair_box)]
    if min(stair_vals) <= 272:
        fail("stair", "the stair ground reads down to %d, not above the bridge deck 272" % min(stair_vals))

    stats = {
        "summits": summits,
        "gate_vals": gate_vals,
        "crowns": crown_stats,
        "stair_vals": (min(stair_vals), max(stair_vals)),
        "road_vals": (min(at(x, z) for x, z in road_cells), max(at(x, z) for x, z in road_cells)),
        "slot": (min(slot_vals), max(slot_vals), len(slot_vals)),
    }
    return boxes, counts, stats, faults


CAPTION = [
    "Carn Dum castle plan at true size, 3 pixels a block, north up. New pieces are boxes; existing pieces are tiles.",
    "Ground from the mod's own rules: the slot floor 152 (x 4,311..4,360 by z -8,110..-8,001, 50 x 110) between the fins;",
    "west fin crest 287 at 4,295, -8,056; east fin crest 295 at 4,375, -8,056; the flat 152 and the gate fan south of the gate.",
    "Existing: carn_dum_castle 145 x 169 at 4,264, -8,032 (base 152, crown 264); carn_dum_bridge 50 x 16 at 4,311, -8,063, deck 272.",
    "Approach: carn_road_arch_point_iron 12 x 2 at 4,313, -7,814, then 5 carn_road_straight_iron 6 x 16 at 4,316, z -7,812..-7,733.",
    "New: carn_road_court_throne 44 x 74 at 4,314, -8,108, one course at 153; the open slot behind the town (pin z -8,032) is 78",
    "deep, so 74 fits with 2 clear at each end. carn_throne_hall 33 x 25 x 40 at 4,319, -8,105, facing south to the bridge.",
    "carn_castle_gate 25 x 9 x 28 at 4,307, -7,823, over the curtain gate 4,319, -7,819 (7 wide): base 152, south rows on 150.",
    "carn_bridge_gate 4 x 16 x 13 at each bridge end: x 4,311..4,314 and 4,357..4,360, z -8,063..-8,048, on the deck at 272.",
    "carn_fin_crown 15 x 15 x 35 on the east fin summit at 4,368, -8,063; optional west twin at 4,288, -8,063.",
    "Optional carn_fin_stair 7 x 9 at 4,361, -8,060, between the east bridge gate and the east fin crown.",
    "Decor tiles: 2 banner posts with banners before the hall; 4 braziers on the court; 2 braziers at the gate front.",
    "Checks: 0 faults - hall and decor on the court; bridge 119 above it; bridge gates on the bridge; banners on their posts;",
    "court and hall on slot floor 152; gate covers the curtain gate; road inside the fan; bridge gates on the bridge ends;",
    "crowns cover the fin summits; stair on the east fin. Nothing is cut or placed. Layered file (untracked):",
    "docs/images/carn-dum-castle-true-size.psd. See-through boxes and labels: docs/images/carn-dum-castle-plan-overlay.png.",
]


def caption_lines(stats):
    lines = list(CAPTION)
    gate_vals = stats["gate_vals"]
    lines[7] = ("carn_castle_gate 25 x 9 x 28 at 4,307, -7,823, over the curtain gate 4,319, -7,819 (7 wide): %d cells on 152, %d on 150."
                % (sum(1 for v in gate_vals if v == 152), sum(1 for v in gate_vals if v == 150)))
    return lines


def main():
    drawn, made, shelf, height, water = sheet.ground(X0, Z0, WIDE_B, DEEP_B)
    boxes, counts, stats, faults = check(height)

    print("window: x %d..%d by z %d..%d, %d x %d blocks, 3 pixels a block" % (X0, X1, Z0, Z1, WIDE_B, DEEP_B))
    for name, (best, spots) in stats["summits"].items():
        cells = sorted(spots)
        print("%s fin: highest ground %d at %s (%d cells)" % (name, best, cells[0], len(cells)))
    print("slot floor: %d cells, %d..%d" % (stats["slot"][2], stats["slot"][0], stats["slot"][1]))
    for name in ("east", "west"):
        box, low, high, best = stats["crowns"][name]
        print("%s crown %s: rock under it %d..%d (fin summit %d)" % (name, box, low, high, best))
    print("stair %s: rock %d..%d" % (find_box(boxes, "carn_fin_stair"), stats["stair_vals"][0], stats["stair_vals"][1]))
    print("road: ground under arch + straights %d..%d" % stats["road_vals"])
    new_count = sum(1 for p in PIECES if p[0] == "new")
    tile_count = sum(1 for p in PIECES if p[0] == "tile")
    decor_count = sum(1 for p in PIECES if p[5] in ("decor", "banner"))
    print("pieces %d: %d new boxes (%d optional), %d existing tiles (%d decor)"
          % (len(PIECES), new_count, sum(1 for p in PIECES if p[4]), tile_count, decor_count))
    for piece, box in boxes:
        if piece[0] == "new":
            print("  NEW %-24s %d..%d by %d..%d  %dx%d%s"
                  % (piece[1], box[0], box[1], box[2], box[3], box[1] - box[0] + 1, box[3] - box[2] + 1,
                     "  OPTIONAL" if piece[4] else ""))
    print("plan check: %d faults (%s)" % (faults, ", ".join("%s %d" % (k, v) for k, v in counts.items() if v)))
    if faults:
        print("refused: nothing is written")
        return 1

    base = draw_base(drawn, height, water)
    labels = draw_labels()

    layers = [("000 the ground, 3 pixels a block", base.convert("RGBA"))]
    flat = base.convert("RGBA")
    for index, (piece, box) in enumerate(boxes, 1):
        kind, name, west, north, optional, _ = piece
        art = new_tile(piece) if kind == "new" else tile(name)
        x, y = px(west, north)
        flat.alpha_composite(art, (x, y))
        if kind == "new":
            label = "%03d NEW %s %d,%d%s" % (index, name, west, north, " OPTIONAL" if optional else "")
        else:
            label = "%03d %s %d,%d" % (index, name, west, north)
        layers.append((label, art, x, y))
    flat.alpha_composite(labels, (0, 0))
    layers.append(("ZZZ labels - names and sizes (hide for the clean plan)", labels, 0, 0))

    flat_rgb = flat.convert("RGB")
    plan = flat_rgb.copy()
    paint = ImageDraw.Draw(plan)
    y = TOP + DEEP_B * SCALE + 10
    for line in caption_lines(stats):
        width = paint.textlength(line, font=FONT[11])
        if width > CANVAS_W - LEFT - 8:
            print("CAPTION TOO WIDE (%.0f px): %s" % (width, line))
            return 1
        paint.text((LEFT, y), line, font=FONT[11], fill=(40, 40, 40))
        y += 13
    plan.save(PLAN)
    print("wrote", PLAN.relative_to(ROOT), plan.size)

    doc = PSDImage.new("RGB", (CANVAS_W, CANVAS_H), color=(250, 250, 248))
    doc.create_pixel_layer(layers[0][1], name=layers[0][0], top=0, left=0)
    for name, art, x, y in layers[1:]:
        doc.create_pixel_layer(art, name=name, top=y, left=x)
    doc.save(PSD)
    print("wrote", PSD.relative_to(ROOT), "%d layers" % len(layers))

    overlay = Image.new("RGBA", (CANVAS_W, CANVAS_H), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    for piece, box in boxes:
        kind, name, _, _, optional, role = piece
        if kind == "new":
            colour = (224, 132, 24) if optional else (200, 40, 40)
        elif role == "road":
            colour = (30, 120, 150)
        elif role in ("decor", "banner"):
            colour = (40, 130, 70)
        else:
            colour = (40, 80, 140)
        od.rectangle(box_px(box), outline=colour + (255,), width=2)
    overlay.alpha_composite(labels, (0, 0))
    lx, ly = LEFT, 54
    for label, colour in (("proposed new", (200, 40, 40)), ("optional new", (224, 132, 24)),
                          ("castle / bridge", (40, 80, 140)), ("iron road", (30, 120, 150)), ("decor", (40, 130, 70))):
        od.rectangle([lx, ly, lx + 12, ly + 10], outline=colour + (255,), width=2)
        od.text((lx + 16, ly - 1), label, font=FONT[10], fill=(20, 20, 20, 255), stroke_width=2,
                stroke_fill=(250, 250, 248, 255))
        lx += 16 + int(od.textlength(label, font=FONT[10])) + 18
    overlay.save(OVERLAY)
    print("wrote", OVERLAY.relative_to(ROOT))

    # Read the layered file back and check every layer's name, place and size, and the merged picture.
    back = PSDImage.open(PSD)
    bad = 0
    print("read back: canvas %s, %d layers" % (back.size, len(back)))
    if back.size != (CANVAS_W, CANVAS_H):
        print("canvas %s, wanted %s" % (back.size, (CANVAS_W, CANVAS_H)))
        bad += 1
    if len(back) != len(layers):
        print("layer count %d, wanted %d" % (len(back), len(layers)))
        bad += 1
    wanted = [(layers[0][0], 0, 0, CANVAS_W, CANVAS_H)]
    wanted += [(name, x, y, x + art.size[0], y + art.size[1]) for name, art, x, y in layers[1:]]
    for (name, x, y, r, b), layer in zip(wanted, list(back)):
        if layer.name != name:
            print("layer %s, wanted %s" % (layer.name, name))
            bad += 1
        if tuple(layer.bbox) != (x, y, r, b):
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), (x, y, r, b)))
            bad += 1
    merged = back.composite().convert("RGB")
    diff = ImageChops.difference(merged, flat_rgb)
    worst = max(int(pair[1]) for pair in diff.getextrema())
    off = int((np.asarray(diff).max(axis=2) > 0).sum())
    if worst == 0:
        print("merged picture: the same")
    else:
        print("merged picture: the same within rounding (worst %d on %d pixels of the see-through boxes)" % (worst, off))
    if worst > 1:
        print("merged picture differs by up to %d" % worst)
        bad += 1
    print("check: %s" % ("ok" if not bad else "%d problems" % bad))
    return 1 if bad else 0


def find_box(boxes, name):
    for piece, box in boxes:
        if piece[1] == name:
            return box
    return None


if __name__ == "__main__":
    sys.exit(main())
