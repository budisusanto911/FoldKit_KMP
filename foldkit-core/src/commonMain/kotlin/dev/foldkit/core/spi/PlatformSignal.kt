package dev.foldkit.core.spi

import dev.foldkit.core.model.FoldBounds
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOcclusionType
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.model.WindowOrientation

/**
 * Raw window metrics signal supplied by a platform adapter.
 */
data class RawWindowSignal(
    val widthDp: Float,
    val heightDp: Float,
    val density: Float? = null,
    val widthPx: Int? = null,
    val heightPx: Int? = null,
    val insetsTopDp: Float = 0f,
    val insetsBottomDp: Float = 0f,
    val insetsLeftDp: Float = 0f,
    val insetsRightDp: Float = 0f,
    val insetsAvailable: Boolean = false,
    val reportedOrientation: WindowOrientation? = null,
    val isMultiWindow: Boolean? = null,
    val isAvailable: Boolean = true,
)

/**
 * Raw hinge signal supplied by a platform adapter.
 */
data class RawHingeSignal(
    val orientation: HingeOrientation = HingeOrientation.UNKNOWN,
    val bounds: FoldBounds? = null,
    val angleDegrees: Float? = null,
    val isSeparating: Boolean = false,
    val occlusionType: HingeOcclusionType = HingeOcclusionType.UNKNOWN,
)

/**
 * Raw folding posture signal supplied by a platform adapter.
 */
data class RawFoldingSignal(
    val posture: FoldPosture = FoldPosture.UNKNOWN,
    val isFoldableHardware: Boolean = false,
    val hasActiveFoldingFeature: Boolean = false,
    val hinge: RawHingeSignal? = null,
)

/**
 * Complete raw snapshot delivered from a platform provider into the headless core engine.
 */
data class PlatformSnapshot(
    val platformName: String,
    val window: RawWindowSignal? = null,
    val folding: RawFoldingSignal? = null,
    val capabilities: FoldCapabilities = FoldCapabilities.UNKNOWN,
)
