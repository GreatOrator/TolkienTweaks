# Carn Dum - the castle, the palette it wears, and what the ground still needs

Written 7 December 2026, the same day the owner put the build in. `docs/carn-dum-ground.md` says which ground is
Carn Dum's and why the first three candidates were not; this file says what stands on it, what it is made of now,
and what is still to be built and graded before pages 33-36 can be walked.

## What arrived

The owner found a castle and dropped it in as

    src/main/resources/data/tolkienmobs/structure/carndum/carn_dum_castle.nbt
    tolkienmobs:carndum/carn_dum_castle

**169 by 113 by 145**, 240,873 cells, 357 palette states, `DataVersion` 4790, 761,927 bytes, and **no block
entities** - so its chests and signs carry no contents and a locked chest in it would have no lock. It is one
template and not a `.parts` cut, which is the same shape as Gundabad's own (122 by 26 by 183, 580,476 cells), so
nothing here has to be cut into pieces to be placed.

## What it is

It is not a walled keep on a plain, it is **a town on a crag, and the file carries the crag**. Its lowest 27
courses are ground - stone, dirt, grass, sand, gravel and a little water, from y 0 to 26 - with the lower town on
that at 7 to about 20, the upper houses and halls above, two round towers with conical roofs standing over the
whole of it, and the tallest spire at y 107. The hill is the build, which answers the question the ground doc left
open: **Carn Dum does not need a plinth, a built crag or a scree slope.** What it needs is to be set into the plain
so its own skirt reads as the hill's foot.

**Its way in is the south face.** Of the four faces' boundary columns, exactly one carries an air corridor with
ground under it and headroom over it - x 81, the middle of the 169 - and it is 18 blocks deep before the lower
town opens out. The door in that gap is an acacia door at the same column, which is the builder's own and is now
fangornoak like the rest. Every other door in the box is interior: the lower town's at 6 to 8, the upper levels'
morguliron ones at 15 to 20 and 40 to 41.

    python tools/render_cut.py --folder src/main/resources/data/tolkienmobs/structure/carndum \
        --before worktree --after worktree --out build/tmp/carndum.png

draws it from the file, without a world.

## The palette it wears now

It came in a warm desert-ish cut of vanilla: grey stone, sandstone, sand, spruce and dark oak, and a green grass
apron, with **460 cells of `minecraft:undefined`** where the builder's own fence mod had gone missing. It is
Angmar's now - cold blue-grey rock, a rust-red rough course, dark fangornoak timber, pines, and Morgul iron. The
swap is **palette-only**: one entry for one entry, so no block list was touched and the shape the builder made is
exactly where they put it.

| Was | Is now | Cells | Why |
|---|---|---|---|
| stone, sandstone, cut sandstone, grey terracotta | `mountain_stone` | 86,098 | the crag and the range's own rock; Carn Dum stands at the mountains' foot |
| stone bricks (+ chiseled, mossy) | `mountain_stone_bricks` (its chiseled and mossy forms) | 29,931 | the dressed walls and towers |
| cobblestone and its stairs, slabs and walls | `cobbled_iron_stone` and its forms | 14,398 | the rough work - foundations, bailey, retaining - and the rust vein in the grey |
| dirt, grass, sand | `coarse_dirt` | 74,383 | Angmar's own floor, bare; the sheet draws no lawn, and grass block would have taken the biome's tint and gone dark green anyway |
| spruce, oak, jungle and dark oak - planks, logs, wood, stairs, slabs, fences, gates, doors, trapdoors, ladders, torches, barrels | the fangornoak forms | 17,500 | one dark northern timber, not Dol Guldur's mirkwood; piece for piece, with facing, half, shape, hinge and axis kept |
| dark oak and oak leaves | `hardened_leaves_pine` | 2,585 | Angmar's pines; hardened, so nothing in the town sheds once it stands |
| iron bars, iron doors, iron blocks | `morguliron_bars`, `door_morguliron`, `block_morguliron` | 90 | the Witch-king's iron, not a smith's |
| dandelions, poppies, tulips, bluets, sunflowers, lilac, rose bush | `dead_bush` | 319 | Angmar is blighted; the gardens are weeds now |
| `minecraft:undefined` (the missing fence) | `fence_fangornoak` | 460 | its own states were the fence's - east, west, north, south |
| bricks, acacia door, dark oak and red sandstone slabs | the stone and timber above | 20 | stragglers |

