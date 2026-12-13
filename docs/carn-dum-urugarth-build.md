# The Urugarth compound, as laid

**What this is.** The owner laid his compound on the shelf map in his editor and saved it back into
`docs/images/carn-dum-compound-true-size.psd`. This card reads that file and writes the compound as a
plan a builder can follow: every piece, its ground, and the order to build it in. Then it says what
the last pass added and what still does not fit.

**Done, 13 December 2026.** The owner walked the compound and closed the shelf. The table in
`CarnUrugarth` raises it, the street stands on one course, and the one fault he named - the barrow a course low - is
the table's own now: `Lot` carries the courses a piece is lifted by, and the barrow's lot says one.


**How it was read.** `tools/carn_compound_read.py` opens the file, drops the two map layers, and
matches each of the other 80 layers to a piece of the kit: its pixels against the piece's blocks, in
four turns and their four mirrors. Every layer matched. The lowest fit is 70%, on the three road
T-pieces; a road carries little detail, so a near neighbour looks alike. Every other layer fits at
80% or more. `docs/images/carn-dum-compound-named.png` is his compound with a box on every piece,
coloured by kind: blue for street, red for building, green for fitting.

## The pieces he used

| Piece | Side (blocks) | Count | Ground |
| --- | --- | --- | --- |
| `carn_road_straight` | 10 by 16 | 38 | 6,080 |
| `carn_house_timber_a` | 17 by 16 | 8 | 2,176 |
| `carn_road_corner` | 10 by 10 | 6 | 600 |
| `carn_dum_farmhouse` | 27 by 20 | 4 | 2,160 |
| `carn_plaza_spire` | 7 by 7 | 4 | 196 |
| `carn_dum_barracks` | 32 by 41 | 3 | 3,936 |
| `carn_dum_storehouse` | 16 by 16 | 3 | 768 |
| `carn_road_t` | 16 by 16 | 3 | 768 |
| `carn_siege_tower` | 9 by 19 | 3 | 513 |
| `carn_house_timber_b` | 20 by 16 | 2 | 640 |
| `carn_house_timber_c` | 18 by 18 | 2 | 648 |
| `carn_hold_mouth` | 34 by 30 | 1 | 1,020 |
| `carn_barrow` | 27 by 25 | 1 | 675 |
| `carn_road_cross` | 10 by 10 | 1 | 100 |
| `carn_town_well` | 12 by 14 | 1 | 168 |
| **Total** | | **80** | **20,448** |

## How full the shelf is

| Ground | Blocks | Share | The card's rule |
| --- | --- | --- | --- |
| Buildings | 11,861 | 39% | 45% |
| Streets | 7,548 | 25% | 20% |
| Fittings | 1,039 | 3% | - |
| Open ground | 10,347 | 34% | 35% |

**The verdict.** The compound sits 6 points under the rule on buildings and 5 over on streets. That
reads true: his streets are 10 wide and run the full length of every block, which a fort wants, and
the eight timber houses in one row are as tight as a lower city gets. His open ground is the west
yard, the strip each side of the gate street, and the north-east shoulder - a third, as the card
asks.

**The pieces take 66% of the shelf.** The shelf holds 30,795 blocks inside its wall, so 20,448 is
two thirds. The compound spans **204 by 243 blocks**, nearly the whole shelf. That is a full fort,
not a crowd: the card's own shares leave a third open, and his piece count does the same.

## The rows, in build order

**1. The streets first**, because every other piece stands against one. They are **48 road pieces**:
38 straights, 6 corners, 3 T's and 1 cross, all 10 wide. Six runs carry the compound:

- **The main street**, west to east, 4,105..4,269 by -7,770..-7,760, with the cross at 4,148 and a
  corner at its west end.
- **The plaza's north street**, 4,065..4,157 by -7,881..-7,871, with a corner at each end.
- **The middle street**, 4,065..4,147 by -7,839..-7,823, with a corner at its west end and a T where
  it meets the upright.
- **The upright between the barracks**, 4,148..4,157 by -7,871..-7,743.
- **The south street to the gate**, 4,181..4,190 by -7,742..-7,701.
- **The north approach**, 4,123..4,132 by -7,912..-7,881, with a T at its south end.

The other pieces join these: the two straights at 4,158 and 4,165 by -7,742, the upright at 4,105
from -7,823 to -7,771, the west edge at 4,065 from -7,871 to -7,840, and the T at 4,142 by -7,842.

**2. The keep and its approach.** `carn_hold_mouth` stands on the north tip, 4,111..4,144 by
-7,943..-7,913, its gate to the south. Four `carn_plaza_spire` mark the approach: 4,115 and 4,135 by
-7,904, and the same two by -7,889. The approach street runs between them.

**3. The house block.** Eight `carn_house_timber_a` stand in four columns by two rows, 4,075..4,147
by -7,871..-7,839, with one block between neighbours. This is the densest row: 17 by 16 each, and
touching, as the card's lower city wants.

**4. The barracks.** Two stand in a line across the shelf at 4,070 and 4,116 by -7,829, each 32 by 41,
with a T junction in the 14-block gap between them and their fronts to the south. The third is turned
a quarter at 4,158 by -7,801, 41 by 32, its back to the east street.

