"""The town's street pieces, cropped out of ``Templates/rebirthmedievalpack.nbt``.

The pack is a display board: a concrete floor two courses deep, glass walls, and seventy-odd
builds lying on it, everything converted into one structure file. What the town needs from it are
the small things - flower boxes, a lamp post, a market stall, the three bigger slab-canopy stalls
and the crop beds - so each one is cropped to its own box, read from its own course (a build's
lowest block is its own base, one course over the board's air gap at y 3 for the pieces that lie
on the board and two higher for the two that stood on a five-course cyan terracotta plinth, which
is dropped with the board), and written as a template of the town's own.

Two things happen on the way out:

* **the board is dropped**, and the pack's own exhibition blocks with it, so a cropped piece is the
  piece and nothing else;
* **the timber is re-cut in the town's woods.** The pack is built in whatever came to hand -
  crimson, mangrove, jungle, acacia, cherry and birch - and the town is oak, spruce and dark oak.
  Every one of those becomes spruce or dark oak in the same shape (a crimson slab is a dark-oak
  slab, a jungle trapdoor a spruce trapdoor), and the handful of blocks that are neither timber
  nor in the town's palette go with them: the concrete under the white wool, the cut copper on the
  stall's awning, the granite in its counter, the mud brick under the lamp post, the iron hatches
  on the stall's counters, the prismarine slabs of the candle stall's counter, and the coloured
  candles on it, which become the plain candle the lamp post already carries. The table below is the
  whole of it, and the tool prints every block it changed, so nothing arrives in a material the rest
  of Michel Delving does not have.

The **origin is the piece's own base course**, so a template's y 0 is the course its ground stands
on: the plan sets that block into the ground's top course and the piece is flush with the lane.

Run it with no arguments to rewrite every piece; ``--only NAME`` writes one.
"""
import argparse
import pathlib
import sys

HERE = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(HERE / "tools"))

import grab_build as gb  # noqa: E402

PACK = HERE / "Templates/rebirthmedievalpack.nbt"
FOLDER = HERE / "src/main/resources/data/tolkienmobs/structure/micheldelving"
SKIP = ("minecraft:air", "minecraft:cave_air", "minecraft:void_air")
# The exhibition itself, which is not a build: the floor, its edging and the glass walls.
SCENE = ("minecraft:gray_concrete", "minecraft:cyan_terracotta", "minecraft:gray_concrete_powder",
         "minecraft:gray_wool", "minecraft:light_gray_stained_glass")

# A wood the town does not build in, and the one it does that takes its place.
WOOD = {"crimson": "dark_oak", "mangrove": "spruce", "jungle": "spruce", "acacia": "dark_oak",
        "cherry": "dark_oak", "birch": "spruce", "bamboo": "spruce"}
SHAPES = ("slab", "stairs", "trapdoor", "fence", "fence_gate", "planks", "button",
          "pressure_plate", "sign", "door", "wall_sign", "fence_gate")
REMAP = dict(("minecraft:%s_%s" % (wood, shape), "minecraft:%s_%s" % (to, shape))
             for wood, to in WOOD.items() for shape in SHAPES)
REMAP.update({
    # neither timber nor the town's palette: plaster for the wool the town builds in, the stall's
    # copper awning and granite counter in the town's stone and timber, the mud brick under the
    # lamp post in the town's brick, and its iron counter hatches in wood.
    "minecraft:white_concrete": "minecraft:white_wool",
    "minecraft:white_concrete_powder": "minecraft:white_wool",
    "minecraft:exposed_cut_copper_stairs": "minecraft:spruce_stairs",
    "minecraft:exposed_cut_copper": "minecraft:spruce_planks",
    "minecraft:weathered_cut_copper_stairs": "minecraft:spruce_stairs",
    "minecraft:granite_slab": "minecraft:cobblestone_slab",
    "minecraft:granite_stairs": "minecraft:cobblestone_stairs",
    "minecraft:granite": "minecraft:cobblestone",
    "minecraft:mud_bricks": "minecraft:bricks",
    "minecraft:mud_brick_stairs": "minecraft:brick_stairs",
    "minecraft:mud_brick_slab": "minecraft:brick_slab",
    "minecraft:mud_brick_wall": "minecraft:brick_wall",
    "minecraft:iron_trapdoor": "minecraft:spruce_trapdoor",
    "minecraft:jungle_log": "minecraft:spruce_log",
    # the stall's polished stone, which the town does not have either
    "minecraft:polished_diorite": "minecraft:stone_bricks",
    "minecraft:polished_diorite_slab": "minecraft:stone_brick_slab",
    "minecraft:polished_diorite_stairs": "minecraft:stone_brick_stairs",
    "minecraft:polished_granite": "minecraft:stone_bricks",
    "minecraft:polished_granite_slab": "minecraft:stone_brick_slab",
    "minecraft:polished_granite_stairs": "minecraft:stone_brick_stairs",
    # the candle stall's counter, which is prismarine: the town's own stone for a market counter
    "minecraft:dark_prismarine": "minecraft:stone_bricks",
    "minecraft:dark_prismarine_slab": "minecraft:stone_brick_slab",
    "minecraft:dark_prismarine_stairs": "minecraft:stone_brick_stairs",
    "minecraft:prismarine": "minecraft:stone_bricks",
    "minecraft:prismarine_bricks": "minecraft:stone_bricks",
    "minecraft:prismarine_brick_slab": "minecraft:stone_brick_slab",
    "minecraft:prismarine_slab": "minecraft:stone_brick_slab",
    "minecraft:prismarine_stairs": "minecraft:stone_brick_stairs",
    # and its candles: the colours of a display board, not of a Shire market, so they become the
    # plain candle the town's own lamp post carries
    "minecraft:cyan_candle": "minecraft:candle",
    "minecraft:light_blue_candle": "minecraft:candle",
    "minecraft:blue_candle": "minecraft:candle",
    # a nether pot on the flower stall's shelf is a crimson fungus; the Shire's own shelf keeps a
    # red mushroom
    "minecraft:potted_crimson_fungus": "minecraft:potted_red_mushroom",
})

