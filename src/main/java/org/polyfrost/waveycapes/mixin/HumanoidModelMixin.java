package org.polyfrost.waveycapes.mixin;

import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.world.entity.Entity;
import org.polyfrost.waveycapes.BodySneakDrop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin implements BodySneakDrop {
    @Unique
    private boolean legacy_waveycapes$bodyDropped;

    @Override
    public boolean legacy_waveycapes$isBodyDropped() {
        return this.legacy_waveycapes$bodyDropped;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void legacy_waveycapes$resetBodyDrop(
            Entity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, float scale,
            CallbackInfo ci
    ) {
        this.legacy_waveycapes$bodyDropped = false;
    }

    @Inject(
            method = "render",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;translatef(FFF)V"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isSneaking()Z"))
    )
    private void legacy_waveycapes$markBodyDrop(
            Entity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, float scale,
            CallbackInfo ci
    ) {
        this.legacy_waveycapes$bodyDropped = true;
    }
}
