package dev.foldkit.core

import dev.foldkit.core.config.ConfigurationResolver
import dev.foldkit.core.config.FallbackPolicy
import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.engine.FoldStateReducer
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldBounds
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOcclusionType
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.model.foldDp
import dev.foldkit.core.spi.RawFoldingSignal
import dev.foldkit.core.spi.RawHingeSignal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FoldStateReducerTest {

    private val foldableCapabilities = FoldCapabilities(
        windowMetrics = CapabilityStatus.SUPPORTED,
        windowInsets = CapabilityStatus.SUPPORTED,
        orientation = CapabilityStatus.SUPPORTED,
        foldingPosture = CapabilityStatus.SUPPORTED,
        hingeFeature = CapabilityStatus.SUPPORTED,
        hingeAngleSensor = CapabilityStatus.SUPPORTED,
        separatingFeature = CapabilityStatus.SUPPORTED,
    )

    @Test
    fun horizontalHalfOpenedIsDetectedAsTabletopPosture() {
        val state = FoldStateReducer.computeFoldingState(
            signal = RawFoldingSignal(
                posture = FoldPosture.HALF_OPENED,
                isFoldableHardware = true,
                hasActiveFoldingFeature = true,
                hinge = RawHingeSignal(
                    orientation = HingeOrientation.HORIZONTAL,
                    bounds = FoldBounds(0.foldDp, 400.foldDp, 720.foldDp, 412.foldDp),
                    angleDegrees = 105f,
                    isSeparating = true,
                    occlusionType = HingeOcclusionType.NONE,
                ),
            ),
            capabilities = foldableCapabilities,
            configuration = FoldConfiguration.DEFAULT,
        )

        assertEquals(FoldPosture.HALF_OPENED, state.posture)
        assertTrue(state.isFoldable)
        assertTrue(state.hasActiveFoldingFeature)
        assertTrue(state.isTabletop)
        assertFalse(state.isBookPosture)
        assertNotNull(state.hinge)
        assertEquals(105f, state.hinge?.angleDegrees)
        assertTrue(state.hinge?.isSeparating == true)
    }

    @Test
    fun verticalHalfOpenedIsDetectedAsBookPosture() {
        val state = FoldStateReducer.computeFoldingState(
            signal = RawFoldingSignal(
                posture = FoldPosture.HALF_OPENED,
                isFoldableHardware = true,
                hasActiveFoldingFeature = true,
                hinge = RawHingeSignal(
                    orientation = HingeOrientation.VERTICAL,
                    isSeparating = true,
                    occlusionType = HingeOcclusionType.FULL,
                ),
            ),
            capabilities = foldableCapabilities,
            configuration = FoldConfiguration.DEFAULT,
        )

        assertTrue(state.isBookPosture)
        assertFalse(state.isTabletop)
    }

    @Test
    fun hingeAngleDerivesFoldedAndFlatPosturesWhenSensorEnabled() {
        val foldedState = FoldStateReducer.computeFoldingState(
            signal = RawFoldingSignal(
                posture = FoldPosture.UNKNOWN,
                isFoldableHardware = true,
                hinge = RawHingeSignal(angleDegrees = 12f),
            ),
            capabilities = foldableCapabilities,
            configuration = FoldConfiguration.DEFAULT,
        )
        assertEquals(FoldPosture.FOLDED, foldedState.posture)

        val flatState = FoldStateReducer.computeFoldingState(
            signal = RawFoldingSignal(
                posture = FoldPosture.UNKNOWN,
                isFoldableHardware = true,
                hinge = RawHingeSignal(angleDegrees = 178f),
            ),
            capabilities = foldableCapabilities,
            configuration = FoldConfiguration.DEFAULT,
        )
        assertEquals(FoldPosture.FLAT, flatState.posture)
    }

    @Test
    fun disablingHingeAngleAndSeparatingFeatureRespectsConfiguration() {
        val config = ConfigurationResolver.resolve(
            block = {
                folding {
                    observeHingeAngle = false
                    respectSeparatingFeature = false
                }
            },
        )
        val state = FoldStateReducer.computeFoldingState(
            signal = RawFoldingSignal(
                posture = FoldPosture.HALF_OPENED,
                isFoldableHardware = true,
                hasActiveFoldingFeature = true,
                hinge = RawHingeSignal(
                    orientation = HingeOrientation.HORIZONTAL,
                    angleDegrees = 10f,
                    isSeparating = true,
                ),
            ),
            capabilities = foldableCapabilities,
            configuration = config,
        )

        assertEquals(FoldPosture.HALF_OPENED, state.posture)
        assertNull(state.hinge?.angleDegrees)
        assertFalse(state.hinge?.isSeparating == true)
    }

    @Test
    fun fallbackPoliciesDifferHonestlyOnNonFoldableDevices() {
        val graceful = FoldStateReducer.computeFoldingState(
            signal = null,
            capabilities = FoldCapabilities.ALL_UNSUPPORTED,
            configuration = FoldConfiguration.DEFAULT,
        )
        assertEquals(FoldPosture.UNKNOWN, graceful.posture)
        assertFalse(graceful.isFoldable)
        assertNull(graceful.hinge)

        val assumeFlat = FoldStateReducer.computeFoldingState(
            signal = null,
            capabilities = FoldCapabilities.ALL_UNSUPPORTED,
            configuration = ConfigurationResolver.resolve(
                block = { fallbackPolicy = FallbackPolicy.ASSUME_FLAT_STANDARD },
            ),
        )
        assertEquals(FoldPosture.FLAT, assumeFlat.posture)
        assertFalse(assumeFlat.isFoldable)
        assertFalse(assumeFlat.hasActiveFoldingFeature)
        assertNull(assumeFlat.hinge)
    }
}
