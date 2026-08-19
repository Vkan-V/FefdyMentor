package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto

import com.google.gson.annotations.SerializedName

/**
 * GET report/dropdown — standards → subjects → book types (nested, one call). Same endpoint
 * and shape as the Chapter Wise Report filter, declared again here with this feature's own
 * DTOs so no feature depends on another feature's data layer.
 */
data class ReportDropdownResponseDto(
    @SerializedName("standard_list") val standardList: List<ReportStandardDto>? = null,
)

data class ReportStandardDto(
    @SerializedName("standard_name") val standardName: String? = null,
    @SerializedName("standard_id") val standardId: Int? = null,
    @SerializedName("section") val section: String? = null,
    @SerializedName("subjects") val subjects: List<ReportSubjectDto>? = null,
)

data class ReportSubjectDto(
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("subject_id") val subjectId: Int? = null,
    @SerializedName("pre_subject_id") val preSubjectId: Int? = null,
    /*
     * report/dropdown sends "book_types" (plural); "book_type" accepted as an alternate for
     * the same reason the Chapter Wise Report DTO does — the backend is not consistent about
     * which spelling it uses across endpoints.
     */
    @SerializedName(value = "book_types", alternate = ["book_type"])
    val bookTypes: List<ReportBookTypeDto>? = null,
)

data class ReportBookTypeDto(
    @SerializedName("book_type_name") val bookTypeName: String? = null,
    @SerializedName("book_type_id") val bookTypeId: Int? = null,
)

/** POST getChapterlist request + response, this feature's own copy. */
data class ReportChapterListRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("standard_id") val standardId: Int,
    @SerializedName("userid") val userId: Int,
    @SerializedName("subject_id") val subjectId: Int,
    @SerializedName("book_type_id") val bookTypeId: Int,
)

data class ReportChapterListResponseDto(
    @SerializedName("chaptersList") val chaptersList: List<ReportChapterDto>? = null,
)

data class ReportChapterDto(
    @SerializedName("chapter_name") val chapterName: String? = null,
    @SerializedName("chapter_id") val chapterId: Int? = null,
)
