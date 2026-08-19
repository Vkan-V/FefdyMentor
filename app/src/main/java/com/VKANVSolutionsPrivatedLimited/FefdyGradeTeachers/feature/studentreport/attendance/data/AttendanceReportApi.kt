package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.dto.AttendanceReportResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AttendanceReportApi {

    @GET("studentReport/attendanceReport")
    suspend fun getReport(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("batch_id") batchId: Int?,
        @Query("standard_id") standardId: Int?,
        @Query("section") section: String,
        @Query("month") month: String,
        @Query("type") type: Int,
    ): Response<AttendanceReportResponseDto>
}
