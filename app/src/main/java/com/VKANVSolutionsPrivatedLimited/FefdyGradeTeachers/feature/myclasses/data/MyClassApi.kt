package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.dto.MyClassResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * My-classes endpoint. accesstoken + userid + standardid + section as query params;
 * standardid/section come from the stored profile. Returns Response<T>.
 */
interface MyClassApi {

    @GET("myClasstimetable")
    suspend fun getMyClassTimetable(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("standard_id") standardId: Int?,
        @Query("section") section: String,
    ): Response<MyClassResponseDto>
}
