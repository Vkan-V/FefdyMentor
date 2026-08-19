package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceEntryRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceEntryResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceListResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AttendanceApi {

    @GET("attendance/studentList")
    suspend fun getStudentList(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("date") date: String,
        @Query("section") section: String,
        @Query("standard_id") standardId: Int?,
    ): Response<AttendanceListResponseDto>

    @POST("attendance/entry")
    suspend fun submitEntry(@Body body: AttendanceEntryRequestDto): Response<AttendanceEntryResponseDto>
}
