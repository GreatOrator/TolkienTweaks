package com.greatorator.tolkienmobs.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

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
 * ford is the ford it was. The crossings worth keeping are written down in {@link #SITES}, one line each, which is
 * what makes a new one a table entry rather than a new hand: {@code /tmford raise <name>} lays a written one, and
 * {@code /tmford here} lays one under the caller's feet, across the axis they are facing, so a crossing that should be
 * kept can be looked at before it is written down.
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
     * between. Anything added here is laid by {@code /tmford raise <name>} in any world, without a hand reading the
     * river again.
     */
    private static final List<Site> SITES = List.of(
            new Site("ford_1321_-1762", 1321, -1762, Direction.Axis.Z, WIDTH, DEPTH));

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
                    public int water(int x, int z) {
                        level.getChunk(x >> 4, z >> 4);
                        return waterTopAt(level, x, z);
                    }

                    @Override
                    public int bed(int x, int z) {
                        level.getChunk(x >> 4, z >> 4);
                        int water = waterTopAt(level, x, z);
                        return water == FordShape.NONE ? level.getMinY() : bedAt(level, x, z, water);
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
