package com.greatorator.tolkienmobs;

import com.greatorator.tolkienmobs.init.TolkienEntities;
import com.greatorator.tolkienmobs.util.pipeweed.PipeweedStrain;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The mod's settings, in one file, split into what the server owns and what the client owns.
 *
 * <p>The split is by who reads the value, not by who can change it. Everything under
 * {@code [server]} decides what happens in the world - what spawns, what can be crafted, what the
 * milestones charge - so on a dedicated server it is that server's copy of the file that governs
 * play. Everything under {@code [client]} is read by the client that has it open: the two fell
 * beast wind volumes are heard by each listener from their own settings, so a player can turn them
 * down without touching the server's file.
 */
@EventBusSubscriber(modid = TolkienMobsMain.MODID)
public class TolkienMobsConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    /** The mod's own namespace, which is what marks an id as one of ours. */
    private static final String MODID = TolkienMobsMain.MODID;

    /* Server: the world's own settings. */
    private static final ModConfigSpec.BooleanValue DISABLE_ALL_MOBS;
    private static final ModConfigSpec.BooleanValue DISABLE_ALL_BLOCKS;
    private static final ModConfigSpec.BooleanValue DISABLE_ALL_ITEMS;
    private static final ModConfigSpec.BooleanValue FAKE_PLAYER;
    private static final ModConfigSpec.BooleanValue AUTO_USE;
    private static final ModConfigSpec.BooleanValue HOBBIT_GROWTH;
    private static final ModConfigSpec.IntValue PICKUP_RANGE;
    private static final ModConfigSpec.IntValue GROWTH_RANGE;
    private static final ModConfigSpec.IntValue GROW_TIMER;
    private static final ModConfigSpec.IntValue TRINKET_REPAIR_AMOUNT;
    private static final ModConfigSpec.IntValue REGION_WEIGHT;

    /* Client: the settings a listener keeps for themselves. */
    private static final ModConfigSpec.DoubleValue FELLBEAST_DIVE_WIND_VOLUME;
    private static final ModConfigSpec.DoubleValue FELLBEAST_DIVE_WIND_PITCH;
    private static final ModConfigSpec.BooleanValue QUEST_BADGE;

    /* Server: the backpack's magnet, the camo spawner's defaults and the two crafting times. */
    private static final ModConfigSpec.IntValue MAGNET_IRON_RANGE;
    private static final ModConfigSpec.IntValue MAGNET_GOLD_RANGE;
    private static final ModConfigSpec.IntValue MAGNET_MITHRIL_RANGE;
    private static final ModConfigSpec.IntValue SPAWNER_ACTIVATION_RANGE;
    private static final ModConfigSpec.IntValue SPAWNER_SPAWN_RANGE;
    private static final ModConfigSpec.IntValue SPAWNER_SPAWN_COUNT;
    private static final ModConfigSpec.IntValue SPAWNER_MAX_CLUSTER;
    private static final ModConfigSpec.IntValue SPAWNER_CLUSTER_RANGE;
    private static final ModConfigSpec.IntValue SPAWNER_MIN_DELAY;
    private static final ModConfigSpec.IntValue SPAWNER_MAX_DELAY;
    private static final ModConfigSpec.IntValue TRINKET_CRAFT_TIME;
    private static final ModConfigSpec.IntValue FIREPLACE_CRAFT_TIME;
    private static final ModConfigSpec.BooleanValue RAISE_SHIRE_ON_START;
    private static final ModConfigSpec.BooleanValue DRESS_SHIRE_RING;

    /* Server: the pipe's own numbers - how long a draw takes and what each strain's smoke leaves behind. */
    private static final ModConfigSpec.IntValue PIPE_DRAW_TICKS;
    private static final ModConfigSpec.IntValue PIPE_MIN_DRAW_TICKS;
    private static final ModConfigSpec.IntValue PIPE_COOLDOWN_TICKS;
    private static final ModConfigSpec.IntValue PIPEWEED_LONGBOTTOM_DURATION;
    private static final ModConfigSpec.IntValue PIPEWEED_OLD_TOBY_DURATION;
    private static final ModConfigSpec.IntValue PIPEWEED_SOUTHLINCH_DURATION;

    /* Server: the milestone and the fell beast, which read their own copies of these. */
    public static final ModConfigSpec.IntValue MINIMUM_TICK_SPEED;
    public static final ModConfigSpec.IntValue DISTANCE_COST;
    public static final ModConfigSpec.IntValue DIMENSION_COST;
    public static final ModConfigSpec.BooleanValue PAYMENT_TYPE;
    public static final ModConfigSpec.ConfigValue<String> PAYMENT_ITEM;
    private static final ModConfigSpec.IntValue HOME_RADIUS;
    private static final ModConfigSpec.DoubleValue FELLBEAST_WINGBEAT_VOLUME;
    private static final ModConfigSpec.IntValue FELLBEAST_WINGBEAT_INTERVAL;
    private static final ModConfigSpec.IntValue FELLBEAST_DIVE_ANGLE;

    /* The headings the switches are grouped under, which are the mod's own families of mobs. */
    private static final String AMBIENT = "Ambient mobs";
    private static final String PASSIVE = "Passive mobs";
    private static final String NPCS = "NPCs";
    private static final String HOSTILE = "Hostile mobs";
    private static final String BOSSES = "Boss mobs";

    /**
     * Every mob the mod registers, in the order it registers them: the config key, the entity id path
     * the switch stands for, the name its comment shows, and the group of mobs its comment sits under.
     *
     * <p>The table is written out rather than read off the entity registry, because the file is built
     * while the mod is still being constructed - the mod's entities are not in that registry yet, and
     * a display name would have to come from a language file that is not loaded this early either.
     * The log names any mob that has no line here, so the table and the entities cannot drift apart
     * unnoticed.
     */
    private static final List<MobToggle> MOB_TOGGLES = List.of(
            new MobToggle("enableGecko", "entityttmgecko", "Gecko", AMBIENT),
            new MobToggle("enableRat", "entityttmrat", "Rat", AMBIENT),
            new MobToggle("enableSquirrel", "entityttmsquirrel", "Squirrel", AMBIENT),
            new MobToggle("enableFrog", "entityttmfrog", "Frog", AMBIENT),
            new MobToggle("enableThrush", "entityttmthrush", "Thrush", AMBIENT),
            new MobToggle("enableCrebain", "entityttmcrebain", "Crebain", AMBIENT),
            new MobToggle("enableMidgeFly", "entityttmswarm", "MidgeFly", AMBIENT),
            new MobToggle("enableGreatEagle", "entityttmgreateagle", "Great Eagle", AMBIENT),
            new MobToggle("enableAuroch", "entityttmauroch", "Auroch", PASSIVE),
            new MobToggle("enableMumakil", "entityttmmumakil", "Mumakil", PASSIVE),
            new MobToggle("enableBattleGoat", "entityttmgoat", "Battle Goat", PASSIVE),
            new MobToggle("enableNazgulSteed", "entityttmnazgulsteed", "Nazgul Steed", PASSIVE),
            new MobToggle("enableShadowfax", "entityttmshadowfax", "Shadowfax", PASSIVE),
            new MobToggle("enableGollum", "entityttmgollum", "Gollum", PASSIVE),
            new MobToggle("enableIstari", "entityttmistari", "Istari", PASSIVE),
            new MobToggle("enableHuman", "entityttmhuman", "Human", NPCS),
            new MobToggle("enableDwarf", "entityttmdwarf", "Dwarf", NPCS),
            new MobToggle("enableElf", "entityttmelves", "Elf", NPCS),
            new MobToggle("enableHobbit", "entityttmhobbit", "Hobbit", NPCS),
            new MobToggle("enableSouthronTrader", "entityttmsouthron", "Southron trader", NPCS),
            new MobToggle("enableOrcTrader", "entityttmorc_trader", "Orc Trader", NPCS),
            new MobToggle("enableOrc", "entityttmorc", "Orc", NPCS),
            new MobToggle("enableSouthron", "entityttmsouthron_npc", "Southron villager", NPCS),
            new MobToggle("enableFactionVendor", "entityttmfactionvendor", "Faction Envoy", NPCS),
            new MobToggle("enableBarrowWight", "entityttmbarrow", "Barrow Wight", HOSTILE),
            new MobToggle("enableOathBreaker", "entityttmoathbreaker", "Oath Breaker", HOSTILE),
            new MobToggle("enableFellSpirit", "entityttmfellspirit", "Fell Spirit", HOSTILE),
            new MobToggle("enableEnragedFellSpirit", "entityttmenragedfellspirit", "Enraged Fell Spirit", HOSTILE),
            new MobToggle("enableBrigand", "entityttmbrigand", "Brigand", HOSTILE),
            new MobToggle("enableHaradrim", "entityttmharadrim", "Haradrim", HOSTILE),
            new MobToggle("enableFactionGuard", "entityttmfactionguard", "Alliance Guard", HOSTILE),
            new MobToggle("enableRomieWalker", "entityttmromiewalker", "Romie Walker", HOSTILE),
            new MobToggle("enableMimicChest", "entityttmmimicchest", "Mimic Chest", HOSTILE),
            new MobToggle("enableMordorOrc", "entityttmmordororc", "Mordor Orc", HOSTILE),
            new MobToggle("enableUrukHai", "entityttmurukhai", "Uruk Hai", HOSTILE),
            new MobToggle("enableDuergar", "entityttmduergar", "Duergar", HOSTILE),
            new MobToggle("enableGoblin", "entityttmgoblin", "Goblin", HOSTILE),
            new MobToggle("enableMirkwoodSpider", "entityttmmirkwoodspider", "Mirkwood Spider", HOSTILE),
            new MobToggle("enableRockGolem", "entityttmrockgolem", "Rock Golem", HOSTILE),
            new MobToggle("enableHuron", "entityttmhuron", "Huron", HOSTILE),
            new MobToggle("enableMinotaur", "entityttmminotaur", "Minotaur", HOSTILE),
            new MobToggle("enableDeepclaw", "entityttmdeepclaw", "Deepclaw", HOSTILE),
            new MobToggle("enableCaveTroll", "entityttmtroll", "Cave Troll", HOSTILE),
            new MobToggle("enableTreeEnt", "entityttmtreeent", "Tree Ent", HOSTILE),
            new MobToggle("enableSwampHag", "entityttmswamphag", "Swamp Hag", HOSTILE),
            new MobToggle("enableWarg", "entityttmwarg", "Warg", HOSTILE),
            new MobToggle("enableElementalGolem", "entityttmelementalgolem", "Elemental Golem", HOSTILE),
            new MobToggle("enableNazgul", "entityttmnazgul", "Nazgul", HOSTILE),
            new MobToggle("enableGoblinKing", "entityttmgoblinking", "Goblin King", BOSSES),
            new MobToggle("enableBalrog", "entityttmbalrog", "Balrog", BOSSES),
            new MobToggle("enableShelob", "entityttmshelob", "Shelob", BOSSES),
            new MobToggle("enableWitchKing", "entityttmwitchking", "Witch King of Angmar", BOSSES),
            new MobToggle("enableWatcher", "entityttmwatcher", "Watcher of the Water", BOSSES),
            new MobToggle("enableMithrilGolem", "entityttmmithrilgolem", "Mithril Golem", BOSSES),
            new MobToggle("enableMorgulIronGolem", "entityttmmorgulirongolem", "Morgul Iron Golem", BOSSES),
            new MobToggle("enableGwahir", "entityttmgwahir", "Gwahir, Lord of the Eagles", BOSSES),
            new MobToggle("enableFellBeast", "entityttmfellbeast", "Fell Beast", BOSSES),
            new MobToggle("enableDragonWight", "entityttmdragonwight", "Dragon Wight", BOSSES));

    /** The switches, in the order the file lists them, each beside the entity id it stands for. */
    private static final List<MobSwitch> MOB_SWITCHES = new ArrayList<>();

    /** The work the mod offers until a pack writes its own, by registry name. */
    private static final List<String> DEFAULT_FETCH = List.of(
            "minecraft:wheat",
            "minecraft:bread",
            "minecraft:leather",
            "minecraft:coal",
            "minecraft:string",
            "minecraft:bone",
            "minecraft:iron_ingot",
            "tolkienmobs:leather_mumakil",
            "tolkienmobs:item_blankpaper");

    private static final List<String> DEFAULT_HUNT = List.of(
            "tolkienmobs:entityttmgoblin",
            "tolkienmobs:entityttmwarg",
            "tolkienmobs:entityttmmirkwoodspider",
            "minecraft:zombie",
            "minecraft:skeleton",
            "minecraft:spider");

    private static final List<String> DEFAULT_REWARDS = List.of(
            "tolkienmobs:food_lembas",
            "tolkienmobs:food_cram",
            "tolkienmobs:item_blankpaper",
            "tolkienmobs:leather_mumakil",
            "minecraft:iron_ingot");

    // The quest pool: one table per thing a giver hands out and one setting per number it uses. The
    // tables hold registry names rather than objects so a pack can put work to its own items and mobs
    // without touching the mod; a name nothing answers to makes work nobody can finish rather than
    // crashing, which is why the ids are only ever parsed when a quest is read.
    private static final ModConfigSpec.DoubleValue QUEST_FACTION_CHANCE;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUEST_FETCH_ITEMS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUEST_HUNT_MOBS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUEST_REWARD_ITEMS;
    private static final ModConfigSpec.ConfigValue<String> QUEST_COIN_ITEM;
    private static final ModConfigSpec.IntValue QUEST_FACTION_GOAL_MIN;
    private static final ModConfigSpec.IntValue QUEST_FACTION_GOAL_MAX;
    private static final ModConfigSpec.IntValue QUEST_FETCH_GOAL_MIN;
    private static final ModConfigSpec.IntValue QUEST_FETCH_GOAL_MAX;
    private static final ModConfigSpec.IntValue QUEST_HUNT_GOAL_MIN;
    private static final ModConfigSpec.IntValue QUEST_HUNT_GOAL_MAX;
    private static final ModConfigSpec.IntValue QUEST_STANDING_BASE;
    private static final ModConfigSpec.IntValue QUEST_STANDING_PER_GOAL;
    private static final ModConfigSpec.IntValue QUEST_COIN_BASE;
    private static final ModConfigSpec.IntValue QUEST_COIN_SPREAD;
    private static final ModConfigSpec.IntValue QUEST_COIN_PER_GOAL;
    private static final ModConfigSpec.DoubleValue QUEST_GOODS_CHANCE;
    private static final ModConfigSpec.IntValue QUEST_GOODS_MIN;
    private static final ModConfigSpec.IntValue QUEST_GOODS_MAX;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUEST_GIVER_NAMES;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUEST_GIVER_TITLES;
    /** How long a giver holding an unaccepted offer stands in the world, in minutes; nought keeps them. */
    private static final ModConfigSpec.IntValue QUEST_GIVER_LIFETIME;


    static final ModConfigSpec SPEC;

    static {
        BUILDER.comment("What the world does. A dedicated server reads its own copy of these; the values here",
                        "are the ones in play for every player on it.")
                .push("server");

        // The content switches. Nothing can be pulled back out of the registries once the game is
        // running, so these act on the paths that hand content out: a mob is refused where it enters
        // the world, and a block or an item is taken out of the creative tabs and the recipes.
        BUILDER.comment("Whether the mod's mobs may enter the world at all. The master switch comes first, then one",
                        "switch for each of the mod's mobs, grouped as the mod registers them: true lets a mob in as",
                        "it always did, false keeps that one mob out. The master overrides them all.")
                .push("mobs");
        DISABLE_ALL_MOBS = BUILDER
                .comment("Stops every Tolkien mob from entering the world: they no longer spawn, a spawn egg for",
                        "one does nothing, and summoning one is refused. Mobs already in a world stay where they",
                        "are until they leave it, so this is not a way to clear a world of them. This switch",
                        "overrides every per-mob switch below it (Default false)")
                .define("disableAllMobs", false);
        // Each family of mobs gets a heading of its own, written as the first line of the comment on the
        // first switch below it - the file has no other way to carry a comment that belongs to no entry.
        String group = "";
        for (MobToggle mob : MOB_TOGGLES) {
            List<String> lines = new ArrayList<>(2);
            if (!mob.group().equals(group)) {
                group = mob.group();
                lines.add(group);
            }
            lines.add("The " + mob.label() + " (`" + MODID + ":" + mob.path() + "`)");
            MOB_SWITCHES.add(new MobSwitch(mob.path(),
                    BUILDER.comment(lines.toArray(String[]::new)).define(mob.key(), true)));
        }
        BUILDER.pop();

        BUILDER.comment("Whether the mod hands out the blocks it adds.").push("blocks");
        DISABLE_ALL_BLOCKS = BUILDER
                .comment("Takes the mod's blocks out of the creative tabs and stops the recipes that make them",
                        "from making them. Blocks already in a world, in a chest or in a player's hands stay as",
                        "they are, and the recipes that produce the mod's items from its blocks still work",
                        "(Default false)")
                .define("disableAllBlocks", false);
        BUILDER.pop();

        BUILDER.comment("Whether the mod hands out the items it adds.").push("items");
        DISABLE_ALL_ITEMS = BUILDER
                .comment("The same for every item the mod adds, block items included. This covers the mod's own",
                        "recipes and any other pack's recipe that produces one of its items (Default false)")
                .define("disableAllItems", false);
        BUILDER.pop();

        BUILDER.comment("The mod's own rules for how often things happen.").push("gameplay");
        FAKE_PLAYER = BUILDER
                .comment("Skip fake players, such as deployers, when Hallowed Earth damages the undead, so a farm built on it is not eaten by its own machine (Default true)")
                .define("disableFakePlayer", true);
        AUTO_USE = BUILDER
                .comment("If enabled, players automatically attempt to use sleeping bags when placed.")
                .define("autoUse", true);
        HOBBIT_GROWTH = BUILDER
                .comment("Turns off abilities for the Hobbit Growth Ring if enabled")
                .define("disableHobbitGrowth", false);
        PICKUP_RANGE = BUILDER
                .comment("Range of pickup for Hobbit Ring")
                .defineInRange("pickupRange", 7, 0, Integer.MAX_VALUE);
        GROWTH_RANGE = BUILDER
                .comment("Range of growth for Hobbit Ring")
                .defineInRange("growthRange", 4, 0, Integer.MAX_VALUE);
        GROW_TIMER = BUILDER
                .comment("How often the Hobbit Ring will try to grow a block (in ticks)")
                .defineInRange("growthTimer", 20, 0, Integer.MAX_VALUE);
        TRINKET_REPAIR_AMOUNT = BUILDER
                .comment("Damage the trinket table undoes for one ammolite gem and one repair material (Default 1000)")
                .defineInRange("trinketRepairAmount", 1000, 1, 1000000);
        TRINKET_CRAFT_TIME = BUILDER
                .comment("Ticks the trinket table takes to make a trinket, twenty to the second. A table already in a",
                        "world keeps the number it saved (Default 100, or five seconds)")
                .defineInRange("trinketCraftTime", 100, 1, 2000);
        FIREPLACE_CRAFT_TIME = BUILDER
                .comment("Ticks the fireplace takes to cook one thing, twenty to the second. A fireplace in a world",
                        "picks this up the next time it loads (Default 100, or five seconds)")
                .defineInRange("fireplaceCookTime", 100, 1, 2000);
        RAISE_SHIRE_ON_START = BUILDER
                .comment("Raises the Shire's village at the start of a world, with nobody near it, instead of waiting",
                        "for a player to come within 192 blocks of it. On by default: the portal out of the overworld",
                        "opens onto the village's own crossing, and a village raised by somebody's arrival is a village",
                        "whose clearing pass takes that doorway away under them. Raised at the start it stands before",
                        "anybody can reach the portal, at about a minute of a quiet server's time. A world that",
                        "already holds the village is left alone, and the pass is held off by a server that pauses",
                        "when empty (Default true)")
                .define("raiseShireOnStart", true);
        DRESS_SHIRE_RING = BUILDER
                .comment("Dresses the ring round the Shire once its footprint is cleared: the join from the village's",
                        "own edge out into the country, the shoulder under it, the shore rule beside water, and the",
                        "mountain planted over the build's high points, which are one pass and stand or fall together.",
                        "Off by default while that pass is being rebuilt: the village is then laid exactly as a cut",
                        "laid on the country by itself, and nothing outside its footprint is read or written. The",
                        "mountain is the outer ring of that same pass, so with this off there is none. A world notes",
                        "which of the two it was given, so turning this on again dresses one that was raised without it",
                        "(Default false)")
                .define("dressShireRing", false);
        BUILDER.pop();

        BUILDER.comment("How a Shire pipe draws, and what each strain of pipe-weed leaves behind once it is smoked.",
                        "The pipe keeps no numbers of its own, so these are the only tuning a pack needs.").push("pipeweed");
        PIPE_DRAW_TICKS = BUILDER
                .comment("Ticks the use button is held for a full draw, twenty to the second (Default 20, or one second)")
                .defineInRange("drawTicks", 20, 5, 200);
        PIPE_MIN_DRAW_TICKS = BUILDER
                .comment("Shortest draw that still smokes the bowl, in ticks. Letting go sooner only warms the leaf and",
                        "leaves it packed, which is how a tap is told apart from a draw. It is never longer than the",
                        "full draw above (Default 12)")
                .defineInRange("minDrawTicks", 12, 1, 200);
        PIPE_COOLDOWN_TICKS = BUILDER
                .comment("Ticks before the pipe will draw again after a smoke, twenty to the second (Default 10, or half a second)")
                .defineInRange("cooldownTicks", 10, 0, 200);
        BUILDER.comment("How long each strain's comfort lasts, in ticks, twenty to the second. The leaf's own lore",
                        "names what it gives, not how long it gives it, so a pack can lengthen or shorten these freely (Default: 1200,",
                        "1200 and 600, or sixty seconds, sixty and thirty)");
        PIPEWEED_LONGBOTTOM_DURATION = BUILDER
                .comment("Ticks of Absorption from a pipe of Longbottom leaf (Default 1200, or sixty seconds)")
                .defineInRange("longbottomDuration", 1200, 20, 72000);
        PIPEWEED_OLD_TOBY_DURATION = BUILDER
                .comment("Ticks of Regeneration from a pipe of Old Toby (Default 1200, or sixty seconds)")
                .defineInRange("oldTobyDuration", 1200, 20, 72000);
        PIPEWEED_SOUTHLINCH_DURATION = BUILDER
                .comment("Ticks of Saturation from a pipe of Southlinch (Default 600, or thirty seconds)")
                .defineInRange("southlinchDuration", 600, 20, 72000);
        BUILDER.pop();

        BUILDER.comment("How far the backpack's magnet reaches at each tier. The best magnet fitted sets the reach,",
                        "and the magnet items' own lore states these numbers (Default: 16, 32 and 64)").push("backpack");
        MAGNET_IRON_RANGE = BUILDER
                .comment("Reach of the iron magnet, in blocks, which is the least a magnet pulls (Default 16)")
                .defineInRange("magnetIronRange", 16, 1, 128);
        MAGNET_GOLD_RANGE = BUILDER
                .comment("Reach of the gold magnet, in blocks (Default 32)")
                .defineInRange("magnetGoldRange", 32, 1, 128);
        MAGNET_MITHRIL_RANGE = BUILDER
                .comment("Reach of the mithril magnet, in blocks, which is the most a magnet pulls (Default 64)")
                .defineInRange("magnetMithrilRange", 64, 1, 128);
        BUILDER.pop();

        BUILDER.comment("The numbers a freshly placed camo spawner starts with, which are vanilla's own. Each spawner",
                        "keeps its own copy and its screen can change them; the screen offers these same ranges, so a",
                        "value set here stays editable in game").push("spawner");
        SPAWNER_ACTIVATION_RANGE = BUILDER
                .comment("How close a player has to be for the spawner to run, in blocks, when it is set to need one (Default 16)")
                .defineInRange("activationRange", 16, 1, 32);
        SPAWNER_SPAWN_RANGE = BUILDER
                .comment("How far from itself the spawner may place a mob, in blocks (Default 4)")
                .defineInRange("spawnRange", 4, 1, 32);
        SPAWNER_SPAWN_COUNT = BUILDER
                .comment("How many mobs one spawn attempt makes, at most (Default 4)")
                .defineInRange("spawnCount", 4, 1, 16);
        SPAWNER_MAX_CLUSTER = BUILDER
                .comment("How many of the same mob may stand near the spawner before it stops spawning (Default 6)")
                .defineInRange("maxCluster", 6, 1, 16);
        SPAWNER_CLUSTER_RANGE = BUILDER
                .comment("How far from the spawner that count is taken, in blocks (Default 16)")
                .defineInRange("clusterRange", 16, 1, 32);
        SPAWNER_MIN_DELAY = BUILDER
                .comment("Shortest wait between two spawn attempts, in ticks (Default 200, or ten seconds)")
                .defineInRange("minSpawnDelay", 200, 20, 200);
        SPAWNER_MAX_DELAY = BUILDER
                .comment("Longest wait between two spawn attempts, in ticks, picked at random within this and the",
                        "shortest above (Default 800, or forty seconds)")
                .defineInRange("maxSpawnDelay", 800, 40, 800);
        BUILDER.pop();

        BUILDER.comment("The keystone's timers and what a milestone charges for fast travel.").push("milestone");
        MINIMUM_TICK_SPEED = BUILDER
                .comment("Minimum speed anything that ticks can be set to. Defaults to 1, or every tick")
                .defineInRange("minimumTickSpeed", 1, 1, 100);
        DISTANCE_COST = BUILDER
                .comment("Minimum Default cost for fast-travel (Default 500")
                .defineInRange("distanceCost", 500, 500, 5000);
        DIMENSION_COST = BUILDER
                .comment("Lowest cost the milestone's dimension button allows for fast-travel across dimensions (Default 1)")
                .defineInRange("dimensionCost", 1, 1, 10);
        PAYMENT_TYPE = BUILDER
                .comment("How milestones charge for fast-travel: true costs the item below, false costs experience levels (Default false, experience)")
                .define("paymentType", false);
        PAYMENT_ITEM = BUILDER
                .comment("Item to use for payment to teleport")
                .define("paymentItem", "tolkienmobs:item_coin_bronze", TolkienMobsConfig::validateItemName);
        BUILDER.pop();

        BUILDER.comment("How the fell beast flies and how loud it is heard by the players near it.").push("fellbeast");
        HOME_RADIUS = BUILDER
                .comment("How far the FellBeast will roam from home (Default 32, no less than 8)")
                .defineInRange("homeRadius", 32, 8, 128);
        FELLBEAST_WINGBEAT_VOLUME = BUILDER
                .comment("Volume of the FellBeast's wingbeat, before the beast's own sound scale. The default 2.0 is 3.0 in game, where the beast's idle voice plays at 1.5 (Default 2.0)")
                .defineInRange("wingbeatVolume", 2.0, 0.0, 10.0);
        FELLBEAST_WINGBEAT_INTERVAL = BUILDER
                .comment("Shortest gap between two heard wingbeats as the FellBeast flies, in ticks. 20 ticks is one second. The flap clip is half a second, so anything under 10 runs two beats into each other, and a beast holding its path beats about every 26 ticks (Default 15)")
                .defineInRange("wingbeatInterval", 15, 1, 200);
        FELLBEAST_DIVE_ANGLE = BUILDER
                .comment("How steeply a ridden FellBeast must dive, in degrees below horizontal, before its wingbeat goes quiet (Default 45)")
                .defineInRange("diveAngle", 45, 15, 90);
        BUILDER.pop();

        BUILDER.comment("How much of a new world belongs to the mod's region.").push("worldgen");
        REGION_WEIGHT = BUILDER
                .comment("The mod's region beside vanilla's, which TerraBlender weighs at 50, so the mod's share",
                        "of the overworld is weight / (weight + 50): 7 is about 12%, and 1 is about 2%. The region",
                        "is built into the biome source a world is created with, so a change here only shows in a",
                        "world generated after the change (Default 7)")
                .defineInRange("tolkienRegionWeight", 7, 1, 50);
        BUILDER.pop();

        BUILDER.comment("What the wandering folk hand out, and what it is worth. Every id here is a registry name",
                        "- `minecraft:wheat`, `tolkienmobs:entityttmwarg` - so a pack can put work to the items and mobs",
                        "of its own without touching the mod. A quest keeps the terms it was taken on, so a change here",
                        "reaches the next offer rather than the work already in a player's book.").push("quests");
        QUEST_FACTION_CHANCE = BUILDER
                .comment("How often a giver standing in a country offers political work rather than an errand, from 0 to 1. A giver standing in no country never offers it (Default 0.45)")
                .defineInRange("factionChance", 0.45D, 0.0D, 1.0D);
        QUEST_FETCH_ITEMS = BUILDER
                .comment("The items a fetch quest may ask for, by id. An id nothing answers to makes work nobody can finish, so read a new one back before shipping a pack (Defaults: wheat, bread, leather, coal, string, bone, iron ingot, mumakil leather, blank paper)")
                .defineList("fetchItems", DEFAULT_FETCH, TolkienMobsConfig::validateItemName);
        QUEST_HUNT_MOBS = BUILDER
                .comment("The mobs a hunt quest may ask for, by entity id. A mob the world has none of makes work that cannot be finished (Defaults: goblin, warg, mirkwood spider, zombie, skeleton, spider)")
                .defineList("huntMobs", DEFAULT_HUNT, TolkienMobsConfig::validateEntityName);
        QUEST_REWARD_ITEMS = BUILDER
                .comment("What a fetch or hunt quest may pay besides coin, one draw per quest (Defaults: lembas, cram, blank paper, mumakil leather, iron ingot)")
                .defineList("rewardItems", DEFAULT_REWARDS, TolkienMobsConfig::validateItemName);
        QUEST_COIN_ITEM = BUILDER
                .comment("The coin a quest pays, by item id (Default tolkienmobs:item_coin_gold)")
                .define("coinItem", "tolkienmobs:item_coin_gold", TolkienMobsConfig::validateItemName);
        QUEST_FACTION_GOAL_MIN = BUILDER
                .comment("Fewest soldiers a faction quest asks for (Default 3)")
                .defineInRange("factionGoalMin", 3, 1, 64);
        QUEST_FACTION_GOAL_MAX = BUILDER
                .comment("Most soldiers a faction quest asks for, read as inclusive and never under the fewest (Default 6)")
                .defineInRange("factionGoalMax", 6, 1, 64);
        QUEST_FETCH_GOAL_MIN = BUILDER
                .comment("Fewest of an item a fetch quest asks for (Default 4)")
                .defineInRange("fetchGoalMin", 4, 1, 64);
        QUEST_FETCH_GOAL_MAX = BUILDER
                .comment("Most of an item a fetch quest asks for, read as inclusive and never under the fewest (Default 12)")
                .defineInRange("fetchGoalMax", 12, 1, 64);
        QUEST_HUNT_GOAL_MIN = BUILDER
                .comment("Fewest of a mob a hunt quest asks for (Default 3)")
                .defineInRange("huntGoalMin", 3, 1, 64);
        QUEST_HUNT_GOAL_MAX = BUILDER
                .comment("Most of a mob a hunt quest asks for, read as inclusive and never under the fewest (Default 7)")
                .defineInRange("huntGoalMax", 7, 1, 64);
        QUEST_STANDING_BASE = BUILDER
                .comment("Standing a faction quest pays before its goal is counted. Paid above what the kills themselves are worth, because a giver asks on purpose (Default 20)")
                .defineInRange("standingBase", 20, 0, 1000);
        QUEST_STANDING_PER_GOAL = BUILDER
                .comment("Standing added for each soldier a faction quest asks for, so longer work pays more (Default 5)")
                .defineInRange("standingPerGoal", 5, 0, 1000);
        QUEST_COIN_BASE = BUILDER
                .comment("Least coin a fetch or hunt quest pays (Default 1)")
                .defineInRange("coinBase", 1, 1, 64);
        QUEST_COIN_SPREAD = BUILDER
                .comment("How much the coin may vary on top of its base, before the goal's own share (Default 2)")
                .defineInRange("coinSpread", 2, 1, 64);
        QUEST_COIN_PER_GOAL = BUILDER
                .comment("How many of the goal one coin of spread is worth, so harder work pays more: at 3, three more of an item is one more coin (Default 3)")
                .defineInRange("coinPerGoal", 3, 1, 64);
        QUEST_GOODS_CHANCE = BUILDER
                .comment("How often a fetch or hunt quest pays goods as well as coin, from 0 to 1 (Default 0.6)")
                .defineInRange("goodsChance", 0.6D, 0.0D, 1.0D);
        QUEST_GOODS_MIN = BUILDER
                .comment("Fewest of a good a quest pays when it pays one (Default 1)")
                .defineInRange("goodsMin", 1, 1, 64);
        QUEST_GOODS_MAX = BUILDER
                .comment("Most of a good a quest pays when it pays one, never under the fewest (Default 3)")
                .defineInRange("goodsMax", 3, 1, 64);
        QUEST_GIVER_NAMES = BUILDER
                .comment("The names a giver may be handed, joined to a title from the table below with a space. A giver",
                        "is one name and one title drawn at random, so ten of each is a hundred travellers. Leave both",
                        "tables empty to use the eight folk the mod ships, whose names are translated; fill either table",
                        "and a giver is built from what is written here, in the one language a config file has.",
                        "Defaults empty")
                .defineListAllowEmpty("giverNames",
                        List.of("Gunnar",
                                "Thorne",
                                "Valeria",
                                "Roderick",
                                "Hildegard",
                                "Caspian",
                                "Elowen",
                                "Garrick",
                                "Maeve",
                                "Flynn",
                                "Evander",
                                "Alistair",
                                "Zephyrus",
                                "Morgana",
                                "Lysandra",
                                "Gideon",
                                "Leif",
                                "Cedric",
                                "Isolde",
                                "Arthur"),
                        TolkienMobsConfig::validateLabel);
        QUEST_GIVER_TITLES = BUILDER
                .comment("The titles a giver may be handed, written the way they read after a name: `the Smith`,",
                        "`of Rohan`, `the Caravan Guide`. An empty table adds nothing, so a pack that wants plain names",
                        "can leave this one empty and fill only the names above. Defaults empty")
                .defineListAllowEmpty("giverTitles",
                        List.of("of Rohan",
                                "of Gondor",
                                "of the Shire",
                                "of Rivendell",
                                "of Erebor",
                                "the Smith",
                                "the Ranger",
                                "the Scout",
                                "the Faithful",
                                "the Mariner",
                                "the Wanderer",
                                "the Loremaster",
                                "Oakenshield",
                                "Hammerhand",
                                "Elf-friend",
                                "Stormcrow",
                                "Wingfoot",
                                "Barrel-rider",
                                "Stone-helm",
                                "Ironfoot"),
                        TolkienMobsConfig::validateLabel);
        QUEST_GIVER_LIFETIME = BUILDER
                .comment("How long a traveller holding work nobody has taken stands in the world before moving on, in",
                        "minutes. Once the work is taken they are the body it is carried back to and are left alone, so",
                        "this is only about the offers that go stale: a world walked over and over would otherwise fill",
                        "with immortal strangers holding pages nobody will ever read. Nought keeps them for ever",
                        "(Default 30, or half an hour)")
                .defineInRange("giverLifetimeMinutes", 30, 0, 10080);
        BUILDER.pop();

        BUILDER.pop();

        BUILDER.comment("What this client does for itself. These are read by whichever client has the file,",
                        "so a player can change them without asking the server.")
                .push("client");

        FELLBEAST_DIVE_WIND_VOLUME = BUILDER
                .comment("Volume of the wind over a diving FellBeast. It is air rather than a voice, so unlike the wingbeat it is not scaled by the beast's own sound scale (Default 1.6)")
                .defineInRange("fellbeastDiveWindVolume", 1.6, 0.0, 10.0);
        FELLBEAST_DIVE_WIND_PITCH = BUILDER
                .comment("Pitch of the wind over a diving FellBeast. The loop is recorded at the depth the dive is meant to play at, so 1.0 is the wind as intended; below it the wind is deeper and slower, above it sharper and quicker (Default 1.0)")
                .defineInRange("fellbeastDiveWindPitch", 1.0, 0.5, 2.0);
        QUEST_BADGE = BUILDER
                .comment("Draws the marks that stand in the world rather than on a nameplate: the scroll over the head of",
                        "a giver who is waiting for a page back, and the mark over a notice board saying what it has for",
                        "whoever is looking at it. The scroll hangs on the giver's own head bone, so it turns and ducks with",
                        "him rather than facing the player, and the ground and the trees hide it the way they hide him.",
                        "With this off the plate is the only place a mark is drawn, which is what a player who would",
                        "rather read the world unmarked wants, and nothing else has to change (Default true)")
                .define("questBadge", true);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static boolean disableFakePlayer;
    public static boolean autoUse;
    public static boolean disableHobbitGrowth;
    public static boolean paymentType;
    public static boolean disableAllBlocks;
    public static boolean disableAllItems;
    public static boolean raiseShireOnStart;
    public static boolean dressShireRing;
    public static boolean questBadge;

    public static int distanceCost;
    public static int dimensionCost;
    public static int pickupRange;
    public static int growthRange;
    public static int growthTimer;
    public static int homeRadius;
    public static double fellbeastWingbeatVolume;
    public static double fellbeastDiveWindVolume;
    public static double fellbeastDiveWindPitch;
    public static int fellbeastWingbeatInterval;
    public static int fellbeastDiveAngle;
    public static int trinketRepairAmount;

    /** The entity types a spawn attempt is refused for; rebuilt whenever the config is read. */
    private static Set<EntityType<?>> disabledMobs = Set.of();

    /** Whether a mob of this type may enter the world, as the switches stand. */
    public static boolean isMobDisabled(EntityType<?> type) {
        return !disabledMobs.isEmpty() && disabledMobs.contains(type);
    }

    /**
     * Whether the creative tabs and the recipe book should leave this item out. A block item of the
     * mod's answers to either switch: {@code disableAllItems} covers everything the mod adds, and
     * {@code disableAllBlocks} covers the ones that place a block.
     */
    public static boolean isItemHidden(Item item) {
        if (item == null || item == Items.AIR || (!disableAllItems && !disableAllBlocks)) {
            return false;
        }
        Identifier name = BuiltInRegistries.ITEM.getKey(item);
        if (name == null || !MODID.equals(name.getNamespace())) {
            return false;
        }
        return disableAllItems || item instanceof BlockItem;
    }
    public static int tolkienRegionWeight() {
        return SPEC.isLoaded() ? REGION_WEIGHT.get() : 7;
    }

    /** How far the magnet of a tier reaches, as configured: 1 iron, 2 gold, 3 mithril, 0 for no magnet. */
    public static int magnetRange(int tier) {
        return switch (tier) {
            case 3 -> value(MAGNET_MITHRIL_RANGE, 64);
            case 2 -> value(MAGNET_GOLD_RANGE, 32);
            case 1 -> value(MAGNET_IRON_RANGE, 16);
            default -> 0;
        };
    }

    /** The furthest any magnet reaches, which is how wide a sweep for drops has to look. */
    public static int magnetMaxRange() {
        return Math.max(magnetRange(1), Math.max(magnetRange(2), magnetRange(3)));
    }

    public static int spawnerActivationRange() {
        return value(SPAWNER_ACTIVATION_RANGE, 16);
    }

    public static int spawnerSpawnRange() {
        return value(SPAWNER_SPAWN_RANGE, 4);
    }

    public static int spawnerSpawnCount() {
        return value(SPAWNER_SPAWN_COUNT, 4);
    }

    public static int spawnerMaxCluster() {
        return value(SPAWNER_MAX_CLUSTER, 6);
    }

    public static int spawnerClusterRange() {
        return value(SPAWNER_CLUSTER_RANGE, 16);
    }

    public static int spawnerMinDelay() {
        return value(SPAWNER_MIN_DELAY, 200);
    }

    /** The longest wait, never under the shortest one, whatever the two settings say. */
    public static int spawnerMaxDelay() {
        return Math.max(spawnerMinDelay(), value(SPAWNER_MAX_DELAY, 800));
    }

    public static int trinketCraftTime() {
        return value(TRINKET_CRAFT_TIME, 100);
    }

    /** Ticks a full draw of the pipe takes. */
    public static int pipeDrawTicks() {
        return value(PIPE_DRAW_TICKS, 20);
    }

    /**
     * The shortest draw that still smokes the bowl. It is held under the full draw whatever the two
     * settings say - a minimum above it would mean no draw could ever finish.
     */
    public static int pipeMinDrawTicks() {
        return Math.min(pipeDrawTicks(), value(PIPE_MIN_DRAW_TICKS, 12));
    }

    public static int pipeCooldownTicks() {
        return value(PIPE_COOLDOWN_TICKS, 10);
    }

    /** Ticks the comfort of a bowl of this strain lasts, in the world's own numbers. */
    public static int pipeweedDuration(PipeweedStrain strain) {
        ModConfigSpec.IntValue setting = switch (strain) {
            case LONGBOTTOM -> PIPEWEED_LONGBOTTOM_DURATION;
            case OLD_TOBY -> PIPEWEED_OLD_TOBY_DURATION;
            case SOUTHLINCH -> PIPEWEED_SOUTHLINCH_DURATION;
        };
        return value(setting, strain.baseDuration());
    }

    public static int fireplaceCookTime() {
        return value(FIREPLACE_CRAFT_TIME, 100);
    }

    /** A setting's own value once the file has been read, or the default it was defined with before that. */
    private static int value(ModConfigSpec.IntValue setting, int fallback) {
        return SPEC.isLoaded() ? setting.get() : fallback;
    }

    /** How often a giver in a country offers political work; a giver in no country never does. */
    public static double questFactionChance() {
        return value(QUEST_FACTION_CHANCE, 0.45D);
    }

    /** The items a fetch quest may ask for, by registry name. */
    public static List<String> questFetchItems() {
        return list(QUEST_FETCH_ITEMS, DEFAULT_FETCH);
    }

    /** The mobs a hunt quest may ask for, by entity id. */
    public static List<String> questHuntMobs() {
        return list(QUEST_HUNT_MOBS, DEFAULT_HUNT);
    }

    /** What a fetch or hunt quest may pay on top of its coin. */
    public static List<String> questRewardItems() {
        return list(QUEST_REWARD_ITEMS, DEFAULT_REWARDS);
    }

    /** The coin a quest pays. */
    public static String questCoinItem() {
        return value(QUEST_COIN_ITEM, "tolkienmobs:item_coin_gold");
    }

    public static int questFactionGoalMin() {
        return value(QUEST_FACTION_GOAL_MIN, 3);
    }

    /** The top of a faction quest's goal, never under the bottom of it whatever the two say. */
    public static int questFactionGoalMax() {
        return Math.max(questFactionGoalMin(), value(QUEST_FACTION_GOAL_MAX, 6));
    }

    public static int questFetchGoalMin() {
        return value(QUEST_FETCH_GOAL_MIN, 4);
    }

    public static int questFetchGoalMax() {
        return Math.max(questFetchGoalMin(), value(QUEST_FETCH_GOAL_MAX, 12));
    }

    public static int questHuntGoalMin() {
        return value(QUEST_HUNT_GOAL_MIN, 3);
    }

    public static int questHuntGoalMax() {
        return Math.max(questHuntGoalMin(), value(QUEST_HUNT_GOAL_MAX, 7));
    }

    public static int questStandingBase() {
        return value(QUEST_STANDING_BASE, 20);
    }

    public static int questStandingPerGoal() {
        return value(QUEST_STANDING_PER_GOAL, 5);
    }

    public static int questCoinBase() {
        return value(QUEST_COIN_BASE, 1);
    }

    public static int questCoinSpread() {
        return value(QUEST_COIN_SPREAD, 2);
    }

    public static int questCoinPerGoal() {
        return value(QUEST_COIN_PER_GOAL, 3);
    }

    public static double questGoodsChance() {
        return value(QUEST_GOODS_CHANCE, 0.6D);
    }

    public static int questGoodsMin() {
        return value(QUEST_GOODS_MIN, 1);
    }

    public static int questGoodsMax() {
        return Math.max(questGoodsMin(), value(QUEST_GOODS_MAX, 3));
    }

    /** The names a giver may be handed, empty where the mod's own eight are to be used. */
    public static List<String> questGiverNames() {
        return entries(QUEST_GIVER_NAMES);
    }

    /** The titles a giver may be handed, empty where the mod's own eight are to be used. */
    public static List<String> questGiverTitles() {
        return entries(QUEST_GIVER_TITLES);
    }

    /**
     * How long a giver whose offer nobody has taken stands before moving on, in ticks: the file's minutes, and nought
     * for one that never moves on. Twenty ticks to the second, so a minute is twelve hundred.
     */
    public static long questGiverLifetimeTicks() {
        return value(QUEST_GIVER_LIFETIME, 30) * 1200L;
    }

    /**
     * A table of ids: what the file holds once it is read, or the mod's own table before that. An empty
     * list reads as the default, because a table a pack has emptied by accident should not leave a giver
     * with no work to offer.
     */
    private static List<String> list(ModConfigSpec.ConfigValue<List<? extends String>> setting, List<String> fallback) {
        List<String> read = entries(setting);
        return read.isEmpty() ? fallback : read;
    }

    /** A table exactly as it was written, blank entries dropped. Empty is a real answer here. */
    private static List<String> entries(ModConfigSpec.ConfigValue<List<? extends String>> setting) {
        if (!SPEC.isLoaded()) return List.of();
        List<String> read = new ArrayList<>();
        for (String entry : setting.get()) {
            if (entry != null && !entry.isBlank()) read.add(entry.trim());
        }
        return List.copyOf(read);
    }

    private static double value(ModConfigSpec.DoubleValue setting, double fallback) {
        return SPEC.isLoaded() ? setting.get() : fallback;
    }

    private static String value(ModConfigSpec.ConfigValue<String> setting, String fallback) {
        return SPEC.isLoaded() ? setting.get() : fallback;
    }

    private static boolean validateEntityName(final Object obj) {
        return obj instanceof String name && Identifier.tryParse(name) != null;
    }

    private static boolean validateLabel(final Object obj) {
        return obj instanceof String text && !text.isBlank();
    }


    private static boolean validateItemName(final Object obj) {
        // 26.1 validates a spec's default as the spec is built, which happens while the mod is still
        // being constructed - the mod's own coins are not in the item registry yet, so looking the name
        // up rejected the default. The check is that the name is a well-formed item id; a name no item
        // answers to leaves the milestone unable to charge, because the item registry hands back air.
        return obj instanceof String itemName && Identifier.tryParse(itemName) != null;
    }

    /**
     * One mob's switch: the config key, the entity id path it stands for - the part after the mod's
     * own namespace, which is added when the id is resolved - the name its comment shows, and the
     * heading the comment is grouped under.
     */
    private record MobToggle(String key, String path, String label, String group) {
    }

    /** A built switch beside the entity id it stands for. */
    private record MobSwitch(String path, ModConfigSpec.BooleanValue value) {
    }

    /**
     * Names every mob the mod registers that has no switch of its own. The table above is written by
     * hand, so this is what keeps it and the entities from drifting apart: a mob added without a line
     * there says so in the log instead of being a mob no config can switch off.
     */
    private static void warnOnMobsWithoutSwitch() {
        Set<String> switched = new HashSet<>();
        for (MobToggle mob : MOB_TOGGLES) {
            switched.add(MODID + ":" + mob.path());
        }
        for (String id : tolkienMobIds()) {
            if (!switched.contains(id)) {
                LOGGER.warn("The mod's mob `{}` has no switch in the config; add a MobToggle line for it", id);
            }
        }
    }

    /** The entity id of every mob the mod registers, read off the spawn egg that goes with it. */
    private static List<String> tolkienMobIds() {
        List<String> ids = new ArrayList<>();
        for (DeferredHolder<Item, ? extends Item> egg : TolkienEntities.SPAWN_EGGS.getEntries()) {
            String path = egg.getKey().identifier().getPath();
            if (path.endsWith(EGG_SUFFIX)) {
                ids.add(MODID + ":" + path.substring(0, path.length() - EGG_SUFFIX.length()));
            }
        }
        return ids;
    }

    private static final String EGG_SUFFIX = "_spawn_egg";

    /**
     * The entity types this game keeps out of the world: every mob the mod adds while the master
     * switch is on, and otherwise the ones whose own switch was turned off.
     *
     * <p>The entity registry is a defaulted one - 26.1 answers an unknown id with its default entry
     * rather than with nothing - so every id is checked for membership first. Looking one up without
     * that check would hand back a real entity type for a name that matches nothing, and quietly
     * switch off whichever mob happens to be the registry's default.
     */
    private static Set<EntityType<?>> resolveDisabledMobs(boolean all) {
        Set<EntityType<?>> disabled = new LinkedHashSet<>();
        for (MobSwitch mob : MOB_SWITCHES) {
            if (!all && mob.value().get()) {
                continue;
            }
            // The table holds the path alone; the namespace has to be put back on, because a bare path
            // parses as `minecraft:` and every one of these mobs is one of ours.
            EntityType<?> type = entityType(MODID + ":" + mob.path());
            if (type == null) {
                LOGGER.warn("The config's switch for `{}` names an entity this game does not have; it does nothing", mob.path());
            } else {
                disabled.add(type);
            }
        }
        return disabled;
    }

    /** The entity type an id names, or null if this game has no entity by that name. */
    private static EntityType<?> entityType(String id) {
        Identifier name = Identifier.tryParse(id);
        return name != null && BuiltInRegistries.ENTITY_TYPE.containsKey(name)
                ? BuiltInRegistries.ENTITY_TYPE.getValue(name) : null;
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event)
    {
        disableFakePlayer = FAKE_PLAYER.get();
        autoUse = AUTO_USE.get();
        disableHobbitGrowth = HOBBIT_GROWTH.get();
        raiseShireOnStart = RAISE_SHIRE_ON_START.get();
        dressShireRing = DRESS_SHIRE_RING.get();
        questBadge = QUEST_BADGE.get();
        pickupRange = PICKUP_RANGE.get();
        growthRange = GROWTH_RANGE.get();
        growthTimer = GROW_TIMER.get();
        homeRadius = HOME_RADIUS.get();
        fellbeastWingbeatVolume = FELLBEAST_WINGBEAT_VOLUME.get();
        fellbeastDiveWindVolume = FELLBEAST_DIVE_WIND_VOLUME.get();
        fellbeastDiveWindPitch = FELLBEAST_DIVE_WIND_PITCH.get();
        fellbeastWingbeatInterval = FELLBEAST_WINGBEAT_INTERVAL.get();
        fellbeastDiveAngle = FELLBEAST_DIVE_ANGLE.get();
        trinketRepairAmount = TRINKET_REPAIR_AMOUNT.get();
        distanceCost = DISTANCE_COST.get();
        dimensionCost = DIMENSION_COST.get();
        paymentType = PAYMENT_TYPE.get();

        boolean disableAllMobs = DISABLE_ALL_MOBS.get();
        disableAllBlocks = DISABLE_ALL_BLOCKS.get();
        disableAllItems = DISABLE_ALL_ITEMS.get();
        warnOnMobsWithoutSwitch();
        disabledMobs = resolveDisabledMobs(disableAllMobs);
        // The two content switches are read straight from the spec - the tabs and the recipes only ask
        // about an item, so they call `isItemHidden` rather than keeping a list of their own.
        if (disableAllBlocks || disableAllItems || !disabledMobs.isEmpty()) {
            LOGGER.info("Tolkien content switches: {} mob(s) off{}, blocks={}, items={}",
                    disabledMobs.size(), disableAllMobs ? " (all of them, by the master switch)" : "",
                    disableAllBlocks ? "off" : "on", disableAllItems ? "off" : "on");
        }
    }
}
