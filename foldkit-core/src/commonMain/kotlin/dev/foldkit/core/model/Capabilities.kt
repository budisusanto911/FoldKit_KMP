package dev.foldkit.core.model

/**
 * Honest capability availability classification for a given platform/hardware signal.
 */
enum class CapabilityStatus {
    /** The OS and current hardware/runtime support this capability. */
    SUPPORTED,

    /** The platform or OS does not offer a public API for this capability. */
    UNSUPPORTED,

    /** The platform supports the API in principle, but it is currently unavailable (e.g., no activity/sensor). */
    UNAVAILABLE,

    /** Capability status cannot be determined yet. */
    UNKNOWN,
    ;

    val isSupported: Boolean
        get() = this == SUPPORTED
}

/**
 * Platform capability matrix exposed honestly by FoldKit.
 */
data class FoldCapabilities(
    val windowMetrics: CapabilityStatus = CapabilityStatus.UNKNOWN,
    val windowInsets: CapabilityStatus = CapabilityStatus.UNKNOWN,
    val orientation: CapabilityStatus = CapabilityStatus.UNKNOWN,
    val foldingPosture: CapabilityStatus = CapabilityStatus.UNKNOWN,
    val hingeFeature: CapabilityStatus = CapabilityStatus.UNKNOWN,
    val hingeAngleSensor: CapabilityStatus = CapabilityStatus.UNKNOWN,
    val separatingFeature: CapabilityStatus = CapabilityStatus.UNKNOWN,
) {
    val hasAnyFoldCapability: Boolean
        get() = foldingPosture.isSupported ||
            hingeFeature.isSupported ||
            hingeAngleSensor.isSupported ||
            separatingFeature.isSupported

    companion object {
        val UNKNOWN: FoldCapabilities = FoldCapabilities()

        val ALL_UNSUPPORTED: FoldCapabilities = FoldCapabilities(
            windowMetrics = CapabilityStatus.UNSUPPORTED,
            windowInsets = CapabilityStatus.UNSUPPORTED,
            orientation = CapabilityStatus.UNSUPPORTED,
            foldingPosture = CapabilityStatus.UNSUPPORTED,
            hingeFeature = CapabilityStatus.UNSUPPORTED,
            hingeAngleSensor = CapabilityStatus.UNSUPPORTED,
            separatingFeature = CapabilityStatus.UNSUPPORTED,
        )
    }
}
