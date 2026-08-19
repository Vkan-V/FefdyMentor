package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model

/**
 * Per-student homework state.
 *
 * NOTE: [OVERDUE] was added at code 3, which pushed [REJECTED] from 3 to 4 — the backend's
 * `homework_status` is 0=Pending, 1=Submitted, 2=Completed, 3=Overdue, 4=Rejected.
 */
enum class HomeworkStudentStatus(val code: Int) {
    PENDING(0),
    SUBMITTED(1),
    COMPLETED(2),
    OVERDUE(3),
    REJECTED(4),
    ;

    /** Pending and Overdue have nothing to view yet; the rest let the teacher open the file. */
    val canViewFile: Boolean get() = this != PENDING && this != OVERDUE

    companion object {
        fun from(code: Int?): HomeworkStudentStatus =
            entries.firstOrNull { it.code == code } ?: PENDING
    }
}

data class HomeworkStudent(
    val id: Int,
    val name: String,
    val status: HomeworkStudentStatus,
)
