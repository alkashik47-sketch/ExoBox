package com.example.examplemod.mixin.client;

import com.example.examplemod.ExoBoxEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void exobox$seatedLegPose(LivingEntity entity, float limbSwing,
                                     float limbSwingAmount, float ageInTicks,
                                     float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof Player) || !(entity.getVehicle() instanceof ExoBoxEntity)) {
            return;
        }

        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;

        // About 60 degrees forward, with parallel legs.
        // Vanilla riding pitch is about -81 degrees.
        float legPitch = -1.2F;
        model.rightLeg.xRot = legPitch;
        model.leftLeg.xRot = legPitch;
        model.rightLeg.yRot = 0.1F;
        model.leftLeg.yRot = -0.1F;
        model.rightLeg.zRot = 0.0F;
        model.leftLeg.zRot = 0.0F;
    }
}
