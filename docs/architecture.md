# FoldKit Architecture

FoldKit is designed around three strict architectural invariants:

1. **Headless Core (`foldkit-core/commonMain`)**: Zero UI framework dependencies. Only `kotlinx-coroutines-core` is required.
2. **Capability-Aware Platform Adapters**: Platform engines (`androidMain`, `iosMain`, `jvmMain`) translate native signals into immutable `PlatformSnapshot`s through the `PlatformObservationProvider` SPI without leaking platform types into shared code.
3. **Optional UI Bridges**: `foldkit-android`, `foldkit-compose`, and `foldkit-swiftui` consume `FoldKitController` cleanly while leaving 100% of visual design and navigation in the developer's hands.

## Data Flow

```mermaid
flowchart LR
    Platform["Platform Signals\n(WindowMetrics, WindowInfoTracker, Sensor, UIWindow)"]
    SPI["PlatformObservationProvider\n(PlatformSnapshot Flow)"]
    WinEng["AdaptiveWindowEngine\n(Breakpoints, Orientation, Insets)"]
    FoldRed["FoldStateReducer\n(Posture, Tabletop/Book, Fallback)"]
    Ctrl["DefaultFoldKitController\n(CAS Lifecycle, Deduplication, Diff Events)"]
    UI["Consumers\n(Headless ViewModel, Compose, SwiftUI)"]

    Platform --> SPI
    SPI --> WinEng --> Ctrl
    SPI --> FoldRed --> Ctrl
    Ctrl --> UI
```

## Key Design Decisions

- **`FoldDp` Value Class**: Avoids depending on `androidx.compose.ui.unit.Dp` inside `foldkit-core`. Inside the configuration DSL, scoped `Int.dp` / `Float.dp` literals work cleanly without clashing with Compose `dp` imports.
- **Lock-Free Idempotent Lifecycle**: `DefaultFoldKitController` uses `MutableStateFlow.compareAndSet` transitions so `start()`, `stop()`, and restart sequences are thread-safe across JVM, Android, and Kotlin/Native iOS without external atomic libraries.
- **Deduplication & Deterministic Events**: Identical snapshots never trigger redundant `StateFlow` or `SharedFlow` emissions. `StateDiffEventDetector` emits only the specific `FoldKitEvent` transitions that changed.
