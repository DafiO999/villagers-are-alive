package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.behavior.Actions.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;
import static com.buildwithoutreason.villagersalive.data.Personality.Trait.*;

/** Lasting memories of players: welcomes after long absences, raid heroes, saviors and childhood friends. */
final class Greetings {
    private Greetings() {}

    /**
     * Called when a villager notices a player, before the visit is recorded. {@code absence} is measured before
     * familiarity decay moves {@link PlayerMemory#lastSeen}.
     */
    static void notice(Villager v, VillagerState s, ServerPlayer player, PlayerMemory memory, long absence, long now) {
        UUID id = player.getUUID();
        if (enabled(RAID_HEROES) && player.hasEffect(MobEffects.HERO_OF_THE_VILLAGE) && memory.canHonor(now)) {
            memory.lastHonored = now;
            memory.familiarity = Math.min(100, memory.familiarity + (s.personality.has(GRATEFUL) ? 25 : 15));
            memory.distrustUntil = 0;
            s.greet(id, VillagerState.Greeting.HERO, now + 600);
        } else if (enabled(WELCOME_BACK) && absence >= VillagersAlive.config().welcomeBackTicks && memory.familiar() && !memory.distrusts(now)) {
            s.greet(id, VillagerState.Greeting.WELCOME, now + 600);
        }
    }

    /** Runs a pending greeting for this player. Returns true when it started something. */
    static boolean greet(Context c, ServerPlayer player, PlayerMemory memory) {
        VillagerState s = c.state;
        if (s.greetPlayer == null || !s.greetPlayer.equals(player.getUUID())) return false;
        if (c.now >= s.greetUntil) { s.greetPlayer = null; return false; }
        Villager v = c.villager;
        boolean started = switch (s.greeting) {
            case HERO -> hero(c, player);
            case SAVIOR -> enabled(CURE_GRATITUDE) && start(c, APPROACH, player, null, CURE_GRATITUDE, 100);
            case WELCOME -> welcome(c, player, memory);
        };
        if (!started) return false;
        switch (s.greeting) {
            case HERO -> Expressions.celebrate(v);
            case SAVIOR -> { Expressions.affection(v); Expressions.agree(v); }
            case WELCOME -> {
                if (memory.lasting() || c.is(SEEKS_PLAYERS) || c.is(SEEKS_FAMILIAR_PLAYERS)) Expressions.affection(v);
                else Expressions.happy(v);
                Expressions.agree(v);
            }
        }
        s.greetPlayer = null;
        s.lastGreeting = c.now;
        return true;
    }

    private static boolean hero(Context c, ServerPlayer player) {
        if (!enabled(RAID_HEROES)) return false;
        if (c.baby()) return start(c, FOLLOW, player, null, RAID_HEROES, 100);
        // Even wary villagers acknowledge a hero, from where they stand.
        if (c.is(WARY_OF_TRADERS) || c.is(SHY)) return watch(c, player, null, RAID_HEROES);
        return start(c, APPROACH, player, null, RAID_HEROES, 100);
    }

    private static boolean welcome(Context c, ServerPlayer player, PlayerMemory memory) {
        if (!enabled(WELCOME_BACK)) return false;
        boolean warm = memory.lasting() || c.is(SEEKS_PLAYERS) || c.is(SEEKS_FAMILIAR_PLAYERS) || c.baby();
        if (warm && start(c, APPROACH, player, null, WELCOME_BACK, 100)) return true;
        return watch(c, player, null, WELCOME_BACK);
    }

    /** A child that grows up keeps the players it knew well as lasting childhood friends. */
    static void grewUp(Villager v, VillagerState s, long now) {
        if (!enabled(CHILDHOOD_FRIENDS) || !enabled(FAMILIARITY)) return;
        boolean any = false;
        for (UUID id : new ArrayList<>(s.players.keySet())) {
            PlayerMemory memory = BehaviorEngine.remember(s, id, now);
            if (memory.familiarity < PlayerMemory.CHILDHOOD_FRIEND || memory.distrusts(now)) continue;
            memory.childhoodFriend = true;
            memory.makeLasting();
            any = true;
        }
        if (any) Expressions.particles(v, ParticleTypes.HAPPY_VILLAGER, 4);
    }
}
