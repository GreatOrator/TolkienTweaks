package com.greatorator.tolkienmobs.world.registration;

import com.greatorator.tolkienmobs.faction.Contours;
import com.greatorator.tolkienmobs.init.TolkienBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.DensityFunction;

import java.util.List;
import java.util.Objects;

/**
 * Arda, as the Middle-earth maps draw it.
 *
 * <p>This is a hand-drawn picture of the world rather than a climate grid. The picture is painted
 * once, at class load, into a grid of countries - one country per 512-block cell - from a list of
 * rectangles and lines that name the same places the maps do: Forodwaith across the top, Ered Luin
 * down the western seaboard, the Misty Mountains through the middle, Mirkwood and the Long Lake,
 * the Mark and Ered Nimrais, Mordor in its ring of ash, and Harad at the southern edge. Every
 * country carries the biome that belongs there, the height its ground stands at and how rough that
 * ground is, so one lookup answers both what a column is and how high it stands.
 *
 * <p>Where a country ends is not a cell boundary. Two things soften them: the heights are
 * interpolated between neighbouring cells with a smoothstep, which is what turns a drawn coast into
 * a shore and a drawn wall into a slope, and the lookups are warped by the world's own noise, so a
 * straight line drawn on paper comes out as an organic border in world. Both the biome source and
 * the generator read this class, and both are handed the same noise, so a sea is water and the
 * ground beside it is the country the map draws there.
 *
 * <p>Three things are worked out rather than drawn: the sea's biome is banded by latitude (frozen
 * ocean in the north, temperate in the middle, warm in the south), the shore is read off the ground
 * rather than the cell, and the named rivers - the Anduin, Brandywine, Greyflood, Isen, Celduin,
 * Forest River and Entwash - are cut where the reference mask draws them.
 *
 * <p>A column's biome follows its ground, not the cell it was drawn in. Because the heights are
 * blended, a cell's own height only holds at its own edge and a coast is a slope: the waterline
 * wanders half a cell either way. So the band a few blocks either side of the waterline is the
 * shore, wherever it falls, and a sea cell whose middle stands dry above that band is not a sea - it
 * is named for the land country the ground belongs to, which is what keeps a bay's far end, or a
 * one-cell sea drawn between two countries, from reading as an ocean the player is standing on top
 * of. Everything else keeps the biome of the country it was drawn in, so a country's own grass and
 * rock still reach its coasts.
 */
public final class ArdaMap {
    /** Blocks per map cell: the world is 48 cells wide and 36 deep, so 24,576 by 18,432 blocks. */
    public static final int CELL = 512;
    /**
     * The height the world's water stands at.
     * <p>
     * Twenty-five rather than the overworld's sixty-three, because the drawing is read with its black at
     * {@link #BLACK_Y} and its white at {@link #WHITE_Y} and its own water sits low in that span: the waterline is
     * where the terrain editor that proofed the map put it, about a thirteenth of the way up from black. Held at
     * sixty-three the sea floods ground the drawing puts above it and leaves the ranges short of the sky.
     */
    public static final int SEA_LEVEL = 25;

    /**
     * The drawing's two ends: black stands at y0 and white at y318.
     * <p>
     * The height raster is sixteen bits with no scale of its own, so these two numbers are what the drawing means -
     * the black and white a terrain editor was given when the map was proofed. Everything between them is read as a
     * share of the span, and the waterline is {@link #SEA_LEVEL} inside it: the ocean lies twenty-five blocks over
     * its own bed, and the world's own floor (y -64) leaves sixty-four blocks of rock under that bed.
     */
    private static final int BLACK_Y = 0;
    private static final int WHITE_Y = 318;

    /**
     * How far the mountain mask raises the ground under its brightest pixel, in blocks.
     * <p>
     * Read off the drawing rather than picked: the heightmap's own top stands at y254 once it is read between black
     * and white, so sixty-four blocks is the climb that lets the tallest drawn ground under the brightest mask reach
     * the sky at {@link #WHITE_Y}. Added rather than blended toward a fixed crown, because a blend multiplies the
     * drawing's relief out as the mask reaches white and leaves a summit as one plane.
     */
    private static final int MASK_GAIN = 64;
    /** How far either side of the waterline a column's ground may stand and still be the shore. */
    private static final int BEACH_HEIGHT = 3;

    static final int COLUMNS = 48;
    static final int ROWS = 36;

    /** How many quarter-cells a cell is cut into, and how many patches the patch grid has. */
    static final int PATCHES_PER_CELL = 4;
    static final int PATCH_COLUMNS = COLUMNS * PATCHES_PER_CELL;
    static final int PATCH_ROWS = ROWS * PATCHES_PER_CELL;

    /**
     * The cell the Shire sits in. Its centre is block (0, 0), so the hobbits' country is where a
     * player who builds at the overworld's origin arrives, and every other country's place on the
     * map is measured from there. Block coordinates pass through the portal unchanged, so this one
     * number is what lines Arda up with the overworld.
     */
    static final int ORIGIN_COLUMN = 10;
    static final int ORIGIN_ROW = 20;

    /** How far the drawn borders wander, in blocks. Bigger is more organic and less faithful. */
    private static final double WARP = 192.0D;

    /**
     * Whether the city's own ground - its valley floor, its massif, the shoulder and the branch cut out of
     * them - is laid over the drawing.
     * <p>
     * Off, the masks alone make the world: the drawn ground, the drawn rivers and lakes, and the drawn
     * mountains, with nothing invented for a build. That is the ground a place is to be sited against, since
     * a build can stand where the terrain suits it and the terrain cannot be bent round every build. The
     * city's own ground is kept rather than deleted: it is what will be laid at whatever site is chosen for
     * it, and the numbers below are its shape.
     * <p>
     * **On from 3 December 2026, at the site the owner chose: 6587, 142, -3736.** The cut stood in the world on the
     * drawn ground and he read the fork's join to the build as correct, so the ground under it is laid for good and
     * a world made from here raises the city without a command: the floor at 142 over the cut's own 544 by 384
     * footprint, the massif at the crown for {@link #VALLEY_RIM} blocks outside it, and the vale past that. What the
     * city's own passes do is read by {@code CityCommands.rouse} and the {@code Dressing} job, both of which ask
     * {@link #planted()}; with it on they raise and dress the valley as they do any other build.
     * <p>
     * The branch and the dale out of the OLD site are not part of it: the city's water now arrives on the drawn arm
     * east of the city, carried by {@link #CHANNELS}, so {@link #BRANCH} is off and the dale from the old ford at
     * 5054, -3086 is not built. Those numbers are kept as history and are inert.
     */
    private static final boolean PLANTED = true;

    /**
     * Whether the river the city carries is cut out of that ground.
     * <p>
     * The massif and the floor are laid; the branch from the mouth to the drawn Bruinen is not cut yet, so
     * the rock stands where that channel will go. That is the one piece of the city's ground still to draw,
     * which is why it is a switch of its own rather than part of {@link #PLANTED}.
     * <p>
     * **Off from 3 December 2026, and it is not coming back at this site.** The course is the OLD city's: it leaves
     * the west wall at local z 303 and runs 1,500 blocks west to the drawn Bruinen at 5054, -3086, which was the
     * nearest water to the old pin. At this site the city's water arrives on the drawn arm instead - the river's own
     * water carried down from 150 at the fork to 144 at the mouth by {@link #CHANNELS} - and that arm is drawn in
     * `rivers.png`, so there is no channel for the code to cut. Left on, the old course would have carved a canal
     * across Eriador to a river the city is nowhere near.
     */
    private static final boolean BRANCH = false;

    /**
     * The valley the map overrides rather than draws: its middle, the half-widths of its floor, and the
     * height of that floor.
     * <p>
     * A cell of the drawing is 512 blocks and the city that stands here was 554 across, so this ground
     * cannot be a country of the 48 by 36 grid: it is cut out of cells the drawing already fills and
     * blended back into them at its rim. Its middle is the middle of that city - the corner it is
     * planted from, plus half of its 554 by 512 footprint - so a city planted at 5200, -3370 stands in
     * the middle of the floor rather than against one of its walls. The floor is a few blocks smaller
     * is the footprint itself - 554 by 512 - so the rock's foot begins at the first block outside the
     * walls rather than four blocks inside them. A strip of crown left standing inside the build is a wall
     * of its own at every face the build leaves open, and that strip is what read as a four-block wall at
     * the river's mouth and again at the spring. There is no apron of flat ground in front of the walls
     * for the join to be dressed across, because there is no join: the lowest band of the city is laid on
     * the floor, and what the ground does outside the walls is the drape's to shape. The cut itself was re-cut on 2 December 2026 from the owner's own Amulet trim of the original world:
     * 330 pieces, 544 across by 384 deep by 177 tall, taken at the four ammolite blocks he put on the
     * build's bottom corners. Its corner is 5 blocks in from the 584-piece cut's on each x face, 5 above its
     * base and 66 along z, so with the corner on the same pin the city stands 5 west, 66 north and 5 lower
     * than these constants were measured for, and its own floor is at local 2. That is read off the pieces and
     * seen in a world: the cut's bottom course is the ground the city stands on, the river at its front
     * entrance runs three courses deep on it - local 0..2, surface at 2 - with nothing beneath, 9,466 columns
     * of x 0..242 by z 143..273 stopping on that water - and the ground beside it opens at local 3. (A first
     * reading put the floor at local 63; that was the busiest open course in the box, which is the upper
     * terraces and their water at 48 to 65, and the floor is the lowest open ground rather than the
     * The floor these constants draw is still the 554 by 512 footprint, 272 blocks from the corner each side
     * against a 544-wide city, with its crown at 318 - level now with the build's own top, since the floor is 142
     * and the cut is 177 courses tall.
     * <p>
     * **The site is the owner's, chosen on 3 December 2026: 6587, 142, -3736.** The middle of the build's front
     * face - the west wall, which is the side the river's mouth is on - stands on the block he read as water at
     * 6587, 158, -3544, so the cut's low corner is 192 north of it, on the seam between the face's two middle
     * columns. The point of anchoring it there rather than on the front lake's own middle is distance: the drawn
     * fork at 6456, -3570 is **131 blocks west of the wall**, so the split can be moved and graded without
     * touching the build, where the lake's middle on the same block put the fork three blocks off the wall.
     * <p>
     * The cut is 177 courses tall, so a floor at 142 puts its crown at 318 - the highest he allowed - and the lake
     * at its front entrance at 144, fifteen under the drawing's 159 where he stood. The city stands x 6587..7130
     * by z -3736..-3353, over drawn ground reading 159 to 283 (mean 211): 14.50M blocks of the drawing stand
     * above 142, sixty-nine a column, the ring thirty-two blocks out reads 219 mean and 284 worst, and a twelfth
     * of the footprint's 16-block samples are wet. The drawn river crosses the front face over z -3564..-3512,
     * water 159 to 167 there, and the build's own mouth - local z 233..246, world -3503..-3490 - opens nine
     * blocks south of that edge on dry ground at 176, so the river meets the wall north of the doorway and the
     * 9 to 23 courses it stands over the lake are the join to judge. The vale is laid there now: {@link #PLANTED}
     * went back on once he had read the fork's join to the build as correct.
     */
    private static final int CITY_WEST = 6587;
    private static final int CITY_NORTH = -3736;
    /**
     * The floor's rectangle, on the cut's own footprint: 544 by 384, so the rock's foot begins at the first block
     * outside the walls. It was 554 by 512 for the first cut; the re-cut from the owner's Amulet trim is 544 by 384,
     * and a floor drawn to the old size left 272 blocks of flat ground each way against a 544-wide city - a lawn the
     * build has no wall on, which the massif's own foot then stood over as a step.
     */
    private static final int VALLEY_X = CITY_WEST + 272;
    private static final int VALLEY_Z = CITY_NORTH + 192;
    private static final int VALLEY_HALF_X = 272;
    private static final int VALLEY_HALF_Z = 192;

    /**
     * The height the rock stands at where the massif meets the build: the crown of the city itself.
     * <p>
     * The climb used to begin at the floor, a few blocks inside the walls, so the ground the build met
     * was 240 blocks under its own roof and the mountain did not rise to the city's height until 140
     * blocks out - the city stood on a pan in the middle of a bowl, and the join was a cliff of the
     * build's own making rather than a hillside. The rock is level with the crown where it meets the
     * build now, all the way round: the ground outside the walls is a continuation of the ground inside
     * them, and the mountain grows out of the roofline instead of out of a field below it. Inside the
     * footprint the floor is still the floor, because the build is what stands over it; the crown is
     * what shows wherever the build has nothing of its own, which is why the corner the mountain stood
     * in still reads as it did.
     */
    private static final int PLANTED_CROWN = 318;
    /**
     * The floor moved from 74 to 142 with the site chosen on 3 December 2026. The cut is 177 courses tall, so 142
     * is what puts its crown on 318 - the highest the owner allowed - and its front lake's surface on 144.
     */
    private static final int PLANTED_FLOOR = 142;

    /**
     * The valley's own heights, and how far they have been raised to fit the world they are in.
     * <p>
     * The city and the rock it was cut into were planted at 74 and 318 in a world whose sky was 319. A
     * world made since Arda was raised to 512 is a hundred and twenty-eight blocks taller, so the same
     * build can stand that much higher with its crown still under the sky - which is what
     * {@link #liftTo} does, and it does nothing at all where there is no room for it.
     */
    private static volatile int VALLEY_FLOOR = PLANTED_FLOOR;
    private static volatile int VALLEY_CROWN = PLANTED_CROWN;
    private static volatile int VALLEY_LIFT;

    /**
     * How far the ground climbs out of the valley floor before it is mountain, and how far the mountain
     * takes to come back down into the country beyond it, in blocks.
     * <p>
     * The valley is a vale in a massif rather than a pan beside a hillside: the floor is smaller than the
     * city, so the mountain's foot starts inside the build rather than a lawn away from it, and its foot is
     * the city's own crown, so the climb begins where the build ends rather than a hundred and forty blocks
     * out from it, and 96 blocks of it keeps the range at the roofline out past the walls instead of a
     * field away from them.
     */
    private static final int VALLEY_RIM = 96;
    private static final int VALLEY_FALL = 200;
    /**
     * How far past the massif's foot the country is brought down to the valley's own level, in blocks.
     * <p>
     * Ninety-six blocks of mountain, then its fall, then a hundred and twenty-eight more of country
     * settling to the vale's floor. The settling used to run nine hundred blocks, which is not a vale:
     * it flattened the whole southern approach of the Misty Mountains to the city's own floor, so the
     * range stood at seventy-four where the drawing puts it at a hundred and sixty, and the drawn river
     * ran in a slot under a plain that called itself river. A short apron still keeps the massif from
     * ending in a wall, and hands the country back to the drawing while it is still a mountain.
     */
    private static final int VALLEY_VALE = 128;
    /**
     * How far inside the end of the massif's fall its opening to the water is eased back out, in blocks.
     * <p>
     * The fall hands the ground back to the drawing at one fixed distance from the valley's floor, and the
     * opening the water gets is only cut inside that. Cut to the seam, as it was, the ground inside stood
     * where the water's curve put it and the ground outside at the drawing's own height, and the difference
     * between them stood as a face along the seam - the straight-edged step in the bank beside the river,
     * which the save showed once at each side of the vale. The last of the fall takes the cut back out, so
     * the seam is a join in the ground rather than an edge in it.
     */
    private static final int GIVE_EDGE = 96;

    /**
     * The height the mountains round the valley reach, and how far from that they are allowed to wander.
     * <p>
     * The ridge tops out at the city's own crown, 318, because that is as high as this world can stand: a save
     * made before Arda was raised is 384 blocks tall, its ceiling is 319, and a summit drawn above it is cut
     * off flat. The mask's white means the same height, so the ranges and the build reach the same sky. The
     * ridge's distance does not wander - it is the shelf's own square edge, all the way round - and with
     * the crest swing at nothing its top is the crown itself, level with the roofs the massif shuts in.
     */
    private static volatile int VALLEY_CREST = VALLEY_CROWN;
    private static final int CREST_SWING = 0;
    private static final int CREST_SCALE = 420;
    /**
     * How far the ridge's own distance wanders off the shelf's edge, as a share of it.
     * <p>
     * Nothing at all: the rock is to stand at the crown in a square, its inner face at the build's own
     * outside edge, so the shelf's edge is four straight runs rather than a ring that swings in and out.
     * The swing is left here, read at nothing, because it is what would make a range of it again.
     */
    private static final double RIDGE_SWING = 0.0D;
    private static final int RIDGE_SCALE = 320;

    /**
     * How far the mountain's flank is broken up, in blocks of height, and over what distance that broken
     * ground fades in from the floor.
     * <p>
     * A flank whose height is a function of distance alone draws the same contour at every level, and
     * contours two blocks apart are terraces. Twelve blocks of the map's own noise makes spurs and gullies
     * of them instead. The fade in keeps the floor flat where the city stands; the fade out matters as
     * much, because a rib still twelve blocks high where the climb meets the ridge leaves a cliff running
     * the whole length of the ridge - which is a face the terrain was never asked for.
     */
    private static final int CLIMB_ROUGH = 12;
    private static final int CLIMB_SCALE = 88;
    private static final int CLIMB_EASE = 28;

    /**
     * The city's north-east corner: the rectangle the build itself leaves empty, the height the rock stood
     * at in it, and how far outside the walls that face runs before the massif's foot takes over.
     * <p>
     * The gap is read off the cut rather than guessed: it has no piece at all in x 5645..5753 by z
     * -3370..-3311 above the lowest band, and those are the two positions the build marks as its corners. It is the
     * old cut's box, carried here rather than re-surveyed, and it is switched off ({@link #SHOULDER}): the re-cut fills
     * the corner.
     */
    private static final int SHOULDER_WEST = CITY_WEST + 445;
    private static final int SHOULDER_EAST = CITY_WEST + 553;
    private static final int SHOULDER_NORTH = CITY_NORTH;
    private static final int SHOULDER_SOUTH = CITY_NORTH + 59;
    private static volatile int SHOULDER_TOP = VALLEY_CROWN;
    private static final int SHOULDER_RUN = 110;
    /**
     * Whether the empty corner is filled with rock at the crown.
     * <p>
     * Off from 3 December 2026: the corner was the 554 by 512 cut's, and the re-cut fills it - all 5,940 columns of
     * x 445..553 by z 0..59 stand at local 176, the build's own crown - so the massif's own climb is what covers it
     * and a box carried over from the old cut would only lay a course of rock on rock.
     */
    private static final boolean SHOULDER = false;

    /**
     * The Bruinen: where the city's own water leaves the walls, the water it feeds, and the course between.
     * <p>
     * The mouth is read off the build rather than guessed. Its 584 pieces carried 302,049 water blocks, and
     * the water stood against the west wall over x 5200..5201, z -3072..-3063 with its surface at 82 - seven
     * blocks above the valley's floor. The shipped cut is now 330 pieces carrying 263,668, re-cut from the
     * owner's Amulet trim: its corner is 5 west and 66 north of that frame, and the same water reaches the
     * new box's west face between local z 233 and 246 at local y 0 to 2, so a re-measured
     * {@link #BRUINEN_OUTLET_Z} would read {@code CITY_NORTH + 240}, not {@code + 303}. Left as measured
     * until the pin is decided. The east wall's only water is an aqueduct at y 239, which is a spring
     * inside the city, not an outflow. So the branch leaves west, falls the eight blocks to the vale, and runs
     * round the valley's south side to the drawn Bruinen: the nearest drawn water to the mouth is at 5054,
     * -3086, 147 blocks west, and the straight line to it runs through the city.
     * <p>
     * The river is cut as its own channel rather than by the maps' own river lines - which flatten every
     * column they touch to a level 63 and met the massif's rock two hundred and thirty blocks over the water.
     * Its water is read off the ground as the course goes rather than set at either end, so it falls where the
     * ground falls and never runs uphill.
     */
    private static final int BRUINEN_OUTLET_X = CITY_WEST;
    private static final int BRUINEN_OUTLET_Z = CITY_NORTH + 303;
    /**
     * The branch's water at the build's own mouth: the city carries its water out at {@link #PLANTED_FLOOR}
     * plus eight, seven blocks above the valley's floor, and this is that level, not the floor's. An
     * initialiser two blocks under the floor left the branch ten blocks below the build's own water, so the
     * water at the city's mouth stood over a channel it could not run into.
     */
    private static volatile int BRUINEN_WATER = PLANTED_FLOOR + 8;
    private static final int BRUINEN_BED = 7;
    /** How much of the channel's width the ford takes away, 0 at the outlet and 0.55 at the ford. */
    private static final double BRUINEN_FORD_NARROW = 0.30D;
    /** Blocks of water the branch keeps under it where it comes to the ford, however shallow it gets. */
    private static final double BRUINEN_FORD_DEPTH = 2.0D;
    /** How much of the branch's depth the last stretch to the ford takes away, 0.55 at most. */
    private static final double BRUINEN_FORD_SHALLOWING = 0.55D;
    /**
     * How far out the bed looks for a drawn river's bank, in blocks: a channel wider than this counts as
     * this wide, so a river drawn as a bay is not a canyon.
     */
    private static final int RIVER_REACH = 24;
    /**
     * The deepest a drawn river's bed goes, in blocks, however wide the mask paints it.
     * <p>
     * The reference paints its rivers as bands thirty blocks and more across, and a bed as deep as the
     * band is wide cuts a canyon where the map draws a river - and undercuts the city's outlet where the
     * branch meets the drawn Bruinen. Eleven is deep enough to be a real channel at any of those widths.
     */
    private static final int RIVER_DEPTH_MAX = 11;
    /**
     * How far out a river column looks for the lowest water of its own channel, in blocks: wider than the
     * painted band is across, so the whole channel answers with one level.
     * <p>
     * The drawing's own terracing and the mask bake's pixel edges are a few blocks across, and a river that
     * takes each column's height as its surface turns them into pools that spill one into the next. Twelve
     * blocks levelled a step between those pixels, but it is read inside one bank rather than across the
     * channel: the masks paint their rivers as bands thirty blocks wide and more, and the surface a column
     * standing in one takes is that column's own blend of the vale's apron and the drawn country - a blend that
     * falls over the channel's width. North of Rivendell that came out as a bowl: fifteen blocks of fall
     * across forty of channel, the river lying in a stair of pools with its bed terraced under each one and
     * the terraces showing through the water. Twenty-four reaches across the widest band, so a channel answers
     * with one level across it, and the only fall its water has is the one along its course.
     */
    private static final int RIVER_LEVEL_REACH = 24;

    /**
     * How far from a drawn river or lake its bank is raised, and how many of those blocks the raise falls
     * away over.
     * <p>
     * The drawing's water is laid at the height of the ground it is drawn on, and the ground beside it is
     * whatever the country answers: a channel cut into a slope has a low side, and water finds it in a
     * tick or two and floods the country to the river's height. The same trouble in a hand-painted world is
     * cured by levelling the corridor round a road, and this is the river's version of it - the ground
     * within the reach stands at least one block over the water, flat while it is walked and falling away
     * over the last few blocks so the bank meets the country's own ground instead of ending in a step.
     */
    private static final int BANK_REACH = 12;
    private static final int BANK_FALL = 4;
    /**
     * How far the channel runs either side of the course, read off the build's own water: twelve blocks
     * across, five to the left of the middle block and seven to the right.
     */
    private static final int BRUINEN_LEFT = 5;
    private static final int BRUINEN_RIGHT = 7;
    private static final int BRUINEN_FORD_X = 5054;
    private static final int BRUINEN_FORD_Z = -3086;
    private static final double BRUINEN_FORD_SHALLOW = 0.92D;
    /** Steps the channel's water is read at along its course, from the outlet to the ford. */
    private static final int BRUINEN_STEPS = 256;
    /**
     * How far along the course the branch falls one block. Twelve put the city's water four blocks over the
     * river it feeds on a course of a hundred and fifty, and spent the fall in the first third of it - a
     * cascade every twelve blocks, which the save at the ford showed as a run of stepped plates. Twenty-four
     * is the rate the dale holds the drawn river at, so the branch and the river it joins are one gradient,
     * and the same fall is carried down the whole course instead of into the crossing.
     */
    private static final int BRUINEN_GRADE = 24;
    /**
     * How far out from water the ground climbs back to the city's crown, in blocks.
     * <p>
     * The climb is one curve, not a grade: the ground leaves the water almost level, takes most of its
     * height across the middle of the mouth and eases into the crown at the run's end, so the mountainside
     * has no edge in it at either end. The run is the shelf's own width, so the rock a river opens is the
     * rock the shelf would have stood at anyway.
     * <p>
     * Two grades were drawn and both were wrong in the same place. Six tenths, a mountainside's own, does
     * not reach the crown for 390 blocks, which laid the cone across the whole south flank: the walls stood
     * at 255 and 272 and the peaks read two hundred blocks out. Six, a gorge wall's, puts the crown back
     * within forty blocks - but at the water's own bank, so the river ran in a slot, and where the slot's
     * open ground stopped the rock stood at 240 four blocks from ground at 100: the wall the save showed
     * just outside the west wall. That is a seam rather than a slope. The branch's own bank opened the
     * ground at one and a fifth blocks per block and the cone cut it at six, and the line where one gave
     * way to the other is a face two hundred blocks high. One curve for both ends the seam.
     */
    /**
     * The run over which the ground climbs from drawn water to the crown. Ninety-six put the massif's west
     * flank at 319 within a hundred blocks of the Bruinen at 74, which reads across the river as a wall; a
     * hundred and sixty spread the same climb over nearly twice the ground and still took more than two
     * blocks of height per block of run through the middle of the curve - sixty-six degrees, which is the
     * striped face the save showed closing the ford, and the terraces where the cell grid met it. Three
     * hundred and twenty halves that again: no part of the climb is steeper than a block and a fifth, which
     * is a mountainside rather than a wall.
     */
    private static final int MOUTH_RUN = 320;
    /**
     * The dale's own numbers, in blocks: how gently its water may fall, how far over the vale's floor the
     * sheet stands, and how far along the water a fall is followed.
     * <p>
     * The country the masks draw round the vale stands at 155 to 175 and the vale's water at 76, so a
     * branch coming into the river has its own height to lose. It goes at one block of fall per
     * {@link #DALE_GRADE} of run - a slope water can be followed down - and the drawing takes the water
     * back wherever the ground it lays is lower.
     * <p>
     * Eight was steep. A branch entering the dale a hundred blocks over the river lost all of that within
     * eight hundred blocks of the junction, so the water came down the last stretch of the branch like a
     * chute into the crossing while the river it joined stayed at the vale's water for a thousand blocks
     * either side. Sixteen gave it twice the branch. Twenty-four gives it more: the drawing holds a branch
     * at the vale's own level for a long stretch before the mountains take it up, and the climb that follows
     * is three or four hundred blocks of range, so the fall is spread as thinly as a river's own.
     * <p>
     * The fall hands itself back to the drawing over the last {@link #DALE_EASE} blocks of the reach instead
     * of stopping at its end. Stopped, the water stood at the last block of fall and then, one column
     * further out, at the drawing - and the drawing on a branch climbing into the range stands above any
     * fall that has run out of reach, so the branch ended at the field's own edge in a step of twenty blocks
     * or more: the strip of sheer ground the save showed across the water at the top of a branch.
     */
    private static final int DALE_GRADE = 24;
    /**
     * How far inside the end of the dale's reach the fall hands the water back to the drawing, in blocks.
     */
    private static final int DALE_EASE = 320;
    private static final int DALE_DEPTH = 2;
    private static final int DALE_REACH = 2000;
    /**
     * How far out from the dale's river the ground comes down to its water, in blocks: far enough that the
     * bank can climb to the tallest ground it cuts before the field ends.
     * <p>
     * The reach is read off the massif rather than picked. Its crown stands two hundred and forty-two
     * blocks over the vale's water, so a bank that climbs two blocks per block of run needs a hundred and
     * twenty-one blocks of run to reach it; the field is set at twice that, so the ground between the crest
     * and the field's own edge has room to be graded rather than stepped. Ninety-six was short even at one
     * block per block: the flank kept its own height to the end of the field and stood there as a face.
     */
    private static final int DALE_BANK = 256;
    /**
     * How many blocks the bank rises for each block of run out from the water: two, so the ground beside the
     * river climbs to the drawn country inside the width of one hillside instead of spanning it.
     * <p>
     * One was the drawn country's own slope, and it left the cut so wide that the river read as the floor of
     * a bowl: seventy-five blocks of drop over seventy-five blocks of tread either side, which is a long walk
     * and a very visible rim where the drawing starts again. Three is a chute - the save showed it as a slot
     * with the water at the bottom of a wall on either side, and the massif's flanks terraced where the cell
     * grid met a slope that steep. Two is the middle: the bank reaches the drawn ground in one flank's width
     * and the water's own edge still reads as the foot of a slope rather than the edge of a basin. The reach
     * above is read for this slope, so the bank still climbs to the crown.
     */
    private static final int DALE_RISE = 2;
    /**
     * How much roll the bank's own surface has, in blocks, and how far apart its rises and hollows stand.
     * <p>
     * A bank cut to one curve is a cone: every contour on it is parallel to the river, and it reads as a cut
     * however shallowly it is graded. A few blocks of roll, read against the cut rather than the ground,
     * breaks those contours into spurs and gullies where the cut is deep and dies out where it is shallow,
     * so the foot of the slope - and the water's own edge - stays the foot of the slope.
     */
    private static final int DALE_ROLL = 4;
    private static final int DALE_ROLL_SCALE = 48;
    static {
        // The dale is the vale's own water carried out along the drawn Bruinen, so it is built only while the
        // city's ground is laid AND the city carries a branch out of it. With the city off there is no vale to hold
        // the river at, and with the branch off there is no river leaving by that ford: the run is left empty and
        // every channel keeps the level the drawing gives it. The ford it is built from, 5054, -3086, is the old
        // site's; the arm at this site is the drawn channel the city's water arrives on.
        if (PLANTED && BRANCH) {
            ArdaMasks.buildDale(BRUINEN_FORD_X, BRUINEN_FORD_Z, DALE_REACH);
        }
    }
    /**
     * How far the crown's own surface rolls below the crown, in blocks.
     * <p>
     * A summit standing at exactly one height is a table: every contour on it is the crown's own outline, and
     * the mountain's edge reads as a cut however softly the flank is graded. A few blocks of roll over the
     * same distance as the ridge's wander costs the world no height and stops the top being a plane.
     */
    private static final double CROWN_ROLL = 3.0D;
    /**
     * How far out a column looks for a drawn river whose ground it has to give way to, in blocks: longer
     * than {@link #MOUTH_RUN}, so the climb is finished before the walk is and the ground past the walk
     * is the crown rather than the step the walk would otherwise leave.
     */
    /**
     * How far the walk for drawn water reaches. It must pass {@link #MOUTH_RUN}, or the climb would be cut off
     * short of the crown and end in the step the climb was written to remove.
     */
    private static final int WATER_REACH = 340;
    /**
     * How far the branch wanders off its own course, and how many turns it makes on the way, in blocks and in
     * half turns. The wander falls to nothing at each corner, so the water is one channel rather than a
     * channel and a step wherever the course turns.
     * <p>
     * A river drawn as one straight cut from a wall to another river is a canal: the water leaves the city,
     * runs dead straight for a hundred blocks and arrives. These two numbers give it a course that leaves
     * the outlet and the join exactly where they are - the wander is zero at both ends - and bends between
     * them, which is also what makes the gorge read as the valley a river cuts rather than as a slot.
     */
    private static final double BRUINEN_SNAKE = 18.0D;
    private static final double BRUINEN_TURNS = 1.5D;
    /**
     * The course the branch runs, in blocks: the city's mouth, out west of the wall, south round the valley's
     * own side, east below the city, and in to the drawn Bruinen.
     * <p>
     * A straight line from the mouth to the nearest drawn water runs through the city, and the drawn river
     * passes the valley's east side while the city's water leaves on its west, so the water has to go round.
     * The legs keep a corridor's width clear of the walls, so the corridor the valley is cut with does not eat
     * the city's foot.
     */
    private static final int[] COURSE_X = {BRUINEN_OUTLET_X, CITY_WEST - 70, BRUINEN_FORD_X};
    private static final int[] COURSE_Z = {BRUINEN_OUTLET_Z, -3078, BRUINEN_FORD_Z};
    /** How long each leg is, where each leg starts along the course, and the whole course. */
    private static final double[] COURSE_LEG = new double[COURSE_X.length - 1];
    private static final double[] COURSE_START = new double[COURSE_X.length - 1];
    private static final double COURSE_LENGTH;

    static {
        double total = 0.0D;
        for (int leg = 0; leg < COURSE_LEG.length; leg++) {
            COURSE_START[leg] = total;
            COURSE_LEG[leg] = Math.hypot(COURSE_X[leg + 1] - COURSE_X[leg], COURSE_Z[leg + 1] - COURSE_Z[leg]);
            total += COURSE_LEG[leg];
        }
        COURSE_LENGTH = total;
    }

    /**
     * Hobbiton's pin: the low corner of the cut, which is the corner `/tmcut place hobbiton` is given.
     * <p>
     * The pond the owner marked, since 26 November 2026: the footprint runs 866..1417 by -2917..-2449, so the village
     * stands on the pond's north and east banks. The drawing over it reads 82 at the median dry column - 79 at the
     * tenth centile and 87 at the ninetieth - and its water stands at 77 to 79 inside the footprint and 78 to 79 just
     * outside the east edge: a shallow basin the pond runs through, where the old site was a hillside.
     * <p>
     * The floor is 70, which puts the cut's own water, nine over it, on 79: level with the drawn water the village
     * replaces, so the pond it opens onto is the pond it had, and nothing has to be carried out of it. Its grass
     * line, sixteen over the floor, stands on 86, four over the country's median, and the ring grades those four
     * away. That is the trade the water sets: a floor on the median - 66 - would leave the village's water three
     * under the water just outside its walls, which is the fault the old site was lowered seven to cure. The village
     * was at -700, 33, -512 while the drawing's Shire stood there, and the ground moved with the re-base.
     */
    public static final int HOBBITON_X = 866;
    public static final int HOBBITON_Y = 70;
    public static final int HOBBITON_Z = -2917;
    /** How wide and how deep the village's footprint is, from the player's own map: 551 by 468. */
    public static final int HOBBITON_WIDE = 551;
    public static final int HOBBITON_DEEP = 468;
    /** How high the village's own water stands over the pin: its pond's surface, nine over the floor. */
    public static final int HOBBITON_WATER_LIFT = 9;
    /** How high the village's ground stands over the pin: its grass line, sixteen over the floor. */
    public static final int HOBBITON_DECK_LIFT = 16;
    /**
     * The branch the village used to carry its water west along, and the grade and reach that went with it, are gone
     * with the move: at the pond its water stands at the drawn water's own level, so it needs no arm out and no
     * corridor graded beside one. What they were is in the changelog of 26 November 2026 - a 770-block course, a
     * block lost every ninety, sixty-four blocks of reach - and a build that needs one again writes its own entry in
     * {@link #CHANNELS}.
     */

    /**
     * Bree's pin: the marker course of its low north-west corner, which is the corner its cut is planted on.
     * <p>
     * <b>Moved onto the drawing on 29 November 2026.</b> 1024, -256 was surveyed by hand on 22 November 2026,
     * before the drawing was re-based, and it was never moved with it - the owner walked the ground round
     * Bucklebury and found no Bree east of it. The reference sheet puts Bree at pixel 858, 722, which the four-lake
     * fit reads as 2,278, -3,265: 802 east and 234 north of the same sheet's Bucklebury at 1,476, -3,031, and 522
     * west and 319 north of the little hill-locked tarn he circled at 2,800, -3,600. The corner stood 1,006 west
     * and 3,345 south of it. The corner is the footprint's middle taken back half its width and half its depth:
     * 496 by 672 puts the box at 2,030..2,525 by -3,601..-2,929, its middle on the fit's own block.
     * <p>
     * The ground under it reads 92 to 152 over the footprint, a median of 124, and nothing inside it is water. That
     * is the drawn Bree's own hill country, and it is close to the 101 to 130 the drawing read when the town was
     * first surveyed - the ground the old corner stands on has read 48 to 140 with a median of 76 since the
     * re-base, which is the second sign the town was on the wrong hill.
     */
    public static final int BREE_X = 2030;
    /**
     * The y the cut's marker course is planted at: 95 puts the town's own grass line - five over that course - on
     * 100, the ground the site reads now.
     * <p>
     * The site read 92 to 152 over its footprint, a median of 124, when the corner was set on the drawing on
     * 29 November 2026, so the grass line stands on the ground the town is planted into rather than on the hill its own
     * cut carries - the same rule the old corner followed, 71 on a median of 76. <b>It came down 24 on 8 December
     * 2026, on the owner's word that the Old Forest's move changed the ground here:</b> the town he walked reads 24
     * lower than the drawing the corner was sited on, so 95 puts the grass line on 100 and the hill, the flank and the
     * ring follow the one corner. It was 117 while the drawing's floor was 63 and its peaks reached 350.
     */
    public static final int BREE_Y = 95;
    public static final int BREE_Z = -3601;
    /** How wide and how deep the town's footprint is, from its four corner markers: 496 by 672. */
    public static final int BREE_WIDE = 496;
    public static final int BREE_DEEP = 672;
    /**
     * How high the town's own grass line stands over its marker course: five, read off the cut - the markers are at
     * y 14 and the plain's grass and paving lie at 19.
     * <p>
     * It is the drape's deck line. A column whose top is this low is a floor the country meets, not a roofline it is
     * cut down to, which is what keeps the town's open faces out of a trench.
     */
    public static final int BREE_DECK_LIFT = 5;

