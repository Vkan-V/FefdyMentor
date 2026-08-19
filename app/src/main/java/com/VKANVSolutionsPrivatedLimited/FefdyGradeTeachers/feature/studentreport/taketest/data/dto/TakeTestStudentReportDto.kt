package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto

import com.google.gson.annotations.SerializedName

/** POST report/studentlist request body — this feature's own copy (same endpoint as Chapter Wise Report). */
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
 * GET testReport/subChapter response — one row per subchapter for the selected student.
 * subChapter_status: 0 = Beginner, 1 = Intermediate, 2 = Master. Confirmed with the user
 * that these are the only three values the backend ever sends, and that 0 is also the
 * default — so any null/unknown code must read as Beginner, never a fourth "not started"
 * state (see [MasteryLevel.from]).
 */
data class SubChapterStatusResponseDto(
    @SerializedName("subChapter_list") val subChapterList: List<SubChapterStatusDto>? = null,
)

data class SubChapterStatusDto(
    @SerializedName("subchapter_number") val subchapterNumber: String? = null,
    @SerializedName("subchapter_name") val subchapterName: String? = null,
    @SerializedName("subChapter_status") val subChapterStatus: Int? = null,
)
