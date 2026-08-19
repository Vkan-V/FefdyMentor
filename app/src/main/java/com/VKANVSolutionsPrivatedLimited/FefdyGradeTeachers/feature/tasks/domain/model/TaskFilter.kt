package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model

/** Filter tabs on the Tasks screen. */
enum class TaskFilter {
    ALL,
    PENDING,
    COMPLETED,
    INCOMPLETE,
    ;

    fun matches(status: TaskStatus): Boolean = when (this) {
        ALL -> true
        PENDING -> status == TaskStatus.PENDING
        COMPLETED -> status == TaskStatus.COMPLETED
        INCOMPLETE -> status == TaskStatus.INCOMPLETE
    }
}