    /**
     * Bucklebury's pin: the low north-west corner of its cut, which is the corner the pieces are planted on.
     * <p>
     * The site is the east bank of the Brandywine, 150 east and 60 south of the bridge at 1230, -3490, ground 90 to
     * 91 - dry from the bridge's own east foot and dry the whole 1,076 blocks to Bree, which is why the town sits
     * there and not on the west bank. {@code Pins} carries the same column under the name {@code bucklebury}, which
     * is where a traveller is put; this is the cut's own corner, 13 below that ground plus the four the town was
     * lifted by: the art's west edge stands a median of 13 over its own low corner - the cut's own {@code deck} - and
     * the owner raised the whole cut on 27 November 2026 because the hill it is seated in stands over parts of its
     * floor, so a corner of 82 puts that edge on 95, four over the ground the scout stood on at 91. Moving the pin
     * moves this corner by the same 13 down and by nought across, and the whole town goes with it.
     * <p>
     * The footprint is 478 by 278 columns and 77 high, which is what the cut in the jar holds: eighty pieces, its
     * west edge's ground a median of thirteen over the corner, and the town rising some sixty blocks northwards across
     * its depth. 11,908 of its cells are water, and 10,912 of its columns have a room or a cellar in them that only the
     * clear opens.
     */
    public static final int BUCKLEBURY_X = 1380;
    public static final int BUCKLEBURY_Y = 82;
    public static final int BUCKLEBURY_Z = -3432;
    /** How wide and how deep the town's footprint is, out of its own cut: 478 by 278. */
    public static final int BUCKLEBURY_WIDE = 478;
    public static final int BUCKLEBURY_DEEP = 278;
    /** How high the art's west edge stands over the cut's own corner: the table's {@code deck}, thirteen. */
    public static final int BUCKLEBURY_DECK_LIFT = 13;
    /** The course the markers stood on in the cut: the build's own heights are read off it. */
    private static final int BREE_BASE = 14;
    /**
     * How far into the footprint the new rock's foot reaches, in blocks.
     * <p>
     * The hill in the cut is whole on its west side and cut off square on its east. Rock that stopped at that edge
     * would leave the face showing; four blocks in, the rock's foot stands under the build's own hillside, and the
     * cut's last columns are cleared and laid over it, so the join is inside the build rather than on its face.
     */
    private static final int BREE_FOOT = 4;
    /**
     * How many blocks of run the rock's flank loses a block of height over, going east.
     * <p>
     * One: a hillside at forty-five degrees, which is what the build's own hill stands at where it meets the edge, and
     * the steepest fall that still meets the drawn country before the stream. The ground east of the box falls from
     * 120 to 101 while the build's edge stands at 171 to 148, so the rock meets the drawing 40 to 110 blocks out,
     * where the stream is 58 to 174.
     */
    private static final int BREE_FALL = 1;
    /** How far past the footprint's north and south ends the rock carries on before it is only country. */
    private static final int BREE_WRAP = 32;
    /** The flank broken by the map's own folded noise: blocks of height, and the size of the noise that breaks it. */
    private static final int BREE_CRAG = 8;
    private static final int BREE_CRAG_SCALE = 64;
    /**
     * The build's own top along its east edge, in the cut's own height, every 32 blocks of its depth and at its last
     * row: 68 at the north corner, 118 where the hill is highest, 33 where it runs out into the south.
     * <p>
     * Read out of the save with a column scan. The rock follows this edge rather than one crest height, because a
     * constant crest would bury the southern half of the town under sixty blocks of stone: what the build's edge is,
     * the mountain's foot is.
     */
    private static final int[] BREE_EDGE_ZS = {0, 32, 64, 96, 128, 160, 192, 224, 256, 288, 320, 352, 384, 416, 448,
            480, 512, 544, 576, 608, 640, 671};
    private static final int[] BREE_EDGE_TOPS = {68, 76, 76, 94, 96, 91, 94, 88, 98, 118, 96, 88, 91, 95, 96, 76, 69,
            70, 77, 61, 52, 33};

    /** The corner the village's cut is laid on: the low corner of the footprint it was cut in. */
    public static BlockPos hobbitonPlan() {
        return new BlockPos(HOBBITON_X, HOBBITON_Y, HOBBITON_Z);
    }

    /**
     * The Shire's milestone, on the block the owner walked on 4 December 2026: 1099, 81, -2524, inside the village
     * the 26 November cut raised by the pond. A travel stone stands here rather than at the pin, because the pin is
     * the corner of the cut - and it is his own feet, so the stone takes the air he stood in.
     * <p>
     * It was (-503, 47, -314) - the paving he marked where the paths meet in the village the re-base moved away from,
     * which left a stone named Hobbiton two thousand blocks from the Shire it named.
     */
    public static BlockPos hobbitonMilestone() {
        return new BlockPos(1099, 81, -2524);
    }

    /**
     * Where a traveller out of the overworld steps into Arda: the crossing inside the village the 26 November 2026 cut
     * raised by the pond, on the block the owner walked on 5 December 2026.
     * <p>
     * His own feet were 1096.7, 81, -2528.35, on the cobbles with the grass east of him, and a doorway is two wide:
     * the portal is built on the block west of him, 1095, 81, -2528, so its second column is the one he stands in and a
     * traveller steps out at 1096, 81, -2528.5. That block is the village's own ground rather than a height read off
     * the drawing, so it moves with the cut as the old crossing did.
     * <p>
     * It was (-470, 43, -123) - the gravel of the village walked in Progress Check 3, which the re-base and the
     * village's own move on 26 November 2026 left 2,869 blocks south-west of the one that stands now - so every
     * traveller out of the overworld arrived at ground the village no longer occupies.
     */
    public static BlockPos hobbitonGate() {
        return new BlockPos(1095, 81, -2528);
    }

    /** The middle of the village's footprint at its own ground: where a name for it is written. */
    public static BlockPos hobbitonCentre() {
        return new BlockPos(HOBBITON_X + HOBBITON_WIDE / 2, HOBBITON_Y + HOBBITON_DECK_LIFT,
                HOBBITON_Z + HOBBITON_DEEP / 2);
    }

    /** The corner Bree's cut is planted on: the marker course of its low north-west corner. */
    public static BlockPos breePlan() {
        return new BlockPos(BREE_X, BREE_Y, BREE_Z);
    }

    /** The middle of the town's footprint at its own ground: where a name for it is written. */
    public static BlockPos breeCentre() {
        return new BlockPos(BREE_X + BREE_WIDE / 2, BREE_Y + BREE_DECK_LIFT, BREE_Z + BREE_DEEP / 2);
    }

    /** The corner Bucklebury's cut is planted on: the low north-west corner of the town's footprint. */
    public static BlockPos buckleburyPlan() {
        return new BlockPos(BUCKLEBURY_X, BUCKLEBURY_Y, BUCKLEBURY_Z);
    }

    /** The middle of the town's footprint at its own ground: where a name for it is written. */
    public static BlockPos buckleburyCentre() {
        return new BlockPos(BUCKLEBURY_X + BUCKLEBURY_WIDE / 2, BUCKLEBURY_Y + BUCKLEBURY_DECK_LIFT,
                BUCKLEBURY_Z + BUCKLEBURY_DEEP / 2);
    }

    /**
     * The rock that carries Bree's own hillside out into Eriador.
     * <p>
     * The cut's hill is cut off square at its east edge, and laid on the ground that edge would stand as a hundred
     * blocks of cliff along the town's flank. So the rock is continued out of the build rather than dressed to it -
     * the answer Rivendell's massif is, for the same reason, but read off the build's own edge instead of a crown,
     * because Bree's hill is a slope rather than a wall of rock.
     * <p>
     * At the foot - four blocks inside the footprint, over which the cut's own columns are cleared and laid again - the
     * rock stands at the build's own top for that depth, so nothing is buried and no face shows. East of the foot the
     * flank falls a block for a block until it meets the drawn country, and there it stops: the mountain never stands
     * over ground the drawing already has higher, so the stream and the marsh beyond it are the drawing's own. Past the
     * footprint's north and south ends the crest is eased to nothing over {@link #BREE_WRAP}, so the hill turns its
     * corners instead of ending in two faces. The flank carries the map's folded noise, faded in off the foot, so it
     * reads as a hillside and not as a cone.
     */
    private static int breeHill(int blockX, int blockZ, int height) {
        int east = BREE_X + BREE_WIDE - 1;
        int north = BREE_Z;
        int south = BREE_Z + BREE_DEEP - 1;
        if (blockX < east - BREE_FOOT) return height;
        if (blockZ < north - BREE_WRAP || blockZ > south + BREE_WRAP) return height;
        // The drawing's own water is not the hill's to bury: the stream runs at the town's southern foot, and rock
        // laid over a channel fills it and leaves the water a slot through stone. The river's own bank pass is what
        // meets the hill there.
        if (ArdaMasks.river(blockX, blockZ) || ArdaMasks.lake(blockX, blockZ)) return height;
        double top = BREE_Y + breeEdgeTop(blockZ) - BREE_BASE;
        // The crest is eased to the country past either end, so the hill turns its corners rather than ending in a face.
        double past = blockZ < north ? north - blockZ : blockZ > south ? blockZ - south : 0.0D;
        double turn = past <= 0.0D ? 1.0D : 1.0D - smooth(Mth.clamp(past / BREE_WRAP, 0.0D, 1.0D));
        double crest = height + (top - height) * turn;
        double out = blockX - (east - BREE_FOOT);
        double shaped = crest - out / BREE_FALL;
        if (shaped <= height) return height;
        // Broken by the map's own folded noise, faded in over the first twelve blocks of run so the join at the build
        // is the build's own shape and the noise belongs to the mountain.
        double bite = smooth(Mth.clamp((out - 2.0D) / 12.0D, 0.0D, 1.0D));
        double crag = 1.0D - Math.abs(fractal(blockX, blockZ, BREE_CRAG_SCALE, 53));
        crag += 0.5D * (1.0D - Math.abs(fractal(blockX, blockZ, 24, 59)));
        shaped += (crag / 1.5D - 0.5D) * 2.0D * BREE_CRAG * bite;
        return (int) Math.round(Math.max(height, shaped));
    }

    /** The build's own top along its east edge at a block of the cut's depth, read between the samples. */
    private static int breeEdgeTop(int blockZ) {
        int local = Mth.clamp(blockZ - BREE_Z, 0, BREE_DEEP - 1);
        int at = 0;
        while (at + 1 < BREE_EDGE_ZS.length && BREE_EDGE_ZS[at + 1] <= local) at++;
        if (at + 1 >= BREE_EDGE_ZS.length) return BREE_EDGE_TOPS[at];
        int from = BREE_EDGE_ZS[at];
        int to = BREE_EDGE_ZS[at + 1];
        double share = (local - from) / (double) (to - from);
        return (int) Math.round(BREE_EDGE_TOPS[at] + (BREE_EDGE_TOPS[at + 1] - BREE_EDGE_TOPS[at]) * share);
    }

    /**
     * Carn Dum's pin, which is the castle's north-west corner and the column the seat lays from.
     * <p>
     * The north-west plain's own block until the site is walked, 4,264, -8,000: ground 85 to 109 under the footprint
     * at the seat's stride of seven, which is the landing 105 the crag's levels are read over.
     */
    public static final int CARN_X = 4264;
    public static final int CARN_Z = -8000;
    /**
     * The town's footprint: 145 wide by 169 deep, the template's plan after its own quarter turn.
     * <p>
     * The castle came in 169 by 145 with the climb up its hill on its west face, which put the entrance into the crag's
     * split rather than out of it; `tools/carn_dum_turn.py` turned the file a quarter anticlockwise, so the entrance
     * faces south onto the apron and the town's high side backs onto the rock. The pin did not move and is still the
     * north-west corner, which is why the town now runs 24 blocks further south than the box it was cut to. On 9
     * December 2026 the owner set the town 32 blocks back into the split, so the crag stands over its rear third; its
     * pin carries the base course and not the ground under the footprint for that reason.
     */
    public static final int CARN_WIDE = 145;
    public static final int CARN_DEEP = 169;
    /**
     * The castle's base, which is the shelf's own top course and the slot's floor.
     * <p>
     * The north of Angmar stands on a shelf whose top is 152, read by {@link #carnDumShelf}: the plain under the castle
     * read 85 to 109, so the town stood at the edge of its own ground and the crag behind it grew out of nothing. One pad
     * a place raises it, and this is the highest of them - the castle's, which is the north of the mass - so the crag's
     * levels and the town's own seat are read over it.
     */
    public static final int CARN_BASE = 152;
    /** The slot between the fins: 50 wide, 110 long, its floor the base and its walls the fins' inner faces. */
    private static final int CARN_SLOT = 50;
    private static final int CARN_SLOT_DEEP = 110;
    /**
     * How thick each fin is, which with the slot makes the crag's spine 110 across, centred on the town's own 145.
     * <p>
     * The owner's look in a world found the crag read as two tall blocks of stone, because each fin was the whole
     * width the 169-block footprint left over - 59 thick - and its top was one flat course across all of that. His
     * first hand-built Carn Dum had two thin fins either side of a narrow open slot; the scan of it found them 28 to
     * 30 blocks thick, and 30 is the thicker end of that range. The slot keeps the 50 the bridge piece was cut for.
     */
    private static final int CARN_FIN = 30;
    /** Blocks of the town's own ground held flat around its footprint, so its seat and its drape read one level. */
    private static final int CARN_APRON = 8;
    /**
     * How far the apron's own edge wanders either side of {@link #CARN_APRON}, in blocks.
     * <p>
     * A plain eight-block border is a rectangle, and its south-east corner stood square where the pad's outline cut
     * inside it, so the owner saw one corner of flat ground at the castle's level. The border's edge reads the map's
     * own hash instead - two to fourteen blocks out - so it has bays like the outline above it, and the footprint it
     * is measured from is flat whatever the edge does.
     */
    private static final double CARN_APRON_WANDER = 6.0D;
    /**
     * The sunken town square on the castle shelf, as the owner laid it on 17 December 2026: 40 by 36 inside the iron
     * road ring, x 4213..4252 by z -7907..-7872, cut six courses below the 152 shelf to the court floor at 146.
     */
    private static final int CARN_SQUARE_WEST = 4213;
    private static final int CARN_SQUARE_EAST = 4252;
    private static final int CARN_SQUARE_NORTH = -7907;
    private static final int CARN_SQUARE_SOUTH = -7872;
    private static final int CARN_SQUARE_FLOOR = CARN_BASE - 6;
    /**
     * How many blocks of run one step of the town's rim takes, in blocks.
     * <p>
     * The four pads are cut to their own tops and the town's ground is held at 152, so where a pad's flat meets the
     * town's the two levels met in a wall - 14 courses at Urugarth's side of the town and 18 at Himbar's, in one
     * block, which the owner found in a world. There is no room for a slope: Urugarth's pieces stand 34 blocks from
     * the town's wall. The rim is a stair instead, so the cut may never stand more than a step of
     * {@link #CARN_STEP} below the town's ground for each seven blocks outside it.
     */
    private static final int CARN_RIM = 7;
    /**
     * How fast the short cliff at a pad's own edge climbs, in courses for each block of run, and how tall the face is.
     * <p>
     * A pad's edge was a bank rising one step of {@link #CARN_STEP} every {@link #CARN_TREAD} blocks - a course of
     * climb every seven blocks - so the cut planed the hillside down into a long shallow bowl and no pad read as a
     * shelf. The owner asked for hard-topped pads with a short cliff at each edge. The bank now stands a
     * {@link #CARN_LIP} face at the outline, two courses a block over three blocks, and climbs at the old rate beyond
     * it. A face as tall as the hill is not the answer: Gath Wor is cut into ground that stands sixty courses over it,
     * and a bank that climbed to the mass there left a quarry wall, so the face is a fixed six courses and the hill
     * above it is the hill.
     */
    private static final int CARN_CLIFF = 2;
    private static final int CARN_LIP = 6;
    /**
     * The shelf's five pads, as x, z, radius, the height the pad's top stands at, how much of the outline's wander the
     * pad takes, and whether it carries the town's apron.
     * <p>
     * One pad a place, from the shape the owner chose on 10 December 2026 ({@code docs/carn-dum-look.md}). The castle's
     * is the highest, at {@link #CARN_BASE}, and it is the north of the mass: nothing is raised north of it, it carries
     * the crag's base and the town's plateau, and the rest step down to the south. The four lower ones are four courses
     * apart, the owner's ask of the same day for walls to run round: Urugarth 144, Himbar 148, Balchorth 140, Gath Wor 136.
     * <p>
     * The last column marks the pad that carries the town. Its own footprint, and an apron of {@link #CARN_APRON}
     * blocks round it that wanders on {@link #CARN_APRON_WANDER}, are held at its top, because the seat, the crag's
     * slot floor and every piece laid there read that one level; outside that apron its outline wanders like the rest.
     * Held flat as a plain circle instead - the first try - the pad's
     * ladder drew the whole mass as a disc 1,500 blocks across, which the owner saw at once: the bays are what make it a
     * mountain and not a plateau.
     */
    private static final int[][] CARN_PADS = {
            {4336, -8010, 200, CARN_BASE, 100, 1},
            {4170, -7850, 145, CARN_BASE - 8, 100, 0},
            {4520, -7900, 155, CARN_BASE - 4, 100, 0},
            {4490, -7620, 155, CARN_BASE - 16, 100, 0},
            {4150, -7530, 145, CARN_BASE - 12, 100, 0},
    };
    /**
     * The legs' cuts, each as the west edge, the east edge, the far end's z, the neck's z, and the level whose shelf is
     * taken two courses down there. See {@link #carnLegCut}.
     * <p>
     * Himbar's is the 148 shelf's arm north of z -8,032, and Urugarth's the 144 shelf's arm north of z -7,958: both are
     * ten to sixty blocks wide over two hundred or more, and a ring walked round either runs up one side and back the
     * other. Urugarth's second is the 144 level east of x 4,300: there the 144 ground is not a flat at all but a band ten
     * to fourteen blocks wide that wanders three hundred blocks east of the fort, so a ring at 144 walks it twice over
     * the whole of that run. The bounds are set off the probe's dump of the ground on 11 December 2026 and hold every
     * column of each arm; nothing else at those levels lies inside them.
     * <p>
     * Balchorth's, added on 12 December 2026 before its wall was walked, is a barrier rather than an arm: the pad's
     * 140 flat at 4,150, -7,530 meets a 140 contour band at its north tip, and the band runs six hundred blocks north
     * and then east past the town's north side, so a ring at 140 walks the band as well as the pad - 1,639 rim columns
     * in the probe, and the band runs on outside the window. The row holds down the 140 ground in a short box across
     * the band's neck, so the pad's own rim is what is walked; the band north of the box keeps its ground and is a piece
     * of its own. The box stops short of the pad's flat east of x 4,143, so the pad keeps its whole floor. Probed on the
     * dump: 445 columns are held down and the pad's rim is 822 columns, closed, with no cut and none of its disc left
     * out. Gath Wor's 136 shelf needs no cut: its rim is 850 columns with one 15-column finger, which the leg test
     * takes.
     */
    private static final int[][] CARN_LEG_CUTS = {
            {4100, 4620, -8330, -8032, CARN_BASE - 4},
            {4070, 4170, -8200, -7958, CARN_BASE - 8},
            {4300, 4760, -8350, -7600, CARN_BASE - 8},
            {4080, 4143, -7700, -7673, CARN_BASE - 12},
    };
    /**
     * How far a pad's outline wanders off its radius, as a share of it, on two scales, and how far the field is nudged
     * after that.
     * <p>
     * A circle cut to its own radius draws five discs: every contour is concentric and where two pads meet the join is
     * a crease. Thirty per cent of the radius on a 190-block lattice and twelve on a 70-block one turns a circle into a
     * bayed outline, and the two nudges - three blocks at 48 and one and a half at 24 - break the steps into spurs and
     * closed rings. Both are the map's own hash, so the same ground comes back every time a chunk is made.
     */
    private static final double CARN_PAD_LOBE = 0.30D;
    private static final double CARN_PAD_EDGE = 0.12D;
    private static final double CARN_PAD_NUDGE = 3.0D;
    private static final double CARN_PAD_GRAIN = 1.5D;
    /**
     * The steps: two courses a step over fourteen blocks of tread, the owner's numbers of 10 December 2026.
     * <p>
     * At this rate a block of climb needs seven blocks of ground, so a pad's skirt is about 560 blocks long on the
     * north, where the drawn plain is 71, and a step or two on the south-east, where the ground it meets is 150. Four
     * courses a step over twenty-four was the first shelf and read as a stack of terraces; a course every two over
     * eight, the terrace the owner first asked for, read as a ramp.
     */
    private static final int CARN_STEP = 2;
    private static final int CARN_TREAD = 14;
    /** The last courses of the foot, over which the raise eases into the ground it meets, so the join has no edge. */
    private static final int CARN_FOOT_EASE = 12;
    /**
     * How near the drawing's water the shelf may come, in blocks: nothing raised inside eight of it, and full height
     * from forty-eight out.
     * <p>
     * The shelf is not the water's to fill or to roof. Held back, its foot ends on the drawn ground short of the river,
     * where before the steps ran into the water and left a slot along the join.
     */
    private static final int CARN_DRY_CLEAR = 8;
    private static final int CARN_DRY_FADE = 40;
    /**
     * The box the raised ground falls in, in blocks: the sweep of the shape above, plus a margin.
     * <p>
     * Every column outside it is answered before any noise is read, which is what keeps a height chain that runs over
     * the whole world cheap. The box was x 3,500..4,970 by z -8,960..-7,230; the pads' ladders rise past the old
     * east and south lines, so the cut at the box edge left a cliff along z -7,230. Widened on 18 December 2026 to
     * x 3,500..5,230 by z -8,960..-6,990, so the raise eases out inside the box. This is the box the chunks were
     * cleared in.
     */
    private static final int CARN_SWEEP_WEST = 3500;
    private static final int CARN_SWEEP_EAST = 5230;
    private static final int CARN_SWEEP_NORTH = -8960;
    private static final int CARN_SWEEP_SOUTH = -6990;
    /** How many blocks one cell of the shelf's own ground stands for, and the furthest distance from water it holds. */
    private static final int SHELF_CELL = 8;
    private static final int SHELF_DRY_MAX = 64;
    /** The lowest a pad's own height may read and still count as ground: under it the drawing is the ground. */
    private static final int CARN_PAD_FLOOR = 40;

    /**
     * The shelf's own ground, read once: the distance from every cell to the drawing's water, and the one piece of the
     * mass the castle's pad is on.
     * <p>
     * The mass is kept apart from the water because the shelf may not come nearer than eight blocks to it, and that
     * same band cuts the skirt in two where the river crosses it: the far bank then holds a piece of its own, which is
     * not kept. One mass, as the draft found it.
     */
    private record Shelf(short[] dry, byte[] mass, int west, int north, int wide, int deep) {
        /** The distance to drawn water at a column, in blocks, bilinear between the cells. */
        double dry(int blockX, int blockZ) {
            double across = (blockX - west) / (double) SHELF_CELL - 0.5D;
            double along = (blockZ - north) / (double) SHELF_CELL - 0.5D;
            int left = (int) Math.floor(across);
            int top = (int) Math.floor(along);
            double fx = across - left;
            double fz = along - top;
            double northWest = cell(left, top);
            double northEast = cell(left + 1, top);
            double southWest = cell(left, top + 1);
            double southEast = cell(left + 1, top + 1);
            return (northWest * (1.0D - fx) + northEast * fx) * (1.0D - fz)
                    + (southWest * (1.0D - fx) + southEast * fx) * fz;
        }

        private int cell(int across, int along) {
            if (across < 0 || along < 0 || across >= wide || along >= deep) return SHELF_DRY_MAX;
            return dry[along * wide + across];
        }

        /** Whether a column is on the piece of the mass the castle stands on, and not a skirt cut off across water. */
        boolean kept(int blockX, int blockZ) {
            int across = Math.floorDiv(blockX - west, SHELF_CELL);
            int along = Math.floorDiv(blockZ - north, SHELF_CELL);
            if (across < 0 || along < 0 || across >= wide || along >= deep) return false;
            return mass[along * wide + across] != 0;
        }
    }

    /** The shelf's own ground, built on the first column that asks for it and kept for the rest. */
    private static volatile Shelf CARN_SHELF;

    private static Shelf carnShelf() {
        Shelf ready = CARN_SHELF;
        if (ready != null) return ready;
        synchronized (ArdaMap.class) {
            if (CARN_SHELF == null) CARN_SHELF = buildShelf();
            return CARN_SHELF;
        }
    }

    /**
     * Reads the shelf's own ground: the distance from every cell to the drawing's water, by a two-pass chamfer, and the
     * piece of the mass the castle's pad stands on, found by walking out from it.
     */
    private static Shelf buildShelf() {
        int west = CARN_SWEEP_WEST - 64;
        int north = CARN_SWEEP_NORTH - 64;
        int wide = (CARN_SWEEP_EAST - CARN_SWEEP_WEST + 128) / SHELF_CELL;
        int deep = (CARN_SWEEP_SOUTH - CARN_SWEEP_NORTH + 128) / SHELF_CELL;
        short[] dry = new short[wide * deep];
        for (int along = 0; along < deep; along++) {
            for (int across = 0; across < wide; across++) {
                int x = west + across * SHELF_CELL + SHELF_CELL / 2;
                int z = north + along * SHELF_CELL + SHELF_CELL / 2;
                boolean water = ArdaMasks.river(x, z) || ArdaMasks.lake(x, z);
                dry[along * wide + across] = (short) (water ? 0 : SHELF_DRY_MAX);
            }
        }
        // A chamfer: a cell's edge or its corner, twice over, which is the distance to the nearest water to within a
        // block or two - closer than the fade needs.
        int edge = SHELF_CELL;
        int corner = SHELF_CELL * 3 / 2;
        for (int along = 0; along < deep; along++) {
            for (int across = 0; across < wide; across++) {
                int at = along * wide + across;
                int here = dry[at];
                if (across > 0) here = Math.min(here, dry[at - 1] + edge);
                if (along > 0) {
                    here = Math.min(here, dry[at - wide] + edge);
                    if (across > 0) here = Math.min(here, dry[at - wide - 1] + corner);
                    if (across < wide - 1) here = Math.min(here, dry[at - wide + 1] + corner);
                }
                dry[at] = (short) Math.min(here, SHELF_DRY_MAX);
            }
        }
        for (int along = deep - 1; along >= 0; along--) {
            for (int across = wide - 1; across >= 0; across--) {
                int at = along * wide + across;
                int here = dry[at];
                if (across < wide - 1) here = Math.min(here, dry[at + 1] + edge);
                if (along < deep - 1) {
                    here = Math.min(here, dry[at + wide] + edge);
                    if (across < wide - 1) here = Math.min(here, dry[at + wide + 1] + corner);
                    if (across > 0) here = Math.min(here, dry[at + wide - 1] + corner);
                }
                dry[at] = (short) Math.min(here, SHELF_DRY_MAX);
            }
        }
        byte[] mass = new byte[wide * deep];
        for (int along = 0; along < deep; along++) {
            for (int across = 0; across < wide; across++) {
                int at = along * wide + across;
                if (dry[at] <= CARN_DRY_CLEAR) continue;
                int x = west + across * SHELF_CELL + SHELF_CELL / 2;
                int z = north + along * SHELF_CELL + SHELF_CELL / 2;
                mass[at] = (byte) (carnPad(x, z) > CARN_PAD_FLOOR ? 1 : 0);
            }
        }
        // The castle's own cell is the piece that is kept; any other piece is the skirt across the water.
        byte[] kept = new byte[wide * deep];
        int home = Math.floorDiv(CARN_PADS[0][1] - north, SHELF_CELL) * wide
                + Math.floorDiv(CARN_PADS[0][0] - west, SHELF_CELL);
        if (home >= 0 && home < mass.length && mass[home] == 1) {
            int[] queue = new int[wide * deep];
            int head = 0;
            int tail = 0;
            queue[tail++] = home;
            kept[home] = 1;
            while (head < tail) {
                int at = queue[head++];
                int across = at % wide;
                int along = at / wide;
                for (int step = 0; step < 4; step++) {
                    if (step == 0 && across == 0) continue;
                    if (step == 1 && across == wide - 1) continue;
                    if (step == 2 && along == 0) continue;
                    if (step == 3 && along == deep - 1) continue;
                    int next = step == 0 ? at - 1 : step == 1 ? at + 1 : step == 2 ? at - wide : at + wide;
                    if (mass[next] != 1 || kept[next] == 1) continue;
                    kept[next] = 1;
                    queue[tail++] = next;
                }
            }
        } else {
            System.arraycopy(mass, 0, kept, 0, mass.length);
        }
        return new Shelf(dry, kept, west, north, wide, deep);
    }

    /**
     * The height the pads ask for at a column: the highest pad's own top, less a step for every fourteen blocks it is
     * outside that pad's outline, or {@link #CARN_PAD_FLOOR} when no pad reaches it.
     */
    private static int carnPad(int blockX, int blockZ) {
        int best = Integer.MIN_VALUE;
        for (int[] pad : CARN_PADS) {
            int here = carnPad(blockX, blockZ, pad);
            if (here > best) best = here;
        }
        return best;
    }

    private static int carnPad(int blockX, int blockZ, int[] pad) {
        int top = pad[3];
        // The town's own ground: the footprint, and an apron round it whose edge wanders, are the level its seat reads.
        if (pad[5] == 1 && carnApronOut(blockX, blockZ) <= 0.0D) return top;
        // A pad whose ladder is already under the floor at this distance cannot be the answer, and its noise is not read.
        double far = pad[2] * 1.42D + 6.0D + CARN_TREAD * ((top - CARN_PAD_FLOOR) / (double) CARN_STEP);
        if (Math.hypot(blockX - pad[0], blockZ - pad[1]) > far) return Integer.MIN_VALUE;
        double out = carnOut(blockX, blockZ, pad);
        if (out <= 0.0D) return top;
        return top - CARN_STEP * (int) Math.floor(out / CARN_TREAD);
    }

    /** How far a column stands outside the town's own ground: its footprint and the wandering apron round it. */
    private static double carnApronOut(int blockX, int blockZ) {
        double outside = Math.max(Math.max(CARN_X - blockX, blockX - (CARN_X + CARN_WIDE - 1)),
                Math.max(CARN_Z - blockZ, blockZ - (CARN_Z + CARN_DEEP - 1)));
        if (outside <= 0.0D) return outside;
        return outside - (CARN_APRON + CARN_APRON_WANDER * (2.0D * fractal(blockX, blockZ, 24, 35) - 1.0D));
    }

    /** How far a column stands outside a pad's wandering outline, in blocks: its radius, cut a circle and then wandered. */
    private static double carnOut(int blockX, int blockZ, int[] pad) {
        double wander = pad[4] / 100.0D;
        double run = Math.hypot(blockX - pad[0], blockZ - pad[1]);
        double edge = pad[2] * (1.0D + wander * (CARN_PAD_LOBE * (2.0D * fractal(blockX, blockZ, 190, 31) - 1.0D)
                + CARN_PAD_EDGE * (2.0D * fractal(blockX, blockZ, 70, 34) - 1.0D)));
        // A lower pad keeps to its own radius outward: the bays the wander cuts into it are kept, and the long arms it
        // throws out are not, so a flat is one compact shelf to lay a wall round. The castle's pad is not capped: its
        // outline is the town's own rim, and the rim stair round it is read from it.
        if (pad[5] == 0) edge = Math.min(edge, pad[2]);
        return run - edge
                + wander * (CARN_PAD_NUDGE * (2.0D * fractal(blockX, blockZ, 48, 32) - 1.0D)
                + CARN_PAD_GRAIN * (2.0D * fractal(blockX, blockZ, 24, 33) - 1.0D));
    }

    /**
     * The height the four lower pads' own flats ask for at a column: the lowest of their banks, in absolute height,
     * or {@link Integer#MAX_VALUE} where none of them reaches it, which cuts nothing. The lowest is the ground a cut
     * leaves where two banks cross, and a bank can only lower what it covers.
     * <p>
     * The pads were read as a raise alone, so the four lower ones did nothing: the castle's own ladder stands over
     * Urugarth and Himbar, and Gath Wor and Balchorth are under the drawing. A flat is a cut as well as a fill, so
     * each lower pad asks for its own top inside its outline and a bank climbing out of it at one step every fourteen
     * blocks, and the shelf takes the lower of that and the mass. A pad's bank only ever lowers the ground it covers,
     * so the castle's own ground is left alone above it.
     */
    private static int carnFlat(int blockX, int blockZ) {
        // The town's own ground is the castle's pad, held at its 152: a lower pad's bank reaches under it and used to cut
        // it, and only the rim stair kept the town whole. With the lower pads four courses apart the stair alone no longer
        // reaches, and the gate's own threshold dropped two courses - so the town is not a lower pad's to cut.
        if (carnApronOut(blockX, blockZ) <= 0.0D) return Integer.MAX_VALUE;
        int best = Integer.MAX_VALUE;
        for (int index = 1; index < CARN_PADS.length; index++) {
            int[] pad = CARN_PADS[index];
            if (Math.hypot(blockX - pad[0], blockZ - pad[1]) > pad[2] * 1.42D + CARN_TREAD * 40.0D) continue;
            int here = carnBank(blockX, blockZ, pad);
            if (here < best) best = here;
        }
        return best;
    }

    /**
     * The lowest top of the pads whose own outlines cover a column, or {@link Integer#MIN_VALUE} where none does.
     * <p>
     * The lowest is what two outlines that overlap agree on, the same way {@link #carnFlat} takes the lowest bank: a pad
     * is one height, so a column standing on two of them stands on the lower one's floor.
     */
    private static int carnFlatTop(int blockX, int blockZ) {
        int lowest = Integer.MIN_VALUE;
        for (int index = 1; index < CARN_PADS.length; index++) {
            int[] pad = CARN_PADS[index];
            if (Math.hypot(blockX - pad[0], blockZ - pad[1]) > pad[2] + CARN_PAD_NUDGE) continue;
            if (carnOut(blockX, blockZ, pad) > 0.0D) continue;
            if (lowest == Integer.MIN_VALUE || pad[3] < lowest) lowest = pad[3];
        }
        return lowest;
    }

    /**
     * One lower pad read as a flat: its top inside its outline, a short cliff at its edge, and the old bank beyond it.
     */
    private static int carnBank(int blockX, int blockZ, int[] pad) {
        double out = carnOut(blockX, blockZ, pad);
        if (out <= 0.0D) return pad[3];
        double face = CARN_LIP / (double) CARN_CLIFF;
        int lip = Math.min(CARN_LIP, CARN_CLIFF * (int) Math.floor(out));
        int beyond = CARN_STEP * (int) Math.floor(Math.max(0.0D, out - face) / CARN_TREAD);
        return pad[3] + lip + beyond;
    }

