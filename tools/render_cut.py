"""Draw a cut as an isometric picture, twice, so a palette change can be looked at before it is in a world.

A cut is a folder of structure templates plus the `.parts` table beside them, which is what a world reads
when it raises the build: `src/main/resources/data/tolkienmobs/structure/<cut>/` in the jar, or the same
folder in a world's own `tolkienmobs/cuts/`. This reads either, from the working tree or from any git
revision of it, and draws the exposed faces of every block - top, east and south, farthest first - once
for each revision, side by side. The two revisions are the before and the after: pick them with --before
and --after; the default pair is the last commit against what is on disk. It also counts what changed
between the two, cell by cell, so the picture has a number beside it.

Colours are the mod's own art, looked up by block name: the blockstate points at a model, the model's
textures point at the sheet, and the sheet is averaged over its opaque pixels. Nothing here is a
hand-picked colour for a block the pack has art for. Vanilla blocks have no art in this pack, so the
handful of them that turn up in cuts keep a tint in VANILLA below, and anything else falls back to the
one grey - `--report` prints every block it could not find a texture for.

    python tools/render_cut.py --cut dolguldur
    python tools/render_cut.py --cut dolguldur --before ad5120af --after worktree
    python tools/render_cut.py --cut carrock --out build/tmp/carrock.png
    python tools/render_cut.py --folder "run/saves/Dol Guldur/tolkienmobs/cuts/dolguldur"
    python tools/render_cut.py --cut dolguldur --isolate stone,brick   # only that material

The picture lands in build/tmp/<cut>-render.png unless --out says otherwise, and build/ is ignored by git.
A cut as big as Bree - 36 million blocks - takes a few minutes and a couple of hundred megabytes; run it
in the background rather than in a terminal that will time out.
"""
import argparse
import collections
import json
import pathlib
import subprocess
import sys
import time

import numpy as np
from PIL import Image, ImageDraw

HERE = pathlib.Path(__file__).resolve().parent
PROJECT = HERE.parent
CUTS = PROJECT / 'src/main/resources/data/tolkienmobs/structure'
# The pack's art is in two places: the blockstates and models datagen writes, and the hand-made models and
# the texture sheets, which live in the resources tree (some of them under textures/block/custom).
BLOCKSTATES = [PROJECT / 'src/generated/resources/assets/tolkienmobs/blockstates',
               PROJECT / 'src/main/resources/assets/tolkienmobs/blockstates']
MODELS = [PROJECT / 'src/generated/resources/assets/tolkienmobs/models/block',
          PROJECT / 'src/main/resources/assets/tolkienmobs/models/block']
TEXTURES = PROJECT / 'src/main/resources/assets/tolkienmobs/textures/block'
SHEETS = {}

sys.path.insert(0, str(HERE))
import grab_build as gb

