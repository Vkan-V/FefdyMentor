package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.BuildConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.dto.ProfileResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model.Profile

/**
 * Maps the profile DTO to the domain model, applying the environment image prefix and
 * null-safe fallbacks so the UI never has to null-check.
 */
fun ProfileResponseDto.toProfile(): Profile = Profile(
    name = name?.trim().orEmpty(),
    phoneNumber = phoneNumber.orEmpty(),
    address = address.orEmpty(),
    profileImageUrl = buildImageUrl(profileImage),
    standardId = standardId,
    standard = standard.orEmpty(),
    section = section.orEmpty(),
    batch = batch.orEmpty(),
    batchId = batchId,
)

/**
 * Prefixes a relative image path with [BuildConfig.IMAGE_BASE_URL]. Leaves already-absolute
 * URLs untouched and returns "" when there is no image, avoiding double slashes.
 */
private fun buildImageUrl(path: String?): String {
    val trimmed = path?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }
    val prefix = BuildConfig.IMAGE_BASE_URL.trimEnd('/')
    val suffix = trimmed.trimStart('/')
    return "$prefix/$suffix"
}
