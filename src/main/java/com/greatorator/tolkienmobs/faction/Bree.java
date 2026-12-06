package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.block.custom.LogBenchBlock;
import com.greatorator.tolkienmobs.entity.SeatEntity;
import com.greatorator.tolkienmobs.entity.TolkienVillagerEntity;
import com.greatorator.tolkienmobs.entity.npc.DwarfEntity;
import com.greatorator.tolkienmobs.entity.npc.HobbitEntity;
import com.greatorator.tolkienmobs.entity.npc.HumanEntity;
import com.greatorator.tolkienmobs.entity.util.TolkienVariant;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import com.greatorator.tolkienmobs.init.TolkienEntities;
import com.greatorator.tolkienmobs.world.registration.ArdaMap;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Bree, raised by the world rather than by a hand.
 * <p>
 * The town is a cut - 496 by 672 columns of Bree-land, the town on its plain and Bree-hill behind it - and the
 * hillside it carries is cut off square where the markers stop. {@code ArdaMap.breeHill} lays the rock that carries
 * that edge out into the country, so the hill arrives as part of the world rather than as a wall of its own; this is
 * the pass that then puts the town on it.
 * <p>
 * It is {@link Hobbiton}'s pass with the village taken out of it, because the two builds want the same four things in
 * the same order, and only the numbers are different:
 * <ul>
 * <li>the ground, asked for a chunk a tick and taken as it comes, so the first start of a world does not generate
 * thirteen hundred chunks in one tick;</li>
 * <li>the cut, laid piece by piece at {@code ArdaMap.breePlan()};</li>
 * <li>the country cleared out of the footprint, a band of columns a tick, so the drawn hillside inside the town's own
 * box does not stand through its streets;</li>
 * <li>the ring dressed to the build's outline by {@link Dressing} - the same drape the city and the village use, with
 * the town's own floor as its deck and its trees left out of its shape.</li>
 * </ul>
 * <p>
 * What comes after the pass is the town's hall and its people, in that order: the hall is one pinned per town and
 * raised once the town is finished ({@link TownHalls}), and the twenty who live in Bree - twelve Men, four hobbits and
 * four dwarves - are stood on the deck the drape dressed, with the innkeeper pinned by name and wearing the face drawn
 * under it. Both come up when the town does, and `/bree folk` stands them in a town that already stands.
 */
@EventBusSubscriber(modid = MODID)
public final class Bree {
    private static final Logger LOGGER = LoggerFactory.getLogger(Bree.class);

    /** The cut's name: its folder in the save's {@code cuts/} and, once it is shipped, in the jar's structure folder. */
    private static final String CUT = "bree";
    /** How much wall clock the pass may take from a tick, in milliseconds. */
    private static final double BUDGET_MS = 5.0D;
    /** How near a player has to be to the footprint for the town to be raised: it is five hundred by seven hundred. */
    private static final int REACH = 192;
    /** How long after a start the pass waits before it will touch anything. */
    private static final int GRACE_TICKS = 200;
    /** How many of the town's columns one unit of the clear works: a band across the footprint. */
    private static final int COLUMNS_PER_UNIT = 200;
    /** What this world has made of the town, beside its cut: dimension, corner, cut, drape rules, ground. */
    private static final String MARKER = "_stands.txt";
    /**
     * The drape's own rules, as a number a hand bumps when it changes them: a fix to the ring has to reach a world
     * that already holds the town, and the cut it is dressed from is unchanged, so the version is what says so.
     */
    private static final int DRESS_VERSION = 3;
    /** How far a probe column's top may move and still be the town: growth, mostly, not a town taken away. */
    private static final int PROBE_SLACK = 6;
    /**
     * Where the note looks: the four corners of the footprint, its middle, and two more across it, inset from the
     * edge - the same seven the village keeps, in this footprint's own numbers (496 by 672).
     */
    private static final int[][] PROBES = {{8, 8}, {487, 8}, {8, 663}, {487, 663}, {247, 335}, {123, 167}, {371, 503}};

    /** What the note's probes answer: the ground is there, it is gone, or the level holds no chunk to ask. */
    private static final int PRESENT = 1, GONE = 0, UNASKED = -1;

    /** How many of the town's people stand in it, and how far one of them may walk from where it was stood. */
    private static final int FOLK = 20;
    private static final String FOLK_TAG = "tolkienmobs:bree_folk";
    private static final int FOLK_HOME = 24;
    /**
     * What the town's twenty are: twelve Men, four hobbits and four dwarves - the rest of the count being the third
     * kind. Bree is where the three meet, and the road through it carries all of them, so a town of one kind would not
     * be this town.
     */
    private static final int MEN = 12, HOBBITS = 4;
    /**
     * The faces each of the town's folk is drawn with: the variants the renderers have a file apiece for, and no
     * more. A man's run {@code human1.png} to {@code human16.png} and a hobbit's {@code hobbit1.png} to
     * {@code hobbit16.png}, one file per variant in order; a dwarf has ten. The variants past those repeat the
     * first files, so handing one out would be a twin by itself.
     */
    private static final TolkienVariant[] MEN_FACES = faces(16);
    private static final TolkienVariant[] HOBBIT_FACES = faces(16);
    private static final TolkienVariant[] DWARF_FACES = faces(10);
    /** How many columns the town looks along to find its people a place to stand. */
    private static final int FOLK_TRIES = 1600;
    /**
     * Barliman Butterbur, the innkeeper, and the pin his ground is written under.
     * <p>
     * He is the one of Bree's people with a name over him, and a name is what his face is found by: the renderer looks
     * for {@code middle-earth/barliman_butterbur.png} by the name he is wearing, the same rule the pack's other named
     * folk follow. The pin is the block he stands in - written under a key of its own rather than into the town's, so a
     * door can be re-sited without a piece of the town being touched.
     */
    public static final String BARLIMAN = "bree.barliman";
    private static final String BARLIMAN_NAME = "Barliman Butterbur";
    private static final String BARLIMAN_TAG = "tolkienmobs:bree_barliman";

