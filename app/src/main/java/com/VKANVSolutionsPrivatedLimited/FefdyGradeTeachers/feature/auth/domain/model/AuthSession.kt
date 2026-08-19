package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.domain.model

/** Clean domain model of a successful login. */
data class AuthSession(
    val accessToken: String,
    val userId: Int,
)
