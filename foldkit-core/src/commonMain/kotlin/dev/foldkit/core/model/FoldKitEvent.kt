package dev.foldkit.core.model

/**
 * One-shot reactive transition events emitted by [dev.foldkit.core.FoldKitController.events].
 */
sealed interface FoldKitEvent {

    data class WindowSizeClassChanged(
        val previous: WindowSizeClass,
        val current: WindowSizeClass,
    ) : FoldKitEvent

    data class WindowDimensionsChanged(
        val previous: WindowDimensions,
        val current: WindowDimensions,
    ) : FoldKitEvent

    data class OrientationChanged(
        val previous: WindowOrientation,
        val current: WindowOrientation,
    ) : FoldKitEvent

    data class PostureChanged(
        val previous: FoldPosture,
        val current: FoldPosture,
    ) : FoldKitEvent

    data class HingeChanged(
        val previous: HingeInfo?,
        val current: HingeInfo?,
    ) : FoldKitEvent

    data class CapabilitiesChanged(
        val previous: FoldCapabilities,
        val current: FoldCapabilities,
    ) : FoldKitEvent
}
