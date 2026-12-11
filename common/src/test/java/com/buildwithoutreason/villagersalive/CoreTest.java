package com.buildwithoutreason.villagersalive;

import com.buildwithoutreason.villagersalive.compat.Nbt;
import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.Bond;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CoreTest {
    @TempDir Path directory;

    @Test void everyPersonalityCanBeSelected() {
        for (int i = 0; i < Personality.values().length; i++) {
            final int choice = i;
            assertEquals(Personality.values()[i], Personality.choose(Map.of(), bound -> choice));
        }
    }

    @Test void distributionSupportsExclusiveWeights() {
        AliveConfig config = new AliveConfig();
        config.personalityWeights.replaceAll((name, value) -> name.equals("TIMID") ? 7 : 0);
        for (int i = 0; i < 7; i++) {
            final int choice = i;
            assertEquals(Personality.TIMID, Personality.choose(config.personalityWeights, bound -> choice));
        }
    }

    @Test void allZeroWeightsFallBackToUniform() {
        AliveConfig config = new AliveConfig();
        config.personalityWeights.replaceAll((name, value) -> 0);
        assertEquals(Personality.LONELY, Personality.choose(config.personalityWeights, bound -> bound - 1));
    }

    @Test void frequentVisitsCannotGainFamiliarityEveryTick() {
        PlayerMemory memory = new PlayerMemory();
        for (int tick = 0; tick < 1200; tick++) memory.visit(tick);
        assertEquals(1, memory.familiarity);
        memory.visit(1200);
        assertEquals(2, memory.familiarity);
    }

    @Test void interactionSpamIsThrottledAndAttentionExpires() {
        PlayerMemory memory = new PlayerMemory();
        memory.interact(0);
        memory.interact(1);
        assertEquals(1, memory.attention);
        memory.interact(20);
        memory.interact(40);
        assertTrue(memory.wantsAttention(100));
        assertFalse(memory.wantsAttention(1300));
        memory.interact(1400);
        assertEquals(1, memory.attention);
    }

    @Test void distrustExpiresIndependentlyOfFamiliarity() {
        PlayerMemory memory = new PlayerMemory();
        memory.familiarity = 50;
        memory.distrustUntil = 500;
        assertTrue(memory.distrusts(499));
        assertFalse(memory.distrusts(500));
        assertTrue(memory.familiar());
    }

    @Test void memoriesAreBoundedAndEvictLeastRecentlySeenPlayer() {
        VillagerState state = new VillagerState();
        UUID oldest = UUID.randomUUID();
        state.memory(oldest).lastSeen = 0;
        for (int i = 1; i <= 8; i++) state.memory(UUID.randomUUID()).lastSeen = i;
        assertEquals(8, state.players.size());
        assertFalse(state.players.containsKey(oldest));
    }

    @Test void personalityAndMemoriesSurviveNbtRoundTrip() {
        VillagerState original = new VillagerState();
        original.personality = Personality.GRUMPY;
        UUID player = UUID.randomUUID();
        PlayerMemory memory = original.memory(player);
        memory.interact(100);
        memory.visit(120);
        memory.distrustUntil = 12000;
        CompoundTag root = new CompoundTag();
        root.putString("UnrelatedMod", "preserved");
        original.save(root);
        VillagerState restored = new VillagerState();
        restored.load(root);
        assertEquals(Personality.GRUMPY, restored.personality);
        assertEquals(memory.familiarity, restored.players.get(player).familiarity);
        assertEquals(12000, restored.players.get(player).distrustUntil);
        assertEquals(memory.lastVisit, restored.players.get(player).lastVisit);
        assertEquals("preserved", Nbt.getString(root, "UnrelatedMod"));
    }

    @Test void vanillaVillagersWithoutModNbtMigrateLazily() {
        VillagerState state = new VillagerState();
        state.load(new CompoundTag());
        assertNull(state.personality);
        assertTrue(state.players.isEmpty());
    }

    @Test void corruptPersonalityCanBeReassigned() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Personality", "NOT_A_PERSONALITY");
        CompoundTag root = new CompoundTag();
        root.put("VillagersAlive", tag);
        VillagerState state = new VillagerState();
        state.load(root);
        assertNull(state.personality);
    }

    @Test void unsafeConfigurationValuesAreClamped() {
        AliveConfig config = new AliveConfig();
        config.observationIntervalTicks = 0;
        config.maxDecisionsPerTick = Integer.MAX_VALUE;
        config.observationDistance = Double.NaN;
        config.reactionChance = 9;
        config.maxTrackedPlayersPerVillager = 100000;
        config.maxSimultaneousInteractionsPerVillage = -1;
        config.minCooldownTicks = 300;
        config.maxCooldownTicks = 1;
        config.validate();
        assertEquals(20, config.observationIntervalTicks);
        assertEquals(64, config.maxDecisionsPerTick);
        assertEquals(16, config.observationDistance);
        assertEquals(1, config.reactionChance);
        assertEquals(32, config.maxTrackedPlayersPerVillager);
        assertEquals(0, config.maxSimultaneousInteractionsPerVillage);
        assertEquals(300, config.maxCooldownTicks);
    }

    @Test void missingFeatureKeysAreBackfilledAndExplicitDisablesPersist() throws Exception {
        Path path = directory.resolve("config.json");
        Files.writeString(path, "{\"behaviors\":{\"BABY_IMITATION\":false},\"personalityWeights\":null}");
        AliveConfig config = AliveConfig.load(path);
        assertFalse(config.allows(Feature.BABY_IMITATION));
        assertTrue(config.allows(Feature.BABY_FOLLOWING));
        assertEquals(8, config.personalityWeights.size());
    }

    @Test void invalidConfigurationIsPreserved() throws Exception {
        Path path = directory.resolve("config.json");
        Files.writeString(path, "invalid json");
        assertTrue(AliveConfig.load(path).enabled);
        assertEquals("invalid json", Files.readString(path));
    }

    @Test void firstLaunchWritesAllFeatureSwitches() {
        Path path = directory.resolve("nested/config.json");
        AliveConfig config = AliveConfig.load(path);
        assertTrue(Files.exists(path));
        assertEquals(Feature.values().length, config.behaviors.size());
        for (Feature feature : Feature.values()) assertEquals(feature.defaultEnabled(), config.behaviors.get(feature.name()));
    }

    @Test void giftsAreOptIn() {
        AliveConfig config = new AliveConfig();
        assertFalse(config.allows(Feature.GIFTS));
        config.behaviors.remove("GIFTS");
        assertFalse(config.allows(Feature.GIFTS), "Missing opt-in switches must stay off");
        config.validate();
        assertEquals(Boolean.FALSE, config.behaviors.get("GIFTS"));
    }

    @Test void familiarityFadesOnlyForFullAbsences() {
        PlayerMemory memory = new PlayerMemory();
        memory.familiarity = 10;
        memory.lastSeen = 1000;
        memory.decay(1000 + 47999, 48000);
        assertEquals(10, memory.familiarity);
        memory.decay(1000 + 48000 * 3 + 5, 48000);
        assertEquals(7, memory.familiarity);
        memory.decay(1000 + 48000 * 3 + 10, 48000);
        assertEquals(7, memory.familiarity, "The same absence must not be counted twice");
        memory.decay(Long.MAX_VALUE / 4, 48000);
        assertEquals(0, memory.familiarity);
    }

    @Test void newMemoriesDoNotDecay() {
        PlayerMemory memory = new PlayerMemory();
        memory.decay(10_000_000, 1200);
        assertEquals(0, memory.familiarity);
        memory.visit(10_000_000);
        assertEquals(1, memory.familiarity);
    }

    @Test void giftCooldownAndThreshold() {
        PlayerMemory memory = new PlayerMemory();
        memory.familiarity = 39;
        assertFalse(memory.canGift(0, 40, 24000));
        memory.familiarity = 40;
        assertTrue(memory.canGift(0, 40, 24000));
        memory.lastGift = 100;
        assertFalse(memory.canGift(24099, 40, 24000));
        assertTrue(memory.canGift(24100, 40, 24000));
    }

    @Test void bondsAreClampedAndClassified() {
        Bond bond = new Bond();
        for (int i = 0; i < 50; i++) bond.change(1, i);
        assertEquals(Bond.MAX, bond.affinity);
        assertTrue(bond.friend());
        for (int i = 0; i < 50; i++) bond.change(-2, i);
        assertEquals(-Bond.MAX, bond.affinity);
        assertTrue(bond.rival());
        assertEquals(49, bond.lastSeen);
    }

    @Test void bondsAreBoundedAndEvictLeastRecentlySeenVillager() {
        VillagerState state = new VillagerState();
        UUID oldest = UUID.randomUUID();
        state.bond(oldest).lastSeen = 0;
        for (int i = 1; i <= 8; i++) state.bond(UUID.randomUUID()).lastSeen = i;
        assertEquals(8, state.bonds.size());
        assertFalse(state.bonds.containsKey(oldest));
        assertNull(state.existingBond(oldest), "Lookups must not create entries");
    }

    @Test void bondsAndGiftsSurviveNbtRoundTrip() {
        VillagerState original = new VillagerState();
        original.personality = Personality.SOCIAL;
        UUID neighbor = UUID.randomUUID();
        original.bond(neighbor).change(-7, 300);
        UUID player = UUID.randomUUID();
        original.memory(player).lastGift = 4242;
        CompoundTag root = new CompoundTag();
        original.save(root);
        VillagerState restored = new VillagerState();
        restored.load(root);
        assertEquals(-7, restored.bonds.get(neighbor).affinity);
        assertEquals(300, restored.bonds.get(neighbor).lastSeen);
        assertEquals(4242, restored.players.get(player).lastGift);
        assertEquals(VillagerState.DATA_VERSION, Nbt.getInt(Nbt.getCompound(root, VillagerState.KEY), "Version", 0));
    }

    @Test void version1SavesFromRelease100StillLoad() {
        // Exactly what 1.0.0 wrote: putUUID stored the same four-int array.
        UUID player = UUID.randomUUID();
        CompoundTag item = new CompoundTag();
        item.putIntArray("Player", UUIDUtil.uuidToIntArray(player));
        item.putInt("Familiarity", 30);
        item.putInt("Attention", 2);
        item.putLong("LastSeen", 50);
        item.putLong("LastVisit", 40);
        item.putLong("LastInteraction", 45);
        item.putLong("DistrustUntil", 900);
        ListTag players = new ListTag();
        players.add(item);
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", 1);
        tag.putString("Personality", "LONELY");
        tag.put("Players", players);
        CompoundTag root = new CompoundTag();
        root.put(VillagerState.KEY, tag);
        VillagerState state = new VillagerState();
        state.load(root);
        assertEquals(Personality.LONELY, state.personality);
        assertEquals(30, state.players.get(player).familiarity);
        assertEquals(900, state.players.get(player).distrustUntil);
        assertTrue(state.players.get(player).canGift(0, 8, 24000), "Missing gift time must not block a first gift");
        assertTrue(state.bonds.isEmpty());
    }

    @Test void lastingBondsNeverFadeBelowTheirFloor() {
        PlayerMemory memory = new PlayerMemory();
        memory.familiarity = 30;
        memory.lastSeen = 1;
        memory.childhoodFriend = true;
        memory.decay(Long.MAX_VALUE / 4, 48000);
        assertEquals(PlayerMemory.LASTING, memory.familiarity);
        PlayerMemory low = new PlayerMemory();
        low.familiarity = 12;
        low.lastSeen = 1;
        low.savior = true;
        low.decay(Long.MAX_VALUE / 4, 48000);
        assertEquals(12, low.familiarity, "Decay must never raise familiarity to the floor");
        low.makeLasting();
        assertEquals(PlayerMemory.LASTING, low.familiarity);
    }

    @Test void absenceIsMeasuredOnlyForPlayersSeenBefore() {
        PlayerMemory memory = new PlayerMemory();
        assertEquals(0, memory.absence(100_000));
        memory.visit(1000);
        assertEquals(29_000, memory.absence(30_000));
        assertEquals(0, memory.absence(500));
    }

    @Test void heroesAreHonoredOncePerEffect() {
        PlayerMemory memory = new PlayerMemory();
        assertTrue(memory.canHonor(0));
        memory.lastHonored = 1000;
        assertFalse(memory.canHonor(1000 + PlayerMemory.HONOR_COOLDOWN - 1));
        assertTrue(memory.canHonor(1000 + PlayerMemory.HONOR_COOLDOWN));
    }

    @Test void strongerGreetingsAreNotReplaced() {
        VillagerState state = new VillagerState();
        UUID player = UUID.randomUUID();
        state.greet(player, VillagerState.Greeting.HERO, 100);
        state.greet(player, VillagerState.Greeting.WELCOME, 200);
        assertEquals(VillagerState.Greeting.HERO, state.greeting);
        state.greet(player, VillagerState.Greeting.SAVIOR, 300);
        assertEquals(VillagerState.Greeting.SAVIOR, state.greeting);
        UUID other = UUID.randomUUID();
        state.greet(other, VillagerState.Greeting.WELCOME, 400);
        assertEquals(other, state.greetPlayer);
    }

    @Test void lastingMemoriesAreEvictedLast() {
        VillagerState state = new VillagerState();
        UUID friend = UUID.randomUUID();
        PlayerMemory memory = state.memory(friend);
        memory.lastSeen = 0;
        memory.childhoodFriend = true;
        for (int i = 1; i <= 12; i++) state.memory(UUID.randomUUID()).lastSeen = i;
        assertTrue(state.players.containsKey(friend), "A childhood friend must outlast ordinary acquaintances");
    }

    @Test void lastingBondsAndHonorsSurviveNbtRoundTrip() {
        VillagerState original = new VillagerState();
        original.personality = Personality.FRIENDLY;
        UUID player = UUID.randomUUID();
        PlayerMemory memory = original.memory(player);
        memory.childhoodFriend = true;
        memory.savior = true;
        memory.lastHonored = 777;
        CompoundTag root = new CompoundTag();
        original.save(root);
        VillagerState restored = new VillagerState();
        restored.load(root);
        PlayerMemory loaded = restored.players.get(player);
        assertTrue(loaded.childhoodFriend);
        assertTrue(loaded.savior);
        assertEquals(777, loaded.lastHonored);
    }

    @Test void version2SavesFromRelease110StillLoad() {
        UUID player = UUID.randomUUID();
        CompoundTag item = new CompoundTag();
        Nbt.putUuid(item, "Player", player);
        item.putInt("Familiarity", 30);
        item.putLong("LastSeen", 50);
        item.putLong("LastGift", 60);
        ListTag players = new ListTag();
        players.add(item);
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", 2);
        tag.putString("Personality", "SOCIAL");
        tag.put("Players", players);
        CompoundTag root = new CompoundTag();
        root.put(VillagerState.KEY, tag);
        VillagerState state = new VillagerState();
        state.load(root);
        PlayerMemory memory = state.players.get(player);
        assertEquals(30, memory.familiarity);
        assertFalse(memory.lasting());
        assertTrue(memory.canHonor(0), "Missing honor time must not block a first honor");
    }

    @Test void mentorBondsSurviveSaveAndOlderDataStartsWithoutOne() {
        VillagerState learner = new VillagerState();
        UUID mentor = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        learner.learnFrom(other);
        learner.learnFrom(mentor);
        learner.learnFrom(mentor);
        assertNull(learner.mentor(), "Lessons with a different adult should not count toward this bond");

        VillagerState restored = new VillagerState();
        restored.read(learner.write());
        restored.learnFrom(mentor);
        restored.learnFrom(other);
        assertEquals(mentor, restored.mentor(), "An established mentor should stay with the child");
        restored.nextMentorGreeting = 24000;
        learner.read(restored.write());
        assertEquals(mentor, learner.mentor());
        assertEquals(24000, learner.nextMentorGreeting);

        CompoundTag oldSave = new CompoundTag();
        oldSave.putInt("Version", 3);
        oldSave.putString("Personality", "CURIOUS");
        learner.read(oldSave);
        assertEquals(Personality.CURIOUS, learner.personality);
        assertNull(learner.mentorCandidate());
        assertNull(learner.mentor());
        assertEquals(0, learner.nextMentorGreeting);
    }

    @Test void newBehaviorsAreOnByDefault() {
        AliveConfig config = new AliveConfig();
        for (Feature feature : new Feature[] { Feature.JUKEBOX_DANCING, Feature.FIREWORK_REACTIONS, Feature.WELCOME_BACK,
            Feature.RAID_HEROES, Feature.CURE_GRATITUDE, Feature.CHILDHOOD_FRIENDS, Feature.MOURNING, Feature.EVENING_GATHERINGS,
            Feature.VILLAGE_MENTORS }) {
            assertTrue(config.allows(feature), feature + " should default to on");
        }
        config.welcomeBackTicks = 5;
        config.validate();
        assertEquals(1200, config.welcomeBackTicks);
    }

    @Test void everyTraitBelongsToSomePersonality() {
        for (Personality.Trait trait : Personality.Trait.values()) {
            boolean used = false;
            for (Personality personality : Personality.values()) used |= personality.has(trait);
            assertTrue(used, trait + " is not used by any personality");
        }
    }

    @Test void traitsPreserveRelease100Temperaments() {
        assertTrue(Personality.GRUMPY.has(Personality.Trait.DISAPPROVES_OF_NOISE));
        assertTrue(Personality.SERIOUS.has(Personality.Trait.DISAPPROVES_OF_NOISE));
        assertFalse(Personality.FRIENDLY.has(Personality.Trait.DISAPPROVES_OF_NOISE));
        assertTrue(Personality.TIMID.has(Personality.Trait.SHY));
        assertTrue(Personality.LONELY.has(Personality.Trait.AVOIDED_BY_OTHERS));
        assertEquals(2.0, Personality.SOCIAL.sociability());
        assertEquals(0.4, Personality.TIMID.sociability());
    }
}
