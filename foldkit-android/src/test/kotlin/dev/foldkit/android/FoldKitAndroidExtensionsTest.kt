package dev.foldkit.android

import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.model.WindowInsets
import dev.foldkit.core.model.foldDp
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FoldKitAndroidExtensionsTest {

    @Test
    fun createFoldKitAutoBindsLifecycleAndAppliesCustomConfig() {
        val activityController = Robolectric.buildActivity(ComponentActivity::class.java).create()
        val activity = activityController.get()

        val controller = activity.createFoldKit(
            autoBindLifecycle = true,
            dispatcher = Dispatchers.Main.immediate,
        ) {
            window {
                compactMaxWidth = 560.dp
                mediumMaxWidth = 880.dp
            }
        }

        assertEquals(AdaptiveMode.CUSTOM, controller.configuration.mode)
        assertEquals(560.foldDp, controller.configuration.window.breakpoints.compactMaxWidth)
        assertEquals(880.foldDp, controller.configuration.window.breakpoints.mediumMaxWidth)
        assertFalse(controller.isRunning.value)

        activityController.start().resume()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(controller.isRunning.value)

        activityController.pause().stop()
        shadowOf(Looper.getMainLooper()).idle()
        assertFalse(controller.isRunning.value)

        activityController.destroy()
    }

    @Test
    fun readFoldWindowInsetsCompatReturnsUnavailableWhenViewUnattached() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val detachedView = View(activity)
        assertEquals(WindowInsets.UNAVAILABLE, detachedView.readFoldWindowInsetsCompat())
    }
}
