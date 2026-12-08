"""Bakes the reference masks into the rasters Arda reads at worldgen.

The masks are 8192 by 8192 and the world frame is a crop of that canvas; calibration.json
records the transform (about four blocks per pixel, origin -7546, -13561). This script crops
each mask to the world frame at a fixed number of blocks per pixel and writes it as a PNG next
to the mod's other assets, which is the only form the game can read.

Four layers come out of it: the rivers and lakes masks as cover - how much of each cell the
drawing marks, so a bank falls where the drawing put it instead of on the cell grid - the
mountain mask as eight-bit brightness (white is a crest), and the topography as unsigned
sixteen-bit.

Run it from the mod root:  python tools/arda_masks.py
"""

import json
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import arda_frame  # noqa: E402  (beside this file, not installed)

Image.MAX_IMAGE_PIXELS = None

REFERENCE = "Reference"
OUT = os.path.join("src", "main", "resources", "assets", "tolkienmobs", "arda")
BLOCKS_PER_PIXEL = arda_frame.BLOCKS
WORLD_X0, WORLD_X1 = arda_frame.WEST, arda_frame.EAST
WORLD_Z0, WORLD_Z1 = arda_frame.NORTH, arda_frame.SOUTH

# Cover a cell needs before the game calls it water, in the 0-255 the mask is written in.
WATER = 77

# The river the hand-built city runs out to. A twelve-block channel cannot be placed on the
# eight-block pixels the whole frame is baked at, so the Bruinen's own corner is baked a second
# time, finer, on its own: three blocks to the pixel, which is close to the reference's own 3.95.
BRUINEN_X0, BRUINEN_X1 = 4200, 5400
BRUINEN_Z0, BRUINEN_Z1 = -4100, -2900
BRUINEN_BLOCKS = 3
WITHY_X0, WITHY_X1 = 1152, 2016
WITHY_Z0, WITHY_Z1 = -3288, -2688
WITHY_BLOCKS = 3
# The Withywindle, from a spring in the wood's north-east down past Tom Bombadil's house and Old Man Willow and
# out into the Brandywine. It used to start at the point `/tmtp oldforest` lands on - the middle of the wood - which
# put that jump in the water and the river's source at the wood's centre. The head is 68 blocks north of the anchor
# and 1,434 raw higher (21,376 in the topography against 19,942), so every reach of the course falls, and the anchor
# now reads 21.5 blocks from the water. The two key-structures stand on its banks: `tombom` is pinned at 1,799,
# -3,105 and its 27 by 25 box comes 1.1 blocks off the stream, `old_man_willow` at 1,764, -3,046 and its 23 by 23
# box 1.9 - both on the owner's own ground of 8 December 2026, give or take the few blocks the water needed.
# Reference/withywindle.png puts the water leaving Tom's house, which is where its head is.
WITHY_POINTS = ((1848, -3140), (1843, -3112), (1836, -3090), (1818, -3060),
                (1794, -3035), (1790, -2974), (1756, -2936), (1718, -2906),
                (1690, -2886), (1678, -2864))
WITHY_WIDTH = 9.0


def calibration():
    cal = json.load(open(os.path.join(REFERENCE, "work", "calibration.json")))
    return (cal["blocks_per_8192_pixel"]["x"], cal["origin_block"]["x"],
            cal["blocks_per_8192_pixel"]["z"], cal["origin_block"]["z"])


def crop(path, sx, ox, sz, oz, threshold=None):
    """The world frame of one 8192 mask, at BLOCKS_PER_PIXEL blocks to the pixel."""
    width = (WORLD_X1 - WORLD_X0) // BLOCKS_PER_PIXEL
    height = (WORLD_Z1 - WORLD_Z0) // BLOCKS_PER_PIXEL
    image = Image.open(path)
    # The topography is sixteen bits to the pixel and is read as it stands; the masks are grey.
    source = np.array(image) if image.mode.startswith("I") else np.array(image.convert("L"))
    xs = np.arange(width) * BLOCKS_PER_PIXEL + WORLD_X0
    zs = np.arange(height) * BLOCKS_PER_PIXEL + WORLD_Z0
    columns = np.clip(((xs - ox) / sx).astype(int), 0, source.shape[1] - 1)
    rows = np.clip(((zs - oz) / sz).astype(int), 0, source.shape[0] - 1)
    out = source[np.ix_(rows, columns)]
    if threshold is not None:
        out = np.where(out > threshold, 255, 0).astype(np.uint8)
    return out


