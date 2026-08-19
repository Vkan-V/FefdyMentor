package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto

import com.google.gson.annotations.SerializedName

/** homework/details response — one student's submission for one homework. */
data class HomeworkDetailsResponseDto(
    @SerializedName("homework_status") val homeworkStatus: Int? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("submitted_on") val submittedOn: String? = null,
    @SerializedName("uploaded_files") val uploadedFiles: List<String>? = null,
)

/** homework/submitted request (mark completed=2 / rejected=3). */
data class HomeworkSubmitRequestDto(
    @SerializedName("accesstoken") val accessToken: String,
    @SerializedName("homework_id") val homeworkId: Int,
    @SerializedName("student_id") val studentId: Int,
    @SerializedName("userid") val userId: Int,
    @SerializedName("homework_status") val homeworkStatus: Int,
)

data class HomeworkSubmitResponseDto(
    @SerializedName("message") val message: String? = null,
)
