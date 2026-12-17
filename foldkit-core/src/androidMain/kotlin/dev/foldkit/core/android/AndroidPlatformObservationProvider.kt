package dev.foldkit.core.android

import android.app.Activity
import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.spi.PlatformObservationProvider
import dev.foldkit.core.spi.PlatformSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow

/**
 * Activity-bound Android [PlatformObservationProvider] combining Jetpack WindowManager,
 * Android window metrics/insets, and optional hinge angle sensors.
 */
class AndroidPlatformObservationProvider(
    private val activity: Activity,
) : PlatformObservationProvider {

    override val platformName: String = "Android"

    private val windowObserver = AndroidWindowMetricsObserver(activity)
    private val foldingObserver = AndroidFoldingObserver(activity)

    override fun initialSnapshot(configuration: FoldConfiguration): PlatformSnapshot {
        val windowSignal = windowObserver.currentSignal()
        val hasHingeSensor = AndroidCapabilityDetector.hasHingeAngleSensor(activity)
        val foldingSignal = AndroidFoldingMapper.map(
            layoutInfo = null,
            density = windowSignal.density ?: 1f,
            hingeAngleDegrees = null,
            hasHingeSensor = hasHingeSensor,
        )
        val capabilities = AndroidCapabilityDetector.buildCapabilities(
            hasBoundActivity = true,
            hasWindowInsets = windowSignal.insetsAvailable,
            hasActiveFoldingFeature = false,
            hasHingeAngleSensor = hasHingeSensor,
            observeHingeAngleEnabled = configuration.folding.observeHingeAngle,
        )

        return PlatformSnapshot(
            platformName = platformName,
            window = windowSignal,
            folding = foldingSignal,
            capabilities = capabilities,
        )
    }

    override fun observe(configuration: FoldConfiguration): Flow<PlatformSnapshot> {
        val windowFlow = windowObserver.observe()
        val foldingFlow = foldingObserver.observe(configuration.folding)

        return combine(windowFlow, foldingFlow) { windowSignal, foldingObservation ->
            val foldingSignal = AndroidFoldingMapper.map(
                layoutInfo = foldingObservation.layoutInfo,
                density = windowSignal.density ?: 1f,
                hingeAngleDegrees = foldingObservation.hingeAngleDegrees,
                hasHingeSensor = foldingObservation.hasHingeAngleSensor,
            )
            val capabilities = AndroidCapabilityDetector.buildCapabilities(
                hasBoundActivity = true,
                hasWindowInsets = windowSignal.insetsAvailable,
                hasActiveFoldingFeature = foldingSignal.hasActiveFoldingFeature,
                hasHingeAngleSensor = foldingObservation.hasHingeAngleSensor,
                observeHingeAngleEnabled = configuration.folding.observeHingeAngle,
            )

            PlatformSnapshot(
                platformName = platformName,
                window = windowSignal,
                folding = foldingSignal,
                capabilities = capabilities,
            )
        }.distinctUntilChanged()
    }
}

/**
 * Detached Android provider used when [dev.foldkit.core.FoldKit.create] is invoked without
 * an [Activity] context. Honestly reports capabilities as UNAVAILABLE.
 */
internal class DetachedAndroidPlatformProvider : PlatformObservationProvider {

    override val platformName: String = "Android"

    override fun initialSnapshot(configuration: FoldConfiguration): PlatformSnapshot {
        return PlatformSnapshot(
            platformName = platformName,
            window = null,
            folding = null,
            capabilities = AndroidCapabilityDetector.buildCapabilities(
                hasBoundActivity = false,
                hasWindowInsets = false,
                hasActiveFoldingFeature = false,
                hasHingeAngleSensor = false,
                observeHingeAngleEnabled = false,
            ),
        )
    }

    override fun observe(configuration: FoldConfiguration): Flow<PlatformSnapshot> = emptyFlow()
}
