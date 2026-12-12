package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.Bond;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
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

/** Village life: children, pets, golems, traders, conversations, friendships and rivalries. */
final class SocialBehavior implements Behavior {
    @Override
    public boolean run(Context c) {
        if (!c.chance(c.config.interactionChance * c.personality().sociability())) return false;
        if (enabled(VILLAGE_MENTORS) && Mentors.interact(c)) return true;
        Villager v = c.villager;
        Observation o = c.observation;
        Villager child = o.child();
        if (!c.baby() && child != null) {
            if (enabled(PROTECTION) && BehaviorEngine.state(child).fearUntil > c.now) return start(c, APPROACH, child, null, PROTECTION, 80);
            if (c.is(JOINS_PLAY) && enabled(ADULT_PLAY)) return start(c, PLAY, child, null, ADULT_PLAY, 80);
            if (enabled(SUPERVISION) && c.chance(0.4)) return start(c, SUPERVISE, child, null, SUPERVISION, 80);
        }
        if (o.trader != null && enabled(TRADER_REACTIONS) && trader(c, o.trader)) return true;
        if (c.baby()) return baby(c, child);
        if (c.is(SOLITARY) && enabled(ADULT_WANDERING)) return wander(c, ADULT_WANDERING);
        return neighbors(c);
    }

    private static boolean trader(Context c, Entity trader) {
        if (c.baby()) return c.chance(0.5) && start(c, FOLLOW, trader, null, TRADER_REACTIONS, 80);
        if (c.is(WELCOMES_TRADERS)) {
            if (!start(c, APPROACH, trader, null, TRADER_REACTIONS, 80)) return false;
            Expressions.chatter(c.villager);
            return true;
        }
        if (c.is(WARY_OF_TRADERS)) {
            disapprove(c.villager);
            return watch(c, trader, null, TRADER_REACTIONS);
        }
        return c.chance(0.5) && watch(c, trader, null, TRADER_REACTIONS);
    }

    private static boolean baby(Context c, Villager child) {
        Villager v = c.villager;
        Observation o = c.observation;
        if (o.cat != null && enabled(PET_PLAY) && c.chance(0.5) && start(c, PLAY, o.cat, null, PET_PLAY, 100)) {
            if (enabled(CHILD_PLAY)) VillageEvents.emit(c.level, VillageEvents.Kind.CHILD_PLAY, v.position(), v.getUUID());
            return true;
        }
        if (o.golem != null && enabled(GOLEM_FOLLOWING) && c.chance(0.4) && start(c, FOLLOW, o.golem, null, GOLEM_FOLLOWING, 100)) return true;
        if (child != null && enabled(CHILD_PLAY) && BehaviorEngine.state(child).fearUntil <= c.now) {
            boolean result = start(c, PLAY, child, null, CHILD_PLAY, 100);
            if (result) {
                VillageEvents.emit(c.level, VillageEvents.Kind.CHILD_PLAY, v.position(), v.getUUID());
                Expressions.chatter(v);
            }
            return result;
        }
        Villager adult = o.adult();
        if (adult != null && enabled(ADULT_IMITATION) && enabled(LEARNING)) return start(c, LEARN, adult, null, LEARNING, 80);
        return enabled(BABY_WANDERING) && wander(c, BABY_WANDERING);
    }

    private static boolean neighbors(Context c) {
        Villager v = c.villager;
        VillagerState s = c.state;
        boolean relationships = enabled(RELATIONSHIPS);
        List<Villager> candidates = c.observation.villagers;
        if (relationships) {
            // Friends are sought out first; the list stays ordered by distance otherwise.
            candidates = new ArrayList<>(candidates);
            candidates.sort(Comparator.comparingInt(other -> friend(s, other) ? 0 : 1));
        }
        for (Villager other : candidates) {
            if (other.isBaby() || other.isSleeping() || other.isTrading()) continue;
            VillagerState theirs = BehaviorEngine.state(other);
            Personality their = theirs.personality;
            if (their == null) continue;
            Bond bond = relationships ? s.existingBond(other.getUUID()) : null;
            if (bond != null && bond.rival()) {
                if (c.is(ARGUMENTATIVE) || c.is(DISAPPROVES_OF_NOISE)) {
                    disapprove(v);
                    return watch(c, other, null, RELATIONSHIPS);
                }
                continue;
            }
            boolean friends = bond != null && bond.friend();
            if (enabled(COMPATIBILITY) && !friends && (c.is(SHY) || their.has(AVOIDED_BY_OTHERS))) continue;
            if (c.is(ARGUMENTATIVE) && enabled(DISAGREEMENTS) && theirs.action != null &&
                (theirs.action.kind == PLAY || theirs.action.kind == JUMP)) {
                disapprove(v);
                if (relationships) {
                    s.bond(other.getUUID()).change(-2, c.now);
                    theirs.bond(v.getUUID()).change(-1, c.now);
                }
                return watch(c, other, null, DISAGREEMENTS);
            }
            if (enabled(GATHERINGS) && c.is(HOSTS_GATHERINGS) && enabled(CONVERSATIONS)) {
                return converse(c, other, theirs, GATHERINGS, 100, false);
            }
            if (enabled(CONVERSATIONS) && (c.is(CHATTY) || friends || c.chance(0.4))) {
                return converse(c, other, theirs, CONVERSATIONS, 80, true);
            }
            if (enabled(VILLAGER_FOLLOWING)) return start(c, FOLLOW, other, null, VILLAGER_FOLLOWING, 80);
        }
        return false;
    }

    private static boolean converse(Context c, Villager other, VillagerState theirs, Feature feature, int duration, boolean answer) {
        Villager v = c.villager;
        if (!start(c, SOCIAL, other, null, feature, duration)) return false;
        if (answer && theirs.action == null && eligible(other) && other.getNavigation().isDone()) {
            start(other, theirs, LOOK, v, null, CONVERSATIONS, c.now, 60);
        }
        Expressions.chatter(v);
        if (enabled(RELATIONSHIPS)) {
            Bond mine = c.state.bond(other.getUUID());
            mine.change(1, c.now);
            theirs.bond(v.getUUID()).change(1, c.now);
            if (mine.friend()) {
                Expressions.happy(v);
                Expressions.happy(other);
            }
        }
        return true;
    }

    private static boolean friend(VillagerState s, Villager other) {
        Bond bond = s.existingBond(other.getUUID());
        return bond != null && bond.friend();
    }
}
