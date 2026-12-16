#!/usr/bin/env python3
"""Writes the owner's compound as the Java table the world raises, and checks every piece of it.

    python tools/carn_compound_java.py            # write the table and say what it holds
    python tools/carn_compound_java.py --check    # say what it would write, write nothing

The file he saved is the layout: `tools/carn_compound_read.py` names its 80 layers, and
`tools/carn_compound_decor.py` adds the 16 fittings. This tool puts both lists into one table,
`CarnUrugarth.LOTS`, one line per piece: the template, the block of its west and north corner, and
its turn. `Sites.compound` reads the table and stands each piece when a player is near it.

The table keeps his drawing as he made it: no piece is moved. Each template is checked against the pack, and any
piece that stands into the shelf's wall is named, because that is the one fault a world shows at once.
"""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import carn_compound_decor as decor  # noqa: E402
import carn_compound_read as read  # noqa: E402
import carn_compound_rebuild as rebuild  # noqa: E402

TEMPLATES = ROOT / "src/main/resources/data/tolkienmobs/structure/carndum"
OUT = ROOT / "src/main/java/com/greatorator/tolkienmobs/faction/CarnUrugarth.java"
SCALE = 3
LEFT, TOP = rebuild.LEFT, rebuild.TOP
X0, Z0 = rebuild.X0, rebuild.Z0
TURN = {0: "NONE", 1: "CLOCKWISE_90", 2: "CLOCKWISE_180", 3: "COUNTERCLOCKWISE_90"}
# The one tile whose template is named differently: the city's own copy of the wight barrow.
ALIAS = {"carn_barrow": "carn_wight_barrow"}
# No piece is moved: the table is his drawing, and a piece that stands into the wall is a fault the world shows and
# the owner trims, not one this tool guesses at.
SHIFT = {}
# The courses the owner has lifted a piece by hand, keyed by the tile's name and its corner. He walked the compound
# on 13 December 2026 and asked for the barrow one course up, so its lot says so and the pass stands it there.
LIFT = {("carn_barrow", 4197, -7736): 1}
ORDER = ("street", "building", "fitting")
# The roads go down in the order `Sites.roadRank` lays them: straight runs, corners, T-junctions, crossings,
# steps, and last the arch points - so every junction lies over the runs it meets and not under them.
ROAD_RANK = {"carn_road_straight": 0, "carn_road_corner": 1, "carn_road_t": 2, "carn_road_cross": 3,
             "carn_road_steps": 4, "carn_road_arch_point": 5}


def id_of(name):
    """The template's path in the pack, from the piece's name."""
    return "tolkienmobs:carndum/" + ALIAS.get(name, name)


def known(name):
    """Whether the template the name points at is in the pack."""
    return (TEMPLATES / (ALIAS.get(name, name) + ".nbt")).exists()


def lots():
    """Every piece of the compound as a line of the table: template, west, north, turn."""
    rows = []
    for row in read.read(read.PSD):
        name = row["name"]
        west = X0 + (row["left"] - LEFT) // SCALE
        north = Z0 + (row["top"] - TOP) // SCALE
        moved = SHIFT.get((west, north))
        rows.append(dict(name=name, kind=row["kind"], west=west + (moved or 0), north=north,
                         wide=row["wide"], deep=row["deep"], turn=row["turn"],
                         moved=moved, about="his layout",
                         lift=LIFT.get((name, west + (moved or 0), north), 0)))
    for row in decor.ADDITIONS:
        if row.get("on"):
            continue
        rows.append(dict(name=row["name"], kind=read.kind_of(row["name"]), west=row["west"],
                         north=row["north"], wide=0, deep=0, turn=row["turn"], moved=0,
                         about=row["about"], lift=LIFT.get((row["name"], row["west"], row["north"]), 0)))
    return rows


