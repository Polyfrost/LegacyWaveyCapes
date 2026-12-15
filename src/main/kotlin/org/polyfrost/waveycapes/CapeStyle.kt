package org.polyfrost.waveycapes

enum class CapeStyle(private val label: String) {
    BLOCKY("Blocky"),
    SMOOTH("Smooth");

    override fun toString() = label
}
