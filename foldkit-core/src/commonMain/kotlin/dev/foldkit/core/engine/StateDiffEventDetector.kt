package dev.foldkit.core.engine

import dev.foldkit.core.model.FoldDeviceState
import dev.foldkit.core.model.FoldKitEvent

/**
 * Computes the minimal, deterministic sequence of [FoldKitEvent] transitions between
 * two distinct [FoldDeviceState] snapshots.
 */
object StateDiffEventDetector {

    fun detectEvents(
        previous: FoldDeviceState,
        current: FoldDeviceState,
    ): List<FoldKitEvent> {
        if (previous == current) return emptyList()

        val events = ArrayList<FoldKitEvent>(6)

        if (previous.windowState.widthSizeClass != current.windowState.widthSizeClass) {
            events += FoldKitEvent.WindowSizeClassChanged(
                previous = previous.windowState.widthSizeClass,
                current = current.windowState.widthSizeClass,
            )
        }

        if (previous.windowState.dimensions != current.windowState.dimensions) {
            events += FoldKitEvent.WindowDimensionsChanged(
                previous = previous.windowState.dimensions,
                current = current.windowState.dimensions,
            )
        }

        if (previous.windowState.orientation != current.windowState.orientation) {
            events += FoldKitEvent.OrientationChanged(
                previous = previous.windowState.orientation,
                current = current.windowState.orientation,
            )
        }

        if (previous.foldingState.posture != current.foldingState.posture) {
            events += FoldKitEvent.PostureChanged(
                previous = previous.foldingState.posture,
                current = current.foldingState.posture,
            )
        }

        if (previous.foldingState.hinge != current.foldingState.hinge) {
            events += FoldKitEvent.HingeChanged(
                previous = previous.foldingState.hinge,
                current = current.foldingState.hinge,
            )
        }

        if (previous.capabilities != current.capabilities) {
            events += FoldKitEvent.CapabilitiesChanged(
                previous = previous.capabilities,
                current = current.capabilities,
            )
        }

        return events
    }
}