def main(check_only):
    rows = lots()
    wall = rebuild.shelf.inside_of(rebuild.shelf.read_tops())[0]
    problems = 0

    missing = sorted({row["name"] for row in rows if not known(row["name"])})
    for name in missing:
        print("no template: %s" % id_of(name))
        problems += 1

    # The wall is reported and not moved: his drawing is the table, and a piece standing into the shelf's wall is
    # the one fault a world shows at once. The gate street's own two blocks are the gate passage and are named so.
    over = []
    for row in rows:
        if not row["wide"]:
            continue
        hit = [(x, z) for x, z in wall if row["west"] <= x < row["west"] + row["wide"]
               and row["north"] <= z < row["north"] + row["deep"]]
        if not hit:
            continue
        over.append(row)
        print("over the wall: %s at %d, %d puts %d blocks over, x %d..%d by z %d..%d"
              % (row["name"], row["west"], row["north"], len(hit),
                 min(x for x, z in hit), max(x for x, z in hit),
                 min(z for x, z in hit), max(z for x, z in hit)))
    gate = [row for row in over if row["name"] == "carn_road_straight" and (row["west"], row["north"]) == (4181, -7716)]
    for row in gate:
        if len(over) == 1:
            print("the gate street's two blocks in the wall are the gate passage")

    print("%d pieces, %d of them fittings"
          % (len(rows), sum(1 for row in rows if row["about"] != "his layout")))
    counts = {}
    for row in rows:
        counts[row["name"]] = counts.get(row["name"], 0) + 1
    for name, count in sorted(counts.items(), key=lambda item: (-item[1], item[0])):
        print("  %2d  %s" % (count, name))
    print("check: %s" % ("ok" if not problems else "%d problems" % problems))

    rows.sort(key=lambda row: (ORDER.index(row["kind"]), ROAD_RANK.get(row["name"], 5), row["name"],
                               row["west"], row["north"]))
    lines = []
    for row in rows:
        lifted = ", %d" % row["lift"] if row["lift"] else ""
        lines.append('            new Lot("%s", %d, %d, Rotation.%s%s),'
                     % (id_of(row["name"]), row["west"], row["north"], TURN[row["turn"]], lifted))
    # The last line closes the list as well as its own call.
    lines[-1] = lines[-1].rstrip(",") + ");"
    table = "\r\n".join(lines)

    if check_only:
        print("would write %d lines, the first three:" % len(rows))
        print("\r\n".join(table.split("\r\n")[:3]))
        return 1 if problems else 0

    # The class's own text carries braces of its own, so the two blanks are filled by name and not by str.format.
    source = JAVA.replace("@COUNT@", str(len(rows))).replace("@TABLE@", table)
    OUT.write_bytes(source.replace("\r\n", "\n").replace("\n", "\r\n").encode("utf-8"))
    print("wrote", OUT)
    print("%d lines, %d bytes" % (len(rows), OUT.stat().st_size))
    return 1 if problems else 0


JAVA = '''package com.greatorator.tolkienmobs.faction;

import java.util.List;
import net.minecraft.world.level.block.Rotation;

/**
 * Urugarth's compound, piece by piece, as the owner laid it on the shelf map on 13 December 2026.
 * <p>
 * He placed the compound in his editor and saved it back into {@code docs/images/carn-dum-compound-true-size.psd};
 * {@code tools/carn_compound_read.py} named all 80 of its layers, and {@code tools/carn_compound_decor.py} stood 16
 * fittings on the result. This table is those two lists: the streets, the keep, the house block, the barracks, the
 * stores and the east ground, then the arches, the braziers, the banner posts and the bone piles.
 * <p>
 * A lot is the block of the piece's west and north corner as he drew it, and the turn it takes there - the same
 * rectangle `Sites` measures a town's plot by, because a piece placed from its corner is centred in nothing. Every
 * piece's box is the template's own turned size, so the shelf's ground decides the height and nothing here does.
 * <p>
 * The two farmhouses stand a few blocks into the shelf's wall in his file, and the table keeps them there: a piece
 * he drew is not moved by this file. They are named here, and on the run that writes the table, so the first look in
 * a world knows which two pieces to trim or which stretch of wall to move. The arches stand over the two ways in.
 * The table is written by {@code tools/carn_compound_java.py}, which checks every template and names every piece over
 * the wall before it writes.
 */
public final class CarnUrugarth {

    /**
     * One piece of the compound: its template, the west and north block of its box, the turn it takes, and the
     * courses it is lifted by hand - nought for every lot but the barrow, which the owner walked and asked for one
     * course up.
     */
    public record Lot(String structure, int west, int north, Rotation turn, int lift) {
        /** A piece that stands on its own ground, which is every lot the owner has not lifted. */
        public Lot(String structure, int west, int north, Rotation turn) {
            this(structure, west, north, turn, 0);
        }
    }

    /** The compound's @COUNT@ pieces, streets first and the fittings last, so a fitting stands on a finished street. */
    public static final List<Lot> LOTS = List.of(
@TABLE@

    private CarnUrugarth() {}
}
'''


if __name__ == "__main__":
    sys.exit(main("--check" in sys.argv))
