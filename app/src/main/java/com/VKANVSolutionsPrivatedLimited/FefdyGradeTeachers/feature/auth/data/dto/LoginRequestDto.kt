package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Request body for POST login.
 *
 * @property logForNext multi-device flag: 1 = normal login (server may return 401 if the
 *           account is active on another device); 0 = force login (log the other device out).
 */
data class LoginRequestDto(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String,
    @SerializedName("fcmtoken") val fcmToken: String,
    @SerializedName("logfornext") val logForNext: Int,
)
