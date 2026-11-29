#!/usr/bin/env python3
"""Converts a legacy .schematic into a structure template the mod can place.

A `.schematic` is the old MCEdit/WorldEdit file: a gzipped NBT compound with `Width`, `Height`,
`Length`, one byte of numeric block id per cell in `Blocks` (high bits in `AddBlocks` when the ids
run past 255) and a `Data` nibble per cell. There is no palette, so this file is the table that says
what each id means: 1.12's numbers, written out as the block states 1.21 speaks.

    python tools/schematic_structure.py build.schematic out.nbt
    python tools/schematic_structure.py build.schematic out.nbt --report
    python tools/schematic_structure.py build.schematic out.nbt --trim 2

`--trim N` drops N courses off the bottom of the box, which is how a build captured with its own
ground pad comes out sitting on the ground rather than on a plate of its own turf.

Air is not written: the pack's own templates keep only the blocks a build is made of, and a template
placed on graded ground should not carry the capture's empty cells over the town's paving. Block
entities are not carried either - these files name their tile entities by 1.12's ids, and a sign
rewritten from one of them would be a sign that does not read in this build.

The writer is `grab_build.write_tile`, the same one the pack's other structures are cut with, so the
file is in the format and at the DataVersion this build reads.
"""
import argparse
import gzip
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import grab_build as gb

WOODS = ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak"]
COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
           "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]
SHAPES = ["straight", "inner_left", "inner_right", "outer_left", "outer_right"]
DIRS = ["east", "west", "south", "north"]
SLAB_MATERIAL = ["smooth_stone", "sandstone", "oak", "cobblestone", "brick", "stone_brick",
                 "nether_brick", "quartz"]
PLANTS = ["sunflower", "lilac", "tall_grass", "large_fern", "rose_bush", "peony"]
FLOWERS = ["poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip",
           "white_tulip", "pink_tulip", "oxeye_daisy"]
FACING = {2: "north", 3: "south", 4: "west", 5: "east"}

FENCES = {85: "oak", 188: "spruce", 189: "birch", 190: "jungle", 191: "dark_oak", 113: "nether_brick"}
GATES = {107: "oak", 183: "spruce", 184: "birch", 185: "jungle", 186: "dark_oak", 187: "acacia"}

SIMPLE = {
    1: "stone", 2: "grass_block", 3: "dirt", 4: "cobblestone", 7: "bedrock", 12: "sand",
    24: "sandstone",
    13: "gravel", 14: "gold_ore", 15: "iron_ore", 16: "coal_ore", 20: "glass", 21: "lapis_ore",
    22: "lapis_block", 25: "note_block", 29: "sticky_piston", 30: "cobweb", 32: "dead_bush",
    33: "piston", 34: "piston_head", 36: "piston_head", 39: "brown_mushroom", 40: "red_mushroom",
    41: "gold_block", 42: "iron_block", 45: "bricks", 46: "tnt", 47: "bookshelf", 48: "mossy_cobblestone",
    49: "obsidian", 52: "spawner", 56: "diamond_ore", 57: "diamond_block", 58: "crafting_table",
    66: "rail", 69: "lever", 70: "stone_pressure_plate", 72: "oak_pressure_plate", 73: "redstone_ore",
    79: "ice", 80: "snow_block", 81: "cactus", 82: "clay", 84: "jukebox", 87: "netherrack",
    88: "soul_sand", 89: "glowstone", 90: "nether_portal", 91: "jack_o_lantern", 92: "cake",
    98: "stone_bricks", 99: "brown_mushroom_block", 100: "red_mushroom_block", 101: "iron_bars",
    102: "glass_pane", 103: "melon", 106: "vine", 110: "mycelium", 111: "lily_pad",
    112: "nether_bricks", 113: "nether_brick_fence", 116: "enchanting_table", 117: "brewing_stand",
    118: "cauldron", 120: "end_portal_frame", 121: "end_stone", 122: "dragon_egg",
    123: "redstone_lamp", 124: "redstone_lamp", 131: "tripwire_hook", 132: "tripwire",
    133: "emerald_block", 137: "command_block", 138: "beacon", 140: "flower_pot", 144: "skeleton_skull",
    145: "anvil", 147: "light_weighted_pressure_plate", 148: "heavy_weighted_pressure_plate",
    149: "comparator", 150: "comparator", 151: "daylight_detector", 152: "redstone_block",
    153: "nether_quartz_ore", 155: "quartz_block", 157: "activator_rail", 165: "slime_block",
    166: "barrier", 169: "sea_lantern", 172: "terracotta", 173: "coal_block", 174: "packed_ice",
    179: "red_sandstone",
}

