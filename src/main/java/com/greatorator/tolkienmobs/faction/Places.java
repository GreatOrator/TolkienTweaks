package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.init.TolkienItems;
import com.greatorator.tolkienmobs.world.registration.ArdaMap;
import com.greatorator.tolkienmobs.world.registration.TolkienDimensions;
import com.greatorator.tolkienmobs.world.registration.ArdaSurvey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * The world's named ground: what a place is called, where it has been set, and who has already been
 * told.
 * <p>
 * Three things are kept apart on purpose, because they are owned by different people. The
 * <em>catalogue</em> is the campaign's - a fixed list of names with the one line each of them is
 * introduced by, and the country that colours it - and it lives in this file rather than in a world,
 * because the Hobbiton of one save is the Hobbiton of the next. The <em>placements</em> are the
 * world's: a place has no coordinates until somebody standing where it belongs says so, since the
 * generator puts hills where it likes and no two worlds put a barrow in the same gap. The
 * <em>sightings</em> are the player's: each of them is told about a place once, ever, which is the
 * whole of what announcing a place means.
 * <p>
 * The banner follows the campaign's own older notes on how a region should announce itself, which
 * were written as command blocks: a title over a line, both of them bold and italic so the words read
 * as a nameplate for the country rather than as a chat message, a second to arrive and five to be
 * read and a second to leave, and a score set afterward so nobody who has been through is told
 * again. The colour of the name is whose country it is: the three alliances wear their own ink, and
 * ground that belongs to nobody is written plainly.
 * <p>
 * A place is a circle around a point rather than a border, because a border needs a shape and a world
 * that has not been built yet cannot say what shape its country is. Where two circles overlap the
 * smaller one wins, so a village named inside a road named inside a country is read as the village.
 */
public final class Places extends SavedData {
    private static final String SAVE_DATA_NAME = "places";

    /**
     * The banner's timing, as the command blocks had it: one second in, five held, one out. Long
     * enough for a four-word line, short enough that it never covers the view of somebody arriving
     * somewhere dangerous.
     */
    private static final int FADE_IN = 20;
    private static final int STAY = 100;
    private static final int FADE_OUT = 20;

    /** How wide a place is unless it says otherwise, which is the radius the notes used. */
    public static final int DEFAULT_RADIUS = 32;
    /**
     * The places whose circle is wider than {@link #DEFAULT_RADIUS}. The Watchers at the Moria east gate are a
     * row of twenty watching-stones 95 blocks long on the shelf west of the ramp foot where the place is pinned,
     * 6,783, 179, -810 (the owner's east gate block): 96 reaches every stone in the row, so page 3-4's rubbing
     * answers from any stone and page 3-10's spirit stands at the foot of the steps below them.
     */
    private static final Map<String, Integer> RADII = Map.of("watchers", 96);
    /**
     * How wide a town's circle is, where a camp gets {@link #DEFAULT_RADIUS}.
     * <p>
     * A town is a village or a valley five hundred blocks across, and a circle is the ground a player has to be
     * standing on to be told where they are: the notes' thirty-block circle was drawn round a camp, and round a town it
     * would name the middle of the market and nothing else. Wider than the build, so walking in from any road arrives.
     */
    private static final int TOWN_RADIUS = 280;

    /**
     * The names that are towns rather than country: a place a board may point a traveller at.
     * <p>
     * A catalogue entry is any named ground the campaign walks - a mound, a ford, the scout's own fire - and every one
     * of them is a place a player can be told about. A sign board is a different thing: a board reading "Matuna's
     * Lair" is a board nobody trusts, and a board has no room to explain that a name is a hill. So the boards are
     * given the towns, and the two things a town is are that the books call it one and that it stands: Rivendell, the
     * Shire's village, and Bree, which the catalogue has carried since the first act and no world has raised yet.
     * Gundabad is the fourth as of the owner's own list of visited builds: the hold is a town to a board rather than a
     * camp, and a board pointing a traveller at the pass's own road wants the mountain's name on it. Bucklebury is the
     * fifth, added on 28 November 2026 when its mustering hall was sited: the town east of the Brandywine raises itself
     * already, and a hall belongs to a town the catalogue knows. Michel Delving is the seventh, added on 4 December 2026
     * with the rest of the owner's walked list: the Shire's chief town had a pin for its cut and no name for a board.
     * Stoneyford is the ninth, added on 19 December 2026 as chapter three's village of Men east of Moria.
     */
    private static final Set<String> TOWNS = Set.of("hobbiton", "bucklebury", "bree", "micheldelving", "rivendell",
            "gundabad", "forsakeninn", "carndum", "stoneyford");

