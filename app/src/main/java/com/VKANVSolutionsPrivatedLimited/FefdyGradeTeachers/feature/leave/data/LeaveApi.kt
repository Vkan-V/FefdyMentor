package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto.LeaveHistoryResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto.LeaveRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto.LeaveSendResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface LeaveApi {

    @GET("leave/getRequest")
    suspend fun getRequests(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<LeaveHistoryResponseDto>

    @POST("leave/sendRequest")
    suspend fun sendRequest(@Body body: LeaveRequestDto): Response<LeaveSendResponseDto>
}
