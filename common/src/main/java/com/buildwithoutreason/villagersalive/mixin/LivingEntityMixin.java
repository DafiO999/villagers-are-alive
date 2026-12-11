package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.ReactionHooks;
import com.buildwithoutreason.villagersalive.behavior.VillageEvents;
import com.buildwithoutreason.villagersalive.config.Feature;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    //#if MC >= 1.21.2
    //$ @Inject(method = "hurtServer", at = @At("RETURN"))
    //$ private void villagersalive$hurt(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
    //#else
    @Inject(method = "hurt", at = @At("RETURN"))
    private void villagersalive$hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> callback) {
    //#endif
        if (amount > 0 && callback.getReturnValueZ()) ReactionHooks.hurt((LivingEntity) (Object) this, source);
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void villagersalive$jump(CallbackInfo callback) {
        if ((Object) this instanceof ServerPlayer player && VillagersAlive.config().enabled &&
            (VillagersAlive.config().allows(Feature.BABY_IMITATION) || VillagersAlive.config().allows(Feature.JUMP_REACTIONS))) {
            VillageEvents.emit((ServerLevel) player.level(), VillageEvents.Kind.PLAYER_JUMP, player.position(), player.getUUID());
        }
    }
}