def coverage(path, sx, ox, sz, oz, threshold=100, subsamples=4, chunk=128):
    """How much of each cell the mask marks, 0-255.

    A cell is eight blocks across and the mask's own pixel is about four, so a river crossing a cell
    marks half of it and one running along its edge marks a quarter. Taken as one sample, nearest,
    every one of those becomes a whole cell and the bank steps eight blocks at a time; kept as a
    share, the bank can land where the drawing actually put it.
    """
    width = (WORLD_X1 - WORLD_X0) // BLOCKS_PER_PIXEL
    height = (WORLD_Z1 - WORLD_Z0) // BLOCKS_PER_PIXEL
    source = np.array(Image.open(path).convert("L"))
    step = BLOCKS_PER_PIXEL / float(subsamples)
    offsets = (np.arange(subsamples) + 0.5) * step
    xs = (np.arange(width) * BLOCKS_PER_PIXEL + WORLD_X0)[:, None] + offsets[None, :]
    columns = np.clip(((xs - ox) / sx).astype(int), 0, source.shape[1] - 1)
    out = np.zeros((height, width), np.uint8)
    total = float(subsamples * subsamples)
    for row0 in range(0, height, chunk):
        row1 = min(height, row0 + chunk)
        zs = (np.arange(row0, row1) * BLOCKS_PER_PIXEL + WORLD_Z0)[:, None] + offsets[None, :]
        rows = np.clip(((zs - oz) / sz).astype(int), 0, source.shape[0] - 1)
        covered = np.zeros((row1 - row0, width), np.uint16)
        for a in range(subsamples):
            for b in range(subsamples):
                covered += source[np.ix_(rows[:, a], columns[:, b])] > threshold
        out[row0:row1] = np.round(covered * (255.0 / total)).astype(np.uint8)
    return out


def window(path, sx, ox, sz, oz, x0, x1, z0, z1, blocks, threshold):
    """One corner of a mask, at a finer blocks-to-the-pixel than the whole frame is baked at."""
    source = np.array(Image.open(path).convert("L"))
    width = (x1 - x0) // blocks
    height = (z1 - z0) // blocks
    xs = np.arange(width) * blocks + x0
    zs = np.arange(height) * blocks + z0
    columns = np.clip(((xs - ox) / sx).astype(int), 0, source.shape[1] - 1)
    rows = np.clip(((zs - oz) / sz).astype(int), 0, source.shape[0] - 1)
    out = source[np.ix_(rows, columns)]
    return np.where(out > threshold, 255, 0).astype(np.uint8)


# The mouths where the reference's stroke fades out before it reaches the drawn sea, and the line the bake carries
# the channel out along: (the stroke's last strong cell, the sea cell it is carried to), in blocks. The Brandywine's
# estuary fades at (-228, 1856) and the drawn sea's nearest cell is at (-264, 1864), thirty-seven blocks west: read
# through the bake's threshold the river ends on the beach and the game draws a channel that stops dead there.
# Carried two cells past that cell rather than to it, because the narrowing takes a third off each bank and the
# channel's own end is what it eats: ended on the sea's first cell the mouth read back as a dry lip four blocks wide
# at the waterline, and ended inside the sea the channel's last water is open water either way.
MOUTHS = [((-228, 1856), (-280, 1864))]
# How many cells either side of the line are water: two, so the mouth is five cells, 40 blocks, where the estuary
# it leaves is four cells and more - and narrow enough to survive the narrowing a coast takes off a channel.
MOUTH_HALF = 2

