package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.resolveMediaUrl
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkDetailsResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReviewDetails
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudentStatus

fun HomeworkDetailsResponseDto.toHomeworkReviewDetails(): HomeworkReviewDetails = HomeworkReviewDetails(
    status = HomeworkStudentStatus.from(homeworkStatus),
    description = description?.trim().orEmpty(),
    submittedOn = submittedOn?.trim().orEmpty(),
    // Prefix each uploaded file so relative server paths load; drop blanks.
    imageUrls = uploadedFiles.orEmpty()
        .map { resolveMediaUrl(it) }
        .filter { it.isNotBlank() },
)
