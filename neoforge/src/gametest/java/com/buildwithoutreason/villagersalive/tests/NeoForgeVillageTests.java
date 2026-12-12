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

/** Registers {@link VillageTests} with NeoForge, each test in its own batch. Keep the annotated list in step with {@link VillageTests#ALL}. */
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
    //$     for (VillageTests.Test test : VillageTests.ALL) {
    //$         // One environment per test, so each runs in its own batch.
    //$         var environment = event.registerEnvironment(id(test.name()), new TestEnvironmentDefinition.AllOf(List.of()));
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
    @GameTest(template = "empty", timeoutTicks = 100, batch = "personalities_persist_on_real_entities")
    public static void personalitiesPersistOnRealEntities(GameTestHelper helper) { VillageTests.personalitiesPersistOnRealEntities(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "existing_villagers_acquire_personality")
    public static void existingVillagersAcquirePersonality(GameTestHelper helper) { VillageTests.existingVillagersAcquirePersonality(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "alarms_and_attacks_reach_the_event_queue")
    public static void alarmsAndAttacksReachTheEventQueue(GameTestHelper helper) { VillageTests.alarmsAndAttacksReachTheEventQueue(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "accidents_are_not_attacks")
    public static void accidentsAreNotAttacks(GameTestHelper helper) { VillageTests.accidentsAreNotAttacks(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "leases_limit_neighboring_interactions")
    public static void leasesLimitNeighboringInteractions(GameTestHelper helper) { VillageTests.leasesLimitNeighboringInteractions(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "actions_expire_and_yield_to_vanilla")
    public static void actionsExpireAndYieldToVanilla(GameTestHelper helper) { VillageTests.actionsExpireAndYieldToVanilla(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "interaction_and_mining_hooks_apply")
    public static void interactionAndMiningHooksApply(GameTestHelper helper) { VillageTests.interactionAndMiningHooksApply(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "children_imitate_player_jumps")
    public static void childrenImitatePlayerJumps(GameTestHelper helper) { VillageTests.childrenImitatePlayerJumps(helper); }

    @GameTest(template = "empty", timeoutTicks = 260, batch = "decision_budgets_and_event_expiry")
    public static void decisionBudgetsAndEventExpiry(GameTestHelper helper) { VillageTests.decisionBudgetsAndEventExpiry(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "monsters_are_never_curiosities")
    public static void monstersAreNeverCuriosities(GameTestHelper helper) { VillageTests.monstersAreNeverCuriosities(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "conversations_build_relationships")
    public static void conversationsBuildRelationships(GameTestHelper helper) { VillageTests.conversationsBuildRelationships(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "crouching_and_looking_shows_personality")
    public static void crouchingAndLookingShowsPersonality(GameTestHelper helper) { VillageTests.crouchingAndLookingShowsPersonality(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "generous_villagers_give_gifts")
    public static void generousVillagersGiveGifts(GameTestHelper helper) { VillageTests.generousVillagersGiveGifts(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "friends_mourn_a_villager_who_died")
    public static void friendsMournAVillagerWhoDied(GameTestHelper helper) { VillageTests.friendsMournAVillagerWhoDied(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "cured_villagers_remember_their_savior")
    public static void curedVillagersRememberTheirSavior(GameTestHelper helper) { VillageTests.curedVillagersRememberTheirSavior(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "children_keep_childhood_friends")
    public static void childrenKeepChildhoodFriends(GameTestHelper helper) { VillageTests.childrenKeepChildhoodFriends(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "children_remember_their_mentor")
    public static void childrenRememberTheirMentor(GameTestHelper helper) { VillageTests.childrenRememberTheirMentor(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "familiar_players_are_welcomed_back")
    public static void familiarPlayersAreWelcomedBack(GameTestHelper helper) { VillageTests.familiarPlayersAreWelcomedBack(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "raid_heroes_are_honored")
    public static void raidHeroesAreHonored(GameTestHelper helper) { VillageTests.raidHeroesAreHonored(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "jukeboxes_make_villagers_dance")
    public static void jukeboxesMakeVillagersDance(GameTestHelper helper) { VillageTests.jukeboxesMakeVillagersDance(helper); }

    @GameTest(template = "empty", timeoutTicks = 120, batch = "fireworks_make_children_cheer")
    public static void fireworksMakeChildrenCheer(GameTestHelper helper) { VillageTests.fireworksMakeChildrenCheer(helper); }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "evening_gatherings_draw_neighbors")
    public static void eveningGatheringsDrawNeighbors(GameTestHelper helper) { VillageTests.eveningGatheringsDrawNeighbors(helper); }
    //#endif
}
