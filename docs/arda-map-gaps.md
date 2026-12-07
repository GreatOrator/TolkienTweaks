# Arda's drawing against the reference map — the cells that are off

`ArdaMap.draw()` is the whole of Arda's geography: every country's cells, its anchor, every place the
catalogue surveys and every site the campaign pitches. It was laid out from `middleearth.jpeg` (10000 x
5455, untracked, kept in the repo root for reference) by eye, and the east and south of the drawing sit a
few cells east and south of where that map puts them. None of it touches chapter one, which is laid in
the Trollshaws — three cells wide, against the Misty Mountains, unaffected by any of the shifts below — so
the drawing was left alone rather than moved under every anchor for no chapter's benefit.

This file is the list of what is off, measured cell by cell off a 512-block grid laid over the reference
map, so that a chapter which walks into one of these countries can fix that country before it starts
surveying ground in it. The grid is the map's own: column 0 is the west edge and each cell is
`ArdaMap.CELL` (512 blocks) across.

## Re-measured against the reference the masks came from

The table below was measured against `middleearth.jpeg`, a hand-placed map that is not in this repository.
The reference that *is* here is `Reference/ME_Terrain_albedo.png` plus `Reference/work/calibration.json` -
the painted terrain the rivers, lakes, mountains and heights were all cut from - so the drawing was measured
against that instead. `tools/arda_grid_overlay.py` renders each eastern country's cells over it (the result
is `build/arda-grid-overlay.png`) and the answer is that the fills are already where the reference puts the
ground they name:

- Mirkwood's cells sit on the drawn forest, Gladden's strip on the Anduin's valley, and the Iron Hills' on
  the brown hills north-east of it.
- Rohan's cells sit on the grassland below the Misty Mountains' southern end.
- Mordor's on the ash plain, and Nurn's on the ground below it.
- The Sea of Rhun is at columns 41-46, rows 17-22, inside Rhun's own cells and its eastern edge - not at
  columns 33-36, rows 12-15, which is what the table below records.
- The Sea of Nurnen falls inside the cells Nurn already holds, columns 37-43, rows 27-29.

So the numbers below are a property of the *other* map's calibration, not a defect in the drawing: moving
the fills by them would carry every eastern biome off the ground and the water the masks draw. No fill was
moved. Anyone restoring `middleearth.jpeg` should re-run `tools/arda_grid_overlay.py` against it before
believing a number in that table, and should not move a country on the strength of the table alone.

## The shifts, in cells

"Reference" is what the map shows; "drawn" is what `draw()` fills today. The measured error is within
one cell either way, because the map's own cell edges are not quite the drawing's.

| country | drawn (columns, rows) | reference (columns, rows) | off by |
|---|---|---|---|
| Mirkwood | 27–33, 5–18 | 25–31, 5–18 | 2 east |
| Sea of Rhûn | 40–43, 12–15 | 33–36, 12–15 | 7 east |
| Iron Hills | 35–41, 6–7 (and 35–36, 11–12) | 30–34, 6–7 | 5 east |
| Rohan | 23–29, 20–24 | 20–25, 20–24 | 3 east, 1 too wide |
| Mordor (Gorgoroth) | 37–44, 24–26 | 32–38, 24–26 | 5 east, 1 too wide |
| Nurn | 37–43, 27–29 | 34–37, 27–29 | 6 east, 7 wide against 4 |
| White Mountains | 11–34, 25–26 | 18–27, 25–26 | 7 too far west, 7 too far east |
| Ered Luin (Blue Mountains) | 3–5, rows 4–21 | 3–5, rows 2–9 | runs 12 rows too far south |
| Harad's eastern strip | 44–47, 4–35 | nothing there | invented |

The pattern is one offset, not nine mistakes: everything drawn east of the Misty Mountains is a couple of
cells east of the map, and the further east it lies the further it has drifted — two cells at Mirkwood,
five at the Iron Hills and Mordor, seven at the Sea of Rhûn. The south of the drawing is low by two or
three rows in the same way. There are two shape errors as well as the shifts: the White Mountains are a
24-cell wall where the map draws a 10-cell one, and Ered Luin runs the length of Eriador's coast instead
of stopping at the Gulf of Lune.

