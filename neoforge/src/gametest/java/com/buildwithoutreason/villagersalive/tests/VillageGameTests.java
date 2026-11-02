package com.buildwithoutreason.villagersalive.tests;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.Action;
import com.buildwithoutreason.villagersalive.behavior.BehaviorEngine;
import com.buildwithoutreason.villagersalive.behavior.VillageEvents;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.AliveVillager;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@Mod("villagersalive_tests")
@GameTestHolder("villagersalive")
@PrefixGameTestTemplate(false)
public final class VillageGameTests {
    @GameTest(template = "empty")
    public static void personalitiesPersistOnRealEntities(GameTestHelper helper) {
        Villager original = helper.spawn(EntityType.VILLAGER, 2, 2, 2);
        helper.assertTrue(original instanceof AliveVillager, "Villager mixin must be applied");
        VillagerState state = BehaviorEngine.state(original);
        state.personality = Personality.CURIOUS;
        UUID player = UUID.randomUUID();
        state.memory(player).familiarity = 25;
        CompoundTag saved = new CompoundTag();
        original.saveWithoutId(saved);
        Villager restored = helper.spawn(EntityType.VILLAGER, 4, 2, 2);
        restored.load(saved);
        helper.assertTrue(BehaviorEngine.state(restored).personality == Personality.CURIOUS, "Personality must survive entity save/load");
        helper.assertTrue(BehaviorEngine.state(restored).players.get(player).familiarity == 25, "Player memory must survive entity save/load");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void existingVillagersAcquirePersonality(GameTestHelper helper) {
        Villager villager = helper.spawn(EntityType.VILLAGER, 2, 2, 2);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(BehaviorEngine.state(villager).personality != null, "Existing villager must gain a personality on its AI tick");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void alarmsAndDamageReachTheSharedEventQueue(GameTestHelper helper) {
        BlockPos bellPos = new BlockPos(3, 2, 3);
        helper.setBlock(bellPos, Blocks.BELL);
        BellBlockEntity bell = (BellBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(bellPos));
        bell.onHit(Direction.NORTH);
        VillageEvents.Event event = VillageEvents.newest(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(bellPos)), 0, 4);
        helper.assertTrue(event != null && event.kind() == VillageEvents.Kind.BELL, "Bell mixin must publish a server event");
        Villager villager = helper.spawn(EntityType.VILLAGER, 4, 2, 3);
        villager.hurt(helper.getLevel().damageSources().generic(), 1);
        helper.assertTrue(BehaviorEngine.state(villager).fearUntil > helper.getLevel().getGameTime(), "Damage mixin must record fear");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void leasesLimitNeighboringInteractionsAcrossBoundaries(GameTestHelper helper) {
        Vec3 point = Vec3.atCenterOf(helper.absolutePos(new BlockPos(4, 2, 4)));
        long until = helper.getLevel().getGameTime() + 20;
        UUID[] ids = new UUID[4];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = UUID.randomUUID();
            helper.assertTrue(VillageEvents.acquire(helper.getLevel(), ids[i], point, until), "First four interactions should fit");
        }
        helper.assertFalse(VillageEvents.acquire(helper.getLevel(), UUID.randomUUID(), point.add(1, 0, 0), until), "Fifth neighboring interaction must be refused");
        for (UUID id : ids) VillageEvents.release(helper.getLevel(), id);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void actionsExpireAndYieldToVanillaWork(GameTestHelper helper) {
        Villager villager = helper.spawn(EntityType.VILLAGER, 2, 2, 2);
        VillagerState state = BehaviorEngine.state(villager);
        state.personality = Personality.PLAYFUL;
        long now = helper.getLevel().getGameTime();
        Action expired = new Action(Action.Kind.LOOK, null, villager.position(), now, Feature.OBSERVE_ACTIVITIES);
        helper.assertFalse(expired.tick(villager, helper.getLevel(), now), "Expired actions must stop");
        state.action = new Action(Action.Kind.SNEAK, null, villager.position(), now + 100, Feature.BABY_IMITATION);
        state.action.tick(villager, helper.getLevel(), now);
        helper.assertTrue(villager.isShiftKeyDown(), "Sneaking imitation must set its flag");
        // Sleeping has absolute priority, even before a vanilla AI cycle has run.
        villager.startSleeping(helper.absolutePos(new BlockPos(2, 2, 2)));
        BehaviorEngine.tick(villager);
        helper.assertTrue(state.action == null, "Vanilla sleep must cancel ambient behavior");
        helper.assertFalse(villager.isShiftKeyDown(), "Cancellation must clear the sneaking flag");
        helper.succeed();
    }

    @GameTest(template = "empty")
    @SuppressWarnings("removal")
    public static void playerInteractionAndMiningHooksAreApplied(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Villager child = helper.spawn(EntityType.VILLAGER, 2, 2, 2);
        child.setAge(-24000);
        child.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(BehaviorEngine.state(child).players.containsKey(player.getUUID()), "Interaction must record player memory");
        BlockPos stone = new BlockPos(5, 2, 5);
        helper.setBlock(stone, Blocks.STONE);
        player.gameMode.destroyBlock(helper.absolutePos(stone));
        VillageEvents.Event event = VillageEvents.newest(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(stone)), 0, 4);
        helper.assertTrue(event != null && event.kind() == VillageEvents.Kind.BUILD, "Mining must emit a build event");
        player.discard();
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "behavior", timeoutTicks = 100)
    @SuppressWarnings("removal")
    public static void childrenSelectBoundedImitationFromPlayerEvents(GameTestHelper helper) {
        var config = VillagersAlive.config();
        double oldReaction = config.reactionChance;
        double oldInteraction = config.interactionChance;
        int oldInterval = config.observationIntervalTicks;
        config.reactionChance = 1;
        config.interactionChance = 0;
        config.observationIntervalTicks = 20;
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
        Villager child = helper.spawn(EntityType.VILLAGER, 2, 1, 2);
        child.setAge(-24000);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 playerPos = Vec3.atCenterOf(helper.absolutePos(new BlockPos(5, 1, 2)));
        player.setPos(playerPos);
        boolean[] imitated = { false };
        for (int i = 1; i <= 45; i++) helper.runAtTickTime(i, () -> {
            child.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            child.getNavigation().stop();
            child.getBrain().setActiveActivityIfPossible(Activity.PLAY);
            VillageEvents.emit(helper.getLevel(), VillageEvents.Kind.PLAYER_JUMP, player.position(), player.getUUID());
            BehaviorEngine.tick(child);
            VillagerState state = BehaviorEngine.state(child);
            if (state.action != null && state.action.kind == Action.Kind.JUMP) {
                imitated[0] = true;
                helper.assertTrue(state.action.until <= helper.getLevel().getGameTime() + config.maxBehaviorDurationTicks, "Imitation must have a bounded duration");
            }
        });
        helper.runAtTickTime(46, () -> {
            config.reactionChance = oldReaction;
            config.interactionChance = oldInteraction;
            config.observationIntervalTicks = oldInterval;
            player.discard();
            helper.assertTrue(imitated[0], "A baby must select jumping imitation when it observes a player's jump event");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "limits", timeoutTicks = 260)
    public static void decisionBudgetsAndEventExpiryAreBounded(GameTestHelper helper) {
        int allowed = 0;
        int max = VillagersAlive.config().maxDecisionsPerTick;
        for (int i = 0; i < max + 2; i++) if (VillageEvents.decision(helper.getLevel())) allowed++;
        helper.assertTrue(allowed <= max, "A server tick must never exceed its observation budget");
        helper.assertFalse(VillageEvents.decision(helper.getLevel()), "An exhausted budget must refuse more scans");
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)).add(5000, 0, 0);
        VillageEvents.emit(helper.getLevel(), VillageEvents.Kind.INTEREST, position, null);
        helper.assertTrue(VillageEvents.newest(helper.getLevel(), position, 0, 1) != null, "A new event must be available");
        helper.runAfterDelay(202, () -> {
            helper.assertTrue(VillageEvents.newest(helper.getLevel(), position, 0, 1) == null, "Old events must expire instead of accumulating");
            helper.succeed();
        });
    }
}
