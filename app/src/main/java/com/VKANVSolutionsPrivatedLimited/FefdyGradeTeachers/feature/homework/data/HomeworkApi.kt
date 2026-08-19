package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.HomeworkDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.HomeworkEntryResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Query

interface HomeworkApi {

    // Assign Homework's own dropdown endpoint — same params/response as the report side's
    // report/homework/dropdown, just a distinct URL for the two flows.
    @GET("assign/homework/dropdown")
    suspend fun getDropdown(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<HomeworkDropdownResponseDto>

    @POST("getChapterlist")
    suspend fun getChapters(@Body body: ChapterListRequestDto): Response<ChapterListResponseDto>

    /**
     * Multipart homework assignment. Text fields go in [fields]; [image] is the optional single
     * attachment part named "homeWork_uploads".
     */
    @Multipart
    @POST("homework/entry")
    suspend fun submitHomework(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part image: MultipartBody.Part?,
    ): Response<HomeworkEntryResponseDto>
}
