package dev.foldkit.compose

import androidx.compose.runtime.Composable
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.HingeInfo
import dev.foldkit.core.model.WindowSizeClass

/**
 * Non-opinionated responsive branching utility.
 *
 * Delegates rendering completely to caller-provided composable lambdas with zero Material
 * or navigation lock-in. Missing [medium] or [expanded] slots fall back to the nearest
 * narrower slot.
 */
@Composable
fun AdaptiveWindowBranch(
    windowState: AdaptiveWindowState,
    compact: @Composable (AdaptiveWindowState) -> Unit,
    medium: (@Composable (AdaptiveWindowState) -> Unit)? = null,
    expanded: (@Composable (AdaptiveWindowState) -> Unit)? = null,
) {
    when (windowState.widthSizeClass) {
        WindowSizeClass.COMPACT -> compact(windowState)
        WindowSizeClass.MEDIUM -> (medium ?: compact)(windowState)
        WindowSizeClass.EXPANDED -> (expanded ?: medium ?: compact)(windowState)
    }
}

/**
 * Non-opinionated foldable-aware slot passing the full immutable [FoldDeviceState]
 * and active [HingeInfo] (if present) directly to your own UI hierarchy.
 */
@Composable
fun FoldableAwareLayout(
    deviceState: FoldDeviceState,
    content: @Composable (state: FoldDeviceState, hinge: HingeInfo?) -> Unit,
) {
    content(deviceState, deviceState.foldingState.hinge)
}
