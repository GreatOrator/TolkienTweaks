package com.greatorator.tolkienmobs.faction;

import com.greatorator.tolkienmobs.init.TolkienItems;
import com.greatorator.tolkienmobs.init.TolkienSounds;
import com.greatorator.tolkienmobs.network.manager.QuestSyncManager;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Every player's quests, and every giver's unanswered offer, kept in the overworld's saved data.
 * <p>
 * Quests live here rather than on an item because the book is a list, not a stack of papers: a player
 * with four quests has one book, and losing the book is not abandoning the work. The offers live here
 * for the opposite reason - a giver is a world entity with a UUID and no room for a quest of its own
 * unless it carries a data component, and keeping the offer beside the player's quests means one file
 * answers both "what am I doing" and "who is waiting for an answer".
 * <p>
 * As with the standings, the server owns the data and sends each player their own copy. What it sends
 * beside the book is one {@link Mark} per giver this player has business with - work to take, work in
 * hand, or work to hand in, and whether that work is the mainline's or an errand - because a nameplate
 * is drawn on the client and the client cannot read world data. The mark is per player, so two players
 * can stand in front of the same giver and see different things over its head.
 */
public final class QuestLedger extends SavedData {
    private static final String SAVE_DATA_NAME = "quest_ledger";
    /**
     * How many bounties a player may hold at once, which is how many the bounties leaf was measured
     * for. A story page is not one of these: the campaign step is not an errand competing for a slot.
     */
    public static final int MAX_BOUNTIES = 5;
    /** How long after logging in a player is first met by a giver, in ticks. */
    private static final long WELCOME_DELAY = 1200L;
    /** What a player is told when page 3-4's rubbing is clicked for without its charcoal or its paper. */
    private static final String RUBBING_NEEDS = "tolkienmobs.msg.ancient_watcher.rubbing";

    private static final Map<UUID, List<Quest>> ACTIVE = new HashMap<>();
    private static final Map<UUID, Long> NEXT_GIVER = new HashMap<>();
    private static final Map<UUID, Offer> OFFERS = new HashMap<>();

    private static final List<Quest> CLIENT = new ArrayList<>();
    private static final Map<UUID, Mark> CLIENT_MARKS = new HashMap<>();
    /** What {@link #instance} answers with when there is no server to hold a file. */
    private static final QuestLedger NO_SERVER = new QuestLedger(false);

    /**
     * What is drawn over a giver's head, from the point of view of one player.
     *
     * @param state    what this player has to do about the giver
     * @param mainline whether the work is the campaign's rather than an errand, which decides the ink
     */
    public record Mark(State state, boolean mainline) {
        /**
         * The three states a mark can be in. The order matters: when a giver has two reasons to be
         * marked - a quest in hand and, somehow, a fresh offer as well - the later one wins, so a
         * hand-in is never hidden behind a new offer.
         */
        public enum State {
            /** There is work here this player has not taken: an exclamation mark. */
            AVAILABLE,
            /** This player has taken work from here and has not finished it: a dim exclamation mark. */
            IN_PROGRESS,
            /** The work is done and this giver will take it: a question mark. */
            TURN_IN
        }
    }

