package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.behavior.BehaviorEngine;
import com.buildwithoutreason.villagersalive.behavior.ReactionHooks;
import com.buildwithoutreason.villagersalive.data.AliveVillager;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Villager.class)
public abstract class VillagerMixin implements AliveVillager {
    @Unique private final VillagerState villagersalive$state = new VillagerState();

    @Override
    public VillagerState villagersalive$state() { return villagersalive$state; }

    @Inject(method = "tick", at = @At("TAIL"))
    private void villagersalive$tick(CallbackInfo callback) {
        BehaviorEngine.tick((Villager) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void villagersalive$save(CompoundTag tag, CallbackInfo callback) { villagersalive$state.save(tag); }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void villagersalive$load(CompoundTag tag, CallbackInfo callback) { villagersalive$state.load(tag); }

    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void villagersalive$interact(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback) {
        ReactionHooks.interact((Villager) (Object) this, player);
    }
}
