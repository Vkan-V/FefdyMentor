package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.dto.NotificationResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.mapper.toNotificationItems
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.domain.model.NotificationItem
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val api: NotificationApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /**
     * Loads notifications using the stored accesstoken + userid. Missing session ->
     * [NetworkResult.Unauthorized]. A successful-but-null list maps to an empty list
     * (the UI shows the empty state, not an error).
     */
    suspend fun getNotifications(): NetworkResult<List<NotificationItem>> {
        if (MockConfig.ENABLED) return mockNotifications()

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) {
            return NetworkResult.Unauthorized
        }

        val result = apiCaller.commonApiCall { api.getNotifications(token, userId) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.notifications.toNotificationItems())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<NotificationItem>>)
        }
    }

    private suspend fun mockNotifications(): NetworkResult<List<NotificationItem>> {
        delay(MockConfig.SIMULATED_DELAY_MS)
        val dto = gson.fromJson(MockJson.NOTIFICATIONS, NotificationResponseDto::class.java)
        return NetworkResult.Success(dto.notifications.toNotificationItems())
    }
}