**What the fills hold today, checked 7 December 2026.** The drawn column above was measured some time ago,
and the map has moved under it. Read off `ArdaMap.cellCountry` - the grid `draw()` fills, cell by cell, not
the reference - the countries now hold: Mirkwood columns 27-33 by rows 7-18 (the table says rows 5-18), Rohan
21-29 by 20-26 (23-29 by 20-24), Nurn 36-43 by 27-30 (37-43 by 27-29), the White Mountains 11-29 by 24-28
(11-34 by 25-26), the Blue Mountains 3-6 by 9-21 (3-5 by 4-21), the Iron Hills 35-39 by 6-12 (35-41 by 6-7
and 35-36 by 11-12), and Mordor 37-44 by 24-26, which matches. The Sea of Rhûn, the Iron Hills' two pieces
and Harad's eastern strip are drawn inside those countries rather than as countries of their own, so their
rows here are left as they were and cannot be checked this way. None of the reference columns has been
re-measured, so the "off by" column is now measured against a drawing it no longer describes: it wants
re-cutting against `Reference/` before anyone moves a fill on the strength of it.

The eastern Harad strip is the one place the drawing invented land: `fill(map, Country.HARAD, 44, 4, 47,
35)` paints four columns down the whole eastern edge, so the far east of the world is Haradwaith from
Forodwaith to the southern sea. It is there because Rhûn's own fill stops at column 43, and something has
to be east of it; the map draws open country and the sea there.


## What the reference does not draw at all

The cell offsets above are places the drawing puts a cell or two from the canon map. This is the other kind of
gap: places canon makes unmissable that the reference has no geometry for at all. None of them can be fixed by a
fill - a fill moves a country, it cannot invent a lake - so they are written here to be redrawn, not hunted for in
`draw()`.

**The masks are faithful to the reference.** Each gap was checked in the baked masks (`rivers.png`, `lakes.png`,
`height.png`), in the painted layers the masks were cut from (`Reference/ME_SimpleTopoTerrain_Rivers_albedo.png`,
`ME_SimpleTopoTerrain_Lakes_albedo.png`, `ME_Terrain_albedo.png`), and in a coarse water map of the whole area in
both. In every band below the mask and the painted river layer agree character for character, so these are gaps in
the drawing itself, not a bake that dropped a river.

| what | where it should be | the masks | the painted reference |
| --- | --- | --- | --- |
| **Mirrormere (Kheled-zâram)** | the Dimrill Dale, x 6,144-7,808 by z -3,776..-2,432; the lake belongs at the dale's head below Moria's east gate, about x 6,400-7,000 by z -3,000..-2,700 | no river within 583 blocks and no lake sheet within 3,932; `height.png` has no hollow either - the ground inside the dale runs 158-191 against a 129 low in the ring outside it | no river pixel within 819 blocks and no lake pixel within 5,608 |
| **Hoarwell (Mitheithel)** | from the Ettenmoors south past the Trollshaws' east side to the Bruinen and Tharbad, about x 3,400-4,800 by z -6,300..-2,400 | a stub only: some 600 blocks of channel out of the northern lake at x 4,200-4,700 by z -6,300..-5,800, then nothing - 1,581 blocks to the nearest water from the middle of the missing course at (3,400, -4,800) | the same stub and the same emptiness; 2,226 blocks to the nearest painted river |
| **Carnen (Redwater)** | from the Iron Hills south to the Celduin, about x 14,000-15,500 by z -6,700..-5,000 | the band x 13,400-16,600 by z -7,600..-4,400 is empty down to z -5,112, where the Celduin passes and turns east; 1,322 blocks to the nearest water from (14,500, -6,300) | empty in the same band; 1,863 blocks to the nearest painted river |
| **Harnen** | from the Ephel Duth south-west to the sea east of Umbar, about x 11,000-13,000 by z 4,800..7,600 | the interior of Near Harad, x 10,800-13,500 by z 5,400..7,100, is empty; the only water is the Poros at about z 5,300 and short coastal streams where the sea starts at about z 7,300 - 906 blocks to the nearest water from (12,400, 5,800) | empty in the same interior; 1,287 blocks to the nearest painted river |

