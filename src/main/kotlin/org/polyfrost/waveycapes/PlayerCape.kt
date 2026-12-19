package org.polyfrost.waveycapes

import net.minecraft.client.entity.living.player.ClientPlayerEntity
import net.minecraft.resources.ResourceLocation

internal val ClientPlayerEntity.capeTexture: ResourceLocation?
    get() = if (hasInfo()) capeTextureLocation else null
