package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.session

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * App-wide session state. A 401 from ANY authenticated endpoint means the account was taken
 * over on another device, so the app must force-logout.
 *
 * [ApiCaller] raises [onUnauthorized] on 401 (login/logout opt out — a 401 there means
 * "confirm force login" / "already signed out", not a session takeover). [BaseActivity]
 * observes [forceLogout] and shows the single, non-cancellable dialog.
 *
 * A StateFlow (not an event) so the signal survives until a foreground screen consumes it —
 * only the STARTED activity reacts, so exactly one dialog is shown.
 */
@Singleton
class SessionManager @Inject constructor(
    private val preferences: PreferencesManager,
) {

    private val _forceLogout = MutableStateFlow(false)
    val forceLogout: StateFlow<Boolean> = _forceLogout.asStateFlow()

    /** Called from the network layer when an authenticated call returns 401. */
    fun onUnauthorized() {
        _forceLogout.value = true
    }

    /** Wipes all local data; call when the user acknowledges the force-logout dialog. */
    suspend fun clearSession() {
        preferences.clearAll()
    }

    /** Resets the flag once handled so a later 401 can raise it again. */
    fun consume() {
        _forceLogout.value = false
    }
}
