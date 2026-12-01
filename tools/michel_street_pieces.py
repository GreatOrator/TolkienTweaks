"""The three street pieces Michel Delving drew itself, as the one drawing in docs/michel-street-pieces.png.

Each is read out of its template in ``micheldelving/`` - the same file the plan lays - so the drawing
cannot drift from the town: a course added to a piece, or a block entity's text given to a sign, is in
the picture the next time this runs. One block is one cell, drawn in isometric, and a block is drawn at
its own shape rather than as a cube where its shape is the point: fences and walls are posts, slabs are
half a course, stairs are a step, wall signs are a plate on the face they hang from, and the trough's
water sits a little under its rim, which is what the piece does.

    python tools/michel_street_pieces.py

writes ``docs/michel-street-pieces.png``. Nothing is placed in a world: it is a drawing of three files.
"""
import pathlib
import sys

from PIL import Image, ImageDraw, ImageFont

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import grab_build as gb  # noqa: E402

FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"
OUT = HERE / "docs/michel-street-pieces.png"

# ---- the page ------------------------------------------------------------------------------------
PAGE = (250, 246, 238)
CARD = (255, 255, 255)
BORDER = (228, 219, 203)
INSET = (243, 234, 217)
INK = (36, 33, 28)
MUTED = (122, 114, 101)
RULE = (226, 218, 203)
W, H = 1280, 560
MARGIN = 30
GAP = 18

# ---- the town's palette, one colour a material ---------------------------------------------------
COLOURS = {
    "cobblestone": (124, 124, 121),
    "cobblestone_wall": (112, 112, 109),
    "stone_bricks": (137, 137, 132),
    "stone_brick_wall": (124, 124, 120),
    "water": (78, 112, 168),
    "oak_log": (158, 126, 76),
    "oak_wood": (158, 126, 76),
    "stripped_oak_log": (196, 170, 118),
    "spruce_log": (96, 72, 46),
    "spruce_wood": (96, 72, 46),
    "stripped_spruce_log": (168, 140, 96),
    "dark_oak_log": (74, 54, 32),
    "dark_oak_wood": (74, 54, 32),
    "stripped_dark_oak_log": (150, 118, 74),
    "oak_planks": (172, 140, 88),
    "spruce_planks": (116, 86, 54),
    "dark_oak_planks": (86, 62, 38),
    "oak_fence": (162, 130, 78),
    "spruce_fence": (110, 82, 52),
    "oak_slab": (172, 140, 88),
    "spruce_slab": (116, 86, 54),
    "oak_stairs": (172, 140, 88),
    "spruce_stairs": (116, 86, 54),
    "oak_wall_sign": (214, 199, 162),
    "spruce_trapdoor": (104, 78, 48),
    "oak_trapdoor": (156, 126, 78),
}
SIGN_RIM = (186, 150, 62)
FALLBACK = (150, 140, 120)


def colour_of(name):
    key = name.split(":", 1)[-1]
    if key in COLOURS:
        return COLOURS[key]
    for wood in ("dark_oak", "stripped_oak", "stripped_spruce", "oak", "spruce", "jungle", "acacia"):
        if key.startswith(wood + "_"):
            base = key.replace(wood, "", 1).lstrip("_")
            return COLOURS.get(wood + "_" + base, COLOURS.get(wood + "_planks", FALLBACK))
    return FALLBACK


def shade(rgb, factor):
    return tuple(max(0, min(255, int(round(c * factor)))) for c in rgb)


# ---- isometric -----------------------------------------------------------------------------------
COS30 = 0.8660254


class View:
    """The projection: +x goes right and down, +z goes left and down, +y goes up.

    The scale and the origin are the canvas the piece is drawn on, which is the supersampled one: a
    drawing is made at twice its size and reduced, so its edges are clean at the size it is printed.
    """

    def __init__(self, scale, ox=0.0, oy=0.0):
        self.s = scale
        self.hw = scale * COS30
        self.hh = scale * 0.5
        self.ox = ox
        self.oy = oy

    def at(self, x, y, z):
        return (self.ox + (x - z) * self.hw, self.oy + (x + z) * self.hh - y * self.s)


def quad(draw, points, rgb, edge=None):
    draw.polygon(points, fill=rgb, outline=edge)


def box(draw, view, x0, y0, z0, x1, y1, z1, rgb, water=False):
    """Axis-aligned box between two corners in cell units, its three visible faces shaded."""
    top = [view.at(x0, y1, z0), view.at(x1, y1, z0), view.at(x1, y1, z1), view.at(x0, y1, z1)]
    east = [view.at(x1, y0, z0), view.at(x1, y1, z0), view.at(x1, y1, z1), view.at(x1, y0, z1)]
    south = [view.at(x0, y0, z1), view.at(x0, y1, z1), view.at(x1, y1, z1), view.at(x1, y0, z1)]
    if water:
        quad(draw, east, shade(rgb, 0.80) + (205,))
        quad(draw, south, shade(rgb, 0.66) + (205,))
        quad(draw, top, shade(rgb, 1.05) + (205,))
    else:
        quad(draw, east, shade(rgb, 0.74))
        quad(draw, south, shade(rgb, 0.58))
        quad(draw, top, shade(rgb, 1.10))


