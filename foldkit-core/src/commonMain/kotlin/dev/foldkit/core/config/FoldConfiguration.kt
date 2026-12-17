package dev.foldkit.core.config

import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.foldDp

/**
 * Dual adaptive operation mode.
 */
enum class AdaptiveMode {
    /** Uses FoldKit's opinionated, Material-aligned adaptive defaults out of the box. */
    DEFAULT,

    /** Applies explicit developer overrides while still inheriting unspecified defaults. */
    CUSTOM,
}

/**
 * Defines how FoldKit handles foldable state on devices or OS versions where
 * folding posture signals are unsupported or unavailable.
 */
enum class FallbackPolicy {
    /** Report honest UNKNOWN posture and UNSUPPORTED/UNAVAILABLE capabilities while running the window engine. */
    GRACEFUL_DEGRADE,

    /** Assume a FLAT posture on non-foldable devices without fabricating hinge features. */
    ASSUME_FLAT_STANDARD,
}

/**
 * Width and height breakpoints used to classify [dev.foldkit.core.model.WindowSizeClass].
 *
 * Classification rule:
 * - `< compactMax` -> `COMPACT`
 * - `>= compactMax && < mediumMax` -> `MEDIUM`
 * - `>= mediumMax` -> `EXPANDED`
 */
data class WindowBreakpoints(
    val compactMaxWidth: FoldDp = DEFAULT_COMPACT_MAX_WIDTH,
    val mediumMaxWidth: FoldDp = DEFAULT_MEDIUM_MAX_WIDTH,
    val compactMaxHeight: FoldDp = DEFAULT_COMPACT_MAX_HEIGHT,
    val mediumMaxHeight: FoldDp = DEFAULT_MEDIUM_MAX_HEIGHT,
) {
    init {
        require(compactMaxWidth.isSpecified && compactMaxWidth.value > 0f) {
            "compactMaxWidth must be a finite value > 0dp, was $compactMaxWidth"
        }
        require(mediumMaxWidth.isSpecified && mediumMaxWidth > compactMaxWidth) {
            "mediumMaxWidth ($mediumMaxWidth) must be strictly greater than compactMaxWidth ($compactMaxWidth)"
        }
        require(compactMaxHeight.isSpecified && compactMaxHeight.value > 0f) {
            "compactMaxHeight must be a finite value > 0dp, was $compactMaxHeight"
        }
        require(mediumMaxHeight.isSpecified && mediumMaxHeight > compactMaxHeight) {
            "mediumMaxHeight ($mediumMaxHeight) must be strictly greater than compactMaxHeight ($compactMaxHeight)"
        }
    }

    companion object {
        val DEFAULT_COMPACT_MAX_WIDTH: FoldDp = 600.foldDp
        val DEFAULT_MEDIUM_MAX_WIDTH: FoldDp = 840.foldDp
        val DEFAULT_COMPACT_MAX_HEIGHT: FoldDp = 480.foldDp
        val DEFAULT_MEDIUM_MAX_HEIGHT: FoldDp = 900.foldDp

        val DEFAULT: WindowBreakpoints = WindowBreakpoints()
    }
}

/**
 * Window engine configuration.
 */
data class WindowConfig(
    val breakpoints: WindowBreakpoints = WindowBreakpoints.DEFAULT,
    val enableResponsiveUpdates: Boolean = true,
    val squareAspectTolerance: Float = DEFAULT_SQUARE_ASPECT_TOLERANCE,
) {
    init {
        require(!squareAspectTolerance.isNaN() && squareAspectTolerance >= 0f && squareAspectTolerance < 0.5f) {
            "squareAspectTolerance must be in [0.0, 0.5), was $squareAspectTolerance"
        }
    }

    companion object {
        const val DEFAULT_SQUARE_ASPECT_TOLERANCE: Float = 0.05f
        val DEFAULT: WindowConfig = WindowConfig()
    }
}

/**
 * Foldable posture and hinge observation configuration.
 */
data class FoldingConfig(
    val observePosture: Boolean = true,
    val observeHinge: Boolean = true,
    val observeHingeAngle: Boolean = true,
    val respectSeparatingFeature: Boolean = true,
    val foldedMaxAngleDegrees: Float = DEFAULT_FOLDED_MAX_ANGLE_DEGREES,
    val flatMinAngleDegrees: Float = DEFAULT_FLAT_MIN_ANGLE_DEGREES,
) {
    init {
        require(!foldedMaxAngleDegrees.isNaN() && foldedMaxAngleDegrees in 0f..90f) {
            "foldedMaxAngleDegrees must be in [0, 90], was $foldedMaxAngleDegrees"
        }
        require(!flatMinAngleDegrees.isNaN() && flatMinAngleDegrees > foldedMaxAngleDegrees && flatMinAngleDegrees <= 180f) {
            "flatMinAngleDegrees ($flatMinAngleDegrees) must be in ($foldedMaxAngleDegrees, 180]"
        }
    }

    companion object {
        const val DEFAULT_FOLDED_MAX_ANGLE_DEGREES: Float = 20f
        const val DEFAULT_FLAT_MIN_ANGLE_DEGREES: Float = 165f
        val DEFAULT: FoldingConfig = FoldingConfig()
    }
}

/**
 * Resolved, validated, immutable configuration active for a [dev.foldkit.core.FoldKitController].
 */
data class FoldConfiguration(
    val mode: AdaptiveMode = AdaptiveMode.DEFAULT,
    val window: WindowConfig = WindowConfig.DEFAULT,
    val folding: FoldingConfig = FoldingConfig.DEFAULT,
    val fallbackPolicy: FallbackPolicy = FallbackPolicy.GRACEFUL_DEGRADE,
) {
    companion object {
        val DEFAULT: FoldConfiguration = FoldConfiguration()
    }
}
