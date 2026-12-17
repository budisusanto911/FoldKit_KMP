package dev.foldkit.core

import dev.foldkit.core.config.AdaptiveMode
import dev.foldkit.core.config.FallbackPolicy
import dev.foldkit.core.config.FoldConfigurationBuilder
import dev.foldkit.core.ios.IosPlatformObservationProvider
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.spi.FoldKitEnvironment
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import platform.UIKit.UIWindow

internal actual fun createDefaultPlatformEnvironment(): FoldKitEnvironment {
    return FoldKitEnvironment(
        provider = IosPlatformObservationProvider(window = null),
        dispatcher = Dispatchers.Main,
    )
}

/**
 * Creates a [FoldKitController] observing a specific [UIWindow] (or the active
 * foreground scene key window when [window] is null).
 */
fun FoldKit.create(
    window: UIWindow? = null,
    dispatcher: CoroutineDispatcher = Dispatchers.Main,
    config: FoldConfigurationBuilder.() -> Unit = {},
): FoldKitController {
    val environment = FoldKitEnvironment(
        provider = IosPlatformObservationProvider(window = window),
        dispatcher = dispatcher,
    )
    return create(environment = environment, config = config)
}

/**
 * Swift-friendly factory helper avoiding Kotlin receiver-lambda friction in Swift callers.
 */
object FoldKitIosFactory {

    fun createDefault(window: UIWindow? = null): FoldKitController {
        return FoldKit.create(window = window)
    }

    fun createCustom(
        window: UIWindow? = null,
        compactMaxWidth: Float? = null,
        mediumMaxWidth: Float? = null,
        compactMaxHeight: Float? = null,
        mediumMaxHeight: Float? = null,
        enableResponsiveUpdates: Boolean? = null,
        fallbackPolicy: FallbackPolicy? = null,
    ): FoldKitController {
        return FoldKit.create(window = window) {
            mode = AdaptiveMode.CUSTOM
            this.fallbackPolicy = fallbackPolicy
            window {
                this.compactMaxWidth = compactMaxWidth?.let { FoldDp(it) }
                this.mediumMaxWidth = mediumMaxWidth?.let { FoldDp(it) }
                this.compactMaxHeight = compactMaxHeight?.let { FoldDp(it) }
                this.mediumMaxHeight = mediumMaxHeight?.let { FoldDp(it) }
                this.enableResponsiveUpdates = enableResponsiveUpdates
            }
        }
    }
}