    public static final Codec<QuestLedger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PlayerEntry.CODEC.listOf().optionalFieldOf("players", List.of()).forGetter(QuestLedger::players),
            Offer.CODEC.listOf().optionalFieldOf("offers", List.of()).forGetter(QuestLedger::offers)
    ).apply(instance, QuestLedger::fromEntries));

    public static final SavedDataType<QuestLedger> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath("tolkienmobs", SAVE_DATA_NAME), QuestLedger::new, CODEC);

    /**
     * The instance a world with no ledger file starts from. The clearing is the point: these maps are
     * static, so a world opened in the same session as another would otherwise be handed that world's
     * quests, marks and giver clock, which is exactly what a fresh world must not do. When a world does
     * have a file, {@link #fromEntries} clears the same maps before it fills them.
     */
    private QuestLedger() {
        this(true);
    }

    /** A stand-in for a level with no server behind it, which neither reads nor clears anything. */
    private QuestLedger(boolean fresh) {
        super();
        if (fresh) {
            ACTIVE.clear();
            NEXT_GIVER.clear();
            OFFERS.clear();
        }
    }

    // ---- reading ----

    /** The quests a player holds, as last synced from the server on a client. */
    public static List<Quest> clientQuests() {
        return CLIENT;
    }

    /** What to draw over a giver, or null when this player has no business with it. */
    @Nullable
    public static Mark clientMark(UUID giver) {
        return CLIENT_MARKS.get(giver);
    }

    /** Whether the giver this client knows by id is still waiting for an answer. */
    public static boolean clientHasOffer(UUID giver) {
        Mark mark = CLIENT_MARKS.get(giver);
        return mark != null && mark.state() == Mark.State.AVAILABLE;
    }

    public static void acceptClient(List<Quest> quests, Map<UUID, Mark> marks) {
        CLIENT.clear();
        CLIENT.addAll(quests);
        CLIENT_MARKS.clear();
        CLIENT_MARKS.putAll(marks);
    }

    public static List<Quest> active(Player player) {
        if (player.level().isClientSide()) return clientQuests();
        ensureLoaded(player.level());
        return row(player);
    }

    /** Whether the player is carrying one of the quest books already. */
    public static boolean hasBook(ServerPlayer player) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(TolkienItems.QUEST_BOOK.get())) return true;
        }
        return false;
    }

    // ---- taking work ----

    /**
     * Writes a quest into the player's book, and hands them the book if they have never had one. That
     * is the only way a book enters a world: a player who has never been offered work has nothing to
     * read, so there is nothing to carry.
     */
    public static boolean accept(ServerPlayer player, Quest quest) {
        // Work is taken on Arda's ground and nowhere else. The overworld keeps vanilla's generation and
        // vanilla's business, and a page handed out there would be a page that cannot be finished - its
        // ground is surveyed from the drawing, which the overworld does not have.
        if (!com.greatorator.tolkienmobs.world.registration.TolkienDimensions.ARDA.equals(player.level().dimension())) return false;
        List<Quest> quests = row(player);
        if (!quest.story() && bounties(quests) >= MAX_BOUNTIES) {
            player.sendSystemMessage(Component.translatable("quest.tolkienmobs.full")
                    .withStyle(ChatFormatting.GRAY));
            return false;
        }
        quests.add(quest);
        store(player).setDirty();
        // A site is chosen where the page is taken, not where the page was written: the ground is
        // picked in front of this player and kept until they walk to it. The keeper is a camp's, and
        // a camp is the tent - anything else is built with nobody at it.
        if (quest.isSite()) {
            Sites.plan(player, quest.site(), Sites.WILD_TENT.equals(quest.site()));
            // The ground is named but not numbered: a page says which country the work is in, which
            // is true because the map decided where it is, and leaves the walking to the player.
            // A country on its own is a haystack: the spot is a hashed point inside a five-hundred
            // block cell, and a page that names only the country sends the player out to search it.
            // The octant costs nothing to say and turns the search into a walk.
            String country = Sites.countryOf(player);
            Sites.Site site = Sites.siteOf(player);
            String bearing = site == null ? "" : bearingOf(player, site.centre());
            Component where = country.isEmpty() ? null
                    : Component.translatable("arda.tolkienmobs.country." + country.toLowerCase(Locale.ROOT));
            Component toward = bearing.isEmpty() ? null
                    : Component.translatable("quest.tolkienmobs.bearing." + bearing);
            if (where != null && toward != null) {
                player.sendSystemMessage(Component.translatable("quest.tolkienmobs.site.bearing", where, toward)
                        .withStyle(ChatFormatting.GRAY));
            } else if (where != null) {
                player.sendSystemMessage(Component.translatable("quest.tolkienmobs.site.country", where)
                        .withStyle(ChatFormatting.GRAY));
            } else if (toward != null) {
                player.sendSystemMessage(Component.translatable("quest.tolkienmobs.site.bearing.only", toward)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        grantBook(player);
        player.sendSystemMessage(Component.translatable("quest.tolkienmobs.accepted", quest.objective())
                .withStyle(ChatFormatting.WHITE));
        player.level().playSound(null, player.blockPosition(), TolkienSounds.LEDGER_SEAL.get(),
                SoundSource.PLAYERS, 0.6F, 1.0F);
        // A page of talk is not read out at the hand-over: the work of hearing it is the errand, so
        // it is told to a player who comes back and asks for it (see {@link #carriedTale}).
        sync(player);
        return true;
    }

    /** How many of a book's quests are errands, which is what the bounties leaf counts. */
    private static int bounties(List<Quest> quests) {
        int held = 0;
        for (Quest quest : quests) {
            if (!quest.story()) held++;
        }
        return held;
    }

    /** Whether the player is already carrying as many bounties as the bounties leaf has room for. */
    public static boolean bountiesFull(ServerPlayer player) {
        ensureLoaded(player.level());
        return bounties(row(player)) >= MAX_BOUNTIES;
    }

    /** Puts a book in the player's pack unless they already carry one. */
    public static void grantBook(ServerPlayer player) {
        if (hasBook(player)) return;
        ItemStack book = new ItemStack(TolkienItems.QUEST_BOOK.get());
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        player.sendSystemMessage(Component.translatable("quest.tolkienmobs.book.given")
                .withStyle(ChatFormatting.GRAY));
    }

    /**
     * Sets a quest aside. Work is not a trap: a player who has changed their mind, or who cannot reach
     * the mobs a hunt asks for, should not be carrying the quest for ever. Nothing is paid, nothing is
     * taken out of the pack, and the slot it held is free again.
     *
     * @param slot the quest's place in the player's book, which is what the client sent
     * @return whether there was a quest there to set aside
     */
    public static boolean abandon(ServerPlayer player, int slot) {
        List<Quest> quests = row(player);
        if (slot < 0 || slot >= quests.size()) return false;
        Quest dropped = quests.remove(slot);
        store(player).setDirty();
        player.sendSystemMessage(Component.translatable("quest.tolkienmobs.abandoned", dropped.objective())
                .withStyle(ChatFormatting.GRAY));
        sync(player);
        return true;
    }

    /** Forgets every quest a player carries, for an operator starting a test over. Nothing is paid. */
    public static int clear(ServerPlayer player) {
        List<Quest> quests = row(player);
        int cleared = quests.size();
        if (cleared == 0) return 0;
        quests.clear();
        store(player).setDirty();
        sync(player);
        return cleared;
    }

    /**
     * Forgets the story page a player carries for one front, which is what starting that line again needs: a giver
     * does not hand a second page of a front while one is in the book, so the old one has to go first.
     *
     * @return how many pages were forgotten
     */
    public static int forgetStory(ServerPlayer player, String employer) {
        List<Quest> quests = row(player);
        int forgotten = 0;
        for (int i = quests.size() - 1; i >= 0; i--) {
            Quest quest = quests.get(i);
            if (!quest.story() || !employer.equals(quest.employer())) continue;
            quests.remove(i);
            forgotten++;
        }
        if (forgotten > 0) {
            store(player).setDirty();
            sync(player);
        }
        return forgotten;
    }

    /**
     * Pays a player's carried work off without asking them to earn it, which is what an operator
     * walking the campaign in a test world needs: three pages a front is a week of play, and the
     * question being asked of a test is whether the pages chain, not whether the wights can be found.
     * <p>
     * Everything a hand-in does happens here - the standing, the reward, the deed, and a campaign page
     * moving its front on - because the point of the command is to exercise that path and not a
     * second one written beside it. The single part it cannot reproduce is the pack: a fetch page is
     * paid without its goods being taken, since nothing in a command can make a player carry them.
     *
     * @param limit how many of the book's pages to settle, from the front of it
     * @return how many were actually paid
     */
    public static int complete(ServerPlayer player, int limit) {
        List<Quest> quests = row(player);
        int paid = 0;
        while (paid < limit && !quests.isEmpty()) {
            pay(player, quests.remove(0));
            paid++;
        }
        if (paid > 0) {
            store(player).setDirty();
            sync(player);
        }
        return paid;
    }

    /** How far from the giver a player has to be before the walk back is worth a road of its own. */
    private static final double RETURN_REACH = 48.0D;
    /** How often the book may walk somebody back, in ticks: enough that it cannot be used as a lift. */
    private static final long RETURN_COOLDOWN = 400L;
    /** When each player was last walked back. */
    private static final Map<UUID, Long> RETURNED = new HashMap<>();

    /**
     * Walks a player back to the body who gave them a page they have finished.
     * <p>
     * This is the answer to a chapter that would otherwise need a stone outside every hall: the walk back
     * over ground already crossed is not the work, and the work is what the page is about. Only a story
     * page that is done is answered, and only one a body actually handed over - a page with no origin has
     * nowhere to walk to. Somebody already within sight of the giver is told so rather than moved, so this
     * is never a shortcut across the last few blocks, and ground since built over is refused rather than
     * dropping the player inside it.
     */
    public static void returnToGiver(ServerPlayer player, int slot) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        List<Quest> quests = row(player);
        if (slot < 0 || slot >= quests.size()) return;
        Quest quest = quests.get(slot);
        if (!quest.story() || !quest.complete()) return;
        net.minecraft.core.BlockPos at = quest.origin();
        if (at == null || net.minecraft.core.BlockPos.ZERO.equals(at)) return;
        if (player.blockPosition().distSqr(at) <= RETURN_REACH * RETURN_REACH) {
            player.sendSystemMessage(Component.translatable("quest.tolkienmobs.return.near")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        long now = level.getGameTime();
        if (now < RETURNED.getOrDefault(player.getUUID(), 0L)) return;
        net.minecraft.core.BlockPos stand = null;
        for (int dy = 0; dy <= 3; dy++) {
            net.minecraft.core.BlockPos tryAt = at.above(dy);
            if (!level.hasChunkAt(tryAt)) break;
            if (level.getBlockState(tryAt).isAir() && level.getBlockState(tryAt.above()).isAir()) {
                stand = tryAt;
                break;
            }
        }
        if (stand == null) {
            player.sendSystemMessage(Component.translatable("quest.tolkienmobs.return.blocked")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        player.teleportTo(level, stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D,
                java.util.Set.of(), player.getYRot(), player.getXRot(), false);
        RETURNED.put(player.getUUID(), now + RETURN_COOLDOWN);
        player.sendSystemMessage(Component.translatable("quest.tolkienmobs.return.made")
                .withStyle(ChatFormatting.GOLD));
    }

    // ---- offers ----

    /** Notes what a giver is asking for, and tells the player so their nameplate shows it. */
    public static void offer(ServerPlayer player, UUID giver, Quest quest) {
        ensureLoaded(player.level());
        OFFERS.put(giver, new Offer(giver, player.getUUID(), quest));
        store(player).setDirty();
        sync(player);
    }

    @Nullable
    public static Quest offerOf(UUID giver) {
        Offer offer = OFFERS.get(giver);
        return offer == null ? null : offer.quest();
    }

    public static void dropOffer(ServerPlayer player, UUID giver) {
        if (OFFERS.remove(giver) != null) {
            store(player).setDirty();
            sync(player);
        }
    }

    /** Forgets every offer a giver held, for a giver that died or was removed. */
    public static void forgetGiver(ServerPlayer player, UUID giver) {
        dropOffer(player, giver);
    }

    // ---- progress ----

    /**
     * Moves every kill quest the player holds that this death answers. A faction quest is answered by
     * whatever its target alliance's soldier tag names, and a hunt quest by the exact mob it names.
     */
    public static void progressKill(ServerPlayer player, Entity victim) {
        // A kill counts where the campaign is played. Anything felled in the overworld is vanilla's
        // business and advances none of this.
        if (!com.greatorator.tolkienmobs.world.registration.TolkienDimensions.ARDA.equals(player.level().dimension())) return;
        // Check if this is the campaign's Rider dying
        if (Campaign.isCampaignRider(player, victim)) {
            Campaign.onRiderDeath(player);
        }

        List<Quest> quests = row(player);
        boolean changed = false;
        for (int slot = 0; slot < quests.size(); slot++) {
            Quest quest = quests.get(slot);
            if (quest.kind() == Quest.Kind.FETCH || quest.complete() || !answeredBy(quest, victim)) continue;
            Quest after = quest.advanced();
            quests.set(slot, after);
            changed = true;
            player.sendOverlayMessage(after.complete()
                    ? Component.translatable("quest.tolkienmobs.done").withStyle(ChatFormatting.GREEN)
                    : Component.translatable("quest.tolkienmobs.progress",
                            Component.literal(String.valueOf(after.progress())),
                            Component.literal(String.valueOf(after.goal())))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (changed) {
            store(player).setDirty();
            sync(player);
        }
    }

    /**
     * Moves the stone's page on when it is held up somewhere it has not been asked already.
     * <p>
     * The count is of ground rather than of raises: a player who stands still and clicks has asked one
     * question, and the campaign refuses the second one before it ever reaches this. Finishing the page
     * here rather than at a giver is the same rule every self-finishing page follows - the answer is its
     * own proof, and there is nothing to carry back to a bench.
     *
     * @return whether a page took the count
     */
    public static boolean progressSurvey(ServerPlayer player) {
        List<Quest> quests = row(player);
        for (int slot = 0; slot < quests.size(); slot++) {
            Quest quest = quests.get(slot);
            if (quest.kind() != Quest.Kind.SURVEY || quest.complete()) continue;
            Quest after = quest.advanced();
            quests.set(slot, after);
            store(player).setDirty();
            sync(player);
            if (after.complete()) {
                // The last spot is where the stone says its piece, not where the work is paid: the page
                // is somebody's to take back, and a survey of ground that settled itself in a field
                // would leave the one who lent the stone never hearing what it said.
                player.sendSystemMessage(Component.translatable("campaign.tolkienmobs.beryl.finished")
                        .withStyle(ChatFormatting.AQUA));
            } else {
                player.sendOverlayMessage(Component.translatable("quest.tolkienmobs.progress",
                                Component.literal(String.valueOf(after.progress())),
                                Component.literal(String.valueOf(after.goal())))
                        .withStyle(ChatFormatting.GRAY));
            }
            return true;
        }
        return false;
    }

    /**
     * Reads every fetch quest's progress off the pack, since what a player carries is the progress and
     * keeping a second copy of it in the file would only let the two drift apart.
     */
    public static void refreshFetch(ServerPlayer player) {
        List<Quest> quests = row(player);
        boolean changed = false;
        for (int slot = 0; slot < quests.size(); slot++) {
            Quest quest = quests.get(slot);
            if (quest.kind() != Quest.Kind.FETCH) continue;
            int carried = Math.min(quest.goal(), countOf(player, quest));
            if (carried == quest.progress()) continue;
            quests.set(slot, quest.withProgress(carried));
            changed = true;
        }
        if (changed) {
            store(player).setDirty();
            sync(player);
        }
    }

    /**
     * Settles any page the ground has finished. A location page asks to be walked to a place or to a
     * point, and standing in it is the whole of the work, so it is paid where the player stands.
     */
    public static void checkArrival(ServerPlayer player) {
        List<Quest> quests = row(player);
        for (int slot = quests.size() - 1; slot >= 0; slot--) {
            Quest quest = quests.get(slot);
            if (!quest.walks()) continue;
            // The dead-stones search and the watcher rubbing are done with the hands, not by standing in
            // the place's circle: they settle on using a stone (see searchDeadStone and rubWatcher).
            if (Campaign.searchesDeadStones(quest) || Campaign.rubsWatchers(quest)) continue;
            // Built ground is looked for in the campaign's own record rather than in the page,
            // because its ground did not exist when the page was written.
            boolean here = quest.isSite() ? Sites.reached(player) : arrived(player, quest.spot());
            if (!here) continue;
            settleSelf(player, slot);
        }
    }

    /** Whether a location page's ground is under the player: its place's circle, or its own reach. */
    private static boolean arrived(ServerPlayer player, @Nullable Quest.Spot spot) {
        if (spot == null) return false;
        if (spot.place() != null) {
            Places.Place here = Places.at(player);
            return here != null && spot.place().equals(here.id());
        }
        double reach = spot.radius();
        return spot.centre().distToCenterSqr(player.position()) <= reach * reach;
    }

    /**
     * Settles a dialogue page whose conversation has been read to the end. The client knows only which
     * page of talk it put away - the words are its own - so it says that, and the book decides what
     * finishing it is worth.
     *
     * @return whether a page was settled by it
     */
    public static boolean finishTalk(ServerPlayer player, String page) {
        if (page.isEmpty()) return false;
        List<Quest> quests = row(player);
        for (int slot = 0; slot < quests.size(); slot++) {
            if (!page.equals(quests.get(slot).leaf())) continue;
            settleSelf(player, slot);
            return true;
        }
        return false;
    }

    /**
     * Settles a dialogue page that asked to be spoken to a named body, when that body is spoken to.
     *
     * @return whether a page was settled by it
     */
    public static boolean spokeTo(ServerPlayer player, String name) {
        if (name.isEmpty()) return false;
        List<Quest> quests = row(player);
        for (int slot = 0; slot < quests.size(); slot++) {
            String person = quests.get(slot).person();
            if (person == null || !person.equalsIgnoreCase(name)) continue;
            settleSelf(player, slot);
            return true;
        }
        return false;
    }

    /**
     * Settles the dead-stones page when the player searches one of the watching-stones. Any dead statue
     * standing inside the page's own place answers: the player chooses which stone to search, and the
     * page's own settle hands the cracked heart over.
     *
     * @return whether a page was settled by it
     */
    public static boolean searchDeadStone(ServerPlayer player, BlockPos at) {
        if (!(player.level() instanceof ServerLevel level)) return false;
        List<Quest> quests = row(player);
        for (int slot = quests.size() - 1; slot >= 0; slot--) {
            Quest quest = quests.get(slot);
            if (!Campaign.searchesDeadStones(quest)) continue;
            Quest.Spot spot = quest.spot();
            if (spot == null || spot.place() == null) continue;
            if (!inPlace(level, spot.place(), at)) continue;
            settleSelf(player, slot);
            return true;
        }
        return false;
    }

    /** What came of using one of the Watchers while carrying page 3-4. */
    public enum Rub {
        /** The click was not the rubbing page's: the statue has nothing to do with it. */
        NONE,
        /** One charcoal and one paper were spent, the page settled, and the rubbing went into the pack. */
        RUBBED,
        /** The page is carried at the Watchers, but the charcoal or the paper is missing. */
        MISSING_ITEMS
    }

    /**
     * Takes page 3-4's rubbing from one of the Watchers. Any living watcher statue inside the Watchers
     * place answers: the player must carry the page, a piece of charcoal and a piece of paper, and the
     * charcoal and paper are spent as the page's own settle hands the Statue Rubbing over. Without both
     * items the click says what is needed and spends nothing.
     */
    public static Rub rubWatcher(ServerPlayer player, BlockPos at) {
        if (!(player.level() instanceof ServerLevel level)) return Rub.NONE;
        List<Quest> quests = row(player);
        for (int slot = quests.size() - 1; slot >= 0; slot--) {
            Quest quest = quests.get(slot);
            if (!Campaign.rubsWatchers(quest)) continue;
            Quest.Spot spot = quest.spot();
            if (spot == null || spot.place() == null) continue;
            if (!inPlace(level, spot.place(), at)) continue;
            if (!carries(player, Items.CHARCOAL) || !carries(player, Items.PAPER)) {
                player.sendSystemMessage(Component.translatable(RUBBING_NEEDS).withStyle(ChatFormatting.GRAY));
                return Rub.MISSING_ITEMS;
            }
            spend(player, Items.CHARCOAL, 1);
            spend(player, Items.PAPER, 1);
            settleSelf(player, slot);
            return Rub.RUBBED;
        }
        return Rub.NONE;
    }

    /**
     * Whether a block lies inside the circle of a named place in this level. A place the world has not
     * written down yet falls back to its pin with the default reach, so a page can still be done where
     * the pin stands.
     */
    private static boolean inPlace(ServerLevel level, String id, BlockPos at) {
        BlockPos centre;
        double reach;
        Places.Place place = Places.place(level, id);
        if (place != null && place.dimension().equals(level.dimension())) {
            centre = place.centre();
            reach = place.radius();
        } else {
            centre = Pins.at(level, id);
            reach = Places.DEFAULT_RADIUS;
        }
        return centre != null && centre.distSqr(at) <= reach * reach;
    }

    /** Whether the player carries at least one of an item anywhere in the pack, off hand included. */
    private static boolean carries(ServerPlayer player, Item item) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(item)) return true;
        }
        return false;
    }

    /** Takes a number of an item out of the pack, off hand included, and no more than are there. */
    private static void spend(ServerPlayer player, Item item, int count) {
        var inventory = player.getInventory();
        int left = count;
        for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(item)) continue;
            int taken = Math.min(left, stack.getCount());
            stack.shrink(taken);
            left -= taken;
        }
    }

    /**
     * Pays a page the world finished on the spot, through the same hand-in as any other: standing,
     * goods, courage, and a front moving on with it. A page that settles itself must not be worth less
     * than one carried back to a hall, or there would be no reason to write one.
     */
    private static void settleSelf(ServerPlayer player, int slot) {
        List<Quest> quests = row(player);
        if (slot < 0 || slot >= quests.size()) return;
        Quest quest = quests.remove(slot);
        store(player).setDirty();
        pay(player, quest);
        sync(player);
        Campaign.announceNext(player);
    }

    /** Whether the book holds a story page, which is what stands in for a pointer to the next one. */
    public static boolean carriesStory(ServerPlayer player) {
        for (Quest quest : row(player)) {
            if (quest.story()) return true;
        }
        return false;
    }

    /**
     * The page of talk this player is carrying and has not heard yet, which is what a giver opens
     * when they are asked for the rest of it. Null when the work in hand is not words.
     */
    @Nullable
    public static String carriedTale(ServerPlayer player) {
        for (Quest quest : row(player)) {
            if (!quest.talks() || quest.complete()) continue;
            String leaf = quest.leaf();
            if (leaf != null) return leaf;
        }
        return null;
    }

    /** Whether a giver of this name may take a page: anyone, unless the page names somebody. */
    public static boolean canTurnIn(Quest quest, String giverName) {
        return quest.turnIn().isEmpty() || quest.turnIn().equalsIgnoreCase(giverName);
    }

    /**
     * The body a finished page is owed to, when this giver is not it: what he says instead of paying
     * for work that is somebody else's to take. Null when nothing carried is waiting on another body.
     */
    @Nullable
    public static String owedTo(ServerPlayer player, String giverName) {
        for (Quest quest : row(player)) {
            if (quest.turnIn().isEmpty() || canTurnIn(quest, giverName) || !ready(player, quest)) continue;
            return quest.turnIn();
        }
        return null;
    }

    private static boolean answeredBy(Quest quest, Entity victim) {
        // A page that names one body is answered by that body, and by nothing of its kind: the notes'
        // Wood-troll is a name and a tag rather than an entity type, so an ordinary troll is not him.
        if (Campaign.namesBody(quest, victim)) return true;
        if (quest.kind() == Quest.Kind.FACTION) {
            Alliance alliance = Alliance.byId(quest.target());
            return victim.getType().builtInRegistryHolder().is(alliance.soldiers());
        }
        if (!BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString().equals(quest.target())) return false;
        // A page whose quarry is one camp of a kind counts that camp and not the kind: page 27's six are the
        // goblins in Ulmug's hall, so a goblin met in the wild does not pay it off (see Campaign).
        return Campaign.countsKill(quest, victim);
    }

    // ---- handing work in ----

    /**
     * Pays the first quest the player has finished, if any.
     *
     * @return whether a quest was paid, which is what decides how a giver answers a right click
     */
    public static boolean turnInFirst(ServerPlayer player, String giverName) {
        List<Quest> quests = row(player);
        for (int slot = 0; slot < quests.size(); slot++) {
            Quest quest = quests.get(slot);
            if (!canTurnIn(quest, giverName) || !ready(player, quest)) continue;
            if (quest.kind() == Quest.Kind.FETCH && !take(player, quest)) continue;
            pay(player, quest);
            quests.remove(slot);
            store(player).setDirty();
            sync(player);
            Campaign.announceNext(player);
            return true;
        }
        return false;
    }

    /** Whether a quest's terms are met: kills are counted, goods are read off the pack. */
    public static boolean ready(ServerPlayer player, Quest quest) {
        return quest.kind() == Quest.Kind.FETCH ? countOf(player, quest) >= quest.goal() : quest.complete();
    }

    private static void pay(ServerPlayer player, Quest quest) {
        // Standing is what a country pays, whatever shape the work takes: the field is the price of
        // the page, not a property of faction work, and a story page may ask for a kill or a delivery.
        Alliance employer = quest.employerAlliance();
        if (employer != null && quest.standing() > 0) {
            FactionStandings.adjust(player, employer, quest.standing());
        }
        for (Quest.Reward reward : quest.rewards()) {
            ItemStack stack = reward.stack();
            if (stack.isEmpty()) continue;
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        // Work seen through is courage earned the long way: one deed, whatever the work was.
        CourageLedger.award(player, CourageLedger.Deed.WORK_DONE);
        player.sendSystemMessage(Component.translatable("quest.tolkienmobs.turned_in", quest.objective())
                .withStyle(ChatFormatting.GREEN));
        player.level().playSound(null, player.blockPosition(), TolkienSounds.LEDGER_COIN.get(),
                SoundSource.PLAYERS, 0.7F, 1.0F);
        // A campaign page moves its front on when it is settled, and only then. The Rider is the
        // campaign's own page and names no single employer, because all three countries asked for him,
        // so every one of them pays its price.
        boolean rider = Campaign.settle(player, quest);
        if (rider && quest.standing() > 0) {
            for (Alliance alliance : Alliance.values()) {
                FactionStandings.adjust(player, alliance, quest.standing());
            }
        }
    }

    private static int countOf(ServerPlayer player, Quest quest) {
        Item item = quest.item();
        if (item == null) return 0;
        int count = 0;
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) count += stack.getCount();
        }
        return count;
    }

    /** Takes exactly the quest's worth of its item out of the pack. */
    private static boolean take(ServerPlayer player, Quest quest) {
        Item item = quest.item();
        if (item == null || countOf(player, quest) < quest.goal()) return false;
        int left = quest.goal();
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(item)) continue;
            int taken = Math.min(left, stack.getCount());
            stack.shrink(taken);
            left -= taken;
        }
        return left == 0;
    }

    // ---- the giver's clock ----

    /** When the player may next be met by a giver, in world time. */
    public static long nextGiver(Player player) {
        ensureLoaded(player.level());
        return NEXT_GIVER.getOrDefault(player.getUUID(), 0L);
    }

    public static void setNextGiver(ServerPlayer player, long when) {
        NEXT_GIVER.put(player.getUUID(), when);
        store(player).setDirty();
    }

    /** Gives a player who has never been offered work a short wait rather than a giver on login. */
    public static void welcome(ServerPlayer player) {
        ensureLoaded(player.level());
        if (NEXT_GIVER.containsKey(player.getUUID())) return;
        NEXT_GIVER.put(player.getUUID(), levelTime(player) + WELCOME_DELAY);
        store(player).setDirty();
    }

    private static long levelTime(ServerPlayer player) {
        return player.level().getGameTime();
    }

    // ---- pluming ----

    /**
     * Sends a player their own book, and the mark for every giver it mentions: an offer still waiting,
     * a quest still in hand, or a quest that is done and can be handed in. A giver of the mainline is
     * marked as such, which is what colours it gold rather than blue.
     */
    public static void sync(ServerPlayer player) {
        ensureLoaded(player.level());
        if (!(player.level() instanceof ServerLevel level)) return;
        Map<UUID, Mark> marks = new HashMap<>();
        for (Offer offer : OFFERS.values()) {
            if (offer.player().equals(player.getUUID())) {
                marks.put(offer.giver(), new Mark(Mark.State.AVAILABLE,
                        QuestGivers.isCampaign(level, offer.giver())));
            }
        }
        for (Quest quest : row(player)) {
            // A quest a command wrote into the book has no giver to mark, so it marks nobody.
            if (!quest.fromNpc()) continue;
            boolean done = ready(player, quest);
            // A page that names the body it goes back to is not paid by whoever is nearest: the
            // one who handed it over wears the work's mark, and only the one it is owed to wears
            // the question mark that means he will take it.
            marks.merge(quest.giverId(), new Mark(
                            done && canTurnIn(quest, QuestGivers.giverName(level, quest.giverId()))
                                    ? Mark.State.TURN_IN
                                    : Mark.State.IN_PROGRESS,
                            QuestGivers.isCampaign(level, quest.giverId())),
                    QuestLedger::later);
            if (!done || quest.turnIn().isEmpty()) continue;
            for (UUID waiting : QuestGivers.named(level, player, quest.turnIn())) {
                marks.merge(waiting, new Mark(Mark.State.TURN_IN,
                        QuestGivers.isCampaign(level, waiting)), QuestLedger::later);
            }
        }
        PacketDistributor.sendToPlayer(player, new QuestSyncManager(List.copyOf(row(player)), Map.copyOf(marks)));
        // A page place in its front is read beside the book, so it travels with it.
        Campaign.sync(player);
        // And so does the direction it sends the player in, since the page it belongs to has just
        // changed: the needle is read off the same row the book is drawn from.
        Waypoint.send(player, List.copyOf(row(player)));
    }

    /** The mark that wins when a giver has two claims on this player's attention. */
    private static Mark later(Mark first, Mark second) {
        return first.state().ordinal() >= second.state().ordinal() ? first : second;
    }

    private static List<Quest> row(Player player) {
        // The world file is read before the row is touched: decoding it rebuilds these maps, so a
        // write that landed before the load would be thrown away by it.
        ensureLoaded(player.level());
        return ACTIVE.computeIfAbsent(player.getUUID(), ignored -> new ArrayList<>());
    }

    private static void ensureLoaded(Level level) {
        instance(level);
    }

    private static QuestLedger store(Player player) {
        return instance(player.level());
    }

    private static QuestLedger instance(Level level) {
        if (level instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            ServerLevel overworld = serverLevel.getServer().getLevel(Level.OVERWORLD);
            if (overworld != null) return overworld.getDataStorage().computeIfAbsent(TYPE);
        }
        return NO_SERVER;
    }

    // ---- saving ----

    private static QuestLedger fromEntries(List<PlayerEntry> players, List<Offer> offers) {
        ACTIVE.clear();
        NEXT_GIVER.clear();
        OFFERS.clear();
        for (PlayerEntry entry : players) {
            ACTIVE.put(entry.player(), new ArrayList<>(entry.quests()));
            NEXT_GIVER.put(entry.player(), entry.nextGiver());
        }
        for (Offer offer : offers) {
            OFFERS.put(offer.giver(), offer);
        }
        // Read without clearing: the maps were just filled from the file.
        return new QuestLedger(false);
    }

    private List<PlayerEntry> players() {
        List<PlayerEntry> entries = new ArrayList<>(ACTIVE.size());
        for (Map.Entry<UUID, List<Quest>> row : ACTIVE.entrySet()) {
            entries.add(new PlayerEntry(row.getKey(), List.copyOf(row.getValue()),
                    NEXT_GIVER.getOrDefault(row.getKey(), 0L)));
        }
        return entries;
    }

    private List<Offer> offers() {
        return List.copyOf(OFFERS.values());
    }

    public record PlayerEntry(UUID player, List<Quest> quests, long nextGiver) {
        public static final Codec<PlayerEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("player").forGetter(PlayerEntry::player),
                Quest.CODEC.listOf().optionalFieldOf("quests", List.of()).forGetter(PlayerEntry::quests),
                Codec.LONG.optionalFieldOf("next_giver", 0L).forGetter(PlayerEntry::nextGiver)
        ).apply(instance, PlayerEntry::new));
    }

    /** One giver's unanswered offer: who is waiting, and what they are asking for. */
    public record Offer(UUID giver, UUID player, Quest quest) {
        public static final Codec<Offer> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("giver").forGetter(Offer::giver),
                UUIDUtil.CODEC.fieldOf("player").forGetter(Offer::player),
                Quest.CODEC.fieldOf("quest").forGetter(Offer::quest)
        ).apply(instance, Offer::new));
    }

    /**
     * Which way a site lies from where the player is standing, as the suffix of its own translation key,
     * or an empty string when they are already on top of it. Eight points rather than a number, because
     * the walking is the errand - a bearing is what tells the player which way to start.
     */
    private static String bearingOf(ServerPlayer player, BlockPos centre) {
        double east = centre.getX() - player.getX();
        double south = centre.getZ() - player.getZ();
        if (Math.abs(east) < 1.0D && Math.abs(south) < 1.0D) return "";
        // Degrees counter-clockwise from east, so north is straight up whatever the map's axes are.
        double degrees = Math.toDegrees(Math.atan2(-south, east));
        return switch ((int) Math.floor((degrees + 22.5D + 360.0D) / 45.0D) % 8) {
            case 0 -> "east";
            case 1 -> "north_east";
            case 2 -> "north";
            case 3 -> "north_west";
            case 4 -> "west";
            case 5 -> "south_west";
            case 6 -> "south";
            default -> "south_east";
        };
    }
}
