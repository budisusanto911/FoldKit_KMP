package dev.foldkit.core.ios

import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldCapabilities

/**
 * Honest iOS capability provider.
 *
 * Apple's public iOS/iPadOS SDK does not expose universal folding posture or hinge
 * APIs, so all foldable capabilities are explicitly reported as [CapabilityStatus.UNSUPPORTED].
 */
internal object IosCapabilityProvider {

    fun capabilities(hasActiveWindow: Boolean): FoldCapabilities {
        val windowStatus = if (hasActiveWindow) CapabilityStatus.SUPPORTED else CapabilityStatus.UNAVAILABLE
        return FoldCapabilities(
            windowMetrics = windowStatus,
            windowInsets = windowStatus,
            orientation = windowStatus,
            foldingPosture = CapabilityStatus.UNSUPPORTED,
            hingeFeature = CapabilityStatus.UNSUPPORTED,
            hingeAngleSensor = CapabilityStatus.UNSUPPORTED,
            separatingFeature = CapabilityStatus.UNSUPPORTED,
        )
    }
}
