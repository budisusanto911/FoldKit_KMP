package dev.foldkit.core

import dev.foldkit.core.config.WindowBreakpoints
import dev.foldkit.core.config.WindowConfig
import dev.foldkit.core.engine.AdaptiveWindowEngine
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.WindowOrientation
import dev.foldkit.core.model.WindowSizeClass
import dev.foldkit.core.model.foldDp
import dev.foldkit.core.spi.RawWindowSignal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdaptiveWindowEngineTest {

    @Test
    fun widthSizeClassRespectsExactDefaultBoundaries() {
        val bp = WindowBreakpoints.DEFAULT
        assertEquals(
            WindowSizeClass.COMPACT,
            AdaptiveWindowEngine.classifySizeClass(599.9f.foldDp, bp.compactMaxWidth, bp.mediumMaxWidth),
        )
        assertEquals(
            WindowSizeClass.MEDIUM,
            AdaptiveWindowEngine.classifySizeClass(600.0f.foldDp, bp.compactMaxWidth, bp.mediumMaxWidth),
        )
        assertEquals(
            WindowSizeClass.MEDIUM,
            AdaptiveWindowEngine.classifySizeClass(839.9f.foldDp, bp.compactMaxWidth, bp.mediumMaxWidth),
        )
        assertEquals(
            WindowSizeClass.EXPANDED,
            AdaptiveWindowEngine.classifySizeClass(840.0f.foldDp, bp.compactMaxWidth, bp.mediumMaxWidth),
        )
    }

    @Test
    fun heightSizeClassRespectsExactDefaultBoundaries() {
        val bp = WindowBreakpoints.DEFAULT
        assertEquals(
            WindowSizeClass.COMPACT,
            AdaptiveWindowEngine.classifySizeClass(479.9f.foldDp, bp.compactMaxHeight, bp.mediumMaxHeight),
        )
        assertEquals(
            WindowSizeClass.MEDIUM,
            AdaptiveWindowEngine.classifySizeClass(480.0f.foldDp, bp.compactMaxHeight, bp.mediumMaxHeight),
        )
        assertEquals(
            WindowSizeClass.MEDIUM,
            AdaptiveWindowEngine.classifySizeClass(899.9f.foldDp, bp.compactMaxHeight, bp.mediumMaxHeight),
        )
        assertEquals(
            WindowSizeClass.EXPANDED,
            AdaptiveWindowEngine.classifySizeClass(900.0f.foldDp, bp.compactMaxHeight, bp.mediumMaxHeight),
        )
    }

    @Test
    fun computeWindowStateSubtractsInsetsAndClassifiesOrientation() {
        val state = AdaptiveWindowEngine.computeWindowState(
            signal = RawWindowSignal(
                widthDp = 900f,
                heightDp = 600f,
                density = 2f,
                widthPx = 1800,
                heightPx = 1200,
                insetsTopDp = 24f,
                insetsBottomDp = 16f,
                insetsLeftDp = 10f,
                insetsRightDp = 10f,
                insetsAvailable = true,
                isMultiWindow = true,
            ),
            config = WindowConfig.DEFAULT,
        )

        assertTrue(state.isAvailable)
        assertEquals(WindowSizeClass.EXPANDED, state.widthSizeClass)
        assertEquals(WindowSizeClass.MEDIUM, state.heightSizeClass)
        assertEquals(WindowOrientation.LANDSCAPE, state.orientation)
        assertEquals(880.foldDp, state.dimensions.availableWidth)
        assertEquals(560.foldDp, state.dimensions.availableHeight)
        assertEquals(true, state.isMultiWindow)
    }

    @Test
    fun squareAspectRatioWithinToleranceIsClassifiedAsSquare() {
        val state = AdaptiveWindowEngine.computeWindowState(
            signal = RawWindowSignal(widthDp = 700f, heightDp = 680f),
            config = WindowConfig.DEFAULT,
        )
        assertEquals(WindowOrientation.SQUARE, state.orientation)
    }

    @Test
    fun unavailableSignalReturnsUnknownWindowState() {
        val state = AdaptiveWindowEngine.computeWindowState(signal = null, config = WindowConfig.DEFAULT)
        assertEquals(AdaptiveWindowState.UNKNOWN, state)
        assertFalse(state.isAvailable)
        assertEquals(FoldDp.ZERO, state.dimensions.width)
    }
}
