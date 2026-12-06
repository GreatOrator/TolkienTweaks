package com.greatorator.tolkienmobs.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * The hand for laying a cut that is not the city.
 * <p>
 * {@code /tmcity} stands Rivendell up, and it knows the city by heart: the folder its re-cuts are worked out in, the
 * table its pieces are listed in, the cut in the jar it is read from, and the dressing that settles the valley's ground
 * to its walls are four constants and a name. That is the right shape for a cut the pack ships and the campaign walks
 * through, and the wrong shape for the thing this exists for: any other build, cut the same way into 48-cubes with a
 * {@code .parts} table beside it, put down somewhere to be looked at. Before this, doing that meant renaming a build to
 * {@code rivendell} and dropping it into a copy of the save, which also drags in the drape, the apron and the outflow
 * pass - three things tuned to that one city and answerable to nothing about this one.
 * <p>
 * So this is the plain hand, with five words and no opinion about what it is laying: {@code list}, which says what
 * cuts the world is holding; {@code table}, which reads one and says how big it is without laying a block of it;
 * {@code place}, which lays every piece of one from a corner; {@code clear}, which strips the country out of a cut
 * that is already standing, off its top and out of its box; and {@code drape}, which dresses the ring of ground
 * round it to the cut's own outline. It plants no marker, stands nobody and opens no road - a cut laid with it is
 * exactly the blocks that were cut and the ground dressed to them, which is what makes it usable for asking
 * questions of a map rather than for putting a city in a world.
 * <p>
 * A cut is a folder: the pieces, named as the cutter named them, and a table called {@code <cut>.parts} listing each
 * one's offset and its own size, lowest band first. It is read from the world's own {@code tolkienmobs/cuts} folder, so
 * a build under test can be dropped into a save that travels with it, and from the jar's {@code
 * data/tolkienmobs/structure} beside the city's, so a cut that ships needs nothing beside it. The jar is asked first
 * for the same reason the city's is: a folder left over from an older cut cannot quietly win.
 * <p>
 * The corner is the cut's own low corner, in the frame the pieces were cut against rather than in the frame of whoever
 * cut them: a table that starts its offsets at zero and a table that starts them at minus forty both land their
 * north-west bottom block on the block the caller names. Given no corner, it uses the caller's feet on the ground under
 * them, which is the right answer for a building and the wrong one for a map: a build four hundred blocks across laid
 * at whatever height the caller was standing leaves half of itself under the ground and half of it in the air, so a
 * pinned height is worth typing.
 */