CROPS = {59: "wheat", 104: "pumpkin_stem", 105: "melon_stem", 115: "nether_wart", 141: "carrots",
         142: "potatoes"}


def state(block_id, meta):
    """The modern block state for one 1.12 cell, or None for air and nothing we can name."""
    if block_id == 0:
        return None
    if block_id in (8, 9):
        return ("minecraft:water", (("level", str(meta & 15)),))
    if block_id in (10, 11):
        return ("minecraft:lava", (("level", str(meta & 15)),))
    if block_id == 5:
        return ("minecraft:%s_planks" % WOODS[meta & 7 if (meta & 7) < len(WOODS) else 0], ())
    if block_id == 6:
        return ("minecraft:%s_sapling" % WOODS[min(meta & 7, 5)], ())
    if block_id == 17:
        axis = ["y", "x", "z", "none"][(meta >> 2) & 3]
        return ("minecraft:%s_log" % WOODS[meta & 3], (("axis", axis),))
    if block_id == 162:
        return ("minecraft:%s_log" % WOODS[4 + (meta & 1)], (("axis", ["y", "x", "z", "none"][(meta >> 2) & 3]),))
    if block_id == 18:
        return ("minecraft:%s_leaves" % WOODS[meta & 3],
                (("persistent", "true"), ("distance", "1")))
    if block_id == 161:
        return ("minecraft:%s_leaves" % WOODS[4 + (meta & 1)],
                (("persistent", "true"), ("distance", "1")))
    if block_id == 31:
        return ("minecraft:%s" % {0: "dead_bush", 1: "short_grass", 2: "fern"}.get(meta & 3, "short_grass"), ())
    if block_id == 35:
        return ("minecraft:%s_wool" % COLOURS[meta & 15], ())
    if block_id == 95:
        return ("minecraft:%s_stained_glass" % COLOURS[meta & 15], ())
    if block_id == 160:
        return ("minecraft:%s_stained_glass_pane" % COLOURS[meta & 15], ())
    if block_id == 159:
        return ("minecraft:%s_terracotta" % COLOURS[meta & 15], ())
    if block_id == 171:
        return ("minecraft:%s_carpet" % COLOURS[meta & 15], ())
    if block_id in (43, 181):
        return ("minecraft:%s_slab" % SLAB_MATERIAL[meta & 7 if block_id == 43 else 0],
                (("type", "double"),))
    if block_id == 44:
        return ("minecraft:%s_slab" % SLAB_MATERIAL[meta & 7],
                (("type", "top" if meta & 8 else "bottom"),))
    if block_id in (125, 126):
        return ("minecraft:%s_slab" % WOODS[meta & 7 if (meta & 7) < len(WOODS) else 0],
                (("type", "double" if block_id == 125 else ("top" if meta & 8 else "bottom")),))
    if block_id in (53, 67, 108, 109, 128, 134, 135, 136, 156, 163, 164):
        base = {53: "oak", 67: "cobblestone", 108: "brick", 109: "stone_brick", 128: "sandstone",
                134: "spruce", 135: "birch", 136: "jungle", 156: "quartz", 163: "acacia",
                164: "dark_oak"}[block_id]
        shape = SHAPES[(meta >> 3) & 7] if ((meta >> 3) & 7) < len(SHAPES) else "straight"
        return ("minecraft:%s_stairs" % base,
                (("facing", DIRS[meta & 3]), ("half", "top" if meta & 4 else "bottom"),
                 ("shape", shape)))
    if block_id == 26:
        return ("minecraft:red_bed", (("facing", ["south", "west", "north", "east"][meta & 3]),
                                      ("part", "head" if meta & 8 else "foot"),
                                      ("occupied", "true" if meta & 4 else "false")))
    if block_id == 24:
        return ("minecraft:%s" % {1: "chiseled_sandstone", 2: "cut_sandstone"}.get(meta & 3, "sandstone"), ())
    if block_id == 37:
        return ("minecraft:dandelion", ())
    if block_id == 38:
        return ("minecraft:%s" % FLOWERS[min(meta & 15, 8)], ())
    if block_id == 175:
        return ("minecraft:%s" % PLANTS[min(meta & 7, 5)],
                (("half", "upper" if meta & 8 else "lower"),))
    if block_id == 78:
        return ("minecraft:snow", (("layers", str((meta & 7) + 1)),))
    if block_id in (50, 75, 76):
        if 1 <= meta <= 4:
            return ("minecraft:wall_torch", (("facing", ["", "east", "west", "south", "north"][meta]),))
        return ("minecraft:torch", ())
    if block_id in (54, 146):
        return ("minecraft:%schest" % ("trapped_" if block_id == 146 else ""),
                (("facing", FACING.get(meta & 7, "north")), ("type", "single")))
    if block_id in (61, 62):
        return ("minecraft:furnace", (("facing", FACING.get(meta & 7, "north")),
                                      ("lit", "true" if block_id == 62 else "false")))
    if block_id == 63:
        return ("minecraft:oak_sign", (("rotation", str(meta & 15)), ("waterlogged", "false")))
    if block_id == 68:
        return ("minecraft:oak_wall_sign", (("facing", FACING.get(meta & 7, "north")),
                                            ("waterlogged", "false")))
    if block_id == 64:
        return ("minecraft:oak_door", (("facing", ["east", "south", "west", "north"][meta & 3]),
                                       ("half", "upper" if meta & 8 else "lower"),
                                       ("open", "true" if meta & 4 else "false"),
                                       ("hinge", "left"), ("powered", "false")))
    if block_id == 71:
        return ("minecraft:iron_door", (("facing", ["east", "south", "west", "north"][meta & 3]),
                                        ("half", "upper" if meta & 8 else "lower"),
                                        ("open", "true" if meta & 4 else "false"),
                                        ("hinge", "left"), ("powered", "false")))
    if block_id == 96:
        return ("minecraft:oak_trapdoor", (("facing", ["north", "east", "south", "west"][meta & 3]),
                                           ("half", "top" if meta & 8 else "bottom"),
                                           ("open", "true" if meta & 4 else "false"),
                                           ("powered", "false")))
    if block_id == 167:
        return ("minecraft:iron_trapdoor", (("facing", ["north", "east", "south", "west"][meta & 3]),
                                            ("half", "top" if meta & 8 else "bottom"),
                                            ("open", "true" if meta & 4 else "false"),
                                            ("powered", "false")))
    if block_id == 65:
        return ("minecraft:ladder", (("facing", FACING.get(meta & 7, "north")), ("waterlogged", "false")))
    if block_id in FENCES:
        return ("minecraft:%s_fence" % FENCES[block_id], ())
    if block_id in GATES:
        return ("minecraft:%s_fence_gate" % GATES[block_id],
                (("facing", FACING.get(meta & 3, "north")), ("open", "true" if meta & 4 else "false"),
                 ("in_wall", "false"), ("powered", "false")))
    if block_id == 154:
        return ("minecraft:hopper", (("facing", {0: "down", 2: "north", 3: "south", 4: "west",
                                                 5: "east"}.get(meta & 7, "down")),))
    # A button is how a 2012 hand caps a shingle dome's corners: the same six faces a stone button
    # takes, and never left pressed, since a pressed one in a roof is a signal nobody sent.
    if block_id == 143:
        return ("minecraft:oak_button", (("facing", {0: "down", 1: "east", 2: "west",
                                                     3: "south", 4: "north", 5: "up"}.get(meta & 7, "north")),
                                         ("powered", "false")))
    if block_id == 139:
        return ("minecraft:%s_wall" % ("mossy_cobblestone" if meta & 1 else "cobblestone"), ())
    if block_id == 23:
        return ("minecraft:dispenser", (("facing", {0: "down", 1: "up", 2: "north", 3: "south",
                                                      4: "west", 5: "east"}.get(meta & 7, "north")),))
    if block_id == 77:
        return ("minecraft:stone_button", (("facing", {0: "down", 1: "east", 2: "west", 3: "south",
                                                       4: "north", 5: "up"}.get(meta & 7, "north")),
                                           ("powered", "false")))
    if block_id == 114:
        shape = SHAPES[(meta >> 3) & 7] if ((meta >> 3) & 7) < len(SHAPES) else "straight"
        return ("minecraft:nether_brick_stairs",
                (("facing", DIRS[meta & 3]), ("half", "top" if meta & 4 else "bottom"),
                 ("shape", shape)))
    if block_id == 83:
        return ("minecraft:sugar_cane", (("age", str(meta & 15)),))
    if block_id == 86:
        return ("minecraft:carved_pumpkin", (("facing", ["south", "west", "north", "east"][meta & 3]),))
    if block_id == 170:
        return ("minecraft:hay_block", (("axis", ["y", "x", "z"][meta & 3 if (meta & 3) < 3 else 0]),))
    if block_id in CROPS:
        return ("minecraft:%s" % CROPS[block_id], (("age", str(min(meta & 7, 7))),))
    if block_id == 60:
        return ("minecraft:farmland", (("moisture", str(min(meta & 7, 7))),))
    if block_id == 19:
        return ("minecraft:sponge", ())
    if block_id in (168,):
        return ("minecraft:prismarine", ())
    if block_id == 97:
        return ("minecraft:infested_stone", ())
    if block_id == 51:
        return ("minecraft:fire", (("age", str(meta & 15)),))
    if block_id in SIMPLE:
        return ("minecraft:%s" % SIMPLE[block_id], ())
    return None


