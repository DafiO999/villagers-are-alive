package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.data.Bond;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.behavior.Actions.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;

/**
 * Friends of a villager that died nearby within the last minute walk to the spot and look down. Children who
 * saw it run to an adult; other witnesses pause to look. Runs after fear, so danger always comes first.
 */
final class MourningBehavior implements Behavior {
    /** Only a death in the last ten seconds draws witnesses who were not friends. */
    private static final long FRESH = 200;

    @Override
    public boolean run(Context c) {
        if (!enabled(MOURNING)) return false;
        VillageEvents.Death death = VillageEvents.newestDeath(c.level, c.villager.position(), c.state.lastMourned, c.config.observationDistance);
        if (death == null) return false;
        Bond bond = enabled(RELATIONSHIPS) ? c.state.existingBond(death.villager()) : null;
        if (bond != null && bond.friend()) {
            // Friends always mourn; retry on a later decision while the vanilla brain keeps the villager busy.
            if (!start(c, MOURN, null, death.position(), MOURNING, 120)) return false;
            c.state.lastMourned = death.id();
            c.state.bonds.remove(death.villager());
            Expressions.grieve(c.villager);
            return true;
        }
        c.state.lastMourned = death.id();
        if (c.now - death.time() > FRESH || !c.chance(c.config.reactionChance * 3)) return false;
        Villager adult = c.observation.adult();
        if (c.baby() && adult != null && enabled(SEEK_SAFETY) && start(c, APPROACH, adult, null, MOURNING, 80)) {
            Expressions.startled(c.villager);
            return true;
        }
        return watch(c, null, death.position(), MOURNING);
    }
}