# Rivendell's fork. The arm that runs from the drawn river's split to the hidden city's mouth crossed the build's
# front wall at z -3554 as a body sixty blocks across and more, and the owner wanted it forty-two blocks south, a
# channel narrowing from thirty blocks to fifteen, and falling to the lake's own 144 where it meets the mouth. The
# widths here are the drawing's: the game takes a sixth off each bank before it lays the channel, and up to ten more
# a side where the country is steep, so the water in the world reads narrower than the band.
#
# The *level* is not here. The drawn ground climbs from 153 at the fork to 175 at the wall, and a channel cut to the
# drawing's own heights there would run uphill to reach the build: the fall from 150 to 144 over the 188 blocks
# between the two points is carried in code instead, by ArdaMap's CHANNELS, which holds the water to the build's
# level and grades the corridor beside it against the water that is really there.
#
# The head stands *in* the drawn river, not on its bank. The arm was drawn first to leave the split at 6462, -3538,
# and it met the river twenty-eight blocks short: clearing the old arm's mouth within forty-six blocks of its own
# line had taken the drawn bank between the two with it, so the new head stood on the far side of a tongue of land
# and the arm read as a channel running beside the river rather than out of it. The head is moved fifty-four blocks
# west and eighteen north, onto the bearing the approved arm already had - the same line through 6462, -3538, so the
# arm east of there is unchanged - and into water: the band's thirty blocks span 6393 to 6423 and every one of them
# is the river's own, which leaves the arm coming out of the confluence instead of stopping beside it.
RIVENDELL_FORK_AT = (6408, -3556, 30)            # x, z and width, its head in the drawn river's own water
RIVENDELL_FORK_TO = (6586, -3497, 15)            # x, z and width where it meets the build's mouth
RIVENDELL_FORK_OLD = ((6466, -3556), (6586, -3550), 46)   # the arm as drawn now, and how far either side to clear
FORK_WATER = 0.30                               # the share of a cell the game reads as water

# Rivendell's north side. The stream that comes down to the fork from the north-east runs along the build's north face
# - its water reaches the face's own line from x 6587 to x 6870 - and the owner wants thirty-two blocks of clear ground
# there to shape the terrain in. So that reach is turned thirty-two blocks north: the mask is shifted north cell for
# cell, easing in between x 6500, where the stream leaves the confluence and must keep the junction's course, and
# x 6600, where it takes the whole turn. Thirty-two blocks is four cells of eight exactly, so this is a translation of
# the drawing's own band rather than a redraw of it - the shape, the width and the vary of it are the drawing's, moved.
RIVENDELL_NORTH_TURN = 32
RIVENDELL_NORTH_FROM = 6480
RIVENDELL_NORTH_BY = 6560
RIVENDELL_NORTH_WINDOW = (6440, 7140, -3960, -3660)   # x0, x1, z0, z1 - the reach this reads, north of the face


def mouths(rivers, lines, half=MOUTH_HALF):
    """Carries a drawn river's end out to the sea it stops short of.

    The reference paints its rivers over the land and lets each stroke fade where it meets the drawn sea, and the
    bake's own threshold ends the channel at the fade. The water is therefore a river that stops on the beach, with
    the last of its course missing exactly where a mouth is read from - the bank, the estuary and the sea meeting.
    Each line stamps the missing reach into the mask: the cells the drawn channel already covers are already water,
    and the cells between them and the sea become the same, so the estuary opens into the sea.
    """
    for start, end in lines:
        start_col = int(round((start[0] - WORLD_X0) / float(BLOCKS_PER_PIXEL)))
        start_row = int(round((start[1] - WORLD_Z0) / float(BLOCKS_PER_PIXEL)))
        end_col = int(round((end[0] - WORLD_X0) / float(BLOCKS_PER_PIXEL)))
        end_row = int(round((end[1] - WORLD_Z0) / float(BLOCKS_PER_PIXEL)))
        steps = max(1, max(abs(end_col - start_col), abs(end_row - start_row)))
        for step in range(steps + 1):
            share = step / float(steps)
            column = int(round(start_col + (end_col - start_col) * share))
            row = int(round(start_row + (end_row - start_row) * share))
            rivers[max(0, row - half):row + half + 1, max(0, column - half):column + half + 1] = 255
    return rivers


def _band(xs, zs, ax, az, bx, bz):
    """Distance from every cell's centre to a line, and how far along it the nearest point is, 0 to 1."""
    along_x, along_z = bx - ax, bz - az
    length = along_x * along_x + along_z * along_z
    into = np.clip(((xs - ax) * along_x + (zs - az) * along_z) / length, 0.0, 1.0)
    return np.hypot(xs - (ax + into * along_x), zs - (az + into * along_z)), into


