package org.polyfrost.waveycapes.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.polyfrost.waveycapes.CapeHolder;
import org.polyfrost.waveycapes.CapePhysics;
import org.polyfrost.waveycapes.sim.CapeSimulation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin implements CapeHolder {
    @Unique
    private @Nullable CapeSimulation legacy_waveycapes$simulation;

    @Override
    public @Nullable CapeSimulation legacy_waveycapes$getSimulation() {
        return this.legacy_waveycapes$simulation;
    }

    @Override
    public void legacy_waveycapes$setSimulation(@Nullable CapeSimulation simulation) {
        this.legacy_waveycapes$simulation = simulation;
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void legacy_waveycapes$tickCape(CallbackInfo ci) {
        if ((Object) this instanceof AbstractClientPlayer player) {
            CapePhysics.tick(player);
        }
    }
}
