package com.greatorator.tolkienmobs.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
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
 * column on its own ground either side of the slope.
 * <p>
 * Two points that stand close together have two ways round a closed rim, and the trace takes the shorter one. The
 * {@code via} point sends the wall round the other way: the walk must pass that point, so a wall is taken the length of
 * the shelf and not across a corner of it.
 * <p>
 * The trace and the laying both live in {@link Contours}, so this command and the walls every world makes from
 * {@link Contours#lines()} cannot drift apart. A wall the owner settles on here is written down as one line of
 * {@code Contours.LINES} and then stands in every world.
 * <p>
 * One root, {@code /tmwall <from> <to> [level] [inset] [height] [thickness] [via <point>] [block] [block2] [block3]
 * [block4]}: each stone is any block state, up to four are mixed evenly block by block, and the mod's cobbled mountain
 * stone is laid when none is named. It answers to the same caller the other arrangement commands do: a gamemaster-level
 * operator, or a player in creative.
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

    private ContourCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tmwall")
                .requires(MAY_ARRANGE)
                .then(Commands.argument("from", BlockPosArgument.blockPos())
                        .then(Commands.argument("to", BlockPosArgument.blockPos())
                                .executes(context -> wall(context, Integer.MIN_VALUE, 2, 4, 1, null))
                                .then(Commands.argument("level", IntegerArgumentType.integer(-64, 400))
                                        .executes(context -> wall(context, level(context), 2, 4, 1, null))
                                        .then(Commands.argument("inset", IntegerArgumentType.integer(0, 16))
                                                .executes(context -> wall(context, level(context), inset(context), 4, 1,
                                                        null))
                                                .then(Commands.argument("height", IntegerArgumentType.integer(1, 32))
                                                        .executes(context -> wall(context, level(context), inset(context),
                                                                IntegerArgumentType.getInteger(context, "height"), 1,
                                                                null))
                                                        .then(Commands.argument("thickness",
                                                                        IntegerArgumentType.integer(1, 8))
                                                                .executes(context -> asGiven(context, false))
                                                                .then(blocks(event, false))
                                                                // The via point is how a wall is sent the long way round a
                                                                // closed rim: the walk must pass it.
                                                                .then(Commands.literal("via")
                                                                        .then(Commands.argument("via",
                                                                                        BlockPosArgument.blockPos())
                                                                                .executes(context -> asGiven(context, true))
                                                                                .then(blocks(event, true)))))))))));
    }

    /** The stones of a wall, each an optional block argument hung under the one before it. */
    private static RequiredArgumentBuilder<CommandSourceStack, BlockInput> blocks(RegisterCommandsEvent event,
                                                                                boolean via) {
        RequiredArgumentBuilder<CommandSourceStack, BlockInput> chain = null;
        for (int index = BLOCK_ARGUMENTS.length - 1; index >= 0; index--) {
            RequiredArgumentBuilder<CommandSourceStack, BlockInput> node =
                    Commands.argument(BLOCK_ARGUMENTS[index], BlockStateArgument.block(event.getBuildContext()));
            node.executes(context -> asGiven(context, via));
            if (chain != null) node.then(chain);
            chain = node;
        }
        return chain;
    }

    /** The wall at the point of the command where every argument it needs is named. */
    private static int asGiven(CommandContext<CommandSourceStack> context, boolean via) throws CommandSyntaxException {
        return wall(context, level(context), inset(context),
                IntegerArgumentType.getInteger(context, "height"),
                IntegerArgumentType.getInteger(context, "thickness"),
                via ? BlockPosArgument.getLoadedBlockPos(context, "via") : null);
    }

    private static int level(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "level");
    }

    private static int inset(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "inset");
    }

    /**
     * Traces the rim at the level between the two points, steps it in by the inset, and stands the wall on the ground
     * under every column of the stretch between the points, through the via point when one is given.
     */
    private static int wall(CommandContext<CommandSourceStack> context, int given, int inset, int height, int thickness,
                            @Nullable BlockPos via) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        if (!(source.getLevel() instanceof ServerLevel level)) {
            source.sendFailure(Component.literal("A contour is the ground's - ask this in a world."));
            return 0;
        }
        BlockPos from = BlockPosArgument.getLoadedBlockPos(context, "from");
        BlockPos to = BlockPosArgument.getLoadedBlockPos(context, "to");
        int at = given == Integer.MIN_VALUE ? Contours.surface(level, from.getX(), from.getZ()) : given;

        Contours.Trace trace = Contours.trace(level, from, to, via, at, inset, thickness);
        if (trace.problem() != null) {
            source.sendFailure(Component.literal("A contour at " + at + ": " + trace.problem() + "."));
            return 0;
        }
        List<BlockState> stones = stonesOf(context);
        int stood = Contours.lay(level, trace.stops(), height, thickness, stones, column -> false);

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
        String note = trace.note() == null ? "" : " Note: " + trace.note() + ".";
        source.sendSuccess(() -> Component.literal("A wall of " + laid + " columns of " + stone + " stands on the rim at "
                + rim + ", " + ends + " blocks of rim between the points" + round + ", " + height + " courses high and "
                + thickness + " thick." + note), true);
        return laid;
    }

    /**
     * The stones the wall is built of: up to four the caller named, or Angmar's own cobbled mountain stone - which is
     * what the curtain pieces round the town are made of - when none is named.
     * <p>
     * The stones are picked evenly as the wall is laid, one draw a block, so a wall of two stones reads as a mix and not
     * as courses. A stone named twice is drawn twice as often.
     */
    private static List<BlockState> stonesOf(CommandContext<CommandSourceStack> context) {
        List<BlockState> stones = new ArrayList<>(BLOCK_ARGUMENTS.length);
        for (String name : BLOCK_ARGUMENTS) {
            try {
                stones.add(BlockStateArgument.getBlock(context, name).getState());
            } catch (IllegalArgumentException notNamed) {
                // That argument is not part of this call: a wall may name one stone and no more.
            }
        }
        if (stones.isEmpty()) stones.add(COBBLED_MOUNTAIN_STONE.get().defaultBlockState());
        return stones;
    }
}
