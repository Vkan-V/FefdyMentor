package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.dto

import com.google.gson.annotations.SerializedName

/**
 * studentReport/attendanceReport response. For type=0 (details) [pdfUrl] is empty and the list
 * is populated; for type=1 (download) only [pdfUrl] comes back.
 */
data class AttendanceReportResponseDto(
    @SerializedName("total_workingdays") val totalWorkingDays: String? = null,
    @SerializedName("pdf_url") val pdfUrl: String? = null,
    @SerializedName("attendance_list") val attendanceList: List<AttendanceReportRowDto>? = null,
)

data class AttendanceReportRowDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("present_count") val presentCount: String? = null,
    @SerializedName("absent_count") val absentCount: String? = null,
    @SerializedName("late_count") val lateCount: String? = null,
    @SerializedName("fn_count") val fnCount: String? = null,
    @SerializedName("an_count") val anCount: String? = null,
)