def post(draw, view, x, y, z, rgb, wide=0.25, tall=1.0):
    half = wide / 2.0
    cx, cz = x + 0.5, z + 0.5
    box(draw, view, cx - half, y, cz - half, cx + half, y + tall, cz + half, rgb)


def stair(draw, view, x, y, z, rgb, facing="south"):
    """A bottom step across the whole cell and the high half on the side the stairs face away from."""
    box(draw, view, x, y, z, x + 1, y + 0.5, z + 1, rgb)
    if facing in ("south", "north"):
        if facing == "south":
            box(draw, view, x, y + 0.5, z, x + 1, y + 1, z + 0.5, rgb)
        else:
            box(draw, view, x, y + 0.5, z + 0.5, x + 1, y + 1, z + 1, rgb)
    else:
        if facing == "east":
            box(draw, view, x, y + 0.5, z, x + 0.5, y + 1, z + 1, rgb)
        else:
            box(draw, view, x + 0.5, y + 0.5, z, x + 1, y + 1, z + 1, rgb)


def wall_sign(draw, view, x, y, z, facing, paper=(214, 199, 162)):
    """A sign is a plate on the face of its own cell that the block behind it holds up.

    A wall sign facing south is hung on the block to its north, so its board is the cell's near face:
    the sign is drawn where it is, not a course in front of the board it hangs on.
    """
    out = 0.02
    half_w, low, high = 0.36, 0.26, 0.76
    if facing == "south":
        plane = z + out
        plate = [view.at(x + 0.5 - half_w, y + low, plane), view.at(x + 0.5 + half_w, y + low, plane),
                 view.at(x + 0.5 + half_w, y + high, plane), view.at(x + 0.5 - half_w, y + high, plane)]
    elif facing == "north":
        plane = z + 1 - out
        plate = [view.at(x + 0.5 - half_w, y + low, plane), view.at(x + 0.5 + half_w, y + low, plane),
                 view.at(x + 0.5 + half_w, y + high, plane), view.at(x + 0.5 - half_w, y + high, plane)]
    elif facing == "east":
        plane = x + 1 - out
        plate = [view.at(plane, y + low, z + 0.5 - half_w), view.at(plane, y + low, z + 0.5 + half_w),
                 view.at(plane, y + high, z + 0.5 + half_w), view.at(plane, y + high, z + 0.5 - half_w)]
    else:
        plane = x + out
        plate = [view.at(plane, y + low, z + 0.5 - half_w), view.at(plane, y + low, z + 0.5 + half_w),
                 view.at(plane, y + high, z + 0.5 + half_w), view.at(plane, y + high, z + 0.5 - half_w)]
    quad(draw, plate, paper)
    draw.line(plate + [plate[0]], fill=SIGN_RIM, width=max(1, int(view.s * 0.05)))


def read(name):
    root = gb.read_nbt((FOLDER / (name + ".nbt")).read_bytes())
    blocks, size = gb.blocks_from_template(root)
    return blocks, size


def draw_piece(name, area_w, area_h):
    """One piece on its own page-sized canvas, scaled to fit the area it is given."""
    blocks, size = read(name)
    wide, tall, deep = size
    span = (wide + deep)
    fit = min(area_w / ((span + 1) * COS30), area_h / ((span + 1) * 0.5 + tall + 1))
    scale = fit * 2  # twice the size, so the drawing is reduced rather than stepped
    hw, hh = scale * COS30, scale * 0.5
    low_x, high_x = -deep * hw, wide * hw
    low_y, high_y = -tall * scale, (wide + deep) * hh
    left = (area_w * 2 - (high_x - low_x)) / 2.0 - low_x
    top = (area_h * 2 - (high_y - low_y)) / 2.0 - low_y
    view = View(scale, left, top)
    img = Image.new("RGBA", (int(area_w * 2), int(area_h * 2)), INSET + (255,))
    draw = ImageDraw.Draw(img, "RGBA")
    for (x, y, z) in sorted(blocks, key=lambda c: (c[0] + c[1] + c[2], c[1])):
        state = blocks[(x, y, z)]
        name_ = state[0]
        props = dict(state[1]) if len(state) > 1 else {}
        key = name_.split(":", 1)[-1]
        rgb = colour_of(name_)
        if key.endswith("_wall_sign"):
            wall_sign(draw, view, x, y, z, props.get("facing", "south"))
            continue
        if key in ("water",):
            box(draw, view, x, y, z, x + 1, y + 0.875, z + 1, rgb, water=True)
            continue
        if key.endswith("_slab") or key in ("soul_sand", "dirt_path"):
            box(draw, view, x, y, z, x + 1, y + 0.5, z + 1, rgb)
            continue
        if key.endswith("_stairs"):
            stair(draw, view, x, y, z, rgb, props.get("facing", "south"))
            continue
        if key.endswith("_fence"):
            post(draw, view, x, y, z, rgb, wide=0.25)
            continue
        if key.endswith("_wall"):
            post(draw, view, x, y, z, rgb, wide=0.34)
            continue
        box(draw, view, x, y, z, x + 1, y + 1, z + 1, rgb)

    small = img.resize((area_w, area_h), Image.LANCZOS)
    return small, size, len(blocks)


