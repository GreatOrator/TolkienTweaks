> **5 December 2026: the wall north of the city is measured, and a shorter `MOUTH_RUN` is the wrong way.** The apron
> outside the north wall reads 223 at x 7,050 and 234 at x 7,100 two blocks out - 81 and 92 over the floor at 142 and
> 95 and 84 under the crown at 318 - with the drawn river at 188 over a bed of 142..177 beyond it and a channel 46
> deep. Patched and probed at 200, 160 and 120, the apron rose to 251/272/304 and 271/295/318: shortening the run
> buries the city's skirt - flush with the crown at 120 - and steepens the fall to the bank from 30 to 110 blocks over
> the same 82. Nothing was kept: `MOUTH_RUN` is 320 and the cone is as it was. A longer run (400/480, not yet probed)
> or the crest following the drawn country (option 3 below) is what would soften it; the owner has the table and has
> not chosen. Method and table: `docs/HANDOFF.md`, "The wall north of the city".

> **4 December 2026: no face along the valley's middle.** `ArdaMap.giveWay` used to drop a whole walk direction
> when one of its samples stood east of the floor's middle (x 6859), and that half-plane stood as a 130-block wall at
> x 6863 - the one photographed from 6,795 / -3,869 - with the drawn Bruinen buried under a flat 318 crown east of it.
> The guard is gone: both rivers open the massif, and the bank climbs away from the water on `mouthRise`'s 320-block
> curve. In the drawing the steps of sixty blocks or more over x 6,600..7,100 by z -4,000..-3,700 went 271 to 27, the
> rest being the floor's edge under the build's own walls. Chunks already generated keep the wall; only new ground
> reads differently - and the ground over that wall was then taken out of `Rivendell Generation` on 4 December, so it
> regenerates from this build on the next load.

> **4 December 2026: the Ford of Bruinin -> Rivendell road waits for the city.** The section labelled so
> (`tolkienmobs:roads/planned_6514_-3723_6552_-3838`) is in `Roads.BUILDS` under `rivendell` now, so `Roads.waits`
> holds it while `CityCommands.complete` is false and `RoadCorridor` begins it from its own ground the second the last
> band is down. The ford itself is not held: `ford_6260_-3407` raises at a world's first start as before, and
> `Ford.written`/`Ford.water` are unchanged, so a road planned over the crossing still wades it rather than bridging
> it. Not seen in a world.

> **4 December 2026: the city's milestone is back, on the block the owner walked.** `Sites.STANDING` was empty while
> the site was re-scouted; it carries `rivendell.stone` at 6,881, 212, -3,512 now, and `Marks.VISITED` carries the jump
> at 6,591, 198, -3,465 - inside the city, where the mask's shelf (6,570, 146, -3,497) was never walked. The stone is
> stood the first time a player comes within `BUILD_REACH` of the pin, taking the ground above it; the jump is what
> `/tmtp rivendell` and a board's distance read.

> **4 December 2026: the staging plaza is sited at 6513, -3712.** The block he marked in the vale west of the city -
> 157 on the column, 156 on every column round it - is `Plaza`'s centre and `PLACED` is true again, so the planted
> ground cuts the disc, surfaces it and clears its wood where the Company gathers. `RADIUS` 13, `RIM` 4 and the hash
> floor are the signed-off shape and did not change. **Where it stands:** 74 west and 24 north of the planted cut's
> corner at 6587, -3736, outside the west face rather than inside the walls. **What the probe adds:** the ground climbs
> east toward the cut - 158 at 6,530 and 162 at 6,536, seventeen and twenty-three blocks out - so the rim eases into
> that rise; north, four columns at 6,513 read 155. **Not seen in a world:** the height and the surface are generation
> passes, so a chunk made before this keeps its own ground and takes only the clearing on load.

