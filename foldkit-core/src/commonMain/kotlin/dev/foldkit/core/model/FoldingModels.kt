package dev.foldkit.core.model

/**
 * Physical folding posture reported by platform APIs or sensors when supported.
 */
enum class FoldPosture {
    FLAT,
    HALF_OPENED,
    FOLDED,
    UNKNOWN,
}

/**
 * Orientation of a physical fold or hinge axis across the active window.
 */
enum class HingeOrientation {
    HORIZONTAL,
    VERTICAL,
    UNKNOWN,
}

/**
 * Whether a physical hinge conceals content behind its bounds.
 */
enum class HingeOcclusionType {
    NONE,
    FULL,
    UNKNOWN,
}

/**
 * Rectangular bounds of a folding feature in window-local density-independent coordinates.
 */
data class FoldBounds(
    val left: FoldDp,
    val top: FoldDp,
    val right: FoldDp,
    val bottom: FoldDp,
) {
    val width: FoldDp
        get() = (right - left).coerceAtLeast(FoldDp.ZERO)

    val height: FoldDp
        get() = (bottom - top).coerceAtLeast(FoldDp.ZERO)

    val isEmpty: Boolean
        get() = width.value <= 0f && height.value <= 0f

    companion object {
        val EMPTY: FoldBounds = FoldBounds(
            left = FoldDp.ZERO,
            top = FoldDp.ZERO,
            right = FoldDp.ZERO,
            bottom = FoldDp.ZERO,
        )
    }
}

/**
 * Detailed metadata for a detected hinge or folding feature.
 *
 * Nullable properties such as [bounds] and [angleDegrees] are explicitly null when
 * the underlying OS or hardware does not expose that signal.
 */
data class HingeInfo(
    val orientation: HingeOrientation = HingeOrientation.UNKNOWN,
    val bounds: FoldBounds? = null,
    val angleDegrees: Float? = null,
    val isSeparating: Boolean = false,
    val occlusionType: HingeOcclusionType = HingeOcclusionType.UNKNOWN,
)

/**
 * Immutable snapshot of foldable posture and hinge state.
 */
data class FoldingState(
    val posture: FoldPosture,
    val isFoldable: Boolean,
    val hasActiveFoldingFeature: Boolean,
    val hinge: HingeInfo? = null,
    val isTabletop: Boolean = false,
    val isBookPosture: Boolean = false,
) {
    companion object {
        val UNKNOWN: FoldingState = FoldingState(
            posture = FoldPosture.UNKNOWN,
            isFoldable = false,
            hasActiveFoldingFeature = false,
            hinge = null,
            isTabletop = false,
            isBookPosture = false,
        )

        val FLAT_STANDARD: FoldingState = FoldingState(
            posture = FoldPosture.FLAT,
            isFoldable = false,
            hasActiveFoldingFeature = false,
            hinge = null,
            isTabletop = false,
            isBookPosture = false,
        )
    }
}
