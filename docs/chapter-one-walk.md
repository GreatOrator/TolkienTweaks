# Chapter one - the walk, and what has to be standing at each stop

A test sheet for the quest phase of chapter one. Every block on it is read out of the code that puts a thing there -
`Marks.VISITED` for an arrival, `Pins.SOURCE` for a build, `Sites.STANDING` and the camp `.stone` keys for a milestone,
`Sites.SCENERY` for the body a build carries - so the sheet and the world cannot disagree about the number, only about
whether the thing is actually there. **Compiled 6 December 2026. Not walked:** nothing on this page has been seen in a
world, it is the tables read against each other - and every block, label and step on it is checked against those tables
by `tools/verify_walk_blocks.py`, which exits non-zero the moment one drifts.

The pictures are beside it: `images/arda-map-places.png` is the whole of Arda with every confirmed pin, milestone and
road end, and `images/arda-map-places-chapter-one.png` is the Trollshaws drawn out at two blocks to the pixel, which is
the only scale at which nine stops inside 900 blocks can be told apart.

## The two clocks, which is the whole trick of reading this

A body is stood by one of two clocks, and which one decides what a missing body means.

| clock | what stands the body | if it is not there |
| --- | --- | --- |
| **the world** | the build: the camp's keeper, the ruin's steed, a town's twenty folk, the Shire's villagers, the valley's Elves, Ulmug at his bench | a real failure - the build is there and its own body is not |
| **the page** | the player carrying the page: Elrond, Glorfindel, Legolas, Gloin, Gimli, Matuna, the cave troll, Dugorim, the wraith, the Witch-king, the Company | nothing, when the page is not in hand. Take the page and look again before writing anything down |

The roster is `docs/arda-pins.md` under "Who stands here, and when"; this sheet only says which of them belongs at each
stop.

## Before the first step

- A world made from **this build**. A save made before it keeps its own pins and the ground it already raised, so a
  missing build in an old save is not a failure of this code - write down which world you walked.
- Creative and op 2, so `/tmtp`, `/tmpin` and `/tmplace` work. `/tmpin list` prints what the world has pinned;
  `/tmpin checklist` prints every ground ask as `this world` / `every world` / `not pinned`.
- Keep `run/logs/latest.log` open, or copy it at the end. Every placement and every body says a line in it.

## The route, in the order the pages go

The chapter is a relay of speakers, so the same ground is walked three times. This is the order the pages hand over,
not the shortest path - a turn-around is written **back**.

| # | stop | block to arrive on | page in hand | handed over by | what has to be standing |
| --- | --- | --- | --- | --- | --- |
| 1 | **Rivendell**, the library | `6591, 198, -3465` | 1-1 Troubles of Rivendell | the West's herald; answered by Elrond | the city, its milestone at `6881, 212, -3512`, the valley's folk, Elrond |
| 2 | **Thorenhad** | `4647, 117, -3315` | 9 Where is the Horse and the Rider? | Elrond; answered by Elladan | Elladan's camp, Elladan at its fire, the camp's stone at `4643, 117, -3315` |
| 3 | **the wood ruin** | `4787, 121, -3059` | 10 The Missing Rider I | Elladan | the ruin, the fallen steed at `4787, 121, -3052` |
| 4 | **back to Thorenhad** | `4647, 117, -3315` | 11 The Missing Rider II | - | Elladan takes the bridle |
| 5 | **Rivendell**, above the water | `6591, 198, -3465` | 12 Wisdom of Lord Glorfindel I | Elladan; answered by Glorfindel | Glorfindel |
| 6 | **the ford** | `6258, 146, -3408` | 1-5 the beryl held aloft | Glorfindel | the water and the shoal the beryl is raised at |
| 7 | **back to Rivendell** | `6591, 198, -3465` | 1-6 | - | Glorfindel takes the news of the stone |
| 8 | **back to Thorenhad** | `4647, 117, -3315` | 19 Regaining the Trail | Glorfindel; answered by Elladan | Elladan sends the stone to the caves |
| 9 | **Bandrith's crag** | `4476, 115, -2443` | 1-8a Hiding in the Dark | Elladan | the crag, the way in, and a cave troll on its deepest floor |
| 10 | **Hoklond's crag** | `4584, 117, -2477` | 1-8b | - | the same, its own troll |
| 11 | **Sholdroth's crag** | `4524, 117, -2395` | 1-8c | - | the same, its own troll |
| 12 | **back to Thorenhad** | `4647, 117, -3315` | 1-8d | - | Elladan refuses the stone short of three tokens |
| 13 | **Barachen's fire** | `4819, 120, -2887` | 20 Knowledge of Giants I | Elladan; answered by Barachen | Barachen's camp, Barachen at its fire, its stone at `4813, 120, -2888` |
| 14 | **the valley of the giants** | nowhere fixed | 21 Knowledge of Giants II | Barachen | **the Giant, stood up ahead of you** - a quarry, not a place |
| 15 | **back to Thorenhad** | `4647, 117, -3315` | 21, turn-in | - | Elladan takes the kill |
| 16 | **Rivendell** | `6591, 198, -3465` | 22 Aid of Mirkwood I | Elladan; answered by Elrond | Elrond |
| 17 | **Rivendell**, the guest room | `6591, 198, -3465` | 23 Aid of Mirkwood II | Elrond; answered by Legolas | Legolas |
| 18 | **Matuna's crag** | `4649, 122, -3047` | 24 Aid of Mirkwood III | Legolas | the crag, and **Matuna stood ahead of you** - not at his lair |
| 19 | **back to Rivendell** | `6591, 198, -3465` | 25 Hasten Their Departure | Legolas; answered by Elrond | Elrond closes the chapter |

