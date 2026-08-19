package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.FcmTokenProvider
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LoginRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LoginResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LogoutRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.mapper.toAuthSessionOrNull
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.domain.model.AuthSession
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val apiCaller: ApiCaller,
    private val fcmTokenProvider: FcmTokenProvider,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /**
     * Performs login. Fetches a fresh FCM token, sends logfornext = 0 when [forceLogin]
     * (force login / log the other device out) else 1.
     *
     * On a valid 200 the session is persisted BEFORE returning Success, guaranteeing the
     * token/user id are stored before the UI navigates away.
     *
     * 401 (already logged in elsewhere) surfaces as [NetworkResult.Unauthorized]; the
     * ViewModel interprets it as "needs force-login confirmation", NOT a session-expired
     * logout.
     */
    suspend fun login(
        username: String,
        password: String,
        forceLogin: Boolean,
    ): NetworkResult<AuthSession> {
        if (MockConfig.ENABLED) return mockLogin()

        val fcmToken = fcmTokenProvider.getToken()
        val request = LoginRequestDto(
            username = username,
            password = password,
            fcmToken = fcmToken,
            logForNext = if (forceLogin) 0 else 1,
        )

        // 401 here means "already logged in elsewhere -> offer force login", so it must NOT
        // trigger the app-wide force-logout dialog.
        val result = apiCaller.commonApiCall(notifyUnauthorized = false) { api.login(request) }
        return when (result) {
            is NetworkResult.Success -> {
                val session = result.data.toAuthSessionOrNull()
                if (session != null) {
                    preferences.saveSession(session.accessToken, session.userId)
                    NetworkResult.Success(session)
                } else {
                    NetworkResult.UnknownError
                }
            }
            // All non-success cases are Nothing-typed; safe to forward as-is.
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<AuthSession>)
        }
    }

    /** Dummy login: always succeeds and persists the mock session. Ignores credentials. */
    private suspend fun mockLogin(): NetworkResult<AuthSession> {
        delay(MockConfig.SIMULATED_DELAY_MS)
        val dto = gson.fromJson(MockJson.LOGIN, LoginResponseDto::class.java)
        val session = dto.toAuthSessionOrNull() ?: return NetworkResult.UnknownError
        preferences.saveSession(session.accessToken, session.userId)
        return NetworkResult.Success(session)
    }

    /**
     * Logs out: POST logout with accesstoken + userid + fcm token, then clears ALL local
     * data on success so the next launch treats the user as brand new. If there's no stored
     * session, treats logout as already done (clears + success).
     */
    suspend fun logout(): NetworkResult<Unit> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            preferences.clearAll()
            return NetworkResult.Success(Unit)
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) {
            preferences.clearAll()
            return NetworkResult.Success(Unit)
        }

        val fcmToken = fcmTokenProvider.getToken()
        val request = LogoutRequestDto(accessToken = token, userId = userId, fcmToken = fcmToken)
        // The user is deliberately signing out; a 401 just means the session is already gone.
        val result = apiCaller.commonApiCall(notifyUnauthorized = false) { api.logout(request) }
        return when (result) {
            is NetworkResult.Success -> {
                preferences.clearAll()
                NetworkResult.Success(Unit)
            }
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<Unit>)
        }
    }
}
