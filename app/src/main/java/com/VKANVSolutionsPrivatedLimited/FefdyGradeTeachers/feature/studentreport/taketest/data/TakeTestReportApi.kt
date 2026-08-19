package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.StudentListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.StudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.SubChapterStatusResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Take Test Report endpoints. Response<T> so non-2xx is handled by commonApiCall. */
interface TakeTestReportApi {

    /** Standards → subjects → book types for the filter cascade. Token + user id only. */
    @GET("report/dropdown")
    suspend fun getDropdown(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
    ): Response<ReportDropdownResponseDto>

    /** Chapters for a (standard, subject, book type) triple — POST with a JSON body. */
    @POST("getChapterlist")
    suspend fun getChapters(
        @Body body: ReportChapterListRequestDto,
    ): Response<ReportChapterListResponseDto>

    /** Students of the chosen class/subject/chapter, for the Take Test Report picker. */
    @POST("report/studentlist")
    suspend fun getStudentList(
        @Body body: StudentListRequestDto,
    ): Response<StudentListResponseDto>

    /** Per-subchapter test mastery (0/1/2 = Beginner/Intermediate/Master) for one student. */
    @GET("testReport/subChapter")
    suspend fun getSubChapterStatus(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("student_id") studentId: Int,
        @Query("chapter_id") chapterId: Int,
        @Query("book_type_id") bookTypeId: Int,
    ): Response<SubChapterStatusResponseDto>
}
