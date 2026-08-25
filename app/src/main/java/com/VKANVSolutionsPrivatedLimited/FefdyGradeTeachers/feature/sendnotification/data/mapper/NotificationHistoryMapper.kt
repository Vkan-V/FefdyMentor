package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.isPdfPath
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.resolveMediaUrl
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.NotificationHistoryItemDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.dto.StudentReadDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.AttachmentType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.StudentRead

fun List<NotificationHistoryItemDto>?.toNotificationHistoryItems(): List<NotificationHistoryItem> =
    this.orEmpty().mapIndexed { index, dto ->
        val rawFile = dto.attachment?.trim().orEmpty()
        val attachment = when {
            rawFile.isEmpty() -> AttachmentType.NONE
            isPdfPath(rawFile) -> AttachmentType.PDF
            else -> AttachmentType.IMAGE
        }
        NotificationHistoryItem(
            id = dto.notificationId ?: index,
            standard = dto.standard?.trim().orEmpty(),
            title = dto.title?.trim().orEmpty(),
            message = dto.message?.trim().orEmpty(),
            // Prefix so a relative server path becomes loadable/openable.
            attachmentUrl = resolveMediaUrl(rawFile),
            attachmentName = rawFile.substringAfterLast('/'),
            attachment = attachment,
            sentAt = dto.sentAt?.trim().orEmpty(),
            students = dto.studentList.toStudentReads(),
        )
    }

private fun List<StudentReadDto>?.toStudentReads(): List<StudentRead> =
    this.orEmpty().map { dto ->
        StudentRead(
            name = dto.studentName?.trim().orEmpty(),
            isRead = dto.readStatus == 1,
        )
    }
