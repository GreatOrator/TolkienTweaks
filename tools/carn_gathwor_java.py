#!/usr/bin/env python3
"""Writes Gath Wor's dense layout as the Java table the world raises, and checks every piece of it.

    python tools/carn_gathwor_java.py            # write the table and say what it holds
    python tools/carn_gathwor_java.py --check    # say what it would write, write nothing

The layout is the plan of `tools/carn_gathwor_plan.py` on the shelf of `tools/carn_gathwor_shelf.py`:
166 pieces - 55 buildings, 44 road pieces, 6 paved court pieces and 61 decor - on the flat at 136
inside the ring. This tool reads the plan's own lists (ROADS, COURTS, BUILDINGS, DECOR), checks
every piece against the plan and its checks, and writes `CarnGathwor.LOTS` - one line per piece:
the template, the block of its west and north corner, and its turn. `Sites.lots` reads it graded,
the way it reads CarnHimbar.LOTS: the road and court pieces deck at 137 over the flat's own course
and every other piece stands on the lowest ground under its footprint. The hold mouth is seated at
136 on the bank; the template's own air cuts the bank's 801 cells and its face rises 18 courses to
154. The wall gate stands on the ring's gate at 136.
"""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_gathwor_plan as plan  # noqa: E402
import carn_gathwor_shelf as shelf  # noqa: E402
import grab_build as gb  # noqa: E402

TEMPLATES = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
OUT = ROOT / "src/main/java/com/greatorator/tolkienmobs/faction/CarnGathwor.java"
ID = "tolkienmobs:carndum/"
TURNS = ("NONE", "CLOCKWISE_90", "CLOCKWISE_180", "COUNTERCLOCKWISE_90")


def footprint(turn, size):
    """The (wide, deep) footprint in blocks of a template of size [x, y, z] at a turn."""
    return (size[2], size[0]) if turn in ("CLOCKWISE_90", "COUNTERCLOCKWISE_90") else (size[0], size[2])


def lots():
    """The plan's pieces in table order: the roads, the courts, the buildings, then the decor, banners before their posts."""
    out = []
    for kind, items in (("road", plan.ROADS), ("court", plan.COURT_PIECES), ("building", plan.BUILDINGS),
                        ("decor", plan.DECOR)):
        if kind == "decor":
            # A banner sits on its post's centre cell. It goes down before the post, as Himbar's table does, so
            # the post's own centre and the banner its template carries on top stand over it.
            items = [p for p in items if p[0] == "carn_banner"] + [p for p in items if p[0] != "carn_banner"]
        for piece in items:
            stem, west, north = piece[0], piece[1], piece[2]
            turn = piece[3] if len(piece) > 3 else "NONE"
            out.append({"kind": kind, "stem": stem, "west": west, "north": north, "turn": turn})
    return out


