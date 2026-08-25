package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto

import com.google.gson.annotations.SerializedName

/** Response for notification/History. */
data class NotificationHistoryResponseDto(
    @SerializedName("notification_history") val notificationHistory: List<NotificationHistoryItemDto>? = null,
)

data class NotificationHistoryItemDto(
    @SerializedName("standard") val standard: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("message") val message: String? = null,
    /** Optional image/pdf URL; null or blank when nothing was attached. */
    @SerializedName("attachment") val attachment: String? = null,
    @SerializedName("notification_id") val notificationId: Int? = null,
    /** Server-formatted display time, e.g. "08:05 pm" — shown as-is. */
    @SerializedName("sent_at") val sentAt: String? = null,
    @SerializedName("student_list") val studentList: List<StudentReadDto>? = null,
)

data class StudentReadDto(
    @SerializedName("student_name") val studentName: String? = null,
    /** 1 = read, 0 = unread. */
    @SerializedName("read_status") val readStatus: Int? = null,
)