    /**
     * The towns a board may point at, in the order the catalogue names them.
     * <p>
     * Read from the catalogue rather than from the set, so the list an operator is offered is the order the names were
     * written in and a town added to the catalogue is offered in its place instead of at the end of a hash.
     */
    public static List<String> towns() {
        List<String> towns = new ArrayList<>(TOWNS.size());
        for (Name name : CATALOGUE) {
            if (TOWNS.contains(name.id())) towns.add(name.id());
        }
        return towns;
    }

    /** Whether this id is a town a board may point a traveller at, rather than country or a camp. */
    public static boolean isTown(String id) {
        return TOWNS.contains(id);
    }

    /**
     * How much ground a place needs before it is named: a circle has to be stood in, not built on, so
     * it asks the map for far less than a building does and is found far more often.
     */
    private static final int PLACE_GROUND = 5;
    /**
     * How far apart two names in the same world stand, in blocks: one cell of the map.
     * <p>
     * A country is a handful of cells, and every name in it is surveyed from the same anchor - the
     * middle of its cells - so the first cell that takes a five-block circle takes it for every name
     * in that country. Measured on the drawing, Rivendell, Elladan's camp and Barachen's fire all came
     * back inside one Trollshaw cell, fifty to a hundred and twenty blocks apart: three places a
     * player crosses in a minute, each announcing itself over the last. A name now refuses ground that
     * would crowd a name already written, and the search moves on to the next cell.
     */
    private static final int PLACE_SPACING = ArdaMap.CELL;
    /** How often a player's feet are looked at. A circle thirty blocks across cannot be crossed in one. */
    private static final int CHECK_INTERVAL = 20;
    /**
     * One name the world can be told about: the id its translation keys hang off, the country whose
     * ink it is written in - or none, for ground that belongs to nobody, which is written plainly
     * rather than being given to the nearest power - and whether the stone has anything to say here.
     * <p>
     * That last one is a mark rather than a list kept elsewhere, so ground is marked by the entry
     * that describes it: writing a place's sheet is what makes the beryl react to it, and a place
     * without a sheet is ground the stone has no opinion about.
     * <p>
     * The line under the name is not stored here because it is not a fact about the place: it is the
     * second translation key, {@code place.tolkienmobs.<id>.line}, so a name and what it is to the
     * people who live there are written together and read in the reader's own language.
     */
    public record Name(String id, @Nullable Alliance alliance, boolean beryl) {
        /** The key the place's name is written under. */
        public String key() {
            return "place.tolkienmobs." + id;
        }

        /** The key the stone's answer for this place is written under. */
        public String berylKey() {
            return key() + ".beryl";
        }

        /** The key the one line introducing it is written under. */
        public String lineKey() {
            return key() + ".line";
        }

        /** The ink its name is written in, which is its country's or nobody's. */
        public ChatFormatting ink() {
            return alliance == null ? ChatFormatting.WHITE : alliance.chat();
        }
    }