    /**
     * The inn, as the cut lays it: the room both the owner's chair and Barliman's post are in, in blocks east and
     * south of the cut's corner, and the course its own floor stands at - the planks are twelve over the corner, and a
     * body stands one over them.
     * <p>
     * Read off the cut on 6 December 2026: spruce and birch planks run from x 2,282 to 2,298 and z -3,340 to -3,306,
     * with the inn's roof eight courses over its floor. The box is the whole building rather than one of its rooms, so
     * the people stood in it walk the taproom, the passage and the rooms off it.
     */
    private static final int INN_LOW_X = 252, INN_HIGH_X = 268;
    private static final int INN_LOW_Z = 261, INN_HIGH_Z = 295;
    private static final int INN_FLOOR = 13;
    /** How many of the town's people stand in the inn, how far one may walk, and how many columns are looked along. */
    private static final int INN_FOLK = 6;
    /**
     * What the inn's six are: three Men of Bree, two hobbits and a dwarf.
     * <p>
     * The common room of the Prancing Pony is where the three kinds meet, and the mix is also what keeps the town
     * to one man to a face: the street's twelve, the inn's three and the one on a stair-chair make sixteen Men,
     * which is the number of faces the pack has drawn for them.
     */
    private static final int INN_MEN = 3, INN_HOBBIES = 2;
    private static final int INN_HOME = 12;
    private static final int INN_TRIES = 600;
    private static final String INN_TAG = "tolkienmobs:bree_inn_folk";
    /**
     * The chair the owner walked into on 6 December 2026: an oak stair with an oak wall sign beside it, set up in the
     * inn to read as a seat. He asked for the pair to be one of the mod's log benches, so the cut lays a bench there now
     * - its back against the room's north wall, facing south into the taproom - and {@link #benchTheChair} swaps the two
     * in a world that was raised before it did.
     */
    private static final int CHAIR_X = 262, CHAIR_Y = 13, CHAIR_Z = 263;
    private static final int CHAIR_SIGN_X = 263;
    /** Where a bench's seat is drawn, and where the flat of a bottom stair is: the height a body put on one sits at. */
    private static final double BENCH_SEAT = 7.0D / 16.0D;
    private static final double STAIR_SEAT = 0.5D;
    /**
     * The inn's two other stair-chairs, in blocks east and south of the cut's corner, each with the yaw a body sitting
     * on it faces: an armchair facing east, and one facing west across the taproom.
     */
    private static final int[][] STAIR_CHAIRS = {{258, 271, 270}, {262, 275, 90}};
    /** Strider, who sits in the inn: the name his face is looked for under, and the tag he is counted by. */
    private static final String STRIDER = "Strider";
    private static final String STRIDER_TAG = "tolkienmobs:bree_strider";
    /** The patrons sat on the inn's stair-chairs, one to a chair, each with a slot of its own. */
    private static final String SEATED_TAG = "tolkienmobs:bree_seated";
    /** How near a player has to be to the town's middle for its people to be kept in it: the footprint's own reach. */
    private static final int KEEP_REACH = 400;
    /**
     * How often the town itself is counted and topped up, in ticks: half a minute. The cheap checks run on the
     * campaign's own second; this is the one that reads the cut's table, so it is the one held back.
     */
    private static final int TOP_UP_TICKS = 600;
    /** The game time the last top-up ran at, so players standing together share one pass instead of one each. */
    private static long toppedUp = -TOP_UP_TICKS;
    /**
     * Whether the last top-up found the town standing. The cheap checks are only allowed to put bodies back in a
     * town this says is there: a named body stood where the town has been taken out is a body in a field, which is
     * the one thing the innkeeper's own pass has always refused to do.
     */
    private static boolean townStands;

    /** One probe as the note keeps it: the top of a column and the block under it, or -1 and nothing when unread. */
    private record Probe(int top, @Nullable String block) {
    }

    /** The town being raised, or null when there is one standing or nothing to raise. */
    private static Standing standing;

    private Bree() {
    }

    /**
     * Begins raising the town if this world does not already hold it.
     *
     * @return the town being raised, or null when it already stands or there is no cut to raise
     */
    @Nullable
    private static Standing autospawn(MinecraftServer server) {
        if (standing != null) return standing;
        ServerLevel level = server.getLevel(TolkienDimensions.ARDA);
        if (level == null) return null;
        BlockPos corner = ArdaMap.breePlan();
        if (stands(level, corner) && ground(level, corner) != GONE) return null;
        List<CutCommands.Part> parts;
        try {
            parts = CutCommands.parts(level, CUT);
        } catch (IOException unreadable) {
            LOGGER.warn("Bree: the town's cut could not be read, so it is not raised: {}", unreadable.getMessage());
            return null;
        }
        if (parts.isEmpty()) {
            // A pass that has nothing to lay and says nothing is the worst answer a caller can get: name the
            // folder that was read, so a world waiting on a cut is not a world that has to be read to find out.
            LOGGER.warn("Bree: no bree cut to raise - nothing in {}, and nothing in the jar beside it",
                    CutCommands.folder(level).resolve(CUT));
            return null;
        }
        standing = new Standing(parts, corner, CutCommands.Box.of(parts, corner));
        LOGGER.info("Bree: {} pieces of the town are to be laid at {} over {} chunks, when somebody is within {}"
                        + " blocks", parts.size(), corner.toShortString(), standing.groundChunks(), REACH);
        return standing;
    }

    /**
     * Whether this world's town has been raised to the end of its own pass.
     * <p>
     * Read from the note alone, so it answers at a start, where none of the town's chunks are held.
     */
    public static boolean complete(ServerLevel level) {
        return stands(level, ArdaMap.breePlan());
    }

    private static boolean stands(ServerLevel level, BlockPos corner) {
        Path marker = marker(level);
        if (!Files.isRegularFile(marker)) return false;
        try {
            String[] fields = Files.readString(marker).trim().split("\\s+");
            if (fields.length < 6 + PROBES.length) return false;
            if (!fields[0].equals(level.dimension().identifier().toString())
                    || Integer.parseInt(fields[1]) != corner.getX()
                    || Integer.parseInt(fields[2]) != corner.getY()
                    || Integer.parseInt(fields[3]) != corner.getZ()) return false;
            if (!fields[4].equals(CutCommands.fingerprint(level, CUT))) return false;
            return Integer.parseInt(fields[5]) == DRESS_VERSION;
        } catch (IOException | NumberFormatException unreadable) {
            return false;
        }
    }

    /**
     * What the note's probes say about the ground the town was dressed into.
     * <p>
     * Every probe is read out of a chunk the level already holds, never by asking it for one. A column counts as moved
     * when its top has moved more than {@link #PROBE_SLACK}, or when the block it stands on is not the one the note
     * wrote down; most of them moving is a town taken out of the world, one tree is not.
     */
    private static int ground(ServerLevel level, BlockPos corner) {
        Path marker = marker(level);
        if (!Files.isRegularFile(marker)) return GONE;
        try {
            String[] fields = Files.readString(marker).trim().split("\\s+");
            if (fields.length < 6 + PROBES.length) return GONE;
            Probe[] now = probe(level, corner);
            int asked = 0;
            int moved = 0;
            for (int at = 0; at < PROBES.length; at++) {
                String[] noted = fields[6 + at].split("@", 2);
                if (noted.length < 2) return GONE;
                int top = Integer.parseInt(noted[0]);
                if (top < 0 || now[at].top() < 0) continue;
                asked++;
                if (Math.abs(now[at].top() - top) > PROBE_SLACK) {
                    moved++;
                } else if (!noted[1].equals("-") && !noted[1].equals(now[at].block())) {
                    moved++;
                }
            }
            if (asked == 0) return UNASKED;
            return moved * 2 > asked ? GONE : PRESENT;
        } catch (IOException | NumberFormatException unreadable) {
            return GONE;
        }
    }

