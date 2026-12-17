# Troubleshooting

## 1. `windowState.isAvailable == false` on Android
- **Cause:** `FoldKit.create()` was called without passing an `Activity`. The detached Android provider honestly reports `CapabilityStatus.UNAVAILABLE`.
- **Fix:** Use `FoldKit.create(activity)` or `activity.createFoldKit()` (or `rememberFoldKitController()` in Compose).

## 2. `foldingState.posture == UNKNOWN` on a Standard Phone or iOS
- **Cause:** Standard non-foldable phones and iOS devices do not expose active folding features. Under the default `FallbackPolicy.GRACEFUL_DEGRADE`, FoldKit reports `UNKNOWN` honestly rather than faking hardware.
- **Fix:** If your app prefers treating non-foldable devices as `FLAT`, opt into `fallbackPolicy = FallbackPolicy.ASSUME_FLAT_STANDARD`.

## 3. `hinge.angleDegrees` is `null` on a Foldable Android Device
- **Cause:** `Sensor.TYPE_HINGE_ANGLE` requires Android API 30+ and manufacturer sensor support, and `folding.observeHingeAngle` must be `true`.
- **Fix:** Check `deviceState.capabilities.hingeAngleSensor`. Always fall back to `foldingState.posture` (`FLAT` / `HALF_OPENED`) and `hinge.isSeparating` when `angleDegrees` is `null`.

## 4. `dp` Import Ambiguity with Jetpack Compose
- **Cause:** Both Compose (`androidx.compose.ui.unit.dp`) and `FoldConfigurationBuilder` expose `.dp`.
- **Fix:** FoldKit's `.dp` extension is strictly scoped inside `FoldConfigurationBuilder` / `WindowConfigBuilder`. Outside the DSL, use `Int.foldDp` (e.g., `600.foldDp`) and convert via `FoldDp.toComposeDp()` / `Dp.toFoldDp()`.

## 5. Building iOS Targets Locally Without Xcode
- **Cause:** Kotlin/Native iOS compilation and `iosSimulatorArm64Test` require macOS with full `Xcode.app` installed.
- **Fix:** Run Android & JVM tasks locally (`:foldkit-core:jvmTest`, `:foldkit-core:testDebugUnitTest`, `:foldkit-android:testDebugUnitTest`, `:foldkit-compose:jvmTest`, `:samples:android-compose:assembleDebug`) and let `.github/workflows/ci.yml` (`macos-14` runner) verify iOS targets and XCFramework assembly.
