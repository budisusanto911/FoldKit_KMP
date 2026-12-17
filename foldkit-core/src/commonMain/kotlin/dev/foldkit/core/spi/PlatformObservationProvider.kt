package dev.foldkit.core.spi

import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.config.PlatformConfigFallback
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

/**
 * Platform adapter Service Provider Interface (SPI).
 *
 * Platform engines (Android, iOS, JVM, or test fakes) implement this interface
 * to feed honest raw platform signals into the headless FoldKit core.
 */
interface PlatformObservationProvider {

    /** Human-readable platform identifier (e.g., "Android", "iOS", "JVM"). */
    val platformName: String

    /** Lowest-priority platform fallback configuration hints. */
    val configFallback: PlatformConfigFallback
        get() = PlatformConfigFallback.DEFAULT

    /** Synchronously produces the best currently available snapshot without blocking. */
    fun initialSnapshot(configuration: FoldConfiguration): PlatformSnapshot

    /** Emits platform snapshots whenever window metrics, insets, posture, or hinge signals change. */
    fun observe(configuration: FoldConfiguration): Flow<PlatformSnapshot>
}

/**
 * Runtime execution environment injected into [dev.foldkit.core.FoldKit.create].
 */
data class FoldKitEnvironment(
    val provider: PlatformObservationProvider,
    val dispatcher: CoroutineDispatcher = Dispatchers.Default,
)
