package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;

public final class ReactionHooks {
    private ReactionHooks() {}

    public static void interact(Villager villager, Player player) {
        if (!VillagersAlive.config().enabled || !(villager.level() instanceof ServerLevel level)) return;
        if (!VillagersAlive.config().allows(Feature.FAMILIARITY) && !VillagersAlive.config().allows(Feature.ATTENTION_SEEKING)) return;
        PlayerMemory memory = BehaviorEngine.state(villager).memory(player.getUUID());
        memory.interact(level.getGameTime());
    }

    public static void hurt(LivingEntity victim, DamageSource source) {
        if (!VillagersAlive.config().enabled || !(victim.level() instanceof ServerLevel level)) return;
        if (victim instanceof Villager villager) {
            VillagerState state = BehaviorEngine.state(villager);
            state.fearUntil = level.getGameTime() + 120;
            state.lastThreat = source.getSourcePosition();
            if (source.getEntity() instanceof Player attacker && VillagersAlive.config().allows(Feature.DISTRUST)) {
                state.memory(attacker.getUUID()).distrustUntil = level.getGameTime() + VillagersAlive.config().distrustDurationTicks;
            }
            if (VillagersAlive.config().allows(Feature.ATTACK_REACTIONS)) {
                VillageEvents.emit(level, VillageEvents.Kind.ATTACK, villager.position(), source.getEntity() == null ? null : source.getEntity().getUUID());
            }
        } else if (victim instanceof Enemy && source.getEntity() instanceof Player player &&
            VillagersAlive.config().allows(Feature.HELP_REACTIONS)) {
            // Credit protection only when this creature actually threatens a nearby villager.
            boolean protecting = victim instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() instanceof Villager;
            if (protecting) VillageEvents.emit(level, VillageEvents.Kind.HELP, victim.position(), player.getUUID());
        }
    }
}