def fork(rivers, at=RIVENDELL_FORK_AT, to=RIVENDELL_FORK_TO, old=RIVENDELL_FORK_OLD, water=FORK_WATER):
    """Takes Rivendell's old arm out of the river mask and draws the new one.

    `at` and `to` are (x, z, width) where the arm leaves the drawn confluence and where it meets the build's mouth,
    and the width is read between them rather than stepped: a channel thirty blocks across at the fork narrowing to
    fifteen at the wall. `old` is the arm the drawing has and how far either side of its line to clear - the bake is
    the drawing's, so the old course has to be taken out before the new one is painted over it, or the wall keeps
    both mouths.

    A cell is water where its value clears `water` of 255, so the band is painted to put that crossing on the drawn
    width: full brightness on the line, nothing at the width's own edge over the share the game reads.
    """
    reach = int(max(old[2], at[2], to[2]) / water) + BLOCKS_PER_PIXEL
    west = min(at[0], to[0], old[0][0], old[1][0]) - reach
    east = max(at[0], to[0], old[0][0], old[1][0]) + reach
    north = min(at[1], to[1], old[0][1], old[1][1]) - reach
    south = max(at[1], to[1], old[0][1], old[1][1]) + reach
    left = max(0, int((west - WORLD_X0) // BLOCKS_PER_PIXEL))
    right = min(rivers.shape[1] - 1, int((east - WORLD_X0) // BLOCKS_PER_PIXEL))
    top = max(0, int((north - WORLD_Z0) // BLOCKS_PER_PIXEL))
    bottom = min(rivers.shape[0] - 1, int((south - WORLD_Z0) // BLOCKS_PER_PIXEL))
    columns = np.arange(left, right + 1)
    rows = np.arange(top, bottom + 1)
    xs = np.broadcast_to((WORLD_X0 + columns * BLOCKS_PER_PIXEL).astype(np.float64),
                         (len(rows), len(columns)))
    zs = np.broadcast_to((WORLD_Z0 + rows * BLOCKS_PER_PIXEL).astype(np.float64)[:, None],
                         (len(rows), len(columns)))
    window = rivers[top:bottom + 1, left:right + 1]

    away, _ = _band(xs, zs, old[0][0], old[0][1], old[1][0], old[1][1])
    window[away <= old[2]] = 0

    away, into = _band(xs, zs, at[0], at[1], to[0], to[1])
    # Painted to put the game's water edge on the drawn width: a cell is water where its share clears `water`, so
    # the paint has to reach nothing at half the width over the share that is left - 0.3 of the way out, not 0.3
    # of the width, which drew a band seven thirds as wide as it was asked for.
    edge = (at[2] + (to[2] - at[2]) * into) / 2.0 / (1.0 - water)
    share = np.clip(1.0 - away / edge, 0.0, 1.0)
    painted = np.round(share * 255.0).astype(np.uint8)
    inside = away < edge
    window[inside] = np.maximum(window[inside], painted[inside])
    return rivers


def _course(points, step=4.0):
    """The points, run through a Catmull-Rom spline and sampled every few blocks."""
    padded = [points[0]] + list(points) + [points[-1]]
    course = []
    for i in range(1, len(padded) - 2):
        p0, p1, p2, p3 = padded[i - 1], padded[i], padded[i + 1], padded[i + 2]
        span = max(2, int(round(((p2[0] - p1[0]) ** 2 + (p2[1] - p1[1]) ** 2) ** 0.5 / step)))
        for s in range(span):
            t = s / float(span)
            t2, t3 = t * t, t * t * t
            course.append((0.5 * (2 * p1[0] + (-p0[0] + p2[0]) * t
                                  + (2 * p0[0] - 5 * p1[0] + 4 * p2[0] - p3[0]) * t2
                                  + (-p0[0] + 3 * p1[0] - 3 * p2[0] + p3[0]) * t3),
                           0.5 * (2 * p1[1] + (-p0[1] + p2[1]) * t
                                  + (2 * p0[1] - 5 * p1[1] + 4 * p2[1] - p3[1]) * t2
                                  + (-p0[1] + 3 * p1[1] - 3 * p2[1] + p3[1]) * t3)))
    course.append(points[-1])
    return course


def withywindle(rivers):
    """Bakes the Withywindle into a fine sheet of its own, the way the Bruinen has one.

    Eight blocks to the pixel cannot draw a channel seven blocks wide: the mask would say every square the course
    touched is river, and a thousand blocks of that is a staircase of eight-block steps, not a stream. So the
    corner the wood stands in is baked again at three blocks to the pixel - the coarse mask resampled over the
    window, so the Brandywine the river runs into keeps the shape it has - and the course is painted on top.

    Returns the window's own raster, one byte per fine cell, which is what the game reads inside it.
    """
    left = (WITHY_X0 - WORLD_X0) // BLOCKS_PER_PIXEL
    top = (WITHY_Z0 - WORLD_Z0) // BLOCKS_PER_PIXEL
    right = (WITHY_X1 - WORLD_X0) // BLOCKS_PER_PIXEL
    bottom = (WITHY_Z1 - WORLD_Z0) // BLOCKS_PER_PIXEL
    wide = (WITHY_X1 - WITHY_X0) // WITHY_BLOCKS
    deep = (WITHY_Z1 - WITHY_Z0) // WITHY_BLOCKS
    coarse = Image.fromarray(rivers[top:bottom, left:right])
    base = np.array(coarse.resize((wide, deep), Image.BILINEAR))
    fine = np.where(base >= WATER, 255, 0).astype(np.uint8)

    course = _course(WITHY_POINTS)
    xs = np.broadcast_to((WITHY_X0 + np.arange(wide) * WITHY_BLOCKS + WITHY_BLOCKS / 2.0)[None, :], (deep, wide))
    zs = np.broadcast_to((WITHY_Z0 + np.arange(deep) * WITHY_BLOCKS + WITHY_BLOCKS / 2.0)[:, None], (deep, wide))
    wet = np.zeros((deep, wide), dtype=bool)
    for (ax, az), (bx, bz) in zip(course, course[1:]):
        away, _ = _band(xs, zs, ax, az, bx, bz)
        wet |= away <= WITHY_WIDTH / 2.0
    fine[wet] = 255
    print("withywindle   %d blocks of course, %d x %d cells at %d blocks, %d water cells (%.1f%% of the window)"
          % (len(course), wide, deep, WITHY_BLOCKS, int(wet.sum()), 100.0 * wet.mean()))
    return fine


def report(name, image, path, raster):
    extra = ""
    if raster.dtype == np.uint8 and image.mode == "L":
        extra = " water %5.1f%%" % (100.0 * (raster >= WATER).mean())
    print("%-13s %dx%d %-6s %5.1f%% marked%s  %7.1f kB" % (
        name, image.size[0], image.size[1], image.mode, 100.0 * (raster > 0).mean(), extra,
        os.path.getsize(path) / 1024.0))


def north_turn(rivers, turn=RIVENDELL_NORTH_TURN, start=RIVENDELL_NORTH_FROM, full=RIVENDELL_NORTH_BY,
               window=RIVENDELL_NORTH_WINDOW):
    """Turns the stream along the build's north side `turn` blocks further north over its whole length.

    The band is moved rather than redrawn: every cell of the window takes what stood `turn` blocks south of it, eased
    in from `start` to `full` in x so the junction with the confluence keeps the course the drawing gives it. `turn`
    is rounded to whole cells, so thirty-two against eight-block cells is an exact four-cell shift and the band keeps
    its own edge.
    """
    x0, x1, z0, z1 = window
    left = max(0, int((x0 - WORLD_X0) // BLOCKS_PER_PIXEL))
    right = min(rivers.shape[1] - 1, int((x1 - WORLD_X0) // BLOCKS_PER_PIXEL))
    top = max(0, int((z0 - WORLD_Z0) // BLOCKS_PER_PIXEL))
    bottom = min(rivers.shape[0] - 1, int((z1 - WORLD_Z0) // BLOCKS_PER_PIXEL))
    piece = rivers[top:bottom + 1, left:right + 1]
    moved = piece.copy()
    for column in range(piece.shape[1]):
        x = WORLD_X0 + (left + column) * BLOCKS_PER_PIXEL
        share = 0.0 if x <= start else 1.0 if x >= full else (x - start) / float(full - start)
        cells = int(round(turn * share / BLOCKS_PER_PIXEL))
        if cells == 0:
            continue
        rows = np.arange(piece.shape[0]) + cells
        inside = rows < piece.shape[0]
        moved[inside, column] = piece[rows[inside], column]
        moved[~inside, column] = 0
    rivers[top:bottom + 1, left:right + 1] = moved
    return rivers


def reaches(only=None):
    """Puts the redraws into the baked river mask as it stands.

    The whole bake is not reproducible from the reference in `Reference` as it is now - the drawing has moved on
    from the masks that were committed, and re-baking rewrites the topography and the ranges as well - so a change
    to one reach is applied to the mask that is in the pack rather than by rebaking the world around it. Both are
    still in `fork()` and `north_turn()`, so a bake that is regenerated from the reference carries them too.

    `only` names one of them for the reaches that have already been applied: the north turn is a translation, and
    running it over the mask a second time turns the stream sixty-four blocks instead of thirty-two, so the pack's
    mask that already carries it has to be reached with `--fork` alone.
    """
    path = os.path.join(OUT, "rivers.png")
    raster = np.array(Image.open(path).convert("L"))
    after = raster
    if only in (None, "fork"):
        after = fork(after)
    if only in (None, "north"):
        after = north_turn(after)
    Image.fromarray(after).save(path)
    print("rivers.png    %dx%d L        %5.1f%% marked water  %7.1f kB"
          % (after.shape[1], after.shape[0], 100.0 * (after >= WATER).mean(), os.path.getsize(path) / 1024.0))
    if only in (None, "fork"):
        print("  the fork's arm drawn %d wide at %d,%d narrowing to %d at %d,%d, the old course cleared"
              % (RIVENDELL_FORK_AT[2], RIVENDELL_FORK_AT[0], RIVENDELL_FORK_AT[1],
                 RIVENDELL_FORK_TO[2], RIVENDELL_FORK_TO[0], RIVENDELL_FORK_TO[1]))
    if only in (None, "north"):
        print("  the north stream turned %d north from x %d, in full from x %d"
              % (RIVENDELL_NORTH_TURN, RIVENDELL_NORTH_FROM, RIVENDELL_NORTH_BY))


def main(argv=()):
    os.makedirs(OUT, exist_ok=True)
    if "--reaches" in argv:
        reaches()
        return
    if "--fork" in argv:
        reaches("fork")
        return
    if "--north" in argv:
        reaches("north")
        return
    if "--withy" in argv:
        path = os.path.join(OUT, "rivers.png")
        rivers = np.array(Image.open(path).convert("L"))
        fine = withywindle(rivers)
        out = os.path.join(OUT, "withywindle.png")
        Image.fromarray(fine).save(out)
        print("withywindle.png %dx%d L        %7.1f kB" % (fine.shape[1], fine.shape[0],
                                                         os.path.getsize(out) / 1024.0))
        return
    sx, ox, sz, oz = calibration()
    for source, name in (("ME_SimpleTopoTerrain_Rivers_albedo.png", "rivers.png"),
                         ("ME_SimpleTopoTerrain_Lakes_albedo.png", "lakes.png")):
        raster = coverage(os.path.join(REFERENCE, source), sx, ox, sz, oz)
        if name == "rivers.png":
            raster = mouths(raster, MOUTHS)
            raster = north_turn(fork(raster))
            withywindle(raster)
            print("  Rivendell's fork: %d wide at %d,%d narrowing to %d at %d,%d"
                  % (RIVENDELL_FORK_AT[2], RIVENDELL_FORK_AT[0], RIVENDELL_FORK_AT[1],
                     RIVENDELL_FORK_TO[2], RIVENDELL_FORK_TO[0], RIVENDELL_FORK_TO[1]))
        image = Image.fromarray(raster)
        path = os.path.join(OUT, name)
        image.save(path)
        report(name, image, path, raster)
    for source, name in (("AreaMasks_westernMountain.png", "mountains.png"),
                         ("Final Height.png", "height.png")):
        raster = crop(os.path.join(REFERENCE, source), sx, ox, sz, oz)
        image = Image.fromarray(raster)
        path = os.path.join(OUT, name)
        image.save(path)
        print("%-13s %dx%d %-6s %7.1f kB" % (name, image.size[0], image.size[1], image.mode,
                                             os.path.getsize(path) / 1024.0))
    raster = window(os.path.join(REFERENCE, "ME_SimpleTopoTerrain_Rivers_albedo.png"), sx, ox, sz, oz,
                    BRUINEN_X0, BRUINEN_X1, BRUINEN_Z0, BRUINEN_Z1, BRUINEN_BLOCKS, 100)
    image = Image.fromarray((raster > 0).astype(np.uint8) * 255)
    path = os.path.join(OUT, "bruinen.png")
    image.save(path)
    print("%-13s %dx%d %-6s %5.1f%% marked  %7.1f kB" % (
        "bruinen.png", image.size[0], image.size[1], image.mode, 100 * (raster > 0).mean(),
        os.path.getsize(path) / 1024.0))


if __name__ == "__main__":
    main(sys.argv[1:])
