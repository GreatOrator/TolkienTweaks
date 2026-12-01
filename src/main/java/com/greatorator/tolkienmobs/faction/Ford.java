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
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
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
 * This is the bed's own work, and it is the same shape whatever river it is asked of. The walk is a path
 * {@code width} blocks across its crown, laid one course under the water's surface, and its edges wander with the
 * block's own coordinates so the path is a ragged ribbon five to nine blocks wide rather than a paved lane. Off each
 * edge of that path the shoal steps down: two courses lower for every two blocks out, a terrace at a time, until it
 * meets the river's own bed again - which is what makes a bar over ten blocks of water a slope a person can see and
 * climb rather than a wall. The lips of those terraces are broken: a course of stairs or a slab where the column
 * beside stands lower, so no terrace reads as the top of a cube.
 * <p>
 * The stone is a deposit and it is laid in courses: gravel, cobble and mossy cobble on top - cobble running in ribbons
 * through it, so the walk reads as the interconnected paths of a shoal - cobble and andesite beneath, andesite and
 * stone under those, and tuff at the foot. On the shoulder the river runs shallow over, the terraces give out into a
 * fan of sand, gravel and clay that thins as it spreads; the other shoulder keeps its bare rock, because that is the
 * side the water scours. Boulders stand a course proud of the fan where the hash scatters them, which is the only
 * place the shoal has anything to spare.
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
    private static final int WIDTH = 7;
    /** How many courses under the water's surface the path stands - one, so a walker wades and the river keeps its run. */
    private static final int DEPTH = 1;
    /** How far the shoal steps down past the edge of the path before it is the river's bed again. */
    private static final int SHOULDER = 12;
    /** How many courses each terrace drops, and how many blocks of run each one takes. */
    private static final int TERRACE = 2;
    /** How far past the shoulder the sediment fan spreads, thinning as it goes. */
    private static final int FAN = 6;
    /** How far the water is walked out from the middle looking for each bank, at most. */
    private static final int LONGEST = 256;
    private static final int NONE = Integer.MIN_VALUE;

    /** How far the path's edge wanders, in blocks of its own noise. */
    private static final int EDGE_SCALE = 14;
    /** How far a terrace's lip wanders out or in, in its own noise. */
    private static final int LIP_SCALE = 11;
    /** How long a ribbon of cobble runs through the walk, in its own noise. */
    private static final int RIBBON_SCALE = 6;
    private static final int EDGE_SEED = 0x51ED;
    private static final int LIP_SEED = 0x71B5;
    private static final int RIBBON_SEED = 0x3A17;
    private static final int FAN_SEED = 0x2CD3;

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
     * Raises the shoal.
     * <p>
     * Two passes, because a lip is only a lip where the column beside it stands lower and that is a fact about a
     * neighbour: the first reads the crown of every column of the footprint, the second lays them.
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
        int crown = waterTop - Math.max(1, site.depth());
        // The water's own reach across the ford, read out from the middle both ways until a column's bed stands dry.
        int low = 0;
        int high = 0;
        while (low > -LONGEST && wet(level, cx, cz, alongZ, low - 1)) low--;
        while (high < LONGEST && wet(level, cx, cz, alongZ, high + 1)) high++;
        // Which shoulder the river runs shallow over. Sediment settles where the water has lost its speed to stand
        // shallow; the deep shoulder keeps its scoured rock, which is the asymmetry a shoal has in a real channel.
        int fanSide = fanSide(level, cx, cz, alongZ, half);

        // The footprint: the walk, its shoulders, the fan past them, and the block the path's own edge may wander into.
        int wide = half + 1 + SHOULDER + FAN;
        int length = high - low + 1;
        int[] tops = new int[(2 * wide + 1) * length];
        int[] beds = new int[tops.length];
        int[] edges = new int[tops.length];
        byte[] sediment = new byte[tops.length];
        Arrays.fill(tops, NONE);
        for (int d = -wide; d <= wide; d++) {
            int row = (d + wide) * length;
            for (int step = 0; step < length; step++) {
                int x = alongZ ? cx + d : cx + low + step;
                int z = alongZ ? cz + low + step : cz + d;
                level.getChunk(x >> 4, z >> 4);
                int water = waterTopAt(level, x, z);
                if (water == NONE) continue;
                int bed = bedAt(level, x, z, water);
                int out = Math.abs(d);
                int edge = half + wander(x, z, EDGE_SCALE, EDGE_SEED);
                int top = shoal(out, edge, crown, bed, x, z);
                if (top == NONE && fan(out, edge, d, fanSide, x, z, bed, water)) {
                    top = bed + 1;
                    sediment[row + step] = 1;
                }
                if (top == NONE) continue;
                tops[row + step] = top;
                beds[row + step] = bed;
                edges[row + step] = edge;
            }
        }

        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int blocks = 0;
        int columns = 0;
        for (int d = -wide; d <= wide; d++) {
            int row = (d + wide) * length;
            for (int step = 0; step < length; step++) {
                int top = tops[row + step];
                if (top == NONE) continue;
                int bed = beds[row + step];
                int x = alongZ ? cx + d : cx + low + step;
                int z = alongZ ? cz + low + step : cz + d;
                boolean path = Math.abs(d) <= edges[row + step];
                boolean fan = sediment[row + step] != 0;
                for (int y = bed + 1; y <= top; y++) {
                    level.setBlock(at.set(x, y, z), deposit(x, y, z, top - y + 1, path, fan), 2);
                    blocks++;
                }
                columns++;
                // The lip: where the column one block further out stands a terrace lower, the top course is broken
                // into a stair or a slab, so the step down is rock that has given way rather than a cube's face.
                if (fan) continue;
                int outer = d > 0 ? d + 1 : d - 1;
                if (Math.abs(outer) > wide) continue;
                int beside = tops[(outer + wide) * length + step];
                if (beside == NONE || top - beside < 1 || top - 1 <= bed) continue;
                level.setBlock(at.set(x, top, z), lip(inward(alongZ, d), x, top, z), 2);
            }
        }
        return new Done(blocks, columns, high - low + 1);
    }

    /**
     * The crown of the shoal at one column: the walk's own course out to the edge of the path, a terrace lower for
     * every {@link #TERRACE} blocks past it, and {@link #NONE} where the terraces have run into the river's bed.
     */
    private static int shoal(int out, int edge, int crown, int bed, int x, int z) {
        if (out <= edge) {
            return crown;
        }
        int past = out - edge - 1;
        int step = Math.max(0, (past + wander(x, z, LIP_SCALE, LIP_SEED) + 1) / TERRACE);
        int shelf = crown - step * TERRACE;
        return shelf >= bed + 1 ? shelf : NONE;
    }

    /**
     * Whether the sediment fan covers a column the terraces have given out over: one course of sand and gravel over the
     * river's own bed, only on the shallow shoulder, thinning as it spreads until it is nothing.
     */
    private static boolean fan(int out, int edge, int d, int fanSide, int x, int z, int bed, int water) {
        if (d * fanSide <= 0) return false;
        int past = out - edge - 1;
        if (past < 0 || past > SHOULDER + FAN) return false;
        // A fan is laid over water, never at its surface: the river keeps its level or the ford is a weir.
        if (bed + 1 > water - 1) return false;
        double thin = past <= SHOULDER ? 1.0D : 1.0D - (past - SHOULDER) / (double) (FAN + 1);
        return chance(x, z, FAN_SEED) < thin * 0.8D;
    }

    /**
     * The stone a course of the shoal is made of, read off its own coordinates so the mix is the same the next time the
     * ford is raised. {@code under} is the course's depth below the shoal's top, one at the surface of the deposit, so
     * the layers follow the shoal's own shape rather than one level of the world.
     */
    private static BlockState deposit(int x, int y, int z, int under, boolean path, boolean sediment) {
        int pick = pick(x, y, z);
        if (sediment) {
            if (pick < 6) return Blocks.SAND.defaultBlockState();
            if (pick < 9) return Blocks.GRAVEL.defaultBlockState();
            return Blocks.CLAY.defaultBlockState();
        }
        if (under <= 1) {
            if (path) {
                // Cobble runs in ribbons through the walk rather than speckling it, so the crossing reads as the
                // interconnected paths of a shoal and a walker can see where the firm ground goes.
                int cobble = noise(x, z, RIBBON_SCALE, RIBBON_SEED) > 0.15D ? 7 : 3;
                if (pick < cobble) return Blocks.COBBLESTONE.defaultBlockState();
                if (pick < 9) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
                return Blocks.GRAVEL.defaultBlockState();
            }
            if (pick < 4) return Blocks.GRAVEL.defaultBlockState();
            if (pick < 7) return Blocks.COBBLESTONE.defaultBlockState();
            if (pick < 9) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            return Blocks.ANDESITE.defaultBlockState();
        }
        if (under <= 3) {
            if (pick < 5) return Blocks.COBBLESTONE.defaultBlockState();
            if (pick < 8) return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
            return Blocks.ANDESITE.defaultBlockState();
        }
        if (under <= 6) {
            if (pick < 4) return Blocks.ANDESITE.defaultBlockState();
            if (pick < 7) return Blocks.COBBLESTONE.defaultBlockState();
            return Blocks.STONE.defaultBlockState();
        }
        if (pick < 4) return Blocks.TUFF.defaultBlockState();
        if (pick < 7) return Blocks.ANDESITE.defaultBlockState();
        return Blocks.STONE.defaultBlockState();
    }

    /**
     * The broken course at the lip of a terrace: nine tenths stairs whose high side is the terrace above, so the step
     * faces down and out, and the rest a bottom slab that reads as a notch the water has cut.
     */
    private static BlockState lip(Direction inward, int x, int y, int z) {
        int pick = pick(x, y, z);
        if (pick < 2) {
            return Blocks.COBBLESTONE_SLAB.defaultBlockState()
                    .setValue(SlabBlock.TYPE, SlabType.BOTTOM)
                    .setValue(SlabBlock.WATERLOGGED, true);
        }
        return (pick < 6 ? Blocks.COBBLESTONE_STAIRS : Blocks.ANDESITE_STAIRS).defaultBlockState()
                .setValue(StairBlock.FACING, inward)
                .setValue(StairBlock.WATERLOGGED, true);
    }

    /** The direction of the shoal's high ground from a shoulder column: the way a terrace's lip has to face. */
    private static Direction inward(boolean alongZ, int d) {
        if (alongZ) {
            return d > 0 ? Direction.WEST : Direction.EAST;
        }
        return d > 0 ? Direction.NORTH : Direction.SOUTH;
    }

    /** Which shoulder the water stands shallowest over: +1 for the positive side of the crossing, -1 for the other. */
    private static int fanSide(ServerLevel level, int cx, int cz, boolean alongZ, int half) {
        int out = half + SHOULDER;
        int negative = 0;
        int positive = 0;
        for (int along = -4; along <= 4; along += 4) {
            negative += depth(level, cx, cz, alongZ, -out, along);
            positive += depth(level, cx, cz, alongZ, out, along);
        }
        return positive <= negative ? 1 : -1;
    }

    /** How deep the water stands at a column of the crossing's own frame, in blocks; nothing where it stands dry. */
    private static int depth(ServerLevel level, int cx, int cz, boolean alongZ, int across, int along) {
        int x = alongZ ? cx + across : cx + along;
        int z = alongZ ? cz + along : cz + across;
        level.getChunk(x >> 4, z >> 4);
        int water = waterTopAt(level, x, z);
        return water == NONE ? 0 : water - bedAt(level, x, z, water);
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

    /** How far a line of the shoal wanders at a column, in blocks: -1, 0 or 1, in long waves rather than speckle. */
    private static int wander(int x, int z, int scale, int seed) {
        return (int) Math.round(noise(x, z, scale, seed));
    }

    /** A smooth noise over the block plane, from -1 to 1. */
    private static double noise(int x, int z, int scale, int seed) {
        double across = x / (double) scale;
        double along = z / (double) scale;
        int west = (int) Math.floor(across);
        int north = (int) Math.floor(along);
        double shareX = smooth(across - west);
        double shareZ = smooth(along - north);
        double north1 = hash(west, north, seed) + (hash(west + 1, north, seed) - hash(west, north, seed)) * shareX;
        double south1 = hash(west, north + 1, seed) + (hash(west + 1, north + 1, seed) - hash(west, north + 1, seed)) * shareX;
        return 2.0D * (north1 + (south1 - north1) * shareZ) - 1.0D;
    }

    private static double smooth(double share) {
        return share * share * (3.0D - 2.0D * share);
    }

    /** A coin toss at a column, from 0 to 1. */
    private static double chance(int x, int z, int seed) {
        return hash(x, z, seed);
    }

    private static double hash(int west, int north, int seed) {
        int mixed = mix(west * 0x27D4EB2D, north * 0x165667B1, seed * 0x9E3779B1);
        return (mixed >>> 8) / (double) (1 << 24);
    }

    /** One of ten courses, read off a block's own coordinates. */
    private static int pick(int x, int y, int z) {
        return Math.floorMod(mix(x * 0x27D4EB2D, z * 0x165667B1, y * 0x9E3779B1), 10);
    }

    private static int mix(int west, int north, int seed) {
        int mixed = west ^ north ^ seed;
        mixed ^= mixed >>> 15;
        mixed *= 0x2545F491;
        mixed ^= mixed >>> 13;
        return mixed;
    }
}
