# Platform Support & Honest Capabilities

FoldKit commits to **truthful capability reporting**: it never guesses hardware specs by inspecting `Build.MANUFACTURER` or device model strings, and it never fabricates hinge data on non-foldable devices.

## Android (API 24+)

- **Window Metrics**: Measured from the **application window** via `WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity)` rather than physical display dimensions. Accurately tracks split-screen, freeform windows, DeX, and cover/inner foldable transitions.
- **Window Insets**: Uses `WindowInsets.Type.systemBars() or displayCutout()` on API 30+ and deprecated `systemWindowInset*` fallback on API 24–29 (`foldkit-android` additionally provides `WindowInsetsCompat` helpers).
- **Folding Feature**: Collected from `WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity)`. Maps `FLAT`, `HALF_OPENED`, orientation (`HORIZONTAL`/`VERTICAL`), occlusion (`NONE`/`FULL`), `isSeparating`, and pixel bounds converted to `FoldDp`.
- **Hinge Angle Sensor**: Optionally observes `Sensor.TYPE_HINGE_ANGLE` on Android API 30+ when hardware exposes the sensor and `folding.observeHingeAngle = true`. When unavailable or on API < 30, `hinge.angleDegrees` is `null` and `capabilities.hingeAngleSensor` is `UNSUPPORTED`.

## iOS / iPadOS (14.0+)

- **Window Metrics & Safe Area**: Observed from the active `UIWindowScene` / `UIWindow` bounds (in points) and `safeAreaInsets`, including live layout updates during iPad Split View, Slide Over, Stage Manager resizing, and interface rotation.
- **Folding Capabilities**: Apple's public iOS/iPadOS SDK provides no universal foldable hinge or posture API. FoldKit explicitly reports:
  - `foldingPosture = CapabilityStatus.UNSUPPORTED`
  - `hingeFeature = CapabilityStatus.UNSUPPORTED`
  - `hingeAngleSensor = CapabilityStatus.UNSUPPORTED`
  - `separatingFeature = CapabilityStatus.UNSUPPORTED`
  - `foldingState.posture = FoldPosture.UNKNOWN` (or `FLAT` if developer explicitly sets `FallbackPolicy.ASSUME_FLAT_STANDARD`)
  - `foldingState.hinge = null`

## JVM (Headless)

- Used for fast `commonTest` verification and future desktop adapter extensions. Default headless JVM environment reports `UNAVAILABLE` for window metrics and `UNSUPPORTED` for folding capabilities.
