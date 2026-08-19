package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto

import com.google.gson.annotations.SerializedName

/**
 * GET report/overviewed — the Chapter Wise Overview summary.
 *
 * The counts arrive pre-formatted ("24/27 Students") while the matching percentage comes
 * as a separate number, so the text is displayed as sent and only the bar is computed.
 */
data class ChapterOverviewResponseDto(
    @SerializedName("standard_name") val standardName: String? = null,
    @SerializedName("subject_name") val subjectName: String? = null,
    @SerializedName("total_students") val totalStudents: Int? = null,
    @SerializedName("total_subchapters") val totalSubchapters: Int? = null,
    @SerializedName("test_attempted") val testAttempted: String? = null,
    @SerializedName("test_attempted_percentage") val testAttemptedPercentage: Int? = null,
    @SerializedName("class_average") val classAverage: Int? = null,
    @SerializedName("flipbook_attempted") val flipbookAttempted: String? = null,
    @SerializedName("flipbook_attempted_percentage") val flipbookAttemptedPercentage: Int? = null,
    @SerializedName("video_attempted") val videoAttempted: String? = null,
    @SerializedName("video_attempted_percentage") val videoAttemptedPercentage: Int? = null,
)
