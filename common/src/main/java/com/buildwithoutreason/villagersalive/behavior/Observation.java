package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.compat.Compat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif

/** One bounded-radius entity query per scheduled decision, reused by all behavior branches. */
public final class Observation {
    static final double DANGER_DISTANCE = 8;
    final List<Villager> villagers = new ArrayList<>();
    ServerPlayer player;
    LivingEntity danger;
    ItemEntity item;
    Entity curiosity;
    Entity cat;
    Entity golem;
    Entity trader;

    public Observation(Villager self, ServerLevel level) {
        double radius = VillagersAlive.config().observationDistance;
        double closest = radius * radius;
        for (ServerPlayer candidate : level.players()) {
            if (candidate.isSpectator() || !candidate.isAlive()) continue;
            double distance = self.distanceToSqr(candidate);
            if (distance < closest && self.hasLineOfSight(candidate)) { player = candidate; closest = distance; }
        }
        double localRadius = Math.min(radius, 12);
        for (Entity entity : level.getEntities(self, self.getBoundingBox().inflate(localRadius), Entity::isAlive)) {
            double distance = self.distanceToSqr(entity);
            if (entity instanceof Villager other) {
                if (villagers.size() < 24 && self.hasLineOfSight(other)) villagers.add(other);
            } else if (entity instanceof Enemy) {
                // Monsters are never curiosities; only nearby visible ones count as danger.
                if (entity instanceof LivingEntity living && distance < DANGER_DISTANCE * DANGER_DISTANCE &&
                    (danger == null || distance < self.distanceToSqr(danger)) && self.hasLineOfSight(entity)) danger = living;
            } else if (entity instanceof ItemEntity dropped) {
                if ((item == null || distance < self.distanceToSqr(item)) && self.hasLineOfSight(entity)) item = dropped;
            } else if (entity.getType() == Compat.CAT) {
                if (cat == null && self.hasLineOfSight(entity)) cat = entity;
            } else if (entity.getType() == Compat.IRON_GOLEM) {
                if (golem == null && self.hasLineOfSight(entity)) golem = entity;
            } else if (entity.getType() == Compat.WANDERING_TRADER) {
                if (trader == null && self.hasLineOfSight(entity)) trader = entity;
            } else if (entity instanceof LivingEntity && !(entity instanceof ServerPlayer) && curiosity == null &&
                self.hasLineOfSight(entity)) {
                curiosity = entity;
            }
        }
        villagers.sort(Comparator.comparingDouble(self::distanceToSqr));
    }

    public LivingEntity danger() { return danger; }
    public Entity curiosity() { return curiosity; }

    Villager adult() { return villagers.stream().filter(v -> !v.isBaby() && !v.isSleeping()).findFirst().orElse(null); }
    Villager child() { return villagers.stream().filter(Villager::isBaby).findFirst().orElse(null); }
}
