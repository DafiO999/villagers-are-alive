package com.buildwithoutreason.villagersalive.tests;

import net.minecraft.gametest.framework.GameTestHelper;
//#if MC >= 1.21.5
//$ import net.fabricmc.fabric.api.gametest.v1.GameTest;
//#else
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//#endif

/**
 * Registers {@link VillageTests} with Fabric's game-test API. Keep in step with {@link VillageTests#ALL}.
 * Every test gets its own batch so it runs alone (see {@link VillageTests}); from 1.21.5 a batch is a test
 * environment, so each test also needs {@code data/villagersalive_tests/test_environment/<test>.json}.
 */
//#if MC >= 1.21.5
//$ public final class FabricVillageTests {
//#else
public final class FabricVillageTests implements FabricGameTest {
//#endif

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:personalities_persist_on_real_entities")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "personalities_persist_on_real_entities")
    //#endif
    public void personalitiesPersistOnRealEntities(GameTestHelper helper) { VillageTests.personalitiesPersistOnRealEntities(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:existing_villagers_acquire_personality")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "existing_villagers_acquire_personality")
    //#endif
    public void existingVillagersAcquirePersonality(GameTestHelper helper) { VillageTests.existingVillagersAcquirePersonality(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:alarms_and_attacks_reach_the_event_queue")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "alarms_and_attacks_reach_the_event_queue")
    //#endif
    public void alarmsAndAttacksReachTheEventQueue(GameTestHelper helper) { VillageTests.alarmsAndAttacksReachTheEventQueue(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:accidents_are_not_attacks")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "accidents_are_not_attacks")
    //#endif
    public void accidentsAreNotAttacks(GameTestHelper helper) { VillageTests.accidentsAreNotAttacks(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:leases_limit_neighboring_interactions")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "leases_limit_neighboring_interactions")
    //#endif
    public void leasesLimitNeighboringInteractions(GameTestHelper helper) { VillageTests.leasesLimitNeighboringInteractions(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:actions_expire_and_yield_to_vanilla")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "actions_expire_and_yield_to_vanilla")
    //#endif
    public void actionsExpireAndYieldToVanilla(GameTestHelper helper) { VillageTests.actionsExpireAndYieldToVanilla(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:interaction_and_mining_hooks_apply")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "interaction_and_mining_hooks_apply")
    //#endif
    public void interactionAndMiningHooksApply(GameTestHelper helper) { VillageTests.interactionAndMiningHooksApply(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:children_imitate_player_jumps")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "children_imitate_player_jumps")
    //#endif
    public void childrenImitatePlayerJumps(GameTestHelper helper) { VillageTests.childrenImitatePlayerJumps(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 260, environment = "villagersalive_tests:decision_budgets_and_event_expiry")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 260, batch = "decision_budgets_and_event_expiry")
    //#endif
    public void decisionBudgetsAndEventExpiry(GameTestHelper helper) { VillageTests.decisionBudgetsAndEventExpiry(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:monsters_are_never_curiosities")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "monsters_are_never_curiosities")
    //#endif
    public void monstersAreNeverCuriosities(GameTestHelper helper) { VillageTests.monstersAreNeverCuriosities(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:conversations_build_relationships")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "conversations_build_relationships")
    //#endif
    public void conversationsBuildRelationships(GameTestHelper helper) { VillageTests.conversationsBuildRelationships(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:crouching_and_looking_shows_personality")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "crouching_and_looking_shows_personality")
    //#endif
    public void crouchingAndLookingShowsPersonality(GameTestHelper helper) { VillageTests.crouchingAndLookingShowsPersonality(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:generous_villagers_give_gifts")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "generous_villagers_give_gifts")
    //#endif
    public void generousVillagersGiveGifts(GameTestHelper helper) { VillageTests.generousVillagersGiveGifts(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:friends_mourn_a_villager_who_died")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "friends_mourn_a_villager_who_died")
    //#endif
    public void friendsMournAVillagerWhoDied(GameTestHelper helper) { VillageTests.friendsMournAVillagerWhoDied(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:cured_villagers_remember_their_savior")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "cured_villagers_remember_their_savior")
    //#endif
    public void curedVillagersRememberTheirSavior(GameTestHelper helper) { VillageTests.curedVillagersRememberTheirSavior(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:children_keep_childhood_friends")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "children_keep_childhood_friends")
    //#endif
    public void childrenKeepChildhoodFriends(GameTestHelper helper) { VillageTests.childrenKeepChildhoodFriends(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:children_remember_their_mentor")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "children_remember_their_mentor")
    //#endif
    public void childrenRememberTheirMentor(GameTestHelper helper) { VillageTests.childrenRememberTheirMentor(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:familiar_players_are_welcomed_back")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "familiar_players_are_welcomed_back")
    //#endif
    public void familiarPlayersAreWelcomedBack(GameTestHelper helper) { VillageTests.familiarPlayersAreWelcomedBack(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:raid_heroes_are_honored")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "raid_heroes_are_honored")
    //#endif
    public void raidHeroesAreHonored(GameTestHelper helper) { VillageTests.raidHeroesAreHonored(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:jukeboxes_make_villagers_dance")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "jukeboxes_make_villagers_dance")
    //#endif
    public void jukeboxesMakeVillagersDance(GameTestHelper helper) { VillageTests.jukeboxesMakeVillagersDance(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 120, environment = "villagersalive_tests:fireworks_make_children_cheer")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 120, batch = "fireworks_make_children_cheer")
    //#endif
    public void fireworksMakeChildrenCheer(GameTestHelper helper) { VillageTests.fireworksMakeChildrenCheer(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100, environment = "villagersalive_tests:evening_gatherings_draw_neighbors")
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "evening_gatherings_draw_neighbors")
    //#endif
    public void eveningGatheringsDrawNeighbors(GameTestHelper helper) { VillageTests.eveningGatheringsDrawNeighbors(helper); }
}
