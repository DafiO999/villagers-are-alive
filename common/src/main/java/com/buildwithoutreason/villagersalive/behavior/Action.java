package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.config.Feature;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** A short overlay. Navigation remains vanilla and any replacement vanilla path wins. */
public final class Action {
    public enum Kind { LOOK, MIMIC_LOOK, APPROACH, FOLLOW, RETREAT, PLAY, JUMP, SNEAK, LEARN, SOCIAL, SUPERVISE, WANDER }
    public final Kind kind;
    public final long until;
    private final Entity target;
    private final Vec3 point;
    private final Feature feature;
    private Path ownedPath;
    private long nextMove;
    private long nextJump;
    private boolean crouching;

    public Action(Kind kind, Entity target, Vec3 point, long until, Feature feature) {
        this.kind = kind;
        this.target = target;
        this.point = point;
        this.until = until;
        this.feature = feature;
    }

    public boolean tick(Villager villager, ServerLevel level, long now) {
        if (now >= until || !VillagersAlive.config().allows(feature) ||
            (target != null && (!target.isAlive() || target.level() != level || villager.distanceToSqr(target) > 24 * 24))) return false;
        if (ownedPath != null && !villager.getNavigation().isDone() && villager.getNavigation().getPath() != ownedPath) return false;
        // A vanilla behavior acquiring a walk target takes priority, even before its path is computed.
        if (villager.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) return false;
        Vec3 destination = target == null ? point : target.position();
        if (destination == null) return false;
        if (kind == Kind.MIMIC_LOOK && target != null) {
            Vec3 gaze = target.getEyePosition().add(target.getViewVector(1).scale(4));
            villager.getLookControl().setLookAt(gaze.x, gaze.y, gaze.z, 30, 30);
        } else if (target != null) villager.getLookControl().setLookAt(target, 30, 30);
        else villager.getLookControl().setLookAt(destination.x, destination.y + 0.8, destination.z, 30, 30);

        if (kind == Kind.SNEAK) {
            crouching = true;
            villager.setShiftKeyDown(true);
            villager.setPose(Pose.CROUCHING);
        }
        if ((kind == Kind.JUMP || kind == Kind.PLAY) && now >= nextJump && villager.onGround() && !villager.isInWater()) {
            villager.getJumpControl().jump();
            nextJump = now + 30 + villager.getRandom().nextInt(30);
        }
        if (moves() && now >= nextMove) {
            if (kind == Kind.PLAY && target != null) {
                double angle = villager.getRandom().nextDouble() * Math.PI * 2;
                destination = destination.add(Math.cos(angle) * 3, 0, Math.sin(angle) * 3);
            }
            double separation = kind == Kind.PLAY ? 2.5 : kind == Kind.FOLLOW ? 3.0 : 2.2;
            if (villager.position().distanceToSqr(destination) > separation * separation) {
                double speed = kind == Kind.RETREAT ? 0.85 : kind == Kind.PLAY ? 0.65 : 0.45;
                if (villager.getNavigation().moveTo(destination.x, destination.y, destination.z, speed)) {
                    ownedPath = villager.getNavigation().getPath();
                } else return false;
            } else if (ownedPath != null && villager.getNavigation().getPath() == ownedPath) {
                villager.getNavigation().stop();
                ownedPath = null;
            }
            nextMove = now + 20;
        }
        if (kind == Kind.LEARN && now >= nextJump && target instanceof Villager adult) {
            // A brief work-like observation gesture; never changes profession or accesses workstations.
            villager.getLookControl().setLookAt(adult.getX(), adult.getY() + 0.4, adult.getZ());
            adult.getBrain().getMemory(MemoryModuleType.JOB_SITE).filter(site -> site.dimension().equals(level.dimension()))
                .filter(site -> site.pos().distSqr(villager.blockPosition()) < 144)
                .ifPresent(site -> villager.getLookControl().setLookAt(site.pos().getX() + 0.5, site.pos().getY() + 0.5, site.pos().getZ() + 0.5));
            if (adult.getVillagerData().getProfession() != net.minecraft.world.entity.npc.VillagerProfession.NONE) {
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, villager.getX(), villager.getY() + 1, villager.getZ(), 1, 0.1, 0.1, 0.1, 0);
            }
            nextJump = now + 80;
        }
        return true;
    }

    private boolean moves() {
        return switch (kind) {
            case APPROACH, FOLLOW, RETREAT, PLAY, SOCIAL, WANDER -> true;
            default -> false;
        };
    }

    public void stop(Villager villager) {
        if (ownedPath != null && villager.getNavigation().getPath() == ownedPath) villager.getNavigation().stop();
        if (crouching) {
            villager.setShiftKeyDown(false);
            if (villager.getPose() == Pose.CROUCHING) villager.setPose(Pose.STANDING);
        }
    }
}
