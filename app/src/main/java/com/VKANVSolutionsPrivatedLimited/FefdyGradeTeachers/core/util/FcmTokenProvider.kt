package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fetches a fresh FCM registration token. Fully guarded: if Firebase isn't initialised
 * (e.g. missing google-services.json) or the fetch fails for any reason, it returns an
 * empty string so login can still proceed and the server can handle the empty token.
 */
@Singleton
class FcmTokenProvider @Inject constructor(
    private val logger: Logger,
) {
    suspend fun getToken(): String =
        try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            logger.w("FCM token fetch failed; sending empty token")
            ""
        }
}
