import FoldKitCore
import FoldKitSwiftUI
import SwiftUI

struct ContentView: View {
    @State private var useCustomMode: Bool = false

    var body: some View {
        NavigationView {
            if useCustomMode {
                FoldKitInspectorView(
                    observer: FoldKitObserver(
                        compactMaxWidth: 520,
                        mediumMaxWidth: 780
                    ),
                    useCustomMode: $useCustomMode
                )
            } else {
                FoldKitInspectorView(
                    observer: FoldKitObserver(),
                    useCustomMode: $useCustomMode
                )
            }
        }
        .navigationViewStyle(StackNavigationViewStyle())
    }
}

private struct FoldKitInspectorView: View {
    @StateObject var observer: FoldKitObserver
    @Binding var useCustomMode: Bool

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Picker("Adaptive Mode", selection: $useCustomMode) {
                    Text("Default (600/840pt)").tag(false)
                    Text("Custom (520/780pt)").tag(true)
                }
                .pickerStyle(SegmentedPickerStyle())

                AdaptiveWindowBranch(
                    windowState: observer.windowState,
                    compact: { state in
                        DemoPaneCard(
                            title: "Compact Single-Pane Layout",
                            subtitle: "Width: \(Int(state.dimensions.width))pt • \(state.orientation)"
                        )
                    },
                    medium: { state in
                        HStack(spacing: 12) {
                            DemoPaneCard(title: "Sidebar", subtitle: "Medium")
                            DemoPaneCard(title: "Detail", subtitle: "Width: \(Int(state.dimensions.width))pt")
                        }
                    },
                    expanded: { state in
                        HStack(spacing: 12) {
                            DemoPaneCard(title: "Nav", subtitle: "Expanded")
                            DemoPaneCard(title: "Primary", subtitle: "Width: \(Int(state.dimensions.width))pt")
                            DemoPaneCard(title: "Inspector", subtitle: "\(state.orientation)")
                        }
                    }
                )

                GroupBox(label: Text("Window & Insets")) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Platform: \(observer.deviceState.platformName)")
                        Text("Mode: \(observer.deviceState.adaptiveMode)")
                        Text("Size: \(Int(observer.windowState.dimensions.width)) × \(Int(observer.windowState.dimensions.height)) pt")
                        Text("Width Class: \(observer.windowState.widthSizeClass) | Height Class: \(observer.windowState.heightSizeClass)")
                        Text("Orientation: \(observer.windowState.orientation)")
                        Text("Safe Area Insets (T/B/L/R): \(Int(observer.windowState.insets.top))/\(Int(observer.windowState.insets.bottom))/\(Int(observer.windowState.insets.left))/\(Int(observer.windowState.insets.right)) pt")
                    }
                    .font(.footnote)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }

                GroupBox(label: Text("Honest iOS Capability Matrix")) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("windowMetrics: \(observer.deviceState.capabilities.windowMetrics)")
                        Text("windowInsets: \(observer.deviceState.capabilities.windowInsets)")
                        Text("orientation: \(observer.deviceState.capabilities.orientation)")
                        Text("foldingPosture: \(observer.deviceState.capabilities.foldingPosture)")
                        Text("hingeFeature: \(observer.deviceState.capabilities.hingeFeature)")
                        Text("hingeAngleSensor: \(observer.deviceState.capabilities.hingeAngleSensor)")
                        Text("separatingFeature: \(observer.deviceState.capabilities.separatingFeature)")
                        Text("Posture: \(observer.foldingState.posture) (iOS exposes no public folding API; FoldKit reports UNSUPPORTED honestly.)")
                            .foregroundColor(.secondary)
                    }
                    .font(.footnote)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            }
            .padding()
        }
        .navigationTitle("FoldKit iOS Sample")
        .provideFoldKit(observer)
    }
}

private struct DemoPaneCard: View {
    let title: String
    let subtitle: String

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title).font(.headline)
            Text(subtitle).font(.caption).foregroundColor(.secondary)
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.accentColor.opacity(0.14))
        .cornerRadius(10)
    }
}
