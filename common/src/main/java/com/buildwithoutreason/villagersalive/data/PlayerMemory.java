package com.buildwithoutreason.villagersalive.data;

public final class PlayerMemory {
    public int familiarity;
    public int attention;
    public long lastSeen;
    public long lastVisit = Long.MIN_VALUE / 2;
    public long lastInteraction = Long.MIN_VALUE / 2;
    public long distrustUntil;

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

    public boolean wantsAttention(long now) { return attention >= 3 && now - lastInteraction < 1200; }
    public boolean distrusts(long now) { return distrustUntil > now; }
    public boolean familiar() { return familiarity >= 8; }
}
