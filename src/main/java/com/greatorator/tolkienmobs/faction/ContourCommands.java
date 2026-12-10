package com.greatorator.tolkienmobs.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;
import static com.greatorator.tolkienmobs.init.TolkienBlocks.COBBLED_MOUNTAIN_STONE;

/**
 * Draws a wall along the contour of the ground, by hand.
 * <p>
 * The owner's ask of 10 December 2026: the shelf the town stands on is a forced shape, so its edge is the same in every
 * world, and a wall round it wants that edge and not a straight line of runs. Two points are named, and the shelf they
 * stand on is traced: every column whose ground is exactly the level is the shelf, the shelf's rim is the edge of that
 * set, the rim is stepped in by an inset, and a wall is stood along the rim between the points, column by column, each
 * column on its own foot.
 * <p>
 * The options past the rim's own numbers are all points and words rather than more numbers: {@code via <point>} sends
 * the wall the long way round a closed rim, {@code gate <point> <width>} leaves an opening where that point stands, and
 * {@code arch} cuts the opening's top corners with upside-down stairs so the gate reads as an arch and not as a square
 * hole. Each one is read from the command as it was typed, so the same name can mean the same thing everywhere.
 * <p>
 * The trace and the laying both live in {@link Contours}, so this command and the walls every world makes from
 * {@link Contours#lines()} cannot drift apart. A wall the owner settles on here is written down as one line of
 * {@code Contours.LINES} and then stands in every world.
 * {@code steps} climbs the wall's inside face on either side of the gate, so the wall walk is reached from the town.
 * {@code crown} adds the battlement course: a merlon on every other column above the top, of the wall's stone, of
 * slabs, or of stairs, with the gap beside it left open. It comes after the gate and before the stones.
 * {@code towers} stands the wall tower on each end of the wall, one every hundred columns, and one either side of the
 * gate three columns past the bottom step of its stair. The wall runs into the tower's own wall of the same stone, so
 * the two meet with no gap, and leaves the tower's room and its doorway lane clear, so the door opens whatever the wall's
 * thickness. The Carn Dum copy of the tower carries no air, so it never clears the ground about it.
 * <p>
 * One root, {@code /tmwall <from> <to> [level] [inset] [height] [thickness] [via <point>] [gate <point> <width> [arch]]
 * [crown [slabs|stairs]]
 * [block] [block2] [block3] [block4]}: each stone is any block state, up to four are mixed evenly block by block, and
 * the mod's cobbled mountain stone is laid when none is named. It answers to the same caller the other arrangement
 * commands do: a gamemaster-level operator, or a player in creative.
 */
