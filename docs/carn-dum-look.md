# Carn Dum - the castle, the palette it wears, and what the ground still needs

Written 7 December 2026, the same day the owner put the build in. `docs/carn-dum-ground.md` says which ground is
Carn Dum's and why the first three candidates were not; this file says what stands on it, what it is made of now,
and what is still to be built and graded before pages 33-36 can be walked.

## What arrived

The owner found a castle and dropped it in as

    src/main/resources/data/tolkienmobs/structure/carndum/carn_dum_castle.nbt
    tolkienmobs:carndum/carn_dum_castle

**169 by 113 by 145**, 240,870 cells, 330 palette states, `DataVersion` 4790, 754,173 bytes, and **no block
entities** - so its chests and signs carry no contents and a locked chest in it would have no lock. The counts are
after the palette pass, the door repair and the storage pass; each is below. It is one
template and not a `.parts` cut, which is the same shape as Gundabad's own (122 by 26 by 183, 580,476 cells), so
nothing here has to be cut into pieces to be placed.

## What it is

It is not a walled keep on a plain, it is **a town on a crag, and the file carries the crag**. Its lowest 27
courses are ground - stone, dirt, grass, sand, gravel and a little water, from y 0 to 26 - with the lower town on
that at 7 to about 20, the upper houses and halls above, two round towers with conical roofs standing over the
whole of it, and the tallest spire at y 107. The hill is the build, which answers the question the ground doc left
open: **Carn Dum does not need a plinth, a built crag or a scree slope.** What it needs is to be set into the plain
so its own skirt reads as the hill's foot.

**It has no gate, and it wants none.** The file is a hillside town: paths climb its own skirt off the plain, and
nothing on the outside has to be aimed at. The only opening that crossed the box's boundary turned out to be three
door cells alone in the empty margin - crop debris from the template's edge, removed (§ *The doors and the
storage*) - so there is no doorway for a seat to measure its sill against. Every door in the box is interior: the
lower town's at 6 to 8, the upper levels' morguliron ones at 15 to 20 and 40 to 41.

    python tools/render_cut.py --folder src/main/resources/data/tolkienmobs/structure/carndum \
        --before worktree --after worktree --out build/tmp/carndum.png

draws it from the file, without a world.

## The palette it wears now

It came in a warm desert-ish cut of vanilla: grey stone, sandstone, sand, spruce and dark oak, and a green grass
apron, with **481 cells of `minecraft:undefined`** where the builder's own fence mod had gone missing. It is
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
| `minecraft:undefined` (the missing fence) | `fence_fangornoak` | 481 | its own states were the fence's - east, west, north, south |
| purple and pink shulker boxes | `barrel_morguliron` (36) and `barrel_fangornoak` (16) | 52 | the pack's own storage; see *The doors and the storage* |
| bricks, acacia door, dark oak and red sandstone slabs | the stone and timber above | 20 | stragglers |

**Left alone on purpose:** glass and panes, the wool awnings and hangings (cloth is cloth), the hay, melon and
pumpkins of the town's plots, the furniture and the mechanisms - pistons, hoppers, dispensers, pressure plates,
redstone blocks and lamps, and 15 TNT, which is a working trap the builder left and not a material - and the coal
and iron ore in the crag, which is what a crag is made of.

**The shulker boxes are gone with the palette**, because they were the other imported thing in the box: 52 of
them, 36 purple and 16 pink, now the pack's own barrels (§ below). The 548 white wool and the rest of the coloured
wool stay - cloth is cloth, and a market's awnings are not an End artefact.

**Carn Dum is not Dol Guldur.** Dol Guldur is `dark_stone` - near-black - and it was the whole point of that cut's
palette pass. This one is deliberately the other grey: the mountains' blue, with iron-stone rust in the rough
courses. The two fortresses should not read as one quarry.

## The seat the castle has to be given

`Sites.Seat` is `(floor, cap, doorX, doorZ, doorY, front)`, and a non-negative `doorY` is what makes a build be
seated by its doorway rather than by its footprint's highest column:

    sink = min(cap, max(0, high - (sill - 1 - doorY)))

This template has **no doorway to give it**, so it takes the rule every other doorless building takes:
`ON_SURFACE`, the build's own `Seat(0, SEAT_SINK, 0, 0, -1, Direction.NORTH)`, and no `DOORWAYS` row at all.

    sink = min(4, max(0, (96 - 82) / 2)) = 4

- **floor 0, cap `SEAT_SINK` 4** - the other branch of `plane`: half the drop under the footprint, never more than
  four. On the north-west plain (4,264, -8,000) the drawing's ground under the 169 by 145 footprint runs **82 to
  96** (mean 88.6, median 89), so half the drop is 7 and the cap takes it to 4.
