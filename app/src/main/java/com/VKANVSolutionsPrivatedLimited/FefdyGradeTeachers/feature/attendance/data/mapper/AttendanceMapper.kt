package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceStatus
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.StudentAttendance

/**
 * Maps the studentList response to domain. Students missing an id are dropped (they can't be
 * submitted). For a fresh entry (already_submitted = 0) every student defaults to Present.
 */
fun AttendanceListResponseDto.toAttendanceData(): AttendanceData {
    val submitted = alreadySubmitted == 1
    val students = studentList.orEmpty().mapNotNull { dto ->
        val id = dto.studentId ?: return@mapNotNull null
        StudentAttendance(
            id = id,
            name = dto.studentName?.trim().orEmpty(),
            status = if (submitted) AttendanceStatus.from(dto.attendanceStatus) else AttendanceStatus.PRESENT,
        )
    }
    return AttendanceData(alreadySubmitted = submitted, students = students)
}
