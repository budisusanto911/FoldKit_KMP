package dev.foldkit.core

import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.engine.AdaptiveWindowEngine
import dev.foldkit.core.engine.FoldStateReducer
import dev.foldkit.core.engine.StateDiffEventDetector
import dev.foldkit.core.model.AdaptiveWindowState
import dev.foldkit.core.model.CapabilityStatus
import dev.foldkit.core.model.FoldCapabilities
import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldKitEvent
import dev.foldkit.core.model.FoldingState
import dev.foldkit.core.spi.FoldKitEnvironment
import dev.foldkit.core.spi.PlatformSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * Default thread-safe, deduplicating, restartable implementation of [FoldKitController].
 */
class DefaultFoldKitController(
    override val configuration: FoldConfiguration,
    private val environment: FoldKitEnvironment,
) : FoldKitController {

    private val initialSnapshot: PlatformSnapshot = runCatching {
        environment.provider.initialSnapshot(configuration)
    }.getOrElse {
        unavailableFallbackSnapshot()
    }

    private val initialDeviceState: FoldDeviceState = reduceSnapshot(
        snapshot = initialSnapshot,
        previousWindowState = null,
    )

    private val _deviceState = MutableStateFlow(initialDeviceState)
    override val deviceState: StateFlow<FoldDeviceState> = _deviceState.asStateFlow()

    private val _windowState = MutableStateFlow(initialDeviceState.windowState)
    override val windowState: StateFlow<AdaptiveWindowState> = _windowState.asStateFlow()

    private val _foldingState = MutableStateFlow(initialDeviceState.foldingState)
    override val foldingState: StateFlow<FoldingState> = _foldingState.asStateFlow()

    private val _events = MutableSharedFlow<FoldKitEvent>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val events: SharedFlow<FoldKitEvent> = _events.asSharedFlow()

    private val _isRunning = MutableStateFlow(false)
    override val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val stateTransitionScope = MutableStateFlow<CoroutineScope?>(null)
    private val activeJob = MutableStateFlow<Job?>(null)

    override fun start() {
        if (!_isRunning.compareAndSet(expect = false, update = true)) {
            return
        }

        val scope = CoroutineScope(SupervisorJob() + environment.dispatcher)
        stateTransitionScope.value = scope

        val job = scope.launch {
            // Re-read initial snapshot in case the environment became ready between create() and start().
            val freshInitial = runCatching {
                environment.provider.initialSnapshot(configuration)
            }.getOrElse {
                unavailableFallbackSnapshot()
            }
            applySnapshot(freshInitial)

            val shouldObserve = configuration.window.enableResponsiveUpdates ||
                configuration.folding.observePosture ||
                configuration.folding.observeHinge

            if (!shouldObserve) {
                return@launch
            }

            try {
                environment.provider.observe(configuration)
                    .catch { error ->
                        if (error is CancellationException) throw error
                        applySnapshot(unavailableFallbackSnapshot())
                    }
                    .collect { snapshot ->
                        applySnapshot(snapshot)
                    }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Throwable) {
                applySnapshot(unavailableFallbackSnapshot())
            }
        }
        activeJob.value = job
    }

    override fun stop() {
        if (!_isRunning.compareAndSet(expect = true, update = false)) {
            return
        }
        activeJob.getAndSet(null)?.cancel()
        stateTransitionScope.getAndSet(null)?.cancel()
    }

    private fun applySnapshot(snapshot: PlatformSnapshot) {
        while (true) {
            val previous = _deviceState.value
            val frozenWindow = if (!configuration.window.enableResponsiveUpdates && previous.windowState.isAvailable) {
                previous.windowState
            } else {
                null
            }
            val next = reduceSnapshot(snapshot = snapshot, previousWindowState = frozenWindow)
            if (previous == next) {
                return
            }
            if (_deviceState.compareAndSet(expect = previous, update = next)) {
                _windowState.value = next.windowState
                _foldingState.value = next.foldingState
                val diffEvents = StateDiffEventDetector.detectEvents(previous, next)
                for (event in diffEvents) {
                    _events.tryEmit(event)
                }
                return
            }
        }
    }

    private fun reduceSnapshot(
        snapshot: PlatformSnapshot,
        previousWindowState: AdaptiveWindowState?,
    ): FoldDeviceState {
        val windowState = previousWindowState
            ?: AdaptiveWindowEngine.computeWindowState(snapshot.window, configuration.window)
        val foldingState = FoldStateReducer.computeFoldingState(
            signal = snapshot.folding,
            capabilities = snapshot.capabilities,
            configuration = configuration,
        )
        return FoldDeviceState(
            windowState = windowState,
            foldingState = foldingState,
            capabilities = snapshot.capabilities,
            adaptiveMode = configuration.mode,
            effectiveConfiguration = configuration,
            platformName = snapshot.platformName,
        )
    }

    private fun unavailableFallbackSnapshot(): PlatformSnapshot = PlatformSnapshot(
        platformName = environment.provider.platformName,
        window = null,
        folding = null,
        capabilities = FoldCapabilities(
            windowMetrics = CapabilityStatus.UNAVAILABLE,
            windowInsets = CapabilityStatus.UNAVAILABLE,
            orientation = CapabilityStatus.UNAVAILABLE,
            foldingPosture = CapabilityStatus.UNAVAILABLE,
            hingeFeature = CapabilityStatus.UNAVAILABLE,
            hingeAngleSensor = CapabilityStatus.UNAVAILABLE,
            separatingFeature = CapabilityStatus.UNAVAILABLE,
        ),
    )

    private fun <T> MutableStateFlow<T>.getAndSet(newValue: T): T {
        while (true) {
            val current = value
            if (compareAndSet(current, newValue)) {
                return current
            }
        }
    }
}