## The stops, one at a time

### Rivendell - steps 1, 5, 7, 16, 17, 19

| what | where |
| --- | --- |
| the arrival block (`Marks`) | `6591, 198, -3465` |
| the city's pin (`Pins`, the cut's low corner) | `6587, 142, -3736` |
| the milestone (`rivendell.stone`) | `6881, 212, -3512` |
| Elrond, Glorfindel, Legolas | the page stands them: they exist while their page is in hand |
| the valley's folk | the world: six valley Elves at the square, or the planted city's own folk once it stands (`keepValleyStanding`) |

The city is raised by `/tmcity` rather than by `Sites`, so its milestone is the one pin that has no doorway to be
measured from - it is placed on the block above. The ford-to-Rivendell road is held while the city is still going up;
if the road is missing on the west approach, the city is the reason and it is expected.

### Thorenhad, which is Elladan's camp - steps 2, 4, 8, 12, 15

| what | where |
| --- | --- |
| the arrival block and the name (`Marks`) | `4647, 117, -3315` |
| the camp's pin (`Sites.ELLADAN_CAMP`) | `4640, 117, -3313` |
| the camp's stone | `4643, 117, -3315` |
| the keeper's own block (`.keeper`) | `4645, 117, -3308` |
| the road's last block (`.end`) | `4648, 117, -3314` |
| Elladan | the **world** stands him from the camp - `Sites.CAMP_OWNERS` with `SCENERY`'s `Body.KEEPER`, wearing the campaign giver tags |

The name and the build are the same ground, and three of the five numbers are inside eight blocks of each other, which
is why the plan sheet groups them. A world that raises the camp but not the man is a real failure; a man in the right
camp with no page in hand is not.

### the wood ruin - step 3

| what | where |
| --- | --- |
| the arrival block (`Marks`) | `4787, 121, -3059` |
| the build's pin | `4782, 121, -3058` |
| the fallen steed (`.body`) | `4787, 121, -3052` |
| the road's last block (`.end`) | `4787, 121, -3058` |
| the steed | the **world**: `SCENERY`'s `Body.STEED`, tag `tolkienmobs:fallen_steed` |

The page is a location page, so the ruin has to be walkable into: the wall the page sends you to is the arrival block,
and the horse lies seven blocks north of it.

### the ford - step 6

| what | where |
| --- | --- |
| the name's pin | `6258, 146, -3408` |
| the road's marker beside it | `4971, 118, -3075` |

There is no build here and no body. What must be there is water and the walkable shoal the beryl is raised over - a
ford answers before any span does, so a bridge standing here would be the fault, not a missing one.

### Barachen's fire - step 13

| what | where |
| --- | --- |
| the arrival block and the name | `4819, 120, -2887` |
| the camp's pin | `4812, 120, -2885` |
| the camp's stone | `4813, 120, -2888` |
| the keeper's own block (`.keeper`) | `4822, 120, -2875` |
| the road's last block (`.end`) | `4820, 120, -2886` |
| Barachen | the **world**, the same way Elladan is stood (`keepBarachen`) |

### the three crags - steps 9, 10, 11

Each crag is written down twice, and the two numbers are thirty blocks apart on purpose: the **pin** is the corner the
33-by-34-by-33 box is laid from, the **mark** is the block a walker stands on at the tunnel mouth - the pin's x + 16
and z + 34, two courses out from the south face.

| crag | pin | arrival block, road end and mouth |
| --- | --- | --- |
| Bandrith (`troll_cave`) | `4460, 112, -2477` | `4476, 115, -2443` |
| Hoklond (`troll_cave_2`) | `4568, 116, -2511` | `4584, 117, -2477` |
| Sholdroth (`troll_cave_3`) | `4508, 115, -2429` | `4524, 117, -2395` |

The bodies are the **page's**: `keepCaveTroll` stands one troll per player, named for the cave, on the deepest floor of
the crag that player is at. A troll in the wrong crag, or two of them, is the bug; a crag with no troll until the page
is in hand is not. The cave's mouth only opens for a player carrying a page, so a sealed mouth with no page is right.

