package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.StandardDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.SendStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.Student

/** Maps dropdown DTOs to domain, null-safe. Drops classes/students missing an id. */
fun List<StandardDto>?.toSendStandards(): List<SendStandard> =
    this.orEmpty()
        .filter { it.standardId != null }
        .map { dto ->
            SendStandard(
                id = dto.standardId!!,
                name = dto.standardName?.trim().orEmpty(),
                students = dto.studentList.orEmpty()
                    .filter { it.studentId != null }
                    .map { Student(id = it.studentId!!, name = it.studentName?.trim().orEmpty()) },
            )
        }
