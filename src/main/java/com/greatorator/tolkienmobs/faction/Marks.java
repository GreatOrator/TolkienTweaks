package com.greatorator.tolkienmobs.faction;

import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The block each build is walked to: the point a caller means when they ask for a build by name.
 * <p>
 * A pin is where a build is planted - the corner of a template, the low corner of a cut - and a corner is the right
 * answer for a hand laying the thing and the wrong answer for a player being sent to it: an arrow at a corner points
 * at a wall, and a jump lands outside the door. The owner walked every build in the test world and stood on the block
 * they would arrive at - the doorway, the gate, the edge of the camp - and those blocks are written here, once, read by
 * the two things that point somebody at a build: {@code /tmtp}, which puts the caller on the block, and the page's own
 * needle, which shows the way to it.
 * <p>
 * A mark is not a pin, and it never moves a build. A pin seats a template on the ground; a mark only says where a
 * traveller is set down - so a world that already stands its camps where it stands them gets the corrected doorway in
 * front of the same camp, and nothing is raised a second time to gain it.
 * <p>
 * The keys are the ones the commands already ask with: a place's catalogue id where the name is the catalogue's, and a
 * structure's template id where the name is a build's. A name typed as a build's own last word -
 * {@code troll_cave} for {@code tolkienmobs:key_structures/troll_cave} - is matched the way a pin's name is, so the
 * word that finds the build finds its mark.
 */
