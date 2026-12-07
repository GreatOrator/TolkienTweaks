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
ground is the plain at **88**. **Sourced:** the castle itself, and the barrow is `carn_barrow`. **Still
needed:** the camps of pages 33-36 - the pack's tent, hut and halls are swapped for the town kit, but nothing
is laid out as a camp.

### 2. Urugarth

A palisaded fort on the pass road below the castle, timber towers on a wall of rubble. The ground is the
plain's first rise at **107**, and it drops 7 over a building and 27 over a district - a knoll, which is what
a pass fort wants. **Sourced:** the gatehouse 56 wide with its 6-wide passage, wall runs of 18 that pair end
to end to the sheet's 24-32, and a 19-wide corner tower - item 2 below. **Still needed:** a timber palisade
for the stretches the stone wall does not reach, and the fort's interior. At **191** from the castle it and
Carn Dûm are one approach.

### 3. Himbar

The walled town on the northern plain, the road in at one gate and out at the other. Ground **89** - the
flattest of the three northern pins, 5 over a building and 17 over a district. **Sourced:** the gate piece for
the town wall, its run for the 8-10 line, four house types from 15 to 20 wide, a hall 35 wide and a well -
item 3 below; laid out at 20 to 30 houses this is the sheet's largest settlement. The wall line is the only
thing that has to hold a contour, and it drops only 17 across a district, so a skirt will do it.

### 4. imlad Balchorth

Terraced houses in the valley under Barad Gularan - *imlad* is a narrow valley with steep sides, and the
ground is one: **171** with the mask lifting it 134. It drops **40 over a district**, so the town is stairs
and terraces, not a grid. **Sourced:** the Himbar kit, piece for piece. **Still needed:** retaining walls and
stairs to hold the terraces. 329 from Barad Gularan.

### 5. Gorthwail

The hall on the north-west edge, above Fasach-Falroid's fields. Ground **86**, 9 over a building and 26 over a
district: a hall on a shelf. **Sourced:** the hall - `carn_town_hall`, 35 wide, which is the sheet's 30-40.
**Still needed:** a palisade and a yard.

### 6. Barad Gularan

The tower, drawn alone in the mountains, and the country agrees: **234 is the highest ground in Angmar**, with
the mask at 213. The 29 blocks it drops over a district are the shoulder falling away on every side, which is
what a tower on a crest should have. **Sourced:** `carn_dum_tower`, 23 by 71 by 23 - the piece nothing else
could stand in for. It is the one build on the sheet read from a kilometre.

### 7. Gath Wor

A hold cut into the north-east crags. Ground **184**, mask 155, and **49 over a district against 8 over a
building**: the mouth is level and the ground falls away from it, which is the shape a gate cut into a slope
wants. **Still needed:** a rock face 30-40 wide with a gate and a yard behind it - item 4 below, and the same
piece again at Dan Gurch.

### 8. Dan Gurch

The second hold, in the south-east: ground **165**, mask 82, **50 over a district against 8 over a building**
- the same shape as Gath Wor, and **the same piece twice** is the honest answer to sourcing it: the hold mouth
of item 4, which does not exist yet.

### 9. Aughaire

The village in the south-west, between the fields and the marsh: ground **85**, **1 over a building and 4 over
a district** - the flattest pin in the country. **Sourced:** the farm, the watchtower standing in for a house
and `carn_town_house_b` for the chief's hall. **Still needed:** a house 8-12 wide, of which the pack has none.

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
drawn as water and the river 68 away). **Sourced:** one farmhouse - `carn_dum_farmhouse`, with its own field.
**Still needed:** the fields themselves, furrows, hedges and drystone boundaries, a barn, and the second
steading; `orcs/orc_farm` is the orc version and the wrong scale for these.

**Malenhad** is the marsh and **Nân Vaithen** the water inside it: Malenhad at **83** with 40% of a district
square drawn as water, Nân Vaithen at **81** on the one block found here that the drawing marks as a river
column (46% of its district). Both are the same job, and no tool has it: `CutCommands` clears and drapes a
ring round a build, `Sites` seats one, and nothing writes standing water, reeds and drowned stumps across open
ground. This is the country's largest terrain debt.

