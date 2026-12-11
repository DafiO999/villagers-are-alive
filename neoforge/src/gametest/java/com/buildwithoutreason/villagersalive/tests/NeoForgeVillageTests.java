package com.buildwithoutreason.villagersalive.tests;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.common.Mod;
//#if MC >= 1.21.5
//$ import java.util.List;
//$ import java.util.function.Consumer;
//$ import net.minecraft.core.registries.Registries;
//$ import net.minecraft.gametest.framework.FunctionGameTestInstance;
//$ import net.minecraft.gametest.framework.TestData;
//$ import net.minecraft.gametest.framework.TestEnvironmentDefinition;
//$ import net.minecraft.resources.ResourceKey;
//$ import net.neoforged.bus.api.IEventBus;
//$ import net.neoforged.neoforge.event.RegisterGameTestsEvent;
//$ import net.neoforged.neoforge.registries.DeferredRegister;
//#if MC >= 1.21.11
//$ import net.minecraft.resources.Identifier;
//#else
//$ import net.minecraft.resources.ResourceLocation;
//#endif
//#else
import net.minecraft.gametest.framework.GameTest;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
//#endif

/** Registers {@link VillageTests} with NeoForge. Keep the annotated list in step with {@link VillageTests#ALL}. */
@Mod("villagersalive_tests")
//#if MC < 1.21.5
@GameTestHolder(VillagersAlive.ID)
@PrefixGameTestTemplate(false)
//#endif
public final class NeoForgeVillageTests {
    //#if MC >= 1.21.5
    //$ private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, VillagersAlive.ID);
    //$
    //$ public NeoForgeVillageTests(IEventBus bus) {
    //$     for (VillageTests.Test test : VillageTests.ALL) FUNCTIONS.register(test.name(), test::body);
    //$     FUNCTIONS.register(bus);
    //$     bus.addListener(NeoForgeVillageTests::register);
    //$ }
    //$
    //$ private static void register(RegisterGameTestsEvent event) {
    //$     var environment = event.registerEnvironment(id("default"), new TestEnvironmentDefinition.AllOf(List.of()));
    //$     for (VillageTests.Test test : VillageTests.ALL) {
    //$         var function = ResourceKey.create(Registries.TEST_FUNCTION, id(test.name()));
    //$         event.registerTest(id(test.name()), new FunctionGameTestInstance(function, new TestData<>(environment, id("empty"), test.maxTicks(), 0, true)));
    //$     }
    //$ }
    //$
    //#if MC >= 1.21.11
    //$ private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(VillagersAlive.ID, path); }
    //#else
    //$ private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath(VillagersAlive.ID, path); }
    //#endif
    //#else
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void personalitiesPersistOnRealEntities(GameTestHelper helper) { VillageTests.personalitiesPersistOnRealEntities(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void existingVillagersAcquirePersonality(GameTestHelper helper) { VillageTests.existingVillagersAcquirePersonality(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void alarmsAndAttacksReachTheEventQueue(GameTestHelper helper) { VillageTests.alarmsAndAttacksReachTheEventQueue(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void accidentsAreNotAttacks(GameTestHelper helper) { VillageTests.accidentsAreNotAttacks(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void leasesLimitNeighboringInteractions(GameTestHelper helper) { VillageTests.leasesLimitNeighboringInteractions(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void actionsExpireAndYieldToVanilla(GameTestHelper helper) { VillageTests.actionsExpireAndYieldToVanilla(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void interactionAndMiningHooksApply(GameTestHelper helper) { VillageTests.interactionAndMiningHooksApply(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void childrenImitatePlayerJumps(GameTestHelper helper) { VillageTests.childrenImitatePlayerJumps(helper); }

    @GameTest(template = "empty", timeoutTicks = 260)
    public static void decisionBudgetsAndEventExpiry(GameTestHelper helper) { VillageTests.decisionBudgetsAndEventExpiry(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void monstersAreNeverCuriosities(GameTestHelper helper) { VillageTests.monstersAreNeverCuriosities(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void conversationsBuildRelationships(GameTestHelper helper) { VillageTests.conversationsBuildRelationships(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void crouchingAndLookingShowsPersonality(GameTestHelper helper) { VillageTests.crouchingAndLookingShowsPersonality(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void generousVillagersGiveGifts(GameTestHelper helper) { VillageTests.generousVillagersGiveGifts(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void friendsMournAVillagerWhoDied(GameTestHelper helper) { VillageTests.friendsMournAVillagerWhoDied(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void curedVillagersRememberTheirSavior(GameTestHelper helper) { VillageTests.curedVillagersRememberTheirSavior(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void childrenKeepChildhoodFriends(GameTestHelper helper) { VillageTests.childrenKeepChildhoodFriends(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void childrenRememberTheirMentor(GameTestHelper helper) { VillageTests.childrenRememberTheirMentor(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void familiarPlayersAreWelcomedBack(GameTestHelper helper) { VillageTests.familiarPlayersAreWelcomedBack(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void raidHeroesAreHonored(GameTestHelper helper) { VillageTests.raidHeroesAreHonored(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "jukebox")
    public static void jukeboxesMakeVillagersDance(GameTestHelper helper) { VillageTests.jukeboxesMakeVillagersDance(helper); }

    @GameTest(template = "empty", timeoutTicks = 120)
    public static void fireworksMakeChildrenCheer(GameTestHelper helper) { VillageTests.fireworksMakeChildrenCheer(helper); }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void eveningGatheringsDrawNeighbors(GameTestHelper helper) { VillageTests.eveningGatheringsDrawNeighbors(helper); }
    //#endif
}
