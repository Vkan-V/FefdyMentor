package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui

import android.content.Context
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** What the UI should offer the user for a given error. */
enum class ErrorAction { RETRY, LOGOUT, DISMISS }

/** A resolved, user-facing error: the message plus the single recommended action. */
data class ErrorDisplay(
    val message: String,
    val action: ErrorAction,
    val actionLabel: String,
)

/**
 * The ONE place (ErrorType, code) becomes a user-facing message + action. Screens call
 * this; they never hand-roll `when (code) { 400..; 401.. }`. Strings come from resources,
 * so nothing is hardcoded.
 */
@Singleton
class ErrorStateHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ErrorMessageResolver {

    override fun message(type: ErrorType, code: Int?): String {
        val resId = when (type) {
            ErrorType.NETWORK -> R.string.error_network
            ErrorType.TIMEOUT -> R.string.error_timeout
            ErrorType.SERVER -> R.string.error_server
            ErrorType.UNAUTHORIZED -> R.string.error_unauthorized
            ErrorType.UNKNOWN -> R.string.error_unknown
        }
        return context.getString(resId)
    }

    fun action(type: ErrorType): ErrorAction = when (type) {
        ErrorType.NETWORK, ErrorType.TIMEOUT, ErrorType.SERVER -> ErrorAction.RETRY
        ErrorType.UNAUTHORIZED -> ErrorAction.LOGOUT
        ErrorType.UNKNOWN -> ErrorAction.DISMISS
    }

    /** Convenience: everything a screen needs to render an error terminal state. */
    fun display(error: UiState.Error): ErrorDisplay {
        val action = action(error.type)
        val labelRes = when (action) {
            ErrorAction.RETRY -> R.string.action_retry
            ErrorAction.LOGOUT -> R.string.action_sign_in_again
            ErrorAction.DISMISS -> R.string.action_dismiss
        }
        return ErrorDisplay(
            message = error.message,
            action = action,
            actionLabel = context.getString(labelRes),
        )
    }
}