**Left alone on purpose:** glass and panes, the wool awnings and hangings (cloth is cloth), the hay, melon and
pumpkins of the town's plots, the furniture and the mechanisms - pistons, hoppers, dispensers, pressure plates,
redstone blocks and lamps, and 15 TNT, which is a working trap the builder left and not a material - and the coal
and iron ore in the crag, which is what a crag is made of.

**The one thing the palette cannot fix:** 36 purple shulker boxes and 7 pink ones are still storage in the town,
and 548 white wool and the rest of the coloured wool are its market cloth. Nothing breaks; it is just worth a pass
before the castle is raised for good, because a shulker box is a container, not a wall.

**Carn Dum is not Dol Guldur.** Dol Guldur is `dark_stone` - near-black - and it was the whole point of that cut's
palette pass. This one is deliberately the other grey: the mountains' blue, with iron-stone rust in the rough
courses. The two fortresses should not read as one quarry.

## The seat the castle has to be given

`Sites.Seat` is `(floor, cap, doorX, doorZ, doorY, front)`, and a non-negative `doorY` is what makes a build be
seated by its doorway rather than by its footprint's highest column:

    sink = min(cap, max(0, high - (sill - 1 - doorY)))

Read off this template, the seat is

    new Seat(0, 9, 81, 144, 7, Direction.SOUTH)

- **doorX 81, doorZ 144** - the gate's column, on the template's southern edge.
- **doorY 7** - the course the gate's block stands on. The gate's corridor has ground at 7 and headroom at 8, so a
  walker steps in at 8, and the floor is 7.
- **front SOUTH** - the way it opens.
- **cap 9, not the default `SEAT_SINK` 4.** This is the number that matters. On the north-west plain
  (4,264, -8,000) the drawing's ground under the 169 by 145 footprint runs **82 to 96** (mean 88.6, median 89),
  and the gate's own column reads **95**. `sink` therefore wants to be 9 for the gate's floor course to sit on
  the ground outside it: `96 - (95 - 1 - 7) = 9`. Capped at 4 the castle stands five blocks proud and its gate is
  a wall you have to climb; the cap is there per build for exactly this, and 9 is this build's number.

Two things follow from that seat. The template's base lands at y 87, so its lowest nine courses - the skirt's
stone and dirt - are **buried**, which is intended: the hill then rises out of the plain rather than sitting on
it. And **the castle must be its own site**: `carndum`, with its own pin, plan and seat. `Sites.BOSS_CASTLE` is
`key_structures/boss_castle`, 46 by 52 by 46, and belongs to the finale's castle and arena, which are still on
hold. Nothing here should reuse that row.

## What still has to be built

In the order they block each other.

1. **The pin.** Nothing else can be measured until the owner walks one of the three Angmar sites and stands on the
   block the circle's middle should be at: `/tmpin place carndum` (`docs/arda-pinning.md`). The numbers below are
   the north-west plain's, 4,264, -8,000; a different site means re-reading them.
2. **The site and its seat** - a `carndum` entry with the seat above, so `Sites` raises the castle from the pin
   with the gate at the ground. Until this exists the template is a file and nothing more.
