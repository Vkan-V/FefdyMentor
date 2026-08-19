package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LoginRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LoginResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LogoutRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.dto.LogoutResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Auth endpoints. Methods return Response<T> so non-2xx (400 / 401) is handled by
 * commonApiCall via response.code() rather than thrown as HttpException.
 */

interface AuthApi {
    @POST("login")
    suspend fun login(@Body body: LoginRequestDto): Response<LoginResponseDto>

    @POST("logout")
    suspend fun logout(@Body body: LogoutRequestDto): Response<LogoutResponseDto>
}
