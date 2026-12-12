#!/usr/bin/env python3
"""Draws the two Carn Dum sheets from the mod's own numbers.

    python tools/carn_shelf_sheet.py

Writes `docs/images/carn-dum-shelf-base.png` - the whole mass at one pixel to the block, the shelf and the split
mountain and nothing drawn on them, which is the sheet a plan is a copy of - `docs/images/carn-dum-shelf-pads.png`, the
same ground with a 100-block grid and every pad's flat outlined and named with its level - and
`docs/images/carn-dum-shelf-now.png`, the same ground with the nine places, the town's footprint, the slot and the grid -
and `docs/images/carn-dum-crag-shelf.png`, the crag close up with a section across the fins and one along the slot.

Both read the rules `ArdaMap` reads: the five pads and their steps, the eased foot, the hold-off from drawn water,
the one piece of the mass that is kept, and the crag's fins and slot. Nothing here is invented, so a sheet is the
ground the world will make. What it cannot show is the dressing: `TolkienSurfaceRules` gives the ground its stone,
coarse dirt, podzol and snow from the biome, and no height drawing has that in it.
"""

import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy import ndimage

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))

import arda_ground as arda  # noqa: E402
import arda_view as view  # noqa: E402

ROOT = HERE.parent

# `ArdaMap.CARN_PADS`: x, z, radius, top, the share of the outline's wander, and whether the flat keeps its radius.
PADS = (
    (4336, -8010, 200, 152, 100, 1),
    (4170, -7850, 145, 144, 100, 0),
    (4520, -7900, 155, 148, 100, 0),
    (4490, -7620, 155, 136, 100, 0),
    (4150, -7530, 145, 140, 100, 0),
)
LOBE, EDGE, NUDGE, GRAIN = 0.30, 0.12, 3.0, 1.5
STEP, TREAD, EASE = 2, 14, 12
CLIFF, LIP = 2, 6  # the short cliff at a pad's edge: courses a block, and the face's height
# the way's gate is `Contours.LINES`' "carndum-curtain" gate, 4,319, -7,819, at its level of 152
WAY_X, WAY_Z, WAY_WIDE, WAY_REACH, WAY_SIDE = 4319, -7819, 5, 96, 24
# the curtain wall's rim is read off the ground at 152, so the way leaves the first blocks at the gate alone
WAY_CLEAR = 4
# `ArdaMap.CARN_LEG_CUTS`: west, east, the far end's z, the neck's z, and the level whose shelf is taken down. Each
# arm is two courses down, so the shelf ends at its neck and a wall traced on it cannot run up the arm and back.
LEG_CUTS = (
    (4100, 4620, -8330, -8032, 148),
    (4070, 4170, -8200, -7958, 144),
    (4300, 4760, -8350, -7600, 144),
    # Balchorth's, 12 December 2026: a barrier across the 140 band's neck at the pad's north, not an arm's cut
    (4080, 4143, -7700, -7673, 140),
)
DRY_CLEAR, DRY_FADE, PAD_FLOOR, CELL, APRON = 8, 40, 40, 8, 8
APRON_WANDER = 6.0
RIM = 7

# `ArdaMap`'s crag: the pin is the town's north-west corner, and -z is north.
CARN_X, CARN_Z = 4264, -8000
WIDE, DEPTH = 145, 169
FIN, SLOT, SLOT_DEPTH = 30, 50, 110
FIN_WEST, FIN_EAST, NOSE, BASE = 287, 295, 197, 152
FALL, CREST, BITE, REACH = 1.7, 1.0, 6.0, 120
CLIMB, RIBS, RIBS_OFF = 0.8, 8.0, 30.0

PLACES = (
    ("Carn Dum", 4336, -7915), ("Urugarth", 4200, -7820), ("Himbar", 4520, -7945),
    ("Balchorth", 4190, -7458), ("Gorthwail", 3720, -8050), ("Barad Gularan", 4416, -7200),
    ("Gath Wor", 4480, -7560), ("Dan Gurch", 4400, -6900), ("Aughaire", 3650, -6900),
)

WINDOW = (3320, -9020, 1960, 2160)
RAMP = (
    (10, (92, 106, 86)), (90, (118, 128, 98)), (112, (136, 140, 108)), (134, (162, 158, 122)),
    (152, (176, 168, 132)), (170, (170, 164, 152)), (195, (156, 158, 162)),
    (240, (192, 194, 202)), (295, (244, 246, 252)),
)
WATER = (92, 138, 182)


