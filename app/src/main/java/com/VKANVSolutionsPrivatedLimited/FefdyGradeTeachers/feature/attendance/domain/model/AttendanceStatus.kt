package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model

/**
 * The five attendance states the API encodes as 0..4, with their short pill labels.
 * PRESENT (0) is the default for a fresh entry.
 */
enum class AttendanceStatus(val code: Int, val shortLabel: String) {
    PRESENT(0, "P"),
    ABSENT(1, "A"),
    FORENOON_LEAVE(2, "FN"),
    AFTERNOON_LEAVE(3, "AN"),
    LATE(4, "L"),
    ;

    companion object {
        /** Unknown / null codes fall back to PRESENT so the UI never shows a blank pill. */
        fun from(code: Int?): AttendanceStatus =
            entries.firstOrNull { it.code == code } ?: PRESENT

        /** Fixed display order for the summary chips and the per-row pill row. */
        val ordered: List<AttendanceStatus> = listOf(PRESENT, ABSENT, FORENOON_LEAVE, AFTERNOON_LEAVE, LATE)
    }
}
