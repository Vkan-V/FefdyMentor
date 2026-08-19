package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.session.SessionManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.Logger
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import okhttp3.ResponseBody
import retrofit2.Response
import java.net.ConnectException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The single place the whole app turns a Retrofit call into a [NetworkResult].
 * Repositories call [commonApiCall] and never try/catch networking themselves.
 *
 * Service methods MUST return `Response<T>` (not bare `T`). Because of that, Retrofit
 * does NOT throw HttpException on non-2xx — HTTP errors are handled in the success/else
 * branch by inspecting [Response.code]. An HttpException catch would be dead code, so
 * there isn't one.
 */
@Singleton
class ApiCaller @Inject constructor(
    private val gson: Gson,
    private val logger: Logger,
    private val sessionManager: SessionManager,
) {

    /**
     * @param onEmptyBody supplies a value to treat a successful-but-empty response
     *        (HTTP 204 or null body) as success. For endpoints that legitimately return
     *        no content, pass `{ Unit }` (or a default). Defaults to `null`, meaning an
     *        empty body on a T-returning endpoint is unexpected -> [NetworkResult.UnknownError].
     * @param notifyUnauthorized when true (the default) a 401 raises the app-wide
     *        force-logout signal. Login and logout pass false: a 401 there means "confirm
     *        force login" / "already signed out", not a session takeover on another device.
     * @param block the Retrofit service call, e.g. `{ api.login(req) }`.
     */
    suspend fun <T> commonApiCall(
        onEmptyBody: () -> T? = { null },
        notifyUnauthorized: Boolean = true,
        block: suspend () -> Response<T>,
    ): NetworkResult<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                val body = response.body()
                when {
                    body != null -> NetworkResult.Success(body)
                    // 204 / null body: success only if the caller says empty is valid.
                    else -> onEmptyBody()?.let { NetworkResult.Success(it) }
                        ?: run {
                            logger.w("Empty body on ${response.code()} with no onEmptyBody handler")
                            NetworkResult.UnknownError
                        }
                }
            } else {
                when (val code = response.code()) {
                    401 -> {
                        // Session taken over on another device -> force logout app-wide.
                        if (notifyUnauthorized) sessionManager.onUnauthorized()
                        NetworkResult.Unauthorized
                    }
                    in 500..599 -> {
                        logger.w("Server error $code")
                        NetworkResult.ServerError
                    }
                    else -> NetworkResult.Error(code, parseErrorMessage(response.errorBody()))
                }
            }
        } catch (ce: CancellationException) {
            // MUST be the first catch: on the JVM CancellationException extends
            // IllegalStateException, so catching it here (and rethrowing) prevents it
            // from being swallowed into UnknownError and breaking structured concurrency.
            throw ce
        } catch (e: SocketTimeoutException) {
            // SocketTimeoutException is an IOException, so this catch must precede it.
            logger.w("Timeout")
            NetworkResult.Timeout
        } catch (e: ConnectException) {
            // Network is up but the host is unreachable -> manual retry only.
            // NOT NoInternet: the connectivity false->true edge will never fire here.
            logger.w("Server unreachable")
            NetworkResult.ServerUnreachable
        } catch (e: java.io.IOException) {
            // No usable transport -> re-armable on connectivity restore.
            logger.w("No internet")
            NetworkResult.NoInternet
        } catch (e: IllegalStateException) {
            // e.g. malformed JSON from Gson. (CancellationException already handled above.)
            logger.e("Malformed/illegal state in API call", e)
            NetworkResult.UnknownError
        } catch (e: Exception) {
            logger.e("Unexpected error in API call", e)
            NetworkResult.UnknownError
        }
    }

    /** Guarded parse of an error body; never throws, tokens/PII are not logged. */
    private fun parseErrorMessage(errorBody: ResponseBody?): String? {
        if (errorBody == null) return null
        return runCatching {
            gson.fromJson(errorBody.charStream(), ApiError::class.java)
                ?.let { it.message ?: it.error }
        }.getOrNull()
    }
}