def smooth(value):
    value = np.clip(value, 0.0, 1.0)
    return value * value * (3.0 - 2.0 * value)


def read_raster(raster, x, z):
    """A baked eight-block raster at block columns, bilinear between its pixels."""
    across = (x - view.WEST) / view.BLOCKS - 0.5
    along = (z - view.NORTH) / view.BLOCKS - 0.5
    left = np.clip(np.floor(across).astype(int), 0, raster.shape[1] - 2)
    top = np.clip(np.floor(along).astype(int), 0, raster.shape[0] - 2)
    fx = np.clip(across - left, 0.0, 1.0)
    fz = np.clip(along - top, 0.0, 1.0)
    return ((raster[top, left] * (1 - fx) + raster[top, left + 1] * fx) * (1 - fz)
            + (raster[top + 1, left] * (1 - fx) + raster[top + 1, left + 1] * fx) * fz)


def water_at(x, z):
    return (read_raster(view.RIVERS, x, z) >= view.WATER) | (read_raster(view.LAKES, x, z) >= view.WATER)


def pad_height(x, z, pad):
    """One pad's ladder, as `ArdaMap.carnPad` reads it: its level and how far the column stands outside its outline."""
    centre_x, centre_z, radius, top, wander, keeps = pad
    out = out_field(x, z, pad)
    level = np.where(out <= 0.0, float(top), top - STEP * np.floor(np.maximum(out, 0.0) / TREAD))
    if keeps:
        # the town's own footprint, and an apron round it whose edge wanders; the outline wanders anywhere else
        outside = np.maximum(np.maximum(CARN_X - x, x - (CARN_X + WIDE - 1)),
                             np.maximum(CARN_Z - z, z - (CARN_Z + DEPTH - 1)))
        apron = APRON + APRON_WANDER * (2.0 * arda._fractal(x, z, 24, 35) - 1.0)
        level = np.where(outside <= np.maximum(apron, 0.0), float(top), level)
    return level, out


def pad_field(x, z):
    """The height the pads ask for, the highest of them, as `ArdaMap.carnPad` reads it."""
    best = np.full(x.shape, -10_000.0)
    for pad in PADS:
        level, _ = pad_height(x, z, pad)
        best = np.maximum(best, level)
    return best


def apron_out(x, z):
    """How far a column stands outside the town's own ground, as `ArdaMap.carnApronOut` reads it."""
    outside = np.maximum(np.maximum(CARN_X - x, x - (CARN_X + WIDE - 1)),
                         np.maximum(CARN_Z - z, z - (CARN_Z + DEPTH - 1)))
    apron = APRON + APRON_WANDER * (2.0 * arda._fractal(x, z, 24, 35) - 1.0)
    return np.where(outside <= 0.0, outside, outside - apron)


def out_field(x, z, pad):
    """How far a column stands outside a pad's wandering outline, as `ArdaMap.carnOut` reads it."""
    centre_x, centre_z, radius, top, wander, keeps = pad
    run = np.hypot(x - centre_x, z - centre_z)
    share = wander / 100.0
    edge = radius * (1.0 + share * (
        LOBE * (2.0 * arda._fractal(x, z, 190, 31) - 1.0)
        + EDGE * (2.0 * arda._fractal(x, z, 70, 34) - 1.0)))
    # a lower pad keeps to its own radius outward: the bays are kept, the arms are not; the castle's rim is not capped
    if not keeps:
        edge = np.minimum(edge, radius)
    return run - edge + share * (
        NUDGE * (2.0 * arda._fractal(x, z, 48, 32) - 1.0)
        + GRAIN * (2.0 * arda._fractal(x, z, 24, 33) - 1.0))


def flat_field(x, z):
    """The four lower pads read as flats, as `ArdaMap.carnFlat` reads them: the lowest bank, or no cut at all."""
    best = np.full(x.shape, 1e9)
    for pad in PADS[1:]:
        centre_x, centre_z, radius, top = pad[0], pad[1], pad[2], pad[3]
        out = out_field(x, z, pad)
        lip = np.minimum(LIP, CLIFF * np.floor(np.maximum(out, 0.0)))
        beyond = STEP * np.floor(np.maximum(0.0, out - LIP / CLIFF) / TREAD)
        bank = np.where(out <= 0.0, float(top), top + lip + beyond)
        near = np.hypot(x - centre_x, z - centre_z) <= radius * 1.42 + TREAD * 40.0
        best = np.minimum(best, np.where(near, bank, 1e9))
    # the town's own ground is the castle's pad, held at its 152: no lower pad's bank cuts it
    return np.where(apron_out(x, z) <= 0.0, 1e9, best)


