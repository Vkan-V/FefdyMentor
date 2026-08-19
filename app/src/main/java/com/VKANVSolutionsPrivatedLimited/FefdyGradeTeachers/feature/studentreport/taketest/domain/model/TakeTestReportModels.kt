package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model

/**
 * Filter models for the Take Test Report form. Same shape as the Chapter Wise Report filter:
 * subjects are nested under standards and book types under subjects, all arriving in ONE
 * `report/dropdown` call, so the Standard → Subject → Book Type cascade needs no further
 * round trips. Chapters come from `getChapterlist` once all three are chosen.
 */
data class ReportStandard(
    val id: Int,
    val name: String,
    val section: String,
    val subjects: List<ReportSubject>,
)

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
