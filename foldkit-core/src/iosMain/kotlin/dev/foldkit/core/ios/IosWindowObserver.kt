@file:OptIn(ExperimentalForeignApi::class)

package dev.foldkit.core.ios

import dev.foldkit.core.model.WindowOrientation
import dev.foldkit.core.spi.RawWindowSignal
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import platform.CoreGraphics.CGRectGetHeight
import platform.CoreGraphics.CGRectGetWidth
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UIKit.UIDeviceOrientationDidChangeNotification
import platform.UIKit.UIInterfaceOrientationLandscapeLeft
import platform.UIKit.UIInterfaceOrientationLandscapeRight
import platform.UIKit.UIInterfaceOrientationPortrait
import platform.UIKit.UIInterfaceOrientationPortraitUpsideDown
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UISceneDidActivateNotification
import platform.UIKit.UISceneWillEnterForegroundNotification
import platform.UIKit.UIScreen
import platform.UIKit.UIView
import platform.UIKit.UIViewAutoresizingFlexibleHeight
import platform.UIKit.UIViewAutoresizingFlexibleWidth
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowDidBecomeKeyNotification
import platform.UIKit.UIWindowDidBecomeVisibleNotification
import platform.UIKit.UIWindowScene
import kotlin.math.abs

/**
 * Observes actual iOS/iPadOS [UIWindow] metrics in points (dp equivalent),
 * safe-area insets, scale, interface orientation, and iPad Split View / Stage Manager resizes.
 */
internal class IosWindowObserver(
    private val explicitWindow: UIWindow? = null,
) {

    fun resolveWindow(): UIWindow? {
        if (explicitWindow != null) return explicitWindow

        val connectedScenes = UIApplication.sharedApplication.connectedScenes
        val windowScenes = connectedScenes.mapNotNull { it as? UIWindowScene }
        val activeScene = windowScenes.firstOrNull {
            it.activationState == UISceneActivationStateForegroundActive
        } ?: windowScenes.firstOrNull()

        val sceneKeyWindow = activeScene?.windows
            ?.mapNotNull { it as? UIWindow }
            ?.firstOrNull { it.isKeyWindow() }
            ?: activeScene?.windows?.firstOrNull() as? UIWindow

        @Suppress("DEPRECATION")
        return sceneKeyWindow ?: UIApplication.sharedApplication.keyWindow
    }

    fun currentSignal(): RawWindowSignal? {
        val window = resolveWindow() ?: return null
        return extractSignal(window)
    }

    fun observe(): Flow<RawWindowSignal?> = callbackFlow {
        val emitCurrent = {
            trySend(currentSignal())
        }

        emitCurrent()

        val notificationCenter = NSNotificationCenter.defaultCenter
        val observedNotifications = listOf(
            UIApplicationDidBecomeActiveNotification,
            UIDeviceOrientationDidChangeNotification,
            UIWindowDidBecomeKeyNotification,
            UIWindowDidBecomeVisibleNotification,
            UISceneDidActivateNotification,
            UISceneWillEnterForegroundNotification,
        )

        val tokens = observedNotifications.map { notificationName ->
            notificationCenter.addObserverForName(
                name = notificationName,
                `object` = null,
                queue = NSOperationQueue.mainQueue,
            ) { _ ->
                emitCurrent()
            }
        }

        val targetWindow = resolveWindow()
        val resizeTrackerView = targetWindow?.let { window ->
            WindowResizeTrackerView(onMetricsChanged = { emitCurrent() }).also { tracker ->
                tracker.setFrame(window.bounds)
                window.addSubview(tracker)
            }
        }

        awaitClose {
            tokens.forEach { token ->
                notificationCenter.removeObserver(token)
            }
            resizeTrackerView?.removeFromSuperview()
        }
    }.distinctUntilChanged()

    internal fun extractSignal(window: UIWindow): RawWindowSignal {
        val widthPt = CGRectGetWidth(window.bounds).toFloat().coerceAtLeast(0f)
        val heightPt = CGRectGetHeight(window.bounds).toFloat().coerceAtLeast(0f)
        val scale = window.screen.scale.toFloat().takeIf { it > 0f }
            ?: UIScreen.mainScreen.scale.toFloat().takeIf { it > 0f }
            ?: 1f

        val (topInset, bottomInset, leftInset, rightInset) = window.safeAreaInsets.useContents {
            InsetsQuad(
                top = top.toFloat().coerceAtLeast(0f),
                bottom = bottom.toFloat().coerceAtLeast(0f),
                left = left.toFloat().coerceAtLeast(0f),
                right = right.toFloat().coerceAtLeast(0f),
            )
        }

        val screenWidthPt = CGRectGetWidth(window.screen.bounds).toFloat()
        val screenHeightPt = CGRectGetHeight(window.screen.bounds).toFloat()
        val isMultiWindow = if (screenWidthPt > 0f && screenHeightPt > 0f) {
            abs(widthPt - screenWidthPt) > 1f || abs(heightPt - screenHeightPt) > 1f
        } else {
            null
        }

        val interfaceOrientation = window.windowScene?.interfaceOrientation
        val reportedOrientation = when (interfaceOrientation) {
            UIInterfaceOrientationPortrait,
            UIInterfaceOrientationPortraitUpsideDown,
            -> WindowOrientation.PORTRAIT
            UIInterfaceOrientationLandscapeLeft,
            UIInterfaceOrientationLandscapeRight,
            -> WindowOrientation.LANDSCAPE
            else -> null
        }

        return RawWindowSignal(
            widthDp = widthPt,
            heightDp = heightPt,
            density = scale,
            widthPx = (widthPt * scale).toInt(),
            heightPx = (heightPt * scale).toInt(),
            insetsTopDp = topInset,
            insetsBottomDp = bottomInset,
            insetsLeftDp = leftInset,
            insetsRightDp = rightInset,
            insetsAvailable = true,
            reportedOrientation = reportedOrientation,
            isMultiWindow = isMultiWindow,
            isAvailable = true,
        )
    }

    private data class InsetsQuad(
        val top: Float,
        val bottom: Float,
        val left: Float,
        val right: Float,
    )
}

/**
 * Non-interactive, hidden tracking view attached to a [UIWindow] to receive
 * live layout and safe-area updates (e.g., iPad Split View, Slide Over, Stage Manager, rotation)
 * without polling or Objective-C KVO cinterop definitions.
 */
@OptIn(ExperimentalForeignApi::class)
private class WindowResizeTrackerView(
    private val onMetricsChanged: () -> Unit,
) : UIView(frame = CGRectZero.useContents { platform.CoreGraphics.CGRectMake(0.0, 0.0, 0.0, 0.0) }) {

    init {
        userInteractionEnabled = false
        hidden = true
        autoresizingMask = UIViewAutoresizingFlexibleWidth or UIViewAutoresizingFlexibleHeight
    }

    override fun layoutSubviews() {
        super.layoutSubviews()
        onMetricsChanged()
    }

    override fun safeAreaInsetsDidChange() {
        super.safeAreaInsetsDidChange()
        onMetricsChanged()
    }
}
