"""Bucklebury's ribbon: the site, the High Hay, the lanes, and where each build would go.

The owner approved the bank strip on 8 December 2026 - x 1,300..1,577 by z -3,620..-3,143, 278 by 478 - so the town
moves off the Old Forest's middle onto the Brandywine's east bank, which is where `Reference/Buckland_Map.jpg` puts
it: the river down the west side, the bridge at the north end, lanes wandering south, the wood crowding the east, and
Brandy Hall on its knoll at the south. This draws that on the sample raster, and the plots it draws are the ones the
assembly will lay: they are read out of `structure/bucklebury/bucklebury.plots` itself, the file
`tools/bucklebury_plots.py --write` writes, with each footprint taken from the piece's own template. Nothing here has
a table of its own to go stale against the survey's.

    python tools/bucklebury_plan.py                     draw docs/images/bucklebury-ribbon-plan.png
    python tools/bucklebury_plan.py --table             print the plan's own rows
    python tools/bucklebury_plan.py --raster other.bin  draw from another sample

The raster is `build/tmp/arda-map.bin`, which `tools/sampleprobe.gradle ardaSample` writes; two blocks to the pixel,
window x 1,180..1,740 by z -3,700..-3,080. Nothing here reads a world, and nothing here builds.
"""
import argparse
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, "tools")
import arda_map  # noqa: E402
import doors  # noqa: E402

OUT = "docs/images/bucklebury-ribbon-plan.png"
FOLDER = pathlib.Path("src/main/resources/data/tolkienmobs/structure/bucklebury")
PLAN = FOLDER / "bucklebury.plots"     # the file the ribbon's assembly reads: the plots are drawn from it
X0, X1 = 1180, 1740
Z0, Z1 = -3700, -3080
SCALE = 2
#: The approved site: 278 wide by 478 deep.
SITE = (1300, -3620, 278, 478)
BRIDGE = (1230, -3490)
WOOD = 1536      # the Old Forest's west edge, a cell boundary
BANK = 1245      # the Brandywine's east bank about here
#: Brandy Hall, 118 by 103, on its knoll at the ribbon's south end, lifted eleven courses.
HALL = (1400, -3252, 118, 103)
HALL_LIFT = 11

PIN = (SITE[0], SITE[1])                 # the pin stands on the site's north-west corner


def read_plan():
    """The plots the assembly will lay, read out of the plan itself.

    The plan writes a corner, a stand and a turn, never a footprint: the width and the depth are the piece's own,
    read here from its template, so the drawing cannot disagree with the piece about either. The corner is written
    as blocks from the pin, which is how a town moves with its pin; this adds it back.
    """
    if not PLAN.is_file():
        return [], None
    site, rows = None, []
    for line in PLAN.read_text(encoding="utf-8").splitlines():
        fields = line.split("#", 1)[0].split()
        if not fields:
            continue
        if fields[0] == "site":
            site = tuple(int(value) for value in fields[1:5])
        else:
            name, dx, dy, dz, turn = (fields[0], int(fields[1]), int(fields[2]), int(fields[3]),
                                      int(fields[4]))
            size, _ = doors.load(FOLDER / (name + ".nbt"))
            wide, deep = size[0], size[2]
            if turn in (90, 270):
                wide, deep = deep, wide
            rows.append((name, PIN[0] + dx, PIN[1] + dz, wide, deep, turn, dy))
    return rows, site


#: The two High Hay runs: from the river to the wood, wavy along the wood's own line, none down the river side.
HAY_NORTH = [(BANK + 8, -3608), (1320, -3616), (1364, -3604), (1408, -3614), (1448, -3602), (1486, -3610),
             (1516, -3598), (WOOD + 2, -3606)]
HAY_SOUTH = [(BANK + 8, -3152), (1318, -3160), (1360, -3148), (1404, -3158), (1446, -3146), (1488, -3154),
             (1518, -3142), (WOOD + 2, -3150)]
