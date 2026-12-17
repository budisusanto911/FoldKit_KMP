# FoldKit

> **Default Adaptive, Developer Controlled. Headless Core. Complete UI Freedom.**

FoldKit is a headless Kotlin Multiplatform (KMP) library for adaptive window classification, responsive layout state, and honest foldable device capability detection across **Android**, **iOS / iPadOS**, and **JVM**.

## Why FoldKit?

- **Headless Core (`foldkit-core`):** Pure Kotlin Multiplatform with zero UI framework dependencies (`kotlinx-coroutines-core` only in `commonMain`).
- **Dual Adaptive Mode:** Works out of the box with Material-aligned breakpoints (`600dp` / `840dp`) in **Default Mode**, or supports partial/full developer overrides in **Custom Mode** with deterministic priority (`Explicit Developer Config > FoldKit Default > Platform Fallback`).
- **Honest Capability Reporting:** Never fabricates hardware state or hardcodes device models. Missing sensors or OS APIs (such as folding posture on iOS or non-foldable phones) are reported transparently as `UNSUPPORTED` / `UNAVAILABLE` with `FoldPosture.UNKNOWN`.
- **Complete UI Freedom:** Optional integration modules (`foldkit-android`, `foldkit-compose`, `foldkit-swiftui`) bind lifecycle and reactive flows without imposing navigation frameworks, Material themes, or widget lock-in.

## Screenshots (`samples/android-compose`)

| Live Hardware (Default Mode — Compact) | Custom Mode (Medium 2-Pane Split) | Tabletop Posture (Half-Opened Horizontal) |
|---|---|---|
| ![Live Default Mode](docs/screenshots/foldkit-live-default.png) | ![Custom Medium 2-Pane](docs/screenshots/foldkit-custom-medium.png) | ![Tabletop Half-Opened](docs/screenshots/foldkit-sim-tabletop.png) |

## Architecture

```mermaid
flowchart TD
    Core["foldkit-core (Headless KMP)\nModels, DSL, AdaptiveWindowEngine, FoldStateReducer, Controller"]
    AndroidEng["androidMain Engine\nWindowInfoTracker, WindowMetricsCalculator, Sensor.TYPE_HINGE_ANGLE"]
    IosEng["iosMain Engine\nUIWindowScene, UIWindow bounds, safeAreaInsets, Swift Bridge"]
    AndroidExt["foldkit-android (Optional)\nComponentActivity, LifecycleOwner, WindowInsetsCompat"]
    Compose["foldkit-compose (Optional KMP)\nCompositionLocal, rememberFoldKitAdaptiveState, AdaptiveWindowBranch"]
    SwiftUI["foldkit-swiftui (Optional SPM)\nFoldKitObserver (@MainActor ObservableObject), View Modifiers"]

    Core --> AndroidEng
    Core --> IosEng
    Core --> AndroidExt
    Core --> Compose
    Core --> SwiftUI
```

## Platform Compatibility Matrix

| Capability | Android (API 24–29) | Android (API 30+) | iOS / iPadOS (14.0+) | JVM (Headless) |
|---|---|---|---|---|
| Window Metrics (`FoldDp`) | `SUPPORTED` (Activity) | `SUPPORTED` (Activity) | `SUPPORTED` (`UIWindow`) | `UNAVAILABLE` |
| Window Insets / Safe Area | `SUPPORTED` (legacy / `WindowInsetsCompat`) | `SUPPORTED` (`WindowInsets.Type`) | `SUPPORTED` (`safeAreaInsets`) | `UNAVAILABLE` |
| Window Orientation | `SUPPORTED` | `SUPPORTED` | `SUPPORTED` | `UNAVAILABLE` |
| Multi-Window / Split View | `SUPPORTED` | `SUPPORTED` | `SUPPORTED` (iPad Split View / Stage Manager) | `UNAVAILABLE` |
| Folding Posture (`FoldingFeature`) | `SUPPORTED` (when feature present) | `SUPPORTED` (when feature present) | `UNSUPPORTED` | `UNSUPPORTED` |
| Hinge Feature & Bounds | `SUPPORTED` (when feature present) | `SUPPORTED` (when feature present) | `UNSUPPORTED` | `UNSUPPORTED` |
| Hinge Angle Sensor | `UNSUPPORTED` | `SUPPORTED` (if hardware sensor present) | `UNSUPPORTED` | `UNSUPPORTED` |

