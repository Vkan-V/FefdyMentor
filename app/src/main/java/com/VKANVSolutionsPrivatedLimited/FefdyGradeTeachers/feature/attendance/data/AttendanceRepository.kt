package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceEntryItemDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceEntryRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.dto.AttendanceStudentDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.mapper.toAttendanceData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceData
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepository @Inject constructor(
    private val api: AttendanceApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
) {

    /** Loads the class roster + attendance state for [date]. standard_id comes from the profile. */
    suspend fun getStudentList(date: LocalDate): NetworkResult<AttendanceData> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            return NetworkResult.Success(mockResponse(date).toAttendanceData())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized
        val standardId = preferences.classInfo().standardId
        val section = preferences.classInfo().section

        val result = apiCaller.commonApiCall {
            api.getStudentList(token, userId, date.format(API_DATE),section, standardId)
        }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.toAttendanceData())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<AttendanceData>)
        }
    }

    /**
     * Submits attendance. Used for both a fresh full submit ([alreadySubmitted] = false, all
     * students) and a single-row update ([alreadySubmitted] = true, one entry). The
     * already_submitted flag is echoed back exactly as it came from studentList.
     */
    suspend fun submitEntry(
        date: LocalDate,
        alreadySubmitted: Boolean,
        entries: List<Pair<Int, Int>>,
    ): NetworkResult<Unit> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            // Remember the submission so a subsequent studentList for this date comes back
            // already_submitted = 1 (mirrors the real API and lets the Update mode be tested).
            recordMockSubmission(date, entries)
            return NetworkResult.Success(Unit)
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized
        val standardId = preferences.classInfo().standardId

        val request = AttendanceEntryRequestDto(
            accessToken = token,
            userId = userId,
            date = date.format(API_DATE),
            standardId = standardId,
            alreadySubmitted = if (alreadySubmitted) 1 else 0,
            attendanceData = entries.map { (id, status) -> AttendanceEntryItemDto(id, status) },
        )
        val result = apiCaller.commonApiCall { api.submitEntry(request) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<Unit>)
        }
    }

    /**
     * Dummy studentList response. Today is treated as a NEW entry (already_submitted = 0, all
     * Present); any earlier date is treated as ALREADY submitted with a varied status pattern,
     * so both modes can be exercised just by changing the date.
     */
    private fun mockResponse(date: LocalDate): AttendanceListResponseDto {
        val stored = synchronized(MOCK_SUBMISSIONS) { MOCK_SUBMISSIONS[date]?.toMap() }
        val isToday = date == LocalDate.now()
        // A date is "already submitted" if we've recorded a submission for it, or (for past
        // dates) it is assumed to already have a record on the server.
        val submitted = stored != null || !isToday

        val students = MOCK_NAMES.mapIndexed { index, name ->
            val id = index + 1
            val status = when {
                stored != null -> stored[id] ?: 0 // submitted this session
                submitted -> index % 5             // pre-existing past record (varied)
                else -> 0                          // fresh: everyone Present
            }
            AttendanceStudentDto(studentName = name, studentId = id, attendanceStatus = status)
        }
        return AttendanceListResponseDto(
            alreadySubmitted = if (submitted) 1 else 0,
            studentList = students,
        )
    }

    /** Merge a mock submission for [date] so later reads reflect it. */
    private fun recordMockSubmission(date: LocalDate, entries: List<Pair<Int, Int>>) {
        synchronized(MOCK_SUBMISSIONS) {
            val current = MOCK_SUBMISSIONS.getOrPut(date) { linkedMapOf() }
            entries.forEach { (id, status) -> current[id] = status }
        }
    }

    private companion object {
        val API_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH)

        val MOCK_NAMES = listOf(
            "Suriya", "Bala", "Krishnan", "Anitha", "Bharath",
            "Divya", "Karthik", "Meena", "Nithya", "Ravi",
        )

        /** In-memory record of mock submissions: date -> (studentId -> status). */
        val MOCK_SUBMISSIONS = mutableMapOf<LocalDate, MutableMap<Int, Int>>()
    }
}