# A 2012 build says its whitewash with snow, its thatch with sponge and its clean white stone with
# end stone, and pins a gold block over the roof to measure the box by. None of that is Shire
# material: these are the blocks this pack builds its own houses out of.
SHIRE = {
    "minecraft:snow_block": "minecraft:birch_planks",
    "minecraft:sponge": "minecraft:hay_block",
    "minecraft:mycelium": "minecraft:grass_block",
    "minecraft:end_stone": "minecraft:smooth_stone",
    "minecraft:bedrock": "minecraft:stone",
    "minecraft:dead_bush": "minecraft:short_grass",
    "minecraft:soul_sand": "minecraft:coarse_dirt",
    # These hands had a plank of every wood and laid them in one wall; a Shire wall is one timber.
    # Snow block's own repaint to birch planks is a single lookup, so a build's whitewash keeps it.
    "minecraft:acacia_planks": "minecraft:oak_planks",
    "minecraft:dark_oak_planks": "minecraft:oak_planks",
    "minecraft:jungle_planks": "minecraft:oak_planks",
    "minecraft:birch_planks": "minecraft:oak_planks",
    "minecraft:spruce_planks": "minecraft:oak_planks",
    "minecraft:acacia_log": "minecraft:oak_log",
    "minecraft:dark_oak_log": "minecraft:oak_log",
    "minecraft:jungle_log": "minecraft:oak_log",
    "minecraft:birch_log": "minecraft:oak_log",
    "minecraft:spruce_log": "minecraft:oak_log",
    "minecraft:acacia_slab": "minecraft:oak_slab",
    "minecraft:dark_oak_slab": "minecraft:oak_slab",
    "minecraft:jungle_slab": "minecraft:oak_slab",
    "minecraft:birch_slab": "minecraft:oak_slab",
    "minecraft:spruce_slab": "minecraft:oak_slab",
    "minecraft:acacia_stairs": "minecraft:oak_stairs",
    "minecraft:dark_oak_stairs": "minecraft:oak_stairs",
    "minecraft:jungle_stairs": "minecraft:oak_stairs",
    "minecraft:birch_stairs": "minecraft:oak_stairs",
    "minecraft:spruce_stairs": "minecraft:oak_stairs",
    "minecraft:acacia_fence": "minecraft:oak_fence",
    "minecraft:dark_oak_fence": "minecraft:oak_fence",
    "minecraft:jungle_fence": "minecraft:oak_fence",
    "minecraft:birch_fence": "minecraft:oak_fence",
    "minecraft:spruce_fence": "minecraft:oak_fence",
    "minecraft:acacia_fence_gate": "minecraft:oak_fence_gate",
    "minecraft:dark_oak_fence_gate": "minecraft:oak_fence_gate",
    "minecraft:jungle_fence_gate": "minecraft:oak_fence_gate",
    "minecraft:birch_fence_gate": "minecraft:oak_fence_gate",
    "minecraft:spruce_fence_gate": "minecraft:oak_fence_gate",
    # A button was how these hands capped a shingle dome's corners, and a button cannot hang in a
    # roof: the corner of a dome wants the roof's own timber in it, which is what this puts there.
    "minecraft:oak_button": "minecraft:oak_planks",
    "minecraft:sandstone_slab": "minecraft:smooth_stone_slab",
    # A Shire square is lit with iron and glass, not with a block of the Nether.
    "minecraft:glowstone": "minecraft:sea_lantern",
    "minecraft:netherrack": "minecraft:granite",
    "minecraft:infested_stone": "minecraft:stone",
    # A jeweller's case, not a way out of the world.
    "minecraft:end_portal_frame": "minecraft:emerald_block",
    "minecraft:quartz_slab": "minecraft:smooth_stone_slab",
    "minecraft:nether_brick_slab": "minecraft:smooth_stone_slab",
    "minecraft:nether_brick_fence": "minecraft:cobblestone_wall",
    "minecraft:nether_brick_stairs": "minecraft:stone_brick_stairs",
    "minecraft:nether_bricks": "minecraft:stone_bricks",
}