> **3 December 2026: the drawn river west of the vale has a written crossing.** Four photographs of its two banks -
> 6,244 and 6,276 on z -3,407, water at 145 over a bed of 134 to 141 - are `ford_6260_-3407` in `Ford.SITES` now: a
> walk east and west over thirty-one columns of water, raised by the next start of a world that does not hold the
> name in `fords.txt`. It is not the city's own water and nothing in the vale changed with it; it is the crossing a
> road in from the west would come down to.
> The leg that comes down to it - 6,205 to 6,290 on -3,407 - is in `Roads.NETWORK` and is planned straight, and it
> wades the ford now: `Ford.water` answers the shoal's walk, so no bridge is stood over the crossing.
>
> **3 December 2026: the vale's massif is the valley's biome, not the Trollshaws'.** The floor was `IMLADRIS` and every
> column outside it was the drawn country, so the massif the city is cut into - the crown from its walls out to
> `VALLEY_RIM` 96, and the whole sixty-block ring the drape shapes - read Trollshaws: their grass, their surface rules,
> their spawning, over ground `valley()` made and no column of the drawing answers for. The country out to the wandering
> ridge is the valley's now, and past it the drawing's, which is where the code already hands the ground back over
> `VALLEY_FALL`; the biome border is the crest, and a survey in from the Trollshaws stops there rather than at the
> wall. Not seen in a world; the compile is the whole of the check.
>
> **3 December 2026: the drape's pier rule - the path's mouth on the west face now leaves at its own level.** The owner
> photographed the end of the city's own path at 6589, 197, -3465 and asked whether the drape could keep the road flat
> instead of raising the pillar beside it. It can, and this is what it cost.
>
> **What the cut says.** The path is a 197 ledge behind the mouth: the whole row at z 270, from local x 3 at z 271 and
> x 4 at z 272. The cut closes the mouth with its own stone - 210 at x 0..2 for z 271, 211 at x 0..3 for z 272 - and the
> west face beside it climbs from 150 at z 250 to 260 at z 288. There is no notch in the wall's run at the mouth: the
> face is a staircase of eight-to-fifteen block risers, and the path runs behind the staircase rather than through a
> gap in it. So the pillar was not a wall spike; it was `join` reading 210 as `wall` and `mound` easing a 60-block cone
> down from it, 63 blocks of fill over ground at 147.
>
> **The rule, and why it has three tests.** `edgeLine` reads a column of the box's four faces as a pier when it stands
> `HEM_POST` 8 or more over the lowest edge column within `HEM_PIER` 4 blocks along the face's run, and over the
> build's own top within four columns inside it, and the opening it stands over is at or over that wall's line. A
> pier's line is the opening's own, and `join`'s `wall`, `tall`, `crest` and `mound` all read it. **Each test is a
> measurement:** the step alone fires on 52 of 1,309 edge columns, one notch per riser of the climbing west face; step
> and thinness on 45, because the south face is the city's own crown with its floor thirty blocks under it; all three
> on 26, drops of 8 to 14, one column each.
>
> **What it leaves at the mouth.** The two pier rows read 197, so the ring fills 50 and 49 blocks there instead of 63,
> and the row at -3463 reads 202. The mouth is a three-row shelf at the path's own level. The 210 and 211 stone is
> inside the footprint and is the cut's own, so it stays; the drape has only stopped filling over it, and a corridor
> through it is the road's. A re-dress takes the old fin down - at 197 the column stands 13 over its wall, which is
> `join`'s cut branch - so no regeneration is needed.
>
> **Not seen in a world:** the cut's tops and the rule repeated over them in `build/tmp/post.py`; no chunk made, no
> ground moved.
>
> **3 December 2026: the blend, measured face by face - the crown stands only on the east and south.** The question is
> what it will take to sit the city into the country, so the planted ground was read rather than reasoned about: one
> `ardaSample` transect down each face, eight blocks a step, `box 6291 -3620 6600 -3620 8` and its three siblings.
> What the ground stands at, by distance outside the wall:
>
> ```
>                              60 out  96 out  200 out  296 out
> east    (z -3550, wall 7131)   318     318      311      298
> south   (x  6900, wall -3352)  318     318      282      263
> west    (z -3620, wall 6587)   165     154      155      158
> north   (x  6800, wall -3736)  167     170      195      206
> ```
>
> The wall column itself is the vale's floor on the east, 142, and the cut's own crown on the south, 316. Beyond the
> vale's reach the drawn country is 248 east at 560 out, 294 south at 402, 158 west at 400 and 232 north at 464.
>
> **Re-read 5 December 2026, east and north only.** The east line now reads 322 at 16 out, 321 at 60, 318 at 96, 302
> at 200, 290 at 296, 258 at 380 and 246 at 560, against the table's 318, 318, 311, 298 and 248: the crown at 96 did
> not move, and the fall past it dropped about nine blocks because the east's half-plane is gone and columns within
> `WATER_REACH` of the northern river give way. The north line at x 6,800 crosses the stream now - water at 168 from
> 52 out - and reads 169 at 96, 200 at 200 and 207 at 296, so its 167 is the stream's surface and not ground. South
> and west were not re-read.
>
> **`giveWay` is the law of it.** It reads the distance to the drawn river from a field of the mask's river
> columns, seeded every four blocks over the vale's window and `WATER_REACH` 340 past it, and opens the rock over
> that run on `MOUTH_RUN`'s 320-block curve; the field carries the nearest channel's water level, so the ground comes
> down to that channel's own. Until 4 December it walked eight rays and looked only west of the valley's middle, so
> the east never opened - that half-plane is gone, and a face now gives way wherever drawn water is inside the 340.
> The arm runs 239 blocks from the west face's far corner and the stream 29 off the north face, both inside the walk,
> so those two bands are river bank from the wall out, and the east at z -3550 crowns because the drawn river there
> is further than 340 from it - the ground the east row above reads, not a closed side. **The vale's rock is
> therefore only where no water is in reach:** the east and the south at that line, the sides the drawn mountain
> already stands on, so the 21.5M blocks of rim the planting note counts are mostly not laid.
>
> **What is left to blend is four things, and three of them are small.**
>
> 1. **The hand-back.** The fall ends at a fixed 296 out and `smooth()` arrives there with zero slope, so the ground
>    lies level for thirty or forty blocks and then the drawing takes over at its own gradient: south reads 263 at
>    258, 274 and 290 out, then 285 by 354. A level ring all the way round, 296 out, is the join the eye will catch
>    first. What it takes: end the fall where it meets the drawn ground - while the drawing climbs to it, walk the
>    fall out until the two are the same height - or match the exit slope to the drawn country's own gradient read
>    thirty-two blocks further out. One function in `valley()`, no new numbers.
> 2. **The east crown.** Ninety-six blocks flat at 318 over a drawing at 287, then a thirty-two-block fall over two
>    hundred: a mesa, and the largest mass of invented rock left (about 37,000 columns). What it takes:
>    `min(crown, drawn + n)` - the crest follows the country, so the east is the drawn mountain with a thirty-one
>    block shoulder to the build's own edge, and the crown survives only where the drawing is under it. That is
>    option 3 in the ranking below, and the measurement is what makes it the answer.
> 3. **The drape's skirt, measured - the fill is not read off the vale's heights.** The ring is `Dressing` at
>    `DRAPE_REACH` 60: it caps the ground outside the wall at the cut's own top, plants the mountain's smoothstep
>    over it out to `HEM_REACH` 60, then cuts that line down to the nearest water's own level. Run over the planted
>    ground and the cut's edge columns, one block a column: **north**, the cut's edge is 286..318 across 546 wall
>    columns, 277 of them more than twenty-four over the ground outside; the fill it leaves, median over every
>    column at that distance, is 138 at the wall, 134 at 4 out, 118 at 8, 105 at 12, 94 at 16, 70 at 24, 45 at 32,
>    33 at 40, 17 at 48 and 0 by 60 - 17,483 columns and 1,009,555 blocks, deepest 156. It is 0 to 1 over the 269
>    columns where the vale's crown survives (x 6850..7131), so the plinth is the opened half of that face and not
>    the face. **West**, the edge is 144..318 over 384 columns, 301 of them more than twenty-four over their ground:
>    88, 80, 73, 68, 61, 51, 36, 20, 9 and 0 by the same steps - 19,188 columns and 797,100 blocks - with 396
>    columns in front of the water gate opened as the outflow instead (ground cut out to the water at 144) and
>    nothing filled there. **Both faces the fill takes the water:** 1,371 columns of the north stream go under it,
>    the fill standing up to 45 over a surface at 159, and 10 on the west, because the mountain is not exempt from
>    the river it is planted over. What it takes: where the ground outside stands more than `k` - twenty-four -
>    below the build's edge, stop capping the ring at the roofline and let the build's own wall be the cliff, with a
>    twelve to twenty-four block shoulder at its foot and the country beyond - which on the measured ground is 277
>    north wall columns and 301 west ones. The ring's join at the wall is unchanged.
> 4. **Shelves and talus on the fall.** One smooth ramp, 318 down to 263 on the south over two hundred (0.45 a
>    block at its middle), is what reads as a cut. Four-block steps with a talus at each foot - the Shire's terraced
>    skirt at city scale - cost no extra rock and break the contour. Option 4, and the only one that changes the
>    look without changing the height.
>
> **The zone, and what may be pinned inside it.** Everything above moves ground only inside **x 6291..7427 by
> z -4032..-3056**, the vale's own reach of 96 + 200, which is 4,464 chunks (x 393..464 by z -252..-191) - nearly
> four times the largest trim done so far. A world that already holds the city wants those chunks cut out for the
> new ground. A road pinned inside that rectangle is on ground these four items move, and a road pinned outside it
> is not: the arrival from the Last Bridge is in the south-west of it, so its last three hundred blocks are the
> segment to hold until the terrain is settled. Nothing outside the rectangle moves for any of them.
>
> **Not in question:** the floor at 142 inside the footprint stays (the build stands on it), and the drape's cap at
> the wall stays - the build's own edge is the join at nought blocks out on every face. What changes is only what
> the ground does between the wall and the drawn country.
>
> **Checked:** `ardaSample` on five transects and the four joins read off them; no source changed, so the compile
> gate was run rather than the ground. The ring's fill was then computed rather than inferred: a one-block
> `ardaSample -PprobeArgs="map 6527 -3796 7191 -3292 1 build/tmp/ring1.bin"` over the footprint and its sixty-block
> ring, the cut's own column tops read from the 222 pieces that touch local x < 192 or z < 192, and `Dressing.join`'s
> rule chain repeated over the two - `held`, `tall`, `mound`, the shore line to the nearest water's own level, the
> one-block lip and the fill. Not modelled, and named in `build/tmp/plinth.py`: `wander`, the country `bank` cut,
> the `stray`/`drain` pools and the `sloped` retest. **Not seen in a world:** no chunk has been made with the vale
> on, so the mesa, the bench and the plinth are arithmetic and the probe, not a view.

