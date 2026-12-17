package dev.foldkit.core

import dev.foldkit.core.config.ConfigurationResolver
import dev.foldkit.core.config.FoldConfigurationBuilder
import dev.foldkit.core.spi.FoldKitEnvironment

/**
 * Primary entrypoint for creating [FoldKitController] instances.
 *
 * Usage (Default Mode):
 * ```kotlin
 * val controller = FoldKit.create()
 * ```
 *
 * Usage (Custom Mode with partial overrides):
 * ```kotlin
 * val controller = FoldKit.create {
 *     window {
 *         compactMaxWidth = 580.dp
 *         mediumMaxWidth = 900.dp
 *     }
 * }
 * ```
 */
object FoldKit {

    fun create(
        config: FoldConfigurationBuilder.() -> Unit = {},
    ): FoldKitController {
        val environment = createDefaultPlatformEnvironment()
        return create(environment = environment, config = config)
    }

    fun create(
        environment: FoldKitEnvironment,
        config: FoldConfigurationBuilder.() -> Unit = {},
    ): FoldKitController {
        val resolvedConfig = ConfigurationResolver.resolve(
            block = config,
            platformFallback = environment.provider.configFallback,
        )
        return DefaultFoldKitController(
            configuration = resolvedConfig,
            environment = environment,
        )
    }
}

internal expect fun createDefaultPlatformEnvironment(): FoldKitEnvironment
