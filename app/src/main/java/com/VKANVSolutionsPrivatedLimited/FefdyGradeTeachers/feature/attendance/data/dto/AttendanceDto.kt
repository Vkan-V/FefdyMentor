package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto

import com.google.gson.annotations.SerializedName

/** GET attendance/studentList response. */
data class AttendanceListResponseDto(
    @SerializedName("already_submitted") val alreadySubmitted: Int? = null,
    @SerializedName("student_list") val studentList: List<AttendanceStudentDto>? = null,
)

data class AttendanceStudentDto(
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("student_id") val studentId: Int? = null,
    @SerializedName("attendance_status") val attendanceStatus: Int? = null,
)

/** POST attendance/entry request body. */
data class AttendanceEntryRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("userid") val userId: Int,
    @SerializedName("date") val date: String,
    @SerializedName("standard_id") val standardId: Int?,
    @SerializedName("already_submitted") val alreadySubmitted: Int,
    @SerializedName("attendance_data") val attendanceData: List<AttendanceEntryItemDto>,
)

data class AttendanceEntryItemDto(
    @SerializedName("student_id") val studentId: Int,
    @SerializedName("status") val status: Int,
)

/** POST attendance/entry response. */
data class AttendanceEntryResponseDto(
    @SerializedName("message") val message: String? = null,
)
