import SwiftUI

private struct FoldKitObserverEnvironmentKey: EnvironmentKey {
    static let defaultValue: FoldKitObserver? = nil
}

public extension EnvironmentValues {
    /// Optional `FoldKitObserver` injected down a SwiftUI hierarchy.
    var foldKitObserver: FoldKitObserver? {
        get { self[FoldKitObserverEnvironmentKey.self] }
        set { self[FoldKitObserverEnvironmentKey.self] = newValue }
    }
}

private struct FoldKitLifecycleModifier: ViewModifier {
    @ObservedObject var observer: FoldKitObserver

    func body(content: Content) -> some View {
        content
            .onAppear {
                observer.start()
            }
            .onDisappear {
                observer.stop()
            }
    }
}

public extension View {
    /// Automatically starts `observer` on appear and stops it on disappear.
    func foldKitLifecycle(_ observer: FoldKitObserver) -> some View {
        modifier(FoldKitLifecycleModifier(observer: observer))
    }

    /// Injects `observer` into SwiftUI `EnvironmentValues` and optionally manages its lifecycle.
    @ViewBuilder
    func provideFoldKit(
        _ observer: FoldKitObserver,
        manageLifecycle: Bool = true
    ) -> some View {
        if manageLifecycle {
            self
                .environment(\.foldKitObserver, observer)
                .foldKitLifecycle(observer)
        } else {
            self.environment(\.foldKitObserver, observer)
        }
    }
}
