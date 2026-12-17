import FoldKitCore
import XCTest
@testable import FoldKitSwiftUI

@MainActor
final class FoldKitSwiftUITests: XCTestCase {

    func testDefaultObserverReportsHonestUnsupportedFoldingCapabilities() {
        let observer = FoldKitObserver()
        XCTAssertEqual(observer.deviceState.platformName, "iOS")
        XCTAssertEqual(observer.deviceState.adaptiveMode, .default_)
        XCTAssertEqual(observer.deviceState.capabilities.foldingPosture, .unsupported)
        XCTAssertEqual(observer.deviceState.capabilities.hingeFeature, .unsupported)
        XCTAssertEqual(observer.deviceState.capabilities.hingeAngleSensor, .unsupported)
        XCTAssertEqual(observer.deviceState.capabilities.separatingFeature, .unsupported)
        XCTAssertEqual(observer.foldingState.posture, .unknown)
        XCTAssertNil(observer.foldingState.hinge)
    }

    func testCustomObserverAppliesBreakpointOverridesAndIdempotentLifecycle() {
        let observer = FoldKitObserver(
            compactMaxWidth: 550,
            mediumMaxWidth: 920
        )

        XCTAssertEqual(observer.deviceState.adaptiveMode, .custom)
        XCTAssertEqual(observer.deviceState.effectiveConfiguration.window.breakpoints.compactMaxWidth, 550, accuracy: 0.01)
        XCTAssertEqual(observer.deviceState.effectiveConfiguration.window.breakpoints.mediumMaxWidth, 920, accuracy: 0.01)

        observer.start()
        XCTAssertTrue(observer.isRunning)
        observer.start()
        XCTAssertTrue(observer.isRunning)

        observer.stop()
        XCTAssertFalse(observer.isRunning)
        observer.stop()
        XCTAssertFalse(observer.isRunning)
    }
}
