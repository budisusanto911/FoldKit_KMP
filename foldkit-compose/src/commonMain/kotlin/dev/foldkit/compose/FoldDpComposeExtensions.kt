package dev.foldkit.compose

import androidx.compose.ui.unit.Dp
import dev.foldkit.core.model.FoldDp

/**
 * Converts headless [FoldDp] to Compose [Dp].
 */
fun FoldDp.toComposeDp(): Dp = if (isSpecified) Dp(value) else Dp.Unspecified

/**
 * Converts Compose [Dp] to headless [FoldDp].
 */
fun Dp.toFoldDp(): FoldDp = if (this == Dp.Unspecified) FoldDp.UNSPECIFIED else FoldDp(value)
