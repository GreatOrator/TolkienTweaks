#!/usr/bin/env python3
"""Writes Himbar's layout as the Java table the world raises, and checks every piece of it.

    python tools/carn_himbar_java.py            # write the table and say what it holds
    python tools/carn_himbar_java.py --check    # say what it would write, write nothing

There is one Himbar layout in this repo and it is the finished layered file,
`docs/images/carn-dum-himbar-true-size.psd`. This tool reads every piece layer of it, names the piece and its
turn by matching its blocks against the kit, and writes `CarnHimbar.LOTS` - one line per piece: the template,
the block of its west and north corner, and its turn. `Sites` reads the table and stands each piece when a
player is near it, the same way it stands `CarnUrugarth.LOTS`.
"""
import pathlib
import sys

from PIL import Image
from psd_tools import PSDImage

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_compound_read as read  # noqa: E402
import carn_dum_pieces as kit  # noqa: E402
import carn_himbar_dense as dense  # noqa: E402

PSD = ROOT / "docs/images/carn-dum-himbar-true-size.psd"
OUT = ROOT / "src/main/java/com/greatorator/tolkienmobs/faction/CarnHimbar.java"
TEMPLATES = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
SCALE = 3
# The canvas the layered file is drawn on, from `carn_himbar_psd.py`.
X0, Z0, LEFT, TOP = 4400, -8060, 56, 104
EMPTY = (250, 250, 248)
TURN = {0: "NONE", 1: "CLOCKWISE_90", 2: "CLOCKWISE_180", 3: "COUNTERCLOCKWISE_90"}
# The layered file is drawn in the plan's cool palette, and the fittings in the warm one, so a layer is named by
# matching its blocks against the kit in those colours.
COOL = [(216, 226, 240), (174, 192, 216), (132, 154, 184), (94, 116, 148), (60, 78, 106)]
WARM = {
    "carn_banner_post": [(158, 154, 148), (128, 122, 116), (98, 92, 86), (66, 60, 54), (40, 36, 32)],
    "carn_banner": [(232, 116, 108), (206, 74, 66), (170, 44, 40), (128, 26, 26), (86, 16, 18)],
    "carn_bone_pile": [(252, 248, 236), (234, 228, 210), (208, 200, 180), (176, 168, 148), (140, 132, 116)],
}


def art(layer):
    """The layer's blocks as RGB, with its see-through part kept - the file holds that part as a layer mask."""
    img = layer.topil().convert("RGBA")
    if layer.mask is not None:
        mask = layer.mask.topil().convert("L")
        if mask.size != img.size:
            mask = mask.resize(img.size)
        img.putalpha(mask)
    out = Image.new("RGB", img.size, EMPTY)
    out.paste(img, (0, 0), img)
    return out


def tight(piece):
    """The piece's tight box as its block colours, in the palette the layered file is drawn in."""
    grid = [[EMPTY] * piece["w"] for _ in range(piece["d"])]
    ramp = WARM.get(piece["name"], COOL)
    for (x, z), top in piece["cols"].items():
        grid[z - piece["minz"]][x - piece["minx"]] = dense.shade(top, piece["low"], piece["high"], ramp)
    return grid


def pieces():
    """Every piece of the kit, with its four turns and their mirrors as block colours."""
    return [(piece, read.turns(tight(piece))) for piece in kit.read_pieces()]


def layers(path):
    """Every piece layer of the file, named and placed in blocks, with the turn that fits it best."""
    refs = pieces()
    views_of = {piece["name"]: views for piece, views in refs}
    psd = PSDImage.open(path)
    rows = []
    for layer in psd:
        left, top, right, bottom = tuple(layer.bbox)
        if (left, top, right, bottom) == (0, 0, psd.width, psd.height):
            continue  # a ground layer lies under everything
        image = art(layer)
        box = image.getbbox()
        if box is None:
            continue
        crop = image.crop(box)
        mine = read.cells(crop)
        wide, deep = len(mine[0]), len(mine)
        fitting = sorted(((read.fit(mine, view), piece, turn) for piece, views in refs
                          for turn, view in enumerate(views)
                          if len(view) == deep and len(view[0]) == wide), key=lambda row: -row[0])
        score, piece, turn = fitting[0] if fitting else (0.0, None, 0)
        # A layer he named after a piece is that piece, whatever the colours say; only his duplicated layers are
        # named by their blocks, and their size settles it - a trebuchet and a siege tower have one size each.
        label = layer.name.split(" ", 1)[-1].split(" ")[0]
        if label in views_of:
            piece = next(one for one, _ in refs if one["name"] == label)
            views = [(read.fit(mine, view), index) for index, view
                     in enumerate(views_of[label])
                     if len(view) == deep and len(view[0]) == wide]
            # A tie goes to the plain turn: a mirrored view is a picture a rotation cannot make.
            turn = max(views, key=lambda item: (item[0], -item[1]))[1] if views else 0
        name = piece["name"] if piece else "unknown"
        rows.append(dict(layer=layer.name, name=name, kind=read.kind_of(name), view=turn,
                         turn=turn % 4, mirrored=turn >= 4, fit=score,
                         west=X0 + round((box[0] + left - LEFT) / float(SCALE)),
                         north=Z0 + round((box[1] + top - TOP) / float(SCALE)), wide=wide, deep=deep))
    return rows


