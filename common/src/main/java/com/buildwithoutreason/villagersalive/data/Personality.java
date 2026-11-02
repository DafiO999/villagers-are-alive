package com.buildwithoutreason.villagersalive.data;

import java.util.Map;
import java.util.function.IntUnaryOperator;

public enum Personality {
    FRIENDLY(1.8), GRUMPY(3.0), CURIOUS(2.0), TIMID(3.8),
    PLAYFUL(1.8), SERIOUS(2.8), SOCIAL(1.5), LONELY(3.2);

    private final double personalSpace;
    Personality(double personalSpace) { this.personalSpace = personalSpace; }
    public double personalSpace() { return personalSpace; }

    public static Personality choose(Map<String, Integer> weights, IntUnaryOperator random) {
        int total = 0;
        for (Personality p : values()) total += Math.clamp(weights.getOrDefault(p.name(), 1), 0, 10000);
        if (total == 0) return values()[random.applyAsInt(values().length)];
        int choice = random.applyAsInt(total);
        for (Personality p : values()) {
            choice -= Math.clamp(weights.getOrDefault(p.name(), 1), 0, 10000);
            if (choice < 0) return p;
        }
        return FRIENDLY;
    }

    public static Personality parse(String name) {
        try { return valueOf(name); } catch (IllegalArgumentException exception) { return null; }
    }
}
