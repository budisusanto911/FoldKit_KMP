package dev.foldkit.compose

import androidx.compose.ui.unit.dp
import dev.foldkit.core.FoldKit
import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.foldDp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FoldKitComposeBridgeTest {

    @Test
    fun dpConversionAndDefaultControllerWorkOnAndroidUnitTest() {
        assertEquals(600.dp, 600.foldDp.toComposeDp())
        assertEquals(840.foldDp, 840.dp.toFoldDp())
        assertFalse(FoldDp.UNSPECIFIED.isSpecified)

        val controller = FoldKit.create {
            window {
                compactMaxWidth = 580.dp
                mediumMaxWidth = 900.dp
            }
        }
        assertEquals(AdaptiveMode.CUSTOM, controller.configuration.mode)
        assertEquals(580.dp, controller.configuration.window.breakpoints.compactMaxWidth.toComposeDp())
        assertEquals(900.dp, controller.configuration.window.breakpoints.mediumMaxWidth.toComposeDp())
    }
}
