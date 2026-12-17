package dev.foldkit.core.android

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldCapabilities

/**
 * Capability-based Android hardware & OS detector.
 *
 * Strictly avoids hardcoding device manufacturers or model names.
 */
internal object AndroidCapabilityDetector {

    fun hasHingeAngleSensor(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return false
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return false
        return sensorManager.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE) != null
    }

    fun buildCapabilities(
        hasBoundActivity: Boolean,
        hasWindowInsets: Boolean,
        hasActiveFoldingFeature: Boolean,
        hasHingeAngleSensor: Boolean,
        observeHingeAngleEnabled: Boolean,
    ): FoldCapabilities {
        if (!hasBoundActivity) {
            return FoldCapabilities(
                windowMetrics = CapabilityStatus.UNAVAILABLE,
                windowInsets = CapabilityStatus.UNAVAILABLE,
                orientation = CapabilityStatus.UNAVAILABLE,
                foldingPosture = CapabilityStatus.UNAVAILABLE,
                hingeFeature = CapabilityStatus.UNAVAILABLE,
                hingeAngleSensor = CapabilityStatus.UNAVAILABLE,
                separatingFeature = CapabilityStatus.UNAVAILABLE,
            )
        }

        val hingeAngleStatus = when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> CapabilityStatus.UNSUPPORTED
            !hasHingeAngleSensor -> CapabilityStatus.UNSUPPORTED
            !observeHingeAngleEnabled -> CapabilityStatus.UNAVAILABLE
            else -> CapabilityStatus.SUPPORTED
        }

        val postureStatus = when {
            hasActiveFoldingFeature || hingeAngleStatus.isSupported -> CapabilityStatus.SUPPORTED
            else -> CapabilityStatus.UNAVAILABLE
        }

        val featureStatus = if (hasActiveFoldingFeature) {
            CapabilityStatus.SUPPORTED
        } else {
            CapabilityStatus.UNAVAILABLE
        }

        return FoldCapabilities(
            windowMetrics = CapabilityStatus.SUPPORTED,
            windowInsets = if (hasWindowInsets) CapabilityStatus.SUPPORTED else CapabilityStatus.UNAVAILABLE,
            orientation = CapabilityStatus.SUPPORTED,
            foldingPosture = postureStatus,
            hingeFeature = featureStatus,
            hingeAngleSensor = hingeAngleStatus,
            separatingFeature = featureStatus,
        )
    }
}
