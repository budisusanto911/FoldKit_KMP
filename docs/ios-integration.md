# iOS & SwiftUI Integration Guide

## Building the XCFramework (macOS with Xcode)

From the repository root on macOS:

```bash
./gradlew :foldkit-core:assembleFoldKitCoreXCFramework
```

This produces `foldkit-core/build/XCFrameworks/release/FoldKitCore.xcframework` supporting `iosArm64`, `iosX64`, and `iosSimulatorArm64`.

## Adding `FoldKitSwiftUI` via Swift Package Manager

Add the local package `foldkit-swiftui` (or release SPM URL) to your Xcode project (`iOS 14.0+`).

## SwiftUI Usage

### Default Mode

```swift
import FoldKitSwiftUI
import SwiftUI

struct RootView: View {
    @StateObject private var foldKit = FoldKitObserver()

    var body: some View {
        AdaptiveWindowBranch(
            windowState: foldKit.windowState,
            compact: { _ in CompactScreen() },
            medium: { _ in MediumScreen() },
            expanded: { _ in ExpandedScreen() }
        )
        .provideFoldKit(foldKit)
    }
}
```

### Custom Mode

```swift
@StateObject private var foldKit = FoldKitObserver(
    compactMaxWidth: 520,
    mediumMaxWidth: 780
)
```

### Direct Headless Usage (`FoldKitCore` without SwiftUI)

```swift
import FoldKitCore

let controller = FoldKitIosFactory.shared.createDefault(window: myWindow)
let subscription = FoldKitIosObserverBridge.shared.observeDeviceState(controller: controller) { state in
    print("Width class: \(state.windowState.widthSizeClass)")
}
controller.start()

// Later during cleanup:
subscription.close()
controller.stop()
```