- **doorY -1** - no doorway, which is what turns the doorway branch off.
- **The base lands at y 92.** Its lowest four courses - skirt stone and coarse dirt - are **buried**, and the rest
  of the skirt is the hill. That is enough for the town to sit above the highest ground (its floor course lands at
  99 against the plain's 96) while the north-west foot, where the plain falls to 82, stands about ten proud.

**Withdrawn from this file's first draft:** `new Seat(0, 9, 81, 144, 7, Direction.SOUTH)`. It was read off the
boundary column at x 81, which looked like a gate and was three orphan doors in the margin; the cap of 9 was
arithmetic on a door that is not there. A hill town is entered over its skirt, and sinking it 9 would have put the
lower town's floor course at 94 - under the plain at the south end of the footprint.

**The castle must be its own site** too: `carndum`, with its own pin, plan and seat. `Sites.BOSS_CASTLE` is
`key_structures/boss_castle`, 46 by 52 by 46, and belongs to the finale's castle and arena, which are still on
hold. Nothing here should reuse that row.

## What still has to be built

In the order they block each other.

1. **The pin.** Nothing else can be measured until the owner walks one of the three Angmar sites and stands on the
   block the circle's middle should be at: `/tmpin place carndum` (`docs/arda-pinning.md`). The numbers below are
   the north-west plain's, 4,264, -8,000; a different site means re-reading them.
2. **The site** - a `carndum` entry with no `DOORWAYS` row, so `Sites` seats the castle on its own footprint
   (`ON_SURFACE`, half the drop capped at 4) and the drape grades the ring to its skirt. Until this exists the
   template is a file and nothing more.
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
4. **The approach.** The south edge stands on ground that is already flat - 94 to 96 over the 24 blocks south of
   it - so the first stage is a track from the skirt's foot out to the camp line and no cutting at all.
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
- **Bury the base by 4**, which is what `ON_SURFACE` does on this footprint (§ above). The skirt's own stone,
  coarse dirt and gravel become the hill's foot; no plinth, no built crag, no scree.
- **The apron south of the footprint needs nothing.** x 4,261, z -7,928 south for 24 blocks reads 94 to 96 - a
  gentle rise, and flat enough to walk up.
- **The north-west shoulder wants about ten courses of fill.** The footprint is 82 at its lowest against the
  base's 92, so the castle's back and west feet stand about ten proud where the plain falls away; a bank at the
  drape's own 32-block reach closes it, and the alternative - leaving it - reads as a crag's back wall, which is
  also honest. Decide it in a world, not from the drawing.
- **Five pads, no grading of their own** - 4,168, -7,912 (96); 4,328, -7,976 (89); 4,040, -8,072 (79); 4,392,
  -8,072 (81); 4,200, -8,120 (80) - each 48 square and dry with the mask at 0.
- **The ground between the castle and the camps** is the plain at 79 to 96 over about 200 blocks: a track, not a
  road cut.

## The doors and the storage

**The doors came out of the save half broken.** 41 of the box's 41 door pairs had an upper half carrying the same
`east`/`left` default instead of its own door's facing and hinge, so every door in the town would have stood with
its top turned a quarter from its bottom; three more cells were lower halves alone - 81, 7, 144 and 117, 10, 5 and
7 - with nothing within three blocks of them, where the crop that made the box had cut their buildings away.

- **The 41 uppers now carry their lower's facing, hinge, open and powered**, and the lowers that never declared
  `powered` are given it, so both halves of every door say the same thing rather than one of them leaning on the
  default. All 41 pairs now match.
- **The three orphans are gone.** A door with no wall, no ground and no building around it is debris; adding an
  upper half would only have made it debris two blocks tall. Their cells are left out of the template, which is
  what a placer leaves alone, so they are air.

**The 52 shulker boxes are the pack's barrels now.** 36 purple - the ones set into the rock and the floors as
caches - are `barrel_morguliron`; 16 pink, the ones standing in the open, are `barrel_fangornoak`; each keeps the
facing it stood with, because a shulker box's and a barrel's `facing` mean the same thing. A shulker box is an End
artefact, and in Angmar it read the way the desert palette did; storage is something a town actually needs, so the
storage stays and the box goes.

## How these numbers were taken

The template read back with `tools/grab_build.py` - size, palette, counts, the doors paired column by column and
compared property by property - and drawn with `tools/render_cut.py` before and after each pass. The seat
arithmetic is `Sites.plane`'s own formula, read out of the source. Heights are `tools/arda_ground.py`'s drawing
heights, the same ones `docs/carn-dum-ground.md` used, sampled every two blocks over the footprint and every two
along its southern edge.

**Checked:** the file reads back at 240,870 cells in 169 by 113 by 145, `DataVersion` 4790, with every one of its
330 palette states resolving to a blockstate the pack has, every stair, slab, trapdoor and gate keeping its shape
properties, 41 door pairs and none mismatched, no shulker box left, and a render before and after that changed
nothing else. **Not seen in a world:** nothing has been placed, no door has been opened, no barrel has been
filled, and no ground of this has been stood on. The heights are the drawing's, not a generated world's.
