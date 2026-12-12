package com.buildwithoutreason.villagersalive.tests;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.Action;
import com.buildwithoutreason.villagersalive.behavior.Actions;
import com.buildwithoutreason.villagersalive.behavior.BehaviorEngine;
import com.buildwithoutreason.villagersalive.behavior.Observation;
import com.buildwithoutreason.villagersalive.behavior.VillageEvents;
import com.buildwithoutreason.villagersalive.compat.Compat;
import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.AliveVillager;
import com.buildwithoutreason.villagersalive.data.Bond;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.item.ItemEntity;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.monster.zombie.Zombie;
//#else
import net.minecraft.world.entity.monster.Zombie;
//#endif
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Loader-independent in-game tests. Each loader registers every entry of {@link #ALL} with its own API.
 * Tests run on the server thread, in an otherwise empty structure. Each test runs in a batch of its own, alone in
 * the world: villagers hear events from 64 blocks away and share the level's decision budget, so tests running side
 * by side steal each other's decisions and react to each other's music, fireworks and gatherings.
 */
public final class VillageTests {
    public record Test(String name, int maxTicks, Consumer<GameTestHelper> body) {}

    public static final List<Test> ALL = List.of(
        new Test("personalities_persist_on_real_entities", 100, VillageTests::personalitiesPersistOnRealEntities),
        new Test("existing_villagers_acquire_personality", 100, VillageTests::existingVillagersAcquirePersonality),
        new Test("alarms_and_attacks_reach_the_event_queue", 100, VillageTests::alarmsAndAttacksReachTheEventQueue),
        new Test("accidents_are_not_attacks", 100, VillageTests::accidentsAreNotAttacks),
        new Test("leases_limit_neighboring_interactions", 100, VillageTests::leasesLimitNeighboringInteractions),
        new Test("actions_expire_and_yield_to_vanilla", 100, VillageTests::actionsExpireAndYieldToVanilla),
        new Test("interaction_and_mining_hooks_apply", 100, VillageTests::interactionAndMiningHooksApply),
        new Test("children_imitate_player_jumps", 100, VillageTests::childrenImitatePlayerJumps),
        new Test("decision_budgets_and_event_expiry", 260, VillageTests::decisionBudgetsAndEventExpiry),
        new Test("monsters_are_never_curiosities", 100, VillageTests::monstersAreNeverCuriosities),
        new Test("conversations_build_relationships", 100, VillageTests::conversationsBuildRelationships),
        new Test("crouching_and_looking_shows_personality", 100, VillageTests::crouchingAndLookingShowsPersonality),
        new Test("generous_villagers_give_gifts", 100, VillageTests::generousVillagersGiveGifts),
        new Test("friends_mourn_a_villager_who_died", 100, VillageTests::friendsMournAVillagerWhoDied),
        new Test("cured_villagers_remember_their_savior", 100, VillageTests::curedVillagersRememberTheirSavior),
        new Test("children_keep_childhood_friends", 100, VillageTests::childrenKeepChildhoodFriends),
        new Test("children_remember_their_mentor", 100, VillageTests::childrenRememberTheirMentor),
        new Test("familiar_players_are_welcomed_back", 100, VillageTests::familiarPlayersAreWelcomedBack),
        new Test("raid_heroes_are_honored", 100, VillageTests::raidHeroesAreHonored),
        new Test("jukeboxes_make_villagers_dance", 100, VillageTests::jukeboxesMakeVillagersDance),
        new Test("fireworks_make_children_cheer", 120, VillageTests::fireworksMakeChildrenCheer),
        new Test("evening_gatherings_draw_neighbors", 100, VillageTests::eveningGatheringsDrawNeighbors)
    );

    private VillageTests() {}

    public static void personalitiesPersistOnRealEntities(GameTestHelper helper) {
        Villager original = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        check(helper, original instanceof AliveVillager, "Villager mixin must be applied");
        VillagerState state = BehaviorEngine.state(original);
        state.personality = Personality.CURIOUS;
        UUID player = UUID.randomUUID();
        state.memory(player).familiarity = 25;
        UUID neighbor = UUID.randomUUID();
        state.bond(neighbor).change(6, 10);
        for (int lesson = 0; lesson < 3; lesson++) state.learnFrom(neighbor);
        Villager restored = helper.spawn(TestCompat.VILLAGER, 4, 2, 2);
        TestCompat.copyEntityData(helper, original, restored);
        VillagerState loaded = BehaviorEngine.state(restored);
        check(helper, loaded.personality == Personality.CURIOUS, "Personality must survive entity save/load");
        check(helper, loaded.players.get(player).familiarity == 25, "Player memory must survive entity save/load");
        check(helper, loaded.bonds.get(neighbor).affinity == 6, "Villager bonds must survive entity save/load");
        check(helper, neighbor.equals(loaded.mentor()), "The mentor must survive entity save/load");
        helper.succeed();
    }

    public static void existingVillagersAcquirePersonality(GameTestHelper helper) {
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        helper.runAfterDelay(5, () -> {
            check(helper, BehaviorEngine.state(villager).personality != null, "Existing villager must gain a personality on its AI tick");
            helper.succeed();
        });
    }

    public static void alarmsAndAttacksReachTheEventQueue(GameTestHelper helper) {
        BlockPos bellPos = new BlockPos(3, 2, 3);
        helper.setBlock(bellPos, Blocks.BELL);
        BellBlockEntity bell = (BellBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(bellPos));
        bell.onHit(Direction.NORTH);
        VillageEvents.Event event = VillageEvents.newest(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(bellPos)), 0, 4);
        check(helper, event != null && event.kind() == VillageEvents.Kind.BELL, "Bell mixin must publish a server event");
        Villager villager = helper.spawn(TestCompat.VILLAGER, 4, 2, 3);
        Zombie zombie = helper.spawn(TestCompat.ZOMBIE, 6, 2, 3);
        long before = sequence(helper, villager);
        TestCompat.hurt(helper, villager, helper.getLevel().damageSources().mobAttack(zombie), 1);
        check(helper, BehaviorEngine.state(villager).fearUntil > helper.getLevel().getGameTime(), "Damage mixin must record fear");
        VillageEvents.Event attack = VillageEvents.newest(helper.getLevel(), villager.position(), before, 2);
        check(helper, attack != null && attack.kind() == VillageEvents.Kind.ATTACK && zombie.getUUID().equals(attack.actor()),
            "An attack must be published with its attacker");
        zombie.discard();
        helper.succeed();
    }

    public static void accidentsAreNotAttacks(GameTestHelper helper) {
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        long before = sequence(helper, villager);
        DamageSource accident = helper.getLevel().damageSources().generic();
        TestCompat.hurt(helper, villager, accident, 1);
        check(helper, BehaviorEngine.state(villager).fearUntil <= helper.getLevel().getGameTime(), "Accidental damage must not frighten");
        VillageEvents.Event event = VillageEvents.newest(helper.getLevel(), villager.position(), before, 2);
        check(helper, event == null || event.kind() != VillageEvents.Kind.ATTACK, "Accidental damage must not alarm witnesses");
        helper.succeed();
    }

    public static void leasesLimitNeighboringInteractions(GameTestHelper helper) {
        // Far from every other test, whose villagers hold their own leases.
        Vec3 point = Vec3.atCenterOf(helper.absolutePos(new BlockPos(4, 2, 4))).add(0, 0, 6000);
        long until = helper.getLevel().getGameTime() + 20;
        UUID[] ids = new UUID[4];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = UUID.randomUUID();
            check(helper, VillageEvents.acquire(helper.getLevel(), ids[i], point, until), "First four interactions should fit");
        }
        check(helper, !VillageEvents.acquire(helper.getLevel(), UUID.randomUUID(), point.add(1, 0, 0), until), "Fifth neighboring interaction must be refused");
        for (UUID id : ids) VillageEvents.release(helper.getLevel(), id);
        helper.succeed();
    }

    public static void actionsExpireAndYieldToVanilla(GameTestHelper helper) {
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        VillagerState state = BehaviorEngine.state(villager);
        state.personality = Personality.PLAYFUL;
        long now = helper.getLevel().getGameTime();
        Action expired = new Action(Action.Kind.LOOK, null, villager.position(), now, Feature.OBSERVE_ACTIVITIES);
        check(helper, !expired.tick(villager, helper.getLevel(), now), "Expired actions must stop");
        state.action = new Action(Action.Kind.SNEAK, null, villager.position(), now + 100, Feature.BABY_IMITATION);
        state.action.tick(villager, helper.getLevel(), now);
        check(helper, villager.isShiftKeyDown(), "Sneaking imitation must set its flag");
        // Sleeping has absolute priority, even before a vanilla AI cycle has run.
        // 26.3 refuses to sleep anywhere but a bed.
        BlockPos bed = new BlockPos(2, 2, 2);
        helper.setBlock(bed, TestCompat.RED_BED);
        villager.startSleeping(helper.absolutePos(bed));
        check(helper, villager.isSleeping(), "Test setup: the villager must be asleep");
        BehaviorEngine.tick(villager);
        check(helper, state.action == null, "Vanilla sleep must cancel ambient behavior");
        check(helper, !villager.isShiftKeyDown(), "Cancellation must clear the sneaking flag");
        helper.succeed();
    }

    public static void interactionAndMiningHooksApply(GameTestHelper helper) {
        ServerPlayer player = TestCompat.player(helper);
        Villager child = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        child.setAge(-24000);
        child.mobInteract(player, InteractionHand.MAIN_HAND);
        check(helper, BehaviorEngine.state(child).players.containsKey(player.getUUID()), "Interaction must record player memory");
        BlockPos stone = new BlockPos(5, 2, 5);
        helper.setBlock(stone, Blocks.STONE);
        player.gameMode.destroyBlock(helper.absolutePos(stone));
        VillageEvents.Event event = VillageEvents.newest(helper.getLevel(), Vec3.atCenterOf(helper.absolutePos(stone)), 0, 4);
        check(helper, event != null && event.kind() == VillageEvents.Kind.BUILD, "Mining must emit a build event");
        player.discard();
        helper.succeed();
    }

    public static void childrenImitatePlayerJumps(GameTestHelper helper) {
        floor(helper);
        Villager child = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        child.setAge(-24000);
        ServerPlayer player = TestCompat.player(helper);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(5, 1, 2))));
        deterministic(helper, 45, () -> {
            free(child, Activity.PLAY);
            ready(child);
            VillageEvents.emit(helper.getLevel(), VillageEvents.Kind.PLAYER_JUMP, player.position(), player.getUUID());
            BehaviorEngine.tick(child);
            VillagerState state = BehaviorEngine.state(child);
            if (state.action == null || state.action.kind != Action.Kind.JUMP) return false;
            check(helper, state.action.until <= helper.getLevel().getGameTime() + VillagersAlive.config().maxBehaviorDurationTicks,
                "Imitation must have a bounded duration");
            return true;
        }, "A baby must select jumping imitation when it observes a player's jump event", player::discard);
    }

    public static void decisionBudgetsAndEventExpiry(GameTestHelper helper) {
        int allowed = 0;
        int max = VillagersAlive.config().maxDecisionsPerTick;
        for (int i = 0; i < max + 2; i++) if (VillageEvents.decision(helper.getLevel())) allowed++;
        check(helper, allowed <= max, "A server tick must never exceed its observation budget");
        check(helper, !VillageEvents.decision(helper.getLevel()), "An exhausted budget must refuse more scans");
        Vec3 position = Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)).add(5000, 0, 0);
        VillageEvents.emit(helper.getLevel(), VillageEvents.Kind.INTEREST, position, null);
        check(helper, VillageEvents.newest(helper.getLevel(), position, 0, 1) != null, "A new event must be available");
        helper.runAfterDelay(202, () -> {
            check(helper, VillageEvents.newest(helper.getLevel(), position, 0, 1) == null, "Old events must expire instead of accumulating");
            helper.succeed();
        });
    }

    public static void monstersAreNeverCuriosities(GameTestHelper helper) {
        floor(helper);
        Villager child = helper.spawn(TestCompat.VILLAGER, 1, 1, 1);
        child.setAge(-24000);
        Zombie zombie = helper.spawn(TestCompat.ZOMBIE, 7, 1, 7);
        zombie.setNoAi(true);
        Observation observation = new Observation(child, helper.getLevel());
        check(helper, observation.curiosity() != zombie, "A distant monster must not attract a curious baby");
        check(helper, observation.danger() == null, "A monster beyond eight blocks is not yet danger");
        zombie.setPos(child.getX() + 3, child.getY(), child.getZ());
        observation = new Observation(child, helper.getLevel());
        check(helper, observation.danger() == zombie, "A nearby visible monster must be danger");
        zombie.discard();
        helper.succeed();
    }

    public static void conversationsBuildRelationships(GameTestHelper helper) {
        floor(helper);
        Villager host = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        Villager guest = helper.spawn(TestCompat.VILLAGER, 4, 1, 2);
        BehaviorEngine.state(host).personality = Personality.SOCIAL;
        BehaviorEngine.state(guest).personality = Personality.FRIENDLY;
        deterministic(helper, 60, () -> {
            // Vanilla AI keeps walking them between tries; put them back within sight of each other.
            place(helper, host, 2, 2);
            place(helper, guest, 4, 2);
            resetForDecision(guest);
            resetForDecision(host);
            BehaviorEngine.tick(host);
            Bond mine = BehaviorEngine.state(host).existingBond(guest.getUUID());
            Bond theirs = BehaviorEngine.state(guest).existingBond(host.getUUID());
            return mine != null && mine.affinity > 0 && theirs != null && theirs.affinity > 0;
        }, "A conversation must create a bond on both sides");
    }

    public static void crouchingAndLookingShowsPersonality(GameTestHelper helper) {
        floor(helper);
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        ServerPlayer player = TestCompat.player(helper);
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(5, 1, 2))));
        player.setShiftKeyDown(true);
        deterministic(helper, 60, () -> {
            player.lookAt(EntityAnchorArgument.Anchor.EYES, villager.getEyePosition());
            ready(villager);
            BehaviorEngine.tick(villager);
            return BehaviorEngine.state(villager).hintUntil > helper.getLevel().getGameTime();
        }, "Crouching and looking at a villager must show its personality", player::discard);
    }

    public static void generousVillagersGiveGifts(GameTestHelper helper) {
        floor(helper);
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        VillagerState state = BehaviorEngine.state(villager);
        state.personality = Personality.FRIENDLY;
        ServerPlayer player = TestCompat.player(helper);
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 1, 2))));
        PlayerMemory memory = state.memory(player.getUUID());
        memory.familiarity = 100;
        long started = helper.getLevel().getGameTime();
        AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(8);
        AliveConfig config = VillagersAlive.config();
        deterministic(helper, 60, () -> {
            boolean oldGifts = config.allows(Feature.GIFTS);
            config.behaviors.put(Feature.GIFTS.name(), true);
            try {
                resetForDecision(villager);
                BehaviorEngine.tick(villager);
            } finally {
                config.behaviors.put(Feature.GIFTS.name(), oldGifts);
            }
            return memory.lastGift >= started && !helper.getLevel().getEntitiesOfClass(ItemEntity.class, area).isEmpty();
        }, "A generous villager must toss a gift to a well-known player", player::discard);
    }

    public static void friendsMournAVillagerWhoDied(GameTestHelper helper) {
        floor(helper);
        Villager mourner = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        Villager friend = helper.spawn(TestCompat.VILLAGER, 5, 1, 2);
        VillagerState state = BehaviorEngine.state(mourner);
        state.personality = Personality.FRIENDLY;
        state.bond(friend.getUUID()).change(10, helper.getLevel().getGameTime());
        TestCompat.hurt(helper, friend, helper.getLevel().damageSources().generic(), 1000);
        check(helper, !friend.isAlive(), "Test setup: the friend must die");
        deterministic(helper, 60, () -> {
            free(mourner, Activity.IDLE);
            ready(mourner);
            state.lastMourned = 0;
            BehaviorEngine.tick(mourner);
            return state.action != null && state.action.kind == Action.Kind.MOURN && state.existingBond(friend.getUUID()) == null;
        }, "A villager must mourn a friend who died nearby and let the bond go");
    }

    public static void curedVillagersRememberTheirSavior(GameTestHelper helper) {
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        ServerPlayer player = TestCompat.player(helper);
        long before = sequence(helper, villager);
        villager.onReputationEventFrom(ReputationEventType.ZOMBIE_VILLAGER_CURED, player);
        VillagerState state = BehaviorEngine.state(villager);
        PlayerMemory memory = state.players.get(player.getUUID());
        check(helper, memory != null && memory.savior && memory.familiarity >= 50, "A cured villager must remember who cured it");
        check(helper, player.getUUID().equals(state.greetPlayer) && state.greeting == VillagerState.Greeting.SAVIOR,
            "A cured villager must want to thank its savior");
        VillageEvents.Event event = VillageEvents.newest(helper.getLevel(), villager.position(), before, 2);
        check(helper, event != null && event.kind() == VillageEvents.Kind.CURED, "Neighbors must hear about the cure");
        player.discard();
        helper.succeed();
    }

    public static void childrenKeepChildhoodFriends(GameTestHelper helper) {
        Villager child = helper.spawn(TestCompat.VILLAGER, 2, 2, 2);
        child.setAge(-24000);
        VillagerState state = BehaviorEngine.state(child);
        UUID friend = UUID.randomUUID();
        UUID acquaintance = UUID.randomUUID();
        long now = helper.getLevel().getGameTime();
        state.memory(friend).familiarity = 30;
        state.memory(friend).lastSeen = Math.max(1, now);
        state.memory(acquaintance).familiarity = 5;
        state.memory(acquaintance).lastSeen = Math.max(1, now);
        BehaviorEngine.tick(child);
        child.setAge(0);
        BehaviorEngine.tick(child);
        check(helper, state.players.get(friend).childhoodFriend, "A well-known player must become a childhood friend");
        check(helper, !state.players.get(acquaintance).childhoodFriend, "A barely known player must not");
        helper.succeed();
    }

    public static void childrenRememberTheirMentor(GameTestHelper helper) {
        floor(helper);
        // Nearby parallel game tests have players and hostile mobs of their own.
        for (int edge = 0; edge < 8; edge++) {
            for (int y = 1; y <= 2; y++) {
                helper.setBlock(new BlockPos(0, y, edge), Blocks.STONE);
                helper.setBlock(new BlockPos(7, y, edge), Blocks.STONE);
                helper.setBlock(new BlockPos(edge, y, 0), Blocks.STONE);
                helper.setBlock(new BlockPos(edge, y, 7), Blocks.STONE);
            }
        }
        BlockPos lectern = new BlockPos(6, 1, 3);
        helper.setBlock(lectern, Blocks.LECTERN);
        Villager child = helper.spawn(TestCompat.VILLAGER, 4, 1, 2);
        child.setAge(-24000);
        Villager mentor = helper.spawn(TestCompat.VILLAGER, 6, 1, 2);
        VillagerState state = BehaviorEngine.state(child);
        state.personality = Personality.CURIOUS;
        VillagerState mentorState = BehaviorEngine.state(mentor);
        mentorState.personality = Personality.FRIENDLY;
        int[] lessons = { 0 };
        boolean[] followed = { false };
        deterministic(helper, 60, () -> {
            int childX = lessons[0] == 3 && !followed[0] ? 1 : 4;
            child.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(childX, 1, 2))));
            mentor.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(6, 1, 2))));
            resetForDecision(child);
            resetForDecision(mentor);
            mentor.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(helper.getLevel().dimension(), helper.absolutePos(lectern)));
            state.lastDawnCheer = Math.floorDiv(Compat.dayTime(helper.getLevel()), 24000);
            if (lessons[0] < 3) {
                BehaviorEngine.tick(child);
                if (state.action == null || state.action.kind != Action.Kind.LEARN || state.action.target() != mentor ||
                    mentorState.action == null || mentorState.action.target() != child) return false;
                lessons[0]++;
                check(helper, (state.mentor() != null) == (lessons[0] == 3), "The mentor bond must take three lessons");
                return false;
            }
            if (!followed[0]) {
                BehaviorEngine.tick(child);
                followed[0] = state.action != null && state.action.kind == Action.Kind.FOLLOW && state.action.target() == mentor;
                return false;
            }
            child.setAge(0);
            BehaviorEngine.tick(child);
            return mentor.getUUID().equals(state.mentor()) && state.nextMentorGreeting > helper.getLevel().getGameTime() &&
                state.action != null && state.action.target() == mentor;
        }, "A villager must greet the same mentor after growing up", () -> {
            check(helper, lessons[0] == 3, "The child and mentor must complete three lessons");
            check(helper, followed[0], "The child must follow its mentor");
        });
    }

    public static void familiarPlayersAreWelcomedBack(GameTestHelper helper) {
        floor(helper);
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        VillagerState state = BehaviorEngine.state(villager);
        state.personality = Personality.FRIENDLY;
        ServerPlayer player = TestCompat.player(helper);
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(5, 1, 2))));
        AliveConfig config = VillagersAlive.config();
        deterministic(helper, 60, () -> {
            int oldWelcome = config.welcomeBackTicks;
            config.welcomeBackTicks = 1;
            try {
                PlayerMemory memory = state.memory(player.getUUID());
                memory.familiarity = 30;
                if (state.greetPlayer == null) memory.lastSeen = 1;
                free(villager, Activity.IDLE);
                ready(villager);
                BehaviorEngine.tick(villager);
            } finally {
                config.welcomeBackTicks = oldWelcome;
            }
            return state.lastGreeting == helper.getLevel().getGameTime();
        }, "A villager must greet a familiar player who was away for a long time", player::discard);
    }

    public static void raidHeroesAreHonored(GameTestHelper helper) {
        floor(helper);
        Villager villager = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        VillagerState state = BehaviorEngine.state(villager);
        state.personality = Personality.CURIOUS;
        ServerPlayer player = TestCompat.player(helper);
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(4, 1, 2))));
        long started = helper.getLevel().getGameTime();
        player.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 48000));
        deterministic(helper, 60, () -> {
            if (state.lastGreeting < started) {
                resetForDecision(villager);
                BehaviorEngine.tick(villager);
            }
            PlayerMemory memory = state.players.get(player.getUUID());
            return state.greeting == VillagerState.Greeting.HERO && memory != null && memory.familiarity >= 15 && memory.lastHonored >= started &&
                state.lastGreeting >= memory.lastHonored;
        }, "A villager must honor and greet a Hero of the Village", player::discard);
    }

    public static void jukeboxesMakeVillagersDance(GameTestHelper helper) {
        floor(helper);
        BlockPos jukeboxPos = new BlockPos(6, 1, 6);
        helper.setBlock(jukeboxPos, Blocks.JUKEBOX);
        JukeboxBlockEntity jukebox = (JukeboxBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(jukeboxPos));
        long before = sequence(helper, Vec3.atCenterOf(jukebox.getBlockPos()));
        jukebox.setTheItem(new ItemStack(Items.MUSIC_DISC_CAT));
        VillageEvents.Event music = VillageEvents.newest(helper.getLevel(), Vec3.atCenterOf(jukebox.getBlockPos()), before, 2);
        check(helper, music != null && music.kind() == VillageEvents.Kind.MUSIC, "A playing jukebox must publish music");
        Villager dancer = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        VillagerState state = BehaviorEngine.state(dancer);
        state.personality = Personality.PLAYFUL;
        deterministic(helper, 60, () -> {
            free(dancer, Activity.IDLE);
            ready(dancer);
            state.lastEvent = before;
            BehaviorEngine.tick(dancer);
            return state.action != null && (state.action.kind == Action.Kind.DANCE || state.action.kind == Action.Kind.JUMP);
        }, "A playful villager must dance to a nearby jukebox", () -> helper.setBlock(jukeboxPos, Blocks.AIR));
    }

    public static void fireworksMakeChildrenCheer(GameTestHelper helper) {
        floor(helper);
        Villager child = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        child.setAge(-24000);
        VillagerState state = BehaviorEngine.state(child);
        long before = sequence(helper, child);
        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET);
        FireworkExplosion star = new FireworkExplosion(FireworkExplosion.Shape.SMALL_BALL, IntList.of(0xFFAA00), IntList.of(), false, false);
        stack.set(DataComponents.FIREWORKS, new Fireworks(0, List.of(star)));
        Vec3 launch = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(5, 1, 5)));
        helper.getLevel().addFreshEntity(new FireworkRocketEntity(helper.getLevel(), launch.x, launch.y, launch.z, stack));
        deterministic(helper, 100, () -> {
            VillageEvents.Event burst = VillageEvents.newest(helper.getLevel(), child.position(), before, 16);
            if (burst == null || burst.kind() != VillageEvents.Kind.FIREWORK) return false;
            free(child, Activity.PLAY);
            ready(child);
            state.lastEvent = before;
            BehaviorEngine.tick(child);
            return state.action != null && state.action.kind == Action.Kind.JUMP;
        }, "A firework burst must make a child jump and cheer");
    }

    public static void eveningGatheringsDrawNeighbors(GameTestHelper helper) {
        floor(helper);
        Villager host = helper.spawn(TestCompat.VILLAGER, 2, 1, 2);
        Villager guest = helper.spawn(TestCompat.VILLAGER, 6, 1, 2);
        BehaviorEngine.state(host).personality = Personality.SOCIAL;
        VillagerState state = BehaviorEngine.state(guest);
        state.personality = Personality.FRIENDLY;
        long before = sequence(helper, guest);
        deterministic(helper, 60, () -> {
            // A parallel test's music or fireworks can be newer than the gathering, which repeats within 20 ticks
            // only as the same event. Drop whatever the guest started for those so the next try decides afresh.
            resetForDecision(guest);
            VillageEvents.emit(helper.getLevel(), VillageEvents.Kind.GATHERING, host.position(), host.getUUID());
            free(host, Activity.IDLE);
            state.lastEvent = before;
            BehaviorEngine.tick(guest);
            Bond bond = state.existingBond(host.getUUID());
            return state.action != null && state.action.kind == Action.Kind.APPROACH && bond != null && bond.affinity > 0;
        }, "A neighbor must join an evening gathering and grow closer to its host");
    }

    // Helpers

    public static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) TestCompat.fail(helper, message);
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
    }

    /** Puts a villager back on the test floor at a fixed spot, standing still. */
    private static void place(GameTestHelper helper, Villager villager, int x, int z) {
        villager.setPos(Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(x, 1, z))));
        villager.setDeltaMovement(Vec3.ZERO);
        villager.setOnGround(true);
    }

    /** Frees a villager from vanilla movement for one tick so that only this mod's decision is tested. */
    private static void free(Villager villager, Activity activity) {
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.getNavigation().stop();
        villager.getBrain().setActiveActivityIfPossible(activity);
    }

    private static void resetForDecision(Villager villager) {
        ready(villager);
        free(villager, Activity.IDLE);
        // Skip whatever was published before this decision.
        BehaviorEngine.state(villager).lastEvent = Long.MAX_VALUE;
    }

    /**
     * Makes a villager decide on its next tick: whatever it is doing is cancelled, since a running action skips the
     * decision. Events and deaths published before this call are skipped; tests that react to an earlier event set
     * {@code lastEvent} themselves.
     */
    private static void ready(Villager villager) {
        VillagerState state = BehaviorEngine.state(villager);
        if (state.action != null) {
            // Without AI, a tick only cancels the running action.
            villager.setNoAi(true);
            BehaviorEngine.tick(villager);
            villager.setNoAi(false);
        }
        state.nextObservation = 0;
        state.cooldownUntil = 0;
        state.hintUntil = 0;
        VillageEvents.Event newest = VillageEvents.newest((ServerLevel) villager.level(), villager.position(), 0, 64);
        state.lastEvent = newest == null ? 0 : newest.id();
        state.lastMourned = Long.MAX_VALUE;
    }

    private static long sequence(GameTestHelper helper, LivingEntity near) { return sequence(helper, near.position()); }

    private static long sequence(GameTestHelper helper, Vec3 near) {
        VillageEvents.Event newest = VillageEvents.newest(helper.getLevel(), near, 0, 64);
        return newest == null ? 0 : newest.id();
    }

    private interface Probe { boolean done(); }

    /**
     * Repeats a probe each tick until it holds or the time runs out. Within each probe every chance roll succeeds
     * and interaction and decision limits are lifted; the overrides end with the probe.
     * <p>
     * The test's villagers only make this mod's decisions inside a probe. Between probes they cannot start an action
     * or publish an event of their own that the probe would then have to wait out. Vanilla AI and physics keep running,
     * since walking actions need a villager standing on the ground.
     */
    private static void deterministic(GameTestHelper helper, int ticks, Probe probe, String message, Runnable... cleanup) {
        AliveConfig config = VillagersAlive.config();
        List<Villager> villagers = helper.getLevel().getEntitiesOfClass(Villager.class, new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(16));
        Runnable hold = () -> villagers.forEach(villager -> BehaviorEngine.state(villager).nextObservation = Long.MAX_VALUE);
        hold.run();
        boolean[] done = { false };
        for (int i = 1; i <= ticks; i++) helper.runAtTickTime(i, () -> {
            if (done[0]) return;
            double oldReaction = config.reactionChance;
            double oldInteraction = config.interactionChance;
            int oldLimit = config.maxSimultaneousInteractionsPerVillage;
            int oldDecisions = config.maxDecisionsPerTick;
            Actions.setTestRandom(() -> 0);
            config.reactionChance = 1;
            config.interactionChance = 1;
            config.maxSimultaneousInteractionsPerVillage = 32;
            config.maxDecisionsPerTick = Integer.MAX_VALUE;
            try {
                done[0] = probe.done();
            } finally {
                Actions.setTestRandom(null);
                config.reactionChance = oldReaction;
                config.interactionChance = oldInteraction;
                config.maxSimultaneousInteractionsPerVillage = oldLimit;
                config.maxDecisionsPerTick = oldDecisions;
                hold.run();
            }
        });
        helper.runAtTickTime(ticks + 1, () -> {
            for (Runnable step : cleanup) step.run();
            check(helper, done[0], message);
            helper.succeed();
        });
    }
}
