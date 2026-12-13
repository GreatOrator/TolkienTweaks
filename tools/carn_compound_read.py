#!/usr/bin/env python3
"""Reads the owner's saved compound PSD and says what each layer is, where it stands, and how full
the shelf is.

    python tools/carn_compound_read.py [file.psd]

The file he saved holds the shelf map and one see-through layer for each piece, its tight box at three
pixels a block. Some layers lost their name in his editor, so this tool matches every layer's pixels
against the kit's pieces and their four turns. It prints the fit, the piece's side in blocks, and the
piece's west and north block. Then it counts the ground the pieces take, the pairs that overlap, and
the pieces that cross the wall, and it draws the compound with each layer numbered.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_compound_rebuild as rebuild  # noqa: E402
import carn_dum_pieces as kit  # noqa: E402

PSD = ROOT / "docs/images/carn-dum-compound-true-size.psd"
OUT = ROOT / "docs/images/carn-dum-compound-named.png"
SCALE = 3
LEFT, TOP = rebuild.LEFT, rebuild.TOP
X0, Z0 = rebuild.X0, rebuild.Z0
EMPTY = (250, 250, 248)
MAPS = ("shelf map", "shelf map copy")


def tight(piece):
    """The piece's tight box as its block colours, rows of north to south."""
    grid = [[EMPTY] * piece["w"] for _ in range(piece["d"])]
    for (x, z), top in piece["cols"].items():
        grid[z - piece["minz"]][x - piece["minx"]] = kit.shade(top, piece["low"], piece["high"])
    return grid


def turn(grid):
    """A block grid turned a quarter clockwise."""
    deep, wide = len(grid), len(grid[0])
    return [[grid[deep - 1 - c][r] for c in range(deep)] for r in range(wide)]


def turns(grid):
    """The four turns of a block grid, then the four turns of its mirror, as an editor offers."""
    flat = [row[::-1] for row in grid]
    return [grid, turn(grid), turn(turn(grid)), turn(turn(turn(grid))),
            flat, turn(flat), turn(turn(flat)), turn(turn(turn(flat)))]


def flat(img):
    """His layer as RGB, see-through pixels taken as the sheet's empty colour."""
    img = img.convert("RGBA")
    out = Image.new("RGB", img.size, EMPTY)
    out.paste(img, (0, 0), img)
    return out


