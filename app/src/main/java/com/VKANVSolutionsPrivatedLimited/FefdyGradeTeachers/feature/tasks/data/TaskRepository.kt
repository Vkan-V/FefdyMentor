package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto.ReportTaskRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto.TaskResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.mapper.toTaskItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.mapper.toTaskItems
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskStatus
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepository @Inject constructor(
    private val api: TaskApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    suspend fun getYourTasks(): NetworkResult<List<TaskItem>> {
        if (MockConfig.ENABLED) return mockTasks()

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) {
            return NetworkResult.Unauthorized
        }

        val result = apiCaller.commonApiCall { api.getYourTasks(token, userId) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.taskList.toTaskItems())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<TaskItem>>)
        }
    }

    private suspend fun mockTasks(): NetworkResult<List<TaskItem>> {
        delay(MockConfig.SIMULATED_DELAY_MS)
        val dto = gson.fromJson(MockJson.YOUR_TASKS, TaskResponseDto::class.java)
        return NetworkResult.Success(dto.taskList.toTaskItems())
    }

    /**
     * Reports a task complete (status 1) / incomplete (status 2) with remarks. Returns the
     * updated task (server truth). In mock mode, echoes the existing task with the new
     * status + remarks.
     */
    suspend fun reportTask(
        task: TaskItem,
        newStatus: TaskStatus,
        remarks: String,
    ): NetworkResult<TaskItem> {
        val statusCode = if (newStatus == TaskStatus.COMPLETED) 1 else 2

        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            return NetworkResult.Success(task.copy(status = newStatus, remarks = remarks))
        }

        val token = preferences.authToken()
        if (token.isNullOrBlank()) return NetworkResult.Unauthorized

        val request = ReportTaskRequestDto(
            accessToken = token,
            taskId = task.id,
            taskStatus = statusCode,
            remarks = remarks,
        )
        val result = apiCaller.commonApiCall { api.reportTask(request) }
        return when (result) {
            is NetworkResult.Success ->
                result.data.data?.toTaskItem()?.let { NetworkResult.Success(it) }
                    ?: NetworkResult.UnknownError
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<TaskItem>)
        }
    }
}