#: The lanes: the bridge road, the bank lane, the cross lane east, and the ring that climbs the hall's knoll.
LANES = [
    [(BRIDGE[0] + 10, BRIDGE[1] + 8), (1268, -3470), (1296, -3436), (1320, -3406)],
    [(1320, -3406), (1352, -3360), (1326, -3306), (1360, -3252), (1338, -3198), (1372, -3164)],
    [(1352, -3360), (1410, -3336), (1470, -3348), (1520, -3320)],
    [(1372, -3164), (1420, -3190), (1470, -3252), (1440, -3310), (1390, -3330), (1352, -3290), (1360, -3230),
     (1372, -3164)],
]
LAKE = "blue"


def smoothed(points):
    """Centripetal Catmull-Rom, sampled a dozen times a leg."""
    pts = np.array(points, dtype=np.float64)
    padded = np.vstack([pts[0] * 2 - pts[1], pts, pts[-1] * 2 - pts[-2]])
    out = []
    for index in range(1, len(padded) - 2):
        p0, p1, p2, p3 = padded[index - 1:index + 3]
        for t in np.linspace(0.0, 1.0, 12, endpoint=False):
            t2, t3 = t * t, t * t * t
            out.append(0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2
                              + (-p0 + 3 * p1 - 3 * p2 + p3) * t3))
    out.append(pts[-1])
    return out


