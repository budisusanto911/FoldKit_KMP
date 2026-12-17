package dev.foldkit.core.model

import kotlin.jvm.JvmInline

/**
 * Density-independent unit shared across platforms (Android dp / iOS points).
 *
 * Kept UI-framework agnostic inside `foldkit-core` so the core engine has zero
 * dependency on Jetpack Compose or Compose Multiplatform.
 */
@JvmInline
value class FoldDp(val value: Float) : Comparable<FoldDp> {

    val isSpecified: Boolean
        get() = !value.isNaN()

    operator fun plus(other: FoldDp): FoldDp = FoldDp(value + other.value)

    operator fun minus(other: FoldDp): FoldDp = FoldDp(value - other.value)

    operator fun times(factor: Float): FoldDp = FoldDp(value * factor)

    operator fun times(factor: Int): FoldDp = FoldDp(value * factor)

    operator fun div(divisor: Float): FoldDp = FoldDp(value / divisor)

    operator fun div(divisor: Int): FoldDp = FoldDp(value / divisor)

    operator fun unaryMinus(): FoldDp = FoldDp(-value)

    fun coerceAtLeast(minimumValue: FoldDp): FoldDp =
        if (value < minimumValue.value) minimumValue else this

    fun coerceAtMost(maximumValue: FoldDp): FoldDp =
        if (value > maximumValue.value) maximumValue else this

    fun coerceIn(minimumValue: FoldDp, maximumValue: FoldDp): FoldDp {
        require(minimumValue <= maximumValue) {
            "Cannot coerce value to an empty range: maximum $maximumValue is less than minimum $minimumValue."
        }
        return when {
            value < minimumValue.value -> minimumValue
            value > maximumValue.value -> maximumValue
            else -> this
        }
    }

    override fun compareTo(other: FoldDp): Int = value.compareTo(other.value)

    override fun toString(): String = if (isSpecified) "${value}dp" else "FoldDp.Unspecified"

    companion object {
        val ZERO: FoldDp = FoldDp(0f)
        val UNSPECIFIED: FoldDp = FoldDp(Float.NaN)
    }
}

val Int.foldDp: FoldDp
    get() = FoldDp(this.toFloat())

val Float.foldDp: FoldDp
    get() = FoldDp(this)

val Double.foldDp: FoldDp
    get() = FoldDp(this.toFloat())
