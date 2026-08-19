package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Request body for POST reportTask.
 * @property taskStatus 1 = Completed, 2 = Incompleted (0/Pending is never reported).
 * @property remarks mandatory.
 */
data class ReportTaskRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("task_id") val taskId: Int?,
    @SerializedName("task_status") val taskStatus: Int,
    @SerializedName("remarks") val remarks: String,
)
