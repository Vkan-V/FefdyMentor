package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState

/**
 * The ONE place a [NetworkResult] becomes a [UiState]. No screen hand-rolls this.
 * NoInternet folds into [ErrorType.NETWORK] per the app-wide decision.
 */
fun <T> NetworkResult<T>.toUiState(resolver: ErrorMessageResolver): UiState<T> = when (this) {
    is NetworkResult.Success -> UiState.Success(data)

    NetworkResult.NoInternet -> error(ErrorType.NETWORK, code = null, resolver)
    NetworkResult.Timeout -> error(ErrorType.TIMEOUT, code = null, resolver)
    NetworkResult.ServerUnreachable -> error(ErrorType.SERVER, code = null, resolver)
    NetworkResult.ServerError -> error(ErrorType.SERVER, code = null, resolver)
    NetworkResult.Unauthorized -> error(ErrorType.UNAUTHORIZED, code = 401, resolver)

    is NetworkResult.Error -> UiState.Error(
        type = ErrorType.UNKNOWN,
        code = code,
        message = message ?: resolver.message(ErrorType.UNKNOWN, code),
    )

    NetworkResult.UnknownError -> error(ErrorType.UNKNOWN, code = null, resolver)
}

/**
 * Retryable failures are stored in BaseViewModel's keyed pending map and replayed by
 * retryPending(). NoInternet/Timeout additionally get re-armed by the connectivity
 * false->true edge; ServerUnreachable/ServerError are manual-retry only (the edge
 * won't fire because the network was never down).
 */
val NetworkResult<*>.isRetryable: Boolean
    get() = this is NetworkResult.NoInternet ||
        this is NetworkResult.Timeout ||
        this is NetworkResult.ServerUnreachable ||
        this is NetworkResult.ServerError

private fun error(
    type: ErrorType,
    code: Int?,
    resolver: ErrorMessageResolver,
): UiState<Nothing> = UiState.Error(type, code, resolver.message(type, code))
