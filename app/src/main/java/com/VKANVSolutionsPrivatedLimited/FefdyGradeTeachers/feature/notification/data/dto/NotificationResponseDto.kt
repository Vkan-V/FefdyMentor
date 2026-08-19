package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.dto

import com.google.gson.annotations.SerializedName

/** Wrapper for the notification list response. */
data class NotificationResponseDto(
    @SerializedName("notifications") val notifications: List<NotificationItemDto>? = null,
)

/** A single notification row. All fields nullable for crash-safety; mapper defaults them. */
data class NotificationItemDto(
    @SerializedName("title") val title: String? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("date") val date: String? = null,
)
