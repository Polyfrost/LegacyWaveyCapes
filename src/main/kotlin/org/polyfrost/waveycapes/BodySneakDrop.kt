package org.polyfrost.waveycapes

/**
 * Injected into `HumanoidModel`, whose mixin implements the method.
 */
interface BodySneakDrop {
    fun `legacy_waveycapes$isBodyDropped`(): Boolean = throw UnsupportedOperationException()
}
