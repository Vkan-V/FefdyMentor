package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto

import com.google.gson.annotations.SerializedName

/** homework/studentlist response. */
data class HomeworkStudentListResponseDto(
    @SerializedName("student_list") val studentList: List<HomeworkStudentDto>? = null,
)

data class HomeworkStudentDto(
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("student_id") val studentId: Int? = null,
    @SerializedName("homework_status") val homeworkStatus: Int? = null,
)