# A house is not a ruin, and a room is not a marker: the cobwebs these hands hang in their corners
# say "old", the magenta wool says "fill me in later", the spawner was a stand-in for a cage, and a
# layer of snow indoors is their whitewash. None of it belongs in a dwelling.
DROP = {"minecraft:cobweb", "minecraft:spawner", "minecraft:magenta_wool", "minecraft:snow"}

# A hearth keeps its fire, but as a block that will not spread: a structure template's fire is lit
# on nothing and would go out, or run.
FIRE = ("minecraft:campfire", (("facing", "north"), ("lit", "true"), ("signal_fire", "false"),
                               ("waterlogged", "false")))

# The owner's block for chimney smoke: a smoker reads as stone in a masonry chimney where a campfire
# reads as a campfire, and it smokes lit. Its `lit` is all a template can carry - the fuel that keeps
# it lit is a block entity, and a structure file has none - so a smoker placed from a template burns
# out on its first tick and stops smoking; the campfire above is the block that never runs out.
SMOKE = ("minecraft:smoker", (("facing", "north"), ("lit", "true")))
REPLACE = {"minecraft:fire": FIRE,
           # A hall is not a machine: these stand as timber, in the same cells, rather than as pistons
           # waiting for a redstone signal in the middle of a market town.
           "minecraft:piston": ("minecraft:oak_planks", ()),
           "minecraft:piston_head": ("minecraft:oak_planks", ())}


