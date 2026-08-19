package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.domain.model

/** One day's timetable. */
data class DayTimetable(
    val day: String,
    val entries: List<TimetableEntry>,
)

/** A single period/class. */
data class TimetableEntry(
    val subjectName: String,
    val standardName: String,
    val fromTime: String,
    val toTime: String,
)
