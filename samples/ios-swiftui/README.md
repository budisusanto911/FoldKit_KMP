# FoldKit iOS SwiftUI Sample

This sample demonstrates consuming `FoldKitSwiftUI` (backed by the `FoldKitCore` KMP XCFramework) inside a SwiftUI iOS / iPadOS app.

## Features Demonstrated
- **Default Mode** (`600pt` / `840pt`) vs **Custom Mode** (`520pt` / `780pt`) live switching.
- Real-time `UIWindow` bounds, safe-area insets, orientation, and iPad Split View / Stage Manager resizing.
- Non-opinionated `AdaptiveWindowBranch` driving 1-pane, 2-pane, and 3-pane SwiftUI layouts.
- Transparent, honest capability reporting (`UNSUPPORTED` for folding/hinge APIs on iOS).

## Building on macOS with Xcode 15+
1. Build the `FoldKitCore.xcframework` from the repository root:
   ```bash
   ./gradlew :foldkit-core:assembleFoldKitCoreXCFramework
   ```
2. Open Xcode, create or open an iOS 14+ App target including `Sources/FoldKitIosSampleApp.swift` and `Sources/ContentView.swift`, and add the local Swift Package `../../foldkit-swiftui`.
3. Run on an iPhone or iPad Simulator (try Split View / Stage Manager on iPad to watch live `WindowSizeClass` transitions).
