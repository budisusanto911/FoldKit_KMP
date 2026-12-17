package dev.foldkit.compose

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.foldDp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FoldDpComposeExtensionsTest {

    @Test
    fun foldDpAndComposeDpConvertCleanly() {
        assertEquals(600.dp, 600.foldDp.toComposeDp())
        assertEquals(840.5f.foldDp, 840.5f.dp.toFoldDp())
        assertEquals(0.dp, FoldDp.ZERO.toComposeDp())
        assertEquals(FoldDp.ZERO, 0.dp.toFoldDp())
    }

    @Test
    fun unspecifiedValuesRoundTripSafely() {
        assertEquals(Dp.Unspecified, FoldDp.UNSPECIFIED.toComposeDp())
        assertFalse(Dp.Unspecified.toFoldDp().isSpecified)
    }
}
