package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.dto.ProfileResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Profile endpoint. accesstoken + userid are sent as query params (GET), per the API.
 * Returns Response<T> so non-2xx is handled by commonApiCall.
 */
interface ProfileApi {

    @GET("profile")
    suspend fun getProfile(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<ProfileResponseDto>
}
