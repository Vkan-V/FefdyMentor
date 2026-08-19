package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.dto.TimetableResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Timetable endpoint. accesstoken + userid as query params; returns Response<T>. */
interface TimetableApi {

    @GET("myTimetable")
    suspend fun getMyTimetable(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<TimetableResponseDto>
}
