package dev.foldkit.android

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.foldkit.core.model.FoldDp
import dev.foldkit.core.model.WindowInsets

/**
 * Reads system bar + display cutout insets via AndroidX [WindowInsetsCompat] for
 * accurate backported inset reporting across API 24–33+.
 */
fun View.readFoldWindowInsetsCompat(): WindowInsets {
    val rootInsets = ViewCompat.getRootWindowInsets(this) ?: return WindowInsets.UNAVAILABLE
    val density = resources.displayMetrics.density.takeIf { it > 0f } ?: 1f
    val combined = rootInsets.getInsets(
        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
    )
    return WindowInsets(
        top = FoldDp(combined.top / density),
        bottom = FoldDp(combined.bottom / density),
        left = FoldDp(combined.left / density),
        right = FoldDp(combined.right / density),
        isAvailable = true,
    )
}

/**
 * Observes [WindowInsetsCompat] updates on this [View] and returns a cleanup handle.
 */
fun View.observeFoldWindowInsetsCompat(
    onInsetsChanged: (WindowInsets) -> Unit,
): () -> Unit {
    val density = resources.displayMetrics.density.takeIf { it > 0f } ?: 1f
    ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
        val combined = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
        )
        onInsetsChanged(
            WindowInsets(
                top = FoldDp(combined.top / density),
                bottom = FoldDp(combined.bottom / density),
                left = FoldDp(combined.left / density),
                right = FoldDp(combined.right / density),
                isAvailable = true,
            ),
        )
        insets
    }
    ViewCompat.requestApplyInsets(this)
    return {
        ViewCompat.setOnApplyWindowInsetsListener(this, null)
    }
}
