package dev.foldkit.core.config

import dev.foldkit.core.model.FoldDp

@DslMarker
annotation class FoldKitDsl

/**
 * Partial, nullable overrides captured from the developer DSL so unspecified fields
 * transparently inherit FoldKit defaults.
 */
data class FoldConfigurationOverrides(
    val mode: AdaptiveMode? = null,
    val fallbackPolicy: FallbackPolicy? = null,
    val compactMaxWidth: FoldDp? = null,
    val mediumMaxWidth: FoldDp? = null,
    val compactMaxHeight: FoldDp? = null,
    val mediumMaxHeight: FoldDp? = null,
    val enableResponsiveUpdates: Boolean? = null,
    val squareAspectTolerance: Float? = null,
    val observePosture: Boolean? = null,
    val observeHinge: Boolean? = null,
    val observeHingeAngle: Boolean? = null,
    val respectSeparatingFeature: Boolean? = null,
    val foldedMaxAngleDegrees: Float? = null,
    val flatMinAngleDegrees: Float? = null,
) {
    val hasExplicitCustomizations: Boolean
        get() = fallbackPolicy != null ||
            compactMaxWidth != null ||
            mediumMaxWidth != null ||
            compactMaxHeight != null ||
            mediumMaxHeight != null ||
            enableResponsiveUpdates != null ||
            squareAspectTolerance != null ||
            observePosture != null ||
            observeHinge != null ||
            observeHingeAngle != null ||
            respectSeparatingFeature != null ||
            foldedMaxAngleDegrees != null ||
            flatMinAngleDegrees != null
}

@FoldKitDsl
class WindowConfigBuilder {
    var compactMaxWidth: FoldDp? = null
    var mediumMaxWidth: FoldDp? = null
    var compactMaxHeight: FoldDp? = null
    var mediumMaxHeight: FoldDp? = null
    var enableResponsiveUpdates: Boolean? = null
    var squareAspectTolerance: Float? = null

    /** DSL-scoped dp literal avoiding conflict with Compose `androidx.compose.ui.unit.dp`. */
    val Int.dp: FoldDp get() = FoldDp(this.toFloat())
    val Float.dp: FoldDp get() = FoldDp(this)
    val Double.dp: FoldDp get() = FoldDp(this.toFloat())
}

@FoldKitDsl
class FoldingConfigBuilder {
    var observePosture: Boolean? = null
    var observeHinge: Boolean? = null
    var observeHingeAngle: Boolean? = null
    var respectSeparatingFeature: Boolean? = null
    var foldedMaxAngleDegrees: Float? = null
    var flatMinAngleDegrees: Float? = null
}

@FoldKitDsl
class FoldConfigurationBuilder {
    var mode: AdaptiveMode? = null
    var fallbackPolicy: FallbackPolicy? = null

    private val windowBuilder = WindowConfigBuilder()
    private val foldingBuilder = FoldingConfigBuilder()

    /** DSL-scoped dp literal avoiding conflict with Compose `androidx.compose.ui.unit.dp`. */
    val Int.dp: FoldDp get() = FoldDp(this.toFloat())
    val Float.dp: FoldDp get() = FoldDp(this)
    val Double.dp: FoldDp get() = FoldDp(this.toFloat())

    fun window(block: WindowConfigBuilder.() -> Unit) {
        windowBuilder.apply(block)
    }

    fun folding(block: FoldingConfigBuilder.() -> Unit) {
        foldingBuilder.apply(block)
    }

    fun buildOverrides(): FoldConfigurationOverrides = FoldConfigurationOverrides(
        mode = mode,
        fallbackPolicy = fallbackPolicy,
        compactMaxWidth = windowBuilder.compactMaxWidth,
        mediumMaxWidth = windowBuilder.mediumMaxWidth,
        compactMaxHeight = windowBuilder.compactMaxHeight,
        mediumMaxHeight = windowBuilder.mediumMaxHeight,
        enableResponsiveUpdates = windowBuilder.enableResponsiveUpdates,
        squareAspectTolerance = windowBuilder.squareAspectTolerance,
        observePosture = foldingBuilder.observePosture,
        observeHinge = foldingBuilder.observeHinge,
        observeHingeAngle = foldingBuilder.observeHingeAngle,
        respectSeparatingFeature = foldingBuilder.respectSeparatingFeature,
        foldedMaxAngleDegrees = foldingBuilder.foldedMaxAngleDegrees,
        flatMinAngleDegrees = foldingBuilder.flatMinAngleDegrees,
    )
}