# The pack ships no vanilla art, so the vanilla blocks that turn up in cuts keep a tint. Everything the mod
# itself adds is drawn from its own texture instead; anything missing falls back to FALLBACK and is listed
# by --report.
VANILLA = {
    'minecraft:stone': (124, 124, 124), 'minecraft:dirt': (134, 96, 67),
    'minecraft:coarse_dirt': (119, 85, 59), 'minecraft:grass_block': (108, 141, 62),
    'minecraft:podzol': (93, 66, 32), 'minecraft:sand': (219, 207, 163),
    'minecraft:red_sand': (190, 102, 33), 'minecraft:gravel': (130, 127, 125),
    'minecraft:mud': (60, 56, 55), 'minecraft:clay': (160, 166, 178),
    'minecraft:cobblestone': (110, 110, 110), 'minecraft:mossy_cobblestone': (100, 108, 92),
    'minecraft:cobblestone_stairs': (110, 110, 110), 'minecraft:cobblestone_slab': (108, 108, 108),
    'minecraft:cobblestone_wall': (110, 110, 110), 'minecraft:mossy_cobblestone_stairs': (100, 108, 92),
    'minecraft:mossy_cobblestone_slab': (100, 108, 92), 'minecraft:mossy_cobblestone_wall': (100, 108, 92),
    'minecraft:stone_bricks': (122, 121, 122), 'minecraft:cracked_stone_bricks': (116, 114, 111),
    'minecraft:mossy_stone_bricks': (110, 118, 98), 'minecraft:chiseled_stone_bricks': (118, 117, 116),
    'minecraft:stone_brick_stairs': (122, 121, 122), 'minecraft:stone_brick_slab': (122, 121, 122),
    'minecraft:stone_brick_wall': (122, 121, 122), 'minecraft:smooth_stone': (160, 160, 160),
    'minecraft:smooth_stone_slab': (160, 160, 160), 'minecraft:stone_stairs': (124, 124, 124),
    'minecraft:stone_slab': (124, 124, 124), 'minecraft:stone_pressure_plate': (124, 124, 124),
    'minecraft:deepslate': (80, 80, 84), 'minecraft:deepslate_bricks': (70, 70, 75),
    'minecraft:deepslate_tiles': (65, 65, 70), 'minecraft:cobbled_deepslate': (78, 78, 82),
    'minecraft:tuff': (105, 107, 100), 'minecraft:calcite': (215, 215, 210),
    'minecraft:dripstone_block': (135, 105, 90), 'minecraft:granite': (150, 105, 90),
    'minecraft:andesite': (130, 130, 130), 'minecraft:diorite': (190, 190, 192),
    'minecraft:sandstone': (216, 203, 155), 'minecraft:red_sandstone': (170, 90, 40),
    'minecraft:terracotta': (150, 90, 65), 'minecraft:bricks': (150, 80, 65),
    'minecraft:water': (60, 90, 200), 'minecraft:lava': (255, 120, 20), 'minecraft:fire': (255, 150, 40),
    'minecraft:obsidian': (20, 15, 30), 'minecraft:bedrock': (40, 40, 40),
    'minecraft:magma_block': (150, 70, 30), 'minecraft:netherrack': (100, 40, 40),
    'minecraft:nether_bricks': (45, 25, 30), 'minecraft:nether_brick_fence': (45, 25, 30),
    'minecraft:oak_log': (120, 95, 55), 'minecraft:oak_wood': (110, 85, 50),
    'minecraft:dark_oak_log': (66, 43, 20), 'minecraft:dark_oak_wood': (60, 40, 20),
    'minecraft:birch_log': (200, 195, 180), 'minecraft:birch_wood': (200, 195, 180),
    'minecraft:spruce_log': (60, 43, 25), 'minecraft:jungle_log': (95, 78, 45),
    'minecraft:acacia_log': (105, 90, 60), 'minecraft:cherry_log': (170, 130, 120),
    'minecraft:oak_planks': (162, 130, 78), 'minecraft:spruce_planks': (115, 85, 50),
    'minecraft:dark_oak_planks': (70, 45, 25), 'minecraft:birch_planks': (196, 180, 123),
    'minecraft:oak_leaves': (66, 112, 42), 'minecraft:birch_leaves': (114, 140, 66),
    'minecraft:jungle_leaves': (48, 108, 30), 'minecraft:spruce_leaves': (46, 84, 40),
    'minecraft:dark_oak_leaves': (56, 92, 36), 'minecraft:acacia_leaves': (90, 122, 40),
    'minecraft:oak_fence': (120, 95, 55), 'minecraft:oak_fence_gate': (120, 95, 55),
    'minecraft:spruce_fence': (115, 85, 50), 'minecraft:dark_oak_fence': (70, 45, 25),
    'minecraft:oak_door': (120, 95, 55), 'minecraft:oak_trapdoor': (120, 95, 55),
    'minecraft:oak_stairs': (162, 130, 78), 'minecraft:oak_slab': (162, 130, 78),
    'minecraft:spruce_stairs': (115, 85, 50), 'minecraft:spruce_slab': (115, 85, 50),
    'minecraft:vine': (58, 100, 40), 'minecraft:cobweb': (230, 235, 240),
    'minecraft:dead_bush': (140, 100, 40), 'minecraft:short_grass': (110, 148, 63),
    'minecraft:grass': (110, 148, 63), 'minecraft:fern': (110, 148, 63),
    'minecraft:tall_grass': (110, 148, 63), 'minecraft:large_fern': (110, 148, 63),
    'minecraft:dandelion': (255, 220, 50), 'minecraft:poppy': (220, 40, 40),
    'minecraft:azure_bluet': (230, 235, 225), 'minecraft:oxeye_daisy': (235, 235, 225),
    'minecraft:cornflower': (90, 110, 210), 'minecraft:allium': (180, 120, 200),
    'minecraft:sugar_cane': (140, 190, 90), 'minecraft:lily_pad': (60, 120, 60),
    'minecraft:brown_mushroom': (150, 120, 100), 'minecraft:red_mushroom': (200, 70, 60),
    'minecraft:iron_bars': (140, 140, 140), 'minecraft:glass_pane': (210, 225, 235),
    'minecraft:glass': (210, 225, 235), 'minecraft:gray_stained_glass_pane': (70, 70, 70),
    'minecraft:black_stained_glass_pane': (25, 25, 25),
    'minecraft:orange_stained_glass_pane': (230, 140, 40),
    'minecraft:brown_stained_glass_pane': (90, 60, 35),
    'minecraft:white_stained_glass_pane': (240, 245, 250),
    'minecraft:red_stained_glass_pane': (170, 40, 40),
    'minecraft:yellow_stained_glass_pane': (240, 200, 60),
    'minecraft:ladder': (140, 110, 65), 'minecraft:torch': (255, 200, 90),
    'minecraft:wall_torch': (255, 200, 90), 'minecraft:lantern': (220, 180, 90),
    'minecraft:chest': (150, 110, 55), 'minecraft:barrel': (130, 100, 60),
    'minecraft:crafting_table': (150, 110, 70), 'minecraft:furnace': (110, 110, 110),
    'minecraft:bookshelf': (160, 130, 85), 'minecraft:hay_block': (200, 170, 60),
    'minecraft:snow_block': (240, 245, 250), 'minecraft:packed_ice': (140, 175, 230),
    'minecraft:ice': (160, 200, 240), 'minecraft:soul_sand': (85, 70, 60),
    'minecraft:soul_torch': (110, 200, 220), 'minecraft:glowstone': (230, 190, 110),
    'minecraft:sea_lantern': (200, 220, 215),     'minecraft:white_wool': (230, 230, 230),
    # and the rest that turn up in the pack's cuts, so no cut is drawn in the fallback grey
    'minecraft:anvil': (60, 60, 62), 'minecraft:birch_slab': (196, 180, 123),
    'minecraft:birch_stairs': (196, 180, 123), 'minecraft:blue_orchid': (90, 170, 220),
    'minecraft:brewing_stand': (140, 110, 80), 'minecraft:brick_stairs': (150, 80, 65),
    'minecraft:brown_carpet': (110, 70, 40), 'minecraft:brown_wool': (110, 70, 40),
    'minecraft:brown_mushroom_block': (150, 120, 100), 'minecraft:cake': (230, 220, 190),
    'minecraft:carved_pumpkin': (220, 140, 40), 'minecraft:cauldron': (60, 60, 62),
    'minecraft:coal_ore': (110, 110, 110), 'minecraft:cut_sandstone': (216, 203, 155),
    'minecraft:diamond_ore': (120, 170, 170), 'minecraft:dirt_path': (150, 120, 80),
    'minecraft:emerald_ore': (100, 170, 120), 'minecraft:end_stone': (220, 220, 160),
    'minecraft:farmland': (110, 80, 55), 'minecraft:flower_pot': (170, 90, 70),
    'minecraft:gold_ore': (150, 140, 90), 'minecraft:gray_carpet': (70, 70, 70),
    'minecraft:gray_wool': (70, 70, 70), 'minecraft:gray_terracotta': (90, 90, 90),
    'minecraft:green_carpet': (80, 110, 45), 'minecraft:green_wool': (80, 110, 45),
    'minecraft:green_terracotta': (75, 90, 60), 'minecraft:hopper': (70, 70, 72),
    'minecraft:iron_ore': (140, 130, 120), 'minecraft:jack_o_lantern': (220, 160, 50),
    'minecraft:jungle_planks': (160, 115, 80), 'minecraft:jungle_slab': (160, 115, 80),
    'minecraft:jungle_stairs': (160, 115, 80), 'minecraft:lapis_ore': (60, 90, 160),
    'minecraft:lever': (110, 100, 80), 'minecraft:light_blue_terracotta': (115, 135, 150),
    'minecraft:light_blue_wool': (60, 130, 200), 'minecraft:light_gray_carpet': (160, 160, 155),
    'minecraft:light_gray_wool': (160, 160, 155), 'minecraft:lime_terracotta': (100, 120, 70),
    'minecraft:lime_wool': (110, 180, 50), 'minecraft:melon': (140, 160, 70),
    'minecraft:mushroom_stem': (200, 195, 180), 'minecraft:note_block': (110, 90, 70),
    'minecraft:oak_wall_sign': (120, 95, 55), 'minecraft:orange_terracotta': (160, 85, 35),
    'minecraft:orange_tulip': (220, 120, 40), 'minecraft:peony': (220, 160, 190),
    'minecraft:petrified_oak_slab': (140, 130, 110), 'minecraft:pink_tulip': (230, 140, 180),
    'minecraft:piston': (140, 120, 95), 'minecraft:potted_cactus': (70, 110, 55),
    'minecraft:rail': (120, 110, 105), 'minecraft:red_bed': (160, 50, 50),
    'minecraft:red_carpet': (170, 45, 45), 'minecraft:red_wool': (170, 45, 45),
    'minecraft:red_terracotta': (140, 60, 45), 'minecraft:red_tulip': (200, 50, 50),
    'minecraft:redstone_ore': (140, 60, 60), 'minecraft:redstone_wire': (200, 50, 50),
    'minecraft:skeleton_skull': (220, 215, 200), 'minecraft:snow': (240, 245, 250),
    'minecraft:spruce_door': (115, 85, 50), 'minecraft:spruce_wood': (60, 43, 25),
    'minecraft:jungle_wood': (95, 78, 45), 'minecraft:acacia_wood': (100, 85, 55),
    'minecraft:stone_button': (124, 124, 124),
    'minecraft:tripwire_hook': (140, 130, 120), 'minecraft:water_cauldron': (70, 80, 90),
    'minecraft:wheat': (200, 180, 90), 'minecraft:white_tulip': (235, 235, 225),
    'minecraft:yellow_terracotta': (180, 130, 50), 'minecraft:yellow_wool': (240, 200, 60),
}
FALLBACK = (90, 90, 90)
EMPTY = {'minecraft:air', 'minecraft:cave_air', 'minecraft:void_air'}


