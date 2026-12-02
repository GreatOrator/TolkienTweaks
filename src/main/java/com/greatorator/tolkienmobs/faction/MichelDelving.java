package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.init.TolkienEntities;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/**
 * Michel Delving, raised by a hand and then settled into the ground it stands on.
 * <p>
 * The town is not a cut: it is twenty templates placed at chosen corners, turned where the site wants them turned, each
 * at its own surveyed height. So the plan is a file rather than a folder of cut pieces: {@code
 * data/tolkienmobs/structure/micheldelving/micheldelving.plots}, written by {@code tools/michel_plots.py
 * --write-plan}, one line a piece with its corner from the pin, its {@code dy} from the pin's own block and its quarter
 * turns. The dy is the survey's own work: {@code tools/michel_survey.py} reads the ground under every plot out of the
 * drawing ({@code ArdaMap.sample}, one block to the sample) and the plot table sets the block a piece stands on into
 * the ground's own top course, so the town's floors stand level with its lanes.
 * <p>
 * <strong>It raises itself when somebody comes near.</strong> A world made after this ships holds the town as soon
 * as a player walks within {@link #REACH} blocks of its site, which is the rule Bucklebury keeps: a start plans the
 * pass and lays no block until somebody is there to see it, and the note only says the town stands once its ground
 * has been settled too, so a pass cut off halfway resumes where it stopped rather than leaving the town half buried.
 * {@code /micheldelving raise} lays it there and then, {@code /micheldelving plan} reads the plan without laying a
 * block, and {@code /micheldelving drape} settles the ground round a town that already stands.
 * <p>
 * The pass is {@link Bucklebury}'s four things in the same order, with a fifth for the earthworks this site needs:
 * <ul>
 * <li>the ground, asked for a chunk at a time over the site and the ring the drape works in;</li>
 * <li>the pieces, at their plan corners, their own turns and their surveyed heights, a piece a tick;</li>
 * <li>the country cleared out of every column a piece stands in: above the piece's own top a hill standing through a
 * roof comes off, and below that top every position the piece leaves empty is the country's and goes too - a hillside
 * shelf reaching into a room, the gravel of an old bed at a cellar's height, and the ground the country left under a
 * canopy. What the piece fills stays as it was laid, and what is under its own lowest block in that column is the
 * ground it stands on, so a floor under a room keeps the block it was set into and a courtyard with no piece block in
 * it is the country's own;</li>
 * <li>the country's own trees off the site: every wood and leaf block of a column the plan does not fill is taken -
 * the oaks and cedars that stood in the lanes and courtyards and now grow through the roofs - while everything a
 * piece plants is the town's and stays;</li>
 * <li>the wood put back where the town has nothing: a chunk of the site with no cell of the plan in it is given
 * four to six oaks on the country's own ground, spaced so a grove is a grove and not one crown, and a chunk the town
 * stands in is left alone - so the town reads as a town in a wood rather than a lawn the wood was taken off;</li>
 * <li>the ring outside the site eased back to the ground at the site's own edge, cut down where it stands over it and
 * built up where it stands under it, water and trees left alone;</li>
 * <li>the mill's basin, whose water is its own lowest course and whose ground is four courses over it, and the mayor's
 * hill - the Town Hole is a 55 by 60 prism of earth whose sides stand in a wall up to 33 blocks high, so its north,
 * east and south are given a fall <em>outside</em> the box, from the crown at the box's edge to the country's ground
 * over 7, 17 and 30 columns, rounded at the corners; the west face is kept, because that is the burrow lane's cut and
 * the door is in it.</li>
 * </ul>
 * The note at {@code cuts/micheldelving/_stands.txt} is written when the last of those is done, so a world that holds
 * it holds the whole town and not a half-buried one. What is not here is the pieces' own repair - the Town Hole's nine
 * doorways that face a wall, the blockhouse's missing door - and the ground under a piece the drawing stands far over:
 * the clear takes the country off the top, it does not lift the piece.
 */
@EventBusSubscriber(modid = MODID)
public final class MichelDelving {
    private static final Logger LOGGER = LoggerFactory.getLogger(MichelDelving.class);

    /** The town's name: its pin in {@link Pins}, and the folder its templates and its plan are in. */
    public static final String NAME = "micheldelving";
    /** The plan: one line a piece, the surveyed ground worked into each dy by {@code tools/michel_plots.py}. */
    private static final String PLAN = "/data/tolkienmobs/structure/" + NAME + "/micheldelving.plots";
    /** Where the templates are in the jar: the plan names them without the folder. */
    private static final String TEMPLATES = NAME + "/";
    /** How much wall clock the pass may take from a tick, in milliseconds: the town's own budget. */
    private static final double BUDGET_MS = 5.0D;
    /** How far outside the site the drape settles the ring, in blocks. */
    private static final int DRAPE_REACH = 12;
    /**
     * How near a player has to be to the site for the town to raise itself, in blocks.
     * <p>
     * Measured from the site's box rather than from the pin, as Bucklebury's is measured from its footprint: the site
     * is 384 by 320, so a player at one corner is a long way from the other, and the pass is meant to be seen coming up
     * by whoever finds the town rather than to begin behind their back.
     */
    private static final int REACH = 192;
    /** How long after a start the world's own raise waits before it touches anything: a start is busy enough. */
    private static final int GRACE_TICKS = 200;
    /** How far outside the Town Hole's box its hill falls away, in columns, on its three open sides. */
    private static final int HILL_NORTH = 7;
    private static final int HILL_EAST = 17;
    private static final int HILL_SOUTH = 30;
    /** How far outside the new burrow's box its bank falls away, in columns, on its three flat sides. */
    private static final int BANK_NORTH = 10;
    private static final int BANK_EAST = 8;
    private static final int BANK_WEST = 8;

    /**
     * What one of the town's builds keeps: how many hobbits live in it and how many Men.
     * <p>
     * A build's household is the household its rooms are drawn for. Where the town lays a plan the hobbit village
     * also builds from, the count is that plan's own: {@code house_5}'s small burrow sleeps two and the walled
     * {@code house_4} keeps three, which is its front room and its hall. The smial is one carved room and keeps one;
     * the cottage on the south side keeps two; a Men's cottage on the east High keeps a household of two, the smithy
     * and the bakery a keeper each, and the inn its two. The halls keep nobody - the town hall, the Mathom House, the
     * market, the blockhouse and the mill are where the town's business is, not where anyone sleeps - and neither do
     * the works, the fields or the street furniture.
     * <p>
     * The counts are one number each, so a build that reads as too crowded or too empty is a line here rather than a
     * rewrite. Twenty burrows at two, the compound's three, the smial's one and the cottage's two give the town
     * forty-six hobbits; thirteen Men's cottages at two and the three shops' four give it thirty Men.
     */
    private record Roll(String piece, int hobbits, int men) {
        int total() {
            return this.hobbits + this.men;
        }
    }

    /** The town's people, by the build they live in. The halls and the works are not in it, and neither is a piece
     * that stands once only as a landmark. */
    private static final List<Roll> ROLL = List.of(
            new Roll("hole_a", 2, 0), new Roll("hole_b", 2, 0), new Roll("hole_c", 2, 0),
            new Roll("burrow", 3, 0), new Roll("smial", 1, 0), new Roll("cottage", 2, 0),
            new Roll("house_a", 0, 2), new Roll("house_b", 0, 2), new Roll("house_c", 0, 2),
            new Roll("smithy", 0, 1), new Roll("bakery", 0, 1), new Roll("inn", 0, 2));

    /** The tag every one of the town's people carries, and the piece's own index after it. */
    private static final String FOLK = "tolkienmobs:micheldelving_folk";
    /** How far from the spot it was stood on one of the town's people may wander. */
    private static final int FOLK_HOME = 24;
    /** How far apart two of a build's people stand, while the build still has rooms they have not been given. */
    private static final int FOLK_APART = 3;

    /**
     * The tag one build's people carry: its name and its place in the plan.
     * <p>
     * Not its index. The plan is rewritten often - pieces added, a whole lane turned - and an index would move a
     * build's tag to its neighbour every time, so a town dressed after a plan change would stand a second household
     * in every build past the change. The name and the corner are the build's own, so a piece that has not moved
     * keeps the people it has and one that has moved is given new ones where it now stands.
     */
    private static String tag(Piece piece) {
        return FOLK + ":" + piece.name() + ":" + piece.dx() + ":" + piece.dy() + ":" + piece.dz();
    }

    /** One build's roll, or null for a build that keeps nobody. */
    @Nullable
    private static Roll roll(String piece) {
        for (Roll entry : ROLL) {
            if (entry.piece().equals(piece)) return entry;
        }
        return null;
    }

    /**
     * A piece whose own box stands as a wall against the lawn, and the ground it is given outside it.
     * <p>
     * A cut-away build is a box of earth with a house inside, so a pass that settles only the town's ring cannot reach
     * its faces and cutting its rim inside the box only chamfers a prism. The fall is built <em>outside</em> instead:
     * the ground raised to a line from the crown at the box's edge to the country's ground at that side's own reach.
     * Each side names its reach, because the sides are not alike - the Town Hole's west face is the burrow lane's cut
     * and is left at nought, and the new burrow fronts the south lane through its own garden, so its three flat sides
     * are the north, the east and the west.
     */
    private record Fall(String piece, int north, int east, int south, int west) {}

