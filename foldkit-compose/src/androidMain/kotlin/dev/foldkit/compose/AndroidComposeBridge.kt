package dev.foldkit.compose

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import dev.foldkit.core.FoldKit
import dev.foldkit.core.FoldKitController
import dev.foldkit.core.config.FoldConfigurationBuilder
import dev.foldkit.core.create

@Composable
internal actual fun rememberPlatformFoldKitController(
    key: Any?,
    config: FoldConfigurationBuilder.() -> Unit,
): FoldKitController {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    return remember(activity, key) {
        if (activity != null) {
            FoldKit.create(activity = activity, config = config)
        } else {
            // Preview or non-Activity context fallback.
            FoldKit.create(config = config)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
