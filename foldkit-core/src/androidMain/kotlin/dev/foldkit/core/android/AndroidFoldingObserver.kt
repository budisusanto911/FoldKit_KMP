package dev.foldkit.core.android

import android.app.Activity
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import dev.foldkit.core.config.FoldingConfig
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart

internal data class AndroidFoldingObservation(
    val layoutInfo: WindowLayoutInfo?,
    val hingeAngleDegrees: Float?,
    val hasHingeAngleSensor: Boolean,
)

/**
 * Observes Android Jetpack WindowManager [WindowInfoTracker] layout info and, when
 * enabled and present in hardware on API 30+, the `Sensor.TYPE_HINGE_ANGLE` sensor.
 */
internal class AndroidFoldingObserver(
    private val activity: Activity,
) {

    fun observe(config: FoldingConfig): Flow<AndroidFoldingObservation> {
        val hasHingeSensor = AndroidCapabilityDetector.hasHingeAngleSensor(activity)

        if (!config.observePosture && !config.observeHinge) {
            return flowOf(
                AndroidFoldingObservation(
                    layoutInfo = null,
                    hingeAngleDegrees = null,
                    hasHingeAngleSensor = hasHingeSensor,
                ),
            )
        }

        val layoutInfoFlow: Flow<WindowLayoutInfo?> = WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .onStart { emit(WindowLayoutInfo(emptyList())) }

        val hingeAngleFlow: Flow<Float?> = if (config.observeHingeAngle && hasHingeSensor) {
            observeHingeAngleSensor()
        } else {
            flowOf(null)
        }

        return combine(layoutInfoFlow, hingeAngleFlow) { layoutInfo, hingeAngle ->
            AndroidFoldingObservation(
                layoutInfo = layoutInfo,
                hingeAngleDegrees = hingeAngle,
                hasHingeAngleSensor = hasHingeSensor,
            )
        }.distinctUntilChanged()
    }

    private fun observeHingeAngleSensor(): Flow<Float?> = callbackFlow {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val sensorManager = activity.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val hingeSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)

        if (sensorManager == null || hingeSensor == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        trySend(null)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val angle = event?.values?.firstOrNull()
                if (angle != null && !angle.isNaN()) {
                    trySend(angle)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, hingeSensor, SensorManager.SENSOR_DELAY_UI)

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }.distinctUntilChanged()
}
