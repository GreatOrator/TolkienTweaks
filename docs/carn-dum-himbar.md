# Himbar - the plan, before anything stands

Written 9 December 2026. `docs/carn-dum-region.md` names the town and the pieces it takes; this file is the plan
on the drawn ground it would stand on: the wall line, the gate, the streets, the four house bands and their
plots, the hall and the well. **Nothing is placed and nothing is pinned.** `docs/images/carn-dum-himbar.png`
draws it, and `tools/carn_himbar_plan.py` makes that sheet.

## The layout on the shelf the world raises, 13 December 2026

The owner asked for Himbar at the density he laid Urugarth at, then for it to stay inside the shelf the world
makes. Two faults in the first tries brought it here: the box the wall's pins hold (4,446..4,594 by -8,002..-7,888)
is only **66% on the 148 flat**, so a third of the town stood on the bank; and even a box moved onto the flat left
the ring wall and the whole south end untouched. The town is now packed onto the flat itself.

**What the shelf is.** The 148 flat of the pads is a round lobe, and the save shows the ring wall standing on its
rim with its gate in the south, at about -7,821..-7,800. Nothing of this layout is a drawn wall: the ring is the
save's own stone, and `tools/carn_himbar_dense.py` reads it from the save and keeps every foot of every piece two
blocks clear of it.

| what | ground | pieces |
| --- | --- | --- |
| row 1, south of the ring's north wall | 4,532..4,586 by -8,020..-8,000 | 2 |
| row 2 | 4,523..4,622 by -7,989..-7,969 | 5 |
| row 3 | 4,517..4,635 by -7,958..-7,938 | 5 |
| row 4 | 4,502..4,648 by -7,927..-7,907 | 7 |
| row 5 | 4,487..4,667 by -7,896..-7,876 | 9 |
| row 6, the widest, on the south side | 4,452..4,663 by -7,865..-7,845 | 11 |
| main street, 10 wide, north to south | 4,530..4,539 by -8,020..-7,835 | `carn_road_straight`, two arch points |
| six cross streets, 10 wide | one after each row | straights, with a `carn_road_cross` at each meeting north of the gate |
| the T in front of the gate | 4,524..4,539 by -7,844..-7,829 | one `carn_road_t`, bar on the forecourt, stem at the gate |
| the forecourt at the ring's gate | 4,430..4,668 by -7,844..-7,835 | paving only |
| the banner posts | the main street, the gate and the forecourt's ends | 7 `carn_banner_post`, each with its `carn_banner` |
| the bone piles | the gate, the north wall, the east edge, between the houses | 7 `carn_bone_pile` |

**178 pieces, and 39 of them are bodies.** The rows touch wall to wall, as they do in his compound, and the road
pieces overlap on purpose, as his do: the straights are 16 long and step 10 apart, so neighbours share six blocks
and read as one road. A `carn_road_cross` sits over each meeting of the main street and a cross street north of the gate, and a
`carn_road_t` closes the roads off in front of the gate, its bar on the forecourt and its stem pointed at the gate.
The last street has no cross: the T is its meeting, as the owner drew it. The road is 110 straights, 5 crosses,
1 T and 2 arch points. Twenty-one fittings finish the town - seven banner posts with a banner on each, three along the main street's
west verge at rows 2, 4 and 6, two at the gate and two at the forecourt's ends, and seven bone piles: three
between the houses of rows 2, 4 and 5, two at the gate, one at the north wall and one at the east edge. The bodies cover **11,810
of the 40,275 columns the flat holds in this window, 29%** - less of the flat because the flat reaches outside the
ring, and every foot of the town is inside it.

**What the tool checks.** Every piece's footprint comes from its own `.nbt` and is turned in its own frame. The
tool refuses the sheet if any foot of a piece stands off the 148 flat, if a piece comes within two blocks of the
ring wall, if two bodies meet, if a street piece runs into a body, or if a fitting stands in a body, on a street
or against the wall. Each banner is checked to stand on its own post. The row widths are not written down: each row
takes the flat it finds, so a change to the pads changes the town.

