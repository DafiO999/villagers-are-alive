package com.buildwithoutreason.villagersalive.data;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.Action;
import com.buildwithoutreason.villagersalive.compat.Nbt;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.ToLongFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class VillagerState {
    /** Why a villager is about to greet a player it just noticed. */
    public enum Greeting { WELCOME, HERO, SAVIOR }

    /** 1: personality and players. 2: villager bonds and gifts. 3: lasting bonds and raid honors. 4: mentors. */
    public static final int DATA_VERSION = 4;
    public static final String KEY = "VillagersAlive";
    private static final int LESSONS_TO_BOND = 3;

    public Personality personality;
    public final Map<UUID, PlayerMemory> players = new LinkedHashMap<>();
    public final Map<UUID, Bond> bonds = new LinkedHashMap<>();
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
    public long hintUntil;
    public long lastDawnCheer = -1;
    public long lastEveningGathering = -1;
    public long lastMourned;
    private UUID mentorCandidate;
    private int mentorLessons;
    public long nextMentorGreeting;
    /** Null until the first tick; then whether the villager was a child on its previous tick. */
    public Boolean wasBaby;
    public UUID greetPlayer;
    public Greeting greeting;
    public long greetUntil;
    /** Game time of the most recent greeting, for tests and debugging. */
    public long lastGreeting = Long.MIN_VALUE;

    public void greet(UUID player, Greeting reason, long until) {
        // A hero's welcome or a savior's thanks is never replaced by an ordinary welcome back.
        if (player.equals(greetPlayer) && greeting != null && reason.ordinal() < greeting.ordinal()) return;
        greetPlayer = player;
        greeting = reason;
        greetUntil = until;
    }

    public PlayerMemory memory(UUID player) {
        PlayerMemory existing = players.get(player);
        if (existing != null) return existing;
        // Childhood friends and saviors are forgotten only after everyone else.
        evict(players, VillagersAlive.config().maxTrackedPlayersPerVillager,
            memory -> memory.lasting() ? Long.MAX_VALUE / 4 + memory.lastSeen : memory.lastSeen);
        PlayerMemory result = new PlayerMemory();
        players.put(player, result);
        return result;
    }

    public Bond bond(UUID villager) {
        Bond existing = bonds.get(villager);
        if (existing != null) return existing;
        evict(bonds, VillagersAlive.config().maxRelationshipsPerVillager, bond -> bond.lastSeen);
        Bond result = new Bond();
        bonds.put(villager, result);
        return result;
    }

    /** Read-only lookup that never creates or evicts an entry. */
    public Bond existingBond(UUID villager) { return bonds.get(villager); }

    public UUID mentorCandidate() { return mentorCandidate; }

    public UUID mentor() { return mentorLessons == LESSONS_TO_BOND ? mentorCandidate : null; }

    /** Three lessons with the same adult form a lasting bond. */
    public void learnFrom(UUID adult) {
        if (mentor() != null) return;
        mentorLessons = adult.equals(mentorCandidate) ? mentorLessons + 1 : 1;
        mentorCandidate = adult;
    }

    private static <T> void evict(Map<UUID, T> map, int max, ToLongFunction<T> lastSeen) {
        while (map.size() >= max) {
            UUID oldest = map.entrySet().stream().min(Comparator.comparingLong(entry -> lastSeen.applyAsLong(entry.getValue())))
                .orElseThrow().getKey();
            map.remove(oldest);
        }
    }

    public CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Version", DATA_VERSION);
        if (personality != null) tag.putString("Personality", personality.name());
        if (mentorCandidate != null) {
            Nbt.putUuid(tag, "Mentor", mentorCandidate);
            tag.putInt("MentorLessons", mentorLessons);
            if (nextMentorGreeting > 0) tag.putLong("NextMentorGreeting", nextMentorGreeting);
        }
        ListTag memories = new ListTag();
        players.forEach((id, memory) -> {
            CompoundTag item = new CompoundTag();
            Nbt.putUuid(item, "Player", id);
            item.putInt("Familiarity", memory.familiarity);
            item.putInt("Attention", memory.attention);
            item.putLong("LastSeen", memory.lastSeen);
            item.putLong("LastVisit", memory.lastVisit);
            item.putLong("LastInteraction", memory.lastInteraction);
            item.putLong("DistrustUntil", memory.distrustUntil);
            item.putLong("LastGift", memory.lastGift);
            item.putLong("LastHonored", memory.lastHonored);
            item.putBoolean("ChildhoodFriend", memory.childhoodFriend);
            item.putBoolean("Savior", memory.savior);
            memories.add(item);
        });
        tag.put("Players", memories);
        ListTag neighbors = new ListTag();
        bonds.forEach((id, bond) -> {
            CompoundTag item = new CompoundTag();
            Nbt.putUuid(item, "Villager", id);
            item.putInt("Affinity", bond.affinity);
            item.putLong("LastSeen", bond.lastSeen);
            neighbors.add(item);
        });
        tag.put("Villagers", neighbors);
        return tag;
    }

    /** Reads any data version; fields added later keep their defaults when absent. */
    public void read(CompoundTag tag) {
        personality = Personality.parse(Nbt.getString(tag, "Personality"));
        mentorCandidate = Nbt.getUuid(tag, "Mentor");
        mentorLessons = mentorCandidate == null ? 0 : Mth.clamp(Nbt.getInt(tag, "MentorLessons", 1), 1, LESSONS_TO_BOND);
        nextMentorGreeting = mentor() == null ? 0 : Math.max(0, Nbt.getLong(tag, "NextMentorGreeting", 0));
        players.clear();
        bonds.clear();
        int maxPlayers = VillagersAlive.config().maxTrackedPlayersPerVillager;
        for (CompoundTag item : Nbt.getCompounds(tag, "Players")) {
            if (players.size() >= maxPlayers) break;
            UUID id = Nbt.getUuid(item, "Player");
            if (id == null) continue;
            PlayerMemory memory = new PlayerMemory();
            memory.familiarity = Mth.clamp(Nbt.getInt(item, "Familiarity", 0), 0, 100);
            memory.attention = Mth.clamp(Nbt.getInt(item, "Attention", 0), 0, 5);
            memory.lastSeen = Nbt.getLong(item, "LastSeen", 0);
            memory.lastVisit = Nbt.getLong(item, "LastVisit", memory.lastVisit);
            memory.lastInteraction = Nbt.getLong(item, "LastInteraction", memory.lastInteraction);
            memory.distrustUntil = Nbt.getLong(item, "DistrustUntil", 0);
            memory.lastGift = Nbt.getLong(item, "LastGift", memory.lastGift);
            memory.lastHonored = Nbt.getLong(item, "LastHonored", memory.lastHonored);
            memory.childhoodFriend = Nbt.getBoolean(item, "ChildhoodFriend");
            memory.savior = Nbt.getBoolean(item, "Savior");
            players.put(id, memory);
        }
        int maxBonds = VillagersAlive.config().maxRelationshipsPerVillager;
        for (CompoundTag item : Nbt.getCompounds(tag, "Villagers")) {
            if (bonds.size() >= maxBonds) break;
            UUID id = Nbt.getUuid(item, "Villager");
            if (id == null) continue;
            Bond bond = new Bond();
            bond.affinity = Mth.clamp(Nbt.getInt(item, "Affinity", 0), -Bond.MAX, Bond.MAX);
            bond.lastSeen = Nbt.getLong(item, "LastSeen", 0);
            bonds.put(id, bond);
        }
    }

    /** Stores this state under {@link #KEY} in an entity's root tag. */
    public void save(CompoundTag root) { root.put(KEY, write()); }

    public void load(CompoundTag root) { read(Nbt.getCompound(root, KEY)); }
}
