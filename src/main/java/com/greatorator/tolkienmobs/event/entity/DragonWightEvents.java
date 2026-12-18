package com.greatorator.tolkienmobs.event.entity;

import com.greatorator.tolkienmobs.entity.boss.DragonWightEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;

import static com.greatorator.tolkienmobs.TolkienMobsMain.MODID;

/** The Dragon Wight flies over the Withered Heath without tearing the heath apart. */
@EventBusSubscriber(modid = MODID)
public final class DragonWightEvents {
    private DragonWightEvents() {
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        if (event.getEntity() instanceof DragonWightEntity) {
            event.setCanGrief(false);
        }
    }
}