    private static final Fall MAYORS_HILL = new Fall("town_hole", HILL_NORTH, HILL_EAST, HILL_SOUTH, 0);
    private static final Fall BURROWS_BANK = new Fall("burrow", BANK_NORTH, BANK_EAST, 0, BANK_WEST);
    /** Every piece the earthworks give a fall to, in the order the bands are built. */
    private static final List<Fall> FALLS = List.of(MAYORS_HILL, BURROWS_BANK);
    /** How many columns of the hill's skirt one unit of work takes. */
    private static final int HILL_PER_UNIT = 400;
    /** How many columns of the site or the ring one unit of work takes. */
    private static final int COLUMNS_PER_UNIT = 1000;
    /** The note beside the cut: what plan, at what pin, in what version, so a world knows the town is done. */
    private static final String MARKER = "_stands.txt";
    /**
     * The pass's own place, written beside the cut every tick and forgotten when the town is done.
     * <p>
     * A raise is not one tick's work - four hundred pieces and a hundred and twenty thousand columns - and this used
     * to be kept only in {@link #standing}, so closing the world midway lost it: the next start laid the town from
     * its first piece again and the ground stages behind it. The record is the counters themselves, so what a resumed
     * pass does is what the pass would have done had it never stopped, and it is only read when it names this pin, this
     * plan and this pass - a raise over different ground is a different town.
     */
    private static final String RESUME = "_raise.txt";
    /**
     * The version of this pass, as a number a hand bumps when it changes.
     * <p>
     * The note's fingerprint answers for the plan; this answers for the code that lays the pieces and settles the
     * ground round them. Three sweeps the pieces' own hollows, which two did not: two cleared only what stood over a
     * piece and left the country the piece had swallowed. Four lays a turned piece inside its own footprint, which
     * three did not: three gave vanilla the plan's corner as the point a turned piece turns about, so every block of a
     * quarter-turned piece landed behind that corner and the box clipped the piece to the one column on it. Five keeps
     * the town's own timber: four read a post set on a stair or a beam lying level as a trunk standing on nothing and
     * pulled the frames out of the roofs a block at a time, which left the mill 273 of its 508 oak logs short and the
     * town hall 72, so five asks the shape whether a cell is the town's before it takes a block - and a town four laid
     * has to be laid again to have its timber back, which is the one thing four's note, standing as it does, will not
     * let a raise do. Six slopes the mayor's hill: five cut its rim inside the box, which is a chamfer on a prism and
     * still reads as a box, so six builds the hill's fall away outside the box on its three open sides instead, and
     * leaves the box's own wall buried under it (and it is the first pass that can reach that stage at all: the drape used
     * to answer four when it finished instead of five, so the earthworks were never entered and no town could be noted
     * at six). Seven carries the pieces' own water: six laid the byre's trough and spout above its garden and every
     * block the pieces had picked up wet from the world they were cut out of, so seven is the first pass that lays them
     * dry, and a town six laid keeps what six put down until it is laid again. Eight levels the two pieces the
     * cut took off a slope - the byre's garden was a bank ten courses down to its pond and the trading hall's front a
     * stair down to a lane below its own doors - so both yards lay a pit in the lawn; nine carried the byre's garden up
     * with its ground rather than filling over it, and ten gives both their own files back and seats each by its own
     * lowest course, because the bank and the stair are the pieces: eight and nine moved the town's ground up to the
     * doors, so what the pieces carry under them was buried and read as a pit, and ten stands the byre's garden rising
     * from the lane to its door and the hall's front stair climbing to its own. Eleven gives the town its own burrows:
     * the holes on the Cross and the low lane are the plan drawn for Michel Delving, laid three times in three
     * timbers, and the walled burrow of 26 by 32 stands on the south lane - so the row is the town's houses rather
     * than the tool's nine-by-nine stand-ins, and a town ten laid has to be laid again to have them. A note
     * older than this one is a town this pass cannot vouch for, so {@link #begin} lays it again - the pieces are the
     * plan's, and laying one twice is the same piece - and then settles its ground. Fourteen stands the town's own
     * people: every build the roll names gets the household its rooms are drawn for, hobbits where they live and Men
     * in the quarter east of the market, and a raise, a drape or a resumed pass counts the ones already standing by
     * the build's own tag before it stands any, so a town dressed twice has the same crowd rather than two of it.
     * Fifteen sets the byre and the chandler a course lower than fourteen stood them: both boxes read a course
     * proud of the lane they open onto, so the byre sinks its whole garden with it and the chandler follows
     * twelve's turn with a second course down.
     */
    private static final int PLAN_VERSION = 15;
    /** What a column with no piece in it reads as. */
    private static final int NONE = Integer.MIN_VALUE;

    /** The plan, read once from the jar: it does not change in a session. */
    private static Plan plan;
    /** The town being raised, or null when there is nothing in hand. */
    @Nullable
    private static Standing standing;
    /** Whether the pass has already said it cannot write its place, so a failed write is said once. */
    private static boolean warnedResume;

    private MichelDelving() {
    }

    /** One piece of the plan: the template, the block of the pin its own corner goes on, and its turn. */
    record Piece(String name, int dx, int dy, int dz, Rotation turn) {
    }

    /**
     * The plan as the assembly lays it: the site's box round the pin, every piece in the order the pass lays them, and
     * the fingerprint that says whether the plan has changed since a world laid it.
     */
    record Plan(int siteX, int siteZ, int wide, int deep, List<Piece> pieces, String fingerprint) {
    }

    /** One block of a template, at its own cell. */
    private record Cell(String name, int x, int y, int z) {
    }

    /**
     * How far a pass in hand has got, as the file beside the cut writes it.
     * <p>
     * Every stage of the pass is a count of work already done - a piece laid, a column cleared, a band of the ring
     * draped, a hill column built - so the record is those counts and nothing has to be worked out from the ground.
     * Resuming at the numbers a world stopped at therefore does the blocks the pass would have done had it never
     * stopped, and laying a piece or settling a column twice is the same piece and the same column.
     */
    private record Progress(int stage, int piece, int column, int treeColumn, int trees, int grid,
                            int hillColumn, int hillColumns, boolean worked, int cleared, int draped,
                            int basin, int hill, int ticks) {
        /** A pass that has done nothing yet, begun at a stage. */
        static Progress at(int stage) {
            return new Progress(stage, 0, 0, 0, 0, 0, 0, 0, false, 0, 0, 0, 0, 0);
        }

        /** The counters as one line, in the order this constructor takes them. */
        String text() {
            return stage + " " + piece + " " + column + " " + treeColumn + " " + trees + " " + grid + " "
                    + hillColumn + " " + hillColumns + " " + (worked ? 1 : 0) + " " + cleared + " "
                    + draped + " " + basin + " " + hill + " " + ticks;
        }

        /** The counters back out of a line, or null when the line is not one of these. */
        @Nullable
        static Progress of(String[] fields) {
            if (fields.length < 14) return null;
            try {
                return new Progress(Integer.parseInt(fields[0]), Integer.parseInt(fields[1]),
                        Integer.parseInt(fields[2]), Integer.parseInt(fields[3]), Integer.parseInt(fields[4]),
                        Integer.parseInt(fields[5]), Integer.parseInt(fields[6]), Integer.parseInt(fields[7]),
                        Integer.parseInt(fields[8]) != 0, Integer.parseInt(fields[9]),
                        Integer.parseInt(fields[10]), Integer.parseInt(fields[11]),
                        Integer.parseInt(fields[12]), Integer.parseInt(fields[13]));
            } catch (NumberFormatException unreadable) {
                return null;
            }
        }
    }

