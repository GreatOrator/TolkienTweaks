# Carn Dum - candidate ground for the build

Written 7 December 2026, and corrected the same day. The pages that want this ground are 2-8 to 2-11 (33-36 of the
West's line), and none of them has been walked because the ground had never been looked at. **The Witch-king's
castle and arena are not this build**: they belong to the finale's own chapter and stay on hold.

## The country the map puts on each candidate

The first three candidates were chosen from the drawn heights alone, and `tools/arda_scout.py` answers heights and
nothing else. Which country the drawing puts over a column is a separate answer: `ArdaMap.sample`, the same one the
generator's biome source and surface rules start from, and `tools/sampleprobe.gradle` asks it off-game:

    ./gradlew -I tools/sampleprobe.gradle ardaSample -PprobeArgs="at 4968 -6344 4488 -6350 4360 -6648" \
        -x createMinecraftArtifacts

Each line is x z height water river shore country land ground, and this is what came back:

    4968 -6344 112 25 false false ETTENMOORS true 23178
    4488 -6350 110 25 false false ETTENMOORS true 22604
    4360 -6648 121 25 false false ETTENMOORS true 24932

**All three are Ettenmoors ground.** Over this end of the map the countries are drawn as:

| Country | Cells | Blocks |
|---|---|---|
| **Angmar** | columns 17-18, rows 4-6 | x 3,584..4,607, z -8,192..-6,657 |
| **Ettenmoors** | columns 17-19, rows 7-9 | x 3,584..4,735, z -6,656..-5,121 |
| **Hithaeglir** (the Misty Mountains) | from column 19 (x 4,608) on rows 4-6, from column 20 (x 5,120) on rows 7-9 | |
| **Gundabad** | columns 20-21, rows 5-6 | x 5,120..6,143, z -7,680..-6,657 |

So the plain south of the massif, z -6,656 and south of it, is the Ettenmoors: the map reads the old three as the
cold moor between Angmar and Rhudaur, not as Angmar itself. That is not mountain ground and not Gundabad - the two
things this check was sent to catch - but it is still the wrong country for the name. A Carn Dum built there takes
the Ettenmoors' biome for its ground, its surface rules and its spawning (`ETTENMOORS(TolkienBiomes.ETTENMOORS, 96,
18)`), while `carndum` stays canon'd to `ANGMAR` in `Places`. The file's own words, "the open middle of Angmar", were
the drawing's and not the map's.

The fourth point the file offered, **4,792, -8,184**, is `HITHAEGLIR`: x 4,792 is past the mountains' edge at that
latitude. It is exactly the painted mountain ground this check was for, and it is struck.

## The three Angmar sites

Angmar here is six cells - columns 17-18 by rows 4-6, x 3,584..4,607 by z -8,192..-6,657. All three below are inside
it, dry, and answer `ANGMAR` from `ardaSample` as well as from the table above. Ground is `arda_scout.py`'s, and the
drop is over a 32-, 160- and 224-block footprint.

| Where | Block | Ground | Drop, 32 / 160 / 224 | Water | Distances |
|---|---|---|---|---|---|
| **the north-west plain** | **4,264, -8,000** | 88 | **3 / 14 / 21** | dry; river 594; 344 west of the mountains' edge | castle seat 708; the keep 1,545; the road end 1,801; Ettenmoors line 1,344 south |
| **the mountains' west shoulder** | **4,416, -7,936** | 92 | **6 / 20 / 29** | dry; river 658; 192 west of the edge | castle seat 762; the keep 1,384; the road end 1,647; Ettenmoors line 1,280 |
| **the north plain** | **4,096, -8,128** | 77 | **4 / 16 / 21** | dry; river 593; 512 west of the edge | castle seat 745; the keep 1,756; the road end 2,011; Ettenmoors line 1,472 |

**4,264, -8,000 - the north-west plain.** The best of the three on room and level going, and it was the file's own
alternate before the country check. Three blocks of drop over a 32-square pad and twenty-one over 224, dry, with the
nearest river 594 away and the mountain mask reading 0 to 2 - so a fortress of any size up to Gundabad's own sits on
it without a cut. The catch is that the drawing gives it nothing to build against: the range stands 344 east and the
build does all the work.

**4,416, -7,936 - the mountains' west shoulder.** The closest to the rock, 192 from the mountains' edge, which is
what "at the mountains' foot" should mean. 6 at a 32-square pad and 29 over 224, so a build up to about 160 seats
itself and 224 terraces into the slope. The mask reads 2 to 8, the most of the three.

**4,096, -8,128 - the north plain.** The lowest and the flattest - 77, 4 / 16 / 21 - but 512 from the range, so the
mountains are a horizon rather than a wall, and it is the furthest of the three from everything else.

**What moving out of the Ettenmoors costs:** the drawn road end (5,578, -6,769) is 1,647 to 2,011 away from these
three, against 740 from the old east candidate, so the road to Carn Dum is a long one. That is the trade for the name
standing in its own country.

## Page 33's camps

Five flat pads sit within 240 blocks of the north-west plain. All are 48 square, dry, on Angmar cells, with the
mountain mask at 0:

| Pad | Block | Ground | Drop over 48 | From 4,264, -8,000 |
|---|---|---|---|---|
| 1 | 4,168, -7,912 | 96 | 5 | 128 |
| 2 | 4,328, -7,976 | 89 | 5 | 69 |
| 3 | 4,040, -8,072 | 79 | 6 | 239 |
| 4 | 4,392, -8,072 | 81 | 4 | 148 |
| 5 | 4,200, -8,120 | 80 | 4 | 135 |

That is the page's "camps on its borders" without any new ground.

## What the name does today

`carndum` is a `Places` name canon'd to `ANGMAR` with no mark and no `Pins.SOURCE` row, so `Places.ensure` surveys
from `ArdaMap.anchor(ANGMAR)`. That is **4,352, -7,424** today: the six cells average to column 17.5 and row 5, the
rounding takes 17.5 to 18, and the answer is the middle of the south-east of them, at y 186.

The figure this file carried before - 4,864, -7,168 at y 235 - is the hand-written teleport sheet's
(`docs/arda-teleports.md`), which predates the command that computes the point; `docs/arda-map-gaps.md` carries
4,352, -6,912 on the same row. Neither is what the map answers now, and 4,864, -7,168 is `HITHAEGLIR` ground at y
235, not a middle of Angmar's cells at all. A page or a `/tmtp` asking for the name writes its circle from the
anchor, so it lands on Angmar's own slope below the massif.

## The castle seat

`Campaign.CASTLE_SEAT` at 3,850, -7,425 is Angmar ground (y 94) and 708 from the north-west candidate. It measures
25% wet and 31 blocks of drop over 224, so it is not a seat yet; it belongs to the finale's chapter and is re-sited
there.

## Taking it

1. Walk one of the three. The owner's own report is the authority, not this table.
2. Stand on the block the circle's middle should be at and `/tmpin place carndum` - a place pin is written at the
   caller's feet (`docs/arda-pinning.md`).
3. When a build is sourced it gets its own `Sites` entry and pin; the site seats it on the ground the pin names, and
   the mark answers `/tmtp carndum` and page 33's target from then on.
4. Then walk 33-36 in order (`docs/chapter-two-state.md`).

## How these numbers were taken

Heights are `arda_scout.py`'s, which is `ArdaMap.groundHeight` in Python over the masks the game itself reads, so a
height here is the drawn ground the world stands at; drops and water are that tool's per-point report. Countries,
land, and the cells are `ArdaMap.sample` through `tools/sampleprobe.gradle`, which is what the generator and the
biome source read. Neither includes what the game does to the ground afterwards - the bank grading beside a channel,
and any cut a build's own seat would make - and nothing here has been walked.

The commands, for anyone re-reading them:

    python tools/arda_scout.py --centre 4256 -8000 --span 1024 --scale 4 --footprint 224 \
        --at 4264,-8000,nw-plain --at 4416,-7936,east-shoulder --at 4096,-8128,north-plain
    ./gradlew -I tools/sampleprobe.gradle ardaSample -PprobeArgs="box 3584 -8192 5120 -6144 128" \
        -x createMinecraftArtifacts
    ./gradlew -I tools/sampleprobe.gradle ardaBiome -x createMinecraftArtifacts
