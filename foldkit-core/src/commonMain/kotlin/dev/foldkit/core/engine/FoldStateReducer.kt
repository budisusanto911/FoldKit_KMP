package dev.foldkit.core.engine

import dev.foldkit.core.config.FallbackPolicy
import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.FoldingState
import dev.foldkit.core.model.HingeInfo
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.spi.RawFoldingSignal

/**
 * Pure, deterministic folding posture & hinge state reducer.
 *
 * Never fabricates hardware state; applies configured observation filters and
 * [FallbackPolicy] transparently.
 */
object FoldStateReducer {

    fun computeFoldingState(
        signal: RawFoldingSignal?,
        capabilities: FoldCapabilities,
        configuration: FoldConfiguration,
    ): FoldingState {
        val foldingConfig = configuration.folding

        if (!foldingConfig.observePosture && !foldingConfig.observeHinge) {
            return applyFallbackIfNeeded(
                posture = FoldPosture.UNKNOWN,
                isFoldable = signal?.isFoldableHardware ?: false,
                fallbackPolicy = configuration.fallbackPolicy,
            )
        }

        if (signal == null) {
            return applyFallbackIfNeeded(
                posture = FoldPosture.UNKNOWN,
                isFoldable = false,
                fallbackPolicy = configuration.fallbackPolicy,
            )
        }

        val rawHinge = signal.hinge
        val effectiveAngle = if (foldingConfig.observeHingeAngle) {
            rawHinge?.angleDegrees?.takeIf { !it.isNaN() && it in 0f..360f }
        } else {
            null
        }

        val resolvedPosture = if (!foldingConfig.observePosture) {
            FoldPosture.UNKNOWN
        } else {
            resolvePosture(
                reportedPosture = signal.posture,
                angleDegrees = effectiveAngle,
                foldedMaxAngle = foldingConfig.foldedMaxAngleDegrees,
                flatMinAngle = foldingConfig.flatMinAngleDegrees,
            )
        }

        val resolvedHinge = if (!foldingConfig.observeHinge || rawHinge == null) {
            null
        } else {
            val separating = if (foldingConfig.respectSeparatingFeature) {
                rawHinge.isSeparating
            } else {
                false
            }
            HingeInfo(
                orientation = rawHinge.orientation,
                bounds = rawHinge.bounds,
                angleDegrees = effectiveAngle,
                isSeparating = separating,
                occlusionType = rawHinge.occlusionType,
            )
        }

        val isFoldable = signal.isFoldableHardware ||
            signal.hasActiveFoldingFeature ||
            (capabilities.hasAnyFoldCapability && resolvedHinge != null)

        val finalPosture = if (
            resolvedPosture == FoldPosture.UNKNOWN &&
            !isFoldable &&
            configuration.fallbackPolicy == FallbackPolicy.ASSUME_FLAT_STANDARD
        ) {
            FoldPosture.FLAT
        } else {
            resolvedPosture
        }

        val isTabletop = finalPosture == FoldPosture.HALF_OPENED &&
            resolvedHinge?.orientation == HingeOrientation.HORIZONTAL

        val isBookPosture = finalPosture == FoldPosture.HALF_OPENED &&
            resolvedHinge?.orientation == HingeOrientation.VERTICAL

        return FoldingState(
            posture = finalPosture,
            isFoldable = isFoldable,
            hasActiveFoldingFeature = foldingConfig.observeHinge && signal.hasActiveFoldingFeature,
            hinge = resolvedHinge,
            isTabletop = isTabletop,
            isBookPosture = isBookPosture,
        )
    }

    private fun resolvePosture(
        reportedPosture: FoldPosture,
        angleDegrees: Float?,
        foldedMaxAngle: Float,
        flatMinAngle: Float,
    ): FoldPosture {
        if (angleDegrees != null && angleDegrees <= foldedMaxAngle) {
            return FoldPosture.FOLDED
        }
        if (reportedPosture != FoldPosture.UNKNOWN) {
            return reportedPosture
        }
        if (angleDegrees == null) {
            return FoldPosture.UNKNOWN
        }
        return when {
            angleDegrees <= foldedMaxAngle -> FoldPosture.FOLDED
            angleDegrees >= flatMinAngle -> FoldPosture.FLAT
            else -> FoldPosture.HALF_OPENED
        }
    }

    private fun applyFallbackIfNeeded(
        posture: FoldPosture,
        isFoldable: Boolean,
        fallbackPolicy: FallbackPolicy,
    ): FoldingState {
        return if (!isFoldable && posture == FoldPosture.UNKNOWN && fallbackPolicy == FallbackPolicy.ASSUME_FLAT_STANDARD) {
            FoldingState.FLAT_STANDARD
        } else {
            FoldingState.UNKNOWN.copy(posture = posture, isFoldable = isFoldable)
        }
    }
}
