package org.polyfrost.waveycapes

import net.ornithemc.osl.config.api.ConfigManager
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle
import org.polyfrost.waveycapes.config.WaveyCapesConfig

class WaveyCapesToggle : ModToggle {
    override fun isEnabled(): Boolean = WaveyCapesConfig.enabled.get()

    override fun setEnabled(enabled: Boolean) {
        WaveyCapesConfig.enabled.set(enabled)
        ConfigManager.save(WaveyCapesConfig)
    }
}
