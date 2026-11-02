package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.VillageEvents;
import com.buildwithoutreason.villagersalive.config.Feature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Shadow @Final protected ServerPlayer player;
    @Unique private boolean villagersalive$placingBlock;

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void villagersalive$mine(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        if (callback.getReturnValueZ()) villagersalive$build(pos);
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void villagersalive$place(ServerPlayer actor, Level level, ItemStack stack, InteractionHand hand,
        BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        if (villagersalive$placingBlock && callback.getReturnValue().consumesAction()) villagersalive$build(hit.getBlockPos());
        villagersalive$placingBlock = false;
    }

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void villagersalive$beforePlace(ServerPlayer actor, Level level, ItemStack stack, InteractionHand hand,
        BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        villagersalive$placingBlock = stack.getItem() instanceof BlockItem;
    }

    @Unique
    private void villagersalive$build(BlockPos pos) {
        if (VillagersAlive.config().allows(Feature.BUILD_REACTIONS)) {
            VillageEvents.emit((ServerLevel) player.level(), VillageEvents.Kind.BUILD, Vec3.atCenterOf(pos), player.getUUID());
        }
    }
}