**Ram Duach** lands on the escarpment above the marsh at **94**, with 34 blocks of relief over a district -
the nearest thing the country has to the sheet's long ridge. The sheet draws that ridge across the south-west,
and that corner is flat: 13 blocks of relief over 160 at `3840,-6812`. The only 70-block crest in the south is
the south-east massif at `4256,-6972`, which is already the tower's and Dan Gurch's country. **Needs:** either
this escarpment as the ridge, or a crest drawn into the masks.

**Gorochlad** and **Maechad** are pine belts on the slopes: **124** with mask 40 and **130** with mask 31,
dropping 60 and 44 over a district. **Needs:** a pine tree. Angmar grows vanilla spruce through
`addMountainTrees` and scatters stumps, deadwood and brambles, but there is no pine stand; `leaves_pine`
exists and there is no pine log to stand it on, so a belt is planted or hand-built over fangornoak.

## Where the sheet and the country disagree

Three pins are not where the drawing puts them, because the ground is not there - each is a choice made on the
heights, and each can be overruled:

- **The marsh** is drawn centre-south and the country's water is the western lowlands. Malenhad's pin is about
  370 west of the drawn label (the label, read off the sheet by proportion, is roughly `4014,-7178`), and Nân
  Vaithen with it. Drowning the drawn spot instead would mean the new marsh job working on dry ground at 140.
- **Ram Duach's corner** is flat, as above: the ridge is on the escarpment, or it is drawn.
- **The pines** have no pine; the belts can be spruce, or fangornoak under `leaves_pine`.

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

**In `carndum/` and ready to stand:** the landmark tower; the gate, wall run, wall corner and corner tower for
Urugarth; five pieces of town; four of village and a barrow; and the farmhouse - sixteen files, every one in
Carn Dum's own stone and Fangorn oak, drawn on `docs/images/carn-dum-wall-kit.png` and
`docs/images/carn-dum-town-kit.png`. `tools/carn_wall_kit.py` and `tools/carn_town_kit.py` cut and swap them
and read each file back. None has been stood in a world.

**Still needed, in the order it is worth having:**

- **The hold mouth** for Gath Wor and Dan Gurch - a rock face 30-40 wide, a gate in it and a yard behind, and
  the same piece used twice. The largest hole in the list, and nothing in the pack is a gate cut into a slope:
  `key_structures/shelter_cave` is a hillside shelter with no face and no gate.
- **A palisade** for Gorthwail and for the stretches of Urugarth's wall the gate piece and its runs do not
  reach - a line of stakes with a gate of its own, in Fangorn oak. Nothing in the pack is a palisade; the wall
  run is rubble and crenellation, not timber.
- **A barn 12 by 20** for the two Fasachs, to stand beside the farmhouse.
- **Retaining walls and stairs** for imlad Balchorth, where the town drops 40 over a district: the stairs can
  be courses of the wall, the retaining wall is a piece nobody has.
- **A house 8-12 wide** for Aughaire. The smallest the pack has is `orcs/orc_tower` at 12, filed as
  `carn_village_tower`, and it is a watchtower rather than a house.
- **Fields as ground** for the two Fasachs - furrows, hedges, drystone boundaries - and **a pine tree** for
  Gorochlad and Maechad; and **the marsh** for Malenhad and Nân Vaithen, the one terrain job no tool has.
  Ground, not pieces.

1. **The landmark tower** for Barad Gularan: 24-32 wide, 60-90 tall. The only piece read at distance.
   **Sourced:** `carndum/carn_dum_tower.nbt`, 23 by 71 by 23 - a shade under the width the sheet asks for and
   well inside its height. It is swapped in place into Carn Dum's materials: cobbled mountain stone for its
   cobblestone, iron stone brick with the cracked and chiseled courses for its stone brick,
   `dark_stone_bricks` where it was nether brick, `morguliron_bars` for its fence spires, Fangorn-oak logs for
   its spruce. Its black wool core, beacons, glowstone, glass and bedrock are left as they stand: the wool
   reads as the tower's dark interior and the rest are light and footing, and none of them has an Angmar block
   that would do the job.
