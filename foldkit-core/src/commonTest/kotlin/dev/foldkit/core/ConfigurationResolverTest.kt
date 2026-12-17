package dev.foldkit.core

import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.config.ConfigurationResolver
import dev.foldkit.core.config.FallbackPolicy
import dev.foldkit.core.config.FoldConfiguration
import dev.foldkit.core.config.PlatformConfigFallback
import dev.foldkit.core.model.foldDp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConfigurationResolverTest {

    @Test
    fun defaultModeUsesMaterialAlignedDefaults() {
        val resolved = ConfigurationResolver.resolve()
        assertEquals(AdaptiveMode.DEFAULT, resolved.mode)
        assertEquals(600.foldDp, resolved.window.breakpoints.compactMaxWidth)
        assertEquals(840.foldDp, resolved.window.breakpoints.mediumMaxWidth)
        assertEquals(480.foldDp, resolved.window.breakpoints.compactMaxHeight)
        assertEquals(900.foldDp, resolved.window.breakpoints.mediumMaxHeight)
        assertTrue(resolved.window.enableResponsiveUpdates)
        assertTrue(resolved.folding.observePosture)
        assertTrue(resolved.folding.observeHinge)
        assertTrue(resolved.folding.observeHingeAngle)
        assertTrue(resolved.folding.respectSeparatingFeature)
        assertEquals(FallbackPolicy.GRACEFUL_DEGRADE, resolved.fallbackPolicy)
    }

    @Test
    fun partialOverrideInheritsUnspecifiedDefaultsAndSwitchesToCustomMode() {
        val resolved = ConfigurationResolver.resolve(
            block = {
                window {
                    compactMaxWidth = 540.dp
                }
                folding {
                    observeHingeAngle = false
                }
            },
        )

        assertEquals(AdaptiveMode.CUSTOM, resolved.mode)
        assertEquals(540.foldDp, resolved.window.breakpoints.compactMaxWidth)
        assertEquals(840.foldDp, resolved.window.breakpoints.mediumMaxWidth)
        assertEquals(480.foldDp, resolved.window.breakpoints.compactMaxHeight)
        assertFalse(resolved.folding.observeHingeAngle)
        assertTrue(resolved.folding.observePosture)
        assertTrue(resolved.folding.observeHinge)
    }

    @Test
    fun explicitConfigurationAlwaysWinsOverDefaultsAndPlatformFallback() {
        val resolved = ConfigurationResolver.resolve(
            block = {
                fallbackPolicy = FallbackPolicy.GRACEFUL_DEGRADE
            },
            defaults = FoldConfiguration.DEFAULT.copy(
                fallbackPolicy = FallbackPolicy.ASSUME_FLAT_STANDARD,
            ),
            platformFallback = PlatformConfigFallback(
                fallbackPolicy = FallbackPolicy.ASSUME_FLAT_STANDARD,
            ),
        )
        assertEquals(FallbackPolicy.GRACEFUL_DEGRADE, resolved.fallbackPolicy)
    }

    @Test
    fun platformFallbackAppliesOnlyWhenDefaultsAndExplicitAreAbsent() {
        val resolved = ConfigurationResolver.resolve(
            block = {},
            defaults = null,
            platformFallback = PlatformConfigFallback(
                fallbackPolicy = FallbackPolicy.ASSUME_FLAT_STANDARD,
            ),
        )
        assertEquals(FallbackPolicy.ASSUME_FLAT_STANDARD, resolved.fallbackPolicy)
    }

    @Test
    fun invalidBreakpointsFailFast() {
        assertFailsWith<IllegalArgumentException> {
            ConfigurationResolver.resolve(
                block = {
                    window {
                        compactMaxWidth = 0.dp
                    }
                },
            )
        }

        assertFailsWith<IllegalArgumentException> {
            ConfigurationResolver.resolve(
                block = {
                    window {
                        compactMaxWidth = 840.dp
                        mediumMaxWidth = 840.dp
                    }
                },
            )
        }

        assertFailsWith<IllegalArgumentException> {
            ConfigurationResolver.resolve(
                block = {
                    window {
                        compactMaxWidth = 900.dp
                        mediumMaxWidth = 700.dp
                    }
                },
            )
        }
    }
}
