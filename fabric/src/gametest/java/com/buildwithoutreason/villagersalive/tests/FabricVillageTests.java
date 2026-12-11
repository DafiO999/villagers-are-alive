package com.buildwithoutreason.villagersalive.tests;

import net.minecraft.gametest.framework.GameTestHelper;
//#if MC >= 1.21.5
//$ import net.fabricmc.fabric.api.gametest.v1.GameTest;
//#else
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
//#endif

/** Registers {@link VillageTests} with Fabric's game-test API. Keep in step with {@link VillageTests#ALL}. */
//#if MC >= 1.21.5
//$ public final class FabricVillageTests {
//#else
public final class FabricVillageTests implements FabricGameTest {
//#endif

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void personalitiesPersistOnRealEntities(GameTestHelper helper) { VillageTests.personalitiesPersistOnRealEntities(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void existingVillagersAcquirePersonality(GameTestHelper helper) { VillageTests.existingVillagersAcquirePersonality(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void alarmsAndAttacksReachTheEventQueue(GameTestHelper helper) { VillageTests.alarmsAndAttacksReachTheEventQueue(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void accidentsAreNotAttacks(GameTestHelper helper) { VillageTests.accidentsAreNotAttacks(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void leasesLimitNeighboringInteractions(GameTestHelper helper) { VillageTests.leasesLimitNeighboringInteractions(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void actionsExpireAndYieldToVanilla(GameTestHelper helper) { VillageTests.actionsExpireAndYieldToVanilla(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void interactionAndMiningHooksApply(GameTestHelper helper) { VillageTests.interactionAndMiningHooksApply(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void childrenImitatePlayerJumps(GameTestHelper helper) { VillageTests.childrenImitatePlayerJumps(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 260)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 260)
    //#endif
    public void decisionBudgetsAndEventExpiry(GameTestHelper helper) { VillageTests.decisionBudgetsAndEventExpiry(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void monstersAreNeverCuriosities(GameTestHelper helper) { VillageTests.monstersAreNeverCuriosities(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void conversationsBuildRelationships(GameTestHelper helper) { VillageTests.conversationsBuildRelationships(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void crouchingAndLookingShowsPersonality(GameTestHelper helper) { VillageTests.crouchingAndLookingShowsPersonality(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void generousVillagersGiveGifts(GameTestHelper helper) { VillageTests.generousVillagersGiveGifts(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void friendsMournAVillagerWhoDied(GameTestHelper helper) { VillageTests.friendsMournAVillagerWhoDied(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void curedVillagersRememberTheirSavior(GameTestHelper helper) { VillageTests.curedVillagersRememberTheirSavior(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void childrenKeepChildhoodFriends(GameTestHelper helper) { VillageTests.childrenKeepChildhoodFriends(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void childrenRememberTheirMentor(GameTestHelper helper) { VillageTests.childrenRememberTheirMentor(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void familiarPlayersAreWelcomedBack(GameTestHelper helper) { VillageTests.familiarPlayersAreWelcomedBack(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void raidHeroesAreHonored(GameTestHelper helper) { VillageTests.raidHeroesAreHonored(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100, batch = "jukebox")
    //#endif
    public void jukeboxesMakeVillagersDance(GameTestHelper helper) { VillageTests.jukeboxesMakeVillagersDance(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 120)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 120)
    //#endif
    public void fireworksMakeChildrenCheer(GameTestHelper helper) { VillageTests.fireworksMakeChildrenCheer(helper); }

    //#if MC >= 1.21.5
    //$ @GameTest(maxTicks = 100)
    //#else
    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    //#endif
    public void eveningGatheringsDrawNeighbors(GameTestHelper helper) { VillageTests.eveningGatheringsDrawNeighbors(helper); }
}
