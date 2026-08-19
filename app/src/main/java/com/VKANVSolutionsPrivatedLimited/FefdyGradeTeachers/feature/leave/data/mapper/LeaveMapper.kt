package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto.LeaveItemDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveStatus

/** Maps history DTOs to domain, null-safe, with a friendly type label. */
fun List<LeaveItemDto>?.toLeaveItems(): List<LeaveItem> =
    this.orEmpty().map {
        LeaveItem(
            typeLabel = it.leaveType.toTypeLabel(),
            status = LeaveStatus.from(it.status),
            fromDate = it.fromDate?.trim().orEmpty(),
            toDate = it.toDate?.trim().orEmpty(),
            reason = it.reason?.trim().orEmpty(),
        )
    }

/** Normalises known raw types ("fullday"/"halfday"/"permission") to display labels. */
private fun String?.toTypeLabel(): String {
    val raw = this?.trim().orEmpty()
    return when (raw.lowercase().replace(" ", "")) {
        "fullday" -> "Full Day"
        "halfday" -> "Half Day"
        "permission" -> "Permission"
        else -> raw.ifBlank { "Missing Leave Type" }
    }
}
