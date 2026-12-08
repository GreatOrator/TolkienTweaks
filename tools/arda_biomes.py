"""Paints the drawing's biomes, its rivers and its pins as one map.

The raster is the generator's own answer, `ArdaMap.sample()` over a window (see `tools/sampleprobe.gradle`)
and nothing built or pinned in it: the country a column reads as, the level its water is laid at, and
whether it is river, shore or a sea. Each country is coloured by its biome's family, named where it stands,
and the drawn rivers and lakes are painted over it; the Withywindle is drawn on top from its own fine sheet,
because nine blocks is under half a pixel at the whole map's scale.

    ./gradlew -I tools/sampleprobe.gradle ardaSample -x createMinecraftArtifacts -q \\
        -PprobeArgs="map -5120 -10240 19456 8192 16 build/tmp/arda-biomes.bin"
    python tools/arda_biomes.py build/tmp/arda-biomes.bin docs/images/arda-biomes.png --withy --pins

The palette is by country, not by biome id, because the countries that share a biome are the ones worth
telling apart on a map: the two Mirkwoods and Fangorn are all woods and are not the same wood.
"""
import os
import re
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import arda_frame  # noqa: E402
import arda_map  # noqa: E402
import arda_masks  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SOURCE = "src/main/java/com/greatorator/tolkienmobs/world/registration/ArdaMap.java"
PIN_SOURCE = "src/main/java/com/greatorator/tolkienmobs/faction/Pins.java"
MARGIN = 70

RIVER = np.array((74, 138, 206), dtype=np.float64)
LAKE = np.array((62, 126, 196), dtype=np.float64)
DEEP = np.array((22, 52, 104), dtype=np.float64)
WITHY = (232, 142, 34)
EMPTY = np.array((206, 204, 196), dtype=np.float64)

# A colour a country, not a biome: the ones that share a biome are the ones a map has to tell apart.
COLOURS = {
    "FROZEN_SEA": (168, 198, 214), "TEMPERATE_SEA": (128, 172, 204), "WARM_SEA": (108, 164, 196),
    "FORODWAITH": (206, 212, 214), "FOROCHEL": (168, 186, 176), "FOROCHEL_SLOPES": (146, 168, 158),
    "LINDON": (112, 152, 96), "BLUE_MOUNTAINS": (150, 150, 162), "ERED_MITHRIN": (160, 154, 160),
    "IRON_HILLS": (146, 136, 120),
    "ERIADOR": (150, 172, 108), "ANGMAR": (122, 116, 110), "RHUDAUR": (140, 138, 118),
    "SHIRE": (132, 178, 88), "OLD_FOREST": (62, 116, 66), "BARROW_DOWNS": (122, 142, 90),
    "DUNLAND": (132, 142, 100),
    "HITHAEGLIR": (192, 192, 198), "GUNDABAD": (176, 170, 176), "FIRIEN": (120, 150, 100),
    "TROLLSHAWS": (104, 130, 94), "IMLADRIS": (78, 140, 102), "LORINAND": (96, 150, 104),
    "FANGORN": (74, 124, 74),
    "MIRKWOOD": (54, 94, 60), "MIRKWOOD_SPOOKY": (44, 78, 50), "WILD_WOOD": (70, 110, 70),
    "GLADDEN": (126, 160, 110), "RHUN": (170, 156, 110),
    "ROHAN": (156, 170, 96), "WHITE_MOUNTAINS": (214, 214, 220), "GONDOR": (150, 166, 106),
    "MARSHES": (100, 130, 110), "DEAD_MARSHES": (90, 110, 96), "DAGORLAD": (130, 120, 100),
    "ITHILIEN": (110, 146, 90), "MORDOR": (96, 86, 80), "ASH_MOUNTAINS": (120, 106, 100),
    "NURN": (110, 110, 90), "HARAD": (200, 180, 120),
    "DALE": (140, 166, 106), "EREGION": (120, 150, 96), "ETTENMOORS": (128, 130, 104),
    "ERYN_VORN": (86, 120, 82), "BROWN_LANDS": (150, 136, 106), "EMYN_MUIL": (150, 146, 136),
    "BELFALAS": (116, 150, 96), "KHAND": (196, 176, 120), "UMBAR": (186, 170, 126),
    "DORWINION": (140, 160, 100), "MINHIRIATH": (100, 136, 92), "CARDOLAN": (120, 156, 100),
    "ENEDWAITH": (130, 150, 106), "EASTERN_WASTE": (140, 130, 120),
}


