package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.behavior.BehaviorEngine;
import com.buildwithoutreason.villagersalive.behavior.ReactionHooks;
import com.buildwithoutreason.villagersalive.data.AliveVillager;
import com.buildwithoutreason.villagersalive.data.VillagerState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.ReputationEventType;
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import net.minecraft.world.entity.player.Player;
//#if MC >= 1.21.6
//$ import net.minecraft.world.level.storage.ValueInput;
//$ import net.minecraft.world.level.storage.ValueOutput;
//#endif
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

    //#if MC >= 1.21.6
    //$ @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    //$ private void villagersalive$save(ValueOutput output, CallbackInfo callback) {
    //$     output.store(VillagerState.KEY, CompoundTag.CODEC, villagersalive$state.write());
    //$ }
    //$
    //$ @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    //$ private void villagersalive$load(ValueInput input, CallbackInfo callback) {
    //$     villagersalive$state.read(input.read(VillagerState.KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new));
    //$ }
    //#else
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void villagersalive$save(CompoundTag tag, CallbackInfo callback) { villagersalive$state.save(tag); }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void villagersalive$load(CompoundTag tag, CallbackInfo callback) { villagersalive$state.load(tag); }
    //#endif

    @Inject(method = "die", at = @At("HEAD"))
    private void villagersalive$die(DamageSource source, CallbackInfo callback) {
        ReactionHooks.died((Villager) (Object) this);
    }

    @Inject(method = "onReputationEventFrom", at = @At("HEAD"))
    private void villagersalive$reputation(ReputationEventType type, Entity target, CallbackInfo callback) {
        if (type == ReputationEventType.ZOMBIE_VILLAGER_CURED) ReactionHooks.cured((Villager) (Object) this, target);
    }

    @Inject(method = "mobInteract", at = @At("HEAD"))
    private void villagersalive$interact(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback) {
        ReactionHooks.interact((Villager) (Object) this, player);
    }
}
