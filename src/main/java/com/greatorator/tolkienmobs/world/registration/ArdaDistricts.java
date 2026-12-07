package com.greatorator.tolkienmobs.world.registration;

import java.util.Locale;

/**
 * The districts the region sheet names inside Angmar, as rectangles over the drawing.
 *
 * <p>Arda's map answers one country for the whole of Angmar, and the sheet draws five other things inside
 * it: two farmland belts round the Fasach steadings, two pine belts on the slopes above them, and the marsh
 * that Malenhad sits in and Nan Vaithen is the water of. A country is half a kilometre a cell and cannot
 * carry any of that, so each is a rectangle of its own here, round the pin the sheet's sizes were read at:
 *
 * <p>| district | pin | ground | what it wants |
 * <p>|---|---|---|---|
 * <p>| Fasach-Falroid | 3760,-7860 | 111 | fields |
 * <p>| Fasach-Larran | 3700,-7500 | 104 | fields |
 * <p>| Gorochlad | 4050,-6900 | 124 | a pine belt |
 * <p>| Maechad | 4200,-6800 | 130 | a pine belt |
 * <p>| Malenhad and Nan Vaithen | 3648,-7040 / 3700,-7100 | 82 | the marsh |
 *
 * <p>The heights are `tools/arda_ground.py` reading the masks the game reads, which is why the marsh is
 * one rectangle and the farmland is two: Malenhad's pin and Nan Vaithen's are 100 blocks apart on ground
 * that barely moves a block across either, so they are one fen, while the two Fasachs are 400 apart and
 * sit 7 blocks apart in height - two steadings, two field belts.
 *
 * <p>The rectangles are sized a district about: 120 blocks square round a Fasach, which holds four or
 * five fields of the sizes {@code FieldFeature} lays; 120 round a pine pin, which is one stand on a slope;
 * and 180 by 160 over the fen, which is the marsh and not the upland either side of it. Nothing here
 * decides where a build stands - the pins do - it only decides what the ground is grown with.
 */
public final class ArdaDistricts {
    private ArdaDistricts() {
    }

    /** What a district is grown with, for the placement that asks. */
    public enum Group {
        FASACH,
        PINES,
        MARSH;

        public static Group byName(String name) {
            return valueOf(name.toUpperCase(Locale.ROOT));
        }

        /** The name the placement writes, lower case: the enum's own {@code name()} is final. */
        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** One district's rectangle, drawn over the pins the region sheet was read at. */
    public enum Place {
        FASACH_FALROID(Group.FASACH, 3700, -7920, 3820, -7800),
        FASACH_LARRAN(Group.FASACH, 3640, -7560, 3760, -7440),
        GOROCHLAD(Group.PINES, 3990, -6960, 4110, -6840),
        MAECHAD(Group.PINES, 4140, -6860, 4260, -6740),
        MALENHAD(Group.MARSH, 3560, -7120, 3740, -6960);

        private final Group group;
        private final int west;
        private final int north;
        private final int east;
        private final int south;

        Place(Group group, int west, int north, int east, int south) {
            this.group = group;
            this.west = west;
            this.north = north;
            this.east = east;
            this.south = south;
        }

        public Group group() {
            return this.group;
        }

        public int west() {
            return this.west;
        }

        public int north() {
            return this.north;
        }

        public int east() {
            return this.east;
        }

        public int south() {
            return this.south;
        }

        public boolean contains(int blockX, int blockZ) {
            return blockX >= this.west && blockX <= this.east
                    && blockZ >= this.north && blockZ <= this.south;
        }
    }

    /** Whether a column is grown with this group's ground. */
    public static boolean within(Group group, int blockX, int blockZ) {
        for (Place place : Place.values()) {
            if (place.group() == group && place.contains(blockX, blockZ)) {
                return true;
            }
        }
        return false;
    }

    /** The two Fasachs' field belts. */
    public static boolean inFasach(int blockX, int blockZ) {
        return within(Group.FASACH, blockX, blockZ);
    }

    /** Gorochlad's and Maechad's pine belts. */
    public static boolean inPineBelt(int blockX, int blockZ) {
        return within(Group.PINES, blockX, blockZ);
    }

    /** The marsh: Malenhad and the water Nan Vaithen is. */
    public static boolean inMarsh(int blockX, int blockZ) {
        return within(Group.MARSH, blockX, blockZ);
    }
}
