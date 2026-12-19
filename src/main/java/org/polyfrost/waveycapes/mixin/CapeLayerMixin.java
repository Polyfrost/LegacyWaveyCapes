package org.polyfrost.waveycapes.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.entity.layer.CapeLayer;
import org.polyfrost.waveycapes.CapeRenderer;
import org.polyfrost.waveycapes.CapeToggle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    @Shadow
    @Final
    private PlayerRenderer parent;

    @WrapMethod(method = "render(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFFFFFF)V")
    private void legacy_waveycapes$inline$renderCape(
            ClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
            float animationProgress, float headYaw, float headPitch, float scale, Operation<Void> original
    ) {
        if (CapeToggle.isEnabled()) {
            CapeRenderer.render(player, tickDelta, this.parent.getModel().legacy_waveycapes$isBodyDropped());
        } else {
            original.call(player, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch, scale);
        }
    }
}
