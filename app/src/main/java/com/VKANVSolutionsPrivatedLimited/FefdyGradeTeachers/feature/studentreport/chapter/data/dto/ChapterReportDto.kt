package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto

import com.google.gson.annotations.SerializedName

/** GET report/dropdown — standards → subjects → book types (nested, one call). */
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
    // Carried through in case a later call in this flow needs it (the API sends both).
    @SerializedName("pre_subject_id") val preSubjectId: Int? = null,
    /*
     * report/dropdown sends "book_types" (plural). "book_type" is accepted as an alternate
     * so the two spellings the backend uses across endpoints both parse — a mismatch here
     * is silent: the list comes back null and the subject just looks like it has no books.
     */
    @SerializedName(value = "book_types", alternate = ["book_type"])
    val bookTypes: List<ReportBookTypeDto>? = null,
)

data class ReportBookTypeDto(
    @SerializedName("book_type_name") val bookTypeName: String? = null,
    @SerializedName("book_type_id") val bookTypeId: Int? = null,
)

/**
 * POST getChapterlist request + response. Same endpoint the Homework form uses, declared
 * here with this feature's own DTOs so no feature depends on another feature's data layer.
 */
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
