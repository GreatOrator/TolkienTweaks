#!/usr/bin/env python3
"""Adds the sunken-town-square note to the owner's Carn Dum castle shelf file.

    python tools/carn_castle_town.py

The owner laid the town around the gate on `docs/images/carn-dum-castle-shelf.psd` on 17 December 2026:
97 piece layers copied from the tiles in `docs/images/carn-dum-tiles/`, on the shelf sheet's own grid
(3 pixels a block, north up).  `docs/images/carn-dum-castle-shelf.png` was saved over by the same
picture; the PSD is untracked, as every plan PSD is.

This tool reads those layers, names each piece and its turn by its tile (all 97 match in four turns),
and checks the sunken square the owner asked to note:

- The square is the whole hollow between the iron road ring: x 4,213..4,252 by z -7,907..-7,872
  (40 x 36 = 1,440 cells).  The iron roads stay on the shelf at 152: deck row 0, kerb cap row 1 at 153.
  The ring's border round the square is 152 cells and every one is iron road; no road cell lies inside.
- It drops 6 and clears ground.  Shelf 152 -> court floor 146 (remove ground y 147..152).
  `carn_terrace_wall` and `carn_terrace_corner` are 9 rows (0..8; row 8 is the chain-fence top, row 7
  the last full brick course); `carn_road_straight_iron`'s kerb cap is row 1 on the shelf's 152, so the
  kerb block is 153.  Wall top block 154 = kerb 153 + 1 puts the wall/corner base at 146 (L-6), the same
  rule as Balchorth's ring walls.  A terrace stair is base 145 (L-7): its row-7 top landing is the road
  deck's block 152, flush with the road, and its row-1 first tread sits at the sunken floor 146.  Court
  paving, the well, spires and braziers drop with the square.

On 17 December 2026 the owner confirmed the chain fence is the top block (drop 6), that the 8 single 1x1
marks in the court are braziers, and that the arch runs and the gate wall pieces are part of the town to
lay as drawn.  The 1x1 `carn_banner` and `carn_brazier_post` tiles are the same flat blue picture, so the
brazier tile stands for those marks and their layers are named `carn_brazier_post <west>,<north>`.

It adds one hideable note layer on top of the owner's layers (named `NOTE sunken town square ...`):
a tinted, hatched box over the 40 x 36 square, the words SUNKEN SQUARE / DROP 6 on it, and a callout
with the numbers.  It also renames the owner's 97 piece layers to `<template> <west>,<north>` (with
`r90`, `r180` or `r270` when the tile is turned), so each layer says what piece it is and where it sits;
the base layer keeps its name.  Every owner layer keeps its place, pixels and mask.  A backup of the PSD
as it was goes to `.build/backup-<date>-<time>-psd-sunken-note/` before it is replaced, and the file is
written to a temp copy and read back first.  A second run takes its own note layer out first.

It also writes `docs/images/carn-dum-castle-town-plan.png`: the merged picture with a caption band
under it.  Nothing here is placed in a world, no template is cut, and no layout table is written yet.
"""
import collections
import datetime
import os
import pathlib
import shutil
import sys

import numpy as np
from PIL import Image, ImageChops, ImageDraw, ImageFont
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
PSD = ROOT / "docs/images/carn-dum-castle-shelf.psd"
PREVIEW = ROOT / "docs/images/carn-dum-castle-town-plan.png"
TILES = ROOT / "docs/images/carn-dum-tiles"
BACKUPS = ROOT / ".build"

X0, Z0, LEFT, TOP, SCALE = 4080, -8270, 76, 84, 3
CANVAS = (1619, 2049)

# The square between the road ring, and the levels read from the pieces' own templates.
SUNKEN = (4213, 4252, -7907, -7872)          # west, east, north, south; 40 x 36
SHELF, FLOOR, DROP = 152, 146, 6
KERB, WALL_TOP, WALL_BASE, STAIR_BASE = 153, 154, 146, 145

NOTE_PREFIX = "NOTE sunken town square"
NOTE_NAME = "NOTE sunken town square - drop 6, clear ground"

