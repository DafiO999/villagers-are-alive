package com.buildwithoutreason.villagersalive.data;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import net.minecraft.util.Mth;
import static com.buildwithoutreason.villagersalive.data.Personality.Trait.*;

/**
 * A personality is a personal-space preference, a sociability multiplier and a set of traits. Behaviors ask
 * about traits rather than naming personalities, so adding a personality is a one-line change here.
 */
public enum Personality {
    FRIENDLY(1.8, 1.3, SEEKS_PLAYERS, CHATTY, GENEROUS, GRATEFUL),
    GRUMPY(3.0, 1.0, DISAPPROVES_OF_NOISE, WATCHES_COMMOTION, RETREATS_FROM_STARES, ARGUMENTATIVE, STORM_GRUMBLER, WARY_OF_TRADERS),
    CURIOUS(2.0, 1.0, WATCHES_COMMOTION, INQUISITIVE, WATCHES_PLAYERS, SHARES_INTEREST, WELCOMES_TRADERS),
    TIMID(3.8, 0.4, SHY, AVOIDED_BY_OTHERS, STORM_SHY, UNEASY_AT_DUSK),
    PLAYFUL(1.8, 1.3, JOINS_PLAY, GENEROUS, CHEERS_AT_DAWN, PLAYS_IN_RAIN, DANCES),
    SERIOUS(2.8, 0.4, DISAPPROVES_OF_NOISE, WATCHES_COMMOTION, WARY_OF_TRADERS),
    SOCIAL(1.5, 2.0, CHATTY, HOSTS_GATHERINGS, SHARES_INTEREST, GENEROUS, WELCOMES_TRADERS, DANCES),
    LONELY(3.2, 1.0, SOLITARY, AVOIDED_BY_OTHERS, SEEKS_FAMILIAR_PLAYERS);

    public enum Trait {
        /** Shakes its head at jumping, bells, building noise and rowdy play, and interrupts disruptive play. */
        DISAPPROVES_OF_NOISE,
        /** Turns to watch jumping and other commotion. */
        WATCHES_COMMOTION,
        /** Walks over to players in its free time. */
        SEEKS_PLAYERS,
        /** Walks over only to familiar players or players who gave it attention. */
        SEEKS_FAMILIAR_PLAYERS,
        /** Watches what players are doing. */
        WATCHES_PLAYERS,
        /** Inspects dropped items. */
        INQUISITIVE,
        /** Walks over to points of interest others noticed. */
        SHARES_INTEREST,
        /** Keeps away from strangers and sprinting players. */
        SHY,
        /** Other villagers avoid starting conversations with it. */
        AVOIDED_BY_OTHERS,
        /** Wanders alone instead of socializing. */
        SOLITARY,
        /** Starts conversations readily. */
        CHATTY,
        /** Gathers other villagers around itself. */
        HOSTS_GATHERINGS,
        /** Joins children's games. */
        JOINS_PLAY,
        /** Backs away from players who stare. */
        RETREATS_FROM_STARES,
        /** Disagrees with villagers who play noisily. */
        ARGUMENTATIVE,
        /** May leave a small gift for a well-known player. */
        GENEROUS,
        /** Values protection from monsters more than others do. */
        GRATEFUL,
        /** Startles during thunderstorms. */
        STORM_SHY,
        /** Grumbles at thunderstorms. */
        STORM_GRUMBLER,
        /** Glances around nervously as night falls. */
        UNEASY_AT_DUSK,
        /** Celebrates sunrise with a little jump. */
        CHEERS_AT_DAWN,
        /** Splashes around in the rain. */
        PLAYS_IN_RAIN,
        /** Walks over to greet wandering traders. */
        WELCOMES_TRADERS,
        /** Eyes wandering traders with suspicion. */
        WARY_OF_TRADERS,
        /** Dances near a playing jukebox and cheers at fireworks. */
        DANCES
    }

    private final double personalSpace;
    private final double sociability;
    private final Set<Trait> traits;

    Personality(double personalSpace, double sociability, Trait... traits) {
        this.personalSpace = personalSpace;
        this.sociability = sociability;
        this.traits = traits.length == 0 ? EnumSet.noneOf(Trait.class) : EnumSet.of(traits[0], traits);
    }

    public double personalSpace() { return personalSpace; }
    /** Multiplier applied to the configured village interaction chance. */
    public double sociability() { return sociability; }
    public boolean has(Trait trait) { return traits.contains(trait); }

    public static Personality choose(Map<String, Integer> weights, IntUnaryOperator random) {
        int total = 0;
        for (Personality p : values()) total += Mth.clamp(weights.getOrDefault(p.name(), 1), 0, 10000);
        if (total == 0) return values()[random.applyAsInt(values().length)];
        int choice = random.applyAsInt(total);
        for (Personality p : values()) {
            choice -= Mth.clamp(weights.getOrDefault(p.name(), 1), 0, 10000);
            if (choice < 0) return p;
        }
        return FRIENDLY;
    }

    public static Personality parse(String name) {
        try { return valueOf(name); } catch (IllegalArgumentException exception) { return null; }
    }
}
