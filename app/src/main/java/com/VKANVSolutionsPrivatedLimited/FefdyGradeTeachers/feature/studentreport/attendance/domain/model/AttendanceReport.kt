package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model

/** One student's monthly attendance tally. */
data class AttendanceReportRow(
    val name: String,
    val present: String,
    val absent: String,
    val late: String,
    val fn: String,
    val an: String,
)

/** Details response (type=0). */
data class AttendanceReport(
    val totalWorkingDays: String,
    val rows: List<AttendanceReportRow>,
)