2. **The gate and wall runs** for Urugarth: gatehouse 40-60 wide, passage 5-7, wall runs 24-32, corner tower
   16-20. **Sourced, in `carndum/`:** the gatehouse is `carn_dum_wall_gate.nbt`, 56 by 15 by 19, cut whole
   from the owner's own `carn_dum_wall.nbt` - a 6-wide passage through it, iron bars over the passage, and a
   walkway inside the hollow wall - which is the sheet's width and passage to the block. Its two returns are
   cut out as `carn_dum_wall_run.nbt`, 18 by 15 by 6, whose crenellation turns over every six columns so a
   line of them tiles, and as `carn_dum_wall_corner.nbt`, 18 by 15 by 18, which is that run turned through a
   right angle and joined to itself - short of the sheet's 24-32, so a run is two pieces end to end. The
   corner tower is `urugarth_wall_tower.nbt`, 19 by 61 by 19: the stepped tower cut from the Medieval wall
   save at 19,38,14 to 37,98,32, the one piece of that set that reads as a tower rather than a three-course
   fence, swapped to Fangorn oak and cobbled mountain stone. Every piece of the kit is in Carn Dum's own
   stone; `tools/carn_wall_kit.py` cuts and swaps them and reads each file back, and
   `docs/images/carn-dum-wall-kit.png` draws all five of them. **Not seen in a world:** no piece of the kit
   has been stood anywhere.
3. **The town kit** for Himbar and imlad Balchorth: wall 8-10 with a gate, 3-4 houses 12-20, plaza or well,
   hall, retaining walls and stairs. **Sourced, in `carndum/`:** `carn_town_house_a.nbt`, 20 by 19 by 19, from
   `orcs/orc_hut`; `carn_town_house_b.nbt`, 15 by 14 by 20, from `orcs/orc_hall_2`; `carn_town_hut.nbt`, 13 by
   12 by 14, from `orcs/orc_tent`; `carn_town_hall.nbt`, 35 by 34 by 22, from `orcs/orc_hall`; and
   `carn_town_well.nbt`, 12 by 11 by 14, from `micheldelving/well`. The wall and its gate are the gate piece
   in item 2, and a line of the run tiles the 8-10 wall this item asks for. **Still needed:** retaining walls
   and stairs for imlad Balchorth's terraces, where a district drops 40.
4. **The hold mouth** for Gath Wor and Dan Gurch: a rock face 30-40 wide with a gate and a yard, twice.
   **Still needed:** all of it. Nothing in the pack is a gate cut into a slope
   (`key_structures/shelter_cave` is a hillside shelter with no face and no gate), and this is the largest
   hole in the list.
5. **The village kit** for Aughaire - 2-3 houses 8-12 and a chief's hall 16-20 - and the hall for Gorthwail at
   30-40 with a palisade. **Sourced:** `carn_village_farm.nbt`, 16 by 16 by 28, from `orcs/orc_farm`;
   `carn_village_tower.nbt`, 12 by 22 by 13, from `orcs/orc_tower`, which is the closest the pack comes to the
   8-12 house; and for the chief's hall at 16-20, `carn_town_house_b.nbt` from item 3. Gorthwail's hall at
   30-40 is `carn_town_hall.nbt`, the same 35-wide piece, and the barrow the pack already had is
   `carn_barrow.nbt`, 27 by 20 by 25, cut from `key_structures/tombom`. **Still needed:** a palisade and yard
   for Gorthwail, and a house 8-12 wide for Aughaire.
6. **The farm steading** for the two Fasachs: farmhouse 12-16, barn 12 by 20, and field ground. **Sourced:**
   `carn_dum_farmhouse.nbt`, 20 by 20 by 27, the owner's own piece, swapped in place - it carries its own
   field and crop, so the ground comes with it. **Still needed:** a barn 12 by 20, and the fields themselves,
   which are ground rather than a piece.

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

## What is not known

- **The heights are the drawing's, not a world's.** Every number here is `arda_ground` reading `arda.png`; no
  column has been walked, and the pack's ground can differ from the drawing by the crag noise and the mask.
- **The water mask and `arda_view` disagree at the pins.** Malenhad's square reads 40% water by the mask while
  the pin column itself reads dry; `3700,-7100` is the one block found that the drawing marks as a river.
  Which is right is a question for the ground, not the tool.
- **Only `carndum` has a site.** None of these has a `Sites` row, a seat or a teleport, and the castle's own
  seat is still waiting on the owner walking three blocks and calling `/tmpin place carndum`.
- **The sizes are the sheet's drawing,** not measured off a build. The castle is the only piece whose size is
  known (169 by 113 by 145).
