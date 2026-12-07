# Arda teleports

One point per country of the drawing, at the middle of the cells it is drawn in - `ArdaMap.anchor` - with
the height the map gives that column plus eight blocks so the landing is above the ground. Every row was
read off the map on 7 December 2026, so a y here is the ground the world stands at and not an older bake's.
`/tmtp <region>` stands you on these same points without a coordinate typed - see `docs/commands.md`.
Where the middle falls on another country's ground - the quarter-cell patches that overlay the drawn
cells, and the blended edges between neighbours - the row is the middle of the country's own cell nearest
that middle, marked †, and the command still asks for the middle, so a † row and `/tmtp` do not agree.
A region whose build is settled is jumped to the build instead of to its mask point, one lock per country in
`TeleportCommands.LOCKED`: the Trollshaws lands at **4691, 87, -3273**, Thorenhad's own ground, so a builder
arrives in the camp rather than two hundred blocks west of it. A name is answered before a region is:
`/tmtp rivendell` is the place and `/tmtp troll_cave` is the build, read out of a world's own places and
pins, so the table below is what a region lands on and not what a name does.
Run them from anywhere; the dimension is `tolkienmobs:arda`. Each y is the mask height plus eight, so
the landing is a few blocks above the ground. Minhiriath’s patch draws no column that reads as Minhiriath at all: its middle is sea, and its row (‡)
is the nearest dry ground, which reads Cardolan.

```
/execute in tolkienmobs:arda run tp @s <x> <y> <z>
```

| Region | x | y | z | mask height |
| --- | --- | --- | --- | --- |
| Angmar | 4352 | 194 | -7424 | 186 |
| Ash Mountains† | 14592 | 136 | 1792 | 128 |
| Barrow Downs† | 1280 | 33 | 1792 | 25 |
| Belfalas | 7936 | 184 | 6400 | 176 |
| Blue Mountains | -2816 | 90 | -2304 | 82 |
| Brown Lands | 11520 | 144 | 1280 | 136 |
| Cardolan (patch grid)† | 256 | 60 | 1792 | 52 |
| Dagorlad | 11520 | 116 | 2304 | 108 |
| Dale | 13056 | 158 | -6912 | 150 |
| Dorwinion (patch grid) | 15104 | 101 | -1280 | 93 |
| Dunland | 4352 | 138 | 1792 | 130 |
| Eastern Waste | 18688 | 113 | -2816 | 105 |
| Emyn Muil | 10496 | 150 | 1280 | 142 |
| Enedwaith (patch grid)† | 256 | 34 | 2304 | 26 |
| Ered Mithrin | 9984 | 222 | -6912 | 214 |
| Eregion | 4864 | 128 | -1792 | 120 |
| Eriador | 768 | 105 | -3328 | 97 |
| Eryn Vorn† | -1792 | 71 | -256 | 63 |
| Ettenmoors | 4352 | 119 | -5888 | 111 |
| Fangorn | 7936 | 128 | -256 | 120 |
| Firien | 4864 | 128 | -768 | 120 |
| Forochel | -3840 | 73 | -6912 | 65 |
| Forochel Slopes | -2304 | 162 | -6912 | 154 |
| Forodwaith | 7936 | 95 | -8960 | 87 |
| Gladden† | 8448 | 162 | -3328 | 154 |
| Gondor† | 4864 | 211 | 4864 | 203 |
| Harad | 13568 | 96 | 6912 | 88 |
| Hithaeglir (the Misty Mountains, mid-range) | 6400 | 175 | -4864 | 167 |
| Iron Hills† | 14080 | 158 | -6400 | 150 |
| Ithilien | 11520 | 125 | 3840 | 117 |
| Khand | 17664 | 112 | 5376 | 104 |
| Lindon† | -3840 | 45 | -2304 | 37 |
| Lorinand | 7424 | 208 | -1280 | 200 |
| Marshes† | 8960 | 137 | 1280 | 129 |
| Minhiriath (patch grid)‡ | -768 | 48 | 1280 | 40 |
| Mirkwood | 10496 | 207 | -4352 | 199 |
| Mirkwood Spooky | 11008 | 150 | -1280 | 142 |
| Mordor | 16128 | 189 | 2816 | 181 |
| Nurn | 15616 | 206 | 4352 | 198 |
| Old Forest | 1280 | 41 | 1280 | 33 |
| Rhudaur | 3840 | 139 | -4864 | 131 |
| Rhun | 15616 | 104 | -2816 | 96 |
| Rohan | 7936 | 169 | 1792 | 161 |
| Shire | 256 | 74 | 256 | 66 |
| Trollshaws | 4352 | 121 | -3328 | 113 |
| Umbar (patch grid) | 6912 | 43 | 7936 | 35 |
| White Mountains | 6400 | 190 | 3840 | 182 |
| Wild Wood | 10496 | 149 | -256 | 141 |

## Lakes

