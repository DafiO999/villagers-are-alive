package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.AliveVillager;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;
import static com.buildwithoutreason.villagersalive.data.Personality.*;

public final class BehaviorEngine {
    private BehaviorEngine() {}

    public static VillagerState state(Villager villager) { return ((AliveVillager) villager).villagersalive$state(); }

    public static void tick(Villager villager) {
        if (!(villager.level() instanceof ServerLevel level)) return;
        AliveConfig config = VillagersAlive.config();
        VillagerState state = state(villager);
        long now = level.getGameTime();
        if (state.personality == null) state.personality = Personality.choose(config.personalityWeights, villager.getRandom()::nextInt);
        if (!config.enabled || !villager.isAlive() || villager.isNoAi()) {
            if (state.action != null) cancel(villager, level, state);
            return;
        }
        if (state.action != null) {
            if (now >= state.action.until || !eligible(villager) || ((now + villager.getId()) % 10 == 0 && !state.action.tick(villager, level, now))) {
                cancel(villager, level, state);
            }
        }
        if (state.nextObservation == Long.MIN_VALUE) state.nextObservation = now + Math.floorMod(villager.getId(), config.observationIntervalTicks);
        if (now < state.nextObservation) return;
        // Jitter prevents the same entities from permanently losing a crowded level's budget.
        state.nextObservation = now + config.observationIntervalTicks + villager.getRandom().nextInt(Math.max(1, config.observationIntervalTicks / 4));
        if (!VillageEvents.decision(level)) return;
        VillageEvents.Event event = VillageEvents.newest(level, villager.position(), state.lastEvent, config.observationDistance);
        if (event != null && (event.kind() == VillageEvents.Kind.ATTACK || event.kind() == VillageEvents.Kind.HELP) && event.actor() != null) {
            Entity attacker = level.getEntity(event.actor());
            if (attacker != null && !villager.hasLineOfSight(attacker)) {
                state.lastEvent = event.id();
                event = null;
            }
        }
        boolean attacked = event != null && event.kind() == VillageEvents.Kind.ATTACK && enabled(ATTACK_REACTIONS);
        if (attacked) {
            state.fearUntil = now + 120;
            state.lastThreat = event.position();
            if (enabled(DISTRUST) && event.actor() != null && level.getEntity(event.actor()) instanceof ServerPlayer) {
                state.memory(event.actor()).distrustUntil = now + config.distrustDurationTicks;
            }
        }
        if (event != null && event.kind() == VillageEvents.Kind.HELP && enabled(HELP_REACTIONS) && enabled(FAMILIARITY) &&
            event.actor() != null && level.getEntity(event.actor()) instanceof ServerPlayer) {
            // Protection earns comfort even while vanilla panic still owns movement.
            PlayerMemory memory = state.memory(event.actor());
            memory.familiarity = Math.min(100, memory.familiarity + (state.personality == FRIENDLY ? 4 : 2));
            memory.distrustUntil = Math.min(memory.distrustUntil, now + 200);
            memory.lastSeen = now;
            state.lastEvent = event.id();
        }
        if (!eligible(villager)) {
            if (event != null) {
                state.lastEvent = event.id();
                if (!villager.isBaby() && !villager.isSleeping() && !villager.isTrading() &&
                    event.kind() == VillageEvents.Kind.BELL && event.strength() >= 3 && enabled(BELL_REACTIONS) &&
                    now >= state.cooldownUntil && chance(villager, config.reactionChance)) {
                    if (state.personality == GRUMPY || state.personality == SERIOUS) disapprove(villager);
                    if (enabled(EVENT_HEAD_TURNS)) villager.getLookControl().setLookAt(event.position().x, event.position().y, event.position().z);
                    cooldown(villager, state, now);
                }
            }
            return;
        }
        if (!attacked && (state.action != null || now < state.cooldownUntil)) return;
        Observation observation = new Observation(villager, level);
        if (observation.player != null && enabled(FAMILIARITY)) state.memory(observation.player.getUUID()).visit(now);
        if (event != null) state.lastEvent = event.id();
        if (attacked || observation.danger != null || state.fearUntil > now) {
            if (fear(villager, level, state, observation, event, now)) return;
            if (observation.danger != null) return;
        }
        if (state.action != null) return;
        if (event != null && chance(villager, config.reactionChance) && reactToEvent(villager, state, event, now)) return;
        if (observation.player != null && reactToPlayer(villager, state, observation, now)) return;
        if (chance(villager, config.interactionChance * socialRate(state.personality)) && social(villager, state, observation, now)) return;
        if (chance(villager, config.reactionChance * 0.5)) ambient(villager, state, observation, now);
    }

