package dev.foldkit.core.ios

import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.spi.PlatformObservationProvider
import dev.foldkit.core.spi.PlatformSnapshot
import dev.foldkit.core.spi.RawFoldingSignal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import platform.UIKit.UIWindow

/**
 * Native iOS [PlatformObservationProvider] using UIKit `UIWindowScene`/`UIWindow`
 * metrics and honest unsupported folding capabilities.
 */
class IosPlatformObservationProvider(
    window: UIWindow? = null,
) : PlatformObservationProvider {

    override val platformName: String = "iOS"

    private val windowObserver = IosWindowObserver(explicitWindow = window)

    override fun initialSnapshot(configuration: FoldConfiguration): PlatformSnapshot {
        val windowSignal = windowObserver.currentSignal()
        return buildSnapshot(windowSignal)
    }

    override fun observe(configuration: FoldConfiguration): Flow<PlatformSnapshot> {
        return windowObserver.observe().map { windowSignal ->
            buildSnapshot(windowSignal)
        }
    }

    private fun buildSnapshot(windowSignal: dev.foldkit.core.spi.RawWindowSignal?): PlatformSnapshot {
        return PlatformSnapshot(
            platformName = platformName,
            window = windowSignal,
            folding = RawFoldingSignal(
                posture = FoldPosture.UNKNOWN,
                isFoldableHardware = false,
                hasActiveFoldingFeature = false,
                hinge = null,
            ),
            capabilities = IosCapabilityProvider.capabilities(hasActiveWindow = windowSignal != null),
        )
    }
}
