package com.greatorator.tolkienmobs.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import com.greatorator.tolkienmobs.init.TolkienBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import javax.annotation.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.function.Predicate;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Draws a wall along the contour of the ground.
 * <p>
 * The owner's ask of 10 December 2026: the shelf the town stands on is a forced shape, so its edge is the same in every
 * world, and a wall round it wants that edge and not a straight line of runs. A line is given by two points, and the
 * ground between them is read for the level those points stand at: every column whose ground is exactly that level is
 * the shelf, the shelf's rim is the edge of that set, and the rim is stepped in by an inset, so the wall stands two
 * blocks inside the drop and not on its lip. The wall is then laid column by column along the rim between the two
 * points, each column standing on the ground under it, so the wall follows the slope the rim crosses.
 * <p>
 * It lays plain blocks and not a piece, because a rim bends and an eighteen-long run does not. The block, the height of
 * the courses and the thickness of the wall are the caller's; the shelf stopped at is the level the caller gives, or the
 * ground under the first point when no level is given. The stone defaults to the mod's own cobbled mountain stone, which
 * is what the curtain pieces round the town are made of.
 * <p>
 * One root, {@code /tmwall <from> <to> [level] [inset] [height] [thickness] [block] [block2] [block3] [block4]}, where
 * each block is any block state, up to four are mixed evenly as the wall is laid, and Angmar's own cobbled mountain stone
 * is what is laid when none is named. It answers to the same caller the other arrangement commands do: a gamemaster-level
 * operator, or a player in creative.
 * <p>
 * <b>Not seen in a world:</b> the trace is drawn and the code compiles; no wall has been stood by it yet.
 */
