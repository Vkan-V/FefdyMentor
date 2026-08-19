package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.dto.DayTimetableDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.dto.TimetableEntryDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.domain.model.DayTimetable
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.domain.model.TimetableEntry

/** Maps DTO days to domain, null-safe. Drops days that have no name. */
fun List<DayTimetableDto>?.toDayTimetables(): List<DayTimetable> =
    this.orEmpty()
        .filter { !it.day.isNullOrBlank() }
        .map { dto ->
            DayTimetable(
                day = dto.day.orEmpty().trim(),
                entries = dto.timetables.toTimetableEntries(),
            )
        }

private fun List<TimetableEntryDto>?.toTimetableEntries(): List<TimetableEntry> =
    this.orEmpty().map {
        TimetableEntry(
            subjectName = it.subjectName?.trim().orEmpty(),
            standardName = it.standardName?.trim().orEmpty(),
            fromTime = it.fromTime?.trim().orEmpty(),
            toTime = it.toTime?.trim().orEmpty(),
        )
    }
