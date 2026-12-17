package dev.foldkit.core

import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.config.PlatformConfigFallback
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.spi.PlatformObservationProvider
import dev.foldkit.core.spi.PlatformSnapshot
import dev.foldkit.core.spi.RawWindowSignal
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

/**
 * Deterministic in-memory [PlatformObservationProvider] for headless unit tests.
 */
class FakePlatformObservationProvider(
    override val platformName: String = "TestPlatform",
    override val configFallback: PlatformConfigFallback = PlatformConfigFallback.DEFAULT,
    var currentInitialSnapshot: PlatformSnapshot = defaultPhoneSnapshot(platformName),
) : PlatformObservationProvider {

    private val updates = MutableSharedFlow<PlatformSnapshot>(
        replay = 0,
        extraBufferCapacity = 32,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    var observeCallCount: Int = 0
        private set

    var activeObserverCount: Int = 0
        private set

    var failureToThrow: Throwable? = null

    override fun initialSnapshot(configuration: FoldConfiguration): PlatformSnapshot {
        return currentInitialSnapshot
    }

    override fun observe(configuration: FoldConfiguration): Flow<PlatformSnapshot> {
        val error = failureToThrow
        if (error != null) {
            return flow {
                observeCallCount++
                throw error
            }
        }
        return updates
            .onStart {
                observeCallCount++
                activeObserverCount++
            }
            .onCompletion {
                activeObserverCount--
            }
    }

    fun emit(snapshot: PlatformSnapshot) {
        currentInitialSnapshot = snapshot
        updates.tryEmit(snapshot)
    }

    companion object {
        fun defaultPhoneSnapshot(platformName: String = "TestPlatform"): PlatformSnapshot {
            return PlatformSnapshot(
                platformName = platformName,
                window = RawWindowSignal(
                    widthDp = 412f,
                    heightDp = 915f,
                    density = 2.625f,
                    widthPx = 1080,
                    heightPx = 2400,
                    insetsTopDp = 24f,
                    insetsBottomDp = 48f,
                    insetsAvailable = true,
                    isMultiWindow = false,
                ),
                folding = null,
                capabilities = FoldCapabilities(
                    windowMetrics = CapabilityStatus.SUPPORTED,
                    windowInsets = CapabilityStatus.SUPPORTED,
                    orientation = CapabilityStatus.SUPPORTED,
                    foldingPosture = CapabilityStatus.UNAVAILABLE,
                    hingeFeature = CapabilityStatus.UNAVAILABLE,
                    hingeAngleSensor = CapabilityStatus.UNSUPPORTED,
                    separatingFeature = CapabilityStatus.UNAVAILABLE,
                ),
            )
        }
    }
}
