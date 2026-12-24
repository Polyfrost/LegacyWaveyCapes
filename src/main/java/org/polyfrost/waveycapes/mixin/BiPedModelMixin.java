package org.polyfrost.waveycapes.mixin;

import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.Entity;
import org.polyfrost.waveycapes.BodySneakDrop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BiPedModel.class)
public abstract class BiPedModelMixin implements BodySneakDrop {
    @Unique
    private boolean waveyCapes$bodyDropped;

    @Override
    public boolean getBodyDropped() {
        return this.waveyCapes$bodyDropped;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void waveyCapes$resetBodyDrop(
        Entity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, float scale, CallbackInfo ci
    ) {
        this.waveyCapes$bodyDropped = false;
    }

    @Inject(
        method = "render",
        at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;translate(FFF)V"),
        slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isSneaking()Z"))
    )
    private void waveyCapes$markBodyDrop(
        Entity entity, float limbAngle, float limbDistance, float age, float headYaw, float headPitch, float scale, CallbackInfo ci
    ) {
        this.waveyCapes$bodyDropped = true;
    }
}
