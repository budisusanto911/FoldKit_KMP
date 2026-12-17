package dev.foldkit.core

import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldKitEvent
import dev.foldkit.core.model.FoldingState
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Primary reactive handle for observing window metrics, foldable posture, hinge metadata,
 * and platform capabilities.
 *
 * Lifecycle methods [start] and [stop] are strictly idempotent and safe to call repeatedly.
 */
interface FoldKitController {
    val configuration: FoldConfiguration
    val deviceState: StateFlow<FoldDeviceState>
    val windowState: StateFlow<AdaptiveWindowState>
    val foldingState: StateFlow<FoldingState>
    val events: SharedFlow<FoldKitEvent>
    val isRunning: StateFlow<Boolean>

    fun start()
    fun stop()
}