**5. The stores and the timber houses.** Three `carn_dum_storehouse` at 4,086 and 4,116 by -7,788
and at 4,133 by -7,760. `carn_town_well` at 4,134 by -7,786. Two `carn_house_timber_b` at 4,158 by
-7,819 and -7,835. Two `carn_house_timber_c` at 4,158 and 4,176 by -7,760. Three `carn_siege_tower`
at 4,105 and 4,118 by -7,760 and at 4,129 by -7,741.

**6. The east ground.** Four `carn_dum_farmhouse` stand two by two at 4,199 and 4,227 by -7,790 and
-7,760, turned a quarter, so each is 27 by 20. `carn_barrow` stands east of them at 4,197 by -7,736,
27 by 25.

## What the rows still get wrong

- **Two farmhouses stand over the wall.** The west one at 4,199 reaches x 4,225 and puts 2 blocks on
  the wall; the east one at 4,227 reaches x 4,233 and puts 4 blocks on it. Move the pair 6 blocks
  west and the wall is clear.
- **The gate street ends 2 blocks into the wall.** That is the gate passage, and the shelf's own gate
  is there, so these 2 blocks are the opening, not a fault.
- **27 pairs overlap.** Fifteen are a road on a road, by 1 to 3 blocks where one piece meets the
  next: that is how a street is laid. The other twelve are a building or a spire lapping a street by
  4 to 20 blocks, and they read as a building standing on the pavement. None is a building inside
  another.

## What the last pass added

`tools/carn_compound_decor.py` keeps his picture and stands 16 small pieces on it. Each one is a
separate layer in `docs/images/carn-dum-compound-decorated.psd`, so he can turn one off or move it.
`docs/images/carn-dum-compound-decorated.png` shows the same picture with a green outline and a
number on each addition.

| # | Piece | At (x, z) | Side | Why there |
| --- | --- | --- | --- | --- |
| 1 | `carn_road_arch_point` | 4,120, -7,894 | 16 by 2 | over the keep's approach |
| 2 | `carn_road_arch_point` | 4,178, -7,706 | 16 by 2 | over the gate passage |
| 3-6 | `carn_brazier_post` | 4,121 and 4,134 by -7,892; 4,179 and 4,192 by -7,704 | 1 by 1 | the four corners of the two ways in |
| 7-10 | `carn_banner_post` | 4,174 and 4,194 by -7,708; 4,117 and 4,138 by -7,897 | 3 by 3 | inside the gate and on the approach |
| 11-14 | `carn_banner` | on the centres of the four posts | 1 by 1 | one banner to a post |
| 15-16 | `carn_bone_pile` | 4,199 and 4,211 by -7,710 | 3 by 2 | at the barrow's south side |

**The arch is the piece he could not tell apart.** It is 16 by 2 blocks with 12 clear, so one spans a
10-wide street and leaves a block at each side. It stands over a road, which the tool counts as a
street on a street, not a fault. Only the two ways in fit one: on the east and west roads a building
stands one block from the street's edge, so the arch's arms would land in a wall. Those two arches
wait for the roads outside the compound.

**The total.** The 16 additions take 116 blocks, so the compound goes from 20,448 to 20,564, still
67% of the shelf. None of them crosses the wall and none touches a building.

## The world raises it

**The compound is a table now, and the world lays it.** `tools/carn_compound_java.py` reads the same file,
adds the fittings, and writes the 92 pieces into `CarnUrugarth.LOTS`: the 80 he placed and 12 fittings -
two `carn_road_arch_point`, four `carn_brazier_post`, four `carn_banner_post` and two `carn_bone_pile`.
`Sites.compound` stands each one when a player comes within 160 blocks, so the compound fills in as it is
walked and no command is typed. The four `carn_banner` layers are not in the table, because
`carn_banner_post` already carries its banner: the cloth comes with the post.

**A lot is a corner, not a plot.** Each line gives the piece, the block of its west and north corner, and
its turn. The height is not written down: a piece stands on the lowest ground under its own footprint, the
way every other build in the world does. A piece is laid once and its record is kept, so a second approach
finds it standing.

**The street is one course, not a step per piece.** He drew the streets as pieces that overlap, and a piece
measured on the ground under an overlap is measured partly on the fill of the piece beside it: it reads a
course low, and several joins came out stepped on 13 December 2026. Every street piece stands on the
street's one level now - the course most of the street's laid pieces stand on, or on a first look the
highest ground under the street pieces in reach. A street piece found a course under that level is laid
again on it, and the old copy stays under the new one and out of sight. Buildings keep the lowest ground
under their own footprint.

**The table is his drawing, unchanged.** The two farmhouses at 4,199 and 4,227 by -7,790 put 2 and 4 blocks
into the shelf's wall. The gate street's 2 blocks at x 4,190 are the gate passage, not a fault. The tool
names both on the run that writes the table.

**Verified:** `./gradlew compileJava -x createMinecraftArtifacts` exits 0, and the tool's checks pass -
every template the table names is in the pack. **Not seen in a world:** no piece is raised yet, so the seat
under each piece, the turns and the two farmhouses in the wall are the first look's to say.
