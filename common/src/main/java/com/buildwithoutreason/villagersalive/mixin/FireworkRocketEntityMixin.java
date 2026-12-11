package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.behavior.ReactionHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Publishes visible firework bursts. Rockets without stars, such as elytra boosts, are ignored. */
@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {
    @Shadow private boolean hasExplosion() { throw new AssertionError(); }

    // explode() gained a ServerLevel parameter in 1.21.2; the handler omits the arguments so it matches both.
    @Inject(method = "explode", at = @At("HEAD"))
    private void villagersalive$explode(CallbackInfo callback) {
        Entity rocket = (Entity) (Object) this;
        if (rocket.level() instanceof ServerLevel level && hasExplosion()) ReactionHooks.firework(level, rocket.position());
    }
}
