package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.block.custom.AncientWatcherStatueBlock;
import com.greatorator.tolkienmobs.entity.TolkienVillagerEntity;
import com.greatorator.tolkienmobs.entity.passive.NazgulSteedEntity;
import com.greatorator.tolkienmobs.entity.util.Faces;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import com.greatorator.tolkienmobs.init.TolkienEntities;
import com.greatorator.tolkienmobs.init.TolkienItems;
import com.greatorator.tolkienmobs.item.custom.KeyItem;
import com.greatorator.tolkienmobs.world.registration.ArdaMap;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.greatorator.tolkienmobs.world.registration.ArdaSurvey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import com.greatorator.tolkienmobs.block.custom.entity.LockableChestBlockEntity;

/**
 * The ground the campaign has built on: a structure it put down for one player, and the laying of it.
 * <p>
 * This is not {@link Places}, and the difference is worth keeping straight. A place is a <em>name</em>
 * for ground that a world already had, set by an operator and announced when somebody walks into it. A
 * site is ground that did not exist until the campaign built it - a camp, an arena, a castle - and it is
 * built for the player who was sent there rather than found by whoever happens to pass.
 * <p>
 * The mod has always carried its buildings as templates - the halls, the towers, the arena - and had
 * never once put one down itself: they were all the world generator's, or an operator's with
 * {@code /place structure}. A page that says "go there" cannot wait for either, because "there" has to
 * be chosen when the page is taken and be standing when the player arrives. So the spot is written down
 * against the player at the moment they take the work, and nothing is built until they are within four
 * chunks - at which range the chunk is loaded anyway, so no chunk is ever force-loaded to hold a
 * building nobody may visit, and nothing is dropped into ground nobody is looking at.
 * <p>
 * Nothing here knows what a tent is. The footprint that has to be judged is the template's own size,
 * read from the file when the build is about to happen, and the tolerance for uneven ground grows with
 * it: two blocks of rise and fall across a tent is a hillside through the middle of it, and two blocks
 * across a castle courtyard is flat.
 * <p>
 * One site is kept per player, and taking a second page to a structure they have not reached yet keeps
 * the site they already have rather than pitching a rival beside it - which is what lets a quest in
 * pieces send somebody back to the same ground twice.
 * <p>
 * Where that ground is comes from the drawing rather than from the player's facing. {@link ArdaSurvey}
 * reads {@link ArdaMap} for a column the world has not generated, so a site is chosen in the country
 * its structure belongs to, on dry, level ground, before a chunk of it has ever been made. The spot is
 * fixed by the country and the structure rather than by whoever asked, which is what lets a page name
 * a country and be right, and what lets two people sent there arrive at the same door.
 */
public final class Sites extends SavedData {
    private static final String SAVE_DATA_NAME = "sites";
    private static final Logger LOGGER = LoggerFactory.getLogger(Sites.class);

    /**
     * Whether the chapter's builds are raised at all. The owner asked on 11 December 2026 to see the drawing's own
     * ground on its own for a while, so this switches the whole building pass: false stands the terraces, the curtain,
     * the contour walls and rings, the plots, the scenery and the stones all down, and a cleared box grows back as
     * terrain and nothing else. It is true again now.
     */
    public static final boolean BUILDS = true;

    /**
     * The tent a camp errand pitches: the world generator's own canvas, cut as a piece of its own and
     * raised where the errand is taken. The campaign's own camp is {@link #BARACHENS_CAMP}.
     */
    public static final String WILD_TENT = "tolkienmobs:wild_tent";
    /**
     * Barachen's camp, cut rather than pitched: the scout's fire the stone's line walks to once the caves
     * have answered nothing, and the camp the catalogue names {@code barachen}. The campaign's own ground
     * stands in the cell that name is surveyed in rather than wherever the page happened to be taken.
     */
    public static final String BARACHENS_CAMP = "tolkienmobs:key_structures/barachans_camp";
    /**
     * Elladan's own camp at Thorenhad, cut rather than pitched: sixteen by eight by sixteen, stone and
     * podzol under spruce with the rock of the hillside still in it - the shape of a camp the Dunedain
     * keep, not the canvas a traveller carries.
     * <p>
     * It replaces the tent at Thorenhad and nowhere else. The tent is the world generator's scenery now,
     * and the campaign's own canvas ground is Barachen's camp - so this is ground only the chapter
     * raises, named here and pinned to a cell like the rest of the chapter's own buildings.
     */
    public static final String ELLADAN_CAMP = "tolkienmobs:key_structures/elledancamp";
    /**
     * The dwarf camp Glóin keeps at the east end of the pass, taken from the old world's own camp rather
     * than modelled: the pack ships no dwarf camp of its own, and the notes open the second chapter at a
     * fire a player walks up to. Captured as it stood - 28 by 8 by 22, its door in the middle of the south
     * side and a post marking the front a few blocks further out - so the ground chapter two is spoken on
     * is the ground it was written on. It stands at the east end of the High Pass, where the old world had
     * it: the road north from there runs along the vale, not over the mountains. The two marker blocks the capture used for its door and its front
     * post are plain earth now: a page names the camp, and what the old world left to point at it is not
     * something a player should have to read as scenery.
     */
    public static final String GLOIN_CAMP = "tolkienmobs:key_structures/gloin_camp";
    /**
     * The camp at the goblin cave: a shelter cut into the rock beside the way in. It is a template like the
     * rest and nothing surveys for it - a cave has no country of its own to be surveyed in - so it is raised
     * from its pin, which is written beside the door's in {@link Pins}. It is kept out of {@link #SCENERY}
     * because a build that only ever stands beside another build wants the pin and not a country of its own,
     * and a pinned structure is raised whether or not it is named there.
     */
    public static final String SHELTER_CAMP = "tolkienmobs:key_structures/shelter_cave";
    /**
     * The dwarven hold the chapter walks to, assembled from the geomorph sheet by
     * {@code tools/gundabad_keep.py}: 122 by 183 by 26, six rooms on one floor over an inner keep of
     * three more. It is ground the campaign pitches rather than ground the world generator makes, so
     * the page that sends the player there names this and the keep is built for them.
     */
    public static final String GUNDABAD = "tolkienmobs:key_structures/gundabad";
    /**
     * Carn Dum's castle: the town on its own crag, 169 by 113 by 145, which the world raises on the north-west
     * plain of Angmar.
     * <p>
     * It is a hillside town with no gate, so it takes the doorless building's seat - buried by half the drop under
     * its footprint, capped at four - and needs no {@code DOORWAYS} row. The crag it stands in is terrain
     * ({@link ArdaMap#CARN_X}, {@link ArdaMap#CARN_Z}), not this template, so the pin, the rock and the seat's
     * landing are one block and cannot drift.
     */
    public static final String CARN_DUM_CASTLE = "tolkienmobs:carndum/carn_dum_castle";
    /**
     * The bridge over the slot in the crag: 50 long by 8 tall by 16 wide, the slot's own width, its deck on rows
     * 3 and 4. It stands in mid-air, so it is pinned on a fixed height rather than seated on ground: its pin is
     * the block a walker stands on, 4,311, 221, -8,063 - the north-west corner of the piece - and its base course
     * is one below that, at 220, which puts the deck under the walker's feet at 225. Its ends run into the two
     * fins' inner faces, five rows over the town's crown at 217. It brings its own dressing - no ground swept
     * off it, no stone by its door - so nothing the world does to a camp touches it.
     */
    public static final String CARN_DUM_BRIDGE = "tolkienmobs:carndum/carn_dum_bridge";
    /**
     * The barrow on the plain west of the crag, once the ground of the wight's page: a copy of the pack's own Barrow
     * Downs piece, {@code ttmbarrow}, block for block as the Downs generate it - 16 by 8 by 16, 2,048 cells, a dome
     * of grass and dirt round a stone-brick chamber, cobwebs in the corners and a small stone cap and grass on the
     * crown. The chamber is sealed: its 169 air cells touch no outside face.
     *
     * <p>Page 2-11's Dragon Wight moved to the Withered Heath on 18 December 2026 (see {@link Campaign} and
     * {@link Pins}), so the mound now stands as scenery of the town's plain rather than as the place the wight is met.
     *
     * <p>It stands at 4,126, -8,028, 141 west of the town's pin, on ground that reads 85 to 86 across the whole
     * footprint: the nearest level, dry ground clear of the crag, the town and the four camps, and level within a
     * course so the mound's own skirt meets the plain. Its pin is the block a walker stands on, 86, and its base
     * course is one below it at 85.
     *
     * <p>The copy stands in Carn Dum's own folder, {@code carndum/carn_wight_barrow}, so the town keeps its mound
     * whatever changes at the Downs' piece: the generators place {@code ttmbarrow} itself, and nothing here touches
     * them - this is one mound in Angmar, not a change to the structure the Downs are seeded with. It is still named
     * in {@link #SCENERY}, which a folder no longer decides on its own.
     */
    public static final String CARN_BARROW = "tolkienmobs:carndum/carn_wight_barrow";
    /**
     * Barad Gularan's tower, 23 by 71 by 23 - the piece nothing else could stand in for, and the one build on the
     * sheet read from a kilometre. It is pinned on 234 to 235 of drawn ground, the highest in Angmar, and its own seat
     * measures the ground under it rather than trusting the number: see its paragraph in docs/carn-dum-region.md.
     */
    public static final String CARN_TOWER = "tolkienmobs:carndum/carn_dum_tower";
    /**
     * Gath Wor's hold mouth, 34 by 19 by 30: the rock face with the six-wide gate at x 14..19 and the yard 27 deep
     * behind it. The file's face points north and its floor is its own bottom course, so the gate is the datum.
     */
    public static final String GATH_WOR_HOLD = "tolkienmobs:carndum/carn_hold_mouth";
    /**
     * Urugarth, the palisaded fort on the pass road below the castle: nine pieces of the region's kit, each standing at
     * its own pin.
     * <p>
     * The fort is its north front - the corner bastion, the wall run, the 56-wide gatehouse and the 19-wide corner
     * tower, end to end on the knoll's shelf at z -7,820 - with the yard behind it holding the barracks and the stores,
     * and a timber annex of the palisade's run, gate and corner east of the tower. Each piece is seated on its own
     * ground rather than pinned on a fixed height, because the knoll falls four to six blocks under a piece and a
     * curtain wall that steps with the ground is what a pass fort is; the world underpins and dresses each one.
     * <p>
     * The kit holds one run of each, so this is the fort's front, its yard and its annex and not a closed curtain: a
     * closed enceinte wants the run pieces again, and a pin names one spot.
     */
    public static final String URUGARTH_CORNER = "tolkienmobs:carndum/carn_dum_wall_corner";
    public static final String URUGARTH_RUN = "tolkienmobs:carndum/carn_dum_wall_run";
    public static final String URUGARTH_GATE = "tolkienmobs:carndum/carn_dum_wall_gate";
    public static final String URUGARTH_TOWER = "tolkienmobs:carndum/urugarth_wall_tower";
    public static final String URUGARTH_PALISADE_RUN = "tolkienmobs:carndum/carn_palisade_run";
    public static final String URUGARTH_PALISADE_GATE = "tolkienmobs:carndum/carn_palisade_gate";
    public static final String URUGARTH_PALISADE_CORNER = "tolkienmobs:carndum/carn_palisade_corner";
    public static final String URUGARTH_BARRACKS = "tolkienmobs:carndum/carn_dum_barracks";
    public static final String URUGARTH_STOREHOUSE = "tolkienmobs:carndum/carn_dum_storehouse";
    /**
     * imlad Balchorth's five terraces, at the heights the region plan gives them: 144, 150, 156, 162 and 168, six
     * apart, each 52 long by 27 deep and stepping south up the valley's flank.
     * <p>
     * A terrace is built ground and not a seated build, so every piece stands at a fixed height. Each front is
     * three pieces along its 52 - the corner's 9 at x 4,170, the stair's 7 at 4,179, then two runs of 18 - and the
     * buildings stand with their floor course on the terrace: the well and a hut on the first, a house_b and a hut on
     * the second, a house_a and it on the third and the fourth, and the hall on the fifth. The stair is at the west
     * end of every front, so one line of four flights climbs the whole town.
     * <p>
     * This list is the one thing a pin cannot name: a pin gives a template one spot, and a terrace line wants the
     * corner, the stair and the run five times over. So they are laid together, the first time a player comes within
     * reach, and each is left alone once it stands.
     * <p>
     * Retired on 15 December 2026: the owner's finished layout is {@link CarnBalchorth}, whose ring circuit and wider
     * town on the mound replace these five fronts, so {@link #scenery} no longer calls {@link #terraces}.
     */
    private record Terrace(String structure, BlockPos corner, boolean building) {}

    private static final List<Terrace> TERRACES = List.of(
            new Terrace("tolkienmobs:carndum/carn_terrace_corner", new BlockPos(4170, 136, -7604), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_stair", new BlockPos(4179, 136, -7604), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4186, 136, -7604), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4204, 136, -7604), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_corner", new BlockPos(4170, 142, -7577), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_stair", new BlockPos(4179, 142, -7577), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4186, 142, -7577), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4204, 142, -7577), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_corner", new BlockPos(4170, 148, -7550), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_stair", new BlockPos(4179, 148, -7550), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4186, 148, -7550), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4204, 148, -7550), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_corner", new BlockPos(4170, 154, -7523), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_stair", new BlockPos(4179, 154, -7523), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4186, 154, -7523), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4204, 154, -7523), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_corner", new BlockPos(4170, 160, -7496), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_stair", new BlockPos(4179, 160, -7496), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4186, 160, -7496), false),
            new Terrace("tolkienmobs:carndum/carn_terrace_wall", new BlockPos(4204, 160, -7496), false),
            new Terrace("tolkienmobs:carndum/carn_town_well", new BlockPos(4190, 144, -7600), true),
            new Terrace("tolkienmobs:carndum/carn_town_hut", new BlockPos(4205, 144, -7600), true),
            new Terrace("tolkienmobs:carndum/carn_town_house_b", new BlockPos(4188, 150, -7574), true),
            new Terrace("tolkienmobs:carndum/carn_town_hut", new BlockPos(4206, 150, -7574), true),
            new Terrace("tolkienmobs:carndum/carn_town_house_a", new BlockPos(4186, 156, -7547), true),
            new Terrace("tolkienmobs:carndum/carn_town_hut", new BlockPos(4208, 156, -7547), true),
            new Terrace("tolkienmobs:carndum/carn_town_house_a", new BlockPos(4186, 162, -7520), true),
            new Terrace("tolkienmobs:carndum/carn_town_hut", new BlockPos(4208, 162, -7520), true),
            new Terrace("tolkienmobs:carndum/carn_town_hall", new BlockPos(4180, 168, -7493), true));
    /**
     * A plot: the ground a piece stands on, the piece, and the way it is turned in that ground.
     * <p>
     * A pin gives a template one spot, and a town is the same four houses over and over in a grid the plan drew. So a
     * town is a list of plots instead: each says the rectangle of ground and what stands in it, and the pass works out
     * the corner - the middle of the plot less half the piece, turned - and the height, which is the highest earth
     * under the piece's own footprint. A hut keeps a yard two deep, so it stands back from the street; a house fills
     * its plot; a field keeps one.
     */
    public record Plot(String structure, int west, int north, int east, int south, Rotation turn) {}

    /**
     * Himbar's twenty-five plots, from {@code tools/carn_himbar_plots.py}, which checks that no body meets another or
     * crosses the wall, the hall, the well or a street, and Aughaire's seven, from {@code tools/carn_aughaire.py},
     * which checks that no body meets another or stands in the village green.
     * <p>
     * Himbar is ten house_a, eight house_b, five huts and the two farms; Aughaire is four houses, the chief's hall,
     * its watchtower and one farm. The Himbar farms are not in the town: a field is 16 by 28 and
     * a band is 21 deep, so both stand south of the south wall where a field belongs. The hall (4,471..4,505) and the
     * well (4,520..4,531) are not plots: one pin each is all they need.
     */
    private static final List<Plot> PLOTS = List.of(
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4452, -7996, 4471, -7976, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4472, -7996, 4491, -7976, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_hut", 4490, -7996, 4512, -7974, Rotation.CLOCKWISE_180),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4517, -7996, 4536, -7976, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4537, -7996, 4555, -7976, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4556, -7996, 4574, -7976, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4573, -7996, 4589, -7976, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_hut", 4452, -7971, 4472, -7947, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4537, -7969, 4556, -7949, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_hut", 4571, -7971, 4589, -7947, Rotation.CLOCKWISE_90),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4452, -7942, 4471, -7922, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4472, -7942, 4491, -7922, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4492, -7942, 4510, -7922, Rotation.CLOCKWISE_180),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4517, -7942, 4536, -7922, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_hut", 4535, -7944, 4557, -7920, Rotation.CLOCKWISE_90),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4556, -7942, 4574, -7922, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4452, -7915, 4471, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4472, -7915, 4491, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_hut", 4490, -7917, 4512, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_a", 4517, -7915, 4536, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4537, -7915, 4555, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4556, -7915, 4574, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 4573, -7915, 4589, -7895, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_village_farm", 4451, -7881, 4468, -7852, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_village_farm", 4544, -7881, 4561, -7852, Rotation.NONE),
            // Aughaire, the village in the south-west, from tools/carn_aughaire.py: seven pieces on one green at
            // 85, the flattest of the nine places. The farm behind, the chief's hall heading the north row, four
            // houses on the two rows and the watchtower at the east entry.
            new Plot("tolkienmobs:carndum/carn_village_farm", 3598, -6938, 3617, -6907, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_town_house_b", 3626, -6932, 3644, -6909, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_dum_house", 3646, -6933, 3668, -6909, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_dum_house", 3670, -6933, 3692, -6909, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_dum_house", 3638, -6892, 3660, -6868, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_dum_house", 3662, -6892, 3684, -6868, Rotation.NONE),
            new Plot("tolkienmobs:carndum/carn_village_tower", 3690, -6888, 3705, -6872, Rotation.NONE));

    /**
     * How far apart two plots of the list may stand and still be one town's, in blocks.
     * <p>
     * Himbar's plots run 4,451 to 4,589 and Aughaire's 3,598 to 3,705, so the two towns are some 750 blocks apart and
     * each is within a hundred and forty of itself. Five hundred and twelve separates them and cannot reach from one
     * to the other however the list grows.
     */
    private static final int TOWN_SPREAD = 512;

    /** The hilltop the West's line walks to, a landmark rather than a camp. */
    public static final String WEATHERTOP = "tolkienmobs:key_structures/weathertop";
    /**
     * The Small Medieval Village the owner built and had cut: 143 by 19 by 104, 35,105 blocks, read out of the world
     * he raised it in by {@code tools/medieval_village.py}. It is a town rather than a template of one, so it is not
     * surveyed into a country and placed on the flattest ground the drawing offers - it stands on the corner he gave
     * on 2 December 2026, 3,415, 136, -2,807, and the pin in {@link Pins} is that corner. It is dressed as a town is -
     * {@link #sweep} hands it to the pass Bree and the Shire's village are dressed by, not to a camp's ring - and it is
     * a town in {@link Places}'s catalogue under the name the books give the inn on the East Road.
     *
     * <p>Its id carries no {@code key_structures/} folder: the cut is at {@code structure/small_medieval_village.nbt},
     * which is the pack's own root for templates, so it is named in {@link #SCENERY} instead of arriving through a
     * pin alone. A pin's key is read as a build only when it names a folder, which keeps a place's name and a
     * keeper's spot out of the raising.
     */
    public static final String MEDIEVAL_VILLAGE = "tolkienmobs:small_medieval_village";
    /** The castle the campaign raises for its last act, which no world generator ever places. */
    public static final String BOSS_CASTLE = "tolkienmobs:key_structures/boss_castle";
    /** The arena beneath the castle, the same campaign hand's other building, also never generated. */
    public static final String BOSS_ARENA = "tolkienmobs:key_structures/boss_arena";
    /**
     * The troll cave the stone's cave page is asked in. The mod's own caves are a Mirkwood jigsaw, a
     * country away from the road this line walks, so the campaign cuts its own and raises it ahead of the
     * player rather than sending them to a cave the world generator never put there.
     * <p>
     * The crag is the owner's rising hollow cavern now, and all four crags are that one build: he cut the hill in
     * game, took its tunnel through the south face, and it replaces the four the generator used to make ({@code
     * tools/make_troll_cave.py}), which are still in the git history if the old hills are ever wanted back. The
     * template is kept in the pack's root as well, so the world generator can name the same build when the hollow
     * is given a country of its own.
     */
    public static final String TROLL_CAVE = "tolkienmobs:key_structures/troll_cave";
    /** The second crag, cut by the same hand and asked for the second cave of the stone's page. */
    public static final String TROLL_CAVE_2 = "tolkienmobs:key_structures/troll_cave_2";
    /** The third crag, for the last of the three chambers the notes name. */
    public static final String TROLL_CAVE_3 = "tolkienmobs:key_structures/troll_cave_3";
    /**
     * The fourth crag, cut by the same hand for a hill of its own: Matuna keeps his lair in it.
     * <p>
     * The wood-troll's page names a body rather than a place, so its ground was the one crag nobody had cut for
     * it - the three the stone asks in were all spoken for, and a lair in one of them sent the player back into a
     * hill the stone had already emptied. This is a variant like the others (tools/make_troll_cave.py with its own
     * seed and its chambers nudged), and it is pinned like the stone's three: the world raises the lair on the hill the
     * scout marked, and the page that names him finds that lair standing rather than surveying for one of its own.
     */
    public static final String TROLL_CAVE_4 = "tolkienmobs:key_structures/troll_cave_4";
    /**
     * The crags in the order the stone asks for them: Bandrith's first, Sholdroth's last.
     * <p>
     * Three crags rather than one raised three times. The notes name three caves and send the player to
     * each in turn, and a page that raised the same hill for every one of them would be three errands in
     * one place - the player would walk a new distance to the same cave. They are one generator's three
     * askings ({@code tools/make_troll_cave.py} with its own seed and its chambers nudged), so the second
     * and third are different hills and still the same cave to be lost in.
     */
    public static final List<String> CAVE_VARIANTS = List.of(TROLL_CAVE, TROLL_CAVE_2, TROLL_CAVE_3);
    /**
     * The ruin the rider is found at. The notes put it in the narrow channels south of the road, and the
     * pack already ships a ruin for wild ground: rather than a point on the map with a reach round it,
     * the page asks for a wall to be standing there, so the player finds a place and not a field.
     * <p>
     * It is the second of the pack's large ruins rather than the first. {@code ttmruin_large} is a
     * structure the world generator places in the wild, so a page that built it would raise a copy of
     * ground the player can already walk up to out there, and the ruin the notes send them to would be one
     * of many. This one is never generated - nothing but the page puts it anywhere - so the wall the
     * bridle is found at is that wall and no other.
     */
    /**
     * The orc buildings the pack carries: the pieces the next work at Gundabad is made of. They are here, with the
     * other key structures, so that the command which pins a building and the one which lays it ask the same table
     * for a name rather than each keeping a list of its own.
     */
    public static final String ORC_RAM = "tolkienmobs:orcs/orc_battle_ram";
    public static final String ORC_TENT = "tolkienmobs:orcs/orc_tent";
    public static final String ORC_TOWER = "tolkienmobs:orcs/orc_tower";
    public static final String ORC_HUT = "tolkienmobs:orcs/orc_hut";
    public static final String ORC_FARM = "tolkienmobs:orcs/orc_farm";
    public static final String ORC_BUTCHER = "tolkienmobs:orcs/orc_butcher";
    public static final String ORC_HALL = "tolkienmobs:orcs/orc_hall";
    public static final String ORC_HALL_2 = "tolkienmobs:orcs/orc_hall_2";
    /**
     * The pit the orcs keep their fire in: 22 by 15 by 22, the whole box filled - 1120 blocks of stone, dirt and grass
     * round a sunk floor of 21 cells of lava with water standing over it and a ring of iron bars and skulls at its rim.
     * It is the one piece of the eight that carries air (6140 of its 7260 entries), because a pit is a hole: laying it
     * takes its whole box out first, so nothing that stands inside that box survives it.
     */
    public static final String ORC_LAVA_PIT = "tolkienmobs:orcs/orc_lava_pit";

    public static final String WOOD_RUIN = "tolkienmobs:key_structures/ttmruin_large_2";
    /**
     * Tom Bombadil's house, the pack's own cut, at the eastern edge of the Old Forest where the Withywindle leaves
     * the wood. No page surveys it: the owner pins it to the ground he has walked, and a pinned structure is raised
     * whether or not it is named in {@link #SCENERY}.
     */
    public static final String TOMBOM = "tolkienmobs:key_structures/tombom";
    /**
     * Old Man Willow on the Withywindle's own bank, the pack's other cut, pinned the same way: the tree stands where
     * the wood was walked rather than at a country's middle.
     */
    public static final String OLD_MAN_WILLOW = "tolkienmobs:key_structures/old_man_willow";
    /**
     * The High Fells of Rhudaur, the old tower cut into the Misty Mountains' northern face. The owner walked the
     * rock wall at 7,020, 280, -5,423 on 18 December 2026 and asked for the tower to stand there, embedded in the
     * mountain. Its file was turned a quarter on the same day so its doorway faces west, toward the snow shelf:
     * the box is 24 by 65 by 11, the opening is the west face at the file's z 5, and the pin is the north-west
     * bottom corner, 7,020, 213, -5,428. The doorway's floor is the shelf's own 275 (file y 62 is the first air
     * course over the sill at 61), and its top at 277 sits under the rock the wall already holds. The file leaves
     * its rooms, shaft and doorway empty rather than storing air, so a template laid into the mountain keeps the
     * rock in them; {@link #openHighFells} clears that rock and keeps the opening clear three blocks into the
     * mountain and three out from the face.
     */
    public static final String HIGH_FELLS = "tolkienmobs:key_structures/highfells_rhudar";
    /**
     * The Moria west gate, the old-world arch front let into the cliff spur above the pool at the owner's river
     * head (x 5,930, centred z -443, facing west). Cut from the old Middle-earth world with its two flanking oak
     * trees and turned a quarter in the cut so the file already faces west: 23 by 38 by 40 (x 5,917..5,939 by
     * y 181..218 by z -463..-424), with the arch frame 16 wide by 16 tall on the apron at y 180, the door mouth
     * opening into a 9-deep recess, and the two old-world oak trees standing either side. The cut carries the air
     * of the ring opening, door passage and recess only (never the sky above the old hill), so the cliff round
     * the arch stays rock and the doorway opens.
     * The pin is the file's north-west bottom corner, 5,917, 181, -463; it stands on the pin, with no plinth,
     * sweep, keeper or travel stone of its own.
     */
    public static final String MORIA_WEST_GATE = "tolkienmobs:key_structures/moria_west_gate";
    /**
     * The Moria east gate, the old-world East Gate's front, gatehouse and ramp, set into the east foot of the Misty
     * Mountains on the lake branch the owner chose, on the gate line z -814. Cut from the old Middle-earth world
     * with its natural snow slope dropped and left unturned - it already faces east - it is 148 by 127 by 118
     * (x 6,639..6,786 by y 172..298 by z -872..-755): the 80-high cobblestone tower wall at x 6,649..6,652 against
     * the raised cliff spur, with an oak-plank arch, glass windows and twelve blank signs; the obsidian X-braced
     * gate front with iron-capped end posts; twelve small spruce and birch trees in two columns by six rows on
     * the terrace; and the 112-wide stone-brick ramp descending east one block in two from the terrace at y 218
     * to the lake bank at y 178. The ground it stands on - the terrace, the ramp bed, the shelf, the foot apron and the cliff
     * spur - is laid by {@code ArdaMap.eastGate}; the template carries no air, so rock stays behind the screen.
     * The pin is the file's north-west bottom corner, 6,639, 172, -872; it stands on the pin, with no plinth,
     * sweep, keeper or travel stone of its own.
     */
    public static final String MORIA_EAST_GATE = "tolkienmobs:key_structures/moria_east_gate";
    /**
     * The Moria Phase 0 street slice: one Dwarrowdelf colonnade street module cut out of the rock straight behind
     * the west gate recess, for the owner to walk in and judge the street before Phase 1. 60 by 25 by 22
     * (x 5,940..5,999 by y 180..204 by z -455..-434): floor at y 180 (walk level 181, the gate threshold), 22
     * wide with walls at z -455 and -434, a 10-wide clear walkway (z -449..-440), four 5x5 octagonal pillar
     * pairs at x 5,948, 5,964, 5,980 and 5,996 with 6-wide bases and capitals, chiseled rune bands at y 6-7,
     * stepped corbel arches at y 21-23, a flat brick ceiling with chiseled beams at y 204, and six blue crystal
     * braziers on the walkway edges every 16 along the street. Dwarven stone palette throughout. The box is the
     * whole street envelope (blocks and air), and the rock in it was probed solid stone; placing it carves the
     * street out of the mountain. Built by {@code build/tmp/make_moria_phase0.py}.
     * The pin is the file's north-west bottom corner, 5,940, 180, -455; it stands on the pin, with no plinth,
     * sweep, keeper or travel stone of its own.
     */
    public static final String MORIA_PHASE0_STREET = "tolkienmobs:key_structures/moria_phase0_street";
    /**
     * The Moria west gate vestibule: a clean dwarven antechamber carved and dressed inside the old gate recess, so
     * the stone from the gate door to the Phase 0 street is one dwarven pattern with no natural rock showing. It
     * is a sparse template, 8 by 25 by 22 (x 5,932..5,939 by y 180..204 by z -455..-434): only the listed cells are
     * written and every other cell of the box is left as it stands. It opens the old 5-wide corridor and the
     * irregular recess into one 11-wide, 15-high hall (air at y 181..195, z -449..-439), lays a dwarven floor at
     * y 180 (brick under the walls and along the doorway edges, 2x2 smooth and brick checker inside), brick side
     * walls at z -450 and -438 with chisel courses at y 186-187 and 194-195, a brick ceiling at y 196 with a
     * two-wide chisel beam at x 5,935-5,936, and dresses the portal face at x 5,939 to match the street's bay:
     * chisel jambs at z -450 and -438, a chisel lintel at y 196, brick face with a chisel rune band at y 202-203.
     * One lit blue hanging crystal cluster hangs at 5,935, 195, -444 from the chisel beam, and one camo glowstone
     * sits in the floor at 5,935, 180, -445 (it shows as brick, the floor block its neighbours pick there). In Chapter 2, where
     * the old gate stands already, the listed cells lay over the existing stone and recess the first time the owner
     * comes within 64 blocks of the centre 5,936, 180, -444. Built by {@code build/tmp/make_moria_vestibule.py}.
     * The pin is the template's north-west bottom corner, 5,932, 180, -455; it stands on the pin, with no plinth,
     * sweep, keeper or travel stone of its own.
     */
    public static final String MORIA_WEST_GATE_VESTIBULE = "tolkienmobs:key_structures/moria_west_gate_vestibule";
    /**
     * The Moria Phase 0 street lights: a sparse overlay of eleven cells that lifts the light in the street slice
     * without changing its look. Seven camo glowstones sit in the floor at y 180 on the line z -444 at x 5,944,
     * 5,952, 5,960, 5,968, 5,976, 5,984 and 5,992; each sits between smooth floor blocks, so the camo glowstone
     * shows as smooth dwarven stone and the 2x2 checker still reads as laid. Four lit blue hanging crystal
     * clusters hang from the chiseled ceiling beams at y 203, z -444 at x 5,948, 5,964, 5,980 and 5,996 (light 15
     * each; the braziers and clusters cover the full 23-block height between them). Every other cell of the 60 by
     * 25 by 22 box (pin 5,940, 180, -455) is left alone, so the overlay lays over the existing street on the first
     * approach in Chapter 2. Built by {@code build/tmp/make_moria_vestibule.py}.
     */
    public static final String MORIA_PHASE0_LIGHTS = "tolkienmobs:key_structures/moria_phase0_lights";
    /**
     * The Moria Phase 1 Road, west to east: the owner's vaulted tunnel (its bay paragraph is below) cut out of the
     * rock from the east end of the Phase 0 street to City Gate 11 at z -764. It runs on world axes in straight
     * runs and right angles, climbing from floor y 180 (walk level 181) to floor y 187 (walk level 188) by seven
     * half-slab steps (s 112, 223, 335, 446, 558, 669, 780 along the centre line): east along z -445 to x 6,290,
     * north along x 6,290 to z -704, east along z -704 through the Endless Stair shaft on its L2 landing at y 185,
     * then north along x 6,462 to the gate. The tunnel is the owner's vaulted tunnel (23 December 2026): the
     * straight 7-row module tiles the legs (11 wide and 7 high at the alcoves, with a lit blue hanging crystal
     * cluster on the arch row every 7 blocks), the owner's corner stands at the three bends (23 rows each: the 11
     * corner rows and 3 arm rows each side) and the owner's raise/lower step stands at the six step rows that are
     * module rows (s 112, 223, 335, 446, 558, 669: the slab row and 6 full rows after it). Plain 7 x 7 rows stay
     * only at the west portal, the City Gate face, the Imperishable Hall (x 6,001..6,066), the Great
     * West Cave stretch (x 6,128..6,211) and the shaft shell and crossing (x 6,321..6,343): there the floor is
     * a brick kerb under the walls with smooth stone between, the walls are brick with a chisel rune band at
     * floor + 3 and chisel pilasters every 16, the ceiling is brick with chisel beams 5 over the floor, and a
     * crystal hangs on the centre line. Fifteen sparse templates (only the listed cells are written), each laid
     * on its own pin - its north-west bottom corner - the first time the owner comes within 64 blocks of it, so
     * the corridor opens in step as he walks:
     * - moria_road_west_portal: the portal face at x 6,000 in the street's east end, 1 x 26 x 22 (y 179..204,
     *   z -455..-434; pin 6,000, 179, -455): doorway 5 wide by 4 high (z -447..-443, y 181..184) under chisel
     *   jambs at z -448 and -442 and a chisel lintel at y 185, brick face, chisel rune band at y 202-203.
     * - moria_road_a1: leg A east, x 6,065..6,127, 63 x 14 x 11 (y 179..192, z -450..-440; pin 6,065, 179,
     *   -450; the box is 11 wide and 14 high: the vaulted tunnel); the stretch x 6,001..6,064 is laid by 26
     *   Imperishable Hall (Phase 4, 23 December 2026).
     * - moria_road_a3: leg A east from the cave's east side to bend 1, x 6,212..6,256, 45 x 14 x 11 (y 179..192,
     *   z -450..-440; pin 6,212, 179, -450). The stretch between, x 6,128..6,211, is laid by
     *   moria_great_west_cave (24 Great West Cave, Phase 4).
     * - moria_road_bend_1: bend 1 and leg A's last stretch, 39 x 14 x 16 (x 6,257..6,295, z -453..-438; pin
     *   6,257, 179, -453): vaulted bay rows x 6,257..6,281, the corner at x 6,282..6,295 (bend 1: the owner's
     *   corner turned 180 degrees).
     * - moria_road_b0..b3: leg B north, x 6,285..6,295, 11 x 14 x 65 each (z -509..-445, -574..-510, -639..-575,
     *   -704..-640; pins 6,285, 179, -509, -574, -639 and -704).
     * - moria_road_c0: bend 2 and leg C west of the shaft, 37 x 14 x 11 (x 6,285..6,321, z -709..-699; pin 6,285,
     *   179, -709), ending at the shaft's west portal wall x 6,321: the bend 2 corner x 6,285..6,298 (as scanned),
     *   the raise/lower step x 6,299..6,305 (s 558..564), vaulted bay rows x 6,306..6,320, plain x 6,321.
     * - moria_road_c1, c2: leg C east of the shaft and bend 3, 64 x 14 x 11 (x 6,343..6,406; pin 6,343, 179, -709)
     *   and 61 x 14 x 11 (x 6,407..6,467; pin 6,407, 179, -709), both z -709..-699: c2 holds the raise/lower step
     *   x 6,410..6,416 (s 669..675) and the bend 3 corner x 6,454..6,467 (the owner's corner turned 180 degrees).
     * - moria_road_d0: leg D north, 11 x 14 x 55 (x 6,457..6,467, z -763..-709; pin 6,457, 179, -763): vaulted
     *   bay rows z -713..-758, the corner's north arm z -709..-712, plain rows z -759..-763.
     * - moria_road_gate: City Gate 11's closed face at z -764, 9 x 7 x 1 (x 6,458..6,466, y 186..192; pin 6,458,
     *   186, -764): chisel jambs at x 6,459 and 6,465, chisel lintel at y 192, the 5 x 4 doorway (x 6,460..6,464,
     *   y 188..191) left open since Phase 2 (the gate's morguliron leaves hang open inside the City Gate 11
     *   hall), brick base at y 186..187.
     * The owner's vaulted tunnel (23 December 2026, re-scanned from the bend workbench at 5,868..5,890,
     * 179..190, -469..-443): three templates, each scanned cell for cell: the straight module, the raise/lower
     * step and the bend 2 corner. Straight module (7 rows, rows 8..14, centre 11; centre rows at s % 7 = 0, so the
     * owner's bay at s 536..542, z -697..-691, keeps its place): the 11-wide floor is smooth stone 3 wide between
     * 4 brick each side on every row; brick walls at +-5, with the vault stepping in over dy 4..6 in upside-down
     * brick stairs and brick top slabs over the centre; rows 12 and 10 step in with smooth-stair benches at dy 1
     * (smooth face at +-4, stairs at +-3 and +-2); row 11 pinches back to chisel jambs at +-3, smooth stairs at
     * +-2, a hanging blue crystal at the centre (y F+5), chisel upside-down stairs and a chisel double slab
     * overhead. Raise/lower step (7 rows: a full 11-wide brick base layer one cell below, the slab row t 14 and 6
     * full rows above it), placed turned 180 degrees at each step row that is a module row (s 112, 223, 335, 446,
     * 558, 669): the slab row is the low, step end (slab floor at f, full floor f on the 6 rows after it, base at
     * f - 1). Corner (the L of the bend 2 corner: an 11 x 11 corner square and 3 arm rows each side, 23 rows),
     * placed at bends 1, 2 and 3 (s 282..298, 541..557, 713..729): bend 2 (north then east) as scanned, bends 1
     * and 3 (west then north) turned 180 degrees (facing N <-> S and E <-> W, shape unchanged). The straight
     * module tiles 509 rows, the corners 69 rows and the steps 42 rows; 178 plain rows stay only at the west
     * portal, the City Gate face, the Imperishable Hall (x 6,001..6,066), the Great West Cave stretch
     * (x 6,128..6,211) and the shaft shell and crossing (x 6,321..6,343). Built by {@code build/tmp/make_moria_phase1.py}.
     */
    public static final String MORIA_ROAD_WEST_PORTAL = "tolkienmobs:key_structures/moria_road_west_portal";
    /** Road piece: leg A east, x 6,065..6,127, y 179..192, z -450..-440 (63 x 14 x 11); pin 6,065, 179, -450; vaulted bay rows x 6,067..6,127 (centre rows x 6,070, 6,077, ... step 7), plain rows x 6,065..6,066 at the hall's doorway. */
    public static final String MORIA_ROAD_A1 = "tolkienmobs:key_structures/moria_road_a1";
    /** Road piece: leg A east from the cave's east side, x 6,212..6,256, y 179..192, z -450..-440 (45 x 14 x 11); pin 6,212, 179, -450; vaulted bay rows throughout (centre rows x 6,217, 6,224, ... step 7). */
    public static final String MORIA_ROAD_A3 = "tolkienmobs:key_structures/moria_road_a3";
    /** Road piece: bend 1 and leg A's last stretch, x 6,257..6,295, y 179..192, z -453..-438 (39 x 14 x 16); pin 6,257, 179, -453; vaulted bay rows x 6,257..6,281 (centre rows x 6,259, 6,266, 6,273, 6,280), the corner at x 6,282..6,295 (bend 1: the owner's corner turned 180 degrees). */
    public static final String MORIA_ROAD_BEND_1 = "tolkienmobs:key_structures/moria_road_bend_1";
    /** Road piece: leg B north, x 6,285..6,295, y 179..192, z -509..-445 (11 x 14 x 65); pin 6,285, 179, -509; vaulted bay rows z -454..-489 and -497..-509 (centre rows z -456, -463, ... step 7), the raise/lower step z -490..-496 (s 335..341), corner rows z -451..-453 (bend 1's south arm), plain bend rows z -445..-450. */
    public static final String MORIA_ROAD_B0 = "tolkienmobs:key_structures/moria_road_b0";
    /** Road piece: leg B north, x 6,285..6,295, y 179..192, z -574..-510 (11 x 14 x 65); pin 6,285, 179, -574; vaulted bay rows throughout (centre rows z -512, -519, ... step 7). */
    public static final String MORIA_ROAD_B1 = "tolkienmobs:key_structures/moria_road_b1";
    /** Road piece: leg B north, x 6,285..6,295, y 179..192, z -639..-575 (11 x 14 x 65); pin 6,285, 179, -639; vaulted bay rows z -575..-600 and -608..-639 (centre rows z -575, -582, ... step 7), the raise/lower step z -601..-607 (s 446..452). */
    public static final String MORIA_ROAD_B2 = "tolkienmobs:key_structures/moria_road_b2";
    /** Road piece: leg B north to bend 2, x 6,285..6,295, y 179..192, z -704..-640 (11 x 14 x 65); pin 6,285, 179, -704; vaulted bay rows z -640..-695 (centre rows z -645, -652, ... step 7; the owner's bay z -691..-697, centre z -694), corner rows z -696..-704 (the south arm of the bend 2 corner). */
    public static final String MORIA_ROAD_B3 = "tolkienmobs:key_structures/moria_road_b3";
    /** Road piece: bend 2 and leg C west to the shaft's west portal wall, x 6,285..6,321, y 179..192, z -709..-699 (37 x 14 x 11); pin 6,285, 179, -709; the bend 2 corner x 6,285..6,298 (as scanned), the raise/lower step x 6,299..6,305 (s 558..564), vaulted bay rows x 6,306..6,320 (centre rows x 6,308, 6,315), plain x 6,321 (shaft strip). */
    public static final String MORIA_ROAD_C0 = "tolkienmobs:key_structures/moria_road_c0";
    /** Road piece: leg C east from the shaft's east portal wall, x 6,343..6,406, y 179..192, z -709..-699 (64 x 14 x 11); pin 6,343, 179, -709; vaulted bay rows x 6,344..6,406 (centre rows x 6,350, 6,357, ... step 7), plain row x 6,343 (shaft strip). */
    public static final String MORIA_ROAD_C1 = "tolkienmobs:key_structures/moria_road_c1";
    /** Road piece: leg C east and bend 3, x 6,407..6,467, y 179..192, z -709..-699 (61 x 14 x 11); pin 6,407, 179, -709; vaulted bay rows x 6,407..6,409 and 6,417..6,453 (centre rows x 6,420, 6,427, ... 6,448), the raise/lower step x 6,410..6,416 (s 669..675), the bend 3 corner x 6,454..6,467 (the owner's corner turned 180 degrees). */
    public static final String MORIA_ROAD_C2 = "tolkienmobs:key_structures/moria_road_c2";
    /** Road piece: leg D north, x 6,457..6,467, y 179..192, z -763..-709 (11 x 14 x 55); pin 6,457, 179, -763; vaulted bay rows z -713..-758 (centre rows z -718, -725, ... step 7), corner rows z -709..-712 (the north arm of the bend 3 corner), plain rows z -759..-763 (gate end). */
    public static final String MORIA_ROAD_D0 = "tolkienmobs:key_structures/moria_road_d0";
    /** Road piece: City Gate 11's face at z -764, x 6,458..6,466, y 186..192 (9 x 7 x 1), chisel jambs and lintel, open doorway from Phase 2 (the gate leaves hang inside the hall); pin 6,458, 186, -764. */
    public static final String MORIA_ROAD_GATE = "tolkienmobs:key_structures/moria_road_gate";
    /**
     * The Moria Endless Stair shaft, laid on the plan's shaft place at 6,332, -704: a sparse template 23 x 265 x 23
     * (x 6,321..6,343 by y 36..300 by z -715..-693; pin 6,321, 36, -715, centre 6,332, 36, -704). The shell of
     * dwarven stone brick rises 15 to 25 blocks above the 275..285 snow peak there as the foot of the Tower of
     * Durin, cut flat at y 300 open to the sky (the tower's stages are a later phase). The shaft inside is an
     * octagon 21 across (|dx| <= 10, |dz| <= 10, |dx|+|dz| <= 14) from the foot landing floor at y 36 up to the
     * top landing at y 299; the shell has chisel bands at each landing (four and five over it) and the top course
     * at y 300. The Endless Stair is a ring stair 4 wide inside the well: 56 stations a turn on the square of
     * radius 7, each station's row running outward to the wall (1 to 4 cells, 188 cells the turn), every step one
     * block up, phase 8, 263 steps from cell y 37 to cell y 299 with a brick block under every step; dwarf stairs
     * facing the next station, 4.7 turns, passing every height 37..299 once. The Road crosses the shaft at the L2
     * landing, y 185: its floor runs in at y 185 from both chisel-dressed portals in the shell (doorway air
     * y 186..189, z -706..-702; chisel jambs at z -707 and -701, chisel lintel at y 190). Landings are 13 x 13
     * platforms in the middle of the well at y 100, 132, 162, 185, 208, 240 and 299 (brick rim, chisel ring,
     * smooth inside), each with a lit blue crystal brazier (light 15) and four mithril bar posts; the y 185
     * landing's lamp stands north of the Road at 6,332, 186, -700 with three bar posts. The foot landing at y 36
     * fills the octagon (brick edge, chisel ring, smooth inside) with its brazier at 6,332, 37, -704. Only the
     * listed cells are written: the shaft and shell are carved from the peak and the sky above it is left alone.
     * The shell cells the Tower of Durin cuts are not listed here: the broken arch opening on the east face
     * (x 6,343, y 279..286) and the base slit windows (y 289..291 on the four cardinal faces). The west shell
     * column x 6,321 and the shaft interior beside it also carry the two Phase 4 doorways (23 December 2026):
     * the landing 208 passage (smooth floor 208, air 209..212, brick ceiling 213, z -707..-701; brick jambs
     * z -708 and -700), the iron-bar grille at x 6,322 (chisel frame y 208..213, bars y 209..212 at
     * z -706..-702; landing floor x 6,323..6,325 at 208), and the lobby 240 doorway (air 241..244,
     * z -708..-701; brick floor row x 6,321..6,325 at 240). The tower stands on the shell top at y 300 as
     * {@link #MORIA_DURIN_TOWER}.
     * Built by {@code build/tmp/make_moria_phase1.py}.
     */
    public static final String MORIA_ENDLESS_STAIR_SHAFT = "tolkienmobs:key_structures/moria_endless_stair_shaft";

    /**
     * The Moria Tower of Durin at the peak of the Endless Stair, styled after the owner's Zirakzigil references
     * (22 December 2026): a sparse template 25 x 384 x 25 (x 6,320..6,344 by y -64..319 by z -716..-692; pin
     * 6,320, -64, -716, centre 6,332, -64, -704) round the Endless Stair shaft, from bedrock to Arda's highest
     * placeable block. Long shaft: the tower skin (octagon 25 across, radius 12, cut 16) round the shaft from
     * bedrock up to the base stage, y -64..273, brick with a chisel band every 16 blocks (y -64, -48, ..., 272),
     * and a solid brick core (octagon 23 across) under the shaft foot from y -64 to y 35. The Road's crossing
     * passes through the skin at y 185..189 (x 6,320 and 6,344). The west skin column x 6,320 also carries the
     * two Phase 4 doorways (23 December 2026): the landing 208 passage (smooth floor 208, air 209..212, brick
     * ceiling 213, z -707..-701; brick jambs z -708 and -700) and the lobby 240 door (air 241..244,
     * z -708..-701; brick at 240, z -709..-700), the same cells as moria_upper_road_north and
     * moria_shaft_lobby. Base stage: a one-block skin round the shell
     * (octagon 25 across, radius 12, cut 16) from the rock at y 274 up to a saw-tooth cornice (chisel teeth at
     * y 295..297, heights 1,2,3,2,1,2,3,2,1 across each 9-wide cardinal face), a chisel band at y 292, and four
     * narrow slit windows on each cardinal face at y 289..291 opened through the skin and the shell; the broken
     * arched opening at ground level on the east face (x 6,344, y 279..286, three wide with a ragged wider row
     * at y 283 and a one-wide top, chisel ring with four worn blocks left brick). Behind it a brick balcony at
     * y 278 (walk 279, level with the snow at the east face), x 6,339..6,342 by z -708..-700, with a 1-high
     * chisel kerb on its well, north and south edges: a view down the shaft, it does not reach the stair. Tower
     * wall on the shell line (octagon 23 across) from y 301 to y 311, a chisel band at y 305..306, two tall slit
     * windows per cardinal face at y 307..310. Chisel corbel ring (25 across) at y 312..313; the crown on it at
     * y 314: merlons 3 tall with 1-wide gaps (two per cardinal face, two per diagonal), the eight corner posts
     * 5 tall (to y 318) and a chisel spire with a smooth slab tip at each diagonal midpoint (to y 319). Roof
     * (22 December 2026, owner: "add a roof to it and either stairs or a ladder to get on top"): a flat roof
     * closes the room at rows 312..313 inside the corbel ring: ceiling row 312 (chisel rim ring, brick field,
     * chisel ring 7 across with a brick 3 x 3 centre), paved deck row 313 (walk 314; chisel rim above the
     * wall, brick field, chisel ring at the cap's foot), except a stairwell at the deck's south-east side
     * (row 313 open at x 6,339..6,342, z -700 and x 6,339..6,341, z -699; ceiling row 312 open at
     * x 6,339..6,341, z -699 and x 6,339..6,340, z -698). On the deck a stepped cap: brick octagons 11 across
     * at y 314 and 7 across at y 315, a 3 x 3 chisel course at y 316, a chisel finial post at y 317..318 and a
     * smooth slab tip at y 319. The Endless Stair's spiral is carried on for 14 more steps from the landing
     * (walk 300) to the deck (walk 314), stations 47..55 and 0..4, rows 300..313, brick under each step: up the
     * south side by x 6,330..6,338 at z -697..-694 and the east side by x 6,339..6,342 at z -698..-701 (14
     * climbs). The wall, corbel and crown finish at y 319, Arda's ceiling (min_y -64, height 384): cells above
     * it cannot place.
     * The shaft template leaves out the shell cells of the arch and the slit windows this piece cuts. Only the
     * listed cells are written (the skin and core replace the rock inside its footprint). Built by
     * {@code build/tmp/make_moria_phase1.py}.
     */
    public static final String MORIA_DURIN_TOWER = "tolkienmobs:key_structures/moria_durin_tower";

    /**
     * The Moria Phase 2 City Gate 11 hall, built behind the open gate face at z -764 on the Phase 1 Road's end:
     * a sparse template 58 x 30 x 38 (x 6,433..6,490 by y 179..208 by z -801..-764; pin 6,433, 179, -801, the
     * north-west bottom corner). Interior 56 x 36 (x 6,434..6,489, z -800..-765), floor y 187 (walk 188, level
     * with the Road), ceiling y 208 with chisel beams over the x 6,441 + 8k lines and 12 lit blue hanging crystal
     * clusters (light 15) at y 207. Four octagonal pillars (5 x 5 shafts, 7-wide bases and capitals, 9-wide chisel
     * crown) at 6,447/6,476 by -791/-774, blue crystal braziers (light 15) at the corners and flanking the east
     * portal. South face at z -764 dressed across the hall width (brick base, chisel jambs and frame round the
     * 5 x 4 doorway at x 6,460..6,464, y 188..191, chisel rune band y 196-197, pilasters); the Phase 1 template
     * moria_road_gate now lays that doorway open (no bars). The gate's morguliron leaves hang open inside the hall
     * at z -765 (x 6,456..6,459 and 6,465..6,468, y 188..191, 32 bar cells). East wall x 6,490 has a 20-high
     * chisel portal (z -787..-778, y 188..201) onto the stair head of King's Road. Built by
     * {@code build/tmp/make_moria_phase2.py}.
     */
    public static final String MORIA_CITY_GATE_HALL = "tolkienmobs:key_structures/moria_city_gate_hall";
    /**
     * King's Road 9, the top street of the Dwarrowdelf core: the Phase 0 colonnade module (22 wide, 24 clear,
     * pillars every 16, blue braziers, chisel beams) cut east from City Gate 11 at floor y 184 (walk 185),
     * ceiling y 208: sparse template 115 x 25 x 22 (x 6,491..6,605, z -793..-772; pin 6,491, 184, -793).
     * A three-step stair at x 6,491..6,493 (z -787..-778) drops from the hall floor; pillars centred x 6,499 +
     * 16k (the two at 6,563 and 6,579 omitted at the junction with the avenue); doors in the south wall z -772 at
     * x 6,520..6,525 (down to Balin's Tomb) and x 6,592..6,598 (into stair shaft A, 7 wide, y 185..191);
     * east doorway at x 6,605 (z -787..-778, y 185..201) onto the lobby of the east street (Phase 3). The junction square x 6,563..6,584, z -793..-772 is left
     * unlisted (the avenue template owns it). Built by {@code build/tmp/make_moria_phase2.py}.
     */
    public static final String MORIA_KINGS_ROAD = "tolkienmobs:key_structures/moria_kings_road";
    /** Street stack, middle band: King's Road's module again at floor y 152 (walk 153), ceiling y 176, x 6,491..6,605, z -793..-772 (115 x 25 x 22; pin 6,491, 152, -793); closed dressed end walls at x 6,491 and x 6,605. North wall z -793 has the door into King's Hall at x 6,550..6,557 (air y 153..162, chisel jambs x 6,549 / 6,558, lintel y 163-164; added 22 December 2026). */
    public static final String MORIA_STREET_MIDDLE = "tolkienmobs:key_structures/moria_street_middle";
    /** Street stack, lower band: the module at floor y 120 (walk 121), ceiling y 144, x 6,491..6,605, z -793..-772 (115 x 25 x 22; pin 6,491, 120, -793); closed dressed end walls at x 6,491 and x 6,605. */
    public static final String MORIA_STREET_LOWER = "tolkienmobs:key_structures/moria_street_lower";
    /**
     * The avenue and the three junctions of the street stack, plus the open well: sparse template 22 x 90 x 78
     * (x 6,563..6,584, y 119..208, z -793..-716; pin 6,563, 119, -793). The junction squares (x 6,563..6,584,
     * z -793..-772) at each band: north wall, floor, ceiling beams and ceiling chisel ring, open south side into
     * the avenue; the row z -772 (a 21) is part of the junction, so the junction square joins the avenue body
     * at z -771 (fixed 22 December 2026: the row was left unlisted and natural stone sealed the body off).
     * The north-south avenue runs south from z -771 to a dressed end wall at z -716, the same
     * colonnade module (pillar centres z -763, -747, -731; blue braziers), at each band's floor (184, 152, 120).
     * The open well is a 7 x 7 air column (x 6,571..6,577, z -786..-780) from the lower street floor y 120 up to
     * the top street ceiling y 208, with a 1-high chisel kerb round it on the top and middle streets (y 185 and
     * 153) and a brick and chisel lining ring through the two rock bands (y 145..151 and 177..183). Built by
     * {@code build/tmp/make_moria_phase2.py}.
     */
    public static final String MORIA_AVENUE = "tolkienmobs:key_structures/moria_avenue";
    /**
     * Stair shaft A of the Dwarrowdelf core, beside the stacked streets' south wall at centre 6,595, -762: a
     * sparse template 17 x 90 x 19 (x 6,587..6,603, y 119..208, z -771..-753; pin 6,587, 119, -771). Octagonal
     * interior 15 wide (|dx|,|dz| <= 7, |dx|+|dz| <= 10) in a 17-wide brick shell with chisel bands at each level
     * (+4, +5) and the top y 208. The stair ring is 4 wide: 32 stations a turn on the square of radius 4 (the
     * corner stations own the diagonal wedge, 136 cells the turn), phase 25, 64 steps from cell y 121 to cell y
     * 184, brick under every step; the ring floor is y 120 (top 121), flush with the 7 x 7 landing platforms at
     * y 120, 152 and 184 (brick rim, chisel ring, smooth inside) with a blue crystal brazier and three mithril
     * bar posts each. Phase 25 puts station 0 at (-3, 4) = 6,592, 121, -758, right beside the lower landing: the
     * first step (facing east, top 122) is one block up from the landing, and step 62 at 6,591, 183, -759 is one
     * block down from the top landing (top 185), so the stair joins both landings. A 7-wide, 8-high portal runs
     * from the south wall of King's Road, the middle street and the lower street (chisel frame at z -772, opening
     * through the shell at z -770) across a brick and smooth corridor to each platform. One blue hanging crystal
     * cluster under the ceiling at 6,595, 207, -762. Built by {@code build/tmp/make_moria_phase2.py}.
     */
    public static final String MORIA_STAIR_SHAFT_A = "tolkienmobs:key_structures/moria_stair_shaft_a";
    /**
     * King's Hall 10, the heart of the Dwarrowdelf: sparse template 122 x 61 x 74 (x 6,493..6,614, y 147..207,
     * z -867..-794; pin 6,493, 147, -867). Interior 120 x 72 (x 6,494..6,613, z -866..-795), floor y 148 (walk
     * 149), ceiling y 206 (57 clear), brick and smooth 8 x 8 checker floor with a 3-wide brick border and a
     * 1-wide gold block inlay ring at 4 from the walls (356 gold blocks). Two rows of seven 9 x 9 octagonal
     * pillars (centres x 6,505 + 16k, z -848 and -813): 11-wide octagonal bases and capitals with 13-wide
     * chisel flares, chisel rings at y 158-159 and 184-185; chisel wall pilasters and rune band y 154-155;
     * chisel coffer grid on the ceiling. 14 purple crystal braziers (light 15) on the nave side of the pillars
     * and 21 purple hanging crystal clusters at y 205. North wall z -867 opens at x 6,541..6,566 onto the
     * Armouries' grand stair (step 1 is the hall's own cell at y 148, its high half flush with the hall floor
     * walk 149). South wall z -794 has the door from the middle street (added 22 December 2026): a 4-step
     * stair facing south at x 6,550..6,557, step k at cell y 153 - k in z -794..-797, chisel jambs x 6,549 /
     * 6,558 and chisel lintel y 163-164, descending north from the street floor 152 (walk 153) in 0.5 drops
     * onto the hall floor 148 (walk 149). Built by
     * {@code build/tmp/make_moria_phase2.py}.
     */
    public static final String MORIA_KINGS_HALL = "tolkienmobs:key_structures/moria_kings_hall";
    /**
     * The Armouries 17, north of King's Hall: sparse template 86 x 26 x 60 (x 6,511..6,596, y 131..156,
     * z -927..-868; pin 6,511, 131, -927). Interior 84 x 44 (x 6,512..6,595, z -926..-883), floor y 132 (walk
     * 133), ceiling y 153, old-style stone (cracked dwarven stone bricks scattered in walls, floor and ceiling,
     * chisel rune band y 138-139, wall pilasters every 8). The grand stair from King's Hall is 24 wide (x
     * 6,542..6,565), facing south, step k (k 1..16) at cell y 149 - k: step 1 at y 148 in the hall's wall,
     * its high half flush with the hall floor (walk 149), step 16 at y 133 above the Armouries floor (walk
     * 133), every drop 0.5, through a sloped 8-high tunnel at z -867..-882 (box top y 156 at z -868). Along
     * the north wall 5 furnaces (facing south), 5 anvils and 5 orange
     * crystal braziers; six iron bar racks (3 cells high, 9 long) along the west and east walls. North doorway
     * to the stair hall (27 December 2026): opening x 6,518..6,537, y 133..150, chisel lintel y 151..152 and
     * chisel jambs x 6,517 / 6,538; the two west forges moved off the doorway to x 6,544 and 6,588 (forges now
     * at x 6,544, 6,552, 6,566, 6,580, 6,588). Built by {@code build/tmp/make_moria_phase2.py}.
     */
    public static final String MORIA_ARMOURIES = "tolkienmobs:key_structures/moria_armouries";
    /**
     * The Armouries north stair hall (27 December 2026), the owner's stair from the Armouries down to the old
     * floor y 69 west hallway of the north cavern: sparse template 22 x 119 x 141 (x 6,517..6,538, y 35..153,
     * z -1,068..-928; pin 6,517, 35, -1,068), 75,284 cells (53,802 air). Three parts, south to north: the
     * landing 6 rows z -933..-928 (floor 132, 20 clear, ceiling 153, Armouries materials, two orange crystal
     * braziers); the 63-step straight stair z -996..-934 (step k at z -933 - k, cell y 133 - k, facing south,
     * 0.5 drops all the way, floor top 133.0 to 70.0), 20 wide (x 6,518..6,537) with chisel cornice under the
     * stepped ceiling (ceiling block y 153 at the top to y 94 at the foot, 20 to 23 clear) and 16 blue hanging
     * crystal clusters every 8 rows; and 3 bays of the West main hallway module (same phase, floor 69, 24 clear,
     * ceiling 94) at z -1,068..-997 joining the existing west hallway's south end row z -1,069 exactly. The end
     * wall of the unused floor y 35 west hallway at z -1,068 (x 6,517..6,538, y 35..60, 572 cells) is dressed in
     * the hallway stone mix ({@code carve_north_cavern.raw_rock}) instead of vanilla stone. Built by
     * {@code build/tmp/make_moria_armouries_stair.py}.
     */
    public static final String MORIA_ARMOURIES_STAIR = "tolkienmobs:key_structures/moria_armouries_stair";
    /**
     * Phase 5 Waiting Stairs (27 December 2026), piece 1 of the Deeps: the stair down from the east end of the lower
     * street to the P1 passage toward the Den of Forgotten Stars. Sparse template 12 x 46 x 54 (x 6,509..6,520, y
     * 84..129, z -771..-718; pin 6,509, 84, -771), 6,480 cells (air 4,342, bricks 1,100, chiseled 515, stairs 360,
     * cracked 107, smooth 48, crystal braziers 6, hanging crystal clusters 2). Top opening in the lower street's
     * south wall row z -772, 10 wide x 8 high (x 6,510..6,519, y 121..128), chisel jambs x 6,509 / 6,520 and chisel
     * lintel y 129. Three flights of 12 steps, 10 wide, facing north (high side toward the higher row; the stairs
     * were turned 180 degrees on 28 December 2026 from facing south), every drop 0.5, with 6-deep landings at floor
     * 108, 96 and 84 (floor top 121.0 down to 85.0); 4 orange and 2 blue crystal braziers and 2 blue hanging crystal
     * clusters. The foot landing opens east through the P1 doorway in x 6,520 (z -723..-718, y 85..89, 6 wide x 5 high;
     * brick wall y 90..92; chisel jambs z -724 in this template and z -717 in P1, both y 85..92) into the P1 passage
     * (moria_p1_passage, piece 3). The doorway was lowered from 8 high (y 85..92) to 5 high on 28 December 2026 to
     * match the vault of the rebuilt P1 tunnel (18 cells, backup in
     * {@code run/chunk-trim-backup/20261228-phase5-p1-vault/}). The street cells for the top opening are hand-patched
     * into {@code moria_street_lower.nbt} (backup in {@code run/chunk-trim-backup/20261227-phase5-stairs/});
     * {@code make_moria_phase2.py} does not reproduce them. Built by {@code build/tmp/make_moria_phase5_stairs.py}.
     */
    public static final String MORIA_WAITING_STAIRS = "tolkienmobs:key_structures/moria_waiting_stairs";
    /**
     * Phase 5 Den of Forgotten Stars (27 December 2026), piece 2 of the Deeps, under the lower street: a natural cave
     * (layout spec DEN in {@code build/tmp/phase5_layout.py}, noise seed 2101; 1,981 floor columns, x 6,532..6,586, z
     * -818..-762), floor y 80 (103 cells a block higher at 81), roof block y 92 at the rim rising to y 108 at the apex,
     * single-thick raw rock walls and 2-thick roof in the {@code carve_north_cavern.raw_rock} mix. Sparse template
     * 64 x 42 x 67 (x 6,527..6,590, y 78..119, z -822..-756; pin 6,527, 78, -822), 49,096 cells (air 37,372, cobbled
     * 5,569, dwarven stone 2,993, mossy 1,984, cracked bricks 888, water 90, ore_mithril 137,
     * ladders 39, blue hanging crystal clusters 24). Pool x 6,553..6,561, z -795..-791 (45 cells, bottom 78, water
     * 79..80). Entry from the lower street: a 5 x 5 floor hole at y 120 (x 6,555..6,559, z -784..-780; 24 air + the
     * ladder top rung at 6,557, -780) with a 1-high chisel kerb ring at y 121 (21 cells, 3-wide gap on the north side
     * x 6,556..6,558), hand-patched into {@code moria_street_lower.nbt} (backup in
     * {@code run/chunk-trim-backup/20261227-phase5-den/}); {@code make_moria_phase2.py} does not reproduce it. Below
     * the hole a 5 x 5 shaft (y 81..119) with raw rock ring walls and a north-facing ladder at x 6,557, z -780 (39
     * rungs y 81..119), open at its foot through a 5-wide x 4-high north doorway (z -785, y 81..84). The P1 south
     * mouth was opened to air for the vaulted P1 tunnel on 28 December 2026 (29 wall cells at z -764, x 6,548..6,553,
     * y 81..85; backup in {@code run/chunk-trim-backup/20261228-phase5-p1-vault/}; the 144 wall cells opened for the
     * first rough tunnel on 27 December 2026 are closed again; {@code make_moria_phase5_den.py} does not reproduce
     * them). The P2 west mouth was opened to air on 28 December 2026 (78 wall cells at x 6,531..6,533, z -800..-792,
     * y 81..89; backup in {@code run/chunk-trim-backup/20261228-phase5-p2/}); the P3 north-east mouth was opened to
     * air on 28 December 2026 (107 wall cells at x 6,571..6,580, z -814..-807, y 81..90; backup in
     * {@code run/chunk-trim-backup/20261228-phase5-p3/}). Built by {@code build/tmp/make_moria_phase5_den.py}.
     */
    public static final String MORIA_DEN_OF_STARS = "tolkienmobs:key_structures/moria_den_of_stars";
    /**
     * Phase 5 P1 passage (27 December 2026, rebuilt 28 December 2026), piece 3 of the Deeps: the tunnel from the
     * Waiting Stairs foot doorway to the Den of Forgotten Stars south side. The owner asked to make it more like
     * the tunnel from the Great West Cave to the Endless Stair, so since 28 December 2026 it is the Road's vaulted
     * tunnel: the owner's straight module, corner and raise/lower step pieces from {@code build/tmp/make_moria_phase1.py}
     * (STRAIGHT_ROWS, STEP_ROWS, CORNER_ROWS; 11 wide, 7 rows a tile: smooth 3-wide floor between brick, brick walls,
     * vault of upside-down brick stairs and top slabs stepping in over dy 4..6, chisel band, hanging blue crystal on
     * the pinch rows, smooth-stair benches on the bench rows). The west leg runs east along z -720 from x 6,521 to
     * x 6,541 (21 rows, floor row 84); the owner's corner stands turned 180 degrees at the bend point (6,550, -720)
     * (x 6,542..6,555, z -728..-715; west then north, like Road bends 1 and 3); the north leg runs north along
     * x 6,550 from z -729 to z -764 (8 module rows and 4 raise/lower step tiles of 7 rows, slab rows at z -738,
     * -746, -754, -762). Floor rows 84 -> 80: floor top 85.0 at the foot landing, slab tops 84.5, 83.5, 82.5, 81.5,
     * floors 84.0, 83.0, 82.0, 81.0, Den floor 81.0 (8 drops of 0.5). The stair doorway in x 6,520 was lowered to
     * 5 high (y 85..89) to match the vault; the 8 chisel south jamb cells stay at x 6,520, z -717, y 85..92 (the
     * north jamb z -724 is in the Waiting Stairs). Sparse template 36 x 13 x 50 (x 6,520..6,555, y 80..92, z -764..
     * -715; pin 6,520, 80, -764), 5,978 cells (air 2,402, brick 2,307, smooth 374, brick stairs 303, brick slabs 230,
     * smooth stairs 180, chiseled 109, chisel stairs 40, smooth slabs 12, chisel slabs 10, blue hanging crystals 11).
     * Every cell the pre-P1 Den template holds stays with the Den; the 29 Den wall rock cells in the tunnel air at the
     * mouth row z -764 (x 6,548..6,553, y 81..85) are opened to air in {@code moria_den_of_stars.nbt} (backup in
     * {@code run/chunk-trim-backup/20261228-phase5-p1-vault/}; {@code make_moria_phase5_den.py} does not reproduce
     * them). Built by {@code build/tmp/make_moria_phase5_p1.py}.
     */
    public static final String MORIA_P1_PASSAGE = "tolkienmobs:key_structures/moria_p1_passage";   // pin 6,520, 80, -764 (was 6,520, 79, -770 until 28 December 2026)
    /**
     * Phase 5 P2 tunnel (28 December 2026), piece 4 of the Deeps: the rough natural tunnel from the Den of
     * Forgotten Stars west side to the Foot of the Endless Stair chamber east side (layout spec P2 in
     * {@code build/tmp/phase5_layout.py}; 2,338 plan columns, x 6,360..6,542, z -802..-677, centreline length
     * 228.27). Raw rock ({@code carve_north_cavern.raw_rock}), 1-thick walls, roof block row 9..11 above the floor
     * cell (8..10 clear) with mithril ore and cracked bricks, 13 blue hanging crystal clusters. Walk: 12
     * level runs and 11 drops of 4 blocks (8 half-steps of 0.5 each, bottom slabs at the floor row), 44 drop from
     * the Den floor top 81.0 (row 80) to the Foot floor top 37.0 (row 36); a 0.5-Lipschitz pass on the plan grid
     * lowers 47 corner-fringe columns (max 1.5) so every neighbouring pair steps 0 or 0.5. Sparse template
     * 175 x 58 x 128 (x 6,359..6,533, y 35..92, z -803..-676; pin 6,359, 35, -803), 33,301 cells (air 20,058,
     * cobbled 6,198, dwarven stone 3,052, mossy 1,833, cracked bricks 1,483, bottom slabs 432: cobbled 226,
     * dwarven stone 97, mossy 78, cracked 31, ore_mithril 232, blue hanging crystal clusters
     * 13). Den mouth: the 78 Den wall rock cells in the tunnel air (x 6,531..6,533, z -800..-792, y 81..89) are
     * opened to air in {@code moria_den_of_stars.nbt} (backup in {@code run/chunk-trim-backup/20261228-phase5-p2/};
     * {@code make_moria_phase5_den.py} does not reproduce them); the 1,483 Den template cells in the P2 footprint
     * stay with the Den. Foot side: the 43 P2 columns shared with the Foot draft (x 6,360..6,366, z -685..-677) are
     * at floor row 36 (walk 37.0 = Foot floor) and the tunnel ends in a closed raw rock cap at x 6,359; the Foot
     * build will open the junction later. Passes under the aqueduct's west channel at x 6,380..6,392, z -700..-696:
     * floor rows 40..41, highest P2 cell y 53, 12 rock layers below the channel box (y 66, water about 73). Built
     * by {@code build/tmp/make_moria_phase5_p2.py}.
     */
    public static final String MORIA_P2_PASSAGE = "tolkienmobs:key_structures/moria_p2_passage";
    /**
     * Phase 5 P3 tunnel (28 December 2026), piece 5 of the Deeps: the rough natural tunnel from the Den of
     * Forgotten Stars north-east side up to the Caves of Thrym (cave 1 and the cave 2 west edge) (layout spec
     * P3 in {@code build/tmp/phase5_layout.py}; 2,167 plan columns, x 6,570..6,637, z -1,013..-802, centreline
     * length 213.32). Raw rock ({@code carve_north_cavern.raw_rock}), 1-thick walls, roof block row 9..11 above
     * the floor cell (8..10 clear) with mithril ore and cracked bricks, 12 blue hanging crystal clusters.
     * Climb: 12 level runs (10.484 x11 + 14.0 last) and 11 rises between them (10 rises of 4 blocks and one rise
     * of 2 blocks, 8 half-steps of 0.5 per 4-block rise, bottom slabs at the floor row), 42.0 rise from the Den
     * floor top 81.0 (row 80) to the Caves of Thrym floor top 123.0 (row 122); a 0.5-Lipschitz pass on the plan
     * grid lowers 7 corner-fringe columns by 0.5 so every neighbouring pair steps 0 or 0.5. Sparse template
     * 70 x 56 x 208 (x 6,569..6,638, y 79..134, z -1,014..-807; pin 6,569, 79, -1,014), 30,749 cells (air 19,031,
     * cobbled 5,386, dwarven stone 2,844, cracked bricks 1,616, mossy 1,244, bottom slabs 412: cobbled 209,
     * dwarven stone 108, mossy 52, cracked 43, ore_mithril 204, blue hanging crystal clusters
     * 12). Den north-east mouth: the 107 Den wall rock cells in the tunnel air (x 6,571..6,580, z -814..-807,
     * y 81..90) are opened to air in {@code moria_den_of_stars.nbt} (backup in
     * {@code run/chunk-trim-backup/20261228-phase5-p3/}; {@code make_moria_phase5_den.py} does not reproduce
     * them); the 1,528 Den template cells in the P3 footprint stay with the Den. Thrym side: the 96 P3 columns
     * shared with the Caves of Thrym draft (cave 1: 81, cave 2 west edge: 53; x 6,625..6,637, z -1,013..-997)
     * are at floor row 122 (walk 123.0 = cave floor 122); the closed raw rock cap at x 6,638 was opened on 28 December
     * 2026 by the Caves of Thrym build (463 P3 cells opened to air; backup in {@code run/chunk-trim-backup/20261228-phase5-thrym/}). Passes under the Armouries box (x 6,589..6,596,
     * z -903..-868, 119 columns): P3 floor rows 92..100, highest P3 cell y 112, Armouries lowest built cell
     * y 131 (18 clear). Built by {@code build/tmp/make_moria_phase5_p3.py}.
     */
    public static final String MORIA_P3_PASSAGE = "tolkienmobs:key_structures/moria_p3_passage";
    /**
     * Phase 5 piece 6, 18 Caves of Thrym Thistledeep (28 December 2026), the Deeps: three natural rock caves at
     * floor row 122 (walk top 123.0, the P3 tunnel top) joined by two necks, under the Second Hall and west of the
     * chasm (layout shape THRYM in {@code build/tmp/phase5_layout.py}; union 2,545 plan columns: cave 1 785, cave 2
     * 1,019, cave 3 1,021; x 6,612..6,688, z -1,034..-959). Floor block row 122 (raw rock, base row 121 below) in
     * every cave column. Two pools, bottom 120, water 121..122 (2 deep, surface flush with walk 123): cave 2
     * x 6,638..6,648, z -1,006..-999 (88 columns; the draft x 6,636..6,648 took 5 P3 floor columns, so it moved 2
     * blocks east) and cave 3 x 6,658..6,669, z -980..-971 (120 columns). Dome per cave from the cave's own depth
     * in its shape: roof block row 132 at the rim (10 clear) to 136 (cave 1), 140 (cave 2) and 136 (cave 3) at the
     * apex; at the two necks (shape overlap, 116 and 164 columns) the roof is the higher of the two domes, so the
     * ceiling is smooth everywhere (no neighbour roof step over 2). Raw rock ({@code carve_north_cavern.raw_rock}),
     * 1-thick walls, roof block + skin, sparse cracked bricks in the roof and walls, mithril ore in
     * the walls, 25 blue hanging crystal clusters under the roof. Sparse template 79 x 22 x 78 (x 6,611..6,689,
     * y 120..141, z -1,035..-958; pin 6,611, 120, -1,035), 41,323 cells (after the stair edit: air 29,079,
     * cobbled 5,761, dwarven stone 2,868, cracked bricks 2,261, mossy 783, water 416, ore_mithril 130, hanging
     * blue crystals 25). P3 junction: every P3 template cell stays with P3, and the 463 P3 cells in the cave air are
     * opened to air in {@code moria_p3_passage.nbt} (the closed raw rock cap at x 6,638: 27 cells at z -1,007..-1,005,
     * y 123..132; P3 roof and roof skin under the Thrym dome: 436 cells; backup in
     * {@code run/chunk-trim-backup/20261228-phase5-thrym/}; {@code make_moria_phase5_p3.py} does not reproduce
     * them); the 96 P3 columns shared with the caves stay at floor row 122. Applied to the Chapter 2 save: 41,786
     * cells in 22 chunks of {@code r.12.-3.mca}, {@code r.12.-2.mca} and {@code r.13.-2.mca}, 0 outside changes,
     * {@code check_region} OK; region backups in {@code run/chunk-trim-backup/20261228-phase5-thrym/}. Verified by
     * {@code build/tmp/verify_moria_phase5_thrym.py} (read only). The rock stair down to the Ledge of Woe was built
     * on 28 December 2026 as piece 7, {@link #MORIA_THRYM_STAIR} (88 Thrym cells taken, 73 changed: 52 cave 3
     * floor/base + 16 east wall cells open to air, 5 roof/skin blocks). Built by
     * {@code build/tmp/make_moria_phase5_thrym.py}.
     */
    public static final String MORIA_THRYM_CAVES = "tolkienmobs:key_structures/moria_thrym_caves";
    /**
     * Phase 5 piece 7, the 19 stair from the Caves of Thrym down to the Ledge of Woe (28 December 2026), the
     * Deeps: a rough natural rock stair 6 wide at z -986..-981, running east from cave 3's floor at x 6,671
     * (floor row 122, walk top 123.0) down 18 steps to the ledge landing at x 6,689 (floor row 104, walk top
     * 105.0; the Ledge of Woe itself is not built yet). x 6,671 is cave 3's existing floor row 122 (base row
     * 121), unchanged; the 18 steps are x 6,672..6,689, floor row F = 122 - (x - 6,671) = 121..104, 6 wide
     * z -986..-981 (108 step columns) with raw rock base F-1 and raw rock floor F; 8 clear air cells above
     * every step. In the 29 cave 3 plan columns inside the stair the stair air opens to the cave above row
     * 122; in the 79 rock columns east of the cave 3 wall the tunnel has roof block R = F+9 and roof skin
     * R+1, with 1-thick raw rock walls; roof and walls use the raw rock mix with sparse cracked bricks and
     * mithril ore (17 cells), floors are plain raw rock. New template {@code moria_thrym_stair.nbt}: box
     * 18 x 25 x 8 (x 6,672..6,689, y 103..127, z -987..-980; pin 6,672, 103, -987), 1,236 cells (air 654,
     * cobbled 312, mossy 86, cracked bricks 86, dwarven stone 81, ore_mithril 17). Every cell already listed
     * in {@code moria_thrym_caves.nbt} stays with Thrym and is edited there: 88 cells taken (x 6,671 stays),
     * 73 state changes: 52 cave 3 floor/base cells open to air (x 6,672..6,677, rows 121..122), 16 east wall
     * cells open to air and 5 roof/skin blocks change (x 6,675..6,678, y 123..128); the 6 first-step cells at
     * x 6,672 row 121 and 9 roof/skin cells already held the stair's state. The Thrym template is 41,323 cells
     * after the edit. Applied to the Chapter 2 save: 1,309 cells in 2 chunks of {@code r.13.-2.mca}, 7 palette
     * entries added, read-back 0 bad, 0 outside changes, {@code check_region} OK; backups in
     * {@code run/chunk-trim-backup/20261228-phase5-stair/}. Verified by
     * {@code build/tmp/verify_moria_phase5_stair.py} (read only). The east end at x 6,690 opened onto the
     * Ledge of Woe on 28 December 2026 (built as piece 8, {@link #MORIA_LEDGE_OF_WOE}; the stair template did
     * not change). Built by {@code build/tmp/make_moria_phase5_stair.py}.
     */
    public static final String MORIA_THRYM_STAIR = "tolkienmobs:key_structures/moria_thrym_stair";
    /**
     * Phase 5 piece 8, the 19 Ledge of Woe (28 December 2026), the Deeps: a stone ledge cut 6 blocks into
     * the chasm's west wall at floor row 104 (walk top 105.0), 60 long at z -1,023..-964, open to the chasm
     * void on the east. At each z the 6 cells just west of the void edge at y 104 (x a(z)-6..a(z)-1, a(z) the
     * first chasm air x at y 104, 6,696..6,700) hold the floor row 104: the back row x a(z)-6 is dwarven
     * stone bricks, the other 5 cells cobbled dwarven stone (60 brick + 300 cobbled). Above it 8 clear air
     * cells y 105..112 in all 6 columns; 2 blue crystal braziers (lit) stand on the floor against the back row
     * at z -1,018 and -969 (x a(z)-5, y 105). Raw rock skin ({@code carve_north_cavern.raw_rock}) dresses the
     * natural stone faces first exposed by the notch: the back wall x a(z)-7 (416 cells; the stair owns the 8
     * rows at z -987..-980), the ceiling y 113 (300 cells, x a-6..a-2; x a-1 y 113 is chasm rock) and the
     * end walls at z -1,024 and -963 (88 cells). Sparse template {@code moria_ledge_of_woe.nbt}: box 11 x 10 x
     * 62 (x 6,689..6,699, y 104..113, z -1,024..-963; pin 6,689, 104, -1,024), 3,504 cells (air 2,398, raw rock
     * 804, cobbled 240, bricks 60, blue braziers 2). Every cell already listed in {@code moria_chasm.nbt} stays
     * with the chasm and is edited there: the 540 chasm rock cells of the lip column x a(z)-1, y 104..112 in
     * the notch are taken, 501 state changes (480 cells open to air, 21 floor cells to cobbled dwarven stone;
     * the other 39 floor cells were already cobbled). Stair junction: the stair landing at x 6,689, z -986..-981,
     * floor 104 (walk top 105.0) opens at x 6,690 through the 6 x 8 mouth (y 105..112) straight onto the ledge
     * floor; the stair's side walls at z -987 and -980 stay with the stair (64 ring cells skipped); no stair
     * cell changes. The chasm template stays 613,084 cells. Applied to the Chapter 2 save: 4,005 cells in 4
     * chunks of {@code r.13.-2.mca} (418,-64..-61), 7 palette entries added, read-back 0 bad, 0 outside changes,
     * {@code check_region} OK; backups in {@code run/chunk-trim-backup/20261228-phase5-ledge/}. Verified by
     * {@code build/tmp/verify_moria_phase5_ledge.py} (read only). Built by
     * {@code build/tmp/make_moria_phase5_ledge.py}.
     */
    public static final String MORIA_LEDGE_OF_WOE = "tolkienmobs:key_structures/moria_ledge_of_woe";
    /**
     * Phase 5 piece 23, the Foot of the Endless Stair (29 December 2026; cave rework 29 December 2026), the Deeps:
     * a natural rock cave hall round the shaft foot, on the approved v2 shapes {@code FOOT} + {@code FOOT_THROAT}
     * (1,733 + 6 = 1,739 plan columns, x 6,306..6,366, z -691..-646). Floor block row 36 (raw rock, base row 35) in
     * every column; vault from roof block row 50 at the rim to 72 at the middle, cosine on the shape depth (roof
     * block row C = 50 + round(22 * (1 - cos(pi * u)) / 2), u = (D - 1) / 21; neighbour roof steps 0..2); 1-thick raw
     * rock walls round the cave air and 2-thick roof (roof block row C with sparse mithril ore and cracked bricks,
     * skin C+1 raw rock), raw rock mix with mithril ore (203 cells). Pool (reworked 29 December 2026): natural noisy
     * outline, 271 columns (x 6,342..6,360, z -682..-663), flush with the ground: base row 29, bed row 30, water
     * rows 31..36 (6 deep, surface top 37.0 = floor top; the old raised pool surface 43.0 and its rock rim and
     * sluice are gone), raw rock bank liner rows 29..35 in 60 cave columns; the 59 P2 tunnel-mouth columns stay
     * dry. Floor-level outlet: water row 36 (bed row 35) from the pool east edge east along z -670..-668 to x 6,366
     * (16 stream columns), then the vein channel. 6 hanging blue crystal clusters under the roof. North throat
     * x 6,330..6,335 at z -691 (6 wide = doorway x span): floor row 36, air y 37..44, chisel frame (lamps: chisel
     * jambs x 6,329 and 6,336, y 37..45, chisel lintel y 45, x 6,329..6,336 = 24 chisel cells), raw rock wall above
     * the lintel. Doorway to the shaft bottom: the 96 doorway cells x 6,330..6,335, y 37..44 at z -693 and z -692
     * are open in the shaft and tower templates. P2 junction: the 59 P2 template columns in the Foot plan are
     * open to the Foot cave air in {@code moria_p2_passage.nbt} (227 P2 cells to air); the P2 floor row 36 and base
     * row 35 stay with P2 where present. New sparse template {@code moria_foot_of_the_endless_stair.nbt}: box
     * 63 x 45 x 47 (x 6,305..6,367, y 29..73, z -691..-645; pin 6,305, 29, -691), 44,600 cells (air 33,584, water
     * 1,642, cobbled 4,544, dwarven stone 2,219, cracked bricks 1,252, mossy 1,123, ore_mithril 203, chisel 24,
     * 3 stair cells at the vein stair foot, hanging blue clusters 6). Applied to the Chapter 2 save; the stair-foot lava that covered the landing and
     * lowest stair flights was reverted from the pre-vein backup region (0 lava left). Verified by
     * {@code build/tmp/verify_moria_phase5_foot.py} (read only). Built by
     * {@code build/tmp/make_moria_phase5_foot.py}.
     */
    public static final String MORIA_FOOT_OF_THE_ENDLESS_STAIR = "tolkienmobs:key_structures/moria_foot_of_the_endless_stair";
    /**
     * Mithril Vein (29 December 2026; cave rework 29 December 2026), piece 22 of Phase 5: a natural rock cave east
     * of the Foot of the Endless Stair chamber (clamp x 6,367..6,466, z -662..-633), 2,493 plan columns, floor
     * block row 28 on base row 27 (raw rock), vault ceiling block row 49 at the rim to 59 at the middle (20..30
     * clear) and roof skin above; the old hall box (x 6,366..6,467, z -663..-632, rows 27..60) is filled solid
     * outside the cave outline. 1-thick raw rock walls with mithril seams (10% ore_mithril + 7% cracked in walls,
     * 10% + 6% in the ceiling; 707 wall and 250 ceiling ore cells; 1,105 ore_mithril in the template), 16 blue
     * hanging crystal clusters and 8 lit blue crystal braziers on the dry floor. 8-step cracked dwarven stair
     * from the chamber floor 36 at x 6,358..6,365 (z -658..-647, stair rows 36..29 facing west) through the
     * opening in the chamber's east rock x 6,366 (z -658..-647, y 29..42). Waterfall now visible in the cave: the
     * Foot pool is flush with its floor (surface 37.0), the spill runs at floor level row 36 from the Foot outlet
     * x 6,366 east through a rock-cut channel x 6,367..6,380, z -670..-668, turns south x 6,378..6,380, z -669..-661
     * (1-deep water row 36, bed row 35, rock cover row 37 and roof row 38), pours through the north rock at z -661
     * into a 3-wide water column x 6,378..6,380, z -660, rows 28..36 inside a 1-deep tall recess of the north cave
     * wall open to the cave at z -659, and lands on the cave floor (top 29.0) in a natural plunge basin. Natural
     * 1-deep rill (water row 28, bed row 27): winding river (289 columns) with the plunge basin (62) from the fall
     * east-south-east to a natural still pool (220 columns, x 6,440..6,465, z -652..-641). Template pin 6,357, 27,
     * -671, box 111 x 34 x 40 (x 6,357..6,467, y 27..60, z -671..-632), 113,372 cells (air 58,745, raw rock mix
     * 52,783, ore_mithril 1,105, water 622, 93 stair cells, 16 hanging blue clusters, 8 blue crystal braziers);
     * Foot template edit 37 cells. Applied to the Chapter 2 save. Verified by
     * {@code build/tmp/verify_moria_phase5_vein.py} (read only). Built by
     * {@code build/tmp/make_moria_phase5_vein.py}.
     */
    public static final String MORIA_MITHRIL_VEIN = "tolkienmobs:key_structures/moria_mithril_vein";
    /**
     * Balin's Tomb (23 December 2026), south of King's Road in place of the old Chamber of Mazarbul: the owner's
     * own tomb structure, turned 90 degrees so its front (the oak planks) faces north, and re-paletted block by
     * block into the Moria set. Sparse template 32 x 255 x 50 (x 6,507..6,538, y -64..190, z -771..-722; pin
     * 6,507, -64, -771), 21,623 cells: 10,128 air, 6,997 dwarven stone, 3,154 brick (152 where the vanilla
     * bookshelves stood, 792 in the old passage and 2,210 lining the well shaft), 217 cobbled, 205 slab dwarven
     * stone bricks, 268 chiseled (52 the tomb lid, door frames and threshold, 66 the passage and 150 the well's
     * chisel bands), 12 cobbled stairs, 66 brick stairs (the passage's), 61 cobbled slabs, 29 lava, 22 blue
     * crystal braziers, 22 cobbled walls, 16 morguliron bars (for the 16 glass blocks over the lava slot), 16
     * blue hanging crystal clusters, 12 smooth slabs and 2 bedrock. The well (24 December 2026): the owner's
     * 2 x 1 opening in the floor at x 6,522..6,523, z -730 runs down to bedrock, air y -63..172 (470 cells),
     * lined with dwarven stone bricks x 6,521..6,524, z -731..-729 with a chisel band every 16 blocks
     * (y -64, -48, ..., 160) and bedrock at y -64. Room 32 x 14 x 39 (x 6,507..6,538, floor 172 (walk
     * 173), front face z -760, z -760..-722), open to natural rock above the vault ribs; 6-wide front doorway
     * x 6,520..6,525 (air y 173..178, 179 in the middle four), the porch behind it 4 wide, the door frames at
     * x 6,519 and 6,526, the hall 20 wide with the library shelves along both side walls and the tomb on the
     * axis. The vanilla oak sign is dropped with its text. Its stair passage is the old one, copied cell for
     * cell: 6 wide (x 6,520..6,525), through the door in King's Road's south wall at z -772 (air y 185..189,
     * chisel lintel y 190) and 11 steps down z -771..-761 (last step floor 173, air 174..179, ceiling 180) onto
     * the room floor at 172. The old moria_mazarbul is removed. Built by {@code build/tmp/make_moria_tomb.py}.
     */
    public static final String MORIA_BALINS_TOMB = "tolkienmobs:key_structures/balins_tomb";
    /**
     * The east street (Phase 3), off the east end of King's Road: sparse template 32 x 25 x 165 (x 6,606..6,637,
     * y 184..208, z -936..-772; pin 6,606, 184, -936). The Phase 0 colonnade module turned north-south: 22 wide
     * (wall rows x 6,616 and 6,637, walkway x 6,622..6,631, side aisles), floor y 184 (walk 185), ceiling 208,
     * pillars every 16 at z -934, -918, -902, -886, -870, -854, -838, -822, -806 and -790, blue braziers (10),
     * corbel arches, blue hanging clusters (10), closed dressed end wall at z -772. Behind King's Road's east
     * wall (x 6,605, doorway z -787..-778, y 185..201 opened in moria_kings_road) a 10 x 24 lobby (x 6,606..6,615,
     * z -788..-777) with a doorway in the street's west wall x 6,616 (z -787..-778, y 185..201, chisel jambs and
     * lintel). The street extends 64 north (z -936..-873) to the Second Hall's south wall row z -937 and its
     * doorway; the last pillar centre at z -790 ends at z -788, clear of the lobby doorway (z -787..-778). Built
     * by {@code build/tmp/make_moria_phase3.py}.
     */
    public static final String MORIA_EAST_STREET = "tolkienmobs:key_structures/moria_east_street";
    /**
     * Second Hall 7 (Phase 3): sparse template 98 x 61 x 106 (x 6,605..6,702, y 183..243, z -1042..-937; pin
     * 6,605, 183, -1042). Interior 96 x 104 (x 6,606..6,701, z -1041..-938), floor y 183 (walk 184), ceiling 243
     * (59 clear), brick and smooth checker floor with chisel border, 12 9 x 9 octagonal pillars at x 6,631 and
     * 6,677, z -1029, -1013, -997, -981, -965 and -949 with 11-wide bases and capitals and 13-wide chisel flares,
     * stepped pointed transverse arches across the nave at each pillar row (soffit y 212 at the nave edges
     * rising to y 240 at x 6,654), stepped longitudinal ribs over every bay between them, flat aisle bands with
     * soffit y 228, chisel ceiling grid, 12 blue crystal braziers on the nave side of the pillars and 24 blue
     * hanging clusters at the bay centres; wall pilasters and chisel rune band y 189-190. South doorway at z
     * -937 (x 6,622..6,631, one stair step facing south from the east street's walk 185 down to the hall's
     * 184, chisel jambs and lintel). The east row x 6,702 is the chasm lip: a 2-high parapet (y 184-185) open
     * above on the interior rows z -1041..-938, with the 3-wide bridge mouth at z -990..-988 (stair cells y 183
     * facing west, air to the ceiling); the corner columns at z -1042 and z -937 stay solid wall to the ceiling
     * (no open corner over the chasm). The row z -1042 is a shared wall: the Dimrill gallery's south wall at
     * z -1042 is this template's north wall at x 6,605..6,702. Built by {@code build/tmp/make_moria_phase3.py}.
     */
    public static final String MORIA_SECOND_HALL = "tolkienmobs:key_structures/moria_second_hall";
    /**
     * The chasm 8 (Phase 3; owner rework 22 December 2026: walls flush with the hall lips, the rock under the
     * halls cut back in a wave, 16 longer each way with the crack carried on in the walls; 24 December 2026:
     * box extended to z -1,070..-909 with the wall cracks, their downward continuation and the rope bridge):
     * sparse template 33 x 217 x 162 (x 6,694..6,726, y 30..246, z -1,070..-909; pin 6,694, 30, -1,070). A natural rift carved in
     * the raw rock: between the halls (z -1041..-938) the void is a full 14-wide slot (x 6,703..6,716) flush
     * against the hall lip rows x 6,702 and 6,717, floor to vault every row; in z -1039..-940 the rock under
     * the hall floors is cut back in a wave, up to 7 columns each side (west to x 6,696 under the Second Hall
     * floor, east to x 6,723 under the First Hall floor), each column stepped 4 lower than the last so the
     * walls curve out from the lip. Past the halls the crack runs 16 blocks each way (north z -1057..-1042,
     * south z -937..-922), winding 3 blocks each side of the hall axis and narrowing 14, 15, 17, 18, 19, 19,
     * 18, 17, 16, 14, 12, 10, 8, 6, 4, 2 to a 2-wide cleft; the north crack stays at or below y 180 so the
     * Dimrill Stair corridor (floor 181) passes over it, and the south crack stops under the hillside (vault
     * 222, rock roof to 226; the natural ground there is 240 and higher). Between the halls an undulating raw
     * rock floor at y 33..44, air up to a rough raw rock vault at y 227..242 and a raw rock roof listed up to
     * y 246 under the natural rock; one-cell raw rock skin (cobbled, dwarven stone, mossy, cracked mix) on
     * every face of every carved column; the closed north end at z -1042 is a listed raw rock wall from y 181
     * to 246 (the corridor's south wall there is left to the chasm); no light. The cells of the bridge box
     * (x 6,703..6,716, y 176..182, z -991..-987) are owned by the bridge template (its 3-wide deck lies on
     * z -990..-988 and the rest of the box is listed air). 24 December 2026, owner-approved wall cracks and
     * their downward continuation, written into the template the same day: the north crack (10 wide at the
     * face z -1042, x 6,705..6,714, widening to 28 wide at z -1,069, through the Dimrill vestibule and its
     * back wall z -1055), the south crack (14 wide at the face z -937, closing to 1 wide at z -910) with its
     * new masonry wall across the old opening (raw rock pattern copied from the cap face), both carried down
     * as a slot of their base-row width from y 181 to the chasm bottom (floor y 33..44, raw rock floor and
     * one-cell raw rock skin like the rest of the chasm bottom), and the owner's rope bridge across the north
     * crack (135 cells, x 6,701..6,719, y 179..185, z -1,051..-1,045: dark oak log deck and posts, oak fence
     * rails, dark oak and spruce slabs). The vestibule cells in that box (floor, air, wall) are listed by this
     * template, not by the Dimrill stair. Built by
     * {@code build/tmp/make_moria_phase3.py}.
     */
    public static final String MORIA_CHASM = "tolkienmobs:key_structures/moria_chasm";
    /**
     * The cavern north of the chasm (24 December 2026), idea 1 enlarged with the north end broken up. Sparse
     * template 137 x 302 x 261 (x 6,641..6,777, y -60..241, z -1,330..-1,070; pin 6,641, -60, -1,330),
     * 3,674,972 cells: 3,515,274 air and 159,698 raw rock (cobbled dwarven stone 79,943, dwarven stone
     * 39,440, mossy cobbled dwarven stone 20,387, cracked dwarven stone bricks 19,928). The north end of the
     * chasm's north crack (its last row is z -1,069, x 6,696..6,723, 28 wide, floor y 38..43, arch to y 240)
     * opens into this cavern at z -1,070: the mouth is the exact crack section (5,252 air cells, checked cell
     * for cell against the chasm at z -1,069, 0 differences; the chasm lists no cells at z -1,070, so the two
     * templates share 0 cells). The throat flares from 28 wide to full width (half-width 68, about 136 wide)
     * in 46 blocks, the roof comes down from the crack arch to the cavern dome over 40 blocks. The floor
     * starts on the crack floor per column and drops north in two shelves (0.545 at k 18, 0.75 at k 38, 1.0
     * at k 58) into a bowl: basin near y -60 under the middle (floor y -59..80, median -37), rim climbing to
     * the walls. The side walls lean out from 58% of the width at the bowl floor to full width at a third of
     * the height, then lean in to the dome (about y 160 at the centre, 240 only at the mouth arch). The north
     * end is not a smooth wall: three alcoves reach north (x 6,678 +22, x 6,712 +32, x 6,746 +28 blocks past
     * the ellipse end, reaching z -1,330) with buttresses drawn south between them (x 6,694, 6,729, 6,763,
     * cutting back to z -1,289), a longer dome radius north and extra roof noise there. Eight rock pillars
     * left standing: (6,687, -1,160) r 4.6, (6,735, -1,184) r 5.4, (6,727, -1,124) r 3.4, (6,668, -1,218)
     * r 4.2, (6,750, -1,246) r 5.0, (6,698, -1,270) r 3.8, (6,722, -1,304) r 4.6, (6,682, -1,288) r 4.0.
     * Raw rock floor and one-cell raw rock skin on every air face (the chasm raw_rock hash). No stairs, paths
     * or light. Built by {@code build/tmp/make_north_cavern.py} from the design carver
     * {@code build/tmp/carve_north_cavern.py}. The three hallway branches that open into the cavern's west side end flush on vertical cut planes at
     * the wall's east-most top point (x 6,685 north, 6,669 middle, 6,679 south; y 69..94, three 22-wide bands;
     * {@code build/tmp/north_cavern_branches.py}) with a 2-thick stone frame at each cut; their kept part
     * (x 6,641..6,685, y 68..95, 65,236 cells; 62,877 of them stand after the owner's middle-hall rebuild below)
     * is overlaid into the template, so a re-seat of this site rebuilds
     * the trimmed branch ends with the cavern. The old-platform replica at the north branch of the new hallway
     * (x 6,686..6,761, y 69..149, z -1,320..-1,243), with its smoothed belly, south drape and wall fill, and the cut
     * through the cavern pillar at (6,698, -1,270) and the platform's entry tunnel, is overlaid too (25 December
     * 2026): 179,999 cells, 173,192 rock and 6,807 air, the owner's camo glowstone at 6,703, 69, -1,261 among
     * them; the platform stands inside this template's box, so without the overlay a re-seat would wipe it
     * (76,732 of its rock cells stood in listed cavern-air cells) and put the pillar back. The owner's rebuild of the
     * middle branch's cavern end into the cavern (25 December 2026: x 6,655..6,669, y 52..99, z -1,208..-1,185;
     * 3,121 cells: the old hall end and cut frame removed, a new dwarven stone facade with a central doorway, floor,
     * stairs and blue crystal braziers) is overlaid after the branch ends, replacing 2,359 of their middle-branch
     * cells; its 2 lockable double chests (6,658, 70, -1,203 and -1,190, chest code {@link #MORIA_MIDDLE_CHEST_CODE})
     * carry their block data ({@code build/tmp/scan_mid_hall.py} -> {@code build/tmp/mid_hall_edit.json}), and
     * {@link #moriaMiddleChestKey()} builds the key that opens them. Every listed cell of
     * the template equals the Chapter 2 save. The template is large
     * (about 19 MB, 3.82 M listed cells, 19 states): its
     * first raise opens the footprint's chunks and places every cell in one go, so expect a long pause on the
     * approach to the north crack.
     */
    public static final String MORIA_NORTH_CAVERN = "tolkienmobs:key_structures/moria_north_cavern";
    /**
     * The lock code on the two lockable double chests the owner built into the middle branch's cavern end
     * (6,658, 70, -1,203 and 6,658, 70, -1,190; 25 December 2026). The matching key is
     * {@link #moriaMiddleChestKey()}.
     */
    public static final String MORIA_MIDDLE_CHEST_CODE = "MoriaMiddleHall";

    /**
     * The key that opens the two chests at the middle branch's cavern end: a master key cut to
     * {@link #MORIA_MIDDLE_CHEST_CODE}, 3 uses and key mode on (each opening spends one use; it breaks at 0), the
     * same shape as the goblin hall's key. A chest of this kind keeps its loot in the key's own fifteen slots, so
     * stock the key when it is made (a loot table named after the code, {@code tolkienmobs:chests/moriamiddlehall},
     * is not written yet; fill the slots directly until then). Nothing drops this key yet: the mob or chest that
     * gives it is still to be decided (25 December 2026).
     */
    public static ItemStack moriaMiddleChestKey() {
        ItemStack key = new ItemStack(TolkienItems.MASTER_KEY.get());
        KeyItem.setKeyData(key, MORIA_MIDDLE_CHEST_CODE, 3, true);
        return key;
    }

    /**
     * Durin's Bridge 6 (Phase 3; reworked 22 December 2026 after the old chasm reference into a thin arched
     * bridge): sparse template 14 x 7 x 5 (x 6,703..6,716, y 176..182, z -991..-987; pin 6,703, 176, -991).
     * A 3-wide deck at y 182 (top 183) across the rift on z -990..-988, chisel edge rows z -990 and -988 and
     * brick between, no rails, and a one-block-thick arch ring under it: the ring bottom is y 176 at the two
     * abutments x 6,703 and 6,716, y 178 at x 6,704 and 6,715, y 180 at x 6,705, 6,706, 6,713 and 6,714, y 181
     * at x 6,707, 6,708, 6,711 and 6,712, and y 182 (the deck alone) at x 6,709 and 6,710. The template owns
     * its whole box: every other cell in it (the side rows z -991 and -987 and everything under the ring) is
     * listed air, so no natural rock is left in the box. The end stairs are in the hall templates: at x 6,702
     * (Second Hall lip, facing west, cell y 183, top 184) and at x 6,717 (First Hall lip, facing west, cell
     * y 182, top 183), so the walk is 184 -> 183 -> 182 both ways. Built by {@code build/tmp/make_moria_phase3.py}.
     */
    public static final String MORIA_DURINS_BRIDGE = "tolkienmobs:key_structures/moria_durins_bridge";
    /**
     * First Hall 5 (Phase 3): sparse template 38 x 55 x 102 (x 6,717..6,754, y 181..235, z -1040..-939; pin
     * 6,717, 181, -1040). Interior 36 x 100 (x 6,718..6,753, z -1039..-940), floor y 181 (walk 182), ceiling
     * 235, brick and smooth 4 x 4 checker floor with chisel border, brick walls with chisel pilasters every 8
     * and chisel rune band y 187-188, chisel ceiling beams, 8 blue crystal braziers and 9 blue hanging clusters.
     * The west row x 6,717 is the chasm lip: a 2-high parapet (y 182-183) open above, with the bridge mouth at
     * z -990..-988, 3 wide (stair cells y 182 facing west). North doorway in the wall row z -1040 (x 6,719..6,730,
     * air
     * y 182..189, chisel jambs x 6,718 and 6,731, lintel y 190-191) onto the Dimrill Stair landing. East doorway
     * (24 December 2026) in the wall row x 6,754 for the exit {@link #MORIA_EXIT}, arched by the owner in
     * Chapter 2: opening air z -986..-974 y 182..184 (13 wide; dwarven stone at z -987 y 182..185 and z -973
     * y 182..184), z -986..-973 y 185 (14 wide), z -987..-973 y 186..187 (15 wide, y 187 the chisel row); stone
     * teeth at y 188 (z -987, -979, -976, -973); stone band y 189 z -987..-973 with two gaps (z -985, -983);
     * chisel jambs z -988 and -972; chisel lintel y 190..192 (y 190 chisel with chiseled stair tops facing east
     * at z -985, -983, -977, -975 and dwarven stone at z -984, -976; y 191 chiseled bricks at z -986, -982,
     * -978, -974 with stair tops at z -984, -976; y 192 chiseled bricks at z -985, -983, -977, -975). The same
     * 187 cells (x 6,754, y 182..192, z -988..-972) are carried by {@link #MORIA_EXIT}; written by
     * {@code build/tmp/make_dimrill_exit.py} and updated by {@code build/tmp/apply_dimrill_owner_edits.py}.
     * Built by {@code build/tmp/make_moria_phase3.py}.
     */
    public static final String MORIA_FIRST_HALL = "tolkienmobs:key_structures/moria_first_hall";
    /**
     * The Dimrill Stair and the east gate hall (Phase 3; the gate hall rebuilt 22 December 2026 as v5, worked
     * toward the owner's original hall cut into the 30DAYS world inside the v4 envelope kept from his ammolite
     * markers in the Chapter 2 save): sparse template 168 x 92 x 266 (x 6,564..6,731, y 181..272, z
     * -1055..-790; pin 6,564, 181, -1055). From the First Hall's north doorway: a
     * 12 x 14 landing (x 6,719..6,730, z -1054..-1041, floor 181, ceiling 190); a 12-wide gallery west along z
     * -1054..-1043, level at floor 181 from x 6,718 to 6,690, then 37 stairs facing west from x 6,689 (cell y
     * 181) up to x 6,653 (cell y 217) onto a gallery at floor 218 (x 6,652..6,605); leg 1 north-south at x
     * 6,593..6,604, z -1054..-932 (floor 218); a 5-wide gap corridor (x 6,605..6,618, z -936..-932) above the
     * north end of the east street (street ceiling 208, rock 209..217 kept); leg 2 south at x 6,619..6,630, z
     * -936..-829 above the street into the gate hall's north doorway. The gate hall (x 6,564..6,647, z
     * -839..-792): floor y 218 (walk 219), roof top 257, hall axis z -815.5. Solid gate wall x 6,632..6,647,
     * floor to roof 257, with a stepped gate passage through it under a solid tympanum: z -823..-808 (16 wide)
     * y 219..230, 14 wide y 231..232, 12 wide y 233..234, 10 wide y 235..236, 8 wide y 237..238, solid above.
     * All 118 old gate leftovers inside x 6,639..6,647 (y 219 and up) are replaced by the wall. Its hall face
     * x 6,632 carries the hammer and anvil inlay on rows 240..251, z -825..-806 (126 cells on plain brick: anvil
     * base y 240 z -825..-806, foot y 241 z -821..-810, waist y 242..243 z -818..-813, bevel y 244 z -823..-808,
     * plate y 245 z -825..-806, chisel top face y 246; hammer head y 247..248 z -819..-810: chisel collar
     * z -819..-818, obsidian body z -817..-811, chisel face z -810; chisel handle y 249..251 z -819..-818), a
     * 1-cell chisel ring over the stepped passage head (16 cells), chisel pilasters at z = 6,592 + 8k and a
     * chisel course at y 246. Inside x 6,567..6,631, z -833..-798 (65 long, 36 wide): brick and smooth checker
     * floor with a chisel band along the side walls and the gate face, a brick band inside it and the gate's
     * obsidian chain tile rows z -818..-813 (rings x = 6,586 + 8k). Apse rows x 6,564..6,566: back wall x 6,564
     * brick with obsidian where the recess shows, recess x 6,565, end wall x 6,566 with a tall arched opening
     * z -820..-811 (10 wide y 220..236, 8 wide 237..238, 6 wide 239..240, 4 wide 241) in a chisel frame and a
     * chisel tray row 242; iron and obsidian lantern 2 deep at x 6,566..6,567, rows 246..251, z -818..-813.
     * Screen x 6,567..6,568: two cobbled shafts at z -826..-825 and -806..-805 (4-deep base y 220, shaft
     * 221..243, 4 x 4 capital 244..248, 2 x 2 orange brazier 249). Dais y 219: arms z -827..-824 and -807..-804
     * (x 6,566..6,569) and a solid arc to x 6,574 at the centre rows z -818..-813, each with a chisel lip, and
     * a stair step ring z -823..-808 (facing south at z -823, west along the sides, north at z -808). Six
     * compound piers, x 6,579..6,587, 6,593..6,601, 6,607..6,615, north row z -830..-825, south row
     * z -806..-801: 9 x 6 stepped plan with a solid core, shaft y 219..230 with a chisel band y 222, 9 x 6
     * capital 231..232, chisel cornice 233, spring rib 234..239 into the vault, an orange brazier at 229 on a
     * brick corbel 228 on the nave face. Three tall arched windows per side at x 6,574..6,586, 6,589..6,601 and
     * 6,604..6,616: face row 13 wide y 219..239 with a stepped chisel head 240..243 and chisel lintel 244,
     * middle row 11 wide from sill y 224 (chisel sill 223) with head 240..242 and lintel 243, pane row 9 wide
     * obsidian y 224..240 with a chisel transom y 232, head 241..242 and lintel 243; chisel string course
     * y 246 and pilasters x 6,573, 6,587..6,588, 6,602..6,603, 6,617 at 243..245. The corridor leg 2 enters
     * through the north wall at x 6,619..6,630 (air 219..226, ceiling 227, chisel jambs x 6,618/6,631); six
     * orange hanging clusters at y 251, z -816 (x 6,578, 6,588, 6,598, 6,608, 6,618, 6,628); ten orange brazier
     * cells (six on the piers, four on the two screen tops). Stepped corbelled vault: first solid row 247 at
     * the outer rows (z -833 / -798) rising 1 per 3 rows to 252 at the crown (z -820..-811), air top 251 on
     * the axis, roof solid to 257, chisel crown band z -820..-811 and a chisel vault band over each pier core.
     * The v4 walkways, bay walls, gallery, west doorways, ladders, kerbs and plinths are removed. Through the
     * built gate's wall rows x 6,648..6,651 the template carves the gate's arch passage (3,948 cells) and
     * floors it at y 218 where the gate lays no block; the wall passage head sits below the gate's rings, so
     * the tympanum closes the upper part of the gate arch from the hall side.
     * Tunnels are 8 high (air F+1..F+8, ceiling F+9), brick walls with chisel bands at F+4..F+5 and F+8..F+9,
     * brick and smooth floor; 6 blue braziers and 9 blue hanging clusters in the tunnels, 10 orange braziers
     * and 6 orange hanging clusters in the gate hall. Built by {@code build/tmp/make_moria_phase3.py}.
     * 24 December 2026: the north wall row z -1,055 is solid again; the exit ({@link #MORIA_EXIT}) now opens
     * through the First Hall east wall at x 6,754.
     */
    public static final String MORIA_DIMRILL_STAIR = "tolkienmobs:key_structures/moria_dimrill_stair";
    /**
     * The Dimrill exit (24 December 2026), refitted from the owner's cut piece {@code dimrill_exit.nbt} around
     * the owner's coordinates 6,753.7, 182.0, -979.5 in the First Hall east wall, and shaped by the owner in
     * Chapter 2 (24 December 2026). Sparse template 394 x 70 x 49 (x 6,754..7,147, y 181..250, z -1,002..-954;
     * pin 6,754, 181, -1,002), 42,967 cells: 19,643 air, 20,292 dwarven stone, 1,001 snow_block, 685 bottom
     * slabs, 65 double slabs, 576 stone, 248 maple planks, 136 andesite, 67 chisel, 60 ice, 54 south + 54 north +
     * 1 west wall torches, 27 bricks, 26 gravel, 16 cobbled, 8 orange and 2 blue crystal braziers, and 6 chiseled
     * stair tops (facing east, half top, straight). The west layer x 6,754 (y 182..192, z -988..-972, 187 cells) is the
     * owner's arched doorway face, carried identically by {@link #MORIA_FIRST_HALL} so either placement order
     * gives the same face: opening 13 wide (z -986..-974) at y 182..184 (14 wide at y 185, z -973 open; 15 wide
     * at y 186..187), stone teeth y 188 (z -987, -979, -976, -973), stone band y 189 with gaps z -985, -983,
     * chisel jambs z -988/-972, chisel lintel y 190..192 with chiseled stair tops; the arch continues inside
     * x 6,755..6,757 (jambs narrowed to z -986/-974 at y 182..185, dentils y 187..188, top row y 189 filled).
     * The owner's cut is kept as the hub in x 6,755..6,782, y 181..199, z -1,002..-955: entry landing floor
     * 181 (x 6,755..6,762, z -987..-973, rock roof 190), curved stair (south flight x 6,759..6,761 z -978..-967,
     * turn landing floor 186 walk 187 x 6,758..6,771 z -966..-955, north flight x 6,766..6,771, upper landing
     * floor 191 walk 192 x 6,766..6,782 z -992..-977, rock roof 200), the owner's slabs, bricks, cobble posts
     * (cobbled dwarven stone), 8 orange crystal braziers (x 6,765/6,772 at y 189/191/193, z -968/-972/-976;
     * x 6,778 y 192 z -993/-988) and wall torch (6,763, 188, -966 facing west, dwarven maple). The owner's
     * hub edits (24 December 2026): the turn landing north side filled with dwarven stone (x 6,758..6,763,
     * y 187..199, z -955..-961, 139 cells) with natural stone swapped to dwarven stone at x 6,757 y 187
     * z -960..-966 and x 6,761..6,768 y 187 z -954; the upper landing north-west pocket filled (x 6,766..6,772,
     * y 192..199, z -984..-992, 232 cells) with 3 more stone at (6,765, 192, -983/-982) and (6,772, 192, -993);
     * a new alcove north of the upper landing: the wall row z -993 removed (x 6,773..6,781, y 192..199, 68
     * cells) and the rock carved to x 6,773..6,781, y 192..200, z -997..-993 (92 rock -> air, 84 rock ->
     * dwarven stone; interior air x 6,773..6,781, y 193..199, z -996..-993, backed by dwarven stone at z -997,
     * roofed at y 200); the portal face framed at x 6,783 (side pillars z -993 and -988 at y 192..196, solid
     * wall y 197..201 across z -993..-988 above the 4-wide opening z -992..-989); wall torch (6,756, 186, -988)
     * replaced by dwarven stone and wall torches (6,757, 186, -972) and (6,761, 186, -988) replaced by blue
     * crystal braziers. Portal steps x 6,783..6,788, z -993..-988 (six half-steps 192 -> 194.5 to the tunnel
     * walk 195) through the cut's east face opening; tunnel 6 wide (z -993..-988), 7 clear, floor 194 flat
     * x 6,789..6,860 with maple plank strip on the north row z -993, then 1 per 4 east, 44 steps to floor 238
     * (x 7,033..7,036), slab kerbs and double-slab risers, one dwarven maple wall torch pair per step, plus
     * flat-tunnel and neck torches. Mouth x 7,037: floor block 239 (walk 240; natural rock bed, was brick and maple), air 240..246, chisel arch
     * (jambs z -994/-987 y 240..246, lintel y 247..248 z -994..-987). East of the arch (24 December 2026) the
     * old masonry cut x 7,038..7,095 (brick/maple floor, 10-wide bay, cobble posts, standing and wall torches)
     * is replaced by a drape, built by {@code build/tmp/drape_dimrill_exit_end.py}: a natural trail 6 wide
     * (z -993..-988) with bed top y 239 at x 7,037..7,097, then 1 block down per 6 east (238 from 7,098, 237
     * from 7,104, 236 from 7,110, 235 from 7,116, 234 from 7,122, 233 from 7,128, 232 from 7,134) to x 7,140
     * where it meets the natural slope (ground 231); bed skin natural rock (stone with andesite and gravel
     * patches), snow covering it from x 7,132 to the end. Either side, columns x 7,038..7,150, z -1,002..-979
     * outside the trail get ringCap(B, out, 10, natural H), the same rule as {@code Drape.ringCap} (out = square
     * distance from the trail box 7,038..7,140 x -993..-988): cut where the cap is below the ground, filled
     * with stone where it is above, and capped with the column's own natural skin (snow_block, stone or ice;
     * snow_block where the old cut removed it). Columns x <= 7,037 stay untouched (rock shell, arch and hill
     * over the tunnel), so the hill face at x 7,037 is the gate's wall and the gully opens out to the east of
     * it. Rock shell 5,657 cells round carved room and tunnel cells. Apart from the 187 shared x 6,754 face cells (same states
     * in both templates), no cell stands on a listed cell of moria_dimrill_stair, moria_first_hall,
     * moria_chasm or moria_durins_bridge. The old moria_exit template and the Dimrill stair doorway at
     * z -1,055 are removed. Built by {@code build/tmp/make_dimrill_exit.py}; the owner's edits are applied by
     * {@code build/tmp/apply_dimrill_owner_edits.py}.
     */
    public static final String MORIA_EXIT = "tolkienmobs:key_structures/dimrill_exit";
    /**
     * 24 Great West Cave (Phase 4, 23 December 2026; mithril pillar flared 28 December 2026): the cave north
     * of the Road between the west gate and the shaft, built as the mock-up sheet docs/moria/mockup_cave24.png
     * renders it. Sparse template 84 x 101 x 73 (x 6,128..6,211, y 147..247, z -514..-442; pin 6,128, 147, -514;
     * centre 6,170, 147, -478), 280,719 cells: 210,913 air cells (the carved cave and the Road's tunnel ends), the
     * placed cells, and the raw rock cells that touch carved air (their visible face; rock no carved cell touches
     * stays the natural mountain). Read straight from the mock-up model by {@code build/tmp/make_moria_cave24.py}:
     * rough floor noise 1..3 either way; rough roof noise 1..3 either way from z -443 north and rock knobs of 1..3
     * blocks into the cave on the walls here and there (the Road rows and its south wall, the ledge rows
     * z -442..-449, the island, the hole ring, the bridge and the braziers are kept as they are); raw, cobbled and
     * mossy rock walls near the floor; mithril ore (ore_mithril, 24 December 2026, in place of all ammolite): a
     * curved pillar of 5,775 ore cells (x 6,169..6,188, y 179..240, z -489..-470) that starts as it was at the base
     * (15 cells in the island top, 4 x 4 at y 179) and widens slowly with height to a 20 x 20 canopy under and in
     * the lowest roof rock layer at y 234..240, wider than the 16 x 14 island platform it grows from
     * (x 6,167..6,182, z -489..-476); it bows about 5 blocks east and north; all covered air and the lowest roof
     * rock layer become ore; plus 331 scattered ore cells in the island's sides and top, the walls, the roof and a
     * 7-cell vein on the west wall; a dressed south wall around the mouth (smooth plinth rows 1..2, brick face with chisel pilasters
     * rows 3..10, chisel band rows 11..12, raw rock above) open x 6,141..6,198; the Road ledge open to the cave
     * there behind a 1-block chisel kerb at z -448 with gaps x 6,143..6,145, 6,169..6,171 and 6,195..6,197; a
     * 4-wide bridge x 6,173..6,176 over the 31-deep hole (chisel deck, brick under it, chisel brackets); the
     * island and its mithril ore pillar; 5 blue crystal braziers. The template owns the Road's stretch
     * x 6,128..6,211, z -448..-442: {@link #MORIA_ROAD_A1} ends at 6,127 and {@link #MORIA_ROAD_A3} starts at
     * 6,212. The cave is raw rock all round: no dressing, no plinth, laid on the pin.
     */
    public static final String MORIA_GREAT_WEST_CAVE = "tolkienmobs:key_structures/moria_great_west_cave";
    /**
     * 26 Imperishable Hall (Phase 4, 23 December 2026): the first hall north of the built street, built as
     * docs/moria/mockup_phase4.png renders it. Sparse template 66 x 27 x 42 (x 6,000..6,065, y 180..206,
     * z -477..-436; pin 6,000, 180, -477; centre 6,033, 180, -456), 74,226 cells: 62,732 air, 7,932 brick,
     * 2,560 smooth, 994 chisel, 8 blue crystal braziers. Interior 64 x 40, floor 180 smooth (level with the street
     * and the Road), ceiling 206 brick, 26 high; seven pairs of 2 x 2 piers at x 6,009, 6,017, 6,025, 6,033,
     * 6,041, 6,049 and 6,057, z -465 and -453, chisel base y 181, brick y 182..202, chisel 203..205; pilasters
     * on the north wall x 6,001..6,064 where x % 8 is 0 or 1 (y 181..197); chisel bands y 197..198 on all four
     * walls; chisel pilasters on the south wall x 6,009..6,064 step 8 and chisel brackets at y 206, x 6,009..
     * 6,057 step 8 on the north wall. The Road's strip z -447..-443 runs along the floor behind a 1-block chisel
     * kerb row z -442 with gaps where x % 8 is 4 or 5; 8 blue braziers (x 6,009, 6,025, 6,041, 6,057 at z -452;
     * x 6,013, 6,029, 6,045, 6,061 at z -463). The built portal face (moria_road_west_portal, x 6,000,
     * z -455..-434) and the Road's own a1 column x 6,065 (the 5 wide, 4 high east doorway) stay as they are and
     * are not listed here; this template takes over the Road stretch x 6,001..6,064 (the old moria_road_a0 is
     * removed). North doorway x 6,026..6,037, y 182..196 into the Stairs passage. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_IMPERISHABLE_HALL = "tolkienmobs:key_structures/moria_imperishable_hall";

    /**
     * The Stairs (Phase 4, 23 December 2026), from 26 Imperishable Hall up to Mine A: 12 wide at x 6,026..6,037
     * with side walls at x 6,025 and 6,038, z -481..-548. Sparse template 14 x 69 x 73 (x 6,025..6,038,
     * y 177..245, z -550..-478; pin 6,025, 177, -550; centre 6,032, 177, -514), 17,395 cells: 10,364 air, 5,546
     * brick, 1,141 chisel, 340 raw rock faces, 4 blue crystal braziers. 52 steps in four flights of 13 with
     * landings of 4: floors 181..193, landing 193 (z -494..-497), 194..206, landing 206 (z -511..-514),
     * 207..219, landing 219 (z -528..-531), 220..232; the roof follows the floor, 13 clear = 12 wide + 1
     * (ceilings 194..245, c = floor + 13); step risers chisel; side walls brick with chisel rows at y c-3..c;
     * raw rock above the vault (23 December 2026). The 3-block passage z -478..-480 at
     * y 182..196 joins the hall's north doorway, raw rock round it. The top landing z -545..-548 (floor 232)
     * opens east through x 6,037..6,038 into Mine A (z -548..-547, y 233..239). 4 blue braziers on the east
     * side: 6,037, 194, -496; 6,037, 207, -513; 6,037, 220, -530; 6,036, 233, -547. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_UPPER_STAIRS = "tolkienmobs:key_structures/moria_upper_stairs";

    /**
     * Mine A (Phase 4, 23 December 2026): the rough cave tunnel 192 long above the Stairs, x 6,038..6,229,
     * floor 232. Sparse template 192 x 13 x 16 (x 6,038..6,229, y 232..244, z -556..-541; pin 6,038, 232,
     * -556; centre 6,134, 232, -548), 30,065 cells: 14,717 air, 6,003 cobbled, 5,048 mossy cobbled, 2,057 raw
     * rock faces, 1,782 brick, 405 chisel, 47 ore mithril, 6 blue crystal braziers. A winding tunnel 9..14 wide
     * (mostly 10..14, average 12.2) and 4..9 high (roof top 236..241): the centre wanders +-1.5 in z, the half
     * width is 5.7 +-1.6, an arched vault with roof noise +-1 and rock knobs 1..2 lower, walls that step in 0..2
     * per block of height, plain 12 wide and 8 high in the last 10 blocks at both mouths; raw, cobbled and mossy
     * rock walls and roof, brick floor with cobble; mithril ore in the low walls and a little in the roof; chisel
     * frames every 16 (x 6,042..6,222 step 16) fitted to the rock opening (floor strip, posts, roof beam over
     * the local roof); blue braziers on the north side of every other frame (x 6,042, 6,074, 6,106, 6,138,
     * 6,170, 6,202). West mouth opens from the Stairs top landing (x 6,038, z -548..-547, y 233..239); north
     * wall opened to dead end 1 (x 6,085..6,090, z -555..-554, y 233..238) and south wall to dead end 4
     * (x 6,070..6,075, z -543..-541, y 233..238). The east end at x 6,229 opens onto the 6-step stair down to
     * the upper road, laid by {@link #MORIA_UPPER_ROAD_WEST} (door x 6,230, steps x 6,231..6,236); the stair
     * mouth x 6,140..6,147, z -555..-556 down to Mine B falls in this template's box, so this template claims
     * that air, raw rock face and the top step's chisel frame (the steps and the landing frame are in
     * {@link #MORIA_MINE_B}). Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_A = "tolkienmobs:key_structures/moria_mine_a";

    /**
     * Mine B (Phase 4, 23 December 2026): the middle mine, a winding cave tunnel like Mine A, x 6,080..6,236,
     * z -586..-571, floor 220. Sparse template 159 x 22 x 32 (x 6,079..6,237, y 220..241, z -586..-555; pin
     * 6,079, 220, -586), 27,365 cells: 12,778 air, 5,541 cobbled, 5,184 mossy cobbled, 1,911 raw rock faces,
     * 1,392 brick, 500 chisel, 54 ore mithril, 5 blue crystal braziers. A winding tunnel 8..14 wide and 4..10
     * high (the cave shape of Mine A: centre wanders +-1.5 in z, half width 5.7 +-1.6, an arched vault with
     * noise and rock knobs, walls that step in and out), closed by a rock column at each end; raw, cobbled and
     * mossy rock walls and roof, brick floor with cobble; mithril ore in the low walls and a little in the roof;
     * chisel frames every 16 (x 6,084..6,228) fitted to the rock opening; blue braziers on the north side of
     * every other frame (x 6,084, 6,116, 6,148, 6,180, 6,212). Its north wall is opened at x 6,085..6,090,
     * y 221..226 to dead end 2, its south side at x 6,140..6,147 to the stair down from Mine A and its north
     * wall at x 6,168..6,175 (floor 220, air 221..228, chisel frame at 229) to the stair down to Mine C. The
     * template also carries the stair down from Mine A (23 December 2026): 8 wide at x 6,140..6,147, 12 steps
     * z -555..-566 (floors 231 -> 220, down from Mine A's 232), landing z -567..-572 into B's south wall
     * z -572, chisel tops, the roof following the steps 9 clear = 8 wide + 1 (max(229, floor + 9), 229..240;
     * landing frame at 229), chisel frames at both door rows. Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_B = "tolkienmobs:key_structures/moria_mine_b";

    /**
     * Mine C (Phase 4, 23 December 2026): the lowest mine, a winding cave tunnel like Mine A and Mine B,
     * x 6,110..6,240, z -616..-601, floor 208. Sparse template 133 x 22 x 31 (x 6,109..6,241, y 208..229,
     * z -616..-586; pin 6,109, 208, -616), 23,316 cells: 10,722 air, 4,735 cobbled, 4,567 mossy cobbled,
     * 1,628 raw rock faces, 1,246 brick, 378 chisel, 36 ore mithril, 4 blue crystal braziers. A winding tunnel
     * 8..14 wide and 4..10 high (the cave shape of Mine A), closed by a rock column at each end; raw, cobbled
     * and mossy rock walls and roof, brick floor with cobble; mithril ore in the low walls and a little in the
     * roof; chisel frames every 16 (x 6,114..6,226) fitted to the rock opening; blue braziers on the north
     * side of every other frame (x 6,114, 6,146, 6,178, 6,210). Its north wall is opened at x 6,150..6,155,
     * y 209..214 to dead end 3, its south wall at x 6,200..6,205, y 209..214 to dead end 5, and its south side
     * at x 6,168..6,175 (floor 208, air 209..216, chisel frame at 217) takes the stair down from Mine B. The
     * template also carries that stair (doorway in Mine B's north wall row z -585): 8 wide at x 6,168..6,175,
     * 12 steps z -586..-597 (floors 219 -> 208), landing z -598..-602 into C's south wall z -602, chisel tops,
     * the roof following the steps 9 clear = 8 wide + 1 (max(217, floor + 9), 217..228; landing frame at 217),
     * chisel frames at both door rows (23 December 2026). Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_C = "tolkienmobs:key_structures/moria_mine_c";

    /**
     * Dead end 1 (Phase 4, 23 December 2026): the blind tunnel north off Mine A, x 6,085..6,090, z -570..-555,
     * floor 232, ceiling 239 (7 clear). Sparse template 8 x 8 x 15 (x 6,084..6,091, y 232..239, z -571..-557;
     * pin 6,084, 232, -571), 876 cells: 504 air, 187 raw rock faces, 67 cobbled, 67 brick, 43 mossy cobbled, 8
     * ore mithril; raw rock walls and roof, brick floor. Its door through Mine A's north wall (x 6,085..6,090,
     * z -555..-554, y 233..238) is laid by moria_mine_a. Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_DEAD_END_1 = "tolkienmobs:key_structures/moria_mine_dead_end_1";

    /**
     * Dead end 2 (Phase 4, 23 December 2026): the blind tunnel north off Mine B, x 6,085..6,090, z -600..-585,
     * floor 220, ceiling 227 (7 clear), stacked under dead end 1. Sparse template 8 x 8 x 15 (x 6,084..6,091,
     * y 220..227, z -601..-587; pin 6,084, 220, -601), 876 cells: 504 air, 160 raw rock faces, 77 cobbled, 69
     * mossy cobbled, 66 brick; raw rock walls and roof, brick floor. Its door through Mine B's north wall
     * (x 6,085..6,090, z -585..-584, y 221..226; both rows lie in Mine B's box) is laid by moria_mine_b. Built
     * by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_DEAD_END_2 = "tolkienmobs:key_structures/moria_mine_dead_end_2";

    /**
     * Dead end 3 (Phase 4, 23 December 2026): the blind tunnel north off Mine C, x 6,150..6,155, z -630..-615,
     * floor 208, ceiling 215 (7 clear). Sparse template 8 x 8 x 15 (x 6,149..6,156, y 208..215, z -631..-617;
     * pin 6,149, 208, -631), 876 cells: 504 air, 140 raw rock faces, 115 mossy cobbled, 72 brick, 44 cobbled, 1
     * ore mithril; raw rock walls and roof, brick floor. Its door through Mine C's north wall (x 6,150..6,155,
     * z -615..-614, y 209..214; both rows lie in Mine C's box) is laid by moria_mine_c. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_DEAD_END_3 = "tolkienmobs:key_structures/moria_mine_dead_end_3";

    /**
     * Dead end 4 (Phase 4, 23 December 2026): the blind tunnel south off Mine A, x 6,070..6,075, z -542..-535,
     * floor 232, ceiling 239 (7 clear). Sparse template 8 x 8 x 7 (x 6,069..6,076, y 232..239, z -540..-534;
     * pin 6,069, 232, -540), 396 cells: 216 air, 77 raw rock faces, 42 cobbled, 30 brick, 29 mossy cobbled, 2
     * ore mithril; raw rock walls and roof, brick floor. Its door through Mine A's south wall (x 6,070..6,075,
     * z -543..-541, y 233..238) is laid by moria_mine_a. Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_DEAD_END_4 = "tolkienmobs:key_structures/moria_mine_dead_end_4";

    /**
     * Dead end 5 (Phase 4, 23 December 2026): the blind tunnel south off Mine C, x 6,200..6,205, z -602..-595,
     * floor 208, ceiling 215 (7 clear). Sparse template 8 x 8 x 7 (x 6,199..6,206, y 208..215, z -600..-594;
     * pin 6,199, 208, -600), 396 cells: 216 air, 69 raw rock faces, 51 cobbled, 33 mossy cobbled, 25 brick, 2
     * ore mithril; raw rock walls and roof, brick floor. Its door through Mine C's south wall (x 6,200..6,205,
     * z -603..-602, y 209..214; both rows lie in Mine C's box) is laid by moria_mine_c. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_MINE_DEAD_END_5 = "tolkienmobs:key_structures/moria_mine_dead_end_5";

    /**
     * Upper road west (Phase 4, 23 December 2026): the stretch x 6,237..6,254, z -554..-544, floor 226, between
     * Mine A and the Gatehouse's west gate face. Rebuilt 23 December 2026 from the owner's straight
     * vaulted-tunnel module (the same template the Road uses; 11 wide x 7 high: floor 226, layers dy 0..6, vault
     * top 232, walls 1 thick at z -554 and -544, 9 clear z -553..-545), east-running on centre z -549: s = x -
     * 6,230, rows s 7..24, centre rows t 11 at x 6,237, 6,244 and 6,251, stair facings turned clockwise (as on
     * the Road's east legs). Sparse template 25 x 20 x 11 (x 6,230..6,254, y 226..245, z -554..-544; pin 6,230,
     * 226, -554; centre 6,242, 226, -549), 2,749 cells: 1,329 air, 954 brick, 127 chisel, 94 smooth, 80 brick
     * stairs, 54 raw rock faces, 46 smooth stairs, 45 brick slabs, 12 chisel stairs, 3 hanging crystals, 3
     * chisel slabs, 2 blue crystal braziers. Braziers at 6,241, 227, -553 and 6,254, 227, -545 stand on the
     * floor. Its east side opens through the Gatehouse's west gate face (moria_gatehouse). Its west end carries
     * Mine A's east-end stair: door x 6,230 (chisel frame, floor 232), 6 steps x 6,231..6,236 (floors 231 ->
     * 226), 11 wide with its walls on the tunnel walls z -554 and -544 (9 clear z -553..-545, the roof following
     * the steps, 13 clear, ceilings 245..239, chisel tops), opening the road's west wall x 6,236. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_UPPER_ROAD_WEST = "tolkienmobs:key_structures/moria_upper_road_west";

    /**
     * 14 Gatehouse (Phase 4, 23 December 2026): the upper road's gate hall, x 6,256..6,299, z -562..-535
     * (44 x 28), floor 226 smooth, ceiling 244 brick, 18 high, with its gate faces at x 6,255 and 6,300.
     * Sparse template 46 x 19 x 30 (x 6,255..6,300, y 226..244, z -563..-534; pin 6,255, 226, -563; centre
     * 6,277, 226, -548), 26,152 cells: 20,718 air, 3,785 brick, 1,232 smooth, 389 chisel, 24 iron bars, 4 blue
     * crystal braziers. Each gate face is brick with a raised portcullis on the road's 11-wide tunnel gauge
     * (floor 226): the west gate x 6,255 has a 9-wide arch (z -553..-545, clear y 227..229, bars y 230 across
     * it and y 231 in z -551..-547) on the tunnel walls z -554 and -544; the east gate x 6,300 has a 7-wide
     * arch (z -552..-546, clear y 227..229, bars y 230 across it and y 231 in z -551..-547), cut to the wall
     * columns z -553 and -545 where the corner piece of moria_upper_road_north starts at x 6,301; chisel jambs
     * y 227..232 and a chisel head at y 232. Chisel bands y 239..240 on the walls, chisel pilasters on the
     * north and south walls (x 6,263..6,291 step 8), 2 x 2 piers at x 6,271/6,285, z -560/-538, blue crystal
     * braziers at 6,260, 227, -559; 6,295, 227, -559; 6,260, 227, -538; 6,295, 227, -538. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_GATEHOUSE = "tolkienmobs:key_structures/moria_gatehouse";

    /**
     * Upper road north (Phase 4, 23 December 2026): the road's turn north and its descent to the shaft's
     * landing 208, and the barred door onto the shaft. Rebuilt 23 December 2026 from the owner's corner,
     * straight-module and raise/lower step templates (the same three templates the Road uses; 11 wide x 7 high:
     * floor 226, layers dy 0..6, vault top 232; road north runs x 6,301..6,311 on centre x 6,306). Corner at
     * (6,306, -549): the owner's bend corner turned 180 degrees (west then north, like Road bends 1 and 3); its
     * west arm would reach x 6,298..6,300 (the Gatehouse east face), so those columns are left out: the corner
     * piece is the square x 6,301..6,311, z -554..-544 plus the 3-row north arm z -557..-555 (14 rows; its west
     * face is the corner's own wall columns z -553/-545 and the east gate arch is cut to match). Then the
     * straight module rows z -558..-562 (s = 76 + (-549 - z) = 85..89: t 12, 13, 14, 8, 9), then 18 raise/lower
     * step tiles as scanned (a down-step going north: 6 full rows and a slab row at the upper level, the next
     * tile one block lower; 7 rows a tile = 1 block), tile k at z -563 - 7k .. -569 - 7k (rows t 8..14 from
     * south to north, floor 226 - k, brick base at floor - 1), from z -563 to -688: the floor drops 226 -> 209
     * and the vault follows; tile 17 (z -682..-688, floor 209) ends in its slab row at z -688, half a step
     * above landing 208. Landing 208 z -689..-712: 11 wide x 6,301..6,311, smooth floor 208 over rock, brick
     * ceiling 213, walls x 6,300 and 6,312, end wall z -713, solid rock over the ceiling row (no pocket above
     * the landing; the only listed rock face there is at z -689, y 214, x 6,304..6,308 where the last tile's
     * vault air touches); the 7-wide passage x 6,312..6,321, z -707..-701, y 209..212 (smooth floor 208, brick
     * ceiling 213, brick sides) cut through the landing's east wall and through the built tower's west face
     * (x 6,320) and the shaft's shell (x 6,321) to the shaft door: a chisel frame at x 6,322 (z -708..-700,
     * y 208..213) with iron bars 5 wide, y 209..212 over z -706..-702. Sparse template 23 x 25 x 170 (x
     * 6,300..6,322, y 208..232, z -713..-544; pin 6,300, 208, -713; centre 6,311, 208, -628), 15,010 cells:
     * 6,122 air, 6,005 brick, 1,040 smooth, 556 brick slabs, 504 brick stairs, 368 smooth stairs, 215 chisel,
     * 80 chisel stairs, 54 smooth slabs, 21 hanging crystals, 20 chisel slabs, 20 iron bars, 5 raw rock faces.
     * This template is placed after the tower and the shaft and writes that doorway itself. Built by
     * {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_UPPER_ROAD_NORTH = "tolkienmobs:key_structures/moria_upper_road_north";

    /**
     * 13 High Cistern (Phase 4, 23 December 2026): the water room off the shaft's landing 240, x 6,230..6,297,
     * z -710..-663 (68 x 48), rim floor 240 smooth, ceiling 262 brick, 22 high. Sparse template 70 x 66 x 50
     * (x 6,229..6,298, y 228..293, z -711..-662; pin 6,229, 228, -711; centre 6,263, 228, -686), 124,668 cells:
     * 70,618 air, 33,792 water (level 0), 15,064 brick, 3,264 cobbled, 1,528 smooth, 332 chisel, 64 raw rock
     * faces, 6 blue crystal braziers. Tank 64 x 44 at x 6,232..6,295, z -708..-665: cobble floor 228, water 12
     * deep y 229..240 with its surface flush with the rim (top 241); the tank walls are 1 thick, brick with a
     * chisel band y 236..237, and the rim ring outside the tank at y 240 is smooth; the room walls are brick
     * with a chisel band y 236..237; ceiling 262. Six rim braziers at y 241: 6,230, -708; 6,230, -666; 6,297,
     * -708; 6,297, -666; 6,230, -687; 6,297, -687. Daylight well 8 x 8 at x 6,266..6,273, z -676..-669 from
     * the ceiling 262 up to y 293, smooth lining to y 291 and raw rock top rows 292..293, open to the sky.
     * East doorway x 6,298, z -708..-701, y 241..244 to the lobby (written here in the cistern's east wall).
     * Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_HIGH_CISTERN = "tolkienmobs:key_structures/moria_high_cistern";

    /**
     * Shaft lobby (Phase 4, 23 December 2026): the small hall off the shaft's landing 240, x 6,299..6,319,
     * z -708..-701, floor 240 smooth, ceiling 248 brick, 8 high. Sparse template 27 x 9 x 10 (x 6,299..6,325,
     * y 240..248, z -709..-700; pin 6,299, 240, -709), 2,030 cells: 1,263 air, 598 brick, 168 smooth, 1 blue
     * crystal brazier (6,304, 241, -707). West doorway x 6,298, z -708..-701, y 241..244 onto the High
     * Cistern's rim (the opening is in moria_high_cistern's east wall); south doorway z -700, x 6,302..6,307,
     * y 241..244 to the gallery stair; east doorway x 6,320..6,321, z -708..-701, y 241..244 through the
     * lobby's east wall, the built tower's west face (x 6,320) and the shaft's shell (x 6,321), with a brick
     * threshold x 6,322..6,325, y 240, z -708..-701 onto the shaft's landing 240. The tower and the shaft
     * templates now carry the same doorway and threshold cells (23 December 2026), so the order they seat in
     * no longer matters. Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_SHAFT_LOBBY = "tolkienmobs:key_structures/moria_shaft_lobby";

    /**
     * Gallery stair (Phase 4, 23 December 2026): the 6-wide stair x 6,302..6,307 climbing south from the lobby
     * (floor 240) up to the Great Gallery (floor 268). Sparse template 8 x 40 x 86 (x 6,301..6,308, y 239..278,
     * z -699..-614; pin 6,301, 239, -699), 8,600 cells: 4,642 air, 3,096 brick, 860 chisel, 2 blue crystal
     * braziers. 28 steps z -699..-672, one block a step (floors 241..268, chisel risers); the roof follows the
     * floor, 10 clear (ceilings 251..278, 9 air rows), brick; level vestibule floor 268, ceiling 278,
     * z -671..-614; side walls x 6,301 and 6,308 brick with chisel rows y c-4..c, raw rock over the vault;
     * braziers at 6,302, 269, -650 and 6,307, 269, -630. Opens north through the lobby's south doorway (z -700,
     * x 6,302..6,307, y 241..244, floor 240, laid by moria_shaft_lobby, so the first step is one block up) and
     * south through the Great Gallery's north wall (z -613..-612, x 6,302..6,307, y 269..278, laid by
     * moria_great_gallery). Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_GALLERY_STAIR = "tolkienmobs:key_structures/moria_gallery_stair";

    /**
     * 15 Great Gallery (Phase 4, 23 December 2026): the long gallery on the high ground south of the shaft,
     * x 6,240..6,319, z -612..-589 (80 x 24), floor 268 smooth, ceiling 283 brick, 15 high. Sparse template
     * 82 x 27 x 26 (x 6,239..6,320, y 268..294, z -613..-588; pin 6,239, 268, -613; centre 6,280, 268, -600),
     * 35,148 cells: 26,367 air, 5,755 brick, 2,410 smooth, 443 chisel, 98 block mithril, 64 raw rock faces, 11
     * blue crystal braziers. West wall face x 6,240 is the mirror wall: polished mithril block panels
     * (block_mithril, in place of the ammolite blocks, 24 December 2026; the owner's choice, mithril being the
     * metal such mirrors were made of) x 6,240,
     * y 272..278, z -607..-594 in a smooth frame (y 271 and 279, z -608 and -593), chisel columns z -611 and
     * -589 (y 269..282) and chisel rows y 269 and 282 (z -610..-591). Nine pairs of 2 x 2 piers at x 6,248,
     * 6,256, 6,264, 6,272, 6,280, 6,288, 6,296, 6,304 and 6,312, z -607..-606 and -595..-594: chisel base
     * y 269, brick 270..279, chisel 280..282. East wall x 6,320 at the shaft face is brick with a blind arch:
     * chisel jambs z -609 and -592 (y 271..280), chisel head y 281 (z -609..-593), smooth infill x 6,320,
     * y 272..278, z -606..-595 in a chisel frame (y 271 and 279, z -607 and -594); no doorway. North doorway
     * z -613..-612, x 6,302..6,307, y 269..278 from the gallery stair; daylight well 8 x 8 at x 6,264..6,271,
     * z -604..-597 from the ceiling 283 up to y 294, smooth lining to y 293 and raw rock top rows, open to the
     * sky; braziers at z -594, x 6,244, 6,252, 6,268, 6,284, 6,300, 6,316 and at z -608, x 6,244, 6,260,
     * 6,276, 6,292, 6,316. Built by {@code build/tmp/make_moria_phase4.py}.
     */
    public static final String MORIA_GREAT_GALLERY = "tolkienmobs:key_structures/moria_great_gallery";
    /**
     * Stoneyford, the village of Men east of Moria that chapter three uses as its home fire. It is built new by
     * {@code tools/ch3_sites.py}, not captured from the old map: 94 by 34 by 62 on a grass base, with a cobblestone
     * and stone-brick wall, a west gate and east road gap, the mod's own inn, market, small house, two triple houses
     * and church, a well, lampposts, benches and a fenced vegetable plot. The old world's village was scanned for its
     * layout only; its 1.12 modded blocks are not copied. Its way in is the west gate on the road at local (0, 31).
     * No pin is walked yet: until one is, the village is surveyed in Lorinand, the country in {@code Places.CANON}.
     */
    public static final String STONEYFORD = "tolkienmobs:key_structures/stoneyford_village";
    /**
     * Mitheithel, the hidden Ranger refuge of the South Downs. Built the same way by {@code tools/ch3_sites.py} from
     * the mod's own pieces: 50 by 9 by 38 on a grass, podzol and coarse-dirt base, with Elladan's cut camp in the
     * middle, two wild tents turned to face it, a dirt trail from the south gate, a spruce-fence ring with log posts
     * and lanterns, and a small supply pile. Its way in is the south gate at local (25, 37). The owner walked the
     * Eregion wood at 4,928, 130, -4,031 on 20 December 2026, and the flattest 50 x 38 footprint within 72 blocks
     * of that point - two blocks of relief over the camp and four over its twelve-block ring, 36 blocks west of
     * him - is the pin: corner 4,868, -4,043, centre 4,893, -4,024, gate 4,893, -4,006. It is an ordinary camp in
     * {@link #SCENERY}, so {@link #sweep} dresses it with the camp declaration and the dome inside cut, and the
     * wood's canopy stays over it.
     */
    public static final String MITHEITHEL_CAMP = "tolkienmobs:key_structures/mitheithel_camp";
    /**
     * The chapter's own buildings, which the world raises whether or not a page has named them.
     * <p>
     * A crag, the ruin the rider is found at and Elladan's own camp are ground the campaign cuts rather than
     * ground the generator makes, so a world that waits for a page to raise them is a world whose hills are empty
     * until somebody is sent to them - and a player who walks to Thorenhad before taking a page finds a place with
     * nothing at it. Each of these is pinned in {@link Pins}, so where it stands does not depend on who is
     * asking: the world plants it once, at the pin the scout walked, and stands it when a player comes close enough
     * for its chunks to be loaded.
     */
    /** What the world leaves standing at one of its own buildings. */
    private enum Body {
        /** Nothing: the hill, or the ruin's empty walls, is the whole of what is there. */
        NONE,
        /** One of the mod's folk at the fire, which is what a camp is. */
        KEEPER,
        /** The animal the rider came off, left where it fell. */
        STEED
    }

    /** One of the world's own buildings, and what stands at it when it is raised. */
    private record Scenery(String structure, Body body) {
        /** Whether this building wants the mod's own folk at it, which the site records as well. */
        boolean keeper() {
            return body == Body.KEEPER;
        }
    }

    private static final List<Scenery> SCENERY = List.of(
            // A camp is a fire with somebody minding it, and all three camps are ground the world raises rather
            // than ground a page builds: a player who walks to Thorenhad, Barachen's fire or Gloin's camp before any
            // page finds the camp standing with its keeper, and a page that names it later finds that same camp
            // instead of pitching a second. A crag is a hill with a way in and nothing at it; the ruin keeps the
            // animal the rider came off, which the world leaves there whether or not anyone is sent to look.
            new Scenery(ELLADAN_CAMP, Body.KEEPER),
            new Scenery(BARACHENS_CAMP, Body.KEEPER),
            // Gloin's camp is raised from its pin like the other two, and it is the one the second chapter opens on:
            // with no keeper here the world stood the walls and left the fire cold until a page sent somebody over,
            // so a player who walked to the pass mouth first found an empty camp. He is the one owner who is a dwarf
            // rather than a man, which is what the flag on {@link Owner} is for.
            new Scenery(GLOIN_CAMP, Body.KEEPER),
            new Scenery(WOOD_RUIN, Body.STEED),
            new Scenery(TROLL_CAVE, Body.NONE),
            new Scenery(TROLL_CAVE_2, Body.NONE),
            new Scenery(TROLL_CAVE_3, Body.NONE),
            // Carn Dum's castle, on the Angmar plain the crag is cut behind: the chapter's town, which the world
            // raises rather than a page's build pass, so a player sent to Carn Dum finds it standing. It keeps no
            // keeper, animal or stone, so a page's needle reads the name's own pin rather than a stone nobody laid.
            new Scenery(CARN_DUM_CASTLE, Body.NONE),
            // The wight's barrow on the plain west of the town: Carn Dum's own copy of the Downs' `ttmbarrow`, raised
            // from its pin as scenery of the plain; the Dragon Wight of page 2-11 now stands in the Withered Heath.
            // It carries no keeper, animal or stone.
            new Scenery(CARN_BARROW, Body.NONE),
            // The Small Medieval Village, which is ground the world raises rather than ground a page builds: the
            // owner walked it, gave its corner, and expects to find it standing there in a world he starts. It
            // carries no keeper, animal or stone, so nobody and nothing is stood at it - but its ground is dressed as
            // a town's is (see `sweep`), which is the one pass a template of this size does want.
            new Scenery(MEDIEVAL_VILLAGE, Body.NONE),
            // The High Fells, embedded in the Misty Mountains' wall at the owner's walk of 18 December 2026: raised
            // from its pin in every world, keeping the mountain round it and carrying no keeper, animal or stone.
            new Scenery(HIGH_FELLS, Body.NONE),
            // The Moria west gate at the owner's pool shore (21 December 2026): the old-world arch front and its two
            // oak trees, let into the cliff spur ArdaMap raises above the pool. Raised from its pin in every world,
            // standing on the pin with its own air opening the door and no plinth, sweep, keeper or stone of its own.
            new Scenery(MORIA_WEST_GATE, Body.NONE),
            // The Moria east gate at the east foot of the range, on the lake branch the owner chose (21 December
            // 2026): the old-world East Gate front, gatehouse and ramp, let into the ragged cliff spur ArdaMap
            // raises behind the lake's west bank. Raised from its pin in every world, with no plinth, sweep, keeper
            // or stone of its own.
            new Scenery(MORIA_EAST_GATE, Body.NONE),
            // The Moria Phase 0 street slice behind the west gate (21 December 2026): one Dwarrowdelf colonnade
            // street module, 22 wide x 25 tall x 60 long, cut out of the rock straight behind the Doors so the owner
            // can walk in it and judge the street before Phase 1. Raised from its pin in every world, with no
            // plinth, sweep, keeper or stone of its own.
            new Scenery(MORIA_PHASE0_STREET, Body.NONE),
            // The Moria west gate vestibule (22 December 2026): a sparse dressing of the old gate recess behind the
            // gate door, so no natural stone shows between the gate and the Phase 0 street. It opens the recess to
            // one 11 x 15 hall lined in dwarven stone with a dressed portal face at x 5,939, one hanging crystal
            // cluster and one floor camo glowstone. Raised from its pin in every world, with no plinth, sweep,
            // keeper or stone of its own.
            new Scenery(MORIA_WEST_GATE_VESTIBULE, Body.NONE),
            // The Moria Phase 0 street lights (22 December 2026): a sparse overlay of seven floor camo glowstones
            // and four hanging crystal clusters on the street's centre line, so the street lights to full height
            // without changing its look. Raised from its pin in every world, with nothing else of its own.
            new Scenery(MORIA_PHASE0_LIGHTS, Body.NONE),
            // Chapter three's own grounds. Each is built from the mod's own house and camp templates and keeps its
            // named man at the owner's pinned stand as a campaign giver, so he is there on every visit and only
            // hands or takes the page that names him. Each gets a travel stone named in STONE_NAMES beside its gate.
            // The dead stones of page 3-6 are not a template of their own: they stand on the low ground north of
            // Dol Guldur's keep, built into that fortress's cut (see {@link DolGuldur}).
            new Scenery(STONEYFORD, Body.KEEPER),
            new Scenery(MITHEITHEL_CAMP, Body.KEEPER));
    /**
     * The country each landmark stands in, where the books put it rather than where the page was taken.
     * <p>
     * A site named here is surveyed from the middle of that country, so it is the same ground for every
     * player in every world: Weathertop is Amon Sul, and Amon Sul is a hill in the heart of Eriador, not
     * the field behind whatever hall the page was handed over in. The same goes for the last act: the
     * Witch-king's fortress is Carn Dum and Carn Dum is in Angmar, so both the castle and the arena under
     * it stand in that country whichever hall the page came from, and neither is ever a building raised
     * beside the player. Anything not named here keeps looking around the player, which is what lets the
     * tent's wilds stay in the data.
     */
    private static final Map<String, ArdaMap.Country> CANON = Map.ofEntries(
            Map.entry(WEATHERTOP, ArdaMap.Country.ERIADOR),
            Map.entry(BOSS_CASTLE, ArdaMap.Country.ANGMAR),
            Map.entry(BOSS_ARENA, ArdaMap.Country.ANGMAR),
            Map.entry(WOOD_RUIN, ArdaMap.Country.TROLLSHAWS),
            // Carn Dum's castle, in the country the name already stands in. The pin is what seats it; this is the
            // answer for a world whose pin has been cleared, so the search still looks in Angmar and not near the
            // player.
            Map.entry(CARN_DUM_CASTLE, ArdaMap.Country.ANGMAR),
            // The wight's barrow is on the same plain, west of the town.
            Map.entry(CARN_BARROW, ArdaMap.Country.ANGMAR),
            // The camp the errands pitch and the three crags the stone asks in are the campaign's own
            // buildings, and a building that is pitched where the page was taken is a building two
            // players on one server get two of. They stand in the hills with the rest of the chapter,
            // on ground written down once.
            Map.entry(WILD_TENT, ArdaMap.Country.TROLLSHAWS),
            // Barachen's fire is south of the road in the same hills, and the camp the page walks to
            // stands in the cell that name is surveyed in.
            Map.entry(BARACHENS_CAMP, ArdaMap.Country.TROLLSHAWS),
            // Elladan's own cut is the camp the rider's pages are heard at, a walk east of the
            // valley in the same hills rather than in the valley itself.
            Map.entry(ELLADAN_CAMP, ArdaMap.Country.TROLLSHAWS),
            Map.entry(TROLL_CAVE, ArdaMap.Country.TROLLSHAWS),
            Map.entry(TROLL_CAVE_2, ArdaMap.Country.TROLLSHAWS),
            Map.entry(TROLL_CAVE_3, ArdaMap.Country.TROLLSHAWS),
            // Matuna's lair is in the wood east of the valley, the same hills the stone asks its caves in.
            Map.entry(TROLL_CAVE_4, ArdaMap.Country.TROLLSHAWS),
            // The camp is at the east end of the High Pass: the ground the pass drops into on the Anduin
            // side, which the drawing names Gladden, rather than the mountains it cuts through. That is where
            // the old world built it and where the notes send the player, north of the valley.
            Map.entry(GLOIN_CAMP, ArdaMap.Country.GLADDEN),
            // Gundabad is a country of its own in the drawing now - the massif at the Misty Mountains'
            // northern end - which is where the notes put it and where the dwarves would have cut it. No
            // cell is pinned for it, because a building 122 by 183 can only stand where the ground is
            // level enough to take it, and the massif is three peaks: the search has to be free to walk
            // out from the country's middle to the ground under them.
            Map.entry(GUNDABAD, ArdaMap.Country.GUNDABAD),
            // The wood's two: a page that ever names the house or the willow surveys for it in the Old Forest, and a
            // pin set by hand overrides that and puts it where the owner stood.
            Map.entry(TOMBOM, ArdaMap.Country.OLD_FOREST),
            Map.entry(OLD_MAN_WILLOW, ArdaMap.Country.OLD_FOREST),
            // Chapter three's fallback grounds, the same countries its place names fall back to until pins are walked.
            Map.entry(STONEYFORD, ArdaMap.Country.LORINAND),
            Map.entry(MITHEITHEL_CAMP, ArdaMap.Country.EREGION));
    /**
     * The cell of the drawing a landmark the books pinpoint is asked for in, as {column, row}.
     * <p>
     * The country alone cannot say where a small building stands in it: the ruin the rider is found at
     * is fourteen blocks across, so the middle of the Trollshaws takes it just as happily as the
     * channels south of the road do, and it came back in the anchor's own cell - a hundred and fifty
     * blocks from Elladan's fire, at the camp the page sends the player to. The ruin is asked for a
     * cell of its own now, and the country's middle remains the fallback for ground a building cannot
     * stand on.
     */
    private static final Map<String, int[]> CANON_CELL = Map.of(
            WOOD_RUIN, new int[]{19, 14},
            WILD_TENT, new int[]{17, 13},
            // Barachen's fire, the same cell the place is named in: the camp stands where its page is heard.
            BARACHENS_CAMP, new int[]{18, 14},
            // Thorenhad's own cell, which the place is named in too: the camp stands where its pages
            // are heard, a walk east of the valley and off the road.
            ELLADAN_CAMP, new int[]{19, 13},
            TROLL_CAVE, new int[]{17, 15},
            TROLL_CAVE_2, new int[]{18, 16},
            TROLL_CAVE_3, new int[]{19, 16},
            // The camp is pinned to the pass's mouth: the country alone would put it anywhere along the vale,
            // and a camp that is not on the road down out of the High Pass is a camp nobody walks past. Row 10
            // is north of the valley, which sits at row 12, and east of the ridge, which ends at column 23.
            GLOIN_CAMP, new int[]{24, 10});

    /**
     * How far from its country's middle a landmark may drift, in blocks: two cells of the map. The spot
     * does not have to be the exact hill the books name - the world's own ground decides where a building
     * can stand - but it does have to be in that part of the country rather than anywhere the country
     * reaches, which is the difference between Weathertop and a hilltop in the Shire's east marches.
     */
    private static final int CANON_REACH = ArdaMap.CELL * 2;

    /** How far out a site is picked, in blocks, and how much of that is left to chance. */
    private static final int PITCH_MIN = 48;
    private static final int PITCH_SPREAD = 48;
    /** How far off the line the spot is nudged sideways, so a site is not always dead ahead. */
    private static final int PITCH_ACROSS = 8;
    /** How close the player has to be before anything is built, in blocks: four chunks. */
    private static final int BUILD_REACH = 64;
    /**
     * The ground of Angmar the owner is laying by hand, in blocks: the nine places and the split crag, the same box its
     * chunks were cleared over on 9 December 2026.
     * <p>
     * Carn Dum's layout is the owner's from this look: pieces are placed and turned in a world, seen, and moved until
     * they are right, so the world raises nothing inside this box except the castle - the one fixed reference the rest
     * is laid against. Every pass that would stand something there asks {@link #byHand} first. The pins, the plots and
     * the terraces are still in the tables: this is a switch, not an edit, so the day the layout is settled the box is
     * emptied and the world lays the pieces again.
     */
    private static final int HAND_WEST = 3500;
    private static final int HAND_EAST = 4700;
    private static final int HAND_NORTH = -8200;
    private static final int HAND_SOUTH = -6700;

    /** Whether a block is in the ground the owner is laying by hand, so no pass stands anything on it but the castle. */
    private static boolean byHand(int x, int z) {
        return x >= HAND_WEST && x <= HAND_EAST && z >= HAND_NORTH && z <= HAND_SOUTH;
    }

    /** Whether a pinned piece stands inside the ground the owner is laying by hand. */
    private static boolean byHand(Level level, String structure) {
        BlockPos pinned = Pins.at(level, structure);
        return pinned != null && byHand(pinned.getX(), pinned.getZ());
    }

    /**
     * How close a player has to be to the block a road pass has reached for the pass to be stepped, in blocks.
     * <p>
     * A road is not the building's business once it leaves the door. Measured from the building, the pass stopped
     * being stepped the moment a player walked along the road away from it, which is a road that stops in the middle
     * of a country. Measured from its own head, it keeps up with whoever is walking it - and a player who walks away
     * leaves it waiting at the block it had reached.
     */
    private static final int ROAD_REACH = 96;
    /**
     * How far from the page-taker a site is pitched at the nearest, in blocks. A page is a walk: a
     * landmark that rises where the page was taken is a landmark nobody had to go and find.
     */
    private static final int SITE_AWAY = 192;
    /**
     * How far out from the written spot real ground is looked for, in blocks. The drawing and the
     * world do not agree to the block - the drawing is read without the warp - so a spot the map
     * would happily take can sit on a slope the world actually made. The search used to reach eight
     * blocks and then give up without saying so, which is how a page came to wait on a tent that was
     * never going to stand.
     */
    private static final int SEARCH_REACH = 48;
    /**
     * How many layers of ground are put back under a building before the drop under it is read as a
     * cliff rather than a dip. The flatness test a site has to pass is measured in the same order, so
     * this only ever covers the shallow end of it - a building on a bank, not a building on a butte.
     */
    private static final int UNDERPIN_DEPTH = 6;
    /** How far the fill is allowed to reach when the ground under a footprint falls away badly. */
    private static final int UNDERPIN_MAX = 24;
    /**
     * How far a street tile stands over the ground its columns read, in courses.
     * <p>
     * The tile is two courses and its row 0 is the deck. Seated in the soil's own course, the deck stands under the
     * grass beside it: the owner walked Himbar twice on 14 December 2026 and found the roads buried a course too deep
     * each time. The deck rests on the top soil course instead, and the kerb stands over it.
     */
    private static final int STREET_SEAT = 1;
    /**
     * How far one column of a curtain piece may drop to its own ground, in courses.
     * <p>
     * The owner asked on 10 December 2026 for a wall to fall to the ground like sand, so its top follows the contour
     * of the hill and not the run's own seat. Every column of a run and a bastion is dropped to the earth under it; a
     * column that would drop deeper than this would hang a buttress with a hole beside it, so that run keeps today's
     * stepped line instead.
     */
    private static final int DRAPE_LIMIT = 6;
    /**
     * The curtain pieces that are draped: the plain run and the bastion, which carry no way in.
     * <p>
     * A gate is never draped. Its doorway is one level through stone, so a column dropped on its own would break the
     * way in, and a gate stands on the ground it was seated on.
     */
    private static final Set<String> DRAPED = Set.of(URUGARTH_RUN, URUGARTH_CORNER);
    /**
     * How far out the foot of a fill steps, in blocks, and the most courses one step is built down.
     * <p>
     * A fill that stops at the footprint's own edge ends in a square lip of dirt standing off the ground, which is
     * what the owner saw under Urugarth's wall tower on 9 December 2026. The edge is stepped out instead: a ring one
     * block off the footprint, its top one course under the fill's, and a second ring a course under that. The face
     * reads as a bank that was worn away rather than a plinth that was cut. Two rings is enough to break the outline
     * at the distance a player sees it, and a step is only built down four courses: past that the ground is a cliff
     * and a toe of two blocks does not meet it, so the fill is left as it is.
     */
    private static final int TOE_REACH = 2;
    private static final int TOE_DEPTH = 4;
    /**
     * How far into its own ground a building is set, in blocks, at the most: half the drop under its
     * footprint, and never more than this. Seated on the highest column alone, a building stood on a
     * plinth of its own fill the height of the slope it had been dropped on - a bare wall of dirt under
     * it and the ground a good way below the sill. Half the drop buried instead, the ground comes back
     * up around its foot and the slope shows through the bottom of the building rather than beside it.
     */
    private static final int SEAT_SINK = 4;

    /**
     * How far a building with no door may be set into its ground, in blocks.
     * <p>
     * {@link #SEAT_SINK} is the cap for a build with a doorway, where sinking is what buries the way in. A hall, a
     * tower or a castle has no such number to keep: seated on the highest column of a slope it stands on a skirt of
     * fill the height of the fall, which is the square base the owner saw under Urugarth's wall tower on 9 December
     * 2026. Set on the lowest column of its own footprint instead, the high side of the hill comes up round its foot
     * and the build reads as cut into the ground; this is the most it may be bedded, so a butte is still a butte.
     * <p>
     * The whole fall is too much for a small build: a hall sixteen tall on a bank would go in up to its roof. The bed
     * is therefore the lesser of this, the fall and a third of the build's own height, and a build that knows its
     * doorway keeps the door's own seat instead, which is the one number that must not sink.
     */
    private static final int BURY_MAX = 32;

    /**
     * The builds that have a way in at their own base but no door block to name it, so a low seat could set the walls
     * in over the way in. Their bed is kept to a door course - {@link #OPENING_BED} - and no deeper.
     * <p>
     * Read off the templates on 9 December 2026: the wall gate, the wall tower and Barad Gularan's tower carry no door
     * blocks, and the town's houses, hut and hall have open doorways rather than doors. A build with door blocks does
     * not need this list: its own lowest door is read out of its file and its sill is kept on the ground - see
     * {@link #ownDoor}. The wall runs and corners and the palisade are not here either - they have no way in, and a
     * wall segment bedded into a slope is a wall, not a buried door.
     */
    private static final Set<String> BASE_OPENING = Set.of(
            URUGARTH_GATE, URUGARTH_TOWER, CARN_TOWER,
            "tolkienmobs:carndum/carn_town_house_a",
            "tolkienmobs:carndum/carn_town_house_b",
            "tolkienmobs:carndum/carn_town_hut",
            "tolkienmobs:carndum/carn_town_hall");

    /** How deep a build on {@link #BASE_OPENING} may be bedded: one door course, so the way in stays above ground. */
    private static final int OPENING_BED = 2;

    /** How far a build may be bedded into its ground: a third of its own height, never more than {@link #BURY_MAX}. */
    private static int bedFor(String structure, int tall) {
        int bed = Math.min(BURY_MAX, Math.max(0, tall / 3));
        return BASE_OPENING.contains(structure) ? Math.min(bed, OPENING_BED) : bed;
    }
    /**
     * Where each crag's way in is, in its own template's blocks: the column on the footprint's edge, the layer of the
     * block a walker stands on, and the face it opens through.
     * <p>
     * A crag has no door in a wall: it is a hill with a tunnel cut into its flank, so the mouth is the one thing that
     * has to meet the ground and the one thing that can be measured for it. These numbers are read off the template
     * rather than guessed, the way a camp's doorway is.
     * <p>
     * The rising hollow cavern's tunnel comes out of the south face at x 16, two columns wide on the file's southern
     * edge, with the course a walker stands on at y 14 and the two courses over it clear. That floor being fourteen
     * blocks up from the file's base is what sets the whole hill that far down when it is raised: the mouth is
     * the datum, so its floor comes down level with the ground outside it and the hollow is under the hill where it
     * was dug. Nothing else about the build has to know how deep it is.
     */
    private record Mouth(int x, int z, int floor, Direction front) {
    }

    private static final Map<String, Mouth> CRAG_MOUTHS = Map.of(
            TROLL_CAVE, new Mouth(16, 32, 14, Direction.SOUTH),
            TROLL_CAVE_2, new Mouth(16, 32, 14, Direction.SOUTH),
            TROLL_CAVE_3, new Mouth(16, 32, 14, Direction.SOUTH),
            TROLL_CAVE_4, new Mouth(16, 32, 14, Direction.SOUTH));
    /** A building that stands on its ground rather than in it: hall, tent, house, arena. */
    private static final Seat ON_SURFACE = new Seat(0, SEAT_SINK, 0, 0, -1, Direction.NORTH);
    /**
     * Where each cut build's doorway is, in its own template's blocks: the column on the footprint's edge, and
     * the layer its sill sits on. A building is the only thing that knows which of the gaps in its walls is the
     * way in, so the numbers are read from the templates and written down here rather than guessed at build time.
     * <p>
     * The seat is then measured off that column: the ground the door opens onto is asked for, and the sill is put
     * level with it, so a player who walks up to the building steps into its floor rather than up onto it. A
     * building with no entry here keeps the older rule - half the drop under the footprint, within its own seat -
     * and the crags keep the one that buries them.
     * <p>
     * The castle and the arena are read from the lowest gap on their edge, which is the front step of both and
     * not something either template names; if one of them sits a layer off, its numbers are the line to fix.
     */
    private static final Map<String, Seat> DOORWAYS = Map.ofEntries(
            Map.entry(ELLADAN_CAMP, new Seat(0, SEAT_SINK, 8, 0, 1, Direction.NORTH)),
            Map.entry(BARACHENS_CAMP, new Seat(0, SEAT_SINK, 8, 0, 1, Direction.NORTH)),
            Map.entry(WOOD_RUIN, new Seat(0, SEAT_SINK, 5, 0, 0, Direction.NORTH)),
            Map.entry(WILD_TENT, new Seat(0, SEAT_SINK, 0, 3, 0, Direction.WEST)),
            Map.entry(BOSS_CASTLE, new Seat(0, SEAT_SINK, 31, 45, 2, Direction.SOUTH)),
            Map.entry(BOSS_ARENA, new Seat(0, SEAT_SINK, 0, 0, 1, Direction.WEST)),
            // The shelter camp is an alcove cut into a rock outcrop, its mouth on the file's west face and its floor
            // the file's own bottom course. Measured from the mouth's own column, the sill comes down level with the
            // ground a player walks up to it on; seated by its highest column it stood a course or two proud of the
            // hill it was cut into, which is a camp that has to be climbed onto rather than walked into. The file was
            // turned a quarter on 4 December 2026, when the owner sited the pair of caves in the northern massif and
            // wanted this one's way in facing west with the goblin door's: the box is 21 by 24 now, and the mouth's
            // own column - the block the old north face's door named - is 12 along the box from its corner.
            Map.entry(SHELTER_CAMP, new Seat(0, SEAT_SINK, 0, 12, 0, Direction.WEST)),
            // The hold mouth is the same shape: a face cut into a slope with its floor on the file's bottom course. The
            // gate is at x 14..19 of the face, its threshold on the file's north edge, so the sill is laid level with the
            // ground a player walks up to the gate on and the yard is dug back into the rise behind it.
            Map.entry(GATH_WOR_HOLD, new Seat(0, 8, 16, 0, 0, Direction.NORTH)),
            // Stoneyford opens through the gap in its west wall, on the road at local (0, 31); the road is on the
            // file's bottom course, so the sill layer is nought. Mitheithel opens through the south gap in its fence
            // at local (25, 37), where its trail leaves the file's edge; its trail is also on the bottom course.
            Map.entry(STONEYFORD, new Seat(0, SEAT_SINK, 0, 31, 0, Direction.WEST)),
            Map.entry(MITHEITHEL_CAMP, new Seat(0, SEAT_SINK, 25, 37, 0, Direction.SOUTH)));

    /**
     * Buildings that stand exactly where their pin is, with the ground under them taken as it is found: no sampling
     * of the footprint and no sinking into it.
     * <p>
     * The shelter camp is one. Its pin was walked on the ground its floor is meant to be at, so the seating
     * arithmetic had nothing to add but error - measured from its highest column it stood proud of the hill, and
     * measured from its mouth it came down by a number that was still a guess at the ground the scout had already
     * stood on. The pin is the measurement.
     * <p>
     * Carn Dum's castle is the other, from 9 December 2026: set 32 blocks back into the crag at the owner's word, its
     * footprint covers rock the heightmap has raised, and a seat that measured the footprint would read the summit and
     * lift the town onto it. Its pin carries the base course itself, the landing the crag's levels are read over.
     */
    private static final Set<String> ON_THE_PIN = Set.of(SHELTER_CAMP, GUNDABAD, CARN_DUM_CASTLE, CARN_DUM_BRIDGE,
            CARN_BARROW, HIGH_FELLS, MORIA_WEST_GATE, MORIA_EAST_GATE, MORIA_PHASE0_STREET, MORIA_WEST_GATE_VESTIBULE, MORIA_PHASE0_LIGHTS, MORIA_ROAD_WEST_PORTAL, MORIA_ROAD_A1, MORIA_ROAD_A3, MORIA_ROAD_BEND_1,
            MORIA_ROAD_B0, MORIA_ROAD_B1, MORIA_ROAD_B2, MORIA_ROAD_B3, MORIA_ROAD_C0, MORIA_ROAD_C1,
            MORIA_ROAD_C2, MORIA_ROAD_D0, MORIA_ROAD_GATE, MORIA_ENDLESS_STAIR_SHAFT, MORIA_DURIN_TOWER, MORIA_CITY_GATE_HALL, MORIA_KINGS_ROAD, MORIA_STREET_MIDDLE, MORIA_STREET_LOWER, MORIA_AVENUE, MORIA_STAIR_SHAFT_A, MORIA_KINGS_HALL, MORIA_ARMOURIES, MORIA_ARMOURIES_STAIR, MORIA_BALINS_TOMB, MORIA_EAST_STREET, MORIA_SECOND_HALL, MORIA_CHASM, MORIA_DURINS_BRIDGE, MORIA_FIRST_HALL, MORIA_DIMRILL_STAIR, MORIA_EXIT, MORIA_GREAT_WEST_CAVE, MORIA_NORTH_CAVERN, MORIA_WAITING_STAIRS, MORIA_DEN_OF_STARS, MORIA_P1_PASSAGE, MORIA_P2_PASSAGE, MORIA_P3_PASSAGE, MORIA_THRYM_CAVES, MORIA_THRYM_STAIR, MORIA_LEDGE_OF_WOE, MORIA_FOOT_OF_THE_ENDLESS_STAIR, MORIA_MITHRIL_VEIN,
            MORIA_IMPERISHABLE_HALL, MORIA_UPPER_STAIRS, MORIA_MINE_A, MORIA_MINE_B, MORIA_MINE_C, MORIA_MINE_DEAD_END_1, MORIA_MINE_DEAD_END_2, MORIA_MINE_DEAD_END_3, MORIA_MINE_DEAD_END_4, MORIA_MINE_DEAD_END_5, MORIA_UPPER_ROAD_WEST, MORIA_GATEHOUSE, MORIA_UPPER_ROAD_NORTH, MORIA_HIGH_CISTERN, MORIA_SHAFT_LOBBY, MORIA_GALLERY_STAIR, MORIA_GREAT_GALLERY, ORC_RAM, ORC_TENT, ORC_TOWER, ORC_HUT, ORC_FARM,
            ORC_BUTCHER, ORC_HALL,
            ORC_HALL_2, ORC_LAVA_PIT);

    /**
     * Buildings whose pin marks the middle of the front rather than the north-west corner - the orc pieces, which are
     * placed by hand against a wall or the back of a yard and measured from the face that meets it.
     * <p>
     * The pin is the front's south-west corner and the piece runs back from it by its own depth. Read off the owner's
     * own placing: an {@code orc_hall} pinned at (5533, 188, -6891) was laid by hand at (5533, 188, -6912), which is the
     * pin twenty-one blocks north - the building's own depth, 22, less one.
     * <p>
     * And it sits **one course below** the pin, which is where the owner wants it: the pin is the block a builder stands
     * in, and the piece's base takes the ground under their feet rather than the air they are standing in.
     */
    private static final Set<String> FRONT_CORNER = Set.of(
            ORC_RAM, ORC_TENT, ORC_TOWER, ORC_HUT, ORC_FARM, ORC_BUTCHER, ORC_HALL, ORC_HALL_2, ORC_LAVA_PIT);

    /** How far below the pin a front-cornered building's own base course sits: one, the ground the builder stood on. */
    private static final int FRONT_DROP = -1;

    /**
     * Buildings whose base course sits a fixed number of blocks below their pin rather than on the ground the seat
     * measures.
     * <p>
     * Tom's house and Old Man Willow are two of the three. The seat takes the highest column under a footprint and sinks the
     * build half the drop under it, which is the right answer for a camp on a hillside; it is the wrong one under a
     * wood. The ground there is grown over and cut about - a bank, a root, a lightning bug hanging in the leaves all
     * read as the floor to sink from - and the owner judged both copies by eye on 8 December 2026 and asked for the
     * house three blocks lower and the willow seven. So each of the two stands a
     * fixed number of blocks below the pin, which is the block a walker stands in, and a pin walked again moves the
     * build with the walker.
     */
    private static final Map<String, Integer> BELOW_PIN = Map.of(
            TOMBOM, 2,
            OLD_MAN_WILLOW, 5,
            CARN_DUM_BRIDGE, 1,
            CARN_BARROW, 1);

    /**
     * Buildings whose template is the whole of what they are meant to be: laid and left, with nothing filled under
     * them, no ground swept off them, nobody stood at them and no stone put by their door.
     * <p>
     * The shelter camp is one. It is cut as a rock outcrop with the camp already inside it - the hill's own stone for
     * the shell, its own way in on the north face, the floor course and the furniture in place - so it is meant to
     * look like ground somebody found rather than ground somebody placed. Every pass that tidies a building for the
     * world was tidying this one into something else: a plinth of dirt under it, a hillside cut away over it, a stone
     * standing where the scout had left nothing. What it does get is its own way in: {@link #clearMouth} takes the hill
     * out of the doorway, since a camp the hill has closed over is no camp at all.
     */
    /** Sets the camp's chest to the code the page's key carries, so the key opens the chest it was found at. */
    private static void codeCampChest(ServerLevel level, BlockPos corner, Vec3i size) {
        for (BlockPos pos : BlockPos.betweenClosed(corner,
                corner.offset(size.getX() - 1, size.getY() - 1, size.getZ() - 1))) {
            if (!(level.getBlockEntity(pos) instanceof LockableChestBlockEntity chest)) continue;
            LockableChestBlockEntity.setKeyCode(chest, GoblinCave.CAMP_CODE);
            chest.setChanged();
            return;
        }
    }

    /**
     * The orc pieces are on it too, and for a plainer reason: they are the builder's own, pinned against a wall or the
     * back of a yard, and the ground they are pinned on is the ground the builder chose. Draping the yard to their
     * rooflines - and cutting it down inside their footprints - is the pass undoing the placing. They also bring no
     * keeper, no steed and no travel stone, since they are pieces being tried rather than places the campaign sends
     * anyone to; if a piece ever becomes one, it comes off this list and gets its own dressing.
     * <p>
     * A curtain wall is the plain case, on the owner's look of 9 December 2026: a run crossing a slope was dressed by a
     * ring that met its own top, and the ground laid against the stones read as a wall of earth with a coping of stone
     * - so the run, its corner and its gate are now left exactly as the table lays them.
     * <p>
     * Carn Dum's castle joins them on the same word: set into the crag, a sweep over its footprint cuts the mountain
     * away above it, which is the one thing a build meant to be embedded must not have, and the ring would bank earth
     * against its walls. Left alone, the rock stays over the town's rear and the entrance stands open on the apron.
     * <p>
     * Old Man Willow is the third, on the owner's word of 8 December 2026: it is a tree on the Withywindle's bank, and
     * the wood is meant to surround it. There is no ground to grade round a tree - the drape's ring followed its own
     * outline and laid a shoulder where the wood should be - and no plinth to fill under it either, the trunk's own
     * skirt being the ground it was cut with. What it keeps is its file's air passed over ({@link #laying}), so the
     * wood stands through it instead of being cleared out of it.
     */
    private static final Set<String> SELF_DRESSED = Set.of(SHELTER_CAMP, GUNDABAD, CARN_DUM_CASTLE, CARN_DUM_BRIDGE,
            CARN_BARROW, HIGH_FELLS, MORIA_WEST_GATE, MORIA_EAST_GATE, MORIA_PHASE0_STREET, MORIA_WEST_GATE_VESTIBULE, MORIA_PHASE0_LIGHTS, MORIA_ROAD_WEST_PORTAL, MORIA_ROAD_A1, MORIA_ROAD_A3, MORIA_ROAD_BEND_1,
            MORIA_ROAD_B0, MORIA_ROAD_B1, MORIA_ROAD_B2, MORIA_ROAD_B3, MORIA_ROAD_C0, MORIA_ROAD_C1,
            MORIA_ROAD_C2, MORIA_ROAD_D0, MORIA_ROAD_GATE, MORIA_ENDLESS_STAIR_SHAFT, MORIA_DURIN_TOWER, MORIA_CITY_GATE_HALL, MORIA_KINGS_ROAD, MORIA_STREET_MIDDLE, MORIA_STREET_LOWER, MORIA_AVENUE, MORIA_STAIR_SHAFT_A, MORIA_KINGS_HALL, MORIA_ARMOURIES, MORIA_ARMOURIES_STAIR, MORIA_BALINS_TOMB, MORIA_EAST_STREET, MORIA_SECOND_HALL, MORIA_CHASM, MORIA_DURINS_BRIDGE, MORIA_FIRST_HALL, MORIA_DIMRILL_STAIR, MORIA_EXIT, MORIA_GREAT_WEST_CAVE, MORIA_NORTH_CAVERN, MORIA_WAITING_STAIRS, MORIA_DEN_OF_STARS, MORIA_P1_PASSAGE, MORIA_P2_PASSAGE, MORIA_P3_PASSAGE, MORIA_THRYM_CAVES, MORIA_THRYM_STAIR, MORIA_LEDGE_OF_WOE, MORIA_FOOT_OF_THE_ENDLESS_STAIR, MORIA_MITHRIL_VEIN,
            MORIA_IMPERISHABLE_HALL, MORIA_UPPER_STAIRS, MORIA_MINE_A, MORIA_MINE_B, MORIA_MINE_C, MORIA_MINE_DEAD_END_1, MORIA_MINE_DEAD_END_2, MORIA_MINE_DEAD_END_3, MORIA_MINE_DEAD_END_4, MORIA_MINE_DEAD_END_5, MORIA_UPPER_ROAD_WEST, MORIA_GATEHOUSE, MORIA_UPPER_ROAD_NORTH, MORIA_HIGH_CISTERN, MORIA_SHAFT_LOBBY, MORIA_GALLERY_STAIR, MORIA_GREAT_GALLERY, ORC_RAM, ORC_TENT, ORC_TOWER, ORC_HUT, ORC_FARM,
            ORC_BUTCHER, ORC_HALL,
            ORC_HALL_2, ORC_LAVA_PIT, OLD_MAN_WILLOW, GATH_WOR_HOLD, URUGARTH_RUN, URUGARTH_CORNER, URUGARTH_GATE,
            URUGARTH_TOWER);

    /**
     * What the stone standing at a building's door is called, by template: the name a player reads in the travel
     * list. A building with no line here gets no stone of its own, since an unnamed stone asks whoever arrives to
     * name it and the campaign's ground is not the player's to name.
     * <p>
     * The names are the places the books give these buildings: Thorenhad is Elladan's camp, the fire south of the
     * road is Barachen's, the three crags are the three chambers the stone is asked in, and the castle and the
     * arena under it are Carn Dum.
     */
    private static final Map<String, String> STONE_NAMES = Map.ofEntries(
            Map.entry(ELLADAN_CAMP, "Thorenhad"),
            Map.entry(BARACHENS_CAMP, "Barachen's fire"),
            Map.entry(WOOD_RUIN, "the wood ruin"),
            Map.entry(WILD_TENT, "the tent"),
            Map.entry(WEATHERTOP, "Weathertop"),
            Map.entry(GLOIN_CAMP, "Gloin's camp"),
            Map.entry(GUNDABAD, "Gundabad"),
            Map.entry(TROLL_CAVE, "Bandrith's crag"),
            Map.entry(TROLL_CAVE_2, "Hoklond's crag"),
            Map.entry(TROLL_CAVE_3, "Sholdroth's crag"),
            Map.entry(TROLL_CAVE_4, "Matuna's lair"),
            Map.entry(BOSS_CASTLE, "Carn Dum"),
            Map.entry(BOSS_ARENA, "the arena under Carn Dum"),
            Map.entry(STONEYFORD, "Stoneyford"),
            Map.entry(MITHEITHEL_CAMP, "Mitheithel"));

    /**
     * Stones that stand in every world with no building of the campaign's own underneath them: ground another hand
     * raised, where there is no template for {@link #DOORWAYS} to read a door out of. Each is a pin like any other,
     * and the stone is stood the first time a player comes near enough for the spot's chunk to be loaded.
     * <p>
     * The valley is the case this exists for. Its milestone belongs at the city rather than wherever a page's giver
     * happens to be standing, and the spot is one a scout marks on the ground once the city is standing - so the pin
     * is written here when that marker is walked, and every world after it gets the stone in the same place.
     */
    private record Stand(String pin, String name) {
    }

    // The towns whose stones the world does not already lay: one row per milestone the owner walked on 4 December
    // 2026, each read from the `<place>.stone` pin that holds his block. Hobbiton's stone is not here because
    // `MilestoneHandler` has always laid it (from `ArdaMap.hobbitonMilestone`), and neither is Gundabad's, which stands
    // on the ammolite he set into the gate's facade. Rivendell's key was empty while the city was re-sited; the same
    // key answers again, at 6,881, 212, -3,512. The Moria west gate's stone is here because the gate is
    // self-dressed and returns before `stoneAt`. Their pins are the stones' own blocks, given by the owner on
    // 21 December 2026: the west gate's on the apron in front of the arch at 5,927, 181, -449, the east gate's on
    // the terrace at 6,674, 220, -829, over the stone-brick slab at 219.
    private static final List<Stand> STANDING = List.of(
            new Stand("bucklebury.stone", "Bucklebury"),
            new Stand("bree.stone", "Bree"),
            new Stand("micheldelving.stone", "Michel Delving"),
            new Stand("forsakeninn.stone", "the Forsaken Inn"),
            new Stand("rivendell.stone", "Rivendell"),
            new Stand("carndum.stone", "Carn Dûm"),
            new Stand(MORIA_WEST_GATE + ".stone", "Moria - West Gate"),
            new Stand(MORIA_EAST_GATE + ".stone", "Moria - East Gate"));
    /** Which of the standing stones this world has already set, so the clock does not walk their ground again. */
    private static final Set<String> STOOD = new HashSet<>();

    /**
     * Where a place's own stone stands, or null when this world keeps no stone for that place.
     * <p>
     * The answer is the stone's own coordinates whether or not it has been stood yet: the pin is where the stone
     * replaces a scout's marker, and a pin with no marker left under it takes the stone on the ground above it. That
     * is what the travel list sends a player to and what an arrow should show - the middle of a place is the corner
     * its ground was cut from, which for the valley is a mile from anybody a page names.
     */
    @Nullable
    public static BlockPos stoneGround(Level level, String place) {
        for (Stand stand : STANDING) {
            if (!stand.pin().equals(place + ".stone")) continue;
            BlockPos pinned = Pins.at(level, stand.pin());
            if (pinned == null) return null;
            if (level.getBlockState(pinned).is(TolkienBlocks.MILESTONE_BLOCK.get())) return pinned;
            return stoneSeat(level, pinned);
        }
        return null;
    }

    /**
     * The man a camp is named after, by building: the body minding that fire is him rather than one of the mod's
     * folk wearing a borrowed name. A camp with no line here keeps the drawn name, which is the wild tent's
     * errand - a fire by the road has a stranger at it, and that is what it is.
     * <p>
     * The tag is the one the campaign knows the man by, so the world and the line agree on which body he is: he is
     * written into {@link Keepers} under it, which is what lets the campaign's own keeper check find the body the
     * camp stood instead of standing a second one beside it. Without that the world put a nameless stranger at
     * Thorenhad and the line put Elladan a few blocks away when his first page came up, and a player who walked to
     * the camp before taking one found the stranger and nobody else.
     * <p>
     * {@code folk} is how many ordinary bodies of the camp's own kind stand at the fire besides him. A camp the world
     * set up for a company wants more than its keeper: one man at a ring of benches reads as a place nobody has come
     * back to.
     */
    private record Owner(String name, String tag, Alliance alliance, boolean dwarf, int folk, String stand) {
    }

    private static final Map<String, Owner> CAMP_OWNERS = Map.of(
            ELLADAN_CAMP, new Owner(Campaign.ELLADAN, Campaign.ELLADAN_TAG, Alliance.WEST, false, 0, ""),
            BARACHENS_CAMP, new Owner(Campaign.BARACHEN, Campaign.BARACHEN_TAG, Alliance.WEST, false, 0, ""),
            // Gloin is the pass camp's, and he stands on the pack's own dwarf rather than on a man's model: his face
            // is drawn under `middle-earth/gloin.png` and the dwarf render finds it by the name he wears. His camp is
            // the one built as a company's - a fire, tents, benches and barrels round it - so two of his folk mind it
            // with him rather than the keeper standing alone in a camp made for a dozen.
            GLOIN_CAMP, new Owner(Campaign.GLOIN, Campaign.GLOIN_TAG, Alliance.WEST, true, 2, ""),
            // Chapter three's two speakers keep the builds the owner raised for them: Guthwine the Rangers'
            // refuge and Manwyn Stoneyford. Their stands are the pins the owner walked, not the doorway.
            MITHEITHEL_CAMP, new Owner(Campaign.GUTHWINE, Campaign.GUTHWINE_TAG, Alliance.WEST, false, 0,
                    "guthwine"),
            STONEYFORD, new Owner(Campaign.MANWYN, Campaign.MANWYN_TAG, Alliance.WEST, false, 0, "manwyn"));

    /** The tag the body minding a camp wears, so it can be told from any other of its folk. */
    public static final String KEEPER_TAG = "tolkienmobs:camp_keeper";
    /** The tag a camp's ordinary folk wear, so a visit tops the fire's company up rather than doubling it. */
    public static final String CAMP_FOLK_TAG = "tolkienmobs:camp_folk";
    /**
     * The tag a Ranger of the North wears, followed by the number (1 to 6) of the ranger skin he is drawn in. The
     * human renderer reads the number off this tag into synched data, so each of Mitheithel's company can wear a
     * different ranger skin without any of them being made a camp's keeper: they are the Rangers who mind the
     * refuge, not men at a fire.
     */
    public static final String RANGER_TAG = "tolkienmobs:ranger_";
    /** How many ranger skins the pack draws: `middle-earth/ranger_1.png` to `ranger_6.png`. */
    public static final int RANGER_SKINS = 6;
    /**
     * The ordinary people a built place keeps around its streets and its yard: Stoneyford's townsfolk, a dozen Men
     * of the village, and the six Rangers who mind Mitheithel's camp. Counted and topped up by tag each time the
     * place is built or dressed, the way Bree's people are, so a visit tops them up and never doubles them.
     * <p>
     * {@code edge} is how far inside the footprint a body is stood, clear of the wall or the fence; {@code lift} is
     * the highest course over the base ground it may be stood on, so Stoneyford's people stay on the street at the
     * ground course (the building floors are a course higher) while Mitheithel's may also take the camp's raised pad.
     */
    private record Company(String tag, int want, int edge, int lift, boolean ranger) {
    }
    private static final Map<String, Company> COMPANIES = Map.of(
            STONEYFORD, new Company("tolkienmobs:stoneyford_folk", 12, 4, 1, false),
            MITHEITHEL_CAMP, new Company("tolkienmobs:mitheithel_rangers", 6, 3, 2, true));
    /** How far from its own stand one of a place's people may wander, in blocks. */
    private static final int COMPANY_HOME = 16;
    /** How many columns are tried for one place's people before a pass gives up, so a wood cannot stall a tick. */
    private static final int COMPANY_TRIES = 400;
    /** The tag the animal left at the ruin wears, so a second visit does not leave a second one. */
    public static final String BODY_TAG = "tolkienmobs:fallen_steed";
    /** How close to a camp's fire another keeper counts as already minding it, in blocks. */
    private static final int KEEPER_REACH = 32;
    /** How far above a written spot a body is looked for, in blocks: a camp's floor sits above its door's ground. */
    private static final int BODY_LIFT = 8;
    /** How far from the fire one of a camp's folk may wander, in blocks: the camp, not the pass it stands in. */
    private static final int CAMP_FOLK_HOME = 12;
    /** How near the keeper a body counts as one of the camp's folk, and how far a face is spread among them. */
    private static final double CAMP_FOLK_WAY = 32.0D;
    /**
     * Where a camp's folk stand, from the keeper's own block: across the fire from him and either side of it. Four
     * spots for two bodies, because a camp's furniture is not laid out by this class - a column a table or a barrel
     * stands in is passed over and the next is tried, and the visit after that fills the gap.
     */
    private static final int[][] CAMP_FOLK_STANDS = {{-3, 2}, {3, 2}, {-2, -2}, {2, -2}};

    private static final Map<UUID, Site> SITES = new HashMap<>();
    /** The road passes being laid for the world's own builds, by the key of the site that owns each. */
    /** Players whose site has already been complained about, so a refusal is said once, not every tick. */
    private static final Set<UUID> UNBUILDABLE = new HashSet<>();
    /** The world's own buildings already checked against the ground this session, so a proof is walked once. */
    private static final Set<String> CHECKED = new HashSet<>();
    /** The castle shelf's terrace stairs whose openings were cleared this session, so a raised world catches up once. */
    private static final Set<UUID> OPENED = new HashSet<>();
    /**
     * The loose pieces a town lays on its street rather than on ground of their own: the braziers, the banner posts
     * and their banners, the bone piles and the plaza spires. Their own ground is the road's deck, so a road that comes
     * down a course or two takes them with it.
     */
    private static final Set<String> ON_THE_STREET = Set.of(
            "tolkienmobs:carndum/carn_brazier_post",
            "tolkienmobs:carndum/carn_banner_post",
            "tolkienmobs:carndum/carn_banner",
            "tolkienmobs:carndum/carn_bone_pile",
            "tolkienmobs:carndum/carn_plaza_spire");
    /** The blocks read out of each template's own file, so a template is read once rather than once a session. */
    private static final Map<String, List<Sample>> SAMPLES = new HashMap<>();
    /**
     * The highest block each crag's file draws, by structure, so a seat is measured once rather than on every visit:
     * a build is dressed on each approach, and a template's file is tens of thousands of blocks to walk.
     */
    private static final Map<String, Integer> CROWNS = new HashMap<>();
    /** How many of a template's blocks are compared with the ground: enough to tell a camp from a clearing. */
    private static final int SAMPLE = 48;
    private static final Sites NO_SERVER = new Sites(false);

    /**
     * One player's site: what is being built, where it was chosen, and how far along it is. The centre
     * is the middle of the building once it is standing, and the spot that was written down before
     * that, so a distance to it always means the same thing.
     */
    public record Site(UUID player, ResourceKey<Level> dimension, BlockPos centre, String structure,
                       boolean keeper, boolean built, boolean found, String country, boolean road,
                       boolean plot, String turn) {
        static final Codec<Site> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("player").forGetter(Site::player),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Site::dimension),
                BlockPos.CODEC.fieldOf("centre").forGetter(Site::centre),
                Codec.STRING.fieldOf("structure").forGetter(Site::structure),
                Codec.BOOL.optionalFieldOf("keeper", false).forGetter(Site::keeper),
                Codec.BOOL.optionalFieldOf("built", false).forGetter(Site::built),
                Codec.BOOL.optionalFieldOf("found", false).forGetter(Site::found),
                Codec.STRING.optionalFieldOf("country", "").forGetter(Site::country),
                Codec.BOOL.optionalFieldOf("road", false).forGetter(Site::road),
                Codec.BOOL.optionalFieldOf("plot", false).forGetter(Site::plot),
                Codec.STRING.optionalFieldOf("turn", "NONE").forGetter(Site::turn)
        ).apply(instance, Site::new));

        /** The nine-part site every record except a plot uses; a plot adds its corner and turn below. */
        Site(UUID player, ResourceKey<Level> dimension, BlockPos centre, String structure,
             boolean keeper, boolean built, boolean found, String country, boolean road) {
            this(player, dimension, centre, structure, keeper, built, found, country, road, false, "NONE");
        }

        Site builtAt(BlockPos middle) {
            return new Site(player, dimension, middle, structure, keeper, true, found, country, road, plot, turn);
        }

        /** The same site, noted as walked into. Named apart from the accessor it shadows. */
        Site markedFound() {
            return new Site(player, dimension, centre, structure, keeper, built, true, country, road, plot, turn);
        }

        /**
         * The same site, noted as having its road down.
         * <p>
         * Written with the building rather than kept in memory, because laying a road twice is not free: a pass
         * searches the contours over the ground and grades four hundred blocks of it, and the world would do that
         * again on every start, once for each build a player walked up to.
         */
        Site roaded() {
            return new Site(player, dimension, centre, structure, keeper, built, found, country, true, plot, turn);
        }
    }

    public static final Codec<Sites> CODEC = Site.CODEC.listOf().xmap(Sites::from, Sites::toList);

    public static final SavedDataType<Sites> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", SAVE_DATA_NAME), Sites::new, CODEC);

    /** A world with no site file starts with nothing built, and forgets whatever the last world built. */
    private Sites() {
        this(true);
    }

    /** A stand-in for a level with no server behind it, which neither reads nor clears anything. */
    private Sites(boolean fresh) {
        super();
        if (fresh) {
            SITES.clear();
            STOOD.clear();
            CHECKED.clear();
            OPENED.clear();
            SAMPLES.clear();
            CROWNS.clear();
        }
    }

    // ---- choosing the ground ----

    /**
     * Chooses where this player's structure will stand. It is picked in the direction they are facing
     * rather than at random, so a player who takes a page and walks on walks toward it.
     *
     * @param structure the template to build, as its own id, as in {@code tolkienmobs:wild_tent}
     * @param keeper    whether to stand one of the mod's folk at it once it is built, which a camp wants
     *                  and an arena does not
     * @return whether a spot could be written down at all
     */
    public static boolean plan(ServerPlayer player, String structure, boolean keeper) {
        if (!(player.level() instanceof ServerLevel level)) return false;
        // Nothing is pitched outside Arda. The drawing is what decides where a building stands, so a
        // level without it has no answer for a page to be built on - and the overworld, which keeps
        // vanilla's generation, is left entirely alone.
        if (!TolkienDimensions.ARDA.equals(level.dimension())) return false;
        Sites store = instance(level);
        UNBUILDABLE.remove(player.getUUID());
        Site existing = SITES.get(player.getUUID());
        if (existing != null && level.dimension().equals(existing.dimension())) {
            // A building that is already standing is the answer to every page that names it, however
            // many times the page is taken. Surveying it again finds the map's own spot, and building it
            // again raises a copy - on ground its first copy has already changed, so a copy beside it
            // rather than over it. A player walking the campaign through a second time met a second crag
            // at every cave.
            if (existing.built() && existing.structure().equals(structure)) return true;
            // A site written down before its ground was pinned is holding the drawing's guess, and the guess can be
            // most of a country from the pin - the camp then waits on ground nobody was ever sent to. A pin outranks
            // the guess while the build is not standing, which is the rule the world's own buildings already follow;
            // only an unbuilt site is re-seated, so a camp already up stays where it stands.
            if (!existing.built()) {
                // Read as the middle the site's centre holds rather than the corner the pin names, so a site
                // written down before this rule - holding the pin itself - is re-seated once rather than on
                // every look.
                BlockPos middle = pinnedMiddle(level, structure);
                if (middle != null && (existing.centre().getX() != middle.getX()
                        || existing.centre().getZ() != middle.getZ())) {
                    SITES.remove(player.getUUID());
                    store.setDirty();
                    existing = null;
                }
            }
            // A second page to a structure the player has not reached yet is the same ground: a quest in
            // pieces sends them on to what they are already walking toward rather than pitching a rival
            // beside it. Once they have found one, a new page is a new place.
            // A landmark is the exception: its ground comes from the map rather than from where the page
            // was taken, so a site pitched before the map was asked where the landmark belonged is
            // corrected instead of kept.
            if (existing != null && !existing.found() && existing.structure().equals(structure)
                    && !CANON.containsKey(structure)) {
                return true;
            }
        }
        // A landmark stands once in a world rather than once for each player sent to it: whoever takes a
        // page naming it is sent to the building that is already there, and nothing is raised twice.
        Site standing = standing(level, structure);
        if (standing != null) {
            SITES.put(player.getUUID(), new Site(player.getUUID(), standing.dimension(), standing.centre(),
                    structure, keeper, true, false, standing.country(), false));
            store.setDirty();
            return true;
        }
        // The drawing answers first. A structure's own biome list decides the country it may stand
        // in - the tent's wilds are already in the data - so nothing is written down here about where
        // anything belongs, beyond the handful of landmarks the books put somewhere specific.
        ArdaSurvey.Ground surveyed = survey(level, player, structure);
        if (surveyed != null) {
            SITES.put(player.getUUID(), new Site(player.getUUID(), level.dimension(),
                    surveyed.centre(), structure, keeper, false, false, surveyed.country().name(), false));
            store.setDirty();
            return true;
        }
        // A world the map does not draw keeps the older answer: a spot out in front of the player.
        RandomSource random = level.getRandom();
        Direction facing = player.getDirection();
        Direction across = facing.getClockWise();
        int reach = PITCH_MIN + random.nextInt(PITCH_SPREAD);
        int side = random.nextInt(PITCH_ACROSS * 2 + 1) - PITCH_ACROSS;
        BlockPos centre = player.blockPosition().offset(
                facing.getStepX() * reach + across.getStepX() * side,
                0,
                facing.getStepZ() * reach + across.getStepZ() * side);
        SITES.put(player.getUUID(), new Site(player.getUUID(), level.dimension(), centre, structure,
                keeper, false, false, "", false));
        store.setDirty();
        return true;
    }

    /**
     * Writes down a building another hand laid, so the world treats its ground as standing.
     * <p>
     * The campaign's fallback for a camp whose own site never rose lays the cut straight from {@link Campaign}, and
     * nothing recorded it: the next look found no site, laid the cut again, and seated the copy on the roof of the one
     * before it. Recording it here is what makes the second look see the first, what points a page that names the
     * camp at the ground already there, and what stops a second man being stood beside the one at the fire.
     */
    public static void laid(ServerLevel level, String structure, BlockPos corner, boolean keeper) {
        if (!TolkienDimensions.ARDA.equals(level.dimension())) return;
        Vec3i size = footprint(level, structure);
        if (size == null) return;
        UUID key = sceneryId(structure);
        SITES.put(key, new Site(key, level.dimension(), corner.offset(size.getX() / 2, 0, size.getZ() / 2),
                structure, keeper, true, false, "", false));
        instance(level).setDirty();
    }

    /** A site of this structure that is already standing in this world, or null when none is. */
    @Nullable
    private static Site standing(ServerLevel level, String structure) {
        for (Site site : SITES.values()) {
            // A plot's record is a corner to compare a piece with, not a landmark of its own: the plot pass owns it.
            if (site.plot() || !site.built() || !site.structure().equals(structure)) continue;
            if (level.dimension().equals(site.dimension())) return site;
        }
        return null;
    }

    /**
     * How far above and below a corner a build's own blocks still count as standing there, in blocks.
     * <p>
     * More than one hand seats the same cut - the world's own pass measures the ground under a footprint, the
     * campaign's fallback seats it on the ground its place was named on - and the two can disagree by the seat's own
     * sink. A band this wide covers that disagreement without reaching the storey above, which is the copy the guard
     * exists to refuse.
     */
    private static final int STANDING_BAND = 6;

    /**
     * Whether a template's own blocks are already standing at a corner, and so must not be laid again.
     * <p>
     * This is the guard every hand that lays a template asks before it lays one. A building seated on the ground under
     * it <em>is</em> ground once it stands, so a placement that measures its seat again finds its own roof: the lay is
     * then a copy stacked on a copy, and the look after that another - the shape a chapter's first camp came out in, a
     * shaft of camps to the world's ceiling. Refusing to lay over itself is the one rule that holds whatever the
     * caller's arithmetic was, which is why it is asked here rather than trusted to the seating.
     * <p>
     * The answer is read from the template's own file and compared block for block, a majority being enough: the
     * question is whether the camp is there, not whether anyone has been inside it. A corner whose chunks are not
     * loaded, or a file that will not read, answers no - the guard has to be able to say "lay it", or a build could
     * never rise at all.
     */
    public static boolean standsAt(ServerLevel level, String structure, BlockPos corner) {
        return standsAt(level, structure, corner, Rotation.NONE);
    }

    /**
     * {@link #standsAt} for a piece laid turned: the sampled blocks are turned with it before they are looked for.
     * <p>
     * A hall is what this exists for. It lies the same either way round in plan - only its front moves - so "is the
     * template there" cannot answer which way it was laid: the two orientations are read separately and the one a
     * majority of the samples answer is the way the piece stands.
     */
    public static boolean standsAt(ServerLevel level, String structure, BlockPos corner, Rotation rotation) {
        Identifier id = Identifier.tryParse(structure);
        if (id == null) return false;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return false;
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getZ() <= 0) return false;
        if (!level.hasChunkAt(corner) || !level.hasChunkAt(corner.offset(size.getX() - 1, 0, size.getZ() - 1))) {
            return false;
        }
        List<Sample> samples = samplesOf(level, id);
        if (samples.isEmpty()) return false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lift = -STANDING_BAND; lift <= STANDING_BAND; lift++) {
            if (layer(level, samples, corner, lift, rotation, cursor)) return true;
        }
        return false;
    }

    /**
     * Whether <em>every</em> sampled block of a template stands at a corner - {@link #standsAt}'s strict reading, for
     * pieces a mark fixes in place.
     * <p>
     * A majority answers whether a building is there, which is all a site needs to know before laying one: nobody minds
     * that a camp has been lived in. A piece standing at a mark is the other case - it is meant to be exactly the
     * template, so half of one is not a piece but damage, and it has to be laid again rather than left as it is. A
     * building that has merely been walked into still answers yes, because the blocks that were sampled are the ones
     * that were laid.
     */
    public static boolean wholeAt(ServerLevel level, String structure, BlockPos corner) {
        return wholeAt(level, structure, corner, Rotation.NONE);
    }

    /** {@link #wholeAt} for a piece laid turned: the sampled blocks are turned with it before they are looked for. */
    public static boolean wholeAt(ServerLevel level, String structure, BlockPos corner, Rotation rotation) {
        Identifier id = Identifier.tryParse(structure);
        if (id == null) return false;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return false;
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getZ() <= 0) return false;
        if (!level.hasChunkAt(corner) || !level.hasChunkAt(corner.offset(size.getX() - 1, 0, size.getZ() - 1))) {
            return false;
        }
        List<Sample> samples = samplesOf(level, id);
        if (samples.isEmpty()) return false;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int lift = -STANDING_BAND; lift <= STANDING_BAND; lift++) {
            if (wholeLayer(level, samples, corner, lift, rotation, cursor)) return true;
        }
        return false;
    }

    /** One layer: whether every one of the template's sampled blocks stands at the corner lifted this far. */
    private static boolean wholeLayer(ServerLevel level, List<Sample> samples, BlockPos corner, int lift,
                                      Rotation rotation, BlockPos.MutableBlockPos cursor) {
        int y = corner.getY() + lift;
        for (Sample sample : samples) {
            int[] at = turnedSample(rotation, sample.x(), sample.z());
            cursor.set(corner.getX() + at[0], y + sample.y(), corner.getZ() + at[1]);
            if (!BuiltInRegistries.BLOCK.getKey(level.getBlockState(cursor).getBlock()).toString()
                    .equals(sample.block())) {
                return false;
            }
        }
        return true;
    }

    /**
     * One layer of the band: whether a majority of the template's own blocks stand at the corner lifted this far, the
     * samples turned the way the piece was laid.
     */
    private static boolean layer(ServerLevel level, List<Sample> samples, BlockPos corner, int lift,
                                 Rotation rotation, BlockPos.MutableBlockPos cursor) {
        int found = 0;
        int y = corner.getY() + lift;
        for (Sample sample : samples) {
            int[] at = turnedSample(rotation, sample.x(), sample.z());
            cursor.set(corner.getX() + at[0], y + sample.y(), corner.getZ() + at[1]);
            BlockState state = level.getBlockState(cursor);
            if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(sample.block())) found++;
        }
        return found * 2 >= samples.size();
    }

    /**
     * Whether a building the record says is standing is still in the world.
     * <p>
     * A sample of the template's own blocks is compared with what is at those blocks now, and a majority is enough:
     * this answers whether a camp is there, not whether anybody has been inside it.
     * <p>
     * The sample is read from the template's file rather than from the loaded template. Vanilla's way of asking a
     * template for its blocks takes a block to filter by and caches the answer under that block, so asking for all of
     * them means handing it a null and crashing in its cache - which it did, in a player's tick. The file is the same
     * source the template came from, the corner is the one the site's centre was recorded from, and the comparison is
     * between block names, so nothing here depends on properties or on which palette variant was saved.
     * <p>
     * Nothing is decided from chunks that are not loaded - an answer of "gone" has to be an answer and not a guess -
     * and a file that will not read leaves the record trusted rather than crashing the player it was reading for.
     */
    private static boolean standingBlocks(ServerLevel level, Site site) {
        Identifier id = Identifier.tryParse(site.structure());
        if (id == null) return true;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return true;
        Vec3i size = template.getSize();
        BlockPos corner = site.centre().offset(-size.getX() / 2, 0, -size.getZ() / 2);
        if (!level.hasChunkAt(corner) || !level.hasChunkAt(corner.offset(size.getX() - 1, 0, size.getZ() - 1))) {
            return true;
        }
        // The same guard a placement asks, with the same band: a record can be a few blocks off the corner its build
        // was laid from, because the hands that seat a cut measure different ground. Unreadable samples still count as
        // standing - forgetting a build nobody can see is worse than trusting a record.
        if (samplesOf(level, id).isEmpty()) return true;
        return standsAt(level, site.structure(), corner);
    }

    /**
     * Where a template's own offset lands once the piece is turned about the block it is placed at, which is how
     * {@code Rotation} turns a block: the placement position is the pivot, so a quarter turn sends (x, z) to (-z, x).
     * <p>
     * A piece's own low corner therefore moves with the turn. {@link #placedAt} is the other reading, for a caller
     * that has a low corner and needs the block to place from.
     */
    public static int[] turnedSample(Rotation rotation, int x, int z) {
        return switch (rotation) {
            case NONE -> new int[]{x, z};
            case CLOCKWISE_90 -> new int[]{-z, x};
            case CLOCKWISE_180 -> new int[]{-x, -z};
            case COUNTERCLOCKWISE_90 -> new int[]{z, -x};
        };
    }

    private record Sample(int x, int y, int z, String block) {}

    /** A few of the template's blocks, read out of the file the template itself was loaded from. */
    private static List<Sample> samplesOf(ServerLevel level, Identifier id) {
        String key = id.toString();
        List<Sample> samples = SAMPLES.get(key);
        if (samples != null) return samples;
        samples = readSamples(level, id);
        SAMPLES.put(key, samples);
        return samples;
    }

    private static List<Sample> readSamples(ServerLevel level, Identifier id) {
        Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), "structure/" + id.getPath() + ".nbt");
        CompoundTag tag;
        try (InputStream stream = level.getServer().getResourceManager().getResourceOrThrow(file).open()) {
            tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
        } catch (IOException | RuntimeException unreadable) {
            LOGGER.warn("Could not read {} to check a building the world says is standing", file, unreadable);
            return List.of();
        }
        ListTag palette = tag.getList("palette").orElseGet(ListTag::new);
        ListTag blocks = tag.getList("blocks").orElseGet(ListTag::new);
        if (palette.isEmpty() || blocks.isEmpty()) return List.of();
        String[] names = new String[palette.size()];
        for (int index = 0; index < palette.size(); index++) {
            names[index] = palette.getCompoundOrEmpty(index).getStringOr("Name", "");
        }
        int stride = Math.max(1, blocks.size() / SAMPLE);
        List<Sample> samples = new ArrayList<>();
        for (int index = 0; index < blocks.size() && samples.size() < SAMPLE; index += stride) {
            CompoundTag block = blocks.getCompoundOrEmpty(index);
            int state = block.getIntOr("state", -1);
            if (state < 0 || state >= names.length) continue;
            String name = names[state];
            if (name.endsWith(":air") || name.endsWith("cave_air") || name.endsWith("void_air")) continue;
            ListTag pos = block.getList("pos").orElseGet(ListTag::new);
            if (pos.size() < 3) continue;
            samples.add(new Sample(pos.getIntOr(0, 0), pos.getIntOr(1, 0), pos.getIntOr(2, 0), name));
        }
        return samples;
    }

    /** One of a template's own blocks in full: where it sits from the corner, and the block the file says is there. */
    public record Cell(int x, int y, int z, String block) {}

    /** A build's own lowest door: the column it is in, and the course its sill sits on. */
    private record Door(int x, int z, int y) {}

    /** The doors already read out of files, by template, with a null for a file that draws none. */
    private static final Map<String, Door> OWN_DOORS = new HashMap<>();

    /**
     * The lowest door a build's own file draws, or null when it draws none.
     * <p>
     * A build with no {@code DOORWAYS} row has nothing that tells the seat where its way in is, so the low seat could
     * set its walls into the ground and bury the door. The template already says where it is. The lowest door course
     * is taken, and of those the one nearest the footprint's edge, so the ground measured under it is the ground
     * outside the wall rather than a floor inside it. Only the column and the course are read: nothing about the way
     * the build faces is inferred from a door, because a facing guessed wrong would put a stone through a wall.
     */
    @Nullable
    private static Door ownDoor(ServerLevel level, String structure) {
        if (structure == null || structure.isEmpty()) return null;
        if (OWN_DOORS.containsKey(structure)) return OWN_DOORS.get(structure);
        Identifier id = Identifier.tryParse(structure);
        StructureTemplate template = id == null ? null : level.getStructureManager().get(id).orElse(null);
        Door found = null;
        if (template != null) {
            Vec3i size = template.getSize();
            int best = Integer.MAX_VALUE;
            for (Cell cell : cellsOf(level, id)) {
                if (!cell.block().contains("door") || cell.block().contains("trapdoor")) continue;
                int edge = Math.min(Math.min(cell.x(), size.getX() - 1 - cell.x()),
                        Math.min(cell.z(), size.getZ() - 1 - cell.z()));
                int rank = cell.y() * 1_000 + edge;
                if (rank < best) {
                    best = rank;
                    found = new Door(cell.x(), cell.z(), cell.y());
                }
            }
        }
        OWN_DOORS.put(structure, found);
        return found;
    }

    /** The full block lists read out of template files, by template, so a file is read once and not once a block. */
    private static final Map<String, List<Cell>> CELLS = new HashMap<>();

    /**
     * Takes a template's own blocks out of the world where they still stand unchanged, from a course up.
     * <p>
     * The reading is block names, not the whole state: the question is whether the piece is still there, not whether a
     * stair has been turned or a door opened, so a build somebody has been living in comes up and a cell somebody has
     * filled with something else is left as they made it. That is what makes this safe to run on ground a player has
     * worked: only the piece's own blocks go.
     * <p>
     * The corner is the block the rotation turns about, as {@link #standsAt} reads it - the far corner for a piece laid
     * turned - and {@code floor} is the lowest course to touch, so a caller can leave a base course in the ground.
     *
     * @return how many blocks were taken out
     */
    public static int takeOut(ServerLevel level, String structure, BlockPos corner, Rotation rotation, int floor) {
        Identifier id = Identifier.tryParse(structure);
        if (id == null) return 0;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return 0;
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getZ() <= 0) return 0;
        if (!level.hasChunkAt(corner) || !level.hasChunkAt(corner.offset(size.getX() - 1, 0, size.getZ() - 1))) {
            return 0;
        }
        List<Cell> cells = cellsOf(level, id);
        if (cells.isEmpty()) return 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int removed = 0;
        for (Cell cell : cells) {
            int y = corner.getY() + cell.y();
            if (y < floor) continue;
            int[] at = turnedSample(rotation, cell.x(), cell.z());
            cursor.set(corner.getX() + at[0], y, corner.getZ() + at[1]);
            if (!BuiltInRegistries.BLOCK.getKey(level.getBlockState(cursor).getBlock()).toString()
                    .equals(cell.block())) continue;
            level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
            removed++;
        }
        return removed;
    }

    /** Every filled cell of a template, read out of the file it was loaded from, and kept once it has been read. */
    private static List<Cell> cellsOf(ServerLevel level, Identifier id) {
        String key = id.toString();
        List<Cell> cells = CELLS.get(key);
        if (cells != null) return cells;
        cells = readCells(level, id);
        CELLS.put(key, cells);
        return cells;
    }

    private static List<Cell> readCells(ServerLevel level, Identifier id) {
        Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), "structure/" + id.getPath() + ".nbt");
        CompoundTag tag;
        try (InputStream stream = level.getServer().getResourceManager().getResourceOrThrow(file).open()) {
            tag = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
        } catch (IOException | RuntimeException unreadable) {
            LOGGER.warn("Could not read {} to lift a building out of the world", file, unreadable);
            return List.of();
        }
        ListTag palette = tag.getList("palette").orElseGet(ListTag::new);
        ListTag blocks = tag.getList("blocks").orElseGet(ListTag::new);
        if (palette.isEmpty() || blocks.isEmpty()) return List.of();
        String[] names = new String[palette.size()];
        for (int index = 0; index < palette.size(); index++) {
            names[index] = palette.getCompoundOrEmpty(index).getStringOr("Name", "");
        }
        List<Cell> cells = new ArrayList<>(blocks.size());
        for (int index = 0; index < blocks.size(); index++) {
            CompoundTag block = blocks.getCompoundOrEmpty(index);
            int state = block.getIntOr("state", -1);
            if (state < 0 || state >= names.length) continue;
            String name = names[state];
            if (name.endsWith(":air") || name.endsWith("cave_air") || name.endsWith("void_air")) continue;
            ListTag pos = block.getList("pos").orElseGet(ListTag::new);
            if (pos.size() < 3) continue;
            cells.add(new Cell(pos.getIntOr(0, 0), pos.getIntOr(1, 0), pos.getIntOr(2, 0), name));
        }
        return cells;
    }

    /** Where this player's site is, or null when they have not been sent to one. */
    @Nullable
    public static Site siteOf(ServerPlayer player) {
        instance(player.level());
        return SITES.get(player.getUUID());
    }

    /** The country of the map a player's site stands in, or an empty string when none was named. */
    public static String countryOf(ServerPlayer player) {
        Site site = siteOf(player);
        return site == null ? "" : site.country();
    }

    /**
     * Where a building of the world's own is standing in this world, or null when it is not.
     * <p>
     * The campaign keeps its camps as named places as well as pinned ground, and a camp raised by both hands is a
     * camp in two places. This is how the campaign asks whether the world already has the building, and where,
     * rather than laying a second one at the place's own middle and standing its man at the copy.
     */
    @Nullable
    public static BlockPos raisedAt(ServerLevel level, String structure) {
        Site site = standing(level, structure);
        return site == null ? null : site.centre();
    }

    /**
     * Forgets that a build's road is down, so the next pass at it lays the road again.
     * <p>
     * A site notes its road as laid so the world does not grade the same country on every visit, and a road whose
     * route has since been given bends is a road that note is now wrong about. The pass still in hand for the build
     * is dropped with it, since nothing here is worth carrying to a walk that is about to be redone.
     */
    public static void forgetRoad(ServerLevel level, String structure) {
        boolean changed = false;
        for (Map.Entry<UUID, Site> row : SITES.entrySet()) {
            Site site = row.getValue();
            if (!site.road() || !site.structure().equals(structure)) continue;
            row.setValue(new Site(site.player(), site.dimension(), site.centre(), site.structure(), site.keeper(),
                    site.built(), site.found(), site.country(), false));
            changed = true;
        }
        RoadCommands.stop(structure);
        if (changed) instance(level).setDirty();
    }

    /** Whether the player is standing in the structure they were sent to find. */
    public static boolean reached(ServerPlayer player) {
        Site site = siteOf(player);
        if (site == null || !site.built()) return false;
        if (!player.level().dimension().equals(site.dimension())) return false;
        return away(player, site) <= foundReach(player.level(), site);
    }

    /**
     * Lays a build's road, once the build is standing.
     * <p>
     * A road is the map's own work rather than a page's: each build's two ends are a {@link Route} in {@link Roads},
     * and the pass that laid the valley's road is the one that lays these - the same search for a way round a hillside
     * rather than down it, and the same grade cut and filled into the ground, so no height is ever written down for a
     * road. The pass is planned the first time a player is near enough for the build's ground to be loaded, and stepped
     * a little on each approach after that, because a road four hundred blocks long is not one tick's work.
     */
    private static void road(ServerLevel level, Site site) {
        if (site.road()) return;
        UUID key = site.player();
        Vec3i size = footprint(level, site.structure());
        if (size == null) return;
        BlockPos corner = site.centre().offset(-size.getX() / 2, 0, -size.getZ() / 2);
        Route route = Roads.forGround(corner.getX(), corner.getZ(),
                corner.getX() + size.getX() - 1, corner.getZ() + size.getZ() - 1);
        // A build nobody has walked a road for gets none: a road laid to another build's numbers is worse than ground
        // with no way down it. Nothing is written down for that, so the day a route is walked the world can lay it.
        if (route == null) return;
        if (RoadCommands.down(level, route)) {
            // The road is down already, so the site's own record catches up without planning a second pass over it.
            SITES.put(key, SITES.getOrDefault(key, site).roaded());
            instance(level).setDirty();
            return;
        }
        // The road starts here as well as from any chunk it passes through, and both ask for the same pass, so a
        // build whose chunk loads first begins its road and a road met in the open begins on ground alone.
        RoadCommands.pass(level, route, corner.getX() + size.getX() / 2, corner.getZ() + size.getZ() / 2);
    }
    /**
     * Plants the chapter's own buildings, and stands them as players come near.
     * <p>
     * A building the world raises is not one player's: it stands where the scout pinned it, and every player finds
     * the same camp there. So it is held under a key of its own rather than under anybody's id, and a page that later
     * names it is pointed at the ground already standing instead of pitching a second copy - {@link #plan} asks
     * {@link #standing} before it surveys, and this is what makes that answer findable.
     * <p>
     * The planting is a pin lookup and a template's own size; nothing is built until a player is within
     * {@link #BUILD_REACH} of it, because a chunk nobody is looking at is a chunk the game will not load, and a block
     * written into an unloaded chunk is quietly dropped. That is the rule a page's own site is held to as well, and it
     * is why a regenerated world fills in as its chapter is walked rather than all at once.
     */
    private static void scenery(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!TolkienDimensions.ARDA.equals(level.dimension())) return;
        if (!BUILDS) return;
        curtain(level, player);
        contours(level, player);
        rings(level, player);
        // Urugarth's streets were accepted as they stood, so its table is not graded: it keeps the level it had.
        // Himbar's table asks for the grade, because its roads came out two courses over the flat.
        lots(level, player, CarnUrugarth.LOTS, false);
        lots(level, player, CarnHimbar.LOTS, true);
        // Gath Wor's table is the dense plan of 16 December 2026: its roads are graded onto the flat's own course
        // too, and the hold mouth and the wall gate stand on the shelf's 136.
        lots(level, player, CarnGathwor.LOTS, true);
        // Balchorth's table is the owner's finished layout: its walls, stairs and streets on the mound carry their
        // own courses and every other piece stands on its ground. It replaces the old terrace list, which the
        // hand box kept from standing: the new wall plan draws round a wider mound than the five fronts did.
        balchorth(level, player);
        // The castle shelf's finished plan: the owner's 240-piece layered layout, raised the same way Balchorth is,
        // on the shelf ground with its sunken square cut to 146 and its bridge, gates and stairs at their own courses.
        castle(level, player);
        plots(level, player);
        for (Scenery raised : sceneryFor(level)) {
            String structure = raised.structure();
            Site standing = standing(level, structure);
            if (standing != null) {
                if (away(player, standing) > BUILD_REACH) continue;
                // A record is not judged from ground the game has not loaded: the answer would read as "still standing"
                // for a build whose far corner is still in the fog, and the once-a-session check would be spent on that
                // non-answer. View distance is raised a tick or two after a login, so this is the look that used to be
                // lost - a player who logged in over Carn Dum's castle stood in a footprint whose far corner was not
                // loaded yet, and nothing was raised for the rest of the session.
                if (!footprintLoaded(level, standing)) continue;
                // The record is not the ground. A world whose chunks were regenerated or rolled back - a save copied
                // without its region files is how this was found - keeps a site saying the camp stands and loses the
                // camp. The template's own blocks are compared against the ground once a session, and a building that
                // is mostly gone is forgotten and raised again from the pin.
                if (!CHECKED.add(structure) || standingBlocks(level, standing)) {
                    // What a build carries besides its walls: the man at the fire, the animal at the ruin, the stone
                    // and the way down to it. Each of the three refuses to be placed twice, so asking on every
                    // approach cannot multiply them. Asking has to happen here, on the path a standing build takes -
                    // this used to continue past it, and a site is standing from the moment it is raised, so every
                    // camp in the world stood with no keeper, no stone and no road ever laid from its door.
                    dress(level, standing, player);
                    road(level, standing);
                    continue;
                }
                LOGGER.info("{} is recorded as standing at {} and is not there - raising it again", structure,
                        standing.centre());
                SITES.remove(standing.player());
                instance(level).setDirty();
            }
            UUID key = sceneryId(structure);
            Site site = SITES.get(key);
            // A pin outranks a spot already written down. A building planted before its pin was walked is holding the
            // drawing's guess, and a scout who re-pins it expects the world to raise it at the pin - the rule a page's
            // own landmark already follows. Only ground that is not built yet is re-seated: a camp already standing
            // stays where it stands rather than being doubled at the new pin.
            if (site != null && !site.built() && level.dimension().equals(site.dimension())) {
                BlockPos middle = pinnedMiddle(level, structure);
                if (middle != null
                        && (site.centre().getX() != middle.getX() || site.centre().getZ() != middle.getZ())) {
                    SITES.remove(key);
                    site = null;
                    instance(level).setDirty();
                }
            }
            if (site == null || !level.dimension().equals(site.dimension())) {
                ArdaSurvey.Ground ground = survey(level, player, structure);
                if (ground == null) continue;
                site = new Site(key, level.dimension(), ground.centre(), structure, raised.keeper(), false,
                        false, ground.country().name(), false);
                SITES.put(key, site);
                instance(level).setDirty();
            }
            if (away(player, site) > BUILD_REACH) continue;
            // A building raised before the man, the animal or the stone existed keeps its walls and nothing else:
            // the site is recorded as built, so the laying never runs again. Asking again on every approach is
            // cheap and each of the three refuses to be placed twice, which is what lets an old world catch up.
            if (site.built()) {
                dress(level, site, player);
                road(level, site);
            } else build(level, site, player);
        }
        for (Stand stand : STANDING) {
            if (STOOD.contains(stand.pin())) continue;
            BlockPos pinned = Pins.at(level, stand.pin());
            if (pinned == null || away(player, pinned) > BUILD_REACH) continue;
            if (!level.hasChunkAt(pinned)) continue;
            STOOD.add(stand.pin());
            // The marker is where the stone goes, and the stone replaces it; a pin that is air over solid ground is
            // the stone's own block too, and the column's surface is the answer for a pin that names the ground
            // under it.
            BlockPos spot = stoneSeat(level, pinned);
            Stones.stone(level, spot, stand.name(), player);
        }
    }

    /** The key the world's own site for a building is held under, apart from every player's. */
    private static UUID sceneryId(String structure) {
        return UUID.nameUUIDFromBytes(("scenery:" + structure).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Every building this world raises: the chapter's own list, and every structure a pin names.
     * <p>
     * Scouting is what makes a world the world the notes describe, so a pin is the whole of adding a building - a
     * scout who walks a hillside and writes the numbers down expects the next world to have the thing standing on it,
     * whether or not anybody has taken a page to it. The chapter's own list keeps the only thing a pin cannot say:
     * what stands at a building when it is raised, the man at a camp and the animal at the ruin.
     * <p>
     * A pin that names a role rather than a building - a keeper's spot, a body's, a road's end - is not raised, and
     * neither is a place's name: a pin with no path in it names ground to announce, not a template to build.
     */
    private static List<Scenery> sceneryFor(Level level) {
        List<Scenery> all = new ArrayList<>(SCENERY);
        Set<String> known = new HashSet<>();
        for (Scenery raised : SCENERY) known.add(raised.structure());
        for (String structure : pinnedStructures(level)) {
            if (known.add(structure)) all.add(new Scenery(structure, Body.NONE));
        }
        // The ground the owner is laying by hand raises nothing but the castle: a pinned piece inside the box is left out
        // of the list whole - not laid, not dressed, not recorded - and the castle stays as the reference it is.
        all.removeIf(raised -> !CARN_DUM_CASTLE.equals(raised.structure()) && byHand(level, raised.structure()));
        return all;
    }

    /**
     * The pins that name a building to raise, from the pack's own table and from this world's: one path a piece.
     * <p>
     * A key can hold a pin and lines, and both ways of laying the same piece were walked: the pinned path raised the
     * pin, and the curtain walked the lines, so a pin standing on its own line was stonework laid twice by two paths. A
     * key whose pin one of its lines already walks is left to the curtain here, which lays it on the ground it stands on
     * and turned the way its side runs. A pin that stands off its lines - Urugarth's front run and its corner - is
     * raised from its pin as it always was.
     */
    private static Set<String> pinnedStructures(Level level) {
        Set<String> structures = new LinkedHashSet<>();
        for (String key : Pins.sourceKeys()) {
            if (isStructure(key) && !walked(level, key)) structures.add(key);
        }
        for (Pins.Pin pin : Pins.pinned(level)) {
            if (isStructure(pin.key()) && !walked(level, pin.key())) structures.add(pin.key());
        }
        return structures;
    }

    /**
     * Whether a key's own lines already stand a piece on its pin, so the curtain lays it and the pinned path must not.
     * <p>
     * The block is what is compared, as the laying compares a piece by where it stands, and the pin's height is that
     * scout's note rather than the ground: a line's spot takes the ground under it and the pin's y is not a measure.
     */
    private static boolean walked(Level level, String key) {
        List<Pins.Line> lines = Pins.lines().get(key);
        if (lines == null) return false;
        BlockPos pin = Pins.at(level, key);
        if (pin == null) return false;
        for (Pins.Line line : lines) {
            for (BlockPos along : line.walked()) {
                if (along.getX() == pin.getX() && along.getZ() == pin.getZ()) return true;
            }
        }
        return false;
    }

    /** Whether a pin's key is a template to build, as against a name to announce or a role at a build. */
    private static boolean isStructure(String key) {
        if (!key.contains("/")) return false;
        for (String role : List.of(KEEPER_PIN, BODY_PIN, STONE_PIN, ".end", ".road")) {
            if (key.endsWith(role)) return false;
        }
        return true;
    }

    /**
     * Looks at where the player is, builds their site once they are close enough for the chunk to be
     * loaded, and tells them when they have walked into it. Called from the same clock that names the
     * ground they are walking over.
     */
    public static void tick(ServerPlayer player) {
        // The chapter's own buildings are not a page's to raise: they are planted and stood before anybody is
        // sent to them, so a world is the world the notes describe rather than empty hills until a page names
        // something.
        scenery(player);
        Site site = siteOf(player);
        if (site == null) return;
        if (!player.level().dimension().equals(site.dimension())) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!site.built()) {
            // The same rule as {@link #plan}'s, asked on every look: a world that wrote the site down before the pin
            // existed carries the guess in its own file, and re-taking the page is not something a player should have
            // to know to do. Read from the pin, the gate that waits for the player is the gate at the camp.
            BlockPos middle = pinnedMiddle(level, site.structure());
            if (middle != null && (site.centre().getX() != middle.getX()
                    || site.centre().getZ() != middle.getZ())) {
                site = new Site(site.player(), site.dimension(), middle, site.structure(), site.keeper(),
                        false, site.found(), site.country(), site.road());
                SITES.put(player.getUUID(), site);
                instance(level).setDirty();
            }
        }
        if (!site.built()) {
            // A building another hand laid is the ground the page means. The hold is raised by the world at its
            // own plan rather than by a page's build pass, so the walk waited on a footprint no approach ever
            // loads: a player standing at Gundabad's gate was told nothing. Seated on the world's own record,
            // the page's walk settles at the door the player walks up to.
            Site standing = standing(level, site.structure());
            if (standing != null) {
                site = new Site(site.player(), site.dimension(), standing.centre(), site.structure(),
                        site.keeper(), true, site.found(), site.country(), site.road());
                SITES.put(player.getUUID(), site);
                instance(level).setDirty();
            }
        }
        double away = away(player, site);
        if (!site.built()) {
            if (away <= BUILD_REACH) build(level, site, player);
            return;
        }
        if (site.found() || away > foundReach(level, site)) return;
        SITES.put(player.getUUID(), site.markedFound());
        instance(level).setDirty();
        player.sendSystemMessage(keeperNearby(player, site)
                ? Component.translatable("quest.tolkienmobs.site.keeper", keeperName(player))
                        .withStyle(ChatFormatting.GOLD)
                : Component.translatable("quest.tolkienmobs.site.found").withStyle(ChatFormatting.GOLD));
    }

    /**
     * The ground the map can offer this structure near the player, or null when the level is not
     * Arda's or the template is not in the pack, which is what falls back to the older pick.
     */
    @Nullable
    private static ArdaSurvey.Ground survey(ServerLevel level, ServerPlayer player, String structure) {
        Vec3i size = footprint(level, structure);
        if (size == null) return null;
        // A building scouted on real ground stands where the scout stood. The spot is written down as
        // given and the survey is skipped, since its whole job was to guess the ground a scout has
        // since looked at; the laying still measures the footprint and seats it, so the building is
        // not dropped onto a slope the drawing never knew about.
        BlockPos scouted = Pins.at(level, structure);
        if (scouted != null) {
            // A pin names the corner the build is laid from; a site's centre is the middle of the ground that
            // laying will take, which is what the drawing's own answer already is and what every reader of a site
            // assumes. Stored as the corner, the reach a build arms itself from was measured to its own corner:
            // Weathertop is 121 across, so its middle stood 85 blocks from the trigger and walking up to the hill
            // raised nothing.
            return new ArdaSurvey.Ground(ArdaMap.sample(scouted.getX(), scouted.getZ()).country(),
                    centreAt(structure, scouted, size));
        }
        // A landmark is looked for from the middle of the country the books give it, so the hilltop
        // stands in the heart of Eriador whether the page was taken in the Shire, in Bree or at the
        // herald's own bench. Everything else is looked for around the player - but never at their
        // feet, since the search begins in the cell they are standing in.
        ArdaMap.Country home = CANON.get(structure);
        if (home == null) {
            return ArdaSurvey.find(level, player.blockPosition(), countries(level, structure),
                    size.getX(), size.getZ(), structure.hashCode(), SITE_AWAY, 0);
        }
        int[] cell = CANON_CELL.get(structure);
        if (cell != null) {
            ArdaSurvey.Ground pinned = ArdaSurvey.find(level, ArdaMap.centreOf(cell[0], cell[1]),
                    home::equals, size.getX(), size.getZ(), structure.hashCode(), 0, ArdaMap.CELL / 2);
            if (pinned != null) return pinned;
        }
        BlockPos from = ArdaMap.anchor(home);
        // The landmark's own country first, so it stands in the country the books give it. A country
        // that will not take a building this size anywhere near its middle is asked again with no
        // opinion about which country it is - the drift stays inside the same two cells either way, so
        // the answer is still the right part of the map.
        ArdaSurvey.Ground ground = ArdaSurvey.find(level, from, home::equals,
                size.getX(), size.getZ(), structure.hashCode(), 0, CANON_REACH);
        return ground != null ? ground : ArdaSurvey.find(level, from, ArdaMap.Country::land,
                size.getX(), size.getZ(), structure.hashCode(), 0, CANON_REACH);
    }

    /**
     * The middle the pin for a structure names, or null when nothing is pinned there.
     * <p>
     * The three places that ask whether a site is already seated where its pin says - a page taken, the
     * world's own site met on approach, and a site written down before the pin existed, asked on every look
     * - all read the answer from here, so what a pin means is stated once rather than three times.
     */
    @Nullable
    private static BlockPos pinnedMiddle(ServerLevel level, String structure) {
        BlockPos pinned = Pins.at(level, structure);
        if (pinned == null) return null;
        Vec3i size = footprint(level, structure);
        return size == null ? pinned : centreAt(structure, pinned, size);
    }

    /**
     * The middle of the ground a pin names, which is where a site's centre sits.
     * <p>
     * A pin is the corner a build is laid from - its north-west one, or its front's south-west for a piece that is
     * laid back from the face a builder stood at - and a site's centre is the middle of the footprint that corner
     * opens onto. Half a footprint is a long way on a hilltop: kept apart, the build armed itself from a block 85
     * blocks off its own middle.
     */
    private static BlockPos centreAt(String structure, BlockPos pinned, Vec3i size) {
        BlockPos corner = FRONT_CORNER.contains(structure)
                ? pinned.offset(0, FRONT_DROP, -(size.getZ() - 1))
                : pinned;
        return corner.offset(size.getX() / 2, 0, size.getZ() / 2);
    }

    /**
     * How a template is laid: plainly, or with the file's own air passed over.
     * <p>
     * A template's air is placed like any other block, which is what a build wants - a doorway has to be clear, and
     * a courtyard has to be one. Old Man Willow is the build that does not: it is a tree on the Withywindle's own
     * bank, cut with the air between its branches, and the wood round it is meant to crowd it. Laid plainly, that air
     * took the wood off the trunk and left the tree standing in a hole of its own making. With
     * {@link BlockIgnoreProcessor#STRUCTURE_AND_AIR} the file's air and structure blocks are passed over, so the
     * crowns and trunks the country has grown between its branches stay exactly where they are, and only the tree
     * itself goes down. It is left at that - {@link #SELF_DRESSED} keeps the plinth, the ring and the stone off it.
     */
    private static StructurePlaceSettings laying(String structure) {
        StructurePlaceSettings settings = new StructurePlaceSettings();
        if (OLD_MAN_WILLOW.equals(structure)) settings.addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR);
        return settings;
    }

    /** A template's own size, or null when there is no such template to build. */
    @Nullable
    private static Vec3i footprint(ServerLevel level, String structure) {
        Identifier id = Identifier.tryParse(structure);
        if (id == null) return null;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return null;
        Vec3i size = template.getSize();
        return size.getX() <= 0 || size.getZ() <= 0 ? null : size;
    }

    /**
     * The countries a structure may stand in, read from the structure's own biome list rather than
     * written down again here: a page naming a third structure gets its answer without anybody
     * editing this, and the tent and the castle cannot drift from the data they were registered with.
     */
    private static Predicate<ArdaMap.Country> countries(ServerLevel level, String structure) {
        Identifier id = Identifier.tryParse(structure);
        if (id == null) return ArdaMap.Country::land;
        Set<ResourceKey<Biome>> allowed = level.registryAccess()
                .lookupOrThrow(Registries.STRUCTURE)
                .get(ResourceKey.create(Registries.STRUCTURE, id))
                .map(holder -> holder.value().biomes().stream()
                        .map(biome -> biome.unwrapKey().orElse(null))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
        if (allowed.isEmpty()) return ArdaMap.Country::land;
        return country -> allowed.contains(country.biome());
    }

    /**
     * Builds it: the template on tested ground, and the body at it if the site asked for one. A template
     * that is not in the pack, or a footprint that no ground nearby will take, leaves the site unbuilt
     * rather than half-built, so the next look can try again.
     */
    private static void build(ServerLevel level, Site site, ServerPlayer player) {
        Identifier id = Identifier.tryParse(site.structure());
        if (id == null) return;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return;
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getZ() <= 0) return;
        boolean selfDressed = SELF_DRESSED.contains(site.structure());
        // Everything the building stands over has to be loaded, not just the chunk at its middle:
        // a block written into an unloaded chunk is quietly dropped, and half a castle is worse than
        // none. The tent fit in one chunk and never needed to ask; a hilltop a hundred blocks across
        // does, and waits at the site until the player is close enough for all of it.
        // The corner it is laid from, before anything is measured: a pin names it, and a build with no pin is
        // centred on the spot the drawing guessed at. Checked at the footprint's own two opposite corners - the pair
        // furthest apart is the furthest anything can be - because a box around the centre is not the footprint of a
        // build laid from its corner, and the blocks written past its far edge would be dropped without a word.
        BlockPos pinned = Pins.at(level, site.structure());
        // A front-cornered build is laid back from the pin by its own depth, so the face the builder stood at is the
        // face that lands on the pin. Everything else hangs off its north-west corner, the way it always has.
        BlockPos spot = pinned == null ? null
                : FRONT_CORNER.contains(site.structure())
                        ? pinned.offset(0, FRONT_DROP, -(size.getZ() - 1))
                        : pinned;
        BlockPos anchor = spot != null ? spot : site.centre().offset(-size.getX() / 2, 0, -size.getZ() / 2);
        // The castle's mound reaches past its own footprint, so the ground the ring stands on has to be loaded too: a
        // block written into an unloaded chunk is dropped, and a ring with a bite out of it is worse than a wait.
        int margin = CARN_DUM_CASTLE.equals(site.structure()) ? CARN_MOUND_REACH : 0;
        BlockPos low = anchor.offset(-margin, 0, -margin);
        int wide = size.getX() + margin * 2;
        int deep = size.getZ() + margin * 2;
        if (!chunksLoaded(level, low, wide, deep)) {
            // A pinned build goes down whole as soon as a player reaches its edge, and a long one can be wider than
            // the view that brought them: the Moria exit runs 378 blocks east from the Dimrill landing (24 chunks),
            // so its far end is never loaded while the player stands at its doorway (view distance 12), and it waited
            // for a look that could never come. Open the footprint's own chunks first, as a cut or a hold does, so no
            // part of the build is dropped. An unpinned page site still waits for its loaded view.
            if (pinned == null) return;
            openChunks(level, low, wide, deep);
        }
        Seat seat = seatFor(level, site.structure(), size);
        // A pinned building stands at its pin, and nowhere else. The corner the pin names is the corner the
        // template is laid from, so the door the road leaves by and the pin a scout walked are the same block; the
        // search used to move a camp up to eight rings away from it and put the camp and its road in two places.
        // A pin is measured, not trusted blindly - the seat still reads the ground under the footprint and sinks the
        // build into it - but a pin whose own ground will not take the footprint is a pin to walk again, not a spot
        // to drift away from: nothing is built, and the log says so. Only a building with no pin is searched for,
        // which is a building the drawing guessed at and no scout has stood on.
        Plane found;
        if (pinned != null) {
            // A building on this list is put where its pin is and nowhere else, with no question asked of the ground
            // under it: the corner is the pin, the height is the pin's own, and the hill is whatever the hill is.
            found = ON_THE_PIN.contains(site.structure())
                    ? new Plane(spot, 0)
                    : plane(level, spot, size.getX(), size.getZ(), bedFor(site.structure(), size.getY()), seat,
                            ownDoor(level, site.structure()));
            if (found == null) {
                if (UNBUILDABLE.add(site.player())) {
                    LOGGER.info("The pin at {} will not take {} - re-pin it rather than move the build ({})",
                            pinned, site.structure(),
                            refusal(level, pinned, size.getX(), size.getZ(), seat));
                }
                return;
            }
        } else {
            found = locate(level, site.centre(), size.getX(), size.getZ(),
                    bedFor(site.structure(), size.getY()), seat, ownDoor(level, site.structure()));
        }
        if (found == null) {
            // Ground the drawing would take and the world would not: worth saying, because the
            // player standing on the spot sees only that nothing happened. Once per site, since
            // this is retried on the clock the player is measured on.
            if (UNBUILDABLE.add(site.player())) {
                LOGGER.info("No ground within {} blocks of {} would take {}", SEARCH_REACH,
                        site.centre(), site.structure());
            }
            return;
        }
        UNBUILDABLE.remove(site.player());
        BlockPos corner = found.corner();
        // The wood's two stand under their pins rather than on the seat's measurement, which read a bank and a hanging
        // bug as the floor under them: the house's base course is two below the block the owner stood in, the willow's
        // five. See BELOW_PIN.
        Integer below = BELOW_PIN.get(site.structure());
        if (below != null && pinned != null) {
            corner = new BlockPos(corner.getX(), pinned.getY() - below, corner.getZ());
        }
        // The record goes down before the laying does. A building is seated on the highest ground under its footprint,
        // and once its walls are standing that ground is its own roof: a site left unwritten because the man, the
        // animal or the stone failed after the walls went down was built again on the next look, and the copy was
        // seated on the copy - one camp stacked on the last until the world's ceiling. Record, then the walls, then
        // what stands at them.
        SITES.put(site.player(), site.builtAt(corner.offset(size.getX() / 2, 0, size.getZ() / 2)));
        instance(level).setDirty();
        // And a building already standing there is not laid again, whatever the seating arithmetic said: a copy on its
        // own roof is the one shape no caller should be able to make.
        if (!standsAt(level, site.structure(), corner)) {
            // A building on a bank wants a bank under it, so the fill reaches as far down as the ground
            // it was lifted off actually fell away, up to a limit that keeps a butte from a plinth.
            if (!selfDressed) {
                underpin(level, corner, size.getX(), size.getZ(),
                        Math.min(UNDERPIN_MAX, Math.max(UNDERPIN_DEPTH, found.relief() + 2)), true);
            } else if (CARN_DUM_CASTLE.equals(site.structure())) {
                // The town is set into rock and carries its own ground, so nothing fills under it - and where the plain
                // falls away under its footprint its base course stands over air. The mound is that fill.
                mound(level, corner, size);
            }
            template.placeInWorld(level, corner, corner, laying(site.structure()), level.getRandom(), 2);
            // The ground it was laid into is carried to its own roofline, the way the valley's is dressed to the cut's:
            // without this a build seated in a bank kept the bank standing over it, which is a camp nobody can find.
            if (selfDressed) {
                // The build keeps the hill it was cut into; a mouth buried by that hill is a camp nobody can reach, so
                // the ground is cleared out of the doorway rather than off the whole shell. The High Fells' file
                // carries no air either, so its rooms, shaft and doorway are cleared of the rock that held them.
                if (HIGH_FELLS.equals(site.structure())) {
                    openHighFells(level, corner);
                    MOUTH_OPENED.add(site.structure());
                } else {
                    clearMouth(level, corner, seat);
                }
            } else {
                sweep(level, corner, size, site.structure(), true);
            }
        }
        // The chest is coded whether the camp was laid by this look or was already standing: a camp from before the
        // code existed still has to open to the key the page hands out.
        if (SHELTER_CAMP.equals(site.structure())) codeCampChest(level, corner, size);
        // The Moria east gate's Watchers: a row of watching-stones across the shelf, raised with the gate.
        if (MORIA_EAST_GATE.equals(site.structure())) eastWatchers(level, corner);
        // A build that brought its own dressing is finished here: the template is the whole of what it is meant to be,
        // so there is nothing to stand at it and no stone to put down by it.
        if (selfDressed) return;
        // What the place carries once it stands: the man at a camp, the animal the rider came off at the ruin,
        // and the stone every building has so the travel list can bring a player back to it.
        Body body = site.keeper() ? Body.KEEPER : bodyFor(site.structure());
        if (body == Body.KEEPER) standKeeper(level, corner, size, seat, site.structure());
        if (body == Body.STEED) standSteed(level, corner, size, seat, site.structure());
        stoneAt(level, corner, size, seat, site.structure(), player);
        people(level, corner, size, site.structure());
    }

    /**
     * One column of a template, moved by the way the piece is turned: a quarter turn clockwise sends (x, z) to
     * (deep - 1 - z, x), and the other two follow from that.
     */
    private static int[] turnedOffset(int x, int z, int wide, int deep, Rotation turn) {
        return switch (turn) {
            case CLOCKWISE_90 -> new int[]{deep - 1 - z, x};
            case CLOCKWISE_180 -> new int[]{wide - 1 - x, deep - 1 - z};
            case COUNTERCLOCKWISE_90 -> new int[]{z, wide - 1 - x};
            default -> new int[]{x, z};
        };
    }

    /** A piece's footprint after a turn: a quarter turn swaps its x and its z. */
    private static Vec3i turned(Vec3i size, Rotation turn) {
        return turn == Rotation.CLOCKWISE_90 || turn == Rotation.COUNTERCLOCKWISE_90
                ? new Vec3i(size.getZ(), size.getY(), size.getX()) : size;
    }

    /**
     * The block a turned piece is placed from so that its box's own low corner lands on {@code corner}.
     * <p>
     * Vanilla turns a template about the block it is placed at and carries the box back from there - a piece laid half
     * round reaches fifteen blocks west and north of that block, one laid a quarter turn clockwise fifteen west - so
     * the reach its turn carries across has to be put back before the placing.
     */
    private static BlockPos placedAt(BlockPos corner, Vec3i size, Rotation turn) {
        return switch (turn) {
            case CLOCKWISE_90 -> corner.offset(size.getZ() - 1, 0, 0);
            case CLOCKWISE_180 -> corner.offset(size.getX() - 1, 0, size.getZ() - 1);
            case COUNTERCLOCKWISE_90 -> corner.offset(0, 0, size.getX() - 1);
            default -> corner;
        };
    }

    /**
     * Lays the spots a key's lines stand at: a curtain wall's runs and corners, each on the ground under its own
     * footprint and its side's own stepped line, turned the way its side runs.
     * <p>
     * The corners come from the lines in {@link Pins#lines}, which walk a side at a stride rather than listing every
     * run, and the heights come from the world, which reads the highest ground under each piece. The two are then
     * brought into one line a side by {@link Pins#stepped}: a run may stand two courses over or under the run beside
     * it and no more, and what the step lifts is filled under it by the bed.
     * <p>
     * The single pin keeps its own path - {@link #scenery} raises a key from {@link Pins#at} - unless one of the key's
     * lines walks the pin's own block, and then this pass lays it and the pinned path leaves it alone: one path a
     * piece. A quarter-turned piece is measured by its turned footprint, so its own x and z swap, and it is looked for
     * turned as well, which is what keeps a run from being laid twice on the next approach.
     * <p>
     * A plain run and a bastion are also draped, on the owner's ask of 10 December 2026: the piece stands on its own
     * highest column, and every column of it is then dropped to the ground under that column, so the wall follows the
     * contour of the hill and its top with it rather than stepping once a run. A gate is never draped, and a run with a
     * column that would drop more than {@link #DRAPE_LIMIT} courses is left as the stepped line lays it.
     */
    private static void curtain(ServerLevel level, ServerPlayer player) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // Each wall's pieces, kept for the one toe laid round the whole of it once every piece is standing.
        Map<String, List<Foot>> feet = new HashMap<>();
        for (Map.Entry<String, List<Pins.Line>> row : cornerLast()) {
            String structure = row.getKey();
            for (Map.Entry<String, List<Pins.Spot>> wall : spots(level, row, cursor).entrySet()) {
                for (Pins.Spot spot : Pins.stepped(wall.getValue())) {
                    BlockPos corner = spot.pos();
                    // Angmar's layout is the owner's: no run, corner or gate is walked and stood inside the box.
                    if (byHand(corner.getX(), corner.getZ())) continue;
                    Piece piece = measure(level, structure, spot.turn());
                    if (piece == null) continue;
                    if (!within(player, corner, piece.size())) continue;
                    // A build that knows which of its gaps is the way in is seated by that door, the way the pinned
                    // path seats it, so a hold mouth's gate lands on the ground outside it whichever way it is turned. A
                    // run has no door, so a curtain piece keeps the height the table gives it.
                    Seat seat = seatFor(level, structure, piece.size());
                    BlockPos at = corner;
                    if (seat.doorway()) {
                        Plane seated = plane(level, corner, piece.size().getX(), piece.size().getZ(),
                                bedFor(structure, piece.size().getY()), seat, spot.turn(), ownDoor(level, structure));
                        if (seated == null) continue;
                        at = seated.corner();
                    }
                    // A plain run and a bastion are draped: the piece stands on its own highest column, and every
                    // column of it is then dropped to the ground under that column, so the wall follows the hill and its
                    // top with it rather than stepping once a run. A run that would drop a column deeper than the limit
                    // is left as the stepped line lays it.
                    int[] grounds = null;
                    if (DRAPED.contains(structure) && !seat.doorway()) {
                        grounds = columnGrounds(level, corner, piece.size(), ownBlocks(level, structure), cursor);
                        Integer highest = drapeSeat(grounds);
                        if (highest == null) {
                            grounds = null;
                        } else {
                            at = new BlockPos(at.getX(), highest, at.getZ());
                        }
                    }
                    // A build that brought its own dressing is not swept, here or on the pinned path: the hill over a
                    // hold mouth is the drawing's, and scraping it off the face would cut a shelf where the slope should
                    // be.
                    lay(level, structure, piece, at, spot.turn(), grounds == null ? UNDERPIN_DEPTH : 0,
                            !SELF_DRESSED.contains(structure), grounds);
                    // A wall's toe is laid once round the wall and not around each of its runs: the run's own box is
                    // kept here and handed to {@link #toe} with the rest of its wall.
                    if (TOE_WHOLE.contains(structure)) {
                        feet.computeIfAbsent(wall.getKey(), name -> new ArrayList<>())
                                .add(Foot.of(at, piece.size()));
                    }
                }
            }
        }
        for (Map.Entry<String, List<Foot>> wall : feet.entrySet()) toe(level, cursor, wall.getKey(), wall.getValue());
    }

    /**
     * The spots a key's lines stand at, each on the highest ground under its own turned footprint, kept by the wall it
     * belongs to.
     * <p>
     * The line says where a run goes and the world says how high it stands, so a wall cannot carry a height the ground
     * has moved out from under. The piece's own blocks are read past, as a plot's are, so a wall that already stands is
     * not measured on its own crenellations on the next approach. The spots come back by wall so that each wall's foot
     * is stepped as one, and a side of one wall is never smoothed into a side of the other.
     */
    private static Map<String, List<Pins.Spot>> spots(ServerLevel level, Map.Entry<String, List<Pins.Line>> row,
                                                      BlockPos.MutableBlockPos cursor) {
        String structure = row.getKey();
        Set<String> own = ownBlocks(level, structure);
        Map<String, List<Pins.Spot>> walls = new HashMap<>();
        for (Pins.Line line : row.getValue()) {
            Piece piece = measure(level, structure, line.turn());
            if (piece == null) return Map.of();
            List<Pins.Spot> spots = walls.computeIfAbsent(line.wall(), wall -> new ArrayList<>());
            for (BlockPos along : line.walked()) {
                // A spot is measured once a session: a wall that already stands is not ground-scanned again on every
                // pass, in the way the laying remembers what it has laid.
                String key = spotKey(structure, along, line.turn());
                Pins.Spot held = WALKED.get(key);
                if (held != null) {
                    spots.add(held);
                    continue;
                }
                int[] span = groundSpan(level, along.getX(), along.getZ(), piece.size(), own, cursor);
                if (span == null) continue;
                Pins.Spot spot = new Pins.Spot(new BlockPos(along.getX(), span[1], along.getZ()), line.turn());
                WALKED.put(key, spot);
                spots.add(spot);
            }
        }
        return walls;
    }

    /** The key one walked spot is held under this session: what it is, the plan corner it stands on, and its turn. */
    private static String spotKey(String structure, BlockPos along, Rotation turn) {
        return structure + "@" + along.getX() + "," + along.getZ() + ":" + turn;
    }

    /**
     * Steps a whole wall's foot down into the country, once round the wall and not once round each of its runs.
     * <p>
     * The toe under one piece is laid from that piece's own box, and the runs of a wall stand twelve apart with
     * eighteen of stone: every joint had two edges of its own, so the foot came out with a lip at each run's end and a
     * dip between the two. The wall's toe is laid from the box its pieces cover instead - {@link #TOE_REACH} rings round
     * it, each a course lower than the piece beside it and no deeper than {@link #TOE_DEPTH} - so the foot is one line of
     * steps round the whole wall.
     * <p>
     * The ring's course is the piece's own and not one height for the wall: a curtain steps with the ground, so its toe
     * steps with it. A ring column that no piece of the wall reaches is left as the country has it.
     */
    private static void toe(ServerLevel level, BlockPos.MutableBlockPos cursor, String wall, List<Foot> feet) {
        if (feet.isEmpty()) return;
        int west = Integer.MAX_VALUE;
        int north = Integer.MAX_VALUE;
        int east = Integer.MIN_VALUE;
        int south = Integer.MIN_VALUE;
        for (Foot foot : feet) {
            west = Math.min(west, foot.west());
            north = Math.min(north, foot.north());
            east = Math.max(east, foot.east());
            south = Math.max(south, foot.south());
        }
        // One toe a wall a session, so a wall that already stands is not stepped again on every pass.
        if (!TOED.add(level.dimension() + "@" + wall + "@" + west + "," + north + "," + east + "," + south)) return;
        for (int ring = 1; ring <= TOE_REACH; ring++) {
            for (int x = west - ring; x <= east + ring; x++) {
                for (int z = north - ring; z <= south + ring; z++) {
                    // The rings inside this one are under the pieces or already laid, so only this ring's border walks.
                    if (x > west - ring && x < east + ring && z > north - ring && z < south + ring) continue;
                    int base = Integer.MIN_VALUE;
                    for (Foot foot : feet) {
                        if (!foot.holds(x, z, ring)) continue;
                        base = Math.max(base, foot.base());
                    }
                    if (base == Integer.MIN_VALUE) continue;
                    fillColumn(level, cursor, new BlockPos(x, 0, z), 0, 0, base - 1 - ring, TOE_DEPTH);
                }
            }
        }
    }

    /** One piece of a wall's foot: the box its footprint covers, and the base course it was laid from. */
    private record Foot(int west, int north, int east, int south, int base) {
        static Foot of(BlockPos corner, Vec3i size) {
            return new Foot(corner.getX(), corner.getZ(), corner.getX() + size.getX() - 1,
                    corner.getZ() + size.getZ() - 1, corner.getY());
        }

        /** Whether this piece's base reaches a column of the wall's ring. */
        boolean holds(int x, int z, int reach) {
            return x >= west - reach && x <= east + reach && z >= north - reach && z <= south + reach;
        }
    }

    /**
     * The pieces that are laid after the rest of their wall, so a corner's own top is the one that stands.
     * <p>
     * A run is eighteen long and the table steps it every twelve, so six blocks of every joint are laid twice - twice
     * over at a corner, where two runs and a bastion share the same ground. Each piece lays its own crenellations, and
     * whichever is laid last is the crown. Left to the map's own order - which is not an order at all - the corner
     * sometimes came out under the runs and its join read ragged, which is the seam the owner saw on 9 December 2026.
     * The corner is laid last, so its crenellations are the ones at the join, and the runs still run into it under it,
     * so there is no gap in the wall.
     */
    private static final Set<String> LAID_LAST = Set.of(URUGARTH_CORNER, URUGARTH_PALISADE_CORNER);

    /**
     * The pieces whose toe is laid once round the whole wall instead of round each piece.
     * <p>
     * A run's own toe is laid from its six by eighteen box, and the runs of a wall stand twelve apart: the foot of a
     * wall was therefore a row of lips, one at each run's two ends, with the country showing between them. The run,
     * its corner and its gate take their toe from {@link #toe} instead, which lays one ring round the box the wall's
     * pieces cover. Everything else keeps the toe that comes with its own fill.
     */
    private static final Set<String> TOE_WHOLE = Set.of(URUGARTH_RUN, URUGARTH_CORNER, URUGARTH_GATE);

    /** The extra spots in laying order: every run and gate first, then the corner pieces. */
    private static List<Map.Entry<String, List<Pins.Line>>> cornerLast() {
        List<Map.Entry<String, List<Pins.Line>>> first = new ArrayList<>();
        List<Map.Entry<String, List<Pins.Line>>> last = new ArrayList<>();
        for (Map.Entry<String, List<Pins.Line>> row : Pins.lines().entrySet()) {
            (LAID_LAST.contains(row.getKey()) ? last : first).add(row);
        }
        first.addAll(last);
        return first;
    }

    /**
     * Lays a town's plots in one pass: every rectangle that is within reach and whole, each piece centred in its
     * ground and seated on its town's street, by no more than a third of its height over its lowest ground.
     * <p>
     * The pass reads the ground once. It measures each plot that can be laid, keeps the corner and the lowest ground it
     * found, and only then works out each town's street - the middle of those heights, see {@link #streets} - and lays
     * the plots on it. Measured first and laid after, the level cannot differ from the ground the laying stands on, and
     * the town is not walked a second time to find it.
     * <p>
     * A plot whose own ground is above the street keeps its ground: a house is not sunk into a hill, so the fall of the
     * town still shows, but every plot the fill can reach stands level. Seated each on its own lowest column instead, a
     * house in a dip stood a course or two under the house beside it and one on a rise a course or two over, which is
     * the uneven street the owner saw in Himbar on 9 December 2026.
     * <p>
     * A plot that cannot be laid - a piece wider than its ground, a footprint over a river - is passed over rather
     * than moved, because the list is a drawing: a thing in the wrong place is a thing to correct on the drawing.
     */
    private static void plots(ServerLevel level, ServerPlayer player) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        List<Measured> measured = new ArrayList<>();
        for (Plot plot : PLOTS) {
            int west = Math.min(plot.west(), plot.east());
            int east = Math.max(plot.west(), plot.east());
            int north = Math.min(plot.north(), plot.south());
            int south = Math.max(plot.north(), plot.south());
            int wide = east - west + 1;
            int deep = south - north + 1;
            // A plot inside the box is the owner's to place: no town is laid by the world there.
            if (byHand(west, north) || byHand(east, south)) continue;
            // The reach is measured across the ground, not through the air: a player on the hill over a town is
            // standing over the town, and its chunks are loaded for them as they are for a player in the street.
            if (!within(player, west, north, east, south)) continue;
            Piece piece = measure(level, plot.structure(), plot.turn());
            if (piece == null) continue;
            Vec3i size = piece.size();
            // A piece that will not fit its ground is a fault in the list, not a piece to move: it is passed over.
            if (size.getX() > wide || size.getZ() > deep) continue;
            // The corner this plot was laid from is written down. A second look then compares the piece with the
            // ground at the corner it actually stands on, instead of measuring the world again and finding its roof.
            UUID record = plotRecord(plot);
            Site laid = SITES.get(record);
            if (laid != null) {
                if (level.dimension().equals(laid.dimension())) {
                    // Nothing is decided from chunks that are not loaded: the record waits for a look that can see it.
                    if (!chunksLoaded(level, laid.centre(), size.getX(), size.getZ())) continue;
                    BlockPos pivot = placedAt(laid.centre(), piece.template().getSize(), plot.turn());
                    if (standsAt(level, plot.structure(), pivot, plot.turn())) continue;
                }
                // The piece is not there any more, so its record is not a reason to skip the laying.
                LAID.remove(laidKey(plot.structure(), laid.centre(), plot.turn()));
                SITES.remove(record);
                instance(level).setDirty();
            }
            int x = west + (wide - size.getX()) / 2;
            int z = north + (deep - size.getZ()) / 2;
            // The ground is read past the piece's own blocks, so a copy laid on a copy is not mistaken for the hill.
            Set<String> own = ownBlocks(level, plot.structure());
            int[] span = groundSpan(level, x, z, size, own, cursor);
            if (span == null) continue;
            int low = span[0];
            // The plot's corner and its lowest ground are kept for the laying below, which seats it on its town's
            // street. Nothing is laid yet: the street is not known until every plot this pass can reach is measured.
            measured.add(new Measured(plot, piece, x, z, low));
        }
        if (measured.isEmpty()) return;
        Map<Plot, Integer> streets = streets(measured);
        for (Measured seat : measured) {
            Plot plot = seat.plot();
            Piece piece = seat.piece();
            int low = seat.low();
            // The plot seats on the town's street, and never lower than its own lowest ground - the ground is not cut
            // away to make a house sit down, and a sill below the earth is a house buried. The lift is the bed and no
            // more, a third of the house at the most, so a hut in a dip stands on a bed of fill rather than on a tower
            // of it.
            int bed = bedFor(plot.structure(), piece.template().getSize().getY());
            int base = Math.max(low, Math.min(streets.getOrDefault(townOf(plot), low), low + bed));
            BlockPos corner = new BlockPos(seat.x(), base, seat.z());
            // The plot's ground is not dressed, on the owner's look of 9 December 2026: a plot's ring of twelve
            // reaches over the plots beside it, so every house graded the ground up to its own base and the town came
            // out as a stair of wide platforms with the earth banked against every wall. The plot is the piece and the
            // fill under it; the ground between plots is left exactly as the country has it.
            if (lay(level, plot.structure(), piece, corner, plot.turn(), UNDERPIN_MAX, false, low)) {
                SITES.put(plotRecord(plot), new Site(plotRecord(plot), level.dimension(), corner, plot.structure(),
                        false, true, false, "", false, true, plot.turn().name()));
                instance(level).setDirty();
            }
        }
    }

    /**
     * The street level of each town in one pass, in blocks: the middle of the lowest ground under the plots that pass
     * has measured.
     * <p>
     * The middle and not the highest or the lowest, because both ends are wrong in their own way. Seated on the
     * highest plot's ground, the whole town is lifted to the highest house and the dips get a plinth the height of the
     * town's fall. Seated on the lowest, every house on a rise keeps its own ground and the street climbs anyway. The
     * middle lets the dips be filled and the rises be left as they are, so most of the town stands on one course.
     * <p>
     * The heights are the ones the pass read as it measured the plots, so no ground is read twice and the level cannot
     * disagree with the plots it is used to seat. A plot that cannot be laid is not among them: it is passed over, so
     * it says nothing about the street either.
     * <p>
     * A town is the plots within {@link #TOWN_SPREAD} of each other, and its first plot in the list stands for it, so
     * the answer does not depend on which house the player walked up to.
     */
    private static Map<Plot, Integer> streets(List<Measured> measured) {
        Map<Plot, List<Integer>> heights = new HashMap<>();
        for (Measured seat : measured) {
            heights.computeIfAbsent(townOf(seat.plot()), first -> new ArrayList<>()).add(seat.low());
        }
        Map<Plot, Integer> streets = new HashMap<>();
        for (Map.Entry<Plot, List<Integer>> town : heights.entrySet()) {
            List<Integer> lows = town.getValue();
            lows.sort(null);
            streets.put(town.getKey(), lows.get((lows.size() - 1) / 2));
        }
        return streets;
    }

    /**
     * Lays a town the owner drew on the shelf map, piece by piece as a player comes near it: Urugarth's compound
     * ({@link CarnUrugarth}), Himbar ({@link CarnHimbar}) and Gath Wor ({@link CarnGathwor}). Each table is read
     * on its own, so the three towns keep their own street level.
     * <p>
     * A town is laid from a list of plots and this is the same idea with one difference: his drawing already says
     * where every piece stands, so the table names the block of each piece's west and north corner and there is no
     * rectangle to centre a piece in. A building's height is the ground's - it stands on the lowest ground under its
     * own footprint, and the fill under it stops there - because the shelf's flat is not perfectly level and a
     * written height would be a cliff on the day it is not.
     * <p>
     * The street is the one thing that is not seated on its own ground. He drew it as pieces that overlap, so that it
     * reads as one road, and a piece measured on the ground under an overlap is measured partly on the fill of the
     * piece beside it: it reads a course low, and the street came out stepped at several joins on 13 December 2026.
     * Every street piece stands on the street's one level instead - {@link #streetLevel} - so an overlap stands on
     * itself and not a course under it. A street piece that already stands under that level is laid again on it, with
     * the old copy under the new one and out of sight.
     * <p>
     * The grade is asked for by the table, not given to all of them. A graded table's street level is the course
     * most of the ground under its pieces stands on ({@link #streetCourse}), with the deck one course over it. The
     * tile's row 0 is the deck, so a tile seated in the soil's own course stands under the grass beside it - the
     * fault the owner found on his second walk of 14 December 2026, with every road a course too deep. A road laid
     * off that course is taken out and laid again on it - including the roads of a town laid before the seat was
     * fixed, which stand in the ground ({@link #regrade}). Himbar asks for this. Urugarth does not: its compound was
     * walked and accepted with roads where they stood, and its level stays the highest ground under its pieces, as it
     * was when he looked at it.
     * <p>
     * One lot carries its own lift: the barrow stands one course above its ground because the owner walked the
     * compound and asked for it there. A lifted lot is looked at on every approach rather than once, and a copy
     * that stands under the course the table asks for is laid again on it with the fill closing the gap.
     * <p>
     * This is the one pass that ignores {@link #byHand}: the box round Angmar keeps every other pass out while the
     * layout is the owner's, and his layout is now this table, so the compound is what the world raises there. The
     * pins and the plots inside the box stay as they are - the fort the pins name is the same fort, and standing both
     * would be two of it.
     * <p>
     * A piece goes down once: its record is written when it is laid, so a later pass reads the record and passes by,
     * and a piece whose ground is not loaded waits for a look that can see it. Nothing is moved and nothing is
     * skipped for standing into something else - the drawing is the answer, and a fault in it is the owner's to trim.
     */
    private static void lots(ServerLevel level, ServerPlayer player, List<CarnUrugarth.Lot> lots, boolean grade) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // A graded table pulls its roads onto the ground the town's houses stand on, and takes the loose pieces that
        // stand on those roads down with them. This is the one pass that goes behind the notes: a town laid before the
        // grade was fixed has a note on every road, and the scan below passes by a noted piece. See {@link #regrade}.
        // The street's level is read after it, so a road just lifted is not read at the course it was lifted from.
        if (grade) regrade(level, player, lots);
        int street = streetLevel(level, lots);
        List<LotSeat> waiting = new ArrayList<>();
        for (CarnUrugarth.Lot lot : lots) {
            boolean onStreet = streetPiece(lot.structure());
            Site laid = SITES.get(lotRecord(lot));
            if (laid != null) {
                // A building is laid once and is done, unless the table lifts it: a lifted lot is looked at until
                // it stands on the course the table asks for, which the laying below settles. A street piece is
                // done when it stands on the street's level: one under it was laid against the fill of a neighbour,
                // and it is put right in the laying below.
                if (!level.dimension().equals(laid.dimension())) continue;
                if (!onStreet && lot.lift() == 0) continue;
                if (onStreet && street != Integer.MIN_VALUE && laid.centre().getY() >= street) continue;
            }
            Piece piece = measure(level, lot.structure(), lot.turn());
            if (piece == null) continue;
            Vec3i size = piece.size();
            if (!within(player, lot.west(), lot.north(),
                    lot.west() + size.getX() - 1, lot.north() + size.getZ() - 1)) continue;
            // The ground is read past the piece's own blocks, so a copy of the piece is not taken for the ground.
            Set<String> own = ownBlocks(level, lot.structure());
            int[] span = groundSpan(level, lot.west(), lot.north(), size, own, cursor);
            if (span == null) continue;
            waiting.add(new LotSeat(lot, piece, span[0], span[1]));
        }
        if (waiting.isEmpty()) return;
        // The street goes down in one order whatever order the table is written in: see {@link #roadRank}. A piece at
        // the same rank keeps the table's own order, so the drawing still decides between those.
        waiting.sort((a, b) -> Integer.compare(lotRank(a.lot()), lotRank(b.lot())));
        // The level comes from the street's own laid pieces. On the first look there are none, so it is read from the
        // ground under the street pieces this look can reach - the commonest course on a graded table, the highest on
        // one that is not. Once the street stands, its notes are the answer: the deck a piece laid is stepped through
        // when the column under it is read, so a second read of the ground would answer a course low.
        if (street == Integer.MIN_VALUE)
            street = grade ? streetCourse(level, waiting, cursor) : firstStreet(waiting);
        for (LotSeat seat : waiting) {
            CarnUrugarth.Lot lot = seat.lot();
            boolean onStreet = streetPiece(lot.structure());
            // A junction waits until the road pieces it lies over are down, so it lies over them and not under them.
            if (onStreet && !underLaid(level, seat, lots)) continue;
            // A street piece stands on the street's one level, and the fill under it closes whatever dip the run
            // crosses. That level is the deck's course, a course over the ground the street is drawn on: the lowest
            // column under a piece is not it, and neither is the ground's own course - a tile seated in the soil
            // stands under the grass beside it, the fault the owner found on his second walk of 14 December 2026.
            // Urugarth's roads keep the level they were accepted with.
            int held = onStreet && street != Integer.MIN_VALUE ? street : seat.low();
            int base = held + lot.lift();
            Site old = SITES.get(lotRecord(lot));
            BlockPos corner = new BlockPos(lot.west(), base, lot.north());
            // A copy that stands under the course this look asks for is laid again on it: a street piece found a
            // course low at a join, or a lot the owner has lifted in the table.
            boolean put = old != null && old.centre().getY() < base
                    ? relay(level, lot.structure(), seat.piece(), corner, lot.turn(), seat.low())
                    : lay(level, lot.structure(), seat.piece(), corner, lot.turn(), UNDERPIN_MAX, false, seat.low());
            if (put) {
                SITES.put(lotRecord(lot), new Site(lotRecord(lot), level.dimension(), corner, lot.structure(),
                        false, true, false, "", false, true, lot.turn().name()));
                instance(level).setDirty();
                // A road piece put down again over a junction takes the junction down with it: the junction goes
                // back on top of it here.
                if (old != null && onStreet) relayOver(level, lot, seat.piece(), lots);
            }
        }
    }

    /**
     * Lays imlad Balchorth from {@link CarnBalchorth#LOTS}: the owner's finished layout, on the flat and on the mound.
     * <p>
     * The table is read in its own order: the mound's streets first, by rank, so a junction lies over the straight
     * runs it meets, and then the rest in the file's own layer order, so a stair or a wall lies over what the file
     * draws under it. A lot with a written course stands at that course - the mound's walls base L-6, its terrace
     * stairs base L-7, its road decks at L, its wall-top stairs at lower L+2, and the flat's street and forecourt
     * slabs at 140 - and a lot marked {@link CarnBalchorth#GROUND} is seated on the lowest ground under its own
     * footprint, as Urugarth's and Himbar's lots are; the lot's lift then raises it by that many courses, which is
     * the one course the bone piles stand over the ground they sit on. A fixed lot is filled down from its base to
     * the lowest ground under its footprint, so the ring wall on the terraces' west face stands on the pad at 140
     * instead of on air; a lot whose base is at or below its ground lays no fill. Nothing is moved, turned or skipped
     * for standing into something else: the file is the answer, and a fault in it is the owner's to trim on the drawing.
     * <p>
     * Like {@link #lots} this pass ignores {@link #byHand}: the box round Angmar keeps the other passes out while
     * the layout is the owner's, and Balchorth's layout is now this table.
     */
    private static void balchorth(ServerLevel level, ServerPlayer player) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (CarnBalchorth.Lot lot : CarnBalchorth.LOTS) {
            UUID key = lotRecord(lot.structure(), lot.west(), lot.north(), lot.turn());
            Site laid = SITES.get(key);
            if (laid != null && level.dimension().equals(laid.dimension())) continue;
            Piece piece = measure(level, lot.structure(), lot.turn());
            if (piece == null) continue;
            Vec3i size = piece.size();
            if (!within(player, lot.west(), lot.north(),
                    lot.west() + size.getX() - 1, lot.north() + size.getZ() - 1)) continue;
            // A junction waits until the street pieces under it are down, so it lies over them and not under them.
            if (roadRank(lot.structure()) > 0 && !balchorthUnderLaid(level, lot, piece)) continue;
            int written = lot.base();
            boolean ground = written == CarnBalchorth.GROUND;
            int[] span = groundSpan(level, lot.west(), lot.north(), size,
                    ownBlocks(level, lot.structure()), cursor);
            if (span == null && ground) continue;
            int base = ground ? span[0] : written;
            base += lot.lift();
            // A fixed lot stands at its written course, and the ground under it stops its fill there: the ring wall
            // on the terraces' west face (bases 144, 150, 156, 162 over the pad at 140) is underpinned down to the pad
            // from 16 December 2026, when the mound's west flank was dropped. A ground lot is seated on its span and
            // keeps no fill, as before.
            int groundAt = ground ? base : span == null ? base : span[0];
            BlockPos corner = new BlockPos(lot.west(), base, lot.north());
            if (lay(level, lot.structure(), piece, corner, lot.turn(), UNDERPIN_MAX, false, groundAt)) {
                SITES.put(key, new Site(key, level.dimension(), corner, lot.structure(),
                        false, true, false, "", false, true, lot.turn().name()));
                instance(level).setDirty();
            }
        }
    }

    /**
     * The castle shelf's finished plan, raised as {@link CarnCastle} lists it: 240 pieces from the owner's layered
     * file of 18 December 2026. Most lots stand on the lowest ground under their footprint ({@link CarnCastle#GROUND});
     * the bridge base 267, both bridge gates base 271, both fin crowns bases 280 east and 271 west, the fin stair base
     * 280, the four terrace stairs base 145 and the wall gate base 152 are written courses. The fin stair is filled
     * down to its lowest ground 274; the crowns seat on the ground under their own plinth columns. The straight iron
     * roads whose ground steps under them - the gate fan's two long straights and
     * the two on the crag's foot and back - are draped to each column's ground; a junction waits for the lower-rank
     * street pieces it lies over. The bridge and its gates are laid with no fill under them, because they span the
     * crag's open slot. Ground is read from the generator ({@link Contours#made}), not the live heightmap, so the
     * automatic curtain wall and earlier castle pieces never raise a seat. The wall gate and wall runs clear any
     * curtain stone left inside their own air, so the gatehouse passage stays open. The four terrace stairs clear the
     * terrace-wall blocks out of their own air above the landing, after a new lay and once a session for stairs
     * already standing, so the walls cannot close them. Like {@link #balchorth} this pass ignores {@link #byHand}:
     * the layout is the table.
     */
    private static void castle(ServerLevel level, ServerPlayer player) {
        for (CarnCastle.Lot lot : CarnCastle.LOTS) {
            UUID key = lotRecord(lot.structure(), lot.west(), lot.north(), lot.turn());
            Site laid = SITES.get(key);
            if (laid != null && level.dimension().equals(laid.dimension())) {
                // A stair already raised before the stair opening fix keeps the wall blocks in its air: open it on
                // the first look each session, so the existing world catches up without a region regen.
                if (lot.structure().endsWith("/carn_terrace_stair") && !OPENED.contains(key)) {
                    Piece existing = measure(level, lot.structure(), lot.turn());
                    BlockPos stairCorner = new BlockPos(lot.west(), lot.base(), lot.north());
                    if (existing != null && within(player, stairCorner, existing.size())
                            && chunksLoaded(level, stairCorner, existing.size())) {
                        openCastleStair(level, lot, stairCorner, existing);
                        OPENED.add(key);
                    }
                }
                continue;
            }
            Piece piece = measure(level, lot.structure(), lot.turn());
            if (piece == null) continue;
            Vec3i size = piece.size();
            if (!within(player, lot.west(), lot.north(),
                    lot.west() + size.getX() - 1, lot.north() + size.getZ() - 1)) continue;
            if (roadRank(lot.structure()) > 0 && !castleUnderLaid(level, lot, piece)) continue;
            int written = lot.base();
            boolean ground = written == CarnCastle.GROUND;
            int[] span = castleSpan(level, lot.west(), lot.north(), size);
            int base = (ground ? span[0] : written) + lot.lift();
            BlockPos corner = new BlockPos(lot.west(), base, lot.north());
            boolean done;
            if (ground && lot.structure().endsWith("/carn_road_straight_iron") && span[1] > span[0]) {
                // A straight iron road crosses ground that steps under it: stand it on its highest column, then
                // drop its columns to their own ground, so the road follows the steps rather than burying in them.
                int[] grounds = castleColumnGrounds(level, lot.west(), lot.north(), size);
                Integer seat = drapeSeat(grounds);
                if (seat != null) {
                    corner = new BlockPos(lot.west(), seat + lot.lift(), lot.north());
                    done = lay(level, lot.structure(), piece, corner, lot.turn(), 0, false, Integer.MIN_VALUE, grounds);
                } else {
                    done = lay(level, lot.structure(), piece, corner, lot.turn(), UNDERPIN_MAX, false, base);
                }
            } else {
                // The bridge and its two gates span the open slot: their written courses carry them and no ground is
                // filled under them. Every other fixed lot fills down only as far as its lowest ground column.
                boolean floating = lot.structure().endsWith("/carn_dum_bridge")
                        || lot.structure().endsWith("/carn_bridge_gate");
                int groundAt = (ground || floating) ? base : span[0];
                done = lay(level, lot.structure(), piece, corner, lot.turn(), floating ? 0 : UNDERPIN_MAX,
                        false, groundAt);
            }
            if (done) {
                if (lot.structure().endsWith("/carn_dum_wall_gate")
                        || lot.structure().endsWith("/carn_dum_wall_run")) {
                    clearCastleAir(level, lot.structure(), corner, size);
                }
                // The sunken square's well: its template's dirt and grass base would show as an earth square on
                // the court's cobbled paving, so it is repaved to the plaza's stone (the lot stands one course low).
                if (lot.structure().endsWith("/carn_town_well") && lot.west() == 4227 && lot.north() == -7896) {
                    pavePlazaWell(level, corner, size);
                }
                if (lot.structure().endsWith("/carn_terrace_stair")) {
                    openCastleStair(level, lot, corner, piece);
                    OPENED.add(key);
                }
                SITES.put(key, new Site(key, level.dimension(), corner, lot.structure(),
                        false, true, false, "", false, true, lot.turn().name()));
                instance(level).setDirty();
            }
        }
    }

    /**
     * Repaves the sunken square's well to match the court: the template's dirt and grass blocks become the
     * plaza's cobbled mountain stone, and the grass tufts on them are cleared. The lot is laid one course low
     * in {@link CarnCastle}, so the bottom course is buried and the stone rim sits flush with the floor.
     */
    private static void pavePlazaWell(ServerLevel level, BlockPos corner, Vec3i size) {
        BlockState paving = TolkienBlocks.COBBLED_MOUNTAIN_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                for (int dy = 0; dy < size.getY(); dy++) {
                    cursor.set(corner.getX() + dx, corner.getY() + dy, corner.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK)) {
                        level.setBlock(cursor, paving, 2);
                    } else if (state.is(Blocks.SHORT_GRASS)) {
                        level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    /**
     * Opens the top of a sunken square terrace stair: the stair cuts through a terrace wall, but a template's saved
     * air is not laid over what is already there, so the wall's blocks stay in the stair's empty cells and close the
     * landing. Clears any terrace-wall block left in the stair's own air from the second course up. Run after a new
     * stair is laid, and once a session for each stair already standing so a raised world opens without a regen.
     */
    private static void openCastleStair(ServerLevel level, CarnCastle.Lot lot, BlockPos corner, Piece piece) {
        Identifier id = Identifier.tryParse(lot.structure());
        if (id == null) return;
        List<Cell> cells = cellsOf(level, id);
        if (cells.isEmpty()) return;
        Vec3i own = piece.template().getSize();
        Vec3i size = piece.size();
        boolean[][][] filled = new boolean[size.getX()][size.getY()][size.getZ()];
        for (Cell cell : cells) {
            int dx;
            int dz;
            switch (lot.turn()) {
                case CLOCKWISE_90 -> { dx = own.getZ() - 1 - cell.z(); dz = cell.x(); }
                case CLOCKWISE_180 -> { dx = own.getX() - 1 - cell.x(); dz = own.getZ() - 1 - cell.z(); }
                case COUNTERCLOCKWISE_90 -> { dx = cell.z(); dz = own.getX() - 1 - cell.x(); }
                default -> { dx = cell.x(); dz = cell.z(); }
            }
            if (dx >= 0 && dx < size.getX() && dz >= 0 && dz < size.getZ()
                    && cell.y() >= 0 && cell.y() < size.getY()) {
                filled[dx][cell.y()][dz] = true;
            }
        }
        Set<String> wall = ownBlocks(level, "tolkienmobs:carndum/carn_terrace_wall");
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                for (int dy = 2; dy < size.getY(); dy++) {
                    if (filled[dx][dy][dz]) continue;
                    cursor.set(corner.getX() + dx, corner.getY() + dy, corner.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    if (!wall.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    /** The lowest and highest ground the generator makes under a castle lot's footprint, as {low, high}. */
    private static int[] castleSpan(ServerLevel level, int west, int north, Vec3i size) {
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int dx = 0; dx < size.getX(); dx += 2) {
            for (int dz = 0; dz < size.getZ(); dz += 2) {
                int ground = Contours.made(level, west + dx, north + dz);
                low = Math.min(low, ground);
                high = Math.max(high, ground);
            }
        }
        return new int[]{low, high};
    }

    /** The generator's ground under every column of a castle lot's footprint, for a draped straight iron road. */
    private static int[] castleColumnGrounds(ServerLevel level, int west, int north, Vec3i size) {
        int[] grounds = new int[size.getX() * size.getZ()];
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                grounds[dx * size.getZ() + dz] = Contours.made(level, west + dx, north + dz);
            }
        }
        return grounds;
    }

    /**
     * Clears any stone that is not the piece's own from its air, so the automatic curtain wall cannot stand in the
     * wall gate's passage or inside the wall runs laid over it. The base row is left alone: the road deck lies there.
     */
    private static void clearCastleAir(ServerLevel level, String structure, BlockPos corner, Vec3i size) {
        Set<String> own = ownBlocks(level, structure);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                for (int dy = 1; dy < size.getY(); dy++) {
                    cursor.set(corner.getX() + dx, corner.getY() + dy, corner.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    if (own.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    /**
     * Whether every street piece of a lower rank that one castle lot lies over is already down: the same rule
     * {@link #underLaid} keeps for the other tables, read against {@link CarnCastle#LOTS}.
     */
    private static boolean castleUnderLaid(ServerLevel level, CarnCastle.Lot lot, Piece piece) {
        int rank = roadRank(lot.structure());
        if (rank <= 0) return true;
        for (CarnCastle.Lot other : CarnCastle.LOTS) {
            int below = roadRank(other.structure());
            if (below < 0 || below >= rank) continue;
            Piece under = measure(level, other.structure(), other.turn());
            if (under == null || !meets(lot.west(), lot.north(), piece.size(), other.west(), other.north(),
                    under.size())) continue;
            Site laid = SITES.get(lotRecord(other.structure(), other.west(), other.north(), other.turn()));
            if (laid == null || !level.dimension().equals(laid.dimension())) return false;
        }
        return true;
    }

    /**
     * Whether every street piece of a lower rank that one Balchorth lot lies over is already down: the same rule
     * {@link #underLaid} keeps for the other tables, read against {@link CarnBalchorth#LOTS}.
     */
    private static boolean balchorthUnderLaid(ServerLevel level, CarnBalchorth.Lot lot, Piece piece) {
        int rank = roadRank(lot.structure());
        if (rank <= 0) return true;
        for (CarnBalchorth.Lot other : CarnBalchorth.LOTS) {
            int below = roadRank(other.structure());
            if (below < 0 || below >= rank) continue;
            Piece under = measure(level, other.structure(), other.turn());
            if (under == null || !meets(lot.west(), lot.north(), piece.size(), other.west(), other.north(),
                    under.size())) continue;
            Site laid = SITES.get(lotRecord(other.structure(), other.west(), other.north(), other.turn()));
            if (laid == null || !level.dimension().equals(laid.dimension())) return false;
        }
        return true;
    }

    /**
     * Whether a lot is a piece of the street: the straight runs, the corners, the T's, the crossing and the gate
     * street, and the arches that stand over them. Every one of them is laid on the street's one level.
     */
    private static boolean streetPiece(String structure) {
        return structure.contains("/carn_road_");
    }

    /**
     * The order a town's road pieces go down in, so every junction lies over the straight runs it meets and not
     * under them: the straight runs first (0), then the corners (1), the T-junctions (2), the crossings (3), the
     * steps (4) and last the arch points (5). Every other piece ranks -1.
     * <p>
     * The owner asked for this order on 15 December 2026, after the crossings in Himbar vanished: the straight runs
     * share the crossings' own stone, and a crossing laid before the runs beside it had its centre laid over. The
     * table's own order no longer decides it - a table written any way round is laid in this order, in every look.
     * The iron-stone road copies stand in the same order, by their names' first part.
     */
    private static int roadRank(String structure) {
        if (!streetPiece(structure)) return -1;
        String name = structure.substring(structure.lastIndexOf('/') + 1);
        if (name.startsWith("carn_road_straight")) return 0;
        if (name.startsWith("carn_road_corner")) return 1;
        if (name.startsWith("carn_road_t")) return 2;
        if (name.startsWith("carn_road_cross")) return 3;
        if (name.startsWith("carn_road_steps")) return 4;
        return 5;
    }

    /** {@link #roadRank} for a table's sort: road pieces by rank, and every other piece after them. */
    private static int lotRank(CarnUrugarth.Lot lot) {
        int rank = roadRank(lot.structure());
        return rank < 0 ? Integer.MAX_VALUE : rank;
    }

    /** Whether two lots' boxes meet or lie over each other, in plan. */
    private static boolean meets(CarnUrugarth.Lot a, Vec3i aSize, CarnUrugarth.Lot b, Vec3i bSize) {
        return meets(a.west(), a.north(), aSize, b.west(), b.north(), bSize);
    }

    /** Whether two boxes meet or lie over each other, in plan, from their west and north corners and sizes. */
    private static boolean meets(int aWest, int aNorth, Vec3i aSize, int bWest, int bNorth, Vec3i bSize) {
        return aWest <= bWest + bSize.getX() - 1 && bWest <= aWest + aSize.getX() - 1
                && aNorth <= bNorth + bSize.getZ() - 1 && bNorth <= aNorth + aSize.getZ() - 1;
    }

    /**
     * Whether every road piece of a lower rank that one road piece lies over is already down.
     * <p>
     * A junction is laid only when the straight runs and corners under it have their notes: a crossing that met
     * the player's reach before the straight runs beside it would otherwise go down first and be covered when
     * they were laid later. A junction whose runs are out of reach waits for a look that can see them.
     */
    private static boolean underLaid(ServerLevel level, LotSeat seat, List<CarnUrugarth.Lot> lots) {
        int rank = roadRank(seat.lot().structure());
        if (rank <= 0) return true;
        for (CarnUrugarth.Lot other : lots) {
            int below = roadRank(other.structure());
            if (below < 0 || below >= rank) continue;
            Piece piece = measure(level, other.structure(), other.turn());
            if (piece == null || !meets(seat.lot(), seat.piece().size(), other, piece.size())) continue;
            Site laid = SITES.get(lotRecord(other));
            if (laid == null || !level.dimension().equals(laid.dimension())) return false;
        }
        return true;
    }

    /**
     * Lays the higher road pieces over one that has just gone down again.
     * <p>
     * A straight run put right at a join, or lifted to the street's level, is laid over the junction that stood
     * on top of it. The junction noted in the world goes back on top of it here, in the same look.
     */
    private static void relayOver(ServerLevel level, CarnUrugarth.Lot lot, Piece piece, List<CarnUrugarth.Lot> lots) {
        int rank = roadRank(lot.structure());
        if (rank < 0) return;
        for (CarnUrugarth.Lot other : lots) {
            if (roadRank(other.structure()) <= rank) continue;
            Piece above = measure(level, other.structure(), other.turn());
            if (above == null || !meets(lot, piece.size(), other, above.size())) continue;
            Site laid = SITES.get(lotRecord(other));
            if (laid == null || !level.dimension().equals(laid.dimension())) continue;
            if (!chunksLoaded(level, laid.centre(), above.size().getX(), above.size().getZ())) continue;
            relay(level, other.structure(), above, laid.centre(), other.turn(), laid.centre().getY());
        }
    }

    /**
     * The course most of the street's laid pieces stand on, or {@link Integer#MIN_VALUE} when none of them stands.
     * <p>
     * The street is one road and one level, so the level is taken from the pieces already down rather than measured
     * again: a piece beside a join would answer from its neighbour's fill and the street would step down a course on
     * every look. The commonest course is the street's own; a tie goes to the higher of the two, so a street split
     * between two courses is lifted rather than sunk.
     */
    private static int streetLevel(ServerLevel level, List<CarnUrugarth.Lot> lots) {
        Map<Integer, Integer> courses = new HashMap<>();
        for (CarnUrugarth.Lot lot : lots) {
            if (!streetPiece(lot.structure())) continue;
            Site laid = SITES.get(lotRecord(lot));
            if (laid == null || !level.dimension().equals(laid.dimension())) continue;
            courses.merge(laid.centre().getY(), 1, Integer::sum);
        }
        int course = Integer.MIN_VALUE;
        int most = 0;
        for (Map.Entry<Integer, Integer> stood : courses.entrySet()) {
            int count = stood.getValue();
            if (count > most || (count == most && stood.getKey() > course)) {
                most = count;
                course = stood.getKey();
            }
        }
        return course;
    }

    /**
     * The street's course on a first look, when no street piece stands yet: the highest ground under the street
     * pieces this look can reach, or {@link Integer#MIN_VALUE} when none of them is in reach.
     * <p>
     * The highest is the answer Urugarth's compound was accepted with: a column read under a street piece can hold the
     * fill of a piece already laid beside it and answer a course low, so the highest column is the one that street
     * trusts and the fill under the piece reaches its own ground.
     * <p>
     * A graded table reads {@link #streetCourse} instead, and not this: the highest column is one raised block
     * anywhere under the reach, which lifted every one of Himbar's roads two courses over the flat on 14 December 2026.
     */
    private static int firstStreet(List<LotSeat> waiting) {
        int course = Integer.MIN_VALUE;
        for (LotSeat seat : waiting) {
            if (!streetPiece(seat.lot().structure())) continue;
            course = Math.max(course, seat.high());
        }
        return course;
    }

    /**
     * A graded street's course on a first look, when no street piece stands yet: the course most of the columns under
     * the street pieces this look can reach stand on, with {@link #STREET_SEAT} over it for the deck, or
     * {@link Integer#MIN_VALUE} when none of them is ground.
     * <p>
     * The commonest course and not the lowest, which is the fault the owner found on his first walk of 14 December
     * 2026. Read from the lowest column, one dip anywhere under the reach took the whole street down to it, and a
     * shelf that is not perfectly flat has a column a course low under any run of it. The course most of the ground
     * stands on is the town's own, and the fill under a piece closes the few dips rather than the road dropping into
     * them.
     * <p>
     * The seat is over that course and not in it. The tile's row 0 is the deck, so a deck seated in the soil's own
     * course stands under the grass beside it - the owner's second walk, with every road a course too deep. The deck
     * rests on the top soil course, so the corner is one over the course the counts give.
     * <p>
     * A tie goes to the higher course, for the reason {@link #streetLevel} lifts a street split between two courses: a
     * road over its ground shows, and a road under it is a road nobody can walk on.
     */
    private static int streetCourse(ServerLevel level, List<LotSeat> waiting, BlockPos.MutableBlockPos cursor) {
        Map<Integer, Integer> courses = new HashMap<>();
        for (LotSeat seat : waiting) {
            if (!streetPiece(seat.lot().structure())) continue;
            Vec3i size = seat.piece().size();
            Set<String> own = ownBlocks(level, seat.lot().structure());
            for (int dx = 0; dx < size.getX(); dx += 2) {
                for (int dz = 0; dz < size.getZ(); dz += 2) {
                    int ground = ground(level, seat.lot().west() + dx, seat.lot().north() + dz, cursor, own);
                    if (ground == Integer.MIN_VALUE) continue;
                    courses.merge(ground - 1 + STREET_SEAT, 1, Integer::sum);
                }
            }
        }
        int course = Integer.MIN_VALUE;
        int most = 0;
        for (Map.Entry<Integer, Integer> stood : courses.entrySet()) {
            int count = stood.getValue();
            if (count > most || (count == most && stood.getKey() > course)) {
                most = count;
                course = stood.getKey();
            }
        }
        return course;
    }

    /**
     * Takes a graded town's roads, and the loose pieces that stand on them, onto the course the town's houses stand
     * on, with the deck one course over it.
     * <p>
     * A town is laid once and every piece is noted, and the scan below passes by a noted piece. A town raised before
     * the grade was fixed therefore has a note on every road it laid two courses high, and the level it reads is the
     * course those notes give - so nothing in the pass would ever look at those roads again. This is the one part that
     * goes behind the notes: a road, or a loose piece on one, that does not stand on {@link #townGround} is taken out
     * of the world and its note is dropped, and it is laid again on the town's own course before this pass goes on - so
     * a road taken down is back in the world on the same look, not on a later one. A piece noted a course under that
     * course is not taken out: the copy it laid is under the new one and out of sight.
     * <p>
     * A note on the grade is taken at its word once a session and not for ever: the note is written whether or not
     * the blocks went down, so a road taken out by an earlier look could be recorded as standing and absent, with
     * nothing in the pass left to look at it. A road noted on the grade whose blocks are not there is laid again.
     * <p>
     * The houses are the town's own datum, and this is why: a house is not part of the street and does not stand on
     * it, so its note is the ground itself. A road's note is not - the deck sits a course over the ground, and the
     * fill under a road laid high reads as ground like any other earth, so a road cannot say how far above its own
     * grade it stands. The street's course is that ground with the deck's seat over it ({@link #STREET_SEAT}).
     */
    private static void regrade(ServerLevel level, ServerPlayer player, List<CarnUrugarth.Lot> lots) {
        int held = townGround(level, lots);
        if (held == Integer.MIN_VALUE) return;
        // The deck rests on the town's course, a course over it: a road noted in the ground is lifted here, with no
        // wipe, and the copy it laid stays under the new one.
        int course = held + STREET_SEAT;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // The straight runs are put right before the junctions that lie over them, in the laying's own order.
        List<CarnUrugarth.Lot> order = new ArrayList<>(lots);
        order.sort((a, b) -> Integer.compare(lotRank(a), lotRank(b)));
        for (CarnUrugarth.Lot lot : order) {
            if (lot.lift() != 0) continue;
            boolean street = streetPiece(lot.structure());
            if (!street && !ON_THE_STREET.contains(lot.structure())) continue;
            UUID key = lotRecord(lot);
            Site high = SITES.get(key);
            if (high == null || !level.dimension().equals(high.dimension())) continue;
            Piece piece = measure(level, lot.structure(), lot.turn());
            if (piece == null) continue;
            Vec3i size = piece.size();
            if (!within(player, lot.west(), lot.north(),
                    lot.west() + size.getX() - 1, lot.north() + size.getZ() - 1)) continue;
            if (!chunksLoaded(level, high.centre(), size.getX(), size.getZ())) continue;
            if (high.centre().getY() != course) {
                // Nothing at or under the town's own course is touched: the strip takes what stands over the street's
                // course and leaves the ground the town is laid on. A piece noted under the course is left alone: it
                // is laid again on the course, and the copy it made stays under the new one and out of sight.
                if (high.centre().getY() > course)
                    strip(level, lot.structure(), piece, high.centre(), street, course);
            } else {
                // A road noted on the grade is believed once a session, and put back when it is not in the world:
                // a note was written whether or not the blocks went down, so the last pass could take a road out
                // and leave a note saying it stands, with nothing left to look at it. This is the owner's look of
                // 14 December 2026 - the roads gone and no later pass bringing them back.
                if (GRADED.contains(key)) continue;
                BlockPos pivot = placedAt(high.centre(), piece.template().getSize(), lot.turn());
                // A junction is believed only when every sampled block of it stands: the straight runs under a
                // crossing share its stone, and the majority reads a crossing that never went down as standing.
                boolean stands = roadRank(lot.structure()) > 0
                        ? wholeAt(level, lot.structure(), pivot, lot.turn())
                        : standsAt(level, lot.structure(), pivot, lot.turn());
                if (stands) {
                    GRADED.add(key);
                    continue;
                }
            }
            GRADED.add(key);
            SITES.remove(key);
            LAID.remove(laidKey(lot.structure(), high.centre(), lot.turn()));
            // The piece is laid again here and not left to the scan below. A noted piece is passed by, a level read
            // from the notes that are still high holds the road up, and a copy standing a course over reads as
            // standing - so a piece stripped and left would wait a pass and be stripped again. Laid in this pass, it
            // is back in the world before the player has walked on.
            Set<String> own = ownBlocks(level, lot.structure());
            int[] span = groundSpan(level, lot.west(), lot.north(), size, own, cursor);
            BlockPos corner = new BlockPos(lot.west(), course, lot.north());
            if (relay(level, lot.structure(), piece, corner, lot.turn(),
                    span == null ? course : span[0])) {
                SITES.put(key, new Site(key, level.dimension(), corner, lot.structure(), false, true, false, "",
                        false, true, lot.turn().name()));
                relayOver(level, lot, piece, lots);
            }
            instance(level).setDirty();
        }
    }

    /**
     * The course a graded town stands on, read from the pieces that are not part of its street: the commonest course
     * of its houses, or {@link Integer#MIN_VALUE} when none of them stands yet.
     * <p>
     * The commonest and not the lowest, for the reason {@link #streetLevel} takes the commonest of the street: one
     * house on a bank a course under the town is not the town's ground, and most of them are.
     */
    private static int townGround(ServerLevel level, List<CarnUrugarth.Lot> lots) {
        Map<Integer, Integer> courses = new HashMap<>();
        for (CarnUrugarth.Lot lot : lots) {
            if (lot.lift() != 0) continue;
            if (streetPiece(lot.structure()) || ON_THE_STREET.contains(lot.structure())) continue;
            Site laid = SITES.get(lotRecord(lot));
            if (laid == null || !level.dimension().equals(laid.dimension())) continue;
            courses.merge(laid.centre().getY(), 1, Integer::sum);
        }
        int course = Integer.MIN_VALUE;
        int most = 0;
        for (Map.Entry<Integer, Integer> stood : courses.entrySet()) {
            int count = stood.getValue();
            if (count > most || (count == most && stood.getKey() > course)) {
                most = count;
                course = stood.getKey();
            }
        }
        return course;
    }

    /**
     * Takes one piece out of the world: every block of its box whose name the template carries, and, for a road, the
     * earth left under it.
     * <p>
     * The earth is what a road leaves behind when it is seated too high. The pass underpins a piece down to its ground,
     * and that fill carries the ground's own name, so it is not one of the piece's blocks and a plain clear would leave
     * a course of soil standing in the footprint - on top of the road when the piece is laid again a course or two
     * lower. Only the earth inside this piece's own footprint is read, and only from the course under its box to the top
     * of the box, so the ground the piece stands on is left where it is. A course given as the floor is never
     * taken out at all: a piece over its town's own course is stripped down to that course and no further.
     */
    private static void strip(ServerLevel level, String structure, Piece piece, BlockPos corner, boolean fill,
                              int floor) {
        Vec3i size = piece.size();
        Set<String> own = ownBlocks(level, structure);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                for (int dy = fill ? -1 : 0; dy < size.getY(); dy++) {
                    // The course the town stands on is not the piece's to take: a road one course over its town is
                    // stripped down to that course, and the strip stops there rather than eating the ground.
                    if (corner.getY() + dy <= floor) continue;
                    cursor.set(corner.getX() + dx, corner.getY() + dy, corner.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    boolean named = own.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
                    if (!named && !(fill && earth(state))) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    /**
     * Lays a piece again when a copy of it stands under the course this look asks for.
     * <p>
     * {@link #lay} asks {@link #standsAt} whether the piece is there, and that question is answered over a band of
     * courses either way, so a road laid a course low reads as standing and the level could not be put right. The
     * piece is placed again here, by the same settings, and the ground under it is filled up to the old copy: the
     * fill closes the course between the two, and the old copy is under the new one and out of sight.
     */
    private static boolean relay(ServerLevel level, String structure, Piece piece, BlockPos corner, Rotation turn,
                                 int groundAt) {
        Vec3i size = piece.size();
        if (!chunksLoaded(level, corner, size.getX(), size.getZ())) return false;
        int layers = Math.min(UNDERPIN_MAX, Math.max(0, corner.getY() - groundAt));
        if (layers > 0) underpin(level, corner, size.getX(), size.getZ(), layers, true);
        StructurePlaceSettings settings = laying(structure);
        settings.setRotation(turn);
        BlockPos pivot = placedAt(corner, piece.template().getSize(), turn);
        piece.template().placeInWorld(level, pivot, pivot, settings, level.getRandom(), 2);
        LAID.add(laidKey(structure, corner, turn));
        return true;
    }

    /** One lot measured in a pass: its line in the table, its piece, and the lowest and highest ground under it. */
    private record LotSeat(CarnUrugarth.Lot lot, Piece piece, int low, int high) {}

    /** The record key of one lot: the piece, the block of its west and north corner, and its turn. */
    private static UUID lotRecord(CarnUrugarth.Lot lot) {
        return lotRecord(lot.structure(), lot.west(), lot.north(), lot.turn());
    }

    /** The record key of one lot from its own fields: the piece, its west and north corner, and its turn. */
    private static UUID lotRecord(String structure, int west, int north, Rotation turn) {
        return UUID.nameUUIDFromBytes(("lot:" + structure + ":" + west + "," + north
                + ":" + turn).getBytes(StandardCharsets.UTF_8));
    }

    /** The plot that stands for a town: the first plot of the list within {@link #TOWN_SPREAD} of this one. */
    private static Plot townOf(Plot plot) {
        for (Plot first : PLOTS) {
            if (apart(first, plot) <= TOWN_SPREAD) return first;
        }
        return plot;
    }

    /** How far apart two plots stand, middle to middle, in blocks. */
    private static double apart(Plot a, Plot b) {
        double ax = (a.west() + a.east()) / 2.0D;
        double az = (a.north() + a.south()) / 2.0D;
        double bx = (b.west() + b.east()) / 2.0D;
        double bz = (b.north() + b.south()) / 2.0D;
        return Math.hypot(ax - bx, az - bz);
    }

    /**
     * The lowest and highest ground under a piece's footprint, as {low, high}, or null when no column of it is ground.
     * <p>
     * One walk answers both questions. A plot is seated on the low side and a curtain run on the high side, both read
     * the same columns and in the same strides, so the ground is walked once for the pair rather than once for each.
     */
    @Nullable
    private static int[] groundSpan(ServerLevel level, int x, int z, Vec3i size, Set<String> own,
                                    BlockPos.MutableBlockPos cursor) {
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int dx = 0; dx < size.getX(); dx += 2) {
            for (int dz = 0; dz < size.getZ(); dz += 2) {
                int ground = ground(level, x + dx, z + dz, cursor, own);
                if (ground == Integer.MIN_VALUE) continue;
                low = Math.min(low, ground - 1);
                high = Math.max(high, ground - 1);
            }
        }
        return low == Integer.MAX_VALUE ? null : new int[]{low, high};
    }

    /** The record key of one plot: the drawing's own rectangle and turn, so it does not move when the ground does. */
    private static UUID plotRecord(Plot plot) {
        return UUID.nameUUIDFromBytes(("plot:" + plot.structure() + ":" + plot.west() + "," + plot.north()
                + "," + plot.east() + "," + plot.south() + ":" + plot.turn())
                .getBytes(StandardCharsets.UTF_8));
    }

    /** A template measured for laying: its file, and the footprint it takes once it is turned. */
    private record Piece(StructureTemplate template, Vec3i size) {}

    /** A plot measured in a pass: its piece, the ground corner it is centred on, and the lowest ground under it. */
    private record Measured(Plot plot, Piece piece, int x, int z, int low) {}

    /** The template and the size it takes when turned, or null when there is nothing to lay. */
    @Nullable
    private static Piece measure(ServerLevel level, String structure, Rotation turn) {
        Identifier id = Identifier.tryParse(structure);
        if (id == null) return null;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return null;
        Vec3i size = turned(template.getSize(), turn);
        return size.getX() <= 0 || size.getZ() <= 0 ? null : new Piece(template, size);
    }

    /**
     * Whether a pass may lay anything at a piece: a piece further off than {@link #BUILD_REACH} waits for a look.
     * <p>
     * The reach is measured across the ground and not through the air, because chunks load in columns. A player who
     * stands on the hill a town is cut into is standing over the town, and the ground it occupies is loaded for them
     * exactly as it is for a player in its street. Measured as a sphere about the player, the same look was out of
     * reach: on 9 December 2026 the owner logged in fifty blocks above Himbar, over ground that had just been made
     * again, and neither its wall nor one house was raised, because every spot in the town was further off than
     * {@link #BUILD_REACH} in height alone. The box's own edge is the measure, as it is for a site's ground.
     */
    private static boolean within(ServerPlayer player, int west, int north, int east, int south) {
        double dx = Math.max(0.0D, Math.max(west - player.getX(), player.getX() - (east + 1.0D)));
        double dz = Math.max(0.0D, Math.max(north - player.getZ(), player.getZ() - (south + 1.0D)));
        return dx * dx + dz * dz <= (double) BUILD_REACH * BUILD_REACH;
    }

    /** The same question asked of a piece's low corner and the footprint it takes there. */
    private static boolean within(ServerPlayer player, BlockPos corner, Vec3i size) {
        return within(player, corner.getX(), corner.getZ(),
                corner.getX() + size.getX() - 1, corner.getZ() + size.getZ() - 1);
    }

    /**
     * Lays one measured piece at one corner, and is the whole of what a fixed pass does with a spot.
     * <p>
     * It refuses the piece unless every chunk it covers is loaded and it is not already standing there, then underpins
     * the footprint, places the template turned and sweeps the ground above it. The terraces, the curtain and a town's
     * plots differ in three things only - how deep the plinth may go, whether the ground is swept, and where the corner
     * is worked out from - so those are the arguments, and everything else lives here once.
     * <p>
     * The single-pin path does not come through this: {@link #build} has a seat, a doorway and a site to answer to, and
     * a pin is a place a player walked, not a spot a list names.
     */
    private static boolean lay(ServerLevel level, String structure, Piece piece, BlockPos corner, Rotation turn,
                               int underpinTo, boolean sweepAfter) {
        return lay(level, structure, piece, corner, turn, underpinTo, sweepAfter, Integer.MIN_VALUE);
    }

    /**
     * {@link #lay} with the ground under every column of the footprint, for a piece that is draped: the piece stands
     * on its own highest column and each of its columns is then dropped to the earth under that column.
     */
    private static boolean lay(ServerLevel level, String structure, Piece piece, BlockPos corner, Rotation turn,
                               int underpinTo, boolean sweepAfter, int[] grounds) {
        return lay(level, structure, piece, corner, turn, underpinTo, sweepAfter, Integer.MIN_VALUE, grounds);
    }

    /** {@link #lay} with no column grounds: the piece keeps the seat it is given. */
    private static boolean lay(ServerLevel level, String structure, Piece piece, BlockPos corner, Rotation turn,
                               int underpinTo, boolean sweepAfter, int groundAt) {
        return lay(level, structure, piece, corner, turn, underpinTo, sweepAfter, groundAt, null);
    }

    /**
     * {@link #lay} with the lowest ground the caller measured under the footprint. The fill stops there, so a
     * piece's plinth reaches the hill and never a storey of some earlier copy below it.
     */
    private static boolean lay(ServerLevel level, String structure, Piece piece, BlockPos corner, Rotation turn,
                               int underpinTo, boolean sweepAfter, int groundAt, @Nullable int[] grounds) {
        Vec3i size = piece.size();
        // The caller gives the box's own low corner; a turn carries the box back from where it is placed, so the
        // placing block is worked out from that corner and the turn.
        BlockPos pivot = placedAt(corner, piece.template().getSize(), turn);
        String key = laidKey(structure, corner, turn);
        // A piece laid once this session is not measured and laid again on the next look.
        if (LAID.contains(key)) return true;
        if (!chunksLoaded(level, corner, size.getX(), size.getZ())) return false;
        // A road piece is not asked this: its neighbours are the same stone, so the majority reads a crossing that
        // the straight runs already cover as standing and never lays it. Laying a road piece again on its own corner
        // writes only its own blocks, and the road order keeps every junction over the runs it lies on.
        if (!streetPiece(structure) && standsAt(level, structure, pivot, turn)) {
            LAID.add(key);
            return true;
        }
        int layers = underpinTo;
        if (groundAt != Integer.MIN_VALUE) {
            layers = Math.min(layers, Math.max(0, corner.getY() - groundAt));
        }
        if (layers > 0) underpin(level, corner, size.getX(), size.getZ(), layers, !TOE_WHOLE.contains(structure));
        StructurePlaceSettings settings = laying(structure);
        settings.setRotation(turn);
        piece.template().placeInWorld(level, pivot, pivot, settings, level.getRandom(), 2);
        if (grounds != null) drape(level, corner, size, corner.getY(), grounds, ownBlocks(level, structure));
        if (sweepAfter) sweep(level, corner, size, structure, true);
        LAID.add(key);
        return true;
    }

    /**
     * The base course every column of a piece would stand in at its own ground, read before the piece is laid.
     * <p>
     * A column reads {@link Integer#MIN_VALUE} where there is no ground to stand on - water, or a column buried in
     * stone - and that column keeps the piece's own seat.
     */
    private static int[] columnGrounds(ServerLevel level, BlockPos corner, Vec3i size, Set<String> own,
                                       BlockPos.MutableBlockPos cursor) {
        int[] grounds = new int[size.getX() * size.getZ()];
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                int ground = ground(level, corner.getX() + dx, corner.getZ() + dz, cursor, own);
                grounds[dx * size.getZ() + dz] = ground == Integer.MIN_VALUE ? Integer.MIN_VALUE : ground - 1;
            }
        }
        return grounds;
    }

    /**
     * The seat a draped piece stands on: the base course of its own highest column, or null when one column of it
     * would drop more than {@link #DRAPE_LIMIT} courses to reach its ground.
     */
    @Nullable
    private static Integer drapeSeat(int[] grounds) {
        int highest = Integer.MIN_VALUE;
        for (int base : grounds) {
            if (base != Integer.MIN_VALUE) highest = Math.max(highest, base);
        }
        if (highest == Integer.MIN_VALUE) return null;
        for (int base : grounds) {
            if (base != Integer.MIN_VALUE && highest - base > DRAPE_LIMIT) return null;
        }
        return highest;
    }

    /**
     * Drops every column of a placed piece to the ground under that column, so the wall follows the contour and its
     * top with it.
     * <p>
     * Each column's own blocks are taken out from its foot up and set back down the drop, so the piece's lowest course
     * stands in that column's top ground block and its highest course follows. Only the piece's own block names move: a
     * trunk or a boulder standing in the column is left for the sweep that follows. A block entity would not move with
     * its block, so the pieces this is asked of are the plain run and the bastion, which carry none.
     */
    private static void drape(ServerLevel level, BlockPos corner, Vec3i size, int base, int[] grounds,
                              Set<String> own) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos there = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dz = 0; dz < size.getZ(); dz++) {
                int ground = grounds[dx * size.getZ() + dz];
                if (ground == Integer.MIN_VALUE) continue;
                int drop = base - ground;
                if (drop <= 0) continue;
                int x = corner.getX() + dx;
                int z = corner.getZ() + dz;
                for (int dy = 0; dy < size.getY(); dy++) {
                    cursor.set(x, base + dy, z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    if (!own.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) continue;
                    level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                    there.set(x, base + dy - drop, z);
                    level.setBlock(there, state, 2);
                }
            }
        }
    }

    /**
     * Lays the walls written down as contours in {@link Contours#lines()}, in the world's own ground.
     * <p>
     * A line is numbers, not blocks: its rim is traced out of the ground this world makes, so a wall recorded once stands
     * in every world and cannot go stale when the country is made again. The pass is asked only when the owner walks near
     * the line - near its middle, at the reach a ring is asked from - and a line is stood once a world: {@link
     * ContourMarks} keeps the note, so a wall that stood last night is not laid again on the next visit. A recorded wall
     * is the owner's own design, so it stands inside the ground he lays by hand as well - nothing there is skipped but the
     * room a tower takes.
     */
    private static void contours(ServerLevel level, ServerPlayer player) {
        for (Contours.Line line : Contours.lines()) {
            // A line stands as one wall, so it is set off from its own middle and at the reach a ring is set off from, and
            // not from the two points it is walked between. Read from the points, the curtain's window was a 136 by 130 box
            // on the crag's north side at 4,339..4,475 by -8,185..-8,056: the wall waited for a walk to that one side, and
            // the owner walked the whole perimeter before it appeared. A ring was never like this, because its one point
            // stands for the whole rim.
            int middleX = (line.fromX() + line.toX()) / 2;
            int middleZ = (line.fromZ() + line.toZ()) / 2;
            if (!within(player, middleX - Contours.RING_REACH, middleZ - Contours.RING_REACH,
                    middleX + Contours.RING_REACH, middleZ + Contours.RING_REACH)) continue;
            if (ContourMarks.stands(level, line.name())) continue;
            BlockPos from = new BlockPos(line.fromX(), line.level() + 1, line.fromZ());
            BlockPos to = new BlockPos(line.toX(), line.level() + 1, line.toZ());
            BlockPos via = line.viaX() == Contours.NONE ? null
                    : new BlockPos(line.viaX(), line.level() + 1, line.viaZ());
            Contours.Trace trace = Contours.trace(level, from, to, via, line.level(), line.inset(), line.thickness());
            if (trace.problem() != null) {
                // A recorded wall the ground will not give a rim to is a wall that never appears and a player who cannot
                // tell why, so the reason is said once a pass rather than swallowed here.
                LOGGER.warn("Wall {} is not traced at {}: {}", line.name(), line.level(), trace.problem());
                continue;
            }
            BlockPos gateAtPoint = line.gateX() == Contours.NONE ? via
                    : new BlockPos(line.gateX(), line.level() + 1, line.gateZ());
            int gateAt = gateAtPoint == null || line.gate() <= 0
                    ? -1 : Contours.gateAt(trace.stops(), gateAtPoint.getX(), gateAtPoint.getZ());
            List<BlockState> stones = Contours.stonesOf(line.stones());
            Contours.Crown crown = line.crown();
            Contours.Trim trim = new Contours.Trim(line.gate(), gateAt, line.arch(), line.steps(), crown,
                    Contours.stairsOf(stones),
                    crown == Contours.Crown.SLAB ? Contours.slabsOf(stones) : stones);
            List<Integer> towers = line.towers()
                    ? Contours.towerSpots(trace.stops().size(), gateAt, line.gate(), line.height(), line.steps())
                    : List.of();
            // The only columns a recorded wall leaves alone are the room its towers take.
            Predicate<BlockPos> room = towers.isEmpty()
                    ? column -> false : Contours.inTowers(trace.stops(), towers, line.thickness());
            Contours.lay(level, trace.stops(), line.height(), line.thickness(), stones, room, trim);
            Contours.towers(level, trace.stops(), towers, line.thickness(), column -> false);
            Contours.flights(level, trace.stops(), line.height(), line.thickness(), stones, trim, room);
            ContourMarks.stood(level, line.name());
        }
    }

    /**
     * Lays the rings written down as contours in {@link Contours#rings()}: walls that close on themselves.
     * <p>
     * A ring is read from its one point, so the whole window that point is read in counts as near: the ring stands in one
     * pass when the owner walks into it, not column by column as he walks round it. Like a line it is numbers, not blocks,
     * and it is stood once a world, by the mark {@link ContourMarks} keeps. Its towers are found for a wall that closes, so
     * none stands on its first and last columns, which stand side by side.
     */
    private static void rings(ServerLevel level, ServerPlayer player) {
        for (Contours.Ring ring : Contours.rings()) {
            if (!within(player, ring.x() - Contours.RING_REACH, ring.z() - Contours.RING_REACH,
                    ring.x() + Contours.RING_REACH, ring.z() + Contours.RING_REACH)) continue;
            if (ContourMarks.stands(level, ring.name())) continue;
            BlockPos point = new BlockPos(ring.x(), ring.level() + 1, ring.z());
            Contours.Trace trace = Contours.trace(level, point, point, null, ring.level(), ring.inset(),
                    ring.thickness(), true);
            if (trace.problem() != null) continue;
            int gateAt = ring.gate() <= 0 ? -1 : Contours.gateAt(trace.stops(), ring.gateX(), ring.gateZ());
            List<BlockState> stones = Contours.stonesOf(ring.stones());
            Contours.Crown crown = ring.crown();
            Contours.Trim trim = new Contours.Trim(ring.gate(), gateAt, ring.arch(), ring.steps(), crown,
                    Contours.stairsOf(stones),
                    crown == Contours.Crown.SLAB ? Contours.slabsOf(stones) : stones);
            List<Integer> towers = ring.towers()
                    ? Contours.towerSpots(trace.stops().size(), gateAt, ring.gate(), ring.height(), ring.steps(), true)
                    : List.of();
            Predicate<BlockPos> room = towers.isEmpty()
                    ? column -> false : Contours.inTowers(trace.stops(), towers, ring.thickness());
            Contours.lay(level, trace.stops(), ring.height(), ring.thickness(), stones, room, trim);
            Contours.towers(level, trace.stops(), towers, ring.thickness(), column -> false);
            Contours.flights(level, trace.stops(), ring.height(), ring.thickness(), stones, trim, room);
            ContourMarks.stood(level, ring.name());
        }
    }

    /** The key a piece is remembered under for this session: what it is, where its corner is, and how it is turned. */
    private static String laidKey(String structure, BlockPos corner, Rotation turn) {
        return structure + "@" + corner.getX() + "," + corner.getY() + "," + corner.getZ() + ":" + turn;
    }

    /** Lays the terraces: the one list a pin cannot name, piece by piece and at fixed heights. */
    private static void terraces(ServerLevel level, ServerPlayer player) {
        for (Terrace terrace : TERRACES) {
            BlockPos corner = terrace.corner();
            // The terraces are inside the ground the owner is laying by hand, so none of them is raised.
            if (byHand(corner.getX(), corner.getZ())) continue;
            // A terrace line is built ground, so its pieces stand at fixed heights and are never turned.
            Piece piece = measure(level, terrace.structure(), Rotation.NONE);
            if (piece == null) continue;
            if (!within(player, corner, piece.size())) continue;
            lay(level, terrace.structure(), piece, corner, Rotation.NONE,
                    terrace.building() ? UNDERPIN_MAX : 0, terrace.building());
        }
    }

    /**
     * Puts what belongs at a building that is already standing, for a world that raised it before any of it
     * existed: the man at a camp, the animal at the ruin and the stone beside the door. All three refuse to be
     * placed twice - one keeper a camp, one steed a ruin, a stone never stood over - so asking on every approach
     * cannot multiply them.
     */
    private static void dress(ServerLevel level, Site site, ServerPlayer player) {
        // A build that brought its own dressing is left exactly as it was laid: no ground swept off it, nobody stood
        // at it, no stone by its door. Its doorway is still kept clear, on every approach, so a world that raised it
        // before this pass existed is walked into rather than walked round.
        if (SELF_DRESSED.contains(site.structure())) {
            Vec3i grown = footprint(level, site.structure());
            if (grown != null) {
                BlockPos corner = site.centre().offset(-grown.getX() / 2, 0, -grown.getZ() / 2);
                if (HIGH_FELLS.equals(site.structure())) {
                    if (MOUTH_OPENED.add(site.structure())) openHighFells(level, corner);
                } else {
                    clearMouth(level, corner, seatFor(level, site.structure(), grown));
                }
                // The Moria east gate's Watchers are kept whole on approach: a stone a player breaks is put back,
                // and a world that stood the gate before the stones existed gets its row.
                if (MORIA_EAST_GATE.equals(site.structure())) eastWatchers(level, corner);
            }
            return;
        }
        Vec3i size = footprint(level, site.structure());
        if (size == null) return;
        BlockPos corner = site.centre().offset(-size.getX() / 2, 0, -size.getZ() / 2);
        Seat seat = seatFor(level, site.structure(), size);
        // Once a session, a build already standing has its ground swept the way a new one does: a world raised before
        // this pass existed is the world with a hill over its camps, and walking up to one is reason enough to fix it.
        if (SWEPT.add(site.structure())) sweep(level, corner, size, site.structure(), false);
        Body body = site.keeper() ? Body.KEEPER : bodyFor(site.structure());
        if (body == Body.KEEPER) standKeeper(level, corner, size, seat, site.structure());
        if (body == Body.STEED) standSteed(level, corner, size, seat, site.structure());
        stoneAt(level, corner, size, seat, site.structure(), player);
        people(level, corner, size, site.structure());
    }

    /**
     * The nearest ground to the written spot that will take a building of this size, or null when none
     * of it will. The rings are tried nearest first, and the step between them grows with the building,
     * so a castle is not searched for at tent-sized intervals.
     */
    @Nullable
    private static Plane locate(ServerLevel level, BlockPos written, int wide, int deep, int bed, Seat seat,
                                @Nullable Door own) {
        int step = Math.max(8, Math.max(wide, deep) / 4);
        int reach = Math.max(SEARCH_REACH, Math.max(wide, deep));
        int drop = ArdaSurvey.dropAllowed(wide, deep);
        Plane best = null;
        for (int ring = 0; ring * step <= reach; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    BlockPos spot = written.offset(dx * step, 0, dz * step);
                    // Both ends of the footprint, not just the near one: a site may now stand a
                    // hundred blocks from the spot the page named, and a block written into an
                    // unloaded chunk is dropped without a word - half a hilltop is worse than none.
                    if (!level.hasChunkAt(spot) || !level.hasChunkAt(spot.offset(wide, 0, deep))) continue;
                    Plane plane = plane(level, spot, wide, deep, bed, seat, own);
                    if (plane == null) continue;
                    if (plane.relief() <= drop) return plane;
                    // Ground that is only mostly level is still ground. A refuse here left a page
                    // waiting on a hilltop that was never going to stand, and the alternative is
                    // what the building does everywhere else: stand on the highest column and let
                    // the hill show through what it left empty. So the search keeps the gentlest
                    // spot it has seen and hands that back rather than nothing at all.
                    if (best == null || plane.relief() < best.relief()) best = plane;
                }
            }
        }
        return best;
    }

    /**
     * Ground a footprint would stand on: where it stands, and how far the ground under it falls away from
     * its highest column to its lowest. The falling away is reported rather than refused so that the
     * search can pick the gentlest spot it found instead of coming back empty handed.
     */
    private record Plane(BlockPos corner, int relief) {
    }

    /**
     * How deep a building is set into its ground, and which way its way in opens: never less than
     * {@code floor}, and never more than {@code cap}. A house asks for no floor and takes half the drop
     * under it; the cave asks to be buried by its grass line rather than seated on its base.
     * <p>
     * The door numbers are the cut's own: the column on the footprint's edge that is the doorway, the layer
     * its sill sits on, and the direction the gap opens onto the outside. Everything that has to know which
     * way a building faces is measured from them - the seat, the man at the fire, the stone beside the door -
     * so a build's facing is read from its entrance rather than written down a second time.
     */
    private record Seat(int floor, int cap, int doorX, int doorZ, int doorY, Direction front) {
        /** Whether this building knows where its door is, and is seated by that ground rather than by its own. */
        boolean doorway() {
            return doorY >= 0;
        }
    }

    /**
     * Which seat a structure wants, by the one thing that differs about it. The crag is the mod's only
     * build whose lower half is rock meant to be underground; every other piece - hall, tent, house,
     * arena - sits on its ground, and says so by asking for no floor at all.
     */
    /** The crag the nth asking of the stone is made in, and the last of them for any asking past it. */
    public static String caveAt(int asked) {
        return CAVE_VARIANTS.get(Math.max(0, Math.min(CAVE_VARIANTS.size() - 1, asked)));
    }

    /**
     * Every crag the campaign cuts: the stone's three, and Matuna's lair with them. A crag is the mod's one build with
     * rock for a lower half, so all of them are buried in their ground rather than seated on it - and the lair that was
     * not in this list was seated like a hall, its skirt standing above the hill and its grass line six blocks higher
     * than the ground it had been dropped on, because nobody had told the seating that the fourth hill was the same
     * kind of build.
     */
    private static final Set<String> CRAGS = Set.of(TROLL_CAVE, TROLL_CAVE_2, TROLL_CAVE_3, TROLL_CAVE_4);

    /** Whether a template is one of the campaign's crags, which are buried in their ground, not seated on it. */
    public static boolean isCave(String structure) {
        return CRAGS.contains(structure);
    }

    private static Seat seatFor(ServerLevel level, String structure, Vec3i size) {
        Seat door = DOORWAYS.get(structure);
        if (door != null) return door;
        if (!isCave(structure)) return ON_SURFACE;
        int crown = CROWNS.computeIfAbsent(structure, key -> crownOf(level, key, size));
        Mouth mouth = CRAG_MOUTHS.get(structure);
        // A file that will not read, or a crag whose way in nobody has measured, leaves it on its ground rather than
        // sunk on a guess: a hill standing too high can be walked into, and one sunk by a number nobody measured cannot
        // be found at all.
        if (mouth == null || crown < 0) return ON_SURFACE;
        // The way in is the datum, not the crown. The seat is measured from the mouth's floor, so that floor comes down
        // at the ground outside it and a player walks off the hillside straight into the tunnel; seated by the crown
        // instead, the tunnel is buried by the hill's own height and the crag is one nobody can enter. The crown is the
        // cap - the most a crag may ever be set into its ground.
        return new Seat(0, crown + 1, mouth.x(), mouth.z(), mouth.floor(), mouth.front());
    }

    /** The highest block a crag's file draws, or -1 when the file cannot be read. */
    private static int crownOf(ServerLevel level, String structure, Vec3i size) {
        Drape.Outline lines = Drape.outline(level, structure, size, false);
        if (lines == null) return -1;
        int crown = -1;
        for (int top : lines.roof()) {
            if (top != Integer.MIN_VALUE) crown = Math.max(crown, top);
        }
        return crown;
    }

    /**
     * The ground a building of this size would stand on, or null when the footprint is not ground at all.
     * <p>
     * Every column has to reach solid, dry ground, and the height it is built at is read from the highest and the
     * lowest of them: the build is set into the ground by its own bed, which is a third of its height at the most, so
     * that the ground comes up round its foot without burying a small hall - see {@link #BURY_MAX},
     * {@link #BASE_OPENING} and {@link #ownDoor}.
     * <p>
     * Large buildings are sampled on a stride, since a castle is thousands of columns and the ground under
     * one is not going to change between two adjacent ones in any way that matters.
     */
    @Nullable
    private static Plane plane(ServerLevel level, BlockPos spot, int wide, int deep, int bed, Seat seat,
                               @Nullable Door own) {
        return plane(level, spot, wide, deep, bed, seat, Rotation.NONE, own);
    }

    /**
     * The same plane for a piece laid turned: a seat's door is written in the template's own blocks, so its column has
     * to turn with the piece before it is looked for in the world. Everything else about the plane - the ground under
     * the footprint and the sink - is the same, because the footprint is the same rectangle either way.
     */
    private static Plane plane(ServerLevel level, BlockPos spot, int wide, int deep, int bed, Seat seat,
                               Rotation turn, @Nullable Door own) {
        int stride = Math.max(1, Math.max(wide, deep) / 24);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int low = Integer.MAX_VALUE;
        int high = Integer.MIN_VALUE;
        for (int dx = 0; dx < wide; dx += stride) {
            for (int dz = 0; dz < deep; dz += stride) {
                int height = ground(level, spot.getX() + dx, spot.getZ() + dz, cursor);
                if (height == Integer.MIN_VALUE) return null;
                low = Math.min(low, height);
                high = Math.max(high, height);
            }
        }
        int sink;
        if (seat.doorway()) {
            // The doorway's own column is measured, and the template's sill laid level with what it opens
            // onto. ground() answers with the first air over a column, so that column's surface is one below
            // its answer, and the sill block sits on top of it.
            int doorX = turnedOffset(seat.doorX(), seat.doorZ(), wide, deep, turn)[0];
            int doorZ = turnedOffset(seat.doorX(), seat.doorZ(), wide, deep, turn)[1];
            int sill = ground(level, spot.getX() + doorX, spot.getZ() + doorZ, cursor);
            if (sill == Integer.MIN_VALUE) return null;
            sink = Math.min(seat.cap(), Math.max(0, high - (sill - 1 - seat.doorY())));
        } else {
            // Half the drop under the footprint, so the plinth it would have stood on is halved and the
            // ground rises around its base. Bounded, because a castle on a hillside still has to keep its
            // door above the ground it opens onto, and flat ground has nothing to sink into at all.
            // The lowest ground under the footprint, not the highest - but only as deep as the build can take being
            // buried: a third of its own height, a door course for a piece whose way in is not a door, and never deeper
            // than keeps its own door's sill on the ground. Seated on the high column a build stands on a plinth of fill
            // the height of the fall under it, the square base the owner saw on 9 December 2026; bedded the whole fall,
            // a small hall on a bank went in up to its roof.
            int allowed = bed;
            if (own != null) {
                // A build whose way in nobody wrote into DOORWAYS still has its doors in its own file: the lowest of
                // them is a course that must stay above the ground it opens onto, so the bed is only as deep as that
                // allows. This seats the barracks and the storehouse by their own door instead of by a number somebody
                // chose, and it costs nothing for a build with no door - that one takes the full bed.
                int[] at = turnedOffset(own.x(), own.z(), wide, deep, turn);
                int sill = ground(level, spot.getX() + at[0], spot.getZ() + at[1], cursor);
                if (sill == Integer.MIN_VALUE) return null;
                allowed = Math.min(allowed, Math.max(0, high - (sill - 1 - own.y())));
            }
            sink = Math.min(allowed, Math.max(seat.floor(), high - low));
        }
        return new Plane(new BlockPos(spot.getX(), high - sink, spot.getZ()), high - low);
    }

    /**
     * The top of the ground in one column, with whatever is growing on it discounted.
     * <p>
     * A heightmap answers with the top of the world, and the top of the world in a wood is a trunk: a
     * forest footprint therefore measured as a cliff from trunk to grass and no building of any size
     * could be seated in one, which is exactly what a hilltop in the trees kept hitting. Walking down
     * past the wood answers what the column is actually made of. Anything that is not ground - open air,
     * water, a column buried in stone - comes back as {@link Integer#MIN_VALUE}.
     */
    private static int ground(ServerLevel level, int x, int z, BlockPos.MutableBlockPos cursor) {
        return ground(level, x, z, cursor, Set.of());
    }

    /**
     * {@link #ground} with a piece's own block names, which are stepped down through as well.
     * <p>
     * A plot laid on its own roof reads the roof as the hill, so the pieces a plot is made of are read through on the
     * way down. The country's own earth is never read through, or a stone-walled piece in rocky ground would sink until
     * it met the first course that was not its own.
     */
    private static int ground(ServerLevel level, int x, int z, BlockPos.MutableBlockPos cursor, Set<String> own) {
        int height = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        for (int guard = 0; guard < 96; guard++) {
            cursor.set(x, height - 1, z);
            BlockState state = level.getBlockState(cursor);
            // Water is not ground and is not walked down past: a footprint in a river is a footprint in a river, and
            // a building meant for that bank has to be re-pinned rather than sunk to the bed of it.
            if (!level.getFluidState(cursor).isEmpty()) return Integer.MIN_VALUE;
            // What grows on the ground is not the ground. A heightmap answers with the top of a flower, so a footprint
            // that read one as a cliff refused a whole meadow - which is what stopped two of the three crags being
            // raised at their pins, a crag's footprint being wide enough that some column of any meadow has a tuft on
            // it. Wood and anything with no collision at all are stepped down through, so the answer is the earth the
            // column is actually made of. A plot's own blocks are stepped through too, unless they are earth.
            boolean piece = !own.isEmpty()
                    && own.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())
                    && !earth(state);
            if (state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)
                    || state.getCollisionShape(level, cursor).isEmpty() || piece) {
                height--;
                continue;
            }
            if (!state.isSolid()) return Integer.MIN_VALUE;
            cursor.setY(height);
            if (!level.getFluidState(cursor).isEmpty()) return Integer.MIN_VALUE;
            return height;
        }
        return Integer.MIN_VALUE;
    }

    /** The names a template is made of, kept so a plot's ground can be read past a copy of the piece. */
    private static final Map<String, Set<String>> OWN_BLOCKS = new HashMap<>();

    private static Set<String> ownBlocks(ServerLevel level, String structure) {
        return OWN_BLOCKS.computeIfAbsent(structure, key -> {
            Identifier id = Identifier.tryParse(key);
            if (id == null) return Set.of();
            Set<String> names = new HashSet<>();
            for (Cell cell : cellsOf(level, id)) names.add(cell.block());
            return Set.copyOf(names);
        });
    }

    /** Whether a block is the country's own earth, which is never read through as a build's own. */
    private static boolean earth(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.SAND);
    }

    /**
     * Why a footprint would not stand on a spot, for the log: the first column that is not ground, and what is there.
     * <p>
     * Asked only when a pin has refused a build, so the sweep costs nothing in the ordinary case and the note is a
     * note rather than a second walk. "Re-pin it" without saying what refused it is a report that takes the scout
     * back up the hill to look at a column they have already stood on.
     */
    private static String refusal(ServerLevel level, BlockPos spot, int wide, int deep, Seat seat) {
        int stride = Math.max(1, Math.max(wide, deep) / 24);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < wide; dx += stride) {
            for (int dz = 0; dz < deep; dz += stride) {
                int x = spot.getX() + dx;
                int z = spot.getZ() + dz;
                if (ground(level, x, z, cursor) != Integer.MIN_VALUE) continue;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                return x + ", " + z + " is " + level.getBlockState(new BlockPos(x, top, z)).getBlock().getName().getString()
                        + " at " + top;
            }
        }
        if (seat.doorway()) {
            int x = spot.getX() + seat.doorX();
            int z = spot.getZ() + seat.doorZ();
            if (ground(level, x, z, cursor) == Integer.MIN_VALUE) {
                return "the door's own column " + x + ", " + z + " is not ground";
            }
        }
        return "the ground under it could not be measured";
    }

    /**
     * Whether every chunk the footprint covers is loaded, asked at the two opposite corners: a footprint
     * is a rectangle, so the pair that is furthest apart is the furthest anything can be.
     */
    /** The same question asked of the footprint's own corners, which is what a build laid from its corner needs. */
    private static boolean chunksLoaded(ServerLevel level, BlockPos corner, int wide, int deep) {
        return level.hasChunkAt(corner) && level.hasChunkAt(corner.offset(wide, 0, deep));
    }

    private static boolean chunksLoaded(ServerLevel level, BlockPos centre, Vec3i size) {
        int halfW = size.getX() / 2 + 1;
        int halfD = size.getZ() / 2 + 1;
        return level.hasChunkAt(centre.offset(-halfW, 0, -halfD))
                && level.hasChunkAt(centre.offset(halfW, 0, halfD));
    }

    /**
     * Opens every chunk a box touches, so a long pinned build has the ground under all of it at once.
     * <p>
     * {@link #chunksLoaded} asks for the whole footprint to be loaded already, which a build longer than the
     * player's view can never satisfy from either end: the Moria exit is 378 blocks (24 chunks) from the Dimrill
     * doorway to the cutting's end, and a view of 12 chunks from the doorway stops eleven chunks short of the far
     * end. The chunks are opened only once a player is within {@link #BUILD_REACH} of the footprint, as a cut or a
     * hold opens its own before laying.
     */
    private static void openChunks(ServerLevel level, BlockPos low, int wide, int deep) {
        for (int cx = low.getX() >> 4; cx <= (low.getX() + wide) >> 4; cx++) {
            for (int cz = low.getZ() >> 4; cz <= (low.getZ() + deep) >> 4; cz++) {
                level.getChunk(cx, cz);
            }
        }
    }

    /**
     * Whether every chunk under a recorded build is loaded, so that a look at its blocks is an answer.
     * <p>
     * {@link #standingBlocks} has to answer "still standing" when it cannot see, which is right for a record nobody
     * can check yet and wrong as a once-a-session verdict: the record would then be trusted for the rest of the
     * session. Ask this before the record is spent, and a footprint still half in the fog waits for a look that can
     * see all of it.
     */
    private static boolean footprintLoaded(ServerLevel level, Site site) {
        Vec3i size = footprint(level, site.structure());
        if (size == null) return true;
        BlockPos corner = site.centre().offset(-size.getX() / 2, 0, -size.getZ() / 2);
        return chunksLoaded(level, corner, size.getX(), size.getZ());
    }

    /**
     * Puts ground back under the building, the way a village does: a column the floor has been lifted
     * clear of is filled from the building's own base down to the ground it was lifted off, so a tent on
     * a bank stands on earth rather than on stilts with the water showing under one wall.
     * <p>
     * Air and water are both filled, because a building beside a shore is standing in the water it was
     * built beside, and a wall with a hole under it is worse than a wall with a bank under it. The
     * filling stops at the first solid block, so nothing is put where ground already is, and it gives up
     * after the layers it was given rather than hanging a plinth a long way down off a building that is
     * on a cliff.
     */
    /** How far in front of a self-dressed build's door the hill is cleared, how wide the opening is, and how tall. */
    private static final int MOUTH_OUT = 6;
    private static final int MOUTH_WIDE = 5;
    private static final int MOUTH_TALL = 6;

    /** Which self-dressed builds this session has already had their carved air opened, once a visit. */
    private static final Set<String> MOUTH_OPENED = new HashSet<>();

    /** The High Fells' doorway, in its turned file: its column along z, its first air course, and the drape's reach. */
    private static final int HIGH_FELLS_DOOR_Z = 5;
    private static final int HIGH_FELLS_FLOOR = 62;
    private static final int HIGH_FELLS_MOUTH_OUT = 3;
    private static final int HIGH_FELLS_MOUTH_DEEP = 3;
    private static final int HIGH_FELLS_MOUTH_TALL = 2;

    /**
     * Opens the High Fells out of the mountain it is embedded in, and keeps its doorway clear.
     * <p>
     * The template stores only solid blocks, not the air of its rooms, stair shaft and doorway, and a missing cell is
     * not laid over the ground: in rock it stays rock. So every cell the file leaves empty is cleared to air - the
     * rooms and stairs inside the tower and the opening passage in its west face - and a drape box at the doorway
     * column is kept open three blocks out in front of the face and three blocks into the mountain, at the two courses
     * of the opening. That is what the owner asked for on 18 December 2026, so a seed whose ground stands a little
     * higher or throws the wall a little forward still finds the way in open.
     */
    private static void openHighFells(ServerLevel level, BlockPos corner) {
        Identifier id = Identifier.tryParse(HIGH_FELLS);
        if (id == null) return;
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) return;
        Vec3i size = template.getSize();
        List<Cell> cells = cellsOf(level, id);
        if (size.getX() <= 0 || size.getZ() <= 0 || cells.isEmpty()) return;
        boolean[][][] filled = new boolean[size.getX()][size.getY()][size.getZ()];
        for (Cell cell : cells) {
            if (cell.x() >= 0 && cell.x() < size.getX() && cell.y() >= 0 && cell.y() < size.getY()
                    && cell.z() >= 0 && cell.z() < size.getZ()) {
                filled[cell.x()][cell.y()][cell.z()] = true;
            }
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) {
            for (int dy = 0; dy < size.getY(); dy++) {
                for (int dz = 0; dz < size.getZ(); dz++) {
                    if (filled[dx][dy][dz]) continue;
                    cursor.set(corner.getX() + dx, corner.getY() + dy, corner.getZ() + dz);
                    if (!level.getBlockState(cursor).isAir()) level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        int doorX = corner.getX();
        int doorZ = corner.getZ() + HIGH_FELLS_DOOR_Z;
        int floor = corner.getY() + HIGH_FELLS_FLOOR;
        for (int out = -HIGH_FELLS_MOUTH_OUT; out < HIGH_FELLS_MOUTH_DEEP; out++) {
            for (int up = 0; up < HIGH_FELLS_MOUTH_TALL; up++) {
                cursor.set(doorX + out, floor + up, doorZ);
                if (!level.getBlockState(cursor).isAir()) level.setBlock(cursor, Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }

    /**
     * Clears the hill out of a self-dressed build's doorway, so the place reads as part of the ground and still has a
     * way in.
     * <p>
     * A build like the shelter camp is cut with its own shell, which is the point of it: it is meant to look like an
     * outcrop somebody found. Sweeping the ground over the whole shell would cut the outcrop away as well, so this
     * clears the one place the build must be open - a box in front of the door's own column, at the sill and the
     * courses over it, wide enough to walk a body through. Nothing inside the template is touched, and nothing on the
     * ground the player stands on: the clearing starts one block out from the door and one course above the sill.
     */
    private static void clearMouth(ServerLevel level, BlockPos corner, Seat seat) {
        if (!seat.doorway()) return;
        Direction front = seat.front();
        BlockPos mouth = corner.offset(seat.doorX(), 0, seat.doorZ());
        int sill = corner.getY() + seat.doorY();
        for (int across = -MOUTH_WIDE; across <= MOUTH_WIDE; across++) {
            for (int out = 1; out <= MOUTH_OUT; out++) {
                BlockPos column = mouth.relative(front, out).relative(front.getClockWise(), across);
                for (int up = 0; up < MOUTH_TALL; up++) {
                    BlockPos at = column.atY(sill + up);
                    if (level.getBlockState(at).isAir()) continue;
                    level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }

    /**
     * Puts ground under a build, of the ground's own kind, and steps the edge of it out into the country.
     * <p>
     * The fill under a building used to be dirt, whatever the build stood on: a camp on stone, a hall on grass and a
     * tower on gravel all stood on the same brown plinth, and its square edge showed where the ground had been made.
     * Each column is now filled with the block of its own top - the first solid block under the build's base - so the
     * plinth is grass where the ground is grass, stone where it is stone, and sand where the ground under it is sand.
     * The column is read before anything is written, so a column whose ground is further down than the fill may reach
     * gets no block at all rather than a hanging one.
     * <p>
     * The toe is the shape of the same fix: {@link #TOE_REACH} rings around the footprint, each a course lower than the
     * fill, each filled only as far down as {@link #TOE_DEPTH}, and each in the ground's own block. On flat ground the
     * ground is at the toe's own level and nothing is placed; on a bank the fill's face steps down two courses before
     * it meets the country.
     * <p>
     * Water and air are filled, and a solid block is what stops the fill, as before: the fill still never covers ground
     * that is already there.
     */
    public static void underpin(ServerLevel level, BlockPos corner, int wide, int deep, int layers) {
        underpin(level, corner, wide, deep, layers, true);
    }

    /**
     * {@link #underpin} with the toe left to the caller: a piece of a wall whose foot is laid once round the whole wall
     * is filled here and stepped by {@link #toe}, so its own box lays no lip of its own.
     */
    private static void underpin(ServerLevel level, BlockPos corner, int wide, int deep, int layers, boolean toe) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < wide; dx++) {
            for (int dz = 0; dz < deep; dz++) {
                fillColumn(level, cursor, corner, dx, dz, corner.getY() - 1, layers);
            }
        }
        if (!toe) return;
        for (int ring = 1; ring <= TOE_REACH; ring++) {
            int top = corner.getY() - 1 - ring;
            int reach = Math.min(layers, TOE_DEPTH);
            for (int dx = -ring; dx < wide + ring; dx++) {
                for (int dz = -ring; dz < deep + ring; dz++) {
                    // The inner rings are already filled, so only this ring's own border is walked.
                    if (dx > -ring && dx < wide + ring - 1 && dz > -ring && dz < deep + ring - 1) continue;
                    fillColumn(level, cursor, corner, dx, dz, top, reach);
                }
            }
        }
    }

    /**
     * Fills one column from {@code top} down to its ground, with the ground's own block.
     * <p>
     * The column is read first and written second, which is what makes the fill take the ground's kind: the first
     * solid block met is the column's top, and its state is the block every course above it gets. A column that meets
     * no solid block within {@code reach} courses is left alone - the ground there is a cliff or a pool with no floor,
     * and a fill that does not touch the ground is a hanging plinth, not a fix.
     * <p>
     * A plinth is ground, and what grows on the ground is not: a trunk, a canopy, a flower or a tuft can be the first
     * solid block under a build, and filling with it would build the plinth out of leaves or stand a column of wood
     * under a wall. Those columns take dirt instead, which is what the fill was before it learned the ground's kind.
     */
    private static void fillColumn(ServerLevel level, BlockPos.MutableBlockPos cursor, BlockPos corner,
                                   int dx, int dz, int top, int reach) {
        int x = corner.getX() + dx;
        int z = corner.getZ() + dz;
        int floor = top - reach + 1;
        BlockState skin = null;
        int ground = top;
        for (int y = top; y >= floor; y--) {
            cursor.set(x, y, z);
            BlockState state = level.getBlockState(cursor);
            if (state.isAir() || !state.getFluidState().isEmpty()) continue;
            skin = state.getBlock().defaultBlockState();
            ground = y;
            break;
        }
        if (skin == null) return;
        BlockState fill = grown(level, cursor, skin) ? Blocks.DIRT.defaultBlockState() : skin;
        for (int y = top; y > ground; y--) {
            level.setBlock(cursor.set(x, y, z), fill, Block.UPDATE_CLIENTS);
        }
    }

    /**
     * Whether a block is something growing on the ground rather than the ground: wood, leaves, or anything with no
     * collision at all, which is what a flower, a tuft and a sapling are. It is the same reading {@link #ground} walks
     * down past, so a plinth and a seat cannot disagree about what counts as earth.
     */
    private static boolean grown(ServerLevel level, BlockPos pos, BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES)
                || state.getCollisionShape(level, pos).isEmpty();
    }

    /**
     * The drape's own rules as a camp - or a hilltop's shoulder - declares them: the version a build that keeps a note
     * would record, so a changed ring reaches a world that already holds the build. Neither keeps a note yet - their
     * ground is swept afresh each session - so this is the declaration's own record of which rules it was written
     * under.
     */
    private static final int SWEEP_VERSION = 1;
    /** Which builds this session has already had their ground swept, so a standing one is swept once a visit. */
    private static final Set<String> SWEPT = new HashSet<>();
    /** Which pieces this session has already laid, so a second look does not seat a second copy. */
    private static final Set<String> LAID = new HashSet<>();
    /**
     * The regraded pieces this session has already found in the world or laid again, so the check that a road
     * noted on the grade is really there is walked once a session rather than on every look.
     */
    private static final Set<UUID> GRADED = new HashSet<>();
    /**
     * The spots a wall's lines stand at this session, by piece, plan corner and turn: the ground height each run was
     * measured on. Held the way {@link #LAID} holds what has been laid, so a standing wall costs a lookup and not a
     * scan of every column under every run on every pass. The ground is read once and the run stands where it stood.
     */
    private static final Map<String, Pins.Spot> WALKED = new HashMap<>();
    /** Which walls this session has had their whole-foot toe laid, so a standing wall is stepped once a visit. */
    private static final Set<String> TOED = new HashSet<>();

    /**
     * Carries the ground around a build to the build's own shape, and takes what grows over it.
     * <p>
     * A camp's drape is a declaration and nothing else: the pass is {@link Drape#dress}, the same one a country's
     * ground gets, and what a camp says about itself is the whole of the difference - a ring twelve blocks out, no
     * deck over its corner, no filling, and its own template's columns as its outline. This used to be a second copy
     * of that pass with its own numbers; a build that wants a longer ring, a floor lifted over its corner, or ground
     * built up as well as taken down now declares it rather than needing a pass written for it.
     * <p>
     * Water keeps its channel - a bank is not filled to a roofline - and a crag is left exactly as it is, a crag's
     * whole shape being the ground over it.
     * <p>
     * A hilltop is the one build here that does not take a camp's answer: its face is its own height, so a ring of
     * twelve met the fall outside it as a wall. It takes {@link #shoulder} instead.
     */
    public static void sweep(ServerLevel level, BlockPos corner, Vec3i size, String structure, boolean laid) {
        if (isCave(structure)) return;
        if (size.getX() <= 0 || size.getZ() <= 0) return;
        if (WEATHERTOP.equals(structure)) {
            shoulder(level, corner, size, structure);
            return;
        }
        if (TOWN_DRESSED.contains(structure)) {
            town(level, corner, size, laid, structure);
            return;
        }
        Drape.Outline outline = Drape.outline(level, structure, size, false);
        if (outline == null) return;
        Drape.dress(level, new Drape.Declaration("camp", structure, Drape.Box.of(corner, size),
                Drape.CAMP_REACH, 0, false, SWEEP_VERSION, outline));
    }

    /**
     * How far out a hilltop's foot is carried, in blocks.
     * <p>
     * Measured off the hill in `Michael Delving - 4`, not guessed: the build is seated at y 151 and its drawn edge
     * stands nought to five blocks over its base, while the country just outside the wall reads 140 to the north (the
     * owner's `3241, 146, -2813` side), 149 to the east, 148 to the west and 151 to the south. The north face is
     * therefore a twelve-block wall for a hundred and twenty-one blocks, and the east a wall of six. A ring of twelve
     * met that as a cliff, because {@link Drape#dress} caps a column at the wall's own height and eases back over the
     * ring: four blocks is a step, and the camp's declaration does not fill at all, so the wall stayed. Forty-eight is
     * the drop spent at about a third of a block per block walked - the slope {@link #APRON_SLOPE} calls a hillside -
     * with the ground at the wall meeting the hill's own edge instead of ending under it.
     */
    private static final int HILL_REACH = 48;

    /**
     * A hilltop's shoulder: the ground outside its walls built up to its edge and eased back to the country.
     * <p>
     * This is the same ground a camp gets, declared differently: a ring of {@link #HILL_REACH}, the ground filled as
     * well as cut (a camp only cuts, which is why the north face of the hill was a wall), and the template's own oaks
     * discounted so a tree on the summit does not carry the shoulder up into its crown. It goes through
     * {@link Drape#shoulder} rather than {@link Drape#dress} for two reasons: a footprint this wide is cut to four
     * blocks by the ordinary pass, and the hill's own footprint is not a ruin's ground to cut. A road runs through the
     * hill's south-east side in `Michael Delving - 4`, and the inside cut would have taken 736 of its blocks - stone,
     * cobbles, gravel, coarse dirt and path - out of a build that never laid them.
     * <p>
     * A world that raised the hill before this rule is dressed the next time the owner walks near it: {@link #dress}
     * sweeps a standing build once a session, so the wall in `Michael Delving - 4` is smoothed without raising the hill
     * again.
     */
    private static void shoulder(ServerLevel level, BlockPos corner, Vec3i size, String structure) {
        Drape.Outline hill = Drape.outline(level, structure, size, true);
        if (hill == null) return;
        Drape.shoulder(level, new Drape.Declaration("weathertop", structure, Drape.Box.of(corner, size),
                HILL_REACH, 0, true, SWEEP_VERSION, hill), HILL_REACH);
    }

    /**
     * How far the mound under Carn Dum's castle eases out, in blocks.
     * <p>
     * The shelf under the footprint stands at 152 and the base course is that same course, so the fill has little left
     * to do - it is kept for a pin walked off the shelf, where the ground under a corner can still fall away. At the
     * drape's own twelve a foot of twenty courses is a wall; twenty-four spends the drop at about a course a block at
     * the steepest and is flat by the far edge, which is a hill's foot and not a plinth's face.
     */
    private static final int CARN_MOUND_REACH = 24;

    /**
     * The mound Carn Dum's castle stands on: the ground under its footprint carried up to its base course, and out
     * into a ring that eases back to the plain.
     * <p>
     * The castle is {@link #SELF_DRESSED}, so nothing filled under it, and it is {@link #ON_THE_PIN}, so its base
     * course is the pin's own - the shelf's top, 152 - and no seat read the ground under it. Its file carries
     * twenty-seven courses of ground from that course - its own skirt - and a pin walked off the shelf, where the
     * ground under a corner falls away, would leave those courses over air: the town would read as floating on its own
     * edge. This is that fill.
     * <p>
     * It is a mound and not a plinth: {@link Drape#mound} never takes ground down, so the crag the town is set into
     * keeps its rock, and every course of the fill is the block the column's own ground is made of, so the hill's foot
     * is the plain's own coarse dirt and grass.
     */
    private static void mound(ServerLevel level, BlockPos corner, Vec3i size) {
        Drape.Declaration drape = Drape.declare(level, CARN_DUM_CASTLE, corner, size, CARN_MOUND_REACH);
        if (drape == null) {
            LOGGER.warn("Carn Dum's castle carries no outline, so the mound under it is not laid");
            return;
        }
        Drape.Counts counts = Drape.mound(level, drape);
        LOGGER.info("Carn Dum's castle: the mound under it stands from {} - {} column(s) filled to its base, the ring"
                + " {} out", corner.toShortString(), counts.filled(), CARN_MOUND_REACH);
    }

    /**
     * How far out a town's own ground is dressed, in blocks.
     * <p>
     * A village's shoulder rather than a city's ring. Twelve is where the Shire's village is dressed, and the ring's
     * sixty comes with the mountain planted over the build's own high points - the massif a city is cut into. A town
     * standing in a field wants the ground to meet its edge and be the country again a dozen blocks out; a hill laid
     * over a village's roofs is the one thing a village must not get.
     */
    private static final int TOWN_REACH = 12;

    /**
     * The templates dressed by the town pass rather than a camp's ring: the Small Medieval Village, and Stoneyford,
     * which is a walled village of a similar size and wants the same inside cut and twelve-block ring. Stoneyford
     * also gets a full sweep clear of its inside on the laying, through {@link Dressing#sweepInside}, because the
     * drape's own inside cut leaves the one- to two-block bank of country over its floor. Its ring stays twelve
     * blocks: a longer one would reach the Mirkwood trees standing thirteen to sixteen blocks off its south and
     * east edges, which the owner asked to keep when the site was pinned.
     */
    private static final Set<String> TOWN_DRESSED = Set.of(MEDIEVAL_VILLAGE, STONEYFORD);

    /**
     * A town's ground, dressed by the pass the Shire's village and Bree are dressed by.
     * <p>
     * The Small Medieval Village is one template rather than a cut, so it is handed to {@link Dressing} as one part:
     * the whole build at its own corner, a deck of nought because the piece's lowest course is the village's own
     * ground, its trees left out of the ring's shape so a bank is never laid into a canopy, and the ring a village's
     * twelve rather than a camp's four. What that pass does is what a camp's sweep cannot: the country standing over
     * the village inside its footprint comes off, a column of country beside a field is graded up to the field's own
     * edge, the ring meets the ground where the wall does and is the country again by the reach, and the drawing's
     * water stays in its channel instead of being filled to a roofline.
     * <p>
     * It runs whole in the one call, like the hill's shoulder: the ring is some hundred chunks, and a world that has
     * raised the town has to have its ground dressed before the player who walked up to it has gone. That is the same
     * short hitch the shoulder pays, and it is paid once a session per standing build.
     * <p>
     * The country's own trees are taken off on the laying and on the laying only. They are the country's because the
     * ground they stand in was the country when the town was laid, and a session's re-dress is not asked the same
     * question: the ground it walks is the town's own by then, and a player who plants a tree in a courtyard - or a
     * builder who raises a timber frame - has put it there, not the world. Clearing it on every approach would take
     * their work off the ground once a session, for ever.
     */
    private static void town(ServerLevel level, BlockPos corner, Vec3i size, boolean laid, String structure) {
        List<CityCommands.Part> parts = List.of(new CityCommands.Part(structure, 0, 0, 0,
                size.getX(), size.getZ(), size.getY()));
        CityCommands.Box box = CityCommands.Box.of(parts, corner);
        Dressing.Pieces pieces = Dressing.Pieces.ofStructure(level, structure);
        // The country's own trees first, and the drape second: a tree standing in the village is not the village, and
        // the inside cut passes over every leaf and log it meets - it has to, or it saws off the crowns the cut draws.
        // Clearing them before the ground is dressed also lets the dressing read the country rather than a canopy.
        // Only on the laying, though: a standing town's re-dress is not allowed to take off what a player put there.
        if (laid) {
            if (STONEYFORD.equals(structure)) {
                // Stoneyford's inside is swept clear: the drape's inside cut only takes country standing three or
                // more over the build, so the mud one or two courses over its floor stayed where it was and
                // covered the town's own grass and roads (owner's look, 19 December 2026). The sweep keeps every
                // cell the template draws and lifts the country off above, in its hollows and between its walls;
                // it takes the country's trees in the footprint with it, so untree is not asked again here.
                long swept = Dressing.sweepInside(level, CutCommands.folder(level), pieces, parts, corner, box);
                LOGGER.info("{}: {} blocks of the country came off inside the town", structure, swept);
            } else {
                int trees = Dressing.untree(level, CutCommands.folder(level), pieces, parts, corner, box);
                if (trees > 0) {
                    LOGGER.info("{}: {} blocks of the country's own trees came off the town", structure, trees);
                }
            }
        }
        Dressing.drape(level, CutCommands.folder(level), pieces, parts, corner, box, true, 0, TOWN_REACH);
    }

    /**
     * How far the shoulder is walked out from the walls, in blocks, before the ground is left to
     * itself. A ramp meets the hillside on its own long before this; the number is the guard against a
     * build on a mountainside spending a whole session on its own shoulder.
     */
    private static final int APRON_REACH = 128;

    /**
     * How steeply a shoulder may climb or fall, in blocks of height per block walked out from the
     * wall. About twenty-one degrees: a hillside a player will walk, where six blocks in one ring was
     * a wall with a step cut into its foot.
     */
    private static final double APRON_SLOPE = 0.4D;

    /** What one column of the shoulder came to, so a blend can be counted rather than only claimed. */
    private static final int UNTOUCHED = 0;
    private static final int CUT = 1;
    private static final int FILLED = 2;

    /**
     * What a shoulder came to, in columns: the ones cut down to the ramp's line, the ones built up to
     * it, and the ones that already stood on it. A city whose shoulder moved nothing at all is a city
     * that will read as a block cut out of the ground, so this is the number that says whether the
     * ground was blended or merely touched.
     */
    public record Apron(int cut, int filled, int left) {
    }

    /**
     * Blends the ground around a footprint into the level the build's own rim stands at, which a
     * template cannot do for itself: `beard_thin` and `beard_box` are worldgen jigsaw settings, read
     * while chunks generate, and never run on a structure laid at runtime. So the shoulder is built
     * here instead, as a ramp out from the walls.
     * <p>
     * It starts from {@link #rim} - the highest dry ground on the ring just outside the footprint -
     * rather than from the build's lowest corner. That corner is a number about the cut, not about the
     * country: on a hillside it is the downhill side's, and blending from it digs the uphill side away
     * into a canyon with the build in the bottom of it. Measured from the rim, the shoulder meets the
     * ground where the wall meets it, and the drop is spent at {@link #APRON_SLOPE} per block walked
     * out. The trade is the other side of the same coin: on ground that falls away, the low side is
     * filled up to the highest place the wall meets ground, so an uneven site terraces rather than
     * shelves. The ramp stops where it has met the ground it was walking toward, or at
     * {@link #APRON_REACH}, and water is left exactly as it was.
     */
    public static Apron apron(ServerLevel level, BlockPos corner, int wide, int deep, int base) {
        int[] counts = new int[3];
        int datum = rim(level, corner, wide, deep, base);
        int rings = reach(level, corner, wide, deep, datum);
        for (int ring = 1; ring <= rings; ring++) {
            for (int dx = -ring; dx <= wide + ring; dx++) {
                counts[side(level, corner, dx, -ring, datum, ring)]++;
                counts[side(level, corner, dx, deep + ring, datum, ring)]++;
            }
            for (int dz = -ring + 1; dz < deep + ring; dz++) {
                counts[side(level, corner, -ring, dz, datum, ring)]++;
                counts[side(level, corner, wide + ring, dz, datum, ring)]++;
            }
        }
        return new Apron(counts[CUT], counts[FILLED], counts[UNTOUCHED]);
    }

    /**
     * The level the shoulder starts from: the highest column of the ring just outside the walls that
     * is dry ground, or the build's own base when the whole ring is water.
     * <p>
     * Water is skipped on purpose. A build at the water's edge - a city with a river leaving it - has a
     * rim that is half channel, and the surface of a river is not the level a hillside is blended to.
     * A ring with nothing dry on it answers with the number the caller passed, so a site in a lake
     * behaves exactly as it did before there was a rim to read at all.
     */
    public static int rim(ServerLevel level, BlockPos corner, int wide, int deep, int fallback) {
        int highest = Integer.MIN_VALUE;
        for (int dx = -1; dx <= wide; dx++) {
            highest = Math.max(highest, dry(level, corner.getX() + dx, corner.getZ() - 1));
            highest = Math.max(highest, dry(level, corner.getX() + dx, corner.getZ() + deep));
        }
        for (int dz = 0; dz < deep; dz++) {
            highest = Math.max(highest, dry(level, corner.getX() - 1, corner.getZ() + dz));
            highest = Math.max(highest, dry(level, corner.getX() + wide, corner.getZ() + dz));
        }
        return highest == Integer.MIN_VALUE ? fallback : highest;
    }

    /** The top of a column when it is dry ground, or nothing when it is water or has no ground. */
    private static int dry(ServerLevel level, int x, int z) {
        int ground = height(level, x, z);
        if (ground <= level.getMinY()) return Integer.MIN_VALUE;
        return wet(level, x, ground, z) ? Integer.MIN_VALUE : ground;
    }

    /** Whether the block a column's height stands over is water, which the shoulder leaves alone. */
    private static boolean wet(ServerLevel level, int x, int ground, int z) {
        return !level.getBlockState(new BlockPos(x, ground - 1, z)).getFluidState().isEmpty();
    }

    /**
     * How many rings the ramp needs: the worst difference between the rim's level and the ground right
     * against the walls, divided by the slope a ring may spend, and two rings more so the ramp has met
     * the hillside rather than stopping a block short of it.
     */
    private static int reach(ServerLevel level, BlockPos corner, int wide, int deep, int datum) {
        int worst = 0;
        for (int dx = 0; dx <= wide; dx++) {
            worst = Math.max(worst, Math.abs(height(level, corner.getX() + dx, corner.getZ() - 1) - datum));
            worst = Math.max(worst, Math.abs(height(level, corner.getX() + dx, corner.getZ() + deep) - datum));
        }
        for (int dz = 1; dz < deep; dz++) {
            worst = Math.max(worst, Math.abs(height(level, corner.getX() - 1, corner.getZ() + dz) - datum));
            worst = Math.max(worst, Math.abs(height(level, corner.getX() + wide, corner.getZ() + dz) - datum));
        }
        int needed = (int) Math.ceil(worst / APRON_SLOPE) + 2;
        return Math.min(APRON_REACH, Math.max(needed, 4));
    }

    /**
     * A column's height, with its chunk opened first: a heightmap is only filled for a chunk the world
     * has opened, and the shoulder reads rings up to {@link #APRON_REACH} past the walls while the water
     * line reads {@link #WATER_REACH}. From the middle of a city this size that is well outside the
     * chunks a player keeps loaded, and ground out there reads as nothing - a blend written against a
     * datum that is not there. Laying a piece already opens its chunks the same way.
     */
    private static int height(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    /** One column of one ring, brought to where the ramp has got to by that ring. */
    private static int side(ServerLevel level, BlockPos corner, int dx, int dz, int datum, int distance) {
        int x = corner.getX() + dx;
        int z = corner.getZ() + dz;
        int ground = height(level, x, z);
        // Water keeps its channel: the shoulder is ground, and filling a river to the hillside would
        // put a shelf across water that was drawn to run out of the build.
        if (wet(level, x, ground, z)) return UNTOUCHED;
        int target = ramp(ground, datum, distance);
        if (target == ground) return UNTOUCHED;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // What the column was paved with, so a shelf cut into a grass hill keeps its grass instead of
        // showing the rock the blade went through.
        cursor.set(x, ground - 1, z);
        BlockState surface = level.getBlockState(cursor);
        boolean grassy = surface.is(Blocks.GRASS_BLOCK) || surface.is(Blocks.DIRT)
                || surface.is(Blocks.PODZOL) || surface.is(Blocks.MYCELIUM)
                || surface.is(Blocks.COARSE_DIRT);
        if (target < ground) {
            for (int y = ground - 1; y >= target; y--) {
                cursor.set(x, y, z);
                if (level.getBlockState(cursor).isAir()) continue;
                level.setBlock(cursor, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            cap(level, cursor, x, target, z, grassy, false);
            return CUT;
        }
        for (int y = ground; y < target; y++) {
            cursor.set(x, y, z);
            if (!level.getBlockState(cursor).isAir()) continue;
            level.setBlock(cursor, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        cap(level, cursor, x, target, z, grassy, false);
        return FILLED;
    }

    /** Puts the grass back on the top of a column the shoulder moved, where the hill had grass. */
    private static void cap(ServerLevel level, BlockPos.MutableBlockPos cursor, int x, int target, int z,
                            boolean grassy, boolean wet) {
        if (!grassy || wet) return;
        cursor.set(x, target - 1, z);
        BlockState top = level.getBlockState(cursor);
        if (top.isAir() || !top.getFluidState().isEmpty()) return;
        level.setBlock(cursor, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    /**
     * How far a water line is followed out from the wall, in blocks. A bank has to reach the ground the
     * water is going to land on, and the spring at the city's back stands 124 blocks over the shelf below
     * it, so this is longer than {@link #APRON_REACH}.
     */
    private static final int WATER_REACH = 160;

    /**
     * How fast a bank's bed falls, in blocks per block walked out. One in one is steep enough to be a
     * spillway rather than a hillside, and short enough that a hundred and twenty-four blocks of drop fit
     * inside {@link #WATER_REACH}.
     */
    private static final double WATER_FALL = 1.0D;

    /**
     * How far the water has to stand over the ground before a bank is built under it. The city's mouth
     * hangs eight blocks over the vale, which the branch falls on its own; a wall of dirt under that would
     * be a dam across the drawn river, not a way out.
     */
    private static final int WATER_HANG = 12;

    /**
     * What a water line came to: the outlets found on the walls, and the columns built out into a bank
     * under the ones that stood high enough to need it.
     */
    public record Spillway(int open, int filled) {
    }

    /**
     * Gives the build's own water somewhere to land, which the shoulder cannot.
     * <p>
     * The apron reads dry columns only - {@link #rim} drops a wet one from the datum and {@link #side}
     * leaves it exactly as it was - so where water leaves a wall the shoulder stops at the water's edge
     * and the ground outside keeps whatever height it had. At the city's mouth that is enough: the branch
     * falls eight blocks into a vale that is already at 74. At the spring it is not: its water leaves the
     * east wall at 239 over a shelf at 115, and with no ground under it the water just hangs there.
     * <p>
     * So this reads the water instead of the ground. Every column of the footprint's own edge that is
     * water is an outlet, and where that water stands more than {@link #WATER_HANG} blocks over the first
     * dry ground outside it, the ground is built up into a bank under it - a bed starting one block below
     * the water and falling at {@link #WATER_FALL} until it meets the ground, or at {@link #WATER_REACH}.
     * Nothing is cut and no wet column is touched: the shoulder cuts, and a spillway is a bank for water
     * that is already there.
     */
    public static Spillway waterline(ServerLevel level, BlockPos corner, int wide, int deep) {
        int[] filled = new int[1];
        int open = 0;
        for (int dx = 0; dx < wide; dx++) {
            if (spill(level, corner, dx, 0, 0, -1, filled)) open++;
            if (spill(level, corner, dx, deep - 1, 0, 1, filled)) open++;
        }
        for (int dz = 0; dz < deep; dz++) {
            if (spill(level, corner, 0, dz, -1, 0, filled)) open++;
            if (spill(level, corner, wide - 1, dz, 1, 0, filled)) open++;
        }
        return new Spillway(open, filled[0]);
    }

    /**
     * Builds one outlet's bank, and answers whether that column of the wall carried water at all.
     * <p>
     * The bed is measured from the first dry column past the water, so a channel that already runs some
     * way out of the build is not counted as fall: the bank starts where the water meets ground, one block
     * under the water, and comes down one block per block out until it reaches the ground.
     */
    private static boolean spill(ServerLevel level, BlockPos corner, int dx, int dz,
                                 int stepX, int stepZ, int[] filled) {
        int x = corner.getX() + dx;
        int z = corner.getZ() + dz;
        int top = height(level, x, z);
        if (!wet(level, x, top, z)) return false;
        int first = -1;
        int ground = 0;
        for (int out = 1; out <= WATER_REACH; out++) {
            int at = height(level, x + stepX * out, z + stepZ * out);
            if (wet(level, x + stepX * out, at, z + stepZ * out)) continue;
            first = out;
            ground = at;
            break;
        }
        // The water already has somewhere to go: at grade it runs away by itself, and a fall of a few
        // blocks is the river's own business rather than a wall to build a bank against.
        if (first < 0 || top - 1 - ground <= WATER_HANG) return true;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int out = first; out <= WATER_REACH; out++) {
            int ox = x + stepX * out;
            int oz = z + stepZ * out;
            int at = height(level, ox, oz);
            if (wet(level, ox, at, oz)) continue;
            int line = top - 1 - (int) Math.floor((out - first) * WATER_FALL);
            if (line <= at) break;
            for (int y = at; y < line; y++) {
                cursor.set(ox, y, oz);
                if (!level.getBlockState(cursor).isAir()) continue;
                level.setBlock(cursor, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            filled[0]++;
        }
        return true;
    }

    /**
     * Where the ramp has got to at a given distance from the wall: the build's own level, lifted or
     * dropped toward the ground no faster than {@link #APRON_SLOPE} allows, and the ground itself once
     * the ramp has reached it.
     */
    private static int ramp(int ground, int base, int distance) {
        double allowed = APRON_SLOPE * distance;
        if (ground > base + allowed) return (int) Math.floor(base + allowed);
        if (ground < base - allowed) return (int) Math.ceil(base - allowed);
        return ground;
    }

    /**
     * How far the walls of a site's building stand from its middle.
     * <p>
     * A body kept at a building is stood once the player is inside it, and the inside of a hall a
     * hundred and twenty blocks across is a long way from the numbers in its middle: measured to the
     * middle with a reach meant for a camp, nobody keeping the hold was ever stood at all.
     */
    public static double span(Level level, Site site) {
        if (!(level instanceof ServerLevel server)) return 0.0D;
        Vec3i size = footprint(server, site.structure());
        if (size == null) return 0.0D;
        return Math.sqrt((double) size.getX() * size.getX() + (double) size.getZ() * size.getZ()) / 2.0D;
    }

    /**
     * How close to the middle of a building counts as standing in it, which grows with the building.
     * <p>
     * It did not grow: a flat twelve blocks was measured against the middle of the footprint, which for
     * any building wider than a tent is further from its own walls than twelve blocks. A player who had
     * walked into the ruin they were sent to stood under its stone with the page still open, because the
     * middle being measured to was half a footprint away over their head. The template has the size the
     * rest of this class already judges ground by, so the reach is half of it plus a little: standing
     * anywhere inside the walls is standing in the place.
     */
    private static double foundReach(Level level, Site site) {
        double half = 0.0D;
        if (level instanceof ServerLevel server) {
            Vec3i size = footprint(server, site.structure());
            // The farthest point of a footprint from its middle is a corner, not the middle of its longer side:
            // a hold 122 by 183 puts its own gate 110 blocks from the middle, past the 95 half of its depth
            // would give, so a player standing at its door was outside the place the page named.
            if (size != null) {
                half = Math.sqrt((double) size.getX() * size.getX()
                        + (double) size.getZ() * size.getZ()) / 2.0D;
            }
        }
        return Math.max(12.0D, half + 4.0D);
    }

    /**
     * Puts somebody at the fire.
     * <p>
     * At a camp the campaign names after a man, that man is who is there: Elladan at Thorenhad, Barachen at his own
     * fire and Gloin at the pass camp, wearing the campaign's giver tags so the pages they hand and take are theirs,
     * and written into {@link Keepers} under the tag the line knows them by - so the line finds the body the world
     * stood rather than standing a second one beside it. At any other camp the keeper is an ordinary body of the
     * mod's folk
     * with a drawn name: a fire by the road is a place a player is sent to, and the man minding it is what makes
     * it one rather than what makes it another bench to take work from.
     */
    private static void standKeeper(ServerLevel level, BlockPos corner, Vec3i size, Seat seat, String structure) {
        // Who the camp is named after decides what is stood: the two Elves are men, and Gloin is a dwarf.
        Owner owner = CAMP_OWNERS.get(structure);
        Entity entity;
        if (owner != null && owner.dwarf()) {
            entity = TolkienEntities.ENTITY_TTM_DWARF.get().create(level, EntitySpawnReason.EVENT);
        } else {
            entity = TolkienEntities.ENTITY_TTM_HUMAN.get().create(level, EntitySpawnReason.EVENT);
        }
        if (!(entity instanceof Mob keeper)) return;
        // The building's own door decides where the man stands: two blocks outside it, on the ground the
        // road arrives on, rather than on the far side of the walls - which was the answer for a fair-weather
        // tent and put the keeper of Elladan's camp behind it.
        // The camp's own blocks first: a man stood at a camp that is not laid yet is a man standing in a hillside,
        // and the approach that finds the camp placed asks for him again. Then the marker, and then the ground the
        // camp's door opens onto - each one read for a column a body can actually stand in.
        if (!standsAt(level, structure, corner)) {
            LOGGER.info("Sites: no keeper at {} yet - its own blocks are not all standing at {}",
                    structure, corner.toShortString());
            return;
        }
        String pin = owner != null && !owner.stand().isEmpty() ? owner.stand() : structure + KEEPER_PIN;
        BlockPos marked = marker(level, pin);
        BlockPos stand = marked != null ? room(level, marked) : null;
        if (stand == null) {
            stand = room(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    outside(corner, size, seat)));
        }
        if (stand == null) {
            // No column near the door will take a body: a camp cut into a bank, or one whose ground has not been
            // swept yet. The next approach asks again rather than leaving a man inside the rock.
            LOGGER.info("Sites: no room for a keeper at {} beside {}", structure, corner.toShortString());
            return;
        }
        // A third marker in a row is an NPC's spot, so the ammolite it was written with is not left at the man's
        // feet: the body is what belongs there.
        if (level.getBlockState(stand).is(TolkienBlocks.BLOCK_AMMOLITE.get())) level.removeBlock(stand, false);
        // One keeper per fire, whichever player raised the camp. A site belongs to the player who took the page,
        // but the ground it names is the same for everybody, so two players arriving at the same camp both run the
        // build - and without this each of them would put a second man at it. A camp with a man's name on it wants
        // that man and no other: a nameless body stood there before he was drawn is a keeper to take away, not a
        // second one to keep standing beside him.
        List<Mob> minding = level.getEntitiesOfClass(Mob.class, new AABB(stand).inflate(KEEPER_REACH),
                found -> found.entityTags().contains(KEEPER_TAG)
                        || (owner != null && found.entityTags().contains(owner.tag())));
        // Before the keeper's own check, because a camp that already has its man still wants its company: this runs
        // on every approach, and it is the visit that finds the keeper already standing that has to fill the rest.
        if (owner != null) standCampFolk(level, stand, owner);
        if (!minding.isEmpty()) {
            if (owner == null) return;
            if (minding.stream().anyMatch(found -> found.entityTags().contains(owner.tag()))) return;
            for (Mob stranger : minding) stranger.discard();
        }
        keeper.snapTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        keeper.setPersistenceRequired();
        keeper.addTag(KEEPER_TAG);
        if (owner != null) {
            // The man the camp is named after, wearing what the line reads a campaign giver by. The keeper tag stays
            // on him as well, so a camp's own name over the fire is still the name the arrival message reads out.
            keeper.addTag(QuestGivers.GIVER_TAG);
            keeper.addTag(QuestGivers.CAMPAIGN_TAG);
            keeper.addTag(QuestGivers.CAMPAIGN_GIVER_TAG);
            keeper.addTag(owner.alliance().giverTag());
            keeper.addTag(owner.tag());
            keeper.setCustomName(Component.literal(owner.name()).withStyle(ChatFormatting.GOLD));
            keeper.setCustomNameVisible(true);
            level.addFreshEntity(keeper);
            // Written down once he is in the world, so the line finds him again wherever he is left - and so it
            // finds him at all in a world whose camp was raised before this was written.
            Keepers.remember(level, owner.tag(), keeper);
            return;
        }
        keeper.setCustomName(QuestPool.giverName(level.getRandom()));
        keeper.setCustomNameVisible(true);
        level.addFreshEntity(keeper);
    }

    /**
     * Stands the ordinary folk a camp keeps besides the man it is named after.
     * <p>
     * Gloin's camp is the one the world built as a company's - a fire with tents, benches and barrels round it - and
     * the keeper on his own in all of that read as a camp nobody had come back to. The pair stand on the keeper's own
     * course and never a course up, so a column whose floor is a barrel or a tent's roof is passed over rather than
     * stood on. They are counted by their own tag, which is what lets this run on every approach without doubling
     * them, and they are homed to the fire so they keep the camp rather than wandering the pass.
     */
    private static void standCampFolk(ServerLevel level, BlockPos keeperStand, Owner owner) {
        int wanted = owner.folk();
        if (wanted <= 0) return;
        int standing = level.getEntitiesOfClass(Mob.class, new AABB(keeperStand).inflate(CAMP_FOLK_WAY),
                body -> body.entityTags().contains(CAMP_FOLK_TAG)).size();
        for (int[] step : CAMP_FOLK_STANDS) {
            if (standing >= wanted) return;
            BlockPos spot = room(level, keeperStand.offset(step[0], 0, step[1]));
            if (spot == null || spot.getY() != keeperStand.getY()) continue;
            if (!level.getEntitiesOfClass(Mob.class, new AABB(spot),
                    body -> body.entityTags().contains(CAMP_FOLK_TAG)).isEmpty()) continue;
            Entity body = owner.dwarf()
                    ? TolkienEntities.ENTITY_TTM_DWARF.get().create(level, EntitySpawnReason.EVENT)
                    : TolkienEntities.ENTITY_TTM_HUMAN.get().create(level, EntitySpawnReason.EVENT);
            if (!(body instanceof Mob folk)) continue;
            folk.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                    level.getRandom().nextFloat() * 360.0F, 0.0F);
            folk.setPersistenceRequired();
            folk.addTag(CAMP_FOLK_TAG);
            folk.setHomeTo(keeperStand, CAMP_FOLK_HOME);
            // No name and no giver's tags: a camp's company is its own people. A face of its own off the folk's own
            // sheet is what makes the pair read as two dwarves rather than as one dwarf stood twice.
            if (folk instanceof TolkienVillagerEntity villager) Faces.spread(villager, CAMP_FOLK_WAY);
            if (level.addFreshEntity(folk)) standing++;
        }
    }

    /**
     * The lowest place near a written spot where a body can actually be stood: air at its feet and at its head, and
     * ground under them both.
     * <p>
     * A pin's y is the surface the scout stood on rather than a measurement of the ground, and a raised camp is
     * brought to its own floor - Elladan's camp sits four blocks above the ground outside its door - so a keeper put
     * on the pin's own layer stands inside the fill and suffocates before anybody walks up to him. The column is
     * walked upward instead: inside the door that is the camp's floor, and on open ground it is where the marker
     * already was.
     */
    @Nullable
    private static BlockPos room(ServerLevel level, BlockPos at) {
        if (!level.hasChunkAt(at)) return null;
        for (int up = 0; up <= BODY_LIFT; up++) {
            BlockPos feet = at.above(up);
            if (!level.hasChunkAt(feet)) return null;
            BlockState floor = level.getBlockState(feet.below());
            if (floor.isAir() || !floor.getFluidState().isEmpty()) continue;
            if (!level.getBlockState(feet).canBeReplaced()) continue;
            if (!level.getBlockState(feet.above()).canBeReplaced()) continue;
            return feet;
        }
        // Nothing standable within a storey of the marker. The pin is a block or two under the build's own floor in
        // the camps that were written down from a scout's feet - Elladan's and Barachen's both - so the answer is the
        // ground the column has now that the build is laid, and a column with no room on it has no answer at all. That
        // is what put a keeper inside the hill: the walk gave up and the marker itself was where the man was stood,
        // which is a body in the rock rather than a body at a camp. A null is left for the next approach to ask again.
        BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
        if (top.getY() < at.getY()) return null;
        BlockPos below = top.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return null;
        if (!level.getBlockState(top).canBeReplaced() || !level.getBlockState(top.above()).canBeReplaced()) return null;
        return top;
    }

    /**
     * The ground just outside a building's way in: two blocks out from the doorway's own column along the
     * direction its gap opens. A cut with no door in the table keeps the older answer, which is past the far
     * edge of its footprint.
     */
    private static BlockPos outside(BlockPos corner, Vec3i size, Seat seat) {
        if (!seat.doorway()) return corner.offset(size.getX() / 2, 0, size.getZ() + 2);
        return corner.offset(seat.doorX() + seat.front().getStepX() * 2, 0,
                seat.doorZ() + seat.front().getStepZ() * 2);
    }

    /**
     * Where the stone that travels with a building stands: two blocks out from the door and one block to the
     * side, so every arrival at a place finds its stone in the same spot - beside the way in, off the walk, and
     * not in the man standing at the door.
     */
    private static BlockPos besideDoor(BlockPos corner, Vec3i size, Seat seat) {
        if (!seat.doorway()) return outside(corner, size, seat).offset(1, 0, 0);
        Direction side = seat.front().getClockWise();
        return corner.offset(seat.doorX() + seat.front().getStepX() * 2 + side.getStepX(), 0,
                seat.doorZ() + seat.front().getStepZ() * 2 + side.getStepZ());
    }

    /**
     * Which way a building's door opens, as its own cut has it, or null for a cut that names no door.
     * <p>
     * This is the facing a build was missing: the template already says where the way in is, and the way in is
     * the front, so the direction is derived from the entrance rather than supplied as a compass word beside it.
     */
    @Nullable
    public static Direction front(String structure) {
        Seat seat = DOORWAYS.get(structure);
        return seat == null || !seat.doorway() ? null : seat.front();
    }

    /** The pin a building's man or animal is written under once a scout has marked where it goes. */
    private static final String KEEPER_PIN = ".keeper";
    private static final String BODY_PIN = ".body";
    /** The pin a building's own travel stone is written under once a scout has walked its spot. */
    private static final String STONE_PIN = ".stone";

    /**
     * The spot a role was pinned at, consuming a scout's marker if one is still standing there: a block of
     * ammolite is how a location is marked on the ground, and the thing that belongs there replaces it rather
     * than standing beside it. Null when nothing is pinned, which leaves the older answer - the ground outside
     * the door - to speak.
     */
    @Nullable
    private static BlockPos marker(ServerLevel level, String key) {
        BlockPos at = Pins.at(level, key);
        if (at == null || !level.hasChunkAt(at)) return null;
        if (level.getBlockState(at).is(TolkienBlocks.BLOCK_AMMOLITE.get())) level.removeBlock(at, false);
        return at;
    }

    /** What the world leaves at a building of its own, which a page's own site is free to ask for itself. */
    private static Body bodyFor(String structure) {
        for (Scenery raised : SCENERY) {
            if (raised.structure().equals(structure)) return raised.body();
        }
        return Body.NONE;
    }

    /**
     * Leaves the animal the rider came off at the ruin: a black steed with no rider, on the ground before the
     * way in, never minding anything. It is tagged so a second visit does not leave a second one, and it is
     * invulnerable and silent so a player finds it rather than fights it.
     */
    private static void standSteed(ServerLevel level, BlockPos corner, Vec3i size, Seat seat, String structure) {
        BlockPos spot = marker(level, structure + BODY_PIN);
        if (spot == null) {
            spot = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, outside(corner, size, seat));
        }
        // An animal is stood in a column with room for it, on the ground before the way in - the heightmap alone put
        // it in the crown of whatever grows there, and a marker under the ruin's floor put it in the floor.
        spot = room(level, spot);
        if (spot == null) return;
        if (!level.getEntitiesOfClass(Mob.class, new AABB(spot).inflate(KEEPER_REACH),
                found -> found.entityTags().contains(BODY_TAG)).isEmpty()) {
            return;
        }
        Entity entity = TolkienEntities.ENTITY_TTM_NAZGULSTEED.get().create(level, EntitySpawnReason.EVENT);
        if (!(entity instanceof NazgulSteedEntity steed)) return;
        steed.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 0.0F, 0.0F);
        // The one part of it the world cannot see from where the blocks went: the animal is down, not standing.
        steed.setFallen(true);
        steed.setPersistenceRequired();
        steed.setNoAi(true);
        steed.setSilent(true);
        steed.setInvulnerable(true);
        steed.addTag(BODY_TAG);
        level.addFreshEntity(steed);
    }

    /**
     * Stands the stone that travels with a building beside its door.
     * <p>
     * The stone used to be planted by the page that sent a player to the place, which is what put a second one
     * at a camp whenever a second page named it, at whatever spot that page's ground happened to be written at.
     * Ground that carries its own stone cannot be stoned twice.
     */
    private static void stoneAt(ServerLevel level, BlockPos corner, Vec3i size, Seat seat, String structure,
                                ServerPlayer player) {
        String name = STONE_NAMES.get(structure);
        if (name == null) return;
        // A stone a scout has walked is where it stands: the pin is the block, as it is for a town's stone, and an
        // ammolite marker left under it is what the stone replaces. A building with no stone pin keeps the door's own
        // answer, two blocks out and one aside.
        BlockPos walked = Pins.at(level, structure + STONE_PIN);
        BlockPos beside = walked != null ? walked : besideDoor(corner, size, seat);
        BlockPos spot = stoneSeat(level, beside);
        Stones.stone(level, spot, name, player);
    }

    /**
     * The block a stone stands in. A pin is the stone's own block where it is an ammolite marker or is air over
     * solid ground - the west gate's stone stands under the oak crown, where the column's heightmap is the top of
     * the tree - and otherwise the first air block over the column's surface, for a pin that names the ground the
     * stone is stood on.
     */
    private static BlockPos stoneSeat(Level level, BlockPos pinned) {
        BlockState held = level.getBlockState(pinned);
        if (held.is(TolkienBlocks.BLOCK_AMMOLITE.get())) return pinned;
        if (held.isAir() && level.getBlockState(pinned.below()).isSolid()) return pinned;
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pinned);
    }

    /** Local x of the Watchers' row on the shelf: world x 6,728. */
    private static final int EAST_WATCHER_X = 89;
    /** Local y of each Watcher stone: world y 199, on the shelf's ground top (its ground is y 198). */
    private static final int EAST_WATCHER_Y = 27;
    /** Local z of the first and last Watcher stone, world z -866 and -771, one every five blocks: twenty in all. */
    private static final int EAST_WATCHER_Z0 = 6;
    private static final int EAST_WATCHER_Z1 = 101;
    private static final int EAST_WATCHER_STEP = 5;

    /**
     * Lines the Moria east gate's Watchers up on the flat shelf: twenty Ancient Watching-stones
     * (`tolkienmobs:ancient_watcher`, the live ones that watch), five blocks apart, from world z -866 to z -771
     * at world x 6,728 and y 199, all facing west, up the ramp toward the gate. They stand on the bare shelf
     * floor. The shelf's clear lane is the only straight line across it with no built block in the way: the
     * paving slabs at x 6,723..6,724, the four fire daises at x 6,730..6,735 and the curb stones at x
     * 6,725..6,727 on z -816 leave x 6,728 and 6,729 as the only empty columns, and x 6,728 is the nearer the
     * shelf's middle. Each stone stands on the shelf's ground at y 198, and only in air; a stone a player
     * breaks is put back on the next approach, so the barrier stays whole. A stone already standing is turned
     * to face west if it faces another way, so the first row raised facing east is corrected in place.
     */
    private static void eastWatchers(ServerLevel level, BlockPos corner) {
        BlockState watcher = TolkienBlocks.ANCIENT_WATCHER.get().defaultBlockState()
                .setValue(AncientWatcherStatueBlock.FACING, Direction.WEST);
        for (int z = corner.getZ() + EAST_WATCHER_Z0; z <= corner.getZ() + EAST_WATCHER_Z1; z += EAST_WATCHER_STEP) {
            BlockPos at = new BlockPos(corner.getX() + EAST_WATCHER_X, corner.getY() + EAST_WATCHER_Y, z);
            BlockState held = level.getBlockState(at);
            if (held.is(TolkienBlocks.ANCIENT_WATCHER.get())) {
                if (held.getValue(AncientWatcherStatueBlock.FACING) != Direction.WEST) {
                    level.setBlock(at, held.setValue(AncientWatcherStatueBlock.FACING, Direction.WEST),
                            Block.UPDATE_ALL);
                }
                continue;
            }
            if (!held.isAir()) continue;
            if (!level.getBlockState(at.below()).isSolid()) continue;
            level.setBlock(at, watcher, Block.UPDATE_ALL);
        }
    }

    /**
     * Tops a place's own people up to their number: Stoneyford's dozen townsfolk on its streets and the six Rangers
     * in Mitheithel's yard.
     * <p>
     * A spot is a column of the base ground under open air - not a wall, a roof or a building's raised floor - and
     * nobody is stood in a block a living body already fills. Bodies are counted by their own tag in a box round
     * the footprint so a wanderer is still the place's, and no chunk is asked for: a column the level does not
     * hold is passed over. Each is homed where it was put and given a face of its own off the folk's sheet, which
     * is what makes a dozen of them a town's people rather than one person twelve times. The Rangers each take the
     * lowest-numbered ranger skin nobody in the company wears yet, so six of them show all six of the pack's
     * ranger skins.
     */
    private static void people(ServerLevel level, BlockPos corner, Vec3i size, String structure) {
        Company company = COMPANIES.get(structure);
        if (company == null) return;
        AABB area = new AABB(corner.getX(), corner.getY(), corner.getZ(),
                corner.getX() + size.getX(), corner.getY() + size.getY(), corner.getZ() + size.getZ());
        List<Entity> already = level.getEntities((Entity) null, area.inflate(COMPANY_HOME),
                body -> body.entityTags().contains(company.tag()));
        int standing = already.size();
        // Which ranger skins the company already wears, so a body topped up later takes a skin nobody has on yet.
        boolean[] worn = new boolean[RANGER_SKINS + 1];
        if (company.ranger()) {
            for (Entity body : already) {
                int skin = rangerSkinOf(body);
                if (skin > 0) worn[skin] = true;
            }
        }
        RandomSource random = level.getRandom();
        int stood = 0;
        for (int tries = 0; standing + stood < company.want() && tries < COMPANY_TRIES; tries++) {
            int x = random.nextInt(corner.getX() + company.edge(), corner.getX() + size.getX() - company.edge());
            int z = random.nextInt(corner.getZ() + company.edge(), corner.getZ() + size.getZ() - company.edge());
            BlockPos spot = null;
            for (int up = 1; up <= company.lift() && spot == null; up++) {
                BlockPos feet = new BlockPos(x, corner.getY() + up, z);
                if (!level.hasChunkAt(feet)) continue;
                if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) continue;
                if (level.getBlockState(feet.below()).isSolid()) spot = feet;
            }
            if (spot == null) continue;
            BlockPos where = spot;
            if (!level.getEntities((Entity) null, new AABB(where),
                    found -> found instanceof LivingEntity).isEmpty()) continue;
            int ranger = 0;
            if (company.ranger()) {
                for (int skin = 1; skin <= RANGER_SKINS && ranger == 0; skin++) {
                    if (!worn[skin]) ranger = skin;
                }
                // Every skin already on show: the next man takes the next number round the six.
                if (ranger == 0) ranger = 1 + (standing + stood) % RANGER_SKINS;
            }
            if (standPerson(level, where, company, area, ranger)) {
                stood++;
                if (ranger > 0) worn[ranger] = true;
            }
        }
    }

    /**
     * Which ranger skin a body's tags name, or 0 for a body that is not one of the Rangers: the tag is
     * `tolkienmobs:ranger_<n>` with n from 1 to {@link #RANGER_SKINS}, and a tag that is not such a number is
     * passed over.
     */
    public static int rangerSkinOf(Entity body) {
        for (String tag : body.entityTags()) {
            if (!tag.startsWith(RANGER_TAG)) continue;
            try {
                int skin = Integer.parseInt(tag.substring(RANGER_TAG.length()));
                if (skin >= 1 && skin <= RANGER_SKINS) return skin;
            } catch (NumberFormatException ignored) {
                // Not a number, so not a ranger's skin.
            }
        }
        return 0;
    }

    /** Stands one of a place's ordinary people, homed to the spot and given a face of its own. */
    private static boolean standPerson(ServerLevel level, BlockPos spot, Company company, AABB around, int ranger) {
        Entity entity = TolkienEntities.ENTITY_TTM_HUMAN.get().create(level, EntitySpawnReason.EVENT);
        if (!(entity instanceof Mob person)) return false;
        person.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        if (!level.noCollision(person)) return false;
        person.setPersistenceRequired();
        person.addTag(company.tag());
        if (company.ranger() && ranger > 0) person.addTag(RANGER_TAG + ranger);
        person.setHomeTo(spot, COMPANY_HOME);
        if (person instanceof TolkienVillagerEntity folk) Faces.spread(folk, around);
        return level.addFreshEntity(person);
    }

    /** Whether one of the mod's folk is standing within sight of the player, which a camp always has. */
    private static boolean keeperNearby(ServerPlayer player, Site site) {
        return !keeperName(player).getString().isEmpty();
    }

    /** The keeper's name, if one is near enough to be seen. */
    private static Component keeperName(ServerPlayer player) {
        var found = player.level().getEntities(player, player.getBoundingBox().inflate(BUILD_REACH),
                entity -> entity.entityTags().contains(KEEPER_TAG));
        return found.isEmpty() ? Component.empty() : found.getFirst().getName();
    }

    /** How far a player is from a block, across the ground. */
    private static double away(ServerPlayer player, BlockPos at) {
        double dx = player.getX() - (at.getX() + 0.5D);
        double dz = player.getZ() - (at.getZ() + 0.5D);
        return Math.sqrt(dx * dx + dz * dz);
    }

    /**
     * How far the player is from the building's own ground, across it: nought anywhere on its footprint, and
     * the distance to its nearest edge outside it.
     * <p>
     * Measured from the middle, a building only counts as near when the player is near its centre - and a town
     * is large enough that its own pin is out of reach from itself. The Small Medieval Village is 143 by 104, so
     * the corner its pin names stands 88 blocks from the middle, which is past {@link #BUILD_REACH}: the owner
     * walked onto the pin on 2 December 2026 and the town did not raise, because the block he was told to walk to
     * was sixteen blocks beyond the reach that raises it. The same holds for any build that is not a camp.
     * <p>
     * A building is as near as its nearest wall. A camp is 16 across, so its answer barely moves; a hilltop and a
     * town are answered where a player actually arrives, which is their edge.
     */
    private static double away(ServerPlayer player, Site site) {
        double dx = Math.abs(player.getX() - (site.centre().getX() + 0.5D));
        double dz = Math.abs(player.getZ() - (site.centre().getZ() + 0.5D));
        if (player.level() instanceof ServerLevel level) {
            Vec3i size = footprint(level, site.structure());
            if (size != null) {
                dx = Math.max(0.0D, dx - size.getX() / 2.0D);
                dz = Math.max(0.0D, dz - size.getZ() / 2.0D);
            }
        }
        return Math.sqrt(dx * dx + dz * dz);
    }

    // ---- plumbing ----

    private static Sites instance(Level level) {
        if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            ServerLevel overworld = serverLevel.getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) return overworld.getDataStorage().computeIfAbsent(TYPE);
        }
        return NO_SERVER;
    }

    private static Sites from(List<Site> sites) {
        SITES.clear();
        for (Site site : sites) {
            SITES.put(site.player(), site);
        }
        // Read without clearing: the map was just filled from the file.
        return new Sites(false);
    }

    private List<Site> toList() {
        return new ArrayList<>(SITES.values());
    }
}
