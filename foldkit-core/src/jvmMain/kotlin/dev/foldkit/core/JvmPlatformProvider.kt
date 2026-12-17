package dev.foldkit.core

import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.spi.FoldKitEnvironment
import dev.foldkit.core.spi.PlatformObservationProvider
import dev.foldkit.core.spi.PlatformSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Headless JVM provider. Reports honest unavailable/unsupported capabilities
 * when running outside a bound UI windowing framework.
 */
internal class JvmPlatformObservationProvider : PlatformObservationProvider {

    override val platformName: String = "JVM"

    override fun initialSnapshot(configuration: FoldConfiguration): PlatformSnapshot {
        return PlatformSnapshot(
            platformName = platformName,
            window = null,
            folding = null,
            capabilities = FoldCapabilities(
                windowMetrics = CapabilityStatus.UNAVAILABLE,
                windowInsets = CapabilityStatus.UNAVAILABLE,
                orientation = CapabilityStatus.UNAVAILABLE,
                foldingPosture = CapabilityStatus.UNSUPPORTED,
                hingeFeature = CapabilityStatus.UNSUPPORTED,
                hingeAngleSensor = CapabilityStatus.UNSUPPORTED,
                separatingFeature = CapabilityStatus.UNSUPPORTED,
            ),
        )
    }

    override fun observe(configuration: FoldConfiguration): Flow<PlatformSnapshot> = emptyFlow()
}

internal actual fun createDefaultPlatformEnvironment(): FoldKitEnvironment {
    return FoldKitEnvironment(
        provider = JvmPlatformObservationProvider(),
        dispatcher = Dispatchers.Default,
    )
}
