# Android Integration Guide

## Dependencies

```kotlin
dependencies {
    implementation("dev.foldkit:foldkit-core:0.1.0-alpha01")
    // Optional ergonomic helpers for ComponentActivity & WindowInsetsCompat:
    implementation("dev.foldkit:foldkit-android:0.1.0-alpha01")
    // Optional Jetpack Compose bridge:
    implementation("dev.foldkit:foldkit-compose:0.1.0-alpha01")
}
```

## View / XML / Headless Activity Usage

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val foldKit = createFoldKit {
            window {
                compactMaxWidth = 600.dp
                mediumMaxWidth = 840.dp
            }
        }

        collectFoldDeviceState(foldKit) { deviceState ->
            if (deviceState.foldingState.isTabletop) {
                showTabletopLayout(deviceState.foldingState.hinge)
            } else {
                showResponsiveLayout(deviceState.windowState.widthSizeClass)
            }
        }
    }
}
```

## Jetpack Compose Usage

```kotlin
@Composable
fun AppRoot() {
    val controller = rememberFoldKitController()

    FoldKitProvider(controller = controller, manageLifecycle = false) {
        val state by rememberFoldKitAdaptiveState()
        AdaptiveWindowBranch(
            windowState = state.windowState,
            compact = { CompactScaffold() },
            medium = { TwoPaneScaffold() },
            expanded = { ThreePaneScaffold() },
        )
    }
}
```

## Lifecycle Safety

- `ComponentActivity.createFoldKit(autoBindLifecycle = true)` automatically invokes `start()` on `ON_START`, `stop()` on `ON_STOP`, and removes itself on `ON_DESTROY`.
- `rememberFoldKitController()` automatically manages `start()`/`stop()` via `DisposableEffect`.
- All Android view listeners, `ComponentCallbacks`, `WindowInfoTracker` flows, and `SensorEventListener`s are released immediately on `stop()`.