    /**
     * The gate the way out of Carn Dum leaves by: the recorded wall's own.
     * <p>
     * The wall is laid by {@link Contours} and the ground is shaped here, so the gate's column and the level its wall
     * stands at are read from the recorded line - `"carndum-curtain"` in {@code Contours.LINES} - rather than written
     * down a second time. A gate that moves takes its way with it. A line that cannot be found is a broken build and not
     * a world to guess at, so the class refuses to load without it.
     */
    private static final Contours.Gate CARN_WAY_GATE = Objects.requireNonNull(
            Contours.gate("carndum-curtain"),
            "Contours.LINES' carndum-curtain, which the way out of Carn Dum's gate is read from");

    /**
     * The way out of Carn Dum's gate: a half-round fan that takes one course off the lower half of every two-course
     * terrace it stands on, so the ground in front of the gate walks in steps of one and nothing is raised.
     * <p>
     * The ground off the gate is two-course terraces - the town's rim stair and the pads' own ladders - which a player
     * cannot walk up. The first two tries were a corridor and then an apron on a fixed grade; both cut and filled against
     * the ground, so the apron stood up to four courses proud at its own rim and left the terraces standing either side
     * of it. The way is the ground now: it never holds a level of its own, so it cannot stand proud, and it cuts one
     * course off the lower half of each terrace, which turns a step of two into two steps of one. The fan is the width of
     * the slope the cut is made over - the gate's own five blocks at the wall, widening on a half-ellipse to
     * {@link #CARN_WAY_SIDE} blocks either side at its foot 96 blocks out - and it cuts at most one course anywhere.
     * <p>
     * Only the terrace that made the column is halved, read off the risers of that one terrace and not off another's: the
     * taller of the town's rim stair and the lowest lower-pad bank, or the pad ladder the ground is raised to. The cut is
     * ground and not blocks: the shelf's own height carries it, so nothing is laid.
     */
    private static final int CARN_WAY_WIDE = 5;
    private static final int CARN_WAY_REACH = 96;
    /**
     * How far south of the gate's own line the way leaves the ground alone, in blocks.
     * <p>
     * The curtain wall's rim is the edge of the ground standing at its own 152, and the wall's stones are read off that
     * rim: it stands two columns inside it and three thick. A cut that reaches the rim notches it, and the notch is what
     * the wall then follows - the line dives round it and the gate comes out bent. Eight blocks clear the wall's own
     * four rows and the two-course erosion the trace reads them through, so the rim at the gate is the one the wall was
     * first laid on, and the way's own first step is the shelf's at four blocks out.
     */
    private static final int CARN_WAY_CLEAR = 4;
    /** How far either side of the gate's column the fan reaches at its foot, in blocks. */
    private static final int CARN_WAY_SIDE = 24;
    /**
     * The gate threshold: the 6-wide iron road through the gate passage, and the short stair in front of it.
     * <p>
     * The wall gate at 4,296, -7,826 is 19 deep at base 152, so its south face stands 11 blocks south of the recorded
     * gate line and its underpin fills the footprint up to 151. The gate fan and the town's rim stair drop the ground
     * under that footprint to 149-150 and to 147-148 just south of it, so the draped road sank under the apron and off
     * the gatehouse face. The passage is held at the gate floor 152 to the south face, then four one-course steps run
     * down to the road at 148: `CARN_BASE - 1` at z -7,807 to `CARN_BASE - 4` at -7,804. The road lots at 4,321,
     * -7,819 and 4,321, -7,803 drape to these heights, so the road reaches the gate flush and walks down in steps of
     * one.
     */
    private static final int CARN_GATE_WALK_WEST = 4321;
    private static final int CARN_GATE_WALK_EAST = 4326;
    private static final int CARN_GATE_FACE = 11;
    private static final int CARN_GATE_STEPS = 4;

    /**
     * The way's own floor at a column: the shelf's ground, one course lower where the column stands on the lower half of
     * a two-course terrace, and the shelf's ground unchanged elsewhere. {@link Integer#MAX_VALUE} is off the fan, which
     * leaves the column as the shelf makes it.
     */
    private static int carnWay(int blockX, int blockZ, int made) {
        int run = blockZ - CARN_WAY_GATE.z();
        if (run < CARN_WAY_CLEAR || run >= CARN_WAY_REACH) return Integer.MAX_VALUE;
        // A gate at or under the first pad's own top has nothing to come down to.
        if (CARN_WAY_GATE.level() <= CARN_PADS[1][3]) return Integer.MAX_VALUE;
        double left = 1.0D - run / (double) CARN_WAY_REACH;
        double half = CARN_WAY_WIDE / 2.0D
                + (CARN_WAY_SIDE - CARN_WAY_WIDE / 2.0D) * Math.sqrt(Math.max(0.0D, 1.0D - left * left));
        if (Math.abs(blockX - CARN_WAY_GATE.x()) > half) return Integer.MAX_VALUE;
        return carnOnLowerHalf(blockX, blockZ, made) ? made - 1 : made;
    }

    /**
     * The gate threshold's floor at a column: the gate floor 152 through the passage to the gatehouse's south face,
     * then one course lower on each of the four stair rows down to the road at 148. Columns off the threshold keep the
     * ground they were given.
     */
    private static int carnGateThreshold(int blockX, int blockZ, int made) {
        if (blockX < CARN_GATE_WALK_WEST || blockX > CARN_GATE_WALK_EAST) return made;
        int run = blockZ - CARN_WAY_GATE.z();
        if (run < 0 || run > CARN_GATE_FACE + CARN_GATE_STEPS - 1) return made;
        if (run <= CARN_GATE_FACE) return CARN_BASE;
        return CARN_BASE - (run - CARN_GATE_FACE);
    }

    /**
     * Whether a column stands on the lower half of the two-course terrace that made its ground: half a tread past the
     * step it stands on, so that one course off it leaves two steps of one where there was one of two.
     * <p>
     * The terrace is read only where its own level is the ground, because a tread is halved off its own risers: the
     * taller of the town's rim stair and the lowest lower-pad bank - the two terms {@code carnShelfGround} takes the
     * maximum of - or, past the raise's own taper, the ladder of the pad the column is raised to. A flat is never cut,
     * so a pad's ladder is read only past its first tread.
     */
    private static boolean carnOnLowerHalf(int blockX, int blockZ, int made) {
        double outside = Math.max(0.0D, Math.min(carnOut(blockX, blockZ, CARN_PADS[0]),
                carnApronOut(blockX, blockZ)));
        int stair = CARN_BASE - CARN_STEP * (int) Math.floor(outside / CARN_RIM);
        int cut = carnFlat(blockX, blockZ);
        boolean halve;
        if (stair >= Math.min(made, cut)) {
            halve = outside - CARN_RIM * Math.floor(outside / CARN_RIM) >= CARN_RIM / 2.0D;
        } else {
            halve = false;
            double face = CARN_LIP / (double) CARN_CLIFF;
            for (int index = 1; index < CARN_PADS.length; index++) {
                int[] pad = CARN_PADS[index];
                if (carnBank(blockX, blockZ, pad) != Math.min(made, cut)) continue;
                double out = Math.max(0.0D, carnOut(blockX, blockZ, pad) - face);
                halve |= out - CARN_TREAD * Math.floor(out / CARN_TREAD) >= CARN_TREAD / 2.0D;
            }
        }
        for (int[] pad : CARN_PADS) {
            if (carnPad(blockX, blockZ, pad) != made) continue;
            double out = carnOut(blockX, blockZ, pad);
            if (out < CARN_TREAD) continue;
            halve |= out - CARN_TREAD * Math.floor(out / CARN_TREAD) >= CARN_TREAD / 2.0D;
        }
        return halve;
    }

    /**
     * The shelf: the pads' own ground, its foot eased into the drawing, and its ground held back from drawn water.
     * <p>
     * A column outside the sweep is answered before any noise is read. Inside it, the pads give the height they ask for,
     * and the raise over the drawing is cut by two things: how near drawn water the column stands - nothing inside eight
     * blocks, full height from forty-eight - and the foot's own ease over its last twelve courses, so the lowest step
     * meets the ground it stands on. The mass is kept whole, so a skirt cut off across the river is not raised at all.
     */
    private static int carnDumShelf(int blockX, int blockZ, int height) {
        if (blockX < CARN_SWEEP_WEST || blockX > CARN_SWEEP_EAST
                || blockZ < CARN_SWEEP_NORTH || blockZ > CARN_SWEEP_SOUTH) {
            return height;
        }
        int made = carnShelfGround(blockX, blockZ, height);
        // The way out of the gate is a cut of that ground and never a level of its own, so it cannot stand proud.
        int way = Math.min(made, carnWay(blockX, blockZ, made));
        // The threshold is the one place the shelf's ground is set outright, so the gate's road meets its floor and
        // steps down to the fan in single courses rather than sinking under the gatehouse's underpin.
        return carnGateThreshold(blockX, blockZ, way);
    }

    /** The shelf's own ground at a column, before the gate's way cuts it: the raise, the flats and the town's rim. */
    private static int carnShelfGround(int blockX, int blockZ, int height) {
        int made = height;
        int want = carnPad(blockX, blockZ);
        if (want != Integer.MIN_VALUE && want > height) {
            Shelf shelf = carnShelf();
            double clear = shelf.dry(blockX, blockZ);
            if (clear > CARN_DRY_CLEAR && shelf.kept(blockX, blockZ)) {
                double taper = smooth(Math.min(1.0D, (clear - CARN_DRY_CLEAR) / (double) CARN_DRY_FADE));
                double risen = (want - height) * taper;
                risen *= smooth(Math.min(1.0D, risen / CARN_FOOT_EASE));
                int added = (int) Math.round(risen);
                if (added > 0) made = height + added;
            }
        }
        // A pad's own flat is one height: the ground is filled to the pad's top where the drawing is lower and cut to it
        // where the drawing is higher, so a shelf is a level floor to lay a wall round and not the hill it was cut from.
        // The cut is the same rule as the fill, 13 December 2026: a hill left standing inside a lower pad's outline is
        // an island of its own level, and the wall reads that island's edge instead of the shelf's rim - which is what
        // the owner met on Gath Wor's 136 and Balchorth's 140, where the wall ran a hundred blocks inside the shelf
        // round a hill the fill alone never touched. The town's own ground is not a lower pad's to cut, and neither is
        // the shelf's water.
        int flat = carnFlatTop(blockX, blockZ);
        if (flat != Integer.MIN_VALUE) {
            Shelf shelf = carnShelf();
            if (shelf.dry(blockX, blockZ) > CARN_DRY_CLEAR && shelf.kept(blockX, blockZ)
                    && carnApronOut(blockX, blockZ) > 0.0D) {
                made = flat;
            }
        }
        // The four lower pads are flats of their own, cut into the mass - and the town's rim is a stair down to them,
        // so a pad's flat never meets the town's ground in a wall.
        int cut = carnFlat(blockX, blockZ);
        double outside = Math.max(0.0D, Math.min(carnOut(blockX, blockZ, CARN_PADS[0]),
                carnApronOut(blockX, blockZ)));
        int stair = CARN_BASE - CARN_STEP * (int) Math.floor(outside / CARN_RIM);
        int ground = carnLegCut(blockX, blockZ, Math.max(Math.min(made, cut), stair));
        // The two built hills come last, so no pad rule cuts them back to the flat they stand in.
        int built = carnBank(blockX, blockZ, carnMound(blockX, blockZ, ground));
        // The sunken town square on the castle shelf: a 40 by 36 hollow inside the iron road ring, cut six courses
        // below the shelf to the court floor at 146. Its walls, stairs, court and fittings read that floor in CarnCastle.
        if (blockX >= CARN_SQUARE_WEST && blockX <= CARN_SQUARE_EAST
                && blockZ >= CARN_SQUARE_NORTH && blockZ <= CARN_SQUARE_SOUTH) {
            return Math.min(built, CARN_SQUARE_FLOOR);
        }
        return built;
    }

    /**
     * Balchorth's mound: the ground the town's five terraces were drawn for, raised out of the pad they were cut into.
     * <p>
     * The pad was made one flat at 140 on 10 December 2026, and the five fronts and their nine buildings were laid out
     * on the valley's flank at 144, 150, 156, 162 and 168. Each wall's base is its level less eight, so with the ground
     * at 140 the first front showed four courses and the four above it stood on air. This is the flank read back out of
     * a flat: 27 rows of platform at each level, the wall's own three rows standing in the level below it, so each
     * front shows its six courses with its plinth sunk two; the last platform runs 35 rows for the hall's own 35.
     * <p>
     * The east flank and the back run out over the same {@link #CARN_MOUND_FALL} blocks, eased, so the hill still
     * falls to the pad on two sides. Every course of it is a raise: nothing is cut, so the pad's 140 level set keeps
     * its own outline and the ring already recorded round it walks the same rim.
     * <p>
     * Widened on 15 December 2026 for the owner's finished layout ({@link com.greatorator.tolkienmobs.faction.CarnBalchorth}):
     * the new ring circuit stands at x 4,155..4,227 instead of the five fronts' 4,170..4,221, so the terraces' own
     * columns now run x 4,158..4,224, the inside of that ring, and the west flank started from 4,158. The east flank
     * still stops at 4,241, the ring's inner face, over 17 rows instead of 20.
     * <p>
     * The west flank was dropped on 16 December 2026 by the owner's pick ({@link #CARN_MOUND_WEST}): its fall buried
     * the flat street's east lane, the forecourt slab at 4,143,-7,628 and the east end of the jog. The terrace now
     * rises straight from the pad at x 4,158 and the ring wall at x 4,155..4,157 stands as its face, underpinned down
     * to 140 by {@code Sites.balchorth}.
     */
    // The mound stands ten blocks north of where it was drawn, at its first length, by the owner's move on
    // 13 December 2026, and four blocks north again on his look at it in a world: at -7,614 the ring's walk still took
    // the hill's south-east corner, where its own columns stand at x 4,235 to 4,243 by z -7,432 to -7,441, and the wall
    // closed round the hill instead of running past it.
    private static final int CARN_MOUND_NORTH = -7622;
    /** The flat the five terraces were cut into, and the first platform's north row. */
    private static final int CARN_MOUND_FOOT = 140;
    private static final int CARN_MOUND_ROW = -7619;
    /** The terraces' own 67 columns, x 4,158..4,224: the inside of the finished ring wall. */
    private static final int CARN_MOUND_STEP_WEST = 4158;
    private static final int CARN_MOUND_STEP_EAST = 4224;
    /**
     * How far the mound's falling sides run out from the terraces' own columns to the pad's 140, in blocks: the back
     * and the east flank take the run of 20; the west has no fall since 16 December 2026.
     * <p>
     * They were three different lengths - 66 blocks west, 14 east and 37 rows at the back - and the owner saw the fault
     * from the low end on 14 December 2026: one flank was a long apron and the other a short steep face. The east is
     * the side the ring limits: the wall's inner face stands at x 4,242 to 4,249 on the mound's rows, so the east foot
     * stops at 4,241 and the flank runs its 17 rows from 4,224 to 4,241. The back keeps the run of 20.
     */
    private static final int CARN_MOUND_FALL = 20;
    /**
     * The west edge, 4,158: the terraces' own west column. The west flank was dropped on 16 December 2026 by the
     * owner's pick, because its fall over x 4,138..4,157 buried the flat street's east lane (x 4,143..4,152), the
     * forecourt slab at 4,143,-7,628 and the east end of the jog one to eight courses over the deck at 140.
     */
    private static final int CARN_MOUND_WEST = CARN_MOUND_STEP_WEST;
    private static final int CARN_MOUND_EAST = 4241;
    /** The back's last row: the hall's own 35 rows, then the same fall of {@link #CARN_MOUND_FALL} rows. */
    private static final int CARN_MOUND_SOUTH = CARN_MOUND_ROW + 142 + CARN_MOUND_FALL;

    private static int carnMound(int blockX, int blockZ, int ground) {
        if (blockX < CARN_MOUND_WEST || blockX > CARN_MOUND_EAST
                || blockZ < CARN_MOUND_NORTH || blockZ > CARN_MOUND_SOUTH) {
            return ground;
        }
        int row = blockZ - CARN_MOUND_ROW;
        int floor = CARN_MOUND_FOOT;
        int level;
        if (row < 0) {
            level = floor;
        } else if (row < 27) {
            level = 144;
        } else if (row < 54) {
            level = 150;
        } else if (row < 81) {
            level = 156;
        } else if (row < 108) {
            level = 162;
        } else if (row < 143) {
            level = 168;
        } else {
            // The back falls to the pad past the hall's own 35 rows over the same CARN_MOUND_FALL rows the flanks take,
            // so the hill ends in the same slope on all three falling sides.
            level = 168 - (int) Math.round((168 - floor)
                    * smooth(Math.min(1.0D, (row - 142) / (double) CARN_MOUND_FALL)));
        }
        // The east flank falls from the terraces to the pad over the same run as the back. The west has no fall since
        // 16 December 2026, so the street and forecourt west of x 4,158 stand on the flat at 140. A fall cut off at the
        // box's edge is the flat cliff the owner saw on the hill's sides on 13 December 2026; the ease starts the fall
        // gently under the terraces, so it reads as a hill and not as a sawn block.
        int out = blockX - CARN_MOUND_STEP_EAST;
        if (out > 0) {
            level -= (int) Math.round((level - floor) * smooth(Math.min(1.0D, out / (double) CARN_MOUND_FALL)));
        }
        return Math.max(ground, Math.max(level, floor));
    }

    /**
     * Gath Wor's bank: the hill the hold's face is cut into, raised out of its pad.
     * <p>
     * The pad is one flat at 136 under the hold's 34 by 30 footprint, and the drawn ground there was 184 to 195 - so the
     * face, 13 to 18 courses above its base, would have stood on a plain with its yard on the same plain and no rise
     * behind it. This is that rise: the bank runs from z -7,551 (one course over the pad, half 14 wide) up to its crest
     * 147 at -7,540 (half 52) and back down to one course over the pad at -7,522 (half 32). The hold's own back wall is
     * seven to ten courses high, so the bank takes the hill over it and the face still stands above the crest.
     * <p>
     * The floor in front of the gate is left at the pad's own 136 rather than cut into a hollow. Every course of the
     * bank is a raise, so the 136 flat has a hole where the bank stands.
     * <p>
     * The bank stood at z -7,521..-7,492 until 16 December 2026. There its foot lay close to the pad's south rim, and
     * the 136 rim round its foot joined the shelf's rim as one piece, so the ring the world lays walked round the bank
     * as well as the shelf (1,046 columns, 12 towers). The owner picked moving it 30 north over removing it: here the
     * 136 rim round the bank's foot is a closed loop of its own, the ring's trace keeps to the piece its point stands
     * on, and the ring is the shelf's rim alone (830 columns, 10 towers).
     */
    private static final int CARN_BANK_WEST = 4444;
    private static final int CARN_BANK_EAST = 4548;
    private static final int CARN_BANK_NORTH = -7551;
    private static final int CARN_BANK_SOUTH = -7522;
    private static final int CARN_BANK_MIDDLE = 4496;
    private static final int CARN_BANK_FOOT = 136;
    /**
     * The bank's own section, north to south: the row, the height it stands at and half its width there.
     * <p>
     * No row stands at the pad's own 136: a foot at the flat's level joins the flat's level set and the rim walk
     * follows it. The bank's foot is one course above the pad, and its north face is a slope over the eleven rows
     * from -7,551 to the crest rather than the four it had.
     */
    private static final int[][] CARN_BANK_ROWS = {
            {-7551, 137, 14},
            {-7540, 147, 52},
            {-7522, 137, 32}};

    private static int carnBank(int blockX, int blockZ, int ground) {
        if (blockX < CARN_BANK_WEST || blockX > CARN_BANK_EAST
                || blockZ < CARN_BANK_NORTH || blockZ > CARN_BANK_SOUTH) {
            return ground;
        }
        int level = CARN_BANK_FOOT;
        int half = 17;
        for (int row = 0; row < CARN_BANK_ROWS.length - 1; row++) {
            int[] near = CARN_BANK_ROWS[row];
            int[] far = CARN_BANK_ROWS[row + 1];
            if (blockZ < near[0] || blockZ > far[0]) continue;
            int span = far[0] - near[0];
            int along = blockZ - near[0];
            level = near[1] + (far[1] - near[1]) * along / span;
            half = near[2] + (far[2] - near[2]) * along / span;
            break;
        }
        // The bank falls to the pad either side, eased over its own width, the way Balchorth's mound's sides do: a
        // straight fall cut off at the plan's edge is a sawn face, and the foot stands one course above the pad so
        // that it is not part of the flat's level set at all.
        int out = Math.abs(blockX - CARN_BANK_MIDDLE);
        if (out >= half) return ground;
        double fall = 1.0D - smooth(out / (double) half);
        return CARN_BANK_FOOT + 1 + (int) Math.round((level - CARN_BANK_FOOT - 1) * fall);
    }

    /**
     * The leg's cut: the shelf's northern arm, taken two courses down so it is not the ring's shelf.
     * <p>
     * On 11 December 2026 the owner cut a notch in that arm in a world, to see whether the ring would turn at the open
     * ground, and it laid a span across the notch instead - because the rim is read from the ground the drawing makes
     * and never from the world's blocks. His ask is the same change made where the code reads it: take the arm's
     * terrain away, so the shelf ends at the neck and no rim runs up the arm for a wall to stand on.
     * <p>
     * The arm is the shelf north of z {@code -8032}, inside x 4,150..4,620, measured off the probe's dump of the ground
     * on that day: 148 runs there from 4,526..4,588 at -8,030 to 4,199..4,222 at -8,260, and nothing else at 148 lies
     * inside those bounds. Its floor is 146, two courses under the shelf and the owner's own number. A floor is not a
     * bank, so nothing climbs out of it through 148 and draws a fresh rim round the cut: the ground it meets is the
     * pads' own 150 and 152, and a column the shelf does not stand at keeps its ground untouched.
     */
    private static int carnLegCut(int blockX, int blockZ, int ground) {
        for (int[] cut : CARN_LEG_CUTS) {
            if (ground != cut[4] || blockZ > cut[3] || blockZ < cut[2]) continue;
            if (blockX < cut[0] || blockX > cut[1]) continue;
            return ground - 2;
        }
        return ground;
    }
    /**
     * How fast a fin's top falls from its ridge to its faces, in blocks per block.
     * <p>
     * One is the talus' own rate. It is what keeps a fin from being a slab: a 30-block blade then loses a course a
     * block either way from its two-wide ridge, so its top is a contour and not a pavement, and the pair reads as two
     * summits with a split between them.
     */
    private static final double CARN_CREST = 1.0D;
    /**
     * The two fins, in absolute height: 287 west and 295 east.
     * <p>
     * The owner's peak stood 135 over its plain at 240; the shelf under it is 47 higher now, so both fins rise with it
     * and keep the same clearance. The east fin is eight higher because the first crag's summit stood east of its slot,
     * and a pair of level fins reads as a wall rather than a split peak. They are absolute rather than offsets from the
     * base, so that a re-pin does not carry Angmar's highest point with it. The town's crown stands at 264 over the
     * shelf, so the fins clear it by 23 and 31.
     */
    private static final int CARN_FIN_WEST = 287;
    private static final int CARN_FIN_EAST = 295;
    /** Blocks of height the talus loses for a block of run out from a fin: the rate {@code crag_build.py} draws. */
    private static final double CARN_FALL = 1.7D;
    /** The furthest the talus can run before it is under the shelf: 295 less 152, over 1.7 - 84 blocks, inside this. */
    private static final int CARN_REACH = 120;
    /**
     * The line Angmar's surface gives bare rock above: 195, forty-three over the base.
     * <p>
     * The fins and the upper flanks are stone, and the talus below stays the coarse dirt, podzol and grass the biome
     * already lays - so the line is set where the skirt has become rock and not at the foot, or the whole crag would
     * be bare and the country around it would read as a quarry.
     */
    public static final int CARN_ROCK = 195;
    /**
     * How high each fin's ridge stands at the crag's two ends, in absolute height: 197, forty-five over the base. The
     * ends keep the slot's own walls above its floor at the mouth - 175 against 152 - so the split opens as a cut and
     * not as a rise, and the bridge's ends keep rock at their springings.
     * <p>
     * The owner's look of 9 December 2026 found the fins' two ends flat planes, a sawn block standing on the plain. A
     * mountain split in half has no end face: its ridge comes down to the ground at both ends and the cut is the only
     * vertical side it has. On 10 December he found the tops still too flat, and they are a ridge now rather than a
     * table: the crest climbs from this height at the front and the back to the crown over the middle of the spine,
     * on {@link #CARN_CLIMB}, with {@link #CARN_RIBS} cutting notches into its shoulders.
     */
    private static final int CARN_NOSE = 197;

    /** How far the flanks' folded noise moves them, in blocks. */
    private static final int CARN_BITE = 6;
    /**
     * How the crest climbs from the nose at each end of the spine to its crown, as the power of the run along it.
     * <p>
     * Under one the climb is steep at the nose and gentle at the crown, so a fin comes to a summit rather than running
     * level for thirty blocks and ending in a blunt shoulder. Point eight keeps the crown broad enough for the bridge's
     * springings, which stand at 274 over the slot's 152.
     */
    private static final double CARN_CLIMB = 0.8D;
    /**
     * How deep the drawing's noise cuts the crest, in blocks, and how far from the crown it starts.
     * <p>
     * A ridge with no notches is a dome whatever its profile: these are read as a cut, so no course of a fin stands
     * over 287 or 295, and they are held off the middle thirty blocks where the bridge's deck meets the rock.
     */
    private static final double CARN_RIBS = 8.0D;
    private static final double CARN_RIBS_OFF = 30.0D;

    /**
     * Carn Dum's crag: two rock fins with a slot between them, raised by the heightmap rather than laid as a build.
     * <p>
     * The castle is set into it - the town in the mouth of the slot, a bridge over it - so the mass cannot be a
     * template: it has to be ground, or the seat, the drape and everything that reads the ground would meet a plain
     * with a building standing on it. This is the second massif read off a build, and it follows {@link #breeHill}'s
     * rule rather than a crown's: the fins' own tops are flat, their flanks fall at the talus' rate, and the map's
     * folded noise is faded in off the fin so the flanks read as rock rather than as cones.
     * <p>
     * The south face stands one block north of the footprint, so not one column of the town's own ground is touched:
     * the seat samples the footprint and the drape grades the ring to its skirt, and both have to read the drawing
     * they were measured on. Everything the crag adds is north of that face and west, east and north of the fins.
     * <p>
     * The slot is cut rather than raised: its floor is the seat's landing and its walls are the fins' inner faces at
     * full height, which is the one place the shape is deliberately vertical. Levels, the slot and the talus are the
     * ones {@code tools/crag_build.py} reads and {@code docs/carn-dum-look.md} decides - base 105, west fin 240, east
     * fin 248, slot 50 wide by 110 long, the fins 30 thick - and the heights are absolute rather than offsets, because
     * a peak that rose with its hill would stop being the highest thing in Angmar.
     * <p>
     * Each fin's own top is a ridge rather than a course: it falls from the fin's middle to both its faces, so the two
     * read as thin blades with summits. The fins are centred on the town's 145, which leaves 17 blocks of plain at
     * either end of the rear wall where the talus falls in.
     */
    private static int carnDumCrag(int blockX, int blockZ, int height) {
        // The footprint and everything south of it is the drawing's own ground, untouched.
        if (blockZ >= CARN_Z) return height;
        int front = CARN_Z - 1;
        int back = front - CARN_SLOT_DEEP + 1;
        int margin = (CARN_WIDE - 2 * CARN_FIN - CARN_SLOT) / 2;
        int westFrom = CARN_X + margin;
        int westTo = westFrom + CARN_FIN - 1;
        int slotFrom = westTo + 1;
        int slotTo = slotFrom + CARN_SLOT - 1;
        int eastFrom = slotTo + 1;
        int eastTo = eastFrom + CARN_FIN - 1;
        // Past the talus' reach the crag cannot stand over the drawing, so the column is left as it was drawn.
        if (blockX < westFrom - CARN_REACH || blockX > eastTo + CARN_REACH) return height;
        if (blockZ < back - CARN_REACH) return height;
        // Nought on the rock itself: a column inside a fin is no distance out, not a negative one.
        int dz = Math.max(0, Math.max(back - blockZ, blockZ - front));
        double westOut = carnRun(Math.max(0, Math.max(westFrom - blockX, blockX - westTo)), dz);
        double eastOut = carnRun(Math.max(0, Math.max(eastFrom - blockX, blockX - eastTo)), dz);
        // The slot is one level: the seat's landing, cut into whatever stands between the fins.
        if (blockX >= slotFrom && blockX <= slotTo && blockZ >= back && blockZ <= front) {
            return Math.max(height, CARN_BASE);
        }
        double shaped = Math.max(CARN_FIN_WEST - CARN_FALL * westOut, CARN_FIN_EAST - CARN_FALL * eastOut);
        // A ridge, not a table: the crest climbs from the nose at each end of the spine to its crown in the middle, so
        // each fin comes to a summit instead of running level and ending in a blunt shoulder. The climb is taken off the
        // talus as well, so the whole mass steps down together rather than leaving a shell of scree round a crest that
        // has dropped away from it.
        double toEnd = Mth.clamp(Math.min(blockZ - back, front - blockZ) / (double) (CARN_SLOT_DEEP / 2), 0.0D, 1.0D);
        double climb = Math.pow(toEnd, CARN_CLIMB);
        // Notches on the drawing's own folded noise, so the ridge has summits and gaps between them rather than one
        // smooth dome. Held off the crown, where the bridge's deck has to meet rock.
        double away = smooth(Mth.clamp(Math.abs(blockZ - (back + front) / 2.0D) / CARN_RIBS_OFF, 0.0D, 1.0D));
        double rib = 0.0D;
        if ((blockX >= westFrom && blockX <= westTo) || (blockX >= eastFrom && blockX <= eastTo)) {
            double grain = 1.0D - Math.abs(fractal(blockX, blockZ, 40, 77));
            grain += 0.5D * (1.0D - Math.abs(fractal(blockX, blockZ, 13, 79)));
            rib = CARN_RIBS * Mth.clamp(grain / 1.5D, 0.0D, 1.0D) * climb * away;
        }
        // A fin stands on its own blade and not on its whole rectangle: its top falls from its two-wide ridge to both
        // faces, so a 30-block fin is a contour and not a pavement.
        if (blockX >= westFrom && blockX <= westTo) {
            shaped = Math.min(shaped, CARN_FIN_WEST - CARN_CREST * carnCrest(westFrom, westTo, blockX) - rib);
        }
        if (blockX >= eastFrom && blockX <= eastTo) {
            shaped = Math.min(shaped, CARN_FIN_EAST - CARN_CREST * carnCrest(eastFrom, eastTo, blockX) - rib);
        }
        shaped -= (Math.max(CARN_FIN_WEST, CARN_FIN_EAST) - CARN_NOSE) * (1.0D - climb);
        if (shaped <= height) return height;
        // Broken by the map's own folded noise, faded in off the fins so the join is the fin's own edge.
        double out = Math.min(westOut, eastOut);
        double bite = smooth(Mth.clamp((out - 2.0D) / 12.0D, 0.0D, 1.0D));
        if (bite > 0.0D) {
            double grain = 1.0D - Math.abs(fractal(blockX, blockZ, 48, 71));
            grain += 0.5D * (1.0D - Math.abs(fractal(blockX, blockZ, 16, 73)));
            shaped += (grain / 1.5D - 0.5D) * 2.0D * CARN_BITE * bite;
        }
        return (int) Math.round(Math.max(height, shaped));
    }

    /** How far a column stands outside its fin's two-wide ridge, in blocks: nought on the ridge itself. */
    private static double carnCrest(int from, int to, int blockX) {
        double middle = (from + to) / 2.0D;
        return Math.max(0.0D, Math.abs(blockX - middle) - 1.0D);
    }

    /** How far a column stands from a fin's rectangle, corner and all: nought on the rock face itself. */
    private static double carnRun(int across, int along) {
        return Math.hypot(across, along);
    }

    /**
     * A drawn channel whose level is a placed build's rather than the drawing's.
     * <p>
     * A drawn river normally stands at the height of the ground it is drawn on, and needs nothing: its water is the
     * country's. A channel that is leaving a build is the other case, and the Shire's village was the one that needed
     * it: it stood at -700, 33, -512 with its water nine over that base, so the river in it ran at 42, and the drawn
     * channel the branch ran out to was painted higher than that where the two met and fell to the sea along its own
     * course. A level taken from the drawing alone would therefore have run the arm up over the wall it left by; the
     * build's level is what held it down, and the grade is what let it fall to the drawn channel's own water at the
     * fork rather than arriving under it. The village stands at the pond now, level with the water it opens onto, and
     * nothing carries a channel - {@link #CHANNELS} says so.
     * <p>
     * So a carried channel's level is read from the build and not from the ground: it leaves the build at
     * {@code water} and falls one block in every {@link #grade} of run, arriving at the Y the mask draws at
     * (-770, 246) at the drawn river's own water, which the level's own reach turns into a step at the confluence
     * rather than a wall. Everything else the drawn-water path already does follows from that one
     * number: the bed is cut under the surface, so the branch is a channel thirteen deep at the wall that opens out to
     * two at the fork, and the ground beside it is graded against the water that is really there rather than against
     * the hillside above it.
     * <p>
     * The level is the build's own rather than a number of the Shire's: a second build with a channel out of it is an
     * entry in {@link #CHANNELS} with its own pin, its own water lift and its own grade, and nothing in this rule has
     * to be copied to say so.
     */
    private record Channel(int water, int grade, int reach, int[] alongX, int[] alongZ,
                           double[] legs, double[] starts) {
        /** A channel with its legs measured: how long each is, and where each begins along the course. */
        static Channel of(int water, int grade, int reach, int[] alongX, int[] alongZ) {
            double[] legs = new double[alongX.length - 1];
            double[] starts = new double[alongX.length - 1];
            double total = 0.0D;
            for (int leg = 0; leg < legs.length; leg++) {
                starts[leg] = total;
                legs[leg] = Math.hypot(alongX[leg + 1] - alongX[leg], alongZ[leg + 1] - alongZ[leg]);
                total += legs[leg];
            }
            return new Channel(water, grade, reach, alongX, alongZ, legs, starts);
        }

        /**
         * The level this channel stands at over a column, or {@link Integer#MAX_VALUE} off its course.
         * <p>
         * Read from the build's water and the run along the channel rather than from the drawing, which is the whole
         * point of it: the drawing holds the hillside over this channel, and the water in it is a gorge's.
         */
        int water(int blockX, int blockZ) {
            double near = Double.MAX_VALUE;
            double run = 0.0D;
            for (int leg = 0; leg < this.legs.length; leg++) {
                double alongX = this.alongX[leg + 1] - this.alongX[leg];
                double alongZ = this.alongZ[leg + 1] - this.alongZ[leg];
                double at = ((blockX - this.alongX[leg]) * alongX + (blockZ - this.alongZ[leg]) * alongZ)
                        / (alongX * alongX + alongZ * alongZ);
                double into = Mth.clamp(at, 0.0D, 1.0D);
                double footX = this.alongX[leg] + into * alongX;
                double footZ = this.alongZ[leg] + into * alongZ;
                double away = Math.hypot(blockX - footX, blockZ - footZ);
                if (away < near) {
                    near = away;
                    run = this.starts[leg] + into * this.legs[leg];
                }
            }
            if (near > this.reach) {
                return Integer.MAX_VALUE;
            }
            return Math.max(SEA_LEVEL, this.water - (int) Math.round(run / this.grade));
        }
    }

    /**
     * The channels this world carries out of a build: one entry per placed build that has one. The Shire's village
     * was the first - the branch that held its water down and graded the corridor beside it - and it has none now: at
     * the pond the village stands beside, its water (79) is the drawn water's own level (77 to 79 inside the
     * footprint, 78 to 79 just outside), so there is nothing to hold down and nothing to grade.
     * <p>
     * Rivendell is the one entry. Its branch leaves the drawn river east of the city - its head standing in the
     * river's own water, at 150, so the arm comes out of the confluence rather than stopping beside it - and meets
     * the build's mouth 188 blocks later, where the drawn bank has climbed to 176. A level taken from the drawing
     * would therefore run the branch uphill into the city. So the level is the build's - 150 where the arm leaves
     * the river, down one block every thirty-one of run, which is 144 at the mouth, the lake's own surface - and
     * the corridor beside it is graded against that water instead of against the hillside, which is what opens the
     * gorge the river comes in by.
     * It is carried before the planting as well as after it, because the reach is being looked at first.
     */
    private static final Channel[] CHANNELS = {
            Channel.of(150, 31, 32, new int[]{6408, 6586}, new int[]{-3556, -3497}),
    };

