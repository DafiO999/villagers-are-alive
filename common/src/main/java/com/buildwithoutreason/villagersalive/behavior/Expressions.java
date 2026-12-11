package com.buildwithoutreason.villagersalive.behavior;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.compat.Compat;
import com.buildwithoutreason.villagersalive.config.Feature;
import com.buildwithoutreason.villagersalive.data.Personality;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif

/** Vanilla particles and villager sounds only: no text, labels, assets or client code. */
public final class Expressions {
    private Expressions() {}

    /** A short burst above the head that hints at the personality, shown to players crouching and looking. */
    public static void hint(Villager v, Personality personality) {
        if (!VillagersAlive.config().allows(Feature.PERSONALITY_HINTS)) return;
        burst(v, hintParticle(personality), 6, 0.35);
    }

    public static ParticleOptions hintParticle(Personality personality) {
        return switch (personality) {
            case FRIENDLY -> ParticleTypes.HEART;
            case GRUMPY -> ParticleTypes.ANGRY_VILLAGER;
            case CURIOUS -> ParticleTypes.ENCHANT;
            case TIMID -> ParticleTypes.SPLASH;
            case PLAYFUL -> ParticleTypes.NOTE;
            case SERIOUS -> ParticleTypes.ELECTRIC_SPARK;
            case SOCIAL -> ParticleTypes.HAPPY_VILLAGER;
            case LONELY -> ParticleTypes.FALLING_WATER;
        };
    }

    static void disapprove(Villager v) {
        sound(v, SoundEvents.VILLAGER_NO, 0.5f);
        particles(v, ParticleTypes.ANGRY_VILLAGER, 1);
    }

    static void happy(Villager v) { particles(v, ParticleTypes.HAPPY_VILLAGER, 3); }
    static void affection(Villager v) { particles(v, ParticleTypes.HEART, 2); }
    static void startled(Villager v) { particles(v, ParticleTypes.SPLASH, 4); }
    static void chatter(Villager v) { sound(v, SoundEvents.VILLAGER_AMBIENT, 0.4f); }
    static void agree(Villager v) { sound(v, SoundEvents.VILLAGER_YES, 0.5f); }

    /** Falling drops, the same as the lonely personality hint, with no sound. */
    static void grieve(Villager v) { particles(v, ParticleTypes.FALLING_WATER, 3); }

    static void celebrate(Villager v) {
        particles(v, ParticleTypes.HEART, 2);
        sound(v, SoundEvents.VILLAGER_CELEBRATE, 0.6f);
    }

    static void cheer(Villager v) {
        particles(v, ParticleTypes.NOTE, 2);
        sound(v, SoundEvents.VILLAGER_CELEBRATE, 0.5f);
    }

    static void particles(Villager v, ParticleOptions type, int count) {
        if (VillagersAlive.config().allows(Feature.PARTICLES)) burst(v, type, count, 0.25);
    }

    private static void burst(Villager v, ParticleOptions type, int count, double spread) {
        if (!(v.level() instanceof ServerLevel level)) return;
        Compat.particles(level, type, v.getX(), v.getY() + v.getBbHeight() + 0.35, v.getZ(), count, spread, 0.15, spread, 0.02);
    }

    static void sound(Villager v, SoundEvent sound, float volume) {
        if (!VillagersAlive.config().allows(Feature.SOUNDS) || v.isSilent()) return;
        float pitch = (v.isBaby() ? 1.5f : 1.0f) + (v.getRandom().nextFloat() - v.getRandom().nextFloat()) * 0.2f;
        v.playSound(sound, volume, pitch);
    }
}
