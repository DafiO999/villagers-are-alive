package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;

/** One bounded-radius entity query per scheduled decision, reused by all behavior branches. */
final class Observation {
    final List<Villager> villagers = new ArrayList<>();
    ServerPlayer player;
    LivingEntity danger;
    ItemEntity item;
    Entity curiosity;

    Observation(Villager self, ServerLevel level) {
        double radius = VillagersAlive.config().observationDistance;
        double closest = radius * radius;
        for (ServerPlayer candidate : level.players()) {
            if (candidate.isSpectator() || !candidate.isAlive()) continue;
            double distance = self.distanceToSqr(candidate);
            if (distance < closest && self.hasLineOfSight(candidate)) { player = candidate; closest = distance; }
        }
        double localRadius = Math.min(radius, 12);
        for (Entity entity : level.getEntities(self, self.getBoundingBox().inflate(localRadius), Entity::isAlive)) {
            if (entity instanceof Villager other && villagers.size() < 24 && self.hasLineOfSight(other)) villagers.add(other);
            else if (entity instanceof LivingEntity living && entity instanceof Enemy && self.distanceToSqr(entity) < 64 &&
                (danger == null || self.distanceToSqr(entity) < self.distanceToSqr(danger)) && self.hasLineOfSight(entity)) danger = living;
            else if (entity instanceof ItemEntity dropped && (item == null || self.distanceToSqr(entity) < self.distanceToSqr(item)) && self.hasLineOfSight(entity)) item = dropped;
            else if (entity instanceof LivingEntity && !(entity instanceof Villager) && !(entity instanceof ServerPlayer) &&
                curiosity == null && self.hasLineOfSight(entity)) curiosity = entity;
        }
        villagers.sort(java.util.Comparator.comparingDouble(self::distanceToSqr));
    }

    Villager adult() { return villagers.stream().filter(v -> !v.isBaby() && !v.isSleeping()).findFirst().orElse(null); }
    Villager child() { return villagers.stream().filter(Villager::isBaby).findFirst().orElse(null); }
}