def lost_stairs(blocks):
    """Say so when a piece came in with every stair turned the same way.

    A stair's orientation is in the .schematic's Data nibble, and some of these files carry 0 there
    for almost every stair - the Town Hall's 699 of 796, the Grainmill's 176 of 199. The converter is
    right to write what it is given, and `state()` maps meta 0 to `facing=east`, so nothing here is
    broken; what comes out, though, is a roof that steps east whichever way its slopes run, and a
    roof like that reads as a staircase on three sides out of four. The turn cannot be recovered
    here - it is the piece's shape that says it, and only an eye can overrule a shape that says
    nothing - so the least this can do is refuse to let it pass quietly.
    """
    stairs = [(name, dict(props).get("facing")) for name, props in blocks.values()
              if name.endswith("_stairs")]
    if len(stairs) < 20:
        return None
    counts = {}
    for _, facing in stairs:
        counts[facing] = counts.get(facing, 0) + 1
    facing, most = max(counts.items(), key=lambda kv: kv[1])
    if most < 0.85 * len(stairs):
        return None
    return ("%d of %d stairs came in facing %s (%d different facings in the piece): the source "
            "lost the stair halves, so this roof will step one way on every slope. Rebuilding the "
            "roof is the only certain repair; the shape can only say which way a stair is set, "
            "not which way its plane was drawn."
            % (most, len(stairs), facing, len(counts)))


