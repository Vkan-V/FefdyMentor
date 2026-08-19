package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

/**
 * A task is overdue when it is still PENDING and its final (due) date is before today.
 * Date parsing is guarded — an unparseable date is simply treated as not overdue.
 */
fun TaskItem.isOverdue(today: LocalDate = LocalDate.now()): Boolean {
    if (status != TaskStatus.PENDING) return false
    val due = runCatching { LocalDate.parse(finalDate, DATE_FORMAT) }.getOrNull() ?: return false
    return due.isBefore(today)
}