**The wall's pins still hold a box off the shelf.** `Pins.LINES` has Himbar's north and south sides at z -8,002 and
-7,894, its returns at x 4,446 and 4,589, and its gate at 4,486. That box is the one the first plan used; it is
66% on the flat, so it stands on the bank where the ring already runs. Moving or dropping those lines moves stone
in a world, so it is not done here.

**Not seen in a world:** nothing is placed.

## At true size, on the town's own ground

`docs/images/carn-dum-himbar-true-size.png` is the same layout at the pieces' real size on the shelf: the save's
own columns, three pixels a block, north up, the ring wall and all, then every piece cut to its tight box and laid
on its block. `docs/images/carn-dum-himbar-true-size.psd` is the layered file beside it, and it is **his file finished**:
every layer of `carn-dum-himbar-true-size-owner.psd` is copied with its name and place, then the three new
banner posts with a banner on each and the three new bone piles go on top - 188 layers. So his own T at the
gate, his three more arch points, his five spires, his five braziers, his five siege towers and his five
trebuchets all stay where he put them. The pieces below are named as the compound's file names them -
`01 carn_road_straight 4530,-8020` - so the stack reads as a build order and any piece can be dragged. The ground
layers are the map alone, so no caption sits under the pieces. The owner's adjusted copy of the file is kept beside it as `carn-dum-himbar-true-size-owner.psd`.
`docs/images/carn-dum-himbar-plan-overlay.png` is the boxes alone on the same canvas,
see-through, to paste over a map as the compound's overlay is. `tools/carn_himbar_psd.py` writes all three, and it
reads the layered file back to check every layer's place and the merged picture.

## Where we stopped, 14 December 2026

The owner asked for a few more banners and bone piles and said the rest looks good. They are in, and the
layered file is ready for him to open and report on.

**What is in the file now**

- **178 pieces:** 39 bodies, 118 street pieces (110 straights, 5 crosses, 1 T, 2 arch points), 21 fittings.
- **7 banner posts,** each with a `carn_banner` on its west and north: four at the gate and the forecourt's ends,
  and three added later along the main street at rows 2, 4 and 5 (4,523 by -7,972; 4,523 by -7,913; 4,524 by
  -7,880).
- **7 bone piles:** four at the gate, the north wall and the east edge, and three added later between the houses
  (4,592 by -7,975; 4,561 by -7,941; 4,576 by -7,882).
- **188 layers, 0 pixels different** when the file is read back and merged: the owner's 179, then nine for the
  three posts with their banners and the three piles.

**To make the files again**

```
cd TolkienTweaks
../.venv-audio/Scripts/python.exe tools/carn_himbar_dense.py   # the layout and the plan picture
../.venv-audio/Scripts/python.exe tools/carn_himbar_psd.py     # his file finished: the layered file and the flat pictures
```

**Still open**

- He has not opened `carn-dum-himbar-true-size.psd` in Photoshop yet. The layered file is now built from his own
  copy, so a change he makes there is kept: put his file back as `carn-dum-himbar-true-size-owner.psd` and run
  `carn_himbar_psd.py` again. The places of the six additions are the `EXTRA_POSTS` and `EXTRA_PILES` tables in
  that tool.
- His own copy also holds five braziers, five plaza spires, three more `carn_road_arch_point`, five siege towers
  and five trebuchets. All of them are in the finished file, because his layers are copied as they are.
- The `Pins.LINES` box for Himbar (z -8,002 and -7,894, x 4,446 and 4,589, gate at 4,486, and the four corners)
  is still where it was. It is 66% on the flat. Moving or dropping it moves stone in a world, so it needs his
  word first.
- **Nothing is placed in a world.** The files are a plan.
