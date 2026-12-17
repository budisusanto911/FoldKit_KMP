package dev.foldkit.core

import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldKitEvent
import dev.foldkit.core.model.FoldingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Cancellable subscription handle designed for safe, leak-free consumption from Swift.
 */
interface FoldKitSubscription {
    fun close()
}

private class CoroutineFoldKitSubscription(
    private val scope: CoroutineScope,
    private val job: Job,
) : FoldKitSubscription {
    override fun close() {
        job.cancel()
        scope.cancel()
    }
}

private fun <T> Flow<T>.subscribeOnMain(onEach: (T) -> Unit): FoldKitSubscription {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    val job = scope.launch {
        collect { value ->
            onEach(value)
        }
    }
    return CoroutineFoldKitSubscription(scope = scope, job = job)
}

/**
 * Swift-friendly helpers to observe FoldKit reactive flows on the Main thread.
 */
object FoldKitIosObserverBridge {

    fun observeDeviceState(
        controller: FoldKitController,
        onChange: (FoldDeviceState) -> Unit,
    ): FoldKitSubscription = controller.deviceState.subscribeOnMain(onChange)

    fun observeWindowState(
        controller: FoldKitController,
        onChange: (AdaptiveWindowState) -> Unit,
    ): FoldKitSubscription = controller.windowState.subscribeOnMain(onChange)

    fun observeFoldingState(
        controller: FoldKitController,
        onChange: (FoldingState) -> Unit,
    ): FoldKitSubscription = controller.foldingState.subscribeOnMain(onChange)

    fun observeEvents(
        controller: FoldKitController,
        onEvent: (FoldKitEvent) -> Unit,
    ): FoldKitSubscription = controller.events.subscribeOnMain(onEvent)
}