def flat_top_field(x, z):
    """The lowest pad top whose own outline covers a column, as `ArdaMap.carnFlatTop` reads it."""
    lowest = np.full(x.shape, 1e9)
    for pad in PADS[1:]:
        out = out_field(x, z, pad)
        lowest = np.where(out <= 0.0, np.minimum(lowest, float(pad[3])), lowest)
    return lowest


def shelf_grid(x0, z0, wide, deep):
    """The distance to drawn water and the one piece of the mass that is kept, as `Shelf` reads them."""
    xs = x0 + np.arange(wide) * CELL + CELL // 2
    zs = z0 + np.arange(deep) * CELL + CELL // 2
    XX, ZZ = np.meshgrid(xs, zs)
    dry = ndimage.distance_transform_edt(~water_at(XX, ZZ)) * CELL
    mass = (pad_field(XX, ZZ) > PAD_FLOOR) & (dry > DRY_CLEAR)
    labels, _ = ndimage.label(mass)
    home = labels[int(np.floor((-8010 - z0) / CELL)), int(np.floor((4336 - x0) / CELL))]
    return dry, (labels == home if home > 0 else mass), x0, z0


def read(grid, kept, x0, z0, x, z):
    along = (z - z0) / CELL - 0.5
    across = (x - x0) / CELL - 0.5
    left, top = np.floor(across).astype(int), np.floor(along).astype(int)
    fx, fz = across - left, along - top
    wide, deep = kept.shape[1], kept.shape[0]

    def cell(arr, c, r):
        return arr[np.clip(r, 0, deep - 1), np.clip(c, 0, wide - 1)]

    dry = ((cell(grid, left, top) * (1 - fx) + cell(grid, left + 1, top) * fx) * (1 - fz)
           + (cell(grid, left, top + 1) * (1 - fx) + cell(grid, left + 1, top + 1) * fx) * fz)
    return dry, cell(kept, left, top)


def crag(x, z, height):
    """`ArdaMap.carnDumCrag`: two fins with a slot, a talus, a crest that climbs, and notches in its shoulders."""
    front = CARN_Z - 1
    back = front - SLOT_DEPTH + 1
    margin = (WIDE - 2 * FIN - SLOT) // 2
    west_from, west_to = CARN_X + margin, CARN_X + margin + FIN - 1
    slot_from, slot_to = west_to + 1, west_to + SLOT
    east_from, east_to = slot_to + 1, slot_to + FIN
    near = (z < CARN_Z) & (x >= west_from - REACH) & (x <= east_to + REACH) & (z >= back - REACH)
    dz = np.maximum(0, np.maximum(back - z, z - front))
    west_out = np.hypot(np.maximum(0, np.maximum(west_from - x, x - west_to)), dz)
    east_out = np.hypot(np.maximum(0, np.maximum(east_from - x, x - east_to)), dz)
    shaped = np.maximum(FIN_WEST - FALL * west_out, FIN_EAST - FALL * east_out)
    to_end = np.clip(np.minimum(z - back, front - z) / (SLOT_DEPTH / 2.0), 0.0, 1.0)
    climb = to_end ** CLIMB
    away = smooth(np.abs(z - (back + front) / 2.0) / RIBS_OFF)
    on_fin = ((x >= west_from) & (x <= west_to)) | ((x >= east_from) & (x <= east_to))
    grain = (1.0 - np.abs(arda._fractal(x, z, 40, 77))) + 0.5 * (1.0 - np.abs(arda._fractal(x, z, 13, 79)))
    rib = np.where(on_fin, RIBS * np.clip(grain / 1.5, 0.0, 1.0) * climb * away, 0.0)
    for low, high, top in ((west_from, west_to, FIN_WEST), (east_from, east_to, FIN_EAST)):
        ridge_fall = np.maximum(0.0, np.abs(x - (low + high) / 2.0) - 1.0)
        shaped = np.where((x >= low) & (x <= high), np.minimum(shaped, top - CREST * ridge_fall - rib), shaped)
    shaped = shaped - (max(FIN_WEST, FIN_EAST) - NOSE) * (1.0 - climb)
    out = np.minimum(west_out, east_out)
    bite = smooth((out - 2.0) / 12.0)
    flank = (1.0 - np.abs(arda._fractal(x, z, 48, 71))) + 0.5 * (1.0 - np.abs(arda._fractal(x, z, 16, 73)))
    shaped = shaped + (flank / 1.5 - 0.5) * 2.0 * BITE * bite
    made = np.round(np.maximum(height, shaped))
    made = np.where(near, made, height)
    slot = (x >= slot_from) & (x <= slot_to) & (z >= back) & (z <= front)
    return np.where(slot, np.maximum(height, BASE), made)