def read_schematic(path):
    raw = path.read_bytes()
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    tile = gb.read_nbt(raw)
    width, height, length = int(tile["Width"]), int(tile["Height"]), int(tile["Length"])
    blocks, data, add = tile["Blocks"], tile.get("Data", b""), tile.get("AddBlocks", b"")

    def nibble(array, index):
        byte = array[index >> 1]
        byte = byte[0] if isinstance(byte, (bytes, bytearray)) else byte
        return (byte >> 4) & 0xF if index & 1 else byte & 0xF

    cells = {}
    unknown = {}
    for i in range(width * height * length):
        b = blocks[i]
        b = b[0] if isinstance(b, (bytes, bytearray)) else b
        block_id = b & 0xFF
        if add:
            block_id |= nibble(add, i) << 8
        if block_id == 0:
            continue
        meta = nibble(data, i) if data else 0
        y = i // (length * width)
        rest = i % (length * width)
        z = rest // width
        x = rest % width
        cells[(x, y, z)] = (block_id, meta)
        if state(block_id, meta) is None:
            unknown[block_id] = unknown.get(block_id, 0) + 1
    return width, height, length, cells, unknown


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("source", help="the .schematic")
    parser.add_argument("out", help="where to write the structure .nbt")
    parser.add_argument("--trim", type=int, default=0, help="courses to drop off the bottom")
    parser.add_argument("--report", action="store_true", help="print the box and every course")
    parser.add_argument("--shire", action="store_true",
                        help="repaint the 2012 stand-ins in this pack's own materials")
    parser.add_argument("--drop-islands", action="store_true",
                        help="drop blocks with no neighbour: the box's own measuring marks")
    parser.add_argument("--crop", action="store_true",
                        help="cut the box down to the build itself, so its corner is the template's")
    parser.add_argument("--smoke", action="store_true",
                        help="a plume of cobweb over a chimney pot becomes a lit campfire in the pot")
    args = parser.parse_args(argv[1:])

    width, height, length, cells, unknown = read_schematic(pathlib.Path(args.source))
    if args.report:
        print("box %d x %d x %d, %d cells set" % (width, height, length, len(cells)))
        by_course = {}
        for (x, y, z), (block_id, meta) in cells.items():
            by_course.setdefault(y, []).append(node_name(block_id, meta))
        for y in sorted(by_course):
            counts = {}
            for name in by_course[y]:
                counts[name] = counts.get(name, 0) + 1
            top = sorted(counts.items(), key=lambda kv: -kv[1])[:5]
            print("  y %2d  %4d blocks  %s" % (y, len(by_course[y]),
                                              ", ".join("%s x%d" % kv for kv in top)))
    if unknown:
        print("unmapped ids (left as air): %s" % sorted(unknown.items()))

    low = args.trim
    size = (width, height - low, length)
    blocks = {}
    for (x, y, z), (block_id, meta) in cells.items():
        if y < low:
            continue
        named = state(block_id, meta)
        if named is None:
            continue
        if args.shire and named[0] in SHIRE:
            named = (SHIRE[named[0]], named[1])
        if args.shire and named[0] in REPLACE:
            named = REPLACE[named[0]]
        if args.shire and named[0] in DROP:
            continue
        blocks[(x, y - low, z)] = named
    if args.smoke:
        # These builds draw their chimney smoke as cobwebs drifting up off the roof. A cobweb does
        # not smoke; a campfire does, and lit it is the answer the author was drawing towards.
        lit = 0
        for (x, y, z), (block_id, _) in cells.items():
            if block_id != 30:
                continue
            mouth = None
            for below in range(y - low - 1, -1, -1):
                if (x, below, z) in blocks:
                    mouth = (x, below, z)
                    break
            if mouth and blocks[mouth][0] == "minecraft:flower_pot":
                blocks[mouth] = SMOKE
                lit += 1
        # A chimney head is capped with a run of pots, and the plume rises off one or two of them;
        # the fire belongs in the whole mouth, not in a fire-pot-fire row.
        lit_cells = [pos for pos, named in blocks.items() if named is SMOKE]
        for pos in lit_cells:
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                beside = (pos[0] + dx, pos[1], pos[2] + dz)
                if blocks.get(beside, ("",))[0] == "minecraft:flower_pot":
                    blocks[beside] = SMOKE
                    lit += 1
        print("set %d smoker(s) in the chimney pots" % lit)
    if args.drop_islands:
        loose = [pos for pos in blocks
                 if not any((pos[0] + dx, pos[1] + dy, pos[2] + dz) in blocks
                            for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0),
                                               (0, 0, 1), (0, 0, -1)))]
        for pos in loose:
            del blocks[pos]
        print("dropped %d loose block(s)" % len(loose))
    if args.crop:
        xs = [pos[0] for pos in blocks]
        ys = [pos[1] for pos in blocks]
        zs = [pos[2] for pos in blocks]
        low_x, low_y, low_z = min(xs), min(ys), min(zs)
        size = (max(xs) - low_x + 1, max(ys) - low_y + 1, max(zs) - low_z + 1)
        blocks = {(x - low_x, y - low_y, z - low_z): name for (x, y, z), name in blocks.items()}
        print("cropped to %dx%dx%d, the build's own box" % size)

    out = pathlib.Path(args.out)
    out.parent.mkdir(parents=True, exist_ok=True)
    gb.write_tile(blocks, (0, 0, 0), size, out, False)

    root = gb.read_nbt(out.read_bytes())
    print("%s: size %s, %d blocks, palette %d, DataVersion %s"
          % (out.name, tuple(root["size"]), len(root["blocks"]), len(root["palette"]),
             root["DataVersion"]))
    warning = lost_stairs(blocks)
    if warning:
        print("\n  ! " + warning)


def node_name(block_id, meta):
    named = state(block_id, meta)
    return named[0].replace("minecraft:", "") if named else "id%d" % block_id


if __name__ == "__main__":
    main(sys.argv)
