package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.dto.NotificationItemDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.domain.model.NotificationItem

/** Maps DTO rows to domain models with null-safe defaults. Drops entries with no content. */
fun List<NotificationItemDto>?.toNotificationItems(): List<NotificationItem> =
    this.orEmpty()
        .map {
            NotificationItem(
                title = it.title?.trim().orEmpty(),
                message = it.message?.trim().orEmpty(),
                date = it.date?.trim().orEmpty(),
            )
        }
        .filter { it.title.isNotEmpty() || it.message.isNotEmpty() }
