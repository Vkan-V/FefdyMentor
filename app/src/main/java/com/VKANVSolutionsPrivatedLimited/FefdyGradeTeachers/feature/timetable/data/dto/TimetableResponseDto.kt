package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.dto

import com.google.gson.annotations.SerializedName

/** Response for myTimetable: one entry per day, each with its list of periods. */
data class TimetableResponseDto(
    @SerializedName("data") val data: List<DayTimetableDto>? = null,
)

data class DayTimetableDto(
    @SerializedName("day") val day: String? = null,
    @SerializedName("timetables") val timetables: List<TimetableEntryDto>? = null,
)

data class TimetableEntryDto(
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("standard_name") val standardName: String? = null,
    @SerializedName("from_time") val fromTime: String? = null,
    @SerializedName("to_time") val toTime: String? = null,
)