    /**
     * The names this world can have, in the order an operator reads them. The West's country, as the
     * campaign's first act walks it: the road the whole line starts on, the mounds its third page
     * ends at, and the places a player passes between them. The other two fronts are added here when
     * their lines are written, which is the same shape of work as a page.
     */
    private static final List<Name> CATALOGUE = List.of(
            new Name("greenway", Alliance.WEST, true),
            new Name("barrows", Alliance.WEST, true),
            new Name("hobbiton", Alliance.WEST, false),
            // The Eastfarthing's village east of the Brandywine, raised by its own pass: a name so a board may point at
            // it and so its mustering hall has a town to belong to. The stone has nothing to say here.
            new Name("bucklebury", Alliance.WEST, false),
            // Michel Delving, the Shire's chief town, named on 4 December 2026 from the owner's walked list: it had a
            // pin for its cut and no name at all, so a board could not point at it and its banner had nothing to say.
            // The ground a player is told about is the block he walked inside it (`Marks`), not the cut's corner.
            new Name("micheldelving", Alliance.WEST, false),
            new Name("bree", Alliance.WEST, false),
            new Name("weathertop", Alliance.WEST, true),
            // The inn on the East Road, east of the hill, and the village the owner placed on its ground: a town so a
            // board may point at it and so its name is announced as a traveller comes in. The stone has nothing to say
            // here - an inn is not ground the Enemy passed.
            new Name("forsakeninn", Alliance.WEST, false),
            new Name("ford", Alliance.WEST, true),
            new Name("tharbad", Alliance.WEST, true),
            new Name("rivendell", Alliance.WEST, false),
            new Name("thorenhad", Alliance.WEST, false),
            // The scout's camp the West walks to after the caves: south of the Great East Road, in
            // the same country as Thorenhad, and named rather than built for the same reason.
            new Name("barachen", Alliance.WEST, false),
            // Chapter one's three crags, named for the trolls the stone asks after - Bandrith, Hoklond and Sholdroth -
            // and Matuna's lair, the fourth. Each is cut rather than templated, so a build has no name to be
            // announced: these lines are what a banner at a cave door is written from. None of them is a town - a board
            // does not point a traveller at a cave - and the stone at each door names it on the travel list.
            new Name("bandrith", Alliance.WEST, false),
            new Name("hoklond", Alliance.WEST, false),
            new Name("sholdroth", Alliance.WEST, false),
            new Name("matuna", Alliance.WEST, false),
            // Chapter two, and the north: Glóin's camp at the east end of the pass out of the valley, the
            // old fortress the Dourhands hold and the vault on its eastern road, the dwarf-vault at the
            // source of the Bruinen where the key-stone was hidden, and the Witch-king's capital in Angmar
            // where the chapter ends.
            new Name("gloin", Alliance.WEST, false),
            // Page 27's ground, and the one place in the two chapters that had no name: the goblin caves a
            // walk north-east of the camp. A name rather than a build, since its cave is cut rather than
            // placed - but a name all the same, so a scout can stand at its door and /tmpin can be told.
            new Name("goblins", Alliance.WEST, false),
            new Name("gundabad", Alliance.WEST, false),
            new Name("vault", Alliance.WEST, false),
            new Name("keystone", Alliance.WEST, false),
            new Name("carndum", Alliance.WEST, false),
            // The High Fells of Rhudaur: the old tower set in the Misty Mountains' northern wall, named so a
            // traveller is told when they reach its snow shelf. The stone has nothing to say here.
            new Name("highfells", Alliance.WEST, false),
            // Chapter three, Fires in the South: the Rangers' refuge at Mitheithel, the village of
            // Stoneyford east of Moria, the Watchers at Moria's eastern gate, the dead stones on the low
            // ground north of Dol Guldur's keep, and the dwarf camp inside Moria. Their pins land when the
            // ground is scouted; until then the drawing places them in the countries below.
            new Name("mitheithel", Alliance.WEST, false),
            new Name("stoneyford", Alliance.WEST, false),
            new Name("watchers", Alliance.WEST, false),
            new Name("deadstones", Alliance.WEST, false),
            new Name("moriacamp", Alliance.WEST, false),
            new Name("oldforest", null, false)
    );