3. **The camps on its borders (page 33).** Page 2-8 is a `LOCATION` page at `carndum`, and the notes put the camps
   on the border of the name rather than at it. Five 48-block pads are already inside 240 blocks of the north-west
   plain, all dry and flat (`docs/carn-dum-ground.md`); three of them take the mod's own orc pieces, which need no
   new art:

   | Pad | Block | Ground | Piece | Size |
   |---|---|---|---|---|
   | 2 | 4,328, -7,976 | 89 | `orcs/orc_tent` with `orcs/orc_farm` | 13 x 12 x 14, 16 x 16 x 28 |
   | 1 | 4,168, -7,912 | 96 | `orcs/orc_hut` and `orcs/orc_tower` | 20 x 19 x 19, 12 x 22 x 13 |
   | 4 | 4,392, -8,072 | 81 | `orcs/orc_butcher` and `orcs/orc_lava_pit` | 20 x 19 x 19, 22 x 15 x 22 |

   `orcs/orc_hall` (35 x 34 x 22) is the one piece that wants a pad of its own - pad 3 at 4,040, -8,072 - and pad 5
   at 4,200, -8,120 is the spare. The pieces are `ON_THE_PIN` and `FRONT_CORNER` already: they are pinned by hand
   against a wall or the back of a yard and sit one course below the pin, so they want a walk, not a plan.
4. **The approach.** The gate opens south onto ground that is already flat - 94, 95, 95 and 96 over the 24 blocks
   in front of it - so the first stage is a track from that apron out to the camp line and no cutting at all.
   After that the drawn road's end is at 5,578, -6,769, **1,647 away**: the road to Carn Dum is its own build and
   its own chapter of work, not a corner of this one.
5. **The wight's ground (page 36).** 2-11 is a `HUNT` on `tolkienmobs:entityttmbarrow`, so the page needs a body
   and a place to meet it, not a circle. `key_structures/tombom.nbt` is 27 by 20 by 25 and is already a barrow;
   a mound of the castle's own at one of the pads, or a cut of its own later, are the alternatives. This is the
   one build here that has not been chosen.
6. **Not this chapter, and not this file:** the walled town the reference sheet draws (Himbar), the watch-line of
   towers on the Rammas Deluon, and Barad Gularan. They are the country's, and the chapter's pages do not go to
   them.

## The terrain edits, with numbers

The whole of this is **burying the skirt and filling one shoulder**; there is no cut to make.

- **Nothing to cut.** The plain is dry, the mountain mask reads 0 to 2, and the nearest river is 594 away. No
  cliff, no channel, no water line.
- **Bury the base by 9**, as the seat does (§ above). The skirt's own stone, coarse dirt and gravel become the
  hill's foot; no plinth, no built crag, no scree.
- **The apron in front of the gate needs nothing.** x 4,261, z -7,928 south for 24 blocks reads 94 to 96 - a
  gentle rise, and flat enough that a walker steps out of the gate onto it.
- **The north-west shoulder wants about six courses of fill.** The footprint is 82 at its lowest against the
  base's 87, so the castle's back and west feet stand 5 to 6 proud where the plain falls away; a bank at the
  drape's own 32-block reach closes it, and the alternative - leaving it - reads as a crag's back wall, which is
  also honest. Decide it in a world, not from the drawing.
- **Five pads, no grading of their own** - 4,168, -7,912 (96); 4,328, -7,976 (89); 4,040, -8,072 (79); 4,392,
  -8,072 (81); 4,200, -8,120 (80) - each 48 square and dry with the mask at 0.
- **The ground between the castle and the camps** is the plain at 79 to 96 over about 200 blocks: a track, not a
  road cut.

## How these numbers were taken

The template read back with `tools/grab_build.py` - size, palette, counts, the gate found by walking the four
faces' boundary columns for ground, headroom and a corridor at least four blocks deep - and drawn with
`tools/render_cut.py` before and after the palette pass. The seat arithmetic is `Sites.plane`'s own formula, read
out of the source. Heights are `tools/arda_ground.py`'s drawing heights, the same ones `docs/carn-dum-ground.md`
used, sampled every two blocks over the footprint and every two along the gate's line.

**Checked:** the file reads back at 240,873 cells in 169 by 113 by 145, `DataVersion` 4790, with every one of its
357 palette states resolving to a blockstate the pack has, every stair, slab, door, trapdoor and gate keeping its
shape properties, and 240,873 blocks before and after - the palette swap moved nothing. **Not seen in a world:**
nothing has been placed, no gate has been walked through, and no ground of this has been stood on. The heights
are the drawing's, not a generated world's.
