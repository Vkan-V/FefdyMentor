package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Preferences DataStore wrapper for small key-value app state: the auth token and simple
 * user prefs. No SharedPreferences anywhere. Reads are IOException-guarded so a corrupt
 * store degrades to defaults instead of crashing.
 */
@Singleton
class PreferencesManager @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    /** Emits the current token (null when absent). Survives process death. */
    val authTokenFlow: Flow<String?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[KEY_AUTH_TOKEN] }

    /** One-shot read of the current token. */
    suspend fun authToken(): String? = authTokenFlow.first()

    /** Emits the current user id (null when absent). */
    val userIdFlow: Flow<Int?> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[KEY_USER_ID] }

    /** One-shot read of the current user id. */
    suspend fun userId(): Int? = userIdFlow.first()




    /**
     * The explicit "user is logged in" flag. Set true on login success and cleared on
     * logout. The launcher reads this to route to Login vs Main. Defaults to false.
     */
    private val isLoggedInFlow: Flow<Boolean> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> prefs[KEY_IS_LOGGED_IN] ?: false }

    /** One-shot read of the login flag. */
    suspend fun isLoggedIn(): Boolean = isLoggedInFlow.first()

    suspend fun saveAuthToken(token: String) {
        dataStore.edit { it[KEY_AUTH_TOKEN] = token }
    }

    /**
     * Persist the full session atomically (single edit) on login success: token, user id,
     * and the is-logged-in flag. Token is sent via the auth header; user id is available
     * to repositories that need it as an API param.
     */
    suspend fun saveSession(token: String, userId: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_AUTH_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_IS_LOGGED_IN] = true
        }
    }

    suspend fun clearAuthToken() {
        dataStore.edit { it.remove(KEY_AUTH_TOKEN) }
    }

    // --- Class info (from the profile API; used by My Classes as display + API params) ---

    /**
     * The user's class context, persisted from the profile response so other screens can
     * both display it and send it as params (standardid, section).
     */
    data class ClassInfo(
        val standardId: Int?,
        val standardName: String,
        val section: String,
        val batchId: Int? = null,
        val batchName: String = "",
    )

    val classInfoFlow: Flow<ClassInfo> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            ClassInfo(
                standardId = prefs[KEY_STANDARD_ID],
                standardName = prefs[KEY_STANDARD_NAME].orEmpty(),
                section = prefs[KEY_SECTION].orEmpty(),
                batchId = prefs[KEY_BATCH_ID],
                batchName = prefs[KEY_BATCH_NAME].orEmpty(),
            )
        }

    suspend fun classInfo(): ClassInfo = classInfoFlow.first()

    /** Persist class + batch info from the profile response (nulls stored as absent). */
    suspend fun saveClassInfo(
        standardId: Int?,
        standardName: String,
        section: String,
        batchId: Int? = null,
        batchName: String = "",
    ) {
        dataStore.edit { prefs ->
            if (standardId != null) prefs[KEY_STANDARD_ID] = standardId else prefs.remove(KEY_STANDARD_ID)
            prefs[KEY_STANDARD_NAME] = standardName
            prefs[KEY_SECTION] = section
            if (batchId != null) prefs[KEY_BATCH_ID] = batchId else prefs.remove(KEY_BATCH_ID)
            prefs[KEY_BATCH_NAME] = batchName
        }
    }

    /** Wipe everything — call on logout / 401. */
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        val KEY_USER_ID = intPreferencesKey("user_id")
        val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val KEY_STANDARD_ID = intPreferencesKey("standard_id")
        val KEY_STANDARD_NAME = stringPreferencesKey("standard_name")
        val KEY_SECTION = stringPreferencesKey("section")
        val KEY_BATCH_ID = intPreferencesKey("batch_id")
        val KEY_BATCH_NAME = stringPreferencesKey("batch_name")
    }
}
