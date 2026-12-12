package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.compat.Compat;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.behavior.Actions.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;
import static com.buildwithoutreason.villagersalive.data.Personality.Trait.*;

/**
 * Reactions to the newest nearby village event: building, bells, help, jumps, play, shared interest, music,
 * fireworks, evening gatherings and cured neighbors.
 */
final class EventReactions implements Behavior {
    @Override
    public boolean run(Context c) {
        VillageEvents.Event event = c.event;
        if (event == null || !c.chance(c.config.reactionChance * appeal(event.kind()))) return false;
        Villager v = c.villager;
        Entity actor = event.actor() == null ? null : Compat.entity(c.level, event.actor());
        if (actor != null && !v.hasLineOfSight(actor)) return false;
        switch (event.kind()) {
            case BUILD -> {
                if (!enabled(BUILD_REACTIONS)) return false;
                if (c.is(DISAPPROVES_OF_NOISE) && event.strength() >= 3) disapprove(v);
                return watch(c, actor, event.position(), BUILD_REACTIONS);
            }
            case BELL -> {
                // The first rings remain exclusively vanilla alarm behavior.
                if (!enabled(BELL_REACTIONS) || event.strength() < 3 || c.baby()) return false;
                if (c.is(DISAPPROVES_OF_NOISE)) disapprove(v);
                return watch(c, null, event.position(), BELL_REACTIONS);
            }
            case HELP -> {
                return enabled(HELP_REACTIONS) && event.actor() != null && c.is(SEEKS_PLAYERS) &&
                    start(c, APPROACH, actor, event.position(), HELP_REACTIONS, 80);
            }
            case PLAYER_JUMP, IMITATE_JUMP, IMITATE_SNEAK -> {
                boolean group = event.kind() != VillageEvents.Kind.PLAYER_JUMP;
                Feature feature = group ? GROUP_IMITATION : BABY_IMITATION;
                if (c.baby() && enabled(feature) && enabled(BABY_IMITATION)) {
                    boolean started = start(c, event.kind() == VillageEvents.Kind.IMITATE_SNEAK ? SNEAK : JUMP, actor, event.position(), feature, 60);
                    if (started && !group && enabled(GROUP_IMITATION)) VillageEvents.emit(c.level, VillageEvents.Kind.IMITATE_JUMP, v.position(), v.getUUID());
                    return started;
                }
                if (!group && enabled(JUMP_REACTIONS)) {
                    if (c.is(DISAPPROVES_OF_NOISE)) disapprove(v);
                    if (c.is(WATCHES_COMMOTION)) return watch(c, actor, event.position(), JUMP_REACTIONS);
                }
                return false;
            }
            case CHILD_PLAY -> {
                if (c.baby() || !enabled(CHILD_DISTURBANCE)) return false;
                if (c.is(DISAPPROVES_OF_NOISE) && enabled(DISCIPLINE)) {
                    disapprove(v);
                    if (actor instanceof Villager child && BehaviorEngine.state(child).action != null) {
                        VillagerState childState = BehaviorEngine.state(child);
                        cancel(child, c.level, childState);
                        childState.cooldownUntil = c.now + 160;
                    }
                    return watch(c, actor, event.position(), DISCIPLINE);
                }
                if (c.is(JOINS_PLAY) && enabled(ADULT_PLAY)) return start(c, PLAY, actor, event.position(), ADULT_PLAY, 80);
                return enabled(SUPERVISION) && start(c, SUPERVISE, actor, event.position(), SUPERVISION, 80);
            }
            case INTEREST -> {
                if (!enabled(GROUP_REACTIONS)) return false;
                if (enabled(SHARED_CURIOSITY) && enabled(EVENT_GATHERINGS) && (c.is(SHARES_INTEREST) || c.baby())) {
                    return start(c, APPROACH, null, event.position(), SHARED_CURIOSITY, 80);
                }
                return watch(c, null, event.position(), GROUP_REACTIONS);
            }
            case MUSIC -> { return enabled(JUKEBOX_DANCING) && music(c, event); }
            case FIREWORK -> { return enabled(FIREWORK_REACTIONS) && firework(c, event); }
            case GATHERING -> { return enabled(EVENING_GATHERINGS) && gathering(c, event, actor); }
            case CURED -> { return enabled(CURE_GRATITUDE) && cured(c, event, actor); }
            default -> { return false; }
        }
    }

