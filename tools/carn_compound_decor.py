#!/usr/bin/env python3
"""Adds the road arches and the small fittings to the owner's compound, and shows them on his picture.

    python tools/carn_compound_decor.py

The tool reads his saved PSD as `carn_compound_read.py` does, then stands a short list of pieces on
his streets: an arch on each way in, a brazier where the ways meet, a banner post at the gate and on
the approach, and a bone pile at the barrow. Each addition is checked against his pieces, against
the other additions and against the wall before it is drawn.

It writes two files. `carn-dum-compound-decorated.png` is his picture with the additions on it, a
green outline and a number for each. `carn-dum-compound-decorated.psd` holds his picture at the
bottom and one layer for each addition, so he can open it, turn an addition off, or move it.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_compound_read as read  # noqa: E402
import carn_compound_rebuild as rebuild  # noqa: E402

TILES = ROOT / "docs/images/carn-dum-tiles"
OUT = ROOT / "docs/images/carn-dum-compound-decorated.png"
PSD = ROOT / "docs/images/carn-dum-compound-decorated.psd"
SCALE = 3
LEFT, TOP = rebuild.LEFT, rebuild.TOP
X0, Z0 = rebuild.X0, rebuild.Z0
GREEN = (0, 120, 20)

# turn 0 is the template as drawn; turn 1 stands it a quarter clockwise.
ADDITIONS = [
    dict(name="carn_road_arch_point", west=4120, north=-7894, turn=0, about="the keep's approach"),
    dict(name="carn_road_arch_point", west=4178, north=-7706, turn=0, about="the gate passage"),

    dict(name="carn_brazier_post", west=4121, north=-7892, turn=0, about="the approach, west side"),
    dict(name="carn_brazier_post", west=4134, north=-7892, turn=0, about="the approach, east side"),
    dict(name="carn_brazier_post", west=4179, north=-7704, turn=0, about="the gate, west side"),
    dict(name="carn_brazier_post", west=4192, north=-7704, turn=0, about="the gate, east side"),
    dict(name="carn_banner_post", west=4174, north=-7708, turn=0, about="the gate, west side"),
    dict(name="carn_banner_post", west=4194, north=-7708, turn=0, about="the gate, east side"),
    dict(name="carn_banner_post", west=4117, north=-7897, turn=0, about="the approach, west side"),
    dict(name="carn_banner_post", west=4138, north=-7897, turn=0, about="the approach, east side"),
    dict(name="carn_banner", west=4175, north=-7707, turn=0, about="on the gate's west post", on=True),
    dict(name="carn_banner", west=4195, north=-7707, turn=0, about="on the gate's east post", on=True),
    dict(name="carn_banner", west=4118, north=-7896, turn=0, about="on the approach's west post", on=True),
    dict(name="carn_banner", west=4139, north=-7896, turn=0, about="on the approach's east post", on=True),
    dict(name="carn_bone_pile", west=4199, north=-7710, turn=0, about="at the barrow"),
    dict(name="carn_bone_pile", west=4211, north=-7710, turn=0, about="at the barrow"),
]


def art(name, turn):
    """The piece's own tile, see-through, turned as the row says."""
    img = Image.open(TILES / (name + ".png")).convert("RGBA")
    if turn:
        img = img.rotate(-90 * turn, expand=True)
    return img


def place(rows):
    """Give every addition its tile, its rectangle in blocks and its pixel corner."""
    for row in rows:
        img = art(row["name"], row["turn"])
        row["art"] = img
        row["wide"], row["deep"] = img.size[0] // SCALE, img.size[1] // SCALE
        row["left"] = LEFT + (row["west"] - X0) * SCALE
        row["top"] = TOP + (row["north"] - Z0) * SCALE
    return rows


def clash(a, b):
    """The blocks two rectangles share."""
    wide = min(a["west"] + a["wide"], b["west"] + b["wide"]) - max(a["west"], b["west"])
    deep = min(a["north"] + a["deep"], b["north"] + b["deep"]) - max(a["north"], b["north"])
    return wide * deep if wide > 0 and deep > 0 else 0