@EventBusSubscriber(modid = MODID)
public final class ContourCommands {
    /** Gamemaster-level operators, and anyone building in creative. */
    private static final Predicate<CommandSourceStack> MAY_ARRANGE = source -> {
        if (source.getPlayer() != null && source.getPlayer().isCreative()) return true;
        return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source);
    };

    /** The block arguments, in the order the command takes them, so the wall can be built of up to four stones. */
    private static final String[] BLOCK_ARGUMENTS = {"block", "block2", "block3", "block4"};

    /** The short names of the same four stones, so a wall of four fits inside chat's character cap. */
    private static final String[] SHORT_ARGUMENTS = {"stone", "stone2", "stone3", "stone4"};

    /** A short name for a stone of the mountain set: the wall's own kit, spelled so four of them fit one command. */
    private static final Map<String, String> SHORT_STONES = Map.of(
            "stone", "mountain_stone",
            "cobbled", "cobbled_mountain_stone",
            "mossy_cobbled", "mossy_cobbled_mountain_stone",
            "bricks", "mountain_stone_bricks",
            "mossy_bricks", "mossy_mountain_stone_bricks",
            "cracked", "cracked_mountain_stone_bricks",
            "smooth", "smooth_mountain_stone");

    private static final SimpleCommandExceptionType NOT_A_STONE =
            new SimpleCommandExceptionType(Component.literal("That short name is not a stone of the mountain set."));

    private ContourCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tmwall")
                .requires(MAY_ARRANGE)
                .then(Commands.argument("from", BlockPosArgument.blockPos())
                        .then(Commands.argument("to", BlockPosArgument.blockPos())
                                .executes(context -> wall(context, Integer.MIN_VALUE, 2, 4, 1))
                                .then(Commands.argument("level", IntegerArgumentType.integer(-64, 400))
                                        .executes(context -> wall(context, level(context), 2, 4, 1))
                                        .then(Commands.argument("inset", IntegerArgumentType.integer(0, 16))
                                                .executes(context -> wall(context, level(context), inset(context), 4, 1))
                                                .then(Commands.argument("height", IntegerArgumentType.integer(1, 32))
                                                        .executes(context -> wall(context, level(context), inset(context),
                                                                IntegerArgumentType.getInteger(context, "height"), 1))
                                                        .then(Commands.argument("thickness",
                                                                        IntegerArgumentType.integer(1, 8))
                                                                .executes(ContourCommands::asGiven)
                                                                .then(stepsWord(event))
                                                                .then(crown(event))
                                                                .then(towersWord(event))
                                                                .then(stones(event))
                                                                // A gate names the point it stands at, so it can stand
                                                                // away from the via point - and with no via point at all.
                                                                .then(gate(event))
                                                                // The via point is how a wall is sent the long way round a
                                                                // closed rim: the walk must pass it.
                                                                .then(Commands.literal("via")
                                                                        .then(Commands.argument("via",
                                                                                        BlockPosArgument.blockPos())
                                                                                .executes(ContourCommands::asGiven)
                                                                                .then(stepsWord(event))
                                                                                .then(crown(event))
                                                                                .then(towersWord(event))
                                                                                .then(stones(event))
                                                                                .then(gate(event)))))))))));
    }

    /** The gate: the point it stands at, its width, and whether its opening is arched. */
    private static LiteralArgumentBuilder<CommandSourceStack> gate(RegisterCommandsEvent event) {
        return Commands.literal("gate")
                .then(Commands.argument("gateat", BlockPosArgument.blockPos())
                        .then(Commands.argument("span", IntegerArgumentType.integer(1, 9))
                                .executes(ContourCommands::asGiven)
                                .then(stepsWord(event))
                                .then(crown(event))
                                .then(towersWord(event))
                                .then(stones(event))
                                // The arch cuts the opening's top corners: stairs, not a square hole.
                                .then(Commands.literal("arch")
                                        .executes(ContourCommands::asGiven)
                                        .then(stepsWord(event))
                                        .then(crown(event))
                                        .then(towersWord(event))
                                        .then(stones(event)))));
    }

    /**
     * The crown: a word on its own for a battlement of the wall's stone, or with {@code slabs} or {@code stairs} after it
     * for a course of those. One merlon stands on every other column, with the gap beside it left open.
     */
    private static LiteralArgumentBuilder<CommandSourceStack> crown(RegisterCommandsEvent event) {
        return Commands.literal("crown")
                .executes(ContourCommands::asGiven)
                .then(towersWord(event))
                .then(stones(event))
                .then(Commands.literal("slabs")
                        .executes(ContourCommands::asGiven)
                        .then(towersWord(event))
                        .then(stones(event)))
                .then(Commands.literal("stairs")
                        .executes(ContourCommands::asGiven)
                        .then(towersWord(event))
                        .then(stones(event)));
    }

    /**
     * The steps: a staircase up the wall's inside face on either side of the gate, two columns clear of the opening and
     * one course higher a column, so the wall walk is reached from the town.
     */
    private static LiteralArgumentBuilder<CommandSourceStack> stepsWord(RegisterCommandsEvent event) {
        return Commands.literal("steps")
                .executes(ContourCommands::asGiven)
                .then(crown(event))
                .then(towersWord(event))
                .then(stones(event));
    }

    /**
     * The towers: the wall tower on each end of the wall, one every hundred columns between them, and one either side of
     * the gate, three columns past the bottom step of its stair.
     */
    private static LiteralArgumentBuilder<CommandSourceStack> towersWord(RegisterCommandsEvent event) {
        return Commands.literal("towers")
                .executes(ContourCommands::asGiven)
                .then(names(event))
                .then(stones(event));
    }

    /**
     * The stones by a short name: {@code stone}, {@code cobbled}, {@code mossy_cobbled}, {@code bricks},
     * {@code mossy_bricks}, {@code cracked} or {@code smooth}, each the mod's own block of the mountain set.
     * <p>
     * They hang under {@code towers} and not beside the block arguments, so a word that is also a subcommand - {@code
     * gate}, {@code crown} - still reads as that subcommand. A full block id reads here too.
     */
    private static RequiredArgumentBuilder<CommandSourceStack, String> names(RegisterCommandsEvent event) {
        RequiredArgumentBuilder<CommandSourceStack, String> chain = null;
        for (int index = SHORT_ARGUMENTS.length - 1; index >= 0; index--) {
            RequiredArgumentBuilder<CommandSourceStack, String> node =
                    Commands.argument(SHORT_ARGUMENTS[index], StringArgumentType.word())
                            .suggests((context, builder) ->
                                    SharedSuggestionProvider.suggest(SHORT_STONES.keySet(), builder));
            node.executes(ContourCommands::asGiven);
            if (chain != null) node.then(chain);
            chain = node;
        }
        return chain;
    }

    /** The stones of a wall, each an optional block argument hung under the one before it. */
    private static RequiredArgumentBuilder<CommandSourceStack, BlockInput> stones(RegisterCommandsEvent event) {
        RequiredArgumentBuilder<CommandSourceStack, BlockInput> chain = null;
        for (int index = BLOCK_ARGUMENTS.length - 1; index >= 0; index--) {
            RequiredArgumentBuilder<CommandSourceStack, BlockInput> node =
                    Commands.argument(BLOCK_ARGUMENTS[index], BlockStateArgument.block(event.getBuildContext()));
            node.executes(ContourCommands::asGiven);
            if (chain != null) node.then(chain);
            chain = node;
        }
        return chain;
    }

    /** The wall at the point of the command where every argument it needs is named. */
    private static int asGiven(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockPos via = has(context, "via") ? BlockPosArgument.getBlockPos(context, "via") : null;
        int gate = has(context, "span") ? IntegerArgumentType.getInteger(context, "span") : 0;
        BlockPos gateAt = has(context, "gateat") ? BlockPosArgument.getBlockPos(context, "gateat") : null;
        return wall(context, level(context), inset(context),
                IntegerArgumentType.getInteger(context, "height"),
                IntegerArgumentType.getInteger(context, "thickness"),
                via, gate, gateAt, has(context, "arch"), has(context, "towers"));
    }

    /** Whether the command as typed went through a node of this name - a word, or an argument it takes. */
    private static boolean has(CommandContext<CommandSourceStack> context, String name) {
        return context.getNodes().stream().anyMatch(node -> node.getNode().getName().equals(name));
    }

    /** The crown the command asked for: none, stone, slabs or stairs. */
    private static Contours.Crown crownOf(CommandContext<CommandSourceStack> context) {
        if (!has(context, "crown")) return Contours.Crown.NONE;
        if (has(context, "slabs")) return Contours.Crown.SLAB;
        if (has(context, "stairs")) return Contours.Crown.STAIR;
        return Contours.Crown.BLOCK;
    }

    private static int level(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "level");
    }

    private static int inset(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "inset");
    }

    /** The wall with none of the options typed: no via point, no gate and no arch. */
    private static int wall(CommandContext<CommandSourceStack> context, int given, int inset, int height, int thickness)
            throws CommandSyntaxException {
        return wall(context, given, inset, height, thickness, null, 0, null, false, false);
    }

    /**
     * Traces the rim at the level between the two points, steps it in by the inset, and stands the wall on the ground
     * under every column of the stretch between the points, through the via point when one is given, with a gate and an
     * arch where they are asked for.
     */
    private static int wall(CommandContext<CommandSourceStack> context, int given, int inset, int height, int thickness,
                            @Nullable BlockPos via, int gate, @Nullable BlockPos gatePoint, boolean arch, boolean towers)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        if (!(source.getLevel() instanceof ServerLevel level)) {
            source.sendFailure(Component.literal("A contour is the ground's - ask this in a world."));
            return 0;
        }
        BlockPos from = BlockPosArgument.getBlockPos(context, "from");
        BlockPos to = BlockPosArgument.getBlockPos(context, "to");
        int at = given == Integer.MIN_VALUE ? Contours.made(level, from.getX(), from.getZ()) : given;

        Contours.Trace trace = Contours.trace(level, from, to, via, at, inset, thickness);
        if (trace.problem() != null) {
            source.sendFailure(Component.literal("A contour at " + at + ": " + trace.problem() + "."));
            return 0;
        }
        List<BlockState> stones = stonesOf(context);
        BlockPos gateAtPoint = gatePoint == null ? via : gatePoint;
        int gateAt = gate <= 0 || gateAtPoint == null
                ? -1 : Contours.gateAt(trace.stops(), gateAtPoint.getX(), gateAtPoint.getZ());
        Contours.Crown crown = crownOf(context);
        boolean steps = has(context, "steps") && gate > 0 && gateAt >= 0;
        Contours.Trim trim = new Contours.Trim(gate, gateAt, arch, steps, crown, Contours.stairsOf(stones),
                crown == Contours.Crown.SLAB ? Contours.slabsOf(stones) : stones);
        List<Integer> spots = towers ? Contours.towerSpots(trace.stops().size(), gateAt, gate, height, steps) : List.of();
        Predicate<BlockPos> tower = spots.isEmpty() ? null : Contours.inTowers(trace.stops(), spots, thickness);
        int stood = Contours.lay(level, trace.stops(), height, thickness, stones,
                column -> tower != null && tower.test(column), trim);
        int raised = Contours.towers(level, trace.stops(), spots);

        StringBuilder named = new StringBuilder();
        for (BlockState stone : stones) {
            String id = BuiltInRegistries.BLOCK.getKey(stone.getBlock()).toString();
            if (named.indexOf(id) >= 0) continue;
            if (named.length() > 0) named.append(", ");
            named.append(id);
        }
        String stone = named.toString();
        int rim = trace.rim();
        int ends = trace.stops().size();
        int laid = stood;
        String round = via == null ? "" : ", by the way of the via point";
        String opening = gate > 0 && gateAt >= 0
                ? ", left open in a gate " + gate + " columns wide" + (arch ? " under an arch" : "") : "";
        String climb = steps ? ", with a stair up each side of the gate" : "";
        String worn = raised > 0 ? ", " + raised + " towers worn" : "";
        String top = switch (crown) {
            case NONE -> " and a flat top";
            case BLOCK -> " under a battlement of stone";
            case SLAB -> " under a battlement of slabs";
            case STAIR -> " under a battlement of stairs";
        };
        String note = trace.note() == null ? "" : " Note: " + trace.note() + ".";
        source.sendSuccess(() -> Component.literal("A wall of " + laid + " columns of " + stone + " stands on the rim at "
                + rim + ", " + ends + " blocks of rim between the points" + round + opening + climb + worn + ", " + height
                + " courses high, "
                + thickness + " thick" + top + "." + note), true);
        return laid;
    }

    /**
     * The stones the wall is built of: up to four the caller named, or Angmar's own cobbled mountain stone - which is
     * what the curtain pieces round the town are made of - when none is named.
     * <p>
     * The stones are picked evenly as the wall is laid, one draw a block, so a wall of two stones reads as a mix and not
     * as courses. A stone named twice is drawn twice as often.
     */
    private static List<BlockState> stonesOf(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        List<BlockState> stones = new ArrayList<>(BLOCK_ARGUMENTS.length);
        for (String name : BLOCK_ARGUMENTS) {
            try {
                stones.add(BlockStateArgument.getBlock(context, name).getState());
            } catch (IllegalArgumentException notNamed) {
                // That argument is not part of this call: a wall may name one stone and no more.
            }
        }
        for (String name : SHORT_ARGUMENTS) {
            String given;
            try {
                given = StringArgumentType.getString(context, name);
            } catch (IllegalArgumentException notNamed) {
                continue;
            }
            BlockState stone = shortStone(given);
            if (stone == null) throw NOT_A_STONE.create();
            stones.add(stone);
        }
        if (stones.isEmpty()) stones.add(COBBLED_MOUNTAIN_STONE.get().defaultBlockState());
        return stones;
    }

    /** The stone a short name or a block id stands for, or null when neither knows it. A bare name is the mod's own. */
    @Nullable
    private static BlockState shortStone(String given) {
        String id = SHORT_STONES.getOrDefault(given.toLowerCase(Locale.ROOT), given);
        Identifier key = Identifier.tryParse(id.indexOf(':') >= 0 ? id : MODID + ":" + id);
        if (key == null) return null;
        return BuiltInRegistries.BLOCK.getOptional(ResourceKey.create(Registries.BLOCK, key))
                .map(block -> block.defaultBlockState()).orElse(null);
    }
}
