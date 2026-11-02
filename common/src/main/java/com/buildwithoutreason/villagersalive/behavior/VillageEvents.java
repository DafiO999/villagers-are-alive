package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Server-thread only. Values never retain levels/entities; unloaded worlds can be collected. */
public final class VillageEvents {
    public enum Kind { BUILD, BELL, ATTACK, HELP, PLAYER_JUMP, IMITATE_JUMP, IMITATE_SNEAK, INTEREST, CHILD_PLAY }
    public record Event(long id, Kind kind, Vec3 position, UUID actor, long time, int strength) {}
    private record Lease(Vec3 position, long until) {}
    private static final Map<ServerLevel, WorldState> WORLDS = new WeakHashMap<>();

    private VillageEvents() {}
    private static WorldState world(ServerLevel level) { return WORLDS.computeIfAbsent(level, key -> new WorldState()); }

    public static void emit(ServerLevel level, Kind kind, Vec3 position, UUID actor) {
        if (!VillagersAlive.config().enabled) return;
        WorldState state = world(level);
        long now = level.getGameTime();
        state.prune(now);
        int strength = 1;
        for (Event event : state.events) {
            if (event.kind == kind && event.position.distanceToSqr(position) < 64 && now - event.time < 200) {
                strength = Math.max(strength, event.strength + 1);
                // Coalesce mining, building and child activity; bells keep their repetition count.
                if (kind != Kind.BELL && now - event.time < 20) return;
            }
        }
        if (state.events.size() >= 64) state.events.removeFirst();
        state.events.addLast(new Event(++state.sequence, kind, position, actor, now, Math.min(strength, 10)));
    }

    public static Event newest(ServerLevel level, Vec3 position, long after, double radius) {
        WorldState state = world(level);
        state.prune(level.getGameTime());
        Event newest = null;
        for (Event event : state.events) {
            if (event.id > after && event.position.distanceToSqr(position) <= radius * radius) {
                // Do not let building noise hide an attack in the same observation window.
                if (newest == null || event.kind == Kind.ATTACK || newest.kind != Kind.ATTACK) newest = event;
            }
        }
        return newest;
    }

    public static boolean decision(ServerLevel level) {
        WorldState state = world(level);
        long now = level.getGameTime();
        if (state.budgetTick != now) { state.budgetTick = now; state.decisions = 0; }
        return state.decisions++ < VillagersAlive.config().maxDecisionsPerTick;
    }

    public static boolean acquire(ServerLevel level, UUID villager, Vec3 position, long until) {
        WorldState state = world(level);
        state.prune(level.getGameTime());
        double radius = VillagersAlive.config().villageInteractionRadius;
        long neighbors = state.leases.entrySet().stream()
            .filter(entry -> !entry.getKey().equals(villager) && entry.getValue().position.distanceToSqr(position) < radius * radius)
            .count();
        if (neighbors >= VillagersAlive.config().maxSimultaneousInteractionsPerVillage) return false;
        // Also bound retained state in pathological worlds with many distant settlements.
        if (state.leases.size() >= 512) return false;
        state.leases.put(villager, new Lease(position, until));
        return true;
    }

    public static void release(ServerLevel level, UUID villager) { world(level).leases.remove(villager); }

    private static final class WorldState {
        final Deque<Event> events = new ArrayDeque<>();
        final Map<UUID, Lease> leases = new HashMap<>();
        long sequence;
        long budgetTick = Long.MIN_VALUE;
        long lastPrune = Long.MIN_VALUE;
        int decisions;

        void prune(long now) {
            if (lastPrune == now) return;
            lastPrune = now;
            events.removeIf(event -> now - event.time > 200);
            leases.values().removeIf(lease -> lease.until <= now);
        }
    }
}