**How this was measured.** The masks were read at their own bake (8 blocks to the pixel, west edge -5,120, north
edge -10,240, water at the bake's threshold of 77). The painted layers were read through
`Reference/work/calibration.json` - 3.954 blocks per 8192-pixel in x, 4.018 in z, origin (-7,546, -13,561) - with
a pixel water where all three channels are over 200. Distances are Euclidean from the canon point to the nearest
water pixel in each layer, taken with `scipy.ndimage.distance_transform_edt` and scaled by the blocks per pixel.
The bands were then printed as 128-block cells, one character a cell, water if any pixel in the cell is water, for
the mask and the painted layer side by side: the Carnen band, the Hoarwell band, the Harnen band and the northern
Anduin all agreed character for character. The georeference was checked first on rivers the layers do have - the
Anduin 25 blocks in the mask and 34 in the painted layer, the Brandywine 0 and 0, the Greyflood 91 and 122, the
Lune 222 and 317, the Celduin 36 and 63, and Evendim 0 in both lake layers - so the empty bands are the drawing's
and not the measurement's.

**What it records, plainly.** The Mirrormere is the odd one out: it is small enough that the same kind of local
patch the Gundabad pass and Imladris' valley are - a lake sheet of forty to sixty cells, or a hand-laid basin -
could carry it. The other three are 1,000 to 3,000 blocks of missing line, and a hand-laid river at that length
would be a redraw of the reference in code; they want the reference drawing itself (a channel drawn for the
Hoarwell, a line for the Carnen, a line for the Harnen) and then a re-bake of the masks the change touches.

**Two things that go with this.** Nen Hithoel is drawn, but only as a wide oval in the river mask - x 8,744-9,336
by z 1,228-1,385, with no lake sheet and river-level water - which is written up in `docs/next-up.md` under
Rauros. And the height cannot be used to look for a missing lake: for all six drawn sheets the lowest ground
inside the sheet equals the lowest ground in a 300-block ring outside it, so the level comes from the sheet and
never from a drawn hollow. The one unnamed body that is drawn in the river layer with no sheet is in northern
Eriador at about x 2,400-3,100 by z -7,800..-7,050, with a channel leaving it south-east to about x 4,700 by
z -5,800 - the stretch recorded above as the Hoarwell's stub.

**Nothing was changed.** No mask was re-baked and no fill moved; this is a reading of the reference, kept so the
first session that wants one of these landmarks starts from a redraw rather than a search. **Not seen in a
world:** the drawing and the reference layers only.

## What fixing one of these has to carry

Nothing is pinned in any of these countries yet — every hard location the campaign has is in the
Trollshaws, and Angmar's anchor (4,352, -7,424) is unaffected by any of the above — so a country can be
moved today without moving a single build. A move still has to carry four things:

1. **The fills themselves.** Most of these are one `fill(...)` in `draw()`; the White Mountains' width and
   Ered Luin's length are a changed range rather than a shift, and the Harad strip is a line to delete.
   Countries that share a border have to move together (`RHUN` and its sea, `MORDOR`, `NURN` and the Ash
   Mountains' ring, `ROHAN` and the White Mountains), or a shift opens a one-cell seam of sea between them.
2. **Every place canon'd to the country.** `Places.CANON` maps a name to a `Country`; none of these
   countries holds a name today, so this is empty work until a chapter adds one.
3. **Every site pinned to the country.** `Sites.CANON_CELL` holds a cell per build; likewise empty for
   these countries. A pinned cell is an absolute column and row, so it does not follow its country: a
   country that moves leaves its pins behind, and the build lands in whatever now stands at that cell.
4. **The comparison itself.** Re-cut the gridded crops of `middleearth.jpeg` and re-render the
   side-by-side before and after, or the next reader cannot tell whether a number is the map's or the
   drawing's.

## Which chapter will walk into each

- **Rohan and the White Mountains** — the Mark, whenever its chapters are written; the notes' Rohan and
  Gondor beats both cross this ground.
- **Mordor and Nurn** — the East front and the campaign's last acts. The castle and arena the campaign
  raises stand in Angmar, so nothing has needed Mordor's cells yet.
- **The Sea of Rhûn and the Iron Hills** — the East front, whose three pages name Rhûn's marches and
  Erebor's levy.
- **Mirkwood** — a Mirkwood chapter (Legolas' hunt, Matuna's lair). Chapter one names Legolas and never
  walks his country, which is why its two-cell shift has not shown.
- **Harad's eastern strip** — the Harad front, whose pages name the sun and Umbar.
- **Ered Luin** — nothing yet; it is the wall between Lindon and Eriador, and Annúminas (chapter seven)
  is the first thing that may want the coast to read correctly.

Nothing here is started. It is written down so that the first chapter to walk into one of these countries
opens with a decision about the ground rather than a discovery about it.
