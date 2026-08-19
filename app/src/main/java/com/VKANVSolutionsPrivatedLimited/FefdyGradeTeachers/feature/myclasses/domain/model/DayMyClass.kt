package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model

/** One day's class timetable. */
data class DayMyClass(
    val day: String,
    val entries: List<MyClassEntry>,
)

/** A single class/period with the teacher taking it. */
data class MyClassEntry(
    val subjectName: String,
    val teacherName: String,
    val fromTime: String,
    val toTime: String,
)
