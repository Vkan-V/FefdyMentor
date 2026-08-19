package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto

import com.google.gson.annotations.SerializedName

/** POST report/studentlist request body. */
data class StudentListRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("standard_id") val standardId: Int,
    @SerializedName("subject_id") val subjectId: Int,
    @SerializedName("chapter_id") val chapterId: Int,
    @SerializedName("userid") val userId: Int,
)

/** POST report/studentlist response — header text plus the students to choose between. */
data class StudentListResponseDto(
    @SerializedName("class_name") val className: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("student_list") val studentList: List<ReportStudentDto>? = null,
)

data class ReportStudentDto(
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("student_id") val studentId: Int? = null,
)

/**
 * GET report/subChapter response — one row per subchapter for the selected student.
 * Each status is 0 = incomplete, 1 = complete.
 */
data class SubChapterReportResponseDto(
    @SerializedName("reports") val reports: List<SubChapterReportDto>? = null,
)

data class SubChapterReportDto(
    @SerializedName("subchapter_number") val subchapterNumber: String? = null,
    @SerializedName("subchapter_name") val subchapterName: String? = null,
    @SerializedName("storyVideos_status") val storyVideosStatus: Int? = null,
    @SerializedName("flipBook_status") val flipBookStatus: Int? = null,
    @SerializedName("takeTest_status") val takeTestStatus: Int? = null,
)
