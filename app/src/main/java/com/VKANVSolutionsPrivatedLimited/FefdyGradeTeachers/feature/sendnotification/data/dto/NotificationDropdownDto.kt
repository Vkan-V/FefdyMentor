package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto

import com.google.gson.annotations.SerializedName

/** Response for notification/dropdown: classes + their students. */
data class NotificationDropdownResponseDto(
    @SerializedName("standard_list") val standardList: List<StandardDto>? = null,
)

data class StandardDto(
    @SerializedName("standard_name") val standardName: String? = null,
    @SerializedName("standard_id") val standardId: Int? = null,
    @SerializedName("student_list") val studentList: List<StudentDto>? = null,
)

data class StudentDto(
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("student_id") val studentId: Int? = null,
)

/** Response for notification/send. */
data class SendNotificationResponseDto(
    @SerializedName("message") val message: String? = null,
)
