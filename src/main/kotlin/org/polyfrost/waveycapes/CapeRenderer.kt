package org.polyfrost.waveycapes

import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.entity.living.player.ClientPlayerEntity
import net.minecraft.client.render.model.PlayerModelPart
import org.polyfrost.waveycapes.config.WaveyCapesConfig
import org.polyfrost.waveycapes.render.CapeMesh
import org.polyfrost.waveycapes.render.CapePoses

object CapeRenderer {
    private val poses = CapePoses()
    private val mesh = CapeMesh()

    @JvmStatic
    fun render(player: ClientPlayerEntity, delta: Float, bodyDropped: Boolean) {
        if (player.isInvisible || !player.isModelPartVisible(PlayerModelPart.CAPE)) return
        val cape = player.capeTexture ?: return

        poses.build(player, player.capeSimulation, delta, bodyDropped)

        GlStateManager.color4f(1f, 1f, 1f, 1f)
        Minecraft.getInstance().textureManager.bind(cape)
        mesh.draw(poses.poses, WaveyCapesConfig.capeStyle.get() == CapeStyle.SMOOTH)
    }
}