def main(check_only):
    rows = layers(PSD)
    problems = 0
    print("%d pieces in %s" % (len(rows), PSD.name))

    unknown = [row for row in rows if row["name"] == "unknown"]
    for row in unknown:
        print("no piece fits layer %s" % row["layer"])
        problems += 1
    missing = sorted({row["name"] for row in rows if not (TEMPLATES / (row["name"] + ".nbt")).exists()})
    for name in missing:
        print("no template: tolkienmobs:carndum/%s" % name)
        problems += 1
    weak = [row for row in rows if row["fit"] < 0.80]
    for row in weak:
        print("weak fit %.0f%%: %s is %s at %d, %d, drawn %dx%d"
              % (row["fit"] * 100, row["layer"], row["name"], row["west"], row["north"],
                 row["wide"], row["deep"]))
    mirrored = [row for row in rows if row["mirrored"]]
    if mirrored:
        print("%d pieces are placed mirrored, which a turn cannot make: %s"
              % (len(mirrored), ", ".join(sorted({row["name"] for row in mirrored}))))

    counts = {}
    for row in rows:
        counts[row["name"]] = counts.get(row["name"], 0) + 1
    for name, count in sorted(counts.items(), key=lambda item: (-item[1], item[0])):
        print("  %2d  %s" % (count, name))
    lowest = min((row["fit"] for row in rows), default=1.0)
    print("lowest fit %.0f%%" % (lowest * 100))
    print("check: %s" % ("ok" if not problems else "%d problems" % problems))

    # The roads go down in the order `Sites.roadRank` lays them: straight runs, corners, T-junctions, crossings,
    # steps, and last the arch points - so every junction lies over the runs it meets and not under them.
    rank = {"carn_road_straight": 0, "carn_road_corner": 1, "carn_road_t": 2, "carn_road_cross": 3,
            "carn_road_steps": 4, "carn_road_arch_point": 5}
    rows.sort(key=lambda row: (("street", "building", "fitting").index(row["kind"]), rank.get(row["name"], 5),
                               row["name"], row["west"], row["north"]))
    lines = ['            new CarnUrugarth.Lot("tolkienmobs:carndum/%s", %d, %d, Rotation.%s),'
             % (row["name"], row["west"], row["north"], TURN[row["turn"]]) for row in rows]
    lines[-1] = lines[-1].rstrip(",") + ");"
    table = "\r\n".join(lines)

    if check_only:
        print("would write %d lines, the first three:" % len(rows))
        print("\r\n".join(table.split("\r\n")[:3]))
        return 1 if problems else 0

    source = JAVA.replace("@COUNT@", str(len(rows))).replace("@TABLE@", table)
    OUT.write_bytes(source.replace("\r\n", "\n").replace("\n", "\r\n").encode("utf-8"))
    print("wrote", OUT)
    print("%d lines, %d bytes" % (len(rows), OUT.stat().st_size))
    return 1 if problems else 0


JAVA = '''package com.greatorator.tolkienmobs.faction;

import java.util.List;
import net.minecraft.world.level.block.Rotation;

/**
 * Himbar, piece by piece, as the owner left it in the layered file on 14 December 2026.
 * <p>
 * The layout is the finished layered file, {@code docs/images/carn-dum-himbar-true-size.psd}: his own adjustment
 * of the town with the extra banners and bone piles on top. {@code tools/carn_himbar_java.py} reads every piece
 * layer of it, names the piece and its turn by matching its blocks against the kit, and writes this table.
 * <p>
 * A lot is the block of the piece's west and north corner as he drew it, and the turn it takes there. Every
 * piece's box is the template's own turned size, so the shelf's ground decides the height and nothing here does.
 * {@code Sites} reads the table the way it reads {@code CarnUrugarth.LOTS}, and stands each piece when a player
 * is near it.
 */
public final class CarnHimbar {

    /** The town's @COUNT@ pieces, streets first and the fittings last, so a fitting stands on a finished street. */
    public static final List<CarnUrugarth.Lot> LOTS = List.of(
@TABLE@

    private CarnHimbar() {}
}
'''


if __name__ == "__main__":
    sys.exit(main("--check" in sys.argv))
