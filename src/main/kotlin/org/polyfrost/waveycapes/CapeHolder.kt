package org.polyfrost.waveycapes

import org.polyfrost.waveycapes.sim.CapeSimulation

/**
 * Injected into `Player`, whose mixin implements both methods.
 */
interface CapeHolder {
    fun `legacy_waveycapes$getSimulation`(): CapeSimulation? = throw UnsupportedOperationException()

    fun `legacy_waveycapes$setSimulation`(simulation: CapeSimulation?): Unit = throw UnsupportedOperationException()
}

internal var CapeHolder.capeSimulation: CapeSimulation?
    get() = `legacy_waveycapes$getSimulation`()
    set(value) = `legacy_waveycapes$setSimulation`(value)
