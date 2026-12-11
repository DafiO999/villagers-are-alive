package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.data.VillagerState;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.phys.Vec3;
import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.behavior.Actions.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;
import static com.buildwithoutreason.villagersalive.data.Personality.Trait.*;

/** Small background details: personal space, dropped items, curious children, glances and wandering. */
final class AmbientBehavior implements Behavior {
    @Override
    public boolean run(Context c) {
        if (!c.chance(c.config.reactionChance * 0.5)) return false;
        Villager v = c.villager;
        VillagerState s = c.state;
        Observation o = c.observation;
        Villager nearest = o.villagers.isEmpty() ? null : o.villagers.getFirst();
        if (c.is(SHY) && o.villagers.size() >= 4 && enabled(PERSONAL_SPACE)) {
            Vec3 center = Vec3.ZERO;
            for (Villager neighbor : o.villagers) center = center.add(neighbor.position());
            return retreat(c, center.scale(1.0 / o.villagers.size()), PERSONAL_SPACE);
        }
        if (nearest != null && enabled(PERSONAL_SPACE)) {
            double space = c.personality().personalSpace();
            if (v.distanceToSqr(nearest) < space * space) {
                s.closeObservations = nearest.getUUID().equals(s.closeNeighbor) ? s.closeObservations + 1 : 1;
                s.closeNeighbor = nearest.getUUID();
                if (s.closeObservations >= 3) {
                    s.closeObservations = 0;
                    if (c.is(DISAPPROVES_OF_NOISE)) disapprove(v);
                    return retreat(c, nearest.position(), PERSONAL_SPACE);
                }
            } else {
                s.closeNeighbor = null;
                s.closeObservations = 0;
            }
        }
        if (o.item != null && enabled(ITEM_REACTIONS) && (c.is(INQUISITIVE) || (c.baby() && enabled(BABY_CURIOSITY)))) {
            boolean started = start(c, APPROACH, o.item, null, ITEM_REACTIONS, 80);
            if (started && enabled(SHARED_CURIOSITY)) VillageEvents.emit(c.level, VillageEvents.Kind.INTEREST, o.item.position(), v.getUUID());
            return started;
        }
        if (c.baby() && o.curiosity != null && enabled(BABY_CURIOSITY)) return start(c, APPROACH, o.curiosity, null, BABY_CURIOSITY, 60);
        if (nearest != null && enabled(AMBIENT_GLANCES)) return watch(c, nearest, null, AMBIENT_GLANCES);
        return c.baby() && enabled(BABY_WANDERING) && wander(c, BABY_WANDERING);
    }
}
