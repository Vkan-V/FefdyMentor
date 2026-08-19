package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Response body for login. Every field is nullable because:
 *  - `message` is present only on error (e.g. 400); absent on 200.
 *  - `accesstoken` / `user_id` are present only on 200.
 * The repository validates presence before producing a session.
 */
data class LoginResponseDto(
    @SerializedName("message") val message: String? = null,
    @SerializedName("accesstoken") val accessToken: String? = null,
    @SerializedName("userid") val userId: Int? = null,
)
