package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class ReactionHooks {
    private ReactionHooks() {}

    public static void interact(Villager villager, Player player) {
        if (!VillagersAlive.config().enabled || !(villager.level() instanceof ServerLevel level)) return;
        if (!VillagersAlive.config().allows(Feature.FAMILIARITY) && !VillagersAlive.config().allows(Feature.ATTENTION_SEEKING)) return;
        long now = level.getGameTime();
        BehaviorEngine.remember(BehaviorEngine.state(villager), player.getUUID(), now).interact(now);
    }

    public static void hurt(LivingEntity victim, DamageSource source) {
        if (!VillagersAlive.config().enabled || !(victim.level() instanceof ServerLevel level)) return;
        Entity attacker = source.getEntity();
        // Falls, fire, cacti and other accidents are not attacks and draw no reaction from witnesses.
        if (attacker == null) return;
        if (victim instanceof Villager villager) {
            VillagerState state = BehaviorEngine.state(villager);
            state.fearUntil = level.getGameTime() + 120;
            state.lastThreat = attacker.position();
            if (attacker instanceof Player && VillagersAlive.config().allows(Feature.DISTRUST)) {
                state.memory(attacker.getUUID()).distrustUntil = level.getGameTime() + VillagersAlive.config().distrustDurationTicks;
            }
            if (VillagersAlive.config().allows(Feature.ATTACK_REACTIONS)) {
                VillageEvents.emit(level, VillageEvents.Kind.ATTACK, villager.position(), attacker.getUUID());
            }
        } else if (victim instanceof Enemy && attacker instanceof Player player && VillagersAlive.config().allows(Feature.HELP_REACTIONS)) {
            // Credit protection only when this creature actually threatens a nearby villager.
            if (victim instanceof Mob mob && mob.getTarget() instanceof Villager) {
                VillageEvents.emit(level, VillageEvents.Kind.HELP, victim.position(), player.getUUID());
            }
        }
    }

    /** Friends nearby, including those who arrive within the next minute, may mourn. */
    public static void died(Villager villager) {
        if (!VillagersAlive.config().enabled || !(villager.level() instanceof ServerLevel level)) return;
        if (VillagersAlive.config().allows(Feature.MOURNING)) VillageEvents.death(level, villager.getUUID(), villager.position());
    }

    /** Called on the newly cured villager with the player who cured it. */
    public static void cured(Villager villager, Entity target) {
        if (!VillagersAlive.config().enabled || !(villager.level() instanceof ServerLevel level)) return;
        if (!VillagersAlive.config().allows(Feature.CURE_GRATITUDE) || !(target instanceof Player player)) return;
        long now = level.getGameTime();
        VillagerState state = BehaviorEngine.state(villager);
        PlayerMemory memory = state.memory(player.getUUID());
        memory.savior = true;
        memory.familiarity = Math.min(100, Math.max(memory.familiarity + 40, 50));
        memory.distrustUntil = 0;
        memory.lastSeen = now;
        state.greet(player.getUUID(), VillagerState.Greeting.SAVIOR, now + 600);
        Expressions.affection(villager);
        VillageEvents.emit(level, VillageEvents.Kind.CURED, villager.position(), villager.getUUID());
    }

    public static void music(ServerLevel level, BlockPos jukebox) {
        if (VillagersAlive.config().allows(Feature.JUKEBOX_DANCING)) VillageEvents.emit(level, VillageEvents.Kind.MUSIC, Vec3.atCenterOf(jukebox), null);
    }

    public static void firework(ServerLevel level, Vec3 position) {
        if (VillagersAlive.config().allows(Feature.FIREWORK_REACTIONS)) VillageEvents.emit(level, VillageEvents.Kind.FIREWORK, position, null);
    }
}