def main(check_only):
    rows = lots()
    problems = 0
    print("%d lots from the plan" % len(rows))
    sizes = {}
    for path in sorted(TEMPLATES.glob("*.nbt")):
        root = gb.read_nbt(path.read_bytes())
        sizes[path.stem] = [int(v) for v in root["size"]]
    counts = {}
    for row in rows:
        stem = row["stem"]
        counts[stem] = counts.get(stem, 0) + 1
        if stem not in sizes:
            print("no template: %s%s" % (ID, stem))
            problems += 1
            continue
        box = plan.box_of((stem, row["west"], row["north"], row["turn"]))
        wide, deep = footprint(row["turn"], sizes[stem])
        if (box[1] - box[0] + 1, box[3] - box[2] + 1) != (wide, deep):
            print("%s at %d,%d: plan box %dx%d, template %dx%d" % (
                stem, row["west"], row["north"], box[1] - box[0] + 1, box[3] - box[2] + 1, wide, deep))
            problems += 1
    print("counts:")
    for stem, count in sorted(counts.items(), key=lambda kv: (-kv[1], kv[0])):
        print("  %3d  %s  (%d x %d x %d)" % (count, stem, *sizes.get(stem, (0, 0, 0))))
    for kind in ("road", "court", "building", "decor"):
        print("  %d %s" % (sum(1 for row in rows if row["kind"] == kind), kind + ("s" if kind != "decor" else "")))

    # The plan's own checks: overlaps, clearance, flat and bank, courts, the gate.
    ground = shelf.load_ground()
    heights = {pos: value[0] for pos, value in ground.items()}
    geom = shelf.trace(heights)
    _, _, faults, plaza_cells, _, stats, bad = plan.check(heights, geom)
    print("plan check: %d faults" % bad)
    if bad:
        problems += bad
    print("ground: buildings %d cells (%d flat, %d bank), roads %d, courts %d, decor %d"
          % (stats["building"], stats["building"] - stats["building_bank"], stats["building_bank"],
             stats["road"], stats["court"], stats["decor"]))
    print("check: %s" % ("ok" if not problems else "%d problems" % problems))

    lines = ['            new CarnUrugarth.Lot("%s%s", %d, %d, Rotation.%s),' % (
        ID, row["stem"], row["west"], row["north"], row["turn"]) for row in rows]
    lines[-1] = lines[-1].rstrip(",") + ");"
    table = "\r\n".join(lines)
    if check_only:
        print("would write %d lines, the first three:" % len(lines))
        print("\r\n".join(lines[:3]))
        return 1 if problems else 0
    if problems:
        print("refused: nothing is written")
        return 1
    source = JAVA.replace("@COUNT@", str(len(rows))).replace("@TABLE@", table)
    OUT.write_bytes(source.replace("\r\n", "\n").replace("\n", "\r\n").encode("utf-8"))
    print("wrote", OUT.relative_to(ROOT))
    print("%d lines, %d bytes" % (len(lines), OUT.stat().st_size))
    return 0


JAVA = '''package com.greatorator.tolkienmobs.faction;

import java.util.List;
import net.minecraft.world.level.block.Rotation;

/**
 * Gath Wor, piece by piece, from the dense plan of 16 December 2026.
 * <p>
 * The layout is the plan of {@code tools/carn_gathwor_plan.py} on the shelf of {@code tools/carn_gathwor_shelf.py}:
 * 55 buildings, 44 road pieces, 6 paved court pieces and 61 decor on the flat at 136 inside the ring - five rows of
 * houses along two cross streets and three lanes, the hall, the barracks, the towers, the farm and barns, the hold
 * mouth in the bank's north face and the wall gate on the ring's gate, the six paved courts, with spires, braziers,
 * banners, bone piles, the well and a western siege park of 4 trebuchets and 4 siege towers.
 * {@code tools/carn_gathwor_java.py} reads the plan's own lists, checks every piece against the plan, and writes this
 * table.
 * <p>
 * A lot is the block of the piece's west and north corner as the plan draws it, and the turn it takes there. Every
 * piece's box is the template's own turned size, so the shelf's ground decides the height and nothing here does.
 * {@code Sites} reads the table the way it reads {@code CarnHimbar.LOTS}, graded: the road and court pieces deck at
 * 137 over the flat's own course and every other piece stands on the lowest ground under its footprint. The six
 * court templates are named {@code carn_road_court_*}, so the pass lays them as street pieces at the street's deck
 * and seats the decor standing on them on that deck. The hold mouth is seated at 136 on the bank - its template's
 * own air cuts the bank's 801 cells and its face rises 18 courses to 154 - and the wall gate stands on the ring's
 * gate at 136.
 * <p>
 * The table is in the plan's order: the road pieces, the courts, the buildings, then the decor; the pass lays the
 * streets by rank, so every crossing lies over the straight runs it meets. The banner lots stand before their posts, as Himbar's do:
 * a banner sits on its post's centre cell, and the post's own centre block and the banner its template carries on
 * top lie over it.
 */
public final class CarnGathwor {

    /** Gath Wor's @COUNT@ pieces, the plan's roads, courts, buildings and decor in its own order. */
    public static final List<CarnUrugarth.Lot> LOTS = List.of(
@TABLE@

    private CarnGathwor() {}
}
'''


if __name__ == "__main__":
    sys.exit(main("--check" in sys.argv))
