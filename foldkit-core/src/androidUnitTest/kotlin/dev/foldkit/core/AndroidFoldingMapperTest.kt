package dev.foldkit.core

import android.graphics.Rect
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowLayoutInfo
import dev.foldkit.core.android.AndroidFoldingMapper
import dev.foldkit.core.model.FoldPosture
import dev.foldkit.core.model.HingeOcclusionType
import dev.foldkit.core.model.HingeOrientation
import dev.foldkit.core.model.foldDp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AndroidFoldingMapperTest {

    @Test
    fun mapsHorizontalHalfOpenedFoldingFeatureToDpBounds() {
        val fakeFeature = FakeFoldingFeature(
            bounds = Rect(0, 800, 1440, 840),
            isSeparating = true,
            occlusionType = FoldingFeature.OcclusionType.FULL,
            orientation = FoldingFeature.Orientation.HORIZONTAL,
            state = FoldingFeature.State.HALF_OPENED,
        )
        val signal = AndroidFoldingMapper.map(
            layoutInfo = WindowLayoutInfo(listOf(fakeFeature)),
            density = 2f,
            hingeAngleDegrees = 110f,
            hasHingeSensor = true,
        )

        assertEquals(FoldPosture.HALF_OPENED, signal.posture)
        assertTrue(signal.isFoldableHardware)
        assertTrue(signal.hasActiveFoldingFeature)
        assertNotNull(signal.hinge)
        assertEquals(HingeOrientation.HORIZONTAL, signal.hinge?.orientation)
        assertEquals(HingeOcclusionType.FULL, signal.hinge?.occlusionType)
        assertEquals(true, signal.hinge?.isSeparating)
        assertEquals(110f, signal.hinge?.angleDegrees)
        assertEquals(0.foldDp, signal.hinge?.bounds?.left)
        assertEquals(400.foldDp, signal.hinge?.bounds?.top)
        assertEquals(720.foldDp, signal.hinge?.bounds?.right)
        assertEquals(420.foldDp, signal.hinge?.bounds?.bottom)
    }

    @Test
    fun mapsVerticalFlatFoldingFeatureWithNoneOcclusion() {
        val fakeFeature = FakeFoldingFeature(
            bounds = Rect(600, 0, 600, 1800),
            isSeparating = false,
            occlusionType = FoldingFeature.OcclusionType.NONE,
            orientation = FoldingFeature.Orientation.VERTICAL,
            state = FoldingFeature.State.FLAT,
        )
        val signal = AndroidFoldingMapper.map(
            layoutInfo = WindowLayoutInfo(listOf(fakeFeature)),
            density = 3f,
            hingeAngleDegrees = null,
            hasHingeSensor = false,
        )

        assertEquals(FoldPosture.FLAT, signal.posture)
        assertEquals(HingeOrientation.VERTICAL, signal.hinge?.orientation)
        assertEquals(HingeOcclusionType.NONE, signal.hinge?.occlusionType)
        assertEquals(false, signal.hinge?.isSeparating)
        assertNull(signal.hinge?.angleDegrees)
        assertEquals(200.foldDp, signal.hinge?.bounds?.left)
        assertEquals(600.foldDp, signal.hinge?.bounds?.bottom)
    }

    @Test
    fun emptyLayoutInfoWithoutSensorReportsUnknownAndNonFoldable() {
        val signal = AndroidFoldingMapper.map(
            layoutInfo = WindowLayoutInfo(emptyList()),
            density = 2f,
            hingeAngleDegrees = null,
            hasHingeSensor = false,
        )

        assertEquals(FoldPosture.UNKNOWN, signal.posture)
        assertFalse(signal.isFoldableHardware)
        assertFalse(signal.hasActiveFoldingFeature)
        assertNull(signal.hinge)
    }

    private class FakeFoldingFeature(
        override val bounds: Rect,
        override val isSeparating: Boolean,
        override val occlusionType: FoldingFeature.OcclusionType,
        override val orientation: FoldingFeature.Orientation,
        override val state: FoldingFeature.State,
    ) : FoldingFeature
}
