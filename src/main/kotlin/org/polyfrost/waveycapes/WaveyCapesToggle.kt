package org.polyfrost.waveycapes

import org.polyfrost.oneconfig.api.toggle.v1.ModToggle
import org.polyfrost.oneconfig.api.ui.v1.ModToggles

class WaveyCapesToggle : ModToggle by ModToggles.handle(CapeToggle.SHARED_KEY)
