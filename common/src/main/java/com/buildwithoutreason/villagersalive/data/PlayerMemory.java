package com.buildwithoutreason.villagersalive.data;

public final class PlayerMemory {
    /** Familiarity a child needs with a player when it grows up to keep them as a childhood friend. */
    public static final int CHILDHOOD_FRIEND = 16;
    /** Familiarity that never fades for childhood friends and for the player who cured a villager. */
    public static final int LASTING = 20;
    /** A raid hero is honored at most once per Hero of the Village effect (40 minutes). */
    public static final long HONOR_COOLDOWN = 48000;

    public int familiarity;
    public int attention;
    public long lastSeen;
    public long lastVisit = Long.MIN_VALUE / 2;
    public long lastInteraction = Long.MIN_VALUE / 2;
    public long distrustUntil;
    public long lastGift = Long.MIN_VALUE / 2;
    public long lastHonored = Long.MIN_VALUE / 2;
    public boolean childhoodFriend;
    public boolean savior;

    public void visit(long now) {
        lastSeen = now;
        if (now - lastVisit >= 1200) {
            familiarity = Math.min(100, familiarity + 1);
            lastVisit = now;
        }
    }

    public void interact(long now) {
        if (now - lastInteraction < 20) return;
        if (now - lastInteraction > 1200) attention = 0;
        attention = Math.min(5, attention + 1);
        familiarity = Math.min(100, familiarity + 2);
        lastSeen = now;
        lastInteraction = now;
    }

    /**
     * Loses one point of familiarity for every full interval the player stayed away, but never below
     * {@link #LASTING} for a lasting bond. Call before visit/interact.
     */
    public void decay(long now, long interval) {
        if (interval <= 0 || familiarity == 0 || lastSeen <= 0 || now <= lastSeen) return;
        long missed = (now - lastSeen) / interval;
        if (missed > 0) {
            int floor = lasting() ? Math.min(familiarity, LASTING) : 0;
            familiarity = (int) Math.max(floor, familiarity - missed);
            // Keep the remainder so repeated checks do not decay the same absence twice.
            lastSeen += missed * interval;
        }
    }

    /** Ticks since this villager last saw the player; zero for a player it has never seen. Read before {@link #decay}. */
    public long absence(long now) { return lastSeen <= 0 || now <= lastSeen ? 0 : now - lastSeen; }

    /** Marks a bond that never fades below {@link #LASTING}. */
    public void makeLasting() { familiarity = Math.max(familiarity, LASTING); }

    public boolean lasting() { return childhoodFriend || savior; }
    public boolean wantsAttention(long now) { return attention >= 3 && now - lastInteraction < 1200; }
    public boolean distrusts(long now) { return distrustUntil > now; }
    public boolean familiar() { return familiarity >= 8; }
    public boolean canGift(long now, int threshold, long cooldown) { return familiarity >= threshold && now - lastGift >= cooldown; }
    public boolean canHonor(long now) { return now - lastHonored >= HONOR_COOLDOWN; }
}