    /** Music, fireworks and invitations are harder to ignore than ordinary commotion. Still zero when reactions are off. */
    private static double appeal(VillageEvents.Kind kind) {
        return switch (kind) {
            case MUSIC, GATHERING, CURED -> 2.5;
            case FIREWORK -> 3;
            default -> 1;
        };
    }

    private static boolean music(Context c, VillageEvents.Event event) {
        Villager v = c.villager;
        if (c.baby() || c.is(DANCES)) {
            return start(c, DANCE, null, event.position(), JUKEBOX_DANCING, 120) ||
                start(c, JUMP, null, event.position(), JUKEBOX_DANCING, 60);
        }
        // A song that keeps playing wears on grumpy and serious neighbors.
        if (c.is(DISAPPROVES_OF_NOISE)) {
            if (event.strength() < 2) return false;
            disapprove(v);
            return watch(c, null, event.position(), JUKEBOX_DANCING);
        }
        if (c.is(SHY)) return false;
        if ((c.is(INQUISITIVE) || c.is(CHATTY)) && start(c, APPROACH, null, event.position(), JUKEBOX_DANCING, 100)) {
            Expressions.particles(v, ParticleTypes.NOTE, 1);
            return true;
        }
        return c.chance(0.5) && watch(c, null, event.position(), JUKEBOX_DANCING);
    }

    private static boolean firework(Context c, VillageEvents.Event event) {
        Villager v = c.villager;
        if (c.baby() || c.is(DANCES)) {
            if (!start(c, JUMP, null, event.position(), FIREWORK_REACTIONS, 60)) return watch(c, null, event.position(), FIREWORK_REACTIONS);
            Expressions.cheer(v);
            return true;
        }
        if (c.is(SHY)) Expressions.startled(v);
        else if (c.is(DISAPPROVES_OF_NOISE) && event.strength() >= 3) disapprove(v);
        return watch(c, null, event.position(), FIREWORK_REACTIONS);
    }

    /** Joins a neighbor who is gathering villagers in the evening. Loners stay away unless the host is a friend. */
    private static boolean gathering(Context c, VillageEvents.Event event, Entity host) {
        if (host == c.villager) return false;
        boolean friend = host instanceof Villager other && friendOf(c, other);
        if ((c.is(SOLITARY) || c.is(SHY)) && !friend) return false;
        if (!start(c, APPROACH, null, event.position(), EVENING_GATHERINGS, 120)) return false;
        Expressions.chatter(c.villager);
        if (host instanceof Villager other && enabled(RELATIONSHIPS)) {
            c.state.bond(other.getUUID()).change(1, c.now);
            BehaviorEngine.state(other).bond(c.villager.getUUID()).change(1, c.now);
        }
        return true;
    }

    /** Neighbors come to welcome a villager who was just cured. Shy ones watch from where they are. */
    private static boolean cured(Context c, VillageEvents.Event event, Entity patient) {
        if (!(patient instanceof Villager other) || other == c.villager) return false;
        if (c.is(SHY) || c.is(SOLITARY)) return watch(c, other, null, CURE_GRATITUDE);
        if (!start(c, APPROACH, other, null, CURE_GRATITUDE, 100)) return false;
        Expressions.happy(c.villager);
        Expressions.chatter(c.villager);
        if (enabled(RELATIONSHIPS)) {
            c.state.bond(other.getUUID()).change(2, c.now);
            BehaviorEngine.state(other).bond(c.villager.getUUID()).change(2, c.now);
        }
        return true;
    }

    private static boolean friendOf(Context c, Villager other) {
        if (!enabled(RELATIONSHIPS)) return false;
        var bond = c.state.existingBond(other.getUUID());
        return bond != null && bond.friend();
    }
}
