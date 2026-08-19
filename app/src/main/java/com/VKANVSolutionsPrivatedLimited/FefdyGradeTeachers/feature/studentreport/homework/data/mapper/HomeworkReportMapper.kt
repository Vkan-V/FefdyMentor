package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.isPdfPath
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.resolveMediaUrl
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkListItemDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.AttachmentType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReportItem

fun List<HomeworkListItemDto>?.toHomeworkReportItems(): List<HomeworkReportItem> =
    this.orEmpty().mapIndexed { index, dto ->
        val rawFile = dto.fileUrl?.trim().orEmpty()
        val attachment = when {
            rawFile.isEmpty() -> AttachmentType.NONE
            isPdfPath(rawFile) -> AttachmentType.PDF
            else -> AttachmentType.IMAGE
        }
        HomeworkReportItem(
            id = dto.homeworkId ?: index,
            standard = dto.standard?.trim().orEmpty(),
            subject = dto.subjectName?.trim().orEmpty(),
            bookType = dto.bookType?.trim().orEmpty(),
            chapter = dto.chapterName?.trim().orEmpty(),
            fromDate = dto.fromDate?.trim().orEmpty(),
            toDate = dto.toDate?.trim().orEmpty(),
            description = dto.description?.trim().orEmpty(),
            // Prefix so relative server paths become loadable/openable.
            fileUrl = resolveMediaUrl(rawFile),
            attachment = attachment,
        )
    }
