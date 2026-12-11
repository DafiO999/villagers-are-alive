package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.server.level.ServerLevel;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif

/** Everything the stages of one scheduled decision share. */
final class Context {
    final Villager villager;
    final ServerLevel level;
    final VillagerState state;
    final AliveConfig config;
    final long now;
    final Observation observation;
    final VillageEvents.Event event;
    final boolean attacked;

    Context(Villager villager, ServerLevel level, VillagerState state, AliveConfig config, long now,
        Observation observation, VillageEvents.Event event, boolean attacked) {
        this.villager = villager;
        this.level = level;
        this.state = state;
        this.config = config;
        this.now = now;
        this.observation = observation;
        this.event = event;
        this.attacked = attacked;
    }

    Personality personality() { return state.personality; }
    boolean is(Personality.Trait trait) { return state.personality.has(trait); }
    boolean baby() { return villager.isBaby(); }
    boolean chance(double probability) { return Actions.chance(villager, probability); }
}
