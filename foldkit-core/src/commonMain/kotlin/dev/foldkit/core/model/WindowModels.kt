package dev.foldkit.core.model

/**
 * Material-aligned responsive window size class derived from the app's current window metrics.
 */
enum class WindowSizeClass {
    COMPACT,
    MEDIUM,
    EXPANDED,
}

/**
 * Geometric orientation of the active application window.
 */
enum class WindowOrientation {
    PORTRAIT,
    LANDSCAPE,
    SQUARE,
    UNKNOWN,
}

/**
 * Application window dimensions in density-independent units (dp on Android, points on iOS).
 */
data class WindowDimensions(
    val width: FoldDp,
    val height: FoldDp,
    val availableWidth: FoldDp,
    val availableHeight: FoldDp,
    val density: Float? = null,
    val widthPx: Int? = null,
    val heightPx: Int? = null,
) {
    companion object {
        val UNKNOWN: WindowDimensions = WindowDimensions(
            width = FoldDp.ZERO,
            height = FoldDp.ZERO,
            availableWidth = FoldDp.ZERO,
            availableHeight = FoldDp.ZERO,
            density = null,
            widthPx = null,
            heightPx = null,
        )
    }
}

/**
 * Safe-area / system-bar insets expressed in density-independent units.
 */
data class WindowInsets(
    val top: FoldDp = FoldDp.ZERO,
    val bottom: FoldDp = FoldDp.ZERO,
    val left: FoldDp = FoldDp.ZERO,
    val right: FoldDp = FoldDp.ZERO,
    val isAvailable: Boolean = true,
) {
    val horizontal: FoldDp
        get() = left + right

    val vertical: FoldDp
        get() = top + bottom

    companion object {
        val ZERO: WindowInsets = WindowInsets(
            top = FoldDp.ZERO,
            bottom = FoldDp.ZERO,
            left = FoldDp.ZERO,
            right = FoldDp.ZERO,
            isAvailable = true,
        )

        val UNAVAILABLE: WindowInsets = WindowInsets(
            top = FoldDp.ZERO,
            bottom = FoldDp.ZERO,
            left = FoldDp.ZERO,
            right = FoldDp.ZERO,
            isAvailable = false,
        )
    }
}

/**
 * Immutable snapshot of the application's adaptive window state.
 */
data class AdaptiveWindowState(
    val dimensions: WindowDimensions,
    val widthSizeClass: WindowSizeClass,
    val heightSizeClass: WindowSizeClass,
    val orientation: WindowOrientation,
    val insets: WindowInsets,
    val isMultiWindow: Boolean? = null,
    val isAvailable: Boolean = true,
) {
    val isCompactWidth: Boolean get() = widthSizeClass == WindowSizeClass.COMPACT
    val isMediumWidth: Boolean get() = widthSizeClass == WindowSizeClass.MEDIUM
    val isExpandedWidth: Boolean get() = widthSizeClass == WindowSizeClass.EXPANDED
    val isPortrait: Boolean get() = orientation == WindowOrientation.PORTRAIT
    val isLandscape: Boolean get() = orientation == WindowOrientation.LANDSCAPE

    companion object {
        val UNKNOWN: AdaptiveWindowState = AdaptiveWindowState(
            dimensions = WindowDimensions.UNKNOWN,
            widthSizeClass = WindowSizeClass.COMPACT,
            heightSizeClass = WindowSizeClass.COMPACT,
            orientation = WindowOrientation.UNKNOWN,
            insets = WindowInsets.UNAVAILABLE,
            isMultiWindow = null,
            isAvailable = false,
        )
    }
}
