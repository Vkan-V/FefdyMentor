package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.NotificationDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.SendNotificationResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Query

interface SendNotificationApi {

    @GET("notification/dropdown")
    suspend fun getDropdown(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<NotificationDropdownResponseDto>

    /**
     * Multipart send. Text fields (accesstoken, standard_id, student_ids, title, message) go
     * in [fields]; [image] is the optional single attachment part named "image".
     */
    @Multipart
    @POST("notification/send")
    suspend fun send(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
    ): Response<SendNotificationResponseDto>
}