public final class Marks {
    /**
     * The block the owner stood on at each build, keyed as the command asks.
     * <p>
     * The y is a player's own feet, which is what a jump uses as given. Every number was a block somebody walked to,
     * so the only way one is moved by hand is by walking the new one - except that the drawing under them was re-based
     * on 24 November 2026 (black at y 0, white at 318, water at 25), where a block is no longer where it was: each one
     * was re-read as the drawn ground of its own column, one over it, and the columns are the ones that were walked.
     * Rivendell's is untouched because the city is off, and Gundabad's is the gate's own ground rather than the
     * country's, which did not move.
     */
    private static final Map<String, BlockPos> VISITED = new LinkedHashMap<>(Map.ofEntries(
            // The city's own milestone, which is the block a page's needle aims at and a caller arrives on. The mark
            // walked on 4 December 2026 - 6,591, 198, -3,465 - was inside the valley before the city was re-sited on
            // 8 December 2026, and the save now holds bare cobblestone at 197 under it, with no city at all: every
            // page that names the valley pointed at that hillside. The stone at 6,881, 212, -3,512 is the city's, so
            // the needle, the board and the jump all arrive at one block; the mark is the air over the stone.
            Map.entry("rivendell", new BlockPos(6881, 213, -3512)),
            // The Shire's village, on the ground inside it rather than at the middle of the footprint its cut was taken
            // in: a board's distance and a jump are both measured from where a player can stand. Walked again on
            // 4 December 2026 at 1056, 85, -2721, in the village the 26 November cut raised by the pond; the old mark
            // at -150, 67, -382 was the village the re-base moved away from, two thousand blocks south-west of this.
            Map.entry("hobbiton", new BlockPos(1056, 85, -2721)),
            // The Eastfarthing's village and the town on the East Road, both walked on 4 December 2026. Bucklebury's
            // only other writing is the ground its pin holds (1,380, 95, -3,432, the east bank below the Brandywine
            // crossing), so this mark is the whole of where a caller arrives - and it is 246 north of that, which is
            // one thing to look at in a world. Bree's pin is the block its cut was laid from; this is the town's own
            // ground, ten west and seven north of Barliman, and both came down 24 with the town on 8 December 2026.
            Map.entry("bucklebury", new BlockPos(1383, 98, -3184)),
            Map.entry("bree", new BlockPos(2276, 107, -3322)),
            // The inn on the East Road, at the ground he stood on inside the village the world raises there.
            Map.entry("forsakeninn", new BlockPos(3411, 153, -2740)),
            // The hilltop, on the crown the 121-square cut raised rather than at the name pin's 146, which is the
            // ground that cut was seated on.
            Map.entry("weathertop", new BlockPos(3243, 182, -2812)),
            // Dol Guldur: the fortress is cut rather than templated, so it had no mark at all and /tmtp had no answer
            // for it. The owner walked the courtyard on the final list - 9,230, 167, -645, inside the 224-square the
            // cut is planted over. The pin is the corner the pass lays from, which would put a caller on the hill.
            Map.entry(DolGuldur.NAME, new BlockPos(9230, 167, -645)),
            // Michel Delving, the Shire's chief town, walked on 4 December 2026 at 143, 100, -2746 - 183 east and six
            // north of the corner its cut is pinned from (-40, 104, -2740), which is why the jump is the mark and the
            // corner stays the pin. Its first line in the owner's list was Bree's block to the digit; this one is its
            // own, and it is the block the town is announced at as well.
            Map.entry("micheldelving", new BlockPos(143, 100, -2746)),
            // Thorenhad, which is Elladan's camp: the place's name and the build's name are the same ground, and the
            // walk the chapter makes is to the camp's own door.
            Map.entry("thorenhad", new BlockPos(4647, 117, -3315)),
            Map.entry(Sites.ELLADAN_CAMP, new BlockPos(4647, 117, -3315)),
            // Barachen's fire: the camp's doorway, which the place's name is announced at as well.
            Map.entry("barachen", new BlockPos(4819, 120, -2887)),
            Map.entry(Sites.BARACHENS_CAMP, new BlockPos(4819, 120, -2887)),
            // The ruin the black horse lies in, at the wall a page sends a player to.
            Map.entry(Sites.WOOD_RUIN, new BlockPos(4787, 121, -3059)),
            // The stone's three crags and Matuna's lair, each at the ground just outside its tunnel mouth: an arrow to a
            // crag is an arrow to its way in, and the way in is two courses south of the south face on the mouth's own
            // column. Re-walked on 6 December 2026 with the rest of the chapter's ground, and the roads re-laid to the
            // same blocks - so the mark and the road's head are one block. The pins are untouched, and every crag's
            // mouth is its pin's x + 16 and z + 34, which is what the four numbers below are.
            Map.entry(Sites.TROLL_CAVE, new BlockPos(4476, 115, -2443)),
            Map.entry(Sites.TROLL_CAVE_2, new BlockPos(4584, 117, -2477)),
            Map.entry(Sites.TROLL_CAVE_3, new BlockPos(4524, 117, -2395)),
            Map.entry(Sites.TROLL_CAVE_4, new BlockPos(4649, 122, -3047)),
            // Glóin's camp at the east mouth of the pass: its doorway, which the catalogue's name for the camp and the
            // camp's own template both answer with. On the owner's final scouting list: 8,229, 181, -3,654, the course
            // a caller stands in at the door. The drawn ground at the column reads 179, so the camp's seat puts its
            // floor on 180 and this is the block over it; the 224 written here on 5 December was the floor of the
            // world the camp was first stood in, and a jump to it now lands forty-three blocks over this camp.
            Map.entry("gloin", new BlockPos(8229, 181, -3654)),
            Map.entry(Sites.GLOIN_CAMP, new BlockPos(8229, 181, -3654)),
            // The goblin fires, at the way in the owner sited them at on 4 December 2026 and walked on 5 December:
            // 7,177, 266, -3,987, two blocks west of the door on the snow shelf outside it. It replaces the block read
            // off the drawing five west of the door, which topped at 267 and was never stood on.
            Map.entry("goblins", new BlockPos(7177, 266, -3987)),
            // The shelter camp beyond that door: the shelf outside its mouth, 7,220, 275, -3,978, walked on
            // 5 December 2026. Its pin is the cut's own corner - two east and twelve south of this, in the rock - so
            // the mark is what puts a caller on the ground the camp opens onto.
            Map.entry("sheltercave", new BlockPos(7220, 275, -3978)),
            // Gundabad: the hold's own gate ground rather than the corner of its 122 by 183 plan, so a jump arrives at
            // the way in and a board measures to the door.
            Map.entry("gundabad", new BlockPos(5578, 190, -6833)),
            Map.entry(Sites.GUNDABAD, new BlockPos(5578, 190, -6833)),
            // The High Fells, in the Misty Mountains: the snow shelf in front of the embedded tower's doorway,
            // three blocks west of the rock face, where the opening at 7,020, 275..276, -5,423 meets the shelf.
            // Both the name and the template's own key arrive there rather than on the pin, which is the tower's
            // low corner inside the mountain.
            Map.entry("highfells", new BlockPos(7016, 275, -5423)),
            Map.entry(Sites.HIGH_FELLS, new BlockPos(7016, 275, -5423)),
            // Carn Dum town, walked by the owner on 18 December 2026 at 4,240, 147, -7,889 inside the castle town.
            // The place name, its banner and `/tmtp carndum` arrive here; the old apron pin still stands the garrison.
            Map.entry("carndum", new BlockPos(4240, 147, -7889)),
            // Stoneyford and Mitheithel, finalized by the owner on 20 December 2026. Stoneyford's is the air
            // block inside its north gate, 8,646, 144, -502, over the town road's cobblestone at 143: the block
            // the road from the east-west road comes in on. Mitheithel's is the air block outside its south
            // gate, 4,894, 129, -4005, over coarse dirt at 128: the block the road planned_5205_-4014_4894_-4005
            // ends on. Both are written under the place's name and under the build's template, the way Gloin's
            // camp is, and outrank the name pins for Places and /tmtp; the pins keep planting the builds.
            Map.entry("stoneyford", new BlockPos(8646, 144, -502)),
            Map.entry(Sites.STONEYFORD, new BlockPos(8646, 144, -502)),
            Map.entry("mitheithel", new BlockPos(4894, 129, -4005)),
            Map.entry(Sites.MITHEITHEL_CAMP, new BlockPos(4894, 129, -4005)),
            // The Moria gates, on the blocks the owner gave on 21 December 2026 as their proper coordinates for
            // tmtp, milestones and quests. The east gate's block is the air over the cobblestone at the lake-side
            // foot of the ramp (6,783, 178, -810); the west gate's is the air at the arch front on the apron (over
            // the snow block at 5,927, 180, -443), the threshold course. The pins stay where the templates are
            // planted; these are the blocks a caller is set down on.
            Map.entry(Sites.MORIA_EAST_GATE, new BlockPos(6783, 179, -810)),
            Map.entry(Sites.MORIA_WEST_GATE, new BlockPos(5927, 181, -443))
    ));

    private Marks() {
    }

    /**
     * The block walked on a place or a build, or null when nobody has marked one - which is every name but the
     * twenty-two below, and the answer that leaves the pin and the drawing to speak for the rest.
     */
    @Nullable
    public static BlockPos at(@Nullable String name) {
        if (name == null || name.isEmpty()) return null;
        BlockPos exact = VISITED.get(name);
        if (exact != null) return exact;
        for (Map.Entry<String, BlockPos> row : VISITED.entrySet()) {
            if (tail(row.getKey()).equals(name)) return row.getValue();
        }
        return null;
    }

    /** A key's last word, as {@code /tmtp} reads a build: {@code tolkienmobs:key_structures/troll_cave} is its own. */
    private static String tail(String key) {
        int cut = Math.max(key.lastIndexOf('/'), key.lastIndexOf(':'));
        return cut < 0 ? key : key.substring(cut + 1);
    }
}
