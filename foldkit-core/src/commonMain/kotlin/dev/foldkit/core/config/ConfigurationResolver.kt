package dev.foldkit.core.config

/**
 * Lowest-priority platform-native fallback values used only when neither explicit
 * developer overrides nor FoldKit defaults supply a setting.
 */
data class PlatformConfigFallback(
    val fallbackPolicy: FallbackPolicy = FallbackPolicy.GRACEFUL_DEGRADE,
) {
    companion object {
        val DEFAULT: PlatformConfigFallback = PlatformConfigFallback()
    }
}

/**
 * Deterministic 3-tier configuration resolver:
 *
 * 1. Explicit Developer Configuration (highest priority; partial overrides supported)
 * 2. FoldKit Default Configuration
 * 3. Platform-Native Fallback (lowest priority)
 */
object ConfigurationResolver {

    fun resolve(
        overrides: FoldConfigurationOverrides,
        defaults: FoldConfiguration? = FoldConfiguration.DEFAULT,
        platformFallback: PlatformConfigFallback = PlatformConfigFallback.DEFAULT,
    ): FoldConfiguration {
        val base = defaults ?: FoldConfiguration.DEFAULT

        val resolvedMode = when {
            overrides.mode != null -> overrides.mode
            overrides.hasExplicitCustomizations -> AdaptiveMode.CUSTOM
            else -> base.mode
        }

        val resolvedBreakpoints = WindowBreakpoints(
            compactMaxWidth = overrides.compactMaxWidth ?: base.window.breakpoints.compactMaxWidth,
            mediumMaxWidth = overrides.mediumMaxWidth ?: base.window.breakpoints.mediumMaxWidth,
            compactMaxHeight = overrides.compactMaxHeight ?: base.window.breakpoints.compactMaxHeight,
            mediumMaxHeight = overrides.mediumMaxHeight ?: base.window.breakpoints.mediumMaxHeight,
        )

        val resolvedWindow = WindowConfig(
            breakpoints = resolvedBreakpoints,
            enableResponsiveUpdates = overrides.enableResponsiveUpdates ?: base.window.enableResponsiveUpdates,
            squareAspectTolerance = overrides.squareAspectTolerance ?: base.window.squareAspectTolerance,
        )

        val resolvedFolding = FoldingConfig(
            observePosture = overrides.observePosture ?: base.folding.observePosture,
            observeHinge = overrides.observeHinge ?: base.folding.observeHinge,
            observeHingeAngle = overrides.observeHingeAngle ?: base.folding.observeHingeAngle,
            respectSeparatingFeature = overrides.respectSeparatingFeature ?: base.folding.respectSeparatingFeature,
            foldedMaxAngleDegrees = overrides.foldedMaxAngleDegrees ?: base.folding.foldedMaxAngleDegrees,
            flatMinAngleDegrees = overrides.flatMinAngleDegrees ?: base.folding.flatMinAngleDegrees,
        )

        val resolvedFallbackPolicy = overrides.fallbackPolicy
            ?: defaults?.fallbackPolicy
            ?: platformFallback.fallbackPolicy

        return FoldConfiguration(
            mode = resolvedMode,
            window = resolvedWindow,
            folding = resolvedFolding,
            fallbackPolicy = resolvedFallbackPolicy,
        )
    }

    fun resolve(
        block: FoldConfigurationBuilder.() -> Unit = {},
        defaults: FoldConfiguration? = FoldConfiguration.DEFAULT,
        platformFallback: PlatformConfigFallback = PlatformConfigFallback.DEFAULT,
    ): FoldConfiguration {
        val builder = FoldConfigurationBuilder().apply(block)
        return resolve(
            overrides = builder.buildOverrides(),
            defaults = defaults,
            platformFallback = platformFallback,
        )
    }
}