> **3 December 2026: the water gate is level with the shelf - measured, and nothing built on it.** The cut's west
> edge is open at local z 236..247 (world z -3500..-3489); its tops are world 144 at z -3504, 147 at -3488, 154 at
> -3512, 158 at -3480, 163 at -3528, 178 at -3536, 211 at -3464 and 239 at -3456 - a gap in a wall that climbs away
> from the doorway on both sides. Outside it the vale's ground is the floor, 142, out to 96 blocks, where the drawing
> is 176. The arm's water is 144 at the mouth. The only rise is the bank that holds it: one block over the water's
> level at its edge and one less for every block out over `BANK_REACH` 12, so 145 at the edge and 142 twelve out.
> **What that means for the way out:** it is a road, not a climb. A 1-in-4 bank over twelve blocks is carried by a
> road's own grade in six blocks of run, and `CUT_FILL` 4 lets the pass cut it. A stair here would be built to a fall
> the ground does not have. The steeper ground is on the flanks - 163 at z -3528, 211 at -3464 - which is where the
> west face's own read is.
> **How it is surveyed:** `/tmroad pin <shelf x z> <mouth x z> urban`, then `/tmroad build <minx> <minz> urban`. The
> pins are the owner's; no line is written here, because the gate is a place to walk out of rather than a route to
> hold in the code. `TOWNS` is empty, so nothing holds the road at the city's end.

> **3 December 2026: the staging plaza is held until it is sited again.** `Plaza.PLACED` is false, so the planted
> ground no longer answers a height for the disc, surfaces it or clears its wood - the shape is kept (`RADIUS` 13, a
> four-block rim, the hash floor) and comes back with the block he marks. The reason is the line rather than the
> disc: the road and plaza from Rivendell to Glóin's camp, and the camps and the goblin cave along it, were surveyed
> against the old city and are being redone together. **What he is walking:** the new road out of the west, its
> camps, and where the Company gathers before the walk out.

> **3 December 2026: the city's ground is planted for good at 6587, 142, -3736, and the passes of the old site are
> retired.** The fork's join to the build read as correct in the world, so `ArdaMap.PLANTED` is true again: the floor
> at 142 over the cut's **544 by 384** footprint, the massif at the crown for 96 blocks outside it, the vale past
> that, and the plaza at 6504, -3775. `CityCommands.rouse` and the `Dressing` job already tick and already read
> `planted()`, so a world made from here raises the bands and dresses the ring with no command - the city is
> automatic like the towns. **Off with it:** `BRANCH` (the course to the drawn Bruinen at 5054, -3086 was the old
> site's, and on it would have cut a 1,500-block canal), the dale built from that ford, and the shoulder box (the
> new cut fills the corner: 5,940 columns at local 176). **The valley's rectangle is now the cut's** - 272 west and
> 192 north from the corner, halves the same - where it was 277 and 256 for the 554 by 512 cut. **The arm keeps the
> join he approved:** `channelAt` no longer reads a drawn channel through `vale()`, which had pulled the arm to the
> floor (142 at the mouth, two under the lake) instead of `CHANNELS`' 150 to 144. `/tmtp rivendell` moves to the
> shelf outside the water gate, 6570, 146, -3497 - read off the mask, not walked, and it wants a walk. **Measured:**
> the massif stands at 318 on all four faces at 96 out, against 155/182/287/249 drawn there; the cut's own edge is
> at the crown on the east, north and south and at 258 on the west, so the rim is about 21.5M blocks of invented rock
> (163 deep west, 31 east) with a 200-block fall past it. **Re-measured the same day, and two of those faces do
> not have it:** `giveWay` opens the whole west band to the arm (199 at 11 blocks out, 156 at 60) and the whole
> north to the stream (167 at 16, 142 at 48), so the crown stands only on the east and south - the section at the
> top of this file is the measured account. The east half-plane that was the reason is gone since 4 December and
the east still crowns at z -3550 only because the drawn river there is out of reach; its fall past 96 has dropped
about nine blocks. **Not seen in a world:** the mask, the pieces and the arithmetic only;
> no chunk has been made with the vale on.

