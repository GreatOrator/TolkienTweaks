# The country round Carn Dûm

Every place the Angmar reference sheet names, pinned to a block in Angmar's own cells and read for the ground
it would stand on. This is a **sourcing list**, not a plan of record: nothing here is built, seated or
teleported, and no ground has been walked.

The heights are `arda_ground`'s reading of the drawing and the drops are `arda_scout`'s, taken over squares of
32 blocks (one building), 160 (a district) and 224 (the castle's own footprint). The mountain column is the
mask the ground is lifted by; "water" is the drawing's river and lake over the 160-block square, not water in
a world.

## The country

A pass every 32 blocks over Angmar's cells - `x 3584..4607` by `z -8192..-6657` - gives **1,024 by 1,536
blocks**: ground **68 to 239**, mean 126 and median 114 over land, and **4.6% of it water**. It is the basin
the sheet draws:

- the **north** is a low plain, 77 to 100, the full width of the country: the castle's own ground;
- the **east** is the massif, climbing to 239: the tower, the two holds and the pines;
- the **west** is the river's lowlands, water at `x 3600..3800` with lakes from `z -7600` to `-7000` and
  ground 81 to 90: the marsh;
- the **south** is flat, 83 to 96, with the flattest 200-block square in the country at `3684,-6780` (83 to
  87, **four blocks of drop**) and the wettest 192-block square at `3680,-7040` (18 of 36 samples wet).

So the sheet's shape is really there - plain north, crag east, water west, flat south. What it does not have
is anything built in it.

## The nine places

| place | block | ground | drop 32 | drop 160 | drop 224 | mountain | from Carn Dûm |
|---|---|---|---|---|---|---|---|
| Carn Dûm | `4264, -8000` | 88 | 3 | 14 | 21 | 1 | - |
| Urugarth | `4200, -7820` | 107 | 7 | 27 | 37 | 6 | 191 |
| Himbar | `4470, -7980` | 89 | 5 | 17 | 26 | 5 | 207 |
| imlad Balchorth | `4190, -7458` | 171 | 9 | 40 | 59 | 134 | 547 |
| Gorthwail | `3720, -8050` | 86 | 9 | 26 | 40 | 0 | 546 |
| Barad Gularan | `4416, -7200` | 234 | 6 | 29 | 37 | 213 | 814 |
| Gath Wor | `4480, -7560` | 184 | 8 | 49 | 72 | 155 | 490 |
| Dan Gurch | `4400, -6900` | 165 | 8 | 50 | 70 | 82 | 1108 |
| Aughaire | `3650, -6900` | 85 | 1 | 4 | 4 | 0 | 1260 |

A rough plan, 32 blocks to a column and 64 to a row, the glyphs in the table above:

            x 3584                      4607
     -8160  ................................
     -8096  ................................
     -8032  ....5...........................
     -7968  .....................1.....3....
     -7904  ................................
     -7840  .....f.............2............
     -7776  ................................
     -7712  ................................
     -7648  ................................
     -7584  ............................7...
     -7520  ...l............................
     -7456  ..................4.............
     -7392  ................................
     -7328  ................................
     -7264  ................................
     -7200  ..........................6.....
     -7136  ................................
     -7072  ...v............................
     -7008  ..m.....r.......................
     -6944  ................................
     -6880  ..9...........g..........8......
     -6816  ...................e............
     -6752  ................................
     -6688  ................................

### 1. Carn Dûm

The crag and the castle on it, round towers at the corners. The build is in - `carn_dum_castle.nbt`, 169 by
113 by 145 - and `carndum` is planned as `ON_SURFACE` with the base buried 4; see `carn-dum-look.md`. The
ground is the plain at **88**. **Sourced:** the castle itself, the bridge over the crag's slot, the wight's barrow - the Downs' `ttmbarrow`, copied as `tolkienmobs:carndum/carn_wight_barrow`,
the Downs' own mound, since `carn_barrow` is the pack's `tombom` recoloured - and the camp of
pages 33-36 has its ground - **pad 1, 4,168, -7,912**, 130 from the pin, dry, five blocks over a 48-square, 97
from Urugarth, with `orcs/orc_hut` and `orcs/orc_tower` in a palisade yard. See "The camp" below. **Still
needed:** nothing but the walk.

### 2. Urugarth

A palisaded fort on the pass road below the castle, timber towers on a wall of rubble. The ground is the
plain's first rise at **107**, and it drops 7 over a building and 27 over a district - a knoll, which is what
a pass fort wants. **Sourced:** the gatehouse 56 wide with its 6-wide passage, wall runs of 18 that pair end
to end to the sheet's 24-32, a 19-wide corner tower, and the timber palisade for the stretches the stone does
not reach - the run of 16, its corner and a gate, all in Fangorn oak. **The interior** is
`carn_dum_barracks.nbt` and `carn_dum_storehouse.nbt`, in "The owner's six builds": the fort has its
barracks and its stores behind the wall.
At **191** from the castle it and Carn Dum are one approach.

**Laid out, 9 December 2026.** Nine pins, all read off the drawn ground. The north front sits on the shelf at
z -7,820 and runs west to east: corner bastion 4,120..4,137, wall run 4,138..4,155, gatehouse 4,156..4,211,
corner tower 4,212..4,230. The yard behind it holds the barracks at 4,130, -7,783 (41 by 32) and the stores at
4,185, -7,792 (16 by 16). East of the tower the palisade's run, gate and corner close a timber annex, x 4,231
to 4,270. Every pin is the piece's north-west corner at its own ground plus one, and every piece is seated on
its own ground rather than pinned flat: the front reads 103 to 109 under it, the barracks 108 to 115 and the
stores 110 to 114. The kit holds one run of each, so this is the front, the yard and the annex and not a closed
curtain. **Not seen in a world:** nothing raised.

**The curtain closes, 9 December 2026.** A pin names one spot for a template, so a wall line could only ever be
one front. `Pins.Spot` and `Pins.Line` now let a key stand at more than one spot, each with its own turn, and
`Sites.curtain` lays them, the single pin's own path unchanged. The spots are walked from a line rather than
listed run by run: a side is its two ends and a stride. Urugarth's west and east returns run south from
the front at x 4,114 and x 4,225 - the same 18-run turned a quarter, 6 wide by 18 deep - and the south line
closes them at z -7,750, with a corner at 4,114, -7,750 and another at 4,213, -7,750. There are **52 runs and 2
corners** in the line, each at the highest ground under its own footprint, so the curtain steps with the knoll:
91 at the front, 118 to 124 at the south end. The runs overlap by six, because 18 does not divide the sides.
**Both returns face out, 9 December 2026.** The west return was turned the same quarter as the east one, which put
the same long face inward on one side and outward on the other. It is now turned one quarter the other way:
`COUNTERCLOCKWISE_90` where the east side is `CLOCKWISE_90`, so the face that looks out of the east side looks out
of the west. Both are 6 wide by 18 deep either way, so no spot moved and nothing else in the curtain changed.
**Not seen in a world:** nothing raised, and which long face of the run is the outer one is still unconfirmed - this
makes the two sides mirror each other, which is right whichever face it is.

**Drawn:** `docs/images/carn-dum-urugarth.png`, from `tools/carn_urugarth_view.py`, reads every box out of the tables -
the nine pins from `Pins.SOURCE`, the 52 runs and 2 corners from `Pins.EXTRA`, each footprint out of its own `.nbt` -
and draws them at 3 pixels to the block on the drawn ground with the crag laid over it, with a cut west to east at
z -7,820 through the front and on into the crag. It shows what the table lays, and one thing the prose above does not:
the curtain's north end is at z -8,001, **181 blocks north of the front row**, so the west and east returns run that
far past the front before the south line closes them. The wall's own heights are right for its own ground - 91 at the
north end, 122 by the south line - so the line was measured where it stands; the front is what moved. **Not seen in a
world:** nothing raised. The blocks to judge it from are 4,156, 102, -7,868 (in the gate's passage, looking out),
4,104, 97, -7,900 (west of the west return), 4,200, 126, -7,718 (south of the south line, looking back over the fort)
and 4,292, 110, -7,820 (east, under the crag fin).


### 3. Himbar

The walled town on the northern plain, the road in at one gate and out at the other. Ground **89** - the
flattest of the three northern pins, 5 over a building and 17 over a district. **Sourced:** the gate piece for
the town wall, its run for the 8-10 line, four house types from 15 to 20 wide, a hall 35 wide and a well -
item 3 below; laid out at 20 to 30 houses this is the sheet's largest settlement. The wall line is the only
thing that has to hold a contour, and it drops only 17 across a district, so a skirt will do it.
**Planned, 9 December 2026:** `docs/carn-dum-himbar.md` is the town's plan on the drawn ground - the wall
line at 4,446..4,594 by -8,002..-7,888, the gate in the north wall, four house bands and 25 plots, the hall and
the well - and `docs/images/carn-dum-himbar.png` draws it with the crag laid over the drawing. Nothing is
pinned: the wall wants 29 runs and 4 corners against the kit's one of each, and 25 houses want a plot list
rather than a pin.


### 4. imlad Balchorth

Terraced houses in the valley under Barad Gularan - *imlad* is a narrow valley with steep sides, and the
ground is one: **171** with the mask lifting it 134. It drops **40 over a district**, so the town is stairs
and terraces, not a grid. **Sourced:** the Himbar kit, piece for piece, and the terrace's own wall, stair
and corner - `carn_terrace_wall.nbt`, `carn_terrace_stair.nbt` and `carn_terrace_corner.nbt`, in "The
terrace wall" below. 329 from Barad Gularan.

#### How it stands

The site is one flank of the valley, not its floor. From `x 4170` to `4222` and `z -7604` to `-7469` the drawn
ground climbs **140 to 172** in 135 blocks - near one in four, flattening at the head - and five terraces
carry it, six apart, each 52 long and 27 deep, stepping south:

| terrace | level | ground under it | what stands on it |
|---|---|---|---|
| 1 | 144 | 140 to 148 | the well and a hut, and the way in at the stair's foot |
| 2 | 150 | 144 to 155 | `carn_town_house_b` and a hut |
| 3 | 156 | 152 to 164 | `carn_town_house_a` and a hut |
| 4 | 162 | 158 to 166 | `carn_town_house_a` and a hut |
| 5 | 168 | 163 to 172 | `carn_town_hall`, its door to the pin |

The ladder is the ground's own: the five pads' medians are 144, 149, 157, 163 and 167, so every terrace lands
within four of the ground it replaces and the mean gap is 1.9. Six is the step because that is what the
flank gives over 27 deep; the wall's nine rows are then sunk three and show six, which is the sheet's own
figure, and the same 27 deep gives the run's 18 and the corner's 9 without a cut.

**The front of each terrace is three pieces** - a corner, the stair's seven, and two runs - so the 52 is not
a cutting: `carn_terrace_corner` for its nine, the stair through the gap, then 18 and 18. The ground falls
one to six along that front, which is why it is three pieces and not one: each is sunk to its own end's
ground, so the wall steps down the hill in courses rather than in a ramp. The west side of each terrace is
the corner's nine and one run.

**The stairs fall at the west end of every step**, four of them, 7 wide, climbing six. The flight is nine
long for a six step, so its top two treads are set into the terrace above - buried the way the wall's plinth
is - and the four line up in `x 4179..4186` from 144 to 168, so the town has one stair from its foot to its
head. Below the first wall the ground flattens to 141 and then to 129 by `z -7700`: that is the valley floor,
and the way in.

**The pin is a sixth step, and it is three, not six.** At `4190,-7458` the ground is **171**, three above the
hall's terrace, so it is a bank and a shelf rather than a wall - the site's own pin stands on it, and so does
the way up to Barad Gularan. South of it the ground climbs again, 183 by `z -7372` and 192 by `-7316`: that
is the crag's foot, where a terrace would be a cutting, so the town ends.

`docs/images/carn-dum-balchorth.png` draws it from `arda_ground` - the five rows from above and a cut at
`x 4206` - and `tools/carn_balchorth_view.py` makes that sheet. **Stood, 9 December 2026:** the five terraces are in `Sites.TERRACES` and raise when a player
comes within 64 blocks, piece by piece and at fixed heights. Each front is four pieces at x 4,170 (corner 9),
4,179 (stair 7), 4,186 and 4,204 (two runs of 18), on the row of its own level - z -7,604, -7,577, -7,550,
-7,523 and -7,496 - with the coping at the terrace's level, so a front's base is eight below it. The nine
buildings stand with their floor course on their terrace: the well at 4,190, -7,600 and a hut at 4,205; a
house_b at 4,188, -7,574 and a hut at 4,206; a house_a at 4,186, -7,547 and a hut at 4,208; a house_a at 4,186,
-7,520 and a hut at 4,208; the hall at 4,180, -7,493. **No terrain is cut:** the terraces are set at their
levels over ground that reads 140..145, 144..147, 152..155, 158..164 and 165..166 at the fronts, so a wall shows
three to six courses rather than six. If that reads buried, the next step is a cut of each 52 by 27 pad.
 **Not seen in a world:** nothing here is
placed or built, so whether the fronts read as terraces from below, and whether four flights up are enough
to walk 24, is the ground's to say.

### 5. Gorthwail

The hall on the north-west edge, above Fasach-Falroid's fields. Ground **86**, 9 over a building and 26 over a
district: a hall on a shelf. **Sourced:** the hall - `carn_town_hall`, 35 wide, which is the sheet's 30-40 -
and the palisade round it, a run of 16 that tiles with its corner and a gate, three runs a side. **Still
needed:** nothing but the yard, and that is ground.

### 6. Barad Gularan

The tower, drawn alone in the mountains, and the country agrees: **234 is the highest ground in Angmar**, with
the mask at 213. The 29 blocks it drops over a district are the shoulder falling away on every side, which is
what a tower on a crest should have. **Sourced:** `carn_dum_tower`, 23 by 71 by 23 - the piece nothing else
could stand in for. It is the one build on the sheet read from a kilometre.

**Pinned, 9 December 2026.** The drawn ground under the whole footprint was read before the pin was set: 23 by 23
at 4,416, -7,200 reads **227 to 235**, a mean of 230, and the highest column in it is 4,421, -7,200 at 235. The
named corner itself is 234, the number the table above has. The crest is a real one - the highest ground within 40
blocks is that same 235, and the shoulder falls 6 over 12 blocks and 29 over a district - so there is no higher
seat to move the tower to. The pin is **4,416, 235, -7,200**: the corner at the highest ground under it, so the
piece stands on the crest and not in the notch beside the corner.

The tower is not in `ON_THE_PIN`, so its own seat still measures the ground: a build with no doorway sinks by half
the drop under its footprint, which is (235 - 227) / 2 = **4**. The base course therefore lands at **231**, the
bottom four courses are set into the crest, the ground below the rest is filled with dirt up to 10 deep, and the
top course is at **301**. The pin names the corner and the height; the ground decides the last four blocks.

**Not seen in a world:** nothing raised. The blocks to judge it from are 4,416, 223, -7,150 (60 south, head on),
4,360, 225, -7,200 (56 west, on the shoulder) and 4,470, 225, -7,250 (south-east, three quarters).

### 7. Gath Wor

A hold cut into the north-east crags. Ground **184**, mask 155, and **49 over a district against 8 over a
building**: the mouth is level and the ground falls away from it, which is the shape a gate cut into a slope
wants. **Sourced:** the hold mouth - `carn_hold_mouth.nbt`, 34 by 19 by 30, a rock face with a six-wide gate
and a yard 27 deep behind it, drawn by `tools/carn_hold_mouth.py` rather than cut from a save. **Still
needed:** the ground under it, which is the hill the face is set into - the piece carries the mouth and the
yard, and the slope outside it is the drawing's.

**Pinned, 9 December 2026.** The drawn ground at 4,480, -7,560 is **184**. It is level across the face - 182 to 186
from the west end to the east - and it does the two things the gate needs: it **rises south** to 190 by the yard's
back and **falls north** to 181 by -7,584. So the face looks north, down the fall, and the yard is dug into the rise
behind it. The pin is **4,480, 186, -7,560**: the piece's north-west corner at **186**, which is the drawn ground
under the gate itself, at 4,496, -7,560, and not the 184 at the corner's own column - the gate is where the face
meets the slope, so the gate is the height that matters.

The gate is at x 14..19 of the face, so in the world it is **4,494..4,499 by -7,560..-7,558**, and the yard runs
south to -7,531. The piece is seated by its gate, not by its highest column: `DOORWAYS` gets
`new Seat(0, 8, 16, 0, 0, NORTH)`, so the sill is laid level with the ground a player walks up to it on and the
piece sinks by what the rise asks for, up to that cap of 8. The footprint reads 184 to 194 and the gate's column 187,
so the sink is 8, so the base course lands at **186** - the gate's own surface block - with the rock face standing
proud of the level ground in front of it.

It is in `SELF_DRESSED`, because the hill above the mouth is the drawing's and not the build's: nothing is swept off
it, no stone is stood at the gate and nobody is put in the yard. **Not seen in a world:** nothing raised. The blocks
to judge it from are 4,496, 182, -7,585 (25 north, head on), 4,496, 175, -7,600 (40 north, from below the rise),
4,460, 185, -7,545 (west of the face, three quarters) and 4,500, 195, -7,520 (on the hill behind, looking down).

**Drawn:** `docs/images/carn-dum-holds.png`, from `tools/carn_hold_view.py`, shows both holds on their drawn
ground at 6 pixels to the block, 44 blocks either way: the box, the rock face, the gate and the yard, a contour
every two blocks and a heavy one every six, an arrow out of each gate down the fall, and the blocks to stand on.

### 8. Dan Gurch

The second hold, in the south-east: ground **165**, mask 82, **50 over a district against 8 over a building**
- the same shape as Gath Wor, and **the same piece twice** is the honest answer to sourcing it:
`carn_hold_mouth.nbt` serves this mouth as it serves that one, turned to face its own slope, so the two holds
are one piece of stonework and two hills.

**Pinned, 9 December 2026.** The drawn ground at 4,400, -6,900 is **165**, and it falls the other way from Gath
Wor's: it drops **south** to 161 by -6,876 and 156 by -6,865, and rises **north** to 170 by -6,924. Level east to
west - 165 at 24 blocks either side - so there is one way to face, and it is south. The piece is turned
`CLOCKWISE_180`, which turns the face to the south edge of its box and leaves the gate at the same six columns of it;
the yard then digs north into the rise.

Because Gath Wor's pin already holds this key, Dan Gurch is a spot in `Pins.EXTRA` and not a second pin - one key
holds one pin. A turned piece cannot go through the pin path either, so the curtain seats it, the same seat Gath Wor
has: a spot whose build knows its own door is laid by that door, with the seat's column turned with the piece. Under
the half turn the gate's column at x 16, z 0 becomes x 17, z 29 of the box, so the sill is measured in the world at
**4,401, -6,900** - the named block - and the base course comes down on whatever ground is there. On the drawing that
reads 164 to 172 with the gate at 165, so the seat asks for 8, takes its cap of 8, and the base lands at 164; in a
world it lands wherever that column's ground is.

The spot itself is **4,384, 172, -6,929**. The 172 is the drawn ground at the corner and is only a marker - the block
the pass measures its reach to - because the seat, not the table, decides the height. **Not seen in a world:** nothing
raised. The blocks to judge it from are 4,400, 162, -6,880 (20 south, head on), 4,400, 158, -6,865 (35 south, from
below the fall), 4,360, 161, -6,880 (south-west, three quarters) and 4,400, 175, -6,935 (on the hill above, looking
down into the yard).

**Drawn:** `docs/images/carn-dum-holds.png`, from `tools/carn_hold_view.py`, shows both holds on their drawn
ground at 6 pixels to the block, 44 blocks either way: the box, the rock face, the gate and the yard, a contour
every two blocks and a heavy one every six, an arrow out of each gate down the fall, and the blocks to stand on.
### 9. Aughaire

The village in the south-west, between the fields and the marsh: ground **85**, **1 over a building and 4 over
a district** - the flattest pin in the country. **Sourced:** the farm, the watchtower standing in for a house
and `carn_town_house_b` for the chief's hall. **The house** is `carn_dum_house.nbt`: its walls 13 by 15
and its box 19 by 21 across the roof and porch, 23 courses of wall above the floor - the sheet's 8-12, at
the upper end, and the only piece here built for a village.

**Stood, 9 December 2026.** The drawn ground is the flattest of the nine: **85 across 65 blocks of the pin**, and 84
only at the south-west corner of that square - a relief of 1, so the village needs no pad and every piece stands on
the same course. It is a village and not one piece, so it is **seven plots and no pin**: `Sites.PLOTS` lays it the way
it lays Himbar, one green at 85 between two rows, the ground under each piece read and the dip filled with dirt.

| piece | size | where |
|---|---|---|
| the farm | 16 by 28 | 3,600, -6,936, standing back to the west |
| the chief's hall | 15 by 20 | 3,628, -6,930, heading the north row |
| house | 19 by 21 | 3,648, -6,931 and 3,672, -6,931 in the north row |
| house | 19 by 21 | 3,640, -6,890 and 3,664, -6,890 in the south row |
| the watchtower | 12 by 13 | 3,692, -6,886, at the east entry |

The whole village is **x 3,600..3,703 by z -6,936..-6,870**, 104 by 67, and the seven pieces are **10,037 blocks**.
The green is x 3,620..3,720 by z -6,910..-6,892 and nothing stands in it: `tools/carn_aughaire.py` writes the list and
refuses it if two bodies meet or one stands in the green, so the drawing and the build cannot drift apart.

This is the ninth and last of the places on the sheet. **Not seen in a world:** nothing raised. The blocks to judge it
from are 3,650, 86, -6,901 (on the green, looking west along the rows), 3,700, 86, -6,890 (by the watchtower at the
east entry), 3,620, 85, -6,915 (the north-west corner of the green, looking south-east over the whole village) and
3,655, 85, -6,855 (south of the village, outside it, looking north).

**Drawn:** `docs/images/carn-dum-aughaire.png`, from `tools/carn_aughaire_view.py`, shows the village at 6 pixels to
the block: the green, the seven plots with their 2-block yards and the pieces' own rectangles, the way in from the
east past the watchtower, and a cut west to east through the green at z -6,901, which reads 85 the whole way with
one course of step up from the west field.

## The country between them

| country | block | ground | drop 32 | drop 160 | drop 224 | mountain | from Carn Dûm |
|---|---|---|---|---|---|---|---|
| Fasach-Falroid | `3760, -7860` | 113 | 7 | 38 | 49 | 0 | 523 |
| Fasach-Larran | `3700, -7500` | 107 | 2 | 17 | 26 | 0 | 754 |
| Malenhad | `3648, -7040` | 83 | 3 | 6 | 10 | 0 | 1141 |
| Nân Vaithen | `3700, -7100` | 81 | 2 | 12 | 15 | 0 | 1062 |
| Ram Duach | `3840, -7020` | 94 | 8 | 34 | 43 | 6 | 1068 |
| Gorochlad | `4050, -6900` | 124 | 16 | 60 | 74 | 40 | 1121 |
| Maechad | `4200, -6800` | 130 | 8 | 44 | 67 | 31 | 1202 |

**Fasach-Falroid** and **Fasach-Larran** are the sheet's farmland: Falroid on the west rise at **113** (7 over
a building, 38 over a district), Larran lower and by the water at **107** (2 and 17, with 8% of the district
drawn as water and the river 68 away). **Sourced:** one farmhouse - `carn_dum_farmhouse`, with its own field -
and the barn for them, `carn_barn.nbt`, 19 by 17 across and 18 high. **Grown:** the fields themselves, at
generation - `angmar_fields` lays worked fields of 9 to 14 blocks inside both belts, one to a chunk, furrowed
and bounded in hedge and drystone, standing on filled ground where the ground steps, and refused where the
ground moves more than two blocks across the whole field.

**Sited:** the four Fasach pieces have pads, read off both belts with `arda_scout` - the flattest dry square
in the belt that holds each piece's footprint. Falroid rolls 96 to 122, so its steading sits on the knoll's
north-west shoulder, where the best 20-square is level within 1; Larran is flat from end to end at 99 to 109,
so its two yards sit 61 apart on the plain:

| steading | piece | block | ground |
|---|---|---|---|
| Falroid, the first | `carn_dum_farmhouse`, 20 by 20 | `3738, -7870` | 115 to 116, drop 1 |
| Larran, its second farmhouse | `carn_dum_farmhouse_2`, 18 by 19 | `3689, -7519` | 106 to 107, drop 1 |
| Larran, the second steading | `carn_dum_farmhouse_3`, 16 by 9 | `3652, -7462` | 102 to 104, drop 2 |
| the same yard | `carn_dum_barn_2`, 26 by 15 | `3678, -7458` | 104 to 105, drop 1 |
| Falroid, the same yard | `carn_barn`, 19 by 17 | `3761, -7837` | 112 to 114, drop 2 |

None of the four is wet, the river runs 232 from Falroid's and 64 from the second farmhouse, and none is
nearer than 60 to another holding: the cottage and the small barn stand 26 apart in one yard whose ground
steps 2 between them, and the second farmhouse is 61 south of that yard.
`docs/images/carn-dum-fasach-pads.png` draws both belts with the four footprints on them.

**The barn has the fifth.** It stands in Falroid's own yard at `3761, -7837`, 19 by 17 on ground 112 to
114, dropping 2 under it - 40 from the farmhouse it serves, dry, 199 from the river and inside the belt
with room to spare. A barn is not a holding, so it keeps the steading's yard where the four holdings
keep 60 from each other.

**The fields keep off the pads.** A field is one chunk's work - 9 to 14 by 7 to 14 inside the
chunk's own 14-square interior - and a pad is 16 to 26 across, so the generator can lay one
over every one of the five. `tools/carn_field_clearance.py` reads the pads through
`tools/arda_holds.py`, which the pads sheet reads too, and the field's sizes out of
`FieldFeature`, and weights a draw as the generator draws it - a width, a depth, then a
corner: 89.7% of the draws over Falroid's farmhouse would touch its 20 square, 336 of its
rectangles lying wholly on it; 69.9% of the second farmhouse's; 90.4% of the cottage's, 99
of its 144 blocks at worst; 94.8% of Larran's barn's; and 90.9% of Falroid's barn's.
Nothing in the generator refused them: a pad is level to within two blocks, which is the
whole of the relief a field allows, its grass is bare ground, and both belts hold them.

**So the field is what refuses.** `ArdaHolds` carries the five pads as the rectangles the pads
sheet draws them, and `FieldFeature` returns before it reads any ground if the rectangle it
has drawn touches one: a pad is refused the way a slope is, and the belt loses the field of
the chunk the pad reaches. The raise cannot do the job instead - the cut inside a footprint
starts at the piece's floor, so a furrow under a floor is only buried, and the ring round a
build only takes what stands over its roofline, which a furrow or a hedge one course high is
not. A field's rim may still stand at a pad's edge and no closer, and that is the yard's
hedge: a steading in a field belt is what the sheet draws, not a farm with its fields fenced
away from it. **Seen in a world, in a throwaway:** the pads do refuse, and the belts grow round them. A dev
server was run on a world of its own generated from this build - `build/tmp/fieldcheck`, commands over RCON
in `tolkienmobs:arda` - and ten pad-free chunks of the two belts, chosen as the flattest over the 14-square a
field can occupy (`build/tmp/field_flat.py`), carried **280 field blocks between them and none inside a pad**;
three of the ten grew a field, the other seven being the belts’ own slopes refusing rather than a pad. A
temporary log at `FieldFeature`'s pad test caught **nine refusals, one to three at every pad** - 1 for the
1 for the cottage, 3 for Larran's barn and 3 for Falroid's barn - each a draw whose rectangle touched the pad.
Each pad's own chunks then read zero in the strips beside the pad as well, which is a field refused whole
rather than one laid beside the piece. The harness is scratch: `build/tmp/field_check.py` starts the server,
loads the chunks and counts, `build/tmp/field_log.py` adds the one log line at the refusal, and it came out
again with the source left byte-identical, so nothing in the shipped generator changed for the check.
**Not seen:** the share of either belt left unfurrowed round the five is still arithmetic on the generator's
numbers - nine refusals are not 89.7% - and no field has been watched being laid from the ground.

**Malenhad** is the marsh and **Nân Vaithen** the water inside it: Malenhad at **83** with 40% of a district
square drawn as water, Nân Vaithen at **81** on the one block found here that the drawing marks as a river
column (46% of its district). Both are one fen, and it is the country's own ground now: `ArdaDistricts` draws
a single 181 by 161 rectangle over the two pins - the drawing is flat there, 79 to 85 across all of it -
`ArdaBiomeSource` answers the `malenhad` biome inside that rectangle, and that biome is the fen: marsh pools
dug two to a chunk into the flat, reeds and marsh grass at the water, mud and dead bush on the bank, stumps
and clay in the bed, under Angmar's fog and Angmar's spawning. **Not seen in a world:** the pools are dug at
generation rather than drawn, so how much of the district comes out under water is unmeasured - the sheet says
40%, the pools decide.

**Ram Duach** lands on the escarpment above the marsh at **94**, with 34 blocks of relief over a district -
the nearest thing the country has to the sheet's long ridge. The sheet draws that ridge across the south-west,
and that corner is flat: 13 blocks of relief over 160 at `3840,-6812`. The only 70-block crest in the south is
the south-east massif at `4256,-6972`, which is already the tower's and Dan Gurch's country. **Needs:** either
this escarpment as the ridge, or a crest drawn into the masks.

**Gorochlad** and **Maechad** are pine belts on the slopes: **124** with mask 40 and **130** with mask 31,
dropping 60 and 44 over a district. **Grown:** both, at generation - `angmar_pines` places the mod's own pine
six to a chunk inside a 121-block rectangle over each pin and nowhere else in Angmar. The two belts read 105
to 149 and 116 to 147 of ground, which is the slope they are drawn on; the tree is `tree/pine`, a spruce trunk
under `leaves_pine`, so the belt is needles rather than spruce boughs.

## Where the sheet and the country disagree

Three pins are not where the drawing puts them, because the ground is not there - each is a choice made on the
heights, and each can be overruled:

- **The marsh** is drawn centre-south and the country's water is the western lowlands. Malenhad's pin is about
  370 west of the drawn label (the label, read off the sheet by proportion, is roughly `4014,-7178`), and Nân
  Vaithen with it. Drowning the drawn spot instead would mean the new marsh job working on dry ground at 140.
- **Ram Duach's corner** is flat, as above: the ridge is on the escarpment, or it is drawn.
- The **pines** stand on a vanilla spruce trunk under the mod's `leaves_pine` - `tree/pine` - which is what a
  pine is in the base game: needles on spruce. No pine log is being added for them, by the owner's call and
  for good reason, since spruce is the trunk vanilla's own pine is built on.

Two more labels are read off the sheet and not pinned: **Rhudaur**, running north-south between Carn Dûm and
Himbar - a country's name on Angmar's own ground, so it is more likely the pass than a place - and **Angmar**
itself, on the banner. The lettering is small and the spellings here are as read from it.

## Walking it

The country is a kilometre and a half across. From the castle: Urugarth 191, Himbar 207, Gath Wor 490,
Fasach-Falroid 523, Gorthwail 546, imlad Balchorth 547, Fasach-Larran 754, Barad Gularan 814, Nân Vaithen
1062, Ram Duach 1068, Dan Gurch 1108, Gorochlad 1121, Malenhad 1141, Maechad 1202, Aughaire 1260. Nothing
connects them: the roads in `Roads.NETWORK` are elsewhere in the world, and the sheet's roads are its own
drawing.

## What is sourced, and what is still needed

**In `carndum/` and ready to stand:** the landmark tower; the hold mouth, which serves Gath Wor and Dan Gurch;
the gate, wall run, wall corner and corner tower for Urugarth; the palisade's run, corner and gate; five
pieces of town; the two village pieces and the barrow; the farmhouse; the barn; and the owner's six
builds - Aughaire's house, Larran's second farmhouse, Urugarth's barracks and storehouse, the second
steading's cottage and barn, and the terrace's wall, stair and corner - thirty files, every one in Carn Dum's
own stone and Fangorn oak, drawn on `docs/images/carn-dum-wall-kit.png`,
`docs/images/carn-dum-hold-mouth.png`, `docs/images/carn-dum-palisade.png`,
`docs/images/carn-dum-town-kit.png`, `docs/images/carn-dum-barn.png` and `docs/images/carn-dum-additions.png`
and `docs/images/carn-dum-terrace.png`. `tools/carn_wall_kit.py`, `tools/carn_hold_mouth.py`,
`tools/carn_palisade.py`, `tools/carn_town_kit.py`, `tools/carn_barn.py`, `tools/carn_dum_builds.py` and
`tools/carn_terrace.py` make them and read each file back. None has been stood in a world.

**Sourced, and this list is now empty of art:** `carndum/carn_terrace_wall.nbt`, `carn_terrace_stair.nbt` and
`carn_terrace_corner.nbt` - the wall nine courses high so one piece holds any step from four to nine, the
stair beside it 5 wide to walk, and the corner that turns an edge through a right angle without cutting a run.
**The wall run will not serve as one** - it is a curtain wall with a gallery through it and a broken top - and
the reason is in "The terrace wall" below, with the drawn ground that sized the pieces.

The other four asks that stood here - a house 8-12 wide for Aughaire, Fasach-Larran's second farmhouse,
Urugarth's interior and the second farmstead - are answered by the owner's six builds; see below.

In the pack already, needing no new art: the castle; `orcs/` for the camps (tent, hut, hall, hall_2, farm,
butcher, lava pit, ram, tower), of which the tent, hut, halls, farm and tower are the pieces swapped for the
town and village kits and the rest are still in vanilla stone; `key_structures/shelter_cave` for a hold out of
a hillside; `gundabad_gate_*` if a gate has to be improvised; and the Angmar materials - mountain and iron
stone, fangornoak, deadwood, pine leaves, brambles, moss patch, living roots.

The land comes before most of it: the marsh is the only one of these that no existing tool can do, and without
it the west stays a plain with standing water drawn on a picture.

## The town and village kits, and how they were swapped

`tools/carn_town_kit.py` reads each of the pieces above out of the pack's own `structure/` folder, swaps its
palette by material and writes the copy into `carndum/`: vanilla stone to Angmar's mountain stone, cobblestone
to cobbled mountain stone, stone brick to iron stone brick with its cracked, chiseled and cut courses, bricks
to dark stone brick, smooth sandstone and quartz to smooth mountain stone, andesite to mountain stone, and
every oak and spruce piece - logs, planks, stairs, slabs, fences, gates, doors, trapdoors, buttons, plates,
ladders - to Fangorn oak, with iron bars to morguliron and wall torches to the mod's own. Every target name is
read out of `TolkienBlocks` first, so a block the pack does not have is dropped rather than written. What is
left alone is the ground and the crops, and the dressing an orc would keep: wool, chests, barrels, crafting
tables, furnaces, torches, glass, bone and skulls - red wool reads as a banner in Angmar as well as it did
where it came from. The pieces' authors left hobbit dressing in them, though, and none of it has crossed over.
Bookshelves, hoppers, a piston and a trapped chest fill a whole cell, so they became barrels, planks and a
plain chest rather than holes in a wall; the garden flowers, potted plants, signs, cake, beds, lily pads,
redstone and its levers, the loom and the carpets stood in open air and are gone, leaving the stone behind
them; and the thirteen player heads in the farmhouse are skulls now. No piece carries text from the world it
came out of. `docs/images/carn-dum-town-kit.png` draws all nine of them. **Not seen in a world:** none of the
nine has been stood on ground.

## The barn

`tools/carn_barn.py` takes the owner's own upload - `carndum/carn_barn.nbt` is both the source and the result
- and files it trimmed and swapped: **19 by 18 by 17, 1,880 blocks**, the plinth at course 0 and the ridge at
17. It is a cobbled plinth, a ground floor open between its posts for carts and stock, an aisle roof either
side of the nave, a plank floor at course 5, a loft over it with its hay, and a gable to the top. The sections
read where an isometric of something this deep does not, so `docs/images/carn-dum-barn.png` draws a long
section, the gable and the loft plan.

The upload was 29 wide: the barn is 19 of that, and the other ten are the builder's hay hoist - a post and a
line of beams run out past the west wall with four hooks on it. The trim keeps x 5 to 23, which drops 57
cells, and the two hooks still standing in the gable go with them, because a hook with no line on it is
nothing.

The swap is the kits' own: oak, spruce and dark oak - planks, logs, stairs, slabs, fences, gates, trapdoors
and buttons - go to Fangorn oak, stone, andesite and **diorite** to mountain stone, polished andesite to its
smooth cut, cobblestone to cobbled mountain stone, stone brick and chiseled stone brick to iron stone brick,
iron bars to morguliron, the wall torches to the mod's own and the hoppers to store barrels. Hay and the four
glowstone in the loft are left as they stand.

Nothing else had to come out this time: the upload carries no barriers, no yard grass or flowers, no carpets
and no lamp posts, so the four rules that emptied the first barn have nothing to do here. **Not seen in a
world:** nothing placed, so whether the aisle roofs and the raised floor read from the yard is the first
placement's to say.

## The palisade

Nothing in the pack is a palisade, so `tools/carn_palisade.py` draws one out of the mod's own fence, log and
wall blocks rather than cutting it out of a save. Three pieces, sized so that a line of them closes round
Gorthwail's 35-wide hall in three runs a side:

- `carn_palisade_run.nbt`, 16 by 6 by 2 - a bank of `cobbled_mountain_stone`, two courses of `log_fangornoak`
  stakes on the outer face with the top sawn to two heights and capped in `slab_fangornoak`, a
  `planks_fangornoak` walkway behind them and a `fence_fangornoak` rail on it.
- `carn_palisade_corner.nbt`, 8 by 6 by 8 - the first half of the run turned through a right angle and joined
  to itself, the way the stone wall's corner was cut.
- `carn_palisade_gate.nbt`, 16 by 6 by 2 - the run with a two-wide opening, `fence_gate_fangornoak` leaves,
  stakes either side capped in `wall_mountain_stone`, a plank lintel over the gap and a
  `wall_torch_fangornoak` on each post facing into the yard.

The run's two ends are drawn as if the wall goes on - the stakes keep their serration, the rail keeps its arms
- so a line of them reads as one wall rather than a row of panels, and the gate piece is the run with its
middle taken out, so it joins a run at either side. Every block name is checked against `TolkienBlocks` before
anything is written, and each file is read back cell for cell. `docs/images/carn-dum-palisade.png` draws all
three. **Not seen in a world:** the pieces have not been stood, so how the corners close at a yard's real
angle is unmeasured.

## Fields, pines and the marsh

The three jobs the sheet calls ground - the two Fasachs' fields, the pine belts above them and the marsh at
Malenhad - are grown rather than cut, because none of them is a piece that could be taken out of a save.
Angmar is one country, half a kilometre to a cell, and none of the three is that big, so each is a rectangle
over the drawing first: `ArdaDistricts` holds five, two field belts, two pine belts and the one fen, round the
pins this sheet was read at. `tools/arda_districts.py` reads those rectangles straight out of the Java and
answers the ground under each from the masks, so the numbers in this section and the code cannot drift apart.

- **The fields** are `FieldFeature`, placed as `angmar_fields`: a rectangle of 9 to 14 by 7 to 14 kept inside
  the chunk it landed in, with a margin at the edge, its top turned to furrows - every third column the ridge
  the plough turned up, the rows between them wheat or beetroot, the pair the farmhouse already carries - its
  rim planted in runs of six, a fangorn oak hedge and then a drystone wall of cobbled mountain stone, with a
  three-wide gap for the gate. Where the ground steps a block or two under it the step is filled with dirt, so
  no furrow is laid over air. It is refused on ground that moves more than two blocks, so a rolling belt comes
  out as fields on the flats with the slopes between them left to the broom, which is what the two Fasachs
  are: Larran is flat from end to end at 99 to 109, and Falroid rolls 96 to 122. It is refused
  the five steadings' pads too - `ArdaHolds` - so no field is laid across a piece's ground
  ("The fields keep off the pads" above).
- **The pine belts** are the mod's own pine, placed as `angmar_pines` six to a chunk inside Gorochlad's and
  Maechad's rectangles, on the slopes the sheet draws them on.
- **The marsh** is a biome rather than a feature: the map answers `malenhad` inside the fen rectangle and the
  fen grows itself - pools, reeds, mud and stumps - so the ground is wet where the ground is, and the upland
  either side of the rectangle stays Angmar.

All three are kept to their own rectangle by `DistrictModifier`, a placement modifier that asks
`ArdaDistricts` whether the column a feature landed on is in its district and drops the feature everywhere
else. The pine belt uses it on a vanilla tree placement, which is why it is a placement and not a feature: the
trees do not need to know where they are, and the fields - which do - are a feature that refuses its own
ground. The new biome is `malenhad`, tagged swamp, wet, cold and hostile, with Angmar's spawning and the fen's
own fog, water and ground: it is in the biome source's own list and in the swamp beds of the surface rules, so
the fen has mud under it rather than the upland's grass. **Not seen in a world:** every one of the three is
compiled on the drawing's own numbers and has not been walked, so field size against the two steadings - and
whether the fen reads as 40% water or as a flat with ponds in it - is what to look at first.

## The hold mouth

The two holds, Gath Wor in the north-east and Dan Gurch in the south-east, are the same piece twice: a rock
face with a gate in it and a yard behind, 34 wide, 19 tall and 30 deep, drawn by `tools/carn_hold_mouth.py` on
the palisade's pattern - a generator rather than a cut, because nothing in the pack is a gate into a slope.

- **The face** is 34 wide and 13 to 18 tall, `mountain_stone` broken by courses of `cobbled_mountain_stone`
  and `mossy_cobbled_mountain_stone`, shouldered up at both ends and broken along the crest, with a plinth of
  rock stepping into the yard at its foot so it is thicker at the bottom than at the top.
- **The gatehouse** stands in a recess cut into the rock over the gateway: brick courses up to the height of
  the step beside them, then a stepped pediment and a keystone, in `iron_stone_bricks` with its cracked and
  chiseled courses. The passage is six wide and four tall, right through the face.
- **The gate** is two `log_fangornoak` posts under a `morguliron_bars` portcullis raised into the lintel, so
  the way in is open and the gate is visibly a gate rather than a hole.
- **The yard** is 32 by 27 behind the gate, floored in `cobbled_mountain_stone` with moss and gravel in it,
  walled two blocks thick and seven to ten high, lower than the face so the hill over it is a cliff and not a
  wall's equal. `wall_torch_fangornoak` on both side walls and either side of the passage light it, and the
  back holds a forge of chiseled brick with two campfires, barrels, a chest and timber stacked against the
  wall.

The piece is cut face north and yard south, so either hold gets it by turning it on the spot, and the crest
and the wall tops are broken by a fixed hash rather than by chance: the same file is the same hill every time.
`docs/images/carn-dum-hold-mouth.png` draws it front on and in the round. **Not seen in a world:** the face
has not been set into a slope, so how much of the 19 blocks of it stands clear of the hill - and whether the
yard wants its own floor raised - is what the pins' crags will say.

## The camp

Page 33 is a `LOCATION` page at `carndum` and puts its camps on the border of the name rather than at it. The
ground for them was read before anything else here - five 48-block pads on the north-west plain, every one dry
with the mountain mask at 0, two to six blocks of drop (`docs/carn-dum-ground.md`) - and the camp stands on
pad 1:

| Pad | Block | Ground | Drop 48 | Piece | Standing |
|---|---|---|---|---|---|
| **1** | **4,168, -7,912** | 96 | 5 | `orc_hut`, `orc_tower` | **the camp** |
| 5 | 4,200, -8,120 | 80 | 4 | `orc_tent`, `orc_farm` | the tent and its farm |
| 4 | 4,392, -8,072 | 81 | 4 | `orc_butcher`, `orc_lava_pit` | the butcher's |
| 3 | 4,040, -8,072 | 79 | 6 | `orc_hall` | the hall and its yard |
| 2 | 4,328, -7,976 | 89 | 5 | - | **struck: it stands inside the castle** |

- **Why pad 1.** It is the nearest pad that clears the castle, and the one on the side the approach comes
  from: 130 from the pin, 97 from Urugarth on the knoll below, on the plain the road crosses west of the crag,
  and level enough - five blocks over 48 - for a yard of huts. A camp the walk goes past on the way up is what
  page 33 wants it for; the pads behind the crag are the border camps to walk to later.
- **Pad 2 is struck, and the tent moves to pad 5.** `Sites` lays a template from its pin as its north-west
  corner, so the castle's 169 by 145 footprint covers x 4,264 to 4,432 by z -8,000 to -7,855: pad 2's middle
  at 4,328, -7,976 is 68 from the pin and inside that, and its whole 48-square with it, which would have stood
  the tent and farm in the castle's own ground. Pad 5 takes them - ground 80, four over 48, 96 west and 120
  north of the corner.
- **Two pads are behind the crag, and that is the crag's business.** Pads 4 and 5 stand north of the
  footprint, where the two fins and their talus are still to be generated. Flat ground at 80 to 81 is ground
  to stand on, but how much of the 48 squares the talus eats is not known until the crag is drawn; if it eats
  pad 5, the tent goes to pad 3's plain and the hall to pad 5's.
- **No new art, and a yard the palisade already fits.** The tent, hut, hall, farm and tower are `orcs/` pieces
  swapped into the town kit's materials; `orc_butcher` and `orc_lava_pit` are still in vanilla stone. The
  palisade's run is 16 long, so a pad's 48 square is three runs and a corner a side, with the gate on the side
  the track arrives. **Not seen in a world:** no yard has been walked, so how the gate lines up with the
  approach is arithmetic rather than a fit, and no camp has been stood on any pad.

## The owner's six builds

Four asks stood at the head of this list - a house for Aughaire, a second farmhouse for Fasach-Larran,
Urugarth's interior and the second farmstead - and the owner built all six pieces for them. They came in
vanilla, and `tools/carn_dum_builds.py` swaps each in place the way the town kit and this barn were
swapped, then reads it back cell for cell.

- **Aughaire's house**, `carn_dum_house.nbt`: 19 by 21 in its box and 28 tall, but its walls are 13 by 15 with
  23 courses above the floor and the ridge 27 above it, so it is a house rather than the watchtower the
  village had. 233 trapdoors are its shutters, 223 stripped logs its frame, and 233 cells of its stone are
  dark stone brick. The sheet asked for 8-12 wide; its walls are one block over that, and its box is 19 by 21
  across the roof and the porch.
- **Fasach-Larran's second farmhouse**, `carn_dum_farmhouse_2.nbt`: 18 by 19 and 21 tall, walls 14 to 16 wide,
  carrying 256 cells of dirt and 13 of grass - the bank it was built against. 388 planks, 251 trapdoors and
  240 stripped wood: the most timber of the six.
- **The second steading**, `carn_dum_farmhouse_3.nbt` and `carn_dum_barn_2.nbt`: the cottage is 16 by 9 and 19
  tall with its own ground - 45 farmland under potatoes and wheat, six melon, six pumpkin, its hay - and the
  barn is 26 by 15 and 10 tall, 208 iron stone brick stairs, 157 Fangorn logs and 71 cells of white wool in
  its stalls. That is the sheet's 16-wide house and its 12 by 20 barn, where the first steading answered the
  same ask with a 20 by 20 farmhouse and a 19 by 17 barn.
- **Urugarth's interior**, `carn_dum_barracks.nbt` and `carn_dum_storehouse.nbt`: the barracks is 41 by 32 and
  33 tall, of which a 29 by 30 compound stands on two courses of its own lawn - 803 mountain stone, 385 iron
  stone brick, 193 morguliron bars - and the storehouse is 16 by 16 and 17 tall, 150 dark stone brick stairs,
  107 mossy brick, ten rails and a cellar in dark stone. The fort has barracks and stores behind its wall now,
  and the sheet's yard with them.

**The swap is by material, and it is the kits' own.** `carn_dum_builds.py` borrows `carn_town_kit`'s table and
extends it to the rest of the vanilla palette these six use: **calcite** and smooth sandstone to the smooth
mountain stone the castle's quartz became, **diorite** to mountain stone, **granite** to iron stone for its
rust, **deepslate** in all its cuts and **nether brick** to dark stone brick, **infested stone brick** to
plain iron stone brick so no silverfish come with the barracks, **red terracotta** to iron stone, **soul
sand** to dark stone, **birch, jungle, mangrove and bamboo** to Fangorn oak, **iron doors** to Fangorn doors,
**flowering azalea leaves** to hardened Fangorn leaves and **torches** to the mod's own. Every target is read
out of `TolkienBlocks` first, so a block the pack does not have is dropped rather than written.

**What came out is what the kits take out.** 255 tufts of yard grass and fern that were the test world's
ground, 34 signs - and their block entities with them, so no piece carries text from the world it came out of
- 56 beds, 7 potted plants, 3 lily pads and 11 garden flowers. What stays is the ground the pieces were cut
with, the farmland and its crops, the cloth, the chests, barrels, hay, cauldrons, furnaces and campfires, and
the dressing a garrison would keep: 22 cells of vine in the barracks, its white wall banners, its skeleton
skulls and a chipped anvil, and the storehouse's ten rails.

`docs/images/carn-dum-additions.png` draws all six from the files. **Not seen in a world:** none has been
stood, so how the house's 13 by 15 walls read beside `carn_town_house_b`'s 15, and whether a 16 by 9 cottage
is enough for the two Fasachs, is what the ground will say.

## The owner's second barracks and workshop

On 17 December 2026 the owner added two more schematics to `carndum/`, both in vanilla.
`tools/carn_dum_new_builds.py` swaps them in place with the town kit's and `carn_dum_builds.py`'s tables,
reads each one back cell for cell and checks every mod block against `TolkienBlocks`. The originals are in
`.build/backup-2026-12-17-1626-carndum-new-builds/`.

- **The second barracks**, `carn_dum_barracks_2.nbt`: 36 by 26 by 42, 7,116 cells in and 7,074 out, 53
  block kinds - 33 mod kinds (4,071 cells) and 20 vanilla kinds kept (3,003 cells). A walled compound with
  a hall, courtyard, fountain, garden and pond. The swap changes 4,097 cells in 51 changes. Two gold blocks
  at (35,0,0) and (0,25,41) are opposite-corner selection markers and are dropped like the other 40
  stripped cells: 17 yard grass, 13 signs (with their block entities), 7 levers, 2 garden plants and 1
  flower. What stays vanilla is the ground, all wool colours, chest, crafting table, cauldron, brewing
  stand, glowstone, dead bush, melon, rail and water.
- **The workshop**, `carn_dum_workshop.nbt`: it came in as `carn_dum_workshop-bloxelizer.nbt` (29 by 24 by
  22, 2,221 cells, 33 kinds) and takes the clean name without the source tool's suffix. The new file is
  2,210 cells, 27 kinds - 15 mod kinds (2,062 cells) and 12 vanilla kinds kept (148 cells). The swap
  changes 2,062 cells in 17 changes. Two sponges at (28,0,0) and (0,0,21) are its opposite-corner markers
  and are dropped with 9 stripped cells: 4 redstone dust, 4 signs and 1 note block. It keeps its wool,
  glass, cobweb, dirt, furnaces, crafting table and rails.

**The new swaps** extend the six builds' table: sandstone to smooth mountain stone, mycelium to grass
block, birch logs to Fangorn logs, iron blocks to `block_morguliron`, nether brick fences to
`morguliron_bars` (keeping their connections), obsidian and lapis ore to dark stone, diamond ore to iron
stone, diamond blocks to smooth mountain stone, brown mushroom blocks to dark stone brick, and oak leaves
to plain hardened Fangorn leaves. The barracks' 21 sponges become lit `morgul_lantern`, redstone lamps
become glowstone, dispensers become `barrel_fangornoak`, redstone wall torches become Fangorn wall
torches keeping only their facing, and the rest of the torches become the mod's own.

**The icons** are written at 3 pixels a block into `docs/images/carn-dum-tiles/`: `carn_dum_barracks_2.png`
(108 by 126) and `carn_dum_workshop.png` (87 by 66), with their two lines added to `tiles.txt`.
`tools/carn_dum_pieces.py --tiles 3 --only carn_dum_barracks_2,carn_dum_workshop --no-sheet` writes just
these two and their lines, so the custom `carn_road_*_iron.png` tiles stay as they are. **Not seen in a
world or a PSD:** neither piece is placed, and the owner can paste the two tiles into the PSDs.

## The terrace wall

imlad Balchorth's last need was a retaining wall and the stair down from it, and the drawn ground sizes it:
the valley climbs about one in six - 161 at 4190,-7510 to 176 at 4190,-7400, 147 at 4100,-7458 to 179 at
4280,-7458 - and each 20-block house site drops four to eight, so the wall holds a house row's step and not
the district's forty. Three pieces answer it, drawn by `tools/carn_terrace.py` and filed in `carndum/`:

- **`carn_terrace_wall.nbt`**, 18 by 9 by 3 and solid throughout: two courses of `cobbled_mountain_stone`
  plinth, four of `iron_stone_bricks` with cracked and mossy courses through them, a string course and a
  last full course, with `chiseled_iron_stone_bricks` pilasters at either end and every six columns.
  **The owner's top, 15 December 2026:** where the slab coping was, a `chain_fence` runs along both edges
  of the top (z 0 and z 2) and the middle row (z 1) is open, so the wall top is a chain-lined run with a
  walkway between. Nine rows is what makes one piece serve every step: sunk three it shows six courses,
  sunk five it shows four, left on the ground nine.
- **`carn_terrace_stair.nbt`**, 7 by 10 by 9: nine treads rising one a block, 5 wide to walk, a cheek each
  side standing two courses above the treads with a coping slab on it and a `wall_torch_fangornoak` at the
  third and the sixth. **The owner's top, 15 December 2026:** four `chain_fence` posts stand at y 9 on the
  cheeks at z 6 and z 8, with the slab at z 7 gone. The two top rows z 7 and z 8 are one level landing at
  y 7: the middle x 1..5 at z 7 is full brick at y 7 (cracked at x 1 and x 4) with no stair above it, the
  walkway at z 8 y 8 is open, and each cheek top at z 7 y 8 is a stair facing out (west at x 0, east at
  x 6). It is the
  wall's own courses stepped, which is what this list meant by that.
- **`carn_terrace_corner.nbt`**, 9 by 9 and 9 high: the wall's own section turned through a right angle,
  each leg nine long - half a run, the palisade's proportion - with the same plinth, face, string course
  and last course, pilasters on both leg ends and six out, and a `chiseled_iron_stone_bricks` quoin where
  the two faces meet at the outer corner. **The owner's top, 15 December 2026:** `chain_fence` runs along
  both edges of the L's top, the outer edge and the inner edge, with the middle strip open, matching the
  wall's chain run. A run butts either leg end and the stair's nine treads run against the other, so a
  terrace edge is a run, a corner, a run with nothing cut by hand.

**The wall run will not serve, and the reason is in its section.** `carn_dum_wall_run` is 18 by 15 by 6, but
only 560 of its 1,620 cells are blocks. It is a curtain wall with a gallery through it rather than a mass: a
one-wide void runs the middle at y 10 to 12, floored at y 9 and roofed at y 13, and below that the wall is
hollow again from y 2 to y 8; its top is broken, the skyline running from y 7 at the two faces to 14 on the
spine. Sink it 7, which an eight-high retaining wall would need, and the faces show one course while the spine
shows seven: the piece presents a step with a trench behind it rather than a face, the gallery opens as a
tunnel at the run's ends, and the upper terrace would hang over the void. It has no plinth, no coping and no
stair, and it is one rubble stone throughout. What it is good for is what it was drawn for - a ruined curtain
wall, on a terrace's back edge where nobody stands behind it.

`docs/images/carn-dum-terrace.png` draws all three from the files. **Seen in a world, 14 December 2026:** the
three stand alone on the flat grass of the Mod Test world along z -300 at y -31 - the corner at -520..-512,
the stair at -500..-494 and two runs at -480..-463 and -458..-441 - all laid whole, not sunk, and read back
cell for cell (405, 367, 486 and 486 cells, with only the game's default states `waterlogged=false` and
`shape=straight` added). **The owner changed the kit, 15 December 2026:** he changed the four pieces in
the Mod Test world - the wall and the corner now carry `chain_fence` along both edges of the top in
place of the slab row, and the stair's top tread is full brick with four chain-fence posts on the cheeks
- and the three files were cut back from the world the same day: 468 cells (18 by 9 by 3), 390 (9 by 9 by
9) and 365 (7 by 10 by 9), each read back cell for cell against the world, and the two wall pieces are
identical. He changed the stair once more the same day: it is now 360 cells (7 by 10 by 9), with the
two-row level landing at y 7 described in its bullet, and the corner and both walls were unchanged.
`tools/carn_terrace.py` keeps the old slab design and refuses to write over the owner's files
without `--force`. How six exposed courses read on a slope, and how a run meets
the corner's leg when they butt, is still the ground's to say. **Not seen at a screen:** the client was not
opened.

**Iron stone road copies, 15 December 2026.** The six road pieces - `carn_road_straight`, `_corner`, `_t`,
`_cross`, `_steps` and `_arch_point` - use mountain stone, the blue-grey stone. `tools/carn_road_iron.py`
writes a copy of each beside it in `carndum/` with `_iron` on the name, swapping every `mountain_stone`
block name for the matching `iron_stone` name and changing nothing else: `carn_road_straight_iron.nbt`
10 by 2 by 16, `carn_road_corner_iron.nbt` 10 by 2 by 10, `carn_road_t_iron.nbt` 16 by 2 by 16,
`carn_road_cross_iron.nbt` 10 by 2 by 10, `carn_road_steps_iron.nbt` 10 by 7 by 6 and
`carn_road_arch_point_iron.nbt` 16 by 16 by 2. The arch's fangorn oak, morguliron bars and lanterns stay as
they are. Each copy was read back and compared with its source: same box, same cells, same states, only the
stone changed, and every name is registered. **Not seen in a world:** none is placed.


**Iron roads cut to 6 wide, 15 December 2026.** The owner asked for the iron roads to be cut down from 10
wide to 6, keeping the middle two lines of stone and removing the two outer columns on each side, so the
terrace has room beside them. `tools/carn_road_iron.py` now writes `carn_road_straight_iron.nbt` 6 by 2 by
16 (96 cells), `carn_road_corner_iron.nbt` 6 by 2 by 6 (36), `carn_road_t_iron.nbt` 12 by 2 by 12 (108),
`carn_road_cross_iron.nbt` 6 by 2 by 6 (36) and `carn_road_steps_iron.nbt` 6 by 7 by 6 (126); the kerb and
drain columns are cut away, so the four flat pieces are one course at y 0. The T keeps its main run x 2..7
all along and its east branch x 8..13 across rows z 5..10. `carn_road_arch_point_iron.nbt` is not a road
surface and stays 16 by 16 by 2 (160 cells). The mountain-stone originals stay 10 wide. Each file was read
back against its trimmed source, and every open edge of the four flat pieces is 6 wide with the worn stone
in the middle two cells. **Not seen in a world:** old 10-wide copies already placed keep their size.
**Iron roads recut with kerb and gutter, arch narrowed, icons drawn, 15 December 2026.** The owner kept
the kerb and the gutter and took out the cobbled paving lanes instead, so the 6-wide iron road reads kerb,
gutter, worn stone, worn stone, gutter, kerb. `tools/carn_road_iron.py` cuts the iron copies lane by lane:
`carn_road_straight_iron.nbt` 6 by 2 by 16 (128 cells), `carn_road_corner_iron.nbt` 6 by 2 by 6 (48),
`carn_road_cross_iron.nbt` 6 by 2 by 6 (40), `carn_road_t_iron.nbt` 12 by 2 by 12 (138, its branch's cobble
rows 5, 6, 9 and 10 cut out), `carn_road_steps_iron.nbt` 6 by 7 by 6 (126) and `carn_road_arch_point_iron.nbt`
12 by 16 by 2 (140: the two 2-wide posts stay at the edges, the arch top folds from 14 columns to 10, the
opening is 8 wide, the lanterns hang at x 2 and 9). The kerb slab caps stay at row 1. The mountain-stone
originals stay 10 wide. `tools/carn_road_icons.py` draws a plan icon for each iron piece at three pixels a
block, two cells of frame per block and a see-through background, into `docs/images/carn-dum-tiles/`
(`carn_road_*_iron.png`), plus the sheet `docs/images/carn-iron-road-icons.png`. Each file was read back and
the open edges of the straight, corner, T and cross checked against the straight's section. **Not seen in a
world or a PSD.**
## What is not known

- **The heights are the drawing's, not a world's.** Every number here is `arda_ground` reading `arda.png`; no
  column has been walked, and the pack's ground can differ from the drawing by the crag noise and the mask.
- **The water mask and `arda_view` disagree at the pins.** Malenhad's square reads 40% water by the mask while
  the pin column itself reads dry; `3700,-7100` is the one block found that the drawing marks as a river.
  Which is right is a question for the ground, not the tool.
- **Only `carndum` has a site.** None of these has a `Sites` row, a seat or a teleport, and the castle's own
  seat is still waiting on the owner walking three blocks and calling `/tmpin place carndum`.
- **The sizes are the sheet's drawing,** not measured off a build, except the pieces that have been cut or
  drawn and read back: the castle's 169 by 113 by 145, and the boxes in "The owner's six builds".