    /** The lowest level a placed build's channel stands at over a column, or {@link Integer#MAX_VALUE} off them. */
    private static int carriedWater(int blockX, int blockZ) {
        int water = Integer.MAX_VALUE;
        for (Channel channel : CHANNELS) {
            water = Math.min(water, channel.water(blockX, blockZ));
        }
        return water;
    }

    /** How far off the course's own line its middle stands at a share of the way along it. */
    private static double wander(double share) {
        return BRUINEN_SNAKE * Math.sin(share * BRUINEN_TURNS * Math.PI) * Math.sin(Math.PI * share);
    }

    /** Which leg of the course a share of the way along it falls on. */
    private static int courseLeg(double share) {
        double along = Mth.clamp(share, 0.0D, 1.0D) * COURSE_LENGTH;
        int leg = 0;
        while (leg < COURSE_LEG.length - 1 && along >= COURSE_START[leg] + COURSE_LEG[leg]) {
            leg++;
        }
        return leg;
    }

    /** How far into its own leg a share of the way along the course falls, from 0 to 1. */
    private static double courseInto(int leg, double share) {
        return Mth.clamp((Mth.clamp(share, 0.0D, 1.0D) * COURSE_LENGTH - COURSE_START[leg]) / COURSE_LEG[leg],
                0.0D, 1.0D);
    }

    /** The direction the course runs on a leg: x first. */
    private static double courseDirX(int leg) {
        return (COURSE_X[leg + 1] - COURSE_X[leg]) / COURSE_LEG[leg];
    }

    /** The same direction, z. */
    private static double courseDirZ(int leg) {
        return (COURSE_Z[leg + 1] - COURSE_Z[leg]) / COURSE_LEG[leg];
    }

    /** The course's middle at a share of the way along it: x first. */
    private static double courseX(double share) {
        int leg = courseLeg(share);
        double into = courseInto(leg, share);
        return COURSE_X[leg] + into * (COURSE_X[leg + 1] - COURSE_X[leg])
                - courseDirZ(leg) * wander(share) * Math.sin(Math.PI * into);
    }

    /** The same middle, z. */
    private static double courseZ(double share) {
        int leg = courseLeg(share);
        double into = courseInto(leg, share);
        return COURSE_Z[leg] + into * (COURSE_Z[leg + 1] - COURSE_Z[leg])
                + courseDirX(leg) * wander(share) * Math.sin(Math.PI * into);
    }

    /**
     * Where a column lies of the course: the share of the way along it, how far across at the nearest point,
     * how far off the course that is, the direction the water runs there, and whether the column is behind
     * the mouth or past the join.
     */
    private static double[] project(double blockX, double blockZ) {
        double near = Double.MAX_VALUE;
        double share = 0.0D;
        double side = 0.0D;
        double dirX = 1.0D;
        double dirZ = 0.0D;
        boolean before = false;
        boolean after = false;
        for (int leg = 0; leg < COURSE_LEG.length; leg++) {
            double alongX = COURSE_X[leg + 1] - COURSE_X[leg];
            double alongZ = COURSE_Z[leg + 1] - COURSE_Z[leg];
            double at = ((blockX - COURSE_X[leg]) * alongX + (blockZ - COURSE_Z[leg]) * alongZ)
                    / (alongX * alongX + alongZ * alongZ);
            double into = Mth.clamp(at, 0.0D, 1.0D);
            double footX = COURSE_X[leg] + into * alongX;
            double footZ = COURSE_Z[leg] + into * alongZ;
            double away = Math.hypot(blockX - footX, blockZ - footZ);
            if (away < near) {
                near = away;
                share = (COURSE_START[leg] + into * COURSE_LEG[leg]) / COURSE_LENGTH;
                dirX = courseDirX(leg);
                dirZ = courseDirZ(leg);
                side = (blockX - footX) * -dirZ + (blockZ - footZ) * dirX;
                before = leg == 0 && at < 0.0D;
                after = leg == COURSE_LEG.length - 1 && at > 1.0D;
            }
        }
        return new double[] {share, side, near, dirX, dirZ, before ? 1.0D : 0.0D, after ? 1.0D : 0.0D};
    }

    /** The course's water, read once; and the lock that keeps two chunks from reading it together. */
    private static volatile int[] bruinenProfile;
    private static final Object BRUINEN_LOCK = new Object();

    /** How deep a lake's bed lies under its water. */
    private static final int LAKE_DEPTH = 6;
    /**
     * How far a column drawn as lake may stand above its sheet's level and still be flooded. Ground higher
     * than this is shore: it is left as land rather than cut away, which is what keeps a sea from ending in
     * a cliff. The number is reported at load beside each sheet's spread, so it can be judged against real
     * ground rather than guessed.
     */
    private static final int LAKE_SHORE = 4;
    /**
     * How far a shore may be cut down to meet its sheet. Ground standing higher than this over the water it
     * faces keeps its own face: a lake at the bottom of its basin is meant to end against the hill, and
     * lowering a hill to a ramp is what put a cone round every sheet instead of a shore.
     */
    private static final int SHORE_CUT = 6;

    /** The highest the drawing may raise the ground, leaving the world's ceiling room above it. */
    private static final int MOUNTAIN_CEILING = 420;

    /**
     * How much a drawn sea's bed rolls, in blocks, and the sizes of the two noises that roll it.
     * <p>
     * A sea's floor was one height and its own country's relief - five blocks either way over a hundred - so the
     * water over a whole bay was the same depth from shore to shore: a sheet laid on a plate. Two octaves of the
     * map's own noise, a bay's and a shoal's, give the floor sandbars and hollows, and the water's depth reads them
     * as its own colour. The floor never rises to the waterline: a bed that breaks the surface is an island the
     * drawing did not draw, so the roll is held under it.
     */
    private static final int SEABED_ROLL = 6;
    private static final int SEABED_SCALE = 96;
    private static final int SEABED_FINE = 27;

    /** A drawn sea's floor under its water, in blocks. */
    private static int seabed(int blockX, int blockZ) {
        double roll = (fractal(blockX, blockZ, SEABED_SCALE, 61) - 0.5D) * 2.0D
                + 0.5D * (fractal(blockX, blockZ, SEABED_FINE, 62) - 0.5D) * 2.0D;
        return (int) Math.round(roll * SEABED_ROLL);
    }

    /**
     * The sea's shelf: how deep the water stands at the drawn coast, how much run one more block of depth takes,
     * and how deep the shelf itself is allowed to go.
     * <p>
     * The drawing puts the sea at zero and says nothing about its bed, so the water beside a beach was the same
     * twenty-two to twenty-five blocks deep as the open sea: a coast that steps straight off into the deep, with no
     * shallows to walk into. The bed is raised toward the shoreline instead - two blocks of water at the coast,
     * deepening a block in every {@link #SHELF_RUN} - until the drawing's own bed is the shallower of the two. It is
     * a ceiling on the depth, not a second sea: it never raises the floor over the waterline, so an island the
     * drawing did not draw cannot appear, and past {@link ArdaMasks#COAST_REACH} the drawn bed answers alone.
     */
    private static final int SHELF_AT_COAST = 1;
    private static final int SHELF_RUN = 8;
    private static final int SHELF_DEPTH = 21;

    /**
     * How shallow the water has to be before a sea column reads as the shallow band rather than the deep ocean.
     * <p>
     * Twelve leaves the shelf's own shallows - the first eighty blocks of run - reading shallow, and hands the rest
     * of the shelf to the deep biome somewhere off the beach rather than at it.
     */
    private static final int SHALLOW_SEA = 12;

    /** The bed the shelf stands at over a column of the drawn sea, or the sea's own bed where no coast is in reach. */
    private static int shelf(int blockX, int blockZ) {
        int out = ArdaMasks.coastDistance(blockX, blockZ);
        if (out >= ArdaMasks.COAST_REACH) {
            return Integer.MIN_VALUE;
        }
        int deep = Math.min(SHELF_DEPTH, SHELF_AT_COAST + out / SHELF_RUN);
        return SEA_LEVEL - 1 - deep;
    }

    /**
     * The biome a column of sea reads as: the shallow band beside a coast is not the deep ocean.
     * <p>
     * The seas' countries name the deep biomes, which is right for the open water and wrong for the shelf: two
     * blocks of water beside a beach were coloured, fogged and spawned as `minecraft:deep_ocean`, so the ocean read
     * as deep right up to the sand. A column the shelf has raised stands in the shallow band instead -
     * `minecraft:ocean` for the temperate sea, `minecraft:frozen_ocean` for the northern one - and the deep biome
     * takes the water back where the shelf has run out.
     */
    static ResourceKey<Biome> seaBiome(ResourceKey<Biome> sea, int depth) {
        if (depth > SHALLOW_SEA) {
            return sea;
        }
        if (sea == Biomes.DEEP_OCEAN) {
            return Biomes.OCEAN;
        }
        if (sea == Biomes.DEEP_FROZEN_OCEAN) {
            return Biomes.FROZEN_OCEAN;
        }
        return sea;
    }

    /**
     * How much a drawn lake's bed rolls, in blocks, and the sizes of the two noises that roll it.
     * <p>
     * A sheet's bed is cut to its depth by how much of the column the mask covers, which is a smooth dome - the same
     * dome in every lake, because it is the same coverage. A few blocks of the map's own noise give it shoals and
     * hollows, and the rim is left to that coverage's own ramp so the water still meets the shore as a slope.
     */
    private static final int LAKEBED_ROLL = 4;
    private static final int LAKEBED_SCALE = 48;
    private static final int LAKEBED_FINE = 17;

    private static int lakebed(int blockX, int blockZ) {
        double roll = (fractal(blockX, blockZ, LAKEBED_SCALE, 63) - 0.5D) * 2.0D
                + 0.5D * (fractal(blockX, blockZ, LAKEBED_FINE, 64) - 0.5D) * 2.0D;
        return (int) Math.round(roll * LAKEBED_ROLL);
    }

    /**
     * How far a ridge's crests and gullies stand either side of the mask's own climb, in blocks.
     * <p>
     * The mask's brightness is blurred, and a blurred brightness read linearly is a cone: every drawn
     * range came out a smooth hill with nothing on it but its own gradient. This is the roughness put
     * back - crests, spurs and the gullies between them - scaled by how much rock the mask puts at the
     * column, so a range is ragged where the drawing is dark and a plain beside it is untouched.
     */
    private static final int CRAG = 42;

    /**
     * The Gundabad gate's site, and the notch the pass ends in for it.
     * <p>
     * The gate is the one build in this pack whose shape the world is drawn to know: it is a gatehouse cut out of
     * a mountainside - a hundred and sixty wide, forty-eight deep and eighty-one tall, its facade on the south
     * face and its back in the rock - so the ground it stands on can be measured to it instead of the other way
     * round. The box below is that measurement, taken off the gate laid in the map, and it is the one place the
     * gate can go: the pass is cut to the box, so a gate laid anywhere else has a valley shaped for a different
     * gate. {@link #gateFront()} is the point that names it.
     * <p>
     * The massif's own drawing is a plateau three hundred blocks up with thirty blocks of movement on it and no
     * face anywhere a gate eighty-one blocks tall could be set into, which is what the first trial in the map
     * found. The country is drawn as a pass instead: a floor at a hundred and eighty-seven under the gate,
     * widening south from the gate's own width into a courtyard, and falling to a hundred and seventy-six where
     * it opens into the Hithaeglir's own low ground, so the walk up to the fortress is a climb the drawing
     * already asked for rather than a shelf. The massif stands over it on three sides: the rock behind the gate
     * is the drawn plateau climbing out of the floor, and the walls either side come down to the gate's own edges
     * at the height of its wings, so the mountain the gate carries is the mountain the world grows.
     */
    /** The gate's box, in blocks: west and east across the facade, north at its back, south at its face. */
    public static final int GATE_WEST = 5496;
    public static final int GATE_EAST = 5655;
    public static final int GATE_NORTH = -6877;
    public static final int GATE_SOUTH = -6830;
    /** The gate's floor: the course its own file starts at, and the pass's floor where it stands. */
    public static final int GATE_FLOOR = 187;

    /** The middle of the gate's facade, which is where a caller places it by. */
    /**
     * The point the gate's plan is anchored by: the middle of the row its own plan starts at.
     * <p>
     * {@code GundabadGate.place} takes the point that the middle of the gate's plan lands on after it is turned, and
     * with the gate unturned that point is the middle of the box's north row - so a gate laid here with
     * {@link Rotation#NONE} fills the box at x 5496 to 5655, z -6877 to -6830, facade south. The same box it always
     * fills: what changed is which way round the build sits in it.
     */
    public static BlockPos gatePlan() {
        return new BlockPos(PASS_X, GATE_FLOOR, GATE_NORTH);
    }

    /**
     * The dwarven keep the pass was shaped for: the gundabad template's own north-west bottom corner, laid with no
     * rotation, with its south wall on the plane the owner marked.
     * <p>
     * The keep is underground by design - a hall cut into the mountain with the pass's own crown standing over it at
     * 267 - so it is written down here as a plan rather than surveyed: its corner is inside solid rock and nobody can
     * stand on it to pin it. The floor is the one number the world settled: the template's rooms are lifted thirteen
     * courses over its base, so the base is 176 and the rooms' floor is 189, level with the passage.
     * <p>
     * The x is the entrance's number rather than the box's. The south wall's four five-wide openings stand on a
     * thirty-block beat - local x 13..17, 43..47, 74..78 and 104..108 - so the box centred on the passage's axis
     * (5516) shared only one column with the pass, and the opening the first plan was written around stood twenty-nine
     * blocks east of it: the chamber ended at wall. Twelve east (5528) puts the 43..47 opening at world 5571..5575,
     * well inside the pass's 5563..5591, and that is the door the hold is entered by - see docs/gundabad-keep.md.
     * <p>
     * The box stays under the crown: the crown runs x 5496..5656, so 5528..5649 is still inside it with seven blocks
     * to spare on the east. The south wall's own course, local z 182, is on -6930 - nineteen past the passage's old
     * end, where the ground over the box is 230 and more.
     */
    public static final int KEEP_X = 5528;
    public static final int KEEP_Z = -7112;
    public static final int KEEP_WIDE = 122;
    public static final int KEEP_TALL = 26;
    public static final int KEEP_DEEP = 183;

    /**
     * The x the hold was planned at before 21 November, and the floor the plan used between 15 and 18 November: the
     * corners a keep laid by an older build stands on. Read by {@link #keepOlderPlans()}, never laid from.
     */
    public static final int KEEP_X_BEFORE = 5516;
    public static final int KEEP_FLOOR_BEFORE = 187;

    /**
     * The keep's own bottom course: the template's y 0, thirteen courses under the floor a player walks on.
     * <p>
     * The template's rooms are lifted thirteen courses over its base - the spiral tile's stair is cut under its own
     * hall, so the five surface rooms are laid thirteen up to stand on one level with it - and its doorways are cut from
     * course fourteen. So the corner is 176: the doorway's floor lands on the chamber's own 189 and the rooms are walked
     * on 190, level with the passage out of the gate, to the block.
     * <p>
     * It read 187 from 15 November 2026, having taken the template's bottom courses for the floor the rooms stand on.
     * That stood the rooms' floor on 200, eleven courses over the passage's, so the gate's chamber - carried to the
     * keep's wall and cut through it at its own level - opened into the void under the rooms instead of into them: the
     * world read its floor at 200 with the chamber's at 189, the keep's floor being the chamber's ceiling, and a hold
     * nobody can walk into. 176 was the first plan's number, for this reason.
     */
    public static final int KEEP_FLOOR = 176;

    /**
     * The keep's throne, from the plan's own corner: thirty along, seventeen up, seventy-six back. The owner marked the
     * seat itself - (5501, 192, -7024) is the slab the captain sits over - and this is that mark in the template's own
     * coordinates, so moving the keep moves the seat with it.
     */
    public static BlockPos keepThrone() {
        return keepPlan().offset(30, 17, 76);
    }

    /** Where the wraith stands to keep the captain's company: four paces down the carpet, facing the same way. */
    public static BlockPos keepThroneWatch() {
        return keepPlan().offset(30, 17, 79);
    }

    /** The keep's pin: the template's north-west bottom corner, laid with no rotation. */
    public static BlockPos keepPlan() {
        return new BlockPos(KEEP_X, KEEP_FLOOR, KEEP_Z);
    }

    /**
     * The corners a keep laid before 21 November stands on, newest first: the plan the hold had at the floor it was
     * settled at, and the eleven-course-higher corner worlds were built with between 15 and 18 November.
     * <p>
     * The plan moved twelve east on 21 November so the hold's own doorway would stand in the gate's chamber, and a
     * world laid before that has its keep at the older x. Laying the new box over it would put a second hold in the
     * rock - 110 of its 122 columns are the same ground, so the old south wall would stand through the new rooms and
     * two doorways would face the passage. A hold is not something to migrate: moving one is sweeping 122 by 183 of
     * the mountain and laying it again. So the older plans are recognised, and the world keeps the hold it has.
     */
    public static List<BlockPos> keepOlderPlans() {
        return List.of(new BlockPos(KEEP_X_BEFORE, KEEP_FLOOR, KEEP_Z),
                new BlockPos(KEEP_X_BEFORE, KEEP_FLOOR_BEFORE, KEEP_Z));
    }

    /**
     * The Gundabad travel stone: the ammolite the owner set into the gate's own facade, at (5584, 190, -6830), which is
     * where the hold's stone is asked to stand. It is the gate's rather than the keep's because the facade is what a
     * player walks up to - the hold itself is a doorway in a chamber - and {@code Stones} replaces a marker standing on
     * its spot rather than leaving it beside the stone.
     */
    public static BlockPos gundabadStone() {
        return new BlockPos(5584, 190, -6830);
    }

    /**
     * The cave east of the gate: the second ammolite the owner laid, at (5693, 186, -6676), standing on the shelf where
     * the mountain begins to climb. It is the mouth's own floor course - the ground the marker stands on - and
     * {@link com.greatorator.tolkienmobs.faction.GundabadCave} cuts the way in facing west and the room back east into
     * the rock.
     */
    public static BlockPos gundabadCave() {
        return new BlockPos(5693, 186, -6676);
    }

    /** The south wall's own course, which is the last course of the passage out of the gate. */
    public static int keepWall() {
        return KEEP_Z + KEEP_DEEP - 1;
    }

    public static BlockPos gateFront() {
        return new BlockPos((GATE_WEST + GATE_EAST) / 2, GATE_FLOOR, GATE_SOUTH);
    }

    /** The middle of the pass, a block east of the gate's own middle so the gate's box sits inside it. */
    private static final int PASS_X = 5576;
    /** The back of the gate: the pass ends here, and the plateau stands over it. */
    private static final int PASS_HEAD_Z = GATE_NORTH;
    /** Where the valley's floor meets the ground the drawing already put low. */
    private static final int PASS_MOUTH_Z = -6350;
    /** Half the pass's width at the gate: eighty, which is half the gate, so the walls stand at its edges. */
    private static final int PASS_HEAD_HALF = 80;
    /** The same at the mouth, where it has opened into the courtyard and the low ground beyond it. */
    private static final int PASS_MOUTH_HALF = 380;
    /** The floor at the gate, and at the mouth, so the way up is walked rather than climbed. */
    private static final int PASS_HEAD_FLOOR = GATE_FLOOR;
    private static final int PASS_MOUTH_FLOOR = 176;
    /**
     * The height the ground stands at the walls' own foot beside the gate: the top of the gate's wings, eighty
     * above its floor. A wall that starts at the floor and climbs leaves the gate standing in a trench of its own
     * making - the rock the build carries on its back would show as a face. This is the height it continues from.
     */
    private static final int PASS_EDGE_TOP = 267;
    /** How far south of the gate the walls keep that height before they open into the courtyard. */
    private static final int PASS_GATE_KEEP = 80;
    /** ... and how long they take to open from there, so the courtyard is a court and not a funnel. */
    private static final int PASS_GATE_EASE = 420;
    /**
     * How fast the ground climbs away from the build, in blocks of height per block of distance: two and a half.
     * <p>
     * A stair of two or three blocks for each step out, so the gate's ends are into the rock within about thirty
     * blocks of the footprint and the gate reads as nestled into the pass. The climb is capped by the country's own
     * drawn surface - {@code Math.min(drawn, floor + distance * PASS_STEP)} - so past the cap the mountain is the
     * drawing's and slopes away as it always did. Nothing is stood up above the drawn massif, so there is no crest to
     * end in a face.
     */
    private static final double PASS_STEP = 2.5D;
    /**
     * How far the mountain's foot stands above the floor at the build's own ends, in blocks: zero.
     * <p>
     * At zero the ground at the footprint's edge is the floor and the climb runs its full length out of it - floor
     * 187, the roof's 267 by about thirty-two blocks, the drawn massif by about forty-five - which is the slope the
     * owner called right from every side.
     * <p>
     * It was sixty for a while, to bring the foot in twenty-four blocks' worth of climb. That works on paper and is
     * wrong in the world: the lift is a step at the footprint's edge, so the sides began with a sixty-block face and
     * only twenty blocks of slope were left before the drawn plateau's three hundred, and the side mountains read as
     * flat from the ground while the back - where the lift is zero because it is shared by distance - kept its slope.
     * If the foot is to come in again, it has to come in as length of climb, not as height: shortening this slope is
     * what makes a wall of it.
     */
    private static final int PASS_SINK = 0;
    /**
     * How far inboard of the footprint the mountain's foot starts on each side, in blocks: thirty-nine on the west and
     * twenty-four on the east.
     * <p>
     * The foot is still the floor - 187 - but it begins that many blocks <em>inside</em> the box, so the ground comes
     * down into the footprint and the build is laid into the mountain rather than stood against it. The two sides are
     * different because the drawn massif does not reach the gate equally on both: bringing the west in thirteen blocks
     * further than the east puts the same flank of rock against both ends.
     */
    private static final int PASS_FOOT_WEST = 39;
    private static final int PASS_FOOT_EAST = 24;
    /**
     * How far the mountain's own surface is broken up, in blocks, and at what scales: the crag a range is broken
     * by, and the crests that wander along the pass.
     * <p>
     * Held off the build's own edge, so the gate still meets the ground exactly where its ends sink in.
     */
    private static final int PASS_CRAG = 14;
    private static final int PASS_CRAG_SCALE = 28;
    private static final int PASS_SPUR = 18;
    private static final int PASS_SPUR_SCALE = 96;
    /** The same once the pass has opened into the courtyard, where a hillside is a hillside. */
    private static final int PASS_SIDE_RUN = 150;
    /**
     * The plaza behind the gate, and how far past it the mountain climbs.
     * <p>
     * The gate stands in a pass and is the only way into the keep behind it, so what is behind it is not rock against
     * its back: it is a floor an army can stand on - level to the block for thirty-two blocks north of the box's back
     * - and then the mountain, which climbs to the same peak the sides do and falls away into the country beyond that
     * crest. The plaza is the pass's own width, so the mountain closes round it on three sides and the gate is the
     * one way in.
     */
    private static final int PASS_PLAZA = 32;
    private static final int PASS_BACK_RISE = 96;
    /** How far north of the back the shaping reaches: the plaza, and the climb out of it to the drawn ground. */
    private static final int PASS_BACK_REACH = PASS_PLAZA + 200;
    /** How far the mouth blends back into the open ground it opens onto. */
    private static final int PASS_MOUTH_RUN = 250;
    /** How much the floor rolls either way, in blocks, so a valley is ground rather than a table. */
    private static final int PASS_ROLL = 2;
    /** The scale of the floor's own roll, in blocks. */
    private static final int PASS_ROLL_SCALE = 128;

    private static final Country[][] GRID = draw();

    /**
     * A country smaller than a cell, painted on the quarter-cell grid.
     * <p>
     * A cell is 512 blocks, and some countries on the poster are smaller than that: painted as whole cells
     * a haven becomes a county, and painted not at all it stays its neighbour. A patch answers for the
     * country of the column it covers at 128 blocks, and every column between the patches still reads off
     * the 48 by 36 grid, so the valley, the places and the canon cells keep their coordinates.
     */
    private record Patch(Country country, int fromColumn, int fromRow, int toColumn, int toRow) {
    }

    private static final Patch[] PATCHES = {
            // The corsairs' haven and its dry hills, on the warm coast below Belfalas.
            new Patch(Country.UMBAR, 100, 136, 119, 143),
            // Dorwinion is not here. Its quarter-cells at 150, 34 are cells 37 to 39 on rows 8 to 10, which is the
            // middle of Rhun's northern plain - some four thousand blocks north of the sea the vineyards belong on -
            // and the drawing paints the country at cells 38 to 40 on rows 16 and 17, on the sea's own north-west
            // corner. A patch there was a second Dorwinion, in the wrong place; the cells are all it needs.
            // The three countries south of the Shire, on the land the masks keep above water there: rows 22
            // and 23 are ground and the row below them is the sea.
            new Patch(Country.MINHIRIATH, 20, 88, 31, 95),
            new Patch(Country.CARDOLAN, 32, 88, 47, 95),
            new Patch(Country.ENEDWAITH, 52, 88, 67, 95)
    };

    /** The patch country at a column of the drawing, or null where the cells answer. */
    private static Country patchAt(double mapX, double mapZ) {
        int column = (int) Math.floor(mapX * PATCHES_PER_CELL);
        int row = (int) Math.floor(mapZ * PATCHES_PER_CELL);
        for (Patch patch : PATCHES) {
            if (column >= patch.fromColumn() && column <= patch.toColumn()
                    && row >= patch.fromRow() && row <= patch.toRow()) {
                return patch.country();
            }
        }
        return null;
    }

    private ArdaMap() {
    }

    /**
     * The named lakes, by the span the lake mask draws each of them in. The drawing is the authority: a
     * column of water inside one of these spans is that lake, and every other sheet the mask draws is a
     * lake without a name of its own.
     */
    private static final int[] EVENDIM_SPAN = {248, 768, -5176, -4600};
    private static final int[] RHUN_SPAN = {16336, 18808, -1400, 1168};
    private static final int[] NURNEN_SPAN = {14304, 16608, 6488, 7648};
    private static final int[] LONG_LAKE_SPAN = {11424, 11560, -5120, -4696};

    // ---------------------------------------------------------------------------------------------
    // The Moria west-gate pool.
    // ---------------------------------------------------------------------------------------------

    /**
     * The pool's box in blocks: old rows 75 become x 5,838 to 5,916 (79 columns), old columns 123 become
     * z -516 to -388 (129 rows).
     */
    private static final int POOL_X0 = 5838;
    private static final int POOL_X1 = 5916;
    private static final int POOL_Z0 = -516;
    private static final int POOL_Z1 = -388;
    /**
     * The pool's surface: the river's own surface where the pool lets it go (x 5,838 to 5,849, y 179), so
     * the pool has no drop. The river then runs downhill west (175 at x 5,805, 171 at x 5,760).
     */
    private static final int POOL_TOP = 179;
    /** How deep the bed stands under the surface: four blocks at the rim, eight from ten blocks in. */
    private static final int POOL_EDGE_DEEP = 4;
    private static final int POOL_DEEP = 8;
    /** How far out from the pool its bank blends back into the country's own graded ground, in blocks. */
    private static final int POOL_BANK = 44;
    /** How far the bank's contours wander either way, in blocks. */
    private static final double POOL_ROLL = 3.0D;
    /** The sixteen directions a bed depth is read along, at each reach of the bed's edge: dx, dz in turn. */
    private static final int[][] POOL_RAYS = poolRays();
    /**
     * The pool's outline: one entry per z row from {@link #POOL_Z0} to {@link #POOL_Z1}, each a list of x runs
     * (first, last, first, last...).
     * <p>
     * It is the old-world pond's own shoreline, read from the old save's overworld: the water at y 33 to 50
     * about the old west gate (x 13,151 to 13,273, z 9,337 to 9,411), with the Watcher's ribs and the rim
     * gaps closed over and filled so that the outline is the natural pond the ribs stood in; 5,556 columns
     * in a box 123 wide by 75 long. It is turned a quarter so its old gate shore faces east and stretched to
     * 129 rows by 79 columns. The river head's own columns that stand above the pool join it where they
     * touch it.
     */
    private static final int[][] POOL_ROWS = {
            {5879, 5882}, // z -516
            {5878, 5884}, // z -515
            {5868, 5889}, // z -514
            {5868, 5889}, // z -513
            {5868, 5889}, // z -512
            {5868, 5889}, // z -511
            {5868, 5889}, // z -510
            {5867, 5889}, // z -509
            {5859, 5889}, // z -508
            {5856, 5890}, // z -507
            {5854, 5890}, // z -506
            {5853, 5891}, // z -505
            {5852, 5891}, // z -504
            {5846, 5891}, // z -503
            {5845, 5898}, // z -502
            {5844, 5899}, // z -501
            {5843, 5899}, // z -500
            {5843, 5903}, // z -499
            {5843, 5904}, // z -498
            {5843, 5904}, // z -497
            {5842, 5904}, // z -496
            {5842, 5904}, // z -495
            {5840, 5904}, // z -494
            {5839, 5904}, // z -493
            {5839, 5904}, // z -492
            {5839, 5901}, // z -491
            {5839, 5899}, // z -490
            {5839, 5899}, // z -489
            {5839, 5899}, // z -488
            {5839, 5899}, // z -487
            {5839, 5899}, // z -486
            {5839, 5899}, // z -485
            {5839, 5899}, // z -484
            {5839, 5899}, // z -483
            {5839, 5899}, // z -482
            {5839, 5899}, // z -481
            {5839, 5899}, // z -480
            {5839, 5899}, // z -479
            {5839, 5899}, // z -478
            {5839, 5899}, // z -477
            {5839, 5898}, // z -476
            {5838, 5898}, // z -475
            {5838, 5898}, // z -474
            {5838, 5898}, // z -473
            {5838, 5898}, // z -472
            {5838, 5898}, // z -471
            {5838, 5898}, // z -470
            {5838, 5898}, // z -469
            {5838, 5898}, // z -468
            {5838, 5898}, // z -467
            {5839, 5898}, // z -466
            {5840, 5898}, // z -465
            {5841, 5898}, // z -464
            {5842, 5898}, // z -463
            {5842, 5899}, // z -462
            {5843, 5900}, // z -461
            {5844, 5901}, // z -460
            {5845, 5902}, // z -459
            {5846, 5904}, // z -458
            {5847, 5905}, // z -457
            {5848, 5907}, // z -456
            {5848, 5908}, // z -455
            {5847, 5911}, // z -454
            {5845, 5911}, // z -453
            {5844, 5911}, // z -452
            {5843, 5911}, // z -451
            {5841, 5912}, // z -450
            {5841, 5912}, // z -449
            {5842, 5912}, // z -448
            {5842, 5913}, // z -447
            {5841, 5842, 5845, 5914}, // z -446
            {5845, 5845, 5850, 5914}, // z -445
            {5853, 5916}, // z -444
            {5855, 5916}, // z -443
            {5856, 5916}, // z -442
            {5859, 5911}, // z -441
            {5859, 5911}, // z -440
            {5859, 5911}, // z -439
            {5859, 5911}, // z -438
            {5859, 5911}, // z -437
            {5859, 5911}, // z -436
            {5859, 5911}, // z -435
            {5859, 5911}, // z -434
            {5859, 5911}, // z -433
            {5859, 5911}, // z -432
            {5859, 5911}, // z -431
            {5859, 5911}, // z -430
            {5859, 5911}, // z -429
            {5860, 5911}, // z -428
            {5860, 5912}, // z -427
            {5861, 5912}, // z -426
            {5861, 5913}, // z -425
            {5861, 5914}, // z -424
            {5861, 5916}, // z -423
            {5861, 5916}, // z -422
            {5862, 5916}, // z -421
            {5862, 5916}, // z -420
            {5863, 5916}, // z -419
            {5863, 5914}, // z -418
            {5863, 5912}, // z -417
            {5864, 5911}, // z -416
            {5864, 5910}, // z -415
            {5864, 5910}, // z -414
            {5864, 5909}, // z -413
            {5865, 5908}, // z -412
            {5866, 5907}, // z -411
            {5866, 5906}, // z -410
            {5866, 5906}, // z -409
            {5866, 5906}, // z -408
            {5869, 5906}, // z -407
            {5870, 5904}, // z -406
            {5871, 5902}, // z -405
            {5871, 5901}, // z -404
            {5872, 5898}, // z -403
            {5873, 5897}, // z -402
            {5874, 5895}, // z -401
            {5874, 5895}, // z -400
            {5876, 5895}, // z -399
            {5878, 5895}, // z -398
            {5878, 5882}, // z -397
            {5878, 5882}, // z -396
            {5878, 5882}, // z -395
            {5878, 5881}, // z -394
            {5878, 5881}, // z -393
            {5878, 5881}, // z -392
            {5878, 5880}, // z -391
            {5878, 5879}, // z -390
            {5878, 5878}, // z -389
            {5878, 5878}, // z -388
    };

