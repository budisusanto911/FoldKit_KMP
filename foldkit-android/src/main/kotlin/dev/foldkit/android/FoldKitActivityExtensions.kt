package dev.foldkit.android

import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dev.foldkit.core.FoldKit
import dev.foldkit.core.FoldKitController
import dev.foldkit.core.bindLifecycle
import dev.foldkit.core.config.FoldConfigurationBuilder
import dev.foldkit.core.create
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldKitEvent
import dev.foldkit.core.model.FoldingState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Creates a [FoldKitController] bound to this [ComponentActivity].
 *
 * When [autoBindLifecycle] is `true` (default), observation starts automatically on `ON_START`,
 * stops on `ON_STOP`, and detaches cleanly on `ON_DESTROY`.
 */
fun ComponentActivity.createFoldKit(
    autoBindLifecycle: Boolean = true,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    config: FoldConfigurationBuilder.() -> Unit = {},
): FoldKitController {
    val controller = FoldKit.create(
        activity = this,
        dispatcher = dispatcher,
        config = config,
    )
    if (autoBindLifecycle) {
        bindFoldKit(controller)
    }
    return controller
}

/**
 * Binds an existing [FoldKitController] to this [LifecycleOwner].
 */
fun LifecycleOwner.bindFoldKit(controller: FoldKitController): DefaultLifecycleObserver {
    return FoldKit.bindLifecycle(lifecycle = lifecycle, controller = controller)
}

/**
 * Lifecycle-aware collector for [FoldKitController.deviceState].
 */
fun LifecycleOwner.collectFoldDeviceState(
    controller: FoldKitController,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onState: (FoldDeviceState) -> Unit,
): Job = lifecycleScope.launch {
    repeatOnLifecycle(minActiveState) {
        controller.deviceState.collect { state ->
            onState(state)
        }
    }
}

/**
 * Lifecycle-aware collector for [FoldKitController.windowState].
 */
fun LifecycleOwner.collectFoldWindowState(
    controller: FoldKitController,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onState: (AdaptiveWindowState) -> Unit,
): Job = lifecycleScope.launch {
    repeatOnLifecycle(minActiveState) {
        controller.windowState.collect { state ->
            onState(state)
        }
    }
}

/**
 * Lifecycle-aware collector for [FoldKitController.foldingState].
 */
fun LifecycleOwner.collectFoldFoldingState(
    controller: FoldKitController,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onState: (FoldingState) -> Unit,
): Job = lifecycleScope.launch {
    repeatOnLifecycle(minActiveState) {
        controller.foldingState.collect { state ->
            onState(state)
        }
    }
}

/**
 * Lifecycle-aware collector for one-shot [FoldKitController.events].
 */
fun LifecycleOwner.collectFoldEvents(
    controller: FoldKitController,
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED,
    onEvent: (FoldKitEvent) -> Unit,
): Job = lifecycleScope.launch {
    repeatOnLifecycle(minActiveState) {
        controller.events.collect { event ->
            onEvent(event)
        }
    }
}