@EventBusSubscriber(modid = MODID)
public final class ContourCommands {
    /** Gamemaster-level operators, and anyone building in creative. */
    private static final Predicate<CommandSourceStack> MAY_ARRANGE = source -> {
        if (source.getPlayer() != null && source.getPlayer().isCreative()) return true;
        return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source);
    };

    /** How far round the two points the ground is read for the level's edge, in blocks. */
    private static final int REACH = 48;
    /** The side a wall takes when neither side of the rim is shelf all the way through: it stays one thick. */
    private static final int[] NO_SIDE = {0, 0};
    /** The block arguments, in the order the command takes them, so the wall can be built of up to four stones. */
    private static final String[] BLOCK_ARGUMENTS = {"block", "block2", "block3", "block4"};
    /** The most columns a rim may have and still be laid in one command. */
    private static final int MOST = 4096;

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
                                                                .then(Commands.argument("block", blockArgument(event))
                                                                        .executes(ContourCommands::asGiven)
                                                                        .then(Commands.argument("block2",
                                                                                        blockArgument(event))
                                                                                .executes(ContourCommands::asGiven)
                                                                                .then(Commands.argument("block3",
                                                                                                blockArgument(event))
                                                                                        .executes(ContourCommands::asGiven)
                                                                                        .then(Commands.argument("block4",
                                                                                                        blockArgument(event))
                                                                                                .executes(ContourCommands::asGiven))))))))))));
    }

    /** One block argument: any block state, properties and all. */
    private static BlockStateArgument blockArgument(RegisterCommandsEvent event) {
        return BlockStateArgument.block(event.getBuildContext());
    }

    /** The wall at the point of the command where every argument it needs is named. */
    private static int asGiven(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return wall(context, level(context), inset(context),
                IntegerArgumentType.getInteger(context, "height"),
                IntegerArgumentType.getInteger(context, "thickness"));
    }

    private static int level(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "level");
    }

    private static int inset(CommandContext<CommandSourceStack> context) {
        return IntegerArgumentType.getInteger(context, "inset");
    }

    /**
     * Finds the rim at the level between the two points, steps it in by the inset, and stands the wall on the ground
     * under every column of the stretch between the points.
     */
    private static int wall(CommandContext<CommandSourceStack> context, int given, int inset, int height, int thickness)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        if (!(source.getLevel() instanceof ServerLevel level)) {
            source.sendFailure(Component.literal("A contour is the ground's - ask this in a world."));
            return 0;
        }
        BlockPos from = BlockPosArgument.getLoadedBlockPos(context, "from");
        BlockPos to = BlockPosArgument.getLoadedBlockPos(context, "to");
        int minX = Math.min(from.getX(), to.getX()) - REACH;
        int maxX = Math.max(from.getX(), to.getX()) + REACH;
        int minZ = Math.min(from.getZ(), to.getZ()) - REACH;
        int maxZ = Math.max(from.getZ(), to.getZ()) + REACH;
        if (!level.hasChunksAt(new BlockPos(minX, from.getY(), minZ), new BlockPos(maxX, from.getY(), maxZ))) {
            source.sendFailure(Component.literal("The ground round those two points is not loaded far enough - "
                    + "walk closer first."));
            return 0;
        }

        int wide = maxX - minX + 1;
        int deep = maxZ - minZ + 1;
        int at = given == Integer.MIN_VALUE ? surface(level, from.getX(), from.getZ()) : given;

        // Every column whose ground is exactly the level is the shelf; the edge of that set is its rim.
        boolean[] shelf = new boolean[wide * deep];
        for (int x = 0; x < wide; x++) {
            for (int z = 0; z < deep; z++) {
                shelf[x * deep + z] = surface(level, minX + x, minZ + z) == at;
            }
        }
        boolean[] inner = shelf.clone();
        for (int step = 0; step < inset; step++) inner = erode(inner, wide, deep);
        boolean[] line = edge(inner, wide, deep);

        int start = nearest(line, wide, deep, from.getX() - minX, from.getZ() - minZ);
        int end = nearest(line, wide, deep, to.getX() - minX, to.getZ() - minZ);
        if (start < 0 || end < 0) {
            source.sendFailure(Component.literal("No rim at " + at + " was found within " + REACH
                    + " blocks of those points."));
            return 0;
        }
        int[] path = walk(line, wide, deep, start, end);
        if (path == null) {
            source.sendFailure(Component.literal("The two points stand on two rims at " + at
                    + " - they do not meet along one edge."));
            return 0;
        }
        if (path.length > MOST) {
            source.sendFailure(Component.literal("That rim is " + path.length
                    + " columns long - too long for one command."));
            return 0;
        }

        List<BlockState> stones = stonesOf(context);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int stood = 0;
        for (int step = 0; step < path.length; step++) {
            int cell = path[step];
            int x = minX + cell / deep;
            int z = minZ + cell % deep;
            // The inside of the rim is the way the wall thickens, read from the line's own run.
            int[] inward = inward(inner, wide, deep, path, step, thickness);
            // A cell whose two sides both leave the shelf is one column thick, so nothing is ever laid over the drop.
            int layers = inward == null ? 1 : thickness;
            if (inward == null) inward = NO_SIDE;
            for (int thick = 0; thick < layers; thick++) {
                int bx = x + inward[0] * thick;
                int bz = z + inward[1] * thick;
                if (!level.hasChunkAt(bx, bz)) break;
                int top = surface(level, bx, bz);
                for (int course = 1; course <= height; course++) {
                    cursor.set(bx, top + course, bz);
                    level.setBlock(cursor, stones.get(level.getRandom().nextInt(stones.size())), 2);
                }
                stood++;
            }
        }
        int laid = stood;
        int rim = at;
        int ends = path.length;
        StringBuilder named = new StringBuilder();
        for (BlockState stone : stones) {
            String id = BuiltInRegistries.BLOCK.getKey(stone.getBlock()).toString();
            if (named.indexOf(id) >= 0) continue;
            if (named.length() > 0) named.append(", ");
            named.append(id);
        }
        String stone = named.toString();
        source.sendSuccess(() -> Component.literal("A wall of " + laid + " columns of " + stone + " stands on the rim at "
                + rim + ", " + ends + " blocks of rim between the points, " + height + " courses high and " + thickness
                + " thick."), true);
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
        List<BlockState> stones = new ArrayList<>(4);
        for (String name : BLOCK_ARGUMENTS) {
            try {
                stones.add(BlockStateArgument.getBlock(context, name).getState());
            } catch (IllegalArgumentException notNamed) {
                // That argument is not part of this call: a wall may name one stone and no more.
            }
        }
        if (stones.isEmpty()) stones.add(TolkienBlocks.COBBLED_MOUNTAIN_STONE.get().defaultBlockState());
        return stones;
    }

    /** The ground's own top block at a column: what a wall stands on. */
    private static int surface(ServerLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
    }

    /** The set with its outermost ring taken off, once a step. */
    private static boolean[] erode(boolean[] cells, int wide, int deep) {
        boolean[] out = new boolean[cells.length];
        for (int x = 1; x < wide - 1; x++) {
            for (int z = 1; z < deep - 1; z++) {
                int cell = x * deep + z;
                if (!cells[cell]) continue;
                out[cell] = cells[(x - 1) * deep + z] && cells[(x + 1) * deep + z]
                        && cells[x * deep + z - 1] && cells[x * deep + z + 1];
            }
        }
        return out;
    }

    /** The cells of a set that have a neighbour outside it: the set's own edge. */
    private static boolean[] edge(boolean[] cells, int wide, int deep) {
        boolean[] out = new boolean[cells.length];
        for (int x = 0; x < wide; x++) {
            for (int z = 0; z < deep; z++) {
                int cell = x * deep + z;
                if (!cells[cell]) continue;
                out[cell] = x == 0 || z == 0 || x == wide - 1 || z == deep - 1
                        || !cells[(x - 1) * deep + z] || !cells[(x + 1) * deep + z]
                        || !cells[x * deep + z - 1] || !cells[x * deep + z + 1];
            }
        }
        return out;
    }

    /** The edge cell nearest a point, or -1 when the line has no cells. */
    private static int nearest(boolean[] line, int wide, int deep, int x, int z) {
        int best = -1;
        long shortest = Long.MAX_VALUE;
        for (int cx = 0; cx < wide; cx++) {
            for (int cz = 0; cz < deep; cz++) {
                int cell = cx * deep + cz;
                if (!line[cell]) continue;
                long dx = cx - x;
                long dz = cz - z;
                long away = dx * dx + dz * dz;
                if (away < shortest) {
                    shortest = away;
                    best = cell;
                }
            }
        }
        return best;
    }

    /**
     * The stretch of the line between two of its cells, worked out as the shortest walk along the line itself.
     * <p>
     * The rim is walked in its eight directions, because a rim drawn on the block grid steps diagonally as often as it
     * steps straight. Two cells of two different rims have no walk between them, and the answer is null.
     */
    private static int[] walk(boolean[] line, int wide, int deep, int start, int end) {
        int[] previous = new int[line.length];
        Arrays.fill(previous, -1);
        Deque<Integer> queue = new ArrayDeque<>();
        previous[start] = start;
        queue.add(start);
        while (!queue.isEmpty() && previous[end] == -1) {
            int cell = queue.remove();
            int x = cell / deep;
            int z = cell % deep;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int nx = x + dx;
                    int nz = z + dz;
                    if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) continue;
                    int next = nx * deep + nz;
                    if (!line[next] || previous[next] != -1) continue;
                    previous[next] = cell;
                    queue.add(next);
                }
            }
        }
        if (previous[end] == -1) return null;
        int steps = 0;
        for (int cell = end; cell != start; cell = previous[cell]) steps++;
        int[] path = new int[steps + 1];
        int cell = end;
        for (int at = steps; at >= 0; at--) {
            path[at] = cell;
            if (at > 0) cell = previous[cell];
        }
        return path;
    }

    /**
     * The way a wall thickens at one cell of the rim: the line's own run turned a quarter, taken to the side the shelf
     * lies on.
     * <p>
     * The rim is one cell wide, so looking for another rim cell beside it answered nothing and the wall thickened
     * outward, on the drop, where the owner saw it would. The inset line's own inside is what is read instead: the wall
     * thickens into a side only when every cell it would take there stands inside the line, and a cell whose two sides
     * both fail is left one column thick rather than laid out on the lip.
     */
    @Nullable
    private static int[] inward(boolean[] inside, int wide, int deep, int[] path, int step, int thickness) {
        int before = path[Math.max(0, step - 2)];
        int after = path[Math.min(path.length - 1, step + 2)];
        int runX = Integer.signum(after / deep - before / deep);
        int runZ = Integer.signum(after % deep - before % deep);
        int[] side = {runZ, -runX};
        if (side[0] == 0 && side[1] == 0) side = new int[]{1, 0};
        int x = path[step] / deep;
        int z = path[step] % deep;
        if (holdsShelf(inside, wide, deep, x, z, side[0], side[1], thickness)) return side;
        if (holdsShelf(inside, wide, deep, x, z, -side[0], -side[1], thickness)) return new int[]{-side[0], -side[1]};
        return null;
    }

    /** Whether every cell the wall would take on one side stands on the shelf, the rim's own cell included. */
    private static boolean holdsShelf(boolean[] inside, int wide, int deep, int x, int z, int stepX, int stepZ,
                                      int thickness) {
        for (int away = 0; away < thickness; away++) {
            int nx = x + stepX * away;
            int nz = z + stepZ * away;
            if (nx < 0 || nz < 0 || nx >= wide || nz >= deep) return false;
            if (!inside[nx * deep + nz]) return false;
        }
        return true;
    }
}
