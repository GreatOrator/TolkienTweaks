# Faces

Who wears what, how the renderer finds it, and which files under `textures/entity/` are which.

## How a named body gets its art

`HumanRender.textureFor` asks in one order:

1. **a keeper** at a built camp - `middle-earth/<slug>.png` if it is drawn, else `middle-earth/ranger.png`, else the front's giver cloth below;
2. **a giver** - `middle-earth/<slug>.png` if it is drawn, else the alliance's cloth from `GIVER_BY_ALLIANCE` (which logs a warning when missing), else the variant face;
3. **everyone else** - `middle-earth/<slug>.png` if it is drawn, else the variant face, and the winter one in a cold biome.

The named file is asked for last of all, before the variant face, and only when the body has a custom name - a giver's and a keeper's own file is asked for first, so it wins, but an ordinary named body wears its art too: Barliman Butterbur is a townsman and Arwen is a body of the valley, and neither carries `quest_giver`. An unnamed villager is never looked up, however many files are drawn for the names it might have had.

The slug is the name lowercased, with accents flattened to the letter under them, spaces, dashes and underscores becoming `_`, and everything else dropped: `Glóin` is `gloin.png`, `The Rider` would be `the_rider.png`. A missing named file is passed over in silence - art arrives by degrees - but a missing alliance cloth is logged, because that one is the pack's own promise.

## How an unnamed body gets its face

An unnamed body wears one of the faces drawn for its folk - sixteen for a man, a hobbit, an elf, an orc or a
Southron, ten for a dwarf - and the choice is made so that no two bodies standing together are the same person.

`Faces.spread` counts the faces a body's kin already wear in a box: ninety-six blocks round a body stood by any of
the mod's passes, and the whole footprint for Bree's own town. The body is given one of the faces the fewest of them
wear, at random among those, so a crowd fills with different people before any face is worn twice. **A body whose
face nobody near it wears is left exactly as it is,** which is what keeps a saved town from being reshuffled every
time it loads - and what mends one that was stood before the rule existed, since a twin is the one body that is not
left alone.

Two things follow. **A crowd is never one person:** the bodies a pass stands by hand are created, placed and added
without a variant, so before this rule every one of a town's people wore the first file of its folk. **And it is the
folk themselves that ask:** the rule runs on a body's first tick in a world, not in the passes, so a pass written
later is dressed without being told to be - the Shire's villages, the halls' givers, a scene's cast and Bree's own
town and inn are all covered by the one hook. A named body is passed over: its art is the file drawn under its name
(above), so its variant is never what is seen. The variants past a folk's last file repeat the first ones, so the
pool is the files and no more.

## The cast

| body | slug | where it stands |
| --- | --- | --- |
| Elrond | `elrond` | Rivendell: pages 1, 2, 12, 13, 15, and 2-1, 2-10, 2-11 |
| Glorfindel | `glorfindel` | Rivendell: pages 5, 6, 7, 8 |
| Legolas | `legolas` | Rivendell: pages 13, 14, 15 |
| Arwen | `arwen` | Rivendell: keeps Elrond's house, no page of hers |
| Strider | `strider` | Bree: seated on the inn's bench, no page of his |
| Elladan | `elladan` | Thorenhad: pages 2, 3, 4, 5, 8, 9, 10, 11, 12 |
| Barachen | `barachen` | his fire: pages 10, 11 |
| Glóin | `gloin` | the pass camp: chapter two |
| Gimli | `gimli` | Gundabad: pages 2-6, 2-7 |
| Maelgrin | `maelgrin` | the West's herald, at a bench in every West hall |
| Guthlac | `guthlac` | the East's herald |
| Zarabi | `zarabi` | Harad's herald |
| (a camp keeper) | `ranger` | the body minding a pitched camp |

## The keeper's fallback

`ranger.png` is not a person. It is what the body minding a pitched camp wears when nothing has been drawn for its name; keepers are named from the giver pool (`QuestPool.giverName`), so they are different people in every world.

## The faction folders

- `faction_west/quest_giver_west.png`, `faction_east/quest_giver_east.png` and `faction_harad/quest_giver_harad.png` are `GIVER_BY_ALLIANCE`: the cloth every giver of that front wears, and what a herald drops back to when he has no file of his own.
- `faction_*/factionN.png` and `faction_trader/*.png` are the fronts' other sheets. The named lookup never reads them: it only ever looks under `middle-earth/`.
- **`maelgrin.png`, `guthlac.png` and `zarabi.png` are copies** of those three `quest_giver_*` files, taken byte for byte so each herald could have a file of his own to redraw. They do not follow the cloth: repaint `faction_west/quest_giver_west.png` and Maelgrin keeps the old face until `middle-earth/maelgrin.png` is copied across again. That is the point of copying - a herald can be made to look different from the givers of his front - but it is also the thing to remember.

## What can never have a named file

- **The Rider** - it is not a giver, so the renderer never reads its name.
- **the pool's givers and keepers** - named from the config or the eight shipped keys, so the same chair is a different person in another world.

## Adding a body

1. Stand it as a human (`ENTITY_TTM_HUMAN`, scaled when it is a dwarf) with `quest_giver`, its alliance's tag, and a custom name.
2. Draw `middle-earth/<slug>.png` at 64 by 64 - the sheet the human model reads.
3. Nothing else: no code, no registration.

## Checking the folder

A file whose name matches no body in the cast is dead weight - no body will ever ask for it - and a body with no file falls back to its alliance's cloth without saying so. Listing the folder beside the cast above is the whole audit.
