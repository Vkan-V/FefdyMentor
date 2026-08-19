package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model

/** A single student's server-side attendance for the selected date. */
data class StudentAttendance(
    val id: Int,
    val name: String,
    val status: AttendanceStatus,
)

/**
 * The full studentList response mapped to domain.
 *
 * @param alreadySubmitted false = fresh entry (default everyone Present + bulk submit);
 *                          true  = record exists (show stored statuses + per-row Update).
 */
data class AttendanceData(
    val alreadySubmitted: Boolean,
    val students: List<StudentAttendance>,
)