    /** One of the note's places, read as it stands: an unheld chunk says nothing rather than being generated. */
    private static Probe probe(ServerLevel level, BlockPos corner, int at) {
        int x = corner.getX() + PROBES[at][0];
        int z = corner.getZ() + PROBES[at][1];
        if (!level.isLoaded(new BlockPos(x, 0, z))) return new Probe(-1, null);
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (top <= level.getMinY()) return new Probe(-1, null);
        BlockState under = level.getBlockState(new BlockPos(x, top - 1, z));
        return new Probe(top, BuiltInRegistries.BLOCK.getKey(under.getBlock()).toString());
    }

    /** All of them, in the order the note keeps them. */
    private static Probe[] probe(ServerLevel level, BlockPos corner) {
        Probe[] probes = new Probe[PROBES.length];
        for (int at = 0; at < PROBES.length; at++) probes[at] = probe(level, corner, at);
        return probes;
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("bree")
                .requires(source -> Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source))
                .then(Commands.literal("raise").executes(Bree::raiseNow))
                .then(Commands.literal("drape").executes(Bree::drapeNow))
                .then(Commands.literal("folk").executes(Bree::folkNow)));
    }

    /**
     * Stands the town's own people on the deck it was dressed to, and answers how many were stood.
     * <p>
     * Twenty of them, which is what a town reads as inhabited from its own street: twelve Men of Bree, four hobbits of
     * the Shire and four dwarves. Only the flat of the town will do - a column whose top is within a block of the deck,
     * with room to stand and something to stand on - so the roofs and the hillside are passed over rather than filled
     * with people. A town that already holds some of them is topped up to {@link #FOLK} and no further, and a body is
     * counted by its tag, so a second word stands nobody twice.
     * <p>
     * The chunks are never asked for: a column in a chunk the level does not hold is passed over, because standing
     * twenty people is not worth generating a town of thirteen hundred chunks for. That is why the count can come back
     * short in a world where the town is not loaded round the caller, and why a second word tops it up.
     */
    private static int inhabit(ServerLevel level) {
        BlockPos corner = ArdaMap.breePlan();
        List<CutCommands.Part> parts;
        try {
            parts = CutCommands.parts(level, CUT);
        } catch (IOException unreadable) {
            LOGGER.warn("Bree: the town's people wait - its cut could not be read: {}", unreadable.getMessage());
            return 0;
        }
        if (parts.isEmpty()) return 0;
        CutCommands.Box box = CutCommands.Box.of(parts, corner);
        int deck = corner.getY() + ArdaMap.BREE_DECK_LIFT + 1;
        int there = level.getEntities((Entity) null, new AABB(box.lowX(), box.lowY(), box.lowZ(),
                        box.highX() + 1, box.highY() + 1, box.highZ() + 1),
                body -> body.entityTags().contains(FOLK_TAG)).size();
        RandomSource random = level.getRandom();
        int stood = 0;
        for (int tries = 0; there + stood < FOLK && tries < FOLK_TRIES; tries++) {
            int x = random.nextInt(box.lowX(), box.highX() + 1);
            int z = random.nextInt(box.lowZ(), box.highZ() + 1);
            if (!level.isLoaded(new BlockPos(x, deck, z))) continue;
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (Math.abs(top - deck) > 1) continue;
            BlockPos spot = new BlockPos(x, top, z);
            if (!level.getBlockState(spot).getCollisionShape(level, spot).isEmpty()) continue;
            if (!level.getBlockState(spot.above()).getCollisionShape(level, spot.above()).isEmpty()) continue;
            if (level.getBlockState(spot.below()).getCollisionShape(level, spot.below()).isEmpty()) continue;
            if (standFolk(level, spot, there + stood)) stood++;
        }
        if (stood > 0) {
            LOGGER.info("Bree: {} of the town's folk are standing at {}, {} were there already",
                    stood, corner.toShortString(), there);
        }
        return stood;
    }

    /**
     * One of the town's people, of the kind its place in the roll gives it, standing where it was put and homed to it.
     * <p>
     * Homed rather than held still: a town's people walk the street they were stood in, and a body that wanders twenty
     * blocks comes back rather than setting off across the Bree-land.
     */
    private static boolean standFolk(ServerLevel level, BlockPos spot, int index) {
        EntityType<? extends Mob> kind = index < MEN ? TolkienEntities.ENTITY_TTM_HUMAN.get()
                : index < MEN + HOBBITS ? TolkienEntities.ENTITY_TTM_HOBBIT.get()
                : TolkienEntities.ENTITY_TTM_DWARF.get();
        Entity body = kind.create(level, EntitySpawnReason.EVENT);
        if (!(body instanceof Mob person)) return false;
        person.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        person.setPersistenceRequired();
        person.addTag(FOLK_TAG);
        person.setHomeTo(spot, FOLK_HOME);
        if (person instanceof TolkienVillagerEntity folk) dress(level, folk, footprint(ArdaMap.breePlan()));
        return level.addFreshEntity(person);
    }

    /**
     * Stands Barliman Butterbur where this world has pinned him, once, and answers whether he was stood.
     * <p>
     * He is the town's innkeeper and the only one of its people with a name over him, so he is the only one whose face
     * is looked for under that name - {@code middle-earth/barliman_butterbur.png}. The pin is the block he stands in,
     * which is where the door of his inn will be, so the body and the build cannot drift apart. With no pin in this
     * world he is not stood at all: a named body in a field is worse than one nobody has placed yet.
     */
    private static boolean standBarliman(ServerLevel level) {
        BlockPos pin = Pins.at(level, BARLIMAN);
        if (pin == null || !level.isLoaded(pin)) return false;
        BlockPos feet = feetOf(level, pin);
        if (!level.getEntities((Entity) null, new AABB(pin).inflate(8),
                body -> body.entityTags().contains(BARLIMAN_TAG)).isEmpty()) return false;
        Entity body = TolkienEntities.ENTITY_TTM_HUMAN.get().create(level, EntitySpawnReason.EVENT);
        if (!(body instanceof Mob man)) return false;
        man.snapTo(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        man.setCustomName(Component.literal(BARLIMAN_NAME));
        man.setCustomNameVisible(true);
        man.setPersistenceRequired();
        man.addTag(BARLIMAN_TAG);
        man.setHomeTo(feet, FOLK_HOME / 2);
        if (!level.addFreshEntity(man)) return false;
        LOGGER.info("Bree: {} is at the door of his inn, {}", BARLIMAN_NAME, feet.toShortString());
        return true;
    }

    /**
     * The block a pinned body's feet stand in: a pin naming the floor gives the air over it, and a pin naming the air
     * gives itself.
     * <p>
     * Barliman's pin has been written both ways - as the block a body stood in when the owner walked the moved town,
     * and as the floor block under it when he read the inn's own stone on 6 December 2026. They are the same place, and
     * a world that saved either should stand him on the inn's floor rather than in it or a course over it.
     */
    private static BlockPos feetOf(ServerLevel level, BlockPos pin) {
        return solid(level, pin) ? pin.above() : pin;
    }

    /** Whether a block is one a body can stand on, or walk into. */
    private static boolean solid(ServerLevel level, BlockPos at) {
        return !level.getBlockState(at).getCollisionShape(level, at).isEmpty();
    }

    /**
     * Puts the mod's log bench where the cut's chair stood, and takes the sign out from beside it.
     * <p>
     * The cut laid an oak stair with an oak wall sign beside it as a seat; the owner asked for the pair to be one bench
     * instead, so the cut lays the bench itself now. A world raised before it did still holds the two, and this swaps
     * them once - guarded on the stair still being the cut's own, so a corner a hand has furnished differently is left
     * alone.
     */
    private static void benchTheChair(ServerLevel level, BlockPos corner) {
        BlockPos stair = corner.offset(CHAIR_X, CHAIR_Y, CHAIR_Z);
        if (!level.isLoaded(stair) || !level.getBlockState(stair).is(Blocks.OAK_STAIRS)) return;
        level.setBlock(stair, TolkienBlocks.LOG_BENCH.get().defaultBlockState()
                .setValue(LogBenchBlock.FACING, Direction.SOUTH), 3);
        BlockPos sign = corner.offset(CHAIR_SIGN_X, CHAIR_Y, CHAIR_Z);
        if (level.getBlockState(sign).is(Blocks.OAK_WALL_SIGN) || level.getBlockState(sign).is(Blocks.OAK_SIGN)) {
            level.setBlock(sign, Blocks.AIR.defaultBlockState(), 3);
        }
        LOGGER.info("Bree: the inn's chair is a bench now, at {}", stair.toShortString());
    }

    /**
     * Stands one of the inn's own people on the floor it was given, homed to the room rather than to the town.
     * <p>
     * Which kind of folk it is, is its place in the inn's own roll: three Men, two hobbits and a dwarf. A body
     * stood to replace one that has gone takes the kind its count falls in, so a room that lost a patron gets one
     * of the same mix back rather than six Men again.
     */
    private static boolean standInnFolk(ServerLevel level, BlockPos spot, int index) {
        EntityType<? extends Mob> kind = index < INN_MEN ? TolkienEntities.ENTITY_TTM_HUMAN.get()
                : index < INN_MEN + INN_HOBBIES ? TolkienEntities.ENTITY_TTM_HOBBIT.get()
                : TolkienEntities.ENTITY_TTM_DWARF.get();
        Entity body = kind.create(level, EntitySpawnReason.EVENT);
        if (!(body instanceof Mob person)) return false;
        person.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                level.getRandom().nextFloat() * 360.0F, 0.0F);
        person.setPersistenceRequired();
        person.addTag(INN_TAG);
        person.setHomeTo(spot, INN_HOME);
        if (person instanceof TolkienVillagerEntity folk) dress(level, folk, footprint(ArdaMap.breePlan()));
        return level.addFreshEntity(person);
    }

    /** The inn as the box its people are counted and stood in. */
    private static AABB innBox(BlockPos corner) {
        return new AABB(corner.getX() + INN_LOW_X, corner.getY() + INN_FLOOR - 2,
                corner.getZ() + INN_LOW_Z, corner.getX() + INN_HIGH_X + 1,
                corner.getY() + INN_FLOOR + 6, corner.getZ() + INN_HIGH_Z + 1);
    }

    /**
     * Whether a column of the inn will take a body: the inn's floor under it, two blocks of air over it, a roof within
     * twelve courses and nobody already standing in it - a body or a player, since a patron stood in the same block as
     * the player who walked in is a patron inside him.
     * <p>
     * The roof is what tells the inn from the terrace outside it - a column of the street has sky over it, and the
     * town's twenty are the ones stood there.
     */
    private static boolean innFloor(ServerLevel level, BlockPos spot) {
        if (!level.isLoaded(spot)) return false;
        if (!solid(level, spot.below())) return false;
        if (solid(level, spot) || solid(level, spot.above())) return false;
        boolean roof = false;
        for (int up = 2; up <= 12 && !roof; up++) roof = solid(level, spot.above(up));
        if (!roof) return false;
        return level.getEntities((Entity) null, new AABB(spot), found -> found instanceof LivingEntity).isEmpty();
    }

    /**
     * Stands six of Bree's people inside the inn, and no further than that.
     * <p>
     * The town's twenty are stood on the deck across the footprint, which is the street; the inn's floor is seven
     * courses over that deck, so its people are read off its own floor instead. A visit tops the room up to its six and
     * no further, because a body is counted by its tag, and nothing here asks for a chunk: a column in a chunk the
     * level does not hold is passed over.
     */
    private static int inhabitInn(ServerLevel level, BlockPos corner) {
        int feet = corner.getY() + INN_FLOOR;
        // Counted with a margin round the room: a body that has stepped out of the door is still the inn's, and
        // counting only the room would stand a fresh one for every patron that walked to the street.
        int there = level.getEntities((Entity) null, innBox(corner).inflate(INN_HOME),
                body -> body.entityTags().contains(INN_TAG)).size();
        int stood = 0;
        RandomSource random = level.getRandom();
        for (int tries = 0; there + stood < INN_FOLK && tries < INN_TRIES; tries++) {
            int x = random.nextInt(corner.getX() + INN_LOW_X, corner.getX() + INN_HIGH_X + 1);
            int z = random.nextInt(corner.getZ() + INN_LOW_Z, corner.getZ() + INN_HIGH_Z + 1);
            BlockPos spot = new BlockPos(x, feet, z);
            if (!innFloor(level, spot)) continue;
            if (standInnFolk(level, spot, there + stood)) stood++;
        }
        if (stood > 0) {
            LOGGER.info("Bree: {} of the town's folk are in the inn at {}", stood, corner.toShortString());
        }
        return stood;
    }

    /**
     * The seat standing in a block, or a new one at the height it was given.
     * <p>
     * A seat is what a bench hands a player who right-clicks it, so a body put on a chair is put on the same thing: an
     * invisible entity at the chair's own seat height. It is looked for first, so a chair keeps one seat however many
     * times a visit comes back to it.
     */
    @Nullable
    private static SeatEntity seatAt(ServerLevel level, BlockPos cell, double height) {
        for (SeatEntity seat : level.getEntities(TolkienEntities.ENTITY_TTM_SEAT.get(), new AABB(cell), found -> true)) {
            return seat;
        }
        SeatEntity seat = TolkienEntities.ENTITY_TTM_SEAT.get().create(level, EntitySpawnReason.EVENT);
        if (seat == null) return null;
        seat.setPos(cell.getX() + 0.5D, cell.getY() + height, cell.getZ() + 0.5D);
        return level.addFreshEntity(seat) ? seat : null;
    }

    /** Puts a body on a chair, facing the way the chair does, and answers whether it sat. */
    private static boolean sit(ServerLevel level, Mob body, BlockPos cell, float yaw, double height) {
        SeatEntity seat = seatAt(level, cell, height);
        if (seat == null) return false;
        body.snapTo(cell.getX() + 0.5D, cell.getY(), cell.getZ() + 0.5D, yaw, 0.0F);
        body.setYRot(yaw);
        body.setYHeadRot(yaw);
        // A seated body keeps its own mind off: a chair is not a walk, and a patron that turns away from the
        // table is a patron standing up. The same answer the crown is given in its own throne room.
        boolean sat = body.startRiding(seat, true, true);
        if (sat) body.setNoAi(true);
        return sat;
    }

    /**
     * Seats Strider in the inn, on the bench the owner's chair was made into.
     * <p>
     * He is one of Bree's people with a name over him and no work to hand: his face is found by the name, the same way
     * Barliman's is, and he is not a giver. A world that already holds him keeps the body it has - this only puts him
     * back on the bench when he is standing beside it, which is what a reload of a seat that is not saved looks like.
     */
    private static void standStrider(ServerLevel level, BlockPos corner) {
        BlockPos bench = corner.offset(CHAIR_X, CHAIR_Y, CHAIR_Z);
        if (!level.isLoaded(bench) || !level.getBlockState(bench).is(TolkienBlocks.LOG_BENCH.get())) return;
        Mob strider = null;
        for (Entity seen : level.getEntities((Entity) null, new AABB(bench).inflate(24),
                found -> found.entityTags().contains(STRIDER_TAG))) {
            if (strider != null) {
                // One of him: a world that was stood twice keeps the first.
                seen.discard();
                continue;
            }
            if (seen instanceof Mob body) strider = body;
        }
        if (strider == null) {
            Entity body = TolkienEntities.ENTITY_TTM_HUMAN.get().create(level, EntitySpawnReason.EVENT);
            if (!(body instanceof Mob man)) return;
            man.setCustomName(Component.literal(STRIDER));
            man.setCustomNameVisible(true);
            man.setPersistenceRequired();
            man.addTag(STRIDER_TAG);
            man.setHomeTo(bench, INN_HOME);
            if (!level.addFreshEntity(man)) return;
            strider = man;
        }
        if (!strider.isPassenger() && !sit(level, strider, bench, 0.0F, BENCH_SEAT)) {
            LOGGER.warn("Bree: {} could not be seated on the inn's bench", STRIDER);
        }
    }

    /**
     * Seats a pair of the inn's people on its two remaining stair-chairs.
     * <p>
     * The chairs are the cut's own furniture - an oak stair with a sign at each arm - so they are read where they stand:
     * a chair a hand has taken out is left empty rather than sat on, and a body is found by the chair's own slot in the
     * tag, so a visit re-seats the patron it stood instead of filling the inn with a pair per chair.
     */
    private static void seatInnFolk(ServerLevel level, BlockPos corner) {
        for (int at = 0; at < STAIR_CHAIRS.length; at++) {
            BlockPos chair = corner.offset(STAIR_CHAIRS[at][0], CHAIR_Y, STAIR_CHAIRS[at][1]);
            if (!level.isLoaded(chair) || !level.getBlockState(chair).is(Blocks.OAK_STAIRS)) continue;
            String slot = SEATED_TAG + "_" + at;
            Mob patron = null;
            for (Entity seen : level.getEntities((Entity) null, new AABB(chair).inflate(8),
                    found -> found.entityTags().contains(slot))) {
                if (patron != null) {
                    seen.discard();
                    continue;
                }
                if (seen instanceof Mob body) patron = body;
            }
            if (patron == null) {
                Entity body = at == 0
                        ? TolkienEntities.ENTITY_TTM_HUMAN.get().create(level, EntitySpawnReason.EVENT)
                        : TolkienEntities.ENTITY_TTM_HOBBIT.get().create(level, EntitySpawnReason.EVENT);
                if (!(body instanceof Mob person)) continue;
                person.setPersistenceRequired();
                person.addTag(slot);
                person.setHomeTo(chair, 4);
                if (person instanceof TolkienVillagerEntity folk) dress(level, folk, footprint(corner));
                if (!level.addFreshEntity(person)) continue;
                patron = person;
            }
            if (!patron.isPassenger()) sit(level, patron, chair, STAIR_CHAIRS[at][2], STAIR_SEAT);
        }
    }

    /**
     * Keeps the town lived in while a player is near enough to see it.
     * <p>
     * Two clocks, because the work is not one price. The cheap checks run whenever the campaign's own clock ticks -
     * once a second - and they are the bench, its seats, Strider, Barliman and the pair on the stair-chairs: each is
     * one query over a handful of blocks, none of them reads the cut, and they are what a reload or a stray blow
     * actually costs the inn. The town itself is counted and topped up on a slower clock, {@link #TOP_UP_TICKS}, and
     * only then is the cut's table read to stand anybody: counting the town is a scan of the whole footprint and a
     * top-up is a read of the cut, and doing both once a second to find nothing missing is a tax on every player who
     * walks down the street. Several players near the town share one pass, not one each.
     * <p>
     * Everything is counted by a tag, so a visit tops a town up and never doubles it, and nothing here generates a
     * chunk to stand somebody in.
     */
    public static void keep(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) return;
        if (!level.dimension().equals(TolkienDimensions.ARDA)) return;
        if (ArdaMap.breeCentre().distToCenterSqr(player.position()) > KEEP_REACH * KEEP_REACH) return;
        BlockPos corner = ArdaMap.breePlan();
        if (level.getGameTime() - toppedUp >= TOP_UP_TICKS) {
            toppedUp = level.getGameTime();
            sweep(level, corner);
        }
        // Only in a town the last pass found standing: the cheap checks stand no body in a country the town has
        // been taken out of.
        if (townStands) keepSeated(level, corner);
    }

    /**
     * Puts back the bodies a reload or a blow takes, in a handful of blocks: the bench, the two stair-chairs, the
     * innkeeper and Strider. None of it reads the cut or counts the town, which is what lets it run every second.
     */
    private static void keepSeated(ServerLevel level, BlockPos corner) {
        benchTheChair(level, corner);
        standBarliman(level);
        standStrider(level, corner);
        seatInnFolk(level, corner);
    }

    /**
     * Counts the town and the inn, and stands what is missing - the slow half of the keeping pass.
     * <p>
     * The note is read once a pass rather than once a second, and the cut's table is read only when a count comes back
     * short, because the table is only what standing somebody costs. A town that is already whole is two entity
     * queries and one small file.
     */
    private static void sweep(ServerLevel level, BlockPos corner) {
        townStands = stands(level, corner);
        if (!townStands) return;
        reface(level, corner);
        if (folkCount(level, footprint(corner), FOLK_TAG) < FOLK) inhabit(level);
        if (folkCount(level, innBox(corner).inflate(INN_HOME), INN_TAG) < INN_FOLK) inhabitInn(level, corner);
    }

    /** The town's own footprint as a box, out of the map's numbers rather than the cut's table. */
    private static AABB footprint(BlockPos corner) {
        return new AABB(corner.getX(), corner.getY() - 48, corner.getZ(),
                corner.getX() + ArdaMap.BREE_WIDE, corner.getY() + 128, corner.getZ() + ArdaMap.BREE_DEEP);
    }

    /** How many bodies wearing a tag stand in a box. */
    private static int folkCount(ServerLevel level, AABB box, String tag) {
        return level.getEntities((Entity) null, box, body -> body.entityTags().contains(tag)).size();
    }

    /** The first {@code count} variants: the ones a folk's renderer numbers its files by. */
    private static TolkienVariant[] faces(int count) {
        return Arrays.copyOf(TolkienVariant.values(), count);
    }

    /** The faces a body of this folk is handed, or null for one the town does not dress. */
    @Nullable
    private static TolkienVariant[] facesOf(TolkienVillagerEntity body) {
        if (body instanceof HumanEntity) return MEN_FACES;
        if (body instanceof HobbitEntity) return HOBBIT_FACES;
        if (body instanceof DwarfEntity) return DWARF_FACES;
        return null;
    }

    /** Which of a folk's faces a variant is, or -1 for one the town does not hand out. */
    private static int indexOf(TolkienVariant[] faces, TolkienVariant variant) {
        for (int at = 0; at < faces.length; at++) {
            if (faces[at] == variant) return at;
        }
        return -1;
    }

    /**
     * Gives a body the face it is to wear, before it is stood.
     * <p>
     * The face is one of its folk's own, drawn at random from the ones the fewest of the town's people already
     * wear, so the town fills with different faces before any of them is worn twice. The box is the whole
     * footprint rather than the part of the town being stood, so the inn's people are not twins of the street's;
     * Barliman and Strider are passed over, because a named body wears art of its own and its variant is never
     * what is seen.
     */
    private static void dress(ServerLevel level, TolkienVillagerEntity person, AABB town) {
        TolkienVariant[] faces = facesOf(person);
        if (faces == null) return;
        int[] worn = new int[faces.length];
        for (Entity seen : level.getEntities(person, town,
                found -> found.getClass() == person.getClass() && !found.hasCustomName())) {
            if (!(seen instanceof TolkienVillagerEntity body)) continue;
            int at = indexOf(faces, body.getTolkienVariant());
            if (at >= 0) worn[at]++;
        }
        int fewest = Integer.MAX_VALUE;
        for (int count : worn) fewest = Math.min(fewest, count);
        int among = 0;
        for (int count : worn) if (count == fewest) among++;
        int pick = level.getRandom().nextInt(among);
        for (int at = 0; at < faces.length; at++) {
            if (worn[at] != fewest || pick-- > 0) continue;
            person.setVariant(faces[at]);
            return;
        }
    }

    /**
     * Re-faces a town that was stood before its people were given faces of their own.
     * <p>
     * Every body of it wore its folk's first face, because nothing in the way Bree stands a body ever chose one: a
     * street of the same man over and over, which is what the owner saw on 6 December 2026. The oldest of a pair
     * keeps the face it has and the rest are dressed again, so a town that is already right costs one query and is
     * not touched, and a town that is wrong is mended where it stands rather than being stood again.
     * <p>
     * The inn's mix is put right first, because it decides how many Men there are to find faces for: a room walked
     * in on 6 December 2026 held six Men and no other kind, and the town's nineteen Men are three more than the
     * pack has faces for.
     */
    private static void reface(ServerLevel level, BlockPos corner) {
        AABB town = footprint(corner);
        List<TolkienVillagerEntity> folk = townFolk(level, town);
        if (mixInn(level, folk)) folk = townFolk(level, town);
        for (TolkienVariant[] faces : new TolkienVariant[][]{MEN_FACES, HOBBIT_FACES, DWARF_FACES}) {
            boolean[] worn = new boolean[faces.length];
            for (TolkienVillagerEntity body : folk) {
                if (facesOf(body) != faces) continue;
                int at = indexOf(faces, body.getTolkienVariant());
                if (at < 0) continue;
                if (!worn[at]) {
                    worn[at] = true;
                    continue;
                }
                dress(level, body, town);
            }
        }
    }

    /** The bodies Bree dressed that stand in a box, oldest first, so two passes agree on which of a pair moves. */
    private static List<TolkienVillagerEntity> townFolk(ServerLevel level, AABB town) {
        List<TolkienVillagerEntity> folk = new ArrayList<>();
        for (Entity seen : level.getEntities((Entity) null, town, Bree::isTownFolk)) {
            folk.add((TolkienVillagerEntity) seen);
        }
        folk.sort(Comparator.comparingInt(Entity::getId));
        return folk;
    }

    /**
     * Puts the inn back to the mix of kinds its roll gives it.
     * <p>
     * The room's six were stood as six Men before it had a roll, and a town of nineteen Men is three more than the
     * pack has faces for. A body past the third Man is replaced where it stands by the hobbit or dwarf its place in
     * the roll gives it, so the room reads the way its people are meant to and the town comes back to one Man to a
     * face. A room already in its mix is read and left alone; a replacement dressed by hand is dressed for its face
     * by the same pass as any other body stood in the inn.
     *
     * @return whether any body was replaced, which means the caller's list of the town's folk is stale
     */
    private static boolean mixInn(ServerLevel level, List<TolkienVillagerEntity> folk) {
        List<TolkienVillagerEntity> men = new ArrayList<>();
        for (TolkienVillagerEntity body : folk) {
            if (body instanceof HumanEntity && body.entityTags().contains(INN_TAG)) men.add(body);
        }
        if (men.size() <= INN_MEN) return false;
        for (int at = INN_MEN; at < men.size(); at++) {
            Mob going = men.get(at);
            BlockPos spot = going.blockPosition();
            going.discard();
            standInnFolk(level, spot, at);
        }
        return true;
    }

    /** Whether an entity is one of the bodies Bree dressed; a named one is not, since its variant is unseen. */
    private static boolean isTownFolk(Entity found) {
        if (!(found instanceof TolkienVillagerEntity) || found.hasCustomName()) return false;
        for (String tag : found.entityTags()) {
            if (tag.equals(FOLK_TAG) || tag.equals(INN_TAG) || tag.startsWith(SEATED_TAG)) return true;
        }
        return false;
    }

    /** Stands the town's people now, in a town that already stands. */
    private static int folkNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getServer().getLevel(TolkienDimensions.ARDA);
        if (level == null) {
            source.sendFailure(Component.literal("There is no Arda on this server."));
            return 0;
        }
        if (!complete(level)) {
            source.sendFailure(Component.literal("Bree does not stand here yet - its people come up with the town."));
            return 0;
        }
        BlockPos corner = ArdaMap.breePlan();
        benchTheChair(level, corner);
        int stood = inhabit(level);
        int inn = inhabitInn(level, corner);
        boolean barliman = standBarliman(level);
        standStrider(level, corner);
        seatInnFolk(level, corner);
        String tail = stood == 0 && inn == 0 && !barliman
                ? " Nobody was owed a place: every one the town has is taken, or its ground is not loaded here."
                : barliman ? " Barliman stands at the door of his inn." : "";
        source.sendSuccess(() -> Component.literal("Stood " + stood + " of Bree's folk and " + inn
                + " of the inn's." + tail), true);
        return stood + inn + (barliman ? 1 : 0);
    }

    /**
     * Dresses the ground round the town again, and lays nothing of the town.
     * <p>
     * The raise is the only pass that writes the note, so a town whose ring wants dressing again - the ground taken
     * out and made anew, a rule changed, a shelf it left - had no way back to its dressing but to lay the whole cut
     * again, which puts every block of the town back over whatever a hand has done inside since. This is the last
     * stage of the raise on its own: the cut's outline, then the ring at the same budget and with the town's own deck
     * and trees, and the note written when it finishes, so the world knows the ground is dressed and does not raise
     * the town over it. No piece of the town is laid and no country is cleared out of it.
     */
    private static int drapeNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (standing != null) {
            // A raise that has not begun is only waiting for somebody to be near: this is what that somebody wants
            // instead, so it takes the raise's place. One already under way is not interrupted.
            if (standing.began >= 0) {
                source.sendFailure(Component.literal("Bree is already being raised - wait for it to finish."));
                return 0;
            }
            standing = null;
        }
        ServerLevel level = source.getServer().getLevel(TolkienDimensions.ARDA);
        if (level == null) {
            source.sendFailure(Component.literal("There is no Arda on this server."));
            return 0;
        }
        List<CutCommands.Part> parts;
        try {
            parts = CutCommands.parts(level, CUT);
        } catch (IOException unreadable) {
            source.sendFailure(Component.literal("The town's cut could not be read: " + unreadable.getMessage()));
            return 0;
        }
        if (parts.isEmpty()) {
            source.sendFailure(Component.literal("No bree cut to dress - nothing in "
                    + CutCommands.folder(level).resolve(CUT)));
            return 0;
        }
        BlockPos corner = ArdaMap.breePlan();
        Standing work = new Standing(parts, corner, CutCommands.Box.of(parts, corner));
        work.dressOnly = true;
        work.stage = 3;
        work.found = true;
        standing = work;
        source.sendSuccess(() -> Component.literal("Dressing Bree: the ring round the town from " + parts.size()
                + " pieces of its outline, nothing of the town laid - at most " + BUDGET_MS + " ms a tick."), true);
        return parts.size();
    }

    /** Lays, clears and dresses the town now, wherever the players are, at the same budget a tick. */
    private static int raiseNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Standing work = autospawn(source.getServer());
        if (work == null) {
            source.sendFailure(Component.literal("Bree already stands here, or there is no Bree cut to raise."));
            return 0;
        }
        work.found = true;
        source.sendSuccess(() -> Component.literal("Raising Bree: " + work.parts.size() + " pieces to lay, then the"
                + " country out of it, then the ring - at most " + BUDGET_MS + " ms a tick."), true);
        return work.parts.size();
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        standing = null;
        autospawn(event.getServer());
        // A world that already holds the town gets its hall on the next start. This is asked of every world and not
        // only the ones raising a town: raise refuses while the note says the town is unfinished, and a town that is
        // finished has already been through the pass that would have laid over the pin.
        ServerLevel arda = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (arda != null) TownHalls.raise(arda, "bree");
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        Standing work = standing;
        if (work == null) return;
        ServerLevel level = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (level == null) return;
        if (work.began < 0) {
            // A hand's ask is taken at once; the world's own waits for the start to settle and for somebody to be near.
            if (!work.found && event.getServer().getTickCount() < GRACE_TICKS) return;
            if (!work.found && !watched(level, work.box)) return;
            work.began = event.getServer().getTickCount();
            if (work.dressOnly) {
                LOGGER.info("Bree: dressing the ground round the town again - {} pieces of its outline, then the"
                        + " ring, at {} ms a tick", work.parts.size(), BUDGET_MS);
            } else {
                LOGGER.info("Bree: raising the town - {} chunks of ground to wait for, then {} pieces and the ring, at"
                        + " {} ms a tick", work.groundChunks(), work.parts.size(), BUDGET_MS);
            }
        }
        long started = System.nanoTime();
        try {
            boolean done = false;
            while (!done) {
                done = work.step(level);
                if (elapsedMs(started) >= BUDGET_MS) break;
            }
            work.ticks++;
            if (done) {
                if (!work.dressOnly) work.release(level);
                standing = null;
                note(level, work.planted);
                // The town's hall goes up with the town and after it: this pass has just laid the cut, cleared the
                // footprint and dressed the ring, and a hall stood in that ground first would have been cleared with
                // the country. After the note, so the raise finds the town finished rather than still coming up.
                if (!work.dressOnly) TownHalls.raise(level, "bree");
                // The town's people come last for the same reason its hall does: the pass has just laid the cut and
                // dressed the ground round it, and a body stood in that ground first would have been left in the
                // country it was cleared out of. The innkeeper is one of those people and comes up with them: he used
                // to wait for `/bree folk`, which is a world that raised its town and then reloaded with the inn's
                // door and nobody in front of it. The inn's own people and the pair on its chairs are stood here
                // for the same reason: they belong to a building that has just been laid, and a body stood in
                // that ground first would have been left in the country the clear took out.
                if (!work.dressOnly) {
                    benchTheChair(level, work.planted);
                    inhabit(level);
                    standBarliman(level);
                    inhabitInn(level, work.planted);
                    standStrider(level, work.planted);
                    seatInnFolk(level, work.planted);
                }
                if (work.dressOnly) {
                    LOGGER.info("Bree: the ground round the town is dressed in {} ticks ({} s)", work.ticks,
                            String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D));
                } else {
                    LOGGER.info("Bree: the town stands at {} in {} ticks ({} s), dressed to its own outline",
                            work.planted.toShortString(), work.ticks,
                            String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D));
                }
            }
        } catch (IOException unreadable) {
            LOGGER.warn("Bree: {} could not be done: {}", work.dressOnly ? "the dressing" : "the raising",
                    unreadable.getMessage());
            if (!work.dressOnly) work.release(level);
            standing = null;
        }
    }

    /** Whether anybody is near enough to see the town come up, measured from the footprint rather than a corner. */
    private static boolean watched(ServerLevel level, CutCommands.Box box) {
        for (ServerPlayer player : level.players()) {
            BlockPos at = player.blockPosition();
            int dx = Math.max(0, Math.max(box.lowX() - at.getX(), at.getX() - box.highX()));
            int dz = Math.max(0, Math.max(box.lowZ() - at.getZ(), at.getZ() - box.highZ()));
            if (Math.hypot(dx, dz) <= REACH) return true;
        }
        return false;
    }

    private static double elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0D;
    }

    /** The town in the middle of being raised: its cut, its corner, and how far through the four stages it is. */
    private static final class Standing {
        private final List<CutCommands.Part> parts;
        /** The same pieces in the shape the shared drape reads: the city's, which is how every cut is dressed. */
        private final List<CityCommands.Part> cityParts;
        private final BlockPos planted;
        private final CutCommands.Box box;
        /** The same box in the shared drape's shape, which is the one it lays its ring in. */
        private final CityCommands.Box cityBox;
        /** The chunks the town is laid and dressed over, as a rectangle: the footprint and the drape's ring. */
        private final int chunkLowX;
        private final int chunkLowZ;
        private final int chunkWide;
        private final int chunkDeep;
        private CutCommands.Shape shape;
        private Dressing.Job dressing;
        /** The tick the pass began on, -1 until it does, and how many ticks it has taken. */
        private int began = -1;
        private int ticks;
        /** Whether a hand asked for it, rather than a player being near. */
        private boolean found;
        /**
         * Whether this is the drape alone: the ring dressed round a town that already stands, with no ground asked
         * for, no piece laid and no country cleared out of it.
         */
        private boolean dressOnly;
        /** 0 asking for ground, 1 laying, 2 clearing, 3 dressing. */
        private int stage;
        private int piece;
        private int column;
        /** How far through the rectangle the ground has been asked for and taken. */
        private int askedUpto;

        private Standing(List<CutCommands.Part> parts, BlockPos planted, CutCommands.Box box) {
            this.parts = parts;
            this.cityParts = CutCommands.cityParts(parts);
            this.planted = planted;
            this.box = box;
            this.cityBox = CityCommands.Box.of(this.cityParts, planted);
            int reach = CityCommands.DRAPE_REACH;
            this.chunkLowX = (box.lowX() - reach) >> 4;
            this.chunkLowZ = (box.lowZ() - reach) >> 4;
            this.chunkWide = ((box.highX() + reach) >> 4) - this.chunkLowX + 1;
            this.chunkDeep = ((box.highZ() + reach) >> 4) - this.chunkLowZ + 1;
        }

        /** How many chunks the ground under the town is. */
        private int groundChunks() {
            return this.chunkWide * this.chunkDeep;
        }

        /** Which chunk of the rectangle the nth chunk of it is. */
        private int chunkX(int index) {
            return this.chunkLowX + index / this.chunkDeep;
        }

        private int chunkZ(int index) {
            return this.chunkLowZ + index % this.chunkDeep;
        }

        /** One unit of the stage it is on; true when the whole town is up. */
        private boolean step(ServerLevel level) throws IOException {
            if (this.stage == 0) return awaitGround(level);
            if (this.stage == 1) return layPiece(level);
            if (this.stage == 2) return clearBand(level);
            return dressStep(level);
        }

        /**
         * Asks vanilla for the ground, a chunk a tick, and takes each as it comes.
         * <p>
         * A ticket is what generates a chunk on the game's own threads; the level's own {@code getChunk} is what
         * finishes it, its sections and its light. Asked for as one region that finishing is a single drain of
         * forty-odd seconds - the village measured it - so it is paid a chunk's worth a tick here instead.
         *
         * @return false, always: the wait is the stage
         */
        private boolean awaitGround(ServerLevel level) {
            if (this.askedUpto == 0) {
                LOGGER.info("Bree: asking vanilla for {} chunks of ground under the town", groundChunks());
            }
            if (this.askedUpto < groundChunks()) {
                int at = this.askedUpto++;
                level.getChunkSource().updateChunkForced(new ChunkPos(chunkX(at), chunkZ(at)), true);
                level.getChunk(chunkX(at), chunkZ(at));
                return false;
            }
            this.stage = 1;
            return false;
        }

        private boolean layPiece(ServerLevel level) throws IOException {
            CutCommands.lay(level, CUT, this.parts.get(this.piece), this.planted);
            if (++this.piece < this.parts.size()) return false;
            this.stage = 2;
            return false;
        }

        private boolean clearBand(ServerLevel level) throws IOException {
            if (this.shape == null) this.shape = CutCommands.shape(level, CUT, this.parts);
            int total = this.shape.wide() * this.shape.deep();
            if (total <= 0) {
                this.stage = 3;
                return false;
            }
            int upto = Math.min(total, this.column + COLUMNS_PER_UNIT);
            CutCommands.clearColumns(level, this.planted, this.box, this.shape, this.column, upto);
            this.column = upto;
            if (this.column < total) return false;
            this.stage = 3;
            return false;
        }

        private boolean dressStep(ServerLevel level) throws IOException {
            if (this.dressing == null) {
                // The town's deck is its own grass line, five over the marker course, and its trees are not its shape:
                // both are the village's answers, and both are the town's numbers rather than the city's.
                this.dressing = Dressing.begin(level, CutCommands.folder(level).resolve(CUT),
                        piece -> CutCommands.raw(level, CUT, piece), this.cityParts, this.planted, this.cityBox,
                        true, ArdaMap.BREE_DECK_LIFT, CityCommands.DRAPE_REACH);
            }
            return !this.dressing.step(level);
        }

        /** Gives the ground back: the town is up, so nothing needs the chunks held for it. */
        private void release(ServerLevel level) {
            for (int at = 0; at < groundChunks(); at++) {
                level.setChunkForced(chunkX(at), chunkZ(at), false);
            }
        }
    }

    /** Where this world's note about the town lives: beside its cut, in the save's own folder. */
    private static Path marker(ServerLevel level) {
        return CutCommands.folder(level).resolve(CUT).resolve(MARKER);
    }

    /** Writes the note that says what the town stands on, so the next start knows whether it still holds it. */
    private static void note(ServerLevel level, BlockPos corner) {
        try {
            Path marker = marker(level);
            Files.createDirectories(marker.getParent());
            StringBuilder line = new StringBuilder()
                    .append(level.dimension().identifier()).append(' ')
                    .append(corner.getX()).append(' ').append(corner.getY()).append(' ').append(corner.getZ())
                    .append(' ').append(CutCommands.fingerprint(level, CUT))
                    .append(' ').append(DRESS_VERSION);
            for (Probe probe : probe(level, corner)) {
                line.append(' ').append(probe.top()).append('@')
                        .append(probe.block() == null ? "-" : probe.block());
            }
            Files.writeString(marker, line.toString());
        } catch (IOException unwritable) {
            LOGGER.warn("Bree: the town stands, but that could not be written: {}", unwritable.getMessage());
        }
    }
}
