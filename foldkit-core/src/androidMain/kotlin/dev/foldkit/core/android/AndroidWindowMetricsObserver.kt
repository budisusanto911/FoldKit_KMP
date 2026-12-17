package dev.foldkit.core.android

import android.app.Activity
import android.content.ComponentCallbacks
import android.content.res.Configuration
import android.os.Build
import android.view.View
import android.view.WindowInsets
import androidx.window.layout.WindowMetricsCalculator
import dev.foldkit.core.model.WindowOrientation
import dev.foldkit.core.spi.RawWindowSignal
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Observes actual Android application window metrics (not physical display metrics),
 * safe-area system bar insets, multi-window state, and orientation changes.
 */
internal class AndroidWindowMetricsObserver(
    private val activity: Activity,
) {

    fun currentSignal(): RawWindowSignal {
        val metrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity)
        val bounds = metrics.bounds
        val density = activity.resources.displayMetrics.density.takeIf { it > 0f } ?: 1f

        val widthPx = bounds.width().coerceAtLeast(0)
        val heightPx = bounds.height().coerceAtLeast(0)
        val widthDp = widthPx / density
        val heightDp = heightPx / density

        val insets = readInsetsDp(density)
        val reportedOrientation = when (activity.resources.configuration.orientation) {
            Configuration.ORIENTATION_LANDSCAPE -> WindowOrientation.LANDSCAPE
            Configuration.ORIENTATION_PORTRAIT -> WindowOrientation.PORTRAIT
            else -> WindowOrientation.UNKNOWN
        }

        val isMultiWindow = runCatching { activity.isInMultiWindowMode }.getOrNull()

        return RawWindowSignal(
            widthDp = widthDp,
            heightDp = heightDp,
            density = density,
            widthPx = widthPx,
            heightPx = heightPx,
            insetsTopDp = insets.top,
            insetsBottomDp = insets.bottom,
            insetsLeftDp = insets.left,
            insetsRightDp = insets.right,
            insetsAvailable = insets.available,
            reportedOrientation = reportedOrientation,
            isMultiWindow = isMultiWindow,
            isAvailable = true,
        )
    }

    fun observe(): Flow<RawWindowSignal> = callbackFlow {
        val emitCurrent = {
            trySend(currentSignal())
        }

        emitCurrent()

        val decorView = runCatching { activity.window?.decorView }.getOrNull()

        val layoutChangeListener = View.OnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (left != oldLeft || top != oldTop || right != oldRight || bottom != oldBottom) {
                emitCurrent()
            }
        }

        val insetsListener = View.OnApplyWindowInsetsListener { view, insets ->
            emitCurrent()
            view.onApplyWindowInsets(insets)
        }

        val componentCallbacks = object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) {
                emitCurrent()
            }

            override fun onLowMemory() = Unit
        }

        decorView?.addOnLayoutChangeListener(layoutChangeListener)
        decorView?.setOnApplyWindowInsetsListener(insetsListener)
        activity.registerComponentCallbacks(componentCallbacks)

        awaitClose {
            decorView?.removeOnLayoutChangeListener(layoutChangeListener)
            decorView?.setOnApplyWindowInsetsListener(null)
            runCatching { activity.unregisterComponentCallbacks(componentCallbacks) }
        }
    }.distinctUntilChanged()

    private fun readInsetsDp(density: Float): InsetsDp {
        val rootInsets = runCatching { activity.window?.decorView?.rootWindowInsets }.getOrNull()
            ?: return InsetsDp(0f, 0f, 0f, 0f, available = false)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val combined = rootInsets.getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout(),
            )
            InsetsDp(
                top = combined.top / density,
                bottom = combined.bottom / density,
                left = combined.left / density,
                right = combined.right / density,
                available = true,
            )
        } else {
            @Suppress("DEPRECATION")
            InsetsDp(
                top = rootInsets.systemWindowInsetTop / density,
                bottom = rootInsets.systemWindowInsetBottom / density,
                left = rootInsets.systemWindowInsetLeft / density,
                right = rootInsets.systemWindowInsetRight / density,
                available = true,
            )
        }
    }

    private data class InsetsDp(
        val top: Float,
        val bottom: Float,
        val left: Float,
        val right: Float,
        val available: Boolean,
    )
}
