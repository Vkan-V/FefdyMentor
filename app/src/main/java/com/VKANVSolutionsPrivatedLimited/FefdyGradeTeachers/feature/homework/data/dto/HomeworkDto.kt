package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto

import com.google.gson.annotations.SerializedName

/**
 * GET assign/homework/dropdown (Assign Homework) / GET report/homework/dropdown (Homework
 * Report) — standards → subjects → book types (nested). Identical shape on both endpoints, so
 * both features reuse these DTOs.
 */
data class HomeworkDropdownResponseDto(
    @SerializedName("standard_list") val standardList: List<HwStandardDto>? = null,
)

data class HwStandardDto(
    @SerializedName("standard_name") val standardName: String? = null,
    @SerializedName("standard_id") val standardId: Int? = null,
    @SerializedName("subjects") val subjects: List<HwSubjectDto>? = null,
)

data class HwSubjectDto(
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("subject_id") val subjectId: Int? = null,
    @SerializedName("book_type") val bookType: List<HwBookTypeDto>? = null,
)

data class HwBookTypeDto(
    @SerializedName("book_type_name") val bookTypeName: String? = null,
    @SerializedName("book_type_id") val bookTypeId: Int? = null,
)

/**
 * POST getChapterlist (Assign Homework) / POST homework/chapterlist (Homework Report) request +
 * response — identical shape, different endpoints, so both reuse these same DTOs.
 */
data class ChapterListRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("standard_id") val standardId: Int,
    @SerializedName("userid") val userId: Int,
    @SerializedName("subject_id") val subjectId: Int,
    @SerializedName("book_type_id") val bookTypeId: Int,
)

data class ChapterListResponseDto(
    @SerializedName("chaptersList") val chaptersList: List<ChapterDto>? = null,
)

data class ChapterDto(
    @SerializedName("chapter_name") val chapterName: String? = null,
    @SerializedName("chapter_id") val chapterId: Int? = null,
)

/** POST homework/entry response. */
data class HomeworkEntryResponseDto(
    @SerializedName("message") val message: String? = null,
)
