package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkStudentDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudent
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudentStatus

fun List<HomeworkStudentDto>?.toHomeworkStudents(): List<HomeworkStudent> =
    this.orEmpty().mapNotNull { dto ->
        val id = dto.studentId ?: return@mapNotNull null
        HomeworkStudent(
            id = id,
            name = dto.studentName?.trim().orEmpty(),
            status = HomeworkStudentStatus.from(dto.homeworkStatus),
        )
    }
