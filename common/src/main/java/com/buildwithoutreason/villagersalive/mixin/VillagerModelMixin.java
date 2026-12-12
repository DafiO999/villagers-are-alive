package com.buildwithoutreason.villagersalive.mixin;

import com.buildwithoutreason.villagersalive.VillagersAlive;
import com.buildwithoutreason.villagersalive.config.Feature;
//#if MC >= 1.21.11
//$ import net.minecraft.client.model.npc.VillagerModel;
//#else
import net.minecraft.client.model.VillagerModel;
//#endif
import net.minecraft.client.model.geom.ModelPart;
//#if MC >= 1.21.2
//$ import net.minecraft.client.model.Model;
//$ import net.minecraft.client.renderer.entity.state.VillagerRenderState;
//#else
import net.minecraft.world.entity.Entity;
//#endif
//#if MC >= 1.21.11
//$ import net.minecraft.world.entity.npc.villager.Villager;
//#else
import net.minecraft.world.entity.npc.Villager;
//#endif
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Optional visual only: reads the vanilla crouching flag sent by the server. */
@Mixin(VillagerModel.class)
public abstract class VillagerModelMixin {
    @Shadow @Final private ModelPart head;
    //#if MC >= 1.21.2
    //$ // Since 1.21.2 the model resets every part at the start of setupAnim, so only the pose is added here.
    //$ @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)V", at = @At("TAIL"))
    //$ private void villagersalive$sneak(VillagerRenderState state, CallbackInfo callback) {
    //$     if (!state.isBaby || !state.isDiscrete || !VillagersAlive.config().allows(Feature.SNEAK_ANIMATION)) return;
    //$     ModelPart root = ((Model) (Object) this).root();
    //$     root.y += 2;
    //$     root.getChild("body").xRot += 0.12f;
    //$     head.xRot += 0.25f;
    //$ }
    //#else
    @Shadow @Final private ModelPart root;
    @Unique private boolean villagersalive$applied;
    @Unique private float villagersalive$rootY;
    @Unique private float villagersalive$bodyRotation;

    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void villagersalive$resetPose(Entity entity, float limbSwing, float limbAmount, float age,
        float headYaw, float headPitch, CallbackInfo callback) {
        if (villagersalive$applied) {
            root.y = villagersalive$rootY;
            root.getChild("body").xRot = villagersalive$bodyRotation;
            villagersalive$applied = false;
        }
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void villagersalive$sneak(Entity entity, float limbSwing, float limbAmount, float age,
        float headYaw, float headPitch, CallbackInfo callback) {
        boolean crouching = entity instanceof Villager villager && villager.isBaby() && entity.isShiftKeyDown()
            && VillagersAlive.config().allows(Feature.SNEAK_ANIMATION);
        if (!crouching) return;
        ModelPart body = root.getChild("body");
        villagersalive$rootY = root.y;
        villagersalive$bodyRotation = body.xRot;
        root.y += 2;
        body.xRot += 0.12f;
        head.xRot += 0.25f;
        villagersalive$applied = true;
    }
    //#endif
}
