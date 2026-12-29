package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.world.registration.ArdaMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ground that was walked before it was named: the block a location stands on, chosen in a world whose
 * hills have already been made rather than computed from the drawing.
 * <p>
 * Everything else in this package places ground by asking the map: a country's middle, a cell's
 * middle, then the nearest column inside that search that will take a footprint. That is an answer to
 * "somewhere in this part of the country", and it is the right answer for a world nobody has looked
 * at yet. It is not an answer to "here": a scout who has flown the country, found the gap between the
 * crags and the dry bench above the water, and written the numbers down has already done the work the
 * survey was approximating, and the survey should not be asked to guess it back.
 * <p>
 * So a pin is a location written down twice. Once in the <em>world</em>, by {@code /tmpin}: somebody
 * standing on the spot says this is where the camp goes, and the placement paths obey it for that
 * world from then on. Once in {@link #SOURCE}, for every world: a pin scouted once and worth keeping
 * goes in the table in this file, so the same camp stands in the same place in a world nobody has
 * walked. The command prints that line, so pinning is a copy rather than a transcription.
 * <p>
 * The table is read before the drawing is, by both of the things that place ground - {@link Places}
 * for a name, {@link Sites} for a building - so a pinned location is exact, and the survey is left to
 * the laying out of the footprint, which still has to sit on ground the world actually made.
 * <p>
 * A pin is also what lets a name stand where the drawing paints nothing: the valley is the case that
 * matters, since no column of the map is sampled as IMLADRIS while the city is only planned. Pinned by
 * hand, it is ground like any other, and the pages that need it stop waiting on a drawing that has not
 * caught up.
 * <p>
 * The y is the surface the scout stood on. It is not used to seat a building - the laying measures the
 * ground under the footprint and seats on that - so a y a block or two out is not an error, only a
 * note of where the scout was standing.
 */
public final class Pins extends SavedData {
    private static final String SAVE_DATA_NAME = "pins";

    /**
     * The pins that hold for every world, keyed by whatever the code asks with: a place's id as the
     * catalogue writes it ({@code "rivendell"}, {@code "thorenhad"}), or a structure's template id as
     * a page names it ({@code "tolkienmobs:key_structures/barachans_camp"}).
     * <p>
     * Empty is the normal state and a working one: a location with no pin is surveyed from the drawing
     * exactly as it was before any of this existed, so the campaign can be walked with an empty table.
     * Lines added here are printed by {@code /tmpin}, which is the intended way to get them.
     * <p>
     * A pin that stands on the country was re-read against the drawing on 24 November 2026, when black moved to y 0,
     * white to 318 and water to 25: its y is the ground of its own column, one over it where a body or a name stands
     * there, so a {@code /tmtp} arrives on the surface rather than inside it. That took the Shire's camp pins up by a
     * stone's throw, forty-two at Barachen's fire, and the High Pass's camp down by forty-four. A pin inside a build
     * - the village's own marks, the halls laid on their pins - keeps its offset from that build instead, and a pin
     * underground keeps the y it was cut at.
     */
    private static final Map<String, BlockPos> SOURCE = new LinkedHashMap<>(Map.ofEntries(
            // Rivendell, sited by the owner on 3 December 2026 and re-anchored the same day: 6587, 142, -3736 is the
            // block the new cut's low corner goes on, chosen so the middle of the build's front face - the west wall,
            // where the river's mouth is - stands on the water he read at 6587, 158, -3544. The front is the side the
            // drawn river comes from, and the point of it is distance: the fork at 6456, -3570 is 131 blocks west of
            // the wall, so the split can be moved and graded without touching the build. Floor 142 puts the 177-course
            // cut's crown at 318, the highest he allowed, and its front lake at 144. The city stands x 6587..7130,
            // z -3736..-3353.
            Map.entry("rivendell", new BlockPos(6587, 142, -3736)),
            // The Shire's village, raised at the pond the owner marked on 26 November 2026: the cut is planted at its low
            // corner, 866, 70, -2917, and this is the same gate in the cut that -463, 44, -124 was in the village walked
            // in Progress Check 3 - the corner plus 237 east, 11 up and 388 south, which is the block the cut leaves
            // from. A pin is where the name stands rather than where the cut starts, so the corner is not the gate and
            // the corner is not the pin: /tmtp should put a traveller inside the village, not on its wall. A world that
            // already holds the old village keeps its own saved pin, so nothing moves under it.
            Map.entry("hobbiton", new BlockPos(1103, 81, -2529)),
            // Bree, walked in the same world: the town's own arrival point at the head of the hall's front line, one
            // over the ground the hall's markers were set in - the cut's corner 35 east, 6 up and 225 south of it.
            // The town moved onto the drawing's own Bree on 29 November 2026, so this is that block carried with
            // it: 2,065, 125, -3,376.
            Map.entry("bree", new BlockPos(2065, 101, -3376)),
            // Weathertop, walked and named by the owner on 30 November 2026: /tmplace set the name at 3241, 146, -2813,
            // and that is the block the world's own places.dat holds as its centre (radius unset). The name is pinned
            // there, and the hilltop is raised on the same ground: the cut is 121 by 121 by 40, and Sites lays a pinned
            // building from its north-west corner, so the corner that puts the hill's middle on the named block is 60
            // west and 60 north of it - 3181, 146, -2873. The y is the surface the owner stood on; the laying measures
            // the ground under the footprint and seats it, so a course either way is a note rather than an error. A
            // world that walked its own weathertop keeps its own pin, so this seats the ones nobody has placed. The
            // build pin is also what has the world raise it: Sites walks every source pin that names a template.
            Map.entry("weathertop", new BlockPos(3241, 146, -2813)),
            Map.entry(Sites.WEATHERTOP, new BlockPos(3181, 146, -2873)),
            // The Small Medieval Village, moved on the owner's own word of 2 December 2026: 32 blocks west, 16 south
            // and a course of ground lower than the corner he first gave, and then another 24 west once he had seen it
            // rise and dressed. The cut is planted at 3,391, 136, -2,807, and being 143 by 104 it stands x 3,391..3,533
            // by z -2,807..-2,704. The y is the surface the owner first named; the laying measures the ground under the
            // footprint and seats the town on that, so a course either way is a note rather than an error - the twelve
            // blocks he asked for are the new ground's answer, not the pin's. This one line is the whole of the move.
            Map.entry(Sites.MEDIEVAL_VILLAGE, new BlockPos(3391, 136, -2807)),
            // The village's name, at the middle of its footprint - 71 east and 51 south of the corner - which is where
            // the town's banner is drawn and a board's distance is measured. The name is the one the books give the inn
            // on the East Road, so the town the world raises is the Forsaken Inn on a map as well as in the drawing.
            Map.entry("forsakeninn", new BlockPos(3462, 136, -2756)),
            // The milestones of four towns, on the blocks the owner walked on 4 December 2026: his own feet, so the stone
            // takes the air he stood in. `Sites.STANDING` names each one, and a key here with no row there stands
            // nothing of a town's - Hobbiton's stone and Gundabad's are laid by `MilestoneHandler` instead, the first from
            // `ArdaMap.hobbitonMilestone`, the second from the ammolite he set into the gate's facade.
            Map.entry("bucklebury.stone", new BlockPos(1483, 93, -3225)),
            Map.entry("bree.stone", new BlockPos(2031, 100, -3374)),
            // Michel Delving's, at the west end of the town: six east of the cut's own corner pin and 177 west of the
            // block the jump lands on, which is where his list put it.
            Map.entry("micheldelving.stone", new BlockPos(-34, 104, -2746)),
            Map.entry("forsakeninn.stone", new BlockPos(3480, 153, -2747)),
            Map.entry("rivendell.stone", new BlockPos(6881, 212, -3512)),
            // Bucklebury, the first village east of the crossing, pinned for a build that does not exist yet: the east
            // bank 150 east and 60 south of the Brandywine bridge at 1230, -3490, ground 90, dry from the bridge's own
            // east foot and dry the whole 1,076 blocks to Bree. The town was lifted four blocks on 27 November 2026, so
            // its own floor at this column is 95 rather than 91 - the pin rises with it, since it stands on the floor.
            // It has no cut, no template and no catalogue entry, so the
            // key is inert until a build asks for it - the ground is written down so it cannot be lost, and /tmtp
            // finds it by that name as a set point in the meantime; the catalogue does not carry it, so /tmpin
            // place refuses it. The reference sheet's own label at pixel 795, 740 is this place, not Hobbiton.
            Map.entry("bucklebury", new BlockPos(1380, 95, -3432)),
            // Michel Delving, pinned for the same reason: the flat shelf 906 blocks due west of Hobbiton, ground 103,
            // with the land climbing away west and north and a shallow vale to the south-east. Four blocks of relief
            // across a hundred and eight across two hundred, so a town plan has room; the whole line from Hobbiton is
            // dry and steps up by at most one block a column, so a road west would grade without a cut. No cut yet.
            Map.entry("micheldelving", new BlockPos(-40, 104, -2740)),
            // Hobbiton's mustering hall, on the ground it was raised on and has stood on since: pinned at -529, 101,
            // -74 by /tmpin hall add in the owner's Progress Check 1 world, and read back out of that world's own pins
            // once the hall was up and called perfect. The key comes from TownHalls rather than being written here, so
            // the table and the command cannot disagree about how a town's hall is named. The hall is laid at the pin's
            // own column, so it came down with the village's seven: 54 to 47. It moves with the village on 26 November
            // 2026 by the same offsets it had in the cut - 171 east, 14 up and 438 south of the corner - so it stands in
            // the new footprint at 1037, 84, -2479 and not two thousand blocks from it, on the ground its old village left.
            Map.entry(TownHalls.key("hobbiton"), new BlockPos(1037, 84, -2479)),
            // Bree's mustering hall, marked in the owner's Progress Check 3 world: two blocks of ammolite set into
            // the grass on the town's west side and pointed at the middle two blocks of the hall's own front - the
            // 16-block side the job board is on. The hall is laid turned half round from the pin's corner
            // (TownHalls.TURNED), which puts its board on the box's low-z face, so the line the markers stand on is
            // that face. The pin is the block a builder stands in, the course above the floor, and it carries the
            // cut's own offset from the corner - its x, 6 up and 228 south - so with the town on the drawing's Bree
            // the box runs 2030..2045 by -3373..-3358, its west wall still on the cut's own west edge. A world that
            // already holds the hall takes it up when its pin moves (TownHalls lifts a hall pinned elsewhere), so
            // this is a move and not a second hall; a world that holds the old town at 1024, -256 keeps that town.
            Map.entry(TownHalls.key("bree"), new BlockPos(2030, 101, -3373)),
            // Barliman Butterbur, at the ground the owner gave him on 6 December 2026: 2,286, 107, -3,329, the inn's own
            // floor - 256 east and 272 south of the cut's corner, inside the 496 by 672 footprint and 64 south of its
            // middle. The pin is the block he stands on, so his feet are the course over it, 108, which is the air the
            // old pin named. It was 131 until the town came down 24 on 8 December 2026. Bree.standBarliman reads either:
            // a world whose own save holds the air block stands him on the floor, and a world that already holds a
            // Barliman keeps him where it put him.
            Map.entry(Bree.BARLIMAN, new BlockPos(2286, 107, -3329)),
            // Bucklebury's mustering hall, moved onto the owner's own block of 8 December 2026: 1,312, 86, -3,550, the
            // grass one block east of the ribbon's north approach, whose lane is laid at x 1,309..1,311 along z. The
            // owner asked for the job board's side to face that lane and for the hall to line up with it, so the box
            // stands east of the lane - x 1,315..1,330 by z -3,558..-3,543, three blocks of verge between the lane and
            // its west wall, which is where the muster markers go - and `TownHalls.turn` gives this town a quarter turn,
            // which puts the notice board on the west wall and the box square to the lane. The pin is that box's own low
            // corner, the convention Bree's follows, and its y is the block he stood in, 87, so the hall's ground course
            // goes into the grass at 86 and its floor is level with the green round it. Laid that quarter turn, the
            // notice board (template z 15, its south face) lands at 1,315, 87, -3,547 and looks west at the lane. The
            // hall waits for the ribbon now rather than for the cut: `BuckleburyPlots` is the pass that clears this
            // ground. The old pin, 1,473, 93, -3,221, was on the cut town's spit between the lake's arms.
            Map.entry(TownHalls.key("bucklebury"), new BlockPos(1315, 87, -3558)),
            // The Carrock, pinned where the owner stood it: the cut's own low north-west corner at 8307, 187, -4165, the
            // block /tmcut place carrock is given so the box lands where the owner already had it. The rock is cut rather
            // than templated, so Carrock.autospawn reads this pin on the first start of a world and lays the cut from it:
            // the pin is the corner the pieces are planted on, and /tmpin is still how it is moved.
            Map.entry(Carrock.NAME, new BlockPos(8307, 156, -4165)),
            // Dol Guldur, the fortress of the southern Mirkwood, on the summit of Arda's drawn mound: the cut's own
            // low north-west corner at 9,200, 133, -7,12, which centres its middle column on the summit column the
            // drawing makes at 9,312, -600. The fortress is cut rather than templated, so DolGuldur.autospawn reads
            // this pin on the first start of a world and lays the thirty-three pieces from it: a world made after
            // this ships raises Dol Guldur without a command being typed, the clear and the drape with it: the pass
            // lays the pieces, clears the country out of the footprint and dresses the ring at the cut's own 32,
            // a chunk and a band at a time, and notes the corner when the last of it lands.
            Map.entry(DolGuldur.NAME, DolGuldur.CORNER),
            // The goblin cave page 27 is fought in, sited by the owner on 4 December 2026 in the northern massif of
            // the Misty Mountains: the door he stood in at 7,179, 265, -3,988, its mouth facing west, so the cut runs
            // east into the ridge. The shelter camp beyond the way in is pinned beside and above it - its corner at
            // 7,222, 275, -3,990, which puts its own west-facing mouth on the block he stood at, 7,222, 275, -3,978 -
            // so the fires have a camp outside them in every world rather than only in the one they were scouted in:
            // a pin under a template's own name is what Sites raises, and the two of these are the pair the chapter
            // walks up to. The old pair - the door 5,628, 146, -3,621 and the camp 5,595, 143, -3,621, beside the
            // Pinnath Fenui road - is history: a world that already raised them keeps them where they stand.
            Map.entry(GoblinCave.PIN, new BlockPos(7179, 265, -3988)),
            Map.entry(Sites.SHELTER_CAMP, new BlockPos(7222, 275, -3990)),
            // The High Fells of Rhudaur, in the Misty Mountains' northern wall, sited by the owner on 18 December
            // 2026 from the face he stood before at 7,016, 279, -5,421: he walked the rock at 7,020, -5,423 and
            // asked for the old high-fells tower to be embedded there, its opening's bottom on the shelf's own 275.
            // The pin is the turned template's north-west bottom corner, 7,020, 213, -5,428: its west face stands
            // in the rock wall, its doorway opens at 7,020, 275..276, -5,423 and goes three blocks into the
            // mountain, and its top at 277 sits under the rock the wall already holds. The name pin is the snow
            // shelf in front of that door, where a /tmtp caller is set down.
            Map.entry("highfells", new BlockPos(7016, 275, -5423)),
            Map.entry(Sites.HIGH_FELLS, new BlockPos(7020, 213, -5428)),
            // The Moria west gate, let into the cliff spur at the foot of the Misty Mountains above the pool the
            // owner chose at the river head (21 December 2026). The file is the old-world arch front turned to face
            // west, 23 by 38 by 40: the pin is its north-west bottom corner, 5,917, 181, -463, so the arch face
            // stands at x 5,930 centred z -443, the threshold is y 181 (two over the pool at y 179), and the two
            // old oak trees flank the arch on the apron shelf at y 180.
            Map.entry(Sites.MORIA_WEST_GATE, new BlockPos(5917, 181, -463)),
            // The Moria east gate, the old-world East Gate's front, gatehouse and ramp set into the east foot of the
            // range on the lake branch the owner chose (21 December 2026). The pin is the template's north-west
            // bottom corner, 6,639, 172, -872: the terrace floor at y 218, the tower screen at x 6,649..6,652, the
            // ramp descending east to the lake bank at y 178, the gate line z -814, and the box running to 6,786,
            // 298, -755. It rises on approach within 64 blocks of its centre, 6,712, -814.
            Map.entry(Sites.MORIA_EAST_GATE, new BlockPos(6639, 172, -872)),
            // The Moria Phase 0 street slice, cut behind the west gate recess (21 December 2026). The pin is the
            // template's north-west bottom corner, 5,940, 180, -455: the street runs 60 east to x 5,999, 22 across
            // to z -434, floor at y 180 (walk level 181, the gate threshold), ceiling at y 204. The box in Chapter 2
            // is solid stone (probed). It rises on approach within 64 blocks of its centre, 5,970, 180, -444.
            Map.entry(Sites.MORIA_PHASE0_STREET, new BlockPos(5940, 180, -455)),
            // The Moria west gate vestibule (22 December 2026), a sparse dressing of the old gate recess behind
            // the gate door: 8 by 25 by 22, pin its north-west bottom corner 5,932, 180, -455, centre 5,936,
            // 180, -444. Raised on approach within 64 blocks of the centre.
            Map.entry(Sites.MORIA_WEST_GATE_VESTIBULE, new BlockPos(5932, 180, -455)),
            // The Moria Phase 0 street lights (22 December 2026), a sparse overlay of seven floor camo glowstones
            // (y 180, z -444, x 5,944 + 8k to 5,992) and four hanging crystal clusters (y 203, z -444, x 5,948,
            // 5,964, 5,980, 5,996) inside the street box: pin 5,940, 180, -455, centre 5,970, 180, -444.
            Map.entry(Sites.MORIA_PHASE0_LIGHTS, new BlockPos(5940, 180, -455)),
            // The Moria Phase 1 spine (22 December 2026): the Road from the street's east end to City Gate 11 and the
            // Endless Stair shaft. Fifteen sparse pieces, each pinned on its own north-west bottom corner so the
            // corridor opens in step as the owner walks it; the boxes, pins and contents are in the Sites constants.
            // Road: west portal 6,000, 179, -455; leg A 6,065 and 6,212, 179, -450 (26 Imperishable Hall owns
            // x 6,001..6,064 and 24 Great West Cave x 6,128..6,211 of the Road from 23 December 2026); bend 1 at 6,257, 179,
            // -453; leg B 6,285, 179, -509/-574/-639/-704; bend 2 and leg C west at 6,285, 179, -709 (the corner at
            // bend 2 reaches x 6,285, 23 December 2026); leg C east 6,343 and 6,407, 179, -709; leg D 6,457, 179, -763;
            // City Gate 11 face 6,458, 186, -764. Shaft: 6,321,
            // 36, -715, centre 6,332, 36, -704, box to 6,343, 300, -693; it rises on approach within 64 blocks.
            // Tower of Durin (styled after the owner's Zirakzigil references): 6,320, -64, -716, centre 6,332,
            // -64, -704, box to 6,344, 319, -692. It runs from bedrock to Arda's ceiling (y 319). A flat roof
            // closes the room above the top landing, and 14 more steps of the Endless Stair climb to the deck
            // (22 December 2026).
            Map.entry(Sites.MORIA_ROAD_WEST_PORTAL, new BlockPos(6000, 179, -455)),
            Map.entry(Sites.MORIA_ROAD_A1, new BlockPos(6065, 179, -450)),
            Map.entry(Sites.MORIA_ROAD_A3, new BlockPos(6212, 179, -450)),
            Map.entry(Sites.MORIA_ROAD_BEND_1, new BlockPos(6257, 179, -453)),
            Map.entry(Sites.MORIA_ROAD_B0, new BlockPos(6285, 179, -509)),
            Map.entry(Sites.MORIA_ROAD_B1, new BlockPos(6285, 179, -574)),
            Map.entry(Sites.MORIA_ROAD_B2, new BlockPos(6285, 179, -639)),
            Map.entry(Sites.MORIA_ROAD_B3, new BlockPos(6285, 179, -704)),
            Map.entry(Sites.MORIA_ROAD_C0, new BlockPos(6285, 179, -709)),
            Map.entry(Sites.MORIA_ROAD_C1, new BlockPos(6343, 179, -709)),
            Map.entry(Sites.MORIA_ROAD_C2, new BlockPos(6407, 179, -709)),
            Map.entry(Sites.MORIA_ROAD_D0, new BlockPos(6457, 179, -763)),
            Map.entry(Sites.MORIA_ROAD_GATE, new BlockPos(6458, 186, -764)),
            Map.entry(Sites.MORIA_ENDLESS_STAIR_SHAFT, new BlockPos(6321, 36, -715)),
            Map.entry(Sites.MORIA_DURIN_TOWER, new BlockPos(6320, -64, -716)),

            // The Moria Phase 2 Dwarrowdelf core (22 December 2026): City Gate 11 hall, King's Road, the street
            // stack (middle and lower streets, the avenue with its junctions and open well), stair shaft A,
            // King's Hall, the Armouries and Balin's Tomb. Nine sparse templates, each pinned on its
            // north-west bottom corner; boxes and contents are in the Sites constants. Pins: City Gate 11 hall
            // 6,433, 179, -801; King's Road 6,491, 184, -793; middle street 6,491, 152, -793; lower street
            // 6,491, 120, -793; avenue 6,563, 119, -793; stair shaft A 6,587, 119, -771; King's Hall 6,493,
            // 147, -867; Armouries 6,511, 131, -927; Armouries north stair hall 6,517, 35, -1,068 (27 December
            // 2026, from the Armouries north doorway down to the floor y 69 west hallway); Balin's Tomb 6,507,
            // -64, -771 (the owner's own tomb,
            // turned and re-paletted, in place of the old Chamber of Mazarbul, 23 December 2026; its well
            // opening runs down to bedrock, 24 December 2026, so the pin is the shaft foot at -64).
            Map.entry(Sites.MORIA_CITY_GATE_HALL, new BlockPos(6433, 179, -801)),
            Map.entry(Sites.MORIA_KINGS_ROAD, new BlockPos(6491, 184, -793)),
            Map.entry(Sites.MORIA_STREET_MIDDLE, new BlockPos(6491, 152, -793)),
            Map.entry(Sites.MORIA_STREET_LOWER, new BlockPos(6491, 120, -793)),
            Map.entry(Sites.MORIA_AVENUE, new BlockPos(6563, 119, -793)),
            Map.entry(Sites.MORIA_STAIR_SHAFT_A, new BlockPos(6587, 119, -771)),
            Map.entry(Sites.MORIA_KINGS_HALL, new BlockPos(6493, 147, -867)),
            Map.entry(Sites.MORIA_ARMOURIES, new BlockPos(6511, 131, -927)),
            Map.entry(Sites.MORIA_ARMOURIES_STAIR, new BlockPos(6517, 35, -1068)),
            Map.entry(Sites.MORIA_BALINS_TOMB, new BlockPos(6507, -64, -771)),
            // The Moria Phase 3 east end (22 December 2026; reworked 64 north with a natural rift and the old
            // east gate design; owner fixes 22 December 2026; gate hall and bridge reworked again the same day
            // after the owner's old east gate and chasm screenshots: the gate hall is one tall full-width hall
            // to the built east gate's arch with a barrel vault y 247..262 and the hammer inlay on its east
            // tympanum, a 5-wide gallery ring at slab y 238 round the whole perimeter with a parapet ledge and
            // archer slot gaps and a 2-wide ladder on the west wall, and Durin's Bridge is a thin 3-wide arched
            // bridge): the east street, Second Hall 7, the chasm 8, Durin's Bridge 6, First Hall 5 and the
            // Dimrill Stair with the gate hall to the built east gate. Six sparse templates, each pinned on
            // its north-west bottom corner; boxes and contents are in the Sites constants. Pins: east street
            // 6,606, 184, -936; Second Hall 6,605, 183, -1042; chasm 6,694, 30, -1,070 (box extended 24 December
            // 2026 from z -1,058..-921 to carry the wall cracks' downward continuation to the chasm bottom, the
            // south new wall and the owner's rope bridge); Durin's Bridge 6,703,
            // 176, -991; First Hall 6,717, 181, -1040; Dimrill Stair 6,564, 181, -1055 (west edge moved for the v5 hall).
            Map.entry(Sites.MORIA_EAST_STREET, new BlockPos(6606, 184, -936)),
            Map.entry(Sites.MORIA_SECOND_HALL, new BlockPos(6605, 183, -1042)),
            Map.entry(Sites.MORIA_CHASM, new BlockPos(6694, 30, -1070)),
            // Cavern north of the chasm: box x 6,517..6,955, y -60..241, z -1,332..-1,069 (439 x 302 x 264), pin
            // its north-west bottom corner 6,517, -60, -1,332; centre 6,736, -60, -1,200. Its mouth at z -1,070
            // is the chasm's last crack section (z -1,069); it raises on approach to the north crack. Its template
            // carries the three y-69 hallway branch ends, the old-platform replica, the owner's middle-hall
            // rebuild, the west and east side halls with their six doorways (W1..W3, E1..E3), the two east
            // platforms, the loop hallway and the old floor y 69 hallway (26 December 2026), so a re-seat keeps
            // them. No stair maze: the two 20-step test stairs were taken out on 27 December 2026.
            Map.entry(Sites.MORIA_NORTH_CAVERN, new BlockPos(6517, -60, -1332)),
            // The Moria Phase 5 Deeps (27 December 2026), first three pieces: the Waiting Stairs down from the east
            // end of the lower street (pin 6,509, 84, -771, box 12 x 46 x 54; its top opening sits in the street's
            // south wall row z -772, hand-patched into moria_street_lower.nbt), the Den of Forgotten Stars under the
            // lower street (pin 6,527, 78, -822, box 64 x 42 x 67; reached by a 5 x 5 ladder shaft whose street hole
            // and chisel kerb are hand-patched into moria_street_lower.nbt; its south mouth opened to air for P1)
            // the P1 passage from the stair foot doorway to the Den (the Road's vaulted tunnel since 28 December
            // 2026: pin 6,520, 80, -764, box 36 x 13 x 50; was a rough tunnel at pin 6,520, 79, -770, box 38 x 16 x 57)
            // the P2 tunnel from the Den west side to the Foot of the Endless Stair east side (28 December 2026:
            // pin 6,359, 35, -803, box 175 x 58 x 128; rough natural tunnel, floor rows 80 -> 36, 78 Den mouth cells
            // opened in moria_den_of_stars.nbt)
            // and the P3 tunnel from the Den north-east side up to the Caves of Thrym (28 December 2026: pin 6,569,
            // 79, -1,014, box 70 x 56 x 208; rough natural tunnel, floor rows 80 -> 122, 107 Den mouth cells opened
            // in moria_den_of_stars.nbt), and the 18 Caves of Thrym Thistledeep (28 December 2026: pin 6,611, 120,
            // -1,035, box 79 x 22 x 78; cave 1, cave 2, cave 3 and two necks at floor row 122, two pools, 463 P3 cells
            // opened for the junction at x 6,638 in moria_p3_passage.nbt), and the 19 stair from the Caves of Thrym
            // down to the Ledge of Woe (28 December 2026: pin 6,672, 103, -987, box 18 x 25 x 8; 18 steps 6 wide at
            // x 6,672..6,689, floors 121 -> 104 from cave 3 x 6,671 floor 122, 88 Thrym cells taken / 73 changed,
            // 1,236-cell stair template), and the 19 Ledge of Woe (28 December 2026: pin 6,689, 104, -1,024, box
            // 11 x 10 x 62, x 6,689..6,699, y 104..113, z -1,024..-963; 3,504-cell ledge template, the 540 chasm
            // lip cells taken / 501 changed in moria_chasm.nbt, stair east end at x 6,690 open onto it), and the
            // 23 Foot of the Endless Stair (29 December 2026, cave rework 29 December 2026: pin 6,305, 29, -691,
            // box 63 x 45 x 47, x 6,305..6,367, y 29..73, z -691..-645; 44,600-cell natural cave hall, floor 36,
            // cosine vault 50..72, natural 271-column pool lowered flush with the floor (base 29, bed 30, water
            // rows 31..36, surface 37.0), bank liner, floor-level outlet row 36 along z -670..-668 to x 6,366, north
            // throat and chisel frame at z -691, doorway cut in the shaft shell and tower skin, P2 cap at x 6,359
            // opened; stair-foot lava reverted from the pre-vein backup region).
            // Boxes and contents are in the Sites constants.
            Map.entry(Sites.MORIA_WAITING_STAIRS, new BlockPos(6509, 84, -771)),
            Map.entry(Sites.MORIA_DEN_OF_STARS, new BlockPos(6527, 78, -822)),
            Map.entry(Sites.MORIA_P1_PASSAGE, new BlockPos(6520, 80, -764)),
            Map.entry(Sites.MORIA_P2_PASSAGE, new BlockPos(6359, 35, -803)),
            Map.entry(Sites.MORIA_P3_PASSAGE, new BlockPos(6569, 79, -1014)),
            Map.entry(Sites.MORIA_THRYM_CAVES, new BlockPos(6611, 120, -1035)),
            Map.entry(Sites.MORIA_THRYM_STAIR, new BlockPos(6672, 103, -987)),
            Map.entry(Sites.MORIA_LEDGE_OF_WOE, new BlockPos(6689, 104, -1024)),
            Map.entry(Sites.MORIA_FOOT_OF_THE_ENDLESS_STAIR, new BlockPos(6305, 29, -691)),
            Map.entry(Sites.MORIA_MITHRIL_VEIN, new BlockPos(6357, 27, -671)),
            Map.entry(Sites.MORIA_DURINS_BRIDGE, new BlockPos(6703, 176, -991)),
            Map.entry(Sites.MORIA_FIRST_HALL, new BlockPos(6717, 181, -1040)),
            Map.entry(Sites.MORIA_DIMRILL_STAIR, new BlockPos(6564, 181, -1055)),
            // The Dimrill exit (24 December 2026), refitted from the owner's cut piece dimrill_exit.nbt in the
            // First Hall east wall around 6,753.7, 182.0, -979.5: box x 6,754..7,095, y 181..251, z -1,002..-954,
            // pin its north-west bottom corner 6,754, 181, -1,002. The wall row x 6,754, one block behind the
            // placed structure, is the owner's arched doorway face, carried by moria_first_hall too.
            Map.entry(Sites.MORIA_EXIT, new BlockPos(6754, 181, -1002)),
            // 24 Great West Cave (Phase 4, 23 December 2026): the cave north of the Road as docs/moria/
            // mockup_cave24.png renders it, box x 6,128..6,211, y 147..247, z -514..-442, pin its north-west
            // bottom corner 6,128, 147, -514, centre 6,170, 147, -478; the cave owns the Road stretch between.
            Map.entry(Sites.MORIA_GREAT_WEST_CAVE, new BlockPos(6128, 147, -514)),
            // Phase 4 west and upper Moria (23 December 2026): 17 sparse pieces from docs/moria/mockup_phase4.png,
            // each pinned on its own north-west bottom corner; boxes and contents are in the Sites constants.
            // 26 Imperishable Hall 6,000, 180, -477; the Stairs 6,025, 177, -550; Mine A 6,038, 232, -556;
            // Mine B 6,079, 220, -585; Mine C 6,109, 208, -615; dead ends 1-5 6,084, 232, -571 / 6,084, 220,
            // -601 / 6,149, 208, -631 / 6,069, 232, -540 / 6,199, 208, -601; upper road west 6,230, 226, -555;
            // 14 Gatehouse 6,255, 226, -563; upper road north 6,300, 208, -713; 13 High Cistern 6,229, 228,
            // -711; shaft lobby 6,299, 240, -709; gallery stair 6,301, 239, -699; 15 Great Gallery 6,239, 268,
            // -613. The lobby and the upper road north write the two shaft doorways through the tower's west
            // face and the shaft's shell, and since 23 December 2026 the tower and the shaft templates carry
            // the same doorway cells themselves, so the order they seat in no longer matters.
            // 23 December 2026: the mine stairs - Mine B carries the stair down from Mine A (x 6,140..6,147,
            // z -555..-572), Mine C the stair down from Mine B (x 6,168..6,175, z -586..-602) and upper road
            // west the 6 steps down from Mine A's east end (x 6,230..6,236, 232 -> 226), so the upper road
            // west pin moved west from 6,236 to 6,230. Mines B and C are winding caves now, so their pins
            // moved north one block: Mine B 6,079, 220, -586 and Mine C 6,109, 208, -616.
            // 23 December 2026: the upper road rebuilt from the owner's three vaulted-tunnel templates
            // (11 wide x 7 high, z -554..-544 / x 6,301..6,311): upper road west narrowed to z -554..-544,
            // so its pin moved from -557 to -554; upper road north narrowed to the 11-wide tunnel and
            // landing 208 (x 6,300..6,312), so its pin moved from 6,297 to 6,300.
            Map.entry(Sites.MORIA_IMPERISHABLE_HALL, new BlockPos(6000, 180, -477)),
            Map.entry(Sites.MORIA_UPPER_STAIRS, new BlockPos(6025, 177, -550)),
            Map.entry(Sites.MORIA_MINE_A, new BlockPos(6038, 232, -556)),
            Map.entry(Sites.MORIA_MINE_B, new BlockPos(6079, 220, -586)),
            Map.entry(Sites.MORIA_MINE_C, new BlockPos(6109, 208, -616)),
            Map.entry(Sites.MORIA_MINE_DEAD_END_1, new BlockPos(6084, 232, -571)),
            Map.entry(Sites.MORIA_MINE_DEAD_END_2, new BlockPos(6084, 220, -601)),
            Map.entry(Sites.MORIA_MINE_DEAD_END_3, new BlockPos(6149, 208, -631)),
            Map.entry(Sites.MORIA_MINE_DEAD_END_4, new BlockPos(6069, 232, -540)),
            Map.entry(Sites.MORIA_MINE_DEAD_END_5, new BlockPos(6199, 208, -600)),
            Map.entry(Sites.MORIA_UPPER_ROAD_WEST, new BlockPos(6230, 226, -554)),
            Map.entry(Sites.MORIA_GATEHOUSE, new BlockPos(6255, 226, -563)),
            Map.entry(Sites.MORIA_UPPER_ROAD_NORTH, new BlockPos(6300, 208, -713)),
            Map.entry(Sites.MORIA_HIGH_CISTERN, new BlockPos(6229, 228, -711)),
            Map.entry(Sites.MORIA_SHAFT_LOBBY, new BlockPos(6299, 240, -709)),
            Map.entry(Sites.MORIA_GALLERY_STAIR, new BlockPos(6301, 239, -699)),
            Map.entry(Sites.MORIA_GREAT_GALLERY, new BlockPos(6239, 268, -613)),
            // The Moria west gate's milestone, given by the owner on 21 December 2026: 5,927, 181, -449, six
            // north of the gate mark, on the apron in front of the arch over the snow block at 180. The pin is
            // the stone's own block, under the west oak's crown, so `Sites.stoneSeat` takes the pin itself rather
            // than the column's surface. `Sites.STANDING` names the stone and sets it on the first approach.
            Map.entry(Sites.MORIA_WEST_GATE + ".stone", new BlockPos(5927, 181, -449)),
            // The Moria east gate's milestone: 6,674, 220, -829, the air block over the stone-brick slab at 219 on
            // the gate terrace (the owner's first list had the z wrong and corrected it on 21 December 2026). The
            // slab counts as solid ground under the stone; the block is west of the gate front line, on the terrace.
            Map.entry(Sites.MORIA_EAST_GATE + ".stone", new BlockPos(6674, 220, -829)),
            // The Watchers at the Moria east gate, for the campaign's pages (3-4's rubbing and 3-10's spirit): the
            // owner's east gate block, 6,783, 179, -810, the air over the cobblestone at the foot of the ramp. The
            // place circle is drawn wide enough (`Places.RADII`) to reach the whole row of watching-stones up the
            // steps at x 6,728, z -866..-771.
            Map.entry("watchers", new BlockPos(6783, 179, -810)),
            // The dwarven keep: its own north-west bottom corner, which is the plan the pass was cut to and the box
            // GundabadKeep lays on the first start of a world. Pinned because the hold is a hundred and twenty-two by
            // a hundred and eighty-three and there is exactly one box in the massif it fits - the one the chamber's
            // marked floor was measured into - so a page that names Gundabad is pointed at the hold that stands
            // rather than at a second one surveyed out of the country's middle.
            Map.entry(Sites.GUNDABAD, ArdaMap.keepPlan()),
            // The Key-stone's vault, which is not a ruin at the source of the Bruinen: it is the cave east of the gate,
            // and the stone is kept in it. Pinned to the room's own dais - the mark Gimli stands on, read through the
            // cave's own instance so a pin and a body cannot drift apart - because the name was never pinned and a name
            // without a pin is surveyed out of the middle of the country the map paints, which left page 2-5 pointed at
            // a hill a chapter's walk from anywhere the chapter had been.
            Map.entry("keystone", GundabadCave.post()),
            // Chapter one, walked in the scouting world: the names on the ground their pages are spoken on, and
            // the camps and the four crags on the hillsides they were found on. The y is where the scout stood;
            // the laying measures the ground under a footprint and seats it, so the block is a target and not a
            // measurement. Keys go through the Sites constants, so a checklist line and a placement cannot drift.
            Map.entry("thorenhad", new BlockPos(4691, 119, -3273)),
            Map.entry("barachen", new BlockPos(4812, 120, -2885)),
            // Barachen's own camp, raised by the world rather than by a page: the corner of the doorway the scout
            // marked at 4820, 76, -2885, that block being the middle of the template's south face, so the corner
            // is eight west of it and the build is seated level with the ground the road arrives on.
            Map.entry(Sites.BARACHENS_CAMP, new BlockPos(4812, 120, -2885)),
            // The ford the beryl is raised over, moved with the city on 8 December 2026. The crossing that stood
            // below the old valley at 5,061, 118, -3,136 is a country's walk from the new one, so a chapter walked
            // from the new Rivendell was sent west for it. The owner stood on the new ford on 8 December 2026 at
            // 6,261, 145, -3,407, and that is the middle of it: the save holds gravel shoal at 144 and water at 145,
            // so his own feet on the shoal are in the water block itself - the shoal the beryl is raised over.
            Map.entry("ford", new BlockPos(6261, 145, -3407)),
            // Elladan's camp, read back out of the scouted save rather than written down from the drawing: the world
            // raised it at 4640, 92, -3313, six east and one north of the pin that asked for it, with its floor four
            // blocks above the ground outside its door. Its seat drops it by that four, so the pin is written where
            // the camp will stand - the corner, dropped - and not where it happened to be standing when it was read.
            Map.entry(Sites.ELLADAN_CAMP, new BlockPos(4640, 117, -3313)),
            Map.entry(Sites.WOOD_RUIN, new BlockPos(4782, 121, -3058)),
            Map.entry(Sites.TROLL_CAVE, new BlockPos(4460, 112, -2477)),
            Map.entry(Sites.TROLL_CAVE_2, new BlockPos(4568, 116, -2511)),
            Map.entry(Sites.TROLL_CAVE_3, new BlockPos(4508, 115, -2429)),
            // Matuna's lair, the wood-troll's own crag: the hill the scout marked in the wood east of the valley, at
            // 4633, 94, -3081. Pinned like the stone's three, so the lair stands whether or not the page that names him
            // has been taken, and /tmpin and /tmtp have a name for it at last. Without a pin the crag had none of that:
            // a command asking for it was told nothing was called that, and the page's own survey fell back on the
            // middle of the Trollshaws.
            Map.entry(Sites.TROLL_CAVE_4, new BlockPos(4633, 122, -3081)),
            // Where the ruin's animal lies and where Barachen's keeper stands, marked after both builds had already
            // been raised: a building is dressed every visit now, so these are read rather than only laid once.
            Map.entry(Sites.WOOD_RUIN + ".body", new BlockPos(4787, 121, -3052)),
            Map.entry(Sites.BARACHENS_CAMP + ".keeper", new BlockPos(4822, 120, -2875)),
            // The road half of each doorway pair, recorded where a route can read it: the second marker of a pair
            // is the last block of the road that reaches that door, and the ruin's and Barachen's were both walked.
            Map.entry(Sites.WOOD_RUIN + ".end", new BlockPos(4787, 121, -3058)),
            Map.entry(Sites.BARACHENS_CAMP + ".end", new BlockPos(4820, 120, -2886)),
            // Elladan's camp's own two: the door's block and the ground outside it, and the spot inside the camp a
            // scout stood on, both walked on the camp as it stands and both written four lower - the drop its seat
            // gives it - so the man at the fire stands on the floor that will be under him rather than the one under
            // him now.
            Map.entry(Sites.ELLADAN_CAMP + ".end", new BlockPos(4648, 117, -3314)),
            Map.entry(Sites.ELLADAN_CAMP + ".keeper", new BlockPos(4645, 117, -3308)),
            // The stones that stand at the two camps, on the blocks the owner walked on 5 December 2026: 4,643, 117,
            // -3,315 at Thorenhad's fire and 4,813, 120, -2,888 at Barachen's, both west of the camp doors. A camp's
            // stone travels with the camp rather than with a page, so `Sites.stoneAt` reads these keys before it
            // measures a spot beside the door; the y is the stone's own block, as Hobbiton's is.
            Map.entry(Sites.ELLADAN_CAMP + ".stone", new BlockPos(4643, 117, -3315)),
            Map.entry(Sites.BARACHENS_CAMP + ".stone", new BlockPos(4813, 120, -2888)),
            // Where the road out of the valley's crossing ends and the next one begins: the marker at 4972 is both,
            // so the road south to Thorenhad starts here rather than at the water.
            // The ford's marker as the redux world reads it: one block west of where it was first written down, and
            // two lower, which is the ground beside the road's last block rather than on it.
            Map.entry("ford.road", new BlockPos(4971, 118, -3075)),
            // The four crags' road ends, re-walked with the rest of the chapter's ground on 6 December 2026 and
            // re-written from the ammolite 27-28 blocks west of each hill to the mouth itself: the roads that were laid
            // now arrive at the block a walker stands on to go in, two courses out from the south face on the mouth's
            // own column. Each is its crag's mark in {@link Marks} to the block and its pin's x + 16, z + 34, so a
            // route graded to the end and a jump to the build meet at one spot. The chapter's other road ends were
            // written down earlier: the ruin's, Barachen's fire's, Thorenhad's door and the valley's two banks.
            Map.entry(Sites.TROLL_CAVE + ".end", new BlockPos(4476, 115, -2443)),
            Map.entry(Sites.TROLL_CAVE_2 + ".end", new BlockPos(4584, 117, -2477)),
            Map.entry(Sites.TROLL_CAVE_3 + ".end", new BlockPos(4524, 117, -2395)),
            Map.entry(Sites.TROLL_CAVE_4 + ".end", new BlockPos(4649, 122, -3047)),
            // Chapter two's camp, walked at the High Pass's east mouth: 8215, -3674 is the corner the 28 by 22 camp
            // is laid from, so its south wall stands on the doorway the scout marked at 8229, -3652 and its floor runs
            // twelve blocks north of it, where he stood inside it at 8233, -3664. The .end is that doorway's road
            // block, the ground outside the wall the camp's own track leaves from. **The y is 180, on the owner's
            // final scouting list**: the drawn ground at the corner reads 179, the camp's seat puts its floor on 180,
            // and the door's block and the man's are the course over it, 181. The 224 written here on 5 December was
            // the floor of the world the camp was first stood in; it is not this ground, and a jump to it lands in
            // the air. A seat measures the ground it finds, so the build itself never stood on either number.
            Map.entry(Sites.GLOIN_CAMP, new BlockPos(8215, 180, -3674)),
            Map.entry(Sites.GLOIN_CAMP + ".end", new BlockPos(8229, 180, -3652)),
            // Gloin's own spot inside the camp, beside the barrels: the block the scout stood in at 8233, -3664,
            // four east of the middle and one north of it. The world's keeper is stood on this pin when the camp is
            // raised, and the page's keeper is the same block read from the same middle, so the two hands agree on one
            // spot rather than leaving him outside the door in one world and beside the barrels in another.
            Map.entry(Sites.GLOIN_CAMP + ".keeper", new BlockPos(8233, 181, -3664)),
            // The camp's own milestone, on the final list's block: 8,230, 180, -3,650, four west and four north of
            // the door on the camp's own floor. `Sites.stoneAt` reads it before it measures a spot beside the door, so
            // the stone stands where the owner walked rather than where the template's doorway would put it.
            Map.entry(Sites.GLOIN_CAMP + ".stone", new BlockPos(8230, 180, -3650)),
            // The camp's own name, written at the middle of the footprint the pin above lays: a page that names
            // Glóin's camp asks for ground by the name, and the middle is where the fire and the man at it stand.
            Map.entry("gloin", new BlockPos(8229, 181, -3663)),
            // The departure's courtyard, as the owner laid it out on the staging disc at 6513, -3712 and as it was
            // read out of his save on 8 December 2026. The city and the disc moved on 4 December - Rivendell to 6587,
            // 142, -3736 - so the fifteen pins that held the old courtyard at 5117, 77, -3407 came out, and these
            // eleven go in their place: one mithril for Elrond, one gold for Gandalf, and ammolite for the other
            // nine, in the rows he named. A mark stands in the disc's own floor block at 157, so a body's ground is
            // the block over it, 158. They are written here rather than left to `/tmscene marks` because nine of the
            // eleven marks share one block: a body there is told from its neighbour by its row and its place in it,
            // which is the cut's layout and not a colour the command can read.
            Map.entry(Departure.GATHER_PIN, new BlockPos(6514, 158, -3710)),
            Map.entry(Departure.bodyPin("elrond"), new BlockPos(6514, 158, -3710)),
            Map.entry(Departure.bodyPin("bilbo"), new BlockPos(6512, 158, -3710)),
            Map.entry(Departure.bodyPin("gandalf"), new BlockPos(6512, 158, -3713)),
            Map.entry(Departure.bodyPin("frodo"), new BlockPos(6513, 158, -3713)),
            Map.entry(Departure.bodyPin("samwise"), new BlockPos(6515, 158, -3713)),
            Map.entry(Departure.bodyPin("merry"), new BlockPos(6511, 158, -3715)),
            Map.entry(Departure.bodyPin("pippin"), new BlockPos(6514, 158, -3715)),
            Map.entry(Departure.bodyPin("aragorn"), new BlockPos(6509, 158, -3716)),
            Map.entry(Departure.bodyPin("boromir"), new BlockPos(6516, 158, -3716)),
            Map.entry(Departure.bodyPin("legolas"), new BlockPos(6511, 158, -3717)),
            Map.entry(Departure.bodyPin("gimli"), new BlockPos(6514, 158, -3717)),
            // The wood's two, on the owner's own word of 8 December 2026: the ground he stood on beside the river he
            // wants them by, and pinned so a world raises them without anybody standing them first. A pin is the
            // corner a template is laid from - its north-west one - so Tom's house runs 1,799..1,825 by -3,106..-3,082
            // and Old Man Willow 1,764..1,786 by -3,046..-3,024. The Withywindle was drawn to their banks: the house's
            // own south-east corner is one block off the water and the /tmtp oldforest jump 21.5 blocks off it, while the
            // stream's west edge is 1,794 at the willow's own latitude - eight blocks east of that box, so the water,
            // kelp and sea pickles the cut carries lie inland and no column of the box is river. Tom's pin is three west
            // and three south of the block he stood on, 1,802, 99, -3,103, because his own box would otherwise stand two
            // and a half blocks into the stream; the willow's is his own block exactly, the cut growing east and south
            // from his feet at 1,764, 94, -3,046. The y is the block a walker stands in, one over the ground under it -
            // the podzol at 98 for the house and the podzol at 93 for the willow - and a seat measures the ground under
            // the footprint, so it is a target rather than a measurement. The house's pin was one block south of this
            // until 8 December 2026, when the wood's move left the box's own south-east corner in the stream: 1,824 and
            // 1,825 on -3,081 are water at 98, and a footprint with water under it took no house at all. One north, every
            // column is dry and the corner is one block off the water. The willow's y was 93, the ground itself, so a
            // /tmtp old_man_willow put the caller inside that block; it is one over the ground now, like the house. Both
            // stand under their pins rather than on the seat's measurement - the house 97, two under its 99, and the
            // willow 89, five under its 94 - because a wood's ground is grown over and the seat read the banks as the
            // floor; see Sites.BELOW_PIN.
            Map.entry(Sites.TOMBOM, new BlockPos(1799, 99, -3106)),
            Map.entry(Sites.OLD_MAN_WILLOW, new BlockPos(1764, 94, -3046)),
            // Carn Dum's castle, set 32 blocks back into the split mountain at the owner's word of 9 December 2026:
            // the north-west corner is ArdaMap.CARN_X by CARN_Z less 32, so its rear third stands inside the crag's
            // mass and the mountain closes over it instead of the town standing in front of the rock. The y is the
            // base course itself, the shelf's own top at 152 - the landing the crag's levels are read over - because
            // the ground under the footprint is a flat shelf now, and the town stands on it. It is on
            // Sites.ON_THE_PIN for that reason: the pin is the height, and the hill is whatever the hill is.
            Map.entry(Sites.CARN_DUM_CASTLE, new BlockPos(ArdaMap.CARN_X, ArdaMap.CARN_BASE, ArdaMap.CARN_Z - 32)),
            // The name, at the castle's apron: a hillside town has no gate, and the paths climb from the plain
            // south of the footprint, so the circle a page walks into is drawn at the town's foot. The shelf
            // there reads 152; 158 is the air over it, which is what a jump and a circle both want.
            Map.entry("carndum", new BlockPos(ArdaMap.CARN_X + ArdaMap.CARN_WIDE / 2, ArdaMap.CARN_BASE + 6,
                    ArdaMap.CARN_Z + ArdaMap.CARN_DEEP + 8)),
            // Carn Dum's milestone, walked by the owner on 18 December 2026 at 4,320, 152, -7,808 on the town shelf.
            // `Sites.STANDING` names the stone and sets it the first time a player comes near the spot.
            Map.entry("carndum.stone", new BlockPos(4320, 152, -7808)),
            // Page 33's camps, on the borders of the name, and all seven of the pack's own orc pieces: one pin a
            // piece, because each is a FRONT_CORNER build - the pin is the block a builder stands in at the west end of
            // the piece's own front row, and the piece runs back from it by its depth and sits one course below it.
            // Pads 1 and 3 keep the ground the sheet gave them; the two others do not, because the crag raised on
            // 9 December 2026 stands over both - its east talus reads 244 at 4,392, -8,072 and its west 101 at
            // 4,200, -8,120 - so those camps moved to the nearest flat, dry ground clear of the rock: the butcher and
            // the pit east of the east fin, the tent and the farm west of the west fin. Every box here is level within
            // two courses, which is what a piece pinned on its own feet can take.
            Map.entry(Sites.ORC_HUT, new BlockPos(4168, 97, -7910)),
            Map.entry(Sites.ORC_TOWER, new BlockPos(4192, 97, -7910)),
            Map.entry(Sites.ORC_HALL, new BlockPos(4048, 82, -8074)),
            Map.entry(Sites.ORC_BUTCHER, new BlockPos(4512, 87, -8076)),
            Map.entry(Sites.ORC_LAVA_PIT, new BlockPos(4537, 87, -8076)),
            Map.entry(Sites.ORC_TENT, new BlockPos(4128, 79, -8126)),
            Map.entry(Sites.ORC_FARM, new BlockPos(4144, 79, -8126)),
            // The bridge over the slit in the crag, at the north-west corner of its own 50 by 16 plan: it spans
            // the slot exactly, x 4,311 to 4,360, and stands centred in the slot's 110 blocks of depth, z -8,063 to
            // -8,048. The pin is the block a walker stands on, 116 over the shelf's own top, and the piece's base
            // course is one below it, so the deck lands under the walker's feet: over the town's crown and its ends
            // into both fins' inner faces.
            Map.entry(Sites.CARN_DUM_BRIDGE, new BlockPos(4311, ArdaMap.CARN_BASE + 116, -8063)),
            // The wight's barrow, on the plain west of the town and clear of the crag: the Downs' own `ttmbarrow`,
            // 16 by 8 by 16, its pin the block a walker stands on at the shelf's own top and its base course one
            // below it. It stands 141 west of the town's pin, on the shelf and clear of the crag, the town and the
            // four camps.
            Map.entry(Sites.CARN_BARROW, new BlockPos(4126, ArdaMap.CARN_BASE, -8028)),
            // The Dragon Wight's ground, which is no longer the barrow above: the centre of the Withered Heath, the
            // dragon territory the owner walked and named on 18 December 2026. The rectangle ArdaMap.inDragonTerritory
            // answers in every world is x 9,600..13,600 by z -10,240..-5,800, so its centre is 11,600, -8,020. The
            // drawn ground there is 139, flat at 138..139 across a 65-block window, and the pin is the air block at
            // 140 above it. Chapter 2 had no chunks at the centre yet, so the land there generates on first load.
            // Page 2-11 stands the Dragon Wight 35 blocks over the heightmap of this column, its needle points here,
            // and /tmtp reaches it as witheredheath or by its alias dragonwight.
            Map.entry("witheredheath", new BlockPos(11600, 140, -8020)),
            Map.entry("dragonwight", new BlockPos(11600, 140, -8020)),
            // Urugarth, the fort on the pass road below the castle. Its north front runs east to west along z -7,820
            // on the knoll's shelf: the corner bastion, the wall run, the 56-wide gatehouse and the 19-wide corner
            // tower, end to end, x 4,120 to 4,230. The yard behind it holds the barracks and the stores, and the
            // palisade's run, gate and corner close a timber annex east of the tower, x 4,231 to 4,270. Every pin is
            // the piece's north-west corner at its own ground plus one, because each piece is seated on the ground it
            // stands over and not pinned on a fixed height: the shelf falls three to six blocks under a piece.
            Map.entry(Sites.URUGARTH_CORNER, new BlockPos(4120, 106, -7820)),
            Map.entry(Sites.URUGARTH_RUN, new BlockPos(4138, 106, -7820)),
            Map.entry(Sites.URUGARTH_GATE, new BlockPos(4156, 104, -7820)),
            Map.entry(Sites.URUGARTH_TOWER, new BlockPos(4212, 108, -7820)),
            Map.entry(Sites.URUGARTH_PALISADE_RUN, new BlockPos(4231, 108, -7820)),
            Map.entry(Sites.URUGARTH_PALISADE_GATE, new BlockPos(4247, 106, -7820)),
            Map.entry(Sites.URUGARTH_PALISADE_CORNER, new BlockPos(4263, 107, -7820)),
            // The barracks on the yard's west side, 41 by 32 on ground 108 to 115; the stores east of it, 16 by 16
            // on 110 to 114.
            Map.entry(Sites.URUGARTH_BARRACKS, new BlockPos(4130, 110, -7783)),
            Map.entry(Sites.URUGARTH_STOREHOUSE, new BlockPos(4185, 111, -7792)),
            // Barad Gularan, the tower drawn alone in the mountains: 23 by 71 by 23 on the drawn crest, which reads 227
            // to 235 under its footprint and 234 at the named corner itself. The pin is the corner at the highest of
            // those, so the piece stands on the crest and not in the notch beside it; its own seat then measures the
            // ground and sinks it half the drop, as every build without a doorway is seated.
            Map.entry(Sites.CARN_TOWER, new BlockPos(4416, 235, -7200)),
            // Gath Wor, the hold cut into the north-east crags: the drawn ground at 4,480, -7,560 is 184, it rises
            // south to 190 by the yard's back and falls north to 181 by -7,584, so the face looks north down the fall.
            // The gate is at x 14..19 of the face and its own ground is 186, which is the pin's height; the seat then
            // lays the sill on that ground and the yard is dug into the rise behind.
            Map.entry(Sites.GATH_WOR_HOLD, new BlockPos(4480, 186, -7560)),
            // Stoneyford, sited by the owner on 19 December 2026 south of the road at 8,715, -635, in the mud plain
            // at the western edge of Mirkwood. Read back out of the Chapter 2 save: the road runs east to west at
            // z -638..-634, and south of it the open ground between the western grove (x 8,572..8,664, z -616..-548)
            // and the eastern wood (x 8,776 on) is too narrow for a 148-wide town near the road, so the town stands
            // where the grove ends and as far south as the tree line allows. The box runs x 8,579..8,726 by
            // z -504..-417 and its twelve-block drape ring x 8,567..8,738 by z -516..-405: no tree column (no leaf
            // and no log, Mirkwood or Fangorn oak) and no water in either, ground 140..146 of mud, every column
            // solid. The ring clears the tree line by one block on two sides - the leaves at 8,593..8,595, -404 to
            // the south and the wood at 8,739, -409..-404 to the east - so one block further south or east would
            // put leaves in the ring. The y is the base course the seat puts the town's own ground on.
            Map.entry(Sites.STONEYFORD, new BlockPos(8579, 143, -504)),
            // Stoneyford's name, at the middle of its footprint - 74 east and 44 south of the corner, on the
            // village's own ground. The owner finalized the town's arrival block on 20 December 2026 as
            // 8,646, 144, -502, inside the north gate; that is `Marks.VISITED` `stoneyford`, which outranks
            // this pin for /tmtp and the banner, so this stands only where no mark is read.
            Map.entry("stoneyford", new BlockPos(8653, 143, -460)),
            // Stoneyford's milestone, finalized by the owner on 20 December 2026: 8,651, 143, -509, five north
            // of the north wall on the town's approach. The column's own top is mud at 143, so `Sites.stoneAt`
            // stands the stone in the air over it, at 8,651, 144, -509, in every world.
            Map.entry(Sites.STONEYFORD + ".stone", new BlockPos(8651, 143, -509)),
            // Aragorn's stand on the porch of the main house in Rivendell, walked by the owner on 19 December 2026:
            // the air block he stood in at 6,862, 249, -3,568 over the quartz floor at 6,862, 248, -3,568, looking
            // west. `Campaign.keepAragorn` reads this key for chapter three's first page and falls back to the
            // Departure mark at 6,509, 158, -3,716 only where no such pin stands.
            Map.entry("aragorn", new BlockPos(6862, 249, -3568)),
            // Guthwine's stand in Mitheithel's camp, walked by the owner on 20 December 2026: the air block at
            // 4,895, 130, -4,023, two east and one south of the camp's middle, over coarse dirt at 129 in the
            // camp's own yard. `Campaign.keepAtSite` reads this pin before the stand offset {0, 4}.
            Map.entry("guthwine", new BlockPos(4895, 130, -4023)),
            // Manwyn's stand in Stoneyford, walked by the owner on 20 December 2026: the air block at
            // 8,615, 150, -434, the apothecary's raised floor in the town's south-west quarter (the planks are
            // at 149). `Campaign.keepAtSite` reads this pin before the stand offset {2, 12}.
            Map.entry("manwyn", new BlockPos(8615, 150, -434)),
            // Mitheithel, the hidden Ranger refuge of the South Downs, pinned on 20 December 2026 from the owner's
            // point at 4,928, 130, -4,031. Read back out of the Chapter 2 save: the Eregion wood there is dense
            // canopy (1,889 of the 1,900 footprint columns have a crown over them, tops to 145) on ground that falls
            // gently south, 128..130 under the camp and 127..131 across the twelve-block ring, all grass, coarse
            // dirt and a flat stone outcrop, with no water. The flattest 50 x 38 footprint within 72 blocks of the
            // owner's point has a relief of two blocks, here 36 blocks west of it: corner 4,868, -4,043, centre
            // 4,893, -4,024, south gate at 4,893, -4,006. The y is the base course the doorway seat puts the camp's
            // ground on (the gate's own ground, two under the highest column of the footprint). The camp is an
            // ordinary scenery build on the camp drape's dome, so the canopy stays over it.
            Map.entry(Sites.MITHEITHEL_CAMP, new BlockPos(4868, 128, -4043)),
            // Mitheithel's name, at the middle of its footprint - 25 east and 19 south of the corner, on the
            // camp's own ground. The owner finalized the camp's arrival block on 20 December 2026 as
            // 4,894, 129, -4005, the air block outside the south gate where the road ends; that is
            // `Marks.VISITED` `mitheithel`, which outranks this pin for /tmtp and the banner.
            Map.entry("mitheithel", new BlockPos(4893, 128, -4024)),
            // Mitheithel's milestone, finalized by the owner on 20 December 2026: 4,892, 129, -4004, the block
            // beside the south gate the camp's own stone already took in the Chapter 2 save (grass at 128 under
            // a milestone facing south). Pinned so every world stands it on the block the owner walked.
            Map.entry(Sites.MITHEITHEL_CAMP + ".stone", new BlockPos(4892, 129, -4004)),
            // The dead stones, on the low ground round Dol Guldur's main keep where the owner set them on 20
            // December 2026: the six lifeless watching-stones and one broken plinth built into the fortress cut in
            // its north hollow (local x 122..165, z 51..66; world 9,322..9,365, -661..-646). The pin is that
            // hollow's floor at 9,348, 140, -649 (local 148, 63; stone at 139) - the middle of the 32-block place
            // circle page 3-6 walks to, with every stone within 26 blocks of it. `Places.knownGround` reads it,
            // so the `deadstones` ground needs no survey.
            Map.entry("deadstones", new BlockPos(9348, 140, -649)),
            // Narmos's stand at Dol Guldur, walked by the owner on 20 December 2026: the air block at
            // 9,320, 174, -615 over mossy dark stone bricks at 173, in the ruined courtyard of the keep
            // (he read it from the roof at 9,320, 175, -615, facing west). `Campaign.keepNarmos` reads this
            // pin for Narmos and musters his three Angmar guards on the open floor round it; the old
            // Dol Guldur mark at 9,230, 167, -645 is the fallback only where no pin stands.
            Map.entry("narmos", new BlockPos(9320, 174, -615))
            // Chapter one is all of it. What is left is chapter two's four and the last act's two.
    ));

    /**
     * The pins this world has been told about, by key. A world pin wins over a source pin: the ground
     * of the world in front of the scout is the ground that matters there, and a pack update that moves
     * a source pin should not drag a world's own choice out from under it.
     */
    private static final Map<String, BlockPos> PINNED = new LinkedHashMap<>();
    /** What {@link #instance} answers with when there is no server to hold a file. */
    private static final Pins NO_SERVER = new Pins(false);

    /** One location as a world's file holds it: the key the code asks with, and the block. */
    public record Pin(String key, BlockPos at) {
        static final Codec<Pin> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("key").forGetter(Pin::key),
                BlockPos.CODEC.fieldOf("at").forGetter(Pin::at)
        ).apply(instance, Pin::new));
    }

    public static final Codec<Pins> CODEC = Pin.CODEC.listOf().xmap(Pins::from, Pins::toList);

    public static final SavedDataType<Pins> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", SAVE_DATA_NAME), Pins::new, CODEC);

    /** A world with no pins file starts with nothing pinned by hand, and forgets the last world's. */
    private Pins() {
        this(true);
    }

    /** A stand-in for a level with no server behind it, which neither reads nor clears anything. */
    private Pins(boolean fresh) {
        super();
        if (fresh) PINNED.clear();
    }

    /**
     * The block a location was pinned to, or null when it has not been scouted yet - which is the
     * answer for every location on a fresh checkout, and leaves the drawing to speak.
     * <p>
     * The world is read first and the file second, so a spot chosen in this world is not overruled by
     * one written into the build.
     */
    @Nullable
    public static BlockPos at(@Nullable Level level, @Nullable String key) {
        if (key == null) return null;
        if (level != null) {
            instance(level);
            BlockPos here = PINNED.get(key);
            if (here != null) return here;
        }
        return SOURCE.get(key);
    }

    /**
     * One spot a piece stands at, and the way it is turned there: the wall run is 18 long and 6 deep, so a side that
     * runs north to south is the same piece turned a quarter.
     */
    public record Spot(BlockPos pos, Rotation turn) {}

    /**
     * One stretch of a curtain wall: the line its runs stand along, and the way each run is turned there.
     * <p>
     * A side runs from one corner of the wall to the next. A run stands every {@link #step} blocks along it and the
     * last is planted on the far end, so a side stops on its corner and the next side begins there - the corners are
     * not counted off by hand and cannot drift from the lines they belong to. The wall is the first field: a wall's
     * foot is stepped as one ring, and a side of one wall is never smoothed into a side of the other. A line with no
     * length is one piece at
     * one spot, a gate or a bastion or a hold mouth, and is walked as the single spot it is.
     * <p>
     * The y is not here. The ground says it: {@code Sites.curtain} reads the highest ground under each run's own
     * turned footprint, which is what the hand table used to carry, so a run stands on the ground it crosses and no
     * number can go stale when the country is made again. A plain run and a bastion are then draped, column by
     * column, to the ground under each column, so the wall follows the contour and not just its runs.
     */
    public record Line(String wall, int fromX, int fromZ, int toX, int toZ, int step, Rotation turn) {
        /** One piece standing at one spot, turned there. */
        static Line at(String wall, int x, int z, Rotation turn) {
            return new Line(wall, x, z, x, z, 1, turn);
        }

        /** The corners this line plants, from its start to its far end. The y is filled in from the world. */
        List<BlockPos> walked() {
            List<BlockPos> out = new ArrayList<>();
            int length = Math.max(Math.abs(toX - fromX), Math.abs(toZ - fromZ));
            int sx = Integer.signum(toX - fromX);
            int sz = Integer.signum(toZ - fromZ);
            for (int along = 0; along <= length; along += step) {
                out.add(new BlockPos(fromX + sx * along, 0, fromZ + sz * along));
            }
            // The far end is planted whatever the step: a side stops on its corner and not a stride short of it.
            if (length > 0 && length % step != 0) out.add(new BlockPos(toX, 0, toZ));
            return out;
        }
    }

    /**
     * The walls that are walked rather than listed, by the key each piece is laid under.
     * <p>
     * A curtain is a box: four sides, each a line, and a bastion on every corner. Written as lines, the runs of a side
     * come from the side itself, so a wall is one number to move rather than twenty-seven, and a side that grows or
     * shrinks grows by itself. The heights were the hand table's work and are now the world's: each run stands on the
     * highest ground under its own footprint, before {@link #stepped} brings a side into one line.
     * <p>
     * Two curtains and two single pieces. Urugarth's front is the corner, the run, the gate and the tower at z -7,820,
     * and this is its yard behind: the west and east returns, which start on the front's own row and run south to the
     * line at z -7,750. Himbar's wall closes a 143 by 108 box
     * behind its gate, its north side in two stretches with the seventy-four block gate between them. The hold mouth
     * is here because it is a template whose key already holds Urugarth's own gate pin, turned half about because its
     * slope falls the other way; a turned piece is laid by this table and not by {@link #at}, which carries no turn.
     */
    private static final Map<String, List<Line>> LINES = Map.of(
            "tolkienmobs:carndum/carn_dum_wall_run", List.of(
                    // Urugarth's yard, a run every twelve: the returns are a quarter turn each and turned one about the
                    // other - a quarter turn one way faces east, the same quarter the other way faces west - so the
                    // long face that looks out of one side looks out of the other. The sixth run of each side stands
                    // on the line's far end without a stride to spare.
                    new Line("urugarth", 4114, -7820, 4114, -7768, 12, Rotation.COUNTERCLOCKWISE_90),
                    new Line("urugarth", 4225, -7820, 4225, -7768, 12, Rotation.CLOCKWISE_90),
                    new Line("urugarth", 4114, -7750, 4213, -7750, 12, Rotation.NONE),
                    // Himbar's box: the north side either side of its gate, the south side in one line, and the two
                    // returns. Opposite sides are turned half about from each other, so both show a face outward.
                    new Line("himbar", 4446, -8002, 4468, -8002, 18, Rotation.NONE),
                    new Line("himbar", 4542, -8002, 4577, -8002, 18, Rotation.NONE),
                    new Line("himbar", 4446, -7894, 4577, -7894, 18, Rotation.CLOCKWISE_180),
                    new Line("himbar", 4446, -7996, 4446, -7911, 18, Rotation.COUNTERCLOCKWISE_90),
                    new Line("himbar", 4589, -7996, 4589, -7911, 18, Rotation.CLOCKWISE_90),
                    // A trial of the drape, 10 December 2026: one run on the shelf's west foot, where the ground falls
                    // six courses across the footprint. It stands outside the box the owner lays by hand, so the
                    // curtain pass raises it; remove this line once the drape has been seen.
                    Line.at("trial", 3582, -8352, Rotation.NONE)),
            "tolkienmobs:carndum/carn_dum_wall_corner", List.of(
                    // The corners of both boxes: Urugarth's two south ones and Himbar's four. A bastion is 18 by 18
                    // and swallows the first run of each side it joins, so the runs need no moving. Urugarth's north
                    // corners take no bastion: its front row closes them with the corner bastion at 4,120 and the tower
                    // at 4,212, and the returns start on that row.
                    Line.at("urugarth", 4114, -7750, Rotation.NONE),
                    Line.at("urugarth", 4213, -7750, Rotation.NONE),
                    Line.at("himbar", 4446, -8002, Rotation.NONE),
                    Line.at("himbar", 4577, -8002, Rotation.NONE),
                    Line.at("himbar", 4446, -7905, Rotation.NONE),
                    Line.at("himbar", 4577, -7905, Rotation.NONE)),
            "tolkienmobs:carndum/carn_dum_wall_gate", List.of(
                    // Himbar's gate, in the gap the north side leaves for it.
                    Line.at("himbar", 4486, -8002, Rotation.NONE),
                    // Urugarth's gate on its north front, turned half about so its passage opens south, toward the ring's
                    // gate at 4,189, -7,696: that is the way a walker comes onto the pad, and unturned the passage opens
                    // north onto the open shelf away from it.
                    Line.at("urugarth", 4156, -7820, Rotation.CLOCKWISE_180)),
            "tolkienmobs:carndum/carn_hold_mouth", List.of(
                    // Dan Gurch's hold mouth, the second place for a template whose key already holds Gath Wor's: the
                    // face points south, so the gate is at the far end of the box from this corner, and the seat reads
                    // the ground at the doorway rather than here.
                    Line.at("dan-gurch", 4384, -6929, Rotation.CLOCKWISE_180)));

    /** Every line a key stands along, by key. A key that stands once has one line of no length. */
    public static Map<String, List<Line>> lines() {
        return LINES;
    }

    /**
     * How many courses one run of a side may stand above or below the run beside it.
     * <p>
     * The table's heights are the highest ground under each run's own footprint, and a footprint that catches a bump
     * can read three or four courses over the run before it. A wall laid that way jumps: Urugarth's west return climbs
     * 91, 92, 92, 93, 94, 94, 95, 96, 99, 101, 103, 105 and the east return reaches 106, 107, 108, 110, 113, 116, 119,
     * 120, so two runs in five stand at a different height by more than a course. Two is the step a wall of this height
     * wears when it is built on a slope.
     */
    private static final int STEP = 2;

    /**
     * How far a stepped run may stand over its own ground, in blocks.
     * <p>
     * A run lifted to smooth the line has its bed filled under it, and the bed under a curtain piece reaches six
     * courses ({@code Sites.UNDERPIN_DEPTH}). A lift deeper than that would hang the piece, so the ground wins: where a
     * side climbs faster than that over a cliff, the wall keeps the ground's own jump.
     */
    private static final int LIFT_MAX = 6;

    /**
     * How far apart two spots of one line may stand and still be runs of the same stretch of wall, in blocks.
     * <p>
     * A run is eighteen long and the table steps it every twelve, so neighbours of one wall stand twelve apart. A
     * gate or a bastion breaks the line, and the runs on the far side of it are their own line: Himbar's north wall
     * has a seventy-four block gap where its gate stands, and smoothing across that would lift a run for a run it
     * does not touch.
     */
    private static final int NEIGHBOUR = 24;

    /**
     * The same spots, with each side's heights brought into one stepped line.
     * <p>
     * A side is one turn on one line - every run of it turned the same way, so every run shares the coordinate the
     * side does not run along. The runs are sorted along the side and their heights raised until no run stands more
     * than {@link #STEP} courses above or below the one beside it. Heights are only ever raised and never lowered, so a
     * run never goes into its own ground; the lift is taken up by the bed under it instead, which is the dip the owner
     * asked the fill to take. A run lifted further than {@link #LIFT_MAX} is put back on its own ground, because its
     * bed does not reach further than that.
     * <p>
     * A key with one spot on a side - a gate, a hold mouth, a lone bastion - comes back unchanged, so this cannot move
     * anything the table stands once.
     */
    public static List<Spot> stepped(List<Spot> spots) {
        if (spots.size() < 2) return spots;
        List<Spot> out = new ArrayList<>(spots.size());
        for (List<Spot> side : sides(spots)) {
            int count = side.size();
            int[] ground = new int[count];
            int[] height = new int[count];
            for (int i = 0; i < count; i++) {
                ground[i] = side.get(i).pos().getY();
                height[i] = ground[i];
            }
            // Raise the lower of each pair until the whole side steps. Heights only go up, so this settles.
            boolean moved = true;
            while (moved) {
                moved = false;
                for (int i = 0; i < count - 1; i++) {
                    if (!near(side.get(i), side.get(i + 1))) continue;
                    if (height[i] < height[i + 1] - STEP) {
                        height[i] = height[i + 1] - STEP;
                        moved = true;
                    }
                    if (height[i + 1] < height[i] - STEP) {
                        height[i + 1] = height[i] - STEP;
                        moved = true;
                    }
                }
            }
            for (int i = 0; i < count; i++) {
                BlockPos pos = side.get(i).pos();
                int y = Math.min(height[i], ground[i] + LIFT_MAX);
                out.add(new Spot(new BlockPos(pos.getX(), y, pos.getZ()), side.get(i).turn()));
            }
        }
        return out;
    }

    /** The spots split into the sides they run along, each side sorted the way it runs. */
    private static List<List<Spot>> sides(List<Spot> spots) {
        List<List<Spot>> sides = new ArrayList<>();
        for (Spot spot : spots) {
            List<Spot> side = null;
            for (List<Spot> candidate : sides) {
                if (sameSide(candidate.get(0), spot)) {
                    side = candidate;
                    break;
                }
            }
            if (side == null) {
                side = new ArrayList<>();
                sides.add(side);
            }
            side.add(spot);
        }
        for (List<Spot> side : sides) {
            boolean eastWest = eastWest(side.get(0).turn());
            side.sort((a, b) -> Integer.compare(eastWest ? a.pos().getX() : a.pos().getZ(),
                    eastWest ? b.pos().getX() : b.pos().getZ()));
        }
        return sides;
    }

    /** Whether a run turned this way runs east to west, so its side is named by its z rather than its x. */
    private static boolean eastWest(Rotation turn) {
        return turn == Rotation.NONE || turn == Rotation.CLOCKWISE_180;
    }

    /** Whether two spots stand close enough along their line to be runs beside each other. */
    private static boolean near(Spot a, Spot b) {
        int gap = Math.abs(eastWest(a.turn()) ? a.pos().getX() - b.pos().getX()
                : a.pos().getZ() - b.pos().getZ());
        return gap <= NEIGHBOUR;
    }

    /** Whether two spots are runs of the same side: the same turn, on the same line. */
    private static boolean sameSide(Spot a, Spot b) {
        if (a.turn() != b.turn()) return false;
        return eastWest(a.turn()) ? a.pos().getZ() == b.pos().getZ() : a.pos().getX() == b.pos().getX();
    }

    /** Pins a location in this world, replacing one of the same key, and answers where it went. */
    public static BlockPos set(Level level, String key, BlockPos at) {
        Pins store = instance(level);
        PINNED.put(key, at);
        store.setDirty();
        return at;
    }

    /** Forgets this world's pin for a key, and answers whether there was one to forget. */
    public static boolean remove(Level level, String key) {
        Pins store = instance(level);
        if (PINNED.remove(key) == null) return false;
        store.setDirty();
        return true;
    }

    /** Every pin this world has been told about, in the order they were given. */
    public static List<Pin> pinned(Level level) {
        instance(level);
        List<Pin> pins = new ArrayList<>(PINNED.size());
        for (Map.Entry<String, BlockPos> row : PINNED.entrySet()) {
            pins.add(new Pin(row.getKey(), row.getValue()));
        }
        return pins;
    }

    /** How many pins hold for every world, which is what a pack ships with. */
    public static int sourced() {
        return SOURCE.size();
    }

    /** The keys a pack already pins, for a command that lists what is set without being asked. */
    public static List<String> sourceKeys() {
        return List.copyOf(SOURCE.keySet());
    }

    /** How a key stands, as a checklist reads it. */
    public enum State {
        /** Pinned in this world, by {@code /tmpin} or by a scout standing on the ground. */
        WORLD,
        /** Pinned in the build, so every world has it whether anybody walked one or not. */
        SOURCE,
        /** Not pinned, so the drawing decides where it goes. */
        NONE
    }

    /**
     * One piece of ground the pages ask for: the key a pin would be written under, and what it is.
     */
    public record Need(String key, String what) {
    }

    /**
     * The ground the campaign's pages ask for, in the order a chapter reaches it: every location either
     * chapter names, as a name to be announced or a building to be raised.
     * <p>
     * It is a checklist rather than a placement. Nothing here places anything, and a key without a pin
     * is surveyed from the drawing exactly as it always was, so this list cannot break a world that
     * ignores it - what it does is say how much of the map has actually been walked, which is otherwise
     * only knowable by reading two chapters of pages and remembering which ones needed ground.
     * <p>
     * The four quarries that are stood up ahead of the player rather than at a place - the Giant,
     * Ulmug's goblins, Dugorim and the Rider - are not here, because they are not ground anybody
     * chooses; the Dragon Wight's ground is the pinned heath in {@link #SOURCE} above.
     */
    private static final List<Need> NEEDED = List.of(
            new Need("rivendell", "Rivendell - Elrond, Glorfindel and Legolas"),
            new Need("thorenhad", "Thorenhad - Elladan's camp"),
            new Need("barachen", "Barachen's fire"),
            new Need("ford", "the ford the beryl is carried to"),
            new Need("keystone", "the Key-stone's vault in the cave beside Gundabad"),
            new Need("carndum", "Carn Dum"),
            new Need(Sites.ELLADAN_CAMP, "Elladan's camp at Thorenhad"),
            new Need(Sites.WOOD_RUIN, "the wood ruin the black horse lies in"),
            new Need(Sites.TROLL_CAVE, "Bandrith's cave"),
            new Need(Sites.TROLL_CAVE_2, "Hoklond's cave"),
            new Need(Sites.TROLL_CAVE_3, "Sholdroth's cave"),
            new Need(Sites.TROLL_CAVE_4, "Matuna's lair"),
            new Need(Sites.GLOIN_CAMP, "Gloin's camp at the pass mouth"),
            new Need(GoblinCave.PIN, "the goblin fires of the Pinnath Fenui"),
            new Need(Sites.GUNDABAD, "Gundabad"),
            new Need(Sites.BOSS_CASTLE, "the Witch-king's castle"),
            new Need(Sites.BOSS_ARENA, "the arena beneath it"));

    /** The ground the pages ask for, in the order they reach it. */
    public static List<Need> needed() {
        return NEEDED;
    }

    /**
     * How a key stands: pinned in this world, pinned for every world, or left to the drawing. The same
     * order {@link #at} reads, so a checklist and a placement cannot disagree about what is pinned.
     */
    public static State state(@Nullable Level level, String key) {
        if (level != null) {
            instance(level);
            if (PINNED.containsKey(key)) return State.WORLD;
        }
        return SOURCE.containsKey(key) ? State.SOURCE : State.NONE;
    }

    // ---- plumbing ----

    private static Pins instance(Level level) {
        if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            ServerLevel overworld = serverLevel.getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) return overworld.getDataStorage().computeIfAbsent(TYPE);
        }
        return NO_SERVER;
    }

    private static List<Pin> toList(Pins store) {
        List<Pin> pins = new ArrayList<>(PINNED.size());
        for (Map.Entry<String, BlockPos> row : PINNED.entrySet()) {
            pins.add(new Pin(row.getKey(), row.getValue()));
        }
        return pins;
    }

    private static Pins from(List<Pin> pins) {
        PINNED.clear();
        for (Pin pin : pins) {
            PINNED.put(pin.key(), pin.at());
        }
        // Read without clearing: the map was just filled from the file.
        return new Pins(false);
    }
}
