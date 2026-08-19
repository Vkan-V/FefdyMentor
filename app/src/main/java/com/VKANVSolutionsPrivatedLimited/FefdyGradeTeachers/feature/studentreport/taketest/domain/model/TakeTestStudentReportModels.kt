package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model

/** A student in the report picker. */
data class ReportStudent(
    val id: Int,
    val name: String,
)

/** The report/studentlist payload: header text for the screen plus its students. */
data class StudentListData(
    val className: String,
    /** Already formatted by the API as "<Subject> - <Chapter>". */
    val subjectAndChapter: String,
    val students: List<ReportStudent>,
)

/**
 * A student's mastery of one subchapter's test. The backend only ever sends 0/1/2, and 0 is
 * also its own default/fallback — confirmed with the user there is no separate "not started"
 * code, so any null or unrecognised value reads as [BEGINNER] rather than a fourth state.
 */
enum class MasteryLevel {
    BEGINNER,
    INTERMEDIATE,
    MASTER,
    ;

    companion object {
        fun from(code: Int?): MasteryLevel = when (code) {
            1 -> INTERMEDIATE
            2 -> MASTER
            else -> BEGINNER
        }
    }
}

/** One row of the Take Test Report: a subchapter and the student's mastery level in it. */
data class SubChapterStatusReport(
    val number: String,
    val name: String,
    val status: MasteryLevel,
)
