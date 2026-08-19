package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model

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
 * Whether a student finished one activity of a subchapter. Anything that is not an explicit
 * 1 counts as [INCOMPLETE] — a missing or unknown code must never read as "done".
 */
enum class ActivityStatus {
    COMPLETE,
    INCOMPLETE,
    ;

    val isComplete: Boolean get() = this == COMPLETE

    companion object {
        fun from(code: Int?): ActivityStatus = if (code == 1) COMPLETE else INCOMPLETE
    }
}

/** One row of the Student Report: a subchapter and the student's progress through it. */
data class SubChapterReport(
    val number: String,
    val name: String,
    val flipbook: ActivityStatus,
    val storyVideos: ActivityStatus,
    val takeTest: ActivityStatus,
)