### Matuna's crag - step 18

| what | where |
| --- | --- |
| the crag's pin (`troll_cave_4`) | `4633, 122, -3081` |
| the arrival block and road end | `4649, 122, -3047` |
| Matuna | the **page**: `keepMatuna` -> `standMatunaUp` |

Matuna is the one body in the chapter that is **not** at his lair: his page stands him on the ground ahead of the
player, the way the Giant and the rest of the quarries arrive. Standing at the crag and finding nothing is the expected
result; the test is that he appears ahead of you when the page is taken, not that he waits at `4633, -3081`.

## The towns on the way - not on the page line, but on the ground

The chapter never sends you to any of these, so none of them can fail a page. They are here because they are the rest
of what is confirmed, and because a town with no folk or no stone is worth knowing about before chapter two uses one.

| town | arrival block | build pin | milestone | who stands there |
| --- | --- | --- | --- | --- |
| Hobbiton | `1056, 85, -2721` | `1103, 81, -2529` (name), hall `1037, 84, -2479` | `1099, 81, -2524` | the world: the village's own named villagers, raised with the cut |
| Michel Delving | `143, 100, -2746` | `-40, 104, -2740` | `-34, 104, -2746` | no folk of its own yet |
| Bucklebury | `1383, 98, -3184` | `1380, 95, -3432` (name), hall `1315, 87, -3558` | `1483, 93, -3225` | no folk of its own yet |
| Bree | `2276, 107, -3322` | `2065, 101, -3376` (name), hall `2030, 101, -3373` | `2031, 100, -3374` | the world: twenty (`Bree.FOLK`, tag `tolkienmobs:bree_folk`) and **Barliman**, who comes up with the raise from the `Bree.BARLIMAN` pin at `2286, 108, -3329` |
| the Forsaken Inn | `3411, 153, -2740` | the medieval village `3391, 136, -2807`, its name `3462, 136, -2756` | `3480, 153, -2747` | no folk of its own yet |
| Weathertop | `3243, 182, -2812` | the name `3241, 146, -2813`, the hill's pin `3181, 146, -2873` | none | no body |

Two of these want a second look even when nothing is missing: Bucklebury's arrival block is 246 blocks north of the
ground its name-pin was written on, and Barliman is the one body in the whole list that needs a pin to exist at all.

## What is allowed to be absent

- **Any page-stood body, with the page not in hand.** Elrond, Glorfindel, Legolas, Elladan's answers, Matuna, the cave
  troll, Gimli, Gloin, Dugorim and the wraith are all stood by a player carrying their page. Look again with it.
- **Matuna at his crag.** He is stood ahead of the player, not at the lair.
- **A crag's pin being thirty blocks from its mouth.** That is the design, not a drift.
- **The sealed mouth of a crag** with no page in hand.
- **The Rivendell road** while the city is still being raised - it is held until the last band is down.
- **The ford-to-Rivendell bridge pieces** if the road was planned without them: a ford wades, and the standard bridge
  is the fallback rather than the fault.

## What to report back

One line per stop that failed, with all six of these, in the order you found them. The first failure is the valuable
one - stop and write it down rather than trying three fixes at once.

1. **Which step and which page.** "Step 9, page 1-8a, Bandrith" - not "the caves".
2. **Where you were standing**, from F3, and whether `/tmtp <name>` put you there or you walked.
3. **What you expected and what was there.** The block from the tables above, and the block you saw: a build's four
   corners if it is standing somewhere else, or "nothing".
4. **If a body is missing:** whether the page was in hand, and what the nearest thing of that kind says its tags are -
   `/data get entity @e[type=tolkienmobs:entityttmelf,limit=1,sort=nearest] Tags` (swap the type; the campaign tags are
   the `campaign_*` ones). A screenshot of the camp from the doorway is worth more than the tags.
5. **If a build is missing or wrong:** the last thirty lines of `run/logs/latest.log` around the moment you arrived, and
   the output of `/tmpin list`. A world that already holds its own pin for that key will not be moved by a change to
   `Pins.SOURCE`, and that is the first thing to rule out.
6. **Which world.** New from this build, or a save carried over. This decides almost everything about how to read the
   rest of the report.

A short form, if it is easier to keep as you walk:

```
step / page:
stood at (F3):
expected:
found:
page in hand: yes / no
log tail + /tmpin list:  (paste)
world: new from <build> / old save <name>
```

## The one reading still open

Gundabad's milestone is at `5584, 190, -6830`, the ammolite in the gate's facade, rather than at the jump's own block
`5578, 190, -6833`, which is inside solid stone. The code says the facade and `docs/next-up.md` says the facade is the
open reading. It is chapter two's stone, not chapter one's, so nothing here depends on it - but if you are at the gate,
the block the stone actually stands on is the answer that settles it.

**Not seen in a world:** this sheet, like the tables it is drawn from, is the code read against itself.
