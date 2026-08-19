package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto

import com.google.gson.annotations.SerializedName

/** Request body for POST logout. */
data class LogoutRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("userid") val userId: Int,
    @SerializedName("fcmtoken") val fcmToken: String,
)

/** Response for logout (message-only; not needed on success). */
data class LogoutResponseDto(
    @SerializedName("message") val message: String? = null,
)
