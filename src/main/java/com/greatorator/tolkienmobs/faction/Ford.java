package com.greatorator.tolkienmobs.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.greatorator.tolkienmobs.world.registration.ArdaMap;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * A ford: the river's own bed raised into an eroded shoal across it, so a walker wades from bank to bank rather than
 * swimming.
 * <p>
 * A road that crosses water is already told about it - {@link Roads.Water} names the height its surface is laid at,
 * and a {@link Roads.Wet#FORD} is the case where that surface is the bed. That is a road's answer and it is the right
 * one for a road: the crossing is laid a block at a time as the road is. What it leaves is the river. The bed either
 * side of the road is as deep as the drawing made it - the crossing here is forty blocks across with ten of water
 * under it - so a strip of road lying on the bed is a shelf with a drop on both sides, not a ford a person walks.
 * <p>
 * This is the bed's own work, and the shape of it is {@link FordShape}'s: a walk {@link FordShape#DEPTH} courses under
 * the water's surface, its ragged edges wandering, a terrace two courses lower for every two blocks out until the shoal
 * is the river's bed again, the terraces' lips broken into stairs and slabs, the deposit layered from gravel and cobble
 * on top to tuff at the foot, and a fan of sand and gravel spilling over the shoulder the water runs shallow over. That
 * class is asked what a column's crown is and what it is made of; this one reads the river's blocks and lays them.
 * <p>
 * Nothing is cut: the shoal only ever raises the bed, and it never reaches the water's surface, so the river keeps its
 * level and its flow and a ford in a shallow place does nothing at all. Neither is anything read from a stored survey:
 * every course is chosen from the block's own coordinates, so the same world always lays the same shoal and a rebuilt
 * ford is the ford it was. The crossings worth keeping are written down in {@link #SITES}, one line each, and every
 * world raises what it is owed at its first start, so a new one is a table entry rather than a new hand: {@code
 * /tmford raise <name>} lays a written one by hand, {@code /tmford here} lays one under the caller's feet across the
 * axis they are facing, and each world writes down what it has been given so a restart does not raise a second shoal
 * over the first.
 */
@EventBusSubscriber(modid = MODID)
public final class Ford {
    /** How wide the walkable path is across the crossing, before its edges wander. */
    private static final int WIDTH = FordShape.WIDTH;
    /** How many courses under the water's surface the path stands. */
    private static final int DEPTH = FordShape.DEPTH;

    /**
     * One crossing worth keeping: where it is, which way the road runs over it, and how wide and how shallow.
     *
     * @param along the axis the crossing runs on - the road's own direction, not the river's
     */
    record Site(String name, int x, int z, Direction.Axis along, int width, int depth) {
    }

    /**
     * The fords every world is owed, one line each.
     * <p>
     * The first is the crossing the owner stood in on 29 November 2026, on the river south of Hobbiton: two banks at
     * 1321, -1783 and 1321, -1741, the road between them running north and south, and forty blocks of water ten deep
     * between. Anything added here is raised at a world's first start, and can be laid again by
     * {@code /tmford raise <name>}, without a hand reading the river again.
     * <p>
     * The second was added on 3 December 2026 from four photographs of its two banks: the drawn river west of
     * Rivendell's vale, banks at 6244 and 6276 on z -3407 and the walk between them running east and west,
     * thirty-one columns of water with the surface at 145 and a bed of 134 to 141 under it. Its shoal is the same
     * shape as the first's - nothing here is retuned river by river - and 6260 is the middle block, fifteen
     * columns from either bank.
     */
    private static final List<Site> SITES = List.of(
            new Site("ford_1321_-1762", 1321, -1762, Direction.Axis.Z, WIDTH, DEPTH),
            new Site("ford_6260_-3407", 6260, -3407, Direction.Axis.X, WIDTH, DEPTH));

    /**
     * The crossings that may not be raised until the build at the end of their road is whole.
     * <p>
     * A ford is raised at a world's first start, and that is right for a crossing whose road is already there or is
     * the country's own business. The Bruinen crossing at 6,260, -3,407 is not: its road is the one out of Rivendell's
     * vale, which is planned only once the city is finished, and a shoal raised in the river first is a raised bed with
     * nothing leading to it and a walk a player can wade before the city it serves exists. So it waits for
     * {@link CityCommands#complete}, and is raised by the band hand at the moment the last band closes, or at the next
     * start of a world that is already whole. A hand's own {@code /tmford raise} still lays it whenever it is typed:
     * the set is about what a world is owed unbidden.
     */
    private static final Set<String> AFTER_THE_CITY = Set.of("ford_6260_-3407");

    /**
     * How far along a crossing a column may stand and still be that ford's: past either bank of any channel.
     */
    private static final int CROSSING_REACH = 64;

    /**
     * The written crossing a column belongs to, or null where no ford is written down over it.
     * <p>
     * A ford is a place rather than a line. The shoal is raised over the footprint {@link FordShape} gives it - the
     * walk's half-width, the shoulder and the fan either side - so every column of that footprint is the same
     * crossing however far a road's own line runs from the middle, and a road that meets the water anywhere on it
     * has met the ford. What is read is the footprint's shape and not the water standing in a column, because the
     * fan is laid over dry ground as well as wet.
     */
    static Site written(int x, int z) {
        for (Site site : SITES) {
            boolean alongX = site.along() == Direction.Axis.X;
            int along = Math.abs((alongX ? x : z) - (alongX ? site.x() : site.z()));
            int across = Math.abs((alongX ? z : x) - (alongX ? site.z() : site.x()));
            if (across > Math.max(1, site.width() / 2) + 1 + FordShape.SHOULDER + FordShape.FAN) continue;
            if (along > CROSSING_REACH) continue;
            return site;
        }
        return null;
    }

    /**
     * The crossing a road is told about at a column, or null where no ford is written down over its water.
     * <p>
     * This is the answer {@link Roads#water} gives before it asks the routes, and it is the whole of how a road
     * comes to wade a ford instead of bridging it: a ford is the road's own bed - the shoal the river was given -
     * so the crossing stands at the shoal's walk, one course under the water, rather than at a deck. The water's
     * level is the drawing's at the ford's middle, which is the level the shoal is raised to; the banks are the
     * ford's own line, a block either side of that middle, because nothing about a ford needs the pieces a span
     * does. Asked only of water: a column of the fan that stands dry is the country's.
     */
    static Roads.Water water(int x, int z) {
        Site site = written(x, z);
        if (site == null || !ArdaMap.sample(x, z).river()) return null;
        int level = ArdaMap.sample(site.x(), site.z()).water();
        int walk = level - Math.max(1, site.depth());
        boolean alongX = site.along() == Direction.Axis.X;
        return new Roads.Water(alongX ? site.x() - 1 : site.x(), alongX ? site.z() : site.z() - 1,
                alongX ? site.x() + 1 : site.x(), alongX ? site.z() : site.z() + 1, level, walk,
                Roads.Wet.FORD);
    }

    /** Where a world keeps the list of fords it has already been given, beside the level's own folders. */
    private static final String MARKER = "fords.txt";
    private static final Logger LOGGER = LoggerFactory.getLogger(Ford.class);

    private Ford() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tmford")
                .requires(source -> Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source))
                .then(Commands.literal("list").executes(Ford::list))
                .then(Commands.literal("raise")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(Ford::raiseNamed)))
                .then(Commands.literal("here")
                        .executes(context -> here(context, WIDTH, DEPTH))
                        .then(Commands.argument("width", IntegerArgumentType.integer(3, 15))
                                .executes(context -> here(context,
                                        IntegerArgumentType.getInteger(context, "width"), DEPTH))
                                .then(Commands.argument("depth", IntegerArgumentType.integer(1, 4))
                                        .executes(context -> here(context,
                                                IntegerArgumentType.getInteger(context, "width"),
                                                IntegerArgumentType.getInteger(context, "depth")))))));
    }

    /**
     * Raises the fords every world is owed, on the first start that has not had them.
     * <p>
     * The table is the record of the crossings worth keeping, and a record nobody reads is a command somebody has to
     * know about: a fresh world came up with no ford in it until {@code /tmford raise} was typed. So the start raises
     * them - one crossing is a few chunks of the drawing and five thousand blocks, which is nothing beside the village
     * the same start puts up - and writes each one down in {@value #MARKER} in the world's own folder.
     * <p>
     * That list is what keeps a shoal from being raised over itself. A ford only ever raises the bed and it reads the
     * bed it finds, so a second raise would take the first one's own crown for the river's floor and lay one more
     * course on the fan, and a world started five times would wear a shelf it was never given. What is written down is
     * a fact about the world rather than about the code, so a crossing added to the table afterwards is still raised
     * in a world that has been started before.
     */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        ServerLevel level = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (level == null) return;
        Set<String> already = raised(level);
        Set<String> owed = new HashSet<>(already);
        boolean whole = CityCommands.complete(level);
        for (Site site : SITES) {
            if (already.contains(site.name())) continue;
            if (AFTER_THE_CITY.contains(site.name()) && !whole) {
                LOGGER.info("Ford {}: the city its road leads to is not whole, so the river is left as it is",
                        site.name());
                continue;
            }
            raise(level, site, owed);
        }
        if (!owed.equals(already)) remember(level, owed);
    }

    /**
     * Raises one written crossing and writes it into the set this world has been given.
     *
     * @return false when there is no water at the crossing's middle column, so nothing was laid
     */
    private static boolean raise(ServerLevel level, Site site, Set<String> owed) {
        Done done = bar(level, site);
        if (done == null) {
            LOGGER.info("Ford {}: no water at {}, {}, so nothing was raised", site.name(), site.x(), site.z());
            return false;
        }
        LOGGER.info("Ford {}: {} blocks over {} columns, crossing {} of water on {}", site.name(), done.blocks(),
                done.columns(), done.span(), site.along().getName());
        owed.add(site.name());
        return true;
    }

    /**
     * Raises the crossings that were waiting for the city at the end of their road, once that city is whole.
     * <p>
     * The start already answers a world whose city stands; this is for the session that finishes it, where the last
     * band closing is the one moment the answer changes. The band hand calls it there, and it is cheap and harmless
     * when called again or in a world that has been given the crossing: the list in {@value #MARKER} is the record of
     * what a world holds, and a crossing written there is never raised twice.
     */
    public static void raiseDeferred(ServerLevel level) {
        Set<String> already = raised(level);
        if (!CityCommands.complete(level)) return;
        Set<String> owed = new HashSet<>(already);
        for (Site site : SITES) {
            if (!AFTER_THE_CITY.contains(site.name()) || already.contains(site.name())) continue;
            raise(level, site, owed);
        }
        if (!owed.equals(already)) remember(level, owed);
    }

    /** The fords this world has already been given. */
    private static Set<String> raised(ServerLevel level) {
        Path path = marker(level);
        if (!Files.isRegularFile(path)) return Set.of();
        try {
            return new HashSet<>(Files.readAllLines(path, StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException unreadable) {
            LOGGER.warn("Ford: {} could not be read, so every ford is raised again", path, unreadable);
            return Set.of();
        }
    }

    /** Writes the fords this world has been given, so the next start leaves them alone. */
    private static void remember(ServerLevel level, Set<String> names) {
        Path path = marker(level);
        try {
            List<String> lines = new ArrayList<>(names);
            Collections.sort(lines);
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException unwritable) {
            LOGGER.warn("Ford: {} could not be written, so every ford is raised again next start", path, unwritable);
        }
    }

    private static Path marker(ServerLevel level) {
        return level.getServer().getWorldPath(LevelResource.ROOT).resolve(MARKER);
    }

    /** What is written down, and whether the water is there for it now. */
    private static int list(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        for (Site site : SITES) {
            level.getChunk(site.x() >> 4, site.z() >> 4);
            int water = waterTopAt(level, site.x(), site.z());
            source.sendSuccess(() -> Component.literal("- " + site.name() + " at " + site.x() + ", " + site.z()
                    + ", crossing on " + site.along().getName() + ", " + site.width() + " wide and " + site.depth()
                    + " deep, " + (water == FordShape.NONE ? "no water in the middle column"
                    : "water at " + water)), false);
        }
        return SITES.size();
    }

    /** Lays a crossing the table holds. */
    private static int raiseNamed(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "name");
        Site site = SITES.stream().filter(one -> one.name().equals(name)).findFirst().orElse(null);
        if (site == null) {
            source.sendFailure(Component.literal("No ford is written down as " + name + ". The table holds: "
                    + String.join(", ", SITES.stream().map(Site::name).toList()) + "."));
            return 0;
        }
        // A hand's ask is a hand's ask, so it is laid - but a world that raised this one at its start holds the
        // shoal's own crown where the river's floor was, and the fan is the one course that would move.
        if (raised(source.getLevel()).contains(site.name())) {
            source.sendSuccess(() -> Component.literal("This world was given " + site.name() + " at its start:"
                    + " raising it again reads the shoal's own crown as the river's floor and lays one more course"
                    + " over the fan."), false);
        }
        return lay(source, site, true);
    }

    /** Lays a crossing under the caller, on the axis they face - stand on one bank looking at the other. */
    private static int here(CommandContext<CommandSourceStack> context, int width, int depth) {
        CommandSourceStack source = context.getSource();
        BlockPos feet = BlockPos.containing(source.getPosition());
        Entity caller = source.getEntity();
        Direction facing = caller == null ? Direction.SOUTH : caller.getDirection();
        return lay(source, new Site("here", feet.getX(), feet.getZ(), facing.getAxis(), width, depth), false);
    }

    private static int lay(CommandSourceStack source, Site site, boolean written) {
        ServerLevel level = source.getLevel();
        Done done = bar(level, site);
        if (done == null) {
            source.sendFailure(Component.literal("There is no water at " + site.x() + ", " + site.z()
                    + ": a ford is a crossing of a river, and the middle column there stands dry."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Ford at " + site.x() + ", " + site.z() + ": " + done.blocks()
                + " blocks of stone, cobble, gravel and sediment over " + done.columns() + " columns, crossing "
                + done.span() + " blocks of water with the walk " + site.depth() + " under the surface and the shoal"
                + " terraced down to the bed either side."
                + (written ? "" : " It is not written down: add it to the table to have every world raise it.")), true);
        return done.blocks();
    }

    /** What one ford cost: the blocks laid, the columns touched and how much water it crosses. */
    record Done(int blocks, int columns, int span) {
    }

    /**
     * Raises the shoal: reads the river's own columns through {@link FordShape}, then lays what it answered.
     *
     * @return what it laid, or null when there is no water at the crossing's middle column
     */
    private static Done bar(ServerLevel level, Site site) {
        int cx = site.x();
        int cz = site.z();
        level.getChunk(cx >> 4, cz >> 4);
        boolean alongZ = site.along() == Direction.Axis.Z;
        int half = Math.max(1, site.width() / 2);
        FordShape.Shoal shoal = FordShape.read(cx, cz, alongZ, half, Math.max(1, site.depth()),
                new FordShape.Ground() {
                    @Override
                    public FordShape.Water read(int x, int z) {
                        level.getChunk(x >> 4, z >> 4);
                        int top = waterTopAt(level, x, z);
                        return top == FordShape.NONE ? FordShape.Water.DRY
                                : new FordShape.Water(top, bedAt(level, x, z, top));
                    }
                });
        if (shoal == null) {
            return null;
        }
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int blocks = 0;
        for (FordShape.Column column : shoal.columns()) {
            for (int y = column.bed() + 1; y <= column.top(); y++) {
                FordShape.Stone stone = FordShape.deposit(column.x(), y, column.z(), column.top() - y + 1,
                        column.path(), column.sediment());
                level.setBlock(at.set(column.x(), y, column.z()), stone.state(null), 2);
                blocks++;
            }
            if (column.lip() != null) {
                level.setBlock(at.set(column.x(), column.top(), column.z()),
                        FordShape.lip(column.x(), column.top(), column.z()).state(column.lip()), 2);
            }
        }
        return new Done(blocks, shoal.columns().size(), shoal.span());
    }

    /** The surface of the water standing in a column, or {@link FordShape#NONE} when none does. */
    private static int waterTopAt(ServerLevel level, int x, int z) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
        int floor = Math.max(level.getMinY(), top - 64);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = top; y >= floor; y--) {
            if (!level.getBlockState(at.set(x, y, z)).getFluidState().isEmpty()) return y;
        }
        return FordShape.NONE;
    }

    /** The block the bed stands on: the first solid course under the water. */
    private static int bedAt(ServerLevel level, int x, int z, int waterTop) {
        int floor = Math.max(level.getMinY(), waterTop - 64);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = waterTop - 1; y >= floor; y--) {
            BlockState state = level.getBlockState(at.set(x, y, z));
            if (!state.getFluidState().isEmpty() || state.isAir()) continue;
            return y;
        }
        return floor;
    }
}
