package org.polyfrost.waveycapes.config

import java.util.function.Predicate

class RangeValidator(val min: Int, val max: Int) : Predicate<Int> {
    override fun test(value: Int) = value in min..max
}
