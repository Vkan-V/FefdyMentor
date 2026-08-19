package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto.ReportTaskRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto.ReportTaskResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.dto.TaskResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Tasks endpoints. Return Response<T> so non-2xx is handled by commonApiCall. */
interface TaskApi {

    @GET("yourTasks")
    suspend fun getYourTasks(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<TaskResponseDto>

    /** Reports a task complete/incomplete with remarks; returns the updated task nested under "data". */
    @POST("reportTask")
    suspend fun reportTask(@Body body: ReportTaskRequestDto): Response<ReportTaskResponseDto>
}
