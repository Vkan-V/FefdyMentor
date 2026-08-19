package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.dto

import com.google.gson.annotations.SerializedName

/** Response for myClasstimetable: one entry per day, each with its list of classes. */
data class MyClassResponseDto(
    @SerializedName("data") val data: List<DayMyClassDto>? = null,
)

data class DayMyClassDto(
    @SerializedName("day") val day: String? = null,
    @SerializedName("myclasstimetable") val classes: List<MyClassEntryDto>? = null,
)

data class MyClassEntryDto(
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("teacher_name") val teacherName: String? = null,
    @SerializedName("from_time") val fromTime: String? = null,
    @SerializedName("to_time") val toTime: String? = null,
)
