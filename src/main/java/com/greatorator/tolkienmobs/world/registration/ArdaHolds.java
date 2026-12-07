package com.greatorator.tolkienmobs.world.registration;

/**
 * The pads the Fasach steadings and their barns stand on, as rectangles over the drawing.
 *
 * <p>A pad is not a district: {@link ArdaDistricts} holds what the ground is grown with, and this holds the
 * ground it must not be grown with. Each was read with {@code arda_scout} as the flattest dry square in its
 * belt that holds the piece's footprint, and each piece stands on its middle, so a pad is exactly the ground
 * the steading is due - the farmhouse's 20 square, the second farmhouse's 18 by 19, the cottage's 16 by 9,
 * and the two barns' 26 by 15 and 19 by 17.
 *
 * <p>{@code FieldFeature} asks this before it lays a field. A holding is stood on its pad from the clock
 * rather than out of the chunk, so the ground under a piece is grown before there is a piece to see, and a
 * field laid there is one the steading has to stand in. The raise cannot clear it instead: the cut inside a
 * footprint starts at the build's floor, so a furrow under a floor is only buried, and the ring round a
 * build only takes what stands over its roofline, which a furrow or a hedge one course high is not.
 *
 * <p>The pads live here rather than in a tool so that one line moves a piece and the next run of
 * {@code tools/carn_fasach_view.py} draws the ground that moved with it, the way {@code ArdaDistricts} is
 * read by {@code tools/arda_districts.py}.
 */
public final class ArdaHolds {
    private ArdaHolds() {
    }

    /** One piece's pad: the piece, the block at the pad's middle, and the pad's size. */
    public enum Yard {
        FALROID_FARMHOUSE("carn_dum_farmhouse", 3738, -7870, 20, 20),
        LARRAN_FARMHOUSE("carn_dum_farmhouse_2", 3689, -7519, 18, 19),
        LARRAN_COTTAGE("carn_dum_farmhouse_3", 3652, -7462, 16, 9),
        LARRAN_BARN("carn_dum_barn_2", 3678, -7458, 26, 15),
        FALROID_BARN("carn_barn", 3761, -7837, 19, 17);

        private final String piece;
        private final int centreX;
        private final int centreZ;
        private final int width;
        private final int depth;

        Yard(String piece, int centreX, int centreZ, int width, int depth) {
            this.piece = piece;
            this.centreX = centreX;
            this.centreZ = centreZ;
            this.width = width;
            this.depth = depth;
        }

        public String piece() {
            return this.piece;
        }

        public int width() {
            return this.width;
        }

        public int depth() {
            return this.depth;
        }

        /** The pad's first column: the middle less half its width, rounded down. */
        public int west() {
            return this.centreX - this.width / 2;
        }

        /** The pad's first row: the middle less half its depth, rounded down. */
        public int north() {
            return this.centreZ - this.depth / 2;
        }

        public int east() {
            return this.west() + this.width - 1;
        }

        public int south() {
            return this.north() + this.depth - 1;
        }

        /** Whether a rectangle of ground touches this pad. */
        public boolean touches(int west, int north, int east, int south) {
            return west <= this.east() && this.west() <= east
                    && north <= this.south() && this.north() <= south;
        }
    }

    /** Whether a rectangle of ground touches any holding's pad. */
    public static boolean touches(int west, int north, int east, int south) {
        for (Yard yard : Yard.values()) {
            if (yard.touches(west, north, east, south)) {
                return true;
            }
        }
        return false;
    }
}
