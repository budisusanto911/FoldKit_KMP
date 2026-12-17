package dev.foldkit.core

import androidx.activity.ComponentActivity
import androidx.lifecycle.Lifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowLayoutInfo
import androidx.window.testing.layout.FoldingFeature as TestFoldingFeature
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOrientation
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AndroidFoldKitIntegrationTest {

    @get:Rule
    val publisherRule = WindowLayoutInfoPublisherRule()

    @Test
    fun activityBoundControllerReceivesPublishedFoldingFeatureAndCleansUpOnLifecycleStop() {
        val activityController = Robolectric.buildActivity(ComponentActivity::class.java).create()
        val activity = activityController.get()

        val controller = FoldKit.create(
            activity = activity,
            dispatcher = Dispatchers.Main.immediate,
        )
        FoldKit.bindLifecycle(activity.lifecycle, controller)

        assertFalse(controller.isRunning.value)

        // Move to STARTED -> lifecycle binding starts FoldKit automatically.
        activityController.start().resume()
        shadowOf(Looper.getMainLooper()).idle()

        assertTrue(controller.isRunning.value)
        assertEquals("Android", controller.deviceState.value.platformName)
        assertEquals(CapabilityStatus.SUPPORTED, controller.deviceState.value.capabilities.windowMetrics)
        assertTrue(controller.windowState.value.isAvailable)

        // Publish a horizontal HALF_OPENED tabletop FoldingFeature via Jetpack WindowManager testing rule.
        val feature = TestFoldingFeature(
            activity = activity,
            state = FoldingFeature.State.HALF_OPENED,
            orientation = FoldingFeature.Orientation.HORIZONTAL,
        )
        publisherRule.overrideWindowLayoutInfo(WindowLayoutInfo(listOf(feature)))
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(FoldPosture.HALF_OPENED, controller.foldingState.value.posture)
        assertTrue(controller.foldingState.value.isFoldable)
        assertTrue(controller.foldingState.value.isTabletop)
        assertNotNull(controller.foldingState.value.hinge)
        assertEquals(HingeOrientation.HORIZONTAL, controller.foldingState.value.hinge?.orientation)
        assertEquals(CapabilityStatus.SUPPORTED, controller.deviceState.value.capabilities.foldingPosture)
        assertEquals(CapabilityStatus.SUPPORTED, controller.deviceState.value.capabilities.hingeFeature)

        // Transition to FLAT.
        val flatFeature = TestFoldingFeature(
            activity = activity,
            state = FoldingFeature.State.FLAT,
            orientation = FoldingFeature.Orientation.HORIZONTAL,
        )
        publisherRule.overrideWindowLayoutInfo(WindowLayoutInfo(listOf(flatFeature)))
        shadowOf(Looper.getMainLooper()).idle()

        assertEquals(FoldPosture.FLAT, controller.foldingState.value.posture)
        assertFalse(controller.foldingState.value.isTabletop)

        // Move to STOPPED and DESTROYED -> lifecycle binding stops cleanly.
        activityController.pause().stop()
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(controller.isRunning.value)

        activityController.destroy()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(Lifecycle.State.DESTROYED, activity.lifecycle.currentState)
        assertFalse(controller.isRunning.value)
    }

    @Test
    fun detachedAndroidControllerReportsHonestUnavailableCapabilities() {
        val controller = FoldKit.create()
        assertEquals("Android", controller.deviceState.value.platformName)
        assertEquals(CapabilityStatus.UNAVAILABLE, controller.deviceState.value.capabilities.windowMetrics)
        assertEquals(CapabilityStatus.UNAVAILABLE, controller.deviceState.value.capabilities.foldingPosture)
        assertFalse(controller.windowState.value.isAvailable)
    }
}
