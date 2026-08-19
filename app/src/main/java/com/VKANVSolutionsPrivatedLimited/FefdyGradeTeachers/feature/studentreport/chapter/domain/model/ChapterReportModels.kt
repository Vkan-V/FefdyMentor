package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model

/**
 * Filter models for the Chapter Wise Report form. Subjects are nested under standards and
 * book types under subjects — all three arrive in ONE `report/dropdown` call, so the
 * Class → Subject → Book Type cascade needs no further network round trips.
 *
 * Chapters are NOT part of that payload: they come from `getChapterlist`, which needs all
 * three ids, hence [ReportChapter] standing on its own.
 */
data class ReportStandard(
    val id: Int,
    val name: String,
    /** Sent separately by the API even though [name] already reads "… - A Section". */
    val section: String,
    val subjects: List<ReportSubject>,
)

/**
 * A subject may legitimately have NO book types (the API returns `"book_types": []` for
 * several), in which case the report cannot be run for it — the Book Type field says so
 * rather than opening an empty picker.
 */
data class ReportSubject(
    val id: Int,
    val preSubjectId: Int?,
    val name: String,
    val bookTypes: List<ReportBookType>,
)

data class ReportBookType(
    val id: Int,
    val name: String,
)

data class ReportChapter(
    val id: Int,
    val name: String,
)