These are the lake mask's nine sheets: six inside the world frame, and three beyond its eastern and
southern edges that the bake crops away. Each sheet is one water level, taken from the lowest ground the sheet is drawn over, so the water fills the
sheets rather than water following the rise and fall of the ground under them. Ground standing more than four
basin the drawing gives it; ground standing over that level is left as land rather than cut away, so a sheet
ends against the hill it lies under. Only low shore is graded - a face standing more than six blocks over the
water keeps its own - and the water
grades from one block deep at the mask's edge down to the full six inside it, so a sea shallows into its
shore instead of showing terraces of bed through the water, and the land round the sheet - a headland in
the middle of one included - stands a block over the water where it meets it and a block higher for each
block further out, so a drawn hill ends in a beach rather than a cliff. The spread of each
sheet over its own level is logged once at load, for tuning. A point is the middle of the
drawn sheet and the span is the extent of it; the two great seas are in the east and
the south, not where the 48 by 36 grid draws its hand-painted sea cells.

| Lake | x | y | z | drawn span |
| --- | --- | --- | --- | --- |
| Sea of Rhun, the great eastern water | 17580 | 84 | -212 | x 16336..18800, z -1400..1168 |
| Sea of Nurnen, the southern water | 15460 | 72 | 7140 | x 14312..16600, z 6488..7648 |
| Lake Evendim (Nenuial), the mask's northern lake | 524 | 127 | -4860 | x 248..768, z -5176..-4600 |
| The smaller lake south-east of Evendim | 2828 | 137 | -3588 | x 2656..3024, z -3736..-3448 |
| Far-eastern lake | 18836 | 179 | -4236 | x 18608..19048, z -4368..-4096 |
| North-eastern lake, above Mirkwood's eaves | 11484 | 164 | -4916 | x 11424..11560, z -5120..-4696 |

Evendim is the mask's own bigger blob in the north-west, with the smaller blob to its south-east; the
hand-drawn ellipse that stood in for it is gone, and the lake is the drawn one like the rest. Each named sheet is its own biome - `lake_evendim`,
`sea_of_rhun`, `sea_of_nurnen`, `long_lake` - while any other drawn lake is `lake`. Rivers are `river`,
except the five the river mask's own components can be named without guessing: `river_anduin`,
`river_brandywine`, `river_celduin`, `river_gwathlo` and `river_lune`. The three
sheets outside the frame are at x 19833..20070 z -1495..-1295, x 22411..22707 z 11446..11646 and
x 9957..10158 z 13724..13908.

## Marshes

Read off the countries the map paints, so these are the drawn wetlands rather than anything the masks
say. The wetwang and the Midgewater are the one marsh country - low ground with standing water and drowned
trees. The Dead Marshes are their own country and their own biome: the same water, the pools and all, under a fog
that closes at forty blocks, with fell spirits laid in it by the generation and none walking the bank. Its pools are dug to the middle
ground of the fen, so the water sits in the marsh rather than on top of it, and the bodies are laid in
whatever water a chunk actually ends up with.
Standing in them lays a dread on you - the slowness and the weakness of fear, with no wither and no
blindness, because nothing there is looking at you. It deepens the longer you stay: nothing for the first
half minute, one step after thirty seconds, and two after ninety, which is where it holds. It says so when it steps
up - a line on the action bar and a low sound - so a player can feel the marsh taking hold and choose to
leave before it has them. It fades a moment after you leave, and begins again from nothing if you come back.
The marsh is also not quiet: corpse-lights stand on the pools within twenty blocks of a player, a cry comes
out of the water every fifteen seconds or so, and the spirits under it stir every few seconds - bubbles and
a low sound through the water, and a slow roll of the body where it lies.
Stay in the marsh for a minute and the dead start standing out in the fog: a figure eighteen to twenty-six
blocks off, turned to face you, that is gone the moment anyone gets within six blocks of it - not only the
player it was shown to - and that never survives a save: a figure read back from disk is dropped on its first
tick rather than standing in the marsh after a restart. It comes more often
the longer you linger - once every twenty-five seconds after the first minute, every eighteen after two,
every twelve after three - and the count resets the moment you step out.

| Marsh | x | y | z | drawn cells |
| --- | --- | --- | --- | --- |
| Nindalf, the Wetwang | 9216 | 210 | 1792 | cols 27-28, rows 22-24 |
| The Dead Marshes, its own biome | 10240 | 208 | 1792 | cols 29-30, rows 22-24 |
| Midgewater, the fen east of Bree | 2048 | 210 | -768 | cols 13-14, row 18 |
| Gladden Fields, the Anduin's northern vale | 8192 | 203 | -3328 | cols 25-26, rows 6-20 |
| Gladden Fields, the east bank | 11520 | 178 | -3328 | cols 31-33, rows 11-15 |
| Dol Guldur, the southern Mirkwood | 11008 | 185 | -1280 | cols 30-32, rows 16-18 |

Moria: the surface point above the halls is the Misty Mountains entry. The halls are hollow now, so the
point below lands inside the chamber; the rock over it is the mountain's own ground.

```
/execute in tolkienmobs:arda run tp @s 5632 20 -3200
```

