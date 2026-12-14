# Himbar - the plan, before anything stands

Written 9 December 2026. `docs/carn-dum-region.md` names the town and the pieces it takes; this file is the plan
on the drawn ground it would stand on: the wall line, the gate, the streets, the four house bands and their
plots, the hall and the well. **Nothing is placed and nothing is pinned.** `docs/images/carn-dum-himbar.png`
draws it, and `tools/carn_himbar_plan.py` makes that sheet.

## The layout on the shelf the world raises, 14 December 2026

**One layout, and it is his.** The plan is the owner's own adjustment of the file,
`carn-dum-himbar-true-size-owner.psd`. His town stands as he left it: six rows of houses that touch wall to wall,
the main street from the north down to the ring's south gate, the cross streets, his T in front of the gate, his
three more arch points, his five plaza spires, his five braziers, his five siege towers and his five trebuchets.
Both tools in `tools/` read that one file, so the pictures and the layered file cannot drift apart.

**What this round added on top.** Three `carn_banner_post`, each with its `carn_banner`, on the west side of the
main street at 4,523 by -7,972, 4,523 by -7,913 and 4,524 by -7,880. Three `carn_bone_pile` in the gaps between
houses at 4,592 by -7,975, 4,561 by -7,941 and 4,576 by -7,882. With the four posts and four piles his file
already held, the town has **7 banner posts and 7 bone piles**.

**186 pieces:** 177 from his copy and 9 added here. The layered file holds **188 layers** - his 179, then one for
each added piece.

| what | ground |
| --- | --- |
| the rows of houses | six bands, from 4,452..4,663 by -7,865..-7,845 at the south to 4,532..4,586 by -8,020..-8,000 at the north |
| the main street, 10 wide | 4,530..4,539, from -8,020 down to the forecourt at the gate |
| the cross streets, 10 wide | one after each row, with a `carn_road_cross` at each meeting |
| the T in front of the gate | where the owner set it, its stem at the gate |
| the forecourt at the ring's gate | 4,430..4,668 by -7,844..-7,835 |
| the spires, braziers, arches, siege towers, trebuchets | where the owner put them |
| the banner posts and the bone piles | his four at the gate and the forecourt, and three more on the street and between the houses |

**What the tools check.** Both tools read the save's own ring wall and the 148 flat. `carn_himbar_dense.py` lays
every box on that ground and counts the pieces that stand off the flat and the pieces that come inside the two
blocks kept clear of the wall: **0 stand off the flat, and 8 stand inside that line** - eight of his pieces stand
closer to the ring than the rule asks. `carn_himbar_psd.py` checks each added piece against every layer of his, so
no new piece meets one of his, and it reads the file back: 188 layers, every one at its place, 0 pixels different
from the merged picture.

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

