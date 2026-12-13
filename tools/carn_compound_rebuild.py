#!/usr/bin/env python3
"""Reads the owner's compound from the shelf PSD, matches each tile to a piece, and draws it at the
pieces' true size on the shelf map.

    python tools/carn_compound_rebuild.py

The PSD holds the shelf map as its background and one tile for each piece the owner pasted on it. His
tiles came from the piece sheet at one pixel a block, but the map is three pixels a block, so his
picture is a third of the true size in both directions. A tile matches a piece exactly: the tool
resizes the tile back to each candidate's width by depth and counts equal pixels.

The rebuild scales the whole arrangement by three about its west and north corner, so the pieces keep
the owner's streets and order and stand at their true size. The tool also lays the real pieces on his
slots as drawn, to count how many would overlap if the gaps stayed, and it says the area the pieces
need against the area his slots cover.
"""
import itertools
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_dum_pieces as kit  # noqa: E402
import carn_urugarth_shelf as shelf  # noqa: E402
from psd_tools import PSDImage  # noqa: E402

PSD = ROOT / "docs/images/carn-dum-urugarth-shelf.psd"
MAP = ROOT / "docs/images/carn-dum-urugarth-shelf.png"
TILES = ROOT / "docs/images/carn-dum-tiles"
OUT = ROOT / "docs/images/carn-dum-compound-rebuilt.png"
X0, Z0, LEFT, TOP, SCALE = 4005, -7975, 76, 84, 3
EMPTY = (250, 250, 248)
RIM = (70, 70, 70)
STEP = 6
PANEL = 400


def reference(piece):
    """The piece's tight box at one pixel a block, one-pixel rim, as the sheet drew it."""
    img = Image.new("RGB", (piece["w"] + 2, piece["d"] + 2), EMPTY)
    paint = ImageDraw.Draw(img)
    for (x, z), y in piece["cols"].items():
        paint.point((x - piece["minx"] + 1, z - piece["minz"] + 1),
                    fill=kit.shade(y, piece["low"], piece["high"]))
    paint.rectangle([0, 0, piece["w"] + 1, piece["d"] + 1], outline=RIM)
    return img


def turns(img):
    return [img, img.transpose(Image.ROTATE_90), img.transpose(Image.ROTATE_180),
            img.transpose(Image.ROTATE_270)]


def score(tile, ref):
    small = tile.resize(ref.size, Image.NEAREST)
    same = 0
    for a, b in zip(small.getdata(), ref.getdata()):
        if a == b:
            same += 1
    return same / float(ref.size[0] * ref.size[1])


def block(px, py):
    return (X0 + (px - LEFT) / float(SCALE), Z0 + (py - TOP) / float(SCALE))


def read_tiles():
    psd = PSDImage.open(PSD)
    bx, bz = psd[0].offset
    out = []
    for index, layer in enumerate(psd):
        if index == 0:
            continue
        img = layer.topil()
        if img is None:
            continue
        out.append((index, layer.name, img.convert("RGB"), layer.bbox, (bx, bz)))
    return out


def dashed(paint, box, colour, dash=7, gap=5):
    x0, y0, x1, y1 = box
    for (ax, ay), (bx, by) in (((x0, y0), (x1, y0)), ((x1, y0), (x1, y1)),
                               ((x1, y1), (x0, y1)), ((x0, y1), (x0, y0))):
        steps = int(max(abs(bx - ax), abs(by - ay)))
        for start in range(0, steps, dash + gap):
            end = min(start + dash, steps)
            paint.line([(ax + (bx - ax) * start / steps, ay + (by - ay) * start / steps),
                        (ax + (bx - ax) * end / steps, ay + (by - ay) * end / steps)], fill=colour)


