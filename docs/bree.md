# Bree - what to look at in game

Bree is sited, its hillside is generated, the pass that raises the town is written, and the town's cut ships in the
jar (`data/tolkienmobs/structure/bree`), so a new world raises it with nothing dropped into its save first. It has been
raised and walked once, in `Progress Check 1` on 22 November; what came back is at the end. Read the rest as a walk with
a verdict at each stop, and with the line to change under each verdict that comes back wrong.

## Where it stands

| the thing | where | how high | before the re-base |
| --- | --- | --- | --- |
| the cut's corner (the marker course) | x 2030, z -3601 | 95 | 117 |
| the footprint | x 2030 to 2525, z -3601 to -2929 | 496 by 672 | the same |
| the town's own grass line, and the drape's deck | over the whole town | 100 | 122 |
| the rock's foot, four blocks inside the footprint | x 2521 to 2525 | 149 to 199, the build's own edge | 171 to 221 |
| the flank, and where it meets the country | x 2521 eastward | 199 at 2521, falling east until it meets the drawn country | 220 at 1515, 30, meeting the country at x 1545 to 1607 |
| the drape's ring | x 1970 to 2585, z -3661 to -2869 | eased into the country 60 out | at 32 out |
| the drawn water near it | the tarn at x 2664 to 2992, z -3736 to -3440 | the drawing's own, 139 blocks east of the footprint | the old site's stream, 99 to 101 |

Two numbers matter more than the rest. The town's **floor is 100**, five over the marker course. Over the footprint's
1,376 columns the drawing read 92 to 152, a median of 124, when the corner was set on 29 November 2026, and the grass
line stood on that median rather than lifted to a mean of its two ends; **the whole town came down 24 on 8 December
2026**, on the owner's word that the Old Forest's move changed the ground under it, so the corner is 95 and the floor
100 - the cut, the drape's deck, the hall, the stone, the arrival block and Barliman's floor with it. It was 76 on the
corner the town stood on until 29 November 2026, where
the drawn ground read 48 to 140 - a country's own fall, and not the 101 to 130 the drawing read at Bree's first
survey. And the **nearest drawn water is 139 blocks clear of the box**: the little hill-locked tarn the owner circled,
whose sheet runs x 2664 to 2992 by z -3736 to -3440, stands east of the footprint's south-east corner, outside the
drape's ring, and the rock is told never to stand on a drawn water column.

**Bree's mustering hall carries the cut's own offset, so it moved with the town.** The pin is `2030, 101, -3373` - the
corner's own x, 6 up and 228 south of it - so the hall's 16 by 16 box runs x 2030 to 2045 by z -3373 to -3358, its
west wall on the cut's own west edge and its board face, the low-z one, on the line the two ammolite markers were set
on when the town stood at 1024, -256. A world whose hall pin is its own takes the move from `/tmpin hall add bree`
standing at the new spot; a world that has only the source pin moves it at the next start. Either way the hall comes up
from where it stood - its own blocks only, its base course left as paving - so a town gets one hall and not the old one
and a second beside it.

## Raising it

```
/tmcut list                      the cuts this world's save is holding - copies, not the jar's
/tmcut table bree                its size, read from the jar, and whether its table reads aright
/bree raise                      raise, clear and dress the town now
/bree drape                      dress the ring again, and lay nothing of the town
/bree folk                       stand the town's twenty, and the innkeeper if he is pinned
```

A world raises Bree on its own, either at a start after 200 ticks or as soon as a player comes within 192 blocks of
the footprint - the cut is in the jar, so there is nothing to put in the save first. A world that already holds the
town does nothing. The log says so at every stage: the pieces and chunks to wait for, then `the town stands at
2030,95,-3601 in N ticks (M s), dressed to its own outline`. That line, and `<save>/tolkienmobs/cuts/bree/_stands.txt`
beside it, is the pass finishing. Anything short of that line means it stopped part way - `/bree raise` starts it again,
and a town that was interrupted re-lays from the beginning, because the note is only written at the end.

