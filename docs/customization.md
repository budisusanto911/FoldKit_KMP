# Customization & Dual Adaptive Mode

FoldKit follows **"Default Adaptive, Developer Controlled"**.

## Configuration Priority Order

`ConfigurationResolver` enforces a deterministic 3-tier priority:

1. **Explicit Developer Configuration** (highest priority — supports partial overrides)
2. **FoldKit Default Configuration** (`600dp` / `840dp` width, `480dp` / `900dp` height, `GRACEFUL_DEGRADE`)
3. **Platform-Native Fallback** (lowest priority — never overrides explicit developer preferences)

## Default Mode vs Custom Mode

- Calling `FoldKit.create()` with an empty block uses `AdaptiveMode.DEFAULT`.
- Setting any override inside the DSL automatically resolves `AdaptiveMode.CUSTOM` while inheriting every unspecified field from `FoldConfiguration.DEFAULT`.

```kotlin
val controller = FoldKit.create(activity) {
    window {
        compactMaxWidth = 540.dp      // Explicit override
        // mediumMaxWidth inherits 840.dp automatically!
        enableResponsiveUpdates = true
        squareAspectTolerance = 0.08f
    }
    folding {
        observePosture = true
        observeHinge = true
        observeHingeAngle = false     // Disable hardware hinge angle sensor
        respectSeparatingFeature = true
    }
    fallbackPolicy = FallbackPolicy.GRACEFUL_DEGRADE
}
```

## Fallback Policies

- `FallbackPolicy.GRACEFUL_DEGRADE` *(Default)*: Reports `FoldPosture.UNKNOWN` on non-foldable or unsupported platforms while keeping the responsive window engine active.
- `FallbackPolicy.ASSUME_FLAT_STANDARD`: Normalizes posture to `FoldPosture.FLAT` on non-foldable devices without fabricating `isFoldable = true` or synthetic hinge features.

## Fail-Fast Validation

Invalid breakpoint configurations fail immediately with clear `IllegalArgumentException` messages:
- `compactMaxWidth <= 0.dp`
- `mediumMaxWidth <= compactMaxWidth`
- `compactMaxHeight <= 0.dp`
- `mediumMaxHeight <= compactMaxHeight`
- `squareAspectTolerance !in [0.0, 0.5)`
- `foldedMaxAngleDegrees !in [0, 90]` or `flatMinAngleDegrees <= foldedMaxAngleDegrees`
