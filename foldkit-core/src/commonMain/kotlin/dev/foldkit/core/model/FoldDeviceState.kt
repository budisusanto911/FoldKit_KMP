package dev.foldkit.core.model

import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.config.FoldConfiguration

/**
 * Top-level immutable composite state emitted by [dev.foldkit.core.FoldKitController].
 */
data class FoldDeviceState(
    val windowState: AdaptiveWindowState,
    val foldingState: FoldingState,
    val capabilities: FoldCapabilities,
    val adaptiveMode: AdaptiveMode,
    val effectiveConfiguration: FoldConfiguration,
    val platformName: String,
)
