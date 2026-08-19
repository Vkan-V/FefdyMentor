package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util

import android.view.View
import androidx.annotation.StringRes
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorDisplay
import com.google.android.material.snackbar.Snackbar

/**
 * Plain Snackbars — the ones with no "Retry" action — show for a fixed, mandatory 3 seconds
 * across the app, rather than the stock LENGTH_SHORT (~1.5s, too quick to read) or LENGTH_LONG
 * (~2.75s). Snackbars that carry a retry action are deliberately NOT routed through this
 * helper: those need to stay up until the user acts on them or dismisses them, so they keep
 * using Snackbar.make(...).setAction(...) directly.
 */
private const val FIXED_SNACKBAR_DURATION_MS = 3000

fun View.showTimedSnackbar(message: String) {
    Snackbar.make(this, message, FIXED_SNACKBAR_DURATION_MS).show()
}

fun View.showTimedSnackbar(@StringRes messageRes: Int) {
    Snackbar.make(this, messageRes, FIXED_SNACKBAR_DURATION_MS).show()
}

/**
 * The ONE place a screen turns an [ErrorDisplay] into a Snackbar. Only [ErrorAction.RETRY]
 * gets a Retry action (and stays up until acted on); everything else — including the
 * informational 4xx business errors that resolve to [ErrorAction.DISMISS] — is a plain,
 * mandatory 3-second Snackbar with no action button. Screens must call this instead of
 * hand-rolling `Snackbar.make(...).setAction(action_retry) { ... }`, or a DISMISS-only error
 * (like a 400 "no records" message) ends up wrongly offering Retry.
 */
fun View.showErrorSnackbar(display: ErrorDisplay, onRetry: () -> Unit) {
    if (display.action == ErrorAction.RETRY) {
        Snackbar.make(this, display.message, Snackbar.LENGTH_LONG)
            .setAction(display.actionLabel) { onRetry() }
            .show()
    } else {
        showTimedSnackbar(display.message)
    }
}