def git_root():
    """The repository the project is in, or None when it is not a working tree."""
    done = subprocess.run(['git', 'rev-parse', '--show-toplevel'], cwd=str(PROJECT),
                          capture_output=True, text=True)
    return pathlib.Path(done.stdout.strip()) if done.returncode == 0 else None


def relative(path):
    """A path inside the repository, as git wants it: from the root, with forward slashes."""
    root = git_root()
    if root is None:
        return None
    try:
        return path.resolve().relative_to(root).as_posix()
    except ValueError:
        return None


def read_one(path, revision):
    """A file at a revision - 'worktree' for what is on disk - or None when it is not there."""
    if revision == 'worktree':
        return path.read_bytes() if path.is_file() else None
    where = relative(path)
    if where is None:
        return None
    done = subprocess.run(['git', 'show', '%s:./%s' % (revision, where)], cwd=str(PROJECT),
                          capture_output=True)
    return done.stdout if done.returncode == 0 else None


def read_many(folder, names, revision):
    """Several pieces at once: one `git cat-file --batch` rather than a git call for each piece."""
    if revision == 'worktree':
        return {name: (folder / name).read_bytes() if (folder / name).is_file() else None
                for name in names}
    wanted = [(name, relative(folder / name)) for name in names]
    wanted = [(name, where) for name, where in wanted if where is not None]
    found = {}
    if not wanted:
        return found
    done = subprocess.run(['git', 'cat-file', '--batch'], cwd=str(PROJECT),
                          input=('\n'.join('%s:%s' % (revision, where) for _, where in wanted) + '\n')
                                .encode(), capture_output=True)
    blob, pos = done.stdout, 0
    for name, _ in wanted:
        end = blob.find(b'\n', pos)
        if end < 0:
            break
        fields = blob[pos:end].split()
        pos = end + 1
        if len(fields) < 3 or fields[1] != b'blob':
            found[name] = None
            continue
        size = int(fields[2])
        found[name] = blob[pos:pos + size]
        pos += size + 1
    return found


