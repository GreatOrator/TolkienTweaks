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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * A ford: the river's own bed raised into a bar of stone across it, so the water over the crossing stands a course
 * or two deep and a walker wades rather than swims.
 * <p>
 * A road that crosses water is already told about it - {@link Roads.Water} names the height its surface is laid at,
 * and a {@link Roads.Wet#FORD} is the case where that surface is the bed. That is a road's answer and it is the right
 * one for a road: the crossing is laid a block at a time as the road is. What it leaves is the river. The bed either
 * side of the road is as deep as the drawing made it - the crossing here is forty blocks across with ten of water
 * under it - so a strip of road lying on the bed is a shelf with a drop on both sides, not a ford a person walks.
 * <p>
 * This is the bed's own work, and it is the same shape whatever river it is asked of: a bar {@code width} blocks
 * across, its crown set so the water over it stands {@code depth} deep, with the bed eased back down to the river's
 * own over a shoulder either side, and the bar shallowing again as it meets each bank so the crossing has an edge
 * rather than a step. The stone is a mix - stone, cobble and mossy cobble, chosen by the block's own coordinates, so
 * the same world always lays the same mix and a rebuilt ford is the ford it was.
 * <p>
 * Nothing is cut: the bar only ever raises the bed, and it never reaches the water's surface, so the river keeps its
 * level and its flow and a ford in a shallow place does nothing at all. The crossings worth keeping are written down
 * in {@link #SITES}, one line each, which is what makes a new one a table entry rather than a new hand: {@code
 * /tmford raise <name>} lays a written one, and {@code /tmford here} lays one under the caller's feet, across the axis
 * they are facing, so a crossing that should be kept can be looked at before it is written down.
 */
@EventBusSubscriber(modid = MODID)
public final class Ford {
    /** How wide the bar is, bank to bank, across the crossing. */
    private static final int WIDTH = 7;
    /** How deep the water stands over the crown, in blocks. */
    private static final int DEPTH = 2;
    /** How far the bed is eased back to the river's own on either side of the bar. */
    private static final int SHOULDER = 8;
    /** How far in from each bank the bar shallows to its edge course. */
    private static final int LANDING = 6;
    /** How far the water is walked out from the middle looking for each bank, at most. */
    private static final int LONGEST = 256;
    private static final int NONE = Integer.MIN_VALUE;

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
                    + " deep, " + (water == NONE ? "no water in the middle column"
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
                + " blocks of stone, cobble and mossy cobble laid over " + done.columns() + " columns, crossing "
                + done.span() + " blocks of water " + site.depth() + " deep over the crown."
                + (written ? "" : " It is not written down: add it to the table to have every world raise it.")), true);
        return done.blocks();
    }

    /** What one ford cost: the blocks laid, the columns touched and how much water it crosses. */
    record Done(int blocks, int columns, int span) {
    }

    /**
     * Raises the bar.
     *
     * @return what it laid, or null when there is no water at the crossing's middle column
     */
    private static Done bar(ServerLevel level, Site site) {
        int cx = site.x();
        int cz = site.z();
        level.getChunk(cx >> 4, cz >> 4);
        int waterTop = waterTopAt(level, cx, cz);
        if (waterTop == NONE) return null;
        boolean alongZ = site.along() == Direction.Axis.Z;
        int half = Math.max(1, site.width() / 2);
        int barTop = waterTop - Math.max(1, site.depth());
        // The water's own reach across the ford, read out from the middle both ways until a column's bed stands dry.
        int low = 0;
        int high = 0;
        while (low > -LONGEST && wet(level, cx, cz, alongZ, low - 1)) low--;
        while (high < LONGEST && wet(level, cx, cz, alongZ, high + 1)) high++;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int blocks = 0;
        int columns = 0;
        for (int d = -half - SHOULDER; d <= half + SHOULDER; d++) {
            for (int along = low - SHOULDER; along <= high + SHOULDER; along++) {
                int x = alongZ ? cx + d : cx + along;
                int z = alongZ ? cz + along : cz + d;
                level.getChunk(x >> 4, z >> 4);
                int water = waterTopAt(level, x, z);
                if (water == NONE) continue;
                int bed = bedAt(level, x, z, water);
                int lateral = Math.abs(d);
                int target;
                if (lateral <= half) {
                    target = barTop;
                } else {
                    // The shoulder: the bar's own crown at its edge, the river's own bed where it ends, eased between.
                    int out = Math.min(lateral - half, SHOULDER);
                    target = bed + (int) Math.round((barTop - bed) * (double) (SHOULDER - out + 1) / SHOULDER);
                }
                // The landing: the bar shallows to a course just under the surface where it meets each bank, so the
                // crossing has an edge a walker can see and walk down rather than a step into the deep.
                int fromShore = Math.max(0, Math.min(along - low, high - along));
                if (fromShore < LANDING) {
                    int lip = barTop + (int) Math.round((water - 1 - barTop)
                            * (double) (LANDING - fromShore) / LANDING);
                    target = Math.max(target, lip);
                }
                // Nothing is laid at the surface: a ford is water over stone, and a bar that broke the surface would
                // be a causeway with a dry crown and the river standing off it in two pieces.
                target = Math.min(target, water - 1);
                if (target <= bed) continue;
                columns++;
                for (int y = bed + 1; y <= target; y++) {
                    level.setBlock(at.set(x, y, z), stone(x, y, z), 2);
                    blocks++;
                }
            }
        }
        return new Done(blocks, columns, high - low + 1);
    }

    /** Whether a column stands in water, {@code offset} blocks along the crossing from its middle. */
    private static boolean wet(ServerLevel level, int cx, int cz, boolean alongZ, int offset) {
        int x = alongZ ? cx : cx + offset;
        int z = alongZ ? cz + offset : cz;
        level.getChunk(x >> 4, z >> 4);
        return waterTopAt(level, x, z) != NONE;
    }

    /** The surface of the water standing in a column, or {@link #NONE} when none does. */
    private static int waterTopAt(ServerLevel level, int x, int z) {
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
        int floor = Math.max(level.getMinY(), top - 64);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int y = top; y >= floor; y--) {
            if (!level.getBlockState(at.set(x, y, z)).getFluidState().isEmpty()) return y;
        }
        return NONE;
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

    /**
     * The stone a course of the bar is made of: stone, cobble and mossy cobble, read off the block's own coordinates
     * so the mix is the same the next time the ford is raised and no two neighbours are the same stone by accident.
     */
    private static BlockState stone(int x, int y, int z) {
        int hash = x * 0x27d4eb2d ^ z * 0x165667b1 ^ y * 0x9e3779b1;
        hash ^= hash >>> 15;
        int pick = Math.floorMod(hash, 10);
        if (pick < 6) return Blocks.STONE.defaultBlockState();
        if (pick < 9) return Blocks.COBBLESTONE.defaultBlockState();
        return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    }
}
