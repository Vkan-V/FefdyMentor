package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model

/**
 * Chapter Wise Overview summary.
 *
 * Each activity metric is a pair: [ProgressMetric.text] is the server's own wording
 * ("24/27 Students") shown verbatim, and [ProgressMetric.percentage] drives the bar.
 * They are deliberately NOT derived from each other — the app never re-computes a ratio
 * the backend already decided.
 */
data class ChapterOverview(
    val standardName: String,
    /** Already formatted by the API as "<Subject> - <Chapter>". */
    val subjectAndChapter: String,
    val totalStudents: Int,
    val totalSubchapters: Int,
    val testAttempted: ProgressMetric,
    /** Percent, shown as a plain figure — the design gives it no bar. */
    val classAverage: Int,
    val flipbookViewed: ProgressMetric,
    val videoWatched: ProgressMetric,
)

/** A "x/y Students" line plus the percentage its bar should fill to (always 0..100). */
data class ProgressMetric(
    val text: String,
    val percentage: Int,
)
