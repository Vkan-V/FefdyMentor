package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ChapterOverviewResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.StudentListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.StudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.SubChapterReportResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/** Chapter Wise Report filter endpoints. Response<T> so non-2xx is handled by commonApiCall. */
interface ChapterReportApi {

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

    /** Students of the chosen class/subject/chapter, for the Student Report picker. */
    @POST("report/studentlist")
    suspend fun getStudentList(
        @Body body: StudentListRequestDto,
    ): Response<StudentListResponseDto>

    /** Per-subchapter progress for one student, scoped to the chapter/book type chosen earlier. */
    @GET("report/subChapter")
    suspend fun getSubChapterReport(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("student_id") studentId: Int,
        @Query("chapter_id") chapterId: Int,
        @Query("book_type_id") bookTypeId: Int,
    ): Response<SubChapterReportResponseDto>

    /** Chapter Wise Overview summary for the four filters chosen on the previous screen. */
    @GET("report/overviewed")
    suspend fun getOverview(
        @Query("accesstoken") accessToken: String,
        @Query("userid") userId: Int,
        @Query("standard_id") standardId: Int,
        @Query("subject_id") subjectId: Int,
        @Query("chapter_id") chapterId: Int,
        @Query("book_type_id") bookTypeId: Int,
        @Query("section") section: String,
    ): Response<ChapterOverviewResponseDto>
}