def listing(folder, revision):
    """The .nbt files in a cut folder at a revision, so a revision's own pieces are the ones read."""
    if revision == 'worktree':
        return [path.name for path in sorted(folder.glob('*.nbt'))]
    where = relative(folder)
    if where is None:
        return []
    done = subprocess.run(['git', 'ls-tree', '--name-only', revision, '--', where],
                          cwd=str(PROJECT), capture_output=True, text=True)
    if done.returncode != 0:
        raise SystemExit('git cannot read %s at %s: %s' % (folder.name, revision, done.stderr.strip()))
    return [pathlib.Path(line).name for line in done.stdout.splitlines() if line.endswith('.nbt')]


def table(folder, revision):
    """The .parts table: one line per piece, `<file> <x> <y> <z> <across> <tall> <deep>`."""
    lines = []
    for path in sorted(folder.glob('*.parts')):
        data = read_one(path, revision)
        if data:
            lines = data.decode('utf-8').splitlines()
            break
    parts = []
    for line in lines:
        fields = line.split()
        if len(fields) < 7:
            continue  # a comment or a blank line, not a piece
        parts.append((fields[0], int(fields[1]), int(fields[2]), int(fields[3]),
                      int(fields[4]), int(fields[5]), int(fields[6])))
    return parts


class Cut:
    """One revision of a cut: a name per cell, and the box it fills."""

    def __init__(self, folder, revision):
        started = time.time()
        self.revision = revision
        self.folder = folder
        parts = table(folder, revision)
        if parts:
            self.pieces = [(name, (ox, oy, oz)) for name, ox, oy, oz, _, _, _ in parts]
            dims = (max(ox + across for _, ox, _, _, across, _, _ in parts),
                    max(oy + tall for _, _, oy, _, _, tall, _ in parts),
                    max(oz + deep for _, _, _, oz, _, _, deep in parts))
        else:
            self.pieces = [(name, (0, 0, 0)) for name in listing(folder, revision)]
            dims = None
        if not self.pieces:
            raise SystemExit('%s holds no cut at %s - no pieces and no .parts table'
                             % (folder, revision))

        self.names, index = [], {}
        pieces = read_many(folder, [piece for piece, _ in self.pieces], revision)
        roots = {}
        # The box comes from the table when there is one; without it, the first piece's own size is the
        # whole cut, which is what a single-template folder is.
        for piece, _ in self.pieces:
            data = pieces.get(piece)
            if data is None:
                raise SystemExit('%s is in the table but not readable at %s' % (piece, revision))
            roots[piece] = gb.read_nbt(data)
            if dims is None:
                dims = tuple(int(v) for v in roots[piece]['size'])
        self.dims = dims
        self.cells = np.full(dims, -1, dtype=np.int16)

        total = len(self.pieces)
        for done, (piece, (ox, oy, oz)) in enumerate(self.pieces):
            root = roots.pop(piece)
            local = []
            for entry in root['palette']:
                name = entry['Name']
                if name in EMPTY:
                    # A template that kept its air is not a wall of grey blocks.
                    local.append(-1)
                    continue
                if name not in index:
                    index[name] = len(self.names)
                    self.names.append(name)
                local.append(index[name])
            cells = self.cells
            for block in root.get('blocks') or []:
                value = local[block['state']]
                if value < 0:
                    continue
                pos = block['pos']
                cells[pos[0] + ox, pos[1] + oy, pos[2] + oz] = value
            if total > 40 and done % max(1, total // 8) == 0:
                print('   read %d/%d pieces...' % (done, total), flush=True)
        self.counts = collections.Counter()
        for value, count in zip(*np.unique(self.cells, return_counts=True)):
            if value >= 0:
                self.counts[self.names[value]] = int(count)
        self.seconds = time.time() - started

    def kinds(self):
        return len(self.counts)


def sheet(stem):
    """The sheet of that name, wherever in the textures tree it sits - some art is under block/custom."""
    if not SHEETS:
        for path in TEXTURES.rglob('*.png'):
            SHEETS.setdefault(path.stem, path)
    return SHEETS.get(stem)


def texture_of(reference):
    """The average colour of a texture reference like `tolkienmobs:block/dark_stone_bricks`."""
    where = reference.split(':', 1)[-1]
    path = sheet(where.rsplit('/', 1)[-1])
    if path is None:
        return None
    pixels = np.asarray(Image.open(path).convert('RGBA')).reshape(-1, 4)
    opaque = pixels[pixels[:, 3] > 128]
    if not len(opaque):
        return None
    return tuple(int(channel) for channel in opaque[:, :3].mean(axis=0))


def model_textures(model):
    """The texture references a model names, following its parents when it names none itself."""
    seen = 0
    while model and seen < 4:
        name = model.split(':', 1)[-1].split('/', 1)[-1] + '.json'
        path = next((folder / name for folder in MODELS if (folder / name).is_file()), None)
        if path is None:
            return []
        data = json.loads(path.read_text(encoding='utf-8'))
        refs = [ref for ref in (data.get('textures') or {}).values()
                if isinstance(ref, str) and not ref.startswith('#')]
        if refs:
            return refs
        model = data.get('parent')
        seen += 1
    return []


COLOURS = {}
MISSING = set()


def colour(block):
    """The colour a block is drawn in: its own art by name, then the vanilla tint, then the one grey."""
    if block in COLOURS:
        return COLOURS[block]
    found = None
    if block.startswith('tolkienmobs:'):
        short = block.split(':', 1)[1]
        models = []
        state = next((folder / (short + '.json') for folder in BLOCKSTATES
                      if (folder / (short + '.json')).is_file()), None)
        if state is not None:
            data = json.loads(state.read_text(encoding='utf-8'))
            for variant in (data.get('variants') or {}).values():
                if isinstance(variant, dict) and variant.get('model'):
                    models.append(variant['model'])
            for part in data.get('multipart') or []:
                apply = part.get('apply')
                for one in apply if isinstance(apply, list) else [apply]:
                    if isinstance(one, dict) and one.get('model'):
                        models.append(one['model'])
        models.append('tolkienmobs:block/' + short)
        for model in models:
            for ref in model_textures(model):
                found = texture_of(ref)
                if found:
                    break
            if found:
                break
        if found is None and sheet(short) is not None:
            found = texture_of('tolkienmobs:block/' + short)
    if found is None:
        found = VANILLA.get(block)
    if found is None:
        MISSING.add(block)
        found = FALLBACK
    COLOURS[block] = found
    return found


def faces(cut, isolate, scale):
    """The visible faces as arrays: their corners, and which cell each one belongs to."""
    cells = cut.cells
    if isolate:
        wanted = [word.strip().lower() for word in isolate.split(',') if word.strip()]
        keep = np.array([any(word in name.lower() for word in wanted) for name in cut.names], dtype=bool)
        cells = np.where(keep[cut.cells], cut.cells, -1)
    solid = cells >= 0
    up = np.zeros_like(solid)
    up[:-1] = solid[1:]
    top = solid & ~up
    east = solid.copy()
    east[:-1] = solid[:-1] & ~solid[1:]
    south = solid.copy()
    south[:, :, :-1] = solid[:, :, :-1] & ~solid[:, :, 1:]

    wide, tall, deep = cut.dims
    pad = max(6, int(scale * 3))
    chunks = []
    for kind, mask, shade in ((0, top, 1.0), (1, east, 0.78), (2, south, 0.62)):
        coords = np.argwhere(mask)
        if not len(coords):
            continue
        x, y, z = coords[:, 0], coords[:, 1], coords[:, 2]
        if kind == 0:
            corners = np.stack([np.stack([x, y + 1, z], axis=1),
                                np.stack([x + 1, y + 1, z], axis=1),
                                np.stack([x + 1, y + 1, z + 1], axis=1),
                                np.stack([x, y + 1, z + 1], axis=1)], axis=1)
        elif kind == 1:
            corners = np.stack([np.stack([x + 1, y, z], axis=1),
                                np.stack([x + 1, y + 1, z], axis=1),
                                np.stack([x + 1, y + 1, z + 1], axis=1),
                                np.stack([x + 1, y, z + 1], axis=1)], axis=1)
        else:
            corners = np.stack([np.stack([x, y, z + 1], axis=1),
                                np.stack([x + 1, y, z + 1], axis=1),
                                np.stack([x + 1, y + 1, z + 1], axis=1),
                                np.stack([x, y + 1, z + 1], axis=1)], axis=1)
        px, py, pz = corners[:, :, 0], corners[:, :, 1], corners[:, :, 2]
        screen_x = (px - pz + deep) * scale + pad
        screen_y = (px + pz) * scale * 0.5 + (tall - py) * scale + pad
        chunks.append((x + y + z, screen_x.astype(np.float32), screen_y.astype(np.float32),
                       cells[x, y, z], shade))
    return chunks


def draw(chunks, paint, size):
    """Farthest first: the depth of a cell is how far into the picture it is, so it sorts the drawing."""
    if not chunks:
        return Image.new('RGB', size, (198, 210, 222))
    depth = np.concatenate([chunk[0] for chunk in chunks])
    screen_x = np.concatenate([chunk[1] for chunk in chunks])
    screen_y = np.concatenate([chunk[2] for chunk in chunks])
    wanted = np.concatenate([chunk[3] for chunk in chunks])
    shade = np.concatenate([np.full(len(chunk[0]), chunk[4], dtype=np.float32) for chunk in chunks])
    order = np.argsort(depth, kind='stable')

    image = Image.new('RGB', size, (198, 210, 222))
    pen = ImageDraw.Draw(image)
    for i in order:
        rgb, light = paint[wanted[i]], shade[i]
        fill = (min(255, int(rgb[0] * light)), min(255, int(rgb[1] * light)), min(255, int(rgb[2] * light)))
        # A lifted edge, so a family as dark as the dark stone still shows its courses.
        edge = tuple(min(255, int(channel + (255 - channel) * 0.30)) for channel in fill)
        pen.polygon([(screen_x[i, 0], screen_y[i, 0]), (screen_x[i, 1], screen_y[i, 1]),
                     (screen_x[i, 2], screen_y[i, 2]), (screen_x[i, 3], screen_y[i, 3])],
                    fill=fill, outline=edge)
    return image


def report(before, after):
    """What changed between the two revisions, counted per cell rather than guessed from the palettes."""
    shared, index = [], {}
    for name in before.names + after.names:
        if name not in index:
            index[name] = len(shared)
            shared.append(name)
    shared.append('air')
    left = np.where(before.cells >= 0,
                    np.array([index[name] for name in before.names] + [len(shared) - 1],
                             dtype=np.int16)[before.cells], len(shared) - 1)
    right = np.where(after.cells >= 0, np.array([index[name] for name in after.names]
                                                + [len(shared) - 1], dtype=np.int16)[after.cells],
                     len(shared) - 1)
    differing = left != right
    pairs = collections.Counter()
    for x, y, z in np.argwhere(differing):
        pairs[(shared[left[x, y, z]], shared[right[x, y, z]])] += 1
    gone = sorted(set(before.counts) - set(after.counts))
    new = sorted(set(after.counts) - set(before.counts))
    print('changed   %d cells (%.1f%% of the box)' % (int(differing.sum()),
                                                      100.0 * differing.sum() / left.size))
    for (was, now), count in pairs.most_common(14):
        print('   %-44s -> %-44s %7d' % (was, now, count))
    if len(pairs) > 14:
        print('   ... and %d more pairs' % (len(pairs) - 14))
    if gone:
        print('gone      %s' % ', '.join(gone))
    if new:
        print('new       %s' % ', '.join(new))


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('--cut', help='a cut by name, under the jar\'s structure folder')
    parser.add_argument('--folder', help='a cut folder, e.g. a world\'s own tolkienmobs/cuts/<name>')
    parser.add_argument('--before', default='HEAD', help='revision for the left panel (default HEAD)')
    parser.add_argument('--after', default='worktree', help='revision for the right panel (default worktree)')
    parser.add_argument('--out', help='picture to write (default build/tmp/<cut>-render.png)')
    parser.add_argument('--scale', default='auto', help='"auto", or pixels a block')
    parser.add_argument('--isolate', default='',
                        help='draw only blocks whose name contains one of these words (comma separated)')
    parser.add_argument('--report', action='store_true', help='list blocks with no texture of their own')
    args = parser.parse_args(argv[1:])

    if not args.cut and not args.folder:
        parser.error('give --cut or --folder')
    folder = pathlib.Path(args.folder) if args.folder else CUTS / args.cut
    if not folder.is_dir():
        raise SystemExit('no cut folder at %s' % folder)
    name = args.cut or folder.name

    before = Cut(folder, args.before)
    after = Cut(folder, args.after)
    print('%s %s' % (name, folder))
    print('before    %s: %d cells, %d kinds, read in %.1f s'
          % (args.before, int((before.cells >= 0).sum()), before.kinds(), before.seconds))
    print('after     %s: %d cells, %d kinds, read in %.1f s'
          % (args.after, int((after.cells >= 0).sum()), after.kinds(), after.seconds))
    report(before, after)

    wide, tall, deep = after.dims
    scale = min(4.0, max(0.4, 1400.0 / (wide + deep))) if args.scale == 'auto' else float(args.scale)
    chunks_before = faces(before, args.isolate, scale)
    chunks_after = faces(after, args.isolate, scale)
    painted = np.array([colour(block) for block in after.names], dtype=np.int16)
    painted_before = np.array([colour(block) for block in before.names], dtype=np.int16)
    print('drawing   %d faces before, %d after, at %.2f px a block'
          % (sum(len(chunk[0]) for chunk in chunks_before), sum(len(chunk[0]) for chunk in chunks_after), scale))

    pad = max(6, int(scale * 3))
    size = (int((wide + deep) * scale) + 2 * pad, int((wide + deep) * scale * 0.5 + tall * scale) + 2 * pad)
    left = draw(chunks_before, painted_before, size)
    right = draw(chunks_after, painted, size)
    sheet = Image.new('RGB', (size[0] * 2 + 16, size[1] + 26), (198, 210, 222))
    sheet.paste(left, (0, 26))
    sheet.paste(right, (size[0] + 16, 26))
    pen = ImageDraw.Draw(sheet)
    pen.text((8, 8), '%s - before (%s)' % (name, args.before), fill=(20, 20, 20))
    pen.text((size[0] + 24, 8), '%s - after (%s)' % (name, args.after), fill=(20, 20, 20))
    out = pathlib.Path(args.out) if args.out else PROJECT / 'build/tmp' / (name + '-render.png')
    out.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(out)
    print('wrote     %s %s' % (out, sheet.size))

    if args.report:
        if MISSING:
            print('no texture found for %d blocks, drawn in the fallback grey:' % len(MISSING))
            for block in sorted(MISSING):
                print('   %s' % block)
        else:
            print('every block had a texture or a vanilla tint')
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
