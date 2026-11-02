package com.buildwithoutreason.villagersalive.data;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.Action;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

public final class VillagerState {
    public Personality personality;
    public final Map<UUID, PlayerMemory> players = new LinkedHashMap<>();
    public Action action;
    public long cooldownUntil;
    public long nextObservation = Long.MIN_VALUE;
    public long lastEvent;
    public long fearUntil;
    public Vec3 lastThreat;
    public int closeObservations;
    public UUID closeNeighbor;
    public UUID watchedPlayer;
    public int stareObservations;
    public int followingObservations;
    public double previousPlayerDistance;
    public Vec3 previousPlayerPosition;
    public Vec3 previousVillagerPosition;
    public float previousYaw;

    public PlayerMemory memory(UUID player) {
        PlayerMemory existing = players.get(player);
        if (existing != null) return existing;
        int max = VillagersAlive.config().maxTrackedPlayersPerVillager;
        if (players.size() >= max) {
            UUID oldest = players.entrySet().stream()
                .min(Comparator.comparingLong(entry -> entry.getValue().lastSeen)).orElseThrow().getKey();
            players.remove(oldest);
        }
        PlayerMemory result = new PlayerMemory();
        players.put(player, result);
        return result;
    }

    public void save(CompoundTag root) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", 1);
        if (personality != null) tag.putString("Personality", personality.name());
        ListTag memories = new ListTag();
        players.forEach((id, memory) -> {
            CompoundTag item = new CompoundTag();
            item.putUUID("Player", id);
            item.putInt("Familiarity", memory.familiarity);
            item.putInt("Attention", memory.attention);
            item.putLong("LastSeen", memory.lastSeen);
            item.putLong("LastVisit", memory.lastVisit);
            item.putLong("LastInteraction", memory.lastInteraction);
            item.putLong("DistrustUntil", memory.distrustUntil);
            memories.add(item);
        });
        tag.put("Players", memories);
        root.put("VillagersAlive", tag);
    }

    public void load(CompoundTag root) {
        CompoundTag tag = root.getCompound("VillagersAlive");
        personality = Personality.parse(tag.getString("Personality"));
        players.clear();
        ListTag memories = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(memories.size(), VillagersAlive.config().maxTrackedPlayersPerVillager); i++) {
            CompoundTag item = memories.getCompound(i);
            if (!item.hasUUID("Player")) continue;
            PlayerMemory memory = new PlayerMemory();
            memory.familiarity = Math.clamp(item.getInt("Familiarity"), 0, 100);
            memory.attention = Math.clamp(item.getInt("Attention"), 0, 5);
            memory.lastSeen = item.getLong("LastSeen");
            memory.lastVisit = item.getLong("LastVisit");
            memory.lastInteraction = item.getLong("LastInteraction");
            memory.distrustUntil = item.getLong("DistrustUntil");
            players.put(item.getUUID("Player"), memory);
        }
    }
}