## The ground round the city: the options

The vale is now the default, and it is what a fresh world will show. It is not the only shape this site allows, and
the four faces are very different ground: at 96 blocks out the drawing stands at 155 west, 182 north, 287 east and
249 south, while the cut's own edge is at the crown on the east, north and south (local 176, world 318) and at 258 on
the west. So the west is the only face the vale is really *making*; on the east it fills 31 blocks over a mountain
that is nearly as tall as the city, and on the north it is a 136-block wall that continues the build's own.

1. **The vale, as planted (default).** Crown at 318 for 96 blocks, a 200-block fall, then the country. Reads as a
   cut city in a massif and is the only option that gives the city a floor to walk out onto at all. Costs about
   21.5M blocks of invented rock in the rim band, most of it west and north; the east's 31 blocks are the price of
   the crown staying level round the build. What to judge: whether the west flank's climb from the arm to the rim
   (the `giveWay` opening, `MOUTH_RUN` 320) reads as a valley or as a ramp.
2. **No rim: the drawn mountain is the massif.** Lay the floor only, and let the dressing's shoulder carry the
   country to the build's own edge over its 60 blocks. About a fifth of the rock, no invented summit, and the east
   needs nothing at all because the build's edge is already within 31 blocks of the drawing. What it costs is the
   floor's edge: outside the west wall the ground would be the drawn river valley (150-176) rather than a shelf, so
   the mouth opens onto the river and the city has no dry ground outside it except what the shoulder makes.
3. **A crest that follows the country.** Keep the floor and the fall, but take the rim at `min(crown, drawn + n)`:
   the crown where the drawing is under it (west 155, north 182) and the drawn mountain's own height where it is
   over it (east 287). One rule, about a third of the rock, and the east stops being a 31-block fill over a mountain
   that was already there. The risk is a rim that steps where the country does, which wants the noise the massif's
   ribs already carry.
4. **Shelves and talus on the fall.** The 200-block fall is a single smooth ramp, and a ramp that long is the thing
   the eye catches as a cut. Four-block steps with a talus at each foot - the Shire's terraced skirt at city scale -
   cost no extra rock and break the contour. Cheapest change to the look, and the one an underground site could use
   unchanged.
5. **The water gate.** No terrain change: a road and a stair from the west shelf up to the mouth, with the arm as the
   arrival. The shelf is already there in the vale's opening (ground 144-150 within 30 blocks of the water), and it
   is the one place a body can walk out of the city today. This is the step that makes the planted ground usable
   before any of 1-4 is chosen.

