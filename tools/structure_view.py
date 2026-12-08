#!/usr/bin/env python3
"""Draws one structure template: the three-quarter view the cut renderer makes, and a plan from above.

The renderer in `render_cut.py` draws a whole cut - a folder of pieces and their table - and panel by panel, before
and after. A single build wants neither: one picture of it as it stands, and a plan, so the shape can be read before
it is placed. This is that, on the same art: `render_cut`'s own face caster and block colours, so a block is drawn
from the pack's texture and not from a hand-picked tint.

    python tools/structure_view.py src/main/resources/data/tolkienmobs/structure/bucklebury/\
silver_tournament_pavilion.nbt docs/images/silver-tournament-pavilion.png
    python tools/structure_view.py build/tmp/tent/tent.nbt build/tmp/tent.png --scale 6 --no-plan

The plan is the highest block over every column, labelled every ten blocks, which is what shows a roof's pattern or
a wall's footprint. Nothing here reads a world, and nothing here places a block.
"""
import argparse
import pathlib
import shutil
import sys
import tempfile

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import render_cut  # noqa: E402


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("template", help="one structure template (.nbt)")
    parser.add_argument("out", help="the picture to write")
    parser.add_argument("--scale", default="auto", help='pixels a block, or "auto"')
    parser.add_argument("--plan-scale", type=int, default=9, help="pixels a block in the plan (default 9)")
    parser.add_argument("--title", help="the heading (default: the template's own name)")
    parser.add_argument("--no-plan", action="store_true", help="draw the three-quarter view alone")
    args = parser.parse_args(argv[1:])

    template = pathlib.Path(args.template)
    if not template.is_file():
        raise SystemExit("no template at %s" % template)
    # The cut reader takes a folder, so the one template gets a folder of its own for the length of the read.
    hold = pathlib.Path(tempfile.mkdtemp(prefix="structure-view-"))
    try:
        shutil.copy(template, hold / template.name)
        cut = render_cut.Cut(hold, "worktree")
    finally:
        shutil.rmtree(hold, ignore_errors=True)

    wide, tall, deep = cut.dims
    scale = min(10.0, max(0.4, 1100.0 / (wide + deep))) if args.scale == "auto" else float(args.scale)
    chunks = render_cut.faces(cut, "", scale)
    painted = np.array([render_cut.colour(block) for block in cut.names], dtype=np.int16)
    pad = max(6, int(scale * 3))
    size = (int((wide + deep) * scale) + 2 * pad, int((wide + deep) * scale * 0.5 + tall * scale) + 2 * pad)
    iso = render_cut.draw(chunks, painted, size)

    title = args.title or "%s: %d by %d by %d, %d blocks, %d kinds" % (
        template.stem, wide, tall, deep, int((cut.cells >= 0).sum()), cut.kinds())

    if args.no_plan:
        sheet = Image.new("RGB", (iso.size[0], iso.size[1] + 54), (198, 210, 222))
        sheet.paste(iso, (0, 54))
    else:
        step = args.plan_scale
        plan = Image.new("RGB", (wide * step, deep * step), (214, 222, 230))
        pen = ImageDraw.Draw(plan)
        cells = cut.cells
        # The cells are indexed [x, y, z], so a course is a slice across y and the plan is that slice turned.
        highest = np.full((deep, wide), -1, dtype=np.int16)
        for y in range(tall):
            layer = cells[:, y, :].T
            highest = np.where(layer >= 0, layer, highest)
        colours = np.array([tuple(int(v) for v in render_cut.colour(name)) for name in cut.names], dtype=np.uint8)
        for z in range(deep):
            for x in range(wide):
                value = highest[z, x]
                if value < 0:
                    continue
                pen.rectangle([x * step, z * step, x * step + step - 1, z * step + step - 1],
                              fill=tuple(int(v) for v in colours[value]))
        for x in range(0, wide, 10):
            pen.text((x * step + 2, 2), str(x), fill=(30, 30, 36))
        for z in range(0, deep, 10):
            pen.text((2, z * step + 2), str(z), fill=(30, 30, 36))
        margin = 14
        sheet = Image.new("RGB", (iso.size[0] + plan.size[0] + margin * 3,
                                  max(iso.size[1], plan.size[1]) + 54 + margin), (198, 210, 222))
        sheet.paste(iso, (margin, 54))
        sheet.paste(plan, (margin * 2 + iso.size[0], 54 + (iso.size[1] - plan.size[1]) // 2))

    header = ImageDraw.Draw(sheet)
    header.text((14, 10), title, fill=(16, 16, 20))
    header.text((14, 30), "left: the build in three-quarter view. right: the highest block over every column, "
                          "x across and z down", fill=(40, 44, 52))
    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out)
    print("wrote %s %s" % (out, sheet.size))
    print("box %d x %d x %d, %d blocks, %d kinds, drawn at %.2f px a block"
          % (wide, tall, deep, int((cut.cells >= 0).sum()), cut.kinds(), scale))
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