@EventBusSubscriber(modid = MODID)
public final class CutCommands {
    /** Gamemaster-level operators, and anyone building in creative. */
    private static final Predicate<CommandSourceStack> MAY_BUILD = source -> {
        ServerPlayer player = source.getPlayer();
        return (player != null && player.isCreative())
                || Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source);
    };

    /** Where a world keeps the cuts of its own: one folder per cut, in the save. */
    private static final String FOLDER = "cuts";
    /** Where a cut ships: one folder per cut, beside the city's own, in the jar. */
    private static final String JAR_CUT = "/data/tolkienmobs/structure/";
    /** The table inside a cut's folder that says where each piece stands and how big it is. */
    private static final String TABLE = ".parts";
    /** A piece this wide and this tall is one the cutter wrote no size for. */
    private static final int TILE = 48;
    /**
     * How wide the band of country left standing inside a cut's own edge is, in blocks.
     * <p>
     * The clear takes the land off a cut's columns down to the cut's own top, which is right everywhere the build
     * stands inside its footprint and wrong at the line where the build stops: the ground outside is where the land
     * put it and the first column inside holds a roofline, so the join is a cliff one column wide - the face the owner
     * has photographed at the Shire's edge. The band is the answer: the country keeps standing at the edge and is
     * rolled down into the build over these blocks, so the seam is a hillside with the land's own grass on it.
     * <p>
     * Fourteen blocks is a slope and not a shelf - a bank eight blocks high over fourteen is one block down for every
     * one or two out, which is what a country riser looks like - and it is short enough that no village's own ground is
     * buried further in. Every column of the band is measured against the country's own height at that column, not
     * against a plane laid through the box, so the bank follows the land's own contour lines rather than the rectangle.
     */
    static final int RIM_FEATHER = 14;
    /**
     * How far the band's inner edge wanders, in blocks, so the bank's foot is ragged rather than a line drawn with a
     * foot-rule. Added to the feather a column at a time, from the column's own coordinates, so the same world always
     * dresses the same way.
     */
    private static final int RIM_JITTER = 3;
    /** The furthest in the band reaches: its feather plus the whole of its wander. */
    static final int RIM_REACH = RIM_FEATHER + RIM_JITTER;
    /**
     * The deepest bank the band will leave standing, in blocks.
     * <p>
     * A country that stands twelve blocks over the cut's own top is a hillside the band can grade. One that stands
     * forty is a build under a mountain, and leaving all forty standing at its edge buries the build rather than
     * joining it: past this the country above is the cut's to take off, as it always was. Measured on the Shire, the
     * land at the footprint's line stands under eight over the build in every column of the band.
     */
    private static final int RIM_CAP = 12;
    /**
     * How far under the top of a column the band will look for the ground it stands on, in blocks.
     * <p>
     * A crown is ten or twelve blocks deep at most, so forty is more than any tree needs and still short of the air
     * over a cave: a column whose ground is further under its top than this has a hole in it rather than country the
     * band can join, and is left exactly as it stands.
     */
    private static final int COLUMN_DEPTH = 40;
    /** Templates already read this session, keyed by cut and piece, so a cut laid twice is parsed once. */
    private static final Map<String, StructureTemplate> LOADED = new HashMap<>();
    /** A cut's own shape, keyed by cut, so a clearing or a drape is answered once. */
    private static final Map<String, Shape> SHAPES = new HashMap<>();

    private CutCommands() {
    }

    /** One piece: its file, where its corner sits in the frame the cut was taken in, and its own size. */
    record Part(String name, int dx, int dy, int dz, int wide, int deep, int tall) {
        /** A piece out of a cut that did not write its sizes was one whole tile each way. */
        Part(String name, int dx, int dy, int dz) {
            this(name, dx, dy, dz, TILE, TILE, TILE);
        }
    }

    /** The ground a cut covers once its corner is planted, in world coordinates. */
    record Box(int lowX, int lowY, int lowZ, int highX, int highY, int highZ) {
        static Box of(List<Part> parts, BlockPos corner) {
            int lowX = parts.stream().mapToInt(Part::dx).min().orElse(0);
            int lowY = parts.stream().mapToInt(Part::dy).min().orElse(0);
            int lowZ = parts.stream().mapToInt(Part::dz).min().orElse(0);
            int highX = parts.stream().mapToInt(part -> part.dx() + part.wide() - 1).max().orElse(0);
            int highY = parts.stream().mapToInt(part -> part.dy() + part.tall() - 1).max().orElse(0);
            int highZ = parts.stream().mapToInt(part -> part.dz() + part.deep() - 1).max().orElse(0);
            return new Box(corner.getX() + lowX, corner.getY() + lowY, corner.getZ() + lowZ,
                    corner.getX() + highX, corner.getY() + highY, corner.getZ() + highZ);
        }

        /** Whether a position stands on this ground, which is where a village's own weather happens. */
        boolean holds(double x, double y, double z) {
            return x >= lowX && x <= highX + 1 && y >= lowY && y <= highY + 1 && z >= lowZ && z <= highZ + 1;
        }

        /** The box as a sentence, in the order a person reads a map: across, then depth, then height. */
        String spoken() {
            return "x " + lowX + " to " + highX + ", z " + lowZ + " to " + highZ
                    + ", y " + lowY + " to " + highY;
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tmcut")
                .requires(MAY_BUILD)
                .then(Commands.literal("list").executes(CutCommands::list))
                .then(Commands.literal("table")
                        .then(Commands.argument("cut", StringArgumentType.word())
                                .executes(CutCommands::table)))
                .then(Commands.literal("place")
                        .then(Commands.argument("cut", StringArgumentType.word())
                                .executes(context -> place(context, null))
                                .then(Commands.argument("corner", BlockPosArgument.blockPos())
                                        .executes(context -> place(context, BlockPosArgument.getBlockPos(context, "corner"))))))
                .then(Commands.literal("clear")
                        .then(Commands.argument("cut", StringArgumentType.word())
                                .executes(context -> clear(context, null))
                                .then(Commands.argument("corner", BlockPosArgument.blockPos())
                                        .executes(context -> clear(context, BlockPosArgument.getBlockPos(context, "corner"))))))
                .then(Commands.literal("drape")
                        .then(Commands.argument("cut", StringArgumentType.word())
                                .executes(context -> drape(context, null))
                                .then(Commands.argument("corner", BlockPosArgument.blockPos())
                                        .executes(context -> drape(context, BlockPosArgument.getBlockPos(context, "corner")))))));
    }

    /** Says which cuts this world is holding: the folders in the save, one cut each. */
    private static int list(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Path folder = folder(source.getLevel());
        List<String> names = new ArrayList<>();
        try {
            if (Files.isDirectory(folder)) {
                try (Stream<Path> walk = Files.list(folder)) {
                    walk.filter(Files::isDirectory)
                            .map(path -> path.getFileName().toString())
                            .sorted()
                            .forEach(names::add);
                }
            }
        } catch (IOException failed) {
            source.sendFailure(Component.literal("The world's cuts could not be read: " + failed.getMessage()));
            return 0;
        }
        if (names.isEmpty()) {
            source.sendSuccess(() -> Component.literal("No cuts in " + folder
                    + " - drop a cut in there as one folder holding its pieces and its .parts table."), false);
            return 0;
        }
        String spoken = String.join(", ", names);
        source.sendSuccess(() -> Component.literal("Cuts in this world: " + spoken
                + ". /tmcut table <cut> reads one, /tmcut place <cut> lays it."), false);
        return names.size();
    }

    /** Reads a cut's table and says how big it is, without laying a block of it. */
    private static int table(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String name = StringArgumentType.getString(context, "cut");
        try {
            List<Part> parts = parts(source.getLevel(), name);
            if (parts.isEmpty()) {
                source.sendFailure(Component.literal(noTable(source.getLevel(), name)));
                return 0;
            }
            Box box = Box.of(parts, BlockPos.ZERO);
            String spoken = box.spoken();
            int pieces = parts.size();
            int bands = bands(parts).size();
            int deck = deck(source.getLevel(), name);
            source.sendSuccess(() -> Component.literal(name + ": " + pieces + " pieces over " + bands
                    + " bands, " + spoken + " from its own corner, floor " + deck
                    + " over it. /tmcut place " + name + " <x> <y> <z> lays it there."), false);
            return pieces;
        } catch (IOException failed) {
            source.sendFailure(Component.literal("The cut could not be read: " + failed.getMessage()));
            return 0;
        }
    }

    /**
     * Lays every piece of a cut from a corner, lowest band first, in one word.
     * <p>
     * A corner given is the cut's own low corner, and the cut's lowest offsets are taken off it exactly as the city's
     * planting takes them off a pin: a table that starts its offsets at zero lands its north-west bottom block on the
     * block named, and so does one that starts them forty blocks in. A corner not given is the caller's feet at the
     * ground under them, which suits a shed and not a map, so the height is worth typing when the height matters.
     */
    private static int place(CommandContext<CommandSourceStack> context, BlockPos corner) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        String name = StringArgumentType.getString(context, "cut");
        try {
            List<Part> parts = parts(level, name);
            if (parts.isEmpty()) {
                source.sendFailure(Component.literal(noTable(level, name)));
                return 0;
            }
            BlockPos pointed = corner == null ? feetOnGround(level, source) : corner;
            BlockPos planted = new BlockPos(pointed.getX() - lowest(parts, Part::dx),
                    pointed.getY() - lowest(parts, Part::dy),
                    pointed.getZ() - lowest(parts, Part::dz));
            Box box = Box.of(parts, planted);
            if (box.highY() >= level.getMaxY()) {
                int tall = box.highY() - box.lowY() + 1;
                int overflow = box.highY() - level.getMaxY() + 1;
                source.sendFailure(Component.literal("That is " + tall + " blocks tall, so " + overflow
                        + " of it stand above the sky and cannot be laid. Place the corner at y "
                        + (level.getMaxY() - tall) + " or lower to stand all of it."));
            }
            for (Part part : parts) {
                lay(level, name, part, planted);
            }
            String spoken = box.spoken();
            int pieces = parts.size();
            source.sendSuccess(() -> Component.literal("Laid " + pieces + " pieces of " + name + ": " + spoken
                    + ". Nothing was dressed, planted or stood - the cut is the blocks that were cut."), true);
            return pieces;
        } catch (IOException failed) {
            source.sendFailure(Component.literal("The cut could not be read: " + failed.getMessage()));
            return 0;
        }
    }

    /**
     * Clears the country out of a cut that is already standing: the hill off its top, and the country's own blocks out
     * of its box.
     * <p>
     * A build laid into Arda arrives interred, and clearing only what stands over it is half a job. The other half is
     * what the country leaves <em>inside</em> the footprint: its ground under a tree's canopy, because the canopy is
     * that column's top and the ground under it is below it; its gravel where an old riverbed reaches the build's own
     * height; a shelf of stone wherever a hillside crosses the build's surface. None of that is above the cut, so a
     * pass that stops at the cut's top never sees it, and it reads as stone standing in a village.
     * <p>
     * So this does both, column by column. Above the cut's own top, everything down to that top comes off - hills, the
     * country's trees, a drawn channel standing in the air over a yard. Then, between the cut's top and its bottom,
     * every position the cut leaves empty has the country taken out of it: the cut's own blocks stay exactly as they
     * were cut, and anything that is not one of them is air. What is below the cut is left alone, because below the
     * cut is the country's own ground and the build stands on it. A tree standing on that ground is the build's
     * own and not the country's, and is left whole: see {@link #standsOnOwnGround}.
     */
    private static int clear(CommandContext<CommandSourceStack> context, BlockPos corner) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        String name = StringArgumentType.getString(context, "cut");
        try {
            List<Part> parts = parts(level, name);
            if (parts.isEmpty()) {
                source.sendFailure(Component.literal(noTable(level, name)));
                return 0;
            }
            BlockPos pointed = corner == null ? feetOnGround(level, source) : corner;
            BlockPos planted = plantedAt(parts, pointed);
            Box box = Box.of(parts, planted);
            Shape shape = shape(level, name, parts);
            Cleared done = clearColumns(level, planted, box, shape, 0, shape.wide() * shape.deep());
            source.sendSuccess(() -> Component.literal("Cleared " + name + ": " + done.columns()
                    + " columns cut back to the build, " + done.blocks() + " blocks of the country removed, "
                    + done.deepest() + " deep at the worst, " + done.kept() + " trees left standing on its own"
                    + " ground, " + done.banked() + " columns of its edge kept a bank."), true);
            return done.columns();
        } catch (IOException failed) {
            source.sendFailure(Component.literal("The cut could not be read: " + failed.getMessage()));
            return 0;
        }
    }

    /**
     * How far outside a cut whose edge is its own ground the ring is dressed, in blocks.
     * <p>
     * The reach is the whole difference between the city's drape and a village's: sixty blocks with the mountain
     * planted over the build's own high points, or a short one with the ring carried down to the land at the build's
     * own edge, one block for one out. A cut that names its own floor in its table is a cut whose edge is ground -
     * a hill cut, where the outermost pieces are the country's own slope and the ring is a bank against it - and a
     * sixty-block falloff there is not a shoulder but a ramp of laid ground the width of the reach. The bank only
     * ever touches as many columns as the step it has to cover, so this number bounds the pass rather than shaping
     * it: thirty-two is the towns' own shoulder, and it leaves no step for a bank that runs out of ring.
     */
    private static final int GROUND_REACH = 32;

    /**
     * Dresses the ground round a cut that is already standing to its own outline.
     * <p>
     * The same pass the city gets, for the same reason: a build laid on Arda is a rectangle of one country dropped on
     * another, and its edge is a wall wherever the two do not happen to meet. The drape reads the cut's own outline -
     * the highest block the build puts in each of its columns - and settles the ring of ground outside the footprint
     * to it, cutting down what stands over the outline and filling up what stands under it, easing back into the
     * country over {@code CityCommands.DRAPE_REACH} - or over the short bank of {@link #GROUND_REACH} where the cut
     * says its own edge is ground. Water at the build's edge is left alone, because filling beside a river is what
     * closes its mouth.
     */
    private static int drape(CommandContext<CommandSourceStack> context, BlockPos corner) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        String name = StringArgumentType.getString(context, "cut");
        try {
            List<Part> parts = parts(level, name);
            if (parts.isEmpty()) {
                source.sendFailure(Component.literal(noTable(level, name)));
                return 0;
            }
            BlockPos pointed = corner == null ? feetOnGround(level, source) : corner;
            BlockPos planted = plantedAt(parts, pointed);
            List<CityCommands.Part> cityParts = cityParts(parts);
            CityCommands.Box cityBox = CityCommands.Box.of(cityParts, planted);
            // The table's own floor line says whether this cut's edge is ground: a deck over the city's two is a
            // cut whose outermost pieces are the country's own slope, and its ring is a short bank rather than the
            // mountain's sixty-block falloff. See GROUND_REACH.
            int deck = deck(level, name);
            int reach = reach(level, name);
            CityCommands.Drape done = Dressing.drape(level, folder(level).resolve(name),
                    piece -> raw(level, name, piece), cityParts, planted, cityBox, true, deck, reach);
            int cut = done.cut();
            int filled = done.filled();
            int open = done.open();
            Hobbiton.dressed(level, name, planted);
            source.sendSuccess(() -> Component.literal("Ground dressed round " + name + ": " + cut
                    + " columns cut down, " + filled + " built up, " + open + " left for the water."), true);
            return cut + filled;
        } catch (IOException failed) {
            source.sendFailure(Component.literal("The cut could not be read: " + failed.getMessage()));
            return 0;
        }
    }

    /**
     * How far outside a named cut the ring is dressed, in blocks: the short bank for a cut whose table says its own
     * edge is ground, and the city's shoulder for one that does not.
     * <p>
     * Read from the cut rather than handed in by a caller, so `/tmcut drape` and the world's own raise of the same
     * build cannot disagree about how wide the join is: Dol Guldur's mound is dressed at 32 by both, because
     * `dolguldur.parts` opens with `deck 39` and 39 is over the city's own floor.
     */
    static int reach(ServerLevel level, String cut) {
        return deck(level, cut) > CityCommands.DECK_LIFT ? GROUND_REACH : CityCommands.DRAPE_REACH;
    }

    /**
     * What one sweep of a cut's columns took out: how many columns, how many blocks, the deepest cut, and how many
     * trees it left standing on the build's own ground.
     */
    record Cleared(int columns, long blocks, int deepest, int kept, int banked) {
    }

    /**
     * Clears a run of a cut's columns: the country off their top, and the country out of the cut's own hollows.
     * <p>
     * A run rather than the whole cut because the same sweep is the world's own: a village raised on the first start
     * of a world is cleared a band of columns a tick. What it does per column is the whole of the rule - above the
     * cut's top everything comes off, and between that top and the cut's bottom every position the cut leaves empty is
     * the country's and goes - so a band of it is a band of the same job and not a second idea about clearing.
     * <p>
     * A column whose top is a tree standing on the build's own ground is the build's own and is left whole, which is
     * what keeps a village's party tree: see {@link #standsOnOwnGround}.
     */
    static Cleared clearColumns(ServerLevel level, BlockPos planted, Box box, Shape shape, int first, int upto) {
        int wide = shape.wide();
        int deep = shape.deep();
        int columns = 0;
        int kept = 0;
        int banked = 0;
        int deepest = 0;
        long removed = 0L;
        int last = Math.min(upto, wide * shape.deep());
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int index = Math.max(0, first); index < last; index++) {
            int xi = index % wide;
            int zi = index / wide;
            int x = box.lowX() + xi;
            int z = box.lowZ() + zi;
            int top = shape.top()[index];
            level.getChunk(x >> 4, z >> 4);
            // The sweep above a cut starts over the build's own sky, not at the heightmap alone. A country tree taller
            // than the cut's own blocks stands over the village wherever the heightmap answers with something lower
            // than the cut's top - the template is laid with the flags that tell the level not to update its shapes -
            // and a sweep that began at that answer walked down to the cut's top and found nothing to take.
            int surface = Math.max(level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), box.highY() + 16);
            int taken = 0;
            if (top != Integer.MIN_VALUE) {
                int ceiling = planted.getY() + top;
                if (standsOnOwnGround(level, at, x, z, surface, shape, index, planted.getY())) {
                    kept++;
                    continue;
                }
                // The country the cut's own edge keeps: a bank of the land outside, rolled down into the build over
                // the band at the footprint's line. Away from the band, where the build already stands over the
                // country and where the column is water, this is nought and the sweep is exactly what it always was.
                int down = ceiling + rim(level, x, z, xi, zi, wide, deep, ceiling);
                // A bank laid over the build's own trees buries them. The top it is measured from is the build's
                // ground with its trees left out, so the bank's line can fall in the middle of one of them: the cap
                // then lands on a leaf with the crown's trunk taken off above it, a course of grass over a tree the
                // owner found buried in the bank on 6 December 2026. Where the cut draws its own trees up to that
                // line there is no bank at all: the country over the build's ground comes off and the cut's own
                // blocks are passed over, so the tree stands free on the ground it was drawn on.
                boolean spare = false;
                for (int y = ceiling + 1; y <= down; y++) {
                    if (!shape.solid(index, y - planted.getY())) continue;
                    if (!tree(level.getBlockState(at.set(x, y, z)))) continue;
                    spare = true;
                    down = ceiling;
                    break;
                }
                for (int y = surface; y > down; y--) {
                    at.set(x, y, z);
                    BlockState country = level.getBlockState(at);
                    if (country.isAir()) continue;
                    // The build's own blocks are the build's: only the country over them is what this sweep is for.
                    if (spare && shape.solid(index, y - planted.getY())) continue;
                    level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                    taken++;
                }
                if (down > ceiling) {
                    banked++;
                    // A graded bank is ground and not a cut face: its top course is grass, the way the country's own
                    // risers are, whatever stone the cut opened underneath it. The bank's line is the ground's now -
                    // {@link #rim} reads down through the wood - so the fill under this column's grass begins on the
                    // ground the tree grew in, and the tree above that line is the sweep's and comes off with the rest
                    // of the country over the build. The walk is kept as the guard for a line that still lands inside
                    // a tree: the bank is laid under its own top, so its grass goes on ground wherever a tree stood.
                    // Where the column holds no ground under its leaves at all - a crown over air - nothing is laid.
                    int foot = down;
                    BlockState under = level.getBlockState(at.set(x, foot, z));
                    while (foot > ceiling && tree(under)) {
                        under = level.getBlockState(at.set(x, --foot, z));
                    }
                    boolean onto = under.isSolid() && under.getFluidState().isEmpty();
                    if (onto && foot < down) {
                        for (int y = foot + 1; y <= down; y++) {
                            level.setBlock(at.set(x, y, z), Blocks.DIRT.defaultBlockState(), 2);
                        }
                    }
                    if (onto) level.setBlock(at.set(x, down, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                }
                for (int y = ceiling; y >= planted.getY() + shape.bottom()[index]; y--) {
                    if (shape.solid(index, y - planted.getY())) continue;
                    at.set(x, y, z);
                    if (level.getBlockState(at).isAir()) continue;
                    level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                    taken++;
                }
            }
            // A column the cut draws nothing in is still sky over the build, and so is every block the cut does draw:
            // both are swept for trunks that stand on nothing. See {@link #strays}.
            int columnAt = index;
            taken += strays(level, at, x, z, surface, planted.getY(),
                    y -> y >= planted.getY() && y - planted.getY() < shape.tall()
                            && shape.solid(columnAt, y - planted.getY()));
            if (taken > 0) {
                columns++;
                removed += taken;
                deepest = Math.max(deepest, taken);
            }
        }
        return new Cleared(columns, removed, deepest, kept, banked);
    }

    /**
     * How many blocks a column stands inside the footprint's own edge: nought on the edge itself, rising inward.
     * <p>
     * Shared with the drape, which skips the same band: the clear grades the cut's rim and the drape's inside cut
     * would grade it a second time, at its own four blocks, and put the face back where the clear had just taken it
     * out. One band, one rule, whichever pass is asked about it.
     */
    static int rimDistance(int xi, int zi, int wide, int deep) {
        return Math.min(Math.min(xi, wide - 1 - xi), Math.min(zi, deep - 1 - zi));
    }

    /**
     * How much of the country a column at the cut's own edge keeps standing over the build, in blocks.
     * <p>
     * The bank is the country's own height at the column, weighted by how far in the column stands: all of it at the
     * footprint's line, nought at the band's foot. That height is the ground the column stands on and not the top of
     * anything growing in it - see {@link #footing}, which is what keeps a tree off the bank's line. Because it is the
     * column's own and not a plane laid through the box, the bank follows the land's contour: where the country is
     * high it keeps more ground, so the foot of the slope wanders with the hill instead of running parallel to the
     * rectangle. The foot is jittered a column at a time
     * as well, so no two neighbouring columns end their bank at the same distance in.
     * <p>
     * Three cases keep the sweep as it always was: a column where the country already stands at or under the cut's own
     * top (there is nothing to keep), a column whose ground is water (a bank laid over a sheet fills the water), and a
     * column whose country stands more than {@link #RIM_CAP} over the build (that is a build under a mountain, and the
     * country above it is the cut's to take off).
     *
     * @return the blocks of country left standing over the cut's own top
     */
    private static int rim(ServerLevel level, int x, int z, int xi, int zi, int wide, int deep, int ceiling) {
        int reach = RIM_FEATHER + wander(x, z);
        int inside = rimDistance(xi, zi, wide, deep);
        if (inside >= reach) return 0;
        int ground = footing(level, x, z);
        if (ground == Integer.MIN_VALUE || ground <= ceiling) return 0;
        if (!level.getBlockState(new BlockPos(x, ground, z)).getFluidState().isEmpty()) return 0;
        int over = Math.min(ground - ceiling, RIM_CAP);
        return Math.max(0, Math.min(over, (int) Math.round(over * (reach - inside) / (double) reach)));
    }

    /**
     * The ground a column of the band stands on, read down through whatever grows on it, or {@link Integer#MIN_VALUE}.
     * <p>
     * A height answers with the highest thing in the column, and a height without leaves still answers with a trunk:
     * read from either, a tree standing in the band was the country's own height there, and the bank was kept up to
     * its wood or its crown. The fill that laid the bank then ran from the ground to that line, and the ground came
     * out of it in terraces shaped like the tree - grass on every step, dirt under it, the leaves standing in the
     * steps - which is what the owner photographed on 28 November 2026 and asked to stop: the country had been
     * shaped as if the tree were part of the land. The band joins ground, so the ground is what it is measured on:
     * the read walks down through leaves, wood and the air a bough reaches over, and stops at the first block that
     * is solid or holds a fluid, which is the country's own ground or the water standing on it. A tree's own wood is
     * solid and is walked through as well, which is why the tree is tested first.
     */
    private static int footing(ServerLevel level, int x, int z) {
        int top = Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z),
                level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)) - 1;
        if (top <= level.getMinY()) return Integer.MIN_VALUE;
        int floor = Math.max(level.getMinY(), top - COLUMN_DEPTH);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        BlockState state = level.getBlockState(at.set(x, top, z));
        while (top > floor && (tree(state) || (!state.isSolid() && state.getFluidState().isEmpty()))) {
            state = level.getBlockState(at.set(x, --top, z));
        }
        return top;
    }

    /**
     * A column's own share of the wander a graded bank's foot takes, from its coordinates, so the same world always
     * grades the same way. Shared with the drape, which grades the build's own edge to the same principle.
     */
    static int wander(int x, int z) {
        int hash = x * 0x27d4eb2d ^ z * 0x165667b1;
        hash ^= hash >>> 15;
        return Math.floorMod(hash, RIM_JITTER + 1);
    }

    /**
     * Takes out the trunks that stand on nothing: the bare posts left over a cut.
     * <p>
     * The rest of the clear works column by column, so it either takes everything over a cut's top or nothing at all -
     * and a trunk the cut itself draws is the cut's, so it is never touched. But a drawn trunk with air under it is no
     * more the build's than the country's: a canopied tree in the art is caught in the cut with its crown and its
     * ground, but a trunk that reaches down into air has had the ground taken out from under it, and stands in the
     * village as a pillar. Measured in `DoOver - 1`, the Shire's box held 269 columns topped by wood, every one of them
     * `oak_wood` from the cut (the art holds 5,781 and the world held 5,781), and the tallest of them was six blocks of
     * trunk with four blocks of air under it and grass below that. The same sweep takes the country's own leftovers -
     * a trunk the country left floating over a column the cut draws nothing in, which the clear used to skip entirely.
     * <p>
     * A trunk standing on a solid block, or on another part of a tree, is where it grew and stays; a crown is leaves and
     * is never questioned, so taking a pillar out does not touch the trees round it.
     *
     * @return how many blocks came off
     */
    private static int strays(ServerLevel level, BlockPos.MutableBlockPos at, int x, int z, int surface, int floor,
                              IntPredicate owned) {
        int taken = 0;
        for (int y = surface; y > floor; y--) {
            at.set(x, y, z);
            BlockState state = level.getBlockState(at);
            if (!trunk(state)) continue;
            // A beam is not a trunk standing on nothing. The build's own frames lie level - a hall's roof is laid of
            // courses of oak that have air under them by design - and reading those as strays took them out of the
            // timber one block at a time, which is a roof with its rafters missing and its stairs hanging. Only a post
            // that stands up the column is the sweep's business.
            if (state.hasProperty(RotatedPillarBlock.AXIS)
                    && state.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
                continue;
            }
            // A block the build draws is the build's, whatever stands under it: a post set on a stair or a slab has half
            // a block beneath it and is still a post, and the same goes for every length of trunk a template plants.
            if (owned.test(y)) continue;
            at.set(x, y - 1, z);
            BlockState under = level.getBlockState(at);
            if (under.isSolid() || tree(under)) continue;
            // The whole reach of that trunk goes, a block at a time, as far up as it is wood.
            for (int up = y; up <= surface + 1; up++) {
                at.set(x, up, z);
                if (!trunk(level.getBlockState(at))) break;
                if (owned.test(up)) break;
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                taken++;
            }
        }
        return taken;
    }

    /**
     * Whether a block is a trunk rather than a crown: this mod's logs and wood are in no tag, so the tag alone would
     * leave a pillar of its own timber standing.
     */
    private static boolean trunk(BlockState state) {
        if (state.is(BlockTags.LOGS)) return true;
        return trunk(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
    }

    /** The same reading by name: `log_culumalda`, `wood_lebethron`, `stripped_oak_wood` and the like. */
    private static boolean trunk(String name) {
        return name.endsWith("_log") || name.contains("log_") || name.contains("_wood") || name.contains("wood_");
    }

    /**
     * Whether a column's top is a tree the cut itself draws, which the clear leaves whole.
     * <p>
     * A build's own trees are drawn into it: every leaf and every length of trunk is one of the cut's blocks. So the
     * test is the blocks themselves - the column's tree is read down from the world's top and each block of it has to
     * be one the cut draws in that column - and a tree the art was merely drawn round is not the build's and comes off
     * with the rest of the land.
     * <p>
     * This replaced a test of where the tree's foot stood: the top of a column was read down through leaves and wood to
     * the block the tree stood on, and the column was kept whole if that block was the cut's own ground at or under the
     * top of the column's ground ({@code foot}). That kept a village's party tree, but it kept the land's trees too:
     * every country culumalda, lebethron or oak whose trunk happened to reach the build's own ground, and every one that
     * grew up through a drawn crown, was read as the build's and left standing whole. In `DoOver - 1` 16,617 columns of
     * the Shire still topped out in the country's own tree material over the cut's own top, across 670 of the 1,080
     * chunks of the box, and they are the bare culumalda and Firien stems in the owner's screenshot - trunks with their
     * crowns taken by the clear and their feet on the build's ground, which is the one thing the old test asked about.
     *
     * @return whether the column holds a tree and every block of it is the cut's
     */
    private static boolean standsOnOwnGround(ServerLevel level, BlockPos.MutableBlockPos at, int x, int z,
                                             int surface, Shape shape, int column, int planted) {
        boolean tree = false;
        for (int y = surface - 1; y > planted; y--) {
            BlockState state = level.getBlockState(at.set(x, y, z));
            if (!tree(state)) break;
            if (!shape.solid(column, y - planted)) return false;
            tree = true;
        }
        return tree;
    }

    /**
     * Whether a block is part of a tree rather than part of the ground: leaves, a trunk, a fungus stem.
     * <p>
     * The same reading the drape uses, and for the same reason: this mod's leaves are in {@code #minecraft:leaves},
     * but its logs and wood are in no tag, so the tags alone would read a trunk of the mod's own wood as ground. The
     * Shire's own trees are read by name, and so are the ones it shares with the country - the culumalda and the
     * lebethron of its broadleaf, whose `leaves_` and `hardened_leaves_` crowns and `log_`/`wood_` trunks are no
     * different to the clear, and the holly of Firien beside it.
     */
    private static boolean tree(BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) return true;
        return tree(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
    }

    /** The same reading by name, for a cut read out of its files rather than out of the world. */
    private static boolean tree(String name) {
        return name.endsWith("_leaves") || name.contains("leaves_") || name.endsWith("_log")
                || name.contains("log_") || name.contains("_wood") || name.contains("wood_")
                || name.contains("_stem") || name.contains("_hyphae");
    }

    /** A cut's pieces as the shared drape reads them: the same table, in the city's own shape. */
    static List<CityCommands.Part> cityParts(List<Part> parts) {
        List<CityCommands.Part> city = new ArrayList<>();
        for (Part part : parts) {
            city.add(new CityCommands.Part(part.name(), part.dx(), part.dy(), part.dz(),
                    part.wide(), part.deep(), part.tall()));
        }
        return city;
    }

    /** The corner a cut's own low corner goes on: the block named, less the lowest offsets of its table. */
    private static BlockPos plantedAt(List<Part> parts, BlockPos pointed) {
        return new BlockPos(pointed.getX() - lowest(parts, Part::dx),
                pointed.getY() - lowest(parts, Part::dy),
                pointed.getZ() - lowest(parts, Part::dz));
    }

    /** The caller's feet on the ground under them: the corner a cut is laid at when none is named. */
    private static BlockPos feetOnGround(ServerLevel level, CommandSourceStack source) {
        BlockPos feet = BlockPos.containing(source.getPosition());
        int groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, feet.getX(), feet.getZ());
        return new BlockPos(feet.getX(), groundY, feet.getZ());
    }

    /**
     * Where a cut's own blocks are: its top and bottom in each column, the top of its own ground with its trees left
     * out, and a bit for every block it places.
     */
    record Shape(int wide, int deep, int tall, int low, int[] top, int[] bottom, int[] foot, long[] solid) {
        boolean solid(int column, int localY) {
            int at = column * tall + (localY - low);
            return at >= 0 && at < solid.length * 64 && (solid[at >> 6] & (1L << (at & 63))) != 0L;
        }
    }

    /** A cut's shape, read out of its files: walked once per cut and kept, since a cut does not change in a session. */
    static Shape shape(ServerLevel level, String cut, List<Part> parts) throws IOException {
        Shape cached = SHAPES.get(cut);
        if (cached != null) return cached;
        int lowX = lowest(parts, Part::dx);
        int lowY = lowest(parts, Part::dy);
        int lowZ = lowest(parts, Part::dz);
        int wide = parts.stream().mapToInt(part -> part.dx() + part.wide() - lowX).max().orElse(0);
        int deep = parts.stream().mapToInt(part -> part.dz() + part.deep() - lowZ).max().orElse(0);
        int tall = parts.stream().mapToInt(part -> part.dy() + part.tall() - lowY).max().orElse(0);
        if (wide <= 0 || deep <= 0 || tall <= 0) {
            return new Shape(0, 0, 0, lowY, new int[0], new int[0], new int[0], new long[0]);
        }
        int[] top = new int[wide * deep];
        int[] bottom = new int[wide * deep];
        int[] foot = new int[wide * deep];
        Arrays.fill(top, Integer.MIN_VALUE);
        Arrays.fill(bottom, Integer.MAX_VALUE);
        Arrays.fill(foot, Integer.MIN_VALUE);
        long[] solid = new long[(wide * deep * tall + 63) >> 6];
        for (Part part : parts) {
            CompoundTag piece = raw(level, cut, part.name());
            // The cut is written one palette to a piece, and a piece of a newer cut may carry several; both shapes are
            // read here because the table says nothing about which one the file has. The blocks are taken straight out
            // of the file rather than through a template, so nothing is placed, lit or loaded to find out its shape.
            ListTag palettes = piece.getList("palettes").orElseGet(ListTag::new);
            if (palettes.size() > 0) {
                for (int i = 0; i < palettes.size(); i++) {
                    CompoundTag palette = palettes.getCompoundOrEmpty(i);
                    heights(palette.getList("palette").orElseGet(ListTag::new),
                            palette.getList("blocks").orElseGet(ListTag::new),
                            part, lowX, lowY, lowZ, wide, deep, tall, top, bottom, foot, solid);
                }
            } else {
                heights(piece.getList("palette").orElseGet(ListTag::new),
                        piece.getList("blocks").orElseGet(ListTag::new),
                        part, lowX, lowY, lowZ, wide, deep, tall, top, bottom, foot, solid);
            }
        }
        for (int i = 0; i < bottom.length; i++) {
            if (bottom[i] == Integer.MAX_VALUE) bottom[i] = Integer.MIN_VALUE;
        }
        Shape shape = new Shape(wide, deep, tall, lowY, top, bottom, foot, solid);
        SHAPES.put(cut, shape);
        return shape;
    }

    /** One palette's blocks: a bit for every position the cut fills, and the column's own span. */
    private static void heights(ListTag palette, ListTag blocks, Part part, int lowX, int lowY, int lowZ,
                                int wide, int deep, int tall, int[] top, int[] bottom, int[] foot, long[] solid) {
        String[] names = new String[palette.size()];
        for (int i = 0; i < palette.size(); i++) {
            names[i] = palette.getCompoundOrEmpty(i).getStringOr("Name", "");
        }
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag block = blocks.getCompoundOrEmpty(i);
            int state = block.getIntOr("state", 0);
            if (state < 0 || state >= names.length) continue;
            String name = names[state];
            if (name.endsWith(":air") || name.endsWith("cave_air") || name.endsWith("void_air")) continue;
            ListTag pos = block.getList("pos").orElseGet(ListTag::new);
            if (pos.size() < 3) continue;
            int x = part.dx() - lowX + pos.getIntOr(0, 0);
            int y = part.dy() - lowY + pos.getIntOr(1, 0);
            int z = part.dz() - lowZ + pos.getIntOr(2, 0);
            if (x < 0 || x >= wide || z < 0 || z >= deep || y < 0 || y >= tall) continue;
            int column = z * wide + x;
            int at = column * tall + y;
            solid[at >> 6] |= 1L << (at & 63);
            if (y > top[column]) top[column] = y;
            if (y < bottom[column]) bottom[column] = y;
            if (!tree(name) && y > foot[column]) foot[column] = y;
        }
    }

    /** One file of a cut as the NBT it was written as. */
    static CompoundTag raw(ServerLevel level, String cut, String piece) throws IOException {
        try (InputStream in = open(level, cut, piece)) {
            if (in == null) throw new IOException("no " + piece + " in the " + cut + " cut");
            return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
        }
    }

    /** The lowest a table's offsets go on one axis. */
    private static int lowest(List<Part> parts, ToIntFunction<Part> axis) {
        return parts.stream().mapToInt(axis).min().orElse(0);
    }

    /** One piece, with its chunks made first: a chunk that is not loaded cannot take blocks. */
    static void lay(ServerLevel level, String cut, Part part, BlockPos origin) throws IOException {
        StructureTemplate template = template(level, cut, part.name());
        BlockPos at = origin.offset(part.dx(), part.dy(), part.dz());
        for (int dx = 0; dx < part.wide(); dx += 16) {
            for (int dz = 0; dz < part.deep(); dz += 16) {
                level.getChunk((at.getX() + dx) >> 4, (at.getZ() + dz) >> 4);
            }
        }
        // The piece is clipped to the sky it stands under rather than trusted to fit it, which is the same clip the
        // city's own laying makes and for the same reason: a block written above the ceiling is dropped without a word,
        // and its block entity is not.
        if (at.getY() >= level.getMaxY()) return;
        StructurePlaceSettings settings = new StructurePlaceSettings();
        settings.setBoundingBox(new BoundingBox(at.getX(), Math.max(at.getY(), level.getMinY()), at.getZ(),
                at.getX() + part.wide() - 1, Math.min(at.getY() + part.tall() - 1, level.getMaxY() - 1),
                at.getZ() + part.deep() - 1));
        // Flags 2|16: tell the clients, and do not run the shape updates. A cut is a build and not a circuit, and
        // every shape update asked the level for the neighbour it stood against - a chunk generation per block at
        // the edge of an ungenerated drawing, and what held one server tick for forty-nine seconds when the
        // village was first raised.
        template.placeInWorld(level, at, at, settings, level.getRandom(), 2 | 16);
    }

    /** A piece's template, read from the cut the first time it is asked for. */
    private static StructureTemplate template(ServerLevel level, String cut, String piece) throws IOException {
        String key = cut + "/" + piece;
        StructureTemplate cached = LOADED.get(key);
        if (cached != null) return cached;
        CompoundTag tag;
        try (InputStream in = open(level, cut, piece)) {
            if (in == null) throw new IOException("no " + piece + " in the " + cut + " cut");
            tag = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
        }
        StructureTemplate template = new StructureTemplate();
        template.load(level.holderLookup(Registries.BLOCK), tag);
        LOADED.put(key, template);
        return template;
    }

    /** One file of a cut, from the jar first and the world's own folder second, or nothing at all. */
    private static InputStream open(ServerLevel level, String cut, String file) throws IOException {
        InputStream packed = CutCommands.class.getResourceAsStream(JAR_CUT + cut + "/" + file);
        if (packed != null) return packed;
        Path loose = folder(level).resolve(cut).resolve(file);
        return Files.isRegularFile(loose) ? Files.newInputStream(loose) : null;
    }

    /**
     * How high a cut's own floor stands over the corner it is planted on, in blocks.
     * <p>
     * The drape settles the ring outside a build to the build's outline, and a build's floor is not its roofline: a
     * column whose top is a deck is ground the country meets, and one whose top is a wall is ground the country is cut
     * down to. The city carries the number as a constant of its own, which is right for a floor two over its corner;
     * a village cut out of a hillside has its floor sixteen up, and dressed to the city's number every column outside
     * its walls reads as a roofline. So a cut says what its floor is, in its own table, as a line of its own:
     * <p>
     * <pre>{@code
     * deck 16
     * }</pre>
     * <p>
     * A cut that says nothing gets {@link CityCommands#DECK_LIFT}, which is what every cut laid so far means.
     */
    static int deck(ServerLevel level, String cut) {
        try (InputStream in = open(level, cut, cut + TABLE)) {
            if (in == null) return CityCommands.DECK_LIFT;
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line : reader.lines().toList()) {
                String[] fields = line.trim().split("\\s+");
                if (fields.length < 2 || !"deck".equalsIgnoreCase(fields[0])) continue;
                return Math.max(0, Integer.parseInt(fields[1]));
            }
        } catch (IOException | NumberFormatException unreadable) {
            // A table that cannot be read, or a `deck` line that is not a number, is not a reason to dress the ring to
            // the wrong line: the city's answer is the one every cut used before this line existed.
        }
        return CityCommands.DECK_LIFT;
    }

    /**
     * What this cut is, in one word: how many pieces its table lists, and a hash of the table.
     * <p>
     * The note beside a standing village records this, so a world can tell a cut that has changed since from one that
     * has not. The table is the whole catalogue of a build - every piece, where it stands, how big it is, and the `deck`
     * line the drape reads - so a re-cut, a piece added or taken away, a piece moved sideways or another floor all answer
     * differently, and a world holding the older village then raises it again over what is there. The answer costs a
     * read of a few hundred bytes at a start, not the fourteen megabytes of the pieces themselves: a block changed inside
     * a piece whose place in the table did not change is what the note's `DRESS_VERSION` cannot see either, and a cut is
     * expected to be re-shipped when its blocks move.
     *
     * @return the piece count and a CRC of the table, or what was wrong with reading it
     */
    static String fingerprint(ServerLevel level, String cut) {
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        int pieces = 0;
        try (InputStream table = open(level, cut, cut + TABLE)) {
            if (table == null) return "none";
            for (String line : new BufferedReader(new InputStreamReader(table, StandardCharsets.UTF_8))
                    .lines().toList()) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                if (trimmed.split("\\s+").length >= 4) pieces++;
                crc.update(trimmed.getBytes(StandardCharsets.UTF_8));
            }
            return pieces + "-" + Long.toHexString(crc.getValue());
        } catch (IOException unreadable) {
            return "unreadable";
        }
    }

    /** A cut's table, read in the order it is laid: lowest band first, then a sweep across it. */
    static List<Part> parts(ServerLevel level, String cut) throws IOException {
        List<Part> parts = new ArrayList<>();
        try (InputStream in = open(level, cut, cut + TABLE)) {
            if (in == null) return parts;
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line : reader.lines().toList()) {
                String[] fields = line.trim().split("\\s+");
                if (fields.length < 4) continue;
                try {
                    // The table writes a size across, then tall, then deep - the order a tile is cut in - and a Part
                    // holds it across, deep, tall. The two were handed over as written, which is invisible on a cube
                    // and is not on any other piece: Bucklebury's upper pieces are 48 by 29 by 48, and read as 48
                    // deep the lay clipped their last 19 rows of z away - two strips of the town's hillside left out.
                    parts.add(new Part(fields[0], Integer.parseInt(fields[1]),
                            Integer.parseInt(fields[2]), Integer.parseInt(fields[3]),
                            size(fields, 4), size(fields, 6), size(fields, 5)));
                } catch (NumberFormatException skipped) {
                    // A line that is not a piece is not a reason to refuse the rest of the cut.
                }
            }
        }
        parts.sort((left, right) -> {
            if (left.dy() != right.dy()) return Integer.compare(left.dy(), right.dy());
            if (left.dz() != right.dz()) return Integer.compare(left.dz(), right.dz());
            return Integer.compare(left.dx(), right.dx());
        });
        return parts;
    }

    /** A size out of the table, or a whole tile when the line does not carry one. */
    private static int size(String[] fields, int at) {
        if (fields.length <= at) return TILE;
        try {
            return Math.max(1, Math.min(TILE, Integer.parseInt(fields[at])));
        } catch (NumberFormatException notANumber) {
            return TILE;
        }
    }

    /** The heights the pieces sit at, lowest first: one of these is one band of the cut. */
    private static List<Integer> bands(List<Part> parts) {
        List<Integer> heights = new ArrayList<>();
        for (Part part : parts) {
            if (!heights.contains(part.dy())) heights.add(part.dy());
        }
        heights.sort(Integer::compareTo);
        return heights;
    }

    /** What to say when a cut is not where it was asked for. */
    private static String noTable(ServerLevel level, String cut) {
        return "No cut named " + cut + " - no " + cut + TABLE + " in " + folder(level).resolve(cut)
                + " nor in the jar's " + JAR_CUT + cut + ". /tmcut list says what this world is holding.";
    }

    /** This world's own folder for cuts: the save's, because a cut laid in a world belongs to that world. */
    static Path folder(ServerLevel level) {
        return level.getServer().getWorldPath(LevelResource.ROOT).resolve(MODID).resolve(FOLDER);
    }
}