# ---- the page as it is written -------------------------------------------------------------------
def font(size, bold=False):
    names = ["segoeuib.ttf", "segoeui.ttf"] if bold else ["segoeui.ttf"]
    names += ["arialbd.ttf", "arial.ttf", "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"]
    for name in names:
        for root in ("C:/Windows/Fonts/", "/usr/share/fonts/truetype/", ""):
            try:
                return ImageFont.truetype(root + name, size)
            except OSError:
                continue
    return ImageFont.load_default(size=size)


CARDS = [
    ("trough", "A stone watering trough",
     "Cobbled base, a walled rim and a 3 × 1 channel of water standing under it. For the verge at the "
     "byre's end of the north lane, or beside the well yard."),
    ("woodpile", "Firewood, split and stacked",
     "Two courses of logs with their cut ends to the street - oak, spruce and dark oak, plain and "
     "stripped - the top course a log short at one end, and the block it is split on beside it, on the "
     "course of cobblestone that lifts it off the grass."),
    ("notice", "The town's notice board",
     "Two oak posts on a stone foot, a spruce board with three signs pinned to its face, and a pent roof "
     "of stairs and slab. The foot is the piece's paving and the signs carry the town's notices, so the "
     "board is turned to face its lane."),
]

TITLE = "Michel Delving — the three street pieces"
SUBTITLE = "Drawn from the templates in micheldelving/, in the town's own palette. Nothing is placed in the town yet."
FOOTER = ("Isometric, one block to a cell, fences, slabs, stairs, walls and signs are drawn at their own shape, "
          "and the trough's water a little under its rim.")


def wrap(draw, text, fnt, width):
    words = text.split()
    lines, line = [], ""
    for word in words:
        trial = (line + " " + word).strip()
        if draw.textlength(trial, font=fnt) <= width or not line:
            line = trial
        else:
            lines.append(line)
            line = word
    if line:
        lines.append(line)
    return lines


def main():
    page = Image.new("RGB", (W, H), PAGE)
    draw = ImageDraw.Draw(page)
    f_title, f_sub = font(26, True), font(15)
    f_card, f_stat, f_body, f_foot = font(17, True), font(12), font(12), font(12)

    draw.text((MARGIN, MARGIN), TITLE, font=f_title, fill=INK)
    draw.text((MARGIN, MARGIN + 36), SUBTITLE, font=f_sub, fill=MUTED)
    draw.line([(MARGIN, MARGIN + 62), (W - MARGIN, MARGIN + 62)], fill=RULE, width=1)

    card_w = (W - 2 * MARGIN - 2 * GAP) // 3
    card_top = MARGIN + 78
    card_h = H - card_top - MARGIN - 26
    inner = 14
    drawing_w = card_w - 2 * inner
    drawing_h = 226

    drawn = []
    for index, (name, title, caption) in enumerate(CARDS):
        x0 = MARGIN + index * (card_w + GAP)
        y0 = card_top
        draw.rounded_rectangle([x0, y0, x0 + card_w, y0 + card_h], radius=10, fill=CARD, outline=BORDER, width=1)
        draw.text((x0 + inner + 6, y0 + 20), title, font=f_card, fill=INK)
        pic, size, count = draw_piece(name, drawing_w, drawing_h)
        drawn.append((name, size, count))
        stat = "%d × %d × %d  ·  %d blocks  ·  file %d × %d × %d" % (
            size[0], size[2], size[1], count, size[0], size[1], size[2])
        draw.text((x0 + inner + 6, y0 + 46), stat, font=f_stat, fill=MUTED)
        inset_top = y0 + 68
        page.paste(pic.convert("RGB"), (x0 + inner, inset_top), pic)
        draw.rounded_rectangle([x0 + inner, inset_top, x0 + inner + drawing_w, inset_top + drawing_h],
                               radius=8, outline=BORDER, width=1)
        lines = wrap(draw, caption, f_body, drawing_w - 8)
        text_y = inset_top + drawing_h + 18
        for line in lines:
            draw.text((x0 + inner + 4, text_y), line, font=f_body, fill=INK)
            text_y += 17

    draw.line([(MARGIN, H - MARGIN - 14), (W - MARGIN, H - MARGIN - 14)], fill=RULE, width=1)
    draw.text((MARGIN, H - MARGIN - 4), FOOTER, font=f_foot, fill=MUTED)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    page.save(OUT, "PNG", optimize=True)
    for name, size, count in drawn:
        print("%-9s %d x %d x %d, %d blocks" % (name, size[0], size[1], size[2], count))
    print("wrote", OUT.relative_to(HERE))
    return 0


if __name__ == "__main__":
    sys.exit(main())
