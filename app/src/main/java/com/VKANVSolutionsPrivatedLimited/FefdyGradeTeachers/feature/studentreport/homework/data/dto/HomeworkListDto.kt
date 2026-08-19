package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto

import com.google.gson.annotations.SerializedName

/** homework/list response. */
data class HomeworkListResponseDto(
    @SerializedName("homework_list") val homeworkList: List<HomeworkListItemDto>? = null,
)

data class HomeworkListItemDto(
    @SerializedName("standard") val standard: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("book_type") val bookType: String? = null,
    @SerializedName("from_date") val fromDate: String? = null,
    @SerializedName("to_date") val toDate: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("chapter_name") val chapterName: String? = null,
    @SerializedName("file_url") val fileUrl: String? = null,
    @SerializedName("homework_id") val homeworkId: Int? = null,
)