## Modules

| Module | Artifact | Description |
|---|---|---|
| `foldkit-core` | `dev.foldkit:foldkit-core:0.1.0-alpha01` | Headless KMP adaptive engine & platform adapters |
| `foldkit-android` | `dev.foldkit:foldkit-android:0.1.0-alpha01` | Optional Android `ComponentActivity` & `WindowInsetsCompat` ergonomics |
| `foldkit-compose` | `dev.foldkit:foldkit-compose:0.1.0-alpha01` | Optional Compose Multiplatform / Jetpack Compose bridge |
| `foldkit-swiftui` | Swift Package (`FoldKitSwiftUI`) | Optional SwiftUI `ObservableObject` & view modifiers |

## Quick Start

### 1. Default Mode (Headless Android)

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val foldKit = createFoldKit() // auto-binds Lifecycle ON_START / ON_STOP / ON_DESTROY
        collectFoldDeviceState(foldKit) { state ->
            println("Width class: ${state.windowState.widthSizeClass}, posture: ${state.foldingState.posture}")
        }
    }
}
```

### 2. Custom Mode (Partial Overrides)

```kotlin
val controller = FoldKit.create(activity) {
    window {
        compactMaxWidth = 540.dp
        mediumMaxWidth = 900.dp
    }
    folding {
        observeHingeAngle = false
    }
    fallbackPolicy = FallbackPolicy.ASSUME_FLAT_STANDARD
}
```

### 3. Jetpack Compose / Compose Multiplatform

```kotlin
@Composable
fun MyScreen() {
    val state by rememberFoldKitAdaptiveState()

    AdaptiveWindowBranch(
        windowState = state.windowState,
        compact = { SinglePaneContent() },
        medium = { TwoPaneContent() },
        expanded = { ThreePaneContent() },
    )
}
```

### 4. SwiftUI (iOS / iPadOS)

```swift
struct MyAdaptiveView: View {
    @StateObject private var observer = FoldKitObserver()

    var body: some View {
        AdaptiveWindowBranch(
            windowState: observer.windowState,
            compact: { _ in CompactView() },
            medium: { _ in MediumView() },
            expanded: { _ in ExpandedView() }
        )
        .provideFoldKit(observer)
    }
}
```

## Documentation

- [Architecture Overview](docs/architecture.md)
- [API Reference](docs/api-reference.md)
- [Platform Support & Capability Matrix](docs/platform-support.md)
- [Android Integration Guide](docs/android-integration.md)
- [iOS & SwiftUI Integration Guide](docs/ios-integration.md)
- [Customization & Dual Adaptive Mode](docs/customization.md)
- [Troubleshooting](docs/troubleshooting.md)

## Known Limitations

- **iOS Folding APIs:** Apple's public iOS/iPadOS SDK does not provide universal foldable hinge or posture APIs. FoldKit reports these honestly as `CapabilityStatus.UNSUPPORTED` and `FoldPosture.UNKNOWN` while providing full window-size-class and iPad Split View / Stage Manager support.
- **Android Hinge Angle:** `Sensor.TYPE_HINGE_ANGLE` requires Android API 30+ and supporting hardware; when unavailable, `hinge.angleDegrees` is `null`.
- **iOS Binary Builds:** Building `FoldKitCore.xcframework` and executing `iosSimulatorArm64Test` requires macOS with full Xcode installed (automated in `.github/workflows/ci.yml`).

## Roadmap

- Desktop (Compose Desktop / macOS / Windows) window provider module.
- Publishing official artifacts to Maven Central & Swift Package Index release bundles.
- Optional animated hinge-avoidance geometry helpers for multi-pane layouts.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).
