package dev.foldkit.core

import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.model.FoldKitEvent
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.model.WindowSizeClass
import dev.foldkit.core.spi.FoldKitEnvironment
import dev.foldkit.core.spi.PlatformSnapshot
import dev.foldkit.core.spi.RawFoldingSignal
import dev.foldkit.core.spi.RawHingeSignal
import dev.foldkit.core.spi.RawWindowSignal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FoldKitControllerTest {

    @Test
    fun deduplicatesIdenticalSnapshotsAndEmitsDeterministicEvents() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val provider = FakePlatformObservationProvider()
        val controller = FoldKit.create(
            environment = FoldKitEnvironment(provider = provider, dispatcher = dispatcher),
        )

        val observedEvents = mutableListOf<FoldKitEvent>()
        val eventJob = launch(dispatcher) {
            controller.events.collect { observedEvents += it }
        }

        controller.start()
        advanceUntilIdle()

        // Emit identical snapshot -> zero duplicate events.
        provider.emit(provider.currentInitialSnapshot)
        advanceUntilIdle()
        assertTrue(observedEvents.isEmpty())

        // Transition to expanded tablet/unfolded landscape with tabletop hinge.
        val expandedSnapshot = PlatformSnapshot(
            platformName = provider.platformName,
            window = RawWindowSignal(
                widthDp = 900f,
                heightDp = 700f,
                density = 2f,
                insetsAvailable = true,
            ),
            folding = RawFoldingSignal(
                posture = FoldPosture.HALF_OPENED,
                isFoldableHardware = true,
                hasActiveFoldingFeature = true,
                hinge = RawHingeSignal(
                    orientation = HingeOrientation.HORIZONTAL,
                    isSeparating = true,
                ),
            ),
            capabilities = FoldCapabilities(
                windowMetrics = CapabilityStatus.SUPPORTED,
                windowInsets = CapabilityStatus.SUPPORTED,
                orientation = CapabilityStatus.SUPPORTED,
                foldingPosture = CapabilityStatus.SUPPORTED,
                hingeFeature = CapabilityStatus.SUPPORTED,
                hingeAngleSensor = CapabilityStatus.UNSUPPORTED,
                separatingFeature = CapabilityStatus.SUPPORTED,
            ),
        )

        provider.emit(expandedSnapshot)
        advanceUntilIdle()

        // Emit exact duplicate again -> must not produce additional events.
        provider.emit(expandedSnapshot)
        advanceUntilIdle()

        assertEquals(WindowSizeClass.EXPANDED, controller.windowState.value.widthSizeClass)
        assertEquals(FoldPosture.HALF_OPENED, controller.foldingState.value.posture)
        assertTrue(controller.foldingState.value.isTabletop)

        assertTrue(observedEvents.any { it is FoldKitEvent.WindowSizeClassChanged && it.current == WindowSizeClass.EXPANDED })
        assertTrue(observedEvents.any { it is FoldKitEvent.WindowDimensionsChanged })
        assertTrue(observedEvents.any { it is FoldKitEvent.OrientationChanged })
        assertTrue(observedEvents.any { it is FoldKitEvent.PostureChanged && it.current == FoldPosture.HALF_OPENED })
        assertTrue(observedEvents.any { it is FoldKitEvent.HingeChanged })
        assertTrue(observedEvents.any { it is FoldKitEvent.CapabilitiesChanged })
        assertEquals(6, observedEvents.size)

        controller.stop()
        eventJob.cancel()
    }

    @Test
    fun startStopAndRestartAreIdempotentAndCleanUpCollectors() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val provider = FakePlatformObservationProvider()
        val controller = FoldKit.create(
            environment = FoldKitEnvironment(provider = provider, dispatcher = dispatcher),
        )

        controller.start()
        controller.start()
        advanceUntilIdle()

        assertTrue(controller.isRunning.value)
        assertEquals(1, provider.observeCallCount)
        assertEquals(1, provider.activeObserverCount)

        controller.stop()
        controller.stop()
        advanceUntilIdle()

        assertFalse(controller.isRunning.value)
        assertEquals(0, provider.activeObserverCount)

        // Restart works cleanly.
        controller.start()
        advanceUntilIdle()
        assertTrue(controller.isRunning.value)
        assertEquals(2, provider.observeCallCount)
        assertEquals(1, provider.activeObserverCount)

        controller.stop()
        advanceUntilIdle()
        assertEquals(0, provider.activeObserverCount)
    }

    @Test
    fun disablingResponsiveUpdatesKeepsInitialWindowDimensionsFrozen() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val provider = FakePlatformObservationProvider()
        val controller = FoldKit.create(
            environment = FoldKitEnvironment(provider = provider, dispatcher = dispatcher),
        ) {
            window {
                enableResponsiveUpdates = false
            }
        }

        controller.start()
        advanceUntilIdle()
        val initialWidth = controller.windowState.value.dimensions.width

        provider.emit(
            provider.currentInitialSnapshot.copy(
                window = RawWindowSignal(widthDp = 1024f, heightDp = 768f),
            ),
        )
        advanceUntilIdle()

        assertEquals(initialWidth, controller.windowState.value.dimensions.width)
        assertEquals(WindowSizeClass.COMPACT, controller.windowState.value.widthSizeClass)

        controller.stop()
    }

    @Test
    fun providerExceptionDegradesGracefullyWithoutCrashing() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val provider = FakePlatformObservationProvider().apply {
            failureToThrow = IllegalStateException("Simulated sensor failure")
        }
        val controller = FoldKit.create(
            environment = FoldKitEnvironment(provider = provider, dispatcher = dispatcher),
        )

        controller.start()
        advanceUntilIdle()

        assertEquals(CapabilityStatus.UNAVAILABLE, controller.deviceState.value.capabilities.windowMetrics)
        assertEquals(CapabilityStatus.UNAVAILABLE, controller.deviceState.value.capabilities.foldingPosture)
        assertFalse(controller.windowState.value.isAvailable)

        controller.stop()
    }
}
