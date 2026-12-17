package dev.foldkit.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.staticCompositionLocalOf
import dev.foldkit.core.FoldKitController
import dev.foldkit.core.config.FoldConfigurationBuilder
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldingState

/**
 * Optional [CompositionLocal] supplying an active [FoldKitController] down the composition tree.
 */
val LocalFoldKitController = staticCompositionLocalOf<FoldKitController?> { null }

/**
 * Provides [controller] to descendant composables via [LocalFoldKitController].
 *
 * When [manageLifecycle] is `true`, [FoldKitController.start] is called when entering
 * composition and [FoldKitController.stop] is called when leaving.
 */
@Composable
fun FoldKitProvider(
    controller: FoldKitController,
    manageLifecycle: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (manageLifecycle) {
        DisposableEffect(controller) {
            controller.start()
            onDispose {
                controller.stop()
            }
        }
    }
    CompositionLocalProvider(LocalFoldKitController provides controller) {
        content()
    }
}

/**
 * Creates and remembers a platform-appropriate [FoldKitController] whose lifecycle is
 * automatically managed by the composition.
 */
@Composable
fun rememberFoldKitController(
    key: Any? = Unit,
    autoManageLifecycle: Boolean = true,
    config: FoldConfigurationBuilder.() -> Unit = {},
): FoldKitController {
    val controller = rememberPlatformFoldKitController(key = key, config = config)
    if (autoManageLifecycle) {
        DisposableEffect(controller) {
            controller.start()
            onDispose {
                controller.stop()
            }
        }
    }
    return controller
}

/**
 * Observes the complete [FoldDeviceState] from the given [controller], or [LocalFoldKitController],
 * or a newly remembered default controller if neither is provided.
 */
@Composable
fun rememberFoldKitAdaptiveState(
    controller: FoldKitController? = null,
): State<FoldDeviceState> {
    val resolved = resolveController(controller)
    return resolved.deviceState.collectAsState()
}

/**
 * Observes [AdaptiveWindowState] reactively inside Compose.
 */
@Composable
fun rememberFoldKitWindowState(
    controller: FoldKitController? = null,
): State<AdaptiveWindowState> {
    val resolved = resolveController(controller)
    return resolved.windowState.collectAsState()
}

/**
 * Observes [FoldingState] reactively inside Compose.
 */
@Composable
fun rememberFoldKitFoldingState(
    controller: FoldKitController? = null,
): State<FoldingState> {
    val resolved = resolveController(controller)
    return resolved.foldingState.collectAsState()
}

@Composable
private fun resolveController(explicit: FoldKitController?): FoldKitController {
    if (explicit != null) return explicit
    val local = LocalFoldKitController.current
    if (local != null) return local
    return rememberFoldKitController()
}

@Composable
internal expect fun rememberPlatformFoldKitController(
    key: Any?,
    config: FoldConfigurationBuilder.() -> Unit,
): FoldKitController
