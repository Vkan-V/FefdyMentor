package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.dto.NotificationResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Notification endpoint. accesstoken + userid as query params; returns Response<T>. */
interface NotificationApi {

    @GET("notification/get")
    suspend fun getNotifications(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<NotificationResponseDto>
}