def halve_field(x, z, made, cut):
    """One course where the ground stands on the lower half of its own two-course terrace, none elsewhere.

    The ground in front of the gate is two-course terraces, and the one that made a column is the taller of the
    town's rim stair and the lowest lower-pad bank - the two terms `ground` takes the maximum of. That term's own
    tread is the phase: seven blocks for the stair, fourteen for a pad's bank, counted from its outline. A column
    stands on the lower half of a tread when it is half a tread past the step it stands on, so cutting one course
    there turns the step of two into two steps of one. Only the governing term is read, because a terrace is
    halved off its own risers and not off another's.
    """
    outer = np.maximum(0.0, np.minimum(out_field(x, z, PADS[0]), apron_out(x, z)))
    stair = BASE - STEP * np.floor(outer / RIM)
    phase = outer - RIM * np.floor(outer / RIM)
    beneath = np.minimum(made, cut)
    governed = stair >= beneath
    halve = governed & (phase >= RIM / 2.0)
    # the raise: whichever pad's ladder stands at this ground, and only past its first tread, so no flat is cut
    for pad in PADS:
        level, out = pad_height(x, z, pad)
        run = np.floor(np.maximum(out, 0.0) / TREAD) * TREAD
        phase = np.maximum(out, 0.0) - run
        halve |= (np.abs(level - made) < 0.5) & (out >= TREAD) & (phase >= TREAD / 2.0)
    for pad in PADS[1:]:
        out = out_field(x, z, pad)
        lip = np.minimum(LIP, CLIFF * np.floor(np.maximum(out, 0.0)))
        beyond = STEP * np.floor(np.maximum(0.0, out - LIP / CLIFF) / TREAD)
        bank = np.where(out <= 0.0, float(pad[3]), pad[3] + lip + beyond)
        run = np.maximum(0.0, out - LIP / CLIFF)
        phase = run - TREAD * np.floor(run / TREAD)
        halve |= ~governed & (np.abs(bank - beneath) < 0.5) & (phase >= TREAD / 2.0)
    return halve.astype(float)


def way_report(made, shelf):
    """Prints the fan's cut depths and its steps: the numbers the owner reads before any chunk is cleared."""
    x0, z0, wide, deep = WINDOW
    xs, zs = np.arange(x0, x0 + wide), np.arange(z0, z0 + deep)
    XX, ZZ = np.meshgrid(xs, zs)
    along = ZZ - WAY_Z
    left = 1.0 - along / float(WAY_REACH)
    half = WAY_WIDE / 2.0 + (WAY_SIDE - WAY_WIDE / 2.0) * np.sqrt(np.maximum(0.0, 1.0 - left * left))
    on = (along >= WAY_CLEAR) & (along < WAY_REACH) & (np.abs(XX - WAY_X) <= half)
    cut = np.where(on, made - shelf, 0)
    print("the fan: %s columns, %d wide at its foot, %d blocks of run"
          % (format(int(on.sum()), ","), 2 * WAY_SIDE + 1, WAY_REACH))
    print("  cut: at most %d courses; %s columns cut and %s left as the shelf makes them"
          % (int(cut.max()), format(int((cut > 0).sum()), ","), format(int((cut == 0).sum()), ",")))
    for depth in range(int(cut.max()) + 1):
        print("    %d course%s: %s columns"
              % (depth, "" if depth == 1 else "s", format(int((cut == depth).sum()), ",")))
    for name, field in (("before", made), ("after", shelf)):
        drop = (field[1:, :] - field[:-1, :])
        down = drop[on[1:, :] & on[:-1, :]]
        up = down[down > 0]
        print("  %s: steps down %s (1 course %s, 2 or more %s, most %d), steps up %s, most %d"
              % (name, format(int((down < 0).sum()), ","), format(int((down == -1).sum()), ","),
                 format(int((down <= -2).sum()), ","), int(-down.min()) if down.size else 0,
                 format(int(up.size), ","), int(up.max()) if up.size else 0))
    print("  the gate's own line, x %d, run to the south:" % WAY_X)
    column = WAY_X - x0
    row = WAY_Z - z0
    for run in (0, 4, 8, 12, 16, 20, 24, 32, 40, 48, 56, 64, 72, 80, 88, 95):
        print("    run %2d: the shelf makes %d, the way lays %d"
              % (run, int(made[row + run, column]), int(shelf[row + run, column])))