    /**
     * The countries the books give a name, for the names the map should not be free to put anywhere. A
     * village is a village wherever the drawing happens to have room for it, but the valley the Elves
     * keep is in the west of Eriador and a world that put it in the Harad would be a world with the
     * wrong map in it. Read only when a name is placed for the first time.
     */
    private static final Map<String, ArdaMap.Country> CANON = Map.ofEntries(
            // The valley is its own ground now: a floor cut into the Trollshaws' western edge at the feet
            // of the Misty Mountains, so the name is surveyed where the city stands rather than wherever
            // the hills around it happen to take a five-block circle. The cell the maps pinpoint it in is
            // unchanged - see CANON_CELL below - and the floor is laid out around that cell's own middle.
            Map.entry("rivendell", ArdaMap.Country.IMLADRIS),
            // Elladan's camp is a walk east of the valley, in the same hills rather than in the valley
            // itself, and named rather than built for that reason.
            Map.entry("thorenhad", ArdaMap.Country.TROLLSHAWS),
            // His fire is south of the road through the same country, not wherever the page was taken.
            Map.entry("barachen", ArdaMap.Country.TROLLSHAWS),
            // The crossing the beryl is carried to is below the valley and a walk down the road
            // from it, in the same hills, rather than wherever the page was taken.
            Map.entry("ford", ArdaMap.Country.TROLLSHAWS),
            // Glóin's camp stands on the Gladden side of the High Pass, which is where its own pin puts it.
            Map.entry("gloin", ArdaMap.Country.GLADDEN),
            // The goblin caves are the pass's own country, north-east along the same range the camp is in.
            Map.entry("goblins", ArdaMap.Country.HITHAEGLIR),
            // Gundabad is its own country in the drawing now - the massif at the range's northern end - so
            // the fortress is surveyed on the mountain the notes name rather than anywhere along the range.
            Map.entry("gundabad", ArdaMap.Country.GUNDABAD),
            Map.entry("vault", ArdaMap.Country.HITHAEGLIR),
            // The key-stone's vault is the dwarves' cave beside Gundabad, in the same range.
            Map.entry("keystone", ArdaMap.Country.HITHAEGLIR),
            // Carn Dûm is the capital of Angmar, and Angmar is a country the drawing already has.
            Map.entry("carndum", ArdaMap.Country.ANGMAR),
            // The High Fells sit in the northern Misty Mountains.
            Map.entry("highfells", ArdaMap.Country.HITHAEGLIR),
            // Chapter three's fallback countries, used only until a scout pins the ground.
            Map.entry("mitheithel", ArdaMap.Country.EREGION),
            Map.entry("stoneyford", ArdaMap.Country.LORINAND),
            Map.entry("watchers", ArdaMap.Country.HITHAEGLIR),
            Map.entry("deadstones", ArdaMap.Country.MIRKWOOD_SPOOKY),
            Map.entry("moriacamp", ArdaMap.Country.HITHAEGLIR));

    /**
     * The cell of the drawing a name the maps pinpoint is asked for in, as {column, row}.
     * <p>
     * A country is six cells and a name is a walk, so the country alone is not enough to place one: the
     * valley is at the north-western corner of the Trollshaws with the mountains behind it, Elladan's
     * camp is a walk east of it, and Barachen's fire is south of the road below both. Asking for the
     * country's middle put all three in one cell, and then in whichever cells the spacing rule could
     * reach - which had Elladan's camp north-west of the valley it is supposed to be east of.
     */
    private static final Map<String, int[]> CANON_CELL = Map.of(
            "rivendell", new int[]{18, 12},
            "thorenhad", new int[]{19, 13},
            "barachen", new int[]{18, 14},
            // The ford is south-west of the valley: down the road, off it, and over the water.
            "ford", new int[]{17, 13});

