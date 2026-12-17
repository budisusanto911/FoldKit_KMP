package dev.foldkit.core

import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.foldDp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IosFoldKitTest {

    @Test
    fun defaultIosControllerReportsHonestUnsupportedFoldingCapabilities() {
        val controller = FoldKitIosFactory.createDefault(window = null)
        val state = controller.deviceState.value

        assertEquals("iOS", state.platformName)
        assertEquals(AdaptiveMode.DEFAULT, state.adaptiveMode)
        assertEquals(CapabilityStatus.UNSUPPORTED, state.capabilities.foldingPosture)
        assertEquals(CapabilityStatus.UNSUPPORTED, state.capabilities.hingeFeature)
        assertEquals(CapabilityStatus.UNSUPPORTED, state.capabilities.hingeAngleSensor)
        assertEquals(CapabilityStatus.UNSUPPORTED, state.capabilities.separatingFeature)
        assertEquals(FoldPosture.UNKNOWN, state.foldingState.posture)
        assertFalse(state.foldingState.isFoldable)
        assertNull(state.foldingState.hinge)
    }

    @Test
    fun customIosFactoryOverridesBreakpointsAndSubscriptionClosesCleanly() {
        val controller = FoldKitIosFactory.createCustom(
            window = null,
            compactMaxWidth = 550f,
            mediumMaxWidth = 920f,
        )

        assertEquals(AdaptiveMode.CUSTOM, controller.configuration.mode)
        assertEquals(550.foldDp, controller.configuration.window.breakpoints.compactMaxWidth)
        assertEquals(920.foldDp, controller.configuration.window.breakpoints.mediumMaxWidth)

        var receivedCount = 0
        val subscription = FoldKitIosObserverBridge.observeDeviceState(controller) {
            receivedCount++
        }
        controller.start()
        assertTrue(controller.isRunning.value)

        subscription.close()
        controller.stop()
        assertFalse(controller.isRunning.value)
    }
}
