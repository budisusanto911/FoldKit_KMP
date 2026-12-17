package dev.foldkit.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.foldkit.core.FoldKit
import dev.foldkit.core.FoldKitController
import dev.foldkit.core.config.FoldConfigurationBuilder

@Composable
internal actual fun rememberPlatformFoldKitController(
    key: Any?,
    config: FoldConfigurationBuilder.() -> Unit,
): FoldKitController = remember(key) {
    FoldKit.create(config = config)
}
