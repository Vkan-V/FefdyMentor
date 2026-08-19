package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model

/** Approval status of a leave request. Unknown/null falls back to PENDING. */
enum class LeaveStatus {
    PENDING,
    APPROVED,
    REJECTED,
    ;

    companion object {
        fun from(code: Int?): LeaveStatus = when (code) {
            1 -> APPROVED
            2 -> REJECTED
            else -> PENDING
        }
    }
}

/** The three request types the app supports (apiValue is what the send API expects). */
enum class LeaveType(val apiValue: String) {
    FULL_DAY("fullday"),
    HALF_DAY("halfday"),
    PERMISSION("permission"),
    ;

    /** Only Full Day spans a date range; the others are single-day. */
    val needsToDate: Boolean get() = this == FULL_DAY
}

/** Filter tabs on the history screen. */
enum class LeaveFilter {
    ALL,
    PENDING,
    APPROVED,
    REJECTED,
    ;

    fun matches(status: LeaveStatus): Boolean = when (this) {
        ALL -> true
        PENDING -> status == LeaveStatus.PENDING
        APPROVED -> status == LeaveStatus.APPROVED
        REJECTED -> status == LeaveStatus.REJECTED
    }
}

/** A history row. */
data class LeaveItem(
    val typeLabel: String,
    val status: LeaveStatus,
    val fromDate: String,
    val toDate: String,
    val reason: String,
)
