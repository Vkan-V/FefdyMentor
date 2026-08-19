package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model

/** A student's submission as shown on the files-review screen. Image URLs are already prefixed. */
data class HomeworkReviewDetails(
    val status: HomeworkStudentStatus,
    val description: String,
    val submittedOn: String,
    val imageUrls: List<String>,
)
