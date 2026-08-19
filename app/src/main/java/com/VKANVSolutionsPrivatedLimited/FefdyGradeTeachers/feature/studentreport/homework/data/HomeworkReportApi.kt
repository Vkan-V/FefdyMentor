package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.HomeworkDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkDetailsResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkStudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkSubmitRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkSubmitResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface HomeworkReportApi {

    // Homework Report's own dropdown endpoint — same params/response as the assign side's
    // assign/homework/dropdown, just a distinct URL for the two flows. Reuses those DTOs.
    @GET("report/homework/dropdown")
    suspend fun getDropdown(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<HomeworkDropdownResponseDto>

    // Own endpoint (distinct from Assign Homework's getChapterlist) but identical request/
    // response shape, so it reuses the same DTOs.
    @POST("homework/chapterlist")
    suspend fun getChapters(@Body body: ChapterListRequestDto): Response<ChapterListResponseDto>

    @GET("homework/list")
    suspend fun getList(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("batch_id") batchId: Int?,
        @Query("standard_id") standardId: Int,
        @Query("subject_id") subjectId: Int,
        @Query("book_type_id") bookTypeId: Int,
        @Query("chapter_id") chapterId: Int,
    ): Response<HomeworkListResponseDto>

    @GET("homework/studentlist")
    suspend fun getStudentList(
        @Query("accesstoken") accessToken: String,
        @Query("homework_id") homeworkId: Int,
        @Query("userid") userId: Int,
    ): Response<HomeworkStudentListResponseDto>

    @GET("homework/details")
    suspend fun getStudentDetails(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("homework_id") homeworkId: Int,
        @Query("student_id") studentId: Int,
    ): Response<HomeworkDetailsResponseDto>

    @POST("homework/submitted")
    suspend fun submitReview(@Body body: HomeworkSubmitRequestDto): Response<HomeworkSubmitResponseDto>
}