# name, the box in the pack (x0, y0, x1, y1, z0, z1), and what it is
CROPS = [
    ("planter_rose", (123, 3, 131, 4, 3, 6), "a flower box of roses behind spruce trapdoors"),
    ("planter_peony", (123, 3, 131, 5, 8, 11), "a flower box of peonies and pink petals"),
    ("planter_tulip", (134, 3, 139, 4, 14, 19), "a square bed of white tulips"),
    ("planter_daisy", (137, 3, 142, 4, 17, 22), "a square bed of oxeye daisies"),
    ("planter_barrel", (135, 3, 141, 4, 48, 54), "a bed of pink petals with a barrel at its corner"),
    ("lamp_post", (113, 3, 115, 11, 95, 97), "the mud-brick lamp post: four lanterns and four candles"),
    ("stall", (113, 3, 122, 8, 79, 86), "the white-wool market stall: an awning over a counter"),
    # the three bigger stalls, each a stepped slab awning over a counter, on the same board. The
    # awning's high side is the counter and it falls away to the piece's own +x (the brewer's, which
    # is built on the diagonal, to its south-east): so at rot 0 each opens east, and the plan turns
    # them to face the lane or the square they stand on.
    ("stall_flowers", (117, 5, 122, 11, 113, 123),
     "the flower stall: potted tulips, azaleas and mushrooms under a stepped slab awning"),
    ("stall_candles", (117, 5, 122, 11, 134, 140),
     "the candle stall: candles on a stone-brick counter"),
    ("stall_brews", (130, 3, 140, 9, 114, 124),
     "the brewer's stall: two brewing stands and two lanterns under a diagonal awning"),
    ("crop_carrot", (123, 3, 131, 4, 25, 28), "a bed of carrots behind dark-oak trapdoors"),
    ("crop_beetroot", (123, 3, 131, 4, 30, 33), "a bed of beetroot behind dark-oak trapdoors"),
    ("crop_wheat", (134, 3, 142, 4, 25, 33), "a bed of wheat with a composter at its corner"),
]


def read_pack():
    """The pack's blocks once, by cell, with the board and the air left out."""
    root = gb.read_nbt(PACK.read_bytes())
    names = [gb.state_of(e) for e in root["palette"]]
    cells = {}
    for block in root["blocks"]:
        name, props = names[block.get("state", 0)]
        if name in SKIP or name in SCENE:
            continue
        x, y, z = (int(v) for v in block["pos"])
        cells[(x, y, z)] = (name, dict(props))
    return cells


def crop(pack, box, name):
    """One build, moved to its own origin, in the town's own blocks."""
    x0, y0, x1, y1, z0, z1 = box
    cells = {}
    changed = {}
    for (x, y, z), (block, props) in pack.items():
        if not (x0 <= x <= x1 and y0 <= y <= y1 and z0 <= z <= z1):
            continue
        new = REMAP.get(block, block)
        props = dict(props)
        if new != block:
            changed[block] = changed.get(block, 0) + 1
            if new.endswith("_slab") and "type" not in props:
                props["type"] = "bottom"
        if "waterlogged" in props and props["waterlogged"] == "false":
            props.pop("waterlogged")
        cells[(x - x0, y - y0, z - z0)] = (new, tuple(sorted(props.items())))
    size = (x1 - x0 + 1, y1 - y0 + 1, z1 - z0 + 1)
    return name, cells, size, changed


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--only", action="append", default=[], help="a piece to write")
    args = parser.parse_args(argv[1:])
    pack = read_pack()
    print("the pack: %d blocks, %d crops" % (len(pack), len(CROPS)))
    for name, box, what in CROPS:
        if args.only and name not in args.only:
            continue
        name, cells, size, changed = crop(pack, box, name)
        path = FOLDER / (name + ".nbt")
        gb.write_tile(cells, (0, 0, 0), size, path, False)
        print("%-15s %2d x %2d x %2d, %4d blocks  %s"
              % (name, size[0], size[1], size[2], len(cells), what))
        for block, count in sorted(changed.items()):
            print("      %-38s -> %-30s %d" % (block, REMAP[block], count))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
