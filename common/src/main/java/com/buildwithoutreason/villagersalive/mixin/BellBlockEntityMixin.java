package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.behavior.VillageEvents;
import com.buildwithoutreason.villagersalive.config.Feature;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BellBlockEntity.class)
public abstract class BellBlockEntityMixin {
    @Inject(method = "onHit", at = @At("TAIL"))
    private void villagersalive$bell(Direction direction, CallbackInfo callback) {
        BellBlockEntity bell = (BellBlockEntity) (Object) this;
        if (bell.getLevel() instanceof ServerLevel level && VillagersAlive.config().allows(Feature.BELL_REACTIONS)) {
            VillageEvents.emit(level, VillageEvents.Kind.BELL, Vec3.atCenterOf(bell.getBlockPos()), null);
        }
    }
}
