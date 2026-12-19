package org.polyfrost.waveycapes.mixin;

import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.world.entity.player.Player;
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
    private CapeSimulation legacy_waveycapes$simulation;

    @Override
    public CapeSimulation legacy_waveycapes$getSimulation() {
        return this.legacy_waveycapes$simulation;
    }

    @Override
    public void legacy_waveycapes$setSimulation(CapeSimulation simulation) {
        this.legacy_waveycapes$simulation = simulation;
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
    private void legacy_waveycapes$tickCape(CallbackInfo ci) {
        if ((Object) this instanceof ClientPlayerEntity player) {
            CapePhysics.tick(player);
        }
    }
}