**`/bree drape` is the last stage on its own.** It reads the cut's outline and dresses the ring at the town's own deck
and with its trees out of its shape - the same numbers the raise uses - then writes the note, and lays no piece of the
town and clears no country out of it. It is the pass for ground taken out and made again, or for a changed drape rule,
on a town that stands and whose insides a hand has touched since. It also replaces a raise the world has not begun yet
(the world's own waits 200 ticks and a player within 192 blocks), so it can be typed at a start. `/tmcut drape bree`
is *not* that pass: a cut's table with no `deck` line dresses to the city's deck of 2, and the town's floor stands 5
over its marker course, so its own paving would be read as a roofline and cut.

## 1. Does the hill melt into the build?

**Stand on the build's own hill first**, at the top of the cut's eastern third, and look east. What good looks like:

- **No face.** The build's hill does not end in a wall at x 1519. Its last few columns stand on generated rock, and the
  ground east of them carries on down at the hill's own angle - a block of fall for a block of run - until it eases into
  the drawn country. There is a place where the stone under your feet changes from the cut's own blocks to the world's;
  it should be a change of material on a slope, never a step.
- **The crest is your own height.** Walking the build's hilltop eastward, the generated crest should meet you about
  level (the build tops out at 121 in the cut, 178 in the world; the rock's crest is that edge read as height, 175
  where the hill is highest, three under it), not tower over the town and not fall away from it.
- **Nothing over the town.** From the crest, looking west, no rock stands over the town's streets or roofs. The rock
  begins at x 1515 and only outside the footprint's east edge; the four blocks it reaches in are covered by the cut's
  own columns laid after it.
- **The ends turn.** At z -256 and z 415 the flank should turn down into the country over about 32 blocks, not end in
  two square faces; walk out past each corner and back to see the turn.
- **The flank is broken, not a cone.** The slope carries the map's own folded noise, climbing in from the foot - ridges
  and hollows of a few blocks, finer than the hill's own shape.

| what you see | what it means | what to change |
| --- | --- | --- |
| A square cliff at x 1519, the cut's edge showing as a face | the rock's foot is not under the build: `BREE_FOOT` (4) is short for this cut | `BREE_FOOT` 4 to 8 - the foot then stands eight blocks inside, and eight more columns of the cut are laid over it |
| A lip of rock standing in the town's own hillside, inside x 1519 | the rock's top is above the build's: `BREE_EDGE_TOPS` are reading a height the cut does not carry there | re-read the table from the cut - the top of the build's east edge every 32 rows of its depth, in the cut's own height |
| The hill is a wall, or a cone with no shoulders | the flank's angle, and the noise that breaks it | `BREE_FALL` (1 is 45 degrees; 2 is a half block of fall per block of run) and `BREE_CRAG` (8 to 12), `BREE_CRAG_SCALE` (64 to 40 for sharper ridges). Nothing steeper than one block for one without changing the sum itself |
| The hill ends in two faces at the north and south | `BREE_WRAP` (32) is too short for this hill's height | 32 to 48 |
| The hill runs on into the drawn ground past where it meets it | it cannot: the rock stops the moment the country stands as high as it | nothing - the stop is x 1545 to 1607, measured |
| A bench or step 4 to 14 blocks proud, hugging the box's east edge for its first 30 blocks | the drape's fill over the rock. Measured: the ring stands up to 14 over the hill (worst at z -168), 9 to 13 over most of the east side, and nothing at 32 out | Look before touching it: it is a shoulder on a hundred-block flank. If it reads as a shelf, it is a change in `Dressing` - a ring column already standing at or over its cap should be left alone - and that is the drape the city and Hobbiton share, so both need looking at again |
| A stone wedge climbing to a roofline somewhere on the perimeter | a building stands on the cut's perimeter, and the ring fills up to its roof - the city's rule, wrong for a town on a plain | the same change, or tell `Dressing` the town's roofs are not its walls the way `trees` says a village's leaves are not |
| **Plates of bare stone standing in the air over the ring's trees**, air under the stone and the leaves still under that | the drape read the crown as ground: it stepped down from the leaves' top into the air a big crown hangs over, took that air for the column's skin, and filled from there, so its stone began above the ground and its top block had no ground to be. Found in `Progress Check 1`: the south band (x 1000..1200, z 416..447) held 1,609 stone-topped columns, **483 of them with air under the stone**, and a slice of the box's interior, which the drape never touches (x 1024..1080, z 340..419), held none | fixed on 22 November in `Dressing.dressColumn` and `openMouth`: the ground under a crown is read with `MOTION_BLOCKING_NO_LEAVES`, only a trunk is walked down from there, and a column with nothing solid under it is left exactly as it stands. **Ground already dressed keeps its plates** - a re-dress reads the plate as ground - so the fix is seen only in chunks generated since, or after a repair |

## 2. Is the stream untouched?

**Walk the stream's west bank**, from where it enters at z 300 southward to where it leaves at z 416, and then look back
west at the hill. What good looks like:

- **The water is the drawing's.** Same level as upstream and downstream of the town, no pool held up, no dry bed under
  stone, no shelf of water stepping down.
- **The bank may be steep, the water may not move.** Where the hill's flank reaches the stream's edge, the bank can
  stand up to nine blocks over the water; that is the hill meeting a stream, not a fault. What is a fault is the water
  itself displaced.
- **The channel is a channel.** A block or more of water across its own width, running the way it ran before, with the
  hill's rock stopping at the west bank and nothing laid on the east one.
- **The ring does not reach it.** The drape ends at x 1551 and the stream starts at 1565; the measured band x 1520 to
  1551 holds no drawn water at all. If the ring is doing anything to the bank there, the reach is wrong, not the stream.

| what you see | what it means | what to change |
| --- | --- | --- |
| The channel filled, water gone, a stony bed | the rock stood on a drawn water column: the water guard is not in the build you are running, or these chunks were generated before it was added | rebuild the jar, then regenerate those chunks - ground already generated keeps what it had, so a world made before the fix needs the region re-made or a fresh world |
| A bar of stone across the stream, water on both sides of it | the same, with the guard reading a mask that does not call that column water | check it against the drawn water at that z; a bar that is the drape's stone rather than rock means the ring reached further than 60, so `CityCommands.DRAPE_REACH` 60 to 52 |
| The stream at a different level than the reaches either side | the hill's rock stood in the channel, and the river pass then carved to the rock's height rather than the drawing's | the guard first; the level follows it |
| The hill's foot hanging over the water | expected where the flank meets the bank - up to nine blocks of bank | nothing |
| Water inside the town | the build's own, which by your rule is not the ground's business | nothing |

## 3. Did the drape work?

**Walk the whole ring at 32 blocks out** - x 992 and x 1551, z -288 and z 447 - and look back at the town from each
side. What good looks like:

- **No trench.** At the town's open faces - streets, gates, the plain's grass edge - the ground outside meets the paving
  at its own level. The deck rule is what does this: a column whose top is the town's floor (76) is a floor the country
  meets, never a roofline to be cut down to.
- **No wall.** Where the drawn country stands more than three blocks over the floor - the north and east sides, where
  the site reads up to 140 - it is cut back to the join and eased into the country over the 32 blocks. A bank, not
  a cliff.
- **The join is the build's shape at the wall and the country's at 32 out.** Walk out from the perimeter: the ground
  should leave the town's own line and be the drawn country again by the time you are 32 blocks out. No shelf where the
  two meet.
- **Trees are ground, not shape.** The ring takes trees out and meets the ground under the crown; no mats of leaves, no
  spike of stone under each crown.
- **The stream is not touched** - see above; the ring ends 14 blocks short of it.

| what you see | what it means | what to change |
| --- | --- | --- |
| A trench along an open face | the deck is reading too low, so the town's floor was taken for a roofline | `BREE_DECK_LIFT` (5) - the number `Dressing` reads as the town's floor, and the one the fallback table in the cut is not needed for |
| A wall of raw ground standing over the paving | the bank rule is too shallow for this country | `BANK_BLOCKS` 3 to 6 - the height the country has to stand over the floor before the ring cuts it |
| **A lip up to three blocks high round the lowest parts of the boundary**, one off the floor either way, with country left standing a block or two over the plain | a deck's join began one column out rather than at the wall, so the first ring column outside a low edge was cut to one over the floor or filled to one under it, and the wander added its own block; and country one or two over a deck was left standing, because the bank rule asked for three | fixed on 29 November 2026 in `Dressing`'s join - a deck's run is measured from the column at the wall, its first ring column is carried to the deck itself, and any country over a deck at the seam is cut to it. `DRESS_VERSION` 2, so a world that holds the town dresses it again; `/bree drape` is enough, no piece has to be laid again |
| **A bank of raw country four blocks tall standing against the plain at the west and north**, the ring filling the country up to the plain wherever the plain stands over it and cutting nothing wherever it stands under it | the shore map is a flood over the whole ring, so every column of it carries a distance to the town's own stream and that water's level - the stream at the east edge stands about a hundred over a plain of seventy-six - and the cut refused to lower ground the water was standing over twelve hundred blocks away | fixed on 29 November 2026: a cut only stops at the water's level within `SHORE_CUT` 24 of it, so the west and north are joined as dry ground. `DRESS_VERSION` 3, so a world that holds the town raises it again on its next start; `/bree drape` re-dresses the ring without laying a piece |
| A shelf where the ring meets the country, 60 out | the ring is too short for the drop it has to carry | `CityCommands.DRAPE_REACH` 60 to 76 - shared with the city, Hobbiton and Bucklebury, so each is dressed again to it |
| Leaf mats, or stone under each crown | the cut's trees were read as its shape | `Bree` passes `trees` true to `Dressing.begin`; if that is what you see, the flag did not reach |
| A bare hole in the joined shoulder, a block or two across, its canopy gone - the ground of a tree's own column left at the country's level while every column round it was carried up to the join | the column's top was read from `MOTION_BLOCKING_NO_LEAVES`, which under a bough reaching out over air answers with the bough itself, not the ground: the crown above it was cleared, air was found under the bough, and the column was taken for one with nothing solid under it and left exactly as it stood | fixed in the draw - a column is now read from its blocks down to the first ground (`Dressing.ground`, up to `COLUMN_DEPTH` 40 under its top). If a hole still shows, its ground is deeper than that: a cave mouth rather than a crown |
| No ring at all - the drawn hill still raw against the perimeter | the pass stopped before its last stage, which is the dress, or the note says the town is finished when it is not | `/bree raise` again; the note is only written when the whole pass is done |
| The whole town rises again on each start, or on `/bree raise` | a probe column moved more than `PROBE_SLACK` (6) - a road, a ditch, a tree felled at one of the seven | move that probe in `PROBE`/`PROBES`, or delete `<save>/tolkienmobs/cuts/bree/_stands.txt` and raise once |
| The ring's rules changed but a world keeps the old ring | the note records `DRESS_VERSION` | 3 to 4, which makes a world that holds the town dress it again |
| A town waterway reaches the perimeter and the ring opens it | the drape's outflow rule, the city's own: the mouth is taken out and the water laid back over the bed | nothing - unless the town's water is not supposed to leave it, in which case the channel is at the outline's top and the answer is the cut, not the drape |

## 4. Is the town lived in?

**Walk in from the hall and up the town's own street.** Twenty of Bree's people stand in the town once it stands -
twelve Men, four hobbits of the Shire and four dwarves - each on a flat column of the deck, each walking the street it
was stood in and homed twenty-four blocks to it. Six more stand inside the inn, on its own floor seven courses over
that deck, and two of those sit on its stair-chairs; two named bodies are in the inn as well, Barliman at his post and
Strider on the bench. That is thirty bodies in the town when the raise is done, and the same roll is kept whenever a
player comes back to it.

- **The people are on the ground, not in it.** Every one of them stands on a column whose top is within a block of the
  deck at 76, so a hobbit is on the paving and not up to its waist in it.
- **Nobody is on a roof or the hill.** Roofs, tree crowns and the hillside outside the walls are all a block or ten over
  the deck, and those columns are passed over.
- **The roll is the town's, not the visit's.** A second pass tops the town up to twenty and no further, and a body is
  counted by its tag, so no one is stood twice and a town re-raised over itself does not collect a crowd.
- **Nobody is a twin, and the rule is the mod's rather than Bree's.** A body is dressed when it is stood:
  `Faces.spread` gives it the face of its folk that the fewest of its kin already wear, at random among those, so a
  crowd fills with different people before any face is worn twice. Every unnamed body of the mod's folk is dressed by
  that same rule on its first tick - a hall's givers, a village's hobbits, a scene's cast - so the rule itself is in
  `docs/arda-faces.md`; Bree alone asks it over the whole footprint rather than over ninety-six blocks. The pack has
  drawn sixteen men's faces, sixteen hobbits' and ten dwarves', so sixteen Men
  (twelve on the street, three in the inn, one on a stair-chair), seven hobbits (four, two and one) and five dwarves
  (four and one) stand one to a face. A world that stood its people before this had every one of them in the first
  file - one man over and over, which is what the owner saw on 6 December 2026 - and `Bree.reface` mends that in
  place on the slow clock: the oldest of a pair keeps its face and the other is dressed again. A room that was stood
  as six Men is turned over in the same pass, since nineteen Men is three more than the pack has faces for: a body
  past the third Man in the inn is replaced where it stands by the hobbit or dwarf its place in the room's roll
  gives it. A town already in its mix costs the one query and is not touched.
- **Barliman is at his post, if it is pinned.** `Bree.BARLIMAN` is `bree.barliman` in `Pins`, and with no pin in a
  world he is not stood at all - a named body in a field is worse than one nobody has placed yet. In this survey the pin is
  **2,286, 131, -3,329**, the inn's own floor block, which the owner named on 6 December 2026; his feet are the course
  over it, 132. A world whose save holds the old pin - the air block itself - stands him in the same place, because
  `Bree.feetOf` reads either. The town's raise stands him there with its people, `/bree folk` is that same pass on
  demand, and `Bree.keep` puts him back when a player walks into a town that was raised before he existed.

| what you see | what it means | what to change |
| --- | --- | --- |
| Nobody in the town at all | the town stands but the folk have not been asked for; a town that was already standing is topped up by the keeping clock, and a world older than that clock has never had it | walk into the town - `Bree.keep` stands them within 400 blocks of `ArdaMap.breeCentre()` - or `/bree folk` |
| Fewer than twenty, and the command says nobody was owed a place | the columns it could read were taken ones, or the town is not loaded round the caller | walk into the town and `/bree folk` again - it tops up, it never doubles |
| People standing in a doorway or inside a wall | the column under them is flat ground but not street: the town has open floors inside its buildings | the rule is the deck and the clearance above it, so a tighter one is a change in `Bree.inhabit` - the village's own rule is the same one |
| Barliman standing in a field, some way from any door | the pin is the wrong block | move the pin: `bree.barliman` in `Pins` is one line - the block he stands on, not the air he stands in |
| Barliman with the wrong face, or the missing-texture checker | `middle-earth/barliman_butterbur.png` is not in the pack, or the name over him is spelled differently from the file | the file is `assets/tolkienmobs/textures/entity/middle-earth/barliman_butterbur.png`; a name is looked for by its slug, so `Barliman Butterbur` asks for `barliman_butterbur` |

## 5. Is the inn lived in?

**Walk in through the inn's own door.** The inn's people are read off the inn rather than off the street: its floor is
seven courses over the deck the town's twenty stand on, so `Bree.inhabitInn` looks for a column with the inn's floor
under it, two blocks of air over it, a roof within twelve courses and nobody already in it, then stands its six
there - three Men of Bree, two hobbits and a dwarf - homed twelve blocks to the room, so they walk the taproom, the
passage and the rooms off it rather than out of the door.

- **The chair the owner named is a bench.** The cut laid an oak stair with an oak wall sign beside it at
  `2,292, 132, -3,338`, set up to read as a seat. It lays `tolkienmobs:log_bench[facing=south]` there now - its back
  against the room's north window wall, facing into the taproom - and no sign; a world raised before it did has the
  pair swapped once by `Bree.benchTheChair`, guarded on the stair still being the cut's own. The cut's `.parts` table
  is unchanged, so the note a world keeps still recognises the town and nothing is re-laid over it.
- **Strider sits on it.** `Bree.standStrider` stands him, names him, and puts him on a `SeatEntity` at the bench's own
  seven-pixel seat height - the same seat a player right-clicks out of the bench. He carries no giver tag and has no
  page, and his face is `middle-earth/strider.png`, found by the name. A seat is not saved, so a reload finds him
  standing beside the bench and the next look seats him again.
- **Two of the inn's people sit on its other stair-chairs.** `Bree.STAIR_CHAIRS` names the armchair facing east at
  `2,288, 132, -3,330` and the one facing west at `2,292, 132, -3,326`, both the cut's own furniture. A chair a hand
  has taken out is left empty rather than sat in, and each body carries a slot of its own in the tag
  (`tolkienmobs:bree_seated_0`, `_1`), so a visit re-seats the patron it stood rather than standing a second one.
- **A seated body keeps its own mind off.** `Mob#setNoAi` is set the moment it sits, the answer the crown is given in
  its own throne room: a chair is not a walk, and a patron that turns away from the table is a patron standing up.

- **Two clocks, because the work is not one price.** The bench, its two chairs, Barliman and Strider are checked
  every second - each is one query over a handful of blocks, and none of them reads the cut - so a reload or a stray
  blow is put right almost at once. The town itself is counted and topped up every `TOP_UP_TICKS` (600, half a
  minute): the count is two entity queries, over the footprint and over the inn, and the cut's table is read only
  when a count comes back short. A town that is already whole costs two queries and one small note, once a pass, and
  players standing together share the pass rather than running one each. The cheap half only puts bodies back in a
  town that count found standing, and the whole pass is Arda's own: a player standing at these numbers in another
  dimension reads none of it.


| what you see | what it means | what to change |
| --- | --- | --- |
| The town stands and nobody is in it | it was raised before the people existed, or its people were killed | walk into it - within 400 of `ArdaMap.breeCentre()`, `Bree.keep` counts the town every `TOP_UP_TICKS` (600) and stands what is short - or `/bree folk` |
| The street has people and the inn does not | the room's floor is not where `INN_FLOOR` says, or no roof is read over its columns | `Bree.INN_FLOOR` (13; feet at 132) and the room's box, `INN_LOW_X`..`INN_HIGH_Z` |
| Strider standing beside the bench, not on it | the seat was lost to a reload, or the bench was broken | `Bree.keep` seats him again; the bench is `tolkienmobs:log_bench` at the chair's own block |
| A patron in mid-air, or sunk into a stair | the seat height is not the chair's | `Bree.BENCH_SEAT` (7/16) for the bench, `Bree.STAIR_SEAT` (1/2) for a bottom stair |
| The bench gone, and the old stair and sign back | a world raised from a cut older than the change, and nothing has looked at the corner since | `/bree folk` - `Bree.benchTheChair` swaps the pair the first time the inn is loaded |

## The numbers, and which sum each feeds

| the number | now | before the re-base | what it does | what moves if it moves |
| --- | --- | --- | --- | --- |
| `BREE_X`, `BREE_Y`, `BREE_Z` | 2030, 95, -3601 | 1024, 117, -256 | where the cut's corner is planted | the whole town, its hill's foot, the drape, and both pins |
| `BREE_DECK_LIFT` | 5 | 5 | the floor over the marker course: grass line 76 | the seat, and the drape's floor |
| `BREE_BASE` | 14 | the same | the cut's marker course, for reading its heights | the hill's foot height |
| `BREE_FOOT` | 4 | the same | how far the rock reaches into the footprint | the join at the build's east edge |
| `BREE_FALL` | 1 | the same | blocks of run per block of fall | the flank's angle; larger is gentler |
| `BREE_WRAP` | 32 | the same | how far the crest carries past the ends | the corners |
| `BREE_CRAG`, `BREE_CRAG_SCALE` | 8, 64 | the same | the noise on the flank | whether it reads as a hillside |
| `BREE_EDGE_ZS`, `BREE_EDGE_TOPS` | 22 rows, 68 to 118 | the same | the build's own east edge, in the cut's own height | the crest along the whole flank |
| `PROBE_SLACK`, `PROBES` | 6, seven columns | the same | when the world decides the town is gone | whether a town re-raises itself |
| `DRESS_VERSION` | 3 | the same | what the drape's rules were when it was written | whether a held world dresses again |
| `CityCommands.DRAPE_REACH` | 60 | the same | how far out the ring dresses | the ring, city and Shire both |
| `INN_FLOOR`, `INN_FOLK`, `INN_HOME` | 13, 6, 12 | new | the inn's floor over the cut's corner, its six people, and how far they walk | the room's people; a floor read wrong stands them in its wall |
| `INN_MEN`, `INN_HOBBIES` | 3, 2 | new | what the inn's six are - three Men, two hobbits and a dwarf - which is also what keeps the town's sixteen Men to one face apiece | which kind stands in the common room |
| `Faces.NEARBY` | 96 | new | how far a body looks for kin when its first tick gives it a face; Bree looks over the whole footprint instead | how far apart two bodies must stand for one face to be worn by both |
| `CHAIR_X`, `CHAIR_Y`, `CHAIR_Z` | 262, 13, 263 | new | the block the owner's chair stood on: the bench, and Strider's seat | where the cut lays the bench and where he sits |
| `STAIR_CHAIRS` | two, facing east and west | new | the inn's other two stair-chairs, and the yaw a body on each faces | which seats the pair take |
| `TOP_UP_TICKS` | 600 | new | how often the town is counted and topped up, while the seats and the named bodies are checked every second | how often a missing body is stood, and how often the cut's table is read |

**What the re-base moved.** The drawing's own frame changed on 24 November 2026 - black to y 0, white to 318, water to
25 - so every height taken from it moved. **The x and z did not:** 1024 and -256 were chosen on the ground, in cells
12/19 and 12/20, and a vertical re-base does not touch them. **The cut's corner came down from 117 to 71**, because the
site reads 48 to 140 over its footprint, a median of 76, where the drawing it was sited on read 101 to 130; the grass
line and the drape's deck came down with it, 122 to 76, and `bree` and `hall:bree` with them, 123 to 77. **Nothing
inside the cut moved:** its marker course is still 14, its grass and paving still 19 and its top still 121, so every
height read off the cut is now 46 lower in the world - the build's world top 224 to 178, the rock's foot 171 to 221 to
125 to 175, the flank's noise with them. **The drawn ground is not a shift, and this page does not pretend it is:** the
old survey's 101 to 130 and the stream's 99 to 101 are the old drawing's numbers, and the stream's level and the
distance at which the flank meets the country have not been re-read at Bree since. `BREE_FALL`'s own comment still
quotes that old drawing - the ground east of the box falling from 120 to 101, the rock meeting it 40 to 110 blocks out -
and the frame it describes is arithmetic until the site is walked. **A world raised at 117 is not this town any more:**
its note names the corner it was raised at, so it no longer reads as holding Bree, and the pass would lay a second town
at 71 over the country beside the first - a fresh world is the clean one.

**The corner moved onto the drawing on 29 November 2026.** The owner walked the ground round Bucklebury and found the
town three kilometres from Bree's own place. The reference sheet puts Bree at pixel 858, 722, which the four-lake fit
reads as 2,278, -3,265 - 802 east and 234 north of the sheet's own Bucklebury at 1,476, -3,031, and 522 west and 319
north of the tarn he circled - while the corner stood 1,006 west and 3,345 south of it. The cut is 496 by 672, so the
corner that puts its middle on that block is 2,030, -3,601; the ground there reads 92 to 152, a median of 124, against
48 to 140 at the old corner, and the nearest drawn water is the tarn 139 blocks east. `BREE_Y` went 71 to 119 so the
grass line still stands on the median, and the hill, the flank and the ring all follow the one corner. **A world that
already holds the old town keeps it:** the note names the corner the town was raised at, so a start lays a second Bree
at the new corner beside the first - a fresh world is the clean one.

## What has been seen, and what has not

**Raised and walked on 22 November.** The cut went into `Progress Check 1`, the town stood at 1024, 117, -256 in 935
ticks (46.8 s, the pre-re-base corner - the same cut plants at 71 now) - 462 pieces over 1,610 chunks - and the
owner walked it and reported the build in. What came back was the ring and not the hill: the plates of stone in the air above the trees, in the table above, which the save measured
at 483 columns with air under their stone in the south band alone and which are fixed in the pass as of the same day.
Nothing has been said yet about the hill's join, the crest, the stream's banks or the ring's joins, so section 1's and
section 2's verdicts are still owed a look.

The rock's numbers were checked against the drawing by arithmetic before any of it was raised - the foot heights,
where it meets the country, the peak at 175, and that no drawn water column is raised - and the drape's effect on the
hill the same way: up to 14 blocks of stone over it along the box's east edge, nothing at 32 out, and no drawn water
inside the ring's band. That is not a look at the ground.
