package org.polyfrost.waveycapes

enum class WindMode(private val label: String) {
    NONE("No Wind"),
    WAVES("Waves");

    override fun toString() = label
}
