package com.lentera.mixin;

import com.lentera.Dismemberment;
import com.lentera.client.SeveredState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "setModelPose", at = @At("TAIL"))
    private void lentera$hideSeveredParts(AbstractClientPlayerEntity player, CallbackInfo ci) {
        int mask = SeveredState.get(player.getId());
        if (mask == 0) return;

        PlayerEntityModel<AbstractClientPlayerEntity> model = ((PlayerEntityRenderer) (Object) this).getModel();
        if ((mask & Dismemberment.HEAD) != 0) {
            model.head.visible = false;
            model.hat.visible = false;
        }
        if ((mask & Dismemberment.LEFT_ARM) != 0) {
            model.leftArm.visible = false;
            model.leftSleeve.visible = false;
        }
        if ((mask & Dismemberment.RIGHT_ARM) != 0) {
            model.rightArm.visible = false;
            model.rightSleeve.visible = false;
        }
        if ((mask & Dismemberment.LEFT_LEG) != 0) {
            model.leftLeg.visible = false;
            model.leftPants.visible = false;
        }
        if ((mask & Dismemberment.RIGHT_LEG) != 0) {
            model.rightLeg.visible = false;
            model.rightPants.visible = false;
        }
    }
}
