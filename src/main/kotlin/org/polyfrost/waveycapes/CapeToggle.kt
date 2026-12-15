package org.polyfrost.waveycapes

import net.fabricmc.loader.api.FabricLoader
import org.polyfrost.oneconfig.api.ui.v1.ModToggles

object CapeToggle {
    const val SHARED_KEY = "waveycapes"

    private val oneConfig = FabricLoader.getInstance().isModLoaded("oneconfig")

    @JvmStatic
    fun isEnabled(): Boolean = !oneConfig || ModToggles.isEnabled(SHARED_KEY)
}
