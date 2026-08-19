package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto.TaskDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskStatus

/** Maps task DTOs to domain, null-safe. Drops entries with no content. */
fun List<TaskDto>?.toTaskItems(): List<TaskItem> =
    this.orEmpty()
        .map { it.toTaskItem() }
        .filter { it.description.isNotEmpty() || it.remarks.isNotEmpty() }

/** Maps a single task DTO to domain (used by reportTask which returns one task). */
fun TaskDto.toTaskItem(): TaskItem = TaskItem(
    id = taskId,
    description = description?.trim().orEmpty(),
    assignedDate = assignedDate?.trim().orEmpty(),
    finalDate = finalDate?.trim().orEmpty(),
    status = TaskStatus.from(taskStatus),
    remarks = remarks?.trim().orEmpty(),
)