    /** Only idle, play and meeting time are available to ambient overlays. */
    private static boolean eligible(Villager v) {
        if (!v.isAlive() || v.isNoAi() || v.isSleeping() || v.isTrading() || v.isPassenger() || v.isInWater() || v.isOnFire()) return false;
        if (v.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET) ||
            v.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY_ENTITY) ||
            v.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)) return false;
        Activity activity = v.getBrain().getActiveNonCoreActivity().orElse(Activity.IDLE);
        return activity == Activity.IDLE || activity == Activity.MEET || activity == Activity.PLAY;
    }

    private static boolean fear(Villager v, ServerLevel level, VillagerState s, Observation o, VillageEvents.Event event, long now) {
        boolean attack = event != null && event.kind() == VillageEvents.Kind.ATTACK && enabled(ATTACK_REACTIONS);
        if ((attack || o.danger != null) && s.action != null) cancel(v, level, s);
        if (v.isBaby() && enabled(BABY_FEAR)) {
            if (s.action != null) cancel(v, level, s);
            if (attack || o.danger != null) s.fearUntil = now + 100;
            Entity threat = o.danger;
            Vec3 danger = threat != null ? threat.position() : s.lastThreat != null ? s.lastThreat : v.position();
            s.lastThreat = danger;
            Villager adult = o.adult();
            if (adult != null && enabled(SEEK_SAFETY) && adult.position().distanceToSqr(danger) > v.position().distanceToSqr(danger)) {
                return start(v, s, APPROACH, adult, null, SEEK_SAFETY, now, 80);
            }
            return retreat(v, s, danger, BABY_FEAR, now);
        }
        if (s.personality == TIMID && (attack || o.danger != null)) {
            Vec3 danger = o.danger == null ? event.position() : o.danger.position();
            return retreat(v, s, danger, ATTACK_REACTIONS, now);
        }
        if (attack) {
            if (s.action != null) cancel(v, level, s);
            disapprove(v);
            return watch(v, s, null, event.position(), ATTACK_REACTIONS, now);
        }
        return false;
    }

    private static boolean reactToEvent(Villager v, VillagerState s, VillageEvents.Event event, long now) {
        Entity actor = event.actor() == null ? null : ((ServerLevel) v.level()).getEntity(event.actor());
        if (actor != null && !v.hasLineOfSight(actor)) return false;
        switch (event.kind()) {
            case BUILD -> {
                if (!enabled(BUILD_REACTIONS)) return false;
                if (s.personality == GRUMPY && event.strength() >= 3) disapprove(v);
                return watch(v, s, actor, event.position(), BUILD_REACTIONS, now);
            }
            case BELL -> {
                // The first rings remain exclusively vanilla alarm behavior.
                if (!enabled(BELL_REACTIONS) || event.strength() < 3 || v.isBaby()) return false;
                if (s.personality == GRUMPY || s.personality == SERIOUS) disapprove(v);
                return watch(v, s, null, event.position(), BELL_REACTIONS, now);
            }
            case HELP -> {
                if (!enabled(HELP_REACTIONS) || event.actor() == null) return false;
                return s.personality == FRIENDLY && start(v, s, APPROACH, actor, event.position(), HELP_REACTIONS, now, 80);
            }
            case PLAYER_JUMP, IMITATE_JUMP, IMITATE_SNEAK -> {
                boolean group = event.kind() != VillageEvents.Kind.PLAYER_JUMP;
                Feature feature = group ? GROUP_IMITATION : BABY_IMITATION;
                if (v.isBaby() && enabled(feature) && enabled(BABY_IMITATION)) {
                    boolean started = start(v, s, event.kind() == VillageEvents.Kind.IMITATE_SNEAK ? SNEAK : JUMP, actor, event.position(), feature, now, 60);
                    if (started && !group && enabled(GROUP_IMITATION)) VillageEvents.emit((ServerLevel) v.level(), VillageEvents.Kind.IMITATE_JUMP, v.position(), v.getUUID());
                    return started;
                }
                if (!group && enabled(JUMP_REACTIONS)) {
                    if (s.personality == GRUMPY || s.personality == SERIOUS) disapprove(v);
                    if (s.personality == CURIOUS || s.personality == GRUMPY || s.personality == SERIOUS) return watch(v, s, actor, event.position(), JUMP_REACTIONS, now);
                }
                return false;
            }
            case CHILD_PLAY -> {
                if (v.isBaby() || !enabled(CHILD_DISTURBANCE)) return false;
                if ((s.personality == GRUMPY || s.personality == SERIOUS) && enabled(DISCIPLINE)) {
                    disapprove(v);
                    if (actor instanceof Villager child && state(child).action != null) {
                        cancel(child, (ServerLevel) v.level(), state(child));
                        state(child).cooldownUntil = now + 160;
                    }
                    return watch(v, s, actor, event.position(), DISCIPLINE, now);
                }
                if (s.personality == PLAYFUL && enabled(ADULT_PLAY)) return start(v, s, PLAY, actor, event.position(), ADULT_PLAY, now, 80);
                if (enabled(SUPERVISION)) return start(v, s, SUPERVISE, actor, event.position(), SUPERVISION, now, 80);
                return false;
            }
            case INTEREST -> {
                if (!enabled(GROUP_REACTIONS)) return false;
                if (enabled(SHARED_CURIOSITY) && enabled(EVENT_GATHERINGS) &&
                    (s.personality == CURIOUS || s.personality == Personality.SOCIAL || v.isBaby())) {
                    return start(v, s, APPROACH, null, event.position(), SHARED_CURIOSITY, now, 80);
                }
                return watch(v, s, null, event.position(), GROUP_REACTIONS, now);
            }
            default -> { return false; }
        }
    }

    private static boolean reactToPlayer(Villager v, VillagerState s, Observation o, long now) {
        ServerPlayer player = o.player;
        PlayerMemory memory = s.memory(player.getUUID());
        double distance = v.distanceTo(player);
        boolean familiar = enabled(FAMILIARITY) && memory.familiar();
        boolean distrust = enabled(DISTRUST) && memory.distrusts(now);
        if (!player.getUUID().equals(s.watchedPlayer)) {
            s.watchedPlayer = player.getUUID();
            s.stareObservations = 0;
            s.followingObservations = 0;
            s.previousPlayerDistance = distance;
            s.previousYaw = player.getYRot();
            s.previousPlayerPosition = player.position();
            s.previousVillagerPosition = v.position();
        }
        Vec3 toVillager = v.getEyePosition().subtract(player.getEyePosition()).normalize();
        boolean staring = player.getLookAngle().dot(toVillager) > 0.97;
        s.stareObservations = staring ? s.stareObservations + 1 : 0;
        Vec3 playerMovement = player.position().subtract(s.previousPlayerPosition);
        Vec3 villagerMovement = v.position().subtract(s.previousVillagerPosition);
        boolean following = playerMovement.horizontalDistanceSqr() > 0.25 && villagerMovement.horizontalDistanceSqr() > 0.25 &&
            playerMovement.normalize().dot(villagerMovement.normalize()) > 0.5;
        s.followingObservations = following && distance < 7 && Math.abs(distance - s.previousPlayerDistance) < 1.5 ? s.followingObservations + 1 : 0;
        s.previousPlayerPosition = player.position();
        s.previousVillagerPosition = v.position();
        boolean lookingAround = Math.abs(Mth.wrapDegrees(player.getYRot() - s.previousYaw)) > 30;
        s.previousPlayerDistance = distance;
        s.previousYaw = player.getYRot();
        if (!chance(v, VillagersAlive.config().reactionChance * (familiar ? 1.2 : 1))) return false;
        if (v.isBaby()) {
            if (distrust) return enabled(BABY_FEAR) && retreat(v, s, player.position(), BABY_FEAR, now);
            if (enabled(ATTENTION_SEEKING) && memory.wantsAttention(now)) {
                memory.attention = 0;
                return start(v, s, APPROACH, player, null, ATTENTION_SEEKING, now, 80);
            }
            if (enabled(BABY_IMITATION) && (player.isShiftKeyDown() || !player.onGround() || lookingAround)) {
                Action.Kind kind = player.isShiftKeyDown() ? SNEAK : !player.onGround() ? JUMP : MIMIC_LOOK;
                boolean result = start(v, s, kind, player, null, BABY_IMITATION, now, 60);
                if (result && enabled(GROUP_IMITATION) && (kind == SNEAK || kind == JUMP)) VillageEvents.emit((ServerLevel) v.level(), kind == SNEAK ? VillageEvents.Kind.IMITATE_SNEAK : VillageEvents.Kind.IMITATE_JUMP, v.position(), v.getUUID());
                return result;
            }
            if (player.isSprinting() && enabled(RUN_REACTIONS)) return watch(v, s, player, null, RUN_REACTIONS, now);
            return enabled(BABY_FOLLOWING) && (familiar || chance(v, 0.35)) && start(v, s, FOLLOW, player, null, BABY_FOLLOWING, now, 100);
        }
        if (distrust || (s.personality == TIMID && (!familiar || player.isSprinting()) && enabled(RUN_REACTIONS))) {
            return retreat(v, s, player.position(), RUN_REACTIONS, now);
        }
        if (enabled(STARE_REACTIONS) && s.stareObservations >= 3) {
            s.stareObservations = 0;
            if (s.personality == GRUMPY || s.personality == SERIOUS) disapprove(v);
            return s.personality == GRUMPY ? retreat(v, s, player.position(), STARE_REACTIONS, now) : watch(v, s, player, null, STARE_REACTIONS, now);
        }
        if (enabled(FOLLOW_REACTIONS) && s.followingObservations >= 3) {
            s.followingObservations = 0;
            if (s.personality == GRUMPY || s.personality == SERIOUS) disapprove(v);
            return watch(v, s, player, null, FOLLOW_REACTIONS, now);
        }
        if (player.isShiftKeyDown() && enabled(SNEAK_REACTIONS)) return watch(v, s, player, null, SNEAK_REACTIONS, now);
        if (!player.onGround() && enabled(JUMP_REACTIONS)) {
            if (s.personality == GRUMPY || s.personality == SERIOUS) disapprove(v);
            if (s.personality == CURIOUS || s.personality == GRUMPY || s.personality == SERIOUS) return watch(v, s, player, null, JUMP_REACTIONS, now);
        }
        if (s.personality == FRIENDLY || (s.personality == LONELY && (familiar || memory.wantsAttention(now)))) return start(v, s, APPROACH, player, null, OBSERVE_ACTIVITIES, now, 80);
        if (s.personality == CURIOUS && enabled(OBSERVE_ACTIVITIES)) return watch(v, s, player, null, OBSERVE_ACTIVITIES, now);
        return false;
    }

    private static boolean social(Villager v, VillagerState s, Observation o, long now) {
        Villager child = o.child();
        if (!v.isBaby() && child != null) {
            if (enabled(PROTECTION) && state(child).fearUntil > now) {
                return start(v, s, APPROACH, child, null, PROTECTION, now, 80);
            }
            if (s.personality == PLAYFUL && enabled(ADULT_PLAY)) return start(v, s, PLAY, child, null, ADULT_PLAY, now, 80);
            if (enabled(SUPERVISION) && chance(v, 0.4)) return start(v, s, SUPERVISE, child, null, SUPERVISION, now, 80);
        }
        if (v.isBaby()) {
            if (child != null && enabled(CHILD_PLAY) && state(child).fearUntil <= now) {
                boolean result = start(v, s, PLAY, child, null, CHILD_PLAY, now, 100);
                if (result) VillageEvents.emit((ServerLevel) v.level(), VillageEvents.Kind.CHILD_PLAY, v.position(), v.getUUID());
                return result;
            }
            Villager adult = o.adult();
            if (adult != null && enabled(ADULT_IMITATION) && enabled(LEARNING)) return start(v, s, LEARN, adult, null, LEARNING, now, 80);
            if (enabled(BABY_WANDERING)) return wander(v, s, BABY_WANDERING, now);
            return false;
        }
        if (s.personality == LONELY && enabled(ADULT_WANDERING)) return wander(v, s, ADULT_WANDERING, now);
        for (Villager other : o.villagers) {
            if (other.isBaby() || other.isSleeping() || other.isTrading()) continue;
            Personality theirs = state(other).personality;
            if (enabled(COMPATIBILITY) && (s.personality == TIMID || theirs == TIMID || theirs == LONELY)) continue;
            if (s.personality == GRUMPY && enabled(DISAGREEMENTS) && state(other).action != null &&
                (state(other).action.kind == PLAY || state(other).action.kind == JUMP)) {
                disapprove(v);
                return watch(v, s, other, null, DISAGREEMENTS, now);
            }
            if (enabled(GATHERINGS) && s.personality == Personality.SOCIAL && enabled(CONVERSATIONS)) {
                return start(v, s, Action.Kind.SOCIAL, other, null, GATHERINGS, now, 100);
            }
            if (enabled(CONVERSATIONS) && (s.personality == FRIENDLY || s.personality == Personality.SOCIAL || chance(v, 0.4))) {
                boolean result = start(v, s, Action.Kind.SOCIAL, other, null, CONVERSATIONS, now, 80);
                if (result && state(other).action == null && eligible(other) && other.getNavigation().isDone()) {
                    start(other, state(other), LOOK, v, null, CONVERSATIONS, now, 60);
                }
                return result;
            }
            if (enabled(VILLAGER_FOLLOWING)) return start(v, s, FOLLOW, other, null, VILLAGER_FOLLOWING, now, 80);
        }
        return false;
    }

    private static void ambient(Villager v, VillagerState s, Observation o, long now) {
        Villager nearest = o.villagers.isEmpty() ? null : o.villagers.getFirst();
        if (s.personality == TIMID && o.villagers.size() >= 4 && enabled(PERSONAL_SPACE)) {
            Vec3 center = Vec3.ZERO;
            for (Villager neighbor : o.villagers) center = center.add(neighbor.position());
            retreat(v, s, center.scale(1.0 / o.villagers.size()), PERSONAL_SPACE, now);
            return;
        }
        if (nearest != null && enabled(PERSONAL_SPACE)) {
            double space = s.personality.personalSpace();
            if (v.distanceToSqr(nearest) < space * space) {
                s.closeObservations = nearest.getUUID().equals(s.closeNeighbor) ? s.closeObservations + 1 : 1;
                s.closeNeighbor = nearest.getUUID();
                if (s.closeObservations >= 3) {
                    s.closeObservations = 0;
                    if (s.personality == GRUMPY || s.personality == SERIOUS) disapprove(v);
                    retreat(v, s, nearest.position(), PERSONAL_SPACE, now);
                    return;
                }
            } else { s.closeNeighbor = null; s.closeObservations = 0; }
        }
        if (o.item != null && enabled(ITEM_REACTIONS) &&
            (s.personality == CURIOUS || (v.isBaby() && enabled(BABY_CURIOSITY)))) {
            if (start(v, s, APPROACH, o.item, null, ITEM_REACTIONS, now, 80) && enabled(SHARED_CURIOSITY)) {
                VillageEvents.emit((ServerLevel) v.level(), VillageEvents.Kind.INTEREST, o.item.position(), v.getUUID());
            }
            return;
        }
        if (v.isBaby() && o.curiosity != null && enabled(BABY_CURIOSITY)) {
            start(v, s, APPROACH, o.curiosity, null, BABY_CURIOSITY, now, 60);
            return;
        }
        if (nearest != null && enabled(AMBIENT_GLANCES)) watch(v, s, nearest, null, AMBIENT_GLANCES, now);
        else if (v.isBaby() && enabled(BABY_WANDERING)) wander(v, s, BABY_WANDERING, now);
    }

    private static boolean wander(Villager v, VillagerState s, Feature feature, long now) {
        Vec3 point = DefaultRandomPos.getPos(v, 6, 3);
        return point != null && start(v, s, WANDER, null, point, feature, now, 80);
    }

    private static boolean retreat(Villager v, VillagerState s, Vec3 danger, Feature feature, long now) {
        Vec3 point = DefaultRandomPos.getPosAway(v, 7, 3, danger);
        return point != null && start(v, s, RETREAT, null, point, feature, now, 80);
    }

    private static boolean watch(Villager v, VillagerState s, Entity target, Vec3 point, Feature feature, long now) {
        if (!enabled(feature) || !enabled(EVENT_HEAD_TURNS)) return false;
        if (!enabled(PAUSE_TO_WATCH) || !v.getNavigation().isDone()) {
            if (target != null) v.getLookControl().setLookAt(target, 30, 30);
            else if (point != null) v.getLookControl().setLookAt(point.x, point.y + 1, point.z);
            cooldown(v, s, now);
            return true;
        }
        return start(v, s, LOOK, target, point, feature, now, 40);
    }

    private static boolean start(Villager v, VillagerState s, Action.Kind kind, Entity target, Vec3 point, Feature feature, long now, int duration) {
        if (!enabled(feature) || s.action != null || !eligible(v)) return false;
        if (kind != LOOK && kind != MIMIC_LOOK && kind != JUMP && kind != SNEAK && kind != SUPERVISE && kind != LEARN && !enabled(DESTINATION_CHANGES)) return false;
        if (!v.getNavigation().isDone() || v.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) return false;
        ServerLevel level = (ServerLevel) v.level();
        long until = now + Math.min(duration, VillagersAlive.config().maxBehaviorDurationTicks);
        if (!VillageEvents.acquire(level, v.getUUID(), v.position(), until)) return false;
        s.action = new Action(kind, target, point, until, feature);
        cooldown(v, s, until);
        if (!s.action.tick(v, level, now)) { cancel(v, level, s); return false; }
        return true;
    }

    private static void cooldown(Villager v, VillagerState s, long now) {
        AliveConfig config = VillagersAlive.config();
        s.cooldownUntil = now + config.minCooldownTicks + v.getRandom().nextInt(config.maxCooldownTicks - config.minCooldownTicks + 1);
    }

    private static void cancel(Villager v, ServerLevel level, VillagerState s) {
        s.action.stop(v);
        s.action = null;
        VillageEvents.release(level, v.getUUID());
    }

    private static void disapprove(Villager v) { if (enabled(HEAD_SHAKING)) v.setUnhappyCounter(30); }
    private static boolean enabled(Feature feature) { return VillagersAlive.config().allows(feature); }
    private static boolean chance(Villager v, double probability) { return v.getRandom().nextDouble() < probability; }
    private static double socialRate(Personality p) {
        return switch (p) { case SOCIAL -> 2; case FRIENDLY, PLAYFUL -> 1.3; case TIMID, SERIOUS -> 0.4; default -> 1; };
    }
}
