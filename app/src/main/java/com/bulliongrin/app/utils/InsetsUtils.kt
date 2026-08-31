package com.bulliongrin.app.utils

import android.app.Dialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Applies the system status bar and navigation bar insets to a custom [Dialog].
 *
 * Custom dialogs are separate windows and do not automatically avoid overlapping the
 * status bar or the gesture/navigation bar. Padding the dialog content by the safe
 * insets guarantees that no element sits underneath the system bars on any device.
 */
object InsetsUtils {

    fun applySystemBarInsetsToDialog(dialog: Dialog) {
        val content = dialog.window?.decorView ?: return
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            windowInsets
        }
        // Trigger an initial dispatch so the padding is applied right away.
        content.requestApplyInsets()
    }
}