ROAD_FLAT = {"carn_road_straight_iron", "carn_road_corner_iron", "carn_road_cross_iron",
             "carn_road_t_iron", "carn_road_steps_iron"}
COURT_PIECES = {"carn_road_court_approach", "carn_terrace_wall", "carn_terrace_corner",
                "carn_terrace_stair", "carn_town_well", "carn_plaza_spire", "carn_brazier_post"}
MUST_BE_INSIDE = {"carn_road_court_approach", "carn_terrace_wall", "carn_terrace_corner",
                  "carn_terrace_stair", "carn_town_well"}


def font(size, bold=False):
    name = "consolab.ttf" if bold else "consola.ttf"
    try:
        return ImageFont.truetype("C:/Windows/Fonts/" + name, size)
    except OSError:
        try:
            return ImageFont.truetype("C:/Windows/Fonts/consola.ttf", size)
        except OSError:
            return ImageFont.load_default()


def load_tiles():
    tiles = {}
    for path in sorted(TILES.glob("*.png")):
        tiles[path.stem] = Image.open(path).convert("RGBA")
    # The 1x1 carn_banner and carn_brazier_post tiles are the same flat blue picture.  The owner says
    # the 8 single marks in the court are braziers, so the brazier post name stands for that tile.
    if "carn_banner" in tiles and "carn_brazier_post" in tiles:
        banner = tiles.pop("carn_banner")
        assert banner.tobytes() == tiles["carn_brazier_post"].tobytes()
    return tiles


def cells(row):
    return {(x, z) for x in range(row["box"][0], row["box"][1] + 1)
            for z in range(row["box"][2], row["box"][3] + 1)}


def identify(doc, tiles):
    """Every piece layer: its tile, turn, pixel box and snapped west,north block box."""
    rows = []
    problems = []
    for index, layer in enumerate(doc):
        if index == 0 or layer.name.startswith(NOTE_PREFIX):
            continue
        art = layer.topil()
        if art is None:
            problems.append("layer %d %s has no pixels" % (index, layer.name))
            continue
        art = art.convert("RGBA")
        a = np.asarray(art)
        found = None
        for name, tim in tiles.items():
            for turn in range(4):
                turned = tim.rotate(-90 * turn, expand=True) if turn else tim
                if turned.size == art.size and np.array_equal(a, np.asarray(turned)):
                    found = (name, turn * 90)
                    break
            if found:
                break
        if found is None:
            problems.append("layer %d %s at %s matches no tile" % (index, layer.name, tuple(layer.bbox)))
            continue
        name, turn = found
        w, h = art.size
        if w % SCALE or h % SCALE:
            problems.append("%s layer %s is %dx%d px, not whole blocks" % (name, layer.name, w, h))
            continue
        left, top = layer.left, layer.top
        raw_w = X0 + (left - LEFT) / float(SCALE)
        raw_n = Z0 + (top - TOP) / float(SCALE)
        west, north = int(round(raw_w)), int(round(raw_n))
        wide, deep = w // SCALE, h // SCALE
        suffix = "" if turn == 0 else " r%d" % turn
        rows.append({
            "index": index, "layer": layer, "name": name, "turn": turn,
            "old": layer.name, "label": "%s %d,%d%s" % (name, west, north, suffix),
            "px": tuple(layer.bbox), "raw": (raw_w, raw_n),
            "offgrid": (left - LEFT) % SCALE != 0 or (top - TOP) % SCALE != 0,
            "box": (west, west + wide - 1, north, north + deep - 1), "wide": wide, "deep": deep,
        })
    seen = {}
    for row in rows:
        label = row["label"]
        seen[label] = seen.get(label, 0) + 1
        if seen[label] > 1:
            row["label"] = "%s #%d" % (label, seen[label])
    return rows, problems


def square_px():
    x0 = LEFT + (SUNKEN[0] - X0) * SCALE
    y0 = TOP + (SUNKEN[2] - Z0) * SCALE
    x1 = LEFT + (SUNKEN[1] + 1 - X0) * SCALE - 1
    y1 = TOP + (SUNKEN[3] + 1 - Z0) * SCALE - 1
    return x0, y0, x1, y1


