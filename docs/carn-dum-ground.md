# Carn Dum - candidate ground for the build

Written 7 December 2026. The pages that want this ground are 2-8 to 2-11 (33-36 of the West's line), and none of
them has been walked because the ground had never been looked at. **The Witch-king's castle and arena are not this
build**: they belong to the finale's own chapter and stay on hold.

## What the name does today

`carndum` is a `Places` name canon'd to `ANGMAR` with no mark and no `Pins.SOURCE` row, so `Places.ensure` surveys
from the country's own anchor - **4,864, -7,168**, which is on the Gundabad massif's own slope at **y 235**. A page
or a `/tmtp` asking for the name would write its circle up there. That is the whole of what a pin fixes: one walked
block, a `Pins.SOURCE` row under the id `carndum`, whose `Need` is already in the list.

## How these numbers were taken

`tools/arda_scout.py`, which is `ArdaMap.groundHeight` in Python over the masks the game itself reads, so a height
here is the drawn ground the world stands at. They do not include what the game does to the ground afterwards - the
bank grading beside a channel, and any cut a build's own seat would make - and nothing here has been walked.

## The three that want walking

| Where | Block | Ground | Drop, 32 / 160 / 224 | Water | Distances |
|---|---|---|---|---|---|
| **the plain under the massif's south face** | **4,968, -6,344** | 112 | **1 / 5 / 11** | dry; channel 523 west | Gundabad's keep 950; the road end 740; castle seat 1,555 |
| **the meadow between the two rivers** | **4,488, -6,350** | 110 | **1 / 8 / 13** | dry; the west river 218 | castle seat 1,250; keep 1,289 |
| **the valley between the hills** | **4,360, -6,648** | 121 | **4 / 17 / 26** | dry; river 363 west | castle seat 929; keep 1,257 |

**4,968, -6,344 - under the mountain.** A flat green plain with the massif's white shoulder rising about 400 blocks
north of it, a channel about 500 west, and the whole southern plain open. It has the most room of the three: 224
square at eleven blocks of drop, and one block at a 32-square pad, so a fortress of any size up to Gundabad's own
sits on it without a cut. It reads as Carn Dum at the mountains' foot, and the nearest road end (5,578, -6,769, the
Gundabad road's north end) is 740 away, so a later road is a short one. The catch is that the drawing gives it
nothing to build against - the build has to do all the work - and Gundabad's hold stands 950 east in plain view.

**4,488, -6,350 - the meadow.** Level grass with hills rising north-west, the west river curving past its south-west
218 away, and a second channel about 200 east of the eastern edge of a 224 footprint; the two rivers are the country's
own borders there. A walled town or a large citadel with a moat wants this: 160 at eight blocks of drop, 224 at
thirteen. The catch is that it is the open middle of Angmar, seen from every approach, and the finale's castle will
be a neighbour at 1,250 when its chapter comes.

**4,360, -6,648 - the valley.** A floor at 121 with hills on three sides - the land climbs past 140 to the west -
and the massif's foot to the north-east. The most defensible and the most hidden of the three, and the only one that
would read as a place the enemy held rather than one the map left empty. The catch is the drop: 4 at a 32-square pad
but 26 over 224, so a build wider than about 96 either terraces or is seated with a cut into the valley's side.

## If the east site is taken, the camps are already there

Page 33's camps are small circles of ground, and three flat pads sit within 600 blocks of **4,968, -6,344**: 4,880,
-6,440 (2 blocks of drop), 5,064, -6,256 (3), and the ford itself at 4,700, -6,100 (2, and 161 from the channel).
That is the page's "camps on its borders" without any new ground.

## Alternates, if none of the three will do

- **4,264, -8,000** - 88, dry, 21 over 224. The open north-west country, 594 from water, 708 from the castle seat.
- **3,592, -6,664** - 88, dry, 10 over 224, 221 from the west river - but 8 blocks from the country's western edge,
  so a large footprint would overhang the border.
- **4,792, -8,184** - 87, dry, 23 over 224, at the northern edge; the same overhang, north.

## Taking it

1. Walk one of the three. The owner's own report is the authority, not this table.
2. Stand on the block the circle's middle should be at and `/tmpin place carndum` - a place pin is written at the
   caller's feet (`docs/arda-pinning.md`).
3. When a build is sourced it gets its own `Sites` entry and pin; the site seats it on the ground the pin names, and
   the mark answers `/tmtp carndum` and page 33's target from then on.
4. Then walk 33-36 in order (`docs/chapter-two-state.md`).

The map these candidates were read off: `python tools/arda_scout.py --centre 4864 -7168 --span 2560 --scale 4
--footprint 224 --at 4968,-6344,eastfoot --at 4488,-6350,seshelf --at 4360,-6648,westhill`. It writes a png and a
thumbnail to `build/`.
