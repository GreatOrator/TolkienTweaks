# Dol Guldur, cut and shipped

The fortress in the southern Mirkwood, boxed by four ammolite markers the owner placed in the `Dol Guldur`
save's overworld and cut into a build the world can ask for by name. Every number here was read out of that
save with `tools/ammolite_markers.py` and `tools/grab_build.py`, and out of the pieces themselves once they
were cut - nothing is a guess about what stands in the box.

## The markers

Four single blocks of `tolkienmobs:block_ammolite`, all at **y 50**, at the four corners of the build:

| | |
| --- | --- |
| north-west | 912, 50, 880 |
| north-east | 1135, 50, 880 |
| south-west | 912, 50, 1103 |
| south-east | 1135, 50, 1103 |

Nothing else of the mod's ammolite was scored in the scan, and the markers themselves are not in the cut: the
pieces hold none of them.

## The box

**x 912 to 1135, z 880 to 1103, y 50 to 159** - 224 by 110 by 224, which is 5,521,600 cells. Everything
inside the four markers and above their course is kept, and nothing below y 50 is: the box under the markers
is the world's own stone and bedrock, and the owner asked for the markers up.

The build's own material spans **x 913 to 1135, z 882 to 1097** and reaches **y 159**, so it sits inside the
markers with the corners clear - a wall or a tower at the box's edge would have meant the box was cut short,
and none is.

## What the box holds

**1,005,407 blocks, 31 kinds, 155 block states.** It is a fortress standing on a hill and not a building on
air: the cut carries the ground the fortress is set into, which is what the markers ask for - stone, dirt,
coarse dirt, red sand, podzol and grass, with every log and every leaf in it now Mirkwood's.

| the build's own material | blocks |
| --- | --- |
| dark stone bricks | 3,421 |
| cracked dark stone bricks | 2,905 |
| mossy dark stone bricks | 2,751 |
| dark stone brick stairs | 1,445 |
| cobbled dark stone | 677 |
| cobbled dark stone stairs | 592 |
| cobweb | 355 |
| dark stone brick slab | 116 |

That is **12,457 blocks of built material over 224 columns** - the dark stone brick and cobble families,
cobweb, iron, glass, fire and the like; the rest of the box is the hill and its wood.

## The palette

The cut came out of the save in vanilla stone brick and is worn now in **the mod's dark stone family**:
stone bricks, its cracked and mossy forms, cobble and its mossy form, and each family's stairs, slabs and
walls, all the way down through the foundation courses. The swap is a palette edit and not a rebuild, so
every shape is the one the builder made - stairs keep their facing, half and shape, slabs keep bottom, top
or double, walls keep the sides they connect to.

| the save had | the cut wears | blocks |
| --- | --- | --- |
| stone bricks | dark stone bricks | 3,421 |
| cracked stone bricks | cracked dark stone bricks | 2,905 |
| mossy stone bricks | mossy dark stone bricks | 2,751 |
| stone brick stairs | dark stone brick stairs | 1,445 |
| cobblestone | cobbled dark stone | 677 |
| cobblestone stairs | cobbled dark stone stairs | 592 |
| stone brick slab | dark stone brick slab | 116 |
| cobblestone wall | cobbled dark stone wall | 98 |
| cobblestone slab | cobbled dark stone slab | 31 |
| mossy cobblestone | mossy cobbled dark stone | 7 |
| mossy cobblestone wall | mossy cobbled dark stone wall | 3 |

**12,046 blocks, in 16 of the 33 pieces** - the other 17 are pure hillside and carry none of the stone work.
Nothing else moved for this swap: the hill's stone, dirt, coarse dirt, podzol and grass and the cobwebs are
the ones the save had, and the ground, the bars and the rest of the vanilla that used to stand in the box has
its own swap below. Plain `stone` is deliberately not in it, because the stone in this box is the hill the
fortress stands on and not the build.

### Wood and leaves

The timber and the trees go the same way, so the build reads as Mirkwood's own and lands in Mirkwood without
looking imported:

| the save had | the cut wears | blocks |
| --- | --- | --- |
| oak, dark oak and birch logs | mirkwood log | 7,329 |
| oak and birch wood | mirkwood wood | 164 |
| oak fence | mirkwood fence | 6 |
| oak, birch and jungle leaves | hardened mirkwood leaves | 30,122 |

**37,621 blocks.** The logs and the wood keep their axis and the fence keeps the sides it connects to. The
leaves lose their state entirely: `hardened_leaves_mirkwood` is a plain block - the mod's own frozen leaf,
the one its hardened-Mirkwood trees are grown from - while a vanilla leaf carries distance, persistent and
waterlogged, so those go with the swap. Hardened and not `leaves_mirkwood` so the trees in the cut do not
decay or shed once they are standing in a world. The vines stay vines - they are not wood - and the nether
brick fence stays nether brick.

