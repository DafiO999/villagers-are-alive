package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.util.function.DoubleSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;
import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;

/** Starting, bounding and cancelling actions. Every action start goes through {@link #start}. */
public final class Actions {
    private static DoubleSupplier testRandom;

    private Actions() {}

    /** Only idle, play and meeting time are available to ambient overlays. */
    public static boolean eligible(Villager v) {
        if (!v.isAlive() || v.isNoAi() || v.isSleeping() || v.isTrading() || v.isPassenger() || v.isInWater() || v.isOnFire()) return false;
        if (v.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET) ||
            v.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY_ENTITY) ||
            v.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)) return false;
        Activity activity = v.getBrain().getActiveNonCoreActivity().orElse(Activity.IDLE);
        return activity == Activity.IDLE || activity == Activity.MEET || activity == Activity.PLAY;
    }

    static boolean start(Context c, Action.Kind kind, Entity target, Vec3 point, Feature feature, int duration) {
        return start(c.villager, c.state, kind, target, point, feature, c.now, duration);
    }

    static boolean start(Villager v, VillagerState s, Action.Kind kind, Entity target, Vec3 point, Feature feature, long now, int duration) {
        if (!enabled(feature) || s.action != null || !eligible(v)) return false;
        boolean stationary = kind == LOOK || kind == MIMIC_LOOK || kind == JUMP || kind == SNEAK || kind == SUPERVISE || kind == LEARN;
        if (!stationary && !enabled(DESTINATION_CHANGES)) return false;
        if (!v.getNavigation().isDone() || v.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) return false;
        ServerLevel level = (ServerLevel) v.level();
        long until = now + Math.min(duration, VillagersAlive.config().maxBehaviorDurationTicks);
        if (!VillageEvents.acquire(level, v.getUUID(), v.position(), until)) return false;
        s.action = new Action(kind, target, point, until, feature);
        cooldown(v, s, until);
        if (!s.action.tick(v, level, now)) { cancel(v, level, s); return false; }
        return true;
    }

    static boolean watch(Context c, Entity target, Vec3 point, Feature feature) {
        if (!enabled(feature) || !enabled(EVENT_HEAD_TURNS)) return false;
        Villager v = c.villager;
        if (!enabled(PAUSE_TO_WATCH) || !v.getNavigation().isDone()) {
            if (target != null) v.getLookControl().setLookAt(target, 30, 30);
            else if (point != null) v.getLookControl().setLookAt(point.x, point.y + 1, point.z);
            cooldown(v, c.state, c.now);
            return true;
        }
        return start(c, LOOK, target, point, feature, 40);
    }

    static boolean wander(Context c, Feature feature) {
        Vec3 point = DefaultRandomPos.getPos(c.villager, 6, 3);
        return point != null && start(c, WANDER, null, point, feature, 80);
    }

    static boolean retreat(Context c, Vec3 danger, Feature feature) {
        Vec3 point = DefaultRandomPos.getPosAway(c.villager, 7, 3, danger);
        return point != null && start(c, RETREAT, null, point, feature, 80);
    }

    static void cooldown(Villager v, VillagerState s, long now) {
        AliveConfig config = VillagersAlive.config();
        s.cooldownUntil = now + config.minCooldownTicks + v.getRandom().nextInt(config.maxCooldownTicks - config.minCooldownTicks + 1);
    }

    static void cancel(Villager v, ServerLevel level, VillagerState s) {
        s.action.stop(v);
        s.action = null;
        VillageEvents.release(level, v.getUUID());
    }

    static void disapprove(Villager v) {
        if (!enabled(HEAD_SHAKING)) return;
        v.setUnhappyCounter(30);
        Expressions.disapprove(v);
    }

    static boolean enabled(Feature feature) { return VillagersAlive.config().allows(feature); }

    static boolean chance(Villager v, double probability) {
        DoubleSupplier random = testRandom;
        return (random != null ? random.getAsDouble() : v.getRandom().nextDouble()) < probability;
    }

    /** Game tests replace chance rolls to make a decision deterministic; pass null to restore randomness. */
    public static void setTestRandom(DoubleSupplier random) { testRandom = random; }
}