def main():
    parser = argparse.ArgumentParser(description="Draw Bucklebury's ribbon plan on the sample raster.")
    parser.add_argument("--raster", default="build/tmp/arda-map.bin", help="the sample raster to draw on")
    parser.add_argument("--out", default=OUT, help="where the png goes")
    parser.add_argument("--table", action="store_true", help="print the plan's own rows, with each footprint read from its piece")
    args = parser.parse_args()

    plots, site = read_plan()
    if site and tuple(site[2:4]) != tuple(SITE[2:4]):
        print("the plan's site is %d by %d and this drawing's is %d by %d" % (site[2], site[3], SITE[2], SITE[3]))

    if args.table:
        if not plots:
            print("no plan at %s - write it with tools/bucklebury_plots.py --write" % PLAN.as_posix())
        for name, x, z, wide, deep, turn, dy in plots:
            print("%-30s %5d %6d %3d %3d %3d  dy %d" % (name, x, z, wide, deep, turn, dy))
        print("%-30s %5d %6d %3d %3d" % ("brandy hall", HALL[0], HALL[1], HALL[2], HALL[3]))
        return

    width, height, step, x0, z0, fields = arda_map.load(args.raster)
    columns = slice((X0 - x0) // step, (X1 - x0) // step + 1)
    rows = slice((Z0 - z0) // step, (Z1 - z0) // step + 1)
    painted = arda_map.paint(fields[rows, columns], step)
    image = Image.fromarray(painted).resize((painted.shape[1] * step * SCALE, painted.shape[0] * step * SCALE),
                                            Image.NEAREST)
    draw = ImageDraw.Draw(image, "RGBA")

    def at(x, z):
        return ((x - X0) * SCALE, (z - Z0) * SCALE)

    def lane(points, colour, width):
        draw.line([at(x, z) for x, z in smoothed(points)], fill=colour, width=width, joint="curve")

    left, top, wide, deep = SITE
    right, bottom = left + wide, top + deep
    draw.line([at(WOOD, Z0), at(WOOD, Z1)], fill=(24, 74, 36, 150), width=3)
    draw.rectangle([at(left, top), at(right, bottom)], outline=(255, 255, 255, 255), width=4)
    draw.line([at(right, top), at(right, bottom)], fill=(36, 78, 40, 235), width=7)
    draw.line([at(left, bottom), at(right, bottom)], fill=(36, 78, 40, 235), width=7)

    for grow, colour in ((66, (116, 164, 92, 60)), (42, (104, 152, 84, 85)), (16, (92, 140, 76, 110))):
        draw.ellipse([at(HALL[0] - grow, HALL[1] - grow + 30), at(HALL[0] + HALL[2] + grow,
                                                                  HALL[1] + HALL[3] + grow - 30)], fill=colour)
    draw.rectangle([at(HALL[0], HALL[1]), at(HALL[0] + HALL[2], HALL[1] + HALL[3])],
                   outline=(112, 56, 28, 255), width=3)

    for piece, x, z, wide_, deep_, _turn, _dy in plots:
        if piece.startswith("road_"):
            continue
        colour = ((150, 148, 96) if piece.startswith(("farm", "carn"))
                  else (176, 118, 86) if piece.startswith(("the tent", "silver"))
                  else (198, 152, 94))
        draw.rectangle([at(x, z), at(x + wide_, z + deep_)], fill=colour + (70,), outline=colour, width=2)
    # The lanes are the plan's own road rows, so what is drawn here is what the assembly lays.
    for piece, x, z, wide_, deep_, _turn, _dy in plots:
        if piece.startswith("road_"):
            draw.rectangle([at(x, z), at(x + wide_, z + deep_)], fill=(250, 220, 128, 120))
    for piece, x, z, wide_, deep_, _turn, _dy in plots:
        if piece.startswith("hedge_"):
            colour = (48, 104, 48, 235) if piece == "hedge_gate" else (28, 64, 30, 235)
            draw.rectangle([at(x, z), at(x + wide_, z + deep_)], fill=colour)
    for x, z, r in ((1508, -3490, 22), (1478, -3418, 16), (1332, -3130, 20)):
        draw.ellipse([at(x - r, z - r), at(x + r, z + r)], fill=(40, 104, 52, 120), outline=(24, 76, 40, 220))

    label = arda_map.label
    label(draw, 16, 12, "Bucklebury on the ribbon: the site approved, and what stands where", 24)
    label(draw, 18, 46, "x 1,300..1,577 by z -3,620..-3,143 (278 by 478), two blocks to the pixel", 15)
    if plots:
        label(draw, 18, 68, "the plots and the lanes are read from bucklebury.plots, each a piece's own box", 15)
    label(draw, *at(1196, -3390), "BRANDYWINE", 20)
    label(draw, *at(1560, -3520), "OLD FOREST", 20)
    label(draw, *at(1206, -3478), "the bridge", 15)
    label(draw, *at(1300, -3418), "north gate", 15)
    label(draw, *at(1210, -3592), "the High Hay, north", 15)
    label(draw, *at(1390, -3128), "the High Hay, south", 15)
    label(draw, *at(HALL[0] + 128, HALL[1] - 6), "Brandy Hall", 18)
    label(draw, *at(HALL[0] + 128, HALL[1] + 18), "118 by 103, lifted %d on its knoll" % HALL_LIFT, 14)
    label(draw, *at(HALL[0] + 128, HALL[1] + 42), "x %d..%d by z %d..%d"
          % (HALL[0], HALL[0] + HALL[2], HALL[1], HALL[1] + HALL[3]), 14)
    legend = [((255, 255, 255, 255), "the site"), ((28, 64, 30, 255), "the hedge ring and the High Hay"),
              ((250, 220, 128, 255), "the lanes, as road tiles"), ((198, 152, 94, 255), "hobbit holes"),
              ((150, 148, 96, 255), "farms"), ((176, 118, 86, 255), "the tent"), ((40, 104, 52, 200), "copses")]
    for index, (colour, text) in enumerate(legend):
        row = image.size[1] - 268 + index * 24
        draw.rectangle([24, row, 72, row + 10], fill=colour)
        label(draw, 80, row - 6, text, 15)
    bar = 500 * SCALE
    draw.rectangle([image.size[0] - bar - 40, image.size[1] - 40, image.size[0] - 40, image.size[1] - 34],
                   fill=(20, 20, 24, 255))
    label(draw, image.size[0] - bar - 40, image.size[1] - 66, "500 blocks", 15)
    image.save(args.out)
    print("wrote %s (%d x %d)" % (args.out, image.size[0], image.size[1]))
    print("the hall's box %d..%d by %d..%d, %d courses over the town's ground"
          % (HALL[0], HALL[0] + HALL[2], HALL[1], HALL[1] + HALL[3], HALL_LIFT))


if __name__ == "__main__":
    main()
