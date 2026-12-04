# The builds the owner has walked

The coordinates come from the owner, not from the drawing: one line per build, a block he stood on, given on
4 December 2026 and growing as the roads are reworked. This file is the list itself and where each block is read -
the tables are `Marks`, `Pins`, `Sites.STANDING` and `ArdaMap`, and the doc is the record of what he gave.

## What a line means

- **town** - the block `/tmtp` puts a caller on, and the fact that the place is a town (`Places.TOWNS`: a board may
  point a traveller at it, its name is announced inside a wider circle than a camp's, and its banner's circle is drawn
  at that block).
- **milestone** - where that location's travel stone stands. A stone is a block, so the coordinate is the air a player
  stands in, and the stone takes that cell.
- **no word** - a place with a jump and no stone, which is Weathertop.

The three tables are separate on purpose: a **mark** is where a caller arrives (`Marks.VISITED`, read by `/tmtp` and the
page's needle, and it never moves a build), a **pin** is the block a build is planted from (`Pins.SOURCE`), and a
**stand** is where a milestone is raised (`Sites.STANDING`, with the block under `<place>.stone`).

## The table

| build | what | block (x y z) | read by |
| --- | --- | --- | --- |
| Hobbiton | town | 1056 85 -2721 | `Marks.VISITED` `hobbiton` |
| Hobbiton | milestone | 1099 81 -2524 | `ArdaMap.hobbitonMilestone` (laid by `MilestoneHandler`) |
| Bucklebury | town | 1383 98 -3184 | `Marks.VISITED` `bucklebury` |
| Bucklebury | milestone | 1483 93 -3225 | `Pins` `bucklebury.stone` + `Sites.STANDING` |
| Bree | town | 2276 131 -3322 | `Marks.VISITED` `bree` |
| Bree | milestone | 2031 124 -3374 | `Pins` `bree.stone` + `Sites.STANDING` |
| Michel Delving | town | 143 100 -2746 | `Marks.VISITED` `micheldelving` |
| Michel Delving | milestone | -34 104 -2746 | `Pins` `micheldelving.stone` + `Sites.STANDING` |
| the Forsaken Inn | town | 3411 153 -2740 | `Marks.VISITED` `forsakeninn` |
| the Forsaken Inn | milestone | 3480 153 -2747 | `Pins` `forsakeninn.stone` + `Sites.STANDING` |
| Rivendell | town | 6591 198 -3465 | `Marks.VISITED` `rivendell` |
| Rivendell | milestone | 6881 212 -3512 | `Pins` `rivendell.stone` + `Sites.STANDING` |
| Gundabad | town | 5578 190 -6833 | `Marks.VISITED` `gundabad` (already his block) |
| Gundabad | milestone | *5578 190 -6833* | already stands at 5584 190 -6830 - see below |
| Weathertop | place | 3243 182 -2812 | `Marks.VISITED` `weathertop` |

The 4 December list was given twice: the first had Michel Delving on Bree's two blocks (a copy of the line above it),
the second gave it its own. Both of Gundabad's and Weathertop's lines came in the first list and were not repeated; they
are unchanged.

## What moved, and off what

- **Rivendell's jump** was 6,570, 146, -3,497, the shelf outside the water gate that was read off the mask and never
  walked; the city's own ground at 6,591, 198, -3,465 replaces it. The city's milestone stand was empty while the site
  was re-scouted and answers again at 6,881, 212, -3,512.
- **Hobbiton's jump** was -150, 67, -382, the village the re-base moved away from; the Shire's milestone was that
  village's paving at -503, 47, -314, two thousand blocks from the town it named. Both are on the 26 November cut now.
- **Bucklebury, Bree, the Forsaken Inn, Michel Delving and Weathertop** had no mark at all: their pins are the block a
  cut was laid from, which is a corner rather than a place to arrive at.
- **Michel Delving had no name either.** It carried a pin for its cut and nothing in `Places.CATALOGUE`, so a board
  could not point at it and its banner had nothing to say. It is the seventh town now, with its two language keys.

## Two readings left as they stand

- **Gundabad's stone.** `ArdaMap.gundabadStone()` is 5,584, 190, -6,830 - the ammolite the owner set into the gate's
  facade - six west and three north of the block on his list. `Stones.stone` refuses a second stone of the same name
  within 24 blocks, and `/tmtp` lands on the point as given, so a stone standing on the jump's own block would put a
  caller inside a solid one. It stays at the facade.
- **Bucklebury's jump** is 246 blocks north of the ground its pin holds (1,380, 95, -3,432, the east bank below the
  Brandywine crossing). The mark is his walk and does not move the town; whether the village stands where the pin says
  is one look in a world.

## Two things a new town needs, beyond its two blocks

1. `new Name("<id>", Alliance.WEST, false)` in `Places.CATALOGUE`, plus `place.tolkienmobs.<id>` and `.line` in both
   language providers - or the board has nothing to offer and the banner has nothing to say.
2. `"<id>"` in `Places.TOWNS`, so the circle is a town's 280 blocks and the stone is a town's business.

Then the mark for the jump and the `<id>.stone` pin with its `Stand`, which is all Michel Delving needed on top.

## Not here yet

The camps, the crags, the ruins and the road ends already have marks and pins from the chapter surveys (see
`docs/arda-pins.md`); this file is the towns and their stones. More towns arrive as the roads are reworked, and a line
for a new one takes the same four steps the table shows: a jump, a catalogue name, a milestone pin, and a stand.
