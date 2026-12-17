import Combine
import FoldKitCore
import SwiftUI
import UIKit

/// Main-actor SwiftUI bridge observing a headless `FoldKitController`.
///
/// Manages Kotlin Flow subscriptions safely and cancels all subscriptions on `stop()` or `deinit`.
@MainActor
public final class FoldKitObserver: ObservableObject {

    public let controller: FoldKitController

    @Published public private(set) var deviceState: FoldDeviceState
    @Published public private(set) var windowState: AdaptiveWindowState
    @Published public private(set) var foldingState: FoldingState
    @Published public private(set) var lastEvent: FoldKitEvent?
    @Published public private(set) var isRunning: Bool = false

    private var subscriptions: [FoldKitSubscription] = []

    /// Creates an observer wrapping an arbitrary `FoldKitController` (ideal for DI & unit tests).
    public init(controller: FoldKitController) {
        self.controller = controller
        let initialDevice = controller.deviceState.value as! FoldDeviceState
        self.deviceState = initialDevice
        self.windowState = initialDevice.windowState
        self.foldingState = initialDevice.foldingState
    }

    /// Creates a Default-mode observer tracking the provided `UIWindow` (or active key window).
    public convenience init(window: UIWindow? = nil) {
        let controller = FoldKitIosFactory.shared.createDefault(window: window)
        self.init(controller: controller)
    }

    /// Creates a Custom-mode observer with explicit developer breakpoint overrides.
    public convenience init(
        window: UIWindow? = nil,
        compactMaxWidth: Float? = nil,
        mediumMaxWidth: Float? = nil,
        compactMaxHeight: Float? = nil,
        mediumMaxHeight: Float? = nil,
        enableResponsiveUpdates: Bool? = nil,
        fallbackPolicy: FallbackPolicy? = nil
    ) {
        let controller = FoldKitIosFactory.shared.createCustom(
            window: window,
            compactMaxWidth: compactMaxWidth.map { KotlinFloat(value: $0) },
            mediumMaxWidth: mediumMaxWidth.map { KotlinFloat(value: $0) },
            compactMaxHeight: compactMaxHeight.map { KotlinFloat(value: $0) },
            mediumMaxHeight: mediumMaxHeight.map { KotlinFloat(value: $0) },
            enableResponsiveUpdates: enableResponsiveUpdates.map { KotlinBoolean(value: $0) },
            fallbackPolicy: fallbackPolicy
        )
        self.init(controller: controller)
    }

    /// Starts underlying controller observation and binds reactive state updates. Idempotent.
    public func start() {
        guard !isRunning else { return }
        isRunning = true

        let bridge = FoldKitIosObserverBridge.shared
        subscriptions = [
            bridge.observeDeviceState(controller: controller) { [weak self] state in
                Task { @MainActor in
                    self?.deviceState = state
                    self?.windowState = state.windowState
                    self?.foldingState = state.foldingState
                }
            },
            bridge.observeEvents(controller: controller) { [weak self] event in
                Task { @MainActor in
                    self?.lastEvent = event
                }
            },
        ]

        controller.start()
    }

    /// Stops observation and closes all active Kotlin Flow subscriptions. Idempotent.
    public func stop() {
        guard isRunning else { return }
        isRunning = false
        subscriptions.forEach { $0.close() }
        subscriptions.removeAll()
        controller.stop()
    }

    deinit {
        subscriptions.forEach { $0.close() }
        controller.stop()
    }
}