def countries():
    """The Country enum in the order the sample answers it, with each country's biome."""
    text = open(os.path.join(ROOT, SOURCE), encoding="utf-8").read()
    block = text[text.index("public enum Country {"):]
    block = block[:block.index("\n        private final ResourceKey<Biome> biome;")]
    names, biomes = [], {}
    for line in block.splitlines():
        found = re.match(r"\s{8}([A-Z][A-Z_0-9]*)\(", line)
        if not found:
            continue
        name = found.group(1)
        names.append(name)
        inside = line[found.end():]
        key = inside.split(",")[0].strip()
        if "." in key:
            whole, short = key.split(".", 1)
            biomes[name] = ("minecraft:" if whole == "Biomes" else "tolkienmobs:") + short.lower()
        else:
            biomes[name] = key
    return names, biomes


def pins():
    text = open(os.path.join(ROOT, PIN_SOURCE), encoding="utf-8").read()
    found = re.findall(r'Map\.entry\("([^"]+)",\s*new BlockPos\((-?\d+),\s*(-?\d+),\s*(-?\d+)\)\)', text)
    return [(name, int(x), int(z)) for name, x, y, z in found]


def label(draw, spots, text, size, colour, halo=(255, 255, 255)):
    face = arda_map.font(size)
    box = draw.textbbox(spots, text, font=face)
    for placed in label.placed:
        if not (box[2] < placed[0] or box[0] > placed[2] or box[3] < placed[1] or box[1] > placed[3]):
            return None
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1), (-1, -1), (1, 1), (-1, 1), (1, -1)):
        draw.text((spots[0] + dx, spots[1] + dy), text, font=face, fill=halo)
    draw.text(spots, text, font=face, fill=colour)
    label.placed.append(box)
    return box


label.placed = []


