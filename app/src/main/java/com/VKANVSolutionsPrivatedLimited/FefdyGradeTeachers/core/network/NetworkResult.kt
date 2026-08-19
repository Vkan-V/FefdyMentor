package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network

/**
 * Result of a single network call, produced exclusively by [ApiCaller.commonApiCall].
 * Repository methods return this type; ViewModels never touch Retrofit directly.
 *
 * Retryability semantics (consumed by BaseViewModel):
 *  - [NoInternet] / [Timeout]  -> retryable AND re-armed automatically on the
 *    connectivity false->true edge (there was no usable transport).
 *  - [ServerUnreachable] / [ServerError] -> retryable MANUALLY only. Internet is up,
 *    so the connectivity-restore edge will never fire for these.
 *  - [Unauthorized] -> not retryable; triggers logout via ErrorStateHelper.
 *  - [Error] / [UnknownError] -> not auto-retried; surfaced to the user.
 */
sealed interface NetworkResult<out T> {

    data class Success<T>(val data: T) : NetworkResult<T>

    /** No network transport available (IOException other than the ones below). */
    data object NoInternet : NetworkResult<Nothing>

    /** Socket timeout. */
    data object Timeout : NetworkResult<Nothing>

    /** ConnectException: network is up but the host could not be reached. */
    data object ServerUnreachable : NetworkResult<Nothing>

    /** HTTP 5xx. */
    data object ServerError : NetworkResult<Nothing>

    /** HTTP 401. */
    data object Unauthorized : NetworkResult<Nothing>

    /** Any other non-2xx (typically 4xx business errors). */
    data class Error(val code: Int?, val message: String?) : NetworkResult<Nothing>

    /** Parse failure or genuinely unexpected condition. */
    data object UnknownError : NetworkResult<Nothing>
}