def cells(crop):
    """His layer as its block colours: the middle pixel of each square of three."""
    w, h = crop.size
    wide, deep = max(1, round(w / float(SCALE))), max(1, round(h / float(SCALE)))
    grid = []
    for j in range(deep):
        row = []
        for i in range(wide):
            row.append(crop.getpixel((min(i * SCALE + SCALE // 2, w - 1),
                                      min(j * SCALE + SCALE // 2, h - 1))))
        grid.append(row)
    return grid


def fit(mine, ref):
    """The share of blocks whose colour is the piece's colour."""
    deep, wide = len(ref), len(ref[0])
    if len(mine) != deep or len(mine[0]) != wide:
        return 0.0
    same = sum(1 for j in range(deep) for i in range(wide) if mine[j][i] == ref[j][i])
    return same / float(deep * wide)


STREET = ("road", "boardwalk", "terrace")
FITTING = ("plaza_spire", "town_well", "banner", "brazier", "arch", "barrow", "gate_green",
           "bone_pile", "token", "crown", "roof", "gallery", "steps")


def kind_of(name):
    """Street, ground-fitting or building, from the piece's name."""
    if any(part in name for part in STREET):
        return "street"
    if any(part in name for part in FITTING):
        return "fitting"
    return "building"


COLOUR = {"street": (40, 90, 200), "building": (200, 30, 30), "fitting": (20, 140, 60)}


def read(path):
    """Every piece layer of the file, matched and placed in blocks."""
    pieces = kit.read_pieces()
    refs = [(piece, turns(tight(piece))) for piece in pieces]
    psd = PSDImage.open(path)
    rows = []
    for layer in psd:
        if layer.name.lower() in MAPS:
            continue
        img = layer.topil()
        if img is None:
            continue
        art = flat(img)
        box = art.getbbox()
        if box is None or (box[2] - box[0]) * (box[3] - box[1]) > psd.width * psd.height * 0.9:
            continue
        crop = art.crop(box)
        mine = cells(crop)
        wide, deep = len(mine[0]), len(mine)
        best = sorted(((fit(mine, view), piece, turn) for piece, views in refs
                       for turn, view in enumerate(views)
                       if len(view) == deep and len(view[0]) == wide), key=lambda row: -row[0])
        score, piece, turn = best[0] if best else (0.0, None, 0)
        turn = turn % 4
        name = piece["name"] if piece else "unknown"
        rows.append(dict(layer=layer.name, piece=piece, name=name, kind=kind_of(name),
                         turn=turn, fit=score, left=box[0] + layer.left, top=box[1] + layer.top,
                         wide=wide, deep=deep, crop=crop))
    return rows


def main():
    path = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else PSD
    rows = read(path)
    print("%d piece layers in %s" % (len(rows), path.name))
    print("%-22s %-22s %5s %8s %10s %10s" % ("layer", "piece", "fit", "blocks", "west", "north"))
    for row in rows:
        row["west"] = X0 + (row["left"] - LEFT) // SCALE
        row["north"] = Z0 + (row["top"] - TOP) // SCALE
        print("%-22s %-22s %4.0f%% %4dx%-3d %10d %10d"
              % (row["layer"][:22], (row["piece"] or {"name": "unknown"})["name"],
                 row["fit"] * 100, row["wide"], row["deep"], row["west"], row["north"]))

    weak = [row for row in rows if row["fit"] < 0.80]
    print("lowest fit %.0f%%" % (min(row["fit"] for row in rows) * 100))
    if weak:
        print("weak matches:", ", ".join("%s (%.0f%%)" % (row["layer"], row["fit"] * 100) for row in weak))

    counts = {}
    for row in rows:
        name = (row["piece"] or {"name": "unknown"})["name"]
        counts[name] = counts.get(name, 0) + 1
    for name, count in sorted(counts.items(), key=lambda item: (-item[1], item[0])):
        print("  %2d  %s" % (count, name))

    pairs = clashes = 0
    bad = []
    for i in range(len(rows)):
        for j in range(i + 1, len(rows)):
            a, b = rows[i], rows[j]
            pairs += 1
            wide = min(a["west"] + a["wide"], b["west"] + b["wide"]) - max(a["west"], b["west"])
            deep = min(a["north"] + a["deep"], b["north"] + b["deep"]) - max(a["north"], b["north"])
            if wide > 0 and deep > 0:
                clashes += 1
                bad.append((a, b, wide * deep))
    print("overlaps, biggest first:")
    for a, b, area in sorted(bad, key=lambda row: -row[2]):
        print("  %s at %d, %d crosses %s at %d, %d by %d blocks"
              % (a["name"], a["west"], a["north"], b["name"], b["west"], b["north"], area))

    wall = rebuild.shelf.inside_of(rebuild.shelf.read_tops())[0]
    hit = [row for row in rows if any(row["west"] <= x < row["west"] + row["wide"]
                                     and row["north"] <= z < row["north"] + row["deep"]
                                     for x, z in wall)]
    ground = sum(row["wide"] * row["deep"] for row in rows)
    print("ground by kind: " + ", ".join(
        "%s %s (%d%%)" % (kind, format(sum(row["wide"] * row["deep"] for row in rows
                                          if row["kind"] == kind), ","),
                           round(sum(row["wide"] * row["deep"] for row in rows
                                     if row["kind"] == kind) * 100.0 / 30795))
        for kind in ("building", "street", "fitting")))
    west = min(row["west"] for row in rows)
    north = min(row["north"] for row in rows)
    east = max(row["west"] + row["wide"] for row in rows)
    south = max(row["north"] + row["deep"] for row in rows)
    print("spans x %d..%d by z %d..%d, %d by %d blocks"
          % (west, east, north, south, east - west, south - north))
    print("the pieces take %s blocks of ground, %d%% of the shelf's 30,795"
          % (format(ground, ","), round(ground * 100.0 / 30795)))
    print("%d of %d pairs overlap" % (clashes, pairs))
    print("pieces over the wall: %d" % len(hit))
    for row in hit:
        over = [(x, z) for x, z in wall if row["west"] <= x < row["west"] + row["wide"]
                and row["north"] <= z < row["north"] + row["deep"]]
        print("  %s at %d, %d puts %d blocks over the wall, x %d..%d by z %d..%d"
              % (row["name"], row["west"], row["north"], len(over),
                 min(x for x, z in over), max(x for x, z in over),
                 min(z for x, z in over), max(z for x, z in over)))

    font = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 12)
    source = PSDImage.open(path).composite().convert("RGB")
    margin = 6
    crop = source.crop((LEFT + (west - margin - X0) * SCALE, TOP + (north - margin - Z0) * SCALE,
                        LEFT + (east + margin - X0) * SCALE, TOP + (south + margin - Z0) * SCALE))
    zoom = 2
    base = crop.resize((crop.size[0] * zoom, crop.size[1] * zoom), Image.NEAREST)
    paint = ImageDraw.Draw(base)

    def at(x, z):
        return ((x - west + margin) * SCALE * zoom, (z - north + margin) * SCALE * zoom)

    for row in rows:
        px, py = at(row["west"], row["north"])
        paint.rectangle([px, py, px + row["wide"] * SCALE * zoom - 1,
                         py + row["deep"] * SCALE * zoom - 1], outline=COLOUR[row["kind"]])
    head, foot = 46, 26
    canvas = Image.new("RGB", (base.size[0], head + base.size[1] + foot), (250, 250, 248))
    canvas.paste(base, (0, head))
    title = ImageFont.truetype("C:/Windows/Fonts/consola.ttf", 18)
    paint = ImageDraw.Draw(canvas)
    paint.text((12, 10), "His compound as saved: %d pieces, %d by %d blocks, %d%% of the shelf"
               % (len(rows), east - west, south - north, round(ground * 100.0 / 30795)), font=title)
    paint.text((12, head + base.size[1] + 6),
               "Blue: street. Red: building. Green: fitting. West %d, north %d. %d pairs overlap; "
               "%d pieces cross the wall." % (west, north, clashes, len(hit)),
               font=font, fill=(40, 40, 40))
    canvas.save(OUT)
    print("wrote", OUT)
    return 0


if __name__ == "__main__":
    sys.exit(main())
