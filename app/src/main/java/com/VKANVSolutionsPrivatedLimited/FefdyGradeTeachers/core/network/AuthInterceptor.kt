package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attaches the bearer token (if present) to every outgoing request. The token lives in
 * DataStore; reading it here uses runBlocking because OkHttp interceptors are synchronous
 * and already run off the main thread. Only the current value is read (first()), so it
 * never suspends waiting for future emissions.
 *
 * Requests already carrying an Authorization header are left untouched (e.g. login).
 */

@Singleton
class AuthInterceptor @Inject constructor(
    private val preferences: PreferencesManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        if (original.header("Authorization") != null) {
            return chain.proceed(original)
        }
        val token = runBlocking { preferences.authToken() }
        val request = if (token.isNullOrBlank()) {
            original
        } else {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}
