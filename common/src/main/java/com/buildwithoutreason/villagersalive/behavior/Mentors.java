package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.util.UUID;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import static com.buildwithoutreason.villagersalive.behavior.Action.Kind.*;
import static com.buildwithoutreason.villagersalive.behavior.Actions.*;
import static com.buildwithoutreason.villagersalive.config.Feature.*;

/** Children spend time with a familiar adult and remember them after growing up. */
final class Mentors {
    private static final double LESSON_DISTANCE_SQR = 4 * 4;

    private Mentors() {}

    static boolean interact(Context c) {
        if (c.baby()) return enabled(ADULT_IMITATION) && enabled(LEARNING) && lesson(c);
        UUID id = c.state.mentor();
        if (id == null || c.now < c.state.nextMentorGreeting) return false;
        for (Villager adult : c.observation.villagers) {
            if (id.equals(adult.getUUID()) && !adult.isBaby() && eligible(adult)) return greet(c, adult);
        }
        return false;
    }

    private static boolean lesson(Context c) {
        if (c.state.mentor() != null && !c.chance(0.5)) return false;
        Villager adult = lessonPartner(c);
        if (adult == null) return false;
        if (c.villager.distanceToSqr(adult) > LESSON_DISTANCE_SQR) {
            return start(c, FOLLOW, adult, null, VILLAGE_MENTORS, 100);
        }
        if (!start(c, LEARN, adult, null, VILLAGE_MENTORS, 100)) return false;
        c.state.learnFrom(adult.getUUID());
        if (answer(c, adult)) Expressions.agree(adult);
        return true;
    }

    private static Villager lessonPartner(Context c) {
        UUID mentor = c.state.mentor();
        UUID candidate = c.state.mentorCandidate();
        Villager nearest = null;
        for (Villager adult : c.observation.villagers) {
            if (adult.isBaby() || !eligible(adult)) continue;
            if (mentor != null) {
                if (mentor.equals(adult.getUUID())) return adult;
                continue;
            }
            if (c.villager.distanceToSqr(adult) > LESSON_DISTANCE_SQR) break;
            if (adult.getBrain().getMemory(MemoryModuleType.JOB_SITE)
                .filter(site -> site.dimension().equals(c.level.dimension())).isEmpty()) continue;
            if (adult.getUUID().equals(candidate)) return adult;
            if (nearest == null) nearest = adult;
        }
        return nearest;
    }

    private static boolean greet(Context c, Villager adult) {
        Action.Kind gesture = enabled(DESTINATION_CHANGES) ? SOCIAL : LOOK;
        if (!start(c, gesture, adult, null, VILLAGE_MENTORS, 80)) return false;
        c.state.nextMentorGreeting = c.now + WorldReactions.DAY;
        Expressions.happy(c.villager);
        Expressions.agree(c.villager);
        if (answer(c, adult)) Expressions.chatter(adult);
        return true;
    }

    private static boolean answer(Context c, Villager adult) {
        VillagerState state = BehaviorEngine.state(adult);
        return c.now >= state.cooldownUntil && start(adult, state, LOOK, c.villager, null, VILLAGE_MENTORS, c.now, 60);
    }
}