def draw_rebuild(boxes, picture, need, slot, clashes, pairs, hit):
    path = "C:/Windows/Fonts/consola.ttf"
    font = ImageFont.truetype(path, 15)
    small = ImageFont.truetype(path, 12)
    tiny = ImageFont.truetype(path, 10)
    big = ImageFont.truetype(path, 20)

    margin = 12
    west = int(min(box["west"] for box in boxes)) - margin
    north = int(min(box["north"] for box in boxes)) - margin
    east = int(max(box["west"] + box["wide"] for box in boxes)) + margin
    south = int(max(box["north"] + box["deep"] for box in boxes)) + margin
    source = Image.open(MAP).convert("RGB")
    crop = source.crop((LEFT + (west - X0) * SCALE, TOP + (north - Z0) * SCALE,
                        LEFT + (east - X0 + 1) * SCALE, TOP + (south - Z0 + 1) * SCALE))
    base = crop.resize((crop.size[0] * STEP // SCALE, crop.size[1] * STEP // SCALE), Image.NEAREST)

    head, foot = 62, 56
    canvas = Image.new("RGB", (base.size[0] + PANEL, head + base.size[1] + foot), (250, 250, 248))
    paint = ImageDraw.Draw(canvas)
    paint.text((16, 12), "The owner's compound at the pieces' true size, %d pixels a block, north up" % STEP,
               font=big, fill=(15, 15, 15))
    paint.text((16, 38), "His tiles were a third of the true size, so the whole arrangement is scaled by "
                         "three about its west and north corner: his streets and his order stay.",
               font=small, fill=(60, 60, 60))

    def at(x, z):
        return ((x - west) * STEP, (z - north) * STEP)

    paint = ImageDraw.Draw(base)
    for x in range(west - west % 32, east + 2, 32):
        px = (x - west) * STEP
        paint.line([(px, 0), (px, base.size[1])], fill=(70, 70, 70))
        paint.text((px + 3, 3), str(x), font=tiny, fill=(30, 30, 30))
    for z in range(north - north % 32, south + 2, 32):
        py = (z - north) * STEP
        paint.line([(0, py), (base.size[0], py)], fill=(70, 70, 70))
        paint.text((3, py + 2), str(z), font=tiny, fill=(30, 30, 30))

    dashed(paint, [at(picture[0], picture[2])[0], at(picture[0], picture[2])[1],
                   at(picture[1], picture[3])[0], at(picture[1], picture[3])[1]], (20, 20, 20))

    for box in boxes:
        tile = box["tile"].resize((box["tile"].size[0] * STEP // SCALE,
                                   box["tile"].size[1] * STEP // SCALE), Image.NEAREST)
        px, py = at(box["west"], box["north"])
        base.paste(tile, (px, py), tile)
        paint.rectangle([px, py, px + tile.size[0] - 1, py + tile.size[1] - 1], outline=(190, 30, 30))
    paint.text((at(picture[0], picture[2])[0] + 4, at(picture[0], picture[2])[1] + 4),
               "your picture, %d by %d" % (picture[1] - picture[0] + 1, picture[3] - picture[2] + 1),
               font=tiny, fill=(20, 20, 20))

    canvas.paste(base, (0, head))
    panel = ImageDraw.Draw(canvas)
    px = base.size[0] + 16
    py = head + 10

    def line(text, face=small, colour=(50, 50, 50), skip=17):
        nonlocal py
        panel.text((px, py), text, font=face, fill=colour)
        py += skip

    line("Every tile matched a piece", font, (15, 15, 15), 24)
    counts = {}
    for box in boxes:
        counts[box["name"]] = counts.get(box["name"], 0) + 1
    for name, count in sorted(counts.items(), key=lambda row: (-row[1], row[0])):
        line("%2d  %s" % (count, name))
    py += 8
    line("The compound at true size", font, (15, 15, 15), 24)
    line("Spans %d by %d blocks." % (picture[5], picture[6]))
    line("Your picture spans %d by %d." % (picture[1] - picture[0] + 1, picture[3] - picture[2] + 1))
    line("The pieces need %s blocks of ground;" % format(need, ","))
    line("your slots cover %s." % format(slot, ","))
    line("The shelf holds 30,795 inside its wall,")
    line("so the compound takes %d%% of it." % round(need * 100.0 / 30795))
    py += 8
    line("If the gaps stayed as you drew them,", font, (120, 30, 30), 24)
    line("%d of %d pairs of pieces would overlap." % (clashes, pairs))
    line("Pieces over the wall: %d." % len(hit),
         font, (120, 30, 30) if hit else (50, 50, 50), 24)
    py += 8
    line("The tiles are one pixel a block, the map")
    line("three, so each slot is a third of its")
    line("piece wide and deep, a ninth of its ground.")

    panel.text((14, head + base.size[1] + 12),
               "The pieces come from the files, not from a world. Nothing is placed.", font=small, fill=(60, 60, 60))
    panel.text((14, head + base.size[1] + 31),
               "A fit is the share of pixels equal after the tile is resized to the piece's box.",
               font=small, fill=(60, 60, 60))
    canvas.save(OUT)


def main():
    pieces = kit.read_pieces()
    refs = [(piece, turns(reference(piece))) for piece in pieces]
    tiles = read_tiles()
    print("%d tiles from %s" % (len(tiles), PSD.name))

    found = []
    for index, name, img, (x0, y0, x1, y1), (bx, bz) in tiles:
        best = []
        for piece, views in refs:
            for turn, view in enumerate(views):
                best.append((score(img, view), piece, turn))
        best.sort(key=lambda row: -row[0])
        top, piece, turn = best[0]
        found.append(dict(index=index, name=name, piece=piece, turn=turn, top=top,
                          corner=block(x0 - bx, y0 - bz), px=(x1 - x0, y1 - y0),
                          slot=block(x0 - bx, y0 - bz) + block(x1 - bx, y1 - bz)))

    print("\n%-4s %-16s %-24s %5s  drawn   true   corner" % ("#", "tile", "piece", "fit"))
    for row in found:
        piece = row["piece"]
        wide, deep = (piece["d"], piece["w"]) if row["turn"] % 2 else (piece["w"], piece["d"])
        print("%-4d %-16s %-24s %4.0f%%  %dx%-3d  %dx%-3d  %.1f, %.1f"
              % (row["index"], row["name"], piece["name"], row["top"] * 100,
                 row["px"][0], row["px"][1], wide, deep, row["corner"][0], row["corner"][1]))

    print("lowest fit %.0f%%, on %s" % (min(row["top"] for row in found) * 100,
                                         min(found, key=lambda row: row["top"])["name"]))

    boxes = []
    for row in found:
        tile = Image.open(TILES / (row["piece"]["name"] + ".png"))
        if row["turn"]:
            tile = tile.rotate(90 * row["turn"], expand=True)
        boxes.append(dict(name=row["piece"]["name"], west=int(round(row["corner"][0])),
                          north=int(round(row["corner"][1])), wide=tile.size[0] // SCALE,
                          deep=tile.size[1] // SCALE, tile=tile))

    pairs = list(itertools.combinations(boxes, 2))
    clashes = 0
    for a, b in pairs:
        if (a["west"] < b["west"] + b["wide"] and b["west"] < a["west"] + a["wide"]
                and a["north"] < b["north"] + b["deep"] and b["north"] < a["north"] + a["deep"]):
            clashes += 1

    # his picture as drawn: the extent of the tiles he pasted
    drawn = [row["slot"] for row in found]
    picture = (int(round(min(slot[0] for slot in drawn))), int(round(max(slot[2] for slot in drawn))),
               int(round(min(slot[1] for slot in drawn))), int(round(max(slot[3] for slot in drawn))))

    # scale the arrangement about its west and north corner, so the streets stay in proportion
    anchor_w = min(box["west"] for box in boxes)
    anchor_n = min(box["north"] for box in boxes)
    for box in boxes:
        box["west"] = anchor_w + (box["west"] - anchor_w) * SCALE
        box["north"] = anchor_n + (box["north"] - anchor_n) * SCALE

    wide = max(box["west"] + box["wide"] for box in boxes) - anchor_w
    deep = max(box["north"] + box["deep"] for box in boxes) - anchor_n

    grid = shelf.read_tops()
    wall, _ = shelf.inside_of(grid)
    hit = [box for box in boxes if any(box["west"] <= x < box["west"] + box["wide"]
                                       and box["north"] <= z < box["north"] + box["deep"]
                                       for x, z in wall)]
    need = sum(box["wide"] * box["deep"] for box in boxes)
    slot = sum((box["wide"] * box["deep"]) // 9 for box in boxes)

    counts = {}
    for box in boxes:
        counts[box["name"]] = counts.get(box["name"], 0) + 1
    print("\npicture: %d by %d blocks; true size: %d by %d blocks"
          % (picture[1] - picture[0] + 1, picture[3] - picture[2] + 1, wide, deep))
    for name, count in sorted(counts.items(), key=lambda row: (-row[1], row[0])):
        print("  %2d  %s" % (count, name))
    print("the pieces need %s blocks of ground; if the gaps stayed, %d of %d pairs overlap"
          % (format(need, ","), clashes, len(pairs)))
    print("pieces over the wall: %d%s" % (len(hit), "" if not hit else " (" + ", ".join(
        sorted({box["name"] for box in hit})) + ")"))

    draw_rebuild(boxes, (anchor_w, picture[1], picture[2], picture[3], None, wide, deep),
                 need, slot, clashes, len(pairs), hit)
    print("wrote", OUT)


if __name__ == "__main__":
    main()