What the older builds taught, and what carries: the massif is the answer to a build whose own edge is at the crown
(Rivendell's is), a **shoulder** is the answer to a build standing over lower country (the Shire's village, twelve
blocks and a cone), a **terraced skirt** is the answer to a bank inside a footprint (the Shire's fields), and a
**revetment** is the answer to a face that must not be cut back. Nothing here wants the outward shoulder alone: the
cut's own edge is the wall, so the ground has to be brought *to* it, not away from it.

> **3 December 2026: the fork's head is moved into the river, so the arm comes out of the confluence.** Drawn
> first to leave the split at 6462, -3538, it began twenty-eight blocks clear of the river's own edge with a
> tongue of drawn bank between - the old course's 46-block clearance had taken the river's east bank with it. The
> head now stands at 6408, -3556, fifty-four west and eighteen north on the same bearing (the arm east of 6462 is
> unchanged), and its whole thirty-block band is inside the river's water. The level follows the ground the head
> stands on: 150 at the head, one block of fall per thirty-one of run, 144 at the mouth - 188 blocks of run and 6
> of fall. **Measured:** the arm's centre line is water all the way, a flood fill from the head reaches the mouth,
> and 76 cells changed, so the river and the arm are one body with no land between them. 186 chunks are cut out of
> `World Gen - Part Deux` for the junction to regenerate into. **Not seen in a world:** the mask's water and the
> code's arithmetic only.

> **3 December 2026: the stream on the north side is turned 32 blocks north.** It came down to the fork from the
> north-east and its water ran on the north face's own line from x 6587 to x 6870, one block off the west corner,
> leaving no ground there to shape. The reach is shifted 32 north in the mask - a translation of the drawing's own
> band, four cells of eight exactly - easing in from x 6480 to x 6560 so the confluence keeps its course. The
> south edge now stands 29 blocks off the face line across x 6587..6666 (32 within a cell) and 45 to 93 beyond
> x 6683; the face line is dry past x 6875 where it had water, and the band is unbroken from x 6440 to x 7090.
> The ground it moved onto is 2 to 10 blocks higher, so its level is still the drawing's and no carried channel
> was added. 1,182 chunks are cut out of `World Gen - Part Deux` for the reach to regenerate into. **Not seen in a
> world:** the clearance is the mask's; the bank pass's shaping of the new bank has not been looked at.

> **3 December 2026: the fork's arm is redrawn and carried to the lake at the build's own level.** The drawing
> had the arm meeting the front wall 42 blocks north of the doorway, so it is redrawn: 30 blocks wide at 6462,
> -3538 narrowing to 15 at 6586, -3497, with the old course - 46 blocks either side of (6466, -3556) to (6586,
> -3550) - taken out of the mask first. The water is **152 at the fork falling to 144 at the mouth**, the lake's
> own surface, carried in `ArdaMap.CHANNELS` rather than by the mask: the drawn ground climbs along that run from
> 153 to 175, and a level taken from the drawing would run the river uphill into the city. The bed is cut under
> that surface and the corridor beside it is graded against the water, which is the gorge the arm comes in by.
> The reach's chunks are cut out of `World Gen - Part Deux` (255 of them, two region files, backed up) so the
> ground makes itself again on load, and `/tmcity raw 142` puts the build back for the look. **Not seen in a
> world:** the mask and the arithmetic only - no gorge, bed or 144 has been looked at yet.

> **3 December 2026: the site is chosen, then re-anchored on the front of the build.** The owner read the
> water at **6587, 158, -3544** and set 318 as the most the build's crown may stand; the anchor is the middle
> of the build's **front face** - the west wall, the side the drawn river comes from - so the pin is **6587,
> 142, -3736**, 192 north of that block, and the city stands x 6587..7130 by z -3736..-3353 with its floor at
> 142, its front lake at 144 and its top at 318. **Why the front rather than the lake's middle:** the drawn
> fork at 6456, -3570 is 131 blocks west of the wall now, and was three blocks off it when the lake's middle
> was the anchor - the distance is the room the terrain work has to move in. `Pins.SOURCE` holds it,
> `ArdaMap.CITY_WEST`/`CITY_NORTH` and `PLANTED_FLOOR` follow it, and `PLANTED` stays false: none of the vale
> is laid and no terrain moved. The drawn ground under the footprint reads 159 to 283 (mean 211) - 14.50M
> blocks above 142, the ring thirty-two out at 219 mean and 284 worst - and the drawn river crosses the front
> face over z -3564..-3512 at 159 to 167, nine blocks north of the build's own mouth and 9 to 23 courses over
> the lake. Everything below describes the 584-piece cut and the old planting at 5200, 75, -3370, and is kept
> as history.

> **2 December 2026 (later): the shipped cut is rebuilt from the owner's own Amulet trim.** It is now 330 pieces,
> 544 wide by 384 deep by 177 tall, cut from the four ammolite blocks he put on the build's bottom corners of a
> converted 26.1.2 copy of the original world (`run/saves/Rivendell_Imladris`, x 560..1103, z -640..-257, y 17..193).
> The previous crop is at `run/rivendell_cropped/` (gitignored) and the 584-piece original at
> `run/rivendell_original/`. Every figure below describes the city as planted from the 584-piece cut: 554 by 512,
> bands from y 75 to a crown of 318. The new cut has not been raised in a world yet. Off the same pin it stands 5
> blocks west, 5 lower and 66 north of that old arrangement, its own floor is at local 2 - the river at the front
> entrance stands three courses on the cut's bottom (0..2, surface at 2) with nothing beneath, and the ground
> beside it opens at 3 - and its water outlet reaches the west face at local z 233..246; `docs/next-up.md`
> carries these as things to decide after a walk.

# Rivendell - the build, the mountain and the water

> **Rivendell is off while its site is re-scouted.** From 24 November 2026 the city's own ground - floor,
> massif, shoulder and branch - is not laid (`PLANTED = false` in `ArdaMap`), the assembly that generated the
> city at 5200, 75, -3370 is out of `TolkienStructureProvider.ASSEMBLIES`, and both pins (`rivendell` and
> `rivendell.stone`) are gone, so no new world raises it there. The passes that belong to the city read the same switch: the staging plaza is drawn only while `ArdaMap.planted()` is true, `CityCommands.rouse` refuses a pin a world still holds, and the city's standing stone is out of `Sites.STANDING`, and the vale no longer reaches the water either: `vale` answers the drawing and the dale run from the ford is not built, so no channel is pulled to the floor and no bank is graded to it. The cut itself - 584 pieces, 554 by 512, 244
> bands from y 75 to a crown of 318 - stays in the jar for the site that replaces it: the new pin goes on the
> block the lowest band stands on, and the city occupies that y to y + 243. A world that already holds the city
> keeps it; nothing in the mod lifts what is built.
>
> The campaign no longer lays the old square kit. A visit near the valley reads where `/tmcity` planted the
> city, stands the build's own marks in it, and leaves the Elves on the pinned ground until a city is there.

A state note, last written 2026-11-04. It records what the generator does now, what the map says, and
what is still open, so the next session does not have to rebuild that from the commit log.

## What the map says

- The reference map is `middleearth.jpeg` at the mod's root, 10000 x 5455. The area that matters is
  cropped to `docs/map-rivendell.jpg` (regenerated with `python -c` on the jpeg, box 3900,900..6100,2500).
- **Rivendell** sits in the foothills on the western side of the Misty Mountains, with the High Pass
  east of it and the Trollshaws west.
- **The Bruinen (Loudwater)** rises in the Misty Mountains **north of Rivendell**, flows south past the
  valley and then south-west to join the **Mitheithel (Hoarwell)**; the **Last Bridge** stands on the
  East-West Road down there. It is the named river, and the one the drawn river mask carries past the
  city.
- **The Ford** is just south-east of Rivendell, where the **Old Forest Road** crosses the Bruinen - a
  bridge over the river on the map's dotted road, not a shallow in a stream.
- **The stream that leaves Rivendell has no name on the map.** It is the valley's own branch: it comes
  out of Imladris and joins the Bruinen. Where the map shows a fork, the lower arm is this branch, which
  is why the branch runs east-south-east to the drawn river and not west to nowhere.

## The city

- Hand-built `Rivendell_Imladris`, raised from the pin on the cut's low corner **6587, 142, -3736**: 330
  pieces, 544 by 384 blocks (x 6587..7130, z -3736..-3353), four bands from **y 142** to a crown of **318**.
- **A player coming within 160 blocks of the pin raises the city.** The corner is planted on the pin and the cut is
  laid a piece every four ticks - a piece is a 48-cube, so no tick carries more than one - and the marker is the same
  one `/tmcity` writes, so the dressing pass, the road and the city's people find the city with no command typed. A
  city the world generated for itself, or one planted by hand, is left alone rather than laid twice.
- The build carries its **own water** - 263,668 `minecraft:water` blocks across 103 of its 330 pieces, not the
  none an earlier note claimed - which is the pool and channel inside the city. The ground round it is the
  generator's, so the two meet at the build's own mouth and the map does not get to choose where the city's
  water is.
- The cut it is planted from ships in the jar: 330 pieces under `data/tolkienmobs/structure/rivendell`, with
  `rivendell.parts` and `rivendell.npcs` beside them. The world's own folder is still read for a file the jar
  does not carry, so a re-cut can be dropped into a save without rebuilding the pack; nothing of the cut is
  read from beside the game directory.

## The world

- Arda is **384 blocks tall** (-64..319), the overworld's own height, so the city's crown at 318 stands
  one block under the sky (`d8faf61f`).
- `ArdaMap.liftTo(ceiling)` still exists for taller worlds: it raises the floor, the crown and the water
  together by whatever room the ceiling gives. At 384 it is **0**.

## The valley

- Floor **74**, and it is **544 by 502** centred on 4628, -3577: x 4356..4900, z -3828..-3326, which is
  four to five blocks *inside* the 554 by 512 footprint. Those columns are the pre-pin planting's and are
  kept as the shape that was measured, not as ground: no floor is generated any more (`PLANTED = false` since 24 November 2026),
  and with the city on the pin this profile sits 848 east and 463 south of where the city now stands. This is the shape the valley had at `82abe999`,
  and the one that reads as a straight wall: the rock stands at the **crown, 318**, from the floor's own
  edge outward, so the city is embedded in the mountain rather than set down beside it and there is no
  strip of ground between the two to be a seam. The build's base band is flush with its footprint on all
  four sides (measured from the 102 edge pieces), which is why a floor cut to the footprint and a shelf
  in front of it both left a gap.
- What changed it, and why it is back: `fef98351` made the climb start at the floor over
  `VALLEY_STEEP = 90`, which put a bank of terraces a hundred blocks from the city instead of a wall at
  its walls. The climb from the crown is restored and `VALLEY_STEEP` is gone.
- **The river's corridor is open again.** Within 24 blocks of the branch's own bent course the floor runs out
  and the climb fades back in (`smooth` of the distance over 24), so the water leaves the city between two
  slopes instead of through a notch in a wall. It was built in `1e3149f0`, softened in `c9d9f72f` and
  measured to the nearest point of the course in `3ac048cc`, then removed with the profile in `7ecabee0`;
  it is back beside the wall profile, which stays flush wherever the river does not run.
- The rim **stands at the crown from the first block outside the walls.** The floor is the build's own
  footprint (`VALLEY_HALF_X` 277, `VALLEY_HALF_Z` 256), so the rock begins where the build ends, holds the
  crown out to `VALLEY_RIM = 96` blocks past it - a square, not a ring, with `RIDGE_SWING` read at nothing -
  and then falls to the vale over `VALLEY_FALL = 200`. It used to hold the crown only out to 175, and then
  to stop the floor four blocks inside the walls, which left a strip of crown standing inside the build
  that read as a wall of its own at every face the build leaves open - the river's mouth and the spring.
- **The ground outside is dressed to the build once the last band is down.** The drape pass reads the
  cut's 330 templates rather than the world, takes the highest block of the build in each of the 544 by
  384 columns, and cuts or fills every column in a 32-block ring outside the footprint to its nearest
  wall column, easing back into the drawn country at the ring's edge. Water columns are left alone, so
  the mouth and the spring stay open. The outline is what decides the join, and it is not the crown:
  the west wall reads 82 at the outlet, 99 at z -3050, 141 at -3030 and 188 at -3010, so the ground
  beside the river comes down to the build's own roofline there instead of standing at 318 beside it.
- Past the massif's foot the country is blended toward the city's water level over `VALLEY_VALE = 900`
  blocks, settling back to the heightmap's 156-193 by **1,415** blocks out, so the foot itself stands on
  **74**, the city's own floor. It used to stand on 82, eight above the floor, which put the country's
  lowest ground higher than the water in the valley: a river could not leave, because the water in the
  floor was already below everything it had to reach.
- The north-east corner is plain floor now: the `shoulder()` shelf that stood rock at 318 inside the
  build's own empty gap is gone. It existed to fill a corner the mountain had cut, but a shelf at the
  crown inside the city is rock where the city has none, and with a lawn the mountain belongs a hundred
  blocks out.
- The mountain mask's ridge is sixteen blocks wide, and the vale's blend runs **after** the mask, so a
  lifted ridge cannot stand as a blade inside the valley (`51823803`).

- **The rock over a deck is the roofline.** The build's edge is not always a wall: over much of the east
  and west it is the floor's own tiles at 75, with nothing built above them, while the crown stands 243
  blocks higher over that deck inside the box. Reading the deck as the wall cut the ground outside down to
  75 and opened a trench round the city whose face was the mountain's own shape. A boundary column at or
  under `DECK_TOP = 76` now takes the ground inside the box as its height and is only ever filled, never
  cut: the mountain at a deck's back is the city's back wall.
## The water

**What ships now is the drawn arm, carried at the build's own level.**

- **The cut's water.** The 330 pieces carry **263,668** water blocks in **103** of them, and the front lake's
  surface stands at **144**, two over the **142** floor, under a crown of 318 (`ArdaMap.PLANTED_FLOOR`).
- **The mouth is on the west face, at 6586, -3497.** `CITY_WEST` is 6587, so the water leaves the build one
  block outside its own wall.
- **The arm is one entry in `ArdaMap.CHANNELS`:** `Channel.of(150, 31, 32, {6408, 6586}, {-3556, -3497})` -
  its head standing in the drawn Bruinen's own water at **6408, -3556**, where that water is **150**, a block of
  fall every **31** of run, and **144** at the mouth 188 blocks later; the reach is 32 for the corridor
  beside it. The arm is drawn in `rivers.png`, so nothing cuts it: what the code carries is its level, before the
  planting as well as after it.
- **The corridor is graded against the arm's water, not the hillside.** The drawn bank at the mouth has climbed
  to **176**, so a level taken from the drawing would run the branch uphill into the city; the ground beside the
  arm is graded to the channel instead, which is what opens the gorge the river comes in by.
- **`BRANCH` is off, and the old course is inert.** The switch's course is the old city's - it leaves the west
  wall at local z 303 and runs 1,500 blocks west to 5054, -3086, twelve wide with five left and seven right of
  the middle - so left on it would cut a canal across Eriador to a river this city is nowhere near.
- **The road's crossing is the raised ford.** `ford_6260_-3407` stands between banks at 6244 and 6276 on
  z -3407: thirty-one columns of water with the surface at **145** and a bed of 134 to 141, the shoal's walk a
  course under that surface at 144. `/tmroad build` stands the shipped pieces over it and draws the pillars to
  the bed; the approach is searched from 6586, -3465, one block off the west face.
- **The rules that do not move with the site.** A pool out in the ring is ground: a wet column that is not the
  channel is read down to the ground under it, and the cut begins at the water's surface. A drawn river
  answers before the massif and before the floor, so the branch meets the drawn water in open water rather
  than running into a wall of massif. Water at the build's edge standing more than `OUTLET_LIFT` **24** over
  the floor is a spring, and the ground outside it is banked to the water (`Sites.WATER_HANG` 12,
  `WATER_REACH` 160); the mouth's own water is **two** over the floor, so it reads as outflow and is left
  alone. The climb from drawn water to the crown is `mouthRise` over `MOUTH_RUN` **320**.

### Superseded: the old planting's water

Everything below this line was measured with the city at **5200, 75, -3370**, whose floor was **74** and whose
drawn Bruinen came nearest at **5054, -3086**. The rules in these bullets still ship - a pool is ground, a drawn
river answers first, a spring is banked - but every height, coordinate and distance is that planting's, and every bullet
that describes the branch's own cut, the ford at 5055 and 5006 on z -3075, or the vale's 74 is superseded
outright.

- **A pool out in the ring is ground.** The drape left every wet column alone, on the reading that water at
  the rim is the city's channel - but the channel is answered before that test, so every pool and spring basin
  out in the ring was skipped while the columns round it were cut and filled, leaving a pillar of ground
  standing wherever one puddle reached the top of a column. A wet column that is not the channel is now read
  down to the ground under it, and the cut begins at the water's surface so the pool goes with the ground.
- **The drawn Bruinen is nearest the city's mouth at 5054, -3086**, a hundred and forty-seven blocks west of the build's
  outlet and running north-south at about 101 degrees, read from the mask's own resolution: the river
  layer is baked again at **three blocks to the pixel** over x 4200..5400 by z -4100..-2900
  (`bruinen.png`), because a sixteen-block pixel cannot place a twelve-block channel. There are no river
  pixels on the city's own footprint.
- **A drawn river answers before the massif and before the floor**: the Bruinen cuts its own channel
  through both, so the branch meets it in open water instead of running into a wall of massif at 5005.
- **The branch leaves Rivendell on the west and runs round the valley to the Bruinen.** The city's 584
  pieces carry 302,049 water blocks over 40,321 columns; the water stands at **5200, -3067** with its
  surface at **82**, and the only water on the east edge is an aqueduct at y 239. The branch was built from
  5748, -2859, which carries no water of the build's at all. Both are world columns with the city on the
  pin; the legs below were measured from the old planting at 4352, -3833, so they shift with it by 848
  east and 463 south, while the drawn water at 4995, -3311 is the map's own and stays put. Its course is
  four legs - out west of the wall to 5120, south to z -2793, east below the city to 5800, and in to the
  drawn water at **4995, -3311**:
  **1,104 blocks** in all, twelve wide with 5 left and 7 right of the middle. The ground is the vale's
  **74** the whole way, so the river falls the eight blocks from the city's water at the wall and then
  arrives level with the drawn river. The massif gives way to the course over `MOUTH_RUN = 96` blocks of
  climb, and not at a grade: the ground leaves the water almost level, takes most of its height across the
  middle of the mouth and eases into the crown at the shelf's own width, so the bank and the cone are one
  curve and there is no line where either stops applying. Two grades were drawn first and each was wrong
  in its own way: six tenths never reaches the crown inside 390 blocks and laid the cone over the whole
  south flank (the walls stood at 255 and the peaks read two hundred blocks out), and six put the crown
  back within forty but left the rock at 240 four blocks from ground at 100, because the branch's own
  bank opened the ground at one and a fifth and the cone cut it at six - a seam two hundred blocks high,
  which is the wall the save showed at x 5196 just outside the west wall.
- **One face is still to open.** The massif gives way to the branch only where the branch runs: the drawn
  Bruinen's own banks, where it runs 96 blocks east of the walls with no branch beside it, still stand at
  the crown to the water's edge, because a drawn river's distance is only read out to **64** blocks and a
  cone cut off at 64 leaves the step it was cut to remove.
- **The spring has a way out, and the shoulder could never have given it one.** The spring's water reaches
  the east wall over x 5708..5753 by z -3058..-3017 - read off the save it tops at **239**, with a lower
  basin at 184 and steps between - and the shelf outside it stands at **115**, a hundred and twenty-four
  blocks under the water. The apron never saw any of that: `rim` drops a wet column from the datum and
  `side` leaves it exactly as it was, so the ground outside a water column kept whatever height it had.
  `Sites.waterline` reads the water instead of the ground: every column of the footprint's edge that
  carries water is an outlet, and where that water stands more than `WATER_HANG` **twelve** blocks over
  the first dry ground outside it, the ground is built up into a bank under it - a bed one block below the
  water, falling **one block in one** until it meets the ground, or at `WATER_REACH` 160. Nothing is cut
  and no wet column is touched. `/tmcity apron` runs it after the shoulder. The mouth does nothing at all,
  hanging eight blocks over the vale's 74, which the branch falls on its own; the spring gets one bank for
  each of its **thirty-two** edge columns at 239, eighty-seven to a hundred and six columns long and down
  to the shelf at 115 - three thousand and ninety-two columns, about two hundred thousand blocks of dirt.
- **The branch is cut again, at the new mouth.** `BRANCH` is on and the course runs from 5200, -3067 to
  the drawn Bruinen at 5054, -3086 - a hundred and forty-seven blocks, the city's water at 82 at the wall
  falling to the vale's 74 at the join - so the map cuts a twelve-wide channel through the massif and opens
  the rock along it on the same curve, over `MOUTH_RUN` blocks of climb from the middle of the channel. The spring at the rear, water at 239 over a floor
  at 74, still has no cut of its own.
- **The ford is a bridge, and the road onto it is graded.** The join itself is still water and banks, but
  the Bruinen at the city's mouth is no longer crossed on foot: `/tmroad build` stands the shipped
  `bridge_end` and `bridge_middle` pieces over the fifty columns between the bank markers at 5055 and 5006 on
  z -3075 and draws every pillar they carry down through the water to the bed. The approach out of the city
  is no longer painted along the span's line: it is searched over the live heightmap from the path's last
  block at 5200, 134, -3034, graded to a step a station and within twelve blocks of the ground, and rounded
  into eased corners, with only its last sixteen blocks held to z -3075 so it arrives on the abutment
  square. The far side leaves along that same line for thirty-two blocks.
- **The join's step is closed.** The branch falls from the city's water to the vale's 74 on its way out
  and the drawn Bruinen stands at 74 too, so the two meet at the same level; a step was possible while the
  branch was initialised under the floor.
- **The vale's own river.** The long west-running river is gone in favour of the south-east branch. If
  the fork should show both arms, the old course can come back beside the new one.
- **The drawn Bruinen's gorge** is a mask-width channel (16-32 blocks) cutting about 240 blocks of rock.
  Worth a look before deciding whether the massif should give way around it.
- **The 90-block climb** (`VALLEY_STEEP`) is the number that decides whether the mountain reads as a
  hillside meeting the walls or as a bowl: 45 is steeper, 150 gentler.

- **The spring is banked in, not drained out of the back.** Where a boundary column of the build carried
  water high over the floor - the spring's basin at 239, its lower pool at 143 - the drape left the ground
  outside alone entirely, and the water ran out of the wall and down the flank, cutting itself a false river
  behind the build with the ring's ground still being cut to the spring's roofline around it. Water at the
  edge more than `OUTLET_LIFT = 24` over the floor is now read as a spring held up in the build rather than
  its outflow: the outside ground is banked to the water's own surface and never cut, so the pool is held
  in. The city's own outflow, the branch eight blocks over the floor, is untouched and still runs out.
- **The river comes down from the city instead of falling off it.** The surface was read off the ground
  outright, and the ground under the outlet is the vale's 74 while the city's water stands at 82: the branch
  left the wall at 82, fell eight blocks at the first block of its course and ran level from there, which
  read as a waterfall at the city's own mouth. `BRUINEN_GRADE = 12` holds the fall to one block in twelve of
  run, so the surface leaves the city at 82 and meets the vale ninety-six blocks down the course; the channel
  and its walls follow the same level, because `mouthRise` and the bed are both read from it.
## How to look at it

- **The ring is sixty blocks deep.** `CityCommands.DRAPE_REACH` is **60**: the pass settles the ground that far
  out to the build's own outline before easing it to the drawn country, so the first block out is cut or filled
  to the wall and the ring meets the drawn country at its edge. The javadoc above the constant still argues
  thirty-two, which was the old branch's number - at sixty-four the ring reached past the river leaving the old
  west wall and the pass overwrote the water, thirty-two was where it stopped touching it - and the value is
  what ships.

- **The rock holds its line at the city's back.** `giveWay` walks a hundred blocks in eight directions looking
  for drawn water and brings the ground down to whatever it finds, which is what opens the massif into a valley
  round a river. Only water on the mouth's own side of the valley opens the massif, measured against the floor's
  middle: this city drains through its west face, and a river running past the other flank is no mouth of the
  city's, so that side stands at the crown until `VALLEY_FALL` hands it back to the drawn country.

    ./gradlew runClient
    /execute in tolkienmobs:arda run tp @s 6859 146 -3544   the city's middle, two over its deck
    /tp @s 6586 154 -3497                                   the mouth, over water at 144
    /tp @s 6408 160 -3556                                   the arm's head in the Bruinen, water at 150
    /tp @s 6260 155 -3407                                   the ford the road crosses, water at 145
    /tmcity origin        in creative, standing on the floor: plants the city
    /tmcity band 8        repeat; /tmcity summon does all of it in one word
    /tmcity goto

- **The mountain across the river is a bank, not a wall.** The ground beside drawn water climbs on `mouthRise`
  over `MOUTH_RUN` **320**, so no part of the climb is steeper than a block and a fifth, and `WATER_REACH` **340**
  is long enough that the walk for drawn water still passes the climb. Ninety-six, then a hundred and sixty, put
  the massif's flank at 319 within a hundred blocks of the water and took more than two blocks of height per
  block of run through the middle of the curve - the striped face the save showed closing the ford; the wider
  run is what spreads it into a bank.
- **The far bank was measured at the old site, and is superseded.** The knoll at 4963, 128, -3145 under its
  spruce, the drawn Bruinen at 74 running x 5013..5063 and the opposite bank at 5061, 75, -3136 belong to the
  planting at 5200, 75, -3370: the curve was measured against that ground, and none of it is a figure for this
  city.

## Commits behind this note (on main, none pushed)

`7a78a5ec` the lift, `994f905b` the river profile read downstream, `c2f994e7` the vale,
`e3482aa8` the heights visible to chunk threads, `d8faf61f` Arda back to 384, `7d35b2fb` the floor past
the walls, `51823803` the mask out of the vale and the floor on the build, `fef98351` the rim climbs,
`2bbdcad2` the sloping river beds, `177f117e` two blocks of water at the join, `3f920f09` the branch
meets the Bruinen.

## Verification

- `./gradlew compileJava` (with `-x createMinecraftArtifacts` while a dev client runs) exiting 0 is the
  bar. The agent does not playtest: heights are checked by mirroring the generator's arithmetic in a
  script, and anything only visible in game is named as unverified rather than claimed as tested.
