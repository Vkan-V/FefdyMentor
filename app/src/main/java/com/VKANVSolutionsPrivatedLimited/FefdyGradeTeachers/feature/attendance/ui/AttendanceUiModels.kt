package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.ui

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceStatus

/** One row as the adapter renders it (working status + per-row button state). */
data class AttendanceRow(
    val id: Int,
    val name: String,
    val status: AttendanceStatus,
    /** true = already-submitted mode (per-row Update button shown). */
    val submitted: Boolean,
    /** already-submitted mode: working status equals the stored one -> show "Saved". */
    val saved: Boolean,
    /** already-submitted mode: this row's Update call is in flight. */
    val updating: Boolean,
)

/** The whole screen's render state for the selected date. */
data class AttendanceScreen(
    val alreadySubmitted: Boolean,
    val rows: List<AttendanceRow>,
    val counts: Map<AttendanceStatus, Int>,
)

/** One-shot UI signals (snackbars). */
sealed interface AttendanceEvent {
    data object SubmitSuccess : AttendanceEvent
    data object RowSaved : AttendanceEvent
    data class Failure(val message: String) : AttendanceEvent
}

/** Minimal single-consume wrapper so snackbars don't re-fire on config change. */
class Event<out T>(private val content: T) {
    private var handled = false
    fun getIfNotHandled(): T? = if (handled) null else { handled = true; content }
}
