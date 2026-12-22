package org.polyfrost.waveycapes.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.entity.layer.CapeLayer;
import org.polyfrost.waveycapes.CapeRenderer;
import org.polyfrost.waveycapes.CapeToggle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    @Shadow
    @Final
    private PlayerRenderer parent;

    @Inject(
            method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFFFFFF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void legacy_waveycapes$renderCape(
            AbstractClientPlayer player, float limbAngle, float limbDistance, float tickDelta,
            float animationProgress, float headYaw, float headPitch, float scale, CallbackInfo ci
    ) {
        if (!CapeToggle.isEnabled()) return;
        ci.cancel();
        CapeRenderer.render(player, tickDelta, this.parent.getModel().legacy_waveycapes$isBodyDropped());
    }
}
