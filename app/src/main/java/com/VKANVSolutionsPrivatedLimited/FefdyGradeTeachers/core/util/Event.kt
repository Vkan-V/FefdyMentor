package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util

/**
 * One-shot wrapper for values exposed via LiveData that represent EVENTS (navigation,
 * dialogs, snackbars) rather than state. Guarantees the payload is handled at most once,
 * so a config change / observer re-attach does not replay it.
 */
class Event<out T>(private val content: T) {

    private var handled = false

    /** Returns the payload the first time only; null afterwards. */
    fun getContentIfNotHandled(): T? =
        if (handled) null else { handled = true; content }

    /** Peek without consuming. */
    fun peek(): T = content
}
