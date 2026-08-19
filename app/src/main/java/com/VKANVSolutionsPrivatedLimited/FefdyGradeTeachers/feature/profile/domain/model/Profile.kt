package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model

/**
 * Clean domain model of the teacher profile.
 *
 * @property profileImageUrl the FULL image URL (IMAGE_BASE_URL prefix already applied),
 *           or null/blank when the server sent no image.
 */
data class Profile(
    val name: String,
    val phoneNumber: String,
    val address: String,
    val profileImageUrl: String,
    val standardId: Int?,
    val standard: String,
    val section: String,
    val batch: String,
    val batchId: Int?,
)
