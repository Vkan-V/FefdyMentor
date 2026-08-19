package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto

import com.google.gson.annotations.SerializedName

/** Response for yourTasks. */
data class TaskResponseDto(
    @SerializedName("task_list") val taskList: List<TaskDto>? = null,
)

data class TaskDto(
    @SerializedName("description") val description: String? = null,
    @SerializedName("assigned_date") val assignedDate: String? = null,
    @SerializedName("final_date") val finalDate: String? = null,
    // 0 = Pending, 1 = Completed, 2 = Incompleted
    @SerializedName("task_status") val taskStatus: Int? = null,
    @SerializedName("task_id") val taskId: Int? = null,
    @SerializedName("remarks") val remarks: String? = null,
)

/** Response for POST reportTask; the updated task is nested under "data". */
data class ReportTaskResponseDto(
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: TaskDto? = null,
)
