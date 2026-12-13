package com.greatorator.tolkienmobs.faction;

import java.util.List;
import net.minecraft.world.level.block.Rotation;

/**
 * Urugarth's compound, piece by piece, as the owner laid it on the shelf map on 13 December 2026.
 * <p>
 * He placed the compound in his editor and saved it back into {@code docs/images/carn-dum-compound-true-size.psd};
 * {@code tools/carn_compound_read.py} named all 80 of its layers, and {@code tools/carn_compound_decor.py} stood 16
 * fittings on the result. This table is those two lists: the streets, the keep, the house block, the barracks, the
 * stores and the east ground, then the arches, the braziers, the banner posts and the bone piles.
 * <p>
 * A lot is the block of the piece's west and north corner as he drew it, and the turn it takes there - the same
 * rectangle `Sites` measures a town's plot by, because a piece placed from its corner is centred in nothing. Every
 * piece's box is the template's own turned size, so the shelf's ground decides the height and nothing here does.
 * <p>
 * The two farmhouses stand a few blocks into the shelf's wall in his file, and the table keeps them there: a piece
 * he drew is not moved by this file. They are named here, and on the run that writes the table, so the first look in
 * a world knows which two pieces to trim or which stretch of wall to move. The arches stand over the two ways in.
 * The table is written by {@code tools/carn_compound_java.py}, which checks every template and names every piece over
 * the wall before it writes.
 */
public final class CarnUrugarth {

    /**
     * One piece of the compound: its template, the west and north block of its box, the turn it takes, and the
     * courses it is lifted by hand - nought for every lot but the barrow, which the owner walked and asked for one
     * course up.
     */
    public record Lot(String structure, int west, int north, Rotation turn, int lift) {
        /** A piece that stands on its own ground, which is every lot the owner has not lifted. */
        public Lot(String structure, int west, int north, Rotation turn) {
            this(structure, west, north, turn, 0);
        }
    }

    /** The compound's 92 pieces, streets first and the fittings last, so a fitting stands on a finished street. */
    public static final List<Lot> LOTS = List.of(
            new Lot("tolkienmobs:carndum/carn_road_arch_point", 4120, -7894, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_arch_point", 4178, -7706, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_corner", 4065, -7881, Rotation.CLOCKWISE_180),
            new Lot("tolkienmobs:carndum/carn_road_corner", 4065, -7839, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_corner", 4105, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_corner", 4148, -7881, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_corner", 4148, -7742, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_corner", 4181, -7742, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_cross", 4148, -7770, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4065, -7871, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4065, -7855, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4075, -7881, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4075, -7839, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4086, -7839, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4091, -7881, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4105, -7823, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4105, -7807, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4105, -7791, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4105, -7786, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4107, -7881, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4115, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4118, -7839, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4123, -7912, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4123, -7896, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4131, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4132, -7881, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4132, -7839, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4132, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7871, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7855, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7826, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7811, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7795, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7786, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7760, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4148, -7758, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4158, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4158, -7742, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4165, -7742, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4174, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4181, -7732, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4181, -7716, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4189, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4205, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4221, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4237, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_straight", 4253, -7770, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_t", 4102, -7839, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_t", 4120, -7887, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_road_t", 4142, -7842, Rotation.CLOCKWISE_180),
            new Lot("tolkienmobs:carndum/carn_dum_barracks", 4070, -7829, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_dum_barracks", 4116, -7829, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_dum_barracks", 4158, -7801, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_dum_farmhouse", 4199, -7790, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_dum_farmhouse", 4199, -7760, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_dum_farmhouse", 4227, -7790, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_dum_farmhouse", 4227, -7760, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_dum_storehouse", 4086, -7788, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_dum_storehouse", 4116, -7788, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_dum_storehouse", 4133, -7760, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_hold_mouth", 4111, -7943, Rotation.CLOCKWISE_180),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4075, -7871, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4075, -7855, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4094, -7871, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4094, -7855, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4112, -7871, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4112, -7855, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4130, -7871, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_a", 4130, -7854, Rotation.COUNTERCLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_house_timber_b", 4158, -7835, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_house_timber_b", 4158, -7819, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_house_timber_c", 4158, -7760, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_house_timber_c", 4176, -7760, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_siege_tower", 4105, -7760, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_siege_tower", 4118, -7760, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_siege_tower", 4129, -7741, Rotation.CLOCKWISE_90),
            new Lot("tolkienmobs:carndum/carn_banner_post", 4117, -7897, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_banner_post", 4138, -7897, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_banner_post", 4174, -7708, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_banner_post", 4194, -7708, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_wight_barrow", 4197, -7736, Rotation.NONE, 1),
            new Lot("tolkienmobs:carndum/carn_bone_pile", 4199, -7710, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_bone_pile", 4211, -7710, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_brazier_post", 4121, -7892, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_brazier_post", 4134, -7892, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_brazier_post", 4179, -7704, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_brazier_post", 4192, -7704, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_plaza_spire", 4115, -7904, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_plaza_spire", 4115, -7889, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_plaza_spire", 4135, -7904, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_plaza_spire", 4135, -7889, Rotation.NONE),
            new Lot("tolkienmobs:carndum/carn_town_well", 4134, -7786, Rotation.NONE));

    private CarnUrugarth() {}
}
