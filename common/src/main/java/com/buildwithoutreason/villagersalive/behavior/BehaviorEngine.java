package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.compat.Compat;
import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.data.AliveVillager;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.entity.player.Player;
import static com.buildwithoutreason.villagersalive.behavior.Actions.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;
import static com.buildwithoutreason.villagersalive.data.Personality.Trait.*;

/**
 * Schedules each villager's observations and runs the decision pipeline. Fear always runs first; afterwards the
 * first stage that starts something ends the decision.
 */
public final class BehaviorEngine {
    private static final Behavior FEAR = new FearBehavior();
    private static final List<Behavior> STAGES = List.of(
        new MourningBehavior(), new EventReactions(), new PlayerReactions(), new WorldReactions(), new SocialBehavior(), new AmbientBehavior());

    private BehaviorEngine() {}

    public static VillagerState state(Villager villager) { return ((AliveVillager) villager).villagersalive$state(); }

    /** The player's memory with any familiarity lost to absence already applied. */
    public static PlayerMemory remember(VillagerState state, UUID player, long now) {
        PlayerMemory memory = state.memory(player);
        if (VillagersAlive.config().allows(FAMILIARITY_DECAY)) memory.decay(now, VillagersAlive.config().familiarityDecayTicks);
        return memory;
    }

    public static void tick(Villager villager) {
        VillagersAlive.reloadIfChanged();
        if (!(villager.level() instanceof ServerLevel level)) return;
        AliveConfig config = VillagersAlive.config();
        VillagerState state = state(villager);
        long now = level.getGameTime();
        if (state.personality == null) state.personality = Personality.choose(config.personalityWeights, villager.getRandom()::nextInt);
        boolean baby = villager.isBaby();
        boolean grewUp = state.wasBaby == Boolean.TRUE && !baby;
        state.wasBaby = baby;
        if (grewUp && config.enabled) Greetings.grewUp(villager, state, now);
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
        hint(villager, level, state, now);
        VillageEvents.Event event = VillageEvents.newest(level, villager.position(), state.lastEvent, config.observationDistance);
        if (event != null && (event.kind() == VillageEvents.Kind.ATTACK || event.kind() == VillageEvents.Kind.HELP) && event.actor() != null) {
            Entity actor = Compat.entity(level, event.actor());
            if (actor != null && !villager.hasLineOfSight(actor)) {
                state.lastEvent = event.id();
                event = null;
            }
        }
        boolean attacked = event != null && event.kind() == VillageEvents.Kind.ATTACK && enabled(ATTACK_REACTIONS);
        if (attacked) {
            state.fearUntil = now + 120;
            state.lastThreat = event.position();
            if (enabled(DISTRUST) && event.actor() != null && Compat.entity(level, event.actor()) instanceof ServerPlayer) {
                state.memory(event.actor()).distrustUntil = now + config.distrustDurationTicks;
            }
        }
        if (event != null && event.kind() == VillageEvents.Kind.HELP && enabled(HELP_REACTIONS) && enabled(FAMILIARITY) &&
            event.actor() != null && Compat.entity(level, event.actor()) instanceof ServerPlayer) {
            // Protection earns comfort even while vanilla panic still owns movement.
            PlayerMemory memory = remember(state, event.actor(), now);
            memory.familiarity = Math.min(100, memory.familiarity + (state.personality.has(GRATEFUL) ? 4 : 2));
            memory.distrustUntil = Math.min(memory.distrustUntil, now + 200);
            memory.lastSeen = now;
            state.lastEvent = event.id();
        }
        if (!eligible(villager)) {
            if (event != null) {
                state.lastEvent = event.id();
                busyBellReaction(villager, state, event, config, now);
            }
            return;
        }
        if (!attacked && (state.action != null || now < state.cooldownUntil)) return;
        Observation observation = new Observation(villager, level);
        if (observation.player != null && enabled(FAMILIARITY)) {
            UUID player = observation.player.getUUID();
            long absence = state.memory(player).absence(now);
            PlayerMemory memory = remember(state, player, now);
            Greetings.notice(villager, state, observation.player, memory, absence, now);
            memory.visit(now);
        }
        if (event != null) state.lastEvent = event.id();
        Context context = new Context(villager, level, state, config, now, observation, event, attacked);
        if (attacked || observation.danger != null || state.fearUntil > now) {
            if (FEAR.run(context)) return;
            if (observation.danger != null) return;
        }
        if (state.action != null) return;
        for (Behavior stage : STAGES) if (stage.run(context)) return;
    }

    /** Working or trading villagers still turn toward a bell that keeps ringing. */
    private static void busyBellReaction(Villager villager, VillagerState state, VillageEvents.Event event, AliveConfig config, long now) {
        if (villager.isBaby() || villager.isSleeping() || villager.isTrading() || event.kind() != VillageEvents.Kind.BELL ||
            event.strength() < 3 || !enabled(BELL_REACTIONS) || now < state.cooldownUntil || !chance(villager, config.reactionChance)) return;
        if (state.personality.has(DISAPPROVES_OF_NOISE)) disapprove(villager);
        if (enabled(EVENT_HEAD_TURNS)) villager.getLookControl().setLookAt(event.position().x, event.position().y, event.position().z);
        cooldown(villager, state, now);
    }

    /** Crouching and looking at a villager briefly reveals its personality as particles. Works even while busy. */
    private static void hint(Villager villager, ServerLevel level, VillagerState state, long now) {
        if (now < state.hintUntil || villager.isSleeping() || !enabled(PERSONALITY_HINTS)) return;
        Player nearest = level.getNearestPlayer(villager, 6);
        if (nearest instanceof ServerPlayer player && !player.isSpectator() && player.isShiftKeyDown() &&
            PlayerReactions.staring(player, villager) && villager.hasLineOfSight(player)) {
            Expressions.hint(villager, state.personality);
            state.hintUntil = now + 100;
        }
    }
}
