package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.dto.DayMyClassDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.dto.MyClassEntryDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model.DayMyClass
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model.MyClassEntry

/** Maps DTO days to domain, null-safe. Drops days with no name. */
fun List<DayMyClassDto>?.toDayMyClasses(): List<DayMyClass> =
    this.orEmpty()
        .filter { !it.day.isNullOrBlank() }
        .map { dto ->
            DayMyClass(
                day = dto.day.orEmpty().trim(),
                entries = dto.classes.toMyClassEntries(),
            )
        }

private fun List<MyClassEntryDto>?.toMyClassEntries(): List<MyClassEntry> =
    this.orEmpty().map {
        MyClassEntry(
            subjectName = it.subjectName?.trim().orEmpty(),
            teacherName = it.teacherName?.trim().orEmpty(),
            fromTime = it.fromTime?.trim().orEmpty(),
            toTime = it.toTime?.trim().orEmpty(),
        )
    }
