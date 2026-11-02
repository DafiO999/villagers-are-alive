package com.buildwithoutreason.villagersalive.config;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.data.Personality;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AliveConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public boolean enabled = true;
    public int observationIntervalTicks = 40;
    public int maxDecisionsPerTick = 8;
    public int maxSimultaneousInteractionsPerVillage = 4;
    public int maxTrackedPlayersPerVillager = 8;
    public double observationDistance = 16;
    public double villageInteractionRadius = 48;
    public double reactionChance = 0.18;
    public double interactionChance = 0.12;
    public int minCooldownTicks = 160;
    public int maxCooldownTicks = 400;
    public int maxBehaviorDurationTicks = 120;
    public int distrustDurationTicks = 12000;
    public Map<String, Boolean> behaviors = new LinkedHashMap<>();
    public Map<String, Integer> personalityWeights = new LinkedHashMap<>();

    public AliveConfig() {
        for (Feature feature : Feature.values()) behaviors.put(feature.name(), true);
        for (Personality personality : Personality.values()) personalityWeights.put(personality.name(), 1);
    }

    public boolean allows(Feature feature) { return behaviors.getOrDefault(feature.name(), true); }

    public static AliveConfig load(Path path) {
        AliveConfig result;
        try {
            if (Files.exists(path)) {
                result = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), AliveConfig.class);
                if (result == null) throw new IllegalArgumentException("Configuration must be a JSON object");
            } else {
                result = new AliveConfig();
                Files.createDirectories(path.getParent());
                Files.writeString(path, GSON.toJson(result) + System.lineSeparator(), StandardCharsets.UTF_8);
            }
            result.validate();
            return result;
        } catch (IOException | RuntimeException exception) {
            // Keep invalid user configuration intact; never silently overwrite it.
            VillagersAlive.LOGGER.error("Could not load {}. Using safe defaults until restart.", path, exception);
            return new AliveConfig();
        }
    }

    public void validate() {
        observationIntervalTicks = clamp(observationIntervalTicks, 20, 1200);
        maxDecisionsPerTick = clamp(maxDecisionsPerTick, 1, 64);
        maxSimultaneousInteractionsPerVillage = clamp(maxSimultaneousInteractionsPerVillage, 0, 32);
        maxTrackedPlayersPerVillager = clamp(maxTrackedPlayersPerVillager, 1, 32);
        observationDistance = finite(observationDistance, 16, 4, 32);
        villageInteractionRadius = finite(villageInteractionRadius, 48, 16, 128);
        reactionChance = finite(reactionChance, 0.18, 0, 1);
        interactionChance = finite(interactionChance, 0.12, 0, 1);
        minCooldownTicks = clamp(minCooldownTicks, 40, 24000);
        maxCooldownTicks = clamp(maxCooldownTicks, minCooldownTicks, 24000);
        maxBehaviorDurationTicks = clamp(maxBehaviorDurationTicks, 20, 200);
        distrustDurationTicks = clamp(distrustDurationTicks, 200, 168000);
        if (behaviors == null) behaviors = new LinkedHashMap<>();
        if (personalityWeights == null) personalityWeights = new LinkedHashMap<>();
        for (Feature feature : Feature.values()) {
            if (behaviors.get(feature.name()) == null) behaviors.put(feature.name(), true);
        }
        for (Personality personality : Personality.values()) {
            Integer weight = personalityWeights.get(personality.name());
            personalityWeights.put(personality.name(), clamp(weight == null ? 1 : weight, 0, 10000));
        }
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
    private static double finite(double value, double fallback, double min, double max) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
    }
}