### Ground and the spare pieces

Mirkwood's own floor is `woodlandFloor` in `TolkienSurfaceRules`: grass, dirt, coarse dirt and podzol, and
nothing else. Those four are native and were left alone - so were the stone the hill is made of and the
cobwebs, which the mod's `WebFeature` strings through Mirkwood's trees beside exactly the mirkwood wood and
hardened leaves this cut now holds. What the save's hill also carried was a badlands tint and a few pieces
from other places, and those are gone:

| the save had | the cut wears | blocks |
| --- | --- | --- |
| red sand | coarse dirt | 26,245 |
| sand | dirt | 5,092 |
| nether brick fence | mirkwood fence | 32 |
| iron bars | morguliron bars | 16 |
| orange stained glass pane | morguliron bars | 8 |
| netherrack | cobbled dark stone | 28 |
| dead bush | short grass | 1,297 |

**32,718 blocks.** The two ground pairs are chosen to keep the hill's roughness rather than flatten it to one
soil: the red sand was the dry stain through it and coarse dirt is the woodland's own dry ground, and the sand
was the palest patches. The nether brick fence is the railing on the timber walks - twenty of its neighbours
were mirkwood logs before the wood swap - so it becomes a mirkwood fence and keeps its connections. The iron
bars are a grille set in mossy dark brick, and the orange panes sit over the fire in the burnt pit; both are
morguliron's now, which is the right iron for Dol Guldur and the only window furniture the mod has. The
netherrack was that pit's floor, under its fire and lava, and is cobbled dark stone so the pit reads as
scorched stone rather than as a piece of the Nether. The dead bushes were the last desert tell on the hill and
are short grass. Grass and vines are vanilla still, but both take the biome's tint, so they come up Mirkwood's
own colour where the cut lands - there was nothing to swap.

The palette is checked against the pieces themselves, not by eye: every swapped block was counted out of
the cut after the edit, and the blockstates and models for the dark stone and the mirkwood families exist
under `src/generated/resources`. The before and after were also drawn from the pieces to look at, with
`tools/render_cut.py --cut dolguldur --before ad5120af` - the cut as it was first shipped beside the cut as
it stands, every block coloured from the pack's own texture by name: the same geometry, the fortress grey and
then dark, the canopy green and then Mirkwood's.

## The pieces

**33 pieces of 48, and a `dolguldur.parts` table**, in the jar at
`/data/tolkienmobs/structure/dolguldur/`: 25 in the low band, 6 in the band at 48 and 2 in the one at 96, so
the cut is 48 by 48 by the box's own 224 across and deep and three bands tall. 2.8 MB, because an empty piece
is not written and the pieces carry no air.

The table's sizes are **across, tall, deep**, the order `CutCommands.parts` reads them back as, and every
line was checked against its own piece's NBT size after the cut.

## The tool bug this cut found

`tools/cut_world.py` wrote its sizes **across, deep, tall** - the order the table was read in before the
Bucklebury fix, and not the order it is read in now. `CutCommands.lay` clips a piece to the table's tall for
its sky and its deep for its z, so a piece 32 deep and 48 tall would have lost its top sixteen courses on
every band: invisible on a 48-cube, which is why the tool's own cuts looked right until a piece was not one.
It writes across, tall, deep now.

**`hobbiton.parts` has the same transposition and is not fixed here.** Its tables read deep-then-tall - the
Shire's `48 42 48` pieces are written `48 48 42` - so the lay clips each of them six columns deep. Fixing it
is not a table edit: `CutCommands.fingerprint` hashes the table, so a corrected table is a different cut and
every world that holds the Shire would raise it again on its next start. That is the owner's call, not this
file's.

## What is ready, and what is not

- **Ready:** `/tmcut table dolguldur` and `/tmcut place dolguldur <x> <y> <z>` work in any world off the jar
  alone, and the folder is the same one a world's own pass would read.
- **Not done here:** the site. No pin, plan or raise pass has been added, because the cut carries its own hill
  - laying it plants 224 by 224 of ground over whatever is there - and where that goes in Arda is the owner's
  to say, not a number this page can invent. The Carrock's `Carrock.autospawn` is the shape to copy once the
  block is given: a pin under the name, `plantedAt` from the table, `CutCommands.lay` per piece, and a
  `_stands.txt` note holding the corner and the fingerprint so a world lays it once.
