package com.buildwithoutreason.villagersalive;

import com.buildwithoutreason.villagersalive.config.AliveConfig;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.buildwithoutreason.villagersalive.data.PlayerMemory;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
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
        assertEquals("preserved", root.getString("UnrelatedMod"));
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
        assertTrue(config.behaviors.values().stream().allMatch(Boolean::booleanValue));
    }
}