**The plan picture is the same layers.** `docs/images/carn-dum-himbar-dense.png` comes from
`tools/carn_himbar_dense.py`, and that tool opens the same layered file: it pastes each layer at its own place on
the 148 flat in cream, the bank in green and the ring wall in dark stone, then adds the grid, the gate label and
the counts. So the plan picture, the true-size picture and the layered file show one town, and there is no second
layout in the repo.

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
../.venv-audio/Scripts/python.exe tools/carn_himbar_dense.py   # the plan picture, drawn from the layered file
../.venv-audio/Scripts/python.exe tools/carn_himbar_psd.py     # his file finished: the layered file and the flat pictures
../.venv-audio/Scripts/python.exe tools/carn_himbar_java.py    # the table the world raises, from the same file
```

**The world raises it now.** `tools/carn_himbar_java.py` reads the layered file and writes `CarnHimbar.LOTS` - 186
lots, one for each piece: the template, the block of its west and north corner, and its turn. `Sites.scenery` reads
that table the way it reads Urugarth's, so the world stands Himbar piece by piece as a player comes near it, and a
piece is put down once.

**Why nothing generated before.** The world held no table for this town. The 25 old `Sites.PLOTS` still in the
file are not it, and they are inside the box the owner is laying by hand (`Sites.byHand`), so that pass skips them.
There was nothing for the world to raise at Himbar at all.

**The roads, 14 December 2026.** His first look found two faults, and both were in the pass, not in his drawing.

- **Every road stood two courses over grade.** The pass took a street's level from the *highest* ground under the
  road pieces it could reach, so one raised block anywhere lifted the whole town. It now takes the *lowest*, and a
  road never stands above its own ground. A copy already laid above the level is taken out of the world and left to
  be laid again, so a town built before the fix pulls down to the grade on the next walk through.
- **The junctions were covered by plain roads.** The table was sorted by template name, which put the crosses down
  before the straights, and a straight laid over a crossing wins. Straights now go down first and the crossings, the
  T and the arches after them.

The grade is asked for by the table. `Sites.lots` takes a flag: Himbar's table asks for the grade, Urugarth's does
not. Urugarth's compound was walked and accepted with its roads where they stood, so it keeps the highest ground under
its street pieces and none of its roads is cleared.

**A town already laid comes down too.** The fix above only changes how a road is laid. The world writes a note on
each piece it lays and passes by a noted piece, so the town in the save kept its roads two courses high. `Sites.regrade`
now takes a road, and each brazier, banner post, banner, bone pile and plaza spire standing on one, out of the world
and drops its note when the player walks near it. The pass then lays it again on the ground. The ground it uses is the
course the town's houses stand on: a house is not on the street, so its note is the ground itself, and the fill under
a high road reads as ground like any other earth. Only Himbar's table asks for the grade, so Urugarth is left alone.

**The road comes back in the same pass.** He walked the town on 14 December 2026 and the roads were taken out and
still out several minutes later. The strip and the laying are one pass, but the laying waited on the scan below,
and a note, a level still read from the roads not yet reached, or a copy standing a course over could each hold
the road back. Now `Sites.regrade` lays the piece again as soon as it has stripped it, on the town's course, with
no check against a copy. The strip also stops at that course, so it never takes the ground the town stands on.
A note is written whether or not the blocks went down, so a road can be noted on the grade and still be absent.
Once a session the pass looks at each road noted on the grade, and a road that is not there is laid again.

**The area is cleared, 14 December 2026.** The owner asked to stop patching the standing town and clear the
ground instead. The whole 148 lobe is out of the save - 529 chunks out of x 4,394..4,736 by z -8,096..-7,744
in `tolkienmobs/arda`, with a chunk of margin - so the ground is made again from the seed, and the town's 186
notes are out of `sites.dat`, so every piece is laid again as a player walks near it. The Himbar ring's mark is
out of `contour_marks.dat`, so the wall lays again on the rim its record gives. The files are backed up under
`run/chunk-trim-backup/20261214-060906/`. Urugarth, the castle, the curtain and the other three rings are
untouched.

**The roads came out a course too deep, 14 December 2026.** He walked the rebuilt town and every road sat a course
under the grass. The grade had been fixed to read the *lowest* ground under a road piece, and that fix went a course
too far: one low column under any reachable run took the whole street down to it, and the scan also dropped each
piece onto its own lowest column. `Sites.streetCourse` counts the columns under the street pieces in reach and takes
the *commonest* course, with a tie going to the higher one, and a street piece stands on that one course while the
fill under it closes the dips. `Sites.regrade` now puts right a road noted under the course as well as one over it,
so the standing town is lifted on the next walk with no second wipe. The street's level is read after that pass, so a
road just lifted is not read at the course it came from. Urugarth's accepted streets are untouched.

**The deck stood in the soil, 14 December 2026.** He walked the second build and every road was a course too deep
again. The grade was right and the seat was not: a street tile is two courses, its row 0 is the deck, and the pass put
that row in the ground's own course, so the deck stood level with the soil block and under the grass beside it.
`Sites.STREET_SEAT` is that one course. `Sites.streetCourse` counts the commonest ground course under the street
pieces in reach and adds the seat, `Sites.regrade` relays a standing road onto the town's course with the seat over
it - no strip, because the old copy is under the new one - and a piece that stands too high is stripped down to that
course and no further. Urugarth is untouched: it does not ask for the grade, and its level stays the highest ground
under its pieces.

**Seen in a world, 14 December 2026:** the owner walked the town on build `ef193941` and found it all loaded
correctly - the ground, the ring, its gate, the streets and their deck. Himbar is closed.

**Every world raises it the same way.** The layout is a table and not a save's: `Sites.scenery` calls `Sites.lots`
with `CarnHimbar.LOTS` in every Arda world, so a new world lays the same 186 pieces as a player comes near them. The
cleared chunks and the dropped notes of 14 December were the repair of one save, and no new world needs them.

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
- **The road fix is seen in a world.** The owner walked the town on 14 December 2026: the streets stand on the
  town's course, the crossings sit on top, and the town loads whole.
