package com.buildwithoutreason.villagersalive.data;

import net.minecraft.util.Mth;

/** How one villager feels about a neighbor: shared conversations build affinity, disagreements erode it. */
public final class Bond {
    public static final int MAX = 20;
    public static final int FRIEND = 5;
    public static final int RIVAL = -5;
    public int affinity;
    public long lastSeen;

    public void change(int amount, long now) {
        affinity = Mth.clamp(affinity + amount, -MAX, MAX);
        lastSeen = now;
    }

    public boolean friend() { return affinity >= FRIEND; }
    public boolean rival() { return affinity <= RIVAL; }
}