def ground(x0, z0, wide, deep):
    """The ground the world answers: the drawing, then the shelf, then the crag."""
    xs, zs = np.arange(x0, x0 + wide), np.arange(z0, z0 + deep)
    XX, ZZ = np.meshgrid(xs, zs)
    drawn = np.asarray(arda.heights(XX, ZZ), dtype=float)
    dry, kept, gx, gz = shelf_grid(x0 - 128, z0 - 128, (wide + 256) // CELL, (deep + 256) // CELL)
    clear, hold = read(dry, kept, gx, gz, XX, ZZ)
    want = pad_field(XX, ZZ)
    lift = want - drawn
    risen = np.maximum(lift, 0.0) * smooth((clear - DRY_CLEAR) / DRY_FADE)
    risen = risen * smooth(risen / EASE)
    shelf = np.where((lift > 0) & hold & (clear > DRY_CLEAR), drawn + np.rint(risen), drawn)
    # a pad's own flat is one height: filled to its top where the drawing is lower, cut to it where it is higher
    flat = flat_top_field(XX, ZZ)
    shelf = np.where((flat < 1e9) & hold & (clear > DRY_CLEAR) & (flat > shelf), flat, shelf)
    # the four lower pads are flats of their own, cut into the mass; the town's rim is a stair down to them
    cut = flat_field(XX, ZZ)
    ground = np.minimum(shelf, cut)
    outside = np.maximum(0.0, np.minimum(out_field(XX, ZZ, PADS[0]), apron_out(XX, ZZ)))
    stair = BASE - STEP * np.floor(outside / RIM)
    # the town's rim stair is a floor wherever the ground stands: the join from 152 down to a pad is never a wall
    shelf = np.maximum(ground, stair)
    # the legs' cuts, as `ArdaMap.carnLegCut` takes them: each shelf's narrow arm, two courses down
    for west, east, far, neck, level in LEG_CUTS:
        arm = (shelf == level) & (ZZ <= neck) & (ZZ >= far) & (XX >= west) & (XX <= east)
        shelf = np.where(arm, shelf - 2, shelf)
    made = shelf
    # the way out of the gate: a fan that cuts each two-course terrace it stands on down to one-course steps, and
    # never stands over the ground under it
    along = ZZ - WAY_Z
    left = 1.0 - along / float(WAY_REACH)
    half = WAY_WIDE / 2.0 + (WAY_SIDE - WAY_WIDE / 2.0) * np.sqrt(np.maximum(0.0, 1.0 - left * left))
    on = (along >= WAY_CLEAR) & (along < WAY_REACH) & (np.abs(XX - WAY_X) <= half)
    shelf = np.where(on, made - halve_field(XX, ZZ, made, cut), made)
    return drawn, made, shelf, crag(XX, ZZ, shelf), water_at(XX, ZZ)


def tint(height):
    out = np.zeros(height.shape + (3,), dtype=np.float64)
    for index in range(len(RAMP) - 1):
        low, low_colour = RAMP[index]
        high, high_colour = RAMP[index + 1]
        band = (height >= low) & (height <= high)
        share = np.clip((height - low) / (high - low), 0.0, 1.0)[band]
        for channel in range(3):
            out[..., channel][band] = (low_colour[channel] + share * (high_colour[channel] - low_colour[channel]))
    return out


def paint(height, water, drawn):
    fx, fy = np.gradient(height)
    shade = np.clip(0.93 + 0.26 * (-fx - fy) / (1.0 + np.hypot(fx, fy)), 0.82, 1.10)
    picture = np.clip(tint(height) * shade[..., None], 0, 255)
    picture[water] = WATER
    step = np.floor(height / 2.0)
    edge = np.zeros(height.shape, dtype=bool)
    edge[:, 1:] |= step[:, 1:] != step[:, :-1]
    edge[1:, :] |= step[1:, :] != step[:-1, :]
    edge &= ~water & (height > drawn)
    picture[edge] *= 0.52
    ten = np.floor(height / 10.0)
    heavy = np.zeros(height.shape, dtype=bool)
    heavy[:, 1:] |= ten[:, 1:] != ten[:, :-1]
    heavy[1:, :] |= ten[1:, :] != ten[:-1, :]
    heavy &= ~water
    picture[heavy] *= 0.74
    return picture


def font(size):
    try:
        return ImageFont.load_default(size=size)
    except TypeError:
        return ImageFont.load_default()


def base_sheet(drawn, height, water):
    """The ground alone, with nothing drawn on it: the sheet every plan is a copy of."""
    picture = paint(height, water, drawn)
    image = Image.fromarray(np.uint8(np.clip(picture, 0, 255)))
    image.save(ROOT / "docs/images/carn-dum-shelf-base.png")
    print("wrote docs/images/carn-dum-shelf-base.png (%d x %d)" % (image.width, image.height))


PAD_MARKS = (
    ("the castle", (190, 40, 30)),
    ("Urugarth", (40, 90, 190)),
    ("Himbar", (28, 120, 74)),
    ("Gath Wor", (132, 60, 162)),
    ("Balchorth", (214, 128, 18)),
)


def pad_sheet(drawn, height, water):
    """The base ground marked up: every pad's flat outlined, its level named, and a grid to plan against."""
    x0, z0, wide, deep = WINDOW
    picture = np.uint8(np.clip(paint(height, water, drawn), 0, 255))
    margin = 60
    canvas = Image.new("RGB", (wide + margin * 2, deep + margin + 150), (250, 249, 245))
    canvas.paste(Image.fromarray(picture), (margin, margin + 44))
    draw = ImageDraw.Draw(canvas)
    big, small = font(34), font(21)

    def at(block_x, block_z):
        return margin + block_x - x0, margin + 44 + block_z - z0

    for grid_x in range(3300, 5300, 100):
        px = at(grid_x, z0)[0]
        draw.line([(px, margin + 44), (px, margin + 44 + deep)], fill=(126, 118, 104), width=1)
        draw.text((px + 3, margin + 18), str(grid_x), fill=(90, 84, 72), font=small)
    for grid_z in range(-9000, -6800, 100):
        py = at(x0, grid_z)[1]
        draw.line([(margin, py), (margin + wide, py)], fill=(126, 118, 104), width=1)
        draw.text((2, py - 10), str(grid_z), fill=(90, 84, 72), font=small)

    rows = np.arange(deep) + z0
    cols = np.arange(wide) + x0
    flats = []
    for index, pad in enumerate(PADS):
        centre_x, centre_z, radius, top = pad[0], pad[1], pad[2], pad[3]
        name, colour = PAD_MARKS[index]
        flat = (height == top) & (np.hypot(cols[None, :] - centre_x, rows[:, None] - centre_z) <= radius * 1.45)
        flats.append(flat)
        edge = flat & ~ndimage.binary_erosion(flat, iterations=1)
        edge = ndimage.binary_dilation(edge, iterations=1) & ~water
        marked = np.array(canvas.crop((margin, margin + 44, margin + wide, margin + 44 + deep)))
        marked[edge] = colour
        canvas.paste(Image.fromarray(marked), (margin, margin + 44))

    # a label stands on its own flat: at the pad's centre where the flat still covers it, and at the flat's middle
    # where the town's stair has taken that part of it
    labels = ((4452, -8038), None, None, None, None)
    for index, pad in enumerate(PADS):
        name, colour = PAD_MARKS[index]
        where = labels[index]
        if where is None:
            where = (pad[0], pad[1])
            row, col = pad[1] - z0, pad[0] - x0
            if not flats[index][row, col]:
                inside = np.nonzero(flats[index])
                if inside[0].size:
                    middle = (int(np.median(inside[0])) + z0, int(np.median(inside[1])) + x0)
                    where = (middle[1], middle[0])
        px, py = at(*where)
        draw.text((px + 10, py - 34), "%s  %d" % (name, pad[3]), fill=colour, font=small,
                  stroke_width=3, stroke_fill=(250, 249, 245))

    draw.rectangle([*at(CARN_X, CARN_Z), *at(CARN_X + WIDE - 1, CARN_Z + DEPTH - 1)],
                   outline=(120, 112, 100), width=1)

    draw.text((margin, 10), "Carn Dum: the shelf and the split mountain, with each pad's flat and its level",
              fill=(30, 30, 30), font=big)
    bottom = margin + 44 + deep + 20
    draw.line([(margin, bottom), (margin + 200, bottom)], fill=(30, 30, 30), width=5)
    draw.text((margin, bottom + 8), "200 blocks", fill=(30, 30, 30), font=small)
    draw.text((margin + 360, bottom + 8),
              "a line on every terrace, a heavy one every 10 courses, water blue.  100-block grid, its lines named in "
              "blocks.\nEach coloured line is the edge of one pad's flat and the number is the level that flat stands "
              "at.  The thin grey box is the town's 145 x 169 footprint.",
              fill=(80, 76, 68), font=small)
    canvas.save(ROOT / "docs/images/carn-dum-shelf-pads.png")
    print("wrote docs/images/carn-dum-shelf-pads.png (%d x %d)" % (canvas.width, canvas.height))


def wide_sheet(drawn, height, water):
    x0, z0, wide, deep = WINDOW
    picture = paint(height, water, drawn)
    margin = 60
    canvas = Image.new("RGB", (wide + margin * 2, deep + margin + 172), (250, 249, 245))
    canvas.paste(Image.fromarray(np.uint8(np.clip(picture, 0, 255))), (margin, margin + 44))
    draw = ImageDraw.Draw(canvas)
    big, small = font(34), font(21)

    def at(x, z):
        return margin + x - x0, margin + 44 + z - z0

    for grid_x in range(3300, 5300, 100):
        px = at(grid_x, z0)[0]
        draw.line([(px, margin + 44), (px, margin + 44 + deep)], fill=(120, 112, 98), width=1)
        draw.text((px + 3, margin + 18), str(grid_x), fill=(90, 84, 72), font=small)
    for grid_z in range(-9000, -6800, 100):
        py = at(x0, grid_z)[1]
        draw.line([(margin, py), (margin + wide, py)], fill=(120, 112, 98), width=1)
        draw.text((2, py - 10), str(grid_z), fill=(90, 84, 72), font=small)

    draw.rectangle([*at(CARN_X, CARN_Z), *at(CARN_X + WIDE - 1, CARN_Z + DEPTH - 1)],
                   outline=(190, 40, 30), width=2)
    slot_from = CARN_X + (WIDE - 2 * FIN - SLOT) // 2 + FIN
    draw.rectangle([*at(slot_from, CARN_Z - SLOT_DEPTH), *at(slot_from + SLOT - 1, CARN_Z - 1)],
                   outline=(214, 160, 30), width=2)
    draw.text((at(CARN_X, CARN_Z)[0] + 6, at(CARN_X, CARN_Z)[1] + 8), "the town 145 x 169",
              fill=(150, 30, 22), font=small)
    for name, block_x, block_z in PLACES:
        px, py = at(block_x, block_z)
        draw.ellipse([px - 4, py - 4, px + 4, py + 4], fill=(30, 30, 30))
        draw.text((px + 8, py - 9), "%s %d" % (name, int(height[block_z - z0, block_x - x0])),
                  fill=(24, 24, 24), font=small)

    draw.text((margin, 10), "Carn Dum: the shelf and the split mountain as the mod makes them, 10 December 2026",
              fill=(30, 30, 30), font=big)
    bottom = margin + 44 + deep + 20
    draw.line([(margin, bottom), (margin + 200, bottom)], fill=(30, 30, 30), width=5)
    draw.text((margin, bottom + 8), "200 blocks", fill=(30, 30, 30), font=small)
    draw.text((margin + 360, bottom + 8),
              "red: the town's footprint   yellow: the slot 50 wide   dots: the nine places, with the height a piece "
              "seats at\na line on every terrace, a heavy one every 10 courses, water blue.  The town's own footprint and "
              "8 blocks round it are held flat at 152; every pad's outline wanders both ways",
              fill=(80, 76, 68), font=small)
    canvas.save(ROOT / "docs/images/carn-dum-shelf-now.png")
    print("wrote docs/images/carn-dum-shelf-now.png")


def crag_sheet(drawn, height, water):
    x0, z0, wide, deep = 4126, -8272, 422, 466
    scale = 2
    plan = Image.fromarray(np.uint8(np.clip(paint(height, water, drawn), 0, 255)))
    plan = plan.resize((plan.width * scale, plan.height * scale), Image.NEAREST)
    draw = ImageDraw.Draw(plan)
    small, label = font(15), font(19)

    def at(block_x, block_z):
        return (block_x - x0) * scale, (block_z - z0) * scale

    draw.rectangle([*at(CARN_X, CARN_Z), *at(CARN_X + WIDE - 1, CARN_Z + DEPTH - 1)],
                   outline=(255, 255, 255), width=2)
    slot_from = CARN_X + (WIDE - 2 * FIN - SLOT) // 2 + FIN
    draw.rectangle([*at(slot_from, CARN_Z - SLOT_DEPTH), *at(slot_from + SLOT - 1, CARN_Z - 1)],
                   outline=(255, 214, 96), width=1)
    draw.text(at(CARN_X + 4, CARN_Z + 10), "the town 145 x 169", fill=(255, 255, 255), font=small)
    draw.text(at(slot_from + 6, CARN_Z - 16), "slot", fill=(255, 214, 96), font=small)
    draw.text(at(x0 + 4, z0 + 8), "north up", fill=(40, 40, 40), font=small)

    column = slot_from + SLOT // 2 - x0
    row = -8055 - z0

    def section(profile, floor, title):
        top, bottom = 300, 120
        panel = Image.new("RGB", (plan.width, (top - bottom) * scale + 46), (250, 250, 248))
        pen = ImageDraw.Draw(panel)
        for index in range(min(len(profile), plan.width // scale)):
            for y in range(int(floor[index]), int(profile[index]) + 1):
                if bottom <= y <= top:
                    shade = 122 if y > floor[index] + 1 else 92
                    pen.rectangle([index * scale, (top - y) * scale + 32,
                                   index * scale + scale - 1, (top - y) * scale + 32 + scale - 1],
                                  fill=(shade, shade, shade + 4))
        for level in range(160, 300, 20):
            y = (top - level) * scale + 32
            pen.line([(0, y), (panel.width, y)], fill=(226, 224, 220))
            pen.text((4, y - 14), str(level), fill=(90, 90, 90), font=small)
        pen.text((8, 6), title, fill=(40, 40, 40), font=label)
        return panel

    across = section(height[row, :], drawn[row, :], "across the fins, west to east: the slot between them at 152")
    along = section(height[:, column], drawn[:, column],
                    "along the slot, north to south: the ridge, the slot, then the town")
    out = Image.new("RGB", (plan.width, plan.height + across.height + along.height + 8), (250, 250, 248))
    out.paste(plan, (0, 0))
    out.paste(across, (0, plan.height + 4))
    out.paste(along, (0, plan.height + across.height + 8))
    out.save(ROOT / "docs/images/carn-dum-crag-shelf.png")
    print("wrote docs/images/carn-dum-crag-shelf.png (%d x %d)" % (out.width, out.height))


def main():
    drawn, made, shelf, height, water = ground(*WINDOW)
    base_sheet(drawn, height, water)
    pad_sheet(drawn, height, water)
    wide_sheet(drawn, height, water)
    way_report(made, shelf)
    raised = height > drawn
    rows, cols = np.nonzero(raised)
    x0, z0 = WINDOW[0], WINDOW[1]
    print("raised %s columns, ground %d..%d" % (format(int(raised.sum()), ","), int(height.min()), int(height.max())))
    print("raised ground runs x %d..%d by z %d..%d"
          % (x0 + cols.min(), x0 + cols.max(), z0 + rows.min(), z0 + rows.max()))
    print("the trim box is x 3,536..4,927 by z -8,928..-7,265")
    box = (4126, -8272, 422, 466)
    cut = (slice(box[1] - z0, box[1] - z0 + box[3]), slice(box[0] - x0, box[0] - x0 + box[2]))
    crag_sheet(drawn[cut], height[cut], water[cut])


if __name__ == "__main__":
    main()
