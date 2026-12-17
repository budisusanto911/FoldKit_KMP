# Changelog

All notable changes to FoldKit will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0-alpha01] - 2026-12-17

### Added
- **`foldkit-core` (KMP Headless Core):**
  - Immutable models (`FoldDp`, `AdaptiveWindowState`, `WindowDimensions`, `WindowInsets`, `FoldingState`, `HingeInfo`, `FoldBounds`, `FoldCapabilities`, `FoldDeviceState`, `FoldKitEvent`).
  - Dual adaptive mode (`AdaptiveMode.DEFAULT` & `AdaptiveMode.CUSTOM`) with DSL builder, partial overrides, fail-fast breakpoint validation, and 3-tier `ConfigurationResolver`.
  - Pure `AdaptiveWindowEngine`, `FoldStateReducer`, `StateDiffEventDetector`, and thread-safe deduplicating `DefaultFoldKitController`.
  - Android engine backed by Jetpack `WindowInfoTracker`, `WindowMetricsCalculator`, `Sensor.TYPE_HINGE_ANGLE` (API 30+), and `DefaultLifecycleObserver`.
  - iOS engine backed by `UIWindowScene` / `UIWindow` bounds, `safeAreaInsets`, live resize observer view, honest `UNSUPPORTED` folding capability reporting, and `FoldKitSubscription` Swift helpers.
- **`foldkit-android`:** `ComponentActivity.createFoldKit`, `LifecycleOwner.bindFoldKit`, lifecycle-aware flow collectors, and `WindowInsetsCompat` helpers.
- **`foldkit-compose`:** `LocalFoldKitController`, `FoldKitProvider`, `rememberFoldKitController`, `rememberFoldKitAdaptiveState`, `FoldDp.toComposeDp()`, `AdaptiveWindowBranch`, and `FoldableAwareLayout`.
- **`foldkit-swiftui`:** Swift Package with `@MainActor FoldKitObserver`, SwiftUI environment/lifecycle modifiers, and `AdaptiveWindowBranch`.
- **Samples & Docs:** `samples/android-compose` (with clearly labeled developer simulation mode), `samples/ios-swiftui`, full `docs/` suite, and GitHub Actions CI/release workflows.
