package org.polyfrost.waveycapes

import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.resources.ResourceLocation

internal val AbstractClientPlayer.capeTexture: ResourceLocation?
    get() = if (hasInfo()) capeTextureLocation else null
