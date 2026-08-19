package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base

/**
 * The single UI-facing state contract for every screen. One [UiState] per screen,
 * exposed as LiveData by the ViewModel.
 *
 * Design decisions (locked for the whole app):
 *  - There is NO dedicated NoInternet case. No-internet folds into [Error] with
 *    [ErrorType.NETWORK]. (Decided once, used everywhere.) The distinction between
 *    "no transport" and "timeout" is preserved at the NetworkResult layer only,
 *    because that layer decides whether a failure is auto-retryable on reconnect.
 *  - [Error] carries a semantic [ErrorType] plus the raw HTTP [code] (nullable) and a
 *    resolved, user-facing [message]. No magic numbers (-1/-2) anywhere.
 *  - Terminal states (Success/Error) should be reset to [Idle] after they are consumed
 *    so re-activated observers don't re-deliver a stale value.
 */
sealed interface UiState<out T> {

    data object Idle : UiState<Nothing>

    data object Loading : UiState<Nothing>

    data class Success<T>(val data: T) : UiState<T>

    data class Error(
        val type: ErrorType,
        val code: Int? = null,
        val message: String,
    ) : UiState<Nothing>
}

/**
 * Semantic classification of a failure, independent of any specific HTTP code.
 * The central ErrorStateHelper maps (ErrorType, code) -> user message + action.
 */
enum class ErrorType {
    /** No connectivity or timeout — retryable, and re-armed on connectivity restore. */
    NETWORK,

    /** Request timed out — retryable (manual + connectivity restore). */
    TIMEOUT,

    /** 5xx or server unreachable — retryable manually. */
    SERVER,

    /** 401 — session invalid; action is logout, not retry. */
    UNAUTHORIZED,

    /** Anything else (4xx business errors, parse failures, unknown). */
    UNKNOWN,
}
