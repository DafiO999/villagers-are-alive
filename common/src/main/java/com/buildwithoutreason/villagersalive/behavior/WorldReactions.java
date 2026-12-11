package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.compat.Compat;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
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

/** Weather and time of day: thunder, rain play, sunrise cheers, unease at dusk and evening gatherings. */
final class WorldReactions implements Behavior {
    static final long DAY = 24000;

    @Override
    public boolean run(Context c) {
        return (enabled(WEATHER_REACTIONS) && weather(c)) || (enabled(TIME_REACTIONS) && time(c)) ||
            (enabled(EVENING_GATHERINGS) && evening(c));
    }

    private static boolean weather(Context c) {
        Villager v = c.villager;
        Vec3 sky = v.position().add(0, 6, 0);
        if (c.level.isThundering()) {
            if (!c.chance(0.2)) return false;
            if (c.baby() || c.is(STORM_SHY)) {
                Expressions.startled(v);
                Villager adult = c.observation.adult();
                if (c.baby() && adult != null && enabled(SEEK_SAFETY) && start(c, APPROACH, adult, null, WEATHER_REACTIONS, 80)) return true;
                return watch(c, null, sky, WEATHER_REACTIONS);
            }
            if (c.is(STORM_GRUMBLER)) {
                disapprove(v);
                return watch(c, null, sky, WEATHER_REACTIONS);
            }
            return false;
        }
        if ((c.baby() || c.is(PLAYS_IN_RAIN)) && c.level.isRainingAt(v.blockPosition().above()) && c.chance(0.25)) {
            if (!start(c, JUMP, null, sky, WEATHER_REACTIONS, 60)) return false;
            Expressions.happy(v);
            return true;
        }
        return false;
    }

    private static boolean time(Context c) {
        Villager v = c.villager;
        long dayTime = Compat.dayTime(c.level);
        long time = Math.floorMod(dayTime, DAY);
        long day = Math.floorDiv(dayTime, DAY);
        if (time < 1500 && c.state.lastDawnCheer != day && (c.baby() || c.is(CHEERS_AT_DAWN))) {
            // At most one sunrise cheer per villager per day, whether or not the roll succeeds.
            c.state.lastDawnCheer = day;
            if (c.chance(0.6) && start(c, JUMP, null, v.position().add(0, 6, 0), TIME_REACTIONS, 60)) {
                Expressions.cheer(v);
                return true;
            }
        }
        if (time >= 12000 && time < 13500 && c.is(UNEASY_AT_DUSK) && c.chance(0.3)) {
            double angle = v.getRandom().nextDouble() * Math.PI * 2;
            return watch(c, null, v.position().add(Math.cos(angle) * 5, 0.5, Math.sin(angle) * 5), TIME_REACTIONS);
        }
        return false;
    }

    /**
     * In the vanilla idle hour before bed, a sociable villager invites neighbors to gather by the village bell, or
     * around itself when it has no meeting point nearby. At most once per villager per evening.
     */
    private static boolean evening(Context c) {
        if (c.baby() || !(c.is(HOSTS_GATHERINGS) || c.is(CHATTY))) return false;
        long dayTime = Compat.dayTime(c.level);
        long time = Math.floorMod(dayTime, DAY);
        long day = Math.floorDiv(dayTime, DAY);
        if (time < 11000 || time >= 12000 || c.state.lastEveningGathering == day || !c.chance(0.15)) return false;
        Villager v = c.villager;
        Vec3 bell = v.getBrain().getMemory(MemoryModuleType.MEETING_POINT)
            .filter(point -> point.dimension().equals(c.level.dimension()))
            .map(GlobalPos::pos).map(Vec3::atBottomCenterOf)
            .filter(point -> point.distanceToSqr(v.position()) < 24 * 24)
            .orElse(null);
        Villager neighbor = c.observation.adult();
        boolean started = bell != null ? start(c, APPROACH, null, bell, EVENING_GATHERINGS, 120)
            : neighbor != null && start(c, LOOK, neighbor, null, EVENING_GATHERINGS, 100);
        if (!started) return false;
        Vec3 spot = bell != null ? bell : v.position();
        c.state.lastEveningGathering = day;
        Expressions.chatter(v);
        VillageEvents.emit(c.level, VillageEvents.Kind.GATHERING, spot, v.getUUID());
        return true;
    }
}