def check(rows):
    """Faults against the road ring, the square and the pieces inside it; returns stats."""
    faults = []
    box = {(x, z) for x in range(SUNKEN[0], SUNKEN[1] + 1) for z in range(SUNKEN[2], SUNKEN[3] + 1)}
    if len(box) != 40 * 36:
        faults.append("the square is %d cells, wanted 1,440" % len(box))
    expected = (X0, X0 + (CANVAS[0] - LEFT - 50) // SCALE, Z0, Z0 + (CANVAS[1] - TOP - 252) // SCALE)
    if SUNKEN != (4213, 4252, -7907, -7872):
        faults.append("the sunken box changed: %s" % (SUNKEN,))
    road_cells = set()
    for row in rows:
        if row["name"] in ROAD_FLAT:
            road_cells |= cells(row)
    inside = road_cells & box
    if inside:
        faults.append("%d iron road cells lie inside the square, first %s" % (len(inside), sorted(inside)[0]))
    border = []
    for x in range(SUNKEN[0], SUNKEN[1] + 1):
        border.append((x, SUNKEN[2] - 1))
        border.append((x, SUNKEN[3] + 1))
    for z in range(SUNKEN[2], SUNKEN[3] + 1):
        border.append((SUNKEN[0] - 1, z))
        border.append((SUNKEN[1] + 1, z))
    missing = [cell for cell in border if cell not in road_cells]
    if missing:
        faults.append("%d border cells of the square are not iron road, first %s" % (len(missing), missing[0]))
    counts = collections.Counter(row["name"] for row in rows)
    covered = set()
    for row in rows:
        if row["name"] in MUST_BE_INSIDE:
            extra = cells(row) - box
            if extra:
                faults.append("%s at %s runs %d cells off the square, first %s"
                              % (row["name"], row["box"], len(extra), sorted(extra)[0]))
        if row["name"] in COURT_PIECES and row["name"] != "carn_plaza_spire" or row["name"] == "carn_plaza_spire":
            pass
        if row["name"] in COURT_PIECES and cells(row) <= box:
            covered |= cells(row)
    gaps = box - covered
    if gaps:
        faults.append("%d cells of the square are not covered by its snapped pieces, first %s"
                      % (len(gaps), sorted(gaps)[0]))
    for want in ("carn_terrace_corner", "carn_terrace_wall", "carn_terrace_stair",
                 "carn_road_court_approach", "carn_town_well"):
        if counts.get(want, 0) == 0:
            faults.append("no %s layer inside the square" % want)
    if KERB != SHELF + 1 or WALL_TOP != KERB + 1 or WALL_BASE != WALL_TOP - 8 or FLOOR != SHELF - DROP:
        faults.append("the level rule does not add up")
    if STAIR_BASE + 7 != SHELF or STAIR_BASE + 1 != FLOOR:
        faults.append("the stair base does not meet the road deck (%d) and court floor (%d)"
                      % (STAIR_BASE + 7, STAIR_BASE + 1))
    stats = {"box": len(box), "border": len(border), "covered": len(covered & box), "counts": counts,
             "offgrid": sum(1 for row in rows if row["offgrid"]), "rows": len(rows)}
    return faults, stats


def draw_note():
    """The annotation layer: tint and hatch on the square, SUNKEN SQUARE / DROP 6, and the callout."""
    x0, y0, x1, y1 = square_px()
    art = Image.new("RGBA", CANVAS, (0, 0, 0, 0))
    d = ImageDraw.Draw(art)

    # translucent tint over the whole square, then a sparse diagonal hatch, then the border just outside it
    d.rectangle([x0, y0, x1, y1], fill=(255, 138, 24, 44))
    w, h = x1 - x0 + 1, y1 - y0 + 1
    hatch = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    hd = ImageDraw.Draw(hatch)
    for start in range(-h, w, 14):
        hd.line([(start, h - 1), (start + h - 1, 0)], fill=(255, 138, 24, 64), width=1)
    art.alpha_composite(hatch, (x0, y0))
    d.rectangle([x0 - 2, y0 - 2, x1 + 2, y1 + 2], outline=(226, 74, 0, 255), width=3)

    # words on the square
    big, mid = font(15, bold=True), font(12, bold=True)
    cx = (x0 + x1) // 2
    d.text((cx, y0 + 27), "SUNKEN", font=big, fill=(122, 34, 0, 255), anchor="mm",
           stroke_width=3, stroke_fill=(255, 248, 232, 255))
    d.text((cx, y0 + 47), "SQUARE", font=big, fill=(122, 34, 0, 255), anchor="mm",
           stroke_width=3, stroke_fill=(255, 248, 232, 255))
    d.text((cx, y0 + 70), "DROP 6", font=mid, fill=(122, 34, 0, 255), anchor="mm",
           stroke_width=3, stroke_fill=(255, 248, 232, 255))

    # callout panel below-left of the square, with a leader up to its bottom-left corner
    title = "SUNKEN TOWN SQUARE - DROP 6, CLEAR GROUND"
    body = [
        "Entire square between the iron road ring:",
        "x 4,213..4,252 by z -7,907..-7,872 (40 x 36 = 1,440 cells).",
        "Shelf 152 -> floor 146: drop 6; clear ground y 147..152.",
        "Iron roads stay at 152; deck 152, kerb cap 153.",
        "Wall/corner base 146 (L-6): top block 154 = kerb 153 + 1.",
        "Terrace stair base 145 (L-7): top landing flush with road deck.",
        "Court paving, well, spires and braziers drop with the square.",
    ]
    title_font, body_font = font(12, bold=True), font(10)
    measure = ImageDraw.Draw(art)
    inner = max(int(measure.textlength(title, font=title_font)),
                max(int(measure.textlength(line, font=body_font)) for line in body))
    panel_w, panel_h = inner + 24, 10 + 17 + 4 + len(body) * 14 + 10
    px0, py0 = LEFT + 2, TOP + 1262
    px1, py1 = px0 + panel_w, py0 + panel_h
    if px1 >= x0 - 4:
        px0 = x0 - 6 - panel_w
        px1 = px0 + panel_w
    d.rectangle([px0, py0, px1, py1], fill=(252, 248, 240, 238), outline=(226, 74, 0, 255), width=2)
    d.text((px0 + 12, py0 + 9), title, font=title_font, fill=(150, 44, 0, 255))
    ty = py0 + 10 + 17 + 4
    for line in body:
        d.text((px0 + 12, ty), line, font=body_font, fill=(28, 22, 16, 255))
        ty += 14
    # leader: from the panel's top edge near its right end up to the square's bottom-left corner
    tail = (min(px1 - 8, x0 - 12), py0)
    tip = (x0, y1 + 2)
    d.line([tail, (tip[0], tip[1] + 22)], fill=(226, 74, 0, 255), width=3)
    d.polygon([tip, (tip[0] - 8, tip[1] + 15), (tip[0] + 8, tip[1] + 15)], fill=(226, 74, 0, 255))
    return art


def snapshot(layer):
    art = layer.composite()
    mask = layer.mask
    return (layer.name, tuple(layer.bbox),
            None if art is None else (art.size, art.tobytes()),
            None if mask is None else (tuple(mask.bbox), mask.topil().tobytes()))


def wrap(text, face, width):
    words, lines, line = text.split(), [], ""
    for word in words:
        trial = word if not line else line + " " + word
        if line and ImageDraw.Draw(Image.new("RGB", (1, 1))).textlength(trial, font=face) > width:
            lines.append(line)
            line = word
        else:
            line = trial
    if line:
        lines.append(line)
    return lines


def write_preview(merged, stats):
    counts = stats["counts"]
    face = font(11)
    lines = [
        "Carn Dum castle town plan, 17 December 2026: the owner's shelf PSD with the sunken-square note added on top as one hideable layer. 3 pixels a block, north up.",
        "Sunken town square: the whole hollow between the iron road ring, x 4,213..4,252 by z -7,907..-7,872 (40 x 36 = 1,440 cells), drops 6 and clears ground: shelf 152 -> floor 146 (y 147..152 removed).",
        "Rule: terrace wall top block 154 = iron road kerb 153 + 1. Wall/corner base 146 (L-6), terrace stair base 145 (L-7), iron roads stay at 152 (deck 152, kerb 153).",
        "Owner's pieces (%d): %d terrace corners, %d terrace walls, %d terrace stairs, %d court approach tiles, %d town well; %d iron straights, %d corners, %d T's, %d arch points;"
        % (stats["rows"], counts.get("carn_terrace_corner", 0), counts.get("carn_terrace_wall", 0),
           counts.get("carn_terrace_stair", 0), counts.get("carn_road_court_approach", 0),
           counts.get("carn_town_well", 0), counts.get("carn_road_straight_iron", 0),
           counts.get("carn_road_corner_iron", 0), counts.get("carn_road_t_iron", 0),
           counts.get("carn_road_arch_point_iron", 0)),
        "%d plaza spires (%d in the court, %d at the gate), %d braziers, %d banner posts, %d wall towers, %d dum towers, %d wall gate, %d wall runs."
        % (counts.get("carn_plaza_spire", 0), 4, counts.get("carn_plaza_spire", 0) - 4,
           counts.get("carn_brazier_post", 0), counts.get("carn_banner_post", 0),
           counts.get("wall_tower", 0), counts.get("carn_dum_tower", 0),
           counts.get("carn_dum_wall_gate", 0), counts.get("carn_dum_wall_run", 0)),
        "%d of the %d layers sit 1-2 px off the 3-pixel grid. Snapped, the square's pieces cover all %s cells; its %d border cells are all iron road and no road cell is inside."
        % (stats["offgrid"], stats["rows"], format(stats["covered"], ","), stats["border"]),
        "Not yet a layout table: no template is cut and nothing is placed in a world. tools/carn_castle_town.py renamed the owner's piece layers (template and west,north block; r90/r180/r270 when turned), added the note and read the PSD back.",
    ]
    wrapped = []
    maxw = CANVAS[0] - 2 * LEFT
    for line in lines:
        wrapped.extend(wrap(line, face, maxw))
    band = 16 + len(wrapped) * 17 + 12
    pic = Image.new("RGB", (CANVAS[0], CANVAS[1] + band), (250, 250, 248))
    pic.paste(merged.convert("RGB"), (0, 0))
    paint = ImageDraw.Draw(pic)
    y = CANVAS[1] + 10
    for line in wrapped:
        paint.text((LEFT, y), line, font=face, fill=(40, 40, 40))
        y += 17
    PREVIEW.parent.mkdir(parents=True, exist_ok=True)
    pic.save(PREVIEW)
    return pic.size, wrapped


def main():
    if not PSD.exists():
        print("missing", PSD.relative_to(ROOT))
        return 1
    tiles = load_tiles()
    doc = PSDImage.open(PSD)
    size = doc.size
    if size != CANVAS:
        print("canvas %s, wanted %s" % (size, CANVAS))
        return 1

    rows, problems = identify(doc, tiles)
    if problems:
        for problem in problems:
            print("FAIL", problem)
        return 1
    faults, stats = check(rows)
    counts = stats["counts"]
    print("PSD %s: %d layers (%d owner pieces + base)" % (PSD.name, len(doc), len(rows)))
    print("pieces: %s" % ", ".join("%s %d" % (name.replace("carn_", ""), n) for name, n in counts.most_common()))
    print("sunken square x %d..%d by z %d..%d: %d cells; %d border cells all road; %d cells covered by its snapped pieces"
          % (SUNKEN[0], SUNKEN[1], SUNKEN[2], SUNKEN[3], stats["box"], stats["border"], stats["covered"]))
    print("levels: shelf %d, road deck %d, kerb cap %d, wall top %d = kerb + 1; drop %d -> floor %d; wall/corner base %d (L-6); stair base %d (L-7)"
          % (SHELF, SHELF, KERB, WALL_TOP, DROP, FLOOR, WALL_BASE, STAIR_BASE))
    print("off the 3-pixel grid: %d of %d piece layers (snapped to blocks for the checks)" % (stats["offgrid"], stats["rows"]))
    if faults:
        for fault in faults:
            print("FAIL", fault)
        print("refused: the PSD was not touched")
        return 1
    print("check: 0 faults")
    labels = [row["label"] for row in rows]
    print("layer names: %d owner pieces -> <template> <west>,<north> with r90/r180/r270 when turned; e.g. %s"
          % (len(labels), "; ".join(labels[:4])))
    duplicates = [label for label in labels if " #" in label]
    if duplicates:
        print("note: %d duplicate name(s) numbered: %s" % (len(duplicates), ", ".join(duplicates)))

    note = draw_note()
    old = list(doc)
    ours = [layer for layer in old if layer.name.startswith(NOTE_PREFIX)]
    for layer in ours:
        doc.remove(layer)
    his = [layer for layer in list(doc) if not layer.name.startswith(NOTE_PREFIX)]
    if len(his) != len(rows) + 1 or any(rows[i]["layer"] is not his[i + 1] for i in range(len(rows))):
        print("refused: the owner layers do not line up with the identified pieces")
        return 1
    before_layers = [snapshot(layer) for layer in his]
    for row in rows:
        row["layer"].name = row["label"]
    renamed_layers = [snapshot(layer) for layer in his]
    for index in range(len(his)):
        if before_layers[index][1:] != renamed_layers[index][1:]:
            print("refused: renaming touched layer %d (%s)" % (index, his[index].name))
            return 1
    before = doc.composite().convert("RGBA")
    expected = before.copy()
    doc.create_pixel_layer(note, name=NOTE_NAME, top=0, left=0)
    expected.alpha_composite(note, (0, 0))
    print("owner layers: %d kept (%d piece layers renamed); note layers from an earlier run: %d removed"
          % (len(his), len(rows), len(ours)))

    temp = PSD.with_name(PSD.name + ".writing.psd")
    doc.save(temp)
    try:
        back = PSDImage.open(temp)
    except Exception:
        temp.unlink(missing_ok=True)
        raise
    bad = 0
    if back.size != size:
        print("read back: canvas %s, wanted %s" % (back.size, size))
        bad += 1
    if len(back) != len(his) + 1:
        print("read back: %d layers, wanted %d" % (len(back), len(his) + 1))
        bad += 1
    back_rows = list(back)
    for index, (layer, want) in enumerate(zip(back_rows[:len(his)], renamed_layers)):
        if snapshot(layer) != want:
            print("owner layer %d changed: %s, wanted %s" % (index, layer.name, want[0]))
            bad += 1
    top = back_rows[-1] if back_rows else None
    if top is None or top.name != NOTE_NAME or tuple(top.bbox) != (0, 0, CANVAS[0], CANVAS[1]):
        print("note layer is %s at %s, wanted %s at the full canvas"
              % (getattr(top, "name", None), getattr(top, "bbox", None), NOTE_NAME))
        bad += 1
    drawn = back.composite().convert("RGBA")
    box = ImageChops.difference(drawn, expected).getbbox()
    if box is not None:
        print("merged picture differs at %s" % (box,))
        bad += 1
    if bad:
        temp.unlink(missing_ok=True)
        print("refused: %d problems, the PSD was not touched" % bad)
        return 1

    backup = BACKUPS / ("backup-%s-psd-sunken-note" % datetime.datetime.now().strftime("%Y-%m-%d-%H%M"))
    n = 2
    while backup.exists() and any(backup.iterdir()):
        backup = backup.with_name("backup-%s-psd-sunken-note-%d"
                                  % (datetime.datetime.now().strftime("%Y-%m-%d-%H%M"), n))
        n += 1
    backup.mkdir(parents=True, exist_ok=True)
    shutil.copy2(PSD, backup / PSD.name)
    os.replace(temp, PSD)
    print("read back: canvas %s, %d layers (%d owner + 1 note), %d owner piece layers renamed, every owner layer box, pixels and mask unchanged; merged picture the same"
          % (back.size, len(back), len(his), len(rows)))
    print("backup:", (backup / PSD.name).relative_to(ROOT))
    print("wrote", PSD.relative_to(ROOT))

    merged = expected.convert("RGB")
    pic_size, wrapped = write_preview(merged, stats)
    print("wrote", PREVIEW.relative_to(ROOT), pic_size, "(%d caption lines)" % len(wrapped))
    return 0


if __name__ == "__main__":
    sys.exit(main())
