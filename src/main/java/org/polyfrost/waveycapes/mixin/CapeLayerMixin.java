package org.polyfrost.waveycapes.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.layer.CapeLayer;
import org.polyfrost.waveycapes.CapeRenderer;
import org.polyfrost.waveycapes.CapeToggle;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
    @WrapMethod(method = "render(Lnet/minecraft/client/entity/living/player/ClientPlayerEntity;FFFFFFF)V")
    private void legacy_waveycapes$inline$renderCape(
            ClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
            float animationProgress, float headYaw, float headPitch, float scale, Operation<Void> original
    ) {
        if (CapeToggle.isEnabled()) {
            CapeRenderer.render(player, tickDelta);
        } else {
            original.call(player, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch, scale);
        }
    }
}