    /**
     * One place as this world has it: which of the catalogue it is, the dimension it stands in, the
     * point its circle is drawn around, and how wide that circle is.
     */
    public record Place(String id, ResourceKey<Level> dimension, BlockPos centre, int radius) {
        static final Codec<Place> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("id").forGetter(Place::id),
                ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(Place::dimension),
                BlockPos.CODEC.fieldOf("centre").forGetter(Place::centre),
                Codec.INT.optionalFieldOf("radius", DEFAULT_RADIUS).forGetter(Place::radius)
        ).apply(instance, Place::new));
    }

    /** Where each place of the catalogue has been set in this world, by id. */
    private static final Map<String, Place> PLACED = new LinkedHashMap<>();
    /** What each player has already been shown, by their id. */
    private static final Map<UUID, Set<String>> SEEN = new HashMap<>();
    /** What {@link #instance} answers with when there is no server to hold a file. */
    private static final Places NO_SERVER = new Places(false);

    private static final Codec<Places> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Place.CODEC.listOf().optionalFieldOf("places", List.of()).forGetter(Places::placeList),
            Seen.CODEC.listOf().optionalFieldOf("seen", List.of()).forGetter(Places::seenList)
    ).apply(instance, Places::from));

    public static final SavedDataType<Places> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", SAVE_DATA_NAME), Places::new, CODEC);

    /**
     * A world with no places file starts from nothing named. These maps are static, so a player who
     * leaves one world and opens another in the same session would otherwise carry the first world's
     * towns and sightings into the second - the same trap the campaign's own file had to clear.
     */
    private Places() {
        this(true);
    }

    /** A stand-in for a level with no server behind it, which neither reads nor clears anything. */
    private Places(boolean fresh) {
        super();
        if (fresh) {
            PLACED.clear();
            SEEN.clear();
        }
    }

    // ---- the catalogue ----

    /** Every name this world can have, in the order they are listed. */
    public static List<Name> catalogue() {
        return CATALOGUE;
    }

    /** The name with this id, or null when the catalogue has no such place. */
    @Nullable
    public static Name known(String id) {
        for (Name name : CATALOGUE) {
            if (name.id().equals(id)) return name;
        }
        return null;
    }

    // ---- placing ----

    /** Sets a place at a point, replacing it if this world already had one of that name. */
    public static Place set(ServerLevel level, String id, BlockPos centre, int radius) {
        Places store = instance(level);
        Place place = new Place(id, level.dimension(), centre, Math.max(1, radius));
        PLACED.put(id, place);
        store.setDirty();
        return place;
    }

    /** Takes a place out of this world, and answers whether there was one to take out. */
    public static boolean remove(Level level, String id) {
        Places store = instance(level);
        if (PLACED.remove(id) == null) return false;
        store.setDirty();
        return true;
    }

    /** Where this world has put a place, or null when it has not been set here yet. */
    @Nullable
    public static Place place(Level level, String id) {
        instance(level);
        return PLACED.get(id);
    }

    /**
     * A place this world has named, naming it first if it never was.
     * <p>
     * A placement has always been an operator's to make - somebody stands where a place ought to be and
     * says so - and that is the right way to put Weathertop where Weathertop belongs. What it is not is
     * a thing the campaign can wait on: a walk page is handed by a herald, and a page whose ground this
     * world has never named is a page nobody can finish, so a front that needs one stops at it for good.
     * The catalogue's names are ground the map already draws, so the map is asked where one of them would
     * stand - the same pick a structure gets, made in the country the drawing puts it - and the answer is
     * written down as a placement. The banner then fires on arrival exactly as it does at a hand-placed
     * one, and a world where somebody has already placed it is left alone.
     *
     * @return the place, or null when the catalogue has no such name or the map draws no ground for it
     */
    @Nullable
    public static Place ensure(ServerPlayer player, String id, int radius) {
        Place existing = place(player.level(), id);
        if (existing != null) return existing;
        // A name is written on Arda's ground and nowhere else. The overworld is left to vanilla's own
        // generation and holds no campaign: no places to be told about, no pages to walk, no building
        // to be raised in it.
        if (!TolkienDimensions.ARDA.equals(player.level().dimension())) return null;
        Name name = known(id);
        if (name == null || !(player.level() instanceof ServerLevel level)) return null;
        radius = RADII.getOrDefault(id, radius);
        // A name scouted on real ground stands where the scout stood, whatever the drawing would have
        // picked: the ground was walked before the name was written, so there is nothing left to ask
        // the survey. It is also the only way a name stands in a country the map never paints - the
        // valley is pinned this way, since no column of the drawing samples as IMLADRIS until the city
        // is built. The mark walked at a build's own door is that same answer and comes first, so a page and
        // a banner cannot be drawn round a pin the build was only planted from.
        BlockPos scouted = knownGround(player.level(), id);
        if (scouted != null) return set(level, id, scouted, radius);
        // A name is written where the drawing puts it, and the drawing's pick inside a cell is fixed
        // by the cell and the name, so a place needs no distance of its own: two players asking for the
        // same name are sent to the same ground wherever they were standing when they asked. A name the
        // books give a country is asked for in that country's own middle instead, so it lands in the part
        // of the map it belongs to rather than the part of the map the asker happens to be in.
        ArdaMap.Country home = CANON.get(id);
        Predicate<BlockPos> apart = clearOfPlaces(level);
        // A name the maps pinpoint is asked for its own cell first, and only a cell that will not take
        // it falls back to the country-wide search - ground under a mountain is not ground a name can
        // be written on, and a page that names one has to be completable.
        int[] cell = home == null ? null : CANON_CELL.get(id);
        if (cell != null) {
            ArdaSurvey.Ground pinned = ArdaSurvey.find(level, ArdaMap.centreOf(cell[0], cell[1]),
                    home::equals, PLACE_GROUND, PLACE_GROUND, id.hashCode(), 0, ArdaMap.CELL / 2, apart);
            if (pinned != null) return set(level, id, pinned.centre(), radius);
        }
        ArdaSurvey.Ground ground = home == null
                ? ArdaSurvey.find(level, player.blockPosition(),
                        ArdaMap.Country::land, PLACE_GROUND, PLACE_GROUND, id.hashCode(), 0, 0, apart)
                : ArdaSurvey.find(level, ArdaMap.anchor(home), home::equals,
                        PLACE_GROUND, PLACE_GROUND, id.hashCode(), 0, 0, apart);
        if (ground == null) return null;
        return set(level, id, ground.centre(), radius);
    }

    /**
     * Ground that is {@link #PLACE_SPACING} away from every name this world has already written. Asked
     * of the survey rather than of the answer, so a name that would crowd another sends the search on
     * to the next cell instead of taking the first spot and being moved afterward.
     */
    private static Predicate<BlockPos> clearOfPlaces(Level level) {
        return spot -> {
            for (Place place : PLACED.values()) {
                if (!place.dimension().equals(level.dimension())) continue;
                long dx = place.centre().getX() - (long) spot.getX();
                long dz = place.centre().getZ() - (long) spot.getZ();
                if (dx * dx + dz * dz < (long) PLACE_SPACING * PLACE_SPACING) return false;
            }
            return true;
        };
    }

    /**
     * The towns this world has actually stood, in the catalogue's order.
     * <p>
     * A board points at ground, not at a list: a town the drawing names but no world has raised is a board with a
     * distance to nowhere, so only the placed ones are offered. This is what makes a board worth a hand at last - it
     * used to offer every planted place in the catalogue, which is how a village's board came to offer a barrow.
     */
    public static List<Place> towns(Level level) {
        instance(level);
        List<Place> towns = new ArrayList<>();
        for (Name name : CATALOGUE) {
            if (!TOWNS.contains(name.id())) continue;
            Place place = PLACED.get(name.id());
            if (place != null) towns.add(place);
        }
        return towns;
    }

    /**
     * The block a town's banner is drawn round, where the town has an arrival point of its own.
     * <p>
     * A mark is where a player is set down inside a build, which is the right centre for a jump and a board and the
     * wrong one for the Shire: its village is entered through the portal in the overworld, and a circle drawn round
     * the mark inside the village does not reach the crossing. Measured 20 November, the mark at -150, 114, -382 stands
     * four hundred blocks from the doorway at -470, 97, -123 - further than the town's own radius - so the first thing
     * a traveller does in Arda, stepping out of that doorway, was the one place the Shire was never announced. The
     * crossing is the same constant the portal itself crosses at, so the banner and the doorway cannot drift apart.
     * <p>
     * Bucklebury is walked into rather than stepped out of, and its pin is the cut's own low corner, 250 blocks from
     * the gate the bridge road arrives on: a circle drawn there reaches that road and stops 200 blocks short of the
     * town's east edge. So its name is drawn at the middle of the footprint, the point the map already writes it at,
     * from which every block of the town and every road into it is inside the circle - the gate at 1379, -3183 is 264
     * blocks away, so a traveller is announced as they step onto it, and the town's own halls are 85 and 163.
     */
    private static final Map<String, BlockPos> ANNOUNCE = Map.of(
            "hobbiton", ArdaMap.hobbitonGate(),
            "bucklebury", ArdaMap.buckleburyCentre());

    /**
     * The places that are a build's own rather than the drawing's, keyed to the pin the build is planted from.
     * <p>
     * The three crags and Matuna's lair are cut by the pack rather than named by the books, so each has a line of its
     * own in the catalogue and no pin under its own name: the ground a banner is drawn round is the block the owner
     * walked at that build's way in, which {@link Marks} keeps under the template's key.
     */
    private static final Map<String, String> AT_BUILD = Map.of(
            "bandrith", Sites.TROLL_CAVE,
            "hoklond", Sites.TROLL_CAVE_2,
            "sholdroth", Sites.TROLL_CAVE_3,
            "matuna", Sites.TROLL_CAVE_4);

    /**
     * The ground a place is stood on where the pack knows it: the block a hand walked at its way in.
     * <p>
     * A mark outranks a pin here as it does for a jump, because the two are different blocks: a pin is the corner a
     * template is planted from, so a banner drawn round it fires at a wall, while the mark is the doorway or the ground
     * outside it - the same block {@code /tmtp} puts a caller on. A name the pack knows neither of answers null, and
     * the drawing is left to place it.
     */
    @Nullable
    private static BlockPos knownGround(Level level, String id) {
        String build = AT_BUILD.getOrDefault(id, id);
        BlockPos marked = Marks.at(build);
        if (marked != null) return marked;
        return Pins.at(level, build);
    }

    /**
     * The names stood where the pack knows their ground, with no player to ask.
     * <p>
     * {@link #ensure} is the campaign's way of naming ground a page needs, and it needs somebody standing there to ask
     * with. A build is not that: the village stands at a corner the code knows and a crag at a block the owner walked,
     * so the start of the world stands every name that has ground of its own - a name with none is ground the drawing
     * has to be asked about, and the drawing is only asked when somebody is there to be told.
     * <p>
     * The block a name is stood on is the block its banner is drawn round, so it is the block {@code /tmtp} puts a
     * caller on: the mark the owner walked at the way in, before the pin the build was planted from. A circle drawn
     * round a pin is a circle round a wall. A name already standing at its ground is left alone; one standing where the
     * ground has since been walked again is re-stood, because the circle is this code's rather than a scout's.
     */
    public static void standPlaces(ServerLevel level) {
        for (Name name : CATALOGUE) {
            String id = name.id();
            BlockPos ground = ANNOUNCE.get(id);
            if (ground == null) ground = knownGround(level, id);
            if (ground == null) continue;
            int radius = TOWNS.contains(id) ? TOWN_RADIUS : RADII.getOrDefault(id, DEFAULT_RADIUS);
            Place existing = place(level, id);
            if (existing != null && existing.centre().equals(ground) && existing.radius() == radius) continue;
            set(level, id, ground, radius);
        }
    }

    /** Every place this world has set, in the catalogue's order. */
    public static List<Place> placed(Level level) {
        instance(level);
        return List.copyOf(PLACED.values());
    }

    /**
     * The place a player is standing in, or null when they are between places. Where two overlap the
     * smaller wins, so the village is read rather than the country it sits in.
     */
    @Nullable
    public static Place at(ServerPlayer player) {
        instance(player.level());
        ResourceKey<Level> here = player.level().dimension();
        Place best = null;
        for (Place place : PLACED.values()) {
            if (!place.dimension().equals(here)) continue;
            double reach = place.radius();
            if (place.centre().distToCenterSqr(player.position()) > reach * reach) continue;
            if (best == null || place.radius() < best.radius()) best = place;
        }
        return best;
    }

    // ---- being told ----

    /**
     * Looks at where a player's feet are, and introduces them to the place they have just come into
     * if they have never been introduced to it. Called from the server's player tick, so it costs a
     * distance check a second per player and nothing at all when nothing is named.
     */
    public static void tick(ServerPlayer player) {
        if (player.tickCount % CHECK_INTERVAL != 0) return;
        // Everything the clock drives - the names being announced, the ground being watched for a
        // page, a site being raised - belongs to Arda. A player in the overworld is in vanilla's
        // world, and vanilla's world is not where this campaign happens.
        if (!TolkienDimensions.ARDA.equals(player.level().dimension())) return;
        // A page that asks to be walked somewhere is settled by the ground under the player's
        // feet, so it is looked at on the clock that already measures where they are standing.
        // Built ground is built on the same clock: close enough to see it is close enough for the
        // chunk to be loaded, so nothing is raised into ground nobody is looking at.
        Sites.tick(player);
        QuestLedger.checkArrival(player);
        Place here = at(player);
        if (here == null) return;
        if (!markSeen(player, here.id())) return;
        announce(player, here);
    }

    /**
     * Notes that a player has been shown a place, and answers whether this was the first time. A
     * sighting is written down the same tick the banner is sent, so a player who logs out inside a
     * town is not told about it again next time they log in.
     */
    private static boolean markSeen(ServerPlayer player, String id) {
        Places store = instance(player.level());
        Set<String> seen = SEEN.computeIfAbsent(player.getUUID(), ignored -> new HashSet<>());
        if (!seen.add(id)) return false;
        store.setDirty();
        return true;
    }

    /** Forgets every place a player has been shown, so a test can walk the same road twice. */
    public static int forget(ServerPlayer player) {
        Places store = instance(player.level());
        Set<String> seen = SEEN.remove(player.getUUID());
        if (seen == null || seen.isEmpty()) return 0;
        store.setDirty();
        return seen.size();
    }

    /**
     * Introduces a place: the name over the line, both bold and italic, the name in the ink of
     * whoever holds the ground and the line in the plain white of a subtitle, and the command blocks'
     * own timing in front of both.
     */
    private static void announce(ServerPlayer player, Place place) {
        Name name = known(place.id());
        // A place set by a pack under an id this build has no words for is a placement looking for
        // words rather than a banner worth showing.
        if (name == null) return;
        Component title = Component.translatable(name.key())
                .withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC, name.ink());
        Component line = Component.translatable(name.lineKey())
                .withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC);
        player.connection.send(new ClientboundSetTitlesAnimationPacket(FADE_IN, STAY, FADE_OUT));
        player.connection.send(new ClientboundSetSubtitleTextPacket(line));
        player.connection.send(new ClientboundSetTitleTextPacket(title));
    }

    /**
     * Whether the player is carrying the beryl, which is what asks the stone its question. Read by
     * the campaign too, because the page the stone is lent on is only finished by a hand holding
     * it: the ground answers the stone, and there is nothing to answer without one.
     */
    public static boolean carriesBeryl(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(TolkienItems.ITEM_BERYL.get())) return true;
        }
        return false;
    }

    /**
     * What the stone has to say about the ground a player is standing on, or null where that ground
     * has no answer written - most of the world does not, and a stone that spoke everywhere would be a
     * map rather than a stone. Read when the beryl is held up, which is the only way to ask it: a line
     * that arrives by itself is the ground talking, not the stone.
     */
    @Nullable
    public static MutableComponent readingAt(ServerPlayer player) {
        Place here = at(player);
        if (here == null) return null;
        Name name = known(here.id());
        if (name == null || !name.beryl()) return null;
        return Component.translatable(name.berylKey()).withStyle(ChatFormatting.ITALIC);
    }

    // ---- plumbing ----

    private static Places instance(Level level) {
        if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            ServerLevel overworld = serverLevel.getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) return overworld.getDataStorage().computeIfAbsent(TYPE);
        }
        return NO_SERVER;
    }

    private List<Place> placeList() {
        return List.copyOf(PLACED.values());
    }

    private List<Seen> seenList() {
        List<Seen> entries = new ArrayList<>(SEEN.size());
        for (Map.Entry<UUID, Set<String>> row : SEEN.entrySet()) {
            entries.add(new Seen(row.getKey(), List.copyOf(row.getValue())));
        }
        return entries;
    }

    private static Places from(List<Place> places, List<Seen> seen) {
        PLACED.clear();
        SEEN.clear();
        for (Place place : places) {
            PLACED.put(place.id(), place);
        }
        for (Seen entry : seen) {
            SEEN.put(entry.player(), new HashSet<>(entry.places()));
        }
        // Read without clearing: the maps were just filled from the file.
        return new Places(false);
    }

    /** One player's sightings, as a file holds them. */
    private record Seen(UUID player, List<String> places) {
        static final Codec<Seen> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("player").forGetter(Seen::player),
                Codec.STRING.listOf().optionalFieldOf("places", List.of()).forGetter(Seen::places)
        ).apply(instance, Seen::new));
    }
}
