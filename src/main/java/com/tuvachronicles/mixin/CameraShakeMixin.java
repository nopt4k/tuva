package com.tuvachronicles.mixin;

import com.tuvachronicles.client.ClientAtmosphereState;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraShakeMixin {
    @Shadow private float yaw;
    @Shadow private float pitch;

    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void tuvachronicles$applyCameraShake(BlockView area, Entity focusedEntity,
                                                 boolean thirdPerson, boolean inverseView,
                                                 float tickDelta, CallbackInfo ci) {
        if (ClientAtmosphereState.shakeTicks > 0 && ClientAtmosphereState.shakeIntensity > 0.01f) {
            this.setRotation(this.yaw + ClientAtmosphereState.getShakeYaw(),
                    this.pitch + ClientAtmosphereState.getShakePitch());
        }
    }
}