    /**
     * Reads the plan, once.
     * <p>
     * The first line is the site's own box from the pin, so the ground the pass works is the plan's and not a
     * constant; every other line is a piece. Comments and blank lines are the file's own, which is what makes it a
     * plan a person can read rather than a table only the tool can.
     */
    private static Plan plan() throws IOException {
        if (plan != null) return plan;
        try (InputStream in = MichelDelving.class.getResourceAsStream(PLAN)) {
            if (in == null) throw new IOException("no plan at " + PLAN);
            List<String> lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .lines().toList();
            int[] site = null;
            List<Piece> pieces = new ArrayList<>();
            CRC32 crc = new CRC32();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                crc.update(trimmed.getBytes(StandardCharsets.UTF_8));
                String[] fields = trimmed.split("\\s+");
                if ("site".equals(fields[0]) && fields.length >= 5) {
                    site = new int[]{Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                            Integer.parseInt(fields[3]), Integer.parseInt(fields[4])};
                    continue;
                }
                if (fields.length < 5) continue;
                pieces.add(new Piece(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                        Integer.parseInt(fields[3]), turn(Integer.parseInt(fields[4]))));
            }
            if (site == null) throw new IOException("the plan has no site line");
            if (pieces.isEmpty()) throw new IOException("the plan has no pieces");
            plan = new Plan(site[0], site[1], site[2], site[3], List.copyOf(pieces),
                    pieces.size() + "-" + Long.toHexString(crc.getValue()));
            return plan;
        }
    }

    /** A quarter turn as the plan writes it: degrees clockwise seen from above. */
    private static Rotation turn(int degrees) {
        return switch (degrees) {
            case 90 -> Rotation.CLOCKWISE_90;
            case 180 -> Rotation.CLOCKWISE_180;
            case 270 -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    /**
     * Lays one piece at its plan corner, in its plan turn.
     * <p>
     * The chunks are made first, as a cut's are: a chunk that is not loaded cannot take blocks. The box is clipped to
     * the sky it stands under rather than trusted to fit it, so a block written above the ceiling is dropped with the
     * rest of its piece's top instead of being asked for. Flags 2|16 tell the clients and do not run the shape updates:
     * a town is a build and not a circuit, and every shape update asks the level for the neighbour it stands against.
     */
    private static void lay(ServerLevel level, Piece piece, BlockPos pin) throws IOException {
        Identifier id = Identifier.fromNamespaceAndPath(MODID, TEMPLATES + piece.name());
        StructureTemplate template = level.getStructureManager().get(id).orElse(null);
        if (template == null) throw new IOException("no template at " + id);
        Vec3i size = template.getSize();
        if (size.getX() <= 0 || size.getY() <= 0 || size.getZ() <= 0) return;
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90
                || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        BlockPos at = pin.offset(piece.dx(), piece.dy(), piece.dz());
        for (int dx = 0; dx < wide; dx += 16) {
            for (int dz = 0; dz < deep; dz += 16) {
                level.getChunk((at.getX() + dx) >> 4, (at.getZ() + dz) >> 4);
            }
        }
        if (at.getY() >= level.getMaxY()) return;
        // Vanilla turns a template about its own zero corner, so a quarter turn reaches back past the block it is
        // placed at - CLOCKWISE_90 puts the cell at (x, z) on (-z, x) - and the box below, which is the turned
        // footprint the plan names, keeps only the column standing on that block. The corner the piece turns about is
        // therefore moved back by the depth the turn carries across, which is the same reading {@link #shape} takes of
        // a cell: the piece lands inside its footprint, and the clear then reads the town that was actually laid.
        BlockPos origin = switch (piece.turn()) {
            case CLOCKWISE_90 -> at.offset(size.getZ() - 1, 0, 0);
            case CLOCKWISE_180 -> at.offset(size.getX() - 1, 0, size.getZ() - 1);
            case COUNTERCLOCKWISE_90 -> at.offset(0, 0, size.getX() - 1);
            default -> at;
        };
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(piece.turn());
        settings.setBoundingBox(new BoundingBox(at.getX(), Math.max(at.getY(), level.getMinY()), at.getZ(),
                at.getX() + wide - 1, Math.min(at.getY() + size.getY() - 1, level.getMaxY() - 1),
                at.getZ() + deep - 1));
        template.placeInWorld(level, origin, origin, settings, level.getRandom(), 2 | 16);
    }

    /** Every block of a piece's file, palette and cell, as the file wrote them. */
    private static List<Cell> cells(CompoundTag raw) {
        List<Cell> out = new ArrayList<>();
        ListTag palettes = raw.getList("palettes").orElseGet(ListTag::new);
        if (palettes.size() > 0) {
            for (int i = 0; i < palettes.size(); i++) {
                CompoundTag palette = palettes.getCompoundOrEmpty(i);
                out.addAll(cells(palette.getList("palette").orElseGet(ListTag::new),
                        palette.getList("blocks").orElseGet(ListTag::new)));
            }
        } else {
            out.addAll(cells(raw.getList("palette").orElseGet(ListTag::new),
                    raw.getList("blocks").orElseGet(ListTag::new)));
        }
        return out;
    }

    private static List<Cell> cells(ListTag palette, ListTag blocks) {
        String[] names = new String[palette.size()];
        for (int i = 0; i < palette.size(); i++) {
            names[i] = palette.getCompoundOrEmpty(i).getStringOr("Name", "");
        }
        List<Cell> out = new ArrayList<>(blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag block = blocks.getCompoundOrEmpty(i);
            int state = block.getIntOr("state", 0);
            if (state < 0 || state >= names.length) continue;
            String name = names[state];
            if (name.endsWith(":air") || name.endsWith("cave_air") || name.endsWith("void_air")) continue;
            ListTag pos = block.getList("pos").orElseGet(ListTag::new);
            if (pos.size() < 3) continue;
            out.add(new Cell(name, pos.getIntOr(0, 0), pos.getIntOr(1, 0), pos.getIntOr(2, 0)));
        }
        return out;
    }

    /** One file of the town as the NBT it was written as, read once a session. */
    private static final Map<String, CompoundTag> RAW = new HashMap<>();

    /**
     * One piece's file, by the name the plan gives it.
     * <p>
     * The plan writes a piece the way a template is named - {@code road_5} - because that is the name the structure
     * manager resolves, and it adds the extension itself. The files on disk, in the jar and in a world's own cut
     * folder, carry it, so the extension is put back before the file is opened: without it every piece is a file that
     * is not there, and a town whose pieces are all down dies at its first clear with {@code no road_5 in the
     * micheldelving cut}. The cache is by the plan's name, so the two spellings cannot be read twice.
     */
    private static CompoundTag raw(ServerLevel level, String piece) throws IOException {
        CompoundTag cached = RAW.get(piece);
        if (cached != null) return cached;
        CompoundTag read = CutCommands.raw(level, NAME, piece.endsWith(".nbt") ? piece : piece + ".nbt");
        RAW.put(piece, read);
        return read;
    }

    /** A template's own size, read from its file. */
    private static Vec3i size(CompoundTag raw) {
        ListTag size = raw.getList("size").orElseGet(ListTag::new);
        return new Vec3i(Math.max(1, size.getIntOr(0, 0)), Math.max(1, size.getIntOr(1, 0)),
                Math.max(1, size.getIntOr(2, 0)));
    }

    /**
     * The town's own shape over the site: the top of every column it fills, and which cells it fills.
     * <p>
     * Built from the plan and the files rather than from the world, so it says what the town <em>is</em> wherever it
     * has been laid. The turning is the plan's own: a cell at (x, z) lands as vanilla's rotation puts it, which is the
     * rule the laying reads too. A column's bottom is its own lowest filled cell: the pieces carry no air, so the span
     * between that cell and the column's top is the hollow the clear takes the country out of, and the ground under the
     * lowest cell is left standing because that is what the piece stands on.
     */
    private static CutCommands.Shape shape(ServerLevel level, Plan read, int lowY) throws IOException {
        int wide = read.wide();
        int deep = read.deep();
        int tall = 1;
        for (Piece piece : read.pieces()) {
            tall = Math.max(tall, piece.dy() + size(raw(level, piece.name())).getY() - lowY);
        }
        int[] top = new int[wide * deep];
        int[] bottom = new int[wide * deep];
        int[] foot = new int[wide * deep];
        Arrays.fill(top, NONE);
        Arrays.fill(bottom, Integer.MAX_VALUE);
        Arrays.fill(foot, NONE);
        long[] solid = new long[(wide * deep * tall + 63) >> 6];
        for (Piece piece : read.pieces()) {
            CompoundTag file = raw(level, piece.name());
            Vec3i size = size(file);
            int sx = size.getX();
            int sz = size.getZ();
            for (Cell cell : cells(file)) {
                int rx = cell.x();
                int rz = cell.z();
                switch (piece.turn()) {
                    case CLOCKWISE_90 -> {
                        rx = sz - 1 - cell.z();
                        rz = cell.x();
                    }
                    case CLOCKWISE_180 -> {
                        rx = sx - 1 - cell.x();
                        rz = sz - 1 - cell.z();
                    }
                    case COUNTERCLOCKWISE_90 -> {
                        rx = cell.z();
                        rz = sx - 1 - cell.x();
                    }
                    default -> {
                    }
                }
                int x = piece.dx() + rx - read.siteX();
                int z = piece.dz() + rz - read.siteZ();
                int y = piece.dy() + cell.y() - lowY;
                if (x < 0 || x >= wide || z < 0 || z >= deep || y < 0 || y >= tall) continue;
                int column = z * wide + x;
                if (y > top[column]) top[column] = y;
                if (y < bottom[column]) bottom[column] = y;
                if (!tree(cell.name()) && y > foot[column]) foot[column] = y;
                int at = column * tall + y;
                solid[at >> 6] |= 1L << (at & 63);
            }
        }
        for (int i = 0; i < top.length; i++) {
            if (bottom[i] == Integer.MAX_VALUE) bottom[i] = top[i];
        }
        return new CutCommands.Shape(wide, deep, tall, 0, top, bottom, foot, solid);
    }

    /** Whether a name is wood rather than ground: the same reading the cut's clear and the drape use. */
    private static boolean tree(String name) {
        return name.endsWith("_leaves") || name.contains("leaves_") || name.endsWith("_log")
                || name.contains("log_") || name.contains("_wood") || name.contains("wood_")
                || name.contains("_stem") || name.contains("_hyphae");
    }

    private static boolean tree(BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) return true;
        return tree(net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(state.getBlock()).toString());
    }

    /**
     * Sweeps the country's own trees out of a run of the site's columns.
     * <p>
     * The test is the shape, cell by cell: anything the plan fills is the town's - a hedge's leaves, a courtyard tree, a
     * hall's own timber - and only wood and leaf in the columns and heights the town leaves empty is the country's and
     * comes off. Both are taken because a crown left hanging over a cut trunk is the same tree, and waiting for the
     * leaves to find their own way down is the wrong clock. The sweep starts at the sky rather than the heightmap, as
     * the clear does, so a tree taller than the town is still read to its own top.
     *
     * @return how many blocks were taken
     */
    private static int sweepTrees(ServerLevel level, BlockPos planted, CutCommands.Box box,
                                  CutCommands.Shape shape, int first, int upto) {
        int wide = shape.wide();
        int last = Math.min(upto, wide * shape.deep());
        int taken = 0;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int index = Math.max(0, first); index < last; index++) {
            int x = box.lowX() + index % wide;
            int z = box.lowZ() + index / wide;
            level.getChunk(x >> 4, z >> 4);
            int surface = Math.max(level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), box.highY() + 16);
            for (int y = surface; y > planted.getY(); y--) {
                at.set(x, y, z);
                if (!tree(level.getBlockState(at))) continue;
                int course = y - planted.getY();
                if (course < shape.tall() && shape.solid(index, course)) continue;
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                taken++;
            }
        }
        return taken;
    }

    /** Whether this world has settled the town: the note names this pin, this plan and this pass. */
    public static boolean complete(ServerLevel level) {
        BlockPos pin = Pins.at(level, NAME);
        if (pin == null) return false;
        try {
            return complete(level, pin, plan());
        } catch (IOException unreadable) {
            return false;
        }
    }

    private static boolean complete(ServerLevel level, BlockPos pin, Plan read) {
        Note held = noteAt(level);
        return held != null && holds(held, level, pin, read) && held.version() == PLAN_VERSION;
    }

    /**
     * What a world wrote when it last settled the town: where, which plan, and by which pass.
     * <p>
     * The pass is read apart from the plan because the two say different things. A note whose fingerprint is this
     * plan's but whose pass is older is not a town this pass can call standing: its pieces are an older pass's work,
     * and a pass can put down pieces it cannot vouch for - three laid every quarter-turned piece as a single column on
     * the plan's corner - so a raise lays them again before it settles the ground.
     */
    private record Note(String dimension, int x, int y, int z, String fingerprint, int version) {
    }

    /** The note this world wrote, or null when it has none this pass cannot read. */
    @Nullable
    private static Note noteAt(ServerLevel level) {
        Path marker = marker(level);
        if (!Files.isRegularFile(marker)) return null;
        try {
            String[] fields = Files.readString(marker).trim().split("\\s+");
            if (fields.length < 6) return null;
            return new Note(fields[0], Integer.parseInt(fields[1]), Integer.parseInt(fields[2]),
                    Integer.parseInt(fields[3]), fields[4], Integer.parseInt(fields[5]));
        } catch (IOException | NumberFormatException unreadable) {
            return null;
        }
    }

    /** Whether a note is this pin's and this plan's, whatever pass wrote it. */
    private static boolean holds(Note held, ServerLevel level, BlockPos pin, Plan read) {
        return held.dimension().equals(level.dimension().identifier().toString())
                && held.x() == pin.getX()
                && held.y() == pin.getY()
                && held.z() == pin.getZ()
                && held.fingerprint().equals(read.fingerprint());
    }

    /** Whether a pass older than this one laid this town, so its pieces are down and its ground is not settled. */
    private static boolean older(ServerLevel level, BlockPos pin, Plan read) {
        Note held = noteAt(level);
        return held != null && holds(held, level, pin, read) && held.version() < PLAN_VERSION;
    }

    /** How a phrase says whether this world's town stands, was laid by an older pass, or was never raised. */
    private static String state(ServerLevel level, BlockPos pin, Plan read) {
        Note held = noteAt(level);
        if (held == null || !holds(held, level, pin, read)) return "not raised";
        if (held.version() == PLAN_VERSION) return "standing";
        return "laid by pass " + held.version() + ", so this pass lays it again";
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(NAME)
                .requires(source -> Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(source))
                .then(Commands.literal("raise").executes(MichelDelving::raiseNow))
                .then(Commands.literal("drape").executes(MichelDelving::drapeNow))
                .then(Commands.literal("plan").executes(MichelDelving::planNow)));
    }

    /** Lays the town and settles its ground now, wherever the players are, at the same budget a tick. */
    private static int raiseNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        Standing work = begin(source.getServer(), false);
        if (work == null) {
            source.sendFailure(Component.literal("Michel Delving already stands here, or its plan could not be"
                    + " read."));
            return 0;
        }
        work.found = true;
        int pieces = work.plan.pieces().size();
        source.sendSuccess(() -> Component.literal("Raising Michel Delving: " + pieces + " pieces on the surveyed"
                + " ground, then the country off them and out of their hollows, the ring dressed, the mill's and the"
                + " Town Hole's ground settled and the town's own folk stood - at most " + BUDGET_MS + " ms a tick."),
                true);
        return pieces;
    }

    /**
     * Settles the ground round a town that already stands, and lays nothing of the town.
     * <p>
     * A town laid by an older pass is dressed too, and that is the case this command is most useful for: its pieces are
     * down and its note says an older pass wrote them, so the ground stages run over it - the hollows cleared, the ring
     * settled, the basin and the hill built - and the note is written again by this pass.
     * <p>
     * A raise the world has only planned gives way to it: every start now queues the town's raise, and a start is
     * exactly when a town laid by an older pass is dressed, so a queued raise that has laid no block is dropped rather
     * than stood in the way of the command that was asked for. The same rule Bucklebury's drape keeps, and for the same
     * reason. A pass already at work - a hand's raise, or a resume from the world's own record - is not interrupted.
     */
    private static int drapeNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        if (standing != null && standing.began) {
            source.sendFailure(Component.literal("Michel Delving is already being worked - wait for it to finish."));
            return 0;
        }
        Plan read;
        try {
            read = plan();
        } catch (IOException unreadable) {
            source.sendFailure(Component.literal("The plan could not be read, so there is nothing to drape."));
            return 0;
        }
        ServerLevel level = source.getLevel();
        BlockPos pin = Pins.at(level, NAME);
        boolean standingAlready = pin != null && complete(level, pin, read);
        boolean olderPass = pin != null && older(level, pin, read);
        // A town whose pieces are down but whose note names an older plan is the shape an interrupted raise leaves:
        // the note is only written when a pass finishes, so it cannot say what is on the ground, and the ground cannot
        // either - the town's own floors are ground by then. The pieces are read instead, which is what makes a
        // raise that was cut off finishable by draping rather than by laying four hundred pieces over themselves.
        boolean onTheGround = pin != null && !standingAlready && !olderPass && piecesDown(level, pin, read);
        if (pin == null || !(standingAlready || olderPass || onTheGround)) {
            source.sendFailure(Component.literal("Michel Delving is not standing here: /micheldelving raise first."));
            return 0;
        }
        // The queue gives way only now that the command is known to have something to do: a drape refused above
        // leaves the world's own raise where it was. Nothing of the town is on the ground yet, so nothing is lost,
        // and the record the raise wrote is below the ring, which begin() throws away in any case.
        standing = null;
        Standing dressed = begin(source.getServer(), true);
        if (dressed == null) {
            source.sendFailure(Component.literal("The plan could not be read, so there is nothing to drape."));
            return 0;
        }
        dressed.found = true;
        source.sendSuccess(() -> Component.literal(olderPass
                ? "Settling Michel Delving's ground, laid by an older pass: the country out of its hollows, the ring, the"
                + " mill's basin and the falls the pieces are given, and its own folk stood - no block of the town laid."
                : onTheGround
                        ? "Settling Michel Delving's ground on the pieces that are down, the note naming an older plan:"
                        + " the ring, the mill's basin and the falls the pieces are given, and its own folk stood - no block"
                        + " of the town laid."
                        : "Dressing Michel Delving again: the ring, the mill's basin and the falls the pieces are given, and"
                        + " its own folk stood - no block of the town laid."), true);
        return 1;
    }

    /** Says what the plan holds, and whether the note says it stands, without laying a block. */
    private static int planNow(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        try {
            Plan read = plan();
            BlockPos pin = Pins.at(source.getLevel(), NAME);
            String where = pin == null ? "no pin" : pin.toShortString();
            source.sendSuccess(() -> Component.literal("Michel Delving: " + read.pieces().size() + " pieces over "
                    + read.wide() + " by " + read.deep() + " from " + where + ", plan " + read.fingerprint()
                    + ", pass " + PLAN_VERSION + " - " + (pin == null ? "not raised" : state(source.getLevel(), pin, read))),
                    false);
            return read.pieces().size();
        } catch (IOException unreadable) {
            source.sendFailure(Component.literal("The plan could not be read: " + unreadable.getMessage()));
            return 0;
        }
    }

    /**
     * Begins the pass if there is one to begin.
     *
     * @param groundOnly true for the ground stages alone, over a town the note says already stands
     * @return the pass in hand, or null when there is nothing to do
     */
    @Nullable
    private static Standing begin(MinecraftServer server, boolean groundOnly) {
        if (standing != null) return standing;
        ServerLevel level = server.getLevel(TolkienDimensions.ARDA);
        if (level == null) return null;
        BlockPos pin = Pins.at(level, NAME);
        if (pin == null) {
            LOGGER.warn("Michel Delving: no pin, so there is no ground to raise the town on");
            return null;
        }
        Plan read;
        try {
            read = plan();
        } catch (IOException unreadable) {
            LOGGER.warn("Michel Delving: {} - nothing is raised", unreadable.getMessage());
            return null;
        }
        if (!groundOnly && complete(level, pin, read)) return null;
        // A town an older pass laid is laid again, not merely dressed: a pass can put down pieces it cannot vouch for -
        // four found that every piece a quarter turn off the plan's own frame was clipped to the column on its corner -
        // so the only pass that can call a town standing is one that laid it. Laying a piece twice is the same piece.
        int from = groundOnly ? 4 : 0;
        Progress saved = progressAt(level, pin, read);
        if (saved != null && groundOnly && saved.stage() < 4) {
            // A drape settles ground and lays nothing, so a raise's record below the ring is not a drape's to keep: the
            // pass begins at the ring and the record is written over. It is thrown away rather than kept for the
            // spread, because a record the pass does not stand in is not something to announce as a resumed pass.
            saved = null;
        }
        standing = new Standing(read, pin, saved == null ? Progress.at(from) : saved);
        standing.resumed = saved != null;
        // A record past the ground stage is a pass that laid pieces in an earlier session, so it counts as begun: a
        // drape gives way to it rather than taking over a town that is half laid.
        standing.began = saved != null && saved.stage() > 0;
        write(level, standing);
        standing.written = standing.stage;
        if (standing.resumed) {
            LOGGER.info("Michel Delving: picking the pass up at stage {} - {} pieces, {} columns cleared, {} trees"
                            + " taken, {} blocks draped, {} hill columns of {}, in {} ticks so far",
                    standing.stage, read.pieces().size(), standing.column, standing.trees, standing.draped,
                    standing.hillColumn, standing.hillColumns, standing.ticks);
        } else {
            LOGGER.info("Michel Delving: {} pieces on the surveyed ground are to be {} at {}", read.pieces().size(),
                    groundOnly ? "settled" : "laid, cleared and dressed", pin.toShortString());
        }
        return standing;
    }

    /**
     * Plans the town's raise at a start, if this world does not already hold it.
     * <p>
     * Bucklebury's rule in this town's numbers: a world made after this ships holds Michel Delving as soon as a player
     * walks within {@link #REACH} of its site. Nothing is laid at the start itself - the pass is planned and then waits -
     * so a start is not spent generating six hundred chunks for a town nobody is looking at, and the note is not written
     * until the ground is settled with the pieces.
     *
     * @return the town being raised, or null when it already stands or its plan cannot be read
     */
    @Nullable
    private static Standing autospawn(MinecraftServer server) {
        Standing work = begin(server, false);
        if (work != null) {
            LOGGER.info("Michel Delving: {} pieces of the town are to be raised at {}, when somebody is within {}"
                    + " blocks of it", work.plan.pieces().size(), work.pin.toShortString(), REACH);
        }
        return work;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        standing = null;
        autospawn(event.getServer());
    }

    /** Whether anybody is near enough to the site, measured from its box rather than from its pin. */
    private static boolean watched(ServerLevel level, Standing work) {
        for (ServerPlayer player : level.players()) {
            BlockPos at = player.blockPosition();
            int dx = Math.max(0, Math.max(work.lowX - at.getX(), at.getX() - work.highX));
            int dz = Math.max(0, Math.max(work.lowZ - at.getZ(), at.getZ() - work.highZ));
            if (Math.hypot(dx, dz) <= REACH) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        Standing work = standing;
        if (work == null) return;
        ServerLevel level = event.getServer().getLevel(TolkienDimensions.ARDA);
        if (level == null) return;
        if (!work.found) {
            // A hand's ask is taken at once; the world's own waits for the start to settle and for somebody to be
            // near enough to see the town come up.
            if (event.getServer().getTickCount() < GRACE_TICKS) return;
            if (!watched(level, work)) return;
            work.found = true;
            LOGGER.info("Michel Delving: raising the town now - {} pieces on the surveyed ground from {}",
                    work.plan.pieces().size(), work.pin.toShortString());
        }
        // From here the pass has the ground in hand, so a drape asked for now is refused rather than put in its place.
        work.began = true;
        long started = System.nanoTime();
        try {
            boolean done = false;
            while (!done) {
                done = work.step(level);
                if (elapsedMs(started) >= BUDGET_MS) break;
            }
            work.ticks++;
            // The place is written when the pass changes stage, not every tick: a stage's own counters restart at the
            // block it began on, so a world closed midway through one redoes that stage from its start and nothing
            // before it. The write is what makes the stage it entered the one a reload picks up.
            if (!done) {
                if (work.stage != work.written) {
                    write(level, work);
                    work.written = work.stage;
                }
                return;
            }
            standing = null;
            // The note first: it is what says the town stands, and the place is only forgotten once that is written -
            // a world whose note could not be written keeps the pass's place, so the next raise has somewhere to resume.
            note(level, work.pin, work.plan);
            forget(level);
            LOGGER.info("Michel Delving: the town stands at {} - {} pieces laid, {} columns cleared, {} blocks of"
                            + " the country's trees taken out, {} blocks of ground moved in the ring, {} in the mill's"
                            + " basin and {} on the falls the pieces are given, {} of its folk standing and {} of an"
                            + " older plan's taken up, {} trees planted in its empty chunks, in {} ticks ({} s)",
                    work.pin.toShortString(), work.plan.pieces().size(), work.cleared, work.trees,
                    work.draped, work.basin, work.hill, work.folk, work.forgotten, work.plantings, work.ticks,
                    String.format(Locale.ROOT, "%.1f", work.ticks / 20.0D));
        } catch (IOException unreadable) {
            // The place is left where it stands, so the next raise picks the town up at this stage rather than at its
            // first piece: the fault may be one template that a restart can read again.
            LOGGER.warn("Michel Delving: the town could not be raised: {} - its place is kept, so the next raise picks"
                    + " it up", unreadable.getMessage());
            standing = null;
        }
    }

    /** The ground a column stands on, read down through whatever grows on it, or {@link #NONE}. */
    private static int footing(ServerLevel level, int x, int z) {
        int top = Math.max(level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z),
                level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)) - 1;
        if (top <= level.getMinY()) return NONE;
        int floor = Math.max(level.getMinY(), top - 64);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        BlockState state = level.getBlockState(at.set(x, top, z));
        while (top > floor && (tree(state) || (!state.isSolid() && state.getFluidState().isEmpty()))) {
            state = level.getBlockState(at.set(x, --top, z));
        }
        return top;
    }

    /** How far a column stands outside a box: nought inside it and on its line. */
    private static int outside(int xi, int zi, int wide, int deep) {
        return Math.max(0, Math.max(Math.max(-xi, xi - wide + 1), Math.max(-zi, zi - deep + 1)));
    }

    /** A smooth step from nought to one, so a graded bank does not start or end in a crease. */
    private static double ease(double share) {
        return share * share * (3.0D - 2.0D * share);
    }

    /**
     * Settles one column to a line: the ground cut down to it where it stands over, and built up to it where it
     * stands under, with the top course grass when it is filled.
     *
     * @return how many blocks were moved
     */
    private static int settle(ServerLevel level, int x, int z, int ground, int line) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int moved = 0;
        if (ground > line) {
            for (int y = ground; y > line; y--) {
                BlockState state = level.getBlockState(at.set(x, y, z));
                if (state.isAir() || !state.getFluidState().isEmpty()) continue;
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                moved++;
            }
            // A cut through the country's own soil comes out as turf, the same as a fill: a shoulder twenty blocks down
            // with the dirt it was cut through showing is a quarry rather than a hill's foot.
            BlockState kept = level.getBlockState(at.set(x, line, z));
            if (kept.is(Blocks.DIRT) || kept.is(Blocks.GRASS_BLOCK) || kept.is(Blocks.PODZOL)
                    || kept.is(Blocks.MYCELIUM)) {
                level.setBlock(at, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            }
        } else if (ground < line) {
            for (int y = ground + 1; y < line; y++) {
                level.setBlock(at.set(x, y, z), Blocks.DIRT.defaultBlockState(), 2);
                moved++;
            }
            level.setBlock(at.set(x, line, z), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            moved++;
        }
        return moved;
    }

    /**
     * Whether the plan's own pieces are standing in the world, read off a sample of their cells.
     * <p>
     * A note is only written when a pass finishes, so it cannot answer what an interrupted raise left behind; and the
     * ground cannot either, because a town's own floors are ground by then. So a few dozen pieces are read at the
     * blocks the plan puts them: a cell of each, turned the way the plan turns the piece, and nine in ten of them
     * present is a town that is down rather than its first row. A piece whose file cannot be read counts as absent,
     * which refuses the drape rather than dressing ground nothing stands on.
     */
    private static boolean piecesDown(ServerLevel level, BlockPos pin, Plan read) {
        int every = Math.max(1, read.pieces().size() / 24);
        int checked = 0;
        int found = 0;
        try {
            for (int i = 0; i < read.pieces().size() && checked < 96; i += every) {
                Piece piece = read.pieces().get(i);
                CompoundTag file = raw(level, piece.name());
                Vec3i size = size(file);
                List<Cell> cells = cells(file);
                if (cells.isEmpty()) continue;
                int stride = Math.max(1, cells.size() / 4);
                for (int c = 0; c < cells.size() && checked < 96; c += stride) {
                    Cell cell = cells.get(c);
                    int rx = cell.x();
                    int rz = cell.z();
                    switch (piece.turn()) {
                        case CLOCKWISE_90 -> {
                            rx = size.getZ() - 1 - cell.z();
                            rz = cell.x();
                        }
                        case CLOCKWISE_180 -> {
                            rx = size.getX() - 1 - cell.x();
                            rz = size.getZ() - 1 - cell.z();
                        }
                        case COUNTERCLOCKWISE_90 -> {
                            rx = cell.z();
                            rz = size.getX() - 1 - cell.x();
                        }
                        default -> {
                        }
                    }
                    int x = pin.getX() + piece.dx() + rx;
                    int y = pin.getY() + piece.dy() + cell.y();
                    int z = pin.getZ() + piece.dz() + rz;
                    if (y < level.getMinY() || y >= level.getMaxY()) continue;
                    level.getChunk(x >> 4, z >> 4);
                    checked++;
                    BlockState state = level.getBlockState(new BlockPos(x, y, z));
                    if (net.minecraft.core.registries.BuiltInRegistries.BLOCK
                            .getKey(state.getBlock()).toString().equals(cell.name())) {
                        found++;
                    }
                }
            }
        } catch (IOException unreadable) {
            return false;
        }
        return checked >= 8 && found * 10 >= checked * 9;
    }

    /** The town being raised: its plan, its pin, the site's box and shape, and how far through the pass it is. */
    private static final class Standing {
        private final Plan plan;
        private final BlockPos pin;
        private final int lowX;
        private final int lowZ;
        private final int highX;
        private final int highZ;
        /** The lowest course of any piece, as an offset from the pin and as the block it lands on. */
        private final int lowDy;
        private final int lowY;
        private final BlockPos planted;
        private CutCommands.Box box;
        /** How many columns of the site have been cleared, of the ring draped, and how many blocks moved. */
        private int cleared;
        private int draped;
        private int basin;
        private int hill;
        /** How many trees the planting has stood in the town's empty chunks, and how many chunks it has read. */
        private int plantings;
        private int plantedChunk;
        private int ticks;
        /**
         * 0 ground, 1 laying, 2 clearing, 3 the trees off, 4 draping, 5 the earthworks, 6 the folk, 7 the planting;
         * a drape starts at 4.
         */
        private int stage;
        /** Whether this pass was read back out of the world's own file rather than begun here. */
        private boolean resumed;
        /**
         * Whether a hand asked for this pass, so it begins at once: the world's own waits for the start to settle and
         * for somebody to be within {@link #REACH} of the site, and a command is exactly that somebody asking.
         */
        private boolean found;
        /**
         * Whether the pass has been at work, so a drape only gives way to one that has not.
         * <p>
         * A raise the world planned at a start has laid no block until its first step, and a drape asked for at that
         * start is the command the operator meant. A pass already stepping - a hand's raise, or a resume from the
         * world's record - may have pieces on the ground, and is not interrupted.
         */
        private boolean began;
        /** The stage the world's file last says, so the file is written when the pass enters a new one. */
        private int written = -1;
        private int piece;
        private int column;
        private int treeColumn;
        private int trees;
        private int grid;
        private CutCommands.Shape shape;
        private int chunk;
        private boolean worked;
        private int hillColumn;
        private int hillColumns;
        /**
         * The folk stage's own place and count, and neither is in the pass's record: the count rule is what makes a
         * build stood a second time stand nobody twice, so a world that stopped halfway through the stage starts it
         * again at its first build rather than trusting a number a tick happened to leave behind.
         */
        private int mustered;
        private int folk;
        /** How many of an older plan's people were taken up before this pass stood its own. */
        private int forgotten;

        /** The pass at the place a world wrote down, which is where a reload finds it. */
        private Standing(Plan plan, BlockPos pin, Progress from) {
            this.plan = plan;
            this.pin = pin;
            this.lowX = pin.getX() + plan.siteX();
            this.lowZ = pin.getZ() + plan.siteZ();
            this.highX = this.lowX + plan.wide() - 1;
            this.highZ = this.lowZ + plan.deep() - 1;
            this.lowDy = plan.pieces().stream().mapToInt(Piece::dy).min().orElse(0);
            this.lowY = pin.getY() + this.lowDy;
            this.planted = new BlockPos(this.lowX, this.lowY, this.lowZ);
            this.stage = from.stage();
            this.piece = from.piece();
            this.column = from.column();
            this.treeColumn = from.treeColumn();
            this.trees = from.trees();
            this.grid = from.grid();
            this.hillColumn = from.hillColumn();
            this.hillColumns = from.hillColumns();
            this.worked = from.worked();
            this.cleared = from.cleared();
            this.draped = from.draped();
            this.basin = from.basin();
            this.hill = from.hill();
            this.ticks = from.ticks();
        }

        /** Where this pass has got to, as the world's own file keeps it. */
        private Progress progress() {
            return new Progress(this.stage, this.piece, this.column, this.treeColumn, this.trees, this.grid,
                    this.hillColumn, this.hillColumns, this.worked, this.cleared, this.draped, this.basin,
                    this.hill, this.ticks);
        }

        /** One unit of the pass; true when the town and its ground are done. */
        private boolean step(ServerLevel level) throws IOException {
            if (this.stage == 0) return awaitGround(level);
            if (this.stage == 1) return layPiece(level);
            if (this.stage == 2) return clearBand(level);
            if (this.stage == 3) return treeBand(level);
            if (this.stage == 4) return drapeBand(level);
            if (this.stage == 5) return earthworks(level);
            if (this.stage == 6) return muster(level);
            if (this.stage == 7) return plantBand(level);
            return true;
        }

        /**
         * Asks vanilla for the ground over the site and the ring, a chunk a tick.
         * <p>
         * A ticket is what generates a chunk on the game's own threads; the level's own {@code getChunk} is what
         * finishes it, its sections and its light. Asked for as one region that finishing is a single drain of
         * tens of seconds, so it is paid a chunk's worth a tick here instead.
         *
         * @return false, always: the wait is the stage
         */
        private boolean awaitGround(ServerLevel level) {
            int wide = ((this.highX + DRAPE_REACH) >> 4) - ((this.lowX - DRAPE_REACH) >> 4) + 1;
            int deep = ((this.highZ + DRAPE_REACH) >> 4) - ((this.lowZ - DRAPE_REACH) >> 4) + 1;
            if (this.chunk < wide * deep) {
                int at = this.chunk++;
                int cx = ((this.lowX - DRAPE_REACH) >> 4) + at / deep;
                int cz = ((this.lowZ - DRAPE_REACH) >> 4) + at % deep;
                level.getChunkSource().updateChunkForced(new ChunkPos(cx, cz), true);
                level.getChunk(cx, cz);
                return false;
            }
            this.stage = 1;
            return false;
        }

        private boolean layPiece(ServerLevel level) throws IOException {
            lay(level, this.plan.pieces().get(this.piece), this.pin);
            if (++this.piece < this.plan.pieces().size()) return false;
            this.stage = 2;
            return false;
        }

        private boolean clearBand(ServerLevel level) throws IOException {
            if (this.shape == null) this.shape = shape(level, this.plan, this.lowDy);
            int total = this.plan.wide() * this.plan.deep();
            int upto = Math.min(total, this.column + COLUMNS_PER_UNIT);
            CutCommands.Cleared done = CutCommands.clearColumns(level, this.planted, box(), this.shape,
                    this.column, upto);
            this.cleared += done.columns();
            this.column = upto;
            if (this.column < total) return false;
            this.stage = 3;
            this.treeColumn = 0;
            return false;
        }

        /**
         * Sweeps the country's own trees off the town's ground, a band of columns a tick.
         * <p>
         * A piece's planting is the town's and stays: the test is the shape, which knows every cell the plan fills, so
         * a hedge's leaves, a courtyard tree or a hall's own timber is never the sweep's. What goes is what the country
         * grew through the drawn town - the trunks and crowns standing in its lanes, its courtyards and its roofs - so a
         * town is a town and not a wood with houses in it. Both wood and leaf come off, because a crown left hanging
         * over a cut trunk is the same wood, and leaving it would only wait for the leaves to decay on their own clock.
         */
        private boolean treeBand(ServerLevel level) throws IOException {
            if (this.shape == null) this.shape = shape(level, this.plan, this.lowDy);
            int total = this.plan.wide() * this.plan.deep();
            int upto = Math.min(total, this.treeColumn + COLUMNS_PER_UNIT);
            this.trees += sweepTrees(level, this.planted, box(), this.shape, this.treeColumn, upto);
            this.treeColumn = upto;
            if (this.treeColumn < total) return false;
            this.stage = 4;
            return false;
        }

        private CutCommands.Box box() {
            if (this.box != null) return this.box;
            this.box = new CutCommands.Box(this.lowX, this.lowY, this.lowZ, this.highX,
                    this.lowY + this.shape.tall() - 1, this.highZ);
            return this.box;
        }

        /**
         * Settles the ring outside the site to the ground at the site's own edge, over {@link #DRAPE_REACH}.
         * <p>
         * The same pass Bucklebury's ring gets: a column's line is the edge's ground at the box's line and the
         * country's own at the ring's outer edge, so the join at the site is the town's height and the join at the
         * ring is the country's. Water and trees are left alone - filling beside a river closes its mouth, and a tree
         * is not ground - and the line is read with {@link #footing}, so a hedge's leaves are not mistaken for it.
         */
        private boolean drapeBand(ServerLevel level) {
            int wide = this.plan.wide();
            int deep = this.plan.deep();
            int outerWide = wide + 2 * DRAPE_REACH;
            int outerDeep = deep + 2 * DRAPE_REACH;
            int total = outerWide * outerDeep;
            int upto = Math.min(total, this.grid + COLUMNS_PER_UNIT);
            for (int index = this.grid; index < upto; index++) {
                int gx = index % outerWide;
                int gz = index / outerWide;
                int x = this.lowX - DRAPE_REACH + gx;
                int z = this.lowZ - DRAPE_REACH + gz;
                int xi = x - this.lowX;
                int zi = z - this.lowZ;
                int out = outside(xi, zi, wide, deep);
                if (out <= 0 || out > DRAPE_REACH) continue;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
                if (top <= level.getMinY()) continue;
                BlockState skin = level.getBlockState(new BlockPos(x, top, z));
                if (!skin.getFluidState().isEmpty() || tree(skin)) continue;
                int country = footing(level, x, z);
                int edge = footing(level, this.lowX + Math.max(0, Math.min(wide - 1, xi)),
                        this.lowZ + Math.max(0, Math.min(deep - 1, zi)));
                if (country == NONE || edge == NONE) continue;
                this.draped += settle(level, x, z, country,
                        (int) Math.round(edge + (country - edge) * ease(out / (double) DRAPE_REACH)));
            }
            this.grid = upto;
            if (this.grid < total) return false;
            // Five is the earthworks. This said four, so a pass that had finished its drape sat on that stage for
            // ever: the counter could not grow past its total, the step never answered done, the note was never
            // written and the mayor's hill was never built - which is the box the owner walked into all along.
            this.stage = 5;
            return false;
        }

        /**
         * The two earthworks the survey left, each run once: the mill's basin and the falls the pieces are given.
         * <p>
         * The mill's water is its own lowest course and the clear opens it as it opens any column whose top is under
         * the country's ground; the basin pass takes anything still standing over the water, so the cut cannot be
         * left half made by a rim that took the country off to the wrong line. The Town Hole is a 55 by 60 prism of
         * earth, and cutting its rim inside the box only chamfers a prism - five did that, and the hole still read as
         * a box with a hobbit door in one face. Six builds the hill's fall <em>outside</em> the box instead: on the
         * north, east and south the ground is raised to a line that starts at the hill's own crown at the box's edge
         * and eases to the country's ground at {@link #HILL_NORTH}, {@link #HILL_EAST} and {@link #HILL_SOUTH}
         * columns out, inside the circle that rounds the corners, so the box's wall becomes a hill's crown instead of
         * its face. The west face is left alone: that is the burrow lane's own cut, and the door is in it.
         */
        private boolean earthworks(ServerLevel level) throws IOException {
            if (this.shape == null) this.shape = shape(level, this.plan, this.lowDy);
            if (!this.worked) {
                this.worked = true;
                this.basin = basin(level, this.plan, this.pin);
                this.hillColumns = hillColumns(level, this.plan);
            }
            int upto = Math.min(this.hillColumns, this.hillColumn + HILL_PER_UNIT);
            this.hill += hill(level, this.plan, this.pin, this.shape, this.lowX, this.lowZ, this.lowY,
                    this.hillColumn, upto);
            this.hillColumn = upto;
            if (this.hillColumn < this.hillColumns) return false;
            this.stage = 6;
            return false;
        }

        /**
         * Stands the town's own people, a build a tick, counting the ones already standing before it stands any.
         * <p>
         * A build's household is {@link #roll}'s, and its spots are read out of the world it stands in rather than off
         * a table: its own floors, at the course its doors stand on first and then above and below, each with a solid
         * block under it, two courses of air over it, a ceiling within four courses so a roof is not a room, and two open
         * sides so a closet is not one either. Nobody is stood on a bed, because a bed is not a full block.
         * <p>
         * <strong>The count comes first.</strong> Every body the town stands carries {@link #FOLK} and the build's own
         * tag after it, and the count is made over that build's ground widened by the reach its people wander in - so a
         * hobbit who has stepped out of his room is still counted, and a town raised again, draped or resumed tops its
         * households up instead of standing a second crowd. That is the whole reason the town held nobody until now:
         * a template's entities are laid a second time with the template, and a town laid twice would have had two of
         * everyone. A body is homed to the spot it was stood on, so it walks the street it lives on.
         * <p>
         * The sweep runs once, before the first build: a body the town owns is one whose tag names a piece this plan
         * still has, so one left by a plan that has moved its build - a lane turned, a piece lifted, a build taken out -
         * is taken up rather than counted, and the build's household is stood again where it now stands. Left in, those
         * bodies would be the town's people twice over, since nothing can walk an old plan's villager to his new door.
         */
        private boolean muster(ServerLevel level) throws IOException {
            if (this.mustered == 0) this.forgotten = sweep(level, this.plan, this.pin);
            if (this.mustered >= this.plan.pieces().size()) {
                this.stage = 7;
                return false;
            }
            this.folk += stand(level, this.plan, this.pin, this.mustered);
            this.mustered++;
            if (this.mustered < this.plan.pieces().size()) return false;
            this.stage = 7;
            return false;
        }

        /**
         * Plants the trees the town's own empty chunks are given, a few chunks a tick.
         * <p>
         * The pass takes the country's trees off its ground in stage three, and the town it leaves is a lawn: the wood
         * that stood on the site is gone, and the gardens, the lanes and the outskirts are hedges and grass. What the
         * owner asked for is the wood put back where the town has nothing - so a chunk of the site with no cell of the
         * plan in it is given four to six trees, and a chunk the town stands in is left as it is. The trees are oaks on
         * the ground the country stands at, spaced so two do not grow into one crown, and skipped where the ground is
         * water, a drawn tree, or a column a piece in a neighbouring chunk reaches into.
         * <p>
         * The planting is the last stage because everything before it moves ground: a tree planted before the drape is
         * a tree the ring's line is read around, and one planted before the earthworks can stand where the mayor's hill
         * is built. It is a chunk index rather than a column, so a pass cut off here reads the planting again from its
         * first chunk - and a tree already standing on the column is not planted a second time.
         */
        private boolean plantBand(ServerLevel level) throws IOException {
            if (this.shape == null) this.shape = shape(level, this.plan, this.lowDy);
            int wide = this.plan.wide();
            int deep = this.plan.deep();
            int chunksWide = (wide + 15) >> 4;
            int chunksDeep = (deep + 15) >> 4;
            int total = chunksWide * chunksDeep;
            int upto = Math.min(total, this.plantedChunk + CHUNKS_PER_UNIT);
            for (int index = this.plantedChunk; index < upto; index++) {
                int chunkX = index % chunksWide;
                int chunkZ = index / chunksWide;
                if (built(chunkX, chunkZ, wide, deep)) continue;
                this.plantings += plant(level, this.lowX + chunkX * 16, this.lowZ + chunkZ * 16,
                        chunkX, chunkZ);
            }
            this.plantedChunk = upto;
            return upto >= total;
        }

        /** Whether any column of one chunk of the site holds a cell of the plan. */
        private boolean built(int chunkX, int chunkZ, int wide, int deep) {
            if (this.shape == null) return true;
            int highX = Math.min(wide - 1, chunkX * 16 + 15);
            int highZ = Math.min(deep - 1, chunkZ * 16 + 15);
            for (int z = chunkZ * 16; z <= highZ; z++) {
                for (int x = chunkX * 16; x <= highX; x++) {
                    int column = z * wide + x;
                    for (int course = 0; course < this.shape.tall(); course++) {
                        if (this.shape.solid(column, course)) return true;
                    }
                }
            }
            return false;
        }

        /** Four to six trees in one empty chunk of the site, on the country's own ground. */
        private int plant(ServerLevel level, int west, int north, int chunkX, int chunkZ) {
            int count = TREES_LOW + Math.floorMod(hash(chunkX, chunkZ), TREES_HIGH - TREES_LOW + 1);
            int wide = this.plan.wide();
            int deep = this.plan.deep();
            int[] takenX = new int[count];
            int[] takenZ = new int[count];
            int stood = 0;
            for (int attempt = 0; attempt < count * 4 && stood < count; attempt++) {
                int seed = hash(chunkX * 64 + attempt, chunkZ * 64 - attempt);
                int x = west + Math.floorMod(seed, 16);
                int z = north + Math.floorMod(seed >> 8, 16);
                int xi = x - this.lowX;
                int zi = z - this.lowZ;
                if (xi < 0 || zi < 0 || xi >= wide || zi >= deep) continue;
                if (this.shape != null) {
                    int column = zi * wide + xi;
                    boolean filled = false;
                    for (int course = 0; course < this.shape.tall(); course++) {
                        if (this.shape.solid(column, course)) {
                            filled = true;
                            break;
                        }
                    }
                    if (filled) continue;
                }
                boolean close = false;
                for (int other = 0; other < stood; other++) {
                    if (Math.abs(takenX[other] - x) < TREE_APART && Math.abs(takenZ[other] - z) < TREE_APART) {
                        close = true;
                        break;
                    }
                }
                if (close) continue;
                level.getChunk(x >> 4, z >> 4);
                int ground = footing(level, x, z);
                if (ground == NONE) continue;
                BlockState skin = level.getBlockState(new BlockPos(x, ground, z));
                if (!natural(skin)) continue;
                if (grow(level, x, ground + 1, z, seed) == 0) continue;
                takenX[stood] = x;
                takenZ[stood] = z;
                stood++;
            }
            return stood;
        }
    }

    /** How many chunks of the site the planting reads in one unit of work. */
    private static final int CHUNKS_PER_UNIT = 8;
    /** How many trees an empty chunk of the site is given, at fewest and at most. */
    private static final int TREES_LOW = 4;
    private static final int TREES_HIGH = 6;
    /** How near two planted trees may stand, in blocks, so a grove does not grow into one crown. */
    private static final int TREE_APART = 4;

    /**
     * One oak on a column the town has nothing in: four to six courses of trunk and a crown three courses deep.
     * <p>
     * Nothing is written where the column is not air or replaceable, so a tree the town's own clear already took off is
     * not stood again, and the leaves of a tree planted twice fall in the same shape as the first. The height comes
     * from the column's own seed, so a chunk's trees are not a row of one size and the same chunk reads the same wood
     * whichever session plants it.
     * <p>
     * <strong>The leaves are written persistent, and that is the whole of why the crown stays.</strong> A leaf's default
     * state carries {@code persistent} false and {@code distance} seven, and the distance is what vanilla writes when it
     * grows a tree: a leaf placed beside a trunk keeps its seven and is taken away by the first random tick that finds
     * it - trunk or no trunk - because the tick reads a number the placement never wrote. This pass writes blocks with
     * {@code setBlock(..., 2)}, which asks the level to change the block and do nothing else, so no neighbour update
     * ever runs and nothing will fill that number in. The two ways out are to write each leaf's own distance to the
     * trunk or to write the one property that does not depend on a bookkeeping this pass never did; the second is
     * chosen, because it is a single state on every leaf rather than a distance per leaf that has to be right or the
     * crown moults anyway, and because a tree the town planted is the town's decoration: it is not meant to fall apart
     * on its own axis of random ticks. The cost is the other half of the same coin - a player who fells one of these
     * oaks leaves its crown standing, where a vanilla oak's would go - and that is a crown to take down by hand rather
     * than trees vanishing from the gardens the town is meant to have.
     *
     * @return one tree, or nought where something already stands on the column
     */
    private static int grow(ServerLevel level, int x, int y, int z, int seed) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        if (!level.getBlockState(at.set(x, y, z)).canBeReplaced()) return 0;
        int height = 4 + Math.floorMod(seed >> 16, 3);
        for (int course = 0; course < height; course++) {
            level.setBlock(at.set(x, y + course, z), Blocks.OAK_LOG.defaultBlockState(), 2);
        }
        BlockState leaf = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        int crown = y + height - 1;
        for (int down = 2; down >= 0; down--) {
            int radius = down == 0 ? 1 : 2;
            int course = crown - down;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (radius == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2) continue;
                    at.set(x + dx, course, z + dz);
                    if (level.getBlockState(at).canBeReplaced()) {
                        level.setBlock(at, leaf, 2);
                    }
                }
            }
        }
        at.set(x, crown + 1, z);
        if (level.getBlockState(at).canBeReplaced()) {
            level.setBlock(at, leaf, 2);
        }
        return 1;
    }

    /**
     * Whether a column's skin is the country's own soil, which is the only ground a planted tree stands on.
     * <p>
     * A lane, a yard, a field or a floor is the town's, and a tree in the middle of one is not the wood coming back -
     * it is the wood planted through the town's own work. Grass, dirt, podzol and the rest are the country's.
     */
    private static boolean natural(BlockState skin) {
        return skin.is(Blocks.GRASS_BLOCK) || skin.is(Blocks.DIRT) || skin.is(Blocks.COARSE_DIRT)
                || skin.is(Blocks.PODZOL) || skin.is(Blocks.MYCELIUM) || skin.is(Blocks.ROOTED_DIRT)
                || skin.is(Blocks.MOSS_BLOCK);
    }

    /** A stable hash of two numbers, so a chunk's trees are the same trees in every session. */
    private static int hash(int x, int z) {
        int value = x * 374761393 + z * 668265263;
        value = (value ^ (value >>> 13)) * 1274126177;
        return value ^ (value >>> 16);
    }

    /**
     * Opens the mill's pond to the sky: anything over its water that is not water is taken off.
     *
     * @return how many blocks were moved
     */
    private static int basin(ServerLevel level, Plan read, BlockPos pin) throws IOException {
        Piece mill = read.pieces().stream().filter(piece -> piece.name().equals("mill")).findFirst().orElse(null);
        if (mill == null) return 0;
        CompoundTag file = raw(level, mill.name());
        List<Cell> cells = cells(file);
        int surface = Integer.MAX_VALUE;
        for (Cell cell : cells) {
            if (cell.name().endsWith("water")) surface = Math.min(surface, cell.y());
        }
        if (surface == Integer.MAX_VALUE) return 0;
        Vec3i size = size(file);
        int waterY = pin.getY() + mill.dy() + surface;
        int moved = 0;
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (Cell cell : cells) {
            if (!cell.name().endsWith("water") || cell.y() != surface) continue;
            int rx = cell.x();
            int rz = cell.z();
            switch (mill.turn()) {
                case CLOCKWISE_90 -> {
                    rx = size.getZ() - 1 - cell.z();
                    rz = cell.x();
                }
                case CLOCKWISE_180 -> {
                    rx = size.getX() - 1 - cell.x();
                    rz = size.getZ() - 1 - cell.z();
                }
                case COUNTERCLOCKWISE_90 -> {
                    rx = cell.z();
                    rz = size.getX() - 1 - cell.x();
                }
                default -> {
                }
            }
            int x = pin.getX() + mill.dx() + rx;
            int z = pin.getZ() + mill.dz() + rz;
            int ground = footing(level, x, z);
            if (ground == NONE) continue;
            for (int y = ground; y > waterY; y--) {
                BlockState state = level.getBlockState(at.set(x, y, z));
                if (state.isAir() || !state.getFluidState().isEmpty()) continue;
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
                moved++;
            }
        }
        return moved;
    }

    /** How many columns the mayor's hill's fall is built over, or nought when there is no hole. */
    private static int hillColumns(ServerLevel level, Plan read) throws IOException {
        int total = 0;
        for (Fall fall : FALLS) total += fallColumns(level, read, fall);
        return total;
    }

    /** How many columns one piece's fall is built over, or nought when this town has no such piece. */
    private static int fallColumns(ServerLevel level, Plan read, Fall fall) throws IOException {
        Piece piece = read.pieces().stream().filter(p -> p.name().equals(fall.piece())).findFirst()
                .orElse(null);
        if (piece == null) return 0;
        Vec3i size = size(raw(level, piece.name()));
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90 || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        return (wide + fall.east() + fall.west()) * (deep + fall.north() + fall.south());
    }

    /**
     * Builds the mayor's hill's fall away from its box, a band of columns at a time.
     * <p>
     * A column outside the box on its north, east or south takes the crown of the nearest box column and a line
     * between that crown and its own ground: the crown at the box's edge and the ground at the side's reach, eased
     * between, and inside a circle so the hill rounds at the corners instead of stepping. The ground is raised to the
     * line and the block at the line is turf, which is what turns the prism's wall into a crown and buries it. The
     * west is skipped: that face is the burrow lane's cut, and the door is in it.
     * <p>
     * The crown is the town's own ground, read from {@link CutCommands.Shape#foot()} - the highest cell of a column with
     * its trees left out - not from {@link CutCommands.Shape#top()}, which in a burrow's columns is whatever oak grew
     * there: the cut keeps a median of fourteen blocks of tree over its earth, and up to thirty-seven, so the band around
     * the box rose to the crowns and read as a row of towers of its own fill. The line is settled both ways, since a
     * ground already grown to those crowns has to come back down to the hill's, and it never goes under the country it
     * eases to: where the hole's own back dips below the land, a line under the land would dig a trench along the foot.
     *
     * @return how many blocks were moved
     */
    private static int hill(ServerLevel level, Plan read, BlockPos pin, CutCommands.Shape shape,
                            int lowX, int lowZ, int lowY, int from, int upto) throws IOException {
        int moved = 0;
        int offset = 0;
        for (Fall fall : FALLS) {
            int columns = fallColumns(level, read, fall);
            int lo = Math.max(from - offset, 0);
            int hi = Math.min(upto - offset, columns);
            if (lo < hi) moved += fall(level, read, pin, shape, lowX, lowZ, lowY, fall, lo, hi);
            offset += columns;
        }
        return moved;
    }

    /**
     * One piece's fall, a band of columns at a time: the mayor's hill and the new burrow's bank are built alike.
     *
     * @return how many blocks were moved
     */
    private static int fall(ServerLevel level, Plan read, BlockPos pin, CutCommands.Shape shape,
                            int lowX, int lowZ, int lowY, Fall fall, int from, int upto) throws IOException {
        Piece hole = read.pieces().stream().filter(piece -> piece.name().equals(fall.piece())).findFirst()
                .orElse(null);
        if (hole == null) return 0;
        Vec3i size = size(raw(level, hole.name()));
        boolean turned = hole.turn() == Rotation.CLOCKWISE_90 || hole.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        int holeX = pin.getX() + hole.dx();
        int holeZ = pin.getZ() + hole.dz();
        int gridWide = wide + fall.east() + fall.west();
        int gridDeep = deep + fall.north() + fall.south();
        int moved = 0;
        for (int index = Math.max(0, from); index < Math.min(upto, gridWide * gridDeep); index++) {
            int dx = index / gridDeep - fall.west();
            int dz = index % gridDeep - fall.north();
            if (dx >= 0 && dx < wide && dz >= 0 && dz < deep) continue;
            int outX = dx < 0 ? -dx : (dx >= wide ? dx - (wide - 1) : 0);
            int outZ = dz < 0 ? -dz : (dz >= deep ? dz - (deep - 1) : 0);
            int reach;
            if (dz < 0) reach = fall.north();
            else if (dz >= deep) reach = fall.south();
            else reach = Integer.MAX_VALUE;
            if (dx < 0) reach = Math.min(reach, fall.west());
            else if (dx >= wide) reach = Math.min(reach, fall.east());
            if (reach == Integer.MAX_VALUE) continue;
            double distance = Math.sqrt((double) outX * outX + (double) outZ * outZ);
            if (distance >= reach) continue;
            int x = holeX + dx;
            int z = holeZ + dz;
            int sx = holeX - lowX + Math.min(wide - 1, Math.max(0, dx));
            int sz = holeZ - lowZ + Math.min(deep - 1, Math.max(0, dz));
            if (sx < 0 || sx >= read.wide() || sz < 0 || sz >= read.deep()) continue;
            int top = shape.foot()[sz * read.wide() + sx];
            if (top == NONE) continue;
            int crown = lowY + top;
            int ground = footing(level, x, z);
            if (ground == NONE) continue;
            int country = countryAt(level, holeX, holeZ, dx, dz, wide, deep, reach, ground);
            int crest = Math.max(crown, country);
            int line = ground + (int) Math.round((crest - ground) * (1.0D - ease(distance / reach)));
            if (line == ground) continue;
            moved += settle(level, x, z, ground, line);
        }
        return moved;
    }

    /**
     * The country a hill column's line eases to: the ground at the band's own outer edge, out along that column's ray.
     * <p>
     * The line is read as a floor under the hill's fall, so a column whose own ground stands above it is cut down to it
     * rather than left as a tower of an older pass's fill. Water and a column with no ground answer with the caller's own
     * fallback, which leaves the clamp out of that column and the hill's line where it was.
     */
    private static int countryAt(ServerLevel level, int holeX, int holeZ, int dx, int dz,
                                 int wide, int deep, int reach, int fallback) {
        int nearX = Math.max(0, Math.min(wide - 1, dx));
        int nearZ = Math.max(0, Math.min(deep - 1, dz));
        int outX = dx - nearX;
        int outZ = dz - nearZ;
        double distance = Math.sqrt((double) outX * outX + (double) outZ * outZ);
        if (distance <= 0.0D) return fallback;
        int x = holeX + nearX + (int) Math.round(outX * reach / distance);
        int z = holeZ + nearZ + (int) Math.round(outZ * reach / distance);
        int ground = footing(level, x, z);
        return ground == NONE ? fallback : ground;
    }

    /**
     * Takes up the folk this plan does not own, and answers how many there were.
     * <p>
     * The ground read is the site widened by {@link #FOLK_HOME}, in a course band wide enough to hold every piece the
     * plan has; only the chunks the level already holds answer, which in a pass is the whole site, since the laying and
     * the ground stages opened every one of them. Nothing is taken that does not carry {@link #FOLK}, so a villager of a
     * village that happens to be near the town is not the town's to remove.
     */
    private static int sweep(ServerLevel level, Plan read, BlockPos pin) {
        Set<String> owned = new HashSet<>();
        for (Piece piece : read.pieces()) {
            if (roll(piece.name()) != null) owned.add(tag(piece));
        }
        AABB ground = new AABB(pin.getX() + read.siteX(), pin.getY() - 32, pin.getZ() + read.siteZ(),
                pin.getX() + read.siteX() + read.wide(), pin.getY() + 96,
                pin.getZ() + read.siteZ() + read.deep()).inflate(FOLK_HOME);
        int taken = 0;
        for (Entity body : level.getEntities((Entity) null, ground,
                found -> found.entityTags().contains(FOLK))) {
            if (body.entityTags().stream().noneMatch(owned::contains)) {
                body.discard();
                taken++;
            }
        }
        return taken;
    }

    /**
     * Stands one build's household, or as much of it as the build is owed, and answers how many were stood.
     *
     * @param index the piece's place in the plan, which is the tag its people carry
     */
    private static int stand(ServerLevel level, Plan read, BlockPos pin, int index) throws IOException {
        Piece piece = read.pieces().get(index);
        Roll roll = roll(piece.name());
        if (roll == null || roll.total() <= 0) return 0;
        CompoundTag file = raw(level, piece.name());
        Vec3i size = size(file);
        boolean turned = piece.turn() == Rotation.CLOCKWISE_90
                || piece.turn() == Rotation.COUNTERCLOCKWISE_90;
        int wide = turned ? size.getZ() : size.getX();
        int deep = turned ? size.getX() : size.getZ();
        int x0 = pin.getX() + piece.dx();
        int y0 = pin.getY() + piece.dy();
        int z0 = pin.getZ() + piece.dz();
        for (int dx = 0; dx < wide; dx += 16) {
            for (int dz = 0; dz < deep; dz += 16) {
                level.getChunk((x0 + dx) >> 4, (z0 + dz) >> 4);
            }
        }
        String tag = tag(piece);
        AABB ground = new AABB(x0, y0, z0, x0 + wide, y0 + size.getY(), z0 + deep).inflate(FOLK_HOME);
        int there = level.getEntities((Entity) null, ground, body -> body.entityTags().contains(tag)).size();
        int owed = roll.total() - there;
        if (owed <= 0) return 0;
        int door = doorway(file);
        int stood = 0;
        for (BlockPos spot : floors(level, x0, y0, z0, wide, deep, size.getY(), door == NONE ? NONE : y0 + door)) {
            if (stood >= owed) break;
            EntityType<? extends Mob> kind = stood < roll.hobbits()
                    ? TolkienEntities.ENTITY_TTM_HOBBIT.get()
                    : TolkienEntities.ENTITY_TTM_HUMAN.get();
            Entity body = kind.create(level, EntitySpawnReason.EVENT);
            if (!(body instanceof Mob person)) continue;
            person.snapTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                    level.getRandom().nextFloat() * 360.0F, 0.0F);
            person.setPersistenceRequired();
            person.addTag(FOLK);
            person.addTag(tag);
            person.setHomeTo(spot, FOLK_HOME);
            if (level.addFreshEntity(person)) stood++;
        }
        return stood;
    }

    /** The course one of a piece's own doors stands on, in the piece's frame, or {@link #NONE}. */
    private static int doorway(CompoundTag file) {
        int low = NONE;
        for (Cell cell : cells(file)) {
            if (!cell.name().endsWith("_door")) continue;
            low = low == NONE ? cell.y() : Math.min(low, cell.y());
        }
        return low;
    }

    /**
     * The spots inside one build where one of its people can stand, the rooms at its doors' course first.
     * <p>
     * A spot is a cell a body fits in: a full block under it and two courses of air over it, a ceiling within four
     * courses above so an open roof is not read as a room, and two open sides so a closet or a chimney is not one
     * either. A bed is not a full block, so nobody is stood on one. The rooms at the course the piece's doors stand on
     * come first, then those above and below, because that is the household's living floor rather than its cellar; the
     * order inside a course is the piece's own, so the same spot is chosen every time.
     */
    private static List<BlockPos> floors(ServerLevel level, int x0, int y0, int z0, int wide, int deep, int tall,
                                        int door) {
        List<BlockPos> found = new ArrayList<>();
        BlockPos.MutableBlockPos under = new BlockPos.MutableBlockPos();
        for (int y = y0 + 1; y < y0 + tall; y++) {
            for (int dx = 0; dx < wide; dx++) {
                for (int dz = 0; dz < deep; dz++) {
                    int x = x0 + dx;
                    int z = z0 + dz;
                    under.set(x, y - 1, z);
                    BlockState floor = level.getBlockState(under);
                    if (!floor.isCollisionShapeFullBlock(level, under)) continue;
                    if (!floor.getFluidState().isEmpty() || floor.is(BlockTags.LEAVES)) continue;
                    BlockPos feet = new BlockPos(x, y, z);
                    if (!open(level, feet) || !open(level, feet.above())) continue;
                    if (!roofed(level, feet)) continue;
                    int sides = 0;
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        if (open(level, feet.relative(side))) sides++;
                    }
                    if (sides < 2) continue;
                    found.add(feet);
                }
            }
        }
        found.sort(Comparator.comparingInt((BlockPos spot) -> door == NONE ? 0 : Math.abs(spot.getY() - door))
                .thenComparingInt(BlockPos::getY).thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ));
        return spread(found);
    }

    /** Whether a body can stand in this cell: nothing solid in it. */
    private static boolean open(ServerLevel level, BlockPos at) {
        return level.getBlockState(at).getCollisionShape(level, at).isEmpty();
    }

    /** Whether a spot has a ceiling over it within four courses, so a roof is not read as a room. */
    private static boolean roofed(ServerLevel level, BlockPos feet) {
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int up = 2; up <= 5; up++) {
            at.setWithOffset(feet, 0, up, 0);
            if (level.getBlockState(at).isCollisionShapeFullBlock(level, at)) return true;
        }
        return false;
    }

    /**
     * A build's people spread through its rooms: the first spot, then each no closer than {@link #FOLK_APART} to the
     * ones already taken, and only once the rooms are exhausted the rest of the floors in order - a small burrow with
     * one room still keeps its two.
     */
    private static List<BlockPos> spread(List<BlockPos> found) {
        List<BlockPos> chosen = new ArrayList<>();
        List<BlockPos> rest = new ArrayList<>();
        for (BlockPos spot : found) {
            boolean apart = true;
            for (BlockPos taken : chosen) {
                if (Math.max(Math.abs(spot.getX() - taken.getX()), Math.abs(spot.getZ() - taken.getZ()))
                        < FOLK_APART) {
                    apart = false;
                    break;
                }
            }
            (apart ? chosen : rest).add(spot);
        }
        chosen.addAll(rest);
        return chosen;
    }

    private static double elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0D;
    }

    /** Where this world's note about the town lives: beside its cuts, in the save's own folder. */
    private static Path marker(ServerLevel level) {
        return CutCommands.folder(level).resolve(NAME).resolve(MARKER);
    }

    /** Where the pass's own place lives: beside the note, and read before the note is believed. */
    private static Path resumePath(ServerLevel level) {
        return marker(level).resolveSibling(RESUME);
    }

    /**
     * What this world's last raise had done, or null when the record is not this town's.
     * <p>
     * The header is read before the counters: a record of a raise at another pin, of another plan or by another pass
     * is not a place this pass can stand in, and the drawing's own note is the only thing that can say a town is done.
     * A record that names this town is the place to resume at, whatever stage it stopped on.
     */
    @Nullable
    private static Progress progressAt(ServerLevel level, BlockPos pin, Plan read) {
        Path file = resumePath(level);
        if (!Files.isRegularFile(file)) return null;
        try {
            String[] fields = Files.readString(file).trim().split("\\s+");
            if (fields.length < 20) return null;
            if (!fields[0].equals(level.dimension().identifier().toString())) return null;
            if (Integer.parseInt(fields[1]) != pin.getX() || Integer.parseInt(fields[2]) != pin.getY()
                    || Integer.parseInt(fields[3]) != pin.getZ()) return null;
            if (!fields[4].equals(read.fingerprint())) return null;
            if (Integer.parseInt(fields[5]) != PLAN_VERSION) return null;
            return Progress.of(Arrays.copyOfRange(fields, 6, fields.length));
        } catch (IOException | NumberFormatException unreadable) {
            return null;
        }
    }

    /** Writes the pass's place beside the cut, so a world closed mid-raise picks it up where it stood. */
    private static void write(ServerLevel level, Standing work) {
        try {
            Path file = resumePath(level);
            Files.createDirectories(file.getParent());
            Files.writeString(file, level.dimension().identifier() + " " + work.pin.getX() + " " + work.pin.getY()
                    + " " + work.pin.getZ() + " " + work.plan.fingerprint() + " " + PLAN_VERSION + " "
                    + work.progress().text());
        } catch (IOException unwritable) {
            if (!warnedResume) {
                warnedResume = true;
                LOGGER.warn("Michel Delving: the pass's place could not be written ({}), so a reload starts the town"
                        + " again", unwritable.getMessage());
            }
        }
    }

    /** Forgets the pass's place once the town stands: the note is the whole record after that. */
    private static void forget(ServerLevel level) {
        try {
            Files.deleteIfExists(resumePath(level));
        } catch (IOException ignored) {
            // The town stands and its note is written; a record left behind is overwritten by the next raise.
        }
    }

    /** Writes the note that says the town and its ground are done, so the next hand knows it stands. */
    private static void note(ServerLevel level, BlockPos pin, Plan read) {
        try {
            Path marker = marker(level);
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, level.dimension().identifier() + " " + pin.getX() + " " + pin.getY()
                    + " " + pin.getZ() + " " + read.fingerprint() + " " + PLAN_VERSION);
        } catch (IOException unwritable) {
            LOGGER.warn("Michel Delving: the town stands, but that could not be written: {}",
                    unwritable.getMessage());
        }
    }
}
