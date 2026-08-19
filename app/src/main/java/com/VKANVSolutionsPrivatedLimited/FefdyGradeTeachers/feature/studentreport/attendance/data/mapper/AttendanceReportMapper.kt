package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.dto.AttendanceReportResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model.AttendanceReport
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model.AttendanceReportRow

fun AttendanceReportResponseDto.toAttendanceReport(): AttendanceReport = AttendanceReport(
    totalWorkingDays = totalWorkingDays ?: "0",
    rows = attendanceList.orEmpty().map {
        AttendanceReportRow(
            name = it.name?.trim().orEmpty(),
            present = it.presentCount ?: "0",
            absent = it.absentCount ?: "0",
            late = it.lateCount ?: "0",
            fn = it.fnCount ?: "0",
            an = it.anCount ?: "0",
        )
    },
)
