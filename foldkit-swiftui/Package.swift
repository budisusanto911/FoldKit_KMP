// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "FoldKitSwiftUI",
    platforms: [
        .iOS(.v14),
    ],
    products: [
        .library(
            name: "FoldKitSwiftUI",
            targets: ["FoldKitSwiftUI"]
        ),
    ],
    targets: [
        // Local development binaryTarget built via:
        // ./gradlew :foldkit-core:assembleFoldKitCoreXCFramework
        // For release distribution, replace `path` with `url` and `checksum`.
        .binaryTarget(
            name: "FoldKitCore",
            path: "../foldkit-core/build/XCFrameworks/release/FoldKitCore.xcframework"
        ),
        .target(
            name: "FoldKitSwiftUI",
            dependencies: ["FoldKitCore"],
            path: "Sources/FoldKitSwiftUI"
        ),
        .testTarget(
            name: "FoldKitSwiftUITests",
            dependencies: ["FoldKitSwiftUI"],
            path: "Tests/FoldKitSwiftUITests"
        ),
    ]
)
