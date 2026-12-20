package com.greatorator.tolkienmobs.entity.util;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import com.greatorator.tolkienmobs.faction.Alliance;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import java.util.Map;
import java.util.Set;

/**
 * The render state every GeckoLib-rendered mob in this mod uses.
 * <p>
 * GeckoLib 5 stopped handing the entity to models and render layers: a renderer fills a render state
 * during extraction and everything after that reads the state instead. Vanilla's own
 * {@link LivingEntityRenderState} already carries the head angles, walk animation and baby flag, so the
 * mod only needs to add what it tells apart by hand - the colour variant, which used to be read straight
 * off the entity by the model's texture getter, and the bones a mob hides depending on its state.
 * <p>
 * The data map is GeckoLib's too. GeckoLib applies {@code GeoRenderState} to vanilla's render state by
 * mixin, which the compiler cannot see, so a state class of our own has to implement the three methods
 * that route data in and out; keeping all of them on one map here is what stops the class's map and the
 * mixin's from drifting apart.
 */
public class TolkienGeoRenderState extends LivingEntityRenderState implements GeoRenderState {
    private final Map<DataTicket<?>, Object> geckolibData = new Reference2ObjectOpenHashMap<>();

    /** The mob's colour variant, set by the renderer during extraction. */
    public TolkienVariant variant = TolkienVariant.DEFAULT;

    /**
     * Which of the shirriff's six skins a hobbit wears, set by its renderer during extraction, as 0 for a hobbit
     * who is not one of the watch. It outranks the variant: a shirriff is one of six people, and the hat that goes
     * with the skin is drawn from the same number.
     */
    public int shirriff;

    /** Whether a human is in its winter clothing, set by the renderer during extraction. */
    public boolean winter;

    /** Whether a fell spirit is one of the marshes' drowned dead, set by its renderer during extraction. */
    public boolean lying;

    /**
     * Which alliance's giver skin a human wears, set by the renderer during extraction, as 0 for an
     * ordinary human. It outranks the variant and the winter clothing both: a giver wears one skin and
     * nothing about it is random or seasonal.
     */
    public int giverSkin;

    /**
     * The name a giver is wearing, set by its renderer during extraction, so a herald can wear art
     * drawn for that person rather than art drawn for his alliance. Empty for an ordinary human.
     */
    public String giverName = "";

    /**
     * Whether a human is the body minding a built camp, set by the renderer during extraction. A
     * keeper is not a giver and wears no alliance's cloth: he is one of the mod's folk put where a
     * page sent somebody, and he is drawn in the one skin the pack has for that job.
     */
    public boolean campKeeper;

    /**
     * Which ranger skin a Ranger of the North wears, set by the renderer during extraction: 0 for every
     * other human, 1 to 6 for {@code middle-earth/ranger_<n>.png}. A ranger's skin outranks his face
     * variant and the winter clothing, as a keeper's does.
     */
    public int rangerSkin;

    /** The alliance a faction guard serves, set by its renderer during extraction. */
    public Alliance alliance = Alliance.WEST;

    /** Whether a faction guard is one of Narmos's, set by its renderer during extraction. */
    public boolean narmosGuard;

    /**
     * The bones this pass must not draw, set by the renderer during extraction. 5 has no per-model
     * {@code setCustomAnimations} left, so a model that used to hide a prop bone has to say so here and let
     * the renderer hide it, and the set is replaced whole on every pass rather than added to, so a part
     * that comes back is not still hidden.
     */
    public Set<String> hiddenBones = Set.of();

    /** Whether this body stands in one of the mod's own scenes, set by the renderer during extraction. */
    public boolean sceneBody;

    /** Whether this body's line is the one being said, set by the renderer during extraction. */
    public boolean sceneSpeaking;

    /** How far the head is turned from the body's own facing, in degrees, eased between frames. */
    public float headYaw;

    /** How far the arm is up, nought to one, eased between frames. */
    public float armRaise;

    /** Whether this body is walking in one of the mod's scenes, set by the renderer during extraction. */
    public boolean sceneWalking;

    /** Where in its stride a walking body is, in ticks, with the frame's part of a tick folded in. */
    public float sceneStride;

    /** Whether this body has a scroll in its hand, set by the renderer during extraction. A body reading */
    /** aloud holds the paper up to its face rather than out in front of it, so the arm's rise is its own. */
    public boolean sceneReading;

    @Override
    public <D> void addGeckolibData(DataTicket<D> dataTicket, D data) {
        this.geckolibData.put(dataTicket, data);
    }

    @Override
    public boolean hasGeckolibData(DataTicket<?> dataTicket) {
        return this.geckolibData.containsKey(dataTicket);
    }

    @Override
    public Map<DataTicket<?>, Object> getDataMap() {
        return this.geckolibData;
    }
}
