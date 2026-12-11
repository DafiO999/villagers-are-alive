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

/** Runs before everything else whenever a villager is attacked, sees a monster or is still frightened. */
final class FearBehavior implements Behavior {
    @Override
    public boolean run(Context c) {
        Villager v = c.villager;
        VillagerState s = c.state;
        Observation o = c.observation;
        boolean threatened = c.attacked || o.danger != null;
        if (threatened && s.action != null) cancel(v, c.level, s);
        if (c.baby() && enabled(BABY_FEAR)) {
            if (s.action != null) cancel(v, c.level, s);
            if (threatened) s.fearUntil = c.now + 100;
            Vec3 danger = o.danger != null ? o.danger.position() : s.lastThreat != null ? s.lastThreat : v.position();
            s.lastThreat = danger;
            Villager adult = o.adult();
            boolean started = adult != null && enabled(SEEK_SAFETY) &&
                adult.position().distanceToSqr(danger) > v.position().distanceToSqr(danger)
                ? start(c, APPROACH, adult, null, SEEK_SAFETY, 80)
                : retreat(c, danger, BABY_FEAR);
            if (started && threatened) Expressions.startled(v);
            return started;
        }
        if (c.is(SHY) && threatened) {
            return retreat(c, o.danger == null ? c.event.position() : o.danger.position(), ATTACK_REACTIONS);
        }
        if (c.attacked) {
            disapprove(v);
            return watch(c, null, c.event.position(), ATTACK_REACTIONS);
        }
        return false;
    }
}
