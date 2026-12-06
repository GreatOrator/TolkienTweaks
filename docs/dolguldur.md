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

**1,005,407 blocks, 42 kinds, 199 block states.** It is a fortress standing on a hill and not a building on
air: the cut carries the ground the fortress is set into, which is what the markers ask for - stone, dirt,
coarse dirt, red sand, podzol, grass, oak leaves and the dark oak of the wood inside it.

| the build's own material | blocks |
| --- | --- |
| stone bricks | 3,421 |
| cracked stone bricks | 2,905 |
| mossy stone bricks | 2,751 |
| stone brick stairs | 1,445 |
| cobblestone | 677 |
| cobblestone stairs | 592 |
| cobweb | 355 |
| stone brick slab | 116 |

That is **12,457 blocks of built material over 224 columns**, read as the stone brick family, cobble, its
stairs and slabs, cobweb, iron, glass, torch and the like; the rest of the box is the hill and its wood.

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
