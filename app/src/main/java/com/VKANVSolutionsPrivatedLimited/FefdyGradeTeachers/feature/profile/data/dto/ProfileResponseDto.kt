package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Profile API response. Every field is nullable to stay crash-safe against partial or
 * malformed payloads; the mapper applies sensible fallbacks.
 */
data class ProfileResponseDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("phonenumber") val phoneNumber: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("profileimage") val profileImage: String? = null,
    @SerializedName("standard_id") val standardId: Int? = null,
    @SerializedName("standard") val standard: String? = null,
    @SerializedName("sec") val section: String? = null,
    @SerializedName("batch") val batch: String? = null,
    @SerializedName("batch_id") val batchId: Int? = null,
)
