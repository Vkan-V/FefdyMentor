package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util

import android.graphics.Rect
import androidx.core.widget.NestedScrollView

/**
 * Brings whichever descendant currently has focus (typically the EditText the user just
 * started typing into) back into view above the on-screen keyboard.
 *
 * The app runs edge-to-edge (`decorFitsSystemWindows = false`), which turns off the
 * system's own `adjustResize` behaviour. [NestedScrollView] still has adjustResize's
 * "keep the focused child visible" logic built in — but it only fires when the scroll
 * view's actual height changes, and edge-to-edge screens normally react to the keyboard
 * with bottom PADDING instead (so the scroll view's height never changes), so that native
 * behaviour never triggers. This does the same job manually.
 *
 * Call it after applying the IME bottom padding, whenever [imeBottom] is positive.
 */
fun NestedScrollView.scrollFocusedFieldAboveKeyboard(imeBottom: Int) {
    if (imeBottom <= 0) return
    val focused = findFocus() ?: return
    post {
        val rect = Rect()
        focused.getDrawingRect(rect)
        offsetDescendantRectToMyCoords(focused, rect)
        val margin = (8 * resources.displayMetrics.density).toInt()
        val visibleBottom = scrollY + height - imeBottom - margin
        if (rect.bottom > visibleBottom) {
            smoothScrollBy(0, rect.bottom - visibleBottom)
        }
    }
}
