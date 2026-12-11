package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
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

/** Reactions to the nearest visible player: greetings, imitation, stares, following, sneaking, jumping, approaches, gifts. */
final class PlayerReactions implements Behavior {
    @Override
    public boolean run(Context c) {
        ServerPlayer player = c.observation.player;
        if (player == null) return false;
        Villager v = c.villager;
        VillagerState s = c.state;
        PlayerMemory memory = s.memory(player.getUUID());
        double distance = v.distanceTo(player);
        boolean familiar = enabled(FAMILIARITY) && memory.familiar();
        boolean distrust = enabled(DISTRUST) && memory.distrusts(c.now);
        if (!player.getUUID().equals(s.watchedPlayer)) {
            s.watchedPlayer = player.getUUID();
            s.stareObservations = 0;
            s.followingObservations = 0;
            s.previousPlayerDistance = distance;
            s.previousYaw = player.getYRot();
            s.previousPlayerPosition = player.position();
            s.previousVillagerPosition = v.position();
        }
        s.stareObservations = staring(player, v) ? s.stareObservations + 1 : 0;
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
        // Welcomes, heroes and saviors are greeted without waiting for an ordinary reaction roll.
        if (!distrust && Greetings.greet(c, player, memory)) return true;
        if (!c.chance(c.config.reactionChance * (familiar ? 1.2 : 1))) return false;
        if (enabled(GIFTS) && enabled(FAMILIARITY) && !distrust && c.is(GENEROUS) &&
            memory.canGift(c.now, c.config.giftFamiliarity, c.config.giftCooldownTicks) && c.chance(0.3)) {
            // The attempt itself starts the cooldown, so an interrupted walk does not retry every observation.
            memory.lastGift = c.now;
            if (start(c, GIFT, player, null, GIFTS, 120)) return true;
        }
        if (c.baby()) return baby(c, player, memory, familiar, distrust, lookingAround);
        if (distrust || (c.is(SHY) && (!familiar || player.isSprinting()) && enabled(RUN_REACTIONS))) {
            boolean retreated = retreat(c, player.position(), RUN_REACTIONS);
            if (retreated && distrust) Expressions.particles(v, ParticleTypes.ANGRY_VILLAGER, 1);
            return retreated;
        }
        if (enabled(STARE_REACTIONS) && s.stareObservations >= 3) {
            s.stareObservations = 0;
            if (c.is(DISAPPROVES_OF_NOISE)) disapprove(v);
            return c.is(RETREATS_FROM_STARES) ? retreat(c, player.position(), STARE_REACTIONS) : watch(c, player, null, STARE_REACTIONS);
        }
        if (enabled(FOLLOW_REACTIONS) && s.followingObservations >= 3) {
            s.followingObservations = 0;
            if (c.is(DISAPPROVES_OF_NOISE)) disapprove(v);
            return watch(c, player, null, FOLLOW_REACTIONS);
        }
        if (player.isShiftKeyDown() && enabled(SNEAK_REACTIONS)) return watch(c, player, null, SNEAK_REACTIONS);
        if (!player.onGround() && enabled(JUMP_REACTIONS)) {
            if (c.is(DISAPPROVES_OF_NOISE)) disapprove(v);
            if (c.is(WATCHES_COMMOTION)) return watch(c, player, null, JUMP_REACTIONS);
        }
        if (c.is(SEEKS_PLAYERS) || (c.is(SEEKS_FAMILIAR_PLAYERS) && (familiar || memory.wantsAttention(c.now)))) {
            boolean started = start(c, APPROACH, player, null, PLAYER_APPROACH, 80);
            if (started && familiar) Expressions.affection(v);
            return started;
        }
        return c.is(WATCHES_PLAYERS) && enabled(OBSERVE_ACTIVITIES) && watch(c, player, null, OBSERVE_ACTIVITIES);
    }

    private static boolean baby(Context c, ServerPlayer player, PlayerMemory memory, boolean familiar, boolean distrust, boolean lookingAround) {
        Villager v = c.villager;
        if (distrust) return enabled(BABY_FEAR) && retreat(c, player.position(), BABY_FEAR);
        if (enabled(ATTENTION_SEEKING) && memory.wantsAttention(c.now)) {
            memory.attention = 0;
            return start(c, APPROACH, player, null, ATTENTION_SEEKING, 80);
        }
        if (enabled(BABY_IMITATION) && (player.isShiftKeyDown() || !player.onGround() || lookingAround)) {
            Action.Kind kind = player.isShiftKeyDown() ? SNEAK : !player.onGround() ? JUMP : MIMIC_LOOK;
            boolean result = start(c, kind, player, null, BABY_IMITATION, 60);
            if (result && enabled(GROUP_IMITATION) && (kind == SNEAK || kind == JUMP)) {
                VillageEvents.emit(c.level, kind == SNEAK ? VillageEvents.Kind.IMITATE_SNEAK : VillageEvents.Kind.IMITATE_JUMP, v.position(), v.getUUID());
            }
            return result;
        }
        if (player.isSprinting() && enabled(RUN_REACTIONS)) return watch(c, player, null, RUN_REACTIONS);
        return enabled(BABY_FOLLOWING) && (familiar || c.chance(0.35)) && start(c, FOLLOW, player, null, BABY_FOLLOWING, 100);
    }

    static boolean staring(ServerPlayer player, Villager v) {
        Vec3 toVillager = v.getEyePosition().subtract(player.getEyePosition()).normalize();
        return player.getLookAngle().dot(toVillager) > 0.97;
    }
}
