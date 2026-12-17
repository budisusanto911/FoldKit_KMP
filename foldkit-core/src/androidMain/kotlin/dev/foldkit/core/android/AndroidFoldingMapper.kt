package dev.foldkit.core.android

import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowLayoutInfo
import dev.foldkit.core.model.FoldBounds
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOcclusionType
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.spi.RawFoldingSignal
import dev.foldkit.core.spi.RawHingeSignal

/**
 * Pure mapper translating Jetpack WindowManager [WindowLayoutInfo] and optional
 * hardware hinge sensor angle into headless core [RawFoldingSignal].
 */
object AndroidFoldingMapper {

    fun map(
        layoutInfo: WindowLayoutInfo?,
        density: Float,
        hingeAngleDegrees: Float? = null,
        hasHingeSensor: Boolean = false,
    ): RawFoldingSignal {
        val safeDensity = if (!density.isNaN() && density > 0f) density else 1f
        val foldingFeature = layoutInfo?.displayFeatures
            ?.filterIsInstance<FoldingFeature>()
            ?.firstOrNull()

        if (foldingFeature == null) {
            val hinge = hingeAngleDegrees?.let { angle ->
                RawHingeSignal(
                    orientation = HingeOrientation.UNKNOWN,
                    bounds = null,
                    angleDegrees = angle,
                    isSeparating = false,
                    occlusionType = HingeOcclusionType.UNKNOWN,
                )
            }
            return RawFoldingSignal(
                posture = FoldPosture.UNKNOWN,
                isFoldableHardware = hasHingeSensor,
                hasActiveFoldingFeature = false,
                hinge = hinge,
            )
        }

        val posture = when (foldingFeature.state) {
            FoldingFeature.State.FLAT -> FoldPosture.FLAT
            FoldingFeature.State.HALF_OPENED -> FoldPosture.HALF_OPENED
            else -> FoldPosture.UNKNOWN
        }

        val orientation = when (foldingFeature.orientation) {
            FoldingFeature.Orientation.HORIZONTAL -> HingeOrientation.HORIZONTAL
            FoldingFeature.Orientation.VERTICAL -> HingeOrientation.VERTICAL
            else -> HingeOrientation.UNKNOWN
        }

        val occlusion = when (foldingFeature.occlusionType) {
            FoldingFeature.OcclusionType.NONE -> HingeOcclusionType.NONE
            FoldingFeature.OcclusionType.FULL -> HingeOcclusionType.FULL
            else -> HingeOcclusionType.UNKNOWN
        }

        val rect = foldingFeature.bounds
        val bounds = FoldBounds(
            left = FoldDp(rect.left / safeDensity),
            top = FoldDp(rect.top / safeDensity),
            right = FoldDp(rect.right / safeDensity),
            bottom = FoldDp(rect.bottom / safeDensity),
        )

        return RawFoldingSignal(
            posture = posture,
            isFoldableHardware = true,
            hasActiveFoldingFeature = true,
            hinge = RawHingeSignal(
                orientation = orientation,
                bounds = bounds,
                angleDegrees = hingeAngleDegrees,
                isSeparating = foldingFeature.isSeparating,
                occlusionType = occlusion,
            ),
        )
    }
}
