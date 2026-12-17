# FoldKit API Reference

## Core Entrypoints (`dev.foldkit.core`)

| Symbol | Platform | Description |
|---|---|---|
| `FoldKit.create(config)` | Common | Creates a `FoldKitController` using the platform's default environment. |
| `FoldKit.create(environment, config)` | Common | Creates a `FoldKitController` with an explicit `FoldKitEnvironment` (useful for DI and unit testing). |
| `FoldKit.create(activity, dispatcher, config)` | Android | Creates an `Activity`-bound controller observing live window metrics, insets, and folding features. |
| `FoldKit.bindLifecycle(lifecycle, controller)` | Android | Attaches `AndroidFoldKitLifecycleBinding` (`ON_START` → `start()`, `ON_STOP`/`ON_DESTROY` → `stop()`). |
| `FoldKit.create(window, dispatcher, config)` | iOS | Creates a `UIWindow`-bound controller (or active foreground scene key window when `window == null`). |
| `FoldKitIosFactory` | iOS / Swift | Swift-friendly factory (`createDefault`, `createCustom`). |
| `FoldKitIosObserverBridge` | iOS / Swift | Main-thread `FoldKitSubscription` wrappers for `deviceState`, `windowState`, `foldingState`, and `events`. |

## `FoldKitController`

```kotlin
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
```

## Immutable Models (`dev.foldkit.core.model`)

- `FoldDp`: `@JvmInline value class FoldDp(val value: Float)` (`ZERO`, `UNSPECIFIED`, `Int.foldDp`).
- `AdaptiveWindowState`: `dimensions`, `widthSizeClass`, `heightSizeClass`, `orientation`, `insets`, `isMultiWindow`, `isAvailable`.
- `FoldingState`: `posture` (`FLAT`, `HALF_OPENED`, `FOLDED`, `UNKNOWN`), `isFoldable`, `hasActiveFoldingFeature`, `hinge: HingeInfo?`, `isTabletop`, `isBookPosture`.
- `HingeInfo`: `orientation` (`HORIZONTAL`, `VERTICAL`, `UNKNOWN`), `bounds: FoldBounds?`, `angleDegrees: Float?`, `isSeparating`, `occlusionType` (`NONE`, `FULL`, `UNKNOWN`).
- `FoldCapabilities`: Per-signal `CapabilityStatus` (`SUPPORTED`, `UNSUPPORTED`, `UNAVAILABLE`, `UNKNOWN`).
- `FoldDeviceState`: Composite snapshot combining `windowState`, `foldingState`, `capabilities`, `adaptiveMode`, `effectiveConfiguration`, and `platformName`.
- `FoldKitEvent`: Sealed one-shot transitions (`WindowSizeClassChanged`, `WindowDimensionsChanged`, `OrientationChanged`, `PostureChanged`, `HingeChanged`, `CapabilitiesChanged`).

## Optional Modules

- **`foldkit-android`**: `ComponentActivity.createFoldKit(...)`, `LifecycleOwner.bindFoldKit(...)`, `collectFoldDeviceState(...)`, `View.readFoldWindowInsetsCompat()`, `View.observeFoldWindowInsetsCompat(...)`.
- **`foldkit-compose`**: `LocalFoldKitController`, `FoldKitProvider`, `rememberFoldKitController`, `rememberFoldKitAdaptiveState`, `rememberFoldKitWindowState`, `rememberFoldKitFoldingState`, `FoldDp.toComposeDp()`, `Dp.toFoldDp()`, `AdaptiveWindowBranch`, `FoldableAwareLayout`.
- **`foldkit-swiftui`**: `FoldKitObserver`, `.foldKitLifecycle(...)`, `.provideFoldKit(...)`, `EnvironmentValues.foldKitObserver`, `AdaptiveWindowBranch`.