    /** Whether a column lies inside the pool's outline. */
    private static boolean inPool(int blockX, int blockZ) {
        if (blockZ < POOL_Z0 || blockZ > POOL_Z1) {
            return false;
        }
        int[] row = POOL_ROWS[blockZ - POOL_Z0];
        for (int index = 0; index < row.length; index += 2) {
            if (blockX >= row[index] && blockX <= row[index + 1]) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether any column of a four-by-four quart cell lies in the pool. The biome source reads biomes by the
     * quart, and a quart whose corner stands dry on the pool's shore still holds water of the pool: left to
     * the country there, the Mountain's cold would freeze the pool's rim.
     */
    public static boolean inPoolQuart(int blockX, int blockZ) {
        for (int dx = 0; dx < 4; dx++) {
            for (int dz = 0; dz < 4; dz++) {
                if (inPool(blockX + dx, blockZ + dz)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The ray offsets for {@link #poolEdge}: sixteen directions at each reach of the bed's edge. */
    private static int[][] poolRays() {
        int[][] rays = new int[11][32];
        for (int reach = 1; reach <= 10; reach++) {
            for (int step = 0; step < 16; step++) {
                double angle = step * Math.PI / 8.0D;
                rays[reach][step * 2] = (int) Math.round(Math.cos(angle) * reach);
                rays[reach][step * 2 + 1] = (int) Math.round(Math.sin(angle) * reach);
            }
        }
        return rays;
    }

    /**
     * How many blocks a column of the pool stands from its shore, read the same sixteen ways, or the limit
     * where the shore is further than that.
     */
    private static int poolEdge(int blockX, int blockZ, int limit) {
        for (int reach = 1; reach <= limit; reach++) {
            int[] rays = POOL_RAYS[reach];
            for (int step = 0; step < 32; step += 2) {
                if (!inPool(blockX + rays[step], blockZ + rays[step + 1])) {
                    return reach;
                }
            }
        }
        return limit;
    }

    /**
     * How far a column stands from the pool's outline, in blocks: the square root of the least squared gap
     * to any pool column, taken row by row across the pool's runs. Nothing is rounded off on the way, so a
     * bank read off this distance has no steps in it: sixteen rays for the same job jumped ten blocks at
     * the pool's narrow tips.
     */
    private static double poolDistance(int blockX, int blockZ) {
        int best = Integer.MAX_VALUE;
        for (int index = 0; index < POOL_ROWS.length; index++) {
            int dz = blockZ - (POOL_Z0 + index);
            int dz2 = dz * dz;
            if (dz2 >= best) {
                continue;
            }
            int[] row = POOL_ROWS[index];
            for (int run = 0; run < row.length; run += 2) {
                int dx = blockX < row[run] ? row[run] - blockX
                        : blockX > row[run + 1] ? blockX - row[run + 1] : 0;
                best = Math.min(best, dz2 + dx * dx);
            }
        }
        return Math.sqrt(best);
    }

    /**
     * The pool's bank: the ground beside the water comes down to one block over it at the rim and blends
     * back into the country's own graded ground over {@link #POOL_BANK} blocks along a smooth S-curve,
     * with a little roll in its contours. It only cuts, and it reads the country after the river and lake
     * grading, so the valley the pool stands in keeps its shape.
     * <p>
     * The drawn ground stands fourteen to thirty blocks over the water round the rim. Read before the
     * grading, the bank raised the river's own bank and skipped its valley; at one block per block out it
     * was a cone of terraces whose steps showed the mountain's rock. Cut last and blended, it climbs about
     * one block in a block at its steepest, and the river's shelf under the west rim (y 176 to 180, five to
     * ten blocks wide) stays as the river left it.
     */
    private static int poolShore(int blockX, int blockZ, int height) {
        int floor = POOL_TOP + 1;
        if (height <= floor
                || blockX < POOL_X0 - POOL_BANK - 4 || blockX > POOL_X1 + POOL_BANK + 4
                || blockZ < POOL_Z0 - POOL_BANK - 4 || blockZ > POOL_Z1 + POOL_BANK + 4) {
            return height;
        }
        double distance = poolDistance(blockX, blockZ);
        double roll = (fractal(blockX, blockZ, 48, 59) - 0.5D) * 2.0D * POOL_ROLL;
        double t = (distance - 1.0D + roll) / POOL_BANK;
        if (t <= 0.0D) {
            return floor;
        }
        if (t >= 1.0D) {
            return height;
        }
        double keep = t * t * (3.0D - 2.0D * t);
        return (int) Math.round(floor + (height - floor) * keep);
    }

    // ---------------------------------------------------------------------------------------------
    // The Moria west gate: the apron shelf at the foot of the cliff and the cliff spur above it.
    // ---------------------------------------------------------------------------------------------

    /** The apron shelf between the pool shore and the cliff face: x 5,917 to 5,929, z -451 to -435. */
    private static final int GATE_APRON_X0 = 5917;
    private static final int GATE_APRON_X1 = 5929;
    private static final int GATE_APRON_Z0 = -451;
    private static final int GATE_APRON_Z1 = -435;
    /** The shelf stands one block over the pool (y 179), so the gate threshold is y 181, two over the pool. */
    private static final int GATE_APRON_Y = 180;
    /** The cliff spur raised behind the gate: face x 5,930, back x 5,988, along z -492 to -394. */
    private static final int GATE_CLIFF_X0 = 5930;
    private static final int GATE_CLIFF_X1 = 5988;
    private static final int GATE_CLIFF_Z0 = -492;
    private static final int GATE_CLIFF_Z1 = -394;
    /** The crest's own stretch, z -468 to -418; the shoulders fall to the snow slope over 24 blocks each side. */
    private static final int GATE_CREST_Z0 = -468;
    private static final int GATE_CREST_Z1 = -418;
    private static final int GATE_SHOULDER = 24;
    /** The crest's height: the natural snow slope stands about y 232 at x 5,985. */
    private static final int GATE_CREST = 231;
    /** The crest holds flat to x 5,970, then falls back into the natural slope by x 5,988. */
    private static final int GATE_FLAT_X1 = 5970;
    /** How far the crest wanders above and below y 231 along the spur, in blocks. */
    private static final int GATE_ROLL = 3;
    /** How far the cliff face steps back from x 5,930 outside the gate front, in blocks. */
    private static final int GATE_FACE_STEP = 5;
    /** Half the stretch of cliff that stays a flat cut either side of the gate line z -443, in blocks. */
    private static final int GATE_FACE_FLAT = 9;
    /** How far the face eases from the flat cut at the gate to its full stepped relief, in blocks. */
    private static final int GATE_FACE_EASE = 9;

    /**
     * The west gate's ground: the apron shelf cut to y 180 at the cliff foot and the cliff spur raised above it.
     * <p>
     * The shelf is cut one block over the pool, the level of the old-world shore the gate stood on, so the arch
     * stands on flat ground at the foot of a sheer face. The spur raises the face at x 5,930 to a crest that
     * rolls up to three blocks either side of y 231 (fifty-two blocks over the pool at the gate) along the spur,
     * across z -468 to -418, falls along its shoulders over 24 blocks each side into the natural snow slope, and
     * holds flat to x 5,970 before it falls back into the slope by x 5,988. The face is a flat cut across the
     * gate front (z -452..-434) and steps back up to five blocks in ribbed lobes and notches along the rest of
     * the spur, so the wall is broken into buttresses rather than left a single slab. It only raises. The gate
     * front itself is a placed template with its face at x 5,930, centred z -443, base y 181. The pool's bank is
     * cut before this, so the shelf reads the ground the pool left.
     */
    private static int westGate(int blockX, int blockZ, int height) {
        if (blockX >= GATE_APRON_X0 && blockX <= GATE_APRON_X1
                && blockZ >= GATE_APRON_Z0 && blockZ <= GATE_APRON_Z1 && height > GATE_APRON_Y) {
            height = GATE_APRON_Y;
        }
        if (blockX < GATE_CLIFF_X0 || blockX > GATE_CLIFF_X1
                || blockZ < GATE_CLIFF_Z0 || blockZ > GATE_CLIFF_Z1) {
            return height;
        }
        int top = gateCrest(blockZ);
        int raised;
        if (blockX <= GATE_FLAT_X1) {
            raised = blockX < GATE_CLIFF_X0 + gateFace(blockZ) ? height : top;
        } else {
            double t = (blockX - GATE_FLAT_X1) / (double) (GATE_CLIFF_X1 - GATE_FLAT_X1);
            raised = (int) Math.round(height + (top - height) * (1.0D - gateSmooth(t)));
        }
        return Math.max(height, raised);
    }

    /** The spur's top at the face for one z: the crest over its stretch, easing to the snow slope in the shoulders. */
    private static int gateCrest(int blockZ) {
        int base = readDrawn(GATE_APRON_X1, blockZ, 0.0D, 0.0D).height();
        int crest = GATE_CREST + gateRoll(blockZ);
        double rise;
        if (blockZ < GATE_CREST_Z0) {
            rise = gateSmooth((blockZ - GATE_CLIFF_Z0) / (double) GATE_SHOULDER);
        } else if (blockZ > GATE_CREST_Z1) {
            rise = gateSmooth((GATE_CLIFF_Z1 - blockZ) / (double) GATE_SHOULDER);
        } else {
            rise = 1.0D;
        }
        return (int) Math.round(base + (crest - base) * rise);
    }

    /** A smooth step from 0 to 1 on 0 to 1 (3t^2 - 2t^3), held to its ends. */
    private static double gateSmooth(double t) {
        double u = Math.max(0.0D, Math.min(1.0D, t));
        return u * u * (3.0D - 2.0D * u);
    }

    /**
     * How far the cliff face stands back from x 5,930 at one z: nothing across the flat cut of the gate front
     * (z -452..-434), then easing over nine blocks into ribbed lobes and notches of up to five blocks along the
     * rest of the spur. The lobes come from a slow and a fine noise along z, so the buttresses read as rock and
     * not as a regular fluting; the gate front itself keeps its clean cut for the arch.
     */
    private static int gateFace(int blockZ) {
        int fromGate = Math.abs(blockZ + 443) - GATE_FACE_FLAT;
        if (fromGate <= 0) {
            return 0;
        }
        double ease = gateSmooth(fromGate / (double) GATE_FACE_EASE);
        double lobe = fractal(0, blockZ, 24, 43) - 0.5D;
        double grain = fractal(0, blockZ, 9, 47) - 0.5D;
        double relief = Math.max(0.0D, Math.min(1.0D, 0.5D + 1.25D * lobe + 0.6D * grain));
        return (int) Math.round(GATE_FACE_STEP * ease * relief);
    }

    /** How far the crest rises or falls at one z: a slow roll of up to three blocks either side of y 231. */
    private static int gateRoll(int blockZ) {
        return (int) Math.round((fractal(0, blockZ, 30, 49) - 0.5D) * 2.0D * GATE_ROLL);
    }

    /**
     * Whether the column lies in the strip the generator breaks up as the gate cliff face: x 5,930 to 5,935
     * (the face and the five blocks it can step back) along z -492 to -394.
     */
    public static boolean gateCliff(int blockX, int blockZ) {
        return blockX >= GATE_CLIFF_X0 && blockX <= GATE_CLIFF_X0 + GATE_FACE_STEP
                && blockZ >= GATE_CLIFF_Z0 && blockZ <= GATE_CLIFF_Z1;
    }


    // ---------------------------------------------------------------------------------------------
    // The Moria east gate: the old-world East Gate front, gatehouse and ramp, let into the east foot
    // of the Misty Mountains on the lake branch the owner chose, on the gate line z -814.
    // ---------------------------------------------------------------------------------------------

    /** The east gate template's pin: its north-west bottom corner, old x 13,808, z 9,328, at world y 172. */
    private static final int EAST_X0 = 6639;
    private static final int EAST_Z0 = -872;
    /** Old y plus this lift is world y: the terrace at old y 80 stands at 218, the crest at old y 160 at 298. */
    private static final int EAST_LIFT = 138;
    /** The terrace floor in front of the tower wall (old y 80). */
    private static final int EAST_FLOOR = 218;
    /** The crest over the tower wall (old y 160): the old mountain rim the wall stood under. */
    private static final int EAST_CREST = 298;
    /** How far the crest rolls above and below 298 along the spur, in blocks. */
    private static final int EAST_ROLL = 3;
    /** The crest's own stretch across the gatehouse, z -872 to -755; its shoulders ease to the floor over 24 blocks. */
    private static final int EAST_CREST_Z0 = -872;
    private static final int EAST_CREST_Z1 = -755;
    private static final int EAST_SHOULDER = 24;
    /** The cliff face at local x 11 (world x 6,650); the template's tower screen at local x 10..13 stands on it. */
    private static final int EAST_FACE = 11;
    /** The crest holds flat back to local x -20 (world 6,619), then eases into the natural ridge by local x -75 (6,564). */
    private static final int EAST_FLAT = -20;
    private static final int EAST_BACK = -75;
    /** The template's last local x (old x 13,955), the ramp foot; the bed reaches eighteen blocks beyond it. */
    private static final int EAST_FOOT = 147;
    /** How far outside the paving the bed eases back into the natural slope, in blocks. */
    private static final int EAST_FEATHER = 18;

    /**
     * The east gate's ground: the old East Gate's terrace and ramp bed cut into the east foot of the Misty Mountains
     * and the rock spur raised behind the gatehouse tower.
     * <p>
     * The old-world East Gate stood on a terrace cut into the snow mountain at old y 80 (world 218 here), with a
     * grand stone ramp descending east one block in two to the plain at old y 40 (world 178): an upper ramp to a
     * flat shelf at old y 60, a lower ramp, and a foot apron on the river bank. This lays that same surface, using
     * the paving's own z bounds at each x so the bed follows the ramp's hourglass outline, and eases the cut back
     * into the natural slope over eighteen blocks outside it. Behind it the spur rises at local x 11 from the terrace
     * to a crest that rolls up to three blocks either side of 298 across the gatehouse width (z -872..-755), falls
     * over 24 blocks of shoulder each side to the floor, holds flat back to local x -20 and eases into the natural
     * ridge by local x -75. The template is not turned: it already faces east, and its pin is its north-west bottom
     * corner at 6,639, 172, -872. The ramp descends to the west bank of the lake the owner chose on the river
     * branch; the apron ends on dry bank a short way west of the lake's west bay, and drawn water is never touched
     * (readDrawn returns a drawn water column before this runs). It runs after the pool's bank and the west gate,
     * neither of which reaches here.
     */
    private static int eastGate(int blockX, int blockZ, int height) {
        int lx = blockX - EAST_X0;
        int lz = blockZ - EAST_Z0;
        if (lx <= EAST_FACE && lx >= EAST_BACK
                && blockZ >= EAST_CREST_Z0 - EAST_SHOULDER && blockZ <= EAST_CREST_Z1 + EAST_SHOULDER) {
            int top = eastCrest(blockZ);
            int raised;
            if (lx >= EAST_FLAT) {
                raised = top;
            } else {
                double t = (lx - EAST_BACK) / (double) (EAST_FLAT - EAST_BACK);
                raised = (int) Math.round(height + (top - height) * gateSmooth(t));
            }
            height = Math.max(height, raised);
        }
        if (lx < 12 || lx > EAST_FOOT + EAST_FEATHER) {
            return height;
        }
        int at = Math.min(lx, EAST_FOOT);
        int z0 = eastBedZ0(at);
        int z1 = eastBedZ1(at);
        int dz = lz < z0 ? z0 - lz : (lz > z1 ? lz - z1 : 0);
        int dx = lx > EAST_FOOT ? lx - EAST_FOOT : 0;
        int out = Math.max(dx, dz);
        if (out >= EAST_FEATHER) {
            return height;
        }
        int bed = eastBed(at) + EAST_LIFT;
        double t = gateSmooth(out / (double) EAST_FEATHER);
        return (int) Math.round(bed + (height - bed) * t);
    }

    /** The old ground surface under the ramp in old y, by local x (old x minus 13,808). */
    private static int eastBed(int lx) {
        if (lx < 48) {
            return 80;                                  // terrace in front of the tower wall
        }
        if (lx < 84) {
            return 78 - (lx - 48) / 2;                  // upper ramp, one block down per two east
        }
        if (lx <= 100) {
            return 60;                                  // the flat shelf at the middle of the stair
        }
        if (lx < 140) {
            return 59 - (lx - 101) / 2;                 // lower ramp
        }
        return 40;                                      // foot apron on the river bank
    }

    /** The north edge of the ramp's paving, in local z (world z minus -872), by local x. */
    private static int eastBedZ0(int lx) {
        if (lx < 116) return 1;
        if (lx < 120) return 11;
        if (lx < 132) return 17;
        if (lx < 136) return 13;
        return 10;
    }

    /** The south edge of the ramp's paving, in local z, by local x. */
    private static int eastBedZ1(int lx) {
        if (lx < 52) return 112;
        if (lx < 56) return 110;
        if (lx < 60) return 108;
        if (lx < 72) return 106;
        if (lx < 88) return 105;
        if (lx < 108) return 106;
        if (lx < 116) return 102;
        if (lx < 120) return 100;
        if (lx < 132) return 99;
        if (lx < 136) return 98;
        if (lx < 140) return 99;
        return 102;
    }

    /** The spur's top at one z: the crest over the gatehouse width, easing to the terrace floor over its shoulders. */
    private static int eastCrest(int blockZ) {
        int crest = EAST_CREST + eastRoll(blockZ);
        double rise;
        if (blockZ < EAST_CREST_Z0) {
            rise = gateSmooth((blockZ - (EAST_CREST_Z0 - EAST_SHOULDER)) / (double) EAST_SHOULDER);
        } else if (blockZ > EAST_CREST_Z1) {
            rise = gateSmooth(((EAST_CREST_Z1 + EAST_SHOULDER) - blockZ) / (double) EAST_SHOULDER);
        } else {
            rise = 1.0D;
        }
        return (int) Math.round(EAST_FLOOR + (crest - EAST_FLOOR) * rise);
    }

    /** How far the crest rolls above or below 298 at one z: a slow roll of up to three blocks. */
    private static int eastRoll(int blockZ) {
        return (int) Math.round((fractal(0, blockZ, 30, 53) - 0.5D) * 2.0D * EAST_ROLL);
    }

    /**
     * Whether the column lies in the strip the generator breaks up as the east-gate cliff face: local x 5 to 12
     * (world x 6,644 to 6,651) along the spur's z stretch -896 to -731. The strip takes in the face at local x 11
     * and the columns behind it whose shoulder steps show rock.
     */
    public static boolean eastCliff(int blockX, int blockZ) {
        return blockX >= EAST_X0 + EAST_FACE - 6 && blockX <= EAST_X0 + EAST_FACE + 1
                && blockZ >= EAST_CREST_Z0 - EAST_SHOULDER && blockZ <= EAST_CREST_Z1 + EAST_SHOULDER;
    }

    /**
     * The biome a column of open water reads as.
     * <p>
     * The sample only says that a column is water, because rivers and lakes are laid the same way; which
     * water it is has to be asked of the mask. A lake column is the lake whose drawn span holds it, and a
     * lake the drawing does not name stays the generic one; everything else is the generic river.
     */
    public static ResourceKey<Biome> waterBiome(int blockX, int blockZ) {
        if (inPool(blockX, blockZ)) {
            return TolkienBiomes.LAKE;
        }
        if (!ArdaMasks.lake(blockX, blockZ)) {
            return switch (ArdaMasks.riverName(blockX, blockZ)) {
                case 1 -> TolkienBiomes.RIVER_ANDUIN;
                case 2 -> TolkienBiomes.RIVER_CELDUIN;
                case 3 -> TolkienBiomes.RIVER_GWATHLO;
                case 4 -> TolkienBiomes.RIVER_LUNE;
                case 5 -> TolkienBiomes.RIVER_BRANDYWINE;
                default -> TolkienBiomes.RIVER;
            };
        }
        if (within(blockX, blockZ, EVENDIM_SPAN)) {
            return TolkienBiomes.LAKE_EVENDIM;
        }
        if (within(blockX, blockZ, RHUN_SPAN)) {
            return TolkienBiomes.SEA_OF_RHUN;
        }
        if (within(blockX, blockZ, NURNEN_SPAN)) {
            return TolkienBiomes.SEA_OF_NURNEN;
        }
        if (within(blockX, blockZ, LONG_LAKE_SPAN)) {
            return TolkienBiomes.LONG_LAKE;
        }
        return TolkienBiomes.LAKE;
    }

    private static boolean within(int blockX, int blockZ, int[] span) {
        return blockX >= span[0] && blockX <= span[1] && blockZ >= span[2] && blockZ <= span[3];
    }

    /**
     * What is at a column: the country whose cell it falls in, the height its rock stands at,
     * whether a river runs there, whether its ground is the water's edge, and - for ground standing
     * dry in a cell the map drew as sea - the land country that ground belongs to.
     */
    public record Sample(Country country, int height, boolean river, boolean shore, Country upland,
            int water) {
        /** The same column with water standing at the world's own level, which is almost every column. */
        public Sample(Country country, int height, boolean river, boolean shore, Country upland) {
            this(country, height, river, shore, upland, SEA_LEVEL);
        }

        /** The biome this column reads as, which is the river's or the shore's where those apply. */
        public ResourceKey<Biome> biome() {
            if (this.river) {
                return Biomes.RIVER;
            }
            if (this.shore) {
                return Biomes.BEACH;
            }
            // A sea cell is a sea wherever its water reaches; only ground the blend has lifted clear
            // of the waterline is land, and it belongs to the country it is nearest.
            if (!this.country.land() && this.height > SEA_LEVEL + BEACH_HEIGHT) {
                return this.upland.biome();
            }
            return this.country.biome();
        }
    }

    /**
     * One country of the map. {@code height} is the top of its rock before the surface rules dress
     * it and before any water is laid on top, and {@code relief} is how far the ground is allowed to
     * wander about that height - a field is nearly flat, a range is not.
     */
    public enum Country {
        // The seas. Which of the three a column is depends on its latitude, not on the drawing.
        FROZEN_SEA(Biomes.DEEP_FROZEN_OCEAN, SEA_LEVEL - 27, 5, false),
        TEMPERATE_SEA(Biomes.DEEP_OCEAN, SEA_LEVEL - 25, 5, false),
        WARM_SEA(Biomes.WARM_OCEAN, SEA_LEVEL - 23, 5, false),

        // The north and the western seaboard.
        FORODWAITH(TolkienBiomes.FORODWAITH, 70, 8, true),
        // The Ice Bay of Forochel and the snowfield round it, with the slopes that climb out of it
        // toward Ered Luin and Angmar. A low frozen coast is what the bay is; the slopes behind it
        // are hills rather than peaks.
        FOROCHEL(TolkienBiomes.FOROCHEL, 68, 5, true),
        FOROCHEL_SLOPES(TolkienBiomes.FOROCHEL_SLOPES, 104, 18, true),
        LINDON(TolkienBiomes.LINDON, 68, 5, true),
        BLUE_MOUNTAINS(TolkienBiomes.BLUE_MOUNTAINS, 150, 30, true),
        ERED_MITHRIN(TolkienBiomes.ERED_MITHRIN, 145, 28, true),
        IRON_HILLS(TolkienBiomes.IRON_HILLS, 145, 28, true),

        // The north-west: Arnor's lost realm and the cold moors beyond it.
        ERIADOR(TolkienBiomes.ERIADOR, 70, 5, true),
        ANGMAR(TolkienBiomes.ANGMAR, 88, 14, true),
        RHUDAUR(TolkienBiomes.RHUDAUR, 86, 13, true),
        SHIRE(TolkienBiomes.SHIRE, 68, 4, true),
        OLD_FOREST(TolkienBiomes.OLD_FOREST, 74, 8, true),
        BARROW_DOWNS(TolkienBiomes.BARROW_DOWNS, 88, 14, true),
        DUNLAND(TolkienBiomes.DUNLAND, 92, 16, true),

        // The Misty Mountains and the countries either side of them.
        HITHAEGLIR(TolkienBiomes.HITHAEGLIR, 175, 34, true),
        /**
         * Mount Gundabad: the massif at the range's northern end, where the Misty Mountains, the Grey
         * Mountains and Angmar's peaks come together. It stands higher than the range it belongs to and
         * broader at the foot, which is what three peaks over one massif are - and it is painted after the
         * mountains' line, so it takes that line's own cells rather than standing beside them.
         */
        GUNDABAD(TolkienBiomes.GUNDABAD, 195, 32, true),
        FIRIEN(TolkienBiomes.FIRIEN, 76, 8, true),
        // The Trollshaws, west of the mountains and south of Rhudaur: higher and rougher than Eregion
        // below them, which is what makes them a hill country rather than more of the same wood.
        TROLLSHAWS(TolkienBiomes.TROLLSHAWS, 84, 16, true),
        /**
         * Imladris, the hidden valley: a floor of its own cut by hand into the Trollshaws' western edge,
         * because the city that stands in it is 554 blocks across and no cell of a 512-block drawing can
         * be its own. Its height is the floor it is drawn at and its relief two blocks, which is what
         * lets a city sit in it instead of on a hillside - see {@link #valley}.
         */
        IMLADRIS(TolkienBiomes.IMLADRIS, 74, 2, true),
        LORINAND(TolkienBiomes.LORINAND, 74, 6, true),
        FANGORN(TolkienBiomes.FANGORN, 78, 10, true),

        // Rhovanion, Mirkwood and the east.
        MIRKWOOD(TolkienBiomes.MIRKWOOD, 76, 8, true),
        MIRKWOOD_SPOOKY(TolkienBiomes.MIRKWOOD_SPOOKY, 74, 8, true),
        WILD_WOOD(TolkienBiomes.WILD_WOOD, 74, 8, true),
        GLADDEN(TolkienBiomes.GLADDEN, 68, 5, true),
        RHUN(TolkienBiomes.RHUN, 70, 7, true),

        // The south: the Mark, the white wall, Gondor and the enemy's country.
        ROHAN(TolkienBiomes.ROHAN, 72, 6, true),
        WHITE_MOUNTAINS(TolkienBiomes.WHITE_MOUNTAINS, 165, 32, true),
        GONDOR(TolkienBiomes.GONDOR, 70, 5, true),
        MARSHES(TolkienBiomes.MARSHES, 64, 3, true),
        DEAD_MARSHES(TolkienBiomes.DEAD_MARSHES, 62, 2, true),
        DAGORLAD(TolkienBiomes.DAGORLAD, 70, 6, true),
        ITHILIEN(TolkienBiomes.ITHILIEN, 74, 8, true),
        MORDOR(TolkienBiomes.MORDOR, 74, 10, true),
        ASH_MOUNTAINS(TolkienBiomes.ASH_MOUNTAINS, 150, 30, true),
        NURN(TolkienBiomes.NURN, 61, 4, true),
        HARAD(TolkienBiomes.HARADWAITH, 72, 8, true),

        // The rest of the poster: the north-east's Dale below Erebor, Eregion west of the mountains, the
        // cold Ettenmoors, the western cape's dark wood, the Brown Lands and the Emyn Muil, the warm coast
        // of Belfalas, Khand beyond Mordor's eastern wall, and the empty east canon leaves unpeopled.
        DALE(TolkienBiomes.DALE, 72, 8, true),
        EREGION(TolkienBiomes.EREGION, 82, 14, true),
        ETTENMOORS(TolkienBiomes.ETTENMOORS, 96, 18, true),
        ERYN_VORN(TolkienBiomes.ERYN_VORN, 72, 10, true),
        BROWN_LANDS(TolkienBiomes.BROWN_LANDS, 72, 6, true),
        EMYN_MUIL(TolkienBiomes.EMYN_MUIL, 96, 22, true),
        BELFALAS(TolkienBiomes.BELFALAS, 68, 5, true),
        KHAND(TolkienBiomes.KHAND, 74, 8, true),
        // The countries smaller than a cell, painted on the quarter-cell grid.
        UMBAR(TolkienBiomes.UMBAR, 70, 8, true),
        DORWINION(TolkienBiomes.DORWINION, 70, 6, true),
        MINHIRIATH(TolkienBiomes.MINHIRIATH, 70, 6, true),
        CARDOLAN(TolkienBiomes.CARDOLAN, 76, 10, true),
        ENEDWAITH(TolkienBiomes.ENEDWAITH, 74, 8, true),
        EASTERN_WASTE(TolkienBiomes.EASTERN_WASTE, 76, 12, true);

        private final ResourceKey<Biome> biome;
        private final int height;
        private final int relief;
        private final boolean land;

        Country(ResourceKey<Biome> biome, int height, int relief, boolean land) {
            this.biome = biome;
            this.height = height;
            this.relief = relief;
            this.land = land;
        }

        public ResourceKey<Biome> biome() {
            return this.biome;
        }

        public int height() {
            return this.height;
        }

        /** How far the ground is allowed to wander about {@link #height()}. */
        public int relief() {
            return this.relief;
        }

        public boolean land() {
            return this.land;
        }
    }

    /**
     * What stands at a column of the world. The warp is the world's own noise, so it is the caller's
     * to hand in: the biome source reads it from the climate sampler it is given and the generator
     * from the same sampler in its random state.
     */
    public static Sample sample(int blockX, int blockZ, DensityFunction warpX, DensityFunction warpZ) {
        return read(blockX, blockZ, warp(warpX, blockX, blockZ, 1.0D), warp(warpZ, blockX, blockZ, 1.0D));
    }

    /**
     * What stands at a column with no warp applied: the drawing as it is drawn.
     *
     * <p>The warp needs the world's own noise, which only a generator has been handed. A survey of
     * ground the world has not generated therefore reads the drawing unwarped, and the build checks
     * the ground it actually has before it lays anything down (see {@link ArdaSurvey}).
     */
    public static Sample sample(int blockX, int blockZ) {
        return read(blockX, blockZ, 0.0D, 0.0D);
    }

    /**
     * What the drawing and the grading make of one column, for a hand that wants the numbers instead of the map.
     * <p>
     * Read straight out of the classes the generator uses rather than re-derived: the height the column stands at,
     * the level its water is laid at, whether it is river at all, and the ceiling the river's valley holds it to. The
     * last is the one worth watching - the valley's rule is a rate, a reach and a depth, and a rate read wrong is a
     * hillside cut wrong over hundreds of blocks, which no screenshot argues about as clearly as four numbers do.
     */
    public record Column(int x, int z, int ground, int water, boolean river, int ceiling) {
        /** How many blocks the valley takes off this column: nothing when it stands under its own ceiling. */
        public int taken() {
            return this.ceiling == Integer.MAX_VALUE ? 0 : Math.max(0, this.ground - this.ceiling);
        }
    }

    /** One column of the drawing and its grading. */
    public static Column column(int blockX, int blockZ) {
        Sample sample = sample(blockX, blockZ);
        return new Column(blockX, blockZ, sample.height(), sample.water(), sample.river(),
                riverCeiling(blockX, blockZ));
    }

    /** The drawing at a column, shifted by whatever warp the caller has already read. */
    private static Sample read(int blockX, int blockZ, double shiftX, double shiftZ) {
        Sample drawn = readDrawn(blockX, blockZ, shiftX, shiftZ);
        // The Bruinen the city carries is cut into whatever the drawing and the valley answer, because it
        // runs through both: out of the valley's own floor, through the massif's flank, and into the country
        // beyond its ridge. With the city's ground not laid there is no branch to cut.
        return PLANTED && BRANCH ? bruinen(blockX, blockZ, drawn) : drawn;
    }

    /** The drawing at a column, before the river the build carries is cut into it. */
    private static Sample readDrawn(int blockX, int blockZ, double shiftX, double shiftZ) {
        double mapX = (blockX + shiftX) / (double) CELL + ORIGIN_COLUMN;
        double mapZ = (blockZ + shiftZ) / (double) CELL + ORIGIN_ROW;

        Ground ground = groundAt(mapX, mapZ, blockX, blockZ);

        // The valley is laid over the drawing rather than read out of it, and before the rivers:
        // nothing the maps draw as a river runs through it. It is measured in unwarped blocks on
        // purpose - the warp is there to make drawn borders organic, and a floor a city is planted on
        // by hand must not wander a hundred blocks off the middle the city was planted around.
        // A drawn river is not buried - not by the massif and not by the floor either. The Bruinen the
        // map draws runs past the valley's east side, inside the floor the city stands on, and the branch
        // out of the city has to meet it in the open: the drawing answers before the rock and before the
        // floor, so the river cuts its own channel through both and the fork is water, not a notch.
        Sample drawn = water(blockX, blockZ, ground);
        if (drawn != null) {
            return drawn;
        }
        if (PLANTED) {
            Sample valley = valley(blockX, blockZ, ground);
            if (valley != null) {
                // The valley answers before the bank does, and the valley's own floor is far under the
                // drawn river that crosses its edge: the water kept its own surface while the ground
                // beside it stayed at the floor, and the vale had a wall of water twenty blocks tall
                // along it. The bank reaches the valley's ground the same way it reaches the country's.
                int need = bank(blockX, blockZ, valley.height());
                if (need > valley.height()) {
                    return new Sample(valley.country(), Math.min(VALLEY_CROWN, need), false,
                            valley.shore(), valley.upland(), valley.water());
                }
                // The massif's outward fall is the dale's ground as much as the drawn country's: the Bruinen
                // crosses that band on its way past the vale, and it was the one stretch the bank never
                // reached - the crown standing at its own height over water a hundred and eighty blocks
                // under it, down the whole western side of the range and its north face, with the drawing's
                // channel cut through the middle of it. The cut is kept off the floor, the shoulder and the
                // crown, past the rim, because that ground is the city's own and the build stands on it.
                if (beyond(blockX, blockZ) > VALLEY_RIM) {
                    int dale = daleBank(blockX, blockZ, valley.height());
                    if (dale != Integer.MIN_VALUE && dale < valley.height()) {
                        return new Sample(valley.country(), dale, false, valley.shore(),
                                valley.upland(), valley.water());
                    }
                }
                return valley;
            }
        }
        // Water the drawing lays stays in the bed the drawing gives it: beside a drawn river or lake the
        // ground is raised to hold it, because a channel whose bank stands under the water it carries is
        // not a channel at all - the water runs out at the first tick and the country is flooded instead.
        int bank = bank(blockX, blockZ, ground.height());
        int height = Math.max(ground.height(), bank);

        // Land beside a drawn lake comes down to it as well: the bank only ever holds water in, so a shore
        // that stands eight blocks over its own sheet kept a wall where the drawing had a hill. The grade
        // never undercuts what the bank needs, and never reaches under the sea.
        if (nearLake(blockX, blockZ)) {
            int grade = shoreGrade(blockX, blockZ);

            if (grade < Integer.MAX_VALUE && height - grade <= SHORE_CUT) {
                height = Math.max(bank, grade);
            }
        }
        // The dale's ground comes down to the river it holds, so the river is not left in a slot where the
        // water has been taken out from under the drawing.
        int dale = daleBank(blockX, blockZ, height);
        if (dale != Integer.MIN_VALUE) {
            height = Math.min(height, dale);
        }
        // And the same for every drawn river the dale does not own. A channel whose water stands well under the
        // country beside it is a slot until something brings the hillside down to meet it, and that is what this is:
        // the valley's own flank, read off the drawing's water rather than off the country.
        int river = riverBank(blockX, blockZ, height);
        if (river != Integer.MAX_VALUE) {
            height = Math.min(height, river);
        }
        // A land country's ground is dry, and the waterline is what makes it dry. The reference is a painting,
        // and its sea is painted black: the soft edge of that black reaches inland under cells the country grid
        // still calls land, and read through the drawing's ends those columns stand at nought to six blocks -
        // under the world's own water, so the map laid twenty-five of sea over a country it had just called
        // Shire. The same fall comes off the valley's own flank where it is cut beside a channel near the coast.
        // Held at the shore here, and after all the grading, because the grading is what cuts under it: a land
        // column carries the mask's rivers and lakes and nothing else, so a column under the waterline with no
        // channel drawn on it is a lake nobody drew, and it is held dry instead.
        if (ground.country().land()) {
            height = Math.max(height, SEA_LEVEL);
        }
        // The pool's bank is cut last, off the graded ground, so the river valley beside it and the slopes
        // round it keep their shape and the basin blends into them.
        height = poolShore(blockX, blockZ, height);
        // The west gate's apron shelf and cliff spur come after the bank, so the shelf reads the ground the pool
        // left and the cliff face rises from it.
        height = westGate(blockX, blockZ, height);
        // The east gate's terrace, ramp bed and cliff spur come last, on the lake branch east of the range.
        height = eastGate(blockX, blockZ, height);
        return new Sample(ground.country(), height, false, ground.shore(), ground.upland());
    }

    /** How far a column lies beyond the floor's rectangle, in blocks: nothing on the floor itself. */
    private static double beyond(double blockX, double blockZ) {
        double beyondX = Math.abs(blockX - VALLEY_X) - VALLEY_HALF_X;
        double beyondZ = Math.abs(blockZ - VALLEY_Z) - VALLEY_HALF_Z;
        return Math.hypot(Math.max(0.0D, beyondX), Math.max(0.0D, beyondZ));
    }

    /**
     * The water the drawing puts at a column, or null where it draws none.
     * <p>
     * The masks answer where a river or a lake is, and the top of a lake's water is the ground the drawing
     * gives the column: the drawing's lakes are already drawn at their own level, so water follows the land
     * down instead of standing at a level of its own. Averaging the ground over the country round the
     * column was tried and put water on top of the land wherever the drawing dips - a lake sheet three or
     * four blocks over its own shore. The bed is cut under that surface, and a drawn river's bed slopes from
     * its middle out to its banks, because one depth for a sixteen-block-wide drawing puts a cliff at both.
     * A drawn river's water stands at the channel's own level rather than at each column's: see
     * {@link #riverLevel}.
     */
    private static Sample water(int blockX, int blockZ, Ground ground) {
        // The Moria west-gate pool is laid by hand rather than drawn: its outline, bed and level are the
        // pool's own (see {@link #POOL_ROWS}), and it answers before the mask, so the river head it holds
        // reads as the pool that is there now.
        if (inPool(blockX, blockZ)) {
            int depth = POOL_EDGE_DEEP + (int) Math.round((POOL_DEEP - POOL_EDGE_DEEP)
                    * Math.min(1.0D, (poolEdge(blockX, blockZ, 10) - 1) / 9.0D));
            return new Sample(ground.country(), POOL_TOP - depth, true, false, ground.upland(), POOL_TOP);
        }
        if (ArdaMasks.lake(blockX, blockZ)) {
            // One level for the whole sheet. Laid at the ground the drawing gives each column, a lake
            // inherits every rise and fall under it and comes out as a staircase of water - the sheet the
            // player walks down like a waterfall. A lake is a level surface, so the level is measured once
            // per sheet and the bed under it is cut to it.
            int surface = lakeLevel(blockX, blockZ, ground.height());
            int sheet = ArdaMasks.lakeId(blockX, blockZ);

            // A column drawn as lake that stands well above the sheet is a headland, not water: cutting it
            // down to the bed is what put a wall of stone at the edge of Nurnen. It stays land - but it walks
            // down to the water rather than standing over it, so a rise inside the sheet ends in a shore.
            if (sheet > 0 && ground.height() > surface + LAKE_SHORE) {
                int grade = shoreGrade(blockX, blockZ);
                int height = grade < Integer.MAX_VALUE && ground.height() - grade <= SHORE_CUT
                        ? grade
                        : ground.height();

                return new Sample(ground.country(), height, false, ground.shore(), ground.upland());
            }

            // The bed is graded by how much of the column the sheet covers, so the water goes from wading
            // depth at the mask's edge to the full depth inside it over the sheet's own edge instead of
            // stopping at a flat shelf and a wall. A bed cut to two values - shallow at the rim, deep in the
            // middle - is what showed through the water as terraces.
            double cover = Math.max(0.0D, Math.min(1.0D, ArdaMasks.lakeCoverage(blockX, blockZ)));
            int depth = 1 + (int) Math.round(cover * (LAKE_DEPTH - 1));
            // The bed rolls with the map's own noise, so a sheet is not one depth from shore to shore: shoals and
            // hollows show through the water as the colour of the floor, and the rim keeps the coverage's own ramp.
            int bed = Math.min(surface - 1, Math.min(ground.height(), surface - depth) + lakebed(blockX, blockZ));
            return new Sample(ground.country(), bed, true, false, ground.upland(), surface);
        }
        if (ArdaMasks.river(blockX, blockZ)) {
            // The surface is the channel's own level as the drawing gives it, and the low of that channel
            // within a short reach: the ground here carries the range's lift and the crag, which are rock
            // and which step at the mask bake's own pixel edges, so a surface taken from the ground stood
            // the river up on the range's skirt and made one pool per step, each spilling into the next.
            // Near a coast the grade falls under the sea; held there, the last stretch of a river meets the
            // sea instead of digging a trench beside it.
            int surface = riverLevel(blockX, blockZ);
            // As deep as it is wide, within what a channel can be without becoming a canyon - and never
            // deeper than the column stands from its own bank, so the water shallows out to its edge
            // instead of ending in a wall. A bed cut flat from bank to bank makes the river a square hole
            // in the ground, because every column of it holds the same depth of water right up to the
            // land; a bed that rises a block per block to each bank is the riverside a person wades in.
            int deep = ArdaMasks.riverDepth(blockX, blockZ,
                    Math.min(drawnRiverWidth(blockX, blockZ), RIVER_DEPTH_MAX));
            return new Sample(ground.country(), Math.min(ground.height(), surface - deep), true,
                    false, ground.upland(), surface);
        }
        return null;
    }

    /**
     * The level the drawing gives a column's channel, before the range's lift and the crag are read into it.
     * <p>
     * The mask's brightness stands the ground up toward the crown, which is what makes a drawn range as tall as
     * the built rock beside it - and a channel is water, not rock. Read into the river, the lift stood the
     * Bruinen up on the skirt of the range it runs past: the stretch by Rivendell read twenty blocks over the
     * drawing wherever the mask had any brightness and at the drawing's own level where it had none, which is
     * the dip into the vale at the city and the climb back out of it either side. A river's water, the bank
     * that holds it and the ground that gives way to it are all the channel's own level, so all three read
     * here. {@link Integer#MIN_VALUE} where the heightmap has no land at the column.
     */
    private static int channelAt(int blockX, int blockZ) {
        int mapped = ArdaMasks.ground(blockX, blockZ);
        if (mapped == ArdaMasks.NO_GROUND) {
            return Integer.MIN_VALUE;
        }
        // Not put through the vale. It used to be, because the old city's branch left the vale at its own floor and
        // the drawn river it fed had to be held down to it; at this site the vale's floor is 142 and the arm that
        // carries the city's water stands at 150 at the fork, so the apron pulled the arm to 142 - a channel two
        // blocks under the lake it feeds, and the join he read as correct undone. A drawn channel keeps the level
        // the drawing gives it, as every channel outside the vale already does; the arm's fall from 150 to 144 is
        // {@link #CHANNELS}' own, not the apron's.
        return BLACK_Y + (int) Math.round(mapped / 65535.0D * (WHITE_Y - BLACK_Y));
    }

    /**
     * The height the ground beside any drawn river may stand at, one cell per mask cell, or null until it is built.
     */
    private static volatile char[] riverBanks;
    /** How much the valley's wall climbs per cell ring at each cell, in blocks: steep where the cut is deep. */
    private static volatile byte[] riverRises;
    /** How far out from a drawn river its valley is cut, in blocks. */
    private static final int RIVER_BANK = 192;
    /**
     * How many blocks the valley's wall climbs for each cell ring it is grown out, at the shallowest and the deepest:
     * a cell is eight blocks of run, so three is a rise of a third of a block a block and sixteen is a gorge's two.
     * <p>
     * One rate cannot do both jobs. At the Shire's half a block per block a valley fifty blocks deep would need a
     * hundred blocks of run and a hill two hundred blocks over its river - which is what a drawn river crossing a
     * range comes to, the mask lifting the ground and the channel keeping the drawing's level - would need four
     * hundred, so the reach would either leave a wall standing at its own edge or run a quarter of a cell into every
     * river in the world. The rate is read off the depth at the water instead: the country over the channel, divided
     * by the reach, held between these two.
     */
    private static final int RIVER_STEEP_MIN = 3;
    /** How far out the country is sampled to find the depth a valley has to climb to, in blocks. */
    private static final int RIVER_SAMPLE = 96;
    private static final int RIVER_STEEP_MAX = 16;
    /** How much roll the valley's wall has, in blocks, and how far in from its foot that roll fades. */
    private static final int RIVER_ROLL = 2;
    private static final int RIVER_ROLL_SCALE = 48;

    /**
     * How far the country stands over a river's water, read round the channel rather than at it, in blocks.
     * <p>
     * At the channel the answer is nothing: the water is laid at the ground it is drawn on, so the ground under it is
     * its own level however high the country about it stands. What the valley has to climb to is the ground a
     * {@link #RIVER_SAMPLE} blocks out, which is sampled in eight directions and answered as the tallest.
     */
    private static int riverDepth(int blockX, int blockZ, int water) {
        int deepest = 0;
        for (int step = 0; step < 8; step++) {
            double dirX = Math.cos(step * Math.PI / 4.0D);
            double dirZ = Math.sin(step * Math.PI / 4.0D);
            for (int reach = RIVER_SAMPLE; reach >= RIVER_SAMPLE / 2; reach -= RIVER_SAMPLE / 2) {
                int px = blockX + (int) Math.round(dirX * reach);
                int pz = blockZ + (int) Math.round(dirZ * reach);
                int mapped = ArdaMasks.ground(px, pz);
                if (mapped == ArdaMasks.NO_GROUND) {
                    continue;
                }
                // The raster read as a height, not as itself: a raw sixteen-bit value stood in for the ground and
                // made every valley's depth enormous, which pinned every river's bank to the steepest climb the rule
                // allows. Read through the drawing's ends, the depth is the country's own and the climb varies.
                int drawn = BLACK_Y + (int) Math.round(mapped / 65535.0D * (WHITE_Y - BLACK_Y));
                deepest = Math.max(deepest, ArdaMasks.raise(px, pz, drawn, MASK_GAIN) - water);
            }
        }
        return deepest;
    }

    /**
     * Builds the valley every drawn river is cut through: how high the ground beside it may stand, grown out from the
     * water one cell at a time.
     * <p>
     * This is the dale's own bank taken over the whole world, and for the same reason. A drawn river stands at the
     * height of the ground it is drawn on, so its banks are the country and there is nothing to grade; but wherever
     * the channel's level is not the ground's - the Shire's branch, whose water is read from the village above it, and
     * every river the mountain mask lifts the ground over - the bed is cut under a surface the hillside stands well
     * over, and a bed cut under such a surface is a slot: sheer walls with flat country on both lips. Grown from the
     * water, the ground beside it climbs to meet the country instead, and the wall's rate is read per channel from how
     * far the country stands over that water.
     * <p>
     * The dale's water is left to the dale. Its bank is graded over {@link #DALE_BANK} blocks at {@link #DALE_RISE},
     * which is a steeper, longer valley than this pass makes, and seeding both would grade the same ground twice and
     * leave the Bruinen in a trench neither rule asked for.
     */
    private static void buildRiverBanks() {
        int width = ArdaMasks.maskWidth();
        int height = ArdaMasks.maskHeight();
        int blocks = Math.max(1, ArdaMasks.maskBlocks());
        int west = ArdaMasks.maskWest();
        int north = ArdaMasks.maskNorth();
        if (width <= 0 || height <= 0) {
            riverBanks = new char[0];
            riverRises = new byte[0];
            return;
        }
        char[] banks = new char[width * height];
        byte[] rises = new byte[width * height];
        int[] queue = new int[1 << 14];
        int tail = 0;
        for (int row = 0; row < height; row++) {
            int z = north + row * blocks;
            for (int column = 0; column < width; column++) {
                int x = west + column * blocks;
                if (!ArdaMasks.riverCell(column, row)) {
                    continue;
                }
                if (ArdaMasks.daleRun(x, z) >= 0) {
                    continue;
                }
                int mapped = ArdaMasks.ground(x, z);
                if (mapped == ArdaMasks.NO_GROUND) {
                    continue;
                }
                int water = Math.max(SEA_LEVEL, drawnWater(x, z));
                // Read round the channel rather than at it: the ground under the water is the water's own level, so the
                // depth at the column says nothing about the country a valley has to climb to. Sampled at the reach's
                // own width, the rise is set by the tallest ground the valley will have to meet.
                int depth = riverDepth(x, z, water);
                int rise = Mth.clamp((int) Math.ceil(depth * (double) blocks / RIVER_BANK),
                        RIVER_STEEP_MIN, RIVER_STEEP_MAX);
                banks[row * width + column] = (char) (water + 1);
                rises[row * width + column] = (byte) rise;
                if (tail == queue.length) {
                    queue = java.util.Arrays.copyOf(queue, tail * 2);
                }
                queue[tail++] = row * width + column;
            }
        }
        for (int step = 0; step < RIVER_BANK / blocks; step++) {
            int end = tail;
            for (int at = 0; at < end; at++) {
                int cell = queue[at];
                int bank = banks[cell] + rises[cell];
                int row = cell / width;
                int column = cell - row * width;
                for (int dir = 0; dir < 4; dir++) {
                    int nearRow = row + (dir == 0 ? 1 : dir == 1 ? -1 : 0);
                    int nearColumn = column + (dir == 2 ? 1 : dir == 3 ? -1 : 0);
                    if (nearRow < 0 || nearRow >= height || nearColumn < 0 || nearColumn >= width) {
                        continue;
                    }
                    int nearCell = nearRow * width + nearColumn;
                    if (banks[nearCell] != 0) {
                        continue;
                    }
                    banks[nearCell] = (char) bank;
                    rises[nearCell] = rises[cell];
                    if (tail == queue.length) {
                        queue = java.util.Arrays.copyOf(queue, tail * 2);
                    }
                    queue[tail++] = nearCell;
                }
            }
        }
        riverBanks = banks;
        riverRises = rises;
    }

    /**
     * How far the ground stands from the nearest drawn river, sampled every {@link #RUN_STEP} blocks over the
     * window the vale gives way in, and the level of that river's water at each sample.
     * <p>
     * The run used to be walked in eight rays four blocks at a time. A channel narrow enough to run diagonally
     * between two of those steps was missed for whole columns, and a column that found no water kept the
     * massif's crown: north-east of Rivendell it stood seventy to eighty blocks over the bank beside it, in
     * spikes one column wide. A field cannot step over a channel, and read between its samples it answers a
     * continuous run, so the cut's contour is continuous too. The profile the run is read into -
     * {@link #mouthRise} over {@link #MOUTH_RUN} - is unchanged.
     */
    private static volatile float[] riverRuns;
    /** The nearest drawn river's water level at each sample of {@link #riverRuns}. */
    private static volatile short[] riverLevels;
    /** The run field's own bounds: its west and north, and its size in samples. */
    private static volatile int runWest;
    private static volatile int runNorth;
    private static volatile int runWide;
    private static volatile int runDeep;
    /** How many blocks apart the run field's samples stand. */
    private static final int RUN_STEP = 4;
    /** The run of a sample with no drawn river anywhere in the field. */
    private static final float NO_RUN = Float.MAX_VALUE;

    /**
     * Builds the run field: the drawn rivers in the vale's window seeded at a sample's half width, then the
     * run grown out from them, each sample taking the water level of the river nearest it.
     * <p>
     * The window reaches {@link #WATER_REACH} past where the vale can cut, so a column at the fall's own edge
     * still reads the water the old walk would have found from it. Only the rivers' own columns are seeded -
     * lakes keep their shore by a rule of their own - and the mask's cells are the search's hint: a cell drawn
     * as river is read a block at a time, and the cells about it too, because the drawing's edge is read
     * between pixels and a column of a channel can sit just over a cell's line.
     */
    private static void buildRiverRuns() {
        int blocks = Math.max(1, ArdaMasks.maskBlocks());
        int margin = VALLEY_RIM + (int) Math.ceil(VALLEY_RIM * Math.abs(RIDGE_SWING))
                + VALLEY_FALL + WATER_REACH + RUN_STEP;
        int west = (int) Math.floor(VALLEY_X - VALLEY_HALF_X) - margin;
        int north = (int) Math.floor(VALLEY_Z - VALLEY_HALF_Z) - margin;
        int east = (int) Math.ceil(VALLEY_X + VALLEY_HALF_X) + margin;
        int south = (int) Math.ceil(VALLEY_Z + VALLEY_HALF_Z) + margin;
        int wide = (east - west) / RUN_STEP + 1;
        int deep = (south - north) / RUN_STEP + 1;
        float[] runs = new float[wide * deep];
        short[] levels = new short[wide * deep];
        java.util.Arrays.fill(runs, NO_RUN);
        int maskWest = ArdaMasks.maskWest();
        int maskNorth = ArdaMasks.maskNorth();
        int fromColumn = Math.floorDiv(west - maskWest, blocks) - 1;
        int toColumn = Math.floorDiv(east - maskWest, blocks) + 1;
        int fromRow = Math.floorDiv(north - maskNorth, blocks) - 1;
        int toRow = Math.floorDiv(south - maskNorth, blocks) + 1;
        int cellWide = toColumn - fromColumn + 1;
        int cellDeep = toRow - fromRow + 1;
        // The cells drawn as river, then the ring about them: a cell's own blocks are read, and the blocks of
        // its eight neighbours, so a channel crossing the cell's line is not left between two of them.
        boolean[] scanned = new boolean[cellWide * cellDeep];
        for (int row = 0; row < cellDeep; row++) {
            for (int column = 0; column < cellWide; column++) {
                if (!ArdaMasks.riverCell(fromColumn + column, fromRow + row)) {
                    continue;
                }
                for (int nearRow = Math.max(0, row - 1); nearRow <= Math.min(cellDeep - 1, row + 1); nearRow++) {
                    for (int nearColumn = Math.max(0, column - 1); nearColumn <= Math.min(cellWide - 1, column + 1);
                            nearColumn++) {
                        scanned[nearRow * cellWide + nearColumn] = true;
                    }
                }
            }
        }
        for (int row = 0; row < cellDeep; row++) {
            for (int column = 0; column < cellWide; column++) {
                if (!scanned[row * cellWide + column]) {
                    continue;
                }
                int cellWest = maskWest + (fromColumn + column) * blocks;
                int cellNorth = maskNorth + (fromRow + row) * blocks;
                for (int z = Math.max(north, cellNorth); z <= Math.min(south, cellNorth + blocks - 1); z++) {
                    for (int x = Math.max(west, cellWest); x <= Math.min(east, cellWest + blocks - 1); x++) {
                        if (!ArdaMasks.river(x, z)) {
                            continue;
                        }
                        int sample = (z - north) / RUN_STEP * wide + (x - west) / RUN_STEP;
                        if (runs[sample] != NO_RUN) {
                            continue;
                        }
                        // A sample's own middle stands half its width from the nearest of the channel's
                        // blocks, so the run it is seeded with is half a step rather than nothing.
                        runs[sample] = RUN_STEP / 2.0F;
                        levels[sample] = (short) Math.max(SEA_LEVEL, drawnWater(x, z));
                    }
                }
            }
        }
        // Two sweeps, the second back up the field, carry each seed's run across it: the first from the west and
        // north, the second from the east and south. The level travels with the run, so the water a column gives
        // way to is the nearest river's own.
        float across = RUN_STEP;
        float diagonal = RUN_STEP * 1.4142135F;
        for (int row = 0; row < deep; row++) {
            for (int column = 0; column < wide; column++) {
                nearRun(runs, levels, wide, deep, column - 1, row, column, row, across);
                nearRun(runs, levels, wide, deep, column - 1, row - 1, column, row, diagonal);
                nearRun(runs, levels, wide, deep, column, row - 1, column, row, across);
                nearRun(runs, levels, wide, deep, column + 1, row - 1, column, row, diagonal);
            }
        }
        for (int row = deep - 1; row >= 0; row--) {
            for (int column = wide - 1; column >= 0; column--) {
                nearRun(runs, levels, wide, deep, column + 1, row, column, row, across);
                nearRun(runs, levels, wide, deep, column + 1, row + 1, column, row, diagonal);
                nearRun(runs, levels, wide, deep, column, row + 1, column, row, across);
                nearRun(runs, levels, wide, deep, column - 1, row + 1, column, row, diagonal);
            }
        }
        runWest = west;
        runNorth = north;
        runWide = wide;
        runDeep = deep;
        riverLevels = levels;
        // Last, so a reader that sees the field sees its bounds and levels with it.
        riverRuns = runs;
    }

    /** Carries one sample's run and level to a neighbour, if the neighbour stands further from water. */
    private static void nearRun(float[] runs, short[] levels, int wide, int deep,
            int fromColumn, int fromRow, int toColumn, int toRow, float step) {
        if (fromColumn < 0 || fromRow < 0 || fromColumn >= wide || fromRow >= deep) {
            return;
        }
        int from = fromRow * wide + fromColumn;
        if (runs[from] == NO_RUN) {
            return;
        }
        int to = toRow * wide + toColumn;
        float through = runs[from] + step;
        if (through >= runs[to]) {
            return;
        }
        runs[to] = through;
        levels[to] = levels[from];
    }

    /** The run field, built on first use, or null where the mask has no cells to build it from. */
    private static float[] runField() {
        float[] runs = riverRuns;
        if (runs == null) {
            synchronized (BRUINEN_LOCK) {
                runs = riverRuns;
                if (runs == null) {
                    buildRiverRuns();
                    runs = riverRuns;
                }
            }
        }
        return runs;
    }

    /**
     * How far a column stands from the nearest drawn river, read between the run field's samples, or -1 where
     * the column is outside the field.
     */
    private static double riverRun(int blockX, int blockZ) {
        float[] runs = runField();
        if (runs == null) {
            return -1.0D;
        }
        double across = (blockX - runWest) / (double) RUN_STEP;
        double along = (blockZ - runNorth) / (double) RUN_STEP;
        if (across < 0.0D || along < 0.0D || across > runWide - 1 || along > runDeep - 1) {
            return -1.0D;
        }
        int west = (int) Math.floor(across);
        int north = (int) Math.floor(along);
        int east = Math.min(runWide - 1, west + 1);
        int south = Math.min(runDeep - 1, north + 1);
        double shareX = across - west;
        double shareZ = along - north;
        double total = 0.0D;
        double sum = 0.0D;
        for (int corner = 0; corner < 4; corner++) {
            int column = corner % 2 == 0 ? west : east;
            int row = corner < 2 ? north : south;
            float value = runs[row * runWide + column];
            if (value == NO_RUN) {
                continue;
            }
            double weight = (corner % 2 == 0 ? 1.0D - shareX : shareX)
                    * (corner < 2 ? 1.0D - shareZ : shareZ);
            sum += value * weight;
            total += weight;
        }
        return total <= 0.0D ? -1.0D : sum / total;
    }

    /**
     * The water level of the drawn river nearest a column, or {@link Integer#MIN_VALUE} outside the run field.
     * Read nearest rather than between samples: a level is a fact about one channel, not something that fades
     * into another's.
     */
    private static int riverRunLevel(int blockX, int blockZ) {
        float[] runs = runField();
        short[] levels = riverLevels;
        if (runs == null || levels == null) {
            return Integer.MIN_VALUE;
        }
        int column = (int) Math.round((blockX - runWest) / (double) RUN_STEP);
        int row = (int) Math.round((blockZ - runNorth) / (double) RUN_STEP);
        if (column < 0 || row < 0 || column >= runWide || row >= runDeep) {
            return Integer.MIN_VALUE;
        }
        int level = levels[row * runWide + column];
        return level == 0 ? Integer.MIN_VALUE : level;
    }

    /**
     * How high the ground beside a drawn river may stand, or {@link Integer#MAX_VALUE} where no river's valley reaches.
     * <p>
     * Read between cells, like the dale's bank and for the same reason: a cell's own height held for eight blocks of
     * tread would make the slope a staircase of shelves. The roll is added after the read and only by as much as the
     * valley takes off the column, so a column the valley does not touch is not moved and a bank it shaves by a block
     * keeps its edge.
     */
    private static int riverCeiling(int blockX, int blockZ) {
        char[] banks = riverBanks;
        if (banks == null) {
            synchronized (BRUINEN_LOCK) {
                banks = riverBanks;
                if (banks == null) {
                    buildRiverBanks();
                    banks = riverBanks;
                }
            }
        }
        int width = ArdaMasks.maskWidth();
        int height = ArdaMasks.maskHeight();
        if (banks.length == 0 || width <= 0 || height <= 0) {
            return Integer.MAX_VALUE;
        }
        double across = (blockX - ArdaMasks.maskWest()) / (double) ArdaMasks.maskBlocks() - 0.5D;
        double along = (blockZ - ArdaMasks.maskNorth()) / (double) ArdaMasks.maskBlocks() - 0.5D;
        if (across < -0.5D || along < -0.5D || across > width - 0.5D || along > height - 0.5D) {
            return Integer.MAX_VALUE;
        }
        int west = (int) Math.floor(Math.max(0.0D, across));
        int north = (int) Math.floor(Math.max(0.0D, along));
        int east = Math.min(width - 1, west + 1);
        int south = Math.min(height - 1, north + 1);
        double shareX = Math.min(1.0D, Math.max(0.0D, across - west));
        double shareZ = Math.min(1.0D, Math.max(0.0D, along - north));
        double total = 0.0D;
        double sum = 0.0D;
        for (int corner = 0; corner < 4; corner++) {
            int row = corner < 2 ? north : south;
            int column = corner % 2 == 0 ? west : east;
            int value = banks[row * width + column];
            if (value == 0) {
                continue;
            }
            double weight = (corner % 2 == 0 ? 1.0D - shareX : shareX) * (corner < 2 ? 1.0D - shareZ : shareZ);
            total += weight;
            sum += weight * value;
        }
        if (total <= 0.0D) {
            return Integer.MAX_VALUE;
        }
        return (int) Math.round(sum / total);
    }

    /**
     * How high the ground beside a drawn river may stand, or {@link Integer#MAX_VALUE} where no river's valley reaches.
     * <p>
     * The ceiling with the roll on it, and only where it actually takes something off this column: a column the
     * valley does not touch is not moved, and a bank it shaves by a block keeps its edge.
     */
    private static int riverBank(int blockX, int blockZ, int standing) {
        int bank = riverCeiling(blockX, blockZ);
        if (bank == Integer.MAX_VALUE || standing <= bank) {
            return Integer.MAX_VALUE;
        }
        double roll = (fractal(blockX, blockZ, RIVER_ROLL_SCALE, 79) - 0.5D) * 2.0D * RIVER_ROLL
                * Math.min(1.0D, (standing - bank) / (double) RIVER_ROLL);
        return bank + (int) Math.round(roll);
    }

    /**
     * The level drawn water stands at in a column: its channel's own, held to the dale's water where the
     * dale reaches it, or the ground where the map has none. A channel carried out of a build is the one stretch held
     * to neither - see {@link #Channel} - because the build it leaves stands in a hollow.
     */
    private static int drawnWater(int blockX, int blockZ) {
        int channel = channelAt(blockX, blockZ);
        if (channel == Integer.MIN_VALUE) {
            return groundAt(blockX / (double) CELL + ORIGIN_COLUMN,
                    blockZ / (double) CELL + ORIGIN_ROW, blockX, blockZ).height();
        }
        // A carried channel is the one drawn channel whose level is not the drawing's: it is read from the build it
        // leaves. Only ever down, so nothing that is not one of them is moved.
        return Math.min(daleWater(blockX, blockZ, channel), carriedWater(blockX, blockZ));
    }

    /**
     * The vale's own water carried out along the drawn river, in blocks.
     * <p>
     * The vale's apron is a radius and the Bruinen is not: the river was pulled down to the vale's water
     * where the apron came nearest and released again as it left, so the water went down into the vale and
     * climbed back out of it either side. No river does that: water does not climb. The river stands at the
     * vale's own water - two blocks over its floor, rather than the city outlet's eight - along the whole
     * course the drawing gives it past the vale, and only the drawing takes it back, where it is lower.
     * <p>
     * A branch is the same rule read the other way. It comes to the river at the vale's water and falls to
     * it from its own height, one block of fall per {@link #DALE_GRADE} of run along the branch. Held flat
     * at the vale's water from wherever it entered the dale instead, every crossing had to lose its whole
     * height in one step where the dale began, which is the sheer face at the crossings.
     * <p>
     * The run is read on both halves of the river. Held for the leaving half alone, the water coming down
     * into the vale had no fall of its own and took its level straight off the vale's apron, which is a
     * radius: the surface was pulled down across the channel rather than along it - seventeen blocks over
     * forty of drawn channel at the vale's south rim, water lying on a hillside in plates - and at the ford,
     * where the two halves met, it lost twenty-four blocks in one column. Read from the water's own run, a
     * stretch a mile out stands the same whether it is coming or going, and the halves meet at the crossing
     * with nothing between them.
     */
    private static int daleWater(int blockX, int blockZ, int channel) {
        int run = ArdaMasks.daleRun(blockX, blockZ);
        if (run < 0) {
            return channel;
        }
        int fall = VALLEY_FLOOR + DALE_DEPTH + run / DALE_GRADE;
        // The reach's own end: the drawing takes the water back a little at a time, so the fall arrives at
        // the level the drawing gives the branch instead of stopping under it.
        double hand = Mth.clamp((DALE_REACH - run) / (double) DALE_EASE, 0.0D, 1.0D);
        double level = fall * smooth(hand) + channel * (1.0D - smooth(hand));
        return Math.min(channel, (int) Math.round(level));
    }

    /**
     * The height the ground beside the dale's water may stand at, one cell per mask cell, or null until
     * it is built. Every level in it moves with the vale's floor, so a raised world builds it again.
     */
    private static volatile char[] daleBanks;

    /**
     * Builds the bank: how high the ground beside the dale's water may stand, grown out from the water one
     * cell at a time.
     * <p>
     * The bank used to be walked out per column with eight rays, and that is what the canyon walls were: a
     * ray answers the distance along the ray, not the distance to the water, so between two rays the answer
     * came out too long and the cut left a wedge standing between them - a fan of faces down a stretch of
     * river that should have been one slope. Grown cell by cell from the water, a column's answer depends
     * only on how far it really is from the river.
     * <p>
     * The water stands one block out of the ground at the bank's foot and {@link #DALE_RISE} more for every
     * block of run, so the valley is a bowl with the river in the bottom of it rather than a slot with a lid.
     * The rise is per cell rather than per ring: a ring is {@code blocks} of run, and a bank grown a block a
     * ring put the ground twelve blocks over the water across ninety-six of tread and then ended - a shelf,
     * with the edge of the mask standing over it as the wall the save showed back from the river.
     */
    private static void buildDaleBanks() {
        int width = ArdaMasks.maskWidth();
        int height = ArdaMasks.maskHeight();
        int blocks = Math.max(1, ArdaMasks.maskBlocks());
        int west = ArdaMasks.maskWest();
        int north = ArdaMasks.maskNorth();
        if (width <= 0 || height <= 0) {
            daleBanks = new char[0];
            return;
        }
        char[] banks = new char[width * height];
        int[] queue = new int[1 << 14];
        int tail = 0;
        for (int row = 0; row < height; row++) {
            int z = north + row * blocks;
            for (int column = 0; column < width; column++) {
                int x = west + column * blocks;
                // The bank is grown from every drawn river the vale's water reaches, both the water leaving
                // it and the water coming down into it: the dale holds the level on both halves, so the
                // ground beside either has to be graded down to it, or a stretch keeps its drawn edge and
                // stands as a wall with the water at its foot.
                if (ArdaMasks.daleRun(x, z) < 0) {
                    continue;
                }
                if (!ArdaMasks.waterCell(column, row)) {
                    continue;
                }
                banks[row * width + column] = (char) Math.max(SEA_LEVEL, drawnWater(x, z));
                if (tail == queue.length) {
                    queue = java.util.Arrays.copyOf(queue, tail * 2);
                }
                queue[tail++] = row * width + column;
            }
        }
        for (int step = 0; step < DALE_BANK / blocks; step++) {
            int end = tail;
            for (int at = 0; at < end; at++) {
                int cell = queue[at];
                int bank = banks[cell] + blocks * DALE_RISE;
                int row = cell / width;
                int column = cell - row * width;
                for (int dir = 0; dir < 4; dir++) {
                    int nearRow = row + (dir == 0 ? 1 : dir == 1 ? -1 : 0);
                    int nearColumn = column + (dir == 2 ? 1 : dir == 3 ? -1 : 0);
                    if (nearRow < 0 || nearRow >= height || nearColumn < 0 || nearColumn >= width) {
                        continue;
                    }
                    int nearCell = nearRow * width + nearColumn;
                    if (banks[nearCell] != 0) {
                        continue;
                    }
                    banks[nearCell] = (char) bank;
                    if (tail == queue.length) {
                        queue = java.util.Arrays.copyOf(queue, tail * 2);
                    }
                    queue[tail++] = nearCell;
                }
            }
        }
        daleBanks = banks;
    }

    /**
     * How high the ground beside the dale's water may stand, or {@link Integer#MIN_VALUE} where the dale
     * does not reach.
     * <p>
     * Read between cells: the bank rises {@link #DALE_RISE} blocks per block of run on eight-block cells,
     * so a cell's own height held for eight blocks of tread would make the slope a staircase of shelves
     * instead. The roll is added after the read, and only by as much as the bank takes off this column: a
     * column the bank does not touch is not lifted, and a shore the bank shaves by a block keeps its edge.
     */
    private static int daleBank(int blockX, int blockZ, int standing) {
        char[] banks = daleBanks;
        if (banks == null) {
            synchronized (BRUINEN_LOCK) {
                banks = daleBanks;
                if (banks == null) {
                    buildDaleBanks();
                    banks = daleBanks;
                }
            }
        }
        int width = ArdaMasks.maskWidth();
        int height = ArdaMasks.maskHeight();
        if (banks.length == 0 || width <= 0 || height <= 0) {
            return Integer.MIN_VALUE;
        }
        double across = (blockX - ArdaMasks.maskWest()) / (double) ArdaMasks.maskBlocks() - 0.5D;
        double along = (blockZ - ArdaMasks.maskNorth()) / (double) ArdaMasks.maskBlocks() - 0.5D;
        if (across < -0.5D || along < -0.5D || across > width - 0.5D || along > height - 0.5D) {
            return Integer.MIN_VALUE;
        }
        int west = (int) Math.floor(Math.max(0.0D, across));
        int north = (int) Math.floor(Math.max(0.0D, along));
        int east = Math.min(width - 1, west + 1);
        int south = Math.min(height - 1, north + 1);
        double shareX = Math.min(1.0D, Math.max(0.0D, across - west));
        double shareZ = Math.min(1.0D, Math.max(0.0D, along - north));
        double total = 0.0D;
        double sum = 0.0D;
        int corner = banks[north * width + west];
        double weight = (1.0D - shareX) * (1.0D - shareZ);
        if (corner != 0) {
            total += weight;
            sum += weight * corner;
        }
        corner = banks[north * width + east];
        weight = shareX * (1.0D - shareZ);
        if (corner != 0) {
            total += weight;
            sum += weight * corner;
        }
        corner = banks[south * width + west];
        weight = (1.0D - shareX) * shareZ;
        if (corner != 0) {
            total += weight;
            sum += weight * corner;
        }
        corner = banks[south * width + east];
        weight = shareX * shareZ;
        if (corner != 0) {
            total += weight;
            sum += weight * corner;
        }
        if (total <= 0.0D) {
            return Integer.MIN_VALUE;
        }
        int bank = (int) Math.round(sum / total);
        if (standing <= bank) {
            return bank;
        }
        double roll = (fractal(blockX, blockZ, DALE_ROLL_SCALE, 71) - 0.5D) * 2.0D * DALE_ROLL
                * Math.min(1.0D, (standing - bank) / (double) DALE_ROLL);
        return bank + (int) Math.round(roll);
    }

    /**
     * The surface a drawn river's water stands at.
     * <p>
     * The channel is walked out in eight directions, across its own width, and the water takes the lowest
     * channel it meets on the way, never under the sea. A river's surface cannot stand above the water beside
     * drawn up a step becomes one fall instead of a pool waiting to spill into the row below, and where the
     * channel is drawn as a slope the surface descends with it instead of stepping. Only columns the river
     * runs through are asked, so the level is the river's own and never a lake's or the sea's.
     */
    private static int riverLevel(int blockX, int blockZ) {
        int surface = Math.max(SEA_LEVEL, drawnWater(blockX, blockZ));
        for (int step = 0; step < 8; step++) {
            double dirX = Math.cos(step * Math.PI / 4.0D);
            double dirZ = Math.sin(step * Math.PI / 4.0D);
            for (int reach = 2; reach <= RIVER_LEVEL_REACH; reach += 2) {
                int px = blockX + (int) Math.round(dirX * reach);
                int pz = blockZ + (int) Math.round(dirZ * reach);
                if (!ArdaMasks.river(px, pz)) {
                    continue;
                }
                int beside = drawnWater(px, pz);
                if (beside < surface) {
                    surface = Math.max(SEA_LEVEL, beside);
                }
            }
        }
        return surface;
    }

    /**
     * The hidden valley, or null for ground the drawing answers for.
     * <p>
     * The floor is flat at {@link #VALLEY_FLOOR} and is the valley's own country. Round it the mountain's
     * rock stands at {@link #VALLEY_CROWN} - the crown of the build - and climbs from there, measured
     * outward from the floor's own rectangle so its foot is the walls themselves, with rounded corners and
     * a ridge that wanders and changes height - because a massif whose foot follows four straight sides at
     * one distance and tops out at one fixed summit is a box with a pyramid in it.
     * Beyond the ridge the ground is handed back to the drawn country over {@link #VALLEY_FALL}.
     * <p>
     * The rock stands at the crown from the floor's own edge outward, which is what lays the lowest band
     * of the build into the mountain instead of setting it down beside it.
     */
    /**
     * The water level of a lake sheet, or the drawn ground where the sheet is one the bake does not know.
     * <p>
     * The level is the lowest drawn ground over the sheet, sampled at 128 blocks, so the water sits in the basin the drawing gives it.
     */
    private static int lakeLevel(int blockX, int blockZ, int fallback) {
        int id = ArdaMasks.lakeId(blockX, blockZ);
        int[] levels = LakeLevels.LEVELS;

        if (id > 0 && id < levels.length && levels[id] > 0) {
            return levels[id];
        }
        return Math.max(SEA_LEVEL, fallback);
    }

    /**
     * The height the ground beside a column has to stand at to keep the water beside it in its bed, or
     * {@link Integer#MIN_VALUE} where no drawn water stands within {@link #BANK_REACH}.
     * <p>
     * Read outward in eight directions until a column of the river or lake mask is met, and from that
     * column's water surface - the drawing lays water at the height of its own ground, never below the sea
     * - comes the level the bank has to reach. Where two rivers run close the higher of them sets the
     * bank, because the lower one's water is already inside the higher one's reach.
     */
    private static int bank(int blockX, int blockZ, int height) {
        // Ground under the waterline is the sea's own bed, not a bank: lifting it would put a wall of
        // land across the mouth of every river that reaches the coast.
        if (height < SEA_LEVEL) {
            return Integer.MIN_VALUE;
        }
        int need = Integer.MIN_VALUE;
        for (int step = 0; step < 8; step++) {
            double dirX = Math.cos(step * Math.PI / 4.0D);
            double dirZ = Math.sin(step * Math.PI / 4.0D);
            for (int reach = 2; reach <= BANK_REACH; reach += 2) {
                int px = blockX + (int) Math.round(dirX * reach);
                int pz = blockZ + (int) Math.round(dirZ * reach);
                if (!ArdaMasks.river(px, pz) && !ArdaMasks.lake(px, pz)) {
                    continue;
                }
                int drawn = groundAt(px / (double) CELL + ORIGIN_COLUMN,
                        pz / (double) CELL + ORIGIN_ROW, px, pz).height();
                // A lake's bank has to reach its one level, not the ground of the column the mask happens
                // to hold there, or the bank is as stepped as the sheet used to be.
                // A drawn river's water stands at its own channel's level, not at the ground the range's
                // lift has raised that channel to: the bank has to reach the water that is there.
                int surface = ArdaMasks.lake(px, pz) ? lakeLevel(px, pz, drawn)
                        : Math.max(SEA_LEVEL, drawnWater(px, pz));
                need = Math.max(need, surface + 1 - Math.max(0, reach - (BANK_REACH - BANK_FALL)));
                break;
            }
        }
        return need;
    }

    /** Whether drawn lake water lies within a dozen blocks of a column, tested cheaply before the scan. */
    private static boolean nearLake(int blockX, int blockZ) {
        for (int step = 0; step < 8; step++) {
            int px = blockX + (int) Math.round(Math.cos(step * Math.PI / 4.0D) * BANK_REACH);
            int pz = blockZ + (int) Math.round(Math.sin(step * Math.PI / 4.0D) * BANK_REACH);
            if (ArdaMasks.lake(px, pz)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The highest a column of lake shore may stand and still meet its sheet as a shore, or
     * {@link Integer#MAX_VALUE} where no lake water lies within {@link #BANK_REACH}.
     * <p>
     * A lake is one level, so its shore cannot be graded against the land's own slope: the number comes from
     * the water instead, one block up where the water is met and one more for every block further out. That
     * turns the wall a drawn headland used to end in into the beach its sheet should have had.
     */
    private static int shoreGrade(int blockX, int blockZ) {
        // Sixteen directions, one block at a time. Eight rays read outward count a diagonal step as one
        // rather than one and a half, and a ramp drawn on that is a square ring round the water however
        // smooth the drawing under it is.
        for (int reach = 1; reach <= BANK_REACH; reach++) {
            for (int step = 0; step < 16; step++) {
                double angle = step * Math.PI / 8.0D;
                int px = blockX + (int) Math.round(Math.cos(angle) * reach);
                int pz = blockZ + (int) Math.round(Math.sin(angle) * reach);

                if (!ArdaMasks.lake(px, pz)) {
                    continue;
                }
                int drawn = groundAt(px / (double) CELL + ORIGIN_COLUMN,
                        pz / (double) CELL + ORIGIN_ROW, px, pz).height();

                // A neighbour that is itself a headland is land, not the sheet: the shore is the water.
                if (drawn > lakeLevel(px, pz, drawn) + LAKE_SHORE) {
                    continue;
                }
                return lakeLevel(px, pz, drawn) + 1 + Math.max(0, reach - 2);
            }
        }
        return Integer.MAX_VALUE;
    }

    /**
     * One water level per drawn lake sheet, measured once from the ground the sheet lies on.
     * <p>
     * The map is sampled at 128 blocks rather than column by column, so a whole world's lakes are measured
     * in one pass at a cost a chunk's worth of generation would not notice. The level is the lowest ground the sheet is drawn over, not its mean: ground standing over it is land, and a level taken from higher up cuts the sheet into a dam.
     */
    private static final class LakeLevels {
        private static final int[] LEVELS = measure();

        private static int[] measure() {
            byte[] sheets = ArdaMasks.lakeSheets();
            int width = ArdaMasks.maskWidth();
            int height = ArdaMasks.maskHeight();
            int blocks = ArdaMasks.maskBlocks();
            int west = ArdaMasks.maskWest();
            int north = ArdaMasks.maskNorth();
            int highest = 0;

            for (byte sheet : sheets) {
                highest = Math.max(highest, sheet & 0xFF);
            }

            int[] lows = new int[highest + 1];
            java.util.Arrays.fill(lows, Integer.MAX_VALUE);
            int[] counts = new int[highest + 1];
            for (int row = 0; row < height; row += 16) {
                for (int column = 0; column < width; column += 16) {
                    int id = sheets[row * width + column] & 0xFF;

                    if (id == 0) {
                        continue;
                    }

                    int x = west + column * blocks;
                    int z = north + row * blocks;
                    lows[id] = Math.min(lows[id], groundAt(x / (double) CELL + ORIGIN_COLUMN,
                            z / (double) CELL + ORIGIN_ROW, x, z).height());
                    counts[id]++;
                }
            }

            int[] levels = new int[highest + 1];
            for (int id = 1; id <= highest; id++) {
                if (counts[id] > 0) {
                    levels[id] = Math.max(SEA_LEVEL, lows[id]);
                }
            }
            // How far the drawn ground rises over each sheet's level: the number the shore band is tuned
            // by. A sea whose ground climbs far over its own level is a sea on a hillside, and this says so
            // once, at load, rather than leaving it to be found as a cliff.
            int[] risen = new int[highest + 1];
            int[] within = new int[highest + 1];
            int[] seen = new int[highest + 1];
            for (int row = 0; row < height; row += 16) {
                for (int column = 0; column < width; column += 16) {
                    int id = sheets[row * width + column] & 0xFF;

                    if (id == 0) {
                        continue;
                    }

                    int x = west + column * blocks;
                    int z = north + row * blocks;
                    int rise = groundAt(x / (double) CELL + ORIGIN_COLUMN, z / (double) CELL + ORIGIN_ROW, x, z).height()
                            - levels[id];
                    risen[id] = Math.max(risen[id], rise);
                    seen[id]++;

                    if (rise <= LAKE_SHORE) {
                        within[id]++;
                    }
                }
            }
            for (int id = 1; id <= highest; id++) {
                if (seen[id] > 0) {
                    com.mojang.logging.LogUtils.getLogger().info(
                            "Arda lake sheet {}: level {}, drawn ground rises to +{} over it, {}/{} samples ({}%) within {} blocks",
                            id, levels[id], risen[id], within[id], seen[id],
                            Math.round(100.0D * within[id] / seen[id]), LAKE_SHORE);
                }
            }
            return levels;
        }
    }

    private static Sample valley(double blockX, double blockZ, Ground ground) {
        // A distance from the floor's rectangle, not one from each of its four sides: the difference is
        // at the corners, where this rounds the mountain's foot instead of squaring it off.
        double beyond = beyond(blockX, blockZ);
        int x = (int) Math.floor(blockX);
        int z = (int) Math.floor(blockZ);
        // The ridge is not a ring at one height: it wanders in and out, and its summits rise and fall
        // along it, which is the whole difference between a range of mountains and the rim of a bowl.
        double ridge = VALLEY_RIM * (1.0D + RIDGE_SWING * (fractal(x, z, RIDGE_SCALE, 31) - 0.5D) * 2.0D);
        double crest = VALLEY_CREST + CREST_SWING * (fractal(x, z, CREST_SCALE, 43) - 0.5D) * 2.0D;
        // The crown rolls a little below its own height, so the summit is a surface and not a plane.
        double crown = VALLEY_CROWN - CROWN_ROLL * fractal(x, z, RIDGE_SCALE, 59);
        // The build leaves one corner of its own footprint empty - no piece stands there above the lowest
        // band - so the rock fills it at the crown rather than the floor: the city then reads as a massif
        // with a city cut into it, rather than a lawn with a hole in one corner.
        if (SHOULDER && blockX >= SHOULDER_WEST && blockX <= SHOULDER_EAST
                && blockZ >= SHOULDER_NORTH && blockZ <= SHOULDER_SOUTH) {
            return new Sample(Country.IMLADRIS, SHOULDER_TOP, false, false, ground.upland());
        }
        if (beyond > ridge + VALLEY_FALL) {
            return null;
        }
        int height;
        Country country = ground.country();
        if (beyond <= 0.0D) {
            country = Country.IMLADRIS;
            height = VALLEY_FLOOR;
        } else if (beyond <= ridge) {
            // The massif is the vale's own rock, and its biome with it. The ground inside the ridge is laid by
            // `valley()` - the drawing is handed back only *past* the ridge, over VALLEY_FALL - so leaving the
            // country as the drawn one read the sixty-block ring the drape shapes round the city as the Trollshaws
            // it was cut into: the Trollshaws' grass, its surface rules and its spawning on ground no column of the
            // drawing made. The floor was already the vale's; this is the rest of it, out to the crest. Past the
            // ridge the country is still the drawing's, so a survey walking in from the Trollshaws stops at the
            // crest, which is the vale's own boundary.
            country = Country.IMLADRIS;
            // Ribs and gullies, faded in from the floor: without them the flank is a contour map of the
            // city's own footprint, and a contour every couple of blocks is a terrace.
            double ribs = (fractal(x, z, CLIMB_SCALE, 17) - 0.5D) * 2.0D * CLIMB_ROUGH
                    * Math.min(1.0D, beyond / CLIMB_EASE)
                    * Math.min(1.0D, (ridge - beyond) / CLIMB_EASE);
            // The rock stands at the crown where it meets the build and climbs from there to the ridge:
            // the ground outside the walls is a continuation of the ground inside them, and the mountain
            // grows out of the roofline instead of out of a field below it.
            height = (int) Math.round(crown + (crest - crown) * climb(beyond / ridge) + ribs);
        } else {
            double fell = Math.min(1.0D, (beyond - ridge) / (double) VALLEY_FALL);
            height = (int) Math.round(crest + (ground.height() - crest) * smooth(fell));
        }
        // Water at the foot of the crown is what turns a face into a wall: the ground falls away from any
        // water it stands beside, so the massif opens into a valley wherever the rivers reach it.
        int given = giveWay(x, z, height);
        if (given < height) {
            // The opening is the massif's own. Past the fall the ground is the drawn country, which nothing
            // here cuts, so the cut is taken back out over the last of the fall rather than run to the seam
            // and stopped there.
            double seam = Mth.clamp((beyond - (ridge + VALLEY_FALL - GIVE_EDGE)) / (double) GIVE_EDGE,
                    0.0D, 1.0D);
            height = (int) Math.round(given + (height - given) * smooth(seam));
        }
        return new Sample(country, height, false, false, ground.upland());
    }

    /**
     * The height the massif round the valley reaches at its highest, which is the room a world must
     * have for it.
     * <p>
     * A dimension's height is fixed when its world is made, so a save copied from one made before Arda
     * was raised keeps the old ceiling, and every summit drawn above it is cut off flat. The generator
     * reads this to say so once, rather than leaving it to look like a range that stops in the sky.
     */
    /**
     * Raises the valley, the massif and the Bruinen together to stand as high as the world allows.
     * <p>
     * The sky is the highest block the world will hold, so the build's crown - the rock's crown with it -
     * is set one block under that and everything else moves up by the same amount: the floor from 74,
     * the crown from 318, the outlet's water from 82, and the shoulder with them. Where a world has no
     * room - a save made before Arda was raised is 384 blocks tall - the lift is nothing, and the ground
     * stays exactly where that save was made with.
     */
    static synchronized void liftTo(int sky) {
        int lift = Math.max(0, sky - 1 - PLANTED_CROWN);
        if (lift == VALLEY_LIFT) {
            return;
        }
        VALLEY_LIFT = lift;
        VALLEY_FLOOR = PLANTED_FLOOR + lift;
        VALLEY_CROWN = PLANTED_CROWN + lift;
        VALLEY_CREST = VALLEY_CROWN;
        SHOULDER_TOP = VALLEY_CROWN;
        BRUINEN_WATER = PLANTED_FLOOR + 8 + lift;
        bruinenProfile = null;
        daleBanks = null;
        riverBanks = null;
        riverRises = null;
        riverRuns = null;
        riverLevels = null;
    }

    /** How far the valley has been raised above where the city was planted, in blocks. */
    static int valleyLift() {
        return VALLEY_LIFT;
    }

    static int massifTop() {
        return VALLEY_CREST + CREST_SWING;
    }

    /**
     * Whether the city's own ground is laid: the floor, the massif, the shoulder, the valley and the branch out
     * of it.
     * <p>
     * Read by the passes that belong to the city rather than to the drawing - the staging plaza, the raise from a
     * pin and the stone that stands in the city - so that one switch turns the whole of it off and the ground there
     * is the drawing's alone. It is false while the site is re-scouted and true again when the new pin is walked.
     */
    public static boolean planted() {
        return PLANTED;
    }

    /**
     * The height the valley's floor stands at: where a city in it is planted from, whatever the climb
     * beside its walls has done.
     */
    public static int valleyFloor() {
        return VALLEY_FLOOR;
    }

    /**
     * How much of the way up the mountain the ground has climbed at a share of the distance to the ridge.
     * <p>
     * Steepest at the foot and rounded at the top: the ground starts climbing a lawn's width out from the
     * city's walls, gains most of its height in the first half of the climb, and eases into the ridge so
     * the top is a shoulder rather than a point.
     */
    private static double climb(double share) {
        double t = Math.min(1.0D, share);
        return 1.0D - Math.pow(1.0D - t, 1.2D);
    }

    /**
     * The water's own height along the Bruinen's course, read off the ground and kept.
     * <p>
     * Water does not run uphill, so the surface steps down the course and never back up: read forward from
     * the outlet, it holds the build's own level at {@link #BRUINEN_WATER} until the ground falls under it
     * and takes the ground from there. Nothing is set at the ford - the river arrives at grade if the
     * ground has come down to it, and the cut carries it the rest of the way if it has not.
     * <p>
     * Read once and kept, because a column of the gorge would otherwise walk the whole course.
     */
    private static int bruinenWater(double share) {
        int[] profile = bruinenProfile;
        if (profile == null) {
            synchronized (BRUINEN_LOCK) {
                profile = bruinenProfile;
                if (profile == null) {
                    profile = readBruinenProfile();
                    bruinenProfile = profile;
                }
            }
        }
        return profile[Mth.clamp((int) Math.round(share * BRUINEN_STEPS), 0, BRUINEN_STEPS)];
    }

    private static int[] readBruinenProfile() {
        int[] profile = new int[BRUINEN_STEPS + 1];
        int lowest = BRUINEN_WATER;
        profile[0] = lowest;
        double run = 0.0D;
        int lastX = (int) Math.round(courseX(0.0D));
        int lastZ = (int) Math.round(courseZ(0.0D));
        for (int step = 1; step <= BRUINEN_STEPS; step++) {
            double share = step / (double) BRUINEN_STEPS;
            int x = (int) Math.round(courseX(share));
            int z = (int) Math.round(courseZ(share));
            run += Math.hypot(x - lastX, z - lastZ);
            lastX = x;
            lastZ = z;
            // The surface may fall no faster than the grade, so the eight blocks between the city's water and
            // the vale are carried down the course rather than dropped at the wall. The water it meets is
            // the river's own, not the ground the drawing lays at the column: the drawn Bruinen's surface is
            // held at the city's water where the branch joins it, and a branch read off the ground under the
            // fork fell eight blocks under the water it feeds there - the wall at the mouth.
            int drawn = drawnWater(x, z);
            int grade = BRUINEN_WATER - (int) Math.floor(run / BRUINEN_GRADE);
            lowest = Math.min(lowest, Math.max(drawn, grade));
            profile[step] = lowest;
        }
        // The join is the drawn river's own water, not the level the last step of the course lands on: the
        // step is read where the drawing lays it, and the drawn Bruinen stands a block higher on the water a
        // little upstream of the ford. The branch arrived at the crossing a block over the water it runs into
        // - the lip the save showed between the two rivers. Water does not stand over the river it feeds.
        profile[BRUINEN_STEPS] = Math.max(profile[BRUINEN_STEPS], riverLevel(
                (int) Math.round(courseX(1.0D)), (int) Math.round(courseZ(1.0D))));
        return profile;
    }

    /**
     * The Bruinen's gorge at a column, or the ground unchanged where the gorge does not reach.
     * <p>
     * The channel is cut into whatever stands there rather than drawn over it: the massif's flank and the
     * shoulder where the valley answers, the drawn country beyond the ridge where the valley has handed the
     * ground back, so the same cut opens the front of the valley and runs out to the ford. Its water falls
     * along the course, its bed lies {@link #BRUINEN_BED} under that, and its walls climb from the water on the
     * same curve the massif gives way on, {@link #MOUTH_RUN} blocks to the crown. The climb stops where the ground is lower than
     * the wall, which is what leaves the gorge an open mouth rather than a trench with a lid on it.
     * <p>
     * The cut begins at the outlet rather than a few blocks past it, because the build's own channel is there
     * and the city plants its lowest band over the floor; and it shallows over the last stretch, because the
     * ford is where the river is waded rather than a place a channel can end in a wall.
     */
    private static Sample bruinen(double blockX, double blockZ, Sample ground) {
        double[] at = project(blockX, blockZ);
        if (at[5] > 0.5D || at[6] > 0.5D) {
            // Behind the mouth is the city's own water; past the join is the Bruinen's.
            return ground;
        }        if (at[2] > MOUTH_RUN) {
            // The cut is the massif opening to its own river, and it has finished opening at the end of
            // the climb: past that the wall is the crown and there is nothing here to cut. A column six
            // hundred blocks off the course still projects onto one of its corners, and the vale floor
            // there stands under the branch's water - which read as a river across country the drawing
            // gives no river to, dressed as a river bed where the mountain should be.
            return ground;
        }
        double share = at[0];

        // Measured from the course's own middle rather than from the legs between its points, so the channel
        // and the ground round it bend with the river.
        double offsetX = blockX - courseX(share);
        double offsetZ = blockZ - courseZ(share);
        // Measured across the course rather than as a radius: the river is twelve blocks wide and is not
        // the same width either side of it, so the bank is found by which way the column lies of the flow.
        double side = offsetX * -at[4] + offsetZ * at[3];
        double level = bruinenWater(share);
        double shallow = smooth(Mth.clamp((share - BRUINEN_FORD_SHALLOW) / (1.0D - BRUINEN_FORD_SHALLOW),
                0.0D, 1.0D));
        // The channel narrows as it comes to the ford, so the water ends in a crossing a person can wade
        // rather than in a square of water with a straight edge.
        double bank = 1.0D - BRUINEN_FORD_NARROW * shallow;
        double left = BRUINEN_LEFT * bank;
        double right = BRUINEN_RIGHT * bank;
        double out = side > 0.0D ? side - right : -left - side;
        int height;
        if (out <= 0.0D) {
            // The bed slopes from the middle of the channel up to the water's edge instead of lying flat
            // with a wall at the bank. A flat bed under a river is a square of water cut into the ground:
            // every block of it is the same seven under the surface, so the edge is a cliff and the
            // shallow water a person wades at is nowhere.
            double reach = Math.min(1.0D, Math.abs(side) / Math.max(1.0D, side > 0.0D ? right : left));
            double deep = 1.0D - reach * reach;
            // A branch that shallows to nothing stops being a river before it reaches the water it feeds,
            // so the ford keeps two blocks under it however far into the shallow it has come, and the
            // slope down to it is gentler than the bank's.
            double under = Math.max(BRUINEN_FORD_DEPTH,
                    BRUINEN_BED * deep * (1.0D - shallow * BRUINEN_FORD_SHALLOWING));
            height = (int) Math.round(level - under);
        } else {
            int x = (int) Math.floor(blockX);
            int z = (int) Math.floor(blockZ);
            // The same ribs and gullies the massif's flank has, faded in from the water: a wall whose height
            // is a function of distance alone draws the same contour at every level, and contours two blocks
            // apart are terraces.
            double ribs = (fractal(x, z, CLIMB_SCALE, 23) - 0.5D) * 2.0D * CLIMB_ROUGH
                    * Math.min(1.0D, out / CLIMB_EASE);
            // The same curve the massif gives way with, read from the middle of the channel: one profile
            // for the bank and for the cone means the two never meet in a face where one stops applying.
            double wall = Math.max(level, mouthRise(level, Math.abs(side)) + ribs);
            height = (int) Math.round(Math.min(ground.height(), wall));
        }
        // Only the channel carries the river's own level: the walls stand above it, and the valley floor
        // beside the mouth stands under it, so a floor given this level as its water would be flooded to
        // the height of the river thirty blocks away from it.
        int water = out <= 0.0D ? (int) Math.round(level) : SEA_LEVEL;
        // Only the channel is the river. The ground beside it read as river whenever it stood under the
        // water's level, and in the vale that is every column of the floor: a country of river biome and
        // a bed of sand where the drawing has neither, because the floor stands eight blocks under the
        // city's own water.
        boolean channel = out <= 0.0D && height < level;
        return new Sample(ground.country(), height, channel, false, ground.upland(), water);

    }


    /**
     * The height the ground may stand at a run out from water, given that water's level.
     * <p>
     * The toe is nearly flat, so the water's own bank is a few blocks up the slope and no face is left
     * beside it; the middle carries most of the climb; the last few blocks ease into the crown, so the
     * mountainside meets the massif's flat top without a knee in it. Two grades drawn as straight lines
     * meet in an edge wherever one stops applying - and a river mouth is exactly the place where the
     * ground has to leave the water at one rate and reach the shelf at another.
     */
    private static double mouthRise(double level, double run) {
        double share = Mth.clamp(run / (double) MOUTH_RUN, 0.0D, 1.0D);
        return level + (VALLEY_CROWN - level) * smooth(share);
    }

    /**
     * The massif's own height, given way to the water it stands beside, in blocks.
     * <p>
     * The rock stands at the crown where the city's floor ends - which the build's own walls hide - but the
     * drawn Bruinen runs past the valley's east side at the floor's level, and the branch out of the city
     * meets it there: rock two hundred and forty blocks high beside water at seventy-four is not a valley a
     * river runs through, it is a slot cut in a plateau. So the ground climbs away from any water on one curve,
     * {@link #mouthRise}, and both rivers open the massif into a valley instead of a trench.
     * <p>
     * The nearest water is the branch's own course, measured exactly, or the nearest drawn river read from the
     * run field: the distance to it is the bank's run, and its surface is the level the ground has to come down
     * to. Nothing is done where the column already stands no higher than that.
     */
    private static int giveWay(int blockX, int blockZ, int height) {
        // The course is measured where it runs, and its two ends are water: the city's at the mouth and
        // the Bruinen's at the join, which the walk below reaches by its drawn channel. What is not water
        // is a column beyond an end, measured across the course's extension: closing the massif over the
        // mouth is a wall, and opening it six hundred blocks from the river is a vale behind the city.
        // They are different columns, and only one of them is the river's.
        double run = Double.MAX_VALUE;
        int level = SEA_LEVEL;
        if (BRANCH) {
            // Measured from the middle of the channel rather than from its bank, so the rise starts
            // under the water: the rock has given way before the water's own edge, and the cut leaves
            // no face beside the river for the bank to end on.
            double[] at = project(blockX, blockZ);
            // Only the course's own length is water. Past the mouth the branch has not left the city
            // yet, and past the join the water there is the drawn Bruinen's, which the walk below finds
            // for itself. A column beyond an end was measured across the course's extension instead, and
            // the rock behind the walls came down to the river's level six hundred blocks from any water:
            // a vale gouged into the massif at the back of the city, level with the branch and nowhere
            // near it.
            if (at[5] < 0.5D && at[6] < 0.5D) {
                double offsetX = blockX - courseX(at[0]);
                double offsetZ = blockZ - courseZ(at[0]);
                run = Math.abs(offsetX * -at[4] + offsetZ * at[3]);
                level = bruinenWater(at[0]);
            }
        }
        // The nearest drawn river is read from the run field rather than walked for. The walk sampled eight
        // rays four blocks at a time, and a channel thin enough to run diagonally between two of those steps
        // was missed for whole columns: those columns found no water, kept the massif's crown, and stood as
        // one-column towers seventy to eighty blocks over the bank beside them. The field cannot step over a
        // channel, and its run is continuous, so the contour of the cut is too.
        double drawnRun = riverRun(blockX, blockZ);
        if (drawnRun >= 0.0D && drawnRun < run) {
            int drawnLevel = riverRunLevel(blockX, blockZ);
            if (drawnLevel != Integer.MIN_VALUE) {
                run = drawnRun;
                level = drawnLevel;
            }
        }
        // The course's own distance is exact however far a column stands from it, so the rock can give way
        // to the river the whole way up its bank. A drawn river is only found within the reach above, and
        // that reach is longer than the climb, so a column past it is already at the crown: the cut ends
        // where the climb does rather than in a step.
        if (run >= MOUTH_RUN) {
            return height;
        }
        double limit = mouthRise(level, Math.max(0.0D, run));
        // The cut is a function of how far the column stands from the water, so every contour on it runs
        // parallel to the river and the bench beside it comes out as plates: the bank at the ford showed a
        // mile of them, one block a plate, all following the channel. The ribs the gorge's wall already has
        // break those contours into spurs and hollows, faded in from the water so the foot of the slope is
        // still the water's own edge - and the cut is never taken under the water, or the bench is pocked
        // with pools the river never ran into.
        if (run > 0.0D) {
            double ribs = (fractal((int) Math.floor(blockX), (int) Math.floor(blockZ), CLIMB_SCALE, 23) - 0.5D)
                    * 2.0D * CLIMB_ROUGH * Math.min(1.0D, run / CLIMB_EASE);
            limit = Math.max(level, limit + ribs);
        }
        return limit >= height ? height : (int) Math.round(limit);
    }

    /**
     * Moria's roof, in blocks, and the rectangle of the range it lies under.
     * <p>
     * The halls are not a country of the drawing: the surface over them is the Misty Mountains, which is
     * what the poster draws, and the map has no cell at a depth. So the biome source asks this instead -
     * rock under these columns, below this height - and the surface keeps its own biome and its own ground.
     * The rectangle is the stretch of the range above the Dimrill Dale, west of Lorien's north.
     */
    private static final int MORIA_ROOF = 40;
    private static final int MORIA_X0 = 5120;
    private static final int MORIA_X1 = 6144;
    private static final int MORIA_Z0 = -4096;
    private static final int MORIA_Z1 = -2304;

    static int moriaRoof() {
        return MORIA_ROOF;
    }

    /** Whether a column stands over Moria's halls. */
    static boolean underMoria(int blockX, int blockZ) {
        return blockX >= MORIA_X0 && blockX <= MORIA_X1 && blockZ >= MORIA_Z0 && blockZ <= MORIA_Z1;
    }

    /**
     * The dragon territory, in the north-east. The owner marked the eastern end of Ered Mithrin as
     * its southern edge (the circle covers x 10,700..12,700 by z -7,100..-5,700) and asked for it
     * to run north: this rectangle starts at that edge and reaches the top of the map, 4,000 blocks
     * wide and 4,440 tall - country-sized ground for a dragon's range.
     */
    private static final int DRAGON_WEST = 9600;
    private static final int DRAGON_EAST = 13600;
    private static final int DRAGON_NORTH = -10240;
    private static final int DRAGON_SOUTH = -5800;

    /** Whether a column lies inside the dragon territory. */
    static boolean inDragonTerritory(int blockX, int blockZ) {
        return blockX >= DRAGON_WEST && blockX <= DRAGON_EAST
                && blockZ >= DRAGON_NORTH && blockZ <= DRAGON_SOUTH;
    }

    /**
     * The room the halls are hollowed into: its floor, and the rectangle of it under the range.
     * <p>
     * A rectangle of rock under a mountain is not a place. The biome was given to the rock below the roof
     * and the rock stayed rock, so the halls could only be found on the debug screen at a height a player
     * cannot stand at - which is what a country that is all stone looks like. This is a chamber cut out of
     * that rock: the ground the halls will be built on, and somewhere to stand while they are looked at.
     * It is narrower than the rock the biome covers, so the mountain keeps its feet.
     */
    private static final int MORIA_FLOOR = 14;
    private static final int HALL_X0 = 5376;
    private static final int HALL_X1 = 5888;
    private static final int HALL_Z0 = -3712;
    private static final int HALL_Z1 = -2688;

    static int moriaFloor() {
        return MORIA_FLOOR;
    }

    /** Whether a block is inside the hollowed halls, between their floor and the roof of the rock. */
    public static boolean moriaHalls(int blockX, int y, int blockZ) {
        return y > MORIA_FLOOR && y < MORIA_ROOF
                && blockX >= HALL_X0 && blockX <= HALL_X1 && blockZ >= HALL_Z0 && blockZ <= HALL_Z1;
    }

    /** Whether a cell of the map exists at all, since a search may walk off its edge. */
    static boolean inside(int column, int row) {
        return column >= 0 && column < COLUMNS && row >= 0 && row < ROWS;
    }

    /**
     * How wide the drawn channel is at a column, in blocks.
     * <p>
     * The mask is a drawing, not a distance field, so the bank is found by walking out in blocks until
     * the drawing stops being water; the narrowest of the four walks is across the channel, because along
     * it the water runs on. A river as deep as it is wide is the shape water cuts, and walking in blocks
     * keeps the bed rising a block per block to each bank instead of stepping.
     */
    private static int drawnRiverWidth(double blockX, double blockZ) {
        return ArdaMasks.channelWidth((int) Math.floor(blockX), (int) Math.floor(blockZ));
    }

    /**
     * The country at the middle of one cell, read off the ground rather than off the drawing.
     * <p>
     * {@link #cellCountry} answers what the 48 by 36 grid paints in a cell, and it is the wrong answer
     * for the valley: Imladris is laid over cells the drawing gives to the Trollshaws, so it has no cell
     * of its own and a survey looking for it would be refused every cell in the map. This asks the same
     * column the generator will shape, which is the valley's own answer where the valley is.
     */
    static ArdaMap.Country countryAt(int column, int row) {
        BlockPos centre = centreOf(column, row);
        return sample(centre.getX(), centre.getZ()).country();
    }

    /** The country drawn in one cell, which is the whole of what a survey needs to begin. */
    static ArdaMap.Country cellCountry(int column, int row) {
        return GRID[Mth.clamp(row, 0, ROWS - 1)][Mth.clamp(column, 0, COLUMNS - 1)];
    }

    /**
     * The middle of a country's drawn ground, as a point in the world.
     * <p>
     * The maps put a name in the middle of a country rather than at a corner of it, and the middle of
     * the cells a country was drawn in is the nearest thing this drawing has to that. It is where a
     * landmark the books place is looked for - Weathertop is Amon Sul, a hill in the heart of Eriador -
     * so where the landmark stands stops depending on where in the world the page was taken.
     */
    public static BlockPos anchor(Country country) {
        // The valley is not one of the grid's cells, so it has no middle to average: its own numbers
        // are its middle, and a name the maps put in it is surveyed from there.
        if (country == Country.IMLADRIS) {
            return new BlockPos(VALLEY_X, 0, VALLEY_Z);
        }
        long columns = 0;
        long rows = 0;
        int cells = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                if (GRID[row][column] != country) continue;
                columns += column;
                rows += row;
                cells++;
            }
        }
        // A country the drawing does not contain has no middle; the origin is the honest answer, and
        // the survey's own country test refuses it a moment later.
        if (cells == 0) {
            // A country painted on the patch grid has no cell of its own: its middle is the middle of the
            // patches it was drawn in, read back into blocks at the patch scale.
            long patchColumns = 0;
            long patchRows = 0;
            int count = 0;
            for (Patch patch : PATCHES) {
                if (patch.country() != country) continue;
                patchColumns += patch.fromColumn() + patch.toColumn() + 1;
                patchRows += patch.fromRow() + patch.toRow() + 1;
                count++;
            }
            if (count == 0) return BlockPos.ZERO;
            int size = CELL / PATCHES_PER_CELL;
            return new BlockPos((int) Math.round((patchColumns / (2.0D * count) - ORIGIN_COLUMN * PATCHES_PER_CELL) * size), 0,
                    (int) Math.round((patchRows / (2.0D * count) - ORIGIN_ROW * PATCHES_PER_CELL) * size));
        }
        int column = (int) Math.round((double) columns / cells);
        int row = (int) Math.round((double) rows / cells);
        return new BlockPos((column - ORIGIN_COLUMN) * CELL + CELL / 2, 0,
                (row - ORIGIN_ROW) * CELL + CELL / 2);
    }

    /**
     * The middle of one cell of the drawing, as a point in the world.
     * <p>
     * {@link #anchor} answers where a country is - the middle of all the cells it was drawn in - which
     * is the right answer for a country and the wrong one for a place: three names in a country of six
     * cells all survey from that one point and all come back in the cell it lands in. A name the maps
     * pinpoint asks for its own cell instead, and this is how that cell is named in blocks.
     */
    public static BlockPos centreOf(int column, int row) {
        return new BlockPos((column - ORIGIN_COLUMN) * CELL + CELL / 2, 0,
                (row - ORIGIN_ROW) * CELL + CELL / 2);
    }

    /**
     * The drawn ground at a block coordinate, read off the four cells around it.
     *
     * <p>The height of the rock there is the four cells' heights blended with a smoothstep, so a
     * cell is flat at its own edge and slopes where two countries meet, plus the ground's own
     * roughness. The blend also answers what the water is doing: whether a drawn sea is within reach
     * of the column at all, and - of the land countries the blend reads - which one the ground is
     * most nearly a part of.
     */
    private static Ground groundAt(double mapX, double mapZ, int blockX, int blockZ) {
        int column = Mth.clamp((int) Math.floor(mapX), 0, COLUMNS - 1);
        int row = Mth.clamp((int) Math.floor(mapZ), 0, ROWS - 1);
        double fractionX = Mth.clamp(mapX - Math.floor(mapX), 0.0D, 1.0D);
        double fractionZ = Mth.clamp(mapZ - Math.floor(mapZ), 0.0D, 1.0D);

        Country northWest = GRID[row][column];
        Country northEast = GRID[row][Math.min(column + 1, COLUMNS - 1)];
        Country southWest = GRID[Math.min(row + 1, ROWS - 1)][column];
        Country southEast = GRID[Math.min(row + 1, ROWS - 1)][Math.min(column + 1, COLUMNS - 1)];

        double x = smooth(fractionX);
        double z = smooth(fractionZ);
        double top = northWest.height() + (northEast.height() - northWest.height()) * x;
        double bottom = southWest.height() + (southEast.height() - southWest.height()) * x;
        int drawn = Mth.clamp((int) Math.round(top + (bottom - top) * z), -60, 300);

        // The four cells again, this time for what they cover more than how high they stand: the
        // heaviest land country beside a column is the one its dry ground belongs to.
        Country[] cells = {northWest, northEast, southWest, southEast};
        double[] weights = {(1.0D - x) * (1.0D - z), x * (1.0D - z), (1.0D - x) * z, x * z};
        Country upland = northWest;
        double heaviest = -1.0D;
        boolean seaInReach = false;
        for (int index = 0; index < cells.length; index++) {
            if (!cells[index].land()) {
                seaInReach = true;
            } else if (weights[index] > heaviest) {
                heaviest = weights[index];
                upland = cells[index];
            }
        }

        // Three octaves of the map's own hash noise: enough to break a drawn flat into country
        // without moving the country itself.
        Country cover = patchAt(mapX, mapZ);
        if (cover == null) cover = northWest;
        // The height raster is the map: where it has no land the column is sea, whatever country the poster paints
        // over it. The poster's cells are half a kilometre across and run out over the water - Cardolan's reach
        // forty blocks past the Brandywine's mouth - and read as land they stood the bay at sixty and left a cliff
        // at its edge. The sea's own country carries the water's height and its banded biome, so the column is a bed
        // under open water rather than dry country standing at the waterline.
        int mapped = ArdaMasks.ground(blockX, blockZ);
        if (mapped == ArdaMasks.NO_GROUND) {
            cover = seaCountry(column, row);
        }
        double rough = fractal(blockX, blockZ, 192, 1) + 0.5D * fractal(blockX, blockZ, 96, 2)
                + 0.25D * fractal(blockX, blockZ, 48, 3);
        // The ground is the reference heightmap where it has land, and the sea's own country where it has sea.
        int height = groundHeight(blockX, blockZ, mapped, cover, rough);
        // The shore is read off the ground that is actually there, not off the drawing: the cells are blended
        // over half a cell either side of a border, so a cell drawn at seventy beside a sea drawn at forty
        // crosses the waterline in a band eighty blocks wide - a beach across country that is nowhere near
        // the water. A hole in the drawing (every cell starts as sea) then reads as a coast on all four sides.
        // The raster's own water counts as well as the grid's, because the coast is the raster's and the grid
        // often paints land across it - which is what left a beach only where two drawn cells happened to meet.
        // The band is read off the height the column will stand at, not the height the drawing gave it: a land
        // column at the water's edge is clamped up to the waterline after this, and tested before that clamp the
        // edge stood at nought to six blocks - twenty blocks under it - so the one row a beach is made of was the
        // one row that never qualified and the coast had no sand at all.
        int standing = cover.land() ? Math.max(height, SEA_LEVEL) : height;
        boolean shore = cover.land() && Math.abs(standing - SEA_LEVEL) <= BEACH_HEIGHT
                && (seaInReach || ArdaMasks.nearSea(blockX, blockZ));
        return new Ground(cover, height, drawn, shore, upland);
    }

    /**
     * The ground at a column: the reference heightmap where it has land, the sea's own bed where it has sea.
     * <p>
     * The heightmap is read from the sea's own height up to the crown, and the mountain mask then raises
     * the ground toward the crown by its brightness, pinning its whitest pixels there: the ranges stand
     * where the mask draws them, and a summit is the city's own crown, so drawn rock and built rock reach
     * the same sky. That climb alone is a cone, because the brightness it is read from is blurred - so the
     * ridges are broken by {@link #ragged} before they are answered.
     * <p>
     * A column the map calls sea is a bed under the waterline, read from the sea's own country rather than from the
     * country cell the poster paints over it: the poster's cells are half a kilometre across and run out over the
     * water, and a sea filled in at the land country's height is a dry shelf that ends in a cliff at the coast.
     */
    private static int groundHeight(int blockX, int blockZ, int mapped, Country cover, double rough) {
        int height;
        if (mapped != ArdaMasks.NO_GROUND) {
            height = ragged(blockX, blockZ, ArdaMasks.raise(blockX, blockZ, vale(blockX, blockZ,
                    BLACK_Y + (int) Math.round(mapped / 65535.0D * (WHITE_Y - BLACK_Y))),
                    MASK_GAIN));
        } else {
            // The sea's own height and its own five blocks of relief, not the land country's: read from the poster,
            // a bay the grid still calls Cardolan stood its floor at sixty and held it dry over the waterline.
            int bed = Mth.clamp((int) Math.round(cover.height() + cover.relief() * (rough / 1.75D - 0.5D) * 2.0D),
                    -60, MOUNTAIN_CEILING);
            // A drawn sea is a bed rather than a plate: its floor rolls, and the water over it deepens and shallows.
            if (bed < SEA_LEVEL) {
                bed = Math.min(SEA_LEVEL - 2, bed + seabed(blockX, blockZ));
            }
            // And it shoals toward a coast. The drawing says nothing about the bed, so the open sea's own depth laid
            // to the waterline is a wall at the sand; the shelf is the ceiling on that depth, read off the drawn shore.
            bed = Math.max(bed, shelf(blockX, blockZ));
            // Held under the waterline even where the mountain mask lifts the ground: a drawn sea is water, and a
            // bed the mask raised over it is the dry ocean this reads the poster to avoid.
            height = Math.min(SEA_LEVEL - 1, ragged(blockX, blockZ,
                    ArdaMasks.raise(blockX, blockZ, bed, MASK_GAIN)));
        }
        // Gundabad last of the drawn country, so the valley cuts the drawn rock, its crags and its lean-to at once,
        // and Carn Dum's crag after it: the one mass the drawing has no say in, cutting whatever the valley left.
        // The shelf under the north first, so the crag rises out of the raised ground and not out of the plain.
        return carnDumCrag(blockX, blockZ, carnDumShelf(blockX, blockZ,
                breeHill(blockX, blockZ, gundabadPass(blockX, blockZ, height))));
    }

    /**
     * A lifted column broken into ridge and gully by the map's own noise, so a range has crests and spurs
     * instead of the smooth cone its blurred brightness gradient makes.
     * <p>
     * The noise is folded - one less the absolute value of it, which is what turns a wandering value into a
     * line of sharp crossings - so its crests are ridges rather than dunes, and it is read at two scales: the
     * range's, a hundred blocks across, and the crag's, thirty. The amplitude follows the square of the
     * mask's brightness, so the ground near a range's foot moves barely a block while its flanks break into
     * several; a plain with no rock on it is left exactly as it was drawn.
     */
    private static int ragged(int blockX, int blockZ, int height) {
        double rock = ArdaMasks.rock(blockX, blockZ);
        if (rock <= 0.05D) {
            return height;
        }
        double crest = 1.0D - Math.abs(fractal(blockX, blockZ, 128, 11));
        crest += 0.5D * (1.0D - Math.abs(fractal(blockX, blockZ, 32, 12)));
        double shift = (crest / 1.5D - 0.5D) * CRAG * rock * rock;
        return Mth.clamp(height + (int) Math.round(shift), -60, MOUNTAIN_CEILING);
    }

    /**
     * The country brought down, or up, to meet the valley the city stands in.
     * <p>
     * Past the massif's own foot the heightmap is blended toward the height the city's water sits at, over
     * {@link #VALLEY_VALE} blocks, so the mountain rises out of a vale instead of out of a wall and the river
     * leaving it has ground to run on rather than a slot cut through a plateau. It works either way: where
     * the map is above the city the country comes down to it, and where the city has been raised the
     * country rises to meet it, so a world of either height has a valley that belongs to it.
     */
    private static int vale(double blockX, double blockZ, int height) {
        // No city, no vale: with its ground off, the country is the drawing's and so is every channel in it. This is
        // the one place the vale reaches the water - the drawn channel's own level is read through it - so a river
        // within the vale's reach was still pulled down to the city's floor and climbed back out either side.
        if (!PLANTED) return height;
        double beyond = beyond(blockX, blockZ);
        // Measured from the massif's own foot rather than from the end of its fall. The fall blends the
        // crest away to whatever the ground answers, and the apron stood past it, so the ground the fall
        // landed on was the vale floor: a flat ring beyond the ridge where a mountain the drawing puts at
        // a hundred and sixty stood at seventy-four. The apron begins where the foot does, so the fall has
        // drawn country to land on and the range keeps its height past the crest.
        double share = (beyond - VALLEY_RIM) / (double) VALLEY_VALE;

        if (share >= 1.0D) {
            return height;
        }
        double weight = 1.0D - smooth(Mth.clamp(share, 0.0D, 1.0D));
        // The vale's floor is the city's own floor. It used to be eight blocks above it, which put the
        // country's lowest ground higher than the valley's water: a river could not leave the valley,
        // because the water sitting in the floor was already below everything it had to reach.
        int floor = VALLEY_FLOOR;
        return (int) Math.round(floor * weight + height * (1.0D - weight));
    }

    /**
     * The Gundabad pass: the massif brought down to a floor the gate fits in, with its own plateau over the back
     * of it and its walls at the gate's own edges.
     * <p>
     * The notch is drawn to the build rather than to a country. The ground climbs out of the floor at once, two and
     * a half blocks of height for every block of distance from the footprint (`PASS_STEP`), so the gate's ends are
     * into the rock within about thirty blocks; the climb stops where it meets the country's own drawn surface, and
     * past that the mountain is the drawing's, sloping away the way it always did. Behind the gate there is no rock
     * at the back at all: the gate is the only way into the keep, so thirty-two blocks of level plaza stand behind it
     * for the army that camps there (`PASS_PLAZA`), and the climb starts again past it. The surface carries the map's
     * own folded noise and the crests that wander along the pass, so a stepped slope reads as rock rather than as a
     * staircase. The distance the climb is measured over is the distance from the footprint as a whole - across beside
     * the box, north behind the plaza, south down the pass, and both together at the corners - so the sides and the
     * back are one flank and not two ramps meeting in a crease. South of the gate the pass opens - the floor widens from
     * the gate's hundred and sixty to seven hundred and sixty over four hundred blocks, and the walls ease from a
     * cliff into a hillside - so what is behind the gate is a courtyard the hold can stand in, and what is beside
     * it is the mountain it was cut out of.
     * <p>
     * The floor falls as it goes south, from the gate's own hundred and eighty-seven to a hundred and seventy-six
     * at the mouth, where the drawn ground is already that low: the pass drains away from the fortress and joins
     * the Hithaeglir without a seam.
     */
    private static int gundabadPass(int blockX, int blockZ, int height) {
        int east = PASS_X + PASS_MOUTH_HALF + PASS_SIDE_RUN;
        int west = PASS_X - PASS_MOUTH_HALF - PASS_SIDE_RUN;
        if (blockX < west || blockX > east || blockZ < PASS_HEAD_Z - PASS_BACK_REACH
                || blockZ > PASS_MOUTH_Z + PASS_MOUTH_RUN) {
            return height;
        }
        double along = blockZ - PASS_HEAD_Z;
        double length = PASS_MOUTH_Z - PASS_HEAD_Z;
        double span = Mth.clamp(along / length, 0.0D, 1.0D);

        // How open the pass is at this depth: closed at the gate, a courtyard beyond it.
        double opened = smooth(Mth.clamp((along - PASS_GATE_KEEP) / (double) PASS_GATE_EASE, 0.0D, 1.0D));
        double half = PASS_HEAD_HALF + (PASS_MOUTH_HALF - PASS_HEAD_HALF) * opened;
        // The walls' foot beside the gate is the height of its wings, coming down to the floor as the pass opens.
        // The floor rolls only past the gate: under the build it is level to the block, because a floor course
        // that a roll has lifted off the ground by one is a gap under the whole gate.
        double roll = (fractal(blockX, blockZ, PASS_ROLL_SCALE, 23) - 0.5D) * 2.0D * PASS_ROLL
                * Mth.clamp((along - PASS_GATE_KEEP) / 120.0D, 0.0D, 1.0D);
        double floor = PASS_HEAD_FLOOR + (PASS_MOUTH_FLOOR - PASS_HEAD_FLOOR) * span + roll;

        double across = Math.abs(blockX - PASS_X) - half;
        double behind = -along;
        // The mountain's foot starts inboard of the footprint on both sides - thirty-nine blocks on the west, twenty-four
        // on the east - so the ground runs down into the box instead of stopping at its edge, and the gate is placed
        // into the mountain. The foot is the floor, 187, where the climb begins; that is just inside the box now, and
        // the cells the build writes are the ones that carry the floor the rest of the way.
        double shift = blockX < PASS_X ? PASS_FOOT_WEST : PASS_FOOT_EAST;
        double outX = Math.max(0.0D, across + shift);
        double outZ = Math.max(0.0D, behind - PASS_PLAZA);
        double out = Math.sqrt(outX * outX + outZ * outZ);
        if (out <= 0.0D) {
            if (behind > 0.0D && behind <= PASS_PLAZA) {
                // The plaza behind the gate: level to the block, because an army stands on it.
                return (int) Math.round(floor);
            }
            // Inside the pass and clear of both feet: the floor, and only the mouth eases it back into the open ground.
            return blend(floor, height, (along - length) / PASS_MOUTH_RUN);
        }
        // The foot stands highest beside the build's own depth and comes back down to the floor along the courtyard,
        // which is why the lift fades out south of the box.
        double alongWeight = 1.0D - smooth(Mth.clamp((along - length) / 32.0D, 0.0D, 1.0D));
        double lift = PASS_SINK * (outX / (outX + outZ)) * alongWeight;
        double shaped = Math.min(height, floor + lift + out * PASS_STEP);
        // And broken by the map's own folded noise the way a range is, fading in off the build's own edge so the
        // gate still meets the ground exactly where it stands.
        double bite = smooth(Mth.clamp((out - 1.0D) / 8.0D, 0.0D, 1.0D));
        double crag = 1.0D - Math.abs(fractal(blockX, blockZ, PASS_CRAG_SCALE, 37));
        crag += 0.5D * (1.0D - Math.abs(fractal(blockX, blockZ, 11, 41)));
        double spur = (1.0D - Math.abs(fractal(blockX, blockZ, PASS_SPUR_SCALE, 19))) - 0.5D;
        shaped += ((crag / 1.5D - 0.5D) * 2.0D * PASS_CRAG + spur * 2.0D * PASS_SPUR) * bite;
        // Inside the footprint the ground never stands above the build's own top: the build's cells are what carry its
        // roof, and a rock left above them would survive the placing and sit on the parapet. Outside the footprint the
        // mountain is free to stand over the roof, which is the point of it.
        if (across <= 0.0D) {
            shaped = Math.min(shaped, PASS_EDGE_TOP);
        }
        return (int) Math.round(shaped);
    }

    /** The ground between a floor the pass has shaped and the country's own, by how far the shaping has run. */
    private static int blend(double inner, int height, double share) {
        if (share >= 1.0D) {
            return height;
        }
        double weight = 1.0D - smooth(Mth.clamp(share, 0.0D, 1.0D));
        return (int) Math.round(inner * weight + height * (1.0D - weight));
    }

    /** The drawn ground at a column, before it is turned into a {@link Sample}. */
    private record Ground(Country country, int height, int drawn, boolean shore, Country upland) {
    }

    private static double smooth(double value) {
        return value * value * (3.0D - 2.0D * value);
    }

    /** The warp for one axis, read from the climate sampler's own noise. */
    private static double warp(DensityFunction noise, int blockX, int blockZ, double scale) {
        return noise.compute(new DensityFunction.SinglePointContext(blockX, 0, blockZ)) * WARP * scale;
    }

    /** Value noise in [0, 1] at a block position, on a lattice of the given size. */
    private static double fractal(int blockX, int blockZ, int size, int salt) {
        int cellX = Math.floorDiv(blockX, size);
        int cellZ = Math.floorDiv(blockZ, size);
        double fractionX = smooth(Math.floorMod(blockX, size) / (double) size);
        double fractionZ = smooth(Math.floorMod(blockZ, size) / (double) size);

        double northWest = hash(cellX, cellZ, salt);
        double northEast = hash(cellX + 1, cellZ, salt);
        double southWest = hash(cellX, cellZ + 1, salt);
        double southEast = hash(cellX + 1, cellZ + 1, salt);

        double north = northWest + (northEast - northWest) * fractionX;
        double south = southWest + (southEast - southWest) * fractionX;
        return north + (south - north) * fractionZ;
    }

    private static double hash(int x, int z, int salt) {
        long value = x * 374761393L + z * 668265263L + salt * 1442695040888963407L;
        value = (value ^ (value >> 13)) * 1274126177L;
        value ^= value >> 16;
        return (value & 0xFFFFFFL) / (double) 0xFFFFFFL;
    }

    // ---------------------------------------------------------------------------------------------
    // The drawing itself.
    // ---------------------------------------------------------------------------------------------

    /**
     * Paints the map. The world begins as open sea and the land is laid over it in the order the
     * maps draw it: the north first, then the western seaboard, the Misty Mountains and their
     * neighbours, Rhovanion and Mirkwood, and last the south - the Mark, the white wall, Gondor,
     * Mordor and Harad. The seas that cut into the land come after the land they cut into, and the
     * sea's own biome is banded by latitude once everything else is down.
     */
    private static Country[][] draw() {
        Country[][] map = new Country[ROWS][COLUMNS];
        for (Country[] row : map) {
            java.util.Arrays.fill(row, Country.TEMPERATE_SEA);
        }

        // The far north, and the empty coast between Lindon and the Grey Mountains.
        fill(map, Country.FORODWAITH, 4, 0, 47, 1);
        fill(map, Country.FORODWAITH, 2, 2, 47, 4);
        fill(map, Country.FORODWAITH, 6, 2, 16, 5);

        // The western seaboard: Lindon behind Ered Luin, and the range itself running north to
        // south, which is what makes the north-west a wall rather than a shore.
        fill(map, Country.LINDON, 1, 5, 2, 18);
        fill(map, Country.BLUE_MOUNTAINS, 3, 4, 5, 21);
        fill(map, Country.ERIADOR, 6, 6, 16, 18);

        // Forochel, whose Ice Bay is the north-west coast the maps draw above Lindon. It takes the
        // northern end of the seaboard and the north end of Ered Luin, leaving the range running
        // from the slopes south to the Gulf, which is what makes the coast a shore there and a wall
        // further down. Its slopes are the ground between the snowfield and the mountains behind.
        fill(map, Country.FOROCHEL, 1, 4, 3, 8);
        fill(map, Country.FOROCHEL_SLOPES, 4, 4, 6, 8);

        // The cold north-west: Angmar and the Ettenmoors above Rhudaur, all the barrow country.
        fill(map, Country.ANGMAR, 17, 4, 21, 7);
        fill(map, Country.RHUDAUR, 15, 8, 19, 12);

        // The Shire, the Old Forest and the Barrow Downs, with Bree-land east of them, and the
        // wild hills - Cardolan, Minhiriath, Enedwaith and Dunland - south of that. Their cells are the
        // reference's, read off a grid drawn over it: the Shire's farmland west of the Brandywine with
        // Hobbiton and Michel Delving standing in it, the wood over the river from Bucklebury, and the
        // barrows east of the wood and south of Bree. They were filled 3,000 blocks south of this until
        // that overlay showed the reference has no Shire there.
        fill(map, Country.SHIRE, 8, 12, 12, 15);
        fill(map, Country.ERIADOR, 12, 17, 16, 21);
        // The ground the Shire stood on before the reference check - the Brandywine's mouth and the coast south of
        // Eryn Vorn - is land in the reference, so Eriador keeps it: left unfilled it would read as open sea where a
        // fill used to be, a hole in the coast the drawing never had.
        fill(map, Country.ERIADOR, 8, 19, 11, 21);
        fill(map, Country.OLD_FOREST, 13, 13, 13, 14);
        fill(map, Country.DUNLAND, 12, 23, 20, 26);
        fill(map, Country.DUNLAND, 20, 23, 23, 25);
        // The Downs stand east of the wood and south of Bree, on the barrow country's own cells. The
        // fill stays after Dunland's, as it was when both of Dunland's reached back over the two cells
        // the Downs stood on and painted first the barrows had no cells left at all - a country with a
        // biome, a structure and a name, and nowhere in the world to be. Moved north of the hills, the
        // order costs nothing and a later reach cannot hide them again.
        fill(map, Country.BARROW_DOWNS, 14, 14, 14, 15);

        // The Misty Mountains, the greatest wall of the west, from Mount Gundabad to the Gap of
        // Rohan; Eregion and the Trollshaws on their western side and Lorien, Rivendell and the
        // Vales on the eastern one.
        line(map, Country.HITHAEGLIR, 2, new double[]{20.5, 21.0, 21.0, 22.0, 22.5},
                new double[]{3.0, 7.0, 11.0, 15.0, 19.0});
        // Mount Gundabad is a country of its own rather than more of the range: the three-peaked massif
        // where the Misty Mountains meet Angmar's mountains, painted after the line so it takes the drawn
        // range's own cells instead of standing beside it. Two columns and two rows is the massif and the
        // shoulders under its peaks - x 5,120 to 6,143 and z -7,680 to -6,145 - which is the ground north
        // of the Ettenmoors and east of Angmar that the maps give the mountain.
        fill(map, Country.GUNDABAD, 20, 5, 21, 6);
        // The Trollshaws take the northern end of the country drawn as Firien - the ground under
        // Rhudaur and against the mountains - leaving Eregion and the holly country south of it.
        // Firien is painted round them rather than over them: a fill that started at row 12 covered
        // the three rows the Trollshaws had just taken, so the country ended up with no cells at all
        // and every place the books put in it had nowhere to be surveyed. The mountains are drawn
        // before either, so a Trollshaw column that is really mountainside keeps its rock.
        // The hills run from Rhudaur's edge down to the mountains' feet: three cells wide and five
        // deep, which is the room chapter one needs rather than the two-by-three the maps' scale would
        // give them anyway - the valley, Elladan's camp, Barachen's fire, the rider's ruin, the camp
        // the errands pitch and the three crags the stone asks in each want ground of their own.
        fill(map, Country.FIRIEN, 18, 17, 19, 18);
        // The westernmost of the hills' three cells was never filled: the hills are three cells wide, and the
        // fill was narrowed to two to keep off the Trollshaws' rows, which left the map's default sea standing
        // inside Eriador's eastern edge - a two-cell hole between the Midgewater and the valley, with ground
        // drawn at seventy on one side of it and nothing but the drawing's bed under the hole itself.
        fill(map, Country.FIRIEN, 17, 17, 17, 18);
        // And the same hole at the hills' southern end, where they meet the mountains.
        fill(map, Country.FIRIEN, 20, 19, 20, 19);
        fill(map, Country.TROLLSHAWS, 17, 12, 19, 16);
        // Lorien is the shelf between the range and the Anduin, and the shelf is one cell wide. The drawn ground on
        // column 24 across these rows is 178 to 214; column 23 beside it is the crest at 263 to 282, and the river's
        // own valley is columns 25 and 26 at 141 to 161. Painted at column 21 the wood stood inside the range, and
        // painted across 23 and 24 it stood on the crest - the same mistake a cell to the west. One column, on the
        // ground that is actually a shelf, is the tightest the drawing can be read.
        fill(map, Country.LORINAND, 24, 15, 24, 18);
        fill(map, Country.GLADDEN, 25, 6, 26, 20);
        fill(map, Country.FANGORN, 24, 19, 26, 21);

        // Mirkwood, with the East Bight cut into its eastern side and Dol Guldur at its southern
        // corner, and the Wild Wood laid below it between the Anduin and the Brown Lands.
        fill(map, Country.MIRKWOOD, 27, 5, 33, 18);
        fill(map, Country.GLADDEN, 31, 11, 33, 15);
        fill(map, Country.MIRKWOOD_SPOOKY, 30, 16, 32, 18);
        fill(map, Country.RHUN, 34, 5, 39, 20);
        fill(map, Country.WILD_WOOD, 28, 19, 35, 22);
        fill(map, Country.WILD_WOOD, 27, 16, 29, 18);

        // The north-east: Ered Mithrin, the Iron Hills, Erebor and the Long Lake, and Rhun's plains
        // falling away to the far east of the map.
        fill(map, Country.ERED_MITHRIN, 24, 5, 33, 6);
        fill(map, Country.IRON_HILLS, 35, 6, 41, 7);
        fill(map, Country.IRON_HILLS, 35, 11, 36, 12);
        fill(map, Country.RHUN, 40, 5, 43, 22);
        // The empty east: canon leaves the land beyond Rhun unpeopled, and the maps draw it as waste. It
        // was painted as the Haradwaith's desert, which put dunes along the northern cold-lands as well;
        // it is its own country now, and still nobody lives there.
        fill(map, Country.EASTERN_WASTE, 44, 4, 47, 35);

        // The Mark, the white wall across the middle of the south, and Gondor below it.
        fill(map, Country.ROHAN, 23, 20, 29, 24);
        fill(map, Country.GONDOR, 16, 27, 30, 30);
        // The White Mountains sit on their crest. Read against the drawing they had been a row north of their
        // rock: rows 25 and 26 are the foothills, and rows 27 and 28 are the range - their middles run 82 to 267 at
        // row 27 and 58 to 268 at row 28, the highest ground of the corridor. The audit said so plainly: four
        // Gondor cells at row 28 stood 36 to 69 blocks over the mountains beside them, and two more were close
        // behind, which is a range drawn north of its rock. It moves onto rows 27 and 28 and gives row 26 back to
        // the ground below it: Rohan east of column 23, Gondor west of it, where the drawn shelf above the Bay of
        // Belfalas has no land country under it and would open as a sea hole. Row 27 keeps column 15, the last land
        // before the bay; row 28 stops at 16, because column 15 there is drawn at 125 and painted sea. It stops at
        // column 29 because Ithilien and the Ash Mountains paint over 30 to 34 and always have.
        fill(map, Country.WHITE_MOUNTAINS, 15, 27, 29, 27);
        fill(map, Country.WHITE_MOUNTAINS, 16, 28, 29, 28);
        fill(map, Country.ROHAN, 23, 25, 29, 26);
        fill(map, Country.GONDOR, 11, 25, 22, 26);

        // The Dead Marshes, the Brown Lands and the Dagorlad, north of Mordor's wall.
        fill(map, Country.MARSHES, 27, 22, 28, 24);
        fill(map, Country.DAGORLAD, 30, 23, 34, 25);
        fill(map, Country.DAGORLAD, 31, 21, 36, 22);
        // The Dead Marshes lie between the Emyn Muil and the Dagorlad, east of the Wetwang, and the
        // Midgewater is the fen east of Bree on the East Road. Both hold water of their own, so they are
        // painted after the countries round them rather than under them.
        fill(map, Country.DEAD_MARSHES, 29, 22, 30, 24);
        fill(map, Country.MARSHES, 13, 18, 14, 18);

        // Mordor: Gorgoroth inside its ring, Nurn and the Sea of Nurnen below it, and the ring
        // itself - Ered Lithui across the north and Ephel Duth down the west.
        fill(map, Country.ASH_MOUNTAINS, 34, 21, 45, 23);
        fill(map, Country.ASH_MOUNTAINS, 34, 24, 36, 28);
        fill(map, Country.MORDOR, 37, 24, 44, 26);
        fill(map, Country.NURN, 37, 27, 43, 29);

        // Ithilien, between the Anduin and Mordor's western wall, and the Haradwaith: Umbar on the
        // coast, South Gondor above it and the lands of the south to the map's edge.
        fill(map, Country.ITHILIEN, 30, 25, 33, 29);
        fill(map, Country.HARAD, 22, 31, 47, 35);
        fill(map, Country.HARAD, 26, 30, 33, 31);
        fill(map, Country.HARAD, 34, 31, 43, 33);

        // The rest of the poster: Dale on the Long Lake below Erebor, Eregion between the Trollshaws and
        // the mountains, the Ettenmoors above Rhudaur, Eryn Vorn on the western cape, the Brown Lands and
        // the Emyn Muil north and west of the Dagorlad, Belfalas on the southern coast, and Khand east of
        // Mordor's wall. Each is its own ground and its own biome, so a place can be asked for by country.
        fill(map, Country.DALE, 34, 5, 36, 7);
        fill(map, Country.EREGION, 17, 15, 20, 16);
        fill(map, Country.ETTENMOORS, 16, 7, 18, 9);
        fill(map, Country.ERYN_VORN, 5, 19, 7, 21);
        fill(map, Country.BROWN_LANDS, 31, 21, 33, 22);
        // Emyn Muil is the rock north of the marsh. Drawn over rows 23-24 it took the Dead Marshes'
        // whole rectangle with it - the two fills were the same cells - and the marsh generated as Emyn
        // Muil from edge to edge. The row north of the marsh is all of Emyn Muil this map can hold.
        fill(map, Country.EMYN_MUIL, 29, 22, 30, 22);
        fill(map, Country.BELFALAS, 22, 31, 27, 33);
        fill(map, Country.KHAND, 43, 28, 46, 31);

        // The Sea of Rhun's eastern shore is Rhun's own, and it is painted last of all because it is the
        // one country whose cells were taken from it: the waste's fill runs the whole eastern edge of the
        // map, and a shore painted before it ended up as waste on three sides of the water. The sea itself
        // is at columns 41-46 and rows 17-22, so the shore is the columns east of Rhun's own fill and the
        // row north of the sea's.
        fill(map, Country.RHUN, 44, 16, 46, 22);

        // The cells the poster draws as land but no fill reaches. The grid begins as open sea, so every gap in
        // the fills is a bay of it: these are the cells closed in on every side by land, each taking the country
        // it is surrounded by. Filling one uncovers the next, so the list is what the rule settles on, not what
        // one sweep found. A bay the maps do draw stays, because it reaches water the drawing has open.
        //
        fill(map, Country.FORODWAITH, 3, 1, 3, 1);
        fill(map, Country.HITHAEGLIR, 23, 5, 23, 5);
        fill(map, Country.HITHAEGLIR, 23, 6, 23, 6);
        fill(map, Country.HITHAEGLIR, 23, 7, 23, 7);
        fill(map, Country.HITHAEGLIR, 23, 8, 23, 8);
        fill(map, Country.HITHAEGLIR, 23, 9, 23, 9);
        fill(map, Country.HITHAEGLIR, 23, 10, 23, 10);
        fill(map, Country.HITHAEGLIR, 23, 11, 23, 11);
        fill(map, Country.HITHAEGLIR, 23, 12, 23, 12);
        // Column 24 on rows 7 to 14 was a gap this pass closed with the Anduin's vale, and it is the highest ground
        // in the whole corridor: the cells read 284, 213, 274, 268, 289, 256, 276 and 245 blocks at their middles,
        // against 161 to 258 at column 25 and 143 to 265 at 26 where the river runs. A vale four hundred blocks
        // under the rock beside it is a wood on a summit, so the eight cells are the range's and the vale keeps the
        // two columns east of them.
        fill(map, Country.HITHAEGLIR, 24, 7, 24, 14);
        // And the range's western foot, given back to the countries that own that ground. Column 19 reads 114 to 140
        // across rows 7 to 11 - the lowest band of the corridor - while the rock stands at columns 20 to 24, so the
        // mountain was painted one cell west of itself on this side too. The Ettenmoors take rows 7 to 9 and Rhudaur
        // 10 and 11; row 12 is already the Trollshaws', which is why it is not in the list. The range keeps five
        // cells on its crest rather than six across the slope.
        fill(map, Country.ETTENMOORS, 19, 7, 19, 9);
        fill(map, Country.RHUDAUR, 19, 10, 19, 11);
        // And the same foot further south, at Lorien's latitude. Column 20 on rows 17 and 18 is drawn 136 to 199 and
        // 109 to 212 - nothing over 200 in the first and an eighth of the second - while the rock stands at column 21,
        // where 88 and 78 per cent of the blocks are over 200. Firien already holds the foot below them, at row 19.
        // Column 23 on row 18 is *not* in this list although its middle reads 157: seven tenths of the cell is over
        // 200 at a mean of 213, which is the range's southern crest and not a slope.
        fill(map, Country.FIRIEN, 20, 17, 20, 18);
        // The Grey Mountains are painted a row north of their rock. Row 7 across columns 25 to 32 reads 245 to 276
        // with every one of its samples over 200, while the range's own row 6 is 197 to 246 and its row 5 145 to 201 -
        // so the crest sat in the Anduin's vale and in Mirkwood, and the mountain stood on its own northern shoulder.
        // The reading is the one the Misty Mountains were given: the highest cells are the range's. Columns 24 (already
        // Hithlaegir) and 33 (206 at half its samples) are left as they are, the first because it is the Misty's own
        // northern end and the second because half a cell is not a crest.
        fill(map, Country.ERED_MITHRIN, 25, 7, 32, 7);
        // The Blue Mountains' ridge stands at column 6, not at the range's eastern column 5: 234 blocks at row 16
        // with every sample over 200, against 205 for the cell beside it. One cell, on the rock, and the rest of the
        // seaboard keeps its own ground - column 5 at 190 to 205 is the range's true east face and stays.
        fill(map, Country.BLUE_MOUNTAINS, 6, 16, 6, 16);
        // The Ash Mountains' western wall reaches a column further east than its cells: column 37 on rows 27 and 28
        // reads 243 and 244 with 94 per cent over 200, against 217 and 203 at column 36, so the wall's crest was being
        // grown as Nurn. Column 38 (207 and 197, half over) is left to Nurn.
        fill(map, Country.ASH_MOUNTAINS, 37, 27, 37, 28);
        fill(map, Country.LINDON, 2, 19, 2, 19);
        fill(map, Country.ERIADOR, 17, 19, 17, 19);
        fill(map, Country.WILD_WOOD, 27, 19, 27, 19);
        fill(map, Country.ROHAN, 21, 21, 22, 21);
        // The mouth's north bank, where the old wood stood: Eriador runs to the water rather than the sea showing.
        fill(map, Country.ERIADOR, 11, 22, 15, 22);
        fill(map, Country.DUNLAND, 16, 22, 17, 22);
        fill(map, Country.DUNLAND, 20, 22, 21, 22);
        fill(map, Country.ROHAN, 22, 22, 22, 22);
        fill(map, Country.WHITE_MOUNTAINS, 15, 27, 15, 27);
        fill(map, Country.ITHILIEN, 34, 29, 34, 29);
        fill(map, Country.ASH_MOUNTAINS, 35, 29, 35, 29);
        fill(map, Country.NURN, 36, 29, 36, 29);
        fill(map, Country.HARAD, 34, 30, 37, 30);
        fill(map, Country.NURN, 38, 30, 41, 30);
        fill(map, Country.KHAND, 42, 30, 42, 30);
        fill(map, Country.GONDOR, 21, 31, 21, 31);

        // The countries the poster names that no fill had reached. Each had a biome, a name and a height and
        // nowhere in the world to be: Cardolan's hills between the Barrow Downs and the Greyflood (the cells the
        // last sweep had given to Eriador), Minhiriath's coast below the Shire, Enedwaith between it and the White
        // Mountains' western end, Dorwinion on the north-western shore of the Sea of Rhun, and Umbar on the coast
        // below Belfalas.
        fill(map, Country.CARDOLAN, 13, 22, 15, 22);
        fill(map, Country.MINHIRIATH, 5, 22, 10, 22);
        fill(map, Country.MINHIRIATH, 5, 23, 11, 23);
        fill(map, Country.ENEDWAITH, 7, 24, 10, 25);
        fill(map, Country.DORWINION, 38, 16, 40, 17);
        fill(map, Country.UMBAR, 22, 34, 24, 35);
        // Which uncovered a few more cells, taken the same way as the pass above.
        fill(map, Country.MINHIRIATH, 4, 22, 4, 22);
        fill(map, Country.MINHIRIATH, 6, 24, 6, 24);
        fill(map, Country.WHITE_MOUNTAINS, 11, 24, 11, 24);

        bandSeas(map);
        return map;
    }

    /**
     * The sea's biome by latitude: the farther from the map's middle, the colder or hotter the
     * water. The bands are drawn on the map's own rows, so the north Atlantic beside Forodwaith is
     * frozen ocean and the water off the Haradwaith coast is warm.
     */
    private static final int FROZEN_ROWS = 8;
    private static final int WARM_ROWS = 27;

    private static void bandSeas(Country[][] map) {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                if (map[row][column] == Country.TEMPERATE_SEA) {
                    map[row][column] = seaCountry(column, row);
                }
            }
        }
    }

    /**
     * The sea a cell belongs to, by the map's own rows: frozen at the northern edge and warm at the southern.
     * <p>
     * Read by {@link #bandSeas} for every sea cell of the grid and by {@link #groundAt} for every column the height
     * raster draws as sea, so water the poster paints land over is ocean of the same band as the water beside it - a
     * bay inside Cardolan reads temperate rather than the land country's own biome.
     */
    private static Country seaCountry(int column, int row) {
        if (row <= FROZEN_ROWS) {
            return Country.FROZEN_SEA;
        }
        if (row >= WARM_ROWS && !inlandSea(column, row)) {
            return Country.WARM_SEA;
        }
        return Country.TEMPERATE_SEA;
    }

    /** The Sea of Rhun and the Sea of Nurnen lie inland, so they are not banded by latitude. */
    private static boolean inlandSea(int column, int row) {
        return (column >= 39 && column <= 43 && row >= 11 && row <= 16)
                || (column >= 38 && column <= 42 && row >= 26 && row <= 29);
    }

    private static void fill(Country[][] map, Country country, int fromColumn, int fromRow, int toColumn, int toRow) {
        for (int row = Math.max(0, fromRow); row <= Math.min(ROWS - 1, toRow); row++) {
            for (int column = Math.max(0, fromColumn); column <= Math.min(COLUMNS - 1, toColumn); column++) {
                map[row][column] = country;
            }
        }
    }

    /** Paints a country along a line of cells, wide enough to be a range rather than a thread. */
    private static void line(Country[][] map, Country country, int halfWidth, double[] columns, double[] rows) {
        for (int row = 0; row < ROWS; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                if (distanceTo(column + 0.5D, row + 0.5D, columns, rows) <= halfWidth) {
                    map[row][column] = country;
                }
            }
        }
    }

    private static double distanceTo(double column, double row, double[] columns, double[] rows) {
        double closest = Double.MAX_VALUE;
        for (int point = 0; point < columns.length - 1; point++) {
            double dx = columns[point + 1] - columns[point];
            double dz = rows[point + 1] - rows[point];
            double lengthSquared = dx * dx + dz * dz;
            double along = lengthSquared == 0.0D ? 0.0D
                    : Mth.clamp(((column - columns[point]) * dx + (row - rows[point]) * dz) / lengthSquared, 0.0D, 1.0D);
            double offsetX = column - (columns[point] + along * dx);
            double offsetZ = row - (rows[point] + along * dz);
            closest = Math.min(closest, Math.sqrt(offsetX * offsetX + offsetZ * offsetZ));
        }
        return closest;
    }
}
