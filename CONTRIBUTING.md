# Contributing to FoldKit

Thank you for your interest in contributing to FoldKit!

## Guiding Principles
1. **Headless Core First:** `foldkit-core/commonMain` must never depend on UI frameworks (Compose, Material, SwiftUI, UIKit, or Android View classes).
2. **Honest Capabilities:** Never hardcode device manufacturers or model names, and never fabricate hinge angles or postures when the platform does not provide them.
3. **Complete UI Freedom:** Optional UI bridges (`foldkit-compose`, `foldkit-swiftui`) must stay lightweight and non-opinionated.
4. **Deterministic Testing:** Every engine or reducer change must include deterministic unit tests in `commonTest` (and `androidUnitTest` / `iosTest` where platform-specific).

## Local Development Commands

```bash
# Run core JVM & Android tests + Compose tests
./gradlew :foldkit-core:jvmTest :foldkit-core:testDebugUnitTest :foldkit-android:testDebugUnitTest :foldkit-compose:jvmTest :foldkit-compose:testDebugUnitTest

# Build Android Compose sample APK
./gradlew :samples:android-compose:assembleDebug

# Validate local Maven publications
./gradlew publishToMavenLocal

# macOS with Xcode installed only: iOS tests & XCFramework
./gradlew :foldkit-core:iosSimulatorArm64Test :foldkit-core:assembleFoldKitCoreXCFramework
```

## Pull Request Checklist
- Code follows Kotlin official style (`kotlin.code.style=official`).
- Public APIs include concise KDoc.
- All relevant tests pass cleanly.
- Documentation is updated when public APIs or platform capabilities change.
