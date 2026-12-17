package dev.foldkit.core

import android.app.Activity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import dev.foldkit.core.android.AndroidPlatformObservationProvider
import dev.foldkit.core.android.DetachedAndroidPlatformProvider
import dev.foldkit.core.config.FoldConfigurationBuilder
import dev.foldkit.core.spi.FoldKitEnvironment
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal actual fun createDefaultPlatformEnvironment(): FoldKitEnvironment {
    return FoldKitEnvironment(
        provider = DetachedAndroidPlatformProvider(),
        dispatcher = Dispatchers.Default,
    )
}

/**
 * Creates a [FoldKitController] bound to an Android [Activity].
 *
 * Uses [Dispatchers.Main.immediate] by default because Jetpack WindowManager and
 * Android view listeners operate on the main looper.
 */
fun FoldKit.create(
    activity: Activity,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    config: FoldConfigurationBuilder.() -> Unit = {},
): FoldKitController {
    val environment = FoldKitEnvironment(
        provider = AndroidPlatformObservationProvider(activity),
        dispatcher = dispatcher,
    )
    return create(environment = environment, config = config)
}

/**
 * Lifecycle observer that automatically starts [controller] on `ON_START`,
 * stops it on `ON_STOP`, and detaches itself on `ON_DESTROY`.
 */
class AndroidFoldKitLifecycleBinding(
    private val controller: FoldKitController,
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        controller.start()
    }

    override fun onStop(owner: LifecycleOwner) {
        controller.stop()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        controller.stop()
        owner.lifecycle.removeObserver(this)
    }
}

/**
 * Binds [controller] to an AndroidX [Lifecycle] so observation is automatically
 * started, stopped, and cleaned up without memory leaks.
 */
fun FoldKit.bindLifecycle(
    lifecycle: Lifecycle,
    controller: FoldKitController,
): DefaultLifecycleObserver {
    val binding = AndroidFoldKitLifecycleBinding(controller)
    lifecycle.addObserver(binding)
    return binding
}
