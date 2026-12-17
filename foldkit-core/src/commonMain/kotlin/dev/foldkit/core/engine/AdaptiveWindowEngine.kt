package dev.foldkit.core.engine

import dev.foldkit.core.config.WindowBreakpoints
import dev.foldkit.core.config.WindowConfig
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.WindowDimensions
import dev.foldkit.core.model.WindowInsets
import dev.foldkit.core.model.WindowOrientation
import dev.foldkit.core.model.WindowSizeClass
import dev.foldkit.core.spi.RawWindowSignal
import kotlin.math.abs
import kotlin.math.max

/**
 * Pure, deterministic window metrics & responsive breakpoint classifier.
 */
object AdaptiveWindowEngine {

    fun classifySizeClass(
        dimension: FoldDp,
        compactMax: FoldDp,
        mediumMax: FoldDp,
    ): WindowSizeClass {
        if (!dimension.isSpecified || dimension.value < 0f) {
            return WindowSizeClass.COMPACT
        }
        return when {
            dimension < compactMax -> WindowSizeClass.COMPACT
            dimension < mediumMax -> WindowSizeClass.MEDIUM
            else -> WindowSizeClass.EXPANDED
        }
    }

    fun classifyOrientation(
        width: FoldDp,
        height: FoldDp,
        squareAspectTolerance: Float = WindowConfig.DEFAULT_SQUARE_ASPECT_TOLERANCE,
        fallbackOrientation: WindowOrientation? = null,
    ): WindowOrientation {
        val w = width.value
        val h = height.value
        if (!width.isSpecified || !height.isSpecified || w <= 0f || h <= 0f) {
            return fallbackOrientation ?: WindowOrientation.UNKNOWN
        }
        val maxDim = max(w, h)
        val deltaRatio = abs(w - h) / maxDim
        return when {
            deltaRatio <= squareAspectTolerance -> WindowOrientation.SQUARE
            w > h -> WindowOrientation.LANDSCAPE
            else -> WindowOrientation.PORTRAIT
        }
    }

    fun computeWindowState(
        signal: RawWindowSignal?,
        config: WindowConfig,
    ): AdaptiveWindowState {
        if (signal == null || !signal.isAvailable) {
            return AdaptiveWindowState.UNKNOWN
        }

        val safeWidth = FoldDp(signal.widthDp.coerceAtLeast(0f))
        val safeHeight = FoldDp(signal.heightDp.coerceAtLeast(0f))

        val insets = if (signal.insetsAvailable) {
            WindowInsets(
                top = FoldDp(signal.insetsTopDp.coerceAtLeast(0f)),
                bottom = FoldDp(signal.insetsBottomDp.coerceAtLeast(0f)),
                left = FoldDp(signal.insetsLeftDp.coerceAtLeast(0f)),
                right = FoldDp(signal.insetsRightDp.coerceAtLeast(0f)),
                isAvailable = true,
            )
        } else {
            WindowInsets.UNAVAILABLE
        }

        val availableWidth = (safeWidth - insets.horizontal).coerceAtLeast(FoldDp.ZERO)
        val availableHeight = (safeHeight - insets.vertical).coerceAtLeast(FoldDp.ZERO)

        val dimensions = WindowDimensions(
            width = safeWidth,
            height = safeHeight,
            availableWidth = availableWidth,
            availableHeight = availableHeight,
            density = signal.density?.takeIf { !it.isNaN() && it > 0f },
            widthPx = signal.widthPx?.takeIf { it >= 0 },
            heightPx = signal.heightPx?.takeIf { it >= 0 },
        )

        val breakpoints: WindowBreakpoints = config.breakpoints
        val widthSizeClass = classifySizeClass(
            dimension = safeWidth,
            compactMax = breakpoints.compactMaxWidth,
            mediumMax = breakpoints.mediumMaxWidth,
        )
        val heightSizeClass = classifySizeClass(
            dimension = safeHeight,
            compactMax = breakpoints.compactMaxHeight,
            mediumMax = breakpoints.mediumMaxHeight,
        )
        val orientation = classifyOrientation(
            width = safeWidth,
            height = safeHeight,
            squareAspectTolerance = config.squareAspectTolerance,
            fallbackOrientation = signal.reportedOrientation,
        )

        return AdaptiveWindowState(
            dimensions = dimensions,
            widthSizeClass = widthSizeClass,
            heightSizeClass = heightSizeClass,
            orientation = orientation,
            insets = insets,
            isMultiWindow = signal.isMultiWindow,
            isAvailable = true,
        )
    }
}
