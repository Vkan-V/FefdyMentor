package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model

/** Task status; unknown/null codes fall back to [PENDING]. */
enum class TaskStatus {
    PENDING,
    COMPLETED,
    INCOMPLETE,
    ;

    companion object {
        fun from(code: Int?): TaskStatus = when (code) {
            1 -> COMPLETED
            2 -> INCOMPLETE
            else -> PENDING
        }
    }
}

/** Clean domain model of a task. description/remarks may be long (multi-line). */
data class TaskItem(
    val id: Int?,
    val description: String,
    val assignedDate: String,
    val finalDate: String,
    val status: TaskStatus,
    val remarks: String,
)