def main():
    mine = read.read(read.PSD)
    for row in mine:
        row["west"] = X0 + (row["left"] - LEFT) // SCALE
        row["north"] = Z0 + (row["top"] - TOP) // SCALE
    rows = place(ADDITIONS)

    wall = rebuild.shelf.inside_of(rebuild.shelf.read_tops())[0]
    problems = 0
    print("%-22s %-6s %-26s %9s" % ("piece", "blocks", "at", "about"))
    for row in rows:
        print("%-22s %-6s %6d, %-18d %s" % (row["name"], "%dx%d" % (row["wide"], row["deep"]),
                                             row["west"], row["north"], row["about"]))
        if not row.get("on"):
            stands = "road_arch" in row["name"]
            for other in mine:
                area = clash(row, other)
                if not area:
                    continue
                if stands and other["kind"] == "street":
                    print("  stands over the street: %d blocks on %s at %d, %d"
                          % (area, other["name"], other["west"], other["north"]))
                    continue
                print("  clash: %d blocks with %s at %d, %d"
                      % (area, other["name"], other["west"], other["north"]))
                problems += 1
            for other in rows:
                if other is row or other.get("on") or row.get("on"):
                    continue
                area = clash(row, other)
                if area:
                    print("  clash: %d blocks with my %s at %d, %d"
                          % (area, other["name"], other["west"], other["north"]))
                    problems += 1
            over = [(x, z) for x, z in wall if row["west"] <= x < row["west"] + row["wide"]
                    and row["north"] <= z < row["north"] + row["deep"]]
            if over:
                print("  over the wall: %d blocks" % len(over))
                problems += 1

    added = [row for row in rows if not row.get("on")]
    ground = sum(row["wide"] * row["deep"] for row in added)
    before = sum(row["wide"] * row["deep"] for row in mine)
    print("\n%d additions take %d blocks, so the compound goes from %s to %s blocks, %d%% of the shelf"
          % (len(rows), ground, format(before, ","), format(before + ground, ","),
             round((before + ground) * 100.0 / 30795)))
    for row in rows:
        row["west"] = row["west"]
    weak = 0
    print("check: %s" % ("ok" if not problems else "%d problems" % problems))

    picture = PSDImage.open(read.PSD).composite().convert("RGB")
    west = min(row["west"] for row in mine + rows) - 8
    north = min(row["north"] for row in mine + rows) - 8
    east = max(row["west"] + row["wide"] for row in mine + rows) + 8
    south = max(row["north"] + row["deep"] for row in mine + rows) + 14
    zoom = 2
    base = picture.crop((LEFT + (west - X0) * SCALE, TOP + (north - Z0) * SCALE,
                         LEFT + (east - X0) * SCALE, TOP + (south - Z0) * SCALE))
    base = base.resize((base.size[0] * zoom, base.size[1] * zoom), Image.NEAREST)

    def at(x, z):
        return ((x - west) * SCALE * zoom, (z - north) * SCALE * zoom)

    for row in rows:
        px, py = at(row["west"], row["north"])
        tile = row["art"].resize((row["wide"] * SCALE * zoom, row["deep"] * SCALE * zoom), Image.NEAREST)
        base.paste(tile, (px, py), tile)

    font = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 12)
    small = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 11)
    title = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 18)
    paint = ImageDraw.Draw(base)
    for index, row in enumerate(rows, 1):
        px, py = at(row["west"], row["north"])
        wide, deep = row["wide"] * SCALE * zoom, row["deep"] * SCALE * zoom
        if row["wide"] * row["deep"] <= 4:
            paint.ellipse([px - 6, py - 6, px + wide + 5, py + deep + 5], outline=GREEN, width=2)
        else:
            paint.rectangle([px, py, px + wide - 1, py + deep - 1], outline=GREEN, width=2)
        paint.text((px + 3, py + 2), str(index), font=small, fill=GREEN)

    panel = 330
    head, foot = 56, 34
    canvas = Image.new("RGB", (base.size[0] + panel, head + base.size[1] + foot), (250, 250, 248))
    canvas.paste(base, (0, head))
    paint = ImageDraw.Draw(canvas)
    paint.text((12, 10), "His compound with the arches and the fittings added, 6 pixels a block",
               font=title, fill=(15, 15, 15))
    paint.text((12, 34), "Green: what this pass adds. His own pieces are unchanged. Numbers match the list.",
               font=small, fill=(60, 60, 60))
    px, py = base.size[0] + 14, head + 10

    def line(text, face=small, colour=(40, 40, 40), skip=15):
        nonlocal py
        paint.text((px, py), text, font=face, fill=colour)
        py += skip

    line("What this pass adds", font, (15, 15, 15), 20)
    for index, row in enumerate(rows, 1):
        line("%2d  %-22s %3dx%-3d" % (index, row["name"].replace("carn_", ""), row["wide"], row["deep"]))
    py += 6
    line("%d pieces, %s blocks of ground." % (len(rows), format(ground, ",")), font, (15, 15, 15), 20)
    line("The compound goes from %s to %s blocks," % (format(before, ","), format(before + ground, ",")))
    line("%d%% of the shelf's 30,795." % round((before + ground) * 100.0 / 30795))
    py += 6
    line("How each one is placed", font, (15, 15, 15), 20)
    line("An arch stands across each way in: the")
    line("2-deep arms reach the street's two sides.")
    line("The braziers flank the approach and the gate.")
    line("The posts stand 4 blocks inside the gate and")
    line("north of the approach, with a banner on each.")
    line("The bone piles sit at the barrow's south side.")
    py += 6
    line("The arches are the pieces you left out:", font, (120, 30, 30), 20)
    line("each is 16 by 2 blocks and 12 blocks clear,")
    line("so one spans the 10-wide street with 1 block")
    line("to spare on each side.")
    line("Only the two ways in fit one. The east and")
    line("west roads have buildings 1 block from the")
    line("street's edge, so an arch's 3-block arms there")
    line("would stand in a wall. Those two arches wait.")
    paint.text((12, head + base.size[1] + 8),
               "Green outlines and numbers are drawn for this picture only. The PSD holds each addition "
               "as its own layer.", font=small, fill=(60, 60, 60))
    canvas.save(OUT)
    print("wrote", OUT)

    doc = PSDImage.new("RGB", picture.size, color=(250, 250, 248))
    doc.create_pixel_layer(picture, name="the compound as he saved it", top=0, left=0)
    for index, row in enumerate(rows, 1):
        doc.create_pixel_layer(row["art"], name="%02d %s" % (index, row["name"].replace("carn_", "")),
                               top=row["top"], left=row["left"])
    doc.save(PSD)
    print("wrote", PSD)

    back = PSDImage.open(PSD)
    bad = 0
    if len(back) != len(rows) + 1:
        print("layer count %d, wanted %d" % (len(back), len(rows) + 1))
        bad += 1
    for row, layer in zip(rows, list(back)[1:]):
        want = (row["left"], row["top"], row["left"] + row["art"].size[0],
                row["top"] + row["art"].size[1])
        if tuple(layer.bbox) != want:
            print("layer %s at %s, wanted %s" % (layer.name, tuple(layer.bbox), want))
            bad += 1
    print("read back: %d layers, %s" % (len(back), "ok" if not bad else "%d problems" % bad))
    return 1 if (bad or problems) else 0


if __name__ == "__main__":
    sys.exit(main())
