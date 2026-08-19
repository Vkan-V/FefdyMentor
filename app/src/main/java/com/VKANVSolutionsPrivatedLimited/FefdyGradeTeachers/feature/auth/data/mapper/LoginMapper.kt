package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LoginResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.domain.model.AuthSession

/**
 * Maps a 200 login response to a clean [AuthSession], or null if the payload is missing
 * the fields a session requires (defensive against a malformed 200).
 */
fun LoginResponseDto.toAuthSessionOrNull(): AuthSession? {
    val token = accessToken
    val id = userId
    return if (!token.isNullOrBlank() && id != null) {
        AuthSession(accessToken = token, userId = id)
    } else {
        null
    }
}