def main(argv):
    if len(argv) < 2:
        raise SystemExit(__doc__)
    source = argv[1]
    out = argv[2] if len(argv) > 2 else source.rsplit(".", 1)[0] + ".png"
    marks, withy, title, grid = False, False, "", 0
    index = 3
    while index < len(argv):
        if argv[index] == "--pins":
            marks = True
        elif argv[index] == "--withy":
            withy = True
        elif argv[index] == "--grid":
            grid = int(argv[index + 1])
            index += 1
        elif argv[index] == "--title":
            title = argv[index + 1]
            index += 1
        else:
            raise SystemExit("unknown argument " + argv[index])
        index += 1

    width, height, step, x0, z0, fields = arda_map.load(source)
    names, biomes = countries()
    level = fields["w"].astype(np.float64)
    ground = fields["h"].astype(np.float64)
    flags = fields["f"]
    code = fields["c"].astype(np.int16)

    sea = (flags & 8) != 0
    river = (flags & 2) != 0
    water = (ground < level) | river
    depth = np.where(water, np.maximum(0.0, level - ground), 0.0)

    rgb = np.zeros((height, width, 3), dtype=np.float64)
    rgb[:] = EMPTY
    counts = {}
    for ordinal, name in enumerate(names):
        cells = code == ordinal
        if not cells.any():
            continue
        counts[name] = int(cells.sum())
        rgb[cells] = COLOURS.get(name, (150, 150, 150))

    rgb *= arda_map.shade_of(np.where(water, level, ground), step)
    lake = water & ~sea & ~river
    rgb[river] = RIVER
    rgb[lake] = LAKE
    share = np.clip(depth / 80.0, 0.0, 1.0)[..., None]
    drowned = (sea & water)[..., None]
    rgb = np.where(drowned, rgb * (1.0 - share * 0.85) + DEEP * (share * 0.85), rgb)

    edge = arda_map.borders(code)
    edge &= ~water
    rgb[edge] *= 0.72
    picture = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8))
    draw = ImageDraw.Draw(picture)

    def across(block_x):
        return (block_x - x0) / float(step)

    def along(block_z):
        return (block_z - z0) / float(step)

    if withy:
        course = arda_masks._course(arda_masks.WITHY_POINTS)
        draw.line([(across(x), along(z)) for x, z in course], fill=WITHY,
                  width=2 if step <= 8 else 3, joint="curve")
        for spot in (arda_masks.WITHY_POINTS[0], arda_masks.WITHY_POINTS[-1]):
            left, top = across(spot[0]), along(spot[1])
            draw.ellipse([left - 3, top - 3, left + 3, top + 3], fill=WITHY, outline=(255, 255, 255))

    for name in sorted(counts, key=counts.get, reverse=True):
        if counts[name] < 12:
            continue
        rows, columns = np.nonzero(code == names.index(name))
        left = int(np.median(columns)) - int(len(name) * 3.4)
        top = int(np.median(rows)) - 8
        if 0 <= left < width and 0 <= top < height:
            label(draw, (left, top), name.replace("_", " ").title(), 15 if counts[name] > 400 else 12,
                  (20, 24, 30))

    if marks:
        for name, block_x, block_z in pins():
            left, top = across(block_x), along(block_z)
            if not (0 <= left < width and 0 <= top < height):
                continue
            draw.ellipse([left - 4, top - 4, left + 4, top + 4], fill=(206, 40, 40),
                         outline=(255, 255, 255))
            label(draw, (int(left) + 7, int(top) - 20), name, 13, (150, 26, 26))

    span_x, span_z = (width - 1) * step, (height - 1) * step
    caption = title or "Arda: the drawing's biomes, rivers and pins"
    caption = "%s   x %d..%d   z %d..%d   %d blocks to the pixel" % (
        caption, x0, x0 + span_x, z0, z0 + span_z, step)
    canvas = Image.new("RGB", (width + MARGIN * 2, height + MARGIN * 2), (250, 250, 248))
    canvas.paste(picture, (MARGIN, MARGIN))
    final = ImageDraw.Draw(canvas)

    def to_canvas(block_x, block_z):
        return MARGIN + across(block_x), MARGIN + along(block_z)

    if grid:
        first = int(np.ceil(x0 / float(grid))) * grid
        for block_x in range(first, x0 + span_x + 1, grid):
            left, _ = to_canvas(block_x, z0)
            final.line([(left, MARGIN), (left, MARGIN + height)], fill=(0, 0, 0, 30), width=1)
            arda_map.label(final, int(left) + 3, 8, str(block_x), 15)
        first = int(np.ceil(z0 / float(grid))) * grid
        for block_z in range(first, z0 + span_z + 1, grid):
            _, top = to_canvas(x0, block_z)
            final.line([(MARGIN, top), (MARGIN + width, top)], fill=(0, 0, 0, 30), width=1)
            arda_map.label(final, 4, int(top) + 1, str(block_z), 15)

    arda_map.label(final, MARGIN, MARGIN + height + 16, caption, 17)

    legend = (("country", (150, 150, 150)), ("drawn river", tuple(RIVER.astype(int))),
              ("lake", tuple(LAKE.astype(int))), ("sea, by depth", (40, 80, 140)),
              ("the Withywindle", WITHY), ("a pin", (206, 40, 40)))
    left = MARGIN
    for words, colour in legend:
        if words == "the Withywindle" and not withy:
            continue
        if words == "a pin" and not marks:
            continue
        final.rectangle([left, MARGIN + height + 44, left + 18, MARGIN + height + 58], fill=colour)
        final.text((left + 24, MARGIN + height + 42), words, font=arda_map.font(15), fill=(30, 30, 34))
        left += 30 + int(final.textlength(words, font=arda_map.font(15))) + 24

    canvas.save(out)
    print("%s  %dx%d  step %d  countries %d  pins %d"
          % (out, canvas.width, canvas.height, step, len(counts), len(pins()) if marks else 0))
    for name in sorted(counts, key=counts.get, reverse=True)[:12]:
        print("  %-18s %7d cells  %s" % (name, counts[name], biomes.get(name, "")))


if __name__ == "__main__":
    main(sys.argv)
